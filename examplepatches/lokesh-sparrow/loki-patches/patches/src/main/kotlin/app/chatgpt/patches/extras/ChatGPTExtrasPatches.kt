/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.extras

import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.loki.patches.universal.menuFlagPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val EXTRAS = "Lapp/loki/extension/ChatGPTExtras;"

/** ChatGPT 1.2026.328's own (obfuscated) class, looked up by name; fails the patch, not the phone, if it is gone. */
private fun BytecodePatchContext.method(type: String, what: String, match: (MutableMethod) -> Boolean): MutableMethod =
    try {
        mutableClassDefBy(type).methods.first(match)
    } catch (e: Exception) {
        throw PatchException("ChatGPT: $what not found in this version ($type)")
    }

/** The one method that loads all of [strings]. */
private fun BytecodePatchContext.classDefByStrings(vararg strings: String): MutableMethod {
    var found: Pair<String, com.android.tools.smali.dexlib2.iface.Method>? = null
    classDefForEach { def ->
        def.methods.forEach { m ->
            val loaded = m.implementation?.instructions?.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
            }?.toSet() ?: return@forEach
            if (strings.all { it in loaded }) found = def.type to m
        }
    }
    val (type, m) = found ?: throw PatchException("ChatGPT: Settings list builder not found")
    return mutableClassDefBy(type).methods.first {
        it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
    }
}

private fun BytecodePatchContext.requireClasses(vararg types: String) = types.forEach {
    try { mutableClassDefBy(it) } catch (e: Exception) { throw PatchException("ChatGPT: class $it missing") }
}

private val settingsRowLabel = resourcePatch {
    execute {
        // Loki's puzzle piece (same shape as in the Loki menu), as a ChatGPT icon file.
        val icons = get("assets").resolve("composeResources/com.openai.kmp.platform.design.resources/drawable")
        if (!icons.isDirectory) throw PatchException("ChatGPT: icon folder not found")
        icons.resolve("loki_puzzle_24.xml").writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp"
                android:height="24dp"
                android:viewportWidth="24"
                android:viewportHeight="24">
                <path
                    android:fillColor="#FF000000"
                    android:pathData="M20.5,11H19V7c0,-1.1 -0.9,-2 -2,-2h-4V3.5C13,2.12 11.88,1 10.5,1S8,2.12 8,3.5V5H4c-1.1,0 -1.99,0.9 -1.99,2v3.8H3.5c1.49,0 2.7,1.21 2.7,2.7s-1.21,2.7 -2.7,2.7H2V20c0,1.1 0.9,2 2,2h3.8v-1.5c0,-1.49 1.21,-2.7 2.7,-2.7 1.49,0 2.7,1.21 2.7,2.7V22H17c1.1,0 2,-0.9 2,-2v-4h1.5c1.38,0 2.5,-1.12 2.5,-2.5S21.88,11 20.5,11z" />
            </vector>
            """.trimIndent() + "\n",
        )
        document("res/values/strings.xml").use { document ->
            val root = document.documentElement
            for (i in 0 until root.childNodes.length) {
                val node = root.childNodes.item(i)
                if (node is Element && node.getAttribute("name") == "loki_patches_row") return@use
            }
            root.appendChild(document.createElement("string").apply {
                setAttribute("name", "loki_patches_row")
                textContent = "Loki Patches"
            })
        }
    }
}

/**
 * The Loki Patches card in ChatGPT's Settings, above Log out. Part of the Loki Patches screen itself, like the
 * entry in every other app: not listed as a patch of its own, it comes with any ChatGPT patch.
 */
internal val settingsRowPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuPatch)
    dependsOn(settingsRowLabel)

    execute {
        requireClasses("Llr51;", "Lk7e0;", "Lzq51;", "Loke0;", "Lj7e0;", "Lx760;", "Lsd21;", "Lyb70;", "Lvq51;", "Lzw51;", "La741;", "Lh0l0;")

        // The Settings list is built in one lambda (pxn0.invoke): one section after another, the always-present
        // "misc_section" (General ... Ads controls), then "logout_section" only on some setups. Our own card is
        // added right after misc_section is added, so it sits just below that card and above Log out.
        val build = classDefByStrings("misc_section", "data_controls")
        val code = build.implementation!!.instructions.toList()
        val misc = code.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "misc_section"
        }
        val add = (misc + 1 until code.size).first {
            (code[it].opcode == Opcode.INVOKE_INTERFACE || code[it].opcode == Opcode.INVOKE_VIRTUAL) &&
                ((code[it] as ReferenceInstruction).reference as MethodReference).name == "add"
        }
        val sections = (build.getInstruction(add) as FiveRegisterInstruction).registerC
        val after = if (code.getOrNull(add + 1)?.opcode == Opcode.MOVE_RESULT) add + 2 else add + 1
        build.addInstruction(after, "invoke-static/range {v$sections .. v$sections}, $EXTRAS->settingsSection(Ljava/util/List;)V")

        // Settings click handler: wx51.?(zq51) -> void.
        val click = method("Lwx51;", "settings click handler") {
            it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf("Lzq51;")
        }
        click.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p1}, $EXTRAS->settingsAction(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :loki_keep
                return-void
            """,
            ExternalLabel("loki_keep", click.getInstruction(0)),
        )
    }
}

@Suppress("unused")
val temporaryByDefaultPatch = bytecodePatch(
    name = "Temporary chats by default (ChatGPT)",
    description = "Every new chat starts as a temporary chat: not saved to history, not used for training.",
    default = false,
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.loki.menu.tempchat"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        // jc00.g(...) is the new-conversation builder (106 callers). Param 10 (p9) is isTemporaryChat,
        // the second-to-last int (p38) is the defaults mask whose bit 1024 means "not temporary".
        val build = method("Ljc00;", "new chat builder") {
            it.returnType == "Lpc00;" && it.parameterTypes.size == 40 && it.parameterTypes[9].toString() == "Z"
        }
        build.addInstructions(
            0,
            """
                invoke-static/range {p9 .. p9}, $EXTRAS->temporary(Z)Z
                move-result p9
                invoke-static/range {p38 .. p38}, $EXTRAS->temporaryMask(I)I
                move-result p38
            """,
        )
    }
}

@Suppress("unused")
val plainCopyPatch = bytecodePatch(
    name = "Copy answers as plain text (ChatGPT)",
    description = "Copying an answer gives clean text: no ** stars, # headings or [link](...) marks. Code is kept as is.",
    default = false,
) {
    category("Feature")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.loki.menu.plaincopy"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        var changed = 0
        classDefForEach { def ->
            if (def.type.startsWith("Lapp/loki/")) return@classDefForEach
            val hits = def.methods.mapNotNull { m ->
                val idx = m.implementation?.instructions?.withIndex()?.filter { (_, ins) ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((ins as ReferenceInstruction).reference as MethodReference).let {
                            it.definingClass == "Landroid/content/ClipboardManager;" && it.name == "setPrimaryClip"
                        }
                }?.map { it.index }.orEmpty()
                if (idx.isEmpty()) null else m to idx
            }
            if (hits.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            hits.forEach { (m, idx) ->
                val target = mutable.methods.first { it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType }
                idx.forEach { i ->
                    val ins = target.getInstruction(i) as FiveRegisterInstruction
                    target.replaceInstruction(
                        i,
                        "invoke-static {v${ins.registerC}, v${ins.registerD}}, $EXTRAS->setClip(Landroid/content/ClipboardManager;Landroid/content/ClipData;)V",
                    )
                    changed++
                }
            }
        }
        if (changed == 0) throw PatchException("ChatGPT: no copy-to-clipboard call found")
        java.util.logging.Logger.getLogger("Loki").info("Copy answers as plain text (ChatGPT): $changed copy calls routed")
    }
}

@Suppress("unused")
val ownBrowserPatch = bytecodePatch(
    name = "Open links in your browser (ChatGPT)",
    description = "Links open in your default browser app instead of ChatGPT's in-app browser tab.",
    default = false,
) {
    category("Feature")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.loki.menu.extbrowser"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        // Custom-tab builder h1y.a(): fills the VIEW intent with tab extras and returns the launcher.
        val build = method("Lh1y;", "browser tab builder") { m ->
            m.parameterTypes.isEmpty() && m.returnType.startsWith("L") && m.implementation?.instructions?.any {
                (it as? ReferenceInstruction)?.reference?.toString() == "androidx.browser.customtabs.extra.SHARE_STATE"
            } == true
        }
        val returns = build.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }.reversed()
        returns.forEach { i ->
            val r = (build.getInstruction(i) as OneRegisterInstruction).registerA
            build.addInstruction(i, "invoke-static/range {v$r .. v$r}, $EXTRAS->browser(Ljava/lang/Object;)V")
        }
    }
}
