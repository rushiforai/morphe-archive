package app.zaxor.patches.capcut.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.capcut.shared.CapCutConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private object EditorApiCapcutApiFingerprint : Fingerprint(
    strings = listOf(string("editor-api.capcutapi.com", StringComparisonType.CONTAINS)),
)

private object FeedApiCapcutApiFingerprint : Fingerprint(
    strings = listOf(string("feed-api.capcutapi.com", StringComparisonType.CONTAINS)),
)

private object CommerceApiCapcutApiFingerprint : Fingerprint(
    strings = listOf(string("commerce-api.capcutapi.com", StringComparisonType.CONTAINS)),
)

private object PassportApiCapcutApiFingerprint : Fingerprint(
    strings = listOf(string("passport-api.capcutapi.com", StringComparisonType.CONTAINS)),
)

private object ValidDomainManagerFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/helios/network/pipeline/ValidDomainManager;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Lcom/bytedance/pumbaa/base/CommonProxy;",
        "Lcom/bytedance/helios/api/config/ShutdownConfig;",
    ),
)

private data class HostRedirect(
    val oldHost: String,
    val newHost: String,
    val fingerprint: Fingerprint,
)

private data class InstructionReplacement(
    val index: Int,
    val reg: Int,
    val oldHost: String,
    val newStr: String,
)

// Active functional host redirects.
// Note on pruned hosts (editor-api.capcut.com, i18n-api.faceueditor.com):
// APK string pool analysis of the supported build shows both 'editor-api.capcut.com' (2 occurrences)
// and 'i18n-api.faceueditor.com' (2 occurrences) restricted to classes20.dex as non-executable
// pool entries (e.g. static field initializers, annotations, or unused descriptor remnants)
// rather than rewritable const-string instructions in method bodies.
// Per Rule R2 (Zero-Fingerprint-Mismatch / zero dead hooks), both are pruned so that
// fingerprints only target active, verified bytecode const-string endpoints.
// All functional traffic is carried by the 4 active capcutapi.com hosts (63 verified rewrites):
// - editor-api.capcutapi.com (19)
// - feed-api.capcutapi.com (34)
// - commerce-api.capcutapi.com (7)
// - passport-api.capcutapi.com (3)
private val FUNCTIONAL_HOST_REDIRECTS = listOf(
    HostRedirect(
        oldHost = "editor-api.capcutapi.com",
        newHost = "editor-api-v2-boot.capcutapi.com",
        fingerprint = EditorApiCapcutApiFingerprint,
    ),
    HostRedirect(
        oldHost = "feed-api.capcutapi.com",
        newHost = "feed-api-v2-boot.capcutapi.com",
        fingerprint = FeedApiCapcutApiFingerprint,
    ),
    HostRedirect(
        oldHost = "commerce-api.capcutapi.com",
        newHost = "commerce-api-v2-boot.capcutapi.com",
        fingerprint = CommerceApiCapcutApiFingerprint,
    ),
    HostRedirect(
        oldHost = "passport-api.capcutapi.com",
        newHost = "passport-api-v2-boot.capcutapi.com",
        fingerprint = PassportApiCapcutApiFingerprint,
    ),
)

// Telemetry, tracker, and anti-bot endpoints are explicitly excluded from redirection:
// - mon.capcutapi.com, mon-va.byteoversea.com, mon.isnssdk.com, mon.byteoversea.com (APM / Slardar)
// - tt-gecko-sg.capcutapi.com, gecko-sg.byteoversea.com (Gecko resource telemetry)
// - i.isnssdk.com, i.byteoversea.com, log.byteoversea.com (AppLog and network event logging)
// - vcs-sg.tiktokv.com, vcs-sg.byteintl.com, vcs-sg.byteoversea.com, vcs-va.byteoversea.com (BDTuring)
// - pitaya.tiktokv.com (Pitaya SDK telemetry)
// - ug-sg.byteoversea.com (User Growth telemetry)
// - mssdk-sg.byteoversea.com (Device registration / security SDK telemetry)
//
// These telemetry dispatchers are already neutralized in CapcutBlockTelemetryPatch
// and must remain inactive. Redirecting them would generate unnecessary network traffic
// and risk reopening tracking or anti-bot channels.
private val FORBIDDEN_TELEMETRY_HOSTS = listOf(
    "mon.capcutapi.com",
    "tt-gecko-sg.capcutapi.com",
    "i.isnssdk.com",
    "vcs-sg.tiktokv.com",
    "log.byteoversea.com",
    "i.byteoversea.com",
    "gecko-sg.byteoversea.com",
    "pitaya.tiktokv.com",
    "ug-sg.byteoversea.com",
    "mssdk-sg.byteoversea.com",
    "vcs-sg.byteoversea.com",
    "vcs-va.byteoversea.com",
    "vcs-sg.byteintl.com",
    "mon-va.byteoversea.com",
    "mon.isnssdk.com",
    "mon.byteoversea.com",
)

private fun escapeSmaliString(value: String): String = buildString {
    for (char in value) {
        when (char) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\r' -> append("\\r")
            '\n' -> append("\\n")
            '\t' -> append("\\t")
            else -> append(char)
        }
    }
}

@Suppress("unused")
val capcutRedirectApiBootPatch = bytecodePatch(
    name = "Use Alternate API Endpoints",
    description = "Uses official alternate endpoints when the default effects, feed, or template hosts are blocked.",
    default = false,
) {
    compatibleWith(CapCutConstants.COMPATIBILITY_CAPCUT)

    execute {
        // Collect candidate methods across target functional hosts using indexed string fingerprints.
        val candidateMethods = mutableMapOf<String, MutableMethod>()
        for (target in FUNCTIONAL_HOST_REDIRECTS) {
            val matches = target.fingerprint.matchAllOrNull()
            if (matches.isNullOrEmpty()) {
                error("[Use Alternate API Endpoints] Host '${target.oldHost}' not found in DEX.")
            }
            for (match in matches) {
                val method = match.method
                val sig = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString(",")}):${method.returnType}"
                candidateMethods.putIfAbsent(sig, method)
            }
        }

        val appliedCounts = mutableMapOf<String, Int>()

        for (method in candidateMethods.values) {
            val instructions = method.implementation?.instructions?.toList() ?: continue
            val replacements = mutableListOf<InstructionReplacement>()

            instructions.forEachIndexed { index, ins ->
                val ref = (ins as? ReferenceInstruction)?.reference
                if (ref !is StringReference) return@forEachIndexed
                val originalString = ref.string

                if (FORBIDDEN_TELEMETRY_HOSTS.any { originalString.contains(it) }) {
                    return@forEachIndexed
                }

                for (target in FUNCTIONAL_HOST_REDIRECTS) {
                    if (originalString.contains(target.oldHost)) {
                        val reg = (ins as? OneRegisterInstruction)?.registerA
                            ?: error("[Use Alternate API Endpoints] Instruction at index $index in ${method.definingClass}->${method.name} has no register.")
                        val newString = originalString.replace(target.oldHost, target.newHost)
                        replacements.add(
                            InstructionReplacement(
                                index = index,
                                reg = reg,
                                oldHost = target.oldHost,
                                newStr = newString,
                            )
                        )
                        break
                    }
                }
            }

            // Descending order ensures injected instructions do not invalidate earlier offsets.
            replacements.sortedByDescending { it.index }.forEach { replacement ->
                val escaped = escapeSmaliString(replacement.newStr)
                method.addInstructions(
                    replacement.index + 1,
                    "const-string v${replacement.reg}, \"$escaped\"",
                )
                appliedCounts[replacement.oldHost] = (appliedCounts[replacement.oldHost] ?: 0) + 1
            }
        }

        for (target in FUNCTIONAL_HOST_REDIRECTS) {
            val count = appliedCounts[target.oldHost] ?: 0
            if (count == 0) {
                error("[Use Alternate API Endpoints] Host '${target.oldHost}' resolved candidate methods but 0 const-string instructions were rewritten.")
            }
        }

        val totalRewrites = appliedCounts.values.sum()
        var patched = totalRewrites

        val validDomainMethod = ValidDomainManagerFingerprint.methodOrNull
            ?: error("[Use Alternate API Endpoints] ValidDomainManager.b fingerprint did not resolve.")
        val instructions = validDomainMethod.implementation?.instructions?.toList()
            ?: error("[Use Alternate API Endpoints] ValidDomainManager.b has no implementation.")
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex < 0) {
            error("[Use Alternate API Endpoints] ValidDomainManager.b has no return-void instruction.")
        }

        validDomainMethod.addInstructions(
            returnIndex,
            """
                sget-object t0, Lcom/bytedance/helios/network/pipeline/ValidDomainManager;->b:Ljava/util/HashSet;
                const-string t1, "editor-api-v2-boot.capcutapi.com"
                invoke-virtual {t0, t1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                move-result t1
                const-string t1, "feed-api-v2-boot.capcutapi.com"
                invoke-virtual {t0, t1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                move-result t1
                const-string t1, "commerce-api-v2-boot.capcutapi.com"
                invoke-virtual {t0, t1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                move-result t1
                const-string t1, "passport-api-v2-boot.capcutapi.com"
                invoke-virtual {t0, t1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                move-result t1
                sget-object t0, Lcom/bytedance/helios/network/pipeline/ValidDomainManager;->c:Ljava/util/HashSet;
                const-string t1, "editor-api-v2-boot.capcutapi.com"
                invoke-virtual {t0, t1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                move-result t1
                const-string t1, "feed-api-v2-boot.capcutapi.com"
                invoke-virtual {t0, t1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                move-result t1
                const-string t1, "commerce-api-v2-boot.capcutapi.com"
                invoke-virtual {t0, t1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                move-result t1
                const-string t1, "passport-api-v2-boot.capcutapi.com"
                invoke-virtual {t0, t1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                move-result t1
            """.trimIndent(),
        )
        patched++

        val breakdown = FUNCTIONAL_HOST_REDIRECTS.joinToString(", ") { "${it.oldHost}: ${appliedCounts[it.oldHost] ?: 0}" }
        println("[Use Alternate API Endpoints] Applied $patched hooks ($totalRewrites rewrites) -> $breakdown, alternate v2-boot hosts allowed in ValidDomainManager.")
    }
}


