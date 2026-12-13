package com.pinned.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.core.app.NotificationManagerCompat
import java.util.Calendar
import java.util.Date
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class LaunchDraft(
    val title: String = "",
    val note: String = "",
    val token: Long = System.nanoTime(),
)

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_OPEN_COMPOSER = "open_composer"
    }

    // Bumped on every resume so permission / battery state is re-checked
    // after the user comes back from system settings.
    private val resumeTick = mutableIntStateOf(0)
    private val themeMode = mutableStateOf(ThemeMode.System)
    private val launchDraft = mutableStateOf<LaunchDraft?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        themeMode.value = Store.theme(this)
        handleIncomingIntent(intent)
        setContent {
            PinnedTheme(themeMode.value) {
                PinnedApp(
                    resumeTick = resumeTick.intValue,
                    theme = themeMode.value,
                    launchDraft = launchDraft.value,
                    onDraftConsumed = { launchDraft.value = null },
                    onTheme = {
                        themeMode.value = it
                        Store.setTheme(this, it)
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        resumeTick.intValue++
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val shared = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
            val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)?.trim().orEmpty()
            if (shared.isNotEmpty() || subject.isNotEmpty()) {
                val (title, note) = if (subject.isNotEmpty()) {
                    subject to shared
                } else {
                    val lines = shared.lines().map { it.trim() }.filter { it.isNotEmpty() }
                    (lines.firstOrNull() ?: shared) to lines.drop(1).joinToString("\n")
                }
                launchDraft.value = LaunchDraft(title = title, note = note)
            }
            intent.action = null
            return
        }
        if (intent.getBooleanExtra(EXTRA_OPEN_COMPOSER, false)) {
            launchDraft.value = LaunchDraft()
            intent.removeExtra(EXTRA_OPEN_COMPOSER)
        }
    }
}

/**
 * Keeps bottom controls comfortably clear of deep display corners (e.g. OnePlus 15's ~59dp corner
 * radius) even when the system gesture navigation bar is hidden (0dp inset).
 */
@Composable
internal fun bottomSafePadding(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().coerceAtLeast(24.dp)

@Composable
private fun PinnedApp(
    resumeTick: Int,
    theme: ThemeMode,
    launchDraft: LaunchDraft?,
    onDraftConsumed: () -> Unit,
    onTheme: (ThemeMode) -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val pins = remember { mutableStateListOf<Pin>().apply { addAll(Store.load(ctx)) } }
    val history = remember { mutableStateListOf<Done>().apply { addAll(Store.loadDone(ctx)) } }
    var timedOnly by rememberSaveable { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    fun closeSearch() {
        searching = false
        query = ""
    }
    BackHandler(searching) { closeSearch() }
    BackHandler(timedOnly && !searching) { timedOnly = false }
    var historyOpen by rememberSaveable { mutableStateOf(false) }
    var appearanceOpen by remember { mutableStateOf(false) }
    var composerOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Pin?>(null) }
    var draftPrefill by remember { mutableStateOf<LaunchDraft?>(null) }
    var quickTimerPin by remember { mutableStateOf<Pin?>(null) }
    // Pin waiting for the "Mark as done?" confirmation.
    var confirming by remember { mutableStateOf<Pin?>(null) }
    // Pins confirmed as done, briefly showing their check before they leave the list.
    val completing = remember { mutableStateListOf<Int>() }

    LaunchedEffect(launchDraft) {
        if (launchDraft != null) {
            editing = null
            draftPrefill = launchDraft
            historyOpen = false
            appearanceOpen = false
            quickTimerPin = null
            confirming = null
            closeSearch()
            composerOpen = true
            onDraftConsumed()
        }
    }

    val notificationsOn = remember(resumeTick) {
        NotificationManagerCompat.from(ctx).areNotificationsEnabled()
    }
    val batteryFree = remember(resumeTick) {
        ctx.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(ctx.packageName)
    }
    val overlayOn = remember(resumeTick) { Reminders.canDrawOverlays(ctx) }
    val fullScreenOn = remember(resumeTick) { Reminders.canUseFullScreenIntent(ctx) }
    val exactAlarmsOn = remember(resumeTick) { Reminders.canScheduleExactAlarms(ctx) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    var nowTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val timedPins = pins.filter { (it.remindAt ?: 0L) > nowTick }
    val hasActiveReminder = timedPins.isNotEmpty()

    // Keep relative times and the day summary current even without a scheduled pin.
    val soonest = timedPins.mapNotNull { it.remindAt }.minOrNull()
    LaunchedEffect(soonest) {
        while (true) {
            val now = System.currentTimeMillis()
            val nextMinute = 60_000L - now % 60_000L
            val untilDue = soonest?.minus(now) ?: Long.MAX_VALUE
            delay(if (untilDue <= 600_000L) 1_000L else minOf(nextMinute, untilDue - 600_000L))
            nowTick = System.currentTimeMillis()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && !notificationsOn) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // Reload state on resume (e.g. if a full-screen reminder marked a pin done or snoozed it)
    // and ensure every stored pin is actually showing.
    LaunchedEffect(resumeTick, notificationsOn) {
        nowTick = System.currentTimeMillis()
        if (resumeTick > 0) {
            pins.clear()
            pins.addAll(Store.load(ctx))
            history.clear()
            history.addAll(Store.loadDone(ctx))
        }
        if (notificationsOn) Notifier.sync(ctx)
    }

    fun persist() = Store.save(ctx, pins.toList())

    // Long-press drag to reorder. The dragged card follows the finger via dragOffset and
    // swaps places with a neighbour once its centre crosses into that neighbour.
    val listState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    var draggingId by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    fun dragBy(delta: Float) {
        dragOffset += delta
        val items = listState.layoutInfo.visibleItemsInfo
        val current = items.firstOrNull { it.key == draggingId } ?: return
        val center = current.offset + dragOffset + current.size / 2f
        val target = items.firstOrNull {
            it.key is Int && it.key != draggingId && center.toInt() in it.offset..(it.offset + it.size)
        } ?: return
        val from = pins.indexOfFirst { it.id == draggingId }
        val to = pins.indexOfFirst { it.id == target.key }
        if (from < 0 || to < 0) return
        pins.add(to, pins.removeAt(from))
        // The card's slot moved; shift the offset so it stays under the finger.
        dragOffset += current.offset - target.offset
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun endDrag() {
        if (draggingId != null) persist()
        draggingId = null
        dragOffset = 0f
    }

    fun done(pin: Pin) {
        val index = pins.indexOfFirst { it.id == pin.id }
        if (index < 0) return
        pins.removeAt(index)
        persist()
        Reminders.cancel(ctx, pin.id)
        Notifier.cancel(ctx, pin.id)
        history.add(0, Done(pin.copy(remindAt = null), System.currentTimeMillis()))
        Store.saveDone(ctx, history.toList())
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(
                "Done · ${pin.title}",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed && pins.none { it.id == pin.id }) {
                val restored = if (pin.remindAt != null && pin.remindAt <= System.currentTimeMillis()) {
                    pin.copy(remindAt = null)
                } else pin
                pins.add(index.coerceAtMost(pins.size), restored)
                persist()
                Notifier.show(ctx, restored)
                Reminders.schedule(ctx, restored)
                history.removeAll { it.pin.id == pin.id }
                Store.saveDone(ctx, history.toList())
            }
        }
    }

    // Brings a completed pin back to the top of the list and the notification shade.
    fun restore(item: Done) {
        snackbar.currentSnackbarData?.dismiss()
        timedOnly = false
        closeSearch()
        if (!history.remove(item)) return
        Store.saveDone(ctx, history.toList())
        val pin = item.pin.copy(remindAt = null)
        pins.add(0, pin)
        persist()
        Notifier.show(ctx, pin, silent = false)
        historyOpen = false
        scope.launch { listState.scrollToItem(0) }
    }

    // Called once the user confirms: show the check for a beat, then remove.
    fun complete(pin: Pin) {
        completing.add(pin.id)
        scope.launch {
            delay(320)
            completing.remove(pin.id)
            done(pin)
        }
    }

    fun save(title: String, note: String, remindAt: Long?) {
        val current = editing
        closeSearch()
        if (remindAt == null) timedOnly = false
        if (current == null) scope.launch { listState.scrollToItem(0) }
        val pin = if (current == null) {
            Pin(Store.nextId(ctx), title, note, System.currentTimeMillis(), remindAt).also { pins.add(0, it) }
        } else {
            current.copy(title = title, note = note, remindAt = remindAt).also { updated ->
                val i = pins.indexOfFirst { it.id == updated.id }
                if (i >= 0) pins[i] = updated
            }
        }
        nowTick = System.currentTimeMillis()
        persist()
        Notifier.show(ctx, pin, silent = current != null)
        Reminders.schedule(ctx, pin)
    }

    fun updatePinReminder(pin: Pin, remindAt: Long?) {
        val updated = pin.copy(remindAt = remindAt)
        val i = pins.indexOfFirst { it.id == pin.id }
        if (i >= 0) pins[i] = updated
        nowTick = System.currentTimeMillis()
        persist()
        Notifier.show(ctx, updated, silent = true)
        Reminders.schedule(ctx, updated)
    }

    val bottomSafe = bottomSafePadding()
    val hairline = MaterialTheme.colorScheme.outlineVariant
    val filtered = (if (timedOnly) timedPins else pins).filter { it.matches(query) }
    val today = startOfDay()
    val doneToday = history.count { it.doneAt >= today }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.padding(bottom = bottomSafe)) },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editing = null; draftPrefill = null; composerOpen = true },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(bottom = (bottomSafe - 12.dp).coerceAtLeast(0.dp)),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("New pin", style = MaterialTheme.typography.titleMedium)
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(if (searching) Modifier.imePadding() else Modifier),
            contentPadding = PaddingValues(
                start = 18.dp, end = 18.dp,
                top = padding.calculateTopPadding() + 14.dp,
                bottom = bottomSafe + 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "header") {
                if (searching) {
                    PinSearch(query, { query = it }, ::closeSearch)
                } else {
                    BoardHeader(onSearch = { searching = true }, onAppearance = { appearanceOpen = true })
                }
            }
            if (!searching) {
                item(key = "summary") {
                    DailySummary(nowTick, pins.size, doneToday) { historyOpen = true }
                }
            }

            if (!notificationsOn) {
                item(key = "hint-notif") {
                    Hint("Notifications are off", "Pins can't appear until you allow them.", "Allow") {
                        ctx.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
                        )
                    }
                }
            } else if (!batteryFree && pins.isNotEmpty()) {
                item(key = "hint-battery") {
                    Hint("Keep pins alive", "Let Pinned run in the background so swiped pins come back.", "Allow") {
                        ctx.startActivity(
                            Intent(
                                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                Uri.parse("package:${ctx.packageName}")
                            )
                        )
                    }
                }
            } else if (hasActiveReminder && !overlayOn) {
                item(key = "hint-overlay") {
                    Hint(
                        "Full-screen while unlocked",
                        "Allow Pinned to display over other apps so reminders take over your screen.",
                        "Allow",
                    ) {
                        ctx.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${ctx.packageName}")
                            )
                        )
                    }
                }
            } else if (hasActiveReminder && !fullScreenOn && Build.VERSION.SDK_INT >= 34) {
                item(key = "hint-fullscreen") {
                    Hint(
                        "Full-screen on lock screen",
                        "Allow full-screen notifications so reminders wake your screen.",
                        "Allow",
                    ) {
                        ctx.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                                Uri.parse("package:${ctx.packageName}")
                            )
                        )
                    }
                }
            } else if (hasActiveReminder && !exactAlarmsOn && Build.VERSION.SDK_INT >= 31) {
                item(key = "hint-exact") {
                    Hint(
                        "Exact reminder timing",
                        "Allow exact alarms so 5–10 min timers fire right on time.",
                        "Allow",
                    ) {
                        ctx.startActivity(
                            Intent(
                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                Uri.parse("package:${ctx.packageName}")
                            )
                        )
                    }
                }
            }

            item(key = "filters") {
                BoardTabs(timedOnly, timedPins.size, { timedOnly = it }, { historyOpen = true })
            }
            if (filtered.isEmpty()) {
                item(key = "empty") { EmptyState(query.isNotBlank(), timedOnly) }
            }

            items(filtered, key = { it.id }) { pin ->
                val dragging = pin.id == draggingId
                val lift by animateFloatAsState(if (dragging) 1f else 0f, label = "lift")
                PinRow(
                    pin = pin,
                    now = nowTick,
                    hairline = hairline,
                    dragging = dragging,
                    modifier = Modifier
                        .zIndex(if (dragging) 1f else 0f)
                        .then(if (dragging) Modifier else Modifier.animateItem())
                        .graphicsLayer {
                            translationY = if (dragging) dragOffset else 0f
                            scaleX = 1f + 0.03f * lift
                            scaleY = 1f + 0.03f * lift
                            shadowElevation = 12.dp.toPx() * lift
                            shape = RoundedCornerShape(22.dp)
                        }
                        .pointerInput(pin.id, timedOnly, searching) {
                            if (timedOnly || searching) return@pointerInput
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    draggingId = pin.id
                                    dragOffset = 0f
                                },
                                onDrag = { change, amount ->
                                    change.consume()
                                    dragBy(amount.y)
                                },
                                onDragEnd = { endDrag() },
                                onDragCancel = { endDrag() },
                            )
                        },
                    checked = pin.id in completing,
                    onRequestDone = { confirming = pin },
                    onReminderClick = { quickTimerPin = pin },
                    onClick = { editing = pin; draftPrefill = null; composerOpen = true },
                )
            }
        }
    }

    Composer(
        visible = composerOpen,
        initial = editing,
        draft = draftPrefill,
        hairline = hairline,
        onDismiss = { composerOpen = false; draftPrefill = null },
        onSave = { title, note, remindAt ->
            save(title, note, remindAt)
            composerOpen = false
            draftPrefill = null
        },
        onRequestDone = { confirming = editing; composerOpen = false; draftPrefill = null },
    )

    quickTimerPin?.let { pin ->
        QuickReminderDialog(
            pin = pin,
            onUpdate = { target ->
                updatePinReminder(pin, target)
                quickTimerPin = null
            },
            onDismiss = { quickTimerPin = null },
        )
    }

    confirming?.let { pin ->
        ConfirmDone(
            pin = pin,
            onConfirm = { confirming = null; complete(pin) },
            onDismiss = { confirming = null },
        )
    }

    if (appearanceOpen) {
        AppearanceDialog(theme, onPick = onTheme, onDismiss = { appearanceOpen = false })
    }

    AnimatedVisibility(
        historyOpen,
        enter = slideInHorizontally { it } + fadeIn(),
        exit = slideOutHorizontally { it } + fadeOut(),
    ) {
        BackHandler { historyOpen = false }
        HistoryScreen(
            history = history,
            hairline = hairline,
            onBack = { historyOpen = false },
            onRestore = { restore(it) },
        )
    }
}

@Composable
private fun AppearanceDialog(current: ThemeMode, onPick: (ThemeMode) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Appearance") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                ThemeMode.entries.forEach { mode ->
                    val selected = mode == current
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                            )
                            .clickable { onPick(mode) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ThemeSwatch(mode)
                        Spacer(Modifier.size(14.dp))
                        Text(
                            mode.label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        if (selected) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    )
}

/** Small circle previewing a theme; System is drawn half light, half dark. */
@Composable
private fun ThemeSwatch(mode: ThemeMode) {
    val light = Paper
    val dark = Charcoal
    Box(
        Modifier
            .size(28.dp)
            .clip(CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .background(
                when (mode) {
                    ThemeMode.Light -> SolidColor(light)
                    ThemeMode.Dark -> SolidColor(dark)
                    ThemeMode.Amoled -> SolidColor(Color.Black)
                    ThemeMode.System -> Brush.horizontalGradient(
                        0f to light, 0.5f to light, 0.5f to dark, 1f to dark
                    )
                }
            )
    )
}

@Composable
private fun HistoryScreen(
    history: List<Done>,
    hairline: Color,
    onBack: () -> Unit,
    onRestore: (Done) -> Unit,
) {
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    fun closeSearch() {
        searching = false
        query = ""
    }
    BackHandler(searching) { closeSearch() }
    val matches = history.filter { it.pin.matches(query) }
    val today = startOfDay(0)
    val yesterday = startOfDay(1)
    val thisWeek = startOfDay(6)
    val todayItems = matches.filter { it.doneAt >= today }
    val yesterdayItems = matches.filter { it.doneAt in yesterday until today }
    val weekItems = matches.filter { it.doneAt in thisWeek until yesterday }
    val earlierItems = matches.filter { it.doneAt < thisWeek }
    val bottomSafe = bottomSafePadding()

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        LazyColumn(Modifier.imePadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
                bottom = bottomSafe + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "top") {
                if (searching) {
                    PinSearch(query, { query = it }, ::closeSearch)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-8).dp)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        Column(Modifier.weight(1f)) {
                            Text("History", style = MaterialTheme.typography.headlineMedium)
                            Text("Completed in the last 60 days",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { searching = true }) {
                            Icon(Icons.Rounded.Search, "Search history")
                        }
                    }
                }
            }
            if (query.isNotBlank() && matches.isEmpty()) {
                item(key = "no-matches") { EmptyState(true, false) }
            }
            if (history.isEmpty()) {
                item(key = "empty") {
                    Column(
                        Modifier.fillMaxWidth().padding(top = 80.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.size(88.dp).clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_clock),
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                        Text("No history yet", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Pins you complete are kept here\nfor 60 days.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            listOf(
                "Today" to todayItems,
                "Yesterday" to yesterdayItems,
                "This week" to weekItems,
                "Earlier" to earlierItems,
            ).forEach { (label, items) ->
                if (items.isNotEmpty()) {
                    item(key = "label-$label") {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 4.dp, top = 10.dp, bottom = 2.dp).animateItem(),
                        )
                    }
                    items(items, key = { "done-${it.pin.id}-${it.doneAt}" }) { item ->
                        DoneRow(item, hairline, showDate = item.doneAt < yesterday, Modifier.animateItem()) {
                            onRestore(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoneRow(
    item: Done,
    hairline: Color,
    showDate: Boolean,
    modifier: Modifier,
    onRestore: () -> Unit,
) {
    val ctx = LocalContext.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, hairline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 6.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.pin.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.pin.note.isNotBlank()) {
                    Text(
                        item.pin.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(6.dp))
                val timeStr = DateFormat.getTimeFormat(ctx).format(Date(item.doneAt))
                val timestamp = if (showDate) {
                    val dateStr = DateUtils.formatDateTime(
                        ctx,
                        item.doneAt,
                        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH,
                    )
                    "$dateStr · $timeStr"
                } else {
                    "Completed at $timeStr"
                }
                Text(
                    timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onRestore) {
                Text("Restore")
            }
        }
    }
}

@Composable
private fun Hint(title: String, body: String, action: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(body, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.size(12.dp))
            Text(action, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun Pin.matches(query: String): Boolean {
    val term = query.trim()
    return term.isEmpty() || title.contains(term, ignoreCase = true) || note.contains(term, ignoreCase = true)
}

@Composable
private fun EmptyState(noMatch: Boolean, timed: Boolean) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 52.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (timed) {
            Icon(painterResource(R.drawable.ic_bell), null, Modifier.size(34.dp),
                tint = MaterialTheme.colorScheme.primary)
        } else {
            PinnedLogo(Modifier.size(48.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            when {
                noMatch -> "No matching pins"
                timed -> "No timed pins"
                else -> "Nothing pinned yet"
            },
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            when {
                noMatch -> "Try another title or note."
                timed -> "Tap the bell on a pin to set a reminder."
                else -> "Create a pin to keep it in your notifications until you’re done."
            },
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Human-friendly relative timestamp that avoids awkward "0 minutes ago". */
internal fun formatPinnedAgo(created: Long, now: Long): String {
    val diffMs = (now - created).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    val hours = mins / 60L
    return when {
        mins < 1L -> "Just now"
        mins < 60L -> "${mins}m ago"
        hours < 24L -> "${hours}h ago"
        created >= startOfDay(1) -> "Yesterday"
        else -> DateUtils.getRelativeTimeSpanString(
            created, now, DateUtils.DAY_IN_MILLIS, DateUtils.FORMAT_ABBREV_MONTH
        ).toString()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PinRow(
    pin: Pin,
    now: Long,
    hairline: Color,
    modifier: Modifier,
    dragging: Boolean,
    checked: Boolean,
    onRequestDone: () -> Unit,
    onReminderClick: () -> Unit,
    onClick: () -> Unit,
) {
    val ctx = LocalContext.current
    // A full swipe only asks for confirmation; the card always springs back.
    val swipe = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it != SwipeToDismissBoxValue.Settled) onRequestDone()
            false
        },
        positionalThreshold = { width -> width * 0.55f },
    )
    val shape = RoundedCornerShape(22.dp)
    val borderColor by animateColorAsState(
        targetValue = if (dragging) MaterialTheme.colorScheme.primary else hairline,
        label = "cardBorder",
    )

    SwipeToDismissBox(
        state = swipe,
        modifier = modifier,
        enableDismissFromStartToEnd = !dragging,
        enableDismissFromEndToStart = !dragging,
        backgroundContent = {
            Box(
                Modifier.fillMaxSize().clip(shape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 24.dp),
                contentAlignment = if (swipe.dismissDirection == SwipeToDismissBoxValue.EndToStart)
                    Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        },
    ) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(if (dragging) 1.5.dp else 1.dp, borderColor),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.padding(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                CheckCircle(checked, pin.title) { if (!checked) onRequestDone() }
                val target = pin.remindAt?.takeIf { it > now }
                Column(Modifier.weight(1f).padding(start = 4.dp, top = 11.dp, bottom = 7.dp)) {
                    Text(
                        pin.title, style = MaterialTheme.typography.titleMedium,
                        maxLines = 4, overflow = TextOverflow.Ellipsis,
                        textDecoration = if (checked) TextDecoration.LineThrough else null,
                    )
                    if (pin.note.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            pin.note, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    if (target == null) {
                        Text(formatPinnedAgo(pin.created, now), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Row(
                            Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable(onClickLabel = "Edit reminder", onClick = onReminderClick)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(painterResource(R.drawable.ic_clock), null, Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(Reminders.formatBadge(ctx, target, now),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
                IconButton(onClick = onReminderClick) {
                    val active = target != null
                    Icon(painterResource(R.drawable.ic_bell),
                        if (active) "Edit reminder" else "Set reminder",
                        modifier = Modifier.size(21.dp),
                        tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}

@Composable
private fun CheckCircle(checked: Boolean, title: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (checked) colors.secondary else Color.Transparent, label = "fill")
    val ring by animateColorAsState(if (checked) colors.secondary else colors.outline, label = "ring")
    IconButton(onClick = onClick, modifier = Modifier.semantics { contentDescription = "Mark $title done" }) {
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(fill).border(2.dp, ring, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(checked, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                Icon(Icons.Rounded.Check, null, tint = colors.onSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

private sealed interface ReminderOption {
    data object Off : ReminderOption
    data class InDuration(val totalSeconds: Long, val isCustom: Boolean = false) : ReminderOption
    data class AtTime(val millis: Long) : ReminderOption
}

/**
 * Bottom panel that rides on top of the keyboard. It lives in the activity window (not a
 * separate sheet window), so the panel and keyboard slide up together in one motion.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Composer(
    visible: Boolean,
    initial: Pin?,
    draft: LaunchDraft?,
    hairline: Color,
    onDismiss: () -> Unit,
    onSave: (String, String, Long?) -> Unit,
    onRequestDone: () -> Unit,
) {
    val ctx = LocalContext.current
    val focusManager = LocalFocusManager.current
    fun close(action: () -> Unit) {
        focusManager.clearFocus()
        action()
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { close(onDismiss) }
            )
        }
        AnimatedVisibility(
            visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it / 4 } + fadeIn(),
            exit = slideOutVertically { it / 4 } + fadeOut(),
        ) {
            BackHandler { close(onDismiss) }

            // Start with the cursor after the existing text when editing or sharing into Pinned.
            var title by remember(initial?.id, draft?.token) {
                mutableStateOf(endOf(initial?.title ?: draft?.title ?: ""))
            }
            var note by remember(initial?.id, draft?.token) {
                mutableStateOf(endOf(initial?.note ?: draft?.note ?: ""))
            }
            var reminder by remember(initial?.id, draft?.token) {
                val existing = initial?.remindAt?.takeIf { it > System.currentTimeMillis() }
                mutableStateOf<ReminderOption>(
                    if (existing != null) ReminderOption.AtTime(existing) else ReminderOption.Off
                )
            }
            var pickingTime by remember { mutableStateOf(false) }
            var pickingDuration by remember { mutableStateOf(false) }

            val titleFocus = remember { FocusRequester() }
            val noteFocus = remember { FocusRequester() }
            // Focus on the very first frame so the keyboard opens together with the panel.
            LaunchedEffect(Unit) { titleFocus.requestFocus() }

            // Drag the panel down to close it; a short drag springs back.
            val scope = rememberCoroutineScope()
            val dragY = remember { Animatable(0f) }
            val closeDistance = with(LocalDensity.current) { 110.dp.toPx() }

            fun resolveReminder(): Long? = when (val r = reminder) {
                ReminderOption.Off -> null
                is ReminderOption.InDuration -> System.currentTimeMillis() + r.totalSeconds * 1_000L
                is ReminderOption.AtTime -> r.millis.takeIf { it > System.currentTimeMillis() }
            }

            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .offset { IntOffset(0, dragY.value.roundToInt()) }
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            scope.launch { dragY.snapTo((dragY.value + delta).coerceAtLeast(0f)) }
                        },
                        onDragStopped = { velocity ->
                            if (dragY.value > closeDistance || velocity > 1800f) {
                                close(onDismiss)
                            } else {
                                dragY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                            }
                        },
                    ),
            ) {
                Column(
                    Modifier
                        .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                        .verticalScroll(rememberScrollState())
                        .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 24.dp)
                ) {
                    Box(
                        Modifier.align(Alignment.CenterHorizontally)
                            .size(width = 40.dp, height = 5.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PinnedLogo(Modifier.size(26.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (initial == null) "New pin" else "Edit pin",
                            style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { close(onDismiss) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Field(
                        value = title,
                        onChange = { title = it },
                        placeholder = "What do you want to pin?",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.focusRequester(titleFocus),
                        imeAction = ImeAction.Next,
                        onImeAction = { noteFocus.requestFocus() },
                    )
                    Spacer(Modifier.height(10.dp))
                    Field(
                        value = note,
                        onChange = { note = it },
                        placeholder = "Add a note",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.focusRequester(noteFocus),
                    )
                    Spacer(Modifier.height(20.dp))
                    androidx.compose.material3.HorizontalDivider(color = hairline)
                    Spacer(Modifier.height(8.dp))

                    // Full-screen reminder selector
                    Row(
                        Modifier.heightIn(min = 44.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_bell),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (reminder is ReminderOption.Off) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        )
                        val reminderLabel = when (val r = reminder) {
                            ReminderOption.Off -> "Full-screen reminder"
                            is ReminderOption.InDuration -> "Full-screen in ${Reminders.formatDuration(r.totalSeconds)}"
                            is ReminderOption.AtTime -> "Full-screen · ${Reminders.formatTarget(ctx, r.millis)}"
                        }
                        Text(
                            reminderLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (reminder is ReminderOption.Off) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.weight(1f),
                        )
                        if (reminder !is ReminderOption.Off) {
                            IconButton(onClick = { reminder = ReminderOption.Off }) {
                                Icon(Icons.Rounded.Close, "Clear reminder", Modifier.size(19.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReminderChip(
                            label = "Off",
                            selected = reminder is ReminderOption.Off,
                            modifier = Modifier.weight(1f),
                            onClick = { reminder = ReminderOption.Off },
                        )
                        listOf(
                            5 * 60L to "5m",
                            10 * 60L to "10m",
                            15 * 60L to "15m",
                            30 * 60L to "30m",
                            60 * 60L to "1h",
                        ).forEach { (secs, label) ->
                            val current = reminder as? ReminderOption.InDuration
                            val selected = current != null && !current.isCustom && current.totalSeconds == secs
                            ReminderChip(
                                label = label,
                                selected = selected,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    reminder = if (selected) ReminderOption.Off else ReminderOption.InDuration(secs)
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val atTime = reminder as? ReminderOption.AtTime
                        val customDur = (reminder as? ReminderOption.InDuration)?.takeIf { it.isCustom }
                        ReminderActionPill(
                            iconRes = R.drawable.ic_clock,
                            label = if (atTime != null) Reminders.formatTarget(ctx, atTime.millis) else "At time",
                            selected = atTime != null,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                focusManager.clearFocus()
                                pickingTime = true
                            },
                        )
                        ReminderActionPill(
                            iconRes = R.drawable.ic_timer,
                            label = if (customDur != null) "In ${Reminders.formatDuration(customDur.totalSeconds)}" else "Custom timer",
                            selected = customDur != null,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                focusManager.clearFocus()
                                pickingDuration = true
                            },
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (initial != null) {
                            TextButton(onClick = { close(onRequestDone) }) { Text("Mark done") }
                        }
                        Button(
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                            onClick = { close { onSave(title.text.trim(), note.text.trim(), resolveReminder()) } },
                            enabled = title.text.isNotBlank(),
                            shape = CircleShape,
                        ) {
                            Text(if (initial == null) "Pin it" else "Save changes",
                                style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            if (pickingTime) {
                SelectTimeDialog(
                    initialMillis = (reminder as? ReminderOption.AtTime)?.millis,
                    onDismiss = { pickingTime = false },
                    onConfirm = { millis ->
                        reminder = ReminderOption.AtTime(millis)
                        pickingTime = false
                    },
                )
            }

            if (pickingDuration) {
                CustomTimerDialog(
                    initialSeconds = (reminder as? ReminderOption.InDuration)?.totalSeconds ?: 0L,
                    onDismiss = { pickingDuration = false },
                    onConfirm = { totalSecs ->
                        reminder = ReminderOption.InDuration(totalSecs, isCustom = true)
                        pickingDuration = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ReminderActionPill(
    iconRes: Int,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Spacer(Modifier.size(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Google Clock–style time dialog: Hours -> Minutes radial dial with keyboard toggle. */
@Composable
internal fun SelectTimeDialog(
    initialMillis: Long?,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        SelectTimeCard(initialMillis = initialMillis, onDismiss = onDismiss, onConfirm = onConfirm)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SelectTimeCard(
    initialMillis: Long?,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    val ctx = LocalContext.current
    val initCal = remember(initialMillis) {
        Calendar.getInstance().apply {
            if (initialMillis != null) timeInMillis = initialMillis else add(Calendar.MINUTE, 10)
        }
    }
    val pickerState = rememberTimePickerState(
        initialHour = initCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = initCal.get(Calendar.MINUTE),
        is24Hour = DateFormat.is24HourFormat(ctx),
    )
    var useKeyboard by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                if (useKeyboard) "Enter time" else "Select time",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            )
            if (useKeyboard) {
                TimeInput(state = pickerState)
            } else {
                TimePicker(state = pickerState)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { useKeyboard = !useKeyboard }) {
                    Icon(
                        painterResource(if (useKeyboard) R.drawable.ic_clock else R.drawable.ic_keyboard),
                        contentDescription = if (useKeyboard) "Switch to clock dial" else "Switch to keyboard input",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Cancel") }
                TextButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, pickerState.hour)
                            set(Calendar.MINUTE, pickerState.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                            if (timeInMillis <= System.currentTimeMillis()) {
                                add(Calendar.DAY_OF_YEAR, 1)
                            }
                        }
                        onConfirm(cal.timeInMillis)
                    }
                ) { Text("OK") }
            }
        }
    }
}

/** Google Clock–style timer numpad for custom durations down to the second (e.g. 5m 15s). */
@Composable
internal fun CustomTimerDialog(
    initialSeconds: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        CustomTimerCard(initialSeconds = initialSeconds, onDismiss = onDismiss, onConfirm = onConfirm)
    }
}

@Composable
internal fun CustomTimerCard(
    initialSeconds: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var digits by remember {
        val init = if (initialSeconds > 0L) {
            val h = (initialSeconds / 3600).coerceAtMost(99)
            val m = (initialSeconds % 3600) / 60
            val s = initialSeconds % 60
            "%02d%02d%02d".format(h, m, s).trimStart('0')
        } else ""
        mutableStateOf(init)
    }

    val padded = digits.padStart(6, '0')
    val hours = padded.substring(0, 2).toLong()
    val minutes = padded.substring(2, 4).toLong()
    val seconds = padded.substring(4, 6).toLong()
    val totalSeconds = hours * 3600 + minutes * 60 + seconds

    fun append(d: String) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val next = (digits + d).trimStart('0')
        if (next.length <= 6) digits = next
    }

    fun backspace() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (digits.isNotEmpty()) digits = digits.dropLast(1)
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Custom timer",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))

            // Readout: 00h  05m  15s
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                DurationUnit(padded.substring(0, 2), "h", active = digits.length > 4)
                DurationUnit(padded.substring(2, 4), "m", active = digits.length > 2)
                DurationUnit(padded.substring(4, 6), "s", active = digits.isNotEmpty())
            }

            Spacer(Modifier.height(20.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("00", "0", "⌫"),
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        row.forEach { key ->
                            val isBack = key == "⌫"
                            Surface(
                                shape = CircleShape,
                                color = if (isBack) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (isBack) backspace() else append(key)
                                    },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        key,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isBack) {
                                            MaterialTheme.colorScheme.onSecondaryContainer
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

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.size(4.dp))
                Button(
                    onClick = { onConfirm(totalSeconds) },
                    enabled = totalSeconds > 0L,
                    shape = RoundedCornerShape(14.dp),
                ) { Text("Set") }
            }
        }
    }
}

@Composable
private fun DurationUnit(value: String, unit: String, active: Boolean) {
    val color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            value,
            fontSize = 36.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
        )
        Text(
            unit,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            modifier = Modifier.padding(start = 2.dp, bottom = 5.dp),
        )
    }
}

@Composable
private fun ReminderChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 1,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp),
        )
    }
}

@Composable
private fun QuickReminderDialog(
    pin: Pin,
    onUpdate: (Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    var pickingTime by remember { mutableStateOf(false) }
    var pickingDuration by remember { mutableStateOf(false) }

    if (pickingTime) {
        SelectTimeDialog(
            initialMillis = pin.remindAt?.takeIf { it > System.currentTimeMillis() },
            onDismiss = { pickingTime = false },
            onConfirm = { onUpdate(it) },
        )
        return
    }
    if (pickingDuration) {
        CustomTimerDialog(
            initialSeconds = 0L,
            onDismiss = { pickingDuration = false },
            onConfirm = { secs -> onUpdate(System.currentTimeMillis() + secs * 1_000L) },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (pin.remindAt == null) "Set reminder" else "Change reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    pin.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                pin.remindAt?.let {
                    Text("Scheduled for ${Reminders.formatTarget(ctx, it)}",
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(5 to "5m", 10 to "10m", 15 to "15m", 30 to "30m").forEach { (mins, label) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onUpdate(System.currentTimeMillis() + mins * 60_000L) },
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 10.dp),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReminderActionPill(
                        iconRes = R.drawable.ic_clock,
                        label = "At time",
                        selected = false,
                        modifier = Modifier.weight(1f),
                        onClick = { pickingTime = true },
                    )
                    ReminderActionPill(
                        iconRes = R.drawable.ic_timer,
                        label = "Custom",
                        selected = false,
                        modifier = Modifier.weight(1f),
                        onClick = { pickingDuration = true },
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = {
            if (pin.remindAt != null) {
                TextButton(onClick = { onUpdate(null) }) { Text("Turn off") }
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    )
}

@Composable
private fun ConfirmDone(pin: Pin, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Check, contentDescription = null) },
        title = { Text("Mark as done?") },
        text = {
            Text(
                "“${pin.title}” will be unpinned from your notifications.",
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(onClick = onConfirm, shape = RoundedCornerShape(14.dp)) { Text("Done") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    )
}

private fun endOf(text: String) = TextFieldValue(text, TextRange(text.length))

@Composable
private fun Field(
    value: TextFieldValue,
    onChange: (TextFieldValue) -> Unit,
    placeholder: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: (() -> Unit)? = null,
) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        maxLines = if (imeAction == ImeAction.Next) 3 else 5,
        textStyle = style.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction?.invoke() },
            onDone = { onImeAction?.invoke() },
        ),
        decorationBox = { inner ->
            Box {
                if (value.text.isEmpty()) {
                    Text(
                        placeholder,
                        style = style,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                inner()
            }
        },
    )
}
