package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SongAudioPlayer
import com.example.data.SongData
import com.example.model.AppTab
import com.example.model.KenBurnsStyle
import com.example.model.MemorySlide
import com.example.model.PhotoFilter
import com.example.model.PlayerUiState
import com.example.model.SlideImageSource
import com.example.model.SlideIntervalMode
import com.example.model.TransitionEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class MvPlayerViewModel(application: Application) : AndroidViewModel(application) {
    private val audioPlayer = SongAudioPlayer(application)

    private val _uiState = MutableStateFlow(
        PlayerUiState(
            slides = SongData.initialSlides(),
            durationMs = SongData.TOTAL_DURATION_MS,
        ),
    )
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var lastAutoAdvanceMs = 0L

    init {
        val detectedDuration = audioPlayer.getDurationMs()
        if (detectedDuration > 0L) {
            _uiState.update { it.copy(durationMs = detectedDuration) }
        }
        audioPlayer.setOnSongCompleted {
            _uiState.update { it.copy(isPlaying = false, currentPositionMs = 0L) }
            audioPlayer.seekTo(0L)
        }
        startPlaybackTicker()
    }

    private fun startPlaybackTicker() {
        viewModelScope.launch {
            while (isActive) {
                val state = _uiState.value
                if (state.isPlaying) {
                    val posMs = audioPlayer.getCurrentPositionMs()
                    val activeCount = state.activeSlides.size.coerceAtLeast(1)

                    val nextSlideIdx = when (state.intervalMode) {
                        SlideIntervalMode.SYNC_SONG -> {
                            val lyricIdx = SongData.lyrics.indexOfLast { it.timeMs <= posMs }.coerceAtLeast(0)
                            val suggested = SongData.lyrics[lyricIdx].suggestedSlideIndex
                            suggested % activeCount
                        }

                        else -> {
                            val interval = state.intervalMode.durationMs ?: 8_000L
                            if (posMs < lastAutoAdvanceMs) {
                                lastAutoAdvanceMs = posMs
                                state.currentSlideIndex % activeCount
                            } else if (posMs - lastAutoAdvanceMs >= interval) {
                                lastAutoAdvanceMs = posMs
                                (state.currentSlideIndex + 1) % activeCount
                            } else {
                                state.currentSlideIndex % activeCount
                            }
                        }
                    }

                    _uiState.update {
                        it.copy(
                            currentPositionMs = posMs,
                            currentSlideIndex = nextSlideIdx,
                        )
                    }
                }
                delay(120L)
            }
        }
    }

    fun togglePlayPause() {
        val currentlyPlaying = _uiState.value.isPlaying
        if (currentlyPlaying) {
            audioPlayer.pause()
            _uiState.update { it.copy(isPlaying = false) }
        } else {
            val started = audioPlayer.play()
            if (started) {
                lastAutoAdvanceMs = audioPlayer.getCurrentPositionMs()
                _uiState.update { it.copy(isPlaying = true) }
            }
        }
    }

    fun pauseForBackground() {
        if (_uiState.value.isPlaying) {
            audioPlayer.pause()
            _uiState.update { it.copy(isPlaying = false) }
        }
    }

    fun seekTo(positionMs: Long) {
        val duration = _uiState.value.durationMs
        val clamped = positionMs.coerceIn(0L, duration)
        audioPlayer.seekTo(clamped)
        lastAutoAdvanceMs = clamped

        val state = _uiState.value
        val activeCount = state.activeSlides.size.coerceAtLeast(1)
        val slideIdx = if (state.intervalMode == SlideIntervalMode.SYNC_SONG) {
            val lyricIdx = SongData.lyrics.indexOfLast { it.timeMs <= clamped }.coerceAtLeast(0)
            SongData.lyrics[lyricIdx].suggestedSlideIndex % activeCount
        } else {
            state.currentSlideIndex % activeCount
        }

        _uiState.update {
            it.copy(
                currentPositionMs = clamped,
                currentSlideIndex = slideIdx,
            )
        }
    }

    fun seekBy(deltaMs: Long) {
        seekTo(_uiState.value.currentPositionMs + deltaMs)
    }

    fun seekAndPlay(positionMs: Long) {
        seekTo(positionMs)
        if (!_uiState.value.isPlaying) {
            if (audioPlayer.play()) {
                _uiState.update { it.copy(isPlaying = true, selectedTab = AppTab.MV) }
            }
        } else {
            _uiState.update { it.copy(selectedTab = AppTab.MV) }
        }
    }

    fun nextPhoto() {
        val activeCount = _uiState.value.activeSlides.size
        if (activeCount <= 1) return
        lastAutoAdvanceMs = _uiState.value.currentPositionMs
        _uiState.update { it.copy(currentSlideIndex = (it.currentSlideIndex + 1) % activeCount) }
    }

    fun previousPhoto() {
        val activeCount = _uiState.value.activeSlides.size
        if (activeCount <= 1) return
        lastAutoAdvanceMs = _uiState.value.currentPositionMs
        val prev = (_uiState.value.currentSlideIndex - 1 + activeCount) % activeCount
        _uiState.update { it.copy(currentSlideIndex = prev) }
    }

    fun jumpToSlideInMv(slideId: String) {
        val active = _uiState.value.activeSlides
        val idx = active.indexOfFirst { it.id == slideId }
        if (idx >= 0) {
            lastAutoAdvanceMs = _uiState.value.currentPositionMs
            _uiState.update { it.copy(currentSlideIndex = idx, selectedTab = AppTab.MV) }
        }
    }

    fun toggleLoop() {
        val next = !_uiState.value.isLooping
        audioPlayer.setLooping(next)
        _uiState.update { it.copy(isLooping = next) }
    }

    fun toggleMute() {
        val next = !_uiState.value.isMuted
        audioPlayer.setMuted(next)
        _uiState.update { it.copy(isMuted = next) }
    }

    fun setPlaybackSpeed(speed: Float) {
        audioPlayer.setSpeed(speed)
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab, isFullscreen = false) }
    }

    fun toggleFullscreen() {
        _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun toggleFillCrop() {
        _uiState.update { it.copy(fillCrop = !it.fillCrop) }
    }

    fun setEffectsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showEffectsSheet = visible) }
    }

    fun setTransitionEffect(effect: TransitionEffect) {
        _uiState.update { it.copy(transitionEffect = effect) }
    }

    fun setPhotoFilter(filter: PhotoFilter) {
        _uiState.update { it.copy(photoFilter = filter) }
    }

    fun setIntervalMode(mode: SlideIntervalMode) {
        lastAutoAdvanceMs = _uiState.value.currentPositionMs
        _uiState.update { it.copy(intervalMode = mode) }
    }

    fun toggleBokeh() {
        _uiState.update { it.copy(showBokeh = !it.showBokeh) }
    }

    fun toggleLyricsOverlay() {
        _uiState.update { it.copy(showLyricsOverlay = !it.showLyricsOverlay) }
    }

    fun addUserPhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val styles = KenBurnsStyle.entries
        val currentSize = _uiState.value.slides.size
        val newSlides = uris.mapIndexed { idx, uri ->
            MemorySlide(
                id = "user_${UUID.randomUUID()}",
                source = SlideImageSource.UserPickedUri(uri),
                title = "ภาพความทรงจำ #${currentSize + idx + 1}",
                caption = "ภาพถ่ายที่คุณเพิ่มประกอบเพลงโชเฟอร์สายเหนือ",
                kenBurns = styles[(currentSize + idx) % styles.size],
                isEnabled = true,
                isBuiltIn = false,
            )
        }
        _uiState.update {
            it.copy(
                slides = it.slides + newSlides,
                statusMessage = "เพิ่ม ${newSlides.size} รูปลงในมิวสิกวิดีโอแล้ว",
            )
        }
    }

    fun toggleSlideEnabled(slideId: String) {
        val slides = _uiState.value.slides
        val enabledCount = slides.count { it.isEnabled }
        val target = slides.firstOrNull { it.id == slideId } ?: return
        if (target.isEnabled && enabledCount <= 1) {
            _uiState.update { it.copy(statusMessage = "ต้องมีรูปที่แสดงอย่างน้อย 1 รูปในสไลด์โชว์") }
            return
        }
        val updated = slides.map {
            if (it.id == slideId) it.copy(isEnabled = !it.isEnabled) else it
        }
        val newActiveSize = updated.count { it.isEnabled }.coerceAtLeast(1)
        _uiState.update {
            it.copy(
                slides = updated,
                currentSlideIndex = it.currentSlideIndex.coerceIn(0, newActiveSize - 1),
            )
        }
    }

    fun moveSlideUp(slideId: String) {
        val list = _uiState.value.slides.toMutableList()
        val idx = list.indexOfFirst { it.id == slideId }
        if (idx > 0) {
            val item = list.removeAt(idx)
            list.add(idx - 1, item)
            _uiState.update { it.copy(slides = list) }
        }
    }

    fun moveSlideDown(slideId: String) {
        val list = _uiState.value.slides.toMutableList()
        val idx = list.indexOfFirst { it.id == slideId }
        if (idx in 0 until list.lastIndex) {
            val item = list.removeAt(idx)
            list.add(idx + 1, item)
            _uiState.update { it.copy(slides = list) }
        }
    }

    fun deleteSlide(slideId: String) {
        val slides = _uiState.value.slides
        val target = slides.firstOrNull { it.id == slideId } ?: return
        if (target.isBuiltIn || slides.size <= 1) return
        val updated = slides.filterNot { it.id == slideId }
        val newActiveSize = updated.count { it.isEnabled }.coerceAtLeast(1)
        _uiState.update {
            it.copy(
                slides = updated,
                currentSlideIndex = it.currentSlideIndex.coerceIn(0, newActiveSize - 1),
            )
        }
    }

    fun openCaptionEditor(slide: MemorySlide) {
        _uiState.update { it.copy(editingSlide = slide) }
    }

    fun dismissCaptionEditor() {
        _uiState.update { it.copy(editingSlide = null) }
    }

    fun saveSlideEdits(slideId: String, title: String, caption: String, kenBurns: KenBurnsStyle) {
        val updated = _uiState.value.slides.map { slide ->
            if (slide.id == slideId) {
                slide.copy(
                    title = title.trim().ifEmpty { slide.title },
                    caption = caption.trim(),
                    kenBurns = kenBurns,
                )
            } else {
                slide
            }
        }
        _uiState.update { it.copy(slides = updated, editingSlide = null) }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
