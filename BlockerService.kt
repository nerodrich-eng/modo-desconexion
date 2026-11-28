package com.grupo7.modo

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/** Detecta qué app abres. Si el modo está activo y la app está en la lista, muestra la pantalla de descanso. */
class BlockerService : AccessibilityService() {
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (e?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = e.packageName?.toString() ?: return
        val c = applicationContext
        if (!Prefs.active(c)) return
        if (System.currentTimeMillis() < Prefs.unlockUntil(c)) return
        if (pkg !in Prefs.blocked(c)) return
        startActivity(
            Intent(c, BlockActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
    }

    override fun onInterrupt() {}
}
