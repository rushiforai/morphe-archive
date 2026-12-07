package app.template.patches.colorclash.buy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COLORCLASH_COMPATIBILITY
import java.util.logging.Logger

@OptIn(ExperimentalStdlibApi::class)
val replaceArm64BytesPatch = rawResourcePatch(
    name = "Unlimited Buying in Color Clash",
    description = "Buy anything without worrying about negatives in Color Clash (always up to date with latest version!)"
) {
    compatibleWith(COLORCLASH_COMPATIBILITY)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val targetPath = "lib/arm64-v8a/libil2cpp.so"
        val libFile = get(targetPath)

        if (!libFile.exists()) {
            val libDir = get("lib")
            val foundLibs = if (libDir.exists()) {
                libDir.walkTopDown()
                    .filter { it.isFile }
                    .map { it.relativeTo(get(".")).path }
                    .toList()
            } else {
                emptyList()
            }

            val hint = when {
                foundLibs.isEmpty() ->
                    "No native libraries found in base APK. If you selected an .xapk/.apkm split bundle, merge it into a single .apk first (e.g. with AntiSplit-M)."
                foundLibs.none { it.contains("arm64-v8a") } ->
                    "This APK only contains non-ARM64 libraries ($foundLibs). Download the arm64-v8a or universal APK."
                else ->
                    "Available libraries in APK: $foundLibs"
            }

            throw PatchException("Missing '$targetPath'. $hint")
        }

        val data = libFile.readBytes()
        val searchHex = "f803002a80040036"
        val replaceHex = "380080521f2003d5"
        val searchBytes = searchHex.hexToByteArray()
        val replaceBytes = replaceHex.hexToByteArray()

        val matches = data.indices.filter { i ->
            i <= data.size - searchBytes.size &&
                searchBytes.indices.all { j -> data[i + j] == searchBytes[j] }
        }

        when {
            matches.isEmpty() -> throw PatchException(
                "Byte pattern '$searchHex' not found in $targetPath (${data.size} bytes). " +
                    "The game update may have changed the target function."
            )
            matches.size > 1 -> {
                val offsets = matches.joinToString(", ") { "0x${it.toString(16).uppercase()}" }
                throw PatchException(
                    "Byte pattern '$searchHex' matched ${matches.size} times at offsets [$offsets]; " +
                        "expand the search pattern for uniqueness."
                )
            }
        }

        val offset = matches.single()
        replaceBytes.copyInto(data, destinationOffset = offset)
        libFile.writeBytes(data)

        logger.info(
            "Patched $targetPath at file offset 0x${offset.toString(16).uppercase()} " +
                "($searchHex -> $replaceHex)"
        )
    }
}
