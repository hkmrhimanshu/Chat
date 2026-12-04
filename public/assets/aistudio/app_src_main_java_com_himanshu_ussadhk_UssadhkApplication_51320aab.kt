package com.himanshu.ussadhk

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.functions.FirebaseFunctions
import android.content.Context
import com.himanshu.ussadhk.core.NetworkMonitor
import com.himanshu.ussadhk.data.remote.BackendGateway
import com.himanshu.ussadhk.data.repository.AuthRepository
import com.himanshu.ussadhk.data.repository.BroadcastRepository
import com.himanshu.ussadhk.data.repository.OwnerRepository
import com.himanshu.ussadhk.data.repository.PollRepository
import com.himanshu.ussadhk.notifications.NotificationHelper

class AppContainer(context: Context) {
    val networkMonitor: NetworkMonitor by lazy { NetworkMonitor(context.applicationContext) }
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance().apply {
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
        }
    }
    val functions: FirebaseFunctions by lazy { FirebaseFunctions.getInstance() }
    val backendGateway: BackendGateway by lazy { BackendGateway(auth, functions) }

    val authRepository: AuthRepository by lazy { AuthRepository(auth, db, backendGateway) }
    val broadcastRepository: BroadcastRepository by lazy { BroadcastRepository(db, backendGateway) }
    val pollRepository: PollRepository by lazy { PollRepository(db, backendGateway) }
    val ownerRepository: OwnerRepository by lazy { OwnerRepository(db, backendGateway) }
}

class UssadhkApplication : Application() {
    companion object {
        lateinit var appContext: Context
            private set
    }
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
        FirebaseApp.initializeApp(this)
        val appCheck = FirebaseAppCheck.getInstance()
        if (BuildConfig.DEBUG) {
            appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
        } else {
            appCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
        }
        NotificationHelper.createChannels(this)
        container = AppContainer(this)
    }
}
