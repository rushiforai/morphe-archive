/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/InstallBesideMetaAppsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Version-independent Meta app coexistence (AndroidManifest + DEX)

package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Attr
import org.w3c.dom.Element

private const val META_PREFIX = "com.facebook."
private const val ZAXOR_PREFIX = "app.zaxor.orca."
private const val APP_COMMUNICATION = "com.facebook.permission.prod.FB_APP_COMMUNICATION"
private const val RECEIVER_ACCESS = "com.facebook.receiver.permission.ACCESS"
private const val APP_COMMUNICATION_FORMAT = "com.facebook.permission.%s.FB_APP_COMMUNICATION"

private val SHARED_MANIFEST_PERMS = setOf(APP_COMMUNICATION, RECEIVER_ACCESS)
private val SHARED_DEX_STRINGS = setOf(APP_COMMUNICATION, RECEIVER_ACCESS, APP_COMMUNICATION_FORMAT)

private fun renameSharedPermission(value: String): String =
    ZAXOR_PREFIX + value.removePrefix(META_PREFIX)

/**
 * Safely namespaces Meta's cross-app signature permissions across both AndroidManifest.xml and DEX
 * bytecode so a re-signed Messenger installs cleanly beside stock/patched Facebook, Instagram, and
 * Threads without stripping signature protection or relying on fragile hardcoded build counts.
 */
@Suppress("unused")
val installBesideMetaAppsPatch = patch(
    name = "Coexist beside official Meta suite",
    description = "Namespaces shared Meta signature permissions in AndroidManifest and DEX so patched Messenger installs cleanly beside Facebook and other Meta apps without breaking component security.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.INSTALL_BESIDE_META_APPS)

        // 1) Manifest: dynamically rename every mention (declaration, uses-permission, component guards)
        // while preserving android:protectionLevel="signature".
        var renamedManifestAttrs = 0
        document("AndroidManifest.xml").use { doc ->
            val elements = doc.getElementsByTagName("*")
            val attrsToUpdate = mutableListOf<Attr>()
            for (i in 0 until elements.length) {
                val el = elements.item(i) as? Element ?: continue
                val attrs = el.attributes
                for (j in 0 until attrs.length) {
                    val attr = attrs.item(j) as? Attr ?: continue
                    if (attr.value in SHARED_MANIFEST_PERMS) {
                        attrsToUpdate.add(attr)
                    }
                }
            }
            if (attrsToUpdate.isEmpty()) {
                throw PatchException("Messenger coexistence: No shared Meta permissions found in AndroidManifest.xml")
            }
            for (attr in attrsToUpdate) {
                attr.value = renameSharedPermission(attr.value)
                renamedManifestAttrs++
            }
        }

        // 2) DEX: dynamically rename matching CONST_STRING / CONST_STRING_JUMBO loads across non-extension classes.
        val classesToPatch = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string in SHARED_DEX_STRINGS
                } == true
            }
            if (hits) classesToPatch.add(cls.type)
        }

        for (type in classesToPatch) {
            val mutableCls = mutableClassDefBy(type)
            for (method in mutableCls.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices) {
                    val ins = insns[idx]
                    if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val str = ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                    if (str !in SHARED_DEX_STRINGS) continue
                    val reg = (ins as OneRegisterInstruction).registerA
                    val renamed = renameSharedPermission(str)
                    val op = if (ins.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                    method.replaceInstruction(idx, "$op v$reg, \"$renamed\"")
                }
            }
        }
    }
}
