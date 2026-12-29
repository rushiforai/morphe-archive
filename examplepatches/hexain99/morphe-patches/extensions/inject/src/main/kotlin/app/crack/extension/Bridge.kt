package app.crack.extension

import android.net.Uri
import android.util.Base64
import android.util.Log
import com.facebook.react.common.annotations.FrameworkAPI
import com.facebook.react.modules.systeminfo.ReactNativeVersion
import com.facebook.react.turbomodule.core.CallInvokerHolderImpl
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors
import javax.crypto.Cipher
import kotlin.math.abs

/**
 * Lets injected JavaScript call Kotlin, as `palace.native`.
 *
 * `palace.native` is CrackBridge, a Nitro module that the extension's native library,
 * `libpalace.so`, registers with the app's Nitro Modules and puts on
 * `globalThis.__palaceNative` in each React instance's runtime, before the Palace runtime
 * runs. Its methods are those of `nitro/src/CrackBridge.nitro.ts`, and each calls the static
 * method of the same name here, with strings as `String`, numbers as `Double`,
 * ArrayBuffers as `ByteArray`, and SQLite values as `Any?`. A method that answers a
 * Promise runs on a background thread, through [execute]; the others run on the JS thread.
 * What a method throws reaches JavaScript as an Error holding [describe].
 *
 * The native library finds these methods by name and JVM signature, so each is `@JvmStatic` and
 * keeps the types `HybridCrackBridge.cpp` names.
 */
@Suppress("unused")
@OptIn(FrameworkAPI::class)
internal object Bridge {
    private const val TAG = "CrackInject"
    private const val LIBRARY = "palace"

    private val executor = Executors.newCachedThreadPool()

    /**
     * Installs `globalThis.__palaceNative` in the runtime of the React instance whose
     * JavaScript call invoker this is. The install is queued on the JS thread, ahead of every script
     * loaded after this call. Without it the app still runs, and `palace.native` throws.
     */
    @Synchronized
    fun install(jsCallInvokerHolder: CallInvokerHolderImpl) {
        try {
            System.loadLibrary(LIBRARY)
            val version = ReactNativeVersion.VERSION
            installNative(jsCallInvokerHolder, "${version["major"]}.${version["minor"]}")
        } catch (t: Throwable) {
            Log.e(TAG, "Cannot install palace.native", t)
        }
    }

    /** Throws when the library is built for another React Native than `major.minor`, or another Nitro Modules than the app's. */
    @JvmStatic
    private external fun installNative(jsCallInvokerHolder: CallInvokerHolderImpl, reactNativeVersion: String)

    /** Runs a task of the native library's and frees it. Call it exactly once per task. */
    @JvmStatic
    private external fun runTask(task: Long)

    /** Called by the native library on the JS thread. Runs the task on a background thread. */
    @JvmStatic
    fun execute(task: Long) {
        executor.execute { runTask(task) }
    }

    /** Called by the native library with what a method threw. Answers what JavaScript's Error says: the stack trace. */
    @JvmStatic
    fun describe(t: Throwable): String {
        Log.e(TAG, "A native method failed", t)
        return t.stackTraceToString()
    }

    // region CrackBridge's methods

    @JvmStatic
    fun log(message: String) {
        Log.i(TAG, "[JS] $message")
    }

    @JvmStatic
    fun fileExists(path: String): Boolean = file(path).exists()

    @JvmStatic
    fun readFile(path: String): String = file(path).readText()

    @JvmStatic
    fun writeFile(path: String, text: String) {
        val file = file(path)
        file.parentFile?.mkdirs()
        // Write a temporary file and rename it, so a crash mid-write never leaves half a file.
        val temp = File("${file.path}.tmp")
        temp.writeText(text)
        if (!temp.renameTo(file)) throw IOException("Cannot replace $file")
    }

    @JvmStatic
    fun appendFile(path: String, text: String) {
        val file = file(path)
        file.parentFile?.mkdirs()
        file.appendText(text)
    }

    @JvmStatic
    fun deleteFile(path: String): Boolean = file(path).delete()

    @JvmStatic
    fun listFiles(path: String): Array<String>? = file(path).list()?.apply { sort() }

    @JvmStatic
    fun saveTextToDownloads(name: String, text: String, mimeType: String): String = DownloadMethods.saveText(name, text, mimeType).place

    /** Answers the saved file's place, then its content URI. */
    @JvmStatic
    fun moveFileToDownloads(path: String, name: String, mimeType: String): Array<String> {
        val saved = DownloadMethods.moveFile(file(path), name, mimeType)
        return arrayOf(saved.place, saved.uri.toString())
    }

    @JvmStatic
    fun openFile(uri: String, mimeType: String) = DownloadMethods.open(Uri.parse(uri), mimeType)

    @JvmStatic
    fun shareFile(uri: String, mimeType: String) = DownloadMethods.share(Uri.parse(uri), mimeType)

    @JvmStatic
    fun bytecodeVersion(): Int = UrlPlugins.bytecodeVersion()

    @JvmStatic
    fun downloadPlugin(url: String, sha256: String, id: String): Int = UrlPlugins.download(url, sha256, id)

    @JvmStatic
    fun runPlugin(id: String) = UrlPlugins.run(id)

    @JvmStatic
    fun hideRecents(hide: Boolean) = RecentsMethods.setHide(hide)

    @JvmStatic
    fun utf8Encode(text: String): ByteArray = text.encodeToByteArray()

    @JvmStatic
    fun utf8Decode(bytes: ByteArray): String = bytes.decodeToString()

    @JvmStatic
    fun base64Encode(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

    @JvmStatic
    fun base64Decode(text: String): ByteArray = Base64.decode(text, Base64.DEFAULT)

    @JvmStatic
    fun randomBytes(count: Double): ByteArray = BinaryMethods.randomBytes(integer(count))

    @JvmStatic
    fun sha256(bytes: ByteArray): ByteArray = BinaryMethods.sha256(bytes)

    @JvmStatic
    fun sha256Sync(bytes: ByteArray): ByteArray = BinaryMethods.sha256(bytes)

    @JvmStatic
    fun hmacSha256Sync(key: ByteArray, data: ByteArray): ByteArray = BinaryMethods.hmacSha256(key, data)

    @JvmStatic
    fun pbkdf2Sha256(password: ByteArray, salt: ByteArray, iterations: Double, keyBytes: Double): ByteArray =
        BinaryMethods.pbkdf2Sha256(password, salt, integer(iterations), integer(keyBytes))

    @JvmStatic
    fun aesGcmEncrypt(key: ByteArray, iv: ByteArray, data: ByteArray): ByteArray = BinaryMethods.aesGcm(Cipher.ENCRYPT_MODE, key, iv, data)

    @JvmStatic
    fun aesGcmDecrypt(key: ByteArray, iv: ByteArray, data: ByteArray): ByteArray = BinaryMethods.aesGcm(Cipher.DECRYPT_MODE, key, iv, data)

    @JvmStatic
    fun scrypt(password: ByteArray, salt: ByteArray, n: Double, r: Double, p: Double, keyBytes: Double): ByteArray =
        BinaryMethods.scrypt(password, salt, integer(n), integer(r), integer(p), integer(keyBytes))

    @JvmStatic
    fun chaCha20Poly1305Encrypt(key: ByteArray, nonce: ByteArray, data: ByteArray): ByteArray = BinaryMethods.chaCha20Poly1305(true, key, nonce, data)

    @JvmStatic
    fun chaCha20Poly1305Decrypt(key: ByteArray, nonce: ByteArray, data: ByteArray): ByteArray = BinaryMethods.chaCha20Poly1305(false, key, nonce, data)

    @JvmStatic
    fun gzip(bytes: ByteArray): ByteArray = BinaryMethods.gzip(bytes)

    @JvmStatic
    fun gunzip(bytes: ByteArray): ByteArray = BinaryMethods.gunzip(bytes)

    /** Answers the column names, an `Array<String>`, then the rows, an `Array<Array<Any?>>`. */
    @JvmStatic
    fun dbQuery(id: String, sql: String, args: Array<Any?>, transaction: Double): Array<Any> =
        DatabaseMethods.query(id, sql, args, transaction(transaction))

    /** Runs each statement of [sql] with the arguments at its index in [args]. */
    @JvmStatic
    fun dbExecute(id: String, sql: Array<String>, args: Array<Array<Any?>>, transaction: Double): Double =
        DatabaseMethods.execute(id, sql, args, transaction(transaction))

    @JvmStatic
    fun dbBegin(id: String): Double = DatabaseMethods.begin(id)

    @JvmStatic
    fun dbCommit(id: String, transaction: Double) = DatabaseMethods.commit(id, transaction(transaction))

    @JvmStatic
    fun dbRollback(id: String, transaction: Double) = DatabaseMethods.rollback(id, transaction(transaction))

    @JvmStatic
    fun holdBackground(id: String, title: String): Boolean = BackgroundService.hold(id, title)

    @JvmStatic
    fun setBackgroundProgress(id: String, text: String, done: Double, total: Double) =
        BackgroundService.setProgress(id, text, maxOf(0.0, done).toInt(), maxOf(0.0, total).toInt())

    @JvmStatic
    fun setBackgroundLink(id: String, link: String) = BackgroundService.setLink(id, link)

    @JvmStatic
    fun releaseBackground(id: String) = BackgroundService.release(id)

    @JvmStatic
    fun ignoresBatteryOptimizations(): Boolean = BackgroundService.ignoresBatteryOptimizations()

    @JvmStatic
    fun requestIgnoreBatteryOptimizations() = BackgroundService.requestIgnoreBatteryOptimizations()

    @JvmStatic
    fun embedAvailable(): Boolean = EmbedMethods.available()

    /** Answers the names of the pack's whole files, an `Array<String>`, then their sizes in bytes, a `DoubleArray`. */
    @JvmStatic
    fun embedFiles(pack: String): Array<Any> = EmbedMethods.files(pack)

    @JvmStatic
    fun embedDownload(url: String, pack: String, file: String, sha256: String) = EmbedMethods.download(url, pack, file, sha256)

    /** Answers the bytes done and the total, or null when no download of the file runs. */
    @JvmStatic
    fun embedProgress(pack: String, file: String): DoubleArray? = EmbedMethods.progress(pack, file)

    @JvmStatic
    fun embedCancel(pack: String, file: String) = EmbedMethods.cancel(pack, file)

    @JvmStatic
    fun embedRemove(pack: String) = EmbedMethods.remove(pack)

    @JvmStatic
    fun embedLoad(pack: String) = EmbedMethods.loadPack(pack)

    @JvmStatic
    fun embedUnload() = EmbedMethods.unload()

    @JvmStatic
    fun embedText(pack: String, text: String): FloatArray = EmbedMethods.embedText(pack, text)

    // endregion

    /** JavaScript numbers arrive as doubles. */
    private fun integer(number: Double): Int {
        require(number == Math.rint(number) && abs(number) <= Int.MAX_VALUE) { "Not an integer: $number" }
        return number.toInt()
    }

    private fun transaction(number: Double): Long {
        require(number == Math.rint(number) && number >= 0 && number < DatabaseMethods.MAX_SAFE_INTEGER) { "Not a transaction number: $number" }
        return number.toLong()
    }

    /** A relative path is resolved against the app's files directory. */
    private fun file(path: String): File {
        val file = File(path)
        return if (file.isAbsolute) file else File(ScriptLoader.context.filesDir, file.path)
    }
}
