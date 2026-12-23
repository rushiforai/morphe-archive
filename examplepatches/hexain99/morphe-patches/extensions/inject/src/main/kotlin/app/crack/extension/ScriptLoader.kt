package app.crack.extension

import android.content.Context
import android.util.Log
import com.facebook.react.bridge.JSBundleLoaderDelegate
import com.facebook.react.common.annotations.FrameworkAPI
import com.facebook.react.turbomodule.core.CallInvokerHolderImpl
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Runs extra JavaScript in Crack's Hermes runtime right before Crack's own bundle,
 * the way Revenge's script loader does for Discord.
 *
 * The patch calls [onApplicationCreate] from `MainApplication.onCreate()`, and
 * [beforeBundle] at the start of `loadScriptFromAssets` and `loadScriptFromFile`
 * of the `JSBundleLoaderDelegate` that `ReactInstance.loadJSBundle` creates, with that
 * instance's JavaScript call invoker.
 * Scripts run in this order, each through the same delegate, so React Native queues them on the
 * JS thread ahead of Crack's bundle:
 *
 * 1. The Palace runtime, `assets/crack-inject/palace.hbc`. It defines `globalThis.palace`.
 * 2. Every chunk in `assets/crack-inject/chunks/`: code that several plugins share, built once.
 *    A chunk only registers with `palace.chunks` and runs when a plugin first requires it.
 * 3. Every Palace plugin other patches embed in `assets/crack-inject/plugins/`, sorted by name.
 * 4. Every enabled plugin the user installed from a URL ([UrlPlugins]), in the order of its index.
 * 5. Every file in `files/crack-inject/preloads/`, sorted by name.
 * 6. With a bundle URL in the patch, the bundle downloaded from it, cached at
 *    `cache/crack-inject/bundle.js`.
 * 7. Otherwise, the bundle the patch embedded at `assets/crack-inject/bundle.js`.
 *
 * A script may be JavaScript source or Hermes bytecode.
 */
@Suppress("unused")
@OptIn(FrameworkAPI::class)
object ScriptLoader {
    private const val TAG = "CrackInject"
    private const val ASSET_PALACE = "crack-inject/palace.hbc"
    private const val ASSET_CHUNKS = "crack-inject/chunks"
    private const val ASSET_PLUGINS = "crack-inject/plugins"
    private const val ASSET_BUNDLE = "crack-inject/bundle.js"
    private const val DOWNLOAD_TIMEOUT_MS = 10_000
    private const val CACHED_DOWNLOAD_TIMEOUT_MS = 5_000

    internal lateinit var context: Context
        private set
    private var download: Thread? = null

    /** True while this object runs scripts through the delegate, whose hook calls back in here. */
    private var injecting = false

    /**
     * The delegate of the React instance that loaded a bundle last, for [runNow]. It holds
     * that instance, which the app keeps for as long as it runs or until it reloads into a new one.
     */
    @Volatile
    private var liveDelegate: JSBundleLoaderDelegate? = null

    /** The patch replaces this with the bundle URL option. */
    @JvmStatic
    private fun bundleUrl(): String = ""

    @JvmStatic
    fun onApplicationCreate(appContext: Context) {
        context = appContext.applicationContext ?: appContext
        val url = bundleUrl()
        if (url.isEmpty()) return

        // Start as soon as there is a context, so a new bundle can run in this launch.
        download = Thread({ downloadBundle(url) }, "CrackInject-download").also { it.start() }
    }

    @JvmStatic
    fun beforeBundle(delegate: JSBundleLoaderDelegate, jsCallInvokerHolder: CallInvokerHolderImpl) {
        if (injecting) return
        if (!::context.isInitialized) {
            Log.e(TAG, "No context, skipping injection")
            return
        }

        injecting = true
        try {
            // palace.native's Nitro module, which the Palace runtime looks for.
            Bridge.install(jsCallInvokerHolder)
            // Defines globalThis.palace for the scripts that follow.
            runAsset(delegate, ASSET_PALACE)
            runAssets(delegate, ASSET_CHUNKS)
            runAssets(delegate, ASSET_PLUGINS)
            for (plugin in UrlPlugins.enabled()) runFile(delegate, plugin)

            val preloads = File(context.filesDir, "crack-inject/preloads").listFiles { file -> file.isFile }
            if (preloads != null) {
                preloads.sort()
                for (preload in preloads) runFile(delegate, preload)
            }

            val bundle = cachedBundle()
            awaitDownload(if (bundle.isFile) CACHED_DOWNLOAD_TIMEOUT_MS else DOWNLOAD_TIMEOUT_MS)
            // The cache outlives an update to a build that has no bundle URL.
            if (bundleUrl().isNotEmpty() && bundle.isFile) {
                runFile(delegate, bundle)
            } else if (hasAsset(ASSET_BUNDLE)) {
                runAsset(delegate, ASSET_BUNDLE)
            }
        } catch (t: Throwable) {
            // Never stop Crack's own bundle from loading.
            Log.e(TAG, "Injection failed", t)
        } finally {
            injecting = false
            liveDelegate = delegate
        }
    }

    /**
     * Runs a script in the running app, after Crack's bundle. React Native queues it on the JS
     * thread, so this returns before the script ran.
     *
     * `loadScriptFromFile` would also make the script's path the app's source URL, which
     * React Native resolves a downloaded bundle's images against. `loadSplitBundleFromFile`
     * only loads the file.
     */
    internal fun runNow(file: File) {
        val delegate = checkNotNull(liveDelegate) { "No bundle has loaded yet" }
        Log.i(TAG, "Running $file in the running app")
        delegate.loadSplitBundleFromFile(file.absolutePath, file.absolutePath)
    }

    private fun runFile(delegate: JSBundleLoaderDelegate, file: File) {
        Log.i(TAG, "Running $file")
        delegate.loadScriptFromFile(file.absolutePath, file.absolutePath, false)
    }

    private fun runAsset(delegate: JSBundleLoaderDelegate, name: String) {
        Log.i(TAG, "Running assets://$name")
        delegate.loadScriptFromAssets(context.assets, "assets://$name", false)
    }

    /** Runs every script in an assets directory, sorted by name. */
    private fun runAssets(delegate: JSBundleLoaderDelegate, directory: String) {
        val names = context.assets.list(directory) ?: return
        names.sort()
        for (name in names) runAsset(delegate, "$directory/$name")
    }

    private fun hasAsset(name: String): Boolean = try {
        context.assets.open(name).close()
        true
    } catch (e: IOException) {
        false
    }

    private fun cachedBundle() = File(context.cacheDir, "crack-inject/bundle.js")

    private fun awaitDownload(timeoutMs: Int) {
        val thread = download ?: return
        try {
            thread.join(timeoutMs.toLong())
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        if (thread.isAlive) Log.w(TAG, "Bundle download timed out, using what is on disk")
    }

    /** Downloads the bundle with a conditional GET, so an unchanged bundle costs one 304 response. */
    private fun downloadBundle(url: String) {
        val bundle = cachedBundle()
        val directory = bundle.parentFile!!
        val etag = File(directory, "bundle.etag")
        var connection: HttpURLConnection? = null
        try {
            directory.mkdirs()
            connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = DOWNLOAD_TIMEOUT_MS
            connection.readTimeout = DOWNLOAD_TIMEOUT_MS
            if (bundle.isFile && etag.isFile) {
                connection.setRequestProperty("If-None-Match", etag.readText())
            }

            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED) {
                Log.i(TAG, "Bundle is up to date")
                return
            }
            if (code != HttpURLConnection.HTTP_OK) {
                Log.e(TAG, "Bundle download failed with HTTP $code")
                return
            }
            // A sign-in or error page can answer 200 too, and Crack crashes when it runs one.
            if (connection.contentType.orEmpty().startsWith("text/html", ignoreCase = true)) {
                Log.e(TAG, "Bundle download failed: ${connection.url.host} answered with a web page")
                return
            }

            // Write to a temporary file so a cut-off download never replaces a working bundle.
            val temp = File(directory, "bundle.js.tmp")
            connection.inputStream.use { input -> temp.outputStream().use { output -> input.copyTo(output, 64 * 1024) } }
            if (!temp.renameTo(bundle)) throw IOException("Cannot replace $bundle")

            val newEtag = connection.getHeaderField("ETag")
            if (newEtag != null) {
                etag.writeText(newEtag)
            } else {
                etag.delete()
            }
            Log.i(TAG, "Downloaded bundle from $url")
        } catch (e: Exception) {
            Log.e(TAG, "Bundle download failed", e)
        } finally {
            connection?.disconnect()
        }
    }
}
