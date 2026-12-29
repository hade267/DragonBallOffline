package com.dragonball.offline.core

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.LinkedList
import java.util.Locale

object ModLog {
    private const val MAX_LINES = 200
    private val lines = LinkedList<String>()
    private val _entries = MutableStateFlow<List<String>>(emptyList())
    val entries: StateFlow<List<String>> = _entries.asStateFlow()

    @Volatile
    private var handlerInstalled = false
    @Volatile
    private var crashFile: File? = null

    @Synchronized
    fun log(msg: String) {
        try {
            Log.d("NRO_MOD", msg)
        } catch (_: Throwable) {
        }
        val ts = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(Date())
        lines.add("$ts $msg")
        while (lines.size > MAX_LINES) {
            lines.removeFirst()
        }
        _entries.value = lines.toList()
    }

    fun logError(tag: String, t: Throwable) {
        val sw = StringWriter()
        t.printStackTrace(PrintWriter(sw))
        log("[ERR:$tag] $sw")
    }

    @Synchronized
    fun clear() {
        lines.clear()
        _entries.value = emptyList()
        log("Log đã được xóa")
    }

    fun installCrashHandler(ctx: Context) {
        if (handlerInstalled) return
        handlerInstalled = true
        try {
            val file = File(ctx.filesDir, "mod_crash.log")
            crashFile = file
            val prev = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                try {
                    val sw = StringWriter()
                    sw.write("=== CRASH ${Date()} thread=${thread.name} ===\n")
                    throwable.printStackTrace(PrintWriter(sw))
                    file.writeText(sw.toString(), Charsets.UTF_8)
                } catch (_: Throwable) {
                }
                prev?.uncaughtException(thread, throwable)
            }
            log("CrashHandler installed")
        } catch (_: Throwable) {
        }
    }

    fun collectFullLog(ctx: Context): String {
        val sb = StringBuilder()
        sb.append("=== NRO OFFLINE MOD LOG ===\n")
        sb.append("Time: ").append(Date()).append("\n\n")

        sb.append("--- THREAD STACK TRACES ---\n")
        try {
            val all = Thread.getAllStackTraces()
            for ((thread, stack) in all) {
                sb.append("Thread[").append(thread.name).append("] state=").append(thread.state).append('\n')
                stack.take(15).forEach { el ->
                    sb.append("  at ").append(el.toString()).append('\n')
                }
            }
        } catch (t: Throwable) {
            sb.append("Failed thread dump: ").append(t).append('\n')
        }

        sb.append("\n--- MOD EVENTS ---\n")
        synchronized(this) {
            lines.forEach { sb.append(it).append('\n') }
        }

        try {
            val cf = crashFile ?: File(ctx.filesDir, "mod_crash.log")
            if (cf.exists() && cf.length() > 0) {
                sb.append("\n--- LAST CRASH FILE ---\n")
                sb.append(cf.readText(Charsets.UTF_8)).append('\n')
            }
        } catch (t: Throwable) {
            sb.append("Failed reading crash file: ").append(t).append('\n')
        }

        return sb.toString()
    }

    fun shareLog(ctx: Context) {
        try {
            var full = collectFullLog(ctx)
            if (full.length > 80_000) full = full.substring(0, 80_000)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "NRO Offline Full Log")
                putExtra(Intent.EXTRA_TEXT, full)
            }
            ctx.startActivity(Intent.createChooser(send, "Chia sẻ log game"))
        } catch (t: Throwable) {
            Toast.makeText(ctx, "Lỗi share log: ${t.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun copyLog(ctx: Context) {
        try {
            val full = collectFullLog(ctx)
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("nro_log", full))
            Toast.makeText(ctx, "Đã copy log (${full.length} ký tự)", Toast.LENGTH_SHORT).show()
        } catch (t: Throwable) {
            Toast.makeText(ctx, "Lỗi copy log: ${t.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
