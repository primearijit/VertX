/**
 * Vertx Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vertx.music.utils

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.SimpleCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

@OptIn(UnstableApi::class)
object SongExporter {

    sealed interface Result {
        object Success : Result
        data class Failure(val message: String) : Result
    }

    fun suggestedFileName(title: String, artist: String): String {
        val sanitizedTitle = title.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim()
        val sanitizedArtist = artist.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim()
        return if (sanitizedArtist.isNotEmpty()) {
            "$sanitizedArtist - $sanitizedTitle.m4a"
        } else {
            "$sanitizedTitle.m4a"
        }
    }

    suspend fun export(
        context: Context,
        songId: String,
        destination: Uri,
        playerCache: SimpleCache,
        downloadCache: SimpleCache,
    ): Result = withContext(Dispatchers.IO) {
        try {
            val cache = when {
                downloadCache.keys.contains(songId) -> downloadCache
                playerCache.keys.contains(songId) -> playerCache
                else -> {
                    if (downloadCache.getCachedSpans(songId).isNotEmpty()) downloadCache
                    else if (playerCache.getCachedSpans(songId).isNotEmpty()) playerCache
                    else return@withContext Result.Failure("Track not found in cache")
                }
            }

            val spans = cache.getCachedSpans(songId)
            if (spans.isEmpty()) {
                return@withContext Result.Failure("No cached data available for export")
            }

            context.contentResolver.openOutputStream(destination)?.use { outputStream ->
                for (span in spans) {
                    val file = span.file
                    if (file?.exists() == true) {
                        file.inputStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                }
            } ?: return@withContext Result.Failure("Could not open destination stream")

            Result.Success
        } catch (e: Exception) {
            Timber.e(e, "Failed to export song $songId")
            Result.Failure(e.localizedMessage ?: e.javaClass.simpleName)
        }
    }
}
