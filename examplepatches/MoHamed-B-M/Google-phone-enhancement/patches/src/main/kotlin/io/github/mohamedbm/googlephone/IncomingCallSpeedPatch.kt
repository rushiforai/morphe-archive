package io.github.mohamedbm.googlephone

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private val logger = Logger.getLogger("io.github.mohamedbm.googlephone.IncomingCallSpeedPatch")

/**
 * C. Incoming-call speed / delay reduction.
 *
 * Every wait category is anchored by verified string filters. Categories that cannot be
 * found (for example on builds with fully obfuscated identifiers such as
 * 251.0.1043207106-publicbeta-downloadable) are skipped with a warning so the whole
 * patch application never aborts.
 */
@Suppress("unused")
val incomingCallSpeedPatch = patch(
    name = "Incoming call speed and delay reduction",
    description = "Bounds non-critical caller ID, spam, photo, remote flag and DroidGuard waits and caps hardcoded incoming-call delays at 50 ms where identifiable.",
    default = true,
) {
    compatibleWith(GOOGLE_PHONE_COMPATIBILITY)

    execute {
        requireGooglePhone("IncomingCallSpeedPatch")
        shortCircuitWaits("caller ID", CALLER_ID_ANCHORS, listOf("lookup", "fetch", "sync", "wait", "caller"))
        shortCircuitWaits("spam", SPAM_ANCHORS, listOf("spam", "detect", "check", "classify"))
        shortCircuitWaits("caller photo", PHOTO_ANCHORS, listOf("photo", "image", "avatar", "load"))
        shortCircuitWaits("remote flag and DroidGuard", REMOTE_ANCHORS, listOf("flag", "remote", "droidguard", "fetch", "check"))
        capHardcodedDelays()
    }
}

private val CALLER_ID_ANCHORS = listOf(
    "CallerInfo", "getCallerInfo", "performLookup", "lookupCallerId", "mdisync", "reverseLookup",
)
private val SPAM_ANCHORS = listOf("SpamFilter", "SpamDetection", "isSpam", "SpamSignal", "SpamReason")
private val PHOTO_ANCHORS = listOf("callerPhoto", "contactPhoto", "loadPhoto", "photoUri", "CachedImage")
private val REMOTE_ANCHORS = listOf("DroidGuard", "droidguard", "remoteFlag", "RemoteConfig", "flagFetch")

private fun shortCircuitWaits(label: String, anchors: List<String>, nameParts: List<String>) {
    val found = LinkedHashMap<String, Match>()

    anchors.forEach { anchor ->
        val fingerprint = Fingerprint(
            filters = listOf(string(anchor)),
            custom = { method, _ ->
                method.hasAnyString(anchor) &&
                    method.implementation != null &&
                    !method.isConstructor() &&
                    (method.returnType == "V" || method.returnType == "Z") &&
                    method.hasAnyNamePart(*nameParts.toTypedArray())
            },
        )

        fingerprint.matchAllOrNull().orEmpty().forEach { match ->
            val signature = match.originalMethod.signature()
            if (!found.containsKey(signature)) found[signature] = match
        }
    }

    if (found.isEmpty()) {
        logger.warning(
            "IncomingCallSpeedPatch: no $label wait target found in ${packageMetadata.versionName}; " +
                "skipping category (string anchors changed or build uses obfuscated identifiers)",
        )
        return
    }

    found.values.take(8).forEach { match ->
        match.method.addInstructions(0, earlyReturnSmali(match.originalMethod.returnType))
    }
}

private fun capHardcodedDelays() {
    val delays = listOf(2000L, 3000L, 5000L, 10000L, 15000L, 20000L, 30000L)
    var patched = 0

    delays.forEach { delay ->
        val fingerprint = Fingerprint(
            filters = listOf(
                literal(
                    delay,
                    opcodes = listOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE),
                ),
            ),
            custom = { method, classDef ->
                method.implementation != null &&
                    !method.isConstructor() &&
                    (classDef.type.contains("call", ignoreCase = true) ||
                        classDef.type.contains("incall", ignoreCase = true) ||
                        classDef.type.contains("dialer", ignoreCase = true) ||
                        method.hasAnyNamePart("delay", "ring", "incoming", "call"))
            },
        )

        fingerprint.matchAllOrNull().orEmpty().forEach { match ->
            val instructionMatch = match.instructionMatches.firstOrNull() ?: return@forEach
            val register = (instructionMatch.instruction as? OneRegisterInstruction)?.registerA
                ?: return@forEach
            // 0x32 is 50 ms. Delays are bounded, never removed completely.
            match.method.replaceInstruction(
                instructionMatch.index,
                "const-wide/16 v$register, 0x32",
            )
            patched++
        }
    }

    if (patched == 0) {
        logger.warning(
            "IncomingCallSpeedPatch: no hardcoded incoming-call delay constant found in " +
                "${packageMetadata.versionName}; skipping delay capping (build uses obfuscated " +
                "class names, so delay sites cannot be identified safely)",
        )
    }
}
