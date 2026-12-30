package io.legado.app.ui.book.audio

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioPlayLayoutContractTest {

    @Test
    fun subtitleRemainsAnchoredWhenLyricViewIsGone() {
        val layout = File("src/main/res/layout/activity_audio_play.xml").readText()
        val subtitle = layout.substringAfter("android:id=\"@+id/tv_sub_title\"")
            .substringBefore("<TextView")

        // 歌词区与封面同处固定高度的播放器分页，字幕锚定分页而非 LyricViewX，
        // 即使 LyricViewX 为 GONE，字幕位置也不会跳动。
        assertTrue(
            "The subtitle must stay below the player pager when LyricViewX is GONE",
            subtitle.contains("app:layout_constraintTop_toBottomOf=\"@+id/player_pager\""),
        )
        assertTrue(
            "The subtitle must remain above the chapter index",
            subtitle.contains("app:layout_constraintBottom_toTopOf=\"@+id/tv_chapter_index\""),
        )
        val coverPage = File("src/main/res/layout/view_audio_cover_page.xml").readText()
        assertTrue(
            "The lyric area must stay below the cover inside the pager",
            coverPage.contains("app:layout_constraintTop_toBottomOf=\"@+id/iv_cover\""),
        )
    }

    @Test
    fun cachedLyricIsPreappliedBeforeEntryGeometryAndTransitionsRemainAnimated() {
        val activity = File("src/main/java/io/legado/app/ui/book/audio/AudioPlayActivity.kt")
            .readText()
        val observer = activity.substringAfter("viewModel.titleData.observe(this)")
            .substringBefore("viewModel.coverData.observe(this)")
        val preapply = observer.indexOf("preapplyCachedLyric(lyric)")
        val upLyric = observer.indexOf("upLyric(lyric)")
        assertTrue("cached lyric must be preapplied before upLyric", preapply >= 0)
        assertTrue("cached lyric must be preapplied before upLyric", upLyric > preapply)
        assertTrue(
            "current-audio cached lyric must be preapplied during page init",
            activity.contains("preapplyCachedLyric(currentAudioLyric())"),
        )

        val quality = File("src/main/java/io/legado/app/ui/book/audio/quality/QualityUi.kt")
            .readText()
        val applyQualityMode = quality.substringAfter("fun applyQualityMode")
            .substringBefore("fun isQuality")
        val syncInApply = applyQualityMode.indexOf("syncSubtitlePresenceFromPager()")
        val setStateCall = applyQualityMode.indexOf("setState(target)")
        assertTrue(
            "quality mode must sync pager subtitle presence before setState",
            syncInApply >= 0 && setStateCall > syncInApply,
        )

        val setState = quality.substringAfter("private fun setState(")
            .substringBefore("private fun rootWidth")
        val syncInState = setState.indexOf("syncSubtitlePresenceFromPager()")
        val setQualityFlag = setState.indexOf("quality = target")
        assertTrue(
            "setState must sync pager subtitle presence before geometry",
            syncInState >= 0 && setQualityFlag > syncInState,
        )

        val setSubtitleLines = quality.substringAfter("fun setSubtitleLines")
            .substringBefore("private fun animateSubtitleTextChange")
        assertTrue(
            "real subtitle presence changes must keep the cover transition animation",
            setSubtitleLines.contains("animateCoverForSubtitleChange()"),
        )
    }
}
