package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InstagramDao {
    // Account state
    @Query("SELECT * FROM instagram_account WHERE id = 1 LIMIT 1")
    fun observeAccount(): Flow<InstagramAccountEntity?>

    @Query("SELECT * FROM instagram_account WHERE id = 1 LIMIT 1")
    suspend fun getAccountOnce(): InstagramAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: InstagramAccountEntity)

    // Reels
    @Query("SELECT * FROM instagram_reels ORDER BY publishedAt DESC, syncedAt DESC")
    fun observeAllReels(): Flow<List<InstagramReelEntity>>

    @Query("SELECT * FROM instagram_reels WHERE isVisible = 1 ORDER BY publishedAt DESC, syncedAt DESC")
    fun observeVisibleReels(): Flow<List<InstagramReelEntity>>

    @Query("SELECT * FROM instagram_reels WHERE instagramMediaId = :mediaId OR shortcode = :shortcode LIMIT 1")
    suspend fun findByMediaIdOrShortcode(mediaId: String, shortcode: String): InstagramReelEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReelIgnore(reel: InstagramReelEntity): Long

    @Query(
        """
        UPDATE instagram_reels
        SET reelUrl = :reelUrl,
            caption = :caption,
            thumbnailUrl = :thumbnailUrl,
            mediaUrl = :mediaUrl,
            publishedAt = :publishedAt,
            syncedAt = :syncedAt,
            syncStatus = :syncStatus,
            lastError = ''
        WHERE id = :id
        """
    )
    suspend fun updateSyncedMetadata(
        id: Int,
        reelUrl: String,
        caption: String,
        thumbnailUrl: String,
        mediaUrl: String,
        publishedAt: Long,
        syncedAt: Long,
        syncStatus: String
    )

    @Query("UPDATE instagram_reels SET isVisible = :isVisible WHERE id = :id")
    suspend fun setReelVisibility(id: Int, isVisible: Boolean)

    @Delete
    suspend fun deleteReel(reel: InstagramReelEntity)

    @Query("SELECT COUNT(*) FROM instagram_reels WHERE syncStatus = 'Synced' OR syncStatus = 'Manual'")
    suspend fun countActiveReels(): Int

    @Query("SELECT COUNT(*) FROM instagram_reels WHERE syncStatus = 'Failed'")
    suspend fun countFailedReels(): Int
}
