package com.aurakey.keyboard.ime

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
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
import com.aurakey.keyboard.core.clipboard.ClipboardHistoryManager
import com.aurakey.keyboard.core.engine.TypingEngine
import com.aurakey.keyboard.core.layout.KeySpec
import com.aurakey.keyboard.core.layout.KeyType
import com.aurakey.keyboard.core.layout.KeyboardLayouts
import com.aurakey.keyboard.core.layout.KeyboardPage
import com.aurakey.keyboard.core.layout.ShiftState
import com.aurakey.keyboard.data.KeyboardLanguage
import com.aurakey.keyboard.data.KeyboardSettings
import com.aurakey.keyboard.data.OneHandedMode
import com.aurakey.keyboard.data.SettingsRepository
import com.aurakey.keyboard.ime.ui.ActivePanel
import com.aurakey.keyboard.ime.ui.AuraKeyKeyboardView
import com.aurakey.keyboard.ime.ui.CursorAction
import com.aurakey.keyboard.ui.app.MainActivity
import com.aurakey.keyboard.ui.theme.KeyboardThemeId
import com.aurakey.keyboard.ui.theme.KeyboardThemes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AuraKeyService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private lateinit var settingsRepo: SettingsRepository
    private val typingEngine = TypingEngine()
    private val clipboardManagerHelper = ClipboardHistoryManager()

    private var currentSettings by mutableStateOf(KeyboardSettings())
    private var currentPage by mutableStateOf(KeyboardPage.ALPHA)
    private var shiftState by mutableStateOf(ShiftState.ONCE)
    private var activePanel by mutableStateOf(ActivePanel.KEYS)
    private var suggestions by mutableStateOf(listOf("Hello", "Thanks", "Okay"))
    private var enterLabel by mutableStateOf("↵")
    private val recentEmojis = mutableStateListOf<String>()

    private var systemClipboard: ClipboardManager? = null
    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        val clipText = systemClipboard?.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
        clipboardManagerHelper.addClip(
            rawText = clipText,
            enabled = currentSettings.clipboardEnabled,
            incognito = currentSettings.incognitoMode
        )
    }

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        settingsRepo = SettingsRepository(applicationContext)
        serviceScope.launch {
            settingsRepo.settingsFlow.collectLatest { settings ->
                currentSettings = settings
                clipboardManagerHelper.setMaxItems(settings.maxClipboardItems)
            }
        }

        systemClipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        systemClipboard?.addPrimaryClipChangedListener(clipListener)
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        if (decorView != null) {
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@AuraKeyService)
            setViewTreeViewModelStoreOwner(this@AuraKeyService)
            setViewTreeSavedStateRegistryOwner(this@AuraKeyService)

            setContent {
                val settings = currentSettings
                val palette = KeyboardThemes.getPalette(settings.themeId, this@AuraKeyService)
                val clips by clipboardManagerHelper.items.collectAsState()
                val rows = KeyboardLayouts.getRows(
                    language = settings.activeLanguage,
                    page = currentPage,
                    showNumberRow = settings.showNumberRow,
                    shiftState = shiftState,
                    showLanguageKey = settings.enabledLanguages.size > 1,
                    enterLabel = enterLabel
                )

                AuraKeyKeyboardView(
                    settings = settings,
                    palette = palette,
                    rows = rows,
                    currentPage = currentPage,
                    suggestions = suggestions,
                    clipboardItems = clips,
                    recentEmojis = recentEmojis,
                    activePanel = activePanel,
                    onPanelChange = { activePanel = it },
                    onKeyTap = ::handleKeyTap,
                    onAlternateSelected = ::commitTextAndRefresh,
                    onSuggestionTap = ::applySuggestion,
                    onSpaceSwipeStep = ::moveCursorBySteps,
                    onBackspaceSwipeWord = ::deletePreviousWord,
                    onShiftSwipeCapsLock = {
                        performFeedback()
                        shiftState = ShiftState.CAPS_LOCK
                    },
                    onEmojiSelected = { emoji ->
                        performFeedback()
                        currentInputConnection?.commitText(emoji, 1)
                        recentEmojis.remove(emoji)
                        recentEmojis.add(0, emoji)
                        if (recentEmojis.size > 24) {
                            recentEmojis.removeAt(recentEmojis.lastIndex)
                        }
                    },
                    onPasteClip = { text ->
                        performFeedback()
                        currentInputConnection?.commitText(text, 1)
                        activePanel = ActivePanel.KEYS
                        refreshTypingState()
                    },
                    onTogglePinClip = { clipboardManagerHelper.togglePin(it) },
                    onDeleteClip = { clipboardManagerHelper.deleteItem(it) },
                    onClearClips = { clipboardManagerHelper.clearUnpinned() },
                    onCursorAction = ::handleCursorAction,
                    onToggleNumpad = {
                        performFeedback()
                        currentPage = if (currentPage == KeyboardPage.NUMPAD) {
                            KeyboardPage.ALPHA
                        } else {
                            KeyboardPage.NUMPAD
                        }
                    },
                    onCycleTheme = {
                        performFeedback()
                        val all = KeyboardThemeId.entries
                        val next = all[(all.indexOf(currentSettings.themeId) + 1) % all.size]
                        serviceScope.launch {
                            settingsRepo.update { it.copy(themeId = next) }
                        }
                    },
                    onToggleOneHanded = {
                        performFeedback()
                        val all = OneHandedMode.entries
                        val next = all[(all.indexOf(currentSettings.oneHandedMode) + 1) % all.size]
                        serviceScope.launch {
                            settingsRepo.update { it.copy(oneHandedMode = next) }
                        }
                    },
                    onOpenSettings = {
                        val intent = Intent(this@AuraKeyService, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        activePanel = ActivePanel.KEYS

        val inputClass = (info?.inputType ?: 0) and InputType.TYPE_MASK_CLASS
        currentPage = if (inputClass == InputType.TYPE_CLASS_NUMBER || inputClass == InputType.TYPE_CLASS_PHONE) {
            KeyboardPage.NUMPAD
        } else {
            KeyboardPage.ALPHA
        }

        val imeAction = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        enterLabel = when (imeAction) {
            EditorInfo.IME_ACTION_SEARCH -> "🔍"
            EditorInfo.IME_ACTION_SEND -> "Send"
            EditorInfo.IME_ACTION_GO -> "Go"
            EditorInfo.IME_ACTION_NEXT -> "Next"
            EditorInfo.IME_ACTION_DONE -> "Done"
            else -> "↵"
        }

        refreshTypingState()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    }

    override fun onDestroy() {
        super.onDestroy()
        systemClipboard?.removePrimaryClipChangedListener(clipListener)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        serviceScope.cancel()
    }

    private fun handleKeyTap(key: KeySpec) {
        performFeedback()
        val ic = currentInputConnection ?: return

        when (key.type) {
            KeyType.CHARACTER, KeyType.COMMA, KeyType.PERIOD -> {
                commitTextAndRefresh(key.output)
            }

            KeyType.SPACE -> {
                val before = ic.getTextBeforeCursor(20, 0)
                val word = typingEngine.extractCurrentWord(before)
                if (word.isNotEmpty()) {
                    typingEngine.learnWord(word, currentSettings.incognitoMode)
                }

                if (currentSettings.doubleSpacePeriod && typingEngine.canApplyDoubleSpacePeriod(before)) {
                    ic.deleteSurroundingText(1, 0)
                    ic.commitText(". ", 1)
                } else {
                    ic.commitText(" ", 1)
                }
                refreshTypingState()
            }

            KeyType.BACKSPACE -> {
                val selected = ic.getSelectedText(0)
                if (!selected.isNullOrEmpty()) {
                    ic.commitText("", 1)
                } else {
                    ic.deleteSurroundingText(1, 0)
                }
                refreshTypingState()
            }

            KeyType.SHIFT -> {
                shiftState = when (shiftState) {
                    ShiftState.OFF -> ShiftState.ONCE
                    ShiftState.ONCE -> ShiftState.CAPS_LOCK
                    ShiftState.CAPS_LOCK -> ShiftState.OFF
                }
            }

            KeyType.ENTER -> {
                val actionId = (currentInputEditorInfo?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
                val handled = when (actionId) {
                    EditorInfo.IME_ACTION_SEARCH,
                    EditorInfo.IME_ACTION_SEND,
                    EditorInfo.IME_ACTION_GO,
                    EditorInfo.IME_ACTION_NEXT,
                    EditorInfo.IME_ACTION_DONE -> ic.performEditorAction(actionId)
                    else -> false
                }
                if (!handled) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                }
                refreshTypingState()
            }

            KeyType.SYMBOLS_TOGGLE -> {
                currentPage = if (currentPage == KeyboardPage.ALPHA) {
                    KeyboardPage.SYMBOLS_1
                } else {
                    KeyboardPage.ALPHA
                }
            }

            KeyType.SYMBOLS_PAGE_2 -> {
                currentPage = KeyboardPage.SYMBOLS_2
            }

            KeyType.LANGUAGE_SWITCH -> {
                val enabled = KeyboardLanguage.entries.filter { it in currentSettings.enabledLanguages }
                if (enabled.size > 1) {
                    val idx = enabled.indexOf(currentSettings.activeLanguage)
                    val next = enabled[(idx + 1) % enabled.size]
                    serviceScope.launch {
                        settingsRepo.update { it.copy(activeLanguage = next) }
                    }
                }
            }

            KeyType.EMOJI_PANEL -> {
                activePanel = ActivePanel.EMOJI
            }
        }
    }

    private fun commitTextAndRefresh(text: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(text, 1)
        if (shiftState == ShiftState.ONCE && text.any { it.isLetter() }) {
            shiftState = ShiftState.OFF
        }
        refreshTypingState()
    }

    private fun applySuggestion(word: String) {
        performFeedback()
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(40, 0)
        val currentWord = typingEngine.extractCurrentWord(before)
        if (currentWord.isNotEmpty()) {
            ic.deleteSurroundingText(currentWord.length, 0)
        }
        ic.commitText("$word ", 1)
        typingEngine.learnWord(word, currentSettings.incognitoMode)
        refreshTypingState()
    }

    private fun moveCursorBySteps(steps: Int) {
        if (steps == 0) return
        val keyCode = if (steps > 0) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT
        val count = kotlin.math.abs(steps).coerceAtMost(8)
        repeat(count) {
            sendDownUpKeyEvents(keyCode)
        }
    }

    private fun deletePreviousWord() {
        performFeedback()
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(48, 0)?.toString() ?: return
        if (before.isEmpty()) return

        var idx = before.length - 1
        while (idx >= 0 && before[idx].isWhitespace()) idx--
        while (idx >= 0 && !before[idx].isWhitespace()) idx--
        val deleteCount = before.length - 1 - idx
        if (deleteCount > 0) {
            ic.deleteSurroundingText(deleteCount, 0)
            refreshTypingState()
        }
    }

    private fun handleCursorAction(action: CursorAction) {
        performFeedback()
        val ic = currentInputConnection ?: return
        when (action) {
            CursorAction.LEFT -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_LEFT)
            CursorAction.RIGHT -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_RIGHT)
            CursorAction.UP -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_UP)
            CursorAction.DOWN -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_DOWN)
            CursorAction.HOME -> sendDownUpKeyEvents(KeyEvent.KEYCODE_MOVE_HOME)
            CursorAction.END -> sendDownUpKeyEvents(KeyEvent.KEYCODE_MOVE_END)
            CursorAction.SELECT_ALL -> ic.performContextMenuAction(android.R.id.selectAll)
            CursorAction.COPY -> ic.performContextMenuAction(android.R.id.copy)
            CursorAction.CUT -> ic.performContextMenuAction(android.R.id.cut)
            CursorAction.PASTE -> {
                if (!ic.performContextMenuAction(android.R.id.paste)) {
                    val clip = systemClipboard?.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
                    if (!clip.isNullOrEmpty()) ic.commitText(clip, 1)
                }
            }
            CursorAction.BACKSPACE -> ic.deleteSurroundingText(1, 0)
        }
    }

    private fun refreshTypingState() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(48, 0)
        val word = typingEngine.extractCurrentWord(before)
        suggestions = typingEngine.getSuggestions(word, currentSettings.activeLanguage)

        if (currentSettings.autoCapitalize && shiftState != ShiftState.CAPS_LOCK) {
            shiftState = if (typingEngine.shouldAutoCapitalize(before)) {
                ShiftState.ONCE
            } else {
                ShiftState.OFF
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun performFeedback() {
        if (currentSettings.hapticEnabled) {
            val ms = currentSettings.hapticStrengthMs.toLong().coerceIn(5L, 60L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }

        if (currentSettings.soundEnabled) {
            val audio = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audio?.playSoundEffect(AudioManager.FX_KEY_CLICK, currentSettings.soundVolume)
        }
    }
}
