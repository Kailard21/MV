package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppTab
import com.example.ui.components.EditCaptionDialog
import com.example.ui.components.EffectsBottomSheet
import com.example.ui.components.MiniPlayerBar
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.LyricsScreen
import com.example.ui.screens.MvPlayerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MvPlayerViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MvPlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            MyApplicationTheme {
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_STOP) {
                            viewModel.pauseForBackground()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                ChoferSaiNueaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ChoferSaiNueaApp(viewModel: MvPlayerViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeStatusMessage()
        }
    }

    // Back from secondary tabs returns to the MV stage
    BackHandler(enabled = uiState.selectedTab != AppTab.MV && !uiState.isFullscreen) {
        viewModel.selectTab(AppTab.MV)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                )
            },
            bottomBar = {
                if (!useRail && !uiState.isFullscreen) {
                    Column(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        AnimatedVisibility(
                            visible = uiState.selectedTab != AppTab.MV,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            MiniPlayerBar(
                                uiState = uiState,
                                onTogglePlay = viewModel::togglePlayPause,
                                onOpenMv = { viewModel.selectTab(AppTab.MV) },
                            )
                        }
                        AppBottomNavBar(
                            selectedTab = uiState.selectedTab,
                            onSelectTab = viewModel::selectTab,
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && !uiState.isFullscreen) {
                    AppNavigationRail(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.selectedTab) {
                        AppTab.MV -> MvPlayerScreen(
                            uiState = uiState,
                            onTogglePlay = viewModel::togglePlayPause,
                            onSeekTo = viewModel::seekTo,
                            onSeekBy = viewModel::seekBy,
                            onPrevPhoto = viewModel::previousPhoto,
                            onNextPhoto = viewModel::nextPhoto,
                            onToggleLoop = viewModel::toggleLoop,
                            onToggleMute = viewModel::toggleMute,
                            onToggleFullscreen = viewModel::toggleFullscreen,
                            onToggleFillCrop = viewModel::toggleFillCrop,
                            onOpenEffects = { viewModel.setEffectsSheetVisible(true) },
                        )

                        AppTab.GALLERY -> Column(modifier = Modifier.fillMaxSize()) {
                            GalleryScreen(
                                uiState = uiState,
                                onAddPhotos = viewModel::addUserPhotos,
                                onJumpToSlide = viewModel::jumpToSlideInMv,
                                onEditSlide = viewModel::openCaptionEditor,
                                onToggleSlideEnabled = viewModel::toggleSlideEnabled,
                                onMoveUp = viewModel::moveSlideUp,
                                onMoveDown = viewModel::moveSlideDown,
                                onDeleteSlide = viewModel::deleteSlide,
                                modifier = Modifier.weight(1f),
                            )
                            if (useRail) {
                                MiniPlayerBar(
                                    uiState = uiState,
                                    onTogglePlay = viewModel::togglePlayPause,
                                    onOpenMv = { viewModel.selectTab(AppTab.MV) },
                                    modifier = Modifier.navigationBarsPadding(),
                                )
                            }
                        }

                        AppTab.LYRICS -> Column(modifier = Modifier.fillMaxSize()) {
                            LyricsScreen(
                                uiState = uiState,
                                onSeekAndPlay = viewModel::seekAndPlay,
                                modifier = Modifier.weight(1f),
                            )
                            if (useRail) {
                                MiniPlayerBar(
                                    uiState = uiState,
                                    onTogglePlay = viewModel::togglePlayPause,
                                    onOpenMv = { viewModel.selectTab(AppTab.MV) },
                                    modifier = Modifier.navigationBarsPadding(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showEffectsSheet) {
        EffectsBottomSheet(
            uiState = uiState,
            onSelectFilter = viewModel::setPhotoFilter,
            onSelectTransition = viewModel::setTransitionEffect,
            onSelectInterval = viewModel::setIntervalMode,
            onSelectSpeed = viewModel::setPlaybackSpeed,
            onToggleBokeh = viewModel::toggleBokeh,
            onToggleLyricsOverlay = viewModel::toggleLyricsOverlay,
            onDismiss = { viewModel.setEffectsSheetVisible(false) },
        )
    }

    uiState.editingSlide?.let { slide ->
        EditCaptionDialog(
            slide = slide,
            onDismiss = viewModel::dismissCaptionEditor,
            onSave = { title, caption, style ->
                viewModel.saveSlideEdits(slide.id, title, caption, style)
            },
        )
    }
}

@Composable
private fun AppBottomNavBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        AppTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            val icon = when (tab) {
                AppTab.MV -> if (selected) Icons.Rounded.Movie else Icons.Outlined.Movie
                AppTab.GALLERY -> if (selected) Icons.Rounded.PhotoLibrary else Icons.Outlined.PhotoLibrary
                AppTab.LYRICS -> if (selected) Icons.Rounded.Lyrics else Icons.Outlined.Lyrics
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                label = { Text(text = tab.label, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun AppNavigationRail(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxHeight()
            .navigationBarsPadding(),
    ) {
        AppTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            val icon = when (tab) {
                AppTab.MV -> if (selected) Icons.Rounded.Movie else Icons.Outlined.Movie
                AppTab.GALLERY -> if (selected) Icons.Rounded.PhotoLibrary else Icons.Outlined.PhotoLibrary
                AppTab.LYRICS -> if (selected) Icons.Rounded.Lyrics else Icons.Outlined.Lyrics
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                label = { Text(text = tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
            )
        }
    }
}
