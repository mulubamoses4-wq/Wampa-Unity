package com.example.data

import android.content.Context
import com.example.data.local.BirthdayCycleEntity
import com.example.data.local.CallLogEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CycleStatus
import com.example.data.local.MarketOrderEntity
import com.example.data.local.MarketplaceItemEntity
import com.example.data.local.MemberEntity
import com.example.data.local.OrderStatus
import com.example.data.local.Roles
import com.example.data.local.SavingsTransactionEntity
import com.example.data.local.StatusCategory
import com.example.data.local.StatusPostEntity
import com.example.data.local.TxStatus
import com.example.data.local.UnityPollEntity
import com.example.data.local.WampaDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

sealed class AuthResult {
    data class Success(val member: MemberEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

sealed class ActionResult {
    data class Ok(val message: String) : ActionResult()
    data class Error(val message: String) : ActionResult()
}

class WampaRepository(
    context: Context,
    private val db: WampaDatabase
) {
    private val prefs = context.getSharedPreferences("wampa_unity_session", Context.MODE_PRIVATE)
    private val _currentMemberId = MutableStateFlow(prefs.getLong(KEY_USER_ID, -1L).takeIf { it > 0 })
    val currentMemberId = _currentMemberId.asStateFlow()

    val members: Flow<List<MemberEntity>> = db.memberDao().observeAllMembers()
    val transactions: Flow<List<SavingsTransactionEntity>> = db.savingsDao().observeAllTransactions()
    val messages: Flow<List<ChatMessageEntity>> = db.chatDao().observeAllMessages()
    val statusPosts: Flow<List<StatusPostEntity>> = db.statusDao().observeAllPosts()
    val birthdayCycles: Flow<List<BirthdayCycleEntity>> = db.birthdayDao().observeAllCycles()
    val marketItems: Flow<List<MarketplaceItemEntity>> = db.marketplaceDao().observeAllItems()
    val marketOrders: Flow<List<MarketOrderEntity>> = db.marketplaceDao().observeAllOrders()
    val callLogs: Flow<List<CallLogEntity>> = db.callDao().observeAllCallLogs()
    val polls: Flow<List<UnityPollEntity>> = db.callDao().observeAllPolls()

    suspend fun ensureSeeded() {
        WampaDatabase.seedIfNeeded(db)
        val savedId = _currentMemberId.value
        if (savedId != null && db.memberDao().getMemberById(savedId) == null) {
            logout()
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (cleanEmail.isBlank() || password.isBlank()) {
            return AuthResult.Error("Please enter both email and password.")
        }
        val member = db.memberDao().getByEmail(cleanEmail)
            ?: return AuthResult.Error("No Wampa Unity account found for $cleanEmail.")
        if (member.passwordHash != WampaDatabase.hashPassword(password)) {
            return AuthResult.Error("Incorrect password. Please try again.")
        }
        saveSession(member.id)
        return AuthResult.Success(member)
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        birthdayLabel: String,
        role: String = Roles.MEMBER
    ): AuthResult {
        val name = fullName.trim()
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (name.length < 2) return AuthResult.Error("Please enter your full name.")
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return AuthResult.Error("Please enter a valid email address.")
        }
        if (password.length < 4) return AuthResult.Error("Password must be at least 4 characters.")
        if (db.memberDao().getByEmail(cleanEmail) != null) {
            return AuthResult.Error("An account with this email already exists.")
        }

        val allExisting = db.memberDao().getAllMembersOnce()
        val nextNum = 101 + allExisting.size
        val memberCode = "WU-%05d".format(Locale.US, nextNum)

        val slugBase = name.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9\\s]"), "")
            .trim()
            .split(Regex("\\s+"))
            .take(2)
            .joinToString(".")
            .ifBlank { "member" }
        var username = "$slugBase$nextNum"
        val usedUsernames = allExisting.map { it.username.lowercase(Locale.US) }.toSet()
        var suffix = 1
        while (usedUsernames.contains(username.lowercase(Locale.US))) {
            username = "$slugBase${nextNum}_$suffix"
            suffix++
        }

        val colors = listOf("#008069", "#075E54", "#1B7A68", "#B8821B", "#2A6B84", "#5B4B8A")
        val chosenColor = colors[allExisting.size % colors.size]

        val entity = MemberEntity(
            fullName = name,
            email = cleanEmail,
            passwordHash = WampaDatabase.hashPassword(password),
            username = username,
            memberCode = memberCode,
            role = role,
            birthdayLabel = birthdayLabel.ifBlank { "07-15" },
            phone = phone.trim(),
            avatarColorHex = chosenColor
        )
        val newId = db.memberDao().insertMember(entity)
        val created = entity.copy(id = newId)

        // Welcome message in Unity group chat
        db.chatDao().insertMessage(
            ChatMessageEntity(
                threadId = "group_unity",
                senderId = 0,
                senderName = "Unity Bot",
                senderCode = "SYSTEM",
                text = "Welcome ${created.fullName} (${created.memberCode}) to Wampa Unity!",
                isSystemReminder = true
            )
        )

        saveSession(newId)
        return AuthResult.Success(created)
    }

    fun logout() {
        prefs.edit().remove(KEY_USER_ID).apply()
        _currentMemberId.value = null
    }

    private fun saveSession(id: Long) {
        prefs.edit().putLong(KEY_USER_ID, id).apply()
        _currentMemberId.value = id
    }

    suspend fun updatePotTargets(member: MemberEntity, emergency: Double, business: Double, personal: Double) {
        db.memberDao().updateMember(
            member.copy(
                emergencyTarget = emergency.coerceAtLeast(50.0),
                businessTarget = business.coerceAtLeast(50.0),
                personalTarget = personal.coerceAtLeast(50.0)
            )
        )
    }

    suspend fun submitDeposit(
        member: MemberEntity,
        amount: Double,
        pot: String,
        transactionId: String,
        note: String,
        receiptImagePath: String?,
        receiptBase64: String?
    ): ActionResult {
        val cleanTxId = transactionId.trim().uppercase(Locale.US)
        if (amount <= 0.0) return ActionResult.Error("Enter an amount greater than $0.")
        if (cleanTxId.length < 4) return ActionResult.Error("Enter a valid Transaction ID (min 4 characters).")
        if (db.savingsDao().findByTransactionId(cleanTxId) != null) {
            return ActionResult.Error("Duplicate Transaction ID '$cleanTxId'. Each receipt must be unique.")
        }

        val tx = SavingsTransactionEntity(
            memberId = member.id,
            memberName = member.fullName,
            memberCode = member.memberCode,
            amount = amount,
            pot = pot,
            transactionId = cleanTxId,
            receiptImagePath = receiptImagePath,
            receiptBase64 = receiptBase64,
            note = note.trim(),
            status = TxStatus.PENDING
        )
        db.savingsDao().insertTransaction(tx)

        db.chatDao().insertMessage(
            ChatMessageEntity(
                threadId = "group_unity",
                senderId = 0,
                senderName = "Unity Bot",
                senderCode = "SYSTEM",
                text = "Deposit submitted: ${member.fullName} uploaded proof for $${"%.2f".format(Locale.US, amount)} ($cleanTxId) — awaiting Admin approval.",
                isSystemReminder = true
            )
        )
        return ActionResult.Ok("Deposit $cleanTxId submitted as Pending for Admin approval.")
    }

    suspend fun reviewDeposit(txId: Long, approve: Boolean, admin: MemberEntity): ActionResult {
        val tx = db.savingsDao().findById(txId) ?: return ActionResult.Error("Transaction not found.")
        val newStatus = if (approve) TxStatus.APPROVED else TxStatus.REJECTED
        db.savingsDao().updateTransaction(
            tx.copy(
                status = newStatus,
                reviewedAt = System.currentTimeMillis(),
                reviewedBy = admin.fullName
            )
        )
        if (approve) {
            db.statusDao().insertPost(
                StatusPostEntity(
                    authorId = admin.id,
                    authorName = admin.fullName,
                    authorRole = admin.role,
                    category = StatusCategory.PAYMENT,
                    title = "Deposit Approved • ${tx.memberCode}",
                    content = "Approved $${"%.2f".format(Locale.US, tx.amount)} savings deposit (${tx.transactionId}) for ${tx.memberName} into ${tx.pot.lowercase().replaceFirstChar { it.uppercase() }} pot."
                )
            )
        }
        return ActionResult.Ok(
            if (approve) "Approved $${"%.2f".format(Locale.US, tx.amount)} for ${tx.memberName}."
            else "Rejected ${tx.transactionId}."
        )
    }

    suspend fun sendChatMessage(threadId: String, sender: MemberEntity, text: String, imagePath: String? = null) {
        if (text.isBlank() && imagePath == null) return
        db.chatDao().insertMessage(
            ChatMessageEntity(
                threadId = threadId,
                senderId = sender.id,
                senderName = sender.fullName,
                senderCode = sender.memberCode,
                text = text.trim(),
                imagePath = imagePath
            )
        )
    }

    suspend fun sendAutomatedReminder(threadId: String, text: String) {
        db.chatDao().insertMessage(
            ChatMessageEntity(
                threadId = threadId,
                senderId = 0,
                senderName = "Unity Bot",
                senderCode = "SYSTEM",
                text = text,
                isSystemReminder = true
            )
        )
    }

    suspend fun createStatusPost(author: MemberEntity, category: String, title: String, content: String, isPinned: Boolean = false) {
        if (title.isBlank() || content.isBlank()) return
        db.statusDao().insertPost(
            StatusPostEntity(
                authorId = author.id,
                authorName = author.fullName,
                authorRole = author.role,
                category = category,
                title = title.trim(),
                content = content.trim(),
                isPinned = isPinned
            )
        )
    }

    suspend fun likeStatusPost(postId: Long) {
        db.statusDao().incrementLikes(postId)
    }

    suspend fun markBirthdayPaid(cycleId: Long, member: MemberEntity): ActionResult {
        val cycle = db.birthdayDao().getCycleById(cycleId) ?: return ActionResult.Error("Cycle not found.")
        val paid = cycle.paidMemberIds().toMutableSet()
        if (paid.contains(member.id)) return ActionResult.Ok("${member.fullName} is already marked Paid.")
        paid.add(member.id)
        val newCollected = (cycle.collectedAmount + cycle.contributionPerMember).coerceAtMost(cycle.targetAmount.coerceAtLeast(cycle.collectedAmount + cycle.contributionPerMember))
        db.birthdayDao().updateCycle(
            cycle.copy(
                paidMemberIdsCsv = paid.joinToString(","),
                collectedAmount = newCollected
            )
        )
        db.statusDao().insertPost(
            StatusPostEntity(
                authorId = member.id,
                authorName = member.fullName,
                authorRole = member.role,
                category = StatusCategory.PAYMENT,
                title = "Birthday Share Paid • Cycle #${cycle.cycleNumber}",
                content = "${member.fullName} contributed $${"%.2f".format(Locale.US, cycle.contributionPerMember)} toward ${cycle.recipientName}'s birthday pool."
            )
        )
        return ActionResult.Ok("Marked Paid for Cycle #${cycle.cycleNumber}!")
    }

    suspend fun releaseBirthdayPayout(cycleId: Long, admin: MemberEntity): ActionResult {
        val cycle = db.birthdayDao().getCycleById(cycleId) ?: return ActionResult.Error("Cycle not found.")
        val now = System.currentTimeMillis()
        db.birthdayDao().updateCycle(cycle.copy(status = CycleStatus.COMPLETED, payoutDateMillis = now))

        // Release current cycle and notify community
        db.statusDao().insertPost(
            StatusPostEntity(
                authorId = admin.id,
                authorName = admin.fullName,
                authorRole = admin.role,
                category = StatusCategory.BIRTHDAY,
                title = "Payout Released to ${cycle.recipientName}!",
                content = "$${"%.2f".format(Locale.US, cycle.collectedAmount)} from Birthday Circle #${cycle.cycleNumber} has been disbursed to ${cycle.recipientName} (${cycle.recipientCode}).",
                isPinned = true
            )
        )
        return ActionResult.Ok("Released $${"%.2f".format(Locale.US, cycle.collectedAmount)} to ${cycle.recipientName}!")
    }

    suspend fun activateUpcomingCycle(cycleId: Long) {
        val cycle = db.birthdayDao().getCycleById(cycleId) ?: return
        db.birthdayDao().updateCycle(cycle.copy(status = CycleStatus.ACTIVE))
    }

    suspend fun createMarketplaceItem(
        seller: MemberEntity,
        name: String,
        description: String,
        price: Double,
        imagePath: String?
    ): ActionResult {
        if (name.isBlank() || price <= 0.0) return ActionResult.Error("Provide a product name and valid price.")
        db.marketplaceDao().insertItem(
            MarketplaceItemEntity(
                sellerId = seller.id,
                sellerName = seller.fullName,
                sellerCode = seller.memberCode,
                name = name.trim(),
                description = description.trim().ifBlank { "Community member listing with escrow protection." },
                price = price,
                imageKey = imagePath ?: "coffee",
                isLocalFile = imagePath != null
            )
        )
        return ActionResult.Ok("Listed '${name.trim()}' in the Marketplace.")
    }

    suspend fun placeEscrowOrder(item: MarketplaceItemEntity, buyer: MemberEntity): ActionResult {
        db.marketplaceDao().insertOrder(
            MarketOrderEntity(
                itemId = item.id,
                itemName = item.name,
                buyerId = buyer.id,
                buyerName = buyer.fullName,
                sellerId = item.sellerId,
                sellerName = item.sellerName,
                amount = item.price,
                status = OrderStatus.PAID
            )
        )
        return ActionResult.Ok("Order placed in escrow (PAID) for ${item.name}.")
    }

    suspend fun advanceOrderStatus(order: MarketOrderEntity) {
        val next = when (order.status) {
            OrderStatus.PAID -> OrderStatus.SHIPPED
            OrderStatus.SHIPPED -> OrderStatus.CONFIRMED
            else -> OrderStatus.CONFIRMED
        }
        db.marketplaceDao().updateOrderStatus(order.id, next)
    }

    suspend fun saveCallLog(
        title: String,
        callType: String,
        participantNames: String,
        durationSeconds: Int
    ) {
        db.callDao().insertCallLog(
            CallLogEntity(
                title = title,
                callType = callType,
                participantNames = participantNames,
                durationSeconds = durationSeconds,
                isOutgoing = true,
                status = "COMPLETED"
            )
        )
    }

    suspend fun createPoll(roomTitle: String, question: String, optionA: String, optionB: String) {
        if (question.isBlank() || optionA.isBlank() || optionB.isBlank()) return
        db.callDao().insertPoll(
            UnityPollEntity(
                roomTitle = roomTitle,
                question = question.trim(),
                optionA = optionA.trim(),
                optionB = optionB.trim()
            )
        )
    }

    suspend fun votePoll(pollId: Long, memberId: Long, pickOptionA: Boolean): Boolean {
        val poll = db.callDao().getPollById(pollId) ?: return false
        val voted = poll.votedIds().toMutableSet()
        if (voted.contains(memberId)) return false
        voted.add(memberId)
        db.callDao().updatePoll(
            poll.copy(
                votesA = if (pickOptionA) poll.votesA + 1 else poll.votesA,
                votesB = if (!pickOptionA) poll.votesB + 1 else poll.votesB,
                votedMemberIdsCsv = voted.joinToString(",")
            )
        )
        return true
    }

    companion object {
        private const val KEY_USER_ID = "logged_in_member_id"
    }
}
