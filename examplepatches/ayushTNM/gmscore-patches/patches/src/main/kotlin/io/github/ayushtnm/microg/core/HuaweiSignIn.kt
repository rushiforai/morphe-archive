package io.github.ayushtnm.microg.core

import org.w3c.dom.Document

/**
 * The two sign-in defaults that microG's own Huawei build (`-hw`) declares, see its `src/huawei/AndroidManifest.xml`.
 * microG reads them as the default of the same switches under Accounts, so the user can still change them there.
 */
private val huaweiDefaults =
    listOf(
        "org.microg.gms.settings.auth_include_android_id" to "false",
        "org.microg.gms.settings.auth_strip_device_name" to "true",
    )

internal fun addHuaweiDefaults(manifest: Document) {
    val app = manifest.documentElement.childElements("application").single()
    val declared = app.childElements("meta-data").map { it.attributeOrNull("android:name") }
    require(huaweiDefaults.none { (name, _) -> name in declared }) { "The sign-in defaults are already declared" }
    for ((name, value) in huaweiDefaults) {
        val entry = manifest.createElement("meta-data")
        entry.setAttribute("android:name", name)
        entry.setAttribute("android:value", value)
        app.appendChild(entry)
    }
}
