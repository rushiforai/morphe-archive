package app.morphe.extension.vkvideo.ui;

import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime helpers injected by ExpandReadMorePatch to expand truncated titles, descriptions,
 * comments, and clips text in VK Video without altering single-line UI chrome.
 */
@SuppressWarnings("unused")
public final class ExpandReadMoreHelper {

    private static final int MAX_CACHE_ENTRIES = 1024;
    private static final ConcurrentHashMap<Integer, Boolean> SKIP_ID_CACHE = new ConcurrentHashMap<>();

    private static final String[] EXCLUDED_ID_TOKENS = {
            "button",
            "btn",
            "chip",
            "tab",
            "badge",
            "duration",
            "counter",
            "snack",
            "toast",
            "tooltip",
            "toolbar",
            "nav",
            "menu",
            "hint",
            "error",
            "action",
            "shimmer",
            "placeholder",
            "input",
            "search",
    };

    private ExpandReadMoreHelper() {
    }

    public static void expandTextView(TextView tv) {
        try {
            if (tv == null) {
                return;
            }
            if (tv.getMaxLines() != Integer.MAX_VALUE) {
                tv.setMaxLines(Integer.MAX_VALUE);
            }
            if (tv.getEllipsize() != null) {
                tv.setEllipsize(null);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void expandMultiLineTextView(TextView tv) {
        try {
            if (tv == null) {
                return;
            }
            if (tv instanceof EditText || tv instanceof Button || tv instanceof CompoundButton) {
                return;
            }
            int maxLines = tv.getMaxLines();
            if (maxLines < 2 || maxLines == Integer.MAX_VALUE) {
                return;
            }
            ViewGroup.LayoutParams lp = tv.getLayoutParams();
            if (lp != null && lp.height > 0) {
                return;
            }
            int id = tv.getId();
            if (id != View.NO_ID && shouldSkipId(tv, id)) {
                return;
            }
            tv.setMaxLines(Integer.MAX_VALUE);
            if (tv.getEllipsize() != null) {
                tv.setEllipsize(null);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean shouldSkipId(TextView tv, int id) {
        Boolean cached = SKIP_ID_CACHE.get(id);
        if (cached != null) {
            return cached;
        }
        boolean skip = false;
        try {
            Resources res = tv.getResources();
            if (res != null) {
                String entryName = res.getResourceEntryName(id);
                if (entryName != null) {
                    String lower = entryName.toLowerCase(java.util.Locale.ROOT);
                    for (String token : EXCLUDED_ID_TOKENS) {
                        if (lower.contains(token)) {
                            skip = true;
                            break;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        if (SKIP_ID_CACHE.size() < MAX_CACHE_ENTRIES) {
            SKIP_ID_CACHE.put(id, skip);
        }
        return skip;
    }
}
