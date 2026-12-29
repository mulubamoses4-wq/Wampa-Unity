package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY memberCode ASC")
    fun observeAllMembers(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members ORDER BY memberCode ASC")
    suspend fun getAllMembersOnce(): List<MemberEntity>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    fun observeMemberById(id: Long): Flow<MemberEntity?>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getMemberById(id: Long): MemberEntity?

    @Query("SELECT * FROM members WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getByEmail(email: String): MemberEntity?

    @Query("SELECT COUNT(*) FROM members")
    suspend fun countMembers(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMember(member: MemberEntity): Long

    @Update
    suspend fun updateMember(member: MemberEntity)
}

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_transactions ORDER BY createdAt DESC")
    fun observeAllTransactions(): Flow<List<SavingsTransactionEntity>>

    @Query("SELECT * FROM savings_transactions WHERE memberId = :memberId ORDER BY createdAt DESC")
    fun observeMemberTransactions(memberId: Long): Flow<List<SavingsTransactionEntity>>

    @Query("SELECT * FROM savings_transactions WHERE LOWER(transactionId) = LOWER(:txId) LIMIT 1")
    suspend fun findByTransactionId(txId: String): SavingsTransactionEntity?

    @Query("SELECT * FROM savings_transactions WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): SavingsTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(tx: SavingsTransactionEntity): Long

    @Update
    suspend fun updateTransaction(tx: SavingsTransactionEntity)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY createdAt ASC")
    fun observeAllMessages(): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE threadId = :threadId ORDER BY createdAt ASC")
    fun observeThreadMessages(threadId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: ChatMessageEntity): Long
}

@Dao
interface StatusDao {
    @Query("SELECT * FROM status_posts ORDER BY isPinned DESC, createdAt DESC")
    fun observeAllPosts(): Flow<List<StatusPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: StatusPostEntity): Long

    @Query("UPDATE status_posts SET likesCount = likesCount + 1 WHERE id = :postId")
    suspend fun incrementLikes(postId: Long)
}

@Dao
interface BirthdayDao {
    @Query("SELECT * FROM birthday_cycles ORDER BY cycleNumber ASC")
    fun observeAllCycles(): Flow<List<BirthdayCycleEntity>>

    @Query("SELECT * FROM birthday_cycles WHERE id = :id LIMIT 1")
    suspend fun getCycleById(id: Long): BirthdayCycleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycle(cycle: BirthdayCycleEntity): Long

    @Update
    suspend fun updateCycle(cycle: BirthdayCycleEntity)
}

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM marketplace_items ORDER BY createdAt DESC")
    fun observeAllItems(): Flow<List<MarketplaceItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: MarketplaceItemEntity): Long

    @Query("SELECT * FROM market_orders ORDER BY createdAt DESC")
    fun observeAllOrders(): Flow<List<MarketOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: MarketOrderEntity): Long

    @Query("UPDATE market_orders SET status = :newStatus, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, newStatus: String, updatedAt: Long = System.currentTimeMillis())
}

@Dao
interface CallDao {
    @Query("SELECT * FROM call_logs ORDER BY createdAt DESC")
    fun observeAllCallLogs(): Flow<List<CallLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(log: CallLogEntity): Long

    @Query("SELECT * FROM unity_polls ORDER BY createdAt DESC")
    fun observeAllPolls(): Flow<List<UnityPollEntity>>

    @Query("SELECT * FROM unity_polls WHERE id = :id LIMIT 1")
    suspend fun getPollById(id: Long): UnityPollEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoll(poll: UnityPollEntity): Long

    @Update
    suspend fun updatePoll(poll: UnityPollEntity)
}
