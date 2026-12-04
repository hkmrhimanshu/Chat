package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.domain.model.Poll
import com.himanshu.ussadhk.domain.model.PollStatus
import com.himanshu.ussadhk.domain.model.PollVoter
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.domain.policy.SecurityPolicies
import com.himanshu.ussadhk.ui.components.GradientButton
import com.himanshu.ussadhk.ui.components.RoleAvatarBadge
import com.himanshu.ussadhk.ui.components.RolePill
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.components.formatTimestamp
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkPurple
import com.himanshu.ussadhk.ui.theme.UssadhkSuccess
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens

@Composable
fun PollListScreen(
    currentUser: UserAccount,
    polls: List<Poll>,
    departments: List<Department>,
    myVotesByPoll: Map<String, Int>,
    isBusy: Boolean,
    onConfirmVote: (String, Int) -> Unit,
    onOpenVoterList: (Poll) -> Unit,
    onPublishResults: (Poll) -> Unit,
    onClosePoll: (Poll) -> Unit,
    onDeletePoll: (String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    val locationNameMap = remember(departments) { departments.associate { it.id to it.name } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (polls.isEmpty()) {
            item {
                UssadhkCard {
                    Text("No polls available.", color = colors.textSecondary, modifier = Modifier.padding(20.dp))
                }
            }
        }
        items(polls, key = { it.id }) { poll ->
            val confirmedOption = myVotesByPoll[poll.id]
            val hasVoted = confirmedOption != null
            var draftSelection by remember(poll.id, confirmedOption) {
                mutableIntStateOf(confirmedOption ?: -1)
            }
            val showResults = SecurityPolicies.canViewAggregateResults(currentUser, poll)
            val canSeeVoters = SecurityPolicies.canViewVoterList(currentUser, poll, hasVoted)
            val isCreatorOrOwner = currentUser.role == UserRole.OWNER ||
                (currentUser.role == UserRole.ADMIN && poll.creatorUid == currentUser.uid)
            val locationLabel = if (poll.targetScope == "ALL") {
                "All Locations"
            } else {
                locationNameMap[poll.departmentId] ?: poll.departmentId
            }

            UssadhkCard {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (poll.creatorRole == UserRole.OWNER) "Poll by Owner" else "By ${poll.creatorName}",
                            color = if (poll.creatorRole == UserRole.OWNER) UssadhkOwnerRed else colors.textSecondary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RolePill(label = locationLabel)
                            RolePill(
                                label = if (poll.status == PollStatus.OPEN) "OPEN" else "CLOSED",
                                isOwner = poll.status == PollStatus.CLOSED,
                                isAdmin = poll.status == PollStatus.OPEN
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(poll.question, color = colors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))

                    poll.options.forEachIndexed { index, optionText ->
                        val isSelected = if (hasVoted) confirmedOption == index else draftSelection == index
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !hasVoted && poll.status == PollStatus.OPEN) {
                                    draftSelection = index
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        if (!hasVoted && poll.status == PollStatus.OPEN) {
                                            draftSelection = index
                                        }
                                    },
                                    enabled = !hasVoted && poll.status == PollStatus.OPEN
                                )
                                Text(optionText, color = colors.textPrimary, style = MaterialTheme.typography.bodyLarge)
                            }
                            if (showResults) {
                                val count = poll.optionCounts.getOrElse(index) { 0 }
                                val fraction = if (poll.totalVotes > 0) count.toFloat() / poll.totalVotes else 0f
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    color = colors.brandAccentGreen,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 48.dp, end = 8.dp)
                                        .height(6.dp)
                                )
                                Text(
                                    text = "$count votes (${(fraction * 100).toInt()}%)",
                                    color = colors.textSecondary,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(start = 48.dp, top = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    if (!hasVoted && poll.status == PollStatus.OPEN) {
                        GradientButton(
                            text = "Confirm Vote",
                            enabled = !isBusy && draftSelection >= 0,
                            onClick = { onConfirmVote(poll.id, draftSelection) }
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "You can change your selection before confirming.",
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.labelMedium
                        )
                    } else if (hasVoted) {
                        Text(
                            text = "Vote confirmed & locked.",
                            color = UssadhkSuccess,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (canSeeVoters) {
                            TextButton(onClick = { onOpenVoterList(poll) }) {
                                Text("Voter List", color = UssadhkBlue)
                            }
                        }
                        if (isCreatorOrOwner && !poll.resultsPublished) {
                            TextButton(onClick = { onPublishResults(poll) }) {
                                Text("Publish Results", color = UssadhkPurple)
                            }
                        }
                        if (isCreatorOrOwner && poll.status == PollStatus.OPEN) {
                            TextButton(onClick = { onClosePoll(poll) }) {
                                Text("Close Poll", color = UssadhkOwnerRed)
                            }
                        }
                        if (currentUser.role == UserRole.OWNER) {
                            TextButton(onClick = { onDeletePoll(poll.id) }) {
                                Text("Delete", color = UssadhkOwnerRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreatePollScreen(
    currentUser: UserAccount,
    departments: List<Department>,
    isBusy: Boolean,
    onCreatePoll: (String, List<String>, Long?) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var question by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "") }
    var durationHoursText by remember { mutableStateOf("24") }
    val locationName = if (currentUser.role == UserRole.OWNER) {
        "All Locations (Poll by Owner)"
    } else {
        departments.firstOrNull { it.id == currentUser.departmentId }?.name ?: currentUser.departmentId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        UssadhkCard {
            Column(Modifier.padding(12.dp)) {
                Text("Target: $locationName", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                if (currentUser.role != UserRole.OWNER) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Admin polls are scoped to your own location only.",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = question,
            onValueChange = { question = it },
            label = { Text("Enter your question (English / Hindi / Hinglish)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        options.forEachIndexed { idx, value ->
            OutlinedTextField(
                value = value,
                onValueChange = { options[idx] = it },
                label = { Text("Option ${idx + 1}") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
        if (options.size < 10) {
            TextButton(onClick = { options.add("") }) {
                Text("+ Add Option", color = colors.brandAccentGreen)
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = durationHoursText,
            onValueChange = { durationHoursText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Close Poll (Optional hours)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        GradientButton(
            text = "Create Poll",
            enabled = !isBusy && question.trim().length >= 3 && options.count { it.isNotBlank() } >= 2,
            onClick = {
                val hrs = durationHoursText.toLongOrNull()
                val closesAt = hrs?.takeIf { it > 0 }?.let { System.currentTimeMillis() + it * 3600_000L }
                onCreatePoll(question, options.toList(), closesAt)
            }
        )
    }
}

@Composable
fun VoterListScreen(
    poll: Poll,
    voters: List<PollVoter>
) {
    val colors = UssadhkThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(poll.question, color = colors.textPrimary, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            "Voted (${voters.size}) • Individual option choices are never displayed.",
            color = colors.textSecondary,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(voters, key = { it.uid }) { voter ->
                UssadhkCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoleAvatarBadge(role = UserRole.NORMAL_USER, sizeDp = 38)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(voter.voterName, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text(voter.permanentId, color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("✓ Voted", color = UssadhkSuccess, style = MaterialTheme.typography.labelMedium)
                            Text(formatTimestamp(voter.votedAtMillis), color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
