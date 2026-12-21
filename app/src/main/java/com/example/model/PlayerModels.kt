package com.example.model

import android.net.Uri
import androidx.annotation.DrawableRes
import com.example.data.SongData

enum class KenBurnsStyle(val label: String) {
    ZOOM_IN("ซูมเข้าช้าๆ"),
    PAN_RIGHT("แพนซ้าย → ขวา"),
    PAN_LEFT("แพนขวา → ซ้าย"),
    ZOOM_OUT("ซูมออกนุ่มนวล"),
}

enum class TransitionEffect(val label: String) {
    CROSSFADE("ละลายนุ่มนวล"),
    GOLDEN_FADE("เฟดแสงทอง"),
    SLIDE("สไลด์ภาพ"),
}

enum class PhotoFilter(val label: String) {
    GOLDEN_HOUR("ทุ่งนาแสงทอง"),
    WARM_CINEMA("ภาพยนตร์อุ่น"),
    ORIGINAL("ต้นฉบับใส"),
    TWILIGHT("ราตรีคลาสสิก"),
}

enum class SlideIntervalMode(val label: String, val durationMs: Long?) {
    SYNC_SONG("ตามท่อนเพลง", null),
    FAST_5S("5 วินาที", 5_000L),
    MEDIUM_8S("8 วินาที", 8_000L),
    SLOW_12S("12 วินาที", 12_000L),
}

enum class AppTab(val label: String) {
    MV("มิวสิกวิดีโอ"),
    GALLERY("ภาพประกอบ"),
    LYRICS("เนื้อเพลง"),
}

sealed interface SlideImageSource {
    data class BundledDrawable(@DrawableRes val resId: Int) : SlideImageSource
    data class UserPickedUri(val uri: Uri) : SlideImageSource
}

data class MemorySlide(
    val id: String,
    val source: SlideImageSource,
    val title: String,
    val caption: String,
    val kenBurns: KenBurnsStyle = KenBurnsStyle.ZOOM_IN,
    val isEnabled: Boolean = true,
    val isBuiltIn: Boolean = false,
)

data class LyricLine(
    val timeMs: Long,
    val sectionTitle: String,
    val text: String,
    val isChorus: Boolean = false,
    val isInstrumental: Boolean = false,
    val suggestedSlideIndex: Int = 0,
)

data class SongChapter(
    val label: String,
    val startMs: Long,
    val intensity: Float,
)

data class PlayerUiState(
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 239_544L,
    val isLooping: Boolean = true,
    val isMuted: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val currentSlideIndex: Int = 0,
    val slides: List<MemorySlide> = emptyList(),
    val selectedTab: AppTab = AppTab.MV,
    val isFullscreen: Boolean = false,
    val showEffectsSheet: Boolean = false,
    val transitionEffect: TransitionEffect = TransitionEffect.CROSSFADE,
    val photoFilter: PhotoFilter = PhotoFilter.GOLDEN_HOUR,
    val intervalMode: SlideIntervalMode = SlideIntervalMode.SYNC_SONG,
    val showBokeh: Boolean = true,
    val showLyricsOverlay: Boolean = true,
    val fillCrop: Boolean = true,
    val statusMessage: String? = null,
    val editingSlide: MemorySlide? = null,
) {
    val activeSlides: List<MemorySlide>
        get() = slides.filter { it.isEnabled }.ifEmpty { slides }

    val currentSlide: MemorySlide?
        get() = activeSlides.getOrNull(currentSlideIndex.coerceIn(0, (activeSlides.size - 1).coerceAtLeast(0)))

    val currentLyricIndex: Int
        get() {
            val idx = SongData.lyrics.indexOfLast { it.timeMs <= currentPositionMs }
            return idx.coerceAtLeast(0)
        }

    val currentLyric: LyricLine
        get() = SongData.lyrics[currentLyricIndex]

    val currentChapter: SongChapter
        get() = SongData.chapters.lastOrNull { it.startMs <= currentPositionMs } ?: SongData.chapters.first()
}
