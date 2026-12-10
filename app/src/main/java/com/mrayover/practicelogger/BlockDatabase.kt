package com.mrayover.practicelogger

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "blocks", indices = [Index("categoryId"), Index("sourceId")])
data class Block(
    @PrimaryKey val id: String,
    val name: String,
    val action: String,
    val durationMinutes: Int = 5,
    val tempo: Int? = null,
    val notes: String = "",
    val archived: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val categoryId: String? = null,
    val sourceId: String? = null,
    @ColumnInfo(defaultValue = "''") val sourceLocation: String = "",
    @ColumnInfo(defaultValue = "'PRACTICE'") val blockType: String = "PRACTICE",
    @ColumnInfo(defaultValue = "'TIMED'") val timingMode: String = "TIMED"
)
@Dao interface BlockDao {
    @Query("SELECT * FROM blocks ORDER BY name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<Block>>
    @Query("SELECT * FROM blocks ORDER BY name COLLATE NOCASE, id")
    suspend fun readAll(): List<Block>
    @Query("SELECT * FROM blocks WHERE id = :id")
    suspend fun find(id: String): Block?
    // Scalar counts avoid loading history/audio and include every saved session state.
    @Query("""SELECT
        (SELECT COUNT(*) FROM goal_blocks WHERE blockId = :id) AS goals,
        (SELECT COUNT(DISTINCT routineId) FROM routine_placements WHERE sourceBlockId = :id) AS routines,
        (SELECT COUNT(*) FROM takes WHERE blockId = :id) AS recordings,
        (SELECT COUNT(*) FROM placements WHERE sourceBlockId = :id) AS sessionEntries,
        (SELECT COUNT(*) FROM placements p JOIN sessions s ON s.id = p.sessionId
            WHERE p.sourceBlockId = :id AND s.status = 'COMPLETED') AS completedEntries,
        (SELECT COUNT(*) FROM block_images WHERE blockId = :id) AS images,
        (SELECT COUNT(*) FROM block_media_links WHERE blockId = :id) AS mediaLinks,
        (SELECT COUNT(*) FROM week_blocks WHERE blockId = :id) AS weeks,
        (SELECT COUNT(*) FROM guidance_events WHERE blockId = :id) AS guidanceEvents""")
    suspend fun dependencies(id: String): BlockDependencies
    @Query("DELETE FROM blocks WHERE id = :id") suspend fun delete(id: String): Int
    @Insert suspend fun insert(block: Block)
    @Update suspend fun update(block: Block): Int
}
@Database(entities = [BlockCategory::class, StudySource::class, StudySourceMedia::class, Block::class, PracticeSession::class, Placement::class, BlockTake::class, SavedRoutine::class, RoutinePlacement::class, Goal::class, GoalBlock::class, GoalSession::class, DailyLog::class, BlockImage::class, PracticeNote::class, MediaAsset::class, MasterAudioMarker::class, BlockMediaLink::class, BlockAudioState::class, BlockAudioMarker::class, TranscribeActivity::class, PortableRestoreWitness::class, PracticeOverlay::class, BlockPrimaryGoal::class, PlacementGoalSnapshot::class, WeekBlock::class, BlockCompletion::class, BlockReflection::class, SessionReflection::class, Inspiration::class, LearningObservation::class, GuidanceEvent::class, WeeklyPracticeTarget::class, PlaygroundLayout::class, EarnedBlockSpend::class, LibraryVisualOverlay::class, TranscribeRecording::class, ChordDocument::class, TranscribeTakeContext::class], version = 33, exportSchema = true)
abstract class BlockDatabase : RoomDatabase() {
    abstract fun chordDocuments(): ChordDocumentDao
    abstract fun organization(): OrganizationDao
    abstract fun playground(): PlaygroundDao
    abstract fun earnedBlocks(): EarnedBlocksDao
    abstract fun learning(): LearningDao
    abstract fun inspirations(): InspirationDao
    abstract fun weeklyTargets(): WeeklyPracticeTargetDao
    abstract fun weekPlan(): WeekPlanDao
    abstract fun transcribeRecordings(): TranscribeRecordingDao
    abstract fun transcribeActivities(): TranscribeActivityDao
    abstract fun practiceNotes(): PracticeNoteDao
    abstract fun media(): MediaAssetDao
    abstract fun markers(): MasterAudioMarkerDao
    abstract fun blockAudio(): BlockAudioDao
    abstract fun blockMedia(): BlockMediaLinkDao
    abstract fun visualOverlays(): LibraryVisualOverlayDao
    abstract fun overlays(): PracticeOverlayDao
    abstract fun images(): BlockImageDao
    abstract fun logs(): LogDao
    abstract fun blocks(): BlockDao
    abstract fun sessions(): SessionDao
    abstract fun goals(): GoalDao
    abstract fun goalAttribution(): GoalAttributionDao
    abstract fun routines(): RoutineDao
    abstract fun takes(): TakeDao
    companion object {
        @Volatile private var applicationDatabase: BlockDatabase? = null
        // One application-owned instance keeps catalog, practice and restore observers consistent.
        fun appInstance(context: Context): BlockDatabase = applicationDatabase ?: synchronized(this) {
            applicationDatabase ?: open(context.applicationContext).also { applicationDatabase = it }
        }
        fun open(context: Context, name: String = "practice.logger.db") = builder(context, name).build()
        internal fun builder(context: Context, name: String) =
            Room.databaseBuilder(context.applicationContext, BlockDatabase::class.java, name).addMigrations(SESSION_MIGRATION_1_2, METRONOME_MIGRATION_2_3, RECORDING_MIGRATION_3_4, PHRASE_MIGRATION_4_5, FREE_RECORDING_MIGRATION_5_6, ROUTINE_MIGRATION_6_7, GOAL_MIGRATION_7_8, LOG_MIGRATION_8_9, IMAGE_MIGRATION_9_10, NOTES_MIGRATION_10_11, MEDIA_MIGRATION_11_12, MARKER_MIGRATION_12_13, BLOCK_MEDIA_MIGRATION_13_14, BLOCK_AUDIO_MIGRATION_14_15, TRANSCRIBE_MIGRATION_15_16, PORTABLE_MIGRATION_16_17, OVERLAY_MIGRATION_17_18, GOAL_ATTRIBUTION_MIGRATION_18_19, WEEK_PLAN_MIGRATION_19_20, PREP_MIGRATION_20_21, REFLECTION_MIGRATION_21_22, INSPIRATION_MIGRATION_22_23, MULTI_REFERENCE_MIGRATION_23_24, LEARNING_MIGRATION_24_25, WEEKLY_TARGET_MIGRATION_25_26, PLAYGROUND_MIGRATION_26_27, WEEK_REPETITIONS_MIGRATION_27_28, ORGANIZATION_MIGRATION_28_29, EARNED_BLOCKS_MIGRATION_29_30, LIBRARY_VISUAL_MIGRATION_30_31, TRANSCRIBE_RECORDING_MIGRATION_31_32, TRANSCRIBE_INTEGRATION_MIGRATION_32_33).addCallback(mediaConstraintCallback).enableMultiInstanceInvalidation()
    }
}
