package com.grupo7.modo

import android.content.Context

/** Aquí se guarda todo lo del usuario. Minutos = minutos desde las 00:00 (ej. 12:30 a. m. = 30). */
object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("modo", Context.MODE_PRIVATE)

    /** Apps que se bloquean por defecto. Cámbialas o usa el botón "Elegir apps". */
    val DEFAULT_BLOCKED = setOf(
        "com.instagram.android", "com.zhiliaoapp.musically", "com.ss.android.ugc.trill",
        "com.google.android.youtube", "com.facebook.katana", "com.twitter.android",
        "com.snapchat.android", "com.netflix.mediaclient", "com.reddit.frontpage",
        "org.telegram.messenger"
    )

    fun meta(c: Context) = sp(c).getInt("meta", 30)
    fun setMeta(c: Context, v: Int) = sp(c).edit().putInt("meta", ((v % 1440) + 1440) % 1440).apply()
    fun wake(c: Context) = sp(c).getInt("wake", 390)
    fun setWake(c: Context, v: Int) = sp(c).edit().putInt("wake", ((v % 1440) + 1440) % 1440).apply()
    fun scheduled(c: Context) = sp(c).getBoolean("sched", false)
    fun setScheduled(c: Context, v: Boolean) = sp(c).edit().putBoolean("sched", v).apply()
    fun active(c: Context) = sp(c).getBoolean("active", false)
    fun setActive(c: Context, v: Boolean) = sp(c).edit().putBoolean("active", v).apply()
    fun auto(c: Context) = sp(c).getBoolean("auto", false)
    fun setAuto(c: Context, v: Boolean) = sp(c).edit().putBoolean("auto", v).apply()
    fun unlockUntil(c: Context) = sp(c).getLong("unlock", 0L)
    fun setUnlockUntil(c: Context, v: Long) = sp(c).edit().putLong("unlock", v).apply()
    fun blocked(c: Context): Set<String> = sp(c).getStringSet("blocked", DEFAULT_BLOCKED) ?: DEFAULT_BLOCKED
    fun setBlocked(c: Context, v: Set<String>) = sp(c).edit().putStringSet("blocked", v).apply()

    fun attempts(c: Context) = sp(c).getInt("attempts", 0)
    fun addAttempt(c: Context) = sp(c).edit().putInt("attempts", attempts(c) + 1).apply()
    fun emergencies(c: Context) = sp(c).getInt("emerg", 0)
    fun addEmergency(c: Context) = sp(c).edit().putInt("emerg", emergencies(c) + 1).apply()
    fun resetNight(c: Context) = sp(c).edit().putInt("attempts", 0).putInt("emerg", 0).apply()

    /** Últimas 14 noches: 1 = cumpliste, 0 = no. */
    fun history(c: Context): List<Int> {
        val s = sp(c).getString("hist", "") ?: ""
        return if (s.isEmpty()) emptyList() else s.split(",").map { it.toInt() }
    }
    fun pushNight(c: Context, ok: Boolean) {
        val h = (history(c) + (if (ok) 1 else 0)).takeLast(14)
        sp(c).edit().putString("hist", h.joinToString(",")).apply()
    }
    fun streak(c: Context): Int {
        var n = 0
        for (v in history(c).reversed()) { if (v == 1) n++ else break }
        return n
    }
}
