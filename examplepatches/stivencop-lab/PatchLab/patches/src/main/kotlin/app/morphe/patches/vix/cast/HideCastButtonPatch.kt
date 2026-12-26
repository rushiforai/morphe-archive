package app.morphe.patches.vix.cast

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.keepViewHidden
import app.morphe.util.requireLocalRegisters
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object CustomMediaRouteButtonFingerprint : Fingerprint(
    definingClass = "Lcom/univision/descarga/videoplayer/utilities/chromecast/CustomMediaRouteButton;",
    name = "setIsCastEnabled",
)

private object CastContainerVisibilityFingerprint : Fingerprint(
    filters = listOf(
        string("castContainer"),
        methodCall(definingClass = "Landroid/view/View;", name = "setVisibility"),
    ),
)

private object CastToolbarSetupFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(returnType = "Landroidx/viewbinding/b;", parameters = emptyList()),
        methodCall(definingClass = "Lcom/google/android/gms/cast/framework/b;", name = "d"),
    ),
)

private object ChannelsCastContainerShowFingerprint : Fingerprint(
    filters = listOf(
        string("castContainer"),
        methodCall(
            definingClass = "Lcom/univision/descarga/videoplayer/extensions/g;",
            name = "a",
        ),
        methodCall(
            definingClass = "Lcom/univision/descarga/videoplayer/extensions/g;",
            name = "d",
        ),
    ),
)

private object LuraAddChromecastButtonFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lcom/google/android/gms/cast/framework/b;", name = "d"),
        methodCall(definingClass = "Landroid/view/ViewGroup;", name = "addView"),
    ),
)

@Suppress("unused")
val hideCastButtonPatch = patch(
    name = "Hide Cast button",
    description = "Hides the Chromecast button and its toolbar container across navigation bars and video player controls.",
    default = false,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.vix())

    execute {
        mutableClassDefBy(CustomMediaRouteButtonFingerprint.classDef.type).keepViewHidden()

        LuraAddChromecastButtonFingerprint.matchAll().forEach { it.method.returnEarly() }

        val castContainerFieldsByOuterClass = mutableMapOf<String, FieldReference>()
        val matches = CastContainerVisibilityFingerprint.matchAll().toList()
        if (matches.isEmpty()) {
            throw PatchException("No castContainer visibility setters matched")
        }
        for (match in matches) {
            val method = match.method
            val insns = method.instructions.toList()
            val strIdx = method.indexOfFirstStringInstructionOrThrow("castContainer")

            val containerField = (strIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
                val ref = insns[idx].getReference<FieldReference>()
                if (ref?.type == "Landroidx/constraintlayout/widget/ConstraintLayout;") ref else null
            }
            if (containerField != null) {
                val outerPrefix = method.definingClass.substringBefore('$').removeSuffix(";") + ";"
                castContainerFieldsByOuterClass[outerPrefix] = containerField
            }

            val setVisIdx = ((strIdx + 1) until insns.size).firstOrNull { idx ->
                val ref = insns[idx].getReference<MethodReference>()
                ref?.definingClass == "Landroid/view/View;" && ref.name == "setVisibility"
            } ?: throw PatchException("View.setVisibility not found after castContainer in ${method.definingClass}->${method.name}")

            val callInsn = insns[setVisIdx] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected setVisibility format in ${method.definingClass}->${method.name}")
            val visReg = callInsn.registerD
            val visibleConstIdx = (strIdx + 1 until setVisIdx).firstOrNull { idx ->
                val insn = insns[idx]
                (insn.opcode == Opcode.CONST_4 || insn.opcode == Opcode.CONST_16) &&
                    (insn as OneRegisterInstruction).registerA == visReg &&
                    (insn as NarrowLiteralInstruction).narrowLiteral == 0
            } ?: throw PatchException("VISIBLE constant for castContainer not found in ${method.definingClass}->${method.name}")

            method.replaceInstruction(
                visibleConstIdx,
                BuilderInstruction21s(Opcode.CONST_16, visReg, 8),
            )
        }

        for (match in CastToolbarSetupFingerprint.matchAll()) {
            val method = match.method
            val containerField = castContainerFieldsByOuterClass[method.definingClass] ?: continue
            val insns = method.instructions.toList()
            val castSetupIdx = insns.indexOfFirst { insn ->
                val ref = insn.getReference<MethodReference>()
                ref?.definingClass == "Lcom/google/android/gms/cast/framework/b;" && ref.name == "d"
            }
            if (castSetupIdx < 0) continue
            val viewBindingGetterRef = insns.firstNotNullOfOrNull { insn ->
                val ref = insn.getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
                if (ref.returnType == "Landroidx/viewbinding/b;" && ref.parameterTypes.isEmpty()) ref else null
            } ?: throw PatchException("ViewBinding getter not found in ${method.definingClass}->${method.name}")
            method.requireLocalRegisters(2)
            method.addInstructions(
                castSetupIdx + 1,
                """
                    invoke-virtual/range { p0 .. p0 }, $viewBindingGetterRef
                    move-result-object v0
                    check-cast v0, ${containerField.definingClass}
                    iget-object v0, v0, $containerField
                    const/16 v1, 0x8
                    invoke-virtual { v0, v1 }, Landroid/view/View;->setVisibility(I)V
                """.trimIndent(),
            )
        }

        for (match in ChannelsCastContainerShowFingerprint.matchAll()) {
            val method = match.method
            val insns = method.instructions.toList()
            val strIdx = method.indexOfFirstStringInstructionOrThrow("castContainer")
            val searchEnd = minOf(insns.size, strIdx + 30)

            val containerField = (strIdx until searchEnd).firstNotNullOfOrNull { idx ->
                val ref = insns[idx].getReference<FieldReference>()
                if (ref?.type == "Landroidx/constraintlayout/widget/ConstraintLayout;") ref else null
            } ?: continue
            val goneMethodRef = (strIdx until searchEnd).firstNotNullOfOrNull { idx ->
                val ref = insns[idx].getReference<MethodReference>()
                if (ref?.definingClass == "Lcom/univision/descarga/videoplayer/extensions/g;" && ref.name == "a") ref else null
            } ?: continue

            for (idx in strIdx until searchEnd) {
                val ref = insns[idx].getReference<MethodReference>() ?: continue
                if (ref.definingClass != "Lcom/univision/descarga/videoplayer/extensions/g;" || ref.name != "d") continue
                val loadsCastContainer = (maxOf(strIdx, idx - 6) until idx).any { prevIdx ->
                    insns[prevIdx].getReference<FieldReference>() == containerField
                }
                if (!loadsCastContainer) continue
                val callInsn = insns[idx] as? FiveRegisterInstruction ?: continue
                method.replaceInstruction(
                    idx,
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        callInsn.registerCount,
                        callInsn.registerC,
                        callInsn.registerD,
                        callInsn.registerE,
                        callInsn.registerF,
                        callInsn.registerG,
                        goneMethodRef,
                    ),
                )
            }
        }
    }
}
