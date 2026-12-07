// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudGo.java
// Java / Android API 26+ / Local Go+ configuration flags, upsell/plan-transition hiding & client ad/placement suppression

package app.zaxor.extension.soundcloud;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runtime controller for local SoundCloud Go+ state and {@code /configuration} feature toggles
 * ({@code offline_sync}, {@code no_audio_ads}, {@code hq_audio}), hiding Go upsell &amp; plan
 * conversion screens, and disabling client ad requests and display ad placements.
 * <p>
 * Server-side stream URLs, encrypted offline copies, and high-bitrate audio access remain governed
 * by SoundCloud's servers and the account's real subscription.
 */
@SuppressWarnings("unused")
public final class SoundCloudGo {

    private static final String FEATURE_OFFLINE_SYNC = "offline_sync";
    private static final String FEATURE_NO_AUDIO_ADS = "no_audio_ads";
    private static final String FEATURE_HQ_AUDIO = "hq_audio";

    private static volatile Object cachedGoPlusPlan;
    private static volatile Object cachedHighTier;
    private static volatile Object cachedDisabledPlacement;
    private static volatile Object cachedDisabledDisplayVariant;
    private static volatile Object cachedUpsellNone;

    private SoundCloudGo() {
    }

    public static boolean isEnabled() {
        return SoundCloudSettings.isActive("soundcloud_go");
    }

    public static boolean isPlanOverrideActive() {
        return isEnabled() && SoundCloudSettings.isGoPlanOverrideEnabled();
    }

    public static boolean shouldHideUpsells() {
        return isEnabled() && SoundCloudSettings.isGoHideUpsellsEnabled();
    }

    public static boolean shouldDisableAds() {
        return isEnabled() && SoundCloudSettings.isGoDisableAdsEnabled();
    }

    public static boolean shouldBlockInAppPromos() {
        return SoundCloudSettings.isActive("block_in_app_promos");
    }

    public static boolean filterInlineUpsellBanner(boolean stockValue) {
        return (shouldBlockInAppPromos() || shouldHideUpsells()) ? false : stockValue;
    }

    /** Zeroes the display placement enabled flag inside kotlinx.serialization constructors when ads are disabled. */
    public static boolean filterDisplayPlacementEnabled(boolean stockEnabled) {
        return shouldDisableAds() ? false : stockEnabled;
    }

    /** Returns true when client audio/queue-start/interstitial/banner ad pipelines should be bypassed. */
    public static boolean isAdsBlocked() {
        return shouldDisableAds() || (isEnabled() && SoundCloudSettings.isGoNoAudioAdsEnabled());
    }

    /**
     * Hook for {@code PromotedAdsOperations.e(...)}: when ads are blocked, returns a single-element list
     * containing only the track itself so no ad item is ever inserted into the play queue.
     */
    public static List<Object> trackWithoutAds(Object track) {
        if (!isAdsBlocked() || track == null) {
            return null;
        }
        return Collections.singletonList(track);
    }

    /** Suppresses plan-transition forced app restarts while local Go+ override is active. */
    public static boolean shouldBlockAppRestart() {
        if (!isEnabled()) {
            return false;
        }
        SoundCloudLogger.warn("Blocked SoundCloud plan-transition RestartApp", new Throwable("RestartApp caller"));
        return true;
    }

    /** Filters {@code FeatureStorage.b(name)} for the three /configuration toggles. */
    public static boolean filterFeatureEnabled(String name, boolean stockValue) {
        int override = filterFeatureOverride(name);
        return override >= 0 ? (override != 0) : stockValue;
    }

    /**
     * Returns {@code 1} to force true, {@code 0} to force false, or {@code -1} to keep stock
     * behaviour in {@code FeatureStorage.b(String)}.
     */
    public static int filterFeatureOverride(String name) {
        if (!isEnabled() || name == null) {
            return -1;
        }
        switch (name) {
            case FEATURE_OFFLINE_SYNC:
                return SoundCloudSettings.isGoOfflineSyncEnabled() ? 1 : 0;
            case FEATURE_NO_AUDIO_ADS:
                return SoundCloudSettings.isGoNoAudioAdsEnabled() ? 1 : 0;
            case FEATURE_HQ_AUDIO:
                return SoundCloudSettings.isGoHqAudioEnabled() ? 1 : 0;
            default:
                return -1;
        }
    }

    public static boolean isHqAudioEnabled(boolean stockValue) {
        return filterFeatureEnabled(FEATURE_HQ_AUDIO, stockValue);
    }

    public static boolean isOfflineSyncEnabled(boolean stockValue) {
        return filterFeatureEnabled(FEATURE_OFFLINE_SYNC, stockValue);
    }

    public static boolean shouldShowUpsell(boolean stockValue) {
        return shouldHideUpsells() ? false : stockValue;
    }

    public static boolean shouldRequestAds(boolean stockValue) {
        if (shouldDisableAds()) {
            return false;
        }
        if (isEnabled() && SoundCloudSettings.isGoNoAudioAdsEnabled()) {
            return false;
        }
        return stockValue;
    }

    /** Transforms {@code List<Feature>} from {@code /configuration} before persistence. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List transformFeatures(List features) {
        if (!isEnabled() || features == null || features.isEmpty()) {
            return features;
        }
        Object highTier = resolveTierConstant();
        for (Object feature : features) {
            if (feature == null) continue;
            try {
                String name = (String) invokeNoArg(feature, "getName");
                if (!FEATURE_OFFLINE_SYNC.equals(name)
                        && !FEATURE_NO_AUDIO_ADS.equals(name)
                        && !FEATURE_HQ_AUDIO.equals(name)) {
                    continue;
                }
                boolean enabled = filterFeatureEnabled(name, true);
                setField(feature, "enabled", enabled);
                if (enabled && highTier != null && SoundCloudSettings.isGoPlanOverrideEnabled()) {
                    Object rawTiers = invokeNoArg(feature, "getTiers");
                    if (rawTiers instanceof List) {
                        List tiers = (List) rawTiers;
                        if (!tiers.contains(highTier)) {
                            List updated = new ArrayList(tiers);
                            updated.add(highTier);
                            invokeOneArg(feature, "setTiers", List.class, updated);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return features;
    }

    public static Object resolveConsumerPlan(Object stockPlan) {
        if (!isPlanOverrideActive()) {
            return stockPlan;
        }
        Object goPlus = resolveConsumerPlanConstant();
        return goPlus != null ? goPlus : stockPlan;
    }

    public static Object resolveTier(Object stockTier) {
        if (!isPlanOverrideActive()) {
            return stockTier;
        }
        Object high = resolveTierConstant();
        return high != null ? high : stockTier;
    }

    /** Overrides {@code UserConsumerPlan.<init>} tier string to {@code "high_tier"} when Go+ plan override is active. */
    public static String resolvePlanTierString(String stockTier) {
        return isPlanOverrideActive() ? "high_tier" : stockTier;
    }

    /** Overrides {@code UserConsumerPlan.<init>} plan code to {@code "go-plus"} when Go+ plan override is active. */
    public static String resolvePlanCode(String stockPlan) {
        return isPlanOverrideActive() ? "go-plus" : stockPlan;
    }

    /** Overrides {@code UserConsumerPlan.<init>} display title to {@code "SoundCloud Go+"} when Go+ plan override is active. */
    public static String resolvePlanTitle(String stockTitle) {
        return isPlanOverrideActive() ? "SoundCloud Go+" : stockTitle;
    }

    /**
     * Clears upsell offers on {@code UserConsumerPlan} before persistence without mutating
     * {@code currentTier} or {@code currentConsumerPlan} in place (which would trigger
     * {@code TierChangeDetector} / {@code PlanTransitionManager} to restart the app).
     */
    public static Object transformUserConsumerPlan(Object userConsumerPlan) {
        if (!isEnabled() || userConsumerPlan == null) {
            return userConsumerPlan;
        }
        try {
            if (SoundCloudSettings.isGoHideUpsellsEnabled()) {
                setField(userConsumerPlan, "consumerPlanUpsell", Collections.emptyList());
            }
        } catch (Throwable ignored) {
        }
        return userConsumerPlan;
    }

    /** Disables every display ad placement configuration when client ad suppression is active. */
    public static Object filterAdPlacementConfig(Object stockConfig) {
        if (!shouldDisableAds() || stockConfig == null) {
            return stockConfig;
        }
        Object disabled = cachedDisabledPlacement;
        if (disabled != null) {
            return disabled;
        }
        try {
            Class<?> cls = stockConfig.getClass();
            for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 3 && params[0] == boolean.class) {
                    ctor.setAccessible(true);
                    disabled = ctor.newInstance(false, null, null);
                    cachedDisabledPlacement = disabled;
                    return disabled;
                }
            }
            setField(stockConfig, "a", false);
        } catch (Throwable ignored) {
        }
        return stockConfig;
    }

    /** Forces {@code DisplayAdFeatures$Variant.c} (disabled) when client ad suppression is active. */
    public static Object filterDisplayAdVariant(Object stockVariant) {
        if (!shouldDisableAds() || stockVariant == null) {
            return stockVariant;
        }
        Object disabled = cachedDisabledDisplayVariant;
        if (disabled != null) {
            return disabled;
        }
        try {
            Field f = stockVariant.getClass().getField("c");
            disabled = f.get(null);
            if (disabled != null) {
                cachedDisabledDisplayVariant = disabled;
                return disabled;
            }
        } catch (Throwable ignored) {
        }
        return stockVariant;
    }

    /** Forces {@code UpsellType$None.INSTANCE} for navbar/toolbar upsells when hiding upsells. */
    public static Object filterUpsellType(Object stockUpsellType) {
        if (!shouldHideUpsells() || stockUpsellType == null) {
            return stockUpsellType;
        }
        Object none = cachedUpsellNone;
        if (none != null) {
            return none;
        }
        try {
            Class<?> cls = Class.forName("com.soundcloud.android.upsell.UpsellType$None");
            none = cls.getField("INSTANCE").get(null);
            if (none != null) {
                cachedUpsellNone = none;
                return none;
            }
        } catch (Throwable ignored) {
        }
        return stockUpsellType;
    }

    private static Object resolveConsumerPlanConstant() {
        Object cached = cachedGoPlusPlan;
        if (cached != null) return cached;
        try {
            Class<?> cls = Class.forName("com.soundcloud.android.configuration.plans.ConsumerPlan");
            cached = cls.getField("GO_PLUS").get(null);
            cachedGoPlusPlan = cached;
        } catch (Throwable ignored) {
        }
        return cached;
    }

    private static Object resolveTierConstant() {
        Object cached = cachedHighTier;
        if (cached != null) return cached;
        try {
            Class<?> cls = Class.forName("com.soundcloud.android.configuration.plans.Tier");
            cached = cls.getField("HIGH").get(null);
            cachedHighTier = cached;
        } catch (Throwable ignored) {
        }
        return cached;
    }

    private static Object invokeNoArg(Object target, String methodName) throws Exception {
        Method m = target.getClass().getMethod(methodName);
        m.setAccessible(true);
        return m.invoke(target);
    }

    private static void invokeOneArg(Object target, String methodName, Class<?> paramType, Object arg) throws Exception {
        Method m = target.getClass().getMethod(methodName, paramType);
        m.setAccessible(true);
        m.invoke(target, arg);
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
