package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object Roles {
    const val ADMIN = "ADMIN"
    const val MEMBER = "MEMBER"
}

object SavingsPots {
    const val EMERGENCY = "EMERGENCY"
    const val BUSINESS = "BUSINESS"
    const val PERSONAL = "PERSONAL"
    val ALL = listOf(EMERGENCY, BUSINESS, PERSONAL)

    fun label(pot: String): String = when (pot) {
        EMERGENCY -> "Emergency"
        BUSINESS -> "Business"
        PERSONAL -> "Personal"
        else -> "General"
    }
}

object TxStatus {
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val REJECTED = "REJECTED"
}

object OrderStatus {
    const val PAID = "PAID"
    const val SHIPPED = "SHIPPED"
    const val CONFIRMED = "CONFIRMED"
}

object StatusCategory {
    const val ANNOUNCEMENT = "ANNOUNCEMENT"
    const val PAYMENT = "PAYMENT"
    const val PROMO = "PROMO"
    const val BIRTHDAY = "BIRTHDAY"
}

object CycleStatus {
    const val ACTIVE = "ACTIVE"
    const val COMPLETED = "COMPLETED"
    const val UPCOMING = "UPCOMING"
}

@Entity(
    tableName = "members",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["username"], unique = true),
        Index(value = ["memberCode"], unique = true)
    ]
)
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val username: String,
    val memberCode: String,
    val role: String = Roles.MEMBER,
    val birthdayLabel: String = "05-14",
    val phone: String = "",
    val bio: String = "Proud Wampa Unity member",
    val avatarColorHex: String = "#008069",
    val emergencyTarget: Double = 1000.0,
    val businessTarget: Double = 2500.0,
    val personalTarget: Double = 800.0,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "savings_transactions",
    indices = [Index(value = ["transactionId"], unique = true)]
)
data class SavingsTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val memberName: String,
    val memberCode: String,
    val amount: Double,
    val pot: String = SavingsPots.EMERGENCY,
    val transactionId: String,
    val receiptImagePath: String? = null,
    val receiptBase64: String? = null,
    val note: String = "",
    val status: String = TxStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null,
    val reviewedBy: String? = null
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threadId: String,
    val senderId: Long,
    val senderName: String,
    val senderCode: String,
    val text: String,
    val imagePath: String? = null,
    val isSystemReminder: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "status_posts")
data class StatusPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorId: Long,
    val authorName: String,
    val authorRole: String,
    val category: String,
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val likesCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "birthday_cycles")
data class BirthdayCycleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cycleNumber: Int,
    val recipientMemberId: Long,
    val recipientName: String,
    val recipientCode: String,
    val birthdayDateLabel: String,
    val targetAmount: Double,
    val collectedAmount: Double,
    val contributionPerMember: Double,
    val paidMemberIdsCsv: String = "",
    val status: String = CycleStatus.ACTIVE,
    val targetEpochMillis: Long,
    val payoutDateMillis: Long? = null
) {
    fun paidMemberIds(): Set<Long> =
        paidMemberIdsCsv.split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()
}

@Entity(tableName = "marketplace_items")
data class MarketplaceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerId: Long,
    val sellerName: String,
    val sellerCode: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageKey: String,
    val isLocalFile: Boolean = false,
    val isAvailable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "market_orders")
data class MarketOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val itemName: String,
    val buyerId: Long,
    val buyerName: String,
    val sellerId: Long,
    val sellerName: String,
    val amount: Double,
    val status: String = OrderStatus.PAID,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val callType: String,
    val participantNames: String,
    val durationSeconds: Int,
    val isOutgoing: Boolean = true,
    val status: String = "COMPLETED",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "unity_polls")
data class UnityPollEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roomTitle: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val votesA: Int = 0,
    val votesB: Int = 0,
    val votedMemberIdsCsv: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun votedIds(): Set<Long> =
        votedMemberIdsCsv.split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()
}
