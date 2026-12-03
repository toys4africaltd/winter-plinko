package com.Baxmimo4.Tollid.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Baxmimo4.Tollid.core.di.ServiceLocator
import com.Baxmimo4.Tollid.core.navigation.Screen
import com.Baxmimo4.Tollid.presentation.collection.CollectionRoute
import com.Baxmimo4.Tollid.presentation.game.GameRoute
import com.Baxmimo4.Tollid.presentation.gameover.GameOverRoute
import com.Baxmimo4.Tollid.presentation.levelmap.LevelMapRoute
import com.Baxmimo4.Tollid.presentation.menu.MenuRoute
import com.Baxmimo4.Tollid.presentation.missions.MissionsRoute
import com.Baxmimo4.Tollid.presentation.settings.SettingsRoute
import com.Baxmimo4.Tollid.presentation.splash.SplashRoute
import com.Baxmimo4.Tollid.presentation.tutorial.TutorialRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val canGoBack by appViewModel.canGoBack.collectAsStateWithLifecycle()

    BackHandler(enabled = canGoBack) {
        appViewModel.back()
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            (fadeIn(tween(durationMillis = 260)) + slideInVertically(tween(durationMillis = 280)) { full -> full / 14 })
                .togetherWith(fadeOut(tween(durationMillis = 200)))
        },
        label = "appRootTransition"
    ) { current ->
        when (current) {
            Screen.Splash -> SplashRoute(
                onFinished = { appViewModel.openMenu() }
            )

            Screen.Menu -> MenuRoute(
                onPlay = { level -> appViewModel.playLevel(level, 0) },
                onLevels = { appViewModel.push(Screen.LevelMap) },
                onTutorial = { appViewModel.push(Screen.Tutorial) },
                onCollection = { appViewModel.push(Screen.Collection) },
                onMissions = { appViewModel.push(Screen.Missions) },
                onSettings = { appViewModel.push(Screen.Settings) }
            )

            is Screen.Game -> GameRoute(
                levelIndex = current.levelIndex,
                attempt = current.attempt,
                onFinished = { result -> appViewModel.finishRound(result) },
                onTutorial = { appViewModel.push(Screen.Tutorial) },
                onMenu = { appViewModel.openMenu() }
            )

            is Screen.GameOver -> GameOverRoute(
                result = current.result,
                onPlayAgain = { appViewModel.playLevel(current.result.levelIndex, current.result.attempt + 1) },
                onLevels = { appViewModel.push(Screen.LevelMap) },
                onMenu = { appViewModel.openMenu() }
            )

            Screen.Tutorial -> TutorialRoute(
                onMenu = { if (!appViewModel.back()) appViewModel.openMenu() }
            )

            Screen.LevelMap -> LevelMapRoute(
                onPlayLevel = { level -> appViewModel.playLevel(level, 0) },
                onMenu = { if (!appViewModel.back()) appViewModel.openMenu() }
            )

            Screen.Collection -> CollectionRoute(
                onMenu = { if (!appViewModel.back()) appViewModel.openMenu() }
            )

            Screen.Missions -> MissionsRoute(
                onMenu = { if (!appViewModel.back()) appViewModel.openMenu() }
            )

            Screen.Settings -> SettingsRoute(
                onMenu = { if (!appViewModel.back()) appViewModel.openMenu() }
            )
        }
    }
}
