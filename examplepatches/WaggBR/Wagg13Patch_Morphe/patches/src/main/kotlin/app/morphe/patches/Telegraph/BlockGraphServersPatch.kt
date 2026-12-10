/*
 * Copyright (C) 2026 finni (graff-patches)
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adaptado de graff-patches-main (patches/src/main/kotlin/app/finni/patches/
 * telegraph/network/BlockGraphServersPatch.kt):
 * https://github.com/.../graff-patches
 *
 * Aponta a configuração remota do Graph (ids de anúncio, versão de update
 * forçado, aviso de atualização, chats recomendados) e a API do Graph AI para
 * 127.0.0.1, para que o app nunca contate graphmessenger.com. Sem a config
 * remota, o app não recebe os ids de anúncio nem a versão mínima suportada.
 *
 * A string "graphmessenger.com" não é ofuscada e identifica todos os métodos
 * que montam essas URLs; dentro deles, cada const-string com uma URL do domínio
 * é reescrita trocando esquema+host por https://127.0.0.1/.
 */
package app.morphe.patches.telegraph.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.telegraph.TelegraphCompatibility
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val GRAPH_URL = Regex("^https?://([a-z0-9-]+\\.)*graphmessenger\\.com/")

private fun smaliEscape(value: String) = buildString {
    value.forEach { c ->
        when {
            c == '"' -> append("\\\"")
            c == '\\' -> append("\\\\")
            c == '\n' -> append("\\n")
            c == '\r' -> append("\\r")
            c == '\t' -> append("\\t")
            c.code < 0x20 || c.code > 0x7e -> append("\\u%04x".format(c.code))
            else -> append(c)
        }
    }
}

@Suppress("unused")
val blockGraphServersPatch = bytecodePatch(
    name = "Block Graph servers",
    description = "Stops the app contacting graphmessenger.com, which sends ads, forced-update warnings and recommended chats.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)

    execute {
        var replaced = 0
        Fingerprint(
            filters = listOf(string("graphmessenger.com", StringComparisonType.CONTAINS)),
        ).matchAllOrNull()?.forEach { match ->
            val method = match.method
            val instructions = method.implementation!!.instructions
            for (index in instructions.indices.reversed()) {
                val instruction = instructions[index]
                val reference = (instruction as? ReferenceInstruction)?.reference as? StringReference ?: continue
                val url = reference.string
                if (!GRAPH_URL.containsMatchIn(url)) continue
                val register = method.getInstruction<OneRegisterInstruction>(index).registerA
                val blocked = url.replaceFirst(GRAPH_URL, "https://127.0.0.1/")
                method.replaceInstruction(index, "const-string v$register, \"${smaliEscape(blocked)}\"")
                replaced++
            }
        }
        if (replaced == 0) throw PatchException("No graphmessenger.com URLs found")
    }
}
