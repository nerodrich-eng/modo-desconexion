package com.grupo7.modo

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ===== COLORES (los mismos de la app web). Cámbialos para ponerle tu sazón =====
val Coral = Color(0xFFFF6A4D)
val Lav = Color(0xFFB8A5F0)
val Mute = Color(0xFF9A8DAD)
val Line = Color(0xFF32283F)

@Composable
fun ModoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Coral, onPrimary = Color(0xFF17111F),
            background = Color(0xFF0F0B16), onBackground = Color(0xFFF1E7D8),
            surface = Color(0xFF17111F), onSurface = Color(0xFFF1E7D8),
            secondary = Lav
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content() }
    }
}

fun fmt(min: Int): String {
    val m = ((min % 1440) + 1440) % 1440
    val h = m / 60
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "%d:%02d %s".format(h12, m % 60, if (h >= 12) "p. m." else "a. m.")
}

fun accEnabled(c: Context): Boolean {
    val s = Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
    val cn = android.content.ComponentName(c, BlockerService::class.java)
    return s.contains(cn.flattenToString()) || s.contains(cn.flattenToShortString())
}

@Composable
fun BlockScreen(onHome: () -> Unit, onEmergency: () -> Unit) {
    val c = LocalContext.current
    Surface(Modifier.fillMaxSize(), color = Color.Black) {
        Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center) {
            Text("Hora de descansar", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(12.dp))
            Text(
                "Tu Modo Desconexión sigue activo hasta las ${fmt(Prefs.wake(c))}. Esa app puede esperar a mañana.",
                fontSize = 18.sp, color = Lav
            )
            Spacer(Modifier.height(32.dp))
            Button(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text("Volver al inicio") }
            TextButton(onClick = onEmergency, modifier = Modifier.fillMaxWidth()) {
                Text("Emergencia: desbloquear 5 minutos", color = Mute)
            }
        }
    }
}

@Composable
fun Stepper(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, color = Mute, fontSize = 14.sp)
            Text(fmt(value), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        }
        OutlinedButton(onClick = { onChange(value - 30) }) { Text("−30") }
        Spacer(Modifier.width(8.dp))
        OutlinedButton(onClick = { onChange(value + 30) }) { Text("+30") }
    }
}

@Composable
fun PermRow(title: String, ok: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(if (ok) "Listo" else "Falta dar permiso", color = if (ok) Lav else Coral, fontSize = 13.sp)
        }
        if (!ok) Button(onClick = onClick) { Text("Dar permiso") }
    }
}

@Composable
fun AppPicker(c: Context, onClose: () -> Unit) {
    val pm = c.packageManager
    val apps = remember {
        pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
            .distinctBy { it.first }
            .filter { it.first != c.packageName }
            .sortedBy { it.second.lowercase() }
    }
    val sel = remember { mutableStateListOf<String>().apply { addAll(Prefs.blocked(c)) } }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Apps a bloquear") },
        confirmButton = { TextButton(onClick = { Prefs.setBlocked(c, sel.toSet()); onClose() }) { Text("Guardar") } },
        text = {
            LazyColumn {
                items(apps) { app ->
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            if (app.first in sel) sel.remove(app.first) else sel.add(app.first)
                        }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = app.first in sel, onCheckedChange = null)
                        Spacer(Modifier.width(10.dp))
                        Text(app.second)
                    }
                }
            }
        }
    )
}

@Composable
fun MainScreen(tick: Int) {
    val c = LocalContext.current
    var meta by remember { mutableIntStateOf(Prefs.meta(c)) }
    var wake by remember { mutableIntStateOf(Prefs.wake(c)) }
    var sched by remember { mutableStateOf(Prefs.scheduled(c)) }
    var showApps by remember { mutableStateOf(false) }
    val active = remember(tick) { Prefs.active(c) }
    val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val dnd = remember(tick) { nm.isNotificationPolicyAccessGranted }
    val acc = remember(tick) { accEnabled(c) }
    val hist = remember(tick) { Prefs.history(c) }
    val streak = remember(tick) { Prefs.streak(c) }
    var activeNow by remember(tick) { mutableStateOf(active) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Modo Desconexión", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Text("🔥 $streak", fontSize = 20.sp, color = Coral, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(18.dp))
        Stepper("Te duermes a las", meta) { meta = ((it % 1440) + 1440) % 1440; Prefs.setMeta(c, meta); ModeController.schedule(c) }
        Stepper("Te despiertas a las", wake) { wake = ((it % 1440) + 1440) % 1440; Prefs.setWake(c, wake); ModeController.schedule(c) }
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Programar cada noche", fontWeight = FontWeight.SemiBold)
                Text("Se activa y se apaga solo a esas horas.", color = Mute, fontSize = 13.sp)
            }
            Switch(checked = sched, onCheckedChange = { sched = it; Prefs.setScheduled(c, it); ModeController.schedule(c) })
        }
        Button(
            onClick = {
                if (Prefs.active(c)) ModeController.stop(c, false) else ModeController.start(c, false)
                activeNow = Prefs.active(c)
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) { Text(if (activeNow) "Desactivar ahora" else "Activar ahora", fontSize = 17.sp) }
        if (activeNow) Text("Modo activo: ${Prefs.attempts(c)} intentos bloqueados esta noche.", color = Lav, modifier = Modifier.padding(top = 8.dp))

        HorizontalDivider(Modifier.padding(vertical = 20.dp), color = Line)
        Text("Permisos", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        PermRow("No molestar (silencia notificaciones)", dnd) {
            c.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }
        PermRow("Bloqueo de apps (servicio de accesibilidad)", acc) {
            c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        if (!acc) Text(
            "Si el servicio sale bloqueado: Ajustes → Apps → Modo Desconexión → menú ⋮ → «Permitir configuración restringida». Luego vuelve a Accesibilidad.",
            color = Mute, fontSize = 12.sp
        )
        OutlinedButton(onClick = { showApps = true }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Text("Elegir apps a bloquear (${Prefs.blocked(c).size})")
        }

        HorizontalDivider(Modifier.padding(vertical = 20.dp), color = Line)
        Text("Últimas 14 noches", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val cells = List(14 - hist.size) { -1 } + hist
            cells.forEach { v ->
                Box(Modifier.size(18.dp).clip(CircleShape).background(when (v) { 1 -> Lav; 0 -> Line; else -> Color(0xFF1E1729) }))
            }
        }
        Text("Lavanda: cumpliste. Oscuro: no.", color = Mute, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
    }
    if (showApps) AppPicker(c) { showApps = false }
}
