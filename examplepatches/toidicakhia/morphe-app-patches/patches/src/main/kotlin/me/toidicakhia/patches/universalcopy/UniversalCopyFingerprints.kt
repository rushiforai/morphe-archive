package me.toidicakhia.patches.universalcopy

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Entitlement check shared by every activity. It reads the Play Billing
 * purchase list, persists the premium status and updates the activity UI.
 * The class name is obfuscated, so match it by the preference keys.
 */
internal object PlusStatusCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("uc_premium_status", "uc_premium_confirmed_at")
)
