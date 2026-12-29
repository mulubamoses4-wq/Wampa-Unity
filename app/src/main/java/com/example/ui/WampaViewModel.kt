package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ActionResult
import com.example.data.AlertCategory
import com.example.data.AuthResult
import com.example.data.ImageStorageHelper
import com.example.data.InAppAlert
import com.example.data.NotificationHelper
import com.example.data.WampaRepository
import com.example.data.local.BirthdayCycleEntity
import com.example.data.local.CallLogEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CycleStatus
import com.example.data.local.MarketOrderEntity
import com.example.data.local.MarketplaceItemEntity
import com.example.data.local.MemberEntity
import com.example.data.local.OrderStatus
import com.example.data.local.Roles
import com.example.data.local.SavingsPots
import com.example.data.local.SavingsTransactionEntity
import com.example.data.local.StatusPostEntity
import com.example.data.local.TxStatus
import com.example.data.local.UnityPollEntity
import com.example.data.local.WampaDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    HOME("Home"),
    MESSAGES("Messages"),
    STATUS("Status"),
    COMMUNITIES("Communities"),
    CALLS("Calls")
}

enum class CommunitySubTab(val label: String) {
    BIRTHDAY("Birthday"),
    MARKET("Market"),
    MEMBERS("Members"),
    LEDGER("Ledger")
}

data class ActiveCallSession(
    val title: String,
    val callType: String,
    val participantNames: String,
    val isVideo: Boolean
)

data class WampaUiState(
    val isReady: Boolean = false,
    val currentMember: MemberEntity? = null,
    val members: List<MemberEntity> = emptyList(),
    val transactions: List<SavingsTransactionEntity> = emptyList(),
    val messages: List<ChatMessageEntity> = emptyList(),
    val statusPosts: List<StatusPostEntity> = emptyList(),
    val birthdayCycles: List<BirthdayCycleEntity> = emptyList(),
    val marketItems: List<MarketplaceItemEntity> = emptyList(),
    val marketOrders: List<MarketOrderEntity> = emptyList(),
    val callLogs: List<CallLogEntity> = emptyList(),
    val polls: List<UnityPollEntity> = emptyList()
) {
    val isAdmin: Boolean get() = currentMember?.role == Roles.ADMIN

    val myApprovedTransactions: List<SavingsTransactionEntity>
        get() = transactions.filter { it.memberId == currentMember?.id && it.status == TxStatus.APPROVED }

    val myPendingTransactions: List<SavingsTransactionEntity>
        get() = transactions.filter { it.memberId == currentMember?.id && it.status == TxStatus.PENDING }

    val myTotalSavings: Double
        get() = myApprovedTransactions.sumOf { it.amount }

    val myPendingAmount: Double
        get() = myPendingTransactions.sumOf { it.amount }

    fun myPotBalance(pot: String): Double =
        myApprovedTransactions.filter { it.pot == pot }.sumOf { it.amount }

    val pendingApprovals: List<SavingsTransactionEntity>
        get() = transactions.filter { it.status == TxStatus.PENDING }

    val totalApprovedSavingsAll: Double
        get() = transactions.filter { it.status == TxStatus.APPROVED }.sumOf { it.amount }

    val totalBirthdayCollectedAll: Double
        get() = birthdayCycles.sumOf { it.collectedAmount }

    val totalMarketSalesAll: Double
        get() = marketOrders.filter { it.status == OrderStatus.CONFIRMED || it.status == OrderStatus.SHIPPED || it.status == OrderStatus.PAID }
            .sumOf { it.amount }

    val totalUnionFunds: Double
        get() = totalApprovedSavingsAll + totalBirthdayCollectedAll + totalMarketSalesAll

    val activeBirthdayCycle: BirthdayCycleEntity?
        get() = birthdayCycles.firstOrNull { it.status == CycleStatus.ACTIVE }
            ?: birthdayCycles.firstOrNull { it.status == CycleStatus.UPCOMING }
}

class WampaViewModel(private val repo: WampaRepository) : ViewModel() {

    private val _isReady = MutableStateFlow(false)
    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _communitySubTab = MutableStateFlow(CommunitySubTab.BIRTHDAY)
    val communitySubTab: StateFlow<CommunitySubTab> = _communitySubTab.asStateFlow()

    private val _activeChatThreadId = MutableStateFlow<String?>(null)
    val activeChatThreadId: StateFlow<String?> = _activeChatThreadId.asStateFlow()

    private val _activeCall = MutableStateFlow<ActiveCallSession?>(null)
    val activeCall: StateFlow<ActiveCallSession?> = _activeCall.asStateFlow()

    private val _showDepositSheet = MutableStateFlow(false)
    val showDepositSheet: StateFlow<Boolean> = _showDepositSheet.asStateFlow()

    private val _idCardMember = MutableStateFlow<MemberEntity?>(null)
    val idCardMember: StateFlow<MemberEntity?> = _idCardMember.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _activeAlert = MutableStateFlow<InAppAlert?>(null)
    val activeAlert: StateFlow<InAppAlert?> = _activeAlert.asStateFlow()

    private val _alertHistory = MutableStateFlow<List<InAppAlert>>(emptyList())
    val alertHistory: StateFlow<List<InAppAlert>> = _alertHistory.asStateFlow()

    private val _showAlertsSheet = MutableStateFlow(false)
    val showAlertsSheet: StateFlow<Boolean> = _showAlertsSheet.asStateFlow()

    private var appContext: Context? = null
    private var notifiedBirthdayOnSession = false

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val partA = combine(
        _isReady,
        repo.currentMemberId,
        repo.members,
        repo.transactions,
        repo.messages
    ) { ready, currentId, members, txs, msgs ->
        val me = members.firstOrNull { it.id == currentId }
        WampaUiState(
            isReady = ready,
            currentMember = me,
            members = members,
            transactions = txs,
            messages = msgs
        )
    }

    private val partB = combine(
        repo.statusPosts,
        repo.birthdayCycles,
        repo.marketItems,
        repo.marketOrders,
        combine(repo.callLogs, repo.polls) { logs, polls -> logs to polls }
    ) { posts, cycles, items, orders, (logs, polls) ->
        Triple(posts, cycles, Triple(items, orders, logs to polls))
    }

    val uiState: StateFlow<WampaUiState> = combine(partA, partB) { base, extra ->
        base.copy(
            statusPosts = extra.first,
            birthdayCycles = extra.second,
            marketItems = extra.third.first,
            marketOrders = extra.third.second,
            callLogs = extra.third.third.first,
            polls = extra.third.third.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WampaUiState()
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            _isReady.value = true
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openCommunitySubTab(subTab: CommunitySubTab) {
        _communitySubTab.value = subTab
        _selectedTab.value = AppTab.COMMUNITIES
    }

    fun openChat(threadId: String?) {
        _activeChatThreadId.value = threadId
        if (threadId != null) _selectedTab.value = AppTab.MESSAGES
    }

    fun openDirectChatWith(otherMemberId: Long) {
        val me = uiState.value.currentMember ?: return
        openChat(WampaDatabase.threadKey(me.id, otherMemberId))
    }

    fun openDepositSheet(show: Boolean) {
        _showDepositSheet.value = show
    }

    fun showDigitalId(member: MemberEntity?) {
        _idCardMember.value = member
    }

    fun attachContext(context: Context) {
        appContext = context.applicationContext
        NotificationHelper.ensureChannels(context.applicationContext)
    }

    fun emitAlert(category: AlertCategory, title: String, message: String, pushSystem: Boolean = true) {
        val alert = InAppAlert(category = category, title = title, message = message)
        _activeAlert.value = alert
        _alertHistory.value = (listOf(alert) + _alertHistory.value).take(25)
        if (pushSystem) {
            appContext?.let { ctx ->
                NotificationHelper.showSystemNotification(ctx, category, title, message)
            }
        }
    }

    fun dismissActiveAlert() {
        _activeAlert.value = null
    }

    fun setShowAlertsSheet(show: Boolean) {
        _showAlertsSheet.value = show
    }

    fun clearAlertHistory() {
        _alertHistory.value = emptyList()
    }

    fun sendTestAlert() {
        val cycle = uiState.value.activeBirthdayCycle
        if (cycle != null) {
            emitAlert(
                AlertCategory.BIRTHDAY,
                "Upcoming Birthday Payout • #${cycle.cycleNumber}",
                "${cycle.recipientName} (${cycle.birthdayDateLabel}) is at $${cycle.collectedAmount.toInt()} / $${cycle.targetAmount.toInt()} collected."
            )
        } else {
            emitAlert(
                AlertCategory.SYSTEM,
                "Wampa Unity Alert Active",
                "Push notifications and in-app toast banners are working smoothly!"
            )
        }
    }

    fun checkUpcomingBirthdayAlert() {
        if (notifiedBirthdayOnSession) return
        val cycle = uiState.value.activeBirthdayCycle ?: return
        val me = uiState.value.currentMember ?: return
        notifiedBirthdayOnSession = true
        val daysLeft = ((cycle.targetEpochMillis - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0L)
        val paid = cycle.paidMemberIds().contains(me.id)
        val note = if (paid) "You're paid — ${cycle.paidMemberIds().size} members contributed."
        else "Share of $${cycle.contributionPerMember.toInt()} due soon."
        emitAlert(
            AlertCategory.BIRTHDAY,
            "Birthday Circle #${cycle.cycleNumber} in ${daysLeft}d",
            "${cycle.recipientName}'s payout goal is $${cycle.collectedAmount.toInt()}/$${cycle.targetAmount.toInt()}. $note",
            pushSystem = true
        )
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            when (val res = repo.login(email, password)) {
                is AuthResult.Success -> {
                    notifiedBirthdayOnSession = false
                    _toastMessage.value = "Welcome back, ${res.member.fullName} (${res.member.memberCode})"
                }
                is AuthResult.Error -> _authError.value = res.message
            }
        }
    }

    fun register(fullName: String, email: String, password: String, phone: String, birthday: String, role: String) {
        viewModelScope.launch {
            _authError.value = null
            when (val res = repo.register(fullName, email, password, phone, birthday, role)) {
                is AuthResult.Success -> {
                    _toastMessage.value = "Account created! Your ID is ${res.member.memberCode} (@${res.member.username})"
                }
                is AuthResult.Error -> _authError.value = res.message
            }
        }
    }

    fun logout() {
        _idCardMember.value = null
        _activeChatThreadId.value = null
        _activeCall.value = null
        _selectedTab.value = AppTab.HOME
        repo.logout()
    }

    fun updatePotTargets(emergency: Double, business: Double, personal: Double) {
        val me = uiState.value.currentMember ?: return
        viewModelScope.launch {
            repo.updatePotTargets(me, emergency, business, personal)
            _toastMessage.value = "Savings pot goals updated!"
        }
    }

    fun submitDeposit(
        context: Context,
        amount: Double,
        pot: String,
        transactionId: String,
        note: String,
        receiptUri: Uri?,
        onSuccess: () -> Unit
    ) {
        val me = uiState.value.currentMember ?: return
        viewModelScope.launch {
            val saved = receiptUri?.let {
                ImageStorageHelper.savePickedImage(context, it, includeBase64 = true)
            }
            when (val res = repo.submitDeposit(
                member = me,
                amount = amount,
                pot = pot.ifBlank { SavingsPots.EMERGENCY },
                transactionId = transactionId,
                note = note,
                receiptImagePath = saved?.filePath,
                receiptBase64 = saved?.base64
            )) {
                is ActionResult.Ok -> {
                    _toastMessage.value = res.message
                    emitAlert(
                        AlertCategory.DEPOSIT,
                        "Deposit Proof Submitted",
                        "${me.fullName} submitted $${"%.2f".format(amount)} ($transactionId) for approval."
                    )
                    _showDepositSheet.value = false
                    onSuccess()
                }
                is ActionResult.Error -> {
                    _toastMessage.value = res.message
                }
            }
        }
    }

    fun reviewDeposit(txId: Long, approve: Boolean) {
        val admin = uiState.value.currentMember ?: return
        if (admin.role != Roles.ADMIN) {
            _toastMessage.value = "Only Admins can approve or reject deposits."
            return
        }
        viewModelScope.launch {
            val res = repo.reviewDeposit(txId, approve, admin)
            when (res) {
                is ActionResult.Ok -> {
                    _toastMessage.value = res.message
                    emitAlert(
                        AlertCategory.DEPOSIT,
                        if (approve) "Deposit Approved" else "Deposit Rejected",
                        res.message
                    )
                }
                is ActionResult.Error -> _toastMessage.value = res.message
            }
        }
    }

    fun sendChatMessage(context: Context, threadId: String, text: String, imageUri: Uri?) {
        val me = uiState.value.currentMember ?: return
        viewModelScope.launch {
            val saved = imageUri?.let {
                ImageStorageHelper.savePickedImage(context, it, includeBase64 = false)
            }
            repo.sendChatMessage(threadId, me, text, saved?.filePath)
            val preview = text.trim().ifBlank { "Sent a photo attachment" }
            emitAlert(
                AlertCategory.CHAT,
                if (threadId == "group_unity") "New Unity Group Message" else "Direct Message Sent",
                "${me.fullName}: $preview"
            )
        }
    }

    fun sendReminderToThread(threadId: String) {
        val cycle = uiState.value.activeBirthdayCycle
        val text = if (cycle != null) {
            "Reminder: Birthday Circle #${cycle.cycleNumber} for ${cycle.recipientName} (${cycle.recipientCode}) is at $${cycle.collectedAmount.toInt()} / $${cycle.targetAmount.toInt()}. Share is $${cycle.contributionPerMember.toInt()}."
        } else {
            "Friendly reminder to upload your monthly Wampa Unity savings proof in the Home tab."
        }
        viewModelScope.launch {
            repo.sendAutomatedReminder(threadId, text)
            emitAlert(AlertCategory.BIRTHDAY, "Unity Reminder Posted", text)
        }
    }

    fun createStatusPost(category: String, title: String, content: String, isPinned: Boolean) {
        val me = uiState.value.currentMember ?: return
        viewModelScope.launch {
            repo.createStatusPost(me, category, title, content, isPinned)
            _toastMessage.value = "Update posted to Status feed!"
        }
    }

    fun likeStatusPost(postId: Long) {
        viewModelScope.launch { repo.likeStatusPost(postId) }
    }

    fun markBirthdayPaid(cycleId: Long, member: MemberEntity? = null) {
        val target = member ?: uiState.value.currentMember ?: return
        viewModelScope.launch {
            val res = repo.markBirthdayPaid(cycleId, target)
            when (res) {
                is ActionResult.Ok -> {
                    _toastMessage.value = res.message
                    emitAlert(AlertCategory.BIRTHDAY, "Birthday Contribution Recorded", res.message)
                }
                is ActionResult.Error -> _toastMessage.value = res.message
            }
        }
    }

    fun releaseBirthdayPayout(cycleId: Long) {
        val admin = uiState.value.currentMember ?: return
        viewModelScope.launch {
            val res = repo.releaseBirthdayPayout(cycleId, admin)
            when (res) {
                is ActionResult.Ok -> {
                    _toastMessage.value = res.message
                    emitAlert(AlertCategory.BIRTHDAY, "Birthday Payout Released!", res.message)
                }
                is ActionResult.Error -> _toastMessage.value = res.message
            }
        }
    }

    fun activateCycle(cycleId: Long) {
        viewModelScope.launch {
            repo.activateUpcomingCycle(cycleId)
            _toastMessage.value = "Birthday cycle activated!"
        }
    }

    fun createMarketplaceItem(context: Context, name: String, description: String, price: Double, photoUri: Uri?) {
        val me = uiState.value.currentMember ?: return
        viewModelScope.launch {
            val saved = photoUri?.let {
                ImageStorageHelper.savePickedImage(context, it, includeBase64 = false)
            }
            val res = repo.createMarketplaceItem(me, name, description, price, saved?.filePath)
            _toastMessage.value = when (res) {
                is ActionResult.Ok -> res.message
                is ActionResult.Error -> res.message
            }
        }
    }

    fun placeOrder(item: MarketplaceItemEntity) {
        val buyer = uiState.value.currentMember ?: return
        viewModelScope.launch {
            val res = repo.placeEscrowOrder(item, buyer)
            _toastMessage.value = when (res) {
                is ActionResult.Ok -> res.message
                is ActionResult.Error -> res.message
            }
        }
    }

    fun advanceOrder(order: MarketOrderEntity) {
        viewModelScope.launch {
            repo.advanceOrderStatus(order)
            _toastMessage.value = "Order status updated!"
        }
    }

    fun startCall(title: String, callType: String, participants: String, isVideo: Boolean) {
        _activeCall.value = ActiveCallSession(title, callType, participants, isVideo)
    }

    fun endCall(durationSeconds: Int) {
        val session = _activeCall.value ?: return
        _activeCall.value = null
        viewModelScope.launch {
            repo.saveCallLog(session.title, session.callType, session.participantNames, durationSeconds)
            _toastMessage.value = "Call saved to history (${formatDuration(durationSeconds)})"
        }
    }

    fun createPoll(roomTitle: String, question: String, optionA: String, optionB: String) {
        viewModelScope.launch {
            repo.createPoll(roomTitle, question, optionA, optionB)
            _toastMessage.value = "Poll added to Unity Room!"
        }
    }

    fun votePoll(pollId: Long, pickOptionA: Boolean) {
        val me = uiState.value.currentMember ?: return
        viewModelScope.launch {
            val ok = repo.votePoll(pollId, me.id, pickOptionA)
            _toastMessage.value = if (ok) "Vote recorded!" else "You already voted on this poll."
        }
    }

    companion object {
        fun factory(repo: WampaRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WampaViewModel(repo) as T
                }
            }

        fun formatDuration(seconds: Int): String {
            val m = seconds / 60
            val s = seconds % 60
            return "%02d:%02d".format(m, s)
        }
    }
}
