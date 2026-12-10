package com.mrayover.practicelogger

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TranscribeIntegrationTest {
    @Test fun documentsTimingSnapshotsAndCompatibleRecovery(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "integration-${UUID.randomUUID()}"
        val db = BlockDatabase.open(context, name)
        try {
            // Use the exported baseline schema to exercise the actual 32→33 ALTER path.

            val baseline = JSONObject(javaClass.classLoader!!.getResourceAsStream("com.mrayover.practicelogger.BlockDatabase/32.json")!!.bufferedReader().readText()).getJSONObject("database")
            val entities = baseline.getJSONArray("entities")
            val file = context.getDatabasePath(name).also { it.parentFile!!.mkdirs() }; val old = android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(file, null)
            try {
                for (i in 0 until entities.length()) {
                    val entity = entities.getJSONObject(i)
                    old.execSQL(entity.getString("createSql").replace("\u0024{TABLE_NAME}", entity.getString("tableName")))
                    val indexes = entity.optJSONArray("indices") ?: org.json.JSONArray()
                    for (j in 0 until indexes.length()) old.execSQL(indexes.getJSONObject(j).getString("createSql").replace("\u0024{TABLE_NAME}", entity.getString("tableName")))
                }
                old.execSQL("INSERT INTO blocks(id,name,action,durationMinutes,notes,archived,createdAt,updatedAt,sourceLocation) VALUES('old','Old','Play',5,'',0,1,1,'')")
                val setup = baseline.getJSONArray("setupQueries"); for (i in 0 until setup.length()) old.execSQL(setup.getString(i)); old.version = 32


            } finally { old.close() }
            val sql = db.openHelper.writableDatabase
            assertEquals(33, sql.version)
            assertEquals("PRACTICE", db.blocks().find("old")!!.blockType)
            val block = BlockRepository(db).save(null, BlockDraft("Transcribe", "Hear a phrase", blockType = "TRANSCRIBE", timingMode = "FREE"))
            val sessions = SessionRepository(db) { 1000L }
            val session = sessions.startBlock(block)
            val placement = db.sessions().find(session)!!.current!!
            assertEquals("TRANSCRIBE", placement.blockType)
            assertEquals("FREE", placement.timingMode)
            assertEquals(placement.configuredMs + 5000, advancePractice(placement, placement.configuredMs + 5000).activeMs)
            assertEquals(placement.configuredMs, advancePractice(placement.copy(timingMode = "TIMED"), placement.configuredMs + 5000).activeMs)
            val json = BackupCodec.decode(BackupCodec.encode(BackupData(listOf(db.blocks().find(block)!!), listOf(db.sessions().find(session)!!.session), listOf(placement))))
            assertEquals("FREE", json.placements.single().timingMode)
            val symbols = listOf(ChordItem(kind = "CHORD", text = "F#m7b5"), ChordItem(kind = "BAR"), ChordItem(kind = "CHORD", text = "N.C."))
            assertEquals(symbols, decodeChordItems(encodeChordItems(symbols)))
            val tables = JSONObject()
            portableTables.forEach { tables.put(it.name, it.snapshot(sql) {}) }
            PortableRecords(JSONObject().put("version", 18).put("tables", tables)
                .put("preferences", PortablePreferences.snapshot(context).encode()), 18).validateRelationships(context)
        } finally { db.close(); context.deleteDatabase(name) }
    }
}
