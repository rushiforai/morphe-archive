/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.extras

import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.loki.patches.universal.menuFlagPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import org.w3c.dom.Element

/** "Find in chat" and "Uploaded files": the two labels that mark the chat's ⋮ menu builder. */
private const val FIND_IN_CHAT = 0x7f130bbfL
private const val UPLOADED_FILES = 0x7f130c2dL

private val exportLabel = resourcePatch {
    execute {
        document("res/values/strings.xml").use { document ->
            val root = document.documentElement
            for (i in 0 until root.childNodes.length) {
                val node = root.childNodes.item(i)
                if (node is Element && node.getAttribute("name") == "loki_export_md") return@use
            }
            root.appendChild(document.createElement("string").apply {
                setAttribute("name", "loki_export_md")
                textContent = "Export as Markdown"
            })
        }
    }
}

/**
 * "Export as Markdown" in every chat's ⋮ menu. The export is in
 * the extension (app.loki.extension.ChatGPTExport): it reads the chats ChatGPT already keeps on the phone.
 */
@Suppress("unused")
val exportChatsPatch = bytecodePatch(
    name = "Export chats as Markdown (ChatGPT)",
    description = "Adds Export as Markdown to every chat's ⋮ menu: the chat is saved as a .md file in Downloads/ChatGPT, " +
        "ready to share.",
    default = true,
) {
    category("Feature")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.loki.menu.mdexport"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)
    dependsOn(exportLabel)

    execute {
        val builders = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { def ->
            def.methods.forEach { method ->
                if (method.name != "invoke" || method.parameterTypes.size != 1) return@forEach
                val literals = method.implementation?.instructions
                    ?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }?.toSet() ?: return@forEach
                if (FIND_IN_CHAT in literals && UPLOADED_FILES in literals) builders += def
            }
        }
        if (builders.size != 1) throw PatchException("ChatGPT: chat menu builder not found (${builders.size})")
        val builder = builders.single()
        mutableClassDefBy(builder).methods
            .first { it.name == "invoke" && it.parameterTypes.size == 1 }
            .addInstructions(
                0,
                "invoke-static/range {p0 .. p1}, Lapp/loki/extension/ChatGPTExport;->menu(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
    }
}
