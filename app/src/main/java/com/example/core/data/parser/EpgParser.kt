package com.example.core.data.parser

import android.util.Xml
import com.example.core.database.dao.EpgDao
import com.example.core.database.entity.EpgProgramEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.yield
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class EpgParser(private val epgDao: EpgDao) {

    companion object {
        private const val CHUNK_SIZE = 500
    }

    sealed class ParseStatus {
        data class Progress(val programsLoaded: Int) : ParseStatus()
        object Success : ParseStatus()
        data class Error(val exception: Throwable) : ParseStatus()
    }

    fun parseAndSaveEpg(inputStream: InputStream): Flow<ParseStatus> = flow {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(inputStream, "UTF-8")

        val chunkList = ArrayList<EpgProgramEntity>(CHUNK_SIZE)
        var totalCount = 0

        try {
            // Wipe out old EPG programs before importing new ones
            epgDao.clearAllEpg()

            var eventType = parser.eventType
            var currentChannelId: String? = null
            var startTime: Long = 0
            var endTime: Long = 0
            var currentTitle: String? = null
            var currentDesc: String? = null

            while (eventType != XmlPullParser.END_DOCUMENT) {
                val tagName = parser.name
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        if (tagName == "programme") {
                            currentChannelId = parser.getAttributeValue(null, "channel")
                            val startStr = parser.getAttributeValue(null, "start")
                            val stopStr = parser.getAttributeValue(null, "stop")
                            startTime = parseXmltvDate(startStr)
                            endTime = parseXmltvDate(stopStr)
                            currentTitle = null
                            currentDesc = null
                        } else if (tagName == "title" && currentChannelId != null) {
                            currentTitle = parser.nextText()
                        } else if (tagName == "desc" && currentChannelId != null) {
                            currentDesc = parser.nextText()
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (tagName == "programme") {
                            if (currentChannelId != null && currentTitle != null) {
                                val program = EpgProgramEntity(
                                    channelId = currentChannelId,
                                    title = currentTitle,
                                    description = currentDesc,
                                    startTime = startTime,
                                    endTime = endTime
                                )
                                chunkList.add(program)
                                totalCount++

                                if (chunkList.size >= CHUNK_SIZE) {
                                    epgDao.insertEpgPrograms(chunkList)
                                    chunkList.clear()
                                    emit(ParseStatus.Progress(totalCount))
                                    yield()
                                }
                            }
                            currentChannelId = null
                        }
                    }
                }
                eventType = parser.next()
            }

            // Flush remaining elements
            if (chunkList.isNotEmpty()) {
                epgDao.insertEpgPrograms(chunkList)
                chunkList.clear()
                emit(ParseStatus.Progress(totalCount))
            }

            emit(ParseStatus.Success)
        } catch (e: Exception) {
            emit(ParseStatus.Error(e))
        } finally {
            try {
                inputStream.close()
            } catch (ignored: Exception) {}
        }
    }.flowOn(Dispatchers.IO)

    private fun parseXmltvDate(dateStr: String?): Long {
        if (dateStr == null) return 0L
        val cleanDate = dateStr.trim()
        val formats = listOf(
            "yyyyMMddHHmmss Z",
            "yyyyMMddHHmmss",
            "yyyy-MM-dd HH:mm:ss Z",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (format in formats) {
            try {
                val sdf = SimpleDateFormat(format, Locale.US)
                if (format.endsWith("'Z'")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = sdf.parse(cleanDate)
                if (date != null) {
                    return date.time
                }
            } catch (e: Exception) {
                // Try next format
            }
        }
        try {
            if (cleanDate.length >= 14) {
                val year = cleanDate.substring(0, 4).toInt()
                val month = cleanDate.substring(4, 6).toInt() - 1
                val day = cleanDate.substring(6, 8).toInt()
                val hour = cleanDate.substring(8, 10).toInt()
                val minute = cleanDate.substring(10, 12).toInt()
                val second = cleanDate.substring(12, 14).toInt()
                val calendar = java.util.Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                calendar.set(year, month, day, hour, minute, second)
                return calendar.timeInMillis
            }
        } catch (e: Exception) {}
        return 0L
    }
}
