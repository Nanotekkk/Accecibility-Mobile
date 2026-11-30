package fr.m2.pokequizz

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.compose.setSingletonImageLoaderFactory
import coil3.memory.MemoryCache
import coil3.request.crossfade
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.abandon_confirm
import fr.m2.pokequiz.resources.abandon_dismiss
import fr.m2.pokequiz.resources.abandon_text
import fr.m2.pokequiz.resources.abandon_title
import fr.m2.pokequiz.resources.app_name
import fr.m2.pokequiz.resources.back
import fr.m2.pokequiz.resources.detail_placeholder
import fr.m2.pokequiz.resources.detail_title
import fr.m2.pokequiz.resources.leaderboard_title
import fr.m2.pokequiz.resources.pokedex_title
import fr.m2.pokequiz.resources.quiz_title
import fr.m2.pokequiz.ui.HomeScreen
import fr.m2.pokequiz.ui.HomeViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.m2.pokequiz.ui.leaderboard.LeaderboardRoute
import fr.m2.pokequiz.ui.leaderboard.LeaderboardViewModel
import fr.m2.pokequiz.ui.navigation.Route
import fr.m2.pokequiz.ui.navigation.navConfig
import fr.m2.pokequiz.ui.pokedex.PokedexRoute
import fr.m2.pokequiz.ui.pokedex.PokedexViewModel
import fr.m2.pokequiz.ui.pokedex.PokemonDetailRoute
import fr.m2.pokequiz.ui.pokedex.PokemonDetailViewModel
import fr.m2.pokequiz.ui.quiz.QuizScreen
import fr.m2.pokequiz.ui.quiz.QuizViewModel
import fr.m2.pokequiz.ui.theme.PokeQuizTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val Route.title: StringResource
    get() = when (this) {
        Route.Home -> Res.string.app_name
        Route.Pokedex -> Res.string.pokedex_title
        is Route.PokemonDetail -> Res.string.detail_title
        Route.Quiz -> Res.string.quiz_title
        is Route.Leaderboard -> Res.string.leaderboard_title
    }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun App() {
    setSingletonImageLoaderFactory { context -> newImageLoader(context) }
    PokeQuizTheme {
        val backStack = rememberNavBackStack(navConfig, Route.Home)
        var silhouette by rememberSaveable { mutableStateOf(false) }
        var showAbandonDialog by rememberSaveable { mutableStateOf(false) }
        val current = backStack.lastOrNull() as? Route ?: Route.Home
        val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()
        val goBack: () -> Unit = {
            if (backStack.lastOrNull() == Route.Quiz) {
                showAbandonDialog = true
            } else {
                backStack.removeLastOrNull()
            }
        }

        val backLabel = stringResource(Res.string.back)
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(current.title),
                            modifier = Modifier.semantics { heading() },
                        )
                    },
                    navigationIcon = {
                        if (backStack.size > 1) {
                            IconButton(
                                onClick = goBack,
                                modifier = Modifier.semantics { contentDescription = backLabel },
                            ) {
                                Text(
                                    text = "←",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                        }
                    },
                )
            },
        ) { innerPadding ->
            NavDisplay(
                backStack = backStack,
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                onBack = { goBack() },
                sceneStrategies = listOf(listDetailStrategy),
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<Route.Home> {
                        val homeVm = koinViewModel<HomeViewModel>()
                        val questionCount by homeVm.questionCount.collectAsStateWithLifecycle()
                        HomeScreen(
                            onPokedex = { backStack.add(Route.Pokedex) },
                            onQuiz = { backStack.add(Route.Quiz) },
                            onLeaderboard = { backStack.add(Route.Leaderboard()) },
                            silhouette = silhouette,
                            onSilhouetteChange = { silhouette = it },
                            questionCount = questionCount,
                            onQuestionCountChange = homeVm::onQuestionCountChange,
                        )
                    }
                    entry<Route.Pokedex>(
                        metadata = ListDetailSceneStrategy.listPane(
                            detailPlaceholder = { DetailPlaceholder() },
                        ),
                    ) {
                        val vm = koinViewModel<PokedexViewModel>()
                        PokedexRoute(vm, onClick = { id ->
                            if (backStack.lastOrNull() is Route.PokemonDetail) backStack.removeLastOrNull()
                            backStack.add(Route.PokemonDetail(id))
                        })
                    }
                    entry<Route.PokemonDetail>(metadata = ListDetailSceneStrategy.detailPane()) { key ->
                        val vm = koinViewModel<PokemonDetailViewModel> { parametersOf(key.id) }
                        PokemonDetailRoute(vm, onBack = { backStack.removeLastOrNull() })
                    }
                    entry<Route.Quiz> {
                        val vm = koinViewModel<QuizViewModel>()
                        QuizScreen(
                            viewModel = vm,
                            onFinished = { scoreId ->
                                backStack.removeLastOrNull()
                                backStack.add(Route.Leaderboard(scoreId))
                            },
                            silhouette = silhouette,
                        )
                    }
                    entry<Route.Leaderboard> { key ->
                        val vm = koinViewModel<LeaderboardViewModel> { parametersOf(key.highlightScoreId) }
                        LeaderboardRoute(vm, onBack = { backStack.removeLastOrNull() })
                    }
                },
            )
        }

        if (showAbandonDialog) {
            AlertDialog(
                onDismissRequest = { showAbandonDialog = false },
                title = { Text(stringResource(Res.string.abandon_title)) },
                text = { Text(stringResource(Res.string.abandon_text)) },
                confirmButton = {
                    TextButton(onClick = {
                        showAbandonDialog = false
                        backStack.removeLastOrNull()
                    }) { Text(stringResource(Res.string.abandon_confirm)) }
                },
                dismissButton = {
                    TextButton(onClick = { showAbandonDialog = false }) {
                        Text(stringResource(Res.string.abandon_dismiss))
                    }
                },
            )
        }
    }
}

@Composable
private fun DetailPlaceholder() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(stringResource(Res.string.detail_placeholder), style = MaterialTheme.typography.titleMedium)
    }
}

private fun newImageLoader(context: PlatformContext): ImageLoader =
    ImageLoader.Builder(context)
        .crossfade(true)
        .memoryCache {
            MemoryCache.Builder()
                .maxSizePercent(context, 0.25)
                .build()
        }
        .build()
