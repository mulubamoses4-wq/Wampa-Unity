package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.MarketOrderEntity
import com.example.data.local.MarketplaceItemEntity
import com.example.data.local.MemberEntity
import com.example.ui.CommunitySubTab
import com.example.ui.WampaUiState

@Composable
fun CommunitiesScreen(
    state: WampaUiState,
    selectedSubTab: CommunitySubTab,
    onSelectSubTab: (CommunitySubTab) -> Unit,
    onMarkBirthdayPaid: (cycleId: Long, member: MemberEntity?) -> Unit,
    onReleasePayout: (cycleId: Long) -> Unit,
    onActivateCycle: (cycleId: Long) -> Unit,
    onCreateProduct: (name: String, desc: String, price: Double, photoUri: Uri?) -> Unit,
    onPlaceOrder: (MarketplaceItemEntity) -> Unit,
    onAdvanceOrder: (MarketOrderEntity) -> Unit,
    onOpenMemberId: (MemberEntity) -> Unit,
    onMessageMember: (Long) -> Unit,
    onReviewDeposit: (txId: Long, approve: Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(
            selectedTabIndex = selectedSubTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            CommunitySubTab.entries.forEach { tab ->
                Tab(
                    selected = selectedSubTab == tab,
                    onClick = { onSelectSubTab(tab) },
                    text = {
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("community_tab_${tab.name.lowercase()}")
                )
            }
        }

        when (selectedSubTab) {
            CommunitySubTab.BIRTHDAY -> BirthdayCircleTab(
                state = state,
                onMarkPaid = onMarkBirthdayPaid,
                onReleasePayout = onReleasePayout,
                onActivateCycle = onActivateCycle
            )
            CommunitySubTab.MARKET -> MarketplaceTab(
                state = state,
                onCreateProduct = onCreateProduct,
                onPlaceOrder = onPlaceOrder,
                onAdvanceOrder = onAdvanceOrder
            )
            CommunitySubTab.MEMBERS -> MembersDirectoryTab(
                state = state,
                onOpenMemberId = onOpenMemberId,
                onMessageMember = onMessageMember
            )
            CommunitySubTab.LEDGER -> AccountingLedgerTab(
                state = state,
                onReviewDeposit = onReviewDeposit
            )
        }
    }
}
