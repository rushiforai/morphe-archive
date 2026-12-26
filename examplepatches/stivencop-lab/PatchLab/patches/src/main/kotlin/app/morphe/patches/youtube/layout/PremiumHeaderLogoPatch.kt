package app.morphe.patches.youtube.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.PATCHLAB_PREFS_DESCRIPTOR
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val DRAWABLE_DESCRIPTOR = "Landroid/graphics/drawable/Drawable;"
private const val PREMIUM_WORDMARK_ATTR = "ytPremiumWordmarkHeader"

internal object HeaderWordmarkLogoFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/widget/ImageView;"),
    filters = listOf(
        resourceLiteral(ResourceType.ATTR, PREMIUM_WORDMARK_ATTR),
        resourceLiteral(ResourceType.ATTR, "ytWordmarkHeader"),
    ),
)

@Suppress("unused")
val premiumHeaderLogoPatch = patch(
    name = "Premium header logo",
    description = "Replaces the top YouTube header wordmark with the YouTube Premium logo (toggleable in PatchLab settings).",
    default = true,
) {
    category("Layout")
    dependsOn(patchLabSettingsPatch)
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        var activityField: FieldReference? = null
        var drawableField: FieldReference? = null
        var themeDrawableMethod: MethodReference? = null
        val cls = HeaderWordmarkLogoFingerprint.classDef
        // Looked up by name: the id of an attribute changes between app versions.
        val premiumAttrId = resourceId(ResourceType.ATTR, PREMIUM_WORDMARK_ATTR)

        // 1. Hook legacy wordmark setter (`Lqeo.l`) and extract Activity context, cached Drawable field,
        // and themed attribute Drawable loader (`ytPremiumWordmarkHeader`).
        HeaderWordmarkLogoFingerprint.let { match ->
            val method = match.method
            val insns = method.instructions.toList()
            val premiumAttrIdx = insns.indexOfFirst { insn ->
                (insn as? NarrowLiteralInstruction)?.narrowLiteral?.toLong() == premiumAttrId ||
                    (insn as? WideLiteralInstruction)?.wideLiteral == premiumAttrId
            }
            if (premiumAttrIdx < 0) {
                throw PatchException("Could not find ytPremiumWordmarkHeader attr literal in ${method.name}")
            }
            val boolIdx = (premiumAttrIdx - 1 downTo maxOf(0, premiumAttrIdx - 8)).firstOrNull { idx ->
                insns[idx].opcode == Opcode.IGET_BOOLEAN
            } ?: throw PatchException("Could not find header logo boolean flag before the $PREMIUM_WORDMARK_ATTR literal")

            activityField = insns.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    insn.getReference<FieldReference>()?.takeIf {
                        it.definingClass == cls.type && it.type == "Landroid/app/Activity;"
                    }
                } else {
                    null
                }
            }
            drawableField = insns.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    insn.getReference<FieldReference>()?.takeIf {
                        it.definingClass == cls.type && it.type == DRAWABLE_DESCRIPTOR
                    }
                } else {
                    null
                }
            }
            themeDrawableMethod = insns.drop(premiumAttrIdx + 1).firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.INVOKE_STATIC) {
                    insn.getReference<MethodReference>()?.takeIf {
                        it.returnType == DRAWABLE_DESCRIPTOR &&
                            it.parameterTypes.size == 2 &&
                            it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                            it.parameterTypes[1].toString() == "I"
                    }
                } else {
                    null
                }
            }

            val flagReg = (insns[boolIdx] as TwoRegisterInstruction).registerA
            method.addInstructions(
                boolIdx + 1,
                """
                    invoke-static/range { v$flagReg .. v$flagReg }, $PATCHLAB_PREFS_DESCRIPTOR->maybeForcePremiumLogo(Z)Z
                    move-result v$flagReg
                """.trimIndent(),
            )
        }

        // 2. Hook modern Ringo2 wordmark header path (`Lqeo.k`) where Lqca.a() provides the cached Drawable.
        val actFld = activityField ?: throw PatchException("Could not resolve Activity field for header wordmark")
        val drawFld = drawableField ?: throw PatchException("Could not resolve Drawable cache field for header wordmark")
        val loader = themeDrawableMethod ?: throw PatchException("Could not resolve themed Drawable loader for header wordmark")

        val ringoMethod = cls.methods.firstOrNull { m ->
            m.returnType == "Landroid/view/View;" &&
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.IPUT_OBJECT &&
                        insn.getReference<FieldReference>()?.let {
                            it.definingClass == cls.type && it.name == drawFld.name && it.type == DRAWABLE_DESCRIPTOR
                        } == true
                } == true
        } ?: throw PatchException("Could not find Ringo wordmark View builder method on ${cls.type}")

        ringoMethod.let { method ->
            val insns = method.instructions.toList()
            val putIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.IPUT_OBJECT &&
                    insn.getReference<FieldReference>()?.let {
                        it.definingClass == cls.type && it.name == drawFld.name && it.type == DRAWABLE_DESCRIPTOR
                    } == true
            }
            if (putIdx < 0) {
                throw PatchException("Could not find Drawable cache write in ${cls.type}->${method.name}")
            }

            val putInsn = insns[putIdx] as TwoRegisterInstruction
            val drawReg = putInsn.registerA
            val thisReg = putInsn.registerB

            val helperName = "patchlab_overridePremiumDrawable"
            cls.methods.add(
                ImmutableMethod(
                    cls.type,
                    helperName,
                    listOf(ImmutableMethodParameter(DRAWABLE_DESCRIPTOR, null, null)),
                    DRAWABLE_DESCRIPTOR,
                    AccessFlags.PRIVATE.value,
                    null,
                    null,
                    MutableMethodImplementation(4),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $PATCHLAB_PREFS_DESCRIPTOR->isPremiumHeaderLogo()Z
                            move-result v0
                            if-eqz v0, :keep_orig
                            iget-object v0, p0, ${actFld.definingClass}->${actFld.name}:Landroid/app/Activity;
                            if-eqz v0, :keep_orig
                            const v1, 0x${premiumAttrId.toString(16)}
                            invoke-static { v0, v1 }, ${loader.definingClass}->${loader.name}(Landroid/content/Context;I)$DRAWABLE_DESCRIPTOR
                            move-result-object v0
                            if-eqz v0, :keep_orig
                            return-object v0
                            :keep_orig
                            return-object p1
                        """.trimIndent(),
                    )
                },
            )

            method.addInstructionsAtControlFlowLabel(
                putIdx,
                """
                    invoke-direct { v$thisReg, v$drawReg }, ${cls.type}->$helperName($DRAWABLE_DESCRIPTOR)$DRAWABLE_DESCRIPTOR
                    move-result-object v$drawReg
                """.trimIndent(),
            )
        }
    }
}
