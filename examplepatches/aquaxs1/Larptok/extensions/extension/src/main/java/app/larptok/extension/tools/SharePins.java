package app.larptok.extension.tools;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;
import app.larptok.extension.i18n.Tr;

/**
 * Pins in TikTok's share sheet: a long press on a contact ("Send to"), an app or an action pins it.
 * Pinned entries move to the front of their row, then a gap and a "|".
 *
 * Works on the view level so the three rows need no hooks of their own: the share action binder
 * (already hooked for the Larp button) hands over one item view, from there the sheet's rows are
 * found. Each row's adapter list is reordered in place, the "|" is drawn in the row's overlay.
 * Nothing is sent anywhere; the pins live in files/larptok/settings.json.
 */
public final class SharePins {
    private static final String KEY = "share_pins";
    private static final int MAX_DEPTH = 12;

    private static final Map<View, Row> rows = new WeakHashMap<>();
    private static JSONObject pins;

    private SharePins() {
    }

    // ---- storage ------------------------------------------------------------------------------

    private static synchronized JSONObject pins() {
        if (pins == null) {
            try {
                pins = new JSONObject(LarptokSettings.getString(KEY, "{}"));
            } catch (Throwable t) {
                pins = new JSONObject();
            }
        }
        return pins;
    }

    private static synchronized void save() {
        LarptokSettings.setString(KEY, pins().toString());
    }

    /** The pinned keys of one row, in pin order. */
    static synchronized List<String> keys(String row) {
        List<String> keys = new ArrayList<>();
        JSONArray list = pins().optJSONArray(row);
        if (list == null) return keys;
        for (int i = 0; i < list.length(); i++) {
            JSONObject pin = list.optJSONObject(i);
            if (pin != null && pin.optString("key").length() > 0) keys.add(pin.optString("key"));
        }
        return keys;
    }

    /** Every pin, for the Hub: {row, key, label}. */
    public static synchronized List<String[]> all() {
        List<String[]> all = new ArrayList<>();
        JSONArray names = pins().names();
        if (names == null) return all;
        for (int n = 0; n < names.length(); n++) {
            String row = names.optString(n);
            JSONArray list = pins().optJSONArray(row);
            if (list == null) continue;
            for (int i = 0; i < list.length(); i++) {
                JSONObject pin = list.optJSONObject(i);
                if (pin != null) all.add(new String[]{row, pin.optString("key"), pin.optString("label")});
            }
        }
        return all;
    }

    /** Pins or unpins; returns true when it is pinned now. */
    public static synchronized boolean toggle(String row, String key, String label) {
        JSONArray list = pins().optJSONArray(row);
        JSONArray next = new JSONArray();
        boolean removed = false;
        if (list != null) {
            for (int i = 0; i < list.length(); i++) {
                JSONObject pin = list.optJSONObject(i);
                if (pin == null) continue;
                if (key.equals(pin.optString("key"))) {
                    removed = true;
                } else {
                    next.put(pin);
                }
            }
        }
        if (!removed) {
            try {
                next.put(new JSONObject().put("key", key).put("label", label == null ? key : label));
            } catch (Throwable ignored) {
            }
        }
        try {
            if (next.length() == 0) pins().remove(row);
            else pins().put(row, next);
        } catch (Throwable ignored) {
        }
        save();
        return !removed;
    }

    public static synchronized void clear() {
        pins = new JSONObject();
        save();
    }

    /** The kind of row, for the Hub list. */
    public static String rowName(String row) {
        if (row.startsWith("contacts")) return Tr.t("Senden an");
        if (row.startsWith("apps")) return Tr.t("Apps");
        return Tr.t("Aktionen");
    }

    // ---- attaching to the sheet ---------------------------------------------------------------

    private static boolean logged;

    /**
     * Called by the share action binder for every bound action icon. TikTok binds before the item
     * is added to its list, so the sheet is looked for once the item is attached.
     */
    public static void attach(final View item) {
        if (item == null) return;
        if (item.getParent() == null || !item.isAttachedToWindow()) {
            item.post(new Runnable() {
                @Override
                public void run() {
                    if (item.getParent() != null) attachNow(item, 0);
                }
            });
            return;
        }
        attachNow(item, 0);
    }

    private static void attachNow(final View item, final int attempt) {
        try {
            Tr.capture(item.getContext());
            // Walk up and keep the ancestor holding the most share rows ("Send to", apps, actions).
            View at = item;
            List<View> best = new ArrayList<>();
            for (int depth = 0; depth < MAX_DEPTH && at.getParent() instanceof ViewGroup; depth++) {
                at = (View) at.getParent();
                List<View> lists = new ArrayList<>();
                findLists(at, lists, 0);
                if (lists.size() > best.size()) best = lists;
                if (best.size() >= 3) break;
            }
            int added = 0;
            for (View list : best) {
                if (!rows.containsKey(list)) {
                    install(list);
                    added++;
                }
            }
            if (best.size() < 3 && attempt < 6 && item.isAttachedToWindow()) {
                // Rows not laid out yet (or "Send to" still loading): look again shortly.
                item.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        attachNow(item, attempt + 1);
                    }
                }, 250);
            }
            if (added > 0 && !logged) {
                logged = true;
                LarptokLog.i("Share pins: watching " + best.size() + " share sheet rows");
            }
        } catch (Throwable t) {
            LarptokLog.e("Share pins: attach", t);
        }
    }

    private static void findLists(View view, List<View> out, int depth) {
        if (depth > 14) return;
        if (isRecycler(view)) {
            if (isShareRow(view)) out.add(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) findLists(group.getChildAt(i), out, depth + 1);
        }
    }

    /** A flat horizontal row: never the vertical video feed or a long list. */
    private static boolean isShareRow(View view) {
        int screen = view.getResources().getDisplayMetrics().heightPixels;
        return view.getHeight() > 0 && view.getHeight() < screen / 5 && view.getWidth() > view.getHeight() * 2;
    }

    private static boolean isRecycler(View view) {
        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            if (type.getName().equals("androidx.recyclerview.widget.RecyclerView")) return true;
        }
        return false;
    }

    private static void install(final View list) {
        final Row row = new Row(list);
        rows.put(list, row);
        list.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (!list.isAttachedToWindow()) return true;
                row.update();
                return true;
            }
        });
    }

    // ---- one row --------------------------------------------------------------------------------

    private static final class Row {
        final View list;
        final Bar bar;
        final Map<View, Integer> margins = new WeakHashMap<>();
        final Map<View, Boolean> pressable = new WeakHashMap<>();
        String id;
        Method getAdapter;
        Method childPosition;
        Method notifyChanged;
        boolean barAdded;
        boolean failed;

        Row(View list) {
            this.list = list;
            this.bar = new Bar(list.getResources());
        }

        /** The row kind and its resource name: "apps:dx6". Decided once the row has items. */
        String id(List<?> items) {
            if (id != null) return id;
            String kind = "actions";
            for (Object item : items) {
                String type = keyKind(item);
                if (type != null) {
                    kind = type;
                    break;
                }
            }
            String name = "row";
            try {
                if (list.getId() != View.NO_ID) name = list.getResources().getResourceEntryName(list.getId());
            } catch (Throwable ignored) {
            }
            id = kind + ":" + name;
            return id;
        }

        void update() {
            if (failed) return;
            try {
                if (getAdapter == null) {
                    getAdapter = list.getClass().getMethod("getAdapter");
                    childPosition = list.getClass().getMethod("getChildAdapterPosition", View.class);
                }
                Object adapter = getAdapter.invoke(list);
                if (adapter == null) return;
                List<Object> items = items(adapter);
                if (items == null || items.isEmpty()) return;
                String rowId = id(items);
                List<String> pinned = keys(rowId);

                // 1. Pinned items first, in pin order; the rest keep their order.
                int count = reorder(adapter, items, pinned);

                // 2. Long press on every item view (and its clickable parts) pins or unpins it.
                ViewGroup group = (ViewGroup) list;
                View last = null;
                for (int i = 0; i < group.getChildCount(); i++) {
                    View child = group.getChildAt(i);
                    int position = (Integer) childPosition.invoke(list, child);
                    if (!pressable.containsKey(child)) {
                        pressable.put(child, Boolean.TRUE);
                        longPress(child, child, 0);
                    }
                    boolean edge = count > 0 && count < items.size() && position == count - 1;
                    margin(child, edge);
                    if (edge) last = child;
                }

                // 3. The "|" after the last pinned item.
                if (!barAdded) {
                    list.getOverlay().add(bar);
                    barAdded = true;
                }
                if (last != null && last.getWidth() > 0) {
                    int gap = gap();
                    int x = last.getRight() + gap / 2;
                    int top = last.getTop() + last.getHeight() / 5;
                    int bottom = last.getTop() + last.getHeight() * 3 / 5;
                    bar.setColor(textColor(last));
                    bar.setBounds(x - bar.width / 2, top, x + bar.width / 2 + 1, bottom);
                    bar.setAlpha(255);
                } else {
                    bar.setAlpha(0);
                }
            } catch (Throwable t) {
                failed = true;
                LarptokLog.e("Share pins: row disabled", t);
            }
        }

        int gap() {
            return Math.round(list.getResources().getDisplayMetrics().density * 18);
        }

        void margin(View child, boolean edge) {
            ViewGroup.LayoutParams params = child.getLayoutParams();
            if (!(params instanceof ViewGroup.MarginLayoutParams)) return;
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            Integer original = this.margins.get(child);
            if (original == null) {
                original = margins.rightMargin;
                this.margins.put(child, original);
            }
            int want = edge ? original + gap() : original;
            if (margins.rightMargin != want) {
                margins.rightMargin = want;
                child.setLayoutParams(margins);
            }
        }

        /** Reorders in place; returns how many pinned items lead the row. */
        int reorder(Object adapter, List<Object> items, List<String> pinned) throws Exception {
            if (pinned.isEmpty()) return 0;
            List<Object> front = new ArrayList<>();
            for (String key : pinned) {
                for (Object item : items) {
                    if (!front.contains(item) && key.equals(keyOf(item))) {
                        front.add(item);
                        break;
                    }
                }
            }
            if (front.isEmpty()) return 0;
            boolean inOrder = true;
            for (int i = 0; i < front.size(); i++) {
                if (items.get(i) != front.get(i)) {
                    inOrder = false;
                    break;
                }
            }
            if (inOrder) return front.size();
            List<Object> next = new ArrayList<>(front);
            for (Object item : items) {
                if (!front.contains(item)) next.add(item);
            }
            if (!mutable(items)) return 0; // TikTok's list is fixed here; leave the row as it is.
            for (int i = 0; i < next.size(); i++) items.set(i, next.get(i));
            if (notifyChanged == null) notifyChanged = method(adapter.getClass(), "notifyDataSetChanged");
            notifyChanged.invoke(adapter);
            return front.size();
        }

        void longPress(View view, final View item, int depth) {
            if (depth > 4) return;
            if (view == item || view.isClickable()) {
                view.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View pressed) {
                        return pin(item);
                    }
                });
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) longPress(group.getChildAt(i), item, depth + 1);
            }
        }

        boolean pin(View child) {
            try {
                Object adapter = getAdapter.invoke(list);
                List<Object> items = adapter == null ? null : items(adapter);
                int position = (Integer) childPosition.invoke(list, child);
                if (items == null || position < 0 || position >= items.size()) return false;
                Object item = items.get(position);
                String key = keyOf(item);
                if (key == null) {
                    Toast.makeText(list.getContext(), Tr.t("Dieser Eintrag kann nicht gepinnt werden"),
                            Toast.LENGTH_SHORT).show();
                    return true;
                }
                String label = label(child);
                boolean now = toggle(id(items), key, label);
                Toast.makeText(list.getContext(), (now ? Tr.t("Angepinnt: ") : Tr.t("Gelöst: ")) + label,
                        Toast.LENGTH_SHORT).show();
                list.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                if (!now) {
                    // Unpinned: put it back after the pins; TikTok's own order returns next time.
                    List<String> pinned = keys(id(items));
                    int target = 0;
                    for (Object other : items) if (pinned.contains(keyOf(other))) target++;
                    if (mutable(items)) {
                        items.remove(item);
                        items.add(Math.min(target, items.size()), item);
                    }
                    if (notifyChanged == null) notifyChanged = method(adapter.getClass(), "notifyDataSetChanged");
                    notifyChanged.invoke(adapter);
                }
                list.invalidate();
                return true;
            } catch (Throwable t) {
                LarptokLog.e("Share pins: pin", t);
                return false;
            }
        }
    }

    // ---- items ------------------------------------------------------------------------------------

    /** The adapter's backing list: the List field whose size matches getItemCount(). */
    @SuppressWarnings("unchecked")
    static List<Object> items(Object adapter) throws Exception {
        int count = (Integer) method(adapter.getClass(), "getItemCount").invoke(adapter);
        if (count <= 0) return null;
        for (Class<?> type = adapter.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !List.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object value = field.get(adapter);
                if (value instanceof List && ((List<?>) value).size() == count) {
                    return (List<Object>) value;
                }
            }
        }
        return null;
    }

    private static boolean mutable(List<Object> list) {
        if (list.isEmpty()) return true;
        try {
            list.set(0, list.get(0));
            return true;
        } catch (UnsupportedOperationException e) {
            return false;
        }
    }

    private static final String[] KEY_METHODS = {"key", "getKey"};
    private static final Map<Object, String> keys = new WeakHashMap<>();
    private static final String NONE = "";

    /**
     * "contacts" for people, "apps" for share channels, null for actions. Contacts are recognised
     * by a user id in their fields: only fields are read there, no getters, because TikTok's chat
     * objects lock their database in some of them (that froze the sheet).
     */
    static String keyKind(Object item) {
        if (item == null) return null;
        String key = keyOf(item);
        if (key == null) return null;
        if (key.startsWith("u:")) return "contacts";
        String name = item.getClass().getName().toLowerCase(java.util.Locale.ROOT);
        if (name.contains("channel") || CHANNEL_KEYS.contains(key)) return "apps";
        return null;
    }

    private static final List<String> CHANNEL_KEYS = java.util.Arrays.asList("whatsapp", "whatsapp_status",
            "sms", "copy", "copylink", "facebook", "email", "instagram", "messenger", "telegram", "twitter",
            "snapchat", "line", "kakaotalk", "more", "repost", "chat_merge");

    /** A stable id for one entry: its key(), else the user id found in its fields. Cached per item. */
    static String keyOf(Object item) {
        if (item == null) return null;
        synchronized (keys) {
            String cached = keys.get(item);
            if (cached != null) return cached == NONE ? null : cached;
        }
        String key = stringOf(item, KEY_METHODS);
        if (key == null) {
            String uid = userId(item, 0);
            if (uid != null) key = "u:" + uid;
        }
        synchronized (keys) {
            keys.put(item, key == null ? NONE : key);
        }
        return key;
    }

    /** A numeric user id in the item's String/long fields, one object level deep. Fields only. */
    private static String userId(Object target, int depth) {
        for (Field field : fields(target)) {
            Object value = get(field, target);
            if (value instanceof String) {
                String text = (String) value;
                if (text.length() >= 8 && text.length() <= 24 && digits(text)) return text;
            }
        }
        if (depth > 0) return null;
        for (Field field : fields(target)) {
            Object value = get(field, target);
            if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean
                    || value instanceof java.util.Collection || value instanceof Map
                    || value.getClass().getName().startsWith("android.")
                    || value.getClass().getName().startsWith("java.")) continue;
            String found = userId(value, depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private static boolean digits(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) return false;
        }
        return true;
    }

    private static String stringOf(Object target, String[] names) {
        for (String name : names) {
            try {
                Method method = method(target.getClass(), name);
                if (method.getParameterTypes().length != 0) continue;
                Object value = method.invoke(target);
                if (value != null && value.toString().length() > 0 && !"0".equals(value.toString())) {
                    return value.toString();
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static List<Field> fields(Object item) {
        List<Field> out = new ArrayList<>();
        for (Class<?> type = item.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                out.add(field);
            }
        }
        return out;
    }

    private static Object get(Field field, Object target) {
        try {
            field.setAccessible(true);
            return field.get(target);
        } catch (Throwable t) {
            return null;
        }
    }

    private static final Map<String, Method> methods = Collections.synchronizedMap(new java.util.HashMap<String, Method>());

    private static Method method(Class<?> type, String name) throws NoSuchMethodException {
        String id = type.getName() + "#" + name;
        Method cached = methods.get(id);
        if (cached != null) return cached;
        for (Class<?> at = type; at != null; at = at.getSuperclass()) {
            for (Method method : at.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterTypes().length == 0) {
                    method.setAccessible(true);
                    methods.put(id, method);
                    return method;
                }
            }
        }
        Method method = type.getMethod(name);
        methods.put(id, method);
        return method;
    }

    /** The name of an item view: its longest visible text (a contact's "New" badge is shorter than the name). */
    static String label(View view) {
        String best = null;
        if (view instanceof TextView && view.getVisibility() == View.VISIBLE) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.toString().trim().length() > 0) best = text.toString().trim();
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                String text = label(group.getChildAt(i));
                if (text != null && (best == null || text.length() > best.length())) best = text;
            }
        }
        return best;
    }

    private static int textColor(View view) {
        if (view instanceof TextView) return ((TextView) view).getCurrentTextColor();
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                int color = textColor(group.getChildAt(i));
                if (color != 0) return color;
            }
        }
        return 0;
    }

    /** The "|" between pins and the rest. */
    private static final class Bar extends Drawable {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int width;
        int alpha = 255;
        int color = 0xFF888888;

        Bar(Resources resources) {
            width = Math.max(2, Math.round(resources.getDisplayMetrics().density * 1.5f));
        }

        void setColor(int color) {
            if (color == 0) return;
            this.color = color;
        }

        @Override
        public void draw(Canvas canvas) {
            if (alpha == 0 || getBounds().isEmpty()) return;
            paint.setColor(color);
            paint.setAlpha(alpha * 110 / 255);
            float radius = width / 2f;
            canvas.drawRoundRect(getBounds().left, getBounds().top, getBounds().right, getBounds().bottom,
                    radius, radius, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            if (this.alpha != alpha) {
                this.alpha = alpha;
                invalidateSelf();
            }
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
