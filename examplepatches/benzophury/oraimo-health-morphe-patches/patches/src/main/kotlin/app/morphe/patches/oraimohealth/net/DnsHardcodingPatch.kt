package app.morphe.patches.oraimohealth.net

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.oraimohealth.shared.COMPATIBILITY_ORAIMO_HEALTH

/**
 * Fingerprint matching obfuscated OkHttp Dns lookup.
 * In v2.0.7 the method is Lgn/t;->a(Ljava/lang/String;)Ljava/util/List;.
 * The obfuscated name changed from fn/t (v2.0.6) to gn/t (v2.0.7).
 * The fingerprint targets this specific obfuscated class/method pair.
 */
object ObfuscatedDnsLookupFingerprint : Fingerprint(
    definingClass = "Lgn/t;",
    name = "a",
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/lang/String;")
)

/**
 * Universal fingerprint matching OkHttp DnsSystem lookup across any obfuscation
 * via a unique string constant. Matches the pattern `getAllByName(hostname)` which
 * is the internal OkHttp DnsSystem lookup method name, stable across app versions.
 * 
 * Strategy: Instead of matching a specific obfuscated class name (which changes
 * with each release), we match the string constant `getAllByName(hostname)` which
 * is the internal OkHttp DNS resolution entry point. This makes the patch resilient
 * to obfuscation changes between versions.
 */
object UniversalDnsLookupFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("getAllByName(hostname)")
)

/**
 * Bytecode patch that hardcodes DNS resolution to throw UnknownHostException,
 * blackholing all cloud HTTP requests locally.
 */
@Suppress("unused")
val dnsHardcodingPatch = bytecodePatch(
    name = "DNS Hardcoding",
    description = "Hardcodes DNS lookup in OkHttp to fail locally with UnknownHostException, preventing any remote DNS or HTTP traffic.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ORAIMO_HEALTH)

    execute {
        val dnsInstructions = """
            new-instance v0, Ljava/net/UnknownHostException;
            const-string v1, "Offline Mode"
            invoke-direct {v0, v1}, Ljava/net/UnknownHostException;-><init>(Ljava/lang/String;)V
            throw v0
        """

        listOfNotNull(
            ObfuscatedDnsLookupFingerprint.methodOrNull,
            UniversalDnsLookupFingerprint.methodOrNull
        ).distinct().forEach { method ->
            method.addInstructions(0, dnsInstructions)
        }
    }
}
