package app.morphe.extension.newx.misc;

import android.content.Context;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import kotlin.jvm.functions.Function0;

import app.morphe.extension.newx.featureswitches.FeatureSwitchStore;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.Utils;

/**
 * Runtime hooks for the editor-managed NewX navigation bar configuration. The drawer row click is
 * captured at runtime because it owns the real navigation logic.
 */
public final class NavBarReplacement {
    private static final String HIDE_BADGES_ID = "newx.content.hidden_navbar_badges";
    private static final String GLASS_BOTTOM_NAV_ID = "newx.navigation.glass_bottom_nav";
    private static final String PERSISTENT_BOTTOM_NAV_DM_ID = "newx.navigation.persistent_bottom_nav_dm";
    private static final String GLASS_BOTTOM_NAV_FLAG = "android_x_lite_glass_bottom_nav_enabled";
    private static final String PERSISTENT_BOTTOM_NAV_DM_FLAG = "android_x_lite_persistent_bottom_nav_dm_enabled";
    private static final Map<String, WeakReference<Function0<?>>> DESTINATION_CLICKS =
            new ConcurrentHashMap<>();
    private static volatile WeakReference<Object> landingComponent = new WeakReference<>(null);
    private static final Map<String, Object> DESTINATION_EVENTS = new ConcurrentHashMap<>();
    @Nullable
    private static volatile LandingEventDispatcher testLandingEventDispatcher;

    @FunctionalInterface
    interface LandingEventDispatcher {
        void dispatch(Object landingComponent, Object event);
    }

    private NavBarReplacement() {
    }

    /**
     * Injection point: applies navigation bar feature switch overrides controlled by user toggles.
     * Runs during {@code SettingsRegistry.load()} right after toggles are registered so overrides
     * are in place before X reads feature switches while still deferring to manual user overrides.
     */
    public static void applyFeatureFlagOverrides() {
        try {
            if (SettingsRegistry.getBooleanOrDefault(GLASS_BOTTOM_NAV_ID, false)) {
                FeatureSwitchStore.registerPatchOverride(GLASS_BOTTOM_NAV_FLAG, true);
            }
            if (SettingsRegistry.getBooleanOrDefault(PERSISTENT_BOTTOM_NAV_DM_ID, false)) {
                FeatureSwitchStore.registerPatchOverride(PERSISTENT_BOTTOM_NAV_DM_FLAG, true);
            }
        } catch (Exception exception) {
            NewXLogger.printException(
                    () -> "Failed to apply NewX navigation bar feature flag overrides",
                    exception
            );
        }
    }

    /** Injection point: captures the drawer row click that performs the real navigation. */
    public static void setDestinationClick(String destinationId, Function0<?> click) {
        if (destinationId == null || click == null) return;
        DESTINATION_CLICKS.put(destinationId, new WeakReference<>(click));
    }

    /**
     * Injection point (item-model drawers): every drawer item row passes its item and click.
     * Only items registered for a destination are kept.
     */
    public static void captureItemClick(Object item, Function0<?> click) {
        if (item == null || click == null) return;
        for (String destinationId : NavBarCatalog.destinationsForItemClass(item.getClass().getName())) {
            DESTINATION_CLICKS.put(destinationId, new WeakReference<>(click));
        }
    }

    /**
     * Injection point: captures the main landing component on cold start so replaced navigation bar
     * items can dispatch drawer destinations before the drawer is ever opened.
     */
    public static void captureLandingComponent(Object component) {
        if (component == null) return;
        landingComponent = new WeakReference<>(component);
    }

    /**
     * Injection point: registers the singleton landing event object for a drawer destination id.
     */
    public static void registerDestinationEvent(String destinationId, Object event) {
        if (destinationId == null || event == null) return;
        DESTINATION_EVENTS.put(destinationId, event);
    }

    /** Injection point: substitutes the icon with the configured destination's icon. */
    public static Object overrideIcon(Object tab, Object originalIcon) {
        String destinationId = configuredDestination(tab);
        if (destinationId == null) return originalIcon;
        NavBarCatalog.Destination destination = NavBarCatalog.destination(destinationId);
        if (destination == null) return originalIcon;
        return destination.icon;
    }

    /** Injection point: substitutes the localized label of the configured navigation bar item. */
    public static String overrideLabel(Object tab, String originalLabel) {
        String destinationId = configuredDestination(tab);
        if (destinationId == null) return originalLabel;
        NavBarCatalog.Destination destination = NavBarCatalog.destination(destinationId);
        if (destination == null) return originalLabel;

        try {
            Context context = Utils.getContext();
            if (context == null) return originalLabel;
            return destination.resolveTitle(context);
        } catch (Exception exception) {
            NewXLogger.printException(
                    () -> "Failed to resolve the NewX navigation bar label",
                    exception
            );
            return originalLabel;
        }
    }

    /** Injection point: returns true if the tab's badge should be cleared. */
    public static boolean shouldClearBadge(Object tab) {
        if (configuredDestination(tab) != null) return true;
        if (tab == null) return false;
        try {
            Set<String> hidden = SettingsRegistry.getStringSetOrDefault(HIDE_BADGES_ID);
            return hidden.contains(tab.toString());
        } catch (Exception exception) {
            NewXLogger.printException(
                    () -> "Failed to read the NewX navigation bar badge setting",
                    exception
            );
            return false;
        }
    }

    /** Injection point: opens the replacement screen instead of changing the selected tab. */
    public static boolean openReplacementFor(Object tab) {
        String destinationId = configuredDestination(tab);
        if (destinationId == null) return false;
        return openDestination(destinationId);
    }

    /**
     * Opens a replacement destination using the captured drawer click when available, falling back
     * to the captured cold-start landing component and registered singleton event when the drawer
     * has not yet been opened.
     */
    static boolean openDestination(String destinationId) {
        if (destinationId == null) return false;
        WeakReference<Function0<?>> clickRef = DESTINATION_CLICKS.get(destinationId);
        Function0<?> click = clickRef == null ? null : clickRef.get();
        if (click != null) {
            try {
                click.invoke();
                return true;
            } catch (Exception exception) {
                NewXLogger.printException(
                        () -> "Failed to open the NewX navigation bar replacement",
                        exception
                );
                return false;
            }
        }
        if (clickRef != null) {
            DESTINATION_CLICKS.remove(destinationId, clickRef);
        }

        return dispatchColdStartDestination(destinationId);
    }

    private static boolean dispatchColdStartDestination(String destinationId) {
        WeakReference<Object> componentRef = landingComponent;
        Object component = componentRef == null ? null : componentRef.get();
        if (component == null) return false;
        Object event = DESTINATION_EVENTS.get(destinationId);
        if (event == null) return false;

        try {
            LandingEventDispatcher override = testLandingEventDispatcher;
            if (override != null) {
                override.dispatch(component, event);
            } else {
                dispatchLandingEvent(component, event);
            }
            return true;
        } catch (Exception exception) {
            NewXLogger.printException(
                    () -> "Failed to dispatch cold-start NewX navigation bar replacement",
                    exception
            );
            return false;
        }
    }

    /**
     * Patched at build time to cast {@code landingComponent} and {@code event} and invoke the
     * landing component's drawer event dispatch method directly.
     */
    private static void dispatchLandingEvent(Object landingComponent, Object event) {
        throw new UnsupportedOperationException("Landing event dispatch bridge not patched");
    }

    /** Package-private test hooks for pure-JVM unit tests. */
    static void setTestLandingEventDispatcher(@Nullable LandingEventDispatcher dispatcher) {
        testLandingEventDispatcher = dispatcher;
    }

    static void setLandingComponentRefForTesting(WeakReference<Object> ref) {
        landingComponent = ref;
    }

    static void resetForTesting() {
        DESTINATION_CLICKS.clear();
        DESTINATION_EVENTS.clear();
        landingComponent = new WeakReference<>(null);
        testLandingEventDispatcher = null;
    }

    /** Only an explicitly assigned slot opens the native bell notifications timeline. */
    public static boolean opensDeviceFollowPosts(Object tab) {
        return NavBarCatalog.DEVICE_FOLLOW_POSTS.equals(configuredDestination(tab));
    }

    private static String configuredDestination(Object tab) {
        if (tab == null) return null;
        return NavBarConfig.shared().destinationFor(tab.toString());
    }
}
