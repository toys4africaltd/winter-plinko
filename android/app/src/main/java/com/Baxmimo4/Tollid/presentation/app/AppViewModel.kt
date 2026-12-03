package com.Baxmimo4.Tollid.presentation.app

import androidx.lifecycle.ViewModel
import com.Baxmimo4.Tollid.core.navigation.Screen
import com.Baxmimo4.Tollid.domain.model.LevelResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val backStack = ArrayDeque<Screen>()

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
        syncBack()
    }

    fun push(target: Screen) {
        val current = _screen.value
        if (current != Screen.Splash) backStack.addLast(current)
        _screen.value = target
        syncBack()
    }

    fun replaceTop(target: Screen) {
        _screen.value = target
        syncBack()
    }

    fun playLevel(levelIndex: Int, attempt: Int) {
        val target = Screen.Game(levelIndex, attempt)
        when (_screen.value) {
            is Screen.Game, is Screen.GameOver -> replaceTop(target)
            else -> push(target)
        }
    }

    fun finishRound(result: LevelResult) {
        replaceTop(Screen.GameOver(result))
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        syncBack()
        return true
    }

    private fun syncBack() {
        _canGoBack.value = backStack.isNotEmpty()
    }
}
