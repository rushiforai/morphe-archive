package app.jofslash.extension.youtubekids;

import android.view.View;
import android.view.ViewGroup;

/**
 * Hides a view in a list for good, and shows it again when the list reuses it for something else.
 * A list measures its items whatever their visibility, so the size goes to 0 as well.
 */
final class Hide {
    private static final int TAG_KEY = 0x6a6f6601; // "jof" + 1, an id no resource uses
    private Hide() {
    }

    /** The original width and height of a hidden view. */
    private static final class Size {
        final int width;
        final int height;
        final int visibility;

        Size(int width, int height, int visibility) {
            this.width = width;
            this.height = height;
            this.visibility = visibility;
        }
    }

    static void set(View view, boolean hide) {
        if (view == null) return;
        Object tag = view.getTag(TAG_KEY);
        if (hide) {
            if (tag != null) return;
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params == null) {
                // Not in a list yet: the list gives it its layout params when it adds it.
                view.setTag(TAG_KEY, new Size(Integer.MIN_VALUE, Integer.MIN_VALUE, view.getVisibility()));
                view.setVisibility(View.GONE);
                view.post(() -> {
                    ViewGroup.LayoutParams later = view.getLayoutParams();
                    if (later != null && view.getTag(TAG_KEY) != null) {
                        view.setTag(TAG_KEY, new Size(later.width, later.height, View.VISIBLE));
                        later.width = 0;
                        later.height = 0;
                        view.setLayoutParams(later);
                    }
                });
                return;
            }
            view.setTag(TAG_KEY, new Size(params.width, params.height, view.getVisibility()));
            params.width = 0;
            params.height = 0;
            view.setLayoutParams(params);
            view.setVisibility(View.GONE);
        } else {
            if (!(tag instanceof Size)) return;
            Size size = (Size) tag;
            view.setTag(TAG_KEY, null);
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params != null && size.width != Integer.MIN_VALUE) {
                params.width = size.width;
                params.height = size.height;
                view.setLayoutParams(params);
            }
            view.setVisibility(size.visibility == View.GONE ? View.VISIBLE : size.visibility);
        }
    }

    /** Words separated by commas or new lines, trimmed and lower case, empty ones left out. */
    static String[] words(String option) {
        if (option == null) return new String[0];
        String[] parts = option.split("[,\\n]");
        java.util.ArrayList<String> words = new java.util.ArrayList<>();
        for (String part : parts) {
            String word = part.trim().toLowerCase(java.util.Locale.ROOT);
            if (!word.isEmpty()) words.add(word);
        }
        return words.toArray(new String[0]);
    }
}
