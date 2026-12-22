package dev.utaa.linimal.patches.features.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import dev.utaa.linimal.patches.core.LinimalResourceIds
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.recordFeatureStatus
import dev.utaa.linimal.patches.status.recordUnappliedFeatureStatus
import dev.utaa.linimal.patches.status.recordUnsafeFeatureStatus
import dev.utaa.linimal.patches.util.BOOLEAN
import dev.utaa.linimal.patches.util.INT
import dev.utaa.linimal.patches.util.STRING
import dev.utaa.linimal.patches.util.VOID
import dev.utaa.linimal.patches.util.isSafeInjectionIndex

private const val DIALOG_HOOKS = "Ldev/utaa/linimal/extension/features/font/FontPromotionHooks;"
private val dialogBuilder = Fingerprint(
    returnType = VOID,
    parameters = listOf(STRING),
    // 短い名前も同時に指定すると、先に現れるシグネチャが部分一致で消費されます。
    strings = listOf("dismissOverlay()V"),
)

/** 利用できないと判定された後の加入案内のみを対象にします。選択・適用の結果は変えません。 */
val fontPremiumDialogPatch = bytecodePatch(
    name = "Font subscription dialog",
    description = "限定フォントの加入案内を利用条件の短い通知に置き換えます。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) PatchAvailability.REQUIRED else PatchAvailability.UNAVAILABLE
    }
    dependsOn(fontPremiumPromotionPatch)
    execute {
        val ids = listOf(PatchId.FONT_PREMIUM_DIALOG)
        val resources = listOf(
            "line_fontsettings_popuptitle_customizefonts", "line_fontsettings_popuptitle_customizefonts_linep",
            "line_fontsettings_popupdesc_morebenefits", "line_fontsettings_popupdesc_morebenefits_linep",
        ).mapNotNull { LinimalResourceIds.string(it) }
        val matches = dialogBuilder.matchAllOrNull().orEmpty().filter {
            val method = it.originalMethod
            !AccessFlags.STATIC.isSet(method.accessFlags) && isFontPromotionDialog(method.implementation, resources)
        }
        val match = matches.singleOrNull()
        if (match == null) {
            recordUnappliedFeatureStatus(ids, 1, matches.size, "FontPromotionDialogNotUnique")
            return@execute
        }
        val method = match.method
        val hook = mutableClassDefByOrNull(DIALOG_HOOKS)?.methods?.singleOrNull {
            it.name == "replacePromotionDialog" && it.parameterTypes.isEmpty() && it.returnType == BOOLEAN &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        }
        if (hook == null || !isFontPromotionDialog(method.implementation, resources)) {
            recordUnsafeFeatureStatus(ids, 1, 1, "FontPromotionDialogShapeMismatch")
            return@execute
        }
        // v0 は元の new-instance で初めて書き込まれるローカルです。
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $DIALOG_HOOKS->replacePromotionDialog()Z
                move-result v0
                if-eqz v0, :original
                return-void
            """.trimIndent(),
            ExternalLabel("original", method.getInstruction(0)),
        )
        recordFeatureStatus(ids, 1, 1, "FontPromotionDialogGuarded")
    }
}

/** 2 種のタイトル・説明と 3 つの操作を受け取るオーバーレイ。容量不足・期限通知などは除外します。 */
internal fun isFontPromotionDialog(impl: MethodImplementation?, resources: List<Int>): Boolean {
    if (resources.size != 4 || resources.distinct().size != 4 || resources.any { it <= 0 }) return false
    if (impl == null || impl.registerCount < 8 || impl.tryBlocks.isNotEmpty() || !isSafeInjectionIndex(impl, 0)) return false
    val code = impl.instructions.toList()
    val first = code.firstOrNull() as? Instruction21c ?: return false
    if (first.opcode != Opcode.NEW_INSTANCE || first.registerA != 0) return false
    val dialog = (first.reference as? TypeReference)?.type ?: return false
    val loaded = code.filterIsInstance<Instruction31i>().filter { it.opcode == Opcode.CONST }
    if (loaded.size != 4 || resources.withIndex().any { (i, id) ->
            loaded.none { it.narrowLiteral == id && it.registerA == if (i < 2) 2 else 1 }
        }) return false
    val init = code.filterIsInstance<Instruction3rc>().singleOrNull {
        it.opcode == Opcode.INVOKE_DIRECT_RANGE && it.startRegister == 0 && it.registerCount == 6
    }?.reference as? MethodReference ?: return false
    val args = init.parameterTypes.map(CharSequence::toString)
    return init.definingClass == dialog && init.name == "<init>" && init.returnType == VOID &&
        args.size == 5 && args.take(2) == listOf(INT, INT) && args.drop(2).all { it.startsWith('L') }
}
