package app.morphe.extension.swiftkey.mods.gestures;

import app.morphe.extension.swiftkey.I18n;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Data model for a single normalized rectangular gesture zone overlaid on the keyboard area.
 */
public final class GestureZone {
    public static final String ACTION_NONE = "NONE";
    public static final String ACTION_SELECT_ALL = "SELECT_ALL";
    public static final String ACTION_COPY = "COPY";
    public static final String ACTION_PASTE = "PASTE";
    public static final String ACTION_CUT = "CUT";
    public static final String ACTION_UNDO = "UNDO";
    public static final String ACTION_REDO = "REDO";
    public static final String ACTION_DELETE_WORD = "DELETE_WORD";
    public static final String ACTION_CURSOR_START = "CURSOR_START";
    public static final String ACTION_CURSOR_END = "CURSOR_END";
    public static final String ACTION_HIDE_KEYBOARD = "HIDE_KEYBOARD";

    public static final String[] ALL_ACTIONS = {
            ACTION_NONE,
            ACTION_SELECT_ALL,
            ACTION_COPY,
            ACTION_PASTE,
            ACTION_CUT,
            ACTION_UNDO,
            ACTION_REDO,
            ACTION_DELETE_WORD,
            ACTION_CURSOR_START,
            ACTION_CURSOR_END,
            ACTION_HIDE_KEYBOARD
    };

    public static final float MIN_SIZE = 0.08f;

    public int id;
    public String name;
    public boolean enabled;
    public float left;
    public float top;
    public float right;
    public float bottom;
    public String holdAction;
    public String swipeUpAction;
    public String swipeDownAction;

    public GestureZone(
            int id,
            String name,
            boolean enabled,
            float left,
            float top,
            float right,
            float bottom,
            String holdAction,
            String swipeUpAction,
            String swipeDownAction
    ) {
        this.id = id;
        this.name = name != null ? name : ("Zone " + id);
        this.enabled = enabled;
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
        this.holdAction = normalizeAction(holdAction);
        this.swipeUpAction = normalizeAction(swipeUpAction);
        this.swipeDownAction = normalizeAction(swipeDownAction);
        clampBounds();
    }

    public GestureZone copy() {
        return new GestureZone(
                id, name, enabled,
                left, top, right, bottom,
                holdAction, swipeUpAction, swipeDownAction
        );
    }

    public void clampBounds() {
        left = clamp01(left);
        top = clamp01(top);
        right = clamp01(right);
        bottom = clamp01(bottom);
        if (right < left) {
            float t = left;
            left = right;
            right = t;
        }
        if (bottom < top) {
            float t = top;
            top = bottom;
            bottom = t;
        }
        if (right - left < MIN_SIZE) {
            if (left + MIN_SIZE <= 1f) {
                right = left + MIN_SIZE;
            } else {
                left = Math.max(0f, 1f - MIN_SIZE);
                right = 1f;
            }
        }
        if (bottom - top < MIN_SIZE) {
            if (top + MIN_SIZE <= 1f) {
                bottom = top + MIN_SIZE;
            } else {
                top = Math.max(0f, 1f - MIN_SIZE);
                bottom = 1f;
            }
        }
    }

    public boolean contains(float nx, float ny) {
        return nx >= left && nx <= right && ny >= top && ny <= bottom;
    }

    public boolean hasAnyAction() {
        return !ACTION_NONE.equals(holdAction)
                || !ACTION_NONE.equals(swipeUpAction)
                || !ACTION_NONE.equals(swipeDownAction);
    }

    private static float clamp01(float v) {
        if (Float.isNaN(v)) return 0f;
        return Math.max(0f, Math.min(1f, v));
    }

    public static String normalizeAction(String action) {
        if (action == null) return ACTION_NONE;
        for (String a : ALL_ACTIONS) {
            if (a.equals(action)) return a;
        }
        return ACTION_NONE;
    }

    public static String localizedActionName(String action) {
        String norm = normalizeAction(action);
        switch (norm) {
            case ACTION_SELECT_ALL:
                return I18n.tr("Выделить всё", "Select all", "Seleccionar todo");
            case ACTION_COPY:
                return I18n.tr("Копировать", "Copy", "Copiar");
            case ACTION_PASTE:
                return I18n.tr("Вставить", "Paste", "Pegar");
            case ACTION_CUT:
                return I18n.tr("Вырезать", "Cut", "Cortar");
            case ACTION_UNDO:
                return I18n.tr("Отменить", "Undo", "Deshacer");
            case ACTION_REDO:
                return I18n.tr("Повторить", "Redo", "Rehacer");
            case ACTION_DELETE_WORD:
                return I18n.tr("Удалить слово", "Delete word", "Borrar palabra");
            case ACTION_CURSOR_START:
                return I18n.tr("Курсор в начало", "Cursor to start", "Cursor al inicio");
            case ACTION_CURSOR_END:
                return I18n.tr("Курсор в конец", "Cursor to end", "Cursor al final");
            case ACTION_HIDE_KEYBOARD:
                return I18n.tr("Скрыть клавиатуру", "Hide keyboard", "Ocultar teclado");
            case ACTION_NONE:
            default:
                return I18n.tr("Нет действия", "None", "Ninguna");
        }
    }

    public static String toJsonArray(List<GestureZone> zones) {
        JSONArray arr = new JSONArray();
        if (zones != null) {
            for (GestureZone z : zones) {
                if (z == null) continue;
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", z.id);
                    obj.put("name", z.name);
                    obj.put("enabled", z.enabled);
                    obj.put("left", z.left);
                    obj.put("top", z.top);
                    obj.put("right", z.right);
                    obj.put("bottom", z.bottom);
                    obj.put("holdAction", normalizeAction(z.holdAction));
                    obj.put("swipeUpAction", normalizeAction(z.swipeUpAction));
                    obj.put("swipeDownAction", normalizeAction(z.swipeDownAction));
                    arr.put(obj);
                } catch (Throwable ignored) {
                }
            }
        }
        return arr.toString();
    }

    public static List<GestureZone> fromJsonArray(String json) {
        List<GestureZone> result = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return result;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                int id = obj.optInt("id", i + 1);
                String name = obj.optString("name", "Zone " + id);
                boolean enabled = obj.optBoolean("enabled", true);
                float left = (float) obj.optDouble("left", 0.0);
                float top = (float) obj.optDouble("top", 0.0);
                float right = (float) obj.optDouble("right", 0.25);
                float bottom = (float) obj.optDouble("bottom", 1.0);
                String hold = obj.optString("holdAction", ACTION_NONE);
                String swipeUp = obj.optString("swipeUpAction", ACTION_NONE);
                String swipeDown = obj.optString("swipeDownAction", ACTION_NONE);
                result.add(new GestureZone(id, name, enabled, left, top, right, bottom, hold, swipeUp, swipeDown));
            }
        } catch (Throwable ignored) {
        }
        return result;
    }
}
