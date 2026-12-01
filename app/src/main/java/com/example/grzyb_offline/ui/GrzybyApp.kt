package com.example.grzyb_offline.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.grzyb_offline.GrzybyApplication
import com.example.grzyb_offline.ui.atlas.SpeciesLoad
import com.example.grzyb_offline.ui.atlas.SpeciesScreen
import com.example.grzyb_offline.ui.components.BottomNav
import com.example.grzyb_offline.ui.components.Tab
import com.example.grzyb_offline.ui.components.rememberIsOnline
import com.example.grzyb_offline.ui.history.HistoryScreen
import com.example.grzyb_offline.ui.history.HistoryViewModel
import com.example.grzyb_offline.ui.recognize.AnalysisScreen
import com.example.grzyb_offline.ui.recognize.PhotoErrorScreen
import com.example.grzyb_offline.ui.recognize.RecognizeIdleScreen
import com.example.grzyb_offline.ui.recognize.RecognizeUiState
import com.example.grzyb_offline.ui.recognize.RecognizeViewModel
import com.example.grzyb_offline.ui.recognize.ResultScreen
import com.example.grzyb_offline.ui.start.StartScreen
import com.example.grzyb_offline.ui.theme.Grzyb

private object Routes {
    const val START = "start"
    const val RECOGNIZE = "recognize"
    const val HISTORY = "history"
    const val RECOGNITION = "recognition/{id}"
    const val SPECIES = "species/{key}"

    fun recognition(id: Long) = "recognition/$id"
    fun species(key: Long) = "species/$key"
}

@Composable
fun GrzybyApp() {
    val context = LocalContext.current
    val container = remember { (context.applicationContext as GrzybyApplication).container }
    val nav = rememberNavController()

    // Jeden ViewModel rozpoznawania na całą aplikację – analiza trwa także po zmianie zakładki.
    val recognizeVm: RecognizeViewModel = viewModel(factory = RecognizeViewModel.Factory)
    val recognizeState by recognizeVm.state.collectAsStateWithLifecycle()
    val isOnline by rememberIsOnline()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            recognizeVm.recognize(uri)
            nav.navigateTab(Routes.RECOGNIZE)
        }
    }
    val pickPhoto: () -> Unit = {
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    val goHome: () -> Unit = {
        recognizeVm.dismiss()
        nav.navigateTab(Routes.START)
    }

    val backStackEntry by nav.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val selectedTab = when (route) {
        Routes.HISTORY, Routes.RECOGNITION -> Tab.HISTORY
        Routes.RECOGNIZE, Routes.SPECIES -> Tab.RECOGNIZE
        else -> Tab.START
    }
    val danger = route == Routes.RECOGNIZE && recognizeState is RecognizeUiState.Error

    Scaffold(
        containerColor = if (danger) Grzyb.ErrorScreen else Grzyb.Background,
        bottomBar = {
            BottomNav(
                selected = selectedTab,
                danger = danger,
                onSelect = { tab ->
                    when (tab) {
                        Tab.START -> nav.navigateTab(Routes.START)
                        Tab.RECOGNIZE ->
                            if (recognizeState is RecognizeUiState.Idle) pickPhoto()
                            else nav.navigateTab(Routes.RECOGNIZE)
                        Tab.HISTORY -> nav.navigateTab(Routes.HISTORY)
                    }
                },
            )
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.START,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.START) {
                StartScreen(isOnline = isOnline, onPickPhoto = pickPhoto)
            }

            composable(Routes.RECOGNIZE) {
                when (val s = recognizeState) {
                    RecognizeUiState.Idle -> RecognizeIdleScreen(onPickPhoto = pickPhoto)
                    is RecognizeUiState.Analyzing -> AnalysisScreen(
                        photoPath = s.photoPath,
                        localReady = s.preliminary != null,
                        onBack = { nav.navigateTab(Routes.START) },
                        onCancel = {
                            recognizeVm.cancel()
                            nav.navigateTab(Routes.START)
                        },
                    )
                    is RecognizeUiState.Done -> ResultScreen(
                        title = "Wynik rozpoznania",
                        recognition = s.recognition,
                        server = s.server,
                        localAnswered = s.localAnswered,
                        onBack = goHome,
                        onSpeciesClick = { nav.navigate(Routes.species(it)) },
                    )
                    is RecognizeUiState.Error -> PhotoErrorScreen(
                        kind = s.kind,
                        onPickAgain = pickPhoto,
                        onHome = goHome,
                    )
                }
            }

            composable(Routes.HISTORY) {
                val vm: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)
                val state by vm.state.collectAsStateWithLifecycle()
                HistoryScreen(
                    state = state,
                    onFilter = vm::setFilter,
                    onBack = { nav.navigateTab(Routes.START) },
                    onOpen = { nav.navigate(Routes.recognition(it)) },
                )
            }

            composable(
                route = Routes.RECOGNITION,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val recognition by remember(id) { container.historyRepository.byId(id) }
                    .collectAsStateWithLifecycle(initialValue = null)
                recognition?.let { r ->
                    ResultScreen(
                        title = "Z historii",
                        recognition = r,
                        server = null,
                        localAnswered = false,
                        onBack = { nav.popBackStack() },
                        onSpeciesClick = { nav.navigate(Routes.species(it)) },
                    )
                }
            }

            composable(
                route = Routes.SPECIES,
                arguments = listOf(navArgument("key") { type = NavType.LongType }),
            ) { entry ->
                val key = entry.arguments?.getLong("key") ?: 0L
                val load by produceState<SpeciesLoad>(SpeciesLoad.Loading, key) {
                    value = SpeciesLoad.Loaded(container.atlasRepository.get(key))
                }
                SpeciesScreen(
                    load = load,
                    onBack = { nav.popBackStack() },
                    onSpeciesClick = { nav.navigate(Routes.species(it)) },
                )
            }
        }
    }
}

/** Przejście między zakładkami bez dokładania kolejnych kopii ekranów na stos. */
private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
