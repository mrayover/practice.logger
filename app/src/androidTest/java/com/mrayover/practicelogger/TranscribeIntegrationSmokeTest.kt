package com.mrayover.practicelogger

import android.Manifest
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TranscribeIntegrationSmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val models get() = ViewModelProvider(compose.activity)
    private val app get() = compose.activity.application
    private val db get() = BlockDatabase.appInstance(app)
    private fun tag(name: String) = compose.onNodeWithTag(name).scrollIfNeeded()
    private fun waitFor(check: () -> Boolean) = compose.waitUntil(15000, check)
    @Test fun boundedWorkspaceSmoke() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        device.executeShellCommand("pm grant ${app.packageName} ${Manifest.permission.RECORD_AUDIO}")
        val asset = runBlocking {
            models[ImageReferenceViewModel::class.java].library.import("Smoke phrase.wav", "audio/wav") { wave().inputStream() }
        }
        val sections = runBlocking { listOf(
            MasterAudioMarkerRepository(db).save(asset.id, null, 500, 2500, "First phrase", ""),
            MasterAudioMarkerRepository(db).save(asset.id, null, 2500, 4500, "Second phrase", "")) }
        openHomePractice(compose)
        compose.onNodeWithText("Transcribe").performClick()
        val timer = models[TranscribeViewModel::class.java]
        val audio = models["transcribe-reference-player", LibraryAudioViewModel::class.java]
        val chords = models["transcribe-chord-documents", ChordDocumentViewModel::class.java]
        val recorder = models["transcribe-personal-recorder", RecordingViewModel::class.java]
        compose.runOnIdle { timer.selectAudio(asset.id) }
        waitFor { audio.controller.state.value.durationMs > 0 && chords.document != null && recorder.ready }
        compose.onNodeWithTag("piano-keyboard").assertIsDisplayed()
        compose.onNodeWithContentDescription("Previous octave").performClick()
        compose.onNodeWithTag("piano-register").assertTextContains("C3", substring = true)
        tag("chord-add").performClick()
        compose.onNodeWithText("Add Chord").performClick()
        compose.onNodeWithTag("chord-symbol").performTextInput("F#m7b5")
        compose.onNodeWithText("Save", useUnmergedTree = true).performClick()
        tag("chord-add").performClick(); compose.onNodeWithText("Next Measure").performClick()
        tag("section-notes").performTextInput("Scratch idea")
        compose.activityRule.scenario.onActivity { activity ->
            (activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager)
                .hideSoftInputFromWindow(activity.window.decorView.windowToken, 0)
        }
        compose.runOnIdle { audio.selectSection(sections[0].id); audio.controller.range(500, 2500) }
        waitFor { chords.document?.sectionKey == sections[0].id }
        compose.runOnIdle { chords.edit(chords.document!!.copy(notes = "First notes", numerator = 7, denominator = 8)) }
        compose.runOnIdle { audio.selectSection(sections[1].id); audio.controller.range(2500, 4500) }
        waitFor { chords.document?.sectionKey == sections[1].id }
        assertEquals("", chords.document!!.notes)
        compose.runOnIdle { chords.edit(chords.document!!.copy(notes = "Second notes")); audio.selectSection(sections[0].id); audio.controller.range(700, 2200); audio.controller.speed(75); audio.controller.repeatRange(true) }
        waitFor { chords.document?.sectionKey == sections[0].id }
        assertEquals("First notes", chords.document!!.notes)
        assertEquals(7, chords.document!!.numerator)
        compose.onNodeWithTag("piano-keyboard").assertIsDisplayed()
        tag("transcribe-record-start").performClick()
        waitFor { recorder.recording && recorder.elapsedMs >= 1000 }
        tag("transcribe-record-stop").performClick()
        waitFor { recorder.reviewTake != null && !recorder.busy }
        val snapshot = JSONObject(recorder.reviewTranscribeContext!!)
        assertEquals(700L, snapshot.getLong("aMs")); assertEquals(sections[0].id, snapshot.getString("sectionId"))
        tag("review-save").performClick()
        waitFor { recorder.reviewTake == null && !recorder.busy }
        val saved = runBlocking { db.chordDocuments().contexts().first().single() }
        assertEquals(2200L, JSONObject(saved.snapshot).getLong("bMs"))
        compose.runOnIdle { timer.stop() }
        waitFor { !timer.hasActivity && !timer.busy }
        compose.runOnIdle { timer.configure("TIMED", 1); timer.start() }
        waitFor { timer.running && timer.elapsedMs > 300 }
        compose.runOnIdle { timer.pause() }
        waitFor { !timer.running && !timer.busy }
        assertEquals("TIMED", timer.timingMode)
        compose.runOnIdle { timer.stop() }
        waitFor { !timer.hasActivity && !timer.busy }
        compose.runOnIdle { timer.configure("FREE", 5); timer.start() }
        waitFor { timer.running && timer.elapsedMs > 300 }
        compose.runOnIdle { timer.stop() }
        waitFor { !timer.hasActivity && !timer.busy }
        val folder = File(compose.activity.getExternalFilesDir(null), "transcribe-workspace").apply { mkdirs() }
        device.takeScreenshot(File(folder, "integration.png"))
        tag("audio-close").performClick()
        val session = runBlocking {
            val block = BlockRepository(db).save(null, BlockDraft("Transcribe Block", "Listen", blockType = "TRANSCRIBE", timingMode = "FREE"))
            db.blockMedia().save(BlockMediaLink(block, "AUDIO", asset.id))
            SessionRepository(db).startBlock(block)
        }
        val practice = models[PracticeViewModel::class.java]
        compose.runOnIdle { practice.openSession(session) }
        prepReadyBlock(compose)
        waitFor { audio.controller.state.value.mediaId == asset.id }
        compose.onNodeWithTag("piano-keyboard").assertIsDisplayed()
        compose.runOnIdle { practice.resume() }
        waitFor { practice.running }
        compose.runOnIdle { practice.pause() }
        val rows = runBlocking { db.sessions().find(session)!!.current!! }
        assertEquals("FREE", rows.timingMode)
        assertEquals("TRANSCRIBE", rows.blockType)
    }
    private fun wave(): ByteArray {
        val frames = 44100 * 6
        return ByteBuffer.allocate(44 + frames * 2).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray()); putInt(36 + frames * 2); put("WAVEfmt ".toByteArray()); putInt(16)
            putShort(1); putShort(1); putInt(44100); putInt(88200); putShort(2); putShort(16)
            put("data".toByteArray()); putInt(frames * 2); repeat(frames) { putShort(if (it % 100 < 50) 6000 else -6000) }
        }.array()
    }
}
