package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SongData
import com.example.model.PlayerUiState
import com.example.ui.components.EqualizerBars
import com.example.ui.components.KenBurnsPhotoStage
import com.example.ui.components.formatTimeMs
import com.example.ui.theme.SunsetGoldBright

@Composable
fun MvPlayerScreen(
    uiState: PlayerUiState,
    onTogglePlay: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onPrevPhoto: () -> Unit,
    onNextPhoto: () -> Unit,
    onToggleLoop: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleFillCrop: () -> Unit,
    onOpenEffects: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = uiState.isFullscreen) {
        onToggleFullscreen()
    }

    val currentSlide = uiState.currentSlide
    val activeCount = uiState.activeSlides.size
    val displayIndex = if (activeCount > 0) (uiState.currentSlideIndex % activeCount) + 1 else 0
    val chapter = uiState.currentChapter

    var isDraggingSlider by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val playbackFraction = if (uiState.durationMs > 0L) {
        (uiState.currentPositionMs.toFloat() / uiState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val sliderValue = if (isDraggingSlider) dragFraction else playbackFraction

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // 1. Full-bleed animated Ken Burns MV photo backdrop
        if (currentSlide != null) {
            KenBurnsPhotoStage(
                slide = currentSlide,
                isPlaying = uiState.isPlaying,
                transitionEffect = uiState.transitionEffect,
                photoFilter = uiState.photoFilter,
                fillCrop = uiState.fillCrop,
                showBokeh = uiState.showBokeh,
                beatIntensity = chapter.intensity,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(enabled = uiState.isFullscreen) { onToggleFullscreen() },
            )
        }

        // 2. Top floating cinema header
        AnimatedVisibility(
            visible = !uiState.isFullscreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        EqualizerBars(
                            isPlaying = uiState.isPlaying,
                            intensity = chapter.intensity,
                            barCount = 4,
                            maxHeight = 14.dp,
                            barWidth = 2.5.dp,
                        )
                        Text(
                            text = "$displayIndex / $activeCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "•",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = chapter.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onToggleFillCrop,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.56f))
                            .testTag("toggle_crop_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.fillCrop) Icons.Rounded.FitScreen else Icons.Rounded.AspectRatio,
                            contentDescription = "สลับขนาดการแสดงภาพ",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onOpenEffects,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.56f))
                            .testTag("open_effects_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(R.string.action_effects),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.56f))
                            .testTag("toggle_fullscreen_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = stringResource(R.string.action_fullscreen),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }

        // Fullscreen exit pill
        AnimatedVisibility(
            visible = uiState.isFullscreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(12.dp),
        ) {
            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                    .testTag("exit_fullscreen_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.FullscreenExit,
                    contentDescription = stringResource(R.string.action_exit_fullscreen),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // 3. Center-left / center-right photo step arrows (non-fullscreen)
        if (!uiState.isFullscreen && activeCount > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrevPhoto,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.34f))
                        .testTag("prev_photo_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                        contentDescription = stringResource(R.string.action_prev_photo),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(28.dp),
                    )
                }
                IconButton(
                    onClick = onNextPhoto,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.34f))
                        .testTag("next_photo_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                        contentDescription = stringResource(R.string.action_next_photo),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }

        // 4. Bottom overlay: Synced karaoke lyrics + slide caption + playback deck
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                        ),
                    ),
                )
                .padding(horizontal = 16.dp)
                .then(
                    if (uiState.isFullscreen) {
                        Modifier
                            .navigationBarsPadding()
                            .padding(bottom = 24.dp)
                    } else {
                        Modifier.padding(bottom = 12.dp)
                    },
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Synced Karaoke Lyrics Display
            if (uiState.showLyricsOverlay) {
                AnimatedContent(
                    targetState = uiState.currentLyric,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 3 }) togetherWith
                            (fadeOut() + slideOutVertically { -it / 3 })
                    },
                    label = "mv_lyric_line",
                ) { lyric ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (lyric.isChorus) {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                            } else {
                                MaterialTheme.colorScheme.background.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (lyric.isChorus) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = stringResource(R.string.cd_chapter_icon),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = lyric.sectionTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SunsetGoldBright,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lyric.text,
                            style = if (lyric.isChorus) {
                                MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 30.sp,
                                )
                            } else {
                                MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 26.sp,
                                )
                            },
                            color = if (lyric.isChorus) SunsetGoldBright else MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }
            }

            // Fullscreen stops after lyrics overlay
            AnimatedVisibility(visible = !uiState.isFullscreen) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Song Title & Slide Caption Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.song_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = currentSlide?.caption ?: stringResource(R.string.song_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        EqualizerBars(
                            isPlaying = uiState.isPlaying,
                            intensity = chapter.intensity,
                            barCount = 7,
                            maxHeight = 24.dp,
                            barWidth = 3.5.dp,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Chapter Quick-Jump Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(SongData.chapters) { item ->
                            val isSelected = item.label == chapter.label
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onSeekTo(item.startMs) }
                                    .testTag("chapter_chip_${item.startMs}"),
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Timeline Scrubber
                    Slider(
                        value = sliderValue,
                        onValueChange = { fraction ->
                            isDraggingSlider = true
                            dragFraction = fraction
                        },
                        onValueChangeFinished = {
                            isDraggingSlider = false
                            onSeekTo((dragFraction * uiState.durationMs).toLong())
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("song_progress_slider"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val shownMs = if (isDraggingSlider) {
                            (dragFraction * uiState.durationMs).toLong()
                        } else {
                            uiState.currentPositionMs
                        }
                        Text(
                            text = formatTimeMs(shownMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatTimeMs(uiState.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Main Transport Control Deck
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onToggleLoop,
                            modifier = Modifier.testTag("loop_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.isLooping) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = stringResource(
                                    if (uiState.isLooping) R.string.action_loop_off else R.string.action_loop_on,
                                ),
                                tint = if (uiState.isLooping) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }

                        IconButton(
                            onClick = { onSeekBy(-10_000L) },
                            modifier = Modifier.testTag("rewind_10_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = stringResource(R.string.action_rewind_10),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(30.dp),
                            )
                        }

                        // Primary Play/Pause Golden Button
                        Surface(
                            onClick = onTogglePlay,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(68.dp)
                                .shadow(12.dp, CircleShape, ambientColor = SunsetGoldBright, spotColor = SunsetGoldBright)
                                .testTag("play_pause_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(
                                        if (uiState.isPlaying) R.string.action_pause else R.string.action_play,
                                    ),
                                    modifier = Modifier.size(38.dp),
                                )
                            }
                        }

                        IconButton(
                            onClick = { onSeekBy(10_000L) },
                            modifier = Modifier.testTag("forward_10_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = stringResource(R.string.action_forward_10),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(30.dp),
                            )
                        }

                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier.testTag("mute_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.isMuted) {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                contentDescription = stringResource(
                                    if (uiState.isMuted) R.string.action_unmute else R.string.action_mute,
                                ),
                                tint = if (uiState.isMuted) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
