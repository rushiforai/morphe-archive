package app.funprint.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile
import java.nio.charset.Charset

private val LATIN1: Charset = Charset.forName("ISO-8859-1")

/** The three JS patches rewrite the same files. The lock keeps a parallel run from dropping one of the edits. */
private val wwwEditLock = Any()

/**
 * Reads and writes a uni-app asset as Latin-1 so bytes that are not UTF-8 stay intact.
 * Replacements that need non-ASCII text must use JavaScript `\u` escapes, which are ASCII.
 */
internal fun patchWwwFiles(
    endsWith: Set<String>,
    transform: (path: String, text: String) -> String,
) {
    val paths = listApkEntries("assets/apps/")
        .filter { path -> endsWith.any { path.endsWith(it) } }
    if (paths.isEmpty()) {
        throw PatchException("Nessun asset uni-app sotto assets/apps/. L'APK non sembra Fun Print.")
    }
    synchronized(wwwEditLock) {
        for (path in paths) {
            val file = resourceFile(path)
            val original = file.readBytes().toString(LATIN1)
            val updated = transform(path, original)
            if (updated != original) {
                file.writeBytes(updated.toByteArray(LATIN1))
            }
        }
    }
}
