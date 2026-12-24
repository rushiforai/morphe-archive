package app.morphe.extension.shared.patches

import android.app.Activity
import android.content.Context
import android.os.Process
import app.morphe.extension.shared.Logger
import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Seeds Photos' on-device editing models (MDD groups) from Google's CDN and keeps the MDD manifests
 * in shared_prefs pointing at them, so editing tools work without waiting for MDD.
 */
object PhotosModelSeeder {
    private const val PREFS_NAME = "morphe_settings"
    private const val PREF_KEY_AUTO_DOWNLOAD_MODELS = "morphe_ai_models_auto_download"

    // Fast enough to finish quickly, low enough not to starve photo sync.
    private const val DOWNLOAD_PARALLELISM = 3

    private val lock = Any()
    private val phase = AtomicReference(SeedPhase.UNSEEDED)
    private val crashGuardInstalled = AtomicBoolean(false)

    private val excluded: Set<String> by lazy { excludedGroups(GpuTier.gpuClass) }

    private val catalog: ModelCatalog by lazy {
        ModelCatalog.parse(MddManifests.MANIFESTS, excluded, AndroidBase64)
    }

    private enum class SeedPhase {
        UNSEEDED,
        DOWNLOADING,

        /** Downloading, but auto-download was paused: queued files are skipped. */
        CANCELLING,
        SEEDED,
    }

    @Suppress("FunctionOnlyReturningConstant") // the patch replaces the body
    @JvmStatic
    fun isPatchIncluded(): Boolean = false

    @Suppress("FunctionOnlyReturningConstant") // the patch returns its bypass option instead
    @JvmStatic
    fun isBypassAutoDownload(): Boolean = false

    /** Called from HomeActivity.onCreate. */
    @JvmStatic
    fun enableAndEnsureSeeded(context: Context?) {
        if (context == null) {
            return
        }
        val app = context.applicationContext ?: context
        installMddCrashGuard()
        // On the calling thread so the manifests exist before MDD's background threads read them.
        runCatching { ensureManifestsFast(app) }
            .onFailure { Logger.printInfo { "PhotosModelSeeder: ensureManifestsFast failed: $it" } }
        background("PhotosModelSeederInit") { ensureSeeded(app) }
    }

    @JvmStatic
    fun showModelManagerDialog(activity: Activity?) {
        ModelManagerDialog.show(activity)
    }

    internal fun autoDownload(context: Context): AutoDownload {
        val fallback = !isBypassAutoDownload()
        val enabled =
            runCatching {
                    context
                        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .getBoolean(PREF_KEY_AUTO_DOWNLOAD_MODELS, fallback)
                }
                .getOrDefault(fallback)
        return if (enabled) AutoDownload.ON else AutoDownload.PAUSED
    }

    /** Saves the setting; pausing stops a running download. Touches the disk. */
    internal fun setAutoDownload(context: Context, setting: AutoDownload) {
        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(PREF_KEY_AUTO_DOWNLOAD_MODELS, setting == AutoDownload.ON)
            .apply()
        when (setting) {
            AutoDownload.ON -> {
                phase.compareAndSet(SeedPhase.CANCELLING, SeedPhase.DOWNLOADING)
            }
            AutoDownload.PAUSED -> {
                phase.compareAndSet(SeedPhase.DOWNLOADING, SeedPhase.CANCELLING)
                val files = ModelFiles(context)
                if (files.installedCount(catalog) == 0) {
                    CdnAssetDownloader.unlockOwnerDirectory(files.modelsDir)
                }
            }
        }
    }

    /** Deletes all cached models and pauses auto-download; returns the bytes freed. */
    internal fun deleteCachedModels(context: Context): Long {
        setAutoDownload(context, AutoDownload.PAUSED)
        phase.set(SeedPhase.UNSEEDED)
        val freed = ModelFiles(context).deleteModels()
        Logger.printInfo {
            "PhotosModelSeeder: Deleted cached AI models (${formatStorageBytes(freed)} freed)"
        }
        return freed
    }

    internal fun snapshot(context: Context): ModelSnapshot {
        val files = ModelFiles(context)
        return ModelSnapshot(
            expected = catalog.expectedCount,
            installed = files.installedCount(catalog),
            hasEmptyFiles = files.hasEmptyFiles(catalog),
            cachedBytes = files.cachedBytes(),
            autoDownload = autoDownload(context),
            groups = catalog.groups.map { (name, entries) -> files.groupStatus(name, entries) },
        )
    }

    /** Downloads every model of one group; true when all arrived. */
    internal fun downloadGroup(context: Context, groupName: String): Boolean {
        val entries = catalog.groups[groupName].orEmpty()
        if (entries.isEmpty()) {
            Logger.printInfo { "PhotosModelSeeder: No models found for group $groupName" }
            return false
        }
        val files = ModelFiles(context)
        files.modelsDir.mkdirs()
        Logger.printInfo { "PhotosModelSeeder: Downloading ${entries.size} models for $groupName" }
        CdnAssetDownloader.unlockDirectory(files.modelsDir)
        val results = entries.map {
            CdnAssetDownloader.download(it.url, files.model(it.filename), it.sha)
        }
        CdnAssetDownloader.lockDirectory(files.modelsDir)
        return results.all { it }
    }

    /**
     * Verifies every model's SHA-1, downloads the missing and corrupt ones, and rewrites the
     * manifests. Returns whether every model is healthy afterwards.
     */
    internal fun repairAll(context: Context, onProgress: (String) -> Unit): Boolean {
        val files = ModelFiles(context)
        files.modelsDir.mkdirs()
        CdnAssetDownloader.unlockDirectory(files.modelsDir)
        CdnAssetDownloader.unlockOwnerDirectory(files.prefsDir)
        val expected = catalog.fileToSha.entries.toList()
        val broken = expected.mapIndexedNotNull { index, (name, sha) ->
            onProgress("Verifying models (${index + 1}/${expected.size})...")
            val file = files.model(name)
            if (isHealthy(file, sha)) {
                null
            } else {
                file.delete()
                name
            }
        }
        broken.forEachIndexed { index, name ->
            onProgress("Downloading models (${index + 1}/${broken.size})...")
            catalog.fileToUrl[name]?.let {
                CdnAssetDownloader.download(it, files.model(name), catalog.fileToSha[name])
            }
        }
        files.injectManifests(excluded)
        CdnAssetDownloader.lockDirectory(files.modelsDir)
        phase.set(SeedPhase.SEEDED)
        return expected.isNotEmpty() &&
            expected.all { (name, sha) -> isHealthy(files.model(name), sha) }
    }

    private fun isHealthy(file: File, sha: String): Boolean =
        file.length() > 0 && sha.equals(CdnAssetDownloader.calculateSha1(file), ignoreCase = true)

    private fun installMddCrashGuard() {
        if (!crashGuardInstalled.compareAndSet(false, true)) {
            return
        }
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            if (isMddOrModelException(thread.name, throwable)) {
                Logger.printInfo {
                    "MddCrashGuard: Suppressed fatal MDD exception on thread [${thread.name}]: " +
                        throwable
                }
            } else {
                previous?.uncaughtException(thread, throwable)
            }
        }
        Logger.printInfo { "PhotosModelSeeder: MDD thread crash guard installed" }
    }

    private fun ensureManifestsFast(context: Context) {
        if (!isPhotos(context)) {
            return
        }
        val files = ModelFiles(context)
        files.purgeGpuModels()
        // With auto-download off and nothing cached, stock on-demand MDD stays untouched.
        if (autoDownload(context) == AutoDownload.PAUSED && files.installedCount(catalog) == 0) {
            CdnAssetDownloader.unlockOwnerDirectory(files.modelsDir)
            return
        }
        val status = files.manifestStatus()
        if (!status.isComplete) {
            Logger.printInfo { "PhotosModelSeeder: Incomplete manifests $status. Injecting now." }
            CdnAssetDownloader.unlockOwnerDirectory(files.prefsDir)
            files.injectManifests(excluded)
        }
    }

    private fun ensureSeeded(context: Context) {
        if (!isPhotos(context) || phase.get() == SeedPhase.SEEDED) {
            return
        }
        synchronized(lock) {
            if (phase.get() != SeedPhase.SEEDED) {
                runCatching { seed(context) }
                    .onFailure {
                        Logger.printInfo { "PhotosModelSeeder: Failed in ensureSeeded: $it" }
                    }
            }
        }
    }

    private fun seed(context: Context) {
        val files = ModelFiles(context)
        files.purgeGpuModels()
        val installed = files.installedCount(catalog)
        if (autoDownload(context) == AutoDownload.PAUSED) {
            Logger.printInfo { "PhotosModelSeeder: Auto-download is off; skipping model download." }
            if (installed == 0) {
                CdnAssetDownloader.unlockOwnerDirectory(files.modelsDir)
            }
            return
        }
        val status = files.manifestStatus()
        if (!status.isComplete) {
            CdnAssetDownloader.unlockOwnerDirectory(files.prefsDir)
            files.injectManifests(excluded)
        }
        val expected = catalog.expectedCount
        val hasEmpty = files.hasEmptyFiles(catalog)
        Logger.printInfo {
            "PhotosModelSeeder: ${context.packageName}: models=$installed, expected=$expected, " +
                "manifests=$status, hasEmptyFiles=$hasEmpty"
        }
        val allInstalled = expected > 0 && installed >= expected
        if (allInstalled && status.isComplete && !hasEmpty) {
            phase.set(SeedPhase.SEEDED)
        } else {
            startDownload(files)
        }
    }

    private fun startDownload(files: ModelFiles) {
        if (!phase.compareAndSet(SeedPhase.UNSEEDED, SeedPhase.DOWNLOADING)) {
            return
        }
        background("PhotosModelCoordinator") {
            val seeded =
                runCatching { downloadAll(files) }
                    .onFailure { Logger.printInfo { "PhotosModelSeeder: Download failed: $it" } }
                    .getOrDefault(false)
            phase.updateAndGet { current ->
                when (current) {
                    SeedPhase.DOWNLOADING -> if (seeded) SeedPhase.SEEDED else SeedPhase.UNSEEDED
                    SeedPhase.CANCELLING -> SeedPhase.UNSEEDED
                    // A delete or repair meanwhile has already set the phase; keep theirs.
                    SeedPhase.UNSEEDED,
                    SeedPhase.SEEDED -> current
                }
            }
        }
    }

    private fun downloadAll(files: ModelFiles): Boolean {
        val entries = catalog.urlToFile.entries.toList()
        if (entries.isEmpty()) {
            Logger.printInfo { "PhotosModelSeeder: Manifest parser found no models" }
            return false
        }
        files.modelsDir.mkdirs()
        files.prefsDir.mkdirs()
        CdnAssetDownloader.unlockDirectory(files.modelsDir)
        CdnAssetDownloader.unlockOwnerDirectory(files.prefsDir)
        Logger.printInfo {
            "PhotosModelSeeder: Downloading ${entries.size} models, $DOWNLOAD_PARALLELISM at a time"
        }
        val pool =
            Executors.newFixedThreadPool(DOWNLOAD_PARALLELISM) { task ->
                Thread(task, "PhotosModelDL").apply {
                    priority = Thread.MIN_PRIORITY
                    isDaemon = true
                }
            }
        val downloaded =
            try {
                pool
                    .invokeAll(
                        entries.map { (url, name) -> Callable { downloadOne(files, url, name) } }
                    )
                    .count { it.get() }
            } finally {
                pool.shutdown()
            }
        val cancelled = phase.get() == SeedPhase.CANCELLING
        val complete = !cancelled && downloaded >= entries.size
        when {
            complete -> {
                files.injectManifests(excluded)
                CdnAssetDownloader.lockDirectory(files.modelsDir)
                Logger.printInfo {
                    "PhotosModelSeeder: All $downloaded models downloaded and seeded."
                }
            }
            cancelled -> {
                Logger.printInfo {
                    "PhotosModelSeeder: Download stopped: auto-download turned off."
                }
            }
            else -> {
                Logger.printInfo {
                    "PhotosModelSeeder: Downloaded $downloaded of ${entries.size} models."
                }
            }
        }
        return complete
    }

    private fun downloadOne(files: ModelFiles, url: String, name: String): Boolean {
        if (phase.get() == SeedPhase.CANCELLING) {
            return false
        }
        Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
        val ok = CdnAssetDownloader.download(url, files.model(name), catalog.fileToSha[name])
        if (!ok) {
            Logger.printInfo { "PhotosModelSeeder: Failed to download $name" }
        }
        return ok
    }

    private fun isPhotos(context: Context): Boolean = context.packageName.contains("photos")

    private fun background(name: String, work: () -> Unit) {
        Thread(
                {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
                    work()
                },
                name,
            )
            .apply { priority = Thread.MIN_PRIORITY }
            .start()
    }
}
