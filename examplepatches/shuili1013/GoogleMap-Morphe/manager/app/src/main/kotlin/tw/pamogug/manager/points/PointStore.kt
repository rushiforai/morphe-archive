package tw.pamogug.manager.points

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import androidx.core.net.toUri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import tw.pamogug.core.PointsContract
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.Instant
import java.time.ZoneId

/** [count] is of all that Maps announces, [reported] how many of them only users reported. */
data class PointsState(val count: Int, val reported: Int, val pending: Int, val made: String, val taken: Boolean) {
    /** Where the points are, wherever the phone is. */
    fun day(): String = Instant.parse(made).atZone(ZoneId.of("Asia/Taipei")).toLocalDate().toString()
}

/** The enforcement points: those that came with the app, or a file that arrived later if that is newer. */
class PointStore(private val context: Context) {
    private val saved = context.getSharedPreferences("points", Context.MODE_PRIVATE)
    private val later = File(context.filesDir, "points/official.points")
    private var file: PointFile? = null
    /** Those users reported, as they came with the app. Null if they are damaged, which changes nothing about the others. */
    val community: PointFile? by lazy { read("users", PointsContract.LAYER_COMMUNITY) { context.assets.open(COMMUNITY).use { it.upTo(PointFile.MAX_BYTES) } } }
    private val current = MutableStateFlow<PointsState?>(null)
    /** Null until [held] was called. */
    val state: StateFlow<PointsState?> = current.asStateFlow()

    /** What Maps is given. Reads it the first time, so not for the main thread. Null only if the app itself is damaged. */
    @Synchronized fun held(): PointFile? {
        file?.let {
            // Of another day, there may be more.
            show()
            return it
        }
        val own = read("the app") { context.assets.open(ASSET).use { it.upTo(PointFile.MAX_BYTES) } }
        val newer = if (later.exists()) read("the later file") { later.inputStream().use { it.upTo(PointFile.MAX_BYTES) } } else null
        if (later.exists() && (newer == null || own != null && newer.made <= own.made)) later.delete()
        file = listOfNotNull(own, newer).maxByOrNull { it.made }
        show()
        return file
    }

    private fun read(from: String, layer: String = PointsContract.LAYER_OFFICIAL, bytes: () -> ByteArray): PointFile? = try {
        PointFile.read(bytes(), layer)
    } catch (e: IOException) {
        Log.w(TAG, "points of $from are not usable: ${e.message}")
        null
    }

    /** Puts a file that has passed every check in place of the one held, and tells Maps. */
    @Synchronized fun replace(new: PointFile) {
        later.parentFile!!.mkdirs()
        val part = File(later.path + ".part")
        try {
            FileOutputStream(part).use {
                it.write(new.bytes)
                it.fd.sync()
            }
            Files.move(part.toPath(), later.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } finally {
            part.delete()
        }
        file = new
        show()
        context.contentResolver.notifyChange(PointsContract.URI.toUri(), null)
    }

    /** Maps has the file with this hash. */
    @Synchronized fun taken(hash: String) {
        if (hash == saved.getString(TAKEN, "")) return
        saved.edit { putString(TAKEN, hash) }
        show()
    }

    private fun show() {
        val reported = community?.count ?: 0
        // Date and taken are those of the official ones, by which an older Maps can be told as well.
        current.value = file?.let { PointsState(it.count + reported, reported, it.pending, it.made, it.hash == saved.getString(TAKEN, "")) }
    }

    companion object {
        const val TAG = "PamogugPoints"
        /** Packed by the task bundlePatches. */
        const val ASSET = "official.points"
        const val COMMUNITY = "community.points"
        private const val TAKEN = "taken"
    }
}
