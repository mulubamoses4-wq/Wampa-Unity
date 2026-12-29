package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallMissed
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.ActiveCallSession
import com.example.ui.WampaUiState
import com.example.ui.WampaViewModel
import com.example.ui.components.MemberAvatar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.WampaBrightMint
import com.example.ui.theme.WampaDanger
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGold
import com.example.ui.theme.WampaMintTint
import com.example.ui.theme.WampaTealPrimary

@Composable
fun CallsScreen(
    state: WampaUiState,
    onStartCall: (title: String, callType: String, participants: String, isVideo: Boolean) -> Unit
) {
    val context = LocalContext.current
    val me = state.currentMember ?: return
    var pendingCall by remember { mutableStateOf<ActiveCallSession?>(null) }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        pendingCall?.let { call ->
            onStartCall(call.title, call.callType, call.participantNames, call.isVideo)
        }
        pendingCall = null
    }

    fun requestAndLaunchCall(title: String, callType: String, participants: String, isVideo: Boolean) {
        val needed = buildList {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.RECORD_AUDIO)
            }
            if (isVideo && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.CAMERA)
            }
        }
        if (needed.isEmpty()) {
            onStartCall(title, callType, participants, isVideo)
        } else {
            pendingCall = ActiveCallSession(title, callType, participants, isVideo)
            permLauncher.launch(needed.toTypedArray())
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Featured Unity Room Card
        item {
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
                                listOf(WampaDeepEmerald, WampaTealPrimary, Color(0xFF0A4D5E))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Groups, null, tint = WampaGold, modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Unity Room • Live Townhall",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Camera/mic preview, live timer, in-call chat & voting polls",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    requestAndLaunchCall(
                                        title = "Unity Room • Weekly Townhall",
                                        callType = "UNITY_ROOM",
                                        participants = state.members.joinToString(", ") { it.fullName.substringBefore(" ") },
                                        isVideo = true
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WampaBrightMint,
                                    contentColor = Color(0xFF042613)
                                ),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("join_unity_video_room")
                            ) {
                                Icon(Icons.Rounded.Videocam, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Video Room")
                            }
                            OutlinedButton(
                                onClick = {
                                    requestAndLaunchCall(
                                        title = "Unity Room • Audio Huddle",
                                        callType = "UNITY_ROOM",
                                        participants = state.members.joinToString(", ") { it.fullName.substringBefore(" ") },
                                        isVideo = false
                                    )
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Call, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Audio Only")
                            }
                        }
                    }
                }
            }
        }

        // Quick 1-on-1 Call Directory
        item {
            Text("Start 1-on-1 Call", style = MaterialTheme.typography.titleMedium)
        }

        val others = state.members.filter { it.id != me.id }
        items(others, key = { "call_member_${it.id}" }) { member ->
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
                    MemberAvatar(member.fullName, member.avatarColorHex, size = 44.dp, showOnlineDot = true)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(member.fullName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            member.memberCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row {
                        IconButton(onClick = {
                            requestAndLaunchCall(
                                title = member.fullName,
                                callType = "AUDIO",
                                participants = "${me.fullName.substringBefore(" ")}, ${member.fullName.substringBefore(" ")}",
                                isVideo = false
                            )
                        }) {
                            Icon(Icons.Rounded.Call, contentDescription = "Audio call ${member.fullName}", tint = WampaTealPrimary)
                        }
                        IconButton(onClick = {
                            requestAndLaunchCall(
                                title = member.fullName,
                                callType = "VIDEO",
                                participants = "${me.fullName.substringBefore(" ")}, ${member.fullName.substringBefore(" ")}",
                                isVideo = true
                            )
                        }) {
                            Icon(Icons.Rounded.Videocam, contentDescription = "Video call ${member.fullName}", tint = WampaTealPrimary)
                        }
                    }
                }
            }
        }

        // Call History Logs
        item {
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.History, null, tint = MaterialTheme.colorScheme.primary)
                Text("Call History (${state.callLogs.size})", style = MaterialTheme.typography.titleMedium)
            }
        }

        items(state.callLogs, key = { "log_${it.id}" }) { log ->
            val missed = log.status == "MISSED"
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
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (missed) WampaDanger.copy(alpha = 0.12f) else WampaMintTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            when {
                                missed -> Icons.Rounded.CallMissed
                                log.callType == "UNITY_ROOM" -> Icons.Rounded.Groups
                                log.callType == "VIDEO" -> Icons.Rounded.Videocam
                                else -> Icons.Rounded.Call
                            },
                            contentDescription = null,
                            tint = if (missed) WampaDanger else WampaDeepEmerald
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${log.participantNames} • ${formatTimestamp(log.createdAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (missed) {
                        StatusPill("MISSED", WampaDanger.copy(alpha = 0.12f), WampaDanger)
                    } else {
                        Text(
                            WampaViewModel.formatDuration(log.durationSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = WampaTealPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
