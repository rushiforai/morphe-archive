package app.packpatches.extension.deliveries;

import java.text.Collator;
import java.util.Locale;

@SuppressWarnings("unused")
public final class CategorySortPatch {
    private CategorySortPatch() {
    }

    /**
     * Compares category names in the language's alphabetical order: the app compared character codes,
     * which put accented letters (É) after Z.
     */
    public static int compare(String name, String other) {
        return compare(name, other, Locale.getDefault());
    }

    static int compare(String name, String other, Locale locale) {
        return Collator.getInstance(locale).compare(name, other);
    }
}
