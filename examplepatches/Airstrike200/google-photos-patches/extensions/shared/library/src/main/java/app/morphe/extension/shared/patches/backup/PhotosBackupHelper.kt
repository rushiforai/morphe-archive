package app.morphe.extension.shared.patches.backup

import android.content.Context
import android.content.SharedPreferences
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings
import java.lang.reflect.Constructor
import java.lang.reflect.Field

/** Keeps Photos backup working when GmsCore (MicroG) reports empty or disabled settings. */
@Suppress("FunctionOnlyReturningConstant") // the getBound* bodies are replaced at patch time
object PhotosBackupHelper {
    private const val BACKUP_PREFS = "photos.backup.backup_prefs"
    private const val BACKUP_ACCOUNT_KEY = "backup_prefs_account_id"
    private const val ACCOUNTS_PREFS = "accounts"
    private const val ACTIVE_ACCOUNT_KEY = "key.active-account-key"
    private const val ACCOUNT_NAME_SUFFIX = ".account_name"
    private const val DEFAULT_LOCATOR_METHOD = "e"

    // GmsCore's backup settings fields, bound by name at patch time.
    private data class SettingsFields(
        val email: Field,
        val enabled: Field,
        val cellular: Field,
        val roaming: Field,
        val selective: Field,
        val folders: Field,
    )

    private data class SettingsReflection(
        val type: Class<*>,
        val fields: SettingsFields,
        val constructor: Constructor<*>,
    )

    @Volatile private var settingsReflection: SettingsReflection? = null

    /**
     * Rebuilds GmsCore's backup settings with the backup account Photos has configured, so a blank
     * email or a null folder set does not turn backup off.
     */
    @JvmStatic
    fun sanitizeGmsBackupSettings(gmsSettings: Any?, context: Context?): Any? {
        if (gmsSettings == null) return null
        return runCatching { sanitized(gmsSettings, context ?: Utils.getContextOrNull()) }
            .onFailure { Logger.printException({ "Error sanitizing GmsCore backup settings" }, it) }
            .getOrDefault(gmsSettings)
    }

    /** Identity hook: the patch routes the value through here. */
    @JvmStatic
    @Suppress("UnusedParameter") // part of the JVM signature the patch calls
    fun onLuvhAEntry(ludhObj: Any?, isConnected: Boolean?): Any? = ludhObj

    /** Suppresses the account-switcher popup once Photos has a registered backup account. */
    @JvmStatic
    @Suppress("UnusedParameter") // part of the JVM signature the patch calls
    fun onCheckBackupAccountLinked(originalVal: Boolean, luslObj: Any?): Boolean {
        val context = Utils.getContextOrNull() ?: return originalVal
        return runCatching { resolveRegisteredAccountId(context) != null }.getOrDefault(false) ||
            originalVal
    }

    @JvmStatic private fun getBoundEmailFieldName(): String = "a"

    @JvmStatic private fun getBoundEnabledFieldName(): String = "b"

    @JvmStatic private fun getBoundCellularFieldName(): String = "c"

    @JvmStatic private fun getBoundRoamingFieldName(): String = "d"

    @JvmStatic private fun getBoundSelectiveFieldName(): String = "e"

    @JvmStatic private fun getBoundFoldersFieldName(): String = "f"

    @JvmStatic private fun getBoundAccountHandlerClass(): String = ""

    @JvmStatic
    @Suppress("FunctionMaxLength") // the patch binds it by this name
    private fun getBoundAccountHandlerGetIdMethod(): String = "d"

    @JvmStatic private fun getBoundAccountStoreClass(): String = ""

    @JvmStatic private fun getBoundAccountStoreListMethod(): String = "h"

    private fun sanitized(gmsSettings: Any, context: Context?): Any {
        val reflection = reflectionFor(gmsSettings.javaClass)
        val fields = reflection.fields
        val gmsEmail = fields.email.get(gmsSettings) as? String
        val (email, enabled) =
            if (context == null) {
                gmsEmail to fields.enabled.getBoolean(gmsSettings)
            } else {
                configuredAccount(context, gmsEmail)
            }
        return reflection.constructor.newInstance(
            email,
            enabled,
            fields.cellular.getBoolean(gmsSettings),
            fields.roaming.getBoolean(gmsSettings),
            fields.selective.getBoolean(gmsSettings),
            fields.folders.get(gmsSettings) ?: emptySet<String>(),
        )
    }

    // Backup is on exactly when Photos has a backup account; a blank email is filled from it.
    private fun configuredAccount(context: Context, gmsEmail: String?): Pair<String?, Boolean> {
        val backupAccountId =
            context
                .getSharedPreferences(BACKUP_PREFS, Context.MODE_PRIVATE)
                .accountIndex(BACKUP_ACCOUNT_KEY)
        val accounts = context.getSharedPreferences(ACCOUNTS_PREFS, Context.MODE_PRIVATE)
        val email =
            if (gmsEmail.isNullOrBlank()) {
                val accountId = backupAccountId ?: accounts.accountIndex(ACTIVE_ACCOUNT_KEY)
                val configured =
                    accountId
                        ?.let { accounts.getString("$it$ACCOUNT_NAME_SUFFIX", null) }
                        ?.takeIf { it.isNotBlank() }
                configured ?: gmsEmail
            } else {
                gmsEmail
            }
        return email to (backupAccountId != null)
    }

    private fun reflectionFor(type: Class<*>): SettingsReflection {
        settingsReflection
            ?.takeIf { it.type == type }
            ?.let {
                return it
            }
        fun field(name: String) = type.getDeclaredField(name).apply { isAccessible = true }
        val fields =
            SettingsFields(
                email = field(getBoundEmailFieldName()),
                enabled = field(getBoundEnabledFieldName()),
                cellular = field(getBoundCellularFieldName()),
                roaming = field(getBoundRoamingFieldName()),
                selective = field(getBoundSelectiveFieldName()),
                folders = field(getBoundFoldersFieldName()),
            )
        val constructor =
            type
                .getDeclaredConstructor(
                    String::class.java,
                    Boolean::class.javaPrimitiveType,
                    Boolean::class.javaPrimitiveType,
                    Boolean::class.javaPrimitiveType,
                    Boolean::class.javaPrimitiveType,
                    Set::class.java,
                )
                .apply { isAccessible = true }
        return SettingsReflection(type, fields, constructor).also { settingsReflection = it }
    }

    private fun resolveRegisteredAccountId(context: Context): Int? {
        val accounts = context.getSharedPreferences(ACCOUNTS_PREFS, Context.MODE_PRIVATE)
        return context
            .getSharedPreferences(BACKUP_PREFS, Context.MODE_PRIVATE)
            .accountIndex(BACKUP_ACCOUNT_KEY)
            ?: accounts.accountIndex(ACTIVE_ACCOUNT_KEY)
            ?: firstNamedAccount(accounts)
            ?: runCatching { boundHandlerAccount(context) }.getOrNull()
            ?: runCatching { boundStoreAccount(context) }.getOrNull()
    }

    // Photos writes -1 for "no account"; only an index that names an account comes back.
    private fun SharedPreferences.accountIndex(key: String): Int? =
        if (contains(key)) getInt(key, 0).takeIf { it >= 0 } else null

    private fun firstNamedAccount(accounts: SharedPreferences): Int? =
        accounts.all.entries.firstNotNullOfOrNull { (key, value) ->
            key.takeIf { it.endsWith(ACCOUNT_NAME_SUFFIX) && value is String }
                ?.substringBefore('.')
                ?.toIntOrNull()
                ?.takeIf { it >= 0 }
        }

    private fun boundHandlerAccount(context: Context): Int? {
        val handler = serviceViaLocator(context, getBoundAccountHandlerClass()) ?: return null
        val id = handler.javaClass.getMethod(getBoundAccountHandlerGetIdMethod()).invoke(handler)
        return (id as? Int)?.takeIf { it >= 0 }
    }

    private fun boundStoreAccount(context: Context): Int? {
        val store = serviceViaLocator(context, getBoundAccountStoreClass()) ?: return null
        val ids = store.javaClass.getMethod(getBoundAccountStoreListMethod()).invoke(store)
        return ((ids as? List<*>)?.firstOrNull() as? Int)?.takeIf { it >= 0 }
    }

    // Photos' own service locator, bound at patch time; null when it is not bound.
    private fun serviceViaLocator(context: Context, targetClassName: String): Any? {
        val locatorClass = ToolkitBindings.getServiceLocatorClass()
        if (targetClassName.isEmpty() || locatorClass.isNullOrEmpty()) return null
        val locatorMethod =
            ToolkitBindings.getServiceLocatorMethod().takeUnless { it.isNullOrEmpty() }
                ?: DEFAULT_LOCATOR_METHOD
        return runCatching {
                val loader = context.classLoader
                loader
                    .loadClass(locatorClass)
                    .getMethod(locatorMethod, Context::class.java, Class::class.java)
                    .invoke(null, context, loader.loadClass(targetClassName))
            }
            .getOrNull()
    }
}
