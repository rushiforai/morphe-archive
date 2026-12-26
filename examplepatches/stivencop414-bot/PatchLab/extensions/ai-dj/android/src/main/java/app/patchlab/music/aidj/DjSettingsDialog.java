package app.patchlab.music.aidj;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * Redesigned PatchLab AI DJ Settings as a native 92% Bottom Sheet (Vista 3) matching the HTML prototype:
 * - Drag handle + light header with circular X button (no bottom "Cerrar" stealing screen height)
 * - 5 horizontally scrollable tabs: General, Cerebro y Voz, Música, YT Music, Diagnóstico
 * - Clean Slate + Mint cards (#0B1116 / #131B22 / #1C2731 / #10D9A0)
 * - API Key field with "Guardada ✓" badge + show/hide + "Editar" toggle
 * - Plain muted help text with subtle info icon (no boxed noise)
 * - Differentiated primary Mint + secondary outline action buttons + left-aligned accordions
 * - Dedicated Diagnóstico tab with monospace log console & "Copiar log" button
 */
public final class DjSettingsDialog {

    private static final String MUSIC_PREFS_NAME = "patchlab_music_prefs";

    private static final int SURFACE_BASE = DjBrandViews.SURFACE_BASE;
    private static final int SURFACE_CARD = DjBrandViews.SURFACE_CARD;
    private static final int SURFACE_CONTROL = DjBrandViews.SURFACE_CONTROL;
    private static final int BORDER_SUBTLE = DjBrandViews.BORDER_SUBTLE;
    private static final int DIVIDER_SUBTLE = DjBrandViews.DIVIDER_SUBTLE;
    private static final int MINT = DjBrandViews.MINT;
    private static final int MINT_SOFT = DjBrandViews.MINT_SOFT;
    private static final int MINT_BORDER = DjBrandViews.MINT_BORDER;
    private static final int DANGER = DjBrandViews.DANGER;
    private static final int TEXT_PRIMARY = DjBrandViews.TEXT_PRIMARY;
    private static final int TEXT_SLATE = DjBrandViews.TEXT_SLATE;

    private static String t(String es, String en) {
        return DjI18n.t(es, en);
    }

    private static String[] getTabLabels() {
        return new String[] {
                t("General", "General"),
                t("Cerebro y Voz", "Brain & Voice"),
                t("Música", "Music"),
                "YT Music",
                t("Diagnóstico", "Diagnostics")
        };
    }

    private DjSettingsDialog() {}

    public static void show(final Context ctx) {
        show(ctx, 1); // Default to Cerebro y Voz / Brain & Voice
    }

    static void showBrainVoice(Context ctx) {
        show(ctx, 1);
    }

    private static void show(final Context ctx, int initialTab) {
        if (ctx == null) return;
        DjI18n.init(ctx);
        final Handler main = new Handler(Looper.getMainLooper());
        final DjCore core = DjCore.get();
        final float dp = ctx.getResources().getDisplayMetrics().density;
        final DisplayMetrics dm = ctx.getResources().getDisplayMetrics();

        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout sheet = new LinearLayout(ctx);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(SURFACE_BASE);
        float topRad = 26f * dp;
        sheetBg.setCornerRadii(new float[] { topRad, topRad, topRad, topRad, 0f, 0f, 0f, 0f });
        sheetBg.setStroke((int) Math.max(1f, dp), 0x1AFFFFFF);
        sheet.setBackground(sheetBg);

        // Top drag handle
        LinearLayout handleWrap = new LinearLayout(ctx);
        handleWrap.setGravity(Gravity.CENTER);
        handleWrap.setPadding(0, (int) (10 * dp), 0, (int) (4 * dp));
        View handle = new View(ctx);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x33FFFFFF);
        hBg.setCornerRadius(99f * dp);
        handle.setBackground(hBg);
        handle.setLayoutParams(new LinearLayout.LayoutParams((int) (40 * dp), (int) (4 * dp)));
        handleWrap.addView(handle);
        sheet.addView(handleWrap);

        // Fixed Header with language quick-picker & circular X
        LinearLayout headerBox = new LinearLayout(ctx);
        headerBox.setOrientation(LinearLayout.HORIZONTAL);
        headerBox.setGravity(Gravity.CENTER_VERTICAL);
        headerBox.setPadding((int) (18 * dp), (int) (6 * dp), (int) (16 * dp), (int) (10 * dp));

        FrameLayout logoCircle = new FrameLayout(ctx);
        int cPx = (int) (36 * dp);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(cPx, cPx);
        cLp.rightMargin = (int) (12 * dp);
        logoCircle.setLayoutParams(cLp);
        styleCircle(logoCircle, MINT_SOFT, 0x4D10D9A0, dp);
        DjBrandViews.DjEqualizerBarsView logoEq = new DjBrandViews.DjEqualizerBarsView(ctx);
        logoEq.setBarColor(MINT);
        logoEq.setMode(DjBrandViews.DjEqualizerBarsView.MODE_LIVE);
        logoEq.setLayoutParams(new FrameLayout.LayoutParams((int) (14 * dp), (int) (14 * dp), Gravity.CENTER));
        logoCircle.addView(logoEq);
        headerBox.addView(logoCircle);

        LinearLayout headerTitles = new LinearLayout(ctx);
        headerTitles.setOrientation(LinearLayout.VERTICAL);
        headerTitles.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        headerTitles.addView(makeText(ctx, "PatchLab AI DJ", 16, Color.WHITE, true));
        headerTitles.addView(makeText(ctx, t("Mezclador · Sin anuncios · Sin Premium", "Mixer · Ad-free · No Premium"), 11, 0xCC94A3B8, false));
        headerBox.addView(headerTitles);

        final String[] tabs = getTabLabels();
        final int[] activeIdx = new int[] { Math.max(0, Math.min(tabs.length - 1, initialTab)) };

        TextView langToggleChip = makeText(ctx, DjI18n.isSpanish() ? "ES" : "EN", 11, MINT, true);
        langToggleChip.setPadding((int) (10 * dp), (int) (8 * dp), (int) (10 * dp), (int) (8 * dp));
        styleRounded(langToggleChip, SURFACE_CARD, BORDER_SUBTLE, 99f * dp, dp);
        langToggleChip.setClickable(true);
        langToggleChip.setFocusable(true);
        langToggleChip.setContentDescription(t("Cambiar idioma", "Change language"));
        LinearLayout.LayoutParams ltLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ltLp.rightMargin = (int) (8 * dp);
        langToggleChip.setLayoutParams(ltLp);
        langToggleChip.setOnClickListener(v -> {
            final String[] labels = new String[] {
                    t("Automático (sistema)", "Automatic (system)"),
                    "English",
                    "Español"
            };
            final String[] vals = new String[] { "auto", "en", "es" };
            String cur = DjI18n.getUiLanguage();
            int checked = "en".equals(cur) ? 1 : ("es".equals(cur) ? 2 : 0);
            new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(t("Idioma / Language", "Language / Idioma"))
                    .setSingleChoiceItems(labels, checked, (d, which) -> {
                        DjI18n.setUiLanguage(vals[which]);
                        DjUiController.refreshIndicator();
                        DjConsoleSheet.onUiLanguageChanged(ctx);
                        d.dismiss();
                        dialog.dismiss();
                        show(ctx, activeIdx[0]);
                    })
                    .setNegativeButton(t("Cancelar", "Cancel"), null)
                    .show();
        });
        headerBox.addView(langToggleChip);

        FrameLayout closeBtn = new FrameLayout(ctx);
        int xPx = (int) (40 * dp);
        closeBtn.setLayoutParams(new LinearLayout.LayoutParams(xPx, xPx));
        styleCircle(closeBtn, SURFACE_CARD, BORDER_SUBTLE, dp);
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        closeBtn.setContentDescription(t("Cerrar ajustes", "Close settings"));
        DjBrandViews.DjIconView xIcon = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.CLOSE, TEXT_PRIMARY);
        xIcon.setLayoutParams(new FrameLayout.LayoutParams((int) (18 * dp), (int) (18 * dp), Gravity.CENTER));
        closeBtn.addView(xIcon);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        headerBox.addView(closeBtn);
        sheet.addView(headerBox);

        // Horizontally scrollable 5-tab bar (never squeezes text!)
        HorizontalScrollView tabScroll = new HorizontalScrollView(ctx);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.setPadding((int) (14 * dp), (int) (2 * dp), (int) (14 * dp), (int) (10 * dp));
        LinearLayout tabBar = new LinearLayout(ctx);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabScroll.addView(tabBar);
        sheet.addView(tabScroll);
        sheet.addView(makeDivider(ctx, dp));

        // Scrollable tab content body
        ScrollView bodyScroll = new ScrollView(ctx);
        bodyScroll.setFillViewport(true);
        bodyScroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        final LinearLayout content = new LinearLayout(ctx);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding((int) (16 * dp), (int) (14 * dp), (int) (16 * dp), (int) (24 * dp));
        bodyScroll.addView(content);
        sheet.addView(bodyScroll);

        final TextView[] tabButtons = new TextView[tabs.length];
        final Runnable[] renderers = new Runnable[tabs.length];

        final Runnable refreshTabStyles = () -> {
            for (int i = 0; i < tabButtons.length; i++) {
                boolean sel = (i == activeIdx[0]);
                styleRounded(tabButtons[i], sel ? MINT_SOFT : SURFACE_CARD,
                        sel ? 0x6610D9A0 : Color.TRANSPARENT, 12f * dp, dp);
                tabButtons[i].setTextColor(sel ? MINT : 0xFFCBD5E1);
                tabButtons[i].setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            }
        };

        final Runnable reopenCurrent = () -> {
            dialog.dismiss();
            show(ctx, activeIdx[0]);
        };

        renderers[0] = () -> renderGeneralTab(ctx, content, core, main, dp, reopenCurrent);
        renderers[1] = () -> renderBrainVoiceTab(ctx, content, core, main, dp);
        renderers[2] = () -> renderMusicTab(ctx, content, core, main, dp);
        renderers[3] = () -> renderYouTubeMusicTab(ctx, content, dp);
        renderers[4] = () -> renderDiagnosticsTab(ctx, content, core, dp);

        for (int i = 0; i < tabs.length; i++) {
            final int idx = i;
            TextView tb = makeText(ctx, tabs[i], 12, 0xFFCBD5E1, false);
            tb.setSingleLine(true);
            tb.setPadding((int) (14 * dp), (int) (8 * dp), (int) (14 * dp), (int) (8 * dp));
            tb.setClickable(true);
            tb.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = (int) (6 * dp);
            tb.setLayoutParams(lp);
            tb.setOnClickListener(v -> {
                activeIdx[0] = idx;
                refreshTabStyles.run();
                content.removeAllViews();
                renderers[idx].run();
                bodyScroll.scrollTo(0, 0);
            });
            tabButtons[i] = tb;
            tabBar.addView(tb);
        }

        refreshTabStyles.run();
        renderers[activeIdx[0]].run();

        dialog.setContentView(sheet);
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, (int) (dm.heightPixels * 0.92f));
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            w.setGravity(Gravity.BOTTOM);
        }
    }

    // ==================== TAB 0: GENERAL ====================
    private static void renderGeneralTab(Context ctx, LinearLayout root, DjCore core, Handler main, float dp, Runnable reopenSelf) {
        LinearLayout mainCard = makeCard(ctx, dp);

        Switch enableSw = makeSwitchRow(ctx, mainCard, t("Activar DJ Ambiente", "Enable Ambient DJ"),
                t("YouTube Music controla tu música; el DJ solo anima", "YouTube Music controls your music; the DJ just hosts"),
                DjSettings.isEnabled(), dp);
        enableSw.setOnCheckedChangeListener((b, c) -> {
            core.setEnabled(c);
            toast(ctx, c ? t("DJ Ambiente activado", "Ambient DJ enabled") : t("DJ Ambiente desactivado", "Ambient DJ disabled"));
        });
        mainCard.addView(makeDivider(ctx, dp));

        Switch midSongSw = makeSwitchRow(ctx, mainCard, t("Intervenir a medio tema", "Speak mid-song"),
                t("Comentarios breves durante la canción", "Brief remarks while a song is playing"),
                DjSettings.isAllowMidSongInterrupt(), dp);
        midSongSw.setOnCheckedChangeListener((b, c) -> DjSettings.setAllowMidSongInterrupt(c));
        mainCard.addView(makeDivider(ctx, dp));

        Switch pillSw = makeSwitchRow(ctx, mainCard, t("Mostrar píldora flotante", "Show floating pill"),
                t("Visible sobre el reproductor de YouTube Music", "Visible over the YouTube Music player"),
                DjSettings.isShowPlayerButton(), dp);
        pillSw.setOnCheckedChangeListener((b, c) -> {
            DjSettings.setShowPlayerButton(c);
            DjUiController.refreshIndicator();
        });
        mainCard.addView(makeDivider(ctx, dp));

        Switch longPressSw = makeSwitchRow(ctx, mainCard, t("Gesto de pulsación larga", "Long-press gesture"),
                t("Mantener la píldora dispara «Hablar ahora»", "Holding the pill triggers \"Speak now\""),
                DjSettings.isLongPressSpeakEnabled(), dp);
        longPressSw.setOnCheckedChangeListener((b, c) -> DjSettings.setLongPressSpeakEnabled(c));

        root.addView(mainCard);

        // Language & Rhythm card
        LinearLayout langCard = makeCard(ctx, dp);
        langCard.addView(makeSectionHeading(ctx, t("Idioma y ritmo", "Language & pacing"), dp));

        langCard.addView(makeFieldLabel(ctx, t("Idioma del menú / Menu language", "Menu language / Idioma del menú"), dp));
        final String[] uiLangVals = new String[] { "auto", "en", "es" };
        final String[] uiLangLabels = new String[] {
                t("Automático (sistema)", "Automatic (system)"),
                "English",
                "Español"
        };
        String curUiLang = DjI18n.getUiLanguage();
        int uiSel = "en".equals(curUiLang) ? 1 : ("es".equals(curUiLang) ? 2 : 0);
        Spinner uiLangSp = makeCleanSpinner(ctx, uiLangLabels, uiSel, dp);
        final boolean[] uiLangInit = { true };
        uiLangSp.setOnItemSelectedListener(onSelect(pos -> {
            if (uiLangInit[0]) {
                uiLangInit[0] = false;
                return;
            }
            String chosen = uiLangVals[pos];
            if (!chosen.equals(DjI18n.getUiLanguage())) {
                DjI18n.setUiLanguage(chosen);
                DjUiController.refreshIndicator();
                DjConsoleSheet.onUiLanguageChanged(ctx);
                if (reopenSelf != null) reopenSelf.run();
            }
        }));
        langCard.addView(uiLangSp);

        langCard.addView(makeFieldLabel(ctx, t("Idioma de voz del DJ", "DJ spoken language"), dp));
        DjSettings.Language[] langs = DjSettings.Language.values();
        String[] langLabels = new String[langs.length];
        int lSel = 0;
        for (int i = 0; i < langs.length; i++) {
            langLabels[i] = langs[i].label();
            if (langs[i] == DjSettings.getLanguage()) lSel = i;
        }
        Spinner langSp = makeCleanSpinner(ctx, langLabels, lSel, dp);
        langSp.setOnItemSelectedListener(onSelect(pos -> DjSettings.setLanguage(langs[pos])));
        langCard.addView(langSp);

        langCard.addView(makeFieldLabel(ctx, t("Frecuencia de intervención", "Intervention frequency"), dp));
        DjSettings.Frequency[] freqs = DjSettings.Frequency.values();
        String[] freqLabels = new String[freqs.length];
        int fSel = 0;
        for (int i = 0; i < freqs.length; i++) {
            freqLabels[i] = freqs[i].label();
            if (freqs[i] == DjSettings.getFrequency()) fSel = i;
        }
        Spinner freqSp = makeCleanSpinner(ctx, freqLabels, fSel, dp);
        freqSp.setOnItemSelectedListener(onSelect(pos -> DjSettings.setFrequency(freqs[pos])));
        langCard.addView(freqSp);

        langCard.addView(makeFieldLabel(ctx, t("Personalidad del DJ", "Host persona"), dp));
        DjSettings.HostPersona[] personas = DjSettings.HostPersona.values();
        String[] personaLabels = new String[personas.length];
        int pSel = 0;
        for (int i = 0; i < personas.length; i++) {
            personaLabels[i] = personas[i].label();
            if (personas[i] == DjSettings.getHostPersona()) pSel = i;
        }
        Spinner personaSp = makeCleanSpinner(ctx, personaLabels, pSel, dp);
        personaSp.setOnItemSelectedListener(onSelect(pos -> DjSettings.setHostPersona(personas[pos])));
        langCard.addView(personaSp);

        Switch segSw = makeSimpleSwitch(ctx, t("Segmentos variados de radio (rachas, álbum, hora, chispa)",
                "Rotating radio segments (streaks, album, time, wit)"), DjSettings.isShowSegmentsEnabled(), dp);
        segSw.setOnCheckedChangeListener((b, c) -> DjSettings.setShowSegmentsEnabled(c));
        langCard.addView(segSw);

        langCard.addView(makeFieldLabel(ctx, t("Uso de tu nombre", "Listener name frequency"), dp));
        DjSettings.NameFrequency[] nameFreqs = DjSettings.NameFrequency.values();
        String[] nfLabels = new String[nameFreqs.length];
        int nfSel = 0;
        for (int i = 0; i < nameFreqs.length; i++) {
            nfLabels[i] = nameFreqs[i].label();
            if (nameFreqs[i] == DjSettings.getNameFrequency()) nfSel = i;
        }
        Spinner nameFreqSp = makeCleanSpinner(ctx, nfLabels, nfSel, dp);
        nameFreqSp.setOnItemSelectedListener(onSelect(pos -> DjSettings.setNameFrequency(nameFreqs[pos])));
        langCard.addView(nameFreqSp);

        langCard.addView(makeFieldLabel(ctx, t("Tu nombre (opcional)", "Your name (optional)"), dp));
        final EditText nameEt = makeInput(ctx, t("Cómo te puede llamar el DJ", "How the DJ should address you"), dp);
        nameEt.setText(DjSettings.getListenerName());
        langCard.addView(nameEt);
        langCard.addView(makeInfoHint(ctx, t(
                "Por defecto se usa muy rara vez (cada ~12 locuciones y 20 min, nunca al arrancar). Cambia «Uso de tu nombre» a Nunca para desactivarlo por completo.",
                "By default it's used very rarely (every ~12 remarks & 20 min, never on session start). Set \"Listener name frequency\" to Never to disable it completely."), dp));

        Button saveNameBtn = makeSecondaryBtn(ctx, t("Guardar nombre", "Save name"), dp);
        saveNameBtn.setOnClickListener(v -> {
            DjSettings.setListenerName(nameEt.getText().toString().trim());
            toast(ctx, t("Nombre guardado", "Name saved"));
        });
        langCard.addView(saveNameBtn);
        root.addView(langCard);

        // Collapsible personality tuning
        LinearLayout persBody = new LinearLayout(ctx);
        persBody.setOrientation(LinearLayout.VERTICAL);
        persBody.addView(makeSeekRow(ctx, t("Energía del DJ", "DJ energy"), 10, 100, DjSettings.getEnergyLevel(), "%", DjSettings::setEnergyLevel, dp));
        persBody.addView(makeSeekRow(ctx, t("Humor / espontaneidad", "Humor / spontaneity"), 0, 100, DjSettings.getHumorLevel(), "%", DjSettings::setHumorLevel, dp));
        persBody.addView(makeSeekRow(ctx, t("Duración máxima al hablar", "Max speech duration"), 4, 20, DjSettings.getMaxSpeechSeconds(), " s", DjSettings::setMaxSpeechSeconds, dp));
        persBody.addView(makeSeekRow(ctx, t("Intervalo personalizado", "Custom interval"), 1, 60, DjSettings.getCustomIntervalMinutes(), " min", DjSettings::setCustomIntervalMinutes, dp));
        root.addView(makeLeftAccordion(ctx, t("Ajustes de personalidad y ritmo", "Personality & pacing settings"), persBody, dp));
    }

    // ==================== TAB 1: CEREBRO Y VOZ / BRAIN & VOICE ====================
    private static void renderBrainVoiceTab(Context ctx, LinearLayout root, DjCore core, Handler main, float dp) {
        // --- BLOQUE 1: CEREBRO DEL DJ ---
        root.addView(makeSectionHeading(ctx, t("Cerebro del DJ", "DJ Brain"), dp));
        final LlmProviderConfig cfg = DjSettings.getBrainPrimaryConfig();

        root.addView(makeFieldLabel(ctx, t("Preset rápido de proveedor", "Quick provider preset"), dp));
        final LlmProviderConfig.Preset[] brainPresets = LlmProviderConfig.Preset.values();
        String[] presetLabels = new String[brainPresets.length + 1];
        presetLabels[0] = t("— Elegir preset rápido (opcional) —", "— Choose a quick preset (optional) —");
        for (int i = 0; i < brainPresets.length; i++) {
            presetLabels[i + 1] = brainPresets[i].displayLabel() + " · " + brainPresets[i].defaultModel;
        }
        Spinner presetSp = makeCleanSpinner(ctx, presetLabels, 0, dp);
        root.addView(presetSp);

        root.addView(makeFieldLabel(ctx, t("Protocolo del endpoint", "Endpoint protocol"), dp));
        final LlmProviderConfig.Protocol[] protos = {
                LlmProviderConfig.Protocol.OPENAI_COMPATIBLE,
                LlmProviderConfig.Protocol.OPENAI_RESPONSES,
                LlmProviderConfig.Protocol.ANTHROPIC_MESSAGES,
                LlmProviderConfig.Protocol.GOOGLE_GEMINI
        };
        final String[] protoLabels = {
                "OpenAI Chat Completions",
                "OpenAI Responses API",
                "Claude Messages",
                "Google Gemini API"
        };
        int pSel = 0;
        for (int i = 0; i < protos.length; i++) {
            if (cfg.protocol == protos[i]
                    || (cfg.protocol == LlmProviderConfig.Protocol.OPENAI_CHAT && protos[i] == LlmProviderConfig.Protocol.OPENAI_COMPATIBLE)) {
                pSel = i;
                break;
            }
        }
        final Spinner protoSp = makeCleanSpinner(ctx, protoLabels, pSel, dp);
        root.addView(protoSp);

        root.addView(makeFieldLabel(ctx, t("Modelo", "Model"), dp));
        final EditText modelEt = makeInput(ctx, t("ID exacto del modelo en tu servidor", "Exact model ID on your server"), dp);
        modelEt.setText(cfg.modelId);
        root.addView(modelEt);

        root.addView(makeFieldLabel(ctx, t("URL de la API", "API URL"), dp));
        final EditText endpointEt = makeInput(ctx, t("https://tu-servidor/v1/chat/completions", "https://your-server/v1/chat/completions"), dp);
        endpointEt.setTypeface(Typeface.MONOSPACE);
        endpointEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        if (cfg.protocol == LlmProviderConfig.Protocol.GOOGLE_GEMINI) {
            endpointEt.setText(cfg.baseUrl.isEmpty() ? "" : cfg.baseUrl);
        } else {
            endpointEt.setText(cfg.baseUrl.isEmpty() && cfg.endpointPath.isEmpty() ? "" : cfg.resolvedEndpointUrl());
        }
        root.addView(endpointEt);

        // Redesigned API Key field with "Saved ✓" badge + show/hide + Edit button
        final boolean hasDirectBrainKey = DjSecurity.hasSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY);
        final boolean hasSharedBrainKey = !hasDirectBrainKey && DjSecurity.hasResolvedBrainKey(cfg, false);
        final boolean hasSavedBrainKey = hasDirectBrainKey || hasSharedBrainKey;
        LinearLayout keyHeader = new LinearLayout(ctx);
        keyHeader.setOrientation(LinearLayout.HORIZONTAL);
        keyHeader.setGravity(Gravity.CENTER_VERTICAL);
        keyHeader.setPadding(0, (int) (10 * dp), 0, (int) (4 * dp));
        TextView keyLbl = makeText(ctx, t("Clave API del cerebro", "Brain API key"), 12, 0xFFCBD5E1, true);
        keyLbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        keyHeader.addView(keyLbl);

        String initialBadgeText = hasDirectBrainKey ? t("Guardada ✓", "Saved ✓")
                : (hasSharedBrainKey ? t("Compartida con Voz ✓", "Shared with Voice ✓")
                : (!cfg.requiresApiKey ? t("Sin clave (local)", "No key (local)") : t("Sin clave", "No key")));
        final TextView keyBadge = makeText(ctx, initialBadgeText, 11,
                hasSavedBrainKey ? MINT : TEXT_SLATE, true);
        keyBadge.setPadding((int) (8 * dp), (int) (2 * dp), (int) (8 * dp), (int) (2 * dp));
        styleRounded(keyBadge, hasSavedBrainKey ? MINT_SOFT : SURFACE_CONTROL, Color.TRANSPARENT, 6f * dp, dp);
        keyHeader.addView(keyBadge);
        root.addView(keyHeader);

        LinearLayout keyRow = new LinearLayout(ctx);
        keyRow.setOrientation(LinearLayout.HORIZONTAL);
        keyRow.setGravity(Gravity.CENTER_VERTICAL);
        final EditText brainKeyEt = makePasswordInput(ctx,
                hasSavedBrainKey ? "••••••••••••••••" : t("Pega la clave de tu proveedor", "Paste your provider API key"), dp);
        brainKeyEt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        brainKeyEt.setEnabled(!hasSavedBrainKey);
        keyRow.addView(brainKeyEt);

        final boolean[] brainKeyVisible = { false };
        final TextView eyeBtn = makeText(ctx, t("Ver", "Show"), 11, TEXT_SLATE, true);
        eyeBtn.setPadding((int) (10 * dp), (int) (10 * dp), (int) (10 * dp), (int) (10 * dp));
        styleRounded(eyeBtn, SURFACE_CARD, BORDER_SUBTLE, 10f * dp, dp);
        LinearLayout.LayoutParams eyeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        eyeLp.leftMargin = (int) (6 * dp);
        eyeBtn.setLayoutParams(eyeLp);
        eyeBtn.setOnClickListener(v -> {
            brainKeyVisible[0] = !brainKeyVisible[0];
            brainKeyEt.setInputType(brainKeyVisible[0]
                    ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
                    : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD));
            eyeBtn.setText(brainKeyVisible[0] ? t("Ocultar", "Hide") : t("Ver", "Show"));
        });
        keyRow.addView(eyeBtn);

        final TextView editKeyBtn = makeText(ctx, hasSavedBrainKey ? t("Editar", "Edit") : t("Listo", "Done"), 11, TEXT_PRIMARY, true);
        editKeyBtn.setPadding((int) (10 * dp), (int) (10 * dp), (int) (10 * dp), (int) (10 * dp));
        styleRounded(editKeyBtn, SURFACE_CARD, BORDER_SUBTLE, 10f * dp, dp);
        LinearLayout.LayoutParams ekLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ekLp.leftMargin = (int) (6 * dp);
        editKeyBtn.setLayoutParams(ekLp);
        editKeyBtn.setOnClickListener(v -> {
            boolean nowEditing = !brainKeyEt.isEnabled();
            brainKeyEt.setEnabled(nowEditing);
            if (nowEditing) {
                brainKeyEt.setHint(t("Escribe la nueva clave API", "Enter new API key"));
                brainKeyEt.requestFocus();
                editKeyBtn.setText(t("Listo", "Done"));
                keyBadge.setText(t("Editando", "Editing"));
                keyBadge.setTextColor(0xFFCBD5E1);
                styleRounded(keyBadge, SURFACE_CONTROL, Color.TRANSPARENT, 6f * dp, dp);
            } else {
                editKeyBtn.setText(t("Editar", "Edit"));
                boolean saved = DjSecurity.hasSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY)
                        || !brainKeyEt.getText().toString().trim().isEmpty();
                keyBadge.setText(saved ? t("Guardada ✓", "Saved ✓") : t("Sin clave", "No key"));
                keyBadge.setTextColor(saved ? MINT : TEXT_SLATE);
                styleRounded(keyBadge, saved ? MINT_SOFT : SURFACE_CONTROL, Color.TRANSPARENT, 6f * dp, dp);
            }
        });
        keyRow.addView(editKeyBtn);
        root.addView(keyRow);

        root.addView(makeInfoHint(ctx, t(
                "Elige un preset (Gemini, OpenAI, Groq, DeepSeek, OpenRouter, Ollama…) o configura tu endpoint propio.",
                "Pick a preset (Gemini, OpenAI, Groq, DeepSeek, OpenRouter, Ollama…) or configure a custom endpoint."), dp));

        // Advanced brain accordion
        LinearLayout advBrainBody = new LinearLayout(ctx);
        advBrainBody.setOrientation(LinearLayout.VERTICAL);

        advBrainBody.addView(makeFieldLabel(ctx, t("Temperatura", "Temperature"), dp));
        LlmProviderConfig.SamplingMode[] samplingModes = LlmProviderConfig.SamplingMode.values();
        String[] samplingLabels = new String[samplingModes.length];
        for (int i = 0; i < samplingModes.length; i++) samplingLabels[i] = samplingModes[i].label();
        Spinner samplingSp = makeCleanSpinner(ctx, samplingLabels, cfg.samplingMode.ordinal(), dp);
        advBrainBody.addView(samplingSp);

        final EditText temperatureEt = makeInput(ctx, t("Valor fijo (0–2)", "Fixed value (0–2)"), dp);
        temperatureEt.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        temperatureEt.setText(Double.toString(cfg.temperature));
        temperatureEt.setVisibility(cfg.samplingMode == LlmProviderConfig.SamplingMode.FIXED ? View.VISIBLE : View.GONE);
        advBrainBody.addView(temperatureEt);

        samplingSp.setOnItemSelectedListener(onSelect(pos ->
                temperatureEt.setVisibility(samplingModes[pos] == LlmProviderConfig.SamplingMode.FIXED
                        ? View.VISIBLE : View.GONE)));

        final Switch jsonSw = makeSimpleSwitch(ctx, t("Enviar response_format JSON estricto", "Send strict JSON response_format"), cfg.supportsStructuredJson, dp);
        final Switch reqKeySw = makeSimpleSwitch(ctx, t("Requiere clave API", "Requires API key"), cfg.requiresApiKey, dp);
        final Switch localHttpSw = makeSimpleSwitch(ctx, t("Permitir HTTP local (Ollama / LAN)", "Allow local HTTP (Ollama / LAN)"), cfg.allowLocalHttp, dp);
        advBrainBody.addView(jsonSw);
        advBrainBody.addView(reqKeySw);
        advBrainBody.addView(localHttpSw);

        final TextView brainResTv = makeText(ctx, "", 12, MINT, true);
        brainResTv.setPadding(0, (int) (8 * dp), 0, (int) (4 * dp));
        brainResTv.setVisibility(View.GONE);

        // Wire 1-tap preset selector
        presetSp.setOnItemSelectedListener(onSelect(pos -> {
            if (pos <= 0 || pos - 1 >= brainPresets.length) return;
            LlmProviderConfig.Preset chosen = brainPresets[pos - 1];
            LlmProviderConfig pc = LlmProviderConfig.fromPreset(chosen);
            int targetProtoIdx = 0;
            for (int i = 0; i < protos.length; i++) {
                if (pc.protocol == protos[i]
                        || (pc.protocol == LlmProviderConfig.Protocol.OPENAI_CHAT && protos[i] == LlmProviderConfig.Protocol.OPENAI_COMPATIBLE)) {
                    targetProtoIdx = i;
                    break;
                }
            }
            protoSp.setSelection(targetProtoIdx);
            modelEt.setText(pc.modelId);
            endpointEt.setText(pc.protocol == LlmProviderConfig.Protocol.GOOGLE_GEMINI ? pc.baseUrl : pc.resolvedEndpointUrl());
            jsonSw.setChecked(pc.supportsStructuredJson);
            reqKeySw.setChecked(pc.requiresApiKey);
            localHttpSw.setChecked(pc.allowLocalHttp);
            if (!pc.requiresApiKey && !DjSecurity.hasSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY)) {
                keyBadge.setText(t("Sin clave (local)", "No key (local)"));
                keyBadge.setTextColor(TEXT_SLATE);
                styleRounded(keyBadge, SURFACE_CONTROL, Color.TRANSPARENT, 6f * dp, dp);
            }
            showInlineResult(brainResTv, t("Preset aplicado: ", "Preset applied: ") + chosen.displayLabel()
                    + t(" · pulsa Guardar cambios", " · tap Save changes"), true);
        }));

        final java.util.function.BooleanSupplier saveBrain = () -> {
            LlmProviderConfig previous = DjSettings.getBrainPrimaryConfig();
            LlmProviderConfig u = LlmProviderConfig.fromJson(previous.toJson().toString());
            int pIdx = protoSp.getSelectedItemPosition();
            u.protocol = protos[pIdx];
            u.name = protoLabels[pIdx];
            String endpoint = endpointEt.getText().toString().trim();
            u.modelId = modelEt.getText().toString().trim();
            String[] normEp = LlmProviderConfig.normalizeUserEndpoint(u.protocol, endpoint);
            u.baseUrl = normEp[0];
            u.endpointPath = normEp[1];
            u.supportsStructuredJson = jsonSw.isChecked();
            u.requiresApiKey = reqKeySw.isChecked();
            u.allowLocalHttp = localHttpSw.isChecked();
            String resolved = u.resolvedEndpointUrl();
            String error = DjSecurity.validateEndpointUrl(resolved, u.allowLocalHttp || DjSettings.isAllowLocalHttp());
            if (error != null || u.modelId.isEmpty()) {
                showInlineResult(brainResTv, error != null ? error : t("Escribe la URL y el modelo.", "Enter the API URL and model."), false);
                return false;
            }
            u.samplingMode = samplingModes[samplingSp.getSelectedItemPosition()];
            try {
                if (u.samplingMode == LlmProviderConfig.SamplingMode.FIXED) {
                    u.temperature = LlmProviderConfig.parseFixedTemperature(temperatureEt.getText().toString(), u.protocol);
                }
            } catch (NumberFormatException e) {
                showInlineResult(brainResTv, t("Temperatura inválida (usa un número entre 0 y ",
                        "Invalid temperature (use a number between 0 and ")
                        + LlmProviderConfig.maxTemperature(u.protocol) + ").", false);
                return false;
            }
            String key = brainKeyEt.getText().toString().trim();
            boolean hasAnyKey = !key.isEmpty() || DjSecurity.hasResolvedBrainKey(u, false);
            if (u.requiresApiKey && !hasAnyKey) {
                showInlineResult(brainResTv, t("Escribe la clave API del cerebro.", "Enter the Brain API key."), false);
                return false;
            }
            if (!key.isEmpty() && !DjSecurity.saveSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY, key)) {
                showInlineResult(brainResTv, t("No se pudo guardar la clave del cerebro.", "Could not save Brain API key."), false);
                return false;
            }
            DjSettings.setBrainPrimaryConfig(u);
            brainKeyEt.setText("");
            boolean hasDirect = DjSecurity.hasSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY);
            boolean hasShared = !hasDirect && DjSecurity.hasResolvedBrainKey(u, false);
            brainKeyEt.setEnabled(!(hasDirect || hasShared));
            editKeyBtn.setText((hasDirect || hasShared) ? t("Editar", "Edit") : t("Listo", "Done"));
            if (hasDirect) {
                keyBadge.setText(t("Guardada ✓", "Saved ✓"));
                keyBadge.setTextColor(MINT);
                styleRounded(keyBadge, MINT_SOFT, Color.TRANSPARENT, 6f * dp, dp);
            } else if (hasShared) {
                keyBadge.setText(t("Compartida con Voz ✓", "Shared with Voice ✓"));
                keyBadge.setTextColor(MINT);
                styleRounded(keyBadge, MINT_SOFT, Color.TRANSPARENT, 6f * dp, dp);
            } else {
                keyBadge.setText(u.requiresApiKey ? t("Sin clave", "No key") : t("Sin clave (local)", "No key (local)"));
                keyBadge.setTextColor(TEXT_SLATE);
                styleRounded(keyBadge, SURFACE_CONTROL, Color.TRANSPARENT, 6f * dp, dp);
            }
            return true;
        };

        LinearLayout brainBtnRow = new LinearLayout(ctx);
        brainBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bbrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bbrLp.topMargin = (int) (10 * dp);
        brainBtnRow.setLayoutParams(bbrLp);

        Button saveBrainBtn = makePrimaryBtn(ctx, t("Guardar cambios", "Save changes"), dp);
        saveBrainBtn.setOnClickListener(v -> {
            if (!saveBrain.getAsBoolean()) return;
            showInlineResult(brainResTv, t("✓ Configuración guardada (", "✓ Settings saved (")
                    + DjSettings.getBrainPrimaryConfig().modelId + ")", true);
            toast(ctx, t("Cerebro guardado", "Brain saved"));
        });
        Button testBrainBtn = makeSecondaryBtn(ctx, t("Probar conexión", "Test connection"), dp);
        testBrainBtn.setOnClickListener(v -> {
            if (!saveBrain.getAsBoolean()) return;
            testBrainBtn.setEnabled(false);
            testBrainBtn.setText(t("Probando…", "Testing…"));
            showInlineResult(brainResTv, t("Probando ", "Testing ") + DjSettings.getBrainPrimaryConfig().modelId + "…", true);
            core.testBrainReasoningAsync(DjSettings.getBrainPrimaryConfig(), false, (ok, msg) -> main.post(() -> {
                testBrainBtn.setEnabled(true);
                testBrainBtn.setText(t("Probar conexión", "Test connection"));
                showInlineResult(brainResTv, (ok ? "✓ " : "⚠ ") + msg, ok);
            }));
        });
        addWeighted(brainBtnRow, saveBrainBtn, dp, true);
        addWeighted(brainBtnRow, testBrainBtn, dp, false);
        root.addView(brainBtnRow);
        root.addView(brainResTv);

        LinearLayout advBrainBtns = new LinearLayout(ctx);
        advBrainBtns.setOrientation(LinearLayout.HORIZONTAL);
        Button listModBtn = makeSecondaryBtn(ctx, t("Listar modelos", "List models"), dp);
        listModBtn.setOnClickListener(v -> {
            if (!saveBrain.getAsBoolean()) return;
            showInlineResult(brainResTv, t("Listando modelos…", "Listing models…"), true);
            core.listBrainModelsAsync(DjSettings.getBrainPrimaryConfig(), false,
                    (ok, msg) -> main.post(() -> showInlineResult(brainResTv, msg, ok)));
        });
        Button testJsonBtn = makeSecondaryBtn(ctx, t("Probar JSON", "Test JSON"), dp);
        testJsonBtn.setOnClickListener(v -> {
            if (!saveBrain.getAsBoolean()) return;
            showInlineResult(brainResTv, t("Validando contrato JSON…", "Validating JSON contract…"), true);
            core.testBrainStructuredJsonAsync(DjSettings.getBrainPrimaryConfig(), false,
                    (ok, msg) -> main.post(() -> showInlineResult(brainResTv, (ok ? "✓ " : "⚠ ") + msg, ok)));
        });
        addWeighted(advBrainBtns, listModBtn, dp, true);
        addWeighted(advBrainBtns, testJsonBtn, dp, false);
        advBrainBody.addView(advBrainBtns);

        Button delBrainKeyBtn = makeSecondaryBtn(ctx, t("Borrar clave del cerebro", "Delete Brain key"), dp);
        delBrainKeyBtn.setTextColor(DANGER);
        delBrainKeyBtn.setOnClickListener(v -> {
            DjSecurity.deleteSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY);
            keyBadge.setText(t("Sin clave", "No key"));
            keyBadge.setTextColor(TEXT_SLATE);
            styleRounded(keyBadge, SURFACE_CONTROL, Color.TRANSPARENT, 6f * dp, dp);
            brainKeyEt.setEnabled(true);
            toast(ctx, t("Clave del cerebro eliminada", "Brain key deleted"));
        });
        advBrainBody.addView(delBrainKeyBtn);

        // Brain Fallback mini-section inside Advanced accordion
        View fbDiv = makeDivider(ctx, dp);
        LinearLayout.LayoutParams fbdLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1f, dp));
        fbdLp.topMargin = (int) (12 * dp);
        fbdLp.bottomMargin = (int) (8 * dp);
        fbDiv.setLayoutParams(fbdLp);
        advBrainBody.addView(fbDiv);

        final LlmProviderConfig fbCfg = DjSettings.getBrainFallbackConfig();
        final Switch fbEnableSw = makeSimpleSwitch(ctx, t("Usar cerebro de respaldo si el primario falla",
                "Use fallback Brain if primary fails"), DjSettings.isBrainFallbackEnabled(), dp);
        advBrainBody.addView(fbEnableSw);

        final LinearLayout fbBox = new LinearLayout(ctx);
        fbBox.setOrientation(LinearLayout.VERTICAL);
        fbBox.setVisibility(DjSettings.isBrainFallbackEnabled() ? View.VISIBLE : View.GONE);
        fbEnableSw.setOnCheckedChangeListener((b, checked) -> {
            DjSettings.setBrainFallbackEnabled(checked);
            fbBox.setVisibility(checked ? View.VISIBLE : View.GONE);
        });

        fbBox.addView(makeFieldLabel(ctx, t("Protocolo respaldo", "Fallback protocol"), dp));
        int fbProtoSel = 0;
        for (int i = 0; i < protos.length; i++) {
            if (fbCfg.protocol == protos[i]
                    || (fbCfg.protocol == LlmProviderConfig.Protocol.OPENAI_CHAT && protos[i] == LlmProviderConfig.Protocol.OPENAI_COMPATIBLE)) {
                fbProtoSel = i;
                break;
            }
        }
        final Spinner fbProtoSp = makeCleanSpinner(ctx, protoLabels, fbProtoSel, dp);
        fbBox.addView(fbProtoSp);

        fbBox.addView(makeFieldLabel(ctx, t("Modelo respaldo", "Fallback model"), dp));
        final EditText fbModelEt = makeInput(ctx, t("Ej: gpt-4.1-mini o llama-3.3-70b-versatile", "e.g. gpt-4.1-mini or llama-3.3-70b-versatile"), dp);
        fbModelEt.setText(fbCfg.modelId);
        fbBox.addView(fbModelEt);

        fbBox.addView(makeFieldLabel(ctx, t("URL respaldo", "Fallback URL"), dp));
        final EditText fbUrlEt = makeInput(ctx, "https://api.openai.com/v1/chat/completions", dp);
        fbUrlEt.setTypeface(Typeface.MONOSPACE);
        fbUrlEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        fbUrlEt.setText(fbCfg.protocol == LlmProviderConfig.Protocol.GOOGLE_GEMINI ? fbCfg.baseUrl : fbCfg.resolvedEndpointUrl());
        fbBox.addView(fbUrlEt);

        fbBox.addView(makeFieldLabel(ctx, t("Clave API respaldo", "Fallback API key"), dp));
        final EditText fbKeyEt = makePasswordInput(ctx, DjSecurity.hasSecret(DjSecurity.SLOT_BRAIN_FALLBACK_KEY)
                ? t("Guardada ✓ · escribe para cambiarla", "Saved ✓ · type to replace")
                : t("Clave API del cerebro de respaldo", "Fallback Brain API key"), dp);
        fbBox.addView(fbKeyEt);

        Button saveFbBtn = makeSecondaryBtn(ctx, t("Guardar respaldo", "Save fallback"), dp);
        saveFbBtn.setOnClickListener(v -> {
            LlmProviderConfig nextFb = LlmProviderConfig.fromJson(DjSettings.getBrainFallbackConfig().toJson().toString());
            int fpi = fbProtoSp.getSelectedItemPosition();
            nextFb.protocol = protos[fpi];
            nextFb.name = protoLabels[fpi] + t(" (Respaldo)", " (Fallback)");
            nextFb.modelId = fbModelEt.getText().toString().trim();
            String[] normFb = LlmProviderConfig.normalizeUserEndpoint(nextFb.protocol, fbUrlEt.getText().toString().trim());
            nextFb.baseUrl = normFb[0];
            nextFb.endpointPath = normFb[1];
            String err = DjSecurity.validateEndpointUrl(nextFb.resolvedEndpointUrl(), DjSettings.isAllowLocalHttp());
            if (err != null || nextFb.modelId.isEmpty()) {
                showInlineResult(brainResTv, err != null ? err : t("Completa URL y modelo de respaldo.", "Enter fallback URL and model."), false);
                return;
            }
            String fk = fbKeyEt.getText().toString().trim();
            if (!fk.isEmpty()) {
                DjSecurity.saveSecret(DjSecurity.SLOT_BRAIN_FALLBACK_KEY, fk);
                fbKeyEt.setText("");
            }
            DjSettings.setBrainFallbackConfig(nextFb);
            DjSettings.setBrainFallbackEnabled(true);
            showInlineResult(brainResTv, t("✓ Respaldo guardado (", "✓ Fallback saved (") + nextFb.modelId + ")", true);
            toast(ctx, t("Cerebro de respaldo guardado", "Fallback Brain saved"));
        });
        fbBox.addView(saveFbBtn);
        advBrainBody.addView(fbBox);

        root.addView(makeLeftAccordion(ctx, t("Opciones avanzadas del Cerebro", "Advanced Brain options"), advBrainBody, dp));

        View midDiv = makeDivider(ctx, dp);
        LinearLayout.LayoutParams mdLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1f, dp));
        mdLp.topMargin = (int) (14 * dp);
        mdLp.bottomMargin = (int) (14 * dp);
        midDiv.setLayoutParams(mdLp);
        root.addView(midDiv);

        // --- BLOQUE 2: VOZ DEL DJ ---
        root.addView(makeSectionHeading(ctx, t("Voz del DJ", "DJ Voice"), dp));

        DjSettings.VoiceProvider[] providers = DjSettings.VoiceProvider.values();
        String[] voiceLabels = new String[providers.length];
        for (int i = 0; i < providers.length; i++) voiceLabels[i] = providers[i].label();
        Spinner voiceSp = makeCleanSpinner(ctx, voiceLabels, DjSettings.getVoiceProvider().ordinal(), dp);
        root.addView(voiceSp);

        View localHelp = makeInfoHint(ctx, t(
                "Usa automáticamente la mejor voz Google Neural disponible en tu dispositivo (con respaldo instantáneo sin conexión si estás offline).",
                "Automatically uses the best Google Neural voice available on your device (with instant offline fallback)."), dp);
        root.addView(localHelp);

        // --- Sub-form A: Google Gemini TTS ---
        LinearLayout geminiForm = new LinearLayout(ctx);
        geminiForm.setOrientation(LinearLayout.VERTICAL);
        root.addView(geminiForm);

        geminiForm.addView(makeFieldLabel(ctx, t("Clave API de Gemini TTS", "Gemini TTS API key"), dp));
        String gemKeyHint = DjSecurity.hasSecret(DjSecurity.SLOT_VOICE_KEY)
                ? t("Guardada ✓ · escribe para cambiarla", "Saved ✓ · type to replace")
                : (DjSecurity.isVoiceUsingSharedBrainKey(DjSettings.VoiceProvider.GOOGLE_GEMINI)
                    ? t("Compartida con Cerebro ✓ · escribe para usar otra", "Shared with Brain ✓ · type to use another")
                    : t("Pega tu clave de Google AI Studio / Gemini", "Paste your Google AI Studio / Gemini key"));
        final EditText geminiKey = makePasswordInput(ctx, gemKeyHint, dp);
        geminiForm.addView(geminiKey);

        geminiForm.addView(makeFieldLabel(ctx, t("Modelo Gemini TTS", "Gemini TTS model"), dp));
        DjSettings.VoiceOption[] gemModels = DjSettings.GEMINI_TTS_MODELS;
        String[] gemModelLabels = new String[gemModels.length];
        int gemModelSel = 0;
        boolean matchedGemPreset = false;
        String savedGemModel = DjSettings.getGeminiTtsModel();
        for (int i = 0; i < gemModels.length; i++) {
            gemModelLabels[i] = gemModels[i].label();
            if (gemModels[i].id.equalsIgnoreCase(savedGemModel)) {
                gemModelSel = i;
                matchedGemPreset = true;
            }
        }
        Spinner gemModelSp = makeCleanSpinner(ctx, gemModelLabels, gemModelSel, dp);
        geminiForm.addView(gemModelSp);

        geminiForm.addView(makeFieldLabel(ctx, t("Voz de cabina Gemini", "Gemini booth voice"), dp));
        DjSettings.VoiceOption[] gemVoices = DjSettings.GEMINI_VOICES;
        String[] gemVoiceLabels = new String[gemVoices.length];
        int gemVoiceSel = 0;
        String savedGemVoice = DjSettings.getGeminiVoiceName();
        for (int i = 0; i < gemVoices.length; i++) {
            gemVoiceLabels[i] = gemVoices[i].label();
            if (gemVoices[i].id.equalsIgnoreCase(savedGemVoice)) gemVoiceSel = i;
        }
        Spinner gemVoiceSp = makeCleanSpinner(ctx, gemVoiceLabels, gemVoiceSel, dp);
        geminiForm.addView(gemVoiceSp);

        LinearLayout gemCustomBody = new LinearLayout(ctx);
        gemCustomBody.setOrientation(LinearLayout.VERTICAL);
        gemCustomBody.addView(makeFieldLabel(ctx, t("Modelo personalizado (opcional)", "Custom model (optional)"), dp));
        EditText geminiCustomModel = makeInput(ctx, t("Ej: gemini-2.5-flash-preview-tts", "e.g. gemini-2.5-flash-preview-tts"), dp);
        if (!matchedGemPreset && !savedGemModel.isEmpty()) {
            geminiCustomModel.setText(savedGemModel);
        }
        gemCustomBody.addView(geminiCustomModel);
        geminiForm.addView(makeLeftAccordion(ctx, t("Modelo Gemini personalizado", "Custom Gemini model"), gemCustomBody, dp));

        // --- Sub-form B: ElevenLabs ---
        LinearLayout elevenForm = new LinearLayout(ctx);
        elevenForm.setOrientation(LinearLayout.VERTICAL);
        root.addView(elevenForm);

        elevenForm.addView(makeFieldLabel(ctx, t("Clave API de ElevenLabs (xi-api-key)", "ElevenLabs API key (xi-api-key)"), dp));
        final EditText elevenKey = makePasswordInput(ctx, DjSecurity.hasSecret(DjSecurity.SLOT_ELEVENLABS_VOICE_KEY)
                ? t("Guardada ✓ · escribe para cambiarla", "Saved ✓ · type to replace")
                : t("Pega tu clave sk_... de ElevenLabs", "Paste your ElevenLabs sk_... key"), dp);
        elevenForm.addView(elevenKey);

        elevenForm.addView(makeFieldLabel(ctx, t("Voz ElevenLabs (Multilingüe ES/EN)", "ElevenLabs voice (Multilingual ES/EN)"), dp));
        DjSettings.VoiceOption[] elVoices = DjSettings.ELEVENLABS_VOICES;
        String[] elVoiceLabels = new String[elVoices.length];
        int elVoiceSel = 0;
        String savedElVoice = DjSettings.getElevenLabsVoiceId();
        boolean matchedElPreset = false;
        for (int i = 0; i < elVoices.length; i++) {
            elVoiceLabels[i] = elVoices[i].label();
            if (elVoices[i].id.equalsIgnoreCase(savedElVoice)) {
                elVoiceSel = i;
                matchedElPreset = true;
            }
        }
        Spinner elVoiceSp = makeCleanSpinner(ctx, elVoiceLabels, elVoiceSel, dp);
        elevenForm.addView(elVoiceSp);

        elevenForm.addView(makeFieldLabel(ctx, t("Modelo ElevenLabs", "ElevenLabs model"), dp));
        DjSettings.VoiceOption[] elModels = DjSettings.ELEVENLABS_MODELS;
        String[] elModelLabels = new String[elModels.length];
        int elModelSel = 0;
        String savedElModel = DjSettings.getElevenLabsModelId();
        for (int i = 0; i < elModels.length; i++) {
            elModelLabels[i] = elModels[i].label();
            if (elModels[i].id.equalsIgnoreCase(savedElModel)) elModelSel = i;
        }
        Spinner elModelSp = makeCleanSpinner(ctx, elModelLabels, elModelSel, dp);
        elevenForm.addView(elModelSp);

        LinearLayout elAdvBody = new LinearLayout(ctx);
        elAdvBody.setOrientation(LinearLayout.VERTICAL);
        elAdvBody.addView(makeFieldLabel(ctx, t("Voice ID personalizado (clonada o biblioteca)", "Custom Voice ID (cloned or library)"), dp));
        EditText elCustomVoiceEt = makeInput(ctx, t("Déjalo vacío para usar la voz elegida arriba", "Leave blank to use the selected voice above"), dp);
        if (!matchedElPreset && !savedElVoice.isEmpty()) elCustomVoiceEt.setText(savedElVoice);
        elAdvBody.addView(elCustomVoiceEt);
        elAdvBody.addView(makeSeekRow(ctx, t("Estabilidad vocal", "Voice stability"), 20, 90,
                DjSettings.getElevenLabsStabilityPercent(), "%", DjSettings::setElevenLabsStabilityPercent, dp));
        elAdvBody.addView(makeSeekRow(ctx, t("Expresividad / estilo", "Expressiveness / style"), 0, 85,
                DjSettings.getElevenLabsStylePercent(), "%", DjSettings::setElevenLabsStylePercent, dp));
        elevenForm.addView(makeLeftAccordion(ctx, t("Ajustes avanzados de ElevenLabs", "Advanced ElevenLabs settings"), elAdvBody, dp));

        // --- Sub-form C: Deepgram Aura-2 ---
        LinearLayout deepgramForm = new LinearLayout(ctx);
        deepgramForm.setOrientation(LinearLayout.VERTICAL);
        root.addView(deepgramForm);

        deepgramForm.addView(makeFieldLabel(ctx, t("Clave API de Deepgram Aura-2", "Deepgram Aura-2 API key"), dp));
        final EditText deepgramKey = makePasswordInput(ctx, DjSecurity.hasSecret(DjSecurity.SLOT_DEEPGRAM_VOICE_KEY)
                ? t("Guardada ✓ · escribe para cambiarla", "Saved ✓ · type to replace")
                : t("Pega tu clave de Deepgram Aura-2", "Paste your Deepgram Aura-2 key"), dp);
        deepgramForm.addView(deepgramKey);

        deepgramForm.addView(makeFieldLabel(ctx, t("Voz Deepgram Aura-2 (Español / Bilingüe)", "Deepgram Aura-2 voice (Spanish / Bilingual)"), dp));
        DjSettings.DeepgramVoiceOption[] dgEsOpts = DjSettings.DEEPGRAM_VOICES_ES;
        String[] dgEsLabels = new String[dgEsOpts.length];
        int dgEsSel = 0;
        String savedDgEs = DjSettings.getDeepgramVoiceEs();
        for (int i = 0; i < dgEsOpts.length; i++) {
            dgEsLabels[i] = dgEsOpts[i].label();
            if (dgEsOpts[i].modelId.equalsIgnoreCase(savedDgEs)) dgEsSel = i;
        }
        Spinner dgEsSp = makeCleanSpinner(ctx, dgEsLabels, dgEsSel, dp);
        dgEsSp.setOnItemSelectedListener(onSelect(pos -> DjSettings.setDeepgramVoiceEs(dgEsOpts[pos].modelId)));
        deepgramForm.addView(dgEsSp);

        deepgramForm.addView(makeFieldLabel(ctx, t("Voz Deepgram Aura-2 (Inglés)", "Deepgram Aura-2 voice (English)"), dp));
        DjSettings.DeepgramVoiceOption[] dgEnOpts = DjSettings.DEEPGRAM_VOICES_EN;
        String[] dgEnLabels = new String[dgEnOpts.length];
        int dgEnSel = 0;
        String savedDgEn = DjSettings.getDeepgramVoiceEn();
        for (int i = 0; i < dgEnOpts.length; i++) {
            dgEnLabels[i] = dgEnOpts[i].label();
            if (dgEnOpts[i].modelId.equalsIgnoreCase(savedDgEn)) dgEnSel = i;
        }
        Spinner dgEnSp = makeCleanSpinner(ctx, dgEnLabels, dgEnSel, dp);
        dgEnSp.setOnItemSelectedListener(onSelect(pos -> DjSettings.setDeepgramVoiceEn(dgEnOpts[pos].modelId)));
        deepgramForm.addView(dgEnSp);

        // --- Sub-form D: OpenAI gpt-4o-mini-tts / Custom TTS ---
        LinearLayout remoteForm = new LinearLayout(ctx);
        remoteForm.setOrientation(LinearLayout.VERTICAL);
        root.addView(remoteForm);

        remoteForm.addView(makeFieldLabel(ctx, t("URL de síntesis (OpenAI o servidor propio)", "TTS endpoint URL (OpenAI or custom server)"), dp));
        EditText voiceEndpointEt = makeInput(ctx, DjSettings.DEFAULT_OPENAI_TTS_ENDPOINT, dp);
        String savedEp = DjSettings.getVoiceEndpoint();
        voiceEndpointEt.setText(savedEp.isEmpty() ? DjSettings.DEFAULT_OPENAI_TTS_ENDPOINT : savedEp);
        remoteForm.addView(voiceEndpointEt);
        remoteForm.addView(makeFieldLabel(ctx, t("Modelo TTS (gpt-4o-mini-tts soporta dirección emocional)", "TTS model (gpt-4o-mini-tts supports voice instructions)"), dp));
        EditText ttsModelEt = makeInput(ctx, DjSettings.DEFAULT_OPENAI_TTS_MODEL, dp);
        ttsModelEt.setText(DjSettings.getTtsModel());
        remoteForm.addView(ttsModelEt);

        remoteForm.addView(makeFieldLabel(ctx, t("Voz OpenAI (preset rápido)", "OpenAI voice (quick preset)"), dp));
        DjSettings.VoiceOption[] oaiVoices = DjSettings.OPENAI_VOICES;
        String[] oaiVoiceLabels = new String[oaiVoices.length];
        int oaiVoiceSel = 0;
        String savedOaiVoice = DjSettings.getVoiceName();
        for (int i = 0; i < oaiVoices.length; i++) {
            oaiVoiceLabels[i] = oaiVoices[i].label();
            if (oaiVoices[i].id.equalsIgnoreCase(savedOaiVoice)) oaiVoiceSel = i;
        }
        Spinner oaiVoiceSp = makeCleanSpinner(ctx, oaiVoiceLabels, oaiVoiceSel, dp);
        remoteForm.addView(oaiVoiceSp);

        EditText voiceNameEt = makeInput(ctx, t("Nombre de voz personalizado (opcional)", "Custom voice name (optional)"), dp);
        voiceNameEt.setText(savedOaiVoice);
        final boolean[] oaiSpinnerInit = { true };
        oaiVoiceSp.setOnItemSelectedListener(onSelect(pos -> {
            if (oaiSpinnerInit[0]) {
                oaiSpinnerInit[0] = false;
                return;
            }
            voiceNameEt.setText(oaiVoices[pos].id);
        }));
        remoteForm.addView(voiceNameEt);

        String oaiKeyHint = DjSecurity.hasSecret(DjSecurity.SLOT_CUSTOM_VOICE_KEY)
                ? t("Guardada ✓ · escribe para cambiarla", "Saved ✓ · type to replace")
                : (DjSecurity.isVoiceUsingSharedBrainKey(DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS)
                    ? t("Compartida con Cerebro ✓ · escribe para usar otra", "Shared with Brain ✓ · type to use another")
                    : t("Clave API (OpenAI sk-... o servidor local)", "API key (OpenAI sk-... or local server)"));
        EditText voiceKeyEt = makePasswordInput(ctx, oaiKeyHint, dp);
        remoteForm.addView(voiceKeyEt);
        Switch voiceLocalHttp = makeSimpleSwitch(ctx, t("Permitir HTTP en red local", "Allow local network HTTP"), DjSettings.isAllowLocalHttp(), dp);
        remoteForm.addView(voiceLocalHttp);

        // Shared fallback controls for all cloud voice engines
        LinearLayout fallbackBox = new LinearLayout(ctx);
        fallbackBox.setOrientation(LinearLayout.VERTICAL);
        Switch shareKeySw = makeSimpleSwitch(ctx, t("Compartir clave API entre Cerebro y Voz (mismo proveedor)",
                "Share API key between Brain and Voice (same provider)"),
                DjSettings.isShareBrainKeyForVoice(), dp);
        shareKeySw.setOnCheckedChangeListener((b, c) -> DjSettings.setShareBrainKeyForVoice(c));
        fallbackBox.addView(shareKeySw);

        Switch cloudFbSw = makeSimpleSwitch(ctx, t("Respaldo automático entre motores en la nube",
                "Automatic fallback across cloud voice engines"),
                DjSettings.isCloudVoiceFallbackEnabled(), dp);
        cloudFbSw.setOnCheckedChangeListener((b, c) -> DjSettings.setCloudVoiceFallbackEnabled(c));
        fallbackBox.addView(cloudFbSw);

        Switch localFbSw = makeSimpleSwitch(ctx, t("Usar voz Android Neural si fallan las APIs",
                "Fall back to Android Neural voice if APIs fail"),
                DjSettings.isLocalVoiceFallbackEnabled(), dp);
        localFbSw.setOnCheckedChangeListener((b, c) -> DjSettings.setLocalVoiceFallbackEnabled(c));
        fallbackBox.addView(localFbSw);
        root.addView(fallbackBox);

        Runnable updateVoiceVisibility = () -> {
            DjSettings.VoiceProvider sel = providers[voiceSp.getSelectedItemPosition()];
            geminiForm.setVisibility(sel == DjSettings.VoiceProvider.GOOGLE_GEMINI ? View.VISIBLE : View.GONE);
            elevenForm.setVisibility(sel == DjSettings.VoiceProvider.ELEVENLABS ? View.VISIBLE : View.GONE);
            deepgramForm.setVisibility(sel == DjSettings.VoiceProvider.DEEPGRAM ? View.VISIBLE : View.GONE);
            remoteForm.setVisibility(sel == DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS ? View.VISIBLE : View.GONE);
            fallbackBox.setVisibility(sel != DjSettings.VoiceProvider.ANDROID_LOCAL ? View.VISIBLE : View.GONE);
            localHelp.setVisibility(sel == DjSettings.VoiceProvider.ANDROID_LOCAL ? View.VISIBLE : View.GONE);
        };
        voiceSp.setOnItemSelectedListener(onSelect(pos -> updateVoiceVisibility.run()));
        updateVoiceVisibility.run();

        final TextView voiceResTv = makeText(ctx, "", 12, MINT, true);
        voiceResTv.setPadding(0, (int) (8 * dp), 0, (int) (4 * dp));
        voiceResTv.setVisibility(View.GONE);

        java.util.function.BooleanSupplier saveVoice = () -> {
            DjSettings.VoiceProvider sel = providers[voiceSp.getSelectedItemPosition()];
            if (sel == DjSettings.VoiceProvider.GOOGLE_GEMINI) {
                if (!saveVoiceKey(geminiKey, DjSecurity.SLOT_VOICE_KEY)) {
                    showInlineResult(voiceResTv, t("No se pudo guardar la clave de Gemini.", "Could not save Gemini key."), false);
                    return false;
                }
                String customM = geminiCustomModel.getText().toString().trim();
                String chosenModel = !customM.isEmpty() ? customM : gemModels[gemModelSp.getSelectedItemPosition()].id;
                DjSettings.setGeminiTtsModel(chosenModel);
                DjSettings.setGeminiVoiceName(gemVoices[gemVoiceSp.getSelectedItemPosition()].id);
            } else if (sel == DjSettings.VoiceProvider.ELEVENLABS) {
                if (!saveVoiceKey(elevenKey, DjSecurity.SLOT_ELEVENLABS_VOICE_KEY)) {
                    showInlineResult(voiceResTv, t("No se pudo guardar la clave de ElevenLabs.", "Could not save ElevenLabs key."), false);
                    return false;
                }
                String customVid = elCustomVoiceEt.getText().toString().trim();
                String chosenVid = !customVid.isEmpty() ? customVid : elVoices[elVoiceSp.getSelectedItemPosition()].id;
                DjSettings.setElevenLabsVoiceId(chosenVid);
                DjSettings.setElevenLabsModelId(elModels[elModelSp.getSelectedItemPosition()].id);
            } else if (sel == DjSettings.VoiceProvider.DEEPGRAM) {
                if (!saveVoiceKey(deepgramKey, DjSecurity.SLOT_DEEPGRAM_VOICE_KEY)) {
                    showInlineResult(voiceResTv, t("No se pudo guardar la clave de Deepgram.", "Could not save Deepgram key."), false);
                    return false;
                }
                DjSettings.setDeepgramVoiceEs(dgEsOpts[dgEsSp.getSelectedItemPosition()].modelId);
                DjSettings.setDeepgramVoiceEn(dgEnOpts[dgEnSp.getSelectedItemPosition()].modelId);
            } else if (sel == DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS) {
                String ep = voiceEndpointEt.getText().toString().trim();
                if (ep.isEmpty()) ep = DjSettings.DEFAULT_OPENAI_TTS_ENDPOINT;
                String m = ttsModelEt.getText().toString().trim();
                String v = voiceNameEt.getText().toString().trim();
                if (v.isEmpty()) v = oaiVoices[oaiVoiceSp.getSelectedItemPosition()].id;
                String err = DjSecurity.validateEndpointUrl(ep, voiceLocalHttp.isChecked());
                if (err != null || m.isEmpty() || v.isEmpty()) {
                    showInlineResult(voiceResTv, err != null ? err : t("Completa URL, modelo y voz.", "Enter URL, model, and voice."), false);
                    return false;
                }
                saveVoiceKey(voiceKeyEt, DjSecurity.SLOT_CUSTOM_VOICE_KEY);
                DjSettings.setAllowLocalHttp(voiceLocalHttp.isChecked());
                DjSettings.setVoiceEndpoint(ep);
                DjSettings.setTtsModel(m);
                DjSettings.setVoiceName(v);
            }
            DjSettings.setVoiceProvider(sel);
            return true;
        };

        LinearLayout voiceBtnRow = new LinearLayout(ctx);
        voiceBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams vbrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vbrLp.topMargin = (int) (10 * dp);
        voiceBtnRow.setLayoutParams(vbrLp);

        Button saveVoiceBtn = makePrimaryBtn(ctx, t("Guardar voz", "Save voice"), dp);
        saveVoiceBtn.setOnClickListener(v -> {
            if (saveVoice.getAsBoolean()) {
                showInlineResult(voiceResTv, t("✓ Voz guardada: ", "✓ Voice saved: ") + DjPersonalityEngine.getProfileSummary(), true);
                toast(ctx, t("Voz guardada", "Voice saved"));
            }
        });
        Button testVoiceBtn = makeSecondaryBtn(ctx, t("Probar voz", "Test voice"), dp);
        testVoiceBtn.setOnClickListener(v -> {
            if (!saveVoice.getAsBoolean()) return;
            testVoiceBtn.setEnabled(false);
            testVoiceBtn.setText(t("Generando…", "Generating…"));
            core.testVoiceAsync(false, (ok, msg) -> main.post(() -> {
                testVoiceBtn.setEnabled(true);
                testVoiceBtn.setText(t("Probar voz", "Test voice"));
                showInlineResult(voiceResTv, (ok ? "✓ " : "⚠ ") + msg, ok);
            }));
        });
        addWeighted(voiceBtnRow, saveVoiceBtn, dp, true);
        addWeighted(voiceBtnRow, testVoiceBtn, dp, false);
        root.addView(voiceBtnRow);
        root.addView(voiceResTv);

        // Studio intervention style + natural voice speed & pitch controls
        root.addView(makeFieldLabel(ctx, t("Estilo de mezcla en cabina", "Booth mix style"), dp));
        DjSettings.InterventionStyle[] stOpts = DjSettings.InterventionStyle.values();
        String[] stLabels = new String[stOpts.length];
        int stSel = 0;
        for (int i = 0; i < stOpts.length; i++) {
            stLabels[i] = stOpts[i].label();
            if (stOpts[i] == DjSettings.getInterventionStyle()) stSel = i;
        }
        Spinner styleSp = makeCleanSpinner(ctx, stLabels, stSel, dp);
        styleSp.setOnItemSelectedListener(onSelect(pos -> DjSettings.setInterventionStyle(stOpts[pos])));
        root.addView(styleSp);

        root.addView(makeSeekRow(ctx, t("Velocidad de locución (100% natural)", "Speech speed (100% natural)"), 85, 130,
                DjSettings.getVoiceSpeedPercent(), "%", DjSettings::setVoiceSpeedPercent, dp));
        root.addView(makeSeekRow(ctx, t("Tono vocal (100% natural)", "Voice pitch (100% natural)"), 92, 112,
                DjSettings.getVoicePitchPercent(), "%", DjSettings::setVoicePitchPercent, dp));
        root.addView(makeInfoHint(ctx, t(
                "Recomendado: deja velocidad y tono en 100% para máxima naturalidad (sin distorsión). Prueba Gemini 2.5 Flash (Puck/Charon), ElevenLabs Flash v2.5 o Deepgram Celeste/Aquila.",
                "Recommended: keep speed and pitch at 100% for the most natural voice. Try Gemini 2.5 Flash (Puck/Charon), ElevenLabs Flash v2.5, or Deepgram Orion/Thalia."), dp));
    }

    // ==================== TAB 2: MÚSICA / MUSIC ====================
    private static void renderMusicTab(Context ctx, LinearLayout root, DjCore core, Handler main, float dp) {
        LinearLayout card = makeCard(ctx, dp);
        card.addView(makeSectionHeading(ctx, t("Comportamiento musical", "Music behavior"), dp));
        card.addView(makeInfoHint(ctx, t(
                "Por defecto YouTube Music maneja tus mezclas y el DJ solo ambienta. Activa el control de cola solo si deseas que el DJ elija pistas.",
                "By default YouTube Music manages your mixes and the DJ only hosts. Enable queue control only if you want the DJ to pick tracks."), dp));

        Switch queueSw = makeSwitchRow(ctx, card, t("Permitir que el DJ controle la cola", "Allow DJ to control queue"),
                t("Desactivado por defecto (recomendado)", "Off by default (recommended)"), DjSettings.isAllowQueueAutomation(), dp);
        queueSw.setOnCheckedChangeListener((b, c) -> DjSettings.setAllowQueueAutomation(c));
        card.addView(makeDivider(ctx, dp));

        card.addView(makeSeekRow(ctx, t("Volumen de voz del DJ", "DJ voice volume"), 20, 100, DjSettings.getDjVoicePercent(), "%",
                DjSettings::setDjVoicePercent, dp));
        card.addView(makeSeekRow(ctx, t("Música al hablar (Ducking)", "Music level while speaking (Ducking)"), 10, 70, DjSettings.getMusicDuckPercent(), "%",
                DjSettings::setMusicDuckPercent, dp));
        card.addView(makeSeekRow(ctx, t("Suavizado de entrada (Fade-in)", "Duck fade-in"), 150, 2500, DjSettings.getDuckFadeInMs(), " ms",
                DjSettings::setDuckFadeInMs, dp));
        card.addView(makeSeekRow(ctx, t("Suavizado de salida (Fade-out)", "Duck fade-out"), 150, 3000, DjSettings.getDuckFadeOutMs(), " ms",
                DjSettings::setDuckFadeOutMs, dp));

        final TextView mixResTv = makeText(ctx, "", 12, MINT, true);
        mixResTv.setPadding(0, (int) (8 * dp), 0, (int) (4 * dp));
        mixResTv.setVisibility(View.GONE);
        Button testMixBtn = makeSecondaryBtn(ctx, t("Probar mezcla y ducking en vivo", "Test live mix & ducking"), dp);
        testMixBtn.setOnClickListener(v -> {
            testMixBtn.setEnabled(false);
            testMixBtn.setText(t("Probando mezcla…", "Testing mix…"));
            core.testOfflineDuckingMixAsync((ok, msg) -> main.post(() -> {
                testMixBtn.setEnabled(true);
                testMixBtn.setText(t("Probar mezcla y ducking en vivo", "Test live mix & ducking"));
                showInlineResult(mixResTv, (ok ? "✓ " : "⚠ ") + msg, ok);
            }));
        });
        card.addView(testMixBtn);
        card.addView(mixResTv);
        root.addView(card);

        // Toggleable advanced cabin upgrades
        LinearLayout advCabinCard = makeCard(ctx, dp);
        advCabinCard.addView(makeSectionHeading(ctx, t("Cabina de estudio (opcional)", "Studio booth (optional)"), dp));
        advCabinCard.addView(makeInfoHint(ctx, t(
                "Puedes desactivar cualquiera de estas mejoras para volver al comportamiento clásico del DJ.",
                "You can disable any of these enhancements to return to classic DJ behavior."), dp));

        Switch smoothFadeSw = makeSwitchRow(ctx, advCabinCard, t("Transición suave entre pistas (Cross-fade)", "Smooth track transitions (Cross-fade)"),
                t("Aplica fade-out y fade-in progresivos en dB al cambiar de canción",
                        "Applies smooth dB fade-out and fade-in when switching tracks"),
                DjSettings.isSmoothTrackFadesEnabled(), dp);
        smoothFadeSw.setOnCheckedChangeListener((b, c) -> DjSettings.setSmoothTrackFadesEnabled(c));
        advCabinCard.addView(makeDivider(ctx, dp));

        Switch studioFxSw = makeSwitchRow(ctx, advCabinCard, t("DSP de estudio y Sidechain suave", "Studio DSP & smooth sidechain"),
                t("Ecualización broadcast, compresor vocal y música sin bombeo entre palabras",
                        "Broadcast EQ, vocal compressor, and pumping-free music ducking"),
                DjSettings.isStudioEffectsEnabled(), dp);
        studioFxSw.setOnCheckedChangeListener((b, c) -> DjSettings.setStudioEffectsEnabled(c));
        advCabinCard.addView(makeDivider(ctx, dp));

        Switch reactiveSw = makeSwitchRow(ctx, advCabinCard, t("Intervenciones reactivas (vibra y rachas)", "Reactive remarks (vibe shifts & streaks)"),
                t("Reacciona a cambios fuertes de estilo y maratones de canciones",
                        "Reacts to noticeable style shifts and long listening streaks"),
                DjSettings.isReactiveContextEnabled(), dp);
        reactiveSw.setOnCheckedChangeListener((b, c) -> DjSettings.setReactiveContextEnabled(c));
        advCabinCard.addView(makeDivider(ctx, dp));

        Switch respectSw = makeSwitchRow(ctx, advCabinCard, t("Respeto inteligente al retroceder", "Smart rewind respect"),
                t("No interrumpe a medio tema si retrocediste para repetir una parte",
                        "Avoids interrupting mid-song if you rewound to replay a section"),
                DjSettings.isSmartRespectEnabled(), dp);
        respectSw.setOnCheckedChangeListener((b, c) -> DjSettings.setSmartRespectEnabled(c));
        root.addView(advCabinCard);

        if (core.getProfileEngine() != null) {
            LinearLayout profCard = makeCard(ctx, dp);
            profCard.addView(makeSectionHeading(ctx, t("Perfil musical", "Listening profile"), dp));
            profCard.addView(makeText(ctx, core.getProfileEngine().buildHumanSummary(), 12, TEXT_SLATE, false));
            List<String> excl = core.getProfileEngine().getExcludedArtistsList();
            if (!excl.isEmpty()) {
                Button clr = makeSecondaryBtn(ctx, t("Limpiar exclusiones (", "Clear exclusions (") + excl.size() + ")", dp);
                clr.setOnClickListener(v -> {
                    core.getProfileEngine().clearExclusions();
                    toast(ctx, t("Exclusiones limpiadas", "Exclusions cleared"));
                });
                profCard.addView(clr);
            }
            root.addView(profCard);
        }
    }

    // ==================== TAB 3: YT MUSIC ====================
    private static void renderYouTubeMusicTab(Context ctx, LinearLayout root, float dp) {
        final SharedPreferences mp = ctx.getApplicationContext().getSharedPreferences(MUSIC_PREFS_NAME, Context.MODE_PRIVATE);

        LinearLayout bridgeCard = makeCard(ctx, dp);
        LinearLayout brRow = new LinearLayout(ctx);
        brRow.setOrientation(LinearLayout.HORIZONTAL);
        brRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView brLbl = makeText(ctx, t("Estado del puente", "Bridge status"), 13, Color.WHITE, true);
        brLbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        brRow.addView(brLbl);
        TextView brBadge = makeText(ctx, t("Conectado", "Connected"), 11, MINT, true);
        brBadge.setPadding((int) (8 * dp), (int) (3 * dp), (int) (8 * dp), (int) (3 * dp));
        styleRounded(brBadge, MINT_SOFT, Color.TRANSPARENT, 6f * dp, dp);
        brRow.addView(brBadge);
        bridgeCard.addView(brRow);
        TextView brDesc = makeText(ctx, t(
                "Sincronizando metadatos de cola, posición Canción ↔ Vídeo y estado de reproducción en tiempo real sin requerir Premium.",
                "Syncing queue metadata, Song ↔ Video position, and live playback state without requiring Premium."),
                12, 0xCC94A3B8, false);
        brDesc.setPadding(0, (int) (6 * dp), 0, 0);
        bridgeCard.addView(brDesc);
        root.addView(bridgeCard);

        LinearLayout adsCard = makeCard(ctx, dp);
        adsCard.addView(makeSectionHeading(ctx, t("Anuncios y Premium", "Ads & Premium"), dp));
        addMusicPrefSwitch(ctx, adsCard, mp, "block_music_ads", t("Bloquear anuncios de audio y video", "Block audio & video ads"), true, dp);
        addMusicPrefSwitch(ctx, adsCard, mp, "hide_ad_ui", t("Ocultar banners de Actualizar a Premium", "Hide Upgrade to Premium banners"), true, dp);
        addMusicPrefSwitch(ctx, adsCard, mp, "hide_mealbar_promos", t("Ocultar avisos promocionales", "Hide promotional popups"), true, dp);
        root.addView(adsCard);

        LinearLayout playCard = makeCard(ctx, dp);
        playCard.addView(makeSectionHeading(ctx, t("Reproducción y Audio", "Playback & Audio"), dp));
        addMusicPrefSwitch(ctx, playCard, mp, "background_playback", t("Reproducción en segundo plano", "Background playback"), true, dp);
        addMusicPrefSwitch(ctx, playCard, mp, "audio_video_switch", t("Cambio Canción / Video sin reiniciar", "Song / Video switch without restarting"), true, dp);
        addMusicPrefSwitch(ctx, playCard, mp, "disable_drc", t("Desactivar compresión de audio (DRC)", "Disable DRC audio compression"), true, dp);
        addMusicPrefSwitch(ctx, playCard, mp, "allow_screenshots", t("Permitir capturas de pantalla", "Allow screenshots"), true, dp);
        root.addView(playCard);

        LinearLayout perfCard = makeCard(ctx, dp);
        perfCard.addView(makeSectionHeading(ctx, t("Rendimiento y Privacidad", "Performance & Privacy"), dp));
        addMusicPrefSwitch(ctx, perfCard, mp, "opt_ram_cache", t("Optimizar RAM y caché de imágenes", "Optimize RAM & image cache"), true, dp);
        addMusicPrefSwitch(ctx, perfCard, mp, "opt_startup_battery", t("Optimizar inicio y batería", "Optimize startup & battery"), true, dp);
        addMusicPrefSwitch(ctx, perfCard, mp, "disable_telemetry", t("Bloquear telemetría y analítica", "Block telemetry & analytics"), true, dp);
        addMusicPrefSwitch(ctx, perfCard, mp, "sanitize_shares", t("Limpiar enlaces compartidos (si/utm)", "Clean shared links (si/utm)"), true, dp);
        addMusicPrefSwitch(ctx, perfCard, mp, "opt_network_quic", t("Optimizar red (sin hints ads / NQE)", "Optimize network (strip ad hints / NQE)"), true, dp);
        root.addView(perfCard);

        root.addView(makeInfoHint(ctx, t("Algunos cambios de YouTube Music requieren reiniciar la app.",
                "Some YouTube Music changes require restarting the app."), dp));
    }

    // ==================== TAB 4: DIAGNÓSTICO / DIAGNOSTICS ====================
    private static void renderDiagnosticsTab(Context ctx, LinearLayout root, DjCore core, float dp) {
        LinearLayout topRow = new LinearLayout(ctx);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        topRow.setPadding(0, 0, 0, (int) (10 * dp));
        TextView hdr = makeText(ctx, t("Registro de diagnóstico", "Diagnostics log"), 14, Color.WHITE, true);
        hdr.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        topRow.addView(hdr);

        final String summary = DjDiagnostics.buildSummary(
                core.getStateMachine(), core.getAudioMixer(), core.getCacheManager(),
                core.getQueueController(), core.getProfileEngine(), core.getMemoryEngine());
        final String fullLog = summary + t("\n\n--- Eventos recientes ---\n", "\n\n--- Recent events ---\n")
                + DjDiagnostics.getRecentEventsText(16);

        LinearLayout copyBtn = new LinearLayout(ctx);
        copyBtn.setOrientation(LinearLayout.HORIZONTAL);
        copyBtn.setGravity(Gravity.CENTER_VERTICAL);
        copyBtn.setPadding((int) (12 * dp), (int) (7 * dp), (int) (12 * dp), (int) (7 * dp));
        styleRounded(copyBtn, SURFACE_CONTROL, BORDER_SUBTLE, 10f * dp, dp);
        copyBtn.setClickable(true);
        copyBtn.setFocusable(true);
        DjBrandViews.DjIconView cpIc = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.COPY, TEXT_PRIMARY);
        int cpPx = (int) (14 * dp);
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(cpPx, cpPx);
        cpLp.rightMargin = (int) (6 * dp);
        cpIc.setLayoutParams(cpLp);
        copyBtn.addView(cpIc);
        copyBtn.addView(makeText(ctx, t("Copiar log", "Copy log"), 12, TEXT_PRIMARY, true));
        copyBtn.setOnClickListener(v -> {
            try {
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("PatchLab AI DJ Log", fullLog));
                toast(ctx, t("Registro copiado al portapapeles", "Log copied to clipboard"));
            } catch (Throwable ignored) {}
        });
        topRow.addView(copyBtn);
        root.addView(topRow);

        // Dark monospace log console (#070B0E)
        TextView consoleTv = makeText(ctx, fullLog, 11, 0xFFCBD5E1, false);
        consoleTv.setTypeface(Typeface.MONOSPACE);
        consoleTv.setTextIsSelectable(true);
        styleRounded(consoleTv, 0xFF070B0E, BORDER_SUBTLE, 12f * dp, dp);
        int cp = (int) (12 * dp);
        consoleTv.setPadding(cp, cp, cp, cp);
        root.addView(consoleTv);

        // Memory, JSON backup & secret wipe
        LinearLayout toolsCard = makeCard(ctx, dp);
        LinearLayout.LayoutParams tcLp = (LinearLayout.LayoutParams) toolsCard.getLayoutParams();
        tcLp.topMargin = (int) (14 * dp);
        toolsCard.setLayoutParams(tcLp);

        Switch memSw = makeSwitchRow(ctx, toolsCard, t("Memoria persistente", "Persistent memory"),
                t("Recuerda estilo y evita repetir guiones", "Remembers style and avoids repeating scripts"),
                DjSettings.isMemoryEnabled(), dp);
        memSw.setOnCheckedChangeListener((b, c) -> DjSettings.setMemoryEnabled(c));
        toolsCard.addView(makeDivider(ctx, dp));

        LinearLayout expRow = new LinearLayout(ctx);
        expRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams erLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        erLp.topMargin = (int) (10 * dp);
        expRow.setLayoutParams(erLp);

        Button expBtn = makeSecondaryBtn(ctx, t("Exportar JSON", "Export JSON"), dp);
        expBtn.setOnClickListener(v -> {
            String json = DjSettings.exportConfigWithoutSecrets();
            try {
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("PatchLab Config", json));
            } catch (Throwable ignored) {}
            toast(ctx, t("JSON copiado (sin claves API)", "JSON copied (no API keys)"));
        });
        Button impBtn = makeSecondaryBtn(ctx, t("Importar JSON", "Import JSON"), dp);
        impBtn.setOnClickListener(v -> {
            final EditText impEt = makeInput(ctx, t("Pega el JSON exportado sin secretos", "Paste exported JSON (no secrets)"), dp);
            impEt.setSingleLine(false);
            impEt.setMinLines(4);
            new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(t("Importar configuración", "Import settings"))
                    .setView(impEt)
                    .setPositiveButton(t("Importar", "Import"), (d, w) -> {
                        boolean ok = DjSettings.importConfigWithoutSecrets(impEt.getText().toString().trim());
                        toast(ctx, ok ? t("Configuración importada", "Settings imported") : t("JSON inválido", "Invalid JSON"));
                    })
                    .setNegativeButton(t("Cancelar", "Cancel"), null)
                    .show();
        });
        addWeighted(expRow, expBtn, dp, true);
        addWeighted(expRow, impBtn, dp, false);
        toolsCard.addView(expRow);

        LinearLayout wipeRow = new LinearLayout(ctx);
        wipeRow.setOrientation(LinearLayout.HORIZONTAL);
        Button clearMem = makeSecondaryBtn(ctx, t("Borrar memoria", "Clear memory"), dp);
        clearMem.setOnClickListener(v -> {
            if (core.getMemoryEngine() != null) core.getMemoryEngine().clearAllMemory();
            if (core.getCacheManager() != null) core.getCacheManager().clearAll();
            toast(ctx, t("Memoria y caché limpiadas", "Memory and cache cleared"));
        });
        Button wipeKeys = makeSecondaryBtn(ctx, t("Borrar claves API", "Delete API keys"), dp);
        wipeKeys.setTextColor(DANGER);
        wipeKeys.setOnClickListener(v -> {
            DjSecurity.deleteAllSecrets();
            toast(ctx, t("Todas las claves API eliminadas", "All API keys deleted"));
        });
        addWeighted(wipeRow, clearMem, dp, true);
        addWeighted(wipeRow, wipeKeys, dp, false);
        toolsCard.addView(wipeRow);

        root.addView(toolsCard);
    }

    // ==================== REDESIGN UI BUILDING BLOCKS ====================

    private static boolean saveVoiceKey(EditText input, String slot) {
        String key = input.getText().toString().trim();
        if (key.isEmpty()) return true;
        if (!DjSecurity.saveSecret(slot, key)) return false;
        input.setText("");
        return true;
    }

    private interface IntConsumer { void accept(int value); }

    private static AdapterView.OnItemSelectedListener onSelect(final IntConsumer fn) {
        return new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { fn.accept(pos); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        };
    }

    private static void addMusicPrefSwitch(Context ctx, LinearLayout parent, SharedPreferences mp,
                                           String key, String label, boolean def, float dp) {
        Switch sw = makeSimpleSwitch(ctx, label, mp.getBoolean(key, def), dp);
        sw.setOnCheckedChangeListener((b, c) -> mp.edit().putBoolean(key, c).apply());
        parent.addView(sw);
    }

    private static LinearLayout makeSectionHeading(Context ctx, String title, float dp) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (4 * dp), 0, (int) (8 * dp));
        View bar = new View(ctx);
        styleRounded(bar, MINT, Color.TRANSPARENT, 99f * dp, dp);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams((int) (4 * dp), (int) (16 * dp));
        blp.rightMargin = (int) (8 * dp);
        bar.setLayoutParams(blp);
        row.addView(bar);
        row.addView(makeText(ctx, title, 15, Color.WHITE, true));
        return row;
    }

    private static LinearLayout makeInfoHint(Context ctx, String text, float dp) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        row.setPadding(0, (int) (8 * dp), 0, (int) (4 * dp));
        DjBrandViews.DjIconView ic = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.INFO, 0xCC94A3B8);
        int sz = (int) (15 * dp);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(sz, sz);
        ilp.rightMargin = (int) (8 * dp);
        ilp.topMargin = (int) (1 * dp);
        ic.setLayoutParams(ilp);
        row.addView(ic);
        TextView tv = makeText(ctx, text, 12, 0xB394A3B8, false);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(tv);
        return row;
    }

    private static LinearLayout makeLeftAccordion(Context ctx, String title, final View body, float dp) {
        LinearLayout card = makeCard(ctx, dp);
        card.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams clp = (LinearLayout.LayoutParams) card.getLayoutParams();
        clp.topMargin = (int) (8 * dp);
        card.setLayoutParams(clp);

        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding((int) (14 * dp), (int) (12 * dp), (int) (14 * dp), (int) (12 * dp));
        hdr.setClickable(true);
        hdr.setFocusable(true);
        TextView t = makeText(ctx, title, 13, 0xFFE2E8F0, true);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hdr.addView(t);
        final DjBrandViews.DjIconView chev = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.CHEVRON_DOWN, TEXT_SLATE);
        chev.setLayoutParams(new LinearLayout.LayoutParams((int) (15 * dp), (int) (15 * dp)));
        hdr.addView(chev);
        card.addView(hdr);

        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding((int) (14 * dp), 0, (int) (14 * dp), (int) (14 * dp));
        wrap.addView(makeDivider(ctx, dp));
        wrap.addView(body);
        wrap.setVisibility(View.GONE);
        card.addView(wrap);

        hdr.setOnClickListener(v -> {
            boolean open = wrap.getVisibility() != View.VISIBLE;
            wrap.setVisibility(open ? View.VISIBLE : View.GONE);
            chev.setRotation(open ? 180f : 0f);
        });
        return card;
    }

    private static Switch makeSwitchRow(Context ctx, LinearLayout parent, String title, String subtitle,
                                        boolean checked, float dp) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (8 * dp), 0, (int) (8 * dp));
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(makeText(ctx, title, 13, Color.WHITE, true));
        col.addView(makeText(ctx, subtitle, 11, 0xBF94A3B8, false));
        row.addView(col);
        Switch sw = new Switch(ctx);
        sw.setChecked(checked);
        styleMintSwitch(sw);
        row.addView(sw);
        parent.addView(row);
        return sw;
    }

    private static Switch makeSimpleSwitch(Context ctx, String label, boolean checked, float dp) {
        Switch sw = new Switch(ctx);
        sw.setText(label);
        sw.setTextColor(TEXT_PRIMARY);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sw.setChecked(checked);
        sw.setPadding(0, (int) (7 * dp), 0, (int) (7 * dp));
        styleMintSwitch(sw);
        return sw;
    }

    private static void styleMintSwitch(Switch sw) {
        try {
            int[][] states = new int[][] {
                    new int[] { android.R.attr.state_checked },
                    new int[] {}
            };
            sw.setThumbTintList(new ColorStateList(states, new int[] { Color.WHITE, 0xFFCBD5E1 }));
            sw.setTrackTintList(new ColorStateList(states, new int[] { MINT, SURFACE_CONTROL }));
        } catch (Throwable ignored) {}
    }

    private static LinearLayout makeCard(Context ctx, float dp) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        styleRounded(card, SURFACE_CARD, BORDER_SUBTLE, 16f * dp, dp);
        int p = (int) (14 * dp);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (12 * dp);
        card.setLayoutParams(lp);
        return card;
    }

    private static TextView makeFieldLabel(Context ctx, String text, float dp) {
        TextView tv = makeText(ctx, text, 12, 0xFFCBD5E1, true);
        tv.setPadding(0, (int) (10 * dp), 0, (int) (5 * dp));
        return tv;
    }

    private static Spinner makeCleanSpinner(Context ctx, String[] items, int selectedIdx, float dp) {
        Spinner sp = new Spinner(ctx);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, items) {
            @Override
            public View getView(int pos, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(pos, convertView, parent);
                tv.setTextColor(Color.WHITE);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                return tv;
            }
            @Override
            public View getDropDownView(int pos, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(pos, convertView, parent);
                tv.setTextColor(TEXT_PRIMARY);
                tv.setBackgroundColor(SURFACE_CARD);
                int p = (int) (12 * dp);
                tv.setPadding(p, p, p, p);
                return tv;
            }
        };
        sp.setAdapter(adapter);
        if (selectedIdx >= 0 && selectedIdx < items.length) sp.setSelection(selectedIdx);
        styleRounded(sp, SURFACE_CONTROL, BORDER_SUBTLE, 12f * dp, dp);
        int p = (int) (10 * dp);
        sp.setPadding(p, p, p, p);
        return sp;
    }

    private static EditText makeInput(Context ctx, String hint, float dp) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setHintTextColor(0xFF64748B);
        et.setTextColor(Color.WHITE);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        et.setSingleLine(true);
        styleRounded(et, SURFACE_CONTROL, BORDER_SUBTLE, 12f * dp, dp);
        int px = (int) (12 * dp);
        int py = (int) (10 * dp);
        et.setPadding(px, py, px, py);
        return et;
    }

    private static EditText makePasswordInput(Context ctx, String hint, float dp) {
        EditText et = makeInput(ctx, hint, dp);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        return et;
    }

    private static Button makePrimaryBtn(Context ctx, String label, float dp) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(SURFACE_BASE);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setMinimumHeight((int) (44 * dp));
        b.setMinHeight((int) (44 * dp));
        styleRounded(b, MINT, Color.TRANSPARENT, 12f * dp, dp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (6 * dp);
        b.setLayoutParams(lp);
        return b;
    }

    private static Button makeSecondaryBtn(Context ctx, String label, float dp) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(TEXT_PRIMARY);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setMinimumHeight((int) (44 * dp));
        b.setMinHeight((int) (44 * dp));
        styleRounded(b, Color.TRANSPARENT, 0x26FFFFFF, 12f * dp, dp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (6 * dp);
        b.setLayoutParams(lp);
        return b;
    }

    private static LinearLayout makeSeekRow(
            Context ctx, String label, final int min, int max, int current,
            final String suffix, final IntConsumer onChange, float dp
    ) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setPadding(0, (int) (10 * dp), 0, (int) (4 * dp));
        TextView nameTv = makeText(ctx, label, 12, 0xFFCBD5E1, false);
        nameTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView valTv = makeText(ctx, current + suffix, 12, MINT, true);
        hdr.addView(nameTv);
        hdr.addView(valTv);
        box.addView(hdr);

        SeekBar sb = new SeekBar(ctx);
        sb.setMax(Math.max(1, max - min));
        sb.setProgress(Math.max(0, Math.min(max - min, current - min)));
        sb.getProgressDrawable().setColorFilter(MINT, PorterDuff.Mode.SRC_IN);
        sb.getThumb().setColorFilter(MINT, PorterDuff.Mode.SRC_IN);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int v = min + p;
                valTv.setText(v + suffix);
                if (fromUser) onChange.accept(v);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(sb);
        return box;
    }

    private static void showInlineResult(TextView tv, String msg, boolean ok) {
        tv.setText(msg);
        tv.setTextColor(ok ? MINT : DANGER);
        tv.setVisibility(View.VISIBLE);
    }

    private static void addWeighted(LinearLayout row, Button b, float dp, boolean isLeft) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        if (isLeft) lp.rightMargin = (int) (5 * dp);
        else lp.leftMargin = (int) (5 * dp);
        lp.topMargin = (int) (4 * dp);
        b.setLayoutParams(lp);
        row.addView(b);
    }

    private static View makeDivider(Context ctx, float dp) {
        View d = new View(ctx);
        d.setBackgroundColor(DIVIDER_SUBTLE);
        d.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1f, dp)));
        return d;
    }

    private static void styleCircle(View v, int fillColor, int strokeColor, float dp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(fillColor);
        if (strokeColor != Color.TRANSPARENT) bg.setStroke((int) Math.max(1f, dp), strokeColor);
        v.setBackground(bg);
    }

    private static void styleRounded(View v, int fillColor, int strokeColor, float radiusPx, float dp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(radiusPx);
        if (strokeColor != Color.TRANSPARENT) bg.setStroke((int) Math.max(1f, dp), strokeColor);
        v.setBackground(bg);
    }

    private static TextView makeText(Context ctx, String text, int sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static void toast(Context ctx, String msg) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
    }
}
