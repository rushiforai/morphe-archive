package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Chunked media uploader built on the single HTTP wrapper (StockHttpJsonEngine).
 * Implements upload2.json INIT -> APPEND -> FINALIZE -> STATUS and alt text metadata.
 */
public final class StockMediaUploader {

    private static final String TAG = "F4TStockP0";
    private static final String UPLOAD_URL = "https://upload.x.com/1.1/media/upload2.json";
    private static final String METADATA_URL = "https://api.x.com/1.1/media/metadata/create.json";
    private static final int CHUNK_SIZE = 1024 * 1024; // 1 MB per APPEND segment

    private StockMediaUploader() {
    }

    public static void setAppContext(android.content.Context context) {
        StockRequestAuth.setAppContext(context);
    }

    public static BackendTypes.MediaUploadResult uploadSync(
            long userId,
            File file,
            String mimeType,
            String mediaCategory,
            String altText,
            BackendTypes.UploadProgressListener progress) throws Exception {
        if (file == null || !file.exists() || file.length() <= 0L) {
            throw new IllegalArgumentException("Media file missing or empty");
        }
        StockUserGraph.UserTransport transport = StockUserGraph.resolveTransport(userId);
        if (transport == null) {
            throw new IllegalStateException("No signed UserTransport for uid=" + userId);
        }

        Log.i(TAG, "media auth mode=stock-client (native)");
        long totalBytes = file.length();
        String effectiveMime = mimeType != null && !mimeType.isEmpty() ? mimeType : "image/jpeg";
        String effectiveCategory = mediaCategory != null && !mediaCategory.isEmpty()
                ? mediaCategory
                : inferCategory(effectiveMime);

        // 1. INIT
        Log.i(TAG, "media INIT url=" + UPLOAD_URL + " bytes=" + totalBytes
                + " mime=" + effectiveMime + " category=" + effectiveCategory);
        Map<String, String> initParams = new HashMap<>();
        initParams.put("command", "INIT");
        initParams.put("total_bytes", String.valueOf(totalBytes));
        initParams.put("media_type", effectiveMime);
        initParams.put("media_category", effectiveCategory);
        initParams.put("enable_1080p_variant", "false");
        initParams.put("enable_4k_variant", "false");
        StockHttpJsonEngine.HttpJsonResult initRes = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            initRes = StockHttpJsonEngine.executeRestPostFormSigned(userId, UPLOAD_URL, initParams);
            if (initRes.ok && initRes.json != null) break;
            if (attempt < 2 && isRetryable(initRes)) {
                Log.w(TAG, "media INIT retry attempt=" + (attempt + 1)
                        + " code=" + initRes.code + " err=" + formatErr(initRes));
                sleepQuietly(800L * (1L << attempt));
                continue;
            }
            break;
        }
        if (initRes == null || !initRes.ok || initRes.json == null) {
            String body = initRes != null && initRes.rawBody != null
                    ? initRes.rawBody.substring(0, Math.min(300, initRes.rawBody.length())) : "";
            String errMsg = formatErr(initRes);
            int code = initRes != null ? initRes.code : 0;
            String url = initRes != null ? initRes.url : UPLOAD_URL;
            Log.w(TAG, "media INIT failed code=" + code + " err=" + errMsg
                    + " url=" + url + " body=" + body);
            throw new IllegalStateException("Media INIT failed: " + code + " " + errMsg);
        }
        String mediaId = initRes.json.optString("media_id_string", "");
        if (mediaId.isEmpty()) {
            long idNum = initRes.json.optLong("media_id", 0L);
            if (idNum > 0L) mediaId = String.valueOf(idNum);
        }
        if (mediaId.isEmpty()) {
            throw new IllegalStateException("Media INIT returned no media_id");
        }
        String mediaKey = initRes.json.optString("media_key", "");
        notifyProgress(progress, 10);

        // 2. APPEND (multipart/form-data chunks)
        byte[] buffer = new byte[CHUNK_SIZE];
        long uploaded = 0L;
        int segmentIndex = 0;
        FileInputStream fis = new FileInputStream(file);
        try {
            int read;
            while ((read = fis.read(buffer)) > 0) {
                byte[] slice;
                if (read == buffer.length) {
                    slice = buffer;
                } else {
                    slice = new byte[read];
                    System.arraycopy(buffer, 0, slice, 0, read);
                }
                String appendUrl = UPLOAD_URL + "?command=APPEND&media_id=" + mediaId
                        + "&segment_index=" + segmentIndex;
                StockHttpJsonEngine.HttpJsonResult appendRes = null;
                for (int attempt = 0; attempt < 3; attempt++) {
                    appendRes = StockHttpJsonEngine.executeRestPostMultipartSigned(userId, appendUrl,
                            null, "media", "blob", effectiveMime, slice);
                    if (appendRes.code >= 200 && appendRes.code < 300) break;
                    if (attempt < 2 && isRetryable(appendRes)) {
                        Log.w(TAG, "media APPEND retry seg=" + segmentIndex
                                + " attempt=" + (attempt + 1)
                                + " code=" + appendRes.code + " err=" + formatErr(appendRes));
                        sleepQuietly(800L * (1L << attempt));
                        continue;
                    }
                    break;
                }
                if (appendRes == null || appendRes.code < 200 || appendRes.code >= 300) {
                    int code = appendRes != null ? appendRes.code : 0;
                    Log.w(TAG, "media APPEND failed seg=" + segmentIndex
                            + " code=" + code + " err=" + formatErr(appendRes));
                    throw new IllegalStateException("Media APPEND seg=" + segmentIndex
                            + " HTTP " + code);
                }
                uploaded += read;
                segmentIndex++;
                int pct = 10 + (int) ((uploaded * 70L) / Math.max(1L, totalBytes));
                notifyProgress(progress, Math.min(80, pct));
            }
        } finally {
            try {
                fis.close();
            } catch (Throwable ignored) {
            }
        }

        // 3. FINALIZE
        Map<String, String> finParams = new HashMap<>();
        finParams.put("command", "FINALIZE");
        finParams.put("media_id", mediaId);
        StockHttpJsonEngine.HttpJsonResult finRes = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            finRes = StockHttpJsonEngine.executeRestPostFormSigned(userId, UPLOAD_URL, finParams);
            if (finRes.ok && finRes.json != null) break;
            if (attempt < 2 && isRetryable(finRes)) {
                Log.w(TAG, "media FINALIZE retry attempt=" + (attempt + 1)
                        + " code=" + finRes.code + " err=" + formatErr(finRes));
                sleepQuietly(800L * (1L << attempt));
                continue;
            }
            break;
        }
        if (finRes == null || !finRes.ok || finRes.json == null) {
            int code = finRes != null ? finRes.code : 0;
            String err = formatErr(finRes);
            Log.w(TAG, "media FINALIZE failed code=" + code + " err=" + err);
            throw new IllegalStateException("Media FINALIZE failed: " + code + " " + err);
        }
        if (mediaKey.isEmpty()) {
            mediaKey = finRes.json.optString("media_key", "");
        }
        notifyProgress(progress, 88);

        // 4. STATUS polling (required for async video/gif transcoding)
        JSONObject proc = finRes.json.optJSONObject("processing_info");
        int polls = 0;
        int statusFailures = 0;
        while (proc != null && polls < 30) {
            String state = proc.optString("state", "");
            if ("succeeded".equalsIgnoreCase(state)) break;
            if ("failed".equalsIgnoreCase(state)) {
                JSONObject errObj = proc.optJSONObject("error");
                String msg = errObj != null ? errObj.optString("message", "processing failed") : "processing failed";
                throw new IllegalStateException("Media processing failed: " + msg);
            }
            int waitSec = Math.max(1, Math.min(10, proc.optInt("check_after_secs", 2)));
            Thread.sleep(waitSec * 1000L);
            String statusUrl = UPLOAD_URL + "?command=STATUS&media_id=" + mediaId;
            StockHttpJsonEngine.HttpJsonResult stRes =
                    StockHttpJsonEngine.executeRestGetSigned(userId, statusUrl);
            if (!stRes.ok || stRes.json == null) {
                statusFailures++;
                if (!isRetryable(stRes) || statusFailures >= 3) {
                    throw new IllegalStateException("Media STATUS failed: " + formatErr(stRes));
                }
                Log.w(TAG, "media STATUS retry failure=" + statusFailures
                        + " code=" + stRes.code + " err=" + formatErr(stRes));
                sleepQuietly(800L * (1L << (statusFailures - 1)));
                polls++;
                continue;
            }
            statusFailures = 0;
            proc = stRes.json.optJSONObject("processing_info");
            polls++;
        }
        if (proc != null && !"succeeded".equalsIgnoreCase(proc.optString("state", ""))) {
            throw new IllegalStateException("Media processing did not finish");
        }

        // 5. Optional Alt Text metadata
        if (altText != null && !altText.trim().isEmpty()) {
            attachMetadataSync(userId, mediaId, altText, null);
        }

        notifyProgress(progress, 100);
        Log.i(TAG, "Uploaded mediaId=" + mediaId + " bytes=" + totalBytes + " cat=" + effectiveCategory);
        return new BackendTypes.MediaUploadResult(mediaId, mediaKey);
    }

    /**
     * Attaches alt text and/or sensitive_media_warning categories to an uploaded media ID
     * via POST https://api.x.com/1.1/media/metadata/create.json.
     */
    public static boolean attachMetadataSync(long userId, String mediaId, String altText,
                                             java.util.List<String> sensitiveWarnings) {
        if (mediaId == null || mediaId.trim().isEmpty()) return false;
        boolean hasAlt = altText != null && !altText.trim().isEmpty();
        boolean hasWarn = sensitiveWarnings != null && !sensitiveWarnings.isEmpty();
        if (!hasAlt && !hasWarn) return true;
        try {
            JSONObject metaPayload = new JSONObject();
            metaPayload.put("media_id", mediaId.trim());
            if (hasAlt) {
                JSONObject altObj = new JSONObject();
                altObj.put("text", altText.trim());
                metaPayload.put("alt_text", altObj);
            }
            if (hasWarn) {
                org.json.JSONArray warnArr = new org.json.JSONArray();
                for (String w : sensitiveWarnings) {
                    if (w != null && !w.trim().isEmpty()) {
                        warnArr.put(w.trim());
                    }
                }
                if (warnArr.length() > 0) {
                    metaPayload.put("sensitive_media_warning", warnArr);
                }
            }
            StockHttpJsonEngine.HttpJsonResult metaRes =
                    StockHttpJsonEngine.executeRestPostJsonSigned(
                            userId, METADATA_URL, metaPayload.toString());
            if (metaRes.code < 200 || metaRes.code >= 300) {
                Log.w(TAG, "media metadata HTTP " + metaRes.code + " url=" + METADATA_URL);
                return false;
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "media metadata attach failed for mediaId=" + mediaId, t);
            return false;
        }
    }

    private static boolean isRetryable(StockHttpJsonEngine.HttpJsonResult res) {
        if (res == null) return true;
        return res.code == 0 || res.code == 999 || res.code == 429 || res.code >= 500;
    }

    private static String formatErr(StockHttpJsonEngine.HttpJsonResult res) {
        if (res == null) return "empty response";
        if (res.rawBody != null && res.rawBody.contains("UndeclaredThrowableException")) {
            return "host transport exception (HTTP " + res.code + ")";
        }
        return res.error != null && !res.error.isEmpty() ? res.error : ("HTTP " + res.code);
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static String inferCategory(String mimeType) {
        String m = mimeType.toLowerCase();
        if (m.contains("gif")) return "tweet_gif";
        if (m.startsWith("video/")) return "tweet_video";
        return "tweet_image";
    }

    private static void notifyProgress(BackendTypes.UploadProgressListener listener, int pct) {
        if (listener != null) {
            try {
                listener.onProgress(pct);
            } catch (Throwable ignored) {
            }
        }
    }
}
