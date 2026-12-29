package app.morphe.extension.swiftkey.mods.layout;

import android.app.Dialog;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.ModUiIcons;
import app.morphe.extension.swiftkey.mods.editor.TextEditOverlay;
import app.morphe.extension.swiftkey.mods.gestures.GestureZone;
import app.morphe.extension.swiftkey.mods.gestures.GestureZonesManager;

import hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceConfig;
import hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceHook;
import hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceOverlay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Catalog and runtime executor for assigning native SwiftKey actions and custom
 * mod actions (language switch, clipboard, editing, voice, tools) to any key
 * in Layout Studio.
 */
public final class CustomKeyActions {
    private static final String TAG = "SwiftKeyKeyActions";

    public static final int CODE_NONE = 0;
    public static final int CODE_LANG_SWITCH = -3; // SwiftKey native LANGUAGE_NEXT
    public static final int CODE_COPY = -9001;
    public static final int CODE_PASTE = -9002;
    public static final int CODE_CUT = -9003;
    public static final int CODE_SELECT_ALL = -9004;
    public static final int CODE_UNDO = -9005;
    public static final int CODE_REDO = -9006;
    public static final int CODE_CURSOR_START = -9007;
    public static final int CODE_CURSOR_END = -9008;
    public static final int CODE_DELETE_WORD = -9009;
    public static final int CODE_VOICE = -9010;
    public static final int CODE_CLIPBOARD = -9011;
    public static final int CODE_TEXT_EDITOR = -9012;
    public static final int CODE_HIDE_KEYBOARD = -9013;

    public static final String TOKEN_LANG_SWITCH = "mod:lang";
    public static final String TOKEN_COPY = "mod:copy";
    public static final String TOKEN_PASTE = "mod:paste";
    public static final String TOKEN_CUT = "mod:cut";
    public static final String TOKEN_SELECT_ALL = "mod:select_all";
    public static final String TOKEN_UNDO = "mod:undo";
    public static final String TOKEN_REDO = "mod:redo";
    public static final String TOKEN_HOME = "mod:home";
    public static final String TOKEN_END = "mod:end";
    public static final String TOKEN_DEL_WORD = "mod:del_word";
    public static final String TOKEN_VOICE = "mod:voice";
    public static final String TOKEN_CLIPBOARD = "mod:clipboard";
    public static final String TOKEN_EDITOR = "mod:editor";
    public static final String TOKEN_HIDE = "mod:hide";

    public static final int CAT_TEXT = 0;
    public static final int CAT_LANG_NAV = 1;
    public static final int CAT_EDIT = 2;
    public static final int CAT_TOOLS = 3;
    public static final int CAT_NATIVE = 4;

    public static final class ActionSpec {
        public final String id;
        public final int category;
        public final String titleRu;
        public final String titleEn;
        public final String titleEs;
        public final String prefix16Hex;
        public final String actionToken;
        public final String defaultLabelRu;
        public final String defaultLabelEn;
        public final String defaultHint;
        public final double defaultWidth;

        ActionSpec(String id, int category, String titleRu, String titleEn, String titleEs,
                   String prefix16Hex, String actionToken,
                   String defaultLabelRu, String defaultLabelEn, String defaultHint,
                   double defaultWidth) {
            this.id = id;
            this.category = category;
            this.titleRu = titleRu;
            this.titleEn = titleEn;
            this.titleEs = titleEs;
            this.prefix16Hex = prefix16Hex;
            this.actionToken = actionToken;
            this.defaultLabelRu = defaultLabelRu;
            this.defaultLabelEn = defaultLabelEn;
            this.defaultHint = defaultHint;
            this.defaultWidth = defaultWidth;
        }

        public String title() {
            return I18n.tr(titleRu, titleEn, titleEs);
        }

        public String categoryLabel() {
            switch (category) {
                case CAT_TEXT: return I18n.tr("Текст", "Text", "Texto");
                case CAT_LANG_NAV: return I18n.tr("Язык / навигация", "Lang / nav", "Idioma / nav");
                case CAT_EDIT: return I18n.tr("Правка (мод)", "Edit (mod)", "Edición (mod)");
                case CAT_TOOLS: return I18n.tr("Мод", "Mod", "Mod");
                case CAT_NATIVE:
                default: return "SwiftKey";
            }
        }
    }

    private static final String P_TEXT = "00000000000000000000000000000000";
    private static final String P_LANG = "00090000000000000000000000000000";
    private static final String P_ARROW_L = "000a0000000000000001000000000000";
    private static final String P_ARROW_R = "000a0000000000000003000000000000";
    private static final String P_ARROW_U = "000a0000000000000002000000000000";
    private static final String P_ARROW_D = "000a0000000000000004000000000000";
    private static final String P_TAB = "00190008000000010000000000000000";
    private static final String P_EMOJI = "00080000000000000000000000000000";
    private static final String P_SETTINGS = "00370000000000000000000000000000";
    private static final String P_DELETE = "00060000000000000000000000000000";
    private static final String P_ENTER = "00070000000000000000000000000000";
    private static final String P_SHIFT = "00140000000000000000000000000000";
    private static final String P_123 = "000c0000000300000000000000000000";
    private static final String P_COMMA = "000d0000000000000000000000000000";
    private static final String P_PERIOD = "00040000000000000000000000000000";

    private static final List<ActionSpec> SPECS;
    static {
        List<ActionSpec> s = new ArrayList<>();
        // Text
        s.add(new ActionSpec("text", CAT_TEXT,
                "Обычный символ / текст", "Plain character / text", "Carácter / texto",
                P_TEXT, "", "?", "?", null, 9.09));
        // Language & navigation
        s.add(new ActionSpec(TOKEN_LANG_SWITCH, CAT_LANG_NAV,
                "Смена языка (En / Ru)", "Switch language (En / Ru)", "Cambiar idioma (En / Ru)",
                P_LANG, TOKEN_LANG_SWITCH, "En", "Ru", null, 9.09));
        s.add(new ActionSpec("ime_globe", CAT_LANG_NAV,
                "Глобус (смена клавиатуры)", "Globe (switch keyboard)", "Globo (cambiar teclado)",
                P_LANG, "", "icon_LayoutSwitchingKey", "icon_LayoutSwitchingKey", null, 9.09));
        s.add(new ActionSpec("arrow_left", CAT_LANG_NAV,
                "Стрелка влево (‹)", "Left arrow (‹)", "Flecha izquierda (‹)",
                P_ARROW_L, "", "icon_leftArrow", "icon_leftArrow", null, 9.09));
        s.add(new ActionSpec("arrow_right", CAT_LANG_NAV,
                "Стрелка вправо (›)", "Right arrow (›)", "Flecha derecha (›)",
                P_ARROW_R, "", "icon_rightArrow", "icon_rightArrow", null, 9.09));
        s.add(new ActionSpec("arrow_up", CAT_LANG_NAV,
                "Стрелка вверх (↑)", "Up arrow (↑)", "Flecha arriba (↑)",
                P_ARROW_U, "", "icon_upArrow", "icon_upArrow", null, 9.09));
        s.add(new ActionSpec("arrow_down", CAT_LANG_NAV,
                "Стрелка вниз (↓)", "Down arrow (↓)", "Flecha abajo (↓)",
                P_ARROW_D, "", "icon_downArrow", "icon_downArrow", null, 9.09));
        s.add(new ActionSpec("tab", CAT_LANG_NAV,
                "Tab (⇥)", "Tab (⇥)", "Tabulador (⇥)",
                P_TAB, "", "icon_TabKey", "icon_TabKey", null, 9.09));
        // Mod editing actions
        s.add(new ActionSpec(TOKEN_COPY, CAT_EDIT,
                "Копировать", "Copy", "Copiar",
                P_LANG, TOKEN_COPY, "Коп", "Copy", null, 9.09));
        s.add(new ActionSpec(TOKEN_PASTE, CAT_EDIT,
                "Вставить", "Paste", "Pegar",
                P_LANG, TOKEN_PASTE, "Вст", "Paste", null, 9.09));
        s.add(new ActionSpec(TOKEN_CUT, CAT_EDIT,
                "Вырезать", "Cut", "Cortar",
                P_LANG, TOKEN_CUT, "Выр", "Cut", null, 9.09));
        s.add(new ActionSpec(TOKEN_SELECT_ALL, CAT_EDIT,
                "Выделить всё", "Select all", "Seleccionar todo",
                P_LANG, TOKEN_SELECT_ALL, "Всё", "All", null, 9.09));
        s.add(new ActionSpec(TOKEN_UNDO, CAT_EDIT,
                "Отменить (Undo)", "Undo", "Deshacer",
                P_LANG, TOKEN_UNDO, "↶", "↶", null, 9.09));
        s.add(new ActionSpec(TOKEN_REDO, CAT_EDIT,
                "Повторить (Redo)", "Redo", "Rehacer",
                P_LANG, TOKEN_REDO, "↷", "↷", null, 9.09));
        s.add(new ActionSpec(TOKEN_HOME, CAT_EDIT,
                "Курсор в начало (Home)", "Cursor to start (Home)", "Cursor al inicio",
                P_LANG, TOKEN_HOME, "⇤", "⇤", null, 9.09));
        s.add(new ActionSpec(TOKEN_END, CAT_EDIT,
                "Курсор в конец (End)", "Cursor to end (End)", "Cursor al final",
                P_LANG, TOKEN_END, "⇥", "⇥", null, 9.09));
        s.add(new ActionSpec(TOKEN_DEL_WORD, CAT_EDIT,
                "Удалить слово (⌫w)", "Delete word (⌫w)", "Borrar palabra (⌫w)",
                P_LANG, TOKEN_DEL_WORD, "⌫w", "⌫w", null, 9.09));
        // Mod panels & tools
        s.add(new ActionSpec(TOKEN_VOICE, CAT_TOOLS,
                "Голосовой ввод", "Voice input", "Entrada de voz",
                P_LANG, TOKEN_VOICE, "🎤", "🎤", null, 9.09));
        s.add(new ActionSpec(TOKEN_CLIPBOARD, CAT_TOOLS,
                "Буфер обмена", "Clipboard", "Portapapeles",
                P_LANG, TOKEN_CLIPBOARD, "Буф", "Clip", null, 9.09));
        s.add(new ActionSpec(TOKEN_EDITOR, CAT_TOOLS,
                "Панель редактирования", "Text editing panel", "Panel de edición",
                P_LANG, TOKEN_EDITOR, "Ред", "Edit", null, 9.09));
        s.add(new ActionSpec(TOKEN_HIDE, CAT_TOOLS,
                "Скрыть клавиатуру", "Hide keyboard", "Ocultar teclado",
                P_LANG, TOKEN_HIDE, "⌄", "⌄", null, 9.09));
        // Native SwiftKey system keys
        s.add(new ActionSpec("emoji", CAT_NATIVE,
                "Эмодзи (☺)", "Emoji (☺)", "Emojis (☺)",
                P_EMOJI, "", "icon_smiley", "icon_smiley", null, 9.09));
        s.add(new ActionSpec("settings", CAT_NATIVE,
                "Настройки (⚙)", "Settings (⚙)", "Ajustes (⚙)",
                P_SETTINGS, "settings", "icon_SettingsKey", "icon_SettingsKey", null, 9.09));
        s.add(new ActionSpec("delete", CAT_NATIVE,
                "Удалить (⌫)", "Backspace (⌫)", "Retroceso (⌫)",
                P_DELETE, "", "icon_DeleteKey", "icon_DeleteKey", null, 13.0));
        s.add(new ActionSpec("enter", CAT_NATIVE,
                "Enter / Ввод (↵)", "Enter (↵)", "Intro (↵)",
                P_ENTER, "", "icon_IMEGoKey", "icon_IMEGoKey", "icon_IMEGoKeyTop", 13.0));
        s.add(new ActionSpec("shift", CAT_NATIVE,
                "Shift (⇧)", "Shift (⇧)", "Mayús (⇧)",
                P_SHIFT, "", "icon_ShiftKey", "icon_ShiftKey", null, 13.0));
        s.add(new ActionSpec("symbols_123", CAT_NATIVE,
                "Цифры и символы (123)", "Numbers & symbols (123)", "Números y símbolos (123)",
                P_123, "", "123", "123", null, 13.0));
        s.add(new ActionSpec("comma_mic", CAT_NATIVE,
                "Запятая / микрофон (,)", "Comma / mic (,)", "Coma / micrófono (,)",
                P_COMMA, "", ",", ",", "icon_CommaKey", 9.09));
        s.add(new ActionSpec("period_q", CAT_NATIVE,
                "Точка / знаки (.)", "Period / punctuation (.)", "Punto / signos (.)",
                P_PERIOD, "", ".", ".", "? !", 9.09));
        SPECS = Collections.unmodifiableList(s);
    }

    private CustomKeyActions() {}

    public static List<ActionSpec> allSpecs() {
        return SPECS;
    }

    public static boolean isModAction(SwiftKeyLayoutCodec.Key key) {
        return key != null && key.action != null && key.action.startsWith("mod:");
    }

    /**
     * Resolves a key's custom or Kirhe language-switch action code during SwiftKey's
     * keyType 0x09 (LayoutSwitchingKey) build step.
     *
     * @return {@code 0} to keep SwiftKey's stock globe behavior, {@code -3} for language switch,
     *         or {@code -9001..-9013} for mod actions.
     */
    public static int resolveActionCode(String label, List<?> cycleChars) {
        if (cycleChars != null && !cycleChars.isEmpty()) {
            Object first = cycleChars.get(0);
            if (first != null) {
                String token = first.toString().trim();
                int mapped = tokenToCode(token);
                if (mapped != CODE_NONE) {
                    return mapped;
                }
            }
        }
        if ("En".equals(label) || "Ru".equals(label)) {
            return CODE_LANG_SWITCH;
        }
        return CODE_NONE;
    }

    public static int tokenToCode(String token) {
        if (token == null || token.isEmpty()) return CODE_NONE;
        switch (token.toLowerCase(Locale.ROOT)) {
            case TOKEN_LANG_SWITCH: return CODE_LANG_SWITCH;
            case TOKEN_COPY: return CODE_COPY;
            case TOKEN_PASTE: return CODE_PASTE;
            case TOKEN_CUT: return CODE_CUT;
            case TOKEN_SELECT_ALL: return CODE_SELECT_ALL;
            case TOKEN_UNDO: return CODE_UNDO;
            case TOKEN_REDO: return CODE_REDO;
            case TOKEN_HOME: return CODE_CURSOR_START;
            case TOKEN_END: return CODE_CURSOR_END;
            case TOKEN_DEL_WORD: return CODE_DELETE_WORD;
            case TOKEN_VOICE: return CODE_VOICE;
            case TOKEN_CLIPBOARD: return CODE_CLIPBOARD;
            case TOKEN_EDITOR: return CODE_TEXT_EDITOR;
            case TOKEN_HIDE: return CODE_HIDE_KEYBOARD;
            default: return CODE_NONE;
        }
    }

    public static boolean isCustomActionCode(int code) {
        return code <= -9001 && code >= -9099;
    }

    /** Executes a custom mod key action; returns true if consumed. */
    public static boolean execute(int code) {
        if (!isCustomActionCode(code)) {
            return false;
        }
        InputMethodService ims = GigaAmVoiceHook.getActiveInputMethodService();
        if (ims == null) {
            Log.w(TAG, "No active InputMethodService for action code=" + code);
            return true;
        }
        try {
            switch (code) {
                case CODE_COPY:
                    TextEditOverlay.performCopy(ims);
                    break;
                case CODE_PASTE:
                    TextEditOverlay.performPaste(ims);
                    break;
                case CODE_CUT:
                    TextEditOverlay.performCut(ims);
                    break;
                case CODE_SELECT_ALL:
                    TextEditOverlay.performSelectAll(ims);
                    break;
                case CODE_UNDO:
                    TextEditOverlay.performUndo(ims);
                    break;
                case CODE_REDO:
                    TextEditOverlay.performRedo(ims);
                    break;
                case CODE_CURSOR_START:
                    GestureZonesManager.executeAction(ims, GestureZone.ACTION_CURSOR_START);
                    break;
                case CODE_CURSOR_END:
                    GestureZonesManager.executeAction(ims, GestureZone.ACTION_CURSOR_END);
                    break;
                case CODE_DELETE_WORD:
                    GestureZonesManager.executeAction(ims, GestureZone.ACTION_DELETE_WORD);
                    break;
                case CODE_VOICE:
                    triggerVoice(ims);
                    break;
                case CODE_CLIPBOARD:
                    TextEditOverlay.openClipboard(ims);
                    break;
                case CODE_TEXT_EDITOR:
                    TextEditOverlay.show(ims);
                    break;
                case CODE_HIDE_KEYBOARD:
                    ims.requestHideSelf(0);
                    break;
                default:
                    Log.w(TAG, "Unhandled custom action code=" + code);
                    break;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Custom key action failed (code=" + code + ")", t);
        }
        return true;
    }

    private static void triggerVoice(InputMethodService ims) {
        try {
            if (GigaAmVoiceConfig.isCustomEngineSelected(ims)
                    && GigaAmVoiceConfig.isVoiceOverlayEnabled(ims)
                    && !GigaAmVoiceOverlay.isVisible()) {
                if (GigaAmVoiceOverlay.start(ims)) {
                    return;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "GigaAmVoiceOverlay trigger failed, falling back to toolbar button", t);
        }
        try {
            Dialog dlg = ims.getWindow();
            View decor = (dlg != null && dlg.getWindow() != null) ? dlg.getWindow().getDecorView() : null;
            View voiceBtn = findVoiceToolbarButton(decor);
            if (voiceBtn != null && !voiceBtn.performClick()) {
                voiceBtn.callOnClick();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Toolbar voice trigger failed", t);
        }
    }

    private static View findVoiceToolbarButton(View root) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        if (hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceHook.isVoiceMicDescription(root.getContentDescription())) {
            View clickable = root;
            while (clickable != null && !clickable.isClickable() && clickable.getParent() instanceof View) {
                clickable = (View) clickable.getParent();
            }
            if (clickable != null && clickable.isClickable()) {
                return clickable;
            }
            return root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findVoiceToolbarButton(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    public static void applyAction(SwiftKeyLayoutCodec.Key key, ActionSpec spec, boolean isRussian) {
        if (key == null || spec == null) return;
        key.prefix = decodePrefix34(spec.prefix16Hex);
        key.mid = new byte[2];
        key.flag1 = 1;
        key.tail = new byte[32];
        key.action = spec.actionToken != null ? spec.actionToken : "";
        key.altLabel = "";

        if ("text".equals(spec.id)) {
            if (key.label == null || key.label.isEmpty() || key.label.startsWith("icon_")
                    || isKnownActionDefaultLabel(key.label)) {
                key.label = "?";
            }
            key.hint = null;
            return;
        }

        key.label = isRussian ? spec.defaultLabelRu : spec.defaultLabelEn;
        key.hint = spec.defaultHint;
        if ("period_q".equals(spec.id)) {
            if (key.longPress == null || key.longPress.isEmpty()) {
                key.longPress = "? !";
            }
        } else {
            key.longPress = "";
        }
    }

    private static boolean isKnownActionDefaultLabel(String label) {
        for (ActionSpec s : SPECS) {
            if ("text".equals(s.id)) continue;
            if (label.equals(s.defaultLabelRu) || label.equals(s.defaultLabelEn)) {
                return true;
            }
        }
        return false;
    }

    public static ActionSpec findById(String id) {
        if (id == null) return null;
        for (ActionSpec s : SPECS) {
            if (id.equals(s.id)) return s;
        }
        return null;
    }

    public static ActionSpec detectSpec(SwiftKeyLayoutCodec.Key key) {
        if (key == null) return null;
        String act = key.action != null ? key.action.trim().toLowerCase(Locale.ROOT) : "";
        if (act.startsWith("mod:")) {
            ActionSpec match = findById(act);
            if (match != null) return match;
        }
        int kt = key.keyType();
        String lbl = key.label != null ? key.label : "";
        if (kt == 0x00090000) {
            if ("En".equals(lbl) || "Ru".equals(lbl)) return findById(TOKEN_LANG_SWITCH);
            return findById("ime_globe");
        }
        if (kt == 0x000a0000) {
            if ("icon_leftArrow".equals(lbl)) return findById("arrow_left");
            if ("icon_rightArrow".equals(lbl)) return findById("arrow_right");
            if ("icon_upArrow".equals(lbl)) return findById("arrow_up");
            if ("icon_downArrow".equals(lbl)) return findById("arrow_down");
            if (key.prefix.length >= 10) {
                int dir = key.prefix[9] & 0xff;
                if (dir == 1) return findById("arrow_left");
                if (dir == 2) return findById("arrow_up");
                if (dir == 3) return findById("arrow_right");
                if (dir == 4) return findById("arrow_down");
            }
        }
        if (kt == 0x00190008 || "icon_TabKey".equals(lbl)) return findById("tab");
        if (kt == 0x00080000 || "icon_smiley".equals(lbl)) return findById("emoji");
        if (kt == 0x00370000 || "icon_SettingsKey".equals(lbl)) return findById("settings");
        if (kt == 0x00060000 || "icon_DeleteKey".equals(lbl)) return findById("delete");
        if (kt == 0x00070000 || "icon_IMEGoKey".equals(lbl)) return findById("enter");
        if (kt == 0x00140000 || "icon_ShiftKey".equals(lbl)) return findById("shift");
        if (kt == 0x000c0000) return findById("symbols_123");
        if (kt == 0x000d0000) return findById("comma_mic");
        if (kt == 0x00040000) return findById("period_q");
        if (kt == 0) return findById("text");
        return null;
    }

    public static String describeKey(SwiftKeyLayoutCodec.Key key) {
        if (key == null) return "";
        if (key.isSpacebar()) return I18n.tr("Пробел (SwiftKey)", "Spacebar (SwiftKey)", "Espacio (SwiftKey)");
        ActionSpec spec = detectSpec(key);
        if (spec != null) {
            return spec.title();
        }
        return I18n.tr("Особый тип 0x" + Integer.toHexString(key.keyType()),
                "Special type 0x" + Integer.toHexString(key.keyType()),
                "Tipo especial 0x" + Integer.toHexString(key.keyType()));
    }

    public static ModUiIcons.Icon iconForKey(SwiftKeyLayoutCodec.Key key) {
        if (key == null) return ModUiIcons.Icon.TEXT;
        if (key.isSpacebar()) return ModUiIcons.Icon.KEYBOARD;
        return iconForSpec(detectSpec(key));
    }

    public static ModUiIcons.Icon iconForSpec(ActionSpec spec) {
        if (spec == null) return ModUiIcons.Icon.TEXT;
        switch (spec.id) {
            case TOKEN_LANG_SWITCH: return ModUiIcons.Icon.GLOBE;
            case "ime_globe": return ModUiIcons.Icon.GLOBE;
            case "arrow_left": return ModUiIcons.Icon.ARROW_LEFT;
            case "arrow_right": return ModUiIcons.Icon.ARROW_RIGHT;
            case "arrow_up": return ModUiIcons.Icon.ARROW_UP;
            case "arrow_down": return ModUiIcons.Icon.ARROW_DOWN;
            case "tab": return ModUiIcons.Icon.TAB;
            case TOKEN_COPY: return ModUiIcons.Icon.COPY;
            case TOKEN_PASTE: return ModUiIcons.Icon.PASTE;
            case TOKEN_CUT: return ModUiIcons.Icon.CUT;
            case TOKEN_SELECT_ALL: return ModUiIcons.Icon.SELECT_ALL;
            case TOKEN_UNDO: return ModUiIcons.Icon.UNDO;
            case TOKEN_REDO: return ModUiIcons.Icon.REDO;
            case TOKEN_HOME: return ModUiIcons.Icon.HOME;
            case TOKEN_END: return ModUiIcons.Icon.END;
            case TOKEN_DEL_WORD: return ModUiIcons.Icon.DELETE;
            case TOKEN_VOICE: return ModUiIcons.Icon.MIC;
            case TOKEN_CLIPBOARD: return ModUiIcons.Icon.PASTE;
            case TOKEN_EDITOR: return ModUiIcons.Icon.EDIT;
            case TOKEN_HIDE: return ModUiIcons.Icon.HIDE_KEYBOARD;
            case "emoji": return ModUiIcons.Icon.EMOJI;
            case "settings": return ModUiIcons.Icon.SETTINGS;
            case "delete": return ModUiIcons.Icon.DELETE;
            case "enter": return ModUiIcons.Icon.ENTER;
            case "shift": return ModUiIcons.Icon.SHIFT;
            case "symbols_123": return ModUiIcons.Icon.NUMBERS;
            case "comma_mic": return ModUiIcons.Icon.MIC;
            case "period_q": return ModUiIcons.Icon.TEXT;
            case "text":
            default:
                return ModUiIcons.Icon.TEXT;
        }
    }

    private static byte[] decodePrefix34(String hex16) {
        byte[] out = new byte[34];
        if (hex16 == null) return out;
        int len = Math.min(hex16.length() / 2, 34);
        for (int i = 0; i < len; i++) {
            int hi = Character.digit(hex16.charAt(i * 2), 16);
            int lo = Character.digit(hex16.charAt(i * 2 + 1), 16);
            if (hi >= 0 && lo >= 0) {
                out[i] = (byte) ((hi << 4) | lo);
            }
        }
        return out;
    }
}
