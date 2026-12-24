package app.morphe.extension.shared.patches.avatar

import android.accounts.Account
import android.accounts.AccountManager
import android.accounts.AccountManagerFuture
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.LruCache
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Account avatars: kept in memory, cached on disk for six hours, fetched with the account token.
 */
internal object AvatarStore {
    private const val PROFILE_TOKEN_TYPE = "oauth2:openid"
    private const val CACHE_FILE_PREFIX = "google_account_profile_avatar_"
    private const val PNG_QUALITY = 100
    // A few accounts' avatars at most; each is one square ARGB bitmap.
    private const val MAX_MEMORY_BYTES = 8 * 1024 * 1024
    private val cacheMaxAgeMillis = TimeUnit.HOURS.toMillis(6)

    private val memory =
        object : LruCache<String, Bitmap>(MAX_MEMORY_BYTES) {
            override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
        }
    private val fetching: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /** The avatar from memory or disk, or null. Reads disk on a memory miss. */
    fun cached(activity: Activity, email: String): Bitmap? {
        val key = email.lowercase()
        return memory.get(key) ?: readDisk(activity, email)?.also { memory.put(key, it) }
    }

    /** The cached avatar; on a miss, starts a fetch that rescans the windows when it lands. */
    fun getOrFetch(activity: Activity, email: String): Bitmap? {
        val bitmap = cached(activity, email)
        if (bitmap == null) {
            AccountSelection.find(activity, email)?.let { fetch(activity, it) }
        }
        return bitmap
    }

    /** Off the main thread: fetches each uncached account, then runs [onAnyCached] if any was. */
    fun prefetch(activity: Activity, onAnyCached: Runnable) {
        Utils.runOnBackgroundThread {
            runCatching {
                    val accounts = AccountSelection.accounts(activity)
                    Logger.printInfo {
                        "[AvatarDiagnostic:prefetch] Found ${accounts.size} accounts"
                    }
                    val cachedCount = accounts.count { account ->
                        val isCached = cached(activity, account.name) != null
                        if (!isCached) fetch(activity, account)
                        isCached
                    }
                    if (cachedCount > 0) Utils.runOnMainThread(onAnyCached)
                }
                .onFailure { error ->
                    Logger.printInfo {
                        "[AvatarDiagnostic:prefetch] Could not prefetch account avatars: ${error.message}"
                    }
                }
        }
    }

    private fun fetch(activity: Activity, account: Account) {
        val key = account.name.lowercase()
        if (memory.get(key) != null || !fetching.add(key)) return
        Logger.printInfo { "[AvatarDiagnostic:fetchProfileToken] ${account.name}" }
        runCatching {
                val options = Bundle()
                options.putString("androidPackageName", activity.packageName)
                val future =
                    AccountManager.get(activity)
                        .getAuthToken(account, PROFILE_TOKEN_TYPE, options, false, null, null)
                Utils.runOnBackgroundThread { download(activity, account, future) }
            }
            .onFailure { error ->
                fetching.remove(key)
                Logger.printDebug { "Could not request avatar token: ${error.message}" }
            }
    }

    private fun download(
        activity: Activity,
        account: Account,
        future: AccountManagerFuture<Bundle>,
    ) {
        runCatching {
                val token = future.result.getString(AccountManager.KEY_AUTHTOKEN)
                val avatar =
                    if (token.isNullOrEmpty()) null else AvatarDownload.profilePicture(token)
                if (avatar != null) {
                    write(activity, account.name, avatar)
                    Utils.runOnMainThread { AvatarWindows.scanAll(activity, ScanMode.FORCED) }
                }
            }
            .onFailure {
                Logger.printDebug { "Error fetching token for ${account.name}: ${it.message}" }
            }
        fetching.remove(account.name.lowercase())
    }

    private fun readDisk(activity: Activity, email: String): Bitmap? {
        val file = cacheFile(activity, email)
        return when {
            !file.isFile -> {
                null
            }
            System.currentTimeMillis() - file.lastModified() > cacheMaxAgeMillis -> {
                Logger.printInfo { "$email disk cache expired, deleting" }
                file.delete()
                null
            }
            else -> {
                decode(file, email)
            }
        }
    }

    private fun decode(file: File, email: String): Bitmap? {
        // The cached PNG is already circular, so masking it again on read is harmless.
        val bitmap =
            runCatching { FileInputStream(file).use { BitmapFactory.decodeStream(it) } }
                .onFailure { Logger.printDebug { "Could not read cached avatar: ${it.message}" } }
                .getOrNull()
                ?.let(AvatarDownload::makeCircular)
        if (bitmap != null && AvatarDownload.isDefaultSilhouette(bitmap)) {
            Logger.printInfo { "$email cached avatar is default blue silhouette, deleting file" }
            file.delete()
            return null
        }
        return bitmap
    }

    private fun write(activity: Activity, email: String, bitmap: Bitmap) {
        if (AvatarDownload.isDefaultSilhouette(bitmap)) return
        memory.put(email.lowercase(), bitmap)
        val file = cacheFile(activity, email)
        Utils.runOnBackgroundThread {
            runCatching {
                    FileOutputStream(file).use {
                        bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it)
                    }
                }
                .onFailure { Logger.printDebug { "Could not cache avatar: ${it.message}" } }
        }
    }

    private fun cacheFile(activity: Activity, email: String): File =
        File(activity.cacheDir, CACHE_FILE_PREFIX + emailHash(email) + ".png")
}
