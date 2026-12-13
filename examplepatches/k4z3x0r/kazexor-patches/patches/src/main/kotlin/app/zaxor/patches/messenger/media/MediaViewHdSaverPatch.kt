/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/MediaViewHdSaverPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room MediaView One-Tap HD Saver

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_HD_SAVER_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_VIEW_FRAGMENT_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import com.android.tools.smali.dexlib2.AccessFlags

private const val MEDIA_MESSAGE_ITEM_TYPE = "Lcom/facebook/messaging/photos/service/MediaMessageItem;"

@Suppress("unused")
val mediaViewHdSaverPatch = bytecodePatch(
    name = "MediaView one-tap HD saver",
    description = "Adds a floating HD download button inside Messenger's fullscreen media viewer to save original photos and videos directly to Download/Zaxor/Messenger/ without root. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.MEDIA_VIEW_HD_SAVER)
        val fragCls = classDefByOrNull(MEDIA_VIEW_FRAGMENT_CLASS)
            ?: throw PatchException("Messenger mediaViewHdSaver: Missing $MEDIA_VIEW_FRAGMENT_CLASS")
        val mutCls = mutableClassDefBy(fragCls)

        val onViewCreated = mutCls.methods.firstOrNull { m ->
            m.name == "onViewCreated" &&
                m.implementation != null &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        } ?: throw PatchException("Messenger mediaViewHdSaver: Missing MediaViewFragment.onViewCreated")

        val p0 = onViewCreated.parameterRegister(0)
        val p1 = onViewCreated.parameterRegister(1)
        if (p1 != p0 + 1) {
            throw PatchException("Messenger mediaViewHdSaver: Unexpected onViewCreated register layout")
        }
        onViewCreated.addInstructions(
            0,
            "invoke-static/range {v$p0 .. v$p1}, $MEDIA_HD_SAVER_CLASS->onMediaViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
        )

        mutCls.methods.firstOrNull { m ->
            m.name == "onDestroyView" && m.implementation != null && m.parameterTypes.isEmpty()
        }?.let { onDestroy ->
            val d0 = onDestroy.parameterRegister(0)
            onDestroy.addInstructions(
                0,
                "invoke-static/range {v$d0 .. v$d0}, $MEDIA_HD_SAVER_CLASS->onMediaViewDestroyed(Ljava/lang/Object;)V",
            )
        }

        // Hook static active-item updaters (MediaViewFragment, MediaMessageItem) -> V
        for (m in mutCls.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null || m.returnType != "V") continue
            if (m.parameterTypes.map { it.toString() } == listOf(MEDIA_VIEW_FRAGMENT_CLASS, MEDIA_MESSAGE_ITEM_TYPE)) {
                val r0 = m.parameterRegister(0)
                val r1 = m.parameterRegister(1)
                if (r1 == r0 + 1) {
                    m.addInstructions(
                        0,
                        "invoke-static/range {v$r0 .. v$r1}, $MEDIA_HD_SAVER_CLASS->onActiveMediaItemChanged(Ljava/lang/Object;Ljava/lang/Object;)V",
                    )
                }
            }
        }
    }
}
