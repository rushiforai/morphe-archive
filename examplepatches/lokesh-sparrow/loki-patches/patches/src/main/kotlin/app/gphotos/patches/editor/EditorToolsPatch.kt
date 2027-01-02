/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.editor

import app.gphotos.patches.declutter.Found
import app.gphotos.patches.declutter.methodsUsing
import app.gphotos.patches.declutter.mutable
import app.gphotos.patches.declutter.single
import app.gphotos.patches.declutter.stringOrNull
import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import java.util.Base64
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import app.morphe.patcher.StringComparisonType
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The server switches that decide which tools the editor offers: Magic Eraser, Unblur, Touch Up and Move. */
private val EDITOR_FLAGS = listOf("45618486", "45743260", "45376295", "45621107")

/** Name of the logger of Photos' model download manager. */
private const val DOWNLOAD_MANAGER = "downloadedStaticFilMngr"

/** A flag whose built-in default is a file group definition: its class holds all of them. */
private const val DEFINITIONS_FLAG = "45420912"

/** The file groups behind Magic Eraser, Unblur, Touch Up and Move. */
private val EDITOR_GROUPS = setOf(
    "udon", "eevee", "mochi_cpu", "unblur_v1_cpu", "unblur_v2_gpu", "preprocessed6_image", "preprocessed7_image",
    "portrait_segmenter", "portrait_preprocessed_image", "landscape_preprocessed2_image", "sky_preprocessed3_image",
    "foreground_object_segmentation", "psyduck_gpu", "buttercup", "ninjask",
)

/**
 * Touch Up's face files. This one definition is not built into Photos: Google's servers send it. It only lists the
 * files on Google's servers, their sizes and their checksums.
 */
private val FACE_RETOUCH =
    "CgxmYWNlX3JldG91Y2gS9QEShwFodHRwczovL2VkZ2VkbC5tZS5ndnQxLmNvbS9lZGdlZGwvcGhvdG9zL3Bob3Rvcy1taS1tb2RlbHMvZmFj" +
    "ZXJldG91Y2gtYXNzZXRzL2ZhY2Vfc2VnbWVudGF0aW9uX3hlbm9mb3JtZXJfeHNfMjAyNF8wNF8wMi5pbnQ4LnRmbGl0ZS5lbmMg8Mr0Byoo" +
    "ZjRhMDZhZDUxNzNjN2VlMmY3YmNlNmNiMGEzMmYxZGY1ZTUwNGIyNTo6ZmFjZV9zZWdtZW50YXRpb25feGVub2Zvcm1lcl94c18yMDI0XzA0" +
    "XzAyLmludDgudGZsaXRlLmVuYxLVARJ4aHR0cHM6Ly9lZGdlZGwubWUuZ3Z0MS5jb20vZWRnZWRsL3Bob3Rvcy9waG90b3MtbWktbW9kZWxz" +
    "L2ZhY2VyZXRvdWNoLWFzc2V0cy9mYWNlbWVzaF9saXRlXzQ2OF8yMDIyXzA5XzA2LmYxNi50ZmxpdGUuZW5jIMCaJiooM2M5N2EyZmE0NmJl" +
    "M2VjNzAzYWNiNjc5ZjBlM2M4YmRkOThmNjhiZTorZmFjZW1lc2hfbGl0ZV80NjhfMjAyMl8wOV8wNi5mMTYudGZsaXRlLmVuYxLyARKGAWh0" +
    "dHBzOi8vZWRnZWRsLm1lLmd2dDEuY29tL2VkZ2VkbC9waG90b3MvcGhvdG9zLW1pLW1vZGVscy9mYWNlcmV0b3VjaC1hc3NldHMvcmV0b3Vj" +
    "aF9waG90b3NfY29uZHVjdG9yX3RleHR1cmVfYW5kX21lc2hfYnVuZGxlLnhhanMuZW5jINDpBiooZGVmMjlkZDQ4M2FjMmMzNDI1YTEwMGMw" +
    "MWFkY2ZlZTdjNGY5M2FlZTo5cmV0b3VjaF9waG90b3NfY29uZHVjdG9yX3RleHR1cmVfYW5kX21lc2hfYnVuZGxlLnhhanMuZW5jGIDGCjIe" +
    "Y29tLmdvb2dsZS5hbmRyb2lkLmFwcHMucGhvdG9zUAM="

@Suppress("unused")
val photosEditorToolsPatch = bytecodePatch(
    name = "Editor tools (Google Photos)",
    description = "Magic Eraser, Unblur, Touch Up and Move in the editor. Their files (about 300 MB) download " +
        "once, on Wi-Fi, or on mobile data if you allow it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GPHOTOS)
    category("Interface")
    dependsOn(menuPatch, app.loki.patches.universal.menuFlagPatch("app.loki.menu.photoseditor"))

    execute {
        val anchors = methodsUsing(EDITOR_FLAGS.toSet() + DEFINITIONS_FLAG)

        // 1. Each switch is declared in a class initializer and read by one getter: the getter gets "yes".
        for (flag in EDITOR_FLAGS) turnOn(anchors.single(flag, "editor switch $flag"), flag)

        // 2. The eraser first uploads the picture. Photos asks for the reply header "location" in lowercase, as
        //    HTTP/2 sends it, but the network stack used without Play services hands it over as "Location", so the
        //    upload never starts and the eraser loads forever. Header names are lowercased as they are read.
        lowercaseReplyHeaders()

        // 3. Play services normally tells the downloader which files exist; MicroG does not. The same list is built
        //    into Photos, so the editor's part of it is handed over when the download manager is created.
        registerFileGroups(anchors.single(DEFINITIONS_FLAG, "file group definitions"))

    }
}

private fun BytecodePatchContext.registerFileGroups(definitions: Found) {
    val code = definitions.method.implementation!!.instructions.toList()
    val groups = LinkedHashMap<String, String>()
    code.forEach { insn ->
        val text = insn.stringOrNull() ?: return@forEach
        val name = groupName(text) ?: return@forEach
        if (name in EDITOR_GROUPS) groups[name] = text
    }
    if (groups.size != EDITOR_GROUPS.size) {
        throw PatchException("file group definitions missing: ${EDITOR_GROUPS - groups.keys}")
    }

    // The parser is built just before the first definition is declared: `new X(kind)`.
    val at = code.indexOfFirst { it.stringOrNull() == DEFINITIONS_FLAG }
    val built = (at downTo 0).firstOrNull { code[it].opcode == Opcode.NEW_INSTANCE }
        ?: throw PatchException("file group parser not found")
    val parser = (code[built] as ReferenceInstruction).reference.toString()
        .removePrefix("L").removeSuffix(";").replace('/', '.')
    val init = (built until at).firstOrNull { code[it].opcode == Opcode.INVOKE_DIRECT }
        ?: throw PatchException("file group parser is no longer built with a kind")
    val register = (code[init] as FiveRegisterInstruction).registerD
    val kind = (init downTo 0).firstNotNullOfOrNull { i ->
        (code[i] as? NarrowLiteralInstruction)?.takeIf { (code[i] as OneRegisterInstruction).registerA == register }
    }?.narrowLiteral ?: throw PatchException("file group parser kind not found")

    var managers = 0
    for (classDef in classDefByStrings(DOWNLOAD_MANAGER, StringComparisonType.EQUALS)) {
        val constructor = mutableClassDefBy(classDef.type).methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
        } ?: continue
        val end = constructor.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        constructor.addInstructions(end, "invoke-static/range { p0 .. p0 }, $MODELS->register(Ljava/lang/Object;)V")
        managers++
    }
    if (managers != 1) throw PatchException("model download manager: expected one, found $managers")

    // What the extension needs to know about this version of Photos.
    val values = mutableMapOf(
        "parserClass" to "const-string v0, \"$parser\"\nreturn-object v0",
        "parserKind" to "const v0, $kind\nreturn v0",
        "definitions" to "const-string v0, \"${(groups.values + FACE_RETOUCH).joinToString("\\n")}\"\nreturn-object v0",
    )
    mutableClassDefBy("$MODELS").methods.forEach { method ->
        values.remove(method.name)?.let { method.addInstructions(0, it) }
    }
    if (values.isNotEmpty()) throw PatchException("PhotosModels is missing ${values.keys}")
}

/** The group name of a base64 file group definition, or null if [text] is not one. */
private fun groupName(text: String): String? {
    val bytes = runCatching { Base64.getDecoder().decode(text) }.getOrNull() ?: return null
    if (bytes.size < 3 || bytes[0] != 0x0A.toByte() || bytes[1] < 1 || bytes.size < 2 + bytes[1]) return null
    if (!String(bytes, Charsets.ISO_8859_1).contains("https://")) return null
    return String(bytes, 2, bytes[1].toInt(), Charsets.ISO_8859_1)
}

private const val MODELS = "Lapp/loki/extension/PhotosModels;"

private const val HEADERS = "Lorg/chromium/net/UrlResponseInfo;->getAllHeaders()Ljava/util/Map;"

private fun BytecodePatchContext.lowercaseReplyHeaders() {
    var hooked = 0
    classDefForEach { classDef ->
        if (classDef.superclass != "Lorg/chromium/net/UrlRequest\$Callback;") return@classDefForEach
        // Only the client whose replies are parsed from an ImmutableMap and a ByteBuffer (uploads).
        val parsesReplies = classDef.methods.any { method ->
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.parameterTypes?.map(CharSequence::toString) ==
                    listOf("Lcom/google/common/collect/ImmutableMap;", "Ljava/nio/ByteBuffer;")
            } == true
        }
        if (!parsesReplies) return@classDefForEach
        for (method in classDef.methods) {
            val body = method.implementation?.instructions?.toList() ?: continue
            val call = body.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == HEADERS }
            if (call < 0) continue
            val register = (body[call + 1] as OneRegisterInstruction).registerA
            mutable(Found(classDef, method)).addInstructions(
                call + 2,
                "invoke-static/range { v$register .. v$register }, " +
                    "Lapp/loki/extension/PhotosHeaders;->lowercase(Ljava/util/Map;)Ljava/util/Map;\n" +
                    "move-result-object v$register",
            )
            hooked++
        }
    }
    if (hooked != 1) throw PatchException("upload reply headers: expected one reader, found $hooked")
}

private fun BytecodePatchContext.turnOn(declaration: Found, flag: String) {
    val code = declaration.method.implementation!!.instructions.toList()
    val at = code.indexOfFirst { it.stringOrNull() == flag }
    val field = code.drop(at).firstNotNullOfOrNull { insn ->
        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
            insn.opcode == Opcode.SPUT_OBJECT && it.definingClass == declaration.type
        }
    } ?: throw PatchException("editor switch $flag is no longer kept in a field")

    var getters = 0
    classDefForEach { classDef ->
        for (method in classDef.methods) {
            val body = method.implementation?.instructions?.toList() ?: continue
            val read = body.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == field.toString() }
            if (read < 0 || body[read].opcode != Opcode.SGET_OBJECT) continue
            val result = (read until body.size).firstOrNull { body[it].opcode == Opcode.MOVE_RESULT_OBJECT }
                ?: throw PatchException("editor switch $flag is no longer read as a value")
            val register = (body[result] as OneRegisterInstruction).registerA
            mutable(Found(classDef, method)).addInstructions(
                result + 1,
                "sget-object v$register, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
            )
            getters++
        }
    }
    if (getters != 1) throw PatchException("editor switch $flag: expected one reader, found $getters")
}
