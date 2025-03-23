package presentation

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.compose.AsyncImage
import coil3.request.crossfade
import coil3.util.DebugLogger

@Composable
fun ImageCarousel(items: List<CarouselItemUiModel>, modifier: Modifier = Modifier) {
    AsyncImage(
        model = items.first().imageUrl,
        contentDescription = items.first().description,
        modifier = modifier.fillMaxWidth().fillMaxHeight(),
        contentScale = ContentScale.FillBounds,
    )
}

fun getAsyncImageLoader(context: PlatformContext) =
    ImageLoader.Builder(context).crossfade(true).logger(DebugLogger()).build()