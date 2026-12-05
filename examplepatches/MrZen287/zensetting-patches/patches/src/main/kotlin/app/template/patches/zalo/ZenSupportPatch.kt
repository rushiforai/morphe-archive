package app.template.patches.zalo

import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val zenSupportPatch = resourcePatch(
    name = "Mời Zen một ly cà phê",
    default = true,
) {
    compatibleWith(app.morphe.patcher.patch.Compatibility(name = "Zalo", packageName = "com.zing.zalo", targets = listOf(app.morphe.patcher.patch.AppTarget(version = "26.11.01"))))
    execute {
        val loader = object {}.javaClass.classLoader
        for ((resource, asset) in mapOf(
            "qr.png" to "zen_support_qr.png",
            "zen_contact_zalo.png" to "zen_contact_zalo.png",
            "zen_contact_telegram.png" to "zen_contact_telegram.png",
        )) {
            val target = get("assets/$asset")
            target.parentFile.mkdirs()
            checkNotNull(loader.getResourceAsStream("zalo/donation/$resource"))
                .use { source -> target.outputStream().use { source.copyTo(it) } }
        }
    }
}
