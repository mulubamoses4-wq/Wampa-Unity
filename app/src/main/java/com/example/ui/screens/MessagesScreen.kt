package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ChatMessageEntity
import com.example.data.local.WampaDatabase
import com.example.ui.WampaUiState
import com.example.ui.components.MemberAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGoldDark
import com.example.ui.theme.WampaMintTint
import com.example.ui.theme.WampaOutgoingLight
import com.example.ui.theme.WampaReminderBg
import com.example.ui.theme.WampaTealPrimary
import java.io.File

@Composable
fun MessagesScreen(
    state: WampaUiState,
    activeThreadId: String?,
    onSelectThread: (String?) -> Unit,
    onSendMessage: (threadId: String, text: String, imageUri: Uri?) -> Unit,
    onSendReminder: (threadId: String) -> Unit
) {
    val me = state.currentMember ?: return

    if (activeThreadId != null) {
        BackHandler { onSelectThread(null) }
        val threadTitle = if (activeThreadId == "group_unity") {
            "Wampa Unity Group"
        } else {
            val other = state.members.firstOrNull {
                it.id != me.id && WampaDatabase.threadKey(me.id, it.id) == activeThreadId
            }
            other?.fullName ?: "Direct Chat"
        }
        val threadSubtitle = if (activeThreadId == "group_unity") {
            "${state.members.size} members • Cooperative chat"
        } else {
            "End-to-end local thread"
        }
        val threadMessages = state.messages.filter { it.threadId == activeThreadId }

        ChatConversationView(
            threadId = activeThreadId,
            title = threadTitle,
            subtitle = threadSubtitle,
            currentMemberId = me.id,
            messages = threadMessages,
            onBack = { onSelectThread(null) },
            onSend = { text, img -> onSendMessage(activeThreadId, text, img) },
            onSendReminder = { onSendReminder(activeThreadId) }
        )
        return
    }

    // Thread Directory List
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Community & Direct Chats",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }

        // Pinned Group Chat
        item {
            val lastGroup = state.messages.lastOrNull { it.threadId == "group_unity" }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectThread("group_unity") }
                    .testTag("chat_group_unity")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(WampaDeepEmerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Wampa Unity Group", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (lastGroup != null) {
                                Text(
                                    formatTimestamp(lastGroup.createdAt).substringAfter(", "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WampaTealPrimary
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            lastGroup?.text ?: "Tap to start chatting with the union",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            Text(
                "Direct Messages (1-on-1)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        val others = state.members.filter { it.id != me.id }
        items(others, key = { it.id }) { member ->
            val key = WampaDatabase.threadKey(me.id, member.id)
            val lastDm = state.messages.lastOrNull { it.threadId == key }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectThread(key) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MemberAvatar(
                        name = member.fullName,
                        colorHex = member.avatarColorHex,
                        size = 46.dp,
                        showOnlineDot = true
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(member.fullName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                member.memberCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            lastDm?.text ?: "Start a 1-on-1 conversation",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatConversationView(
    threadId: String,
    title: String,
    subtitle: String,
    currentMemberId: Long,
    messages: List<ChatMessageEntity>,
    onBack: () -> Unit,
    onSend: (String, Uri?) -> Unit,
    onSendReminder: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var attachedImage by remember { mutableStateOf<Uri?>(null) }
    val listState = rememberLazyListState()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) attachedImage = uri }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAE6DF))
    ) {
        // Chat sub-header
        Surface(
            color = WampaMintTint,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to chats", tint = WampaDeepEmerald)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = WampaDeepEmerald, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = WampaDeepEmerald.copy(alpha = 0.78f))
                }
                IconButton(onClick = onSendReminder, modifier = Modifier.testTag("chat_reminder_button")) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = "Send automated reminder", tint = WampaGoldDark)
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                when {
                    msg.isSystemReminder -> {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(
                                color = WampaReminderBg,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WampaGoldDark,
                                    modifier = Modifier
                                        .widthIn(max = 310.dp)
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    else -> {
                        val isMine = msg.senderId == currentMemberId
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                color = if (isMine) WampaOutgoingLight else Color.White,
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isMine) 16.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 16.dp
                                ),
                                shadowElevation = 1.dp,
                                modifier = Modifier.widthIn(max = 290.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    if (!isMine && threadId == "group_unity") {
                                        Text(
                                            "${msg.senderName} (${msg.senderCode})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WampaTealPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(2.dp))
                                    }
                                    if (!msg.imagePath.isNullOrBlank() && File(msg.imagePath).exists()) {
                                        AsyncImage(
                                            model = File(msg.imagePath),
                                            contentDescription = "Chat photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(4f / 3f)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Spacer(Modifier.height(6.dp))
                                    }
                                    if (msg.text.isNotBlank()) {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF111B21)
                                        )
                                    }
                                    Text(
                                        text = formatTimestamp(msg.createdAt).substringAfter(", "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF667781),
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Attached image preview
        attachedImage?.let { uri ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = uri,
                    contentDescription = "Attachment preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Text("Photo ready to send", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Text(
                    "Remove",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.clickable { attachedImage = null }
                )
            }
        }

        // Composer bar
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Attach image", tint = WampaTealPrimary)
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Type a message…") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WampaTealPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        if (draft.isNotBlank() || attachedImage != null) {
                            onSend(draft, attachedImage)
                            draft = ""
                            attachedImage = null
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(WampaTealPrimary)
                        .testTag("chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = Color.White)
                }
            }
        }
    }
}
