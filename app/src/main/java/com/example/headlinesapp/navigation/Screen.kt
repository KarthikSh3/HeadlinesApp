import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.headlinesapp.R

sealed class Screen(
    val route: String, @get:StringRes val label: Int, // Added @get: target and ensured type is Int
    val icon: ImageVector
) {

    object Headlines : Screen(
        route = "headlines",
        label = R.string.nav_headlines,
        icon = Icons.Default.Home
    )

    object Sources : Screen(
        route = "sources",
        label = R.string.nav_sources,
        icon = Icons.AutoMirrored.Filled.List
    )

    object Saved : Screen(
        route = "saved",
        label = R.string.nav_saved,
        icon = Icons.Default.Favorite
    )
}
