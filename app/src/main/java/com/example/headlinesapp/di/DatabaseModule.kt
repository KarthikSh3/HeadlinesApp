package com.example.headlinesapp.di

import android.content.Context
import androidx.room.Room
import com.example.headlinesapp.data.local.AppDatabase
import com.example.headlinesapp.data.local.SavedArticleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext appContext: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "headlines_db"
        ).build()
    }

    @Provides
    fun provideSavedArticleDao(db: AppDatabase): SavedArticleDao {
        return db.savedArticleDao()
    }
}