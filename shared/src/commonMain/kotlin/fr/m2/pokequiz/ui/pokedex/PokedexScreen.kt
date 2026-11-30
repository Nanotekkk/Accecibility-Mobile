package fr.m2.pokequiz.ui.pokedex

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.pokedex_count
import fr.m2.pokequiz.resources.pokemon_number
import fr.m2.pokequiz.resources.retry
import fr.m2.pokequiz.ui.PokemonImage
import fr.m2.pokequiz.ui.UiError
import fr.m2.pokequiz.ui.message
import fr.m2.pokequizz.domain.PokemonSummary
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val LOAD_MORE_THRESHOLD = 10

@Composable
fun PokedexScreen(
    items: List<PokemonSummary>,
    isLoadingMore: Boolean,
    error: UiError?,
    endReached: Boolean,
    onLoadMore: () -> Unit,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

    LaunchedEffect(gridState) {
        snapshotFlow {
            val info = gridState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            if (lastVisible >= info.totalItemsCount - LOAD_MORE_THRESHOLD) info.totalItemsCount else -1
        }
            .filter { it > 0 }
            .distinctUntilChanged()
            .collect { currentOnLoadMore() }
    }

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 140.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = pluralStringResource(Res.plurals.pokedex_count, items.size, items.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(items, key = { it.id }) { pokemon ->
            PokemonCard(pokemon = pokemon, onClick = { onClick(pokemon.id) })
        }
        if (!endReached) {
            item(key = "footer", span = { GridItemSpan(maxLineSpan) }) {
                PagingFooter(isLoading = isLoadingMore, error = error, onRetry = onLoadMore)
            }
        }
    }
}

@Composable
private fun PagingFooter(isLoading: Boolean, error: UiError?, onRetry: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
        if (error != null && !isLoading) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(error.message(), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onRetry, modifier = Modifier.testTag("pokedex_retry")) {
                    Text(stringResource(Res.string.retry))
                }
            }
        } else {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun PokemonCard(pokemon: PokemonSummary, onClick: () -> Unit) {
    val numberStr = stringResource(Res.string.pokemon_number, pokemon.id)
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            PokemonImage(
                url = pokemon.imageUrl,
                grayscale = false,
                contentDescription = pokemon.name,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            )
            Text(
                text = numberStr,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = pokemon.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
