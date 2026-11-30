package fr.m2.pokequiz.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.mystery_pokemon
import fr.m2.pokequiz.resources.pokemon_artwork
import org.jetbrains.compose.resources.stringResource

internal fun pokemonImageSaturation(grayscale: Boolean): Float =
    if (grayscale) 0f else 1f

@Composable
fun PokemonImage(
    url: String,
    grayscale: Boolean,
    modifier: Modifier = Modifier,
    silhouette: Boolean = false,
    contentDescription: String? = null,
) {
    val saturation by animateFloatAsState(
        targetValue = pokemonImageSaturation(grayscale),
        animationSpec = tween(durationMillis = 700),
        label = "saturation",
    )
    var loading by remember(url) { mutableStateOf(true) }
    val defaultDesc = if (silhouette || grayscale) {
        stringResource(Res.string.mystery_pokemon)
    } else {
        stringResource(Res.string.pokemon_artwork)
    }
    val description = contentDescription ?: defaultDesc

    Box(modifier) {
        if (loading) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(MaterialTheme.shapes.medium)
                    .background(rememberShimmerBrush()),
            )
        }
        AsyncImage(
            model = url,
            contentDescription = description,
            colorFilter = when {
                silhouette -> ColorFilter.tint(MaterialTheme.colorScheme.onSurface, BlendMode.SrcIn)
                saturation < 1f -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(saturation) })
                else -> null
            },
            contentScale = ContentScale.Fit,
            onState = { state -> loading = state is AsyncImagePainter.State.Loading },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun rememberShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing)),
        label = "shimmerOffset",
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surface
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(offset - 300f, offset - 300f),
        end = Offset(offset, offset),
    )
}
