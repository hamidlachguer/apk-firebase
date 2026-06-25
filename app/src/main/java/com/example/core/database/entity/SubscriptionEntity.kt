package com.example.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "type") val type: String, // "M3U" or "XTREAM"
    @ColumnInfo(name = "url") val url: String,
    @ColumnInfo(name = "username") val username: String? = null,
    @ColumnInfo(name = "password") val password: String? = null,
    @ColumnInfo(name = "is_active") val isActive: Boolean = false
) {
    fun getM3uUrl(): String {
        if (type == "M3U") return url
        
        // Sanitize server URL for Xtream Codes
        val sanitizedUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
            "http://$url"
        } else {
            url
        }.trimEnd('/')
        
        return "$sanitizedUrl/get.php?username=$username&password=$password&output=ts"
    }

    fun getEpgUrl(): String? {
        if (type == "XTREAM") {
            val sanitizedUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
                "http://$url"
            } else {
                url
            }.trimEnd('/')
            return "$sanitizedUrl/xmltv.php?username=$username&password=$password"
        }
        return null
    }
}
