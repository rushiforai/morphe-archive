/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/OpenSettingsFromMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 / Long-press Chats logo or Menu title to open Messenger X0R Settings

package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SHORTCUT_SPEC =
    "com_facebook_messaging_navigation_home_tabs_plugins_interfaces_tabtoolbartitleshortcut_TabToolbarTitleShortcutHandlerInterfaceSpec"

@Suppress("unused")
val openSettingsFromMenuPatch = bytecodePatch(
    name = "Open settings from logo & menu",
    description = "Lets you long-press the top Chats wordmark or Menu header title to open the Messenger Aurora Control Hub directly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.OPEN_SETTINGS_FROM_MENU)
        val targets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                if (m.returnType != "V" || m.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;")) continue
                if (SHORTCUT_SPEC in m.stringConstants()) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }
        if (targets.isEmpty()) {
            throw PatchException("Messenger openSettingsFromMenu: Could not locate TabToolbarTitleShortcutHandler handlers")
        }
        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (!isParamRegisterClobbered(m, 1)) {
                insertSafeReturnVoidHook(
                    m,
                    "invoke-static/range {p1 .. p1}, $MEDIA_MENUS_CLASS->onLogoLongPressed(Landroid/content/Context;)V",
                    "MessengerOpenSettingsFromMenu",
                    1,
                )
            } else {
                m.addInstruction(
                    0,
                    "invoke-static/range {p1 .. p1}, $MEDIA_MENUS_CLASS->onLogoLongPressed(Landroid/content/Context;)V",
                )
            }
        }
    }
}
