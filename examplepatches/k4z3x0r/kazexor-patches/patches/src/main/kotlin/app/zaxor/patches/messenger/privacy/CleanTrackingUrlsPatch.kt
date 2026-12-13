/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/CleanTrackingUrlsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Strips fbclid/utm_* tracking parameters & unwraps l.facebook.com link shims

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.LINK_CLEANER_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

private const val BROWSER_LAUNCHER = "Lcom/facebook/messaging/browser/util/MessengerBrowserLauncher;"

@Suppress("unused")
val cleanTrackingUrlsPatch = bytecodePatch(
    name = "Clean tracking URLs",
    description = "Unwraps l.facebook.com / l.messenger.com link shims and strips fbclid, utm_*, igsh, si, and referral tracking parameters before opening clicked links. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CLEAN_TRACKING_URLS)
        val targets = LinkedHashSet<Pair<String, String>>()

        classDefByOrNull(BROWSER_LAUNCHER)?.let { cls ->
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V" || m.localRegisterCount() < 1) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size >= 3 && pts[0] == "Landroid/content/Context;" &&
                    pts[1] == "Landroid/net/Uri;" && pts[2] == FB_USER_SESSION
                ) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V" || m.localRegisterCount() < 1) continue
                if (m.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;", "Landroid/net/Uri;")) continue
                val strs = m.stringConstants()
                if ("InstagramLinkLauncher" in strs && "com.instagram.android" in strs) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }

        if (targets.isEmpty()) {
            throw PatchException("Messenger cleanTrackingUrls: Could not locate MessengerBrowserLauncher or InstagramLinkLauncher")
        }

        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
            val uriReg = m.parameterRegister(if (isStatic) 1 else 2)
            m.addInstructions(
                0,
                """
                    move-object/from16 v0, v$uriReg
                    invoke-static {v0}, $LINK_CLEANER_CLASS->cleanUri(Landroid/net/Uri;)Landroid/net/Uri;
                    move-result-object v0
                    move-object/from16 v$uriReg, v0
                """.trimIndent(),
            )
        }
    }
}
