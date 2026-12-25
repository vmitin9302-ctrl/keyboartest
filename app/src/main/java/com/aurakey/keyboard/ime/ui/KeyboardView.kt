package com.aurakey.keyboard.ime.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.aurakey.keyboard.core.clipboard.ClipboardItem
import com.aurakey.keyboard.core.layout.KeySpec
import com.aurakey.keyboard.core.layout.KeyType
import com.aurakey.keyboard.core.layout.KeyboardPage
import com.aurakey.keyboard.core.layout.KeyboardRow
import com.aurakey.keyboard.data.KeyboardSettings
import com.aurakey.keyboard.data.OneHandedMode
import com.aurakey.keyboard.ui.theme.KeyboardThemePalette
import kotlin.math.abs

enum class ActivePanel {
    KEYS,
    EMOJI,
    CLIPBOARD,
    CURSOR_PAD
}

@Composable
fun AuraKeyKeyboardView(
    settings: KeyboardSettings,
    palette: KeyboardThemePalette,
    rows: List<KeyboardRow>,
    currentPage: KeyboardPage,
    suggestions: List<String>,
    clipboardItems: List<ClipboardItem>,
    recentEmojis: List<String>,
    activePanel: ActivePanel,
    onPanelChange: (ActivePanel) -> Unit,
    onKeyTap: (KeySpec) -> Unit,
    onAlternateSelected: (String) -> Unit,
    onSuggestionTap: (String) -> Unit,
    onSpaceSwipeStep: (Int) -> Unit,
    onBackspaceSwipeWord: () -> Unit,
    onShiftSwipeCapsLock: () -> Unit,
    onEmojiSelected: (String) -> Unit,
    onPasteClip: (String) -> Unit,
    onTogglePinClip: (String) -> Unit,
    onDeleteClip: (String) -> Unit,
    onClearClips: () -> Unit,
    onCursorAction: (CursorAction) -> Unit,
    onToggleNumpad: () -> Unit,
    onCycleTheme: () -> Unit,
    onToggleOneHanded: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val baseRowHeight = (46f * settings.keyboardHeightScale).toInt().coerceIn(38, 64)
    val panelHeight = (baseRowHeight * rows.size.coerceAtLeast(4)) + 24

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.backgroundBrush)
            .padding(bottom = 6.dp)
    ) {
        if (settings.showToolbar || settings.showSuggestions) {
            TopActionAndSuggestionBar(
                settings = settings,
                palette = palette,
                suggestions = suggestions,
                activePanel = activePanel,
                currentPage = currentPage,
                onPanelChange = onPanelChange,
                onSuggestionTap = onSuggestionTap,
                onToggleNumpad = onToggleNumpad,
                onCycleTheme = onCycleTheme,
                onToggleOneHanded = onToggleOneHanded,
                onOpenSettings = onOpenSettings
            )
        }

        AnimatedContent(targetState = activePanel, label = "panel_switch") { panel ->
            when (panel) {
                ActivePanel.EMOJI -> {
                    EmojiPanel(
                        palette = palette,
                        recentEmojis = recentEmojis,
                        heightDp = panelHeight,
                        onSelectEmoji = onEmojiSelected,
                        onBackspace = {
                            onKeyTap(KeySpec("bs", "⌫", type = KeyType.BACKSPACE))
                        },
                        onClose = { onPanelChange(ActivePanel.KEYS) }
                    )
                }

                ActivePanel.CLIPBOARD -> {
                    ClipboardPanel(
                        palette = palette,
                        items = clipboardItems,
                        incognitoMode = settings.incognitoMode,
                        heightDp = panelHeight,
                        onPaste = onPasteClip,
                        onTogglePin = onTogglePinClip,
                        onDelete = onDeleteClip,
                        onClearUnpinned = onClearClips,
                        onClose = { onPanelChange(ActivePanel.KEYS) }
                    )
                }

                ActivePanel.CURSOR_PAD -> {
                    CursorPadPanel(
                        palette = palette,
                        heightDp = panelHeight,
                        onAction = onCursorAction,
                        onClose = { onPanelChange(ActivePanel.KEYS) }
                    )
                }

                ActivePanel.KEYS -> {
                    OneHandedContainer(
                        mode = settings.oneHandedMode,
                        palette = palette,
                        onToggleOneHanded = onToggleOneHanded
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy((settings.keyGapDp + 1f).dp)
                        ) {
                            rows.forEach { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(baseRowHeight.dp)
                                        .padding(horizontal = row.horizontalPaddingDp.dp),
                                    horizontalArrangement = Arrangement.spacedBy(settings.keyGapDp.dp)
                                ) {
                                    row.keys.forEach { key ->
                                        KeyCap(
                                            key = key,
                                            settings = settings,
                                            palette = palette,
                                            modifier = Modifier
                                                .weight(key.weight)
                                                .fillMaxHeight(),
                                            onTap = { onKeyTap(key) },
                                            onAlternateSelected = onAlternateSelected,
                                            onSpaceSwipeStep = onSpaceSwipeStep,
                                            onBackspaceSwipeWord = onBackspaceSwipeWord,
                                            onShiftSwipeCapsLock = onShiftSwipeCapsLock
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OneHandedContainer(
    mode: OneHandedMode,
    palette: KeyboardThemePalette,
    onToggleOneHanded: () -> Unit,
    content: @Composable () -> Unit
) {
    if (mode == OneHandedMode.OFF) {
        content()
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (mode == OneHandedMode.RIGHT) {
            OneHandedSideGutter(palette = palette, onToggleOneHanded = onToggleOneHanded)
        }
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
        if (mode == OneHandedMode.LEFT) {
            OneHandedSideGutter(palette = palette, onToggleOneHanded = onToggleOneHanded)
        }
    }
}

@Composable
private fun OneHandedSideGutter(
    palette: KeyboardThemePalette,
    onToggleOneHanded: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(42.dp)
            .height(160.dp)
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.specialKeyBackground.copy(alpha = 0.7f))
            .clickable { onToggleOneHanded() },
        contentAlignment = Alignment.Center
    ) {
        Text("↔", color = palette.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TopActionAndSuggestionBar(
    settings: KeyboardSettings,
    palette: KeyboardThemePalette,
    suggestions: List<String>,
    activePanel: ActivePanel,
    currentPage: KeyboardPage,
    onPanelChange: (ActivePanel) -> Unit,
    onSuggestionTap: (String) -> Unit,
    onToggleNumpad: () -> Unit,
    onCycleTheme: () -> Unit,
    onToggleOneHanded: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var showTools by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.toolbarBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (settings.showSuggestions && (!showTools || !settings.showToolbar) && activePanel == ActivePanel.KEYS) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (settings.showToolbar) {
                        ToolbarIconButton("⚡", false, palette) { showTools = true }
                    }
                    suggestions.forEach { word ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.keyBackground.copy(alpha = 0.7f))
                                .clickable { onSuggestionTap(word) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = word,
                                color = palette.keyText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToolbarIconButton(
                        icon = "😀",
                        active = activePanel == ActivePanel.EMOJI,
                        palette = palette
                    ) {
                        onPanelChange(if (activePanel == ActivePanel.EMOJI) ActivePanel.KEYS else ActivePanel.EMOJI)
                    }
                    ToolbarIconButton(
                        icon = "📋",
                        active = activePanel == ActivePanel.CLIPBOARD,
                        palette = palette
                    ) {
                        onPanelChange(if (activePanel == ActivePanel.CLIPBOARD) ActivePanel.KEYS else ActivePanel.CLIPBOARD)
                    }
                    ToolbarIconButton(
                        icon = "✥",
                        active = activePanel == ActivePanel.CURSOR_PAD,
                        palette = palette
                    ) {
                        onPanelChange(if (activePanel == ActivePanel.CURSOR_PAD) ActivePanel.KEYS else ActivePanel.CURSOR_PAD)
                    }
                    ToolbarIconButton(
                        icon = "123",
                        active = currentPage == KeyboardPage.NUMPAD,
                        palette = palette
                    ) {
                        onPanelChange(ActivePanel.KEYS)
                        onToggleNumpad()
                    }
                    ToolbarIconButton(
                        icon = "🎨",
                        active = false,
                        palette = palette
                    ) {
                        onCycleTheme()
                    }
                    ToolbarIconButton(
                        icon = "🤚",
                        active = settings.oneHandedMode != OneHandedMode.OFF,
                        palette = palette
                    ) {
                        onToggleOneHanded()
                    }
                    ToolbarIconButton(
                        icon = "⚙",
                        active = false,
                        palette = palette
                    ) {
                        onOpenSettings()
                    }
                    if (settings.showSuggestions) {
                        ToolbarIconButton(
                            icon = "💬",
                            active = false,
                            palette = palette
                        ) {
                            showTools = false
                        }
                    }
                }
            }
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.divider)
        )
    }
}

@Composable
private fun ToolbarIconButton(
    icon: String,
    active: Boolean,
    palette: KeyboardThemePalette,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (active) palette.accentSoft else palette.toolbarBackground)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = icon,
            color = if (active) palette.accent else palette.keyText,
            fontSize = if (icon.length > 2) 12.sp else 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun KeyCap(
    key: KeySpec,
    settings: KeyboardSettings,
    palette: KeyboardThemePalette,
    modifier: Modifier = Modifier,
    onTap: () -> Unit,
    onAlternateSelected: (String) -> Unit,
    onSpaceSwipeStep: (Int) -> Unit,
    onBackspaceSwipeWord: () -> Unit,
    onShiftSwipeCapsLock: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    var showAlternates by remember { mutableStateOf(false) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = tween(durationMillis = 60),
        label = "key_scale"
    )

    val isAction = key.type == KeyType.ENTER
    val isSpecial = key.type != KeyType.CHARACTER &&
        key.type != KeyType.SPACE &&
        key.type != KeyType.COMMA &&
        key.type != KeyType.PERIOD

    val bgColor = when {
        isAction -> palette.actionKeyBackground
        isSpecial && isPressed -> palette.specialKeyPressedBackground
        isSpecial -> palette.specialKeyBackground
        isPressed -> palette.keyPressedBackground
        else -> palette.keyBackground
    }.copy(alpha = settings.keyOpacity)

    val contentColor = if (isAction) palette.actionKeyContent else palette.keyText
    val shape = RoundedCornerShape(settings.cornerRadiusDp.dp)

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (palette.isDark) 2.dp else 3.dp,
                shape = shape,
                clip = false
            )
            .clip(shape)
            .background(bgColor)
            .then(
                if (settings.showKeyBorders) {
                    Modifier.border(0.75.dp, palette.keyBorder, shape)
                } else {
                    Modifier
                }
            )
            .pointerInput(key.id, key.alternates) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        if (showAlternates) {
                            showAlternates = false
                        } else {
                            onTap()
                        }
                    },
                    onLongPress = {
                        if (key.alternates.isNotEmpty()) {
                            showAlternates = true
                        }
                    }
                )
            }
            .pointerInput(key.id, key.type) {
                if (key.type == KeyType.SPACE || key.type == KeyType.BACKSPACE || key.type == KeyType.SHIFT) {
                    detectDragGestures(
                        onDragStart = {
                            dragAccumX = 0f
                            dragAccumY = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragAccumX += dragAmount.x
                            dragAccumY += dragAmount.y
                            when (key.type) {
                                KeyType.SPACE -> {
                                    val stepPx = 28f
                                    if (abs(dragAccumX) >= stepPx) {
                                        val steps = (dragAccumX / stepPx).toInt()
                                        dragAccumX -= steps * stepPx
                                        onSpaceSwipeStep(steps)
                                    }
                                }
                                KeyType.BACKSPACE -> {
                                    if (dragAccumX <= -48f) {
                                        dragAccumX = 0f
                                        onBackspaceSwipeWord()
                                    }
                                }
                                KeyType.SHIFT -> {
                                    if (dragAccumY <= -36f) {
                                        dragAccumY = 0f
                                        onShiftSwipeCapsLock()
                                    }
                                }
                                else -> {}
                            }
                        }
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (key.hint != null) {
            Text(
                text = key.hint,
                color = palette.keyHintText,
                fontSize = 9.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 4.dp)
            )
        }

        Text(
            text = key.label,
            color = contentColor,
            fontSize = when {
                key.type == KeyType.SPACE -> 12.sp
                key.label.length > 2 -> 13.sp
                else -> 19.sp
            },
            fontWeight = if (key.type == KeyType.CHARACTER) FontWeight.Normal else FontWeight.Medium,
            maxLines = 1
        )

        if (isPressed && settings.showPopupPreview && key.type == KeyType.CHARACTER && !showAlternates) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -110)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.popupBackground)
                        .border(1.dp, palette.accent, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = key.label,
                        color = palette.popupText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showAlternates && key.alternates.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -120),
                onDismissRequest = { showAlternates = false }
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.popupBackground)
                        .border(1.dp, palette.accent, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    key.alternates.forEach { alt ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    showAlternates = false
                                    onAlternateSelected(alt)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = alt,
                                color = palette.popupText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
