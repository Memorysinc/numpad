package com.example

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.KeyboardThemeMode
import com.example.ui.NumPadScreen
import com.example.ui.NumPadViewModel
import com.example.ui.theme.NumPadTheme

class MainActivity : ComponentActivity() {

    private val viewModel: NumPadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            val isSystemDark = isSystemInDarkTheme()
            val useDarkTheme = when (uiState.settings.themeMode) {
                KeyboardThemeMode.LIGHT -> false
                KeyboardThemeMode.DARK -> true
                KeyboardThemeMode.SYSTEM -> isSystemDark
            }

            LaunchedEffect(useDarkTheme) {
                val barStyle = if (useDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshImeStatus()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            NumPadTheme(themeMode = uiState.settings.themeMode) {
                NumPadScreen(
                    uiState = uiState,
                    onKeyPressed = viewModel::onKeyPressed,
                    onBackspace = viewModel::onBackspace,
                    onClearPreview = viewModel::onClearPreview,
                    onHeightChange = viewModel::setHeightPercent,
                    onHeightNudge = viewModel::nudgeHeightPercent,
                    onShowSubLettersChange = viewModel::setShowSubLetters,
                    onBottomRowModeChange = viewModel::setBottomRowMode,
                    onHapticChange = viewModel::setHapticEnabled,
                    onThemeModeChange = viewModel::setThemeMode,
                    onOpenSettings = viewModel::openSettingsSheet,
                    onCloseSettings = viewModel::closeSettingsSheet,
                    onOpenImeSetup = viewModel::openImeSetupSheet,
                    onCloseImeSetup = viewModel::closeImeSetupSheet,
                    onOpenSystemImeSettings = { openSystemImeSettings() },
                    onShowSystemImePicker = { showSystemImePicker() },
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            viewModel.refreshImeStatus()
        }
    }

    private fun openSystemImeSettings() {
        try {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            runCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }
    }

    private fun showSystemImePicker() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }
}
