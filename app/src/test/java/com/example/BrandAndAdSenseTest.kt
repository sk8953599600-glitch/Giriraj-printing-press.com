package com.example

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.AdSenseSettingsEntity
import com.example.data.db.GirirajDatabase
import com.example.data.db.WebsiteSettingsEntity
import com.example.data.db.defaultSeedArticles
import com.example.data.db.defaultSeedPolicyPages
import com.example.util.SeoAdSenseHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BrandAndAdSenseTest {

    @Test
    fun adSenseSafetyGating_blocksWhenDisabledOrMissingIds() {
        val disabled = AdSenseSettingsEntity()
        assertFalse(SeoAdSenseHelper.canRenderAdSlot(disabled, true, "1234567890"))

        val missingPub = disabled.copy(adsEnabled = true, publisherId = "", adClientId = "")
        assertFalse(SeoAdSenseHelper.canRenderAdSlot(missingPub, true, "1234567890"))

        val invalidPub = disabled.copy(adsEnabled = true, publisherId = "fake-id")
        assertFalse(SeoAdSenseHelper.canRenderAdSlot(invalidPub, true, "1234567890"))

        val invalidSlot = disabled.copy(adsEnabled = true, publisherId = "pub-1234567890123456")
        assertFalse(SeoAdSenseHelper.canRenderAdSlot(invalidSlot, true, "abc"))

        val placementOff = disabled.copy(adsEnabled = true, publisherId = "pub-1234567890123456")
        assertFalse(SeoAdSenseHelper.canRenderAdSlot(placementOff, false, "1234567890"))

        val valid = disabled.copy(adsEnabled = true, publisherId = "pub-1234567890123456")
        assertTrue(SeoAdSenseHelper.canRenderAdSlot(valid, true, "1234567890"))
    }

    @Test
    fun seoGenerators_outputValidAdsTxtRobotsSitemapAndJsonLd() {
        val emptySettings = AdSenseSettingsEntity()
        assertTrue(SeoAdSenseHelper.buildAdsTxt(emptySettings).startsWith("# Add your real"))

        val configured = AdSenseSettingsEntity(
            adsEnabled = true,
            publisherId = "pub-1234567890123456",
            siteDomainUrl = "https://girirajbags.example"
        )
        assertEquals(
            "google.com, pub-1234567890123456, DIRECT, f08c47fec0942fa0",
            SeoAdSenseHelper.buildAdsTxt(configured)
        )

        val robots = SeoAdSenseHelper.buildRobotsTxt(configured.siteDomainUrl)
        assertTrue(robots.contains("Disallow: /admin/"))
        assertTrue(robots.contains("Sitemap: https://girirajbags.example/sitemap.xml"))

        val articles = defaultSeedArticles()
        val policies = defaultSeedPolicyPages()
        assertEquals(8, articles.size)
        assertEquals(7, policies.size)

        val sitemap = SeoAdSenseHelper.buildXmlSitemap(configured.siteDomainUrl, articles, policies)
        assertTrue(sitemap.contains("https://girirajbags.example/policy/privacy-policy"))
        assertTrue(sitemap.contains("https://girirajbags.example/guides/bopp-carry-bags-guide"))

        val jsonLd = SeoAdSenseHelper.buildLocalBusinessJsonLd(WebsiteSettingsEntity(), configured.siteDomainUrl)
        assertTrue(jsonLd.contains("\"@type\": \"LocalBusiness\""))
        assertTrue(jsonLd.contains("GIRIRAJ PRINTING PRESS"))

        val snippet = SeoAdSenseHelper.buildVerificationHeadSnippet(configured)
        assertTrue(snippet.contains("client=ca-pub-1234567890123456"))
    }

    @Test
    fun migration2To3_preservesTablesAndSeedsContent() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "test_migration_2_3.db"
        context.deleteDatabase(dbName)

        // Create a minimal v2 database file with customers table containing 1 row
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `customers` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `customerCode` TEXT NOT NULL,
                            `mobileNumber` TEXT NOT NULL,
                            `fullName` TEXT NOT NULL,
                            `businessName` TEXT NOT NULL,
                            `defaultAddress` TEXT NOT NULL,
                            `createdAt` INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_customers_mobileNumber` ON `customers` (`mobileNumber`)")
                    db.execSQL(
                        "INSERT INTO customers (customerCode, mobileNumber, fullName, businessName, defaultAddress, createdAt) VALUES ('CUST-1001', '9876543210', 'Test Buyer', 'Test Shop', 'Delhi', 1000)"
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val rawDb = helper.writableDatabase
        GirirajDatabase.MIGRATION_2_3.migrate(rawDb)

        // Verify original customer row survived untouched
        rawDb.query("SELECT mobileNumber FROM customers").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("9876543210", cursor.getString(0))
        }
        // Verify new v3 tables exist and can be queried
        rawDb.query("SELECT COUNT(*) FROM articles").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
        }
        rawDb.close()
        context.deleteDatabase(dbName)

        // Verify in-memory Room v3 seeding works cleanly
        val roomDb = Room.inMemoryDatabaseBuilder(context, GirirajDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            GirirajDatabase.seedContentIfEmpty(roomDb.contentDao())
            assertEquals(8, roomDb.contentDao().observeAllArticles().first().size)
            assertEquals(7, roomDb.contentDao().observeAllPolicyPages().first().size)
            val ads = roomDb.contentDao().observeAdSenseSettings().first()
            assertFalse(ads?.adsEnabled ?: true)
            assertEquals("", ads?.publisherId)
        } finally {
            roomDb.close()
        }
    }
}
