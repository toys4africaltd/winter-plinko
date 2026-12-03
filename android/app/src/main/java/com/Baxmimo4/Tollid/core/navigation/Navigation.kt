package com.Baxmimo4.Tollid.core.navigation

import com.Baxmimo4.Tollid.domain.model.LevelResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val levelIndex: Int, val attempt: Int) : Screen
    data class GameOver(val result: LevelResult) : Screen
    data object Tutorial : Screen
    data object LevelMap : Screen
    data object Collection : Screen
    data object Missions : Screen
    data object Settings : Screen
}
