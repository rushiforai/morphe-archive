package app.patchlab.music.aidj;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * Unified, clean, intuitive PatchLab Hub for YouTube Music + AI DJ Intelligence 2.0.
 * Merges PatchLab Music & AI DJ into ONE simple 4-tab dark-theme menu with progressive
 * disclosure so everyday users see only clear controls while power users can expand
 * endpoint, voice, and JSON backup options.
 */
public final class DjSettingsDialog {

    private static final String MUSIC_PREFS_NAME = "patchlab_music_prefs";

    private static final int BG_DARK = DjBrandViews.OBSIDIAN_BG;
    private static final int CARD_DARK = DjBrandViews.SURFACE_CARD;
    private static final int BTN_DARK = DjBrandViews.SURFACE_CONTROL;
    private static final int ACCENT = 0xFF00BFA5;
    private static final int ACCENT_BLUE = 0xFF1DE9B6;
    private static final int TEXT_PRIMARY = DjBrandViews.TEXT_LIGHT;
    private static final int TEXT_SECONDARY = DjBrandViews.TEXT_SLATE;

    private static final String[] TABS = new String[] {
            "AI DJ",
            "Cerebro y Voz",
            "Música",
            "YouTube Music"
    };

    private DjSettingsDialog() {}

    public static void show(final Context ctx) {
        show(ctx, 0);
    }

    static void showBrainVoice(Context ctx) {
        show(ctx, 1);
    }

    private static void show(Context ctx, int initialTab) {
        if (ctx == null) return;
        final Handler main = new Handler(Looper.getMainLooper());
        final DjCore core = DjCore.get();
        final float dp = ctx.getResources().getDisplayMetrics().density;

        LinearLayout outer = new LinearLayout(ctx);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(BG_DARK);

        // Clean OLED Studio Header with Signature DJ Logo
        int pad = (int) (14 * dp);
        LinearLayout headerBox = new LinearLayout(ctx);
        headerBox.setOrientation(LinearLayout.HORIZONTAL);
        headerBox.setGravity(Gravity.CENTER_VERTICAL);
        headerBox.setPadding(pad, pad, pad, (int) (10 * dp));
        DjBrandViews.DjSignatureLogoView brandLogo = new DjBrandViews.DjSignatureLogoView(ctx);
        int blPx = (int) (38 * dp);
        LinearLayout.LayoutParams blLp = new LinearLayout.LayoutParams(blPx, blPx);
        blLp.rightMargin = (int) (10 * dp);
        brandLogo.setLayoutParams(blLp);
        headerBox.addView(brandLogo);

        LinearLayout headerTitles = new LinearLayout(ctx);
        headerTitles.setOrientation(LinearLayout.VERTICAL);
        headerTitles.addView(makeText(ctx, "PatchLab AI DJ", 19, TEXT_PRIMARY, true));
        headerBox.addView(headerTitles);
        outer.addView(headerBox);

        // Clean 4-tab bar (obsidian dark + turquoise active tab)
        LinearLayout tabBar = new LinearLayout(ctx);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setBackgroundColor(0xFF0F141D);
        tabBar.setPadding((int) (6 * dp), (int) (6 * dp), (int) (6 * dp), (int) (6 * dp));
        outer.addView(tabBar);

        ScrollView bodyScroll = new ScrollView(ctx);
        bodyScroll.setBackgroundColor(BG_DARK);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (470 * dp));
        bodyScroll.setLayoutParams(scrollLp);
        final LinearLayout content = new LinearLayout(ctx);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(pad, (int) (10 * dp), pad, pad);
        bodyScroll.addView(content);
        outer.addView(bodyScroll);

        final Button[] tabButtons = new Button[TABS.length];
        final Runnable[] renderers = new Runnable[TABS.length];
        final int[] activeIdx = new int[] { initialTab };

        final Runnable refreshTabStyles = () -> {
            for (int i = 0; i < tabButtons.length; i++) {
                boolean sel = (i == activeIdx[0]);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(sel ? ACCENT : BTN_DARK);
                bg.setCornerRadius(10 * dp);
                tabButtons[i].setBackground(bg);
                tabButtons[i].setTextColor(sel ? 0xFF041314 : TEXT_SECONDARY);
            }
        };

        renderers[0] = () -> renderAiDjTab(ctx, content, core, main, dp);
        renderers[1] = () -> renderBrainVoiceTab(ctx, content, core, main, dp);
        renderers[2] = () -> renderMusicTab(ctx, content, core, main, dp);
        renderers[3] = () -> renderYouTubeMusicTab(ctx, content, core, dp);

        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            Button tb = new Button(ctx);
            tb.setText(TABS[i]);
            tb.setAllCaps(false);
            tb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            tb.setPadding((int) (4 * dp), (int) (8 * dp), (int) (4 * dp), (int) (8 * dp));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            lp.setMargins((int) (3 * dp), 0, (int) (3 * dp), 0);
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
        renderers[initialTab].run();

        AlertDialog dialog = new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setView(outer)
                .setPositiveButton("Cerrar", null)
                .create();
        dialog.show();
    }

    // ==================== TAB 1: AI DJ (SIMPLE & DIRECTO) ====================
    private static void renderAiDjTab(Context ctx, LinearLayout root, DjCore core, Handler main, float dp) {
        LlmProviderConfig brain = DjSettings.getBrainPrimaryConfig();
        boolean hasBrain = !brain.modelId.isEmpty()
                && (!brain.requiresApiKey || DjSecurity.resolveBrainApiKey(brain, false) != null);
        DjContextEngine.ContextSnapshot snap = core.getContextEngine().snapshot();
        String playing = (snap != null && snap.current != null && snap.current.isValid())
                ? (snap.current.title + " · " + snap.current.artist)
                : "Sin canción activa detectada";

        final TextView statusCard = makeCardText(ctx,
                (DjSettings.isEnabled() ? "● AI DJ ACTIVO" : "○ AI DJ DESACTIVADO")
                        + "\nCerebro: " + (hasBrain ? brain.name : "Selección local de canciones")
                        + "\nVoz: " + DjSettings.getVoiceProvider().labelEs
                        + "\nSonando: " + playing,
                dp);
        root.addView(statusCard);

        Switch enableSw = makeSwitch(ctx, "Activar AI DJ", DjSettings.isEnabled(), dp);
        enableSw.setOnCheckedChangeListener((b, checked) -> {
            core.setEnabled(checked);
            statusCard.setText((checked ? "● AI DJ ACTIVO" : "○ AI DJ DESACTIVADO")
                    + "\nCerebro: " + (hasBrain ? brain.name : "Selección local de canciones")
                    + "\nVoz: " + DjSettings.getVoiceProvider().labelEs
                    + "\nSonando: " + playing);
            toast(ctx, checked ? "AI DJ activado" : "AI DJ desactivado");
        });
        root.addView(enableSw);

        // Quick Action Row: Speak Now + Feedback Panel
        LinearLayout actionRow = new LinearLayout(ctx);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        Button speakNowBtn = makeBtn(ctx, "Hablar ahora", ACCENT, dp);
        speakNowBtn.setOnClickListener(v -> {
            statusCard.setText("Generando una intervención del DJ…");
            core.triggerDjNowAsync((ok, msg) -> main.post(() -> {
                statusCard.setText(msg);
                toast(ctx, msg);
            }));
        });
        Button fbBtn = makeBtn(ctx, "Abrir Mezclador DJ", 0xFF00897B, dp);
        fbBtn.setOnClickListener(v -> DjConsoleSheet.show(ctx));
        addWeighted(actionRow, speakNowBtn, dp);
        addWeighted(actionRow, fbBtn, dp);
        root.addView(actionRow);

        // Frequency (Frequent options right at the top!)
        root.addView(makeLabel(ctx, "¿Qué tan seguido habla el DJ?", dp));
        DjSettings.Frequency[] freqs = DjSettings.Frequency.values();
        String[] freqLabels = new String[freqs.length];
        int fSel = 0;
        for (int i = 0; i < freqs.length; i++) {
            freqLabels[i] = freqs[i].labelEs;
            if (freqs[i] == DjSettings.getFrequency()) fSel = i;
        }
        Spinner freqSp = makeSpinner(ctx, freqLabels, fSel, dp);
        freqSp.setOnItemSelectedListener(onSelect(pos -> DjSettings.setFrequency(freqs[pos])));
        root.addView(freqSp);

        root.addView(makeLabel(ctx, "Idioma del DJ", dp));
        DjSettings.Language[] langs = DjSettings.Language.values();
        String[] langLabels = new String[langs.length];
        int lSel = 0;
        for (int i = 0; i < langs.length; i++) {
            langLabels[i] = langs[i].labelEs;
            if (langs[i] == DjSettings.getLanguage()) lSel = i;
        }
        Spinner langSp = makeSpinner(ctx, langLabels, lSel, dp);
        langSp.setOnItemSelectedListener(onSelect(pos -> DjSettings.setLanguage(langs[pos])));
        root.addView(langSp);

        Switch pillSw = makeSwitch(ctx, "Mostrar botón rápido DJ en el reproductor", DjSettings.isShowPlayerButton(), dp);
        pillSw.setOnCheckedChangeListener((b, c) -> {
            DjSettings.setShowPlayerButton(c);
            DjUiController.refreshIndicator();
        });
        root.addView(pillSw);

        // Collapsible DJ style tuning
        final LinearLayout advDjBox = new LinearLayout(ctx);
        advDjBox.setOrientation(LinearLayout.VERTICAL);
        advDjBox.setVisibility(View.GONE);
        advDjBox.addView(makeSeekRow(ctx, "Energía del DJ", 10, 100, DjSettings.getEnergyLevel(), "%", DjSettings::setEnergyLevel, dp));
        advDjBox.addView(makeSeekRow(ctx, "Humor / espontaneidad", 0, 100, DjSettings.getHumorLevel(), "%", DjSettings::setHumorLevel, dp));
        advDjBox.addView(makeSeekRow(ctx, "Duración máxima al hablar", 5, 25, DjSettings.getMaxSpeechSeconds(), " s", DjSettings::setMaxSpeechSeconds, dp));
        advDjBox.addView(makeSeekRow(ctx, "Intervalo personalizado (si aplica)", 1, 60, DjSettings.getCustomIntervalMinutes(), " min", DjSettings::setCustomIntervalMinutes, dp));
        advDjBox.addView(makeLabel(ctx, "Tu nombre (opcional)", dp));
        final EditText nameEt = makeInput(ctx, "Cómo te puede llamar el DJ", dp);
        nameEt.setText(DjSettings.getListenerName());
        advDjBox.addView(nameEt);
        Button saveName = makeBtn(ctx, "Guardar nombre", BTN_DARK, dp);
        saveName.setOnClickListener(v -> {
            DjSettings.setListenerName(nameEt.getText().toString().trim());
            toast(ctx, "Nombre guardado");
        });
        advDjBox.addView(saveName);

        root.addView(makeCollapsibleToggle(ctx, "▸ Ajustes de personalidad y ritmo", "▾ Ocultar ajustes de ritmo", advDjBox, dp));
        root.addView(advDjBox);
        // Actividad reciente en vivo (para verificar detección entre canciones)
        LinearLayout logCard = new LinearLayout(ctx);
        logCard.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable logBg = new GradientDrawable();
        logBg.setColor(CARD_DARK);
        logBg.setCornerRadius(10 * dp);
        logCard.setBackground(logBg);
        int lpad = (int) (10 * dp);
        logCard.setPadding(lpad, lpad, lpad, lpad);
        LinearLayout.LayoutParams logLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        logLp.setMargins(0, (int) (8 * dp), 0, (int) (4 * dp));
        logCard.setLayoutParams(logLp);
        logCard.addView(makeText(ctx, "Actividad en vivo", 13, 0xFFFF8A80, true));
        TextView logTv = makeText(ctx, DjDiagnostics.getRecentEventsText(5), 11, TEXT_SECONDARY, false);
        logTv.setPadding(0, (int) (4 * dp), 0, 0);
        logCard.addView(logTv);
        root.addView(logCard);
    }

    // ==================== TAB 2: CEREBRO Y VOZ (LIMPIO Y CLARO) ====================
    private static void renderBrainVoiceTab(Context ctx, LinearLayout root, DjCore core, Handler main, float dp) {
        // --- CARD 1: CEREBRO (MOTOR A) ---
        root.addView(makeSectionTitle(ctx, "Cerebro del DJ", dp));
        final LlmProviderConfig cfg = DjSettings.getBrainPrimaryConfig();

        root.addView(makeLabel(ctx, "Protocolo del endpoint personalizado", dp));
        LlmProviderConfig.Protocol[] protos = {
                LlmProviderConfig.Protocol.OPENAI_COMPATIBLE, LlmProviderConfig.Protocol.ANTHROPIC_MESSAGES
        };
        Spinner protoSp = makeSpinner(ctx, new String[]{"OpenAI Chat Completions", "Claude Messages"},
                cfg.protocol == protos[1] ? 1 : 0, dp);
        root.addView(protoSp);

        root.addView(makeLabel(ctx, "Modelo", dp));
        final EditText modelEt = makeInput(ctx, "ID exacto del modelo en tu servidor", dp);
        modelEt.setText(cfg.modelId);
        root.addView(modelEt);

        root.addView(makeLabel(ctx, "URL completa de la API", dp));
        final EditText endpointEt = makeInput(ctx, "https://tu-servidor/v1/chat/completions", dp);
        endpointEt.setText(cfg.baseUrl.isEmpty() && cfg.endpointPath.isEmpty() ? "" : cfg.resolvedEndpointUrl());
        root.addView(endpointEt);

        root.addView(makeLabel(ctx, "Clave API del cerebro", dp));
        final EditText brainKeyEt = makePasswordInput(ctx, DjSecurity.hasSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY)
                ? "Clave guardada · escribe para cambiarla" : "Pega la clave de tu proveedor", dp);
        root.addView(brainKeyEt);

        root.addView(makeLabel(ctx, "Temperatura", dp));
        LlmProviderConfig.SamplingMode[] samplingModes = LlmProviderConfig.SamplingMode.values();
        String[] samplingLabels = new String[samplingModes.length];
        for (int i = 0; i < samplingModes.length; i++) samplingLabels[i] = samplingModes[i].labelEs;
        Spinner samplingSp = makeSpinner(ctx, samplingLabels, cfg.samplingMode.ordinal(), dp);
        root.addView(samplingSp);
        EditText temperatureEt = makeInput(ctx, "Valor fijo", dp);
        temperatureEt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        temperatureEt.setContentDescription("Temperatura fija del modelo");
        temperatureEt.setText(Double.toString(cfg.temperature));
        root.addView(temperatureEt);
        TextView samplingHelp = makeText(ctx, "", 12, TEXT_SECONDARY, false);
        root.addView(samplingHelp);

        Runnable updateSamplingHelp = () -> {
            LlmProviderConfig.SamplingMode mode = samplingModes[samplingSp.getSelectedItemPosition()];
            boolean fixed = mode == LlmProviderConfig.SamplingMode.FIXED;
            temperatureEt.setVisibility(fixed ? View.VISIBLE : View.GONE);
            if (fixed) {
                int max = LlmProviderConfig.maxTemperature(protos[protoSp.getSelectedItemPosition()]);
                samplingHelp.setText("Introduce el valor que exige tu API, entre 0 y " + max + ".");
            } else if (mode == LlmProviderConfig.SamplingMode.SERVER_DEFAULT) {
                samplingHelp.setText("El modelo decide la temperatura. Usa esta opción si tu API rechaza el parámetro.");
            } else {
                samplingHelp.setText("Usa la configuración habitual del DJ.");
            }
        };
        samplingSp.setOnItemSelectedListener(onSelect(pos -> updateSamplingHelp.run()));
        protoSp.setOnItemSelectedListener(onSelect(pos -> {
            endpointEt.setHint(pos == 0 ? "https://tu-servidor/v1/chat/completions" : "https://tu-servidor/v1/messages");
            updateSamplingHelp.run();
        }));
        updateSamplingHelp.run();

        // Hidden advanced Brain fields (clean progressive disclosure!)
        final LinearLayout advBrainBox = new LinearLayout(ctx);
        advBrainBox.setOrientation(LinearLayout.VERTICAL);
        advBrainBox.setVisibility(View.GONE);

        final Switch jsonSw = makeSwitch(ctx, "Enviar response_format JSON estricto", cfg.supportsStructuredJson, dp);
        final Switch reqKeySw = makeSwitch(ctx, "Requiere API Key", cfg.requiresApiKey, dp);
        final Switch localHttpSw = makeSwitch(ctx, "Permitir HTTP local (Ollama / LAN)", cfg.allowLocalHttp, dp);
        advBrainBox.addView(jsonSw);
        advBrainBox.addView(reqKeySw);
        advBrainBox.addView(localHttpSw);

        final TextView brainResTv = makeCardText(ctx,
                "Pega la URL completa, el ID del modelo y la clave de tu servidor.", dp);
        final java.util.function.BooleanSupplier saveBrain = () -> {
            LlmProviderConfig previous = DjSettings.getBrainPrimaryConfig();
            LlmProviderConfig u = LlmProviderConfig.fromJson(previous.toJson().toString());
            u.protocol = protos[protoSp.getSelectedItemPosition()];
            u.name = u.protocol == protos[1] ? "Claude Messages" : "OpenAI Chat Completions";
            String endpoint = endpointEt.getText().toString().trim();
            u.endpointPath = endpoint;
            u.baseUrl = endpoint.replaceFirst("(?i)/v1/(?:chat/completions|messages)$", "");
            u.modelId = modelEt.getText().toString().trim();
            u.supportsStructuredJson = jsonSw.isChecked();
            u.requiresApiKey = reqKeySw.isChecked();
            u.allowLocalHttp = localHttpSw.isChecked();
            String error = DjSecurity.validateEndpointUrl(endpoint, u.allowLocalHttp || DjSettings.isAllowLocalHttp());
            if (error != null || u.modelId.isEmpty()) {
                brainResTv.setText(error != null ? error : "Escribe la URL completa y el modelo.");
                return false;
            }
            u.samplingMode = samplingModes[samplingSp.getSelectedItemPosition()];
            try {
                if (u.samplingMode == LlmProviderConfig.SamplingMode.FIXED) {
                    u.temperature = LlmProviderConfig.parseFixedTemperature(temperatureEt.getText().toString(), u.protocol);
                } else if (u.samplingMode == LlmProviderConfig.SamplingMode.STANDARD
                        && previous.samplingMode != LlmProviderConfig.SamplingMode.STANDARD) {
                    u.temperature = LlmProviderConfig.DEFAULT_TEMPERATURE;
                }
            } catch (NumberFormatException e) {
                temperatureEt.setError("Escribe un número entre 0 y " + LlmProviderConfig.maxTemperature(u.protocol));
                temperatureEt.requestFocus();
                return false;
            }
            boolean destinationChanged = (previous.protocol == protos[1]) != (u.protocol == protos[1])
                    || !DjSecurity.sameEndpointOrigin(previous.resolvedEndpointUrl(), u.resolvedEndpointUrl());
            String key = brainKeyEt.getText().toString().trim();
            if (u.requiresApiKey && key.isEmpty()
                    && (destinationChanged || !DjSecurity.hasSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY))) {
                brainResTv.setText("Escribe la clave del nuevo proveedor para guardar este cambio.");
                return false;
            }
            if (!key.isEmpty() && !DjSecurity.saveSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY, key)) {
                brainResTv.setText("No se pudo guardar la clave del cerebro en Android.");
                return false;
            }
            if (destinationChanged) {
                if (key.isEmpty()) DjSecurity.deleteSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY);
                u.extraHeadersJson = "{}";
            }
            DjSettings.setBrainPrimaryConfig(u);
            DjSettings.setBrainFallbackEnabled(false);
            brainKeyEt.setText("");
            return true;
        };

        LinearLayout brainBtnRow = new LinearLayout(ctx);
        brainBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button saveBrainBtn = makeBtn(ctx, "Guardar Cerebro", ACCENT, dp);
        saveBrainBtn.setOnClickListener(v -> {
            if (!saveBrain.getAsBoolean()) return;
            brainResTv.setText("✓ Cerebro guardado: " + DjSettings.getBrainPrimaryConfig().modelId);
            toast(ctx, "Cerebro guardado");
        });
        Button testBrainBtn = makeBtn(ctx, "Probar Cerebro", ACCENT_BLUE, dp);
        testBrainBtn.setOnClickListener(v -> {
            if (!saveBrain.getAsBoolean()) return;
            brainResTv.setText("Probando " + DjSettings.getBrainPrimaryConfig().modelId + "…");
            core.testBrainReasoningAsync(DjSettings.getBrainPrimaryConfig(), false,
                    (ok, msg) -> main.post(() -> brainResTv.setText((ok ? "✓ " : "⚠ ") + msg)));
        });
        addWeighted(brainBtnRow, saveBrainBtn, dp);
        addWeighted(brainBtnRow, testBrainBtn, dp);
        root.addView(brainBtnRow);
        root.addView(brainResTv);

        // Fallback & model list inside collapsible advanced box
        LinearLayout advTestRow = new LinearLayout(ctx);
        advTestRow.setOrientation(LinearLayout.HORIZONTAL);
        Button listModBtn = makeBtn(ctx, "Listar modelos", BTN_DARK, dp);
        listModBtn.setOnClickListener(v -> {
            if (!saveBrain.getAsBoolean()) return;
            brainResTv.setText("Listando modelos…");
            core.listBrainModelsAsync(DjSettings.getBrainPrimaryConfig(), false,
                    (ok, msg) -> main.post(() -> brainResTv.setText(msg)));
        });
        Button delBrainKeyBtn = makeBtn(ctx, "Borrar clave", BTN_DARK, dp);
        delBrainKeyBtn.setOnClickListener(v -> {
            DjSecurity.deleteSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY);
            toast(ctx, "Clave del Cerebro eliminada");
        });
        addWeighted(advTestRow, listModBtn, dp);
        addWeighted(advTestRow, delBrainKeyBtn, dp);
        advBrainBox.addView(advTestRow);

        root.addView(makeCollapsibleToggle(ctx, "▸ Opciones avanzadas del Cerebro", "▾ Ocultar opciones del Cerebro", advBrainBox, dp));
        root.addView(advBrainBox);

        root.addView(makeSectionTitle(ctx, "Voz del DJ", dp));
        DjSettings.VoiceProvider[] providers = DjSettings.VoiceProvider.values();
        String[] voiceLabels = new String[providers.length];
        for (int i = 0; i < providers.length; i++) voiceLabels[i] = providers[i].labelEs;
        Spinner voiceSp = makeSpinner(ctx, voiceLabels, DjSettings.getVoiceProvider().ordinal(), dp);
        root.addView(voiceSp);

        TextView localHelp = makeCardText(ctx,
                "Usa una voz instalada en Android. Descarga el idioma en los ajustes de texto a voz del dispositivo.", dp);
        root.addView(localHelp);
        LinearLayout geminiForm = new LinearLayout(ctx);
        geminiForm.setOrientation(LinearLayout.VERTICAL);
        root.addView(geminiForm);
        geminiForm.addView(makeLabel(ctx, "Clave API de Gemini", dp));
        EditText geminiKey = makePasswordInput(ctx, "Clave de la voz principal", dp);
        geminiForm.addView(geminiKey);

        geminiForm.addView(makeLabel(ctx, "Clave API de Deepgram", dp));
        EditText deepgramKey = makePasswordInput(ctx, "Clave de la voz de respaldo", dp);
        geminiForm.addView(deepgramKey);
        geminiForm.addView(makeCardText(ctx, "Deepgram usa Aura 2 cuando Gemini agota la cuota o falla temporalmente.", dp));

        LinearLayout geminiModels = new LinearLayout(ctx);
        geminiModels.setOrientation(LinearLayout.VERTICAL);
        geminiModels.setVisibility(View.GONE);
        geminiForm.addView(makeCollapsibleToggle(ctx, "▸ Modelo y voz de Gemini", "▾ Ocultar modelo y voz", geminiModels, dp));
        geminiForm.addView(geminiModels);
        EditText geminiModel = makeInput(ctx, "Modelo TTS", dp);
        geminiModel.setText(DjSettings.getGeminiTtsModel());
        geminiModels.addView(geminiModel);
        EditText geminiVoice = makeInput(ctx, "Nombre de voz", dp);
        geminiVoice.setText(DjSettings.getGeminiVoiceName());
        geminiModels.addView(geminiVoice);

        LinearLayout remoteForm = new LinearLayout(ctx);
        remoteForm.setOrientation(LinearLayout.VERTICAL);
        root.addView(remoteForm);

        remoteForm.addView(makeLabel(ctx, "URL de síntesis", dp));
        EditText voiceEndpointEt = makeInput(ctx, "https://tu-servidor/v1/audio/speech", dp);
        voiceEndpointEt.setText(DjSettings.getVoiceEndpoint());
        remoteForm.addView(voiceEndpointEt);
        remoteForm.addView(makeLabel(ctx, "Modelo y voz de la API", dp));
        EditText ttsModelEt = makeInput(ctx, "Modelo de voz", dp);
        if (!DjSettings.getVoiceEndpoint().isEmpty()) ttsModelEt.setText(DjSettings.getTtsModel());
        remoteForm.addView(ttsModelEt);
        EditText voiceNameEt = makeInput(ctx, "Nombre de la voz", dp);
        if (!DjSettings.getVoiceEndpoint().isEmpty()) voiceNameEt.setText(DjSettings.getVoiceName());
        remoteForm.addView(voiceNameEt);

        EditText voiceKeyEt = makePasswordInput(ctx, "Clave API de voz", dp);
        remoteForm.addView(voiceKeyEt);
        remoteForm.addView(makeCardText(ctx, "Ejemplo: un servidor Kokoro con una voz en español y salida WAV.", dp));
        Switch localFallback = makeSwitch(ctx, "Usar voz de Android si la API agota la cuota",
                DjSettings.isLocalVoiceFallbackEnabled(), dp);
        localFallback.setOnCheckedChangeListener((b, c) -> DjSettings.setLocalVoiceFallbackEnabled(c));
        remoteForm.addView(localFallback);
        Switch voiceLocalHttp = makeSwitch(ctx, "Permitir HTTP para servidores de la red local",
                DjSettings.isAllowLocalHttp(), dp);
        remoteForm.addView(voiceLocalHttp);
        Button deleteVoiceKey = makeBtn(ctx, "Borrar clave de voz", BTN_DARK, dp);
        remoteForm.addView(deleteVoiceKey);

        final LinearLayout advVoiceBox = new LinearLayout(ctx);
        advVoiceBox.setOrientation(LinearLayout.VERTICAL);
        advVoiceBox.setVisibility(View.GONE);
        advVoiceBox.addView(makeSeekRow(ctx, "Música mientras habla el DJ", 10, 70,
                DjSettings.getMusicDuckPercent(), "%", DjSettings::setMusicDuckPercent, dp));
        advVoiceBox.addView(makeSeekRow(ctx, "Volumen de voz", 20, 100,
                DjSettings.getDjVoicePercent(), "%", DjSettings::setDjVoicePercent, dp));

        Runnable updateVoiceFields = () -> {
            DjSettings.VoiceProvider selected = providers[voiceSp.getSelectedItemPosition()];
            remoteForm.setVisibility(selected == DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS ? View.VISIBLE : View.GONE);
            geminiForm.setVisibility(selected == DjSettings.VoiceProvider.GOOGLE_GEMINI ? View.VISIBLE : View.GONE);
            localHelp.setVisibility(selected == DjSettings.VoiceProvider.ANDROID_LOCAL ? View.VISIBLE : View.GONE);
            geminiKey.setHint(DjSecurity.hasSecret(DjSecurity.SLOT_VOICE_KEY)
                    ? "Clave guardada · escribe para cambiarla" : "Clave de la voz principal");
            deepgramKey.setHint(DjSecurity.hasSecret(DjSecurity.SLOT_DEEPGRAM_VOICE_KEY)
                    ? "Clave guardada · escribe para cambiarla" : "Clave de la voz de respaldo");
            voiceKeyEt.setHint(DjSecurity.hasSecret(DjSecurity.SLOT_CUSTOM_VOICE_KEY)
                    ? "Clave guardada · escribe para cambiarla" : "Clave API (si tu servidor la requiere)");
        };
        voiceSp.setOnItemSelectedListener(onSelect(pos -> updateVoiceFields.run()));
        updateVoiceFields.run();
        deleteVoiceKey.setOnClickListener(v -> {
            DjSecurity.deleteSecret(DjSecurity.SLOT_CUSTOM_VOICE_KEY);
            voiceKeyEt.setText("");
            updateVoiceFields.run();
            toast(ctx, "Clave de voz eliminada");
        });

        TextView voiceResTv = makeCardText(ctx, "", dp);
        java.util.function.BooleanSupplier saveVoice = () -> {
            DjSettings.VoiceProvider selected = providers[voiceSp.getSelectedItemPosition()];
            if (selected == DjSettings.VoiceProvider.GOOGLE_GEMINI) {
                String model = geminiModel.getText().toString().trim();
                String voice = geminiVoice.getText().toString().trim();
                if (model.isEmpty() || voice.isEmpty()) {
                    voiceResTv.setText("Escribe el modelo y la voz de Gemini.");
                    return false;
                }
                if (!saveVoiceKey(geminiKey, DjSecurity.SLOT_VOICE_KEY)
                        || !saveVoiceKey(deepgramKey, DjSecurity.SLOT_DEEPGRAM_VOICE_KEY)) {
                    voiceResTv.setText("No se pudo guardar la clave de voz en Android.");
                    return false;
                }
                DjSettings.setGeminiTtsModel(model);
                DjSettings.setGeminiVoiceName(voice);
                updateVoiceFields.run();
            } else if (selected == DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS) {
                String endpoint = voiceEndpointEt.getText().toString().trim();
                String model = ttsModelEt.getText().toString().trim();
                String voice = voiceNameEt.getText().toString().trim();
                String error = DjSecurity.validateEndpointUrl(endpoint, voiceLocalHttp.isChecked());
                if (error != null || model.isEmpty() || voice.isEmpty()) {
                    voiceResTv.setText(error != null ? error : "Escribe el modelo y la voz de la API.");
                    return false;
                }
                String slot = DjSecurity.SLOT_CUSTOM_VOICE_KEY;
                String key = voiceKeyEt.getText().toString().trim();
                String previous = DjSettings.getVoiceEndpoint();
                boolean sameDestination = DjSecurity.sameEndpointOrigin(previous, endpoint);
                if (key.isEmpty() && !sameDestination && DjSecurity.hasSecret(slot)) {
                    voiceResTv.setText("Escribe la clave del nuevo servidor o borra la clave anterior si no se requiere.");
                    return false;
                }
                if (!key.isEmpty() && !DjSecurity.saveSecret(slot, key)) {
                    voiceResTv.setText("No se pudo guardar la clave de voz en Android.");
                    return false;
                }
                DjSettings.setAllowLocalHttp(voiceLocalHttp.isChecked());
                DjSettings.setVoiceEndpoint(endpoint);
                DjSettings.setTtsModel(model);
                DjSettings.setVoiceName(voice);
                voiceKeyEt.setText("");
                updateVoiceFields.run();
            }
            DjSettings.setVoiceProvider(selected);
            return true;
        };

        LinearLayout voiceBtnRow = new LinearLayout(ctx);
        voiceBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button saveVoiceBtn = makeBtn(ctx, "Guardar voz", ACCENT, dp);
        saveVoiceBtn.setOnClickListener(v -> {
            if (saveVoice.getAsBoolean()) voiceResTv.setText("Voz guardada: " + DjSettings.getVoiceProvider().labelEs);
        });
        Button testVoiceBtn = makeBtn(ctx, "Probar voz", ACCENT_BLUE, dp);
        testVoiceBtn.setOnClickListener(v -> {
            if (!saveVoice.getAsBoolean()) return;
            testVoiceBtn.setEnabled(false);
            voiceResTv.setText("Generando una muestra…");
            core.testVoiceAsync(false, (ok, msg) -> main.post(() -> {
                testVoiceBtn.setEnabled(true);
                voiceResTv.setText(msg);
            }));
        });
        Button testDeepgramBtn = makeBtn(ctx, "Probar Deepgram", BTN_DARK, dp);
        testDeepgramBtn.setOnClickListener(v -> {
            if (!saveVoice.getAsBoolean()) return;
            testDeepgramBtn.setEnabled(false);
            voiceResTv.setText("Generando muestra con Deepgram…");
            core.testVoiceAsync(true, (ok, msg) -> main.post(() -> {
                testDeepgramBtn.setEnabled(true);
                voiceResTv.setText(msg);
            }));
        });
        geminiForm.addView(testDeepgramBtn);
        addWeighted(voiceBtnRow, saveVoiceBtn, dp);
        addWeighted(voiceBtnRow, testVoiceBtn, dp);
        root.addView(voiceBtnRow);
        root.addView(voiceResTv);
        root.addView(makeCollapsibleToggle(ctx, "▸ Volúmenes de la mezcla", "▾ Ocultar volúmenes", advVoiceBox, dp));
        root.addView(advVoiceBox);
    }

    private static boolean saveVoiceKey(EditText input, String slot) {
        String key = input.getText().toString().trim();
        if (key.isEmpty()) return true;
        if (!DjSecurity.saveSecret(slot, key)) return false;
        input.setText("");
        return true;
    }

    // ==================== TAB 3: MÚSICA (CURADURÍA Y SESIÓN AI) ====================
    private static void renderMusicTab(Context ctx, LinearLayout root, DjCore core, Handler main, float dp) {
        root.addView(makeSectionTitle(ctx, "Curaduría y Descubrimiento Musical", dp));

        root.addView(makeLabel(ctx, "Modo musical", dp));
        DjSettings.MusicMode[] modes = DjSettings.MusicMode.values();
        String[] modeLabels = new String[modes.length];
        int mSel = 0;
        for (int i = 0; i < modes.length; i++) {
            modeLabels[i] = modes[i].labelEs;
            if (modes[i] == DjSettings.getMusicMode()) mSel = i;
        }
        Spinner modeSp = makeSpinner(ctx, modeLabels, mSel, dp);
        modeSp.setOnItemSelectedListener(onSelect(pos -> {
            if (DjSettings.getMusicMode() == modes[pos]) return;
            DjSettings.setMusicMode(modes[pos]);
            if (modes[pos] != DjSettings.MusicMode.CUSTOM_AI_SESSION && core.getOrchestrator() != null) {
                core.getOrchestrator().requestReplanAsync("mix_mode_changed");
            }
        }));
        root.addView(modeSp);

        root.addView(makeLabel(ctx, "Ambiente / Mood", dp));
        DjSettings.Mood[] moods = DjSettings.Mood.values();
        String[] moodLabels = new String[moods.length];
        int mdSel = 0;
        for (int i = 0; i < moods.length; i++) {
            moodLabels[i] = moods[i].labelEs;
            if (moods[i] == DjSettings.getSessionMood()) mdSel = i;
        }
        Spinner moodSp = makeSpinner(ctx, moodLabels, mdSel, dp);
        moodSp.setOnItemSelectedListener(onSelect(pos -> {
            if (DjSettings.getSessionMood() == moods[pos]) return;
            DjSettings.setSessionMood(moods[pos]);
            if (DjSettings.getMusicMode() == DjSettings.MusicMode.MOOD_SESSION && core.getOrchestrator() != null) {
                core.getOrchestrator().requestReplanAsync("mood_changed");
            }
        }));
        root.addView(moodSp);

        root.addView(makeSeekRow(ctx, "Música nueva (Discovery)", 0, 100,
                DjSettings.getDiscoveryPercent(), "%", DjSettings::setDiscoveryPercent, dp));

        root.addView(makeLabel(ctx, "Pide una sesión AI con tus palabras", dp));
        final EditText promptEt = makeMultilineInput(ctx, "Ej: electrónica nocturna suave para trabajar sin distracciones", 2, dp);
        promptEt.setText(DjSettings.getCustomSessionPrompt());
        root.addView(promptEt);

        final TextView musicStatus = makeCardText(ctx,
                "Bloque curado: " + core.getQueueController().size() + " pistas reales verificadas.", dp);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button curateBtn = makeBtn(ctx, "Crear sesión", ACCENT, dp);
        curateBtn.setOnClickListener(v -> {
            musicStatus.setText("Buscando canciones reales en YouTube Music…");
            core.startCustomAiSessionAsync(promptEt.getText().toString().trim(),
                    (ok, msg) -> main.post(() -> musicStatus.setText(msg)));
        });
        Button playNextBtn = makeBtn(ctx, "Siguiente pista", ACCENT_BLUE, dp);
        playNextBtn.setOnClickListener(v -> musicStatus.setText(core.playNextPlannedTrack()));
        addWeighted(row, curateBtn, dp);
        addWeighted(row, playNextBtn, dp);
        root.addView(row);
        root.addView(musicStatus);

        if (core.getProfileEngine() != null) {
            root.addView(makeCardText(ctx, core.getProfileEngine().buildHumanSummary(), dp));
            List<String> excl = core.getProfileEngine().getExcludedArtistsList();
            if (!excl.isEmpty()) {
                Button clearExcl = makeBtn(ctx, "Limpiar exclusiones (" + excl.size() + ")", BTN_DARK, dp);
                clearExcl.setOnClickListener(v -> {
                    core.getProfileEngine().clearExclusions();
                    toast(ctx, "Exclusiones limpiadas");
                });
                root.addView(clearExcl);
            }
        }
    }

    // ==================== TAB 4: YOUTUBE MUSIC (PATCHLAB UNIFICADO) ====================
    private static void renderYouTubeMusicTab(Context ctx, LinearLayout root, DjCore core, float dp) {
        final SharedPreferences mp = ctx.getApplicationContext().getSharedPreferences(MUSIC_PREFS_NAME, Context.MODE_PRIVATE);

        root.addView(makeSectionTitle(ctx, "Anuncios y Premium (YouTube Music)", dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "block_music_ads", "Bloquear anuncios de audio y video", true, dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "hide_ad_ui", "Ocultar pestaña y banners de Actualizar a Premium", true, dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "hide_mealbar_promos", "Ocultar avisos emergentes promocionales", true, dp));

        root.addView(makeSectionTitle(ctx, "Reproducción y Audio", dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "background_playback", "Reproducción en segundo plano", true, dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "audio_video_switch", "Cambio Canción / Video desbloqueado", true, dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "disable_drc", "Desactivar compresión de audio (DRC)", true, dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "allow_screenshots", "Permitir capturas de pantalla", true, dp));

        root.addView(makeSectionTitle(ctx, "Rendimiento y Privacidad", dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "opt_ram_cache", "Optimizar RAM y caché de imágenes", true, dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "opt_startup_battery", "Optimizar inicio y batería", true, dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "disable_telemetry", "Bloquear telemetría y analítica", true, dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "sanitize_shares", "Limpiar enlaces compartidos (si/utm)", true, dp));
        root.addView(makeMusicPrefSwitch(ctx, mp, "opt_network_quic", "Optimizar red (sin hints ads / NQE)", true, dp));

        // Collapsible Memory, JSON Backup & Diagnostics
        final LinearLayout advBox = new LinearLayout(ctx);
        advBox.setOrientation(LinearLayout.VERTICAL);
        advBox.setVisibility(View.GONE);

        Switch memSw = makeSwitch(ctx, "Memoria persistente entre sesiones", DjSettings.isMemoryEnabled(), dp);
        memSw.setOnCheckedChangeListener((b, c) -> DjSettings.setMemoryEnabled(c));
        advBox.addView(memSw);

        LinearLayout expRow = new LinearLayout(ctx);
        expRow.setOrientation(LinearLayout.HORIZONTAL);
        Button exportBtn = makeBtn(ctx, "Exportar JSON (sin secretos)", ACCENT_BLUE, dp);
        exportBtn.setOnClickListener(v -> {
            String json = DjSettings.exportConfigWithoutSecrets();
            try {
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("PatchLab Config", json));
            } catch (Throwable ignored) {}
            new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("Configuración exportada (sin API Keys)")
                    .setMessage(json)
                    .setPositiveButton("OK", null)
                    .show();
        });
        Button importBtn = makeBtn(ctx, "Importar JSON", BTN_DARK, dp);
        importBtn.setOnClickListener(v -> {
            final EditText impEt = makeMultilineInput(ctx, "Pega aquí el JSON exportado sin secretos", 5, dp);
            new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("Importar configuración")
                    .setView(impEt)
                    .setPositiveButton("Importar", (d, w) -> {
                        boolean ok = DjSettings.importConfigWithoutSecrets(impEt.getText().toString().trim());
                        toast(ctx, ok ? "Configuración importada" : "JSON inválido");
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
        addWeighted(expRow, exportBtn, dp);
        addWeighted(expRow, importBtn, dp);
        advBox.addView(expRow);

        LinearLayout clearRow = new LinearLayout(ctx);
        clearRow.setOrientation(LinearLayout.HORIZONTAL);
        Button clearMemBtn = makeBtn(ctx, "Borrar memoria", BTN_DARK, dp);
        clearMemBtn.setOnClickListener(v -> {
            if (core.getMemoryEngine() != null) core.getMemoryEngine().clearAllMemory();
            if (core.getCacheManager() != null) core.getCacheManager().clearAll();
            toast(ctx, "Memoria y caché limpiadas");
        });
        Button wipeKeysBtn = makeBtn(ctx, "Borrar claves API", 0xFF8E2424, dp);
        wipeKeysBtn.setOnClickListener(v -> {
            DjSecurity.deleteAllSecrets();
            toast(ctx, "Todas las API Keys eliminadas");
        });
        addWeighted(clearRow, clearMemBtn, dp);
        addWeighted(clearRow, wipeKeysBtn, dp);
        advBox.addView(clearRow);

        advBox.addView(makeCardText(ctx, DjDiagnostics.buildSummary(
                core.getStateMachine(), core.getAudioMixer(), core.getCacheManager(),
                core.getQueueController(), core.getProfileEngine(), core.getMemoryEngine()
        ), dp));

        root.addView(makeCollapsibleToggle(ctx, "▸ Memoria, Respaldo JSON y Diagnóstico", "▾ Ocultar diagnóstico", advBox, dp));
        root.addView(advBox);
        root.addView(makeText(ctx, "Nota: algunos cambios de YouTube Music requieren reiniciar la app.", 11, TEXT_SECONDARY, false));
    }

    // ==================== CLEAN DARK UI HELPERS ====================

    private interface IntConsumer { void accept(int value); }

    private static AdapterView.OnItemSelectedListener onSelect(final IntConsumer fn) {
        return new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { fn.accept(pos); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        };
    }

    private static Switch makeMusicPrefSwitch(Context ctx, SharedPreferences mp, String key, String label, boolean def, float dp) {
        Switch sw = makeSwitch(ctx, label, mp.getBoolean(key, def), dp);
        sw.setOnCheckedChangeListener((b, c) -> mp.edit().putBoolean(key, c).apply());
        return sw;
    }

    private static Button makeCollapsibleToggle(Context ctx, String closedText, String openText, View target, float dp) {
        Button b = makeBtn(ctx, closedText, 0xFF20202A, dp);
        b.setTextColor(0xFF90CAF9);
        b.setOnClickListener(v -> {
            boolean show = target.getVisibility() != View.VISIBLE;
            target.setVisibility(show ? View.VISIBLE : View.GONE);
            b.setText(show ? openText : closedText);
        });
        return b;
    }

    private static TextView makeSectionTitle(Context ctx, String text, float dp) {
        TextView tv = makeText(ctx, text, 14, 0xFFFF8A80, true);
        tv.setPadding(0, (int) (10 * dp), 0, (int) (4 * dp));
        return tv;
    }

    private static TextView makeLabel(Context ctx, String text, float dp) {
        TextView tv = makeText(ctx, text, 12, TEXT_SECONDARY, false);
        tv.setPadding(0, (int) (8 * dp), 0, (int) (3 * dp));
        return tv;
    }

    private static TextView makeText(Context ctx, String text, int sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static TextView makeCardText(Context ctx, String text, float dp) {
        TextView tv = makeText(ctx, text, 12, TEXT_PRIMARY, false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD_DARK);
        bg.setCornerRadius(10 * dp);
        bg.setStroke((int) Math.max(1, dp), 0xFF2F2F3D);
        tv.setBackground(bg);
        int p = (int) (10 * dp);
        tv.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, (int) (6 * dp), 0, (int) (6 * dp));
        tv.setLayoutParams(lp);
        return tv;
    }

    private static Switch makeSwitch(Context ctx, String label, boolean checked, float dp) {
        Switch sw = new Switch(ctx);
        sw.setText(label);
        sw.setTextColor(TEXT_PRIMARY);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sw.setChecked(checked);
        sw.setPadding(0, (int) (6 * dp), 0, (int) (6 * dp));
        return sw;
    }

    private static Spinner makeSpinner(Context ctx, String[] items, int selectedIdx, float dp) {
        Spinner sp = new Spinner(ctx);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, items) {
            @Override
            public View getView(int pos, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(pos, convertView, parent);
                tv.setTextColor(TEXT_PRIMARY);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                return tv;
            }
            @Override
            public View getDropDownView(int pos, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(pos, convertView, parent);
                tv.setTextColor(TEXT_PRIMARY);
                tv.setBackgroundColor(CARD_DARK);
                int p = (int) (10 * dp);
                tv.setPadding(p, p, p, p);
                return tv;
            }
        };
        sp.setAdapter(adapter);
        if (selectedIdx >= 0 && selectedIdx < items.length) sp.setSelection(selectedIdx);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD_DARK);
        bg.setCornerRadius(10 * dp);
        bg.setStroke((int) Math.max(1, dp), 0xFF3A3A4A);
        sp.setBackground(bg);
        int p = (int) (8 * dp);
        sp.setPadding(p, p, p, p);
        return sp;
    }

    private static EditText makeInput(Context ctx, String hint, float dp) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setHintTextColor(0xFF7A7E8C);
        et.setTextColor(TEXT_PRIMARY);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        et.setSingleLine(true);
        styleInput(et, dp);
        return et;
    }

    private static EditText makePasswordInput(Context ctx, String hint, float dp) {
        EditText et = makeInput(ctx, hint, dp);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        return et;
    }

    private static EditText makeMultilineInput(Context ctx, String hint, int lines, float dp) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setHintTextColor(0xFF7A7E8C);
        et.setTextColor(TEXT_PRIMARY);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        et.setMinLines(lines);
        et.setMaxLines(lines + 3);
        et.setGravity(Gravity.TOP | Gravity.START);
        styleInput(et, dp);
        return et;
    }

    private static void styleInput(EditText et, float dp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD_DARK);
        bg.setCornerRadius(10 * dp);
        bg.setStroke((int) Math.max(1, dp), 0xFF3A3A4A);
        et.setBackground(bg);
        int p = (int) (9 * dp);
        et.setPadding(p, p, p, p);
    }

    private static LinearLayout makeSeekRow(
            Context ctx, String label, final int min, int max, int current,
            final String suffix, final IntConsumer onChange, float dp
    ) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        final TextView tv = makeText(ctx, label + ": " + current + suffix, 12, TEXT_SECONDARY, false);
        tv.setPadding(0, (int) (6 * dp), 0, (int) (2 * dp));
        box.addView(tv);

        SeekBar sb = new SeekBar(ctx);
        sb.setMax(Math.max(1, max - min));
        sb.setProgress(Math.max(0, Math.min(max - min, current - min)));
        sb.getProgressDrawable().setColorFilter(DjBrandViews.TURQUOISE, android.graphics.PorterDuff.Mode.SRC_IN);
        sb.getThumb().setColorFilter(DjBrandViews.TURQUOISE, android.graphics.PorterDuff.Mode.SRC_IN);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int v = min + p;
                tv.setText(label + ": " + v + suffix);
                if (fromUser) onChange.accept(v);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(sb);
        return box;
    }

    private static Button makeBtn(Context ctx, String label, int bgColor, float dp) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        boolean isLightAccent = (bgColor == ACCENT || bgColor == ACCENT_BLUE);
        b.setTextColor(isLightAccent ? 0xFF041314 : TEXT_PRIMARY);
        b.setTypeface(isLightAccent ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(12 * dp);
        if (!isLightAccent) {
            bg.setStroke((int) Math.max(1, dp), DjBrandViews.BORDER_DARK);
        }
        b.setBackground(bg);
        int p = (int) (9 * dp);
        b.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, (int) (5 * dp), 0, (int) (4 * dp));
        b.setLayoutParams(lp);
        return b;
    }

    private static void addWeighted(LinearLayout row, Button b, float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        int m = (int) (3 * dp);
        lp.setMargins(m, m, m, m);
        b.setLayoutParams(lp);
        row.addView(b);
    }

    private static void toast(Context ctx, String msg) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
    }
}
