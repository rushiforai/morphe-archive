/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.extension.reddit.settings;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.text.format.Formatter;
import android.util.Log;
import com.google.ai.edge.litertlm.Backend;
import com.google.ai.edge.litertlm.EmbeddingEngine;
import com.google.ai.edge.litertlm.EmbeddingEngineConfig;
import com.google.ai.edge.litertlm.EmbeddingOptions;
import com.google.ai.edge.litertlm.Engine;
import com.google.ai.edge.litertlm.InputData;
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
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Search that finds settings by meaning, for phones without Gemini Nano. An embedding model the
 * user downloads turns each setting and each query into a vector, run with LiteRT-LM, and the
 * settings with the closest vectors are the results. The LiteRT-LM native library is
 * downloaded with the model, so it adds nothing to the app for users who never download it.
 */
final class AssistantLocalModel {

    private static final String TAG = "bin0culars";
    private static final String[] SUPPORTED_ABIS = {"arm64-v8a", "x86_64"};
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    /**
     * A file to download, checked against its SHA-256.
     */
    private static final class DownloadFile {
        final String url;
        final String fileName;
        final long sizeBytes;
        final String sha256;
        /**
         * Native library to take out of the downloaded AAR, or null if the file is used as is.
         */
        final String libraryName;

        DownloadFile(String url, String fileName, long sizeBytes, String sha256,
                     String libraryName) {
            this.url = url;
            this.fileName = fileName;
            this.sizeBytes = sizeBytes;
            this.sha256 = sha256;
            this.libraryName = libraryName;
        }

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

    /**
     * Saved once everything is downloaded. Changes when any download file changes, so an older
     * download is replaced.
     */
    private static final String INSTALL_ID = "embeddinggemma-2-text-270m/litertlm-0.19.1";

    /**
     * A setting to find. The text is what the model reads, and the key is given back in results.
     */
    static final class SearchDocument {
        final String key;
        final String text;

        SearchDocument(String key, String text) {
            this.key = key;
            this.text = text;
        }
    }

    static final class SearchHit {
        final String key;
        final float score;

        SearchHit(String key, float score) {
            this.key = key;
            this.score = score;
        }
    }

    interface DownloadListener {
        void onProgress(int percent);

        void onVerifying();

        void onCompleted();

        /**
         * @param message Error text to show, or null if the user canceled.
         */
        void onFailed(String message);

        /**
         * An automatic download stopped because the phone left its unmetered network.
         * What is downloaded so far is kept for the next try.
         */
        void onPaused();
    }

    interface PrepareListener {
        /**
         * Called while settings are added to the index the first time.
         */
        void onProgress(int percent);

        /**
         * Search is ready, or for {@link #indexInBackground} every setting is in the index.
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

    private static final String PREF_INSTALLED_MODEL = "assistant_local_model";

    private static final String MODELS_DIRECTORY = "assistant_models";
    private static final String INDEX_FILE = "bin0culars_search_index.bin";
    private static final int INDEX_FILE_VERSION = 1;
    /**
     * The settings last given to {@link #indexInBackground}, so indexing can go on without the
     * settings being open.
     */
    private static final String DOCUMENTS_FILE = "bin0culars_search_settings.bin";
    private static final int DOCUMENTS_FILE_VERSION = 1;
    /**
     * Bytes an automatic download fetches between checks that the network is still unmetered.
     */
    private static final long NETWORK_CHECK_INTERVAL_BYTES = 4L * 1024 * 1024;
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
    private static final int DOWNLOAD_BUFFER_BYTES = 256 * 1024;
    private static final int MAX_SEARCH_HITS = 20;
    private static final int MAX_BUILTIN_HITS = 3;

    // Prompts EmbeddingGemma was trained with for search.
    private static final String DOCUMENT_PREFIX = "title: ";
    private static final String DOCUMENT_TEXT_SEPARATOR = " | text: ";
    private static final String QUERY_PREFIX = "task: search result | query: ";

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
    private static volatile int downloadPercent = -1;
    private static volatile boolean downloadVerifying;
    /**
     * If the download stops when the phone leaves its unmetered network.
     */
    private static volatile boolean downloadAutomatic;
    private static volatile boolean downloadPaused;
    private static volatile DownloadListener downloadListener;

    // Search state. Only used on the main thread.
    private static boolean searchReady;
    private static boolean searchPreparing;
    private static boolean searchFailed;
    private static int searchPreparePercent = -1;
    private static boolean backgroundIndexing;
    /**
     * Changed by {@link #resetSearch()}, so a preparation started before it is ignored.
     */
    private static int searchGeneration;

    // Only used on the engine thread.
    private static boolean runtimeLoaded;
    private static EmbeddingEngine engine;
    /**
     * Vectors of setting texts, saved in {@link #INDEX_FILE} so they are made only once.
     */
    private static Map<String, float[]> vectorsByText;
    private static List<String> indexKeys = Collections.emptyList();
    private static float[][] indexVectors = new float[0][];

    private AssistantLocalModel() {
    }

    private static Thread newDaemonThread(Runnable runnable, String name) {
        Thread thread = new Thread(runnable, name);
        thread.setDaemon(true);
        return thread;
    }

    private static String getSupportedAbi() {
        if (!Process.is64Bit()) {
            return null;
        }
        for (String abi : Build.SUPPORTED_ABIS) {
            for (String supported : SUPPORTED_ABIS) {
                if (supported.equals(abi)) {
                    return abi;
                }
            }
        }
        return null;
    }

    /**
     * @return If this phone can run the search model.
     */
    static boolean isSupported() {
        return getSupportedAbi() != null;
    }

    /**
     * @return If everything is downloaded and checked.
     */
    static boolean isModelInstalled(Context context) {
        if (!hasInstalledModelSetting()) {
            return false;
        }
        for (DownloadFile file : DOWNLOAD_FILES) {
            if (!isFileDone(context, file)) {
                Log.i(TAG, "Downloaded file is missing: " + file.fileName);
                saveInstalledModel("");
                return false;
            }
        }
        return true;
    }

    static boolean hasExistingFiles(Context context) {
        for (DownloadFile file : DOWNLOAD_FILES) {
            if (!isFileDone(context, file)) {
                return false;
            }
        }
        return true;
    }

    static boolean hasInstalledModelSetting() {
        return INSTALL_ID.equals(BinocularsMods.getStoredString(PREF_INSTALLED_MODEL, ""));
    }

    private static void saveInstalledModel(String value) {
        BinocularsMods.putStoredString(PREF_INSTALLED_MODEL, value);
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

    private static boolean isFileDone(Context context, DownloadFile file) {
        File output = getOutputFile(context, file);
        return file.isLibrary()
                ? (output.isFile() && output.length() > 0)
                : output.length() == file.sizeBytes;
    }

    private static File getIndexFile(Context context) {
        return new File(context.getNoBackupFilesDir(), INDEX_FILE);
    }

    private static File getDocumentsFile(Context context) {
        return new File(context.getNoBackupFilesDir(), DOCUMENTS_FILE);
    }

    /**
     * @return If the active network is unmetered and not roaming, such as most Wi-Fi.
     */
    static boolean isOnUnmeteredNetwork(Context context) {
        ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
        if (manager == null) {
            return false;
        }
        try {
            Network network = manager.getActiveNetwork();
            NetworkCapabilities capabilities = network != null
                    ? manager.getNetworkCapabilities(network)
                    : null;
            if (capabilities == null
                    || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return false;
            }
            boolean unmetered = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
                    || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && capabilities.hasCapability(
                            NetworkCapabilities.NET_CAPABILITY_TEMPORARILY_NOT_METERED));
            boolean notRoaming = Build.VERSION.SDK_INT < Build.VERSION_CODES.P
                    || capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_ROAMING);
            return unmetered && notRoaming;
        } catch (SecurityException ex) {
            Log.e(TAG, "isOnUnmeteredNetwork failure", ex);
            return false;
        }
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

    static void adoptExistingDownload(
            Context context, DownloadListener listener, Runnable onMismatch) {
        if (downloading || !isSupported()) {
            return;
        }
        Context appContext = context.getApplicationContext();
        downloadListener = listener;
        downloading = true;
        downloadCancelRequested = false;
        downloadPercent = -1;
        downloadVerifying = true;
        downloadAutomatic = false;
        downloadPaused = false;
        DOWNLOAD_EXECUTOR.execute(() -> runAdoptExisting(appContext, onMismatch));
    }

    private static void runAdoptExisting(Context context, Runnable onMismatch) {
        boolean verified = true;
        try {
            for (DownloadFile file : DOWNLOAD_FILES) {
                if (downloadCancelRequested || !isFileDone(context, file)) {
                    verified = false;
                    break;
                }
                if (!verifyExistingOutput(context, file) || downloadCancelRequested) {
                    verified = false;
                    break;
                }
            }
        } catch (Exception ex) {
            Log.e(TAG, "adoptExistingDownload failure", ex);
            verified = false;
        }
        if (verified && !downloadCancelRequested) {
            Log.i(TAG, "Adopted existing search model " + INSTALL_ID);
            MAIN_HANDLER.post(() -> {
                if (!downloadCancelRequested) {
                    saveInstalledModel(INSTALL_ID);
                }
            });
            finishDownload("");
            return;
        }
        MAIN_HANDLER.post(() -> {
            boolean canceled = downloadCancelRequested;
            downloading = false;
            downloadPercent = -1;
            downloadVerifying = false;
            downloadAutomatic = false;
            downloadPaused = false;
            downloadListener = null;
            if (!canceled && onMismatch != null) {
                onMismatch.run();
            }
        });
    }

    private static boolean verifyExistingOutput(Context context, DownloadFile file) {
        File output = getOutputFile(context, file);
        if (file.isLibrary()) {
            return output.isFile() && output.length() > 0;
        }
        try {
            String sha256 = sha256(output);
            if (!file.sha256.equalsIgnoreCase(sha256)) {
                Log.e(TAG, file.fileName + " does not match its checksum: " + sha256);
                deleteFile(output);
                return false;
            }
            return true;
        } catch (Exception ex) {
            Log.e(TAG, "Checksum failure for " + file.fileName, ex);
            deleteFile(output);
            return false;
        }
    }

    /**
     * @param automatic If the download stops when the phone leaves its unmetered network.
     * @param listener  Called on the main thread, also after the settings are closed.
     */
    static void startDownload(Context context, boolean automatic, DownloadListener listener) {
        if (downloading) {
            return;
        }
        // The ABI of the native library to download.
        String abi = getSupportedAbi();
        if (abi == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        downloadListener = listener;
        downloading = true;
        downloadCancelRequested = false;
        downloadPercent = 0;
        downloadVerifying = false;
        downloadAutomatic = automatic;
        downloadPaused = false;
        DOWNLOAD_EXECUTOR.execute(() -> runDownload(appContext, abi));
    }

    static void cancelDownload() {
        if (downloading) {
            downloadCancelRequested = true;
        }
    }

    private static void runDownload(Context context, String abi) {
        File directory = getModelsDirectory(context);
        String failure;
        try {
            if (!directory.isDirectory() && !directory.mkdirs()) {
                throw new IOException("Could not create " + directory);
            }
            deleteOtherFiles(directory);
            deleteWeightCaches(context);

            boolean[] readyFiles = new boolean[DOWNLOAD_FILES.length];
            long remaining = 0;
            for (int i = 0; i < DOWNLOAD_FILES.length; i++) {
                if (downloadCancelRequested) {
                    finishDownload(null);
                    return;
                }
                DownloadFile file = DOWNLOAD_FILES[i];
                if (isFileDone(context, file) && verifyExistingOutput(context, file)) {
                    readyFiles[i] = true;
                } else {
                    remaining += file.sizeBytes - getPartialFile(directory, file).length();
                }
                if (downloadCancelRequested) {
                    finishDownload(null);
                    return;
                }
            }
            // LiteRT-LM writes a weight cache about the size of the model to the cache directory
            // the first time the engine starts.
            long needed = remaining + MODEL.sizeBytes + FREE_SPACE_RESERVE_BYTES;
            if (directory.getUsableSpace() < needed) {
                finishDownload(String.format(Locale.getDefault(),
                        BinocularsMods.getString(context, "bin0culars_ai_model_no_space"),
                        formatSize(context, needed)));
                return;
            }

            long totalBytes = getDownloadSizeBytes();
            long doneBytes = 0;
            for (int i = 0; i < DOWNLOAD_FILES.length; i++) {
                DownloadFile file = DOWNLOAD_FILES[i];
                if (!readyFiles[i]) {
                    if (!downloadFile(context, directory, file, abi, doneBytes, totalBytes)) {
                        finishDownload(downloadCancelRequested || downloadPaused
                                ? null
                                : BinocularsMods.getString(context, "bin0culars_ai_model_failed"));
                        return;
                    }
                }
                doneBytes += file.sizeBytes;
            }

            if (downloadCancelRequested) {
                finishDownload(null);
                return;
            }
            Log.i(TAG, "Downloaded search model " + INSTALL_ID);
            MAIN_HANDLER.post(() -> {
                if (!downloadCancelRequested) {
                    saveInstalledModel(INSTALL_ID);
                }
            });
            finishDownload("");
            return;
        } catch (IOException ex) {
            // Network errors are expected. Partial files are kept so the next try resumes.
            Log.i(TAG, "Model download failed", ex);
            failure = BinocularsMods.getString(context, "bin0culars_ai_model_failed");
        } catch (Exception ex) {
            Log.e(TAG, "runDownload failure", ex);
            failure = BinocularsMods.getString(context, "bin0culars_ai_model_failed");
        }
        finishDownload(failure);
    }

    private static File getPartialFile(File directory, DownloadFile file) {
        return new File(directory, file.fileName + PARTIAL_SUFFIX);
    }

    /**
     * Downloads and checks one file, and takes the native library out of it if it is an AAR.
     *
     * @return False if the user canceled or the file does not match its checksum.
     */
    private static boolean downloadFile(Context context, File directory, DownloadFile file,
                                        String abi, long doneBytes, long totalBytes)
            throws Exception {
        File partial = getPartialFile(directory, file);
        long downloaded = partial.length();
        if (downloaded > file.sizeBytes) {
            deleteFile(partial);
            downloaded = 0;
        }
        if (downloaded < file.sizeBytes
                && !downloadRemaining(context, file, partial, downloaded, doneBytes, totalBytes)) {
            if (!downloadPaused) {
                deleteFile(partial);
            }
            return false;
        }

        if (file == MODEL) {
            downloadVerifying = true;
            postDownloadEvent(DownloadListener::onVerifying);
        }
        String sha256 = sha256(partial);
        if (downloadCancelRequested) {
            deleteFile(partial);
            return false;
        }
        if (!file.sha256.equalsIgnoreCase(sha256)) {
            Log.e(TAG, file.fileName + " does not match its checksum: " + sha256);
            deleteFile(partial);
            return false;
        }

        if (downloadCancelRequested) {
            deleteFile(partial);
            return false;
        }
        File output = getOutputFile(context, file);
        if (file.libraryName != null) {
            extractLibrary(partial, "jni/" + abi + "/" + file.libraryName, output);
            deleteFile(partial);
            if (downloadCancelRequested) {
                return false;
            }
        } else if (!partial.renameTo(output)) {
            throw new IOException("Could not rename " + partial);
        }
        return true;
    }

    /**
     * @return False if the user canceled, or an automatic download left the unmetered network.
     */
    private static boolean downloadRemaining(Context context, DownloadFile file, File partial,
                                             long downloaded, long doneBytes, long totalBytes)
            throws IOException {
        if (downloadAutomatic && !isOnUnmeteredNetwork(context)) {
            Log.i(TAG, "Network is metered, pausing the download");
            downloadPaused = true;
            return false;
        }
        HttpURLConnection connection = (HttpURLConnection) new URL(file.url).openConnection();
        try {
            connection.setRequestProperty("User-Agent", "bin0culars-patches");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            if (downloaded > 0) {
                connection.setRequestProperty("Range", "bytes=" + downloaded + "-");
            }
            int code = connection.getResponseCode();
            boolean append;
            if (code == HttpURLConnection.HTTP_PARTIAL) {
                append = true;
            } else if (code == HttpURLConnection.HTTP_OK) {
                append = false;
                downloaded = 0;
            } else {
                throw new IOException(file.fileName + " download response code: " + code);
            }

            try (InputStream in = connection.getInputStream();
                 OutputStream out = new FileOutputStream(partial, append)) {
                byte[] buffer = new byte[DOWNLOAD_BUFFER_BYTES];
                long nextNetworkCheck = downloaded + NETWORK_CHECK_INTERVAL_BYTES;
                int read;
                while ((read = in.read(buffer)) != -1) {
                    if (downloadCancelRequested) {
                        return false;
                    }
                    if (downloadAutomatic && downloaded >= nextNetworkCheck) {
                        nextNetworkCheck = downloaded + NETWORK_CHECK_INTERVAL_BYTES;
                        if (!isOnUnmeteredNetwork(context)) {
                            Log.i(TAG, "Network is metered, pausing the download");
                            downloadPaused = true;
                            out.write(buffer, 0, read);
                            return false;
                        }
                    }
                    out.write(buffer, 0, read);
                    downloaded += read;
                    if (downloaded > file.sizeBytes) {
                        throw new IOException(file.fileName + " is larger than expected");
                    }
                    int percent = (int) ((doneBytes + downloaded) * 100 / totalBytes);
                    if (percent != downloadPercent) {
                        downloadPercent = percent;
                        postDownloadEvent(listener -> listener.onProgress(percent));
                    }
                }
            }
            if (downloaded != file.sizeBytes) {
                throw new IOException(file.fileName + " download ended early at " + downloaded);
            }
            return true;
        } finally {
            connection.disconnect();
        }
    }

    private static void extractLibrary(File archive, String entryName, File output)
            throws IOException {
        File partial = new File(output.getPath() + PARTIAL_SUFFIX);
        try (ZipFile zip = new ZipFile(archive)) {
            ZipEntry entry = zip.getEntry(entryName);
            if (entry == null) {
                throw new IOException(archive.getName() + " has no " + entryName);
            }
            try (InputStream in = zip.getInputStream(entry);
                 OutputStream out = new FileOutputStream(partial)) {
                byte[] buffer = new byte[DOWNLOAD_BUFFER_BYTES];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    if (downloadCancelRequested) {
                        break;
                    }
                    out.write(buffer, 0, read);
                }
            }
        }
        if (downloadCancelRequested) {
            deleteFile(partial);
            return;
        }
        // Android 17 and newer refuse to load native libraries from writable files.
        if (!partial.setReadOnly()) {
            throw new IOException("Could not make " + partial + " read only");
        }
        if (downloadCancelRequested) {
            deleteFile(partial);
            return;
        }
        if (!partial.renameTo(output)) {
            throw new IOException("Could not rename " + partial);
        }
    }

    /**
     * @param failure Empty if the download succeeded, null if the user canceled,
     *                otherwise the error text.
     */
    private static void finishDownload(String failure) {
        MAIN_HANDLER.post(() -> {
            boolean paused = downloadPaused;
            downloading = false;
            downloadPercent = -1;
            downloadVerifying = false;
            downloadAutomatic = false;
            downloadPaused = false;
            DownloadListener listener = downloadListener;
            downloadListener = null;
            if (listener == null) {
                return;
            }
            if (failure != null && failure.isEmpty()) {
                listener.onCompleted();
            } else if (paused) {
                listener.onPaused();
            } else {
                listener.onFailed(failure);
            }
        });
    }

    private static void postDownloadEvent(Consumer<DownloadListener> event) {
        MAIN_HANDLER.post(() -> {
            DownloadListener listener = downloadListener;
            if (listener != null) {
                event.accept(listener);
            }
        });
    }

    private static String sha256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[DOWNLOAD_BUFFER_BYTES];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        StringBuilder hex = new StringBuilder(64);
        for (byte b : digest.digest()) {
            hex.append(String.format(Locale.ROOT, "%02x", b));
        }
        return hex.toString();
    }

    /**
     * Deletes files that are not part of the current download, such as an older model.
     */
    private static void deleteOtherFiles(File directory) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        Set<String> keep = new HashSet<>();
        for (DownloadFile file : DOWNLOAD_FILES) {
            keep.add(file.fileName + PARTIAL_SUFFIX);
            keep.add(getOutputName(file));
        }
        for (File file : files) {
            if (!keep.contains(file.getName())) {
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
            Log.e(TAG, "Could not delete " + file);
        }
    }

    /**
     * Closes the engine and deletes the downloaded files and the search index.
     * Native libraries that are loaded stay loaded until the app restarts.
     */
    static void deleteModel(Context context) {
        cancelDownload();
        saveInstalledModel("");
        resetSearch();
        Context appContext = context.getApplicationContext();
        File directory = getModelsDirectory(appContext);
        DOWNLOAD_EXECUTOR.execute(() -> {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteFile(file);
                }
            }
            ENGINE_EXECUTOR.execute(() -> {
                closeEngineOnEngineThread();
                vectorsByText = null;
                File indexFile = getIndexFile(appContext);
                File documentsFile = getDocumentsFile(appContext);
                deleteFile(indexFile);
                deleteFile(new File(indexFile.getPath() + PARTIAL_SUFFIX));
                deleteFile(documentsFile);
                deleteFile(new File(documentsFile.getPath() + PARTIAL_SUFFIX));
                deleteWeightCaches(appContext);
            });
        });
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
        if (!isModelInstalled(context)) {
            listener.onFailed();
            return;
        }
        searchPreparing = true;
        final int generation = searchGeneration;
        File directory = getModelsDirectory(context);
        String modelPath = getOutputFile(context, MODEL).getPath();
        String cacheDir = context.getCacheDir().getPath();
        File indexFile = getIndexFile(context);
        ENGINE_EXECUTOR.execute(() -> {
            boolean ready;
            try {
                // Someone is waiting to search.
                Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT);
                loadRuntime(directory);
                buildIndex(modelPath, cacheDir, indexFile, documents, percent ->
                        MAIN_HANDLER.post(() -> {
                            if (generation == searchGeneration) {
                                searchPreparePercent = percent;
                                listener.onProgress(percent);
                            }
                        }));
                ready = true;
            } catch (Throwable ex) {
                Log.e(TAG, "prepareSearch failure", ex);
                ready = false;
            }
            final boolean searchIsReady = ready;
            MAIN_HANDLER.post(() -> {
                if (generation != searchGeneration) {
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

    /**
     * Loads the downloaded native library. LiteRT-LM then finds it loaded and does
     * not look for it in the app.
     */
    private static void loadRuntime(File directory) {
        if (runtimeLoaded) {
            return;
        }
        System.load(new File(directory, getOutputName(LITERT_LM_LIBRARY)).getPath());
        Engine.Companion.setNativeMinLogSeverity(LogSeverity.ERROR);
        runtimeLoaded = true;
    }

    /**
     * Adds settings to the index on a low priority thread, without making search ready.
     * The engine is closed again if this started it, so it takes no memory while search is not
     * used. Does nothing if the search model is not downloaded.
     *
     * @param documents Every setting search can find, or null for the settings of the last call.
     * @param listener  Called on the main thread.
     */
    static void indexInBackground(Context context, List<SearchDocument> documents,
                                  PrepareListener listener) {
        if (backgroundIndexing || searchPreparing || !isModelInstalled(context)) {
            return;
        }
        backgroundIndexing = true;
        File directory = getModelsDirectory(context);
        String modelPath = getOutputFile(context, MODEL).getPath();
        String cacheDir = context.getCacheDir().getPath();
        File indexFile = getIndexFile(context);
        File documentsFile = getDocumentsFile(context);
        ENGINE_EXECUTOR.execute(() -> {
            boolean success;
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                List<SearchDocument> current = documents;
                if (current != null) {
                    writeDocumentsFile(documentsFile, current);
                } else {
                    current = readDocumentsFile(documentsFile);
                }
                if (!getMissing(getKnownVectors(indexFile), current).isEmpty()) {
                    loadRuntime(directory);
                    boolean startedEngine = engine == null;
                    try {
                        addMissingVectors(getEngine(modelPath, cacheDir), indexFile, current,
                                percent -> MAIN_HANDLER.post(() -> {
                                    if (backgroundIndexing) {
                                        searchPreparePercent = percent;
                                        listener.onProgress(percent);
                                    }
                                }));
                    } finally {
                        if (startedEngine) {
                            closeEngineOnEngineThread();
                        }
                    }
                }
                success = true;
            } catch (Throwable ex) {
                Log.e(TAG, "indexInBackground failure", ex);
                success = false;
            } finally {
                Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT);
            }
            final boolean indexed = success;
            MAIN_HANDLER.post(() -> {
                backgroundIndexing = false;
                if (!searchPreparing) {
                    searchPreparePercent = -1;
                }
                if (indexed) {
                    listener.onReady();
                } else {
                    listener.onFailed();
                }
            });
        });
    }

    private static void buildIndex(String modelPath, String cacheDir, File indexFile,
                                   List<SearchDocument> documents, IntConsumer progress)
            throws IOException {
        Map<String, float[]> known = addMissingVectors(
                getEngine(modelPath, cacheDir), indexFile, documents, progress);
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
            IntConsumer progress) throws IOException {
        Map<String, float[]> known = getKnownVectors(indexFile);
        List<SearchDocument> missing = getMissing(known, documents);
        if (!missing.isEmpty()) {
            int lastPercent = -1;
            for (int i = 0; i < missing.size(); i++) {
                String text = missing.get(i).text;
                known.put(text, embed(current, text));
                int percent = (i + 1) * 100 / missing.size();
                if (percent != lastPercent) {
                    lastPercent = percent;
                    progress.accept(percent);
                }
                if ((i + 1) % INDEX_SAVE_INTERVAL == 0 && i + 1 < missing.size()) {
                    writeIndexFile(indexFile, known);
                }
            }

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
        ENGINE_EXECUTOR.execute(() -> {
            List<SearchHit> hits;
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT);
                EmbeddingEngine current = engine;
                if (current == null) {
                    throw new IllegalStateException("Engine is closed");
                }
                float[] queryVector = embed(current, QUERY_PREFIX + query);
                hits = findClosest(queryVector);
            } catch (Exception ex) {
                Log.e(TAG, "search failure", ex);
                MAIN_HANDLER.post(listener::onError);
                return;
            }
            final List<SearchHit> results = hits;
            MAIN_HANDLER.post(() -> listener.onResults(results));
        });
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
            if (key.startsWith(BuiltInSettings.KEY_PREFIX)) {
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

    /**
     * @return The text the model reads for a setting.
     */
    static String buildDocumentText(String title, String text) {
        return DOCUMENT_PREFIX + title + DOCUMENT_TEXT_SEPARATOR + text;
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
        // The CPU is fast enough for embeddings, and the GPU delegate of some phones gives
        // broken output for models that work on the CPU.
        EmbeddingEngine created = new EmbeddingEngine(new EmbeddingEngineConfig(
                modelPath, new Backend.CPU(), null, null, cacheDir));
        try {
            created.initialize();
        } catch (Throwable ex) {
            // Closing an engine that failed to initialize throws and would hide this exception.
            if (created.isInitialized()) {
                created.close();
            }
            throw ex;
        }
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
                Log.e(TAG, "closeEngine failure", ex);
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
            if (in.readInt() != INDEX_FILE_VERSION || !MODEL.fileName.equals(in.readUTF())) {
                Log.i(TAG, "Search index is from another version, rebuilding it");
                return vectors;
            }
            int count = in.readInt();
            for (int i = 0; i < count; i++) {
                String text = in.readUTF();
                float[] vector = new float[in.readInt()];
                for (int j = 0; j < vector.length; j++) {
                    vector[j] = in.readFloat();
                }
                vectors.put(text, vector);
            }
        } catch (FileNotFoundException ignored) {
        } catch (IOException ex) {
            Log.e(TAG, "Could not read the search index, rebuilding it", ex);
            vectors.clear();
        }
        return vectors;
    }

    private static List<SearchDocument> readDocumentsFile(File file) throws IOException {
        List<SearchDocument> documents = new ArrayList<>();
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            if (in.readInt() != DOCUMENTS_FILE_VERSION) {
                return documents;
            }
            int count = in.readInt();
            for (int i = 0; i < count; i++) {
                documents.add(new SearchDocument(in.readUTF(), in.readUTF()));
            }
        } catch (FileNotFoundException ignored) {
        }
        return documents;
    }

    private static void writeDocumentsFile(File file, List<SearchDocument> documents)
            throws IOException {
        File partial = new File(file.getPath() + PARTIAL_SUFFIX);
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(partial)))) {
            out.writeInt(DOCUMENTS_FILE_VERSION);
            out.writeInt(documents.size());
            for (SearchDocument document : documents) {
                out.writeUTF(document.key);
                out.writeUTF(document.text);
            }
        }
        if (!partial.renameTo(file)) {
            throw new IOException("Could not rename " + partial);
        }
    }

    private static void writeIndexFile(File file, Map<String, float[]> vectors) throws IOException {
        File partial = new File(file.getPath() + PARTIAL_SUFFIX);
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(partial)))) {
            out.writeInt(INDEX_FILE_VERSION);
            out.writeUTF(MODEL.fileName);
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
