package com.mrayover.practicelogger

import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/** Personal takes remain ordinary recordings; this relation supplies activity context only. */
@Entity(tableName = "transcribe_recordings", foreignKeys = [
    ForeignKey(entity = BlockTake::class, parentColumns = ["id"], childColumns = ["takeId"], onDelete = ForeignKey.CASCADE),
    ForeignKey(entity = TranscribeActivity::class, parentColumns = ["id"], childColumns = ["activityId"], onDelete = ForeignKey.RESTRICT)
], indices = [Index("activityId")])
data class TranscribeRecording(@PrimaryKey val takeId: String, val activityId: String)

@Dao interface TranscribeRecordingDao {
    @Query("SELECT * FROM transcribe_recordings") fun observeAll(): Flow<List<TranscribeRecording>>
    @Insert suspend fun insert(link: TranscribeRecording)
}

internal val TRANSCRIBE_RECORDING_MIGRATION_31_32 = object : Migration(31, 32) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS transcribe_recordings (takeId TEXT NOT NULL, activityId TEXT NOT NULL, PRIMARY KEY(takeId), FOREIGN KEY(takeId) REFERENCES takes(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(activityId) REFERENCES transcribe_activities(id) ON UPDATE NO ACTION ON DELETE RESTRICT)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_transcribe_recordings_activityId ON transcribe_recordings(activityId)")
    }
}
