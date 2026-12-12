package app.morphe.extension.shared.patches

import android.content.Context
import android.content.SharedPreferences
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry
import java.io.File
import java.io.InputStream
import java.util.zip.CRC32
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/**
 * Seeds the official Google Photos phenotype flags (2,500+) from the bundled asset on first launch,
 * after a data wipe, or when the asset changes, keeping the user's own overrides.
 */
object PhenotypeSeedData {
    private const val ASSET = "phenotype/com.google.android.apps.photos.phenotype.xml"
    private const val PHENOTYPE_PREFS = "com.google.android.apps.photos.phenotype"
    private const val SEED_META_PREFS = "morphe_seed_meta"
    private const val PRESETS_LOADED_KEY = "_presets_loaded"
    private const val SEEDED_CRC_KEY = "seeded_asset_crc"
    private const val SEEDED_PRESET_VERSION_KEY = "seeded_preset_version"
    private const val SEEDED_CURATED_VERSION_KEY = "seeded_curated_version"
    private const val ACCOUNTS_PREFS = "accounts"
    private const val ACTIVE_ACCOUNT_KEY = "key.active-account-key"
    private const val ACCOUNT_FILE_PREFS = "phenotype_account_file"
    private const val ACCOUNT_ID_KEY = "account_id"
    private const val SNAPSHOT_TOKEN_KEY = "__phenotype_snapshot_token"
    private const val SNAPSHOT_TOKEN_ACCOUNT_INDEX = 7
    private const val MIN_ACCOUNT_XML_BYTES = 10

    private const val CRC_BUFFER_BYTES = 8192
    private const val HEX_RADIX = 16

    /** A SharedPreferences value of one of the types the phenotype file holds. */
    private sealed interface PhenotypeValue {
        data class Bool(val value: Boolean) : PhenotypeValue

        data class LongValue(val value: Long) : PhenotypeValue

        data class IntValue(val value: Int) : PhenotypeValue

        data class FloatValue(val value: Float) : PhenotypeValue

        data class Text(val value: String) : PhenotypeValue
    }

    // An unparseable official value is null: it is neither written nor reverted.
    private data class OfficialFlag(val name: String, val value: PhenotypeValue?)

    /** Writes every official flag into [prefs]; returns how many were written. */
    @JvmStatic
    fun restoreOfficialFlags(context: Context?, prefs: SharedPreferences?): Int {
        if (context == null || prefs == null) return 0
        return runCatching {
                val written =
                    officialFlags(context).mapNotNull { flag ->
                        flag.value?.let { flag.name to it }
                    }
                val edit = prefs.edit()
                written.forEach { (name, value) -> putValue(edit, name, value) }
                edit.commit()
                Logger.printInfo {
                    "PhenotypeSeedData: Restored ${written.size} official flags from asset baseline"
                }
                written.size
            }
            .onFailure {
                Logger.printException(
                    { "PhenotypeSeedData: Failed to restore official flags from assets" },
                    it,
                )
            }
            .getOrDefault(0)
    }

    /** Reverts [targetFlagNames] to their official values, removing ones the asset lacks. */
    @JvmStatic
    fun restoreOfficialFlags(
        context: Context?,
        prefs: SharedPreferences?,
        targetFlagNames: Set<String>?,
    ) {
        if (context == null || prefs == null || targetFlagNames.isNullOrEmpty()) return
        runCatching {
                val official =
                    officialFlags(context)
                        .filter { it.name in targetFlagNames }
                        .distinctBy { it.name }
                val edit = prefs.edit()
                official.forEach { flag -> flag.value?.let { putValue(edit, flag.name, it) } }
                (targetFlagNames - official.map { it.name }.toSet()).forEach(edit::remove)
                edit.commit()
                Logger.printInfo {
                    "PhenotypeSeedData: Reverted ${targetFlagNames.size} custom overrides to official baseline values"
                }
            }
            .onFailure {
                Logger.printException(
                    { "PhenotypeSeedData: Failed to revert custom flags to official baseline" },
                    it,
                )
            }
    }

    @JvmStatic
    fun getAssetCrc(context: Context?): Long {
        if (context == null) return 0L
        return runCatching {
                context.assets.open(ASSET).use { input ->
                    val crc = CRC32()
                    val buffer = ByteArray(CRC_BUFFER_BYTES)
                    generateSequence { input.read(buffer).takeIf { it >= 0 } }
                        .forEach { crc.update(buffer, 0, it) }
                    crc.value
                }
            }
            .getOrDefault(0L)
    }

    @JvmStatic
    fun ensureSeeded(context: Context?) {
        if (context == null) return
        val seedPrefs = context.getSharedPreferences(SEED_META_PREFS, Context.MODE_PRIVATE)
        val phenoPrefs = context.getSharedPreferences(PHENOTYPE_PREFS, Context.MODE_PRIVATE)
        val currentCrc = getAssetCrc(context)
        val presetsLoaded = phenoPrefs.getBoolean(PRESETS_LOADED_KEY, false)
        val assetChanged = currentCrc != 0L && currentCrc != seedPrefs.getLong(SEEDED_CRC_KEY, 0L)
        if (assetChanged || !presetsLoaded) {
            seedBaseline(context, SeedPrefs(seedPrefs, phenoPrefs), currentCrc)
        } else if (curatedPresetsWanted()) {
            seedNewCuratedFlags(SeedPrefs(seedPrefs, phenoPrefs))
        }
        syncActiveAccount(context)
    }

    @JvmStatic
    fun syncActiveAccount(context: Context) {
        runCatching {
                val accounts = context.getSharedPreferences(ACCOUNTS_PREFS, Context.MODE_PRIVATE)
                val accountFile =
                    context.getSharedPreferences(ACCOUNT_FILE_PREFS, Context.MODE_PRIVATE)
                val activeId = readActiveAccountId(accounts)
                if (activeId != null) {
                    accountFile.edit().putInt(ACCOUNT_ID_KEY, activeId).commit()
                    Logger.printDebug {
                        "Synced active account ID: $activeId to phenotype_account_file"
                    }
                    runCatching { syncSnapshotToken(context, accounts, activeId) }
                } else if (!accountFile.contains(ACCOUNT_ID_KEY)) {
                    accountFile.edit().putInt(ACCOUNT_ID_KEY, 0).commit()
                }
                writeAccountXmlIfMissing(context, activeId ?: accountFile.getInt(ACCOUNT_ID_KEY, 0))
            }
            .onFailure { Logger.printException({ "Failed to sync active account" }, it) }
    }

    private data class SeedPrefs(val seed: SharedPreferences, val pheno: SharedPreferences)

    private fun curatedPresetsWanted(): Boolean =
        PhenotypeFlagManager.isPatchIncluded() && PhenotypeFlagManager.shouldApplyCuratedPresets()

    private fun seedBaseline(context: Context, prefs: SeedPrefs, currentCrc: Long) {
        // Custom overrides, and on an upgrade the user's curated values, survive the reseed.
        val all = prefs.pheno.all
        val curatedKeys =
            if (prefs.pheno.getBoolean(PRESETS_LOADED_KEY, false)) {
                PhotoFlagsRegistry.FLAG_MAP.keys
            } else {
                emptySet()
            }
        val customKeys =
            prefs.pheno.getStringSet(PhenotypeFlagManager.CUSTOM_FLAGS_KEY, emptySet()).orEmpty()
        val preserved =
            (customKeys + curatedKeys).mapNotNull { key ->
                storedValueOf(all[key])?.let { key to it }
            }

        val restored = restoreOfficialFlags(context, prefs.pheno)
        val appliedCurated = curatedPresetsWanted()
        if (appliedCurated) {
            PhotoFlagsRegistry.applyCuratedDefaults(prefs.pheno)
        }
        if (preserved.isNotEmpty()) {
            val edit = prefs.pheno.edit()
            preserved.forEach { (key, value) -> putValue(edit, key, value) }
            edit.commit()
        }
        prefs.seed
            .edit()
            .putLong(SEEDED_CRC_KEY, currentCrc)
            .putLong(SEEDED_PRESET_VERSION_KEY, System.currentTimeMillis())
            .putInt(
                SEEDED_CURATED_VERSION_KEY,
                if (appliedCurated) PhotoFlagsRegistry.CURATED_VERSION else 0,
            )
            .commit()
        val curatedNote =
            if (appliedCurated) " + ${PhotoFlagsRegistry.CURATED_FLAGS.size} curated flags" else ""
        Logger.printInfo {
            "Seeded $restored official baseline flags from updated asset " +
                "(CRC ${currentCrc.toString(HEX_RADIX)})$curatedNote"
        }
    }

    private fun seedNewCuratedFlags(prefs: SeedPrefs) {
        val seededVersion = prefs.seed.getInt(SEEDED_CURATED_VERSION_KEY, 1)
        val currentVersion = PhotoFlagsRegistry.CURATED_VERSION
        if (seededVersion >= currentVersion) return
        val added = PhotoFlagsRegistry.applyCuratedDefaultsSince(prefs.pheno, seededVersion)
        prefs.seed.edit().putInt(SEEDED_CURATED_VERSION_KEY, currentVersion).commit()
        Logger.printInfo {
            "Seeded $added newly added curated flags (v$seededVersion -> v$currentVersion)"
        }
    }

    private fun officialFlags(context: Context): List<OfficialFlag> =
        context.assets.open(ASSET).use(::parseFlags)

    private fun parseFlags(input: InputStream): List<OfficialFlag> {
        val root =
            DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(input).documentElement
        root.normalize()
        val children = root.childNodes
        return (0 until children.length)
            .map(children::item)
            .filterIsInstance<Element>()
            .filter { it.getAttribute("name").isNotEmpty() }
            .map { OfficialFlag(it.getAttribute("name"), valueOf(it)) }
    }

    private fun valueOf(element: Element): PhenotypeValue? {
        val value = element.getAttribute("value")
        return when (element.tagName) {
            "boolean" -> PhenotypeValue.Bool(value.toBoolean())
            "long" -> value.toLongOrNull()?.let(PhenotypeValue::LongValue)
            "int" -> value.toIntOrNull()?.let(PhenotypeValue::IntValue)
            "float" -> value.toFloatOrNull()?.let(PhenotypeValue::FloatValue)
            "string" -> PhenotypeValue.Text(element.textContent.orEmpty())
            else -> null
        }
    }

    // String sets and other stored types are not phenotype flags and are not carried over.
    private fun storedValueOf(stored: Any?): PhenotypeValue? =
        when (stored) {
            is Boolean -> PhenotypeValue.Bool(stored)
            is Long -> PhenotypeValue.LongValue(stored)
            is Int -> PhenotypeValue.IntValue(stored)
            is Float -> PhenotypeValue.FloatValue(stored)
            is String -> PhenotypeValue.Text(stored)
            else -> null
        }

    private fun putValue(edit: SharedPreferences.Editor, key: String, value: PhenotypeValue) {
        when (value) {
            is PhenotypeValue.Bool -> edit.putBoolean(key, value.value)
            is PhenotypeValue.LongValue -> edit.putLong(key, value.value)
            is PhenotypeValue.IntValue -> edit.putInt(key, value.value)
            is PhenotypeValue.FloatValue -> edit.putFloat(key, value.value)
            is PhenotypeValue.Text -> edit.putString(key, value.value)
        }
    }

    // Photos stores -1 when signed out, and some builds store the key as a String. Only a key
    // that names an account comes back.
    private fun readActiveAccountId(accounts: SharedPreferences): Int? {
        if (!accounts.contains(ACTIVE_ACCOUNT_KEY)) return null
        return runCatching<Int?> { accounts.getInt(ACTIVE_ACCOUNT_KEY, 0) }
            .recoverCatching { accounts.getString(ACTIVE_ACCOUNT_KEY, null)?.toIntOrNull() }
            .getOrNull()
            ?.takeIf { it >= 0 }
    }

    // The token is space separated: the account email first, the account id at index 7.
    private fun syncSnapshotToken(context: Context, accounts: SharedPreferences, accountId: Int) {
        val phenoPrefs = context.getSharedPreferences(PHENOTYPE_PREFS, Context.MODE_PRIVATE)
        val token = phenoPrefs.getString(SNAPSHOT_TOKEN_KEY, null) ?: return
        val email = accounts.getString("$accountId.account_name", null)
        val parts = token.split(" ").dropLastWhile { it.isEmpty() }
        val updated = parts.mapIndexed { index, part ->
            when {
                index == SNAPSHOT_TOKEN_ACCOUNT_INDEX -> accountId.toString()
                index == 0 && !email.isNullOrEmpty() -> email
                else -> part
            }
        }
        if (updated == parts) return
        phenoPrefs.edit().putString(SNAPSHOT_TOKEN_KEY, updated.joinToString(" ")).commit()
        Logger.printDebug {
            "Updated __phenotype_snapshot_token to match active account: $accountId ($email)"
        }
    }

    private fun writeAccountXmlIfMissing(context: Context, accountId: Int) {
        val xml =
            File(File(context.applicationInfo.dataDir, "shared_prefs"), "$ACCOUNT_FILE_PREFS.xml")
        if (xml.exists() && xml.length() >= MIN_ACCOUNT_XML_BYTES) return
        xml.writeText(
            """
                <?xml version='1.0' encoding='utf-8' standalone='yes' ?>
                <map>
                    <int name="account_id" value="$accountId" />
                </map>
            """
                .trimIndent() + "\n"
        )
        xml.setReadable(true, false)
        xml.setWritable(true, false)
    }
}
