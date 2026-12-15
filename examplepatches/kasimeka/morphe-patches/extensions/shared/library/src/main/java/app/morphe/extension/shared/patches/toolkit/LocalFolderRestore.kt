package app.morphe.extension.shared.patches.toolkit

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import app.morphe.extension.shared.Logger
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/** Where an item lived on this device before export. */
internal sealed interface LocalOrigin {
    /** No local copy existed before export; keep exported copies in the export folder. */
    data object CloudOnly : LocalOrigin

    /** A local copy lived in [dirPath] (normalized, never inside the export folder). */
    @ConsistentCopyVisibility
    data class LocalFolder private constructor(val dirPath: String) : LocalOrigin {
        companion object {
            fun parse(rawDir: String?): LocalFolder? {
                val normalized =
                    rawDir?.trim()?.trimEnd('/')?.takeIf { it.isNotEmpty() } ?: return null
                return if (ItemPipelinePolicy.isExportOutputPath("$normalized/")) {
                    null
                } else {
                    LocalFolder(normalized)
                }
            }
        }
    }

    companion object {
        fun fromRaw(rawDir: String?): LocalOrigin = LocalFolder.parse(rawDir) ?: CloudOnly
    }
}

/** A parsed local source reference: either a filesystem path or a MediaStore content URI. */
internal sealed interface LocalSource {
    data class FilePath(val path: String) : LocalSource

    data class ContentUri(val uri: String) : LocalSource

    companion object {
        private const val CONTENT_SCHEME = "content://"

        fun parse(raw: String?): LocalSource? {
            val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            return if (trimmed.startsWith(CONTENT_SCHEME)) {
                ContentUri(trimmed)
            } else {
                FilePath(trimmed)
            }
        }
    }
}

/** Pure decision for whether an exported copy should move back to its original local folder. */
internal object LocalFolderRestorePolicy {
    private const val EXPORT_RELATIVE_PATH = "Pictures/GooglePhotos_Export/"
    private val MEDIASTORE_ROOTS = listOf("DCIM/", "Pictures/", "Movies/", "Download/")

    sealed interface RestorePlan {
        /** No local copy existed before export, or the copy is already in place. */
        data object KeepInExportFolder : RestorePlan

        data class MoveToFolder(
            val sourcePath: String,
            val targetDirPath: String,
            val targetRelativePath: String?,
        ) : RestorePlan
    }

    fun originFromFile(path: String): LocalOrigin = LocalOrigin.fromRaw(parentDir(path))

    fun originFromMediaStore(
        relativePath: String?,
        dataPath: String?,
        externalStorageRoot: String,
    ): LocalOrigin {
        val fromRelative =
            relativePath
                ?.trim()
                ?.trim('/')
                ?.takeIf { it.isNotEmpty() }
                ?.let { "${externalStorageRoot.trimEnd('/')}/$it" }
        val rawDir = fromRelative ?: dataPath?.takeIf { it.isNotBlank() }?.let(::parentDir)
        return LocalOrigin.fromRaw(rawDir)
    }

    fun plan(
        copyFile: CopyFile,
        origin: LocalOrigin,
        externalStorageRoot: String,
    ): RestorePlan {
        val sourcePath = (copyFile as? CopyFile.At)?.path?.trim().orEmpty()
        if (sourcePath.isEmpty()) {
            return RestorePlan.KeepInExportFolder
        }
        return when (origin) {
            LocalOrigin.CloudOnly -> RestorePlan.KeepInExportFolder
            is LocalOrigin.LocalFolder -> planMove(sourcePath, origin.dirPath, externalStorageRoot)
        }
    }

    fun exportRelativePath(): String = EXPORT_RELATIVE_PATH

    private fun planMove(
        sourcePath: String,
        targetDir: String,
        externalStorageRoot: String,
    ): RestorePlan {
        val sourceDir = parentDir(sourcePath)?.trimEnd('/').orEmpty()
        if (sourceDir == targetDir) {
            return RestorePlan.KeepInExportFolder
        }
        val rootPrefix = externalStorageRoot.trimEnd('/') + "/"
        val relative =
            if (targetDir.startsWith(rootPrefix)) {
                val candidate = targetDir.removePrefix(rootPrefix).trim('/') + "/"
                candidate.takeIf { rel -> MEDIASTORE_ROOTS.any { rel.startsWith(it) } }
            } else {
                null
            }
        return RestorePlan.MoveToFolder(sourcePath, targetDir, relative)
    }

    private fun parentDir(path: String): String? {
        val slash = path.lastIndexOf('/')
        return if (slash > 0) path.substring(0, slash) else null
    }
}

/**
 * Resolves where a local file lived before export, and moves the re-uploaded copy back into that
 * folder with its unique suffixed name right before Safe Offload marks the original trashed.
 */
internal object LocalFolderRestore {
    private const val MAX_NAME_ATTEMPTS = 1_000
    private const val COPY_BUFFER_BYTES = 64 * 1024

    fun resolveOrigin(context: Context, rawLocation: String?): LocalOrigin =
        when (val source = LocalSource.parse(rawLocation)) {
            null -> LocalOrigin.CloudOnly
            is LocalSource.FilePath -> resolveFileOrigin(source.path)
            is LocalSource.ContentUri -> resolveContentOrigin(context, source.uri)
        }

    private fun resolveFileOrigin(path: String): LocalOrigin =
        if (File(path).exists()) {
            LocalFolderRestorePolicy.originFromFile(path)
        } else {
            LocalOrigin.CloudOnly
        }

    private fun resolveContentOrigin(context: Context, uri: String): LocalOrigin {
        val (relPath, dataPath) = queryContentLocation(context, Uri.parse(uri))
        return LocalFolderRestorePolicy.originFromMediaStore(
            relPath,
            dataPath,
            externalStorageRoot(),
        )
    }

    /**
     * Moves [copyFile] back into [origin] when it existed locally before export. Returns the new
     * [File] if moved, or null if it stays in the export directory (or if moving failed).
     */
    fun moveIfNeeded(
        context: Context,
        copyFile: CopyFile,
        origin: LocalOrigin,
        isVideo: Boolean,
    ): File? =
        when (val plan = LocalFolderRestorePolicy.plan(copyFile, origin, externalStorageRoot())) {
            LocalFolderRestorePolicy.RestorePlan.KeepInExportFolder -> null
            is LocalFolderRestorePolicy.RestorePlan.MoveToFolder ->
                executeMove(context, plan, isVideo)
        }

    private fun executeMove(
        context: Context,
        plan: LocalFolderRestorePolicy.RestorePlan.MoveToFolder,
        isVideo: Boolean,
    ): File? {
        val source = File(plan.sourcePath)
        val targetDir = File(plan.targetDirPath)
        val readyDir = targetDir.isDirectory || targetDir.mkdirs()
        val dest =
            if (source.isFile && readyDir) pickNonCollidingDest(targetDir, source.name) else null
        return dest?.takeIf { target ->
            val moved =
                tryMediaStoreMove(context, source, target, plan.targetRelativePath, isVideo) ||
                    tryFilesystemMove(context, source, target)
            if (!moved) {
                Logger.printInfo {
                    "Could not move $source to $target; keeping copy in export folder"
                }
            }
            moved
        }
    }

    private fun tryMediaStoreMove(
        context: Context,
        source: File,
        dest: File,
        targetRelativePath: String?,
        isVideo: Boolean,
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || targetRelativePath == null) {
            return false
        }
        val uri = findExportedMediaStoreUri(context, source.name, isVideo) ?: return false
        val moved = runCatching {
            val values =
                ContentValues().apply {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, targetRelativePath)
                    put(MediaStore.MediaColumns.DISPLAY_NAME, dest.name)
                }
            context.contentResolver.update(uri, values, null, null) == 1 &&
                dest.isFile &&
                dest.length() > 0L
        }
            .getOrDefault(false)
        if (moved) {
            Logger.printInfo { "Restored ${source.name} to ${dest.parent} via MediaStore" }
        }
        return moved
    }

    private fun tryFilesystemMove(context: Context, source: File, dest: File): Boolean {
        val expectedLength = source.length()
        val renamed = source.renameTo(dest) && dest.isFile && dest.length() == expectedLength
        val moved = renamed || copyAndReplace(source, dest, expectedLength)
        if (moved) {
            MediaScannerConnection.scanFile(
                context,
                arrayOf(dest.absolutePath, source.absolutePath),
                null,
                null,
            )
            Logger.printInfo { "Restored ${source.name} to ${dest.parent} via filesystem" }
        }
        return moved
    }

    private fun copyAndReplace(source: File, dest: File, expectedLength: Long): Boolean {
        val tmp = File(dest.parentFile, ".${dest.name}.morphe_tmp")
        return runCatching {
                FileInputStream(source).use { input ->
                    FileOutputStream(tmp).use { output ->
                        input.copyTo(output, COPY_BUFFER_BYTES)
                        output.fd.sync()
                    }
                }
                val committed =
                    tmp.length() == expectedLength &&
                        run {
                            tmp.setLastModified(source.lastModified())
                            tmp.renameTo(dest)
                        } &&
                        dest.isFile &&
                        dest.length() == expectedLength
                if (committed) {
                    source.delete()
                } else {
                    tmp.delete()
                }
                committed
            }
            .onFailure { tmp.delete() }
            .getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    private fun queryContentLocation(context: Context, uri: Uri): Pair<String?, String?> {
        val hasRelative = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val cols =
            if (hasRelative) {
                arrayOf(MediaStore.MediaColumns.RELATIVE_PATH, MediaStore.MediaColumns.DATA)
            } else {
                arrayOf(MediaStore.MediaColumns.DATA)
            }
        val empty = null to null
        return runCatching {
                context.contentResolver.query(uri, cols, null, null, null)?.use { c ->
                    if (!c.moveToFirst()) {
                        empty
                    } else if (hasRelative) {
                        c.getString(0) to c.getString(1)
                    } else {
                        null to c.getString(0)
                    }
                } ?: empty
            }
            .getOrDefault(empty)
    }

    private fun findExportedMediaStoreUri(
        context: Context,
        displayName: String,
        isVideo: Boolean,
    ): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val collection =
            if (isVideo) {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
        val rel = LocalFolderRestorePolicy.exportRelativePath()
        val selection =
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} IN (?, ?)"
        val args = arrayOf(displayName, rel, rel.trimEnd('/'))
        return runCatching {
            context.contentResolver
                .query(
                    collection,
                    arrayOf(MediaStore.MediaColumns._ID),
                    selection,
                    args,
                    null,
                )
                ?.use { c ->
                    if (c.moveToFirst()) {
                        ContentUris.withAppendedId(collection, c.getLong(0))
                    } else {
                        null
                    }
                }
        }
            .getOrNull()
    }

    private fun pickNonCollidingDest(targetDir: File, fileName: String): File? {
        val dot = fileName.lastIndexOf('.')
        val base = if (dot > 0) fileName.substring(0, dot) else fileName
        val ext = if (dot > 0) fileName.substring(dot) else ""
        return (0..MAX_NAME_ATTEMPTS)
            .asSequence()
            .map { attempt ->
                File(targetDir, if (attempt == 0) fileName else "${base}_$attempt$ext")
            }
            .firstOrNull { !it.exists() }
    }

    private fun externalStorageRoot(): String = runCatching {
        Environment.getExternalStorageDirectory().canonicalPath
    }
        .getOrDefault(Environment.getExternalStorageDirectory().absolutePath)
}
