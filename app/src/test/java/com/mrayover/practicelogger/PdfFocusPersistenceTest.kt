package com.mrayover.practicelogger

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PdfFocusPersistenceTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun libraryEditsAreSourceOwnedComparedAndUndoable(): Unit = runBlocking {
        val name = "pdf-focus-${UUID.randomUUID()}"
        val db = BlockDatabase.open(context, name)
        try {
            db.media().insert(asset("score"))
            db.media().insert(asset("other"))
            val repository = LibraryVisualOverlayRepository(db)
            val shape = PracticeOverlay("mark", "score", "library:score", 1, "HIGHLIGHT", .2f, .3f, .6f, .7f, 0, 0)
            val added = repository.edit(OverlayEdit(null, shape), 2, true)
            val moved = repository.edit(OverlayEdit(added.after, added.after!!.copy(left = .25f)), 2, false)
            assertTrue(runCatching { repository.edit(OverlayEdit(added.after, added.after!!.copy(top = .4f)), 2, false) }.isFailure)
            repository.edit(moved.inverse(), 2, false)
            assertEquals(added.after, db.visualOverlays().read("score").single().shape())
            assertTrue(db.visualOverlays().read("other").isEmpty())
            assertTrue(runCatching { repository.edit(OverlayEdit(null, shape.copy(id = "invalid", page = 2)), 2, true) }.isFailure)
            repository.edit(added.inverse(), 2, false)
            assertTrue(db.visualOverlays().read("score").isEmpty())
        } finally { db.close(); context.deleteDatabase(name) }
    }

    @Test fun migrationAndPortable16RetainLibraryAndBlockOwnership(): Unit = runBlocking {
        val name = "pdf-upgrade-${UUID.randomUUID()}"
        var db = BlockDatabase.open(context, name)
        db.media().insert(asset("score"))
        db.openHelper.writableDatabase.execSQL("DROP TABLE library_visual_overlays")
        db.openHelper.writableDatabase.version = 30
        db.close()
        db = BlockDatabase.open(context, name)
        try {
            assertEquals(32, db.openHelper.writableDatabase.version)
            assertEquals("score", db.media().readAll().single().id)
            val repository = LibraryVisualOverlayRepository(db)
            repository.edit(OverlayEdit(null, PracticeOverlay("mark", "score", "library:score", 0,
                "COVER", .2f, .2f, .5f, .5f, 0, 0)), 2, true)
            val sql = db.openHelper.writableDatabase
            val tables = JSONObject()
            portableTables.filter { it.name != "transcribe_recordings" }.forEach { tables.put(it.name, it.snapshot(sql) {}) }
            val payload = JSONObject().put("version", 16).put("tables", tables)
                .put("preferences", PortablePreferences.snapshot(context).encode())
            val records = PortableRecords(payload, 16)
            records.validateRelationships(context)
            assertEquals(1, records["library_visual_overlays"].size)
            assertEquals(0, records["practice_overlays"].size)
            val old = JSONObject(payload.toString()).put("version", 15)
            old.getJSONObject("tables").remove("library_visual_overlays")
            assertTrue(PortableRecords(old, 15)["library_visual_overlays"].isEmpty())
            val invalid = JSONObject(payload.toString())
            invalid.getJSONObject("tables").getJSONArray("library_visual_overlays").getJSONArray(0).put(2, 2)
            assertTrue(runCatching { PortableRecords(invalid, 16) }.isFailure)
            invalid.getJSONObject("tables").put("library_visual_overlays", JSONArray().put(
                tables.getJSONArray("library_visual_overlays").getJSONArray(0)).put(
                tables.getJSONArray("library_visual_overlays").getJSONArray(0)))
            assertTrue(runCatching { PortableRecords(invalid, 16) }.isFailure)
        } finally { db.close(); context.deleteDatabase(name) }
    }

    private fun asset(id: String) = MediaAsset(id, "$id.pdf", "$id.pdf", "application/pdf", "PDF",
        "${UUID.randomUUID()}.pdf", 100, 1, pageCount = 2, sha256 = "0".repeat(64))
}
