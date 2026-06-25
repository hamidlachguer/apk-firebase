package com.example.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.core.database.entity.SubscriptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions ORDER BY id DESC")
    fun getAllSubscriptionsFlow(): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM subscriptions ORDER BY id DESC")
    suspend fun getAllSubscriptions(): List<SubscriptionEntity>

    @Query("SELECT * FROM subscriptions WHERE is_active = 1 LIMIT 1")
    suspend fun getActiveSubscription(): SubscriptionEntity?

    @Query("SELECT * FROM subscriptions WHERE is_active = 1 LIMIT 1")
    fun getActiveSubscriptionFlow(): Flow<SubscriptionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: SubscriptionEntity): Long

    @Update
    suspend fun updateSubscription(subscription: SubscriptionEntity)

    @Query("SELECT * FROM subscriptions WHERE id = :id LIMIT 1")
    suspend fun getSubscriptionById(id: Long): SubscriptionEntity?

    @Query("UPDATE subscriptions SET is_active = :isActive WHERE id = :id")
    suspend fun updateSubscriptionActiveState(id: Long, isActive: Boolean)

    @Query("UPDATE subscriptions SET is_active = 0")
    suspend fun deactivateAll()

    @Query("UPDATE subscriptions SET is_active = 1 WHERE id = :id")
    suspend fun activateSubscription(id: Long)

    @Query("DELETE FROM subscriptions WHERE id = :id")
    suspend fun deleteSubscription(id: Long)
}
