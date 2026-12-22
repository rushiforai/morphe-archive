package dev.utaa.linimal.patches.features.font

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.recordFeatureStatus
import dev.utaa.linimal.patches.status.recordUnappliedFeatureStatus
import dev.utaa.linimal.patches.status.recordUnsafeFeatureStatus
import dev.utaa.linimal.patches.util.VOID
import dev.utaa.linimal.patches.util.fallsThrough
import dev.utaa.linimal.patches.util.resolveComposeCoreRuntimeTypes

private const val FONT_FRAGMENT = "Lcom/linecorp/line/premiumfont/ui/setting/FontSettingFragment;"
private const val VIEW = "Landroid/view/View;"
private const val COMPOSE_VIEW = "Landroidx/compose/ui/platform/ComposeView;"
private const val WRAP = "Ldev/utaa/linimal/extension/features/font/FontSettingsEntryHooks;->wrap($VIEW)$VIEW"
private val createViewParameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")

val fontSettingsEntryPatch = bytecodePatch(
    name = "Font settings entry",
    description = "LINE の公式フォント画面の末尾に Linimal のフォント設定への入口を追加します。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) PatchAvailability.REQUIRED else PatchAvailability.UNAVAILABLE
    }
    dependsOn(customFontPatch)

    execute {
        val ids = listOf(PatchId.FONT_SETTINGS_ENTRY)
        val matches = mutableClassDefByOrNull(FONT_FRAGMENT)?.methods.orEmpty().filter {
            it.name == "onCreateView" && it.returnType == VIEW &&
                it.parameterTypes.map(CharSequence::toString) == createViewParameters
        }
        val method = matches.singleOrNull()
        if (method == null) {
            recordUnappliedFeatureStatus(ids, 1, matches.size, "FontSettingsEntryNotUnique")
            return@execute
        }
        val injection = method.implementation?.let {
            fontSettingsEntryInjection(it, resolveComposeCoreRuntimeTypes()?.function2)
        }
        if (AccessFlags.STATIC.isSet(method.accessFlags) || injection == null) {
            recordUnsafeFeatureStatus(ids, 1, 1, "FontSettingsEntryShapeMismatch")
            return@execute
        }

        val view = injection.viewRegister
        method.addInstructions(
            injection.returnIndex,
            """
                invoke-static/range { v$view .. v$view }, $WRAP
                move-result-object v$view
            """.trimIndent(),
        )
        recordFeatureStatus(ids, 1, 1, "FontSettingsEntryWrapped")
    }
}

internal data class FontSettingsEntryInjection(val returnIndex: Int, val viewRegister: Int)

/** 26.19.2 では setContent(v3, v11) の直後に同じ v3 を返す。途中の分岐は末尾 2 命令に入らない。 */
internal fun fontSettingsEntryInjection(impl: MethodImplementation, function2: String?): FontSettingsEntryInjection? {
    if (function2 == null || impl.tryBlocks.isNotEmpty() || impl.registerCount < 4) return null
    val code = impl.instructions.toList()
    val result = code.lastOrNull() as? OneRegisterInstruction ?: return null
    val call = code.getOrNull(code.lastIndex - 1) as? Instruction35c ?: return null
    if (result.opcode != Opcode.RETURN_OBJECT || call.opcode != Opcode.INVOKE_VIRTUAL ||
        call.registerCount != 2 || call.registerC != result.registerA || call.registerC == call.registerD ||
        call.registerC !in 0 until impl.registerCount || call.registerD !in 0 until impl.registerCount
    ) return null

    val references = code.mapNotNull { (it as? ReferenceInstruction)?.reference }
    val keys = references.filterIsInstance<StringReference>().map { it.string }
    if ("IS_RESTARTED_KEY" !in keys || "ENTRY_TYPE_KEY" !in keys) return null
    val setter = references.filterIsInstance<MethodReference>().singleOrNull {
        it.definingClass == COMPOSE_VIEW && it.name == "setContent"
    } ?: return null
    if (call.reference != setter || setter.returnType != VOID || setter.parameterTypes.singleOrNull()?.toString() != function2) {
        return null
    }

    // 参照版の分岐は前方の命令境界に着地する if / goto のみ。return への直行は hook を飛び越す。
    val pending = mutableSetOf<Int>()
    var address = 0
    for (instruction in code.dropLast(2)) {
        pending.remove(address)
        when (instruction.opcode) {
            Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA, Opcode.MOVE_EXCEPTION -> return null
            Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32 -> Unit
            else -> if (!fallsThrough(instruction)) return null
        }
        if (instruction is OffsetInstruction) pending += address + instruction.codeOffset
        address += instruction.codeUnits
    }
    if (pending.isNotEmpty()) return null
    return FontSettingsEntryInjection(code.lastIndex, result.registerA)
}
