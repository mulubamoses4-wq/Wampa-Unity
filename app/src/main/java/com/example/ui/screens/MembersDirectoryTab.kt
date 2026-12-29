package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.MemberEntity
import com.example.ui.WampaUiState
import com.example.ui.components.MemberAvatar
import com.example.ui.components.RoleBadge
import com.example.ui.theme.WampaGold
import com.example.ui.theme.WampaTealPrimary

@Composable
fun MembersDirectoryTab(
    state: WampaUiState,
    onOpenMemberId: (MemberEntity) -> Unit,
    onMessageMember: (Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val meId = state.currentMember?.id

    val filtered = remember(state.members, query) {
        if (query.isBlank()) state.members
        else state.members.filter {
            it.fullName.contains(query, ignoreCase = true) ||
                it.memberCode.contains(query, ignoreCase = true) ||
                it.username.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                placeholder = { Text("Search name, @username, or WU code…") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filtered, key = { it.id }) { member ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMemberId(member) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MemberAvatar(
                        name = member.fullName,
                        colorHex = member.avatarColorHex,
                        size = 48.dp,
                        showOnlineDot = true
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(member.fullName, style = MaterialTheme.typography.titleSmall)
                            RoleBadge(member.role)
                        }
                        Text(
                            "${member.memberCode} • @${member.username}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Cake, null, tint = WampaGold, modifier = Modifier.size(14.dp))
                            Text(
                                "Birthday: ${member.birthdayLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { onOpenMemberId(member) }) {
                            Icon(Icons.Rounded.Badge, contentDescription = "View ID card", tint = WampaTealPrimary)
                        }
                        if (member.id != meId) {
                            IconButton(onClick = { onMessageMember(member.id) }) {
                                Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "Message member", tint = WampaTealPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
