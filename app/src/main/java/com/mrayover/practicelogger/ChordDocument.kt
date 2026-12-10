package com.mrayover.practicelogger

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Reusable ordered musical document. A line wrap has no musical meaning. */
data class ChordItem(val id: String = UUID.randomUUID().toString(), val kind: String, val text: String = "")
internal fun encodeChordItems(items: List<ChordItem>): String = JSONArray().apply {
    require(items.size <= 2000)
    items.forEach { item ->
        require(item.kind in listOf("CHORD", "BAR") && item.text.length <= 160)
        put(JSONObject().put("id", item.id).put("kind", item.kind).put("text", item.text))
    }
}.toString()
internal fun decodeChordItems(value: String): List<ChordItem> {
    require(value.length <= 600000)
    val array = JSONArray(value); require(array.length() <= 2000)
    return List(array.length()) { i -> array.getJSONObject(i).let {
        ChordItem(it.getString("id"), it.getString("kind"), it.getString("text"))
    } }.also { items ->
        require(items.map { it.id }.toSet().size == items.size && items.all { it.id.isNotBlank() })
        encodeChordItems(items)
    }
}

// Empty sectionKey denotes the reference scratchpad; saved sections use their stable marker ID.
@Entity(tableName = "chord_documents", foreignKeys = [
    ForeignKey(entity = MediaAsset::class, parentColumns = ["id"], childColumns = ["mediaId"], onDelete = ForeignKey.RESTRICT)
], indices = [Index(value = ["mediaId", "sectionKey"], unique = true)])
data class ChordDocument(@PrimaryKey val id: String, val mediaId: String, val sectionKey: String,
    val numerator: Int = 4, val denominator: Int = 4, val items: String = "[]", val notes: String = "")

@Entity(tableName = "transcribe_take_context", foreignKeys = [
    ForeignKey(entity = BlockTake::class, parentColumns = ["id"], childColumns = ["takeId"], onDelete = ForeignKey.CASCADE)
])
data class TranscribeTakeContext(@PrimaryKey val takeId: String, val snapshot: String)

@Dao interface ChordDocumentDao {
    @Query("SELECT * FROM chord_documents WHERE mediaId = :mediaId AND sectionKey = :sectionKey")
    suspend fun find(mediaId: String, sectionKey: String): ChordDocument?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun create(document: ChordDocument): Long
    @Update suspend fun update(document: ChordDocument): Int
    @Query("DELETE FROM chord_documents WHERE mediaId = :mediaId") suspend fun removeMedia(mediaId: String)
    @Query("DELETE FROM chord_documents WHERE mediaId = :mediaId AND sectionKey = :sectionId") suspend fun removeSection(mediaId: String, sectionId: String)
    @Insert suspend fun context(value: TranscribeTakeContext)
    @Query("SELECT * FROM transcribe_take_context") fun contexts(): kotlinx.coroutines.flow.Flow<List<TranscribeTakeContext>>
}

class ChordDocumentViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = BlockDatabase.appInstance(app).chordDocuments()
    private val writes = Mutex()
    var document by mutableStateOf<ChordDocument?>(null); private set
    var message by mutableStateOf<String?>(null); private set
    var loading by mutableStateOf(false); private set
    private var generation = 0
    private var requested: Pair<String, String?>? = null
    private val pending = linkedMapOf<String, ChordDocument>()
    fun open(mediaId: String, sectionId: String?) {
        requested = mediaId to sectionId
        val key = sectionId.orEmpty()
        if (document?.let { it.mediaId == mediaId && it.sectionKey == key } == true) return
        val version = ++generation
        document = null; loading = true
        viewModelScope.launch {
            try { writes.withLock {
                flush()
                val candidate = ChordDocument(UUID.randomUUID().toString(), mediaId, key)
                dao.create(candidate)
                val saved = checkNotNull(dao.find(mediaId, key))
                if (generation == version) { document = saved; message = null }
            } } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { message = "Could not save or open notes. Retry; your edits are retained." }
            finally { if (generation == version) loading = false }
        }
    }
    fun edit(value: ChordDocument) {
        require(value.numerator in 1..99 && value.denominator in 1..128 && value.notes.length <= 32000)
        decodeChordItems(value.items)
        document = value; pending[value.id] = value
        viewModelScope.launch { try { writes.withLock { flush() }; message = null }
            catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { message = "Notes not saved. Check storage and tap Retry." } }
    }
    fun retry() { val value = document; if (value != null) edit(value) else requested?.let { open(it.first, it.second) } }
    private suspend fun flush() {
        for (value in pending.values.toList()) {
            check(dao.update(value) == 1)
            if (pending[value.id] == value) pending.remove(value.id)
        }
    }
    fun leave(done: () -> Unit) { viewModelScope.launch {
        try { writes.withLock { flush() }; done() }
        catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { message = "Could not save notes. Retry before leaving." }
    } }
}

internal val TRANSCRIBE_INTEGRATION_MIGRATION_32_33 = object : Migration(32, 33) {
    override fun migrate(db: SupportSQLiteDatabase) {
        for (table in listOf("blocks", "placements")) {
            db.execSQL("ALTER TABLE $table ADD COLUMN blockType TEXT NOT NULL DEFAULT 'PRACTICE'")
            db.execSQL("ALTER TABLE $table ADD COLUMN timingMode TEXT NOT NULL DEFAULT 'TIMED'")
        }
        db.execSQL("ALTER TABLE transcribe_activities ADD COLUMN timingMode TEXT NOT NULL DEFAULT 'FREE'")
        db.execSQL("ALTER TABLE transcribe_activities ADD COLUMN configuredMs INTEGER NOT NULL DEFAULT 300000")
        db.execSQL("CREATE TABLE IF NOT EXISTS chord_documents (id TEXT NOT NULL, mediaId TEXT NOT NULL, sectionKey TEXT NOT NULL, numerator INTEGER NOT NULL, denominator INTEGER NOT NULL, items TEXT NOT NULL, notes TEXT NOT NULL, PRIMARY KEY(id), FOREIGN KEY(mediaId) REFERENCES media_assets(id) ON UPDATE NO ACTION ON DELETE RESTRICT)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_chord_documents_mediaId_sectionKey ON chord_documents(mediaId, sectionKey)")
        db.execSQL("CREATE TABLE IF NOT EXISTS transcribe_take_context (takeId TEXT NOT NULL, snapshot TEXT NOT NULL, PRIMARY KEY(takeId), FOREIGN KEY(takeId) REFERENCES takes(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
    }
}
