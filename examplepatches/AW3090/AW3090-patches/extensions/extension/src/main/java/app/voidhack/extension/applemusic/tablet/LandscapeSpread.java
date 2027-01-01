package app.voidhack.extension.applemusic.tablet;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Phone landscape player: spreads the title, seek bar and buttons up the right column, as on iOS,
 * instead of leaving them packed at the bottom. The title lines up with the top of the artwork.
 */
final class LandscapeSpread {
    private static final Map<View, Integer> BASE = new WeakHashMap<>();
    private static final Map<View, Integer> ADDED = new WeakHashMap<>();

    private LandscapeSpread() {}

    static void apply(View host) {
        if (!LandscapeLyricsPreview.isPhonePreview(host)) return;
        visit(host);
    }

    // Each player page is its own fragment view. Every page is handled once per pass.
    private static void visit(View view) {
        if (!(view instanceof ViewGroup group)) return;
        int preview = id(group, "voidhack_landscape_lyrics");
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            if (preview != 0 && child.getId() == preview) {
                spread(group);
                // Positions are only meaningful once the new margins have been laid out.
                if (!group.isLayoutRequested()) align(group);
            }
            else visit(child);
        }
    }

    private static void spread(ViewGroup page) {
        // Positions are stale until the margins set by an earlier pass have been laid out.
        if (page.isLayoutRequested()) return;
        View title = named(page, "title");
        View subtitle = named(page, "subtitle");
        if (title == null || subtitle == null || page.getHeight() == 0 || title.getHeight() == 0
                || page.getWidth() <= page.getHeight()) return;
        View artwork = named(page, "artwork_container");
        if (artwork == null || artwork.getHeight() == 0) return;
        int[] titleAt = new int[2];
        int[] artworkAt = new int[2];
        title.getLocationInWindow(titleAt);
        artwork.getLocationInWindow(artworkAt);
        int previous = ADDED.getOrDefault(page, 0);
        int free = titleAt[1] - artworkAt[1];
        int extra = Math.max(0, Math.min(previous + free, Math.round(page.getHeight() * 0.6f)));
        if (Math.abs(extra - previous) <= 2) return;
        ADDED.put(page, extra);
        // Gaps: under the artist, above the transport buttons, above the bottom row.
        margin(subtitle, false, Math.round(extra * 0.25f));
        for (String id : new String[] {"play_pause", "previous_rewind", "next_fast_forward"}) {
            margin(named(page, id), true, Math.round(extra * 0.40f));
        }
        // The cast button hangs off the lyrics button and follows it.
        for (String id : new String[] {"player_lyrics", "player_queue"}) {
            margin(named(page, id), true, Math.round(extra * 0.35f));
        }
    }

    private static final float TRANSPORT_SCALE = 1.5f;
    /** Nút lùi và tiến được đẩy ra xa nút phát thêm chừng này, tính theo bề rộng thanh tua. */
    private static final float TRANSPORT_SPREAD = 0.1f;

    /** Title and bottom buttons end where the seek bar ends, the buttons on one line. */
    private static void align(ViewGroup page) {
        for (String id : new String[] {"play_pause", "previous_rewind", "next_fast_forward"}) {
            View button = named(page, id);
            if (button != null && button.getScaleX() != TRANSPORT_SCALE) {
                button.setScaleX(TRANSPORT_SCALE);
                button.setScaleY(TRANSPORT_SCALE);
            }
        }
        View seek = named(page, "seek_bar_controls");
        if (seek == null || seek.getWidth() == 0) return;
        View bar = progress(seek);
        View edge = bar != null && bar.getWidth() > 0 ? bar : seek;
        float left = x(edge) + edge.getPaddingLeft();
        float right = x(edge) + edge.getWidth() - edge.getPaddingRight();

        View play = named(page, "play_pause");
        for (String id : new String[] {"previous_rewind", "next_fast_forward"}) {
            View button = named(page, id);
            if (button == null || play == null || button.getWidth() == 0) continue;
            float side = Math.signum(x(button) + button.getWidth() / 2f - x(play) - play.getWidth() / 2f);
            button.setTranslationX(side * (right - left) * TRANSPORT_SPREAD);
        }

        for (String id : new String[] {"title", "subtitle"}) {
            View text = named(page, id);
            if (text != null && text.getWidth() > 0) {
                text.setTranslationX(left - (x(text) + text.getPaddingLeft()));
            }
        }
        lowerTitleRow(page);

        View translations = visible(page, "voidhack_translations_button", "translations_button");
        View sing = visible(page, "voidhack_sing_slot", "vocal_ctrl");
        View cast = named(page, "media_route_button");
        // The music effect patch adds FX, and a stand-in for the cast button while the app hides it.
        View effects = page.findViewWithTag("voidhack_reverb");
        View ghost = page.findViewWithTag("voidhack_cast_ghost");
        if (ghost != null && (cast == null || cast.getVisibility() != View.VISIBLE || cast.getWidth() == 0)) {
            cast = ghost;
        }
        View lyrics = named(page, "player_lyrics");
        View queue = named(page, "player_queue");
        View[] row = effects == null
                ? new View[] {translations, lyrics, cast, queue, sing}
                : new View[] {translations, lyrics, effects, cast, queue, sing};
        View anchor = translations != null ? translations : named(page, "player_lyrics");
        // The lyrics button is laid out below the transport buttons, so it sets the line.
        View line = named(page, "player_lyrics");
        if (anchor == null || line == null || line.getHeight() == 0) return;
        // Half of the box drawn by the outer buttons.
        float half = anchor.getWidth() / 2f - anchor.getPaddingLeft();
        float first = left + half;
        float step = (right - half - first) / (row.length - 1);
        float middle = y(line) + line.getHeight() / 2f;
        for (int i = 0; i < row.length; i++) {
            View button = row[i];
            if (button == null || button.getWidth() == 0) continue;
            float centerX = button.getWidth() / 2f, centerY = button.getHeight() / 2f;
            // Khung Sing cao và rộng để chứa thanh trượt, còn nút nằm ở góc dưới bên phải của khung:
            // phải căn theo chính nút đó, không theo giữa khung.
            if (button == sing && button instanceof ViewGroup slot && slot.getChildCount() > 0) {
                View knob = slot.getChildAt(0);
                float size = Math.min(knob.getWidth(), knob.getHeight());
                if (size > 0) {
                    centerX = knob.getRight() - size / 2f;
                    centerY = knob.getBottom() - size / 2f;
                }
            }
            button.setTranslationX(first + step * i - (x(button) + centerX));
            button.setTranslationY(middle - (y(button) + centerY));
        }
    }

    /** Tên bài, nghệ sĩ và hai nút cạnh đó được hạ thấp hơn thanh trạng thái. */
    private static final float TITLE_DROP_DP = 16f;

    private static void lowerTitleRow(ViewGroup page) {
        View title = named(page, "title");
        View subtitle = named(page, "subtitle");
        if (title == null || subtitle == null || title.getHeight() == 0) return;
        float d = page.getResources().getDisplayMetrics().density;
        float top = y(title) - 12 * d;
        float bottom = y(subtitle) + subtitle.getHeight() + 12 * d;
        title.setTranslationY(TITLE_DROP_DP * d);
        subtitle.setTranslationY(TITLE_DROP_DP * d);
        lowerButtons(page, top, bottom, x(title) + title.getTranslationX(), TITLE_DROP_DP * d, 64 * d);
    }

    private static void lowerButtons(ViewGroup group, float top, float bottom, float left, float drop, float max) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            float center = y(child) + child.getHeight() / 2f;
            boolean button = child.isClickable() || child instanceof android.widget.ImageView;
            if (button && child.getWidth() > 0 && child.getWidth() <= max && child.getHeight() <= max
                    && center >= top && center <= bottom && x(child) >= left) {
                child.setTranslationY(drop);
            } else if (child instanceof ViewGroup inner) {
                lowerButtons(inner, top, bottom, left, drop, max);
            }
        }
    }

    private static View visible(View root, String name, String fallback) {
        View view = named(root, name);
        if (view == null || view.getVisibility() == View.GONE || view.getWidth() == 0) {
            view = named(root, fallback);
        }
        return view == null || view.getVisibility() == View.GONE || view.getWidth() == 0 ? null : view;
    }

    private static View progress(View view) {
        if (view instanceof android.widget.ProgressBar) return view;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = progress(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    // Positions in the window before this class moved anything.
    private static float x(View view) {
        int[] at = new int[2];
        view.getLocationInWindow(at);
        return at[0] - view.getTranslationX();
    }

    private static float y(View view) {
        int[] at = new int[2];
        view.getLocationInWindow(at);
        return at[1] - view.getTranslationY();
    }

    private static void margin(View view, boolean top, int add) {
        if (view == null || !(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams params)) return;
        Integer base = BASE.get(view);
        if (base == null) {
            base = top ? params.topMargin : params.bottomMargin;
            BASE.put(view, base);
        }
        if (top) params.topMargin = base + add;
        else params.bottomMargin = base + add;
        view.setLayoutParams(params);
    }

    private static View named(View root, String name) {
        int id = id(root, name);
        return id == 0 ? null : root.findViewById(id);
    }

    private static int id(View root, String name) {
        Context context = root.getContext();
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }
}
