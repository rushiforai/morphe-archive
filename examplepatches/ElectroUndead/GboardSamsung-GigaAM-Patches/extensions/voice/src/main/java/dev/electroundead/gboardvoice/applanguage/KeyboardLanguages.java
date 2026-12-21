package dev.electroundead.gboardvoice.applanguage;

import android.content.Context;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Finds the keyboard languages (subtypes) Gboard has enabled on this phone. */
final class KeyboardLanguages {
    private KeyboardLanguages() {
    }

    /** "en-US", "ar-SA"... Empty when the subtype has no language. */
    static String tagOf(InputMethodSubtype subtype) {
        if (subtype == null) {
            return "";
        }
        String tag = subtype.getLanguageTag();
        if (tag == null || tag.isEmpty()) {
            String locale = subtype.getLocale();
            tag = locale == null ? "" : locale.replace('_', '-');
        }
        return tag;
    }

    static boolean isKeyboard(InputMethodSubtype subtype) {
        String mode = subtype.getMode();
        return mode == null || mode.isEmpty() || "keyboard".equals(mode);
    }

    private static String primary(String tag) {
        int dash = tag.indexOf('-');
        String language = dash < 0 ? tag : tag.substring(0, dash);
        return language.toLowerCase(Locale.ROOT);
    }

    /** Same language (en-US and en-GB count as the same). */
    static boolean sameLanguage(String a, String b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) {
            return false;
        }
        return primary(a).equals(primary(b));
    }

    static InputMethodInfo findSelf(Context context) {
        InputMethodManager imm =
                (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm == null) {
            return null;
        }
        List<InputMethodInfo> enabled = imm.getEnabledInputMethodList();
        if (enabled == null) {
            return null;
        }
        for (InputMethodInfo info : enabled) {
            if (context.getPackageName().equals(info.getPackageName())) {
                return info;
            }
        }
        return null;
    }

    /** The keyboard subtypes of Gboard that are enabled, in Gboard's own order. */
    static List<InputMethodSubtype> enabledKeyboards(Context context) {
        List<InputMethodSubtype> out = new ArrayList<>();
        InputMethodManager imm =
                (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        InputMethodInfo self = findSelf(context);
        if (imm == null || self == null) {
            return out;
        }
        List<InputMethodSubtype> all = imm.getEnabledInputMethodSubtypeList(self, true);
        if (all != null) {
            for (InputMethodSubtype subtype : all) {
                if (isKeyboard(subtype) && !tagOf(subtype).isEmpty()) {
                    out.add(subtype);
                }
            }
        }
        return out;
    }

    /** The enabled keyboard for a language tag: the exact tag first, then the same language. */
    static InputMethodSubtype find(Context context, String wantedTag) {
        List<InputMethodSubtype> keyboards = enabledKeyboards(context);
        for (InputMethodSubtype subtype : keyboards) {
            if (tagOf(subtype).equalsIgnoreCase(wantedTag)) {
                return subtype;
            }
        }
        for (InputMethodSubtype subtype : keyboards) {
            if (sameLanguage(tagOf(subtype), wantedTag)) {
                return subtype;
            }
        }
        return null;
    }
}
