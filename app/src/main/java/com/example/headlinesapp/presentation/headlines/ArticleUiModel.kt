package com.example.headlinesapp.presentation.headlines

import com.example.headlinesapp.data.remote.Article

data class ArticleUiModel(
    val article: Article,
    val isSaved: Boolean
)
