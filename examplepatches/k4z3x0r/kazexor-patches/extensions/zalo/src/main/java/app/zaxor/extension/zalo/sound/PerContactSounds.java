/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.sound;

import android.app.Activity;
import android.app.Dialog;
import android.app.Fragment;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ChatInfoRows;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.chat.MessageMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Per-contact custom notification alert sounds. Assigns each chosen contact/group a validated
 * audio file served through {@link SoundProvider} and automatically routes that conversation's
 * notifications onto a dedicated high-importance {@code NotificationChannel}.
 */
public final class PerContactSounds extends Fragment {
    private static final String TAG = "PerContactSounds";
    public static final int MENU_ITEM_ID = 0x5A585344; // "ZXSD"
    public static final int CHAT_INFO_ROW_ID = 0x4e81;
    private static final int PICK_CONTACT_SOUND = 1094;
    private static final String ARG_CONV_ID = "conv_id";
    private static final String ARG_LABEL = "label";
    private static final long PREVIEW_LIMIT_MS = 5_000L;

    private static final ThreadLocal<String> ACTIVE_CONV_ID = new ThreadLocal<>();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-contact-sound");
        t.setDaemon(true);
        return t;
    });
    private Runnable onChanged;

    public static String bakedMyuClassName() { return "myu"; }
    public static String bakedCidGetter() { return "Q"; }

    public static void pushCompatBuilder(Object compatBuilder) {
        if (compatBuilder == null) {
            ACTIVE_CONV_ID.remove();
            return;
        }
        try {
            String expected = bakedMyuClassName();
            boolean matchesType = false;
            for (Class<?> c = compatBuilder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                if (expected.equals(c.getName())) {
                    matchesType = true;
                    break;
                }
            }
            if (!matchesType) {
                ACTIVE_CONV_ID.remove();
                return;
            }
            Method m = null;
            String getter = bakedCidGetter();
            for (Class<?> c = compatBuilder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    m = c.getDeclaredMethod(getter);
                    m.setAccessible(true);
                    break;
                } catch (NoSuchMethodException ignored) { }
            }
            if (m == null) {
                ACTIVE_CONV_ID.remove();
                return;
            }
            Object val = m.invoke(compatBuilder);
            if (val instanceof String && !((String) val).isEmpty()) {
                ACTIVE_CONV_ID.set((String) val);
            } else {
                ACTIVE_CONV_ID.remove();
            }
        } catch (Throwable ignored) {
            ACTIVE_CONV_ID.remove();
        }
    }

    public static void popCompatBuilder() {
        ACTIVE_CONV_ID.remove();
    }

    public static String activeConvId() {
        return ACTIVE_CONV_ID.get();
    }

    private static String accountPrefix() {
        String acct = ZaloEnv.currentAccount(Patch.PER_CONTACT_SOUNDS);
        return (acct == null || acct.isEmpty()) ? "default:" : (sanitizeConvId(acct) + ":");
    }

    private static String prefKey(String convId) {
        return ZaxorPrefs.PER_CONTACT_SOUND_PREFIX + accountPrefix() + sanitizeConvId(convId);
    }

    private static String labelPrefKey(String convId) {
        return ZaxorPrefs.PER_CONTACT_SOUND_LABEL_PREFIX + accountPrefix() + sanitizeConvId(convId);
    }

    public static String sanitizeConvId(String convId) {
        if (convId == null) return "";
        return convId.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    public static File soundFileFor(Context context, String convId) {
        if (context == null || convId == null || convId.trim().isEmpty()) return null;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String name = prefs.getString(prefKey(convId), null);
        if (name == null) {
            // Backward-compatible fallback for pre-account-scoped entries.
            name = prefs.getString(ZaxorPrefs.PER_CONTACT_SOUND_PREFIX + sanitizeConvId(convId), null);
        }
        if (name == null || !name.matches("zaxor-sound-[A-Za-z0-9_-]+\\.audio")) return null;
        File f = new File(context.getFilesDir(), name);
        return f.isFile() && f.length() > 0L ? f : null;
    }

    public static File resolveActiveContactFile(Context context) {
        String cid = ACTIVE_CONV_ID.get();
        if (cid == null || cid.isEmpty()) return null;
        File f = soundFileFor(context, cid);
        if (f != null) Hits.perContactSounds();
        return f;
    }

    public static String resolveActiveContactLabel(Context context) {
        String cid = ACTIVE_CONV_ID.get();
        if (context == null || cid == null || cid.isEmpty()) return null;
        String label = ZaxorPrefs.of(context).getString(labelPrefKey(cid), null);
        return (label != null && !label.trim().isEmpty()) ? label.trim() : cid;
    }

    public static boolean hasCustomSound(Context context, String convId) {
        return soundFileFor(context, convId) != null;
    }

    public static void clearSound(Context context, String convId) {
        if (context == null || convId == null || convId.trim().isEmpty()) return;
        File prev = soundFileFor(context, convId);
        ZaxorPrefs.of(context).edit()
            .remove(prefKey(convId))
            .remove(labelPrefKey(convId))
            .remove(ZaxorPrefs.PER_CONTACT_SOUND_PREFIX + sanitizeConvId(convId))
            .remove(ZaxorPrefs.PER_CONTACT_SOUND_LABEL_PREFIX + sanitizeConvId(convId))
            .apply();
        if (prev != null) {
            deleteChannelsForFile(context, prev.getName());
            //noinspection ResultOfMethodCallIgnored
            prev.delete();
        }
    }

    public static Map<String, String> allConfigured(Context context) {
        Map<String, String> out = new LinkedHashMap<>();
        if (context == null) return out;
        String fullPrefix = ZaxorPrefs.PER_CONTACT_SOUND_PREFIX + accountPrefix();
        SharedPreferences prefs = ZaxorPrefs.of(context);
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            String k = e.getKey();
            if (k != null && k.startsWith(fullPrefix)) {
                String convId = k.substring(fullPrefix.length());
                if (soundFileFor(context, convId) != null) {
                    String label = prefs.getString(labelPrefKey(convId), convId);
                    out.put(convId, label == null || label.isEmpty() ? convId : label);
                }
            }
        }
        return out;
    }

    public static void clearAll(Context context) {
        if (context == null) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        SharedPreferences.Editor ed = prefs.edit();
        String fullPrefix = ZaxorPrefs.PER_CONTACT_SOUND_PREFIX + accountPrefix();
        String fullLabelPrefix = ZaxorPrefs.PER_CONTACT_SOUND_LABEL_PREFIX + accountPrefix();
        for (String key : prefs.getAll().keySet()) {
            if (key.startsWith(fullPrefix)) {
                String convId = key.substring(fullPrefix.length());
                File f = soundFileFor(context, convId);
                if (f != null) {
                    deleteChannelsForFile(context, f.getName());
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
                ed.remove(key);
            } else if (key.startsWith(fullLabelPrefix)) {
                ed.remove(key);
            }
        }
        ed.apply();
    }

    private static void deleteChannelsForFile(Context context, String fileName) {
        if (context == null || fileName == null || fileName.isEmpty() || Build.VERSION.SDK_INT < 26) return;
        try {
            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm == null) return;
            List<NotificationChannel> channels = nm.getNotificationChannels();
            if (channels == null) return;
            String suffix = "_" + fileName;
            for (NotificationChannel ch : channels) {
                if (isContactSoundChannel(ch, suffix)) {
                    nm.deleteNotificationChannel(ch.getId());
                }
            }
        } catch (Throwable ignored) { }
    }

    private static boolean isContactSoundChannel(NotificationChannel channel, String fileSuffix) {
        return channel != null && channel.getId() != null && channel.getId().startsWith("zaxor_csound_")
            && channel.getId().endsWith(fileSuffix);
    }

    static String findUniqueSoundChannel(Context context, File file) {
        if (file == null || Build.VERSION.SDK_INT < 26) return null;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return null;
        String found = null;
        String suffix = "_" + file.getName();
        for (NotificationChannel channel : manager.getNotificationChannels()) {
            if (!isContactSoundChannel(channel, suffix)) continue;
            if (found != null) return null;
            found = channel.getId();
        }
        return found;
    }

    public static boolean pickForContact(Context context, String convId, String label, Runnable onChanged) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || convId == null || convId.trim().isEmpty()) return false;
        if (activity.isFinishing() || (Build.VERSION.SDK_INT >= 26 && activity.getFragmentManager().isStateSaved())) {
            return false;
        }
        PerContactSounds frag = new PerContactSounds();
        Bundle args = new Bundle();
        args.putString(ARG_CONV_ID, convId.trim());
        args.putString(ARG_LABEL, label == null ? convId.trim() : label.trim());
        frag.setArguments(args);
        frag.onChanged = onChanged;
        activity.getFragmentManager().beginTransaction().add(frag, "zaxor-contact-sound-picker").commit();
        return true;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            if (getFragmentManager() != null) {
                getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            }
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        try {
            startActivityForResult(intent, PICK_CONTACT_SOUND);
        } catch (ActivityNotFoundException failure) {
            boolean vi = ZaloEnv.isVietnamese(Patch.PER_CONTACT_SOUNDS, getActivity());
            Toast.makeText(getActivity(), vi ? "Không thể mở trình chọn âm thanh" : "Cannot open audio picker",
                Toast.LENGTH_SHORT).show();
            if (getFragmentManager() != null) {
                getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_CONTACT_SOUND) return;
        Activity activity = getActivity();
        final Runnable callback = this.onChanged;
        if (activity != null && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            final Context appCtx = activity.getApplicationContext();
            final boolean vi = ZaloEnv.isVietnamese(Patch.PER_CONTACT_SOUNDS, appCtx);
            final String convId = getArguments() != null ? getArguments().getString(ARG_CONV_ID, "") : "";
            final String label = getArguments() != null ? getArguments().getString(ARG_LABEL, convId) : convId;
            final Uri pickedUri = data.getData();
            Handler main = new Handler(Looper.getMainLooper());
            IO_EXECUTOR.execute(() -> {
                try {
                    saveContactSound(appCtx, convId, label, pickedUri);
                    main.post(() -> {
                        if (callback != null) callback.run();
                        Toast.makeText(appCtx,
                            vi ? "Đã đặt âm báo riêng cho " + label : "Custom alert sound set for " + label,
                            Toast.LENGTH_SHORT).show();
                    });
                } catch (Exception failure) {
                    ZaxorLog.e(Patch.PER_CONTACT_SOUNDS, TAG, "save contact sound failed", failure);
                    main.post(() -> Toast.makeText(appCtx,
                        vi ? "Không thể nạp tệp âm thanh này" : "Could not load this audio file",
                        Toast.LENGTH_SHORT).show());
                }
            });
        }
        if (getFragmentManager() != null) {
            getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
        }
    }

    private static void saveContactSound(Context context, String convId, String label, Uri uri) throws IOException {
        String hash = shortHash(convId);
        File file = File.createTempFile("zaxor-sound-c_" + hash + "_", ".audio", context.getFilesDir());
        boolean saved = false;
        try {
            try (InputStream in = context.getContentResolver().openInputStream(uri);
                 FileOutputStream out = new FileOutputStream(file)) {
                if (in == null) throw new IOException("Missing audio stream");
                byte[] buf = new byte[8192];
                long total = 0;
                int n;
                while ((n = in.read(buf)) >= 0) {
                    total += n;
                    if (total > 15L * 1024L * 1024L) throw new IOException("Audio exceeds 15 MiB");
                    if (n > 0) out.write(buf, 0, n);
                }
                if (total == 0L) throw new IOException("Empty audio file");
            }
            MediaPlayer probe = new MediaPlayer();
            try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
                probe.setDataSource(fis.getFD());
                probe.prepare();
                if (probe.getDuration() <= 0) throw new IOException("Invalid audio duration");
            } finally {
                probe.release();
            }
            File prev = soundFileFor(context, convId);
            ZaxorPrefs.of(context).edit()
                .putString(prefKey(convId), file.getName())
                .putString(labelPrefKey(convId), label == null || label.isEmpty() ? convId : label)
                .commit();
            saved = true;
            if (prev != null && !prev.equals(file)) {
                deleteChannelsForFile(context, prev.getName());
                //noinspection ResultOfMethodCallIgnored
                prev.delete();
            }
        } finally {
            if (!saved) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        }
    }

    private static String shortHash(String input) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(10);
            for (int i = 0; i < 5; i++) sb.append(String.format(Locale.ROOT, "%02x", d[i] & 0xFF));
            return sb.toString();
        } catch (Exception ignored) {
            return Integer.toHexString(input.hashCode());
        }
    }

    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.PER_CONTACT_SOUNDS, context);
                    boolean has = hasCustomSound(context, convId);
                    Drawable icon = ZaloUi.zdsIcon(context, "notif", ZaloUi.isDarkMode(context, null));
                    String title = has
                        ? (vi ? "Đổi / xóa âm báo riêng" : "Change / reset alert sound")
                        : (vi ? "Đặt âm báo riêng cho người này" : "Set custom alert sound");
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, title));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.PER_CONTACT_SOUNDS, TAG, "append conv menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                String title = ConversationMenuRegistry.extractConversationTitle(row, convId);
                openContactSoundPrompt(context, convId, title, null);
                return true;
            }
        });
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.PER_CONTACT_SOUNDS; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.PER_CONTACT_SOUNDS);
                if (context == null) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.PER_CONTACT_SOUNDS, context);
                boolean has = hasCustomSound(context, chat.uid);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_notif_line_24", "zds_ic_sound_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                String sub = has
                    ? (vi ? "Đang dùng âm báo riêng (chạm để đổi hoặc đặt lại)" : "Custom alert sound active (tap to change or reset)")
                    : (vi ? "Đang dùng âm báo chung của Zalo" : "Using default Zalo notification sound");
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Âm báo tin nhắn riêng (Aurora)" : "Custom alert sound (Aurora)", sub, null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                openContactSoundPrompt(null, chat.uid, chat.name(), chat::refresh);
                return false;
            }
        });
    }

    private static void openContactSoundPrompt(Context context, String convId, String label, Runnable onChanged) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null) return;
        boolean dark = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.PER_CONTACT_SOUNDS, activity);
        String name = (label != null && !label.trim().isEmpty()) ? label.trim() : convId;
        File selectedSound = soundFileFor(activity, convId);
        if (selectedSound == null) {
            pickForContact(activity, convId, name, onChanged);
            return;
        }
        String boundAccount = accountPrefix();
        String channelId = findUniqueSoundChannel(activity, selectedSound);
        // Custom dialog where Back press, outside tap, and Cancel NEVER delete the custom sound.
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, dark));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        TextView title = ZaloUi.text(activity, (vi ? "Âm báo riêng: " : "Custom sound: ") + name, dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        TextView body = ZaloUi.text(activity,
            vi ? "Hội thoại này đang có âm báo tin nhắn riêng. Chọn thao tác bên dưới:"
                : "This conversation already has a custom alert sound. Choose an action:",
            dark);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setTextColor(ZaloUi.secondaryText(dark));
        body.setPadding(0, ZaloUi.px(activity, 6), 0, ZaloUi.px(activity, 14));
        box.addView(body);

        Handler previewHandler = new Handler(Looper.getMainLooper());
        MediaPlayer[] preview = new MediaPlayer[1];
        Runnable stopPreview = () -> {
            MediaPlayer player = preview[0];
            preview[0] = null;
            if (player != null) player.release();
        };
        dialog.setOnDismissListener(ignored -> {
            previewHandler.removeCallbacks(stopPreview);
            stopPreview.run();
        });
        addPromptBtn(activity, box, dark, vi ? "Nghe thử" : "Preview sound",
            ZaloUi.accentColor(dark), () -> {
                previewHandler.removeCallbacks(stopPreview);
                stopPreview.run();
                if (!boundAccount.equals(accountPrefix())
                        || !selectedSound.equals(soundFileFor(activity, convId))) return;
                try {
                    MediaPlayer player = new MediaPlayer();
                    preview[0] = player;
                    player.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION).build());
                    player.setDataSource(selectedSound.getAbsolutePath());
                    player.setOnPreparedListener(ready -> {
                        if (preview[0] == ready && dialog.isShowing()
                                && boundAccount.equals(accountPrefix())
                                && selectedSound.equals(soundFileFor(activity, convId))) {
                            ready.start();
                        }
                    });
                    player.setOnCompletionListener(completed -> {
                        if (preview[0] == completed) stopPreview.run();
                    });
                    player.setOnErrorListener((failed, what, extra) -> {
                        if (preview[0] == failed) stopPreview.run();
                        return true;
                    });
                    player.prepareAsync();
                    previewHandler.postDelayed(stopPreview, PREVIEW_LIMIT_MS);
                } catch (IOException | RuntimeException failure) {
                    stopPreview.run();
                    Toast.makeText(activity, vi ? "Không phát được tệp âm báo" : "Could not preview sound",
                        Toast.LENGTH_SHORT).show();
                }
            });
        if (channelId != null) {
            addPromptBtn(activity, box, dark, vi ? "Cài đặt âm báo Android" : "Android sound settings",
                ZaloUi.accentColor(dark), () -> {
                    if (!boundAccount.equals(accountPrefix())
                            || !selectedSound.equals(soundFileFor(activity, convId))
                            || !channelId.equals(findUniqueSoundChannel(activity, selectedSound))) return;
                    dialog.dismiss();
                    try {
                        activity.startActivity(new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, activity.getPackageName())
                            .putExtra(Settings.EXTRA_CHANNEL_ID, channelId));
                    } catch (ActivityNotFoundException | SecurityException failure) {
                        Toast.makeText(activity, vi ? "Không mở được cài đặt âm báo" : "Could not open sound settings",
                            Toast.LENGTH_SHORT).show();
                    }
                });
        }
        addPromptBtn(activity, box, dark, vi ? "Chọn tệp âm thanh mới" : "Pick new sound",
            ZaloUi.accentColor(dark), () -> {
                dialog.dismiss();
                if (!boundAccount.equals(accountPrefix())) return;
                pickForContact(activity, convId, name, onChanged);
            });
        addPromptBtn(activity, box, dark, vi ? "Đặt lại âm báo mặc định" : "Reset to default",
            0xFFE53935, () -> {
                dialog.dismiss();
                if (!boundAccount.equals(accountPrefix())
                        || !selectedSound.equals(soundFileFor(activity, convId))) return;
                clearSound(activity, convId);
                if (onChanged != null) onChanged.run();
                Toast.makeText(activity, vi ? "Đã đặt lại âm báo mặc định" : "Reset to default sound", Toast.LENGTH_SHORT).show();
            });
        addPromptBtn(activity, box, dark, vi ? "Hủy" : "Cancel",
            ZaloUi.secondaryText(dark), dialog::dismiss);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(box);
        dialog.setContentView(scroll);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static void addPromptBtn(Activity activity, LinearLayout parent, boolean darkMode,
            String label, int color, Runnable action) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(color);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 11),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(darkMode ? 0xFF20252E : 0xFFF2F4F8);
        bg.setCornerRadius(ZaloUi.px(activity, 10));
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = ZaloUi.px(activity, 8);
        btn.setOnClickListener(v -> action.run());
        parent.addView(btn, lp);
    }

    public static void showManagePage(Context context, boolean darkMode, boolean vi) {
        showManagePage(context, darkMode, vi, null);
    }

    public static void showManagePage(Context context, boolean darkMode, boolean vi, Runnable onDismiss) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null) return;
        Dialog page = ZaloUi.page(activity, vi ? "Âm báo riêng theo liên hệ" : "Per-contact alert sounds", darkMode);
        if (onDismiss != null) page.setOnDismissListener(d -> onDismiss.run());
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            list.removeAllViews();
            Map<String, String> items = allConfigured(activity);
            if (items.isEmpty()) {
                TextView empty = ZaloUi.text(activity,
                    vi ? "Chưa cài âm báo riêng cho liên hệ nào.\nMở Tùy chọn (⋮) trong bất kỳ đoạn chat nào hoặc nhấn giữ hội thoại để gán nhạc chuông tin nhắn riêng."
                        : "No per-contact sounds configured yet.\nOpen any chat's Options or long-press a conversation to assign a custom alert sound.",
                    darkMode);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 24),
                    ZaloUi.px(activity, 20), ZaloUi.px(activity, 24));
                list.addView(empty);
                return;
            }
            for (Map.Entry<String, String> entry : items.entrySet()) {
                String cid = entry.getKey();
                String lbl = entry.getValue();
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
                    ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(darkMode ? 0xFF1D2026 : 0xFFF7F8FA);
                bg.setCornerRadius(ZaloUi.px(activity, 12));
                card.setBackground(bg);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMargins(ZaloUi.px(activity, 16), ZaloUi.px(activity, 5),
                    ZaloUi.px(activity, 16), ZaloUi.px(activity, 5));

                TextView t = ZaloUi.text(activity, lbl, darkMode);
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                card.addView(t);

                TextView sub = ZaloUi.text(activity,
                    vi ? "Chạm để đổi tệp âm thanh hoặc gỡ bỏ" : "Tap to replace or remove", darkMode);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                sub.setTextColor(ZaloUi.secondaryText(darkMode));
                card.addView(sub);

                card.setOnClickListener(v -> openContactSoundPrompt(activity, cid, lbl, render[0]));
                list.addView(card, lp);
            }
        };
        render[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }
}
