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
import com.sandhya.app.astro.PanchangEngine
import com.sandhya.app.data.Alarm
import com.sandhya.app.data.SONGS
import com.sandhya.app.data.engineFor
import org.json.JSONArray
import com.sandhya.app.l10n.Fmt
import com.sandhya.app.l10n.Lang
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
        val r = Lang.resources(ctx) // re-creating a channel renames it, so the names follow the app language
        nm.createNotificationChannel(NotificationChannel(CH_ALARM, r.getString(R.string.ch_alarms), NotificationManager.IMPORTANCE_HIGH).apply {
            description = r.getString(R.string.ch_alarms_desc)
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            enableVibration(true)
        })
        nm.createNotificationChannel(NotificationChannel(CH_FESTIVAL, r.getString(R.string.ch_festivals), NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = r.getString(R.string.ch_festivals_desc)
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
            syncFestivalReminders(ctx, engineFor(settings), true)
        }
    }

    /** Schedules a 6:30 AM reminder for each festival/vrat in the next 30 days. */
    fun syncFestivalReminders(ctx: Context, engine: PanchangEngine, on: Boolean) {
        for (i in 0 until 40) cancel(ctx, FESTIVAL_BASE + i)
        if (!on) return
        Thread {
            val r = Lang.resources(ctx)
            val upcoming = remindable(engine.upcoming(LocalDate.now().plusDays(1), 30)).groupBy { it.date }.entries.take(40)
            upcoming.forEachIndexed { i, (date, list) ->
                val at = date.atTime(6, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                // Text is re-resolved in the current language when the reminder fires; these extras are the fallback.
                val intent = Intent(ctx, AlarmReceiver::class.java).putExtra("type", "festival").putExtra("id", FESTIVAL_BASE + i)
                    .putExtra("date", date.toString())
                    .putExtra("title", list.joinToString(" · ") { it.name.resolve(r) }).putExtra("text", list.first().description.resolve(r))
                setAt(ctx, FESTIVAL_BASE + i, at, intent, exact = false)
            }
        }.start()
    }

    fun remindable(list: List<com.sandhya.app.astro.Observance>) =
        list.filter { (it.kind != com.sandhya.app.astro.ObsKind.MONTHLY || it.fasting) && it.kind != com.sandhya.app.astro.ObsKind.CIVIC }

    /** Title and text for a festival reminder on [date], in the app's current language. */
    fun festivalText(ctx: Context, date: LocalDate): Pair<String, String>? {
        val settings = ctx.getSharedPreferences("sandhya", Context.MODE_PRIVATE).getString("settings", null)?.let { JSONObject(it) }
        val list = remindable(engineFor(settings).day(date).observances).ifEmpty { return null }
        val r = Lang.resources(ctx)
        val first = list.first()
        val moonrise = list.firstNotNullOfOrNull { it.moonrise }?.let { " " + r.getString(R.string.moonrise_at, Fmt.time(it, r.configuration.locales[0])) + "." } ?: ""
        return list.joinToString(" · ") { it.name.resolve(r) } to first.description.resolve(r) + moonrise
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
                val r = Lang.resources(ctx)
                val song = SONGS.firstOrNull { it.id == a.songId }?.let { r.getString(it.title) } ?: "Sandhya"
                AlarmScheduler.notify(ctx, id, AlarmScheduler.CH_ALARM, "ॐ  ${a.label.ifBlank { r.getString(R.string.notif_rise) }}",
                    r.getString(R.string.notif_alarm_body, song))
                if (a.days.isNotEmpty()) AlarmScheduler.schedule(ctx, a)
            }
            "festival" -> {
                val pending = goAsync()
                Thread {
                    try {
                        val fresh = intent.getStringExtra("date")?.let { d ->
                            runCatching { AlarmScheduler.festivalText(ctx, LocalDate.parse(d)) }.getOrNull()
                        }
                        AlarmScheduler.notify(ctx, id, AlarmScheduler.CH_FESTIVAL,
                            fresh?.first ?: intent.getStringExtra("title") ?: Lang.resources(ctx).getString(R.string.notif_today),
                            fresh?.second ?: intent.getStringExtra("text") ?: "")
                    } finally { pending.finish() }
                }.start()
            }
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
