package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.requests.ExportSafety
import app.morphe.extension.shared.requests.MediaExport
import app.morphe.extension.shared.requests.TrustedGoogleMedia
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap

/** Whether an item's original made it into its stage file. */
internal sealed interface StageResult {
    data object Copied : StageResult

    /** No source had it; [reason] says why the device copy could not be read, if one was there. */
    data class Missing(val reason: String?) : StageResult
}

/**
 * Gets one item into its stage file, from the device when it is there and by download otherwise,
 * and publishes it to the export folder.
 */
internal class ItemPipeline(
    private val context: Context,
    private val ledger: ExportSessionLedger,
    private val link: DownloadLink,
) {
    private val resolvedDates = ConcurrentHashMap<String, MediaDate>()
    private val resolvedOffsets = ConcurrentHashMap<String, Int>()
    private val resolvedOrigins = ConcurrentHashMap<String, LocalOrigin>()

    // The local file a stage file was copied from, with its size then. A download leaves nothing
    // here, so only a copy made from a local file ever has a local original to trash.
    private val copiedFrom = ConcurrentHashMap<String, Pair<String, Long>>()

    fun stage(
        entry: ExportSessionLedger.Entry,
        stageFile: File,
        account: StorageScanner.AccountInfo?,
    ): StageResult {
        var localMtime = 0L
        copiedFrom.remove(stageFile.absolutePath)
        val copied =
            if (stageFromDevice(entry, stageFile)) {
                val devicePath = ItemPipelinePolicy.localPath(entry.item.remoteUrl)
                rememberOrigin(stageFile, devicePath)
                devicePath?.let { copiedFrom[stageFile.absolutePath] = it to File(it).length() }
                localMtime = devicePath?.let(::File)?.lastModified() ?: 0L
                true
            } else {
                val local = stageFromLocalMedia(entry, stageFile, account)
                val mtime = local.getOrNull() ?: 0L
                if (mtime > 0L) {
                    localMtime = mtime
                    true
                } else {
                    if (!download(entry, stageFile)) {
                        return StageResult.Missing(
                            local.exceptionOrNull()?.let { "Local read failed: ${it.message}" },
                        )
                    }
                    true
                }
            }
        if (copied) {
            DateDiagnostics.log(
                account?.dbPath,
                entry.item.dedupKey,
                entry.sanitizedFilename,
                localMtime,
            )
            // Photos' stored taken time is wall-clock written as UTC; the real instant is needed.
            val capture =
                CaptureTimeReader.read(
                    account?.dbPath,
                    entry.item.dedupKey,
                    entry.item.captureTimestamp,
                )
            capture.offsetMillis?.let { resolvedOffsets[stageFile.absolutePath] = it }
            val uploadMillis =
                if (entry.item.captureTimestamp <= 0L && localMtime <= 0L) {
                    LocalMediaPath.resolveUploadTimestamp(account, entry.item.dedupKey)
                } else {
                    0L
                }
            resolvedDates[stageFile.absolutePath] =
                ItemPipelinePolicy.pickDate(
                    captureMillis = capture.utcMillis,
                    localMtimeMillis = localMtime,
                    uploadMillis = uploadMillis,
                    nowMillis = System.currentTimeMillis(),
                )
        }
        return StageResult.Copied
    }

    /** Photos and free items outside Safe Offload may fall back to a full-size thumbnail. */
    fun stageThumbnail(
        entry: ExportSessionLedger.Entry,
        stageFile: File,
        account: StorageScanner.AccountInfo?,
    ): Boolean {
        if (
            !ItemPipelinePolicy.mayUseThumbnail(
                entry.isVideo,
                entry.item.quotaBytes,
                ledger.mode == ExportMode.SAFE_OFFLOAD,
            )
        ) {
            return false
        }
        val bitmap = runCatching {
            ThumbnailLoader.fetch(context, entry.item.remoteUrl, account)
        }
            .getOrNull()
        val bytes = bitmap?.let(::jpegBytes) ?: return false
        return runCatching {
                FileOutputStream(stageFile).use { it.write(bytes) }
                entry.progressed(bytes.size.toLong())
                entry.sizeKnown(bytes.size.toLong())
                stageFile.length() > 0L
            }
            .getOrDefault(false)
    }

    /**
     * Tags and stamps the staged copy as Safe Offload needs, publishes it, and marks the item
     * published. Returns the published size.
     */
    fun publish(entry: ExportSessionLedger.Entry, stageFile: File, staged: StagedCopy): Long {
        val date =
            resolvedDates.remove(stageFile.absolutePath)
                ?: ItemPipelinePolicy.pickDate(
                    captureMillis = entry.item.captureTimestamp,
                    localMtimeMillis = 0L,
                    uploadMillis = 0L,
                    nowMillis = System.currentTimeMillis(),
                )
        val dateMillis = date.millisOrZero()
        val zoneOffset = resolvedOffsets.remove(stageFile.absolutePath)
        val safeOffload = ledger.mode == ExportMode.SAFE_OFFLOAD
        // The bytes decide the type: the library's mime type is the cloud copy's, so a HEIC original
        // (a local copy of a storage-saver backup) arrived named .heic with image/jpeg and was
        // saved as `.heic.jpg`, which Photos never took up as a copy.
        val sniffed =
            ExportSafety.sniffImageMime(readHead(stageFile))?.let {
                ExportSafety.mimeForName(entry.sanitizedFilename, it)
            }
        val mime = sniffed ?: entry.resolvedMime
        val name =
            sniffed?.let { ExportSafety.nameForMime(entry.sanitizedFilename, it) }
                ?: entry.sanitizedFilename
        if (name != entry.sanitizedFilename || mime != entry.resolvedMime) {
            Logger.printInfo {
                "Type for ${entry.sanitizedFilename}: library says ${entry.resolvedMime}, bytes " +
                    "are $mime; saved as $name"
            }
        }
        // Photos' own date is written in too, not only fallbacks: an original whose date came from
        // its modified time or filename downloads with no embedded date, and the re-upload would
        // be dated with the moment it was downloaded. Stamping comes before tagging so the
        // re-upload key is computed from the final bytes.
        if (DateStampPolicy.shouldEmbed(date, staged, entry.item.quotaBytes, safeOffload)) {
            val embedded = MediaDateStamper.stampIfMissing(stageFile, mime, dateMillis, zoneOffset)
            Logger.printInfo { "Date for $name: ${date::class.simpleName}, embedded=$embedded" }
        }
        val tagged =
            !ItemPipelinePolicy.needsDedupTag(entry.item.quotaBytes) ||
                tagForReupload(entry, stageFile)
        if (safeOffload && staged == StagedCopy.ORIGINAL) {
            val stamp = "${ExportStamp.SOURCE_PREFIX}${entry.item.dedupKey}"
            runCatching { ExportStamp.stampFile(stageFile, stamp) }
                .onFailure { Logger.printException({ "Could not stamp export $stageFile" }, it) }
        }
        val committedBytes = stageFile.length()
        val reuploadKey = if (safeOffload) reuploadKeyOf(stageFile) else null
        val saved =
            MediaExport.publish(context, stageFile, name, mime, dateMillis)
        stageFile.delete()
        val published =
            when {
                staged == StagedCopy.THUMBNAIL -> PublishedCopy.Thumbnail
                !tagged -> PublishedCopy.Untagged
                else -> PublishedCopy.Original(reuploadKey)
            }
        val folder = resolvedOrigins.remove(stageFile.absolutePath) ?: LocalOrigin.CloudOnly
        val from = copiedFrom.remove(stageFile.absolutePath)
        val origin =
            if (from != null && published is PublishedCopy.Original) {
                folder.withOriginal(from.first, from.second)
            } else {
                folder
            }
        entry.published(published, committedBytes, saved, origin)
        return committedBytes
    }

    // The first bytes of the staged copy: enough to tell its image format.
    private fun readHead(file: File): ByteArray =
        runCatching {
                file.inputStream().use { input ->
                    val head = ByteArray(HEAD_BYTES)
                    head.copyOf(maxOf(0, input.read(head)))
                }
            }
            .getOrDefault(ByteArray(0))

    private fun rememberOrigin(stageFile: File, rawLocation: String?) {
        val key = stageFile.absolutePath
        if (resolvedOrigins.containsKey(key)) return
        val origin = LocalFolderRestore.resolveOrigin(context, rawLocation)
        if (origin is LocalOrigin.LocalFolder) {
            resolvedOrigins[key] = origin
        }
    }

    private fun reuploadKeyOf(stageFile: File): String? = runCatching {
        BackupFolderEnforcer.dedupKeyOf(stageFile)
    }
        .onFailure {
            Logger.printException({ "Could not compute dedup key for $stageFile" }, it)
        }
        .getOrNull()

    private fun stageFromDevice(entry: ExportSessionLedger.Entry, stageFile: File): Boolean =
        ItemPipelinePolicy.localPath(entry.item.remoteUrl)
            ?.let(::File)
            ?.takeIf(File::canRead)
            ?.let { copyToStage(FileInputStream(it), stageFile, entry) } == true

    private fun stageFromLocalMedia(
        entry: ExportSessionLedger.Entry,
        stageFile: File,
        account: StorageScanner.AccountInfo?,
    ): Result<Long> = runCatching {
        val candidates = LocalMediaPath.findCandidates(context, account, entry.item, entry.isVideo)
        for (match in candidates) {
            if (link.stopRequested) return@runCatching 0L
            val size = probeLocalSize(match.location)
            if (size <= 0L) continue
            // Record the first existing local folder even if we fall back to downloading full
            // quality.
            rememberOrigin(stageFile, match.location)
            val (w, h) = if (!entry.isVideo) probeImageBounds(match.location) else (0 to 0)
            if (
                !ItemPipelinePolicy.isFullQualityLocalCopy(
                    exactDedupMatch = match.exactDedupMatch,
                    isVideo = entry.isVideo,
                    localBytes = size,
                    remoteBytes = entry.item.sizeBytes,
                    localWidth = w,
                    localHeight = h,
                    remoteWidth = entry.item.width,
                    remoteHeight = entry.item.height,
                )
            ) {
                continue
            }
            val input = openLocalStream(match.location) ?: continue
            if (copyToStage(input, stageFile, entry)) {
                copiedFrom[stageFile.absolutePath] = match.location to size
                val stagedBytes = stageFile.length()
                entry.sizeKnown(stagedBytes)
                Logger.printInfo {
                    "Staged full-quality local copy (exact=${match.exactDedupMatch}) for " +
                        "${entry.sanitizedFilename} ($stagedBytes B), skipped download"
                }
                return@runCatching probeLocalMtime(match.location).coerceAtLeast(1L)
            }
        }
        0L
    }

    private fun probeLocalMtime(location: String): Long = runCatching {
        if (location.startsWith("content://")) {
            context.contentResolver
                .query(
                    Uri.parse(location),
                    arrayOf(MediaStore.MediaColumns.DATE_MODIFIED),
                    null,
                    null,
                    null,
                )
                ?.use { c ->
                    if (c.moveToFirst()) c.getLong(0) * 1000L else 0L
                } ?: 0L
        } else {
            File(location).takeIf(File::exists)?.lastModified() ?: 0L
        }
    }
        .getOrDefault(0L)

    private fun openLocalStream(location: String): InputStream? = runCatching {
        if (location.startsWith("content://")) {
            context.contentResolver.openInputStream(Uri.parse(location))
        } else {
            File(location).takeIf(File::canRead)?.let(::FileInputStream)
        }
    }
        .getOrNull()

    private fun probeLocalSize(location: String): Long = runCatching {
        if (location.startsWith("content://")) {
            context.contentResolver.openAssetFileDescriptor(Uri.parse(location), "r")?.use {
                it.length
            } ?: -1L
        } else {
            File(location).takeIf(File::canRead)?.length() ?: -1L
        }
    }
        .getOrDefault(-1L)

    private fun probeImageBounds(location: String): Pair<Int, Int> = runCatching {
        openLocalStream(location)?.use { stream ->
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeStream(stream, null, opts)
            opts.outWidth to opts.outHeight
        } ?: (0 to 0)
    }
        .getOrDefault(0 to 0)

    private fun download(entry: ExportSessionLedger.Entry, stageFile: File): Boolean {
        val remote = entry.item.remoteUrl
        return !link.stopRequested &&
            remote != null &&
            TrustedGoogleMedia.isMediaUrl(remote) &&
            RemoteDownload(link, entry, stageFile).run()
    }

    private fun copyToStage(
        input: InputStream,
        stageFile: File,
        entry: ExportSessionLedger.Entry,
    ): Boolean = input.use { source ->
        FileOutputStream(stageFile).use { output ->
            val buffer = ByteArray(COPY_BUFFER_BYTES)
            var written = 0L
            var read = source.read(buffer)
            while (read > 0 && !link.stopRequested) {
                output.write(buffer, 0, read)
                written += read
                entry.progressed(written)
                link.received(read)
                read = source.read(buffer)
            }
            entry.progressed(written)
            !link.stopRequested && written > 0L
        }
    }

    private fun tagForReupload(entry: ExportSessionLedger.Entry, stageFile: File): Boolean =
        runCatching {
            DedupBreaker.tag(stageFile, "morphe-reupload:${entry.item.dedupKey}")
        }
        .onFailure { Logger.printException({ "DedupBreaker tag skipped" }, it) }
        .getOrDefault(false)

    private fun jpegBytes(bitmap: Bitmap): ByteArray =
        ByteArrayOutputStream()
            .also { bitmap.compress(Bitmap.CompressFormat.JPEG, THUMBNAIL_QUALITY, it) }
            .toByteArray()

    private companion object {
        const val COPY_BUFFER_BYTES = 256 * 1024
        const val HEAD_BYTES = 16
        const val THUMBNAIL_QUALITY = 95
    }
}
