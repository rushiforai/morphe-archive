package app.morphe.patches.chmate

import app.morphe.patcher.patch.resourcePatch

private object ImageVpnResources

/** Installs the opt-in VPN routing and download capability. */
internal val imageVpnResourcesPatch = resourcePatch {
    compatibleWith(chMateCompatibility)
    dependsOn(imageVpnTransportPatch)
    execute {
        get("assets/haiagaru/image-vpn/downloadable").apply {
            parentFile.mkdirs()
            writeText("1")
        }
        IMAGE_VPN_NOTICES.forEach { notice ->
            val path = "/chmate/image-vpn/licenses/$notice"
            val bytes = requireNotNull(ImageVpnResources::class.java.getResourceAsStream(path)).use { it.readBytes() }
            get("assets").resolve("haiagaru/image-vpn/licenses/$notice").apply {
                parentFile.mkdirs()
                writeBytes(bytes)
            }
        }
    }
}
