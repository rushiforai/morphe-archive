package app.morphe.patches.zona

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Matches the Compose NewModalPageM container (Lvv9.b in 3.0.83),
 * used by player modals such as Quality/Voiceover, Subtitles, Settings, Episodes, etc.
 */
private object NewModalPageMComposeFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        val p = method.parameterTypes
        p.size >= 5 &&
            p[0].toString() == "Ljava/lang/String;" &&
            p[1].toString() == "Lkotlin/jvm/functions/Function0;" &&
            p[2].toString() == "Lkotlin/jvm/functions/Function0;" &&
            p[3].toString() == "Ljava/lang/String;" &&
            p[4].toString() == "F"
    },
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/compose/foundation/a;",
            name = "b",
            parameters = listOf("Landroidx/compose/ui/e;", "J", "Lj6d;"),
            returnType = "Landroidx/compose/ui/e;",
        ),
    ),
)

/**
 * Player modal controls component implementation (Lcta; in 3.0.83),
 * used to locate player modal host composables (Lrg9;, Lwg9;).
 */
private object ModalControlsImplFingerprint : Fingerprint(
    strings = listOf("bottomChildStack", "childStack"),
)

@Suppress("unused")
val glassPlayerModalsPatch = bytecodePatch(
    name = "Glass player modals",
    description = "Makes player modal windows (Quality & voiceover, Subtitles, Settings, Episodes) translucent dark glass.",
    default = false,
) {
    compatibleWith(ZONA_COMPATIBILITY)

    val opacityPercentOption = stringOption(
        key = "opacityPercent",
        default = "",
        title = "Modal background opacity (20-95%)",
        description = "Opacity of player modal windows (Quality & voiceover, Settings, etc.). Lower value = more transparent. Default: 95.",
        required = false,
    )

    execute {
        val opacityPercent = (opacityPercentOption.value?.trim()?.toIntOrNull() ?: 95).coerceIn(20, 95)
        val alpha = ((opacityPercent / 100.0) * 255.0).toInt().coerceIn(51, 242)
        // Compose Color packs ARGB in the high 32 bits of a Long: 0xAARRGGBB_00000000L.
        val argb = (alpha.toLong() shl 24) or 0x0B0F14L
        val colorLong = argb shl 32
        val colorHex = "0x${java.lang.Long.toHexString(colorLong)}L"

        val newModalMatch = NewModalPageMComposeFingerprint.match()
        val bgCallIndex = newModalMatch.instructionMatches.last().index

        // Resolve the modal scrim/backdrop color field (Lnig;->y:J in 3.0.83) dynamically.
        val newModalInsns = newModalMatch.method.implementation!!.instructions.toList()
        val modalBgField = run {
            val sgetIdx = (bgCallIndex - 1 downTo (bgCallIndex - 8).coerceAtLeast(0)).first {
                newModalInsns[it].opcode == Opcode.SGET_WIDE
            }
            (newModalInsns[sgetIdx] as ReferenceInstruction).reference as FieldReference
        }
        val themeClass = modalBgField.definingClass

        // Collect inner modal card classes:
        // 1) Classes constructed inside NewModalPageM with (F, F, String, Fn0, Fn0, String, F, F, F, F, ...) (Lov9; in 3.0.83)
        // 2) Classes containing a composable taking IPlayerModalControlsComponent (Lrg9;, Lwg9; in 3.0.83)
        val modalControlsIfaces = ModalControlsImplFingerprint.matchOrNull()?.classDef?.interfaces
            ?.toSet()
            .orEmpty()

        val innerModalClasses = mutableSetOf<String>()
        for (insn in newModalInsns) {
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.name == "<init>" && ref.parameterTypes.size >= 10 &&
                ref.parameterTypes[0].toString() == "F" &&
                ref.parameterTypes[1].toString() == "F" &&
                ref.parameterTypes[2].toString() == "Ljava/lang/String;"
            ) {
                innerModalClasses.add(ref.definingClass)
            }
        }

        // Helper: returns true if an sget-wide at index `i` feeds into Modifier.background(...) shortly after.
        fun feedsIntoBackground(insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, i: Int): Boolean {
            return ((i + 1)..(i + 8).coerceAtMost(insns.lastIndex)).any { j ->
                val mref = (insns[j] as? ReferenceInstruction)?.reference as? MethodReference
                mref?.definingClass == "Landroidx/compose/foundation/a;" && mref.name == "b"
            }
        }

        var patchedCount = 0
        classDefForEach { classDef ->
            val isModalHostClass = modalControlsIfaces.isNotEmpty() && classDef.methods.any { m ->
                m.returnType == "V" && m.parameterTypes.size == 3 &&
                    m.parameterTypes[0].toString() in modalControlsIfaces &&
                    m.parameterTypes[2].toString() == "I"
            }
            val isInnerModal = classDef.type in innerModalClasses || isModalHostClass

            for (method in classDef.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                var needsPatch = false
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode == Opcode.SGET_WIDE) {
                        val ref = (insn as ReferenceInstruction).reference as? FieldReference ?: continue
                        val matchField = ref == modalBgField || (isInnerModal && ref.definingClass == themeClass)
                        if (matchField && feedsIntoBackground(insns, i)) {
                            needsPatch = true
                            break
                        }
                    }
                }
                if (!needsPatch) continue

                val mutableClass = mutableClassDefBy(classDef)
                val mutableMethod = mutableClass.methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                }
                val mInsns = mutableMethod.implementation!!.instructions.toList()
                for (i in mInsns.indices) {
                    val insn = mInsns[i]
                    if (insn.opcode == Opcode.SGET_WIDE) {
                        val ref = (insn as ReferenceInstruction).reference as? FieldReference ?: continue
                        val matchField = ref == modalBgField || (isInnerModal && ref.definingClass == themeClass)
                        if (matchField && feedsIntoBackground(mInsns, i)) {
                            val reg = (insn as OneRegisterInstruction).registerA
                            mutableMethod.replaceInstruction(i, "const-wide v$reg, $colorHex")
                            patchedCount++
                        }
                    }
                }
            }
        }

        if (patchedCount == 0) {
            error("No player modal background calls found for ${modalBgField.definingClass}->${modalBgField.name}")
        }
    }
}
