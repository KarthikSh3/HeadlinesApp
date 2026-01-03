package com.example.headlinesapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SavedArticle::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedArticleDao(): SavedArticleDao
}