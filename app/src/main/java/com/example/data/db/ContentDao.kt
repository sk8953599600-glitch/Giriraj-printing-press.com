package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {
    // Blog / Knowledge Articles
    @Query("SELECT * FROM articles ORDER BY sortOrder ASC, updatedAt DESC")
    fun observeAllArticles(): Flow<List<BlogArticleEntity>>

    @Query("SELECT * FROM articles WHERE isPublished = 1 ORDER BY sortOrder ASC, updatedAt DESC")
    fun observePublishedArticles(): Flow<List<BlogArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :id LIMIT 1")
    fun observeArticleById(id: Int): Flow<BlogArticleEntity?>

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun getArticlesCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArticlesIgnore(articles: List<BlogArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: BlogArticleEntity): Long

    @Update
    suspend fun updateArticle(article: BlogArticleEntity)

    @Delete
    suspend fun deleteArticle(article: BlogArticleEntity)

    @Query("UPDATE articles SET isPublished = :published, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setArticlePublished(id: Int, published: Boolean, updatedAt: Long = System.currentTimeMillis())

    // Policy Pages
    @Query("SELECT * FROM policy_pages ORDER BY sortOrder ASC")
    fun observeAllPolicyPages(): Flow<List<PolicyPageEntity>>

    @Query("SELECT * FROM policy_pages WHERE slug = :slug LIMIT 1")
    fun observePolicyPageBySlug(slug: String): Flow<PolicyPageEntity?>

    @Query("SELECT COUNT(*) FROM policy_pages")
    suspend fun getPolicyPagesCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPolicyPagesIgnore(pages: List<PolicyPageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPolicyPage(page: PolicyPageEntity)

    // Google AdSense Settings
    @Query("SELECT * FROM adsense_settings WHERE id = 1 LIMIT 1")
    fun observeAdSenseSettings(): Flow<AdSenseSettingsEntity?>

    @Query("SELECT * FROM adsense_settings WHERE id = 1 LIMIT 1")
    suspend fun getAdSenseSettingsOnce(): AdSenseSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaultAdSenseSettings(settings: AdSenseSettingsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdSenseSettings(settings: AdSenseSettingsEntity)
}
