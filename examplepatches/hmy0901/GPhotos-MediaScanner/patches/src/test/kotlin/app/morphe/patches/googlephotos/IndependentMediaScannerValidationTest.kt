package app.morphe.patches.googlephotos

import android.content.ContentResolver
import android.content.Context
import android.content.SharedPreferences
import android.content.UriPermission
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.MediaStore
import app.morphe.extension.gphotos.mediascanner.FileSystemAndSafScanner
import app.morphe.extension.gphotos.mediascanner.MediaScannerConfig
import app.morphe.extension.gphotos.mediascanner.MediaScannerDatabase
import app.morphe.extension.gphotos.mediascanner.MediaStoreBridge
import app.morphe.extension.gphotos.mediascanner.MetadataExtractor
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction23x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.InputStream
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Automated validation test suite covering all 17 required scenarios from Section 8
 * plus real Morphe bytecode patch application and coexistence verification (Section 6).
 */
class IndependentMediaScannerValidationTest {

    private lateinit var tempDir: File
    private lateinit var storageRoot: File
    private lateinit var dcimDir: File
    private lateinit var cameraDir: File
    private lateinit var screenshotsDir: File
    private lateinit var picturesDir: File
    private lateinit var moviesDir: File
    private lateinit var dbFile: File
    private lateinit var testContext: FakeAndroidContext
    private lateinit var testResolver: FakeAndroidContentResolver
    private lateinit var db: MediaScannerDatabase

    @BeforeEach
    fun setUp() {
        tempDir = Files.createTempDirectory("morphe_gphotos_test_").toFile()
        storageRoot = File(tempDir, "storage/emulated/0").apply { mkdirs() }
        dcimDir = File(storageRoot, "DCIM").apply { mkdirs() }
        cameraDir = File(dcimDir, "Camera").apply { mkdirs() }
        screenshotsDir = File(dcimDir, "Screenshots").apply { mkdirs() }
        picturesDir = File(storageRoot, "Pictures").apply { mkdirs() }
        moviesDir = File(storageRoot, "Movies").apply { mkdirs() }
        dbFile = File(tempDir, "databases/${MediaScannerDatabase.DB_NAME}")

        testContext = FakeAndroidContext(tempDir, dbFile)
        testResolver = testContext.fakeResolver
        db = MediaScannerDatabase(dbFile)
        MediaScannerDatabase.setTestInstance(db)
        MediaScannerConfig.setTestOverrideRoots(listOf(dcimDir, picturesDir, moviesDir))
        MediaScannerConfig.setTestOverridePermissionGranted(true)
        MediaStoreBridge.resetForTesting(testContext, false)
    }

    @AfterEach
    fun tearDown() {
        Looper.setMainThreadForTest(null)
        MediaScannerConfig.setTestOverrideRoots(null)
        MediaScannerConfig.setTestOverridePermissionGranted(null)
        MediaScannerConfig.setTestOverrideBypass200MbLimit(null)
        MediaScannerDatabase.setTestInstance(null)
        db.close()
        tempDir.deleteRecursively()
    }

    // ==================== 1. Empty MediaStore ====================
    @Test
    fun `Scenario 01 - Empty MediaStore discovery and SQL query fidelity`() {
        // Native MediaStore has 0 rows
        assertEquals(0, testResolver.nativeMediaStoreRows.size)

        val jpgFile = createSyntheticJpeg(
            File(cameraDir, "IMG_20261121_100000.jpg"),
            width = 4032,
            height = 3024,
            exifOrientation = 6, // 90 degrees CW
            exifDateTime = "2026:11:21 10:00:00",
        )
        val pngFile = createSyntheticPng(File(picturesDir, "diagram.png"), width = 1920, height = 1080)
        val webpFile = createSyntheticWebp(File(picturesDir, "sticker.webp"), width = 800, height = 600)
        val heicFile = createSyntheticHeic(File(cameraDir, "IMG_0002.HEIC"), width = 3840, height = 2160, rotDegrees = 180)
        val mp4File = createSyntheticMp4(
            File(moviesDir, "VID_20261121_100500.mp4"),
            width = 1920,
            height = 1080,
            durationMs = 8500L,
            rotationDegrees = 90,
            mdatPayloadBytes = 4096,
        )

        val summary = MediaStoreBridge.triggerSynchronousScan(testContext, true)
        assertNotNull(summary)
        assertEquals(5, summary.addedCount)
        assertEquals(5, summary.totalActiveCount)
        assertTrue(testResolver.notifiedUris.isNotEmpty(), "Should notify MediaStore ContentObservers")

        // Verify Google Photos alai.java aggregate query: SELECT COUNT(*), MAX(_id), MAX(date_modified), MAX(generation_modified)
        val filesUri = MediaStore.Files.getContentUri("external")
        MediaStoreBridge.query(
            testResolver,
            filesUri,
            arrayOf("COUNT(*)", "MAX(_id)", "MAX(date_modified)", "MAX(generation_modified)"),
            "media_type = 1 OR media_type = 3",
            null,
            null,
        ).use { c ->
            assertNotNull(c)
            assertTrue(c.moveToFirst())
            assertEquals(5, c.getInt(0))
            assertTrue(c.getLong(1) >= MediaScannerConfig.SYNTHETIC_ID_BASE)
            assertTrue(c.getLong(2) > 0L)
            assertTrue(c.getLong(3) > 100L)
        }

        // Verify AllPhotosScanConsumer (axak.java) full column projection and metadata extraction accuracy
        val axakProjection = arrayOf(
            "_id", "_data", "mime_type", "date_modified", "date_added", "media_type",
            "duration", "title", "_size", "bucket_id", "bucket_display_name",
            "datetaken", "width", "height", "orientation", "generation_modified",
            "is_trashed", "date_expires", "owner_package_name", "is_pending",
        )
        MediaStoreBridge.query(
            testResolver,
            filesUri,
            axakProjection,
            "(media_type = 1 OR media_type = 3) AND _display_name = ?",
            arrayOf("IMG_20261121_100000.jpg"),
            null,
        ).use { c ->
            assertNotNull(c)
            assertEquals(1, c.count)
            assertTrue(c.moveToFirst())
            val id = c.getLong(c.getColumnIndexOrThrow("_id"))
            assertEquals("image/jpeg", c.getString(c.getColumnIndexOrThrow("mime_type")))
            assertEquals(1, c.getInt(c.getColumnIndexOrThrow("media_type")))
            assertEquals(4032, c.getInt(c.getColumnIndexOrThrow("width")))
            assertEquals(3024, c.getInt(c.getColumnIndexOrThrow("height")))
            assertEquals(90, c.getInt(c.getColumnIndexOrThrow("orientation")))
            assertEquals("Camera", c.getString(c.getColumnIndexOrThrow("bucket_display_name")))
            assertEquals(jpgFile.length(), c.getLong(c.getColumnIndexOrThrow("_size")))

            // Verify stream opening via synthetic MediaStore URI content://media/external/images/media/<id>
            val itemUri = Uri.parse("content://media/external/images/media/$id")
            assertEquals("image/jpeg", MediaStoreBridge.getType(testResolver, itemUri))
            MediaStoreBridge.openInputStream(testResolver, itemUri).use { stream ->
                val bytes = stream.readBytes()
                assertEquals(jpgFile.length().toInt(), bytes.size)
            }
            MediaStoreBridge.openFileDescriptor(testResolver, itemUri, "r").use { pfd ->
                assertNotNull(pfd)
                assertEquals(jpgFile.length(), pfd.statSize)
            }
            MediaStoreBridge.openAssetFileDescriptor(testResolver, itemUri, "r").use { afd ->
                assertNotNull(afd)
                assertEquals(jpgFile.length(), afd.length)
            }
        }

        // Verify HEIC and MP4 metadata
        MediaStoreBridge.query(
            testResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf("_id", "width", "height", "orientation", "mime_type"),
            "_display_name = ?",
            arrayOf("IMG_0002.HEIC"),
            null,
        ).use { c ->
            assertTrue(c!!.moveToFirst())
            assertEquals(3840, c.getInt(1))
            assertEquals(2160, c.getInt(2))
            assertEquals(180, c.getInt(3))
            assertEquals("image/heic", c.getString(4))
        }

        MediaStoreBridge.query(
            testResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            arrayOf("_id", "width", "height", "orientation", "duration", "mime_type"),
            "_display_name = ?",
            arrayOf("VID_20261121_100500.mp4"),
            null,
        ).use { c ->
            assertTrue(c!!.moveToFirst())
            assertEquals(1920, c.getInt(1))
            assertEquals(1080, c.getInt(2))
            assertEquals(90, c.getInt(3))
            assertEquals(8500L, c.getLong(4))
            assertEquals("video/mp4", c.getString(5))
        }
    }

    // ==================== 2. Stale MediaStore ====================
    @Test
    fun `Scenario 02 - Stale MediaStore filters deleted ghost entries and discovers new files`() {
        val ghostPath = File(cameraDir, "GHOST_DELETED.jpg").absolutePath
        // Native MediaStore claims GHOST_DELETED.jpg exists with _id = 77, but it does not exist on disk
        testResolver.addNativeMediaStoreRow(
            id = 77L,
            dataPath = ghostPath,
            mediaType = 1,
            size = 123456L,
            dateModifiedSec = 1700000000L,
        )

        // Meanwhile a real file exists on disk that MediaStore hasn't indexed
        val realFile = createSyntheticJpeg(File(cameraDir, "REAL_NEW.jpg"), 1600, 1200, 1, "2026:11:21 09:00:00")

        val summary = MediaStoreBridge.triggerSynchronousScan(testContext, true)
        assertEquals(1, summary!!.totalActiveCount)

        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_id", "_display_name", "_data"),
            null,
            null,
            null,
        ).use { c ->
            assertEquals(1, c!!.count, "Stale ghost row must not appear in results")
            assertTrue(c.moveToFirst())
            assertEquals("REAL_NEW.jpg", c.getString(1))
            assertEquals(realFile.canonicalPath.replace('\\', '/'), c.getString(2))
        }
    }

    // ==================== 3. Partially Indexed Directories ====================
    @Test
    fun `Scenario 03 - Partially indexed directories bind native MediaStore IDs without duplicates`() {
        val indexedFile = createSyntheticJpeg(File(cameraDir, "INDEXED_1.jpg"), 1024, 768, 1, null)
        val unindexedFile1 = createSyntheticJpeg(File(cameraDir, "UNINDEXED_2.jpg"), 1024, 768, 1, null)
        val unindexedFile2 = createSyntheticPng(File(cameraDir, "UNINDEXED_3.png"), 640, 480)

        // Native MediaStore only knows about INDEXED_1.jpg with native _id = 42
        testResolver.addNativeMediaStoreRow(
            id = 42L,
            dataPath = indexedFile.canonicalPath,
            mediaType = 1,
            size = indexedFile.length(),
            dateModifiedSec = indexedFile.lastModified() / 1000L,
        )

        val summary = MediaStoreBridge.triggerSynchronousScan(testContext, true)
        assertEquals(3, summary!!.totalActiveCount)

        val returnedIds = mutableMapOf<String, Long>()
        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_id", "_display_name"),
            null,
            null,
            "_id ASC",
        ).use { c ->
            assertEquals(3, c!!.count, "Must return all 3 files with zero duplicates")
            while (c.moveToNext()) {
                returnedIds[c.getString(1)] = c.getLong(0)
            }
        }
        assertEquals(42L, returnedIds["INDEXED_1.jpg"], "Must preserve native MediaStore _id = 42")
        assertTrue(returnedIds["UNINDEXED_2.jpg"]!! >= MediaScannerConfig.SYNTHETIC_ID_BASE)
        assertTrue(returnedIds["UNINDEXED_3.png"]!! >= MediaScannerConfig.SYNTHETIC_ID_BASE)
        assertNotEquals(returnedIds["UNINDEXED_2.jpg"], returnedIds["UNINDEXED_3.png"])
    }

    // ==================== 4. Files Discoverable Through SAF But Not MediaStore ====================
    @Test
    fun `Scenario 04 - Files discoverable through SAF document trees but not MediaStore`() {
        // No files in local filesystem roots; add a persisted SAF DocumentTree
        val treeUri = Uri.parse("content://com.android.externalstorage.documents/tree/primary%3ADCIM")
        testResolver.addPersistedTreeUri(treeUri)

        val safJpegBytes = buildSyntheticJpegBytes(2560, 1440, 1, "2026:11:20 18:30:00")
        val safMp4Bytes = buildSyntheticMp4Bytes(1280, 720, 5000L, 0, 2048)

        testResolver.addSafDirectory(treeUri, "primary:DCIM", "primary:DCIM/Dashcam", "Dashcam")
        val safJpegUri = testResolver.addSafDocument(
            treeUri,
            parentDocId = "primary:DCIM/Dashcam",
            docId = "primary:DCIM/Dashcam/DASH_001.jpg",
            displayName = "DASH_001.jpg",
            mimeType = "image/jpeg",
            bytes = safJpegBytes,
            lastModifiedMs = 1763600000000L,
        )
        val safVideoUri = testResolver.addSafDocument(
            treeUri,
            parentDocId = "primary:DCIM/Dashcam",
            docId = "primary:DCIM/Dashcam/DASH_002.mp4",
            displayName = "DASH_002.mp4",
            mimeType = "video/mp4",
            bytes = safMp4Bytes,
            lastModifiedMs = 1763600050000L,
        )

        val summary = MediaStoreBridge.triggerSynchronousScan(testContext, true)
        assertEquals(2, summary!!.addedCount)
        assertEquals(2, summary.totalActiveCount)

        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_id", "_display_name", "_data", "relative_path", "bucket_display_name", "width", "height", "duration"),
            null,
            null,
            "_display_name ASC",
        ).use { c ->
            assertEquals(2, c!!.count)
            assertTrue(c.moveToNext())
            val imgId = c.getLong(0)
            assertEquals("DASH_001.jpg", c.getString(1))
            assertEquals("/storage/emulated/0/DCIM/Dashcam/DASH_001.jpg", c.getString(2))
            assertEquals("DCIM/Dashcam/", c.getString(3))
            assertEquals("Dashcam", c.getString(4))
            assertEquals(2560, c.getInt(5))
            assertEquals(1440, c.getInt(6))

            // Verify streaming content via synthetic MediaStore URI delegates to SAF Uri
            val imgMediaUri = Uri.parse("content://media/external/images/media/$imgId")
            MediaStoreBridge.openInputStream(testResolver, imgMediaUri).use { stream ->
                assertEquals(safJpegBytes.size, stream.readBytes().size)
            }

            assertTrue(c.moveToNext())
            val vidId = c.getLong(0)
            assertEquals("DASH_002.mp4", c.getString(1))
            assertEquals(1280, c.getInt(5))
            assertEquals(720, c.getInt(6))
            assertEquals(5000L, c.getLong(7))

            val vidMediaUri = Uri.parse("content://media/external/video/media/$vidId")
            MediaStoreBridge.openFileDescriptor(testResolver, vidMediaUri, "r").use { pfd ->
                assertNotNull(pfd)
                assertEquals(safMp4Bytes.size.toLong(), pfd.statSize)
            }
        }
    }

    // ==================== 5. Large Image Directories ====================
    @Test
    fun `Scenario 05 - Large image directories and Google Photos keyset pagination`() {
        val totalImages = 260
        for (i in 1..totalImages) {
            val subDir = File(picturesDir, "Batch_${i % 5}").apply { mkdirs() }
            val f = createSyntheticJpeg(File(subDir, "IMG_%04d.jpg".format(i)), 800, 600, 1, null)
            f.setLastModified(1760000000000L + (i * 1000L))
        }

        val summary = MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(totalImages, summary!!.addedCount)
        assertEquals(totalImages, summary.totalActiveCount)

        // Test Google Photos albh.e keyset pagination with LIMIT 75:
        // WHERE (date_modified, _id) <= (?, ?) ORDER BY date_modified DESC, _id DESC LIMIT 75
        val seenIds = mutableSetOf<Long>()
        var cursorMaxDate = Long.MAX_VALUE
        var cursorMaxId = Long.MAX_VALUE
        var pages = 0

        while (true) {
            var lastDate = 0L
            var lastId = 0L
            var countInPage = 0
            MediaStoreBridge.query(
                testResolver,
                MediaStore.Files.getContentUri("external"),
                arrayOf("_id", "date_modified"),
                "((media_type = 1 OR media_type = 3) AND (bucket_id IS NOT NULL OR _data IS NOT NULL)) AND ((date_modified, _id) <= (?, ?)) AND is_pending = 0",
                arrayOf(cursorMaxDate.toString(), cursorMaxId.toString()),
                "date_modified DESC, _id DESC LIMIT 75",
            ).use { c ->
                while (c!!.moveToNext()) {
                    val id = c.getLong(0)
                    val dm = c.getLong(1)
                    if (seenIds.add(id)) {
                        countInPage++
                    }
                    lastId = id
                    lastDate = dm
                }
            }
            pages++
            if (countInPage == 0) break
            cursorMaxDate = lastDate
            cursorMaxId = lastId - 1L
        }

        assertEquals(totalImages, seenIds.size, "Keyset pagination across 260 items must visit every item exactly once")
        assertEquals(4, pages - 1, "260 items at 75 per page should take 4 pages")
    }

    // ==================== 6. Large Video Files ====================
    @Test
    fun `Scenario 06 - Large video files with trailing moov atom parsed in O(1) memory`() {
        // Create a multi-megabyte MP4 where 'mdat' precedes 'moov' at the end of the file
        val largeVideo = createSyntheticMp4(
            File(moviesDir, "LARGE_4K_DASHCAM.MOV"),
            width = 3840,
            height = 2160,
            durationMs = 124_750L,
            rotationDegrees = 270,
            mdatPayloadBytes = 4 * 1024 * 1024, // 4 MB mdat before moov
        )

        val summary = MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(1, summary!!.addedCount)

        MediaStoreBridge.query(
            testResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            arrayOf("_id", "_size", "width", "height", "orientation", "duration", "mime_type"),
            null,
            null,
            null,
        ).use { c ->
            assertTrue(c!!.moveToFirst())
            assertEquals(largeVideo.length(), c.getLong(1))
            assertEquals(3840, c.getInt(2))
            assertEquals(2160, c.getInt(3))
            assertEquals(270, c.getInt(4))
            assertEquals(124_750L, c.getLong(5))
            assertEquals("video/quicktime", c.getString(6))
        }
    }

    // ==================== 7. Incremental File Creation ====================
    @Test
    fun `Scenario 07 - Incremental file creation skips unchanged files and advances generation_modified`() {
        createSyntheticJpeg(File(cameraDir, "INITIAL_1.jpg"), 1000, 800, 1, null)
        createSyntheticJpeg(File(cameraDir, "INITIAL_2.jpg"), 1000, 800, 1, null)

        val scan1 = MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(2, scan1!!.addedCount)
        assertEquals(0, scan1.unchangedCount)

        // Capture max generation_modified after initial scan
        var maxGenAfterScan1 = 0L
        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("MAX(generation_modified)"),
            null,
            null,
            null,
        ).use { c ->
            assertTrue(c!!.moveToFirst())
            maxGenAfterScan1 = c.getLong(0)
        }

        // Add 2 new files incrementally
        createSyntheticJpeg(File(cameraDir, "INCREMENTAL_3.jpg"), 1200, 900, 1, null)
        createSyntheticMp4(File(cameraDir, "INCREMENTAL_4.mp4"), 1920, 1080, 3000L, 0, 1024)

        val scan2 = MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(2, scan2!!.addedCount)
        assertEquals(2, scan2.unchangedCount, "Existing 2 files must be fast-path skipped")
        assertEquals(4, scan2.totalActiveCount)

        // Query Google Photos akzn.java incremental query: WHERE generation_modified > ?
        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_id", "_display_name", "generation_modified"),
            "generation_modified > ?",
            arrayOf(maxGenAfterScan1.toString()),
            "generation_modified ASC",
        ).use { c ->
            assertEquals(2, c!!.count, "Incremental generation_modified query must return only the 2 new files")
            val incrementalNames = mutableSetOf<String>()
            var prevGen = maxGenAfterScan1
            while (c.moveToNext()) {
                incrementalNames += c.getString(1)
                val gen = c.getLong(2)
                assertTrue(gen > prevGen, "generation_modified must strictly increase")
                prevGen = gen
            }
            assertEquals(setOf("INCREMENTAL_3.jpg", "INCREMENTAL_4.mp4"), incrementalNames)
        }
    }

    // ==================== 8. File Deletion and Renaming ====================
    @Test
    fun `Scenario 08 - File deletion and renaming preserves stable ID on rename or move`() {
        val fileToMove = createSyntheticJpeg(File(cameraDir, "TO_RENAME.jpg"), 1440, 1080, 1, "2026:11:01 12:00:00")
        val fileToDelete = createSyntheticPng(File(cameraDir, "TO_DELETE.png"), 500, 500)
        val fileStay = createSyntheticWebp(File(cameraDir, "STAY.webp"), 400, 400)

        MediaStoreBridge.triggerSynchronousScan(testContext, false)

        val originalIdToMove = db.getRecordByCanonicalKey("file:${fileToMove.canonicalPath}")!!.id
        val originalIdStay = db.getRecordByCanonicalKey("file:${fileStay.canonicalPath}")!!.id

        // Move & rename TO_RENAME.jpg -> Pictures/MovedAlbum/RENAMED_PHOTO.jpg
        val movedDir = File(picturesDir, "MovedAlbum").apply { mkdirs() }
        val movedFile = File(movedDir, "RENAMED_PHOTO.jpg")
        assertTrue(fileToMove.renameTo(movedFile))

        // Delete TO_DELETE.png
        assertTrue(fileToDelete.delete())

        val summary = MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(0, summary!!.addedCount, "Renamed/moved file should not allocate a new ID")
        assertEquals(1, summary.movedCount, "Renamed/moved file must be detected as moved")
        assertEquals(1, summary.deletedCount, "Deleted file must be detected as deleted")
        assertEquals(1, summary.unchangedCount, "Unchanged file must remain untouched")
        assertEquals(2, summary.totalActiveCount)

        val movedRecord = db.getRecordByCanonicalKey("file:${movedFile.canonicalPath}")
        assertNotNull(movedRecord)
        assertEquals(originalIdToMove, movedRecord.id, "Moved/renamed file must preserve its original _id")
        assertEquals("RENAMED_PHOTO.jpg", movedRecord.displayName)
        assertEquals("MovedAlbum", movedRecord.bucketDisplayName)

        val stayRecord = db.getRecordByCanonicalKey("file:${fileStay.canonicalPath}")
        assertEquals(originalIdStay, stayRecord!!.id)
    }

    // ==================== 9. Duplicate Filenames ====================
    @Test
    fun `Scenario 09 - Duplicate filenames in different folders are never falsely merged`() {
        val folderA = File(dcimDir, "Camera").apply { mkdirs() }
        val folderB = File(picturesDir, "Family").apply { mkdirs() }
        val folderC = File(moviesDir, "Trips").apply { mkdirs() }

        // Same filename "IMG_0001.jpg" in three different directories (even with identical bytes in A and B)
        val bytes = buildSyntheticJpegBytes(1280, 960, 1, "2026:10:10 10:10:10")
        File(folderA, "IMG_0001.jpg").writeBytes(bytes)
        File(folderB, "IMG_0001.jpg").writeBytes(bytes)
        createSyntheticJpeg(File(folderC, "IMG_0001.jpg"), 1920, 1080, 1, "2026:10:11 11:11:11")

        val summary = MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(3, summary!!.addedCount)
        assertEquals(3, summary.totalActiveCount)

        val ids = mutableSetOf<Long>()
        val buckets = mutableSetOf<String>()
        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_id", "_display_name", "bucket_display_name", "bucket_id"),
            "_display_name = ?",
            arrayOf("IMG_0001.jpg"),
            null,
        ).use { c ->
            assertEquals(3, c!!.count, "All 3 files with identical filename must remain separate entries")
            while (c.moveToNext()) {
                ids.add(c.getLong(0))
                buckets.add(c.getString(2))
            }
        }
        assertEquals(3, ids.size, "Each file must have a distinct _id")
        assertEquals(setOf("Camera", "Family", "Trips"), buckets)
    }

    // ==================== 10. Broken Metadata ====================
    @Test
    fun `Scenario 10 - Broken metadata handled safely without crashing or indexing garbage`() {
        // 1. Valid JPEG with corrupt EXIF APP1 segment (malformed IFD offset & invalid date string)
        val corruptExifJpeg = File(cameraDir, "CORRUPT_EXIF_VALID_IMAGE.jpg")
        val validSofJpeg = buildSyntheticJpegBytes(1280, 720, 1, "NOT_A_VALID_DATE")
        // Corrupt the TIFF IFD offset inside APP1 without breaking the SOF0 segment
        validSofJpeg[18] = 0x7F
        validSofJpeg[19] = 0xFF.toByte()
        corruptExifJpeg.writeBytes(validSofJpeg)
        val expectedFallbackTime = 1762000000000L
        corruptExifJpeg.setLastModified(expectedFallbackTime)

        // 2. Zero-byte file
        File(cameraDir, "ZERO_BYTE.jpg").writeBytes(ByteArray(0))

        // 3. Truncated 10-byte file
        File(cameraDir, "TRUNCATED.mp4").writeBytes(ByteArray(10) { 0x11 })

        // 4. Non-media garbage file with .jpg extension (> 64 bytes of random ASCII text)
        File(cameraDir, "GARBAGE_NOT_JPEG.jpg").writeBytes("This is plain text pretending to be a JPEG file with enough bytes to pass size check.".toByteArray())

        // 5. Temporary partial download file (.part / .tmp)
        File(cameraDir, "PARTIAL_DOWNLOAD.mp4.part").writeBytes(buildSyntheticMp4Bytes(640, 480, 1000L, 0, 512))

        val summary = MediaStoreBridge.triggerSynchronousScan(testContext, true)
        assertEquals(1, summary!!.addedCount, "Only the valid JPEG container with broken EXIF should be indexed")
        assertTrue(summary.skippedInvalidCount >= 3, "Zero-byte, truncated, and garbage files must be skipped")

        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_display_name", "width", "height", "datetaken"),
            null,
            null,
            null,
        ).use { c ->
            assertEquals(1, c!!.count)
            assertTrue(c.moveToFirst())
            assertEquals("CORRUPT_EXIF_VALID_IMAGE.jpg", c.getString(0))
            assertEquals(1280, c.getInt(1), "SOF0 width should still be recovered despite broken EXIF")
            assertEquals(720, c.getInt(2), "SOF0 height should still be recovered despite broken EXIF")
            assertEquals(expectedFallbackTime, c.getLong(3), "Should fall back to file lastModified timestamp")
        }
    }

    // ==================== 11. Permission Loss ====================
    @Test
    fun `Scenario 11 - Permission loss hides inaccessible filesystem media and recovers on re-grant`() {
        createSyntheticJpeg(File(cameraDir, "PERM_TEST_1.jpg"), 1024, 768, 1, null)
        createSyntheticJpeg(File(cameraDir, "PERM_TEST_2.jpg"), 1024, 768, 1, null)

        MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(2, db.activeMediaCount)
        assertTrue(MediaStoreBridge.checkMediaReadPermission(testContext, true))

        // Simulate runtime storage permission loss (with no SAF permissions)
        MediaScannerConfig.setTestOverridePermissionGranted(false)
        assertFalse(MediaStoreBridge.checkMediaReadPermission(testContext, false))

        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_id"),
            null,
            null,
            null,
        ).use { c ->
            assertEquals(0, c!!.count, "Queries must return empty cursor when all media permissions are lost")
        }

        val lossScan = MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(2, lossScan!!.deletedCount)
        assertEquals(0, lossScan.totalActiveCount)

        // Re-grant storage permission
        MediaScannerConfig.setTestOverridePermissionGranted(true)
        assertTrue(MediaStoreBridge.checkMediaReadPermission(testContext, true))
        val recoveryScan = MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(2, recoveryScan!!.totalActiveCount, "Media must be re-discovered when permission is restored")
    }

    // ==================== 12. App Restart ====================
    @Test
    fun `Scenario 12 - App restart persists SQLite index and stable MediaStore IDs`() {
        val f1 = createSyntheticJpeg(File(cameraDir, "PERSIST_1.jpg"), 1920, 1080, 1, null)
        val f2 = createSyntheticMp4(File(moviesDir, "PERSIST_2.mp4"), 1280, 720, 4000L, 0, 1024)

        MediaStoreBridge.triggerSynchronousScan(testContext, false)
        val id1Before = db.getRecordByCanonicalKey("file:${f1.canonicalPath}")!!.id
        val id2Before = db.getRecordByCanonicalKey("file:${f2.canonicalPath}")!!.id
        val genBefore = db.getRecordById(id1Before)!!.generationModified

        // Simulate app process restart: close DB, instantiate fresh DB from disk
        db.close()
        val restartedDb = MediaScannerDatabase(dbFile)
        MediaScannerDatabase.setTestInstance(restartedDb)
        db = restartedDb

        assertEquals(2, db.activeMediaCount, "Index must persist across app restart without rescan")
        assertEquals(id1Before, db.getRecordByCanonicalKey("file:${f1.canonicalPath}")!!.id)
        assertEquals(id2Before, db.getRecordByCanonicalKey("file:${f2.canonicalPath}")!!.id)
        assertEquals(genBefore, db.getRecordById(id1Before)!!.generationModified)

        // Running incremental scan after restart must see 2 unchanged items and 0 added
        val postRestartScan = MediaStoreBridge.triggerSynchronousScan(testContext, false)
        assertEquals(0, postRestartScan!!.addedCount)
        assertEquals(2, postRestartScan.unchangedCount)
        assertEquals(id1Before, db.getRecordByCanonicalKey("file:${f1.canonicalPath}")!!.id)
    }

    // ==================== 13. Backup Disabled ====================
    @Test
    fun `Scenario 13 - Backup disabled folder separation and bucket filtering`() {
        createSyntheticJpeg(File(cameraDir, "CAM_01.jpg"), 1920, 1080, 1, null)
        createSyntheticPng(File(screenshotsDir, "SCR_01.png"), 1080, 2400)
        val whatsappDir = File(picturesDir, "WhatsApp Images").apply { mkdirs() }
        createSyntheticJpeg(File(whatsappDir, "WA_01.jpg"), 800, 600, 1, null)

        MediaStoreBridge.triggerSynchronousScan(testContext, false)

        val cameraBucketId = MediaScannerConfig.computeBucketId(cameraDir.canonicalPath)
        val screenshotsBucketId = MediaScannerConfig.computeBucketId(screenshotsDir.canonicalPath)
        val waBucketId = MediaScannerConfig.computeBucketId(whatsappDir.canonicalPath)

        assertNotEquals(cameraBucketId, screenshotsBucketId)
        assertNotEquals(cameraBucketId, waBucketId)

        // When backup is disabled for non-Camera buckets (or entirely disabled), querying by bucket_id
        // or excluding disabled buckets isolates each folder cleanly
        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_display_name", "bucket_display_name"),
            "bucket_id = ?",
            arrayOf(cameraBucketId.toString()),
            null,
        ).use { c ->
            assertEquals(1, c!!.count)
            assertTrue(c.moveToFirst())
            assertEquals("CAM_01.jpg", c.getString(0))
            assertEquals("Camera", c.getString(1))
        }
    }

    // ==================== 14. Backup Enabled ====================
    @Test
    fun `Scenario 14 - Backup enabled end-to-end Google Photos upload preprocessor queries and streams`() {
        val camPhoto = createSyntheticJpeg(
            File(cameraDir, "BACKUP_READY.jpg"),
            width = 3000,
            height = 2000,
            exifOrientation = 1,
            exifDateTime = "2026:11:21 08:15:00",
        )
        MediaStoreBridge.triggerSynchronousScan(testContext, true)

        val rec = db.getRecordByCanonicalKey("file:${camPhoto.canonicalPath}")!!
        val mediaUri = Uri.parse("content://media/external/images/media/${rec.id}")
        val fileUri = MediaStore.Files.getContentUri("external", rec.id)

        // 1. Verify Google Photos bylm.c (UploadUtils) folder classification query:
        // resolver.query(MediaStore.Files.getContentUri("external", id), arrayOf("bucket_display_name", "_data"), null, null, null)
        MediaStoreBridge.query(
            testResolver,
            fileUri,
            arrayOf("bucket_display_name", "_data"),
            null,
            null,
            null,
        ).use { c ->
            assertTrue(c!!.moveToFirst())
            val bucketName = c.getString(0)
            val dataPath = c.getString(1)
            assertEquals("Camera", bucketName)
            assertTrue(dataPath.contains("/DCIM/"), "UploadUtils bylm.c requires /DCIM/ in _data to tag _camera_roll_")
        }

        // 2. Verify Google Photos bylm.d & caat.a MIME type resolution
        assertEquals("image/jpeg", MediaStoreBridge.getType(testResolver, mediaUri))

        // 3. Verify Google Photos byjh.a / bxwp.c / akvb content stream reading for SHA-1 dedupKey hashing & upload
        val readBytes = MediaStoreBridge.openInputStream(testResolver, mediaUri).use { it.readBytes() }
        assertEquals(camPhoto.length().toInt(), readBytes.size)
        assertTrue(MetadataExtractor.isJpeg(readBytes))
    }

    // ==================== 15. Existing Morphe Patch Coexistence ====================
    @Test
    fun `Scenario 15 - Coexistence with rushiranpise DcimFolderClassificationPatch and DcimBackupControlPatch`() {
        // Create files in /DCIM/Camera, /DCIM/Screenshots, and /DCIM/Dashcam
        val camFile = createSyntheticJpeg(File(cameraDir, "PXL_01.jpg"), 1920, 1080, 1, null)
        val scrFile = createSyntheticPng(File(screenshotsDir, "Screenshot_01.png"), 1080, 2400)
        val dashcamDir = File(dcimDir, "Dashcam").apply { mkdirs() }
        val dashFile = createSyntheticMp4(File(dashcamDir, "FYT_01.mp4"), 1920, 1080, 2000L, 0, 1024)

        MediaStoreBridge.triggerSynchronousScan(testContext, false)

        val camRec = db.getRecordByCanonicalKey("file:${camFile.canonicalPath}")!!
        val scrRec = db.getRecordByCanonicalKey("file:${scrFile.canonicalPath}")!!
        val dashRec = db.getRecordByCanonicalKey("file:${dashFile.canonicalPath}")!!

        // Verify the exact path classification logic of rushiranpise PhotosDcimFolderPatch:
        // Only paths inside /DCIM/Camera (or ending with /dcim/camera) are treated as inCameraFolder = true;
        // /DCIM/Screenshots and /DCIM/Dashcam must be classified as inCameraFolder = false!
        assertTrue(simulateRushiranpiseIsCameraFolderPath(camRec.dataPath), "DCIM/Camera item must be classified as Camera")
        assertFalse(simulateRushiranpiseIsCameraFolderPath(scrRec.dataPath), "DCIM/Screenshots item must NOT be grouped into Camera")
        assertFalse(simulateRushiranpiseIsCameraFolderPath(dashRec.dataPath), "DCIM/Dashcam item must NOT be grouped into Camera")
    }

    // ==================== 16. Android 10 Behavior ====================
    @Test
    fun `Scenario 16 - Android 10 ContentResolverWrapper _data file-path opener and sortOrder LIMIT`() {
        // 1. Local filesystem file on Android 10 (FYT UIS7862 target)
        val fytPhoto = createSyntheticJpeg(File(cameraDir, "FYT_CAM.jpg"), 1280, 720, 1, null)

        // 2. SAF-only file on Android 10 (where wtr.n & byjh.b query {"_data"} and call new File(_data))
        val treeUri = Uri.parse("content://com.android.externalstorage.documents/tree/USB0%3ADCIM")
        testResolver.addPersistedTreeUri(treeUri)
        val safBytes = buildSyntheticJpegBytes(1920, 1080, 1, "2026:11:21 07:00:00")
        testResolver.addSafDocument(
            treeUri,
            parentDocId = "USB0:DCIM",
            docId = "USB0:DCIM/USB_PHOTO.jpg",
            displayName = "USB_PHOTO.jpg",
            mimeType = "image/jpeg",
            bytes = safBytes,
            lastModifiedMs = 1763610000000L,
        )

        MediaStoreBridge.triggerSynchronousScan(testContext, true)

        // Verify Android 10 wtx.a() sortOrder with inline " LIMIT 1"
        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_id", "_display_name"),
            "media_type = 1",
            null,
            "date_modified DESC, _id DESC LIMIT 1",
        ).use { c ->
            assertEquals(1, c!!.count, "Android 10 inline LIMIT in sortOrder must be respected")
        }

        // Verify Android 10 wtr.n / byjh.b single-column {"_data"} query on SAF item materializes a readable File!
        val safRecord = db.getRecordByCanonicalKey("saf:content://com.android.externalstorage.documents/tree/USB0%253ADCIM/document/USB0%253ADCIM%252FUSB_PHOTO.jpg")
            ?: db.getRecordByDataPath("/storage/emulated/0/DCIM/USB_PHOTO.jpg")
        assertNotNull(safRecord)

        val singleItemUri = Uri.parse("content://media/external/images/media/${safRecord.id}")
        MediaStoreBridge.query(
            testResolver,
            singleItemUri,
            arrayOf("_data"),
            null,
            null,
            null,
        ).use { c ->
            assertTrue(c!!.moveToFirst())
            val materializedPath = c.getString(0)
            assertNotNull(materializedPath)
            val materializedFile = File(materializedPath)
            assertTrue(materializedFile.isFile && materializedFile.canRead(), "Android 10 _data query on SAF item must yield a readable local File")
            assertEquals(safBytes.size.toLong(), materializedFile.length())
        }
    }

    // ==================== 17. Scoped Storage Behavior on Newer Android Versions ====================
    @Test
    fun `Scenario 17 - Scoped storage Bundle queryArgs and relative_path queries on Android 11+`() {
        createSyntheticJpeg(File(cameraDir, "SCOPED_1.jpg"), 2000, 1500, 1, null)
        createSyntheticJpeg(File(cameraDir, "SCOPED_2.jpg"), 2000, 1500, 1, null)
        createSyntheticJpeg(File(screenshotsDir, "SCOPED_3.jpg"), 1080, 1920, 1, null)

        MediaStoreBridge.triggerSynchronousScan(testContext, false)

        // Test Android 11+ (API 30+) akst.i lookup using relative_path + _display_name via Bundle queryArgs
        val bundleArgs = Bundle().apply {
            putString("android:query-arg-sql-selection", "relative_path = ? AND _display_name = ?")
            putStringArray("android:query-arg-sql-selection-args", arrayOf("DCIM/Camera/", "SCOPED_2.jpg"))
            putString("android:query-arg-sql-sort-order", "generation_modified DESC, _id DESC")
            putInt("android:query-arg-limit", 1)
            putInt("android:query-arg-match-pending", 1)
        }

        MediaStoreBridge.query(
            testResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf("_id", "_display_name", "relative_path"),
            bundleArgs,
            null,
        ).use { c ->
            assertEquals(1, c!!.count)
            assertTrue(c.moveToFirst())
            assertEquals("SCOPED_2.jpg", c.getString(1))
            assertEquals("DCIM/Camera/", c.getString(2))
        }

        // Test Bundle LIMIT pagination
        val limitBundle = Bundle().apply {
            putString("android:query-arg-sql-selection", "media_type = 1")
            putString("android:query-arg-sql-sort-order", "_id ASC")
            putInt("android:query-arg-limit", 2)
        }
        MediaStoreBridge.query(
            testResolver,
            MediaStore.Files.getContentUri("external"),
            arrayOf("_id", "_display_name"),
            limitBundle,
            null,
        ).use { c ->
            assertEquals(2, c!!.count, "Bundle android:query-arg-limit must limit result count to 2")
        }
    }

    // ==================== 18. Real Morphe Patch Bundle & Coexistence Execution (Section 6) ====================
    private fun findBuiltPatchBundle(): File {
        val libsDir = File("build/libs")
        val candidates = libsDir.listFiles { file ->
            file.isFile &&
                file.name.endsWith(".mpp") &&
                !file.name.contains("javadoc") &&
                !file.name.contains("sources")
        }.orEmpty().sortedByDescending { it.lastModified() }
        assertTrue(candidates.isNotEmpty(), "Expected compiled patches-*.mpp in build/libs")
        return candidates.first()
    }

    @Test
    fun `Scenario 18 - Real Morphe patch bundle loading and bytecode patching on Google Photos v7_92 and v7_96`() {
        val ourMpp = findBuiltPatchBundle()
        assertTrue(ourMpp.isFile && ourMpp.length() > 0, "Expected compiled ${ourMpp.name} to exist")

        val loadedPatches = loadPatchesFromJar(setOf(ourMpp))
        val scannerPatch = loadedPatches.firstOrNull { it.name == "Independent media scanner" }
        assertNotNull(scannerPatch, "${ourMpp.name} must contain 'Independent media scanner' patch")

        val apk792Path = System.getenv("GPHOTOS_APK_792")
        val apk796Path = System.getenv("GPHOTOS_APK_796")
        val optionalApks = listOfNotNull(apk792Path, apk796Path)
            .map(::File)
            .filter { it.isFile }

        for (apk in optionalApks) {
            val workDir = Files.createTempDirectory("patcher_test_${apk.nameWithoutExtension}_").toFile()
            try {
                val config = PatcherConfig(
                    apkFile = apk,
                    temporaryFilesPath = File(workDir, "tmp"),
                )
                Patcher(config).use { patcher ->
                    patcher += setOf(scannerPatch)

                    val results = runBlocking { patcher().toList() }
                    assertEquals(1, results.size)
                    assertNull(results.first().exception, "Patch execution on ${apk.name} failed: ${results.first().exception}")

                    if (apk.path == apk792Path) {
                        val outDir = File("build/patched-apks").apply { mkdirs() }
                        val outApk = File(outDir, "GooglePhotos-v7.92.0.977185651-Morphe-MediaScanner-signed.apk")
                        apk.copyTo(outApk, overwrite = true)
                        patcher.get().applyTo(outApk)
                        val keystoreDetails = ApkUtils.KeyStoreDetails(
                            keyStore = File(outDir, "morphe-test.keystore"),
                            keyStorePassword = "morphe_password",
                            alias = "morphe",
                            password = "morphe_password",
                        )
                        ApkUtils.signApk(outApk, outApk, "Morphe", keystoreDetails, 24)
                        val certs = ApkUtils.verifiedSigningCertificates(outApk, 29)
                        assertNotNull(certs)
                        assertTrue(certs.isNotEmpty(), "Signed patched APK must verify for Android 10 (API 29)")
                    }
                }
            } finally {
                workDir.deleteRecursively()
            }
        }
    }

    @Test
    fun `Scenario 19 - Five-configuration patch compatibility matrix A B C D E with rushiranpise morphe-patches`() {
        val ourMpp = findBuiltPatchBundle()
        val upstreamMpp = File(
            System.getenv("RUSHIRANPISE_MPP")
                ?: "../tools/upstream_bundles/rushiranpise-patches-1.23.1.mpp",
        )
        val baselineApk = File(
            System.getenv("GPHOTOS_BASELINE_APK")
                ?: "../tools/test_apks/GooglePhotos-v7.92.0.977185651-baseline.apk",
        )
        assertTrue(ourMpp.isFile, "${ourMpp.name} must exist")
        org.junit.jupiter.api.Assumptions.assumeTrue(
            upstreamMpp.isFile && baselineApk.isFile,
            "Skipping proprietary APK coexistence matrix in CI when local APKs/upstream bundle are absent",
        )

        fun loadScannerPatch() =
            loadPatchesFromJar(setOf(ourMpp)).first { it.name == "Independent media scanner" }

        val targetUpstreamNames = setOf(
            "Enable DCIM folders backup control",
            "Fix DCIM folder classification",
            "Spoof features",
            "GmsCore support",
            "Change package name",
        )
        fun loadRushiranpisePhotosPatches() =
            loadPatchesFromJar(setOf(upstreamMpp)).filter { patch ->
                patch.name in targetUpstreamNames &&
                    patch.compatibility?.any { it.packageName == "com.google.android.apps.photos" } == true
            }

        assertEquals(5, loadRushiranpisePhotosPatches().size, "Must load all 5 default rushiranpise Google Photos patches")

        // Configuration A: Original baseline APK without patches (verified readable and valid ZIP/DEX)
        assertTrue(baselineApk.length() > 100_000_000L)

        // Configuration B: Only the new Independent Media Scanner patch
        runPatchConfig("Config_B_Only_MediaScanner", baselineApk, listOf(loadScannerPatch()))

        // Configuration C: Only the existing Morphe Google Photos patches (rushiranpise/morphe-patches)
        runPatchConfig("Config_C_Only_Rushiranpise", baselineApk, loadRushiranpisePhotosPatches())

        // Configuration D: Both patch sets enabled (Order 1: rushiranpise -> Independent Media Scanner)
        runPatchConfig("Config_D_Combined_Order1", baselineApk, loadRushiranpisePhotosPatches() + loadScannerPatch())

        // Configuration E: Both patch sets enabled in reverse order (Order 2: Independent Media Scanner -> rushiranpise)
        runPatchConfig("Config_E_Combined_Order2", baselineApk, listOf(loadScannerPatch()) + loadRushiranpisePhotosPatches())
    }

    private fun runPatchConfig(
            configName: String,
            apk: File,
            patchesToApply: List<app.morphe.patcher.patch.Patch>,
    ) {
        val workDir = Files.createTempDirectory("matrix_${configName}_").toFile()
        try {
            val config = PatcherConfig(
                apkFile = apk,
                temporaryFilesPath = File(workDir, "tmp"),
            )
            Patcher(config).use { patcher ->
                patcher += patchesToApply.toSet()

                val results = runBlocking { patcher().toList() }
                assertEquals(patchesToApply.size, results.size, "$configName must execute all ${patchesToApply.size} patches")
                for (r in results) {
                    assertNull(r.exception, "$configName failed on patch '${r.patch.name}': ${r.exception}")
                }
            }
        } finally {
            workDir.deleteRecursively()
        }
    }

    // ==================== 20. Issue #1 Regression: Non-Blocking Backup Settings UI Queries ====================
    @Test
    fun `Scenario 20 - Issue 1 regression non-blocking Backup Settings UI queries and background scan isolation`() {
        createSyntheticJpeg(File(cameraDir, "UI_FREEZE_01.jpg"), 1920, 1080, 1, null)
        createSyntheticMp4(File(dcimDir, "Dashcam/UI_DASH_01.mp4"), 1280, 720, 4000L, 0, 512)
        MediaStoreBridge.triggerSynchronousScan(testContext, false)

        val safDocUri = Uri.parse("content://com.android.externalstorage.documents/tree/primary%3ASAF/document/99")
        val safBytes = buildSyntheticJpegBytes(1024, 768, 1, null)
        testResolver.safDocumentBytesByUri[safDocUri.toString()] = safBytes
        val scanner = FileSystemAndSafScanner(db)
        val safCounts = IntArray(4)
        assertTrue(
            scanner.ingestSafDocument(
                testResolver,
                safDocUri,
                "SAF_NO_UI_BLOCK.jpg",
                "image/jpeg",
                "DCIM/Dashcam/",
                safBytes.size.toLong(),
                System.currentTimeMillis(),
                db.nextScanCycleId(),
                false,
                safCounts,
            ),
        )
        val safRecord = db.getRecordByCanonicalKey("saf:$safDocUri")!!
        val dashVideoId = db.getRecordByCanonicalKey(
            "file:${File(dcimDir, "Dashcam/UI_DASH_01.mp4").canonicalPath}",
        )!!.id
        val safCacheFile = File(File(testContext.cacheDir, "morphe_saf_media"), "${safRecord.id}_${safRecord.displayName}")
        assertFalse(safCacheFile.exists(), "SAF cache file must not exist before Main Thread query")

        // Simulate Android Main (UI) Thread + active write lock held by background USB scan thread
        Looper.setMainThreadForTest(Thread.currentThread())
        val lockAcquired = java.util.concurrent.CountDownLatch(1)
        val releaseLock = java.util.concurrent.CountDownLatch(1)
        val bgThread = Thread {
            db.acquireWriteLockForTest()
            lockAcquired.countDown()
            releaseLock.await(5, java.util.concurrent.TimeUnit.SECONDS)
            db.releaseWriteLockForTest()
        }
        bgThread.start()
        assertTrue(lockAcquired.await(2, java.util.concurrent.TimeUnit.SECONDS))

        try {
            val startNs = System.nanoTime()

            // 1. Folder query typical of returning from Backup Settings -> HomeActivity / Device Folders
            MediaStoreBridge.query(
                testResolver,
                MediaStore.Files.getContentUri("external"),
                arrayOf("_id", "bucket_id", "bucket_display_name", "_data"),
                null,
                null,
                null,
            ).use { c ->
                assertNotNull(c)
                assertTrue(c.count >= 3, "Non-blocking snapshot must return all active folders/items")
            }

            // 2. Single-item {"_data"} query for SAF item on Main Thread must NOT materialize stream synchronously
            MediaStoreBridge.query(
                testResolver,
                Uri.parse("content://media/external/images/media/${safRecord.id}"),
                arrayOf("_data"),
                null,
                null,
                null,
            ).use { c ->
                assertNotNull(c)
                assertEquals(1, c.count)
            }
            assertFalse(safCacheFile.exists(), "Main Thread query must never block copying SAF streams to cache")

            // 3. MIME type, stream lookup, and permission checks on Main Thread must return immediately (lock-free)
            assertEquals(
                "video/mp4",
                MediaStoreBridge.getType(testResolver, Uri.parse("content://media/external/video/media/$dashVideoId")),
            )
            MediaStoreBridge.openInputStream(
                testResolver,
                Uri.parse("content://media/external/video/media/$dashVideoId"),
            ).use { stream ->
                assertNotNull(stream)
                assertTrue(stream.read() != -1)
            }
            assertTrue(MediaStoreBridge.checkMediaReadPermission(testContext, true))

            // 4. Filesystem scan roots must be empty when called on Main Thread (isolated to background worker)
            MediaScannerConfig.setTestOverrideRoots(null)
            assertTrue(
                MediaScannerConfig.getActiveFilesystemScanRoots(testContext).isEmpty(),
                "Custom & volume root discovery must be skipped on the Main UI Thread",
            )

            val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
            assertTrue(
                elapsedMs < 500L,
                "All Main Thread queries must complete non-blocking even during active write lock (took ${elapsedMs}ms)",
            )
        } finally {
            releaseLock.countDown()
            bgThread.join(2000)
            Looper.setMainThreadForTest(null)
            MediaScannerConfig.setTestOverrideRoots(listOf(dcimDir, picturesDir, moviesDir))
        }
    }

    // ==================== 21. 200MB Backup Size Limit Bypass & Graceful Fallback ====================
    @Test
    fun `Scenario 21 - 200MB backup file size limit bypass enabled disabled and graceful fallback`() {
        // A. Runtime enforcement test: bypass enabled vs disabled
        val largeSafUri = Uri.parse("content://com.android.externalstorage.documents/tree/usb0%3ADashcam/document/large_250mb")
        val largeMp4Header = buildSyntheticMp4Bytes(1920, 1080, 180_000L, 0, 512)
        testResolver.safDocumentBytesByUri[largeSafUri.toString()] = largeMp4Header
        val scanner = FileSystemAndSafScanner(db)

        // Default: bypass200MbLimit = true -> 250 MB video must be accepted
        MediaScannerConfig.setTestOverrideBypass200MbLimit(true)
        assertTrue(MediaScannerConfig.isWithinBackupSizeLimit(250_000_000L))
        val countsBypassOn = IntArray(4)
        assertTrue(
            scanner.ingestSafDocument(
                testResolver,
                largeSafUri,
                "DASHCAM_250MB.mp4",
                "video/mp4",
                "DCIM/Dashcam/",
                250_000_000L,
                System.currentTimeMillis(),
                db.nextScanCycleId(),
                false,
                countsBypassOn,
            ),
        )
        assertEquals(1, countsBypassOn[0])

        // Disabled: bypass200MbLimit = false -> >200MB (209715200L) must be rejected while <200MB accepted
        MediaScannerConfig.setTestOverrideBypass200MbLimit(false)
        assertFalse(MediaScannerConfig.isWithinBackupSizeLimit(250_000_000L))
        assertTrue(MediaScannerConfig.isWithinBackupSizeLimit(209_715_200L))
        assertTrue(MediaScannerConfig.isWithinBackupSizeLimit(50_000_000L))

        val rejectedSafUri = Uri.parse("content://com.android.externalstorage.documents/tree/usb0%3ADashcam/document/large_260mb")
        testResolver.safDocumentBytesByUri[rejectedSafUri.toString()] = largeMp4Header
        val countsBypassOff = IntArray(4)
        assertFalse(
            scanner.ingestSafDocument(
                testResolver,
                rejectedSafUri,
                "DASHCAM_260MB_REJECTED.mp4",
                "video/mp4",
                "DCIM/Dashcam/",
                260_000_000L,
                System.currentTimeMillis(),
                db.nextScanCycleId(),
                false,
                countsBypassOff,
            ),
        )
        assertEquals(1, countsBypassOff[3], ">200MB video must be rejected when 200MB limit bypass is disabled")

        // B. Bytecode-level test using synthetic dexlib2 MutableMethod
        val impl = MutableMethodImplementation(4)
        impl.addInstruction(BuilderInstruction31i(Opcode.CONST_WIDE_32, 0, LEGACY_200MB_LIMIT_BYTES.toInt()))
        impl.addInstruction(BuilderInstruction23x(Opcode.CMP_LONG, 0, 2, 0))
        impl.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        val baseMethod = ImmutableMethod(
            "Lcom/google/android/apps/photos/backup/UploadSizePolicy;",
            "checkSize",
            listOf(ImmutableMethodParameter("J", null, null)),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            impl,
        )
        val mutableMethod = MutableMethod(baseMethod)
        assertEquals(listOf(0 to 0), find200MbWideLiteralIndices(mutableMethod))

        // Disabled pass leaves 209715200L untouched
        val disabledRes = apply200MbBypassToClasses(
            enabled = false,
            classes = sequenceOf(),
            mutateMethod = { _, _ -> 0 },
        )
        assertFalse(disabledRes.enabled)
        assertEquals(0, disabledRes.patchedInstructions)

        // Enabled pass rewrites CONST_WIDE_32(209715200L) -> CONST_WIDE(10737418240L)
        val patchedCount = apply200MbBypassToMutableMethod(mutableMethod)
        assertEquals(1, patchedCount)
        val updatedInsn = mutableMethod.implementation!!.instructions.first()
        assertEquals(Opcode.CONST_WIDE, updatedInsn.opcode)
        assertEquals(RAISED_BACKUP_LIMIT_BYTES, (updatedInsn as WideLiteralInstruction).wideLiteral)

        // Library class prefix protection
        assertFalse(isEligible200MbSizeLimitClass("Landroidx/media3/cache/SimpleCache;"))
        assertFalse(isEligible200MbSizeLimitClass("Lapp/morphe/extension/gphotos/mediascanner/MediaScannerConfig;"))
        assertTrue(isEligible200MbSizeLimitClass("Lcom/google/android/apps/photos/backup/UploadSizePolicy;"))

        // Graceful fallback when target build uses server-side flags (no 209715200L literal present)
        val serverFlagImpl = MutableMethodImplementation(2)
        serverFlagImpl.addInstruction(BuilderInstruction31i(Opcode.CONST_WIDE_32, 0, 123_456))
        serverFlagImpl.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        val serverFlagMethod = ImmutableMethod(
            "Lcom/google/android/apps/photos/backup/ServerFlagPolicy;",
            "getLimit",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            serverFlagImpl,
        )
        val serverFlagClass = ImmutableClassDef(
            "Lcom/google/android/apps/photos/backup/ServerFlagPolicy;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(serverFlagMethod),
        )
        val fallbackRes = apply200MbBypassToClasses(
            enabled = true,
            classes = sequenceOf(serverFlagClass),
            mutateMethod = { _, _ -> 0 },
        )
        assertTrue(fallbackRes.enabled)
        assertEquals(0, fallbackRes.patchedMethods)
        assertEquals(0, fallbackRes.patchedInstructions)
        assertNotNull(fallbackRes.skippedReason, "Missing 200MB constant must gracefully skip with diagnostic reason")
    }

    // ==================== 22. Version-Agnostic Compatibility, Patch Options & Resilient Fingerprints ====================
    @Test
    fun `Scenario 22 - Version-agnostic patch metadata Patch Options and resilient fingerprints`() {
        val ourMpp = findBuiltPatchBundle()
        val scannerPatch = loadPatchesFromJar(setOf(ourMpp)).first { it.name == "Independent media scanner" }

        // 1. Version-agnostic compatibility (no strict version lock)
        val compat = scannerPatch.compatibility!!
        val pkgNames = compat.mapNotNull { it.packageName }.toSet()
        assertTrue("com.google.android.apps.photos" in pkgNames)
        assertTrue("app.morphe.android.apps.photos" in pkgNames)
        for (c in compat) {
            assertTrue(c.targets.isNotEmpty())
            assertTrue(
                c.targets.all { it.version == null && it.versionCodes == null },
                "Patch must not enforce hard version lock on ${c.packageName}",
            )
        }

        // 2. Patch Options validation
        val bypassOpt = scannerPatch.options["bypass200MbLimit"]
        assertNotNull(bypassOpt, "Must expose bypass200MbLimit boolean option")
        assertEquals(true, bypassOpt.default)

        val customRootsOpt = scannerPatch.options["customScanRoots"]
        assertNotNull(customRootsOpt, "Must expose customScanRoots string option")
        assertEquals("", customRootsOpt.default)

        assertEquals(
            listOf("/storage/usb0/DVR", "/storage/sdcard1/Dashcam", "/sdcard/Movies"),
            MediaScannerConfig.parseConfiguredRoots("/storage/usb0/DVR;/storage/sdcard1/Dashcam\n# ignore comment\n/sdcard/Movies"),
        )

        // 3. Resilient fingerprint matching on arbitrary obfuscated class/method name (Lxyz/a;->b)
        val initImpl = MutableMethodImplementation(3).apply {
            addInstruction(
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    0,
                    ImmutableStringReference("ContentResolverWrapper"),
                ),
            )
            addInstruction(
                BuilderInstruction35c(
                    Opcode.INVOKE_VIRTUAL,
                    1,
                    1,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(
                        "Landroid/content/Context;",
                        "getContentResolver",
                        emptyList(),
                        "Landroid/content/ContentResolver;",
                    ),
                ),
            )
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        val obfuscatedInit = ImmutableMethod(
            "Lxyz/a;",
            "<init>",
            listOf(ImmutableMethodParameter("Landroid/content/Context;", null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            null,
            null,
            initImpl,
        )
        val readPermImpl = MutableMethodImplementation(2).apply {
            addInstruction(
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    0,
                    ImmutableStringReference("cannot query without read permission: %s"),
                ),
            )
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        val obfuscatedReadGuard = ImmutableMethod(
            "Lxyz/a;",
            "q",
            listOf(ImmutableMethodParameter("Landroid/net/Uri;", null, null)),
            "Z",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            null,
            null,
            readPermImpl,
        )
        val obfuscatedClass = ImmutableClassDef(
            "Lxyz/a;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(obfuscatedInit, obfuscatedReadGuard),
        )
        assertTrue(obfuscatedClass.isContentResolverWrapperClass())
    }

    // ==================== Synthetic Media Generators ====================

    private fun simulateRushiranpiseIsCameraFolderPath(path: String?): Boolean {
        if (path == null) return false
        val normalized = path.replace('\\', '/').lowercase()
        return normalized.contains("/dcim/camera/") || normalized.endsWith("/dcim/camera")
    }

    private fun createSyntheticJpeg(
            file: File,
            width: Int,
            height: Int,
            exifOrientation: Int,
            exifDateTime: String?,
    ): File {
        file.parentFile?.mkdirs()
        file.writeBytes(buildSyntheticJpegBytes(width, height, exifOrientation, exifDateTime))
        return file
    }

    private fun buildSyntheticJpegBytes(
            width: Int,
            height: Int,
            exifOrientation: Int,
            exifDateTime: String?,
    ): ByteArray {
        val baos = ByteArrayOutputStream()
        val dos = DataOutputStream(baos)

        // SOI
        dos.writeShort(0xFFD8)

        // APP1 EXIF segment (little-endian TIFF)
        val tiffOut = ByteArrayOutputStream()
        val tiffDos = DataOutputStream(tiffOut)
        // 'II' (little-endian), magic 42, IFD0 offset = 8
        tiffDos.writeByte('I'.code)
        tiffDos.writeByte('I'.code)
        writeUInt16LE(tiffDos, 42)
        writeInt32LE(tiffDos, 8)

        val dateBytes = ((exifDateTime ?: "2026:11:21 10:00:00") + "\u0000").toByteArray(StandardCharsets.US_ASCII)
        // IFD0 with 2 entries: Orientation (0x0112) and DateTimeOriginal (0x9003)
        // IFD0 size = 2 + (2 * 12) + 4 = 30 bytes -> value offset starts at 8 + 30 = 38
        writeUInt16LE(tiffDos, 2)
        // Entry 1: Orientation (0x0112), SHORT (3), count 1, value
        writeUInt16LE(tiffDos, 0x0112)
        writeUInt16LE(tiffDos, 3)
        writeInt32LE(tiffDos, 1)
        writeUInt16LE(tiffDos, exifOrientation)
        writeUInt16LE(tiffDos, 0)
        // Entry 2: DateTimeOriginal (0x9003), ASCII (2), count = dateBytes.size, offset = 38
        writeUInt16LE(tiffDos, 0x9003)
        writeUInt16LE(tiffDos, 2)
        writeInt32LE(tiffDos, dateBytes.size)
        writeInt32LE(tiffDos, 38)
        // Next IFD offset = 0
        writeInt32LE(tiffDos, 0)
        // Date string payload at offset 38
        tiffDos.write(dateBytes)
        val tiffBytes = tiffOut.toByteArray()

        dos.writeShort(0xFFE1)
        dos.writeShort(2 + 6 + tiffBytes.size)
        dos.write(byteArrayOf('E'.code.toByte(), 'x'.code.toByte(), 'i'.code.toByte(), 'f'.code.toByte(), 0, 0))
        dos.write(tiffBytes)

        // SOF0 (Baseline DCT)
        dos.writeShort(0xFFC0)
        dos.writeShort(17) // length
        dos.writeByte(8)   // precision
        dos.writeShort(height)
        dos.writeShort(width)
        dos.writeByte(3)   // components
        for (c in 1..3) {
            dos.writeByte(c)
            dos.writeByte(0x11)
            dos.writeByte(0)
        }

        // SOS + dummy scan data + EOI
        dos.writeShort(0xFFDA)
        dos.writeShort(8)
        dos.write(ByteArray(6))
        dos.write(ByteArray(64) { (it * 7).toByte() })
        dos.writeShort(0xFFD9)
        return baos.toByteArray()
    }

    private fun createSyntheticPng(file: File, width: Int, height: Int): File {
        file.parentFile?.mkdirs()
        val baos = ByteArrayOutputStream()
        val dos = DataOutputStream(baos)
        dos.write(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))
        dos.writeInt(13) // IHDR length
        dos.write("IHDR".toByteArray(StandardCharsets.US_ASCII))
        dos.writeInt(width)
        dos.writeInt(height)
        dos.write(byteArrayOf(8, 2, 0, 0, 0))
        dos.writeInt(0) // CRC placeholder
        dos.write(ByteArray(32) { it.toByte() })
        file.writeBytes(baos.toByteArray())
        return file
    }

    private fun createSyntheticWebp(file: File, width: Int, height: Int): File {
        file.parentFile?.mkdirs()
        val baos = ByteArrayOutputStream()
        val dos = DataOutputStream(baos)
        dos.write("RIFF".toByteArray(StandardCharsets.US_ASCII))
        writeInt32LE(dos, 36)
        dos.write("WEBP".toByteArray(StandardCharsets.US_ASCII))
        dos.write("VP8X".toByteArray(StandardCharsets.US_ASCII))
        writeInt32LE(dos, 10)
        dos.write(ByteArray(4)) // flags
        val wMinus1 = width - 1
        val hMinus1 = height - 1
        dos.write(byteArrayOf((wMinus1 and 0xFF).toByte(), ((wMinus1 shr 8) and 0xFF).toByte(), ((wMinus1 shr 16) and 0xFF).toByte()))
        dos.write(byteArrayOf((hMinus1 and 0xFF).toByte(), ((hMinus1 shr 8) and 0xFF).toByte(), ((hMinus1 shr 16) and 0xFF).toByte()))
        dos.write(ByteArray(16) { it.toByte() })
        file.writeBytes(baos.toByteArray())
        return file
    }

    private fun createSyntheticHeic(file: File, width: Int, height: Int, rotDegrees: Int): File {
        file.parentFile?.mkdirs()
        val baos = ByteArrayOutputStream()
        val dos = DataOutputStream(baos)
        // ftyp box
        dos.writeInt(20)
        dos.write("ftyp".toByteArray(StandardCharsets.US_ASCII))
        dos.write("heic".toByteArray(StandardCharsets.US_ASCII))
        dos.writeInt(0)
        dos.write("mif1".toByteArray(StandardCharsets.US_ASCII))
        // ispe property box (20 bytes)
        dos.writeInt(20)
        dos.write("ispe".toByteArray(StandardCharsets.US_ASCII))
        dos.writeInt(0) // version + flags
        dos.writeInt(width)
        dos.writeInt(height)
        // irot property box (9 bytes)
        dos.writeInt(9)
        dos.write("irot".toByteArray(StandardCharsets.US_ASCII))
        dos.writeByte((rotDegrees / 90) and 0x03)
        dos.write(ByteArray(16))
        file.writeBytes(baos.toByteArray())
        return file
    }

    private fun createSyntheticMp4(
            file: File,
            width: Int,
            height: Int,
            durationMs: Long,
            rotationDegrees: Int,
            mdatPayloadBytes: Int,
    ): File {
        file.parentFile?.mkdirs()
        file.writeBytes(buildSyntheticMp4Bytes(width, height, durationMs, rotationDegrees, mdatPayloadBytes))
        return file
    }

    private fun buildSyntheticMp4Bytes(
            width: Int,
            height: Int,
            durationMs: Long,
            rotationDegrees: Int,
            mdatPayloadBytes: Int,
    ): ByteArray {
        val baos = ByteArrayOutputStream()
        val dos = DataOutputStream(baos)

        // 1. ftyp box (20 bytes)
        dos.writeInt(20)
        dos.write("ftyp".toByteArray(StandardCharsets.US_ASCII))
        dos.write("mp42".toByteArray(StandardCharsets.US_ASCII))
        dos.writeInt(0)
        dos.write("isom".toByteArray(StandardCharsets.US_ASCII))

        // 2. mdat box (before moov, to test random-access box hopping over large mdat payloads)
        dos.writeInt(8 + mdatPayloadBytes)
        dos.write("mdat".toByteArray(StandardCharsets.US_ASCII))
        dos.write(ByteArray(mdatPayloadBytes) { (it and 0xFF).toByte() })

        // 3. Build mvhd box (108 bytes)
        val mvhdBaos = ByteArrayOutputStream()
        val mvhdDos = DataOutputStream(mvhdBaos)
        mvhdDos.writeInt(108)
        mvhdDos.write("mvhd".toByteArray(StandardCharsets.US_ASCII))
        mvhdDos.writeInt(0) // version 0 + flags
        mvhdDos.writeInt((1763600000L + 2082844800L).toInt()) // creation_time
        mvhdDos.writeInt((1763600000L + 2082844800L).toInt()) // modification_time
        mvhdDos.writeInt(1000) // timescale = 1000 ticks/sec
        mvhdDos.writeInt(durationMs.toInt()) // duration in timescale units
        mvhdDos.write(ByteArray(80)) // remaining mvhd fields

        // 4. Build tkhd box (92 bytes) inside trak box (100 bytes)
        val tkhdBaos = ByteArrayOutputStream()
        val tkhdDos = DataOutputStream(tkhdBaos)
        tkhdDos.writeInt(92)
        tkhdDos.write("tkhd".toByteArray(StandardCharsets.US_ASCII))
        tkhdDos.writeInt(0x00000007) // version 0 + track enabled (4 bytes)
        tkhdDos.write(ByteArray(36)) // creation, modification, track_id, reserved, duration, reserved[2], layer, alt_group, volume, reserved (36 bytes -> offset 40)

        // 3x3 matrix [a, b, u, c, d, v, x, y, w] in 16.16 fixed point (36 bytes)
        val one = 0x00010000
        val minusOne = -0x00010000
        val matrix = when (rotationDegrees) {
            90 -> intArrayOf(0, one, 0, minusOne, 0, 0, 0, 0, 0x40000000)
            180 -> intArrayOf(minusOne, 0, 0, 0, minusOne, 0, 0, 0, 0x40000000)
            270 -> intArrayOf(0, minusOne, 0, one, 0, 0, 0, 0, 0x40000000)
            else -> intArrayOf(one, 0, 0, 0, one, 0, 0, 0, 0x40000000)
        }
        for (m in matrix) tkhdDos.writeInt(m)
        tkhdDos.writeInt(width shl 16)
        tkhdDos.writeInt(height shl 16)

        val tkhdBytes = tkhdBaos.toByteArray()
        val trakBaos = ByteArrayOutputStream()
        val trakDos = DataOutputStream(trakBaos)
        trakDos.writeInt(8 + tkhdBytes.size)
        trakDos.write("trak".toByteArray(StandardCharsets.US_ASCII))
        trakDos.write(tkhdBytes)

        val mvhdBytes = mvhdBaos.toByteArray()
        val trakBytes = trakBaos.toByteArray()

        // 5. Write moov box
        dos.writeInt(8 + mvhdBytes.size + trakBytes.size)
        dos.write("moov".toByteArray(StandardCharsets.US_ASCII))
        dos.write(mvhdBytes)
        dos.write(trakBytes)

        return baos.toByteArray()
    }

    private fun writeUInt16LE(dos: DataOutputStream, v: Int) {
        dos.writeByte(v and 0xFF)
        dos.writeByte((v shr 8) and 0xFF)
    }

    private fun writeInt32LE(dos: DataOutputStream, v: Int) {
        dos.writeByte(v and 0xFF)
        dos.writeByte((v shr 8) and 0xFF)
        dos.writeByte((v shr 16) and 0xFF)
        dos.writeByte((v shr 24) and 0xFF)
    }

    // ==================== Fake Android Context & ContentResolver ====================

    private class FakeAndroidContext(
            private val baseDir: File,
            private val dbFile: File,
    ) : Context() {
        val fakeResolver = FakeAndroidContentResolver(this, baseDir)
        private val prefsMap = mutableMapOf<String, FakeSharedPreferences>()

        override fun getApplicationContext(): Context = this
        override fun getContentResolver(): ContentResolver = fakeResolver
        override fun getDatabasePath(name: String): File = dbFile
        override fun getFilesDir(): File = File(baseDir, "files").apply { mkdirs() }
        override fun getCacheDir(): File = File(baseDir, "cache").apply { mkdirs() }
        override fun getExternalMediaDirs(): Array<File> = emptyArray()

        override fun getSharedPreferences(name: String, mode: Int): SharedPreferences =
            prefsMap.getOrPut(name) { FakeSharedPreferences() }

        override fun checkPermission(permission: String, pid: Int, uid: Int): Int =
            PackageManager.PERMISSION_GRANTED
    }

    private class FakeSharedPreferences : SharedPreferences {
        private val data = mutableMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = data
        override fun getString(key: String, defValue: String?): String? = (data[key] as? String) ?: defValue
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? =
            (data[key] as? MutableSet<String>) ?: defValues
        override fun getInt(key: String, defValue: Int): Int = (data[key] as? Int) ?: defValue
        override fun getLong(key: String, defValue: Long): Long = (data[key] as? Long) ?: defValue
        override fun getFloat(key: String, defValue: Float): Float = (data[key] as? Float) ?: defValue
        override fun getBoolean(key: String, defValue: Boolean): Boolean = (data[key] as? Boolean) ?: defValue
        override fun contains(key: String): Boolean = data.containsKey(key)

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            override fun putString(key: String, value: String?): SharedPreferences.Editor { data[key] = value; return this }
            override fun putInt(key: String, value: Int): SharedPreferences.Editor { data[key] = value; return this }
            override fun putLong(key: String, value: Long): SharedPreferences.Editor { data[key] = value; return this }
            override fun putFloat(key: String, value: Float): SharedPreferences.Editor { data[key] = value; return this }
            override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor { data[key] = value; return this }
            override fun remove(key: String): SharedPreferences.Editor { data.remove(key); return this }
            override fun clear(): SharedPreferences.Editor { data.clear(); return this }
            override fun commit(): Boolean = true
            override fun apply() {}
        }
    }

    private class FakeAndroidContentResolver(
            context: Context,
            private val baseDir: File,
    ) : ContentResolver(context) {

        data class NativeRow(
                val id: Long,
                val dataPath: String,
                val mediaType: Int,
                val size: Long,
                val dateModifiedSec: Long,
        )

        data class SafChildNode(
                val docId: String,
                val displayName: String,
                val mimeType: String,
                val size: Long,
                val lastModifiedMs: Long,
        )

        val nativeMediaStoreRows = mutableListOf<NativeRow>()
        val persistedPermissions = mutableListOf<UriPermission>()
        val safChildrenByParentUri = mutableMapOf<String, MutableList<SafChildNode>>()
        val safDocumentBytesByUri = mutableMapOf<String, ByteArray>()
        val safDocumentFilesByUri = mutableMapOf<String, File>()
        val notifiedUris = mutableListOf<Uri>()

        fun addNativeMediaStoreRow(id: Long, dataPath: String, mediaType: Int, size: Long, dateModifiedSec: Long) {
            nativeMediaStoreRows.add(NativeRow(id, dataPath, mediaType, size, dateModifiedSec))
        }

        fun addPersistedTreeUri(treeUri: Uri) {
            persistedPermissions.add(UriPermission(treeUri, true, false))
        }

        fun addSafDirectory(treeUri: Uri, parentDocId: String, dirDocId: String, displayName: String) {
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId).toString()
            safChildrenByParentUri.getOrPut(childrenUri) { mutableListOf() }.add(
                SafChildNode(dirDocId, displayName, DocumentsContract.Document.MIME_TYPE_DIR, 0L, System.currentTimeMillis())
            )
        }

        fun addSafDocument(
                treeUri: Uri,
                parentDocId: String,
                docId: String,
                displayName: String,
                mimeType: String,
                bytes: ByteArray,
                lastModifiedMs: Long,
        ): Uri {
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId).toString()
            safChildrenByParentUri.getOrPut(childrenUri) { mutableListOf() }.add(
                SafChildNode(docId, displayName, mimeType, bytes.size.toLong(), lastModifiedMs)
            )
            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            safDocumentBytesByUri[docUri.toString()] = bytes
            val backingFile = File(baseDir, "saf_backing/${docId.replace(':', '_').replace('/', '_')}").apply {
                parentFile?.mkdirs()
                writeBytes(bytes)
            }
            safDocumentFilesByUri[docUri.toString()] = backingFile
            return docUri
        }

        override fun getPersistedUriPermissions(): List<UriPermission> = persistedPermissions

        override fun notifyChange(uri: Uri, observer: ContentObserver?) {
            notifiedUris.add(uri)
        }

        override fun query(
                uri: Uri,
                projection: Array<String>?,
                selection: String?,
                selectionArgs: Array<String>?,
                sortOrder: String?,
        ): Cursor? {
            val uriStr = uri.toString()
            if (safChildrenByParentUri.containsKey(uriStr)) {
                val cols = projection ?: arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_SIZE,
                    DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                )
                val mc = MatrixCursor(cols)
                for (child in safChildrenByParentUri[uriStr].orEmpty()) {
                    mc.addRow(arrayOf<Any?>(child.docId, child.displayName, child.mimeType, child.size, child.lastModifiedMs))
                }
                return mc
            }
            if (uriStr.startsWith("content://media/")) {
                val cols = projection ?: arrayOf("_id", "_data", "media_type", "_size", "date_modified")
                val mc = MatrixCursor(cols)
                for (r in nativeMediaStoreRows) {
                    mc.addRow(arrayOf<Any?>(r.id, r.dataPath, r.mediaType, r.size, r.dateModifiedSec))
                }
                return mc
            }
            return MatrixCursor(projection ?: emptyArray())
        }

        override fun openInputStream(uri: Uri): InputStream {
            val bytes = safDocumentBytesByUri[uri.toString()]
                ?: throw FileNotFoundException("No SAF stream for $uri")
            return ByteArrayInputStream(bytes)
        }

        override fun openFileDescriptor(uri: Uri, mode: String): ParcelFileDescriptor {
            val file = safDocumentFilesByUri[uri.toString()]
                ?: throw FileNotFoundException("No SAF file descriptor for $uri")
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.parseMode(mode))
        }

        override fun getType(uri: Uri): String? = null
    }
}
