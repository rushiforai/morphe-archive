package app.template.patches.zalo

import app.morphe.patcher.patch.resourcePatch

// [Antigravity 2026-12-06] Share ZenUpdateProvider & REQUEST_INSTALL_PACKAGES across core settings patches
internal val zenUpdateProviderPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val permissions = manifest.getElementsByTagName("uses-permission")
            val install = "android.permission.REQUEST_INSTALL_PACKAGES"
            if ((0 until permissions.length).none { (permissions.item(it) as org.w3c.dom.Element).getAttribute("android:name") == install }) {
                val permission = manifest.createElement("uses-permission")
                permission.setAttribute("android:name", install)
                root.insertBefore(permission, manifest.getElementsByTagName("application").item(0))
            }
            val providerName = "app.template.extension.zalo.update.ZenUpdateProvider"
            val providers = manifest.getElementsByTagName("provider")
            if ((0 until providers.length).none { (providers.item(it) as org.w3c.dom.Element).getAttribute("android:name") == providerName }) {
                val provider = manifest.createElement("provider")
                provider.setAttribute("android:name", providerName)
                provider.setAttribute("android:authorities", root.getAttribute("package") + ".zen.update")
                provider.setAttribute("android:exported", "false")
                provider.setAttribute("android:grantUriPermissions", "true")
                manifest.getElementsByTagName("application").item(0).appendChild(provider)
            }
        }
    }
}

@Suppress("unused")
val zenSupportPatch = resourcePatch(
    name = "Mời Zen một ly cà phê",
    default = true,
) {
    compatibleWith(app.morphe.patcher.patch.Compatibility(name = "Zalo", packageName = "com.zing.zalo", targets = listOf(app.morphe.patcher.patch.AppTarget(version = "26.12.01"))))
    dependsOn(zenUpdateProviderPatch)
    execute {
        val loader = object {}.javaClass.classLoader
        val rawCatalog = checkNotNull(loader.getResourceAsStream("zalo/donation/banks.tsv"))
            .use { it.readBytes() }
        val assets = get("assets/zen_banks.tsv")
        assets.parentFile.mkdirs()
        assets.writeBytes(rawCatalog)
        val catalog = rawCatalog.toString(Charsets.UTF_8)
        for (line in catalog.lineSequence().filter { it.isNotBlank() }) {
            val icon = "bank-${line.substringBefore('\t')}.webp"
            checkNotNull(loader.getResourceAsStream("zalo/donation/$icon"))
                .use { source -> get("assets/$icon").outputStream().use { source.copyTo(it) } }
        }
        for ((resource, asset) in mapOf(
            "qr.png" to "zen_support_qr.png",
            "zen_thank_you_cat.png" to "zen_thank_you_cat.png",
            "zen_contact_zalo.png" to "zen_contact_zalo.png",
            "zen_contact_telegram.png" to "zen_contact_telegram.png",
            "zen_contact_whatsapp.webp" to "zen_contact_whatsapp.webp",
            "zen_techcombank.png" to "zen_techcombank.png",
        )) {
            val target = get("assets/$asset")
            target.parentFile.mkdirs()
            checkNotNull(loader.getResourceAsStream("zalo/donation/$resource"))
                .use { source -> target.outputStream().use { source.copyTo(it) } }
        }
    }
}
