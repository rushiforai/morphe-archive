package semicoloncolonel.mobilestream.patches.straitstimes.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod

// The Straits Times is a Flutter app, but some sections of an article are web pages
// shown in the two Flutter WebView plugins it bundles. Every page those plugins load
// goes through a WebView call in the plugin's own Java code, which can be filtered.

internal const val ARTICLE_SECTIONS = "Lsemicoloncolonel/mobilestream/extension/straitstimes/ArticleSections;"

private val WEBVIEW_PLUGINS = listOf(
    "Lio/flutter/plugins/webviewflutter/",
    "Lcom/pichillilorenzo/flutter_inappwebview_android/",
)
private const val STRING = "Ljava/lang/String;"

/** A WebView call: its name, its parameter count, and the position of the String argument. */
internal data class WebViewLoad(val name: String, val parameters: Int, val argument: Int)

internal val HTML_LOADS = listOf(
    WebViewLoad("loadDataWithBaseURL", 5, 1),
    WebViewLoad("loadData", 3, 0),
)
internal val URL_LOADS = listOf(
    WebViewLoad("loadUrl", 1, 0),
    WebViewLoad("loadUrl", 2, 0),
)

private fun MethodReference.matches(loads: List<WebViewLoad>) = loads.firstOrNull { load ->
    name == load.name && returnType == "V" && parameterTypes.size == load.parameters &&
        parameterTypes[load.argument].toString() == STRING &&
        (definingClass == "Landroid/webkit/WebView;" || WEBVIEW_PLUGINS.any { definingClass.startsWith(it) })
}

/**
 * Passes the String argument of every [loads] call in the WebView plugins through the
 * extension's [filter] method, and returns how many calls were changed.
 */
internal fun BytecodePatchContext.filterWebViewLoads(loads: List<WebViewLoad>, filter: String): Int {
    var changed = 0
    forEachMatchingMethod(
        { classDef -> WEBVIEW_PLUGINS.any { classDef.type.startsWith(it) } },
        { method ->
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.matches(loads) != null
            } == true
        },
    ) { method ->
        val calls = method.implementation!!.instructions.withIndex().mapNotNull { (index, instruction) ->
            val load = ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.matches(loads)
            load?.let { Triple(index, instruction, it) }
        }
        // Back to front, so the earlier indices stay valid.
        calls.sortedByDescending { it.first }.forEach { (index, instruction, load) ->
            // The call's first register is the WebView, so the argument is one further on.
            val position = load.argument + 1
            val register = when (instruction) {
                is FiveRegisterInstruction -> listOf(
                    instruction.registerC, instruction.registerD, instruction.registerE,
                    instruction.registerF, instruction.registerG,
                )[position]
                is RegisterRangeInstruction -> instruction.startRegister + position
                else -> throw PatchException("${method.definingClass}->${method.name}: unexpected call form")
            }
            method.addInstructions(
                index,
                """
                    invoke-static { v$register }, $ARTICLE_SECTIONS->$filter(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
            changed++
        }
    }
    return changed
}
