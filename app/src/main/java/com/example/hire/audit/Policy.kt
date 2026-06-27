package com.example.hire.audit

import com.facesdk.facerecognitionsdk.kit.FaceLimits

/**
 * New-hire onboarding: the numbers that decide what counts as a pass.
 * These are starting points. Tune them on photos from the devices you will really use.
 */
object Policy {
    const val MATCH = 0.80f
    const val LIVENESS = 0.55f
    const val COOLDOWN_SEC = 10
    const val MAX_FAILS = 3
    const val FRAME_GAP_MS = 600L
    const val NOUN = "hire"
    const val ID_LABEL = "employee no."

    val limits = FaceLimits(match = MATCH, liveness = LIVENESS)
}
