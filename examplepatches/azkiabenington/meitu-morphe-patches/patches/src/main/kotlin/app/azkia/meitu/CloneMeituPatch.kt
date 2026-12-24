package app.azkia.meitu

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

private const val ORIGINAL = "com.mt.mtxx.mtxx"
private const val CLONE = "com.mt.mtxx.mtxx.clone"
private const val LABEL = "Meitu Clone"
private const val VERSION = "12.5.0"
private const val CODE = 120500

private fun String.forClone(): String =
    if (startsWith("$ORIGINAL.")) CLONE + removePrefix(ORIGINAL) else "$this.clone"

private fun XmlElement.renameAttribute(key: String, names: Map<String, String>) {
    val current = attribute(key) ?: return
    names[current]?.let { setAttribute(key, it) }
}

private fun cloneManifest(manifest: XmlElement) {
    val app = manifest.children("application").single()
    val permissions = manifest.children("permission").associate {
        val name = requireNotNull(it.attribute("android:name"))
        name to name.forClone()
    }
    val providers = app.children("provider")
    val authorities = providers.flatMap {
        requireNotNull(it.attribute("android:authorities")).split(';')
    }.associateWith { it.forClone() }
    if (manifest.attribute("package") != ORIGINAL || "$ORIGINAL.fileProvider" !in authorities ||
        "$ORIGINAL.MT_ACCOUNT_LOGIN" !in permissions
    ) throw PatchException("Unexpected Meitu manifest. Select the original Meitu 12.5.0 APK.")

    manifest.setAttribute("package", CLONE)
    app.setAttribute("android:label", LABEL)
    for (alias in app.children("activity-alias")) {
        if (alias.attribute("android:targetActivity") == "$ORIGINAL.MainActivity") {
            alias.setAttribute("android:label", LABEL)
        }
    }
    for (provider in providers) {
        val names = requireNotNull(provider.attribute("android:authorities")).split(';')
        provider.setAttribute("android:authorities", names.joinToString(";") { authorities.getValue(it) })
        for (metadata in provider.children("meta-data")) {
            metadata.renameAttribute("android:name", authorities)
        }
    }
    for (element in manifest.children) {
        if (element.tag == "permission" || element.tag == "uses-permission" ||
            element.tag == "uses-permission-sdk-23"
        ) element.renameAttribute("android:name", permissions)
    }
    for (component in app.children) {
        component.renameAttribute("android:permission", permissions)
        component.renameAttribute("android:readPermission", permissions)
        component.renameAttribute("android:writePermission", permissions)
    }
}

@Suppress("unused")
val cloneMeituPatch = patch(
    name = "Clone Meitu",
    description = "Install Meitu Clone alongside Meitu with separate app data. Sign-in may still fail."
) {
    compatibleWith(
        Compatibility(
            name = "Meitu",
            packageName = ORIGINAL,
            apkFileType = ApkFileType.APK_REQUIRED,
            signatures = setOf("fbf80b9d1e44cc257b3ff3e51abece20d911fe76c0210b21ff58602c734c0153"),
            targets = listOf(AppTarget(VERSION, mapOf(SupportedAbi.ARM64_V8A to CODE), minSdk = 26))
        )
    )
    execute {
        if (packageMetadata.packageName != ORIGINAL || packageMetadata.versionName != VERSION ||
            packageMetadata.versionCode != CODE.toString()
        ) throw PatchException("Select the original Meitu $VERSION ($CODE) APK.")
        resourceXml("AndroidManifest.xml").use { cloneManifest(it.root) }
        resourceXml("r/D5r.xml").use { xml ->
            val auth = xml.root
            if (auth.tag != "account-authenticator" || auth.attribute("android:accountType") != ORIGINAL) {
                throw PatchException("Unexpected Android account configuration in this Meitu APK.")
            }
            auth.setAttribute("android:accountType", CLONE)
        }
    }
}
