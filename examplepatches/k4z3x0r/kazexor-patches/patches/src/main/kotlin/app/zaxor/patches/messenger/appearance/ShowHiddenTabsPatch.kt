// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/ShowHiddenTabsPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureTabConfigHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val showMenuTabPatch = bytecodePatch(
    name = "Show Menu tab",
    description = "Restores the dedicated Menu tab in the bottom navigation bar using zero hardcoded MobileConfig IDs. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SHOW_MENU_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger showMenuTab: Could not locate MessengerTabConfigurationCreator")
        }

        var creatorMethod: Pair<String, String>? = null
        classDefForEach { cls ->
            if (creatorMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.implementation != null &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", FB_USER_SESSION) &&
                    "MessengerTabConfigurationCreator.createTabConfiguration" in m.stringConstants()
                ) {
                    creatorMethod = cls.type to m.hookId()
                    break
                }
            }
        }
        val cmPair = creatorMethod ?: return@execute
        val cm = classDefByOrNull(cmPair.first)?.methods?.firstOrNull { it.hookId() == cmPair.second } ?: return@execute

        val visited = HashSet<String>()
        val queue = ArrayDeque<MethodReference>()
        cm.implementation?.instructions?.forEach { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
            if (ref.returnType == "Z" && ref.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION)) {
                queue.add(ref)
            }
        }

        var visitedCount = 0
        var menuGateHooked = false
        while (queue.isNotEmpty() && visitedCount < 64) {
            val ref = queue.removeFirst()
            val key = "${ref.definingClass}->${ref.name}"
            if (!visited.add(key)) continue
            visitedCount++
            val cls = classDefByOrNull(ref.definingClass) ?: continue
            val cand = cls.methods.firstOrNull {
                it.name == ref.name && it.returnType == "Z" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(FB_USER_SESSION) &&
                    it.implementation != null
            } ?: continue
            val code = cand.implementation!!.instructions.toList()
            val wideCount = code.count { it.opcode == Opcode.CONST_WIDE }
            if (wideCount >= 2 && code.size <= 32) {
                val mut = mutableClassDefBy(cls).methods.first { it.hookId() == cand.hookId() }
                for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                    val reg = (code[retIdx] as OneRegisterInstruction).registerA
                    mut.replaceInstruction(
                        retIdx,
                        "invoke-static/range {v$reg .. v$reg}, $APPEARANCE_NAV_CLASS->shouldShowMenuTab(Z)Z",
                    )
                    mut.addInstructions(
                        retIdx + 1,
                        """
                            move-result v$reg
                            return v$reg
                        """.trimIndent(),
                    )
                }
                menuGateHooked = true
                break
            }
            for (ins in code) {
                val nextRef = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (nextRef.returnType == "Z" && nextRef.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION)) {
                    queue.add(nextRef)
                }
            }
        }
        if (!menuGateHooked) {
            throw PatchException("Messenger showMenuTab: Could not locate 2-flag Menu-tab gate via BFS")
        }
    }
}

@Suppress("unused")
val showPeopleTabPatch = bytecodePatch(
    name = "Show People tab",
    description = "Adds the classic People contacts tab back into Messenger's bottom navigation bar. [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SHOW_PEOPLE_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger showPeopleTab: Could not locate MessengerTabConfigurationCreator")
        }
    }
}

@Suppress("unused")
val showSettingsTabPatch = bytecodePatch(
    name = "Show Settings tab",
    description = "Adds the dedicated Me/Settings tab into Messenger's bottom navigation bar. [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SHOW_SETTINGS_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger showSettingsTab: Could not locate MessengerTabConfigurationCreator")
        }
    }
}

@Suppress("unused")
val showInstantsTabPatch = bytecodePatch(
    name = "Show Instants tab",
    description = "Adds the Quicksnap Instants camera tab into Messenger's bottom navigation bar. [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SHOW_INSTANTS_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger showInstantsTab: Could not locate MessengerTabConfigurationCreator")
        }
    }
}
