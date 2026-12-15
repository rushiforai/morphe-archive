package app.brokenn.patches.tageditor.pro

import app.brokenn.patches.tageditor.shared.COMPATIBILITY_TAGEDITOR
import app.brokenn.patches.tageditor.shared.returnTrue
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

private const val LICENSE_KEY_PREFIX = "map_api_key_"
private const val PURCHASED_ROW = "AHsAfQ=="
private const val STRING = "Ljava/lang/String;"

private val settingsReaderFingerprint = Fingerprint(
    parameters = listOf(STRING, STRING),
    returnType = STRING,
    strings = listOf("key_0 LIKE ?"),
)

private val purchaseMapEntitlementFingerprint = Fingerprint(
    parameters = listOf(STRING, "Ljava/util/Map;"),
    returnType = "Z",
)

private fun Fingerprint.returnPurchasedLicenseRow() = runCatching {
    val original = method.implementation?.instructions?.firstOrNull() ?: return@runCatching
    method.addInstructionsWithLabels(
        0,
        """
            const-string v0, "$LICENSE_KEY_PREFIX"
            invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :not_license_key
            const-string v0, "$PURCHASED_ROW"
            return-object v0
        """.trimIndent(),
        ExternalLabel("not_license_key", original),
    )
}

@Suppress("unused")
val automaTagProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks the Pro membership and every feature behind the paywall.",
) {
    compatibleWith(COMPATIBILITY_TAGEDITOR)

    execute {

        settingsReaderFingerprint.returnPurchasedLicenseRow()

        purchaseMapEntitlementFingerprint.method.addInstructions(0, "const/4 p0, 0x1\nreturn p0")
    }
}
