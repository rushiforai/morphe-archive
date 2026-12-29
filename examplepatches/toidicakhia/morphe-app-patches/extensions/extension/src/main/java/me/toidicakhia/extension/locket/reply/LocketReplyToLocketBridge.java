/*
 * Copyright (C) 2026 toidicakhia
 * This file is part of morphe-app-patches, under GPLv3 or later.
 */
package me.toidicakhia.extension.locket.reply;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Local-only reference editor. It is not a native Locket reply or linked upload implementation. */
public final class LocketReplyToLocketBridge {
    static final int REQUEST_ORIGINAL = 0x1000c;
    static final int REQUEST_CAMERA = 0x10010;
    static final int REQUEST_GALLERY = 0x10011;
    static final int REQUEST_EDIT = 0x10012;
    private static final String TAG = "LocketReplyReference";
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static WeakReference<LocketReplyEditor> editorRef = new WeakReference<>(null);

    private LocketReplyToLocketBridge() {}

    /** Reachable Extra entry. The editor always asks for an original until a history byte source exists. */
    public static void openSettings(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new android.app.AlertDialog.Builder(activity)
                .setTitle("Reply to Locket · local reference editor")
                .setMessage("Choose an original image, then capture or choose a new photo. " +
                        "Sharing uses ordinary Android photo routes; no linked Locket reply or server upload is made.")
                .setView(buildSettingsView(activity))
                .setPositiveButton("Choose original", (dialog, which) -> chooseOriginal(activity))
                .setNegativeButton("Close", null)
                .show();
    }

    public static void initialize(Context context) {
        // Each already-applied catalog patch sets its own marker on MainApplication creation.
        if (context != null && Looper.myLooper() == Looper.getMainLooper()) {
            LocketReplySettings.isEnabled(LocketReplySettings.EDITOR);
        }
    }

    /** Actual 2.6.2 MainActivity super.onCreate hook. No camera UI is discovered or injected. */
    public static void install(Activity activity) {
        if (activity == null) return;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            activityRef = new WeakReference<>(activity);
        } else {
            activity.runOnUiThread(() -> install(activity));
        }
    }

    public static boolean isInstalled() { return activityRef.get() != null; }
    public static boolean isCatalogEntryEnabled(String key) { return LocketReplySettings.isEnabled(key); }
    public static ViewGroup buildSettingsView(Context context) {
        return LocketReplySettings.buildSettingsView(context);
    }

    /** Optional entry point. Without parent-supplied selected bytes, choose an original explicitly. */
    public static View buildEntryPoint(Activity activity) {
        TextView button = LocketReplyEditor.button(activity,
                LocketReplySettings.text("locket.reply.title", "Reply to Locket"),
                view -> chooseOriginal(activity));
        button.setTextColor(Color.WHITE);
        button.setContentDescription("Reply to Locket: local reference editor, not a linked Locket upload");
        return button;
    }

    public static boolean attachEntryPoint(Activity activity, ViewGroup slot) {
        if (activity == null || slot == null || !LocketReplySettings.isReferenceEnabled()) return false;
        View entry = buildEntryPoint(activity);
        entry.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        slot.addView(entry);
        return true;
    }

    /**
     * Actual parent DTO input: LocketHistoryBridge.getCurrentMoment(). Parent supplies its already
     * available local original bytes. Nothing is constructed as replyMomentId or a request extra.
     */
    public static void openSelected(Activity activity,
            me.toidicakhia.extension.locket.history.LocketHistoryMoment selected,
            byte[] originalBytes) {
        if (selected == null || selected.isVideo) {
            show(activity, "A selected non-video original is required.");
            return;
        }
        open(activity, selected.uid, originalBytes);
    }

    /** Copies immutable original bytes before decoding; no replacement by a thumbnail or remote URL. */
    public static void open(Activity activity, String selectedId, byte[] originalBytes) {
        Activity host = activity != null ? activity : activityRef.get();
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        if (!LocketReplySettings.isReferenceEnabled()) {
            show(host, "Enable Reply by Locket in Locket Extra first.");
            return;
        }
        if (originalBytes == null || originalBytes.length == 0) {
            show(host, "Selected original unavailable. Choose an original photo to use locally.");
            return;
        }
        final String id = selectedId != null ? selectedId : "chosen-original";
        show(host, "Loading original reference\u2026");
        IO.execute(() -> {
            File file = null;
            Bitmap reference = null;
            try {
                file = LocketReplyImageStore.saveReference(host,
                        "reference_" + LocketReplyImageStore.stableKey(id) + ".image", originalBytes).file;
                reference = LocketReplyImageStore.decode(file);
                final File readyFile = file;
                final Bitmap readyBitmap = reference;
                final String readyId = id;
                host.runOnUiThread(() -> {
                    if (host.isFinishing() || host.isDestroyed()) {
                        LocketReplyImageStore.recycleOwned(readyBitmap);
                        return;
                    }
                    showEditor(host, new LocketReplyEditor(host, readyFile, readyBitmap, readyId));
                });
            } catch (Exception error) {
                LocketReplyImageStore.recycleOwned(reference);
                if (file == null || reference == null) LocketReplyImageStore.delete(file);
                Log.w(TAG, "Selected original could not be loaded", error);
                show(host, error instanceof java.io.IOException
                        ? error.getMessage() : "Original image is unavailable; choose another photo.");
            }
        });
    }

    /** Standard gallery reference route when history's selected original has no readable bytes yet. */
    public static boolean chooseOriginal(Activity activity) {
        if (!LocketReplySettings.isReferenceEnabled()) {
            show(activity, "Enable Reply by Locket in Locket Extra first.");
            return false;
        }
        return launch(activity, new Intent(Intent.ACTION_GET_CONTENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),
                REQUEST_ORIGINAL, "No supported original-photo picker.");
    }

    static boolean launchGallery(Activity activity) {
        return launch(activity, new Intent(Intent.ACTION_GET_CONTENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),
                REQUEST_GALLERY, "No supported gallery app.");
    }

    static boolean launchCamera(Activity activity, File output) {
        Uri uri = LocketReplyHandoff.writableContentUri(activity, output);
        if (uri == null) {
            show(activity, "No supported camera file provider. Use Gallery instead.");
            return false;
        }
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                .putExtra(MediaStore.EXTRA_OUTPUT, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        return launch(activity, intent, REQUEST_CAMERA,
                "No supported still-camera app. Use Gallery instead.");
    }

    static boolean launch(Activity activity, Intent intent, int code, String unavailable) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        try {
            if (intent.resolveActivity(activity.getPackageManager()) == null) throw new android.content.ActivityNotFoundException();
            activity.startActivityForResult(intent, code);
            return true;
        } catch (RuntimeException error) {
            Log.w(TAG, unavailable, error);
            show(activity, unavailable);
            return false;
        }
    }

    /** Only current owned requests are consumed; all unrelated stock results return false. */
    public static boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (!isOwnedRequest(requestCode)) return false;
        if (requestCode == REQUEST_ORIGINAL) {
            if (resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
                Activity activity = activityRef.get();
                if (activity != null) IO.execute(() -> {
                    try {
                        LocketReplyImageStore.Cached original =
                                LocketReplyImageStore.copyContent(activity, data.getData(), true);
                        original.withBytes((id, bytes) -> {
                            open(activity, id, bytes);
                            return null;
                        });
                    } catch (java.io.IOException error) {
                        show(activity, "Could not read original reference photo.");
                    }
                });
            }
            return true;
        }
        LocketReplyEditor editor = editorRef.get();
        return editor != null && editor.handleActivityResult(requestCode, resultCode, data);
    }

    public static boolean isOwnedRequest(int request) {
        return request == REQUEST_ORIGINAL || request == REQUEST_CAMERA
                || request == REQUEST_GALLERY || request == REQUEST_EDIT;
    }

    static void showEditor(Activity activity, LocketReplyEditor editor) {
        if (editor == null) return;
        editorRef = new WeakReference<>(editor);
        editor.show();
    }

    static void show(Activity activity, String text) {
        if (activity == null || text == null) return;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                Toast.makeText(activity, text, Toast.LENGTH_SHORT).show();
            }
        } else {
            activity.runOnUiThread(() -> show(activity, text));
        }
    }
}
