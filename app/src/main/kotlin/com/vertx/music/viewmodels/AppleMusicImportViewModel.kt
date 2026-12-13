package com.vertx.music.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vertx.music.db.MusicDatabase
import com.vertx.music.db.entities.PlaylistEntity
import com.vertx.music.db.entities.PlaylistSongMap
import com.vertx.music.models.MediaMetadata
import com.vertx.music.models.toMediaMetadata
import com.vertx.music.utils.reportException
import com.music.innertube.YouTube
import com.music.innertube.models.SongItem
import com.music.spotify.SpotifyMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import java.net.Inet4Address
import java.net.InetAddress

data class AppleMusicUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)


private data class AppleTrack(
    val title: String,
    val artist: String,
    val durationSec: Int,
)

@HiltViewModel
class AppleMusicImportViewModel @Inject constructor(
    private val database: MusicDatabase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppleMusicUiState())
    val uiState: StateFlow<AppleMusicUiState> = _uiState.asStateFlow()

    private var importJob: Job? = null

    private val json = Json {
        ignoreUnknownKeys = true
    }

    fun importPlaylistByLink(link: String) {
        val trimmed = link.trim()

        if (
            !trimmed.startsWith("http") ||
            !trimmed.contains("music.apple.com")
        ) {
            _uiState.update {
                it.copy(
                    errorMessage = "Invalid Apple Music playlist link"
                )
            }
            return
        }

        val playlistId =
            Regex("""pl\.[A-Za-z0-9_\-]+""")
                .find(trimmed)
                ?.value
                ?: trimmed.hashCode().toString()

        importJob?.cancel()

        importJob = viewModelScope.launch(Dispatchers.IO) {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                )
            }

            try {

                // ---------------------------------------------------------
                // 1. Download Apple Music playlist page
                // ---------------------------------------------------------

                val client = okhttp3.OkHttpClient.Builder()
                    .dns { hostname ->
                        val addresses = InetAddress.getAllByName(hostname)

                        val ipv4Addresses = addresses.filterIsInstance<Inet4Address>()

                        if (ipv4Addresses.isNotEmpty()) {
                            ipv4Addresses
                        } else {
                            addresses.toList()
                        }
                    }
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .writeTimeout(20, TimeUnit.SECONDS)
                    .callTimeout(30, TimeUnit.SECONDS)
                    .build()

                val request = okhttp3.Request.Builder()
                    .url(trimmed)
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                                "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                "Chrome/120.0.0.0 Safari/537.36"
                    )
                    .header(
                        "Accept",
                        "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"
                    )
                    .build()

                val html = client.newCall(request)
                    .execute()
                    .use { response ->

                        if (!response.isSuccessful) {
                            throw Exception(
                                "Apple Music returned HTTP ${response.code}"
                            )
                        }

                        response.body?.string().orEmpty()
                    }

                if (html.isBlank()) {
                    throw Exception(
                        "Apple Music returned an empty page."
                    )
                }

                // ---------------------------------------------------------
                // 2. Extract Apple Music serialized data
                // ---------------------------------------------------------

                val dataJson = Regex(
                    """<script[^>]*id="serialized-server-data"[^>]*>(.*?)</script>""",
                    RegexOption.DOT_MATCHES_ALL
                )
                    .find(html)
                    ?.groupValues
                    ?.getOrNull(1)
                    ?.trim()

                if (dataJson.isNullOrBlank()) {
                    throw Exception(
                        "Could not read Apple Music playlist data. " +
                                "Apple Music may have changed its webpage format."
                    )
                }

                // ---------------------------------------------------------
                // 3. Parse tracks
                // ---------------------------------------------------------

                val tracks = mutableListOf<AppleTrack>()

                collectTracks(
                    json.parseToJsonElement(dataJson),
                    tracks,
                )

                // Remove accidental duplicates.
                val uniqueTracks = tracks
                    .distinctBy {
                        "${it.title.lowercase()}|${it.artist.lowercase()}"
                    }

                if (uniqueTracks.isEmpty()) {
                    throw Exception(
                        "No songs were found in this Apple Music playlist. " +
                                "Make sure the playlist is public."
                    )
                }

                // ---------------------------------------------------------
                // 4. Playlist metadata
                // ---------------------------------------------------------

                val title = Regex(
                    """<meta property="og:title" content="([^"]+)"""
                )
                    .find(html)
                    ?.groupValues
                    ?.getOrNull(1)
                    ?.replace("&amp;", "&")
                    ?.replace("&#39;", "'")
                    ?.replace("&quot;", "\"")
                    ?: "Apple Music Playlist"

                val cover = Regex(
                    """<meta property="og:image" content="([^"]+)"""
                )
                    .find(html)
                    ?.groupValues
                    ?.getOrNull(1)

                val localId = "APPLE_MUSIC_PLAYLIST_$playlistId"
                val total = tracks.size

                // ---------------------------------------------------------
                // 5. Search YouTube for every Apple Music track
                // ---------------------------------------------------------

                val semaphore = Semaphore(4)

                val matched = uniqueTracks
                    .map { track ->

                        async {

                            semaphore.withPermit {

                                try {

                                    val query =
                                        "${track.artist} ${track.title}"
                                            .trim()

                                    val searchResult =
                                        withTimeoutOrNull(20_000L) {

                                            YouTube.search(
                                                query = query,
                                                filter = YouTube.SearchFilter.FILTER_SONG,
                                            )
                                        }

                                    val candidates =
                                        searchResult
                                            ?.getOrNull()
                                            ?.items
                                            ?.filterIsInstance<SongItem>()
                                            ?.distinctBy { it.id }
                                            .orEmpty()

                                    if (candidates.isEmpty()) {
                                        return@withPermit null
                                    }

                                    val best =
                                        candidates.maxByOrNull { candidate ->

                                            SpotifyMapper.matchScore(
                                                spotifyTitle = track.title,
                                                spotifyArtist = track.artist,
                                                spotifyDurationMs =
                                                    track.durationSec * 1000,
                                                candidateTitle =
                                                    candidate.title,
                                                candidateArtist =
                                                    candidate.artists
                                                        .joinToString(" ") {
                                                            it.name
                                                        },
                                                candidateDurationSec =
                                                    candidate.duration,
                                            )
                                        }

                                    best?.toMediaMetadata()

                                } catch (e: Exception) {

                                    reportException(e)

                                    null
                                }
                            }
                        }
                    }
                    .awaitAll()
                    .filterNotNull()

                // ---------------------------------------------------------
                // 6. Make sure we actually found songs
                // ---------------------------------------------------------

                if (matched.isEmpty()) {
                    throw Exception(
                        "Apple Music songs were found, but Vertx " +
                                "could not match any of them on YouTube."
                    )
                }

                // ---------------------------------------------------------
                // 7. Save playlist + songs to Vertx database
                // ---------------------------------------------------------

                database.withTransaction {

                    val existing =
                        playlist(localId).first()

                    val now =
                        LocalDateTime.now()

                    val entity =
                        existing?.playlist?.copy(
                            name = title,
                            bookmarkedAt =
                                existing.playlist.bookmarkedAt ?: now,
                            lastUpdateTime = now,
                            thumbnailUrl = cover,
                            isEditable = true,
                        )
                            ?: PlaylistEntity(
                                id = localId,
                                name = title,
                                bookmarkedAt = now,
                                lastUpdateTime = now,
                                thumbnailUrl = cover,
                                isEditable = true,
                            )

                    if (existing == null) {
                        insert(entity)
                    } else {
                        update(entity)
                    }

                    // Insert songs.
                    matched.forEach { metadata ->
                        insert(metadata)
                    }

                    // Replace playlist mapping.
                    clearPlaylist(localId)

                    matched.forEachIndexed { index, metadata ->

                        insert(
                            PlaylistSongMap(
                                playlistId = localId,
                                songId = metadata.id,
                                position = index,
                                setVideoId = metadata.setVideoId,
                            )
                        )
                    }
                    val importedCount = matched.size

                    if (importedCount == 0) {
                        throw Exception("No songs could be matched and added to your library.")
                    }

                    val message = if (importedCount == total) {
                        "Import completed successfully!\n\n$importedCount songs added to your library."
                    } else {
                        "Import completed.\n\n$importedCount of $total songs were added to your library."
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = message,
                        )
                    }

                    update(
                        entity.copy(
                            lastUpdateTime = now
                        )
                    )
                }

                // ---------------------------------------------------------
                // 8. Success
                // ---------------------------------------------------------

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                    )
                }

            } catch (e: Exception) {

                if (e !is kotlinx.coroutines.CancellationException) {

                    reportException(e)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = null,
                            errorMessage = e.message ?: "Failed to import playlist"
                        )
                    }
                }

            } finally {

                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }

    /**
     * Recursively searches Apple Music's serialized page JSON
     * for trackLockup objects.
     */
    private fun collectTracks(
        element: JsonElement,
        out: MutableList<AppleTrack>,
    ) {
        when (element) {

            is JsonObject -> {

                val kind =
                    (element["itemKind"]
                            as? kotlinx.serialization.json.JsonPrimitive)
                        ?.contentOrNull

                val items =
                    element["items"] as? JsonArray

                if (
                    kind == "trackLockup" &&
                    items != null
                ) {

                    items.forEach { item ->

                        val obj =
                            item as? JsonObject
                                ?: return@forEach

                        val title =
                            (
                                    obj["title"]
                                            as? kotlinx.serialization.json.JsonPrimitive
                                    )
                                ?.contentOrNull
                                ?: return@forEach

                        val artist =
                            (
                                    obj["artistName"]
                                            as? kotlinx.serialization.json.JsonPrimitive
                                    )
                                ?.contentOrNull
                                .orEmpty()

                        val durationMs =
                            (
                                    obj["duration"]
                                            as? kotlinx.serialization.json.JsonPrimitive
                                    )
                                ?.longOrNull
                                ?: 0L

                        out.add(
                            AppleTrack(
                                title = title,
                                artist = artist,
                                durationSec =
                                    (durationMs / 1000L).toInt(),
                            )
                        )
                    }

                } else {

                    element.values.forEach {
                        collectTracks(
                            it,
                            out,
                        )
                    }
                }
            }

            is JsonArray -> {

                element.forEach {
                    collectTracks(
                        it,
                        out,
                    )
                }
            }

            else -> Unit
        }
    }

    fun cancelImport() {
        importJob?.cancel()
        importJob = null

        _uiState.update {
            it.copy(
                isLoading = false
            )
        }
    }

    fun dismissError() {
        _uiState.update {
            it.copy(
                errorMessage = null
            )
        }
    }
    fun dismissSuccess() = _uiState.update {
        it.copy(successMessage = null)
    }
}