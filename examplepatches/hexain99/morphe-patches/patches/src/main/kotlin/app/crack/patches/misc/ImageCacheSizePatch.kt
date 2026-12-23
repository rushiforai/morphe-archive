package app.crack.patches.misc

import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val BYTES_PER_MB = 1024L * 1024L

/** The sizes Crack 2.2.12 gives its image caches, in MB. */
private const val CRACK_DISK_CACHE_MB = 512
private const val CRACK_MEMORY_CACHE_MB = 50

/**
 * Builds the disk cache of the Coil image loader behind Crack's image component, in `cache/wrtn_image`.
 * Its class is obfuscated (`com.wrtn.image.P` in 2.2.12), so it is matched by the directory's name.
 */
internal object ImageDiskCacheFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("wrtn_image"),
    filters = listOf(literal(CRACK_DISK_CACHE_MB * BYTES_PER_MB)),
)

/** Builds the memory cache of the same image loader. */
internal object ImageMemoryCacheFingerprint : Fingerprint(
    classFingerprint = ImageDiskCacheFingerprint,
    parameters = listOf(),
    filters = listOf(literal(CRACK_MEMORY_CACHE_MB * BYTES_PER_MB)),
)

/** Replaces the size the matched method gives its cache, the only literal its fingerprint filters for. */
private fun Fingerprint.setCacheSize(megabytes: Int) {
    val index = instructionMatches.single().index
    method.apply {
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        replaceInstruction(index, "const-wide v$register, ${megabytes * BYTES_PER_MB}L")
    }
}

/**
 * Sets how much Crack's image loader keeps on disk and in memory.
 *
 * Crack's JavaScript calls `Image.configureCache` at launch, but on Android the native method ignores its
 * argument, so the sizes are changed where the native code builds the caches.
 */
@Suppress("unused")
val imageCacheSizePatch = patch(
    name = "Image cache size",
    description = "Sets how much storage and memory Crack uses to keep images it has loaded.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    val diskCacheMb by intOption(
        key = "diskCacheMb",
        default = 4096,
        title = "Disk cache size (MB)",
        description = "Storage for downloaded images. Crack uses $CRACK_DISK_CACHE_MB.",
        required = true,
        validator = { it != null && it > 0 },
    )

    val memoryCacheMb by intOption(
        key = "memoryCacheMb",
        default = 256,
        title = "Memory cache size (MB)",
        description = "Memory for decoded images. Crack uses $CRACK_MEMORY_CACHE_MB.",
        required = true,
        validator = { it != null && it > 0 },
    )

    execute {
        ImageDiskCacheFingerprint.setCacheSize(diskCacheMb!!)
        ImageMemoryCacheFingerprint.setCacheSize(memoryCacheMb!!)
    }
}
