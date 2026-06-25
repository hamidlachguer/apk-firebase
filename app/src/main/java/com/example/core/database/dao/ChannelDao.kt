package com.example.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.core.database.entity.ChannelEntity
import com.example.core.database.entity.EpgProgramEntity

@Dao
interface ChannelDao {

    @Query("""
        SELECT * FROM channels 
        WHERE subscription_id IS NULL OR subscription_id IN (SELECT id FROM subscriptions WHERE is_active = 1)
        ORDER BY custom_order ASC, name ASC
    """)
    fun getAllChannelsPaged(): PagingSource<Int, ChannelEntity>

    @Query("""
        SELECT * FROM channels 
        WHERE group_title = :category 
          AND (subscription_id IS NULL OR subscription_id IN (SELECT id FROM subscriptions WHERE is_active = 1))
        ORDER BY name ASC
    """)
    fun getChannelsByCategoryPaged(category: String): PagingSource<Int, ChannelEntity>

    /**
     * Executes instantaneous full-text searches using SQLite FTS4 virtual index.
     * Crucial for 40,000+ entries.
     */
    @Query("""
        SELECT channels.* FROM channels 
        JOIN channels_fts ON channels.id = channels_fts.rowid 
        WHERE channels_fts MATCH :query 
          AND (channels.subscription_id IS NULL OR channels.subscription_id IN (SELECT id FROM subscriptions WHERE is_active = 1))
        ORDER BY name ASC
    """)
    fun searchChannelsPaged(query: String): PagingSource<Int, ChannelEntity>

    @Query("""
        SELECT channels.* FROM channels 
        JOIN channels_fts ON channels.id = channels_fts.rowid 
        WHERE channels_fts MATCH :query AND channels.group_title = :category
          AND (channels.subscription_id IS NULL OR channels.subscription_id IN (SELECT id FROM subscriptions WHERE is_active = 1))
        ORDER BY name ASC
    """)
    fun searchChannelsByCategoryPaged(query: String, category: String): PagingSource<Int, ChannelEntity>

    @Query("""
        SELECT channels.* FROM channels 
        JOIN channels_fts ON channels.id = channels_fts.rowid 
        WHERE channels_fts MATCH :query AND channels.is_favorite = 1
          AND (channels.subscription_id IS NULL OR channels.subscription_id IN (SELECT id FROM subscriptions WHERE is_active = 1))
        ORDER BY name ASC
    """)
    fun searchFavoriteChannelsPaged(query: String): PagingSource<Int, ChannelEntity>

    @Query("""
        SELECT DISTINCT group_title FROM channels 
        WHERE subscription_id IS NULL OR subscription_id IN (SELECT id FROM subscriptions WHERE is_active = 1)
        ORDER BY group_title ASC
    """)
    suspend fun getCategories(): List<String>

    @Query("""
        SELECT * FROM channels 
        WHERE is_favorite = 1 
          AND (subscription_id IS NULL OR subscription_id IN (SELECT id FROM subscriptions WHERE is_active = 1))
        ORDER BY name ASC
    """)
    fun getFavoriteChannelsPaged(): PagingSource<Int, ChannelEntity>

    @Query("UPDATE channels SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<ChannelEntity>)

    @Query("DELETE FROM channels WHERE subscription_id = :subscriptionId")
    suspend fun deleteChannelsBySubscription(subscriptionId: Long)

    @Query("DELETE FROM channels")
    suspend fun clearAllChannels()

    @Query("""
        SELECT * FROM channels 
        WHERE last_watched_timestamp IS NOT NULL
          AND (subscription_id IS NULL OR subscription_id IN (SELECT id FROM subscriptions WHERE is_active = 1))
        ORDER BY last_watched_timestamp DESC 
        LIMIT 10
    """)
    fun getRecentChannels(): kotlinx.coroutines.flow.Flow<List<ChannelEntity>>

    @Query("UPDATE channels SET last_watched_timestamp = :timestamp WHERE id = :id")
    suspend fun updateLastWatchedTimestamp(id: Long, timestamp: Long)

    @Query("UPDATE channels SET last_watched_timestamp = NULL")
    suspend fun clearRecentChannels()

    @Transaction
    suspend fun replacePlaylist(channels: List<ChannelEntity>) {
        clearAllChannels()
        insertChannels(channels)
    }
}

@Dao
interface EpgDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpgPrograms(programs: List<EpgProgramEntity>)

    @Query("""
        SELECT * FROM epg_programs 
        WHERE channel_id = :channelId AND end_time > :currentTime 
        ORDER BY start_time ASC
    """)
    suspend fun getEpgForChannel(channelId: String, currentTime: Long): List<EpgProgramEntity>

    @Query("DELETE FROM epg_programs WHERE end_time < :currentTime")
    suspend fun pruneOldEpg(currentTime: Long)

    @Query("DELETE FROM epg_programs")
    suspend fun clearAllEpg()
}
