package com.example.core.di

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.core.data.parser.M3uParser
import com.example.core.data.repository.ChannelRepository
import com.example.core.database.AppDatabase

class AppContainer(private val context: Context) {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "premium_iptv.db"
        )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
    }

    val channelDao by lazy { database.channelDao() }
    
    val epgDao by lazy { database.epgDao() }

    val subscriptionDao by lazy { database.subscriptionDao() }

    val m3uParser by lazy { M3uParser(channelDao) }

    val epgParser by lazy { com.example.core.data.parser.EpgParser(epgDao) }

    val channelRepository by lazy {
        ChannelRepository(channelDao, subscriptionDao, m3uParser, epgParser, epgDao)
    }

    val securePrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context.applicationContext,
            "premium_iptv_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    val settingsRepository by lazy {
        com.example.core.data.repository.SettingsRepository(securePrefs)
    }
}
