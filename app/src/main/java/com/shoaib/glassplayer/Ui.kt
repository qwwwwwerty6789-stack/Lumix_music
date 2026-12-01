package com.shoaib.glassplayer

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.util.LruCache
import android.util.Size
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Image as ImageIcon
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lyrics as LyricsIcon
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import kotlin.math.abs

private val Ink = Color.White
private val Dim = Color.White.copy(alpha = 0.65f)
private val Accent = Color(0xFFD0BCFF)
private val AccentDeep = Color(0xFF381E72)
private val GlassTint = Color(0xFFE8DDFF)

private val Fa = mapOf(
    "Let Glass Player find your music" to "اجازه بده Glass Player موسیقی‌هات رو پیدا کنه",
    "The app only reads the audio files on this phone. It never changes them." to "این برنامه فقط فایل‌های صوتی گوشی رو می‌خونه و هیچ‌وقت تغییرشون نمی‌ده.",
    "Allow access" to "اجازهٔ دسترسی",
    "Find lyrics for your songs?" to "متن آهنگ‌هات پیدا بشه؟",
    "Lyrics are downloaded from LRCLIB and saved inside the app. Your song files are never changed." to "متن آهنگ‌ها از LRCLIB دانلود می‌شه و داخل خود برنامه ذخیره می‌شه. فایل آهنگ‌هات هیچ‌وقت تغییر نمی‌کنه.",
    "Yes, find lyrics" to "بله، پیدا کن",
    "No" to "نه",
    "Home" to "خانه", "Songs" to "آهنگ‌ها", "Playlists" to "پلی‌لیست‌ها", "Artists" to "خواننده‌ها", "Albums" to "آلبوم‌ها",
    "Library" to "کتابخانه", "songs" to "آهنگ",
    "Recently added" to "تازه اضافه‌شده", "Recently played" to "اخیراً پخش‌شده", "Most played" to "پرپخش‌ترین",
    "Search songs or artists" to "جستجوی آهنگ یا خواننده",
    "Made automatically from your music" to "خودکار از روی موسیقی‌هات ساخته شده",
    "Grouped by artist" to "بر اساس خواننده", "Grouped by album" to "بر اساس آلبوم",
    "Cover" to "کاور", "Lyrics" to "متن آهنگ",
    "Sleep" to "خواب", "Off" to "خاموش", "min" to "دقیقه",
    "No lyrics for this song yet" to "هنوز متنی برای این آهنگ نیست",
    "Turn on lyrics to see them here" to "برای دیدن متن، قابلیت متن آهنگ رو روشن کن",
    "Queue" to "صف پخش", "Now Playing" to "در حال پخش",
    "UP NEXT" to "بعدی", "Your Queue" to "صف پخش تو", "Clear All" to "پاک کردن همه",
    "Nothing up next" to "چیزی در صف نیست",
    "Save" to "ذخیره", "Share" to "اشتراک", "Device" to "دستگاه", "Favorites" to "علاقه‌مندی‌ها",
    "RECOMMENDED FOR YOU" to "پیشنهاد برای تو",
    "Your queue is empty" to "صف پخش خالیه",
    "Pick a song or browse your library to start" to "یه آهنگ انتخاب کن یا کتابخونه رو ببین",
    "Browse your music" to "دیدن موسیقی‌ها", "No results" to "نتیجه‌ای پیدا نشد"
)

/** Shows Persian when the phone language is Persian, English otherwise. */
@Composable
fun tr(en: String): String =
    if (LocalConfiguration.current.locales[0].language == "fa") Fa[en] ?: en else en

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val scheme = darkColorScheme(
                primary = Accent, onPrimary = AccentDeep,
                secondary = Color(0xFFCCC2DC), tertiary = Color(0xFFEFB8C8),
                background = Color(0xFF14101C), surface = Color(0xFF1D1827),
                onBackground = Color.White, onSurface = Color.White
            )
            MaterialTheme(colorScheme = scheme) { App() }
        }
    }
}

// ---------- glass + background ----------

fun Modifier.glass(shape: Shape = RoundedCornerShape(24.dp), tint: Float = 0.12f): Modifier = this
    .clip(shape)
    .background(Brush.verticalGradient(listOf(GlassTint.copy(tint + 0.05f), GlassTint.copy((tint - 0.05f).coerceAtLeast(0.02f)))))
    .border(
        1.dp,
        Brush.linearGradient(listOf(Color.White.copy(0.5f), Color.White.copy(0.06f), Color.White.copy(0.22f))),
        shape
    )

private class Preset(val name: String, val colors: List<Color>)

private val Presets = listOf(
    Preset("Liquid purple", listOf(Color(0xFF4B2E83), Color(0xFF7B5CC4), Color(0xFF1B1030))),
    Preset("Night city", listOf(Color(0xFF0F0C29), Color(0xFF302B63), Color(0xFF24243E))),
    Preset("Sunset drive", listOf(Color(0xFFFF512F), Color(0xFFDD2476), Color(0xFF1A0B2E))),
    Preset("Forest mist", listOf(Color(0xFF0B3D2E), Color(0xFF1B6B5A), Color(0xFF08201A))),
    Preset("Neon", listOf(Color(0xFF00C6FF), Color(0xFF0072FF), Color(0xFF0B0B2B))),
    Preset("Plum", listOf(Color(0xFF42275A), Color(0xFF734B6D), Color(0xFF1B1030)))
)

@Composable
fun VibeBackground(vm: PlayerViewModel) {
    val ctx = LocalContext.current
    val photo by produceState<ImageBitmap?>(null, vm.bg, vm.bgVersion) {
        value = if (vm.bg == -1) withContext(Dispatchers.IO) {
            val f = File(ctx.filesDir, "bg.jpg")
            if (f.exists()) BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = 4 })
                ?.asImageBitmap() else null
        } else null
    }
    val p = photo
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (vm.bg == -1 && p != null) {
            Image(p, null, Modifier.fillMaxSize().blur(18.dp, BlurredEdgeTreatment.Unbounded), contentScale = ContentScale.Crop)
        } else {
            val colors = Presets[vm.bg.coerceIn(0, Presets.lastIndex)].colors
            Box(
                Modifier.fillMaxSize()
                    .background(Brush.linearGradient(colors))
                    .drawBehind {
                        val c1 = Offset(size.width * 0.15f, size.height * 0.16f)
                        val c2 = Offset(size.width * 0.9f, size.height * 0.7f)
                        drawCircle(Brush.radialGradient(listOf(Color.White.copy(0.22f), Color.Transparent), c1, size.width * 0.8f), size.width * 0.8f, c1)
                        drawCircle(Brush.radialGradient(listOf(colors.first().copy(0.55f), Color.Transparent), c2, size.width * 0.9f), size.width * 0.9f, c2)
                    }
            )
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(0.25f), Color.Black.copy(0.6f)))))
    }
}

// ---------- album art ----------

object ArtCache {
    private val cache = LruCache<Long, ImageBitmap>(60)
    private val missing = HashSet<Long>()

    /** Reads the cover exactly as it is in the file. Never modified. */
    fun get(ctx: Context, s: Song): ImageBitmap? {
        cache[s.albumId]?.let { return it }
        if (s.albumId in missing) return null
        return try {
            ctx.contentResolver.loadThumbnail(s.uri, Size(400, 400), null).asImageBitmap()
                .also { cache.put(s.albumId, it) }
        } catch (e: Exception) {
            missing.add(s.albumId)
            null
        }
    }
}

@Composable
fun AlbumArt(song: Song?, modifier: Modifier, shape: Shape = RoundedCornerShape(20.dp)) {
    val ctx = LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, song?.id) {
        value = if (song == null) null else withContext(Dispatchers.IO) { ArtCache.get(ctx, song) }
    }
    val b = bmp
    Box(
        modifier.clip(shape).background(Brush.linearGradient(listOf(Color(0xFF3A3A5C), Color(0xFF1B1B2F)))),
        contentAlignment = Alignment.Center
    ) {
        if (b != null) Image(b, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Icons.Rounded.MusicNote, null, tint = Color.White.copy(0.5f), modifier = Modifier.size(32.dp))
    }
}

// ---------- app shell ----------

private fun audioPermission() =
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE

private fun hasAudio(ctx: Context) =
    ContextCompat.checkSelfPermission(ctx, audioPermission()) == PackageManager.PERMISSION_GRANTED

@Composable
fun App(vm: PlayerViewModel = viewModel()) {
    val ctx = LocalContext.current
    var granted by remember { mutableStateOf(hasAudio(ctx)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = hasAudio(ctx)
        if (granted) vm.reload()
    }
    LaunchedEffect(Unit) { if (granted) vm.reload() }

    Box(Modifier.fillMaxSize()) {
        VibeBackground(vm)
        if (!granted) {
            Column(
                Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(Modifier.glass().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr("Let Glass Player find your music"), color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    Text(tr("The app only reads the audio files on this phone. It never changes them."), color = Dim, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = {
                        val perms = mutableListOf(audioPermission())
                        if (Build.VERSION.SDK_INT >= 33) perms += Manifest.permission.POST_NOTIFICATIONS
                        launcher.launch(perms.toTypedArray())
                    }) { Text(tr("Allow access")) }
                }
            }
        } else {
            MainScreen(vm)
        }
    }
}

private val RowH = 68.dp
private val RowGap = 10.dp

@Composable
fun MainScreen(vm: PlayerViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }          // 0 Queue, 1 Now Playing, 2 Lyrics
    var showLibrary by rememberSaveable { mutableStateOf(false) }
    var showSearch by rememberSaveable { mutableStateOf(false) }

    BackHandler(showSearch) { showSearch = false }
    BackHandler(!showSearch && !showLibrary && tab != 0) { tab = 0 }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            TopBar(
                left = if (tab == 0) Icons.Rounded.Menu else Icons.AutoMirrored.Rounded.ArrowBack,
                onLeft = { if (tab == 0) showLibrary = true else tab = 0 },
                onSearch = { showSearch = true }
            )
            Box(Modifier.weight(1f)) {
                when (tab) {
                    0 -> HomeDashboard(vm, onSearch = { showSearch = true }, onLibrary = { showLibrary = true })
                    1 -> NowPlayingScreen(vm)
                    else -> LyricsScreen(vm)
                }
            }
            NavBar(tab) { tab = it }
        }

        AnimatedVisibility(
            visible = showLibrary,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) { LibraryScreen(vm, onClose = { showLibrary = false }, onOpenPlayer = { showLibrary = false; tab = 1 }) }

        AnimatedVisibility(visible = showSearch, enter = fadeIn(), exit = fadeOut()) {
            SearchScreen(vm, onClose = { showSearch = false }, onPlayed = { showSearch = false; tab = 1 })
        }

        if (vm.lyricsChoice == null && vm.online && vm.songs.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = {},
                containerColor = Color(0xFF261C38),
                title = { Text(tr("Find lyrics for your songs?"), color = Ink) },
                text = { Text(tr("Lyrics are downloaded from LRCLIB and saved inside the app. Your song files are never changed."), color = Dim) },
                confirmButton = { TextButton(onClick = { vm.chooseLyrics(true) }) { Text(tr("Yes, find lyrics"), color = Accent) } },
                dismissButton = { TextButton(onClick = { vm.chooseLyrics(false) }) { Text(tr("No"), color = Dim) } }
            )
        }
    }
}

@Composable
private fun TopBar(left: ImageVector, onLeft: () -> Unit, onSearch: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 8.dp)) {
        IconButton(onClick = onLeft, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(left, null, tint = Ink)
        }
        Text(
            "Liquid Audio", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Center)
        )
        IconButton(onClick = onSearch, modifier = Modifier.align(Alignment.CenterEnd)) {
            Icon(Icons.Rounded.Search, null, tint = Ink)
        }
    }
}

@Composable
private fun NavBar(tab: Int, onTab: (Int) -> Unit) {
    val items = listOf(
        Triple("Home", Icons.Rounded.Home, 0),
        Triple("Now Playing", Icons.Rounded.PlayCircle, 1),
        Triple("Lyrics", Icons.Rounded.LyricsIcon, 2)
    )
    Row(
        Modifier.fillMaxWidth().background(Color.Black.copy(0.30f)).navigationBarsPadding().padding(top = 8.dp, bottom = 6.dp)
    ) {
        items.forEach { (label, icon, i) ->
            val on = tab == i
            Column(
                Modifier.weight(1f).clickable { onTab(i) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.clip(CircleShape).background(if (on) Accent.copy(0.20f) else Color.Transparent)
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                ) { Icon(icon, null, tint = if (on) Accent else Dim, modifier = Modifier.size(24.dp)) }
                Text(
                    tr(label), fontSize = 11.sp,
                    color = if (on) Ink else Dim,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, sub: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.glass().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.MusicNote, null, tint = Accent, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(sub, color = Dim, textAlign = TextAlign.Center)
        }
    }
}


// ---------- redesigned Home dashboard ----------
@Composable
private fun HomeDashboard(vm: PlayerViewModel, onSearch: () -> Unit, onLibrary: () -> Unit) {
    fun list(name: String) = vm.playlists.firstOrNull { it.name == name }?.songs.orEmpty()
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("LU-MUSIC", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("Feel the Music…", color = Dim, fontSize = 12.sp)
                    }
                    IconButton(onClick = onLibrary) { Icon(Icons.Rounded.LibraryMusic, null, tint = Accent) }
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(28.dp))) {
                    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF10061F), Color(0xFF6525B8), Color(0xFF190A35)))))
                    Box(Modifier.fillMaxSize().drawBehind {
                        drawCircle(Brush.radialGradient(listOf(Color(0xFFB88CFF).copy(alpha=.5f), Color.Transparent)), size.width*.7f, Offset(size.width*.85f,size.height*.15f))
                    })
                    Column(Modifier.align(Alignment.CenterStart).padding(22.dp)) {
                        Text("Music\nIn Your Soul", color=Ink, fontSize=28.sp, fontWeight=FontWeight.ExtraBold, lineHeight=30.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Listen • Enjoy • Repeat", color=Dim, fontSize=13.sp)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick=onLibrary, colors=ButtonDefaults.buttonColors(containerColor=Accent, contentColor=AccentDeep)) { Text("Explore Now") }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().glass(RoundedCornerShape(28.dp),.12f).clickable(onClick=onSearch).padding(14.dp), verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search,null,tint=Accent)
                    Text(tr("Search songs or artists"), color=Dim, modifier=Modifier.padding(start=12.dp))
                }
            }
        }
        item {
            LazyRow(contentPadding=PaddingValues(horizontal=18.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                itemsIndexed(listOf("All","Artists","Albums","Genres","Favorites")) { _, label ->
                    Box(Modifier.glass(RoundedCornerShape(24.dp),.16f).padding(horizontal=16.dp,vertical=10.dp)) {
                        Text(label,color=Ink,fontWeight=FontWeight.SemiBold)
                    }
                }
            }
        }
        item { Shelf("Recently added", list(RECENT_ADDED).take(12), vm) }
        item { Shelf("Recently played", list(RECENT_PLAYED).take(12), vm) }
        item { Shelf("Most played", list(MOST_PLAYED).take(12), vm) }
        item { Shelf("Favorites", list(FAVORITES).take(12), vm) }
        item {
            Column(Modifier.padding(horizontal=18.dp)) {
                Text("Themes",color=Ink,fontWeight=FontWeight.SemiBold,fontSize=18.sp)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(Presets) { i,p ->
                        Column(Modifier.width(110.dp).clickable { vm.setPreset(i) }) {
                            Box(Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(p.colors)).border(if(vm.bg==i) 2.dp else 1.dp,Color.White.copy(.4f),RoundedCornerShape(18.dp)))
                            Text(p.name,color=Ink,fontSize=12.sp,modifier=Modifier.padding(top=6.dp))
                        }
                    }
                }
            }
        }
    }
}

// ---------- Queue ----------

@Composable
private fun QueueScreen(vm: PlayerViewModel, onBrowse: () -> Unit) {
    val now = vm.current
    val upcoming = remember(vm.queue, vm.queueIndex) { vm.queue.drop(vm.queueIndex + 1) }
    val pitch = with(LocalDensity.current) { (RowH + RowGap).toPx() }
    var dragId by remember { mutableStateOf<Long?>(null) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val rec = vm.playlists.firstOrNull { it.name == MOST_PLAYED }
        ?: vm.playlists.firstOrNull { it.name == RECENT_ADDED }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(Modifier.weight(1f)) {
                Text(tr("UP NEXT"), color = Dim, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(tr("Your Queue"), color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            if (upcoming.isNotEmpty()) {
                Text(
                    tr("Clear All"), color = Accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(CircleShape).clickable { vm.clearQueue() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(RowGap)
        ) {
            if (now != null) {
                item(key = "now") { NowCard(vm, now) }
                if (upcoming.isEmpty()) {
                    item(key = "none") { Text(tr("Nothing up next"), color = Dim, modifier = Modifier.padding(8.dp)) }
                }
            } else {
                item(key = "empty") { EmptyQueue(onBrowse) }
            }

            itemsIndexed(upcoming, key = { _, s -> s.id }) { _, s ->
                val isDragging = dragId == s.id
                Row(
                    Modifier.fillMaxWidth().height(RowH)
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (isDragging) dragY else 0f
                            val sc = if (isDragging) 1.03f else 1f
                            scaleX = sc
                            scaleY = sc
                        }
                        .glass(RoundedCornerShape(20.dp), if (isDragging) 0.22f else 0.09f)
                        .clickable { vm.jumpTo(vm.queue.indexOfFirst { it.id == s.id }) }
                        .padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.width(40.dp).fillMaxHeight().pointerInput(s.id) {
                            detectDragGestures(
                                onDragStart = { dragId = s.id; dragY = 0f },
                                onDragEnd = { dragId = null; dragY = 0f },
                                onDragCancel = { dragId = null; dragY = 0f },
                                onDrag = { change, amount ->
                                    change.consume()
                                    dragY += amount.y
                                    val from = vm.queue.indexOfFirst { it.id == s.id }
                                    if (dragY > pitch / 2 && from >= 0 && from < vm.queue.lastIndex) {
                                        vm.moveInQueue(from, from + 1)
                                        dragY -= pitch
                                    } else if (dragY < -pitch / 2 && from - 1 > vm.queueIndex) {
                                        vm.moveInQueue(from, from - 1)
                                        dragY += pitch
                                    }
                                }
                            )
                        },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.DragIndicator, null, tint = Dim, modifier = Modifier.size(24.dp)) }
                    AlbumArt(s, Modifier.size(48.dp), RoundedCornerShape(12.dp))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(s.title, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                        Text(s.artist, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                    }
                    Text(fmt(s.durationMs), color = Dim, fontSize = 12.sp)
                }
            }

            if (rec != null && rec.songs.isNotEmpty()) {
                item(key = "rec") { RecommendedBanner(vm, rec) }
            }
        }
    }
}

@Composable
private fun NowCard(vm: PlayerViewModel, s: Song) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.fillMaxWidth().height(78.dp).glass(shape, 0.20f).border(1.dp, Accent.copy(0.5f), shape).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArt(s, Modifier.size(56.dp), RoundedCornerShape(14.dp))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(s.title, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
            Text(s.artist, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
        }
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(Accent).clickable { vm.toggle() },
            contentAlignment = Alignment.Center
        ) {
            Icon(if (vm.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = AccentDeep, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun EmptyQueue(onBrowse: () -> Unit) {
    Column(Modifier.fillMaxWidth().glass().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(tr("Your queue is empty"), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(tr("Pick a song or browse your library to start"), color = Dim, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBrowse, colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentDeep)) {
            Text(tr("Browse your music"))
        }
    }
}

@Composable
private fun RecommendedBanner(vm: PlayerViewModel, pl: Playlist) {
    val shape = RoundedCornerShape(22.dp)
    Box(Modifier.fillMaxWidth().height(100.dp).clip(shape).clickable { vm.play(pl.songs, 0) }) {
        AlbumArt(pl.songs.firstOrNull(), Modifier.fillMaxSize(), shape)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF1B1030).copy(0.92f)))))
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text(tr("RECOMMENDED FOR YOU"), color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(tr(pl.name), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ---------- Search ----------

@Composable
private fun SearchScreen(vm: PlayerViewModel, onClose: () -> Unit, onPlayed: () -> Unit) {
    var q by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val results = remember(vm.songs, q) {
        if (q.isBlank()) emptyList()
        else vm.songs.filter { it.title.contains(q, true) || it.artist.contains(q, true) || it.album.contains(q, true) }
    }

    Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }) {
        VibeBackground(vm)
        Box(Modifier.fillMaxSize().background(Color(0xFF120D1C).copy(0.55f)))
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Ink) }
                TextField(
                    value = q, onValueChange = { q = it }, singleLine = true,
                    placeholder = { Text(tr("Search songs or artists")) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Ink, unfocusedTextColor = Ink, cursorColor = Accent,
                        focusedPlaceholderColor = Dim, unfocusedPlaceholderColor = Dim
                    ),
                    modifier = Modifier.weight(1f).glass(RoundedCornerShape(22.dp)).focusRequester(focus)
                )
            }
            if (q.isNotBlank() && results.isEmpty()) {
                Text(tr("No results"), color = Dim, modifier = Modifier.padding(24.dp))
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(results, key = { _, s -> s.id }) { i, s ->
                    Row(
                        Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp), 0.10f)
                            .clickable { vm.play(results, i); onPlayed() }.padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AlbumArt(s, Modifier.size(48.dp), RoundedCornerShape(12.dp))
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(s.title, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                            Text(s.artist, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                        }
                        IconButton(onClick = { vm.enqueue(s) }) { Icon(Icons.Rounded.Add, null, tint = Accent) }
                    }
                }
            }
        }
    }
}

// ---------- Library (the old Home / Songs / Playlists / Artists / Albums) ----------

@Composable
private fun LibraryScreen(vm: PlayerViewModel, onClose: () -> Unit, onOpenPlayer: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var open by remember { mutableStateOf<Playlist?>(null) }
    BackHandler(true) { if (open != null) open = null else onClose() }

    Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }) {
        VibeBackground(vm)
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Ink) }
            }
            Box(Modifier.weight(1f)) {
                when (tab) {
                    0 -> HomeScreen(vm) { open = it; tab = 2 }
                    1 -> SongsScreen(vm)
                    2 -> GroupsScreen(vm, "Playlists", "Made automatically from your music", vm.playlists, open) { open = it }
                    3 -> GroupsScreen(vm, "Artists", "Grouped by artist", vm.artists, open) { open = it }
                    else -> GroupsScreen(vm, "Albums", "Grouped by album", vm.albums, open) { open = it }
                }
            }
            if (vm.current != null) MiniPlayer(vm) { onOpenPlayer() }
            BottomBar(tab) { tab = it; open = null }
        }
    }
}

@Composable
fun BottomBar(tab: Int, onTab: (Int) -> Unit) {
    val items = listOf(
        "Home" to Icons.Rounded.Home, "Songs" to Icons.Rounded.MusicNote, "Playlists" to Icons.Rounded.LibraryMusic,
        "Artists" to Icons.Rounded.Person, "Albums" to Icons.Rounded.Album
    )
    Row(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp)
            .glass(RoundedCornerShape(30.dp), 0.14f).padding(6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items.forEachIndexed { i, (label, icon) ->
            Row(
                Modifier.clip(RoundedCornerShape(24.dp))
                    .background(if (tab == i) Color.White.copy(0.22f) else Color.Transparent)
                    .clickable { onTab(i) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .animateContentSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, null, tint = Ink, modifier = Modifier.size(22.dp))
                if (tab == i) Text(tr(label), color = Ink, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun MiniPlayer(vm: PlayerViewModel, onOpen: () -> Unit) {
    val s = vm.current ?: return
    var drag by remember { mutableFloatStateOf(0f) }
    val progress = if (s.durationMs > 0) (vm.position.toFloat() / s.durationMs).coerceIn(0f, 1f) else 0f
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp)
            .glass(RoundedCornerShape(26.dp), 0.14f)
            .clickable { onOpen() }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(onDragEnd = {
                    if (drag < -120f) vm.next() else if (drag > 120f) vm.prev()
                    drag = 0f
                }) { _, d -> drag += d }
            }
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AlbumArt(s, Modifier.size(46.dp), RoundedCornerShape(14.dp))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(s.title, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text(s.artist, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
            }
            IconButton(onClick = { vm.toggle() }) {
                Icon(if (vm.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Ink, modifier = Modifier.size(30.dp))
            }
        }
        Box(Modifier.fillMaxWidth(progress).height(2.dp).background(Color.White.copy(0.7f)))
    }
}

// ---------- tabs ----------

@Composable
fun HomeScreen(vm: PlayerViewModel, onOpenPlaylist: (Playlist) -> Unit) {
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let { vm.setPhoto(it) } }
    fun list(name: String) = vm.playlists.firstOrNull { it.name == name }?.songs.orEmpty()

    LazyColumn(contentPadding = PaddingValues(top = 20.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(tr("Library"), color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text("${vm.songs.size} ${tr("songs")}" + (if (vm.lyricsStatus.isNotEmpty()) "  ·  ${vm.lyricsStatus}" else ""), color = Dim)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Presets.forEachIndexed { i, p ->
                        Box(
                            Modifier.size(30.dp).clip(CircleShape)
                                .background(Brush.linearGradient(p.colors))
                                .border(if (vm.bg == i) 2.dp else 1.dp, if (vm.bg == i) Color.White else Color.White.copy(0.3f), CircleShape)
                                .clickable { vm.setPreset(i) }
                        )
                    }
                    Box(
                        Modifier.size(30.dp).glass(CircleShape, 0.16f)
                            .clickable { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.ImageIcon, null, tint = Ink, modifier = Modifier.size(17.dp)) }
                }
            }
        }
        item { Shelf("Recently added", list(RECENT_ADDED).take(15), vm) }
        item { Shelf("Recently played", list(RECENT_PLAYED).take(15), vm) }
        item { Shelf("Most played", list(MOST_PLAYED).take(15), vm) }
        item { Shelf("Favorites", list(FAVORITES).take(15), vm) }
        val artistLists = vm.playlists.filter { it.name !in listOf(RECENT_ADDED, RECENT_PLAYED, MOST_PLAYED) }
        if (artistLists.isNotEmpty()) item {
            Column {
                Text(tr("Playlists"), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(10.dp))
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    itemsIndexed(vm.playlists) { _, p ->
                        CardBase(p.songs.firstOrNull(), tr(p.name), "${p.songs.size} ${tr("songs")}") { onOpenPlaylist(p) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Shelf(title: String, songs: List<Song>, vm: PlayerViewModel) {
    if (songs.isEmpty()) return
    Column {
        Text(tr(title), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(10.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            itemsIndexed(songs) { i, s -> CardBase(s, s.title, s.artist) { vm.play(songs, i) } }
        }
    }
}

@Composable
private fun CardBase(art: Song?, title: String, subtitle: String, onClick: () -> Unit) {
    Column(Modifier.width(150.dp).glass(RoundedCornerShape(26.dp)).clickable { onClick() }.padding(8.dp)) {
        AlbumArt(art, Modifier.fillMaxWidth().aspectRatio(1f), RoundedCornerShape(20.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 4.dp))
        Text(subtitle, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp))
    }
}

@Composable
private fun SongRow(s: Song, active: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp), if (active) 0.22f else 0.10f).clickable { onClick() }.padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArt(s, Modifier.size(52.dp), RoundedCornerShape(14.dp))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(s.title, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
            Text(s.artist, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
        }
        Text(fmt(s.durationMs), color = Dim, fontSize = 13.sp)
    }
}

@Composable
fun SongsScreen(vm: PlayerViewModel) {
    var q by remember { mutableStateOf("") }
    val list = remember(vm.songs, q) {
        if (q.isBlank()) vm.songs else vm.songs.filter { it.title.contains(q, true) || it.artist.contains(q, true) }
    }
    Column {
        Text(tr("Songs"), color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 20.dp))
        Spacer(Modifier.height(12.dp))
        TextField(
            value = q, onValueChange = { q = it }, singleLine = true,
            placeholder = { Text(tr("Search songs or artists")) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = Ink, unfocusedTextColor = Ink, cursorColor = Ink,
                focusedPlaceholderColor = Dim, unfocusedPlaceholderColor = Dim
            ),
            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().glass(RoundedCornerShape(22.dp))
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(list, key = { _, s -> s.id }) { i, s -> SongRow(s, vm.current?.id == s.id) { vm.play(list, i) } }
        }
    }
}

@Composable
fun GroupsScreen(vm: PlayerViewModel, title: String, subtitle: String, groups: List<Playlist>, open: Playlist?, setOpen: (Playlist?) -> Unit) {
    if (open != null) {
        Column {
            Text(tr("‹  ") + tr(title), color = Dim, modifier = Modifier.clickable { setOpen(null) }.padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 4.dp))
            Text(tr(open.name), color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 20.dp))
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(open.songs, key = { _, s -> s.id }) { i, s -> SongRow(s, vm.current?.id == s.id) { vm.play(open.songs, i) } }
            }
        }
    } else {
        Column {
            Text(tr(title), color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 20.dp))
            Text(tr(subtitle), color = Dim, modifier = Modifier.padding(start = 20.dp, bottom = 12.dp))
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(groups) { _, p ->
                    Row(
                        Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp), 0.10f).clickable { setOpen(p) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AlbumArt(p.songs.firstOrNull(), Modifier.size(56.dp), RoundedCornerShape(16.dp))
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(tr(p.name), color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                            Text("${p.songs.size} ${tr("songs")}", color = Dim, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// ---------- now playing ----------

fun fmt(ms: Long): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

private fun shareSong(ctx: Context, s: Song) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "audio/*"
        putExtra(Intent.EXTRA_STREAM, s.uri)
        putExtra(Intent.EXTRA_TEXT, "${s.title} - ${s.artist}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try { ctx.startActivity(Intent.createChooser(send, null)) } catch (_: Exception) { }
}

/** Opens the system "play on" output picker (speaker, Bluetooth, cast). */
private fun openDevices(ctx: Context) {
    try {
        ctx.startActivity(
            Intent("com.android.settings.panel.action.MEDIA_OUTPUT")
                .putExtra("com.android.settings.panel.extra.PACKAGE_NAME", ctx.packageName)
        )
    } catch (_: Exception) {
        try { ctx.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) } catch (_: Exception) { }
    }
}

@Composable
private fun ActionItem(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(16.dp)).clickable { onClick() }.padding(horizontal = 22.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(tr(label), color = Dim, fontSize = 11.sp)
    }
}

@Composable
private fun PlayButton(vm: PlayerViewModel, size: Dp) {
    Box(
        Modifier.size(size)
            .shadow(20.dp, CircleShape, ambientColor = Accent, spotColor = Accent)
            .clip(CircleShape).background(Accent).clickable { vm.toggle() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (vm.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null,
            tint = AccentDeep, modifier = Modifier.size(size * 0.5f)
        )
    }
}

@Composable
private fun NowPlayingScreen(vm: PlayerViewModel) {
    val song = vm.current
    if (song == null) {
        EmptyState(tr("Your queue is empty"), tr("Pick a song or browse your library to start"))
        return
    }
    val ctx = LocalContext.current
    var seek by remember { mutableStateOf<Float?>(null) }
    val saved = song.id in vm.favorites
    val total = song.durationMs.coerceAtLeast(1L).toFloat()

    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).glass(RoundedCornerShape(36.dp), 0.14f).padding(10.dp)) {
                AlbumArt(song, Modifier.fillMaxSize(), RoundedCornerShape(28.dp))
            }
        }

        Text(song.title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(song.artist, color = Dim, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)

        Slider(
            value = (seek ?: vm.position.toFloat()).coerceIn(0f, total),
            onValueChange = { seek = it },
            onValueChangeFinished = { seek?.let { vm.seekTo(it.toLong()) }; seek = null },
            valueRange = 0f..total,
            colors = SliderDefaults.colors(
                thumbColor = Accent, activeTrackColor = Accent, inactiveTrackColor = Color.White.copy(0.2f)
            )
        )
        Row(Modifier.fillMaxWidth()) {
            Text(fmt((seek ?: vm.position.toFloat()).toLong()), color = Dim, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text(fmt(song.durationMs), color = Dim, fontSize = 12.sp)
        }

        Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { vm.toggleShuffle() }) { Icon(Icons.Rounded.Shuffle, null, tint = if (vm.shuffle) Accent else Dim) }
            IconButton(onClick = { vm.prev() }, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Rounded.SkipPrevious, null, tint = Ink, modifier = Modifier.size(36.dp))
            }
            PlayButton(vm, 72.dp)
            IconButton(onClick = { vm.next() }, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Rounded.SkipNext, null, tint = Ink, modifier = Modifier.size(36.dp))
            }
            IconButton(onClick = { vm.cycleRepeat() }) {
                Icon(
                    if (vm.repeat == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, null,
                    tint = if (vm.repeat != Player.REPEAT_MODE_OFF) Accent else Dim
                )
            }
        }

        Row(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp), 0.10f).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ActionItem(
                if (saved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                "Save", if (saved) Accent else Ink
            ) { vm.toggleFavorite(song) }
            ActionItem(Icons.Rounded.Share, "Share", Ink) { shareSong(ctx, song) }
            ActionItem(Icons.Rounded.Cast, "Device", Ink) { openDevices(ctx) }
        }

        Text(
            tr("Sleep") + ": " + if (vm.sleepMinutes == 0) tr("Off") else "${vm.sleepMinutes} " + tr("min"),
            color = Dim, fontSize = 12.sp,
            modifier = Modifier.padding(vertical = 10.dp).glass(CircleShape, 0.10f)
                .clickable { vm.cycleSleep() }.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun LyricsScreen(vm: PlayerViewModel) {
    val s = vm.current
    if (s == null) {
        EmptyState(tr("Your queue is empty"), tr("Pick a song or browse your library to start"))
        return
    }
    val saved = s.id in vm.favorites
    val progress = if (s.durationMs > 0) (vm.position.toFloat() / s.durationMs).coerceIn(0f, 1f) else 0f

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp), 0.12f).padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArt(s, Modifier.size(46.dp), RoundedCornerShape(12.dp))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(s.title, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text(s.artist, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
            }
            IconButton(onClick = { vm.toggleFavorite(s) }) {
                Icon(if (saved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (saved) Accent else Ink)
            }
        }

        LyricsView(vm, Modifier.weight(1f).fillMaxWidth())

        Column(Modifier.fillMaxWidth().padding(bottom = 10.dp).glass(RoundedCornerShape(26.dp), 0.12f)) {
            Box(Modifier.fillMaxWidth().height(3.dp).background(Color.White.copy(0.15f))) {
                Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(Accent))
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { vm.prev() }) { Icon(Icons.Rounded.SkipPrevious, null, tint = Ink, modifier = Modifier.size(28.dp)) }
                PlayButton(vm, 46.dp)
                IconButton(onClick = { vm.next() }) { Icon(Icons.Rounded.SkipNext, null, tint = Ink, modifier = Modifier.size(28.dp)) }
            }
        }
    }
}

@Composable
fun LyricsView(vm: PlayerViewModel, modifier: Modifier) {
    val lines = vm.lyrics
    Box(modifier, contentAlignment = Alignment.Center) {
        if (lines.isEmpty()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(
                    if (vm.lyricsChoice == "yes") tr("No lyrics for this song yet") else tr("Turn on lyrics to see them here"),
                    color = Dim, textAlign = TextAlign.Center
                )
                if (vm.lyricsChoice != "yes") {
                    TextButton(onClick = { vm.chooseLyrics(true) }) { Text(tr("Yes, find lyrics"), color = Accent) }
                }
            }
        } else {
            val timed = lines.any { it.timeMs >= 0 }
            val active = if (timed) lines.indexOfLast { it.timeMs in 0..vm.position } else -1
            val state = rememberLazyListState()
            LaunchedEffect(active) { if (active >= 0) state.animateScrollToItem((active - 2).coerceAtLeast(0)) }
            LazyColumn(
                state = state,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 40.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(lines) { i, l ->
                    val isActive = i == active
                    val a = if (!timed || isActive) 1f else (0.55f - 0.09f * abs(i - active)).coerceAtLeast(0.14f)
                    Text(
                        l.text.ifBlank { "♪" },
                        color = Color.White.copy(a),
                        fontSize = if (isActive) 22.sp else 18.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().clickable(enabled = l.timeMs >= 0) { vm.seekTo(l.timeMs) }
                    )
                }
            }
        }
    }
}
