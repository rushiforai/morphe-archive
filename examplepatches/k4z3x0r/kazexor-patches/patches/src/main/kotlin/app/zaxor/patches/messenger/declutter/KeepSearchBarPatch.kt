/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/KeepSearchBarPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.allResolvedStrings
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectStaticGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.redexStringTables
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SEARCH_BTN_PLUGIN =
    "com.facebook.messaging.search.plugins.toolbarbutton.searchbutton.InboxSearchToolbarButtonImplementation"

@Suppress("unused")
val keepSearchBarPatch = bytecodePatch(
    name = "Pin inbox search bar permanently",
    description = "Keeps the full search bar at the top of your chat list instead of collapsing it into a toolbar icon (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.KEEP_SEARCH_BAR)
        val tables = redexStringTables()

        var flagHelperRef: MethodReference? = null
        classDefForEach { cls ->
            if (flagHelperRef != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null) continue
                if (SEARCH_BTN_PLUGIN !in m.allResolvedStrings(tables)) continue
                for (ins in m.implementation!!.instructions) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.returnType == "Z" &&
                        ref.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION)
                    ) {
                        val calleeCls = classDefByOrNull(ref.definingClass) ?: continue
                        val callee = calleeCls.methods.firstOrNull {
                            it.name == ref.name && it.returnType == "Z" &&
                                it.parameterTypes.map { p -> p.toString() } == listOf(FB_USER_SESSION) &&
                                it.implementation != null
                        } ?: continue
                        if (callee.implementation!!.instructions.any { it.opcode == Opcode.CONST_WIDE }) {
                            flagHelperRef = ref
                            break
                        }
                    }
                }
            }
        }
        val ref = flagHelperRef
            ?: throw PatchException("Messenger keepSearchBar: Could not locate InboxSearchToolbarButtonImplementation flag helper")

        val helperCls = mutableClassDefBy(ref.definingClass)
        val helperMethod = helperCls.methods.first {
            it.name == ref.name && it.returnType == "Z" &&
                it.parameterTypes.map { p -> p.toString() } == listOf(FB_USER_SESSION)
        }
        if (helperMethod.localRegisterCount() < 1) {
            throw PatchException("Messenger keepSearchBar: Helper needs >= 1 local register")
        }
        helperMethod.injectStaticGuard(APPEARANCE_NAV_CLASS, "shouldKeepSearchBar", "const/4 v0, 0x0\nreturn v0")
    }
}
