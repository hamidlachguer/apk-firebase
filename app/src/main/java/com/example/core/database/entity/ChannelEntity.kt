package com.example.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "channels",
    indices = [
        Index(value = ["group_title"]),
        Index(value = ["is_favorite"]),
        Index(value = ["stream_url"], unique = true),
        Index(value = ["subscription_id"]),
        Index(value = ["last_watched_timestamp"])
    ]
)
data class ChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "tvg_id") val tvgId: String? = null,
    @ColumnInfo(name = "group_title") val groupTitle: String, // Category
    @ColumnInfo(name = "logo_url") val logoUrl: String?,
    @ColumnInfo(name = "stream_url") val streamUrl: String,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "custom_order") val customOrder: Int = 0,
    @ColumnInfo(name = "subscription_id") val subscriptionId: Long? = null,
    @ColumnInfo(name = "last_watched_timestamp") val lastWatchedTimestamp: Long? = null
)

/**
 * FTS4 virtual table for lightning-fast search on 40,000+ channels.
 * Room automatically synchronizes this content table via database triggers.
 */
@Entity(tableName = "channels_fts")
@Fts4(contentEntity = ChannelEntity::class)
data class ChannelFtsEntity(
    @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Long,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "group_title") val groupTitle: String
)

@Entity(
    tableName = "epg_programs",
    indices = [
        Index(value = ["channel_id"]),
        Index(value = ["start_time", "end_time"])
    ]
)
data class EpgProgramEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "channel_id") val channelId: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "description") val description: String?,
    @ColumnInfo(name = "start_time") val startTime: Long, // Epoch millis
    @ColumnInfo(name = "end_time") val endTime: Long // Epoch millis
)
