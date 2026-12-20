/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gphotos.patches.share

import app.gphotos.patches.menu.photosAccountRowPatch
import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val SHARE = "Lapp/jigar/extension/PhotosCleanShare;"
private const val INTENT = "Landroid/content/Intent;"

/** Android's own Context and Activity types; Photos' activities resolve to one of these through their superclasses. */
private val CONTEXT_ROOTS = setOf(
    "Landroid/content/Context;", "Landroid/content/ContextWrapper;", "Landroid/view/ContextThemeWrapper;",
    "Landroid/app/Activity;", "Landroid/app/Application;", "Landroid/app/Service;",
)
private val ACTIVITY_ROOTS = setOf("Landroid/app/Activity;")

/** The provider that serves the cleaned copies, and the flag the Jigar Morphe screen reads. */
private val cleanShareManifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val pkg = manifest.getAttribute("package")
            val application = document.getElementsByTagName("application").item(0) as Element
            val provider = document.createElement("provider")
            listOf(
                "android:name" to "app.jigar.extension.PhotosCleanShare",
                "android:authorities" to "$pkg.jigar.cleanshare",
                "android:exported" to "false",
                "android:grantUriPermissions" to "true",
            ).forEach { (name, value) -> provider.setAttribute(name, value) }
            application.appendChild(provider)
            document.addMenuFlag("app.jigar.menu.cleanshare")
        }
    }
}

private fun BytecodePatchContext.extendsAny(type: String, roots: Set<String>): Boolean {
    var current: String? = type
    var guard = 0
    while (current != null && guard++ < 12) {
        if (current in roots) return true
        if (current == "Ljava/lang/Object;") return false
        current = classDefByOrNull(current)?.superclass
    }
    return false
}

/** What a call becomes, or null when it is left alone. */
private fun BytecodePatchContext.wrapper(opcode: Opcode, ref: MethodReference): String? {
    val params = ref.parameterTypes.map { it.toString() }
    when (opcode) {
        Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE -> {
            if (ref.definingClass != INTENT || ref.name != "createChooser") return null
            return when (params) {
                listOf(INTENT, "Ljava/lang/CharSequence;") ->
                    "$SHARE->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;"
                listOf(INTENT, "Ljava/lang/CharSequence;", "Landroid/content/IntentSender;") ->
                    "$SHARE->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;Landroid/content/IntentSender;)Landroid/content/Intent;"
                else -> null
            }
        }
        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
            if (ref.returnType != "V") return null
            return when {
                ref.name == "startActivity" && params == listOf(INTENT) && extendsAny(ref.definingClass, CONTEXT_ROOTS) ->
                    "$SHARE->startActivity(Landroid/content/Context;Landroid/content/Intent;)V"
                ref.name == "startActivity" && params == listOf(INTENT, "Landroid/os/Bundle;") &&
                    extendsAny(ref.definingClass, CONTEXT_ROOTS) ->
                    "$SHARE->startActivity(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)V"
                ref.name == "startActivityForResult" && params == listOf(INTENT, "I") &&
                    extendsAny(ref.definingClass, ACTIVITY_ROOTS) ->
                    "$SHARE->startActivityForResult(Landroid/app/Activity;Landroid/content/Intent;I)V"
                ref.name == "startActivityForResult" && params == listOf(INTENT, "I", "Landroid/os/Bundle;") &&
                    extendsAny(ref.definingClass, ACTIVITY_ROOTS) ->
                    "$SHARE->startActivityForResult(Landroid/app/Activity;Landroid/content/Intent;ILandroid/os/Bundle;)V"
                else -> null
            }
        }
        else -> return null
    }
}

private fun candidates(method: Method): Boolean = method.implementation?.instructions?.any { instruction ->
    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
    ref.name == "createChooser" || ref.name == "startActivity" || ref.name == "startActivityForResult"
} == true

/**
 * Clean shares, on by default.
 *
 * Every place Photos starts another app or opens the share sheet goes through PhotosCleanShare, which points a
 * send intent's photos at a provider serving a cleaned copy and starts everything else untouched. Anchored on
 * Android's own method names (startActivity, startActivityForResult, Intent.createChooser), which obfuscation
 * cannot rename; invoke-super calls inside Photos' own overrides are left alone.
 */
@Suppress("unused")
val cleanSharesPatch = bytecodePatch(
    name = "Clean shares (Google Photos)",
    description = "Photos you share go out without location and camera details, like MIUI's share. Your originals " +
        "are not changed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GPHOTOS)
    category("Library tools")
    dependsOn(menuPatch, cleanShareManifest, photosAccountRowPatch)

    execute {
        var total = 0
        classDefForEach { def ->
            if (def.type.startsWith("Lapp/")) return@classDefForEach
            if (def.methods.none(::candidates)) return@classDefForEach
            mutableClassDefBy(def).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                    val target = wrapper(instruction.opcode, ref) ?: return@forEachIndexed
                    val smali = when (val call = method.getInstruction(index)) {
                        is FiveRegisterInstruction -> {
                            val registers = listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)
                                .take(call.registerCount).joinToString(", ") { "v$it" }
                            "invoke-static {$registers}, $target"
                        }
                        is RegisterRangeInstruction -> {
                            val first = call.startRegister
                            "invoke-static/range {v$first .. v${first + call.registerCount - 1}}, $target"
                        }
                        else -> return@forEachIndexed
                    }
                    method.replaceInstruction(index, smali)
                    total++
                }
            }
        }
        if (total == 0) throw PatchException("Clean shares: no share or activity start found in Google Photos")
    }
}
