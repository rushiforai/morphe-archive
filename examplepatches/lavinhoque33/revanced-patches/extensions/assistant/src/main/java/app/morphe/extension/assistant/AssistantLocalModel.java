/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.assistant;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Process;
import android.os.storage.StorageManager;
import android.text.format.Formatter;

import androidx.annotation.Nullable;

import com.google.ai.edge.litertlm.Backend;
import com.google.ai.edge.litertlm.EmbeddingEngine;
import com.google.ai.edge.litertlm.EmbeddingEngineConfig;
import com.google.ai.edge.litertlm.EmbeddingOptions;
import com.google.ai.edge.litertlm.Engine;
import com.google.ai.edge.litertlm.InputData;
import com.google.ai.edge.litertlm.LiteRtLmJniException;
import com.google.ai.edge.litertlm.LogSeverity;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.settings.search.AiSearchAvailability;

/**
 * Search that finds settings by meaning, for phones without Gemini Nano. An embedding model the
 * user downloads turns each setting and each query into a vector, run with LiteRT-LM, and the
 * settings with the closest vectors are the results. The LiteRT-LM native library is
 * downloaded with the model, so it adds nothing to the app for users who never download it.
 */
final class AssistantLocalModel {

    /**
     * A file to download, checked against its SHA-256.
     *
     * @param libraryName Native library to take out of the downloaded AAR, or null if the file is used as is.
     */
    private record DownloadFile(String url, String fileName, long sizeBytes, String sha256,
                                @Nullable String libraryName) {

        boolean isLibrary() {
            return libraryName != null;
        }
    }

    private static final String MAVEN_URL = "https://dl.google.com/android/maven2/";

    /**
     * LiteRT-LM of the same version as the Java classes the extension is built with
     * (litertlm in libs.versions.toml). Its native library includes the LiteRT runtime.
     */
    private static final DownloadFile LITERT_LM_LIBRARY = new DownloadFile(
            MAVEN_URL + "com/google/ai/edge/litertlm/litertlm-android/0.19.1/litertlm-android-0.19.1.aar",
            "litertlm-android-0.19.1.aar",
            21_200_360L,
            "341f66349ac962e0b6733b8da419b045a4834fca2f7db0bd13e049ce1cfcca72",
            "liblitertlm_jni.so");

    /**
     * Ungated Apache 2.0 model of the LiteRT community, pinned to a revision and checked against
     * the SHA-256 Hugging Face lists for the file. It knows many languages.
     */
    private static final DownloadFile MODEL = new DownloadFile(
            "https://huggingface.co/litert-community/embeddinggemma-2-text-270m-litert-lm/resolve/"
                    + "9be6e8b90982095dc05c2bd162e4b954ee4dbac7/embeddinggemma-2-text-270m.litertlm",
            "embeddinggemma-2-text-270m.litertlm",
            164_626_432L,
            "2d079ee2f6f066b1f368e8d7c819f55214eaef1d0513b312321901f30ab286fb",
            null);

    private static final DownloadFile[] DOWNLOAD_FILES = {LITERT_LM_LIBRARY, MODEL};

    // Hashes of the exact JNI entries from the pinned AAR, not just the enclosing archive.
    private static final AssistantModelFiles.Pin ARM64_NATIVE = new AssistantModelFiles.Pin(
            22_692_856, "1b2a020e948136e5560703ab85600d0b6bc39e34223f6c0fa6fb30d454316bd5");
    private static final AssistantModelFiles.Pin X86_64_NATIVE = new AssistantModelFiles.Pin(
            26_863_584, "b601eb08ed1843da1813460ed4e7db9caff5ba5606b5d26fed9c8ba14183f1e5");
    private static final AssistantModelFiles.Pin MODEL_PIN = new AssistantModelFiles.Pin(MODEL.sizeBytes, MODEL.sha256);

    /**
     * Saved once everything is downloaded. Changes when any download file changes, so an older
     * download is replaced.
     */
    private static final String INSTALL_ID = "embeddinggemma-2-text-270m/litertlm-0.19.1";

    /**
     * A setting to find. The text is what the model reads, and the key is given back in results.
     */
    record SearchDocument(String key, String text) {
    }

    record SearchHit(String key, float score) {
    }

    interface DownloadListener {
        void onProgress(int percent);

        void onVerifying();

        void onCompleted();

        /**
         * @param message Error text to show, or null if the user canceled.
         */
        void onFailed(@Nullable String message);
    }

    interface PrepareListener {
        /**
         * Called while settings are added to the index the first time.
         */
        void onProgress(int percent);

        /**
         * Search is ready.
         */
        void onReady();

        void onFailed();
    }

    interface SearchListener {
        /**
         * @param hits Best first.
         */
        void onResults(List<SearchHit> hits);

        void onError();
    }

    private static final StringSetting INSTALLED_MODEL =
            new StringSetting("morphe_settings_assistant_local_model", "", false, false);

    private static final String MODELS_DIRECTORY = "assistant_models";
    private static final String INDEX_FILE = "assistant_search_index.bin";
    private static final int INDEX_FILE_VERSION = 2;
    /**
     * New vectors are saved after this many, so indexing that is cut short does not start over.
     */
    private static final int INDEX_SAVE_INTERVAL = 100;
    private static final String PARTIAL_SUFFIX = ".part";
    /**
     * Room for the unpacked native library and for the phone to keep working.
     */
    private static final long FREE_SPACE_RESERVE_BYTES = 100L * 1024 * 1024;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 8;
    private static final int MAX_SEARCH_HITS = 20;
    private static final int MAX_BUILTIN_HITS = 3;

    private static final ExecutorService DOWNLOAD_EXECUTOR =
            Executors.newSingleThreadExecutor(runnable -> newDaemonThread(runnable, "assistant-download"));
    /**
     * Loading the libraries, engine creation, indexing and searches run here, one at a time.
     */
    private static final ExecutorService ENGINE_EXECUTOR =
            Executors.newSingleThreadExecutor(runnable -> newDaemonThread(runnable, "assistant-model"));

    // Download state. Written on the download thread, read on the main thread.
    private static volatile boolean downloading;
    private static volatile boolean downloadCancelRequested;
    @Nullable
    private static volatile HttpURLConnection downloadConnection;
    private static volatile int downloadPercent = -1;
    private static volatile boolean downloadVerifying;
    private static boolean deleting;
    private static int installGeneration;
    @Nullable
    private static DownloadListener downloadListener;

    // Search state. Only used on the main thread.
    private static boolean searchReady;
    private static boolean searchPreparing;
    private static boolean searchFailed;
    private static int searchPreparePercent = -1;
    /**
     * Changed by {@link #resetSearch()}, so a preparation started before it is ignored.
     */
    private static volatile int searchGeneration;
    private static int queryGeneration;
    /**
     * The search that is waiting for the engine thread or running, or null if there is none.
     */
    @Nullable
    private static Future<?> pendingSearch;

    // Only used on the engine thread.
    private static boolean runtimeLoaded;
    private static int verifiedInstallGeneration = -1;
    @Nullable
    private static EmbeddingEngine engine;
    /**
     * Vectors of setting texts, saved in {@link #INDEX_FILE} so they are made only once.
     */
    @Nullable
    private static Map<String, float[]> vectorsByText;
    private static List<String> indexKeys = Collections.emptyList();
    private static float[][] indexVectors = new float[0][];

    private AssistantLocalModel() {
    }

    static Thread newDaemonThread(Runnable runnable, String name) {
        Thread thread = new Thread(runnable, name);
        thread.setDaemon(true);
        return thread;
    }

    /**
     * @return If this phone cannot run the search model.
     */
    static boolean isUnsupported() {
        return AiSearchAvailability.getSupportedAbi() == null;
    }

    /**
     * @return If everything is downloaded and checked.
     */
    static boolean isModelInstalled(Context context) {
        if (deleting || !hasInstalledModelSetting()) {
            return false;
        }
        if (!installedFilesPresent(context)) {
            invalidateInstall();
            return false;
        }
        return true;
    }

    private static boolean installedFilesPresent(Context context) {
        for (DownloadFile file : DOWNLOAD_FILES) {
            if (isFileMissing(context, file)) {
                Logger.printInfo(() -> "Downloaded file is missing: " + file.fileName);
                return false;
            }
        }
        return true;
    }

    private static void invalidateInstall() {
        installGeneration++;
        INSTALLED_MODEL.save("");
        resetSearch();
        closeEngine();
        Utils.runOnMainThread(SettingsAssistant::onLocalInstallCorrupt);
    }

    static boolean hasInstalledModelSetting() {
        return INSTALL_ID.equals(INSTALLED_MODEL.get());
    }

    static boolean hasModelFiles(Context context) {
        String[] names = getModelsDirectory(context).list();
        return names != null && names.length > 0;
    }

    /**
     * @return Size of everything the download fetches.
     */
    static long getDownloadSizeBytes() {
        long total = 0;
        for (DownloadFile file : DOWNLOAD_FILES) {
            total += file.sizeBytes;
        }
        return total;
    }

    static String formatSize(Context context, long bytes) {
        return Formatter.formatShortFileSize(context, bytes);
    }

    private static File getModelsDirectory(Context context) {
        return new File(context.getNoBackupFilesDir(), MODELS_DIRECTORY);
    }

    /**
     * @return The model file, or the native library taken out of an AAR. A library is named after
     * its AAR, so one of another version is never taken as downloaded.
     */
    private static File getOutputFile(Context context, DownloadFile file) {
        return new File(getModelsDirectory(context), getOutputName(file));
    }

    private static String getOutputName(DownloadFile file) {
        return file.isLibrary()
                ? file.fileName.replace(".aar", ".so")
                : file.fileName;
    }

    private static boolean isFileMissing(Context context, DownloadFile file) {
        File output = getOutputFile(context, file);
        return !output.isFile() || (file.isLibrary() ? output.length() == 0 : output.length() != file.sizeBytes);
    }

    private static File getIndexFile(Context context) {
        return new File(context.getNoBackupFilesDir(), INDEX_FILE);
    }

    // region Download

    static boolean isDownloading() {
        return downloading;
    }

    static int getDownloadPercent() {
        return downloadPercent;
    }

    static boolean isDownloadVerifying() {
        return downloadVerifying;
    }

    static boolean isDeleting() {
        return deleting;
    }

    /** Called only by the positive action of the download confirmation dialog. */
    static void startDownload(Context context, DownloadListener listener) {
        String abi = AiSearchAvailability.getSupportedAbi();
        if (abi == null || downloading || deleting || isModelInstalled(context)
                || !SettingsAssistant.isEnabled() || !SettingsAssistant.usesLocalModel()) {
            return;
        }
        Context appContext = context.getApplicationContext();
        downloadListener = listener;
        downloading = true;
        downloadCancelRequested = false;
        downloadPercent = 0;
        downloadVerifying = false;
        DOWNLOAD_EXECUTOR.execute(() -> runDownload(appContext, abi));
    }

    static void cancelDownload() {
        if (!downloading || downloadCancelRequested) {
            return;
        }
        downloadCancelRequested = true;
        HttpURLConnection connection = downloadConnection;
        if (connection != null) {
            newDaemonThread(connection::disconnect, "assistant-cancel-download").start();
        }
    }

    private static void runDownload(Context context, String abi) {
        File directory = getModelsDirectory(context);
        String failure = null;
        try {
            if (!directory.isDirectory() && !directory.mkdirs()) {
                throw new IOException("Could not create " + directory);
            }
            cleanForDownload(directory);
            deleteWeightCaches(context);

            long remaining = 0;
            for (DownloadFile file : DOWNLOAD_FILES) {
                long partialBytes = getPartialFile(directory, file).length();
                remaining += partialBytes <= file.sizeBytes ? file.sizeBytes - partialBytes : file.sizeBytes;
            }
            // LiteRT-LM writes a weight cache about the size of the model on first run.
            long needed = remaining + MODEL.sizeBytes + FREE_SPACE_RESERVE_BYTES;
            if (!hasEnoughStorage(context, directory, needed)) {
                failure = String.format(Locale.getDefault(),
                        str("morphe_settings_assistant_model_no_space"), formatSize(context, needed));
            } else {
                long doneBytes = 0;
                long totalBytes = getDownloadSizeBytes();
                for (DownloadFile file : DOWNLOAD_FILES) {
                    if (downloadCancelRequested
                            || !downloadFile(context, directory, file, abi, doneBytes, totalBytes)) {
                        failure = str("morphe_settings_assistant_model_download_failed");
                        break;
                    }
                    doneBytes += file.sizeBytes;
                }
            }
        } catch (IOException | SecurityException ex) {
            // Network failures keep resumable, untrusted partials; all bytes are checked before use.
            Logger.printInfo(() -> "Model download failed", ex);
            failure = str("morphe_settings_assistant_model_download_failed");
        }
        finishDownload(directory, failure);
    }

    private static boolean hasEnoughStorage(Context context, File directory, long needed) {
        StorageManager storageManager = context.getSystemService(StorageManager.class);
        if (storageManager != null) {
            try {
                UUID storageUuid = storageManager.getUuidForPath(directory);
                if (storageManager.getAllocatableBytes(storageUuid) < needed) {
                    return false;
                }
                if (directory.getUsableSpace() < needed) {
                    storageManager.allocateBytes(storageUuid, needed);
                }
                return true;
            } catch (IOException ex) {
                Logger.printDebug(() -> "Could not allocate storage via StorageManager", ex);
            }
        }
        return directory.getUsableSpace() >= needed;
    }

    private static File getPartialFile(File directory, DownloadFile file) {
        return new File(directory, file.fileName + PARTIAL_SUFFIX);
    }

    private static boolean downloadFile(Context context, File directory, DownloadFile file,
                                        String abi, long doneBytes, long totalBytes) throws IOException {
        File partial = getPartialFile(directory, file);
        long downloaded = partial.length();
        if (downloaded > file.sizeBytes) {
            deleteFile(partial);
            downloaded = 0;
        }
        if (downloaded < file.sizeBytes
                && !downloadRemaining(file, partial, downloaded, doneBytes, totalBytes)) {
            return false;
        }

        if (file == MODEL) {
            downloadVerifying = true;
            postDownloadEvent(DownloadListener::onVerifying);
        }
        if (!AssistantModelFiles.matches(partial, file.sizeBytes, file.sha256, () -> downloadCancelRequested)) {
            if (!downloadCancelRequested) {
                Logger.printException(() -> file.fileName + " does not match its pinned checksum");
                deleteFile(partial);
            }
            return false;
        }

        File output = getOutputFile(context, file);
        if (file.libraryName != null) {
            // Keep the verified archive until both artifacts finish, so retry never trusts an old .so.
            return extractLibrary(partial, "jni/" + abi + "/" + file.libraryName, output);
        }
        if (!partial.renameTo(output)) {
            throw new IOException("Could not install " + output);
        }
        deleteFile(getPartialFile(directory, LITERT_LM_LIBRARY));
        return true;
    }

    private static boolean downloadRemaining(DownloadFile file, File partial,
                                             long downloaded, long doneBytes, long totalBytes) throws IOException {
        URL url = new URL(file.url);
        for (int redirects = 0; redirects <= MAX_REDIRECTS && !downloadCancelRequested; redirects++) {
            if (!AssistantModelFiles.isDownloadSource(url)) {
                throw new IOException("Unexpected model download origin");
            }
            HttpURLConnection connection = Requester.openDefaultConnection(url);
            downloadConnection = connection;
            try {
                if (downloadCancelRequested) {
                    return false;
                }
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
                connection.setReadTimeout(READ_TIMEOUT_MS);
                connection.setRequestProperty("Accept-Encoding", "identity");
                if (downloaded > 0) {
                    connection.setRequestProperty("Range", "bytes=" + downloaded + "-");
                }
                int code = connection.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String location = connection.getHeaderField("Location");
                    if (location == null) {
                        throw new IOException("Model download redirect has no location");
                    }
                    url = new URL(url, location);
                    continue;
                }

                long offset = AssistantModelFiles.responseOffset(code, connection.getHeaderField("Content-Range"),
                        downloaded, file.sizeBytes);
                return writeResponse(connection, partial, offset, file.sizeBytes, doneBytes, totalBytes);
            } finally {
                downloadConnection = null;
                connection.disconnect();
            }
        }
        if (downloadCancelRequested) {
            return false;
        }
        throw new IOException("Too many model download redirects");
    }

    private static boolean writeResponse(HttpURLConnection connection, File partial, long offset,
                                         long expectedSize, long doneBytes, long totalBytes) throws IOException {
        long downloaded = offset;
        try (InputStream input = connection.getInputStream();
             OutputStream output = new FileOutputStream(partial, offset > 0)) {
            byte[] buffer = new byte[AssistantModelFiles.BUFFER_SIZE];
            while (!downloadCancelRequested) {
                int read = input.read(buffer);
                if (read == -1 || downloadCancelRequested) {
                    break;
                }
                if (read > expectedSize - downloaded) {
                    throw new IOException("Model download exceeded the pinned size");
                }
                output.write(buffer, 0, read);
                downloaded += read;
                int percent = (int) ((doneBytes + downloaded) * 100 / totalBytes);
                if (percent != downloadPercent) {
                    downloadPercent = percent;
                    postDownloadEvent(listener -> listener.onProgress(percent));
                }
            }
        }
        if (downloadCancelRequested) {
            return false;
        }
        if (downloaded != expectedSize) {
            throw new IOException("Model download ended early at " + downloaded);
        }
        return true;
    }

    private static boolean extractLibrary(File archive, String entryName, File output) throws IOException {
        File partial = new File(output.getPath() + PARTIAL_SUFFIX);
        try (ZipFile zip = new ZipFile(archive)) {
            ZipEntry entry = zip.getEntry(entryName);
            if (entry == null) {
                throw new IOException(archive.getName() + " has no " + entryName);
            }
            try (InputStream input = zip.getInputStream(entry);
                 OutputStream stream = new FileOutputStream(partial)) {
                // Android requires dynamically loaded native libraries to be read-only.
                if (!partial.setReadOnly()) {
                    throw new IOException("Could not make " + partial + " read only");
                }
                byte[] buffer = new byte[AssistantModelFiles.BUFFER_SIZE];
                while (!downloadCancelRequested) {
                    int read = input.read(buffer);
                    if (read == -1) {
                        break;
                    }
                    stream.write(buffer, 0, read);
                }
            }
        }
        if (downloadCancelRequested) {
            return false;
        }
        if (!partial.renameTo(output)) {
            throw new IOException("Could not install " + output);
        }
        return true;
    }

    private static void finishDownload(File directory, @Nullable String failure) {
        Utils.runOnMainThread(() -> {
            boolean cancelled = downloadCancelRequested;
            if (cancelled && !deleting) {
                DOWNLOAD_EXECUTOR.execute(() -> deleteDirectoryFiles(directory));
            }
            downloading = false;
            downloadPercent = -1;
            downloadVerifying = false;
            DownloadListener listener = downloadListener;
            downloadListener = null;
            if (!cancelled && failure == null) {
                ++installGeneration;
                INSTALLED_MODEL.save(INSTALL_ID);
                listener.onCompleted();
            } else {
                listener.onFailed(cancelled ? null : failure);
            }
        });
    }

    private static void postDownloadEvent(Consumer<DownloadListener> event) {
        Utils.runOnMainThread(() -> {
            if (!downloadCancelRequested) {
                event.accept(downloadListener);
            }
        });
    }

    private static void cleanForDownload(File directory) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        // Only untrusted partial downloads survive an interrupted installation.
        Set<String> keep = new HashSet<>();
        for (DownloadFile file : DOWNLOAD_FILES) {
            keep.add(file.fileName + PARTIAL_SUFFIX);
        }
        for (File file : files) {
            if (!keep.contains(file.getName())) {
                deleteFile(file);
            }
        }
    }

    private static void deleteDirectoryFiles(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                deleteFile(file);
            }
        }
    }

    /**
     * Deletes the weight caches LiteRT-LM made for the model. Their names start with the
     * model file name and include its modified time, so a cache is never reused after a download.
     */
    private static void deleteWeightCaches(Context context) {
        File[] files = context.getCacheDir().listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.getName().startsWith(MODEL.fileName)) {
                deleteFile(file);
            }
        }
    }

    private static void deleteFile(File file) {
        if (file.exists() && !file.delete()) {
            Logger.printException(() -> "Could not delete " + file);
        }
    }

    /** Deletes app-owned files after active downloads and inference stop using them. */
    static void deleteModel(Context context, Runnable onDeleted) {
        if (deleting) {
            return;
        }
        deleting = true;
        cancelDownload();
        ++installGeneration;
        INSTALLED_MODEL.save("");
        resetSearch();
        Context appContext = context.getApplicationContext();
        DOWNLOAD_EXECUTOR.execute(() -> ENGINE_EXECUTOR.execute(() -> {
            closeEngineOnEngineThread();
            vectorsByText = null;
            File indexFile = getIndexFile(appContext);
            deleteFile(indexFile);
            deleteFile(new File(indexFile.getPath() + PARTIAL_SUFFIX));
            deleteWeightCaches(appContext);
            deleteDirectoryFiles(getModelsDirectory(appContext));
            Utils.runOnMainThread(() -> {
                deleting = false;
                onDeleted.run();
            });
        }));
    }

    // endregion

    // region Search

    /**
     * @return If {@link #search} can be used.
     */
    static boolean isSearchReady() {
        return searchReady;
    }

    static boolean isSearchPreparing() {
        return searchPreparing;
    }

    /**
     * @return If the model could not be started.
     */
    static boolean isSearchFailed() {
        return searchFailed;
    }

    /**
     * @return Percent of the settings indexed so far, or -1 if nothing is indexed right now.
     */
    static int getSearchPreparePercent() {
        return searchPreparePercent;
    }

    /**
     * Forgets the search state, so the next {@link #prepareSearch} starts over.
     */
    static void resetSearch() {
        cancelSearch();
        searchGeneration++;
        searchReady = false;
        searchPreparing = false;
        searchFailed = false;
        searchPreparePercent = -1;
    }

    /**
     * Starts the engine and adds the settings to the index. Settings indexed before are read from
     * the index file, so only new or changed settings take time.
     *
     * @param documents Every setting search can find. Replaces the settings of an earlier call.
     * @param listener  Called on the main thread.
     */
    static void prepareSearch(Context context, List<SearchDocument> documents,
                              PrepareListener listener) {
        String abi = AiSearchAvailability.getSupportedAbi();
        if (abi == null || !SettingsAssistant.usesLocalModel() || !hasInstalledModelSetting()) {
            listener.onFailed();
            return;
        }
        searchPreparing = true;
        final int generation = ++searchGeneration;
        final int installed = installGeneration;
        Context appContext = context.getApplicationContext();
        ENGINE_EXECUTOR.execute(() -> {
            boolean ready;
            try {
                // Someone is waiting to search.
                Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT);
                if (generation != searchGeneration) {
                    return;
                }
                File model = getOutputFile(appContext, MODEL);
                File library = getOutputFile(appContext, LITERT_LM_LIBRARY);
                AssistantModelFiles.Pin nativePin = switch (abi) {
                    case "arm64-v8a" -> ARM64_NATIVE;
                    case "x86_64" -> X86_64_NATIVE;
                    default -> throw new IllegalStateException("Unsupported LiteRT runtime ABI");
                };

                if (!installedFilesPresent(appContext) || (verifiedInstallGeneration != installed
                        && !verifyInstall(library, nativePin, model, generation))) {
                    Utils.runOnMainThread(() -> {
                        if (generation == searchGeneration) {
                            invalidateInstall();
                            listener.onFailed();
                        }
                    });
                    return;
                }
                verifiedInstallGeneration = installed;
                if (generation != searchGeneration) {
                    return;
                }
                loadRuntime(library);
                String cacheDir = appContext.getCacheDir().getPath();
                File indexFile = getIndexFile(appContext);
                buildIndex(model.getPath(), cacheDir, indexFile, documents, generation, percent ->
                        Utils.runOnMainThread(() -> {
                            if (generation == searchGeneration) {
                                searchPreparePercent = percent;
                                listener.onProgress(percent);
                            }
                        }));
                ready = true;
            } catch (Throwable ex) {
                Logger.printException(() -> "prepareSearch failure", ex);
                ready = false;
            }
            final boolean searchIsReady = ready;
            Utils.runOnMainThread(() -> {
                if (generation != searchGeneration) {
                    Logger.printDebug(() -> "Search was reset while it was prepared");
                    return;
                }
                searchPreparing = false;
                searchPreparePercent = -1;
                searchReady = searchIsReady;
                searchFailed = !searchIsReady;
                if (searchIsReady) {
                    listener.onReady();
                } else {
                    listener.onFailed();
                }
            });
        });
    }

    private static boolean verifyInstall(File library, AssistantModelFiles.Pin nativePin, File model, int generation) {
        try {
            return AssistantModelFiles.matchesInstall(library, nativePin, model, MODEL_PIN,
                    () -> searchGeneration != generation);
        } catch (IOException | SecurityException ex) {
            Logger.printInfo(() -> "Could not verify the installed LiteRT files", ex);
            return false;
        }
    }

    /**
     * Loads the downloaded native library. LiteRT-LM then finds it loaded and does
     * not look for it in the app.
     * <p>
     * System.loadLibrary cannot load libraries outside the APK's native library directory.
     * The downloaded AAR is verified by SHA-256 and extracted read-only into app-private storage.
     */
    @SuppressLint("UnsafeDynamicallyLoadedCode")
    private static void loadRuntime(File library) {
        if (runtimeLoaded) {
            return;
        }
        System.load(library.getPath());
        Engine.Companion.setNativeMinLogSeverity(LogSeverity.ERROR);
        runtimeLoaded = true;
    }

    private static void buildIndex(String modelPath, String cacheDir, File indexFile,
                                   List<SearchDocument> documents, int generation, IntConsumer progress)
            throws IOException {
        Map<String, float[]> known = addMissingVectors(
                getEngine(modelPath, cacheDir), indexFile, documents, generation, progress);
        if (generation != searchGeneration) {
            return;
        }
        List<String> keys = new ArrayList<>(documents.size());
        float[][] vectors = new float[documents.size()][];
        for (int i = 0; i < documents.size(); i++) {
            SearchDocument document = documents.get(i);
            keys.add(document.key);
            vectors[i] = known.get(document.text);
        }
        indexKeys = keys;
        indexVectors = vectors;
    }

    private static Map<String, float[]> getKnownVectors(File indexFile) {
        Map<String, float[]> known = vectorsByText;
        if (known == null) {
            known = readIndexFile(indexFile);
            vectorsByText = known;
        }
        return known;
    }

    private static List<SearchDocument> getMissing(Map<String, float[]> known,
                                                   List<SearchDocument> documents) {
        List<SearchDocument> missing = new ArrayList<>();
        for (SearchDocument document : documents) {
            if (!known.containsKey(document.text)) {
                missing.add(document);
            }
        }
        return missing;
    }

    /**
     * Makes the vectors of settings that are not in the index file yet, and saves them.
     *
     * @return Vectors by setting text, including every document.
     */
    private static Map<String, float[]> addMissingVectors(
            EmbeddingEngine current, File indexFile, List<SearchDocument> documents,
            int generation, IntConsumer progress) throws IOException {
        Map<String, float[]> known = getKnownVectors(indexFile);
        List<SearchDocument> missing = getMissing(known, documents);
        if (!missing.isEmpty()) {
            final long start = System.currentTimeMillis();
            int cached = documents.size() - missing.size();
            int lastPercent = cached * 100 / documents.size();
            progress.accept(lastPercent);
            for (int i = 0; i < missing.size(); i++) {
                if (generation != searchGeneration) {
                    return known;
                }
                SearchDocument document = missing.get(i);
                try {
                    known.put(document.text, embed(current, document.text));
                } catch (LiteRtLmJniException ex) {
                    throw new IOException("Could not index setting " + document.key, ex);
                }
                int percent = (cached + i + 1) * 100 / documents.size();
                if (percent != lastPercent) {
                    lastPercent = percent;
                    progress.accept(percent);
                }
                if ((i + 1) % INDEX_SAVE_INTERVAL == 0 && i + 1 < missing.size()) {
                    writeIndexFile(indexFile, known);
                }
            }
            Logger.printDebug(() -> "Indexed " + missing.size() + " settings in "
                    + (System.currentTimeMillis() - start) + "ms");

            // Keep only the current settings, so the file does not grow with every app update.
            Map<String, float[]> currentVectors = new HashMap<>();
            for (SearchDocument document : documents) {
                currentVectors.put(document.text, known.get(document.text));
            }
            known = currentVectors;
            vectorsByText = known;
            writeIndexFile(indexFile, known);
        }
        return known;
    }

    /**
     * @param listener Called on the main thread.
     */
    static void search(String query, SearchListener listener) {
        cancelSearch();
        String input = AssistantEmbeddingInput.query(query);
        if (input == null) {
            listener.onResults(Collections.emptyList());
            return;
        }
        final int generation = queryGeneration;
        pendingSearch = ENGINE_EXECUTOR.submit(() -> {
            List<SearchHit> hits;
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT);
                EmbeddingEngine current = engine;
                if (current == null) {
                    throw new IllegalStateException("Engine is closed");
                }
                final long start = System.currentTimeMillis();
                float[] queryVector = embed(current, input);
                hits = findClosest(queryVector);
                Logger.printDebug(() -> "Searched in " + (System.currentTimeMillis() - start) + "ms");
            } catch (Exception | LinkageError ex) {
                Logger.printException(() -> "search failure", ex);
                Utils.runOnMainThread(() -> {
                    if (generation == queryGeneration) {
                        listener.onError();
                    }
                });
                return;
            }
            final List<SearchHit> results = hits;
            Utils.runOnMainThread(() -> {
                if (generation == queryGeneration) {
                    listener.onResults(results);
                }
            });
        });
    }

    /**
     * Stops the search that waits for the engine thread, such as behind indexing, so it never
     * runs. A search that already runs cannot be stopped and finishes first.
     */
    static void cancelSearch() {
        queryGeneration++;
        Future<?> search = pendingSearch;
        pendingSearch = null;
        if (search != null) {
            search.cancel(false);
        }
    }

    private static List<SearchHit> findClosest(float[] queryVector) {
        List<String> keys = indexKeys;
        float[][] vectors = indexVectors;
        List<SearchHit> modHits = new ArrayList<>(vectors.length);
        List<SearchHit> builtInHits = new ArrayList<>();
        for (int i = 0; i < vectors.length; i++) {
            float[] vector = vectors[i];
            if (vector.length != queryVector.length) {
                continue;
            }
            // Vectors are normalized, so the dot product is the cosine similarity.
            float score = 0;
            for (int j = 0; j < vector.length; j++) {
                score += vector[j] * queryVector[j];
            }
            String key = keys.get(i);
            SearchHit hit = new SearchHit(key, score);
            if (key.startsWith(BuiltInSetting.KEY_PREFIX)) {
                builtInHits.add(hit);
            } else {
                modHits.add(hit);
            }
        }
        Comparator<SearchHit> byScoreDesc = (a, b) -> Float.compare(b.score, a.score);
        modHits.sort(byScoreDesc);
        builtInHits.sort(byScoreDesc);
        int modCount = Math.min(modHits.size(), MAX_SEARCH_HITS);
        int builtInCount = Math.min(builtInHits.size(), MAX_BUILTIN_HITS);
        List<SearchHit> combined = new ArrayList<>(modCount + builtInCount);
        combined.addAll(modHits.subList(0, modCount));
        combined.addAll(builtInHits.subList(0, builtInCount));
        combined.sort(byScoreDesc);
        return combined;
    }

    private static float[] embed(EmbeddingEngine current, String text) {
        return current.computeEmbedding(
                Collections.singletonList(new InputData.Text(text)),
                new EmbeddingOptions(true)).getEmbedding();
    }

    private static EmbeddingEngine getEngine(String modelPath, String cacheDir) {
        EmbeddingEngine current = engine;
        if (current != null) {
            return current;
        }
        final long start = System.currentTimeMillis();
        // The CPU is fast enough for embeddings, and the GPU delegate of some phones gives
        // broken output for models that work on the CPU.
        EmbeddingEngine created = new EmbeddingEngine(new EmbeddingEngineConfig(
                modelPath, new Backend.CPU(), null, null, cacheDir, null, AssistantEmbeddingInput.MAX_INPUT_TOKENS));
        try {
            created.initialize();
        } catch (Throwable ex) {
            // Closing an engine that failed to initialize throws and would hide this exception.
            if (created.isInitialized()) {
                created.close();
            }
            throw ex;
        }
        Logger.printDebug(() -> "Created embedding engine in "
                + (System.currentTimeMillis() - start) + "ms");
        engine = created;
        return created;
    }

    static void closeEngine() {
        ENGINE_EXECUTOR.execute(AssistantLocalModel::closeEngineOnEngineThread);
    }

    private static void closeEngineOnEngineThread() {
        EmbeddingEngine closing = engine;
        engine = null;
        indexKeys = Collections.emptyList();
        indexVectors = new float[0][];
        if (closing != null) {
            try {
                closing.close();
            } catch (Exception ex) {
                Logger.printException(() -> "closeEngine failure", ex);
            }
        }
    }

    /**
     * @return Vectors by setting text, empty if the file is missing or made by another model.
     */
    private static Map<String, float[]> readIndexFile(File file) {
        Map<String, float[]> vectors = new HashMap<>();
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            if (in.readInt() == INDEX_FILE_VERSION && INSTALL_ID.equals(in.readUTF())) {
                readVectors(in, vectors);
                return vectors;
            }
        } catch (FileNotFoundException ex) {
            return vectors;
        } catch (IOException ex) {
            Logger.printException(() -> "Could not read the search index, rebuilding it", ex);
            vectors.clear();
        }
        // Older schema stored live descriptions. Remove both files before writing safe prompts.
        deleteFile(file);
        deleteFile(new File(file.getPath() + PARTIAL_SUFFIX));
        return vectors;
    }

    private static void readVectors(DataInputStream in, Map<String, float[]> vectors) throws IOException {
        int count = in.readInt();
        for (int i = 0; i < count; i++) {
            String text = in.readUTF();
            int dimensions = in.readInt();
            if (dimensions <= 0 || dimensions > 4096) {
                throw new IOException("Invalid cached embedding dimensions: " + dimensions);
            }
            float[] vector = new float[dimensions];
            for (int j = 0; j < vector.length; j++) {
                vector[j] = in.readFloat();
            }
            vectors.put(text, vector);
        }
    }

    private static void writeIndexFile(File file, Map<String, float[]> vectors) throws IOException {
        File partial = new File(file.getPath() + PARTIAL_SUFFIX);
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(partial)))) {
            out.writeInt(INDEX_FILE_VERSION);
            out.writeUTF(INSTALL_ID);
            out.writeInt(vectors.size());
            for (Map.Entry<String, float[]> entry : vectors.entrySet()) {
                out.writeUTF(entry.getKey());
                float[] vector = entry.getValue();
                out.writeInt(vector.length);
                for (float value : vector) {
                    out.writeFloat(value);
                }
            }
        }
        if (!partial.renameTo(file)) {
            throw new IOException("Could not rename " + partial);
        }
    }

    // endregion
}
