package fr.m2.pokequiz.ui.leaderboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.back
import fr.m2.pokequiz.resources.cancel
import fr.m2.pokequiz.resources.leaderboard_clear
import fr.m2.pokequiz.resources.leaderboard_clear_text
import fr.m2.pokequiz.resources.leaderboard_clear_title
import fr.m2.pokequiz.resources.leaderboard_empty
import fr.m2.pokequiz.resources.leaderboard_points
import fr.m2.pokequiz.resources.leaderboard_pseudo
import fr.m2.pokequiz.resources.leaderboard_rank
import fr.m2.pokequiz.resources.leaderboard_streak
import fr.m2.pokequiz.resources.leaderboard_time
import fr.m2.pokequiz.resources.points
import fr.m2.pokequiz.ui.CenteredLoader
import fr.m2.pokequiz.ui.formatDuration
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val RankWidth = 48.dp
private val PointsWidth = 88.dp
private val TimeWidth = 56.dp

@Composable
fun LeaderboardRoute(viewModel: LeaderboardViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.isLoading) {
        CenteredLoader()
    } else {
        LeaderboardScreen(rows = state.rows, onBack = onBack, onClear = viewModel::onClear)
    }
}

@Composable
fun LeaderboardScreen(
    rows: List<LeaderboardRow>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onClear: () -> Unit = {},
) {
    var showConfirm by rememberSaveable { mutableStateOf(false) }
    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text(stringResource(Res.string.leaderboard_clear_title)) },
            text = { Text(stringResource(Res.string.leaderboard_clear_text)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirm = false
                        onClear()
                    },
                ) {
                    Text(stringResource(Res.string.leaderboard_clear), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text(stringResource(Res.string.cancel)) }
            },
        )
    }
    if (rows.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(stringResource(Res.string.leaderboard_empty), style = MaterialTheme.typography.bodyLarge)
                BackButton(onBack)
            }
        }
        return
    }
    val listState = rememberLazyListState()
    val highlightIndex = rows.indexOfFirst { it.highlighted }
    LaunchedEffect(highlightIndex) {
        if (highlightIndex >= 0) listState.animateScrollToItem(highlightIndex + 1)
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item { HeaderRow() }
        items(rows, key = { it.score.id }) { row -> ScoreRow(row) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BackButton(onBack)
                OutlinedButton(
                    onClick = { showConfirm = true },
                    modifier = Modifier.testTag("leaderboard_clear"),
                ) {
                    Text(stringResource(Res.string.leaderboard_clear), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    OutlinedButton(onClick = onBack) {
        Text(stringResource(Res.string.back))
    }
}

@Composable
private fun HeaderRow() {
    val style = MaterialTheme.typography.labelLarge
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(stringResource(Res.string.leaderboard_rank), Modifier.width(RankWidth), style = style, color = color)
        Text(stringResource(Res.string.leaderboard_pseudo), Modifier.weight(1f), style = style, color = color)
        Text(
            stringResource(Res.string.leaderboard_points), Modifier.width(PointsWidth),
            style = style, color = color, textAlign = TextAlign.End,
        )
        Spacer(Modifier.width(16.dp))
        Text(
            stringResource(Res.string.leaderboard_time), Modifier.width(TimeWidth),
            style = style, color = color, textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun ScoreRow(row: LeaderboardRow) {
    val score = row.score
    val (container, contentColor) = if (row.highlighted) {
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainer to MaterialTheme.colorScheme.onSurface
    }
    Surface(
        color = container,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("#${row.rank}", Modifier.width(RankWidth), fontWeight = FontWeight.Bold)
            Column(Modifier.weight(1f)) {
                Text(
                    text = score.pseudo,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (row.highlighted) FontWeight.Bold else FontWeight.Normal,
                )
                Text(
                    text = stringResource(Res.string.leaderboard_streak, score.bestStreak),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                text = pluralStringResource(Res.plurals.points, score.points, score.points),
                modifier = Modifier.width(PointsWidth),
                textAlign = TextAlign.End,
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = formatDuration(score.totalTime),
                modifier = Modifier.width(TimeWidth),
                textAlign = TextAlign.End,
            )
        }
    }
}
