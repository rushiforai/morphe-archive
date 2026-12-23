package app.aqua.extension.zalo.call;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;
import app.aqua.extension.zalo.ui.ZaloUi;

/**
 * Provides in-call audio recording (manual or automatic) for Zalo voice and group calls,
 * plus a built-in Recordings & Notes manager dialog inside Aqua Settings.
 */
public final class CallRecorder {
    private static final String TAG = "AquaCallRecorder";
    private static final String DIR_NAME = "aqua_call_recordings";
    private static final String TAG_BUTTON = "aqua_call_record_btn";

    private static MediaRecorder activeRecorder;
    private static File activeFile;
    private static boolean isRecording;
    private static long recordStartMs;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Runnable tickRunnable;
    private static TextView activeLabel;

    private CallRecorder() { }

    /** Called from {@code ZmInCallActivity.onCreate} and {@code GroupCallActivity.onCreate}. */
    public static void onCallActivityCreated(Activity activity, boolean isGroup) {
        if (activity == null) return;
        if (!AquaPrefs.bool(activity, AquaPrefs.CALL_RECORDING_ENABLED, AquaPrefs.DEFAULT_CALL_RECORDING_ENABLED)) {
            return;
        }
        MAIN.postDelayed(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                attachOverlayButton(activity, isGroup);
                if (AquaPrefs.bool(activity, AquaPrefs.CALL_RECORDING_AUTO, AquaPrefs.DEFAULT_CALL_RECORDING_AUTO)) {
                    startRecording(activity, isGroup ? "group" : "voice");
                }
            } catch (Throwable t) {
                Log.e(TAG, "Failed to attach call record button", t);
            }
        }, 450L);
    }

    /** Called from {@code ZmInCallActivity.onDestroy} and {@code GroupCallActivity.onDestroy}. */
    public static void onCallActivityDestroyed(Activity activity) {
        stopRecording(activity, true);
        activeLabel = null;
    }

    private static void attachOverlayButton(Activity activity, boolean isGroup) {
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        if (root.findViewWithTag(TAG_BUTTON) != null) return;

        boolean vi = ZaloEnv.isVietnamese(activity);
        LinearLayout pill = new LinearLayout(activity);
        pill.setTag(TAG_BUTTON);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(ZaloUi.dp(activity, 12), ZaloUi.dp(activity, 8), ZaloUi.dp(activity, 12), ZaloUi.dp(activity, 8));

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.dp(activity, 20));
        bg.setColor(0xAA000000);
        bg.setStroke(ZaloUi.dp(activity, 1), 0x44FFFFFF);
        pill.setBackground(bg);

        View dot = new View(activity);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(0xFFFF3B30);
        dot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(
            ZaloUi.dp(activity, 10), ZaloUi.dp(activity, 10)
        );
        dotLp.rightMargin = ZaloUi.dp(activity, 6);
        pill.addView(dot, dotLp);

        TextView label = new TextView(activity);
        label.setText(isRecording ? formatElapsed() : (vi ? "Ghi âm" : "Record"));
        label.setTextColor(Color.WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(label.getTypeface(), Typeface.BOLD);
        pill.addView(label);
        activeLabel = label;

        pill.setOnClickListener(v -> {
            if (isRecording) {
                stopRecording(activity, false);
            } else {
                startRecording(activity, isGroup ? "group" : "voice");
            }
        });

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.END
        );
        lp.topMargin = ZaloUi.dp(activity, 52);
        lp.rightMargin = ZaloUi.dp(activity, 16);
        root.addView(pill, lp);
    }

    public static synchronized boolean startRecording(Context context, String callType) {
        if (isRecording || context == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
            && context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(
                context,
                ZaloEnv.isVietnamese(context) ? "Chưa có quyền micro để ghi âm" : "Microphone permission required",
                Toast.LENGTH_SHORT
            ).show();
            return false;
        }

        boolean vi = ZaloEnv.isVietnamese(context);
        int format = AquaPrefs.getInt(context, AquaPrefs.CALL_RECORDING_FORMAT, AquaPrefs.DEFAULT_CALL_RECORDING_FORMAT);
        int bitrateKbps = AquaPrefs.getInt(context, AquaPrefs.CALL_RECORDING_BITRATE, AquaPrefs.DEFAULT_CALL_RECORDING_BITRATE);
        boolean useOpus = format == AquaPrefs.CALL_FORMAT_OPUS && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;

        File dir = getRecordingsDir(context);
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String ext = useOpus ? ".ogg" : ".m4a";
        File outFile = new File(dir, "Zalo_" + callType + "_" + ts + ext);

        int[] sources = {
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            MediaRecorder.AudioSource.MIC
        };

        for (int source : sources) {
            MediaRecorder mr = null;
            try {
                mr = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    ? new MediaRecorder(context)
                    : new MediaRecorder();
                mr.setAudioSource(source);
                if (useOpus) {
                    mr.setOutputFormat(MediaRecorder.OutputFormat.OGG);
                    mr.setAudioEncoder(MediaRecorder.AudioEncoder.OPUS);
                } else {
                    mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                    mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
                }
                mr.setAudioSamplingRate(48000);
                mr.setAudioEncodingBitRate(bitrateKbps * 1000);
                mr.setOutputFile(outFile.getAbsolutePath());
                mr.prepare();
                mr.start();

                activeRecorder = mr;
                activeFile = outFile;
                isRecording = true;
                recordStartMs = System.currentTimeMillis();
                startTimer();
                Toast.makeText(
                    context,
                    vi ? "Đang ghi âm cuộc gọi..." : "Recording call...",
                    Toast.LENGTH_SHORT
                ).show();
                return true;
            } catch (Throwable t) {
                Log.w(TAG, "AudioSource " + source + " failed", t);
                if (mr != null) {
                    try { mr.reset(); } catch (Throwable ignored) { }
                    try { mr.release(); } catch (Throwable ignored) { }
                }
                if (outFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    outFile.delete();
                }
            }
        }
        Toast.makeText(
            context,
            vi ? "Không thể bắt đầu ghi âm trên thiết bị này" : "Unable to start recording on this device",
            Toast.LENGTH_SHORT
        ).show();
        return false;
    }

    public static synchronized void stopRecording(Context context, boolean silent) {
        if (!isRecording) return;
        stopTimer();
        MediaRecorder mr = activeRecorder;
        File file = activeFile;
        activeRecorder = null;
        activeFile = null;
        isRecording = false;
        boolean saved = false;
        if (mr != null) {
            try {
                mr.stop();
                saved = file != null && file.exists() && file.length() > 0;
            } catch (Throwable t) {
                Log.w(TAG, "stop() failed", t);
                if (file != null && file.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    file.delete();
                }
            } finally {
                try { mr.reset(); } catch (Throwable ignored) { }
                try { mr.release(); } catch (Throwable ignored) { }
            }
        }
        if (context != null) {
            boolean vi = ZaloEnv.isVietnamese(context);
            if (activeLabel != null) {
                activeLabel.setText(vi ? "Ghi âm" : "Record");
            }
            if (!silent && saved) {
                Toast.makeText(
                    context,
                    vi ? "Đã lưu bản ghi cuộc gọi" : "Call recording saved",
                    Toast.LENGTH_SHORT
                ).show();
            }
        }
    }

    private static void startTimer() {
        stopTimer();
        tickRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isRecording) return;
                if (activeLabel != null) {
                    activeLabel.setText(formatElapsed());
                }
                MAIN.postDelayed(this, 1000L);
            }
        };
        MAIN.post(tickRunnable);
    }

    private static void stopTimer() {
        if (tickRunnable != null) {
            MAIN.removeCallbacks(tickRunnable);
            tickRunnable = null;
        }
    }

    private static String formatElapsed() {
        long sec = Math.max(0L, (System.currentTimeMillis() - recordStartMs) / 1000L);
        return String.format(Locale.US, "%02d:%02d", sec / 60L, sec % 60L);
    }

    public static File getRecordingsDir(Context context) {
        File base = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if (base == null) base = context.getFilesDir();
        File dir = new File(base, DIR_NAME);
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir;
    }

    /** Opens the Recordings & Notes manager dialog (search, play, export to Downloads, delete). */
    public static void showRecordingsDialog(Activity activity, boolean dark, boolean vi) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        int bg = dark ? 0xFF1C1C1E : 0xFFFFFFFF;
        int stroke = dark ? 0xFF333336 : 0x1A000000;
        int titleColor = dark ? 0xFFFFFFFF : 0xFF111111;
        int subColor = dark ? 0xFFAAAAAA : 0xFF666666;
        int accent = ZaloUi.accentColor(dark);

        final MediaPlayer[] playerRef = new MediaPlayer[1];

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(bg);
        cardBg.setCornerRadius(ZaloUi.dp(activity, 20));
        cardBg.setStroke(Math.max(1, ZaloUi.dp(activity, 1)), stroke);
        card.setBackground(cardBg);
        int pad = ZaloUi.dp(activity, 16);
        card.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(activity);
        title.setText(vi ? "Ghi âm và Ghi chú" : "Call Recordings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(title.getTypeface(), Typeface.BOLD);
        title.setTextColor(titleColor);
        card.addView(title);

        EditText search = new EditText(activity);
        search.setHint(vi ? "Tìm theo tên bản ghi..." : "Search recordings...");
        search.setTextColor(titleColor);
        search.setHintTextColor(subColor);
        search.setSingleLine(true);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        sLp.topMargin = ZaloUi.dp(activity, 8);
        sLp.bottomMargin = ZaloUi.dp(activity, 8);
        card.addView(search, sLp);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        card.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.dp(activity, 320)
        ));

        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            list.removeAllViews();
            String query = search.getText() == null ? "" : search.getText().toString().trim().toLowerCase(Locale.ROOT);
            File[] raw = getRecordingsDir(activity).listFiles();
            List<File> files = new ArrayList<>();
            if (raw != null) {
                Arrays.sort(raw, new Comparator<File>() {
                    @Override
                    public int compare(File a, File b) {
                        return Long.compare(b.lastModified(), a.lastModified());
                    }
                });
                for (File f : raw) {
                    if (f.isFile() && (query.isEmpty() || f.getName().toLowerCase(Locale.ROOT).contains(query))) {
                        files.add(f);
                    }
                }
            }
            if (files.isEmpty()) {
                TextView empty = new TextView(activity);
                empty.setText(vi ? "Chưa có bản ghi cuộc gọi nào" : "No call recordings yet");
                empty.setTextColor(subColor);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(0, ZaloUi.dp(activity, 40), 0, ZaloUi.dp(activity, 40));
                list.addView(empty);
                return;
            }
            for (File f : files) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(ZaloUi.dp(activity, 8), ZaloUi.dp(activity, 10), ZaloUi.dp(activity, 8), ZaloUi.dp(activity, 10));

                LinearLayout info = new LinearLayout(activity);
                info.setOrientation(LinearLayout.VERTICAL);
                TextView name = new TextView(activity);
                name.setText(f.getName());
                name.setTextColor(titleColor);
                name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                name.setSingleLine(true);
                info.addView(name);

                TextView meta = new TextView(activity);
                meta.setText(String.format(Locale.US, "%.1f KB", f.length() / 1024f));
                meta.setTextColor(subColor);
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                info.addView(meta);
                row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

                TextView playBtn = makeChip(activity, vi ? "Nghe" : "Play", accent);
                playBtn.setOnClickListener(v -> playFile(activity, playerRef, f));
                row.addView(playBtn);

                TextView saveBtn = makeChip(activity, vi ? "Tải" : "Save", 0xFF2E7D32);
                saveBtn.setOnClickListener(v -> {
                    boolean ok = exportToDownloads(activity, f);
                    Toast.makeText(
                        activity,
                        ok ? (vi ? "Đã lưu vào Downloads/ZaloRecordings" : "Saved to Downloads/ZaloRecordings")
                            : (vi ? "Lưu thất bại" : "Save failed"),
                        Toast.LENGTH_SHORT
                    ).show();
                });
                row.addView(saveBtn);

                TextView delBtn = makeChip(activity, vi ? "Xóa" : "Del", 0xFFD32F2F);
                delBtn.setOnClickListener(v -> {
                    stopPlayer(playerRef);
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                    rebuild[0].run();
                });
                row.addView(delBtn);

                list.addView(row);
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { rebuild[0].run(); }
        });
        rebuild[0].run();

        TextView close = new TextView(activity);
        close.setText(vi ? "Đóng" : "Close");
        close.setTextColor(accent);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        close.setGravity(Gravity.END);
        close.setPadding(ZaloUi.dp(activity, 8), ZaloUi.dp(activity, 10), ZaloUi.dp(activity, 8), 0);
        close.setOnClickListener(v -> dialog.dismiss());
        card.addView(close);

        dialog.setOnDismissListener(d -> stopPlayer(playerRef));
        dialog.setContentView(card);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(
                Math.min(activity.getResources().getDisplayMetrics().widthPixels - ZaloUi.dp(activity, 32), ZaloUi.dp(activity, 400)),
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
        dialog.show();
    }

    private static TextView makeChip(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        tv.setPadding(ZaloUi.dp(ctx, 8), ZaloUi.dp(ctx, 4), ZaloUi.dp(ctx, 8), ZaloUi.dp(ctx, 4));
        return tv;
    }

    private static void playFile(Context context, MediaPlayer[] ref, File f) {
        stopPlayer(ref);
        try {
            MediaPlayer mp = new MediaPlayer();
            mp.setDataSource(f.getAbsolutePath());
            mp.setOnCompletionListener(m -> stopPlayer(ref));
            mp.prepare();
            mp.start();
            ref[0] = mp;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to play recording", t);
            Toast.makeText(context, ZaloEnv.isVietnamese(context) ? "Không phát được file" : "Playback failed", Toast.LENGTH_SHORT).show();
        }
    }

    private static void stopPlayer(MediaPlayer[] ref) {
        if (ref[0] != null) {
            try { ref[0].stop(); } catch (Throwable ignored) { }
            try { ref[0].release(); } catch (Throwable ignored) { }
            ref[0] = null;
        }
    }

    private static boolean exportToDownloads(Context context, File src) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, src.getName());
                values.put(MediaStore.Downloads.MIME_TYPE, src.getName().endsWith(".ogg") ? "audio/ogg" : "audio/mp4");
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ZaloRecordings");
                Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                try (InputStream in = new FileInputStream(src);
                     OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                    if (out == null) return false;
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }
                return true;
            }
            File outDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "ZaloRecordings");
            if (!outDir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                outDir.mkdirs();
            }
            File dst = new File(outDir, src.getName());
            try (InputStream in = new FileInputStream(src);
                 OutputStream out = new FileOutputStream(dst)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Export failed", t);
            return false;
        }
    }
}
