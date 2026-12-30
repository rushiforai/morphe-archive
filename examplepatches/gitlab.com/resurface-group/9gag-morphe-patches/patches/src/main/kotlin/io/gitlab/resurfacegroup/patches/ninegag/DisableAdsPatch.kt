package io.gitlab.resurfacegroup.patches.ninegag

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * One method decides why ads are blocked, or returns null if they are not. The app asks it before it
 * starts the ad SDKs and before it shows an ad. The patch makes it always answer "PaidAccess". Only
 * the ads use that answer, so the features of a subscription stay locked.
 */

private const val PAID_ACCESS = "PaidAccess"

private object AdBlockReasonFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("NotInitialized", "ConsentUnresolved", "PaidAccessUnresolved", PAID_ACCESS),
)

private object GetAdBlockReasonFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = { AdBlockReasonFingerprint.classDef.type },
    parameters = listOf("Z", "L", "L"),
)

/** Reads a page of posts from the database: offset, list, and whether to hide promoted posts. */
private object LoadPostsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("I", "Ljava/lang/String;", "Z"),
    strings = listOf(" ASC"),
)

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Removes the ads and the promoted posts, and does not start the ad SDKs.",
) {
    compatibleWith(NINEGAG)

    execute {
        val adBlockReason = AdBlockReasonFingerprint.classDef.type
        GetAdBlockReasonFingerprint.method.addInstructions(
            0,
            """
                const-string p0, "$PAID_ACCESS"
                invoke-static {p0}, $adBlockReason->valueOf(Ljava/lang/String;)$adBlockReason
                move-result-object p0
                return-object p0
            """,
        )
        LoadPostsFingerprint.method.addInstruction(0, "const/4 p3, 0x1")
    }
}
