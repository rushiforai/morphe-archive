/*
 * Copyright 2025 Morphe.
 * https://github.com/MorpheApp/morphe-patches-template
 */

package app.template.patches.shared.patching

import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * True when this APK already carries this patch.
 *
 * The pin/arrange patch inserts hooks at fixed offsets, so it cannot tell an unpatched method from
 * one it has already patched: running it twice would inject the extension twice into the same method
 * and put two copies in the APK. The hook call itself is the evidence - it only exists if this patch
 * (or a bundle carrying it) has already run.
 *
 * Callers use this to return early rather than to fail. Re-running the whole bundle over its own
 * output, and adding a patch to an already-patched APK, are both normal workflows; neither should
 * abort in the user's face over work that is already done.
 *
 * @param method the method this patch is about to inject into.
 * @param extensionOwner the extension class the hook calls, e.g.
 *   `"app/template/extension/playfy/Pins"` - matched as `L<extensionOwner>;`.
 */
internal fun alreadyPatched(method: Method, extensionOwner: String): Boolean {
    val hookClass = "L$extensionOwner;"
    return method.implementation?.instructions?.any { insn ->
        (insn as? ReferenceInstruction)
            ?.reference
            ?.let { it is MethodReference && it.definingClass == hookClass }
            ?: false
    } ?: false
}

/**
 * True when [className]'s `<clinit>` has had its `native-lib` load removed by an earlier run.
 *
 * Once that load is gone there is nothing left to match, so its *absence* is the evidence that the
 * patch is already in place - not a malformed APK.
 *
 * IMPORTANT: this only answers correctly for a class that genuinely loads a native library in the
 * stock APK. It cannot tell "the load was removed" from "this class never had one", and in the second
 * case it returns true on a completely unpatched APK and silently skips the patch. That is exactly
 * what happened to PlayZ: Lwc/d;'s <clinit> never loads anything, the guard fired on stock, the
 * anti-tamper work was skipped, and the resulting APK crashed on launch.
 *
 * Only call this for a class you have confirmed loads `native-lib` in stock. Otherwise write a
 * positive check for what the patch itself removed - see PlayZ's `dataHelperAlreadyCleaned()`.
 *
 * Read-only: `classDefByOrNull` plus raw instructions, so asking cannot repackage dex.
 */
internal fun BytecodePatchContext.apkAlreadyPatched(className: String): Boolean {
    val clinit = classDefByOrNull(className)
        ?.methods
        ?.firstOrNull { it.name == "<clinit>" && it.parameterTypes.isEmpty() }
        ?: return false
    val loadsNativeLib = clinit.implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == "Ljava/lang/System;" && ref.name == "loadLibrary"
    } ?: false
    return !loadsNativeLib
}
