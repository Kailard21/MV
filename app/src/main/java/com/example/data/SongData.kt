package com.example.data

import com.example.R
import com.example.model.KenBurnsStyle
import com.example.model.LyricLine
import com.example.model.MemorySlide
import com.example.model.SlideImageSource
import com.example.model.SongChapter

object SongData {
    const val TOTAL_DURATION_MS = 239_544L

    fun initialSlides(): List<MemorySlide> = listOf(
        MemorySlide(
            id = "slide_sunset_trio",
            source = SlideImageSource.BundledDrawable(R.drawable.photo_sunset_trio),
            title = "ทุ่งนาแสงทองยามเย็น",
            caption = "ภาพแห่งความทรงจำ เคียงคู่ท่ามกลางแสงตะวันลับขอบฟ้า",
            kenBurns = KenBurnsStyle.ZOOM_IN,
            isEnabled = true,
            isBuiltIn = true,
        ),
        MemorySlide(
            id = "slide_waterfall",
            source = SlideImageSource.BundledDrawable(R.drawable.photo_waterfall),
            title = "สายน้ำเหนือเมืองกาสี",
            caption = "รถแล่นผ่านสะพานใจคิดฮอด แวะพักรับลมเย็นข้างสายน้ำ",
            kenBurns = KenBurnsStyle.PAN_RIGHT,
            isEnabled = true,
            isBuiltIn = true,
        ),
        MemorySlide(
            id = "slide_blue_smile",
            source = SlideImageSource.BundledDrawable(R.drawable.photo_blue_smile),
            title = "รอยยิ้มสีฟ้าสดใส",
            caption = "เห็นน้องเรื่อย อิดเมื่อยอ้ายก็หาย มีความสุขทุกครั้งที่พบเจอ",
            kenBurns = KenBurnsStyle.ZOOM_IN,
            isEnabled = true,
            isBuiltIn = true,
        ),
        MemorySlide(
            id = "slide_cream_portrait",
            source = SlideImageSource.BundledDrawable(R.drawable.photo_cream_portrait),
            title = "ความงามละมุนใจ",
            caption = "กินข้าวอิ่ม แล้วเห็นรอยยิ้มส่งนำ ให้ความฮักฝังใจไม่เคยลืม",
            kenBurns = KenBurnsStyle.PAN_LEFT,
            isEnabled = true,
            isBuiltIn = true,
        ),
    )

    val chapters: List<SongChapter> = listOf(
        SongChapter(label = "อินโทร", startMs = 0L, intensity = 0.65f),
        SongChapter(label = "ท่อน 1", startMs = 29_500L, intensity = 0.72f),
        SongChapter(label = "ฮุค 1", startMs = 64_000L, intensity = 0.96f),
        SongChapter(label = "ตำนานขุนลู", startMs = 82_500L, intensity = 0.85f),
        SongChapter(label = "โซโล่", startMs = 126_000L, intensity = 1.0f),
        SongChapter(label = "ฮุคท้าย", startMs = 156_500L, intensity = 0.98f),
        SongChapter(label = "เอาท์โทร", startMs = 218_000L, intensity = 0.60f),
    )

    val lyrics: List<LyricLine> = listOf(
        // Intro
        LyricLine(
            timeMs = 0L,
            sectionTitle = "อินโทร",
            text = "♪ ดนตรีเปิดตัว • โชเฟอร์สายเหนือ (Remix) ♪",
            isInstrumental = true,
            suggestedSlideIndex = 0,
        ),
        LyricLine(
            timeMs = 11_000L,
            sectionTitle = "อินโทร",
            text = "♪ เสียงแตรและกีตาร์จังหวะสนุกแห่งเส้นทางสายเหนือ ♪",
            isInstrumental = true,
            suggestedSlideIndex = 1,
        ),
        // Verse 1
        LyricLine(
            timeMs = 29_500L,
            sectionTitle = "ท่อนที่ 1",
            text = "รถแล่นผ่าน สะพานใจคิดฮอด",
            suggestedSlideIndex = 1,
        ),
        LyricLine(
            timeMs = 34_000L,
            sectionTitle = "ท่อนที่ 1",
            text = "เฮาเคยจอด ลงกินข้าวกินน้ำ",
            suggestedSlideIndex = 1,
        ),
        LyricLine(
            timeMs = 38_000L,
            sectionTitle = "ท่อนที่ 1",
            text = "พบคนดี สาวเมืองกาสีคนงาม",
            suggestedSlideIndex = 2,
        ),
        LyricLine(
            timeMs = 42_500L,
            sectionTitle = "ท่อนที่ 1",
            text = "น้องเคยถาม เชิญแวะอยู่ประจำ",
            suggestedSlideIndex = 2,
        ),
        // Verse 2
        LyricLine(
            timeMs = 46_800L,
            sectionTitle = "ท่อนที่ 2",
            text = "เห็นน้องเรื่อย อิดเมื่อยอ้ายก็หาย",
            suggestedSlideIndex = 3,
        ),
        LyricLine(
            timeMs = 51_000L,
            sectionTitle = "ท่อนที่ 2",
            text = "อ้ายมั่นหมาย อยากเห็นหน้างามขำ",
            suggestedSlideIndex = 3,
        ),
        LyricLine(
            timeMs = 55_300L,
            sectionTitle = "ท่อนที่ 2",
            text = "กินข้าวอิ่ม แล้วเห็นรอยยิ้มส่งนำ",
            suggestedSlideIndex = 0,
        ),
        LyricLine(
            timeMs = 59_500L,
            sectionTitle = "ท่อนที่ 2",
            text = "เหมือนหมากต่ำ ให้ความฮักฝังใจ",
            suggestedSlideIndex = 0,
        ),
        // Chorus 1
        LyricLine(
            timeMs = 64_500L,
            sectionTitle = "ท่อนฮุค",
            text = "ฮักหนักละเด้อเฮา โชเฟอร์สายเหนือ",
            isChorus = true,
            suggestedSlideIndex = 0,
        ),
        LyricLine(
            timeMs = 69_000L,
            sectionTitle = "ท่อนฮุค",
            text = "กลับคืนเมือ อยากจะมาอีกไหม",
            isChorus = true,
            suggestedSlideIndex = 1,
        ),
        LyricLine(
            timeMs = 73_300L,
            sectionTitle = "ท่อนฮุค",
            text = "น้องเตือนห้าม ยามขับรถออกไป",
            isChorus = true,
            suggestedSlideIndex = 2,
        ),
        LyricLine(
            timeMs = 77_600L,
            sectionTitle = "ท่อนฮุค",
            text = "อย่าหลับใน ใจละเมอเพ้อตัว",
            isChorus = true,
            suggestedSlideIndex = 3,
        ),
        // Verse 3 - Legend of Thao Khun Lu & Nang Ua
        LyricLine(
            timeMs = 83_000L,
            sectionTitle = "ตำนานขุนลู",
            text = "ฮักกันน้อ อย่าให้ทรมาน",
            suggestedSlideIndex = 0,
        ),
        LyricLine(
            timeMs = 87_500L,
            sectionTitle = "ตำนานขุนลู",
            text = "อย่าเป็นเหมือน นิทานท้าวขุนลูนางอั้ว",
            suggestedSlideIndex = 0,
        ),
        LyricLine(
            timeMs = 92_000L,
            sectionTitle = "ตำนานขุนลู",
            text = "เล่ากันมา ว่าแม่เห็นแก่ตัว",
            suggestedSlideIndex = 1,
        ),
        LyricLine(
            timeMs = 96_300L,
            sectionTitle = "ตำนานขุนลู",
            text = "กั้นกลางนางอั้ว จนผูกคอตาย",
            suggestedSlideIndex = 1,
        ),
        LyricLine(
            timeMs = 100_500L,
            sectionTitle = "ตำนานขุนลู",
            text = "ท้าวขุนลู อยู่บ่มีความหมาย",
            suggestedSlideIndex = 2,
        ),
        LyricLine(
            timeMs = 104_500L,
            sectionTitle = "ตำนานขุนลู",
            text = "สุดท้ายก็ตาย ตามคู่ฮักคู่กรรม",
            suggestedSlideIndex = 3,
        ),
        // Bridge 1
        LyricLine(
            timeMs = 108_500L,
            sectionTitle = "ท่อนเชื่อม",
            text = "ย้านน้องนาง ตั๋วอ้ายยากจน",
            suggestedSlideIndex = 1,
        ),
        LyricLine(
            timeMs = 112_800L,
            sectionTitle = "ท่อนเชื่อม",
            text = "ย้านบ่สน คนขับรถต้อยต่ำ",
            suggestedSlideIndex = 1,
        ),
        LyricLine(
            timeMs = 117_000L,
            sectionTitle = "ท่อนเชื่อม",
            text = "อ้ายทำงาน แล่นรถโดยสารหน้าดำ",
            suggestedSlideIndex = 0,
        ),
        LyricLine(
            timeMs = 121_200L,
            sectionTitle = "ท่อนเชื่อม",
            text = "อย่าให้ซ้ำ เหมือนความฮักท้าวขุนลู",
            suggestedSlideIndex = 0,
        ),
        // Instrumental Solo
        LyricLine(
            timeMs = 126_500L,
            sectionTitle = "โซโล่กีตาร์",
            text = "♪ โซโล่กีตาร์ & เครื่องเป่ารีมิกซ์สุดมันส์ ♪",
            isInstrumental = true,
            suggestedSlideIndex = 2,
        ),
        LyricLine(
            timeMs = 141_500L,
            sectionTitle = "โซโล่กีตาร์",
            text = "♪ จังหวะดนตรีส่งท้ายก่อนเข้าสู่ท่อนฮุค ♪",
            isInstrumental = true,
            suggestedSlideIndex = 3,
        ),
        // Chorus 2
        LyricLine(
            timeMs = 157_000L,
            sectionTitle = "ท่อนฮุคซ้ำ",
            text = "ฮักหนักละเด้อเฮา โชเฟอร์สายเหนือ",
            isChorus = true,
            suggestedSlideIndex = 0,
        ),
        LyricLine(
            timeMs = 161_500L,
            sectionTitle = "ท่อนฮุคซ้ำ",
            text = "กลับคืนเมือ อยากจะมาอีกไหม",
            isChorus = true,
            suggestedSlideIndex = 2,
        ),
        LyricLine(
            timeMs = 165_800L,
            sectionTitle = "ท่อนฮุคซ้ำ",
            text = "น้องเตือนห้าม ยามขับรถออกไป",
            isChorus = true,
            suggestedSlideIndex = 3,
        ),
        LyricLine(
            timeMs = 170_000L,
            sectionTitle = "ท่อนฮุคซ้ำ",
            text = "อย่าหลับใน ใจละเมอเพ้อตัว",
            isChorus = true,
            suggestedSlideIndex = 1,
        ),
        // Verse 3 Repeat
        LyricLine(
            timeMs = 175_200L,
            sectionTitle = "ตำนานขุนลู",
            text = "ฮักกันน้อ อย่าให้ทรมาน",
            suggestedSlideIndex = 0,
        ),
        LyricLine(
            timeMs = 179_500L,
            sectionTitle = "ตำนานขุนลู",
            text = "อย่าเป็นเหมือน นิทานท้าวขุนลูนางอั้ว",
            suggestedSlideIndex = 0,
        ),
        LyricLine(
            timeMs = 183_800L,
            sectionTitle = "ตำนานขุนลู",
            text = "เล่ากันมา ว่าแม่เห็นแก่ตัว",
            suggestedSlideIndex = 2,
        ),
        LyricLine(
            timeMs = 188_000L,
            sectionTitle = "ตำนานขุนลู",
            text = "กั้นกลางนางอั้ว จนผูกคอตาย",
            suggestedSlideIndex = 3,
        ),
        LyricLine(
            timeMs = 192_200L,
            sectionTitle = "ตำนานขุนลู",
            text = "ท้าวขุนลู อยู่บ่มีความหมาย",
            suggestedSlideIndex = 1,
        ),
        LyricLine(
            timeMs = 196_300L,
            sectionTitle = "ตำนานขุนลู",
            text = "สุดท้ายก็ตาย ตามคู่ฮักคู่กรรม",
            suggestedSlideIndex = 0,
        ),
        // Final Bridge
        LyricLine(
            timeMs = 200_500L,
            sectionTitle = "ท่อนท้าย",
            text = "ย้านน้องนาง ตั๋วอ้ายยากจน",
            suggestedSlideIndex = 1,
        ),
        LyricLine(
            timeMs = 204_800L,
            sectionTitle = "ท่อนท้าย",
            text = "ย้านบ่สน คนขับรถต้อยต่ำ",
            suggestedSlideIndex = 2,
        ),
        LyricLine(
            timeMs = 209_000L,
            sectionTitle = "ท่อนท้าย",
            text = "อ้ายทำงาน แล่นรถโดยสารหน้าดำ",
            suggestedSlideIndex = 3,
        ),
        LyricLine(
            timeMs = 213_200L,
            sectionTitle = "ท่อนท้าย",
            text = "อย่าให้ซ้ำ เหมือนความฮักท้าวขุนลู",
            suggestedSlideIndex = 0,
        ),
        // Outro
        LyricLine(
            timeMs = 218_500L,
            sectionTitle = "เอาท์โทร",
            text = "♪ ดนตรีส่งท้ายแห่งความทรงจำทุ่งนาแสงทอง ♪",
            isInstrumental = true,
            suggestedSlideIndex = 0,
        ),
    )
}
