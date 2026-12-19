package com.example.data

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.example.data.db.GirirajDatabase
import com.example.data.db.InstagramAccountEntity
import com.example.data.db.InstagramConnectionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Periodic background synchronization using Android's built-in JobScheduler.
 * Runs approximately every 6 hours when Auto Sync is enabled and network is available.
 * Never claims instant/real-time synchronization.
 */
object InstagramSyncScheduler {
    private const val JOB_ID = 4109
    private const val SIX_HOURS_MS = 6L * 60L * 60L * 1000L

    fun schedulePeriodicSync(context: Context, intervalHours: Int = 6) {
        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
        val intervalMs = (intervalHours.coerceIn(1, 24)).toLong() * 60L * 60L * 1000L
        val jobInfo = JobInfo.Builder(JOB_ID, ComponentName(context, InstagramSyncJobService::class.java))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setPeriodic(intervalMs.coerceAtLeast(15L * 60L * 1000L))
            .setPersisted(false)
            .build()
        scheduler.schedule(jobInfo)
    }

    fun cancelPeriodicSync(context: Context) {
        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
        scheduler.cancel(JOB_ID)
    }

    suspend fun performSyncNow(context: Context): String {
        val db = GirirajDatabase.getInstance(context)
        val igDao = db.instagramDao()
        val vault = InstagramTokenVault(context)
        val existingAccount = igDao.getAccountOnce() ?: InstagramAccountEntity()
        val token = vault.getAccessToken()
        val config = InstagramApiService.currentConfig()
        val now = System.currentTimeMillis()

        if (!config.isOAuthReady && token.isNullOrBlank()) {
            cancelPeriodicSync(context)
            igDao.upsertAccount(
                existingAccount.copy(
                    isConnected = false,
                    autoSyncEnabled = false,
                    connectionStatus = InstagramConnectionStatus.CONFIGURATION_REQUIRED,
                    lastSyncAt = now,
                    lastSyncStatus = "Auto-sync disabled (optional)",
                    lastSyncError = config.missingRequirements.joinToString(" • "),
                    updatedAt = now
                )
            )
            return "Instagram auto-sync is optional and currently disabled. Manual Reel URLs work normally."
        }

        if (token.isNullOrBlank()) {
            igDao.upsertAccount(
                existingAccount.copy(
                    isConnected = false,
                    connectionStatus = InstagramConnectionStatus.NOT_CONNECTED,
                    lastSyncAt = now,
                    lastSyncStatus = "Not Connected",
                    lastSyncError = "Connect your Instagram Business/Creator account first.",
                    updatedAt = now
                )
            )
            return "Connect your Instagram account to sync Reels."
        }

        return when (val result = InstagramApiService.fetchReels(token, config)) {
            is InstagramApiResult.Success -> {
                var added = 0
                var updated = 0
                result.data.forEach { reel ->
                    val existing = igDao.findByMediaIdOrShortcode(reel.instagramMediaId, reel.shortcode)
                    if (existing == null) {
                        val rowId = igDao.insertReelIgnore(reel)
                        if (rowId > 0L) added++
                    } else {
                        igDao.updateSyncedMetadata(
                            id = existing.id,
                            reelUrl = reel.reelUrl,
                            caption = reel.caption,
                            thumbnailUrl = reel.thumbnailUrl,
                            mediaUrl = reel.mediaUrl,
                            publishedAt = reel.publishedAt,
                            syncedAt = now,
                            syncStatus = reel.syncStatus
                        )
                        updated++
                    }
                }
                val profileResult = InstagramApiService.fetchProfile(token, config)
                val latestProfile = (profileResult as? InstagramApiResult.Success)?.data
                igDao.upsertAccount(
                    existingAccount.copy(
                        isConnected = true,
                        instagramUserId = latestProfile?.userId ?: existingAccount.instagramUserId,
                        username = latestProfile?.username?.ifBlank { existingAccount.username } ?: existingAccount.username,
                        displayName = latestProfile?.displayName?.ifBlank { existingAccount.displayName } ?: existingAccount.displayName,
                        accountType = latestProfile?.accountType?.ifBlank { existingAccount.accountType } ?: existingAccount.accountType,
                        profilePictureUrl = latestProfile?.profilePictureUrl?.ifBlank { existingAccount.profilePictureUrl } ?: existingAccount.profilePictureUrl,
                        mediaCount = latestProfile?.mediaCount ?: existingAccount.mediaCount,
                        connectionStatus = InstagramConnectionStatus.CONNECTED,
                        lastSyncAt = now,
                        lastSyncStatus = "Synced $added new, $updated updated",
                        lastSyncError = "",
                        updatedAt = now
                    )
                )
                "Synced $added new Reel(s), updated $updated existing."
            }

            is InstagramApiResult.TokenExpired -> {
                igDao.upsertAccount(
                    existingAccount.copy(
                        isConnected = false,
                        connectionStatus = InstagramConnectionStatus.TOKEN_EXPIRED,
                        lastSyncAt = now,
                        lastSyncStatus = "Token Expired",
                        lastSyncError = result.message,
                        updatedAt = now
                    )
                )
                result.message
            }

            is InstagramApiResult.RateLimited -> {
                igDao.upsertAccount(
                    existingAccount.copy(
                        lastSyncAt = now,
                        lastSyncStatus = "Rate Limited",
                        lastSyncError = result.message,
                        updatedAt = now
                    )
                )
                result.message
            }

            is InstagramApiResult.PermissionMissing -> {
                igDao.upsertAccount(
                    existingAccount.copy(
                        connectionStatus = InstagramConnectionStatus.SYNC_ERROR,
                        lastSyncAt = now,
                        lastSyncStatus = "Permission Missing",
                        lastSyncError = result.message,
                        updatedAt = now
                    )
                )
                result.message
            }

            is InstagramApiResult.Error -> {
                igDao.upsertAccount(
                    existingAccount.copy(
                        connectionStatus = InstagramConnectionStatus.SYNC_ERROR,
                        lastSyncAt = now,
                        lastSyncStatus = "Failed",
                        lastSyncError = result.message,
                        updatedAt = now
                    )
                )
                result.message
            }
        }
    }
}

class InstagramSyncJobService : JobService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartJob(params: JobParameters?): Boolean {
        serviceScope.launch {
            runCatching { InstagramSyncScheduler.performSyncNow(applicationContext) }
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        serviceScope.cancel()
        return true
    }
}
