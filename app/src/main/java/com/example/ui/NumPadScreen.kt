package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BottomRowMode
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemeMode
import com.example.ui.components.ImeSetupSheet
import com.example.ui.components.KeyboardSettingsSheet
import com.example.ui.components.NumericKeypad
import com.example.ui.components.heightZoneLabel
import com.example.ui.theme.KeypadFontFamily
import com.example.ui.theme.LocalNumPadColors
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun NumPadScreen(
    uiState: NumPadUiState,
    onKeyPressed: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearPreview: () -> Unit,
    onHeightChange: (Int) -> Unit,
    onHeightNudge: (Int) -> Unit,
    onShowSubLettersChange: (Boolean) -> Unit,
    onBottomRowModeChange: (BottomRowMode) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onThemeModeChange: (KeyboardThemeMode) -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onOpenImeSetup: () -> Unit,
    onCloseImeSetup: () -> Unit,
    onOpenSystemImeSettings: () -> Unit,
    onShowSystemImePicker: () -> Unit,
) {
    val numPadColors = LocalNumPadColors.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.copied_snackbar)

    var isDraggingHeight by remember { mutableStateOf(false) }
    var dragPercentFloat by remember { mutableFloatStateOf(uiState.settings.heightPercent.toFloat()) }

    LaunchedEffect(uiState.settings.heightPercent, isDraggingHeight) {
        if (!isDraggingHeight) {
            dragPercentFloat = uiState.settings.heightPercent.toFloat()
        }
    }

    val livePercent = if (isDraggingHeight) {
        dragPercentFloat.roundToInt().coerceIn(
            KeyboardSettings.MIN_HEIGHT_PERCENT,
            KeyboardSettings.MAX_HEIGHT_PERCENT,
        )
    } else {
        uiState.settings.heightPercent
    }

    val animatedFraction by animateFloatAsState(
        targetValue = livePercent / 100f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "keyboard_height_fraction",
    )

    val effectiveFraction = if (isDraggingHeight) livePercent / 100f else animatedFraction
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.background,
        ),
    )

    val doneFormat = stringResource(R.string.done_snackbar)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
    ) {
        val density = LocalDensity.current
        val totalHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val keyboardHeightDp = maxHeight * effectiveFraction
        val topAreaHeightDp = (maxHeight - keyboardHeightDp).coerceAtLeast(0.dp)
        val midpointY = maxHeight * 0.5f

        // 50% Midpoint Visual Reference Line across the exact center of the screen
        MidpointGuideOverlay(
            midpointYPx = with(density) { midpointY.toPx() },
            isHighlighted = isDraggingHeight || livePercent == 50,
            isOverHalf = livePercent > 50,
        )

        // Main Vertical Split: Top Interactive Preview/Controls + Bottom Resizable Keyboard
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Stage (everything above the numeric keyboard)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(top = 6.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        if (topAreaHeightDp > 210.dp) {
                            Text(
                                text = stringResource(R.string.header_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        // System Keyboard Status Chip
                        Surface(
                            onClick = onOpenImeSetup,
                            shape = RoundedCornerShape(14.dp),
                            color = if (uiState.isImeSelected) {
                                numPadColors.zoneSuccessBg
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_ime_setup_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Keyboard,
                                    contentDescription = stringResource(R.string.cd_open_system_setup),
                                    tint = if (uiState.isImeSelected) {
                                        numPadColors.zoneSuccessFg
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (uiState.isImeSelected) {
                                        stringResource(R.string.ime_badge_ready)
                                    } else {
                                        stringResource(R.string.ime_badge_setup)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (uiState.isImeSelected) {
                                        numPadColors.zoneSuccessFg
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                )
                            }
                        }

                        // Settings Button
                        Surface(
                            onClick = onOpenSettings,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_settings_button"),
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = stringResource(R.string.cd_open_settings),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // Live Numeric Output Display Card (adapts cleanly to tight space when keyboard is 75%)
                LiveNumericDisplayCard(
                    text = uiState.previewInput,
                    compact = topAreaHeightDp < 235.dp,
                    onCopy = {
                        if (uiState.previewInput.isNotEmpty()) {
                            clipboardManager.setText(AnnotatedString(uiState.previewInput))
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(copiedMessage)
                            }
                        }
                    },
                    onClear = onClearPreview,
                )

                // Height Controls Strip (always shows quick presets; shows slider when space permits)
                if (topAreaHeightDp > 175.dp) {
                    HeightQuickControlPanel(
                        heightPercent = livePercent,
                        showSlider = topAreaHeightDp > 280.dp,
                        onHeightChange = onHeightChange,
                    )
                }
            }

            // Bottom Stage: Resizable Circular Numeric Keyboard
            NumericKeypad(
                settings = uiState.settings.copy(heightPercent = livePercent),
                isDraggingHeight = isDraggingHeight,
                showImeSwitchButton = false,
                applyNavigationBarPadding = true,
                onHeightPillClick = onOpenSettings,
                onKeyPress = onKeyPressed,
                onBackspace = onBackspace,
                onDone = {
                    val value = uiState.previewInput
                    if (value.isNotEmpty()) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                String.format(Locale.getDefault(), doneFormat, value)
                            )
                        }
                    }
                },
                onHeightNudge = onHeightNudge,
                onResizeDragStateChanged = { dragging ->
                    if (dragging) {
                        dragPercentFloat = uiState.settings.heightPercent.toFloat()
                        isDraggingHeight = true
                    } else {
                        isDraggingHeight = false
                        onHeightChange(dragPercentFloat.roundToInt())
                    }
                },
                onResizeDragDeltaPx = { dragDeltaPx ->
                    val deltaPercent = (-dragDeltaPx / totalHeightPx) * 100f
                    dragPercentFloat = (dragPercentFloat + deltaPercent).coerceIn(
                        KeyboardSettings.MIN_HEIGHT_PERCENT.toFloat(),
                        KeyboardSettings.MAX_HEIGHT_PERCENT.toFloat(),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(keyboardHeightDp)
                    .testTag("numeric_keypad_container"),
            )
        }

        // Live Floating Height HUD while dragging the resize handle
        AnimatedVisibility(
            visible = isDraggingHeight,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = (keyboardHeightDp + 14.dp).coerceAtMost(maxHeight - 88.dp)),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 8.dp,
            ) {
                Text(
                    text = stringResource(
                        R.string.height_status_format,
                        livePercent,
                        heightZoneLabel(livePercent),
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }

        // Top-aligned SnackbarHost so messages never hide behind the keyboard
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp, start = 16.dp, end = 16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(16.dp),
            )
        }
    }

    if (uiState.isSettingsSheetOpen) {
        KeyboardSettingsSheet(
            settings = uiState.settings,
            onDismiss = onCloseSettings,
            onHeightChange = onHeightChange,
            onShowSubLettersChange = onShowSubLettersChange,
            onBottomRowModeChange = onBottomRowModeChange,
            onHapticChange = onHapticChange,
            onThemeModeChange = onThemeModeChange,
        )
    }

    if (uiState.isImeSetupSheetOpen) {
        ImeSetupSheet(
            isImeEnabled = uiState.isImeEnabled,
            isImeSelected = uiState.isImeSelected,
            onDismiss = onCloseImeSetup,
            onOpenImeSettings = onOpenSystemImeSettings,
            onShowImePicker = onShowSystemImePicker,
        )
    }
}

@Composable
private fun MidpointGuideOverlay(
    midpointYPx: Float,
    isHighlighted: Boolean,
    isOverHalf: Boolean,
) {
    val numPadColors = LocalNumPadColors.current
    val lineColor by animateColorAsState(
        targetValue = when {
            isHighlighted -> numPadColors.midpointGuide.copy(alpha = 0.65f)
            isOverHalf -> numPadColors.zoneOverHalfFg.copy(alpha = 0.22f)
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        },
        label = "midpoint_line_color",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val y = midpointYPx.coerceIn(0f, size.height)
            drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = if (isHighlighted) 3f else 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
            )
        }

        Surface(
            shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp),
            color = if (isHighlighted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
            },
            border = BorderStroke(1.dp, lineColor),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset { IntOffset(x = 0, y = (midpointYPx - 24).roundToInt().coerceAtLeast(0)) },
        ) {
            Text(
                text = stringResource(R.string.midpoint_marker_label),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 0.3.sp,
                color = if (isHighlighted) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun LiveNumericDisplayCard(
    text: String,
    compact: Boolean,
    onCopy: () -> Unit,
    onClear: () -> Unit,
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(text) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_numeric_display"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 18.dp,
                    end = 8.dp,
                    top = if (compact) 6.dp else 14.dp,
                    bottom = if (compact) 6.dp else 14.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = stringResource(R.string.display_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                    )
                } else {
                    Text(
                        text = text,
                        fontFamily = KeypadFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (compact) 26.sp else 36.sp,
                        lineHeight = if (compact) 30.sp else 42.sp,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.testTag("preview_digits_text"),
                    )
                }
            }

            if (text.isNotEmpty()) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("copy_preview_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_text),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(
                    onClick = onClear,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("clear_preview_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = stringResource(R.string.cd_clear_text),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeightQuickControlPanel(
    heightPercent: Int,
    showSlider: Boolean,
    onHeightChange: (Int) -> Unit,
) {
    val numPadColors = LocalNumPadColors.current
    val presets = listOf(35, 50, 65, 75)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.drag_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (heightPercent > 50) {
                        numPadColors.zoneOverHalfBg
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier.testTag("height_zone_badge"),
                ) {
                    Text(
                        text = stringResource(
                            R.string.height_status_format,
                            heightPercent,
                            heightZoneLabel(heightPercent),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (heightPercent > 50) {
                            numPadColors.zoneOverHalfFg
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            if (showSlider) {
                Slider(
                    value = heightPercent.toFloat(),
                    onValueChange = { onHeightChange(it.roundToInt()) },
                    valueRange = KeyboardSettings.MIN_HEIGHT_PERCENT.toFloat()..KeyboardSettings.MAX_HEIGHT_PERCENT.toFloat(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .testTag("inline_height_slider"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                presets.forEach { preset ->
                    val isSelected = heightPercent == preset
                    Surface(
                        onClick = { onHeightChange(preset) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("preset_chip_$preset"),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$preset%",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
