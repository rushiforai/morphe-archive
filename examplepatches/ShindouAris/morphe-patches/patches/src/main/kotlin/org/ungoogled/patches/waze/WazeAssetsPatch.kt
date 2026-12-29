package org.ungoogled.patches.waze

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

/** Anchor for getResourceAsStream: the patches file's class loader finds waze/ through any of its classes. */
private object WazeFilesResource

private fun wazeFile(path: String): ByteArray =
    WazeFilesResource::class.java.getResourceAsStream("/waze/$path")?.use { it.readBytes() }
        ?: throw PatchException("waze/$path is missing from the patches file")

/**
 * The Mod's assets (fonts, speed signs, UI icons, map skins, language packs, ...) and its native library, copied
 * into the app. waze/assets/index.txt lists the assets, made by tools/waze_assets_gen.py; the files of Waze's own
 * skins it names replace the stock ones of the same path.
 */
internal val wazeAssetsPatch = resourcePatch(
    description = "Adds the Waze Mod's assets and native library.",
) {
    execute {
        val index = String(wazeFile("assets/index.txt"), Charsets.UTF_8).lines().filter { it.isNotBlank() }
        for (path in index) {
            get("assets/$path", copy = false).apply { parentFile.mkdirs() }.writeBytes(wazeFile("assets/$path"))
        }

        // Resources (report menu icons, sign icons and the labels in English, Vietnamese, Japanese and Portuguese);
        // the app finds them by name. waze/res/index.txt lists them, made by tools/waze_res_gen.py. A values file adds
        // its strings to the ones of the app.
        val resources = String(wazeFile("res/index.txt"), Charsets.UTF_8).lines().filter { it.isNotBlank() }
        for (path in resources) {
            get("res/$path", copy = false).apply { parentFile.mkdirs() }.writeBytes(wazeFile("res/$path"))
        }

        // The Settings page shows these; there is no build server behind them, so a plain label.
        val info = mapOf(
            "wz_mod_version.txt" to "V18 (Morphe)",
            "wz_build_channel.txt" to "morphe",
            "wz_build_commit.txt" to "e972ad6",
            "wz_build_time.txt" to "-",
            "wz_ota_build_id.txt" to "0",
        )
        for ((name, text) in info) {
            get("assets/$name", copy = false).apply { parentFile.mkdirs() }.writeText(text)
        }

        // A library a patch adds is stored compressed, which a device can only load once it is extracted at install:
        // without this the system refuses the app ("Failed to extract native libraries").
        document("AndroidManifest.xml").use { manifest ->
            (manifest.getElementsByTagName("application").item(0) as org.w3c.dom.Element)
                .setAttribute("android:extractNativeLibs", "true")
        }

        // Rebuild the small speedometer scene from the user's original Godot pack.
        val pack = get("assets/res/godot/waze_map_scenes.pck")
        pack.writeBytes(stackSpeedometer(pack.readBytes()))

        // Segment, traffic light and Android Auto overlay bridge; Waze 5.30.5.0 on arm64 only.
        get("lib/arm64-v8a/libwazegw.so", copy = false).apply { parentFile.mkdirs() }
            .writeBytes(wazeFile("lib/arm64-v8a/libwazegw.so"))

        // V18 ARM64 delta records contain a big-endian offset and four replacement bytes.
        val dir = "lib/arm64-v8a"
        val stock = get("$dir/libwaze.so")
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        fun hash(bytes: ByteArray) = digest.digest(bytes).joinToString("") { "%02x".format(it) }
        if (!stock.isFile) throw PatchException("Waze Mod needs the ARM64 split")
        val data = stock.readBytes()
        if (hash(data) != "ad086889536dc73bedb13655b960e84af618fc3cac528ba21441978c94fe9c1e")
            throw PatchException("Expected the Waze 5.30.5.0 ARM64 library")
        val delta = java.nio.ByteBuffer.wrap(wazeFile("$dir/traffic.delta"))
        while (delta.hasRemaining()) delta.get(data, delta.int, 4)
        if (hash(data) != "a4607e78e04e7cb10157d954b0cf9052d72ea985b6528e452834a3d4565d5f1b")
            throw PatchException("Invalid Waze traffic delta")
        stock.writeBytes(data)
        get("$dir/libgwtraffic.so", copy = false).writeBytes(wazeFile("$dir/libgwtraffic.so"))
    }
}
