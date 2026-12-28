package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import cv.nguoiquanli.nqlpatches.extension.soundcloud.PatchStrings;

/**
 * Direct-stream track downloader & streaming Audio Lab DSP exporter.
 * - Prefers the direct online HTTP stream (DataSourceFactoryProvider.b()) instead of SoundCloud's
 *   encrypted offline cache, auto-loading uncached unencrypted streams with live progress & cancel.
 * - Strictly refuses DRM (Widevine), encrypted offline files (file_enc), and encrypted HLS (#EXT-X-KEY).
 * - Reports exact diagnostic tags ([DRM], [FILE_ENC], [HLS_VARIANT], [HLS_KEY:...]) on refusal.
 */
final class AudioExportEngine {

    enum Format { WAV, FLAC, MP3 }

    static final class Options {
        final Format format;
        final int bitDepth;       // 16, 24, 32 (WAV only for 32 float)
        final int mp3BitrateKbps; // 128, 192, 256, 320

        Options(Format format, int bitDepth, int mp3BitrateKbps) {
            this.format = format;
            this.bitDepth = bitDepth;
            this.mp3BitrateKbps = mp3BitrateKbps;
        }
    }

    static final class TrackSnapshot {
        final String url;
        final String kind; // "web", "file", "file_enc", "remote_urn"
        final boolean isDrm;
        final String title;
        final long durationMs;
        final Object playbackItem;
        final Object targetUrnObj;
        final Object directDsFactory;       // OkHttpDataSourceFactory (direct online stream, skips offline cache)
        final Object cacheDsFactory;        // fallback streaming CacheDataSource$Factory
        final AudioSettingsSnapshot settings;

        TrackSnapshot(
                String url, String kind, boolean isDrm, String title, long durationMs,
                Object playbackItem, Object targetUrnObj, Object directDsFactory, Object cacheDsFactory,
                AudioSettingsSnapshot settings
        ) {
            this.url = url;
            this.kind = kind;
            this.isDrm = isDrm;
            this.title = title;
            this.durationMs = durationMs;
            this.playbackItem = playbackItem;
            this.targetUrnObj = targetUrnObj;
            this.directDsFactory = directDsFactory;
            this.cacheDsFactory = cacheDsFactory;
            this.settings = settings;
        }
    }
    
    interface PrepareCallback {
        void onReady(TrackSnapshot snapshot, PreparedSource source);
        void onError(String message);
    }

    static final class SegmentSpec {
        final String url;
        final long offset;
        final long length; // -1 = read to EOF

        SegmentSpec(String url, long offset, long length) {
            this.url = url;
            this.offset = offset;
            this.length = length;
        }
    }

    static final class PreparedSource {
        final boolean isLocalFile;
        final boolean isHls;
        final boolean useDirectFactory;
        final List<SegmentSpec> segments;
        final Object chosenDsFactory;
        final long estimatedTotalBytes;

        PreparedSource(
                boolean isLocalFile, boolean isHls, boolean useDirectFactory,
                List<SegmentSpec> segments, Object dsFactory, long estimatedTotalBytes
        ) {
            this.isLocalFile = isLocalFile;
            this.isHls = isHls;
            this.useDirectFactory = useDirectFactory;
            this.segments = segments;
            this.chosenDsFactory = dsFactory;
            this.estimatedTotalBytes = estimatedTotalBytes;
        }
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int CHUNK_FRAMES = 2048;

    private AudioExportEngine() {
    }

    /** Captures active playback references strictly on Main Thread (ExoPlayer looper requirement). */
    static TrackSnapshot captureCurrentTrackOnMain(Context ctx) {
        Object base = PlaybackBridge.getActiveBaseExo();
        Object item = PlaybackBridge.getActivePlaybackItem();
        if (base == null || item == null) return null;

        Object exo = PlaybackBridge.getExoPlayerFromBase(base);
        Object mediaItem = exo != null ? PlaybackBridge.getCurrentMediaItem(exo) : null;
        boolean drm = mediaItem != null && PlaybackBridge.isMediaItemDrm(mediaItem);

        String[] desc = PlaybackBridge.getStreamDescriptor(base, item);
        String url = (desc != null && desc.length > 0) ? desc[0] : null;
        String kind = (desc != null && desc.length > 1) ? desc[1] : null;
        boolean streamDrm = desc != null && desc.length > 2 && "1".equals(desc[2]);

        // If the active stream is an encrypted offline file, check the alternate Streams slot
        // for a remote WebStream URL (still strictly checking its DRM flag).
        if ("file_enc".equals(kind)) {
            String[] webAlt = PlaybackBridge.getWebStreamFallback(item);
            if (webAlt != null && webAlt.length > 2 && webAlt[0] != null && !webAlt[0].isEmpty()) {
                url = webAlt[0];
                kind = "web";
                streamDrm = "1".equals(webAlt[2]);
                drm = streamDrm;
            }
        }

        Object[] caches = PlaybackBridge.getStreamCaches(base, mediaItem);
        Object cdf = (caches != null && caches.length > 2) ? caches[2] : null;
        Object directDf = (caches != null && caches.length > 4) ? caches[4] : null;

        long dur = exo != null ? PlaybackBridge.getExoDuration(exo) : 0L;
        if (dur <= 0L) dur = PlaybackBridge.extractItemDuration(item);

        String title = AudioProfileStore.getCurrentTrackTitle();
        if (title == null || title.trim().isEmpty()) {
            title = AudioProfileStore.getCurrentTrackLabel();
        }
        if (title == null || title.trim().isEmpty()) {
            title = "SoundCloud_Track";
        }
        return new TrackSnapshot(url, kind, drm || streamDrm, title.trim(), dur,
                item, null, directDf, cdf, AudioProfileStore.getActiveSettings());
    }

    static TrackSnapshot captureForTargetTrack(
            Object targetUrnObj, String targetTitle, AudioSettingsSnapshot targetSettings
    ) {
        if (targetUrnObj == null) return null;
        Object base = PlaybackBridge.getActiveBaseExo();
        if (base == null) return null;
        Object exo = PlaybackBridge.getExoPlayerFromBase(base);
        Object mediaItem = exo != null ? PlaybackBridge.getCurrentMediaItem(exo) : null;
        Object[] caches = PlaybackBridge.getStreamCaches(base, mediaItem);
        Object cdf = (caches != null && caches.length > 2) ? caches[2] : null;
        Object directDf = (caches != null && caches.length > 4) ? caches[4] : null;
        String safeTitle = (targetTitle != null && !targetTitle.trim().isEmpty())
                ? targetTitle.trim()
                : targetUrnObj.toString().replaceAll(".*:", "Track_");
        return new TrackSnapshot("urn_pending", "remote_urn", false, safeTitle, 0L,
                null, targetUrnObj, directDf, cdf, targetSettings);
    }

    /** Verifies no DRM/encryption and resolves direct online segments/URL with auto-loading. */
    static void verifyTrackReadyAsync(Activity activity, TrackSnapshot snap, PrepareCallback cb) {
        if (snap == null || snap.url == null || snap.url.isEmpty() || snap.kind == null) {
            cb.onError(str(activity, "morphe_audio_export_no_track", "Play a track first."));
            return;
        }
        if (snap.isDrm) {
            cb.onError(str(activity, "morphe_audio_export_drm",
                    "This track is protected/encrypted and cannot be exported.") + " [DRM]");
            return;
        }

        final AtomicBoolean cancelled = new AtomicBoolean(false);
        final ProgressUi checkingDlg = new ProgressUi(activity, "vi".equals(activity.getResources().getConfiguration().locale.getLanguage())?"Đang chuẩn bị…":"Preparing…");

        new Thread(() -> {
            try {
                TrackSnapshot effectiveSnap = snap;
                if ("file_enc".equals(snap.kind) || "remote_urn".equals(snap.kind)) {
                    long[] durOut = new long[1];
                    String[] online = "remote_urn".equals(snap.kind)
                            ? PlaybackBridge.resolveOnlineWebStreamForUrn(snap.targetUrnObj, durOut)
                            : PlaybackBridge.resolveOnlineWebStream(snap.playbackItem);
                    if (online == null || online.length < 3 || online[0] == null || online[0].isEmpty()) {
                        String reason = PlaybackBridge.getLastOnlineResolveError();
                        throw new IOException(str(activity, "morphe_audio_export_drm",
                                "This track is stored in encrypted offline cache and its online stream could not be resolved.")
                                + " [" + ("remote_urn".equals(snap.kind) ? "REMOTE" : "FILE_ENC")
                                + (reason.isEmpty() ? "" : ": " + reason) + "]");
                    }
                    if ("1".equals(online[2])) {
                        throw new IOException(str(activity, "morphe_audio_export_drm",
                                "This track is protected/encrypted and cannot be exported.") + " [DRM]");
                    }
                    long resolvedDur = durOut[0] > 0L ? durOut[0] : snap.durationMs;
                    effectiveSnap = new TrackSnapshot(
                            online[0], "web", false, snap.title, resolvedDur,
                            snap.playbackItem, snap.targetUrnObj, snap.directDsFactory, snap.cacheDsFactory, snap.settings);
                }
                final TrackSnapshot readySnap = effectiveSnap;
                PreparedSource src = resolveDirectSource(activity, readySnap, cancelled);
                MAIN.post(() -> {
                    checkingDlg.close();
                    if (!cancelled.get()) cb.onReady(readySnap, src);
                });
            } catch (CancelledException ce) {
                MAIN.post(() -> checkingDlg.close());
            } catch (IOException e) {
                String msg = e.getMessage() != null ? e.getMessage() : "Could not prepare stream.";
                MAIN.post(() -> {
                    checkingDlg.close();
                    if (!cancelled.get()) cb.onError(msg);
                });
            }
        }, "morphe-export-prepare").start();
    }

    private static PreparedSource resolveDirectSource(
            Context ctx, TrackSnapshot snap, AtomicBoolean cancelled
    ) throws IOException {
        if ("file".equals(snap.kind)) {
            File f = new File(snap.url);
            if (!f.isFile() || f.length() <= 0L) {
                throw new IOException(str(ctx, "morphe_audio_export_file_missing", "Local audio file not found."));
            }
            List<SegmentSpec> list = new ArrayList<>(1);
            list.add(new SegmentSpec(snap.url, 0L, f.length()));
            return new PreparedSource(true, false, false, list, null, f.length());
        }

        // Always prefer the direct OkHttpDataSourceFactory so offline encrypted cache is bypassed.
        boolean useDirect = snap.directDsFactory != null;
        Object factory = useDirect ? snap.directDsFactory : snap.cacheDsFactory;
        if (factory == null) {
            throw new IOException(str(ctx, "morphe_audio_export_not_cached",
                    "Stream data source is not available yet."));
        }

        String lowerUrl = snap.url.toLowerCase(Locale.ROOT);
        boolean looksHls = lowerUrl.contains(".m3u8") || lowerUrl.contains("/hls");
        long estBytes = snap.durationMs > 0L ? (snap.durationMs * 16L) : 0L; // ~128 kbps estimate

        if (looksHls) {
            String playlistText = readTextFromFactory(factory, useDirect, snap.url);
            if (playlistText == null || !playlistText.contains("#EXTM3U")) {
                throw new IOException("Could not load HLS playlist from direct stream (expired URL or network error).");
            }
            checkCancelled(cancelled);

            String activePlaylistUrl = snap.url;
            if (playlistText.contains("#EXT-X-STREAM-INF")) {
                String variant = pickBestVariantUrl(activePlaylistUrl, playlistText);
                if (variant == null) {
                    throw new IOException("Unsupported HLS master playlist [HLS_VARIANT]");
                }
                activePlaylistUrl = variant;
                playlistText = readTextFromFactory(factory, useDirect, variant);
                if (playlistText == null || !playlistText.contains("#EXTM3U")) {
                    throw new IOException("Could not load HLS media playlist from direct stream.");
                }
            }
            checkCancelled(cancelled);

            List<SegmentSpec> segments = parseHlsSegments(ctx, activePlaylistUrl, playlistText);
            if (segments.isEmpty()) {
                throw new IOException("HLS playlist contains no audio segments [HLS_EMPTY]");
            }
            return new PreparedSource(false, true, useDirect, segments, factory, estBytes);
        }

        // Progressive unencrypted WebStream — auto-streams directly from start to EOF.
        List<SegmentSpec> single = new ArrayList<>(1);
        single.add(new SegmentSpec(snap.url, 0L, -1L));
        return new PreparedSource(false, false, useDirect, single, factory, estBytes);
    }

    private static InputStream openSourceStream(PreparedSource src, SegmentSpec seg) {
        if (src.isLocalFile) {
            try {
                return new BufferedInputStream(new FileInputStream(seg.url));
            } catch (Throwable ignored) {
                return null;
            }
        }
        return src.useDirectFactory
                ? PlaybackBridge.openDirectStreamInput(src.chosenDsFactory, seg.url, seg.offset, seg.length)
                : PlaybackBridge.openStreamInput(src.chosenDsFactory, seg.url, seg.offset, seg.length);
    }

    private static String readTextFromFactory(Object factory, boolean useDirect, String url) {
        if (factory == null || url == null) return null;
        InputStream in = null;
        try {
            in = useDirect
                    ? PlaybackBridge.openDirectStreamInput(factory, url, 0L, -1L)
                    : PlaybackBridge.openStreamInput(factory, url, 0L, -1L);
            if (in == null) return null;
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) >= 0) {
                if (n > 0) bos.write(buf, 0, n);
                if (bos.size() > 2 * 1024 * 1024) break;
            }
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(in);
        }
    }

    private static String pickBestVariantUrl(String masterUrl, String text) {
        String[] lines = text.split("\\r?\\n");
        long bestBw = -1L;
        String bestUrl = null;
        long pendingBw = -1L;
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty()) continue;
            if (line.startsWith("#EXT-X-STREAM-INF:")) {
                pendingBw = 0L;
                int idx = line.indexOf("BANDWIDTH=");
                if (idx >= 0) {
                    int s = idx + 10;
                    int e = s;
                    while (e < line.length() && Character.isDigit(line.charAt(e))) e++;
                    try {
                        pendingBw = Long.parseLong(line.substring(s, e));
                    } catch (Throwable ignored) {
                    }
                }
            } else if (!line.startsWith("#") && pendingBw >= 0L) {
                if (pendingBw > bestBw) {
                    bestBw = pendingBw;
                    bestUrl = resolveUri(masterUrl, line);
                }
                pendingBw = -1L;
            }
        }
        return bestUrl;
    }

    private static List<SegmentSpec> parseHlsSegments(Context ctx, String playlistUrl, String text) throws IOException {
        List<SegmentSpec> out = new ArrayList<>();
        String[] lines = text.split("\\r?\\n");
        long nextRangeOffset = 0L;
        long pendingRangeLen = -1L;
        long pendingRangeOff = -1L;

        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty()) continue;
            if (line.startsWith("#EXT-X-KEY:")) {
                String method = extractAttr(line, "METHOD");
                if (method != null && !"NONE".equalsIgnoreCase(method)) {
                    throw new IOException(str(ctx, "morphe_audio_export_drm",
                            "This track is protected/encrypted and cannot be exported.")
                            + " [HLS_KEY:" + method + "]");
                }
            } else if (line.startsWith("#EXT-X-MAP:")) {
                String uri = extractAttr(line, "URI");
                if (uri != null && !uri.isEmpty()) {
                    long off = 0L;
                    long len = -1L;
                    String br = extractAttr(line, "BYTERANGE");
                    if (br != null) {
                        long[] parsed = parseByteRange(br, 0L);
                        len = parsed[0];
                        off = parsed[1];
                    }
                    out.add(new SegmentSpec(resolveUri(playlistUrl, uri), off, len));
                }
            } else if (line.startsWith("#EXT-X-BYTERANGE:")) {
                long[] parsed = parseByteRange(line.substring("#EXT-X-BYTERANGE:".length()).trim(), nextRangeOffset);
                pendingRangeLen = parsed[0];
                pendingRangeOff = parsed[1];
                nextRangeOffset = pendingRangeOff + pendingRangeLen;
            } else if (!line.startsWith("#")) {
                String resolved = resolveUri(playlistUrl, line);
                out.add(new SegmentSpec(resolved, pendingRangeOff >= 0L ? pendingRangeOff : 0L, pendingRangeLen));
                pendingRangeLen = -1L;
                pendingRangeOff = -1L;
            }
        }
        return out;
    }

    private static String extractAttr(String line, String attr) {
        String key = attr + "=";
        int idx = line.indexOf(key);
        if (idx < 0) return null;
        int s = idx + key.length();
        if (s >= line.length()) return null;
        if (line.charAt(s) == '"') {
            int e = line.indexOf('"', s + 1);
            return e > s ? line.substring(s + 1, e) : null;
        }
        int e = line.indexOf(',', s);
        return (e > s ? line.substring(s, e) : line.substring(s)).trim();
    }

    private static long[] parseByteRange(String s, long defaultOffset) {
        int at = s.indexOf('@');
        if (at >= 0) {
            long len = Long.parseLong(s.substring(0, at).trim());
            long off = Long.parseLong(s.substring(at + 1).trim());
            return new long[]{len, off};
        }
        return new long[]{Long.parseLong(s.trim()), defaultOffset};
    }

    private static String resolveUri(String baseUrl, String ref) {
        try {
            return new URI(baseUrl).resolve(ref).toString();
        } catch (Throwable ignored) {
            return ref;
        }
    }

    // ------------------------------------------------------------ Public Export Runners

    static void runOriginalExport(Activity activity, TrackSnapshot snap, PreparedSource src) {
        final AtomicBoolean cancelled = new AtomicBoolean(false);
        final ProgressUi ui = showProgressDialog(activity,
                str(activity, "morphe_audio_exporting_original", "Saving original audio…"),
                cancelled);

        new Thread(() -> {
            File tmpRaw = null;
            File tmpMux = null;
            try {
                File cacheDir = activity.getCacheDir();
                tmpRaw = File.createTempFile("morphe_raw_", ".bin", cacheDir);
                fetchSegmentsToFile(src, tmpRaw, cancelled, p -> ui.update(Math.round(p * 90f)));
                checkCancelled(cancelled);

                String ext = detectExtension(tmpRaw, snap.url);
                String mime = mimeForExtension(ext);
                File finalSource = tmpRaw;

                if (src.isHls && (".m4s".equals(ext) || ".ts".equals(ext) || ".m4a".equals(ext))) {
                    tmpMux = File.createTempFile("morphe_remux_", ".m4a", cacheDir);
                    if (remuxAudioTrack(tmpRaw, tmpMux, cancelled)) {
                        finalSource = tmpMux;
                        ext = ".m4a";
                        mime = "audio/mp4";
                    } else if (".m4s".equals(ext)) {
                        ext = ".m4a";
                        mime = "audio/mp4";
                    }
                }
                checkCancelled(cancelled);

                String fileName = sanitizeFileName(snap.title) + ext;
                saveDocument(activity, finalSource, mime, fileName, ui, cancelled);
                if (finalSource == tmpMux) tmpMux = null; else tmpRaw = null;
            } catch (CancelledException ce) {
                ui.done(str(activity, "morphe_audio_export_cancelled", "Export cancelled"));
            } catch (Throwable t) {
                ui.done(fmt(activity, "morphe_audio_export_err_fmt", "Export failed: %1$s",
                        t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()));
            } finally {
                deleteQuietly(tmpRaw);
                deleteQuietly(tmpMux);
            }
        }, "morphe-export-original").start();
    }

    static void runConvertedExport(Activity activity, TrackSnapshot snap, PreparedSource src, Options opt) {
        final AtomicBoolean cancelled = new AtomicBoolean(false);
        final ProgressUi ui = showProgressDialog(activity,
                "vi".equals(activity.getResources().getConfiguration().locale.getLanguage()) ? "Đang chuyển định dạng…" : "Converting audio…",
                cancelled);

        new Thread(() -> {
            File tmpRaw = null;
            File tmpOut = null;
            File tmpWavForMp3 = null;
            try {
                File cacheDir = activity.getCacheDir();
                tmpRaw = File.createTempFile("morphe_src_", ".bin", cacheDir);
                fetchSegmentsToFile(src, tmpRaw, cancelled, p -> ui.update(Math.round(p * 28f)));
                checkCancelled(cancelled);

                String ext;
                String mime;
                if (opt.format == Format.WAV) {
                    ext = ".wav";
                    mime = "audio/wav";
                } else if (opt.format == Format.FLAC) {
                    ext = ".flac";
                    mime = "audio/flac";
                } else {
                    ext = ".mp3";
                    mime = "audio/mpeg";
                }

                tmpOut = File.createTempFile("morphe_out_", ext, cacheDir);
                if (opt.format == Format.MP3) {
                    tmpWavForMp3 = File.createTempFile("morphe_mp3in_", ".wav", cacheDir);
                    convertAudio(tmpRaw, tmpWavForMp3, Format.WAV, 16,
                            true, cancelled, p -> ui.update(28 + Math.round(p * 28f)));
                    checkCancelled(cancelled);
                    ui.update(56);
                    int ch = Math.max(1, Math.min(2, readWavChannels(tmpWavForMp3)));
                    encodeWithProgress(tmpWavForMp3,tmpOut,opt.mp3BitrateKbps,ch,ui);
                } else {
                    convertAudio(tmpRaw, tmpOut, opt.format, opt.bitDepth,
                            false, cancelled, p -> ui.update(28 + Math.round(p * 60f)));
                }
                checkCancelled(cancelled);

                String fileName = sanitizeFileName(snap.title) + ext;
                saveDocument(activity, tmpOut, mime, fileName, ui, cancelled);
                tmpOut = null;
            } catch (CancelledException ce) {
                ui.done(str(activity, "morphe_audio_export_cancelled", "Export cancelled"));
            } catch (Throwable t) {
                ui.done(fmt(activity, "morphe_audio_export_err_fmt", "Export failed: %1$s",
                        t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()));
            } finally {
                deleteQuietly(tmpRaw);
                deleteQuietly(tmpWavForMp3);
                deleteQuietly(tmpOut);
            }
        }, "morphe-export-processed").start();
    }

    // Pick the destination only after the actual source extension is known.
    private static void saveDocument(Activity activity, File file, String mime, String title,
                                     ProgressUi progress, AtomicBoolean cancelled) {
        MAIN.post(() -> {
            progress.saving();
            if (cancelled.get()) { progress.close(); deleteQuietly(file); return; }
            SafFolderPickerFragment.Callback callback=new SafFolderPickerFragment.Callback() {
                public void onCancelled() { progress.close(); deleteQuietly(file); }
                public void onFilePicked(Uri uri) {
                    progress.saving();
                    new Thread(() -> {
                        boolean vi = "vi".equals(activity.getResources().getConfiguration().locale.getLanguage());
                        try {
                            copyFileToUri(activity,file,uri,cancelled,p -> progress.update(90+Math.round(p*9)));
                            progress.complete(vi ? "Đã lưu tệp" : "File saved");
                        } catch (Exception e) {
                            progress.done(vi ? "Không thể lưu tệp" : "Could not save file");
                        } finally { deleteQuietly(file); }
                    },"nql-save-document").start();
                }
            };
            String path=activity.getSharedPreferences("nql_soundcloud",0).getString("saveTree","");
            if (path.isEmpty()) {
                progress.close();
                SafFolderPickerFragment.createFile(activity,mime,title,callback);
                return;
            }
            new Thread(()->{
                try {
                    Uri tree=Uri.parse(path);
                    Uri parent=android.provider.DocumentsContract.buildDocumentUriUsingTree(tree,
                        android.provider.DocumentsContract.getTreeDocumentId(tree));
                    Uri created=android.provider.DocumentsContract.createDocument(activity.getContentResolver(),parent,mime,title);
                    if (created==null) throw new IOException("Cannot create file");
                    callback.onFilePicked(created);
                } catch (Exception lost) {
                    MAIN.post(()->{
                        progress.close();
                        SafFolderPickerFragment.createFile(activity,mime,title,callback);
                    });
                }
            },"nql-create-document").start();
        });
    }

    private interface FloatSink {
        void accept(double[] interleaved, int frames) throws IOException;
        void finish() throws IOException;
    }

    private interface ProgressCallback {
        void onProgress(float fraction);
    }

    private static void convertAudio(
            File srcMediaFile,
            File dstFile,
            Format outFormat,
            int bitDepth,
            boolean mp3RateGuard,
            AtomicBoolean cancelled,
            ProgressCallback progress
    ) throws IOException {
        MediaExtractor extractor = new MediaExtractor();
        MediaCodec codec = null;
        try {
            extractor.setDataSource(srcMediaFile.getAbsolutePath());
            int audioTrack = -1;
            MediaFormat inFormat = null;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat mf = extractor.getTrackFormat(i);
                String mime = mf.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/")) {
                    audioTrack = i;
                    inFormat = mf;
                    break;
                }
            }
            if (audioTrack < 0 || inFormat == null) {
                throw new IOException("No audio track found in source media.");
            }
            extractor.selectTrack(audioTrack);

            int sampleRate = inFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)
                    ? inFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 44100;
            int channels = inFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
                    ? inFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;
            long durationUs = inFormat.containsKey(MediaFormat.KEY_DURATION)
                    ? inFormat.getLong(MediaFormat.KEY_DURATION) : 0L;

            String mime = inFormat.getString(MediaFormat.KEY_MIME);
            codec = MediaCodec.createDecoderByType(mime);
            codec.configure(inFormat, null, null, 0);
            codec.start();

            int outSampleRate = sampleRate;
            CubicResampler mp3Downsampler = null;
            if (mp3RateGuard && sampleRate > 48000) {
                outSampleRate = (sampleRate % 44100 == 0) ? 44100 : 48000;
                mp3Downsampler = new CubicResampler();
                mp3Downsampler.configure(sampleRate, outSampleRate, channels);
            }

            final FloatSink sink;
            if (outFormat == Format.FLAC) {
                final FlacStreamEncoder flac = new FlacStreamEncoder(dstFile, outSampleRate, channels, bitDepth);
                sink = new FloatSink() {
                    @Override public void accept(double[] interleaved, int frames) throws IOException {
                        flac.writeFrames(interleaved, frames);
                    }
                    @Override public void finish() throws IOException {
                        flac.finish();
                        flac.close();
                    }
                };
            } else {
                final WavWriter wav = new WavWriter(dstFile, outSampleRate, channels, bitDepth);
                sink = new FloatSink() {
                    @Override public void accept(double[] interleaved, int frames) throws IOException {
                        wav.writeFrames(interleaved, frames);
                    }
                    @Override public void finish() throws IOException {
                        wav.finishAndClose();
                    }
                };
            }

            double[] converted = new double[0];
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean inEos = false;
            boolean outEos = false;
            int pcmEncoding = inFormat.containsKey(MediaFormat.KEY_PCM_ENCODING)
                    ? inFormat.getInteger(MediaFormat.KEY_PCM_ENCODING) : 2;
            double[] decodeBuf = new double[CHUNK_FRAMES * channels];

            try {
                while (!outEos) {
                    checkCancelled(cancelled);

                    if (!inEos) {
                        int inIdx = codec.dequeueInputBuffer(10_000L);
                        if (inIdx >= 0) {
                            ByteBuffer inBuf = codec.getInputBuffer(inIdx);
                            int sampleSize = extractor.readSampleData(inBuf, 0);
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                inEos = true;
                            } else {
                                long pts = extractor.getSampleTime();
                                codec.queueInputBuffer(inIdx, 0, sampleSize, pts, 0);
                                extractor.advance();
                            }
                        }
                    }

                    int outIdx = codec.dequeueOutputBuffer(info, 10_000L);
                    if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        MediaFormat of = codec.getOutputFormat();
                        if (of.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                            pcmEncoding = of.getInteger(MediaFormat.KEY_PCM_ENCODING);
                        }
                    } else if (outIdx >= 0) {
                        if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outEos = true;
                        }
                        if (info.size > 0) {
                            ByteBuffer ob = codec.getOutputBuffer(outIdx);
                            ob.order(ByteOrder.nativeOrder());
                            ob.position(info.offset);
                            ob.limit(info.offset + info.size);

                            boolean isFloat = (pcmEncoding == 4);
                            int sampleBytes = isFloat ? 4 : 2;
                            int frameBytes = sampleBytes * channels;
                            int frames = ob.remaining() / frameBytes;
                            if (frames > 0) {
                                int samples = frames * channels;
                                if (decodeBuf.length < samples) decodeBuf = new double[samples];
                                if (isFloat) {
                                    for (int i = 0; i < samples; i++) decodeBuf[i] = ob.getFloat();
                                } else {
                                    for (int i = 0; i < samples; i++) decodeBuf[i] = ob.getShort() / 32768.0;
                                }

                                if (mp3Downsampler == null) {
                                    sink.accept(decodeBuf,frames);
                                } else {
                                    int need = mp3Downsampler.estimateMaxOutFrames(frames)*channels;
                                    if (converted.length<need) converted = new double[need];
                                    int count = mp3Downsampler.process(decodeBuf,frames,converted);
                                    if (count>0) sink.accept(converted,count);
                                }
                                if (durationUs > 0L && info.presentationTimeUs > 0L) {
                                    progress.onProgress(Math.min(1f, (float) info.presentationTimeUs / durationUs));
                                }
                            }
                        }
                        codec.releaseOutputBuffer(outIdx, false);
                    }
                }

            } finally {
                sink.finish();
            }
        } finally {
            try { if (codec != null) { codec.stop(); codec.release(); } } catch (Throwable ignored) {}
            try { extractor.release(); } catch (Throwable ignored) {}
        }
    }

    private static void fetchSegmentsToFile(
            PreparedSource src, File out, AtomicBoolean cancelled, ProgressCallback progress
    ) throws IOException {
        byte[] buf = new byte[16384];
        long totalBytesRead = 0L;
        long lastProgressUpdate = 0L;
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(out))) {
            int total = src.segments.size();
            for (int i = 0; i < total; i++) {
                checkCancelled(cancelled);
                SegmentSpec seg = src.segments.get(i);
                InputStream in = openSourceStream(src, seg);
                if (in == null) {
                    throw new IOException("Failed to open direct audio stream.");
                }
                try {
                    int n;
                    while ((n = in.read(buf)) >= 0) {
                        checkCancelled(cancelled);
                        if (n > 0) {
                            bos.write(buf, 0, n);
                            totalBytesRead += n;
                            if (total == 1 && totalBytesRead - lastProgressUpdate >= 65536L) {
                                lastProgressUpdate = totalBytesRead;
                                long denom = seg.length > 0L ? seg.length : src.estimatedTotalBytes;
                                if (denom > 0L) {
                                    progress.onProgress(Math.min(0.95f, (float) totalBytesRead / denom));
                                }
                            }
                        }
                    }
                } finally {
                    closeQuietly(in);
                }
                progress.onProgress((i + 1f) / Math.max(1, total));
            }
        }
    }

    private static boolean remuxAudioTrack(File srcFile, File dstM4a, AtomicBoolean cancelled) {
        MediaExtractor ex = new MediaExtractor();
        MediaMuxer mux = null;
        try {
            ex.setDataSource(srcFile.getAbsolutePath());
            int audioIdx = -1;
            MediaFormat fmt = null;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime != null && ("audio/mp4a-latm".equals(mime) || "audio/alac".equals(mime))) {
                    audioIdx = i;
                    fmt = f;
                    break;
                }
            }
            if (audioIdx < 0 || fmt == null) return false;
            ex.selectTrack(audioIdx);
            mux = new MediaMuxer(dstM4a.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int muxTrack = mux.addTrack(fmt);
            mux.start();

            ByteBuffer buf = ByteBuffer.allocate(256 * 1024);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            while (true) {
                checkCancelled(cancelled);
                int sz = ex.readSampleData(buf, 0);
                if (sz < 0) break;
                info.offset = 0;
                info.size = sz;
                info.presentationTimeUs = Math.max(0L, ex.getSampleTime());
                info.flags = ex.getSampleFlags();
                mux.writeSampleData(muxTrack, buf, info);
                ex.advance();
            }
            mux.stop();
            return dstM4a.length() > 0L;
        } catch (Throwable ignored) {
            return false;
        } finally {
            try { if (mux != null) mux.release(); } catch (Throwable ignored) {}
            try { ex.release(); } catch (Throwable ignored) {}
        }
    }

    private static void copyFileToUri(Context ctx, File src, Uri dstUri, AtomicBoolean cancelled, ProgressCallback progress) throws IOException {
        long total = Math.max(1L, src.length());
        long copied = 0L;
        byte[] buf = new byte[16384];
        try (InputStream in = new BufferedInputStream(new FileInputStream(src));
             OutputStream out = ctx.getContentResolver().openOutputStream(dstUri, "w")) {
            if (out == null) throw new IOException("Cannot open output stream.");
            int n;
            while ((n = in.read(buf)) >= 0) {
                checkCancelled(cancelled);
                if (n > 0) {
                    out.write(buf, 0, n);
                    copied += n;
                    progress.onProgress(Math.min(1f, (float) copied / total));
                }
            }
            out.flush();
        }
    }

    private static String detectExtension(File f, String url) {
        byte[] head = new byte[12];
        int n = 0;
        try (FileInputStream fis = new FileInputStream(f)) {
            n = fis.read(head);
        } catch (Throwable ignored) {
        }
        if (n >= 3 && head[0] == 'I' && head[1] == 'D' && head[2] == '3') return ".mp3";
        if (n >= 2 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xE0) == 0xE0) return ".mp3";
        if (n >= 8 && head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p') return ".m4a";
        if (n >= 4 && head[0] == 'O' && head[1] == 'g' && head[2] == 'g' && head[3] == 'S') return ".ogg";
        if (n >= 4 && head[0] == 'f' && head[1] == 'L' && head[2] == 'a' && head[3] == 'C') return ".flac";
        if (n >= 1 && head[0] == 0x47) return ".ts";
        if (url != null) {
            String l = url.toLowerCase(Locale.ROOT);
            if (l.contains(".mp3")) return ".mp3";
            if (l.contains(".m4a") || l.contains(".mp4")) return ".m4a";
            if (l.contains(".opus") || l.contains(".ogg")) return ".ogg";
            if (l.contains(".flac")) return ".flac";
        }
        return ".mp3";
    }

    private static String mimeForExtension(String ext) {
        if (".m4a".equals(ext) || ".m4s".equals(ext)) return "audio/mp4";
        if (".ogg".equals(ext)) return "audio/ogg";
        if (".flac".equals(ext)) return "audio/flac";
        if (".wav".equals(ext)) return "audio/wav";
        if (".ts".equals(ext)) return "video/mp2t";
        return "audio/mpeg";
    }

    private static void encodeWithProgress(File wav,File mp3,int kbps,int channels,ProgressUi ui) throws IOException {
        // Our PCM writer stores bytes per second at offset 28. jump3r writes CBR.
        long rate;
        try (RandomAccessFile input=new RandomAccessFile(wav,"r")) {
            input.seek(28);
            rate=Integer.reverseBytes(input.readInt());
        }
        long expected=Math.max(1L,(wav.length()-44)*kbps*125L/Math.max(1L,rate));
        java.util.Timer timer=new java.util.Timer("nql-mp3-progress",true);
        try {
            timer.schedule(new java.util.TimerTask(){
                @Override public void run(){
                    ui.update(56+(int)Math.min(33L,34L*mp3.length()/expected));
                }
            },0L,400L);
            Mp3StreamEncoder.encodeWavToMp3(wav,mp3,kbps,channels);
        } finally { timer.cancel(); }
    }

    private static int readWavChannels(File wav) {
        try (RandomAccessFile raf = new RandomAccessFile(wav, "r")) {
            raf.seek(22L);
            int lo = raf.read();
            int hi = raf.read();
            return Math.max(1, (hi << 8) | lo);
        } catch (Throwable ignored) {
            return 2;
        }
    }

    private static String sanitizeFileName(String raw) {
        if (raw == null) return "SoundCloud_Track";
        String cleaned = raw.replaceAll("[\\\\/:*?\"<>|\\x00-\\x1F]", "_").trim();
        while (cleaned.endsWith(".") || cleaned.endsWith(" ")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1).trim();
        }
        if (cleaned.length() > 160) cleaned = cleaned.substring(0, 160).trim();
        return cleaned.isEmpty() ? "SoundCloud_Track" : cleaned;
    }

    private static final class WavWriter {
        private final RandomAccessFile raf;
        private final int sampleRate;
        private final int channels;
        private final int bitDepth;
        private final byte[] outBuf = new byte[16384];
        private long dataBytes;

        WavWriter(File file, int sampleRate, int channels, int bitDepth) throws IOException {
            this.raf = new RandomAccessFile(file, "rw");
            this.sampleRate = sampleRate;
            this.channels = channels;
            this.bitDepth = bitDepth;
            raf.write(new byte[44]);
        }

        void writeFrames(double[] interleaved, int frames) throws IOException {
            int samples = frames * channels;
            int bytesPerSample = bitDepth / 8;
            int pos = 0;

            for (int i = 0; i < samples; i++) {
                double v = interleaved[i];
                if (v > 1.0) v = 1.0;
                else if (v < -1.0) v = -1.0;

                if (bitDepth == 32) {
                    int bits = Float.floatToRawIntBits((float) v);
                    outBuf[pos++] = (byte) (bits & 0xFF);
                    outBuf[pos++] = (byte) ((bits >>> 8) & 0xFF);
                    outBuf[pos++] = (byte) ((bits >>> 16) & 0xFF);
                    outBuf[pos++] = (byte) ((bits >>> 24) & 0xFF);
                } else if (bitDepth == 24) {
                    int s = (int) Math.round(v * 8388607.0);
                    if (s > 8388607) s = 8388607;
                    if (s < -8388608) s = -8388608;
                    outBuf[pos++] = (byte) (s & 0xFF);
                    outBuf[pos++] = (byte) ((s >>> 8) & 0xFF);
                    outBuf[pos++] = (byte) ((s >>> 16) & 0xFF);
                } else {
                    int s = (int) Math.round(v * 32767.0);
                    if (s > 32767) s = 32767;
                    if (s < -32768) s = -32768;
                    outBuf[pos++] = (byte) (s & 0xFF);
                    outBuf[pos++] = (byte) ((s >>> 8) & 0xFF);
                }

                if (pos + bytesPerSample > outBuf.length) {
                    raf.write(outBuf, 0, pos);
                    dataBytes += pos;
                    pos = 0;
                }
            }
            if (pos > 0) {
                raf.write(outBuf, 0, pos);
                dataBytes += pos;
            }
        }

        void finishAndClose() throws IOException {
            int audioFormat = (bitDepth == 32) ? 3 : 1;
            int blockAlign = channels * (bitDepth / 8);
            long byteRate = (long) sampleRate * blockAlign;
            long riffSize = 36L + dataBytes;

            ByteBuffer hdr = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
            hdr.put(new byte[]{'R', 'I', 'F', 'F'});
            hdr.putInt((int) riffSize);
            hdr.put(new byte[]{'W', 'A', 'V', 'E'});
            hdr.put(new byte[]{'f', 'm', 't', ' '});
            hdr.putInt(16);
            hdr.putShort((short) audioFormat);
            hdr.putShort((short) channels);
            hdr.putInt(sampleRate);
            hdr.putInt((int) byteRate);
            hdr.putShort((short) blockAlign);
            hdr.putShort((short) bitDepth);
            hdr.put(new byte[]{'d', 'a', 't', 'a'});
            hdr.putInt((int) dataBytes);

            raf.seek(0L);
            raf.write(hdr.array());
            raf.close();
        }
    }

    // ------------------------------------------------------------ Progress UI & Utils

    private static ProgressUi showProgressDialog(Activity a,String title,AtomicBoolean cancelled) {
        return new ProgressUi(a,title);
    }
    private static final class ProgressUi {
        private static final String CHANNEL="nql_audio_export";
        private static final java.util.concurrent.atomic.AtomicInteger ids=new java.util.concurrent.atomic.AtomicInteger(42700);
        final Context ctx;
        final int id=ids.incrementAndGet();
        final android.app.NotificationManager manager;
        String title;
        long last;
        int value=-1;
        ProgressUi(Activity a,String label) {
            ctx=a.getApplicationContext();
            manager=(android.app.NotificationManager)ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            title=label;
            try {
                if(android.os.Build.VERSION.SDK_INT>=26)
                    manager.createNotificationChannel(new android.app.NotificationChannel(CHANNEL,
                        vi()?"Tải xuống":"Downloads",android.app.NotificationManager.IMPORTANCE_LOW));
            } catch(RuntimeException ignored) {}
            post(-1);
        }
        boolean vi(){return "vi".equals(ctx.getResources().getConfiguration().locale.getLanguage());}
        synchronized void saving(){title=vi()?"Đang lưu tệp…":"Saving file…";post(90);}
        synchronized void update(int n) {
            if(n<=value || (n<100 && android.os.SystemClock.elapsedRealtime()-last<350))return;
            post(n);
        }
        private void post(int n) {
            value=n;
            last=android.os.SystemClock.elapsedRealtime();
            try {
                android.app.Notification.Builder b=android.os.Build.VERSION.SDK_INT>=26?
                    new android.app.Notification.Builder(ctx,CHANNEL):new android.app.Notification.Builder(ctx);
                manager.notify(CHANNEL,id,b.setSmallIcon(android.R.drawable.stat_sys_download)
                    .setContentTitle(title).setContentText(n<0?null:n+"%").setOnlyAlertOnce(true)
                    .setCategory(android.app.Notification.CATEGORY_PROGRESS).setOngoing(true)
                    .setProgress(100,Math.max(0,n),n<0).build());
            } catch(RuntimeException ignored) {}
        }
        void close(){try{manager.cancel(CHANNEL,id);}catch(RuntimeException ignored){}}
        synchronized void complete(String message){
            title=message;
            post(100);
            MAIN.postDelayed(this::close,1400L);
            MAIN.post(()->android.widget.Toast.makeText(ctx,message,android.widget.Toast.LENGTH_SHORT).show());
        }
        void done(String message){
            close();
            MAIN.post(()->android.widget.Toast.makeText(ctx,message,android.widget.Toast.LENGTH_SHORT).show());
        }
    }

    private static final class CancelledException extends IOException {}

    private static void checkCancelled(AtomicBoolean cancelled) throws CancelledException {
        if (cancelled.get()) throw new CancelledException();
    }

    private static void closeQuietly(java.io.Closeable c) {
        if (c != null) try { c.close(); } catch (Throwable ignored) {}
    }

    private static void deleteQuietly(File f) {
        if (f != null && f.exists()) {
            try { f.delete(); } catch (Throwable ignored) {}
        }
    }

    private static String str(Context ctx, String key, String en) {
        return PatchStrings.get(ctx, key, en);
    }

    private static String fmt(Context ctx, String key, String en, Object... args) {
        return PatchStrings.fmt(ctx, key, en, args);
    }
}
