package app.ru_apps.yandex.install

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import app.shared.childrenNamed
import org.w3c.dom.Element

internal const val YANDEX_CREDENTIAL_PERMISSION = "com.yandex.permission.READ_CREDENTIALS"
private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

private fun Element.androidAttribute(name: String): String =
    getAttributeNS(ANDROID_NAMESPACE, name).ifEmpty { getAttribute("android:$name") }

/**
 * A re-signed APK must not redeclare a stock app's signature permission. Keep
 * requests and component permission gates: removing those would change access
 * control rather than fix ownership of the duplicate declaration.
 */
internal fun Element.removeYandexCredentialDeclaration() {
    require(nodeName == "manifest") { "Expected the Android manifest root" }
    val declarations = childrenNamed("permission").filter {
        it.androidAttribute("name") == YANDEX_CREDENTIAL_PERMISSION
    }
    require(declarations.size == 1) { "Expected exactly one Yandex credential permission declaration" }
    val declaration = declarations.single()
    val value = declaration.androidAttribute("protectionLevel").trim()
    val protection = when {
        value == "signature" -> 2
        value.startsWith("0x", ignoreCase = true) -> value.substring(2).toIntOrNull(16)
        else -> value.toIntOrNull()
    }
    require(protection == 2) { "Yandex credential protection changed; expected signature (2) without flags" }
    // Every condition is checked before the only mutation.
    removeChild(declaration)
}

private data class YandexInstallTarget(val name: String, val packageName: String, val version: String, val code: Int, val minSdk: Int)

private val yandexInstallTargets = listOf(
    YandexInstallTarget("Yandex Pay", "com.yandex.bank", "0.248.2", 12255, 26),
    YandexInstallTarget("Yandex Mail", "ru.yandex.mail", "9.33.0", 127238, 26),
    YandexInstallTarget("Yandex Music", "ru.yandex.music", "2026.11.3 #173.1rur", 24026582, 24),
    YandexInstallTarget("Yandex Rasp", "ru.yandex.rasp", "3.75.0", 35000067, 24),
    YandexInstallTarget("Yandex Go", "ru.yandex.taxi", "5.98.6", 30128766, 29),
    YandexInstallTarget("Yandex Weather", "ru.yandex.weatherplugin", "25.8.20", 250080020, 26),
    YandexInstallTarget("Yandex Weather", "ru.yandex.weatherplugin", "26.11.32", 260110032, 26),
    YandexInstallTarget("Yandex Maps", "ru.yandex.yandexmaps", "31.1.5", 739740290, 26),
)

@Suppress("unused")
val fixYandexCredentialPermissionConflictPatch = resourcePatch(
    name = "Fix Yandex credential permission conflict",
    description = "Removes only this APK's duplicate signature READ_CREDENTIALS declaration so a " +
        "re-signed Yandex app can coexist with stock Yandex apps. Preserves permission requests and " +
        "component protection. Does not restore cross-app SSO or the vendor signing identity. Experimental.",
    default = false,
) {
    compatibleWith(*yandexInstallTargets.groupBy { it.packageName }.values.map { targets ->
        Compatibility(packageName = targets.first().packageName, name = targets.first().name,
            targets = targets.map {
                AppTarget(version = it.version, versionCode = it.code, minSdk = it.minSdk, isExperimental = true)
            })
    }.toTypedArray())
    execute {
        require(yandexInstallTargets.any {
            packageMetadata.packageName == it.packageName && packageMetadata.versionName == it.version &&
                packageMetadata.versionCode == it.code.toString()
        }) { "Unsupported Yandex package/version for the credential permission fix" }
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            require(manifest.getAttribute("package") == packageMetadata.packageName) { "Yandex manifest package changed" }
            manifest.removeYandexCredentialDeclaration()
        }
        println("Fix Yandex credential permission conflict: removed one duplicate declaration; access gates preserved")
    }
}
