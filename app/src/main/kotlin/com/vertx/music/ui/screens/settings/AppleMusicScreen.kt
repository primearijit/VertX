package com.vertx.music.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

import com.vertx.music.LocalPlayerAwareWindowInsets
import com.vertx.music.R
import com.vertx.music.ui.component.IconButton
import com.vertx.music.ui.component.Material3SettingsGroup
import com.vertx.music.ui.component.Material3SettingsItem
import com.vertx.music.ui.utils.appTopBarWindowInsets
import com.vertx.music.ui.utils.backToMain
import com.vertx.music.viewmodels.AppleMusicImportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppleMusicScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: AppleMusicImportViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    var playlistLink by rememberSaveable {
        mutableStateOf("")
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .windowInsetsPadding(
                LocalPlayerAwareWindowInsets.current.only(
                    WindowInsetsSides.Horizontal +
                            WindowInsetsSides.Bottom
                )
            )
            .verticalScroll(
                rememberScrollState()
            )
            .padding(
                horizontal = 24.dp
            )
    ) {

        Spacer(
            modifier = Modifier.windowInsetsPadding(
                LocalPlayerAwareWindowInsets.current.only(
                    WindowInsetsSides.Top
                )
            )
        )

        Text(
            text = "Apple Music",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(
                start = 8.dp,
                top = 24.dp,
                bottom = 16.dp
            )
        )

        Material3SettingsGroup(
            title = "Import via Apple Music",
            items = listOf(

                Material3SettingsItem(

                    title = {

                        OutlinedTextField(
                            value = playlistLink,

                            onValueChange = { newValue ->
                                playlistLink = newValue
                            },

                            label = {
                                Text(
                                    "Apple Music Playlist Link"
                                )
                            },

                            placeholder = {
                                Text(
                                    "https://music.apple.com/.../pl.xxxx"
                                )
                            },

                            singleLine = true,

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    vertical = 4.dp
                                ),

                            trailingIcon = {

                                if (playlistLink.isNotEmpty()) {

                                    IconButton(
                                        onClick = {
                                            playlistLink = ""
                                        },
                                        onLongClick = {}
                                    ) {

                                        Icon(
                                            painter = painterResource(
                                                R.drawable.close
                                            ),
                                            contentDescription = "Clear"
                                        )
                                    }
                                }
                            }
                        )
                    },

                    description = {

                        Button(
                            onClick = {

                                val link = playlistLink.trim()

                                if (link.isBlank()) {

                                    android.widget.Toast.makeText(
                                        context,
                                        "Please enter an Apple Music playlist link",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()

                                    return@Button
                                }

                                if (
                                    !link.startsWith("http") ||
                                    !link.contains("music.apple.com")
                                ) {

                                    android.widget.Toast.makeText(
                                        context,
                                        "Please enter a valid Apple Music playlist link",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()

                                    return@Button
                                }

                                viewModel.importPlaylistByLink(link)
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    top = 8.dp
                                ),

                            shape = RoundedCornerShape(
                                12.dp
                            ),

                            enabled = !state.isLoading,

                            colors = ButtonDefaults.buttonColors(
                                containerColor =
                                    MaterialTheme.colorScheme.primary,

                                contentColor =
                                    MaterialTheme.colorScheme.onPrimary
                            )

                        ) {

                            Text(
                                text = if (state.isLoading) {
                                    "Importing..."
                                } else {
                                    "Import Playlist"
                                },

                                color =
                                    MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    },

                    icon = painterResource(
                        R.drawable.link
                    ),

                    onClick = {}
                )
            )
        )

        Spacer(
            modifier = Modifier.height(
                36.dp
            )
        )
    }

    TopAppBar(
        windowInsets = appTopBarWindowInsets(),

        title = {},

        navigationIcon = {

            IconButton(
                onClick = navController::navigateUp,
                onLongClick = navController::backToMain,
            ) {

                Icon(
                    painter = painterResource(
                        R.drawable.arrow_back
                    ),
                    contentDescription = null
                )
            }
        },

        scrollBehavior = scrollBehavior,

        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        )
    )

    /*
     * Show import errors from AppleMusicImportViewModel.
     */
    state.errorMessage?.let { errorMessage ->

        AlertDialog(
            onDismissRequest = {
                viewModel.dismissError()
            },

            title = {
                Text(
                    text = "Apple Music Import"
                )
            },

            text = {
                Text(
                    text = errorMessage
                )
            },

            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissError()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    /*
     * Show success message after the import
     * has completely finished.
     */
    state.successMessage?.let { successMessage ->

        AlertDialog(
            onDismissRequest = {
                viewModel.dismissSuccess()
            },

            title = {
                Text(
                    text = "Import Complete"
                )
            },

            text = {
                Text(
                    text = successMessage
                )
            },

            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissSuccess()
                    }
                ) {
                    Text("Done")
                }
            }
        )
    }
}