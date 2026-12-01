package com.shoaib.glassplayer

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.database.ContentObserver
import android.net.ConnectivityManager
import android.net.Network
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PlayerViewModel(app: Application) : AndroidViewModel(app) {
    private val ctx: Context = app.applicationContext
    private val prefs = ctx.getSharedPreferences("glass", Context.MODE_PRIVATE)
    private val stats = Stats(ctx)
    private var controller: MediaController? = null
    private var reloadJob: Job? = null
    private var fetching = false

    var songs by mutableStateOf<List<Song>>(emptyList()); private set
    var playlists by mutableStateOf<List<Playlist>>(emptyList()); private set
    var current by mutableStateOf<Song?>(null); private set
    var isPlaying by mutableStateOf(false); private set
    var position by mutableLongStateOf(0L); private set
    var shuffle by mutableStateOf(false); private set
    var repeat by mutableIntStateOf(Player.REPEAT_MODE_OFF); private set
    var lyrics by mutableStateOf<List<LrcLine>>(emptyList()); private set
    var lyricsStatus by mutableStateOf(""); private set
    var lyricsChoice by mutableStateOf(prefs.getString("lyrics", null)); private set
    var online by mutableStateOf(false); private set
    var artists by mutableStateOf<List<Playlist>>(emptyList()); private set
    var albums by mutableStateOf<List<Playlist>>(emptyList()); private set
    var sleepMinutes by mutableIntStateOf(0); private set
    private var sleepJob: Job? = null
    var bg by mutableIntStateOf(prefs.getInt("bg_v2", 0)); private set
    var bgVersion by mutableIntStateOf(0); private set
    var queue by mutableStateOf<List<Song>>(emptyList()); private set
    var queueIndex by mutableIntStateOf(0); private set
    var favorites by mutableStateOf(
        (prefs.getStringSet("favs", emptySet()) ?: emptySet()).mapNotNull { it.toLongOrNull() }.toSet()
    ); private set
    private var byId: Map<Long, Song> = emptyMap()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) { this@PlayerViewModel.isPlaying = isPlaying }
        override fun onTimelineChanged(timeline: Timeline, reason: Int) { syncQueue() }
        override fun onRepeatModeChanged(mode: Int) { repeat = mode }
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) { updateCurrent(mediaItem, true) }
    }

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) { scheduleReload() }
    }

    private val cm = ctx.getSystemService(ConnectivityManager::class.java)
    private val netCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            online = true
            if (lyricsChoice == "yes") fetchLyrics()
        }
        override fun onLost(network: Network) { online = false }
    }

    init {
        val token = SessionToken(ctx, ComponentName(ctx, PlaybackService::class.java))
        val future = MediaController.Builder(ctx, token).buildAsync()
        future.addListener({
            try {
                val c = future.get()
                controller = c
                c.addListener(listener)
                isPlaying = c.isPlaying
                repeat = c.repeatMode
                updateCurrent(c.currentMediaItem, false)
            } catch (_: Exception) { }
        }, ContextCompat.getMainExecutor(ctx))

        ctx.contentResolver.registerContentObserver(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, true, observer)
        try { cm.registerDefaultNetworkCallback(netCallback) } catch (_: Exception) { }

        viewModelScope.launch {
            while (true) {
                delay(400)
                val c = controller
                if (c != null && c.isPlaying) position = c.currentPosition
            }
        }
    }

    // ---- library ----
    fun reload() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { loadSongs(ctx) }
            songs = list
            byId = list.associateBy { it.id }
            playlists = buildPlaylists(list, stats, favorites)
            artists = artistGroups(list)
            albums = albumGroups(list)
            syncQueue()
            controller?.currentMediaItem?.let { updateCurrent(it, false) }
            if (lyricsChoice == "yes") fetchLyrics()
        }
    }

    private fun scheduleReload() {
        reloadJob?.cancel()
        reloadJob = viewModelScope.launch { delay(1500); reload() }
    }

    private fun updateCurrent(item: MediaItem?, count: Boolean) {
        val id = item?.mediaId?.toLongOrNull()
        current = songs.firstOrNull { it.id == id }
        position = controller?.currentPosition ?: 0L
        loadLyricsForCurrent()
        if (count && id != null) {
            stats.played(id)
            playlists = buildPlaylists(songs, stats, favorites)
        }
        syncQueue()
    }

    // ---- playback ----
    private fun Song.toItem() = MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder().setTitle(title).setArtist(artist).setAlbumTitle(album).setArtworkUri(artUri).build()
        ).build()

    fun play(list: List<Song>, index: Int) {
        val c = controller ?: return
        if (list.isEmpty()) return
        val l = list.distinctBy { it.id }
        val i = l.indexOfFirst { it.id == list[index.coerceIn(0, list.lastIndex)].id }.coerceAtLeast(0)
        c.setMediaItems(l.map { it.toItem() }, i, 0L)
        c.prepare()
        c.play()
        if (shuffle) shuffleUpcoming()
    }

    // ---- queue ----
    private fun syncQueue() {
        val c = controller ?: return
        val list = ArrayList<Song>()
        for (i in 0 until c.mediaItemCount) {
            byId[c.getMediaItemAt(i).mediaId.toLongOrNull()]?.let { list += it }
        }
        queue = list
        val curId = c.currentMediaItem?.mediaId?.toLongOrNull()
        queueIndex = list.indexOfFirst { it.id == curId }.coerceAtLeast(0)
    }

    private fun shuffleUpcoming() {
        val c = controller ?: return
        val idx = c.currentMediaItemIndex
        val count = c.mediaItemCount
        if (count - idx - 1 < 2) return
        val items = (idx + 1 until count).map { c.getMediaItemAt(it) }.shuffled()
        c.removeMediaItems(idx + 1, count)
        c.addMediaItems(items)
    }

    fun moveInQueue(from: Int, to: Int) {
        val c = controller ?: return
        if (from !in queue.indices || to !in queue.indices || from == to) return
        queue = queue.toMutableList().also { it.add(to, it.removeAt(from)) }
        c.moveMediaItem(from, to)
    }

    fun jumpTo(index: Int) {
        val c = controller ?: return
        if (index < 0 || index >= c.mediaItemCount) return
        c.seekTo(index, 0L)
        c.play()
    }

    fun enqueue(s: Song) {
        val c = controller ?: return
        if (queue.any { it.id == s.id }) return
        if (c.mediaItemCount == 0) play(listOf(s), 0) else c.addMediaItem(s.toItem())
    }

    fun clearQueue() {
        val c = controller ?: return
        val idx = c.currentMediaItemIndex
        val count = c.mediaItemCount
        if (idx + 1 < count) c.removeMediaItems(idx + 1, count)
        if (idx > 0) c.removeMediaItems(0, idx)
    }

    fun toggleFavorite(s: Song?) {
        if (s == null) return
        favorites = if (s.id in favorites) favorites - s.id else favorites + s.id
        prefs.edit().putStringSet("favs", favorites.map { it.toString() }.toSet()).apply()
        playlists = buildPlaylists(songs, stats, favorites)
    }

    fun toggle() { controller?.let { if (it.isPlaying) it.pause() else it.play() } }
    fun next() { controller?.seekToNext() }
    fun prev() { controller?.seekToPrevious() }
    fun seekTo(ms: Long) { controller?.seekTo(ms); position = ms }
    fun toggleShuffle() {
        shuffle = !shuffle
        if (shuffle) shuffleUpcoming()
    }
    fun cycleRepeat() {
        controller?.let {
            it.repeatMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun cycleSleep() {
        sleepMinutes = when (sleepMinutes) { 0 -> 15; 15 -> 30; 30 -> 60; else -> 0 }
        sleepJob?.cancel()
        if (sleepMinutes > 0) {
            val minutes = sleepMinutes
            sleepJob = viewModelScope.launch {
                delay(minutes * 60_000L)
                controller?.pause()
                sleepMinutes = 0
            }
        }
    }

    // ---- lyrics ----
    fun chooseLyrics(yes: Boolean) {
        lyricsChoice = if (yes) "yes" else "no"
        prefs.edit().putString("lyrics", lyricsChoice).apply()
        if (yes) fetchLyrics()
    }

    private fun loadLyricsForCurrent() {
        lyrics = current?.let { Lyrics.load(ctx, it.id) } ?: emptyList()
    }

    fun fetchLyrics() {
        if (fetching || songs.isEmpty()) return
        fetching = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val todo = songs.filter { !Lyrics.exists(ctx, it.id) }
                for ((i, s) in todo.withIndex()) {
                    if (!online) break
                    Lyrics.fetch(ctx, s)
                    lyricsStatus = "Lyrics ${i + 1}/${todo.size}"
                    delay(120)
                }
            } finally {
                fetching = false
                lyricsStatus = ""
                loadLyricsForCurrent()
            }
        }
    }

    // ---- background ----
    fun setPreset(i: Int) {
        bg = i
        prefs.edit().putInt("bg_v2", i).apply()
    }

    fun setPhoto(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                File(ctx.filesDir, "bg.jpg").outputStream().use { input.copyTo(it) }
            }
            prefs.edit().putInt("bg_v2", -1).apply()
            bg = -1
            bgVersion++
        }
    }

    override fun onCleared() {
        ctx.contentResolver.unregisterContentObserver(observer)
        try { cm.unregisterNetworkCallback(netCallback) } catch (_: Exception) { }
        controller?.release()
        super.onCleared()
    }
}
