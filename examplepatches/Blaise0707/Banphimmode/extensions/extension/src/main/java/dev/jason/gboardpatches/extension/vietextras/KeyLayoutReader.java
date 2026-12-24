package dev.jason.gboardpatches.extension.vietextras;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds where the letters a-z are on Gboard's key area. How a key's letter is found follows
 * GinType's MultiGlide (github.com/srwi/GinType, GPLv3).
 */
final class KeyLayoutReader {
    private static final int OTHER = 0;
    private static final int KEY = 1;
    private static final int LIST = 2;
    /** Views are looked at very often, and class names are slow to get. */
    private static final Map<Class<?>, Integer> KINDS = new HashMap<>();
    private static Field keyDefinition;
    private static List<Field> labelLists;

    private KeyLayoutReader() {
    }

    /** Ordinary keys to type on, whatever is printed on them, and not a list of things to pick. */
    static boolean hasTypingKeys(View keyboard) {
        return countKeys(keyboard) >= 26;
    }

    /** A list to scroll through, as in the emoji, GIF, sticker and clipboard panels. */
    static boolean hasList(View keyboard) {
        return countKeys(keyboard) < 0;
    }

    private static int kind(Class<?> type) {
        Integer known = KINDS.get(type);
        if (known != null) return known;
        int kind = OTHER;
        for (Class<?> c = type; c != null && c != View.class && kind == OTHER;
                c = c.getSuperclass()) {
            String name = c.getSimpleName();
            if (name.equals("RecyclerView") || name.equals("ViewPager")
                    || name.equals("ViewPager2")) {
                kind = LIST;
            } else if (name.equals("SoftKeyView")) {
                kind = KEY;
            }
        }
        KINDS.put(type, kind);
        return kind;
    }

    /** Far below zero if there is a list. */
    private static int countKeys(View view) {
        if (view.getVisibility() != View.VISIBLE) return 0;
        int kind = kind(view.getClass());
        if (kind == LIST) return -1000;
        if (kind == KEY) return view.getWidth() > 0 ? 1 : 0;
        int count = 0;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                int found = countKeys(group.getChildAt(i));
                if (found < 0) return found;
                count += found;
            }
        }
        return count;
    }

    /** Letters on this view: 26, or some of them if it is one half of a split keyboard. */
    static int countLetters(View keyboard) {
        if (!(keyboard instanceof ViewGroup)) return 0;
        boolean[] seen = new boolean[26];
        collect((ViewGroup) keyboard, 0, 0, new TelexDecoder.Layout(), seen);
        int count = 0;
        for (boolean letter : seen) if (letter) count++;
        return count;
    }

    /** Null unless all 26 letters are on the keyboard. */
    static TelexDecoder.Layout read(View keyboard) {
        if (!(keyboard instanceof ViewGroup)) return null;
        TelexDecoder.Layout layout = new TelexDecoder.Layout();
        boolean[] seen = new boolean[26];
        collect((ViewGroup) keyboard, 0, 0, layout, seen);
        int count = 0;
        for (boolean letter : seen) if (letter) count++;
        if (count < 26) return null;
        layout.keyWidth /= count;
        layout.keyHeight /= count;
        return layout;
    }

    private static void collect(ViewGroup group, float left, float top,
            TelexDecoder.Layout layout, boolean[] seen) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            float x = left + child.getX() - group.getScrollX();
            float y = top + child.getY() - group.getScrollY();
            if (kind(child.getClass()) == KEY) {
                if (!layout.vietnamese) layout.vietnamese = saysVietnamese(child);
                int letter = Character.toLowerCase(letter(child)) - 'a';
                if (letter < 0 || letter > 25 || child.getWidth() <= 0) continue;
                if (seen[letter]) {
                    layout.split = true;
                    layout.otherX[letter] = x + child.getWidth() / 2f;
                    layout.otherY[letter] = y + child.getHeight() / 2f;
                    continue;
                }
                seen[letter] = true;
                if (layout.key == null) layout.key = child;
                layout.x[letter] = x + child.getWidth() / 2f;
                layout.y[letter] = y + child.getHeight() / 2f;
                layout.keyWidth += child.getWidth();
                layout.keyHeight += child.getHeight();
            } else if (child instanceof ViewGroup) {
                collect((ViewGroup) child, x, y, layout, seen);
            }
        }
    }

    /** "Tiếng Việt" on the space bar. */
    private static boolean saysVietnamese(View key) {
        if (key.getWidth() < key.getHeight() * 1.5f || !(key instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) key;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof TextView && child.getVisibility() == View.VISIBLE
                    && String.valueOf(((TextView) child).getText()).contains("Việt")) {
                return true;
            }
        }
        return false;
    }

    /** 1 if the key shows a capital now, -1 if a small letter, 0 if there is no telling. */
    static int shownCase(Object key) {
        if (!(key instanceof View)) return 0;
        char letter = 0;
        if (key instanceof ViewGroup) letter = fromText((ViewGroup) key);
        if (letter == 0) {
            try {
                letter = fromDefinition((View) key);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                return 0;
            }
        }
        return letter == 0 ? 0 : Character.isUpperCase(letter) ? 1 : -1;
    }

    /** As it is on the key, so large or small. */
    private static char letter(View key) {
        try {
            char found = fromDefinition(key);
            if (found != 0) return found;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Fall through to what is on screen.
        }
        if (key instanceof ViewGroup) {
            char found = fromText((ViewGroup) key);
            if (found != 0) return found;
        }
        return single(key.getContentDescription());
    }

    private static char fromText(ViewGroup key) {
        for (int i = 0; i < key.getChildCount(); i++) {
            View child = key.getChildAt(i);
            if (child instanceof TextView && child.getVisibility() == View.VISIBLE) {
                char found = single(((TextView) child).getText());
                if (found != 0) return found;
            }
        }
        return 0;
    }

    private static char fromDefinition(View key) throws ReflectiveOperationException {
        if (keyDefinition == null) {
            for (Class<?> c = key.getClass(); c != View.class && keyDefinition == null;
                    c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    if (field.getType().getName().endsWith("SoftKeyDef")) {
                        field.setAccessible(true);
                        keyDefinition = field;
                        break;
                    }
                }
            }
            if (keyDefinition == null) return 0;
        }
        Object definition = keyDefinition.get(key);
        return definition == null ? 0 : letterOf(definition);
    }

    /** The letter of a SoftKeyDef, or 0. */
    static char letterOf(Object definition) throws ReflectiveOperationException {
        if (labelLists == null) {
            List<Field> lists = new ArrayList<>();
            for (Field field : definition.getClass().getDeclaredFields()) {
                if (!List.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                // "i" holds the main labels in the supported versions.
                lists.add("i".equals(field.getName()) ? 0 : lists.size(), field);
            }
            labelLists = lists;
        }
        for (Field field : labelLists) {
            Object value = field.get(definition);
            if (!(value instanceof List)) continue;
            for (Object label : (List<?>) value) {
                char found = label instanceof CharSequence ? single((CharSequence) label) : 0;
                if (found != 0) return found;
            }
        }
        return 0;
    }

    static char single(CharSequence text) {
        if (text == null || text.length() != 1) return 0;
        char c = text.charAt(0);
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' ? c : 0;
    }
}
