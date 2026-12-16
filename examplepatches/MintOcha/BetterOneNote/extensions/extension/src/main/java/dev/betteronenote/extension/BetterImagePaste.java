package dev.betteronenote.extension;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ResultReceiver;
import android.util.Log;
import android.view.ContentInfo;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputConnectionWrapper;
import android.view.inputmethod.InputContentInfo;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Enables image pasting into OneNote's canvas from Android keyboards (Gboard, Samsung Keyboard,
 * SwiftKey, etc.), system clipboard (Ctrl+V and context menu Paste), and Android 12+ drag/drop.
 */
@SuppressWarnings("unused")
public final class BetterImagePaste {
    private static final String TAG = "BetterOneNote";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final AtomicInteger FILE_SEQ = new AtomicInteger(0);

    private static final String CACHE_DIR_NAME = "better_pasted_images";
    private static final long STALE_FILE_AGE_MS = 5L * 60L * 1000L;
    private static final long MAX_IMAGE_BYTES = 50L * 1024L * 1024L;

    private static final String DISABLE_CLIPBOARD_OPT = "inputType=DisableClipboard";
    private static final String EDITOR_INFO_MIME_KEY_ANDROIDX =
        "androidx.core.view.inputmethod.EditorInfoCompat.CONTENT_MIME_TYPES";
    private static final String EDITOR_INFO_MIME_KEY_SUPPORT =
        "android.support.v13.view.inputmethod.EditorInfoCompat.CONTENT_MIME_TYPES";

    private static final String COMMIT_ACTION_ANDROIDX =
        "androidx.core.view.inputmethod.InputConnectionCompat.COMMIT_CONTENT";
    private static final String COMMIT_ACTION_SUPPORT =
        "android.support.v13.view.inputmethod.InputConnectionCompat.COMMIT_CONTENT";

    private static final String[] IMAGE_MIME_TYPES = {
        "image/png",
        "image/jpeg",
        "image/jpg",
        "image/gif",
        "image/webp",
        "image/bmp",
        "image/heic",
        "image/heif",
        "image/*",
    };

    private static volatile WeakReference<View> activeCanvasView = new WeakReference<>(null);
    private static final WeakHashMap<View, Boolean> receiveContentAttached = new WeakHashMap<>();

    private BetterImagePaste() {}

    // Hooked at start of ONMAirspacePageHostWindow.onMAMCreateInputConnection(EditorInfo)
    public static void onCanvasViewActive(View view) {
        if (view == null) return;
        activeCanvasView = new WeakReference<>(view);
        if (Build.VERSION.SDK_INT >= 31) {
            Api31Helper.attachReceiveContentListener(view);
        }
    }

    // Hooked right after EditorInfo.privateImeOptions is assigned in onMAMCreateInputConnection
    public static void configureEditorInfo(EditorInfo editorInfo) {
        if (editorInfo == null) return;
        if (DISABLE_CLIPBOARD_OPT.equals(editorInfo.privateImeOptions)) {
            editorInfo.privateImeOptions = null;
        }
        if (Build.VERSION.SDK_INT >= 25) {
            editorInfo.contentMimeTypes = IMAGE_MIME_TYPES;
        }
        if (editorInfo.extras == null) {
            editorInfo.extras = new Bundle();
        }
        editorInfo.extras.putStringArray(EDITOR_INFO_MIME_KEY_ANDROIDX, IMAGE_MIME_TYPES);
        editorInfo.extras.putStringArray(EDITOR_INFO_MIME_KEY_SUPPORT, IMAGE_MIME_TYPES);
    }

    // Hooked before return-object in ONMAirspacePageHostWindow.onMAMCreateInputConnection
    public static InputConnection wrapInputConnection(InputConnection ic) {
        if (ic == null) return null;
        BetterPageBridge.onInputConnectionActive(ic);
        if (ic instanceof ImagePasteInputConnection) {
            return ic;
        }
        return new ImagePasteInputConnection(ic);
    }

    // Hooked at start of ClipboardImpl.getImageMimeType(ClipData)
    public static String resolveClipboardImageFormat(ClipData clipData) {
        if (clipData == null) return null;
        ClipDescription desc = clipData.getDescription();
        if (desc == null || desc.hasMimeType("text/plain") || desc.hasMimeType("text/html")) {
            return null;
        }
        // Let OneNote's original code return its exact format token for PNG/JPEG/BMP.
        if (desc.hasMimeType("image/png")
            || desc.hasMimeType("image/jpeg")
            || desc.hasMimeType("image/jpg")
            || desc.hasMimeType("image/bmp")) {
            return null;
        }
        // Advertise WebP, GIF, HEIC, AVIF, etc. as PNG so native OneNote enables Paste.
        if (desc.hasMimeType("image/*")) {
            return "PNG";
        }
        return null;
    }

    // Hooked at start of ContextMenuManager.isClipBoardEmpty()
    // Uses only getPrimaryClipDescription() so Android 12+ does not show a spurious paste toast.
    public static boolean hasImageMimeOnClipboard(Object contextMenuManager) {
        Context ctx = resolveContext(contextMenuManager);
        if (ctx == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return false;
            ClipDescription desc = cm.getPrimaryClipDescription();
            return isPureImageDescription(desc);
        } catch (Throwable t) {
            return false;
        }
    }

    // Hooked at start of ContextMenuManager.performMenuAction(ContextMenuOperations, InputInfoType)
    public static boolean tryHandlePasteMenuAction(Object contextMenuManager, Object operation) {
        if (!(operation instanceof Enum) || !"PASTE_CONTENT".equals(((Enum<?>) operation).name())) {
            return false;
        }
        return tryPasteExternalClipboardImage(contextMenuManager);
    }

    // Hooked at start of ContextMenuManager.pasteFromClipboard(InputInfoType)
    public static boolean tryPasteExternalClipboardImage(Object contextMenuManager) {
        if (!BetterPageBridge.hasPageViewModel()) return false;
        Context ctx = resolveContext(contextMenuManager);
        if (ctx == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return false;
            ClipDescription desc = cm.getPrimaryClipDescription();
            if (!isPureImageDescription(desc)) return false;

            ClipData clip = cm.getPrimaryClip();
            List<Uri> uris = extractExternalImageUris(ctx, clip);
            if (uris.isEmpty()) return false;

            dismissContextMenu(contextMenuManager);
            for (Uri uri : uris) {
                insertImageUriAsync(ctx, uri, null, false);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "tryPasteExternalClipboardImage failed", t);
            return false;
        }
    }

    private static boolean isPureImageDescription(ClipDescription desc) {
        return desc != null
            && !desc.hasMimeType("text/plain")
            && !desc.hasMimeType("text/html")
            && desc.hasMimeType("image/*");
    }

    private static List<Uri> extractExternalImageUris(Context ctx, ClipData clip) {
        List<Uri> result = new ArrayList<>();
        if (clip == null) return result;
        ClipDescription desc = clip.getDescription();
        String ownPackage = ctx.getPackageName();
        int count = clip.getItemCount();
        for (int i = 0; i < count; i++) {
            ClipData.Item item = clip.getItemAt(i);
            if (item == null) continue;
            Uri uri = item.getUri();
            if (uri == null) continue;
            if (ownPackage != null && ownPackage.equals(uri.getAuthority())) continue;
            if (isImageUri(ctx, desc, uri)) {
                result.add(uri);
            }
        }
        return result;
    }

    private static boolean isImageUri(Context ctx, ClipDescription desc, Uri uri) {
        if (desc != null && desc.hasMimeType("image/*")) {
            return true;
        }
        try {
            String mime = ctx.getContentResolver().getType(uri);
            return mime != null && mime.startsWith("image/");
        } catch (Throwable t) {
            return false;
        }
    }

    private static void dismissContextMenu(Object contextMenuManager) {
        if (contextMenuManager == null) return;
        try {
            contextMenuManager.getClass().getMethod("hideContextMenu").invoke(contextMenuManager);
        } catch (Throwable ignored) {}
    }

    private static Context resolveContext(Object contextMenuManager) {
        View canvas = activeCanvasView.get();
        if (canvas != null && canvas.getContext() != null) {
            return canvas.getContext();
        }
        if (contextMenuManager != null) {
            try {
                Field f = contextMenuManager.getClass().getDeclaredField("mAnchorView");
                f.setAccessible(true);
                Object anchor = f.get(contextMenuManager);
                if (anchor instanceof View && ((View) anchor).getContext() != null) {
                    return ((View) anchor).getContext();
                }
            } catch (Throwable ignored) {}
        }
        return BetterWorkspace.getTopActivity();
    }

    private static void insertImageUriAsync(
        Context context,
        Uri uri,
        InputContentInfo permissionHolder,
        boolean openStreamEagerly
    ) {
        final Context appCtx = context.getApplicationContext();
        InputStream eagerStream = null;
        if (openStreamEagerly) {
            try {
                eagerStream = openUriStream(appCtx, uri);
            } catch (Throwable ignored) {}
        }
        final InputStream preOpened = eagerStream;
        IO_EXECUTOR.execute(() -> {
            try {
                File staged = stageImageForOneNote(appCtx, uri, preOpened);
                if (staged == null) {
                    Log.w(TAG, "Failed to stage pasted image: " + uri);
                    return;
                }
                final String path = staged.getAbsolutePath();
                MAIN.post(() -> {
                    if (!BetterPageBridge.insertImage(path)) {
                        Log.w(TAG, "ONMPageViewModel.insertImage failed for " + path);
                    }
                });
            } catch (Throwable t) {
                Log.w(TAG, "Error pasting image: " + uri, t);
            } finally {
                if (permissionHolder != null && Build.VERSION.SDK_INT >= 25) {
                    try {
                        permissionHolder.releasePermission();
                    } catch (Throwable ignored) {}
                }
            }
        });
    }

    private static File stageImageForOneNote(Context appCtx, Uri uri, InputStream preOpened) throws IOException {
        File dir = new File(appCtx.getCacheDir(), CACHE_DIR_NAME);
        if (!dir.exists() && !dir.mkdirs()) {
            if (preOpened != null) {
                try { preOpened.close(); } catch (IOException ignored) {}
            }
            return null;
        }
        pruneStaleFiles(dir);

        InputStream in = preOpened != null ? preOpened : openUriStream(appCtx, uri);
        if (in == null) return null;

        byte[] header = new byte[16];
        int headerLen;
        try (InputStream stream = in) {
            headerLen = readHeader(stream, header);
            if (headerLen <= 0) return null;

            String nativeExt = detectNativeExtension(header, headerLen);
            long now = System.currentTimeMillis();
            int seq = FILE_SEQ.incrementAndGet();

            if (nativeExt != null) {
                File out = new File(dir, "paste_" + now + "_" + seq + "." + nativeExt);
                if (!copyStreamToFile(header, headerLen, stream, out)) {
                    out.delete();
                    return null;
                }
                return out;
            }

            // Non-native format (WebP, GIF, HEIC, AVIF, etc.): stage raw bytes and transcode to PNG.
            File raw = new File(dir, "raw_" + now + "_" + seq + ".tmp");
            try {
                if (!copyStreamToFile(header, headerLen, stream, raw)) {
                    return null;
                }
                Bitmap bmp = decodeBitmap(raw);
                if (bmp == null) return null;
                File out = new File(dir, "paste_" + now + "_" + seq + ".png");
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)) {
                        out.delete();
                        return null;
                    }
                    return out;
                } finally {
                    bmp.recycle();
                }
            } finally {
                raw.delete();
            }
        }
    }

    private static InputStream openUriStream(Context appCtx, Uri uri) throws IOException {
        if ("file".equalsIgnoreCase(uri.getScheme())) {
            String path = uri.getPath();
            return path != null ? new FileInputStream(path) : null;
        }
        ContentResolver cr = appCtx.getContentResolver();
        return cr != null ? cr.openInputStream(uri) : null;
    }

    private static int readHeader(InputStream in, byte[] buf) throws IOException {
        int total = 0;
        while (total < buf.length) {
            int n = in.read(buf, total, buf.length - total);
            if (n < 0) break;
            total += n;
        }
        return total;
    }

    private static String detectNativeExtension(byte[] h, int len) {
        if (len >= 8
            && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G'
            && h[4] == 0x0D && h[5] == 0x0A && h[6] == 0x1A && h[7] == 0x0A) {
            return "png";
        }
        if (len >= 3
            && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (len >= 2 && h[0] == 'B' && h[1] == 'M') {
            return "bmp";
        }
        return null;
    }

    private static boolean copyStreamToFile(byte[] header, int headerLen, InputStream in, File out) throws IOException {
        long written = 0;
        try (FileOutputStream fos = new FileOutputStream(out)) {
            fos.write(header, 0, headerLen);
            written += headerLen;
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                written += n;
                if (written > MAX_IMAGE_BYTES) {
                    return false;
                }
                fos.write(buf, 0, n);
            }
            return true;
        }
    }

    private static Bitmap decodeBitmap(File file) {
        Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
        if (bmp != null) return bmp;
        if (Build.VERSION.SDK_INT >= 28) {
            return Api28Helper.decodeBitmap(file);
        }
        return null;
    }

    private static void pruneStaleFiles(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        long cutoff = System.currentTimeMillis() - STALE_FILE_AGE_MS;
        for (File f : files) {
            if (f.isFile() && f.lastModified() < cutoff) {
                f.delete();
            }
        }
    }

    private static final class ImagePasteInputConnection extends InputConnectionWrapper {
        ImagePasteInputConnection(InputConnection target) {
            super(target, true);
        }

        @Override
        public boolean commitContent(InputContentInfo inputContentInfo, int flags, Bundle opts) {
            if (inputContentInfo == null) return false;
            Uri uri = inputContentInfo.getContentUri();
            if (uri == null || !BetterPageBridge.hasPageViewModel()) return false;
            Context ctx = resolveContext(null);
            if (ctx == null) return false;

            ClipDescription desc = inputContentInfo.getDescription();
            if (desc != null && desc.getMimeTypeCount() > 0 && !desc.hasMimeType("image/*")) {
                return super.commitContent(inputContentInfo, flags, opts);
            }

            boolean requestedPermission = false;
            if ((flags & InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION) != 0) {
                try {
                    inputContentInfo.requestPermission();
                    requestedPermission = true;
                } catch (Throwable t) {
                    Log.w(TAG, "commitContent requestPermission failed", t);
                    return false;
                }
            }

            try {
                super.finishComposingText();
            } catch (Throwable ignored) {}

            insertImageUriAsync(ctx, uri, requestedPermission ? inputContentInfo : null, !requestedPermission);
            return true;
        }

        @Override
        public boolean performPrivateCommand(String action, Bundle data) {
            if (data != null && (COMMIT_ACTION_ANDROIDX.equals(action) || COMMIT_ACTION_SUPPORT.equals(action))) {
                boolean isAndroidx = COMMIT_ACTION_ANDROIDX.equals(action);
                String prefix = isAndroidx
                    ? "androidx.core.view.inputmethod.InputConnectionCompat."
                    : "android.support.v13.view.inputmethod.InputConnectionCompat.";
                ResultReceiver receiver = data.getParcelable(prefix + "CONTENT_RESULT_RECEIVER");
                boolean handled = false;
                try {
                    Uri uri = data.getParcelable(prefix + "CONTENT_URI");
                    ClipDescription desc = data.getParcelable(prefix + "CONTENT_DESCRIPTION");
                    Context ctx = resolveContext(null);
                    if (uri != null && ctx != null && BetterPageBridge.hasPageViewModel()
                        && (desc == null || desc.getMimeTypeCount() == 0 || desc.hasMimeType("image/*"))) {
                        try {
                            super.finishComposingText();
                        } catch (Throwable ignored) {}
                        insertImageUriAsync(ctx, uri, null, true);
                        handled = true;
                    }
                } finally {
                    if (receiver != null) {
                        receiver.send(handled ? 1 : 0, null);
                    }
                }
                if (handled) return true;
            }
            return super.performPrivateCommand(action, data);
        }
    }

    private static final class Api28Helper {
        static Bitmap decodeBitmap(File file) {
            try {
                ImageDecoder.Source src = ImageDecoder.createSource(file);
                return ImageDecoder.decodeBitmap(src, (decoder, info, s) ->
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE)
                );
            } catch (Throwable t) {
                Log.w(TAG, "ImageDecoder decodeBitmap failed", t);
                return null;
            }
        }
    }

    private static final class Api31Helper {
        static void attachReceiveContentListener(View view) {
            synchronized (receiveContentAttached) {
                if (receiveContentAttached.containsKey(view)) return;
                receiveContentAttached.put(view, Boolean.TRUE);
            }
            view.setOnReceiveContentListener(IMAGE_MIME_TYPES, (v, payload) -> {
                if (payload == null) return null;
                ClipData clip = payload.getClip();
                if (clip == null || !BetterPageBridge.hasPageViewModel()) return payload;
                Context ctx = v.getContext();
                if (ctx == null) return payload;

                List<ClipData.Item> remaining = new ArrayList<>();
                ClipDescription desc = clip.getDescription();
                String ownPkg = ctx.getPackageName();
                int count = clip.getItemCount();
                boolean isDrag = payload.getSource() == ContentInfo.SOURCE_DRAG_AND_DROP;
                boolean consumedAny = false;
                for (int i = 0; i < count; i++) {
                    ClipData.Item item = clip.getItemAt(i);
                    if (item == null) continue;
                    Uri u = item.getUri();
                    if (u != null && !(ownPkg != null && ownPkg.equals(u.getAuthority())) && isImageUri(ctx, desc, u)) {
                        insertImageUriAsync(ctx, u, null, isDrag);
                        consumedAny = true;
                    } else {
                        remaining.add(item);
                    }
                }
                if (!consumedAny) return payload;
                if (remaining.isEmpty()) return null;
                ClipData remainingClip = new ClipData(new ClipDescription(desc), remaining.get(0));
                for (int i = 1; i < remaining.size(); i++) {
                    remainingClip.addItem(remaining.get(i));
                }
                return new ContentInfo.Builder(payload).setClip(remainingClip).build();
            });
        }
    }
}
