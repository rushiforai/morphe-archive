package com.nmnvan.patches.moonsift.links

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.nmnvan.patches.moonsift.shared.Constants.APP_PACKAGE
import com.nmnvan.patches.moonsift.shared.Constants.COMPATIBILITY_MOONSIFT
import com.nmnvan.patches.moonsift.shared.Constants.EXTENSION_PACKAGE
import com.nmnvan.patches.moonsift.shared.addInstructionsAtControlFlowLabel
import com.nmnvan.patches.moonsift.shared.setPatchFlag
import com.nmnvan.patches.moonsift.shared.webHookPatch

private const val LINK_HOOK = "$EXTENSION_PACKAGE/links/LinkHook;"

/**
 * If [instruction] opens a link outside the app, returns the register holding the Uri; otherwise null.
 *
 * The app opens links in two ways: `new Intent(ACTION_VIEW, uri)` and `CustomTabsIntent.launchUrl(context, uri)`.
 * In both the Uri is the third register of the call (after `this` and the action / context).
 */
private fun uriRegisterOfLinkCall(instruction: Instruction): Int? {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    val parameters = reference.parameterTypes.map { it.toString() }
    val isLinkCall = when (reference.definingClass) {
        "Landroid/content/Intent;" ->
            reference.name == "<init>" && parameters == listOf("Ljava/lang/String;", "Landroid/net/Uri;")
        "Landroidx/browser/customtabs/CustomTabsIntent;" ->
            reference.name == "launchUrl" && parameters == listOf("Landroid/content/Context;", "Landroid/net/Uri;")
        else -> false
    }
    if (!isLinkCall) return null

    return when (instruction) {
        is FiveRegisterInstruction -> instruction.registerE
        is RegisterRangeInstruction -> instruction.startRegister + 2
        else -> null
    }
}

private fun MutableMethod.linkCalls(): List<Pair<Int, Int>> =
    implementation?.instructions?.withIndex()?.mapNotNull { (index, instruction) ->
        uriRegisterOfLinkCall(instruction)?.let { register -> index to register }
    } ?: emptyList()

@Suppress("unused")
val cleanLinksPatch = bytecodePatch(
    name = "Clean outgoing links",
    description = "Opens product links on the real store page, without the Skimlinks redirect " +
        "(blocked by ad blockers) and without utm and other tracking parameters.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MOONSIFT)
    dependsOn(webHookPatch)

    execute {
        var hooked = 0

        classDefForEach { classDef ->
            if (!classDef.type.startsWith(APP_PACKAGE)) return@classDefForEach

            // Check on the read-only class first, so only classes that need it are copied for editing.
            val hasLinkCall = classDef.methods.any { method ->
                method.implementation?.instructions?.any { uriRegisterOfLinkCall(it) != null } == true
            }
            if (!hasLinkCall) return@classDefForEach

            mutableClassDefBy(classDef).methods.forEach { method ->
                // Last call first, so earlier indices stay valid while inserting.
                method.linkCalls().asReversed().forEach { (index, register) ->
                    method.addInstructionsAtControlFlowLabel(
                        index,
                        """
                            invoke-static/range { v$register .. v$register }, $LINK_HOOK->sanitize(Landroid/net/Uri;)Landroid/net/Uri;
                            move-result-object v$register
                        """
                    )
                    hooked++
                }
            }
        }

        // MainActivity (popup), AndroidMoonLauncher (x2) and TextComponents at the time of writing.
        if (hooked < 3) throw PatchException("Expected at least 3 link call sites, hooked $hooked")

        setPatchFlag("cleanLinks")
    }
}
