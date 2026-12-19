package app.larptok.extension.custom;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;

/**
 * The feed's right-hand buttons in your own order. TikTok stacks them in a vertical LinearLayout;
 * they keep their place in it, and each one is only moved on screen (translationY) to where the
 * chosen order puts it, so TikTok's own code never sees a change. Taps follow the moved button.
 */
@SuppressWarnings("unused")
public final class RailOrder {
    public static final String KEY = "rail_order";
    /** TikTok's order, and the Hub's names for the buttons. */
    public static final String[] DEFAULT = {"avatar", "like", "comment", "save", "share"};
    public static final String[] LABELS = {"Profilbild & Folgen", "Like", "Kommentare", "Speichern", "Teilen"};

    /** The resource name of a view inside each button's slot, on TikTok 47.4.3. */
    private static final String[][] MARKERS = {
            {"avatar", "i_t"}, {"comment", "eq2"}, {"save", "i9a"}, {"share", "w_s"}, {"like", "g8m"},
    };

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<ViewGroup, Boolean> RAILS = new WeakHashMap<ViewGroup, Boolean>();
    private static int[] markerIds;

    private RailOrder() {
    }

    /** The order as stored, always all five buttons. */
    public static List<String> order() {
        String raw = LarptokSettings.getString(KEY, null);
        List<String> order = new ArrayList<String>();
        if (raw != null) {
            for (String item : raw.split(",")) {
                if (Arrays.asList(DEFAULT).contains(item) && !order.contains(item)) order.add(item);
            }
        }
        for (String item : DEFAULT) if (!order.contains(item)) order.add(item);
        return order;
    }

    public static void setOrder(List<String> order) {
        StringBuilder text = new StringBuilder();
        for (String item : order) {
            if (text.length() > 0) text.append(',');
            text.append(item);
        }
        LarptokSettings.setString(KEY, text.toString());
        changed();
    }

    public static void changed() {
        List<ViewGroup> rails;
        synchronized (RAILS) {
            rails = new ArrayList<ViewGroup>(RAILS.keySet());
        }
        for (ViewGroup rail : rails) apply(rail);
    }

    /**
     * A rail button's view was created (VideoDiggAssem, VideoCommentAssem, VideoShareAssem). It
     * has no parent yet, so the rail is looked for once the view is attached to the window.
     */
    public static void slot(final View content) {
        if (content == null) return;
        content.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                track(view);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
            }
        });
        if (content.isAttachedToWindow()) track(content);
    }

    private static void track(final View content) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    ViewGroup rail = findRail(content);
                    if (rail == null) return;
                    boolean known;
                    synchronized (RAILS) {
                        known = RAILS.put(rail, Boolean.TRUE) != null;
                    }
                    if (!known) {
                        rail.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                            @Override
                            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                                apply((ViewGroup) v);
                            }
                        });
                    }
                    apply(rail);
                } catch (Throwable t) {
                    LarptokLog.e("Could not find the feed buttons", t);
                }
            }
        });
    }

    private static ViewGroup findRail(View content) {
        View at = content;
        for (int depth = 0; depth < 6 && at.getParent() instanceof ViewGroup; depth++) {
            ViewGroup parent = (ViewGroup) at.getParent();
            if (parent instanceof LinearLayout && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL
                    && parent.getChildCount() >= 4) {
                return parent;
            }
            at = parent;
        }
        return null;
    }

    private static final class Slot {
        final View view;
        final String kind;
        final int top;
        final int pitch;

        Slot(View view, String kind, int top, int pitch) {
            this.view = view;
            this.kind = kind;
            this.top = top;
            this.pitch = pitch;
        }
    }

    /** Moves the rail's buttons to the chosen order; TikTok's order leaves them where they are. */
    static void apply(ViewGroup rail) {
        try {
            final List<String> order = order();
            boolean tiktok = order.equals(Arrays.asList(DEFAULT));
            List<Slot> slots = new ArrayList<Slot>();
            int lastIndex = -1;
            boolean contiguous = true;
            for (int i = 0; i < rail.getChildCount(); i++) {
                View child = rail.getChildAt(i);
                String kind = kindOf(child);
                if (kind == null) {
                    if (!slots.isEmpty() && child.getVisibility() != View.GONE) lastIndex = -2; // A gap.
                    continue;
                }
                if (child.getVisibility() == View.GONE) {
                    child.setTranslationY(0);
                    continue;
                }
                if (lastIndex == -2) contiguous = false;
                lastIndex = i;
                int marginTop = 0;
                int marginBottom = 0;
                if (child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    marginTop = ((ViewGroup.MarginLayoutParams) child.getLayoutParams()).topMargin;
                    marginBottom = ((ViewGroup.MarginLayoutParams) child.getLayoutParams()).bottomMargin;
                }
                slots.add(new Slot(child, kind, child.getTop() - marginTop,
                        child.getHeight() + marginTop + marginBottom));
            }
            if (tiktok || !contiguous || slots.size() < 2) {
                for (Slot slot : slots) slot.view.setTranslationY(0);
                return;
            }
            int top = slots.get(0).top;
            List<Slot> sorted = new ArrayList<Slot>(slots);
            Collections.sort(sorted, new Comparator<Slot>() {
                @Override
                public int compare(Slot a, Slot b) {
                    return order.indexOf(a.kind) - order.indexOf(b.kind);
                }
            });
            int y = top;
            for (Slot slot : sorted) {
                float shift = y - slot.top;
                if (slot.view.getTranslationY() != shift) slot.view.setTranslationY(shift);
                y += slot.pitch;
            }
        } catch (Throwable t) {
            LarptokLog.e("Could not reorder the feed buttons", t);
        }
    }

    /** Which button a rail child is, by the id of a view inside it; null for anything else. */
    private static String kindOf(View child) {
        int[] ids = ids(child);
        if (ids == null) return null;
        for (int m = 0; m < MARKERS.length; m++) {
            int id = ids[m];
            if (id == 0) continue;
            if (child.getId() == id || child.findViewById(id) != null) {
                // The share slot's button reuses the like button's id, so share is checked first.
                return MARKERS[m][0];
            }
        }
        return null;
    }

    private static int[] ids(View view) {
        if (markerIds == null) {
            int[] ids = new int[MARKERS.length];
            String pkg = view.getContext().getPackageName();
            for (int m = 0; m < MARKERS.length; m++) {
                ids[m] = view.getResources().getIdentifier(MARKERS[m][1], "id", pkg);
            }
            markerIds = ids;
        }
        return markerIds;
    }
}
