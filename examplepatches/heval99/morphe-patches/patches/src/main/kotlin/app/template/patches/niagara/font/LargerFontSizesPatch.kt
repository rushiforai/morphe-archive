package app.template.patches.niagara.font

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.shared.Constants.COMPATIBILITY_NIAGARA
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val PATCH = "Larger font sizes"
private const val STRINGS = "res/values/strings.xml"
internal const val FONT_SIZES = "Lapp/template/extension/niagara/FontSizes;"
internal const val LAST_STOCK_LABEL = "dialog_font_scaling_option6"

/** An added font size in percent and the name of its label. */
internal class FontSize(val percent: Int, val label: String)

internal val NIAGARA_FONT_SIZES = listOf(
    FontSize(160, "heval_font_scaling_160"),
    FontSize(180, "heval_font_scaling_180"),
)

private const val STOCK_SIZES = 6

private val fontSizeLabelsPatch = resourcePatch(
    description = "Adds the labels of the larger font sizes.",
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    execute {
        document(STRINGS).use { strings ->
            val resources = strings.getElementsByTagName("resources").item(0) as Element
            NIAGARA_FONT_SIZES.forEach { size ->
                resources.appendChild(strings.createElement("string").apply {
                    setAttribute("name", size.label)
                    textContent = "${size.percent}%"
                })
            }
        }
    }
}

/**
 * Niagara's Font Size dialog lists the constants of an enum: name, ordinal, scale, label id and tag. The chosen scale is
 * stored as a float (bitpit.launcher.key.MAIN_FONT_SCALE) and read back without a limit; nothing looks at the ordinals.
 * The enum's initialiser makes two more constants once the array of the stock ones exists and stores a longer copy
 * of that array, so the dialog and the summary of the setting find them like the others.
 */
@Suppress("unused")
val largerFontSizesPatch = bytecodePatch(
    name = PATCH,
    description = "Adds 160% and 180% to the font size setting.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)
    dependsOn(fontSizeLabelsPatch)
    extendWith("extensions/niagara.mpe")

    execute {
        val lastLabel = resourceId(ResourceType.STRING, LAST_STOCK_LABEL).toInt()
        val (_, make, array, result, store) = FontSizeEnumFingerprint.instructionMatches.map { it.index }

        FontSizeEnumFingerprint.method.apply {
            val where = "$PATCH: $definingClass"
            val code = implementation!!.instructions.toList()
            val constructor = (code[make] as ReferenceInstruction).reference as MethodReference
            if (constructor.definingClass != definingClass ||
                constructor.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;", "I", "F", "I", "Ljava/lang/String;")
            ) throw PatchException("$where: $constructor does not take a name, ordinal, scale, label and tag")
            if (code.none { (it as? NarrowLiteralInstruction)?.narrowLiteral == lastLabel }) {
                throw PatchException("$where: the largest size is not labelled $LAST_STOCK_LABEL")
            }
            if ((code[array] as RegisterRangeInstruction).registerCount != STOCK_SIZES) {
                throw PatchException("$where: expected $STOCK_SIZES sizes, found ${(code[array] as RegisterRangeInstruction).registerCount}")
            }

            // All that follows is the array's store, its wrapper as a list and the return, so every register
            // but the array's is free: v1..v7 hold the two constants and the arguments of their constructors.
            val tail = code.drop(store)
            if (tail.map { it.opcode } != listOf(Opcode.SPUT_OBJECT, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.SPUT_OBJECT, Opcode.RETURN_VOID)) {
                throw PatchException("$where: unexpected code behind the sizes: ${tail.map { it.opcode }}")
            }
            if (getInstruction<OneRegisterInstruction>(result).registerA != 0 || implementation!!.registerCount < 8) {
                throw PatchException("$where: the sizes are not in v0, or there are only ${implementation!!.registerCount} registers")
            }

            requireNoBranchTargetAt(store, PATCH)
            val made = NIAGARA_FONT_SIZES.mapIndexed { i, size ->
                val v = 1 + i
                """
                    new-instance v$v, $definingClass
                    const v${v + 4}, $lastLabel
                    const-string v${v + 5}, "${size.label}"
                    invoke-static { v${v + 4}, v${v + 5} }, $FONT_SIZES->labelId(ILjava/lang/String;)I
                    move-result v${v + 4}
                    const-string v${v + 1}, "SCALE_${size.percent}"
                    const/16 v${v + 2}, ${STOCK_SIZES + i}
                    const v${v + 3}, ${(size.percent / 100f).toRawBits()}
                    const-string v${v + 5}, "scale_${size.percent}"
                    invoke-direct/range { v$v .. v${v + 5} }, $constructor
                """.trimIndent()
            }
            val added = NIAGARA_FONT_SIZES.indices.map { i ->
                """
                    const/16 v3, ${STOCK_SIZES + i}
                    aput-object v${1 + i}, v0, v3
                """.trimIndent()
            }
            addInstructionsChecked(
                store,
                (
                    made + """
                        const/16 v3, ${STOCK_SIZES + NIAGARA_FONT_SIZES.size}
                        invoke-static { v0, v3 }, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;
                        move-result-object v0
                        check-cast v0, [$definingClass
                    """.trimIndent() + added
                    ).joinToString("\n"),
            )
        }
    }
}
