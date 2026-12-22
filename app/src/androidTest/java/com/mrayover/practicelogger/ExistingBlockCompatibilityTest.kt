package com.mrayover.practicelogger

import android.graphics.pdf.PdfDocument
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File

class ExistingBlockCompatibilityTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val app get() = compose.activity.application
    private val db get() = BlockDatabase.appInstance(app)
    private val images get() = ViewModelProvider(compose.activity)[ImageReferenceViewModel::class.java]
    private val practice get() = ViewModelProvider(compose.activity)[PracticeViewModel::class.java]

    @Test fun legacyAndLibraryPdfsRemainAvailableInExistingResumedAndNewPlacements() {
        val bitmap = Bitmap.createBitmap(300, 400, Bitmap.Config.ARGB_8888)
        val imageBytes = try {
            ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        } finally { bitmap.recycle() }
        val imageBlock = runBlocking { BlockRepository(db).save(null, BlockDraft("Existing image score", "Read the saved score")) }
        val imageReference = runBlocking { images.repository.import(imageBlock) { imageBytes.inputStream() } }
        val imageSession = runBlocking { SessionRepository(db).startBlock(imageBlock) }
        val imagePlacement = runBlocking { db.sessions().find(imageSession)!!.current!! }
        runBlocking { SessionRepository(db).checkpoint(imageSession, 1234, imagePlacement.id) }
        openPdf(imageSession, "Resume Block", pdf = false)
        compose.onNodeWithContentDescription("Next page").assertDoesNotExist()
        clickIcon("Annotate image")
        compose.onNodeWithTag("overlay-tool-COVER").performClick()
        compose.overlayAction("Place Cover in the center")
        compose.waitUntil(15000) { runBlocking { db.overlays().read(imageBlock, "legacy:${imageReference.fileName}").size == 1 } }
        val imageMarking = runBlocking { db.overlays().read(imageBlock, "legacy:${imageReference.fileName}").single() }
        clickIcon("View image")
        val view = compose.onNodeWithTag("reference-viewer").fetchSemanticsNode().config[
            androidx.compose.ui.semantics.SemanticsProperties.ContentDescription]
        clickIcon("Exit image Focus Mode")
        clickIcon("Open image Focus Mode")
        assertEquals(view, compose.onNodeWithTag("reference-viewer").fetchSemanticsNode().config[
            androidx.compose.ui.semantics.SemanticsProperties.ContentDescription])
        clickIcon("Exit image Focus Mode")
        compose.runOnIdle { practice.pause() }
        compose.activityRule.scenario.recreate()
        openPdf(imageSession, "Resume Block", pdf = false)
        assertEquals(imageMarking, runBlocking { db.overlays().read(imageBlock, "legacy:${imageReference.fileName}").single() })
        clickIcon("Exit image Focus Mode")
        compose.runOnIdle { practice.pause() }
        assertEquals(imageReference, runBlocking { db.images().find(imageBlock) })
        assertArrayEquals(imageBytes, File(app.filesDir, "block-images/${imageReference.fileName}").readBytes())

        val document = PdfDocument()
        val bytes = try {
            for (number in 1..2) {
                val page = document.startPage(PdfDocument.PageInfo.Builder(300, 400, number).create())
                document.finishPage(page)
            }
            ByteArrayOutputStream().also(document::writeTo).toByteArray()
        } finally { document.close() }
        val oldBlock = runBlocking {
            BlockRepository(db).save(null, BlockDraft("Existing legacy PDF", "Keep these instructions"))
        }
        runBlocking { images.repository.import(oldBlock) { bytes.inputStream() } }
        val legacy = runBlocking { db.images().find(oldBlock)!! }
        val sessions = SessionRepository(db)
        val oldSession = runBlocking { sessions.startBlock(oldBlock) }
        val originalPlacement = runBlocking { db.sessions().find(oldSession)!!.current!! }
        runBlocking { sessions.checkpoint(oldSession, 1234, originalPlacement.id) }

        openPdf(oldSession, "Resume Block")
        clickIcon("Annotate PDF")
        compose.onNodeWithTag("overlay-tool-HIGHLIGHT").performClick()
        compose.overlayAction("Place Highlight in the center")
        compose.waitUntil(15000) { runBlocking { db.overlays().read(oldBlock, "legacy:${legacy.fileName}").size == 1 } }
        val marking = runBlocking { db.overlays().read(oldBlock, "legacy:${legacy.fileName}").single() }
        clickIcon("View PDF")
        clickIcon("Exit PDF Focus Mode")
        compose.runOnIdle { practice.pause() }
        compose.activityRule.scenario.recreate()
        openPdf(oldSession, "Resume Block")
        assertEquals(marking, runBlocking { db.overlays().read(oldBlock, "legacy:${legacy.fileName}").single() })
        clickIcon("Next page")
        compose.onNodeWithText("2/2").assertIsDisplayed()
        clickIcon("Exit PDF Focus Mode")
        compose.runOnIdle { practice.pause() }

        // A fresh placement of the same existing Block needs no Block edit/save.
        openPdf(runBlocking { sessions.startBlock(oldBlock) }, "Start Block")
        clickIcon("Exit PDF Focus Mode")
        compose.runOnIdle { practice.pause() }

        val newBlock = runBlocking { BlockRepository(db).save(null, BlockDraft("New Library PDF", "Compare the workspace")) }
        val asset = runBlocking { images.library.import("Compatibility score.pdf", "application/pdf") { bytes.inputStream() } }
        runBlocking { images.associations.link(newBlock, MediaRole.VISUAL, asset.id) }
        openPdf(runBlocking { sessions.startBlock(newBlock) }, "Start Block")
        clickIcon("Exit PDF Focus Mode")
        compose.runOnIdle { practice.pause() }

        assertEquals(legacy, runBlocking { db.images().find(oldBlock) })
        assertArrayEquals(bytes, File(app.filesDir, "block-images/${legacy.fileName}").readBytes())
        assertArrayEquals(bytes, File(app.filesDir, "media-library/${asset.fileName}").readBytes())
        val retained = runBlocking { db.sessions().find(oldSession)!!.current!! }
        assertEquals(originalPlacement.id, retained.id)
        assertEquals(originalPlacement.sourceBlockId, retained.sourceBlockId)
        assertEquals(originalPlacement.action, retained.action)
        assertTrue(retained.activeMs >= 1234)
        assertEquals("PENDING", retained.outcome)
    }

    private fun openPdf(session: String, label: String, pdf: Boolean = true) {
        compose.runOnIdle { practice.openSession(session) }
        compose.waitUntil(15000) { compose.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(label).performClick()
        compose.waitUntil(15000) { compose.onAllNodesWithTag("practice-reference-toggle").fetchSemanticsNodes().isNotEmpty() }
        val reference = compose.onNodeWithTag("practice-reference-toggle")
        if (reference.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.StateDescription] != "Expanded") {
            reference.performClick()
        }
        clickIcon(if (pdf) "Open PDF Focus Mode" else "Open image Focus Mode")
        compose.onNodeWithTag(if (pdf) "pdf-focus" else "image-focus").assertIsDisplayed()
        compose.waitUntil(15000) { compose.onAllNodesWithTag("reference-viewer").fetchSemanticsNodes().isNotEmpty() }
    }
    private fun clickIcon(label: String) {
        compose.waitUntil(15000) { compose.onAllNodesWithContentDescription(label).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription(label).assertIsDisplayed().performClick()
    }
}
