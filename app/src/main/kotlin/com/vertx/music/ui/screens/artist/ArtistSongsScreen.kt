/**
 * Vertx Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vertx.music.ui.screens.artist

import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.ExperimentalFoundationApi

import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.layout.Box
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.layout.Row
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.layout.Spacer
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.layout.padding
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.lazy.itemsIndexed
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.lazy.rememberLazyListState
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.material3.Icon
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.material3.IconButton
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.material3.MaterialTheme
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.material3.Text
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.material3.TopAppBar
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.material3.TopAppBarScrollBehavior
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.runtime.Composable
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.runtime.getValue
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.Alignment
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.Modifier
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.platform.LocalContext
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.platform.LocalHapticFeedback
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.res.painterResource
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.res.pluralStringResource
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.unit.dp
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.navigation.NavController
import com.vertx.music.LocalPlayerAwareWindowInsets
import com.vertx.music.LocalPlayerConnection
import com.vertx.music.R
import com.vertx.music.constants.ArtistSongSortDescendingKey
import com.vertx.music.constants.ArtistSongSortType
import com.vertx.music.constants.ArtistSongSortTypeKey
import com.vertx.music.constants.CONTENT_TYPE_HEADER
import com.vertx.music.constants.HideExplicitKey
import com.vertx.music.extensions.toMediaItem
import com.vertx.music.playback.queues.ListQueue
import com.vertx.music.ui.component.HideOnScrollFAB
import com.vertx.music.ui.component.IconButton
import com.vertx.music.ui.component.ListScrollRail
import com.vertx.music.ui.component.LocalMenuState
import com.vertx.music.ui.component.SongListItem
import com.vertx.music.ui.component.SortHeader
import com.vertx.music.ui.component.buildAlphabetSectionIndex
import com.vertx.music.ui.menu.SongMenu
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.utils.backToMain
import com.vertx.music.ui.utils.bounceClick
import com.vertx.music.ui.utils.combinedBounceClick
import com.vertx.music.utils.listItemShape
import com.vertx.music.utils.rememberEnumPreference
import com.vertx.music.utils.rememberPreference
import com.vertx.music.viewmodels.ArtistSongsViewModel

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ArtistSongsScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: ArtistSongsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val menuState = LocalMenuState.current
    val haptic = LocalHapticFeedback.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsState()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()

    val (sortType, onSortTypeChange) = rememberEnumPreference(
        ArtistSongSortTypeKey,
        ArtistSongSortType.CREATE_DATE
    )
    val (sortDescending, onSortDescendingChange) = rememberPreference(
        ArtistSongSortDescendingKey,
        true
    )
    val hideExplicit by rememberPreference(key = HideExplicitKey, defaultValue = false)
    val artist by viewModel.artist.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val lazyListState = rememberLazyListState()

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = lazyListState,
            contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
        ) {
            item(
                key = "header",
                contentType = CONTENT_TYPE_HEADER,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    SortHeader(
                        sortType = sortType,
                        sortDescending = sortDescending,
                        onSortTypeChange = onSortTypeChange,
                        onSortDescendingChange = onSortDescendingChange,
                        sortTypeText = { sortType ->
                            when (sortType) {
                                ArtistSongSortType.CREATE_DATE -> R.string.sort_by_create_date
                                ArtistSongSortType.NAME -> R.string.sort_by_name
                                ArtistSongSortType.PLAY_TIME -> R.string.sort_by_play_time
                            }
                        },
                    )

                    Spacer(Modifier.weight(1f))

                    Text(
                        text = pluralStringResource(R.plurals.n_song, songs.size, songs.size),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            itemsIndexed(
                items = songs,
                key = { _, item -> item.id },
            ) { index, song ->
                SongListItem(
                    song = song,
                    showInLibraryIcon = true,
                    isActive = song.id == mediaMetadata?.id,
                    isPlaying = isPlaying,
                    shape = listItemShape(index, songs.size),
                    trailingContent = {
                        IconButton(
                            onClick = {
                                menuState.show {
                                    SongMenu(
                                        originalSong = song,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.more_vert),
                                contentDescription = null,
                            )
                        }
                    },
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .combinedBounceClick(
                            onClick = {
                                if (song.id == mediaMetadata?.id) {
                                    playerConnection.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(
                                        ListQueue(
                                            title = context.getString(R.string.queue_all_songs),
                                            items = songs.map { it.toMediaItem() },
                                            startIndex = index,
                                        ),
                                    )
                                }
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                menuState.show {
                                    SongMenu(
                                        originalSong = song,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                        )
                        .animateItem(),
                )
            }
        }

        TopAppBar(
            windowInsets = appTopBarWindowInsets(),
            title = { Text(artist?.artist?.name.orEmpty()) },
            navigationIcon = {
                IconButton(
                    onClick = navController::navigateUp,
                    onLongClick = navController::backToMain,
                ) {
                    Icon(
                        painterResource(R.drawable.arrow_back),
                        contentDescription = null,
                    )
                }
            },
        )

        ListScrollRail(
            lazyListState = lazyListState,
            itemCount = songs.size,
            sectionIndexMap = if (sortType == ArtistSongSortType.NAME) {
                remember(songs) { buildAlphabetSectionIndex(songs) { it.title } }
            } else {
                null
            },
        )

        HideOnScrollFAB(
            lazyListState = lazyListState,
            icon = R.drawable.shuffle,
            onClick = {
                playerConnection.playQueue(
                    ListQueue(
                        title = artist?.artist?.name,
                        items = songs.shuffled().map { it.toMediaItem() },
                    ),
                )
            },
        )
    }
}
