package com.nth.patches.duolingo.fingerprints.misc

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprint matching com.duolingo.data.session.state.RampupTimerState$Paused
 */
object DuolingoRampUpPausedFingerprint : Fingerprint(
    definingClass = "Lcom/duolingo/data/session/state/RampupTimerState\$Paused;"
)

/**
 * Target fingerprint matching com.duolingo.data.session.state.RampupTimerState$Tick
 */
object DuolingoRampUpTickFingerprint : Fingerprint(
    definingClass = "Lcom/duolingo/data/session/state/RampupTimerState\$Tick;"
)
