package com.rsounds.app

import android.app.Application
import android.content.Context
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RSoundsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DiagnosticsLog.record(this, "APP_START", "RSOUNDS started")
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            DiagnosticsLog.record(this, "FATAL_CRASH", "Uncaught exception on thread " + thread.name, error)
            previous?.uncaughtException(thread, error)
        }
    }
}

object DiagnosticsLog {
    private const val PREFS = "rsounds_diagnostics"
    private const val KEY_EVENTS = "events"
    private const val MAX_EVENTS = 40

    @Synchronized
    fun record(context: Context, code: String, message: String, error: Throwable? = null) {
        try {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            val detail = error?.let { "\n" + it.javaClass.simpleName + ": " + it.message + "\n" + Log.getStackTraceString(it) } ?: ""
            val entry = "[" + time + "] " + code + ": " + message + detail
            val events = prefs.getString(KEY_EVENTS, "").orEmpty().split("\n---\n").filter { it.isNotBlank() }.toMutableList()
            events.add(0, entry)
            prefs.edit().putString(KEY_EVENTS, events.take(MAX_EVENTS).joinToString("\n---\n")).commit()
            Log.e("RSOUNDS-Diagnostics", entry)
        } catch (_: Exception) { }
    }

    fun read(context: Context): List<String> = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_EVENTS, "").orEmpty().split("\n---\n").filter { it.isNotBlank() }
    fun clear(context: Context) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_EVENTS).apply() }
}
