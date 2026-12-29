package app.voidhack.extension.applemusic.tablet;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import java.lang.reflect.Method;

/** Configures an embedded native PlayerLyricsViewFragment for the landscape phone preview pane. */
public final class LandscapeLyricsPreview {
    public static final String TAG = "voidhack_landscape_lyrics";
    public static final String PREVIEW_ARG = "voidhack_preview";

    private static final String[] CHROME_IDS = {
            "current_player_item",
            "video_surface",
            "controls",
            "controls_tap_target",
            "translations_button",
            "vocal_ctrl",
            "vocal_ctrl_drag_limits",
            "va_bubble_tip",
            "translations_bubble_tip",
            "no_lyrics_available_message",
            "voidhack_split_lyrics_footer",
    };

    private static final String[] DYNAMIC_CHROME_IDS = {
            "translations_button",
            "translations_bubble_tip",
            "vocal_ctrl",
            "vocal_ctrl_drag_limits",
            "va_bubble_tip",
            "no_lyrics_available_message",
            "loading_progress",
    };

    public interface Host {
        void voidhackRelayoutPreview();
    }

    private LandscapeLyricsPreview() {}

    public static boolean isPhonePreview(View container) {
        // A tablet's pop-up can inflate the compact phone layout.
        WindowManager windows = container.getContext().getSystemService(WindowManager.class);
        Rect display = windows.getMaximumWindowMetrics().getBounds();
        float density = container.getResources().getDisplayMetrics().density;
        return Math.min(display.width(), display.height()) / density < 600;
    }

    public static Bundle previewArgs() {
        Bundle args = new Bundle();
        args.putBoolean(PREVIEW_ARG, true);
        return args;
    }

    public static boolean isPreview(Bundle args) {
        return args != null && args.getBoolean(PREVIEW_ARG, false);
    }

    /** Null-safe unboxing for PlayerLyricsViewModel LiveData<Boolean> before first emission. */
    public static boolean isTrue(Boolean value) {
        return Boolean.TRUE.equals(value);
    }

    public static int dp(View view, float dp) {
        if (view == null) return 0;
        return Math.round(dp * view.getResources().getDisplayMetrics().density);
    }

    public static void configureView(View root, Host host) {
        if (root == null) return;
        ViewGroup.LayoutParams lp = root.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams mlp) {
            mlp.topMargin = 0;
            mlp.bottomMargin = 0;
            mlp.setMarginStart(0);
            mlp.setMarginEnd(0);
            root.setLayoutParams(mlp);
        }

        View divider = namedView(root, "artwork_guideline_end");
        if (divider != null) {
            try {
                Method setPercent = divider.getClass().getMethod("setGuidelinePercent", float.class);
                setPercent.invoke(divider, 0.0f);
            } catch (Throwable ignored) {
            }
        }

        for (String id : CHROME_IDS) {
            View child = namedView(root, id);
            if (child != null) child.setVisibility(View.GONE);
        }
        View footer = namedView(root, "voidhack_split_lyrics_footer");
        if (footer != null) footer.setMinimumHeight(0);

        View loading = namedView(root, "loading_progress");
        if (loading != null) {
            loading.setVisibility(View.GONE);
            loading.setAlpha(0f);
            loading.setClickable(false);
            loading.setFocusable(false);
        }

        View gradients = namedView(root, "recycler_view_gradients");
        if (gradients != null) {
            ViewGroup.LayoutParams glp = gradients.getLayoutParams();
            if (glp instanceof ViewGroup.MarginLayoutParams gmlp) {
                gmlp.topMargin = 0;
                gmlp.bottomMargin = 0;
                gmlp.setMarginStart(0);
                gmlp.setMarginEnd(0);
                gradients.setLayoutParams(gmlp);
            }
            if (gradients instanceof ViewGroup group) {
                group.setClipChildren(true);
                group.setClipToPadding(true);
            }
        }

        View list = namedView(root, "lyrics_main_content");
        if (list != null) {
            list.setVerticalFadingEdgeEnabled(true);
            list.setFadingEdgeLength(dp(root, 12f));
            list.setVerticalScrollBarEnabled(false);
            list.setOverScrollMode(View.OVER_SCROLL_NEVER);
            ViewGroup.LayoutParams llp = list.getLayoutParams();
            if (llp instanceof ViewGroup.MarginLayoutParams lmlp) {
                // Align lyric text (20dp line margin + 12dp text padding) flush with title (20dp).
                lmlp.setMarginStart(-dp(root, 12f));
                lmlp.setMarginEnd(0);
                list.setLayoutParams(lmlp);
            }
        }

        if (host != null) {
            root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                private int lastHeight;

                @Override
                public void onLayoutChange(
                        View v, int l, int t, int r, int b, int ol, int ot, int or2, int ob) {
                    int h = b - t;
                    if (h > 0 && h != lastHeight) {
                        lastHeight = h;
                        v.post(host::voidhackRelayoutPreview);
                    }
                }
            });
        }
    }

    public static void hideChrome(View root) {
        if (root == null) return;
        for (String id : DYNAMIC_CHROME_IDS) {
            View child = namedView(root, id);
            if (child != null) child.setVisibility(View.GONE);
        }
    }

    public static void setContentVisible(View root, boolean visible) {
        if (root == null) return;
        hideChrome(root);
        View gradients = namedView(root, "recycler_view_gradients");
        if (gradients != null) {
            gradients.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private static View namedView(View root, String name) {
        Context context = root.getContext();
        int id = root.getResources().getIdentifier(name, "id", context.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }
}
