package dev.jason.gboardpatches.patches.gboard.features.customstickers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardCustomStickersPanelPatch = bytecodePatch(
    description = "在貼圖面板最前面加入開啟貼圖設定的「+」，記錄自訂貼圖的使用次數，並讓最近使用的貼圖跟隨移動後的位置。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        STICKER_PANELS.forEach { panel ->
            findMutableMethodOrThrow(
                classType = panel.classType,
                name = panel.sendMethod,
                returnType = "V",
                parameterTypes = listOf(IMAGE_CLASS, "I"),
            ).applyStickerTapGuard()
            findMutableMethodOrThrow(
                classType = panel.classType,
                name = panel.recentsMethod,
                returnType = panel.recentsReturnType,
                parameterTypes = emptyList(),
            ).applyRecentsSettingsTile()
        }
        findMutableMethodOrThrow(
            classType = QUICK_INSERT_CLASS,
            name = "r",
            returnType = "Lj$/util/Optional;",
            parameterTypes = listOf(
                "Landroid/content/Context;",
                "Landroid/view/inputmethod/EditorInfo;",
                "Lkbf;",
                "Ljava/util/List;",
                "Ljava/util/List;",
                "Ljwf;",
            ),
        ).applyQuickInsertRecents()
    }
}

/** Every sticker tap of a panel ends here, before Gboard sends it or adds it to the recents. */
internal fun MutableMethod.applyStickerTapGuard() {
    val call = RuntimeCallId.CUSTOM_STICKERS_RUNTIME_ON_STICKER_TAPPED
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    val reference = RuntimeAbiCatalog.abi(call).reference
    if (instructions.any { it.isMethodReference(reference) }) return
    // v0 is free on entry: the method has locals and none is set yet.
    addInstructionsWithLabels(
        0,
        """
            ${RuntimeCallEmitter.invoke(call, "p1")}
            move-result v0
            if-eqz v0, :stock
            return-void
        """.trimIndent(),
        ExternalLabel("stock", instructions.first()),
    )
}

internal fun MutableMethod.applyRecentsSettingsTile() {
    val call = RuntimeCallId.CUSTOM_STICKERS_RUNTIME_PREPEND_SETTINGS_TILE
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    val reference = RuntimeAbiCatalog.abi(call).reference
    if (instructions.any { it.isMethodReference(reference) }) return
    val reads = instructions.withIndex().filter { it.value.isMethodReference(RECENT_IMAGES_LIST) }
    check(reads.size == 1) {
        "$definingClass->$name must read the recent stickers exactly once"
    }
    val resultIndex = reads.single().index + 1
    val result = instructions[resultIndex]
    check(result.isOpcode("MOVE_RESULT_OBJECT")) {
        "$definingClass->$name must use the recent stickers"
    }
    val register = (result as OneRegisterInstruction).registerA
    addInstructions(
        resultIndex + 1,
        """
            ${RuntimeCallEmitter.invoke(call, "v$register")}
            move-result-object v$register
        """.trimIndent(),
    )
}

/** The quick insert panel builds its recent GIFs (p4) and stickers (p5) here. */
internal fun MutableMethod.applyQuickInsertRecents() {
    val call = RuntimeCallId.CUSTOM_STICKERS_RUNTIME_FOLLOW_RECENT_STICKERS
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    val reference = RuntimeAbiCatalog.abi(call).reference
    if (instructions.any { it.isMethodReference(reference) }) return
    addInstructions(
        0,
        """
            ${RuntimeCallEmitter.invoke(call, "p5")}
            move-result-object p5
        """.trimIndent(),
    )
}

private class StickerPanel(
    val classType: String,
    val sendMethod: String,
    val recentsMethod: String,
    val recentsReturnType: String,
)

// shortcut: obfuscated 18.8.3 names, move to version bindings when porting. In order:
// PagerController, TabletPagerController, StickerSimplifiedController; Image; RecentImages.
private val STICKER_PANELS = listOf(
    StickerPanel("Ljso;", "o", "f", "Ljava/util/List;"),
    StickerPanel("Ljuf;", "w", "j", "Ljava/util/List;"),
    StickerPanel("Ljto;", "n", "e", "Lwyx;"),
)
// ExpressionQueryResultsSuperInsertItemProvider, 18.8.3.
private const val QUICK_INSERT_CLASS = "Ljwc;"
private const val IMAGE_CLASS = "Lozf;"
private const val RECENT_IMAGES_LIST = "Lgtt;->e(Z)Ljava/util/List;"
