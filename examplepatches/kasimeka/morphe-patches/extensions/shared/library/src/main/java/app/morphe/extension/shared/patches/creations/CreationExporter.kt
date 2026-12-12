package app.morphe.extension.shared.patches.creations

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.media.ExifInterface
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.requests.TrustedGoogleMedia
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Downloads one creation and writes it to Pictures/Google Photos under Photos' own export name,
 * with the source media's capture time, then records it as saved.
 */
internal class CreationExporter(private val uris: MediaUriResolver, private val glide: GlideFiles) {
    fun save(context: Context, mediaItem: Any): Boolean {
        val uri = uris.resolve(context, mediaItem)
        val time = MediaItemProbe.creationTime(mediaItem)
        val target = CreationNaming.exportTarget(uri?.let(context.contentResolver::getType), time)
        val job = ExportJob(context, mediaItem, uri, target)
        val temp = tempFile(context, target) ?: return false
        return try {
            runCatching { export(job, temp) }
                .onFailure { Logger.printException({ "Error streaming creation to storage" }, it) }
                .getOrDefault(false)
        } finally {
            temp.delete()
        }
    }

    private fun tempFile(context: Context, target: ExportTarget): File? =
        runCatching {
                File.createTempFile("morphe_creation_", target.kind.extension, context.cacheDir)
            }
            .onFailure { Logger.printException({ "Could not create a temporary file" }, it) }
            .getOrNull()

    private fun export(job: ExportJob, temp: File): Boolean {
        if (!download(job, temp)) {
            Logger.printException { "Failed to download creation via Glide and the media stream" }
            return false
        }
        if (job.target.kind == CreationKind.COLLAGE) {
            stampExif(temp, job.target)
        }
        removePreviousCopies(job)
        val published =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                publishToMediaStore(job, temp)
            } else {
                publishToFile(job, temp)
            }
        if (published) {
            MediaScannerConnection.scanFile(
                job.context,
                arrayOf(targetFile(job).absolutePath),
                arrayOf(job.target.mimeType),
                null,
            )
            val uriKey = job.uri?.path?.let(CreationNaming::keyFromUriPath)
            val export =
                SavedExport(MediaItemProbe.itemKey(job.mediaItem), uriKey, job.target.fileName)
            CreationRegistry.recordExport(job.context, export)
        }
        return published
    }

    private fun download(job: ExportJob, temp: File): Boolean {
        val loaded =
            glide.load(job.context, job.mediaItem, job.uri, temp) ||
                job.uri != null && stream(job.context, job.uri, temp)
        return loaded && temp.length() > 0
    }

    private fun stream(context: Context, uri: Uri, temp: File): Boolean {
        Logger.printDebug { "Glide produced no file; falling back to the media stream" }
        if (MediaText.isHttpScheme(uri.scheme) && !TrustedGoogleMedia.isMediaUrl(uri.toString())) {
            throw IOException("Untrusted media URL blocked")
        }
        MediaStreams.open(context, uri)?.use { input ->
            FileOutputStream(temp).use { output -> input.copyTo(output, COPY_BUFFER_BYTES) }
        }
        return temp.length() > 0
    }

    private fun stampExif(temp: File, target: ExportTarget) {
        runCatching {
                val exif = ExifInterface(temp.absolutePath)
                val date = CreationNaming.exifDateTime(target.time)
                EXIF_DATE_TAGS.forEach { tag -> exif.setAttribute(tag, date) }
                val offset = target.time.offsetMs
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && offset != null) {
                    val text = CreationNaming.exifOffset(offset)
                    runCatching { EXIF_OFFSET_TAGS.forEach { tag -> exif.setAttribute(tag, text) } }
                }
                exif.saveAttributes()
            }
            .onFailure { Logger.printInfo { "Failed embedding EXIF attributes: $it" } }
    }

    // A creation saved again replaces its earlier export, including MediaStore's "name (1).jpg"
    // copies.
    private fun removePreviousCopies(job: ExportJob) {
        val name = job.target.fileName
        val base = CreationNaming.baseName(name)
        runCatching {
            job.context.contentResolver.delete(
                table(job.target),
                "(${MediaStore.MediaColumns.DISPLAY_NAME}=? OR " +
                    "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?) AND " +
                    "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?",
                arrayOf(name, "$base (%)%", "%Google Photos%"),
            )
        }
        runCatching {
            targetFile(job).delete()
            PhotosFolder.dir()
                .listFiles { _, fileName ->
                    fileName.startsWith("$base (") && fileName.endsWith(job.target.kind.extension)
                }
                .orEmpty()
                .forEach { it.delete() }
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun publishToMediaStore(job: ExportJob, temp: File): Boolean {
        val resolver: ContentResolver = job.context.contentResolver
        val inserted = resolver.insert(table(job.target), pendingValues(job.target))
        if (inserted == null) {
            Logger.printException { "Failed to create MediaStore entry for ${job.target.fileName}" }
            return false
        }
        val written =
            resolver.openOutputStream(inserted)?.use { output ->
                temp.inputStream().use { input -> input.copyTo(output, COPY_BUFFER_BYTES) }
                true
            } == true
        if (written) {
            resolver.update(inserted, publishedValues(job.target), null, null)
            targetFile(job).takeIf { it.exists() }?.setLastModified(job.target.time.utcMs)
        }
        return written
    }

    private fun publishToFile(job: ExportJob, temp: File): Boolean {
        val dir = PhotosFolder.dir()
        if (!dir.exists() && !dir.mkdirs()) {
            Logger.printException { "Failed to create directory: ${dir.absolutePath}" }
            return false
        }
        temp.copyTo(targetFile(job), overwrite = true, bufferSize = COPY_BUFFER_BYTES)
        targetFile(job).setLastModified(job.target.time.utcMs)
        return true
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun pendingValues(target: ExportTarget): ContentValues {
        val values = publishedValues(target)
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, target.fileName)
        values.put(MediaStore.MediaColumns.MIME_TYPE, target.mimeType)
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, PhotosFolder.RELATIVE_PATH)
        values.put(MediaStore.MediaColumns.IS_PENDING, 1)
        return values
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun publishedValues(target: ExportTarget): ContentValues {
        val seconds = target.time.utcMs / MS_PER_SECOND
        val values = ContentValues()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        values.put(MediaStore.MediaColumns.DATE_TAKEN, target.time.utcMs)
        values.put(MediaStore.MediaColumns.DATE_ADDED, seconds)
        values.put(MediaStore.MediaColumns.DATE_MODIFIED, seconds)
        return values
    }

    private fun table(target: ExportTarget): Uri =
        when (target.kind) {
            CreationKind.COLLAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            CreationKind.ANIMATION -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

    private fun targetFile(job: ExportJob): File = PhotosFolder.file(job.target.fileName)

    private data class ExportJob(
        val context: Context,
        val mediaItem: Any,
        val uri: Uri?,
        val target: ExportTarget,
    )

    private companion object {
        const val COPY_BUFFER_BYTES = 16_384
        const val MS_PER_SECOND = 1_000L
        val EXIF_DATE_TAGS =
            listOf(
                ExifInterface.TAG_DATETIME_ORIGINAL,
                ExifInterface.TAG_DATETIME,
                ExifInterface.TAG_DATETIME_DIGITIZED,
            )
        val EXIF_OFFSET_TAGS = listOf("OffsetTimeOriginal", "OffsetTime", "OffsetTimeDigitized")
    }
}
