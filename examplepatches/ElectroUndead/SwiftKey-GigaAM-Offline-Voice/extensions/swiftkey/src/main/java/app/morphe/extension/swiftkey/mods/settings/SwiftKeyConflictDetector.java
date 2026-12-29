package app.morphe.extension.swiftkey.mods.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;

import app.morphe.extension.swiftkey.I18n;
import hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceConfig;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Detects native Microsoft SwiftKey settings that conflict with or silently suppress
 * active mod features so we can show targeted, actionable amber warning banners only
 * when a conflict actually exists.
 */
public final class SwiftKeyConflictDetector {
    private SwiftKeyConflictDetector() {}

    public static final class NativeState {
        public final boolean topTextEnabled;
        public final boolean flowEnabled;
        public final boolean numberRowEnabled;
        public final boolean arrowsRowEnabled;
        public final boolean allAccentsEnabled;
        public final boolean voiceEnabled;
        public final boolean stockWhisperEnabled;
        public final boolean hasBundledWhisperModel;

        public NativeState(
                boolean topTextEnabled,
                boolean flowEnabled,
                boolean numberRowEnabled,
                boolean arrowsRowEnabled,
                boolean allAccentsEnabled,
                boolean voiceEnabled,
                boolean stockWhisperEnabled,
                boolean hasBundledWhisperModel) {
            this.topTextEnabled = topTextEnabled;
            this.flowEnabled = flowEnabled;
            this.numberRowEnabled = numberRowEnabled;
            this.arrowsRowEnabled = arrowsRowEnabled;
            this.allAccentsEnabled = allAccentsEnabled;
            this.voiceEnabled = voiceEnabled;
            this.stockWhisperEnabled = stockWhisperEnabled;
            this.hasBundledWhisperModel = hasBundledWhisperModel;
        }
    }

    public static NativeState readNativeState(Context context) {
        boolean topText = readBool(context, "pref_should_always_show_top_text", false);
        boolean flow = readFlowEnabled(context);
        boolean numberRow = readBool(context, "pref_keyboard_show_number_row", false)
                || readBool(context, "pref_number_row_key", false)
                || readBool(context, "pref_show_number_row", false);
        boolean arrows = readBool(context, "pref_arrows_key", false);
        boolean allAccents = readBool(context, "pref_keyboard_show_all_accents", false);
        boolean voice = readBool(context, "pref_voice_enabled", true);
        boolean stockWhisper = readBool(context, "pref_whisper_voice_typing_enabled", false);
        boolean hasWhisperAsset = hasAsset(context, "ggml-small-q4_1.bin");
        return new NativeState(topText, flow, numberRow, arrows, allAccents, voice, stockWhisper, hasWhisperAsset);
    }

    public static List<String> forAppearance(Context context) {
        return detectAppearanceConflicts(
                readNativeState(context),
                ModSettings.watermarkHints(),
                ModSettings.rainbowTrail(),
                ModSettings.twoThumbMode());
    }

    static List<String> detectAppearanceConflicts(
            NativeState s,
            boolean watermarkHintsOn,
            boolean rainbowTrailOn,
            boolean twoThumbOn) {
        List<String> out = new ArrayList<>();
        if (watermarkHintsOn && !s.topTextEnabled) {
            out.add(I18n.tr(
                    "В настройках SwiftKey («Раскладка и клавиши») выключены «Доп. символы на клавишах» — водяные подсказки могут не отображаться.",
                    "Native SwiftKey “Secondary characters” is OFF (Layout & keys) — hint watermarks may not appear.",
                    "«Caracteres secundarios» está desactivado en SwiftKey — las pistas pueden no mostrarse."));
        }
        if (rainbowTrailOn && !s.flowEnabled) {
            out.add(I18n.tr(
                    "В настройках SwiftKey («Ввод → Ввод жестами») выключен Flow — радужный след свайпа не будет работать.",
                    "Native SwiftKey Flow (Typing → Gesture input) is OFF — rainbow swipe trail will not work.",
                    "Flow está desactivado en SwiftKey — el rastro arcoíris no funcionará."));
        }
        if (rainbowTrailOn && twoThumbOn) {
            out.add(I18n.tr(
                    "Включён режим «Ввод двумя пальцами» — он перехватывает свайпы вместо штатного радужного следа Flow.",
                    "Two-finger input mode is ON — it handles swipes instead of the native Flow rainbow trail.",
                    "El modo de dos pulgares está activo — reemplaza el rastro arcoíris nativo de Flow."));
        }
        return out;
    }

    public static List<String> forLayoutStudio(Context context, int rowCount, boolean hasBuiltInArrows) {
        return detectLayoutStudioConflicts(readNativeState(context), rowCount, hasBuiltInArrows);
    }

    public static List<String> detectLayoutStudioConflicts(NativeState s, int rowCount, boolean hasBuiltInArrows) {
        List<String> out = new ArrayList<>();
        if (hasBuiltInArrows && s.arrowsRowEnabled) {
            out.add(I18n.tr(
                    "В настройках SwiftKey («Раскладка и клавиши») включены «Клавиши со стрелками» — добавится лишний ряд стрелок внизу.",
                    "Native SwiftKey “Arrow keys” is ON — an extra arrow row will be added at the bottom.",
                    "«Teclas de flecha» está activada en SwiftKey — se añadirá una fila extra abajo."));
        }
        return out;
    }

    public static List<String> forGigaAmVoice(Context context) {
        String engine = GigaAmVoiceConfig.getEngine(context);
        return detectGigaAmConflicts(readNativeState(context), engine);
    }

    static List<String> detectGigaAmConflicts(NativeState s, String engine) {
        List<String> out = new ArrayList<>();
        if (!s.voiceEnabled) {
            out.add(I18n.tr(
                    "В настройках SwiftKey («Расширенный ввод») выключен «Голосовой ввод» — кнопка микрофона скрыта с клавиатуры.",
                    "Native SwiftKey “Voice typing” (Rich input) is OFF — the microphone button is hidden.",
                    "«Dictado por voz» está desactivado en SwiftKey — el botón del micrófono está oculto."));
        }
        if (GigaAmVoiceConfig.ENGINE_SYSTEM.equals(engine) && s.stockWhisperEnabled && !s.hasBundledWhisperModel) {
            out.add(I18n.tr(
                    "В «Расширенном вводе» SwiftKey включён «Голосовой ввод ИИ», но модель Whisper вырезана патчем. Выключите этот тумблер для системного Google-ввода или выберите GigaAM.",
                    "Native SwiftKey “AI voice typing” is ON, but the Whisper model was stripped by the patch. Turn it off for system Google voice or select GigaAM.",
                    "«Dictado por voz IA» está activo en SwiftKey, pero el modelo Whisper fue eliminado. Desactívalo o elige GigaAM."));
        }
        return out;
    }

    private static boolean readFlowEnabled(Context context) {
        if (context == null) return true;
        try {
            Context app = context.getApplicationContext();
            SharedPreferences p = PreferenceManager.getDefaultSharedPreferences(app);
            if (p != null && p.contains("pref_flow_switch_key")) {
                return p.getBoolean("pref_flow_switch_key", true);
            }
            if (p != null && p.contains("pref_flow_gestures_key")) {
                String val = p.getString("pref_flow_gestures_key", "flow");
                return val == null || val.toLowerCase().contains("flow");
            }
            if (Build.VERSION.SDK_INT >= 24) {
                Context de = app.createDeviceProtectedStorageContext();
                SharedPreferences d = PreferenceManager.getDefaultSharedPreferences(de);
                if (d != null && d.contains("pref_flow_switch_key")) {
                    return d.getBoolean("pref_flow_switch_key", true);
                }
                if (d != null && d.contains("pref_flow_gestures_key")) {
                    String val = d.getString("pref_flow_gestures_key", "flow");
                    return val == null || val.toLowerCase().contains("flow");
                }
            }
        } catch (Throwable ignored) {}
        return true;
    }

    private static boolean readBool(Context context, String key, boolean defVal) {
        if (context == null) return defVal;
        try {
            Context app = context.getApplicationContext();
            SharedPreferences p = PreferenceManager.getDefaultSharedPreferences(app);
            if (p != null && p.contains(key)) return p.getBoolean(key, defVal);
            if (Build.VERSION.SDK_INT >= 24) {
                Context de = app.createDeviceProtectedStorageContext();
                SharedPreferences d = PreferenceManager.getDefaultSharedPreferences(de);
                if (d != null && d.contains(key)) return d.getBoolean(key, defVal);
            }
        } catch (Throwable ignored) {}
        return defVal;
    }

    private static boolean hasAsset(Context context, String assetName) {
        if (context == null) return false;
        try (InputStream in = context.getAssets().open(assetName)) {
            return in != null;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
