package app.jaydenlu.patches.gboard.customemoji

import app.jaydenlu.patches.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File

private const val EXTENSION = "Lapp/jaydenlu/extension/gboard/CustomEmojiFont;"

/** Must match CustomEmojiFont.ASSET in the extension. */
internal const val FONT_ASSET = "assets/jaydenlu/custom_emoji_font"
internal val FONT_EXTENSIONS = setOf("ttf", "otf", "ttc")

private const val EMOJI_VIEW = "Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;"
private const val TEXT_PAINT = "Landroid/text/TextPaint;"

/** EmojiCompatManager (obfuscated): its static initializer names this flag. */
internal object EmojiCompatManagerFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("emoji_compat_app_whitelist", "emoji_compat_version_representatives"),
)

// Gboard's EmojiView draws its emoji into a bitmap on a background thread. That task copies the
// view's Paint into a TextPaint, asks EmojiCompatManager whether EmojiCompat is ready, and if it
// is, turns the emoji into EmojiCompat spans. The spans draw glyphs of Google's Noto Color Emoji
// Compat font whatever font the paint has. The hook sets the custom font on the TextPaint right
// after the copy and answers "not ready" to that one question, so the emoji is drawn as plain
// text with the custom font. EmojiCompat itself stays on for everything else.
private val customEmojiFontHooksPatch = bytecodePatch {
    extendWith("extensions/gboard.mpe")

    execute {
        val manager = EmojiCompatManagerFingerprint.matchOrNull()?.classDef?.type
            ?: throw PatchException("Gboard's EmojiCompatManager was not found")

        val renderers = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (rendererHook(method, manager) != null) renderers += classDef to method
            }
        }
        if (renderers.size != 1) {
            throw PatchException("Expected one Gboard emoji bitmap renderer, found ${renderers.size}")
        }
        val (rendererClass, rendererMethod) = renderers.single()
        val hook = rendererHook(rendererMethod, manager)!!
        val method = mutableClassDefBy(rendererClass).methods.single { it == rendererMethod }

        // The later index first, so the earlier one still points at the same instruction.
        method.addInstructions(
            hook.readyResultIndex + 1,
            """
                invoke-static/range { v${hook.readyRegister} .. v${hook.readyRegister} }, $EXTENSION->useEmojiCompat(Z)Z
                move-result v${hook.readyRegister}
            """.trimIndent(),
        )
        method.addInstructions(
            hook.paintCopyIndex + 1,
            "invoke-static/range { v${hook.paintRegister} .. v${hook.paintRegister} }, " +
                "$EXTENSION->apply($TEXT_PAINT)V",
        )

        // The renderer has no Context. Every EmojiView constructor hands its own to the extension.
        val emojiView = mutableClassDefBy(
            classDefByOrNull(EMOJI_VIEW) ?: throw PatchException("Gboard's EmojiView was not found"),
        )
        val constructors = emojiView.methods.filter {
            it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Context;"
        }
        if (constructors.isEmpty()) throw PatchException("EmojiView has no constructor with a Context")
        constructors.forEach { constructor ->
            constructor.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, $EXTENSION->init(Landroid/content/Context;)V",
            )
        }
    }
}

private class RendererHook(
    val paintCopyIndex: Int,
    val paintRegister: Int,
    val readyResultIndex: Int,
    val readyRegister: Int,
)

/**
 * Finds `textPaint.set(paint)` followed by `EmojiCompatManager.isReady()` and its result in
 * [method], or null when the method has no such code.
 */
private fun rendererHook(method: Method, manager: String): RendererHook? {
    val instructions = method.implementation?.instructions?.toList() ?: return null

    val copy = instructions.indexOfFirst { instruction ->
        val reference = instruction.methodReference() ?: return@indexOfFirst false
        instruction.opcode == Opcode.INVOKE_VIRTUAL && reference.definingClass == TEXT_PAINT &&
            reference.name == "set" && reference.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Paint;")
    }
    if (copy < 0) return null

    // The check is a few instructions after the copy: a no-argument boolean method of the manager.
    val ready = (copy + 1 until minOf(instructions.size, copy + 8)).firstOrNull { index ->
        val reference = instructions[index].methodReference() ?: return@firstOrNull false
        instructions[index].opcode == Opcode.INVOKE_VIRTUAL && reference.definingClass == manager &&
            reference.parameterTypes.isEmpty() && reference.returnType == "Z"
    } ?: return null
    val result = instructions.getOrNull(ready + 1)
    if (result?.opcode != Opcode.MOVE_RESULT) return null

    return RendererHook(
        paintCopyIndex = copy,
        paintRegister = (instructions[copy] as FiveRegisterInstruction).registerC,
        readyResultIndex = ready + 1,
        readyRegister = (result as OneRegisterInstruction).registerA,
    )
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.methodReference() =
    (this as? ReferenceInstruction)?.reference as? MethodReference

@Suppress("unused")
val customEmojiFontPatch = resourcePatch(
    name = "Custom emoji font",
    description = "Draws the emoji of Gboard's emoji picker with an emoji font file from your device, " +
        "for example a color emoji font converted for Android. Only Gboard's own emoji change; " +
        "other apps keep the system emoji, and Emoji Kitchen stickers stay as they are.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(customEmojiFontHooksPatch)

    val fontPath by stringOption(
        key = "fontPath",
        title = "Emoji font file",
        // Morphe Manager adds a file picker button to a string option whose description says "file path".
        description = "File path of a color emoji .ttf, .otf or .ttc font on this device. " +
            "Tap the file button next to the field to pick it from internal storage or Downloads, " +
            "or type it, for example /storage/emulated/0/Download/Twemoji.Mozilla.ttf. " +
            "It must be in a format Android can draw (CBDT/CBLC or COLR), not Apple's sbix .ttc. " +
            "The patcher needs permission to read the file.",
        required = true,
    )

    execute {
        val path = fontPath?.trim().orEmpty()
        if (path.isEmpty()) {
            throw PatchException("Set the \"Emoji font file\" option to the path of an emoji font file")
        }
        val fontFile = File(path)
        if (!fontFile.isFile) {
            throw PatchException("Emoji font file not found: ${fontFile.absolutePath}")
        }
        val extension = fontFile.extension.lowercase()
        if (extension !in FONT_EXTENSIONS) {
            throw PatchException("The emoji font file must be one of $FONT_EXTENSIONS, got: ${fontFile.name}")
        }
        checkFontTables(fontFile)

        val target = get(FONT_ASSET, false)
        target.parentFile?.mkdirs()
        fontFile.copyTo(target, overwrite = true)
    }
}
