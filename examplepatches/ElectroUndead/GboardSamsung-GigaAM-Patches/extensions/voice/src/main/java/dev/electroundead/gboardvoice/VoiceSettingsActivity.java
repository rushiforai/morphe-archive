package dev.electroundead.gboardvoice;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class VoiceSettingsActivity extends Activity {
    private static final int REQ_EXPORT_JSON = 201;
    private static final int REQ_IMPORT_JSON = 202;
    private static final int REQ_IMPORT_YDIC = 203;

    private static final String[][] PROVIDERS = {
            {VoiceSettings.PROVIDER_GIGAAM_DEV, "GigaAM-Dev (офлайн)"},
            {VoiceSettings.PROVIDER_ELEVENLABS, "ElevenLabs Scribe v2"},
            {VoiceSettings.PROVIDER_DEEPGRAM, "Deepgram Nova-3"},
            {VoiceSettings.PROVIDER_GROQ, "Groq Whisper v3 Turbo"},
            {VoiceSettings.PROVIDER_STOCK, "Штатный Gboard"}
    };

    // Adaptive DayNight palette matching GboardSamsung One UI / Material 3 style
    private boolean isDark;
    private int colorBg;
    private int colorCard;
    private int colorDivider;
    private int colorTextPrimary;
    private int colorTextSecondary;
    private int colorAccent;
    private int colorOk;
    private int colorWarn;
    private int colorRipple;
    private int colorBtnSecondary;

    private TextView providerValueView;
    private TextView variantValueView;
    private TextView historySummaryView;
    private TextView cloudSummaryView;
    private TextView modelStatusView;
    private TextView dictStatusView;
    private ProgressBar downloadProgress;
    private Button downloadBtn;
    private Button delBtn;
    private final AtomicBoolean downloadCancelled = new AtomicBoolean(false);
    private volatile boolean isDownloading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        initPalette();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(colorBg);
            getWindow().setNavigationBarColor(colorBg);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !isDark) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProviderLabel();
        refreshVariantLabel();
        refreshHistorySummary();
        refreshCloudSummary();
        refreshModelStatus();
        refreshDictStatus();
    }

    private void initPalette() {
        int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        isDark = (night == Configuration.UI_MODE_NIGHT_YES);
        if (isDark) {
            colorBg = Color.parseColor("#0B0D12");
            colorCard = Color.parseColor("#171A21");
            colorDivider = Color.parseColor("#252A34");
            colorTextPrimary = Color.parseColor("#F1F3F4");
            colorTextSecondary = Color.parseColor("#9AA0A6");
            colorAccent = Color.parseColor("#4C8DF6");
            colorOk = Color.parseColor("#81C995");
            colorWarn = Color.parseColor("#F28B82");
            colorRipple = Color.parseColor("#26FFFFFF");
            colorBtnSecondary = Color.parseColor("#2A2F3A");
        } else {
            colorBg = Color.parseColor("#F2F4F7");
            colorCard = Color.parseColor("#FFFFFF");
            colorDivider = Color.parseColor("#E6EAF0");
            colorTextPrimary = Color.parseColor("#111318");
            colorTextSecondary = Color.parseColor("#5F6368");
            colorAccent = Color.parseColor("#1A73E8");
            colorOk = Color.parseColor("#188038");
            colorWarn = Color.parseColor("#D93025");
            colorRipple = Color.parseColor("#1A000000");
            colorBtnSecondary = Color.parseColor("#E8ECEF");
        }
    }

    private void buildUi() {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(colorBg);
        outer.setFitsSystemWindows(true);

        // Top App Bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(8), dp(12), dp(16), dp(8));

        TextView backBtn = new TextView(this);
        backBtn.setText("\u2190");
        backBtn.setTextColor(colorTextPrimary);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setMinimumWidth(dp(44));
        backBtn.setMinimumHeight(dp(44));
        backBtn.setBackground(makeRippleBg(Color.TRANSPARENT, dp(22)));
        backBtn.setOnClickListener(v -> finish());
        topBar.addView(backBtn);

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(dp(8), 0, 0, 0);
        TextView title = new TextView(this);
        title.setText("GigaAM и дополнения");
        title.setTextColor(colorTextPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        TextView subtitle = new TextView(this);
        subtitle.setText("Офлайн-голос, облака, словарь YDIC и язык по приложениям");
        subtitle.setTextColor(colorTextSecondary);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        titleBox.addView(title);
        titleBox.addView(subtitle);
        topBar.addView(titleBox, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        outer.addView(topBar);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(4), dp(14), dp(32));
        scroll.addView(root);
        outer.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // === SECTION 1: ГОЛОСОВОЙ ВВОД ===
        root.addView(makeGroupLabel("Голосовой ввод"));
        LinearLayout voiceCard = makeGroupCard();

        providerValueView = addMenuRow(voiceCard, "Активный движок", "", this::showProviderDialog);
        addDivider(voiceCard);
        variantValueView = addMenuRow(voiceCard, "Вариант модели GigaAM-Dev", "", this::showVariantDialog);
        addDivider(voiceCard);

        // Model status + progress + action buttons inside card
        LinearLayout modelBox = new LinearLayout(this);
        modelBox.setOrientation(LinearLayout.VERTICAL);
        modelBox.setPadding(dp(16), dp(12), dp(16), dp(14));

        modelStatusView = new TextView(this);
        modelStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        modelStatusView.setPadding(0, 0, 0, dp(8));
        modelBox.addView(modelStatusView);

        downloadProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        downloadProgress.setMax(100);
        downloadProgress.setVisibility(View.GONE);
        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        progLp.bottomMargin = dp(8);
        modelBox.addView(downloadProgress, progLp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        downloadBtn = makePillButton("Скачать модель", true);
        downloadBtn.setOnClickListener(v -> onDownloadClicked());
        delBtn = makePillButton("Удалить модель", false);
        delBtn.setOnClickListener(v -> {
            VoiceModelManager.deleteAllModels(this);
            refreshModelStatus();
            Toast.makeText(this, "Модели удалены", Toast.LENGTH_SHORT).show();
        });
        btnRow.addView(downloadBtn, new LinearLayout.LayoutParams(0, dp(42), 1f));
        btnRow.addView(new View(this), new LinearLayout.LayoutParams(dp(8), 1));
        btnRow.addView(delBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(42)));
        modelBox.addView(btnRow);
        voiceCard.addView(modelBox);

        addDivider(voiceCard);
        addSwitchRow(
                voiceCard,
                "Общая папка /sdcard/GigaAM",
                "Файл модели сохраняется при переустановке Gboard",
                VoiceSettings.isUseSharedFolder(this),
                checked -> {
                    VoiceSettings.setUseSharedFolder(this, checked);
                    if (checked && !VoiceModelManager.hasAllFilesAccess()) {
                        requestAllFilesAccess();
                    }
                    refreshModelStatus();
                });
        addDivider(voiceCard);
        addSwitchRow(
                voiceCard,
                "Копировать надиктованное в буфер",
                "Автоматически копировать каждую распознанную фразу в буфер обмена",
                VoiceSettings.isCopyToClipboard(this),
                c -> VoiceSettings.setCopyToClipboard(this, c));
        addDivider(voiceCard);
        historySummaryView = addMenuRow(voiceCard, "История диктовок", "", this::showHistoryDialog);
        root.addView(voiceCard);

        // === SECTION 2: УПРАВЛЕНИЕ С КЛАВИАТУРЫ ===
        root.addView(makeGroupLabel("Управление с клавиатуры"));
        LinearLayout spaceCard = makeGroupCard();
        addSwitchRow(
                spaceCard,
                "Голос по правой части пробела",
                "Удерживайте правый край пробела, пока говорите; отпустили — текст вставился",
                VoiceSettings.isSpacebarVoiceEnabled(this),
                c -> {
                    VoiceSettings.setSpacebarVoiceEnabled(this, c);
                    // Push-to-talk is the only spacebar mode now; no separate toggle.
                    VoiceSettings.setSpacebarHoldMode(this, true);
                });
        addDivider(spaceCard);
        addSwitchRow(
                spaceCard,
                "Скрыть микрофон в шапке",
                "Убирает штатную кнопку микрофона с верхней панели Gboard",
                VoiceSettings.isHideHeaderMic(this),
                c -> VoiceSettings.setHideHeaderMic(this, c));
        root.addView(spaceCard);

        // === SECTION 3: ОБЛАЧНЫЕ ПРОВАЙДЕРЫ ===
        root.addView(makeGroupLabel("Облачные провайдеры"));
        LinearLayout cloudCard = makeGroupCard();
        cloudSummaryView = addMenuRow(
                cloudCard,
                "API-ключи (ElevenLabs, Deepgram, Groq)",
                "",
                this::showCloudKeysDialog);
        root.addView(cloudCard);

        // === SECTION 4: ДОПОЛНЕНИЯ И СЛОВАРЬ ===
        root.addView(makeGroupLabel("Дополнения и словарь"));
        LinearLayout extrasCard = makeGroupCard();

        addSwitchRow(
                extrasCard,
                "Внешний офлайн-словарь (YDIC)",
                "Подсказки префиксов и следующего слова из файла .ydic",
                dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isEnabled(this),
                c -> {
                    dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setEnabled(this, c);
                    refreshDictStatus();
                });

        addDivider(extrasCard);
        addSwitchRow(
                extrasCard,
                "Скрывать стоковые подсказки Gboard",
                "Не показывать подсказки Gboard рядом со словарём YDIC (в паролях не скрывает)",
                dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isHideStockSuggestions(this),
                c -> dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setHideStockSuggestions(this, c));

        addDivider(extrasCard);
        addSwitchRow(extrasCard, "Автозамена по пробелу (YDIC)",
                "Исправлять опечатки по словарю. Чтобы отменить замену, нажмите удаление.",
                dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isAutocorrectEnabled(this),
                c -> dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setAutocorrectEnabled(this, c));

        LinearLayout dictBox = new LinearLayout(this);
        dictBox.setOrientation(LinearLayout.VERTICAL);
        dictBox.setPadding(dp(16), 0, dp(16), dp(14));
        dictStatusView = new TextView(this);
        dictStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        dictStatusView.setPadding(0, 0, 0, dp(8));
        dictBox.addView(dictStatusView);

        LinearLayout dRow = new LinearLayout(this);
        dRow.setOrientation(LinearLayout.HORIZONTAL);
        Button pickDictBtn = makePillButton("Выбрать .ydic", true);
        pickDictBtn.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_IMPORT_YDIC);
        });
        Button delDictBtn = makePillButton("Удалить словарь", false);
        delDictBtn.setOnClickListener(v -> {
            boolean ok = dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.deleteDict(this);
            refreshDictStatus();
            Toast.makeText(this, ok ? "Словарь удалён" : "Не удалось удалить файл словаря",
                    Toast.LENGTH_SHORT).show();
        });
        dRow.addView(pickDictBtn, new LinearLayout.LayoutParams(0, dp(40), 1f));
        dRow.addView(new View(this), new LinearLayout.LayoutParams(dp(8), 1));
        dRow.addView(delDictBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(40)));
        dictBox.addView(dRow);
        extrasCard.addView(dictBox);

        addDivider(extrasCard);
        addMenuRow(
                extrasCard,
                "Язык клавиатуры по приложениям",
                "Автопереключение раскладки для выбранных приложений",
                () -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(getPackageName(), "dev.electroundead.gboardvoice.applanguage.AppLanguageActivity");
                        startActivity(i);
                    } catch (Throwable t) {
                        Toast.makeText(this, "Патч «Per-app keyboard language» не применён", Toast.LENGTH_SHORT).show();
                    }
                });
        root.addView(extrasCard);

        // === SECTION 5: РЕЗЕРВНАЯ КОПИЯ ===
        root.addView(makeGroupLabel("Резервная копия"));
        LinearLayout backupCard = makeGroupCard();
        addMenuRow(
                backupCard,
                "Экспорт настроек (JSON)",
                "Сохранить конфигурацию голоса и ключей в файл",
                () -> {
                    Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("application/json");
                    i.putExtra(Intent.EXTRA_TITLE, "gboard-voice-backup.json");
                    startActivityForResult(i, REQ_EXPORT_JSON);
                });
        addDivider(backupCard);
        addMenuRow(
                backupCard,
                "Импорт настроек (JSON)",
                "Восстановить сохранённую конфигурацию",
                () -> {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("*/*");
                    startActivityForResult(i, REQ_IMPORT_JSON);
                });
        root.addView(backupCard);

        setContentView(outer);
        refreshProviderLabel();
        refreshVariantLabel();
        refreshHistorySummary();
        refreshCloudSummary();
        refreshModelStatus();
        refreshDictStatus();
    }

    private void showProviderDialog() {
        String current = VoiceSettings.getProvider(this);
        String[] labels = new String[PROVIDERS.length];
        int checked = 0;
        for (int i = 0; i < PROVIDERS.length; i++) {
            labels[i] = PROVIDERS[i][1];
            if (PROVIDERS[i][0].equals(current)) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle("Активный движок")
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    VoiceSettings.setProvider(this, PROVIDERS[which][0]);
                    refreshProviderLabel();
                    d.dismiss();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showVariantDialog() {
        String[] labels = {
                "GigaAM-Dev Q8_0 (рекомендуемая, 255 МБ)",
                "GigaAM-Dev 10K Q8_0 (больше IT-терминов)"
        };
        int checked = VoiceSettings.VARIANT_10K.equals(VoiceSettings.getModelVariant(this)) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle("Вариант модели GigaAM-Dev")
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    VoiceSettings.setModelVariant(this, which == 1 ? VoiceSettings.VARIANT_10K : VoiceSettings.VARIANT_DEFAULT);
                    TranscribeNative.unload();
                    refreshVariantLabel();
                    refreshModelStatus();
                    d.dismiss();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showCloudKeysDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(4));

        EditText elKey = makeDialogSecretInput("ElevenLabs API Key", VoiceSettings.getElevenLabsKey(this));
        EditText dgKey = makeDialogSecretInput("Deepgram API Key", VoiceSettings.getDeepgramKey(this));
        EditText gqKey = makeDialogSecretInput("Groq API Key", VoiceSettings.getGroqKey(this));

        box.addView(makeDialogLabel("ElevenLabs (Scribe v2)"));
        box.addView(elKey);
        box.addView(makeDialogLabel("Deepgram (Nova-3)"));
        box.addView(dgKey);
        box.addView(makeDialogLabel("Groq (Whisper Large v3 Turbo)"));
        box.addView(gqKey);

        new AlertDialog.Builder(this)
                .setTitle("Облачные API-ключи")
                .setView(box)
                .setPositiveButton("Сохранить", (d, w) -> {
                    VoiceSettings.setElevenLabsKey(this, elKey.getText().toString().trim());
                    VoiceSettings.setDeepgramKey(this, dgKey.getText().toString().trim());
                    VoiceSettings.setGroqKey(this, gqKey.getText().toString().trim());
                    refreshCloudSummary();
                    Toast.makeText(this, "Ключи сохранены", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void refreshProviderLabel() {
        if (providerValueView == null) return;
        String current = VoiceSettings.getProvider(this);
        for (String[] p : PROVIDERS) {
            if (p[0].equals(current)) {
                providerValueView.setText(p[1]);
                return;
            }
        }
        providerValueView.setText(current);
    }

    private void refreshVariantLabel() {
        if (variantValueView == null) return;
        boolean is10k = VoiceSettings.VARIANT_10K.equals(VoiceSettings.getModelVariant(this));
        variantValueView.setText(is10k ? "GigaAM-Dev 10K Q8_0" : "GigaAM-Dev Q8_0 (рекомендуемая)");
    }

    private void refreshHistorySummary() {
        if (historySummaryView == null) return;
        int count = VoiceSettings.getHistory(this).size();
        historySummaryView.setText(count == 0
                ? "Пока пусто — нажмите, чтобы посмотреть"
                : ("Сохранено фраз: " + count + " (нажмите, чтобы скопировать)"));
    }

    private void showHistoryDialog() {
        List<VoiceSettings.HistoryEntry> items = VoiceSettings.getHistory(this);
        if (items.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("История диктовок")
                    .setMessage("Здесь будут сохраняться последние надиктованные фразы (до 100 шт.), чтобы любую можно было скопировать повторно.")
                    .setPositiveButton("ОК", null)
                    .show();
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd.MM HH:mm", Locale.getDefault());
        CharSequence[] labels = new CharSequence[items.size()];
        for (int i = 0; i < items.size(); i++) {
            VoiceSettings.HistoryEntry entry = items.get(i);
            String prefix = entry.timestamp > 0 ? ("[" + fmt.format(new Date(entry.timestamp)) + "] ") : "";
            labels[i] = prefix + entry.text;
        }
        new AlertDialog.Builder(this)
                .setTitle("История диктовок (" + items.size() + ")")
                .setItems(labels, (d, which) -> {
                    VoiceSettings.HistoryEntry chosen = items.get(which);
                    try {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("GigaAM", chosen.text));
                            Toast.makeText(this, "Скопировано в буфер", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable t) {
                        Toast.makeText(this, "Ошибка копирования: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton("Очистить", (d, w) -> {
                    VoiceSettings.clearHistory(this);
                    refreshHistorySummary();
                    Toast.makeText(this, "История очищена", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Закрыть", null)
                .show();
    }

    private void refreshCloudSummary() {
        if (cloudSummaryView == null) return;
        int count = 0;
        if (!VoiceSettings.getElevenLabsKey(this).isEmpty()) count++;
        if (!VoiceSettings.getDeepgramKey(this).isEmpty()) count++;
        if (!VoiceSettings.getGroqKey(this).isEmpty()) count++;
        cloudSummaryView.setText(count == 0 ? "Ключи не заданы" : ("Настроено ключей: " + count + " из 3"));
    }

    private void onDownloadClicked() {
        if (isDownloading) {
            downloadCancelled.set(true);
            return;
        }
        if (VoiceModelManager.resolveActiveModelFile(this) != null) {
            refreshModelStatus();
            return;
        }
        isDownloading = true;
        downloadCancelled.set(false);
        downloadBtn.setEnabled(true);
        downloadBtn.setAlpha(1.0f);
        downloadBtn.setText("Отменить");
        if (delBtn != null) {
            delBtn.setEnabled(false);
            delBtn.setAlpha(0.45f);
        }
        downloadProgress.setVisibility(View.VISIBLE);
        downloadProgress.setIndeterminate(true);
        String variant = VoiceSettings.getModelVariant(this);
        new Thread(() -> {
            try {
                File f = VoiceModelManager.downloadModel(this, variant, downloadCancelled, (done, total) ->
                        runOnUiThread(() -> {
                            if (total > 0) {
                                downloadProgress.setIndeterminate(false);
                                downloadProgress.setProgress((int) ((done * 100L) / total));
                                modelStatusView.setText(String.format("Загрузка: %.1f / %.1f МБ",
                                        done / (1024f * 1024f), total / (1024f * 1024f)));
                            }
                        }));
                runOnUiThread(() -> Toast.makeText(this, "Готово: " + f.getName(), Toast.LENGTH_SHORT).show());
            } catch (Throwable t) {
                runOnUiThread(() -> Toast.makeText(this, "Ошибка: " + t.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                isDownloading = false;
                runOnUiThread(() -> {
                    downloadBtn.setText("Скачать модель");
                    downloadProgress.setVisibility(View.GONE);
                    refreshModelStatus();
                });
            }
        }, "gboard-voice-dl").start();
    }

    private void refreshModelStatus() {
        if (modelStatusView == null) return;
        if (isDownloading) {
            if (downloadBtn != null) {
                downloadBtn.setEnabled(true);
                downloadBtn.setAlpha(1.0f);
                downloadBtn.setText("Отменить");
            }
            if (delBtn != null) {
                delBtn.setEnabled(false);
                delBtn.setAlpha(0.45f);
            }
            return;
        }
        File active = VoiceModelManager.resolveActiveModelFile(this);
        if (active != null) {
            float mb = active.length() / (1024f * 1024f);
            modelStatusView.setText(String.format("Установлена: %s (%.0f МБ)\n%s",
                    active.getName(), mb, active.getParent()));
            modelStatusView.setTextColor(colorOk);
            if (downloadBtn != null) {
                downloadBtn.setEnabled(false);
                downloadBtn.setAlpha(0.5f);
                downloadBtn.setText("Модель скачана");
            }
            if (delBtn != null) {
                delBtn.setEnabled(true);
                delBtn.setAlpha(1.0f);
            }
        } else {
            String dir = VoiceModelManager.resolveTargetDir(this).getAbsolutePath();
            modelStatusView.setText("Не скачана • папка: " + dir);
            modelStatusView.setTextColor(colorWarn);
            if (downloadBtn != null) {
                downloadBtn.setEnabled(true);
                downloadBtn.setAlpha(1.0f);
                downloadBtn.setText("Скачать модель");
            }
            if (delBtn != null) {
                delBtn.setEnabled(false);
                delBtn.setAlpha(0.45f);
            }
        }
    }

    private void requestAllFilesAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } catch (Throwable t) {
                startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (requestCode == REQ_EXPORT_JSON) {
                String json = VoiceSettingsBackup.exportJson(this);
                try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                    os.write(json.getBytes(StandardCharsets.UTF_8));
                }
                Toast.makeText(this, "Настройки экспортированы", Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQ_IMPORT_JSON) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                try (InputStream is = getContentResolver().openInputStream(uri)) {
                    byte[] buf = new byte[4096];
                    int r;
                    while ((r = is.read(buf)) > 0) bos.write(buf, 0, r);
                }
                VoiceSettingsBackup.importJson(this, new String(bos.toByteArray(), StandardCharsets.UTF_8));
                Toast.makeText(this, "Настройки импортированы", Toast.LENGTH_SHORT).show();
                recreate();
            } else if (requestCode == REQ_IMPORT_YDIC) {
                File target = dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.getPrivateDictFile(this);
                File parent = target.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                try (InputStream is = getContentResolver().openInputStream(uri);
                     java.io.FileOutputStream fos = new java.io.FileOutputStream(target)) {
                    byte[] buf = new byte[32768];
                    int r;
                    while ((r = is.read(buf)) > 0) fos.write(buf, 0, r);
                }
                dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setCustomFilePath(this, target.getAbsolutePath());
                refreshDictStatus();
                Toast.makeText(this, "Словарь загружен (" + (target.length() / (1024 * 1024)) + " МБ)", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable t) {
            Toast.makeText(this, "Ошибка: " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void refreshDictStatus() {
        if (dictStatusView == null) return;
        File active = dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.resolveActiveDictFile(this);
        if (active != null && active.isFile()) {
            dictStatusView.setText(String.format("Файл: %s (%.1f МБ)",
                    active.getName(), active.length() / (1024f * 1024f)));
            dictStatusView.setTextColor(colorOk);
        } else if (dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isDownloadSuppressed(this)) {
            dictStatusView.setText("Словарь удалён. Чтобы вернуть, выберите файл .ydic кнопкой ниже.");
            dictStatusView.setTextColor(colorWarn);
        } else {
            dictStatusView.setText("Файл .ydic не найден (выберите файл или положите в /sdcard/Download/)");
            dictStatusView.setTextColor(colorWarn);
        }
    }

    // === Samsung Patches / One UI styled UI builders ===

    private TextView makeGroupLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(colorAccent);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(12), dp(16), dp(12), dp(6));
        return tv;
    }

    private LinearLayout makeGroupCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorCard);
        bg.setCornerRadius(dp(20));
        card.setBackground(bg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            card.setClipToOutline(true);
        }
        return card;
    }

    private void addDivider(LinearLayout card) {
        View div = new View(this);
        div.setBackgroundColor(colorDivider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = dp(16);
        lp.rightMargin = dp(16);
        card.addView(div, lp);
    }

    private TextView addMenuRow(LinearLayout card, String title, String subtitle, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        row.setBackground(makeRippleBg(Color.TRANSPARENT, 0));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> onClick.run());

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(colorTextPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        textCol.addView(t);

        TextView sub = new TextView(this);
        sub.setText(subtitle);
        sub.setTextColor(colorTextSecondary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setPadding(0, dp(2), 0, 0);
        textCol.addView(sub);

        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(this);
        chevron.setText("\u203A");
        chevron.setTextColor(colorTextSecondary);
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setPadding(dp(10), 0, 0, 0);
        row.addView(chevron);

        card.addView(row);
        return sub;
    }

    private interface BoolCallback {
        void onChanged(boolean checked);
    }

    private void addSwitchRow(LinearLayout card, String title, String subtitle, boolean checked, BoolCallback cb) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(13), dp(16), dp(13));
        row.setBackground(makeRippleBg(Color.TRANSPARENT, 0));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(colorTextPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        textCol.addView(t);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(colorTextSecondary);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            sub.setPadding(0, dp(2), 0, 0);
            textCol.addView(sub);
        }

        Switch sw = new Switch(this);
        sw.setChecked(checked);
        styleSwitch(sw);
        sw.setOnCheckedChangeListener((b, isChecked) -> cb.onChanged(isChecked));

        row.setOnClickListener(v -> sw.toggle());

        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        swLp.leftMargin = dp(12);
        row.addView(sw, swLp);

        card.addView(row);
    }

    private void styleSwitch(Switch sw) {
        GradientDrawable trackOn = new GradientDrawable();
        trackOn.setShape(GradientDrawable.RECTANGLE);
        trackOn.setCornerRadius(dp(14));
        trackOn.setColor(colorAccent);
        trackOn.setSize(dp(46), dp(26));

        GradientDrawable trackOff = new GradientDrawable();
        trackOff.setShape(GradientDrawable.RECTANGLE);
        trackOff.setCornerRadius(dp(14));
        trackOff.setColor(isDark ? Color.parseColor("#3B404C") : Color.parseColor("#CBD2DC"));
        trackOff.setSize(dp(46), dp(26));

        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, trackOn);
        track.addState(new int[]{}, trackOff);

        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(Color.WHITE);
        thumb.setSize(dp(22), dp(22));
        thumb.setStroke(dp(2), Color.TRANSPARENT);

        sw.setTrackDrawable(track);
        sw.setThumbDrawable(thumb);
        sw.setShowText(false);
    }

    private Button makePillButton(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(primary ? Color.WHITE : colorTextPrimary);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(makeRippleBg(primary ? colorAccent : colorBtnSecondary, dp(20)));
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            b.setStateListAnimator(null);
        }
        return b;
    }

    private android.graphics.drawable.Drawable makeRippleBg(int fillColor, int radiusPx) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(fillColor);
        content.setCornerRadius(radiusPx);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadius(radiusPx);
            return new RippleDrawable(ColorStateList.valueOf(colorRipple),
                    fillColor == Color.TRANSPARENT ? null : content, mask);
        }
        return content;
    }

    private TextView makeDialogLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setPadding(0, dp(10), 0, dp(2));
        return tv;
    }

    private EditText makeDialogSecretInput(String hint, String value) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setText(value);
        et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        return et;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }
}
