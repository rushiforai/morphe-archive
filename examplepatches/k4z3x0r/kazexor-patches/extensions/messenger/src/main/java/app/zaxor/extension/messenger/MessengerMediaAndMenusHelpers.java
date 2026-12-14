/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Runtime helpers for OpenSettingsFromMenu/LogoLongPress and SaveVoiceButton (non-root MediaStore).
 * 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerMediaAndMenusHelpers {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String TAG_SAVE_VOICE_PILL = "zaxor_save_voice_pill";
    private static final java.util.concurrent.ExecutorService VOICE_SAVE_EXEC =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "zaxor-voice-btn");
                t.setDaemon(true);
                return t;
            });
    private static volatile Uri lastPlayedVoiceUri;

    public static synchronized void resetCaches() {}

    private MessengerMediaAndMenusHelpers() {}

    // ── Open Settings From Menu & Logo Long-Press ───────────────────────────

    public static void onLogoLongPressed(Context ctx) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.OPEN_SETTINGS_FROM_MENU)) return;
        openSettingsFromContext(ctx);
    }

    public static void openSettingsFromContext(Context ctx) {
        try {
            Activity cur = ctx instanceof Activity ? (Activity) ctx : MessengerRuntime.getCurrentActivity();
            if (cur != null && !cur.isFinishing() && !cur.isDestroyed()) {
                MessengerSettingsDialog.show(cur);
                return;
            }
            Context c = ctx != null ? ctx : MessengerSettings.getAppContext();
            if (c != null) {
                Intent i = new Intent(c, MessengerSettingsActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(i);
            }
        } catch (Throwable t) {
            MessengerLogger.e("openSettingsFromContext failed", t);
        }
    }

    // ── Save Voice Button (On-Demand + API 26–35 Non-Root MediaStore) ───────

    public static boolean isSaveVoiceButtonEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.SAVE_VOICE_BUTTON);
    }

    public static String saveVoiceButtonLabel() {
        return MessengerI18n.t("Lưu tin nhắn thoại", "Save voice message");
    }

    /** Called by SaveVoiceMessages hook whenever Messenger resolves a voice message audio URI. */
    public static void onVoiceUriResolved(final Uri uri) {
        if (uri == null) return;
        lastPlayedVoiceUri = uri;
        if (isSaveVoiceButtonEnabled()) {
            MAIN.post(() -> showSaveVoicePill(uri));
        }
    }

    public static Uri getLastPlayedVoiceUri() {
        return lastPlayedVoiceUri;
    }

    private static void showSaveVoicePill(final Uri uri) {
        if (uri == null || !isSaveVoiceButtonEnabled()) return;
        final Activity act = MessengerRuntime.getCurrentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        if (act instanceof MessengerSettingsActivity) return;
        try {
            View content = act.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;
            final FrameLayout root = (FrameLayout) content;
            View prev = root.findViewWithTag(TAG_SAVE_VOICE_PILL);
            if (prev != null) root.removeView(prev);

            final TextView pill = new TextView(act);
            pill.setTag(TAG_SAVE_VOICE_PILL);
            pill.setText("⬇ " + saveVoiceButtonLabel());
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            pill.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(act, 14), dp(act, 8), dp(act, 14), dp(act, 8));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xEE0A66FF);
            bg.setCornerRadius(dp(act, 20));
            bg.setStroke(dp(act, 1), 0x667DD3FC);
            pill.setBackground(bg);
            pill.setElevation(dp(act, 8));
            pill.setOnClickListener(v -> {
                root.removeView(pill);
                final Context appCtx = act.getApplicationContext();
                VOICE_SAVE_EXEC.execute(() -> {
                    final boolean ok = saveVoiceUriNonRoot(appCtx, uri);
                    MAIN.post(() -> Toast.makeText(appCtx, ok
                            ? MessengerI18n.t("Đã lưu tin nhắn thoại vào thư mục Recordings/Music Messenger!",
                                    "Saved voice message to Recordings/Music Messenger!")
                            : MessengerI18n.t("Không thể lưu tin nhắn thoại này.",
                                    "Could not save this voice message."), Toast.LENGTH_SHORT).show());
                });
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            lp.bottomMargin = dp(act, 148);
            root.addView(pill, lp);

            MAIN.postDelayed(() -> {
                try {
                    if (pill.getParent() == root) root.removeView(pill);
                } catch (Throwable ignored) {}
            }, 12_000L);
        } catch (Throwable ignored) {}
    }

    @SuppressLint("InlinedApi")
    public static boolean saveVoiceUriNonRoot(Context ctx, Uri sourceUri) {
        if (ctx == null || sourceUri == null) return false;
        try {
            byte[] data;
            if ("file".equalsIgnoreCase(sourceUri.getScheme())) {
                File f = new File(sourceUri.getPath());
                if (!f.isFile()) return false;
                data = readAllBytes(new java.io.FileInputStream(f));
            } else {
                try (InputStream is = ctx.getContentResolver().openInputStream(sourceUri)) {
                    if (is == null) return false;
                    data = readAllBytes(is);
                }
            }
            if (data == null || data.length == 0) return false;
            String ext = sniffAudioExt(data);
            String mime = "ogg".equals(ext) ? "audio/ogg" : "mp3".equals(ext) ? "audio/mpeg" : "audio/mp4";
            String name = "Voice_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + "." + ext;
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                String rel = Build.VERSION.SDK_INT >= 31
                        ? Environment.DIRECTORY_RECORDINGS + "/Messenger"
                        : Environment.DIRECTORY_MUSIC + "/Messenger";
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, rel);
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri outUri = cr.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cv);
                if (outUri == null) return false;
                try {
                    try (OutputStream os = cr.openOutputStream(outUri)) {
                        if (os == null) {
                            cr.delete(outUri, null, null);
                            return false;
                        }
                        os.write(data);
                    }
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    cr.update(outUri, done, null, null);
                    return true;
                } catch (Throwable writeErr) {
                    try { cr.delete(outUri, null, null); } catch (Throwable ignored) {}
                    throw writeErr;
                }
            }
            File dir = new File(ctx.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "Messenger");
            if (!dir.exists()) dir.mkdirs();
            try (FileOutputStream fos = new FileOutputStream(new File(dir, name))) {
                fos.write(data);
            }
            return true;
        } catch (Throwable t) {
            MessengerLogger.e("saveVoiceUriNonRoot failed", t);
            return false;
        }
    }

    static String sniffAudioExt(byte[] b) {
        if (b.length >= 4 && b[0] == 'O' && b[1] == 'g' && b[2] == 'g' && b[3] == 'S') return "ogg";
        if (b.length >= 3 && b[0] == 'I' && b[1] == 'D' && b[2] == '3') return "mp3";
        return "m4a";
    }

    private static byte[] readAllBytes(InputStream is) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        try {
            while ((n = is.read(buf)) != -1) {
                if (n == 0) continue;
                if (out.size() + n > 25 * 1024 * 1024) return null;
                out.write(buf, 0, n);
            }
        } finally {
            try { is.close(); } catch (Throwable ignored) {}
        }
        return out.toByteArray();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object injectSaveVoiceAction(Object listObj) {
        if (listObj == null || !(listObj instanceof List)
                || !MessengerSettings.isActive(MessengerPatchFeature.SAVE_VOICE_BUTTON)) {
            return listObj;
        }
        try {
            List src = (List) listObj;
            boolean hasVoiceHint = false;
            for (Object item : src) {
                if (item == null) continue;
                String s = item.toString().toLowerCase(Locale.ROOT);
                if (s.contains("voice") || s.contains("audio") || s.contains("transcrib")) {
                    hasVoiceHint = true;
                    break;
                }
            }
            if (hasVoiceHint) {
                final Uri recent = lastPlayedVoiceUri;
                MAIN.post(() -> {
                    if (recent != null) {
                        showSaveVoicePill(recent);
                    } else {
                        Context ctx = MessengerSettings.getAppContext();
                        if (ctx != null) {
                            Toast.makeText(ctx, MessengerI18n.t(
                                    "Chạm phát tin nhắn thoại 1 giây để hiện nút Lưu thoại!",
                                    "Play the voice message briefly to surface the Save voice button!"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        } catch (Throwable ignored) {}
        return listObj;
    }

    /** Shared chat-list long-press seam: removes Mark-as-read rows when X0R Hide Mark as Read is active. */
    public static void filterChatLongPressRows(ArrayList<?> rows) {
        if (rows == null || rows.isEmpty()) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_MARK_AS_READ_ACTION)) return;
        try {
            for (int i = rows.size() - 1; i >= 0; i--) {
                Object row = rows.get(i);
                if (row == null) continue;
                String s = row.toString().toLowerCase(Locale.US);
                if (s.contains("mark_as_read") || s.contains("mark as read") || s.contains("đánh dấu là đã đọc")) {
                    rows.remove(i);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }

    static void clearTestState() {
        lastPlayedVoiceUri = null;
    }
}
