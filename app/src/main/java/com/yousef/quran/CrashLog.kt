package com.yousef.quran

import android.app.Application
import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.system.exitProcess

// Installed at start-up. An uncaught crash is written to a file in the app's private storage, then the normal crash handling runs.
// The next launch shows the text in a dialog (see QuranApp in MainActivity.kt), so it can be copied.
class QuranApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { CrashLog.write(this@QuranApplication, thread, error) }
            if (previous != null) previous.uncaughtException(thread, error) else exitProcess(2)
        }
    }
}

object CrashLog {
    private const val FILE_NAME = "crash.log"
    private const val MAX_CHARS = 60_000

    fun write(context: Context, thread: Thread, error: Throwable) {
        val trace = StringWriter().also { error.printStackTrace(PrintWriter(it)) }.toString()
        File(context.filesDir, FILE_NAME).writeText("Thread: ${thread.name}\n" + trace.take(MAX_CHARS), Charsets.UTF_8)
    }

    fun read(context: Context): String? = runCatching {
        File(context.filesDir, FILE_NAME).takeIf { it.isFile }?.readText(Charsets.UTF_8)?.takeIf { it.isNotBlank() }
    }.getOrNull()

    fun clear(context: Context) {
        runCatching { File(context.filesDir, FILE_NAME).delete() }
    }
}
