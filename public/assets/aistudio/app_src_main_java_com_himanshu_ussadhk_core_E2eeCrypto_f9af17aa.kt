package com.himanshu.ussadhk.core

import android.content.Context
import android.util.Base64
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import java.security.spec.ECGenParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * End-to-End Encryption helper (ECDH P-256 + AES-256-GCM).
 * Private key never leaves the device; only the public key is published to Firestore.
 */
object E2eeCrypto {
    private const val PREFS_NAME = "ussadhk_e2ee_keys"
    private const val PREFIX_ENC = "E2EE:"

    fun ensureLocalKeyPair(context: Context, uid: String): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existingPub = prefs.getString("pub_$uid", null)
        val existingWrappedPriv = prefs.getString("priv_enc_$uid", null)
        val existingLegacyPriv = prefs.getString("priv_$uid", null)
        if (!existingPub.isNullOrBlank() && (!existingWrappedPriv.isNullOrBlank() || !existingLegacyPriv.isNullOrBlank())) {
            // One-time migration: wrap legacy software private key with an Android Keystore AES key.
            if (existingWrappedPriv.isNullOrBlank() && !existingLegacyPriv.isNullOrBlank()) {
                runCatching {
                    val raw = Base64.decode(existingLegacyPriv, Base64.DEFAULT)
                    val wrapped = wrapPrivateKey(context, uid, raw)
                    prefs.edit().putString("priv_enc_$uid", wrapped).remove("priv_$uid").commit()
                }
            }
            return existingPub
        }
        val kpg = KeyPairGenerator.getInstance("EC")
        kpg.initialize(ECGenParameterSpec("secp256r1"))
        val pair = kpg.generateKeyPair()
        val pubB64 = Base64.encodeToString(pair.public.encoded, Base64.NO_WRAP)
        val wrappedPrivate = wrapPrivateKey(context, uid, pair.private.encoded)
        prefs.edit()
            .putString("pub_$uid", pubB64)
            .putString("priv_enc_$uid", wrappedPrivate)
            .remove("priv_$uid")
            .commit()
        return pubB64
    }

    private fun getPrivateKey(context: Context, uid: String): PrivateKey? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val wrapped = prefs.getString("priv_enc_$uid", null)
        val bytes = if (!wrapped.isNullOrBlank()) {
            runCatching { unwrapPrivateKey(context, uid, wrapped) }.getOrNull()
        } else {
            // Migrate legacy key if an older app version has not yet run ensureLocalKeyPair.
            val legacy = prefs.getString("priv_$uid", null) ?: return null
            runCatching {
                val raw = Base64.decode(legacy, Base64.DEFAULT)
                val encoded = wrapPrivateKey(context, uid, raw)
                if (!prefs.edit().putString("priv_enc_$uid", encoded).remove("priv_$uid").commit()) return null
                raw
            }.getOrNull()
        } ?: return null
        return runCatching { KeyFactory.getInstance("EC").generatePrivate(PKCS8EncodedKeySpec(bytes)) }.getOrNull()
    }

    private fun decodePublicKey(pubB64: String): PublicKey? {
        if (pubB64.isBlank()) return null
        return runCatching {
            val bytes = Base64.decode(pubB64, Base64.DEFAULT)
            KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(bytes))
        }.getOrNull()
    }

    private fun deriveSharedAesKey(myPriv: PrivateKey, peerPub: PublicKey): SecretKeySpec {
        val ka = KeyAgreement.getInstance("ECDH")
        ka.init(myPriv)
        ka.doPhase(peerPub, true)
        val rawSecret = ka.generateSecret()
        val hash = java.security.MessageDigest.getInstance("SHA-256").digest(rawSecret)
        return SecretKeySpec(hash, "AES")
    }

    fun encryptForPeer(context: Context, myUid: String, peerPublicKeyB64: String, plainText: String): Pair<String, Boolean> {
        val myPriv = getPrivateKey(context, myUid) ?: return "" to false
        val peerPub = decodePublicKey(peerPublicKeyB64) ?: return "" to false
        return runCatching {
            val aesKey = deriveSharedAesKey(myPriv, peerPub)
            val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, GCMParameterSpec(128, iv))
            val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + encrypted.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
            (PREFIX_ENC + Base64.encodeToString(combined, Base64.NO_WRAP)) to true
        }.getOrElse {
            "" to false
        }
    }

    fun decryptFromPeer(context: Context, myUid: String, peerPublicKeyB64: String, payload: String): String {
        if (!payload.startsWith(PREFIX_ENC)) return "🔒 Message is not encrypted or uses an unsupported format"
        val myPriv = getPrivateKey(context, myUid) ?: return "🔒 Encrypted message (key unavailable on this device)"
        val peerPub = decodePublicKey(peerPublicKeyB64) ?: return "🔒 Encrypted message (sender key unavailable)"
        return runCatching {
            val combined = Base64.decode(payload.removePrefix(PREFIX_ENC), Base64.DEFAULT)
            require(combined.size > 12) { "Invalid encrypted payload" }
            val iv = combined.copyOfRange(0, 12)
            val cipherBytes = combined.copyOfRange(12, combined.size)
            val aesKey = deriveSharedAesKey(myPriv, peerPub)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, aesKey, GCMParameterSpec(128, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }.getOrElse { "🔒 Unable to decrypt message" }
    }

    private fun keystoreKey(uid: String): SecretKey {
        val alias = "ussadhk_wrap_" + java.security.MessageDigest.getInstance("SHA-256")
            .digest(uid.toByteArray(Charsets.UTF_8)).take(12).joinToString("") { "%02x".format(it) }
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance("AES", "AndroidKeyStore")
        generator.init(android.security.keystore.KeyGenParameterSpec.Builder(
            alias,
            android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or android.security.keystore.KeyProperties.PURPOSE_DECRYPT
        ).setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .setKeySize(256)
            .build())
        return generator.generateKey()
    }


    private const val PREFIX_LOCAL = "LOCALENC:"

    fun encryptLocal(context: Context, uid: String, plainText: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keystoreKey(uid))
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return PREFIX_LOCAL + Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
    }

    fun decryptLocal(context: Context, uid: String, stored: String): String? {
        if (!stored.startsWith(PREFIX_LOCAL)) return stored // legacy value; caller migrates on next save
        return runCatching {
            val combined = Base64.decode(stored.removePrefix(PREFIX_LOCAL), Base64.DEFAULT)
            require(combined.size > 12)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, keystoreKey(uid), GCMParameterSpec(128, combined.copyOfRange(0, 12)))
            String(cipher.doFinal(combined.copyOfRange(12, combined.size)), Charsets.UTF_8)
        }.getOrNull()
    }

    private fun wrapPrivateKey(context: Context, uid: String, raw: ByteArray): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keystoreKey(uid))
        val encrypted = cipher.doFinal(raw)
        val combined = cipher.iv + encrypted
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun unwrapPrivateKey(context: Context, uid: String, wrapped: String): ByteArray {
        val combined = Base64.decode(wrapped, Base64.DEFAULT)
        require(combined.size > 12) { "Invalid wrapped key" }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, keystoreKey(uid), GCMParameterSpec(128, combined.copyOfRange(0, 12)))
        return cipher.doFinal(combined.copyOfRange(12, combined.size))
    }

}
