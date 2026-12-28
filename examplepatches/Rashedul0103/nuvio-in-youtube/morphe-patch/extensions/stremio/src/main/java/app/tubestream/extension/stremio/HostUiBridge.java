package app.tubestream.extension.stremio;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Zero-dependency bridge that reuses YouTube's EXISTING resources, icons, theme colors,
 * ripples, and player overlay buttons at runtime instead of bundling duplicate assets.
 *
 * Every lookup uses getIdentifier(...) safely with graceful fallbacks so YouTube resource
 * renames across APK updates can never crash the host app.
 */
public final class HostUiBridge {
    public static final String STREAM_ID_PREFIX = "tubestream:";

    // YouTube overlay icon candidates (checked in order; first match in host APK wins)
    public static final String[] ICON_TAB_STREMIO = {
        "yt_outline_movies_white_24",
        "yt_outline_video_library_white_24",
        "quantum_ic_movie_white_24",
        "quantum_ic_video_library_white_24"
    };
    public static final String[] ICON_CAPTION = {
        "yt_outline_closed_caption_white_24",
        "quantum_ic_closed_caption_white_24",
        "yt_outline_subtitles_white_24",
        "ic_closed_caption_white_24"
    };
    public static final String[] ICON_SETTINGS = {
        "yt_outline_gear_white_24",
        "quantum_ic_settings_white_24",
        "yt_outline_settings_white_24"
    };
    public static final String[] ICON_BACK = {
        "yt_outline_arrow_left_white_24",
        "quantum_ic_arrow_back_white_24"
    };
    public static final String[] ICON_PLAY = {
        "quantum_ic_play_arrow_white_24",
        "yt_outline_play_arrow_white_24"
    };
    public static final String[] ICON_PAUSE = {
        "quantum_ic_pause_white_24",
        "yt_outline_pause_white_24"
    };
    public static final String[] ICON_REPLAY_10 = {
        "quantum_ic_replay_10_white_24"
    };
    public static final String[] ICON_FORWARD_10 = {
        "quantum_ic_forward_10_white_24"
    };
    public static final String[] ICON_NEXT = {
        "quantum_ic_skip_next_white_24",
        "yt_outline_skip_next_white_24"
    };
    public static final String[] ICON_FULLSCREEN_ENTER = {
        "quantum_ic_fullscreen_white_24",
        "yt_outline_full_screen_white_24"
    };
    public static final String[] ICON_FULLSCREEN_EXIT = {
        "quantum_ic_fullscreen_exit_white_24",
        "yt_outline_full_screen_exit_white_24"
    };

    public interface HostActionHandler {
        void onCaptionButtonClick(Context context);
        void onSettingsButtonClick(Context context);
        void onNextEpisodeClick(Context context);
    }

    public interface HostPlayerLauncher {
        boolean playDirectHttp(Context context, String streamUrl, String title, long resumeMs);
    }

    private static volatile boolean stremioPlaybackActive = false;
    private static volatile String activeStreamUrl = null;
    private static volatile String activeVideoId = null;
    private static volatile HostActionHandler activeActionHandler = null;
    private static volatile HostPlayerLauncher registeredPlayerLauncher = null;

    private HostUiBridge() {}

    public static void registerPlayerLauncher(HostPlayerLauncher launcher) {
        registeredPlayerLauncher = launcher;
    }

    public static void setActiveSession(
        String videoId,
        String streamUrl,
        HostActionHandler handler
    ) {
        activeVideoId = videoId;
        activeStreamUrl = streamUrl;
        activeActionHandler = handler;
        stremioPlaybackActive = (streamUrl != null && !streamUrl.isEmpty());
    }

    public static void clearActiveSession() {
        stremioPlaybackActive = false;
        activeStreamUrl = null;
        activeVideoId = null;
        activeActionHandler = null;
    }

    public static boolean isStremioPlaybackActive() {
        return stremioPlaybackActive;
    }

    public static String getActiveStreamUrl() {
        return activeStreamUrl;
    }

    public static String getActiveVideoId() {
        return activeVideoId;
    }

    /** Lets official Morphe patches (SponsorBlock, RYD) skip irrelevant YT API calls. */
    public static boolean isStremioVideoId(String videoId) {
        return stremioPlaybackActive || (videoId != null && videoId.startsWith(STREAM_ID_PREFIX));
    }

    /** Attempts to hand a direct HTTP URL to YouTube's actual internal player. */
    public static boolean tryLaunchHostPlayer(
        Context context,
        String streamUrl,
        String title,
        long resumeMs
    ) {
        HostPlayerLauncher launcher = registeredPlayerLauncher;
        if (launcher == null || context == null || streamUrl == null) return false;
        try {
            return launcher.playDirectHttp(context, streamUrl, title, resumeMs);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Wired to YouTube's native CC overlay button hook. Returns true when handled. */
    public static boolean handleCaptionButtonClick(View button) {
        if (!stremioPlaybackActive || activeActionHandler == null || button == null) return false;
        try {
            activeActionHandler.onCaptionButtonClick(button.getContext());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Wired to YouTube's native Settings/Gear overlay button hook. Returns true when handled. */
    public static boolean handleSettingsButtonClick(View button) {
        if (!stremioPlaybackActive || activeActionHandler == null || button == null) return false;
        try {
            activeActionHandler.onSettingsButtonClick(button.getContext());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Resolves an existing drawable inside YouTube's APK without duplicating icon XMLs. */
    public static Drawable resolveDrawable(Context context, String[] candidates) {
        if (context == null || candidates == null) return null;
        try {
            Resources res = context.getResources();
            String hostPkg = context.getPackageName();
            for (String name : candidates) {
                int id = res.getIdentifier(name, "drawable", hostPkg);
                if (id != 0) {
                    Drawable d = context.getDrawable(id);
                    if (d != null) return d.mutate();
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /** Reads a named color from YouTube's APK, falling back to the standard YouTube token. */
    public static int resolveColor(Context context, String[] names, int fallbackColor) {
        if (context == null || names == null) return fallbackColor;
        try {
            Resources res = context.getResources();
            String hostPkg = context.getPackageName();
            for (String name : names) {
                int id = res.getIdentifier(name, "color", hostPkg);
                if (id != 0) return context.getColor(id);
            }
        } catch (Throwable ignored) {}
        return fallbackColor;
    }

    /** Reads a solid color from the active Activity/YouTube/Morphe theme attribute. */
    static Integer resolveThemeAttrColor(Context context, int attr) {
        if (context == null) return null;
        try {
            TypedValue out = new TypedValue();
            if (!context.getTheme().resolveAttribute(attr, out, true)) return null;
            if (out.type >= TypedValue.TYPE_FIRST_COLOR_INT && out.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return out.data;
            }
            if (out.resourceId != 0) {
                Drawable d = context.getDrawable(out.resourceId);
                if (d instanceof ColorDrawable) return ((ColorDrawable) d).getColor();
                try {
                    return context.getColor(out.resourceId);
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static int blendTowards(int base, int target, float ratio) {
        int r = Math.round(Color.red(base) * (1f - ratio) + Color.red(target) * ratio);
        int g = Math.round(Color.green(base) * (1f - ratio) + Color.green(target) * ratio);
        int b = Math.round(Color.blue(base) * (1f - ratio) + Color.blue(target) * ratio);
        return Color.rgb(r, g, b);
    }

    public static boolean isColorDark(int color) {
        double lum = (0.299 * Color.red(color)) + (0.587 * Color.green(color)) + (0.114 * Color.blue(color));
        return lum < 140.0;
    }

    /**
     * Resolves the background matching YouTube / the web preview (--yt-bg).
     * Strictly enforces luminance so a mismatched Activity theme can never invert bg/text.
     */
    public static int resolveBgColor(Context context, boolean darkMode) {
        int fallback = darkMode ? Color.parseColor("#0F0F10") : Color.parseColor("#FFFFFF");
        if (darkMode) {
            int res = resolveColor(context, new String[]{
                "yt_black1", "yt_black_pure", "yt_black0", "yt_dark_background"
            }, 0);
            if (res != 0 && isColorDark(res)) return res;
        } else {
            int res = resolveColor(context, new String[]{"yt_white1", "yt_white_pure"}, 0);
            if (res != 0 && !isColorDark(res)) return res;
        }
        Integer attrBg = resolveThemeAttrColor(context, android.R.attr.windowBackground);
        if (attrBg != null && Color.alpha(attrBg) > 200 && isColorDark(attrBg) == darkMode) return attrBg;
        return fallback;
    }

    public static int resolveSurfaceColor(Context context, boolean darkMode) {
        int fallback = darkMode ? Color.parseColor("#18181B") : Color.parseColor("#F4F4F6");
        int res = resolveColor(context, darkMode
            ? new String[]{"yt_black2", "yt_black3", "yt_black4"}
            : new String[]{"yt_white2", "yt_white3"}, 0);
        if (res != 0 && isColorDark(res) == darkMode) return res;
        return fallback;
    }

    public static int resolveDividerColor(Context context, boolean darkMode) {
        return darkMode ? Color.argb(22, 255, 255, 255) : Color.argb(22, 15, 15, 20);
    }

    public static int resolveTextPrimary(Context context, boolean darkMode) {
        int fallback = darkMode ? Color.parseColor("#F4F4F6") : Color.parseColor("#0F0F12");
        int res = resolveColor(context, darkMode
            ? new String[]{"yt_white1"}
            : new String[]{"yt_black1"}, 0);
        if (res != 0 && isColorDark(res) != darkMode) return res;
        return fallback;
    }

    public static int resolveTextSecondary(Context context, boolean darkMode) {
        return darkMode ? Color.parseColor("#9E9EA7") : Color.parseColor("#5C5C66");
    }

    public static int resolveAccentRed(Context context) {
        int ytRed = resolveColor(context, new String[]{"yt_red_brand", "yt_youtube_red"}, 0);
        if (ytRed != 0) return ytRed;
        return Color.parseColor("#FF0033");
    }

    /** Matches Android system status & navigation bar appearance to the actual bgColor luminance. */
    @SuppressWarnings("deprecation")
    public static void syncSystemBars(Activity activity, int bgColor, boolean darkMode) {
        if (activity == null) return;
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            boolean actualDark = isColorDark(bgColor);
            if (Build.VERSION.SDK_INT < 35) {
                window.setStatusBarColor(bgColor);
                window.setNavigationBarColor(bgColor);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController ctrl = window.getInsetsController();
                if (ctrl != null) {
                    int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ctrl.setSystemBarsAppearance(actualDark ? 0 : mask, mask);
                }
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility();
                    if (!actualDark) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                        if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    } else {
                        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                        if (Build.VERSION.SDK_INT >= 26) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                    decor.setSystemUiVisibility(flags);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isDarkMode(Context context) {
        try {
            int mask = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
            return mask == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable t) {
            return true;
        }
    }

    /** Applies YouTube's native borderless ripple background to a view. */
    public static void applyHostRipple(View view) {
        try {
            TypedValue out = new TypedValue();
            boolean found = view.getContext().getTheme()
                .resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, out, true);
            if (found && out.resourceId != 0) {
                view.setBackgroundResource(out.resourceId);
            }
        } catch (Throwable ignored) {}
    }

    /** Applies a bounded native ripple clipped inside rectangular rows and cards. */
    public static void applyBoundedRipple(View view) {
        try {
            view.setClickable(true);
            TypedValue out = new TypedValue();
            boolean found = view.getContext().getTheme()
                .resolveAttribute(android.R.attr.selectableItemBackground, out, true);
            if (found && out.resourceId != 0) {
                view.setBackgroundResource(out.resourceId);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Creates a lightweight overlay icon button reusing YouTube's own drawable and ripple.
     * Falls back to a compact text label only if the host drawable was renamed in a new YT APK.
     */
    public static View createOverlayButton(
        Context context,
        String[] iconCandidates,
        String fallbackLabel,
        String contentDesc,
        boolean activeUnderline,
        View.OnClickListener listener
    ) {
        return createOverlayButton(context, iconCandidates, fallbackLabel, contentDesc, activeUnderline, Color.WHITE, listener);
    }

    public static View createOverlayButton(
        Context context,
        String[] iconCandidates,
        String fallbackLabel,
        String contentDesc,
        boolean activeUnderline,
        int tintColor,
        View.OnClickListener listener
    ) {
        float density = context.getResources().getDisplayMetrics().density;
        int sizePx = Math.round(40 * density);
        int padPx = Math.round(8 * density);

        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setGravity(Gravity.CENTER);
        wrapper.setContentDescription(contentDesc);
        wrapper.setOnClickListener(listener);
        applyHostRipple(wrapper);

        Drawable icon = resolveDrawable(context, iconCandidates);
        if (icon != null) {
            ImageButton img = new ImageButton(context);
            img.setImageDrawable(icon);
            img.setImageTintList(ColorStateList.valueOf(tintColor));
            img.setBackgroundColor(Color.TRANSPARENT);
            img.setScaleType(ImageView.ScaleType.FIT_CENTER);
            img.setPadding(padPx, padPx, padPx, padPx);
            img.setClickable(false);
            img.setFocusable(false);
            wrapper.addView(img, new LinearLayout.LayoutParams(sizePx, sizePx - Math.round(2 * density)));
        } else {
            TextView tv = new TextView(context);
            tv.setText(fallbackLabel);
            tv.setTextColor(tintColor);
            tv.setTextSize(15f);
            tv.setIncludeFontPadding(false);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(padPx, 0, padPx, 0);
            wrapper.addView(tv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, sizePx - Math.round(2 * density)
            ));
        }

        // YouTube-style red active underline (e.g. under CC when captions are enabled)
        View bar = new View(context);
        bar.setBackgroundColor(activeUnderline ? resolveAccentRed(context) : Color.TRANSPARENT);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
            Math.round(22 * density), Math.round(2.5f * density)
        );
        wrapper.addView(bar, barLp);
        return wrapper;
    }
}
