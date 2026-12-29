package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.MemberEntity
import com.example.data.local.Roles
import com.example.ui.components.MemberAvatar
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGold
import com.example.ui.theme.WampaTealPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DigitalIdCardDialog(
    member: MemberEntity,
    isCurrentUser: Boolean,
    onDismiss: () -> Unit,
    onLogout: () -> Unit,
    onMessageMember: () -> Unit
) {
    val context = LocalContext.current
    val joinedFmt = SimpleDateFormat("MMM yyyy", Locale.US).format(Date(member.joinedAt))
    val shareText = buildString {
        appendLine("Wampa Unity • Member Digital ID")
        appendLine("Name: ${member.fullName}")
        appendLine("Member Code: ${member.memberCode}")
        appendLine("Username: @${member.username}")
        appendLine("Role: ${member.role}")
        appendLine("Birthday: ${member.birthdayLabel}")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Emerald-Gold ID Card Hero
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(WampaDeepEmerald, WampaTealPrimary, Color(0xFF0A6E5C))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(WampaGold)
                                )
                                Text(
                                    "WAMPA UNITY DIGITAL ID",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WampaGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Close ID card",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .border(2.dp, WampaGold, CircleShape)
                                    .padding(2.dp)
                            ) {
                                MemberAvatar(
                                    name = member.fullName,
                                    colorHex = member.avatarColorHex,
                                    size = 64.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    member.fullName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    "@${member.username}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    color = if (member.role == Roles.ADMIN) WampaGold else Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (member.role == Roles.ADMIN) {
                                            Icon(
                                                Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = Color(0xFF2B1C00),
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Text(
                                            member.role,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (member.role == Roles.ADMIN) Color(0xFF2B1C00) else Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Surface(
                            color = Color.Black.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "UNIQUE MEMBER CODE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                    Text(
                                        member.memberCode,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = WampaGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "SINCE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                    Text(
                                        joinedFmt,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Details & Actions
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        member.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Cake,
                            contentDescription = null,
                            tint = WampaGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "Birthday: ${member.birthdayLabel}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Wampa Unity Member ID • ${member.memberCode}")
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Member ID"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_id_button")
                        ) {
                            Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Share ID")
                        }

                        if (isCurrentUser) {
                            OutlinedButton(
                                onClick = onLogout,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("logout_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Sign Out")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onMessageMember,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Message")
                            }
                        }
                    }
                }
            }
        }
    }
}
