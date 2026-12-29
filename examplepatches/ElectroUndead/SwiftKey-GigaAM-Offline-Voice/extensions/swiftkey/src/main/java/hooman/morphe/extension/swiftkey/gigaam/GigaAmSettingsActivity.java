package hooman.morphe.extension.swiftkey.gigaam;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.InputType;
import android.view.DisplayCutout;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.GZIPInputStream;

import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.ModUiStyle;
import app.morphe.extension.swiftkey.mods.settings.ModsSettingsScreen;
import app.morphe.extension.swiftkey.mods.theme.ThemeStudioScreen;

public final class GigaAmSettingsActivity extends Activity {
    private static final String ONNX_BASE_URL =
            "https://huggingface.co/Dmitriy-yiu/sherpa-onnx-nemo-transducer-punct-giga-am-v4-ru-en-2026-11-28/resolve/c31066d47cb52bca492b1f770c087fe95cdbe913/";
    private static final String MULTILINGUAL_BASE_URL =
            "https://huggingface.co/Gramjr/GigaAM-Multilingual-v2-sherpa-onnx/resolve/main/";
    private static final String MULTILINGUAL_GGUF_BASE_URL =
            "https://huggingface.co/ai-babai/gigaam-multilingual-v2-gguf/resolve/main/";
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
    private static final String TINYASR_BASE_URL =
            "https://huggingface.co/TelegramMessenger/TinyASR/resolve/main/models/";
    private static final String[][] TINYASR_PACKS = {
            {"en-ru-uk", "EN / RU / UK (~32 МБ)", "ru"},
            {"uz", "UZ — Узбекский (~33 МБ)", "uz"},
            {"kk-ky", "KK / KY — Казахский / Киргизский (~36 МБ)", "kk"},
            {"tr-az", "TR / AZ (~30 МБ)", "tr"},
            {"be", "BE — Белорусский (~35 МБ)", "be"},
            {"ka-hy", "KA / HY — Грузинский / Армянский (~35 МБ)", "ka"},
            {"tg", "TG — Таджикский (~35 МБ)", "tg"},
            {"tk", "TK — Туркменский (~35 МБ)", "tk"},
            {"tt-ba", "TT / BA — Татарский / Башкирский (~36 МБ)", "tt"},
            {"en-es-it-pt", "EN / ES / IT / PT (~31 МБ)", "en"},
            {"fr-de", "FR / DE (~31 МБ)", "de"},
            {"pl-cs-sk", "PL / CS / SK (~30 МБ)", "pl"},
            {"bg-sr-hr-bs-sl-mk", "BG / SR / HR / BS / SL / MK (~35 МБ)", "bg"},
            {"ar", "AR (~30 МБ)", "ar"},
            {"he", "HE (~36 МБ)", "he"},
            {"zh", "ZH (~36 МБ)", "zh"},
            {"ja", "JA (~37 МБ)", "ja"},
            {"ko", "KO (~36 МБ)", "ko"}
    };

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicBoolean downloading = new AtomicBoolean(false);
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    private ScrollView mainScroll;
    private TextView engineNotReadyBanner;
    private TextView statusView;
    private TextView ukStatusView;
    private CheckBox ukUseCheck;
    private CheckBox cbSharedFolder;
    private TextView sharedFolderHintView;
    private TextView cloudStatusView;
    private LinearLayout conflictBannerHost;
    private TextView progressText;
    private ProgressBar progressBar;
    private Button btnCloudKeys;
    private Button btnDeleteOnnx;
    private Button btnDeleteGguf;
    private Button btnDeleteMultilingual;
    private Button btnDeleteTinyAsr;
    private Button btnDeleteUk;
    private Button btnMigratePrivate;
    private Button btnCloudLang;
    private Button btnMultilingualVariant;
    private Button btnMultilingualLang;
    private Button btnTinyAsrPack;
    private Button btnDownloadOnnx;
    private Button btnDownloadGguf;
    private Button btnDownloadMultilingual;
    private Button btnDownloadTinyAsr;
    private Button btnDownloadUk;
    private Button btnCancel;

    private static final String[][] CLOUD_LANGUAGES = {
            {"auto", "Автоопределение (Auto)", "Auto-detect (Auto)", "Detección automática (Auto)"},
            {"en", "English (en)", "English (en)", "English (en)"},
            {"ru", "Русский (ru)", "Russian (ru)", "Ruso (ru)"},
            {"es", "Español (es)", "Spanish (es)", "Español (es)"},
            {"de", "Deutsch (de)", "German (de)", "Alemán (de)"},
            {"fr", "Français (fr)", "French (fr)", "Francés (fr)"},
            {"uk", "Українська (uk)", "Ukrainian (uk)", "Ucraniano (uk)"},
            {"pl", "Polski (pl)", "Polish (pl)", "Polaco (pl)"},
            {"pt", "Português (pt)", "Portuguese (pt)", "Portugués (pt)"},
            {"it", "Italiano (it)", "Italian (it)", "Italiano (it)"},
            {"tr", "Türkçe (tr)", "Turkish (tr)", "Turco (tr)"}
    };

    private boolean maybeRouteModScreen() {
        Intent incoming = getIntent();
        String route = incoming != null ? incoming.getStringExtra("mod_screen") : null;
        if (route == null || route.isEmpty()) return false;
        Intent target = null;
        if ("mods".equals(route)) {
            target = ModsSettingsScreen.intent(this);
        } else if ("appearance".equals(route)) {
            target = ModsSettingsScreen.appearanceIntent(this);
        } else if ("typing".equals(route)) {
            target = ModsSettingsScreen.typingIntent(this);
        } else if ("backup".equals(route)) {
            target = ModsSettingsScreen.backupIntent(this);
        } else if ("theme_studio".equals(route)) {
            target = ThemeStudioScreen.intent(this);
        }
        if (target == null) return false;
        startActivity(target);
        finish();
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(Build.VERSION.SDK_INT >= 29
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        if (maybeRouteModScreen()) return;
        GigaAmVoiceConfig.init(this);
        String title = I18n.tr("Голосовой ввод GigaAM", "GigaAM voice input", "Dictado por voz GigaAM");
        setTitle(title);

        float density = getResources().getDisplayMetrics().density;
        int pad = (int) (16 * density);
        int gap = (int) (10 * density);

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        mainScroll = scroll;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, dp(8), pad, dp(24));
        scroll.addView(root);

        Toolbar toolbar = new Toolbar(this);
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.addView(toolbar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        outer.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        outer.setOnApplyWindowInsetsListener((view, insets) -> {
            int left = insets.getSystemWindowInsetLeft();
            int top = insets.getSystemWindowInsetTop();
            int right = insets.getSystemWindowInsetRight();
            int bottom = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null) {
                DisplayCutout cutout = insets.getDisplayCutout();
                left = Math.max(left, cutout.getSafeInsetLeft());
                top = Math.max(top, cutout.getSafeInsetTop());
                right = Math.max(right, cutout.getSafeInsetRight());
                bottom = Math.max(bottom, cutout.getSafeInsetBottom());
            }
            view.setPadding(left, top, right, 0);
            scroll.setPadding(0, 0, 0, bottom);
            return insets;
        });

        TextView header = new TextView(this);
        header.setText(I18n.tr("Движок голосового ввода в SwiftKey", "Voice input engine in SwiftKey", "Motor de dictado por voz de SwiftKey"));
        header.setTextSize(18f);
        root.addView(header);

        conflictBannerHost = new LinearLayout(this);
        conflictBannerHost.setOrientation(LinearLayout.VERTICAL);
        conflictBannerHost.setVisibility(View.GONE);
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cbLp.topMargin = dp(8);
        cbLp.bottomMargin = dp(4);
        root.addView(conflictBannerHost, cbLp);

        RadioGroup group = new RadioGroup(this);
        RadioButton rbGiga = new RadioButton(this);
        rbGiga.setId(1);
        rbGiga.setText("GigaAM v4");

        RadioButton rbGguf = new RadioButton(this);
        rbGguf.setId(2);
        rbGguf.setText("GigaAM v4 Dev");

        RadioButton rbMultilingual = new RadioButton(this);
        rbMultilingual.setId(9);
        rbMultilingual.setText(I18n.tr("GigaAM Multilingual v2 (21 язык, 445–795 МБ)", "GigaAM Multilingual v2 (21 langs, 445–795 MB)", "GigaAM Multilingual v2 (21 idiomas, 445–795 MB)"));

        RadioButton rbTinyAsr = new RadioButton(this);
        rbTinyAsr.setId(8);
        rbTinyAsr.setText(I18n.tr("TinyASR (Telegram, ~32 МБ, 75 языков)", "TinyASR (Telegram, ~32 MB, 75 langs)", "TinyASR (Telegram, ~32 MB, 75 idiomas)"));

        RadioButton rbUk = new RadioButton(this);
        rbUk.setId(4);
        rbUk.setText(I18n.tr("GigaAM Ukrainian (ONNX CTC, только украинский)", "GigaAM Ukrainian (ONNX CTC, Ukrainian only)", "GigaAM Ukrainian (ONNX CTC, solo ucraniano)"));

        RadioButton rbDeepgram = new RadioButton(this);
        rbDeepgram.setId(5);
        rbDeepgram.setText("Deepgram Nova-3 (Cloud API)");

        RadioButton rbGroq = new RadioButton(this);
        rbGroq.setId(6);
        rbGroq.setText("Groq Whisper v3 Turbo (Cloud API)");

        RadioButton rbEleven = new RadioButton(this);
        rbEleven.setId(7);
        rbEleven.setText("ElevenLabs Scribe v2 (Cloud API)");

        RadioButton rbSys = new RadioButton(this);
        rbSys.setId(3);
        rbSys.setText(I18n.tr("Встроенный SwiftKey (Google / системный)", "SwiftKey built-in (Google / system)", "El de SwiftKey (Google / del sistema)"));

        group.addView(rbGiga);
        group.addView(rbGguf);
        group.addView(rbMultilingual);
        group.addView(rbTinyAsr);
        group.addView(rbDeepgram);
        group.addView(rbGroq);
        group.addView(rbEleven);
        group.addView(rbSys);
        String cur = GigaAmVoiceConfig.getEngine(this);
        int checkedId = 1;
        if (GigaAmVoiceConfig.ENGINE_GGUF.equals(cur)) checkedId = 2;
        else if (GigaAmVoiceConfig.ENGINE_MULTILINGUAL.equals(cur)) checkedId = 9;
        else if (GigaAmVoiceConfig.ENGINE_TINYASR.equals(cur)) checkedId = 8;
        else if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(cur)) checkedId = -1;
        else if (GigaAmVoiceConfig.ENGINE_DEEPGRAM.equals(cur)) checkedId = 5;
        else if (GigaAmVoiceConfig.ENGINE_GROQ.equals(cur)) checkedId = 6;
        else if (GigaAmVoiceConfig.ENGINE_ELEVENLABS.equals(cur)) checkedId = 7;
        else if (GigaAmVoiceConfig.ENGINE_SYSTEM.equals(cur)) checkedId = 3;
        if (checkedId != -1) group.check(checkedId);
        TextView punctuation = new TextView(this);
        punctuation.setText(punctuationStatus(checkedId == -1 ? 4 : group.getCheckedRadioButtonId()));
        group.setOnCheckedChangeListener((g, id) -> {
                if (id == -1) return;
                punctuation.setText(punctuationStatus(id));
                String nextEngine;
                if (id == 2) nextEngine = GigaAmVoiceConfig.ENGINE_GGUF;
                else if (id == 9) nextEngine = GigaAmVoiceConfig.ENGINE_MULTILINGUAL;
                else if (id == 8) nextEngine = GigaAmVoiceConfig.ENGINE_TINYASR;
                else if (id == 5) nextEngine = GigaAmVoiceConfig.ENGINE_DEEPGRAM;
                else if (id == 6) nextEngine = GigaAmVoiceConfig.ENGINE_GROQ;
                else if (id == 7) nextEngine = GigaAmVoiceConfig.ENGINE_ELEVENLABS;
                else if (id == 3) nextEngine = GigaAmVoiceConfig.ENGINE_SYSTEM;
                else nextEngine = GigaAmVoiceConfig.ENGINE_GIGAAM;
                GigaAmVoiceConfig.setEngine(this, nextEngine);
                if (ukUseCheck != null && ukUseCheck.isChecked()) {
                    ukUseCheck.setChecked(false);
                }
                refreshStatus();
        });
        root.addView(group);
        root.addView(punctuation);

        engineNotReadyBanner = new TextView(this);
        engineNotReadyBanner.setTextSize(13f);
        engineNotReadyBanner.setPadding(dp(12), dp(10), dp(12), dp(10));
        engineNotReadyBanner.setVisibility(View.GONE);
        android.graphics.drawable.GradientDrawable warnBg = new android.graphics.drawable.GradientDrawable();
        warnBg.setCornerRadius(dp(12));
        warnBg.setColor(0x28F59E0B);
        warnBg.setStroke(dp(1), 0xCCF59E0B);
        engineNotReadyBanner.setBackground(warnBg);
        engineNotReadyBanner.setOnClickListener(v -> scrollToSelectedEngineAction());
        LinearLayout.LayoutParams warnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        warnLp.topMargin = dp(8);
        root.addView(engineNotReadyBanner, warnLp);

        TextView cloudHeader = new TextView(this);
        cloudHeader.setText(I18n.tr("Облачные провайдеры (API)", "Cloud providers (API)", "Proveedores en la nube (API)"));
        cloudHeader.setTextSize(16f);
        cloudHeader.setPadding(0, pad, 0, gap / 2);
        root.addView(cloudHeader);

        cloudStatusView = new TextView(this);
        cloudStatusView.setPadding(0, 0, 0, gap / 2);
        root.addView(cloudStatusView);

        btnCloudKeys = new Button(this);
        btnCloudKeys.setText(I18n.tr(
                "API-ключи (Deepgram, Groq, ElevenLabs)",
                "API keys (Deepgram, Groq, ElevenLabs)",
                "Claves API (Deepgram, Groq, ElevenLabs)"));
        ModUiStyle.stylePrimaryButton(btnCloudKeys, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.SETTINGS);
        configureWrapButton(btnCloudKeys, 44);
        btnCloudKeys.setOnClickListener(v -> showCloudKeysDialog());
        root.addView(btnCloudKeys, wrapButtonLp(6, 0));

        btnCloudLang = new Button(this);
        ModUiStyle.styleSecondaryButton(btnCloudLang, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.GLOBE);
        configureWrapButton(btnCloudLang, 44);
        btnCloudLang.setOnClickListener(v -> showCloudLanguageDialog());
        root.addView(btnCloudLang, wrapButtonLp(8, 0));

        TextView modeHeader = new TextView(this);
        modeHeader.setText(I18n.tr("Режим диктовки", "Dictation mode", "Modo de dictado"));
        modeHeader.setTextSize(16f);
        modeHeader.setPadding(0, pad, 0, gap / 2);
        root.addView(modeHeader);

        RadioGroup modeGroup = new RadioGroup(this);
        RadioButton rbStream = new RadioButton(this);
        rbStream.setId(10);
        rbStream.setText(I18n.tr("Стриминг (по словам во время речи)", "Streaming (word by word as you speak)", "En directo (palabra a palabra mientras hablas)"));

        RadioButton rbOnStop = new RadioButton(this);
        rbOnStop.setId(11);
        rbOnStop.setText(I18n.tr("После остановки (нажал -> сказал -> нажал -> текст)", "After stopping (tap -> speak -> tap -> text)", "Al parar (pulsa -> habla -> pulsa -> texto)"));

        modeGroup.addView(rbStream);
        modeGroup.addView(rbOnStop);
        modeGroup.check(GigaAmVoiceConfig.isStreamingMode(this) ? 10 : 11);
        modeGroup.setOnCheckedChangeListener((g, id) ->
                GigaAmVoiceConfig.setDictationMode(
                        this,
                        id == 11 ? GigaAmVoiceConfig.MODE_ON_STOP : GigaAmVoiceConfig.MODE_STREAMING));
        root.addView(modeGroup);

        TextView silenceHeader = new TextView(this);
        silenceHeader.setText(I18n.tr("Когда выключать микрофон (в стриминге)", "When to turn the microphone off (streaming)", "Cuándo apagar el micrófono (en directo)"));
        silenceHeader.setTextSize(16f);
        silenceHeader.setPadding(0, pad, 0, gap / 2);
        root.addView(silenceHeader);

        RadioGroup silenceGroup = new RadioGroup(this);
        RadioButton rbNever = new RadioButton(this);
        rbNever.setId(20);
        rbNever.setText(I18n.tr("Только по нажатию (долгая диктовка)", "Only when tapped (long dictation)", "Solo al pulsar (dictado largo)"));

        RadioButton rb3s = new RadioButton(this);
        rb3s.setId(21);
        rb3s.setText(I18n.tr("Через 3 сек молчания", "After 3 s of silence", "Tras 3 s de silencio"));

        RadioButton rb5s = new RadioButton(this);
        rb5s.setId(22);
        rb5s.setText(I18n.tr("Через 5 сек молчания", "After 5 s of silence", "Tras 5 s de silencio"));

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
        cbHold.setText(I18n.tr("Диктовка по зажатию (держи микрофон -> говори -> отпусти)", "Hold to dictate (hold the mic -> speak -> release)", "Mantener para dictar (mantén el micrófono -> habla -> suelta)"));
        cbHold.setPadding(0, gap, 0, gap);
        cbHold.setChecked(GigaAmVoiceConfig.isHoldToTalk(this));
        cbHold.setOnCheckedChangeListener((btn, checked) ->
                GigaAmVoiceConfig.setHoldToTalk(this, checked));
        root.addView(cbHold);

        CheckBox cbOverlay = new CheckBox(this);
        cbOverlay.setText(I18n.tr("Встроенная модалка диктовки (стабильная, без двойных вставок)", "Built-in dictation modal (stable, no duplicate text)", "Panel integrado de dictado (estable, sin duplicados)"));
        cbOverlay.setPadding(0, 0, 0, gap);
        cbOverlay.setChecked(GigaAmVoiceConfig.isVoiceOverlayEnabled(this));
        cbOverlay.setOnCheckedChangeListener((btn, checked) ->
                GigaAmVoiceConfig.setVoiceOverlayEnabled(this, checked));
        root.addView(cbOverlay);

        CheckBox cbSpaceRight = new CheckBox(this);
        cbSpaceRight.setText(I18n.tr("Диктовка по правой части пробела (удержание)", "Dictate by holding right side of spacebar", "Dictar manteniendo el lado derecho de la barra espaciadora"));
        cbSpaceRight.setPadding(0, 0, 0, gap);
        cbSpaceRight.setChecked(GigaAmVoiceConfig.isSpacebarRightVoiceEnabled(this));
        cbSpaceRight.setOnCheckedChangeListener((btn, checked) ->
                GigaAmVoiceConfig.setSpacebarRightVoiceEnabled(this, checked));
        root.addView(cbSpaceRight);

        CheckBox cbFilterHallucinations = new CheckBox(this);
        cbFilterHallucinations.setText(I18n.tr(
                "Фильтр фантомных слов (убирать Mm-hmm, Ohhh, Hmm)",
                "Hallucination text filter (drop Mm-hmm, Ohhh, Hmm)",
                "Filtro de palabras fantasma (quitar Mm-hmm, Ohhh, Hmm)"));
        cbFilterHallucinations.setPadding(0, 0, 0, gap);
        cbFilterHallucinations.setChecked(GigaAmVoiceConfig.isSilenceHallucinationFilterEnabled(this));
        cbFilterHallucinations.setOnCheckedChangeListener((btn, checked) ->
                GigaAmVoiceConfig.setSilenceHallucinationFilterEnabled(this, checked));
        root.addView(cbFilterHallucinations);

        int curVad = GigaAmVoiceConfig.getVadNoiseGateLevel(this);
        TextView vadLabel = new TextView(this);
        vadLabel.setText(formatVadLabel(curVad));
        vadLabel.setTextSize(14f);
        vadLabel.setPadding(0, gap / 2, 0, gap / 4);
        root.addView(vadLabel);

        android.widget.SeekBar vadSeek = new android.widget.SeekBar(this);
        vadSeek.setMax(10);
        vadSeek.setProgress(curVad);
        vadSeek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar seekBar, int progress, boolean fromUser) {
                vadLabel.setText(formatVadLabel(progress));
                if (fromUser) GigaAmVoiceConfig.setVadNoiseGateLevel(GigaAmSettingsActivity.this, progress);
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar seekBar) {}
        });
        root.addView(vadSeek);

        CheckBox cbAutoUk = new CheckBox(this);
        cbAutoUk.setText(I18n.tr("Автопереключение на украинский по раскладке клавиатуры", "Switch to Ukrainian automatically by keyboard layout", "Cambiar a ucraniano automáticamente según la distribución del teclado"));
        cbAutoUk.setPadding(0, 0, 0, gap);
        cbAutoUk.setChecked(GigaAmVoiceConfig.isAutoUkByLayout(this));
        cbAutoUk.setOnCheckedChangeListener((btn, checked) ->
                GigaAmVoiceConfig.setAutoUkByLayout(this, checked));

        cbSharedFolder = new CheckBox(this);
        cbSharedFolder.setText(I18n.tr(
                "Общая папка моделей (Download/GigaAM) — для Основной + Беты",
                "Shared model folder (Download/GigaAM) — share across Stable + Beta",
                "Carpeta compartida (Download/GigaAM) — para Stable + Beta"));
        cbSharedFolder.setPadding(0, pad, 0, gap / 4);
        cbSharedFolder.setChecked(GigaAmVoiceConfig.isUseSharedFolder(this));
        cbSharedFolder.setOnCheckedChangeListener((btn, checked) -> {
            GigaAmVoiceConfig.setUseSharedFolder(this, checked);
            if (checked && !GigaAmVoiceConfig.hasAllFilesAccess()) {
                requestAllFilesAccess();
            }
            refreshStatus();
        });
        root.addView(cbSharedFolder);

        sharedFolderHintView = new TextView(this);
        sharedFolderHintView.setTextSize(12f);
        sharedFolderHintView.setPadding(0, 0, 0, gap / 2);
        sharedFolderHintView.setOnClickListener(v -> {
            if (GigaAmVoiceConfig.isUseSharedFolder(this) && !GigaAmVoiceConfig.hasAllFilesAccess()) {
                requestAllFilesAccess();
            }
        });
        root.addView(sharedFolderHintView);

        btnMigratePrivate = new Button(this);
        btnMigratePrivate.setVisibility(View.GONE);
        configureWrapButton(btnMigratePrivate, 42);
        btnMigratePrivate.setOnClickListener(v -> startPrivateMigration());
        root.addView(btnMigratePrivate, wrapButtonLp(4, 4));

        statusView = new TextView(this);
        statusView.setPadding(0, gap / 2, 0, gap);
        root.addView(statusView);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        root.addView(progressBar);

        progressText = new TextView(this);
        progressText.setPadding(0, gap / 2, 0, gap / 2);
        progressText.setVisibility(View.GONE);
        root.addView(progressText);

        btnCancel = new Button(this);
        btnCancel.setText(I18n.tr("Отменить загрузку", "Cancel download", "Cancelar descarga"));
        ModUiStyle.styleDangerButton(btnCancel, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.RESET);
        configureWrapButton(btnCancel, 44);
        btnCancel.setVisibility(View.GONE);
        btnCancel.setOnClickListener(v -> cancelled.set(true));
        root.addView(btnCancel, wrapButtonLp(4, 6));

        btnDownloadOnnx = new Button(this);
        btnDownloadOnnx.setText(I18n.tr("Скачать GigaAM v4 (~247 МБ)", "Download GigaAM v4 (~247 MB)", "Descargar GigaAM v4 (~247 MB)"));
        ModUiStyle.stylePrimaryButton(btnDownloadOnnx, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.IMPORT);
        configureWrapButton(btnDownloadOnnx, 44);
        btnDownloadOnnx.setOnClickListener(v -> startOnnxDownload());
        root.addView(btnDownloadOnnx, wrapButtonLp(8, 0));

        btnDeleteOnnx = new Button(this);
        btnDeleteOnnx.setText(I18n.tr("Удалить GigaAM v4", "Delete GigaAM v4", "Eliminar GigaAM v4"));
        ModUiStyle.styleDangerButton(btnDeleteOnnx, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.DELETE);
        configureWrapButton(btnDeleteOnnx, 40);
        btnDeleteOnnx.setOnClickListener(v -> confirmDeleteModel(
                "GigaAM v4",
                GigaAmVoiceConfig.findModelDirectory(this),
                () -> GigaAmVoiceConfig.deleteOnnxModel(this)));
        root.addView(btnDeleteOnnx, wrapButtonLp(6, 0));

        btnDownloadGguf = new Button(this);
        btnDownloadGguf.setText(I18n.tr("Скачать GigaAM v4 Dev (~250 МБ)", "Download GigaAM v4 Dev (~250 MB)", "Descargar GigaAM v4 Dev (~250 MB)"));
        ModUiStyle.styleSecondaryButton(btnDownloadGguf, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.IMPORT);
        configureWrapButton(btnDownloadGguf, 44);
        btnDownloadGguf.setOnClickListener(v -> startGgufDownload());
        root.addView(btnDownloadGguf, wrapButtonLp(10, 0));

        btnDeleteGguf = new Button(this);
        btnDeleteGguf.setText(I18n.tr("Удалить GigaAM v4 Dev", "Delete GigaAM v4 Dev", "Eliminar GigaAM v4 Dev"));
        ModUiStyle.styleDangerButton(btnDeleteGguf, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.DELETE);
        configureWrapButton(btnDeleteGguf, 40);
        btnDeleteGguf.setOnClickListener(v -> confirmDeleteModel(
                "GigaAM v4 Dev",
                GigaAmVoiceConfig.findGgufModelFile(this),
                () -> GigaAmVoiceConfig.deleteGgufModel(this)));
        root.addView(btnDeleteGguf, wrapButtonLp(6, 0));

        btnMultilingualVariant = new Button(this);
        ModUiStyle.styleSecondaryButton(btnMultilingualVariant, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.GLOBE);
        configureWrapButton(btnMultilingualVariant, 42);
        btnMultilingualVariant.setOnClickListener(v -> showMultilingualVariantDialog());
        root.addView(btnMultilingualVariant, wrapButtonLp(10, 0));

        btnMultilingualLang = new Button(this);
        ModUiStyle.styleSecondaryButton(btnMultilingualLang, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.GLOBE);
        configureWrapButton(btnMultilingualLang, 42);
        btnMultilingualLang.setOnClickListener(v -> showMultilingualLangDialog());
        root.addView(btnMultilingualLang, wrapButtonLp(8, 0));

        btnDownloadMultilingual = new Button(this);
        btnDownloadMultilingual.setText(I18n.tr("Скачать GigaAM Multilingual v2 (Q4_K_M, ~445 МиБ)", "Download GigaAM Multilingual v2 (Q4_K_M, ~445 MiB)", "Descargar GigaAM Multilingual v2 (Q4_K_M, ~445 MiB)"));
        ModUiStyle.styleSecondaryButton(btnDownloadMultilingual, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.IMPORT);
        configureWrapButton(btnDownloadMultilingual, 44);
        btnDownloadMultilingual.setOnClickListener(v -> startMultilingualDownload());
        root.addView(btnDownloadMultilingual, wrapButtonLp(6, 0));

        btnDeleteMultilingual = new Button(this);
        btnDeleteMultilingual.setText(I18n.tr("Удалить GigaAM Multilingual v2", "Delete GigaAM Multilingual v2", "Eliminar GigaAM Multilingual v2"));
        ModUiStyle.styleDangerButton(btnDeleteMultilingual, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.DELETE);
        configureWrapButton(btnDeleteMultilingual, 40);
        btnDeleteMultilingual.setOnClickListener(v -> {
            String mv = GigaAmVoiceConfig.getMultilingualVariant(this);
            String ml = GigaAmVoiceConfig.getMultilingualVariantShortLabel(mv);
            confirmDeleteModel(
                    "GigaAM Multilingual v2 (" + ml + ")",
                    GigaAmVoiceConfig.findMultilingualLocation(this, mv),
                    () -> GigaAmVoiceConfig.deleteMultilingualVariant(this, mv));
        });
        root.addView(btnDeleteMultilingual, wrapButtonLp(6, 0));

        btnTinyAsrPack = new Button(this);
        ModUiStyle.styleSecondaryButton(btnTinyAsrPack, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.GLOBE);
        configureWrapButton(btnTinyAsrPack, 42);
        btnTinyAsrPack.setOnClickListener(v -> showTinyAsrPackDialog());
        root.addView(btnTinyAsrPack, wrapButtonLp(10, 0));

        btnDownloadTinyAsr = new Button(this);
        btnDownloadTinyAsr.setText(I18n.tr("Скачать TinyASR (~33 МБ)", "Download TinyASR (~33 MB)", "Descargar TinyASR (~33 MB)"));
        ModUiStyle.styleSecondaryButton(btnDownloadTinyAsr, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.IMPORT);
        configureWrapButton(btnDownloadTinyAsr, 44);
        btnDownloadTinyAsr.setOnClickListener(v -> startTinyAsrDownload());
        root.addView(btnDownloadTinyAsr, wrapButtonLp(6, 0));

        btnDeleteTinyAsr = new Button(this);
        btnDeleteTinyAsr.setText(I18n.tr("Удалить TinyASR", "Delete TinyASR", "Eliminar TinyASR"));
        ModUiStyle.styleDangerButton(btnDeleteTinyAsr, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.DELETE);
        configureWrapButton(btnDeleteTinyAsr, 40);
        btnDeleteTinyAsr.setOnClickListener(v -> confirmDeleteModel(
                "TinyASR",
                GigaAmVoiceConfig.findTinyAsrModelFile(this),
                () -> GigaAmVoiceConfig.deleteTinyAsrModel(this)));
        root.addView(btnDeleteTinyAsr, wrapButtonLp(6, 0));

        btnDownloadUk = new Button(this);
        btnDownloadUk.setText(I18n.tr("Скачать GigaAM Ukrainian (ONNX, ~225 МБ)", "Download GigaAM Ukrainian (ONNX, ~225 MB)", "Descargar GigaAM Ukrainian (ONNX, ~225 MB)"));
        ModUiStyle.styleSecondaryButton(btnDownloadUk, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.IMPORT);
        configureWrapButton(btnDownloadUk, 44);
        btnDownloadUk.setOnClickListener(v -> startUkrainianDownload());

        btnDeleteUk = new Button(this);
        btnDeleteUk.setText(I18n.tr("Удалить GigaAM Ukrainian", "Delete GigaAM Ukrainian", "Eliminar GigaAM Ukrainian"));
        ModUiStyle.styleDangerButton(btnDeleteUk, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.DELETE);
        configureWrapButton(btnDeleteUk, 40);
        btnDeleteUk.setOnClickListener(v -> confirmDeleteModel(
                "GigaAM Ukrainian (ONNX)",
                GigaAmVoiceConfig.findUkrainianModelDirectory(this),
                () -> GigaAmVoiceConfig.deleteUkrainianModel(this)));

        if (GigaAmVoiceConfig.hasUkrainian()) {
            boolean startExpanded = GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(cur);
            Button ukSpoilerToggle = new Button(this);
            ModUiStyle.styleSecondaryButton(ukSpoilerToggle, this, 12);
            configureWrapButton(ukSpoilerToggle, 42);
            LinearLayout.LayoutParams spLp = wrapButtonLp(14, 0);

            LinearLayout ukSpoilerBody = new LinearLayout(this);
            ukSpoilerBody.setOrientation(LinearLayout.VERTICAL);
            ukSpoilerBody.setPadding(ModUiStyle.dp(this, 8), ModUiStyle.dp(this, 6), ModUiStyle.dp(this, 8), ModUiStyle.dp(this, 6));
            ukSpoilerBody.setVisibility(startExpanded ? View.VISIBLE : View.GONE);

            ukSpoilerToggle.setText((startExpanded ? "▾ " : "▸ ") + I18n.tr(
                    "GigaAM Ukrainian (украинская модель)",
                    "GigaAM Ukrainian (Ukrainian model)",
                    "GigaAM Ukrainian (modelo ucraniano)"));
            ukSpoilerToggle.setOnClickListener(v -> {
                boolean nowOpen = ukSpoilerBody.getVisibility() != View.VISIBLE;
                ukSpoilerBody.setVisibility(nowOpen ? View.VISIBLE : View.GONE);
                ukSpoilerToggle.setText((nowOpen ? "▾ " : "▸ ") + I18n.tr(
                        "GigaAM Ukrainian (украинская модель)",
                        "GigaAM Ukrainian (Ukrainian model)",
                        "GigaAM Ukrainian (modelo ucraniano)"));
            });

            ukUseCheck = new CheckBox(this);
            ukUseCheck.setText(I18n.tr(
                    "Использовать GigaAM Ukrainian как основной движок",
                    "Use GigaAM Ukrainian as primary engine",
                    "Usar GigaAM Ukrainian como motor principal"));
            ukUseCheck.setPadding(0, 0, 0, gap);
            ukUseCheck.setChecked(GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(cur));
            ukUseCheck.setOnCheckedChangeListener((btn, checked) -> {
                if (checked) {
                    group.clearCheck();
                    GigaAmVoiceConfig.setEngine(this, GigaAmVoiceConfig.ENGINE_UKRAINIAN);
                    punctuation.setText(punctuationStatus(4));
                } else if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(GigaAmVoiceConfig.getEngine(this))) {
                    group.check(1);
                    GigaAmVoiceConfig.setEngine(this, GigaAmVoiceConfig.ENGINE_GIGAAM);
                    punctuation.setText(punctuationStatus(1));
                }
            });
            ukSpoilerBody.addView(ukUseCheck);
            ukSpoilerBody.addView(cbAutoUk);

            ukStatusView = new TextView(this);
            ukStatusView.setPadding(0, gap / 2, 0, gap / 2);
            ukSpoilerBody.addView(ukStatusView);

            ukSpoilerBody.addView(btnDownloadUk, wrapButtonLp(4, 0));
            ukSpoilerBody.addView(btnDeleteUk, wrapButtonLp(6, 0));

            root.addView(ukSpoilerToggle, spLp);
            root.addView(ukSpoilerBody);
        }

        refreshStatus();
        setContentView(outer);
        setActionBar(toolbar);
        ActionBar bar = getActionBar();
        if (bar != null) {
            bar.setTitle(title);
            bar.setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        outer.requestApplyInsets();
    }

    private String formatVadLabel(int level) {
        String hint;
        if (level == 0) hint = I18n.tr("выкл · макс. чувствительность", "off · max sensitivity", "apagado · máx. sensibilidad");
        else if (level <= 3) hint = I18n.tr("мягкий", "gentle", "suave");
        else if (level <= 6) hint = I18n.tr("средний", "medium", "medio");
        else hint = I18n.tr("сильное шумоподавление", "strong noise gate", "fuerte");
        return I18n.tr("Порог шума микрофона (VAD): ", "Mic noise gate (VAD): ", "Umbral de ruido (VAD): ")
                + level + "/10 (" + hint + ")";
    }

    private LinearLayout.LayoutParams wrapButtonLp(int topDp, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topDp);
        lp.bottomMargin = dp(bottomDp);
        return lp;
    }

    private void configureWrapButton(Button btn, int minHeightDp) {
        btn.setSingleLine(false);
        btn.setMinHeight(dp(minHeightDp));
        btn.setMinimumHeight(dp(minHeightDp));
        btn.setPadding(dp(14), dp(9), dp(14), dp(9));
    }

    private int dp(int value) {
        return ModUiStyle.dp(this, value);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (statusView != null) {
            refreshStatus();
        }
    }

    @Override
    protected void onDestroy() {
        cancelled.set(true);
        super.onDestroy();
    }

    private void requestAllFilesAccess() {
        if (Build.VERSION.SDK_INT < 30) return;
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Throwable t) {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
            } catch (Throwable ignored) {
                Toast.makeText(this,
                        I18n.tr("Выдайте доступ ко всем файлам в настройках приложения",
                                "Grant All Files Access in app settings",
                                "Concede acceso a todos los archivos en ajustes"),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void confirmDeleteModel(String modelName, File location, java.util.concurrent.Callable<Boolean> action) {
        if (location == null || downloading.get()) return;
        String where = GigaAmVoiceConfig.isInPrivateAppDir(this, location)
                ? I18n.tr("папка приложения", "app folder", "carpeta de la app")
                : location.getAbsolutePath();
        new AlertDialog.Builder(this)
                .setTitle(I18n.tr("Удалить модель?", "Delete model?", "¿Eliminar modelo?"))
                .setMessage(modelName + "\n(" + where + ")")
                .setPositiveButton(I18n.tr("Удалить", "Delete", "Eliminar"), (d, w) -> {
                    boolean ok = false;
                    try {
                        ok = Boolean.TRUE.equals(action.call());
                    } catch (Throwable ignored) {}
                    Toast.makeText(this,
                            ok ? I18n.tr("Модель удалена", "Model deleted", "Modelo eliminado")
                               : I18n.tr("Не удалось удалить файлы модели", "Failed to delete model files", "No se pudieron eliminar los archivos"),
                            Toast.LENGTH_SHORT).show();
                    refreshStatus();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private String formatModelStatus(File location) {
        if (location == null) {
            return I18n.tr("не скачана", "not downloaded", "no descargado");
        }
        String scope = GigaAmVoiceConfig.isInPrivateAppDir(this, location)
                ? I18n.tr("папка приложения", "app folder", "app")
                : I18n.tr("общая: Download/GigaAM", "shared: Download/GigaAM", "compartida: Download/GigaAM");
        return I18n.tr("установлена", "installed", "instalado") + " (" + scope + ")";
    }

    static String punctuationStatus(int id) {
        switch (id) {
            case 4: return I18n.tr("Пунктуация: недоступна в украинской модели CTC", "Punctuation: unavailable in Ukrainian CTC", "Puntuación: no disponible en CTC ucraniano");
            case 2: return I18n.tr("Пунктуация: автоматическая в GigaAM v4 Dev", "Punctuation: automatic in GigaAM v4 Dev", "Puntuación: automática en GigaAM v4 Dev");
            case 9: return I18n.tr("Пунктуация: автоматическая, 21 язык с автоопределением (RU, EN, UZ, KK, DE, FR, ES и др.)", "Punctuation: automatic, 21 languages with auto-detect (RU, EN, UZ, KK, DE, FR, ES, etc.)", "Puntuación: automática, 21 idiomas con autodetección (RU, EN, UZ, KK, DE, FR, ES, etc.)");
            case 8: return I18n.tr("TinyASR (Telegram): ~32 МБ, сверхбыстрый офлайн с пунктуацией и Silero VAD", "TinyASR (Telegram): ~32 MB, ultra-fast offline with punctuation & Silero VAD", "TinyASR (Telegram): ~32 MB, ultra rápido sin conexión con puntuación");
            case 5: return I18n.tr("Облако Deepgram Nova-3: 30+ языков, автопунктуация (нужен API-ключ)", "Cloud Deepgram Nova-3: 30+ languages, auto-punctuation (API key required)", "Nube Deepgram Nova-3: 30+ idiomas, puntuación automática (requiere clave API)");
            case 6: return I18n.tr("Облако Groq Whisper v3 Turbo: 90+ языков, очень быстрый (нужен API-ключ)", "Cloud Groq Whisper v3 Turbo: 90+ languages, ultra-fast (API key required)", "Nube Groq Whisper v3 Turbo: 90+ idiomas, muy rápido (requiere clave API)");
            case 7: return I18n.tr("Облако ElevenLabs Scribe v2: 90+ языков, высокая точность (нужен API-ключ)", "Cloud ElevenLabs Scribe v2: 90+ languages, high accuracy (API key required)", "Nube ElevenLabs Scribe v2: 90+ idiomas, alta precisión (requiere clave API)");
            case 3: return I18n.tr("Пунктуация: зависит от системного движка", "Punctuation: depends on the system engine", "Puntuación: depende del motor del sistema");
            default: return I18n.tr("Пунктуация: автоматическая в GigaAM v4 (RU/EN)", "Punctuation: automatic in GigaAM v4 (RU/EN)", "Puntuación: automática en GigaAM v4 (RU/EN)");
        }
    }

    private void showCloudKeysDialog() {
        ScrollView sv = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(4));
        sv.addView(box);

        EditText dgKey = makeKeyInput("Deepgram API Key", GigaAmVoiceConfig.getDeepgramApiKey(this));
        EditText gqKey = makeKeyInput("Groq API Key", GigaAmVoiceConfig.getGroqApiKey(this));
        EditText elKey = makeKeyInput("ElevenLabs API Key", GigaAmVoiceConfig.getElevenLabsApiKey(this));

        addCloudKeyRow(box, "Deepgram (Nova-3)", GigaAmVoiceConfig.ENGINE_DEEPGRAM, dgKey);
        addCloudKeyRow(box, "Groq (Whisper Large v3 Turbo)", GigaAmVoiceConfig.ENGINE_GROQ, gqKey);
        addCloudKeyRow(box, "ElevenLabs (Scribe v2)", GigaAmVoiceConfig.ENGINE_ELEVENLABS, elKey);

        CheckBox showKeys = new CheckBox(this);
        showKeys.setText(I18n.tr("Показать ключи", "Show keys", "Mostrar claves"));
        showKeys.setOnCheckedChangeListener((b, visible) -> {
            int type = InputType.TYPE_CLASS_TEXT
                    | (visible ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD : InputType.TYPE_TEXT_VARIATION_PASSWORD);
            dgKey.setInputType(type);
            gqKey.setInputType(type);
            elKey.setInputType(type);
            dgKey.setSelection(dgKey.getText().length());
            gqKey.setSelection(gqKey.getText().length());
            elKey.setSelection(elKey.getText().length());
        });
        box.addView(showKeys);

        new AlertDialog.Builder(this)
                .setTitle(I18n.tr("Облачные API-ключи", "Cloud API keys", "Claves API en la nube"))
                .setView(sv)
                .setPositiveButton(I18n.tr("Сохранить", "Save", "Guardar"), (d, w) -> {
                    GigaAmVoiceConfig.setDeepgramApiKey(this, dgKey.getText().toString().trim());
                    GigaAmVoiceConfig.setGroqApiKey(this, gqKey.getText().toString().trim());
                    GigaAmVoiceConfig.setElevenLabsApiKey(this, elKey.getText().toString().trim());
                    refreshStatus();
                    Toast.makeText(this, I18n.tr("API-ключи сохранены", "API keys saved", "Claves API guardadas"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void showCloudLanguageDialog() {
        String current = GigaAmVoiceConfig.getCloudLanguage(this);
        String[] labels = new String[CLOUD_LANGUAGES.length];
        int checked = 0;
        for (int i = 0; i < CLOUD_LANGUAGES.length; i++) {
            labels[i] = I18n.tr(CLOUD_LANGUAGES[i][1], CLOUD_LANGUAGES[i][2], CLOUD_LANGUAGES[i][3]);
            if (CLOUD_LANGUAGES[i][0].equals(current)) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(I18n.tr("Язык облачной диктовки", "Cloud dictation language", "Idioma del dictado en la nube"))
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    GigaAmVoiceConfig.setCloudLanguage(this, CLOUD_LANGUAGES[which][0]);
                    refreshStatus();
                    d.dismiss();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void addCloudKeyRow(LinearLayout parent, String label, String engine, EditText keyInput) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        headerLp.topMargin = dp(8);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(13f);
        header.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button pingBtn = new Button(this);
        pingBtn.setText(I18n.tr("Пинг", "Ping", "Ping"));
        pingBtn.setAllCaps(false);
        pingBtn.setTextSize(12f);
        pingBtn.setMinWidth(0);
        pingBtn.setMinimumWidth(0);
        pingBtn.setMinHeight(dp(30));
        pingBtn.setMinimumHeight(dp(30));
        pingBtn.setPadding(dp(12), dp(2), dp(12), dp(2));
        ModUiStyle.styleSecondaryButton(pingBtn, this, 8, app.morphe.extension.swiftkey.ModUiIcons.Icon.SEARCH);
        header.addView(pingBtn);

        TextView pingStatus = new TextView(this);
        pingStatus.setTextSize(12f);
        pingStatus.setPadding(dp(2), 0, dp(2), dp(4));
        pingStatus.setVisibility(View.GONE);

        pingBtn.setOnClickListener(v -> {
            String key = keyInput.getText().toString().trim();
            pingBtn.setEnabled(false);
            pingStatus.setVisibility(View.VISIBLE);
            pingStatus.setTextColor(0xFF9E9E9E);
            pingStatus.setText(I18n.tr("Проверка...", "Pinging...", "Probando..."));
            new Thread(() -> {
                CloudAsrClient.PingResult res = CloudAsrClient.ping(engine, key);
                mainHandler.post(() -> {
                    pingBtn.setEnabled(true);
                    pingStatus.setTextColor(res.ok ? 0xFF4CAF50 : 0xFFEF5350);
                    pingStatus.setText((res.ok ? "✓ " : "✗ ") + res.message);
                });
            }, "cloud-ping-" + engine).start();
        });

        parent.addView(header, headerLp);
        parent.addView(keyInput);
        parent.addView(pingStatus);
    }

    private TextView makeFieldLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(13f);
        tv.setPadding(0, dp(8), 0, dp(2));
        return tv;
    }

    private EditText makeKeyInput(String hint, String value) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        et.setText(value == null ? "" : value);
        return et;
    }

    private String cloudLanguageLabel(String code) {
        for (String[] row : CLOUD_LANGUAGES) {
            if (row[0].equals(code)) {
                return I18n.tr(row[1], row[2], row[3]);
            }
        }
        return code;
    }

    private void refreshStatus() {
        if (conflictBannerHost != null) {
            conflictBannerHost.removeAllViews();
            java.util.List<String> warnings =
                    app.morphe.extension.swiftkey.mods.settings.SwiftKeyConflictDetector.forGigaAmVoice(this);
            if (warnings.isEmpty()) {
                conflictBannerHost.setVisibility(View.GONE);
            } else {
                conflictBannerHost.addView(ModUiStyle.warningBanner(this, warnings));
                conflictBannerHost.setVisibility(View.VISIBLE);
            }
        }
        if (engineNotReadyBanner != null) {
            if (GigaAmVoiceConfig.isCustomEngineSelected(this) && !GigaAmVoiceConfig.isSelectedModelReady(this)) {
                String eng = GigaAmVoiceConfig.getEngine(this);
                String name = GigaAmVoiceConfig.getEngineDisplayName(eng);
                if (GigaAmVoiceConfig.isCloudEngine(eng)) {
                    engineNotReadyBanner.setText(I18n.tr(
                            "⚠ Не задан API-ключ " + name + " — нажмите здесь, чтобы указать ключ (пока используется системный ввод)",
                            "⚠ " + name + " API key not set — tap here to configure (system input used until then)",
                            "⚠ Falta la clave API de " + name + " — pulsa aquí para configurarla"));
                } else {
                    engineNotReadyBanner.setText(I18n.tr(
                            "⚠ Модель " + name + " не скачана — нажмите здесь, чтобы перейти к загрузке (пока используется системный ввод)",
                            "⚠ " + name + " model not downloaded — tap here to download (system input used until then)",
                            "⚠ Modelo " + name + " no descargado — pulsa aquí para descargarlo"));
                }
                engineNotReadyBanner.setVisibility(View.VISIBLE);
            } else {
                engineNotReadyBanner.setVisibility(View.GONE);
            }
        }
        String setLabel = I18n.tr("задан", "set", "configurada");
        String unsetLabel = I18n.tr("не задан", "not set", "sin configurar");
        boolean hasDg = !GigaAmVoiceConfig.getDeepgramApiKey(this).isEmpty();
        boolean hasGq = !GigaAmVoiceConfig.getGroqApiKey(this).isEmpty();
        boolean hasEl = !GigaAmVoiceConfig.getElevenLabsApiKey(this).isEmpty();
        if (cloudStatusView != null) {
            cloudStatusView.setText(
                    "Deepgram: " + (hasDg ? setLabel : unsetLabel)
                            + "  |  Groq: " + (hasGq ? setLabel : unsetLabel)
                            + "\nElevenLabs: " + (hasEl ? setLabel : unsetLabel)
            );
        }
        if (btnCloudLang != null) {
            String lang = GigaAmVoiceConfig.getCloudLanguage(this);
            btnCloudLang.setText(I18n.tr("Язык облака: ", "Cloud language: ", "Idioma nube: ") + cloudLanguageLabel(lang));
        }
        boolean sharedOn = GigaAmVoiceConfig.isUseSharedFolder(this);
        boolean hasAccess = GigaAmVoiceConfig.hasAllFilesAccess();
        if (sharedFolderHintView != null) {
            if (!sharedOn) {
                sharedFolderHintView.setText(I18n.tr(
                        "Выкл: модель хранится в приватной папке этой сборки.",
                        "Off: model is stored in this build's private folder.",
                        "Desactivado: el modelo se guarda en la carpeta privada."));
            } else if (hasAccess) {
                sharedFolderHintView.setText(I18n.tr(
                        "Доступ есть: загрузки и поиск идут через Download/GigaAM (одна копия на все сборки).",
                        "Access granted: downloads and lookup use Download/GigaAM (one copy across all builds).",
                        "Acceso concedido: descargas y búsqueda usan Download/GigaAM."));
            } else {
                sharedFolderHintView.setText(I18n.tr(
                        "Нужен доступ ко всем файлам — нажмите здесь, чтобы выдать разрешение.",
                        "All Files Access required — tap here to grant permission.",
                        "Se requiere acceso a todos los archivos — pulsa aquí para concederlo."));
            }
        }
        File onnxDir = GigaAmVoiceConfig.findModelDirectory(this);
        File ggufFile = GigaAmVoiceConfig.findGgufModelFile(this);
        String multiVariant = GigaAmVoiceConfig.getMultilingualVariant(this);
        String multiLabel = GigaAmVoiceConfig.getMultilingualVariantShortLabel(multiVariant);
        File multiLoc = GigaAmVoiceConfig.findMultilingualLocation(this, multiVariant);
        String multiSizeHint = GigaAmVoiceConfig.MULTILINGUAL_VARIANT_Q8.equals(multiVariant)
                ? I18n.tr("~795 МиБ", "~795 MiB", "~795 MiB")
                : (GigaAmVoiceConfig.MULTILINGUAL_VARIANT_ONNX.equals(multiVariant)
                ? I18n.tr("~757 МБ", "~757 MB", "~757 MB")
                : I18n.tr("~445 МиБ", "~445 MiB", "~445 MiB"));
        File tinyModel = GigaAmVoiceConfig.isTinyAsrReady(this) ? GigaAmVoiceConfig.findTinyAsrModelFile(this) : null;
        File ukDir = GigaAmVoiceConfig.findUkrainianModelDirectory(this);
        String tinyPack = GigaAmVoiceConfig.getTinyAsrPack(this);
        String tinyLang = GigaAmVoiceConfig.getTinyAsrLang(this);
        statusView.setText(
                "GigaAM v4: " + formatModelStatus(onnxDir)
                        + "\nGigaAM v4 Dev: " + formatModelStatus(ggufFile)
                        + "\nGigaAM Multilingual v2 (" + multiLabel + "): " + formatModelStatus(multiLoc)
                        + "\nTinyASR (" + tinyPack + "): " + formatModelStatus(tinyModel)
        );
        if (btnTinyAsrPack != null) {
            btnTinyAsrPack.setText(I18n.tr(
                    "TinyASR пак/язык: " + tinyPack + " · " + tinyLang.toUpperCase(),
                    "TinyASR pack/lang: " + tinyPack + " · " + tinyLang.toUpperCase(),
                    "TinyASR paquete/idioma: " + tinyPack + " · " + tinyLang.toUpperCase()));
        }
        if (ukStatusView != null) {
            ukStatusView.setText("ONNX GigaAM Ukrainian: " + formatModelStatus(ukDir));
        }
        btnDownloadOnnx.setText(onnxDir != null
                ? I18n.tr("Переустановить GigaAM v4 (~247 МБ)", "Reinstall GigaAM v4 (~247 MB)", "Reinstalar GigaAM v4 (~247 MB)")
                : I18n.tr("Скачать GigaAM v4 (~247 МБ)", "Download GigaAM v4 (~247 MB)", "Descargar GigaAM v4 (~247 MB)"));
        btnDownloadGguf.setText(ggufFile != null
                ? I18n.tr("Переустановить GigaAM v4 Dev (~250 МБ)", "Reinstall GigaAM v4 Dev (~250 MB)", "Reinstalar GigaAM v4 Dev (~250 MB)")
                : I18n.tr("Скачать GigaAM v4 Dev (~250 МБ)", "Download GigaAM v4 Dev (~250 MB)", "Descargar GigaAM v4 Dev (~250 MB)"));
        if (btnMultilingualVariant != null) {
            btnMultilingualVariant.setText(I18n.tr(
                    "Вариант Multilingual v2: " + multiLabel + " (" + multiSizeHint + ")",
                    "Multilingual v2 variant: " + multiLabel + " (" + multiSizeHint + ")",
                    "Variante Multilingual v2: " + multiLabel + " (" + multiSizeHint + ")"));
        }
        boolean multiIsGguf = GigaAmVoiceConfig.isMultilingualGgufVariant(multiVariant);
        if (btnMultilingualLang != null) {
            if (multiIsGguf) {
                String multiLangLabel = GigaAmVoiceConfig.getMultilingualLangDisplayLabel(
                        GigaAmVoiceConfig.getMultilingualLang(this));
                btnMultilingualLang.setText(I18n.tr(
                        "Язык Multilingual v2: " + multiLangLabel,
                        "Multilingual v2 language: " + multiLangLabel,
                        "Idioma Multilingual v2: " + multiLangLabel));
                btnMultilingualLang.setAlpha(1.0f);
            } else {
                btnMultilingualLang.setText(I18n.tr(
                        "Язык Multilingual v2: только авто (ONNX)",
                        "Multilingual v2 language: auto only (ONNX)",
                        "Idioma Multilingual v2: solo auto (ONNX)"));
                btnMultilingualLang.setAlpha(0.55f);
            }
        }
        if (btnDownloadMultilingual != null) {
            btnDownloadMultilingual.setText(multiLoc != null
                    ? I18n.tr("Переустановить Multilingual v2 (" + multiLabel + ", " + multiSizeHint + ")", "Reinstall Multilingual v2 (" + multiLabel + ", " + multiSizeHint + ")", "Reinstalar Multilingual v2 (" + multiLabel + ", " + multiSizeHint + ")")
                    : I18n.tr("Скачать Multilingual v2 (" + multiLabel + ", " + multiSizeHint + ")", "Download Multilingual v2 (" + multiLabel + ", " + multiSizeHint + ")", "Descargar Multilingual v2 (" + multiLabel + ", " + multiSizeHint + ")"));
        }
        if (btnDownloadTinyAsr != null) {
            btnDownloadTinyAsr.setText(tinyModel != null
                    ? I18n.tr("Переустановить TinyASR (" + tinyPack + ", ~33 МБ)", "Reinstall TinyASR (" + tinyPack + ", ~33 MB)", "Reinstalar TinyASR (" + tinyPack + ", ~33 MB)")
                    : I18n.tr("Скачать TinyASR (" + tinyPack + ", ~33 МБ)", "Download TinyASR (" + tinyPack + ", ~33 MB)", "Descargar TinyASR (" + tinyPack + ", ~33 MB)"));
        }
        btnDownloadUk.setText(ukDir != null
                ? I18n.tr("Переустановить GigaAM Ukrainian (ONNX, ~225 МБ)", "Reinstall GigaAM Ukrainian (ONNX, ~225 MB)", "Reinstalar GigaAM Ukrainian (ONNX, ~225 MB)")
                : I18n.tr("Скачать GigaAM Ukrainian (ONNX, ~225 МБ)", "Download GigaAM Ukrainian (ONNX, ~225 MB)", "Descargar GigaAM Ukrainian (ONNX, ~225 MB)"));
        boolean busy = downloading.get();
        btnDownloadOnnx.setEnabled(!busy);
        btnDownloadGguf.setEnabled(!busy);
        if (btnMultilingualVariant != null) btnMultilingualVariant.setEnabled(!busy);
        if (btnMultilingualLang != null) btnMultilingualLang.setEnabled(!busy && multiIsGguf);
        if (btnDownloadMultilingual != null) btnDownloadMultilingual.setEnabled(!busy);
        if (btnDownloadTinyAsr != null) btnDownloadTinyAsr.setEnabled(!busy);
        btnDownloadUk.setEnabled(!busy);
        if (btnMigratePrivate != null) {
            boolean showMigrate = sharedOn && hasAccess && GigaAmVoiceConfig.hasPrivateModels(this);
            btnMigratePrivate.setVisibility(showMigrate ? View.VISIBLE : View.GONE);
            if (showMigrate) {
                long mb = Math.max(1L, Math.round(GigaAmVoiceConfig.privateModelsBytes(this) / 1048576.0));
                boolean dupOnly = GigaAmVoiceConfig.allPrivateModelsExistInShared(this);
                if (dupOnly) {
                    btnMigratePrivate.setText(I18n.tr(
                            "Очистить дубль в папке приложения (~" + mb + " МБ)",
                            "Clean duplicate in app folder (~" + mb + " MB)",
                            "Limpiar duplicado en la app (~" + mb + " MB)"));
                    ModUiStyle.styleDangerButton(btnMigratePrivate, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.DELETE);
                } else {
                    btnMigratePrivate.setText(I18n.tr(
                            "Перенести в Download/GigaAM (~" + mb + " МБ)",
                            "Move to Download/GigaAM (~" + mb + " MB)",
                            "Mover a Download/GigaAM (~" + mb + " MB)"));
                    ModUiStyle.styleSecondaryButton(btnMigratePrivate, this, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.ARCHIVE);
                }
                configureWrapButton(btnMigratePrivate, 42);
                btnMigratePrivate.setEnabled(!busy);
            }
        }
        if (btnDeleteOnnx != null) {
            btnDeleteOnnx.setVisibility(onnxDir != null ? View.VISIBLE : View.GONE);
            btnDeleteOnnx.setEnabled(!busy);
        }
        if (btnDeleteGguf != null) {
            btnDeleteGguf.setVisibility(ggufFile != null ? View.VISIBLE : View.GONE);
            btnDeleteGguf.setEnabled(!busy);
        }
        if (btnDeleteMultilingual != null) {
            btnDeleteMultilingual.setVisibility(multiLoc != null ? View.VISIBLE : View.GONE);
            btnDeleteMultilingual.setText(I18n.tr(
                    "Удалить Multilingual v2 (" + multiLabel + ")",
                    "Delete Multilingual v2 (" + multiLabel + ")",
                    "Eliminar Multilingual v2 (" + multiLabel + ")"));
            btnDeleteMultilingual.setEnabled(!busy);
        }
        if (btnDeleteTinyAsr != null) {
            btnDeleteTinyAsr.setVisibility(tinyModel != null ? View.VISIBLE : View.GONE);
            btnDeleteTinyAsr.setEnabled(!busy);
        }
        if (btnDeleteUk != null) {
            btnDeleteUk.setVisibility(ukDir != null ? View.VISIBLE : View.GONE);
            btnDeleteUk.setEnabled(!busy);
        }
        btnCancel.setVisibility(busy ? View.VISIBLE : View.GONE);
    }

    private void scrollToSelectedEngineAction() {
        String eng = GigaAmVoiceConfig.getEngine(this);
        if (GigaAmVoiceConfig.isCloudEngine(eng)) {
            showCloudKeysDialog();
            return;
        }
        View target = btnDownloadOnnx;
        if (GigaAmVoiceConfig.ENGINE_MULTILINGUAL.equals(eng) && btnDownloadMultilingual != null) {
            target = btnDownloadMultilingual;
        } else if (GigaAmVoiceConfig.ENGINE_TINYASR.equals(eng) && btnDownloadTinyAsr != null) {
            target = btnDownloadTinyAsr;
        } else if (GigaAmVoiceConfig.ENGINE_GGUF.equals(eng) && btnDownloadGguf != null) {
            target = btnDownloadGguf;
        }
        scrollToView(target);
    }

    private void scrollToView(View v) {
        if (mainScroll == null || v == null) return;
        mainScroll.post(() -> {
            int y = Math.max(0, v.getTop() - dp(32));
            mainScroll.smoothScrollTo(0, y);
        });
    }

    private void startPrivateMigration() {
        if (!downloading.compareAndSet(false, true)) return;
        final boolean dupOnly = GigaAmVoiceConfig.allPrivateModelsExistInShared(this);
        setProgressUi(false, 0, dupOnly
                ? I18n.tr("Очистка дубля...", "Cleaning duplicate...", "Limpiando duplicado...")
                : I18n.tr("Перенос модели в Download/GigaAM...", "Moving model to Download/GigaAM...", "Moviendo modelo a Download/GigaAM..."));
        refreshStatus();
        new Thread(() -> {
            try {
                int count = GigaAmVoiceConfig.migrateOrCleanPrivateModelsToShared(GigaAmSettingsActivity.this);
                mainHandler.post(() -> {
                    downloading.set(false);
                    String msg = dupOnly
                            ? I18n.tr("Дубль в папке приложения удалён", "Duplicate in app folder removed", "Duplicado eliminado")
                            : I18n.tr("Перенесено в Download/GigaAM (моделей: " + count + ")",
                                    "Moved to Download/GigaAM (models: " + count + ")",
                                    "Movido a Download/GigaAM (modelos: " + count + ")");
                    setProgressUi(false, 100, msg);
                    Toast.makeText(GigaAmSettingsActivity.this, msg, Toast.LENGTH_SHORT).show();
                    refreshStatus();
                });
            } catch (Throwable t) {
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 0, I18n.tr("Ошибка переноса: ", "Move failed: ", "Error al mover: ") + t.getMessage());
                    refreshStatus();
                });
            }
        }, "gigaam-migrate").start();
    }

    private void startOnnxDownload() {
        if (!downloading.compareAndSet(false, true)) return;
        cancelled.set(false);
        setProgressUi(true, 0, I18n.tr("Загрузка GigaAM v4...", "Downloading GigaAM v4...", "Descargando GigaAM v4..."));
        scrollToView(statusView);
        new Thread(() -> {
            File targetDir = GigaAmVoiceConfig.getTargetOnnxDir(GigaAmSettingsActivity.this);
            if (!targetDir.exists()) targetDir.mkdirs();
            try {
                for (int i = 0; i < ONNX_FILES.length; i++) {
                    if (cancelled.get()) throw new RuntimeException(I18n.tr("Отменено пользователем", "Cancelled by the user", "Cancelado por el usuario"));
                    String name = ONNX_FILES[i];
                    File outFile = new File(targetDir, name);
                    final int idx = i + 1;
                    downloadUrlToFile(ONNX_BASE_URL + name, outFile, (done, total) -> {
                        int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                        String mb = String.format(I18n.tr("%.1f / %.1f МБ", "%.1f / %.1f MB", "%.1f / %.1f MB"), done / 1048576f, Math.max(total, 1) / 1048576f);
                        setProgressUi(true, pct, "ONNX [" + idx + "/" + ONNX_FILES.length + "] " + name + " (" + mb + ")");
                    });
                }
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 100, I18n.tr("GigaAM v4 успешно скачана!", "GigaAM v4 downloaded!", "¡GigaAM v4 descargado!"));
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            } catch (Throwable t) {
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 0, I18n.tr("Ошибка загрузки ONNX: ", "ONNX download failed: ", "Error al descargar ONNX: ") + t.getMessage());
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            }
        }, "gigaam-onnx-dl").start();
    }

    private void showMultilingualVariantDialog() {
        final String[] variants = {
                GigaAmVoiceConfig.MULTILINGUAL_VARIANT_Q4,
                GigaAmVoiceConfig.MULTILINGUAL_VARIANT_Q8,
                GigaAmVoiceConfig.MULTILINGUAL_VARIANT_ONNX
        };
        String cur = GigaAmVoiceConfig.getMultilingualVariant(this);
        int checked = 0;
        String[] labels = new String[variants.length];
        for (int i = 0; i < variants.length; i++) {
            if (variants[i].equals(cur)) checked = i;
            boolean ready = GigaAmVoiceConfig.isMultilingualVariantReady(this, variants[i]);
            String mark = ready ? " [✓]" : "";
            if (GigaAmVoiceConfig.MULTILINGUAL_VARIANT_Q4.equals(variants[i])) {
                labels[i] = I18n.tr(
                        "Q4_K_M (~445 МиБ) — оптимально, WER 4.64%" + mark,
                        "Q4_K_M (~445 MiB) — best for phones, WER 4.64%" + mark,
                        "Q4_K_M (~445 MiB) — óptimo, WER 4.64%" + mark);
            } else if (GigaAmVoiceConfig.MULTILINGUAL_VARIANT_Q8.equals(variants[i])) {
                labels[i] = I18n.tr(
                        "Q8_0 (~795 МиБ) — макс. точность, больше ОЗУ" + mark,
                        "Q8_0 (~795 MiB) — max accuracy, heavier RAM" + mark,
                        "Q8_0 (~795 MiB) — máx. precisión, más RAM" + mark);
            } else {
                labels[i] = I18n.tr(
                        "ONNX INT8 (~757 МБ) — sherpa-onnx (4 файла)" + mark,
                        "ONNX INT8 (~757 MB) — sherpa-onnx (4 files)" + mark,
                        "ONNX INT8 (~757 MB) — sherpa-onnx (4 archivos)" + mark);
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(I18n.tr("Вариант GigaAM Multilingual v2", "GigaAM Multilingual v2 variant", "Variante GigaAM Multilingual v2"))
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    GigaAmVoiceConfig.setMultilingualVariant(this, variants[which]);
                    dialog.dismiss();
                    refreshStatus();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void showMultilingualLangDialog() {
        String[] codes = GigaAmVoiceConfig.MULTILINGUAL_LANG_CODES;
        String[] nativeLabels = GigaAmVoiceConfig.MULTILINGUAL_LANG_LABELS;
        final String[] values = new String[codes.length + 1];
        final String[] labels = new String[codes.length + 1];
        values[0] = GigaAmVoiceConfig.MULTILINGUAL_LANG_AUTO;
        labels[0] = GigaAmVoiceConfig.getMultilingualLangDisplayLabel(GigaAmVoiceConfig.MULTILINGUAL_LANG_AUTO);
        String cur = GigaAmVoiceConfig.getMultilingualLang(this);
        int checked = 0;
        for (int i = 0; i < codes.length; i++) {
            values[i + 1] = codes[i];
            labels[i + 1] = nativeLabels[i];
            if (codes[i].equals(cur)) checked = i + 1;
        }
        new AlertDialog.Builder(this)
                .setTitle(I18n.tr("Язык GigaAM Multilingual v2", "GigaAM Multilingual v2 language", "Idioma GigaAM Multilingual v2"))
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    GigaAmVoiceConfig.setMultilingualLang(this, values[which]);
                    dialog.dismiss();
                    refreshStatus();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void startMultilingualDownload() {
        if (!downloading.compareAndSet(false, true)) return;
        cancelled.set(false);
        final String variant = GigaAmVoiceConfig.getMultilingualVariant(this);
        final String label = GigaAmVoiceConfig.getMultilingualVariantShortLabel(variant);
        setProgressUi(true, 0, I18n.tr("Загрузка GigaAM Multilingual v2 (" + label + ")...", "Downloading GigaAM Multilingual v2 (" + label + ")...", "Descargando GigaAM Multilingual v2 (" + label + ")..."));
        scrollToView(statusView);
        new Thread(() -> {
            File targetDir = GigaAmVoiceConfig.getTargetMultilingualDir(GigaAmSettingsActivity.this);
            if (!targetDir.exists()) targetDir.mkdirs();
            try {
                if (GigaAmVoiceConfig.isMultilingualGgufVariant(variant)) {
                    String name = GigaAmVoiceConfig.getMultilingualGgufFileName(variant);
                    File outFile = new File(targetDir, name);
                    downloadUrlToFile(MULTILINGUAL_GGUF_BASE_URL + name, outFile, (done, total) -> {
                        int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                        String mb = String.format(I18n.tr("%.1f / %.1f МБ", "%.1f / %.1f MB", "%.1f / %.1f MB"), done / 1048576f, Math.max(total, 1) / 1048576f);
                        setProgressUi(true, pct, "Multilingual v2 (" + label + ") " + mb);
                    });
                } else {
                    for (int i = 0; i < ONNX_FILES.length; i++) {
                        if (cancelled.get()) throw new RuntimeException(I18n.tr("Отменено пользователем", "Cancelled by the user", "Cancelado por el usuario"));
                        String name = ONNX_FILES[i];
                        File outFile = new File(targetDir, name);
                        final int idx = i + 1;
                        downloadUrlToFile(MULTILINGUAL_BASE_URL + name, outFile, (done, total) -> {
                            int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                            String mb = String.format(I18n.tr("%.1f / %.1f МБ", "%.1f / %.1f MB", "%.1f / %.1f MB"), done / 1048576f, Math.max(total, 1) / 1048576f);
                            setProgressUi(true, pct, "Multilingual v2 [" + idx + "/" + ONNX_FILES.length + "] " + name + " (" + mb + ")");
                        });
                    }
                }
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 100, I18n.tr("GigaAM Multilingual v2 (" + label + ") успешно скачана!", "GigaAM Multilingual v2 (" + label + ") downloaded!", "¡GigaAM Multilingual v2 (" + label + ") descargado!"));
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            } catch (Throwable t) {
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 0, I18n.tr("Ошибка загрузки Multilingual v2: ", "Multilingual v2 download failed: ", "Error al descargar Multilingual v2: ") + t.getMessage());
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            }
        }, "gigaam-multi-v2-dl").start();
    }

    private void startGgufDownload() {
        if (!downloading.compareAndSet(false, true)) return;
        cancelled.set(false);
        setProgressUi(true, 0, I18n.tr("Загрузка GigaAM v4 Dev...", "Downloading GigaAM v4 Dev...", "Descargando GigaAM v4 Dev..."));
        scrollToView(statusView);
        new Thread(() -> {
            File targetDir = GigaAmVoiceConfig.getTargetGgufDir(GigaAmSettingsActivity.this);
            if (!targetDir.exists()) targetDir.mkdirs();
            File outFile = new File(targetDir, GGUF_FILE_NAME);
            try {
                downloadUrlToFile(GGUF_URL, outFile, (done, total) -> {
                    int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                    String mb = String.format(I18n.tr("%.1f / %.1f МБ", "%.1f / %.1f MB", "%.1f / %.1f MB"), done / 1048576f, Math.max(total, 1) / 1048576f);
                    setProgressUi(true, pct, "GigaAM v4 Dev: " + GGUF_FILE_NAME + " (" + mb + ")");
                });
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 100, I18n.tr("GigaAM v4 Dev успешно скачана!", "GigaAM v4 Dev downloaded!", "¡GigaAM v4 Dev descargado!"));
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            } catch (Throwable t) {
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 0, I18n.tr("Ошибка загрузки GigaAM v4 Dev: ", "GigaAM v4 Dev download failed: ", "Error al descargar GigaAM v4 Dev: ") + t.getMessage());
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            }
        }, "gigaam-gguf-dl").start();
    }

    private void startUkrainianDownload() {
        if (!downloading.compareAndSet(false, true)) return;
        cancelled.set(false);
        setProgressUi(true, 0, I18n.tr("Загрузка GigaAM Ukrainian (ONNX)...", "Downloading GigaAM Ukrainian (ONNX)...", "Descargando GigaAM Ukrainian (ONNX)..."));
        scrollToView(statusView);
        new Thread(() -> {
            File targetDir = GigaAmVoiceConfig.getTargetUkrainianDir(GigaAmSettingsActivity.this);
            if (!targetDir.exists()) targetDir.mkdirs();
            try {
                for (int i = 0; i < UK_FILES.length; i++) {
                    if (cancelled.get()) throw new RuntimeException(I18n.tr("Отменено пользователем", "Cancelled by the user", "Cancelado por el usuario"));
                    String name = UK_FILES[i];
                    File outFile = new File(targetDir, name);
                    final int idx = i + 1;
                    downloadUrlToFile(UK_BASE_URL + name, outFile, (done, total) -> {
                        int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                        String mb = String.format(I18n.tr("%.1f / %.1f МБ", "%.1f / %.1f MB", "%.1f / %.1f MB"), done / 1048576f, Math.max(total, 1) / 1048576f);
                        setProgressUi(true, pct, "Ukrainian [" + idx + "/" + UK_FILES.length + "] " + name + " (" + mb + ")");
                    });
                }
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 100, I18n.tr("GigaAM Ukrainian (ONNX) успешно скачана!", "GigaAM Ukrainian (ONNX) downloaded!", "¡GigaAM Ukrainian (ONNX) descargado!"));
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            } catch (Throwable t) {
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 0, I18n.tr("Ошибка загрузки Ukrainian ONNX: ", "Ukrainian ONNX download failed: ", "Error al descargar Ukrainian ONNX: ") + t.getMessage());
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            }
        }, "gigaam-uk-dl").start();
    }

    private void showTinyAsrPackDialog() {
        String curPack = GigaAmVoiceConfig.getTinyAsrPack(this);
        String[] labels = new String[TINYASR_PACKS.length];
        int checked = 0;
        for (int i = 0; i < TINYASR_PACKS.length; i++) {
            labels[i] = TINYASR_PACKS[i][0] + " — " + TINYASR_PACKS[i][1];
            if (TINYASR_PACKS[i][0].equals(curPack)) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(I18n.tr("Языковой пак TinyASR", "TinyASR language pack", "Paquete de idioma TinyASR"))
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    String pack = TINYASR_PACKS[which][0];
                    GigaAmVoiceConfig.setTinyAsrPack(this, pack);
                    d.dismiss();
                    showTinyAsrLangDialog(pack, TINYASR_PACKS[which][2]);
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void showTinyAsrLangDialog(String pack, String defaultLang) {
        String[] packLangs = pack.split("-");
        String[] codes = new String[packLangs.length + 1];
        String[] labels = new String[packLangs.length + 1];
        codes[0] = "auto";
        labels[0] = I18n.tr("Авто (по языку раскладки)", "Auto (follow keyboard layout)", "Auto (según teclado)");
        String curLang = GigaAmVoiceConfig.getTinyAsrLang(this);
        int checked = "auto".equals(curLang) ? 0 : 1;
        for (int i = 0; i < packLangs.length; i++) {
            codes[i + 1] = packLangs[i];
            labels[i + 1] = packLangs[i].toUpperCase();
            if (packLangs[i].equalsIgnoreCase(curLang)) checked = i + 1;
            else if (i == 0 && packLangs[i].equalsIgnoreCase(defaultLang) && !"auto".equals(curLang)) checked = i + 1;
        }
        new AlertDialog.Builder(this)
                .setTitle(I18n.tr("Язык распознавания TinyASR", "TinyASR recognition language", "Idioma TinyASR"))
                .setSingleChoiceItems(labels, Math.min(checked, codes.length - 1), (d, which) -> {
                    GigaAmVoiceConfig.setTinyAsrLang(this, codes[which]);
                    d.dismiss();
                    refreshStatus();
                })
                .setNegativeButton(I18n.tr("Готово", "Done", "Listo"), (d, w) -> refreshStatus())
                .show();
    }

    private void startTinyAsrDownload() {
        if (!downloading.compareAndSet(false, true)) return;
        cancelled.set(false);
        final String pack = GigaAmVoiceConfig.getTinyAsrPack(this);
        setProgressUi(true, 0, I18n.tr("Загрузка TinyASR (" + pack + ")...", "Downloading TinyASR (" + pack + ")...", "Descargando TinyASR (" + pack + ")..."));
        scrollToView(statusView);
        new Thread(() -> {
            File targetDir = GigaAmVoiceConfig.getTargetTinyAsrDir(GigaAmSettingsActivity.this);
            if (!targetDir.exists()) targetDir.mkdirs();
            try {
                File vadFile = new File(targetDir, "silero_vad.onnx");
                downloadGzipUrlToFile(TINYASR_BASE_URL + "silero_vad.onnx.gz", vadFile, (done, total) -> {
                    int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                    setProgressUi(true, pct, "TinyASR [1/2] silero_vad.onnx");
                });
                File modelFile = new File(targetDir, pack + ".tzf");
                downloadGzipUrlToFile(TINYASR_BASE_URL + pack + ".tzf.gz", modelFile, (done, total) -> {
                    int pct = total > 0 ? (int) ((done * 100L) / total) : 0;
                    String mb = String.format(I18n.tr("%.1f МБ", "%.1f MB", "%.1f MB"), done / 1048576f);
                    setProgressUi(true, pct, "TinyASR [2/2] " + pack + ".tzf (" + mb + ")");
                });
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 100, I18n.tr("TinyASR (" + pack + ") успешно скачана!", "TinyASR (" + pack + ") downloaded!", "¡TinyASR (" + pack + ") descargado!"));
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            } catch (Throwable t) {
                android.util.Log.w("SwiftKeyGigaAM", "TinyASR download failed", t);
                mainHandler.post(() -> {
                    downloading.set(false);
                    setProgressUi(false, 0, I18n.tr("Ошибка загрузки TinyASR: ", "TinyASR download failed: ", "Error al descargar TinyASR: ") + t.getMessage());
                    progressText.setVisibility(View.VISIBLE);
                    refreshStatus();
                });
            }
        }, "tinyasr-dl").start();
    }

    private void downloadGzipUrlToFile(String urlStr, File dest, ProgressCb cb) throws Exception {
        File tmp = new File(dest.getParentFile(), dest.getName() + ".part");
        HttpURLConnection conn = openWithRedirects(urlStr, 0);
        try {
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new RuntimeException("HTTP " + code);
            }
            long totalCompressed = conn.getContentLengthLong();
            final long[] compressedRead = {0L};
            long lastUi = 0;
            InputStream raw = new BufferedInputStream(conn.getInputStream(), 65536) {
                @Override public int read(byte[] b, int off, int len) throws java.io.IOException {
                    int r = super.read(b, off, len);
                    if (r > 0) compressedRead[0] += r;
                    return r;
                }
            };
            try (GZIPInputStream gz = new GZIPInputStream(raw, 65536);
                 FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = gz.read(buf)) != -1) {
                    if (cancelled.get()) {
                        tmp.delete();
                        throw new RuntimeException(I18n.tr("Отменено", "Cancelled", "Cancelado"));
                    }
                    out.write(buf, 0, n);
                    long now = System.currentTimeMillis();
                    if (now - lastUi >= 200) {
                        lastUi = now;
                        cb.onProgress(compressedRead[0], totalCompressed);
                    }
                }
                out.flush();
            }
            cb.onProgress(compressedRead[0], totalCompressed);
            if (dest.exists()) dest.delete();
            if (!tmp.renameTo(dest)) {
                throw new RuntimeException(I18n.tr("Не удалось сохранить ", "Could not save ", "No se pudo guardar ") + dest.getName());
            }
        } finally {
            conn.disconnect();
        }
    }

    private void setProgressUi(boolean visible, int pct, String text) {
        mainHandler.post(() -> {
            progressBar.setVisibility(visible ? View.VISIBLE : View.GONE);
            progressBar.setProgress(Math.max(0, Math.min(100, pct)));
            progressText.setVisibility(View.VISIBLE);
            progressText.setText(text);
            btnDownloadOnnx.setEnabled(!downloading.get());
            btnDownloadGguf.setEnabled(!downloading.get());
            if (btnMultilingualVariant != null) btnMultilingualVariant.setEnabled(!downloading.get());
            if (btnMultilingualLang != null) {
                btnMultilingualLang.setEnabled(!downloading.get()
                        && GigaAmVoiceConfig.isMultilingualGgufVariant(GigaAmVoiceConfig.getMultilingualVariant(this)));
            }
            if (btnDownloadMultilingual != null) btnDownloadMultilingual.setEnabled(!downloading.get());
            if (btnDownloadTinyAsr != null) btnDownloadTinyAsr.setEnabled(!downloading.get());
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
                        throw new RuntimeException(I18n.tr("Отменено", "Cancelled", "Cancelado"));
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
                throw new RuntimeException(I18n.tr("Не удалось сохранить ", "Could not save ", "No se pudo guardar ") + dest.getName());
            }
        } finally {
            conn.disconnect();
        }
    }

    private static HttpURLConnection openWithRedirects(String urlStr, int depth) throws Exception {
        if (depth > 8) throw new RuntimeException(I18n.tr("Слишком много редиректов", "Too many redirects", "Demasiadas redirecciones"));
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
            if (loc == null || loc.isEmpty()) throw new RuntimeException(I18n.tr("Пустой редирект", "Empty redirect", "Redirección vacía"));
            URL next = new URL(new URL(urlStr), loc);
            return openWithRedirects(next.toString(), depth + 1);
        }
        return conn;
    }
}
