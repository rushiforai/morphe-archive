package app.template.extension;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.IdentityHashMap;
import java.util.Map;

/** Keeps the episode area reserved for a known TV show before the native season adapter has populated it. */
final class DetailsLayout {
    private static final String[] LOWER = {
            "video_info_cast_and_crew_text", "video_info_actors_text", "video_info_actors_recycler",
            "video_info_director_text", "video_info_director", "video_info_writer_text",
            "video_info_writer", "video_info_show_comments_button", "video_info_related"
    };
    private final View root;
    private final Slot heading, tabs, pager;
    private final Map<View, Float> concealed = new IdentityHashMap<>();
    private final long deadline = android.os.SystemClock.uptimeMillis() + 1400L;
    private boolean scheduled;
    private boolean known;

    DetailsLayout(View root) {
        this.root = root;
        heading = new Slot(byName("video_info_episodes_txt"));
        tabs = new Slot(byName("tabLayout"));
        pager = new Slot(byName("video_info_seasons_view_pager"));
    }

    boolean apply(TmdbImages.Media media) {
        boolean changed = false;
        if (media != null) known = true;
        if (!known && android.os.SystemClock.uptimeMillis() < deadline) {
            // Until movie/TV identity is known, don't show cast in the wrong place. The hero
            // remains visible; on a failure we fail open, rather than hide the page forever.
            for (String id : LOWER) {
                View v = byName(id);
                if (v == null || concealed.containsKey(v)) continue;
                concealed.put(v, v.getAlpha());
                v.setAlpha(0f);
            }
            if (!scheduled) {
                scheduled = true;
                root.postDelayed(new Runnable() {
                    @Override public void run() { root.invalidate(); }
                }, 1400L);
            }
        } else if (!concealed.isEmpty()) {
            for (Map.Entry<View, Float> e : concealed.entrySet()) e.getKey().setAlpha(e.getValue());
            concealed.clear();
        }
        if (media == null) return changed;
        if (media.tv) {
            int headerHeight = dp(24);
            if (heading.view instanceof TextView) {
                TextView t = (TextView) heading.view;
                headerHeight = Math.max(headerHeight, t.getLineHeight() + t.getCompoundPaddingTop()
                        + t.getCompoundPaddingBottom());
            }
            // The existing episode card is 152dp + 8dp gap + >=26dp text/actions + 16dp margins.
            // Its season page also contains a native View All button or a header. Keep that room.
            int fontExtra = Math.max(0, Math.round(24f * (root.getResources().getConfiguration().fontScale - 1f)));
            if (SeasonSelector.available(root)) {
                // The old heading becomes the new single rounded control. Keeping the original
                // TabLayout as a zero-height hidden anchor preserves its native pager mediator.
                changed |= heading.reserve(dp(42 + fontExtra));
                changed |= tabs.hide();
                changed |= SeasonSelector.show(root);
            } else {
                changed |= SeasonSelector.restore(root);
                changed |= heading.reserve(headerHeight);
                changed |= tabs.reveal();
                changed |= tabs.reserve(dp(48 + fontExtra));
            }
            changed |= pager.reserve(dp(266 + fontExtra * 2 + Math.max(0,Appearance85.scale(152,Preferences84.Option.EPISODE)-152)));
        } else {
            changed |= SeasonSelector.restore(root);
            changed |= heading.restore();
            changed |= tabs.restore();
            changed |= pager.restore();
        }
        return changed;
    }

    private View byName(String name) {
        Context c = root.getContext();
        int id = c.getResources().getIdentifier(name, "id", c.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private int dp(int value) {
        return Math.round(value * root.getResources().getDisplayMetrics().density);
    }

    private static final class Slot {
        final View view;
        int previousHeight;
        boolean reserved, forcedInvisible, hidden, wasVisible;
        Slot(View view) { this.view = view; }

        boolean reserve(int height) {
            if (view == null) return false;
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp == null) return false;
            if (!reserved) {
                previousHeight = lp.height;
                reserved = true;
            }
            boolean changed = false;
            if (lp.height != height) {
                lp.height = height;
                view.setLayoutParams(lp);
                changed = true;
            }
            // Preserve native VISIBLE/INVISIBLE state. Only prevent GONE from collapsing the
            // row. The original binding still decides when data should actually be visible.
            if (view.getVisibility() == View.GONE) {
                view.setVisibility(View.INVISIBLE);
                forcedInvisible = true;
                changed = true;
            } else if (view.getVisibility() == View.VISIBLE) {
                forcedInvisible = false;
            }
            return changed;
        }

        boolean hide() {
            if (view == null) return false;
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp == null) return false;
            if (!reserved) { previousHeight = lp.height; reserved = true; }
            if (!hidden) { hidden = true; wasVisible = false; }
            boolean changed = false;
            if (view.getVisibility() == View.VISIBLE) wasVisible = true;
            if (view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
                changed = true;
            }
            if (lp.height != 0) {
                lp.height = 0;
                view.setLayoutParams(lp);
                changed = true;
            }
            return changed;
        }

        boolean reveal() {
            if (!hidden || view == null) return false;
            hidden = false;
            if (wasVisible && view.getVisibility() == View.GONE) {
                view.setVisibility(View.VISIBLE);
                wasVisible = false;
                return true;
            }
            wasVisible = false;
            return false;
        }

        boolean restore() {
            if (view == null || !reserved) return false;
            hidden = false;
            wasVisible = false;
            reserved = false;
            boolean changed = false;
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp != null && lp.height != previousHeight) {
                lp.height = previousHeight;
                view.setLayoutParams(lp);
                changed = true;
            }
            if (forcedInvisible && view.getVisibility() == View.INVISIBLE) {
                view.setVisibility(View.GONE);
                changed = true;
            }
            forcedInvisible = false;
            return changed;
        }
    }
}
