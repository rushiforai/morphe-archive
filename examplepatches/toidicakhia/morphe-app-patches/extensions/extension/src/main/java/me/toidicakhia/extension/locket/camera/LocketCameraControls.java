package me.toidicakhia.extension.locket.camera;

import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;

/**
 * Shared camera-control state for the extension overlays embedded in the
 * capture preview (microphone toggle, zoom button).
 *
 * <p>Called from the camera-control visibility animator (`zj1.a`) on every
 * composition of the flash and zoom buttons. Only the flash button's
 * content updates the mirrored state; anything unrecognized leaves the
 * previous state untouched. The flash lambda also captures the capture UI
 * state, whose video-mode flag tells photo and video modes apart.
 */
@SuppressWarnings("unused")
public final class LocketCameraControls {

    /**
     * Compose source-group key of the flash button's content lambda in
     * 2.2.0 (the zoom button uses a different key). Read back from the
     * remembered-lambda wrapper (`gu2.a`) the visibility animator receives.
     */
    private static final int FLASH_CONTENT_KEY = 312737230;

    /**
     * R8 name of CameraX's PreviewView in 2.2.0 (`c4b`, the FrameLayout host
     * the camera session keeps its capture surface in). Matching it keeps
     * overlays off the History review player, whose surface host has a
     * different name.
     */
    private static final String PREVIEW_HOST_CLASS = "c4b";

    /** Last visibility state reported for the flash camera control. */
    private static volatile boolean controlsVisible = true;

    /** Last video-mode state reported by the flash button's captured UI state. */
    private static volatile boolean videoMode;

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

    private LocketCameraControls() {
    }

    public static boolean isControlsVisible() {
        return controlsVisible;
    }

    public static boolean isVideoMode() {
        return videoMode;
    }

    public static void setControlsVisible(boolean visible) {
        controlsVisible = visible;
    }

    /**
     * Called from the camera-control visibility animator (`zj1.a`) on every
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
            }
        } catch (Throwable ignored) {
            // Fail open: keep the last known state.
        }
    }

    /** Returns the flash button's lambda instance, or null for other controls. */
    private static Object flashLambda(Object content) throws Exception {
        Object lambda = content;
        if ("gu2".equals(content.getClass().getSimpleName())) {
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
        if (!"g22".equals(lambda.getClass().getSimpleName())) {
            return false;
        }
        Field tag = lambdaTagField(lambda.getClass());
        return tag != null && tag.getByte(lambda) == 0;
    }

    /** Reads `videoMode` from the CaptureUi state captured by the flash lambda. */
    private static Boolean readVideoMode(Object lambda) throws Exception {
        Field uiField = lambdaUiStateField(lambda.getClass());
        Object uiState = uiField != null ? uiField.get(lambda) : null;
        if (uiState == null || !"i42".equals(uiState.getClass().getSimpleName())) {
            return null;
        }
        Field modeField = uiStateVideoModeField(uiState.getClass());
        return modeField != null && modeField.getType() == boolean.class
                ? modeField.getBoolean(uiState)
                : null;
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
