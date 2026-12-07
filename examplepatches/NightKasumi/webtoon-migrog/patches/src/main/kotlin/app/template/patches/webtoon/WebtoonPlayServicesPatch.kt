package app.template.patches.webtoon

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private val COMPATIBILITY_WEBTOON = Compatibility(
    name = "WEBTOON",
    packageName = "com.naver.linewebtoon",
    appIconColor = 0x00D564,
    targets = listOf(AppTarget(version = null)),
)

/**
 * The Google Play services client check bundled inside the app. It is found by its log
 * message because the class and method names are obfuscated. Returns a status code (int).
 */
private object PlayServicesSignatureCheckFingerprint : Fingerprint(
    returnType = "I",
    filters = listOf(
        string("their signature is invalid", StringComparisonType.CONTAINS),
    ),
)

@Suppress("unused")
val webtoonPlayServicesCheckPatch = patch(
    name = "Webtoon: skip Play services signature check",
    description = "Lets Google sign-in continue to MicroG. Use with GmsCore support (MicroG).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEBTOON)

    execute {
        // 0 = ConnectionResult.SUCCESS
        PlayServicesSignatureCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
// release 2
