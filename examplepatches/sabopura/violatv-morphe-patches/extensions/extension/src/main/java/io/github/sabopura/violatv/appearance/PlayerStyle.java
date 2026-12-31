package io.github.sabopura.violatv.appearance;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;

import io.github.sabopura.violatv.core.ByIdentity;

/** Nocturne surfaces. Keep Twitch's own icon, touch target, accessibility and changing player state. */
public final class PlayerStyle {
    static final int FACE = 0xDB161820;
    static final int RIM = 0x38FFFFFF;
    static final int AMBER = 0xFFFBBF24;
    private static final String[] BUTTONS = {"back_button", "settings_button", "violatv_danmaku_button",
            "play_pause_button", "mute_button", "rotate_button", "share_button", "cast_button"};
    private static final ByIdentity<Boolean> STYLED = new ByIdentity<>();

    private PlayerStyle() {
    }

    static View find(View root, String name) {
        int id = StageColors.id(root.getContext(), "id", name);
        return id == 0 ? null : root.findViewById(id);
    }

    public static GradientDrawable search(android.content.Context context) {
        StageColors colors = new StageColors(context);
        float d = context.getResources().getDisplayMetrics().density;
        return face(colors.face, StageColors.mix(colors.face, colors.text, .16f), 24 * d, d);
    }

    public static GradientDrawable overlay(float density) {
        return face(0xEE101218, RIM, 28 * density, density);
    }

    static GradientDrawable face(int fill, int edge, float radius, float density) {
        GradientDrawable shape = StageScale.round(fill, radius);
        shape.setStroke(Math.max(1, Math.round(density)), edge);
        return shape;
    }

    /** Called from Nocturne's existing layout walk, including when Twitch inflates the controls late. */
    static void finish(ViewGroup root, boolean video) {
        if (STYLED.get(root) != null) return;
        float d = root.getResources().getDisplayMetrics().density;
        if (video) {
            if (find(root, "settings_button") == null) return;
            for (String name : BUTTONS) {
                View button = find(root, name);
                if (button == null) continue;
                int inset = Math.round(("play_pause_button".equals(name) ? 7 : 4) * d);
                int left = button.getPaddingLeft(), top = button.getPaddingTop();
                int right = button.getPaddingRight(), bottom = button.getPaddingBottom();
                button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x55FFFFFF),
                        new InsetDrawable(face(FACE, RIM, 40 * d, d), inset), null));
                if ("play_pause_button".equals(name)) {
                    int pad = Math.round(18 * d);
                    button.setPadding(pad, pad, pad, pad);
                } else button.setPadding(left, top, right, bottom);
            }
            // Both counters have fixed widths. A backdrop must not take space from a long live time.
            for (String name : new String[]{"stream_uptime_label", "stream_stats_text"}) {
                View label = find(root, name);
                if (label != null) label.setBackground(StageScale.round(0xD0101218, 10 * d));
            }
        } else {
            StageColors colors = new StageColors(root.getContext());
            root.setBackgroundColor(colors.sheet);
            View settings = find(root, "view_chat_settings");
            if (settings != null) {
                settings.setBackground(new RippleDrawable(ColorStateList.valueOf(colors.accent),
                        face(colors.face, StageColors.mix(colors.face, colors.text, .16f), 24 * d, d), null));
                ChatSheet.watch(root.getRootView());
            }
        }
        STYLED.put(root, true);
    }
}
