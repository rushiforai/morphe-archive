/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/AnonymousStoriesPatch.kt
// Kotlin / Morphe Patcher 2.7 / View stories anonymously

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectRuntimeGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

private const val STORY_MARK_READ_TAG = "MontageMsysMarkReadHandler"

@Suppress("unused")
val anonymousStoriesPatch = bytecodePatch(
    name = "Incognito Story viewer mode",
    description = "Prevents Messenger from reporting Story views back to Meta servers. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.ANONYMOUS_STORIES)

        val targets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (method in cls.methods) {
                if (method.implementation == null || method.returnType != "V" || method.name == "<init>" || method.name == "<clinit>") {
                    continue
                }
                if (STORY_MARK_READ_TAG in method.stringConstants() && method.localRegisterCount() >= 1) {
                    targets.add(cls.type to method.hookId())
                }
            }
        }

        if (targets.isEmpty()) {
            throw PatchException("Messenger anonymousStories: Could not find MontageMsysMarkReadHandler mark-read methods")
        }

        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.injectRuntimeGuard("shouldHideStorySeen", "return-void")
        }
    }
}
