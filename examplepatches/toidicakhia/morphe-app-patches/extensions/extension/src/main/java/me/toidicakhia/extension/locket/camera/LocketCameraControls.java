package me.toidicakhia.extension.locket.camera;

import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;

import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Shared camera-control state for the extension overlays embedded in the
 * capture preview (microphone toggle, zoom button).
 *
 * <p>Called from the camera-control visibility animator (`e02.a`) on every
 * composition of the flash and zoom buttons. Only the flash button's
 * content updates the mirrored state; anything unrecognized leaves the
 * previous state untouched. The flash lambda also captures the capture UI
 * state, whose fields tell photo and video modes apart, which lens is
 * active and that lens's zoom range and current ratio.
 */
@SuppressWarnings("unused")
public final class LocketCameraControls {

    private static final String TAG = "LocketCameraControls";

    /**
     * Compose source-group key of the flash button's content lambda in
     * 2.2.3 (the zoom button uses a different key). Read back from the
     * remembered-lambda wrapper (`wa3.a`) the visibility animator receives.
     */
    private static final int FLASH_CONTENT_KEY = 1392318011;

    /**
     * R8 name of CameraX's PreviewView in 2.4.1 (`bpb`, the FrameLayout host
     * the camera session keeps its capture surface in). Matching it keeps
     * overlays off the History review player, whose surface host has a
     * different name.
     */
    private static final String PREVIEW_HOST_CLASS = "bpb";

    /** Last visibility state reported for the flash camera control. */
    private static volatile boolean controlsVisible = true;

    /** Last video-mode state reported by the flash button's captured UI state. */
    private static volatile boolean videoMode;

    /** Last front-facing state reported by the flash button's captured UI state. */
    private static volatile boolean frontFacing;

    /** Zoom range and current ratio of the active lens, or NaN when unknown. */
    private static volatile float zoomMinRatio = Float.NaN;
    private static volatile float zoomMaxRatio = Float.NaN;
    private static volatile float zoomRatio = Float.NaN;

    private static volatile Field contentKeyField;
    private static volatile boolean contentKeyResolved;
    private static volatile Field contentLambdaField;
    private static volatile boolean contentLambdaResolved;
    private static volatile Field lambdaTagField;
    private static volatile boolean lambdaTagResolved;
    private static volatile Field lambdaUiStateField;
    private static volatile boolean lambdaUiStateResolved;
    private static volatile Field uiStateVideoModeField;
    private static volatile boolean uiStateVideoModeResolved;
    private static volatile Field uiStateFrontFacingField;
    private static volatile boolean uiStateFrontFacingResolved;
    private static volatile Field uiStateZoomField;
    private static volatile boolean uiStateZoomResolved;
    private static volatile Field zoomMinField;
    private static volatile boolean zoomMinResolved;
    private static volatile Field zoomMaxField;
    private static volatile boolean zoomMaxResolved;
    private static volatile Field zoomRatioField;
    private static volatile boolean zoomRatioResolved;

    private LocketCameraControls() {
    }

    public static boolean isControlsVisible() {
        return controlsVisible;
    }

    public static boolean isVideoMode() {
        return videoMode;
    }

    /** Whether the camera preview is using the front lens. */
    public static boolean isFrontFacing() {
        return frontFacing;
    }

    /** Minimum zoom of the active lens, or NaN when unknown. */
    public static float zoomMinRatio() {
        return zoomMinRatio;
    }

    /** Maximum zoom of the active lens, or NaN when unknown. */
    public static float zoomMaxRatio() {
        return zoomMaxRatio;
    }

    /** Current zoom ratio of the active lens, or NaN when unknown. */
    public static float zoomRatio() {
        return zoomRatio;
    }

    public static void setControlsVisible(boolean visible) {
        controlsVisible = visible;
    }

    /**
     * Called from the camera-control visibility animator (`e02.a`) on every
     * composition of the flash and zoom buttons.
     */
    public static void onCameraControlVisibility(boolean visible, Object content) {
        if (content == null) {
            return;
        }
        try {
            Object lambda = flashLambda(content);
            if (lambda != null) {
                controlsVisible = visible;
                Boolean mode = readVideoMode(lambda);
                if (mode != null) {
                    videoMode = mode;
                }
                Boolean front = readFrontFacing(lambda);
                if (front != null) {
                    frontFacing = front;
                }
                readZoom(lambda);
            }
        } catch (Throwable ignored) {
            // Fail open: keep the last known state.
        }
    }

    /** Returns the flash button's lambda instance, or null for other controls. */
    private static Object flashLambda(Object content) throws Exception {
        Object lambda = content;
        if ("wa3".equals(content.getClass().getSimpleName())) {
            Field key = contentKeyField(content.getClass());
            if (key != null && key.getType() == int.class
                    && key.getInt(content) != FLASH_CONTENT_KEY) {
                return null;
            }
            Field inner = contentLambdaField(content.getClass());
            lambda = inner != null ? inner.get(content) : null;
            if (lambda == null) {
                return null;
            }
        }
        return isFlashLambda(lambda) ? lambda : null;
    }

    private static boolean isFlashLambda(Object lambda) throws Exception {
        if (!"jj2".equals(lambda.getClass().getSimpleName())) {
            return false;
        }
        Field tag = lambdaTagField(lambda.getClass());
        return tag != null && tag.getByte(lambda) == 0;
    }

    /** CaptureUi state captured by the flash lambda, or null for other lambdas. */
    private static Object captureUiState(Object lambda) throws Exception {
        Field uiField = lambdaUiStateField(lambda.getClass());
        Object uiState = uiField != null ? uiField.get(lambda) : null;
        return uiState != null && "gl2".equals(uiState.getClass().getSimpleName())
                ? uiState
                : null;
    }

    /** Reads `videoMode` from the CaptureUi state captured by the flash lambda. */
    private static Boolean readVideoMode(Object lambda) throws Exception {
        Object uiState = captureUiState(lambda);
        Field modeField = uiState != null ? uiStateVideoModeField(uiState.getClass()) : null;
        return modeField != null && modeField.getType() == boolean.class
                ? modeField.getBoolean(uiState)
                : null;
    }

    /** Reads `frontFacing` from the CaptureUi state captured by the flash lambda. */
    private static Boolean readFrontFacing(Object lambda) throws Exception {
        Object uiState = captureUiState(lambda);
        Field facingField = uiState != null ? uiStateFrontFacingField(uiState.getClass()) : null;
        return facingField != null && facingField.getType() == boolean.class
                ? facingField.getBoolean(uiState)
                : null;
    }

    /** Mirrors the active lens's zoom state (`hs1`) from the CaptureUi. */
    private static void readZoom(Object lambda) throws Exception {
        Object uiState = captureUiState(lambda);
        Field field = uiState != null ? uiStateZoomField(uiState.getClass()) : null;
        Object zoom = field != null ? field.get(uiState) : null;
        if (zoom == null) {
            return;
        }
        Class<?> type = zoom.getClass();
        float previousMin = zoomMinRatio;
        float previousMax = zoomMaxRatio;
        Field min = zoomMinField(type);
        if (min != null && min.getType() == float.class) {
            zoomMinRatio = min.getFloat(zoom);
        }
        Field max = zoomMaxField(type);
        if (max != null && max.getType() == float.class) {
            zoomMaxRatio = max.getFloat(zoom);
        }
        Field ratio = zoomRatioField(type);
        if (ratio != null && ratio.getType() == float.class) {
            zoomRatio = ratio.getFloat(zoom);
        }
        if (zoomMinRatio != previousMin || zoomMaxRatio != previousMax) {
            LocketLogger.d(TAG, "Lens zoom range " + zoomMinRatio + "-" + zoomMaxRatio
                    + " at ratio " + zoomRatio);
        }
    }

    private static Field contentKeyField(Class<?> cls) {
        if (!contentKeyResolved) {
            contentKeyField = findField(cls, "a");
            contentKeyResolved = true;
        }
        return contentKeyField;
    }

    private static Field contentLambdaField(Class<?> cls) {
        if (!contentLambdaResolved) {
            contentLambdaField = findField(cls, "c");
            contentLambdaResolved = true;
        }
        return contentLambdaField;
    }

    private static Field lambdaTagField(Class<?> cls) {
        if (!lambdaTagResolved) {
            lambdaTagField = findField(cls, "a");
            lambdaTagResolved = true;
        }
        return lambdaTagField;
    }

    private static Field lambdaUiStateField(Class<?> cls) {
        if (!lambdaUiStateResolved) {
            lambdaUiStateField = findField(cls, "b");
            lambdaUiStateResolved = true;
        }
        return lambdaUiStateField;
    }

    private static Field uiStateVideoModeField(Class<?> cls) {
        if (!uiStateVideoModeResolved) {
            uiStateVideoModeField = findField(cls, "o");
            uiStateVideoModeResolved = true;
        }
        return uiStateVideoModeField;
    }

    private static Field uiStateFrontFacingField(Class<?> cls) {
        if (!uiStateFrontFacingResolved) {
            uiStateFrontFacingField = findField(cls, "E");
            uiStateFrontFacingResolved = true;
        }
        return uiStateFrontFacingField;
    }

    private static Field uiStateZoomField(Class<?> cls) {
        if (!uiStateZoomResolved) {
            uiStateZoomField = findField(cls, "B");
            uiStateZoomResolved = true;
        }
        return uiStateZoomField;
    }

    private static Field zoomMinField(Class<?> cls) {
        if (!zoomMinResolved) {
            zoomMinField = findField(cls, "a");
            zoomMinResolved = true;
        }
        return zoomMinField;
    }

    private static Field zoomMaxField(Class<?> cls) {
        if (!zoomMaxResolved) {
            zoomMaxField = findField(cls, "b");
            zoomMaxResolved = true;
        }
        return zoomMaxField;
    }

    private static Field zoomRatioField(Class<?> cls) {
        if (!zoomRatioResolved) {
            zoomRatioField = findField(cls, "c");
            zoomRatioResolved = true;
        }
        return zoomRatioField;
    }

    private static Field findField(Class<?> cls, String name) {
        try {
            Field field = cls.getField(name);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException | SecurityException e) {
            return null;
        }
    }

    /**
     * Finds the visible CameraX preview host in the window hierarchy. Falls
     * back to the parent of a lone visible TextureView (CameraX's
     * compatible surface) when the host class was renamed again; playback
     * surfaces are SurfaceViews, so the fallback never embeds into History
     * review.
     */
    public static View findPreviewHost(View root) {
        View host = findInTree(root, true);
        if (host != null) {
            return host;
        }
        View texture = findInTree(root, false);
        return texture != null && texture.getParent() instanceof ViewGroup
                ? (View) texture.getParent()
                : null;
    }

    private static View findInTree(View view, boolean hostOnly) {
        boolean isHost = PREVIEW_HOST_CLASS.equals(view.getClass().getSimpleName());
        if (hostOnly ? isHost : view instanceof TextureView) {
            if (view.isAttachedToWindow()
                    && view.getVisibility() == View.VISIBLE
                    && view.getWidth() > 0
                    && view.getHeight() > 0) {
                return view;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findInTree(group.getChildAt(i), hostOnly);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
