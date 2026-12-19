package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object InstagramConnectionStatus {
    const val NOT_CONNECTED = "Not Connected"
    const val CONFIGURATION_REQUIRED = "Configuration Required"
    const val CONNECTED = "Connected"
    const val TOKEN_EXPIRED = "Token Expired"
    const val SYNC_ERROR = "Sync Error"
}

object InstagramReelSource {
    const val API = "API"
    const val MANUAL_BACKUP = "MANUAL_BACKUP"
}

object InstagramReelSyncStatus {
    const val SYNCED = "Synced"
    const val FAILED = "Failed"
    const val MANUAL = "Manual"
}

@Entity(tableName = "instagram_account")
data class InstagramAccountEntity(
    @PrimaryKey val id: Int = 1,
    val isConnected: Boolean = false,
    val instagramUserId: String = "",
    val username: String = "",
    val displayName: String = "",
    val accountType: String = "",
    val profilePictureUrl: String = "",
    val mediaCount: Int = 0,
    val connectionStatus: String = InstagramConnectionStatus.NOT_CONNECTED,
    val autoSyncEnabled: Boolean = false,
    val syncIntervalHours: Int = 6,
    val lastSyncAt: Long = 0L,
    val lastSyncStatus: String = "Never synced",
    val lastSyncError: String = "",
    val tokenExpiresAt: Long = 0L,
    val backendSyncedMode: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "instagram_reels",
    indices = [
        Index(value = ["instagramMediaId"], unique = true),
        Index(value = ["shortcode"], unique = true)
    ]
)
data class InstagramReelEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val instagramMediaId: String,
    val shortcode: String,
    val reelUrl: String,
    val caption: String = "",
    val thumbnailUrl: String = "",
    val mediaUrl: String = "",
    val publishedAt: Long = 0L,
    val syncedAt: Long = System.currentTimeMillis(),
    val isVisible: Boolean = true,
    val sourceType: String = InstagramReelSource.API,
    val syncStatus: String = InstagramReelSyncStatus.SYNCED,
    val lastError: String = ""
)
