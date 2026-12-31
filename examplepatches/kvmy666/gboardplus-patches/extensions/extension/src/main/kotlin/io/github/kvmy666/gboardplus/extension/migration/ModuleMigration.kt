package io.github.kvmy666.gboardplus.extension.migration

import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import android.util.Base64
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import org.json.JSONObject

/**
 * One-time, root-free adoption of the preferences the LSPosed module published.
 *
 * ## Measured source (module @ 63fc9e1)
 *
 * The module mirrors its SharedPreferences to `Settings.Global` key `gbp_prefs_json` as
 * Base64(NO_WRAP) of a flat JSON object of String→String; booleans are serialized as
 * `"1"`/`"0"` by `GbpPrefs.toJson`
 * (`Gboard+ module app/src/main/java/io/github/kvmy666/gboardplus/GbpPrefs.kt:86-97`).
 * The hook reads exactly that global at
 * `Gboard+ module app/src/main/java/io/github/kvmy666/gboardplus/GboardPlusHook.kt:325`
 * — `Settings.Global.getString(ctx.contentResolver, "gbp_prefs_json")` — and decodes it at
 * `:327-329` with `android.util.Base64.NO_WRAP`.
 *
 * `/data/local/tmp/gboardplus_prefs.json`
 * (`Gboard+ module app/src/main/java/io/github/kvmy666/gboardplus/GbpPrefs.kt:34`)
 * is deliberately **not** a source: the module writes it through `su` plus `chmod 644`
 * (`GbpPrefs.kt:108-111`), and an untrusted app cannot traverse `/data/local/tmp`. The module's
 * own SharedPreferences, ContentProvider and BroadcastReceiver are likewise unreachable from
 * Gboard without root/IPC. Settings.Global is the only root-free persisted channel; when the
 * blob is absent the module never published with root and there is nothing to migrate.
 *
 * ## Rule
 *
 * This runs once per install, before [GbpPrefs.ensureDefaults]. It never overwrites a value
 * that already differs from the module's default (that is a later user change, including a
 * foreign type), never rewrites a key the blob lacks, and never throws into Gboard. A failure
 * leaves the marker unset so the next process retries; success or a missing blob sets the
 * marker in the same editor commit as the imported values.
 */
object ModuleMigration {

    /** Stored in `GbpPrefs.prefs`, never in [GbpPrefs.defaults]: this is not a user control. */
    const val MARKER_KEY = "gbp_module_migration_v1"

    /** The module's only root-free persisted prefs mirror (GboardPlusHook.kt:325). */
    private const val SOURCE_KEY = "gbp_prefs_json"

    /** What one [migratePrefsIfNeeded] call decided. [source] is `"global"` or `"none"`. */
    data class Result(
        val alreadyMigrated: Boolean,
        val source: String,
        val imported: Int,
        val kept: Int
    )

    /**
     * Import module-published prefs once.
     *
     * - Marker present → [Result.alreadyMigrated] = true, no read, no write.
     * - No blob → set the marker and log `migration:prefs source=none`.
     * - Blob present → for each key in [GbpPrefs.defaults], convert by the default's type and
     *   write it only when the stored value is absent or exactly equal to the default. A stored
     *   value that differs (same or foreign type) is kept and counted in [Result.kept].
     * - Marker and imports share one commit. A malformed blob or any throwable logs once and
     *   leaves the marker unset, so the next process retries.
     */
    @JvmStatic
    fun migratePrefsIfNeeded(context: Context): Result {
        val prefs = try {
            GbpPrefs.prefs(context)
        } catch (t: Throwable) {
            logFailure(t)
            return Result(alreadyMigrated = false, source = "none", imported = 0, kept = 0)
        }
        if (isMarked(prefs)) {
            return Result(alreadyMigrated = true, source = "none", imported = 0, kept = 0)
        }

        val blob = try {
            Settings.Global.getString(context.contentResolver, SOURCE_KEY)
        } catch (t: Throwable) {
            logFailure(t)
            return Result(alreadyMigrated = false, source = "none", imported = 0, kept = 0)
        }

        if (blob.isNullOrBlank()) {
            return try {
                prefs.edit().putBoolean(MARKER_KEY, true).commit()
                GbpLog.once("migration:prefs", "migration:prefs source=none")
                Result(alreadyMigrated = false, source = "none", imported = 0, kept = 0)
            } catch (t: Throwable) {
                logFailure(t)
                Result(alreadyMigrated = false, source = "none", imported = 0, kept = 0)
            }
        }

        return try {
            val values = parseBlob(blob)
            val current = prefs.all
            val editor = prefs.edit()
            var imported = 0
            var kept = 0

            for ((key, default) in GbpPrefs.defaults()) {
                val raw = values[key] ?: continue
                val converted = convert(raw, default) ?: continue
                val existing = current[key]
                if (existing != null && existing != default) {
                    kept++
                    continue
                }
                when (converted) {
                    is Boolean -> editor.putBoolean(key, converted)
                    is String -> editor.putString(key, converted)
                    else -> continue
                }
                imported++
            }

            editor.putBoolean(MARKER_KEY, true)
            editor.commit()
            GbpLog.once(
                "migration:prefs",
                "migration:prefs source=global imported=$imported kept=$kept"
            )
            Result(alreadyMigrated = false, source = "global", imported = imported, kept = kept)
        } catch (t: Throwable) {
            logFailure(t)
            Result(alreadyMigrated = false, source = "none", imported = 0, kept = 0)
        }
    }

    private fun isMarked(prefs: SharedPreferences): Boolean = prefs.all[MARKER_KEY] == true

    /**
     * Decode the Base64 blob and flatten its string entries. Unknown keys stay in the map but
     * are never consulted, because the write loop is driven by [GbpPrefs.defaults].
     */
    private fun parseBlob(blob: String): Map<String, String> {
        val text = String(Base64.decode(blob, Base64.NO_WRAP), Charsets.UTF_8)
        val json = JSONObject(text)
        val map = HashMap<String, String>(json.length())
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = json.opt(key)
            if (value is String) map[key] = value
        }
        return map
    }

    /** Convert the module's string encoding by the default's type; null means "skip". */
    private fun convert(raw: String, default: Any): Any? = when (default) {
        is Boolean -> when {
            raw == "1" || raw.equals("true", ignoreCase = true) -> true
            raw == "0" || raw.equals("false", ignoreCase = true) -> false
            else -> null
        }
        is String -> raw
        else -> null
    }

    /** P11: every catch logs once, with the throwable class and no pref content. */
    private fun logFailure(t: Throwable) {
        GbpLog.once("migration:prefs:error", "migration:prefs failed ${t.javaClass.simpleName}")
    }
}
