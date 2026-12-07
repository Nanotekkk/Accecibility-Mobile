package fr.m2.pokequiz.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import fr.m2.pokequiz.resources.home_question_count
import fr.m2.pokequizz.domain.QUESTIONS_PER_GAME
import fr.m2.pokequizz.domain.UserPrefsRepository.Companion.QUESTION_COUNT_OPTIONS
import androidx.compose.material3.FilterChip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.app_name
import fr.m2.pokequiz.resources.home_leaderboard
import fr.m2.pokequiz.resources.home_pokedex
import fr.m2.pokequiz.resources.home_quiz
import fr.m2.pokequiz.resources.home_silhouette
import fr.m2.pokequiz.resources.home_subtitle
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onPokedex: () -> Unit,
    onQuiz: () -> Unit,
    onLeaderboard: () -> Unit,
    modifier: Modifier = Modifier,
    silhouette: Boolean = false,
    onSilhouetteChange: (Boolean) -> Unit = {},
    questionCount: Int = QUESTIONS_PER_GAME,
    onQuestionCountChange: (Int) -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(Res.string.home_subtitle),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QUESTION_COUNT_OPTIONS.forEach { count ->
                FilterChip(
                    selected = count == questionCount,
                    onClick = { onQuestionCountChange(count) },
                    label = { Text(stringResource(Res.string.home_question_count, count)) },
                    modifier = Modifier.testTag("home_count_$count"),
                )
            }
        }
        Button(onClick = onQuiz, modifier = Modifier.widthIn(min = 240.dp).testTag("home_quiz")) {
            Text(stringResource(Res.string.home_quiz))
        }
        Row(
            modifier = Modifier
                .widthIn(min = 240.dp)
                .defaultMinSize(minHeight = 48.dp)
                .toggleable(
                    value = silhouette,
                    onValueChange = onSilhouetteChange,
                    role = Role.Switch,
                )
                .padding(horizontal = 8.dp)
                .testTag("home_silhouette"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Switch(
                checked = silhouette,
                onCheckedChange = null,
            )
            Text(stringResource(Res.string.home_silhouette))
        }
        FilledTonalButton(onClick = onPokedex, modifier = Modifier.widthIn(min = 240.dp)) {
            Text(stringResource(Res.string.home_pokedex))
        }
        TextButton(
            onClick = onLeaderboard,
            modifier = Modifier.widthIn(min = 240.dp),
        ) {
            Text(
                text = stringResource(Res.string.home_leaderboard),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
