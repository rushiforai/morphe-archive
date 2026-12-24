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
import java.util.List;

/**
 * Puts "next language" where the comma key has its emoji button when held down, now that holding
 * the space bar moves the cursor. The way to change a key's popup follows the Custom Symbols patch
 * of jasonwu1994's Gboard-patches (GPLv3).
 */
final class LanguageKey {
    private static final String METADATA = "com.google.android.libraries.inputmethod.metadata.";
    /** What Gboard's own globe key sends. */
    static final int NEXT_LANGUAGE = -10011;
    static final String GLOBE = "globe";
    private static final int LANGUAGE_LIST = -10022;
    private static final int SETTINGS = -10019;
    private static final int ONE_HANDED = -10057;
    /** Ways to open another keyboard, which is what the emoji button does. */
    private static final List<Integer> OPENS_PANEL = Arrays.asList(-10058, -10123, -10129, -10004);
    private static final String LABEL = "\uD83C\uDF10";

    private static Handles handles;
    private static boolean broken;

    /** The comma key has few variants, and it is bound again at every shift. */
    private static final Object[] SEEN = new Object[6];
    private static final Object[] CHANGED = new Object[6];
    private static int next;
    private static int switched;
    private static WeakReference<Object> changedView = new WeakReference<>(null);

    private LanguageKey() {
    }

    static String status() {
        int changed = 0;
        for (int i = 0; i < SEEN.length; i++) if (SEEN[i] != CHANGED[i]) changed++;
        return (broken ? "broken, " : "") + changed + " changed, " + switched + " used";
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
        for (int i = 0; i < CHANGED.length; i++) {
            if (CHANGED[i] != key) continue;
            if (SEEN[i] != key) changedView = new WeakReference<>(view);
            return key;
        }
        Context context = ((View) view).getContext();
        if (!KeyboardHost.has(context, ExtrasSettings.FEATURE_LANGUAGE_KEY)
                || !ExtrasSettings.languageKey(context)) {
            return key;
        }
        Object changed = null;
        for (int i = 0; i < SEEN.length && changed == null; i++) {
            if (SEEN[i] == key) changed = CHANGED[i];
        }
        if (changed == null) {
            broken = true;
            changed = handles.withLanguage(key);
            broken = false;
            // The key itself stands for "nothing to change here".
            if (changed == null) changed = key;
            SEEN[next] = key;
            CHANGED[next] = changed;
            next = (next + 1) % SEEN.length;
        }
        if (changed != key) changedView = new WeakReference<>(view);
        return changed;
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
                        PanelIcons.GLOBE, color, old.getIntrinsicWidth()));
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
     * this turns it into a tap. True if that was one.
     */
    static boolean onKey(InputMethodService service, Object event)
            throws ReflectiveOperationException {
        if (KeyEvents.code(event) != NEXT_LANGUAGE || !GLOBE.equals(KeyEvents.payload(event))
                || !KeyEvents.LONG_PRESS.equals(KeyEvents.action(event))) {
            return false;
        }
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

        /** Null if this key has nothing to change. */
        Object withLanguage(Object key) throws ReflectiveOperationException {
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
            if (place < 0) place = old.length;

            Object changed = Array.newInstance(newEntry.getDeclaringClass(), size);
            for (int i = 0; i < old.length; i++) Array.set(changed, i, old[i]);
            Array.set(changed, place,
                    newEntry.newInstance(NEXT_LANGUAGE, null, GLOBE, Integer.MAX_VALUE));
            Object texts = popupLabels.get(held);
            String[] newLabels = texts instanceof List
                    ? spread(((List<?>) texts).toArray(new String[0]), size, new String[size])
                    : new String[size];
            // Gboard cannot draw an empty label.
            for (int i = 0; i < size; i++) {
                if (newLabels[i] != null && newLabels[i].isEmpty()) newLabels[i] = null;
            }
            newLabels[place] = LABEL;
            Object icons = popupIcons.get(held);
            int[] newIcons = new int[size];
            if (icons instanceof int[]) {
                int[] known = (int[]) icons;
                for (int i = 0; i < size && known.length > 0; i++) {
                    if (known.length == 1) newIcons[i] = known[0];
                    else if (i < known.length) newIcons[i] = known[i];
                }
            }
            newIcons[place] = 0;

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
