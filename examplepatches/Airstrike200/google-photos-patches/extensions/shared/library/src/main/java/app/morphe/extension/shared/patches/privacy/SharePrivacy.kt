package app.morphe.extension.shared.patches.privacy

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils

/**
 * "Share privacy": points the photos of an outgoing share at [CleanShareProvider], which hands the
 * other app a copy without location, camera and dates. Nothing is read here, on the main thread:
 * the copy is made when the other app opens it.
 */
@Suppress("FunctionOnlyReturningConstant") // isPatchIncluded is patched
object SharePrivacy {
    private const val PREFS = "morphe_settings"
    private const val ENABLED_KEY = "share_privacy"

    @Volatile private var enabled: Boolean? = null

    @JvmStatic fun isPatchIncluded(): Boolean = false

    /** Off until it is switched on: whoever gets the photo no longer sees when it was taken. */
    @JvmStatic
    fun isEnabled(): Boolean =
        enabled
            ?: Utils.getContextOrNull()?.let { context ->
                runCatching { prefs(context).getBoolean(ENABLED_KEY, false) }
                    .getOrNull()
                    ?.also { enabled = it }
            }
            ?: false

    @JvmStatic
    fun setEnabled(context: Context, isEnabled: Boolean) {
        enabled = isEnabled
        prefs(context).edit().putBoolean(ENABLED_KEY, isEnabled).apply()
    }

    /** Injection point: every activity start and chooser, right before it happens. */
    @JvmStatic
    fun onShare(intent: Intent?) {
        if (intent == null || !isEnabled()) return
        val context = Utils.getContextOrNull() ?: return
        runCatching { clean(context, intent, CleanShareUri.Session(context.packageName)) }
            .onFailure { Logger.printException({ "Share privacy could not read a share" }, it) }
    }

    private fun clean(context: Context, intent: Intent, session: CleanShareUri.Session) {
        if (intent.action == Intent.ACTION_CHOOSER) {
            nested(intent).forEach { clean(context, it, session) }
            cleanClip(intent, session)
            return
        }
        val target = intent.component?.packageName ?: intent.`package`
        val leaves = target != context.packageName
        // A video has nothing this can take out, so it is not sent the long way round.
        val video = intent.type?.startsWith("video/") == true
        if (!leaves || video || !isShare(intent)) return

        val stream = cleanStream(intent, session)
        val clip = cleanClip(intent, session)
        if (stream || clip) {
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            // The flag covers the clip; an app named by the share may read the stream instead.
            if (target != null) {
                session.made.forEach {
                    context.grantUriPermission(target, it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            Logger.printInfo { "Share privacy: ${session.made.size} shared file(s) go through the cleaner" }
        }
    }

    private fun isShare(intent: Intent): Boolean =
        intent.action == Intent.ACTION_SEND ||
            intent.action == Intent.ACTION_SEND_MULTIPLE ||
            intent.hasExtra(Intent.EXTRA_STREAM)

    @Suppress("DEPRECATION") // the typed getters came with Android 13
    private fun nested(chooser: Intent): List<Intent> {
        val several =
            listOf(Intent.EXTRA_INITIAL_INTENTS, Intent.EXTRA_ALTERNATE_INTENTS).flatMap {
                chooser.getParcelableArrayExtra(it).orEmpty().toList()
            }
        val target = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        return several.filterIsInstance<Intent>() + listOfNotNull(target)
    }

    @Suppress("DEPRECATION")
    private fun cleanStream(intent: Intent, session: CleanShareUri.Session): Boolean {
        when (val stream = intent.extras?.get(Intent.EXTRA_STREAM)) {
            is Uri -> {
                val clean = session.cleanOf(stream) ?: return false
                intent.putExtra(Intent.EXTRA_STREAM, clean)
            }
            is ArrayList<*> -> {
                val uris = stream.filterIsInstance<Uri>()
                if (uris.none { session.cleanOf(it) != null }) return false
                intent.putParcelableArrayListExtra(
                    Intent.EXTRA_STREAM,
                    uris.mapTo(ArrayList()) { session.cleanOf(it) ?: it },
                )
            }
            else -> return false
        }
        return true
    }

    private fun cleanClip(intent: Intent, session: CleanShareUri.Session): Boolean {
        val clip = intent.clipData ?: return false
        val items = (0 until clip.itemCount).map(clip::getItemAt)
        if (items.none { item -> item.uri?.let(session::cleanOf) != null }) return false
        val cleaned = items.map { item ->
            val uri = item.uri?.let { session.cleanOf(it) ?: it }
            if (item.htmlText != null) {
                ClipData.Item(item.text, item.htmlText, item.intent, uri)
            } else {
                ClipData.Item(item.text, item.intent, uri)
            }
        }
        val replaced = ClipData(clip.description, cleaned.first())
        cleaned.drop(1).forEach(replaced::addItem)
        intent.clipData = replaced
        return true
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
