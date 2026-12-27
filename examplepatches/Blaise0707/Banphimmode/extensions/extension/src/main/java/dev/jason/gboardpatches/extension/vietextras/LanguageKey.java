package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Puts "next language" or our stickers where the comma key has its emoji button when held down.
 * The way to change a key's popup follows the Custom Symbols patch of jasonwu1994's Gboard-patches
 * (GPLv3).
 */
final class LanguageKey {
    private static final String METADATA = "com.google.android.libraries.inputmethod.metadata.";
    static final int LANGUAGE = 0;
    static final int STICKERS = 1;
    static final int EMOJI = 2;

    /** What Gboard's own globe key sends. */
    static final int NEXT_LANGUAGE = -10011;
    static final String GLOBE = "globe";
    /** With this instead, the key code is only a carrier that Gboard knows. */
    private static final String OUR_STICKERS = "viet_extras_stickers";
    private static final int SPACE = 62;
    private static final int LANGUAGE_LIST = -10022;
    private static final int SETTINGS = -10019;
    private static final int ONE_HANDED = -10057;
    /** Ways to open another keyboard, which is what the emoji button does. */
    private static final List<Integer> OPENS_PANEL = Arrays.asList(-10058, -10123, -10129, -10004);
    private static final String GLOBE_LABEL = "\uD83C\uDF10";
    private static final String SMILEY_LABEL = "\uD83D\uDE42";

    private static Handles handles;
    private static boolean broken;

    /** The comma key has few variants in each language, and is bound again at every shift. */
    private static final Change[] CHANGES = new Change[64];
    private static int next;
    /** Comma keys on screen or kept by Gboard, with the definition Gboard has for them. */
    private static final Map<View, Object> BOUND = new WeakHashMap<>();
    private static int switched;
    private static WeakReference<Object> changedView = new WeakReference<>(null);
    private static String changedHint;

    /** What a key was turned into. The key itself stands for "nothing to change here". */
    private static final class Change {
        final Object key;
        final int wanted;
        final Object result;

        Change(Object key, int wanted, Object result) {
            this.key = key;
            this.wanted = wanted;
            this.result = result;
        }
    }

    private LanguageKey() {
    }

    static String status() {
        int changed = 0;
        for (Change change : CHANGES) {
            if (change != null && change.key != change.result) changed++;
        }
        return (broken ? "broken, " : "") + changed + " changed, " + switched + " used, "
                + BOUND.size() + " views";
    }

    /** What to show on this key instead of {@code key}, a SoftKeyDef. */
    static Object patch(Object view, Object key) throws ReflectiveOperationException {
        if (key == null || broken || !(view instanceof View)) return key;
        if (handles == null) {
            broken = true;
            handles = new Handles(key.getClass().getClassLoader());
            broken = false;
        }
        if (!handles.isComma(key)) return key;
        // Gboard can hand back what it got from here.
        for (Change change : CHANGES) {
            if (change != null && change.result == key) key = change.key;
        }
        BOUND.put((View) view, key);
        // Left over if the key already had what it was given.
        if (changedView.get() == view) changedView = new WeakReference<>(null);
        int wanted = wanted(((View) view).getContext());
        if (wanted == EMOJI) return key;
        Object changed = null;
        for (Change change : CHANGES) {
            if (change != null && change.key == key && change.wanted == wanted) {
                changed = change.result;
            }
        }
        if (changed == null) {
            broken = true;
            changed = handles.withButton(key, wanted == LANGUAGE);
            broken = false;
            if (changed == null) changed = key;
            CHANGES[next] = new Change(key, wanted, changed);
            next = (next + 1) % CHANGES.length;
        }
        if (changed != key) {
            changedView = new WeakReference<>(view);
            changedHint = wanted == LANGUAGE ? PanelIcons.GLOBE : PanelIcons.STICKER;
        }
        return changed;
    }

    static int wanted(Context context) {
        if (!KeyboardHost.has(context, ExtrasSettings.FEATURE_LANGUAGE_KEY)) return EMOJI;
        int wanted = ExtrasSettings.commaKey(context);
        return wanted == STICKERS && !KeyboardHost.has(context, ExtrasSettings.FEATURE_STICKERS)
                ? EMOJI : wanted;
    }

    /** The setting has changed. Gboard gives a key its definition again only when it has to. */
    static void refresh() {
        for (Map.Entry<View, Object> entry : new HashMap<>(BOUND).entrySet()) {
            View view = entry.getKey();
            KeyboardHost.attempt("comma key", () -> {
                try {
                    handles.bind(view, entry.getValue());
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            });
        }
    }

    /** Whether this SoftKeyDef types a space. */
    static boolean isSpace(Object key) throws ReflectiveOperationException {
        if (key == null || broken) return false;
        if (handles == null) handles = new Handles(key.getClass().getClassLoader());
        return handles.pressed(key) == SPACE;
    }

    /** The small smiley on the comma key says what holding it does. Now that is a globe. */
    static void bound(Object view) {
        if (view == null || changedView.get() != view) return;
        changedView = new WeakReference<>(null);
        if (view instanceof ViewGroup) swapHint((ViewGroup) view);
    }

    private static void swapHint(ViewGroup key) {
        for (int i = 0; i < key.getChildCount(); i++) {
            View child = key.getChildAt(i);
            if (child instanceof ViewGroup) {
                swapHint((ViewGroup) child);
            } else if (child instanceof ImageView && child.getVisibility() == View.VISIBLE) {
                ImageView image = (ImageView) child;
                Drawable old = image.getDrawable();
                if (old == null || old.getIntrinsicWidth() <= 0) continue;
                int color = colorOf(old);
                if (color == 0) continue;
                image.setImageDrawable(PanelIcons.glyph(
                        changedHint, color, old.getIntrinsicWidth()));
            }
        }
    }

    /** The color a one-colored icon is drawn in, or 0. */
    private static int colorOf(Drawable icon) {
        int size = 24;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Rect bounds = icon.copyBounds();
        icon.setBounds(0, 0, size, size);
        icon.draw(new Canvas(bitmap));
        icon.setBounds(bounds);
        int found = 0;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int color = bitmap.getPixel(x, y);
                if (Color.alpha(color) > Color.alpha(found)) found = color;
            }
        }
        bitmap.recycle();
        return Color.alpha(found) < 40 ? 0 : found;
    }

    /**
     * Picked from the popup, the button arrives as a long press. Gboard's globe key is tapped, so
     * this turns it into a tap. True if that was one, or the button for our stickers.
     */
    static boolean onKey(InputMethodService service, Object event)
            throws ReflectiveOperationException {
        if (KeyEvents.code(event) != NEXT_LANGUAGE
                || !KeyEvents.LONG_PRESS.equals(KeyEvents.action(event))) {
            return false;
        }
        Object what = KeyEvents.payload(event);
        if (OUR_STICKERS.equals(what)) {
            switched++;
            KeyboardHost.MAIN.post(() ->
                    KeyboardHost.attempt("comma stickers", StickerPanel::openSoon));
            return true;
        }
        if (!GLOBE.equals(what)) return false;
        switched++;
        KeyEvents.sendAsPress(service, event);
        return true;
    }

    private static final class Handles {
        final Field actions;
        final Field labels;
        final Method actionOf;
        final Field entries;
        final Field popupLabels;
        final Field popupIcons;
        final Field code;
        final Field payload;
        final Constructor<?> newEntry;
        final Constructor<?> newAction;
        final Field actionType;
        final Method setEntries;
        final Method setLabels;
        final Field setIcons;
        final Method copyAction;
        final Method buildAction;
        final Constructor<?> newKey;
        final Method putAction;
        final Method copyKey;
        final Method buildKey;
        final Object longPress;
        final Object press;

        @SuppressWarnings({"unchecked", "rawtypes"})
        Handles(ClassLoader loader) throws ReflectiveOperationException {
            Class<?> key = Class.forName(METADATA + "SoftKeyDef", false, loader);
            Class<?> action = Class.forName(METADATA + "ActionDef", false, loader);
            Class<?> type = Class.forName("qdz", false, loader);
            Class<?> entry = Class.forName("qey", false, loader);
            Class<?> intention = Class.forName("qex", false, loader);
            Class<?> actionBuilder = Class.forName("qea", false, loader);
            Class<?> keyBuilder = Class.forName("qgs", false, loader);
            actions = field(key, "f");
            labels = field(key, "g");
            actionOf = method(key, "a", type);
            entries = field(action, "d");
            popupLabels = field(action, "n");
            popupIcons = field(action, "o");
            code = field(entry, "c");
            payload = field(entry, "e");
            newEntry = entry.getDeclaredConstructor(
                    int.class, intention, Object.class, int.class);
            newEntry.setAccessible(true);
            newAction = actionBuilder.getDeclaredConstructor();
            newAction.setAccessible(true);
            actionType = field(actionBuilder, "a");
            setEntries = method(actionBuilder, "q", Array.newInstance(entry, 0).getClass());
            setLabels = method(actionBuilder, "v", String[].class);
            setIcons = field(actionBuilder, "c");
            copyAction = method(actionBuilder, "k", action);
            buildAction = method(actionBuilder, "b");
            newKey = keyBuilder.getDeclaredConstructor();
            newKey.setAccessible(true);
            putAction = method(keyBuilder, "v", action);
            copyKey = method(keyBuilder, "m", key);
            buildKey = method(keyBuilder, "b");
            Class<? extends Enum> types = (Class<? extends Enum>) type.asSubclass(Enum.class);
            longPress = Enum.valueOf(types, KeyEvents.LONG_PRESS);
            press = Enum.valueOf(types, KeyEvents.PRESS);
        }

        boolean isComma(Object key) throws ReflectiveOperationException {
            Object texts = labels.get(key);
            if (texts instanceof List) {
                for (Object text : (List<?>) texts) {
                    if (text != null && ",".contentEquals(text.toString())) return true;
                }
            }
            Object tapped = actionOf.invoke(key, press);
            Object value = tapped == null ? null : entries.get(tapped);
            return value instanceof List && !((List<?>) value).isEmpty()
                    && ",".equals(payload.get(((List<?>) value).get(0)));
        }

        /** The code of a tap on this key, or 0. */
        int pressed(Object key) throws ReflectiveOperationException {
            Object tapped = actionOf.invoke(key, press);
            Object value = tapped == null ? null : entries.get(tapped);
            return value instanceof List && !((List<?>) value).isEmpty()
                    ? code.getInt(((List<?>) value).get(0)) : 0;
        }

        /** Gives a SoftKeyView its definition, as Gboard does. */
        void bind(View view, Object key) throws ReflectiveOperationException {
            Class<?> type = view.getClass();
            while (!type.getName().endsWith(".SoftKeyView")) {
                type = type.getSuperclass();
                if (type == null) throw new NoSuchMethodException("SoftKeyView");
            }
            method(type, "s", key.getClass(), long.class)
                    .invoke(view, key, field(type, "f").getLong(view));
        }

        /** Null if this key has nothing to change. */
        Object withButton(Object key, boolean language) throws ReflectiveOperationException {
            Object held = actionOf.invoke(key, longPress);
            Object value = held == null ? null : entries.get(held);
            if (!(value instanceof List) || ((List<?>) value).isEmpty()) return null;
            Object[] old = ((List<?>) value).toArray();
            int place = -1;
            boolean menu = false;
            for (int i = 0; i < old.length; i++) {
                int what = code.getInt(old[i]);
                if (what == NEXT_LANGUAGE || what == LANGUAGE_LIST) return null;
                if (what == SETTINGS || what == ONE_HANDED) menu = true;
                if (!OPENS_PANEL.contains(what)) continue;
                boolean emoji = String.valueOf(payload.get(old[i])).contains("moji");
                if (place < 0 || emoji) place = i;
            }
            // Some layouts have punctuation there, which has to stay.
            if (place < 0 && !menu) return null;
            int size = place < 0 ? old.length + 1 : old.length;
            boolean added = place < 0;
            if (added) place = old.length;

            Object changed = Array.newInstance(newEntry.getDeclaringClass(), size);
            for (int i = 0; i < old.length; i++) Array.set(changed, i, old[i]);
            Array.set(changed, place,
                    newEntry.newInstance(NEXT_LANGUAGE, null,
                            language ? GLOBE : OUR_STICKERS, Integer.MAX_VALUE));
            Object texts = popupLabels.get(held);
            String[] newLabels = texts instanceof List
                    ? spread(((List<?>) texts).toArray(new String[0]), size, new String[size])
                    : new String[size];
            // Gboard cannot draw an empty label.
            for (int i = 0; i < size; i++) {
                if (newLabels[i] != null && newLabels[i].isEmpty()) newLabels[i] = null;
            }
            // Gboard has a picture for stickers. Without it, the smiley that is there will do.
            int picture = language ? 0 : StickerAccessPoint.googleIcon();
            boolean label = language || added && picture == 0;
            if (label) newLabels[place] = language ? GLOBE_LABEL : SMILEY_LABEL;
            else if (picture != 0) newLabels[place] = null;
            Object icons = popupIcons.get(held);
            int[] newIcons = new int[size];
            if (icons instanceof int[]) {
                int[] known = (int[]) icons;
                for (int i = 0; i < size && known.length > 0; i++) {
                    if (known.length == 1) newIcons[i] = known[0];
                    else if (i < known.length) newIcons[i] = known[i];
                }
            }
            if (label || picture != 0) newIcons[place] = picture;

            Object action = newAction.newInstance();
            copyAction.invoke(action, held);
            actionType.set(action, longPress);
            setEntries.invoke(action, changed);
            setLabels.invoke(action, (Object) newLabels);
            setIcons.set(action, newIcons);
            Object result = newKey.newInstance();
            copyKey.invoke(result, key);
            putAction.invoke(result, buildAction.invoke(action));
            return buildKey.invoke(result);
        }

        /** One label stands for all of them. */
        private static String[] spread(String[] known, int size, String[] result) {
            if (known.length == 1) Arrays.fill(result, known[0]);
            else System.arraycopy(known, 0, result, 0, Math.min(known.length, size));
            return result;
        }

        private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }

        private static Method method(Class<?> owner, String name, Class<?>... parameters)
                throws NoSuchMethodException {
            Method method = owner.getDeclaredMethod(name, parameters);
            method.setAccessible(true);
            return method;
        }
    }
}
