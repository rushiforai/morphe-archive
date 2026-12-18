package io.github.supsugam.patches.basel.fonts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.supsugam.patches.shared.Constants

private const val EXTENSION_PATH = "extensions/extension.mpe"
private const val FONT_EXPORTER_CLASS = "Lio/github/supsugam/extension/FontExporter;"
private const val FONT_GRID_TRACE =
    "com.instagram.basel.text.composer.ui.compose.TextComposerFormatBottomSheetGrid.<anonymous>.<anonymous> (TextComposerFormatBottomSheetGrid.kt:168)"

@Suppress("unused")
val exportFontsPatch = patch(
    name = "Export Instagram fonts",
    description = "Long-press any font in the text editor font picker to save or share its native TTF/OTF file.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_BASEL)
    extendWith(EXTENSION_PATH)

    execute {
        val loadTypefaceMethod = TypefaceRepositoryFingerprint.method
        val repoFactoryMethod = TypefaceRepositoryFactoryFingerprint.method
        val metadata = resolveFontExportMetadata(
            loadTypefaceMethod = loadTypefaceMethod,
            loadTypefaceClass = TypefaceRepositoryFingerprint.classDef,
            repoFactoryMethod = repoFactoryMethod,
            assetResolveMethod = AssetLoadHandleFingerprint.method,
            spanInitMethod = TextFormatItemSpanInitFingerprint.method,
            formatItemMethod = TextComposerFormatItemFingerprint.method,
            combinedClickableClass = CombinedClickableHelperFingerprint.classDef,
        )

        injectExporterConfig(repoFactoryMethod, metadata.packedConfig)
        FontGridItemModifierFingerprint.classDef.methods.firstOrNull { it.name == "<init>" }
            ?.let { injectConfigBeforeReturn(it, metadata.packedConfig) }
        hookTypefaceCapture(loadTypefaceMethod)
        hookFontGridLongPress(FontGridItemModifierFingerprint.method, metadata)
    }
}

private fun injectExporterConfig(repoFactoryMethod: MutableMethod, packedConfig: String) {
    val instructions = repoFactoryMethod.implementation?.instructions?.toList()
        ?: error("Missing instructions for TypefaceRepositoryFactory")
    val sputIndex = instructions.indexOfFirst { it.opcode == Opcode.SPUT_OBJECT }
    check(sputIndex >= 0) { "Missing SPUT_OBJECT in TypefaceRepositoryFactory" }
    repoFactoryMethod.addInstructions(sputIndex + 1, buildConfigureSmali(packedConfig))
}

private fun injectConfigBeforeReturn(ctorMethod: MutableMethod, packedConfig: String) {
    val instructions = ctorMethod.implementation?.instructions?.toList() ?: return
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex >= 0) {
        ctorMethod.addInstructions(returnIndex, buildConfigureSmali(packedConfig))
    }
}

private fun buildConfigureSmali(packedConfig: String): String {
    val escaped = packedConfig.replace("\\", "\\\\").replace("\"", "\\\"")
    return """
        const-string v0, "$escaped"
        invoke-static {v0}, $FONT_EXPORTER_CLASS->configure(Ljava/lang/String;)V
    """.trimIndent()
}

private fun hookTypefaceCapture(loadTypefaceMethod: MutableMethod) {
    val instructions = loadTypefaceMethod.implementation?.instructions?.toList()
        ?: error("Missing instructions for TypefaceRepository.loadTypeface")
    loadTypefaceMethod.addInstructions(
        0,
        """
            invoke-static {p1}, $FONT_EXPORTER_CLASS->isCapturingDescriptor(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :normal_load
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
        ExternalLabel("normal_load", instructions.first()),
    )
}

private fun hookFontGridLongPress(gridItemMethod: MutableMethod, metadata: FontExportMetadata) {
    val instructions = gridItemMethod.implementation?.instructions?.toList()
        ?: error("Missing instructions for FontGridItemModifier")
    val markerIndex = instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == FONT_GRID_TRACE
    }
    check(markerIndex >= 0) { "Missing TextComposerFormatBottomSheetGrid trace marker" }

    val clickableHelperType = metadata.combinedClickableMethod.definingClass
    val clickCallIndex = (markerIndex until instructions.size).firstOrNull { idx ->
        val instr = instructions[idx]
        val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
        (instr.opcode == Opcode.INVOKE_STATIC || instr.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            ref.definingClass == clickableHelperType &&
            ref.parameterTypes.size == 5 &&
            ref.parameterTypes[3].toString() == "Ljava/lang/String;"
    } ?: error("Missing clickable modifier call in TextComposerFormatBottomSheetGrid branch")

    val clickCall = instructions[clickCallIndex] as? FiveRegisterInstruction
        ?: error("Expected 5-register invoke-static for clickable modifier")
    val interactionReg = clickCall.registerC
    val modifierReg = clickCall.registerD
    val roleReg = clickCall.registerE
    val longClickReg = clickCall.registerF
    val onClickReg = clickCall.registerG

    val composerReg = findLastCheckCastRegister(instructions, clickCallIndex, metadata.composerType)
    val itemReg = findLastCheckCastRegister(instructions, clickCallIndex, metadata.itemType)
    val localCtxField = "${metadata.localContextField.definingClass}->${metadata.localContextField.name}:${metadata.localContextField.type}"
    val readLocalMethod = "${metadata.compositionLocalReadMethod.definingClass}->${metadata.compositionLocalReadMethod.name}(${metadata.compositionLocalReadMethod.parameterTypes.joinToString("")})${metadata.compositionLocalReadMethod.returnType}"
    val longClickMethodRef = "${metadata.combinedClickableMethod.definingClass}->${metadata.combinedClickableMethod.name}(${metadata.combinedClickableMethod.parameterTypes.joinToString("")})${metadata.combinedClickableMethod.returnType}"

    gridItemMethod.replaceInstruction(
        clickCallIndex,
        "invoke-static {v$interactionReg, v$modifierReg, v$roleReg, v$longClickReg, v$onClickReg}, $longClickMethodRef",
    )
    gridItemMethod.addInstructions(
        clickCallIndex,
        """
            sget-object v$longClickReg, $localCtxField
            invoke-interface {v$composerReg, v$longClickReg}, $readLocalMethod
            move-result-object v$longClickReg
            check-cast v$longClickReg, Landroid/content/Context;
            invoke-static {v$longClickReg, v$itemReg}, $FONT_EXPORTER_CLASS->createLongClickAction(Landroid/content/Context;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$longClickReg
            check-cast v$longClickReg, ${metadata.actionInterfaceType}
        """.trimIndent(),
    )
}
