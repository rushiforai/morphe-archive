package app.morphe.extension.vtmgo;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Runtime controller for VTM GO player enhancements:
 * - Video quality cap / Force Max (respects DRM/license bounds)
 * - Aspect ratio / zoom modes (Fit, Fill, Zoom, 4:3, 16:9)
 * - Subtitle persistence across episodes & custom size/opacity styling
 * - Native ⚙ Player Settings button inside VTM GO's player controls bar
 */
public final class VtmGoPlayerController {

    private static final int NATIVE_GEAR_TAG = 0x56544D04;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static WeakReference<Object> activeExoPlayerPlayer = new WeakReference<>(null);
    private static WeakReference<FrameLayout> activeAspectRatioContainer = new WeakReference<>(null);
    private static WeakReference<TextView> activeSubtitleTextView = new WeakReference<>(null);

    private static float naturalVideoAspectRatio = 16f / 9f;

    public static volatile String trackMaxWidthField = "maxVideoWidth";
    public static volatile String trackMaxHeightField = "maxVideoHeight";
    public static volatile String trackForceMaxBitrateField = "forceHighestSupportedBitrate";

    private VtmGoPlayerController() {
    }

    // -------------------------------------------------------------------------
    // ExoPlayerPlayer reference & Video Quality / Track Selection
    // -------------------------------------------------------------------------

    public static void onExoPlayerPlay(Object exoPlayerPlayer) {
        if (exoPlayerPlayer == null) return;
        activeExoPlayerPlayer = new WeakReference<>(exoPlayerPlayer);
    }

    public static void applyQualityToTrackBuilder(Object builder) {
        if (builder == null) return;
        int mode = VtmGoSettings.getVideoQualityMode();
        if (mode == VtmGoSettings.QUALITY_AUTO) return;

        try {
            if (mode == VtmGoSettings.QUALITY_FORCE_MAX) {
                if (trackForceMaxBitrateField != null) {
                    setFieldValue(builder, trackForceMaxBitrateField, true);
                }
            } else if (mode > 0) {
                int capHeight = mode;
                int capWidth = (int) Math.round(capHeight * 16.0 / 9.0) + 16;
                Integer currentMaxH = trackMaxHeightField != null ? getIntFieldValue(builder, trackMaxHeightField) : null;
                Integer currentMaxW = trackMaxWidthField != null ? getIntFieldValue(builder, trackMaxWidthField) : null;
                int finalH = (currentMaxH != null && currentMaxH > 0)
                        ? Math.min(currentMaxH, capHeight) : capHeight;
                int finalW = (currentMaxW != null && currentMaxW > 0)
                        ? Math.min(currentMaxW, capWidth) : capWidth;
                if (trackMaxHeightField != null) setFieldValue(builder, trackMaxHeightField, finalH);
                if (trackMaxWidthField != null) setFieldValue(builder, trackMaxWidthField, finalW);
                if (trackForceMaxBitrateField != null) setFieldValue(builder, trackForceMaxBitrateField, true);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void setVideoQualityMode(int mode) {
        VtmGoSettings.putInt(VtmGoSettings.KEY_VIDEO_QUALITY_MODE, mode);
        Object player = activeExoPlayerPlayer.get();
        if (player != null) {
            try {
                Method m = player.getClass().getDeclaredMethod("updateTrackSelection");
                m.setAccessible(true);
                m.invoke(player);
            } catch (Throwable ignored) {
            }
        }
    }

    // -------------------------------------------------------------------------
    // Aspect Ratio / Zoom Mode
    // -------------------------------------------------------------------------

    public static void onAspectRatioUpdated(FrameLayout aspectRatioContainer, float naturalRatio) {
        if (aspectRatioContainer == null) return;
        activeAspectRatioContainer = new WeakReference<>(aspectRatioContainer);
        if (naturalRatio > 0.1f) {
            naturalVideoAspectRatio = naturalRatio;
        }
        applyAspectRatioMode(aspectRatioContainer, VtmGoSettings.getAspectRatioMode());
    }

    public static void setAspectRatioMode(int mode) {
        VtmGoSettings.putInt(VtmGoSettings.KEY_ASPECT_RATIO_MODE, mode);
        FrameLayout container = activeAspectRatioContainer.get();
        if (container != null) {
            applyAspectRatioMode(container, mode);
        }
    }

    public static void applyAspectRatioMode(FrameLayout container, int mode) {
        if (container == null) return;
        try {
            Method setSizeMode = container.getClass().getMethod("setSizeMode", int.class);
            Method setAspectRatio = container.getClass().getMethod("setAspectRatio", float.class);
            switch (mode) {
                case VtmGoSettings.ASPECT_FILL:
                    setSizeMode.invoke(container, 3);
                    break;
                case VtmGoSettings.ASPECT_ZOOM:
                    setSizeMode.invoke(container, 4);
                    break;
                case VtmGoSettings.ASPECT_4_3:
                    setSizeMode.invoke(container, 0);
                    setAspectRatio.invoke(container, 4f / 3f);
                    break;
                case VtmGoSettings.ASPECT_16_9:
                    setSizeMode.invoke(container, 0);
                    setAspectRatio.invoke(container, 16f / 9f);
                    break;
                case VtmGoSettings.ASPECT_FIT:
                default:
                    setSizeMode.invoke(container, 0);
                    setAspectRatio.invoke(container, naturalVideoAspectRatio);
                    break;
            }
            container.requestLayout();
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Subtitle Persistence & Styling
    // -------------------------------------------------------------------------

    public static void onSubtitleSelected(Object subtitle) {
        if (!VtmGoSettings.isPersistSubtitlesEnabled()) return;
        if (subtitle == null) {
            VtmGoSettings.putBoolean(VtmGoSettings.KEY_SAVED_SUBTITLE_ENABLED, false);
            return;
        }
        VtmGoSettings.putBoolean(VtmGoSettings.KEY_SAVED_SUBTITLE_ENABLED, true);
        try {
            Method getLang = subtitle.getClass().getMethod("getLanguage");
            Object lang = getLang.invoke(subtitle);
            if (lang instanceof String) {
                VtmGoSettings.putString(VtmGoSettings.KEY_SAVED_SUBTITLE_LANG, (String) lang);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onVideoLoadedRestoreSubtitles(Object baseVideoPlayerView, Object videoConfig) {
        if (baseVideoPlayerView == null || videoConfig == null) return;
        if (!VtmGoSettings.isPersistSubtitlesEnabled()) return;
        if (!VtmGoSettings.getBoolean(VtmGoSettings.KEY_SAVED_SUBTITLE_ENABLED, false)) return;

        try {
            Method getSubtitles = videoConfig.getClass().getMethod("getSubtitles");
            Object subsObj = getSubtitles.invoke(videoConfig);
            if (!(subsObj instanceof List<?>)) return;
            List<?> subs = (List<?>) subsObj;
            if (subs.isEmpty()) return;

            String preferredLang = VtmGoSettings.getString(VtmGoSettings.KEY_SAVED_SUBTITLE_LANG, "nl");
            Object bestMatch = subs.get(0);
            for (Object sub : subs) {
                if (sub == null) continue;
                try {
                    Object lang = sub.getClass().getMethod("getLanguage").invoke(sub);
                    if (lang instanceof String && ((String) lang).equalsIgnoreCase(preferredLang)) {
                        bestMatch = sub;
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }

            final Object matchToApply = bestMatch;
            MAIN_HANDLER.postDelayed(() -> {
                try {
                    for (Method m : baseVideoPlayerView.getClass().getMethods()) {
                        if ("setSelectedSubtitles".equals(m.getName()) && m.getParameterTypes().length == 1) {
                            m.invoke(baseVideoPlayerView, matchToApply);
                            break;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }, 350);
        } catch (Throwable ignored) {
        }
    }

    public static void applySubtitleStyling(TextView subtitlesTextView) {
        if (subtitlesTextView == null) return;
        subtitlesTextView.post(() -> applySubtitleStylingNow(subtitlesTextView));
    }

    private static void applySubtitleStylingNow(TextView subtitlesTextView) {
        if (subtitlesTextView == null) return;
        VtmGoSettings.init(subtitlesTextView.getContext());
        activeSubtitleTextView = new WeakReference<>(subtitlesTextView);

        try {
            float scale = VtmGoSettings.getSubtitleScale();
            Integer defaultSize = getIntFieldValue(subtitlesTextView, "subtitleDefaultSize");
            if (defaultSize != null && defaultSize > 0) {
                float density = subtitlesTextView.getResources().getDisplayMetrics().density;
                float computedPx = ((scale - 1.0f) * 12.0f * density) + defaultSize;
                subtitlesTextView.setTextSize(TypedValue.COMPLEX_UNIT_PX, Math.max(10f * density, computedPx));
            }
            setFieldValue(subtitlesTextView, "captionScale", scale);

            int opacityPercent = VtmGoSettings.getSubtitleBgOpacity();
            int alpha = Math.max(0, Math.min(255, Math.round(opacityPercent * 2.55f)));
            int bgColor = Color.argb(alpha, 0, 0, 0);
            setFieldValue(subtitlesTextView, "subtitleBackgroundColor", bgColor);

            Field bgDrawableField = findField(subtitlesTextView.getClass(), "subtitleBackgroundDrawable");
            if (bgDrawableField != null) {
                bgDrawableField.setAccessible(true);
                Object drawableObj = bgDrawableField.get(subtitlesTextView);
                if (drawableObj instanceof Drawable) {
                    ((Drawable) drawableObj).setColorFilter(
                            new PorterDuffColorFilter(bgColor, PorterDuff.Mode.SRC));
                }
            }
            subtitlesTextView.invalidate();
        } catch (Throwable ignored) {
        }
    }

    public static void refreshActiveSubtitles() {
        TextView tv = activeSubtitleTextView.get();
        if (tv != null) {
            MAIN_HANDLER.post(() -> applySubtitleStylingNow(tv));
        }
    }

    // -------------------------------------------------------------------------
    // Player View Attachment: Aspect Ratio + Native ⚙ Player Settings Button
    // -------------------------------------------------------------------------

    public static void onPlayerViewAttached(FrameLayout playerView) {
        if (playerView == null) return;
        playerView.post(() -> onPlayerViewAttachedNow(playerView));
    }

    private static void onPlayerViewAttachedNow(FrameLayout playerView) {
        if (playerView == null) return;
        Context ctx = playerView.getContext();
        VtmGoSettings.init(ctx);

        try {
            Field arField = findField(playerView.getClass(), "aspectRatioContainer");
            if (arField != null) {
                arField.setAccessible(true);
                Object ar = arField.get(playerView);
                if (ar instanceof FrameLayout) {
                    activeAspectRatioContainer = new WeakReference<>((FrameLayout) ar);
                    applyAspectRatioMode((FrameLayout) ar, VtmGoSettings.getAspectRatioMode());
                }
            }
        } catch (Throwable ignored) {
        }

        if (VtmGoSettings.isPlayerOverlayEnabled()) {
            injectNativePlayerSettingsButton(playerView, ctx);
        }
    }

    private static void injectNativePlayerSettingsButton(FrameLayout playerView, Context ctx) {
        try {
            int subtitlesId = ctx.getResources().getIdentifier("ivSubtitles", "id", ctx.getPackageName());
            View subtitlesBtn = subtitlesId != 0 ? playerView.findViewById(subtitlesId) : null;
            if (subtitlesBtn == null || !(subtitlesBtn.getParent() instanceof LinearLayout)) {
                return;
            }
            LinearLayout controlsRow = (LinearLayout) subtitlesBtn.getParent();
            if (controlsRow.findViewWithTag(NATIVE_GEAR_TAG) != null) return;

            int insertIdx = controlsRow.indexOfChild(subtitlesBtn);
            if (insertIdx < 0) insertIdx = controlsRow.getChildCount();

            float density = ctx.getResources().getDisplayMetrics().density;
            TextView gearBtn = new TextView(ctx);
            gearBtn.setTag(NATIVE_GEAR_TAG);
            gearBtn.setText("⚙");
            gearBtn.setTextColor(Color.WHITE);
            gearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            gearBtn.setPadding((int) (8 * density), (int) (2 * density), (int) (8 * density), (int) (2 * density));
            gearBtn.setGravity(Gravity.CENTER);
            gearBtn.setOnClickListener(v -> {
                Activity act = findActivity(ctx);
                if (act != null) {
                    VtmGoSettingsDialog.showPlayerSettings(act);
                }
            });
            LinearLayout.LayoutParams gearLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gearLp.leftMargin = (int) (6 * density);
            controlsRow.addView(gearBtn, insertIdx, gearLp);
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Activity findActivity(Context context) {
        Context c = context;
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }

    private static Field findField(Class<?> clazz, String name) {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static void setFieldValue(Object target, String name, Object value) {
        try {
            Field f = findField(target.getClass(), name);
            if (f != null) {
                f.setAccessible(true);
                f.set(target, value);
            }
        } catch (Throwable ignored) {
        }
    }

    private static Integer getIntFieldValue(Object target, String name) {
        try {
            Field f = findField(target.getClass(), name);
            if (f != null) {
                f.setAccessible(true);
                Object v = f.get(target);
                if (v instanceof Integer) return (Integer) v;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
