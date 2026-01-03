package com.example.headlinesapp.util


import com.example.headlinesapp.data.remote.Article
import com.example.headlinesapp.data.remote.NewsResponse
import com.example.headlinesapp.data.remote.Source

// This is a top-level function. No "object" container needed.
fun createMockArticle(
    id: String,
    sourceId: String? = "bbc-news",
    sourceName: String = "BBC"
): Article = Article(
    source = Source(id = sourceId, name = sourceName),
    author = "Author $id",
    title = "Title $id",
    description = "Description $id",
    url = "https://news.com/$id",
    urlToImage = null,
    publishedAt = "2024-01-01",
    content = null
)

fun createMockResponse(articles: List<Article>): NewsResponse = NewsResponse(
    status = "ok",
    totalResults = articles.size,
    articles = articles
)


fun createMockSource(id: String, name: String) = Source(
    id = id,
    name = name
)
