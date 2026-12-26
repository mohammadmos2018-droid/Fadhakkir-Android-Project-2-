package com.fadhakkir.app.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.fadhakkir.app.MainActivity
import com.fadhakkir.app.R
import com.fadhakkir.app.data.AppSettings
import com.fadhakkir.app.data.NatureSound

object NatureSoundPlayer {
    private var mediaPlayer: MediaPlayer? = null

    fun playPreview(context: Context, sound: NatureSound) {
        stop()
        try {
            val uri = Uri.parse("android.resource://${context.packageName}/${sound.rawResId}")
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                setOnCompletionListener {
                    it.release()
                    if (mediaPlayer === it) mediaPlayer = null
                }
                prepare()
                start()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            stop()
        }
    }

    fun stop() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}

object NotificationHelper {

    private const val GENERAL_NOTIF_ID = 2101
    private const val CUSTOM_NOTIF_ID = 2102

    fun ensureDefaultChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        ensureChannel(
            context = context,
            isCustom = false,
            vibration = true,
            sound = false,
            silent = false,
            natureSound = NatureSound.WATER_DROP
        )
        ensureChannel(
            context = context,
            isCustom = true,
            vibration = true,
            sound = false,
            silent = false,
            natureSound = NatureSound.WATER_DROP
        )
    }

    private fun buildChannelId(
        isCustom: Boolean,
        vibration: Boolean,
        sound: Boolean,
        silent: Boolean,
        natureSound: NatureSound
    ): String {
        val prefix = if (isCustom) "fadhakkir_custom" else "fadhakkir_general"
        if (silent || (!vibration && !sound)) {
            return "${prefix}_silent_v21"
        }
        val vibPart = if (vibration) "vib1" else "vib0"
        val sndPart = if (sound) "snd_${natureSound.key}" else "snd0"
        return "${prefix}_${vibPart}_${sndPart}_v21"
    }

    private fun ensureChannel(
        context: Context,
        isCustom: Boolean,
        vibration: Boolean,
        sound: Boolean,
        silent: Boolean,
        natureSound: NatureSound
    ): String {
        val channelId = buildChannelId(isCustom, vibration, sound, silent, natureSound)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return channelId

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(channelId) != null) return channelId

        val effectiveSilent = silent || (!vibration && !sound)
        val channelName = buildString {
            append(if (isCustom) "الذكر المخصص" else "الأذكار الدورية")
            when {
                effectiveSilent -> append(" (صامت بدون مؤثرات)")
                sound && vibration -> append(" (${natureSound.titleAr} + اهتزاز)")
                sound -> append(" (${natureSound.titleAr})")
                else -> append(" (اهتزاز فقط)")
            }
        }

        val importance = when {
            effectiveSilent -> NotificationManager.IMPORTANCE_LOW
            isCustom -> NotificationManager.IMPORTANCE_HIGH
            else -> NotificationManager.IMPORTANCE_DEFAULT
        }

        val channel = NotificationChannel(channelId, channelName, importance).apply {
            description = if (isCustom) {
                "إشعارات الذكر المخصص بأصوات طبيعية هادئة أو اهتزاز أو وضع صامت"
            } else {
                "إشعارات الأذكار الدورية والمناسبات"
            }
            if (effectiveSilent) {
                setSound(null, null)
                enableVibration(false)
            } else {
                if (sound) {
                    val soundUri = Uri.parse("android.resource://${context.packageName}/${natureSound.rawResId}")
                    val attrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setSound(soundUri, attrs)
                } else {
                    setSound(null, null)
                }
                enableVibration(vibration)
                if (vibration) {
                    vibrationPattern = if (isCustom) {
                        longArrayOf(0, 140, 90, 180)
                    } else {
                        longArrayOf(0, 160)
                    }
                }
            }
        }
        nm.createNotificationChannel(channel)
        return channelId
    }

    @SuppressLint("MissingPermission")
    fun showDhikrNotification(
        context: Context,
        settings: AppSettings,
        isCustom: Boolean,
        title: String,
        body: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val vibration = if (isCustom) settings.customVibrationEnabled else settings.generalVibrationEnabled
        val sound = if (isCustom) settings.customSoundEnabled else settings.generalSoundEnabled
        val silent = if (isCustom) settings.customSilentMode else settings.generalSilentMode
        val natureSound = if (isCustom) settings.customNatureSound else settings.generalNatureSound
        val effectiveSilent = silent || (!vibration && !sound)

        val channelId = ensureChannel(context, isCustom, vibration, sound, silent, natureSound)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            if (isCustom) 202 else 201,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_dhikr)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)

        if (effectiveSilent) {
            builder.setSilent(true)
            builder.setPriority(NotificationCompat.PRIORITY_LOW)
        } else {
            builder.setPriority(
                if (isCustom) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT
            )
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                if (sound) {
                    val soundUri = Uri.parse("android.resource://${context.packageName}/${natureSound.rawResId}")
                    builder.setSound(soundUri)
                } else {
                    builder.setSound(null)
                }
                if (vibration) {
                    builder.setVibrate(
                        if (isCustom) longArrayOf(0, 140, 90, 180) else longArrayOf(0, 160)
                    )
                } else {
                    builder.setVibrate(longArrayOf(0))
                }
            }
        }

        try {
            NotificationManagerCompat.from(context).notify(
                if (isCustom) CUSTOM_NOTIF_ID else GENERAL_NOTIF_ID,
                builder.build()
            )
        } catch (_: SecurityException) {
        }
    }
}
