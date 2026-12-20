/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.chatgpt.patches.telemetry

import app.chatgpt.patches.extras.settingsRowPatch
import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * ChatGPT bundles Sentry (crash and performance reports, screen breadcrumbs), Datadog (session tracking, logs),
 * Segment (analytics) and OpenAI's own event endpoints. Their classes are renamed by R8, but the addresses they send
 * to are plain string constants. Each one is pointed at `jigar.invalid`: the `.invalid` top-level domain never
 * resolves (RFC 6761), so every upload fails at once and nothing leaves the phone. The chat API on the same host
 * (android.chat.openai.com/backend-api) is not touched: only the /ces/ event paths are.
 *
 * Left alone on purpose: Statsig's feature settings (the features you get), RevenueCat (your subscription) and
 * Persona (identity and age checks).
 */
private val REWRITES = listOf(
    "ingest.sentry.io" to "jigar.invalid",
    "browser-intake-datadoghq.com" to "jigar.invalid",
    "datadoghq.com" to "jigar.invalid",
    "datadoghq.eu" to "jigar.invalid",
    "api.segment.io" to "jigar.invalid",
    "cdn-settings.segment.com" to "jigar.invalid",
    "bzr.openai.com" to "jigar.invalid",
    "android.chat.openai.com/ces/" to "jigar.invalid/ces/",
)

private fun rewrite(value: String): String? {
    if (value.startsWith("https://docs.sentry.io")) return null
    var out = value
    for ((from, to) in REWRITES) if (out.contains(from)) out = out.replace(from, to)
    return out.takeIf { it != value }
}

private fun smaliString(value: String) = value.replace("\\", "\\\\").replace("\"", "\\\"")

/** Sentry's own switch: with auto-init already off in the manifest, this stops a manual start from sending. */
private val sentryOff = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as org.w3c.dom.Element
            val existing = (0 until application.getElementsByTagName("meta-data").length)
                .map { application.getElementsByTagName("meta-data").item(it) as org.w3c.dom.Element }
                .associateBy { it.getAttribute("android:name") }
            listOf("io.sentry.enabled" to "false", "io.sentry.traces.sample-rate" to "0", "io.sentry.session-replay.session-sample-rate" to "0")
                .forEach { (name, value) ->
                    val element = existing[name] ?: document.createElement("meta-data").also {
                        it.setAttribute("android:name", name)
                        application.appendChild(it)
                    }
                    element.setAttribute("android:value", value)
                }
        }
    }
}

@Suppress("unused")
val removeTelemetryPatch = bytecodePatch(
    name = "Remove telemetry (ChatGPT)",
    description = "Stops crash reports, usage tracking and app events going to Sentry, Datadog, Segment and " +
        "OpenAI. Chats and sign-in are not affected.",
    default = true,
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.jigar.menu.telemetry"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)
    dependsOn(sentryOff)

    execute {
        var changed = 0
        classDefForEach { def ->
            if (def.type.startsWith("Lapp/jigar/")) return@classDefForEach // our own list of addresses
            val targets = def.methods.mapNotNull { method ->
                val hits = method.implementation?.instructions?.withIndex()?.mapNotNull { (index, instruction) ->
                    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) return@mapNotNull null
                    val value = ((instruction as ReferenceInstruction).reference as StringReference).string
                    rewrite(value)?.let { Triple(index, (instruction as OneRegisterInstruction).registerA, it) }
                }?.toList().orEmpty()
                if (hits.isEmpty()) null else method to hits
            }
            if (targets.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            targets.forEach { (method, hits) ->
                val target = mutable.methods.first { it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType }
                // Keep ChatGPT's address and pass it through Jigar, which sends it nowhere while the switch is on.
                hits.sortedByDescending { it.first }.forEach { (index, register, _) ->
                    target.addInstructions(
                        index + 1,
                        """
                            invoke-static/range {v$register .. v$register}, Lapp/jigar/extension/ChatGPTExtras;->tele(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$register
                        """,
                    )
                    changed++
                }
            }
        }
        if (changed == 0) throw app.morphe.patcher.patch.PatchException("ChatGPT telemetry: no telemetry address found")
        java.util.logging.Logger.getLogger("Jigar").info("Remove telemetry (ChatGPT): $changed addresses redirected")
    }
}
