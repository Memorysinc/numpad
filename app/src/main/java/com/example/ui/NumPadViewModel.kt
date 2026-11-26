package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BottomRowMode
import com.example.data.KeyboardPreferencesRepository
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemeMode
import com.example.ime.NumericKeyboardImeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NumPadUiState(
    val settings: KeyboardSettings = KeyboardSettings(),
    val previewInput: String = "",
    val isImeEnabled: Boolean = false,
    val isImeSelected: Boolean = false,
    val isSettingsSheetOpen: Boolean = false,
    val isImeSetupSheetOpen: Boolean = false,
)

class NumPadViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KeyboardPreferencesRepository(application.applicationContext)

    private val previewInput = MutableStateFlow("")
    private val imeStatus = MutableStateFlow(Pair(false, false))
    private val settingsSheetOpen = MutableStateFlow(false)
    private val imeSetupSheetOpen = MutableStateFlow(false)

    val uiState: StateFlow<NumPadUiState> = combine(
        repository.settingsFlow,
        previewInput,
        imeStatus,
        settingsSheetOpen,
        imeSetupSheetOpen,
    ) { settings, input, status, settingsOpen, imeOpen ->
        NumPadUiState(
            settings = settings,
            previewInput = input,
            isImeEnabled = status.first,
            isImeSelected = status.second,
            isSettingsSheetOpen = settingsOpen,
            isImeSetupSheetOpen = imeOpen,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NumPadUiState(),
    )

    init {
        refreshImeStatus()
    }

    fun refreshImeStatus() {
        val context = getApplication<Application>().applicationContext
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val packageName = context.packageName
        val serviceShortName = NumericKeyboardImeService::class.java.name

        val enabledList = imm?.enabledInputMethodList.orEmpty()
        val isEnabled = enabledList.any { info ->
            info.packageName == packageName &&
                (info.serviceName == serviceShortName || info.id.contains("NumericKeyboardImeService"))
        }

        val isSelectedFromApi34 = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            imm?.currentInputMethodInfo?.let { info ->
                info.packageName == packageName &&
                    (info.serviceName == serviceShortName || info.id.contains("NumericKeyboardImeService"))
            }
        } else {
            null
        }

        val isSelected = isSelectedFromApi34 ?: run {
            val currentIme = runCatching {
                Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.DEFAULT_INPUT_METHOD,
                )
            }.getOrNull().orEmpty()
            currentIme.startsWith("$packageName/") &&
                currentIme.contains("NumericKeyboardImeService")
        }

        imeStatus.value = Pair(isEnabled, isSelected)
    }

    fun onKeyPressed(value: String) {
        if (previewInput.value.length < 36) {
            previewInput.value += value
        }
    }

    fun onBackspace() {
        if (previewInput.value.isNotEmpty()) {
            previewInput.value = previewInput.value.dropLast(1)
        }
    }

    fun onClearPreview() {
        previewInput.value = ""
    }

    fun setHeightPercent(percent: Int) {
        val clamped = percent.coerceIn(
            KeyboardSettings.MIN_HEIGHT_PERCENT,
            KeyboardSettings.MAX_HEIGHT_PERCENT,
        )
        viewModelScope.launch {
            repository.setHeightPercent(clamped)
        }
    }

    fun nudgeHeightPercent(delta: Int) {
        val current = uiState.value.settings.heightPercent
        setHeightPercent(current + delta)
    }

    fun setShowSubLetters(show: Boolean) {
        viewModelScope.launch {
            repository.setShowSubLetters(show)
        }
    }

    fun setBottomRowMode(mode: BottomRowMode) {
        viewModelScope.launch {
            repository.setBottomRowMode(mode)
        }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticEnabled(enabled)
        }
    }

    fun setThemeMode(mode: KeyboardThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun openSettingsSheet() {
        settingsSheetOpen.value = true
    }

    fun closeSettingsSheet() {
        settingsSheetOpen.value = false
    }

    fun openImeSetupSheet() {
        refreshImeStatus()
        imeSetupSheetOpen.value = true
    }

    fun closeImeSetupSheet() {
        imeSetupSheetOpen.value = false
    }
}
