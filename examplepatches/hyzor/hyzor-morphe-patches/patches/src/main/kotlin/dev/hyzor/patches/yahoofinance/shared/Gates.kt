/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import dev.hyzor.patches.yahoofinance.shared.Constants.ARTICLE_CLEANUP
import dev.hyzor.patches.yahoofinance.shared.Constants.FINANCE_FLAGS

/*
 * Yahoo Finance reads all feature flags through one class, config/c: a() is the value with
 * any override applied, and c() the value itself. The flag's key is the string in field a.
 * offFlags puts a check at the top of both: when FinanceFlags.<check>(key) says the flag is
 * on the patch's list, the flag reads as off.
 */

private const val FLAG = "Lcom/yahoo/mobile/client/android/finance/config/c;"

internal object FlagValueFingerprint : Fingerprint(
    definingClass = FLAG,
    name = "a",
    parameters = emptyList(),
    returnType = "Z",
)

internal object FlagServerValueFingerprint : Fingerprint(
    definingClass = FLAG,
    name = "c",
    parameters = emptyList(),
    returnType = "Z",
)

/** Whether the boolean [key] option of [patch] is switched on. */
internal fun isOptionOn(patch: Patch, key: String): Boolean = runCatching { patch.options[key].value == true }.getOrDefault(false)

internal fun Method.parameterRegisterCount() = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
    if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

/**
 * Puts [gate] at the top of the method. The gate may use v0 and jumps to :msp_orig to run the
 * original code. v0 must be a local, not a parameter, so the original code still gets its
 * arguments: a method without locals is refused.
 *
 * Each call prepends its gate in front of the previous one and points :msp_orig at it, so
 * several patches calling [offFlags] compose instead of replacing each other's gate.
 */
internal fun MutableMethod.prependGate(gate: String) {
    val implementation = implementation ?: throw PatchException("$definingClass->$name has no code")
    if (implementation.registerCount <= parameterRegisterCount()) {
        throw PatchException("$definingClass->$name has no free register for the gate")
    }
    addInstructions(0, gate, ExternalLabel("msp_orig", getInstruction(0)))
}

/** The method takes these parameter types and returns [returnType]. */
internal fun Method.hasSignature(returnType: String, vararg parameters: String) = this.returnType == returnType && parameterTypes.map { it.toString() } == parameters.toList()

/**
 * Runs [action] on every method that [methodFilter] accepts in the classes [classFilter]
 * accepts, and returns how many there were. Classes are collected first and changed after,
 * since mutableClassDefBy swaps the class map entry.
 */
internal fun forEachMatchingMethod(
    classFilter: (ClassDef) -> Boolean,
    methodFilter: (Method) -> Boolean,
    action: (MutableMethod) -> Unit,
): Int {
    val types = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classFilter(classDef) && classDef.methods.any(methodFilter)) types += classDef.type
    }
    var count = 0
    types.forEach { type ->
        mutableClassDefBy(type).methods.filter(methodFilter).forEach {
            action(it)
            count++
        }
    }
    return count
}

internal fun offFlags(check: String) {
    listOf(FlagValueFingerprint, FlagServerValueFingerprint).forEach {
        it.method.prependGate(
            """
                iget-object v0, p0, $FLAG->a:Ljava/lang/String;
                invoke-static { v0 }, $FINANCE_FLAGS->$check(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :msp_orig
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}

/**
 * Article pages are finance.yahoo.com pages in a WebView, hosted in Compose.
 * Every WebView client (a class that extends WebViewClient, directly or not,
 * and has its own onPageFinished) now calls ArticleCleanup.<method>(view, url) first, which
 * adds a script to Yahoo pages. Returns how many clients were changed.
 */
internal fun onArticlePageFinished(method: String): Int {
    // Every class that extends WebViewClient, directly or through another client class, from
    // the app or a library. ArticleCleanup only acts on yahoo.com pages.
    val clients = mutableSetOf("Landroid/webkit/WebViewClient;", "Landroidx/webkit/WebViewClientCompat;")
    val parents = mutableMapOf<String, String?>()
    classDefForEach { parents[it.type] = it.superclass }
    var grew = true
    while (grew) {
        grew = false
        parents.forEach { (type, parent) ->
            if (parent != null && parent in clients && clients.add(type)) grew = true
        }
    }
    val count = forEachMatchingMethod(
        classFilter = { it.type in clients && !it.type.startsWith("Ldev/hyzor/extension/") },
        methodFilter = {
            it.name == "onPageFinished" && it.hasSignature("V", "Landroid/webkit/WebView;", "Ljava/lang/String;")
        },
    ) {
        it.addInstructions(
            0,
            "invoke-static/range { p1 .. p2 }, $ARTICLE_CLEANUP->$method(Landroid/webkit/WebView;Ljava/lang/String;)V",
        )
    }
    if (count == 0) throw PatchException("No WebView client with onPageFinished")
    return count
}
