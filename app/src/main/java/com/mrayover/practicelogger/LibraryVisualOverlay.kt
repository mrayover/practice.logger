package com.mrayover.practicelogger

import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.map

// The same shape/geometry contract as Block markings, owned by the Library original.
@Entity(tableName = "library_visual_overlays", foreignKeys = [ForeignKey(
    entity = MediaAsset::class, parentColumns = ["id"], childColumns = ["mediaId"], onDelete = ForeignKey.RESTRICT
)], indices = [Index(value = ["mediaId", "page", "drawOrder"], unique = true)])
data class LibraryVisualOverlay(@PrimaryKey val id: String, val mediaId: String, val page: Int,
    val type: String, val left: Float, val top: Float, val right: Float, val bottom: Float,
    val appearance: Int, val drawOrder: Int) {
    internal fun shape() = PracticeOverlay(id, mediaId, "library:$mediaId", page, type,
        left, top, right, bottom, appearance, drawOrder)
}

internal fun PracticeOverlay.libraryShape() = LibraryVisualOverlay(id, blockId, page, type,
    left, top, right, bottom, appearance, drawOrder)

@Dao interface LibraryVisualOverlayDao {
    @Query("SELECT * FROM library_visual_overlays WHERE mediaId = :media ORDER BY page, drawOrder")
    fun observe(media: String): kotlinx.coroutines.flow.Flow<List<LibraryVisualOverlay>>
    @Query("SELECT * FROM library_visual_overlays WHERE mediaId = :media ORDER BY page, drawOrder")
    suspend fun read(media: String): List<LibraryVisualOverlay>
    @Query("SELECT * FROM library_visual_overlays WHERE id = :id") suspend fun find(id: String): LibraryVisualOverlay?
    @Query("SELECT COUNT(*) FROM library_visual_overlays") suspend fun count(): Int
    @Insert suspend fun insert(shape: LibraryVisualOverlay)
    @Update suspend fun update(shape: LibraryVisualOverlay): Int
    @Query("DELETE FROM library_visual_overlays WHERE id = :id") suspend fun delete(id: String): Int
    @Query("DELETE FROM library_visual_overlays WHERE mediaId = :media") suspend fun removeOwned(media: String)
}

internal class LibraryVisualOverlayRepository(private val db: BlockDatabase) {
    fun observe(media: String) = db.visualOverlays().observe(media).map { rows -> rows.map { it.shape() } }
    suspend fun edit(change: OverlayEdit, pages: Int, append: Boolean): OverlayEdit = db.withTransaction {
        val shape = change.shape
        val asset = checkNotNull(db.media().find(shape.blockId)) { "The Library original was removed." }
        require(asset.category == "PDF" && asset.pageCount == pages && shape.reference == "library:${asset.id}")
        val dao = db.visualOverlays()
        check(dao.find(shape.id)?.shape() == change.before) { "This marking changed. Select it again." }
        val after = change.after?.let { next ->
            val existing = dao.read(asset.id)
            val saved = if (append) next.copy(drawOrder = (existing.filter { it.page == next.page }
                .maxOfOrNull { it.drawOrder } ?: -1) + 1) else next
            validateOverlay(saved, pages)
            require(saved.blockId == asset.id && saved.reference == shape.reference && saved.id == shape.id)
            if (change.before == null) {
                require(existing.size < OVERLAYS_PER_BLOCK && dao.count() < OVERLAYS_TOTAL &&
                    existing.count { it.page == saved.page } < OVERLAYS_PER_PAGE) { "Saved markings limit reached." }
                dao.insert(saved.libraryShape())
            } else {
                require(change.before.copy(left = saved.left, top = saved.top, right = saved.right,
                    bottom = saved.bottom, appearance = saved.appearance) == saved)
                check(dao.update(saved.libraryShape()) == 1)
            }
            saved
        }
        if (after == null) check(dao.delete(shape.id) == 1)
        OverlayEdit(change.before, after)
    }
}

internal val LIBRARY_VISUAL_MIGRATION_30_31 = object : Migration(30, 31) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""CREATE TABLE IF NOT EXISTS library_visual_overlays (
            id TEXT NOT NULL PRIMARY KEY, mediaId TEXT NOT NULL, page INTEGER NOT NULL,
            type TEXT NOT NULL, `left` REAL NOT NULL, `top` REAL NOT NULL, `right` REAL NOT NULL,
            bottom REAL NOT NULL, appearance INTEGER NOT NULL, drawOrder INTEGER NOT NULL,
            FOREIGN KEY(mediaId) REFERENCES media_assets(id) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_library_visual_overlays_mediaId_page_drawOrder ON library_visual_overlays(mediaId,page,drawOrder)")
    }
}
