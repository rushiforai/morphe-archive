package app.template.patches.zalo

import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val zenSupportPatch = resourcePatch(
    name = "Mời Zen một ly cà phê",
    description = "Thêm mã QR ủng hộ vào Pro Setting.",
    default = true,
) {
    compatibleWith(app.morphe.patcher.patch.Compatibility(name = "Zalo", packageName = "com.zing.zalo", targets = listOf(app.morphe.patcher.patch.AppTarget(version = "26.11.01"))))
    execute {
        val target = get("assets/zen_support_qr.png")
        target.parentFile.mkdirs()
        checkNotNull(object {}.javaClass.classLoader.getResourceAsStream("zalo/donation/qr.png"))
            .use { source -> target.outputStream().use { source.copyTo(it) } }
    }
}
