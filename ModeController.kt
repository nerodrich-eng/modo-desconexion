package com.grupo7.modo

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/** Enciende y apaga el Modo Desconexión: No molestar + bloqueo de apps + alarmas de la noche. */
object ModeController {
    private fun nm(c: Context) = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun start(c: Context, auto: Boolean) {
        if (Prefs.active(c)) return
        Prefs.setActive(c, true)
        Prefs.setAuto(c, auto)
        Prefs.setUnlockUntil(c, 0L)
        Prefs.resetNight(c)
        val n = nm(c)
        if (n.isNotificationPolicyAccessGranted) {
            n.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALARMS)
        }
    }

    fun stop(c: Context, completed: Boolean) {
        if (!Prefs.active(c)) return
        Prefs.setActive(c, false)
        if (Prefs.auto(c)) Prefs.pushNight(c, completed && Prefs.emergencies(c) == 0)
        val n = nm(c)
        if (n.isNotificationPolicyAccessGranted) {
            n.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
        }
    }

    private fun trigger(minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, minute / 60)
            set(Calendar.MINUTE, minute % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }

    private fun pi(c: Context, code: Int, act: String): PendingIntent =
        PendingIntent.getBroadcast(
            c, code, Intent(c, AlarmReceiver::class.java).setAction(act),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun inWindow(c: Context): Boolean {
        val now = Calendar.getInstance()
        val m = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val a = Prefs.meta(c)
        val b = Prefs.wake(c)
        return if (a <= b) m in a until b else (m >= a || m < b)
    }

    /** Programa (o cancela) el inicio y el fin de la noche. */
    fun schedule(c: Context) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi(c, 1, "START"))
        am.cancel(pi(c, 2, "END"))
        if (!Prefs.scheduled(c)) return
        val show = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        am.setAlarmClock(AlarmManager.AlarmClockInfo(trigger(Prefs.meta(c)), show), pi(c, 1, "START"))
        am.setAlarmClock(AlarmManager.AlarmClockInfo(trigger(Prefs.wake(c)), show), pi(c, 2, "END"))
        if (inWindow(c)) start(c, true)
    }
}
