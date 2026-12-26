package app.morphe.patches.youtube.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PIVOT_BAR_DESCRIPTOR =
    "Lcom/google/android/libraries/youtube/rendering/ui/pivotbar/PivotBar;"

internal object PivotBarUpdateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(
            definingClass = PIVOT_BAR_DESCRIPTOR,
            returnType = "Landroid/view/View;",
        ),
    ),
)

internal object PivotBarAddTabFingerprint : Fingerprint(
    definingClass = PIVOT_BAR_DESCRIPTOR,
    returnType = "Landroid/view/View;",
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[1].toString() == "Z" &&
            method.parameterTypes[2].toString() == "I"
    },
)

@Suppress("unused")
val bottomBarComponentsPatch = patch(
    name = "Customize navigation bar",
    description = "Adds PatchLab settings toggles to hide the Shorts tab or the Create (+) button in the bottom navigation bar.",
    default = true,
) {
    category("Layout")
    dependsOn(patchLabSettingsPatch)
    compatibleWith(*AppCompatibilities.youtube())
    extendWith(::bottomBarHelperDex)

    execute {
        PivotBarUpdateFingerprint.let { match ->
            val method = match.method
            val insns = method.instructions.toList()
            val hookSites = mutableListOf<Pair<Int, Int>>()
            for (i in 0 until insns.size - 1) {
                if (insns[i].opcode == Opcode.CHECK_CAST &&
                    insns[i].getReference<TypeReference>()?.type == "Ljava/lang/String;"
                ) {
                    val nextRef = insns[i + 1].getReference<MethodReference>()
                    if (nextRef != null &&
                        nextRef.parameterTypes.size == 1 &&
                        nextRef.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                        nextRef.returnType == "Z"
                    ) {
                        val strReg = (insns[i] as OneRegisterInstruction).registerA
                        hookSites += (i + 1) to strReg
                    }
                }
            }
            if (hookSites.isEmpty()) {
                throw PatchException("Could not locate PivotBar browseId checks in ${method.name}")
            }
            for ((idx, reg) in hookSites.sortedByDescending { it.first }) {
                method.addInstructions(
                    idx,
                    "invoke-static/range { v$reg .. v$reg }, $BOTTOM_BAR_HELPER_DESCRIPTOR->recordBrowseId(Ljava/lang/String;)V",
                )
            }
        }

        PivotBarAddTabFingerprint.let { match ->
            val pivotClass = match.classDef
            val addTabMethod = match.method
            val holderType = addTabMethod.parameterTypes[0].toString()
            val holderClass = classDefByOrNull(holderType)
                ?: throw PatchException("Could not resolve PivotBar tab holder class $holderType")

            val viewField = holderClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Landroid/view/View;"
            } ?: throw PatchException("Missing View field on $holderType")

            val labelField = holderClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/CharSequence;"
            } ?: throw PatchException("Missing CharSequence label field on $holderType")

            val insns = addTabMethod.instructions.toList()
            val viewGetIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    insn.getReference<FieldReference>()?.let {
                        it.definingClass == holderType && it.name == viewField.name
                    } == true
            }
            if (viewGetIdx < 0) {
                throw PatchException("Missing ${viewField.name} read in ${addTabMethod.name}")
            }
            val holderReg = (insns[viewGetIdx] as TwoRegisterInstruction).registerB

            val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
            if (retIndices.isEmpty()) {
                throw PatchException("Missing return-object in ${addTabMethod.name}")
            }

            val holderMutableClass = mutableClassDefBy(holderClass)
            val recordHelperName = "patchlab_recordTabLabel"
            holderMutableClass.methods.add(
                ImmutableMethod(
                    holderMutableClass.type,
                    recordHelperName,
                    listOf(ImmutableMethodParameter(holderType, null, null)),
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(2),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            if-eqz p0, :done
                            iget-object v0, p0, $holderType->${labelField.name}:Ljava/lang/CharSequence;
                            invoke-static { v0 }, $BOTTOM_BAR_HELPER_DESCRIPTOR->recordTabLabel(Ljava/lang/CharSequence;)V
                            :done
                            return-void
                        """.trimIndent(),
                    )
                },
            )

            // Apply edits in descending index order so earlier indices stay valid.
            // Recording before the holder register is overwritten avoids Dalvik verifier
            // rejection when R8 reuses parameter registers for View locals before return,
            // and hosting the accessor on the holder class avoids IllegalAccessError on
            // package-private/private label fields from PivotBar's package.
            val edits = buildList {
                add(
                    viewGetIdx to
                        "invoke-static/range { v$holderReg .. v$holderReg }, $holderType->$recordHelperName($holderType)V",
                )
                for (retIdx in retIndices) {
                    val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
                    add(
                        retIdx to
                            "invoke-static/range { v$retReg .. v$retReg }, $BOTTOM_BAR_HELPER_DESCRIPTOR->applyPendingTabVisibility(Landroid/view/View;)V",
                    )
                }
            }.sortedByDescending { it.first }

            for ((idx, smali) in edits) {
                addTabMethod.addInstructions(idx, smali)
            }
        }
    }
}
