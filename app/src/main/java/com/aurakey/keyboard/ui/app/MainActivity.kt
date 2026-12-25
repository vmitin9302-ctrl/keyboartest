package com.aurakey.keyboard.ui.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aurakey.keyboard.data.KeyboardLanguage
import com.aurakey.keyboard.data.KeyboardSettings
import com.aurakey.keyboard.data.OneHandedMode
import com.aurakey.keyboard.data.SettingsRepository
import com.aurakey.keyboard.ui.theme.KeyboardThemeId
import com.aurakey.keyboard.ui.theme.KeyboardThemes
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    private lateinit var settingsRepo: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        settingsRepo = SettingsRepository(applicationContext)

        setContent {
            val settings by settingsRepo.settingsFlow.collectAsState(initial = KeyboardSettings())
            val scope = rememberCoroutineScope()

            val colorScheme = darkColorScheme(
                primary = Color(0xFF38BDF8),
                onPrimary = Color(0xFF06131F),
                secondary = Color(0xFF34D399),
                background = Color(0xFF070B12),
                surface = Color(0xFF0F1624),
                surfaceVariant = Color(0xFF192236)
            )

            MaterialTheme(colorScheme = colorScheme) {
                AuraKeyCompanionApp(
                    settings = settings,
                    onUpdateSettings = { transform ->
                        scope.launch { settingsRepo.update(transform) }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuraKeyCompanionApp(
    settings: KeyboardSettings,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8))
                        Column {
                            Text("AuraKey", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                            Text("Ultra-Modern Android Keyboard", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF070B12),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0D131F)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Keyboard, contentDescription = null) },
                    label = { Text("Setup") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                    label = { Text("Design") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                    label = { Text("Typing") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Vibration, contentDescription = null) },
                    label = { Text("Feel") }
                )
            }
        },
        containerColor = Color(0xFF070B12)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> SetupAndPlaygroundScreen()
                1 -> ThemeAndDesignScreen(settings, onUpdateSettings)
                2 -> LanguagesAndTypingScreen(settings, onUpdateSettings)
                3 -> HapticsAndClipboardScreen(settings, onUpdateSettings)
            }
        }
    }
}

@Composable
private fun SetupAndPlaygroundScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isEnabled by remember { mutableStateOf(isAuraKeyEnabled(context)) }
    var isSelected by remember { mutableStateOf(isAuraKeySelected(context)) }
    var playgroundText by remember { mutableStateOf("") }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isEnabled = isAuraKeyEnabled(context)
                isSelected = isAuraKeySelected(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SetupStepCard(
                step = "Step 1",
                title = "Enable AuraKey in System Settings",
                subtitle = "Allow Android to use AuraKey as an input method.",
                completed = isEnabled,
                buttonText = if (isEnabled) "Enabled" else "Open Keyboard Settings",
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                }
            )
        }

        item {
            SetupStepCard(
                step = "Step 2",
                title = "Switch Active Keyboard",
                subtitle = "Select AuraKey as your current keyboard.",
                completed = isSelected,
                buttonText = if (isSelected) "Active" else "Choose Keyboard",
                onClick = {
                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.showInputMethodPicker()
                }
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF11192A)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Interactive Test Playground",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Tap below to test themes, gestures (spacebar cursor, swipe-left backspace), emoji & clipboard.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                    OutlinedTextField(
                        value = playgroundText,
                        onValueChange = { playgroundText = it },
                        placeholder = { Text("Type here to test AuraKey...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupStepCard(
    step: String,
    title: String,
    subtitle: String,
    completed: Boolean,
    buttonText: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF11192A)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(step, color = Color(0xFF38BDF8), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                if (completed) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = "Done",
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            Text(subtitle, fontSize = 13.sp, color = Color(0xFF94A3B8))
            if (completed) {
                OutlinedButton(onClick = onClick, shape = RoundedCornerShape(12.dp)) {
                    Text(buttonText)
                }
            } else {
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
                ) {
                    Text(buttonText, color = Color(0xFF06131F), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ThemeAndDesignScreen(
    settings: KeyboardSettings,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    val context = LocalContext.current
    val previewPalette = KeyboardThemes.getPalette(settings.themeId, context)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Live Theme Preview", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(previewPalette.backgroundBrush)
                    .border(1.dp, previewPalette.keyBorder, RoundedCornerShape(16.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P").forEach { ch ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(settings.cornerRadiusDp.dp))
                                    .background(previewPalette.keyBackground.copy(alpha = settings.keyOpacity))
                                    .then(
                                        if (settings.showKeyBorders) {
                                            Modifier.border(0.7.dp, previewPalette.keyBorder, RoundedCornerShape(settings.cornerRadiusDp.dp))
                                        } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ch, color = previewPalette.keyText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(settings.cornerRadiusDp.dp))
                                .background(previewPalette.specialKeyBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("?123", color = previewPalette.keyText, fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier
                                .weight(3.5f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(settings.cornerRadiusDp.dp))
                                .background(previewPalette.keyBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("AuraKey", color = previewPalette.keyHintText, fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1.3f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(settings.cornerRadiusDp.dp))
                                .background(previewPalette.actionKeyBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("↵", color = previewPalette.actionKeyContent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text("Themes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(KeyboardThemeId.entries) { themeId ->
                    val palette = KeyboardThemes.getPalette(themeId, context)
                    val selected = settings.themeId == themeId
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF11192A))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) palette.accent else Color(0xFF1E293B),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onUpdateSettings { it.copy(themeId = themeId) } }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(palette.backgroundBrush)
                                .border(2.dp, palette.accent, CircleShape)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(themeId.displayName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            SectionCard("Geometry & Style") {
                SliderRow(
                    title = "Key Corner Radius",
                    valueLabel = "${settings.cornerRadiusDp.roundToInt()} dp",
                    value = settings.cornerRadiusDp,
                    range = 0f..18f
                ) { v -> onUpdateSettings { it.copy(cornerRadiusDp = v) } }

                SliderRow(
                    title = "Keyboard Height",
                    valueLabel = "${(settings.keyboardHeightScale * 100).roundToInt()}%",
                    value = settings.keyboardHeightScale,
                    range = 0.85f..1.25f
                ) { v -> onUpdateSettings { it.copy(keyboardHeightScale = v) } }

                SliderRow(
                    title = "Key Spacing",
                    valueLabel = "${settings.keyGapDp.roundToInt()} dp",
                    value = settings.keyGapDp,
                    range = 2f..8f
                ) { v -> onUpdateSettings { it.copy(keyGapDp = v) } }

                ToggleRow("Show Key Borders", "Crisp glassmorphic outline around keys", settings.showKeyBorders) {
                    onUpdateSettings { s -> s.copy(showKeyBorders = it) }
                }
                ToggleRow("Key Popup Preview", "Floating magnified bubble on tap", settings.showPopupPreview) {
                    onUpdateSettings { s -> s.copy(showPopupPreview = it) }
                }
                ToggleRow("Quick Action Toolbar", "Emoji, clipboard, cursor pad & theme shortcuts", settings.showToolbar) {
                    onUpdateSettings { s -> s.copy(showToolbar = it) }
                }
            }
        }
    }
}

@Composable
private fun LanguagesAndTypingScreen(
    settings: KeyboardSettings,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionCard("Languages") {
                KeyboardLanguage.entries.forEach { lang ->
                    val enabled = lang in settings.enabledLanguages
                    ToggleRow(
                        title = lang.displayName,
                        subtitle = if (settings.activeLanguage == lang) "Currently active" else "Tap 🌐 on keyboard to switch",
                        checked = enabled
                    ) { isChecked ->
                        onUpdateSettings { s ->
                            val updated = if (isChecked) {
                                s.enabledLanguages + lang
                            } else {
                                (s.enabledLanguages - lang).ifEmpty { setOf(lang) }
                            }
                            val nextActive = if (s.activeLanguage in updated) s.activeLanguage else updated.first()
                            s.copy(enabledLanguages = updated, activeLanguage = nextActive)
                        }
                    }
                }
            }
        }

        item {
            SectionCard("Layout & Ergonomics") {
                ToggleRow("Dedicated Number Row", "Always show 1–0 above letters", settings.showNumberRow) {
                    onUpdateSettings { s -> s.copy(showNumberRow = it) }
                }
                Spacer(Modifier.height(6.dp))
                Text("One-Handed Mode", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OneHandedMode.entries.forEach { mode ->
                        val selected = settings.oneHandedMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0x3338BDF8) else Color(0xFF1A2438))
                                .border(
                                    1.dp,
                                    if (selected) Color(0xFF38BDF8) else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onUpdateSettings { it.copy(oneHandedMode = mode) } }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                color = if (selected) Color(0xFF38BDF8) else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionCard("Smart Typing & Privacy") {
                ToggleRow("Auto-Capitalize", "Capitalize first letter of sentences", settings.autoCapitalize) {
                    onUpdateSettings { s -> s.copy(autoCapitalize = it) }
                }
                ToggleRow("Double-Space Period", "Insert '. ' on double space", settings.doubleSpacePeriod) {
                    onUpdateSettings { s -> s.copy(doubleSpacePeriod = it) }
                }
                ToggleRow("Word Suggestions", "Smart bilingual autocomplete bar", settings.showSuggestions) {
                    onUpdateSettings { s -> s.copy(showSuggestions = it) }
                }
                ToggleRow("Incognito Mode", "Pause word learning & clipboard history", settings.incognitoMode) {
                    onUpdateSettings { s -> s.copy(incognitoMode = it) }
                }
            }
        }
    }
}

@Composable
private fun HapticsAndClipboardScreen(
    settings: KeyboardSettings,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionCard("Haptics & Sound") {
                ToggleRow("Haptic Feedback", "Crisp vibration on every keystroke", settings.hapticEnabled) {
                    onUpdateSettings { s -> s.copy(hapticEnabled = it) }
                }
                if (settings.hapticEnabled) {
                    SliderRow(
                        title = "Vibration Strength",
                        valueLabel = "${settings.hapticStrengthMs} ms",
                        value = settings.hapticStrengthMs.toFloat(),
                        range = 6f..45f
                    ) { v -> onUpdateSettings { it.copy(hapticStrengthMs = v.roundToInt()) } }
                }

                ToggleRow("Keypress Sound", "Play subtle click sound on tap", settings.soundEnabled) {
                    onUpdateSettings { s -> s.copy(soundEnabled = it) }
                }
                if (settings.soundEnabled) {
                    SliderRow(
                        title = "Sound Volume",
                        valueLabel = "${(settings.soundVolume * 100).roundToInt()}%",
                        value = settings.soundVolume,
                        range = 0.1f..1.0f
                    ) { v -> onUpdateSettings { it.copy(soundVolume = v) } }
                }
            }
        }

        item {
            SectionCard("Clipboard Manager") {
                ToggleRow("Save Clipboard History", "Store recent copies for quick pasting", settings.clipboardEnabled) {
                    onUpdateSettings { s -> s.copy(clipboardEnabled = it) }
                }
                SliderRow(
                    title = "Max Saved Clips",
                    valueLabel = "${settings.maxClipboardItems}",
                    value = settings.maxClipboardItems.toFloat(),
                    range = 10f..60f
                ) { v -> onUpdateSettings { it.copy(maxClipboardItems = v.roundToInt()) } }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF11192A)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color(0xFF94A3B8), fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Color.White, fontSize = 13.sp)
            Text(valueLabel, color = Color(0xFF38BDF8), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

private fun isAuraKeyEnabled(context: Context): Boolean {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    return imm.enabledInputMethodList.any { it.packageName == context.packageName }
}

private fun isAuraKeySelected(context: Context): Boolean {
    val defaultIme = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
    return defaultIme?.startsWith("${context.packageName}/") == true
}
