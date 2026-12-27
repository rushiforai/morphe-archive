package tw.pamogug.runner

import android.content.Context
import android.os.Build
import app.morphe.patcher.patch.loadPatchesFromDex
import tw.pamogug.engine.MorphePatchEngine
import java.io.File
import java.io.IOException

/** The patches that ship in the app's assets. */
internal class BundledPatches(private val context: Context, private val dir: File) {
    /**
     * The bundle as a file that dex can be loaded from. The asset is covered by the app's signature,
     * so the file is good exactly if it is the same; it is compared each time and replaced if it is not.
     */
    fun file(): File = try {
        val asset = context.assets.open(ASSET).use { it.readBytes() }
        val file = dir.resolve("${asset.sha256()}.mpp")
        if (!file.isIntact(asset)) {
            file.replaceWith(asset, readOnly = true)
            if (!file.isIntact(asset)) throw IOException("The copy of $ASSET differs")
        }
        file
    } catch (e: IOException) {
        throw PatchFailureException(PatchFailure.BUNDLE_DAMAGED, cause = e)
    }

    /** Deletes the bundles of earlier versions of the app. */
    fun prune(used: File) = dir.listFiles().orEmpty().filter { it != used }.forEach(File::deleteRecursively)

    private fun File.isIntact(asset: ByteArray) = isFile && !canWrite() && length() == asset.size.toLong() && readBytes().contentEquals(asset)

    companion object {
        const val ASSET = "patches.mpp"

        fun engine() = MorphePatchEngine(Build.VERSION.SDK_INT) { loadPatchesFromDex(setOf(it)) }
    }
}
