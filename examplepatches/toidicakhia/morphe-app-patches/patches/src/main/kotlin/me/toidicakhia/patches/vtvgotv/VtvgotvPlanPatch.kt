package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.VTVGOTV_COMPATIBILITY

@Suppress("unused")
val vtvgotvBypassPlanChecksPatch = patch(
    name = "Bypass client-side plan checks",
    description = "Treats the account as subscribed for client-side preview quotas, source gating and premium prompts. Entitlements enforced by the VTV server are unchanged.",
    default = false,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)

    execute {
        // hasAnyActivePlan(): true when the local "plans" list is non-empty.
        HasAnyActivePlanFingerprint.matchSingle().method.returnEarly(true)

        // hasActivePlan(requiredPlanIds): true when any required plan matches.
        HasActivePlanListFingerprint.matchSingle().method.returnEarly(true)
    }
}
