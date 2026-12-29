package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.security.MessageDigest

@Database(
    entities = [
        MemberEntity::class,
        SavingsTransactionEntity::class,
        ChatMessageEntity::class,
        StatusPostEntity::class,
        BirthdayCycleEntity::class,
        MarketplaceItemEntity::class,
        MarketOrderEntity::class,
        CallLogEntity::class,
        UnityPollEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WampaDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun savingsDao(): SavingsDao
    abstract fun chatDao(): ChatDao
    abstract fun statusDao(): StatusDao
    abstract fun birthdayDao(): BirthdayDao
    abstract fun marketplaceDao(): MarketplaceDao
    abstract fun callDao(): CallDao

    companion object {
        @Volatile
        private var INSTANCE: WampaDatabase? = null

        fun getInstance(context: Context): WampaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WampaDatabase::class.java,
                    "wampa_unity.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun hashPassword(raw: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            return digest.digest(raw.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
        }

        suspend fun seedIfNeeded(db: WampaDatabase) {
            if (db.memberDao().countMembers() > 0) return

            val now = System.currentTimeMillis()
            val day = 24L * 60L * 60L * 1000L
            val hour = 60L * 60L * 1000L

            // Pre-seeded Admin & Demo Members
            val graceId = db.memberDao().insertMember(
                MemberEntity(
                    fullName = "Grace Mensah",
                    email = "admin@wampa.unity",
                    passwordHash = hashPassword("admin123"),
                    username = "grace.admin",
                    memberCode = "WU-00101",
                    role = Roles.ADMIN,
                    birthdayLabel = "01-12",
                    phone = "+233 24 880 1001",
                    bio = "Union Treasurer & Community Admin",
                    avatarColorHex = "#075E54",
                    emergencyTarget = 2000.0,
                    businessTarget = 5000.0,
                    personalTarget = 1200.0,
                    joinedAt = now - 180 * day
                )
            )
            val amaraId = db.memberDao().insertMember(
                MemberEntity(
                    fullName = "Amara Okafor",
                    email = "amara@wampa.unity",
                    passwordHash = hashPassword("member123"),
                    username = "amara.okafor",
                    memberCode = "WU-00102",
                    role = Roles.MEMBER,
                    birthdayLabel = "01-04",
                    phone = "+233 24 550 2022",
                    bio = "Roaster & cooperative saver",
                    avatarColorHex = "#008069",
                    emergencyTarget = 1200.0,
                    businessTarget = 2500.0,
                    personalTarget = 900.0,
                    joinedAt = now - 140 * day
                )
            )
            val kofiId = db.memberDao().insertMember(
                MemberEntity(
                    fullName = "Kofi Boateng",
                    email = "kofi@wampa.unity",
                    passwordHash = hashPassword("member123"),
                    username = "kofi.boateng",
                    memberCode = "WU-00103",
                    role = Roles.MEMBER,
                    birthdayLabel = "03-19",
                    phone = "+233 20 441 3033",
                    bio = "Textile weaver & marketplace seller",
                    avatarColorHex = "#1B7A68",
                    emergencyTarget = 1500.0,
                    businessTarget = 3000.0,
                    personalTarget = 750.0,
                    joinedAt = now - 110 * day
                )
            )
            val fatimaId = db.memberDao().insertMember(
                MemberEntity(
                    fullName = "Fatima Bello",
                    email = "fatima@wampa.unity",
                    passwordHash = hashPassword("member123"),
                    username = "fatima.bello",
                    memberCode = "WU-00104",
                    role = Roles.MEMBER,
                    birthdayLabel = "06-28",
                    phone = "+233 55 312 4044",
                    bio = "Organic apiary keeper",
                    avatarColorHex = "#B8821B",
                    emergencyTarget = 1000.0,
                    businessTarget = 2000.0,
                    personalTarget = 600.0,
                    joinedAt = now - 95 * day
                )
            )
            val davidId = db.memberDao().insertMember(
                MemberEntity(
                    fullName = "David Asante",
                    email = "david@wampa.unity",
                    passwordHash = hashPassword("member123"),
                    username = "david.asante",
                    memberCode = "WU-00105",
                    role = Roles.MEMBER,
                    birthdayLabel = "09-09",
                    phone = "+233 27 908 5055",
                    bio = "Software engineer & circle member",
                    avatarColorHex = "#2A6B84",
                    emergencyTarget = 1800.0,
                    businessTarget = 2200.0,
                    personalTarget = 1000.0,
                    joinedAt = now - 72 * day
                )
            )

            // Savings Transactions (Approved + Pending for Admin approval demo)
            val seedTxs = listOf(
                SavingsTransactionEntity(
                    memberId = graceId, memberName = "Grace Mensah", memberCode = "WU-00101",
                    amount = 850.0, pot = SavingsPots.EMERGENCY, transactionId = "TXN-2026-1001",
                    note = "Q4 Emergency reserve top-up", status = TxStatus.APPROVED,
                    createdAt = now - 26 * day, reviewedAt = now - 26 * day + hour, reviewedBy = "Grace Mensah"
                ),
                SavingsTransactionEntity(
                    memberId = graceId, memberName = "Grace Mensah", memberCode = "WU-00101",
                    amount = 1400.0, pot = SavingsPots.BUSINESS, transactionId = "TXN-2026-1002",
                    note = "Cooperative seed capital", status = TxStatus.APPROVED,
                    createdAt = now - 18 * day, reviewedAt = now - 18 * day + hour, reviewedBy = "Grace Mensah"
                ),
                SavingsTransactionEntity(
                    memberId = graceId, memberName = "Grace Mensah", memberCode = "WU-00101",
                    amount = 520.0, pot = SavingsPots.PERSONAL, transactionId = "TXN-2026-1003",
                    note = "Holiday savings goal", status = TxStatus.APPROVED,
                    createdAt = now - 9 * day, reviewedAt = now - 9 * day + hour, reviewedBy = "Grace Mensah"
                ),
                SavingsTransactionEntity(
                    memberId = amaraId, memberName = "Amara Okafor", memberCode = "WU-00102",
                    amount = 640.0, pot = SavingsPots.EMERGENCY, transactionId = "TXN-2026-1004",
                    note = "Monthly mobile money deposit", status = TxStatus.APPROVED,
                    createdAt = now - 20 * day, reviewedAt = now - 20 * day + 2 * hour, reviewedBy = "Grace Mensah"
                ),
                SavingsTransactionEntity(
                    memberId = amaraId, memberName = "Amara Okafor", memberCode = "WU-00102",
                    amount = 980.0, pot = SavingsPots.BUSINESS, transactionId = "TXN-2026-1005",
                    note = "Coffee roaster upgrade fund", status = TxStatus.APPROVED,
                    createdAt = now - 12 * day, reviewedAt = now - 12 * day + hour, reviewedBy = "Grace Mensah"
                ),
                SavingsTransactionEntity(
                    memberId = amaraId, memberName = "Amara Okafor", memberCode = "WU-00102",
                    amount = 410.0, pot = SavingsPots.PERSONAL, transactionId = "TXN-2026-1006",
                    note = "Personal travel pot", status = TxStatus.APPROVED,
                    createdAt = now - 6 * day, reviewedAt = now - 6 * day + hour, reviewedBy = "Grace Mensah"
                ),
                SavingsTransactionEntity(
                    memberId = kofiId, memberName = "Kofi Boateng", memberCode = "WU-00103",
                    amount = 750.0, pot = SavingsPots.BUSINESS, transactionId = "TXN-2026-1007",
                    note = "Loom materials reserve", status = TxStatus.APPROVED,
                    createdAt = now - 14 * day, reviewedAt = now - 14 * day + hour, reviewedBy = "Grace Mensah"
                ),
                SavingsTransactionEntity(
                    memberId = fatimaId, memberName = "Fatima Bello", memberCode = "WU-00104",
                    amount = 530.0, pot = SavingsPots.EMERGENCY, transactionId = "TXN-2026-1008",
                    note = "Quarterly contribution", status = TxStatus.APPROVED,
                    createdAt = now - 11 * day, reviewedAt = now - 11 * day + hour, reviewedBy = "Grace Mensah"
                ),
                SavingsTransactionEntity(
                    memberId = davidId, memberName = "David Asante", memberCode = "WU-00105",
                    amount = 890.0, pot = SavingsPots.PERSONAL, transactionId = "TXN-2026-1009",
                    note = "Annual savings transfer", status = TxStatus.APPROVED,
                    createdAt = now - 7 * day, reviewedAt = now - 7 * day + hour, reviewedBy = "Grace Mensah"
                ),
                // Pending items ready for Admin review!
                SavingsTransactionEntity(
                    memberId = amaraId, memberName = "Amara Okafor", memberCode = "WU-00102",
                    amount = 225.0, pot = SavingsPots.EMERGENCY, transactionId = "TXN-2026-2011",
                    note = "Bank transfer receipt attached (pending verification)", status = TxStatus.PENDING,
                    createdAt = now - 3 * hour
                ),
                SavingsTransactionEntity(
                    memberId = kofiId, memberName = "Kofi Boateng", memberCode = "WU-00103",
                    amount = 180.0, pot = SavingsPots.PERSONAL, transactionId = "TXN-2026-2012",
                    note = "December bonus savings deposit", status = TxStatus.PENDING,
                    createdAt = now - 45 * 60 * 1000L
                )
            )
            seedTxs.forEach { db.savingsDao().insertTransaction(it) }

            // Birthday Contribution Cycles (Past, Active, Upcoming)
            db.birthdayDao().insertCycle(
                BirthdayCycleEntity(
                    cycleNumber = 1,
                    recipientMemberId = graceId,
                    recipientName = "Grace Mensah",
                    recipientCode = "WU-00101",
                    birthdayDateLabel = "Dec 12",
                    targetAmount = 500.0,
                    collectedAmount = 500.0,
                    contributionPerMember = 100.0,
                    paidMemberIdsCsv = "$graceId,$amaraId,$kofiId,$fatimaId,$davidId",
                    status = CycleStatus.COMPLETED,
                    targetEpochMillis = now - 17 * day,
                    payoutDateMillis = now - 16 * day
                )
            )
            db.birthdayDao().insertCycle(
                BirthdayCycleEntity(
                    cycleNumber = 2,
                    recipientMemberId = amaraId,
                    recipientName = "Amara Okafor",
                    recipientCode = "WU-00102",
                    birthdayDateLabel = "Jan 04",
                    targetAmount = 500.0,
                    collectedAmount = 300.0,
                    contributionPerMember = 100.0,
                    paidMemberIdsCsv = "$graceId,$kofiId,$fatimaId",
                    status = CycleStatus.ACTIVE,
                    targetEpochMillis = now + 5 * day + 14 * hour
                )
            )
            db.birthdayDao().insertCycle(
                BirthdayCycleEntity(
                    cycleNumber = 3,
                    recipientMemberId = kofiId,
                    recipientName = "Kofi Boateng",
                    recipientCode = "WU-00103",
                    birthdayDateLabel = "Mar 19",
                    targetAmount = 500.0,
                    collectedAmount = 0.0,
                    contributionPerMember = 100.0,
                    paidMemberIdsCsv = "",
                    status = CycleStatus.UPCOMING,
                    targetEpochMillis = now + 80 * day
                )
            )

            // Status Posts (including pinned Birthday Celebration banner)
            db.statusDao().insertPost(
                StatusPostEntity(
                    authorId = graceId,
                    authorName = "Grace Mensah",
                    authorRole = Roles.ADMIN,
                    category = StatusCategory.BIRTHDAY,
                    title = "Celebrating Amara Okafor's Birthday!",
                    content = "Cycle #2 is live! We've reached $300 of our $500 goal for Amara (WU-00102). Send your $100 circle share before Jan 04 and join our birthday toast in the Unity Room!",
                    isPinned = true,
                    likesCount = 14,
                    createdAt = now - 4 * hour
                )
            )
            db.statusDao().insertPost(
                StatusPostEntity(
                    authorId = graceId,
                    authorName = "Grace Mensah",
                    authorRole = Roles.ADMIN,
                    category = StatusCategory.ANNOUNCEMENT,
                    title = "Year-End Dividend Meeting",
                    content = "Our Q4 Accounting Ledger & CSV statement is now open for all members. Join Friday's Unity Room at 7:00 PM for transparent payout votes.",
                    isPinned = false,
                    likesCount = 9,
                    createdAt = now - 1 * day
                )
            )
            db.statusDao().insertPost(
                StatusPostEntity(
                    authorId = kofiId,
                    authorName = "Kofi Boateng",
                    authorRole = Roles.MEMBER,
                    category = StatusCategory.PROMO,
                    title = "Fresh Handwoven Throws Restocked!",
                    content = "Limited batch of organic cotton emerald & gold throws just listed in the Wampa Marketplace. Member escrow protection included!",
                    isPinned = false,
                    likesCount = 11,
                    createdAt = now - 2 * day
                )
            )
            db.statusDao().insertPost(
                StatusPostEntity(
                    authorId = fatimaId,
                    authorName = "Fatima Bello",
                    authorRole = Roles.MEMBER,
                    category = StatusCategory.PAYMENT,
                    title = "Birthday Circle Contribution Confirmed",
                    content = "Just contributed $100 to Cycle #2 for Amara! Excited to celebrate together next week.",
                    isPinned = false,
                    likesCount = 7,
                    createdAt = now - 3 * day
                )
            )

            // Chat Messages (Group + 1-on-1 DMs)
            val dmGraceAmara = threadKey(graceId, amaraId)
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = "group_unity", senderId = graceId, senderName = "Grace Mensah",
                    senderCode = "WU-00101",
                    text = "Welcome to Wampa Unity! Use this group for savings updates, birthday wishes, and Unity Room announcements.",
                    createdAt = now - 3 * day
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = "group_unity", senderId = 0, senderName = "Unity Bot",
                    senderCode = "SYSTEM",
                    text = "Reminder: Cycle #2 Birthday Contribution for Amara Okafor (WU-00102) closes in 5 days. 3/5 members have paid.",
                    isSystemReminder = true,
                    createdAt = now - 1 * day
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = "group_unity", senderId = kofiId, senderName = "Kofi Boateng",
                    senderCode = "WU-00103",
                    text = "Happy early birthday Amara! Just sent my $100 contribution.",
                    createdAt = now - 10 * hour
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = "group_unity", senderId = amaraId, senderName = "Amara Okafor",
                    senderCode = "WU-00102",
                    text = "Thank you all so much! This community means the world to me.",
                    createdAt = now - 2 * hour
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = dmGraceAmara, senderId = amaraId, senderName = "Amara Okafor",
                    senderCode = "WU-00102",
                    text = "Hi Grace, I just uploaded my $225 Emergency pot deposit receipt (TXN-2026-2011).",
                    createdAt = now - 3 * hour
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = dmGraceAmara, senderId = graceId, senderName = "Grace Mensah",
                    senderCode = "WU-00101",
                    text = "Got it Amara! I'll verify the proof in the Ledger tab and approve it shortly.",
                    createdAt = now - 2 * hour
                )
            )

            // Marketplace Listings using generated drawable keys
            val item1Id = db.marketplaceDao().insertItem(
                MarketplaceItemEntity(
                    sellerId = amaraId, sellerName = "Amara Okafor", sellerCode = "WU-00102",
                    name = "Artisanal Whole Bean Coffee",
                    description = "Small-batch medium roast highland beans, 500g kraft bag with rich cocoa and citrus notes.",
                    price = 24.0,
                    imageKey = "coffee",
                    isLocalFile = false,
                    createdAt = now - 5 * day
                )
            )
            val item2Id = db.marketplaceDao().insertItem(
                MarketplaceItemEntity(
                    sellerId = kofiId, sellerName = "Kofi Boateng", sellerCode = "WU-00103",
                    name = "Handwoven Heritage Throw Set",
                    description = "Four-piece organic cotton woven fabric stack in emerald, mustard gold, terracotta, and cream.",
                    price = 68.0,
                    imageKey = "fabric",
                    isLocalFile = false,
                    createdAt = now - 4 * day
                )
            )
            db.marketplaceDao().insertItem(
                MarketplaceItemEntity(
                    sellerId = fatimaId, sellerName = "Fatima Bello", sellerCode = "WU-00104",
                    name = "Raw Blossom Apiary Honey",
                    description = "Unfiltered golden wildflower honey harvested by cooperative beekeepers (450g glass jar).",
                    price = 18.5,
                    imageKey = "honey",
                    isLocalFile = false,
                    createdAt = now - 2 * day
                )
            )

            // Sample Escrow Orders
            db.marketplaceDao().insertOrder(
                MarketOrderEntity(
                    itemId = item1Id, itemName = "Artisanal Whole Bean Coffee",
                    buyerId = davidId, buyerName = "David Asante",
                    sellerId = amaraId, sellerName = "Amara Okafor",
                    amount = 24.0, status = OrderStatus.CONFIRMED,
                    createdAt = now - 4 * day, updatedAt = now - 2 * day
                )
            )
            db.marketplaceDao().insertOrder(
                MarketOrderEntity(
                    itemId = item2Id, itemName = "Handwoven Heritage Throw Set",
                    buyerId = graceId, buyerName = "Grace Mensah",
                    sellerId = kofiId, sellerName = "Kofi Boateng",
                    amount = 68.0, status = OrderStatus.SHIPPED,
                    createdAt = now - 1 * day, updatedAt = now - 6 * hour
                )
            )

            // Call Logs
            db.callDao().insertCallLog(
                CallLogEntity(
                    title = "Unity Room • Q4 Review",
                    callType = "UNITY_ROOM",
                    participantNames = "Grace, Amara, Kofi, Fatima, David",
                    durationSeconds = 1845,
                    isOutgoing = true,
                    status = "COMPLETED",
                    createdAt = now - 2 * day
                )
            )
            db.callDao().insertCallLog(
                CallLogEntity(
                    title = "Amara Okafor",
                    callType = "VIDEO",
                    participantNames = "Grace, Amara",
                    durationSeconds = 412,
                    isOutgoing = false,
                    status = "COMPLETED",
                    createdAt = now - 18 * hour
                )
            )
            db.callDao().insertCallLog(
                CallLogEntity(
                    title = "Kofi Boateng",
                    callType = "AUDIO",
                    participantNames = "Grace, Kofi",
                    durationSeconds = 0,
                    isOutgoing = false,
                    status = "MISSED",
                    createdAt = now - 5 * hour
                )
            )

            // Unity Room Poll
            db.callDao().insertPoll(
                UnityPollEntity(
                    roomTitle = "Unity Room • Weekly Townhall",
                    question = "Raise monthly birthday circle share from $100 to $120?",
                    optionA = "Yes, raise to $120",
                    optionB = "Keep at $100",
                    votesA = 3,
                    votesB = 1,
                    votedMemberIdsCsv = "$graceId,$kofiId,$fatimaId,$davidId",
                    createdAt = now - 6 * hour
                )
            )
        }

        fun threadKey(userA: Long, userB: Long): String {
            val low = minOf(userA, userB)
            val high = maxOf(userA, userB)
            return "dm_${low}_${high}"
        }
    }
}
