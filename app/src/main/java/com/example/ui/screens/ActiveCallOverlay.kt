package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.ActiveCallSession
import com.example.ui.WampaUiState
import com.example.ui.WampaViewModel
import com.example.ui.components.MemberAvatar
import com.example.ui.theme.WampaBrightMint
import com.example.ui.theme.WampaDanger
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGold
import com.example.ui.theme.WampaTealPrimary
import kotlinx.coroutines.delay

@Composable
fun ActiveCallOverlay(
    session: ActiveCallSession,
    state: WampaUiState,
    onEndCall: (durationSeconds: Int) -> Unit,
    onSendChatMessage: (threadId: String, text: String, imageUri: Uri?) -> Unit,
    onCreatePoll: (roomTitle: String, question: String, optA: String, optB: String) -> Unit,
    onVotePoll: (pollId: Long, pickA: Boolean) -> Unit
) {
    val context = LocalContext.current
    val me = state.currentMember ?: return
    val hasCameraPerm = remember {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    var secondsElapsed by remember { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isVideoOn by remember { mutableStateOf(session.isVideo && hasCameraPerm) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var openPanel by remember { mutableStateOf<String?>(null) } // "CHAT" or "POLLS"

    BackHandler {
        if (openPanel != null) openPanel = null else onEndCall(secondsElapsed)
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            secondsElapsed++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A2420), Color(0xFF071715), Color(0xFF050E0D)))
            )
            .safeDrawingPadding()
    ) {
        // Real CameraX Preview when video is ON & permission granted
        if (isVideoOn && hasCameraPerm) {
            CameraPreviewSurface(
                useFrontCamera = useFrontCamera,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
            )
        } else {
            // Clean Unity Room avatar center fallback
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MemberAvatar(me.fullName, me.avatarColorHex, size = 104.dp)
                Text(
                    session.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    if (session.isVideo && !hasCameraPerm) "Camera permission not granted — Audio active"
                    else if (!isVideoOn) "Camera off • Audio active"
                    else "Connected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.members.take(4).forEach { member ->
                        MemberAvatar(member.fullName, member.avatarColorHex, size = 38.dp, showOnlineDot = true)
                    }
                }
            }
        }

        // Top Call Status Bar
        Surface(
            color = Color.Black.copy(alpha = 0.45f),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(WampaBrightMint)
                )
                Column {
                    Text(
                        session.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    Text(
                        "LIVE • ${WampaViewModel.formatDuration(secondsElapsed)} • ${if (isMuted) "Muted" else "Mic Live"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WampaGold
                    )
                }
            }
        }

        // Slide-up In-Call Chat or Voting Polls Drawer
        AnimatedVisibility(
            visible = openPanel != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 104.dp, start = 12.dp, end = 12.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
            ) {
                when (openPanel) {
                    "CHAT" -> InCallChatPanel(
                        state = state,
                        onClose = { openPanel = null },
                        onSend = { text -> onSendChatMessage("group_unity", text, null) }
                    )
                    "POLLS" -> InCallPollsPanel(
                        roomTitle = session.title,
                        state = state,
                        onClose = { openPanel = null },
                        onCreatePoll = onCreatePoll,
                        onVotePoll = onVotePoll
                    )
                }
            }
        }

        // Bottom Call Controls Bar
        Surface(
            color = Color.Black.copy(alpha = 0.65f),
            shape = RoundedCornerShape(32.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp, start = 12.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isMuted) Color.White else Color.White.copy(alpha = 0.16f))
                        .testTag("call_mute_toggle")
                ) {
                    Icon(
                        if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = "Toggle mute",
                        tint = if (isMuted) Color.Black else Color.White
                    )
                }

                IconButton(
                    onClick = { if (hasCameraPerm) isVideoOn = !isVideoOn },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (!isVideoOn) Color.White else Color.White.copy(alpha = 0.16f))
                        .testTag("call_video_toggle")
                ) {
                    Icon(
                        if (isVideoOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        contentDescription = "Toggle camera",
                        tint = if (!isVideoOn) Color.Black else Color.White
                    )
                }

                if (isVideoOn && hasCameraPerm) {
                    IconButton(
                        onClick = { useFrontCamera = !useFrontCamera },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(Icons.Rounded.Cameraswitch, contentDescription = "Switch camera", tint = Color.White)
                    }
                }

                IconButton(
                    onClick = { openPanel = if (openPanel == "CHAT") null else "CHAT" },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (openPanel == "CHAT") WampaTealPrimary else Color.White.copy(alpha = 0.16f))
                        .testTag("call_chat_button")
                ) {
                    Icon(Icons.Rounded.ChatBubble, contentDescription = "In-call chat", tint = Color.White)
                }

                IconButton(
                    onClick = { openPanel = if (openPanel == "POLLS") null else "POLLS" },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (openPanel == "POLLS") WampaGold else Color.White.copy(alpha = 0.16f))
                        .testTag("call_polls_button")
                ) {
                    Icon(
                        Icons.Rounded.Poll,
                        contentDescription = "Voting polls",
                        tint = if (openPanel == "POLLS") Color(0xFF2B1C00) else Color.White
                    )
                }

                IconButton(
                    onClick = { onEndCall(secondsElapsed) },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(WampaDanger)
                        .testTag("call_end_button")
                ) {
                    Icon(Icons.Rounded.CallEnd, contentDescription = "End call", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewSurface(
    useFrontCamera: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(useFrontCamera) {
        val future = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null
        future.addListener({
            try {
                provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                provider?.unbindAll()
                provider?.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) {
                // Gracefully ignore when device/emulator lacks a camera sensor
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            try {
                provider?.unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

@Composable
private fun InCallChatPanel(
    state: WampaUiState,
    onClose: () -> Unit,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val groupMsgs = state.messages.filter { it.threadId == "group_unity" }.takeLast(12)

    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("In-Call Unity Chat", style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Close chat panel") }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(groupMsgs, key = { it.id }) { msg ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = WampaTealPrimary, fontWeight = FontWeight.Bold)
                        Text(msg.text, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Send message to room…") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSend(draft)
                        draft = ""
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(WampaTealPrimary)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send in-call message", tint = Color.White)
            }
        }
    }
}

@Composable
private fun InCallPollsPanel(
    roomTitle: String,
    state: WampaUiState,
    onClose: () -> Unit,
    onCreatePoll: (roomTitle: String, question: String, optA: String, optB: String) -> Unit,
    onVotePoll: (pollId: Long, pickA: Boolean) -> Unit
) {
    val meId = state.currentMember?.id ?: -1L
    var showCreate by remember { mutableStateOf(false) }
    var question by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("Yes") }
    var optB by remember { mutableStateOf("No") }

    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Quick Voting Polls", style = MaterialTheme.typography.titleMedium)
            Row {
                IconButton(onClick = { showCreate = !showCreate }) {
                    Icon(Icons.Rounded.Add, contentDescription = "New poll")
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close polls panel")
                }
            }
        }

        if (showCreate) {
            OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Poll Question") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Button(
                onClick = {
                    if (question.isNotBlank()) {
                        onCreatePoll(roomTitle, question, optA, optB)
                        question = ""
                        showCreate = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Launch Poll") }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.polls, key = { it.id }) { poll ->
                val total = (poll.votesA + poll.votesB).coerceAtLeast(1)
                val pctA = poll.votesA.toFloat() / total
                val voted = poll.votedIds().contains(meId)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(poll.question, style = MaterialTheme.typography.titleSmall)
                        LinearProgressIndicator(
                            progress = { pctA },
                            color = WampaTealPrimary,
                            trackColor = WampaGold.copy(alpha = 0.35f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { onVotePoll(poll.id, true) },
                                enabled = !voted,
                                colors = ButtonDefaults.buttonColors(containerColor = WampaDeepEmerald),
                                modifier = Modifier.weight(1f)
                            ) { Text("${poll.optionA} (${poll.votesA})", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(
                                onClick = { onVotePoll(poll.id, false) },
                                enabled = !voted,
                                modifier = Modifier.weight(1f)
                            ) { Text("${poll.optionB} (${poll.votesB})", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }
    }
}
