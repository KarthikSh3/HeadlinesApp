package com.example.headlinesapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow


@Dao
interface SavedArticleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: SavedArticle)

    @Query("SELECT * FROM saved_articles ORDER BY publishedAt DESC")
    fun getAllArticlesFlow(): Flow<List<SavedArticle>>

    @Delete
    suspend fun deleteArticle(article: SavedArticle)

    @Query("DELETE FROM saved_articles WHERE url = :url")
    suspend fun deleteByUrl(url: String)
}