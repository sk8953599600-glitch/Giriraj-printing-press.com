package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.InstagramApiResult
import com.example.data.InstagramApiService
import com.example.data.InstagramConfigStatus
import com.example.data.db.GirirajDatabase
import com.example.data.db.InstagramAccountEntity
import com.example.data.db.InstagramConnectionStatus
import com.example.data.db.InstagramReelEntity
import com.example.data.db.InstagramReelSource
import com.example.data.db.InstagramReelSyncStatus
import com.example.util.InstagramUrlParser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class InstagramIntegrationTest {

    @Test
    fun urlParser_validatesStrictInstagramHostsAndBuildsOfficialEmbed() {
        assertEquals(
            "CxAbCdEf123",
            InstagramUrlParser.extractShortcode("https://www.instagram.com/reel/CxAbCdEf123/?igsh=abc")
        )
        assertEquals(
            "https://www.instagram.com/reel/CxAbCdEf123/",
            InstagramUrlParser.normalizeReelPermalink("https://instagram.com/reels/CxAbCdEf123")
        )
        assertEquals(
            "https://www.instagram.com/reel/CxAbCdEf123/embed/captioned/",
            InstagramUrlParser.buildOfficialEmbedUrl("CxAbCdEf123")
        )

        // Block untrusted schemes and hosts
        assertNull(InstagramUrlParser.extractShortcode("javascript:alert(1)"))
        assertNull(InstagramUrlParser.extractShortcode("file:///etc/passwd"))
        assertNull(InstagramUrlParser.extractShortcode("https://evil.example/reel/CxAbCdEf123/"))
        assertFalse(InstagramUrlParser.isAllowedWebViewHost("https://evil.example/reel/CxAbCdEf123/"))
        assertFalse(InstagramUrlParser.isAllowedWebViewHost("http://www.instagram.com/reel/CxAbCdEf123/"))
        assertTrue(InstagramUrlParser.isAllowedWebViewHost("https://www.instagram.com/reel/CxAbCdEf123/embed/captioned/"))
    }

    @Test
    fun apiService_buildsOfficialOAuthUrlAndMapsMetaErrors() {
        val config = InstagramConfigStatus(
            appId = "1234567890",
            redirectUri = "girirajbags://instagram-auth",
            backendUrl = "https://backend.giriraj.example"
        )
        assertTrue(config.isOAuthReady)
        val authUrl = InstagramApiService.buildAuthorizationUrl(config, "csrf_state_123")
        assertNotNull(authUrl)
        assertTrue(authUrl!!.startsWith("https://www.instagram.com/oauth/authorize"))
        assertTrue(authUrl.contains("scope=instagram_business_basic"))
        assertTrue(authUrl.contains("state=csrf_state_123"))

        val unconfigured = InstagramConfigStatus("", "girirajbags://instagram-auth", "")
        assertFalse(unconfigured.isOAuthReady)
        assertEquals(2, unconfigured.missingRequirements.size)

        assertTrue(InstagramApiService.mapApiError(400, """{"error":{"code":190,"message":"Expired"}}""") is InstagramApiResult.TokenExpired)
        assertTrue(InstagramApiService.mapApiError(429, """{"error":{"code":4,"message":"Limit"}}""") is InstagramApiResult.RateLimited)
        assertTrue(InstagramApiService.mapApiError(403, """{"error":{"code":200,"message":"Perm"}}""") is InstagramApiResult.PermissionMissing)
        assertTrue(InstagramApiService.parseIsoTimestamp("2026-12-18T08:00:00+0000") > 0L)
    }

    @Test
    fun migration3To4_preservesDataAndEnforcesReelDeduplicationAndVisibility() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_3_4.db"
        context.deleteDatabase(dbName)

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `product_videos` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `productId` INTEGER,
                            `title` TEXT NOT NULL,
                            `description` TEXT NOT NULL,
                            `videoUri` TEXT NOT NULL,
                            `thumbnailUriOrRes` TEXT NOT NULL,
                            `isResourceThumb` INTEGER NOT NULL,
                            `instagramUrl` TEXT NOT NULL,
                            `categoryTag` TEXT NOT NULL,
                            `durationLabel` TEXT NOT NULL,
                            `createdAt` INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        "INSERT INTO product_videos (title, description, videoUri, thumbnailUriOrRes, isResourceThumb, instagramUrl, categoryTag, durationLabel, createdAt) VALUES ('Press Demo', 'Preserved', '', 'bag_zari_aur_zewar', 1, '', 'Reels', '0:24', 1000)"
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val rawDb = helper.writableDatabase
        GirirajDatabase.MIGRATION_3_4.migrate(rawDb)

        rawDb.query("SELECT title FROM product_videos").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Press Demo", cursor.getString(0))
        }
        rawDb.close()
        context.deleteDatabase(dbName)

        // In-memory Room v4 duplicate prevention + visibility toggle
        val db = Room.inMemoryDatabaseBuilder(context, GirirajDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val igDao = db.instagramDao()
            igDao.upsertAccount(InstagramAccountEntity(connectionStatus = InstagramConnectionStatus.NOT_CONNECTED))
            assertEquals(InstagramConnectionStatus.NOT_CONNECTED, igDao.getAccountOnce()?.connectionStatus)

            val reel = InstagramReelEntity(
                instagramMediaId = "17900112233",
                shortcode = "TestReel01",
                reelUrl = "https://www.instagram.com/reel/TestReel01/",
                caption = "Custom carry bag run",
                sourceType = InstagramReelSource.API,
                syncStatus = InstagramReelSyncStatus.SYNCED
            )
            val firstId = igDao.insertReelIgnore(reel)
            assertTrue(firstId > 0L)

            // Same media ID or same shortcode must be rejected silently
            assertEquals(-1L, igDao.insertReelIgnore(reel))
            assertEquals(-1L, igDao.insertReelIgnore(reel.copy(instagramMediaId = "manual_TestReel01")))
            assertEquals(1, igDao.observeAllReels().first().size)

            // Hide reel from storefront without deleting it
            igDao.setReelVisibility(firstId.toInt(), false)
            assertEquals(0, igDao.observeVisibleReels().first().size)
            assertEquals(1, igDao.observeAllReels().first().size)
        } finally {
            db.close()
        }
    }
}
