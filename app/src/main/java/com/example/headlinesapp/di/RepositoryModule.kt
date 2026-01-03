
package com.example.headlinesapp.di

import com.example.headlinesapp.api.NewsApiService
import com.example.headlinesapp.data.local.SavedArticleDao
import com.example.headlinesapp.data.repository.HeadlinesRepository
import com.example.headlinesapp.data.repository.SavedArticlesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideHeadlinesRepository(api: NewsApiService): HeadlinesRepository {
        return HeadlinesRepository(api)
    }

    @Provides
    @Singleton
    fun provideSavedArticlesRepository(dao: SavedArticleDao): SavedArticlesRepository {
        return SavedArticlesRepository(dao)
    }
}
