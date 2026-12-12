package dev.utaa.linimal.extension.features.unsend;

import android.content.Context;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * 相手が送信取り消ししたメッセージの記録を保持する永続ストア。
 *
 * <p>LINE 本体の DB（{@code naver_line}）や Linimal の設定領域には触れず、
 * アプリ専用領域（{@code files/linimal/unsent_messages.tsv}）へ記録します。メモリキャッシュを持つため、
 * RecyclerView の bind（main thread）からの照会はディスク I/O なしで O(1) で完了します。</p>
 *
 * <p>ファイルの読み込みと書き出しは単一のバックグラウンドスレッドへ直列化し、メインスレッドおよび
 * LINE の同期・DB スレッドをブロックしません。書き出しは実行時点で最新のメモリキャッシュと世代番号を
 * 参照するため、連続更新は合体され、並行 {@link #record} によるロストアップデートも起きません。</p>
 */
final class UnsentMessageStore {
    private static final String DIRECTORY_NAME = "linimal";
    private static final String FILE_NAME = "unsent_messages.tsv";
    private static final String TEMP_FILE_NAME = "unsent_messages.tsv.tmp";
    static final int DEFAULT_MAX_ENTRIES = 5000;

    private static final Executor DEFAULT_IO_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "linimal-unsent-store");
        thread.setDaemon(true);
        return thread;
    });

    private static volatile UnsentMessageStore shared =
            new UnsentMessageStore(null, DEFAULT_MAX_ENTRIES, DEFAULT_IO_EXECUTOR, null);

    interface Storage {
        Map<String, Long> loadAll();

        void saveAll(Map<String, Long> snapshot);
    }

    private final Object lock = new Object();
    private final int maxEntries;
    private final Executor ioExecutor;
    private final Runnable onLoaded;
    private Storage storage;
    private boolean loadScheduled;
    private boolean loaded;
    private long revision;
    private long persistedRevision;
    private boolean flushScheduled;
    private final Map<String, Long> cache = new HashMap<>();

    UnsentMessageStore(Storage storage, int maxEntries) {
        this(storage, maxEntries, Runnable::run, null);
    }

    UnsentMessageStore(Storage storage, int maxEntries, Executor ioExecutor, Runnable onLoaded) {
        this.maxEntries = Math.max(1, maxEntries);
        this.ioExecutor = ioExecutor != null ? ioExecutor : DEFAULT_IO_EXECUTOR;
        this.onLoaded = onLoaded;
        if (storage != null) {
            attachStorage(storage);
        } else {
            this.loaded = true;
        }
    }

    static UnsentMessageStore shared() {
        return shared;
    }

    static void initialize(Context context, Runnable onLoadedCallback) {
        if (context == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        Context storageContext = appContext != null ? appContext : context;
        try {
            File filesDir = storageContext.getFilesDir();
            if (filesDir == null) {
                return;
            }
            File dir = new File(filesDir, DIRECTORY_NAME);
            shared.attachStorage(new FileStorage(dir), onLoadedCallback);
        } catch (Throwable ignored) {
            // 永続化を開けなくてもメモリキャッシュだけで継続します。
        }
    }

    /** テスト用。共有インスタンスを差し替えます。 */
    static void resetForTesting(UnsentMessageStore store) {
        shared = store != null
                ? store
                : new UnsentMessageStore(null, DEFAULT_MAX_ENTRIES, DEFAULT_IO_EXECUTOR, null);
    }

    void attachStorage(Storage newStorage) {
        attachStorage(newStorage, onLoaded);
    }

    private void attachStorage(Storage newStorage, Runnable loadedCallback) {
        if (newStorage == null) {
            return;
        }
        synchronized (lock) {
            if (this.storage != null) {
                return;
            }
            this.storage = newStorage;
            this.loaded = false;
            if (loadScheduled) {
                return;
            }
            loadScheduled = true;
        }
        Runnable task = () -> performInitialLoad(newStorage, loadedCallback);
        try {
            ioExecutor.execute(task);
        } catch (Throwable ignored) {
            // executor が拒否した場合でもキャッシュだけで動作を続けます。
            synchronized (lock) {
                loaded = true;
                loadScheduled = false;
            }
        }
    }

    private void performInitialLoad(Storage targetStorage, Runnable loadedCallback) {
        Map<String, Long> persisted = null;
        try {
            persisted = targetStorage.loadAll();
        } catch (Throwable ignored) {
            // 読み込み失敗時もクラッシュさせず、メモリ上の記録だけで継続します。
        }
        boolean shouldFlush;
        boolean hasEntries;
        synchronized (lock) {
            boolean hadInMemoryBeforeLoad = !cache.isEmpty();
            if (persisted != null) {
                for (Map.Entry<String, Long> entry : persisted.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        cache.putIfAbsent(entry.getKey(), entry.getValue());
                    }
                }
            }
            boolean evicted = false;
            if (cache.size() > maxEntries) {
                evictOldestLocked(cache.size() - maxEntries);
                evicted = true;
            }
            loaded = true;
            if (hadInMemoryBeforeLoad || evicted) {
                // attachStorage 前にメモリへ入った記録、または上限調整の結果を必ず永続化します。
                revision++;
            }
            shouldFlush = revision > persistedRevision;
            hasEntries = !cache.isEmpty();
        }
        if (shouldFlush) {
            flushLatest(targetStorage);
        }
        if (hasEntries && loadedCallback != null) {
            try {
                loadedCallback.run();
            } catch (Throwable ignored) {
                // 再描画通知の失敗でストアの初期化を壊しません。
            }
        }
    }

    /**
     * 指定メッセージを「送信取消済」として記録します。すでに記録済みなら false を返します。
     */
    boolean record(String chatId, long serverMessageId, long nowMillis) {
        String key = UnsentMessageKey.encode(chatId, serverMessageId);
        if (key == null) {
            return false;
        }
        long timestamp = nowMillis > 0L ? nowMillis : 1L;
        Storage currentStorage;
        boolean needSchedule = false;
        synchronized (lock) {
            if (cache.containsKey(key)) {
                return false;
            }
            cache.put(key, timestamp);
            if (cache.size() > maxEntries) {
                evictOldestLocked(cache.size() - maxEntries);
            }
            revision++;
            currentStorage = this.storage;
            if (currentStorage != null && loaded && !flushScheduled) {
                flushScheduled = true;
                needSchedule = true;
            }
        }
        if (needSchedule) {
            scheduleFlush(currentStorage);
        }
        return true;
    }

    /**
     * 指定メッセージが「送信取消済」として記録されているかを返します。
     */
    boolean isUnsent(String chatId, long serverMessageId) {
        String key = UnsentMessageKey.encode(chatId, serverMessageId);
        if (key == null) {
            return false;
        }
        synchronized (lock) {
            return cache.containsKey(key);
        }
    }

    int size() {
        synchronized (lock) {
            return cache.size();
        }
    }

    private void scheduleFlush(Storage targetStorage) {
        try {
            ioExecutor.execute(() -> flushLatest(targetStorage));
        } catch (Throwable ignored) {
            synchronized (lock) {
                flushScheduled = false;
            }
        }
    }

    private void flushLatest(Storage targetStorage) {
        while (true) {
            Map<String, Long> snapshot;
            long targetRevision;
            synchronized (lock) {
                if (revision <= persistedRevision) {
                    flushScheduled = false;
                    return;
                }
                snapshot = new HashMap<>(cache);
                targetRevision = revision;
            }
            try {
                targetStorage.saveAll(snapshot);
            } catch (Throwable ignored) {
                synchronized (lock) {
                    flushScheduled = false;
                }
                return;
            }
            synchronized (lock) {
                if (targetRevision > persistedRevision) {
                    persistedRevision = targetRevision;
                }
                if (revision <= persistedRevision) {
                    flushScheduled = false;
                    return;
                }
            }
        }
    }

    private void evictOldestLocked(int count) {
        List<Map.Entry<String, Long>> entries = new ArrayList<>(cache.entrySet());
        entries.sort(Comparator.comparingLong((Map.Entry<String, Long> e) -> e.getValue())
                .thenComparing(Map.Entry::getKey));
        for (int i = 0; i < count && i < entries.size(); i++) {
            cache.remove(entries.get(i).getKey());
        }
    }

    /** アプリ専用ディレクトリ内の TSV ファイルへアトミックに読み書きする実装。 */
    static final class FileStorage implements Storage {
        private final File directory;
        private final File targetFile;
        private final File tempFile;
        private final Object ioLock = new Object();

        FileStorage(File directory) {
            this.directory = directory;
            this.targetFile = new File(directory, FILE_NAME);
            this.tempFile = new File(directory, TEMP_FILE_NAME);
        }

        @Override
        public Map<String, Long> loadAll() {
            Map<String, Long> result = new HashMap<>();
            synchronized (ioLock) {
                if (!targetFile.isFile()) {
                    return result;
                }
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(new FileInputStream(targetFile), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        parseLine(line, result);
                    }
                } catch (IOException ignored) {
                    // 壊れた行や読み取り失敗があっても読み取れた分だけで継続します。
                }
            }
            return result;
        }

        @Override
        public void saveAll(Map<String, Long> snapshot) {
            synchronized (ioLock) {
                if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory()) {
                    return;
                }
                try (BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(new FileOutputStream(tempFile, false), StandardCharsets.UTF_8))) {
                    for (Map.Entry<String, Long> entry : snapshot.entrySet()) {
                        String key = entry.getKey();
                        Long timestamp = entry.getValue();
                        if (key == null || timestamp == null) {
                            continue;
                        }
                        int sep = key.indexOf('\n');
                        if (sep <= 0 || sep >= key.length() - 1) {
                            continue;
                        }
                        String chatId = key.substring(0, sep);
                        String messageId = key.substring(sep + 1);
                        if (chatId.indexOf('\t') >= 0 || chatId.indexOf('\r') >= 0) {
                            continue;
                        }
                        writer.write(chatId);
                        writer.write('\t');
                        writer.write(messageId);
                        writer.write('\t');
                        writer.write(Long.toString(timestamp));
                        writer.write('\n');
                    }
                    writer.flush();
                } catch (IOException ignored) {
                    tempFile.delete();
                    return;
                }
                if (!tempFile.renameTo(targetFile)) {
                    targetFile.delete();
                    if (!tempFile.renameTo(targetFile)) {
                        tempFile.delete();
                    }
                }
            }
        }

        private static void parseLine(String line, Map<String, Long> out) {
            int firstTab = line.indexOf('\t');
            if (firstTab <= 0) {
                return;
            }
            int secondTab = line.indexOf('\t', firstTab + 1);
            if (secondTab <= firstTab + 1 || secondTab >= line.length() - 1) {
                return;
            }
            String chatId = line.substring(0, firstTab);
            long serverMessageId = UnsentMessageKey.parseServerMessageId(line.substring(firstTab + 1, secondTab));
            String key = UnsentMessageKey.encode(chatId, serverMessageId);
            if (key == null) {
                return;
            }
            try {
                long timestamp = Long.parseLong(line.substring(secondTab + 1).trim());
                if (timestamp > 0L) {
                    out.put(key, timestamp);
                }
            } catch (NumberFormatException ignored) {
                // 不正な行は無視します。
            }
        }
    }
}
