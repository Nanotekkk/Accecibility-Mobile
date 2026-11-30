package fr.m2.pokequiz.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.next_question
import fr.m2.pokequiz.resources.points
import fr.m2.pokequiz.resources.points_gained
import fr.m2.pokequiz.resources.question_progress
import fr.m2.pokequiz.resources.reveal_answer
import fr.m2.pokequiz.resources.reveal_correct
import fr.m2.pokequiz.resources.reveal_hint_used
import fr.m2.pokequiz.resources.reveal_wrong
import fr.m2.pokequiz.resources.reveal_your_answer
import fr.m2.pokequiz.resources.see_results
import fr.m2.pokequiz.resources.total_score
import fr.m2.pokequiz.ui.PokemonImage
import fr.m2.pokequiz.ui.theme.QuizColors
import fr.m2.pokequizz.domain.QuestionResult
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RevealContent(
    result: QuestionResult,
    index: Int,
    total: Int,
    totalPoints: Int,
    isLast: Boolean,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var revealed by remember(result) { mutableStateOf(false) }
    LaunchedEffect(result) { revealed = true }

    val feedbackColor = if (result.correct) QuizColors.Correct else QuizColors.Wrong

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(Res.string.question_progress, index + 1, total),
            style = MaterialTheme.typography.titleMedium,
        )
        Surface(
            color = feedbackColor,
            contentColor = Color.White,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
        ) {
            Text(
                text = stringResource(if (result.correct) Res.string.reveal_correct else Res.string.reveal_wrong),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            )
        }
        PokemonImage(
            url = result.pokemon.imageUrl,
            grayscale = !revealed,
            contentDescription = result.pokemon.nameFr,
            modifier = Modifier.size(240.dp),
        )
        Text(
            text = stringResource(Res.string.reveal_answer, result.pokemon.nameFr),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        if (!result.correct) {
            Text(
                text = stringResource(Res.string.reveal_your_answer, result.answer.ifBlank { "—" }),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = pluralStringResource(Res.plurals.points_gained, result.points, result.points),
            style = MaterialTheme.typography.titleLarge,
            color = feedbackColor,
        )
        if (result.hintUsed) {
            Text(stringResource(Res.string.reveal_hint_used), style = MaterialTheme.typography.bodyMedium)
        }
        Text(
            text = stringResource(
                Res.string.total_score,
                pluralStringResource(Res.plurals.points, totalPoints, totalPoints),
            ),
            style = MaterialTheme.typography.titleMedium,
        )
        Button(onClick = onNext, modifier = Modifier.testTag("reveal_next")) {
            Text(stringResource(if (isLast) Res.string.see_results else Res.string.next_question))
        }
    }
}
