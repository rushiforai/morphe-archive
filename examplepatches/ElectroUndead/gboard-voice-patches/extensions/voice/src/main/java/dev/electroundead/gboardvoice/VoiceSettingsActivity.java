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
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class VoiceSettingsActivity extends Activity {
    private static final int REQ_EXPORT_JSON = 201;
    private static final int REQ_IMPORT_JSON = 202;
    private static final int REQ_IMPORT_YDIC = 203;

    private static final String AUTHOR_NAME = "ElectroUndead";
    private static final String URL_GITHUB_PROFILE = "https://github.com/ElectroUndead";
    private static final String URL_GITHUB_REPO = "https://github.com/ElectroUndead/Gboard-ASR-Standalone";
    private static final String URL_MORPHE_SOURCE =
            "https://github.com/ElectroUndead/Gboard-ASR-Standalone";
    private static final String URL_YANDEX_DISK = "https://yadi.sk/d/F2cf7L8TA9C_Pg";
    private static final String URL_BOOSTY = "https://boosty.to/electroundead";
    private static final String URL_4PDA_PROFILE = "https://4pda.to/forum/index.php?showuser=1951052";
    private static final String WALLET_USDT_TON = "UQDvOdTPAoCqlkgJ_7uvL2NOTT27IyiGstilNO92L3RYH7fd";
    private static final String WALLET_USDT_TRC20 = "THdVnJNCgf41F8cgRy8LcVrJN7LiuRBZaC";
    private static final String WALLET_USDT_EVM = "0x953254AF89D7E3bbD9B3a713f44A1148B61fb5f0";
    private static final String WALLET_USDT_SOL = "AQXhSWY4brvFqY4Hv2xwLdGdkWAJBD8f1J6XiPLfyafH";

    private static final String[][] PROVIDERS = {
            {VoiceSettings.PROVIDER_GIGAAM_DEV, "GigaAM (офлайн, GGUF)"},
            {VoiceSettings.PROVIDER_TINYASR, "TinyASR (офлайн, ~32 МБ)"},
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
    private View variantRowView;
    private View variantDividerView;
    private TextView multiLangValueView;
    private View multiLangRowView;
    private View multiLangDividerView;
    private TextView tinyLangValueView;
    private View tinyLangRowView;
    private View tinyLangDividerView;
    private TextView modeValueView;
    private TextView insertTargetValueView;
    private TextView micSensitivityValueView;
    private View modelBoxView;
    private View modelBoxDividerView;
    private View sharedFolderRowView;
    private View sharedFolderDividerView;
    private TextView historySummaryView;
    private TextView cloudSummaryView;
    private TextView modelStatusView;
    private TextView dictStatusView;
    private TextView iosSoundsVolumeValueView;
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
        refreshOfflineControlsVisibility();
        refreshVariantLabel();
        refreshMultiLangVisibilityAndLabel();
        refreshTinyLangVisibilityAndLabel();
        refreshModeLabel();
        refreshInsertTargetLabel();
        refreshMicSensitivityLabel();
        refreshHistorySummary();
        refreshCloudSummary();
        refreshModelStatus();
        refreshDictStatus();
        refreshIosSoundsVolumeLabel();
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
        final boolean hasVoice = VoiceFeatures.hasVoiceCore(this);
        final boolean hasOffline = VoiceFeatures.hasAnyOfflineEngine(this);
        final boolean hasSpacebar = VoiceFeatures.hasSpacebarVoice(this);
        final boolean hasYdic = VoiceFeatures.hasYandexDict(this);
        final boolean hasPerAppLang = VoiceFeatures.hasPerAppLanguage(this);
        final boolean hasIosEmoji = VoiceFeatures.hasIosEmoji(this);
        final boolean hasIosSounds = VoiceFeatures.hasIosSounds(this);
        final boolean hasSamsungSounds = VoiceFeatures.hasSamsungCustomKeySounds(this);

        TextView title = new TextView(this);
        title.setText("Gboard ASR Patches");
        title.setTextColor(colorTextPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        TextView subtitle = new TextView(this);
        subtitle.setText(VoiceFeatures.buildInstalledModulesSummary(this));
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
        if (hasVoice) {
            root.addView(makeGroupLabel("Голосовой ввод"));
            LinearLayout voiceCard = makeGroupCard();

            providerValueView = addMenuRow(voiceCard, "Активный движок", "", this::showProviderDialog);
            if (hasOffline) {
                addDivider(voiceCard);
                variantDividerView = voiceCard.getChildAt(voiceCard.getChildCount() - 1);
                variantValueView = addMenuRow(voiceCard, "Вариант офлайн-модели", "", this::showVariantDialog);
                variantRowView = voiceCard.getChildAt(voiceCard.getChildCount() - 1);
                if (VoiceFeatures.hasGigaAmEngine(this)) {
                    addDivider(voiceCard);
                    multiLangDividerView = voiceCard.getChildAt(voiceCard.getChildCount() - 1);
                    multiLangValueView = addMenuRow(voiceCard, "Язык GigaAM Multilingual v2", "", this::showMultiLangDialog);
                    multiLangRowView = voiceCard.getChildAt(voiceCard.getChildCount() - 1);
                }
                if (VoiceFeatures.hasTinyAsrEngine(this)) {
                    addDivider(voiceCard);
                    tinyLangDividerView = voiceCard.getChildAt(voiceCard.getChildCount() - 1);
                    tinyLangValueView = addMenuRow(voiceCard, "Язык TinyASR", "", this::showTinyAsrLangDialog);
                    tinyLangRowView = voiceCard.getChildAt(voiceCard.getChildCount() - 1);
                }
            }
            addDivider(voiceCard);
            modeValueView = addMenuRow(voiceCard, "Режим диктовки", "", this::showDictationModeDialog);
            addDivider(voiceCard);
            insertTargetValueView = addMenuRow(voiceCard, "Куда писать в стриме", "", this::showInsertTargetDialog);
            addDivider(voiceCard);
            micSensitivityValueView = addMenuRow(voiceCard, "Чувствительность микрофона", "", this::showMicSensitivityDialog);

            if (hasOffline) {
                addDivider(voiceCard);
                modelBoxDividerView = voiceCard.getChildAt(voiceCard.getChildCount() - 1);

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
                    if (isTinyAsrSelected()) {
                        TinyAsrModelManager.deleteAllModels(this);
                    } else {
                        VoiceModelManager.deleteAllModels(this);
                    }
                    refreshModelStatus();
                    Toast.makeText(this, "Модели удалены", Toast.LENGTH_SHORT).show();
                });
                btnRow.addView(downloadBtn, new LinearLayout.LayoutParams(0, dp(42), 1f));
                btnRow.addView(new View(this), new LinearLayout.LayoutParams(dp(8), 1));
                btnRow.addView(delBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(42)));
                modelBox.addView(btnRow);
                voiceCard.addView(modelBox);
                modelBoxView = modelBox;

                addDivider(voiceCard);
                sharedFolderDividerView = voiceCard.getChildAt(voiceCard.getChildCount() - 1);
                addSwitchRow(
                        voiceCard,
                        "Общая папка /sdcard/GigaAM",
                        "Модели (GigaAM, TinyASR) и словарь YDIC сохраняются при переустановке Gboard",
                        VoiceSettings.isUseSharedFolder(this),
                        checked -> {
                            VoiceSettings.setUseSharedFolder(this, checked);
                            if (checked && !VoiceModelManager.hasAllFilesAccess()) {
                                requestAllFilesAccess();
                            }
                            refreshModelStatus();
                            refreshDictStatus();
                            dev.electroundead.gboardvoice.yandexdict.GboardYandexDictRuntime.reloadAsync(this);
                        });
                sharedFolderRowView = voiceCard.getChildAt(voiceCard.getChildCount() - 1);
            }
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
        }

        // === SECTION 2: УПРАВЛЕНИЕ С КЛАВИАТУРЫ ===
        if (hasSpacebar) {
            root.addView(makeGroupLabel("Управление с клавиатуры"));
            LinearLayout spaceCard = makeGroupCard();
            addSwitchRow(
                    spaceCard,
                    "Голос по правой части пробела",
                    "Удерживайте правый край пробела, пока говорите; отпустили, текст вставился",
                    VoiceSettings.isSpacebarVoiceEnabled(this),
                    c -> {
                        VoiceSettings.setSpacebarVoiceEnabled(this, c);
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
        }

        // === SECTION 3: ОБЛАЧНЫЕ ПРОВАЙДЕРЫ ===
        if (hasVoice) {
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
                    "Проверить соединение (пинг)",
                    "Тест ключей ElevenLabs, Deepgram и Groq",
                    this::testCloudConnections);
            root.addView(cloudCard);
        }

        // === SECTION 4: ДОПОЛНЕНИЯ И СЛОВАРЬ (YDIC) ===
        if (hasYdic) {
            root.addView(makeGroupLabel("Внешний словарь YDIC"));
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
                    "Скрывать штатные подсказки Gboard (YDIC)",
                    "Убирает стандартную полосу подсказок Gboard, пока активен словарь YDIC",
                    dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isHideStockSuggestions(this),
                    c -> dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setHideStockSuggestions(this, c));
            addDivider(extrasCard);
            addSwitchRow(
                    extrasCard,
                    "Автозамена по пробелу (YDIC)",
                    "Исправлять опечатки по словарю. Чтобы отменить замену, нажмите удаление.",
                    dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isAutocorrectEnabled(this),
                    c -> dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setAutocorrectEnabled(this, c));
            if (!hasOffline) {
                addDivider(extrasCard);
                addSwitchRow(
                        extrasCard,
                        "Общая папка /sdcard/GigaAM",
                        "Искать и сохранять файл .ydic в /sdcard/GigaAM",
                        VoiceSettings.isUseSharedFolder(this),
                        checked -> {
                            VoiceSettings.setUseSharedFolder(this, checked);
                            if (checked && !VoiceModelManager.hasAllFilesAccess()) {
                                requestAllFilesAccess();
                            }
                            refreshDictStatus();
                            dev.electroundead.gboardvoice.yandexdict.GboardYandexDictRuntime.reloadAsync(this);
                        });
            }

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
        }

        // === SECTION 4B: ЯЗЫК КЛАВИАТУРЫ ПО ПРИЛОЖЕНИЯМ ===
        if (hasPerAppLang) {
            root.addView(makeGroupLabel("Язык клавиатуры по приложениям"));
            LinearLayout appLangCard = makeGroupCard();
            addMenuRow(
                    appLangCard,
                    "Настроить языки приложений",
                    "Автовыбор раскладки Gboard при открытии выбранного приложения",
                    () -> {
                        try {
                            Intent i = new Intent();
                            i.setClassName(getPackageName(),
                                    "dev.electroundead.gboardvoice.applanguage.AppLanguageActivity");
                            startActivity(i);
                        } catch (Throwable t) {
                            Toast.makeText(this, "Не удалось открыть экран языков приложений",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
            root.addView(appLangCard);
        }

        // === SECTION 4C: ОФОРМЛЕНИЕ И ЗВУКИ (iOS) ===
        if (hasIosEmoji || hasIosSounds) {
            root.addView(makeGroupLabel("Оформление и звуки (iOS)"));
            LinearLayout iosCard = makeGroupCard();
            boolean addedFirst = false;
            if (hasIosEmoji) {
                addSwitchRow(
                        iosCard,
                        "Эмодзи iOS (Apple Color Emoji)",
                        "Заменяет системные эмодзи на шрифт Apple Color Emoji",
                        VoiceSettings.isIosEmojiEnabled(this),
                        c -> {
                            VoiceSettings.setIosEmojiEnabled(this, c);
                            dev.electroundead.gboardvoice.iosemoji.GboardIosEmojiRuntime.onPreferenceChanged(c);
                        });
                addedFirst = true;
            }
            if (hasIosSounds) {
                if (addedFirst) addDivider(iosCard);
                if (hasSamsungSounds) {
                    dev.electroundead.gboardvoice.iossounds.GboardIosSoundsRuntime.ensureSamsungPackExtracted(this);
                    addMenuRow(
                            iosCard,
                            "Звуки клавиш iOS",
                            "Набор iOS добавлен в раздел «Кастомные звуки клавиш» GboardSamsung",
                            () -> Toast.makeText(this,
                                    "Выбирайте набор iOS в настройках GboardSamsung -> Кастомные звуки",
                                    Toast.LENGTH_SHORT).show());
                } else {
                    addSwitchRow(
                            iosCard,
                            "Звуки клавиш iOS (автономный режим)",
                            "Воспроизводить звуки клавиш iOS без патчей GboardSamsung",
                            VoiceSettings.isIosSoundsEnabled(this),
                            c -> VoiceSettings.setIosSoundsEnabled(this, c));
                    addDivider(iosCard);
                    iosSoundsVolumeValueView = addMenuRow(
                            iosCard,
                            "Громкость звуков iOS",
                            "",
                            this::showIosSoundsVolumeDialog);
                    addDivider(iosCard);
                    addMenuRow(
                            iosCard,
                            "Проверить звуки iOS",
                            "Проиграть клавишу, спецклавишу и удаление",
                            () -> dev.electroundead.gboardvoice.iossounds.GboardIosSoundsRuntime.preview(this));
                }
            }
            root.addView(iosCard);
        }

        // === SECTION 5: РЕЗЕРВНАЯ КОПИЯ ===
        if (hasVoice || hasSpacebar || hasYdic) {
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
        }

        // === SECTION 6: ОБ АВТОРЕ И ПРОЕКТЕ ===
        root.addView(makeGroupLabel("Об авторе и проекте"));
        root.addView(buildSupportBannerCard());

        LinearLayout authorCard = makeGroupCard();
        addMenuRow(
                authorCard,
                "Автор мода GigaAM / Gboard ASR",
                AUTHOR_NAME + " \u00b7 github.com/ElectroUndead",
                () -> openExternalUrl(URL_GITHUB_PROFILE));
        addDivider(authorCard);
        addMenuRow(
                authorCard,
                "Репозиторий Gboard ASR Standalone",
                "github.com/ElectroUndead/Gboard-ASR-Standalone",
                () -> openExternalUrl(URL_GITHUB_REPO));
        addDivider(authorCard);
        addMenuRow(
                authorCard,
                "Источник патчей Morphe",
                "Нажмите, чтобы скопировать ссылку источника",
                () -> copyToClipboard("Morphe source", URL_MORPHE_SOURCE, "Ссылка для Morphe скопирована"));
        addDivider(authorCard);
        addMenuRow(
                authorCard,
                "Актуальные APK (Яндекс.Диск)",
                "yadi.sk/d/F2cf7L8TA9C_Pg",
                () -> openExternalUrl(URL_YANDEX_DISK));
        addDivider(authorCard);
        addMenuRow(
                authorCard,
                "Boosty",
                "boosty.to/electroundead",
                () -> openExternalUrl(URL_BOOSTY));
        addDivider(authorCard);
        addMenuRow(
                authorCard,
                "Профиль на 4PDA",
                AUTHOR_NAME + " \u00b7 + в репутацию",
                () -> openExternalUrl(URL_4PDA_PROFILE));
        root.addView(authorCard);

        setContentView(outer);
        refreshProviderLabel();
        refreshOfflineControlsVisibility();
        refreshVariantLabel();
        refreshMultiLangVisibilityAndLabel();
        refreshTinyLangVisibilityAndLabel();
        refreshModeLabel();
        refreshInsertTargetLabel();
        refreshMicSensitivityLabel();
        refreshHistorySummary();
        refreshCloudSummary();
        refreshModelStatus();
        refreshDictStatus();
        refreshIosSoundsVolumeLabel();
    }

    private List<String[]> getAvailableProviders() {
        List<String[]> list = new ArrayList<>();
        for (String[] p : PROVIDERS) {
            if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(p[0]) && !VoiceFeatures.hasGigaAmEngine(this)) {
                continue;
            }
            if (VoiceSettings.PROVIDER_TINYASR.equals(p[0]) && !VoiceFeatures.hasTinyAsrEngine(this)) {
                continue;
            }
            list.add(p);
        }
        return list;
    }

    private boolean isOfflineProviderSelected() {
        String p = VoiceSettings.getProvider(this);
        return (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(p) && VoiceFeatures.hasGigaAmEngine(this))
                || (VoiceSettings.PROVIDER_TINYASR.equals(p) && VoiceFeatures.hasTinyAsrEngine(this));
    }

    private void refreshOfflineControlsVisibility() {
        int vis = isOfflineProviderSelected() ? View.VISIBLE : View.GONE;
        if (variantRowView != null) variantRowView.setVisibility(vis);
        if (variantDividerView != null) variantDividerView.setVisibility(vis);
        if (modelBoxView != null) modelBoxView.setVisibility(vis);
        if (modelBoxDividerView != null) modelBoxDividerView.setVisibility(vis);
        if (sharedFolderRowView != null) sharedFolderRowView.setVisibility(vis);
        if (sharedFolderDividerView != null) sharedFolderDividerView.setVisibility(vis);
    }

    private void showIosSoundsVolumeDialog() {
        final int[] presets = {25, 50, 75, 100};
        final String[] labels = {"25% (тихо)", "50% (по умолчанию)", "75% (громко)", "100% (максимум)"};
        int cur = VoiceSettings.getIosSoundsVolume(this);
        int checked = 1;
        for (int i = 0; i < presets.length; i++) {
            if (presets[i] == cur) { checked = i; break; }
        }
        showMorpheChoiceDialog("Громкость звуков iOS", null, labels, checked, which -> {
            VoiceSettings.setIosSoundsVolume(this, presets[which]);
            refreshIosSoundsVolumeLabel();
            dev.electroundead.gboardvoice.iossounds.GboardIosSoundsRuntime.preview(this);
        });
    }

    private void refreshIosSoundsVolumeLabel() {
        if (iosSoundsVolumeValueView == null) return;
        iosSoundsVolumeValueView.setText(VoiceSettings.getIosSoundsVolume(this) + "%");
    }

    private boolean isTinyAsrSelected() {
        return VoiceSettings.PROVIDER_TINYASR.equals(VoiceSettings.getProvider(this));
    }

    private boolean isGigaAmMultilingualSelected() {
        return VoiceSettings.PROVIDER_GIGAAM_DEV.equals(VoiceSettings.getProvider(this))
                && VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(this));
    }

    private void showProviderDialog() {
        List<String[]> available = getAvailableProviders();
        String current = VoiceSettings.getProvider(this);
        String[] labels = new String[available.size()];
        int checked = 0;
        for (int i = 0; i < available.size(); i++) {
            labels[i] = available.get(i)[1];
            if (available.get(i)[0].equals(current)) checked = i;
        }
        showMorpheChoiceDialog("Активный движок", null, labels, checked, which -> {
            VoiceSettings.setProvider(this, available.get(which)[0]);
            refreshProviderLabel();
            refreshOfflineControlsVisibility();
            refreshVariantLabel();
            refreshMultiLangVisibilityAndLabel();
            refreshTinyLangVisibilityAndLabel();
            refreshModeLabel();
            refreshModelStatus();
        });
    }

    private void showVariantDialog() {
        if (isTinyAsrSelected()) {
            showTinyAsrPackDialog();
            return;
        }
        final String[] variantIds = {
                VoiceSettings.VARIANT_DEFAULT,
                VoiceSettings.VARIANT_10K,
                VoiceSettings.VARIANT_MULTI_V2_Q4,
                VoiceSettings.VARIANT_MULTI_V2_Q8
        };
        String[] labels = {
                "GigaAM-Dev Q8_0 (RU, рекомендуемая, 255 МБ)",
                "GigaAM-Dev 10K Q8_0 (RU, больше IT-терминов, 255 МБ)",
                "GigaAM Multilingual v2 Q4_K_M (21 язык, ~445 МБ)",
                "GigaAM Multilingual v2 Q8_0 (21 язык, макс. точность, ~795 МБ)"
        };
        String current = VoiceSettings.getModelVariant(this);
        int checked = 0;
        for (int i = 0; i < variantIds.length; i++) {
            if (variantIds[i].equals(current)) {
                checked = i;
                break;
            }
        }
        String variantSubtitle = "GigaAM-Dev быстрее для русского и живого стриминга. "
                + "Multilingual v2 знает 21 язык, но тяжелее: для неё удобнее диктовка по «Готово».";
        showMorpheChoiceDialog("Вариант модели GigaAM", variantSubtitle, labels, checked, which -> {
            VoiceSettings.setModelVariant(this, variantIds[which]);
            TranscribeNative.unload();
            refreshVariantLabel();
            refreshMultiLangVisibilityAndLabel();
            refreshModeLabel();
            refreshModelStatus();
        });
    }

    private void showMultiLangDialog() {
        String[][] langs = VoiceModelManager.MULTILINGUAL_LANGUAGES;
        String current = VoiceSettings.getGigaAmMultiLanguage(this);
        String[] labels = new String[langs.length];
        int checked = 0;
        for (int i = 0; i < langs.length; i++) {
            labels[i] = langs[i][1];
            if (langs[i][0].equalsIgnoreCase(current)) checked = i;
        }
        showMorpheChoiceDialog("Язык GigaAM Multilingual v2", null, labels, checked, which -> {
            VoiceSettings.setGigaAmMultiLanguage(this, langs[which][0]);
            refreshMultiLangVisibilityAndLabel();
        });
    }

    private void refreshMultiLangVisibilityAndLabel() {
        boolean show = isGigaAmMultilingualSelected();
        int vis = show ? View.VISIBLE : View.GONE;
        if (multiLangRowView != null) multiLangRowView.setVisibility(vis);
        if (multiLangDividerView != null) multiLangDividerView.setVisibility(vis);
        if (multiLangValueView != null && show) {
            multiLangValueView.setText(
                    VoiceModelManager.getMultilingualLanguageLabel(VoiceSettings.getGigaAmMultiLanguage(this)));
        }
    }

    private void showTinyAsrPackDialog() {
        TinyAsrModelManager.ModelPack[] packs = TinyAsrModelManager.PACKS;
        String currentId = VoiceSettings.getTinyAsrPack(this);
        String[] labels = new String[packs.length];
        int checked = 0;
        for (int i = 0; i < packs.length; i++) {
            labels[i] = packs[i].label;
            if (packs[i].id.equals(currentId)) checked = i;
        }
        showMorpheChoiceDialog("Пакет модели TinyASR", null, labels, checked, which -> {
            TinyAsrModelManager.ModelPack chosen = packs[which];
            VoiceSettings.setTinyAsrPack(this, chosen.id);
            VoiceSettings.setTinyAsrLanguage(this, chosen.getDefaultLanguage());
            TinyAsrNative.unload();
            refreshVariantLabel();
            refreshTinyLangVisibilityAndLabel();
            refreshModelStatus();
        });
    }

    private void showTinyAsrLangDialog() {
        TinyAsrModelManager.ModelPack pack = TinyAsrModelManager.findPack(VoiceSettings.getTinyAsrPack(this));
        String current = TinyAsrModelManager.resolveEffectiveLanguage(this);
        int checked = 0;
        for (int i = 0; i < pack.languages.length; i++) {
            if (pack.languages[i].equalsIgnoreCase(current)) checked = i;
        }
        showMorpheChoiceDialog("Язык распознавания TinyASR", null, pack.languageLabels, checked, which -> {
            VoiceSettings.setTinyAsrLanguage(this, pack.languages[which]);
            refreshTinyLangVisibilityAndLabel();
        });
    }

    private void refreshTinyLangVisibilityAndLabel() {
        boolean show = isTinyAsrSelected();
        int vis = show ? View.VISIBLE : View.GONE;
        if (tinyLangRowView != null) tinyLangRowView.setVisibility(vis);
        if (tinyLangDividerView != null) tinyLangDividerView.setVisibility(vis);
        if (tinyLangValueView != null && show) {
            TinyAsrModelManager.ModelPack pack = TinyAsrModelManager.findPack(VoiceSettings.getTinyAsrPack(this));
            String current = TinyAsrModelManager.resolveEffectiveLanguage(this);
            String label = current;
            for (int i = 0; i < pack.languages.length; i++) {
                if (pack.languages[i].equalsIgnoreCase(current)) {
                    label = pack.languageLabels[i];
                    break;
                }
            }
            tinyLangValueView.setText(label);
        }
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
        if (isTinyAsrSelected()) {
            TinyAsrModelManager.ModelPack pack = TinyAsrModelManager.findPack(VoiceSettings.getTinyAsrPack(this));
            variantValueView.setText("TinyASR • " + pack.label);
            return;
        }
        String variant = VoiceSettings.getModelVariant(this);
        if (VoiceSettings.VARIANT_10K.equals(variant)) {
            variantValueView.setText("GigaAM-Dev 10K Q8_0 (RU)");
        } else if (VoiceSettings.VARIANT_MULTI_V2_Q4.equals(variant)) {
            variantValueView.setText("GigaAM Multilingual v2 Q4_K_M (~445 МБ)");
        } else if (VoiceSettings.VARIANT_MULTI_V2_Q8.equals(variant)) {
            variantValueView.setText("GigaAM Multilingual v2 Q8_0 (~795 МБ)");
        } else {
            variantValueView.setText("GigaAM-Dev Q8_0 (RU, рекомендуемая)");
        }
    }

    private void showDictationModeDialog() {
        boolean stream = VoiceSettings.isStreamMode(this);
        String provider = VoiceSettings.getProvider(this);
        String subtitle;
        if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            subtitle = "TinyASR быстрее всех в стриминге: текст появляется сразу по ходу речи. "
                    + "По кнопке «Готово» фраза распознаётся целиком после остановки.";
        } else if (isGigaAmMultilingualSelected()) {
            subtitle = "Модель Multilingual v2 крупная, поэтому в стриминге текст обновляется с задержкой. "
                    + "Для неё удобнее режим «По кнопке «Готово»», а для быстрого стриминга лучше TinyASR или GigaAM-Dev.";
        } else if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)) {
            subtitle = "В стриминге текст появляется по ходу речи. По кнопке «Готово» вся фраза "
                    + "распознаётся целиком после остановки. Для самого быстрого стриминга лучше TinyASR.";
        } else {
            subtitle = "Облачные движки распознают запись после нажатия «Пауза» или «Готово». "
                    + "Живой стриминг работает с офлайн-движками (TinyASR и GigaAM).";
        }
        String[] labels = {
                "По кнопке «Готово» (рекомендуется)",
                "Стриминг (текст по ходу речи)"
        };
        showMorpheChoiceDialog("Режим диктовки", subtitle, labels, stream ? 1 : 0, which -> {
            VoiceSettings.setDictationMode(this, which == 1 ? VoiceSettings.DICTATION_MODE_STREAM : VoiceSettings.DICTATION_MODE_MODAL);
            refreshModeLabel();
        });
    }

    private void refreshModeLabel() {
        if (modeValueView == null) return;
        String provider = VoiceSettings.getProvider(this);
        boolean isOffline = VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)
                || VoiceSettings.PROVIDER_TINYASR.equals(provider);
        boolean stream = VoiceSettings.isStreamMode(this);
        if (!isOffline) {
            modeValueView.setText("По кнопке «Готово» • облако распознаёт после остановки");
        } else if (!stream) {
            modeValueView.setText("По кнопке «Готово» • распознавание после остановки");
        } else if (isGigaAmMultilingualSelected()) {
            modeValueView.setText("Стриминг • Multilingual v2 крупная, обновления с задержкой");
        } else if (isTinyAsrSelected()) {
            modeValueView.setText("Стриминг • быстрый живой набор по ходу речи");
        } else {
            modeValueView.setText("Стриминг • живое распознавание по ходу речи");
        }
    }

    private void showInsertTargetDialog() {
        boolean direct = VoiceSettings.isDirectEditorInsert(this);
        String subtitle = "Действует в режиме «Стрим». По кнопке «Готово» текст всегда вставляется в поле после остановки.";
        String[] labels = {
                "Сразу в поле набора",
                "Сначала в модальное окно (вставка по «Готово»)"
        };
        showMorpheChoiceDialog("Куда писать в стриме", subtitle, labels, direct ? 0 : 1, which -> {
            VoiceSettings.setInsertTarget(this,
                    which == 0 ? VoiceSettings.INSERT_TARGET_EDITOR : VoiceSettings.INSERT_TARGET_MODAL);
            refreshInsertTargetLabel();
        });
    }

    private void refreshInsertTargetLabel() {
        if (insertTargetValueView == null) return;
        boolean direct = VoiceSettings.isDirectEditorInsert(this);
        insertTargetValueView.setText(direct
                ? "Сразу в поле набора • живой ввод и правка на лету"
                : "Сначала в модальное окно • вставка в поле по «Готово»");
    }

    private void showMicSensitivityDialog() {
        final String[] ids = {
                StreamSpeechGate.SENSITIVITY_HIGH,
                StreamSpeechGate.SENSITIVITY_AUTO,
                StreamSpeechGate.SENSITIVITY_LOW
        };
        String[] labels = {
                "Высокая (тихий микрофон или шёпот)",
                "Авто (рекомендуется)",
                "Низкая (для шумных мест)"
        };
        String subtitle = "Регулирует порог запуска стрима и безопасное усиление тихих микрофонов (полезно для TinyASR и GigaAM).";
        String cur = VoiceSettings.getMicSensitivity(this);
        int checked = 1;
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(cur)) {
                checked = i;
                break;
            }
        }
        showMorpheChoiceDialog("Чувствительность микрофона", subtitle, labels, checked, which -> {
            VoiceSettings.setMicSensitivity(this, ids[which]);
            refreshMicSensitivityLabel();
        });
    }

    private void refreshMicSensitivityLabel() {
        if (micSensitivityValueView == null) return;
        String cur = VoiceSettings.getMicSensitivity(this);
        if (StreamSpeechGate.SENSITIVITY_HIGH.equals(cur)) {
            micSensitivityValueView.setText("Высокая • усиление для тихих микрофонов и шёпота");
        } else if (StreamSpeechGate.SENSITIVITY_LOW.equals(cur)) {
            micSensitivityValueView.setText("Низкая • отсекает фоновый шум");
        } else {
            micSensitivityValueView.setText("Авто • баланс для большинства телефонов");
        }
    }

    private void refreshHistorySummary() {
        if (historySummaryView == null) return;
        int count = VoiceSettings.getHistory(this).size();
        historySummaryView.setText(count == 0
                ? "Пока пусто, нажмите, чтобы посмотреть"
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
        final boolean tinyMode = isTinyAsrSelected();
        if (tinyMode ? TinyAsrModelManager.isActiveModelReady(this)
                : (VoiceModelManager.resolveActiveModelFile(this) != null)) {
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
        final String variant = VoiceSettings.getModelVariant(this);
        final String tinyPack = VoiceSettings.getTinyAsrPack(this);
        new Thread(() -> {
            try {
                VoiceModelManager.ProgressListener listener = (done, total) ->
                        runOnUiThread(() -> {
                            if (total > 0) {
                                downloadProgress.setIndeterminate(false);
                                downloadProgress.setProgress((int) ((done * 100L) / total));
                                modelStatusView.setText(String.format("Загрузка: %.1f / %.1f МБ",
                                        done / (1024f * 1024f), total / (1024f * 1024f)));
                            }
                        });
                File f = tinyMode
                        ? TinyAsrModelManager.downloadPack(this, tinyPack, downloadCancelled, listener)
                        : VoiceModelManager.downloadModel(this, variant, downloadCancelled, listener);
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
        boolean tinyMode = isTinyAsrSelected();
        File active = tinyMode
                ? (TinyAsrModelManager.isActiveModelReady(this) ? TinyAsrModelManager.resolveActiveModelFile(this) : null)
                : VoiceModelManager.resolveActiveModelFile(this);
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
            String dir = (tinyMode
                    ? TinyAsrModelManager.resolveTargetDir(this)
                    : VoiceModelManager.resolveTargetDir(this)).getAbsolutePath();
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
                File target = dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.resolveImportTargetFile(this);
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
            dictStatusView.setText(String.format("Файл: %s (%.1f МБ)\n%s",
                    active.getName(), active.length() / (1024f * 1024f), active.getParent()));
            dictStatusView.setTextColor(colorOk);
        } else if (dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isDownloadSuppressed(this)) {
            dictStatusView.setText("Словарь удалён. Чтобы вернуть, выберите файл .ydic кнопкой ниже.");
            dictStatusView.setTextColor(colorWarn);
        } else {
            dictStatusView.setText("Файл .ydic не найден (выберите файл или положите в /sdcard/GigaAM/ или /sdcard/Download/)");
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
        LinearLayout listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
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
            listContainer.addView(item, ilp);
        }

        if (labels.length > 6) {
            ScrollView scroll = new ScrollView(this);
            scroll.addView(listContainer);
            int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.55f);
            content.addView(scroll, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Math.min(maxH, dp(labels.length * 56))));
        } else {
            content.addView(listContainer, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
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

    private LinearLayout buildSupportBannerCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorCard);
        bg.setCornerRadius(dp(24));
        bg.setStroke(dp(1), colorDivider);
        card.setBackground(bg);
        card.setClipToOutline(true);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> showAuthorSupportDialog());

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(10);
        card.setLayoutParams(cardLp);

        TextView heartBadge = new TextView(this);
        heartBadge.setText("\u2665");
        heartBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heartBadge.setTextColor(isDark ? 0xFFF8BBD0 : 0xFFD81B60);
        heartBadge.setGravity(Gravity.CENTER);
        GradientDrawable heartBg = new GradientDrawable();
        heartBg.setColor(isDark ? 0xFF471F31 : 0xFFFCE4EC);
        heartBg.setCornerRadius(dp(22));
        heartBadge.setBackground(heartBg);
        LinearLayout.LayoutParams heartLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        heartLp.rightMargin = dp(14);
        card.addView(heartBadge, heartLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText("Поддержать автора");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(colorTextPrimary);
        textCol.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Boosty, 4PDA и реквизиты USDT \u2615\u2764\uFE0F");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTextColor(colorTextSecondary);
        sub.setPadding(0, dp(2), 0, 0);
        textCol.addView(sub);

        card.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(this);
        chevron.setText("\u203A");
        chevron.setTextColor(colorTextSecondary);
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setPadding(dp(10), 0, 0, 0);
        card.addView(chevron);

        return card;
    }

    private void showAuthorSupportDialog() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView sub = new TextView(this);
        sub.setText("Угостить автора (" + AUTHOR_NAME + ") чашечкой кофе");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setTextColor(colorTextSecondary);
        sub.setPadding(0, 0, 0, dp(14));
        content.addView(sub);

        // Boosty card
        LinearLayout boostyBtn = makeColoredLinkCard(
                "Boosty (Visa / Mastercard)",
                "Visa / Mastercard / СБП \u00b7 Разовый донат",
                isDark ? 0xFF28180F : 0xFFFFF3E8,
                0xFFE87B24,
                0xFFF58B33,
                isDark ? 0xFFD4C5B9 : 0xFF6B5A4E,
                () -> openExternalUrl(URL_BOOSTY));
        content.addView(boostyBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 4PDA card
        LinearLayout pdaBtn = makeColoredLinkCard(
                "4PDA (+ в репутацию)",
                "Отблагодарить плюсом в репутацию на 4PDA",
                isDark ? 0xFF122134 : 0xFFEBF4FF,
                0xFF3B82F6,
                isDark ? 0xFF60A5FA : 0xFF1D4ED8,
                isDark ? 0xFFBFD4EE : 0xFF475569,
                () -> openExternalUrl(URL_4PDA_PROFILE));
        LinearLayout.LayoutParams pdaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pdaLp.topMargin = dp(10);
        content.addView(pdaBtn, pdaLp);

        // USDT header
        TextView cryptoHeader = new TextView(this);
        cryptoHeader.setText("USDT (нажмите на сеть, чтобы скопировать адрес)");
        cryptoHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        cryptoHeader.setTypeface(Typeface.DEFAULT_BOLD);
        cryptoHeader.setTextColor(colorTextSecondary);
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chLp.topMargin = dp(14);
        chLp.bottomMargin = dp(6);
        content.addView(cryptoHeader, chLp);

        String[][] wallets = new String[][] {
                {"USDT \u00b7 TON", WALLET_USDT_TON},
                {"USDT \u00b7 Tron (TRC20)", WALLET_USDT_TRC20},
                {"USDT \u00b7 ERC20 / BEP20 (BNB)", WALLET_USDT_EVM},
                {"USDT \u00b7 Solana (SOL)", WALLET_USDT_SOL}
        };
        for (int i = 0; i < wallets.length; i++) {
            final String netName = wallets[i][0];
            final String addr = wallets[i][1];
            LinearLayout wRow = new LinearLayout(this);
            wRow.setOrientation(LinearLayout.HORIZONTAL);
            wRow.setGravity(Gravity.CENTER_VERTICAL);
            wRow.setPadding(dp(14), dp(10), dp(14), dp(10));
            GradientDrawable wBg = new GradientDrawable();
            wBg.setColor(isDark ? 0xFF0F2420 : 0xFFECFDF5);
            wBg.setCornerRadius(dp(14));
            wBg.setStroke(dp(1), 0xFF26A17B);
            wRow.setBackground(wBg);
            wRow.setClickable(true);
            wRow.setFocusable(true);
            wRow.setOnClickListener(v -> copyToClipboard(netName, addr, "Скопировано: " + netName));

            LinearLayout wText = new LinearLayout(this);
            wText.setOrientation(LinearLayout.VERTICAL);

            TextView wTitle = new TextView(this);
            wTitle.setText(netName);
            wTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            wTitle.setTypeface(Typeface.DEFAULT_BOLD);
            wTitle.setTextColor(isDark ? 0xFF4ADEB0 : 0xFF0F766E);
            wText.addView(wTitle);

            TextView wAddr = new TextView(this);
            wAddr.setText(addr);
            wAddr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            wAddr.setTypeface(Typeface.MONOSPACE);
            wAddr.setSingleLine(true);
            wAddr.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            wAddr.setTextColor(isDark ? 0xFFC5DDD6 : 0xFF334155);
            LinearLayout.LayoutParams waLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            waLp.topMargin = dp(2);
            wText.addView(wAddr, waLp);

            wRow.addView(wText, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView copyIcon = new TextView(this);
            copyIcon.setText("Копия");
            copyIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            copyIcon.setTypeface(Typeface.DEFAULT_BOLD);
            copyIcon.setTextColor(isDark ? 0xFF4ADEB0 : 0xFF0F766E);
            copyIcon.setPadding(dp(10), 0, 0, 0);
            wRow.addView(copyIcon);

            LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) wLp.topMargin = dp(8);
            content.addView(wRow, wLp);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(content);

        LinearLayout actions = makeDialogActionsRow();
        Button closeBtn = makeStyledPill("Закрыть", colorBtnSecondary, colorTextPrimary);
        actions.addView(closeBtn);

        AlertDialog dialog = createMorpheDialog(
                "Поддержать автора \u2615", AUTHOR_NAME, scroll, actions, true);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private LinearLayout makeColoredLinkCard(
            String title,
            String subtitle,
            int fillColor,
            int strokeColor,
            int accentColor,
            int subColor,
            Runnable onClick) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), strokeColor);
        box.setBackground(bg);
        box.setClickable(true);
        box.setFocusable(true);
        box.setOnClickListener(v -> onClick.run());

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(accentColor);
        textCol.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        s.setTextColor(subColor);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = dp(3);
        textCol.addView(s, sLp);

        box.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arrow = new TextView(this);
        arrow.setText("\u2192");
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        arrow.setTextColor(accentColor);
        arrow.setPadding(dp(10), 0, 0, 0);
        box.addView(arrow);

        return box;
    }

    private void openExternalUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Throwable e) {
            Toast.makeText(this, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyToClipboard(String label, String value, String toastText) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, value));
                Toast.makeText(this, toastText, Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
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

        final List<String[]> avail = getAvailableProviders();
        final String[] provIds = new String[avail.size()];
        final String[] provNames = new String[avail.size()];
        for (int i = 0; i < avail.size(); i++) {
            provIds[i] = avail.get(i)[0];
            provNames[i] = avail.get(i)[1];
        }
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
                sb.append("- ElevenLabs: \u043a\u043b\u044e\u0447 \u043d\u0435 \u0437\u0430\u0434\u0430\u043d\n");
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
                sb.append("- Deepgram: \u043a\u043b\u044e\u0447 \u043d\u0435 \u0437\u0430\u0434\u0430\u043d\n");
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
                sb.append("- Groq Whisper: \u043a\u043b\u044e\u0447 \u043d\u0435 \u0437\u0430\u0434\u0430\u043d\n");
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