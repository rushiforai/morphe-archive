package app.bbcpatches.shared

import app.bbcpatches.patches.appearance.loadingThemeEdits
import app.bbcpatches.patches.content.legacyAdEdits
import app.bbcpatches.patches.content.subscriptionEdits
import app.bbcpatches.patches.content.videoAutoplayEdits
import app.bbcpatches.patches.content.videoReadinessEdits
import app.bbcpatches.patches.privacy.usageAnalyticsEdits
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import java.security.MessageDigest

internal const val BBC_BUNDLE = "assets/index.android.bundle"
private const val BUNDLE_SIZE = 13_520_992
private const val BUNDLE_SHA256 = "627503b5afb06d6f794aa3ebd9cbdb678b5c68eddf8d7648d7752dcf5381f6e0"

internal val bbcCompatibility = Compatibility(
    name = "BBC News",
    packageName = "bbc.mobile.news.ww",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xBB1919,
    signatures = setOf("fd76b3b8df5fe8fd590957eb0f78a996967dd3c8bd87aff41f47e7799d065dc7"),
    targets = listOf(AppTarget(version = "2026.10.0", versionCode = 10007113)),
)

internal class BbcBundleEdit(val offset: Int, original: String, replacement: String) {
    val original = original.hexToByteArray()
    val replacement = replacement.hexToByteArray()

    init {
        require(this.original.size == this.replacement.size)
    }

    fun matches(bundle: ByteArray, bytes: ByteArray): Boolean =
        bytes.indices.all { bundle[offset + it] == bytes[it] }
}

private fun updateChecksum(bundle: ByteArray) {
    val footer = bundle.size - 20
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update(bundle, 0, footer)
    digest.digest().copyInto(bundle, footer)
}

internal fun rewriteBbcBundle(input: ByteArray, edits: List<BbcBundleEdit>): ByteArray {
    fun unsupported(): Nothing = throw PatchException(
        "Unsupported BBC JavaScript bundle. Requires the original 2026.10.0 (10007113) " +
            "bundle or that exact bundle with this project's patches; do not force another build.",
    )

    if (input.size != BUNDLE_SIZE) unsupported()
    val footer = input.size - 20
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update(input, 0, footer)
    if (!MessageDigest.isEqual(digest.digest(), input.copyOfRange(footer, input.size))) unsupported()

    // Normalize only complete, recognized patch states. This permits either patch order
    // without accepting partial rewrites or weakening the original whole-bundle hash guard.
    if (videoReadinessEdits.all { it.matches(input, it.replacement) } &&
        !legacyAdEdits.all { it.matches(input, it.replacement) }) unsupported()
    val normalized = input.copyOf()
    for (group in listOf(subscriptionEdits, legacyAdEdits, videoReadinessEdits, videoAutoplayEdits, loadingThemeEdits, usageAnalyticsEdits)) {
        if (group.all { it.matches(input, it.original) }) continue
        if (!group.all { it.matches(input, it.replacement) }) unsupported()
        group.forEach { it.original.copyInto(normalized, it.offset) }
    }
    updateChecksum(normalized)
    val hash = MessageDigest.getInstance("SHA-256").digest(normalized)
        .joinToString("") { "%02x".format(it) }
    if (hash != BUNDLE_SHA256) unsupported()

    return input.copyOf().also { patched ->
        edits.forEach { it.replacement.copyInto(patched, it.offset) }
        updateChecksum(patched)
    }
}
