package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CycleStatus
import com.example.data.local.MemberEntity
import com.example.ui.WampaUiState
import com.example.ui.components.MemberAvatar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatMoney
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGold
import com.example.ui.theme.WampaGoldDark
import com.example.ui.theme.WampaGoldSoft
import com.example.ui.theme.WampaMintTint
import com.example.ui.theme.WampaTealPrimary
import kotlinx.coroutines.delay

@Composable
fun BirthdayCircleTab(
    state: WampaUiState,
    onMarkPaid: (cycleId: Long, member: MemberEntity?) -> Unit,
    onReleasePayout: (cycleId: Long) -> Unit,
    onActivateCycle: (cycleId: Long) -> Unit
) {
    val me = state.currentMember ?: return
    val activeCycle = state.activeBirthdayCycle

    var nowEpoch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowEpoch = System.currentTimeMillis()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (activeCycle != null) {
            val paidIds = activeCycle.paidMemberIds()
            val progress = if (activeCycle.targetAmount > 0) {
                (activeCycle.collectedAmount / activeCycle.targetAmount).toFloat().coerceIn(0f, 1f)
            } else 0f
            val iPaid = paidIds.contains(me.id)

            // Active recipient hero card with live countdown
            item {
                val animProgress by animateFloatAsState(progress, label = "cycle_progress")
                Card(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(WampaDeepEmerald, Color(0xFF0E6E5E), Color(0xFF8C620B))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    "CYCLE #${activeCycle.cycleNumber} • ${activeCycle.status}",
                                    WampaGold,
                                    Color(0xFF2B1C00)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Schedule, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text(
                                        countdownLabel(activeCycle.targetEpochMillis - nowEpoch),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Rounded.Cake, null, tint = WampaGold, modifier = Modifier.size(34.dp))
                                Column {
                                    Text(
                                        activeCycle.recipientName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White
                                    )
                                    Text(
                                        "${activeCycle.recipientCode} • Birthday: ${activeCycle.birthdayDateLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { animProgress },
                                color = WampaGold,
                                trackColor = Color.White.copy(alpha = 0.25f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${formatMoney(activeCycle.collectedAmount)} collected",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WampaGold
                                )
                                Text(
                                    "Target ${formatMoney(activeCycle.targetAmount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onMarkPaid(activeCycle.id, null) },
                                    enabled = !iPaid,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WampaGold,
                                        contentColor = Color(0xFF2B1C00)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("birthday_contribute_button")
                                ) {
                                    Icon(
                                        if (iPaid) Icons.Rounded.CheckCircle else Icons.Rounded.VolunteerActivism,
                                        null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (iPaid) "Paid!" else "Pay ${formatMoney(activeCycle.contributionPerMember)}")
                                }
                                if (state.isAdmin && activeCycle.status == CycleStatus.ACTIVE) {
                                    OutlinedButton(
                                        onClick = { onReleasePayout(activeCycle.id) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("birthday_release_payout")
                                    ) {
                                        Text("Release Payout")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Paid vs Pending member checklist
            item {
                Text(
                    "Contribution Status (${paidIds.size} Paid • ${state.members.size - paidIds.size} Pending)",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(state.members, key = { it.id }) { member ->
                val isPaid = paidIds.contains(member.id)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MemberAvatar(member.fullName, member.avatarColorHex, size = 40.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(member.fullName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${member.memberCode} • Share ${formatMoney(activeCycle.contributionPerMember)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isPaid) {
                            StatusPill("PAID", WampaMintTint, WampaDeepEmerald)
                        } else if (state.isAdmin) {
                            TextButton(onClick = { onMarkPaid(activeCycle.id, member) }) {
                                Text("Mark Paid")
                            }
                        } else {
                            StatusPill("PENDING", WampaGoldSoft, WampaGoldDark)
                        }
                    }
                }
            }
        }

        // Permanent Cycle History (Past & Upcoming)
        item {
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.History, null, tint = MaterialTheme.colorScheme.primary)
                Text("Past & Upcoming Cycles", style = MaterialTheme.typography.titleMedium)
            }
        }

        items(state.birthdayCycles, key = { it.id }) { cycle ->
            val (bg, fg) = when (cycle.status) {
                CycleStatus.COMPLETED -> WampaMintTint to WampaDeepEmerald
                CycleStatus.ACTIVE -> WampaGoldSoft to WampaGoldDark
                else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Cycle #${cycle.cycleNumber} • ${cycle.recipientName}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "${cycle.birthdayDateLabel} • ${formatMoney(cycle.collectedAmount)} / ${formatMoney(cycle.targetAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (state.isAdmin && cycle.status == CycleStatus.UPCOMING) {
                            TextButton(onClick = { onActivateCycle(cycle.id) }) {
                                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                                Text("Start")
                            }
                        }
                        StatusPill(cycle.status, bg, fg)
                    }
                }
            }
        }
    }
}

private fun countdownLabel(remainingMillis: Long): String {
    if (remainingMillis <= 0L) return "Due Today!"
    val totalSec = remainingMillis / 1000L
    val days = totalSec / 86400L
    val hours = (totalSec % 86400L) / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return "${days}d %02dh %02dm %02ds".format(hours, mins, secs)
}
