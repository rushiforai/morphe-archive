// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudSmoothUi.java
// Java / Android API 26+ / 120Hz smooth Likes scrolling & hardware-layer-aware player sheet collapse
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewParent;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.soundcloud.SoundCloudSettings;
import kotlin.jvm.functions.Function0;

@SuppressWarnings("unused")
public final class SoundCloudSmoothUi {

    private static final int STATE_DRAGGING = 1;
    private static final int STATE_SETTLING = 2;
    private static final int STATE_EXPANDED = 3;
    private static final int STATE_COLLAPSED = 4;

    private static final Map<View, Integer> CORNERS = new WeakHashMap<>();
    private static volatile boolean sheetBusy;
    private static int imageId = -1, overlayId = -1;

    private SoundCloudSmoothUi() {
    }

    /** Collapses firstVisibleItemIndex into 0 (at top) or 1 (below top) so Compose stops recomposing every row. */
    public static Function0<Object> atTopOnly(Function0<?> firstVisibleRow) {
        if (firstVisibleRow == null) return null;
        return () -> {
            Object raw = firstVisibleRow.invoke();
            if (!SoundCloudSettings.isActive("performance_smooth_ui")) return raw;
            if (raw instanceof Number) {
                return ((Number) raw).intValue() > 0 ? 1 : 0;
            }
            return raw;
        };
    }

    public static void onSheetState(int state, Object bottomSheet) {
        sheetBusy = state == STATE_DRAGGING || state == STATE_SETTLING;
        if (!SoundCloudSettings.isActive("performance_smooth_ui")) return;
        try {
            if (state == STATE_EXPANDED) {
                for (Map.Entry<View, Integer> entry : CORNERS.entrySet()) {
                    if (entry.getValue() != null && entry.getValue() == 0) {
                        setLayers(entry.getKey(), View.LAYER_TYPE_NONE);
                    }
                }
            } else if (state == STATE_COLLAPSED) {
                Iterator<View> it = CORNERS.keySet().iterator();
                while (it.hasNext()) {
                    View v = it.next();
                    if (v != null && v.isShown()) continue;
                    if (v != null) setLayers(v, View.LAYER_TYPE_NONE);
                    it.remove();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean skipSlide(View page, float offset) {
        try {
            if (!(offset > 0f && offset < 1f) || !SoundCloudSettings.isActive("performance_smooth_ui")) return false;
            ViewParent parent = page.getParent();
            if (!(parent instanceof View) || page.getWidth() <= 0) return false;
            View pager = (View) parent;
            if (pager.getWidth() <= 0) return false;
            int left = page.getLeft() - pager.getScrollX();
            return left >= pager.getWidth() || left + page.getWidth() <= 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean roundArtwork(View artwork, int corner) {
        try {
            if (!SoundCloudSettings.isActive("performance_smooth_ui")) {
                CORNERS.remove(artwork);
                setLayers(artwork, View.LAYER_TYPE_HARDWARE);
                return true;
            }
            Integer last = CORNERS.get(artwork);
            if (last != null && last == corner) return false;
            CORNERS.put(artwork, corner);
            if (corner > 0) setLayers(artwork, View.LAYER_TYPE_HARDWARE);
            else if (!sheetBusy) setLayers(artwork, View.LAYER_TYPE_NONE);
        } catch (Throwable ignored) {
        }
        return true;
    }

    public static boolean squareArtwork(View artwork) {
        return roundArtwork(artwork, 0);
    }

    public static void artworkCreated(View artwork) {
        try {
            if (SoundCloudSettings.isActive("performance_smooth_ui")) {
                setLayers(artwork, View.LAYER_TYPE_NONE);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void setLayers(View artwork, int type) {
        if (artwork == null) return;
        if (imageId < 0) {
            Context ctx = artwork.getContext();
            if (ctx != null) {
                String pkg = ctx.getPackageName();
                imageId = ctx.getResources().getIdentifier("artwork_image_view", "id", pkg);
                overlayId = ctx.getResources().getIdentifier("artwork_overlay_image", "id", pkg);
            }
        }
        if (imageId > 0) setLayer(artwork.findViewById(imageId), type);
        if (overlayId > 0) setLayer(artwork.findViewById(overlayId), type);
    }

    private static void setLayer(View v, int type) {
        if (v != null && v.getLayerType() != type) {
            v.setLayerType(type, null);
        }
    }
}
