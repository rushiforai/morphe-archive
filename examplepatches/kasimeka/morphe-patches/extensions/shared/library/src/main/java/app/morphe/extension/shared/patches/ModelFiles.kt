package app.morphe.extension.shared.patches

import android.content.Context
import android.util.Base64
import app.morphe.extension.shared.Logger
import java.io.File

private const val MDD_MODELS_REL_PATH = "datadownload/shared/public"
private const val SHARED_PREFS_DIR_NAME = "shared_prefs"
private const val MIN_GROUPS_MANIFEST_BYTES = 500
private const val MIN_FILES_MANIFEST_BYTES = 1_000
private const val MIN_MIGRATIONS_MANIFEST_BYTES = 20

// GPU-only models; deleting them on weak GPUs makes Photos fall back to its CPU models.
private val GPU_ONLY_MODEL_FILES =
    listOf(
        "pfdm_v2_gpu.tflite.enc",
        "pfdrff_v2_gpu.tflite.enc",
        "pfpfd_v2.tflite.enc",
        "pfdmtw_v2.tflite.enc",
    )

internal object AndroidBase64 : Base64Codec {
    override fun decode(text: String): ByteArray = Base64.decode(text, Base64.DEFAULT)

    override fun encode(bytes: ByteArray, padding: Padding): String {
        val flags =
            when (padding) {
                Padding.PADDED -> Base64.NO_WRAP
                Padding.UNPADDED -> Base64.NO_WRAP or Base64.NO_PADDING
            }
        return Base64.encodeToString(bytes, flags)
    }
}

/** Which MDD manifests in shared_prefs are present and fit this install. */
internal data class ManifestStatus(
    val groups: Boolean,
    val files: Boolean,
    val migrations: Boolean,
) {
    val isComplete: Boolean
        get() = groups && files && migrations
}

/** The model files and MDD manifests of one Photos install. Every function touches the disk. */
internal class ModelFiles(context: Context) {
    private val packageName: String = context.packageName
    val modelsDir = File(context.filesDir, MDD_MODELS_REL_PATH)
    val prefsDir = File(File(context.applicationInfo.dataDir), SHARED_PREFS_DIR_NAME)

    fun model(name: String): File = File(modelsDir, name)

    fun installedCount(catalog: ModelCatalog): Int =
        catalog.fileToSha.keys.count { model(it).length() > 0 }

    fun hasEmptyFiles(catalog: ModelCatalog): Boolean =
        catalog.fileToSha.keys.any { model(it).let { file -> file.exists() && file.length() <= 0 } }

    fun cachedBytes(): Long =
        modelsDir.listFiles().orEmpty().filter { it.isFile }.sumOf { it.length().coerceAtLeast(0) }

    fun groupStatus(name: String, entries: List<ModelEntry>): GroupStatus {
        val files = entries.map { model(it.filename) }
        return GroupStatus(
            name = name,
            total = entries.size,
            installed = files.count { it.length() > 0 },
            empty = files.count { it.exists() && it.length() <= 0 },
        )
    }

    fun manifestStatus(): ManifestStatus =
        ManifestStatus(
            groups = isGroupsManifestCurrent(File(prefsDir, MDD_GROUPS_XML)),
            files = File(prefsDir, MDD_FILES_XML).length() > MIN_FILES_MANIFEST_BYTES,
            migrations =
                File(prefsDir, MDD_MIGRATIONS_XML).length() > MIN_MIGRATIONS_MANIFEST_BYTES,
        )

    /** Writes the bundled MDD manifests into shared_prefs, rewritten for this package. */
    fun injectManifests(excluded: Set<String>) {
        prefsDir.mkdirs()
        for ((name, bundled) in MddManifests.MANIFESTS) {
            val rewritten = rewriteManifest(name, bundled, packageName, excluded, AndroidBase64)
            runCatching { File(prefsDir, name).writeText(rewritten ?: bundled) }
                .onSuccess {
                    if (rewritten != null) {
                        Logger.printInfo {
                            "PhotosModelSeeder: Patched manifest $name for $packageName"
                        }
                    }
                }
                .onFailure {
                    Logger.printInfo { "PhotosModelSeeder: Failed to write manifest $name: $it" }
                }
        }
    }

    fun purgeGpuModels() {
        if (GpuTier.gpuClass == GpuClass.CAPABLE) {
            return
        }
        val present = GPU_ONLY_MODEL_FILES.map(::model).filter { it.exists() }
        if (present.isEmpty()) {
            return
        }
        CdnAssetDownloader.unlockDirectory(modelsDir)
        present.forEach { file ->
            val deleted = file.delete()
            Logger.printInfo {
                "PhotosModelSeeder: Purged GPU model ${file.name} (deleted=$deleted) for CPU fallback"
            }
        }
        CdnAssetDownloader.lockDirectory(modelsDir)
    }

    /** Deletes every cached model file and returns the bytes freed. */
    fun deleteModels(): Long {
        if (!modelsDir.isDirectory) {
            return 0L
        }
        CdnAssetDownloader.unlockDirectory(modelsDir)
        val freed =
            modelsDir
                .listFiles()
                .orEmpty()
                .filter { it.isFile }
                .sumOf { file ->
                    val length = file.length().coerceAtLeast(0)
                    if (file.delete()) length else 0L
                }
        // Stock on-demand editing downloads still need to write here.
        CdnAssetDownloader.unlockOwnerDirectory(modelsDir)
        return freed
    }

    private fun isGroupsManifestCurrent(file: File): Boolean {
        if (file.length() < MIN_GROUPS_MANIFEST_BYTES) {
            return false
        }
        val check =
            runCatching { checkGroupsManifest(file.readText(), packageName, GpuTier.gpuClass) }
                .getOrDefault(GroupsManifestCheck.WRONG_PACKAGE)
        if (check != GroupsManifestCheck.CURRENT) {
            Logger.printInfo { "PhotosModelSeeder: Groups manifest needs re-patching ($check)" }
        }
        return check == GroupsManifestCheck.CURRENT
    }
}
