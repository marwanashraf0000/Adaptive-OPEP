package com.example.data.repository

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.models.BreathRecordEntity
import com.example.data.models.CalibrationEntity
import com.example.data.models.ExperimentEntity
import com.example.data.models.RmtSessionEntity
import com.example.data.models.SessionEntity
import kotlinx.coroutines.flow.Flow

class AeropikRepository(context: Context) {
    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "aeropik_database"
    ).fallbackToDestructiveMigration().build()

    private val sessionDao = db.sessionDao()
    private val breathDao = db.breathDao()
    private val calibrationDao = db.calibrationDao()
    private val experimentDao = db.experimentDao()
    private val rmtDao = db.rmtDao()

    val allSessions: Flow<List<SessionEntity>> = sessionDao.getAllSessions()
    val allCalibrations: Flow<List<CalibrationEntity>> = calibrationDao.getAllCalibrations()
    val activeCalibration: Flow<CalibrationEntity?> = calibrationDao.getActiveCalibration()
    val allExperiments: Flow<List<ExperimentEntity>> = experimentDao.getAllExperiments()
    val allRmtSessions: Flow<List<RmtSessionEntity>> = rmtDao.getAllRmtSessions()
    val sessionCount: Flow<Int> = sessionDao.getSessionCount()

    suspend fun saveSession(session: SessionEntity): Long {
        return sessionDao.insertSession(session)
    }

    suspend fun deleteSession(id: Long) {
        sessionDao.deleteSession(id)
    }

    fun getBreathsForSession(sessionId: Long): Flow<List<BreathRecordEntity>> {
        return breathDao.getBreathsForSession(sessionId)
    }

    fun getRecentBreaths(): Flow<List<BreathRecordEntity>> {
        return breathDao.getRecentBreaths()
    }

    suspend fun saveBreaths(breaths: List<BreathRecordEntity>) {
        breathDao.insertBreaths(breaths)
    }

    suspend fun saveCalibration(calibration: CalibrationEntity): Long {
        return calibrationDao.insertCalibration(calibration)
    }

    suspend fun saveExperiment(experiment: ExperimentEntity) {
        experimentDao.insertExperiment(experiment)
    }

    suspend fun saveRmtSession(rmt: RmtSessionEntity): Long {
        return rmtDao.insertRmtSession(rmt)
    }

    suspend fun insertDefaultDataIfEmpty() {
        // Prepopulate baseline calibrations and demo experimental comparison datasets
        // for immediate rich visualization
    }
}
