package com.example.core.data.parser

import com.example.core.database.dao.ChannelDao
import com.example.core.database.entity.ChannelEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.yield
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.regex.Pattern

class M3uParser(private val channelDao: ChannelDao) {

    companion object {
        private const val CHUNK_SIZE = 500
        private val TVG_ID_PATTERN = Pattern.compile("tvg-id=\"([^\"]+)\"")
        private val LOGO_PATTERN = Pattern.compile("tvg-logo=\"([^\"]+)\"")
        private val GROUP_PATTERN = Pattern.compile("group-title=\"([^\"]+)\"")
    }

    sealed class ParseStatus {
        data class Progress(val channelsLoaded: Int) : ParseStatus()
        object Success : ParseStatus()
        data class Error(val exception: Throwable) : ParseStatus()
    }

    /**
     * Parses M3U playlist from an InputStream in chunks.
     * Inserts into Room in bulk transactions of 500 channels at a time.
     * Prevents loading high volume of objects into RAM (combating OOMs).
     */
    fun parseAndSavePlaylist(inputStream: InputStream, subscriptionId: Long? = null): Flow<ParseStatus> = flow {
        val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
        var line: String?
        var currentName = ""
        var currentTvgId: String? = null
        var currentLogoUrl: String? = null
        var currentGroupTitle = "Uncategorized"
        var customOrder = 0

        val chunkList = ArrayList<ChannelEntity>(CHUNK_SIZE)
        var totalCount = 0

        try {
            // First run, wipe old channels
            if (subscriptionId != null) {
                channelDao.deleteChannelsBySubscription(subscriptionId)
            } else {
                channelDao.clearAllChannels()
            }

            while (reader.readLine().also { line = it } != null) {
                val trimmedLine = line!!.trim()
                if (trimmedLine.isEmpty()) continue

                if (trimmedLine.startsWith("#EXTINF:")) {
                    // Extract name (everything after the last comma)
                    val lastCommaIndex = trimmedLine.lastIndexOf(',')
                    currentName = if (lastCommaIndex != -1 && lastCommaIndex < trimmedLine.length - 1) {
                        trimmedLine.substring(lastCommaIndex + 1).trim()
                    } else {
                        "Unknown Channel"
                    }

                    // Parse attributes tvg-id, tvg-logo & group-title using fast regex
                    val tvgIdMatcher = TVG_ID_PATTERN.matcher(trimmedLine)
                    currentTvgId = if (tvgIdMatcher.find()) tvgIdMatcher.group(1) else null

                    val logoMatcher = LOGO_PATTERN.matcher(trimmedLine)
                    currentLogoUrl = if (logoMatcher.find()) logoMatcher.group(1) else null

                    val groupMatcher = GROUP_PATTERN.matcher(trimmedLine)
                    currentGroupTitle = if (groupMatcher.find()) groupMatcher.group(1) else "Uncategorized"

                } else if (!trimmedLine.startsWith("#")) {
                    // This is the URL line. Create entity and insert
                    val channel = ChannelEntity(
                        name = currentName,
                        tvgId = currentTvgId ?: currentName, // Use name as fallback to match easily
                        groupTitle = currentGroupTitle,
                        logoUrl = currentLogoUrl,
                        streamUrl = trimmedLine,
                        customOrder = customOrder++,
                        subscriptionId = subscriptionId
                    )
                    chunkList.add(channel)
                    totalCount++

                    if (chunkList.size >= CHUNK_SIZE) {
                        // Bulk insert current batch inside database transaction
                        channelDao.insertChannels(chunkList)
                        chunkList.clear()
                        emit(ParseStatus.Progress(totalCount))
                        // Yield to other coroutines to keep app ultra-responsive
                        yield()
                    }
                }
            }

            // Flush remaining elements
            if (chunkList.isNotEmpty()) {
                channelDao.insertChannels(chunkList)
                chunkList.clear()
                emit(ParseStatus.Progress(totalCount))
            }

            emit(ParseStatus.Success)
        } catch (e: Exception) {
            emit(ParseStatus.Error(e))
        } finally {
            try {
                reader.close()
            } catch (ignored: Exception) {}
        }
    }.flowOn(Dispatchers.IO)
}
