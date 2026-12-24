package app.morphe.extension.shared.patches.flags

import android.app.Activity
import android.app.Fragment
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.ui.Dialogs

/**
 * Receives the system file picker's result for [FlagFiles]. The framework recreates fragments by
 * name, so this stays a public class with a no-argument constructor.
 */
@Suppress("DEPRECATION") // android.app.Fragment is the only result host without AndroidX
class FlagFileFragment : Fragment() {
    private var onPicked: ((Uri) -> Unit)? = null

    internal fun launch(request: Intent, onPicked: (Uri) -> Unit) {
        this.onPicked = onPicked
        startActivityForResult(request, REQUEST_CODE)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data
        if (requestCode == REQUEST_CODE && resultCode == Activity.RESULT_OK && uri != null) {
            onPicked?.invoke(uri)
        }
        fragmentManager?.beginTransaction()?.remove(this)?.commitAllowingStateLoss()
    }

    private companion object {
        const val REQUEST_CODE = 8011
    }
}

/** Moving flags in and out: files, pasted text, the clipboard and the share sheet. */
internal object FlagFiles {
    private const val EXPORT_NAME = "morphe_photos_flags.json"
    private const val READ_CHUNK_CHARS = 8_192
    private val IMPORT_TYPES = arrayOf("text/plain", "application/json", "text/xml", "*/*")

    /** Lets the user pick a JSON, XML or text file and imports its flags. */
    fun importFile(activity: Activity, onDone: Runnable) {
        val request =
            Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, IMPORT_TYPES)
        pick(activity, request) { uri ->
            importWith(activity, { readBounded(activity, uri) }, onDone)
        }
    }

    /** Lets the user pick where to save every override as JSON. */
    fun exportFile(activity: Activity) {
        val request =
            Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("application/json")
                .putExtra(Intent.EXTRA_TITLE, EXPORT_NAME)
        pick(activity, request) { uri ->
            FlagStore.async({
                runCatching {
                        val stream =
                            checkNotNull(activity.contentResolver.openOutputStream(uri)) {
                                "No output stream for $uri"
                            }
                        stream.use { it.write(FlagStore.exportJson(activity).toByteArray()) }
                    }
                    .onFailure { Logger.printException({ "Could not export flags" }, it) }
            }) { saved ->
                toast(
                    activity,
                    if (saved.isSuccess) "Flags exported" else "Could not save the file",
                )
            }
        }
    }

    /** Imports flags from pasted [text]. */
    fun importText(activity: Activity, text: String, onDone: Runnable) =
        importWith(activity, { text }, onDone)

    fun copyToClipboard(activity: Activity) {
        FlagStore.async({ FlagStore.exportJson(activity) }) { json ->
            val clipboard =
                activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("Flags JSON", json))
            toast(activity, "Flags copied")
        }
    }

    fun share(activity: Activity) {
        FlagStore.async({ FlagStore.exportJson(activity) }) { json ->
            val send =
                Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, json)
            activity.startActivity(Intent.createChooser(send, "Share flags"))
        }
    }

    private fun importWith(activity: Activity, read: () -> String, onDone: Runnable) {
        val progress =
            Dialogs.builder(activity).setMessage("Importing flags…").setCancelable(false).show()
        FlagStore.async({
            runCatching(read)
                .onFailure { Logger.printException({ "Could not read the flags" }, it) }
                .fold(
                    onSuccess = { FlagImport.parse(it) },
                    onFailure = { ImportOutcome.Rejected(ImportError.UNREADABLE) },
                )
                .also { if (it is ImportOutcome.Parsed) FlagStore.write(activity, it.entries) }
        }) { outcome ->
            progress.dismiss()
            when (outcome) {
                is ImportOutcome.Parsed -> {
                    toast(activity, "Imported ${outcome.entries.size} flags")
                    onDone.run()
                }
                is ImportOutcome.Rejected -> {
                    toast(activity, outcome.reason.message)
                }
            }
        }
    }

    private fun readBounded(activity: Activity, uri: Uri): String {
        val stream =
            checkNotNull(activity.contentResolver.openInputStream(uri)) { "No stream for $uri" }
        val chunk = CharArray(READ_CHUNK_CHARS)
        val text = StringBuilder()
        stream.bufferedReader().use { reader ->
            // Stops one chunk past the limit at most, so FlagImport sees the file is too large.
            generateSequence { reader.read(chunk) }
                .takeWhile { it >= 0 && text.length <= FlagImport.MAX_TEXT_CHARS }
                .forEach { text.appendRange(chunk, 0, it) }
        }
        return text.toString()
    }

    @Suppress("DEPRECATION") // android.app.FragmentManager: see FlagFileFragment
    private fun pick(activity: Activity, request: Intent, onPicked: (Uri) -> Unit) {
        runCatching {
                val fragment = FlagFileFragment()
                activity.fragmentManager
                    .beginTransaction()
                    .add(fragment, "morphe_flag_file")
                    .commitAllowingStateLoss()
                activity.fragmentManager.executePendingTransactions()
                fragment.launch(request, onPicked)
            }
            .onFailure {
                Logger.printException({ "Could not open the file picker" }, it)
                toast(activity, "Could not open the file picker")
            }
    }

    private fun toast(activity: Activity, text: String) =
        Toast.makeText(activity, text, Toast.LENGTH_SHORT).show()
}
