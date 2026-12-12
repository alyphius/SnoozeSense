
package com.workineh.snoozesense.monitoring

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.workineh.snoozesense.R
import com.workineh.snoozesense.ai.LogMelFeatureExtractor
import com.workineh.snoozesense.ai.TFLiteSoundClassifier
import com.workineh.snoozesense.app.MainActivity
import com.workineh.snoozesense.domain.model.SoundEvent
import com.workineh.snoozesense.domain.model.SoundType
import com.workineh.snoozesense.domain.repository.SessionRepository
import com.workineh.snoozesense.domain.repository.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class SleepMonitoringService : Service() {

    @Inject
    lateinit var sessionRepository: SessionRepository

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val serviceScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var captureJob: Job? = null
    private var audioRecord: AudioRecord? = null
    private var activeSessionId: Long? = null

    @Volatile
    private var stopping = false

    private data class PendingDetection(
        val type: SoundType,
        val startTimestamp: Long,
        var endTimestamp: Long,
        var confidenceTotal: Float,
        var predictionCount: Int
    )

    companion object {
        const val ACTION_START =
            "com.workineh.snoozesense.action.START_MONITORING"

        const val ACTION_STOP =
            "com.workineh.snoozesense.action.STOP_MONITORING"

        private const val CHANNEL_ID = "snooze_monitoring"
        private const val NOTIFICATION_ID = 1001
        private const val TAG = "SleepMonitoringService"

        private const val SAMPLE_RATE = 16_000
        private const val WINDOW_SAMPLES = 48_000
        private const val INFERENCE_HOP_SAMPLES = 24_000

        fun startIntent(service: Service) =
            Intent(service, SleepMonitoringService::class.java)
                .setAction(ACTION_START)

        fun stopIntent(service: Service) =
            Intent(service, SleepMonitoringService::class.java)
                .setAction(ACTION_STOP)
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopMonitoring()
                return START_NOT_STICKY
            }

            else -> {
                startForegroundNotification()

                if (captureJob?.isActive != true && !stopping) {
                    startAudioCapture()
                }
            }
        }

        return START_NOT_STICKY
    }

    private fun startForegroundNotification() {
        val notification = buildNotification()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val stopPendingIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, SleepMonitoringService::class.java)
                .setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("SnoozeSense is monitoring")
            .setContentText("AI sound detection is active.")
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(
                android.R.drawable.ic_media_pause,
                "Stop",
                stopPendingIntent
            )
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Sleep monitoring",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description =
                    "Shows when SnoozeSense monitoring is active."
            }

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun startAudioCapture() {
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e(TAG, "Microphone permission has not been granted.")
            stopMonitoring()
            return
        }

        captureJob = serviceScope.launch {
            var classifier: TFLiteSoundClassifier? = null
            var recorder: AudioRecord? = null

            var sessionId: Long? = null
            var pendingDetection: PendingDetection? = null

            suspend fun flushPendingDetection() {
                val pending = pendingDetection ?: return
                pendingDetection = null

                val currentSessionId = sessionId ?: return

                val averageConfidence =
                    pending.confidenceTotal /
                            pending.predictionCount.coerceAtLeast(1)

                sessionRepository.addEvent(
                    SoundEvent(
                        sessionId = currentSessionId,
                        type = pending.type,
                        confidence = averageConfidence,
                        startTimestamp = pending.startTimestamp,
                        endTimestamp = pending.endTimestamp
                    )
                )

                Log.i(
                    TAG,
                    "Saved event: ${pending.type}, " +
                            "confidence=$averageConfidence"
                )
            }

            try {
                Log.i(TAG, "Starting AI sound monitoring.")

                sessionId = sessionRepository.startSession(
                    System.currentTimeMillis()
                )
                activeSessionId = sessionId

                classifier = TFLiteSoundClassifier(applicationContext)
                val featureExtractor = LogMelFeatureExtractor()

                val minBufferSize = AudioRecord.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )

                check(minBufferSize > 0) {
                    "The microphone buffer could not be initialized."
                }

                val newRecorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    maxOf(minBufferSize * 2, 4096)
                )

                check(
                    newRecorder.state == AudioRecord.STATE_INITIALIZED
                ) {
                    "The microphone could not be initialized."
                }

                recorder = newRecorder
                audioRecord = newRecorder

                newRecorder.startRecording()

                val audioBuffer = ShortArray(1024)

                // Rolling 3-second audio buffer.
                val rollingBuffer = FloatArray(WINDOW_SAMPLES)

                var writeIndex = 0
                var totalSamples = 0L
                var nextInferenceAt = WINDOW_SAMPLES.toLong()

                Log.i(TAG, "Microphone capture started.")

                while (isActive) {
                    val count = newRecorder.read(
                        audioBuffer,
                        0,
                        audioBuffer.size
                    )

                    if (count < 0) {
                        if (stopping) break

                        throw IllegalStateException(
                            "Microphone reading failed: $count"
                        )
                    }

                    if (count == 0) continue

                    for (index in 0 until count) {
                        rollingBuffer[writeIndex] =
                            audioBuffer[index] / 32768.0f

                        writeIndex =
                            (writeIndex + 1) % WINDOW_SAMPLES

                        totalSamples++
                    }

                    if (totalSamples >= nextInferenceAt) {
                        // Copy the rolling buffer in chronological order.
                        val window = FloatArray(WINDOW_SAMPLES)

                        val firstPart =
                            WINDOW_SAMPLES - writeIndex

                        System.arraycopy(
                            rollingBuffer,
                            writeIndex,
                            window,
                            0,
                            firstPart
                        )

                        System.arraycopy(
                            rollingBuffer,
                            0,
                            window,
                            firstPart,
                            writeIndex
                        )

                        // Use the exact preprocessing verified against Python.
                        // Diagnose actual microphone audio before inference.
                        val windowRms = kotlin.math.sqrt(
                            window.sumOf { sample ->
                                sample.toDouble() * sample.toDouble()
                            } / window.size
                        )

                        val windowMin = window.minOrNull() ?: 0f
                        val windowMax = window.maxOrNull() ?: 0f

                        Log.i(
                            TAG,
                            "AUDIO DIAGNOSTICS: " +
                                    "RMS=$windowRms, " +
                                    "min=$windowMin, " +
                                    "max=$windowMax"
                        )

// Extract the verified Python-compatible features.
                        val features = featureExtractor.extract(window)

                        val featureMin = features.minOrNull() ?: 0f
                        val featureMax = features.maxOrNull() ?: 0f
                        val featureMean = features.average()

                        Log.i(
                            TAG,
                            "FEATURE DIAGNOSTICS: " +
                                    "min=$featureMin, " +
                                    "max=$featureMax, " +
                                    "mean=$featureMean, " +
                                    "first8=${features.take(8)}"
                        )

// Run actual TensorFlow Lite inference.
                        val probabilities = classifier.classify(features)

                        val bestIndex =
                            probabilities.indices.maxByOrNull {
                                probabilities[it]
                            } ?: continue

                        val confidence =
                            probabilities[bestIndex]

                        val label =
                            TFLiteSoundClassifier.LABELS[bestIndex]

                        val threshold =
                            settingsRepository.getSettings()
                                .confidenceThreshold
                                .coerceIn(0.0f, 1.0f)

                        val windowEnd =
                            System.currentTimeMillis()

                        val windowStart =
                            (windowEnd - 3000L).coerceAtLeast(0L)

                        val detectedType =
                            if (confidence >= threshold) {
                                SoundType.fromName(
                                    label.uppercase(Locale.US)
                                )
                            } else {
                                null
                            }

                        Log.d(
                            TAG,
                            "AI prediction: $label, " +
                                    "confidence=$confidence, " +
                                    "threshold=$threshold"
                        )

                        if (detectedType == null) {
                            flushPendingDetection()
                        } else {
                            val previous = pendingDetection

                            if (previous?.type == detectedType) {
                                previous.endTimestamp = windowEnd
                                previous.confidenceTotal += confidence
                                previous.predictionCount++
                            } else {
                                flushPendingDetection()

                                pendingDetection = PendingDetection(
                                    type = detectedType,
                                    startTimestamp = windowStart,
                                    endTimestamp = windowEnd,
                                    confidenceTotal = confidence,
                                    predictionCount = 1
                                )
                            }
                        }

                        nextInferenceAt +=
                            INFERENCE_HOP_SAMPLES
                    }
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                if (!stopping) {
                    Log.e(
                        TAG,
                        "AI audio monitoring failed.",
                        exception
                    )
                }

                stopMonitoring()

            } finally {
                // Save the last detection before the session is finished.
                withContext(NonCancellable) {
                    try {
                        flushPendingDetection()
                    } catch (exception: Exception) {
                        Log.e(
                            TAG,
                            "Could not save the final sound event.",
                            exception
                        )
                    }

                    try {
                        classifier?.close()
                    } catch (exception: Exception) {
                        Log.e(
                            TAG,
                            "Could not close the TFLite classifier.",
                            exception
                        )
                    }

                    try {
                        recorder?.stop()
                    } catch (_: Exception) {
                    }

                    try {
                        recorder?.release()
                    } catch (_: Exception) {
                    }

                    if (audioRecord === recorder) {
                        audioRecord = null
                    }

                    Log.i(TAG, "Audio capture stopped.")
                }
            }
        }
    }

    private fun stopMonitoring() {
        if (stopping) return
        stopping = true

        val jobToStop = captureJob
        captureJob = null

        // Stop the blocking AudioRecord.read() operation.
        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }

        serviceScope.launch {
            try {
                // Wait until the capture coroutine saves its final event.
                jobToStop?.cancelAndJoin()

                val sessionId = activeSessionId
                activeSessionId = null

                if (sessionId != null) {
                    sessionRepository.finishSession(
                        sessionId = sessionId,
                        endTime = System.currentTimeMillis()
                    )
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                Log.e(
                    TAG,
                    "Could not finish the monitoring session.",
                    exception
                )

            } finally {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    override fun onDestroy() {
        stopping = true

        captureJob?.cancel()
        captureJob = null

        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }

        try {
            audioRecord?.release()
        } catch (_: Exception) {
        }

        audioRecord = null

        serviceScope.cancel()

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
