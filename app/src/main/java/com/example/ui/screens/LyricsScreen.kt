package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SongData
import com.example.model.LyricLine
import com.example.model.PlayerUiState
import com.example.ui.components.formatTimeMs
import com.example.ui.theme.SunsetGoldBright

@Composable
fun LyricsScreen(
    uiState: PlayerUiState,
    onSeekAndPlay: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeLyricIndex = uiState.currentLyricIndex
    val listState = rememberLazyListState()

    LaunchedEffect(activeLyricIndex) {
        if (activeLyricIndex >= 0 && uiState.isPlaying) {
            val target = (activeLyricIndex - 2).coerceAtLeast(0)
            listState.animateScrollToItem(target)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = stringResource(R.string.song_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.lyrics_header_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(SongData.lyrics) { idx, line ->
                    val showSectionHeader = idx == 0 || SongData.lyrics[idx - 1].sectionTitle != line.sectionTitle
                    val isCurrent = idx == activeLyricIndex
                    val isPassed = idx < activeLyricIndex

                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (showSectionHeader) {
                            SectionDividerHeader(
                                title = line.sectionTitle,
                                isChorus = line.isChorus,
                                startMs = line.timeMs,
                            )
                        }
                        LyricRowItem(
                            line = line,
                            isCurrent = isCurrent,
                            isPassed = isPassed,
                            onClick = { onSeekAndPlay(line.timeMs) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionDividerHeader(
    title: String,
    isChorus: Boolean,
    startMs: Long,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (isChorus) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isChorus) SunsetGoldBright else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Text(
            text = formatTimeMs(startMs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LyricRowItem(
    line: LyricLine,
    isCurrent: Boolean,
    isPassed: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = when {
            isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            line.isInstrumental -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.75f)
        },
        border = if (isCurrent) {
            BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("lyric_row_${line.timeMs}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isCurrent) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = stringResource(R.string.section_now_playing),
                    tint = SunsetGoldBright,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = line.text,
                style = when {
                    isCurrent -> MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    line.isChorus -> MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                    else -> MaterialTheme.typography.bodyLarge
                },
                color = when {
                    isCurrent -> SunsetGoldBright
                    isPassed -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    line.isInstrumental -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatTimeMs(line.timeMs),
                style = MaterialTheme.typography.labelSmall,
                color = if (isCurrent) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                },
            )
        }
    }
}
