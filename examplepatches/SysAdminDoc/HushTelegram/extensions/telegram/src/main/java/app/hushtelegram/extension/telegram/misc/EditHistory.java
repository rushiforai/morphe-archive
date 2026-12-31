/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaMetadataRetriever;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.Pair;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.ui.CustomDialog;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * What Keep edit history kept for a message, oldest first: each version's time, its text to select
 * and copy, and the photo, video or file that edit replaced, to open or save. A photo or video opens
 * full screen right here, from the app's private copy, so no other app gets it. Another kind of file
 * goes to the app the reader picks, and Save puts a copy in Download/Telegram.
 */
final class EditHistory {
    private EditHistory() {}

    /** The longest side a preview is decoded to, in pixels. */
    private static final int PREVIEW = 720;

    /** Opens the history of [messages], an album's all together, each named by its account, chat and ID. */
    static void open(Context context, List<long[]> messages) {
        List<KeepEdits.Version> versions = new ArrayList<>();
        for (long[] message : messages) versions.addAll(KeepEdits.earlier(message[0], message[1], message[2]));
        versions.sort((a, b) -> Integer.compare(a.replaced, b.replaced));
        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        Pair<Dialog, LinearLayout> dialog = CustomDialog.createWithContent(context, L10n.t(context, "Edit history"), rows, () -> {});
        Context themed = dialog.second.getContext();
        if (versions.isEmpty()) rows.addView(line(themed, L10n.t(context, "There's no edit history to show."), 16f, 1f));
        for (KeepEdits.Version version : versions) add(themed, rows, version);
        dialog.first.show();
        HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "edit history opened");
    }

    private static void add(Context context, LinearLayout rows, KeepEdits.Version version) {
        int gap = dp(context, 8);
        TextView when = line(context, L10n.f(context, "Before the edit at %1$s", MessageMenu.time(context, version.replaced)), 13f, 0.7f);
        rows.addView(when, below(rows.getChildCount() == 0 ? 0 : gap * 2));
        if (!version.text.isEmpty()) {
            TextView text = line(context, version.text, 16f, 1f);
            text.setTextIsSelectable(true);
            rows.addView(text, below(gap / 2));
        }
        if (version.media != null) addMedia(context, rows, version, gap);
    }

    private static void addMedia(Context context, LinearLayout rows, KeepEdits.Version version, int gap) {
        EditMedia.Kept media = version.media;
        String label = label(context, media);
        if (media.onPhone() == null) {
            rows.addView(line(context, L10n.f(context, "%1$s (no copy on this phone)", label), 16f, 1f), below(gap / 2));
            return;
        }
        if (EditMedia.FILE.equals(media.kind)) {
            rows.addView(line(context, label, 16f, 1f), below(gap / 2));
        } else {
            ImageView preview = new ImageView(context);
            preview.setAdjustViewBounds(true);
            preview.setMaxHeight(dp(context, 240));
            preview.setMinimumHeight(dp(context, 48));
            preview.setScaleType(ImageView.ScaleType.FIT_START);
            preview.setContentDescription(label);
            preview.setOnClickListener(view -> openMedia(context, media));
            rows.addView(preview, below(gap / 2));
            EditMedia.worker.run(() -> {
                Bitmap picture = preview(media, PREVIEW);
                if (picture != null) Utils.runOnMainThread(() -> preview.setImageBitmap(picture));
            });
        }
        LinearLayout buttons = new LinearLayout(context);
        buttons.addView(button(context, L10n.t(context, "Open"), label, () -> openMedia(context, media)));
        buttons.addView(button(context, L10n.t(context, "Save"), label, () -> save(context, media, version.replaced)));
        rows.addView(buttons, below(gap / 2));
    }

    /** What the copy is: a file's own name, or Photo, Video or File. */
    static String label(Context context, EditMedia.Kept media) {
        if (EditMedia.PHOTO.equals(media.kind)) return L10n.t(context, "Photo");
        if (!media.name.isEmpty()) return L10n.isolate(media.name);
        return EditMedia.VIDEO.equals(media.kind) ? L10n.t(context, "Video") : L10n.t(context, "File");
    }

    /** The photo, or a frame of the video, no longer than [side], or null when it doesn't decode. */
    private static Bitmap preview(EditMedia.Kept media, int side) {
        File file = media.onPhone();
        if (file == null) return null;
        try {
            if (EditMedia.PHOTO.equals(media.kind)) return SavedPicture.fitted(file, side);
            MediaMetadataRetriever video = new MediaMetadataRetriever();
            try {
                video.setDataSource(file.getPath());
                Bitmap frame = video.getFrameAtTime();
                if (frame == null) return null;
                float scale = Math.min(1f, side / (float) Math.max(frame.getWidth(), frame.getHeight()));
                return Bitmap.createScaledBitmap(frame, Math.max(1, Math.round(frame.getWidth() * scale)),
                        Math.max(1, Math.round(frame.getHeight() * scale)), true);
            } finally {
                video.release();
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "edit history preview", failure);
            return null;
        }
    }

    private static void openMedia(Context context, EditMedia.Kept media) {
        try {
            File file = media.onPhone();
            if (file == null) {
                MessageMenu.feedback(context, L10n.t(context, "Couldn't open that. Try again."));
            } else if (EditMedia.PHOTO.equals(media.kind)) {
                DisplayMetrics screen = context.getResources().getDisplayMetrics();
                ImageView picture = new ImageView(context);
                picture.setScaleType(ImageView.ScaleType.FIT_CENTER);
                picture.setContentDescription(label(context, media));
                fullScreen(context, picture, true);
                int side = Math.max(screen.widthPixels, screen.heightPixels);
                EditMedia.worker.run(() -> {
                    Bitmap whole = preview(media, side);
                    if (whole != null) Utils.runOnMainThread(() -> picture.setImageBitmap(whole));
                });
            } else if (EditMedia.VIDEO.equals(media.kind)) {
                VideoView video = new VideoView(context);
                fullScreen(context, video, false);
                MediaController controls = new MediaController(video.getContext());
                controls.setAnchorView(video);
                video.setMediaController(controls);
                video.setVideoPath(file.getPath());
                video.start();
            } else {
                openElsewhere(context, media, file);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "opening replaced media", failure);
            MessageMenu.feedback(context, L10n.t(context, "Couldn't open that. Try again."));
        }
    }

    /** [content] on black over the whole screen. Back closes it, and so does a tap on a photo. */
    private static void fullScreen(Context context, View content, boolean tapCloses) {
        Dialog dialog = new Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        FrameLayout frame = new FrameLayout(context);
        frame.setBackground(new ColorDrawable(Color.BLACK));
        frame.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));
        if (tapCloses) content.setOnClickListener(view -> dialog.dismiss());
        dialog.setContentView(frame);
        dialog.show();
    }

    /** Hands a copy in the cache to the app picked for it, through Telegram's own file provider. */
    private static void openElsewhere(Context context, EditMedia.Kept media, File file) {
        EditMedia.worker.run(() -> {
            try {
                Uri uri = MessageMenu.uri(context, MessageMenu.renamed(context, file, name(media, 0)));
                // Only the message menu patch knows Telegram's provider. Save works without it.
                if (uri == null) {
                    MessageMenu.feedback(context, L10n.t(context, "Couldn't open that. Try again."));
                    return;
                }
                Intent view = new Intent(Intent.ACTION_VIEW).setDataAndType(uri, media.mime.isEmpty() ? MessageMenu.mimeOf(media.file) : media.mime)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                if (!(context instanceof Activity)) view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                Utils.runOnMainThread(() -> {
                    try {
                        context.startActivity(view);
                    } catch (ActivityNotFoundException | SecurityException refused) {
                        MessageMenu.feedback(context, L10n.t(context, "Couldn't open that. Try again."));
                    }
                });
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "opening replaced media", failure);
                MessageMenu.feedback(context, L10n.t(context, "Couldn't open that. Try again."));
            }
        });
    }

    /** The name a saved copy gets: the one it was sent under, or its kind and when it was replaced. */
    static String name(EditMedia.Kept media, int replaced) {
        if (!media.name.isEmpty()) return media.name.replace('/', '_');
        String ending = media.file.substring(Math.max(0, media.file.lastIndexOf('.')));
        return media.kind + "_" + (replaced > 0 ? replaced : System.currentTimeMillis() / 1000) + ending;
    }

    private static void save(Context context, EditMedia.Kept media, int replaced) {
        EditMedia.worker.run(() -> {
            try {
                File file = media.onPhone();
                if (file == null) throw new IOException("the replaced media is gone");
                saveCopy(context, file, name(media, replaced));
                HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "replaced media saved");
                MessageMenu.feedback(context, L10n.t(context, "Saved to Downloads"));
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "saving replaced media", failure);
                MessageMenu.feedback(context, L10n.t(context, "Couldn't save that. Try again."));
            }
        });
    }

    /** Puts a copy in Download/Telegram, hidden until it's whole. */
    static void saveCopy(Context context, File file, String name) throws IOException {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            File folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Telegram");
            if (!folder.mkdirs() && !folder.isDirectory()) throw new IOException("no Download/Telegram folder");
            File target = new File(folder, name);
            pour(file, new FileOutputStream(target));
            MediaScannerConnection.scanFile(context, new String[] {target.getPath()}, null, null);
            return;
        }
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, MessageMenu.mimeOf(name));
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, SaveDownloads.FOLDER);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri pending = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (pending == null) throw new IOException("MediaStore didn't take the file");
        boolean done = false;
        try {
            pour(file, resolver.openOutputStream(pending, "w"));
            ContentValues visible = new ContentValues();
            visible.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (resolver.update(pending, visible, null, null) != 1) throw new IOException("MediaStore didn't publish the file");
            done = true;
        } finally {
            if (!done) resolver.delete(pending, null, null);
        }
    }

    private static void pour(File file, OutputStream target) throws IOException {
        if (target == null) throw new IOException("no stream to save to");
        try (InputStream in = new FileInputStream(file); OutputStream out = target) {
            byte[] buffer = new byte[64 * 1024];
            for (int read; (read = in.read(buffer)) != -1; ) out.write(buffer, 0, read);
        }
    }

    private static TextView line(Context context, String text, float size, float alpha) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Utils.getAppForegroundColor());
        view.setAlpha(alpha);
        // A message keeps its own words' direction, at the start of the language's layout.
        view.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        view.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return view;
    }

    private static Button button(Context context, String text, String about, Runnable tap) {
        Button button = new Button(context, null, 0);
        button.setText(text);
        button.setContentDescription(text + ", " + about);
        button.setAllCaps(false);
        button.setTextSize(15f);
        button.setTextColor(Utils.getAppForegroundColor());
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(dp(context, 48));
        button.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        button.setFocusable(true);
        button.setBackground(MessageMenu.destinationBackground(context));
        button.setOnClickListener(view -> tap.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginEnd(dp(context, 8));
        button.setLayoutParams(params);
        return button;
    }

    private static LinearLayout.LayoutParams below(int margin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = margin;
        return params;
    }

    private static int dp(Context context, int size) {
        return Math.round(size * context.getResources().getDisplayMetrics().density);
    }
}
