package com.example.headlinesapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "saved_articles")
data class SavedArticle(
    @PrimaryKey val url: String,
    val title: String,
    val description: String?,
    val author: String?,
    val urlToImage: String?,
    val publishedAt: String,
    val sourceId: String?,
    val sourceName: String?
)
