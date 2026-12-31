/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.AtomicFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.history.LocketVipStore;
import me.toidicakhia.extension.locket.settings.FeatureHandle;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.locket.ui.LocketFilePicker;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.settings.IntSetting;

/** Local wallpaper drawn behind the stock conversation message list. */
public final class LocketChatWallpaper {
    public static final FeatureHandle FEATURE = new FeatureHandle("chatWallpaper");

    private static final IntSetting MODE = new IntSetting(
            "locket_extra_chat_wallpaper_mode", 0, LocketPreferences.PROVIDER);
    private static final String TITLE = "locket.chat_wallpaper";
    private static final int IMAGE_EDGE = 1440;
    private static final int BLUR_EDGE = 64;
    private static final int MAX_SNAP_BYTES = 4 * 1024 * 1024;
    private static final int BLACK = 0xFF000000;
    private static final int IMAGE_SCRIM = 0x99000000;
    private static final ExecutorService FILE_WORKER = Executors.newSingleThreadExecutor();
    private static final ExecutorService SNAP_WORKER = Executors.newSingleThreadExecutor();
    private static final Map<String, Bitmap> SNAP_CACHE = new LinkedHashMap<>(8, 0.75f, true);

    // Accessed on the main thread. Workers publish changes there before invalidating Compose.
    private static Bitmap customImage;
    private static boolean customLoadStarted;
    private static int selectionVersion;
    private static boolean snapLoading;

    private LocketChatWallpaper() {}

    enum Mode {
        STOCK(0, "stock"), CUSTOM_IMAGE(1, "custom_image"), AMOLED(2, "amoled"), BLURRED_SNAP(3, "blurred_snap");

        final int id;
        final String labelKey;

        Mode(int id, String label) {
            this.id = id;
            this.labelKey = TITLE + "_" + label;
        }

        static Mode fromId(int id) {
            return switch (id) {
                case 1 -> CUSTOM_IMAGE;
                case 2 -> AMOLED;
                case 3 -> BLURRED_SNAP;
                default -> STOCK;
            };
        }

        String label() {
            return LocketStrings.t(labelKey);
        }
    }

    public static void markApplied() {
        FEATURE.markApplied();
    }

    public static boolean hasOverride() {
        return savedMode() != Mode.STOCK;
    }

    public static String label() {
        return savedMode().label();
    }

    public static AlertDialog createPicker(Activity host, Runnable onSaved) {
        Mode[] modes = Mode.values();
        String[] labels = new String[modes.length];
        for (int i = 0; i < modes.length; i++) {
            labels[i] = modes[i].label();
        }

        return new AlertDialog.Builder(host)
                .setTitle(LocketStrings.t(TITLE))
                .setSingleChoiceItems(labels, savedMode().ordinal(), (dialog, which) -> {
                    dialog.dismiss();
                    Mode mode = modes[which];
                    if (mode == Mode.CUSTOM_IMAGE && !wallpaperFile(host).getBaseFile().isFile()) {
                        chooseImage(host, onSaved);
                    } else {
                        selectionVersion++;
                        saveMode(host, mode, onSaved);
                    }
                })
                .setNeutralButton(LocketStrings.t("locket.chat_wallpaper_choose_image"),
                        (dialog, which) -> chooseImage(host, onSaved))
                .setNegativeButton(LocketStrings.t("locket.cancel"), null)
                .create();
    }

    /** Called while composing the message list, with the current conversation's GroupMessageView list. */
    public static Object background(Object modifier, List<?> messages) {
        if (!FEATURE.isApplied()) return modifier;
        LocketComposeBridge.observeSettingsTick();
        Mode mode = activeMode();
        Context context = LocketPreferences.getAppContext();
        Bitmap image = switch (mode) {
            case CUSTOM_IMAGE -> customImage(context);
            case BLURRED_SNAP -> blurredSnap(newestThumbnail(messages));
            default -> null;
        };
        if (mode != Mode.AMOLED && image == null) return modifier;

        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        RectF destination = new RectF();
        return LocketComposeBridge.drawBehind(modifier, (canvas, width, height, density) -> {
            if (image != null) {
                drawImage(canvas, width, height, image, paint, destination);
            } else {
                paint.setColor(BLACK);
                canvas.drawRect(0, 0, width, height, paint);
            }
        });
    }

    static Mode savedMode() {
        return Mode.fromId(MODE.get());
    }

    static Mode activeMode() {
        return FEATURE.isActive() ? savedMode() : Mode.STOCK;
    }

    private static void saveMode(Activity host, Mode mode, Runnable onSaved) {
        MODE.set(host, mode.id);
        LocketPreferences.flush(host);
        LocketComposeBridge.notifySettingsChanged();
        notifySaved(onSaved);
    }

    /** Completes a preference change even when the caller has no UI refresh callback. */
    static void notifySaved(Runnable onSaved) {
        if (onSaved != null) onSaved.run();
    }

    private static AtomicFile wallpaperFile(Context context) {
        return new AtomicFile(new File(context.getFilesDir(), "locket-chat-wallpaper.jpg"));
    }

    private static void chooseImage(Activity host, Runnable onSaved) {
        int version = ++selectionVersion;
        Context context = host.getApplicationContext();
        LocketFilePicker.open(host, "image/*", uri -> FILE_WORKER.execute(() -> {
            Bitmap image;
            try {
                image = importImage(context, uri);
            } catch (IOException | RuntimeException e) {
                host.runOnUiThread(() -> LocketUiKit.toast(host,
                        LocketStrings.t("locket.chat_wallpaper_import_failed")));
                return;
            }
            host.runOnUiThread(() -> {
                customImage = image;
                customLoadStarted = true;
                if (version == selectionVersion) {
                    saveMode(host, Mode.CUSTOM_IMAGE, onSaved);
                } else {
                    LocketComposeBridge.notifySettingsChanged();
                }
            });
        }));
    }

    private static Bitmap importImage(Context context, Uri uri) throws IOException {
        Bitmap image;
        if (Build.VERSION.SDK_INT >= 28) {
            image = ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.getContentResolver(), uri),
                    (decoder, info, source) -> {
                        int width = info.getSize().getWidth();
                        int height = info.getSize().getHeight();
                        float scale = Math.min(1f, (float) IMAGE_EDGE / Math.max(width, height));
                        decoder.setTargetSize(Math.max(1, Math.round(width * scale)),
                                Math.max(1, Math.round(height * scale)));
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    });
        } else {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            try (InputStream stream = context.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(stream, null, options);
            }
            prepareDecode(options, IMAGE_EDGE);
            try (InputStream stream = context.getContentResolver().openInputStream(uri)) {
                image = BitmapFactory.decodeStream(stream, null, options);
            }
        }
        if (image == null) throw new IOException("Could not decode wallpaper image");

        AtomicFile file = wallpaperFile(context);
        FileOutputStream output = file.startWrite();
        boolean saved = false;
        try {
            saved = image.compress(Bitmap.CompressFormat.JPEG, 90, output);
            if (!saved) throw new IOException("Could not save wallpaper image");
        } finally {
            if (saved) {
                file.finishWrite(output);
            } else {
                file.failWrite(output);
            }
        }
        return image;
    }

    private static Bitmap customImage(Context context) {
        if (context != null && !customLoadStarted) {
            customLoadStarted = true;
            Handler main = new Handler(Looper.getMainLooper());
            FILE_WORKER.execute(() -> {
                Bitmap image;
                try (InputStream stream = wallpaperFile(context).openRead()) {
                    image = BitmapFactory.decodeStream(stream);
                } catch (IOException | RuntimeException e) {
                    image = null;
                }
                Bitmap loaded = image;
                main.post(() -> {
                    customImage = loaded;
                    LocketComposeBridge.notifySettingsChanged();
                });
            });
        }
        return customImage;
    }

    private static Bitmap blurredSnap(String url) {
        if (url == null) return null;
        if (SNAP_CACHE.containsKey(url)) return SNAP_CACHE.get(url);
        if (!snapLoading) {
            snapLoading = true;
            Handler main = new Handler(Looper.getMainLooper());
            SNAP_WORKER.execute(() -> {
                Bitmap image;
                try {
                    image = loadSnap(url);
                } catch (IOException | RuntimeException e) {
                    image = null;
                }
                Bitmap loaded = image;
                main.post(() -> {
                    SNAP_CACHE.put(url, loaded);
                    if (SNAP_CACHE.size() > 8) {
                        SNAP_CACHE.remove(SNAP_CACHE.keySet().iterator().next());
                    }
                    snapLoading = false;
                    LocketComposeBridge.notifySettingsChanged();
                });
            });
        }
        return null;
    }

    static String newestThumbnail(List<?> messages) {
        if (messages == null || MessageFields.THUMBNAIL == null || MessageFields.SENT_AT == null) return null;
        String newest = null;
        long newestTime = Long.MIN_VALUE;
        try {
            for (Object message : messages) {
                if (message == null) continue;
                if (!MessageFields.THUMBNAIL.getDeclaringClass().isInstance(message)) continue;
                long sentAt = MessageFields.SENT_AT.getLong(message);
                if (newest != null && sentAt <= newestTime) continue;
                String url = (String) MessageFields.THUMBNAIL.get(message);
                if (LocketVipStore.isAllowedMediaUrl(url)) {
                    newest = url.trim();
                    newestTime = sentAt;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
        return newest;
    }

    /** Locket 2.6.2 GroupMessageView's thumbnail and sentAt fields. */
    private static final class MessageFields {
        static final Field THUMBNAIL = find("h");
        static final Field SENT_AT = find("d");

        private static Field find(String name) {
            try {
                Field field = Class.forName("l47").getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (ReflectiveOperationException | RuntimeException e) {
                return null;
            }
        }
    }

    private static Bitmap loadSnap(String url) throws IOException {
        HttpURLConnection connection = LocketVipStore.openValidatedMediaConnection(url, 5000, 5000);
        if (connection == null) return null;
        byte[] bytes;
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK
                    || connection.getContentLength() > MAX_SNAP_BYTES) return null;
            try (InputStream stream = connection.getInputStream()) {
                ByteArrayOutputStream data = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int count;
                while ((count = stream.read(buffer)) != -1) {
                    if (count > MAX_SNAP_BYTES - data.size()) return null;
                    data.write(buffer, 0, count);
                }
                bytes = data.toByteArray();
            }
        } finally {
            connection.disconnect();
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        prepareDecode(options, BLUR_EDGE);
        Bitmap decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        if (decoded == null) return null;
        try {
            int width = decoded.getWidth();
            int height = decoded.getHeight();
            int[] pixels = new int[width * height];
            decoded.getPixels(pixels, 0, width, 0, 0, width, height);
            return Bitmap.createBitmap(blur(pixels, width, height), width, height, Bitmap.Config.ARGB_8888);
        } finally {
            decoded.recycle();
        }
    }

    private static void prepareDecode(BitmapFactory.Options options, int maxEdge) throws IOException {
        if (options.outWidth <= 0 || options.outHeight <= 0) throw new IOException("Invalid wallpaper image");
        int sample = 1;
        while (Math.max(options.outWidth, options.outHeight) / sample > maxEdge) sample *= 2;
        options.inSampleSize = sample;
        options.inJustDecodeBounds = false;
    }

    static int[] blur(int[] pixels, int width, int height) {
        int[] blurred = new int[pixels.length];
        int radius = 4;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int red = 0;
                int green = 0;
                int blue = 0;
                int count = 0;
                for (int row = Math.max(0, y - radius); row <= Math.min(height - 1, y + radius); row++) {
                    for (int col = Math.max(0, x - radius); col <= Math.min(width - 1, x + radius); col++) {
                        int color = pixels[row * width + col];
                        red += (color >> 16) & 0xFF;
                        green += (color >> 8) & 0xFF;
                        blue += color & 0xFF;
                        count++;
                    }
                }
                blurred[y * width + x] = BLACK | ((red / count) << 16) | ((green / count) << 8) | (blue / count);
            }
        }
        return blurred;
    }

    static float coverScale(float width, float height, int imageWidth, int imageHeight) {
        return Math.max(width / imageWidth, height / imageHeight);
    }

    private static void drawImage(Canvas canvas, float width, float height, Bitmap image, Paint paint, RectF dest) {
        if (width <= 0 || height <= 0) return;
        float scale = coverScale(width, height, image.getWidth(), image.getHeight());
        float left = (width - image.getWidth() * scale) / 2f;
        float top = (height - image.getHeight() * scale) / 2f;
        dest.set(left, top, width - left, height - top);
        int saved = canvas.save();
        canvas.clipRect(0, 0, width, height);
        paint.setColor(BLACK);
        canvas.drawBitmap(image, null, dest, paint);
        paint.setColor(IMAGE_SCRIM);
        canvas.drawRect(0, 0, width, height, paint);
        canvas.restoreToCount(saved);
    }
}
