package com.sandhya.app.alarm

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sandhya.app.MainActivity
import com.sandhya.app.R
import com.sandhya.app.astro.PLACES
import com.sandhya.app.astro.PanchangEngine
import com.sandhya.app.data.Alarm
import com.sandhya.app.data.SONGS
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object AlarmScheduler {
    const val CH_ALARM = "sandhya_alarms"
    const val CH_FESTIVAL = "sandhya_festivals"
    private const val FESTIVAL_BASE = 50_000

    fun ensureChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH_ALARM, "Spiritual alarms", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Wake-up and sandhya alarms"
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            enableVibration(true)
        })
        nm.createNotificationChannel(NotificationChannel(CH_FESTIVAL, "Festival reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Morning reminders for festivals and vrats"
        })
    }

    fun canExact(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 31 || ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    /** Next fire time for an alarm: today/tomorrow for one-off, else the next matching weekday. */
    fun nextTrigger(a: Alarm, now: LocalDateTime = LocalDateTime.now()): LocalDateTime {
        val time = LocalTime.of(a.hour, a.minute)
        for (i in 0..7) {
            val d = now.toLocalDate().plusDays(i.toLong())
            val at = d.atTime(time)
            if (!at.isAfter(now)) continue
            if (a.days.isEmpty() || d.dayOfWeek.value in a.days) return at
        }
        return now.toLocalDate().plusDays(1).atTime(time)
    }

    private fun pending(ctx: Context, id: Int, intent: Intent? = null): PendingIntent =
        PendingIntent.getBroadcast(ctx, id, intent ?: Intent(ctx, AlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun setAt(ctx: Context, id: Int, millis: Long, intent: Intent, exact: Boolean) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val pi = pending(ctx, id, intent)
        try {
            if (exact && canExact(ctx)) {
                val show = PendingIntent.getActivity(ctx, id, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
                am.setAlarmClock(AlarmManager.AlarmClockInfo(millis, show), pi)
            } else {
                am.setWindow(AlarmManager.RTC_WAKEUP, millis, 5 * 60_000L, pi)
            }
        } catch (_: SecurityException) {
            am.setWindow(AlarmManager.RTC_WAKEUP, millis, 5 * 60_000L, pi)
        }
    }

    fun schedule(ctx: Context, a: Alarm) {
        cancel(ctx, a.id)
        if (!a.enabled) return
        val at = nextTrigger(a).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = Intent(ctx, AlarmReceiver::class.java).putExtra("type", "alarm").putExtra("id", a.id)
        setAt(ctx, a.id, at, intent, exact = true)
    }

    fun cancel(ctx: Context, id: Int) {
        ctx.getSystemService(AlarmManager::class.java).cancel(pending(ctx, id))
    }

    /** Re-reads saved alarms (used after reboot and after an alarm fires). */
    fun loadAlarms(ctx: Context): List<Alarm> {
        val s = ctx.getSharedPreferences("sandhya", Context.MODE_PRIVATE).getString("alarms", null) ?: return emptyList()
        val arr = JSONArray(s)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i); val d = o.optJSONArray("days")
            Alarm(o.getInt("id"), o.getInt("hour"), o.getInt("minute"), o.optString("label"), o.optString("songId"),
                if (d == null) emptySet() else List(d.length()) { d.getInt(it) }.toSet(), o.optBoolean("enabled", true))
        }
    }

    fun rescheduleAll(ctx: Context) {
        loadAlarms(ctx).forEach { schedule(ctx, it) }
        val settings = ctx.getSharedPreferences("sandhya", Context.MODE_PRIVATE).getString("settings", null)?.let { JSONObject(it) }
        if (settings?.optBoolean("festivalReminders") == true) {
            val place = PLACES.firstOrNull { it.id == settings.optString("placeId") } ?: PLACES.first()
            syncFestivalReminders(ctx, PanchangEngine(place), true)
        }
    }

    /** Schedules a 6:30 AM reminder for each festival/vrat in the next 30 days. */
    fun syncFestivalReminders(ctx: Context, engine: PanchangEngine, on: Boolean) {
        for (i in 0 until 40) cancel(ctx, FESTIVAL_BASE + i)
        if (!on) return
        Thread {
            val upcoming = engine.upcoming(LocalDate.now().plusDays(1), 30)
                .filter { it.kind != com.sandhya.app.astro.ObsKind.MONTHLY || it.fasting }
                .groupBy { it.date }.entries.take(40)
            upcoming.forEachIndexed { i, (date, list) ->
                val at = date.atTime(6, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                val intent = Intent(ctx, AlarmReceiver::class.java).putExtra("type", "festival").putExtra("id", FESTIVAL_BASE + i)
                    .putExtra("title", list.joinToString(" · ") { it.name }).putExtra("text", list.first().description)
                setAt(ctx, FESTIVAL_BASE + i, at, intent, exact = false)
            }
        }.start()
    }

    fun notify(ctx: Context, id: Int, channel: String, title: String, text: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val open = PendingIntent.getActivity(ctx, id, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_om)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(if (channel == CH_ALARM) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setPriority(if (channel == CH_ALARM) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(ctx).notify(id, n)
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        AlarmScheduler.ensureChannels(ctx)
        val id = intent.getIntExtra("id", 0)
        when (intent.getStringExtra("type")) {
            "alarm" -> {
                val a = AlarmScheduler.loadAlarms(ctx).firstOrNull { it.id == id } ?: return
                val song = SONGS.firstOrNull { it.id == a.songId }?.title ?: "Sandhya"
                AlarmScheduler.notify(ctx, id, AlarmScheduler.CH_ALARM, "ॐ  ${a.label.ifBlank { "Time to rise" }}", "$song — tap to begin your morning in Sandhya.")
                if (a.days.isNotEmpty()) AlarmScheduler.schedule(ctx, a)
            }
            "festival" -> AlarmScheduler.notify(ctx, id, AlarmScheduler.CH_FESTIVAL,
                intent.getStringExtra("title") ?: "Today in Sandhya", intent.getStringExtra("text") ?: "")
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED") {
            AlarmScheduler.rescheduleAll(ctx)
        }
    }
}
