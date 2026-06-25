package com.example.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.core.data.parser.M3uParser
import com.example.core.database.dao.ChannelDao
import com.example.core.database.dao.SubscriptionDao
import com.example.core.database.entity.ChannelEntity
import com.example.core.database.entity.SubscriptionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.InputStream
import java.util.concurrent.TimeUnit

class ChannelRepository(
    private val channelDao: ChannelDao,
    private val subscriptionDao: SubscriptionDao,
    private val parser: M3uParser,
    private val epgParser: com.example.core.data.parser.EpgParser,
    private val epgDao: com.example.core.database.dao.EpgDao
) {

    /**
     * Exposes unified Channel Paging streams.
     * Integrates with Room's PagingSource to load 40,000+ items with instant rendering.
     */
    fun getPagedChannels(
        category: String?,
        searchQuery: String?
    ): Flow<PagingData<ChannelEntity>> {
        return Pager(
            config = PagingConfig(
                pageSize = 60,
                prefetchDistance = 30,
                enablePlaceholders = false,
                initialLoadSize = 120
            ),
            pagingSourceFactory = {
                if (!searchQuery.isNullOrBlank()) {
                    // Sanitize search query for SQLite FTS4 syntax.
                    // Escapes spaces, appends '*' wildcard to each word for partial matches.
                    val sanitizedQuery = searchQuery.trim()
                        .replace(Regex("[^a-zA-Z0-9 ]"), "")
                        .split("\\s+".toRegex())
                        .filter { it.isNotBlank() }
                        .joinToString(" AND ") { "$it*" }

                    if (sanitizedQuery.isNotBlank()) {
                        if (!category.isNullOrEmpty() && category != "All") {
                            if (category == "Favoris" || category == "Favorites" || category == "My Favorites") {
                                channelDao.searchFavoriteChannelsPaged(sanitizedQuery)
                            } else {
                                channelDao.searchChannelsByCategoryPaged(sanitizedQuery, category)
                            }
                        } else {
                            channelDao.searchChannelsPaged(sanitizedQuery)
                        }
                    } else {
                        if (!category.isNullOrEmpty() && category != "All") {
                            if (category == "Favoris" || category == "Favorites" || category == "My Favorites") {
                                channelDao.getFavoriteChannelsPaged()
                            } else {
                                channelDao.getChannelsByCategoryPaged(category)
                            }
                        } else {
                            channelDao.getAllChannelsPaged()
                        }
                    }
                } else if (!category.isNullOrEmpty() && category != "All") {
                    if (category == "Favoris" || category == "Favorites" || category == "My Favorites") {
                        channelDao.getFavoriteChannelsPaged()
                    } else {
                        channelDao.getChannelsByCategoryPaged(category)
                    }
                } else {
                    channelDao.getAllChannelsPaged()
                }
            }
        ).flow
    }

    fun getFavoriteChannels(): Flow<PagingData<ChannelEntity>> {
        return Pager(
            config = PagingConfig(pageSize = 50, enablePlaceholders = false),
            pagingSourceFactory = { channelDao.getFavoriteChannelsPaged() }
        ).flow
    }

    fun getCategories(): Flow<List<String>> = flow {
        val dbCategories = channelDao.getCategories()
        val list = mutableListOf("All", "My Favorites")
        list.addAll(dbCategories)
        emit(list)
    }

    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        channelDao.updateFavorite(id, isFavorite)
    }

    fun getRecentChannels(): Flow<List<ChannelEntity>> {
        return channelDao.getRecentChannels()
    }

    suspend fun addToRecentChannels(channelId: Long) {
        channelDao.updateLastWatchedTimestamp(channelId, System.currentTimeMillis())
    }

    suspend fun clearRecentChannels() {
        channelDao.clearRecentChannels()
    }

    fun importM3uPlaylist(inputStream: InputStream): Flow<M3uParser.ParseStatus> {
        return parser.parseAndSavePlaylist(inputStream)
    }

    // --- Subscription Management ---

    fun getAllSubscriptionsFlow(): Flow<List<SubscriptionEntity>> = 
        subscriptionDao.getAllSubscriptionsFlow()

    fun getActiveSubscriptionFlow(): Flow<SubscriptionEntity?> = 
        subscriptionDao.getActiveSubscriptionFlow()

    suspend fun getActiveSubscription(): SubscriptionEntity? = 
        subscriptionDao.getActiveSubscription()

    suspend fun insertSubscription(subscription: SubscriptionEntity): Long {
        return subscriptionDao.insertSubscription(subscription)
    }

    suspend fun getSubscriptionById(id: Long): SubscriptionEntity? {
        return subscriptionDao.getSubscriptionById(id)
    }

    suspend fun updateSubscriptionActiveState(id: Long, isActive: Boolean) {
        subscriptionDao.updateSubscriptionActiveState(id, isActive)
    }

    suspend fun deleteChannelsBySubscription(subscriptionId: Long) {
        channelDao.deleteChannelsBySubscription(subscriptionId)
    }

    suspend fun activateSubscription(id: Long) {
        subscriptionDao.deactivateAll()
        subscriptionDao.activateSubscription(id)
    }

    suspend fun deleteSubscription(id: Long) {
        subscriptionDao.deleteSubscription(id)
    }

    suspend fun syncSubscription(subscription: SubscriptionEntity): Flow<M3uParser.ParseStatus> = flow {
        emit(M3uParser.ParseStatus.Progress(0))
        val url = subscription.getM3uUrl()
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) IPTVPlayer")
            .build()
        try {
            val response = withContext(Dispatchers.IO) {
                client.newCall(request).execute()
            }
            if (!response.isSuccessful) {
                emit(M3uParser.ParseStatus.Error(Exception("Erreur de connexion : ${response.code} ${response.message}")))
                return@flow
            }
            val body = response.body
            if (body == null) {
                emit(M3uParser.ParseStatus.Error(Exception("Réponse vide du serveur")))
                return@flow
            }
            val inputStream = body.byteStream()
            parser.parseAndSavePlaylist(inputStream, subscription.id).collect { status ->
                emit(status)
            }
        } catch (e: Exception) {
            emit(M3uParser.ParseStatus.Error(e))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun syncEpg(subscription: SubscriptionEntity): Flow<com.example.core.data.parser.EpgParser.ParseStatus> = flow {
        emit(com.example.core.data.parser.EpgParser.ParseStatus.Progress(0))
        val url = subscription.getEpgUrl()
        if (url == null) {
            emit(com.example.core.data.parser.EpgParser.ParseStatus.Error(Exception("L'abonnement ne supporte pas l'EPG XMLTV.")))
            return@flow
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) IPTVPlayer")
            .build()
        try {
            val response = withContext(Dispatchers.IO) {
                client.newCall(request).execute()
            }
            if (!response.isSuccessful) {
                emit(com.example.core.data.parser.EpgParser.ParseStatus.Error(Exception("Erreur de connexion EPG : ${response.code} ${response.message}")))
                return@flow
            }
            val body = response.body
            if (body == null) {
                emit(com.example.core.data.parser.EpgParser.ParseStatus.Error(Exception("Réponse EPG vide du serveur")))
                return@flow
            }
            val inputStream = body.byteStream()
            epgParser.parseAndSaveEpg(inputStream).collect { status ->
                emit(status)
            }
        } catch (e: Exception) {
            emit(com.example.core.data.parser.EpgParser.ParseStatus.Error(e))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getEpgForChannel(channelId: String): List<com.example.core.database.entity.EpgProgramEntity> {
        val currentTime = System.currentTimeMillis()
        return epgDao.getEpgForChannel(channelId, currentTime)
    }
}
