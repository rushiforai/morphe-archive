/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.chat.MessageMenuRegistry;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.voice.ZaloVoiceDspStudio;
import java.io.File;
import java.util.concurrent.Executor;

/** A private copy. Only a guarded recording can expose an explicit dispatch action. */
public final class VoiceCopyEditor implements Application.ActivityLifecycleCallbacks {
    static final int ID = 0x5A585643;
    private final Activity a;
    private final String account, chat, lang;
    private final Executor worker;
    private final AlertDialog dialog;
    private final LinearLayout panel;
    private volatile boolean closed;
    private MediaPlayer player;
    private File preview;
    private java.util.function.BooleanSupplier recipient;
    private java.util.function.BiPredicate<File, Integer> send;

    public static boolean canEditRecording(Activity a, String chat) {
        return ZaloVoiceDspStudio.isEnabled(a)
                && allowed(a, ZaloEnv.currentAccount(Patch.VOICE_NOTE_DSP), chat);
    }

    public static void recording(Activity a, String chat, String path, java.util.function.BooleanSupplier recipient,
            java.util.function.BiPredicate<File, Integer> send) {
        if (!canEditRecording(a, chat) || !recipient.getAsBoolean()) return;
        VoiceCopyEditor editor = new VoiceCopyEditor(a, chat, VoiceNoteTools.voiceWorker());
        editor.recipient = recipient;
        editor.send = send;
        try { if (editor.current()) editor.load(path); }
        catch (RuntimeException unavailable) { editor.fail(); }
    }

    static boolean available(Context c, Object message, Object session) {
        return c != null && MessageMenuRegistry.isVoiceNotePatchApplied()
            && ZaloVoiceDspStudio.isEnabled(c) && VoiceNoteTools.isVoiceMessage(message)
            && allowed(c, ZaloEnv.currentAccount(Patch.VOICE_NOTE_DSP), editorChat(message, session));
    }

    private static String editorChat(Object message, Object session) {
        return MessageMenuRegistry.isScopedDispatcherApplied() ? MessageMenuRegistry.extractSessionConvId(session)
            : MessageMenuRegistry.extractConvId(message, session);
    }

    private static boolean allowed(Context c, String account, String chat) {
        return account != null && !account.trim().isEmpty() && !"0".equals(account)
            && chat != null && !chat.trim().isEmpty() && !"0".equals(chat) && !BiometricLock.isChatLocked(c, chat);
    }

    static void open(Context c, Object message, Object session, Executor worker) {
        Activity a = ZaloEnv.resumedActivity(c);
        if (a == null || ZaloEnv.topActivity(c) != a) return;
        VoiceCopyEditor editor = new VoiceCopyEditor(a, editorChat(message, session), worker);
        if (editor.current()) editor.load(MessageMenuRegistry.extractLocalMediaPath(message));
    }

    private VoiceCopyEditor(Activity a, String chat, Executor worker) {
        this.a = a;
        this.chat = chat;
        this.worker = worker;
        account = ZaloEnv.currentAccount(Patch.VOICE_NOTE_DSP);
        lang = AuroraI18n.resolveForAurora(a, ZaloEnv.isVietnamese(Patch.VOICE_NOTE_DSP, a));
        panel = new LinearLayout(a);
        panel.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * a.getResources().getDisplayMetrics().density);
        panel.setPadding(pad, pad / 2, pad, 0);
        ScrollView scroll = new ScrollView(a);
        scroll.addView(panel);
        dialog = new AlertDialog.Builder(a).setTitle(t("Edit voice copy", "Chỉnh bản sao tin thoại"))
            .setView(scroll).setNegativeButton(android.R.string.cancel, null).create();
        dialog.setOnDismissListener(d -> close());
    }

    private String t(String en, String vi) { return AuroraI18n.selectEnViOrTr(lang, en, vi); }
    private boolean current() {
        return !closed && (recipient == null || recipient.getAsBoolean()) && exportAllowed(a);
    }
    private boolean exportAllowed(Context context) {
        return a == ZaloEnv.resumedActivity(a) && a.getWindow() != null
            && (a.getWindow().getAttributes().flags & android.view.WindowManager.LayoutParams.FLAG_SECURE) == 0
            && ZaloVoiceDspStudio.isEnabled(context) && allowed(context, account, chat)
            && account.equals(ZaloEnv.currentAccount(Patch.VOICE_NOTE_DSP));
    }
    private TextView text(String value) {
        TextView view = new TextView(a);
        view.setText(value);
        panel.addView(view);
        return view;
    }
    private Button button(String value, Runnable click) {
        Button b = new Button(a);
        b.setText(value);
        b.setOnClickListener(v -> { if (current()) click.run(); else close(); });
        panel.addView(b);
        return b;
    }
    private void fail() {
        if (current() && send != null) Toast.makeText(a, t("Recording unavailable. Nothing was sent.",
                "Không đọc được bản ghi. Chưa gửi tin thoại."), Toast.LENGTH_LONG).show();
        else if (current()) Toast.makeText(a, t("Could not edit this note. Download it first and check codec support.",
            "Không chỉnh được tin này. Hãy tải tin trước và kiểm tra bộ mã hóa."), Toast.LENGTH_LONG).show();
        close();
    }
    private void load(String path) {
        text(t("Decoding on device…", "Đang giải mã trên máy…"));
        dialog.show();
        a.getApplication().registerActivityLifecycleCallbacks(this);
        worker.execute(() -> {
            try {
                File dir = new File(a.getCacheDir(), "voice-preview");
                File[] stale = dir.listFiles();
                if (stale != null) for (File old : stale) {
                    if (old.getName().startsWith("clip-") && old.getName().endsWith(".m4a")
                            && old.lastModified() < System.currentTimeMillis() - 3600000L) old.delete();
                }
                if (stale != null) for (File old : stale) {
                    if (old.getName().startsWith("outgoing-") && old.getName().endsWith(".m4a")
                            && old.lastModified() < System.currentTimeMillis() - 86400000L) old.delete();
                }
                File src = VoiceNoteTools.resolveSafeVoiceFile(a, path);
                if (closed || !exportAllowed(a) || src == null) { a.runOnUiThread(this::fail); return; }
                long size = src.length(), modified = src.lastModified();
                byte[] pcm = VoiceTranscriptTool.decodeFileTo16kMonoPcm(src);
                if (size != src.length() || modified != src.lastModified() || pcm.length < 3200) {
                    a.runOnUiThread(this::fail); return;
                }
                a.runOnUiThread(() -> { if (current()) edit(pcm, dir); else close(); });
            } catch (Exception e) { a.runOnUiThread(this::fail); }
        });
    }
    private SeekBar slider(String title, int max, int value, String suffix, String zero, int offset) {
        TextView label = text(title);
        SeekBar bar = new SeekBar(a);
        bar.setMax(max);
        bar.setProgress(value);
        Runnable refresh = () -> {
            String display = bar.getProgress() == 0 && zero != null ? zero : (bar.getProgress() + offset) + suffix;
            label.setText(title + " · " + display);
            bar.setContentDescription(label.getText());
        };
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) { refresh.run(); }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        refresh.run();
        panel.addView(bar);
        return bar;
    }
    private void edit(byte[] pcm, File dir) {
        panel.removeAllViews();
        text(t("First 90 s · AAC mono 16 kHz · Original unchanged", "90 giây đầu · AAC mono 16 kHz · Giữ nguyên bản gốc"));
        SeekBar start = slider(t("Start", "Bắt đầu"), pcm.length / 32, 0, " ms", null, 0);
        SeekBar end = slider(t("End", "Kết thúc"), pcm.length / 32, pcm.length / 32, " ms", null, 0);
        SeekBar gain = slider(t("Extra gain", "Tăng âm lượng"), 201, 0, "%", t("Normalize peak", "Chuẩn hóa đỉnh âm"), -1);
        SeekBar gate = slider(t("Gate −dBFS", "Ngưỡng lọc −dBFS"), 41, 0, "", t("Off", "Tắt"), 19);
        button(t("Prepare preview", "Tạo bản nghe thử"), () -> {
            int from = start.getProgress(), to = end.getProgress(), g = gain.getProgress(), db = gate.getProgress();
            if (to - from < 100) {
                Toast.makeText(a, t("Select at least 100 ms.",
                    "Chọn ít nhất 100 ms."), Toast.LENGTH_LONG).show();
                return;
            }
            panel.removeAllViews();
            text(t("Encoding AAC…", "Đang mã hóa AAC…"));
            worker.execute(() -> {
                File output = null;
                try {
                    if (!dir.isDirectory() && !dir.mkdirs()) throw new java.io.IOException();
                    output = File.createTempFile("clip-", ".m4a", dir);
                    VoiceCopyCodec.encode(VoiceCopyCodec.trim(pcm, from, to, g == 0 ? 0 : 99 + g, db == 0 ? 0 : -19 - db),
                        output, () -> closed || !exportAllowed(a));
                    File ready = output;
                    a.runOnUiThread(() -> { if (current()) review(ready, pcm, dir); else { ready.delete(); close(); } });
                } catch (Exception e) {
                    if (output != null) output.delete();
                    a.runOnUiThread(this::fail);
                }
            });
        });
    }
    private void review(File file, byte[] pcm, File dir) {
        preview = file;
        panel.removeAllViews();
        text("AAC · " + file.length() + " bytes");
        try {
            MediaPlayer p = new MediaPlayer();
            player = p;
            p.setDataSource(file.getPath());
            p.setOnErrorListener((mp, what, extra) -> { if (mp == player) fail(); return true; });
            p.setOnPreparedListener(mp -> {
                if (mp != player || !current()) { close(); return; }
                Hits.voiceNoteDsp();
                button(t("Play / pause", "Nghe / tạm dừng"), () -> {
                    try { if (mp.isPlaying()) mp.pause(); else mp.start(); } catch (RuntimeException e) { fail(); }
                });
                button(t("Edit again", "Chỉnh lại"), () -> { discard(); edit(pcm, dir); });
                if (send != null) {
                    button(t("Send edited voice note", "Gửi tin thoại đã chỉnh"), () -> {
                        if (preview != file || !file.isFile() || file.length() == 0) { fail(); return; }
                        int ms;
                        try { ms = mp.getDuration(); }
                        catch (IllegalStateException unavailable) { fail(); return; }
                        if (ms < 100 || ms > 91000) { fail(); return; }
                        File outgoing = new File(dir, "outgoing-" + java.util.UUID.randomUUID() + ".m4a");
                        if (!file.renameTo(outgoing)) { fail(); return; }
                        preview = null;
                        close();
                        if (!recipient.getAsBoolean() || !canEditRecording(a, chat) || !send.test(outgoing, ms)) {
                            outgoing.delete();
                            Toast.makeText(a, t("Could not hand off the clip to Zalo.", "Không chuyển được đoạn ghi âm cho Zalo."), Toast.LENGTH_LONG).show();
                        }
                    });
                    return;
                }
                button(t("Save copy to Music/ZaloVoiceNotes", "Lưu bản sao vào Music/ZaloVoiceNotes"), () -> {
                    preview = null;
                    close();
                    Context app = a.getApplicationContext();
                    worker.execute(() -> {
                        boolean saved;
                        try {
                            saved = exportAllowed(app) && VoiceNoteTools.copyToPublicMusic(app, file,
                                    "ZaloVoice_" + java.util.UUID.randomUUID() + ".m4a", "audio/mp4");
                        } finally { file.delete(); }
                        a.runOnUiThread(() -> Toast.makeText(app, saved ? t("Copy saved", "Đã lưu bản sao")
                            : t("Save failed", "Lưu thất bại"), Toast.LENGTH_SHORT).show());
                    });
                });
            });
            p.prepareAsync();
        } catch (Exception e) { fail(); }
    }
    private void discard() {
        if (player != null) { player.release(); player = null; }
        if (preview != null) { preview.delete(); preview = null; }
    }
    private void close() {
        if (closed) return;
        closed = true;
        a.getApplication().unregisterActivityLifecycleCallbacks(this);
        discard();
        if (dialog.isShowing()) dialog.dismiss();
    }
    public void onActivityPaused(Activity owner) { if (a == owner) close(); }
    public void onActivityDestroyed(Activity owner) { if (a == owner) close(); }
    public void onActivityCreated(Activity owner, Bundle state) {}
    public void onActivityStarted(Activity owner) {}
    public void onActivityStopped(Activity owner) {}
    public void onActivitySaveInstanceState(Activity owner, Bundle state) {}
    public void onActivityResumed(Activity owner) {}
}
