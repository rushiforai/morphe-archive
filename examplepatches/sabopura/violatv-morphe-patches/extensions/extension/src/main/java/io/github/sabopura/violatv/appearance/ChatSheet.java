package io.github.sabopura.violatv.appearance;

import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inspector.WindowInspector;

import io.github.sabopura.violatv.core.ByIdentity;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/** Chat settings live in a separate dialog. Leave its Compose controls, scrolling and input to Twitch. */
final class ChatSheet {
    private static final ByIdentity<Boolean> SEEN = new ByIdentity<>();

    private ChatSheet() {
    }

    static void watch(View decor) {
        if (android.os.Build.VERSION.SDK_INT < 29 || SEEN.get(decor) != null) return;
        decor.getViewTreeObserver().addOnWindowFocusChangeListener(ChatSheet::focus);
        SEEN.put(decor, true);
    }

    @android.annotation.TargetApi(29)
    static void focus(boolean focused) {
        try {
            if (focused || !Nocturne.laid()) return;
            for (View root : WindowInspector.getGlobalWindowViews()) {
                View panel = PlayerStyle.find(root, "design_bottom_sheet");
                if (!(panel instanceof ViewGroup) || SEEN.get(panel) != null) continue;
                int tag = StageColors.id(root.getContext(), "id", "fragment_container_view_tag");
                if (tag == 0) continue;
                ViewGroup group = (ViewGroup) panel;
                for (int i = 0; i < group.getChildCount(); i++) {
                    View content = group.getChildAt(i);
                    Object owner = content.getTag(tag);
                    if (owner != null && owner.getClass().getName().equals(
                            "tv.twitch.android.shared.chat.settings.entry.ChatSettingsFragment")) {
                        style(group);
                        break;
                    }
                }
            }
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_NOCTURNE, error);
        }
    }

    static void style(ViewGroup panel) {
        StageColors colors = new StageColors(panel.getContext());
        float d = panel.getResources().getDisplayMetrics().density;
        int face = colors.base;
        int line = StageColors.mix(face, colors.text, .17f);
        GradientDrawable frame = StageScale.round(face, 26 * d);
        GradientDrawable grip = StageScale.round(StageColors.mix(face, colors.text, .38f), 2 * d);
        grip.setSize(Math.round(36 * d), Math.round(4 * d));
        LayerDrawable layers = new LayerDrawable(new android.graphics.drawable.Drawable[]{frame, grip});
        layers.setLayerGravity(1, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        layers.setLayerInsetTop(1, Math.round(9 * d));
        int left = panel.getPaddingLeft(), right = panel.getPaddingRight();
        int before = panel.getPaddingTop(), after = panel.getPaddingBottom();
        panel.setBackground(layers);
        // Compose paints to the edges. Draw the only outline over it, at the sheet's perimeter.
        panel.setForeground(PlayerStyle.face(0, line, 26 * d, d));
        // One edge around the whole sheet. Keep Twitch's insets and leave its Compose content untouched.
        panel.setPadding(left, before + Math.round(20 * d), right, after);
        panel.setClipToOutline(true);
        SEEN.put(panel, true);
    }
}
