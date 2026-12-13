package com.workineh.snoozesense.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.workineh.snoozesense.data.local.SnoozeDatabase
import com.workineh.snoozesense.data.repository.SessionRepositoryImpl
import com.workineh.snoozesense.data.repository.SettingsRepositoryImpl
import com.workineh.snoozesense.domain.model.AppThemeMode
import com.workineh.snoozesense.domain.model.AudioRecording
import com.workineh.snoozesense.domain.model.SessionStatus
import com.workineh.snoozesense.domain.model.SoundEvent
import com.workineh.snoozesense.domain.model.SoundType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class RepositoryTest {
    private lateinit var db: SnoozeDatabase
    private lateinit var repo: SessionRepositoryImpl
    private lateinit var settings: SettingsRepositoryImpl
    private lateinit var ctx: Context

    @Before
    fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()

        check(ctx.filesDir.exists() || ctx.filesDir.mkdirs()) {
            "Could not create test files directory: ${ctx.filesDir}"
        }

        db = Room.inMemoryDatabaseBuilder(
            ctx,
            SnoozeDatabase::class.java
        ).allowMainThreadQueries().build()

        repo = SessionRepositoryImpl(
            db,
            db.sleepSessionDao(),
            db.soundEventDao(),
            db.sleepSummaryDao(),
            db.audioRecordingDao()
        )

        settings = SettingsRepositoryImpl(db.appSettingsDao())
    }

    @After fun tearDown() = db.close()

    private fun event(sid: Long, t: SoundType, at: Long, path: String? = null) =
        SoundEvent(sessionId = sid, type = t, confidence = 0.9f, startTimestamp = at, endTimestamp = at + 3000, audioFilePath = path)

    @Test fun finishSession_buildsSummaryFromEvents() = runBlocking {
        val id = repo.startSession(1_000)
        repo.addEvent(event(id, SoundType.SNORING, 2_000))
        repo.addEvent(event(id, SoundType.SNORING, 5_000))
        repo.addEvent(event(id, SoundType.COUGHING, 8_000))
        repo.finishSession(id, 61_000)

        val session = repo.observeSession(id).first()!!
        assertEquals(SessionStatus.COMPLETED, session.status)
        assertEquals(60L, session.durationSeconds)
        assertEquals(3, session.totalEvents)
        val summary = repo.observeSummary(id).first()!!
        assertEquals(2, summary.snoring)
        assertEquals(1, summary.coughing)
        assertEquals(0, summary.talking)
    }

    @Test fun deleteSession_cascadesAndRemovesFiles() = runBlocking {
        val file = File(ctx.filesDir, "test.wav").apply { writeText("x") }
        val id = repo.startSession(0)
        repo.addEvent(event(id, SoundType.TALKING, 1_000))
        repo.addRecording(AudioRecording(sessionId = id, filePath = file.absolutePath, startTime = 0, endTime = 10, fileSize = 1))
        repo.finishSession(id, 10_000)

        repo.deleteSession(id)

        assertNull(repo.observeSession(id).first())
        assertTrue(repo.observeEvents(id).first().isEmpty())
        assertNull(repo.observeSummary(id).first())
        assertTrue(repo.observeRecordings(id).first().isEmpty())
        assertFalse(file.exists())
    }

    @Test fun recoverInterruptedSessions_closesRunningSessions() = runBlocking {
        val id = repo.startSession(1_000)
        repo.addEvent(event(id, SoundType.BREATHING, 4_000))
        assertEquals(1, repo.recoverInterruptedSessions())
        assertEquals(SessionStatus.INTERRUPTED, repo.observeSession(id).first()!!.status)
        assertNotNull(repo.observeSummary(id).first())
    }

    @Test fun purgeExpiredRecordings_removesOnlyOldOnes() = runBlocking {
        val old = File(ctx.filesDir, "old.wav").apply { writeText("x") }
        val fresh = File(ctx.filesDir, "fresh.wav").apply { writeText("x") }
        val id = repo.startSession(0)
        val day = 86_400_000L
        repo.addRecording(AudioRecording(sessionId = id, filePath = old.absolutePath, startTime = 0, endTime = day, fileSize = 1))
        repo.addRecording(AudioRecording(sessionId = id, filePath = fresh.absolutePath, startTime = 0, endTime = 9 * day, fileSize = 1))
        assertEquals(1, repo.purgeExpiredRecordings(now = 10 * day, retentionDays = 7))
        assertFalse(old.exists())
        assertTrue(fresh.exists())
        assertTrue(fresh.delete())
    }

    @Test fun settings_defaultsThenPersist() = runBlocking {
        assertFalse(settings.getSettings().saveAudio)
        settings.update { it.copy(themeMode = AppThemeMode.DARK, confidenceThreshold = 0.75f) }
        val s = settings.observeSettings().first()
        assertEquals(AppThemeMode.DARK, s.themeMode)
        assertEquals(0.75f, s.confidenceThreshold)
    }
}
