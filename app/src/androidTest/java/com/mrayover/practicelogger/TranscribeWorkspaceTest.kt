package com.mrayover.practicelogger

import android.Manifest
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TranscribeWorkspaceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val app get() = compose.activity.application
    private val db get() = BlockDatabase.appInstance(app)
    private val models get() = ViewModelProvider(compose.activity)
    private val recorder get() = models["transcribe-personal-recorder", RecordingViewModel::class.java]
    private val click get() = models["transcribe-metronome", ToolsViewModel::class.java]
    private val audio get() = models["transcribe-reference-player", LibraryAudioViewModel::class.java]
    private fun tag(name: String) = compose.onNodeWithTag(name).scrollIfNeeded()
    private fun waitFor(check: () -> Boolean) = compose.waitUntil(15_000, check)

    @Test fun referenceClickRecordingReviewAndHistoryKeepIndependentState() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        device.executeShellCommand("pm grant ${app.packageName} ${Manifest.permission.RECORD_AUDIO}")
        val bytes = wave()
        val asset = runBlocking {
            val images = models[ImageReferenceViewModel::class.java]
            images.library.import("Workspace phrase.wav", "audio/wav") { bytes.inputStream() }.also {
                MasterAudioMarkerRepository(db).save(it.id, null, 500, 3500, "Saved phrase", "Keep this cue")
            }
        }
        val placements = runBlocking { db.sessions().readAll() }
        openHomePractice(compose)
        compose.onNodeWithText("Transcribe").performClick()
        compose.runOnIdle { models[TranscribeViewModel::class.java].selectAudio(asset.id) }
        waitFor { audio.controller.state.value.let { it.mediaId == asset.id && !it.preparing && it.durationMs > 0 } && recorder.ready }
        compose.runOnIdle {
            audio.controller.range(500, 3500)
            audio.controller.speed(75)
            audio.controller.seek(1000)
            audio.controller.repeatRange(true)
        }
        tag("audio-play").performClick()
        waitFor { audio.controller.state.value.playing }
        tag("transcribe-click").performClick()
        waitFor { click.clicking && click.metronomeFramesWritten() > 0 }
        assertTrue(audio.controller.state.value.playing)
        tag("transcribe-record-start").performClick()
        waitFor { recorder.recording && recorder.elapsedMs >= 1200 }
        assertTrue(click.clicking)
        assertTrue(audio.controller.state.value.playing)
        tag("transcribe-record-stop").performClick()
        waitFor { recorder.reviewTake != null && !recorder.busy }
        compose.onNodeWithTag("audio-waveform").assertDoesNotExist()
        assertTrue(click.clicking)
        assertTrue(audio.controller.state.value.playing)
        tag("review-preview").performClick()
        waitFor { recorder.playingId != null }
        assertFalse(audio.controller.state.value.playing)
        assertTrue(click.clicking)
        val paused = audio.controller.state.value
        assertEquals(75, paused.speedPercent)
        assertEquals(500L, paused.aMs)
        assertEquals(3500L, paused.bMs)
        assertTrue(paused.repeatRange)
        tag("review-save").performClick()
        waitFor { recorder.reviewTake == null && !recorder.busy }
        val links = runBlocking { db.transcribeRecordings().observeAll().first() }
        assertEquals(1, links.size)
        assertEquals(0L, runBlocking { db.transcribeActivities().find(links.single().activityId)!!.activeMs })
        assertEquals(paused.positionMs, audio.controller.state.value.positionMs)
        tag("transcribe-latest-take").assertIsEnabled().performClick()
        waitFor { recorder.playingId == links.single().takeId }
        assertTrue(click.clicking)
        tag("transcribe-latest-take").performClick()
        compose.activityRule.scenario.recreate()
        waitFor { audio.controller.state.value.mediaId == asset.id && !audio.controller.state.value.preparing }
        assertEquals(75, audio.controller.state.value.speedPercent)
        assertEquals(500L, audio.controller.state.value.aMs)
        assertEquals(3500L, audio.controller.state.value.bMs)
        tag("transcribe-markers").performClick()
        compose.onNodeWithText("Saved phrase", substring = true).scrollIfNeeded().assertIsDisplayed()
        assertEquals(placements, runBlocking { db.sessions().readAll() })
        assertArrayEquals(bytes, File(app.filesDir, "media-library/${asset.fileName}").readBytes())
        val folder = File(compose.activity.getExternalFilesDir(null), "transcribe-workspace").apply { mkdirs() }
        device.takeScreenshot(File(folder, "workspace.png"))
        tag("audio-close").performClick()
        val session = runBlocking {
            val block = BlockRepository(db).save(null, BlockDraft("Compact recording", "Play a phrase"))
            val takeId = java.util.UUID.randomUUID().toString()
            File(app.filesDir, "recordings/$takeId.wav").writeBytes(bytes)
            db.takes().insert(BlockTake(takeId, block, System.currentTimeMillis(), durationMs = 8000, fileName = "$takeId.wav"))
            SessionRepository(db).let { it.addBlock(block); it.start() }
        }
        compose.runOnIdle { models[PracticeViewModel::class.java].openSession(session) }
        prepReadyBlock(compose)
        val blockRecorder = models[RecordingViewModel::class.java]
        waitFor { blockRecorder.ready }
        compose.onNodeWithTag("practice-free-waveform").assertDoesNotExist()
        tag("practice-free-record").performClick()
        waitFor { blockRecorder.recording && blockRecorder.elapsedMs >= 1200 }
        compose.onAllNodesWithTag("practice-recording-stop").assertCountEquals(1)
        compose.onNodeWithTag("practice-free-waveform").assertDoesNotExist()
        tag("practice-recording-stop").performClick()
        waitFor { blockRecorder.reviewTake != null && !blockRecorder.busy }
        compose.onNodeWithTag("practice-review-waveform").assertDoesNotExist()
        tag("review-save").performClick()
        waitFor { blockRecorder.reviewTake == null && !blockRecorder.busy }
    }

    private fun wave(): ByteArray {
        val frames = 44100 * 8
        return ByteBuffer.allocate(44 + frames * 2).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray()); putInt(36 + frames * 2); put("WAVEfmt ".toByteArray())
            putInt(16); putShort(1); putShort(1); putInt(44100); putInt(88200); putShort(2); putShort(16)
            put("data".toByteArray()); putInt(frames * 2)
            repeat(frames) { putShort(if (it % 100 < 50) 6000 else -6000) }
        }.array()
    }
}
