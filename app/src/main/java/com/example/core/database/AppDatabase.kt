package com.example.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.core.database.dao.ChannelDao
import com.example.core.database.dao.EpgDao
import com.example.core.database.dao.SubscriptionDao
import com.example.core.database.entity.ChannelEntity
import com.example.core.database.entity.ChannelFtsEntity
import com.example.core.database.entity.EpgProgramEntity
import com.example.core.database.entity.SubscriptionEntity

@Database(
    entities = [
        ChannelEntity::class,
        ChannelFtsEntity::class,
        EpgProgramEntity::class,
        SubscriptionEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun channelDao(): ChannelDao
    abstract fun epgDao(): EpgDao
    abstract fun subscriptionDao(): SubscriptionDao
}
