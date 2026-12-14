package app.godusopp.patches.netflix.household

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun com.android.tools.smali.dexlib2.iface.Method.containsExactString(target: String): Boolean {
    val insns = implementation?.instructions ?: return false
    return insns.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? StringReference
        ref?.string == target
    }
}

/**
 * Coroutine lambda fetching LOLOMO CLCS interstitial.
 */
internal object ClcsLolomoFetchFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("Failed to fetch interstitial for LOLOMO", StringComparisonType.EQUALS),
    ),
)

/**
 * Coroutine lambda fetching PlaybackV2 CLCS interstitial.
 */
internal object ClcsPlaybackV2FetchFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("Failed to fetch interstitial for playback", StringComparisonType.EQUALS),
    ),
)

/**
 * Coroutine lambda fetching PlaybackError CLCS interstitial.
 */
internal object ClcsPlaybackErrorFetchFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("Failed to fetch interstitial for playback error: ", StringComparisonType.EQUALS),
    ),
)

/**
 * Coroutine lambda fetching ProfileGate CLCS interstitial.
 */
internal object ClcsProfileGateFetchFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("Failed to fetch interstitial for profile gate", StringComparisonType.EQUALS),
    ),
)

/**
 * CLCS Screen presenter.
 */
internal object ClcsPresentScreenFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("L", "L", "L", "Landroidx/fragment/app/FragmentManager;"),
    filters = listOf(
        string("webViewLauncher", StringComparisonType.EQUALS),
    ),
)

/**
 * Legacy UMA payload parser inside interstitial coordinator.
 */
internal object LegacyUmaParseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("Could not parse the legacy UMA payload", StringComparisonType.EQUALS),
    ),
)

/**
 * UMA eligibility filter.
 */
internal object UmaUtilsEligibilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "L", "L"),
    filters = listOf(
        string("CONNECT_TO_WHATSAPP", StringComparisonType.EQUALS),
    ),
)

/**
 * Falcor RefreshUserMessageRequest handler.
 */
internal object RefreshUserMessageRequestFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("RefreshUserMessageRequest.ACTION_UMA_MESSAGE_UPDATED", StringComparisonType.EQUALS),
    ),
)

/**
 * Playback fragment UMA alert presenter.
 */
internal object PlayerUmaShowFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, classDef ->
        method.parameterTypes.size == 1 &&
            method.parameterTypes[0].startsWith("Lo/") &&
            classDef.methods.any {
                it.containsExactString("Failed to display dialog, NetflixActivity unavailable.")
            }
    },
)
