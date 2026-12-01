package app.adish.patches.headway

import app.adish.patches.shared.Constants.COMPATIBILITY_HEADWAY
import app.adish.patches.shared.createGmsCoreSupportPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val SPOOFED_SIGNATURE_SHA1 = "49788e46bc09eac725e8d61c81e6b998589ef8c4"

private object DatabaseUserToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("DatabaseUser(id=", ", isSubscriptionActive="),
)

private object DatabaseUserConstructorFingerprint : Fingerprint(
    classFingerprint = DatabaseUserToStringFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/List;",
    ),
)

@Suppress("unused")
val unlockHeadwayPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Forces Headway DatabaseUser subscription flags (isSubscriptionActive & autoRenewing) to true.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HEADWAY)

    execute {
        DatabaseUserConstructorFingerprint.method.addInstructions(
            0,
            """
                const/16 p6, 0x1
                const/16 p7, 0x1
            """,
        )
    }
}

@Suppress("unused")
val headwayGmsCoreSupportPatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_HEADWAY,
    spoofedSignatureSha1 = SPOOFED_SIGNATURE_SHA1,
)
