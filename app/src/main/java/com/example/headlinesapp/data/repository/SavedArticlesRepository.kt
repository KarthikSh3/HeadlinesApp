package com.example.headlinesapp.data.repository

import com.example.headlinesapp.data.local.SavedArticle
import com.example.headlinesapp.data.local.SavedArticleDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavedArticlesRepository @Inject constructor(
    private val dao: SavedArticleDao
) {

    suspend fun saveArticle(article: SavedArticle) {
        dao.insertArticle(article)
    }

    fun getSavedArticles(): Flow<List<SavedArticle>> {
        return dao.getAllArticlesFlow()
    }

    suspend fun deleteByUrl(url: String) {
        dao.deleteByUrl(url)
    }
}