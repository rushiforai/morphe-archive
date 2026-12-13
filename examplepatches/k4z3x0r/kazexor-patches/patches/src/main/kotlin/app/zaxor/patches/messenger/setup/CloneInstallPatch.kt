/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/CloneInstallPatch.kt
// Kotlin / Morphe Patcher 2.7 / Clone Messenger under a custom package name (100% Non-Root, 0 LX/* pins)

package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.PACKAGE_NAME
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

@Suppress("unused")
val cloneInstallPatch = patch(
    name = "Messenger side-by-side clone package",
    description = "Renames Messenger's package name, providers, permissions, shortcuts, and self-targeted intents so a second independent Messenger copy installs cleanly beside stock Messenger. [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch, cloneCompatPatch, installBesideMetaAppsPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageOption = stringOption(
        key = "packageName",
        default = "com.facebook.orca.x0r",
        title = "Cloned package name",
        description = "Android applicationId for the cloned Messenger install (must differ from com.facebook.orca).",
        required = true,
    ) { it != null && it != PACKAGE_NAME && PKG_REGEX.matches(it.trim()) }

    val cloneLabelOption = stringOption(
        key = "cloneAppName",
        default = "Messenger Aurora",
        title = "Cloned app label",
        description = "Optional custom launcher label for the cloned install (leave blank to keep default).",
    )

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CLONE_INSTALL)
        val newPkg = clonePackageOption.value?.trim()
            ?: throw PatchException("Messenger cloneInstall: Missing packageName option")
        val newLabel = cloneLabelOption.value?.trim().orEmpty()

        // 1) Rewrite AndroidManifest.xml package, authorities, permissions, taskAffinity, categories, queries
        var rewrites = 0
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement as? Element
                ?: throw PatchException("Messenger cloneInstall: Missing <manifest> root")
            manifest.setAttribute("package", newPkg)
            rewrites++

            val elements = doc.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val el = elements.item(i) as? Element ?: continue
                val tag = el.tagName
                val attrs = el.attributes
                for (j in 0 until attrs.length) {
                    val attr = attrs.item(j) as? Attr ?: continue
                    val name = attr.name
                    val value = attr.value
                    if (value.isNullOrEmpty()) continue

                    // Namespace Zaxor coexistence permissions per cloned package to prevent duplicate-permission install failures
                    if (value.startsWith("app.zaxor.orca.")) {
                        attr.value = value.replaceFirst("app.zaxor.orca.", "app.zaxor.$newPkg.")
                        rewrites++
                        continue
                    }
                    if (value.startsWith("app.zaxor.")) continue

                    val shouldRewrite = when {
                        name == "android:authorities" && PACKAGE_NAME in value -> true
                        name == "android:taskAffinity" && value.startsWith(PACKAGE_NAME) -> true
                        name == "android:targetPackage" && value == PACKAGE_NAME -> true
                        (tag == "permission" || tag == "uses-permission" || name == "android:permission" ||
                            name == "android:readPermission" || name == "android:writePermission") &&
                            value.startsWith("$PACKAGE_NAME.") -> true
                        tag == "category" && name == "android:name" && value == PACKAGE_NAME -> true
                        tag == "meta-data" && name == "android:value" && value.startsWith(PACKAGE_NAME) -> true
                        tag == "package" && name == "android:name" && value == PACKAGE_NAME -> true
                        else -> false
                    }
                    if (shouldRewrite) {
                        attr.value = value.replace(PACKAGE_NAME, newPkg)
                        rewrites++
                    }
                }
                if (tag == "application" && newLabel.isNotEmpty()) {
                    el.setAttribute("android:label", newLabel)
                }
            }
        }

        // 2) Rewrite shortcuts XML targetPackage if present
        val xmlDir = resourceFile("res/xml")
        if (xmlDir.isDirectory) {
            xmlDir.listFiles { f -> f.isFile && f.extension == "xml" }?.forEach { file ->
                val txt = file.readText()
                if (PACKAGE_NAME in txt) {
                    file.writeText(txt.replace("android:targetPackage=\"$PACKAGE_NAME\"", "android:targetPackage=\"$newPkg\""))
                    rewrites++
                }
            }
        }

        // 3) Rewrite self-targeted Intent.setPackage("com.facebook.orca") & cloned coexistence permission strings in DEX
        val dexTargets = LinkedHashSet<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                val code = m.implementation?.instructions?.toList() ?: return@any false
                code.indices.any { i ->
                    val ins = code[i]
                    val str = ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ?: return@any false
                    if (str.startsWith("app.zaxor.orca.")) return@any true
                    if (str != PACKAGE_NAME) return@any false
                    val reg = (ins as? OneRegisterInstruction)?.registerA ?: return@any false
                    (i + 1 until minOf(code.size, i + 6)).any { j ->
                        val ref = (code[j] as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Landroid/content/Intent;" &&
                            ref.name == "setPackage" &&
                            code[j].invokeRegisters().getOrNull(1) == reg
                    }
                }
            }
            if (hits) dexTargets.add(cls.type)
        }
        for (clsType in dexTargets) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                for (i in code.indices) {
                    val ins = code[i]
                    if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val str = ((ins as ReferenceInstruction).reference as? StringReference)?.string ?: continue
                    val reg = (ins as OneRegisterInstruction).registerA
                    if (str.startsWith("app.zaxor.orca.")) {
                        val renamed = str.replaceFirst("app.zaxor.orca.", "app.zaxor.$newPkg.")
                        m.replaceInstruction(i, "const-string/jumbo v$reg, \"$renamed\"")
                        rewrites++
                        continue
                    }
                    if (str != PACKAGE_NAME) continue
                    val feedsSetPkg = (i + 1 until minOf(code.size, i + 6)).any { j ->
                        val ref = (code[j] as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Landroid/content/Intent;" &&
                            ref.name == "setPackage" &&
                            code[j].invokeRegisters().getOrNull(1) == reg
                    }
                    if (feedsSetPkg) {
                        m.replaceInstruction(i, "const-string/jumbo v$reg, \"$newPkg\"")
                        rewrites++
                    }
                }
            }
        }

        if (rewrites < 5) {
            throw PatchException("Messenger cloneInstall: Expected >= 5 clone rewrites, got $rewrites")
        }
    }
}
