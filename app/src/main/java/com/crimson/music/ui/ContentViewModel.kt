package com.crimson.music.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crimson.music.data.*
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MusicCategory(
    val name: String,
    val emoji: String,
    val searchQuery: String? = null,
    val genre: String? = null,
    val gradientStart: Long,
    val gradientEnd: Long
)

val ALL_CATEGORIES = listOf(
    MusicCategory("Bollywood", "🎬", searchQuery = "bollywood", gradientStart = 0xFFFF6B35, gradientEnd = 0xFFFF2D4A),
    MusicCategory("Hollywood", "🎥", searchQuery = "hollywood", gradientStart = 0xFF667EEA, gradientEnd = 0xFF764BA2),
    MusicCategory("Pop", "✨", genre = "Pop", gradientStart = 0xFFFF2D4A, gradientEnd = 0xFFFF5E62),
    MusicCategory("Hip-Hop", "🎤", genre = "Hip-Hop/Rap", gradientStart = 0xFF0F2027, gradientEnd = 0xFF2C5364),
    MusicCategory("EDM", "⚡", genre = "Electronic", gradientStart = 0xFF11998E, gradientEnd = 0xFF38EF7D),
    MusicCategory("R&B", "🎵", genre = "R&B/Soul", gradientStart = 0xFF8E2DE2, gradientEnd = 0xFF4A00E0),
    MusicCategory("Hindi", "🇮🇳", searchQuery = "hindi songs", gradientStart = 0xFFFF9933, gradientEnd = 0xFF138808),
    MusicCategory("Bhojpuri", "🎺", searchQuery = "bhojpuri", gradientStart = 0xFFFFD700, gradientEnd = 0xFFFF8C00),
    MusicCategory("Gujarati", "🪔", searchQuery = "gujarati music", gradientStart = 0xFFFF6B6B, gradientEnd = 0xFFFFE66D),
    MusicCategory("Marathi", "🥁", searchQuery = "marathi songs", gradientStart = 0xFF4ECDC4, gradientEnd = 0xFF44A08D),
    MusicCategory("Punjabi", "🎻", searchQuery = "punjabi songs", gradientStart = 0xFFf7971e, gradientEnd = 0xFFffd200),
    MusicCategory("Tamil", "🎶", searchQuery = "tamil", gradientStart = 0xFF1FA2FF, gradientEnd = 0xFF12D8FA),
)

// Popular artists to feature on home screen
private val FEATURED_ARTIST_QUERIES = listOf(
    "Arijit Singh", "Taylor Swift", "The Weeknd", "Ed Sheeran",
    "Drake", "Billie Eilish", "Dua Lipa", "Pritam",
    "Sonu Nigam", "Atif Aslam", "Post Malone", "Ariana Grande",
    "Marshmello", "Alan Walker", "Kygo", "Lil Nas X",
    "Shreya Ghoshal", "Justin Bieber", "Imagine Dragons", "Deadmau5"
)
// Genre terms used to discover more artists when named search yields few results
private val GENRE_ARTIST_QUERIES = listOf("trending music", "pop hits", "hip hop artist", "bollywood music", "electronic dj")

// UI States
data class HomeUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val trending: List<Track> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val hindiTrending: List<Track> = emptyList(),
    val categoryCovers: Map<String, String?> = emptyMap(),
    val featuredArtists: List<Artist> = emptyList(),
    val albums: List<Playlist> = emptyList(),
    val popTracks: List<Track> = emptyList(),
    val hipHopTracks: List<Track> = emptyList(),
    val electronicTracks: List<Track> = emptyList()
)
data class SearchUiState(val loading: Boolean = false, val query: String = "", val results: List<Track> = emptyList(), val artistResults: List<Artist> = emptyList(), val searchMode: SearchMode = SearchMode.Tracks)
data class PlaylistUiState(val loading: Boolean = false, val playlist: Playlist? = null, val tracks: List<Track> = emptyList())
data class CategoryUiState(val loading: Boolean = false, val category: MusicCategory? = null, val tracks: List<Track> = emptyList())
data class ArtistUiState(val loading: Boolean = false, val artist: Artist? = null, val tracks: List<Track> = emptyList())
data class CommentsUiState(val loading: Boolean = false, val comments: List<Comment> = emptyList(), val trackId: String = "")
data class UndergroundUiState(val loading: Boolean = true, val tracks: List<Track> = emptyList())

enum class SearchMode { Tracks, Artists }

class ContentViewModel : ViewModel() {

    private val _home = MutableStateFlow(HomeUiState())
    val home: StateFlow<HomeUiState> = _home.asStateFlow()

    private val _homeTimeFilter = MutableStateFlow("week")
    val homeTimeFilter: StateFlow<String> = _homeTimeFilter.asStateFlow()

    private val _search = MutableStateFlow(SearchUiState())
    val search: StateFlow<SearchUiState> = _search.asStateFlow()

    private val _playlist = MutableStateFlow(PlaylistUiState())
    val playlist: StateFlow<PlaylistUiState> = _playlist.asStateFlow()

    private val _category = MutableStateFlow(CategoryUiState())
    val category: StateFlow<CategoryUiState> = _category.asStateFlow()

    private val _artist = MutableStateFlow(ArtistUiState())
    val artist: StateFlow<ArtistUiState> = _artist.asStateFlow()

    private val _comments = MutableStateFlow(CommentsUiState())
    val comments: StateFlow<CommentsUiState> = _comments.asStateFlow()

    private val _underground = MutableStateFlow(UndergroundUiState())
    val underground: StateFlow<UndergroundUiState> = _underground.asStateFlow()

    init {
        loadHome()
        loadUnderground()
    }

    fun loadHome(genre: String? = null) {
        val time = _homeTimeFilter.value
        _home.value = _home.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val tracks = AudiusRepository.trending(genre, time)
                val pls = runCatching { AudiusRepository.trendingPlaylists() }.getOrDefault(emptyList())
                // Show main content immediately
                _home.value = HomeUiState(loading = false, trending = tracks, playlists = pls)

                // Enrich in parallel: category covers, Hindi trending, featured artists, albums, genre rows
                val hindiJob = async {
                    runCatching { AudiusRepository.search("hindi songs trending") }
                        .getOrDefault(emptyList()).take(15)
                }
                val coverJobs = ALL_CATEGORIES.map { cat ->
                    cat.name to async {
                        runCatching {
                            if (cat.genre != null) AudiusRepository.trending(genre = cat.genre, time = "month")
                            else AudiusRepository.search(cat.searchQuery ?: cat.name)
                        }.getOrDefault(emptyList()).firstOrNull()?.artworkUrl
                    }
                }
                val artistJobs = FEATURED_ARTIST_QUERIES.map { name ->
                    async {
                        runCatching { AudiusRepository.searchUsers(name) }
                            .getOrDefault(emptyList()).firstOrNull()
                    }
                }
                val genreArtistJobs = GENRE_ARTIST_QUERIES.map { q ->
                    async {
                        runCatching { AudiusRepository.searchUsers(q) }
                            .getOrDefault(emptyList()).take(4)
                    }
                }
                // Albums: prefer is_album=true from trending playlists, fall back to search
                val albumsJob = async {
                    val fromTrending = pls.filter { it.isAlbum == true }
                    if (fromTrending.isNotEmpty()) fromTrending
                    else runCatching {
                        AudiusRepository.searchPlaylists("best album music")
                            .filter { it.isAlbum == true }
                    }.getOrDefault(emptyList()).take(10)
                }
                val popJob = async {
                    runCatching { AudiusRepository.trending(genre = "Pop", time = "month") }
                        .getOrDefault(emptyList()).take(12)
                }
                val hipHopJob = async {
                    runCatching { AudiusRepository.trending(genre = "Hip-Hop/Rap", time = "month") }
                        .getOrDefault(emptyList()).take(12)
                }
                val electronicJob = async {
                    runCatching { AudiusRepository.trending(genre = "Electronic", time = "month") }
                        .getOrDefault(emptyList()).take(12)
                }

                val hindi = hindiJob.await()
                val covers = coverJobs.associate { (name, job) -> name to job.await() }
                val namedArtists = artistJobs.mapNotNull { it.await() }
                val genreArtists = genreArtistJobs.flatMap { it.await() }
                val seen = mutableSetOf<String>()
                val artists = (namedArtists + genreArtists).filter { seen.add(it.id) }.take(24)

                _home.value = _home.value.copy(
                    hindiTrending = hindi,
                    categoryCovers = covers,
                    featuredArtists = artists,
                    albums = albumsJob.await(),
                    popTracks = popJob.await(),
                    hipHopTracks = hipHopJob.await(),
                    electronicTracks = electronicJob.await()
                )
            } catch (e: Exception) {
                _home.value = _home.value.copy(loading = false, error = "Couldn't load music. Check your connection.")
            }
        }
    }

    fun setTimeFilter(time: String) {
        _homeTimeFilter.value = time
        loadHome()
    }

    fun loadUnderground() {
        _underground.value = UndergroundUiState(loading = true)
        viewModelScope.launch {
            val tracks = runCatching { AudiusRepository.underground() }.getOrDefault(emptyList())
            _underground.value = UndergroundUiState(loading = false, tracks = tracks)
        }
    }

    fun setSearchMode(mode: SearchMode) {
        _search.value = _search.value.copy(searchMode = mode, results = emptyList(), artistResults = emptyList(), query = "")
    }

    fun onSearchQuery(q: String) {
        _search.value = _search.value.copy(query = q)
        if (q.isBlank()) {
            _search.value = _search.value.copy(results = emptyList(), artistResults = emptyList(), loading = false)
            return
        }
        _search.value = _search.value.copy(loading = true)
        viewModelScope.launch {
            if (_search.value.searchMode == SearchMode.Tracks) {
                val results = runCatching { AudiusRepository.search(q) }.getOrDefault(emptyList())
                if (_search.value.query == q)
                    _search.value = _search.value.copy(loading = false, results = results)
            } else {
                val results = runCatching { AudiusRepository.searchUsers(q) }.getOrDefault(emptyList())
                if (_search.value.query == q)
                    _search.value = _search.value.copy(loading = false, artistResults = results)
            }
        }
    }

    fun openPlaylist(pl: Playlist) {
        _playlist.value = PlaylistUiState(loading = true, playlist = pl)
        viewModelScope.launch {
            val tracks = runCatching { AudiusRepository.playlistTracks(pl.id) }.getOrDefault(emptyList())
            _playlist.value = PlaylistUiState(loading = false, playlist = pl, tracks = tracks)
        }
    }

    fun openCategory(cat: MusicCategory) {
        _category.value = CategoryUiState(loading = true, category = cat)
        viewModelScope.launch {
            val tracks = runCatching {
                if (cat.genre != null) AudiusRepository.trending(genre = cat.genre)
                else AudiusRepository.search(cat.searchQuery ?: cat.name)
            }.getOrDefault(emptyList())
            _category.value = CategoryUiState(loading = false, category = cat, tracks = tracks)
        }
    }

    fun openArtist(artist: Artist) {
        _artist.value = ArtistUiState(loading = true, artist = artist)
        viewModelScope.launch {
            val tracks = runCatching { AudiusRepository.artistTracks(artist.id) }.getOrDefault(emptyList())
            val detail = runCatching { AudiusRepository.getUser(artist.id) }.getOrNull() ?: artist
            _artist.value = ArtistUiState(loading = false, artist = detail, tracks = tracks)
        }
    }

    fun loadComments(trackId: String) {
        if (_comments.value.trackId == trackId && _comments.value.comments.isNotEmpty()) return
        _comments.value = CommentsUiState(loading = true, trackId = trackId)
        viewModelScope.launch {
            val list = runCatching { AudiusRepository.trackComments(trackId) }.getOrDefault(emptyList())
            _comments.value = CommentsUiState(loading = false, comments = list, trackId = trackId)
        }
    }
}
