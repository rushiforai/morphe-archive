package app.aapam.extension.terabox;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ResultReceiver;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings({"unused", "unchecked", "rawtypes"})
public final class TransferBatcher {
    private static final String TAG = "AapamTransferBatcher";
    private static final int INITIAL_BATCH_SIZE = 20;
    private static final int LIST_PAGE_SIZE = 100;
    private static final long BATCH_DELAY_MS = 250L;
    private static final int MAX_EXPANDED_FOLDERS = 500;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ConcurrentHashMap<Long, FileEntry> FILE_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> SHORT_URL_BY_SHARE = new ConcurrentHashMap<>();
    private static Toast activeToast;

    private TransferBatcher() {
    }

    private static final class FileEntry {
        final long fsid;
        final String path;
        final String name;
        final boolean isDir;
        final String shortUrl;
        final String scene;

        FileEntry(long fsid, String path, String name, boolean isDir, String shortUrl, String scene) {
            this.fsid = fsid;
            this.path = path;
            this.name = name;
            this.isDir = isDir;
            this.shortUrl = shortUrl;
            this.scene = scene;
        }
    }

    private static boolean isOverLimitError(int errorNo) {
        return errorNo == 17 || errorNo == -33 || errorNo == 130 || errorNo == 120;
    }

    private static String joinPath(String parent, String name) {
        String p = (parent == null || parent.isEmpty()) ? "/" : parent;
        if (name == null || name.isEmpty()) return p;
        if (p.endsWith("/")) return p + name;
        return p + "/" + name;
    }

    private static String baseName(String path) {
        if (path == null || path.isEmpty()) return "";
        String p = path;
        while (p.length() > 1 && p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }
        int slash = p.lastIndexOf('/');
        return slash >= 0 ? p.substring(slash + 1) : p;
    }

    private static long parseLongSafe(String s) {
        if (s == null || s.isEmpty()) return 0L;
        try {
            return Long.parseLong(s.trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static void toast(Context context, String msg) {
        if (context == null || msg == null) return;
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        MAIN.post(() -> {
            try {
                if (activeToast != null) {
                    activeToast.cancel();
                }
                activeToast = Toast.makeText(app, msg, Toast.LENGTH_SHORT);
                activeToast.show();
            } catch (Throwable ignored) {
            }
        });
    }

    public static void cacheShareList(Object shareListPara, Object shareListResponse) {
        if (shareListResponse == null) return;
        try {
            String shortUrl = "";
            String scene = "";
            String paraShareId = "";
            if (shareListPara != null) {
                shortUrl = safeString(invokeNoArg(shareListPara, "getShortUrl"));
                scene = safeString(invokeNoArg(shareListPara, "getScene"));
                paraShareId = safeString(invokeNoArg(shareListPara, "getShareId"));
            }
            String respShareId = safeString(invokeNoArg(shareListResponse, "getShareId"));
            String shareId = !respShareId.isEmpty() ? respShareId : paraShareId;
            if (!shareId.isEmpty() && !shortUrl.isEmpty()) {
                SHORT_URL_BY_SHARE.put(shareId, shortUrl);
            }
            Object listObj = invokeNoArg(shareListResponse, "getList");
            if (!(listObj instanceof List)) return;
            List<?> items = (List<?>) listObj;
            for (Object item : items) {
                if (item == null) continue;
                cacheCloudFile(item, shortUrl, scene);
            }
        } catch (Throwable t) {
            Log.w(TAG, "cacheShareList failed", t);
        }
    }

    private static FileEntry cacheCloudFile(Object cloudFile, String shortUrl, String scene) {
        try {
            Object fsidObj = invokeNoArg(cloudFile, "getFileId");
            if (!(fsidObj instanceof Number)) return null;
            long fsid = ((Number) fsidObj).longValue();
            String path = safeString(invokeNoArg(cloudFile, "getFilePath"));
            if (path.isEmpty()) {
                path = safeString(readField(cloudFile, "path"));
            }
            String name = safeString(invokeNoArg(cloudFile, "getFileName"));
            Object isDirObj = invokeNoArg(cloudFile, "isDir");
            boolean isDir = isDirObj instanceof Boolean && (Boolean) isDirObj;
            FileEntry entry = new FileEntry(fsid, path, name, isDir, shortUrl, scene);
            FILE_CACHE.put(fsid, entry);
            return entry;
        } catch (Throwable t) {
            return null;
        }
    }

    public static void execute(
            Context context,
            Object iShareLink,
            Object commonParameters,
            Object transferPara,
            Object outMutableLiveData
    ) {
        if (iShareLink == null || transferPara == null || outMutableLiveData == null) {
            return;
        }
        try {
            final BatchSession session = new BatchSession(
                    context,
                    iShareLink,
                    commonParameters,
                    transferPara,
                    outMutableLiveData
            );
            if (Looper.myLooper() == Looper.getMainLooper()) {
                session.next();
            } else {
                MAIN.post(session::next);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to start batch session", t);
            postValue(outMutableLiveData, createManageResponse(-1, "Batch transfer error: " + t.getMessage()));
        }
    }

    public static boolean tryHandleServiceTransfer(
            Context context,
            ResultReceiver callerReceiver,
            List<String> filePaths,
            String targetPath,
            String uk,
            String shareId,
            String privateKey,
            List<String> fsidStrings,
            int async,
            Map<String, String> extraMap,
            String ondup,
            String extCountsJson
    ) {
        if (callerReceiver instanceof BatchResultReceiver) {
            return false;
        }
        int pathCount = filePaths != null ? filePaths.size() : 0;
        int fsidCount = fsidStrings != null ? fsidStrings.size() : 0;
        int total = Math.max(pathCount, fsidCount);
        Log.i(TAG, "ServiceTransfer intercepted: paths=" + pathCount
                + ", fsids=" + fsidCount
                + ", target=" + targetPath
                + ", shareId=" + shareId
                + ", async=" + async);
        if (total == 0) {
            return false;
        }
        try {
            ServiceBatchSession session = new ServiceBatchSession(
                    context,
                    callerReceiver,
                    filePaths,
                    targetPath,
                    uk,
                    shareId,
                    privateKey,
                    fsidStrings,
                    async,
                    extraMap,
                    ondup,
                    extCountsJson
            );
            if (Looper.myLooper() == Looper.getMainLooper()) {
                session.next();
            } else {
                MAIN.post(session::next);
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "ServiceTransfer init failed, falling back to original", t);
            return false;
        }
    }

    private static final class ServiceJob {
        final boolean isExpand;
        final String targetPath;
        final List<String> paths;
        final List<String> fsids;
        final String sharedDirPath;
        final long folderFsid;

        static ServiceJob transfer(String targetPath, List<String> paths, List<String> fsids) {
            return new ServiceJob(false, targetPath, paths, fsids, "", 0L);
        }

        static ServiceJob expand(String sharedDirPath, long folderFsid, String destDirPath) {
            return new ServiceJob(true, destDirPath, null, null, sharedDirPath, folderFsid);
        }

        private ServiceJob(boolean isExpand, String targetPath, List<String> paths,
                           List<String> fsids, String sharedDirPath, long folderFsid) {
            this.isExpand = isExpand;
            this.targetPath = targetPath;
            this.paths = paths;
            this.fsids = fsids;
            this.sharedDirPath = sharedDirPath;
            this.folderFsid = folderFsid;
        }
    }

    private static final class BatchResultReceiver extends ResultReceiver {
        private final ServiceBatchSession session;
        private final String targetPath;
        private final int chunkSize;
        private final List<String> chunkPaths;
        private final List<String> chunkFsids;
        private boolean finished = false;

        BatchResultReceiver(
                ServiceBatchSession session,
                String targetPath,
                List<String> chunkPaths,
                List<String> chunkFsids
        ) {
            super(MAIN);
            this.session = session;
            this.targetPath = targetPath;
            this.chunkPaths = chunkPaths;
            this.chunkFsids = chunkFsids;
            this.chunkSize = Math.max(
                    chunkPaths != null ? chunkPaths.size() : 0,
                    chunkFsids != null ? chunkFsids.size() : 0
            );
        }

        @Override
        protected void onReceiveResult(int resultCode, Bundle resultData) {
            if (finished) return;
            int err = resultData != null ? resultData.getInt("com.dubox.drive.ERROR", 0) : 0;
            int limit = resultData != null ? resultData.getInt("com.dubox.drive.RESULT_FAILED", 0) : 0;
            Log.i(TAG, "ServiceTransfer callback: code=" + resultCode
                    + ", err=" + err
                    + ", limit=" + limit
                    + ", chunkSize=" + chunkSize
                    + ", target=" + targetPath);
            if (resultCode == 3) {
                return;
            }
            finished = true;
            session.onChunkResult(targetPath, chunkPaths, chunkFsids, resultCode, resultData);
        }
    }

    private static final class ServiceBatchSession {
        final Context context;
        final ResultReceiver callerReceiver;
        final String uk;
        final String shareId;
        final String privateKey;
        final int async;
        final Map<String, String> extraMap;
        final String botUk;
        final String ondup;
        final String extCountsJson;
        final ClassLoader classLoader;
        final Method serviceTransferMethod;
        final Method createDirMethod;
        final Method listShareDirMethod;

        final Deque<ServiceJob> queue = new ArrayDeque<>();
        final Set<String> expandedFolders = new HashSet<>();

        int batchSize = INITIAL_BATCH_SIZE;
        int succeededFiles = 0;
        int failedFiles = 0;
        int completedBatches = 0;
        boolean usedBatchingOrExpand = false;
        int lastFailCode = 2;
        Bundle lastFailBundle = null;
        Bundle lastSuccessBundle = null;
        final ArrayList mergedSuccessFiles = new ArrayList();
        final ArrayList<String> mergedAsyncPaths = new ArrayList<>();
        boolean anyAsyncSuccess = false;
        long lastToastMs = 0L;

        ServiceBatchSession(
                Context context,
                ResultReceiver callerReceiver,
                List<String> filePaths,
                String targetPath,
                String uk,
                String shareId,
                String privateKey,
                List<String> fsidStrings,
                int async,
                Map<String, String> extraMap,
                String ondup,
                String extCountsJson
        ) throws Exception {
            this.context = context;
            this.callerReceiver = callerReceiver;
            this.uk = uk;
            this.shareId = shareId;
            this.privateKey = privateKey;
            this.async = async;
            this.extraMap = extraMap;
            this.botUk = extraMap != null ? safeString(extraMap.get("bot_uk")) : "";
            this.ondup = ondup;
            this.extCountsJson = extCountsJson;

            this.classLoader = context != null ? context.getClassLoader() : TransferBatcher.class.getClassLoader();
            Class<?> svcClass = classLoader.loadClass("com.dubox.drive.cloudfile.service.c");
            this.serviceTransferMethod = svcClass.getMethod(
                    "J",
                    Context.class,
                    ResultReceiver.class,
                    List.class,
                    String.class,
                    String.class,
                    String.class,
                    String.class,
                    List.class,
                    int.class,
                    Map.class,
                    String.class,
                    String.class
            );
            this.createDirMethod = svcClass.getMethod(
                    "m",
                    Context.class,
                    ResultReceiver.class,
                    String.class,
                    boolean.class,
                    String.class,
                    boolean.class
            );
            Class<?> shareSvcClass = classLoader.loadClass("n30.e");
            this.listShareDirMethod = shareSvcClass.getMethod(
                    "m",
                    Context.class,
                    ResultReceiver.class,
                    String.class,
                    String.class,
                    String.class,
                    String.class,
                    long.class,
                    int.class,
                    String.class
            );

            List<String> initPaths = filePaths != null ? new ArrayList<>(filePaths) : new ArrayList<>();
            List<String> initFsids = fsidStrings != null ? new ArrayList<>(fsidStrings) : new ArrayList<>();
            String rootTarget = (targetPath == null || targetPath.isEmpty()) ? "/" : targetPath;
            int initCount = Math.max(initPaths.size(), initFsids.size());
            if (initCount > INITIAL_BATCH_SIZE) {
                usedBatchingOrExpand = true;
                int estBatches = (initCount + INITIAL_BATCH_SIZE - 1) / INITIAL_BATCH_SIZE;
                toast(context, "Saving " + initCount + " files in " + estBatches + " batches...");
            }
            queue.addLast(ServiceJob.transfer(rootTarget, initPaths, initFsids));
        }

        void next() {
            try {
                if (queue.isEmpty()) {
                    finish();
                    return;
                }
                ServiceJob job = queue.removeFirst();
                if (job.isExpand) {
                    runExpandFolder(job);
                } else {
                    runTransferJob(job);
                }
            } catch (Throwable t) {
                Log.e(TAG, "ServiceTransfer next() crashed", t);
                finish();
            }
        }

        void runTransferJob(ServiceJob job) {
            int rem = Math.max(job.paths.size(), job.fsids.size());
            if (rem == 0) {
                scheduleNext(0L);
                return;
            }
            int take = Math.min(batchSize, rem);
            List<String> chunkPaths = takeSlice(job.paths, take);
            List<String> chunkFsids = takeSlice(job.fsids, take);
            if (!job.paths.isEmpty() || !job.fsids.isEmpty()) {
                usedBatchingOrExpand = true;
                queue.addFirst(ServiceJob.transfer(job.targetPath, job.paths, job.fsids));
            }

            Log.i(TAG, "ServiceTransfer dispatch: chunk=" + take
                    + ", target=" + job.targetPath
                    + ", batchSize=" + batchSize
                    + ", queuedJobs=" + queue.size());
            try {
                BatchResultReceiver receiver = new BatchResultReceiver(this, job.targetPath, chunkPaths, chunkFsids);
                serviceTransferMethod.invoke(
                        null,
                        context,
                        receiver,
                        chunkPaths,
                        job.targetPath,
                        uk,
                        shareId,
                        privateKey,
                        chunkFsids,
                        async,
                        extraMap,
                        ondup,
                        extCountsJson
                );
            } catch (Throwable t) {
                Log.e(TAG, "ServiceTransfer dispatch failed", t);
                failedFiles += take;
                scheduleNext(0L);
            }
        }

        void onChunkResult(String targetPath, List<String> chunkPaths, List<String> chunkFsids, int resultCode, Bundle resultData) {
            int chunkSize = Math.max(chunkPaths.size(), chunkFsids.size());
            if (resultCode == 1) {
                succeededFiles += chunkSize;
                completedBatches++;
                if (resultData != null) {
                    lastSuccessBundle = resultData;
                    if (resultData.getBoolean("extra_copy_file_async_success", false)) {
                        anyAsyncSuccess = true;
                        ArrayList<String> paths = resultData.getStringArrayList("extra_copy_file_paths");
                        if (paths != null) mergedAsyncPaths.addAll(paths);
                    } else {
                        ArrayList list = resultData.getParcelableArrayList("com.dubox.drive.RESULT_SUCCESS");
                        if (list != null) mergedSuccessFiles.addAll(list);
                    }
                }
                if (usedBatchingOrExpand || completedBatches > 1 || !queue.isEmpty()) {
                    showBatchProgress();
                }
                scheduleNext(queue.isEmpty() ? 0L : BATCH_DELAY_MS);
                return;
            }

            int err = resultData != null ? resultData.getInt("com.dubox.drive.ERROR", 0) : 0;
            int limit = resultData != null ? resultData.getInt("com.dubox.drive.RESULT_FAILED", 0) : 0;
            lastFailCode = resultCode;
            lastFailBundle = resultData;

            if (isOverLimitError(err)) {
                if (limit > 0 && limit < chunkSize) {
                    batchSize = Math.max(1, limit);
                    usedBatchingOrExpand = true;
                    Log.i(TAG, "ServiceTransfer adapting batchSize to server limit=" + batchSize);
                    queue.addFirst(ServiceJob.transfer(targetPath, new ArrayList<>(chunkPaths), new ArrayList<>(chunkFsids)));
                    scheduleNext(BATCH_DELAY_MS);
                    return;
                }
                if (chunkSize > 1) {
                    batchSize = Math.max(1, chunkSize / 2);
                    usedBatchingOrExpand = true;
                    Log.i(TAG, "ServiceTransfer halving batchSize to " + batchSize + " after err=" + err);
                    queue.addFirst(ServiceJob.transfer(targetPath, new ArrayList<>(chunkPaths), new ArrayList<>(chunkFsids)));
                    scheduleNext(BATCH_DELAY_MS);
                    return;
                }
                // Single item hit over-limit -> try expanding as a shared folder!
                String singlePath = !chunkPaths.isEmpty() ? chunkPaths.get(0) : "";
                long singleFsid = !chunkFsids.isEmpty() ? parseLongSafe(chunkFsids.get(0)) : 0L;
                if (!singlePath.isEmpty()
                        && expandedFolders.size() < MAX_EXPANDED_FOLDERS
                        && expandedFolders.add(singlePath)) {
                    String folderName = baseName(singlePath);
                    String destDir = joinPath(targetPath, folderName);
                    usedBatchingOrExpand = true;
                    Log.i(TAG, "ServiceTransfer expanding folder: src=" + singlePath + " -> dest=" + destDir);
                    maybeToast("Expanding folder: " + folderName);
                    queue.addFirst(ServiceJob.expand(singlePath, singleFsid, destDir));
                    scheduleNext(0L);
                    return;
                }

                if (succeededFiles == 0 && queue.isEmpty()) {
                    Log.w(TAG, "ServiceTransfer hit over-limit on single item with 0 saved; forwarding error=" + err);
                    forwardFailure(resultCode, resultData);
                    return;
                }
                failedFiles += chunkSize;
                scheduleNext(0L);
                return;
            }

            if (succeededFiles == 0 && queue.isEmpty()) {
                Log.w(TAG, "ServiceTransfer failed with err=" + err + " and 0 saved; forwarding");
                forwardFailure(resultCode, resultData);
                return;
            }
            failedFiles += chunkSize;
            scheduleNext(0L);
        }

        void runExpandFolder(ServiceJob job) {
            Log.i(TAG, "ServiceTransfer mkdir: " + job.targetPath);
            ResultReceiver mkdirReceiver = new ResultReceiver(MAIN) {
                private boolean done = false;

                @Override
                protected void onReceiveResult(int resultCode, Bundle resultData) {
                    if (done) return;
                    if (resultCode == 3) return;
                    done = true;
                    String actualDest = job.targetPath;
                    if (resultCode == 1 && resultData != null) {
                        String created = resultData.getString("com.dubox.drive.RESULT");
                        if (created != null && !created.isEmpty()) {
                            actualDest = created;
                        }
                    }
                    int err = resultData != null ? resultData.getInt("com.dubox.drive.ERROR", 0) : 0;
                    Log.i(TAG, "ServiceTransfer mkdir result: code=" + resultCode + ", err=" + err + ", dest=" + actualDest);
                    listSharedFolder(job, actualDest);
                }
            };
            try {
                createDirMethod.invoke(null, context, mkdirReceiver, job.targetPath, false, "/", false);
            } catch (Throwable t) {
                Log.w(TAG, "ServiceTransfer mkdir invoke failed, continuing to list", t);
                listSharedFolder(job, job.targetPath);
            }
        }

        void listSharedFolder(ServiceJob job, String actualDest) {
            Log.i(TAG, "ServiceTransfer listing folder: " + job.sharedDirPath);
            ResultReceiver listReceiver = new ResultReceiver(MAIN) {
                private boolean done = false;

                @Override
                protected void onReceiveResult(int resultCode, Bundle resultData) {
                    if (done) return;
                    if (resultCode == 3) return;
                    done = true;
                    try {
                        if (resultCode != 1 || resultData == null) {
                            int err = resultData != null ? resultData.getInt("com.dubox.drive.ERROR", 0) : 0;
                            Log.w(TAG, "ServiceTransfer list folder failed: code=" + resultCode + ", err=" + err);
                            failedFiles++;
                            scheduleNext(0L);
                            return;
                        }
                        Class<?> cloudFileClass = classLoader.loadClass("com.dubox.drive.cloudfile.io.model.CloudFile");
                        resultData.setClassLoader(cloudFileClass.getClassLoader());
                        ArrayList<?> items = resultData.getParcelableArrayList("com.dubox.drive.RESULT");
                        if (items == null || items.isEmpty()) {
                            Log.i(TAG, "ServiceTransfer folder empty: " + job.sharedDirPath);
                            scheduleNext(0L);
                            return;
                        }
                        List<String> leafPaths = new ArrayList<>();
                        List<String> leafFsids = new ArrayList<>();
                        List<ServiceJob> subDirJobs = new ArrayList<>();
                        for (Object item : items) {
                            if (item == null) continue;
                            String p = safeString(invokeNoArg(item, "getFilePath"));
                            if (p.isEmpty()) p = safeString(readField(item, "path"));
                            Object fsidObj = invokeNoArg(item, "getFileId");
                            String fsidStr = fsidObj instanceof Number ? String.valueOf(((Number) fsidObj).longValue()) : "";
                            boolean isDir = safeBool(invokeNoArg(item, "isDir"));
                            if (isDir) {
                                List<String> dp = new ArrayList<>(1);
                                List<String> df = new ArrayList<>(1);
                                dp.add(p);
                                df.add(fsidStr);
                                subDirJobs.add(ServiceJob.transfer(actualDest, dp, df));
                            } else {
                                leafPaths.add(p);
                                leafFsids.add(fsidStr);
                            }
                        }
                        Log.i(TAG, "ServiceTransfer folder listed: " + job.sharedDirPath
                                + " -> leaves=" + leafPaths.size()
                                + ", subDirs=" + subDirJobs.size());
                        if (!leafPaths.isEmpty()) {
                            String dirName = baseName(job.sharedDirPath);
                            int estBatches = (leafPaths.size() + batchSize - 1) / batchSize;
                            toast(context, dirName + ": " + leafPaths.size() + " files (" + estBatches + " batches)");
                        }
                        for (int i = subDirJobs.size() - 1; i >= 0; i--) {
                            queue.addFirst(subDirJobs.get(i));
                        }
                        if (!leafPaths.isEmpty()) {
                            queue.addFirst(ServiceJob.transfer(actualDest, leafPaths, leafFsids));
                        }
                        scheduleNext(0L);
                    } catch (Throwable t) {
                        Log.e(TAG, "ServiceTransfer list folder parse failed", t);
                        failedFiles++;
                        scheduleNext(0L);
                    }
                }
            };
            try {
                listShareDirMethod.invoke(
                        null,
                        context,
                        listReceiver,
                        job.sharedDirPath,
                        uk,
                        shareId,
                        privateKey,
                        job.folderFsid,
                        103,
                        botUk
                );
            } catch (Throwable t) {
                Log.e(TAG, "ServiceTransfer listShareDir invoke failed", t);
                failedFiles++;
                scheduleNext(0L);
            }
        }

        void scheduleNext(long delayMs) {
            if (delayMs <= 0L) {
                MAIN.post(this::next);
            } else {
                MAIN.postDelayed(this::next, delayMs);
            }
        }

        void finish() {
            Log.i(TAG, "ServiceTransfer finished: succeeded=" + succeededFiles
                    + ", failed=" + failedFiles
                    + ", batches=" + completedBatches);
            if (succeededFiles > 0) {
                if (usedBatchingOrExpand || completedBatches > 1 || failedFiles > 0) {
                    String msg = failedFiles > 0
                            ? "Saved " + succeededFiles + " files (" + failedFiles + " failed)"
                            : "Saved " + succeededFiles + " files in " + completedBatches + " batches";
                    toast(context, msg);
                }
                if (callerReceiver != null) {
                    Bundle out = new Bundle();
                    if (lastSuccessBundle != null) {
                        out.putAll(lastSuccessBundle);
                    }
                    if (!mergedSuccessFiles.isEmpty()) {
                        out.putParcelableArrayList("com.dubox.drive.RESULT_SUCCESS", mergedSuccessFiles);
                    }
                    if (anyAsyncSuccess && !mergedAsyncPaths.isEmpty()) {
                        out.putBoolean("extra_copy_file_async_success", true);
                        out.putStringArrayList("extra_copy_file_paths", mergedAsyncPaths);
                    }
                    callerReceiver.send(1, out);
                }
            } else {
                forwardFailure(lastFailCode, lastFailBundle);
            }
        }

        void forwardFailure(int code, Bundle bundle) {
            if (callerReceiver != null) {
                callerReceiver.send(code, bundle != null ? bundle : Bundle.EMPTY);
            }
        }

        void showBatchProgress() {
            int remaining = 0;
            boolean hasUnexpanded = false;
            for (ServiceJob j : queue) {
                if (j.isExpand) {
                    hasUnexpanded = true;
                } else {
                    int n = Math.max(j.paths != null ? j.paths.size() : 0, j.fsids != null ? j.fsids.size() : 0);
                    remaining += n;
                }
            }
            int knownTotal = succeededFiles + failedFiles + remaining;
            String msg;
            if (knownTotal > 0 && !hasUnexpanded) {
                int pct = Math.min(100, (succeededFiles * 100) / knownTotal);
                msg = "Batch " + completedBatches + ": saved " + succeededFiles + "/" + knownTotal + " (" + pct + "%)";
            } else {
                msg = "Batch " + completedBatches + ": saved " + succeededFiles + " files (" + remaining + "+ left)";
            }
            toast(context, msg);
        }

        void maybeToast(String msg) {
            long now = System.currentTimeMillis();
            if (now - lastToastMs >= 1500L) {
                lastToastMs = now;
                toast(context, msg);
            }
        }

        private static List<String> takeSlice(List<String> src, int count) {
            int n = Math.min(count, src.size());
            List<String> out = new ArrayList<>(n);
            if (n > 0) {
                out.addAll(src.subList(0, n));
                src.subList(0, n).clear();
            }
            return out;
        }
    }

    private static final class Job {
        final boolean isExpand;
        final String targetPath;
        final List<Long> fsids;
        final String folderPath;
        final String shortUrl;
        final String scene;
        final int page;

        static Job transfer(String targetPath, List<Long> fsids) {
            return new Job(false, targetPath, fsids, "", "", "", 0);
        }

        static Job expand(String folderPath, String targetPath, String shortUrl, String scene, int page) {
            return new Job(true, targetPath, null, folderPath, shortUrl, scene, page);
        }

        private Job(boolean isExpand, String targetPath, List<Long> fsids,
                    String folderPath, String shortUrl, String scene, int page) {
            this.isExpand = isExpand;
            this.targetPath = targetPath;
            this.fsids = fsids;
            this.folderPath = folderPath;
            this.shortUrl = shortUrl;
            this.scene = scene;
            this.page = page;
        }
    }

    private static final class BatchSession {
        final Context context;
        final Object iShareLink;
        final Object commonParameters;
        final Object outLiveData;
        final String shareId;
        final String uk;
        final int async;
        final String ondup;
        final String botUk;
        final String extensionCountsJson;
        final Class<?> transferParaClass;
        final Class<?> shareListParaClass;
        final Method transferMethod;
        final Method listMethod;
        final Deque<Job> queue = new ArrayDeque<>();
        final Set<String> expandedFolders = new HashSet<>();

        int batchSize = INITIAL_BATCH_SIZE;
        int succeededFiles = 0;
        int failedItems = 0;
        int completedBatches = 0;
        int lastErrorNo = -1;
        String lastErrorMsg = "";
        Object lastSuccessResponse = null;
        boolean usedBatching = false;
        long lastToastMs = 0L;

        BatchSession(Context context, Object iShareLink, Object commonParameters, Object para, Object outLiveData) throws Exception {
            this.context = context;
            this.iShareLink = iShareLink;
            this.commonParameters = commonParameters;
            this.outLiveData = outLiveData;
            this.shareId = safeString(invokeNoArg(para, "getShareId"));
            this.uk = safeString(invokeNoArg(para, "getUk"));
            String rootPath = safeString(invokeNoArg(para, "getPath"));
            if (rootPath.isEmpty()) rootPath = "/";
            this.async = safeInt(invokeNoArg(para, "getAsync"), 1);
            this.ondup = safeString(invokeNoArg(para, "getOndup"));
            this.botUk = safeString(invokeNoArg(para, "getBotUk"));
            this.extensionCountsJson = safeString(invokeNoArg(para, "getExtensionCountsJson"));
            this.transferParaClass = para.getClass();
            this.shareListParaClass = iShareLink.getClass().getClassLoader()
                    .loadClass("com.dubox.drive.sharelink.domain.job.ShareListPara");
            this.transferMethod = findMethod(iShareLink.getClass(), "d", transferParaClass, commonParameters.getClass());
            this.listMethod = findMethod(iShareLink.getClass(), "h", shareListParaClass, commonParameters.getClass());

            Object rawList = invokeNoArg(para, "getFsidList");
            List<Long> allFsids = new ArrayList<>();
            if (rawList instanceof List) {
                for (Object o : (List<?>) rawList) {
                    if (o instanceof Number) {
                        allFsids.add(((Number) o).longValue());
                    }
                }
            }
            if (allFsids.size() > INITIAL_BATCH_SIZE) {
                usedBatching = true;
            }
            if (!allFsids.isEmpty()) {
                queue.addLast(Job.transfer(rootPath, allFsids));
            }
        }

        void next() {
            if (queue.isEmpty()) {
                finish();
                return;
            }
            Job job = queue.removeFirst();
            if (job.isExpand) {
                runExpand(job);
            } else {
                runTransfer(job);
            }
        }

        void scheduleNext(long delayMs) {
            if (delayMs <= 0L) {
                MAIN.post(this::next);
            } else {
                MAIN.postDelayed(this::next, delayMs);
            }
        }

        void runTransfer(Job job) {
            if (job.fsids == null || job.fsids.isEmpty()) {
                scheduleNext(0L);
                return;
            }
            final List<Long> chunk;
            if (job.fsids.size() > batchSize) {
                usedBatching = true;
                chunk = new ArrayList<>(job.fsids.subList(0, batchSize));
                List<Long> rest = new ArrayList<>(job.fsids.subList(batchSize, job.fsids.size()));
                queue.addFirst(Job.transfer(job.targetPath, rest));
            } else {
                chunk = new ArrayList<>(job.fsids);
            }

            try {
                Object para = buildTransferPara(job.targetPath, chunk);
                Object liveData = transferMethod.invoke(iShareLink, para, commonParameters);
                if (liveData == null) {
                    failedItems += chunk.size();
                    lastErrorNo = -1;
                    lastErrorMsg = "null transfer LiveData";
                    scheduleNext(0L);
                    return;
                }
                observeOnce(liveData, result -> onTransferResult(job.targetPath, chunk, result));
            } catch (Throwable t) {
                Log.w(TAG, "runTransfer failed", t);
                failedItems += chunk.size();
                lastErrorNo = -1;
                lastErrorMsg = t.getMessage() != null ? t.getMessage() : "transfer error";
                scheduleNext(0L);
            }
        }

        void onTransferResult(String targetPath, List<Long> chunk, Object result) {
            try {
                Object data = result != null ? invokeNoArg(result, "getData") : null;
                boolean ok = data != null && safeBool(invokeNoArg(data, "isSuccess"));
                if (ok) {
                    succeededFiles += chunk.size();
                    completedBatches++;
                    lastSuccessResponse = data;
                    if (usedBatching) {
                        maybeToast("Saved " + succeededFiles + " files (batch " + completedBatches + ")...");
                    }
                    scheduleNext(queue.isEmpty() ? 0L : BATCH_DELAY_MS);
                    return;
                }

                int errorNo = extractErrorNo(result, data);
                String errorMsg = extractErrorMsg(result, data);
                int limit = extractLimit(data);
                lastErrorNo = errorNo;
                lastErrorMsg = errorMsg;

                if (isOverLimitError(errorNo)) {
                    if (limit > 0 && limit < chunk.size()) {
                        batchSize = Math.max(1, limit);
                        usedBatching = true;
                        queue.addFirst(Job.transfer(targetPath, chunk));
                        scheduleNext(BATCH_DELAY_MS);
                        return;
                    }
                    if (chunk.size() > 1) {
                        batchSize = Math.max(1, chunk.size() / 2);
                        usedBatching = true;
                        queue.addFirst(Job.transfer(targetPath, chunk));
                        scheduleNext(BATCH_DELAY_MS);
                        return;
                    }
                    long singleFsid = chunk.get(0);
                    FileEntry entry = FILE_CACHE.get(singleFsid);
                    if (entry != null && entry.isDir && !entry.path.isEmpty()
                            && expandedFolders.size() < MAX_EXPANDED_FOLDERS
                            && expandedFolders.add(entry.path)) {
                        String shortUrl = !entry.shortUrl.isEmpty()
                                ? entry.shortUrl
                                : SHORT_URL_BY_SHARE.getOrDefault(shareId, "");
                        if (!shortUrl.isEmpty()) {
                            usedBatching = true;
                            String subTarget = joinPath(targetPath, entry.name);
                            maybeToast("Expanding folder: " + entry.name);
                            queue.addFirst(Job.expand(entry.path, subTarget, shortUrl, entry.scene, 1));
                            scheduleNext(0L);
                            return;
                        }
                    }
                    // If nothing succeeded yet and we hit an over-limit error even on a single file
                    // (or unexpandable folder), stop and let the app show the real limit dialog.
                    if (succeededFiles == 0) {
                        finishWithError(errorNo, errorMsg, limit);
                        return;
                    }
                    failedItems += chunk.size();
                    scheduleNext(0L);
                    return;
                }

                // Non-limit error (e.g. out of space, network failure)
                if (succeededFiles == 0) {
                    finishWithError(errorNo, errorMsg, limit);
                    return;
                }
                failedItems += chunk.size();
                scheduleNext(0L);
            } catch (Throwable t) {
                Log.w(TAG, "onTransferResult error", t);
                failedItems += chunk.size();
                scheduleNext(0L);
            }
        }

        void runExpand(Job job) {
            try {
                Object para = buildShareListPara(job.folderPath, job.shortUrl, job.scene, job.page);
                Object liveData = listMethod.invoke(iShareLink, para, commonParameters);
                if (liveData == null) {
                    failedItems++;
                    scheduleNext(0L);
                    return;
                }
                observeOnce(liveData, result -> onExpandResult(job, result));
            } catch (Throwable t) {
                Log.w(TAG, "runExpand failed for " + job.folderPath, t);
                failedItems++;
                scheduleNext(0L);
            }
        }

        void onExpandResult(Job job, Object result) {
            try {
                Object data = result != null ? invokeNoArg(result, "getData") : null;
                boolean ok = data != null && safeBool(invokeNoArg(data, "isSuccess"));
                if (!ok) {
                    failedItems++;
                    scheduleNext(0L);
                    return;
                }
                Object rawList = invokeNoArg(data, "getList");
                if (!(rawList instanceof List)) {
                    scheduleNext(0L);
                    return;
                }
                List<?> items = (List<?>) rawList;
                List<Long> leafFiles = new ArrayList<>();
                List<Job> childFolders = new ArrayList<>();
                for (Object item : items) {
                    if (item == null) continue;
                    FileEntry entry = cacheCloudFile(item, job.shortUrl, job.scene);
                    if (entry == null) continue;
                    if (entry.isDir) {
                        if (!entry.path.isEmpty() && expandedFolders.size() < MAX_EXPANDED_FOLDERS
                                && expandedFolders.add(entry.path)) {
                            childFolders.add(Job.expand(
                                    entry.path,
                                    joinPath(job.targetPath, entry.name),
                                    job.shortUrl,
                                    job.scene,
                                    1
                            ));
                        }
                    } else {
                        leafFiles.add(entry.fsid);
                    }
                }
                if (items.size() >= LIST_PAGE_SIZE) {
                    queue.addFirst(Job.expand(job.folderPath, job.targetPath, job.shortUrl, job.scene, job.page + 1));
                }
                for (int i = childFolders.size() - 1; i >= 0; i--) {
                    queue.addFirst(childFolders.get(i));
                }
                if (!leafFiles.isEmpty()) {
                    queue.addFirst(Job.transfer(job.targetPath, leafFiles));
                }
                scheduleNext(0L);
            } catch (Throwable t) {
                Log.w(TAG, "onExpandResult error", t);
                failedItems++;
                scheduleNext(0L);
            }
        }

        void finish() {
            if (succeededFiles > 0) {
                if (usedBatching) {
                    String msg = failedItems > 0
                            ? "Saved " + succeededFiles + " files (" + failedItems + " failed)"
                            : "Saved " + succeededFiles + " files in " + completedBatches + " batches";
                    toast(context, msg);
                }
                Object resp = lastSuccessResponse != null
                        ? lastSuccessResponse
                        : createManageResponse(0, "");
                postValue(outLiveData, resp);
            } else {
                finishWithError(lastErrorNo, lastErrorMsg, 0);
            }
        }

        void finishWithError(int errorNo, String errorMsg, int limit) {
            Object resp = createManageResponse(errorNo, errorMsg);
            if (resp != null && limit > 0) {
                setIntField(resp, "quantityLimit", limit);
            }
            postValue(outLiveData, resp);
        }

        void maybeToast(String msg) {
            long now = System.currentTimeMillis();
            if (now - lastToastMs >= 1500L) {
                lastToastMs = now;
                toast(context, msg);
            }
        }

        Object buildTransferPara(String path, List<Long> fsids) throws Exception {
            Constructor<?> ctor = transferParaClass.getConstructor(
                    String.class, String.class, String.class, int.class, List.class, String.class, String.class
            );
            Object para = ctor.newInstance(shareId, uk, path, async, fsids, ondup, botUk);
            if (!extensionCountsJson.isEmpty()) {
                try {
                    Method setter = transferParaClass.getMethod("setExtensionCountsJson", String.class);
                    setter.invoke(para, extensionCountsJson);
                } catch (Throwable ignored) {
                }
            }
            return para;
        }

        Object buildShareListPara(String dir, String shortUrl, String scene, int page) throws Exception {
            Constructor<?> ctor = shareListParaClass.getConstructor(
                    String.class, String.class, String.class,
                    int.class, int.class, int.class,
                    String.class, String.class, String.class
            );
            return ctor.newInstance(shareId, uk, shortUrl, page, LIST_PAGE_SIZE, 0, dir, scene, botUk);
        }
    }

    private interface Callback {
        void onValue(Object value);
    }

    private static void observeOnce(Object liveData, Callback callback) throws Exception {
        Class<?> observerClass = liveData.getClass().getClassLoader()
                .loadClass("androidx.lifecycle.Observer");
        Method observeForever = findMethodByName(liveData.getClass(), "observeForever", 1);
        Method removeObserver = findMethodByName(liveData.getClass(), "removeObserver", 1);
        final Object[] holder = new Object[1];
        final boolean[] done = new boolean[1];
        Object proxy = Proxy.newProxyInstance(
                observerClass.getClassLoader(),
                new Class<?>[]{observerClass},
                (p, m, args) -> {
                    if ("onChanged".equals(m.getName()) && !done[0]) {
                        done[0] = true;
                        Object val = (args != null && args.length > 0) ? args[0] : null;
                        MAIN.post(() -> {
                            try {
                                if (holder[0] != null) {
                                    removeObserver.invoke(liveData, holder[0]);
                                }
                            } catch (Throwable ignored) {
                            }
                            callback.onValue(val);
                        });
                        return null;
                    }
                    if ("hashCode".equals(m.getName())) return System.identityHashCode(p);
                    if ("equals".equals(m.getName())) return args != null && args.length == 1 && p == args[0];
                    if ("toString".equals(m.getName())) return "TransferBatcherObserver";
                    return null;
                }
        );
        holder[0] = proxy;
        observeForever.invoke(liveData, proxy);
    }

    private static int extractErrorNo(Object result, Object data) {
        if (data != null) {
            Object err = invokeNoArg(data, "getErrorNo");
            if (err instanceof Number) {
                int v = ((Number) err).intValue();
                if (v != 0) return v;
            }
        }
        if (result != null) {
            Object err = invokeNoArg(result, "getErrorNumber");
            if (err instanceof Number) return ((Number) err).intValue();
        }
        return -1;
    }

    private static String extractErrorMsg(Object result, Object data) {
        if (result != null) {
            String msg = safeString(invokeNoArg(result, "getErrorMessage"));
            if (!msg.isEmpty()) return msg;
        }
        if (data != null) {
            String msg = safeString(invokeNoArg(data, "getErrorMsg"));
            if (!msg.isEmpty()) return msg;
        }
        return "";
    }

    private static int extractLimit(Object data) {
        if (data == null) return 0;
        int q = safeInt(readField(data, "quantityLimit"), 0);
        if (q > 0) return q;
        return safeInt(readField(data, "num_limit"), 0);
    }

    private static Object createManageResponse(int errorNo, String errorMsg) {
        try {
            Class<?> cls = Thread.currentThread().getContextClassLoader() != null
                    ? Thread.currentThread().getContextClassLoader().loadClass("com.dubox.drive.cloudfile.io.model.ManageResponse")
                    : Class.forName("com.dubox.drive.cloudfile.io.model.ManageResponse");
            Constructor<?> ctor = cls.getConstructor(int.class, String.class, String.class);
            return ctor.newInstance(errorNo, "", errorMsg != null ? errorMsg : "");
        } catch (Throwable t) {
            return null;
        }
    }

    private static void postValue(Object mutableLiveData, Object value) {
        if (mutableLiveData == null) return;
        try {
            Method setValue = findMethodByName(mutableLiveData.getClass(), "setValue", 1);
            if (Looper.myLooper() == Looper.getMainLooper()) {
                setValue.invoke(mutableLiveData, value);
            } else {
                Method postValue = findMethodByName(mutableLiveData.getClass(), "postValue", 1);
                postValue.invoke(mutableLiveData, value);
            }
        } catch (Throwable t) {
            Log.w(TAG, "postValue failed", t);
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?> p0, Class<?> p1) throws NoSuchMethodException {
        for (Method m : cls.getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 2) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt[0].isAssignableFrom(p0) && pt[1].isAssignableFrom(p1)) {
                    return m;
                }
            }
        }
        return cls.getMethod(name, p0, p1);
    }

    private static Method findMethodByName(Class<?> cls, String name, int paramCount) throws NoSuchMethodException {
        Class<?> c = cls;
        while (c != null) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == paramCount) {
                    m.setAccessible(true);
                    return m;
                }
            }
            c = c.getSuperclass();
        }
        throw new NoSuchMethodException(cls.getName() + "." + name + "/" + paramCount);
    }

    private static Object invokeNoArg(Object target, String name) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object readField(Object target, String name) {
        if (target == null) return null;
        Class<?> c = target.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static void setIntField(Object target, String name, int value) {
        try {
            Field f = target.getClass().getField(name);
            f.setInt(target, value);
        } catch (Throwable ignored) {
        }
    }

    private static String safeString(Object o) {
        return o instanceof String ? (String) o : "";
    }

    private static int safeInt(Object o, int def) {
        return o instanceof Number ? ((Number) o).intValue() : def;
    }

    private static boolean safeBool(Object o) {
        return o instanceof Boolean && (Boolean) o;
    }
}
