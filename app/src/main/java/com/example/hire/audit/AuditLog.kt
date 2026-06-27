package com.example.hire.audit

import android.content.Context
import org.json.JSONObject
import java.io.File

/**
 * Append-only decision log for the hires. One JSON object per line.
 * It records numbers and ids only: never an image.
 */
class AuditLog(context: Context) {
    private val dir = File(context.filesDir, "audit").apply { mkdirs() }
    private val current = File(dir, "decisions.jsonl")
    private val previous = File(dir, "decisions.1.jsonl")

    @Synchronized
    fun record(personId: Long?, similarity: Float, liveness: Float, outcome: String) {
        rotateIfLarge()
        val line = JSONObject()
            .put("t", System.currentTimeMillis())
            .put("person", personId ?: JSONObject.NULL)
            .put("sim", "%.3f".format(similarity))
            .put("live", "%.3f".format(liveness))
            .put("outcome", outcome)
            .toString()
        current.appendText(line + "\n")
    }

    @Synchronized
    fun recent(n: Int = 30): List<String> =
        if (current.exists()) current.readLines().takeLast(n).reversed() else emptyList()

    /** Drops lines older than [days]. Returns how many were removed. */
    @Synchronized
    fun purgeOlderThan(days: Int): Int {
        if (!current.exists()) return 0
        val cutoff = System.currentTimeMillis() - days * 86_400_000L
        val lines = current.readLines()
        val keep = lines.filter { runCatching { JSONObject(it).getLong("t") >= cutoff }.getOrDefault(false) }
        current.writeText(keep.joinToString("\n") + if (keep.isEmpty()) "" else "\n")
        if (previous.exists() && previous.lastModified() < cutoff) previous.delete()
        return lines.size - keep.size
    }

    private fun rotateIfLarge() {
        if (current.exists() && current.length() > MAX_BYTES) {
            previous.delete()
            current.renameTo(previous)
        }
    }

    companion object {
        private const val MAX_BYTES = 512 * 1024L
    }
}
