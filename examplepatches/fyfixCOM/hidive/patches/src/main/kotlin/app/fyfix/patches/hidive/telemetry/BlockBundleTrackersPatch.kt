package app.fyfix.patches.hidive.telemetry

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.OtaBundleJsFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val BUNDLE = "assets/index.android.bundle"
private const val RESERVED_TLD = ".invalid"

/**
 * The host of every endpoint of the services the bundle talks to, with an
 * optional user info in front of it. The lookbehind keeps the match inside
 * the URL it belongs to, because the strings of a Hermes bundle follow each
 * other without any separator.
 */
private val TRACKER_ENDPOINT = Regex(
    "(?<=//)(?:[a-z0-9._-]+@)?((?:[a-z0-9-]+\\.)*" +
        "(?:amplitude\\.com|sentry\\.io|sentry-cdn\\.com|mixpanel\\.com))",
    RegexOption.IGNORE_CASE,
)

/**
 * A host of the same length that can never resolve.
 *
 * A Hermes bundle addresses the strings of its string table by offset and
 * length, so a replacement has to keep the length of the host it replaces.
 * The reserved top level domain does that without any padding after it.
 */
private fun unresolvableHost(length: Int): String {
    val labelLength = length - RESERVED_TLD.length

    if (labelLength < 1) {
        throw PatchException("A tracker host of $length characters is too short to replace.")
    }

    val label = buildString {
        while (this.length < labelLength) append("blocked")
    }

    return label.take(labelLength) + RESERVED_TLD
}

/**
 * The app's JavaScript bundle starts analytics and crash reporting SDKs of
 * its own, next to the native SDKs the other patches switch off. Their
 * endpoints are plain strings in the bundle, so pointing the hosts at a
 * domain that never resolves stops every request they make.
 *
 * The app can replace the bundle with one it downloads in the background,
 * which would bring the endpoints back. The option that stops those
 * over-the-air updates is therefore on by default.
 */
@Suppress("unused")
val blockBundleTrackersPatch = patch(
    name = "Block trackers in the app bundle",
    description = "Blocks the analytics and crash reporting services that run inside the app's " +
        "JavaScript bundle by pointing their endpoints at a domain that never resolves. This " +
        "covers Amplitude, Sentry and Mixpanel. The app can replace its bundle with one it " +
        "downloads in the background, which would undo this, so those over-the-air updates are " +
        "stopped as well by default. With that option off, the block is lost as soon as a new " +
        "bundle is downloaded.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    val disableOta by booleanOption(
        key = "Disable over-the-air updates",
        default = true,
        description = "Stops the app from loading a JavaScript bundle it downloaded itself, so " +
            "the blocked endpoints stay blocked. The app then only uses the bundle that came " +
            "with the installed version, so JavaScript side fixes from HIDIVE no longer arrive.",
    )

    execute {
        if (disableOta == true) {
            // Always hand out the bundle of the installed app. The rest of the
            // method, which reads the downloaded bundle, is left in place but
            // is no longer reached.
            OtaBundleJsFingerprint.method.addInstructions(
                0,
                """
                sget-object t0, Lcom/rnhotupdate/Common;->INSTANCE:Lcom/rnhotupdate/Common;
                invoke-virtual { t0 }, Lcom/rnhotupdate/Common;->getDEFAULT_BUNDLE()Ljava/lang/String;
                move-result-object t0
                return-object t0
                """.trimIndent(),
            )
        }

        val bundle = resourceFile(BUNDLE)

        if (!bundle.isFile) {
            throw PatchException("Could not find $BUNDLE in the app.")
        }

        // ISO-8859-1 maps every byte to one character, so the bundle can be
        // searched as text without changing a single byte outside the matches.
        val original = String(bundle.readBytes(), Charsets.ISO_8859_1)

        val patched = TRACKER_ENDPOINT.replace(original) { match ->
            val host = match.groupValues[1]
            match.value.dropLast(host.length) + unresolvableHost(host.length)
        }

        bundle.writeBytes(patched.toByteArray(Charsets.ISO_8859_1))
    }
}
