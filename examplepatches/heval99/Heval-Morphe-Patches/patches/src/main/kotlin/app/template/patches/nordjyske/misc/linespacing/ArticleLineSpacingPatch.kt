package app.template.patches.nordjyske.misc.linespacing

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_FYENS
import app.template.patches.shared.Constants.COMPATIBILITY_JYDSKEVESTKYSTEN
import app.template.patches.shared.Constants.COMPATIBILITY_NORDJYSKE
import app.template.patches.shared.Constants.COMPATIBILITY_STIFTEN
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PATCH = "Article line spacing"
private const val WEB_VIEW_HELPER = "Lcom/kaldorgroup/pugpigbolt/ui/webview/WebViewHelper;"

// The article page only: the front pages and other lists have clients of their own.
private const val ARTICLE_CLIENT = "Lcom/kaldorgroup/pugpigbolt/ui/views/ContentWebLayout\$ContentWebViewClient;"
private const val PAGE_PARAMETERS = "Landroid/webkit/WebView;Ljava/lang/String;"
private const val LINE_SPACING_METHOD = "hevalLineSpacing"

// Nordjyske's own spacing is about 1.9, the other papers use 1.5: the default has to be wider than both.
private val LINE_SPACINGS = mapOf(
    "1.4" to "1.4",
    "1.6" to "1.6",
    "1.8" to "1.8",
    "2.0" to "2.0",
    "2.2" to "2.2",
)

/**
 * The app sets its font size with a script on the article page, when the page shows and when it is loaded. The line
 * spacing goes the same way, right after it: one style rule for paragraphs, added once per page. The height has no unit,
 * so it is a multiple of the text size and grows with the app's own font size setting.
 */
@Suppress("unused")
val articleLineSpacingPatch = bytecodePatch(
    name = PATCH,
    description = "Sets the space between the lines in articles.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NORDJYSKE, COMPATIBILITY_FYENS, COMPATIBILITY_STIFTEN, COMPATIBILITY_JYDSKEVESTKYSTEN)

    val lineSpacing = stringOption(
        key = "lineSpacing",
        default = "2.0",
        values = LINE_SPACINGS,
        title = "Line spacing",
        description = "The height of a line, as a multiple of the text size. Nordjyske itself uses about 1.9, the other papers 1.5.",
        required = true,
    ) { value -> LINE_SPACINGS.values.any { it == value } }

    execute {
        // Only a value of the list ever reaches the script.
        val chosen = LINE_SPACINGS.values.singleOrNull { it == lineSpacing.value }
            ?: throw PatchException("$PATCH: \"${lineSpacing.value}\" is not one of ${LINE_SPACINGS.values}")

        // 1. The script, in a method beside injectFontSize and with the same check of the page's address.
        val helper = mutableClassDefBy(WEB_VIEW_HELPER)
        fun has(name: String, parameters: String, type: String) = helper.methods.count {
            it.name == name && it.parameterTypes.joinToString("") == parameters && it.returnType == type && AccessFlags.STATIC.isSet(it.accessFlags)
        } == 1
        if (!has("injectFontSize", PAGE_PARAMETERS, "V") || !has("isBridgeSafeUrl", "Ljava/lang/String;", "Z")) {
            throw PatchException("$PATCH: the app sets its font size differently")
        }
        val script = "(function(){var d=document,i='heval-line-spacing';if(d.getElementById(i))return;" +
            "var s=d.createElement('style');s.id=i;s.textContent='p{line-height:$chosen!important}';" +
            "(d.head||d.documentElement).appendChild(s);})()"
        helper.methods.add(
            ImmutableMethod(
                helper.type,
                LINE_SPACING_METHOD,
                listOf("Landroid/webkit/WebView;", "Ljava/lang/String;").map { ImmutableMethodParameter(it, null, null) },
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(4),
            ).toMutable().apply {
                addInstructionsWithLabelsChecked(
                    0,
                    """
                        invoke-static { p1 }, $WEB_VIEW_HELPER->isBridgeSafeUrl(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :done
                        const-string v0, "$script"
                        const/4 v1, 0x0
                        invoke-virtual { p0, v0, v1 }, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
                        :done
                        return-void
                    """,
                )
            },
        )

        // 2. Called where the article page gets its font size.
        val client = mutableClassDefBy(ARTICLE_CLIENT)
        for (name in listOf("onPageCommitVisible", "onPageFinished")) {
            val callback = client.methods.singleOrNull { it.name == name && it.parameterTypes.joinToString("") == PAGE_PARAMETERS }
                ?: throw PatchException("$PATCH: the article page has no $name")
            val code = callback.implementation!!.instructions.toList()
            val fontSize = code.indices.singleOrNull {
                val call = (code[it] as? ReferenceInstruction)?.reference as? MethodReference
                code[it].opcode == Opcode.INVOKE_STATIC && call?.definingClass == WEB_VIEW_HELPER && call.name == "injectFontSize"
            } ?: throw PatchException("$PATCH: $name does not set the font size once")
            val (view, url) = (code[fontSize] as FiveRegisterInstruction).let { it.registerC to it.registerD }
            callback.requireNoBranchTargetAt(fontSize + 1, PATCH)
            callback.addInstructionChecked(
                fontSize + 1,
                "invoke-static { v$view, v$url }, $WEB_VIEW_HELPER->$LINE_SPACING_METHOD($PAGE_PARAMETERS)V",
            )
        }
    }
}
