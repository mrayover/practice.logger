package com.mrayover.practicelogger

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TranscribeRecordingTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun migrationSaveReopenDeleteAndPortableHistory(): Unit = runBlocking {
        val name = "transcribe-${UUID.randomUUID()}"
        val directory = File(context.cacheDir, name).apply { mkdirs() }
        var db = BlockDatabase.open(context, name)
        db.transcribeActivities().insert(TranscribeActivity("activity", 1))
        db.openHelper.writableDatabase.execSQL("DROP TABLE transcribe_recordings")
        db.openHelper.writableDatabase.version = 31
        db.close()
        db = BlockDatabase.open(context, name)
        try {
            assertEquals(32, db.openHelper.writableDatabase.version)
            assertEquals(0L, db.transcribeActivities().find("activity")!!.activeMs)
            val repository = TakeRepository(db, directory) { 1000L }
            val pending = repository.prepare(null).copy(transcribeActivityId = "activity")
            pending.file.writeBytes(byteArrayOf(1, 2, 3))
            val saved = repository.save(pending)
            assertEquals(listOf(TranscribeRecording(saved.id, "activity")), db.transcribeRecordings().observeAll().first())
            assertNull(saved.blockId)
            assertEquals("FREE", saved.mode)
            assertEquals(0L, db.transcribeActivities().find("activity")!!.activeMs)
            val tables = JSONObject()
            portableTables.forEach { tables.put(it.name, it.snapshot(db.openHelper.writableDatabase) {}) }
            val payload = JSONObject().put("version", 17).put("tables", tables)
                .put("preferences", PortablePreferences.snapshot(context).encode())
            PortableRecords(payload, 17).validateRelationships(context)
            val invalid = JSONObject(payload.toString())
            invalid.getJSONObject("tables").getJSONArray("transcribe_recordings").getJSONArray(0).put(1, "absent")
            assertTrue(runCatching { PortableRecords(invalid, 17).validateRelationships(context) }.isFailure)
            val historical = JSONObject(payload.toString()).put("version", 16)
            historical.getJSONObject("tables").remove("transcribe_recordings")
            assertTrue(PortableRecords(historical, 16)["transcribe_recordings"].isEmpty())
            db.close()
            db = BlockDatabase.open(context, name)
            assertEquals(saved, db.takes().find(saved.id))
            assertEquals("activity", db.transcribeRecordings().observeAll().first().single().activityId)
            TakeRepository(db, directory).delete(saved.id)
            assertTrue(db.transcribeRecordings().observeAll().first().isEmpty())
            assertNotNull(db.transcribeActivities().find("activity"))
        } finally { db.close(); context.deleteDatabase(name); directory.deleteRecursively() }
    }

    @Test fun failedAssociationSaveKeepsTemporaryAudioAndCreatesNoTake(): Unit = runBlocking {
        val name = "transcribe-fail-${UUID.randomUUID()}"
        val db = BlockDatabase.open(context, name)
        val directory = File(context.cacheDir, name).apply { mkdirs() }
        try {
            val repository = TakeRepository(db, directory) { 1000L }
            val pending = repository.prepare(null).copy(transcribeActivityId = "missing")
            pending.file.writeBytes(byteArrayOf(1, 2, 3))
            assertTrue(runCatching { repository.save(pending) }.isFailure)
            assertTrue(pending.file.isFile)
            assertNull(db.takes().find(pending.id))
            assertTrue(db.transcribeRecordings().observeAll().first().isEmpty())
        } finally { db.close(); context.deleteDatabase(name); directory.deleteRecursively() }
    }
}
