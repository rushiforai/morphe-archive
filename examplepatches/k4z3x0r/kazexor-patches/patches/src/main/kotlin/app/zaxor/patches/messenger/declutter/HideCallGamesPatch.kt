// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideCallGamesPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectStaticGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CALL_MODEL = "Lcom/facebook/rsys/call/gen/CallModel;"

@Suppress("unused")
val hideCallGamesPatch = bytecodePatch(
    name = "Hide games in calls",
    description = "Removes in-call games from video call menus and sharing lists (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_CALL_GAMES)

        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() ||
                    m.returnType != "Z" || m.implementation == null
                ) continue
                val code = m.implementation!!.instructions.toList()
                val readsConverter = code.any { ins ->
                    ins.opcode == Opcode.SGET_OBJECT &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                            it.definingClass == CALL_MODEL && it.name == "CONVERTER"
                        } == true
                }
                if (!readsConverter) continue
                val wideCount = code.count { it.opcode == Opcode.CONST_WIDE }
                if (wideCount < 2) continue
                val checksCap0x71 = code.indices.any { i ->
                    val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    if (ref.returnType != "Z" || ref.parameterTypes.map { it.toString() } != listOf(CALL_MODEL, "I")) {
                        return@any false
                    }
                    (maxOf(0, i - 3) until i).any { b ->
                        (code[b] as? NarrowLiteralInstruction)?.narrowLiteral == 0x71
                    }
                }
                if (checksCap0x71 && m.localRegisterCount() >= 1) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger hideCallGames: Could not locate CallModel.CONVERTER 0x71 coplay gate")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        m.injectStaticGuard(APPEARANCE_NAV_CLASS, "shouldHideCallGames", "const/4 v0, 0x0\nreturn v0")
    }
}
