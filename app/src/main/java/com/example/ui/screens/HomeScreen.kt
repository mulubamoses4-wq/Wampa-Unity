package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MarketplaceItemEntity
import com.example.data.local.SavingsPots
import com.example.data.local.TxStatus
import com.example.ui.CommunitySubTab
import com.example.ui.WampaUiState
import com.example.ui.components.InteractiveSavingsTrendChart
import com.example.ui.components.MarketProductImage
import com.example.ui.components.StatusPill
import com.example.ui.components.formatMoney
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.WampaBrightMint
import com.example.ui.theme.WampaDanger
import com.example.ui.theme.WampaDangerSoft
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGold
import com.example.ui.theme.WampaGoldDark
import com.example.ui.theme.WampaGoldSoft
import com.example.ui.theme.WampaMintTint
import com.example.ui.theme.WampaTealPrimary

@Composable
fun HomeScreen(
    state: WampaUiState,
    onDepositClick: () -> Unit,
    onOpenDigitalId: () -> Unit,
    onOpenCommunity: (CommunitySubTab) -> Unit,
    onUpdatePotTargets: (emergency: Double, business: Double, personal: Double) -> Unit
) {
    val me = state.currentMember ?: return
    var showEditGoals by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Real-time Savings Hero Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(WampaDeepEmerald, WampaTealPrimary, Color(0xFF0A6B58))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Hello, ${me.fullName.substringBefore(" ")}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    "${me.memberCode} • @${me.username}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WampaGold
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onOpenDigitalId() }
                                    .testTag("home_digital_id_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Badge, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text("ID Card", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "Approved Savings Balance",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = formatMoney(state.myTotalSavings),
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            if (state.myPendingAmount > 0.0) {
                                Surface(
                                    color = WampaGold.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        "+ ${formatMoney(state.myPendingAmount)} pending Admin approval",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFECC0),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onDepositClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WampaBrightMint,
                                    contentColor = Color(0xFF042613)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(48.dp)
                                    .testTag("home_deposit_button")
                            ) {
                                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Deposit / Proof", fontWeight = FontWeight.Bold)
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenCommunity(CommunitySubTab.LEDGER) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AccountBalanceWallet, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ledger", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Admin Pending Approvals Banner
        if (state.isAdmin && state.pendingApprovals.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = WampaGoldSoft),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCommunity(CommunitySubTab.LEDGER) }
                        .testTag("admin_pending_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(WampaGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, null, tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${state.pendingApprovals.size} Deposit Proofs Awaiting Review",
                                style = MaterialTheme.typography.titleSmall,
                                color = WampaGoldDark
                            )
                            Text(
                                "Tap to inspect receipts & approve into union ledger",
                                style = MaterialTheme.typography.bodySmall,
                                color = WampaGoldDark.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Ledger",
                            tint = WampaGoldDark
                        )
                    }
                }
            }
        }

        // Interactive Savings Growth Trend Chart
        item {
            var showUnionTrend by remember { mutableStateOf(false) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !showUnionTrend,
                        onClick = { showUnionTrend = false },
                        label = { Text("My Savings") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WampaMintTint,
                            selectedLabelColor = WampaDeepEmerald
                        )
                    )
                    FilterChip(
                        selected = showUnionTrend,
                        onClick = { showUnionTrend = true },
                        label = { Text("Union Total") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WampaMintTint,
                            selectedLabelColor = WampaDeepEmerald
                        )
                    )
                }
                InteractiveSavingsTrendChart(
                    transactions = if (showUnionTrend) state.transactions else state.transactions.filter { it.memberId == me.id },
                    title = if (showUnionTrend) "Union Savings Trend" else "My Savings Trend"
                )
            }
        }

        // Goal-based savings pots
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Savings, null, tint = MaterialTheme.colorScheme.primary)
                        Text("Savings Goal Pots", style = MaterialTheme.typography.titleMedium)
                    }
                    IconButton(onClick = { showEditGoals = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit savings goals", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                SavingsPotCard(
                    title = "Emergency Fund",
                    icon = Icons.Rounded.HealthAndSafety,
                    accent = WampaTealPrimary,
                    saved = state.myPotBalance(SavingsPots.EMERGENCY),
                    target = me.emergencyTarget
                )
                SavingsPotCard(
                    title = "Business Growth",
                    icon = Icons.Rounded.BusinessCenter,
                    accent = WampaGold,
                    saved = state.myPotBalance(SavingsPots.BUSINESS),
                    target = me.businessTarget
                )
                SavingsPotCard(
                    title = "Personal Goals",
                    icon = Icons.Rounded.Person,
                    accent = Color(0xFF2A6B84),
                    saved = state.myPotBalance(SavingsPots.PERSONAL),
                    target = me.personalTarget
                )
            }
        }

        // Active Birthday Contribution Circle Summary
        state.activeBirthdayCycle?.let { cycle ->
            item {
                val progress = if (cycle.targetAmount > 0) (cycle.collectedAmount / cycle.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
                val animProgress by animateFloatAsState(progress, label = "bday_progress")
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCommunity(CommunitySubTab.BIRTHDAY) }
                        .testTag("home_birthday_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(WampaGoldSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Cake, null, tint = WampaGoldDark, modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text(
                                        "Birthday Circle #${cycle.cycleNumber}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        "Next: ${cycle.recipientName} • ${cycle.birthdayDateLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusPill(
                                "${cycle.paidMemberIds().size}/${state.members.size} PAID",
                                WampaMintTint,
                                WampaDeepEmerald
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animProgress },
                            color = WampaGold,
                            trackColor = WampaGoldSoft,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${formatMoney(cycle.collectedAmount)} collected",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Goal ${formatMoney(cycle.targetAmount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Marketplace Highlights
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Marketplace Highlights", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { onOpenCommunity(CommunitySubTab.MARKET) }) {
                        Text("See all")
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.marketItems.take(5), key = { it.id }) { item ->
                        MarketHighlightCard(item) {
                            onOpenCommunity(CommunitySubTab.MARKET)
                        }
                    }
                }
            }
        }

        // Recent personal transactions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.ReceiptLong, null, tint = MaterialTheme.colorScheme.primary)
                    Text("My Recent Deposits", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = { onOpenCommunity(CommunitySubTab.LEDGER) }) {
                    Text("Full Ledger")
                }
            }
        }

        val myTxs = state.transactions.filter { it.memberId == me.id }.take(5)
        if (myTxs.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No deposits yet. Tap 'Deposit / Proof' above to upload your first savings receipt!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(myTxs, key = { it.id }) { tx ->
                val (bg, fg) = when (tx.status) {
                    TxStatus.APPROVED -> WampaMintTint to WampaDeepEmerald
                    TxStatus.REJECTED -> WampaDangerSoft to WampaDanger
                    else -> WampaGoldSoft to WampaGoldDark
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${SavingsPots.label(tx.pot)} Pot • ${tx.transactionId}",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                formatTimestamp(tx.createdAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                formatMoney(tx.amount),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(tx.status, bg, fg)
                        }
                    }
                }
            }
        }
    }

    if (showEditGoals) {
        var em by remember { mutableStateOf(me.emergencyTarget.toInt().toString()) }
        var biz by remember { mutableStateOf(me.businessTarget.toInt().toString()) }
        var per by remember { mutableStateOf(me.personalTarget.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { showEditGoals = false },
            title = { Text("Edit Savings Pot Goals") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = em,
                        onValueChange = { em = it.filter(Char::isDigit) },
                        label = { Text("Emergency Target ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = biz,
                        onValueChange = { biz = it.filter(Char::isDigit) },
                        label = { Text("Business Target ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = per,
                        onValueChange = { per = it.filter(Char::isDigit) },
                        label = { Text("Personal Target ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdatePotTargets(
                        em.toDoubleOrNull() ?: me.emergencyTarget,
                        biz.toDoubleOrNull() ?: me.businessTarget,
                        per.toDoubleOrNull() ?: me.personalTarget
                    )
                    showEditGoals = false
                }) { Text("Save Goals") }
            },
            dismissButton = {
                TextButton(onClick = { showEditGoals = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SavingsPotCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    saved: Double,
    target: Double
) {
    val pct = if (target > 0) (saved / target).toFloat().coerceIn(0f, 1f) else 0f
    val animPct by animateFloatAsState(pct, label = title)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${(pct * 100).toInt()}% of ${formatMoney(target)} goal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    formatMoney(saved),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            LinearProgressIndicator(
                progress = { animPct },
                color = accent,
                trackColor = accent.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }
    }
}

@Composable
private fun MarketHighlightCard(item: MarketplaceItemEntity, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(172.dp)
            .clickable { onClick() }
    ) {
        Column {
            MarketProductImage(
                item = item,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    formatMoney(item.price),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "by ${item.sellerName.substringBefore(" ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
