package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ExportPrintHelper
import com.example.data.local.SavingsPots
import com.example.data.local.SavingsTransactionEntity
import com.example.data.local.TxStatus
import com.example.ui.WampaUiState
import com.example.ui.components.InteractiveActivityBarChart
import com.example.ui.components.InteractiveFundDistributionDonut
import com.example.ui.components.StatusPill
import com.example.ui.components.buildPotFlowBars
import com.example.ui.components.buildUnionDonutSlices
import com.example.ui.components.formatMoney
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.WampaDanger
import com.example.ui.theme.WampaDangerSoft
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGoldDark
import com.example.ui.theme.WampaGoldSoft
import com.example.ui.theme.WampaInfoBlue
import com.example.ui.theme.WampaInfoSoft
import com.example.ui.theme.WampaMintTint
import com.example.ui.theme.WampaTealPrimary
import java.io.File

@Composable
fun AccountingLedgerTab(
    state: WampaUiState,
    onReviewDeposit: (txId: Long, approve: Boolean) -> Unit
) {
    val context = LocalContext.current
    var inspectingTx by remember { mutableStateOf<SavingsTransactionEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 2x2 Union Treasury Summary Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LedgerMetricCard(
                        title = "Total Union Funds",
                        value = formatMoney(state.totalUnionFunds),
                        container = WampaMintTint,
                        accent = WampaDeepEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    LedgerMetricCard(
                        title = "Individual Savings",
                        value = formatMoney(state.totalApprovedSavingsAll),
                        container = MaterialTheme.colorScheme.surface,
                        accent = WampaTealPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LedgerMetricCard(
                        title = "Birthday Pool",
                        value = formatMoney(state.totalBirthdayCollectedAll),
                        container = WampaGoldSoft,
                        accent = WampaGoldDark,
                        modifier = Modifier.weight(1f)
                    )
                    LedgerMetricCard(
                        title = "Market Sales",
                        value = formatMoney(state.totalMarketSalesAll),
                        container = WampaInfoSoft,
                        accent = WampaInfoBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Interactive Union Fund Distribution & Flow Charts
        item {
            InteractiveFundDistributionDonut(
                slices = buildUnionDonutSlices(
                    totalSavings = state.totalApprovedSavingsAll,
                    totalBirthday = state.totalBirthdayCollectedAll,
                    totalMarket = state.totalMarketSalesAll
                )
            )
        }
        item {
            InteractiveActivityBarChart(
                bars = buildPotFlowBars(state.transactions),
                title = "Savings Pot Flow (Approved vs Pending)"
            )
        }

        // Export CSV & Printable Statement Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        ExportPrintHelper.shareCsv(
                            context = context,
                            transactions = state.transactions,
                            cycles = state.birthdayCycles,
                            orders = state.marketOrders
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_csv_button")
                ) {
                    Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export CSV")
                }
                OutlinedButton(
                    onClick = {
                        val me = state.currentMember
                        ExportPrintHelper.printStatement(
                            context = context,
                            memberLabel = if (me != null) "${me.fullName} (${me.memberCode})" else "Wampa Unity",
                            totalUnionFunds = state.totalUnionFunds,
                            totalApprovedSavings = state.totalApprovedSavingsAll,
                            totalBirthdayCollected = state.totalBirthdayCollectedAll,
                            totalMarketSales = state.totalMarketSalesAll,
                            transactions = state.transactions,
                            cycles = state.birthdayCycles,
                            orders = state.marketOrders
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("print_statement_button")
                ) {
                    Icon(Icons.Rounded.Print, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Print PDF")
                }
            }
        }

        // Admin Pending Deposit Approval Queue
        if (state.isAdmin && state.pendingApprovals.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, null, tint = WampaGoldDark)
                    Text(
                        "Pending Approval Queue (${state.pendingApprovals.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = WampaGoldDark
                    )
                }
            }

            items(state.pendingApprovals, key = { "pending_${it.id}" }) { tx ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = WampaGoldSoft.copy(alpha = 0.65f)),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${tx.memberName} (${tx.memberCode})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${tx.transactionId} • ${SavingsPots.label(tx.pot)} Pot",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WampaGoldDark
                                )
                            }
                            Text(
                                formatMoney(tx.amount),
                                style = MaterialTheme.typography.titleMedium,
                                color = WampaDeepEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (tx.note.isNotBlank()) {
                            Text(tx.note, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!tx.receiptImagePath.isNullOrBlank() || !tx.receiptBase64.isNullOrBlank()) {
                                OutlinedButton(onClick = { inspectingTx = tx }) {
                                    Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Receipt")
                                }
                            }
                            Button(
                                onClick = { onReviewDeposit(tx.id, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = WampaTealPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("approve_tx_${tx.id}")
                            ) {
                                Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve")
                            }
                            OutlinedButton(
                                onClick = { onReviewDeposit(tx.id, false) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WampaDanger),
                                modifier = Modifier.testTag("reject_tx_${tx.id}")
                            ) {
                                Icon(Icons.Rounded.Close, null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Complete Transparent Savings Ledger
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.AccountBalance, null, tint = MaterialTheme.colorScheme.primary)
                Text("Full Savings Ledger (${state.transactions.size})", style = MaterialTheme.typography.titleMedium)
            }
        }

        items(state.transactions, key = { "ledger_${it.id}" }) { tx ->
            val (bg, fg) = when (tx.status) {
                TxStatus.APPROVED -> WampaMintTint to WampaDeepEmerald
                TxStatus.REJECTED -> WampaDangerSoft to WampaDanger
                else -> WampaGoldSoft to WampaGoldDark
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !tx.receiptImagePath.isNullOrBlank() || !tx.receiptBase64.isNullOrBlank()) {
                        inspectingTx = tx
                    }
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
                            "${tx.memberName} • ${SavingsPots.label(tx.pot)}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "${tx.transactionId} • ${formatTimestamp(tx.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            formatMoney(tx.amount),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill(tx.status, bg, fg)
                    }
                }
            }
        }
    }

    inspectingTx?.let { tx ->
        AlertDialog(
            onDismissRequest = { inspectingTx = null },
            title = { Text("Payment Proof • ${tx.transactionId}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${tx.memberName} (${tx.memberCode}) • ${formatMoney(tx.amount)}")
                    val fileExists = !tx.receiptImagePath.isNullOrBlank() && File(tx.receiptImagePath).exists()
                    if (fileExists) {
                        AsyncImage(
                            model = File(tx.receiptImagePath!!),
                            contentDescription = "Uploaded receipt screenshot",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(3f / 4f)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else if (!tx.receiptBase64.isNullOrBlank()) {
                        val bmp = remember(tx.receiptBase64) {
                            runCatching {
                                val bytes = Base64.decode(tx.receiptBase64, Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            }.getOrNull()
                        }
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Decoded Base64 payment receipt",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(3f / 4f)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectingTx = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun LedgerMetricCard(
    title: String,
    value: String,
    container: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = container,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = accent.copy(alpha = 0.85f)
            )
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
