package com.nth.patches.overdrop.pro

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for Overdrop - Weather & Widgets (widget.dd.com.overdrop.free).
 */

// Matches EntitlementState.toString() method containing "EntitlementState(adapty="
internal object OverdropEntitlementStateFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("EntitlementState(adapty=")
)
