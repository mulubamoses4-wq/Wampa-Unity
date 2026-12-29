package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.StatusCategory
import com.example.data.local.StatusPostEntity
import com.example.ui.CommunitySubTab
import com.example.ui.WampaUiState
import com.example.ui.components.RoleBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGold
import com.example.ui.theme.WampaGoldDark
import com.example.ui.theme.WampaGoldSoft
import com.example.ui.theme.WampaInfoBlue
import com.example.ui.theme.WampaInfoSoft
import com.example.ui.theme.WampaMintTint
import com.example.ui.theme.WampaTealPrimary

@Composable
fun StatusScreen(
    state: WampaUiState,
    onCreatePost: (category: String, title: String, content: String, isPinned: Boolean) -> Unit,
    onLikePost: (Long) -> Unit,
    onOpenBirthdayCircle: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var showNewPostDialog by remember { mutableStateOf(false) }

    val filtered = remember(state.statusPosts, selectedFilter) {
        if (selectedFilter == "ALL") state.statusPosts
        else state.statusPosts.filter { it.category == selectedFilter }
    }
    val pinnedBirthday = state.statusPosts.firstOrNull { it.isPinned && it.category == StatusCategory.BIRTHDAY }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Pinned Birthday Celebration Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenBirthdayCircle() }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_birthday_banner)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_birthday_banner,
                        contentDescription = "Pinned birthday celebration banner",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF063D36).copy(alpha = 0.55f),
                                        Color(0xFF042621).copy(alpha = 0.85f)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(color = WampaGold, shape = RoundedCornerShape(999.dp)) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.PushPin, null, tint = Color(0xFF2B1C00), modifier = Modifier.size(12.dp))
                                        Text(
                                            "PINNED CELEBRATION",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF2B1C00),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    pinnedBirthday?.title ?: "Wampa Birthday Circle",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    pinnedBirthday?.content ?: "Tap to view active contributors and send your birthday share.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // Filter row + New post button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Community Feed", style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = { showNewPostDialog = true },
                    modifier = Modifier.testTag("status_new_post_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Post Update")
                }
            }
            Spacer(Modifier.height(6.dp))
            val chips = listOf(
                "ALL" to "All",
                StatusCategory.BIRTHDAY to "Birthdays",
                StatusCategory.ANNOUNCEMENT to "Announcements",
                StatusCategory.PAYMENT to "Payments",
                StatusCategory.PROMO to "Promos"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(chips) { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { post ->
            StatusPostCard(post = post, onLike = { onLikePost(post.id) })
        }
    }

    if (showNewPostDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(StatusCategory.ANNOUNCEMENT) }
        AlertDialog(
            onDismissRequest = { showNewPostDialog = false },
            title = { Text("Publish Community Status") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            StatusCategory.ANNOUNCEMENT to "Notice",
                            StatusCategory.PROMO to "Promo",
                            StatusCategory.BIRTHDAY to "Birthday"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = category == key,
                                onClick = { category = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Headline") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Message") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) {
                        onCreatePost(category, title, body, category == StatusCategory.BIRTHDAY && state.isAdmin)
                        showNewPostDialog = false
                    }
                }) { Text("Publish") }
            },
            dismissButton = {
                TextButton(onClick = { showNewPostDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StatusPostCard(post: StatusPostEntity, onLike: () -> Unit) {
    val (bg, fg, icon) = when (post.category) {
        StatusCategory.BIRTHDAY -> Triple(WampaGoldSoft, WampaGoldDark, Icons.Rounded.Cake)
        StatusCategory.PAYMENT -> Triple(WampaMintTint, WampaDeepEmerald, Icons.Rounded.Verified)
        StatusCategory.PROMO -> Triple(WampaInfoSoft, WampaInfoBlue, Icons.Rounded.LocalOffer)
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, WampaTealPrimary, Icons.Rounded.Campaign)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                    RoleBadge(post.authorRole)
                }
                StatusPill(post.category, bg, fg)
            }
            Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                post.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    formatTimestamp(post.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = WampaMintTint,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onLike() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = "Celebrate post", tint = WampaTealPrimary, modifier = Modifier.size(16.dp))
                        Text("${post.likesCount}", style = MaterialTheme.typography.labelMedium, color = WampaDeepEmerald)
                    }
                }
            }
        }
    }
}
