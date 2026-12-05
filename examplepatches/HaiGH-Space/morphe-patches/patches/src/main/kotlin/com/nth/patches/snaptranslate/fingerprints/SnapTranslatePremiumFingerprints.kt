package com.nth.patches.snaptranslate.fingerprints

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Target fingerprints for Snap Translate Premium / VIP unlock & UI cleanup.
 */

/**
 * Fingerprint matching the centralized VIP status check method (returns boolean, contains "caocap" string).
 */
object SnapTranslateIsVipFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("caocap")
)

/**
 * Fingerprint matching the core Hawk preference getter: vh.p.a(Object, String): Object
 */
object SnapTranslateHawkGetFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/String;"),
    custom = { method, _ ->
        val instructions = try {
            method.implementation?.instructions?.toList().orEmpty()
        } catch (t: Throwable) {
            emptyList()
        }
        instructions.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference?.toString().orEmpty()
            ref.contains("com/orhanobut/hawk")
        }
    }
)

/**
 * Fingerprint matching MainActivity's onResume method (used to hide the top-bar VIP icon).
 */
object SnapTranslateMainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/tap_to_translate/snap_translate/domain/main/activitys/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList()
)

/**
 * Fingerprint matching MainActivity's F method (which launches the purchase dialog).
 */
object SnapTranslateShowPurchasePageFingerprint : Fingerprint(
    definingClass = "Lcom/tap_to_translate/snap_translate/domain/main/activitys/MainActivity;",
    name = "F",
    returnType = "V",
    parameters = emptyList()
)
