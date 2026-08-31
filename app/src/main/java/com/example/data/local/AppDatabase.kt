package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import com.example.data.models.BreathRecordEntity
import com.example.data.models.CalibrationEntity
import com.example.data.models.ExperimentEntity
import com.example.data.models.RmtSessionEntity
import com.example.data.models.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    @Query("SELECT COUNT(*) FROM sessions")
    fun getSessionCount(): Flow<Int>
}

@Dao
interface BreathDao {
    @Query("SELECT * FROM breath_records WHERE sessionId = :sessionId ORDER BY breathIndex ASC")
    fun getBreathsForSession(sessionId: Long): Flow<List<BreathRecordEntity>>

    @Query("SELECT * FROM breath_records ORDER BY id DESC LIMIT 500")
    fun getRecentBreaths(): Flow<List<BreathRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreaths(breaths: List<BreathRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreath(breath: BreathRecordEntity)
}

@Dao
interface CalibrationDao {
    @Query("SELECT * FROM calibrations ORDER BY dateTimestamp DESC")
    fun getAllCalibrations(): Flow<List<CalibrationEntity>>

    @Query("SELECT * FROM calibrations ORDER BY dateTimestamp DESC LIMIT 1")
    fun getActiveCalibration(): Flow<CalibrationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalibration(calibration: CalibrationEntity): Long
}

@Dao
interface ExperimentDao {
    @Query("SELECT * FROM experiments ORDER BY dateTimestamp DESC")
    fun getAllExperiments(): Flow<List<ExperimentEntity>>

    @Query("SELECT * FROM experiments WHERE experimentId = :id")
    suspend fun getExperimentById(id: String): ExperimentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperiment(experiment: ExperimentEntity)
}

@Dao
interface RmtDao {
    @Query("SELECT * FROM rmt_sessions ORDER BY timestamp DESC")
    fun getAllRmtSessions(): Flow<List<RmtSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRmtSession(session: RmtSessionEntity): Long
}

@Database(
    entities = [
        SessionEntity::class,
        BreathRecordEntity::class,
        CalibrationEntity::class,
        ExperimentEntity::class,
        RmtSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun breathDao(): BreathDao
    abstract fun calibrationDao(): CalibrationDao
    abstract fun experimentDao(): ExperimentDao
    abstract fun rmtDao(): RmtDao
}
