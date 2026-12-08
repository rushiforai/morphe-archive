package app.czyeru.patches.battlecats

import app.czyeru.patches.shared.Constants.COMPATIBILITY_BATTLE_CATS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.rawResourcePatch
import java.io.DataInputStream
import java.io.File

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/battlecats/ClubCardManager;"
private const val MAX_PNG_BYTES = 8L * 1024 * 1024
private const val MAX_PNG_SIDE = 4096
private const val PNG_SIGNATURE = -0x76afb1b8f2f5e5f6L // 89 50 4E 47 0D 0A 1A 0A
private const val PNG_IHDR = 0x49484452

private val customClubCardHookPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")
    dependsOn(battleCatsBridgePatch)

    execute {
        MyActivityOnCreateFingerprint.method.addInstructions(
            0, "invoke-static { }, $EXTENSION_CLASS->init()V"
        )
    }
}

@Suppress("unused")
val customClubCardPatch = rawResourcePatch(
    name = "Custom Officer's Club card",
    description = "Uses your own pictures for the card background and avatar of the Officers' Club. " +
        "Choose them here or later inside the game, on the club screen.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTLE_CATS)
    dependsOn(customClubCardHookPatch)

    val backgroundPath by filePathOption(
        key = "backgroundPath",
        default = null,
        title = "Card background (PNG)",
        description = "Optional. Best at 388x240 or the same shape. Other shapes are cropped.",
        required = false,
        allowedExtensions = listOf("png"),
    )

    val avatarPath by filePathOption(
        key = "avatarPath",
        default = null,
        title = "Avatar (PNG)",
        description = "Optional. Best at 166x128 or the same shape. Other shapes are cropped.",
        required = false,
        allowedExtensions = listOf("png"),
    )

    execute {
        listOf("background" to backgroundPath, "avatar" to avatarPath).forEach { (name, path) ->
            if (path.isNullOrBlank()) return@forEach
            val source = File(path)
            checkPng(source)
            source.copyTo(get("assets/custom_club_$name.png", false), overwrite = true)
        }
    }
}

private fun checkPng(file: File) {
    if (!file.isFile) throw PatchException("Picture not found: $file")
    if (file.length() !in 33..MAX_PNG_BYTES) {
        throw PatchException("The picture must be a PNG of at most 8 MiB: $file")
    }
    DataInputStream(file.inputStream()).use {
        val signature = it.readLong()
        it.readInt()
        if (signature != PNG_SIGNATURE || it.readInt() != PNG_IHDR) {
            throw PatchException("Not a PNG file: $file")
        }
        val width = it.readInt()
        val height = it.readInt()
        if (width !in 1..MAX_PNG_SIDE || height !in 1..MAX_PNG_SIDE) {
            throw PatchException("The picture is ${width}x$height. The limit is $MAX_PNG_SIDE per side.")
        }
    }
}
