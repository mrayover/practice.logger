package com.mrayover.practicelogger

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File

class PdfFocusWorkflowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val app get() = compose.activity.application
    private val db get() = BlockDatabase.appInstance(app)
    private val images get() = ViewModelProvider(compose.activity)[ImageReferenceViewModel::class.java]
    private val practice get() = ViewModelProvider(compose.activity)[PracticeViewModel::class.java]

    @Test fun libraryAndPracticeKeepMarkingsViewAndSessionOwnership() {
        try {
        val document = PdfDocument()
        val bytes = try {
            for (n in 1..2) {
                val page = document.startPage(PdfDocument.PageInfo.Builder(300, 400, n).create())
                page.canvas.drawColor(if (n == 1) Color.WHITE else Color.LTGRAY)
                document.finishPage(page)
            }
            ByteArrayOutputStream().also(document::writeTo).toByteArray()
        } finally { document.close() }
        val asset = runBlocking { images.library.import("Focus score.pdf", "application/pdf") { bytes.inputStream() } }
        fun libraryShapes() = runBlocking { db.visualOverlays().read(asset.id) }
        clickText("Library")
        openLibraryPdf(asset.id)
        focus()
        clickIcon("Next page")
        compose.onNodeWithText("2/2").assertIsDisplayed()
        clickIcon("Annotate PDF")
        shown(hasTestTag("overlay-tool-HIGHLIGHT"))
        compose.onNodeWithTag("overlay-tool-HIGHLIGHT").assertIsDisplayed().performClick()
        compose.overlayAction("Place Highlight in the center")
        compose.waitUntil(15_000) { libraryShapes().size == 1 }
        val added = libraryShapes().single()
        compose.overlayAction("Shrink marking")
        compose.waitUntil(15_000) { libraryShapes().single().left > added.left }
        clickIcon("View PDF")
        compose.onNodeWithTag("overlay-tool-HIGHLIGHT").assertDoesNotExist()
        compose.onNodeWithTag("reference-viewer").performTouchInput {
            pinch(Offset(width * .4f, height * .5f), Offset(width * .6f, height * .5f),
                Offset(width * .15f, height * .5f), Offset(width * .85f, height * .5f), 500)
        }
        val zoom = compose.onNodeWithTag("reference-viewer").fetchSemanticsNode().config[
            androidx.compose.ui.semantics.SemanticsProperties.ContentDescription].single()
        clickIcon("Exit PDF Focus Mode")
        compose.onNodeWithTag("reference-viewer").assertContentDescriptionEquals(zoom)
        focus()
        compose.onNodeWithTag("reference-viewer").assertContentDescriptionEquals(zoom)
        screenshot("pdf-library-focus")
        compose.runOnIdle { compose.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        compose.waitUntil(15_000) { compose.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE }
        shown(hasTestTag("pdf-focus"))
        assertEquals(1, libraryShapes().single().page)
        screenshot("pdf-library-landscape")
        clickIcon("Exit PDF Focus Mode")
        clickText("Back to Library")
        compose.runOnIdle { compose.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
        compose.waitUntil(15_000) { compose.activity.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT }
        openLibraryPdf(asset.id)
        focus()
        assertEquals(added.id, libraryShapes().single().id)
        clickIcon("Exit PDF Focus Mode")
        clickText("Back to Library")
        clickText("Back")

        val session = runBlocking {
            val block = BlockRepository(db).save(null, BlockDraft("Focus practice", "Read the score"))
            images.associations.link(block, MediaRole.VISUAL, asset.id)
            val repo = SessionRepository(db)
            repo.addBlocks(listOf(block))
            repo.start()
        }
        val vm = practice
        compose.runOnIdle { vm.openSession(session) }
        clickText("Start Block")
        compose.onNodeWithTag("practice-reference-toggle").performClick()
        focus()
        clickIcon("Start click")
        compose.waitUntil(10_000) { vm.clicking }
        clickIcon("Expand metronome")
        compose.onNodeWithTag("metronome-panel-bpm").performTextReplacement("84")
        clickText("Apply BPM")
        compose.waitUntil(10_000) { vm.workingBpm == 84 }
        clickIcon("Collapse metronome")
        assertTrue(vm.clicking)
        clickIcon("Annotate PDF")
        compose.onNodeWithTag("overlay-tool-COVER").performClick()
        compose.overlayAction("Place Cover in the center")
        val placement = runBlocking { db.sessions().find(session)!!.current!! }
        compose.waitUntil(15_000) { runBlocking { db.overlays().read(placement.sourceBlockId, "library:${asset.id}").size == 1 } }
        assertTrue(vm.clicking)
        // Force the existing timer's next foreground checkpoint to cross zero while editing.
        runBlocking { SessionRepository(db).checkpoint(session, placement.configuredMs - placement.activeMs - 250, placement.id) }
        compose.waitUntil(15_000) { !vm.running }
        compose.onNodeWithTag("pdf-focus").assertIsDisplayed()
        assertEquals(1, runBlocking { db.overlays().read(placement.sourceBlockId, "library:${asset.id}").size })
        assertEquals(1, libraryShapes().size)
        screenshot("pdf-practice-expired-annotation")
        clickIcon("View PDF")
        clickIcon("Exit PDF Focus Mode")
        assertTrue(vm.clicking)
        clickText("Continue")
        compose.waitUntil(10_000) { vm.running }
        focus()
        clickIcon("Stop click")
        compose.waitUntil(10_000) { !vm.clicking }
        clickIcon("Exit PDF Focus Mode")
        assertTrue(runBlocking { db.sessions().find(session)!!.current!!.activeMs } >= placement.configuredMs)
        assertTrue(File(app.filesDir, "media-library/${asset.fileName}").readBytes().contentEquals(bytes))
        } catch (failure: Throwable) {
            screenshot("pdf-focus-failure")
            compose.onRoot(useUnmergedTree = true).printToLog("PDF_FOCUS_TREE")
            throw failure
        }
    }

    private fun openLibraryPdf(id: String) {
        val media = ViewModelProvider(compose.activity)[MediaLibraryViewModel::class.java]
        compose.waitUntil(15_000) { media.assets.value.any { it.id == id } }
        shown(hasTestTag("media-library-list"))
        compose.onNodeWithTag("media-library-list").performScrollToNode(hasTestTag("media-open-$id"))
        compose.onNodeWithTag("media-open-$id").assertIsDisplayed().performClick()
    }
    private fun focus() { clickIcon("Open PDF Focus Mode"); shown(hasTestTag("reference-viewer")) }
    private fun shown(matcher: SemanticsMatcher) = compose.waitUntil(15_000) {
        compose.onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
    }
    private fun clickIcon(label: String) { shown(hasContentDescription(label) and isEnabled()); compose.onNodeWithContentDescription(label).assertIsDisplayed().performClick() }
    private fun clickText(label: String) { shown(hasText(label)); compose.onNodeWithText(label).scrollIfNeeded().performClick() }
    private fun screenshot(name: String) {
        val folder = File(app.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
        UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).takeScreenshot(File(folder, "$name.png"))
    }
}
