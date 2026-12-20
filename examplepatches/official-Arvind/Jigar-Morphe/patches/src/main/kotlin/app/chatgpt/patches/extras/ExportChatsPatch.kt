/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.chatgpt.patches.extras

import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import org.w3c.dom.Element

/** "Find in chat" and "Uploaded files": the two labels that mark the chat's ⋮ menu builder. */
/**
 * The two labels the chat menu is recognised by. Their numeric ids move between ChatGPT builds and the resource
 * names are stripped by the app, so both are looked up by their text when the resources are decoded.
 */
private var findInChat = 0x7f130bbfL
private var uploadedFiles = 0x7f130c2dL

/** Resolves the two labels to the ids this build actually uses. */
private val chatMenuIds = resourcePatch {
    execute {
        val wanted = mapOf("Find in chat" to "find", "Uploaded files" to "uploaded")
        val found = mutableMapOf<String, Long>()
        val dirs = get("res").listFiles { file -> file.isDirectory && file.name.startsWith("values") } ?: emptyArray()
        for (directory in dirs) {
            val path = "res/${directory.name}/strings.xml"
            val parsed = runCatching { document(path) }.getOrNull() ?: continue
            parsed.use { document ->
                val strings = document.getElementsByTagName("string")
                for (index in 0 until strings.length) {
                    val node = strings.item(index) as? Element ?: continue
                    val text = node.textContent.trim()
                    val key = wanted.entries.firstOrNull { it.key.equals(text, ignoreCase = true) }?.value ?: continue
                    if (found.containsKey(key)) continue
                    val name = node.getAttribute("name")
                    val renamed = Regex("""APKTOOL_RENAMED_0x([0-9a-fA-F]+)""").find(name)
                    val id = when {
                        renamed != null -> renamed.groupValues[1].toLong(16)
                        else -> resourceIds.getOrNull(ResourceType.STRING, name)
                    } ?: continue
                    found[key] = id
                }
            }
            if (found.size == wanted.size) break
        }
        findInChat = found["find"] ?: findInChat
        uploadedFiles = found["uploaded"] ?: uploadedFiles
    }
}

private val exportLabel = resourcePatch {
    execute {
        document("res/values/strings.xml").use { document ->
            val root = document.documentElement
            for (i in 0 until root.childNodes.length) {
                val node = root.childNodes.item(i)
                if (node is Element && node.getAttribute("name") == "jigar_export_md") return@use
            }
            root.appendChild(document.createElement("string").apply {
                setAttribute("name", "jigar_export_md")
                textContent = "Export as Markdown"
            })
        }
    }
}

/**
 * "Export as Markdown" in every chat's ⋮ menu. The export is in
 * the extension (app.jigar.extension.ChatGPTExport): it reads the chats ChatGPT already keeps on the phone.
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
    dependsOn(menuFlagPatch("app.jigar.menu.mdexport"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)
    dependsOn(exportLabel)
    dependsOn(chatMenuIds)

    execute {
        val builders = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { def ->
            def.methods.forEach { method ->
                if (method.name != "invoke" || method.parameterTypes.size != 1) return@forEach
                val literals = method.implementation?.instructions
                    ?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }?.toSet() ?: return@forEach
                if (findInChat in literals && uploadedFiles in literals) builders += def
            }
        }
        if (builders.isEmpty()) {
            // Newer builds split the menu: "Uploaded files" moved to its own builder, and the chat menu is the one
            // that still carries "Find in chat" in a one-argument invoke.
            classDefForEach { def ->
                def.methods.forEach { method ->
                    if (method.name != "invoke" || method.parameterTypes.size != 1) return@forEach
                    val literals = method.implementation?.instructions
                        ?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }?.toSet() ?: return@forEach
                    if (findInChat in literals) builders += def
                }
            }
        }
        if (builders.size != 1) throw PatchException("ChatGPT: chat menu builder not found (${builders.size})")
        val builder = builders.single()
        mutableClassDefBy(builder).methods
            .first { it.name == "invoke" && it.parameterTypes.size == 1 }
            .addInstructions(
                0,
                "invoke-static/range {p0 .. p1}, Lapp/jigar/extension/ChatGPTExport;->menu(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
    }
}
