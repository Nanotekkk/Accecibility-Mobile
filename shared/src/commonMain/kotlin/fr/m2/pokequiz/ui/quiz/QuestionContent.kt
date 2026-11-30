package fr.m2.pokequiz.ui.quiz

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.answer_label
import fr.m2.pokequiz.resources.bonus_hint
import fr.m2.pokequiz.resources.elapsed_label
import fr.m2.pokequiz.resources.hint_button
import fr.m2.pokequiz.resources.hint_label
import fr.m2.pokequiz.resources.points
import fr.m2.pokequiz.resources.question_progress
import fr.m2.pokequiz.resources.question_prompt
import fr.m2.pokequiz.resources.submit
import fr.m2.pokequiz.ui.PokemonImage
import fr.m2.pokequiz.ui.formatDuration
import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.ScoreCalculator
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration

@Composable
fun QuestionContent(
    index: Int,
    total: Int,
    pokemon: Pokemon,
    input: String,
    hint: String?,
    elapsed: Duration,
    totalPoints: Int,
    onInputChange: (String) -> Unit,
    onHint: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    silhouette: Boolean = false,
) {
    val canSubmit = input.isNotBlank()
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = stringResource(Res.string.question_progress, index + 1, total),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = pluralStringResource(Res.plurals.points, totalPoints, totalPoints),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            LinearProgressIndicator(
                progress = { index / total.toFloat() },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(Res.string.elapsed_label, formatDuration(elapsed)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val bonusProgress by animateFloatAsState(
                targetValue = bonusRemaining(elapsed),
                label = "bonusProgress",
            )
            LinearProgressIndicator(
                progress = { bonusProgress },
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.fillMaxWidth().testTag("quiz_bonus"),
            )
            if (elapsed < ScoreCalculator.FAST_THRESHOLD) {
                Text(
                    text = stringResource(Res.string.bonus_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            PokemonImage(
                url = pokemon.imageUrl,
                grayscale = true,
                modifier = Modifier.size(240.dp).testTag("quiz_image"),
                silhouette = silhouette,
            )
            Text(
                text = stringResource(Res.string.question_prompt),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                placeholder = { Text(stringResource(Res.string.answer_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (canSubmit) onSubmit() }),
                modifier = Modifier.fillMaxWidth().testTag("quiz_answer"),
            )
            if (hint != null) {
                Text(
                    text = stringResource(Res.string.hint_label, hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onHint,
                    enabled = hint == null,
                    modifier = Modifier.testTag("quiz_hint"),
                ) {
                    Text(stringResource(Res.string.hint_button))
                }
                Button(
                    onClick = onSubmit,
                    enabled = canSubmit,
                    modifier = Modifier.weight(1f).testTag("quiz_submit"),
                ) {
                    Text(stringResource(Res.string.submit))
                }
            }
        }
    }
}

internal fun bonusRemaining(elapsed: Duration): Float =
    (1f - (elapsed / ScoreCalculator.FAST_THRESHOLD).toFloat()).coerceIn(0f, 1f)
