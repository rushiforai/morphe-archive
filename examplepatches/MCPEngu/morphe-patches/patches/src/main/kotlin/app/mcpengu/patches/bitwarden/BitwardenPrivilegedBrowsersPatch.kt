package app.mcpengu.patches.bitwarden

import app.mcpengu.patches.shared.PrivilegedBrowserAllowlistUtil
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption

internal val BITWARDEN = Compatibility(
    name = "Bitwarden",
    packageName = "com.x8bit.bitwarden",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x175DDC,
    targets = listOf(
        AppTarget(version = null),
    ),
)

@Suppress("unused")
val bitwardenPrivilegedBrowsersPatch = resourcePatch(
    name = "Allow patched browser passkeys",
    description =
        "Adds patched/cloned browsers to Bitwarden's assets/fido2_privileged_community.json " +
            "allowlist so passkeys work with re-signed browsers builds.",
    default = true,
) {
    compatibleWith(BITWARDEN)

    val browserPackages by stringOption(
        key = "browserPackages",
        default = PrivilegedBrowserAllowlistUtil.DEFAULT_BROWSER_PACKAGES,
        title = "Browser package names",
        description = "Comma-separated browser package names to trust for FIDO2 / Passkeys.",
    )

    val certSha256Fingerprints by stringOption(
        key = "certSha256Fingerprints",
        default = PrivilegedBrowserAllowlistUtil.DEFAULT_CERT_SHA256,
        title = "Signing certificate SHA-256 fingerprints",
        description = "Comma-separated colon-hex SHA-256 certificate fingerprints to trust.",
    )

    execute {
        val target = get("assets/fido2_privileged_community.json", copy = true)
        if (!target.isFile) {
            throw PatchException(
                "assets/fido2_privileged_community.json not found in Bitwarden APK.",
            )
        }
        val pkgs = PrivilegedBrowserAllowlistUtil.parseCsv(
            browserPackages ?: PrivilegedBrowserAllowlistUtil.DEFAULT_BROWSER_PACKAGES,
        )
        val certs = PrivilegedBrowserAllowlistUtil.parseCsv(
            certSha256Fingerprints ?: PrivilegedBrowserAllowlistUtil.DEFAULT_CERT_SHA256,
        )
        val updated = PrivilegedBrowserAllowlistUtil.mergeIntoAppsJson(
            target.readText(Charsets.UTF_8),
            pkgs,
            certs,
        )
        target.writeText(updated, Charsets.UTF_8)
    }
}
