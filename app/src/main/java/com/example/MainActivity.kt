package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.AlertCategory
import com.example.ui.AppTab
import com.example.ui.CommunitySubTab
import com.example.ui.WampaViewModel
import com.example.ui.components.DepositProofBottomSheet
import com.example.ui.components.FloatingInAppToastBanner
import com.example.ui.components.MemberAvatar
import com.example.ui.components.NotificationsCenterSheet
import com.example.ui.components.RoleBadge
import com.example.ui.screens.ActiveCallOverlay
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CallsScreen
import com.example.ui.screens.CommunitiesScreen
import com.example.ui.screens.DigitalIdCardDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.StatusScreen
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaMintTint
import com.example.ui.theme.WampaTealPrimary
import com.example.ui.theme.WampaUnityTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = (application as WampaApplication).repository
        setContent {
            WampaUnityTheme {
                WampaUnityApp(repo)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WampaUnityApp(repo: com.example.data.WampaRepository) {
    val context = LocalContext.current
    val vm: WampaViewModel = viewModel(factory = WampaViewModel.factory(repo))
    val state by vm.uiState.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val selectedCommunitySubTab by vm.communitySubTab.collectAsStateWithLifecycle()
    val activeChatThreadId by vm.activeChatThreadId.collectAsStateWithLifecycle()
    val activeCall by vm.activeCall.collectAsStateWithLifecycle()
    val showDepositSheet by vm.showDepositSheet.collectAsStateWithLifecycle()
    val idCardMember by vm.idCardMember.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val activeAlert by vm.activeAlert.collectAsStateWithLifecycle()
    val alertHistory by vm.alertHistory.collectAsStateWithLifecycle()
    val showAlertsSheet by vm.showAlertsSheet.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.attachContext(context)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    LaunchedEffect(state.currentMember?.id, state.activeBirthdayCycle?.id) {
        if (state.currentMember != null && state.activeBirthdayCycle != null) {
            vm.checkUpcomingBirthdayAlert()
        }
    }

    if (!state.isReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WampaDeepEmerald),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = Color.White)
                Text("Loading Wampa Unity…", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
        }
        return
    }

    val currentMember = state.currentMember
    if (currentMember == null) {
        AuthScreen(
            errorMessage = authError,
            onClearError = vm::clearAuthError,
            onLogin = vm::login,
            onRegister = vm::register
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Surface(color = WampaDeepEmerald, shadowElevation = 4.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AsyncImage(
                                model = R.drawable.app_icon_fg,
                                contentDescription = "Wampa Unity Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                            )
                            Column {
                                Text(
                                    "Wampa Unity",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        selectedTab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    RoleBadge(currentMember.role)
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = { vm.setShowAlertsSheet(true) },
                                modifier = Modifier.testTag("topbar_alerts_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (alertHistory.isNotEmpty()) {
                                            Badge(containerColor = Color(0xFFD99B26)) {
                                                Text("${alertHistory.size.coerceAtMost(9)}", color = Color(0xFF2B1C00))
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = Color.White)
                                }
                            }
                            IconButton(
                                onClick = { vm.openDepositSheet(true) },
                                modifier = Modifier.testTag("topbar_deposit_button")
                            ) {
                                Icon(Icons.Rounded.AddCard, contentDescription = "Quick deposit", tint = Color.White)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { vm.showDigitalId(currentMember) }
                                    .testTag("topbar_avatar_button")
                            ) {
                                MemberAvatar(
                                    name = currentMember.fullName,
                                    colorHex = currentMember.avatarColorHex,
                                    size = 36.dp
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets.navigationBars,
                    tonalElevation = 6.dp
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        val icon = when (tab) {
                            AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                            AppTab.MESSAGES -> if (selected) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline
                            AppTab.STATUS -> if (selected) Icons.Rounded.TrackChanges else Icons.Outlined.TrackChanges
                            AppTab.COMMUNITIES -> if (selected) Icons.Rounded.Groups else Icons.Outlined.Groups
                            AppTab.CALLS -> if (selected) Icons.Rounded.Call else Icons.Outlined.Call
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { vm.selectTab(tab) },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = WampaDeepEmerald,
                                selectedTextColor = WampaDeepEmerald,
                                indicatorColor = WampaMintTint,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    AppTab.HOME -> HomeScreen(
                        state = state,
                        onDepositClick = { vm.openDepositSheet(true) },
                        onOpenDigitalId = { vm.showDigitalId(currentMember) },
                        onOpenCommunity = vm::openCommunitySubTab,
                        onUpdatePotTargets = vm::updatePotTargets
                    )
                    AppTab.MESSAGES -> MessagesScreen(
                        state = state,
                        activeThreadId = activeChatThreadId,
                        onSelectThread = vm::openChat,
                        onSendMessage = { threadId, text, uri ->
                            vm.sendChatMessage(context, threadId, text, uri)
                        },
                        onSendReminder = vm::sendReminderToThread
                    )
                    AppTab.STATUS -> StatusScreen(
                        state = state,
                        onCreatePost = vm::createStatusPost,
                        onLikePost = vm::likeStatusPost,
                        onOpenBirthdayCircle = { vm.openCommunitySubTab(CommunitySubTab.BIRTHDAY) }
                    )
                    AppTab.COMMUNITIES -> CommunitiesScreen(
                        state = state,
                        selectedSubTab = selectedCommunitySubTab,
                        onSelectSubTab = vm::openCommunitySubTab,
                        onMarkBirthdayPaid = vm::markBirthdayPaid,
                        onReleasePayout = vm::releaseBirthdayPayout,
                        onActivateCycle = vm::activateCycle,
                        onCreateProduct = { name, desc, price, uri ->
                            vm.createMarketplaceItem(context, name, desc, price, uri)
                        },
                        onPlaceOrder = vm::placeOrder,
                        onAdvanceOrder = vm::advanceOrder,
                        onOpenMemberId = vm::showDigitalId,
                        onMessageMember = vm::openDirectChatWith,
                        onReviewDeposit = vm::reviewDeposit
                    )
                    AppTab.CALLS -> CallsScreen(
                        state = state,
                        onStartCall = vm::startCall
                    )
                }
            }
        }

        if (showDepositSheet) {
            DepositProofBottomSheet(
                onDismiss = { vm.openDepositSheet(false) },
                onSubmit = { amount, pot, txId, note, uri ->
                    vm.submitDeposit(context, amount, pot, txId, note, uri) {}
                }
            )
        }

        idCardMember?.let { member ->
            DigitalIdCardDialog(
                member = member,
                isCurrentUser = member.id == currentMember.id,
                onDismiss = { vm.showDigitalId(null) },
                onLogout = vm::logout,
                onMessageMember = {
                    vm.showDigitalId(null)
                    vm.openDirectChatWith(member.id)
                }
            )
        }

        activeCall?.let { session ->
            ActiveCallOverlay(
                session = session,
                state = state,
                onEndCall = vm::endCall,
                onSendChatMessage = { threadId, text, uri ->
                    vm.sendChatMessage(context, threadId, text, uri)
                },
                onCreatePoll = vm::createPoll,
                onVotePoll = vm::votePoll
            )
        }

        if (showAlertsSheet) {
            NotificationsCenterSheet(
                alerts = alertHistory,
                onDismiss = { vm.setShowAlertsSheet(false) },
                onSendTestNotification = vm::sendTestAlert,
                onClearAll = vm::clearAlertHistory,
                onTapAlert = { alert ->
                    when (alert.category) {
                        AlertCategory.DEPOSIT -> vm.openCommunitySubTab(CommunitySubTab.LEDGER)
                        AlertCategory.CHAT -> vm.openChat("group_unity")
                        AlertCategory.BIRTHDAY -> vm.openCommunitySubTab(CommunitySubTab.BIRTHDAY)
                        AlertCategory.MARKET -> vm.openCommunitySubTab(CommunitySubTab.MARKET)
                        AlertCategory.SYSTEM -> vm.selectTab(AppTab.HOME)
                    }
                }
            )
        }

        FloatingInAppToastBanner(
            alert = activeAlert,
            onDismiss = vm::dismissActiveAlert,
            onTapAlert = { alert ->
                when (alert.category) {
                    AlertCategory.DEPOSIT -> vm.openCommunitySubTab(CommunitySubTab.LEDGER)
                    AlertCategory.CHAT -> vm.openChat("group_unity")
                    AlertCategory.BIRTHDAY -> vm.openCommunitySubTab(CommunitySubTab.BIRTHDAY)
                    AlertCategory.MARKET -> vm.openCommunitySubTab(CommunitySubTab.MARKET)
                    AlertCategory.SYSTEM -> vm.selectTab(AppTab.HOME)
                }
            }
        )
    }
}
