/**
 * Vertx Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vertx.music.ui.screens

import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.ExperimentalFoundationApi

import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.lazy.grid.GridCells
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.lazy.grid.GridItemSpan
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.foundation.lazy.grid.items
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.material3.Icon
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
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.runtime.getValue
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.runtime.rememberCoroutineScope
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.Modifier
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.platform.LocalHapticFeedback
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.res.painterResource
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.res.stringResource
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.compose.ui.unit.dp
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vertx.music.ui.utils.appTopBarWindowInsets
import androidx.navigation.NavController
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.LocalPlayerAwareWindowInsets
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.R
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.utils.rememberGridColumns
import com.vertx.music.constants.GridItemSize
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.constants.GridItemsSizeKey
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.constants.GridThumbnailHeight
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.component.ChipsRow
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.component.IconButton
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.component.LocalMenuState
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.component.YouTubeGridItem
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.component.shimmer.GridItemPlaceHolder
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.component.shimmer.ShimmerHost
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.menu.YouTubeAlbumMenu
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.menu.YouTubeArtistMenu
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.menu.YouTubePlaylistMenu
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.utils.backToMain
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.utils.bounceClick
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.utils.combinedBounceClick
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.utils.rememberEnumPreference
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.viewmodels.AccountContentType
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.viewmodels.AccountViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AccountScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: AccountViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val haptic = LocalHapticFeedback.current

    val coroutineScope = rememberCoroutineScope()

    val playlists by viewModel.playlists.collectAsState()
    val albums by viewModel.albums.collectAsState()
    val artists by viewModel.artists.collectAsState()
    val selectedContentType by viewModel.selectedContentType.collectAsState()
    val gridItemSize by rememberEnumPreference(GridItemsSizeKey, GridItemSize.BIG)

    LazyVerticalGrid(
        columns = rememberGridColumns(),
        contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ChipsRow(
                chips = listOf(
                    AccountContentType.PLAYLISTS to stringResource(R.string.filter_playlists),
                    AccountContentType.ALBUMS to stringResource(R.string.filter_albums),
                    AccountContentType.ARTISTS to stringResource(R.string.filter_artists),
                ),
                currentValue = selectedContentType,
                onValueUpdate = { viewModel.setSelectedContentType(it) },
            )
        }

        when (selectedContentType) {
            AccountContentType.PLAYLISTS -> {
                items(
                    items = playlists.orEmpty().distinctBy { it.id },
                    key = { it.id },
                ) { item ->
                    YouTubeGridItem(
                        item = item,
                        fillMaxWidth = true,
                        modifier = Modifier
                            .combinedBounceClick(
                                onClick = {
                                    navController.navigate("online_playlist/${item.id}")
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    menuState.show {
                                        YouTubePlaylistMenu(
                                            playlist = item,
                                            coroutineScope = coroutineScope,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ),
                    )
                }

                if (playlists == null) {
                    items(8) {
                        ShimmerHost {
                            GridItemPlaceHolder(fillMaxWidth = true)
                        }
                    }
                }
            }

            AccountContentType.ALBUMS -> {
                items(
                    items = albums.orEmpty().distinctBy { it.id },
                    key = { it.id }
                ) { item ->
                    YouTubeGridItem(
                        item = item,
                        fillMaxWidth = true,
                        modifier = Modifier
                            .combinedBounceClick(
                                onClick = {
                                    navController.navigate("album/${item.id}")
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    menuState.show {
                                        YouTubeAlbumMenu(
                                            albumItem = item,
                                            navController = navController,
                                            onDismiss = menuState::dismiss
                                        )
                                    }
                                }
                            )
                    )
                }

                if (albums == null) {
                    items(8) {
                        ShimmerHost {
                            GridItemPlaceHolder(fillMaxWidth = true)
                        }
                    }
                }
            }

            AccountContentType.ARTISTS -> {
                items(
                    items = artists.orEmpty().distinctBy { it.id },
                    key = { it.id }
                ) { item ->
                    YouTubeGridItem(
                        item = item,
                        fillMaxWidth = true,
                        modifier = Modifier
                            .combinedBounceClick(
                                onClick = {
                                    navController.navigate("artist/${item.id}")
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    menuState.show {
                                        YouTubeArtistMenu(
                                            artist = item,
                                            onDismiss = menuState::dismiss
                                        )
                                    }
                                }
                            )
                    )
                }

                if (artists == null) {
                    items(8) {
                        ShimmerHost {
                            GridItemPlaceHolder(fillMaxWidth = true)
                        }
                    }
                }
            }
        }
    }

    TopAppBar(
            windowInsets = appTopBarWindowInsets(),
        title = { Text(stringResource(R.string.account)) },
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
}
