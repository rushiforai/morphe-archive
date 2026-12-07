// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/AllowLandscapePatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val FB_FRAG_ACT = "Lcom/facebook/base/activity/FbFragmentActivity;"

@Suppress("unused")
val allowLandscapePatch = bytecodePatch(
    name = "Allow landscape",
    description = "Unlocks landscape rotation across Messenger following your phone's auto-rotate setting while keeping calls and camera upright (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.ALLOW_LANDSCAPE)
        var hooked = 0

        // 1) Portrait lock gate: non-static ()Z with regs <= 16, const-wide, reading FbFragmentActivity field & calling FbFragmentActivity->()Z
        var portraitTarget: Triple<String, String, FieldReference>? = null
        classDefForEach { cls ->
            if (portraitTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() ||
                    m.returnType != "Z" || m.implementation == null
                ) continue
                val impl = m.implementation!!
                if (impl.registerCount > 16) continue
                val code = impl.instructions.toList()
                if (code.none { it.opcode == Opcode.CONST_WIDE }) continue
                val actField = code.mapNotNull { ins ->
                    if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                    val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
                    if (ref.definingClass == cls.type && ref.type == FB_FRAG_ACT) ref else null
                }.firstOrNull() ?: continue
                val callsOptIn = code.any { ins ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                            ref.definingClass == FB_FRAG_ACT && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                        } == true
                }
                if (callsOptIn) {
                    portraitTarget = Triple(cls.type, m.hookId(), actField)
                    break
                }
            }
        }
        portraitTarget?.let { (clsType, methodId, actField) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 2) {
                val selfReg = m.parameterRegister(0)
                val code = m.implementation!!.instructions.toList()
                val rets = code.indices.filter { code[it].opcode == Opcode.RETURN }
                for (retIdx in rets.sortedDescending()) {
                    val retReg = (code[retIdx] as OneRegisterInstruction).registerA
                    val spare = if (retReg != 0) 0 else 1
                    if (retReg < 16 && selfReg < 16 && retReg != selfReg) {
                        m.replaceInstruction(retIdx, "iget-object v$spare, v$selfReg, $actField")
                        m.addInstructions(
                            retIdx + 1,
                            """
                                invoke-static {v$retReg, v$spare}, $APPEARANCE_NAV_CLASS->filterPortraitLock(ZLandroid/app/Activity;)Z
                                move-result v$retReg
                                return v$retReg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }
        }

        // 2) Media viewer orientation setter ("allowOrientationChanges" -> static (Self, I)V)
        var mediaOriTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (mediaOriTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.none { "allowOrientationChanges" in it.stringConstants() }) return@classDefForEach
            val setter = cls.methods.firstOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf(cls.type, "I") &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.INSTANCE_OF &&
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type == FB_FRAG_ACT
                    } == true
            }
            if (setter != null) mediaOriTarget = cls.type to setter.hookId()
        }
        mediaOriTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val oriReg = m.parameterRegister(1)
            m.addInstructions(
                0,
                """
                    invoke-static/range {v$oriReg .. v$oriReg}, $APPEARANCE_NAV_CLASS->filterMediaOrientation(I)I
                    move-result v$oriReg
                """.trimIndent(),
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Messenger allowLandscape: Could not match portrait lock or media orientation setter")
        }
    }
}
