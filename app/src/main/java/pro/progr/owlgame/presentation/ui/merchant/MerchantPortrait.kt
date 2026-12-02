package pro.progr.owlgame.presentation.ui.merchant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest

@Composable
fun MerchantPortrait(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier
) {
    if (imageUrl.isNullOrBlank()) return

    var failed by remember(imageUrl) { mutableStateOf(false) }
    if (failed) return

    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .diskCachePolicy(CachePolicy.DISABLED)
            .build(),
        contentDescription = contentDescription,
        modifier = modifier,
        onError = { failed = true }
    )
}
