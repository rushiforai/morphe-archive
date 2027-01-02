package dev.electroundead.gboardvoice.tts;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import dev.electroundead.gboardvoice.VoiceSettings;
import dev.electroundead.gboardvoice.VoiceSettingsIcons;

import java.util.ArrayList;
import java.util.List;

/**
 * Standalone Material 3 Expressive screen for Text-to-Speech / MyTTS settings
 * (live voice test, M4A export, rate &amp; pitch sliders, engine &amp; filterable voice selector,
 * Quick Settings tile setup, and optional MyTTS model/stress tools).
 */
public final class TtsSettingsActivity extends Activity {
    private static final int FILTER_ALL = 0;
    private static final int FILTER_RU = 1;
    private static final int FILTER_EN = 2;
    private static final int FILTER_OFFLINE = 3;

    private static final int TONE_PRIMARY = 0;
    private static final int TONE_SECONDARY = 1;
    private static final int TONE_TERTIARY = 2;

    private boolean isDark;
    private int colorBg;
    private int colorCard;
    private int colorCardElevated;
    private int colorTextPrimary;
    private int colorTextSecondary;
    private int colorAccent;
    private int colorOnAccent;
    private int colorPrimaryContainer;
    private int colorOnPrimaryContainer;
    private int colorSecondaryContainer;
    private int colorOnSecondaryContainer;
    private int colorTertiaryContainer;
    private int colorOnTertiaryContainer;
    private int colorRipple;

    private Runnable refreshAll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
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
        } catch (Throwable t) {
            android.util.Log.e("GboardTts", "TtsSettingsActivity onCreate failed", t);
            Toast.makeText(this, "Ошибка открытия Студии TTS: " + t.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (refreshAll != null) {
            try {
                refreshAll.run();
            } catch (Throwable t) {
                android.util.Log.w("GboardTts", "TtsSettingsActivity refresh failed", t);
            }
        }
    }

    private int resolveSysColor(int resId, int fallback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return getColor(resId);
            } catch (Throwable ignored) {}
        }
        return fallback;
    }

    private void initPalette() {
        int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        isDark = (night == Configuration.UI_MODE_NIGHT_YES);
        if (isDark) {
            colorBg = resolveSysColor(android.R.color.system_neutral1_900, 0xFF111318);
            colorCard = resolveSysColor(android.R.color.system_neutral1_800, 0xFF1C2028);
            colorCardElevated = resolveSysColor(android.R.color.system_neutral2_800, 0xFF252A34);
            colorTextPrimary = resolveSysColor(android.R.color.system_neutral1_50, 0xFFECEFF6);
            colorTextSecondary = resolveSysColor(android.R.color.system_neutral2_200, 0xFFA2ACC0);
            colorAccent = resolveSysColor(android.R.color.system_accent1_200, 0xFFA8C7FA);
            colorOnAccent = resolveSysColor(android.R.color.system_accent1_900, 0xFF062E6F);
            colorPrimaryContainer = resolveSysColor(android.R.color.system_accent1_700, 0xFF213C66);
            colorOnPrimaryContainer = resolveSysColor(android.R.color.system_accent1_100, 0xFFD6E3FF);
            colorSecondaryContainer = resolveSysColor(android.R.color.system_accent2_700, 0xFF2C3B50);
            colorOnSecondaryContainer = resolveSysColor(android.R.color.system_accent2_100, 0xFFDCE4F2);
            colorTertiaryContainer = resolveSysColor(android.R.color.system_accent3_700, 0xFF1B4540);
            colorOnTertiaryContainer = resolveSysColor(android.R.color.system_accent3_100, 0xFFC5F2EA);
            colorRipple = 0x26FFFFFF;
        } else {
            colorBg = resolveSysColor(android.R.color.system_neutral2_50, 0xFFF3F5FA);
            colorCard = 0xFFFFFFFF;
            colorCardElevated = resolveSysColor(android.R.color.system_neutral2_100, 0xFFEAEFF7);
            colorTextPrimary = resolveSysColor(android.R.color.system_neutral1_900, 0xFF191C22);
            colorTextSecondary = resolveSysColor(android.R.color.system_neutral2_600, 0xFF525C6E);
            colorAccent = resolveSysColor(android.R.color.system_accent1_600, 0xFF1A5FD1);
            colorOnAccent = Color.WHITE;
            colorPrimaryContainer = resolveSysColor(android.R.color.system_accent1_100, 0xFFD8E6FF);
            colorOnPrimaryContainer = resolveSysColor(android.R.color.system_accent1_800, 0xFF0A2E6F);
            colorSecondaryContainer = resolveSysColor(android.R.color.system_accent2_100, 0xFFE2E8F5);
            colorOnSecondaryContainer = resolveSysColor(android.R.color.system_accent2_800, 0xFF1D2B42);
            colorTertiaryContainer = resolveSysColor(android.R.color.system_accent3_100, 0xFFD0F0E9);
            colorOnTertiaryContainer = resolveSysColor(android.R.color.system_accent3_800, 0xFF0B3D36);
            colorRipple = 0x1A000000;
        }
    }

    private void buildUi() {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(colorBg);
        outer.setFitsSystemWindows(true);

        // Top Bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(10), dp(12), dp(16), dp(10));

        FrameLayout backBtn = new FrameLayout(this);
        backBtn.setBackground(makeRipplePill(colorCard, 22));
        backBtn.setClickable(true);
        backBtn.setFocusable(true);
        backBtn.setOnClickListener(v -> finish());
        backBtn.addView(VoiceSettingsIcons.createIcon(this, VoiceSettingsIcons.ICON_BACK, colorTextPrimary),
                new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        topBar.addView(backBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(dp(12), 0, dp(8), 0);

        TextView title = new TextView(this);
        title.setText("Студия озвучки (TTS)");
        title.setTextColor(colorTextPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);

        TextView subtitle = new TextView(this);
        subtitle.setText("RuVoice (Silero v5), Piper, MyTTS и системная озвучка");
        subtitle.setTextColor(colorTextSecondary);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setMaxLines(1);
        subtitle.setEllipsize(TextUtils.TruncateAt.END);
        titleBox.addView(title);
        titleBox.addView(subtitle);
        topBar.addView(titleBox, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView engineBadge = new TextView(this);
        engineBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        engineBadge.setTypeface(Typeface.DEFAULT_BOLD);
        engineBadge.setTextColor(colorOnPrimaryContainer);
        engineBadge.setPadding(dp(10), dp(5), dp(10), dp(5));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(colorPrimaryContainer);
        badgeBg.setCornerRadius(dp(14));
        engineBadge.setBackground(badgeBg);
        topBar.addView(engineBadge);
        outer.addView(topBar);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(2), dp(16), dp(52));
        scroll.addView(root);
        outer.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // 1. Live voice tester
        root.addView(makeGroupLabel("Проверка и экспорт"));
        LinearLayout testGroup = makeGroupCard();
        LinearLayout testBox = new LinearLayout(this);
        testBox.setOrientation(LinearLayout.VERTICAL);
        testBox.setPadding(dp(16), dp(14), dp(16), dp(14));

        EditText sampleInput = new EditText(this);
        sampleInput.setText("Привет! Это встроенная озвучка текста в Gboard ASR.");
        sampleInput.setTextColor(colorTextPrimary);
        sampleInput.setHintTextColor(colorTextSecondary);
        sampleInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        sampleInput.setMaxLines(4);
        sampleInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(colorBg);
        inBg.setCornerRadius(dp(12));
        inBg.setStroke(dp(1), isDark ? 0xFF313545 : 0xFFD6DCE6);
        sampleInput.setBackground(inBg);
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inLp.bottomMargin = dp(10);
        testBox.addView(sampleInput, inLp);

        LinearLayout testBtns = new LinearLayout(this);
        testBtns.setOrientation(LinearLayout.HORIZONTAL);
        Button speakBtn = makePillButton("Озвучить", true);
        speakBtn.setOnClickListener(v -> {
            String text = sampleInput.getText() != null ? sampleInput.getText().toString() : "";
            TtsBridge.speakText(this, text);
        });
        Button stopBtn = makePillButton("Стоп", false);
        stopBtn.setOnClickListener(v -> TtsBridge.stop());
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        sbLp.rightMargin = dp(8);
        testBtns.addView(speakBtn, sbLp);
        testBtns.addView(stopBtn, new LinearLayout.LayoutParams(0, dp(42), 1f));
        testBox.addView(testBtns);

        Button shareBtn = makePillButton("Отправить как аудио (.m4a)", false);
        shareBtn.setOnClickListener(v -> {
            String text = sampleInput.getText() != null ? sampleInput.getText().toString() : "";
            TtsBridge.exportAndShareAudio(this, text);
        });
        LinearLayout.LayoutParams shLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        shLp.topMargin = dp(8);
        testBox.addView(shareBtn, shLp);

        addTileToGroup(testGroup, testBox);
        applyExpressiveGroupCorners(testGroup);
        root.addView(testGroup);

        // 2. Parameters: Rate & Pitch sliders + Smart features + System TTS
        root.addView(makeGroupLabel("Параметры и системная озвучка"));
        LinearLayout optsGroup = makeGroupCard();

        addSliderTile(optsGroup, "Скорость речи",
                50, 200, VoiceSettings.getTtsSpeechRatePercent(this), "%",
                val -> VoiceSettings.setTtsSpeechRatePercent(this, val));
        addSliderTile(optsGroup, "Высота голоса (Pitch)",
                50, 200, VoiceSettings.getTtsPitchPercent(this), "%",
                val -> VoiceSettings.setTtsPitchPercent(this, val));

        addSwitchRow(optsGroup, VoiceSettingsIcons.ICON_SPARKLE, TONE_PRIMARY,
                "Умная очистка текста",
                "Пропускать ссылки (https://), Markdown и эмодзи при озвучке",
                VoiceSettings.isTtsSmartClean(this),
                checked -> VoiceSettings.setTtsSmartClean(this, checked));
        addSwitchRow(optsGroup, VoiceSettingsIcons.ICON_VOLUME, TONE_TERTIARY,
                "Мини-плеер поверх клавиатуры",
                "Полоска со скоростью (1.0\u00d7..2.0\u00d7) и «Стоп» во время чтения",
                VoiceSettings.isTtsMiniPlayerEnabled(this),
                checked -> VoiceSettings.setTtsMiniPlayerEnabled(this, checked));

        addMenuRow(optsGroup, VoiceSettingsIcons.ICON_APPS, TONE_SECONDARY,
                "Добавить плитку «Озвучить буфер» в шторку",
                "Также доступно выделение текста \u2192 «\uD83D\uDD0A Озвучить» и «Поделиться»",
                () -> TtsQuickTileService.requestAddTile(this));

        addMenuRow(optsGroup, VoiceSettingsIcons.ICON_VOLUME, TONE_PRIMARY,
                "Системный синтезатор речи Android",
                "Выберите «Gboard ASR — Офлайн TTS», чтобы RuVoice/Piper работали в других приложениях",
                () -> {
                    try {
                        Intent ttsSettings = new Intent("com.android.settings.TTS_SETTINGS");
                        ttsSettings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(ttsSettings);
                    } catch (Throwable ignored) {
                        Toast.makeText(this, "Откройте Настройки Android → Синтез речи", Toast.LENGTH_SHORT).show();
                    }
                });

        if (Build.VERSION.SDK_INT >= 33 && !TtsNotificationHelper.canPostNotifications(this)) {
            addMenuRow(optsGroup, VoiceSettingsIcons.ICON_BOLT, TONE_SECONDARY,
                    "Разрешить уведомление плеера",
                    "Чтобы в шторке отображались кнопки скорости и «Стоп»",
                    () -> {
                        try {
                            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 49109);
                        } catch (Throwable ignored) {}
                    });
        }
        applyExpressiveGroupCorners(optsGroup);
        root.addView(optsGroup);

        // 2b. Screen reader & selection expansion card
        root.addView(makeGroupLabel("Дочитывание с экрана (сайты и приложения)"));
        LinearLayout screenGroup = makeGroupCard();
        LinearLayout screenBox = new LinearLayout(this);
        screenBox.setOrientation(LinearLayout.VERTICAL);
        screenBox.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView screenStatusTv = new TextView(this);
        screenStatusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        screenStatusTv.setTypeface(Typeface.DEFAULT_BOLD);
        screenStatusTv.setOnClickListener(v -> TtsScreenReaderService.openAccessibilitySettings(this));
        screenBox.addView(screenStatusTv);

        TextView screenDesc = new TextView(this);
        screenDesc.setText("Выделите начало строки (1–2 слова) в браузере или Telegram \u2192 «\uD83D\uDD0A Озвучить» — текст дочитается сам. На Android 13+: если служба серая, откройте «Инфо о приложении» \u2192 \u22ee \u2192 Разрешить ограниченные настройки.");
        screenDesc.setTextColor(colorTextSecondary);
        screenDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams sdLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sdLp.topMargin = dp(4);
        sdLp.bottomMargin = dp(10);
        screenBox.addView(screenDesc, sdLp);

        LinearLayout expandRow = new LinearLayout(this);
        expandRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] expandValues = {
                VoiceSettings.TTS_EXPAND_EXACT,
                VoiceSettings.TTS_EXPAND_PARAGRAPH,
                VoiceSettings.TTS_EXPAND_SCREEN
        };
        String[] expandLabels = {"Только выд.", "До абзаца", "Весь экран"};
        final TextView[] expandChips = new TextView[3];
        final Runnable refreshScreenCard = () -> {
            boolean enabled = TtsScreenReaderService.isEnabled(this);
            screenStatusTv.setText(enabled
                    ? "\u25cf Спец. возможности: Включено \u203a"
                    : "\u25cb Спец. возможности: Выключено — нажмите, чтобы включить \u203a");
            screenStatusTv.setTextColor(enabled ? colorAccent : colorTextSecondary);
            String curExpand = VoiceSettings.getTtsSelectionExpand(this);
            for (int i = 0; i < expandChips.length; i++) {
                TextView chip = expandChips[i];
                if (chip == null) continue;
                boolean active = expandValues[i].equals(curExpand);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(active ? colorAccent : colorBg);
                bg.setCornerRadius(dp(10));
                bg.setStroke(dp(1), active ? colorAccent : (isDark ? 0xFF313545 : 0xFFD6DCE6));
                chip.setBackground(bg);
                chip.setTextColor(active ? colorOnAccent : colorTextPrimary);
                chip.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            }
        };
        for (int i = 0; i < expandValues.length; i++) {
            final String val = expandValues[i];
            TextView chip = new TextView(this);
            chip.setText(expandLabels[i]);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setEllipsize(TextUtils.TruncateAt.END);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                chip.setAutoSizeTextTypeUniformWithConfiguration(9, 12, 1, TypedValue.COMPLEX_UNIT_SP);
            }
            chip.setPadding(dp(6), 0, dp(6), 0);
            chip.setOnClickListener(v -> {
                VoiceSettings.setTtsSelectionExpand(this, val);
                refreshScreenCard.run();
            });
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, dp(38), 1f);
            if (i < expandValues.length - 1) cLp.rightMargin = dp(6);
            expandRow.addView(chip, cLp);
            expandChips[i] = chip;
        }
        LinearLayout.LayoutParams erLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        erLp.bottomMargin = dp(10);
        screenBox.addView(expandRow, erLp);

        LinearLayout accBtns = new LinearLayout(this);
        accBtns.setOrientation(LinearLayout.HORIZONTAL);
        Button openAccBtn = makeCompactPillButton("Спец. возможности", true);
        openAccBtn.setOnClickListener(v -> TtsScreenReaderService.openAccessibilitySettings(this));
        Button appInfoBtn = makeCompactPillButton("Инфо о приложении", false);
        appInfoBtn.setOnClickListener(v -> TtsScreenReaderService.openAppDetailsSettings(this));
        LinearLayout.LayoutParams oaLp = new LinearLayout.LayoutParams(
                0, dp(46), 1f);
        oaLp.rightMargin = dp(8);
        accBtns.addView(openAccBtn, oaLp);
        accBtns.addView(appInfoBtn, new LinearLayout.LayoutParams(
                0, dp(46), 1f));
        screenBox.addView(accBtns);
        addTileToGroup(screenGroup, screenBox);
        applyExpressiveGroupCorners(screenGroup);
        root.addView(screenGroup);

        // 3. Engine selector
        root.addView(makeGroupLabel("Движок синтеза речи"));
        LinearLayout engineGroup = makeGroupCard();
        LinearLayout engineListBox = new LinearLayout(this);
        engineListBox.setOrientation(LinearLayout.VERTICAL);
        engineListBox.setPadding(dp(12), dp(8), dp(12), dp(12));
        addTileToGroup(engineGroup, engineListBox);
        applyExpressiveGroupCorners(engineGroup);
        root.addView(engineGroup);

        // 3a. Built-in RuVoice · Silero v5 (48 kHz, 5 Russian studio voices)
        TextView sileroGroupLabel = makeGroupLabel("RuVoice \u00b7 Silero v5 (48 кГц)");
        root.addView(sileroGroupLabel);
        LinearLayout sileroGroup = makeGroupCard();
        LinearLayout sileroBox = new LinearLayout(this);
        sileroBox.setOrientation(LinearLayout.VERTICAL);
        sileroBox.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout sileroHeader = new LinearLayout(this);
        sileroHeader.setOrientation(LinearLayout.HORIZONTAL);
        sileroHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView sileroSub = new TextView(this);
        sileroSub.setText("5 студийных голосов RuVoice (Xenia, Baya, Kseniya, Aidar, Eugene) с авто-ударениями и «ё» внутри Gboard ASR. Одна загрузка (~96 МБ).");
        sileroSub.setTextColor(colorTextSecondary);
        sileroSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sileroHeader.addView(sileroSub, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView sileroBadge = new TextView(this);
        sileroBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        sileroBadge.setTypeface(Typeface.DEFAULT_BOLD);
        sileroBadge.setPadding(dp(9), dp(3), dp(9), dp(3));
        LinearLayout.LayoutParams sbBadgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sbBadgeLp.leftMargin = dp(8);
        sileroHeader.addView(sileroBadge, sbBadgeLp);
        sileroBox.addView(sileroHeader);

        LinearLayout sileroDlRow = new LinearLayout(this);
        sileroDlRow.setOrientation(LinearLayout.HORIZONTAL);
        sileroDlRow.setGravity(Gravity.CENTER_VERTICAL);
        sileroDlRow.setVisibility(View.GONE);
        sileroDlRow.setPadding(dp(10), dp(8), dp(10), dp(8));
        GradientDrawable dlBg1 = new GradientDrawable();
        dlBg1.setColor(colorBg);
        dlBg1.setCornerRadius(dp(10));
        dlBg1.setStroke(dp(1), colorAccent);
        sileroDlRow.setBackground(dlBg1);
        TextView sileroDlStatus = new TextView(this);
        sileroDlStatus.setTextColor(colorTextPrimary);
        sileroDlStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sileroDlRow.addView(sileroDlStatus, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView sileroDlCancel = new TextView(this);
        sileroDlCancel.setText("Отмена");
        sileroDlCancel.setTextColor(colorAccent);
        sileroDlCancel.setTypeface(Typeface.DEFAULT_BOLD);
        sileroDlCancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sileroDlCancel.setPadding(dp(8), dp(4), dp(4), dp(4));
        sileroDlCancel.setOnClickListener(v -> SileroTtsEngine.cancelDownload());
        sileroDlRow.addView(sileroDlCancel);
        LinearLayout.LayoutParams sdrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sdrLp.topMargin = dp(8);
        sileroBox.addView(sileroDlRow, sdrLp);

        LinearLayout sileroContentBox = new LinearLayout(this);
        sileroContentBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams scbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scbLp.topMargin = dp(8);
        sileroBox.addView(sileroContentBox, scbLp);
        addTileToGroup(sileroGroup, sileroBox);
        applyExpressiveGroupCorners(sileroGroup);
        root.addView(sileroGroup);

        // 3b. Built-in Sherpa-ONNX Piper voices catalog
        TextView builtinGroupLabel = makeGroupLabel("Встроенные офлайн-голоса (Sherpa-ONNX Piper)");
        root.addView(builtinGroupLabel);
        LinearLayout builtinGroup = makeGroupCard();
        LinearLayout builtinBox = new LinearLayout(this);
        builtinBox.setOrientation(LinearLayout.VERTICAL);
        builtinBox.setPadding(dp(14), dp(12), dp(14), dp(12));

        TextView biSub = new TextView(this);
        biSub.setText("Работают полностью офлайн без MyTTS на движке Sherpa-ONNX + eSpeak-NG. Компактные INT8-модели (~20 МБ) с GitHub k2-fsa/sherpa-onnx.");
        biSub.setTextColor(colorTextSecondary);
        biSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        builtinBox.addView(biSub);

        LinearLayout dlProgressRow = new LinearLayout(this);
        dlProgressRow.setOrientation(LinearLayout.HORIZONTAL);
        dlProgressRow.setGravity(Gravity.CENTER_VERTICAL);
        dlProgressRow.setVisibility(View.GONE);
        dlProgressRow.setPadding(dp(10), dp(8), dp(10), dp(8));
        GradientDrawable dlBg2 = new GradientDrawable();
        dlBg2.setColor(colorBg);
        dlBg2.setCornerRadius(dp(10));
        dlBg2.setStroke(dp(1), colorAccent);
        dlProgressRow.setBackground(dlBg2);
        TextView dlStatusTv = new TextView(this);
        dlStatusTv.setTextColor(colorTextPrimary);
        dlStatusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        dlProgressRow.addView(dlStatusTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView dlCancelTv = new TextView(this);
        dlCancelTv.setText("Отмена");
        dlCancelTv.setTextColor(colorAccent);
        dlCancelTv.setTypeface(Typeface.DEFAULT_BOLD);
        dlCancelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        dlCancelTv.setPadding(dp(8), dp(4), dp(4), dp(4));
        dlCancelTv.setOnClickListener(v -> SherpaTtsEngine.cancelDownload());
        dlProgressRow.addView(dlCancelTv);
        LinearLayout.LayoutParams dprLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dprLp.topMargin = dp(8);
        builtinBox.addView(dlProgressRow, dprLp);

        LinearLayout builtinVoicesBox = new LinearLayout(this);
        builtinVoicesBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams bvbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bvbLp.topMargin = dp(6);
        builtinBox.addView(builtinVoicesBox, bvbLp);
        addTileToGroup(builtinGroup, builtinBox);
        applyExpressiveGroupCorners(builtinGroup);
        root.addView(builtinGroup);

        // 4. External / System Voice selector
        root.addView(makeGroupLabel("Голос"));
        LinearLayout voiceGroup = makeGroupCard();
        final List<TtsBridge.VoiceEntry> cachedVoices = new ArrayList<>();
        TextView voiceSummaryTv = addMenuRow(voiceGroup, VoiceSettingsIcons.ICON_VOLUME, TONE_PRIMARY,
                "Активный голос", "Загрузка\u2026", null);
        View voiceTile = voiceGroup.getChildAt(voiceGroup.getChildCount() - 1);
        applyExpressiveGroupCorners(voiceGroup);
        root.addView(voiceGroup);

        // 5. Optional MyTTS tools
        if (TtsBridge.isMyTtsInstalled(this)) {
            root.addView(makeGroupLabel("Инструменты MyTTS"));
            LinearLayout myTtsGroup = makeGroupCard();
            addMenuRow(myTtsGroup, VoiceSettingsIcons.ICON_MODEL, TONE_TERTIARY,
                    "Модели и режимы MyTTS",
                    "Открыть загрузку нейросетевых моделей MyTTS",
                    () -> TtsBridge.openMyTtsApp(this));
            addMenuRow(myTtsGroup, VoiceSettingsIcons.ICON_BOOK, TONE_SECONDARY,
                    "Добавить ударение (MyTTS)",
                    "Открыть словарь ударений для выбранного слова",
                    this::showAddStressWordDialog);
            applyExpressiveGroupCorners(myTtsGroup);
            root.addView(myTtsGroup);
        }

        final List<TtsBridge.EngineEntry> installedEngines = TtsBridge.listInstalledEngines(this);

        Runnable reloadVoices = () -> {
            engineBadge.setText(TtsBridge.activeEngineBadgeLabel(this));
            if (TtsBridge.shouldUseBuiltinSilero(this)) {
                cachedVoices.clear();
                SileroTtsEngine.Speaker spk = SileroTtsEngine.resolveActiveSpeaker(this);
                boolean installed = SileroTtsEngine.isInstalled(this);
                voiceSummaryTv.setText(installed
                        ? "RuVoice \u00b7 " + spk.displayName() + " (выбор в карточке выше)"
                        : "Пакет RuVoice (Silero v5) не скачан — нажмите «Скачать» выше");
                return;
            }
            if (TtsBridge.shouldUseBuiltinSherpa(this)) {
                cachedVoices.clear();
                SherpaTtsEngine.VoiceModel activeVm = SherpaTtsEngine.resolveActiveVoice(this);
                int count = SherpaTtsEngine.listInstalledModels(this).size();
                voiceSummaryTv.setText(activeVm != null
                        ? activeVm.displayName() + " (установлено: " + count + ", выбор выше)"
                        : "Встроенный голос Piper не скачан — выберите в списке выше");
                return;
            }
            if (TtsBridge.isMyTtsActiveEngine(this)) {
                cachedVoices.clear();
                voiceSummaryTv.setText("Режим MyTTS (PocketTTS, Kokoro, Matcha, Silero, MOSS)");
                return;
            }
            voiceSummaryTv.setText("Загрузка голосов движка\u2026");
            TtsBridge.loadAvailableVoices(this, voices -> {
                if (isFinishing() || isDestroyed()) return;
                cachedVoices.clear();
                cachedVoices.addAll(voices);
                String selected = VoiceSettings.getTtsVoice(this);
                String resolvedLabel = "По умолчанию движка";
                if (!selected.isEmpty()) {
                    resolvedLabel = selected;
                    for (TtsBridge.VoiceEntry v : cachedVoices) {
                        if (selected.equals(v.name)) {
                            resolvedLabel = v.displayName;
                            break;
                        }
                    }
                }
                if (cachedVoices.isEmpty()) {
                    voiceSummaryTv.setText(resolvedLabel);
                } else {
                    int offlineCount = 0;
                    for (TtsBridge.VoiceEntry v : cachedVoices) {
                        if (v.offline) offlineCount++;
                    }
                    voiceSummaryTv.setText(resolvedLabel + " (" + cachedVoices.size() + ", офлайн: " + offlineCount + ")");
                }
            });
        };

        final Runnable[] refreshSileroCard = new Runnable[1];
        final Runnable startSileroDownload = () -> {
            if (SileroTtsEngine.isDownloading()) return;
            sileroDlRow.setVisibility(View.VISIBLE);
            sileroDlStatus.setText("Подготовка загрузки RuVoice…");
            SileroTtsEngine.downloadPack(this, new SherpaTtsEngine.DownloadListener() {
                @Override
                public void onProgress(String statusText) {
                    if (isFinishing() || isDestroyed()) return;
                    sileroDlRow.setVisibility(View.VISIBLE);
                    sileroDlStatus.setText(statusText);
                }

                @Override
                public void onFinished(boolean success, String message) {
                    if (isFinishing() || isDestroyed()) return;
                    sileroDlRow.setVisibility(View.GONE);
                    Toast.makeText(TtsSettingsActivity.this, message, Toast.LENGTH_LONG).show();
                    if (refreshAll != null) refreshAll.run();
                }
            });
            if (refreshSileroCard[0] != null) refreshSileroCard[0].run();
        };

        refreshSileroCard[0] = () -> {
            sileroContentBox.removeAllViews();
            boolean installed = SileroTtsEngine.isInstalled(this);
            boolean busyDl = SileroTtsEngine.isDownloading();
            boolean sileroActive = TtsBridge.shouldUseBuiltinSilero(this);

            GradientDrawable sBadgeBg = new GradientDrawable();
            sBadgeBg.setCornerRadius(dp(99));
            if (installed) {
                sileroBadge.setText("Установлено");
                sileroBadge.setTextColor(isDark ? 0xFFA7F3D0 : 0xFF065F46);
                sBadgeBg.setColor(isDark ? 0xFF133829 : 0xFFD1FAE5);
                sileroBadge.setBackground(sBadgeBg);

                String selectedSpeaker = VoiceSettings.getTtsSileroSpeakerId(this);
                for (SileroTtsEngine.Speaker spk : SileroTtsEngine.SPEAKERS) {
                    boolean active = sileroActive && spk.id.equals(selectedSpeaker);
                    int rowBg = active ? colorPrimaryContainer : colorBg;
                    int rowFg = active ? colorOnPrimaryContainer : colorTextPrimary;

                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(12), dp(8), dp(10), dp(8));
                    GradientDrawable rBg = new GradientDrawable();
                    rBg.setColor(rowBg);
                    rBg.setCornerRadius(dp(12));
                    rBg.setStroke(dp(1), active ? colorAccent : (isDark ? 0xFF313545 : 0xFFD6DCE6));
                    row.setBackground(rBg);

                    TextView nameTv = new TextView(this);
                    nameTv.setText((active ? "\u2713  " : "") + spk.displayName());
                    nameTv.setTextColor(rowFg);
                    nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                    nameTv.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    nameTv.setSingleLine(true);
                    nameTv.setEllipsize(TextUtils.TruncateAt.END);
                    row.addView(nameTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    row.setOnClickListener(v -> {
                        VoiceSettings.setTtsSileroSpeakerId(this, spk.id);
                        VoiceSettings.setTtsEngine(this, TtsBridge.ENGINE_BUILTIN_SILERO);
                        if (refreshAll != null) refreshAll.run();
                    });

                    TextView playBtn = new TextView(this);
                    playBtn.setText("\u25b6");
                    playBtn.setGravity(Gravity.CENTER);
                    playBtn.setTextColor(rowFg);
                    playBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                    GradientDrawable pBg = new GradientDrawable();
                    pBg.setColor(active ? (isDark ? 0x33FFFFFF : 0x1A000000) : (isDark ? 0xFF282F40 : 0xFFE8EEF8));
                    pBg.setCornerRadius(dp(10));
                    playBtn.setBackground(pBg);
                    playBtn.setOnClickListener(v -> {
                        VoiceSettings.setTtsSileroSpeakerId(this, spk.id);
                        VoiceSettings.setTtsEngine(this, TtsBridge.ENGINE_BUILTIN_SILERO);
                        if (refreshAll != null) refreshAll.run();
                        String sample = (sampleInput.getText() != null && sampleInput.getText().length() > 0)
                                ? sampleInput.getText().toString()
                                : "Привет! Это встроенный голос RuVoice на базе Silero v5.";
                        TtsBridge.speakText(this, sample);
                    });
                    LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(36), dp(36));
                    pLp.leftMargin = dp(6);
                    row.addView(playBtn, pLp);

                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
                    rLp.topMargin = dp(6);
                    sileroContentBox.addView(row, rLp);
                }

                Button delPackBtn = makePillButton("Удалить пакет RuVoice (~96 МБ)", false);
                delPackBtn.setOnClickListener(v -> {
                    SileroTtsEngine.deletePack(this);
                    Toast.makeText(this, "Пакет RuVoice удалён", Toast.LENGTH_SHORT).show();
                    if (refreshAll != null) refreshAll.run();
                });
                LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
                delLp.topMargin = dp(8);
                sileroContentBox.addView(delPackBtn, delLp);
            } else {
                sileroBadge.setText("Не скачан");
                sileroBadge.setTextColor(colorTextSecondary);
                sBadgeBg.setColor(isDark ? 0xFF2A2F3D : 0xFFE5E7EB);
                sileroBadge.setBackground(sBadgeBg);

                Button dlPackBtn = makePillButton(
                        busyDl ? "Загрузка RuVoice (Silero v5)…" : "Скачать RuVoice · Silero v5 (~96 МБ)",
                        true);
                dlPackBtn.setEnabled(!busyDl);
                dlPackBtn.setAlpha(busyDl ? 0.6f : 1f);
                dlPackBtn.setOnClickListener(v -> startSileroDownload.run());
                sileroContentBox.addView(dlPackBtn, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
            }
        };

        final Runnable[] refreshBuiltinVoices = new Runnable[1];
        refreshBuiltinVoices[0] = () -> {
            builtinVoicesBox.removeAllViews();
            String selectedId = VoiceSettings.getTtsBuiltinVoiceId(this);
            boolean builtinActive = TtsBridge.shouldUseBuiltinSherpa(this);
            boolean busyDl = SherpaTtsEngine.isDownloading();

            for (SherpaTtsEngine.VoiceModel vm : SherpaTtsEngine.CATALOG) {
                boolean installed = SherpaTtsEngine.isVoiceInstalled(this, vm.id);
                boolean active = builtinActive && installed && vm.id.equals(selectedId);
                int rowBg = active ? colorPrimaryContainer : colorBg;
                int rowFg = active ? colorOnPrimaryContainer : colorTextPrimary;
                int rowSubFg = active ? colorOnPrimaryContainer : colorTextSecondary;

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(8), dp(10), dp(8));
                GradientDrawable rBg = new GradientDrawable();
                rBg.setColor(rowBg);
                rBg.setCornerRadius(dp(12));
                rBg.setStroke(dp(1), active ? colorAccent : (isDark ? 0xFF313545 : 0xFFD6DCE6));
                row.setBackground(rBg);

                LinearLayout col = new LinearLayout(this);
                col.setOrientation(LinearLayout.VERTICAL);
                TextView t = new TextView(this);
                t.setText((active ? "\u2713  " : "") + vm.displayName());
                t.setTextColor(rowFg);
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                t.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                t.setSingleLine(true);
                t.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(t);

                TextView sub = new TextView(this);
                sub.setText(installed
                        ? "Установлен \u00b7 офлайн (Piper VITS)"
                        : "Не скачан \u00b7 ~" + vm.approxMb + " МБ (GitHub sherpa-onnx)");
                sub.setTextColor(rowSubFg);
                sub.setAlpha(active ? 0.85f : 1f);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                sub.setSingleLine(true);
                sub.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(sub);
                row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (installed) {
                    row.setOnClickListener(v -> {
                        VoiceSettings.setTtsBuiltinVoiceId(this, vm.id);
                        VoiceSettings.setTtsEngine(this, TtsBridge.ENGINE_BUILTIN_SHERPA);
                        if (refreshAll != null) refreshAll.run();
                    });

                    TextView playBtn = new TextView(this);
                    playBtn.setText("\u25b6");
                    playBtn.setGravity(Gravity.CENTER);
                    playBtn.setTextColor(rowFg);
                    playBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                    GradientDrawable pBg = new GradientDrawable();
                    pBg.setColor(active ? (isDark ? 0x33FFFFFF : 0x1A000000) : (isDark ? 0xFF282F40 : 0xFFE8EEF8));
                    pBg.setCornerRadius(dp(10));
                    playBtn.setBackground(pBg);
                    playBtn.setOnClickListener(v -> {
                        VoiceSettings.setTtsBuiltinVoiceId(this, vm.id);
                        VoiceSettings.setTtsEngine(this, TtsBridge.ENGINE_BUILTIN_SHERPA);
                        if (refreshAll != null) refreshAll.run();
                        String sample = "en".equals(vm.lang)
                                ? "Hello! This is an offline neural voice inside Gboard ASR."
                                : ("uk".equals(vm.lang)
                                        ? "Привіт! Це вбудований офлайн голос у Gboard ASR."
                                        : (sampleInput.getText() != null && sampleInput.getText().length() > 0
                                                ? sampleInput.getText().toString()
                                                : "Привет! Это встроенный офлайн голос в Gboard ASR."));
                        TtsBridge.speakText(this, sample);
                    });
                    LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(36), dp(36));
                    pLp.leftMargin = dp(6);
                    row.addView(playBtn, pLp);

                    TextView delBtn = new TextView(this);
                    delBtn.setText("\u2715");
                    delBtn.setGravity(Gravity.CENTER);
                    delBtn.setTextColor(rowFg);
                    delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    GradientDrawable dBg = new GradientDrawable();
                    dBg.setColor(active ? (isDark ? 0x33FFFFFF : 0x1A000000) : (isDark ? 0xFF33262B : 0xFFFCE8EC));
                    dBg.setCornerRadius(dp(10));
                    delBtn.setBackground(dBg);
                    delBtn.setOnClickListener(v -> {
                        SherpaTtsEngine.deleteVoice(this, vm.id);
                        Toast.makeText(this, "Голос удалён: " + vm.displayName(), Toast.LENGTH_SHORT).show();
                        if (refreshAll != null) refreshAll.run();
                    });
                    LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(36), dp(36));
                    dLp.leftMargin = dp(6);
                    row.addView(delBtn, dLp);
                } else {
                    TextView dlBtn = new TextView(this);
                    boolean isThisDl = busyDl && vm.id.equals(SherpaTtsEngine.activeDownloadVoiceId());
                    dlBtn.setText(isThisDl ? "Загрузка…" : "Скачать");
                    dlBtn.setGravity(Gravity.CENTER);
                    dlBtn.setTextColor(colorOnAccent);
                    dlBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    dlBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    dlBtn.setPadding(dp(12), 0, dp(12), 0);
                    GradientDrawable dlBtnBg = new GradientDrawable();
                    dlBtnBg.setColor(colorAccent);
                    dlBtnBg.setCornerRadius(dp(10));
                    dlBtn.setBackground(dlBtnBg);
                    dlBtn.setAlpha(busyDl && !isThisDl ? 0.5f : 1f);
                    dlBtn.setOnClickListener(v -> {
                        if (SherpaTtsEngine.isDownloading()) return;
                        dlProgressRow.setVisibility(View.VISIBLE);
                        dlStatusTv.setText("Подготовка загрузки…");
                        SherpaTtsEngine.downloadVoice(this, vm, new SherpaTtsEngine.DownloadListener() {
                            @Override
                            public void onProgress(String statusText) {
                                if (isFinishing() || isDestroyed()) return;
                                dlProgressRow.setVisibility(View.VISIBLE);
                                dlStatusTv.setText(statusText);
                            }

                            @Override
                            public void onFinished(boolean success, String message) {
                                if (isFinishing() || isDestroyed()) return;
                                dlProgressRow.setVisibility(View.GONE);
                                Toast.makeText(TtsSettingsActivity.this, message, Toast.LENGTH_LONG).show();
                                if (refreshAll != null) refreshAll.run();
                            }
                        });
                        refreshBuiltinVoices[0].run();
                    });
                    LinearLayout.LayoutParams dlLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
                    dlLp.leftMargin = dp(8);
                    row.addView(dlBtn, dlLp);
                }

                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
                rLp.topMargin = dp(6);
                builtinVoicesBox.addView(row, rLp);
            }
        };

        voiceTile.setOnClickListener(v -> {
            if (TtsBridge.shouldUseBuiltinSilero(this)) {
                scrollToView(scroll, sileroGroupLabel);
                return;
            }
            if (TtsBridge.shouldUseBuiltinSherpa(this)) {
                scrollToView(scroll, builtinGroupLabel);
                return;
            }
            if (TtsBridge.isMyTtsActiveEngine(this)) {
                TtsBridge.openMyTtsPickVoiceDialog(this);
                return;
            }
            showM3VoicePickerDialog(
                    cachedVoices,
                    sampleInput.getText() != null ? sampleInput.getText().toString() : "",
                    reloadVoices);
        });

        refreshAll = () -> {
            engineListBox.removeAllViews();
            String currentMode = TtsBridge.normalizeEngineMode(VoiceSettings.getTtsEngine(this));
            int installedBuiltinCount = SherpaTtsEngine.listInstalledModels(this).size();
            SherpaTtsEngine.VoiceModel activeVm = SherpaTtsEngine.resolveActiveVoice(this);
            boolean sileroInstalled = SileroTtsEngine.isInstalled(this);
            SileroTtsEngine.Speaker activeSpk = SileroTtsEngine.resolveActiveSpeaker(this);

            addEngineOptionRow(engineListBox,
                    "Встроенный RuVoice (Silero v5 · 48 кГц)",
                    sileroInstalled
                            ? "5 голосов офлайн · голос: " + activeSpk.displayName()
                            : "Нажмите, чтобы выбрать и скачать (~96 МБ · 5 голосов)",
                    TtsBridge.ENGINE_BUILTIN_SILERO.equals(currentMode),
                    () -> {
                        selectEngine(TtsBridge.ENGINE_BUILTIN_SILERO);
                        if (!SileroTtsEngine.isInstalled(this)) {
                            scrollToView(scroll, sileroGroupLabel);
                            if (!SileroTtsEngine.isDownloading()) {
                                new AlertDialog.Builder(this)
                                        .setTitle("Скачать RuVoice · Silero v5?")
                                        .setMessage("Для встроенного движка RuVoice нужен офлайн-пакет (~96 МБ, 5 русских студийных голосов). Скачать сейчас?")
                                        .setPositiveButton("Скачать сейчас", (d, w) -> startSileroDownload.run())
                                        .setNegativeButton("Позже", null)
                                        .show();
                            }
                        }
                    });

            addEngineOptionRow(engineListBox,
                    "Встроенный офлайн-TTS (Sherpa-ONNX Piper)",
                    installedBuiltinCount > 0 && activeVm != null
                            ? "Без MyTTS · голос: " + activeVm.displayName()
                            : "Нажмите, чтобы перейти к загрузке голосов (~20 МБ)",
                    TtsBridge.ENGINE_BUILTIN_SHERPA.equals(currentMode),
                    () -> {
                        selectEngine(TtsBridge.ENGINE_BUILTIN_SHERPA);
                        if (!SherpaTtsEngine.hasAnyInstalledVoice(this)) {
                            scrollToView(scroll, builtinGroupLabel);
                            Toast.makeText(this, "Выберите и скачайте голос Piper ниже", Toast.LENGTH_SHORT).show();
                        }
                    });

            addEngineOptionRow(engineListBox,
                    "Автовыбор",
                    "RuVoice → Sherpa → MyTTS → системный",
                    TtsBridge.ENGINE_AUTO.equals(currentMode),
                    () -> selectEngine(TtsBridge.ENGINE_AUTO));
            addEngineOptionRow(engineListBox,
                    "Системный TTS",
                    "Движок Android по умолчанию",
                    TtsBridge.ENGINE_SYSTEM.equals(currentMode),
                    () -> selectEngine(TtsBridge.ENGINE_SYSTEM));

            for (TtsBridge.EngineEntry eng : installedEngines) {
                boolean active = eng.packageName.equals(currentMode)
                        || (eng.isMyTts && TtsBridge.ENGINE_MYTTS.equals(currentMode));
                addEngineOptionRow(engineListBox,
                        shortEngineTitle(eng),
                        eng.packageName,
                        active,
                        () -> selectEngine(eng.packageName));
            }
            refreshSileroCard[0].run();
            refreshBuiltinVoices[0].run();
            reloadVoices.run();
            refreshScreenCard.run();
        };

        refreshAll.run();
        setContentView(outer);
    }

    private void selectEngine(String engineValue) {
        VoiceSettings.setTtsEngine(this, engineValue);
        VoiceSettings.setTtsVoice(this, "");
        TtsBridge.shutdownAsync();
        if (refreshAll != null) {
            try {
                refreshAll.run();
            } catch (Throwable t) {
                android.util.Log.w("GboardTts", "refreshAll failed after selectEngine", t);
            }
        }
    }

    private static String shortEngineTitle(TtsBridge.EngineEntry eng) {
        if ("com.google.android.tts".equals(eng.packageName)) return "Google TTS";
        if (eng.isMyTts) return "MyTTS";
        return eng.label;
    }

    private void addEngineOptionRow(LinearLayout parent, String title, String subtitle,
                                    boolean active, Runnable onClick) {
        int bg = active ? colorPrimaryContainer : colorCardElevated;
        int fg = active ? colorOnPrimaryContainer : colorTextPrimary;
        int subFg = active ? colorOnPrimaryContainer : colorTextSecondary;

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(10), dp(14), dp(10));
        row.setBackground(makeRipplePill(bg, 14));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> onClick.run());

        TextView t = new TextView(this);
        t.setText((active ? "\u2713  " : "") + title);
        t.setTextColor(fg);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        t.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextColor(subFg);
        s.setAlpha(active ? 0.85f : 1f);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        s.setSingleLine(true);
        s.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = dp(2);
        row.addView(s, sLp);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        lp.topMargin = dp(6);
        parent.addView(row, lp);
    }

    private void showM3VoicePickerDialog(List<TtsBridge.VoiceEntry> allVoices,
                                         String samplePhrase,
                                         Runnable onPicked) {
        if (allVoices.isEmpty()) {
            if (TtsBridge.isMyTtsInstalled(this)) {
                TtsBridge.openMyTtsPickVoiceDialog(this);
            } else {
                Toast.makeText(this,
                        "Этот движок не возвращает список голосов \u2014 используется голос по умолчанию.",
                        Toast.LENGTH_SHORT).show();
            }
            return;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(colorBg);
        root.setPadding(dp(14), dp(14), dp(14), dp(14));

        TextView title = new TextView(this);
        title.setText("Выбор голоса");
        title.setTextColor(colorTextPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams frLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        frLp.topMargin = dp(10);
        frLp.bottomMargin = dp(10);

        final int[] activeFilter = {FILTER_ALL};
        String[] chipNames = {"Все", "RU", "EN", "Офлайн"};
        Button[] chips = new Button[4];
        for (int i = 0; i < 4; i++) {
            chips[i] = makePillButton(chipNames[i], false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
            if (i < 3) lp.rightMargin = dp(6);
            filterRow.addView(chips[i], lp);
        }
        root.addView(filterRow, frLp);

        ScrollView scroll = new ScrollView(this);
        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listBox);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(340));
        scLp.bottomMargin = dp(12);
        root.addView(scroll, scLp);

        Button closeBtn = makePillButton("Закрыть", false);
        root.addView(closeBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        final AlertDialog[] dlgRef = new AlertDialog[1];
        final Runnable[] renderList = new Runnable[1];
        renderList[0] = () -> {
            for (int i = 0; i < chips.length; i++) {
                boolean active = (activeFilter[0] == i);
                chips[i].setBackground(makeRipplePill(active ? colorPrimaryContainer : colorCardElevated, 16));
                chips[i].setTextColor(active ? colorOnPrimaryContainer : colorTextPrimary);
            }

            listBox.removeAllViews();
            String currentVoice = VoiceSettings.getTtsVoice(this);

            addVoiceRow(listBox,
                    "По умолчанию движка",
                    "Стандартный голос системы",
                    currentVoice.isEmpty(),
                    () -> {
                        VoiceSettings.setTtsVoice(this, "");
                        onPicked.run();
                        if (dlgRef[0] != null) dlgRef[0].dismiss();
                    },
                    () -> {
                        VoiceSettings.setTtsVoice(this, "");
                        TtsBridge.speakText(this, samplePhrase.isEmpty() ? "Привет!" : samplePhrase);
                    });

            int shown = 0;
            for (TtsBridge.VoiceEntry v : allVoices) {
                if (activeFilter[0] == FILTER_RU && !"ru".equals(v.languageCode)) continue;
                if (activeFilter[0] == FILTER_EN && !"en".equals(v.languageCode)) continue;
                if (activeFilter[0] == FILTER_OFFLINE && !v.offline) continue;
                shown++;
                boolean active = v.name.equals(currentVoice);
                String meta = (v.offline ? "Офлайн" : "Онлайн")
                        + (v.localeTag.isEmpty() ? "" : " \u00b7 " + v.localeTag);
                addVoiceRow(listBox, v.displayName, meta, active,
                        () -> {
                            VoiceSettings.setTtsVoice(this, v.name);
                            onPicked.run();
                            if (dlgRef[0] != null) dlgRef[0].dismiss();
                        },
                        () -> {
                            VoiceSettings.setTtsVoice(this, v.name);
                            onPicked.run();
                            TtsBridge.speakText(this, samplePhrase.isEmpty() ? "Привет!" : samplePhrase);
                            renderList[0].run();
                        });
                if (shown >= 80) break;
            }
            if (shown == 0) {
                TextView empty = new TextView(this);
                empty.setText("Нет голосов по выбранному фильтру");
                empty.setTextColor(colorTextSecondary);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(dp(8), dp(18), dp(8), dp(18));
                listBox.addView(empty);
            }
        };

        for (int i = 0; i < 4; i++) {
            final int filterIdx = i;
            chips[i].setOnClickListener(v -> {
                activeFilter[0] = filterIdx;
                renderList[0].run();
            });
        }
        renderList[0].run();

        AlertDialog dlg = new AlertDialog.Builder(this).setView(root).create();
        dlgRef[0] = dlg;
        closeBtn.setOnClickListener(v -> dlg.dismiss());
        dlg.show();
        Window w = dlg.getWindow();
        if (w != null) {
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private void addVoiceRow(LinearLayout parent, String title, String meta,
                             boolean active, Runnable onSelect, Runnable onPreview) {
        int bg = active ? colorPrimaryContainer : colorCard;
        int fg = active ? colorOnPrimaryContainer : colorTextPrimary;
        int subFg = active ? colorOnPrimaryContainer : colorTextSecondary;

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(13), dp(8), dp(10), dp(8));
        row.setBackground(makeRipplePill(bg, 14));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> onSelect.run());

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText((active ? "\u2713  " : "") + title);
        t.setTextColor(fg);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(t);

        TextView m = new TextView(this);
        m.setText(meta != null ? meta : "");
        m.setTextColor(subFg);
        m.setAlpha(active ? 0.85f : 1f);
        m.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        m.setSingleLine(true);
        m.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mLp.topMargin = dp(2);
        textCol.addView(m, mLp);

        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView playBtn = new TextView(this);
        playBtn.setText("\u25b6");
        playBtn.setGravity(Gravity.CENTER);
        playBtn.setTextColor(fg);
        playBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        playBtn.setBackground(makeRipplePill(colorCardElevated, 10));
        playBtn.setOnClickListener(v -> onPreview.run());
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        pLp.leftMargin = dp(8);
        row.addView(playBtn, pLp);

        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
        rLp.topMargin = dp(6);
        parent.addView(row, rLp);
    }

    private void showAddStressWordDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(colorBg);
        box.setPadding(dp(16), dp(14), dp(16), dp(12));

        TextView hint = new TextView(this);
        hint.setText("Введите одно слово \u2014 MyTTS откроет диалог расстановки ударения («+» перед ударной гласной).");
        hint.setTextColor(colorTextSecondary);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        box.addView(hint);

        EditText wordInput = new EditText(this);
        wordInput.setSingleLine(true);
        wordInput.setTextColor(colorTextPrimary);
        wordInput.setHintTextColor(colorTextSecondary);
        wordInput.setHint("Например: замок");
        wordInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorCard);
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), isDark ? 0xFF313545 : 0xFFD6DCE6);
        wordInput.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        box.addView(wordInput, lp);

        new AlertDialog.Builder(this)
                .setTitle("Добавить ударение (MyTTS)")
                .setView(box)
                .setPositiveButton("Открыть MyTTS", (d, w) -> {
                    String word = wordInput.getText() != null ? wordInput.getText().toString().trim() : "";
                    TtsBridge.openAddStress(this, word);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // === Material 3 Expressive UI builders ===

    private TextView makeGroupLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(colorAccent);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            tv.setLetterSpacing(0.02f);
        }
        tv.setPadding(dp(12), dp(20), dp(12), dp(8));
        return tv;
    }

    private LinearLayout makeGroupCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        return card;
    }

    private void addTileToGroup(LinearLayout group, View tile) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(2);
        group.addView(tile, lp);
    }

    private void applyExpressiveGroupCorners(LinearLayout group) {
        if (group == null) return;
        List<View> visible = new ArrayList<>();
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE) {
                visible.add(child);
            }
        }
        int n = visible.size();
        float outerR = dp(22);
        float innerR = dp(5);
        for (int i = 0; i < n; i++) {
            View v = visible.get(i);
            float topR = (i == 0) ? outerR : innerR;
            float botR = (i == n - 1) ? outerR : innerR;
            float[] radii = {topR, topR, topR, topR, botR, botR, botR, botR};
            v.setBackground(makeRippleRoundedBg(colorCard, radii));
            if (v.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v.getLayoutParams();
                lp.bottomMargin = (i == n - 1) ? 0 : dp(2);
                v.setLayoutParams(lp);
            }
        }
    }

    private android.graphics.drawable.Drawable makeRippleRoundedBg(int fillColor, float[] radii) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(fillColor);
        content.setCornerRadii(radii);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadii(radii);
            return new RippleDrawable(ColorStateList.valueOf(colorRipple), content, mask);
        }
        return content;
    }

    private android.graphics.drawable.Drawable makeRipplePill(int fillColor, int radiusDp) {
        return makeRippleRoundedBg(fillColor, new float[]{
                dp(radiusDp), dp(radiusDp), dp(radiusDp), dp(radiusDp),
                dp(radiusDp), dp(radiusDp), dp(radiusDp), dp(radiusDp)});
    }

    private View makeLeadingIconBadge(int iconId, int tone) {
        int bgCol;
        int fgCol;
        if (tone == TONE_TERTIARY) {
            bgCol = colorTertiaryContainer;
            fgCol = colorOnTertiaryContainer;
        } else if (tone == TONE_SECONDARY) {
            bgCol = colorSecondaryContainer;
            fgCol = colorOnSecondaryContainer;
        } else {
            bgCol = colorPrimaryContainer;
            fgCol = colorOnPrimaryContainer;
        }
        FrameLayout badge = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgCol);
        bg.setCornerRadius(dp(13));
        badge.setBackground(bg);
        badge.addView(VoiceSettingsIcons.createIcon(this, iconId, fgCol),
                new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(40), dp(40));
        lp.rightMargin = dp(14);
        badge.setLayoutParams(lp);
        return badge;
    }

    private TextView addMenuRow(LinearLayout card, int iconId, int tone, String title, String subtitle, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(13), dp(14), dp(13));
        row.setClickable(true);
        row.setFocusable(true);
        if (onClick != null) {
            row.setOnClickListener(v -> onClick.run());
        }

        row.addView(makeLeadingIconBadge(iconId, tone));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(colorTextPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(t);

        TextView sub = new TextView(this);
        sub.setText(subtitle);
        sub.setTextColor(colorTextSecondary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setPadding(0, dp(2), 0, 0);
        textCol.addView(sub);

        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        View chevron = VoiceSettingsIcons.createIcon(this, VoiceSettingsIcons.ICON_CHEVRON, colorTextSecondary);
        LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        chevLp.leftMargin = dp(8);
        row.addView(chevron, chevLp);

        addTileToGroup(card, row);
        return sub;
    }

    private interface IntConsumer {
        void accept(int val);
    }

    private interface BoolConsumer {
        void accept(boolean checked);
    }

    private void addSliderTile(LinearLayout card, String title, int minVal, int maxVal,
                               int currentVal, String unit, IntConsumer onSave) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(16), dp(13), dp(16), dp(10));

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);

        TextView lbl = new TextView(this);
        lbl.setText(title);
        lbl.setTextColor(colorTextPrimary);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        hdr.addView(lbl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView valTv = new TextView(this);
        valTv.setText(currentVal + unit);
        valTv.setTextColor(colorAccent);
        valTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        valTv.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.addView(valTv);
        tile.addView(hdr);

        int span = Math.max(1, maxVal - minVal);
        SeekBar sb = new SeekBar(this);
        sb.setMax(span);
        sb.setProgress(Math.max(0, Math.min(span, currentVal - minVal)));
        sb.setThumbTintList(ColorStateList.valueOf(colorAccent));
        sb.setProgressTintList(ColorStateList.valueOf(colorAccent));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(isDark ? 0xFF313545 : 0xFFD6DCE6));
        sb.setPadding(dp(4), dp(8), dp(4), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = minVal + progress;
                valTv.setText(v + unit);
                if (fromUser) onSave.accept(v);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        tile.addView(sb);
        addTileToGroup(card, tile);
    }

    private void addSwitchRow(LinearLayout card, int iconId, int tone, String title,
                              String subtitle, boolean checked, BoolConsumer cb) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(13), dp(14), dp(13));
        row.addView(makeLeadingIconBadge(iconId, tone));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(colorTextPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(t);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(colorTextSecondary);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            sub.setPadding(0, dp(2), 0, 0);
            textCol.addView(sub);
        }

        Switch sw = new Switch(this);
        sw.setChecked(checked);
        styleSwitch(sw);
        sw.setOnCheckedChangeListener((b, isChecked) -> cb.accept(isChecked));
        row.setOnClickListener(v -> sw.toggle());

        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        swLp.leftMargin = dp(10);
        row.addView(sw, swLp);
        addTileToGroup(card, row);
    }

    private void styleSwitch(Switch sw) {
        GradientDrawable trackOn = new GradientDrawable();
        trackOn.setShape(GradientDrawable.RECTANGLE);
        trackOn.setCornerRadius(dp(16));
        trackOn.setColor(colorAccent);
        trackOn.setSize(dp(50), dp(30));

        GradientDrawable trackOff = new GradientDrawable();
        trackOff.setShape(GradientDrawable.RECTANGLE);
        trackOff.setCornerRadius(dp(16));
        trackOff.setColor(isDark ? 0xFF2B303B : 0xFFE1E6EF);
        trackOff.setStroke(dp(2), isDark ? 0xFF636D80 : 0xFF8C96A8);
        trackOff.setSize(dp(50), dp(30));

        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, trackOn);
        track.addState(new int[]{}, trackOff);

        GradientDrawable thumbOn = new GradientDrawable();
        thumbOn.setShape(GradientDrawable.OVAL);
        thumbOn.setColor(isDark ? 0xFF0A2E6F : Color.WHITE);
        thumbOn.setSize(dp(24), dp(24));
        thumbOn.setStroke(dp(3), Color.TRANSPARENT);

        GradientDrawable thumbOff = new GradientDrawable();
        thumbOff.setShape(GradientDrawable.OVAL);
        thumbOff.setColor(isDark ? 0xFF9BA5B8 : 0xFF687387);
        thumbOff.setSize(dp(20), dp(20));
        thumbOff.setStroke(dp(5), Color.TRANSPARENT);

        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{android.R.attr.state_checked}, thumbOn);
        thumb.addState(new int[]{}, thumbOff);

        sw.setTrackDrawable(track);
        sw.setThumbDrawable(thumb);
        sw.setShowText(false);
    }

    private void scrollToView(ScrollView scroll, View target) {
        if (scroll == null || target == null) return;
        scroll.post(() -> {
            try {
                int y = Math.max(0, target.getTop() - dp(8));
                scroll.smoothScrollTo(0, y);
            } catch (Throwable ignored) {
            }
        });
    }

    private Button makeCompactPillButton(String text, boolean primary) {
        Button b = makePillButton(text, primary);
        b.setSingleLine(false);
        b.setMaxLines(2);
        b.setEllipsize(null);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        b.setPadding(dp(8), dp(8), dp(8), dp(8));
        b.setMinimumHeight(dp(42));
        b.setMinHeight(dp(42));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            b.setAutoSizeTextTypeUniformWithConfiguration(10, 13, 1, TypedValue.COMPLEX_UNIT_SP);
        }
        return b;
    }

    private Button makePillButton(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(primary ? colorOnPrimaryContainer : colorTextPrimary);
        b.setAllCaps(false);
        b.setSingleLine(true);
        b.setEllipsize(TextUtils.TruncateAt.END);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(makeRipplePill(primary ? colorPrimaryContainer : colorCardElevated, 20));
        b.setGravity(Gravity.CENTER);
        b.setMinimumHeight(dp(40));
        b.setMinHeight(dp(40));
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setPadding(dp(14), dp(8), dp(14), dp(8));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            b.setStateListAnimator(null);
        }
        return b;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
