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
import android.graphics.drawable.ColorDrawable;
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
    private int colorCardElevated;
    private int colorBtnPrimaryBg;
    private int colorBtnDangerBg;

    private TextView providerValueView;
    private TextView variantValueView;
    private TextView modeValueView;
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
        if (getIntent() != null && getIntent().getBooleanExtra("quick_menu", false)) {
            showQuickMenuDialog();
            return;
        }
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProviderLabel();
        refreshVariantLabel();
        refreshModeLabel();
        refreshHistorySummary();
        refreshCloudSummary();
        refreshModelStatus();
        refreshDictStatus();
    }

    private void initPalette() {
        int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        isDark = (night == Configuration.UI_MODE_NIGHT_YES);
        if (isDark) {
            colorBg = 0xFF0B0E14;
            colorCard = 0xFF161B24;
            colorCardElevated = 0xFF1E2532;
            colorDivider = 0xFF232B38;
            colorTextPrimary = 0xFFEDF1F7;
            colorTextSecondary = 0xFF8592A6;
            colorAccent = 0xFF7AB2FF;
            colorOk = 0xFF34D399;
            colorWarn = 0xFFF28B82;
            colorRipple = 0x26FFFFFF;
            colorBtnSecondary = 0xFF232A36;
            colorBtnPrimaryBg = 0xFF1F3354;
            colorBtnDangerBg = 0xFF3A1F26;
        } else {
            colorBg = 0xFFF2F4F8;
            colorCard = 0xFFFFFFFF;
            colorCardElevated = 0xFFF5F7FB;
            colorDivider = 0xFFE6EAF0;
            colorTextPrimary = 0xFF141820;
            colorTextSecondary = 0xFF4B5565;
            colorAccent = 0xFF0A66FF;
            colorOk = 0xFF047857;
            colorWarn = 0xFFD93025;
            colorRipple = 0x1A000000;
            colorBtnSecondary = 0xFFE8ECEF;
            colorBtnPrimaryBg = 0xFFDCE8FF;
            colorBtnDangerBg = 0xFFFCE8E6;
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
        subtitle.setText("Офлайн-голос, облака, словарь YDIC и буфер обмена");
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
        modeValueView = addMenuRow(voiceCard, "Режим диктовки", "", this::showDictationModeDialog);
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
        addDivider(cloudCard);
        addMenuRow(
                cloudCard,
                "\u041f\u0440\u043e\u0432\u0435\u0440\u0438\u0442\u044c \u0441\u043e\u0435\u0434\u0438\u043d\u0435\u043d\u0438\u0435 (\u043f\u0438\u043d\u0433)",
                "\u0422\u0435\u0441\u0442 \u043a\u043b\u044e\u0447\u0435\u0439 ElevenLabs, Deepgram \u0438 Groq",
                this::testCloudConnections);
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
        refreshModeLabel();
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
        showMorpheChoiceDialog("Активный движок", null, labels, checked, which -> {
            VoiceSettings.setProvider(this, PROVIDERS[which][0]);
            refreshProviderLabel();
        });
    }

    private void showVariantDialog() {
        String[] labels = {
                "GigaAM-Dev Q8_0 (рекомендуемая, 255 МБ)",
                "GigaAM-Dev 10K Q8_0 (больше IT-терминов)"
        };
        int checked = VoiceSettings.VARIANT_10K.equals(VoiceSettings.getModelVariant(this)) ? 1 : 0;
        showMorpheChoiceDialog("Вариант модели GigaAM-Dev", null, labels, checked, which -> {
            VoiceSettings.setModelVariant(this, which == 1 ? VoiceSettings.VARIANT_10K : VoiceSettings.VARIANT_DEFAULT);
            TranscribeNative.unload();
            refreshVariantLabel();
            refreshModelStatus();
        });
    }

    private void showCloudKeysDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        EditText elKey = makeDialogSecretInput("ElevenLabs API Key", VoiceSettings.getElevenLabsKey(this));
        EditText dgKey = makeDialogSecretInput("Deepgram API Key", VoiceSettings.getDeepgramKey(this));
        EditText gqKey = makeDialogSecretInput("Groq API Key", VoiceSettings.getGroqKey(this));

        box.addView(makeDialogLabel("ElevenLabs (Scribe v2)"));
        box.addView(elKey);
        box.addView(makeDialogLabel("Deepgram (Nova-3)"));
        box.addView(dgKey);
        box.addView(makeDialogLabel("Groq (Whisper Large v3 Turbo)"));
        box.addView(gqKey);

        LinearLayout actions = makeDialogActionsRow();
        Button cancelBtn = makeStyledPill("Отмена", colorBtnSecondary, colorTextPrimary);
        Button saveBtn = makeStyledPill("Сохранить", colorBtnPrimaryBg, colorAccent);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.leftMargin = dp(8);
        actions.addView(cancelBtn);
        actions.addView(saveBtn, slp);

        AlertDialog dialog = createMorpheDialog("Облачные API-ключи", null, box, actions, true);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        saveBtn.setOnClickListener(v -> {
            VoiceSettings.setElevenLabsKey(this, elKey.getText().toString().trim());
            VoiceSettings.setDeepgramKey(this, dgKey.getText().toString().trim());
            VoiceSettings.setGroqKey(this, gqKey.getText().toString().trim());
            refreshCloudSummary();
            Toast.makeText(this, "Ключи сохранены", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        dialog.show();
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

    private void showDictationModeDialog() {
        boolean stream = VoiceSettings.isStreamMode(this);
        String subtitle = "В стриминге текст обновляется во время речи прямо в окне диктовки и вставляется по «Готово».";
        String[] labels = {
                "Модалка (рекомендуется)",
                "Стриминг (экспериментально)"
        };
        showMorpheChoiceDialog("Режим диктовки", subtitle, labels, stream ? 1 : 0, which -> {
            VoiceSettings.setDictationMode(this, which == 1 ? VoiceSettings.DICTATION_MODE_STREAM : VoiceSettings.DICTATION_MODE_MODAL);
            refreshModeLabel();
        });
    }

    private void refreshModeLabel() {
        if (modeValueView == null) return;
        boolean stream = VoiceSettings.isStreamMode(this);
        modeValueView.setText(stream
                ? "Стриминг (экспериментально) • текст в окне во время речи"
                : "Модалка (рекомендуется) • вставка по «Готово»");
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
            showMorpheMessageDialog(
                    "История диктовок",
                    "Здесь будут сохраняться последние надиктованные фразы (до 100 шт.), чтобы любую можно было скопировать повторно.",
                    "ОК", true);
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd.MM HH:mm", Locale.getDefault());
        ScrollView scroll = new ScrollView(this);
        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listBox);

        final AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < items.size(); i++) {
            VoiceSettings.HistoryEntry entry = items.get(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(11), dp(14), dp(11));
            card.setBackground(makeRippleBg(colorCardElevated, dp(16)));

            if (entry.timestamp > 0) {
                TextView timeTv = new TextView(this);
                timeTv.setText(fmt.format(new Date(entry.timestamp)));
                timeTv.setTextColor(colorAccent);
                timeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                timeTv.setTypeface(Typeface.DEFAULT_BOLD);
                card.addView(timeTv);
            }

            TextView phraseTv = new TextView(this);
            phraseTv.setText(entry.text);
            phraseTv.setTextColor(colorTextPrimary);
            phraseTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            phraseTv.setPadding(0, entry.timestamp > 0 ? dp(3) : 0, 0, 0);
            card.addView(phraseTv);

            card.setOnClickListener(v -> {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("GigaAM", entry.text));
                        Toast.makeText(this, "Скопировано в буфер", Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable t) {
                    Toast.makeText(this, "Ошибка копирования: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
                if (holder[0] != null) holder[0].dismiss();
            });

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) clp.topMargin = dp(8);
            listBox.addView(card, clp);
        }

        // Cap scroll height to ~55% of screen height
        int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.52f);
        LinearLayout scrollWrap = new LinearLayout(this);
        scrollWrap.setOrientation(LinearLayout.VERTICAL);
        scrollWrap.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.min(maxH, dp(items.size() * 78))));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        Button clearBtn = makeStyledPill("Очистить", colorBtnDangerBg, colorWarn);
        View spacer = new View(this);
        Button closeBtn = makeStyledPill("Закрыть", colorBtnPrimaryBg, colorAccent);

        actions.addView(clearBtn);
        actions.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        actions.addView(closeBtn);

        AlertDialog dialog = createMorpheDialog(
                "История диктовок",
                String.valueOf(items.size()),
                scrollWrap,
                actions,
                true);
        holder[0] = dialog;
        clearBtn.setOnClickListener(v -> {
            VoiceSettings.clearHistory(this);
            refreshHistorySummary();
            Toast.makeText(this, "История очищена", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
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
        bg.setCornerRadius(dp(24));
        bg.setStroke(dp(1), colorDivider);
        card.setBackground(bg);
        card.setClipToOutline(true);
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
        return makeStyledPill(text,
                primary ? colorBtnPrimaryBg : colorBtnSecondary,
                primary ? colorAccent : colorTextPrimary);
    }

    private Button makeStyledPill(String text, int bgColor, int textColor) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(textColor);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(makeRippleBg(bgColor, dp(20)));
        b.setGravity(Gravity.CENTER);
        b.setMinimumHeight(dp(40));
        b.setMinHeight(dp(40));
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            b.setStateListAnimator(null);
        }
        return b;
    }

    private AlertDialog createMorpheDialog(String title, String badge, View content, LinearLayout actionsRow, boolean cancelable) {
        LinearLayout frame = new LinearLayout(this);
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setPadding(dp(20), dp(20), dp(20), dp(18));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorCard);
        bg.setCornerRadius(dp(26));
        bg.setStroke(dp(1), colorDivider);
        frame.setBackground(bg);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(14));

        TextView titleTv = new TextView(this);
        titleTv.setText(title);
        titleTv.setTextColor(colorTextPrimary);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(titleTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        if (badge != null && !badge.isEmpty()) {
            TextView badgeTv = new TextView(this);
            badgeTv.setText(badge);
            badgeTv.setTextColor(colorAccent);
            badgeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            badgeTv.setTypeface(Typeface.DEFAULT_BOLD);
            badgeTv.setPadding(dp(10), dp(4), dp(10), dp(4));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(colorBtnPrimaryBg);
            badgeBg.setCornerRadius(dp(12));
            badgeTv.setBackground(badgeBg);
            header.addView(badgeTv);
        }
        frame.addView(header);

        if (content != null) {
            frame.addView(content, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }

        if (actionsRow != null) {
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            alp.topMargin = dp(16);
            frame.addView(actionsRow, alp);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(frame)
                .setCancelable(cancelable)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return dialog;
    }

    private LinearLayout makeDialogActionsRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        return row;
    }

    private void showMorpheChoiceDialog(String title, String subtitle, String[] labels, int checkedIndex, java.util.function.IntConsumer onPick) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(colorTextSecondary);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            sub.setPadding(0, 0, 0, dp(12));
            content.addView(sub);
        }

        final AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            boolean selected = (i == checkedIndex);
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(14), dp(13), dp(14), dp(13));
            item.setBackground(makeRippleBg(selected ? colorBtnPrimaryBg : colorCardElevated, dp(16)));

            TextView tv = new TextView(this);
            tv.setText(labels[i]);
            tv.setTextColor(selected ? colorAccent : colorTextPrimary);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tv.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            item.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            if (selected) {
                TextView check = new TextView(this);
                check.setText("✓");
                check.setTextColor(colorAccent);
                check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                check.setPadding(dp(8), 0, 0, 0);
                item.addView(check);
            }

            item.setOnClickListener(v -> {
                onPick.accept(idx);
                if (holder[0] != null) holder[0].dismiss();
            });
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) ilp.topMargin = dp(8);
            content.addView(item, ilp);
        }

        LinearLayout actions = makeDialogActionsRow();
        Button cancelBtn = makeStyledPill("Отмена", colorBtnSecondary, colorTextPrimary);
        actions.addView(cancelBtn);

        AlertDialog dialog = createMorpheDialog(title, null, content, actions, true);
        holder[0] = dialog;
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private AlertDialog showMorpheMessageDialog(String title, String message, String positiveLabel, boolean cancelable) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(colorTextSecondary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setLineSpacing(dp(3), 1.0f);

        LinearLayout actions = null;
        Button okBtn = null;
        if (positiveLabel != null) {
            actions = makeDialogActionsRow();
            okBtn = makeStyledPill(positiveLabel, colorBtnPrimaryBg, colorAccent);
            actions.addView(okBtn);
        }
        AlertDialog dialog = createMorpheDialog(title, null, tv, actions, cancelable);
        if (okBtn != null) {
            okBtn.setOnClickListener(v -> dialog.dismiss());
        }
        dialog.show();
        return dialog;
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
        et.setTextColor(colorTextPrimary);
        et.setHintTextColor(colorTextSecondary);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorCardElevated);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), colorDivider);
        et.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        et.setLayoutParams(lp);
        return et;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    private void showQuickMenuDialog() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(18);
        root.setPadding(pad, dp(12), pad, dp(8));

        TextView modeHeader = new TextView(this);
        modeHeader.setText("\u0420\u0435\u0436\u0438\u043c \u0434\u0438\u043a\u0442\u043e\u0432\u043a\u0438");
        modeHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        modeHeader.setTypeface(null, Typeface.BOLD);
        modeHeader.setTextColor(colorTextSecondary);
        root.addView(modeHeader);

        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mrp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mrp.topMargin = dp(8);
        mrp.bottomMargin = dp(14);
        modeRow.setLayoutParams(mrp);

        Button btnModal = new Button(this);
        Button btnStream = new Button(this);
        btnModal.setText("\u041e\u0431\u044b\u0447\u043d\u0430\u044f");
        btnStream.setText("\u0421\u0442\u0440\u0438\u043c\u0438\u043d\u0433");
        btnModal.setAllCaps(false);
        btnStream.setAllCaps(false);
        LinearLayout.LayoutParams bp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bp1.rightMargin = dp(6);
        btnModal.setLayoutParams(bp1);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bp2.leftMargin = dp(6);
        btnStream.setLayoutParams(bp2);

        Runnable styleModes = () -> {
            boolean stream = VoiceSettings.isStreamMode(this);
            GradientDrawable activeBg = new GradientDrawable();
            activeBg.setColor(colorAccent);
            activeBg.setCornerRadius(dp(10));
            GradientDrawable idleBg = new GradientDrawable();
            idleBg.setColor(colorBtnSecondary);
            idleBg.setCornerRadius(dp(10));
            btnStream.setBackground(stream ? activeBg : idleBg);
            btnStream.setTextColor(stream ? Color.WHITE : colorTextPrimary);
            GradientDrawable activeBg2 = new GradientDrawable();
            activeBg2.setColor(colorAccent);
            activeBg2.setCornerRadius(dp(10));
            GradientDrawable idleBg2 = new GradientDrawable();
            idleBg2.setColor(colorBtnSecondary);
            idleBg2.setCornerRadius(dp(10));
            btnModal.setBackground(!stream ? activeBg2 : idleBg2);
            btnModal.setTextColor(!stream ? Color.WHITE : colorTextPrimary);
        };
        styleModes.run();
        btnModal.setOnClickListener(v -> {
            VoiceSettings.setDictationMode(this, VoiceSettings.DICTATION_MODE_MODAL);
            styleModes.run();
            Toast.makeText(this, "\u0420\u0435\u0436\u0438\u043c: \u043e\u0431\u044b\u0447\u043d\u0430\u044f \u0434\u0438\u043a\u0442\u043e\u0432\u043a\u0430", Toast.LENGTH_SHORT).show();
        });
        btnStream.setOnClickListener(v -> {
            VoiceSettings.setDictationMode(this, VoiceSettings.DICTATION_MODE_STREAM);
            styleModes.run();
            Toast.makeText(this, "\u0420\u0435\u0436\u0438\u043c: \u0441\u0442\u0440\u0438\u043c\u0438\u043d\u0433", Toast.LENGTH_SHORT).show();
        });
        modeRow.addView(btnModal);
        modeRow.addView(btnStream);
        root.addView(modeRow);

        TextView provHeader = new TextView(this);
        provHeader.setText("\u041f\u0440\u043e\u0432\u0430\u0439\u0434\u0435\u0440 \u0434\u0438\u043a\u0442\u043e\u0432\u043a\u0438");
        provHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        provHeader.setTypeface(null, Typeface.BOLD);
        provHeader.setTextColor(colorTextSecondary);
        root.addView(provHeader);

        final String[] provIds = {
                VoiceSettings.PROVIDER_GIGAAM_DEV,
                VoiceSettings.PROVIDER_ELEVENLABS,
                VoiceSettings.PROVIDER_DEEPGRAM,
                VoiceSettings.PROVIDER_GROQ,
                VoiceSettings.PROVIDER_STOCK
        };
        final String[] provNames = {
                "GigaAM-Dev (\u043e\u0444\u043b\u0430\u0439\u043d)",
                "ElevenLabs",
                "Deepgram",
                "Groq Whisper",
                "\u0421\u0442\u043e\u043a\u043e\u0432\u044b\u0439 Google"
        };
        final TextView[] provViews = new TextView[provIds.length];
        Runnable styleProviders = () -> {
            String cur = VoiceSettings.getProvider(this);
            for (int i = 0; i < provIds.length; i++) {
                boolean sel = provIds[i].equals(cur);
                provViews[i].setText((sel ? "\u2713  " : "    ") + provNames[i]);
                provViews[i].setTextColor(sel ? colorAccent : colorTextPrimary);
                provViews[i].setTypeface(null, sel ? Typeface.BOLD : Typeface.NORMAL);
            }
        };
        for (int i = 0; i < provIds.length; i++) {
            final int idx = i;
            TextView tv = new TextView(this);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            tv.setPadding(dp(8), dp(10), dp(8), dp(10));
            tv.setOnClickListener(v -> {
                VoiceSettings.setProvider(this, provIds[idx]);
                styleProviders.run();
                Toast.makeText(this, "\u041f\u0440\u043e\u0432\u0430\u0439\u0434\u0435\u0440: " + provNames[idx], Toast.LENGTH_SHORT).show();
            });
            provViews[i] = tv;
            root.addView(tv);
        }
        styleProviders.run();

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        Button allBtn = makeStyledPill("\u0412\u0441\u0435 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438", colorBtnSecondary, colorTextPrimary);
        View spacer = new View(this);
        Button doneBtn = makeStyledPill("\u0413\u043e\u0442\u043e\u0432\u043e", colorBtnPrimaryBg, colorAccent);
        actions.addView(allBtn);
        actions.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        actions.addView(doneBtn);

        AlertDialog dialog = createMorpheDialog("Gboard ASR", null, root, actions, true);
        dialog.setOnCancelListener(d -> finish());
        allBtn.setOnClickListener(v -> {
            dialog.dismiss();
            Intent full = new Intent(this, VoiceSettingsActivity.class);
            startActivity(full);
            finish();
        });
        doneBtn.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });
        dialog.show();
    }

    private void testCloudConnections() {
        final String elKey = VoiceSettings.getElevenLabsKey(this);
        final String dgKey = VoiceSettings.getDeepgramKey(this);
        final String gqKey = VoiceSettings.getGroqKey(this);
        if (elKey.isEmpty() && dgKey.isEmpty() && gqKey.isEmpty()) {
            Toast.makeText(this, "\u0421\u043d\u0430\u0447\u0430\u043b\u0430 \u0443\u043a\u0430\u0436\u0438\u0442\u0435 \u0445\u043e\u0442\u044f \u0431\u044b \u043e\u0434\u0438\u043d API-\u043a\u043b\u044e\u0447", Toast.LENGTH_SHORT).show();
            return;
        }
        AlertDialog progress = showMorpheMessageDialog(
                "\u041f\u0440\u043e\u0432\u0435\u0440\u043a\u0430 \u0441\u043e\u0435\u0434\u0438\u043d\u0435\u043d\u0438\u044f...",
                "\u041e\u0442\u043f\u0440\u0430\u0432\u043b\u044f\u0435\u043c \u0442\u0435\u0441\u0442\u043e\u0432\u044b\u0439 \u0437\u0430\u043f\u0440\u043e\u0441 \u043a \u043e\u0431\u043b\u0430\u0447\u043d\u044b\u043c \u043f\u0440\u043e\u0432\u0430\u0439\u0434\u0435\u0440\u0430\u043c...",
                null, false);
        new Thread(() -> {
            float[] pcm = new float[8000];
            for (int i = 0; i < pcm.length; i++) {
                pcm[i] = (float) (0.02 * Math.sin(2.0 * Math.PI * 440.0 * i / 16000.0));
            }
            String lang = VoiceSettings.getLanguage(this);
            StringBuilder sb = new StringBuilder();
            if (elKey.isEmpty()) {
                sb.append("\u2014 ElevenLabs: \u043a\u043b\u044e\u0447 \u043d\u0435 \u0437\u0430\u0434\u0430\u043d\n");
            } else {
                long t0 = System.currentTimeMillis();
                try {
                    CloudAsrClient.transcribeElevenLabs(elKey, pcm, lang);
                    sb.append("\u2713 ElevenLabs: OK (").append(System.currentTimeMillis() - t0).append(" \u043c\u0441)\n");
                } catch (Throwable e) {
                    sb.append("\u2717 ElevenLabs: ").append(e.getMessage()).append("\n");
                }
            }
            if (dgKey.isEmpty()) {
                sb.append("\u2014 Deepgram: \u043a\u043b\u044e\u0447 \u043d\u0435 \u0437\u0430\u0434\u0430\u043d\n");
            } else {
                long t0 = System.currentTimeMillis();
                try {
                    CloudAsrClient.transcribeDeepgram(dgKey, pcm, lang);
                    sb.append("\u2713 Deepgram: OK (").append(System.currentTimeMillis() - t0).append(" \u043c\u0441)\n");
                } catch (Throwable e) {
                    sb.append("\u2717 Deepgram: ").append(e.getMessage()).append("\n");
                }
            }
            if (gqKey.isEmpty()) {
                sb.append("\u2014 Groq Whisper: \u043a\u043b\u044e\u0447 \u043d\u0435 \u0437\u0430\u0434\u0430\u043d\n");
            } else {
                long t0 = System.currentTimeMillis();
                try {
                    CloudAsrClient.transcribeGroq(gqKey, pcm, lang);
                    sb.append("\u2713 Groq Whisper: OK (").append(System.currentTimeMillis() - t0).append(" \u043c\u0441)\n");
                } catch (Throwable e) {
                    sb.append("\u2717 Groq Whisper: ").append(e.getMessage()).append("\n");
                }
            }
            String result = sb.toString().trim();
            runOnUiThread(() -> {
                try { progress.dismiss(); } catch (Throwable ignored) {}
                showMorpheMessageDialog("\u0420\u0435\u0437\u0443\u043b\u044c\u0442\u0430\u0442 \u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0438", result, "OK", true);
            });
        }, "cloud-asr-ping").start();
    }
}