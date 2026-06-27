package com.example.hire.audit

import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.facesdk.facerecognitionsdk.kit.FaceEngine
import com.facesdk.facerecognitionsdk.kit.FaceGallery
import com.facesdk.facerecognitionsdk.kit.IdentifyOutcome
import com.facesdk.facerecognitionsdk.kit.ImageUtils

class MainActivity : AppCompatActivity() {
    private val log by lazy { AuditLog(this) }
    private val status by lazy { label("Pick a photo to identify.") }
    private val history by lazy { label() }

    private val pick = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { identify(ImageUtils.decodeUri(this, it)) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            screen(
                label("New-hire onboarding"),
                button("Identify a photo") { pick.launch("image/*") },
                button("Purge entries older than 30 days") {
                    val removed = log.purgeOlderThan(30)
                    status.text = "Removed $removed"
                    refresh()
                },
                status,
                history,
            )
        )
        refresh()
    }

    private fun identify(photo: android.graphics.Bitmap) {
        FaceEngine.worker.execute {
            val gallery = FaceGallery.get(applicationContext)
            val text = when (val o = gallery.identify(photo, Policy.limits, livenessOn = true)) {
                is IdentifyOutcome.Rejected -> { log.record(null, 0f, 0f, "rejected:${o.reason}"); "Rejected: ${o.reason}" }
                is IdentifyOutcome.Done -> {
                    val best = o.result.primary?.best
                    val ok = best != null && Policy.limits.matches(best.similarity)
                    log.record(if (ok) best?.id else null, best?.similarity ?: 0f, 0f, if (ok) "match" else "no_match")
                    if (ok) "Match: ${best?.name}" else "No match"
                }
            }
            runOnUiThread { status.text = text; refresh() }
        }
    }

    private fun refresh() { history.text = log.recent().joinToString("\n").ifBlank { "No entries yet." } }
}
