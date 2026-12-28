package app.morphe.extension.chmate;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RectF;
import android.preference.PreferenceManager;
import android.view.MotionEvent;
import android.view.View;
import android.view.Gravity;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.WeakHashMap;

/** Displays the native sequence and offers only actions available in the current layout. */
public final class GestureGuide {
    private static final String LEGACY_KEY = "showGestureGuide";
    static final String INPUT_KEY = "showGestureGuideInput";
    static final String CANDIDATES_KEY = "showGestureGuideCandidates";
    static final String MIN_DIRECTIONS_KEY = "gestureGuideMinDirections";
    static final int DEFAULT_MIN_DIRECTIONS = 2;
    static final String INPUT_MIN_DIRECTIONS_KEY = "gestureGuideInputMinDirections";
    static final int DEFAULT_INPUT_MIN_DIRECTIONS = 1;
    private static final String LEGACY_HOLD_SECONDS_KEY = "gestureGuideHoldSeconds";
    static final String HOLD_MILLIS_KEY = "gestureGuideHoldMillis";
    static final int DEFAULT_HOLD_MILLIS = 1000;
    static final int MIN_HOLD_MILLIS = 100;
    static final int MAX_HOLD_MILLIS = 10000;
    static final int MAX_DIRECTIONS = 9;
    private static final String PRIORITY_PREFIX = "haiagaru.gesturePriority.";
    private static final String ALIAS_PREFIX = "haiagaru.multiGesture.";
    private static final Map<View, State> STATES = new WeakHashMap<>();
    private static final Map<View, Long> EDITING_TOUCH = new WeakHashMap<>();
    private static final int POST_EDITOR_TAG = 0x7e0b0026;

    static void markPostEditor(View root) {
        root.setTag(POST_EDITOR_TAG, Boolean.TRUE);
    }

    private static boolean isPostEditor(View view) {
        android.app.Activity activity = NativeToolTabs.activity(view.getContext());
        if (activity != null) {
            String name = activity.getClass().getName();
            if (name.equals("jp.syoboi.a2chMate.activity.ResEditActivity")
                    || name.startsWith("jp.syoboi.a2chMate.activity.ResEditActivity$")) return true;
        }
        // The same posting fragment may also be hosted inside another activity.
        for (View parent = view; parent != null; ) {
            if (Boolean.TRUE.equals(parent.getTag(POST_EDITOR_TAG))) return true;
            android.view.ViewParent next = parent.getParent();
            parent = next instanceof View ? (View) next : null;
        }
        return false;
    }

    /** Keep the entire pointer sequence with the editable child, including drag selection. */
    public static boolean editingTouch(View layout, MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            EDITING_TOUCH.remove(layout);
            int x = (int) event.getRawX(), y = (int) event.getRawY();
            View focused = layout.getRootView().findFocus();
            boolean selecting = focused instanceof android.widget.EditText
                    && !isPostEditor(focused) && ((android.widget.EditText) focused).hasSelection();
            if (selecting || (focused instanceof android.widget.EditText && editableAt(focused, x, y))
                    || editableAt(layout, x, y))
                EDITING_TOUCH.put(layout, event.getDownTime());
        }
        Long down = EDITING_TOUCH.get(layout);
        return down != null && down == event.getDownTime();
    }

    private static boolean editableAt(View view, int x, int y) {
        if (!view.isShown()) return false;
        android.graphics.Rect bounds = new android.graphics.Rect();
        if (!view.getGlobalVisibleRect(bounds)) return false;
        if (view instanceof android.widget.EditText && view.isEnabled()) {
            if (isPostEditor(view)) return false;
            android.widget.EditText edit = (android.widget.EditText) view;
            // Selection handles are drawn outside EditText's rectangle.
            if (edit.hasFocus() && edit.getSelectionStart() != edit.getSelectionEnd()) {
                int margin = Math.round(48 * view.getResources().getDisplayMetrics().density);
                bounds.inset(-margin, -margin);
            }
            return bounds.contains(x, y);
        }
        if (!bounds.contains(x, y)) return false;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--)
                if (editableAt(group.getChildAt(i), x, y)) return true;
        }
        return false;
    }
    private static final int MAX_CHOICES = 4;
    private static final long PIN_MS = 5000;
    private static final ThreadLocal<Integer> SELECTED_CODE = new ThreadLocal<>();
    private static Method formatter;
    private static Method lookup;
    private static final Map<Class<?>, List<Field>> REGISTRY_KEYS = new java.util.HashMap<>();

    private GestureGuide() {}

    static boolean enabled(SharedPreferences prefs, String key) {
        return prefs.getBoolean(key, prefs.getBoolean(LEGACY_KEY, false));
    }

    static int holdMillis(SharedPreferences prefs) {
        if (prefs.contains(HOLD_MILLIS_KEY))
            return Math.max(MIN_HOLD_MILLIS, Math.min(MAX_HOLD_MILLIS,
                    prefs.getInt(HOLD_MILLIS_KEY, DEFAULT_HOLD_MILLIS)));
        if (prefs.contains(LEGACY_HOLD_SECONDS_KEY))
            return Math.max(MIN_HOLD_MILLIS, Math.min(MAX_HOLD_MILLIS,
                    prefs.getInt(LEGACY_HOLD_SECONDS_KEY, 3) * 1000));
        return DEFAULT_HOLD_MILLIS;
    }

    static String holdSecondsText(SharedPreferences prefs) {
        return holdMillisText(holdMillis(prefs));
    }

    static String holdMillisText(int millis) {
        String value = java.math.BigDecimal.valueOf(millis, 3).stripTrailingZeros().toPlainString();
        return value.indexOf('.') >= 0 ? value : value + ".0";
    }

    // Bound to the native implementations by the version-specific gesture patch.
    private static String formatterType() { return ""; }
    private static String formatterName() { return ""; }
    private static String lookupName() { return ""; }
    private static String completionName() { return ""; }
    private static String registryFieldName() { return ""; }

    private static final class Choice {
        final int code;
        final String customKey;
        final String name;
        final String directions;

        Choice(int code, String customKey, String name, String directions) {
            this.code = code;
            this.customKey = customKey;
            this.name = name;
            this.directions = directions;
        }

        String priorityId() {
            return customKey != null ? customKey : "native:" + name;
        }
    }

    private static final class State {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF area = new RectF();
        List<Choice> choices = new ArrayList<>();
        int code;
        float tileWidth;
        String directions = "";
        boolean pinned;
        PopupWindow popup;
        int pressed = -1;
        PointF start, end;
    }

    public static void draw(View view, Canvas canvas, int code, Object registry) {
        SharedPreferences prefs = SettingsProfiles.prefs(view.getContext());
        boolean input = enabled(prefs, INPUT_KEY);
        boolean candidates = enabled(prefs, CANDIDATES_KEY);
        State state = STATES.get(view);
        if (state == null || state.pinned || (!input && !candidates)
                || code == 0 || view.getWidth() == 0) return;
        if (state.code != code) {
            state.code = code;
            state.directions = label(view, code);
            int min = directionThreshold(prefs, MIN_DIRECTIONS_KEY, DEFAULT_MIN_DIRECTIONS);
            state.choices = candidates && registry != null && state.directions.length() >= min
                    ? choices(view, registry, state.directions, false) : new ArrayList<>();
        }
        if (state.directions.isEmpty()) return;
        float density = view.getResources().getDisplayMetrics().density;
        float fontDensity = view.getResources().getDisplayMetrics().scaledDensity;
        float pad = 12 * density;
        float row = Math.max(58 * density, 36 * fontDensity);
        float width = Math.min(view.getWidth() - pad * 2, 480 * density);
        if (width <= pad * 2) return;
        float left = (view.getWidth() - width) / 2;
        float top = view.getHeight() * 0.53f;
        int count = candidates ? Math.min(MAX_CHOICES, state.choices.size()) : 0;
        state.tileWidth = count == 0 ? 0 : width / count;
        state.area.set(left, top, left + width, count == 0 ? top : top + row);
        if (count > 0) drawTiles(view, canvas, state);
        if (!input || state.directions.length() < directionThreshold(
                prefs, INPUT_MIN_DIRECTIONS_KEY, DEFAULT_INPUT_MIN_DIRECTIONS)) return;
        float arrowY = Math.min(view.getHeight() - pad, state.area.bottom + row);
        state.paint.setTextSize(23 * fontDensity);
        state.paint.setTextAlign(Paint.Align.CENTER);
        float center = view.getWidth() / 2f;
        float half = state.paint.measureText(state.directions) / 2 + pad;
        state.paint.setColor(0xee202020);
        canvas.drawRoundRect(center - half, arrowY - row, center + half, arrowY,
                pad, pad, state.paint);
        state.paint.setColor(0xffffffff);
        canvas.drawText(state.directions, center, arrowY - (row + state.paint.ascent() + state.paint.descent()) / 2, state.paint);
    }

    private static int directionThreshold(SharedPreferences prefs, String key, int fallback) {
        return Math.max(1, Math.min(MAX_DIRECTIONS, prefs.getInt(key, fallback)));
    }

    public static void drawPinned(View view, Canvas canvas) {
        State state = STATES.get(view);
        if (state != null && state.pinned && (state.popup == null || !state.popup.isShowing())
                && enabled(SettingsProfiles.prefs(view.getContext()), CANDIDATES_KEY)) {
            drawTiles(view, canvas, state);
        }
    }

    private static void drawTiles(View view, Canvas canvas, State state) {
        float density = view.getResources().getDisplayMetrics().density;
        float fontDensity = view.getResources().getDisplayMetrics().scaledDensity;
        float left = state.area.left, top = state.area.top, row = state.area.height();
        float radius = 8 * density;
        int count = Math.min(MAX_CHOICES, state.choices.size());
        for (int i = 0; i < count; i++) {
            Choice choice = state.choices.get(i);
            float x = left + i * state.tileWidth;
            float right = x + state.tileWidth - 4 * density;
            state.paint.setColor(i == state.pressed ? 0xf0254567 : 0xee252525);
            canvas.drawRoundRect(x, top, right, top + row, radius, radius, state.paint);
            state.paint.setColor(0xffffffff);
            state.paint.setStrokeWidth(density);
            state.paint.setStyle(Paint.Style.STROKE);
            canvas.drawRoundRect(x, top, right, top + row, radius, radius, state.paint);
            state.paint.setStyle(Paint.Style.FILL);
            state.paint.setTextAlign(Paint.Align.CENTER);
            state.paint.setTextSize(12 * fontDensity);
            drawLine(canvas, state.paint, choice.name, (x + right) / 2, top + row * .33f, right - x - 6 * density);
            state.paint.setTextSize(15 * fontDensity);
            drawLine(canvas, state.paint, choice.directions, (x + right) / 2, top + row * .72f, right - x - 6 * density);
        }
    }

    private static void drawLine(Canvas canvas, Paint paint, String value, float x, float y, float width) {
        String line = android.text.TextUtils.ellipsize(value, new android.text.TextPaint(paint),
                Math.max(0, width), android.text.TextUtils.TruncateAt.END).toString();
        canvas.drawText(line, x, y - (paint.ascent() + paint.descent()) / 2, paint);
    }

    public static int complete(View view, int code, PointF start, PointF end) {
        if (selectingNativeAction()) return code;
        State state = STATES.get(view);
        if (state != null) {
            if (state.pinned && enabled(SettingsProfiles.prefs(view.getContext()), CANDIDATES_KEY)) {
                if (start != null) state.start = new PointF(start.x, start.y);
                if (end != null) state.end = new PointF(end.x, end.y);
                return -1;
            }
            clear(view);
        }
        if (code <= 0) return code;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(view.getContext());
        String preferred = prefs.getString(PRIORITY_PREFIX + code, null);
        if (preferred == null) return code;
        for (Choice choice : exactChoices(view, code)) {
            if (!preferred.equals(choice.priorityId())) continue;
            PointF capturedStart = start == null ? null : new PointF(start.x, start.y);
            PointF capturedEnd = end == null ? null : new PointF(end.x, end.y);
            view.post(() -> dispatch(view, capturedStart, capturedEnd, choice));
            return -1;
        }
        return code;
    }

    private static List<Choice> exactChoices(View view, int code) {
        String directions = label(view, code);
        if (directions.isEmpty()) return java.util.Collections.emptyList();
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(registryFieldName());
                field.setAccessible(true);
                Object registry = field.get(view);
                if (registry != null) return choices(view, registry, directions, true);
            } catch (NoSuchFieldException inherited) {
                continue;
            } catch (ReflectiveOperationException | RuntimeException error) {
                android.util.Log.w("Haiagaru", "Could not read gesture assignments", error);
            }
            break;
        }
        return java.util.Collections.emptyList();
    }

    private static void pin(View view, State state) {
        if (state.pinned) return;
        state.pinned = true;
        view.invalidate();
        view.post(() -> showPinned(view, state));
    }

    private static void showPinned(View view, State state) {
        if (STATES.get(view) != state || !view.isAttachedToWindow()) return;
        float density = view.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(view.getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(view.getContext());
        scroll.setHorizontalScrollBarEnabled(state.choices.size() > MAX_CHOICES);
        scroll.addView(row);
        LinearLayout content = new LinearLayout(view.getContext());
        content.setOrientation(LinearLayout.VERTICAL);
        int rowHeight = Math.round(state.area.height());
        content.addView(scroll, new LinearLayout.LayoutParams(-1, rowHeight));
        List<Choice> exact = exactChoices(view, state.code);
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(view.getContext());
        String priorityKey = PRIORITY_PREFIX + state.code;
        int controlsHeight = 0;
        if (exact.size() > 1 || prefs.contains(priorityKey)) {
            Button priority = new Button(view.getContext());
            priority.setText(Haiagaru.text("短い操作の優先機能", "Preferred action for quick gestures"));
            priority.setAllCaps(false);
            controlsHeight = Math.round(48 * density);
            content.addView(priority, new LinearLayout.LayoutParams(-1, controlsHeight));
            priority.setOnClickListener(clicked -> {
                clear(view);
                showPriorityDialog(view, state.directions, exact, prefs, priorityKey);
            });
        }
        PopupWindow popup = new PopupWindow(content, Math.round(state.area.width()),
                rowHeight + controlsHeight, false);
        state.popup = popup;
        popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        popup.setTouchable(true);
        popup.setOutsideTouchable(true);
        popup.setElevation(2 * density);
        for (Choice choice : state.choices) {
            TextView tile = new TextView(view.getContext());
            tile.setText(choice.name + "\n" + choice.directions);
            tile.setTextColor(0xffffffff);
            tile.setTextSize(12);
            tile.setGravity(Gravity.CENTER);
            tile.setMaxLines(2);
            tile.setEllipsize(android.text.TextUtils.TruncateAt.END);
            GradientDrawable background = new GradientDrawable();
            background.setColor(0xee252525);
            background.setCornerRadius(8 * density);
            background.setStroke(Math.max(1, Math.round(density)), 0xffffffff);
            tile.setBackground(background);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(Math.round(state.tileWidth) - Math.round(4 * density), -1);
            params.rightMargin = Math.round(4 * density);
            row.addView(tile, params);
            tile.setOnClickListener(clicked -> {
                clear(view);
                view.post(() -> dispatch(view, state.start, state.end, choice));
            });
        }
        popup.setOnDismissListener(() -> {
            if (STATES.get(view) == state) {
                STATES.remove(view);
                view.invalidate();
            }
        });
        int[] location = new int[2];
        view.getLocationInWindow(location);
        try {
            popup.showAtLocation(view, Gravity.TOP | Gravity.LEFT,
                    location[0] + Math.round(state.area.left), location[1] + Math.round(state.area.top));
            view.postDelayed(() -> { if (popup.isShowing()) popup.dismiss(); }, PIN_MS);
        } catch (RuntimeException unavailable) {
            clear(view);
        }
    }

    private static void showPriorityDialog(View view, String directions, List<Choice> exact,
                                           SharedPreferences prefs, String key) {
        String preferred = prefs.getString(key, null);
        String[] options = new String[exact.size() + 1];
        options[0] = Haiagaru.text("既定の優先順", "Default priority");
        int checked = 0;
        for (int i = 0; i < exact.size(); i++) {
            Choice choice = exact.get(i);
            options[i + 1] = choice.name;
            if (choice.priorityId().equals(preferred)) checked = i + 1;
        }
        new AlertDialog.Builder(view.getContext())
                .setTitle(Haiagaru.text("短い操作の優先機能", "Preferred action for quick gestures") + " " + directions)
                .setSingleChoiceItems(options, checked, (dialog, index) -> {
                    SharedPreferences.Editor edit = prefs.edit();
                    if (index == 0) edit.remove(key);
                    else edit.putString(key, exact.get(index - 1).priorityId());
                    edit.apply();
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void clear(View view) {
        State state = STATES.remove(view);
        if (state != null && state.popup != null) state.popup.dismiss();
        view.invalidate();
    }

    private static int tileAt(State state, float x, float y) {
        if (!state.area.contains(x, y) || state.tileWidth <= 0) return -1;
        return Math.min(Math.min(MAX_CHOICES, state.choices.size()) - 1, (int) ((x - state.area.left) / state.tileWidth));
    }

    private static void dispatch(View view, PointF start, PointF end, Choice choice) {
        if (!view.isAttachedToWindow()) return;
        if (start == null) start = new PointF(view.getWidth() / 2f, view.getHeight() / 2f);
        if (end == null) end = start;
        try {
            if (choice.customKey != null) {
                NgEditGesture.runAction(view, choice.customKey, start);
                return;
            }
            int code = choice.code;
            for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
                Method method;
                try {
                    method = type.getDeclaredMethod(completionName(), int.class, PointF.class, PointF.class);
                } catch (NoSuchMethodException inherited) {
                    continue;
                }
                method.setAccessible(true);
                SELECTED_CODE.set(code);
                try {
                    method.invoke(view, code, start, end);
                } finally {
                    SELECTED_CODE.remove();
                }
                return;
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            android.util.Log.w("Haiagaru", "Could not run selected gesture", error);
        }
    }

    static boolean selectingNativeAction() {
        return SELECTED_CODE.get() != null;
    }

    public static int lookupCode(int recognized) {
        Integer selected = SELECTED_CODE.get();
        return selected == null ? recognized : selected;
    }

    public static boolean touch(View view, MotionEvent event) {
        if (editingTouch(view, event)) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) clear(view);
            return false;
        }
        int action = event.getActionMasked();
        State state = STATES.get(view);
        SharedPreferences prefs = SettingsProfiles.prefs(view.getContext());
        boolean candidates = enabled(prefs, CANDIDATES_KEY);
        if (action == MotionEvent.ACTION_CANCEL || event.getPointerCount() != 1) {
            if (state == null) return false;
            boolean captured = state.pressed >= 0;
            clear(view);
            return captured;
        }
        float x = event.getX(), y = event.getY();
        if (state != null && state.pinned && candidates) {
            int tile = tileAt(state, x, y);
            if (action == MotionEvent.ACTION_DOWN && tile >= 0) {
                state.pressed = tile;
                view.invalidate();
                return true;
            }
            if (state.pressed >= 0) {
                if (action == MotionEvent.ACTION_UP) {
                    int pressed = state.pressed;
                    if (tile == pressed) {
                        clear(view);
                        dispatch(view, state.start, state.end, state.choices.get(pressed));
                    } else {
                        state.pressed = -1;
                        view.invalidate();
                    }
                }
                return true;
            }
        }
        if (action == MotionEvent.ACTION_DOWN) {
            if (state != null) clear(view);
            if (candidates || enabled(prefs, INPUT_KEY)) {
                State next = new State();
                next.start = new PointF(x, y);
                STATES.put(view, next);
            }
        } else if (action == MotionEvent.ACTION_UP && state != null && !state.pinned) {
            int holdMillis = GestureGuide.holdMillis(prefs);
            if (candidates && event.getEventTime() - event.getDownTime() > holdMillis
                    && !state.choices.isEmpty() && !state.area.isEmpty()) {
                state.end = new PointF(x, y);
                pin(view, state);
            } else {
                clear(view);
            }
        }
        return false;
    }

    private static boolean matchesDirections(String directions, String input, boolean exact) {
        return exact ? directions.equals(input) : directions.startsWith(input);
    }

    private static List<Choice> choices(View view, Object registry, String prefix, boolean exact) {
        List<Choice> result = new ArrayList<>();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(view.getContext());
        Map<String, ?> stored = prefs.getAll();
        Set<String> names = new HashSet<>();
        // ChMate can install default actions without writing any preference value.
        for (int code : nativeCodes(registry)) {
            String directions = label(view, code);
            if (!matchesDirections(directions, prefix, exact)) continue;
            String name = actionName(registry, code);
            if (name.isEmpty() || !names.add(name)) continue;
            result.add(new Choice(code, null, name, directions));
        }
        Set<String> assignedKeys = new TreeSet<>();
        for (String storedKey : stored.keySet()) {
            String key = storedKey.startsWith(ALIAS_PREFIX)
                    ? storedKey.substring(ALIAS_PREFIX.length()) : storedKey;
            if ((key.startsWith("gesture") || key.startsWith("haiagaruGesture")) && !"gestureLength".equals(key))
                assignedKeys.add(key);
        }
        for (String key : assignedKeys) {
            Object value = stored.get(key);
            int primary = value instanceof Integer ? (Integer) value : 0;
            boolean custom = key.startsWith("haiagaruGesture");
            String name = custom ? NgEditGesture.actionLabel(key) : primary != 0 ? actionName(registry, primary) : "";
            if (name.isEmpty() || names.contains(custom ? key : name)) continue;
            String primaryDirections = primary == 0 ? "" : label(view, primary);
            int match = matchesDirections(primaryDirections, prefix, exact) ? primary : 0;
            Object aliases = stored.get(ALIAS_PREFIX + key);
            if (aliases instanceof Set) {
                int shortest = match == 0 ? Integer.MAX_VALUE : primaryDirections.length();
                for (Object alias : (Set<?>) aliases) {
                    try {
                        int code = Integer.parseInt(String.valueOf(alias));
                        String directions = label(view, code);
                        if (matchesDirections(directions, prefix, exact)
                                && (directions.length() < shortest || directions.length() == shortest && code < match)) {
                            match = code;
                            shortest = directions.length();
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
            if (match != 0) {
                names.add(custom ? key : name);
                result.add(new Choice(custom ? match : primary, custom ? key : null, name, label(view, match)));
            }
        }
        result.sort(java.util.Comparator.comparingInt(choice -> choice.directions.length()));
        return result;
    }

    private static Set<Integer> nativeCodes(Object registry) {
        Set<Integer> keys = new java.util.LinkedHashSet<>();
        if (registry instanceof android.util.SparseArray) {
            android.util.SparseArray<?> table = (android.util.SparseArray<?>) registry;
            for (int i = 0; i < Math.min(table.size(), 256); i++) keys.add(table.keyAt(i));
            return keys;
        }
        List<Field> fields = REGISTRY_KEYS.get(registry.getClass());
        if (fields == null) {
            fields = new ArrayList<>();
            for (Class<?> type = registry.getClass(); type != null; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (field.getType() == int[].class && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                        field.setAccessible(true);
                        fields.add(field);
                    }
                }
            }
            REGISTRY_KEYS.put(registry.getClass(), fields);
        }
        for (Field field : fields) {
            try {
                int[] values = (int[]) field.get(registry);
                if (values == null) continue;
                for (int i = 0; i < Math.min(values.length, 256); i++) {
                    if (values[i] > 0) keys.add(values[i]);
                }
            } catch (IllegalAccessException | RuntimeException ignored) {}
        }
        return keys;
    }

    private static String label(View view, int code) {
        try {
            if (formatter == null) {
                Class<?> owner = Class.forName(formatterType(), false, view.getContext().getClassLoader());
                formatter = owner.getDeclaredMethod(formatterName(), int.class);
                formatter.setAccessible(true);
            }
            Object text = formatter.invoke(null, code);
            return text instanceof String ? ((String) text).replaceAll("[^←↑→↓↖↗↘↙]", "") : "";
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return "";
        }
    }

    private static String actionName(Object registry, int code) {
        try {
            if (lookup == null || !lookup.getDeclaringClass().isInstance(registry)) {
                lookup = registry.getClass().getMethod(lookupName(), int.class);
                lookup.setAccessible(true);
            }
            Object action = lookup.invoke(registry, code);
            if (action != null) {
                for (Field field : action.getClass().getDeclaredFields()) {
                    if (field.getType() != String.class) continue;
                    field.setAccessible(true);
                    Object name = field.get(action);
                    if (name instanceof String) return (String) name;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {}
        return "";
    }
}
