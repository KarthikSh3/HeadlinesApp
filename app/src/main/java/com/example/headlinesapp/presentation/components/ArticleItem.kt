package com.example.headlinesapp.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import com.example.headlinesapp.data.remote.Article
import com.example.headlinesapp.ui.theme.Dimens

/**
 * Data class to group article-related interactions.
 */
data class ArticleActions(
    val onItemClick: (Article) -> Unit,
    val onSaveClick: (Article) -> Unit
)

/**
 * A reusable UI component that represents a single news article card.
 *
 * @param article The article data to display.
 * @param actions The [ArticleActions] containing click and save callbacks.
 * @param isSaved Boolean state to determine if the favorite icon should be filled.
 */
@Composable
fun ArticleItem(
    article: Article,
    actions: ArticleActions,
    isSaved: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimens.x2)
            .clickable { actions.onItemClick(article) },
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.x1_5)
    ) {
        Row(
            modifier = Modifier
                .padding(Dimens.x2)
                .height(IntrinsicSize.Max),
            verticalAlignment = Alignment.Top
        ) {
            // Article Thumbnail
            AsyncImage(
                model = article.urlToImage,
                contentDescription = "Thumbnail for ${article.title}",
                modifier = Modifier
                    .width(Dimens.ThumbnailSize)
                    .fillMaxHeight()
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )

            // Article Details (Title, Author, and Description)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimens.x2)
                    .fillMaxHeight()
            ) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!article.author.isNullOrBlank()) {
                    Text(
                        text = "By ${article.author}",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Text(
                    text = article.description ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = Dimens.x1)
                )
            }

            // Favorite Toggle Button
            IconButton(
                onClick = { actions.onSaveClick(article) },
                modifier = Modifier.align(Alignment.Top)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (isSaved) "Unsave Article" else "Save Article",
                    tint = if (isSaved) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}
