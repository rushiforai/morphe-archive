package hooman.morphe.extension.swiftkey.gigaam;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;

public final class GigaAmSettingsActivity extends Activity {
    private static final String ONNX_BASE_URL =
            "https://huggingface.co/Dmitriy-yiu/sherpa-onnx-nemo-transducer-punct-giga-am-v4-ru-en-2026-11-28/resolve/c31066d47cb52bca492b1f770c087fe95cdbe913/";
    private static final String[] ONNX_FILES = {
            "encoder.int8.onnx", "decoder.onnx", "joiner.onnx", "tokens.txt"
    };
    private static final String GGUF_URL =
            "https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF/resolve/main/GigaAM-Dev-Q8_0.gguf";
    private static final String GGUF_FILE_NAME = "GigaAM-Dev-Q8_0.gguf";
    private static final String UK_BASE_URL =
            "https://huggingface.co/ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8/resolve/main/";
    private static final String[] UK_FILES = {
            "model.int8.onnx", "tokens.txt"
    };

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicBoolean downloading = new AtomicBoolean(false);
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    private TextView statusView;
    private TextView progressText;
    private ProgressBar progressBar;
    private Button btnDownloadOnnx;
    private Button btnDownloadGguf;
    private Button btnDownloadUk;
    private Button btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GigaAmVoiceConfig.init(this);
        setTitle("Голосовой ввод GigaAM (SwiftKey)");

        float density = getResources().getDisplayMetrics().density;
        int pad = (int) (20 * density);
        int gap = (int) (12 * density);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView header = new TextView(this);
        header.setText("Движок голосового ввода в SwiftKey");
        header.setTextSize(18f);
        root.addView(header);

        RadioGroup group = new RadioGroup(this);
        RadioButton rbGiga = new RadioButton(this);
        rbGiga.setId(1);
        rbGiga.setText("GigaAM v4 (ONNX, sherpa-onnx)");

        RadioButton rbGguf = new RadioButton(this);
        rbGguf.setId(2);
        rbGguf.setText("GigaAM-Dev (GGUF, transcribe.cpp)");

        RadioButton rbUk = new RadioButton(this);
        rbUk.setId(4);
        rbUk.setText("GigaAM Ukrainian (ONNX CTC, только украинский)");

        RadioButton rbSys = new RadioButton(this);
        rbSys.setId(3);
        rbSys.setText("Встроенный SwiftKey (Google / системный)");

        group.addView(rbGiga);
        group.addView(rbGguf);
        group.addView(rbUk);
        group.addView(rbSys);
        String cur = GigaAmVoiceConfig.getEngine(this);
        group.check(GigaAmVoiceConfig.ENGINE_GGUF.equals(cur) ? 2
                : (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(cur) ? 4
                : (GigaAmVoiceConfig.ENGINE_SYSTEM.equals(cur) ? 3 : 1)));
        group.setOnCheckedChangeListener((g, id) ->
                GigaAmVoiceConfig.setEngine(
                        this,
                        id == 2 ? GigaAmVoiceConfig.ENGINE_GGUF
                                : (id == 4 ? GigaAmVoiceConfig.ENGINE_UKRAINIAN
                                : (id == 3 ? GigaAmVoiceConfig.ENGINE_SYSTEM : GigaAmVoiceConfig.ENGINE_GIGAAM))));
        root.addView(group);

        TextView modeHeader = new TextView(this);
        modeHeader.setText("Режим диктовки");
        modeHeader.setTextSize(16f);
        modeHeader.setPadding(0, pad, 0, gap / 2);
        root.addView(modeHeader);

        RadioGroup modeGroup = new RadioGroup(this);
        RadioButton rbStream = new RadioButton(this);
        rbStream.setId(10);
        rbStream.setText("Стриминг (по словам во время речи)");

        RadioButton rbOnStop = new RadioButton(this);
        rbOnStop.setId(11);
        rbOnStop.setText("После остановки (нажал -> сказал -> нажал -> текст)");

        modeGroup.addView(rbStream);
        modeGroup.addView(rbOnStop);
        modeGroup.check(GigaAmVoiceConfig.isStreamingMode(this) ? 10 : 11);
        modeGroup.setOnCheckedChangeListener((g, id) ->
                GigaAmVoiceConfig.setDictationMode(
                        this,
                        id == 11 ? GigaAmVoiceConfig.MODE_ON_STOP : GigaAmVoiceConfig.MODE_STREAMING));
        root.addView(modeGroup);

        TextView silenceHeader = new TextView(this);
        silenceHeader.setText("Когда выключать микрофон (в стриминге)");
        silenceHeader.setTextSize(16f);
        silenceHeader.setPadding(0, pad, 0, gap / 2);
        root.addView(silenceHeader);

        RadioGroup silenceGroup = new RadioGroup(this);
        RadioButton rbNever = new RadioButton(this);
        rbNever.setId(20);
        rbNever.setText("Только по нажатию (долгая диктовка)");

        RadioButton rb3s = new RadioButton(this);
        rb3s.setId(21);
        rb3s.setText("Через 3 сек молчания");

        RadioButton rb5s = new RadioButton(this);
        rb5s.setId(22);
        rb5s.setText("Через 5 сек молчания");

        silenceGroup.addView(rbNever);
        silenceGroup.addView(rb3s);
        silenceGroup.addView(rb5s);
        long curTimeout = GigaAmVoiceConfig.getSilenceTimeoutMs(this);
        silenceGroup.check(curTimeout == 3000L ? 21 : (curTimeout == 5000L ? 22 : 20));
        silenceGroup.setOnCheckedChangeListener((g, id) ->
                GigaAmVoiceConfig.setSilenceTimeoutMs(
                        this,
                        id == 21 ? 3000L : (id == 22 ? 5000L : 0L)));
        root.addView(silenceGroup);

        CheckBox cbHold = new CheckBox(this);
        cbHold.setText("Диктовка по зажатию (держи микрофон -> говори -> отпусти)");
        cbHold.setPadding(0, gap, 0, gap);
        cbHold.setChecked(GigaAmVoiceConfig.isHoldToTalk(this));
        cbHold.setOnCheckedChangeListener((btn, checked) ->
                GigaAmVoiceConfig.setHoldToTalk(this, checked));
        root.addView(cbHold);

        CheckBox cbAutoUk = new CheckBox(this);
        cbAutoUk.setText("Автопереключение на украинский по раскладке клавиатуры");
        cbAutoUk.setPadding(0, 0, 0, gap);
        cbAutoUk.setChecked(GigaAmVoiceConfig.isAutoUkByLayout(this));
        cbAutoUk.setOnCheckedChangeListener((btn, checked) ->
                GigaAmVoiceConfig.setAutoUkByLayout(this, checked));
        root.addView(cbAutoUk);

        statusView = new TextView(this);
        statusView.setPadding(0, pad, 0, gap);
        root.addView(statusView);

        btnDownloadOnnx = new Button(this);
        btnDownloadOnnx.setText("Скачать GigaAM v4 (ONNX, ~247 МБ)");
        btnDownloadOnnx.setOnClickListener(v -> startOnnxDownload());
        root.addView(btnDownloadOnnx);

        btnDownloadGguf = new Button(this);
        btnDownloadGguf.setText("Скачать GigaAM-Dev (GGUF, ~250 МБ)");
        btnDownloadGguf.setOnClickListener(v -> startGgufDownload());
        root.addView(btnDownloadGguf);

        btnDownloadUk = new Button(this);
        btnDownloadUk.setText("Скачать GigaAM Ukrainian (ONNX, ~225 МБ)");
        btnDownloadUk.setOnClickListener(v -> startUkrainianDownload());
        root.addView(btnDownloadUk);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        root.addView(progressBar);

        progressText = new TextView(this);
        progressText.setPadding(0, gap / 2, 0, gap / 2);
        progressText.setVisibility(View.GONE);
        root.addView(progressText);

        btnCancel = new Button(this);
        btnCancel.setText("Отменить загрузку");
        btnCancel.setVisibility(View.GONE);
        btnCancel.setOnClickListener(v -> cancelled.set(true));
        root.addView(btnCancel);

        refreshStatus();
        setContentView(scroll);
    }

    @Override
    protected void onDestroy() {
        cancelled.set(true);
        super.onDestroy();
    }

    private void refreshStatus() {
        File onnxDir = GigaAmVoiceConfig.findModelDirectory(this);
        File ggufFile = GigaAmVoiceConfig.findGgufModelFile(this);
        File ukDir = GigaAmVoiceConfig.findUkrainianModelDirectory(this);
        statusView.setText(
                "ONNX GigaAM v4: " + (onnxDir != null ? "установлена (" + onnxDir.getAbsolutePath() + ")" : "не скачана")
                        + "\n\nGGUF GigaAM-Dev: " + (ggufFile != null ? "установлена (" + ggufFile.getName() + ")" : "не скачана")
                        + "\n\nONNX GigaAM Ukrainian: " + (ukDir != null ? "установлена (" + ukDir.getAbsolutePath() + ")" : "не скачана")
        );
        boolean busy = downloading.get();
        btnDownloadOnnx.setEnabled(!busy);
        btnDownloadGguf.setEnabled(!busy);
        btnDownloadUk.setEnabled(!busy);
        btnCancel.setVisibility(busy ? View.VISIBLE : View.GONE);
    }

    private void startOnnxDownload() {
        if (!downloading.compareAndSet(false, true)) return;
        cancelled.set(false);
        setProgressUi(true, 0, "Загрузка GigaAM v4 (ONNX)...");
        new Thread(() -> {
            File targetDir = new File(getExternalFilesDir(null), "gigaam_v4");
            if (!targetDir.exists()) targetDir.mkdirs();
            try {
                for (int i = 0; i < ONNX_FILES.length; i++) {
                    if (cancelled.get()) throw new RuntimeException("Отменено пользователем");
                    String name = ONNX_FILES[i];
                    File outFile = new File(targetDir, name);
                    final int idx = i + 1;
                    downloadUrlToFile(ONNX_BASE_URL + name, outFile, (done, total) -> {
                        int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                        String mb = String.format("%.1f / %.1f МБ", done / 1048576f, Math.max(total, 1) / 1048576f);
                        setProgressUi(true, pct, "ONNX [" + idx + "/" + ONNX_FILES.length + "] " + name + " (" + mb + ")");
                    });
                }
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 100, "GigaAM v4 (ONNX) успешно скачана!");
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            } catch (Throwable t) {
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 0, "Ошибка загрузки ONNX: " + t.getMessage());
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            }
        }, "gigaam-onnx-dl").start();
    }

    private void startGgufDownload() {
        if (!downloading.compareAndSet(false, true)) return;
        cancelled.set(false);
        setProgressUi(true, 0, "Загрузка GigaAM-Dev (GGUF)...");
        new Thread(() -> {
            File targetDir = new File(getExternalFilesDir(null), "gguf");
            if (!targetDir.exists()) targetDir.mkdirs();
            File outFile = new File(targetDir, GGUF_FILE_NAME);
            try {
                downloadUrlToFile(GGUF_URL, outFile, (done, total) -> {
                    int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                    String mb = String.format("%.1f / %.1f МБ", done / 1048576f, Math.max(total, 1) / 1048576f);
                    setProgressUi(true, pct, "GGUF: " + GGUF_FILE_NAME + " (" + mb + ")");
                });
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 100, "GigaAM-Dev (GGUF) успешно скачана!");
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            } catch (Throwable t) {
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 0, "Ошибка загрузки GGUF: " + t.getMessage());
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            }
        }, "gigaam-gguf-dl").start();
    }

    private void startUkrainianDownload() {
        if (!downloading.compareAndSet(false, true)) return;
        cancelled.set(false);
        setProgressUi(true, 0, "Загрузка GigaAM Ukrainian (ONNX)...");
        new Thread(() -> {
            File targetDir = new File(getExternalFilesDir(null), "gigaam_uk");
            if (!targetDir.exists()) targetDir.mkdirs();
            try {
                for (int i = 0; i < UK_FILES.length; i++) {
                    if (cancelled.get()) throw new RuntimeException("Отменено пользователем");
                    String name = UK_FILES[i];
                    File outFile = new File(targetDir, name);
                    final int idx = i + 1;
                    downloadUrlToFile(UK_BASE_URL + name, outFile, (done, total) -> {
                        int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                        String mb = String.format("%.1f / %.1f МБ", done / 1048576f, Math.max(total, 1) / 1048576f);
                        setProgressUi(true, pct, "Ukrainian [" + idx + "/" + UK_FILES.length + "] " + name + " (" + mb + ")");
                    });
                }
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 100, "GigaAM Ukrainian (ONNX) успешно скачана!");
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            } catch (Throwable t) {
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 0, "Ошибка загрузки Ukrainian ONNX: " + t.getMessage());
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            }
        }, "gigaam-uk-dl").start();
    }

    private void setProgressUi(boolean visible, int pct, String text) {
        mainHandler.post(() -> {
            progressBar.setVisibility(visible ? View.VISIBLE : View.GONE);
            progressBar.setProgress(Math.max(0, Math.min(100, pct)));
            progressText.setVisibility(View.VISIBLE);
            progressText.setText(text);
            btnDownloadOnnx.setEnabled(!downloading.get());
            btnDownloadGguf.setEnabled(!downloading.get());
            btnDownloadUk.setEnabled(!downloading.get());
            btnCancel.setVisibility(downloading.get() ? View.VISIBLE : View.GONE);
        });
    }

    private interface ProgressCb {
        void onProgress(long downloaded, long total);
    }

    private void downloadUrlToFile(String urlStr, File dest, ProgressCb cb) throws Exception {
        File tmp = new File(dest.getParentFile(), dest.getName() + ".part");
        HttpURLConnection conn = openWithRedirects(urlStr, 0);
        try {
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new RuntimeException("HTTP " + code);
            }
            long total = conn.getContentLengthLong();
            long downloaded = 0;
            long lastUi = 0;
            try (InputStream in = new BufferedInputStream(conn.getInputStream(), 65536);
                 FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (cancelled.get()) {
                        tmp.delete();
                        throw new RuntimeException("Отменено");
                    }
                    out.write(buf, 0, n);
                    downloaded += n;
                    long now = System.currentTimeMillis();
                    if (now - lastUi >= 200) {
                        lastUi = now;
                        cb.onProgress(downloaded, total);
                    }
                }
                out.flush();
            }
            cb.onProgress(downloaded, total);
            if (dest.exists()) dest.delete();
            if (!tmp.renameTo(dest)) {
                throw new RuntimeException("Не удалось сохранить " + dest.getName());
            }
        } finally {
            conn.disconnect();
        }
    }

    private static HttpURLConnection openWithRedirects(String urlStr, int depth) throws Exception {
        if (depth > 8) throw new RuntimeException("Слишком много редиректов");
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        conn.setRequestProperty("User-Agent", "SwiftKey-GigaAM/1.0");
        int code = conn.getResponseCode();
        if (code == HttpURLConnection.HTTP_MOVED_PERM
                || code == HttpURLConnection.HTTP_MOVED_TEMP
                || code == HttpURLConnection.HTTP_SEE_OTHER
                || code == 307 || code == 308) {
            String loc = conn.getHeaderField("Location");
            conn.disconnect();
            if (loc == null || loc.isEmpty()) throw new RuntimeException("Пустой редирект");
            URL next = new URL(new URL(urlStr), loc);
            return openWithRedirects(next.toString(), depth + 1);
        }
        return conn;
    }
}
