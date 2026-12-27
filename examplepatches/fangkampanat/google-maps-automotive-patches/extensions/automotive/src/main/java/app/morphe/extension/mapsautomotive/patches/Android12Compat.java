package app.morphe.extension.mapsautomotive.patches;

import android.app.Notification;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.content.AttributionSource;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.location.Location;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.StrictMode;
import android.os.UserManager;
import android.view.Display;
import android.view.DisplayCutout;
import android.view.RoundedCorner;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;
import android.widget.EdgeEffect;

import java.util.Arrays;

import app.morphe.extension.shared.Utils;

/**
 * Android 10 and 11 fallbacks for framework members of API 31 and 32.
 * <p>
 * Maps 26.11 is compiled for minSdk 32 and uses these without an SDK_INT check. The patch redirects
 * each use here, as it does for API 30 members to {@link ApiCompat}: each method has the framework
 * member's parameters (receiver first) and return type, uses the member itself where it exists, and
 * below that an older equivalent, a documented no-op or an empty result, as androidx did when it
 * still checked. Results of a type that older Android lacks are always null there.
 */
@SuppressWarnings({"deprecation", "unused"})
public final class Android12Compat {
    private Android12Compat() {
    }

    private static boolean atLeastS() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    private static boolean atLeastS2() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S_V2;
    }

    // Features that need a whole class of API 31. The patch leaves their code out below that.

    /** The system's screen translation, which Compose offers its text to. */
    public static boolean hasViewTranslation() {
        return atLeastS();
    }

    /**
     * TextRunShaper. Without it a typeface's font file is not known, and the 3D renderer draws text by the
     * glyphs' outlines.
     */
    public static boolean hasTextRunShaper() {
        return atLeastS();
    }

    // Notifications

    /** Below API 31 the action needs no unlock first. */
    public static Notification.Action.Builder setAuthenticationRequired(Notification.Action.Builder action,
                                                                        boolean required) {
        if (atLeastS()) return action.setAuthenticationRequired(required);
        return action;
    }

    /** Below API 31 the large picture must be a bitmap; without one the notification has only its text. */
    public static Notification.BigPictureStyle bigPicture(Notification.BigPictureStyle style, Icon picture) {
        if (atLeastS()) return style.bigPicture(picture);
        if (picture == null || picture.getType() != Icon.TYPE_BITMAP) return style;
        Drawable drawable = picture.loadDrawable(Utils.getContext());
        return drawable instanceof BitmapDrawable ? style.bigPicture(((BitmapDrawable) drawable).getBitmap()) : style;
    }

    /** No description of the large picture before API 31. */
    public static Notification.BigPictureStyle setContentDescription(Notification.BigPictureStyle style,
                                                                     CharSequence description) {
        if (atLeastS()) return style.setContentDescription(description);
        return style;
    }

    /** Before API 31 the collapsed notification never shows the large picture. */
    public static Notification.BigPictureStyle showBigPictureWhenCollapsed(Notification.BigPictureStyle style,
                                                                           boolean show) {
        if (atLeastS()) return style.showBigPictureWhenCollapsed(show);
        return style;
    }

    // Jobs

    /** No expedited jobs before API 31: an ordinary job. */
    public static JobInfo.Builder setExpedited(JobInfo.Builder job, boolean expedited) {
        if (atLeastS()) return job.setExpedited(expedited);
        return job;
    }

    /** The reason is not public before API 31; 0 is STOP_REASON_UNDEFINED. */
    public static int getStopReason(JobParameters parameters) {
        if (atLeastS()) return parameters.getStopReason();
        return 0;
    }

    // Context and configuration

    /** Null, the same as a context without attribution. */
    public static AttributionSource getAttributionSource(Context context) {
        if (atLeastS()) return context.getAttributionSource();
        return null;
    }

    /** Configuration.fontWeightAdjustment; no bold text setting before API 31. */
    public static int getFontWeightAdjustment(Configuration configuration) {
        if (atLeastS()) return configuration.fontWeightAdjustment;
        return 0;
    }

    // Graphics

    /** Shared memory only saves a copy when the bitmap goes to another process. */
    public static Bitmap asShared(Bitmap bitmap) {
        if (atLeastS()) return bitmap.asShared();
        return bitmap;
    }

    /** No render effects before API 31: what would be blurred or moved draws as it is. */
    public static RenderEffect createBlurEffect(float radiusX, float radiusY, Shader.TileMode edges) {
        if (atLeastS()) return RenderEffect.createBlurEffect(radiusX, radiusY, edges);
        return null;
    }

    public static RenderEffect createOffsetEffect(float offsetX, float offsetY) {
        if (atLeastS()) return RenderEffect.createOffsetEffect(offsetX, offsetY);
        return null;
    }

    /** False: the node did not change. */
    public static boolean setRenderEffect(RenderNode node, RenderEffect effect) {
        if (atLeastS()) return node.setRenderEffect(effect);
        return false;
    }

    // Location and networking

    public static boolean isMock(Location location) {
        if (atLeastS()) return location.isMock();
        return location.isFromMockProvider();
    }

    /** An app cannot mark a location as a mock before API 31. */
    public static void setMock(Location location, boolean mock) {
        if (atLeastS()) location.setMock(mock);
    }

    public static int[] getCapabilities(NetworkRequest request) {
        if (atLeastS()) return request.getCapabilities();
        int[] capabilities = new int[64];
        int count = 0;
        for (int capability = 0; capability < 64; capability++) {
            if (request.hasCapability(capability)) capabilities[count++] = capability;
        }
        return Arrays.copyOf(capabilities, count);
    }

    /**
     * Before API 31 Android refuses a capability that it does not know, such as NOT_VCN_MANAGED, which Google's
     * notification code removes for its background jobs. There a request never has it.
     */
    public static NetworkRequest.Builder removeCapability(NetworkRequest.Builder request, int capability) {
        try {
            return request.removeCapability(capability);
        } catch (IllegalArgumentException ex) {
            if (atLeastS()) throw ex;
            return request;
        }
    }

    public static int[] getTransportTypes(NetworkRequest request) {
        if (atLeastS()) return request.getTransportTypes();
        int[] transports = new int[32];
        int count = 0;
        for (int transport = 0; transport < 32; transport++) {
            if (request.hasTransport(transport)) transports[count++] = transport;
        }
        return Arrays.copyOf(transports, count);
    }

    // Process and user

    public static StrictMode.VmPolicy.Builder permitUnsafeIntentLaunch(StrictMode.VmPolicy.Builder policy) {
        if (atLeastS()) return policy.permitUnsafeIntentLaunch();
        return policy;
    }

    /**
     * Maps restores a route only for the user in the foreground. DiLink runs every app as the car's one user, and
     * the app cannot ask before API 31.
     */
    public static boolean isUserForeground(UserManager users) {
        if (atLeastS()) return users.isUserForeground();
        return true;
    }

    // Views and accessibility

    /** The corners of the display are not known before API 31. */
    public static RoundedCorner getRoundedCorner(Display display, int position) {
        if (atLeastS()) return display.getRoundedCorner(position);
        return null;
    }

    public static RoundedCorner getRoundedCorner(WindowInsets insets, int position) {
        if (atLeastS()) return insets.getRoundedCorner(position);
        return null;
    }

    /** Before API 31 only the cutout's bounding rectangles are known. */
    public static Path getCutoutPath(DisplayCutout cutout) {
        if (atLeastS()) return cutout.getCutoutPath();
        return null;
    }

    /** No privacy indicator (camera and microphone dot) before API 31. */
    public static Rect getPrivacyIndicatorBounds(WindowInsets insets) {
        if (atLeastS()) return insets.getPrivacyIndicatorBounds();
        return null;
    }

    /** One sound per direction before API 31, repeated or not. */
    public static int getConstantForFocusDirection(int direction, boolean repeating) {
        if (atLeastS()) return SoundEffectConstants.getConstantForFocusDirection(direction, repeating);
        return SoundEffectConstants.getContantForFocusDirection(direction);
    }

    public static void clearViewTranslationCallback(View view) {
        if (atLeastS()) view.clearViewTranslationCallback();
    }

    /** As androidx EdgeEffectCompat below API 31: the edge glow has no distance. */
    public static float getDistance(EdgeEffect edge) {
        if (atLeastS()) return edge.getDistance();
        return 0;
    }

    /** As androidx EdgeEffectCompat below API 31: the glow takes the whole pull. */
    public static float onPullDistance(EdgeEffect edge, float deltaDistance, float displacement) {
        if (atLeastS()) return edge.onPullDistance(deltaDistance, displacement);
        edge.onPull(deltaDistance, displacement);
        return deltaDistance;
    }

    /** As androidx AccessibilityActionCompat below API 32: an action with the same id. */
    public static AccessibilityAction getActionDragStart() {
        if (atLeastS2()) return AccessibilityAction.ACTION_DRAG_START;
        return new AccessibilityAction(android.R.id.accessibilityActionDragStart, null);
    }

    public static AccessibilityAction getActionDragDrop() {
        if (atLeastS2()) return AccessibilityAction.ACTION_DRAG_DROP;
        return new AccessibilityAction(android.R.id.accessibilityActionDragDrop, null);
    }

    public static AccessibilityAction getActionDragCancel() {
        if (atLeastS2()) return AccessibilityAction.ACTION_DRAG_CANCEL;
        return new AccessibilityAction(android.R.id.accessibilityActionDragCancel, null);
    }
}
