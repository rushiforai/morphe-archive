/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * ChatGPT's screens are Jetpack Compose. Every composable tags its root with its own name for Sentry
 * (`sentryTag("AdCard")`), and those names are string constants that survive R8, so they pin a composable without
 * relying on obfuscated class names. A composable that returns before it opens its restart group draws nothing and
 * takes no space.
 */

/** The composables that tag themselves [tag]: every method drawing it, as ChatGPT often builds one in two places. */
internal class Composable(val tag: String, val static: Boolean, val parameters: Int) {
    /**
     * Matched by the tag alone, never by the exact parameter count: ChatGPT adds parameters between releases, and a
     * count that is off by one left the ad card showing. Small methods with the tag are lambdas, not the composable;
     * the few composables that take less than 5 say so in [parameters].
     */
    fun matches(method: Method) = method.returnType == "V" && !method.name.startsWith("<") &&
        method.parameterTypes.size >= parameters && AccessFlags.STATIC.isSet(method.accessFlags) == static &&
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == tag
        } == true
}

internal fun composable(tag: String, static: Boolean = true, parameters: Int = 5) = Composable(tag, static, parameters)

/**
 * Makes each composable draw nothing.
 *
 * A composable the build no longer has is skipped, not failed: ChatGPT removes screens between releases, and the
 * patch's job is to hide what is there. Only when none of them resolve does the mechanism itself count as broken.
 */
internal fun BytecodePatchContext.hideComposables(switch: String, vararg composables: Composable) {
    val hits = mutableListOf<Pair<Composable, Method>>()
    classDefForEach { def ->
        if (def.type.startsWith("Lapp/")) return@classDefForEach
        def.methods.forEach { method -> composables.filter { it.matches(method) }.forEach { hits += it to method } }
    }
    val missing = composables.filter { wanted -> hits.none { it.first === wanted } }.map { it.tag }
    for (target in hits.map { it.second }.distinctBy { "${it.definingClass}${it.name}${it.parameterTypes}" }) {
        val method = mutableClassDefBy(target.definingClass).methods.first {
            it.name == target.name && it.returnType == target.returnType &&
                it.parameterTypes.map { type -> type.toString() } == target.parameterTypes.map { type -> type.toString() }
        }
        val implementation = method.implementation!!
        val parameterRegisters = method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
            if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
        if (implementation.registerCount - parameterRegisters < 1) throw PatchException("ChatGPT: no spare register in ${method.name}")
        method.addInstructionsWithLabels(
            0,
            """
                const-string v0, "$switch"
                invoke-static {v0}, Lapp/loki/extension/ChatGPTExtras;->hide(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :loki_keep
                return-void
            """,
            ExternalLabel("loki_keep", method.getInstruction(0)),
        )
    }
    println("chatgpt composables: hidden: " + hits.joinToString { it.first.tag })
    if (hits.isEmpty()) throw PatchException("ChatGPT: none of the composables were found (${missing.joinToString()})")
    if (missing.isNotEmpty()) {
        println("chatgpt composables: not in this build: " + missing.joinToString())
    }
}

/*
 * Many newer screens are Valdi components, and the host asks one static function, `isAvailable(name, default,
 * composer)`, before it draws each of them; when it answers false the host draws nothing. The function is found
 * through a known caller: the trial pop-up asks it about "PromoTrialIntroSheet".
 */
private const val STRING = "Ljava/lang/String;"

/** The invoke-static right after `const-string "PromoTrialIntroSheet"`, if it is `(String, boolean, composer) -> boolean`. */
private fun gateCall(method: com.android.tools.smali.dexlib2.iface.Method): MethodReference? {
    val code = method.implementation?.instructions?.toList() ?: return null
    val at = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "PromoTrialIntroSheet" }
    if (at < 0) return null
    return (at + 1 until minOf(at + 4, code.size)).firstNotNullOfOrNull { index ->
        val ref = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.takeIf {
            code[index].opcode == Opcode.INVOKE_STATIC && it.returnType == "Z" && it.parameterTypes.size == 3 &&
                it.parameterTypes[0].toString() == STRING && it.parameterTypes[1].toString() == "Z"
        }
    }
}

private val valdiGateCaller = Fingerprint(
    strings = listOf("PromoTrialIntroSheet"),
    custom = { method, _ -> gateCall(method) != null },
)

private fun BytecodePatchContext.valdiGate() = gateCall(valdiGateCaller.method)!!.let { gate ->
    mutableClassDefBy(gate.definingClass).methods.first { method ->
        method.name == gate.name && method.returnType == "Z" &&
            method.parameterTypes.map { it.toString() } == gate.parameterTypes.map { it.toString() }
    }
}

/** Answers "not available" for these Valdi components, so ChatGPT does not draw them. */
internal fun BytecodePatchContext.hideValdiComponents(switch: String, vararg names: String) {
    val gate = valdiGate()
    val implementation = gate.implementation!!
    if (implementation.registerCount - 3 < 1) throw PatchException("ChatGPT: Valdi check has no spare register")
    val checks = names.joinToString("\n") { name ->
        """
            const-string v0, "$name"
            invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-nez v0, :loki_hide
        """.trimIndent()
    }
    gate.addInstructionsWithLabels(
        0,
        checks + "\n" + """
            goto :loki_keep
            :loki_hide
            const-string v0, "$switch"
            invoke-static {v0}, Lapp/loki/extension/ChatGPTExtras;->hide(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :loki_keep
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("loki_keep", gate.getInstruction(0)),
    )
}
