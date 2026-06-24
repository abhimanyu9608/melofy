package com.crimson.music.player

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.crimson.music.data.AudiusRepository
import com.crimson.music.data.FavouritesRepository
import com.crimson.music.data.RecentlyPlayedRepository
import com.crimson.music.data.Track
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlaybackState(
    val current: Track? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val queue: List<Track> = emptyList(),
    val index: Int = -1,
    val loadingStream: Boolean = false,
    val isLooping: Boolean = false,
    val isShuffled: Boolean = false,
    val isFavourite: Boolean = false,
    val speed: Float = 1f,
    val sleepTimerRemainMs: Long = 0L
)

class PlayerViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _favouriteTracks = MutableStateFlow<List<Track>>(emptyList())
    val favouriteTracks: StateFlow<List<Track>> = _favouriteTracks.asStateFlow()

    private val _recentTracks = MutableStateFlow<List<Track>>(emptyList())
    val recentTracks: StateFlow<List<Track>> = _recentTracks.asStateFlow()

    private var controller: MediaController? = null
    private var originalQueue: List<Track> = emptyList()
    private var pendingPlay: Pair<List<Track>, Int>? = null
    private var sleepTimerJob: Job? = null

    init {
        // Load persisted data immediately so Profile screen is populated on first visit
        _favouriteTracks.value = FavouritesRepository.getAllTracks(app)
        _recentTracks.value = RecentlyPlayedRepository.getAll(app)
        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        future.addListener({
            runCatching { future.get() }.onSuccess { mc ->
                controller = mc
                mc.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) {
                        _state.value = _state.value.copy(isPlaying = playing)
                    }
                    override fun onPlaybackStateChanged(s: Int) {
                        if (s == Player.STATE_READY)
                            _state.value = _state.value.copy(durationMs = mc.duration.coerceAtLeast(0))
                    }
                    override fun onMediaItemTransition(item: MediaItem?, reason: Int) {
                        val idx = mc.currentMediaItemIndex
                        val q = _state.value.queue
                        if (idx in q.indices) {
                            // Normal case: queue is in memory
                            updateCurrent(q[idx], idx)
                        } else {
                            // Queue lost (process killed + service still running):
                            // restore from mediaId stored on the MediaItem
                            val mediaId = item?.mediaId
                            if (!mediaId.isNullOrEmpty()) restoreTrackById(mediaId)
                        }
                    }
                })
                viewModelScope.launch {
                    while (true) {
                        if (mc.isPlaying) {
                            _state.value = _state.value.copy(
                                positionMs = mc.currentPosition,
                                durationMs = mc.duration.coerceAtLeast(0)
                            )
                        }
                        delay(300)
                    }
                }
                // ── Restore mini-player if service was already playing ────────
                // Happens when: app was killed but foreground service kept running,
                // or when the Activity is recreated (screen rotate / lock-unlock).
                if (pendingPlay == null &&
                    mc.playbackState != Player.STATE_IDLE &&
                    mc.mediaItemCount > 0
                ) {
                    val mediaId = mc.currentMediaItem?.mediaId
                    if (!mediaId.isNullOrEmpty()) restoreTrackById(mediaId, mc)
                }
                pendingPlay?.let { (t, i) -> playQueue(t, i) }
                pendingPlay = null
            }
        }, ContextCompat.getMainExecutor(app))
    }

    private fun updateCurrent(track: Track, index: Int) {
        RecentlyPlayedRepository.add(getApplication(), track)
        _recentTracks.value = RecentlyPlayedRepository.getAll(getApplication())
        _state.value = _state.value.copy(
            current = track,
            index = index,
            isFavourite = FavouritesRepository.isFavourite(getApplication(), track.id)
        )
    }

    // Called when process was killed but the foreground service kept playing.
    // Looks up the track by its mediaId from RecentlyPlayed so the mini-player
    // can show again without requiring the user to re-open the Now Playing sheet.
    private fun restoreTrackById(mediaId: String, mc: MediaController? = null) {
        val track = RecentlyPlayedRepository.getAll(getApplication())
            .firstOrNull { it.id == mediaId } ?: return
        _state.value = _state.value.copy(
            current   = track,
            index     = 0,
            isPlaying = mc?.isPlaying ?: _state.value.isPlaying,
            positionMs = mc?.currentPosition?.coerceAtLeast(0L) ?: _state.value.positionMs,
            durationMs = mc?.duration?.coerceAtLeast(0L) ?: _state.value.durationMs,
            isFavourite = FavouritesRepository.isFavourite(getApplication(), track.id)
        )
    }

    fun playQueue(tracks: List<Track>, startIndex: Int) {
        if (tracks.isEmpty()) return
        val mc = controller ?: run { pendingPlay = tracks to startIndex; return }
        originalQueue = tracks
        val queue = if (_state.value.isShuffled) {
            val m = tracks.toMutableList()
            val pivot = m.removeAt(startIndex)
            m.shuffle(); m.add(0, pivot); m
        } else tracks
        _state.value = _state.value.copy(queue = queue, loadingStream = true)
        viewModelScope.launch {
            val items = queue.map { buildMediaItem(it) }
            val idx = if (_state.value.isShuffled) 0 else startIndex
            mc.setMediaItems(items, idx, 0L)
            mc.prepare()
            mc.playWhenReady = true
            _state.value = _state.value.copy(loadingStream = false)
            updateCurrent(queue[idx], idx)
        }
    }

    private suspend fun buildMediaItem(t: Track) = MediaItem.Builder()
        .setMediaId(t.id)  // store track ID so we can restore state after process kill
        .setUri(AudiusRepository.streamUrl(t.id))
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(t.title)
                .setArtist(t.artistName)
                .setArtworkUri(t.artworkUrl?.let { Uri.parse(it) })
                .build()
        ).build()

    fun togglePlayPause() = controller?.let { if (it.isPlaying) it.pause() else it.play() }
    fun next() = controller?.seekToNextMediaItem()
    fun previous() {
        val mc = controller ?: return
        if (mc.currentPosition > 3000) mc.seekTo(0) else mc.seekToPreviousMediaItem()
    }
    fun seekTo(ms: Long) = controller?.seekTo(ms)

    fun toggleLoop() {
        val mc = controller ?: return
        val looping = !_state.value.isLooping
        mc.repeatMode = if (looping) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        _state.value = _state.value.copy(isLooping = looping)
    }

    fun toggleShuffle() {
        val shuffled = !_state.value.isShuffled
        val mc = controller ?: run { _state.value = _state.value.copy(isShuffled = shuffled); return }
        val currentId = _state.value.current?.id
        val newQueue = if (shuffled) {
            val q = originalQueue.toMutableList()
            val idx = q.indexOfFirst { it.id == currentId }
            if (idx >= 0) { val p = q.removeAt(idx); q.shuffle(); q.add(0, p) } else q.shuffle()
            q
        } else originalQueue.toList()
        val newIdx = newQueue.indexOfFirst { it.id == currentId }.coerceAtLeast(0)
        _state.value = _state.value.copy(queue = newQueue, index = newIdx, isShuffled = shuffled)
        viewModelScope.launch {
            val pos = _state.value.positionMs
            val playing = _state.value.isPlaying
            mc.setMediaItems(newQueue.map { buildMediaItem(it) }, newIdx, pos)
            mc.prepare()
            if (playing) mc.play()
        }
    }

    fun toggleFavourite() {
        val track = _state.value.current ?: return
        val fav = FavouritesRepository.toggle(getApplication(), track)
        _state.value = _state.value.copy(isFavourite = fav)
        _favouriteTracks.value = FavouritesRepository.getAllTracks(getApplication())
    }

    fun setSpeed(speed: Float) {
        controller?.setPlaybackParameters(PlaybackParameters(speed))
        _state.value = _state.value.copy(speed = speed)
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _state.value = _state.value.copy(sleepTimerRemainMs = 0L)
            return
        }
        val endMs = System.currentTimeMillis() + minutes * 60_000L
        sleepTimerJob = viewModelScope.launch {
            while (true) {
                val remain = endMs - System.currentTimeMillis()
                if (remain <= 0) {
                    controller?.pause()
                    _state.value = _state.value.copy(sleepTimerRemainMs = 0L)
                    break
                }
                _state.value = _state.value.copy(sleepTimerRemainMs = remain)
                delay(1000)
            }
        }
    }

    fun cancelSleepTimer() = setSleepTimer(0)

    fun jumpToQueueIndex(i: Int) {
        val mc = controller ?: return
        if (i in _state.value.queue.indices) mc.seekTo(i, 0L)
    }

    override fun onCleared() {
        sleepTimerJob?.cancel()
        controller?.release()
        super.onCleared()
    }
}
