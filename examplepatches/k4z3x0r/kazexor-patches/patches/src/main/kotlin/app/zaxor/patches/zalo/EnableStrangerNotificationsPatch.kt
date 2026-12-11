/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/EnableStrangerNotificationsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor ZaloPolicyKernel stranger-notification binder

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private object StrangerBoxNotificationGateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("features@notification_config@out_app_noti@show_for_stranger_box")),
)

internal val enableStrangerNotificationsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.ENABLE_STRANGER_NOTIFICATIONS)
        check(StrangerBoxNotificationGateFingerprint.matchAll(1..1).size == 1)

        val method = StrangerBoxNotificationGateFingerprint.method
        ZaloPolicyKernel.bindBooleanOverrideEntry(
            method = method,
            helperClass = ZAXOR_EXTRAS,
            predicateMethod = "isStrangerNotificationsEnabled",
            overrideValue = true,
            labelName = "zaxor_stranger_orig",
        )

        registerHooks(PatchId.ENABLE_STRANGER_NOTIFICATIONS, method)
        attachZaxorSettings("attachStrangerNotifications")
    }
}
