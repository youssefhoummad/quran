package com.yousef.quran

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.content.pm.PackageManager
import android.widget.Toast
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.view.WindowCompat
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.window.DialogWindowProvider
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlin.math.abs
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Density

internal class Palette(
    val bg: Color, val surface: Color, val surfaceHigh: Color, val divider: Color,
    val ink: Color, val strong: Color, val muted: Color,
    val accent: Color, val onAccent: Color, val gold: Color,
    val ornament: Color, val ornamentText: Color,
    val favBadge: Color, val onFavBadge: Color, val surahBadge: Color, val onSurahBadge: Color,
    val ruler: Color, val rulerTick: Color,
    // Green of the reading-tracking sheet: microphone and start button.
    val go: Color, val onGo: Color,
    // Brown of the "ابدأ الآن" buttons, with white text and icon.
    val brown: Color, val onBrown: Color,
    // Bottom bar (hizb, page, surah): its own tone, a thin top line, the muted item text and the selected pill.
    val bottomBar: Color, val bottomBarLine: Color, val barMuted: Color, val barIndicator: Color,
    // Review marks: an unclear word (gray) and a word heard wrong (red).
    val unsure: Color, val wrong: Color,
)

// Light values are the original colors of the app, except the bottom bar, which is a darker warm tone so it stands off the page.

internal val LightPalette = Palette(
    bg = Color(0xFFFDFBF7), surface = Color(0xFFFDFBF7), surfaceHigh = Color(0xFFF1ECE1), divider = Color(0xFFE3D7C4),
    ink = Color(0xFF2E2A24), strong = Color(0xFF0B0905), muted = Color(0xFFADA9A1),
    accent = Color(0xFF81592A), onAccent = Color(0xFFFDFBF7), gold = Color(0xFFA38158),
    ornament = Color(0xFFA38158), ornamentText = Color(0xFF81592A),
    favBadge = Color(0xFFEDCFAA), onFavBadge = Color(0xFF2E2A24), surahBadge = Color(0xFFC7A880), onSurahBadge = Color(0xFF2E2A24),
    ruler = Color(0xFFAAD2AC), rulerTick = Color(0xFF829B81),
    go = Color(0xFF2E8B4E), onGo = Color(0xFFFFFFFF),
    brown = Color(0xFF7A4F26), onBrown = Color(0xFFFFFFFF),
    bottomBar = Color(0xFFF0E9DC), bottomBarLine = Color(0xFFE3D7C4), barMuted = Color(0xFF6E685E), barIndicator = Color(0xFFFDFBF7),
    unsure = Color(0xFF8E8E8E), wrong = Color(0xFFC62828),
)

// Dark values are sampled from the reference screenshot.
private val DarkPalette = Palette(
    bg = Color(0xFF1D1C1B), surface = Color(0xFF363233), surfaceHigh = Color(0xFF4B423D), divider = Color(0xFF242424),
    ink = Color(0xFFF9F9F9), strong = Color(0xFFF9F9F9), muted = Color(0xFFC3B3A8),
    accent = Color(0xFFBFA289), onAccent = Color(0xFF1D1C1B), gold = Color(0xFFBFA289),
    ornament = Color(0xFF8A7558), ornamentText = Color(0xFFA08C73),
    favBadge = Color(0xFFE0C9A6), onFavBadge = Color(0xFF1D1C1B), surahBadge = Color(0xFF665B52), onSurahBadge = Color(0xFFF9F9F9),
    ruler = Color(0xFF4B423D), rulerTick = Color(0xFFBFA289),
    go = Color(0xFF5CBE85), onGo = Color(0xFF102015),
    brown = Color(0xFF7D5A36), onBrown = Color(0xFFFFFFFF),
    bottomBar = Color(0xFF363233), bottomBarLine = Color(0xFF4B423D), barMuted = Color(0xFFC3B3A8), barIndicator = Color(0xFF4B423D),
    unsure = Color(0xFF9A9A9A), wrong = Color(0xFFEF5350),
)

private val LocalPalette = staticCompositionLocalOf { LightPalette }

// Corner radius shared by the reader windows (surah, settings) and the 3-dots menu.
private val WindowCorner = 34.dp

// The dim behind an open window: the same weight the dialog windows had, so a window reads the same either way.
private val ScrimColor = Color(0x99000000)

// One height for the three pickers, the tallest of them, so the sheet does not change size when she switches.
private const val PICKER_SHEET_HEIGHT = 0.78f
/** How long a tab-tap cross-slide lasts, in milliseconds, on the app's own frame clock. */
private const val SLIDE_MS = 240L
/** Real-time ceiling for the same slide: past this the motion lands rather than stretching on a slow device. */
private const val SLIDE_MAX_MS = 420L

private const val THEME_SYSTEM = "system"
private const val THEME_LIGHT = "light"
private const val THEME_DARK = "dark"
private const val THEME_KEY = "theme_mode"
private const val TEXT_SIZE_KEY = "text_size"
// Reading direction: "horizontal" turns pages one at a time (the default), "vertical" scrolls the pages as one list.
private const val SCROLL_KEY = "scroll_mode"
private const val SCROLL_HORIZONTAL = "horizontal"
private const val SCROLL_VERTICAL = "vertical"
private const val DEFAULT_TEXT_SIZE = 25
private val TEXT_SIZE_OPTIONS = listOf("صغير" to 20, "متوسط" to 25, "كبير" to 27)
// Gaps between words, and the spaces around the ayah markers and between ayat, are drawn at this fraction of the text size,
// so lines hold more words and justify refills them. Chosen with the layout simulation (604 pages, 355dp, Warsh font).

private const val WORD_SPACE_RATIO = 0.10f
internal const val FAVORITES_PREFS = "quran_settings"
// Set once, when she closes the surah window's hint card. Nothing clears it but clearing the app's data.
internal const val HINT_CARD_SEEN = "surah_hint_card_seen"
private const val FAVORITES_KEY = "favorite_surahs"
private const val PAGE_BOOKMARKS_KEY = "bookmarked_pages"
// The one hizb marked with the reference mark (0 = none). Saved as a single number.
private const val HIZB_BOOKMARK_KEY = "bookmark_hizb"
private const val LAST_PAGE_KEY = "last_page"
private const val LAST_SURAH_KEY = "last_surah"
private const val LAST_AYAH_KEY = "last_ayah"
private const val LAST_HIZB_KEY = "last_hizb"
private const val LAST_MODE_KEY = "last_mode"
private const val MISTAKE_ALERT_KEY = "mistake_alert"
// Start-point seek: this many turns may pass without a convincing start before the review anchors at the start ayah.
private const val MEMO_SEEK_MAX_ATTEMPTS = 3
private const val STRICTNESS_KEY = "match_strictness"
private const val STOP_AT_ERROR_KEY = "stop_at_error"
// Shown when stop-at-error stops at a word that was judged wrong.
// The shortest gap between two mistake alerts, so one moment of a flapping partial result never buzzes twice.
private const val ALERT_MIN_GAP_MS = 600L
private const val WRONG_WORD_NOTE = "خطأ في الكلمة، أعد قراءتها"
private const val OFF_SCRIPT_NOTE = "تنبيه: هذه ليست الآية المطلوبة. أعد القراءة من الموضع."
// Reading tracking: the underline moves one word at a time, this many milliseconds apart.
private const val READING_STEP_MS = 80L

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge-to-edge: the app's background fills behind the status bar and the navigation bar.
        // Bar icons follow the app's own theme setting (saved in preferences), not only the system setting.
        val transparent = android.graphics.Color.TRANSPARENT
        // The system navigation bar takes the app background of the theme, the same as the strip under the in-app bottom bar.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(transparent, transparent) { res -> appDarkMode(this, res) },
            navigationBarStyle = SystemBarStyle.auto(LightPalette.bg.toArgb(), DarkPalette.bg.toArgb()) { res -> appDarkMode(this, res) })
        window.isNavigationBarContrastEnforced = false
    setContent { QuranApp() }
}
}

// The app's dark state: the saved theme setting, and for "system" the device's night mode.
private fun appDarkMode(context: Context, resources: Resources): Boolean = when (loadThemeMode(context)) {
    THEME_DARK -> true
    THEME_LIGHT -> false
    else -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}

// True when the app is in dark mode. Provided by QuranApp, read by dialogs and bottom sheets.
private val LocalDark = compositionLocalOf { false }

// Dialogs and bottom sheets run in their own window: transparent bars and the app's icon colours,
// so no mismatched system bar shows over them. The dim behind them is not changed here.
@Composable
private fun DialogSystemBars() {
    val dark = LocalDark.current
    val view = LocalView.current
    SideEffect {
        val provider = (view as? DialogWindowProvider) ?: (view.parent as? DialogWindowProvider)
        provider?.window?.let { window ->
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            window.isNavigationBarContrastEnforced = false
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
}

@Composable
private fun QuranApp() {
    val context = LocalContext.current
    val view = LocalView.current
    // Theme and text size are kept across rotation (rememberSaveable) and saved to preferences.
    var themeMode by rememberSaveable { mutableStateOf(loadThemeMode(context)) }
    var textSize by rememberSaveable { mutableStateOf(loadTextSize(context)) }
    val dark = when (themeMode) {
        THEME_DARK -> true
        THEME_LIGHT -> false
        else -> isSystemInDarkTheme()
    }
    val pal = if (dark) DarkPalette else LightPalette
    val scheme = if (dark) {
        darkColorScheme(primary = pal.accent, onPrimary = pal.onAccent, secondary = pal.gold, background = pal.bg,
            surface = pal.surface, onSurface = pal.ink)
    } else {
        lightColorScheme(primary = pal.accent, onPrimary = pal.onAccent, secondary = pal.gold, background = pal.bg,
            surface = pal.surface, onSurface = pal.ink)
    }
    SideEffect {
        (view.context as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
            window.isNavigationBarContrastEnforced = false
            // The system navigation bar area takes the bottom bar's own tone, so the beige runs to the very bottom
            // edge instead of a grey band under it (her report). The icons stay dark on the light theme.
            // The navigation bar takes the bar's own tone so the strip below the bar continues it. (Android 15 ignores
            // this once the app targets 36; the app's own spacer under the bar is what carries the tone there, and the
            // edge-to-edge change that would remove the system scrim is not in this build - see the report.)
            window.navigationBarColor = pal.bottomBar.toArgb()
        }
    }
    CompositionLocalProvider(LocalPalette provides pal, LocalDark provides dark, LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = scheme) {
            ReaderScreen(
                themeMode = themeMode,
                onThemeMode = { themeMode = it; saveThemeMode(context, it) },
                textSize = textSize,
                onTextSize = { textSize = it; saveTextSize(context, it) },
            )
            // A crash from the last run is kept on the phone (see CrashLog.kt). Show it once, so it can be copied and sent.
            var crashLog by remember { mutableStateOf(CrashLog.read(context)) }
            crashLog?.let { log ->
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("حصل خطأ في المرة السابقة") },
                    text = {
                        Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                            Text(log, fontSize = 11.sp, lineHeight = 15.sp, color = pal.ink, textAlign = TextAlign.Start)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("crash", log))
                            Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
                        }) { Text("نسخ") }
                    },
                    dismissButton = {
                        TextButton(onClick = { CrashLog.clear(context); crashLog = null }) { Text("إغلاق") }
                    })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderScreen(themeMode: String, onThemeMode: (String) -> Unit, textSize: Int, onTextSize: (Int) -> Unit) {
    val context = LocalContext.current
    val pal = LocalPalette.current
    // rememberSaveable keeps the open menu and settings screen across rotation.
    var menuExpanded by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    // The printed mushaf pages (the 15 build): the KFGQPC page-glyph fonts, drawn on the page's own grid.
    var showPrintedPages by rememberSaveable { mutableStateOf(false) }
    var showDataSource by rememberSaveable { mutableStateOf(false) }
    var showAudioNote by rememberSaveable { mutableStateOf(false) }
    var speechPackNote by rememberSaveable { mutableStateOf("") }
    var showGlossSource by rememberSaveable { mutableStateOf(false) }
    var ayahs by remember { mutableStateOf(emptyList<Ayah>()) }
    var font by remember { mutableStateOf<FontFamily?>(null) }
    var error by remember { mutableStateOf("") }
    var retry by remember { mutableIntStateOf(0) }
    // rememberSaveable keeps the user's place, open dialog and filters across rotation.
    var query by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    // Tapping the search icon asks for focus and the keyboard once; a plain remember keeps this from repeating after rotation.
    val searchFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var searchFocusPending by remember { mutableStateOf(false) }
    LaunchedEffect(searchFocusPending) {
        if (searchFocusPending) {
            // Short wait so the search field is attached to the screen before focus is requested.
            delay(120)
            runCatching { searchFocus.requestFocus() }
            keyboard?.show()
            searchFocusPending = false
        }
    }
    // Full-Quran search: the result of the last search, and the ayah opened from it (highlighted on its page).
    var searchOutcome by remember { mutableStateOf<QuranSearch.Outcome?>(null) }
    var highlightAyah by rememberSaveable { mutableStateOf("") }
    // Long press on a search result: the ayah whose neighbours are shown in a small window (null = closed).
    var peekAyah by remember { mutableStateOf<Ayah?>(null) }
    val searchActive = searchExpanded && query.isNotBlank()
    LaunchedEffect(query, searchExpanded, ayahs) {
        if (!searchExpanded || query.isBlank()) { searchOutcome = null; return@LaunchedEffect }
        // Short pause after the last key press, so the search does not run on every letter.
        delay(250)
        searchOutcome = withContext(Dispatchers.Default) { QuranSearch.search(ayahs, query) }
    }
    var favorites by remember { mutableStateOf(loadFavoriteSurahs(context)) }
    var pageBookmarks by remember { mutableStateOf(loadBookmarkedPages(context)) }
    var hizbBookmark by remember { mutableStateOf(loadBookmarkedHizb(context)) }
    var pagePickerTarget by rememberSaveable { mutableStateOf(1) }
    var favoriteOnly by rememberSaveable { mutableStateOf(false) }
    var surahSearch by rememberSaveable { mutableStateOf("") }
    // The surah window's hint card is dismissed for good: the flag lives in the app's settings, so it survives a restart
    // and nothing in the app clears it short of clearing the app's data.
    var showFavoriteHint by remember { mutableStateOf(!context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).getBoolean(HINT_CARD_SEEN, false)) }
    // The last read position is kept in preferences (her choice), so the app reopens where she stopped.
    val lastRead = remember { loadLastRead(context) }
    var mode by rememberSaveable { mutableStateOf(lastRead.mode) }
    var selectedSurah by rememberSaveable { mutableStateOf(lastRead.surah) }
    var selectedAyah by rememberSaveable { mutableStateOf(lastRead.ayah) }
    var selectedPage by rememberSaveable { mutableStateOf(lastRead.page) }
    // Sizes of the reading area, shared by both modes: the width sets the surah banner, the height the list's viewport.
    var listHeight by remember { mutableIntStateOf(0) }
    var pageWidthPx by remember { mutableIntStateOf(0) }
    // The mushaf's own pages, as printed. There is no re-cutting and nothing is measured at start-up: the reader shows the
    // page the mushaf has, with its own numbering, so text is on screen as soon as the text and the font are loaded.
    if (BuildConfig.DEBUG && PageLinesProbe.tReaderComposed == 0L) PageLinesProbe.tReaderComposed = android.os.SystemClock.elapsedRealtime()
    // The reader shows the mushaf's own pages, as printed. The fifteen-line cut is gone, so there is one page numbering.
    val mushafByPage = remember(ayahs) { ayahs.groupBy { it.page } }
    val pageTotal = 604
    val pagerState = rememberPagerState(initialPage = (selectedPage - 1).coerceIn(0, (pageTotal - 1).coerceAtLeast(0)), pageCount = { pageTotal })
    // Reading direction (Settings): horizontal pages, or one continuous vertical list of pages. Saved in the preferences.
    var scrollMode by remember { mutableStateOf(loadScrollMode(context)) }
    val vertical = scrollMode == SCROLL_VERTICAL
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (selectedPage - 1).coerceIn(0, pageTotal - 1))

    var selectedHizb by rememberSaveable { mutableStateOf(lastRead.hizb) }
    var hizbPickerTarget by rememberSaveable { mutableStateOf(1) }
    var chooser by rememberSaveable { mutableStateOf("") }
    // The tab-tap cross-slide lives up here, above the window layer, so a remount of the layer can never leave the
    // motion half-way: the state outlives the layer and settles it on the way in.
    val windowSwap = remember { WindowSwapState() }
    // Persist the last read position whenever it changes (only once the text is loaded, so defaults never overwrite it).
    LaunchedEffect(selectedPage, selectedSurah, selectedAyah, selectedHizb, mode, ayahs) {
        if (ayahs.isNotEmpty()) saveLastRead(context, LastRead(selectedPage, selectedSurah, selectedAyah, selectedHizb, mode))
    }
    // A long press on one word: that word's gloss (null = closed). A tap on the surah banner: that surah's themes (0 = closed).
    var wordGloss by remember { mutableStateOf<WordSpan?>(null) }
    // Harness hook: a word to open the explanation for, so a test can render the sheet of any word in the mushaf.
    LaunchedEffect(ayahs, WindowProbe.forcedGloss) {
        val f = WindowProbe.forcedGloss ?: return@LaunchedEffect
        val ayah = ayahs.firstOrNull { it.surah == f[0] && it.number == f[1] } ?: return@LaunchedEffect
        wordGloss = wordSpans(ayah).getOrNull(f[2])
    }
    var surahInfoFor by remember { mutableStateOf(0) }
    // Nothing of the word-gloss or surah-theme files is read at startup any more: they are read the first time
    // she uses a gesture, and this line for the source sheet is built only when that sheet is open.
    var extrasStatus by remember { mutableStateOf("") }
    LaunchedEffect(showAudioNote) {
        if (showAudioNote && extrasStatus.isBlank()) launch(Dispatchers.IO) { extrasStatus = LocalExtras.status(context) }
    }
    // A spinner that never ends is the worst answer: if the text has not arrived in twenty seconds, say so and offer a retry.
    var slowLoad by remember { mutableStateOf(false) }
    LaunchedEffect(ayahs, retry) {
        if (ayahs.isNotEmpty()) { slowLoad = false; return@LaunchedEffect }
        delay(20_000)
        if (ayahs.isEmpty()) slowLoad = true
    }
    // "تتبع القراءة" dialog: what the speech service returned, and a short note when there is nothing to show.
    var showReading by rememberSaveable { mutableStateOf(false) }
    var recognized by rememberSaveable { mutableStateOf("") }
    var readingNote by rememberSaveable { mutableStateOf("") }
    // "مراجعة الحفظ": the sheet, the saved word-prompt speed, and the review session of one page.
    // The session lives in remember, so a rotation ends it (see README).
    var showMemo by rememberSaveable { mutableStateOf(false) }
    var memoPage by remember { mutableIntStateOf(0) }
    var memoStartIndex by remember { mutableIntStateOf(0) }
    var memoActive by remember { mutableStateOf(false) }
    var memoInFlight by remember { mutableStateOf(false) }
    // A review that runs without the microphone: the same hidden words, revealed by her own taps, for a phone whose
    // speech service cannot do Arabic. Nothing about the listening path changes.
    var memoNoMic by remember { mutableStateOf(false) }
    var memoTick by remember { mutableIntStateOf(0) }
    var memoCursor by remember { mutableIntStateOf(0) }
    // Words heard in this review, with their mark (correct, unclear or wrong): committed by a final result, and
    // provisional from the newest partial result. A word with no mark is still hidden.
    var memoMarks by remember { mutableStateOf(emptyMap<WordSpan, WordMark>()) }
    var memoLive by remember { mutableStateOf(emptyMap<WordSpan, WordMark>()) }
    var memoManual by remember { mutableStateOf(emptySet<Ayah>()) }
    var memoNote by remember { mutableStateOf("") }
    // The first word of a numbered ayah read in place of the expected one (a wrong ayah): drawn red and shaking until
    // the expected ayah is read. Null when there is none. Cleared by memoStop and when a review starts.
    var memoWrong by remember { mutableStateOf<WordSpan?>(null) }
    // Settings "صرامة التصحيح" and "التوقف عند الخطأ" (both saved in SharedPreferences). memoStuck and readingStuck hold
    // the index of the word that stopped the session when stop-at-error is on (-1 = none).
    var strictness by remember { mutableStateOf(loadStrictness(context)) }
    var stopAtError by remember { mutableStateOf(loadStopAtError(context)) }
    var memoStuck by remember { mutableIntStateOf(-1) }
    // Start of a review: the first words heard search the whole page for the best start position before any word is
    // marked, so the recitation can begin anywhere on the page. memoSkipWords drops the words before that position.
    var memoSeeking by remember { mutableStateOf(false) }
    var memoSeekAttempts by remember { mutableIntStateOf(0) }
    var memoSkipWords by remember { mutableIntStateOf(0) }
    var mistakeAlert by remember { mutableStateOf(loadMistakeAlert(context)) }
    var readingStuck by remember { mutableIntStateOf(-1) }
    // Words judged wrong in reading tracking: drawn red. Words already alerted (beep) in either mode: one alert per word.
    var readingWrong by remember { mutableStateOf(emptySet<WordSpan>()) }
    // Reading tracking: the first word of a numbered ayah heard in place of the expected text (a wrong ayah), drawn red
    // and alerted once per episode. Null when the recitation is back on the expected text.
    var readingWrongAyah by remember { mutableStateOf<WordSpan?>(null) }
    val alertedWrong = remember { HashSet<WordSpan>() }
    // Review: every word that was ever drawn red in this session stays red, even after it is read correctly, and across
    // page changes. Cleared only when a new review starts.
    var memoRed by remember { mutableStateOf(emptySet<WordSpan>()) }
    var isPlaying by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var currentSurah by rememberSaveable { mutableStateOf(1) }
    // Reader chrome (top row and bottom bar): one tap on the text hides or shows it.
    // Her rule: the app opens on the mushaf alone. The icons, the menu and the bottom bar stay hidden until a light tap,
    // which also brings the word's explanation. Starting from true is what put them on screen at launch on her phone.
    var chromeVisible by rememberSaveable { mutableStateOf(false) }
    // Speech: one recognizer for the screen (see ArabicSpeech.kt). Reading and review both listen through it.
    var speechEngine by remember { mutableStateOf<ArabicSpeech?>(null) }
    val speechSessionGate = remember { RecognitionSessionGate() }
    var speechStatus by remember { mutableStateOf("") }
    // Recognition prerequisites (her choice): a visible warning when recognition cannot work (no internet and no
    // Arabic offline pack), and the pack state (-1 unknown, 0 missing, 1 installed; detected on API 33+ only).
    var recogWarning by remember { mutableStateOf("") }
    var arPackState by remember { mutableIntStateOf(-1) }
    var micPurpose by remember { mutableStateOf("") }
    var readingActive by remember { mutableStateOf(false) }
    var readingPage by remember { mutableIntStateOf(0) }
    // Reading tracking: index (in the page's words) of the last word read, the word heard in the newest partial result
    // (-1 = none yet), and the index of the first word of this reading.
    var readingLast by remember { mutableIntStateOf(-1) }
    var readingLive by remember { mutableIntStateOf(-1) }
    var readingFirst by remember { mutableIntStateOf(0) }
    // The word the underline shows: it steps toward readingLive one word at a time, so no word is skipped on screen.
    var readingShown by remember { mutableIntStateOf(-1) }
    // While tracking: true shows the compact bar under the page, false shows the full sheet.
    var readingMini by remember { mutableStateOf(false) }
    // Review and reading sessions survive rotation (her choice): the session is encoded into one saveable string
    // (see SessionSnapshot.kt), and restored once the text is loaded again; listening restarts by itself then.
    var sessionSnapshot by rememberSaveable { mutableStateOf("") }
    var sessionRestored by remember { mutableStateOf(false) }
    LaunchedEffect(memoActive, memoPage, memoStartIndex, memoCursor, memoStuck, memoSeeking, memoSeekAttempts,
        memoSkipWords, memoNoMic, memoTick, memoMarks, memoLive, memoManual, memoWrong, memoRed,
        readingActive, readingPage, readingFirst, readingLast, readingLive, readingShown, readingStuck, readingMini, readingWrong) {
        if (!sessionRestored) return@LaunchedEffect
        sessionSnapshot = if (memoActive || readingActive) encodeSession(SessionSnapshot(
            memoActive = memoActive, memoPage = memoPage, memoStartIndex = memoStartIndex, memoCursor = memoCursor,
            memoStuck = memoStuck, memoSeeking = memoSeeking, memoSeekAttempts = memoSeekAttempts,
            memoSkipWords = memoSkipWords, memoNoMic = memoNoMic, memoTick = memoTick, memoMarks = memoMarks, memoLive = memoLive,
            memoManual = memoManual, memoWrong = memoWrong, memoRed = memoRed,
            readingActive = readingActive, readingPage = readingPage, readingFirst = readingFirst,
            readingLast = readingLast, readingLive = readingLive, readingShown = readingShown,
            readingStuck = readingStuck, readingMini = readingMini, readingWrong = readingWrong)) else ""
    }
    LaunchedEffect(ayahs, speechEngine) {
        if (sessionRestored || ayahs.isEmpty()) return@LaunchedEffect
        sessionRestored = true
        if (sessionSnapshot.isBlank()) return@LaunchedEffect
        val s = decodeSession(sessionSnapshot, ayahs)
        sessionSnapshot = ""
        if (s.memoActive) {
            memoActive = true; memoPage = s.memoPage; memoStartIndex = s.memoStartIndex; memoCursor = s.memoCursor
            memoStuck = s.memoStuck; memoSeeking = s.memoSeeking; memoSeekAttempts = s.memoSeekAttempts
            memoSkipWords = s.memoSkipWords; memoNoMic = s.memoNoMic; memoTick = s.memoTick
            memoMarks = s.memoMarks; memoLive = s.memoLive; memoManual = s.memoManual; memoWrong = s.memoWrong; memoRed = s.memoRed
        }
        if (s.readingActive) {
            readingActive = true; readingPage = s.readingPage; readingFirst = s.readingFirst; readingLast = s.readingLast
            readingLive = s.readingLive; readingShown = s.readingShown; readingStuck = s.readingStuck
            readingMini = s.readingMini; readingWrong = s.readingWrong
        }
        if ((s.memoActive && !s.memoNoMic) || s.readingActive) {
            val granted = ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            val engine = speechEngine
            if (granted && engine != null && engine.available && speechSessionGate.start()) engine.start()
        }
    }
    // Built once per data load instead of scanning all ayahs on every recomposition or page swipe.
    // A position saved by an earlier release may carry that release's page number, which is not the mushaf's page. The
    // verse is what she was reading, so the page is taken from the verse whenever the text is there.
    LaunchedEffect(ayahs) {
        if (ayahs.isEmpty()) return@LaunchedEffect
        val verse = ayahs.firstOrNull { it.number > 0 && it.surah == selectedSurah && it.number == selectedAyah }
        val target = verse?.page ?: selectedPage.coerceIn(1, 604)
        if (target != selectedPage) selectedPage = target
    }
    val ayahsByPage = remember(ayahs) { mushafByPage }
    // The pages just arrived while the mushaf's own pages were on screen: move to the page that holds the ayah she was
    // reading, so the swap keeps her place instead of landing on a different ayah under the same page number.
    var mushafFallbackPage by remember { mutableIntStateOf(0) }
    LaunchedEffect(selectedPage, ayahsByPage) {
        val first = ayahsByPage[selectedPage].orEmpty().firstOrNull { it.number > 0 } ?: return@LaunchedEffect
        // The footer, the saved position and the handover all name the verse that is really on screen, not the one the
        // page number happened to point at before the fallback.
        if (selectedSurah != first.surah) selectedSurah = first.surah
        if (selectedAyah != first.number) selectedAyah = first.number
        if (selectedHizb != first.hizb) selectedHizb = first.hizb
    }
    val ayahsByHizb = remember(ayahs) { ayahs.groupBy { it.hizb } }
    val surahNames = remember(ayahs) { ayahs.groupBy { it.surah }.mapValues { it.value.first().surahName } }
    val numberedAyahs = remember(ayahs) { ayahs.filter { it.number > 0 } }
    // Words of the page being read (reading tracking), and the words the review still has to hear, from its start ayah on.
    val readingWords = remember(ayahsByPage, readingPage) { pageWordSpans(ayahsByPage[readingPage].orEmpty()) }
    val reviewWordList = remember(ayahsByPage, memoPage, memoStartIndex, memoSkipWords) { reviewWords(ayahsByPage[memoPage].orEmpty(), memoStartIndex).drop(memoSkipWords) }
    // Start of reading: the ayah last tapped on this page if there is one, otherwise the first numbered ayah of the page.
    val readingStart = remember(ayahsByPage, selectedPage, selectedSurah, selectedAyah) {
        val onPage = ayahsByPage[selectedPage].orEmpty().filter { it.number > 0 }
        onPage.firstOrNull { it.surah == selectedSurah && it.number == selectedAyah } ?: onPage.firstOrNull()
    }
    // Words hidden by the running review (none when no review is running), and the ayat that still hide some word.
    // Recomputed when a word is heard or an ayah is tapped.
    val memoHiddenNow = remember(reviewWordList, memoActive, memoMarks, memoLive, memoManual) {
        if (memoActive) reviewWordList.filterTo(HashSet<WordSpan>()) { it !in memoMarks && it !in memoLive && it.ayah !in memoManual } else emptySet<WordSpan>()
    }
    // Marks shown on the review page: the committed ones plus the provisional ones.
    val reviewMarks = remember(memoMarks, memoLive) { memoMarks + memoLive }
    val memoHiddenAyahs = remember(memoHiddenNow) { memoHiddenNow.mapTo(HashSet<Ayah>()) { it.ayah } }
    // The count on the review line, moved in steps of five words so the line is not rewritten on every word she recites.
    var memoShownHidden by remember { mutableIntStateOf(-1) }
    LaunchedEffect(memoHiddenNow.size, memoActive) {
        memoShownHidden = if (memoActive) steppedCount(memoShownHidden, memoHiddenNow.size) else -1
    }
    // Ends the review loop and shows why. Used by the speech callbacks and the page-change check.
    // Ends the review loop and shows why. The marks (committed and provisional) stay visible on the page until
    // the page is turned (her choice, 76738486): advanceMemoPage clears them for the next page.
    // The only things this screen says out loud, one short sentence each: the start and the end of a review, a word judged
    // wrong, a finished verse and a finished page. The review line itself is never announced (see REVIEW_CARD_LABEL).
    val windowView = LocalView.current
    fun announce(text: String) { if (text.isNotBlank()) runCatching { windowView.announceForAccessibility(text) } }
    fun memoStop(note: String) {
        // The end of a review is one of the few moments worth saying out loud.
        if (memoActive) announce(note)
        memoActive = false; memoNoMic = false; memoInFlight = false; memoNote = note; memoWrong = null
        micPurpose = ""; speechSessionGate.stop(); speechEngine?.stop(); speechStatus = ""; recogWarning = ""
    }
    fun readingStop(note: String) {
        readingActive = false; micPurpose = ""; speechSessionGate.stop(); speechEngine?.stop(); speechStatus = ""; readingNote = note; recogWarning = ""
    }
    // Skips the word that stopped the session: it keeps its mark, and the session goes on after it.
    fun skipStuckWord() {
        if (memoActive && memoStuck >= 0) {
            val word = reviewWordList.getOrNull(memoStuck)
            if (word != null) { memoMarks = memoMarks + (word to WordMark.Wrong); memoRed = memoRed + word }
            memoCursor = memoStuck + 1; memoStuck = -1; memoLive = emptyMap(); memoNote = ""; memoTick++
        } else if (readingActive && readingStuck >= 0) {
            readingLast = readingStuck; readingLive = readingStuck; readingStuck = -1; readingNote = ""; memoTick++
        }
    }

    // The student's alert for a wrong word: a beep and a vibration, when the setting is on. Her answer (84921736):
    // the alert comes in the middle of the recitation, not at the end of the verse, so it fires from partial results.
    // The short guard keeps one flapping partial result from buzzing twice for the same moment.
    var lastAlertAt = 0L
    fun notifyWrongWord() {
        if (!mistakeAlert) return
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastAlertAt < ALERT_MIN_GAP_MS) return
        lastAlertAt = now
        alertMistake(context)
        announce(WRONG_WORD_NOTE)
    }
    // A different ayah needs several exact words and a clear lead over the other ayat before it is flagged.
    // Re-reading an earlier ayah of the page is not a mistake (her decision, 76738486): every numbered ayah of the
    // page that is not still due is excluded, so a repetition is never flagged. Foreign text is still caught by
    // the off-script check (noteOffScript).
    // She asked for the alert in the middle of the recitation (84921736), so this runs on partial results as well as
    // final ones: the wrong ayah is marked red and the alert fires as soon as the words of another ayah are heard.
    fun checkWrongAyah(spoken: List<String>) {
        val pageAyahs = ayahsByPage[memoPage].orEmpty()
        val due = reviewWordList.drop(memoCursor).mapTo(HashSet<Ayah>()) { it.ayah }
        val earlier = pageAyahs.filterTo(HashSet()) { it.number > 0 && it !in due }
        val before = memoWrong
        memoWrong = if (due.isEmpty()) null else if (pageAyahs.any { it in due && spokenInAyah(it, spoken) >= WRONG_AYAH_MIN_WORDS }) {
            null
        } else {
            wrongAyahWord(pageAyahs, due, spoken, earlier)
        }
        memoWrong?.let { w -> memoRed = memoRed + w }
        // One alert per episode: the same wrong ayah keeps its red word without buzzing again on every partial result.
        if (memoWrong != null && before == null) notifyWrongWord()
    }

    // Reading tracking: the same wrong-ayah check on the page being read, from the word the underline stopped on.
    // It returns null (and the red word is cleared) once the expected text is heard again, so a new mistake alerts again.
    fun checkWrongAyahReading(spoken: List<String>) {
        val pageAyahs = ayahsByPage[readingPage].orEmpty()
        val due = readingWords.drop((readingLast + 1).coerceAtLeast(0)).mapTo(HashSet<Ayah>()) { it.ayah }
        val earlier = pageAyahs.filterTo(HashSet()) { it.number > 0 && it !in due }
        val before = readingWrongAyah
        val wrong = if (due.isEmpty()) null
            else if (pageAyahs.any { it in due && spokenInAyah(it, spoken) >= WRONG_AYAH_MIN_WORDS }) null
            else wrongAyahWord(pageAyahs, due, spoken, earlier)
        readingWrongAyah = wrong
        if (wrong != null) readingWrong = readingWrong + wrong
        if (wrong != null && before == null) notifyWrongWord()
    }

    // One page of text, the same in both modes. Horizontal pages scroll inside the page; vertical pages are items of the list
    // (inList), each with its number above the text. Scrolling to an ayah or a word uses the offset of the text in its page.
    // Lines the page actually laid out, per page number. A diagnostic for this test build: shown on screen so the drawn
    // count can be read off the device instead of being inferred.
    val drawnLinesByPage = remember { androidx.compose.runtime.mutableStateMapOf<Int, Int>() }

    @Composable
    fun ReaderPageBody(pageNumber: Int, inList: Boolean) {
        val pageScroll = rememberScrollState()
        // The page always shows exactly as printed, whichever way it was reached (surah, page or hizb).
        val pageAyahs = remember(ayahsByPage, pageNumber) { ayahsByPage[pageNumber].orEmpty() }
        // Recorded so a test can ask which verses the page actually shows, instead of trusting a page number.
        LaunchedEffect(pageAyahs) {
            val withNumber = pageAyahs.filter { it.number > 0 }
            if (withNumber.isNotEmpty() && BuildConfig.DEBUG) {
                PageLinesProbe.pageFirst[pageNumber] = "${withNumber.first().surah}:${withNumber.first().number}"
                PageLinesProbe.pageLast[pageNumber] = "${withNumber.last().surah}:${withNumber.last().number}"
            }
        }
        // Hidden words keep their place: they are drawn transparent, so the text does not move.
        val hiddenBase: Set<WordSpan> = if (memoActive && pageNumber == memoPage) memoHiddenNow else emptySet<WordSpan>()
        // The wrong-ayah word is drawn by the shaking overlay (see textNode), so its text here is transparent like a hidden word.
        val wrongHere: WordSpan? = if (memoActive && pageNumber == memoPage) memoWrong else null
        val redHere: Set<WordSpan> = remember(memoRed, pageNumber) { memoRed.filterTo(HashSet()) { it.ayah.page == pageNumber } }
        val hiddenHere: Set<WordSpan> = remember(hiddenBase, wrongHere, redHere) {
            val shown = if (redHere.isEmpty()) hiddenBase else hiddenBase - redHere
            if (wrongHere == null) shown else shown + wrongHere
        }
        val hiddenAyahsHere: Set<Ayah> = if (memoActive && pageNumber == memoPage) memoHiddenAyahs else emptySet<Ayah>()
        val readingRedHere: Set<WordSpan> = remember(readingWrong, pageNumber) { readingWrong.filterTo(HashSet()) { it.ayah.page == pageNumber } }
        val marksHere: Map<WordSpan, WordMark> =
            (if (memoPage > 0 && pageNumber == memoPage) reviewMarks else emptyMap<WordSpan, WordMark>()) +
                redHere.associateWith { WordMark.Wrong } + readingRedHere.associateWith { WordMark.Wrong }
        // Reading tracking: the underline sits under the word shown last (it steps toward the newest matched word).
        val underlineHere = if (readingActive && readingPage > 0 && pageNumber == readingPage && readingShown >= readingFirst)
            readingWords.getOrNull(readingShown) else null
        // The whole page is one text. It is built only when its inputs change, never on every frame.
        // The surah banner spans the text width, so the page text needs the width it is laid out in.
        val density = LocalDensity.current
        // Landscape sets the page three tenths larger (see pageTextSize), and the line height is a multiple of that size,
        // so the spacing between lines grows with the text instead of being a second fixed number.
        val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        // Landscape also keeps a margin of its own on each side of the page, so the text never runs to the screen edge.
        val sidePadding = pageSidePadding(landscape)
        val bannerWidth = (with(density) { pageWidthPx.toDp() } - sidePadding * 2f).coerceAtLeast(0.dp)
        val pageSize = pageTextSize(textSize, landscape)
        val lineHeightEm = pageLineHeightEm(landscape)
        // Verses she opened by tapping during the review: shown in the faint ink, so they help without giving the answer.
        val faintHere: Set<Ayah> = if (memoActive && pageNumber == memoPage) memoManual else emptySet()
        val markersHere = emptySet<String>()
        val pageText = remember(pageAyahs, pageSize, font, highlightAyah, hiddenHere, marksHere, underlineHere, pal, bannerWidth, faintHere, markersHere) {
            buildPageText(pageAyahs, pageSize, highlightAyah, hiddenHere, marksHere, underlineHere, pal.ink, pal.accent,
                pal, font, density, bannerWidth, faintHere, onSurahTap = { surahInfoFor = it }, markerAyahs = markersHere)
        }
        // Pages 1 and 2 (the opening of the Quran) are centred, both ways. Other pages stay justified.
        val centered = pageNumber <= 2
        // The laid-out text, kept for taps and for scrolling to an ayah or a word.
        val layoutState = remember(pageNumber) { mutableStateOf<TextLayoutResult?>(null) }
        var viewportHeight by remember { mutableIntStateOf(0) }
        // In the list, the page's number strip and the text's top padding come before the text.
        val lead = if (inList) with(density) { PAGE_VERTICAL_PADDING.roundToPx() } else 0
        val shownHeight = if (inList) listHeight else viewportHeight
        // After a search result is opened, scroll so the ayah is on screen.
        LaunchedEffect(pageText, highlightAyah, selectedPage) {
            if (highlightAyah.isEmpty() || pageNumber != selectedPage) return@LaunchedEffect
            val at = pageText.ayahOffset[highlightAyah] ?: return@LaunchedEffect
            val layout = snapshotFlow { layoutState.value }.first { it != null && it.layoutInput.text == pageText.text } ?: return@LaunchedEffect
            val y = lead + layout.getBoundingBox(at).top.toInt()
            if (inList) listState.animateScrollToItem(pageNumber - 1, y) else pageScroll.animateScrollTo(y)
        }
        // Reading tracking: when the underlined word leaves the visible part, scroll so it sits about a third from the top.
        LaunchedEffect(pageText, underlineHere, shownHeight, inList) {
            val word = underlineHere ?: return@LaunchedEffect
            if (shownHeight <= 0) return@LaunchedEffect
            val at = pageText.wordOffset[word] ?: return@LaunchedEffect
            val layout = snapshotFlow { layoutState.value }.first { it != null && it.layoutInput.text == pageText.text } ?: return@LaunchedEffect
            val box = layout.getBoundingBox(at)
            if (inList) {
                val top = lead + box.top.toInt()
                val bottom = lead + box.bottom.toInt()
                val itemTop = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == pageNumber - 1 }?.offset
                if (itemTop == null || itemTop + top < 0 || itemTop + bottom > shownHeight) {
                    listState.animateScrollToItem(pageNumber - 1, (top - shownHeight / 3).coerceAtLeast(0))
                }
            } else {
                val shown = pageScroll.value
                if (box.top < shown || box.bottom > shown + shownHeight) {
                    pageScroll.animateScrollTo((box.top.toInt() - shownHeight / 3).coerceAtLeast(0))
                }
            }
        }
        // The text itself: taps and long presses are the same in both modes.
        val textNode: @Composable () -> Unit = {
            Box {
                Text(
                    text = pageText.text,
                    inlineContent = pageText.inline,
                    color = pal.ink,
                    fontSize = pageSize.sp,
                    lineHeight = (pageSize * lineHeightEm).sp,
                    fontFamily = AppType.quran(font),
                    textAlign = if (centered) TextAlign.Center else TextAlign.Justify,
                    onTextLayout = { layout ->
                        layoutState.value = layout
                        drawnLinesByPage[pageNumber] = layout.lineCount
                        // The probes are harness-only: the release build compiles these writes out.
                        if (BuildConfig.DEBUG) {
                            PageLinesProbe.lines[pageNumber] = layout.lineCount
                            PageLinesProbe.textLen[pageNumber] = layout.layoutInput.text.length
                            PageLinesProbe.drawnWidth[pageNumber] = layout.size.width
                            PageLinesProbe.hasBanner[pageNumber] = layout.layoutInput.text.text.contains("سورة ")
                            PageLinesProbe.gen[pageNumber] = PageLinesProbe.generation
                            PageLinesProbe.viewportWidthPx = pageWidthPx
                            PageLinesProbe.textStart[pageNumber] = layout.layoutInput.text.text.take(30)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = sidePadding, vertical = PAGE_VERTICAL_PADDING)
                        .pointerInput(pageText, hiddenAyahsHere, memoStuck, readingStuck, reviewWordList, readingWords) {
                            detectTapGestures(
                                // Short tap: a tap on the word that stopped the session skips it; a hidden ayah is shown during the review;
                                // otherwise one tap hides or shows the reader chrome.
                                onTap = { position ->
                                    val layout = layoutState.value ?: return@detectTapGestures
                                    // A tap past the end of the last line resolves to offset == length, which has no
                                    // box; clamping keeps a tap in the page's empty margin from throwing.
                                    val lastOffset = (layout.layoutInput.text.length - 1).coerceAtLeast(0)
                                    val offset = layout.getOffsetForPosition(position).coerceIn(0, lastOffset)
                                    // A tap on the ayah medallion (۝) opens the whole ayah's tafsir; the surah banner opens its own sheet.
                                    // A finger inside a letter's own box is a word, never the medallion.
                                    val letterBox = layout.getBoundingBox(offset)
                                    val onLetter = pageText.wordAt(offset) != null && letterBox.contains(position)
                                    val medallion = if (onLetter) null else pageText.markerNear(layout, position)
                                    if (medallion != null && medallion.number > 0) {
                                        selectedSurah = medallion.surah; selectedAyah = medallion.number; selectedPage = medallion.page; selectedHizb = medallion.hizb
                                        return@detectTapGestures
                                    }
                                    if (pageText.bannerAt(offset) != null) return@detectTapGestures
                                    val stuck = when {
                                        memoActive && memoStuck >= 0 -> reviewWordList.getOrNull(memoStuck)
                                        readingActive && readingStuck >= 0 -> readingWords.getOrNull(readingStuck)
                                        else -> null
                                    }
                                    val stuckAt = stuck?.let { pageText.wordOffset[it] }
                                    if (stuck != null && stuckAt != null && offset >= stuckAt && offset < stuckAt + (stuck.end - stuck.start)) {
                                        skipStuckWord(); return@detectTapGestures
                                    }
                                    val target = pageText.ayahAt(offset)
                                    // A hidden verse opens faintly for a hint; a verse she opened herself closes again.
                                    if (target != null) {
                                        val next = revealOnTap(memoManual, target, target in hiddenAyahsHere)
                                        if (next != memoManual) { memoManual = next; return@detectTapGestures }
                                    }
                                    // A light tap, on a word or in a margin, only shows or hides the reader's controls:
                                    // the bottom bar, search and the menu. It never opens a word's explanation.
                                    if (!searchExpanded) chromeVisible = !chromeVisible
                                },
                                // Holding a finger on a word opens that word's explanation and changes nothing else:
                                // the chrome stays exactly as it was, and the bar at the foot of the window is the
                                // window's own. The offset is clamped the same way, so a hold in the margin does nothing.
                                onLongPress = { position ->
                                    val layout = layoutState.value ?: return@detectTapGestures
                                    val lastOffset = (layout.layoutInput.text.length - 1).coerceAtLeast(0)
                                    val offset = layout.getOffsetForPosition(position).coerceIn(0, lastOffset)
                                    val span = pageText.wordAt(offset) ?: return@detectTapGestures
                                    wordGloss = span
                                },
                            )
                        },
                )
                // The wrong-ayah word: drawn over its place in the text, red and shaking (see ShakingWord).
                val layoutNow = layoutState.value
                val wrongAt = wrongHere?.let { pageText.wordOffset[it] }
                if (wrongHere != null && wrongAt != null && layoutNow != null && layoutNow.layoutInput.text == pageText.text) {
                    val len = wrongHere.end - wrongHere.start
                    val left = minOf(layoutNow.getHorizontalPosition(wrongAt, true), layoutNow.getHorizontalPosition(wrongAt + len, true))
                    ShakingWord(
                        text = wrongHere.ayah.text.substring(wrongHere.start, wrongHere.end),
                        x = left + with(density) { sidePadding.toPx() },
                        y = layoutNow.getLineTop(layoutNow.getLineForOffset(wrongAt)) + with(density) { PAGE_VERTICAL_PADDING.toPx() },
                        textSize = pageSize, font = font, color = pal.wrong,
                    )
                }
            }
        }
        if (inList) {
            Column(Modifier.fillMaxWidth()) {

                if (pageAyahs.isNotEmpty()) textNode()
            }
        } else if (pageAyahs.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {}
        } else {
            Column(Modifier.fillMaxSize().onSizeChanged { viewportHeight = it.height; pageWidthPx = it.width }.verticalScroll(pageScroll)) {
                // The inner column is at least as tall as the screen when centred, so the text sits in the middle.
                // It grows past the screen for long pages, and then it scrolls as before.
                Column(
                    Modifier.fillMaxWidth().then(
                        if (centered) Modifier.heightIn(min = with(density) { viewportHeight.toDp() }) else Modifier
                    ),
                    verticalArrangement = if (centered) Arrangement.Center else Arrangement.Top,
                ) {
                    textNode()
                }
            }
        }
    }
    // The page shown in the vertical list: the one under the middle of the list (1-based).
    fun listCurrentPage(): Int {
        val info = listState.layoutInfo
        val mid = info.viewportSize.height / 2
        return info.visibleItemsInfo.firstOrNull { it.offset <= mid && it.offset + it.size > mid }?.index?.plus(1)
            ?: (listState.firstVisibleItemIndex + 1)
    }
    fun shownPage(): Int = if (vertical) listCurrentPage() else pagerState.currentPage + 1
    // Moves the reader to selectedPage (search, last read, tapping an ayah, the page picker) in the mode on screen.
    LaunchedEffect(selectedPage) {
        val target = (selectedPage - 1).coerceIn(0, 603)
        if (vertical) { if (shownPage() != selectedPage) listState.scrollToItem(target) }
        else if (pagerState.currentPage != target) pagerState.scrollToPage(target)
    }
    // Follows the page as the reader turns or scrolls. Runs again on a mode switch: the reader is put on selectedPage first,
    // and the first value is dropped, so a stale page of the other mode never overwrites it.
    LaunchedEffect(scrollMode, ayahsByPage) {
        val target = (selectedPage - 1).coerceIn(0, 603)
        if (vertical) { if (shownPage() != selectedPage) listState.scrollToItem(target) }
        else if (pagerState.currentPage != target) pagerState.scrollToPage(target)
        snapshotFlow { shownPage() }.drop(1).distinctUntilChanged().collect { pageNumber ->
            if (memoActive && pageNumber != memoPage) memoStop("توقفت المراجعة لأنك انتقلت إلى صفحة أخرى.")
            if (readingActive && pageNumber != readingPage) readingStop("توقف التتبع لأنك انتقلت إلى صفحة أخرى.")
            if (pageNumber != selectedPage) {
                selectedPage = pageNumber
                highlightAyah = ""
                mode = "الصفحة"
                ayahsByPage[pageNumber]?.firstOrNull()?.let { first ->
                    selectedSurah = first.surah
                    selectedHizb = first.hizb
                    selectedAyah = first.number
                }
            }
        }
    }
    // Half-written downloads left by a process that died: removed once, before anything can be playing.
    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { cleanPartialDownloads(context) } }
    LaunchedEffect(retry) {
        error = ""
        try {
            // Text and font load in parallel; the first frame gets both, so the wait is the longer of the two, not the sum.
            coroutineScope {
                if (BuildConfig.DEBUG) PageLinesProbe.tLoadStart = android.os.SystemClock.elapsedRealtime()
                val textJob = async(Dispatchers.IO) { QuranRepository.load(context) }
                val fontJob = async(Dispatchers.IO) { QuranRepository.font(context) }
                val loadedFont = fontJob.await()?.let { FontFamily(it) }
                val loaded = textJob.await()
                font = loadedFont
                ayahs = loaded
                if (BuildConfig.DEBUG) PageLinesProbe.tLoadDone = android.os.SystemClock.elapsedRealtime()
                // The search index is built ahead, on a background thread, while she is still on the page she opened:
                // the first query then costs a search, not a search plus an index over all 6215 ayat.
                // The search index is built after the first page has had a moment to appear, so it cannot compete with
                // the drawing of the page she is waiting for.
                launch(Dispatchers.Default) { delay(1200); QuranSearch.warmUp(loaded); LocalExtras.warmUp(context) }
            }
        } catch (e: CancellationException) { throw e
        } catch (e: Throwable) {
            // Anything that stops the text from arriving - including running out of memory - becomes a message
            // with a retry, never an endless spinner.
            error = "تعذّر فتح المصحف المحفوظ في التطبيق. أعد المحاولة، وإن تكرّر فأعد تثبيت التطبيق."
        }
    }

    // Speech results. Reading keeps listening until stopped; review listens until the page is revealed or a stop word is said.
    // Partial results work word by word: the review reveals each word as it is heard, and reading moves the underline.
    // Final results commit the words (see onSpeechFinal).
    // The single decision: every word judged wrong is marked red, and a beep plays once for each newly wrong word.
    fun noteWrongWords(words: List<WordSpan>, result: WordAlignment): Set<WordSpan> {
        val wrong = wrongSpans(words, result)
        if (memoActive && wrong.isNotEmpty() && !memoRed.containsAll(wrong)) memoRed = memoRed + wrong
        if (wrong.any { alertedWrong.add(it) }) notifyWrongWord()
        return wrong
    }
    // Reading something other than the expected text: one beep and vibration per utterance, and a visible note.
    val offFlag = remember { booleanArrayOf(false) }
    fun noteOffScript(words: List<WordSpan>, from: Int, spoken: List<String>): Boolean {
        if (!isOffScript(words, from, spoken, strictness.thresholds)) return false
        if (!offFlag[0]) { offFlag[0] = true; notifyWrongWord() }
        // The word that should have been read next is drawn red, so the mistake is visible on the page.
        val next = words.getOrNull(from.coerceAtLeast(0))
        if (next != null && from < words.size) {
            if (memoActive) { memoLive = memoLive + (next to WordMark.Wrong); memoRed = memoRed + next } else readingWrong = readingWrong + next
        }
        return true
    }
    // Page finished: the same session goes on with the next page. The old utterance is cancelled (its leftover words must
    // never be matched against the new page) and listening restarts at once.
    fun advanceMemoPage() {
        val next = (memoPage + 1..pageTotal).firstOrNull { pg -> ayahsByPage[pg].orEmpty().any { it.number > 0 } }
        if (next == null) { memoStop("تمت مراجعة الصفحة كلها."); return }
        speechEngine?.stop()
        memoPage = next; memoStartIndex = ayahsByPage[next].orEmpty().indexOfFirst { it.number > 0 }.coerceAtLeast(0)
        // Seeking is on: the first words heard anchor the start on the new page, so a garbled first word is never judged wrong.
        memoCursor = 0; memoStuck = -1; memoSeeking = true; memoSeekAttempts = 0; memoSkipWords = 0
        memoMarks = emptyMap(); memoLive = emptyMap(); memoManual = emptySet(); memoWrong = null
        offFlag[0] = false; memoNote = ""; speechStatus = ""
        selectedPage = next
        memoTick++
        announce("تمت الصفحة. الصفحة ${westernNumber(next)}")
    }
    fun advanceReadingPage() {
        val next = (readingPage + 1..pageTotal).firstOrNull { pg -> ayahsByPage[pg].orEmpty().any { it.number > 0 } }
        if (next == null) { readingStop("انتهى التتبع عند آخر صفحة."); return }
        speechEngine?.stop()
        val nextWords = pageWordSpans(ayahsByPage[next].orEmpty())
        val first = nextWords.indexOfFirst { it.ayah.number > 0 }.coerceAtLeast(0)
        readingPage = next; readingFirst = first
        readingLast = first - 1; readingLive = readingLast; readingShown = first - 1
        readingStuck = -1; readingNote = ""; offFlag[0] = false; speechStatus = ""
        selectedPage = next
        memoTick++
    }
    fun onSpeechPartial(text: String) {
        val spoken = wordsOf(text)
        if (memoActive) {
            if (spoken.any { it in memoStopWords() }) { memoStop("تم إيقاف المراجعة."); return }
            var words = reviewWordList
            if (memoSeeking) {
                // The recitation may begin anywhere on the page: the first words heard search it for the best start.
                val at = findStart(words, spoken, strictness.thresholds)
                if (at < 0) return
                memoSkipWords += at; memoCursor = 0; memoSeeking = false
                words = words.drop(at)
            }
            // A different ayah is flagged while she is still reciting, not after the utterance ends.
            checkWrongAyah(spoken)
            // Only a changed set is stored, so a partial result that adds no word does not recompose the page.
            val result = alignWords(words, memoCursor, spoken, final = false, strictness.thresholds, stopAtError)
            val live = result.marks.entries.associate { words[it.key] to it.value }
            if (live != memoLive) memoLive = live
            noteWrongWords(words, result)
            if (noteOffScript(words, memoCursor, spoken)) memoNote = OFF_SCRIPT_NOTE
            if (result.stuckAt < 0 && words.isNotEmpty() && words.none { it !in memoMarks && it !in live && it.ayah !in memoManual }) {
                // The last hidden word of the page was just heard: commit and go on to the next page at once.
                memoMarks = memoMarks + live
                advanceMemoPage(); return
            }
            if (result.stuckAt >= 0) {
                if (result.stuckAt != memoStuck) { memoStuck = result.stuckAt; memoNote = WRONG_WORD_NOTE }
            } else if (memoStuck >= 0 && result.marks.containsKey(memoStuck)) {
                // The word that stopped the review has been heard now, so the review goes on.
                memoStuck = -1; memoNote = ""
            }
        } else if (readingActive) {
            recognized = text
            if (selectedPage == readingPage) {
                // The underline moves to the word that stopped the reading, and waits there until it is read or skipped.
                val result = alignWords(readingWords, readingLast + 1, spoken, final = false, strictness.thresholds, stopAtError)
                readingWrong = readingWrong + noteWrongWords(readingWords, result)
                // A different ayah is flagged while she is still reciting, not after the utterance ends.
                checkWrongAyahReading(spoken)
                val off = noteOffScript(readingWords, readingLast + 1, spoken)
                if (off) readingNote = OFF_SCRIPT_NOTE
                if (result.stuckAt < 0 && readingWords.isNotEmpty() && (result.marks.keys.maxOrNull() ?: -1) >= readingWords.size - 1) {
                    readingLast = readingWords.size - 1
                    advanceReadingPage(); return
                }
                if (result.stuckAt >= 0) {
                    readingStuck = result.stuckAt; readingNote = WRONG_WORD_NOTE; readingLive = result.stuckAt
                } else {
                    if (readingStuck >= 0 && result.marks.containsKey(readingStuck)) { readingStuck = -1; readingNote = "" }
                    else if (!off && readingNote == OFF_SCRIPT_NOTE) readingNote = ""
                    readingLive = if (readingStuck >= 0) readingStuck else result.marks.keys.lastOrNull() ?: readingLast
                }
            }
        }
    }
    fun onSpeechStatus(text: String) {
        speechStatus = text
        // A status from the engine means recognition is actually running: any prerequisite warning is stale.
        if (text.isNotBlank()) recogWarning = ""
    }
    fun onSpeechFatal(message: String) {
        memoInFlight = false
        // The "this phone cannot do Arabic" note is said once per app run: repeating it on every attempt is what she
        // asked us to stop doing.
        val text = if (message == SPEECH_NO_ARABIC && !SpeechNoticeOnce.firstTime(message)) "" else message
        if (memoActive) memoStop(text)
        if (readingActive) readingStop(text)
        speechStatus = ""
    }
    fun onSpeechFinal(text: String) {
        val spoken = wordsOf(text)
        if (memoActive) {
            // One review turn: commit the words heard, then listen again while words stay hidden.
            if (spoken.any { it in memoStopWords() }) { memoStop("تم إيقاف المراجعة."); return }
            checkWrongAyah(spoken)
            var words = reviewWordList
            if (memoSeeking) {
                if (spoken.isEmpty()) { memoTick++; return }
                // The recitation may begin anywhere on the page: the first words heard search it for the best start.
                val at = findStart(words, spoken, strictness.thresholds)
                if (at >= 0) {
                    memoSkipWords += at; memoCursor = 0; memoSeeking = false
                    words = words.drop(at)
                } else {
                    // A few empty turns allow a hesitant start; after that the review anchors at the start ayah.
                    memoSeekAttempts++
                    if (memoSeekAttempts < MEMO_SEEK_MAX_ATTEMPTS) { memoTick++; return }
                    memoSeeking = false
                }
            }
            val offScript = noteOffScript(words, memoCursor, spoken)
            val result = alignWords(words, memoCursor, spoken, final = true, strictness.thresholds, stopAtError)
            offFlag[0] = false
            if (result.marks.isNotEmpty()) {
                memoMarks = memoMarks + result.marks.entries.associate { words[it.key] to it.value }
                val verseBefore = words.getOrNull(memoCursor)?.ayah
                // A word that stopped the review stays the cursor; the next turn starts on it.
                memoCursor = if (result.stuckAt >= 0) result.stuckAt else result.marks.keys.last() + 1
                // A finished verse is one of the few moments worth saying out loud.
                if (result.stuckAt < 0 && words.getOrNull(memoCursor)?.ayah?.let { it != verseBefore } == true) announce("تمت الآية")
                memoStuck = result.stuckAt
                noteWrongWords(words, result)
                if (result.stuckAt >= 0) memoNote = WRONG_WORD_NOTE
            }
            memoLive = emptyMap()
            if (offScript) memoNote = OFF_SCRIPT_NOTE
            if (reviewWordList.none { it !in memoMarks && it.ayah !in memoManual }) advanceMemoPage()
            else memoTick++
        } else if (readingActive) {
            if (selectedPage != readingPage) { readingStop("توقف التتبع لأنك انتقلت إلى صفحة أخرى."); return }
            if (text.isNotBlank()) recognized = text
            // Engines that return only final results still get the wrong-ayah check, on the cursor before committing.
            checkWrongAyahReading(spoken)
            // Commit the words heard: the underline stays under the last word read.
            val offScript = noteOffScript(readingWords, readingLast + 1, spoken)
            offFlag[0] = false
            val result = alignWords(readingWords, readingLast + 1, spoken, final = true, strictness.thresholds, stopAtError)
            readingWrong = readingWrong + noteWrongWords(readingWords, result)
            if (result.stuckAt >= 0) {
                // The word that stopped the reading is the next one: the underline stays on it until it is read or skipped.
                readingLast = result.stuckAt - 1
                readingStuck = result.stuckAt
                readingLive = result.stuckAt
                readingNote = WRONG_WORD_NOTE
            } else {
                if (result.marks.isNotEmpty()) readingLast = result.marks.keys.last()
                readingStuck = -1
                readingLive = readingLast
                readingNote = ""
            }
            if (offScript) readingNote = OFF_SCRIPT_NOTE
            // The recognizer often drops the last word of a page: the last two count as the end.
            if (readingStuck < 0 && readingWords.isNotEmpty() && readingLast >= readingWords.size - 2) {
                readingLast = readingWords.size - 1
                advanceReadingPage(); return
            }
            memoTick++
        }
    }
    // Audio: each surah is downloaded once into the app's own storage on its first play, then always played from that file.
    // The player bar (see PlayerBar) offers pause/resume and stop above the page bar whenever a player exists.
    val audioScope = rememberCoroutineScope()
    // The download that feeds the current listen: one at a time, cancelled when the listen changes or ends.
    val audioJob = remember { arrayOfNulls<Job>(1) }
    val currentFetch = remember { arrayOfNulls<AudioFetch>(1) }
    // Bumped when the downloaded-audio set changes, so the settings storage list refreshes.
    var audioFilesTick by remember { mutableIntStateOf(0) }
    // True once the current player is prepared: start()/pause() before that throw, so the bar guards on it.
    var playerReady by remember { mutableStateOf(false) }
    // The chosen reciter (Settings): Warsh reciters only, each with his own download folder (see Reciters.kt).
    var reciter by remember { mutableStateOf(loadReciter(context)) }
    // Listening to a range (her request): the plan being played, one slice of one surah's file per segment
    // (ListenRange.kt). Empty means an ordinary single play.
    var listenPlan by remember { mutableStateOf(listOf<ListenSegment>()) }
    // Where the current segment ends, in the file's milliseconds; null means it plays to the file's end.
    var stopAtMs by remember { mutableStateOf<Long?>(null) }
    var showListen by remember { mutableStateOf(false) }
    var listenFrom by remember { mutableIntStateOf(1) }
    var listenTo by remember { mutableIntStateOf(1) }
    // Audio focus (phone calls, other apps): a transient loss pauses, a gain resumes, a permanent loss stays paused.
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    var focusRequest by remember { mutableStateOf<AudioFocusRequest?>(null) }
    var resumeOnFocusGain by remember { mutableStateOf(false) }
    val focusListener = remember {
        AudioManager.OnAudioFocusChangeListener { change ->
            val mp = player
            when (change) {
                AudioManager.AUDIOFOCUS_LOSS -> {
                    resumeOnFocusGain = false
                    if (mp != null && isPlaying) { runCatching { mp.pause() }; isPlaying = false }
                }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                    if (mp != null && isPlaying) { resumeOnFocusGain = true; runCatching { mp.pause() }; isPlaying = false }
                }
                // A short notification sound: the recitation goes quieter instead of stopping.
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    if (mp != null) runCatching { mp.setVolume(0.25f, 0.25f) }
                }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    if (mp != null) runCatching { mp.setVolume(1f, 1f) }
                    if (mp != null && resumeOnFocusGain) { resumeOnFocusGain = false; runCatching { mp.start() }; isPlaying = true }
                }
            }
        }
    }
    // Releases the player and gives up audio focus. Every release path goes through here.
    fun discardPlayer(mp: MediaPlayer?) {
        releasePlayerQuietly(mp)
        focusRequest?.let { runCatching { audioManager.abandonAudioFocusRequest(it) } }
        focusRequest = null
        resumeOnFocusGain = false
        playerReady = false
    }
    // Filled in below, after startSegment exists: it advances the listening plan when a segment ends. Declared
    // here because startPlayer's completion listener already needs it (local functions are seen only after their
    // declaration).
    var advanceListenPlan: () -> Unit = {}
    // The player, with whatever source the caller hands it: a saved file's path, or a growing file the download is still
    // filling (see GrowingAudio.kt), which is how a listen starts before the whole surah has arrived.
    fun startPlayerWith(setSource: (MediaPlayer) -> Unit, number: Int, fromFraction: Double = 0.0, toFraction: Double = 1.0, onError: () -> Unit) {
        val mp = MediaPlayer()
        try {
            val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
            mp.setAudioAttributes(attrs)
            // Keeps the CPU awake while the screen is off, so a streamed recitation does not stall.
            runCatching { mp.setWakeMode(context.applicationContext, android.os.PowerManager.PARTIAL_WAKE_LOCK) }
            setSource(mp)
            mp.setOnPreparedListener { if (player === it) {
                playerReady = true
                val duration = it.duration
                // Range slice: jump to the estimated start and arm the estimated stop (see ListenRange.kt).
                if (fromFraction > 0.0 && duration > 0) it.seekTo((duration * fromFraction).toInt())
                stopAtMs = if (toFraction < 1.0 && duration > 0) (duration * toFraction).toLong() else null
                it.start(); isPlaying = true
            } else releasePlayerQuietly(it) }
            mp.setOnCompletionListener { if (player === it) { isPlaying = false; advanceListenPlan() } else releasePlayerQuietly(it) }
            mp.setOnErrorListener { it, _, _ ->
                isPlaying = false; discardPlayer(it); if (player === it) player = null
                onError() // a damaged saved file is removed, so the next play downloads it again
                Toast.makeText(context, "تعذّر تشغيل التلاوة. جرّب مرة أخرى.", Toast.LENGTH_LONG).show()
                true
            }
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attrs).setOnAudioFocusChangeListener(focusListener).build()
            audioManager.requestAudioFocus(request)
            focusRequest = request
            playerReady = false
            player = mp
            mp.prepareAsync()
        } catch (_: Exception) {
            releasePlayerQuietly(mp); player = null; isPlaying = false
            Toast.makeText(context, "تعذّر بدء التلاوة.", Toast.LENGTH_LONG).show()
        }
    }
    fun startPlayer(source: String, savedFile: java.io.File?, number: Int, fromFraction: Double = 0.0, toFraction: Double = 1.0) {
        startPlayerWith({ it.setDataSource(source) }, number, fromFraction, toFraction) { savedFile?.delete() }
    }
    // The player bar: pause/resume toggle and stop (close releases the player, the bar disappears).
    fun togglePlayPause() {
        val mp = player ?: return
        if (!playerReady) return
        if (isPlaying) { runCatching { mp.pause() }; isPlaying = false }
        else { runCatching { mp.start() }; isPlaying = true }
    }
    // Stops the download that feeds the current listen, so a listen that ends or changes never leaves one running behind it.
    fun cancelFetch() {
        currentFetch[0]?.cancelled?.set(true); currentFetch[0] = null
        audioJob[0]?.cancel(); audioJob[0] = null
    }
    fun closePlayer() {
        discardPlayer(player); player = null; isPlaying = false; stopAtMs = null
        cancelFetch()
    }
    // Plays one segment of the listening plan, downloading its surah first when needed (once per reciter).
    fun startSegment(seg: ListenSegment) {
        closePlayer()
        if (seg.surah in reciter.missingSurahs) {
            Toast.makeText(context, "هذه السورة غير متوفرة بصوت ${reciter.name}؛ اختر قارئاً آخر من الإعدادات.", Toast.LENGTH_LONG).show()
            listenPlan = emptyList(); return
        }
        currentSurah = seg.surah
        val file = java.io.File(reciterDir(context, reciter).apply { mkdirs() }, "%03d.mp3".format(seg.surah))
        val source = listenSourceFor(file, reciter.url(seg.surah))
        if (source.downloadUrl == null) {
            // Saved: plays from disk, nothing is fetched.
            startPlayer(source.source, source.savedFile, seg.surah, seg.fromFraction, seg.toFraction)
            return
        }
        // Not saved: one fetch fills the file while the player reads that same file through a growing data source, so the
        // sound starts with the first bytes and the file it plays from is the file that stays for offline listening.
        // The data source reads the file the download is writing, which is a .part of its own until it is complete.
        // Every listen has its own fetch and its own temporary file, so a second listen can never wait for bytes that
        // a first one was going to write, nor delete the file the first one is writing.
        val fetch = AudioFetch(java.io.File(file.path + ".part" + System.nanoTime()), finalFile = file)
        val growing = GrowingFileSource(fetch)
        currentFetch[0] = fetch
        startPlayerWith({ mp -> mp.setDataSource(growing) }, seg.surah, seg.fromFraction, seg.toFraction) {
            fetch.cancelled.set(true)
            fetch.file.delete()
        }
        audioJob[0] = audioScope.launch {
            val ok = withContext(Dispatchers.IO) { fetchAudio(source.downloadUrl, file, fetch) }
            if (ok) audioFilesTick++
            // A failed download is not an error for this listen: the stream is already playing. It simply means the
            // surah is not saved for offline yet, and the next listen streams it again.
        }
    }
    // The segment that was playing ended (its stop point or the file's end): the rest of the plan plays on, or
    // the player closes when nothing remains.
    advanceListenPlan = {
        val rest = listenPlan.drop(1)
        listenPlan = rest
        if (rest.isEmpty()) closePlayer() else startSegment(rest[0])
    }
    fun playSurah(number: Int) {
        listenPlan = listOf(ListenSegment(number, 0.0, 1.0))
        startSegment(listenPlan[0])
    }
    // The range's estimated stop point is polled; reaching it ends the segment (and maybe starts the next).
    LaunchedEffect(player, isPlaying, stopAtMs) {
        while (isPlaying) {
            val mp = player; val stop = stopAtMs
            if (mp != null && stop != null && playerReady) {
                val position = runCatching { mp.currentPosition }.getOrDefault(0)
                if (position >= stop - 200) { isPlaying = false; advanceListenPlan(); break }
            }
            delay(200)
        }
    }
    // The listening choice (her request): from the "..." menu, this page, the whole surah, or a custom ayah
    // range of the current surah. Ranges are estimates from the text (see ListenRange.kt).
    if (showListen) {
        val surah = selectedSurah
        val nums = ayahs.filter { it.surah == surah && it.number > 0 }.map { it.number }
        val minAyah = nums.minOrNull() ?: 1
        val maxAyah = nums.maxOrNull() ?: 1
        AlertDialog(onDismissRequest = { showListen = false },
            title = { Text("استماع — سورة ${surahNames[surah] ?: ""}", fontFamily = AppType.ui) },
            text = {
                Column {
                    TextButton(onClick = {
                        showListen = false
                        listenPlan = pageSegments(ayahs, selectedPage)
                        if (listenPlan.isNotEmpty()) startSegment(listenPlan[0])
                    }) { Text("هذه الصفحة", color = pal.accent, fontSize = 17.sp, fontFamily = AppType.ui) }
                    TextButton(onClick = {
                        showListen = false
                        listenPlan = listOf(surahSegment(ayahs, surah))
                        startSegment(listenPlan[0])
                    }) { Text("كامل السورة", color = pal.accent, fontSize = 17.sp, fontFamily = AppType.ui) }
                    // Custom range: only with per-ayah timing data (her choice); without it the cut would be an
                    // estimate, so the row says so instead. No current reciter has timing data.
                    if (reciter.hasAyahTiming) {
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("من الآية", color = pal.ink, fontSize = 15.sp, modifier = Modifier.weight(1f), fontFamily = AppType.ui)
                            TextButton(onClick = { if (listenFrom > minAyah) listenFrom-- ; if (listenTo < listenFrom) listenTo = listenFrom }) { Text("−", color = pal.accent, fontSize = 22.sp) }
                            Text(arabicIndic(listenFrom), color = pal.ink, fontSize = 17.sp)
                            TextButton(onClick = { if (listenFrom < maxAyah) listenFrom++ ; if (listenTo < listenFrom) listenTo = listenFrom }) { Text("+", color = pal.accent, fontSize = 22.sp) }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("إلى الآية", color = pal.ink, fontSize = 15.sp, modifier = Modifier.weight(1f), fontFamily = AppType.ui)
                            TextButton(onClick = { if (listenTo > listenFrom) listenTo-- }) { Text("−", color = pal.accent, fontSize = 22.sp) }
                            Text(arabicIndic(listenTo), color = pal.ink, fontSize = 17.sp)
                            TextButton(onClick = { if (listenTo < maxAyah) listenTo++ }) { Text("+", color = pal.accent, fontSize = 22.sp) }
                        }
                    } else {
                        Text("مخصص: غير متوفر حاليا لهذا القارئ", color = pal.muted, fontSize = 14.sp, lineHeight = 19.sp,
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp), fontFamily = AppType.ui)
                    }
                }
            },
            confirmButton = {
                if (reciter.hasAyahTiming) {
                    TextButton(onClick = {
                        showListen = false
                        val (f, t) = rangeFractions(ayahs, surah, listenFrom, listenTo)
                        listenPlan = listOf(ListenSegment(surah, f, t))
                        startSegment(listenPlan[0])
                    }) { Text("تشغيل", color = pal.accent, fontSize = 16.sp, fontFamily = AppType.ui) }
                }
            },
            dismissButton = { TextButton(onClick = { showListen = false }) { Text("إلغاء", color = pal.muted, fontFamily = AppType.ui) } })
    }

    // Releases the player (and audio focus) when the screen goes away.
    DisposableEffect(Unit) {
        onDispose {
            listenPlan = emptyList()
            cancelFetch()
            discardPlayer(player)
            context.stopService(Intent(context, RecitationService::class.java))
        }
    }
    // The system player's buttons act on this player (see RecitationService).
    DisposableEffect(Unit) {
        PlayerBridge.onToggle = { togglePlayPause() }
        PlayerBridge.onStop = { listenPlan = emptyList(); closePlayer() }
        onDispose { PlayerBridge.onToggle = null; PlayerBridge.onStop = null }
    }
    // Headphones unplugged or the Bluetooth link dropped: the recitation pauses instead of moving to the loudspeaker.
    DisposableEffect(Unit) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                val mp = player
                if (mp != null && isPlaying) { runCatching { mp.pause() }; isPlaying = false }
            }
        }
        ContextCompat.registerReceiver(context, receiver, android.content.IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    // The system player (her request): while a recitation exists, the shade and the lock screen show it, and it
    // keeps playing with the screen off. Every state change re-syncs title, reciter and play/pause.
    LaunchedEffect(player != null, isPlaying, currentSurah, reciter.key) {
        if (player == null) {
            context.stopService(Intent(context, RecitationService::class.java))
        } else {
            val update = Intent(context, RecitationService::class.java)
                .putExtra(RecitationService.EXTRA_TITLE, "تلاوة سورة ${surahNames[currentSurah] ?: ""}")
                .putExtra(RecitationService.EXTRA_ARTIST, reciter.name)
                .putExtra(RecitationService.EXTRA_PLAYING, isPlaying)
            // Android 12+ refuses to start a foreground service from the background; the in-app player works regardless.
            runCatching { ContextCompat.startForegroundService(context, update) }
        }
    }
    // Android 13+: the shade entry needs the notifications permission; asked the first time she plays something.
    // The in-app pill player works either way.
    val notifyPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(player != null) {
        if (player != null && Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifyPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Starts listening for the given purpose once the screen has the mic permission.
    fun beginListening(purpose: String) {
        val engine = speechEngine
        if (engine == null || !engine.available) {
            val note = "خدمة التعرف الصوتي غير متاحة على هذا الجهاز."
            if (purpose == "memo") memoStop(note) else readingNote = note
            return
        }
        // The recitation player and the microphone never mix (her choice): starting to listen stops the player.
        listenPlan = emptyList()
        closePlayer()
        // Recognition needs the internet or the downloaded Arabic pack: warn clearly when neither is there (her choice),
        // instead of silent retries. The session still starts, in case the pack exists but could not be detected.
        // No pack instructions any more: one plain line, and the review without the microphone is the way forward.
        recogWarning = if (!hasNetwork(context) && arPackState != 1) {
            "تنبيه: لا يوجد اتصال بالإنترنت، والتعرف على الكلام يحتاجه. المراجعة تعمل بدون ميكروفون."
        } else ""
        if (purpose == "reading") {
            // Reading starts at the start ayah: the underline appears under the first word read from there on.
            val words = pageWordSpans(ayahsByPage[selectedPage].orEmpty())
            val first = words.indexOfFirst { it.ayah == readingStart }.coerceAtLeast(0)
            readingActive = true; readingPage = selectedPage; readingFirst = first
            readingLast = first - 1; readingLive = readingLast; readingShown = first - 1
            readingStuck = -1; readingWrong = emptySet(); readingWrongAyah = null; alertedWrong.clear()
            recognized = ""; readingNote = ""; highlightAyah = ""
        }
        if (!speechSessionGate.start()) {
            if (purpose == "memo") memoStop("ابدأ الاستماع بعد العودة إلى التطبيق.")
            else readingStop("ابدأ التتبع بعد العودة إلى التطبيق.")
            return
        }
        engine.start()
    }
    val microphone = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val purpose = micPurpose
        micPurpose = ""
        if (granted) {
            val requestStillOpen = (purpose == "memo" && memoActive) || (purpose == "reading" && showReading)
            if (requestStillOpen) beginListening(purpose)
        } else {
            if (purpose == "memo") memoStop("يلزم إذن الميكروفون لبدء المراجعة.")
            else if (purpose == "reading") readingNote = "يلزم إذن الميكروفون لبدء التتبع الصوتي."
        }
    }
    // Checks the mic permission first, so the system dialog only appears when it is not yet granted.
    fun requestListen(purpose: String) {
        micPurpose = purpose
        val granted = ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) beginListening(purpose) else microphone.launch(android.Manifest.permission.RECORD_AUDIO)
    }
    // Creates the recognizer once. The callbacks call the latest handlers, so they see the current page and review state.
    val speechFinal = rememberUpdatedState { t: String -> onSpeechFinal(t) }
    val speechPartial = rememberUpdatedState { t: String -> onSpeechPartial(t) }
    val speechStatusCb = rememberUpdatedState { t: String -> onSpeechStatus(t) }
    val speechFatal = rememberUpdatedState { t: String -> onSpeechFatal(t) }
    LaunchedEffect(Unit) {
        speechEngine = ArabicSpeech(
            context,
            onPartial = { speechPartial.value(it) },
            onFinal = { speechFinal.value(it) },
            onStatus = { speechStatusCb.value(it) },
            onFatal = { speechFatal.value(it) },
            isOnline = { hasNetwork(context) },
        )
    }
    // The Arabic offline speech pack (API 33+): drives the no-internet warning. Below 33 it stays unknown.
    //
    // Two things here are deliberate and both were bugs before: the probe is asked WITHOUT EXTRA_PREFER_OFFLINE, and it
    // runs once per process and only when the phone has no network. A support check that prefers the on-device model makes
    // the speech service show its own dialog («لا يوجد اتصال بالإنترنت، والحزمة العربية ... غير منزّلة ...») on a phone
    // whose Arabic pack is not downloaded - and it shows it again on every recomposition of this screen, so closing the
    // dialog brought it straight back. The app's own warning line, in her words, is what tells her about the pack.
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && !hasNetwork(context) && ArabicPackProbe.claim()) {
            runCatching {
                val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
                try {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar")
                    }
                    recognizer.checkRecognitionSupport(intent, ContextCompat.getMainExecutor(context), object : RecognitionSupportCallback {
                        override fun onSupportResult(support: RecognitionSupport) {
                            val installed = runCatching { support.installedOnDeviceLanguages }.getOrNull()
                            val langs = installed ?: runCatching { support.supportedOnDeviceLanguages }.getOrDefault(emptyList())
                            arPackState = if (langs.any { it.startsWith("ar") }) 1 else 0
                            recognizer.destroy()
                        }
                        override fun onError(error: Int) { arPackState = -1; recognizer.destroy() }
                    })
                } catch (_: Exception) { runCatching { recognizer.destroy() } }
            }
        }
    }
    DisposableEffect(Unit) { onDispose { speechSessionGate.stop(); speechEngine?.release() } }
    val lifecycleOwner = LocalLifecycleOwner.current
    val stopSpeechOnBackground = rememberUpdatedState {
        micPurpose = "" // A permission result arriving after backgrounding must not start a new session.
        speechSessionGate.onBackground()
        if (memoActive) memoStop("توقفت المراجعة عند انتقال التطبيق إلى الخلفية.")
        if (readingActive) readingStop("توقف التتبع عند انتقال التطبيق إلى الخلفية.")
        speechEngine?.stop()
        speechStatus = ""
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> speechSessionGate.onForeground()
                Lifecycle.Event.ON_STOP -> stopSpeechOnBackground.value()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // Restart only while the activity is foregrounded and a user-started session remains active.
    LaunchedEffect(memoTick) {
        // A review the reader chose to do without the microphone never starts listening, whatever else changes.
        if (memoTick > 0 && !memoNoMic && (memoActive || readingActive) && speechSessionGate.shouldContinue()) speechEngine?.start()
    }
    // Reading: the underline steps forward to the newest matched word, one word per step, so a word is never skipped on screen.
    LaunchedEffect(readingLive, readingActive) {
        if (!readingActive) return@LaunchedEffect
        while (readingShown < readingLive) {
            readingShown++
            delay(READING_STEP_MS)
        }
    }

    fun setScrollMode(value: String) {
        if (value == scrollMode) return
        scrollMode = value
        saveScrollMode(context, value)
    }

    fun toggleFavorite(number: Int) {
        val updated = if (number in favorites) favorites - number else favorites + number
        favorites = updated
        saveFavoriteSurahs(context, updated)
    }

    fun togglePageBookmark(page: Int) {
        val updated = if (page in pageBookmarks) pageBookmarks - page else pageBookmarks + page
        pageBookmarks = updated
        saveBookmarkedPages(context, updated)
    }

    // One hizb at a time: tapping the mark on the selected hizb saves it; tapping it again on the same hizb clears it.
    fun toggleHizbBookmark(hizb: Int) {
        val updated = if (hizb == hizbBookmark) 0 else hizb
        hizbBookmark = updated
        saveBookmarkedHizb(context, updated)
    }

    val currentName = surahNames[selectedSurah] ?: ""
    if (BuildConfig.DEBUG) {
        PageLinesProbe.footerSurah = selectedSurah
        PageLinesProbe.footerPage = selectedPage
    }
    // The three destinations of the bar, in her order. Portrait draws them along the bottom edge; landscape draws the
    // very same list down the rail, so the two can never drift apart on a destination, an order or a label.
    val tabs = listOf("الحزب", "الصفحة", "السورة")
    fun tabValue(tab: String): String = when (tab) {
        "الحزب" -> hizbOrdinal(selectedHizb)
        "الصفحة" -> selectedPage.toString()
        else -> currentName.ifBlank { "السورة" }
    }
    fun tabCaption(tab: String): String = when (tab) { "الحزب" -> "الحزب"; "الصفحة" -> "للصفحة"; else -> "سورة" }
    fun pickTab(tab: String) {
        // A picker opened from the bar replaces any open word explanation, so two windows are never stacked.
        // Opening a window must not change the reader's own tab: only the «انتقال» button in the window does that.
        wordGloss = null
        chooser = tab
        if (tab == "الصفحة") pagePickerTarget = selectedPage
        if (tab == "الحزب") hizbPickerTarget = selectedHizb
        if (tab == "السورة") { surahSearch = ""; favoriteOnly = false }
    }
    // Landscape turns the bottom bar on its side: the same three destinations, in the same order, as a rail down the
    // right edge (the start side in an RTL app), so the page keeps the whole height of the window. Portrait is unchanged.
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    // Where the floating cards (search box, search results, review note) start: below the top row, or near the
    // top edge when the reader chrome is hidden. They float above the page, so the page never moves for them.
    // In landscape the top row floats as well, so the search box sits at the top edge whether the chrome shows or not.
    val overlayTop by animateDpAsState(if (landscape) 6.dp else if (chromeVisible) 44.dp else 8.dp, label = "overlayTop")
    // The review status floats in the top bar, in the place of the menu and search icons, so it never covers the
    // page text. While it shows, the top bar stays visible even when the reader chrome is hidden.
    val reviewBanner = memoActive || memoNote.isNotBlank()
    // The review note goes away by itself after a few seconds; "إغلاق" removes it at once.
    LaunchedEffect(memoNote, memoActive) {
        if (!memoActive && memoNote.isNotBlank()) { delay(5000); memoNote = "" }
    }

    // Back button or gesture: closes the floating layer one piece at a time, top first. Dialogs and sheets close
    // themselves on Back, so this stays off while one of them is open. Order: search (box and results), then the
    // status cards (review and reading bar). With nothing open, Back is left to the system and the app exits.
    val focusManager = LocalFocusManager.current
    val pickerOpen = chooser.isNotBlank() && ayahs.isNotEmpty()
    val readingSheetOpen = showReading && !(readingActive && readingMini)
    val sheetOpen = readingSheetOpen || showMemo || showSettings || pickerOpen || menuExpanded || showListen
    val statusOpen = memoActive || memoNote.isNotBlank() || (readingActive && readingMini)
    // A window in the reader's own composition takes Back first: the pickers and the word sheet are no longer dialogs.
    BackHandler(enabled = pickerOpen || wordGloss != null || peekAyah != null) {
        if (peekAyah != null) peekAyah = null else if (wordGloss != null) wordGloss = null else chooser = ""
    }
    BackHandler(enabled = !sheetOpen && !pickerOpen && wordGloss == null && peekAyah == null && (searchExpanded || statusOpen)) {
        if (searchExpanded) {
            focusManager.clearFocus()
            keyboard?.hide()
            searchExpanded = false
            query = ""
        } else if (memoActive) {
            // Same as the stop button of the review card.
            memoStop("")
        } else if (memoNote.isNotBlank()) {
            memoNote = ""
        } else if (readingActive && readingMini) {
            // Same as the stop button of the reading bar.
            readingStop(""); showReading = false
        }
    }

    // The top row: the menu at the top right, the search button at the top left, or the review status card in their
    // place. Portrait keeps it in the column above the page. Landscape draws it over the page as a layer of its own (see
    // the floating layer below), so in landscape it takes no room from the page at all: the page sits at the same place
    // whether the row shows or not.
    @Composable
    fun TopRow() {
                Column(Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    if (reviewBanner) {
                        // The review status floats over the top bar, in the place of the icons, so the page text stays clear.
                        Surface(Modifier.fillMaxWidth().align(Alignment.Center).padding(top = 2.dp, bottom = 2.dp),
                            shape = RoundedCornerShape(18.dp), color = pal.surfaceHigh, shadowElevation = 6.dp) {
                            Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (memoActive && memoNoMic) "مراجعة بدون ميكروفون: اضغط الآية المخفية لتكشف كلماتها، وأشر لنفسك بالصحيح. باقي ${arabicIndic(if (memoShownHidden < 0) memoHiddenNow.size else memoShownHidden)} كلمة"
                                    else if (memoActive && memoStuck >= 0) "$WRONG_WORD_NOTE. اقرأ الكلمة الصحيحة، أو اضغط الكلمة الحمراء للتخطي."
                                    else if (memoActive) (if (recogWarning.isNotBlank()) "$recogWarning\n" else "") + "${speechStatus.ifBlank { "جاري الاستماع…" }} اقرأ الكلمات المخفية، أو اضغط الآية لإظهار كلماتها. باقي ${arabicIndic(if (memoShownHidden < 0) memoHiddenNow.size else memoShownHidden)} كلمة"
                                    else memoNote,
                                    color = pal.ink, fontSize = 14.sp, lineHeight = 22.sp,
                                    // The line above changes with every word; the screen reader gets one steady sentence
                                    // instead, so nothing is read aloud as she recites.
                                    modifier = Modifier.weight(1f).clearAndSetSemantics {
                                        text = AnnotatedString(if (memoActive) REVIEW_CARD_LABEL else memoNote)
                                    })
                                TextButton(onClick = { if (memoActive) memoStop("تم إيقاف المراجعة.") else memoNote = "" }) {
                                    Text(if (memoActive) "إيقاف" else "إغلاق", color = pal.accent)
                                }
                            }
                        }
                    } else {
                    // In RTL, CenterStart is the physical right edge, so the menu sits at the top right.
                    // 48dp round touch area (the recommended minimum), so the buttons are easy to hit.
                    Box(Modifier.align(Alignment.CenterStart)) {
                        Box(Modifier.size(48.dp).clip(CircleShape).clickable { menuExpanded = true }
                            .semantics { contentDescription = "القائمة" }, contentAlignment = Alignment.Center) {
                            ThreeDotsIcon(pal.accent)
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.widthIn(min = 240.dp), shape = RoundedCornerShape(42.dp), containerColor = pal.surface) {
                            // Icons sit at the start (right side) of each item, before the text.
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                // More padding around the items, and a little space between them.
                                Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp)) {
                                    DropdownMenuItem(modifier = Modifier.padding(vertical = 3.dp), contentPadding = PaddingValues(horizontal = 18.dp),
                                        text = { Text("تتبع القراءة") }, leadingIcon = { MicGlyph(pal.accent, Modifier.size(22.dp)) },
                                        onClick = { menuExpanded = false; showReading = true })
                                    DropdownMenuItem(modifier = Modifier.padding(vertical = 3.dp), contentPadding = PaddingValues(horizontal = 18.dp),
                                        text = { Text("مراجعة الحفظ") }, leadingIcon = { BrainGlyph(pal.accent, Modifier.size(22.dp)) },
                                        onClick = { menuExpanded = false; showMemo = true })
                                    DropdownMenuItem(modifier = Modifier.padding(vertical = 3.dp), contentPadding = PaddingValues(horizontal = 18.dp),
                                        text = { Text("استماع") }, leadingIcon = { PlayGlyph(pal.accent, Modifier.size(20.dp)) },
                                        trailingIcon = { Text("‹", color = pal.muted, fontSize = 20.sp) },
                                        onClick = {
                                            menuExpanded = false
                                            // The custom range opens on the ayahs of this page in the current surah.
                                            val onPage = ayahs.filter { it.page == selectedPage && it.surah == selectedSurah && it.number > 0 }.map { it.number }
                                            val inSurah = ayahs.filter { it.surah == selectedSurah && it.number > 0 }.map { it.number }
                                            if (inSurah.isNotEmpty()) {
                                                listenFrom = onPage.minOrNull() ?: inSurah.min()
                                                listenTo = onPage.maxOrNull() ?: inSurah.max()
                                                showListen = true
                                            }
                                        })
                                    DropdownMenuItem(modifier = Modifier.padding(vertical = 3.dp), contentPadding = PaddingValues(horizontal = 18.dp),
                                        text = { Text("الصفحات المطبوعة") }, leadingIcon = { GearGlyph(pal.accent, Modifier.size(22.dp)) },
                                        onClick = { menuExpanded = false; showPrintedPages = true })
                                    DropdownMenuItem(modifier = Modifier.padding(vertical = 3.dp), contentPadding = PaddingValues(horizontal = 18.dp),
                                        text = { Text("الإعدادات") }, leadingIcon = { GearGlyph(pal.accent, Modifier.size(22.dp)) },
                                        onClick = { menuExpanded = false; showSettings = true })
                                }
                            }
                        }
                    }
                    Box(Modifier.size(48.dp).align(Alignment.CenterEnd).clip(CircleShape).clickable {
                        searchExpanded = !searchExpanded
                        if (searchExpanded) { searchFocusPending = true; chromeVisible = true } else { query = "" }
                    }.semantics { contentDescription = "بحث" }, contentAlignment = Alignment.Center) {
                        SearchGlyph(pal.accent, Modifier.size(22.dp))
                    }
                    }
                }
                }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        // The app's own bottom bar, written once and drawn once, by the Scaffold. A window never draws its own bar.
        val appBar: @Composable (Modifier, String) -> Unit = { barModifier, selectedTab ->
            // One holder per bar drawn, so the harness can compare the reader's bar with the one a window draws.
            val barDirection = LocalLayoutDirection.current
            val barProbe = remember(barDirection) { BarProbe.newBar(barDirection.name) }
            Column(barModifier.onGloballyPositioned { coords ->
                BarMetrics.heightPx = coords.size.height.toFloat()
                if (BuildConfig.DEBUG) {
                    WindowProbe.readerBarHeightPx = coords.size.height.toFloat()
                    WindowProbe.barTopY = coords.positionInRoot().y
                }
            }) {
                // A thin line marks the top edge of the bar, so it reads apart from the page in both themes.
                HorizontalDivider(color = pal.bottomBarLine, thickness = 1.dp)
                Box {
                    NavigationBar(containerColor = pal.bottomBar, windowInsets = WindowInsets(0, 0, 0, 0)) {
                        tabs.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(selected = selected, onClick = { pickTab(tab) },
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    if (BuildConfig.DEBUG) barProbe.x[tab] = coords.positionInRoot().x + coords.size.width / 2f
                                },
                                icon = { TabValue(value = tabValue(tab), selected = selected, pal = pal) },
                                label = { TabCaption(caption = tabCaption(tab), selected = selected, pal = pal) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = pal.accent, selectedTextColor = pal.accent,
                                    indicatorColor = pal.barIndicator, unselectedIconColor = pal.barMuted, unselectedTextColor = pal.barMuted))
                        }
                    }
                    // Recitation controls (her choice): while a recitation is loaded they cover the pages button in the
                    // very same spot and with the very same footprint (the bar's middle third), no bigger, no smaller, so
                    // the pages button is hidden until she stops the recitation (pause keeps the cover). The الحزب and
                    // السورة buttons stay visible and usable.
                    if (player != null) {
                        Row(Modifier.matchParentSize()) {
                            Spacer(Modifier.weight(1f))
                            PlayerBar(playing = isPlaying, pal = pal,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onToggle = { togglePlayPause() }, onStop = { listenPlan = emptyList(); closePlayer() })
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                // The band the system navigation bar covers continues the bar's own tone, so the strip below the bar is
                // the same colour as the band above it and there is no seam (her refinement). The bar is the thing at the
                // bottom edge in the reader and with a window open alike, because the sheet ends at the bar's top.
                Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars).fillMaxWidth().background(pal.bottomBar))
            }
        }
        Scaffold(containerColor = pal.bg, contentWindowInsets = WindowInsets(0, 0, 0, 0), bottomBar = {
            if (landscape) {
                // With the bar on its side, nothing stands at the bottom any more. The content below fills the navigation
                // bar's edge itself (background first, insets padding inside it), so the bar slot stays empty here.
            } else {
                AnimatedVisibility(visible = chromeVisible, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    if (BuildConfig.DEBUG) WindowProbe.readerTab = mode
                    appBar(Modifier, if (chooser.isNotBlank()) chooser else mode)
                }
            }
        }) { padding ->
            // The app's background fills the navigation bar's edge on every side, and the insets padding sits inside it, so no
            // strip of the system colour shows through - in landscape the bar is on the side, and the bar slot is empty.
            Box(Modifier.fillMaxSize().padding(padding).background(pal.bg)) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)) {
                // Portrait only: the row above the page. Landscape floats it over the page instead (see the floating layer).
                if (!landscape) {
                AnimatedVisibility(visible = chromeVisible || reviewBanner, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) { TopRow() }
                }
                // The page reader fills this area. The search box, its results and the review note float above it (see below).
                // The width is taken here as well, so the pagination knows the page's width even while the reader area is
                // showing the "getting the pages ready" state and the page itself has not been laid out yet.
                Box(Modifier.weight(1f).fillMaxWidth().onSizeChanged { if (pageWidthPx <= 0) pageWidthPx = it.width }) {
                if (ayahs.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (error.isNotEmpty() || slowLoad) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (error.isNotEmpty()) error else "تأخّر تحميل المصحف. أعد المحاولة.", textAlign = TextAlign.Center)
                            TextButton(onClick = { slowLoad = false; retry++ }) { Text("إعادة المحاولة") }
                        }
                        else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = pal.accent)
                            Spacer(Modifier.height(12.dp))
                            Text("جاري تحميل المصحف…", color = pal.muted, fontSize = 15.sp)
                        }
                    }
                } else {
                    if (vertical) {
                        LazyColumn(state = listState, modifier = Modifier.fillMaxSize().onSizeChanged { listHeight = it.height; pageWidthPx = it.width }) {
                            items(count = pageTotal, key = { it }) { index -> ReaderPageBody(index + 1, inList = true) }
                        }
                    } else {
                        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { pageIndex ->
                            Column(Modifier.fillMaxSize()) {

                                Box(Modifier.weight(1f)) { ReaderPageBody(pageIndex + 1, inList = false) }
                            }
                        }
                    }
                }
                }
                // A word's explanation, inline at the foot of the page: no dimmed sheet and no cover over the reading
                // surface, so the meaning sits with the reader's own controls (the bottom bar, search and the menu).
                // The ayah comes first, then the title and the explained word on one line, then the meaning. There is no
                // close button: a tap anywhere else on the page puts it away, and a tap on another word switches to it.
                // Reading tracking in compact form: a slim bar under the page, not a sheet over it. The page area above is
                // shorter, so its scrolling and the auto-scroll that keeps the underlined word in view stay clear of the bar.
                if (readingActive && readingMini) {
                    val total = (readingWords.size - readingFirst).coerceAtLeast(0)
                    val done = (readingLast - readingFirst + 1).coerceIn(0, total)
                    ReadingMiniBar(
                        status = recogWarning.ifBlank { if (readingStuck >= 0) WRONG_WORD_NOTE else speechStatus.ifBlank { "جاري الاستماع…" } },
                        progress = if (readingWords.isEmpty()) "" else "تم التعرف على $done من $total كلمة",
                        font = font, pal = pal,
                        onExpand = { readingMini = false },
                        onStop = { readingStop(""); showReading = false })
                }
            }
            // Landscape: the rail floats over the page as a layer of its own, down the right edge (the start side in RTL) and
            // the full height of the window. The page keeps the whole width of the window and does not move when the rail
            // comes or goes; the rail is drawn after the page, so it covers the right edge of the text instead of pushing it.
            if (landscape) {
                ReaderRail(modifier = Modifier.align(Alignment.CenterStart)
                    .windowInsetsPadding(WindowInsets.navigationBars).zIndex(2f),
                    chromeVisible = chromeVisible, mode = mode,
                    tabs = tabs, value = { tabValue(it) }, caption = { tabCaption(it) },
                    showPlayer = player != null, playing = isPlaying, pal = pal,
                    onPick = { pickTab(it) }, onToggle = { togglePlayPause() },
                    onStop = { listenPlan = emptyList(); closePlayer() })
            }
            // Landscape: the top row is a layer over the page too, so it takes no room from the page and the page never
            // moves when it comes or goes. It is drawn above the rail, so the menu keeps the rail's top corner instead of
            // disappearing under it. While the search box is open the box takes the top of the screen and the row steps
            // aside (the box carries its own إغلاق), so nothing sits over the box.
            if (landscape) {
                AnimatedVisibility(visible = (chromeVisible || reviewBanner) && !searchExpanded,
                    enter = fadeIn(), exit = fadeOut(),
                    modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp).zIndex(3f)) {
                    TopRow()
                }
            }
            // Floating layer: the search box and its results sit above the page and never move it.
            // The layer is only as tall as its cards, so taps on the page outside them reach the page underneath.
            // Opens a search result on its page, highlighted; shared by a tap on a row and the button of the peek window.
            fun openSearchHit(ayah: Ayah) {
                selectedSurah = ayah.surah; selectedAyah = ayah.number; selectedPage = ayah.page; selectedHizb = ayah.hizb
                mode = "الصفحة"
                highlightAyah = "${ayah.surah}:${ayah.number}"
                peekAyah = null
                query = ""; searchExpanded = false
            }
            // While a search has results the layer is a page: it fills the screen and takes every touch, so the reader
            // underneath neither scrolls nor flips. With no results shown it is only as tall as the search box.
            Column(Modifier.align(Alignment.TopCenter)
                .then(if (searchActive) Modifier.fillMaxSize().background(pal.bg).pointerInput(Unit) { detectTapGestures { } }.imePadding() else Modifier)
                .statusBarsPadding()
                .padding(start = searchLayerInset(landscape), end = searchLayerInset(landscape), top = overlayTop).zIndex(1f)) {
                if (searchExpanded) CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(50), color = pal.surface, shadowElevation = 6.dp) {
                        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().focusRequester(searchFocus), singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = pal.surface, unfocusedContainerColor = pal.surface,
                                focusedBorderColor = pal.accent, unfocusedBorderColor = pal.divider, cursorColor = pal.accent,
                                focusedTextColor = pal.ink, unfocusedTextColor = pal.ink),
                            placeholder = { Text("ابحث في القرآن كله", color = pal.muted) }, trailingIcon = {
                                TextButton(onClick = { searchExpanded = false; query = "" }) { Text("إغلاق", color = pal.accent) }
                            })
                    }
                }
                // Search results: a page under the search box. A tap opens the ayah on its page; a long press opens a
                // small window with the ayah before it, the ayah itself and the ayah after it.
                if (searchActive) {
                    val barPad = with(LocalDensity.current) { BarMetrics.heightPx.toDp() }
                    SearchResultsPage(searchOutcome, query, loaded = ayahs.isNotEmpty(), loadError = error, font = font,
                        bottomPad = barPad, modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp),
                        onPeek = { ayah -> keyboard?.hide(); peekAyah = ayah }) { ayah -> openSearchHit(ayah) }
                }
            }
            peekAyah?.let { target ->
                Box(Modifier.fillMaxSize().zIndex(2f)) {
                    AyahPeekWindow(ayahs, target, font, onDismiss = { peekAyah = null }, onOpen = { openSearchHit(target) })
                }
            }
    if (pickerOpen) {
    if (chooser.isNotBlank() && ayahs.isNotEmpty()) {
        // One layer for all three pickers: a tab tap changes which window it shows and nothing re-mounts, so the
        // window swaps in place with no second rise and no second scrim.
        WindowLayer(onDismiss = { chooser = "" }) { drag ->
            // A tab tap cross-slides the windows: the one she is leaving slides out towards its own tab's side while
            // the one she pressed slides in from its side, both at once, in one motion of 220 ms. The tabs run
            // الحزب, للصفحة, سورة, which in this right-to-left bar is right to left across the screen, so the index
            // tells the direction. Only the windows move: the bar and the scrim are outside them and cannot repaint.
            val tabOrder = listOf("الحزب", "الصفحة", "السورة")
            val swap = windowSwap
            // Opening the window is the sheet's own rise, not a swap: this flips on the first composition.
            var opening by remember { mutableStateOf(true) }
            // The swap is worked out HERE, in composition, before anything is drawn. That is the point: the first
            // frame after the tap already carries the start offset and still carries the outgoing window. Deciding
            // this in a LaunchedEffect instead is what put the arriving window at its final place with the old one
            // gone for a frame, which is the flash she described.
            val shownTab = swap.shownTab
            val swapping = !opening && chooser != shownTab
            // Only the side matters, not how many tabs she skipped: both windows travel one screen width. The bar
            // runs الحزب, للصفحة, سورة from the right, so a higher index arrives from the left.
            val dir = if (tabOrder.indexOf(chooser) > tabOrder.indexOf(shownTab)) 1 else -1
            val leaving = if (swapping) shownTab else null
            // The start offset is put in place during composition, before the first draw of the swap. The value is
            // written, not observed: nothing reads it while composing, so it never recomposes the window content -
            // the layers below read it when they draw.
            if (swapping && !swap.animating && swap.primedFor != chooser) {
                swap.primedFor = chooser
                swap.progress.floatValue = 1f
            }
            LaunchedEffect(chooser) {
                if (opening) {
                    // Settle: nothing is left half-way across the screen from an earlier mount, and the tab this
                    // window shows is recorded so the next tap knows which side it is coming from.
                    opening = false
                    swap.progress.floatValue = 0f
                    swap.primedFor = ""
                    swap.shownTab = chooser
                    return@LaunchedEffect
                }
                if (chooser == swap.shownTab) return@LaunchedEffect
                // Both windows are already drawn at their start offsets, so the motion begins from what is on screen.
                swap.progress.floatValue = 1f
                swap.animating = true
                WindowProbe.resetSlide()
                // One frame to let the arriving window's content settle before the first motion frame.
                withFrameNanos { }
                // The motion runs on the app's own frame clock, not on the system animation clock, for two reasons:
                //   1. a system animator duration scale of 0 (Developer options, or a "remove animations" setting)
                //      makes every Compose animation finish in a single frame - a swap with no motion at all;
                //   2. the system clock counts a blocked main thread as elapsed time, so one heavy frame can swallow
                //      the whole 240 ms and she sees only the two ends.
                // No single frame may advance it by more than 40 ms, so a hitch slows the slide instead of skipping
                // it, and SLIDE_MAX_MS caps the whole motion in real time so a slow phone cannot stretch it.
                var lastFrame = 0L
                var firstFrame = 0L
                var elapsedMs = 0L
                var overran = false
                withFrameNanos { firstFrame = it; lastFrame = it }
                while (elapsedMs < SLIDE_MS && !overran) {
                    withFrameNanos { now ->
                        val dt = (now - lastFrame) / 1_000_000L
                        lastFrame = now
                        elapsedMs += dt.coerceIn(0L, 40L)
                        if ((now - firstFrame) / 1_000_000L >= SLIDE_MAX_MS) overran = true
                    }
                    if (overran) break
                    val p = (elapsedMs.toFloat() / SLIDE_MS).coerceIn(0f, 1f)
                    swap.progress.floatValue = 1f - androidx.compose.animation.core.LinearOutSlowInEasing.transform(p)
                }
                swap.progress.floatValue = 0f
                swap.animating = false
                swap.shownTab = chooser
            }
            // One body for both windows: the one leaving and the one arriving are the same three pickers.
            val windowBody: @Composable (String) -> Unit = { tab ->
                when (tab) {
                    "السورة" -> {

            // The list and the filter are worked out once per input, not on every frame: the window slides in with an
            // animation, and without this the 114 names were mapped and normalised on each of those frames.
            val options = remember(surahNames) { (1..114).mapNotNull { n -> surahNames[n]?.let { n to it } } }
            val query = remember(surahSearch) { normalizeArabic(surahSearch) }
            val visibleOptions = remember(options, favoriteOnly, favorites, query) {
                options.filter { (number, name) ->
                    (!favoriteOnly || number in favorites) && (query.isBlank() || normalizeArabic(name).contains(query))
                }
            }
                        SurahPickerWindow(
                            drag = drag,
                            options = visibleOptions,
                            favoriteOnly = favoriteOnly,
                            showHint = showFavoriteHint,
                            selectedSurah = selectedSurah,
                            favorites = favorites,
                            font = font,
                            onToggleFavorites = { favoriteOnly = !favoriteOnly },
                            onDismissHint = {
                                showFavoriteHint = false
                                context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).edit().putBoolean(HINT_CARD_SEEN, true).apply()
                            },
                            onPick = { number ->
                                selectedSurah = number; selectedAyah = 0
                                selectedPage = ayahs.firstOrNull { it.surah == number }?.page ?: selectedPage
                                drag.close { chooser = "" }
                            },
                            onToggleFavorite = { toggleFavorite(it) },
                            onPlay = { playSurah(it) },
                            onClose = { drag.close { chooser = "" } },
                        )
                    }
                    "الصفحة" -> {
                        val pageAyahs = ayahsByPage[pagePickerTarget].orEmpty()
                        PagePickerWindow(
                            drag = drag,
                            target = pagePickerTarget,
                            preview = pageAyahs.firstOrNull()?.text.orEmpty(),
                            surahName = pageAyahs.firstOrNull()?.surahName.orEmpty(),
                            bookmarked = pagePickerTarget in pageBookmarks,
                            bookmarks = pageBookmarks,
                            pageTotal = pageTotal,
                            font = font,
                            onTarget = { pagePickerTarget = it },
                            onToggleBookmark = { togglePageBookmark(pagePickerTarget) },
                            onGo = { chosen ->
                                selectedPage = chosen
                                mode = "الصفحة"
                                drag.close { chooser = "" }
                            },
                            onClose = { drag.close { chooser = "" } },
                        )
                    }
                    else -> {
                        val pickerHizb = hizbPickerTarget.coerceIn(1, 60)
                        // The ayah where the selected hizb starts: "انتقال" goes there.
                        val hizbStart = remember(pickerHizb, numberedAyahs, ayahsByHizb) { ayahsByHizb[pickerHizb]?.firstOrNull() }
                        HizbPickerWindow(
                            drag = drag,
                            target = pickerHizb,
                            bookmark = hizbBookmark,
                            start = hizbStart,
                            onTarget = { hizbPickerTarget = it },
                            onToggleBookmark = { toggleHizbBookmark(pickerHizb) },
                            onGo = { t ->
                                selectedHizb = t.hizb
                                selectedSurah = t.surah; selectedAyah = t.number
                                selectedPage = t.page
                                mode = "الحزب"
                                drag.close { chooser = "" }
                            },
                            onClose = { drag.close { chooser = "" } },
                        )
                    }
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val slideWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
                if (leaving != null) {
                    // graphicsLayer only: the window is moved where it is drawn, not re-placed or re-measured on any
                    // frame, and both windows read the same value so they cannot drift apart.
                    Box(Modifier.fillMaxWidth().graphicsLayer {
                        translationX = dir * slideWidthPx * (1f - swap.progress.floatValue)
                    }) {
                        WindowSurface(drag, leaving, bottomPad = 0.dp, heightFraction = PICKER_SHEET_HEIGHT) { windowBody(leaving) }
                    }
                }
                Box(Modifier.fillMaxWidth().graphicsLayer {
                    translationX = -dir * slideWidthPx * swap.progress.floatValue
                    if (BuildConfig.DEBUG) WindowProbe.noteSlide(swap.progress.floatValue, dir, slideWidthPx)
                }) {
                    WindowSurface(drag, chooser, bottomPad = 0.dp, heightFraction = PICKER_SHEET_HEIGHT) { windowBody(chooser) }
                }
            }
        }
    }
    }

                val glossNow = wordGloss
                if (glossNow != null) {
                    val glossText = glossNow.ayah.text.substring(glossNow.start.coerceIn(0, glossNow.ayah.text.length),
                        glossNow.end.coerceIn(0, glossNow.ayah.text.length))
                    val before = glossNow.ayah.text.substring(0, glossNow.start.coerceIn(0, glossNow.ayah.text.length))
                    val wordIndex = before.split(Regex("\\s+")).count { it.isNotBlank() } + 1
                    val meaning = LocalExtras.csvGloss(context, glossNow.ayah.surah, glossNow.ayah.number, wordIndex)
                    // The system navigation bar takes the panel's own colour while the panel is open, and gives it back after.
                    DisposableEffect(glossNow) {
                        val window = (context as? android.app.Activity)?.window
                        val previous = window?.navigationBarColor
                        runCatching { window?.navigationBarColor = pal.surface.toArgb() }
                        onDispose { runCatching { if (previous != null) window?.navigationBarColor = previous } }
                    }
                    // Her window is back: the full sheet, opened by a light tap on a word and closed by a light tap
                    // outside it. The ayah comes first, then the heading and the explained word on one line, then the
                    // meaning. No hint line and no close button.
                    WindowLayer(onDismiss = { wordGloss = null }) { win ->
                        WindowSurface(win, mode, bottomPad = 0.dp) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                                // The close button the pickers have: same circle, same diameter (46dp), same glyph (20dp), and
                                // the same distance from the top and the end edge - 18dp of padding plus half of a 56dp row,
                                // and 22dp plus half of the button. The text below keeps the sheet's own 26dp margins.
                                Box(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 18.dp).height(56.dp)) {
                                    // Same corner as the pickers' close button: the sheet is laid out right to left, so
                                    // CenterStart is the right-hand side, where the pickers draw theirs.
                                    Box(Modifier.align(Alignment.CenterStart).size(46.dp).clip(CircleShape).background(pal.surfaceHigh)
                                        .clickable { win.close { wordGloss = null } }, contentAlignment = Alignment.Center) {
                                        CloseGlyph(pal.strong, Modifier.size(20.dp))
                                    }
                                }
                                Column(Modifier.fillMaxWidth().padding(start = 26.dp, end = 26.dp, bottom = 26.dp)) {
                                Spacer(Modifier.height(6.dp))
                                val glossAyah = glossNow.ayah
                                val glossSpans = remember(glossAyah) { wordSpans(glossAyah) }
                                val firstWord = (glossNow.index - GLOSS_WINDOW).coerceAtLeast(0)
                                val lastWord = (glossNow.index + GLOSS_WINDOW).coerceAtMost(glossSpans.size - 1)
                                val cutStart = firstWord > 0
                                val cutEnd = lastWord < glossSpans.size - 1
                                val windowStart = glossSpans.getOrNull(firstWord)?.start ?: 0
                                val windowEnd = glossSpans.getOrNull(lastWord)?.end ?: glossAyah.text.length
                                val prefix = if (cutStart) "… " else ""
                                val suffix = if (cutEnd) " …" else ""
                                val ayahLine = remember(glossNow) {
                                    buildAnnotatedString {
                                        append(prefix)
                                        append(glossAyah.text.substring(windowStart, windowEnd))
                                        val from = prefix.length + (glossNow.start - windowStart)
                                        val to = prefix.length + (glossNow.end - windowStart)
                                        if (from in 0..length && to in from..length) addStyle(SpanStyle(color = pal.accent), from, to)
                                        append(suffix)
                                    }
                                }
                                val ayahLineLayout = remember { mutableStateOf<TextLayoutResult?>(null) }
                                Text(ayahLine, color = pal.ink, fontSize = 20.sp, lineHeight = 36.sp, textAlign = TextAlign.Center,
                                    fontFamily = AppType.quran(font), modifier = Modifier.fillMaxWidth()
                                        .pointerInput(glossNow) {
                                            detectTapGestures { position ->
                                                val layout = ayahLineLayout.value ?: return@detectTapGestures
                                                val at = layout.getOffsetForPosition(position) - prefix.length
                                                if (at < 0) return@detectTapGestures
                                                val inAyah = windowStart + at
                                                val span = glossSpans.firstOrNull { inAyah >= it.start && inAyah < it.end } ?: return@detectTapGestures
                                                if (span != glossNow) wordGloss = span
                                            }
                                        },
                                    onTextLayout = { ayahLineLayout.value = it })
                                Spacer(Modifier.height(12.dp))
                                // The gloss alone, exactly as her CSV holds it - head, colon and all. The sheet used to put
                                // the word and a colon in front of it, but 74,430 of the 77,429 rows already begin with
                                // "word: ", so the word was printed twice (her screenshot: "الميمنة: الميمنة ...").
                                // Nothing is trimmed, reworded or dropped: the row is shown as it is.
                                Text(if (meaning != null) withoutGlossHead(glossText, meaning) else "لا يوجد شرح لهذه الكلمة.",
                                    modifier = Modifier.fillMaxWidth(),
                                    color = if (meaning != null) pal.ink else pal.muted, fontSize = 17.sp, lineHeight = 30.sp,
                                    fontFamily = AppType.ui, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                        }
                }
            }
        }
    }
    // The printed pages are a full screen of their own, not a dialog, so back has to close them: without this the
    // system back left the whole app while the pages were still on screen.
    BackHandler(enabled = showPrintedPages) { showPrintedPages = false }
    if (showPrintedPages) {
        val printedPager = rememberPagerState(initialPage = (selectedPage - 1).coerceIn(0, 603), pageCount = { 604 })
        Surface(Modifier.fillMaxSize(), color = pal.bg) {
            Box(Modifier.fillMaxSize()) {
                HorizontalPager(state = printedPager, modifier = Modifier.fillMaxSize()) { index ->
                    MushafPageView(
                        context = context,
                        pageNumber = index + 1,
                        modifier = Modifier.fillMaxSize().padding(4.dp)
                    )
                }
                Surface(shape = CircleShape, color = pal.surface,
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp).size(44.dp)
                        .clickable { showPrintedPages = false }) {
                    Box(contentAlignment = Alignment.Center) { Text("✕", color = pal.accent, fontSize = 20.sp) }
                }
            }
        }
    }
    if (showSettings) {
        SlideWindow(onDismiss = { showSettings = false }) { drag ->
            DialogSystemBars()
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(Modifier.fillMaxWidth(0.98f).fillMaxHeight(0.97f).dragWindowOffset(drag), shape = RoundedCornerShape(WindowCorner), color = pal.surface) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 9.dp)) {
                        // The handle stays at the top; only the settings below it scroll.
                        Box(Modifier.fillMaxWidth().height(58.dp)) {
                            Text("الإعدادات", Modifier.align(Alignment.Center), color = pal.gold, fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold, fontFamily = AppType.ui)
                            Surface(shape = CircleShape, color = pal.surface, modifier = Modifier.align(Alignment.CenterEnd).size(44.dp).clickable { drag.close { showSettings = false } }) {
                                Box(contentAlignment = Alignment.Center) { CloseGlyph(pal.strong, Modifier.size(22.dp)) }
                            }
                        }
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {

                            SettingsSection("المظهر والقراءة", pal) {
                                SettingsRow("المظهر", pal, "فاتح أو داكن أو تابع للهاتف.",
                                    control = { SettingsChoice(themeMode, listOf(THEME_LIGHT to "فاتح", THEME_DARK to "داكن", THEME_SYSTEM to "حسب الجهاز"), pal) { onThemeMode(it) } })
                                SettingsRow("طريقة التمرير", pal, "أفقي: صفحة بصفحة. مستمر: تمرير عمودي.",
                                    control = { SettingsChoice(scrollMode, listOf(SCROLL_HORIZONTAL to "أفقي", SCROLL_VERTICAL to "مستمر"), pal) { setScrollMode(it) } })
                                SettingsRow("حجم خط الآيات", pal, "يُحفظ ويُطبَّق على المصحف مباشرة.",
                                    control = {
                                        SettingsChoice(TEXT_SIZE_OPTIONS.firstOrNull { it.second == textSize }?.first ?: "متوسط",
                                            TEXT_SIZE_OPTIONS.map { it.first to it.first }, pal) { label ->
                                            TEXT_SIZE_OPTIONS.firstOrNull { it.first == label }?.let { onTextSize(it.second) }
                                        }
                                    })
                                // A live sample of the chosen size, so the row above can be judged without leaving settings.
                                Surface(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                                    shape = RoundedCornerShape(18.dp), color = pal.surface) {
                                    Text(BASMALA_TEXT, color = pal.ink, textAlign = TextAlign.Center,
                                        fontSize = textSize.sp, lineHeight = (textSize * 1.72f).sp, fontFamily = AppType.quran(font),
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 10.dp))
                                }
                            }

                            SettingsSection("المراجعة والتتبع", pal) {
                                SettingsRow("صرامة التصحيح", pal, "كم تتساهل في قبول الكلمة المقروءة.",
                                    control = {
                                        SettingsChoice(strictness.label,
                                            listOf(Strictness.Lenient, Strictness.Medium, Strictness.Strict).map { it.label to it.label }, pal) { label ->
                                            listOf(Strictness.Lenient, Strictness.Medium, Strictness.Strict).firstOrNull { it.label == label }
                                                ?.let { strictness = it; saveStrictness(context, it) }
                                        }
                                    })
                                SettingsRow("التوقف عند الخطأ", pal, "يتوقف عند الكلمة الخاطئة حتى تُقرأ صحيحة، أو تنقر الكلمة للتخطي.",
                                    onClick = { stopAtError = !stopAtError; saveStopAtError(context, stopAtError) },
                                    control = { SettingsSwitch(stopAtError, pal) { stopAtError = it; saveStopAtError(context, it) } })
                                SettingsRow("التنبيه عند الخطأ", pal, "صوت قصير واهتزاز عندما تُعلَّم كلمة خاطئة أثناء المراجعة أو تتبع القراءة.",
                                    onClick = { mistakeAlert = !mistakeAlert; saveMistakeAlert(context, mistakeAlert) },
                                    control = { SettingsSwitch(mistakeAlert, pal) { mistakeAlert = it; saveMistakeAlert(context, it) } })
                                // What this row says is what the device actually reports, state by state (see requestSpeechPack).
                                SettingsRow("التعرّف العربي بلا إنترنت", pal,
                                    speechPackNote.ifBlank { "به تعمل مراجعة الحفظ وتتبع القراءة بلا اتصال. الزر يفحص حالته على هذا الجهاز." },
                                    onClick = { requestSpeechPack(context) { speechPackNote = it } },
                                    control = { SettingsAction("فحص", pal) { requestSpeechPack(context) { speechPackNote = it } } })
                            }

                            SettingsSection("الاستماع", pal) {
                                // Reciter choice (her request): Warsh reciters only, the same riwaya as the app's text. Each
                                // reciter's surahs download into his own folder, once each, then play offline (Reciters.kt).
                                RECITERS.forEach { r ->
                                    val chosen = r.key == reciter.key
                                    SettingsRow(r.name, pal,
                                        if (r.missingSurahs.isEmpty()) "تلاوة كاملة"
                                        else "تنقصه سور: ${r.missingSurahs.joinToString("، ") { surahNames[it] ?: westernNumber(it) }}",
                                        onClick = {
                                            if (!chosen) {
                                                saveReciter(context, r); reciter = r
                                                listenPlan = emptyList()
                                                closePlayer() // the voice changes: a playing file of the old reciter stops
                                                audioFilesTick++
                                            }
                                        },
                                        control = {
                                            if (chosen) Text("✓", color = pal.accent, fontSize = 17.sp)
                                            else Text("اختيار", color = pal.muted, fontSize = 13.sp, fontFamily = AppType.ui)
                                        })
                                }
                            }

                            SettingsSection("التلاوات المنزلة", pal) {
                                val downloads = remember(audioFilesTick) { listDownloadedSurahs(context) }
                                if (downloads.isEmpty()) {
                                    Text("لا توجد تلاوات منزلة بعد. تُنزَّل السورة مرة واحدة عند أول تشغيل.",
                                        color = pal.muted, fontSize = 13.sp, lineHeight = 19.sp,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp))
                                } else {
                                    Text("المجموع: ${formatBytes(downloads.sumOf { it.bytes })}", color = pal.ink, fontSize = 14.sp,
                                        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 2.dp))
                                    downloads.forEach { info ->
                                        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text("سورة ${surahNames[info.surah] ?: westernNumber(info.surah)}", color = pal.ink, fontSize = 15.sp, maxLines = 1)
                                                Text("${info.reciter.name} - ${formatBytes(info.bytes)}", color = pal.muted, fontSize = 12.sp, maxLines = 1)
                                            }
                                            TextButton(onClick = {
                                                if (currentSurah == info.surah && reciter.key == info.reciter.key) closePlayer()
                                                deleteDownloadedSurah(context, info)
                                                audioFilesTick++
                                            }) { Text("حذف", color = pal.wrong, fontSize = 14.sp) }
                                        }
                                    }
                                }
                            }

                            SettingsSection("عن البيانات", pal) {
                                // Tap the row to show or hide the source notice.
                                SettingsRow("مصدر بيانات الأثمان والأرباع", pal,
                                    if (showDataSource) "حدود الأثمان والأرباع من مكتبة quran-meta (رخصة MIT، Quran-Center)، وهي مبنية على ترقيم قالون لعدم توفر بيانات ورش لها. الحزب نفسه حسب بيانات quran.ws." else "",
                                    onClick = { showDataSource = !showDataSource },
                                    control = { SettingsAction(if (showDataSource) "إخفاء" else "عرض", pal) { showDataSource = !showDataSource } })
                                // One row per source: the quarter marks, the word glosses, the audio.
                                SettingsRow("شرح معاني الكلمات", pal,
                                    if (showGlossSource) "غريب القرآن: «السراج في بيان غريب القرآن» للخضيري، و«التبيان في تفسير غريب القرآن» لابن الهائم، عبر Quranpedia. النص محفوظ داخل التطبيق ويعمل بلا إنترنت." else "",
                                    onClick = { showGlossSource = !showGlossSource },
                                    control = { SettingsAction(if (showGlossSource) "إخفاء" else "عرض", pal) { showGlossSource = !showGlossSource } })
                                SettingsRow("التلاوات الصوتية", pal,
                                    if (showAudioNote) "تُنزَّل السورة مرة واحدة عند أول تشغيل ثم تُحفظ على الهاتف وتُقرأ بلا إنترنت." + (if (extrasStatus.isNotBlank()) "\n$extrasStatus" else "") else "",
                                    onClick = { showAudioNote = !showAudioNote },
                                    control = { SettingsAction(if (showAudioNote) "إخفاء" else "عرض", pal) { showAudioNote = !showAudioNote } })
                            }
                            Spacer(Modifier.height(28.dp))
                        }
                    }
                }
            }
        }
    }

    if (showReading && !(readingActive && readingMini)) {
        // Bottom sheet with the reading-tracking intro. Start opens the speech flow; the result stays under the button.
        // While tracking in compact form the bar above replaces this sheet, so the page is not covered.
        // Closing the sheet also stops listening, so the microphone is not left running.
        SlideSheet(color = pal.surface, onDismiss = { showReading = false; if (readingActive) readingStop("") }) { win ->
            DialogSystemBars()
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                // Top space of about 30dp between the sheet's edge and the icon.
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 26.dp, end = 26.dp, top = 30.dp, bottom = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    MicGlyph(pal.go, Modifier.size(58.dp).semantics { contentDescription = "ميكروفون" })
                    Spacer(Modifier.height(14.dp))
                    Text("تتبع القراءة", color = pal.accent, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                        fontFamily = AppType.ui)
                    Spacer(Modifier.height(16.dp))
                    BulbIcon(Modifier.size(26.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("يقوم التطبيق بمتابعة قراءتك ووضع خط تحت الكلمة التي قرأتها، وكلما قرأت الكلمة التالية ينتقل الخط إليها. الميزة مفيدة في الوضع الأفقي للقراءة دون الحاجة للتمرير إلى الكلمة التالية",
                        color = pal.ink.copy(alpha = 0.75f), fontSize = 15.sp, lineHeight = 25.sp, textAlign = TextAlign.Center,
                        fontFamily = AppType.ui)
                    Spacer(Modifier.height(22.dp))
                    StartAyahLine(readingStart, font, pal)
                    Spacer(Modifier.height(8.dp))
                    Text("لتبدأ من آية أخرى اضغط مرة عليها، ثم ابدأ تتبع القراءة مرة أخرى",
                        color = pal.ink.copy(alpha = 0.6f), fontSize = 12.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(20.dp))
                    if (readingActive) {
                        StartNowButton("إيقاف التتبع", enabled = true, font = font, pal = pal) { readingStop("") }
                    } else {
                        StartNowButton("ابدأ الآن", enabled = ayahsByPage[selectedPage].orEmpty().isNotEmpty(), font = font, pal = pal) {
                            if (memoActive) memoStop("")
                            val ready = speechEngine?.available == true &&
                                ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (ready) {
                                // Listening starts now; the sheet leaves downward first, then the mini bar takes over.
                                requestListen("reading")
                                win.close { readingMini = true }
                            } else {
                                // Without the engine or the mic permission the sheet goes at once, as before.
                                readingMini = true
                                requestListen("reading")
                            }
                        }
                    }
                    if (speechStatus.isNotBlank() && readingActive) {
                        Spacer(Modifier.height(10.dp))
                        Text(speechStatus, color = pal.go, fontSize = 14.sp, textAlign = TextAlign.Center)
                    }
                    // Result of the last recognition, shown subtly under the button.
                    if (recogWarning.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(recogWarning, color = pal.wrong, fontSize = 13.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                    }
                    if (readingNote.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(readingNote, color = pal.muted, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                    if (recognized.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Text("ما التقطه الجهاز:", color = pal.muted, fontSize = 13.sp)
                        Text(recognized, color = pal.ink.copy(alpha = 0.8f), fontSize = 17.sp, lineHeight = 30.sp, textAlign = TextAlign.Center,
                            fontFamily = AppType.ui, modifier = Modifier.padding(top = 4.dp))
                    }
                    if (readingLast >= 0 || (!readingActive && recognized.isNotBlank())) {
                        if (readingWords.isEmpty()) {
                            Text("لا يوجد نص محمّل لهذه الصفحة للمقارنة.", color = pal.muted, fontSize = 13.sp)
                        } else {
                            val total = (readingWords.size - readingFirst).coerceAtLeast(0)
                            val done = (readingLast - readingFirst + 1).coerceIn(0, total)
                            Text("تم التعرف على $done من $total كلمة من الصفحة $readingPage",
                                color = pal.muted, fontSize = 13.sp, textAlign = TextAlign.Center)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (readingActive) TextButton(onClick = { readingMini = true }) { Text("تصغير", color = pal.accent, fontSize = 16.sp) }
                    TextButton(onClick = { if (readingActive) readingStop(""); win.close { showReading = false } }) { Text("إغلاق", color = pal.accent, fontSize = 16.sp) }
                }
            }
        }
    }
    if (showMemo) {
        // "مراجعة الحفظ" sheet: explains the hiding, the word-prompt setting (stored only), and starts the review loop.
        SlideSheet(color = pal.surface, onDismiss = { showMemo = false }) { win ->
            DialogSystemBars()
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                // Top space of about 30dp between the sheet's edge and the icon.
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 26.dp, end = 26.dp, top = 30.dp, bottom = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrainGlyph(pal.go, Modifier.size(34.dp).semantics { contentDescription = "دماغ" })
                        Spacer(Modifier.width(10.dp))
                        Text("مراجعة الحفظ", color = pal.accent, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                            fontFamily = AppType.ui)
                    }
                    Spacer(Modifier.height(14.dp))
                    BulbIcon(Modifier.size(26.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("يقوم التطبيق بإخفاء الكلمات، وتنكشف كلمة بكلمة بالترتيب عند تلاوتها. فقط استمر في التلاوة ولا تنتظر ظهور الكلمات، وإذا أردت أن تظهر آية كاملة، اضغط عليها فقط",
                        color = pal.ink.copy(alpha = 0.75f), fontSize = 15.sp, lineHeight = 25.sp, textAlign = TextAlign.Center,
                        fontFamily = AppType.ui)
                    Spacer(Modifier.height(22.dp))
                    StartAyahLine(readingStart, font, pal)
                    Spacer(Modifier.height(8.dp))
                    Text("لتبدأ من آية أخرى اضغط مرة عليها، ثم ابدأ مراجعة الحفظ مرة أخرى",
                        color = pal.ink.copy(alpha = 0.6f), fontSize = 12.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(20.dp))
                    // The review without the microphone comes first: it is the way that always works on this phone.
                    StartNowButton("ابدأ بدون ميكروفون", enabled = readingStart != null, font = font, pal = pal, mic = false) {
                        val page = ayahsByPage[selectedPage].orEmpty()
                        val index = page.indexOfFirst { it == readingStart }.coerceAtLeast(0)
                        win.close { showMemo = false }
                        if (reviewWords(page, index).isEmpty()) {
                            memoNote = "لا توجد كلمات لمراجعتها في هذه الصفحة."
                        } else {
                            if (readingActive) readingStop("")
                            memoPage = selectedPage; memoStartIndex = index; memoCursor = 0; memoStuck = -1
                            memoSeeking = false; memoSeekAttempts = 0; memoSkipWords = 0
                            memoMarks = emptyMap(); memoLive = emptyMap(); memoManual = emptySet(); memoNote = ""; memoWrong = null; memoRed = emptySet(); alertedWrong.clear()
                            memoNoMic = true
                            memoActive = true
                            announce("بدأت مراجعة الحفظ بدون ميكروفون. اكشف الكلمات بضغطة.")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    StartNowButton("ابدأ بالصوت", enabled = readingStart != null, font = font, pal = pal) {
                        val page = ayahsByPage[selectedPage].orEmpty()
                        val index = page.indexOfFirst { it == readingStart }.coerceAtLeast(0)
                        win.close { showMemo = false }
                        if (reviewWords(page, index).isEmpty()) {
                            memoNote = "لا توجد كلمات لمراجعتها في هذه الصفحة."
                        } else {
                            if (readingActive) readingStop("")
                            memoPage = selectedPage; memoStartIndex = index; memoCursor = 0; memoStuck = -1
                            memoSeeking = true; memoSeekAttempts = 0; memoSkipWords = 0
                            memoMarks = emptyMap(); memoLive = emptyMap(); memoManual = emptySet(); memoNote = ""; memoWrong = null; memoRed = emptySet(); alertedWrong.clear()
                            memoNoMic = false
                            memoActive = true
                            announce("بدأت مراجعة الحفظ. اقرأ الآيات المخفية.")
                            requestListen("memo")
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("بعد كل كلام يلتقطه الجهاز يعاود التطبيق الاستماع تلقائياً. قل «إيقاف» لإنهاء المراجعة. التعرف يعتمد على خدمة الهاتف الصوتية، ولا يضمن دقة كاملة.",
                        color = pal.muted, fontSize = 12.sp, lineHeight = 19.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { win.close { showMemo = false } }) { Text("إغلاق", color = pal.accent, fontSize = 16.sp) }
                }
            }
        }
    }
}

// Strictness levels for "صرامة التصحيح". The medium level is the behaviour the app had before the setting existed.
private enum class Strictness(val label: String, val key: String, val thresholds: MatchThresholds) {
    Lenient("متساهل", "lenient", MatchThresholds(minLength = 2, editsShort = 1, editsLong = 3, prefix = true, phonetic = true, gapWrong = GapWrong.Never)),
    Medium("متوسط", "medium", MatchThresholds(minLength = 3, editsShort = 1, editsLong = 2, prefix = true, phonetic = false, gapWrong = GapWrong.WhenIgnored)),
    Strict("صارم", "strict", MatchThresholds(minLength = 3, editsShort = 0, editsLong = 1, prefix = false, phonetic = false, gapWrong = GapWrong.Always)),
}

private val WRONG_SHAKE_AMPLITUDE = 6.dp
private const val WRONG_SHAKE_STEP_MS = 60
private const val WRONG_SHAKE_REST_MS = 700L

// The wrong-ayah word, drawn red over its place in the page text and shaking sideways: about three swings, a short rest,
// and again. It is composed only while the word is wrong, so the animation stops when that word is cleared or the review
// stops (the composable leaves the screen and its coroutine ends with it).
@Composable
private fun ShakingWord(text: String, x: Float, y: Float, textSize: Float, font: FontFamily?, color: Color) {
    val density = LocalDensity.current
    val amplitude = with(density) { WRONG_SHAKE_AMPLITUDE.toPx() }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            for (target in listOf(amplitude, -amplitude, amplitude, -amplitude, amplitude, -amplitude, 0f)) {
                shake.animateTo(target, tween(WRONG_SHAKE_STEP_MS))
            }
            delay(WRONG_SHAKE_REST_MS)
        }
    }
    Text(
        text = text,
        color = color,
        fontSize = textSize.sp,
        lineHeight = (textSize * PAGE_LINE_HEIGHT_EM).sp,
        fontFamily = AppType.quran(font),
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.offset { IntOffset((x + shake.value).roundToInt(), y.roundToInt()) },
    )
}

// Spoken words that end the review. Normalized the same way as the Quran words.
private fun memoStopWords(): Set<String> = wordsOf("إيقاف إنهاء").toSet()

// Strictness level, medium by default (the behaviour before the setting existed).
private fun loadStrictness(context: Context): Strictness {
    val stored = context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).getString(STRICTNESS_KEY, null)
    return Strictness.entries.firstOrNull { it.key == stored } ?: Strictness.Medium
}

private fun saveStrictness(context: Context, level: Strictness) {
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).edit().putString(STRICTNESS_KEY, level.key).apply()
}

// Mistake alert: a short beep and a light vibration when a word is judged wrong. On by default, a settings
// switch turns it off. Any failure (no vibrator, no audio path) is ignored: the review must go on regardless.
private fun alertMistake(context: Context) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= 31) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION") (context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator)
        }
        if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
        else @Suppress("DEPRECATION") vibrator.vibrate(180)
    }
    runCatching {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
        tone.startTone(ToneGenerator.TONE_PROP_NACK, 250)
        Handler(Looper.getMainLooper()).postDelayed({ runCatching { tone.release() } }, 400)
    }
}

private fun loadMistakeAlert(context: Context): Boolean =
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).getBoolean(MISTAKE_ALERT_KEY, true)

private fun saveMistakeAlert(context: Context, on: Boolean) {
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).edit().putBoolean(MISTAKE_ALERT_KEY, on).apply()
}

// Stop at a wrong word: off by default.
private fun loadStopAtError(context: Context): Boolean =
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).getBoolean(STOP_AT_ERROR_KEY, false)

private fun saveStopAtError(context: Context, on: Boolean) {
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).edit().putBoolean(STOP_AT_ERROR_KEY, on).apply()
}

// The surah and start-ayah line, shared by both sheets.
@Composable
private fun StartAyahLine(start: Ayah?, font: FontFamily?, pal: Palette) {
    Text(
        if (start != null) "يمكنك قراءة سورة ${start.surahName}\nبدء من الآية (${arabicIndic(start.number)})"
        else "لم يُحمَّل نص هذه الصفحة بعد",
        color = pal.strong, fontSize = 19.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center, fontFamily = AppType.quran(font))
}

// Wide brown "ابدأ الآن" with a white microphone, used by both sheets.
@Composable
private fun StartNowButton(label: String, enabled: Boolean, font: FontFamily?, pal: Palette, mic: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(27.dp),
        colors = ButtonDefaults.buttonColors(containerColor = pal.brown, contentColor = pal.onBrown,
            disabledContainerColor = pal.brown.copy(alpha = 0.4f), disabledContentColor = pal.onBrown.copy(alpha = 0.6f))) {
        if (mic) { MicGlyph(pal.onBrown, Modifier.size(20.dp)); Spacer(Modifier.width(10.dp)) }
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = AppType.ui)
    }
}

// One destination of the bar: the number (or the surah's name) over its caption. Shared by the bottom bar and the rail,
// so both read the same.
@Composable
private fun TabValue(value: String, selected: Boolean, pal: Palette) {
    Text(value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
        color = if (selected) pal.accent else pal.barMuted, maxLines = 1, textAlign = TextAlign.Center)
}

@Composable
private fun TabCaption(caption: String, selected: Boolean, pal: Palette) {
    Text(caption, fontSize = 10.sp, color = if (selected) pal.accent else pal.barMuted)
}

// The bottom bar turned on its side, for landscape: the same destinations, in the same order, as a navigation rail down the
// right edge (the start side in an RTL app), icon over label, in the bar's own colours and with its own pill on the chosen
// one. It floats OVER the page - the page keeps its full width and does not move when the rail comes or goes - and a light
// shadow along its inner edge lifts it off the text. It comes and goes with the rest of the chrome exactly as the bar does.
// The recitation control covers the pages destination and no more, just as it covers that button in the bar.
@Composable
private fun ReaderRail(modifier: Modifier = Modifier, chromeVisible: Boolean, mode: String, tabs: List<String>,
                       value: (String) -> String, caption: (String) -> String, showPlayer: Boolean, playing: Boolean,
                       pal: Palette, onPick: (String) -> Unit, onToggle: () -> Unit, onStop: () -> Unit) {
    AnimatedVisibility(modifier = modifier, visible = chromeVisible, enter = fadeIn() + expandHorizontally(), exit = fadeOut() + shrinkHorizontally()) {
        Box(Modifier.fillMaxHeight().width(RAIL_WIDTH)) {
            // The same thin line the bar draws along its top edge, here along the rail's inner edge, so it reads apart from the page.
            VerticalDivider(Modifier.align(Alignment.CenterEnd).fillMaxHeight(), color = pal.bottomBarLine, thickness = 1.dp)
            Surface(Modifier.fillMaxSize(), color = pal.bottomBar, shadowElevation = RAIL_SHADOW) {
                // The items and the player share this box, so the player sits exactly on the middle destination.
                // The navigation bar's edge is already filled by the page background around the rail (see the scaffold content).
                Box(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                        tabs.forEach { tab ->
                            val selected = mode == tab
                            Box(Modifier.fillMaxWidth().height(RAIL_ITEM_HEIGHT), contentAlignment = Alignment.Center) {
                                NavigationRailItem(selected = selected, onClick = { onPick(tab) },
                                    icon = { TabValue(value = value(tab), selected = selected, pal = pal) },
                                    label = { TabCaption(caption = caption(tab), selected = selected, pal = pal) },
                                    colors = NavigationRailItemDefaults.colors(selectedIconColor = pal.accent,
                                        selectedTextColor = pal.accent, indicatorColor = pal.barIndicator,
                                        unselectedIconColor = pal.barMuted, unselectedTextColor = pal.barMuted))
                            }
                        }
                    }
                    if (showPlayer) {
                        Box(Modifier.fillMaxWidth().height(RAIL_ITEM_HEIGHT).align(Alignment.Center)) {
                            PlayerBar(playing = playing, pal = pal, modifier = Modifier.fillMaxSize(),
                                onToggle = onToggle, onStop = onStop)
                        }
                    }
                }
            }
        }
    }
}

// Recitation player control (her choice): exactly over the pages button, with its exact footprint. The cover is
// opaque in the bar's own background colour, so nothing of the hidden button (number and caption) shows through.
// On it sits the same fully rounded pill the selected tab wears — the bar's indicator shape and colour — at the
// very same top line, height and centre line as that pill (14dp from the bar's top, 32dp tall, as the bar lays
// its items out), centred horizontally, with the glyph in the bar's accent colour. A tap pauses or resumes; a
// long press stops the recitation and brings the pages button back. The recitation also stops by itself at the
// end of the surah: the completion listener releases the player, and the cover goes away with it. The control
// swallows every tap in its area, so the hidden pages button under it cannot be pressed by accident.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PlayerBar(playing: Boolean, pal: Palette, modifier: Modifier = Modifier, onToggle: () -> Unit, onStop: () -> Unit) {
    // No default indication: it draws a sharp-cornered rectangle over the cover, which she flagged. The pressed
    // state is drawn by hand on the pill itself (it dims), so the only thing that ever reacts is pill-shaped.
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Surface(modifier.combinedClickable(interactionSource = interaction, indication = null, onClick = { onToggle() }, onLongClick = { onStop() })
        .semantics { contentDescription = if (playing) "إيقاف مؤقت" else "متابعة" }, color = pal.bottomBar) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.align(Alignment.TopCenter).padding(top = 14.dp)
                .size(width = 64.dp, height = 32.dp).clip(RoundedCornerShape(50))
                .background(if (pressed) pal.barIndicator.copy(alpha = 0.6f) else pal.barIndicator),
                contentAlignment = Alignment.Center) {
                if (playing) LucideGlyph(PauseOutline, pal.accent, Modifier.size(18.dp), strokeDp = 2.6f)
                else PlayGlyph(pal.accent, Modifier.size(16.dp))
            }
        }
    }
}

// Reading tracking in compact form: listening state, progress, an expand icon and a stop button. Sits under the page, no scrim.
@Composable
private fun ReadingMiniBar(status: String, progress: String, font: FontFamily?, pal: Palette, onExpand: () -> Unit, onStop: () -> Unit) {
    Surface(Modifier.fillMaxWidth().padding(bottom = 6.dp).heightIn(min = 88.dp), shape = RoundedCornerShape(20.dp), color = pal.surfaceHigh) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 10.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            MicGlyph(pal.go, Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(status, color = pal.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFamily = AppType.ui)
                if (progress.isNotBlank()) Text(progress, color = pal.muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Box(Modifier.size(36.dp).clip(CircleShape).clickable { onExpand() }.semantics { contentDescription = "تكبير النافذة" },
                contentAlignment = Alignment.Center) {
                ChevronUpGlyph(pal.accent, Modifier.size(20.dp))
            }
            Spacer(Modifier.width(6.dp))
            Box(Modifier.clip(RoundedCornerShape(50)).background(pal.brown).clickable { onStop() }.padding(horizontal = 16.dp, vertical = 9.dp)) {
                Text("إيقاف", color = pal.onBrown, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = AppType.ui)
            }
        }
    }
}

// Icon outlines are Lucide icons (ISC licence, see NOTICE), written as SVG path data on a 24-unit grid.
// LucideGlyph draws them with a constant stroke in dp, round caps and round joins, tinted by the caller.
private fun lucidePaths(vararg data: String): List<Path> = data.map { PathParser().parsePathString(it).toPath() }

private val MicOutline by lazy {
    lucidePaths("M12 2a3 3 0 0 0-3 3v7a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3Z", "M19 10v2a7 7 0 0 1-14 0v-2", "M12 19v3")
}
private val BrainOutline by lazy {
    lucidePaths(
        "M12 5a3 3 0 1 0-5.997.125 4 4 0 0 0-2.526 5.77 4 4 0 0 0 .556 6.588A4 4 0 1 0 12 18Z",
        "M12 5a3 3 0 1 1 5.997.125 4 4 0 0 1 2.526 5.77 4 4 0 0 1-.556 6.588A4 4 0 1 1 12 18Z",
        "M15 13a4.5 4.5 0 0 1-3-4 4.5 4.5 0 0 1-3 4",
        "M17.599 6.5a3 3 0 0 0 .399-1.375",
        "M6.003 5.125A3 3 0 0 0 6.401 6.5",
        "M3.477 10.896a4 4 0 0 1 .585-.396",
        "M19.938 10.5a4 4 0 0 1 .585.396",
        "M6 18a4 4 0 0 1-1.967-.516",
        "M19.967 17.484A4 4 0 0 1 18 18",
    )
}
private val GearOutline by lazy {
    lucidePaths(
        "M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z",
        "M9 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0",
    )
}
// Lucide "heart": a soft, rounded favorites mark (replaces the sharp-cornered bookmark).
private val HeartOutline by lazy {
    lucidePaths("M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z")
}
// Lucide "bookmark" (ISC, see NOTICE): used for page favorites in the page window.
private val BookmarkOutline by lazy {
    lucidePaths("m19 21-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16z")
}
private val DotsOutline by lazy {
    lucidePaths("M11 5a1 1 0 1 0 2 0a1 1 0 1 0-2 0", "M11 12a1 1 0 1 0 2 0a1 1 0 1 0-2 0", "M11 19a1 1 0 1 0 2 0a1 1 0 1 0-2 0")
}
private val BulbOutline by lazy {
    lucidePaths(
        "M15 14c.2-1 .7-1.7 1.5-2.5 1-.9 1.5-2.2 1.5-3.5A6 6 0 0 0 6 8c0 1 .2 2.2 1.5 3.5.7.7 1.3 1.5 1.5 2.5",
        "M9 18h6", "M10 22h4",
    )
}
private val ArrowLeftOutline by lazy { lucidePaths("m12 19-7-7 7-7", "M19 12H5") }
private val ArrowRightOutline by lazy { lucidePaths("M5 12h14", "m12 5 7 7-7 7") }
// Lucide "search": circle and handle. Lucide "x": two crossing strokes. Lucide "play": triangle.
private val SearchOutline by lazy { lucidePaths("M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16Z", "m21 21-4.3-4.3") }
private val CloseOutline by lazy { lucidePaths("M18 6 6 18", "m6 6 12 12") }
private val ChevronUpOutline by lazy { lucidePaths("m18 15-6-6-6 6") }
private val PlayOutline by lazy { lucidePaths("M6 3l14 9-14 9Z") }
// Two vertical bars (pause), drawn with a thick stroke.
private val PauseOutline by lazy { lucidePaths("M8 5v14", "M16 5v14") }

@Composable
private fun LucideGlyph(paths: List<Path>, color: Color, modifier: Modifier = Modifier, strokeDp: Float = 2f, fillColor: Color? = null) {
    Canvas(modifier) {
        // Draw in the 24-unit grid, then scale back; the stroke is divided by the same factor so it stays strokeDp on screen.
        val k = size.minDimension / 24f
        withTransform({ scale(k, k, Offset.Zero) }) {
            val stroke = Stroke(width = strokeDp.dp.toPx() / k, cap = StrokeCap.Round, join = StrokeJoin.Round)
            paths.forEach { p ->
                if (fillColor != null) drawPath(p, fillColor)
                drawPath(p, color, style = stroke)
            }
        }
    }
}

// Brain outline (Lucide "brain"): two lobes, a centre split and folds on each side.
@Composable
private fun BrainGlyph(color: Color, modifier: Modifier = Modifier) {
    LucideGlyph(BrainOutline, color, modifier)
}


// Margin around the reading text, and its line height as a multiple of the text size (free flow, one text per page).
private val PAGE_SIDE_PADDING = 12.dp
private val PAGE_VERTICAL_PADDING = 10.dp
// The bottom bar on its side, in landscape: a rail down the right edge, with the width and item height the Material rail uses.
internal val RAIL_WIDTH = 80.dp
private val RAIL_ITEM_HEIGHT = 64.dp
// A light shadow along the rail's inner edge, so it reads as a layer floating over the page rather than a border of it.
private val RAIL_SHADOW = 8.dp
// Landscape gives the page a margin of its own on each side, wider than the rail by a hair, so the rail can float over the
// page without ever covering the text: her own solution. It is derived from RAIL_WIDTH, not a number of its own, so the two
// cannot drift apart if the rail's width changes. On an 891dp-wide window the text keeps 683dp and its right edge sits
// 24dp clear of the rail.
private val LANDSCAPE_PAGE_SIDE_PADDING = RAIL_WIDTH + 8.dp

internal fun pageSidePadding(landscape: Boolean): Dp =
    if (landscape) LANDSCAPE_PAGE_SIDE_PADDING else PAGE_SIDE_PADDING

// The review line on screen follows the words as she recites, so it is rewritten often. Its count moves in steps of five
// words instead of on every word, and its accessibility text does not follow the words at all (see REVIEW_CARD_LABEL).
internal fun steppedCount(shown: Int, actual: Int, step: Int = 5): Int =
    if (shown < 0 || kotlin.math.abs(actual - shown) >= step) actual else shown

// What a screen reader gets for the review card: one sentence, the same for the whole review, so the card's own line never
// changes under the reader's finger and is never spoken on its own. The moments worth hearing are announced explicitly.
internal const val REVIEW_CARD_LABEL = "حالة مراجعة الحفظ. اقرأ الكلمات المخفية، أو اضغط آية لإظهارها."

/**
 * A tap on a verse during «مراجعة الحفظ». A hidden verse opens on its own, faintly; a verse she opened that way closes
 * again. Anything else (a verse already read, or one outside this review) is left alone.
 */
internal fun revealOnTap(revealed: Set<Ayah>, target: Ayah, hiddenNow: Boolean): Set<Ayah> = when {
    target in revealed -> revealed - target
    hiddenNow -> revealed + target
    else -> revealed
}

// Where the floating search box sits: the 16dp gutter the app keeps around the page, plus - in landscape - the page's own
// margin, so the box lines up with the page's text and never runs under the rail. Portrait keeps the gutter it has today.
internal fun searchLayerInset(landscape: Boolean): Dp =
    if (landscape) 16.dp + LANDSCAPE_PAGE_SIDE_PADDING else 16.dp

// A verse she taps open during «مراجعة الحفظ» is drawn in the page's own ink, held back: light enough to be clearly not the
// normal text (it is a hint, not the answer), dark enough to read and follow her memorisation by.
internal const val FAINT_INK_ALPHA = 0.45f
internal fun faintInk(ink: Color): Color = ink.copy(alpha = FAINT_INK_ALPHA)

// Continuous (vertical) mode: the strip above each page with its number.
// The word-gloss sheet shows five words on each side of the explained word when the ayah is longer than that.
private const val GLOSS_WINDOW = 5
// The alif wasla is written as U+0874 + U+06EC, the way the Warsh text writes it: the font has glyphs for both.
// U+0671 is not in the Warsh font, so it was drawn with a fallback font and looked distorted.
private const val ALIF_WASLA = "\u0874\u06EC"
private const val BASMALA_TEXT = "بِسْمِ ${ALIF_WASLA}للَّهِ ${ALIF_WASLA}لرَّحْمَٰنِ ${ALIF_WASLA}لرَّحِيمِ"

// The data numbers Al-Fatiha's basmala as ayah 0 (ayah 1 is the first verse of the text). Only surah 1 has an ayah 0.
private fun isFatihaBasmala(ayah: Ayah): Boolean = ayah.surah == 1 && ayah.number == 0

// Surah 1 counts the basmala as its first ayah, surah 9 has none, and a text that already starts with it needs no extra line.
private fun showsBasmalaLine(ayah: Ayah): Boolean =
    ayah.number == 1 && ayah.surah != 1 && ayah.surah != 9 && wordsOf(ayah.text).firstOrNull() != "بسم"

// Where the basmala ends inside an ayah 1 that opens with it (Al-Fatiha's ayah 1 is the basmala). -1 when it does not.
private fun basmalaEnd(ayah: Ayah, spans: List<WordSpan>): Int {
    if (ayah.number != 1 || ayah.surah == 9 || spans.size < 4) return -1
    if (spans[0].norm != "بسم" || !spans[3].norm.endsWith("رحيم")) return -1
    return spans[3].end
}

// The reading text of one page: a single annotated string, with the ranges needed to map a tap back to an ayah or a word.
internal class PageText(val text: AnnotatedString, private val ayahRanges: List<Triple<Int, Int, Ayah>>,
                       val ayahOffset: Map<String, Int>, val wordOffset: Map<WordSpan, Int>,
                       val inline: Map<String, InlineTextContent>,
                       private val wordRanges: List<Triple<Int, Int, WordSpan>>,
                       private val markerRanges: List<Triple<Int, Int, Ayah>>,
                       private val bannerRanges: List<Triple<Int, Int, Int>>) {
    fun ayahAt(offset: Int): Ayah? = ayahRanges.firstOrNull { offset >= it.first && offset < it.second }?.third
    // The word under a tap or a long press: the gaps between words are not words.
    fun wordAt(offset: Int): WordSpan? = wordRanges.firstOrNull { offset >= it.first && offset < it.second }?.third
    /**
     * The ayah medallion under a finger. The medallion is drawn by the font from U+06DD followed by the
     * Arabic-Indic digits (۝١٤), and the ornament reaches well past those characters' own boxes, so the
     * test is the laid-out rect of the whole span widened by most of a line on every side; when two
     * medallions are both in reach the nearer one wins.
     */
    fun markerNear(layout: TextLayoutResult, position: Offset): Ayah? {
        var best: Ayah? = null
        var bestDistance = Float.MAX_VALUE
        for ((start, end, ayah) in markerRanges) {
            if (start >= end) continue
            var left = Float.MAX_VALUE
            var top = Float.MAX_VALUE
            var right = -Float.MAX_VALUE
            var bottom = -Float.MAX_VALUE
            for (i in start until end) {
                val box = layout.getBoundingBox(i)
                if (box.left < left) left = box.left
                if (box.top < top) top = box.top
                if (box.right > right) right = box.right
                if (box.bottom > bottom) bottom = box.bottom
            }
            if (left > right) continue
            // A small margin only: a tenth of the line height sideways and a fifth up and down, measured
            // from the two characters' own boxes (the medallion's ink is about one line tall).
            val line = layout.getLineForOffset(start)
            val lineHeight = (layout.getLineBottom(line) - layout.getLineTop(line)).coerceAtLeast(1f)
            val reachX = lineHeight * 0.10f
            val reachY = lineHeight * 0.20f
            if (position.x < left - reachX || position.x > right + reachX) continue
            if (position.y < top - reachY || position.y > bottom + reachY) continue
            val cx = (left + right) / 2f
            val cy = (top + bottom) / 2f
            val dx = position.x - cx
            val dy = position.y - cy
            val distance = dx * dx + dy * dy
            if (distance < bestDistance) { bestDistance = distance; best = ayah }
        }
        return best
    }
    // The surah banner under a tap, as the surah number it belongs to.
    fun bannerAt(offset: Int): Int? = bannerRanges.firstOrNull { offset >= it.first && offset < it.second }?.third
}

// The surah name sits in an ornamental frame: a full-width block drawn inside the page text as an inline placeholder.
private val BANNER_HEIGHT = 46.dp

@Composable
private fun SurahBanner(name: String, font: FontFamily?, pal: Palette, textSize: Float, width: Dp, onTap: (() -> Unit)? = null) {
    Box(
        Modifier.width(width).height(BANNER_HEIGHT)
            .then(if (onTap != null) Modifier.clickable { onTap() } else Modifier)
            .drawBehind {
            val r = 6.dp.toPx()
            val inset = 4.dp.toPx()
            val w = size.width
            val h = size.height
            // Filled panel, then an outer gold frame and a thinner inner frame, the double border of the frame.
            drawRoundRect(color = pal.surfaceHigh, cornerRadius = CornerRadius(r))
            drawRoundRect(color = pal.gold, cornerRadius = CornerRadius(r), style = Stroke(width = 2.dp.toPx()))
            drawRoundRect(color = pal.ornament, topLeft = Offset(inset, inset), size = Size(w - 2 * inset, h - 2 * inset),
                cornerRadius = CornerRadius((r - inset / 2).coerceAtLeast(0f)), style = Stroke(width = 1.dp.toPx()))
            // A small diamond ornament at each end, on the middle line.
            val cy = h / 2
            val d = 5.dp.toPx()
            for (cx in listOf(inset + 10.dp.toPx(), w - inset - 10.dp.toPx())) {
                val diamond = Path().apply {
                    moveTo(cx, cy - d); lineTo(cx + d, cy); lineTo(cx, cy + d); lineTo(cx - d, cy); close()
                }
                drawPath(diamond, color = pal.gold)
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "سورة $name",
            color = pal.accent,
            fontWeight = FontWeight.Bold,
            fontSize = (textSize * 0.9f).sp,
            fontFamily = AppType.quran(font),
            textAlign = TextAlign.Center,
        )
    }
}

// Builds the page text. Hidden words are transparent (their space stays). Review marks colour a word: correct words keep
// the normal colour, unclear words are gray and words heard wrong are red. The highlighted ayah and the underlined word
// use the accent colour. Each ayah ends with one light ayah-number marker (U+06DD followed by the number, drawn by the
// font as a medallion) set off by a no-break space; the marker stays visible while words are hidden. The Warsh text
// itself carries no marker (see QuranRepository.cleanAyahText), so there is exactly one marker per ayah.
internal fun buildPageText(ayahs: List<Ayah>, textSize: Float, highlight: String, hidden: Set<WordSpan>,
                          marks: Map<WordSpan, WordMark>, underlined: WordSpan?, ink: Color, accent: Color,
                          pal: Palette, font: FontFamily?, density: Density, bannerWidth: Dp,
                          faintAyahs: Set<Ayah> = emptySet(),
                          onSurahTap: (Int) -> Unit = {},
                          // "surah:ayah" of the ayat whose end marker belongs to this page. Empty means every ayah keeps
                          // its marker (the printed pagination). A page that cuts an ayah keeps the marker on the page
                          // that holds the ayah's last word.
                          markerAyahs: Set<String> = emptySet()): PageText {
    val ranges = ArrayList<Triple<Int, Int, Ayah>>()
    val ayahOffset = HashMap<String, Int>()
    val wordOffset = HashMap<WordSpan, Int>()
    val inline = HashMap<String, InlineTextContent>()
    val wordRanges = ArrayList<Triple<Int, Int, WordSpan>>()
    val markerRanges = ArrayList<Triple<Int, Int, Ayah>>()
    val bannerRanges = ArrayList<Triple<Int, Int, Int>>()
    val bannerSpan = with(density) { bannerWidth.toSp() }
    val bannerHeightSpan = with(density) { BANNER_HEIGHT.toSp() }
    val text = buildAnnotatedString {
        // Words and the text between them, from `from` to `to` of the ayah. Gaps are narrow, except where normalSpaces is set (the basmala line).
        fun appendWords(ayah: Ayah, spans: List<WordSpan>, base: Color, from: Int, to: Int, normalSpaces: Boolean) {
            var pos = from
            for (span in spans) {
                if (span.start < from || span.end > to) continue
                // The gap between two words is narrowed by a smaller font size; justify then stretches it to the line width.
                if (span.start > pos) {
                    val gap = ayah.text.substring(pos, span.start)
                    val gapSize = if (gap.isBlank() && !normalSpaces) textSize * WORD_SPACE_RATIO else textSize.toFloat()
                    withStyle(SpanStyle(color = base, fontSize = gapSize.sp)) { append(gap) }
                }
                val isHidden = span in hidden
                val isUnderlined = !isHidden && span == underlined
                val color = when {
                    isHidden -> Color.Transparent
                    marks[span] == WordMark.Wrong -> pal.wrong
                    isUnderlined -> accent
                    marks[span] == WordMark.Unsure -> pal.unsure
                    // A verse opened by a tap during the review: the same ink, held back (see FAINT_INK_ALPHA). A word
                    // marked wrong or underlined keeps its own colour, so the review marks and the tracking are as before.
                    ayah in faintAyahs -> faintInk(ink)
                    else -> base
                }
                withStyle(SpanStyle(color = color, textDecoration = if (isUnderlined) TextDecoration.Underline else null)) {
                    append(ayah.text.substring(span.start, span.end))
                }
                wordOffset[span] = length - (span.end - span.start)
                wordRanges.add(Triple(length - (span.end - span.start), length, span))
                pos = span.end
            }
            val tailColor = if (ayah in faintAyahs) faintInk(ink) else base
            if (pos < to) withStyle(SpanStyle(color = tailColor)) { append(ayah.text.substring(pos, to)) }
        }
        // The ayah marker: a narrow space, then one medallion (the space is normal in the basmala line).
        // The space before the medallion is a no-break space (0.1.38): a line may never end with the medallion alone, so it
        // always stays on the line of the word before it.
        fun appendMarker(ayah: Ayah, base: Color, normalSpaces: Boolean) {
            if (ayah.number <= 0) return
            // The medallion of a verse she opened by a tap is held back with its words.
            val markColor = if (ayah in faintAyahs) faintInk(ink) else base
            withStyle(SpanStyle(color = markColor, fontSize = if (normalSpaces) textSize.sp else (textSize * WORD_SPACE_RATIO).sp)) { append("\u00A0") }
            val markStart = length
            withStyle(SpanStyle(color = markColor)) { append("۝${arabicIndic(ayah.number)}") }
            markerRanges.add(Triple(markStart, length, ayah))
        }
        var lastSurah = -1
        for (ayah in ayahs) {
            // The banner only opens a surah: a page that starts mid-surah shows no banner at its top.
            if (ayah.surah != lastSurah && ayah.number <= 1) {
                lastSurah = ayah.surah
                // The banner is one inline placeholder on its own line, so taps, scrolling and tracking offsets stay valid.
                val bannerId = "surah-${ayah.surah}"
                val surahName = ayah.surahName
                inline[bannerId] = InlineTextContent(Placeholder(bannerSpan, bannerHeightSpan, PlaceholderVerticalAlign.Center)) {
                    SurahBanner(surahName, font, pal, textSize, bannerWidth, onTap = { onSurahTap(ayah.surah) })
                }
                if (length > 0) append("\n")
                val bannerStart = length
                appendInlineContent(bannerId, "سورة $surahName")
                bannerRanges.add(Triple(bannerStart, length, ayah.surah))
                // A centred paragraph (the basmala line) already breaks the line at its boundary; a newline here as well leaves a blank line before it.
                val centredFollows = showsBasmalaLine(ayah) || isFatihaBasmala(ayah)
                if (!centredFollows) append("\n")
                if (showsBasmalaLine(ayah)) {
                    // The basmala is its own line: centred (its own paragraph), normal word spacing, the same size as the text.
                    withStyle(ParagraphStyle(textAlign = TextAlign.Center)) {
                        withStyle(SpanStyle(color = ink)) { append(BASMALA_TEXT) }
                    }
                }
            }
            val start = length
            val ayahHighlighted = highlight == "${ayah.surah}:${ayah.number}"
            val base = if (ayahHighlighted) accent else ink
            ayahOffset["${ayah.surah}:${ayah.number}"] = start
            val spans = wordSpans(ayah)
            val opener = basmalaEnd(ayah, spans)
            // Al-Fatiha's basmala is ayah 0 in the data (no medallion). It is a centred line of its own, and the next ayah starts on a new line.
            val fatihaBasmala = isFatihaBasmala(ayah)
            if (fatihaBasmala) {
                withStyle(ParagraphStyle(textAlign = TextAlign.Center)) {
                    appendWords(ayah, spans, base, 0, ayah.text.length, normalSpaces = true)
                }
            } else if (opener > 0) {
                // Ayah 1 that opens with the basmala (Al-Fatiha): the basmala is a centred line of its own, with the ayah marker.
                val restHasWords = spans.any { it.start >= opener }
                withStyle(ParagraphStyle(textAlign = TextAlign.Center)) {
                    appendWords(ayah, spans, base, 0, opener, normalSpaces = true)
                    if (!restHasWords && (markerAyahs.isEmpty() || "${ayah.surah}:${ayah.number}" in markerAyahs)) appendMarker(ayah, base, normalSpaces = true)
                }
                if (restHasWords) {
                    val restStart = (opener until ayah.text.length).firstOrNull { !ayah.text[it].isWhitespace() } ?: opener
                    appendWords(ayah, spans, base, restStart, ayah.text.length, normalSpaces = false)
                    if (markerAyahs.isEmpty() || "${ayah.surah}:${ayah.number}" in markerAyahs) appendMarker(ayah, base, normalSpaces = false)
                }
            } else {
                appendWords(ayah, spans, base, 0, ayah.text.length, normalSpaces = false)
                if (markerAyahs.isEmpty() || "${ayah.surah}:${ayah.number}" in markerAyahs) appendMarker(ayah, base, normalSpaces = false)
            }
            ranges += Triple(start, length, ayah)
            // The space between two ayat is narrow as well. The basmala line ends with a line break, so no space follows it.
            if (!fatihaBasmala) withStyle(SpanStyle(fontSize = (textSize * WORD_SPACE_RATIO).sp)) { append(" ") }
        }
    }
    return PageText(text, ranges, ayahOffset, wordOffset, inline, wordRanges, markerRanges, bannerRanges)
}


/**
 * Read-only probe for tests: what the drawing path actually laid out. It is filled by the page's own onTextLayout, so a
 * test can compare the lines on screen with the lines the pagination measured. `sync` makes the pagination run inline so
 * a test does not have to wait on a background thread.
 */
internal object PageLinesProbe {
    // Verse identity of what is really on screen: the first and last ayah drawn on each page, and the surah the footer names.
    val pageFirst = java.util.concurrent.ConcurrentHashMap<Int, String>()
    val pageLast = java.util.concurrent.ConcurrentHashMap<Int, String>()
    @Volatile var footerSurah: Int = 0
    @Volatile var footerPage: Int = 0
    @Volatile var handoffLog: String = ""
    @Volatile var handoffs: Int = 0
    // Where the time before readable text goes, in elapsed-realtime milliseconds.
    @Volatile var tLoadStart: Long = 0
    @Volatile var tLoadDone: Long = 0
    @Volatile var tReaderComposed: Long = 0
    @Volatile var tGraceFired: Long = 0
    @Volatile var tFirstText: Long = 0
    val lines = java.util.concurrent.ConcurrentHashMap<Int, Int>()
    val textStart = java.util.concurrent.ConcurrentHashMap<Int, String>()
    val textLen = java.util.concurrent.ConcurrentHashMap<Int, Int>()
    val drawnWidth = java.util.concurrent.ConcurrentHashMap<Int, Int>()
    val hasBanner = java.util.concurrent.ConcurrentHashMap<Int, Boolean>()
    val gen = java.util.concurrent.ConcurrentHashMap<Int, Int>()
    @Volatile var generation = 0
    @Volatile var paginationWidthPx = 0f
    @Volatile var paginationTextSize = 0f
    @Volatile var viewportWidthPx = 0
    @Volatile var pagesTotal = -1
    @Volatile var sync = false
}


// A short tick each time a wheel comes to rest on a new value: the hizb wheel and the page ruler both use it. It is a
// system click, so it follows the phone's own sound settings and never plays over recitation, which has its own player.
/** What the harness needs to know about the open window: where it ends, and how much of it the navigation bar covers. */
/**
 * Where each of the bar's three items sits on screen, in the order the bar lists them, one holder per bar drawn (the
 * reader's own bar and the one a window draws). The harness uses it to check that both bars read the same way round.
 */
internal object BarProbe {
    class Bar(val direction: String) { val x = java.util.Collections.synchronizedMap(LinkedHashMap<String, Float>()) }
    @Volatile var bars: MutableList<Bar> = java.util.Collections.synchronizedList(mutableListOf())
    fun newBar(direction: String): Bar = Bar(direction).also { if (BuildConfig.DEBUG) bars.add(it) }
    fun reset() { bars = java.util.Collections.synchronizedList(mutableListOf()) }
}

/**
 * The tab-tap cross-slide, held above the window layer for the whole time the reader is open. The animated value has
 * to survive the swap and every remount of the layer: created inside the layer, a remount would start the arriving
 * window at its final offset and the motion would vanish with nothing to show for it.
 */
private class WindowSwapState {
    /** 1 at the start offset of a swap, 0 when the arriving window is in its place. Read at draw time only. */
    val progress = mutableFloatStateOf(0f)
    /** The tab the previous composition showed: the one leaving, and the side the arriving one comes from. */
    var shownTab by mutableStateOf("")
    /** True while the frame loop is running, so composition knows the start offset is already on screen. */
    var animating by mutableStateOf(false)
    /** The tab whose start offset has been put in place during composition. Plain field: never observed. */
    var primedFor: String = ""
}

internal object WindowProbe {
    /** Which tab the reader's own bar shows as selected. Set where the reader draws the bar, never by a window. */
    @Volatile var readerTab: String = ""
    @Volatile var surfaceBottom: Float = -1f
    @Volatile var surfaceHeight: Float = -1f
    @Volatile var navInset: Int = -1
    @Volatile var screenHeight: Int = -1
    /** Where the reader's bar begins on screen, so a test can check a list reaches it. */
    @Volatile var barTopY: Float = -1f
    /** The reader's bar in full: its items plus the strip under them, so a sheet can end exactly at its top. */
    @Volatile var readerBarHeightPx: Float = 0f
    /** Harness hook: bump it to send the surah list to its last row. Compose state, so the list sees the change. */
    var surahScrollToken by androidx.compose.runtime.mutableIntStateOf(0)
    /** Harness hook: surah, ayah, zero-based word index - opens that word's explanation. Compose state. */
    var forcedGloss by androidx.compose.runtime.mutableStateOf<List<Int>?>(null)
    /** Set by the harness to stand in for a real navigation bar the harness does not draw. -1 means off. */
    @Volatile var forcedNavInsetDp: Int = -1
    /** The slide value of each drawn frame while a window swap runs, with its direction and the travel width. */
    val slideFrames: MutableList<FloatArray> = java.util.Collections.synchronizedList(mutableListOf())
    /** Start of the current swap on the probe's own clock, so each recorded frame carries its time in ms. */
    @Volatile private var slideT0 = System.nanoTime()
    fun noteSlide(v: Float, dir: Int, w: Float) {
        if (slideFrames.size < 400) {
            val ms = (System.nanoTime() - slideT0) / 1_000_000f
            slideFrames.add(floatArrayOf(v, dir.toFloat(), w, ms))
        }
    }
    fun resetSlide() { slideFrames.clear(); slideT0 = System.nanoTime() }

    /** Where each window that is on screen sits, left and width in root coordinates, newest first. */
    /** Each window the layout placed: left edge, width, and which window it is, so a frame can be read per window. */
    val surfaceXs: MutableList<Triple<Float, Float, String>> = java.util.Collections.synchronizedList(mutableListOf())
    fun noteSurface(x: Float, w: Float, tab: String) { if (BuildConfig.DEBUG) surfaceXs.add(Triple(x, w, tab)) }
    fun resetSurfaces() { surfaceXs.clear() }
}

internal object WheelTick {
    /** The page the ruler's marker is sitting on, for the harness only. */
    @Volatile var centredPage: Int = -1
    /** The page of the last ruler tick, for the harness only. */
    @Volatile var lastTickPage: Int = -1
    /** How many times a wheel asked to be felt, and how many times it asked for its own tone. Harness counters. */
    @Volatile var haptics: Int = 0
    @Volatile var sounds: Int = 0
    /**
     * Temporary, for her: how many vibrations the app asked for, and how many the vibrator service accepted without
     * throwing. Shown in the hizb window's corner until she reports what her phone does. Compose state so the number
     * on screen follows the wheel.
     */
    var asked by androidx.compose.runtime.mutableIntStateOf(0)
    var accepted by androidx.compose.runtime.mutableIntStateOf(0)

    /**
     * One wheel step: a short vibration and a short tone the app plays itself, so neither depends on the phone's
     * touch-sound setting. The vibration also depends on the phone's vibration setting, which the app cannot override.
     */
    /** How many ticks were actually played, as opposed to attempted: the harness counts these. */
    @Volatile var played: Int = 0
    private var vibrator: android.os.Vibrator? = null

    /**
     * A buzz on a channel that is not touch feedback. Android 13+ carries VibrationAttributes with USAGE_UNKNOWN;
     * Android 12 and 12L carry AudioAttributes USAGE_ASSISTANCE_SONIFICATION, the only non-touch usage those
     * versions accept. Neither is gated by the phone's touch-vibration setting - which is what swallowed the tick
     * while the service still reported every call as accepted.
     */
    fun buzz(context: android.content.Context, ms: Long, amplitude: Int): Boolean = runCatching {
        val v = vibrator ?: (context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator).also { vibrator = it }
        val effect = android.os.VibrationEffect.createOneShot(ms, amplitude)
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            v.vibrate(effect, android.os.VibrationAttributes.createForUsage(android.os.VibrationAttributes.USAGE_UNKNOWN))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(effect, android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build())
        }
        true
    }.getOrDefault(false)



    fun play(view: android.view.View, context: android.content.Context) {
        if (BuildConfig.DEBUG) { haptics++; asked++ }
        // The vibrator service first, and the view's haptic only as a last attempt: a haptic asked of a dialog's view
        // can be dropped silently, and a one-shot at a low amplitude is below what a phone can render. 60 ms at the
        // maximum amplitude, so the buzz is unmistakable; then the click Android itself uses; then the view. The app
        // holds VIBRATE.
        val buzzed = buzz(context, 60L, 255) || runCatching {
            val v = vibrator ?: (context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator).also { vibrator = it }
            v.vibrate(android.os.VibrationEffect.createPredefined(android.os.VibrationEffect.EFFECT_CLICK))
            true
        }.getOrDefault(false)
        if (buzzed && BuildConfig.DEBUG) accepted++
        val felt = buzzed || runCatching {
            view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
        }.getOrDefault(false)
        if (BuildConfig.DEBUG) sounds++
        // The generator is made for this tick and released a moment later, so none is held open between ticks and none
        // outlives the window. A failure here is counted as a failure now, so a phone where the generator cannot be made
        // shows up as no sound instead of a rising counter with silence behind it.
        val sounded = runCatching {
            val t = android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 60)
            t.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 12)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ runCatching { t.release() } }, 150)
        }.isSuccess
        if (felt && sounded && BuildConfig.DEBUG) played++
    }
}

private val WheelItemHeight = 52.dp

// Value v sits at LazyColumn index v, so hizb 1 (value 0) is at the top and the list grows downward.
private fun wheelIndexOf(value: Int, count: Int): Int = value.coerceIn(0, count - 1)
private fun wheelValueAt(index: Int, count: Int): Int = index.coerceIn(0, count - 1)

// One vertical ruler: whichever item sits under the gold band is the selected value.
// Motion is a snap fling (the list keeps moving and slows down, then glides to the nearest tick under the band).
// The parent is told the new value only when the wheel comes to rest, so nothing is updated or recomposed
// during the fling and the fling is not interrupted by the wheel's own state changes.
// Ticks recede: at the band they are full size and opaque, at the ends of the viewport they are smaller and fainter.
// That is set in a graphics layer that reads the list's layout when drawn, so it does not recompose during motion.
// A tap on a tick glides it under the band.
@Composable
private fun VerticalWheel(
    value: Int,
    count: Int,
    modifier: Modifier,
    onValueChange: (Int) -> Unit,
    ruler: Boolean = false,
    itemContent: @Composable (value: Int, centred: Boolean) -> Unit,
) {
    val pal = LocalPalette.current
    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = wheelIndexOf(value, count))
    // Hidden until it has been centred on the current value the first time.
    val settled = remember { mutableStateOf(false) }
    // The tick under the band, followed on screen while the wheel moves.
    val centred by remember { derivedStateOf { centredRulerIndex(listState) } }
    val scope = rememberCoroutineScope()

    Box(modifier.clip(RoundedCornerShape(24.dp)).background(pal.ruler)) {
        // The hizb wheel carries a scale down one side, read the same way as the page picker's ruler: a tick per hizb,
        // a longer tick every fifth, and the longest at the band. It sits on the start side (the right in this RTL app),
        // which is where the page ruler puts its scale and where the eye already looks for the scale in these windows.
        if (ruler) {
            Canvas(Modifier.align(Alignment.CenterStart).width(18.dp).fillMaxHeight()) {
                val info = listState.layoutInfo
                val centreY = size.height / 2f
                val tick = pal.rulerTick
                info.visibleItemsInfo.forEach { item ->
                    val y = item.offset + item.size / 2f
                    val distance = kotlin.math.abs(y - centreY)
                    val atBand = distance < item.size / 2f
                    val fifth = (item.index + 1) % 5 == 0
                    val length = when {
                        atBand -> 16.dp.toPx()
                        fifth -> 11.dp.toPx()
                        else -> 7.dp.toPx()
                    }
                    val alpha = (1f - (distance / (size.height / 2f)) * 0.7f).coerceIn(0.25f, 1f)
                    drawLine(color = tick.copy(alpha = if (atBand) 1f else alpha),
                        start = Offset(size.width - length, y), end = Offset(size.width, y),
                        strokeWidth = if (atBand) 2.4.dp.toPx() else 1.2.dp.toPx())
                }
            }
        }
        // No frame around the selected value (her request): the selection reads from the colour and the weight of
        // the label itself, which are set by the item content.
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Half the viewport minus half an item above and below, so the first and last values can sit under the band.
            val edgePadding = (maxHeight - WheelItemHeight) / 2

            LaunchedEffect(maxHeight) {
                snapshotFlow { listState.layoutInfo.visibleItemsInfo.isNotEmpty() }.first { it }
                try {
                    listState.centreRulerItem(wheelIndexOf(latestValue, count), animated = false)
                } finally {
                    settled.value = true
                }
            }

            // Value changed from outside (the dialog opened, or the wheel was reset): slide to it.
            // A value the wheel reported itself is already under the band, so nothing moves.
            LaunchedEffect(value) {
                if (!settled.value) return@LaunchedEffect
                val index = wheelIndexOf(value, count)
                if (centredRulerIndex(listState) == index) return@LaunchedEffect
                listState.centreRulerItem(index, animated = true)
            }

            // A short tick each time a new value passes under the band, so the wheel can be felt as well as seen.
            val wheelView = androidx.compose.ui.platform.LocalView.current
            val tickContext = androidx.compose.ui.platform.LocalContext.current
            LaunchedEffect(listState) {
                // One step is felt for every value the wheel passes, not only for the values a frame happens to land on,
                // so a fast flick still ticks instead of jumping silently. At most four at a time, so a hard fling does
                // not fire a burst.
                var lastIndex = -1
                snapshotFlow { centredRulerIndex(listState) }
                    .distinctUntilChanged()
                    .collect { index ->
                        if (!settled.value || index == null) return@collect
                        if (lastIndex < 0) { lastIndex = index; return@collect }
                        val from = lastIndex
                        lastIndex = index
                        val step = if (index > from) 1 else -1
                        var i = from + step
                        var fired = 0
                        while (fired < 4 && (if (step > 0) i <= index else i >= index)) {
                            WheelTick.play(wheelView, tickContext); fired++; i += step
                        }
                    }
            }

            // When the wheel comes to rest, report the tick under the band.
            LaunchedEffect(listState) {
                snapshotFlow { listState.isScrollInProgress }
                    .distinctUntilChanged()
                    .collect { moving ->
                        if (moving || !settled.value) return@collect
                        val index = centredRulerIndex(listState) ?: return@collect
                        val reported = wheelValueAt(index, count)
                        if (reported != latestValue) latestOnValueChange(reported)
                    }
            }

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = edgePadding),
                flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                modifier = Modifier.fillMaxSize().alpha(if (settled.value) 1f else 0f),
            ) {
                items(count) { index ->
                    Box(
                        Modifier.fillMaxWidth().height(WheelItemHeight)
                            .graphicsLayer {
                                // How far this tick is from the centre of the viewport: 0 at the band, 1 at the ends.
                                // Full size at the band, and at three ticks away (or further) the smallest and faintest.
                                val info = listState.layoutInfo
                                val item = info.visibleItemsInfo.firstOrNull { it.index == index }
                                val step = WheelItemHeight.toPx() * 3f
                                val ratio = if (item == null || step <= 0f) 1f else {
                                    val centre = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                                    (abs(item.offset + item.size / 2f - centre) / step).coerceIn(0f, 1f)
                                }
                                scaleX = 1f - 0.4f * ratio
                                scaleY = scaleX
                                alpha = 1f - 0.6f * ratio
                            }
                            .clickable { scope.launch { listState.centreRulerItem(index, animated = true) } },
                        contentAlignment = Alignment.Center,
                    ) {
                        itemContent(wheelValueAt(index, count), index == centred)
                    }
                }
            }

        }
    }
}

@Composable
private fun SurahNumberBadge(number: Int, isFavorite: Boolean, onClick: () -> Unit) {
    val pal = LocalPalette.current
    // Favorites get a solid light-gold disc and bold dark text; other numbers keep the dashed ring.
    Box(Modifier.size(48.dp).clip(CircleShape).background(if (isFavorite) pal.favBadge else Color.Transparent).drawBehind {
        if (!isFavorite) drawCircle(color = pal.divider, style = Stroke(width = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.6.dp.toPx(), 3.3.dp.toPx()))))
    }.clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(westernNumber(number), color = if (isFavorite) pal.onFavBadge else pal.strong, fontSize = 19.sp,
            fontWeight = if (isFavorite) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal)
    }
}

// Page favorites icon: Lucide bookmark, outline when off, solid gold when on.
@Composable
private fun BookmarkGlyph(isMarked: Boolean, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    if (isMarked) LucideGlyph(BookmarkOutline, pal.gold, modifier, fillColor = pal.gold)
    else LucideGlyph(BookmarkOutline, pal.strong, modifier)
}

// One shared favorites icon for every favorites spot: Lucide heart, outline when off, solid gold when on.
@Composable
private fun FavoriteGlyph(isFavorite: Boolean, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    if (isFavorite) LucideGlyph(HeartOutline, pal.gold, modifier, fillColor = pal.gold)
    else LucideGlyph(HeartOutline, pal.strong, modifier)
}

// Search results: the list of hits (surah name, ayah number, snippet with the match highlighted), or a short Arabic note.
/**
 * Drops a head like «الميمنة: » from a gloss only when the text before the first colon is the word itself. The CSV
 * spells the word and its head slightly differently in places (the superscript alef written out, hamza forms), so the
 * comparison ignores marks and tatweel, folds the alef forms, the alef maqsura and the ta marbuta, and accepts either
 * spelling of the superscript alef. A head that is not the word is left alone, and a row is never left empty.
 * Her rule: the gloss text itself is never changed - this only removes a head that repeats the word.
 */
internal fun withoutGlossHead(word: String, gloss: String): String {
    val first = gloss.indexOf(':')
    if (first <= 0) return gloss
    var rest = gloss.substring(first + 1).trimStart()
    if (rest.isEmpty()) return gloss
    // A head repeated after the first one, e.g. «بعوضة: البعوضة: حشرة صغيرة». Only a segment that is the word itself
    // is removed here; anything else is left, because cutting it would cut the explanation.
    while (true) {
        val c = rest.indexOf(':')
        if (c <= 0) break
        val head = rest.substring(0, c)
        val after = rest.substring(c + 1).trimStart()
        if (after.isEmpty() || !sameHeadWord(head, word)) break
        rest = after
    }
    return rest
}

/** Whether a segment is the word itself, written out any of the ways the CSV writes it. */
internal fun sameHeadWord(head: String, word: String): Boolean {
    val a = headKey(head)
    val b = headKey(word)
    if (a.isEmpty() || b.isEmpty()) return false
    return a == b || a.removePrefix("\u0627\u0644") == b.removePrefix("\u0627\u0644") || a in b || b in a
}

// The weak letters and the hamza forms, which the CSV writes differently from the ayah text and which a head may add
// or drop («الصلاة» for ٱلصَّلَوٰةَ, «العاقبة» for ٱلْعَقَبَةَ, «الرب» for رَبِّ).
private val HEAD_WEAK = setOf('\u0627', '\u0648', '\u064a', '\u0621', '\u0623', '\u0625', '\u0622',
    '\u0671', '\u0624', '\u0626', '\u0649')

/**
 * The letters a word and its head have in common: no marks, no tatweel, none of the font's own letter forms
 * (U+0870..U+08FF, which the ayah text uses where the CSV writes an ordinary letter), no Quranic marks, and no weak
 * letters or hamza forms.
 */
private fun headKey(s: String): String {
    val out = StringBuilder()
    for (ch in s) {
        val code = ch.code
        if (ch == '\u0640' || ch in HEAD_WEAK) continue
        if (code in 0x0870..0x08FF || code in 0x06D6..0x06ED) continue
        if (Character.getType(ch) == Character.NON_SPACING_MARK.toInt() ||
            Character.getType(ch) == Character.ENCLOSING_MARK.toInt()) continue
        out.append(if (ch == '\u0629') '\u0647' else ch)
    }
    return out.toString().trim()
}

/** The search results as a page: the count, then one row per hit. [bottomPad] keeps the last row clear of the page bar. */
@Composable
private fun SearchResultsPage(outcome: QuranSearch.Outcome?, query: String, loaded: Boolean, loadError: String, font: FontFamily?,
                              bottomPad: Dp, modifier: Modifier = Modifier, onPeek: (Ayah) -> Unit, onOpen: (Ayah) -> Unit) {
    val pal = LocalPalette.current
    Box(modifier, contentAlignment = Alignment.Center) {
        if (!loaded) {
            Text(if (loadError.isNotEmpty()) "تعذّر تحميل نص القرآن الكامل. أعد فتح التطبيق بعد قليل."
                else "نص القرآن الكامل ما زال يُحمَّل. جرّب البحث بعد لحظات.",
                color = pal.muted, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
        } else if (outcome == null || outcome.query != query) {
            CircularProgressIndicator(color = pal.accent)
        } else if (outcome.total == 0) {
            Text("لا توجد نتائج في القرآن الكامل", color = pal.muted, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
        } else {
            Column(Modifier.fillMaxSize()) {
                val note = if (outcome.total > outcome.hits.size)
                    "تم عرض أول ${westernNumber(outcome.hits.size)} نتيجة من أصل ${westernNumber(outcome.total)}. ضيّق كلمات البحث لرؤية نتائج أقل."
                else "عدد النتائج: ${westernNumber(outcome.total)}"
                Text(note, color = pal.muted, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp))
                Text("اضغط نتيجة لفتح صفحتها، واضغط مطولاً لرؤية الآية وما قبلها وما بعدها.", color = pal.muted, fontSize = 12.sp,
                    lineHeight = 18.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp))
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 0.dp, end = 0.dp, top = 4.dp, bottom = bottomPad + 16.dp)) {
                    items(outcome.hits) { hit -> SearchHitRow(hit, font, onPeek, onOpen) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SearchHitRow(hit: QuranSearch.Hit, font: FontFamily?, onPeek: (Ayah) -> Unit, onOpen: (Ayah) -> Unit) {
    val pal = LocalPalette.current
    val snippet = buildAnnotatedString {
        append(hit.snippet.substring(0, hit.from))
        withStyle(SpanStyle(color = pal.accent, fontWeight = FontWeight.Bold, background = pal.accent.copy(alpha = .16f))) {
            append(hit.snippet.substring(hit.from, hit.to))
        }
        append(hit.snippet.substring(hit.to))
    }
    Surface(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(18.dp))
        .combinedClickable(onClick = { onOpen(hit.ayah) }, onLongClick = { onPeek(hit.ayah) }),
        shape = RoundedCornerShape(18.dp), color = pal.surface) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text("${hit.ayah.surahName} - الآية ${westernNumber(hit.ayah.number)} · صفحة ${westernNumber(hit.ayah.page)}",
                color = pal.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(snippet, color = pal.ink, fontSize = 17.sp, lineHeight = 28.sp, fontFamily = AppType.quran(font))
        }
    }
}

/**
 * The window a long press on a search result opens: the ayah before the hit, the hit itself and the ayah after it, all from
 * the same surah. The whole window is at most half the screen tall, and the text scrolls inside it when the three ayat are
 * longer than that, so the window is the smaller of "three ayat" and "half the screen".
 */
@Composable
private fun AyahPeekWindow(ayahs: List<Ayah>, target: Ayah, font: FontFamily?, onDismiss: () -> Unit, onOpen: () -> Unit) {
    val pal = LocalPalette.current
    val halfScreen = (LocalConfiguration.current.screenHeightDp / 2).dp
    val shown = remember(ayahs, target) {
        val inSurah = ayahs.filter { it.surah == target.surah && it.number > 0 }
        val at = inSurah.indexOfFirst { it.number == target.number }
        // A hit on the basmala row of al-Fatiha (ayah 0) is not in the numbered list: it has no ayah before it.
        val before = if (at > 0) inSurah[at - 1] else null
        val after = if (at >= 0) inSurah.getOrNull(at + 1) else inSurah.firstOrNull()
        listOfNotNull(before, target, after)
    }
    WindowLayer(onDismiss = onDismiss) { win ->
        WindowSurface(win, "", bottomPad = 0.dp) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(Modifier.fillMaxWidth().heightIn(max = halfScreen).padding(start = 22.dp, end = 22.dp, bottom = 8.dp)) {
                    // Her change: the sheet's one action now sits at the top, on the left edge of the sheet (the end side in
                    // RTL, not the start side), under the name «فتح الصفحة». The header keeps the start side.
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("${target.surahName} - الآية ${westernNumber(target.number)}", color = pal.accent, fontSize = 15.sp,
                            fontWeight = FontWeight.Bold, fontFamily = AppType.ui, modifier = Modifier.weight(1f))
                        TextButton(onClick = { win.close { onOpen() } }) {
                            Text("فتح الصفحة", color = pal.accent, fontSize = 16.sp, fontFamily = AppType.ui)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState())) {
                        shown.forEach { a ->
                            val current = a.number == target.number && a.surah == target.surah
                            Text("الآية ${westernNumber(a.number)}", color = pal.muted, fontSize = 12.sp, fontFamily = AppType.ui,
                                modifier = Modifier.padding(top = 6.dp))
                            Text(a.text, color = if (current) pal.ink else pal.ink.copy(alpha = 0.7f), fontSize = 24.sp, lineHeight = 42.sp,
                                fontFamily = AppType.quran(font),
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                    .background(if (current) pal.accent.copy(alpha = .12f) else Color.Transparent)
                                    .padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                    Spacer(Modifier.navigationBarsPadding())
                }
            }
        }
    }
}

/**
 * The surah picker, on its own: the favourites filter, the hint card, the list of the hundred and fourteen and the
 * play button on each row. Everything it reads comes in as a parameter and everything it changes goes out through a
 * callback, so it owns no state of its own.
 */
@Composable
private fun SurahPickerWindow(
    drag: DragDismissState,
    options: List<Pair<Int, String>>,
    favoriteOnly: Boolean,
    showHint: Boolean,
    selectedSurah: Int,
    favorites: Set<Int>,
    font: FontFamily?,
    onToggleFavorites: () -> Unit,
    onDismissHint: () -> Unit,
    onPick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onPlay: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val pal = LocalPalette.current
    val visibleOptions = options
                    // The list scrolls, so this window takes a share of the screen rather than its full content height.
                    Column(Modifier.fillMaxWidth().fillMaxHeight()
                            // 18dp above the header for the close button, nothing below the list: the list's own 8dp
                            // of bottom padding is the whole gap between the last row and the bar.
                            .padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 0.dp)) {
                        Box(Modifier.fillMaxWidth().height(56.dp)) {
                            Text("السُّوَر", Modifier.align(Alignment.Center), color = pal.strong, fontSize = 22.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Surface(shape = CircleShape, color = pal.surface, modifier = Modifier.align(Alignment.CenterEnd).size(44.dp).clickable { onToggleFavorites() }) {
                                // Lucide heart: outline when the list is all surahs, solid gold while only favorites are shown.
                                Box(contentAlignment = Alignment.Center) { FavoriteGlyph(favoriteOnly, Modifier.size(26.dp)) }
                            }
                            // The pickers' close button: the same 46dp circle in the surface-high tone, the same 20dp
                            // glyph, the same distance from the top (18dp + half a 56dp row) and from the end edge
                            // (14dp of the window's own padding plus 8dp here, plus half the button).
                            Box(Modifier.align(Alignment.CenterStart).padding(end = 8.dp).size(46.dp).clip(CircleShape).background(pal.surfaceHigh)
                                .clickable { onClose() }, contentAlignment = Alignment.Center) {
                                CloseGlyph(pal.strong, Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        if (showHint) {
                            Surface(Modifier.fillMaxWidth().padding(horizontal = 2.dp).padding(bottom = 30.dp), shape = RoundedCornerShape(30.dp), color = pal.surface) {
                                Surface(Modifier.padding(11.dp), shape = RoundedCornerShape(26.dp), color = pal.surfaceHigh) {
                                    Row(Modifier.fillMaxWidth().heightIn(min = 108.dp).padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        BulbIcon(Modifier.size(38.dp))
                                        Column(Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.End) {
                                            Text("وصول أسرع للسور", color = pal.ink, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, textAlign = TextAlign.End)
                                            Text("إذا كانت هناك سور تقرأها بشكل مستمر للوصول أسرع إليها اضغط على رقم السورة لإضافتها لقائمة المفضلة.",
                                                color = pal.muted, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.End)
                                        }
                                        Surface(shape = CircleShape, color = pal.divider, modifier = Modifier.size(27.dp).clickable {
                                                onDismissHint()
                                            }) {
                                            Box(contentAlignment = Alignment.Center) { CloseGlyph(pal.muted, Modifier.size(14.dp)) }
                                        }
                                    }
                                }
                            }
                        }
                        Surface(Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(31.dp), color = pal.surface) {
                            Box(Modifier.fillMaxSize()) {
                                val rowPx = with(LocalDensity.current) { 68.7.dp.toPx() }
                                val currentIdx = visibleOptions.indexOfFirst { it.first == selectedSurah }.coerceAtLeast(0)
                                val estViewport = with(LocalDensity.current) { (LocalConfiguration.current.screenHeightDp * 0.95f - 94f).dp.toPx() }
                                fun centreArgs(viewport: Float): Pair<Int, Int> {
                                    val target = viewport / 2f - rowPx / 2f
                                    val k = (target / rowPx).toInt()
                                    val r = target - k * rowPx
                                    val first = currentIdx - (k + 1)
                                    return if (first < 0) 0 to 0 else first to (rowPx - r).toInt().coerceAtLeast(0)
                                }
                                val surahListState = remember { val (i, o) = centreArgs(estViewport); LazyListState(i, o) }
                                // Harness hook: jump to the end of the list, so the last row's edge can be rendered.
                                LaunchedEffect(WindowProbe.surahScrollToken) {
                                    if (WindowProbe.surahScrollToken > 0) {
                                        // A big offset: the list clamps it to its maximum, which is the true end.
                                        surahListState.scrollToItem(visibleOptions.lastIndex.coerceAtLeast(0), 5000)
                                    }
                                }
                                LaunchedEffect(Unit) {
                                    val vp = snapshotFlow { surahListState.layoutInfo.viewportSize.height }.first { it > 0 }
                                    val (i, o) = centreArgs(vp.toFloat() - 0f)
                                    surahListState.scrollToItem(i, o)
                                }
                                LazyColumn(Modifier.fillMaxSize().padding(horizontal = 8.dp), state = surahListState, contentPadding = PaddingValues(top = 10.dp, bottom = 8.dp)) {
                                    items(visibleOptions) { (number, name) ->
                                        Column {
                                            // Forced right-to-left: number on the right, then the name, the مكية/مدنية tag, and play on the far left.
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Row(Modifier.fillMaxWidth().height(68.dp)
                                                .background(if (number == selectedSurah) pal.surfaceHigh else Color.Transparent, RoundedCornerShape(11.dp))
                                                .clickable { onPick(number) }
                                                .padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                                SurahNumberBadge(number, number in favorites) { onToggleFavorite(number) }
                                                Column(Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("سورة $name", color = pal.gold, fontSize = 21.sp, lineHeight = 26.sp,
                                                        fontFamily = AppType.quran(font), textAlign = TextAlign.Center)
                                                }
                                                Surface(shape = RoundedCornerShape(10.dp), color = pal.surahBadge) {
                                                    Text(if (number in MadaniSurahs) "مدنية" else "مكية", color = pal.onSurahBadge, fontSize = 13.sp,
                                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Surface(shape = CircleShape, color = pal.surface, modifier = Modifier.size(34.dp).clickable { onPlay(number) }) {
                                                    Box(contentAlignment = Alignment.Center) { PlayGlyph(pal.gold, Modifier.size(15.dp)) }
                                                }
                                            }
                                            }
                                            HorizontalDivider(Modifier.padding(horizontal = 9.dp), color = pal.divider, thickness = 0.7.dp)
                                        }
                                    }
                                }
                                // The rows dissolve into the sheet's own fill at both edges instead of being sliced by them
                                // (her request): a fade to the sheet's flat colour, not a card and not a bar. No padding is
                                // added, so the last row still reaches the bar when the list ends.
                                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(28.dp)
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, pal.surface))))
                                Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(28.dp)
                                    .background(Brush.verticalGradient(listOf(pal.surface, Color.Transparent))))
                            }
                        }
                    }
}

/**
 * The hizb picker, on its own: the saved mark, the ruler of the sixty hizbs, the hizb it would take her to and the
 * button that goes there. Everything it reads comes in as a parameter and everything it changes goes out through a
 * callback, so it owns no state of its own.
 */
@Composable
private fun HizbPickerWindow(
    drag: DragDismissState,
    target: Int,
    bookmark: Int,
    start: Ayah?,
    onTarget: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    onGo: (Ayah) -> Unit,
    onClose: () -> Unit,
) {
    val pal = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    // Laid out left to right on every phone.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = 22.dp, vertical = 18.dp)) {
                            Box(Modifier.fillMaxWidth().height(56.dp)) {
                                // Reference mark for this hizb: saves it (the wheel then shows the mark beside its name). 48 dp touch target.
                                Box(Modifier.align(Alignment.CenterStart).size(48.dp).clip(CircleShape)
                                    .clickable { onToggleBookmark() }, contentAlignment = Alignment.Center) {
                                    BookmarkGlyph(target == bookmark, Modifier.size(30.dp))
                                }
                                Box(Modifier.align(Alignment.CenterEnd).size(46.dp).clip(CircleShape).background(pal.surfaceHigh)
                                    .clickable { onClose() }, contentAlignment = Alignment.Center) { CloseGlyph(pal.strong, Modifier.size(20.dp)) }
                            }
                            Spacer(Modifier.height(4.dp))
                            // The hizb ruler: hizbs only, top to bottom from hizb 1 to hizb 60. Ticks at the ends look smaller and fainter.
                            // Changing the hizb does not touch the ruler, so the selected position stays the same.
                            // Narrower than the full dialog width: about 60%, centred, but never narrower than 180dp so the labels fit.
                            BoxWithConstraints(Modifier.fillMaxWidth().height(320.dp)) {
                                val wheelWidth = (maxWidth * 0.6f).coerceAtLeast(180.dp).coerceAtMost(maxWidth)
                                VerticalWheel(value = target - 1, count = 60, ruler = true,
                                    modifier = Modifier.align(Alignment.TopCenter).width(wheelWidth).fillMaxHeight(),
                                    onValueChange = { onTarget(it + 1) }) { v, centred ->
                                    val hizbColor = when {
                                        centred -> pal.accent
                                        (v + 1) == bookmark -> pal.gold
                                        else -> pal.ink
                                    }
                                    // The saved hizb shows a filled reference mark beside its name, in the primary colour.
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                        Text(hizbOrdinal(v + 1), color = hizbColor, fontSize = 20.sp,
                                            fontWeight = if (centred) FontWeight.Bold else FontWeight.Normal,
                                            fontFamily = AppType.ui, maxLines = 1, softWrap = false)
                                        if ((v + 1) == bookmark) {
                                            Spacer(Modifier.width(4.dp))
                                            LucideGlyph(BookmarkOutline, pal.accent, Modifier.size(18.dp), strokeDp = 2f, fillColor = pal.accent)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            // The hizb title and its subtitle sit under the wheel, the same shape as the page window.
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                    Text("الحزب", color = pal.accent, fontSize = 24.sp, fontFamily = AppType.ui,
                                        style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Rtl),
                                        modifier = Modifier.alignByBaseline())
                                    Spacer(Modifier.width(6.dp))
                                    Text(westernNumber(target), color = pal.accent, fontSize = 21.sp, fontFamily = AppType.ui,
                                        style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Rtl),
                                        modifier = Modifier.alignByBaseline())
                                }
                            }
                            Text(start?.let { "سورة ${it.surahName} - الآية ${westernNumber(it.number)} - صفحة ${westernNumber(it.page)}" } ?: "غير متوفر",
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp), color = pal.muted, fontSize = 15.sp, textAlign = TextAlign.Center)
                            // The button sits on the sheet's bottom edge whatever the sheet's height is.
                            Spacer(Modifier.weight(1f))
                            Button(onClick = {
                                start?.let { onGo(it) }
                            }, enabled = start != null, modifier = Modifier.fillMaxWidth().height(54.dp),
                                shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = pal.surahBadge, contentColor = pal.accent)) {
                                Text("انتقال", fontSize = 21.sp)
                            }
                        }
    }
}

/**
 * The page picker, on its own: the ayah preview, the ruler, the page it would take her to and the two step buttons.
 * Everything it reads comes in as a parameter and everything it changes goes out through a callback, so it can be
 * worked on without touching the reader's own state.
 */
@Composable
private fun PagePickerWindow(
    drag: DragDismissState,
    target: Int,
    preview: String,
    surahName: String,
    bookmarked: Boolean,
    bookmarks: Set<Int>,
    pageTotal: Int,
    font: FontFamily?,
    onTarget: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    onGo: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val pal = LocalPalette.current
    Column(Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = 22.dp, vertical = 18.dp)) {
        Box(Modifier.fillMaxWidth().height(56.dp)) {
            BookmarkGlyph(bookmarked, Modifier.align(Alignment.CenterStart).size(30.dp)
                .clickable { onToggleBookmark() })
            Box(Modifier.align(Alignment.CenterEnd).size(46.dp).clip(CircleShape).background(pal.surfaceHigh)
                .clickable { onClose() }, contentAlignment = Alignment.Center) { CloseGlyph(pal.strong, Modifier.size(20.dp)) }
        }
        Spacer(Modifier.height(8.dp))
        // The ayah preview, then the ruler, then the page title under the ruler (her request). The window is only as
        // tall as this, so the empty gap that used to sit above the ruler is gone.
        Text(preview, modifier = Modifier.fillMaxWidth(),
            color = pal.strong, fontSize = 22.sp, lineHeight = 36.sp, fontFamily = AppType.quran(font),
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(14.dp))
        PageRuler(target, bookmarks) { onTarget(it) }
        Spacer(Modifier.height(12.dp))
        // «الصفحة 47»: the word first, the number after it, on a line whose direction is fixed to RTL so the word is
        // the rightmost thing and the number sits to its left.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("الصفحة", color = pal.accent, fontSize = 24.sp, fontFamily = AppType.ui,
                    style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Rtl),
                    modifier = Modifier.alignByBaseline())
                Spacer(Modifier.width(6.dp))
                Text(westernNumber(target), color = pal.accent, fontSize = 21.sp, fontFamily = AppType.ui,
                    style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Rtl),
                    modifier = Modifier.alignByBaseline())
            }
        }
        Text(surahName, modifier = Modifier.fillMaxWidth().padding(top = 3.dp), color = pal.muted,
            fontSize = 17.sp, fontFamily = AppType.quran(font), textAlign = TextAlign.Center)
        // The button sits on the sheet's bottom edge whatever the sheet's height is.
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            PageStepButton(pointsRight = false, enabled = target < pageTotal, onClick = { if (target < pageTotal) onTarget(target + 1) })
            Button(onClick = { onGo(target) }, modifier = Modifier.weight(1f).padding(horizontal = 12.dp).height(54.dp),
                shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = pal.surahBadge, contentColor = pal.accent)) {
                Text("انتقال", fontSize = 21.sp)
            }
            PageStepButton(pointsRight = true, enabled = target > 1, onClick = { if (target > 1) onTarget(target - 1) })
        }
    }
}

@Composable
private fun PageStepButton(pointsRight: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val pal = LocalPalette.current
    Box(Modifier.size(54.dp).clip(CircleShape).background(if (enabled) pal.accent else pal.surfaceHigh)
        .clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        // Lucide arrows: pointsRight=false is the left-pointing arrow, pointsRight=true the right-pointing one.
        LucideGlyph(if (pointsRight) ArrowRightOutline else ArrowLeftOutline, if (enabled) pal.onAccent else pal.muted, Modifier.size(25.dp))
    }
}

private const val RULER_PAGE_COUNT = 604
private val RulerPageWidth = 12.dp

// LazyRow index k shows page 604 - k, so page numbers grow toward the left, as in the reference picture.
private fun rulerPageAt(index: Int): Int = RULER_PAGE_COUNT - index
private fun rulerIndexOf(page: Int): Int = RULER_PAGE_COUNT - page.coerceIn(1, RULER_PAGE_COUNT)

// Index of the tick whose centre is nearest to the centre of the viewport, which is where the marker is.
private fun centredRulerIndex(state: LazyListState): Int? {
    val info = state.layoutInfo
    val centre = (info.viewportStartOffset + info.viewportEndOffset) / 2
    return info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - centre) }?.index
}

// Moves tick [index] under the centre marker. The lazy list first brings it into view, then the
// measured offset is corrected, so the result does not depend on how the padding is applied.
private suspend fun LazyListState.centreRulerItem(index: Int, animated: Boolean) {
    if (animated) animateScrollToItem(index) else scrollToItem(index)
    // Wait one frame per pass so the offsets read below are the ones on screen.
    repeat(2) {
        withFrameNanos { }
        val info = layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return
        val centre = (info.viewportStartOffset + info.viewportEndOffset) / 2
        val delta = (item.offset + item.size / 2 - centre).toFloat()
        if (abs(delta) < 0.5f) return
        if (animated) animateScrollBy(delta) else scrollBy(delta)
    }
}

@Composable
private fun PageRuler(page: Int, bookmarks: Set<Int>, onPageChange: (Int) -> Unit) {
    val pal = LocalPalette.current
    val latestPage by rememberUpdatedState(page)
    val latestOnPageChange by rememberUpdatedState(onPageChange)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = rulerIndexOf(page))
    // The ruler stays hidden until it has been centred on the current page the first time.
    val settled = remember { mutableStateOf(false) }

    Box(Modifier.fillMaxWidth().height(108.dp).clip(RoundedCornerShape(24.dp)).background(pal.ruler)) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Half the viewport minus half a tick on each side, so page 604 and page 1 can both sit under the marker.
            val sidePadding = (maxWidth - RulerPageWidth) / 2

            // Runs on first composition and again after rotation or any width change.
            LaunchedEffect(maxWidth) {
                snapshotFlow { listState.layoutInfo.visibleItemsInfo.isNotEmpty() }.first { it }
                try {
                    listState.centreRulerItem(rulerIndexOf(latestPage), animated = false)
                } finally {
                    settled.value = true
                }
            }

            // Page changed from outside the ruler (step buttons): slide the ruler to it.
            LaunchedEffect(page) {
                if (!settled.value) return@LaunchedEffect
                if (centredRulerIndex(listState) == rulerIndexOf(page)) return@LaunchedEffect
                listState.centreRulerItem(rulerIndexOf(page), animated = true)
            }

            LaunchedEffect(listState) {
                snapshotFlow { centredRulerIndex(listState) }
                    .collect { if (it != null) WheelTick.centredPage = rulerPageAt(it) }
            }

            // A short tick each time a new page passes under the marker, the same as the hizb wheel.
            val rulerView = androidx.compose.ui.platform.LocalView.current
            val tickContext = androidx.compose.ui.platform.LocalContext.current
            LaunchedEffect(listState) {
                // Every fifth page crossed, counted from the movement itself so a fast flick still ticks at each
                // multiple of five instead of only where a frame happens to land. At most four at a time.
                var lastPage = -1
                snapshotFlow { centredRulerIndex(listState) }
                    .distinctUntilChanged()
                    .collect { index ->
                        if (!settled.value || index == null) return@collect
                        val page = rulerPageAt(index)
                        if (lastPage < 0) { lastPage = page; return@collect }
                        val from = lastPage
                        lastPage = page
                        if (page == from) return@collect
                        val up = page > from
                        var p = if (up) (from / 5 + 1) * 5 else ((from - 1) / 5) * 5
                        var fired = 0
                        while (fired < 4 && (if (up) p <= page else p >= page)) {
                            WheelTick.lastTickPage = p
                            WheelTick.play(rulerView, tickContext)
                            fired++
                            p += if (up) 5 else -5
                        }
                    }
            }

            // When the ruler comes to rest, report the page under the marker. Nothing is reported mid-fling.
            LaunchedEffect(listState) {
                snapshotFlow { listState.isScrollInProgress }
                    .distinctUntilChanged()
                    .collect { moving ->
                        if (moving || !settled.value) return@collect
                        val index = centredRulerIndex(listState) ?: return@collect
                        val reportedPage = rulerPageAt(index)
                        if (reportedPage != latestPage) latestOnPageChange(reportedPage)
                    }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                LazyRow(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = sidePadding),
                    flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                    modifier = Modifier.fillMaxSize().alpha(if (settled.value) 1f else 0f),
                ) {
                    items(RULER_PAGE_COUNT) { index ->
                        val tickPage = rulerPageAt(index)
                        val major = tickPage == 1 || tickPage % 5 == 0
                        Box(Modifier.width(RulerPageWidth).fillMaxHeight().drawBehind {
                            val x = size.width / 2f
                            val bottom = if (major) size.height * .62f else size.height * .52f
                            drawLine(pal.rulerTick, Offset(x, size.height * .25f), Offset(x, bottom),
                                strokeWidth = if (major) 2.dp.toPx() else 1.2.dp.toPx())
                            if (tickPage in bookmarks) {
                                // The same Lucide heart as the page dialog, solid gold, scaled to the tick (1 unit = k dp).
                                val k = 0.7.dp.toPx()
                                withTransform({ translate(x - 12f * k, size.height * .62f - 3f * k); scale(k, k, Offset.Zero) }) {
                                    val outline = Stroke(width = 1.dp.toPx() / k, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    HeartOutline.forEach { p ->
                                        drawPath(p, pal.gold)
                                        drawPath(p, pal.gold, style = outline)
                                    }
                                }
                            }
                        }) {
                            if (major) {
                                Text(tickPage.toString(), Modifier.align(Alignment.BottomCenter).padding(bottom = 5.dp).wrapContentWidth(unbounded = true),
                                    color = pal.ink, fontSize = 8.sp, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }

            // Fixed marker in the centre; the ticks scroll underneath it.
            Canvas(Modifier.fillMaxSize()) {
                val x = size.width / 2f
                drawLine(pal.gold, Offset(x, size.height * .22f), Offset(x, size.height * .72f), strokeWidth = 4.dp.toPx())
            }
        }
    }
}

@Composable
private fun BulbIcon(modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    // Lucide "lightbulb" in gold.
    LucideGlyph(BulbOutline, pal.gold, modifier)
}

// Search (Lucide "search"): replaces the old text glyph in the top bar and the surah dialog.
@Composable
private fun SearchGlyph(color: Color, modifier: Modifier = Modifier) {
    LucideGlyph(SearchOutline, color, modifier)
}

// Close (Lucide "x"): replaces the old multiplication-sign text in the dialogs.
@Composable
private fun CloseGlyph(color: Color, modifier: Modifier = Modifier) {
    LucideGlyph(CloseOutline, color, modifier)
}

// Chevron up (Lucide "chevron-up"): expands the compact reading bar back to the full sheet.
@Composable
private fun ChevronUpGlyph(color: Color, modifier: Modifier = Modifier) {
    LucideGlyph(ChevronUpOutline, color, modifier)
}

// Play (Lucide "play"), filled so it keeps the solid look of the old triangle in the surah rows.
@Composable
private fun PlayGlyph(color: Color, modifier: Modifier = Modifier) {
    LucideGlyph(PlayOutline, color, modifier, strokeDp = 1.5f, fillColor = color)
}

private fun westernNumber(number: Int): String = number.toString()

// Arabic-Indic digits (٠١٢٣٤٥٦٧٨٩) for the reading-tracking sheet.
private fun arabicIndic(number: Int): String = number.toString().map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

private val MadaniSurahs = setOf(2, 3, 4, 5, 8, 9, 13, 22, 24, 33, 47, 48, 49, 55, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 76, 98, 99, 110)

private val HizbOrdinals = listOf(
    "الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس", "السابع", "الثامن", "التاسع", "العاشر",
    "الحادي عشر", "الثاني عشر", "الثالث عشر", "الرابع عشر", "الخامس عشر", "السادس عشر", "السابع عشر", "الثامن عشر", "التاسع عشر", "العشرون",
    "الحادي والعشرون", "الثاني والعشرون", "الثالث والعشرون", "الرابع والعشرون", "الخامس والعشرون", "السادس والعشرون", "السابع والعشرون", "الثامن والعشرون", "التاسع والعشرون", "الثلاثون",
    "الحادي والثلاثون", "الثاني والثلاثون", "الثالث والثلاثون", "الرابع والثلاثون", "الخامس والثلاثون", "السادس والثلاثون", "السابع والثلاثون", "الثامن والثلاثون", "التاسع والثلاثون", "الأربعون",
    "الحادي والأربعون", "الثاني والأربعون", "الثالث والأربعون", "الرابع والأربعون", "الخامس والأربعون", "السادس والأربعون", "السابع والأربعون", "الثامن والأربعون", "التاسع والأربعون", "الخمسون",
    "الحادي والخمسون", "الثاني والخمسون", "الثالث والخمسون", "الرابع والخمسون", "الخامس والخمسون", "السادس والخمسون", "السابع والخمسون", "الثامن والخمسون", "التاسع والخمسون", "الستون"
)

private fun hizbOrdinal(number: Int): String = HizbOrdinals.getOrNull(number - 1) ?: "الحزب $number"

private fun loadFavoriteSurahs(context: Context): Set<Int> =
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE)
        .getStringSet(FAVORITES_KEY, emptySet())
        ?.mapNotNull(String::toIntOrNull)
        ?.toSet()
        ?: emptySet()

private fun saveFavoriteSurahs(context: Context, favorites: Set<Int>) {
    val stored = favorites.mapTo(linkedSetOf()) { it.toString() }
    // apply() updates the in-memory preferences immediately and persists them asynchronously to disk.
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putStringSet(FAVORITES_KEY, stored)
        .apply()
}

private fun loadBookmarkedPages(context: Context): Set<Int> =
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE)
        .getStringSet(PAGE_BOOKMARKS_KEY, emptySet())
        ?.mapNotNull(String::toIntOrNull)
        ?.filter { it in 1..604 }
        ?.toSet()
        ?: emptySet()

private fun saveBookmarkedPages(context: Context, pages: Set<Int>) {
    val stored = pages.filter { it in 1..604 }.mapTo(linkedSetOf()) { it.toString() }
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putStringSet(PAGE_BOOKMARKS_KEY, stored)
        .apply()
}

// The saved hizb (1..60), or 0 when no hizb is marked.
private fun loadBookmarkedHizb(context: Context): Int {
    val saved = context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).getInt(HIZB_BOOKMARK_KEY, 0)
    return if (saved in 1..60) saved else 0
}

private fun saveBookmarkedHizb(context: Context, hizb: Int) {
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(HIZB_BOOKMARK_KEY, if (hizb in 1..60) hizb else 0)
        .apply()
}

/** Time of every window and sheet move (open and close), in ms. Short, and it starts at once. */
private const val WINDOW_MOTION_MS = 240

/**
 * Motion of one window or sheet, as a vertical offset in pixels: 0 is its place, the screen height is below the
 * screen (where it starts when it opens and where it leaves when it closes). It is never negative.
 */
private class DragDismissState(val scope: CoroutineScope, val screenPx: Float) {
    /** Current vertical offset of the window in pixels. Read by the window's layout; written by the drag and the motions. */
    var offsetPx by mutableFloatStateOf(screenPx)
    private var motion: Job? = null
    /** Height of the dialog area in pixels, measured. A closing window leaves by this much, so it is fully below the edge. */
    var travelPx = 0f
    /** Height of the window itself in pixels, measured. A drag past a third of it closes the window. */
    var windowPx = 0f
    /** Top and bottom of the window itself in the dialog's own coordinates, measured. A drag may start only inside them. */
    var windowTop = -1f
    var windowBottom = -1f
    /** What a drag-close does; set on every composition so it always runs the latest close action. */
    var dismiss: () -> Unit = {}
    var closing = false
        private set

    val leaveDistance: Float get() = if (travelPx > 0f) travelPx else screenPx

    /** Runs one motion from the current offset to [target]; a new motion replaces the one still running. */
    private fun moveTo(target: Float, spec: AnimationSpec<Float>, then: () -> Unit = {}) {
        motion?.cancel()
        motion = scope.launch {
            animate(initialValue = offsetPx, targetValue = target, animationSpec = spec) { value, _ -> offsetPx = value }
            then()
        }
    }

    /** Rises from the bottom to its place. */
    fun rise() = moveTo(0f, tween(WINDOW_MOTION_MS, easing = androidx.compose.animation.core.FastOutSlowInEasing))

    /** Follows the finger: called on every touch move, so it is a plain state write and not a suspend call. */
    fun dragTo(y: Float) {
        motion?.cancel()
        offsetPx = y.coerceAtLeast(0f)
    }

    /** Springs back to its place after a short drag. */
    fun springBack() = moveTo(0f, spring())

    /** Moves the window down and off the bottom of the screen, then runs [then]. A second close while it moves is ignored. */
    fun close(then: () -> Unit) {
        if (closing) return
        closing = true
        moveTo(leaveDistance, tween(WINDOW_MOTION_MS), then)
    }
}

@Composable
private fun rememberDragDismiss(): DragDismissState {
    val scope = rememberCoroutineScope()
    val screenPx = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    return remember { DragDismissState(scope, screenPx) }
}

/**
 * The height of the one real bar, measured as it is laid out. This is layout information the app needs in release, not
 * a harness probe: the windows and the layer they rise in both stop at the bar's top.
 */
internal object BarMetrics {
    @Volatile var heightPx: Float = 0f
}

/**
 * A window in the middle of the screen: it rises from the bottom. Leaving it (button, Back, outside tap or a drag down
 * on the window) moves it down. The drag gesture sits on the dialog area itself, which does not move, so the finger is
 * followed exactly.
 */
@Composable
private fun SlideWindow(onDismiss: () -> Unit, windowTab: String = "", content: @Composable (DragDismissState) -> Unit) {
    val drag = rememberDragDismiss()
    drag.dismiss = onDismiss
    Dialog(
        onDismissRequest = { drag.close(drag.dismiss) },
        // The window covers the whole screen and draws under the navigation bar, so the window's own colour reaches the
        // bottom edge and the bar area reads as part of it.
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // Start the rise only once the dialog window is on screen and measured, so the motion is seen.
        LaunchedEffect(Unit) {
            withFrameNanos { }
            drag.rise()
        }
        val nested = remember(drag) { dragNestedScroll(drag) }
        Box(
            Modifier.fillMaxSize()
                .onSizeChanged { drag.travelPx = it.height.toFloat() }
                .nestedScroll(nested)
                .handleDragToDismiss(drag),
            // Every window rises from the bottom edge, not the middle of the screen.
            contentAlignment = Alignment.BottomCenter,
        ) {
            // A tap on the dimmed area outside the window closes it.
            Box(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures { onDismiss() } })
            content(drag)
        }
    }
}

/**
 * A window rising inside the reader's own window, under the bar. The bar is the reader's own composable, a sibling of
 * this layer inside the Scaffold and drawn after it, so it is above the layer for both paint and touch: the bar keeps
 * every tap in its band while a window is open, and a tab tap changes which window the layer shows without the layer,
 * the scrim or the bar re-mounting. The layer covers the page only - its caller insets it by the bar's height - so the
 * dim can never fall on the bar.
 */
@Composable
private fun WindowLayer(onDismiss: () -> Unit, onLightTap: (() -> Unit)? = null, content: @Composable (DragDismissState) -> Unit) {
    val drag = rememberDragDismiss()
    drag.dismiss = onDismiss
    LaunchedEffect(Unit) {
        withFrameNanos { }
        drag.rise()
    }
    val nested = remember(drag) { dragNestedScroll(drag) }
    Box(
        Modifier.fillMaxSize().onSizeChanged { drag.travelPx = it.height.toFloat() }
            .nestedScroll(nested).handleDragToDismiss(drag),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // The dim, and a tap outside the window closes it. Both stop where the bar begins.
        Box(Modifier.matchParentSize().background(ScrimColor).pointerInput(Unit) {
            detectTapGestures {
                // A light tap on the dimmed page is the reader's own light tap: it closes the window and toggles the
                // chrome, exactly as a light tap on the page does when nothing is open (her rule for the light tap).
                if (onLightTap != null) onLightTap() else onDismiss()
            }
        })
        content(drag)
    }
}

/**
 * One shape for every window in the app: full width, rounded at the top corners only, square at the bottom, running to
 * the bottom edge and drawing under the navigation bar, with its usable content padded clear of that bar.
 */
@Composable
private fun WindowSurface(drag: DragDismissState, windowTab: String = "", bottomPad: Dp? = null,
                            heightFraction: Float? = null, content: @Composable () -> Unit) {
    val pal = LocalPalette.current
    val insets = WindowInsets.navigationBars
    val bottomInset = insets.getBottom(LocalDensity.current)
    if (BuildConfig.DEBUG) WindowProbe.navInset = bottomInset
    val density = LocalDensity.current
    // The sheet ends where the one real bar begins: the bar is drawn once, by the reader, and stays visible behind the
    // window for the whole open and close animation (her request: no second bar inside a window, so nothing to flash).
    val barHeight = bottomPad ?: with(density) {
        val forced = if (WindowProbe.forcedNavInsetDp >= 0) WindowProbe.forcedNavInsetDp * density.density else 0f
        (BarMetrics.heightPx + forced).toDp()
    }
    Box(Modifier.fillMaxSize()) {
        // A tag the harness can look for, so it can tell an open window from a closed one now that windows are no
        // longer dialogs. Debug only: the release build carries neither the tag nor the lookup.
        val windowTag = if (BuildConfig.DEBUG) Modifier.testTag("window-surface") else Modifier
        Surface(
            Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(bottom = barHeight).then(windowTag)
                .then(if (heightFraction != null) Modifier.fillMaxHeight(heightFraction) else Modifier)
                .onGloballyPositioned { WindowProbe.noteSurface(it.positionInRoot().x, it.size.width.toFloat(), windowTab) }
                .dragWindowOffset(drag)
                .onGloballyPositioned { coords ->
                    if (BuildConfig.DEBUG) {
                        WindowProbe.surfaceBottom = coords.positionInRoot().y + coords.size.height
                        WindowProbe.surfaceHeight = coords.size.height.toFloat()
                    }
                },
            shape = RoundedCornerShape(topStart = WindowCorner, topEnd = WindowCorner),
            color = pal.surface,
        ) {
            Column(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().height(18.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(width = 44.dp, height = 5.dp).clip(RoundedCornerShape(3.dp)).background(pal.divider))
                }
                Box(Modifier.fillMaxWidth()) { content() }
            }
        }
    }
}

/** A bottom sheet: it rises from the bottom and leaves toward the bottom. A drag down on it (from its top, or its content when at the top) also closes it. */
@Composable
private fun SlideSheet(color: Color, onDismiss: () -> Unit, windowTab: String = "", content: @Composable (DragDismissState) -> Unit) {
    SlideWindow(onDismiss, windowTab) { drag -> WindowSurface(drag, windowTab) { content(drag) } }
}

/**
 * Lists and scrolling content consume the drag, so the window gets it through nested scrolling instead: a drag down
 * that the content cannot use (list at its top) moves the window with the finger; a drag back up first returns the window.
 * On release the window closes (past a third of its height, or a fast fling) or springs back.
 */
private fun dragNestedScroll(state: DragDismissState) = object : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (state.closing || source != NestedScrollSource.UserInput) return Offset.Zero
        if (available.y < 0f && state.offsetPx > 0f) {
            val used = maxOf(available.y, -state.offsetPx)
            state.dragTo(state.offsetPx + used)
            return Offset(0f, used)
        }
        return Offset.Zero
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (state.closing || source != NestedScrollSource.UserInput) return Offset.Zero
        if (available.y > 0f) {
            state.dragTo(state.offsetPx + available.y)
            return Offset(0f, available.y)
        }
        return Offset.Zero
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (state.closing || state.offsetPx <= 0f) return Velocity.Zero
        val windowHeight = if (state.windowPx > 0f) state.windowPx else state.leaveDistance
        if (state.offsetPx > windowHeight / 3f || available.y > 1500f) state.close(state.dismiss) else state.springBack()
        return available
    }
}

/** Moves the window with the finger (applied to the window's surface), and records its height and place on the dialog. */
private fun Modifier.dragWindowOffset(state: DragDismissState): Modifier =
    this.onSizeChanged { state.windowPx = it.height.toFloat() }
        .onGloballyPositioned { coords ->
            state.windowTop = coords.positionInRoot().y
            state.windowBottom = state.windowTop + coords.size.height
        }
        .graphicsLayer { translationY = state.offsetPx }

/**
 * A drag that starts anywhere on the window (not only on its handle). It is read after the content has had its chance:
 * a list or text that can still scroll takes the move, and only the part it does not use moves the window. So a drag down
 * from the top of a list closes or moves the window, while a drag in a list that is scrolled down scrolls the list.
 * Releasing past about a third of the window's height, or on a quick downward fling, closes it downward; a small drag
 * springs back to its place. A touch that does not move stays a tap for the buttons.
 */
private fun Modifier.handleDragToDismiss(state: DragDismissState): Modifier = pointerInput(Unit) {
    val slop = 8.dp.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
        val top = state.windowTop
        val bottom = state.windowBottom
        if (state.closing || top < 0f || down.position.y < top || down.position.y > bottom) return@awaitEachGesture
        val velocity = VelocityTracker()
        velocity.addPosition(down.uptimeMillis, down.position)
        var lastX = down.position.x
        var lastY = down.position.y
        var totalX = 0f
        var totalY = 0f
        var dragging = false
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Final)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) break
            val stepX = change.position.x - lastX
            val stepY = change.position.y - lastY
            lastX = change.position.x
            lastY = change.position.y
            velocity.addPosition(change.uptimeMillis, change.position)
            if (change.isConsumed) {
                // The content used this move (it is scrolling), so the window does not move with it.
                if (!dragging) { totalX = 0f; totalY = 0f }
                continue
            }
            if (!dragging) {
                totalX += stepX
                totalY += stepY
                val upward = totalY < 0f && state.offsetPx <= 0f
                if (abs(totalY) <= slop || abs(totalY) < abs(totalX) || upward) continue
                dragging = true
                state.dragTo(state.offsetPx + totalY)
            } else {
                state.dragTo(state.offsetPx + stepY)
            }
        }
        if (!dragging) return@awaitEachGesture
        val fling = velocity.calculateVelocity().y > 1500f
        val windowHeight = if (state.windowPx > 0f) state.windowPx else state.leaveDistance
        if (state.offsetPx > windowHeight / 3f || (fling && state.offsetPx > 0f)) {
            state.close(state.dismiss)
        } else {
            state.springBack()
        }
    }
}

// The last read position, kept in preferences so the app reopens where she stopped.
private class LastRead(val page: Int, val surah: Int, val ayah: Int, val hizb: Int, val mode: String)

private fun loadLastRead(context: Context): LastRead {
    val p = context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE)
    return LastRead(
        p.getInt(LAST_PAGE_KEY, 1).coerceIn(1, 604),
        p.getInt(LAST_SURAH_KEY, 1).coerceIn(1, 114),
        p.getInt(LAST_AYAH_KEY, 0).coerceAtLeast(0),
        p.getInt(LAST_HIZB_KEY, 1).coerceIn(1, 60),
        p.getString(LAST_MODE_KEY, "السورة")?.takeIf { it == "السورة" || it == "الصفحة" || it == "الحزب" } ?: "السورة")
}

private fun saveLastRead(context: Context, r: LastRead) {
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).edit()
        .putInt(LAST_PAGE_KEY, r.page).putInt(LAST_SURAH_KEY, r.surah).putInt(LAST_AYAH_KEY, r.ayah)
        .putInt(LAST_HIZB_KEY, r.hizb).putString(LAST_MODE_KEY, r.mode).apply()
}

private fun formatBytes(bytes: Long): String = when {
    // Western digits whatever the phone's locale is: the app writes numbers in 0-9 everywhere.
    bytes >= 1024 * 1024 -> "%.1f ميغابايت".format(java.util.Locale.US, bytes / 1048576.0)
    bytes >= 1024 -> "${bytes / 1024} كيلوبايت"
    else -> "$bytes بايت"
}

// True when the device currently has an internet connection. Used for the recognition-prerequisite warning.
private fun hasNetwork(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val caps = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) } ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

private fun loadScrollMode(context: Context): String =
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).getString(SCROLL_KEY, SCROLL_HORIZONTAL)
        ?.takeIf { it == SCROLL_VERTICAL || it == SCROLL_HORIZONTAL } ?: SCROLL_HORIZONTAL

private fun saveScrollMode(context: Context, mode: String) {
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).edit().putString(SCROLL_KEY, mode).apply()
}

private fun loadThemeMode(context: Context): String =
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).getString(THEME_KEY, THEME_SYSTEM) ?: THEME_SYSTEM

private fun saveThemeMode(context: Context, mode: String) {
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).edit().putString(THEME_KEY, mode).apply()
}

private fun loadTextSize(context: Context): Int {
    val saved = context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).getInt(TEXT_SIZE_KEY, DEFAULT_TEXT_SIZE)
    return when (saved) { 20, 25, 27 -> saved; 21 -> 20; 30 -> 27; else -> DEFAULT_TEXT_SIZE }
}

private fun saveTextSize(context: Context, size: Int) {
    context.getSharedPreferences(FAVORITES_PREFS, Context.MODE_PRIVATE).edit().putInt(TEXT_SIZE_KEY, size).apply()
}

// Gear (Lucide "settings"): toothed outline around a centre circle.
@Composable
private fun GearGlyph(color: Color, modifier: Modifier = Modifier) {
    LucideGlyph(GearOutline, color, modifier)
}

// Microphone (Lucide "mic"): capsule, cradle, stem.
@Composable
private fun MicGlyph(color: Color, modifier: Modifier = Modifier, strokeDp: Float = 2f) {
    LucideGlyph(MicOutline, color, modifier, strokeDp = strokeDp)
}



@Composable
private fun ThreeDotsIcon(color: Color) {
    // Lucide "ellipsis-vertical": three dots on the centre line.
    LucideGlyph(DotsOutline, color, Modifier.size(20.dp))
}


// Releases a MediaPlayer safely. The listeners are cleared first: a prepared or completion callback posted
// before release() would otherwise still run afterwards and call start() or release() on an already released
// player, which crashes the app (rotation, leaving the app, or a new surah tapped while the previous one prepares).
private fun releasePlayerQuietly(mp: MediaPlayer?) {
    if (mp == null) return
    mp.setOnPreparedListener(null)
    mp.setOnCompletionListener(null)
    mp.setOnErrorListener(null)
    runCatching { mp.release() }
}

/**
 * What a listen segment plays from. A surah already on the phone plays from its file and is not fetched again; a surah
 * that is not saved yet plays from the reciter's own URL immediately, and the same URL is what gets saved alongside it,
 * so the next listen is offline. Two fetches happen on that first listen: one for the stream, one for the saved file.
 */
internal data class ListenSource(val source: String, val savedFile: java.io.File?, val downloadUrl: String?)

internal fun listenSourceFor(savedFile: java.io.File, url: String): ListenSource =
    if (savedFile.exists() && savedFile.length() > 0) ListenSource(savedFile.path, savedFile, null)
    else ListenSource(url, null, url)

// The system page that lists the device's voice input engines. It is the honest next step when Arabic is supported but
// its pack is not downloaded, and the row says so before opening it.
private fun openVoiceInputSettings(context: Context) {
    val page = Intent(android.provider.Settings.ACTION_VOICE_INPUT_SETTINGS)
    try { page.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); context.startActivity(page) } catch (_: Exception) {
        Toast.makeText(context, "تعذّر فتح إعدادات الإدخال الصوتي.", Toast.LENGTH_LONG).show()
    }
}

/**
 * What the offline Arabic speech row can actually do, asked of the device itself.
 *
 * Checked against the android-36 SDK: RecognitionSupport reports installed, pending and supported on-device languages
 * and nothing else; there is no public intent or API that downloads a recognition pack (ACTION_INSTALL_TTS_DATA is for
 * text-to-speech voices and would open the wrong flow). So the row reports the real state, and opens the system page
 * only in the one state where that page is the right next step.
 */
private fun requestSpeechPack(context: Context, onNote: (String) -> Unit) {
    val recognizer = try { SpeechRecognizer.createSpeechRecognizer(context) } catch (_: Throwable) { null }
    if (recognizer == null) {
        onNote("لا يوجد محرّك تعرّف على الكلام على هذا الجهاز؛ يبقى التعرّف عبر الشبكة.")
        return
    }
    val probe = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
    }
    val isArabic = { tag: String -> tag.lowercase().startsWith("ar") }
    try {
        recognizer.checkRecognitionSupport(probe, ContextCompat.getMainExecutor(context),
            object : RecognitionSupportCallback {
                override fun onSupportResult(support: RecognitionSupport) {
                    try { recognizer.destroy() } catch (_: Throwable) {}
                    val installed = support.installedOnDeviceLanguages.any(isArabic)
                    val pending = support.pendingOnDeviceLanguages.any(isArabic)
                    val supported = support.supportedOnDeviceLanguages.any(isArabic)
                    when {
                        installed -> onNote("التعرّف العربي بلا إنترنت جاهز على هذا الجهاز، ولا حاجة لتنزيل شيء.")
                        pending -> onNote("حزمة التعرّف العربية قيد التنزيل على هذا الجهاز.")
                        supported -> {
                            onNote("جهازك يدعم العربية بلا إنترنت لكن حزمتها غير منزّلة. أندرويد لا يوفّر زراً عاماً لتنزيلها؛ تُنزَّل من داخل تطبيق محرّك الكلام. فتحتُ إعدادات الإدخال الصوتي، ومنها إلى إعدادات محرّك الكلام.")
                            openVoiceInputSettings(context)
                        }
                        else -> onNote("هذا الجهاز لا يدعم التعرّف العربي بلا إنترنت؛ يبقى التعرّف عبر الشبكة.")
                    }
                }
                override fun onError(error: Int) {
                    try { recognizer.destroy() } catch (_: Throwable) {}
                    onNote("لم يجب محرّك الكلام عن حالته (خطأ $error)؛ يبقى التعرّف عبر الشبكة.")
                }
            })
    } catch (t: Throwable) {
        try { recognizer.destroy() } catch (_: Throwable) {}
        onNote("تعذّر فحص حالة التعرّف بلا إنترنت على هذا الجهاز.")
    }
}

// The settings sheet, rebuilt as sections of even rows (her request, 110953359). Each row carries the setting's name, a
// short description and its current value on the left - the end side in an RTL layout. Every setting that was here before
// is still here, with the same stored key and the same meaning; only the layout changed.
@Composable
private fun SettingsSection(title: String, pal: Palette, content: @Composable ColumnScope.() -> Unit) {
    Text(title, color = pal.muted, fontSize = 13.sp, fontFamily = AppType.ui,
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 20.dp, bottom = 6.dp))
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = pal.surfaceHigh) {
        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), content = content)
    }
}

@Composable
private fun SettingsRow(title: String, pal: Palette, description: String = "", onClick: (() -> Unit)? = null,
                        control: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = pal.ink, fontSize = 16.sp, fontFamily = AppType.ui)
            if (description.isNotBlank()) {
                Text(description, color = pal.muted, fontSize = 12.5.sp, lineHeight = 18.sp, fontFamily = AppType.ui,
                    modifier = Modifier.padding(top = 2.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        control()
    }
}

// The value side of a row: the options side by side, the chosen one in the accent colour.
@Composable
private fun SettingsChoice(value: String, options: List<Pair<String, String>>, pal: Palette, onPick: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { (key, label) ->
            val chosen = key == value
            Surface(shape = RoundedCornerShape(12.dp), color = if (chosen) pal.accent else pal.surface,
                modifier = Modifier.height(32.dp).clickable { if (!chosen) onPick(key) }) {
                Box(Modifier.padding(horizontal = 11.dp), contentAlignment = Alignment.Center) {
                    Text(label, color = if (chosen) pal.onAccent else pal.muted, fontSize = 13.sp, fontFamily = AppType.ui)
                }
            }
        }
    }
}

// An action on the value side, such as opening the phone's speech settings.
@Composable
private fun SettingsAction(label: String, pal: Palette, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = pal.surface, modifier = Modifier.height(32.dp).clickable(onClick = onClick)) {
        Box(Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(label, color = pal.accent, fontSize = 13.sp, fontFamily = AppType.ui)
        }
    }
}

@Composable
private fun SettingsSwitch(on: Boolean, pal: Palette, onChange: (Boolean) -> Unit) {
    Switch(checked = on, onCheckedChange = onChange)
}
