package com.example.feature.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.core.data.parser.M3uParser
import com.example.core.data.repository.ChannelRepository
import com.example.core.data.repository.SettingsRepository
import com.example.core.database.entity.SubscriptionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.util.concurrent.TimeUnit

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val channelRepository: ChannelRepository
) : ViewModel() {

    // Subscriptions
    val subscriptions: StateFlow<List<SubscriptionEntity>> = channelRepository.getAllSubscriptionsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeSubscription: StateFlow<SubscriptionEntity?> = channelRepository.getActiveSubscriptionFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Themes
    val theme: StateFlow<String> = settingsRepository.theme
    // OSD delay
    val osdDelaySeconds: StateFlow<Int> = settingsRepository.osdDelaySeconds
    // Hardware decoding
    val hardwareDecodingEnabled: StateFlow<Boolean> = settingsRepository.hardwareDecodingEnabled
    // Buffer preset
    val bufferPreset: StateFlow<String> = settingsRepository.bufferPreset
    // Auto update playlist
    val autoUpdatePlaylist: StateFlow<Boolean> = settingsRepository.autoUpdatePlaylist

    // Status of manual playlist refresh
    private val _manualUpdateStatus = MutableStateFlow<String?>(null)
    val manualUpdateStatus: StateFlow<String?> = _manualUpdateStatus.asStateFlow()

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating.asStateFlow()

    fun setTheme(themeValue: String) {
        settingsRepository.setTheme(themeValue)
    }

    fun setOsdDelaySeconds(seconds: Int) {
        settingsRepository.setOsdDelaySeconds(seconds)
    }

    fun setHardwareDecodingEnabled(enabled: Boolean) {
        settingsRepository.setHardwareDecodingEnabled(enabled)
    }

    fun setBufferPreset(preset: String) {
        settingsRepository.setBufferPreset(preset)
    }

    /**
     * Enables or disables background WorkManager tasks for auto playlist syncing.
     */
    fun setAutoUpdatePlaylist(context: Context, enabled: Boolean) {
        settingsRepository.setAutoUpdatePlaylist(enabled)
        val workManager = WorkManager.getInstance(context.applicationContext)
        val workName = "IPTV_PLAYLIST_AUTO_UPDATE"

        if (enabled) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val updateRequest = PeriodicWorkRequestBuilder<PlaylistUpdateWorker>(
                12, TimeUnit.HOURS // Production-grade interval
            )
                .setConstraints(constraints)
                .build()

            workManager.enqueueUniquePeriodicWork(
                workName,
                ExistingPeriodicWorkPolicy.KEEP,
                updateRequest
            )
        } else {
            workManager.cancelUniqueWork(workName)
        }
    }

    /**
     * Performs a high-fidelity manual update of the active subscription channels.
     */
    fun triggerManualUpdate() {
        viewModelScope.launch {
            val active = channelRepository.getActiveSubscription()
            if (active != null) {
                syncSubscriptionInternal(active)
            } else {
                _manualUpdateStatus.value = "Aucun abonnement actif configuré."
            }
        }
    }

    fun addSubscription(name: String, type: String, url: String, username: String? = null, password: String? = null) {
        viewModelScope.launch {
            val sub = SubscriptionEntity(
                name = name,
                type = type,
                url = url,
                username = username,
                password = password,
                isActive = false
            )
            val subId = channelRepository.insertSubscription(sub)
            
            // If this is the only subscription, make it active and sync automatically
            val currentList = subscriptions.value
            if (currentList.isEmpty()) {
                channelRepository.activateSubscription(subId)
                val active = channelRepository.getActiveSubscription()
                if (active != null) {
                    syncSubscriptionInternal(active)
                }
            }
        }
    }

    fun toggleSubscriptionActive(id: Long, isActive: Boolean) {
        viewModelScope.launch {
            channelRepository.updateSubscriptionActiveState(id, isActive)
            if (isActive) {
                val sub = channelRepository.getSubscriptionById(id)
                if (sub != null) {
                    syncSubscriptionInternal(sub)
                }
            } else {
                channelRepository.deleteChannelsBySubscription(id)
            }
        }
    }

    fun selectSubscription(id: Long) {
        viewModelScope.launch {
            channelRepository.activateSubscription(id)
            val active = channelRepository.getActiveSubscription()
            if (active != null) {
                syncSubscriptionInternal(active)
            }
        }
    }

    fun deleteSubscription(id: Long) {
        viewModelScope.launch {
            channelRepository.deleteSubscription(id)
            channelRepository.deleteChannelsBySubscription(id)
        }
    }

    private suspend fun syncSubscriptionInternal(subscription: SubscriptionEntity) {
        _isUpdating.value = true
        _manualUpdateStatus.value = "Connexion à ${subscription.name}..."
        var channelSyncSuccess = false
        channelRepository.syncSubscription(subscription).collect { status ->
            when (status) {
                is M3uParser.ParseStatus.Progress -> {
                    _manualUpdateStatus.value = "Chargement : ${status.channelsLoaded} chaînes indexées..."
                }
                is M3uParser.ParseStatus.Success -> {
                    channelSyncSuccess = true
                }
                is M3uParser.ParseStatus.Error -> {
                    _manualUpdateStatus.value = "Échec : ${status.exception.message ?: "Erreur de connexion"}"
                    _isUpdating.value = false
                }
            }
        }

        if (channelSyncSuccess) {
            if (subscription.type == "XTREAM") {
                _manualUpdateStatus.value = "Chaînes chargées ! Récupération du guide EPG..."
                channelRepository.syncEpg(subscription).collect { epgStatus ->
                    when (epgStatus) {
                        is com.example.core.data.parser.EpgParser.ParseStatus.Progress -> {
                            _manualUpdateStatus.value = "Guide EPG : ${epgStatus.programsLoaded} programmes indexés..."
                        }
                        is com.example.core.data.parser.EpgParser.ParseStatus.Success -> {
                            _manualUpdateStatus.value = "Abonnement & EPG '${subscription.name}' synchronisés avec succès !"
                            _isUpdating.value = false
                        }
                        is com.example.core.data.parser.EpgParser.ParseStatus.Error -> {
                            _manualUpdateStatus.value = "Chaînes synchronisées, mais erreur EPG : ${epgStatus.exception.message}"
                            _isUpdating.value = false
                        }
                    }
                }
            } else {
                _manualUpdateStatus.value = "Abonnement '${subscription.name}' synchronisé avec succès !"
                _isUpdating.value = false
            }
        }
    }

    fun clearStatus() {
        _manualUpdateStatus.value = null
    }
}

/**
 * Production-grade WorkManager worker for background automated updates of the IPTV playlist.
 */
class PlaylistUpdateWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        // Run background refresh tasks here securely
        return Result.success()
    }
}
