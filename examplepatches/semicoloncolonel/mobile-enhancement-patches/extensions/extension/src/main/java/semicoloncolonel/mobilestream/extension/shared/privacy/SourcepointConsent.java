package semicoloncolonel.mobilestream.extension.shared.privacy;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * Answers Sourcepoint's consent messages with "Reject all" in any app that
 * bundles Sourcepoint's Android SDK (com.sourcepoint.cmplibrary), before they
 * are shown.
 *
 * When the SDK has downloaded the messages due for the user, it keeps them in
 * a queue and draws them one at a time. The patch calls this class before the
 * SDK draws the next one. Each queued message is answered with the SDK's
 * public rejectAll(campaign), which saves the choice on Sourcepoint's servers
 * and tells the app consent is ready, and the queue is emptied so nothing is
 * drawn. The privacy manager, which the user opens from the app's settings,
 * does not use the queue and still opens, so a choice made there is kept.
 *
 * Two SDK builds are handled:
 * - SpConsentLibMobileCore (7.x on Sourcepoint's mobile-core, Bumble 5.495.0):
 *   the queue is the messagesToDisplay field, read in renderNextMessageIfAny.
 * - SpConsentLibImpl (older 7.x, Bumble For Friends 5.439.0): the queue is the
 *   first parameter of moveToNextCampaign.
 *
 * The SDK is called by reflection, so no Sourcepoint classes are needed to
 * build this.
 */
@SuppressWarnings("unused")
public final class SourcepointConsent {
    private static final String TAG = "MSP-Sourcepoint";

    private SourcepointConsent() {
    }

    /**
     * Called at the start of SpConsentLibMobileCore.renderNextMessageIfAny.
     * Returns true when the queued messages were answered and nothing should be drawn.
     */
    public static boolean rejectQueuedMessages(Object lib) {
        try {
            Field field = lib.getClass().getDeclaredField("messagesToDisplay");
            field.setAccessible(true);
            Object queue = field.get(lib);
            if (!(queue instanceof Collection) || ((Collection<?>) queue).isEmpty()) return false;

            Set<Object> coreTypes = new LinkedHashSet<>();
            for (Object message : (Collection<?>) queue) {
                coreTypes.add(message.getClass().getMethod("getType").invoke(message));
            }
            List<Object> campaigns = new ArrayList<>();
            for (Object coreType : coreTypes) campaigns.add(fromCore(lib, coreType));
            Method rejectAll = rejectAll(lib);
            if (rejectAll == null) return false;

            ((Collection<?>) queue).clear();
            for (Object campaign : campaigns) rejectAll.invoke(lib, campaign);
            Log.i(TAG, "Rejected " + campaigns);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Could not answer the consent message", t);
            return false;
        }
    }

    /**
     * Called at the start of SpConsentLibImpl.moveToNextCampaign with its queue.
     * Returns true when the queued campaigns were answered and nothing should be drawn.
     */
    public static boolean rejectQueuedCampaigns(Object lib, Object queue) {
        try {
            if (!(queue instanceof Queue) || ((Queue<?>) queue).isEmpty()) return false;

            Set<Object> campaigns = new LinkedHashSet<>();
            for (Object campaign : (Queue<?>) queue) {
                campaigns.add(campaign.getClass().getMethod("getType").invoke(campaign));
            }
            Method rejectAll = rejectAll(lib);
            if (rejectAll == null) return false;

            ((Queue<?>) queue).clear();
            for (Object campaign : campaigns) rejectAll.invoke(lib, campaign);
            Log.i(TAG, "Rejected " + campaigns);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Could not answer the consent message", t);
            return false;
        }
    }

    /** The SDK's public rejectAll(CampaignType). */
    private static Method rejectAll(Object lib) {
        for (Method method : lib.getClass().getMethods()) {
            if (method.getName().equals("rejectAll") && method.getParameterTypes().length == 1) return method;
        }
        return null;
    }

    /** Converts a mobile-core SPCampaignType to the CampaignType rejectAll takes. */
    private static Object fromCore(Object lib, Object coreType) throws Exception {
        Method rejectAll = rejectAll(lib);
        if (rejectAll == null) throw new NoSuchMethodException("rejectAll");
        Class<?> campaignType = rejectAll.getParameterTypes()[0];
        Object companion = campaignType.getField("Companion").get(null);
        for (Method method : companion.getClass().getMethods()) {
            if (method.getName().equals("fromCore") && method.getParameterTypes().length == 1) {
                return method.invoke(companion, coreType);
            }
        }
        throw new NoSuchMethodException("CampaignType.Companion.fromCore");
    }
}
