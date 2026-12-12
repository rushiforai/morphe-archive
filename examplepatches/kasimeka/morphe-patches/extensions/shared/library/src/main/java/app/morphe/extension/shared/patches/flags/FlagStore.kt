package app.morphe.extension.shared.patches.flags

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.GooglePhotosAccountAvatar
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.patches.PhenotypeSeedData
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import org.json.JSONObject

/** Phenotype override storage: the SharedPreferences file Photos' flag hook reads. */
internal object FlagStore {
    private const val PREF_NAME = "com.google.android.apps.photos.phenotype"
    private const val PRESETS_LOADED_KEY = "_presets_loaded"
    private const val JSON_INDENT = 2

    // The OneGoogle avatar ring flags only take effect after its cached flag files are purged.
    private val AVATAR_FLAGS = setOf("45781251", "45531621", "45531625")

    private val io: ExecutorService = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /** Runs [work] on the flag I/O thread, then hands its result to [then] on the main thread. */
    fun <T> async(work: () -> T, then: (T) -> Unit) {
        io.execute {
            runCatching(work)
                .onSuccess { result -> main.post { then(result) } }
                .onFailure { Logger.printException({ "Flag storage task failed" }, it) }
        }
    }

    /** Reads every flag the manager lists, writing back values stored with the wrong type. */
    fun load(context: Context): FlagSnapshot {
        val prefs = prefs(context)
        val stored: Map<String, Any?> = prefs.all
        val presets =
            if (prefs.getBoolean(PRESETS_LOADED_KEY, true)) {
                PresetState.LOADED
            } else {
                PresetState.CLEARED
            }
        val snapshot =
            FlagList.snapshot(
                stored,
                customKeys(prefs),
                presets,
                PhotoFlagsRegistry.CURATED_FLAGS,
            )
        FlagList.repairs(stored, snapshot).takeIf { it.isNotEmpty() }?.let { write(context, it) }
        return snapshot
    }

    /** Writes [entries], tracking keys the curated registry does not know as custom flags. */
    fun write(context: Context, entries: List<FlagEntry>) {
        val prefs = prefs(context)
        val editor = prefs.edit()
        entries.forEach { put(editor, it) }
        val custom = entries.map { it.key }.filterNot { it in PhotoFlagsRegistry.FLAG_MAP }
        if (custom.isNotEmpty()) {
            editor.putStringSet(PhenotypeFlagManager.CUSTOM_FLAGS_KEY, customKeys(prefs) + custom)
        }
        editor.apply()
        if (entries.any { it.key in AVATAR_FLAGS }) {
            io.execute { GooglePhotosAccountAvatar.syncOneGoogleFlags(context) }
        }
    }

    /** Reverts custom [keys] to the official baseline (or removes them) and stops tracking them. */
    fun removeCustom(context: Context, keys: Set<String>) {
        val prefs = prefs(context)
        PhenotypeSeedData.restoreOfficialFlags(context, prefs, keys)
        prefs
            .edit()
            .putStringSet(PhenotypeFlagManager.CUSTOM_FLAGS_KEY, customKeys(prefs) - keys)
            .apply()
    }

    /** Writes every curated flag's default. Blocks on disk. */
    fun loadPresets(context: Context) {
        PhotoFlagsRegistry.applyCuratedDefaults(prefs(context))
        GooglePhotosAccountAvatar.syncOneGoogleFlags(context)
    }

    /** Clears every override back to the official baseline. Blocks on disk. */
    fun reset(context: Context) {
        val prefs = prefs(context)
        prefs.edit().clear().putBoolean(PRESETS_LOADED_KEY, false).commit()
        PhenotypeSeedData.restoreOfficialFlags(context, prefs)
        GooglePhotosAccountAvatar.syncOneGoogleFlags(context)
        val phenotype = File(context.filesDir, "phenotype")
        File(phenotype, "shared").listFiles().orEmpty().forEach { it.delete() }
        phenotype.listFiles().orEmpty().filter { it.isFile }.forEach { it.delete() }
    }

    /** Makes pending writes durable before Photos is killed for a restart. Blocks on disk. */
    fun prepareRestart(context: Context) {
        // commit() waits for earlier apply() writes, which a killed process would lose.
        prefs(context).edit().commit()
        GooglePhotosAccountAvatar.syncOneGoogleFlags(context)
    }

    /** Every override as indented JSON, without Morphe's own `_` keys. */
    fun exportJson(context: Context): String =
        JSONObject(prefs(context).all.filterKeys { !it.startsWith("_") }).toString(JSON_INDENT)

    private fun customKeys(prefs: SharedPreferences): Set<String> =
        prefs.getStringSet(PhenotypeFlagManager.CUSTOM_FLAGS_KEY, null).orEmpty().toSet()

    private fun put(editor: SharedPreferences.Editor, entry: FlagEntry) {
        when (val value = entry.value) {
            is FlagValue.Bool -> editor.putBoolean(entry.key, value.value)
            is FlagValue.Whole -> editor.putLong(entry.key, value.value)
            is FlagValue.Decimal -> editor.putFloat(entry.key, value.value)
            is FlagValue.Text -> editor.putString(entry.key, value.value)
        }
    }
}
