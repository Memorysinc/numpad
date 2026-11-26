package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BottomRowMode
import com.example.data.KeyboardSettings
import com.example.ui.theme.KeypadFontFamily
import com.example.ui.theme.LocalNumPadColors
import kotlinx.coroutines.delay

private data class KeypadButtonSpec(
    val primary: String,
    val subLabel: String,
    val longPressValue: String? = null,
    val keepTopAlignmentWhenNoSub: Boolean = false,
    val testTag: String,
    val contentDescRes: Int? = null,
)

@Composable
fun NumericKeypad(
    settings: KeyboardSettings,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onDone: () -> Unit,
    onResizeDragDeltaPx: (Float) -> Unit,
    onResizeDragStateChanged: (Boolean) -> Unit,
    onHeightNudge: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isDraggingHeight: Boolean = false,
    showImeSwitchButton: Boolean = false,
    onSwitchIme: (() -> Unit)? = null,
    onHeightPillClick: (() -> Unit)? = null,
    applyNavigationBarPadding: Boolean = true,
) {
    val numPadColors = LocalNumPadColors.current
    val view = LocalView.current

    val rows = remember(settings.bottomRowMode) {
        val leftBottom = if (settings.bottomRowMode == BottomRowMode.PHONE) {
            KeypadButtonSpec(
                primary = "*",
                subLabel = "",
                testTag = "key_star",
                contentDescRes = R.string.cd_key_star,
            )
        } else {
            KeypadButtonSpec(
                primary = ".",
                subLabel = "",
                testTag = "key_dot",
                contentDescRes = R.string.cd_key_dot,
            )
        }
        val rightBottom = if (settings.bottomRowMode == BottomRowMode.PHONE) {
            KeypadButtonSpec(
                primary = "#",
                subLabel = "",
                testTag = "key_hash",
                contentDescRes = R.string.cd_key_hash,
            )
        } else {
            KeypadButtonSpec(
                primary = ",",
                subLabel = "",
                testTag = "key_comma",
                contentDescRes = R.string.cd_key_comma,
            )
        }
        listOf(
            listOf(
                KeypadButtonSpec(
                    primary = "1",
                    subLabel = "",
                    keepTopAlignmentWhenNoSub = true,
                    testTag = "key_1",
                ),
                KeypadButtonSpec(primary = "2", subLabel = "A B C", testTag = "key_2"),
                KeypadButtonSpec(primary = "3", subLabel = "D E F", testTag = "key_3"),
            ),
            listOf(
                KeypadButtonSpec(primary = "4", subLabel = "G H I", testTag = "key_4"),
                KeypadButtonSpec(primary = "5", subLabel = "J K L", testTag = "key_5"),
                KeypadButtonSpec(primary = "6", subLabel = "M N O", testTag = "key_6"),
            ),
            listOf(
                KeypadButtonSpec(primary = "7", subLabel = "P Q R S", testTag = "key_7"),
                KeypadButtonSpec(primary = "8", subLabel = "T U V", testTag = "key_8"),
                KeypadButtonSpec(primary = "9", subLabel = "W X Y Z", testTag = "key_9"),
            ),
            listOf(
                leftBottom,
                KeypadButtonSpec(
                    primary = "0",
                    subLabel = "+",
                    longPressValue = "+",
                    testTag = "key_0",
                    contentDescRes = R.string.cd_key_zero,
                ),
                rightBottom,
            ),
        )
    }

    val performHaptic: () -> Unit = {
        if (settings.hapticEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    val borderColor by animateColorAsState(
        targetValue = if (isDraggingHeight) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "keypad_border_color",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = numPadColors.keypadBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        shadowElevation = 12.dp,
        border = BorderStroke(
            width = if (isDraggingHeight) 1.5.dp else 1.dp,
            color = borderColor,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (applyNavigationBarPadding) Modifier.navigationBarsPadding() else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Resize Handle + Compact Action Bar
            KeypadTopBar(
                heightPercent = settings.heightPercent,
                isDraggingHeight = isDraggingHeight,
                showImeSwitchButton = showImeSwitchButton,
                onSwitchIme = onSwitchIme,
                onHeightPillClick = onHeightPillClick,
                onHeightNudge = { delta ->
                    performHaptic()
                    onHeightNudge(delta)
                },
                onBackspace = {
                    performHaptic()
                    onBackspace()
                },
                onDone = {
                    performHaptic()
                    onDone()
                },
                onResizeDragDeltaPx = onResizeDragDeltaPx,
                onResizeDragStateChanged = onResizeDragStateChanged,
            )

            // 4x3 Responsive Circular Numeric Key Grid
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .padding(horizontal = 20.dp)
                    .padding(top = 4.dp, bottom = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                val verticalGap = (maxHeight * 0.042f).coerceIn(6.dp, 18.dp)
                val horizontalGap = (maxWidth * 0.065f).coerceIn(12.dp, 28.dp)

                val availableCellWidth = (maxWidth - horizontalGap * 2) / 3f
                val availableCellHeight = (maxHeight - verticalGap * 3) / 4f
                val keyDiameter = minOf(availableCellWidth, availableCellHeight).coerceAtLeast(44.dp)

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(
                        space = verticalGap,
                        alignment = Alignment.CenterVertically,
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    rows.forEach { rowSpecs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                space = horizontalGap,
                                alignment = Alignment.CenterHorizontally,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            rowSpecs.forEach { spec ->
                                CircularKeypadButton(
                                    spec = spec,
                                    diameter = keyDiameter,
                                    showSubLetters = settings.showSubLetters,
                                    onTap = {
                                        performHaptic()
                                        onKeyPress(spec.primary)
                                    },
                                    onLongPress = spec.longPressValue?.let { alt ->
                                        {
                                            if (settings.hapticEnabled) {
                                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                            }
                                            onKeyPress(alt)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadTopBar(
    heightPercent: Int,
    isDraggingHeight: Boolean,
    showImeSwitchButton: Boolean,
    onSwitchIme: (() -> Unit)?,
    onHeightPillClick: (() -> Unit)?,
    onHeightNudge: (Int) -> Unit,
    onBackspace: () -> Unit,
    onDone: () -> Unit,
    onResizeDragDeltaPx: (Float) -> Unit,
    onResizeDragStateChanged: (Boolean) -> Unit,
) {
    val numPadColors = LocalNumPadColors.current
    val currentOnDragDelta by rememberUpdatedState(onResizeDragDeltaPx)
    val currentOnDragState by rememberUpdatedState(onResizeDragStateChanged)
    val currentOnHeightNudge by rememberUpdatedState(onHeightNudge)

    val handleWidth by animateDpAsState(
        targetValue = if (isDraggingHeight) 62.dp else 44.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "handle_width",
    )
    val handleColor by animateColorAsState(
        targetValue = if (isDraggingHeight) {
            MaterialTheme.colorScheme.primary
        } else {
            numPadColors.handlePill
        },
        label = "handle_color",
    )

    val dragHandleDescription = stringResource(R.string.cd_drag_resize_handle)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left cluster: Switch IME (in system IME) or Quick Height Pill / Nudge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (showImeSwitchButton && onSwitchIme != null) {
                IconButton(
                    onClick = onSwitchIme,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ime_switch_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = stringResource(R.string.cd_switch_keyboard),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Surface(
                onClick = { onHeightPillClick?.invoke() ?: onHeightNudge(0) },
                enabled = onHeightPillClick != null,
                shape = RoundedCornerShape(12.dp),
                color = if (heightPercent > 50) {
                    numPadColors.zoneOverHalfBg
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.testTag("keypad_height_pill"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (showImeSwitchButton) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .pointerInput(Unit) {
                                    detectTapGestures { currentOnHeightNudge(-5) }
                                }
                                .padding(2.dp)
                                .testTag("ime_height_minus"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = stringResource(R.string.cd_decrease_height),
                                tint = if (heightPercent > 50) {
                                    numPadColors.zoneOverHalfFg
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.height_percent_format, heightPercent),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (heightPercent > 50) {
                            numPadColors.zoneOverHalfFg
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                    if (showImeSwitchButton) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .pointerInput(Unit) {
                                    detectTapGestures { currentOnHeightNudge(5) }
                                }
                                .padding(2.dp)
                                .testTag("ime_height_plus"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_increase_height),
                                tint = if (heightPercent > 50) {
                                    numPadColors.zoneOverHalfFg
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }

        // Center Drag-to-Resize Grip Zone (48dp tall for effortless grabbing)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .semantics { contentDescription = dragHandleDescription }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { currentOnDragState(true) },
                        onDragEnd = { currentOnDragState(false) },
                        onDragCancel = { currentOnDragState(false) },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            currentOnDragDelta(dragAmount)
                        },
                    )
                }
                .testTag("resize_drag_handle"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(handleWidth)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(handleColor),
            )
        }

        // Right cluster: Backspace (tap + hold repeat) & Done
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            RepeatableBackspaceButton(onBackspace = onBackspace)

            IconButton(
                onClick = onDone,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("key_done"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                    contentDescription = stringResource(R.string.cd_done_action),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun RepeatableBackspaceButton(
    onBackspace: () -> Unit,
) {
    var isHeld by remember { mutableStateOf(false) }
    val currentOnBackspace by rememberUpdatedState(onBackspace)
    val contentDesc = stringResource(R.string.cd_backspace)

    LaunchedEffect(isHeld) {
        if (isHeld) {
            delay(360)
            while (isHeld) {
                currentOnBackspace()
                delay(70)
            }
        }
    }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        currentOnBackspace()
                        isHeld = true
                        tryAwaitRelease()
                        isHeld = false
                    },
                )
            }
            .testTag("key_backspace"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.Backspace,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(21.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CircularKeypadButton(
    spec: KeypadButtonSpec,
    diameter: Dp,
    showSubLetters: Boolean,
    onTap: () -> Unit,
    onLongPress: (() -> Unit)?,
) {
    val numPadColors = LocalNumPadColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "key_press_scale",
    )

    val containerColor by animateColorAsState(
        targetValue = if (isPressed) numPadColors.keyPressedFill else numPadColors.keyFill,
        label = "key_container_color",
    )

    val elevation by animateDpAsState(
        targetValue = if (isPressed) 1.dp else (diameter.value * 0.095f).coerceIn(4.dp.value, 9.dp.value).dp,
        label = "key_elevation",
    )

    val digitSizeSp = remember(diameter) {
        (diameter.value * 0.44f).coerceIn(19f, 44f).sp
    }
    val symbolSizeSp = remember(diameter) {
        (diameter.value * 0.47f).coerceIn(20f, 46f).sp
    }
    val subLabelSizeSp = remember(diameter) {
        (diameter.value * 0.135f).coerceIn(7.5f, 14.5f).sp
    }
    val plusSubSizeSp = remember(diameter) {
        (diameter.value * 0.21f).coerceIn(11f, 22f).sp
    }

    val isSymbolOnly = spec.primary in setOf("*", "#", ".", ",")
    val effectiveSubLabel = when {
        spec.primary == "0" -> "+"
        showSubLetters -> spec.subLabel
        else -> ""
    }
    val reserveBottomSpace = spec.keepTopAlignmentWhenNoSub && showSubLetters && diameter >= 52.dp

    val accessibleLabel = if (spec.contentDescRes != null) {
        stringResource(spec.contentDescRes)
    } else {
        stringResource(R.string.cd_key_digit, spec.primary)
    }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(diameter)
            .scale(scale)
            .shadow(
                elevation = elevation,
                shape = CircleShape,
                ambientColor = numPadColors.keyShadow,
                spotColor = numPadColors.keyShadow,
            )
            .clip(CircleShape)
            .background(containerColor)
            .semantics {
                contentDescription = accessibleLabel
                role = Role.Button
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                onClick = onTap,
                onLongClick = onLongPress,
            )
            .testTag(spec.testTag),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle tactile rim border
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = containerColor.copy(alpha = 0f),
            border = BorderStroke(0.75.dp, numPadColors.keyBorder),
        ) {}

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = spec.primary,
                fontFamily = KeypadFontFamily,
                fontWeight = if (isSymbolOnly) FontWeight.Medium else FontWeight.Normal,
                fontSize = if (isSymbolOnly) symbolSizeSp else digitSizeSp,
                lineHeight = if (isSymbolOnly) symbolSizeSp else digitSizeSp,
                color = numPadColors.keyDigitInk,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            if (effectiveSubLabel.isNotEmpty() && diameter >= 46.dp) {
                Text(
                    text = effectiveSubLabel,
                    fontFamily = KeypadFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (spec.primary == "0") plusSubSizeSp else subLabelSizeSp,
                    lineHeight = if (spec.primary == "0") plusSubSizeSp else subLabelSizeSp,
                    letterSpacing = if (spec.primary == "0") 0.sp else 0.8.sp,
                    color = numPadColors.keySubLabelInk,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            } else if (reserveBottomSpace) {
                Spacer(modifier = Modifier.height((subLabelSizeSp.value * 1.1f).dp))
            }
        }
    }
}
