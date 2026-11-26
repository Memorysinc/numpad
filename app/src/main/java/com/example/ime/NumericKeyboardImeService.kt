package com.example.ime

import android.content.Context
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.KeyboardPreferencesRepository
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemeMode
import com.example.ui.components.NumericKeypad
import com.example.ui.theme.NumPadTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class NumericKeyboardImeService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private var currentComposeView: ComposeView? = null

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private lateinit var preferencesRepository: KeyboardPreferencesRepository

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performAttach()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        preferencesRepository = KeyboardPreferencesRepository(applicationContext)
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        // Keep the target app visible even when the numeric keyboard takes > 50% of the screen.
        return false
    }

    override fun onCreateInputView(): View {
        currentComposeView?.disposeComposition()
        currentComposeView = null

        val imeWindow = window?.window
        val decorView = imeWindow?.decorView
        decorView?.setViewTreeLifecycleOwner(this)
        decorView?.setViewTreeViewModelStoreOwner(this)
        decorView?.setViewTreeSavedStateRegistryOwner(this)

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@NumericKeyboardImeService)
            setViewTreeViewModelStoreOwner(this@NumericKeyboardImeService)
            setViewTreeSavedStateRegistryOwner(this@NumericKeyboardImeService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                val settings by preferencesRepository.settingsFlow.collectAsState(
                    initial = KeyboardSettings()
                )
                val coroutineScope = rememberCoroutineScope()
                val density = LocalDensity.current
                val configuration = LocalConfiguration.current
                val isSystemDark = isSystemInDarkTheme()
                val useDarkTheme = when (settings.themeMode) {
                    KeyboardThemeMode.LIGHT -> false
                    KeyboardThemeMode.DARK -> true
                    KeyboardThemeMode.SYSTEM -> isSystemDark
                }

                LaunchedEffect(useDarkTheme, imeWindow, decorView) {
                    if (imeWindow != null && decorView != null) {
                        WindowCompat.getInsetsController(imeWindow, decorView)
                            .isAppearanceLightNavigationBars = !useDarkTheme
                    }
                }

                val screenHeightPx = remember(
                    configuration.orientation,
                    configuration.screenHeightDp,
                    configuration.densityDpi,
                ) {
                    getScreenHeightPx().coerceAtLeast(1)
                }
                var isDragging by remember { mutableStateOf(false) }
                var dragPercentFloat by remember { mutableFloatStateOf(settings.heightPercent.toFloat()) }

                LaunchedEffect(settings.heightPercent, isDragging) {
                    if (!isDragging) {
                        dragPercentFloat = settings.heightPercent.toFloat()
                    }
                }

                val activePercent = if (isDragging) {
                    dragPercentFloat.roundToInt().coerceIn(
                        KeyboardSettings.MIN_HEIGHT_PERCENT,
                        KeyboardSettings.MAX_HEIGHT_PERCENT,
                    )
                } else {
                    settings.heightPercent
                }

                val targetHeightDp = with(density) {
                    (screenHeightPx * (activePercent / 100f)).toDp()
                }

                val effectiveSettings = settings.copy(heightPercent = activePercent)

                NumPadTheme(themeMode = settings.themeMode) {
                    NumericKeypad(
                        settings = effectiveSettings,
                        isDraggingHeight = isDragging,
                        showImeSwitchButton = true,
                        applyNavigationBarPadding = true,
                        onSwitchIme = { switchToOtherKeyboard() },
                        onKeyPress = { text ->
                            currentInputConnection?.commitText(text, 1)
                        },
                        onBackspace = { handleBackspace() },
                        onDone = { handleDoneAction() },
                        onHeightNudge = { delta ->
                            if (delta != 0) {
                                val next = (activePercent + delta).coerceIn(
                                    KeyboardSettings.MIN_HEIGHT_PERCENT,
                                    KeyboardSettings.MAX_HEIGHT_PERCENT,
                                )
                                coroutineScope.launch {
                                    preferencesRepository.setHeightPercent(next)
                                }
                            }
                        },
                        onResizeDragStateChanged = { dragging ->
                            if (dragging) {
                                dragPercentFloat = settings.heightPercent.toFloat()
                                isDragging = true
                            } else {
                                isDragging = false
                                val committed = dragPercentFloat.roundToInt().coerceIn(
                                    KeyboardSettings.MIN_HEIGHT_PERCENT,
                                    KeyboardSettings.MAX_HEIGHT_PERCENT,
                                )
                                coroutineScope.launch {
                                    preferencesRepository.setHeightPercent(committed)
                                }
                            }
                        },
                        onResizeDragDeltaPx = { dragDeltaPx ->
                            val deltaPercent = (-dragDeltaPx / screenHeightPx.toFloat()) * 100f
                            dragPercentFloat = (dragPercentFloat + deltaPercent).coerceIn(
                                KeyboardSettings.MIN_HEIGHT_PERCENT.toFloat(),
                                KeyboardSettings.MAX_HEIGHT_PERCENT.toFloat(),
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(targetHeightDp),
                    )
                }
            }
        }

        currentComposeView = composeView
        return composeView
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        }
    }

    override fun onWindowShown() {
        super.onWindowShown()
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        }
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.currentState = Lifecycle.State.CREATED
        }
    }

    override fun onDestroy() {
        currentComposeView?.disposeComposition()
        currentComposeView = null
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        }
        store.clear()
        super.onDestroy()
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        val selectedText = ic.getSelectedText(0)
        if (!selectedText.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            val deleted = ic.deleteSurroundingTextInCodePoints(1, 0)
            if (!deleted) {
                ic.deleteSurroundingText(1, 0)
            }
        }
    }

    private fun handleDoneAction() {
        val ic = currentInputConnection ?: return
        val editorInfo = currentInputEditorInfo
        val imeOptions = editorInfo?.imeOptions ?: 0
        val noEnterAction = (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        val actionId = imeOptions and EditorInfo.IME_MASK_ACTION

        if (!noEnterAction &&
            actionId != EditorInfo.IME_ACTION_NONE &&
            actionId != EditorInfo.IME_ACTION_UNSPECIFIED
        ) {
            if (ic.performEditorAction(actionId)) {
                return
            }
        }

        if (!noEnterAction && sendDefaultEditorAction(true)) {
            return
        }

        sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
    }

    private fun switchToOtherKeyboard() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val switched = switchToNextInputMethod(false)
            if (switched) return
        }
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }

    private fun getScreenHeightPx(): Int {
        val windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && windowManager != null) {
            windowManager.currentWindowMetrics.bounds.height()
        } else {
            resources.displayMetrics.heightPixels
        }
    }
}
