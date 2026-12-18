package app.dutchpharaoh.extension.gearslip;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * A bell button in the car's nav bar, left of the clock, that opens a screen with only the
 * phone's notifications. It lights up when a notification came in since the notifications were
 * last on screen. The dashboard
 * (weather, agenda, notifications) stays as it is.
 *
 * Gearslip 0.4.0-alpha still has a Notifications screen, but nothing opens it any more, and
 * without a reply target it shows the dashboard. This reuses it: the bell opens it, and while it
 * is the current screen the dashboard leaves out the weather and the agenda.
 *
 * Gearslip's classes are reached by reflection; if that fails the bell is left out and the
 * dashboard stays complete.
 *
 * Called from bytecode added by the "Notifications button" patch.
 */
@SuppressWarnings("unused")
public final class NotificationsButtonPatch {
    private static final String CAR = "app.seb3thehacker.gearslip.car.";

    /** Whether the dashboard being composed belongs to the Notifications screen. */
    private static volatile boolean notificationsOnly;

    /** Gearslip's R.string.notif_title ("Notifications", "Meldingen"); 0 until looked up. */
    private static int titleRes;

    private static Method navItem;
    private static Method bellIcon;
    private static Method push;
    private static Method getCurrent;
    private static Method consume;
    private static Object localNavigator;
    private static Constructor<?> notificationsScreen;
    private static Class<?> function0;
    private static Class<?> notificationsScreenClass;
    private static Method collectAsState;
    private static Method stateValue;
    private static Object historyFlow;
    private static Class<?> dashboardScreenClass;

    /** postedAt of the newest notification that was on screen; newer ones light the bell. */
    private static volatile long seenPostedAt;
    private static Method spacer;
    private static Object gap;

    /**
     * Class.forName for Gearslip's own Kotlin classes. R8 turns Class.forName with a fixed name
     * into a direct reference, which pulled empty copies of kotlin.* classes into the extension.
     * The extension is merged into every app this bundle patches, and in Waze those empty copies
     * replaced the real Kotlin classes of other bundles' extensions, so Waze crashed at start.
     */
    private static Class<?> appClass(String name) throws ClassNotFoundException {
        return Class.forName(name);
    }

    /**
     * Icons.Filled.Notifications. R8 merges the icon's getter into an unrelated Kotlin class, which
     * differs per Gearslip build: kotlin.io.CloseableKt in 0.5.4-alpha.
     */
    private static Method notificationsIcon() throws Exception {
        for (String name : new String[]{"kotlin.io.CloseableKt", "kotlin.time.DurationKt"}) {
            try {
                return appClass(name).getMethod("getNotifications");
            } catch (ClassNotFoundException | NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException("getNotifications");
    }

    /** Space between the bell and the clock, in dp. */
    private static final float GAP_DP = 8f;

    private NotificationsButtonPatch() {
    }

    /** Looks up Gearslip's R.string.notif_title by name. */
    private static int titleRes() {
        if (titleRes == 0) {
            try {
                Object application = Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                Object resources = application.getClass().getMethod("getResources").invoke(application);
                String packageName = (String) application.getClass().getMethod("getPackageName").invoke(application);
                titleRes = (Integer) resources.getClass()
                        .getMethod("getIdentifier", String.class, String.class, String.class)
                        .invoke(resources, "notif_title", "string", packageName);
            } catch (Throwable ignored) {
            }
        }
        return titleRes;
    }

    /**
     * Draws the bell: Gearslip's own nav bar button with its "Notifications" icon.
     *
     * @param navigator Gearslip's CarNavigator.
     * @param composer  The current GapComposer.
     */
    public static void bellButton(Object navigator, Object composer) {
        if (navigator == null || composer == null) return;
        try {
            if (navItem == null) {
                Class<?> imageVector = Class.forName("androidx.compose.ui.graphics.vector.ImageVector");
                function0 = appClass("kotlin.jvm.functions.Function0");
                Class<?> gapComposer = Class.forName("androidx.compose.runtime.GapComposer");
                Class<?> carScreen = Class.forName(CAR + "CarScreen");
                notificationsScreenClass = Class.forName(CAR + "CarScreen$Notifications");
                notificationsScreen = notificationsScreenClass.getConstructor(String.class);
                push = navigator.getClass().getMethod("push", carScreen, String.class, int.class);
                getCurrent = navigator.getClass().getMethod("getCurrent");
                bellIcon = notificationsIcon();
                collectAsState = Class.forName("androidx.compose.runtime.Updater").getMethod("collectAsState",
                        appClass("kotlinx.coroutines.flow.StateFlow"), gapComposer, int.class);
                stateValue = Class.forName("androidx.compose.runtime.State").getMethod("getValue");
                historyFlow = Class.forName("app.seb3thehacker.gearslip.notify.CarNotifications")
                        .getField("history").get(null);
                dashboardScreenClass = Class.forName(CAR + "CarScreen$Dashboard");

                Class<?> modifier = Class.forName("androidx.compose.ui.Modifier");
                Object companion = Class.forName("androidx.compose.ui.Modifier$Companion")
                        .getField("$$INSTANCE").get(null);
                gap = Class.forName("androidx.compose.foundation.layout.SizeKt")
                        .getMethod("width-3ABfNKs", modifier, float.class).invoke(null, companion, GAP_DP);
                spacer = Class.forName("androidx.compose.foundation.layout.OffsetKt")
                        .getMethod("Spacer", gapComposer, modifier);

                navItem = Class.forName(CAR + "CarNavBarKt").getMethod(
                        "NavItem", imageVector, boolean.class, function0, gapComposer, int.class);
            }

            Object icon = bellIcon.invoke(null);

            // Lit while a notification came in after the notifications were last on screen
            // (the Notifications screen or the dashboard), and while the Notifications screen is
            // open. Gearslip 0.4 never raises its own unread count, so this follows the
            // notification history instead. Reading the state recomposes the nav bar when a
            // notification comes in.
            Object history = stateValue.invoke(collectAsState.invoke(null, historyFlow, composer, 0));
            long newest = newestPostedAt(history);
            Object current = getCurrent.invoke(navigator);
            boolean onNotifications = notificationsScreenClass.isInstance(current);
            if (onNotifications || dashboardScreenClass.isInstance(current)) seenPostedAt = newest;
            boolean selected = onNotifications || newest > seenPostedAt;

            Object onClick = Proxy.newProxyInstance(
                    function0.getClassLoader(),
                    new Class<?>[]{function0},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "invoke":
                                push.invoke(navigator, notificationsScreen.newInstance((Object) null),
                                        "Notifications", titleRes());
                                return null;
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "equals":
                                return proxy == args[0];
                            case "toString":
                                return "NotificationsButton";
                            default:
                                return null;
                        }
                    });

            navItem.invoke(null, icon, selected, onClick, composer, 0);
            spacer.invoke(null, composer, gap);
        } catch (Throwable ignored) {
            // Leave the bell out.
        }
    }

    /** @return postedAt of the newest notification in Gearslip's history, or 0. */
    private static long newestPostedAt(Object history) {
        long newest = 0;
        if (!(history instanceof Iterable)) return newest;
        for (Object notification : (Iterable<?>) history) {
            try {
                long postedAt = notification.getClass().getField("postedAt").getLong(notification);
                if (postedAt > newest) newest = postedAt;
            } catch (Throwable ignored) {
            }
        }
        return newest;
    }

    /**
     * Called at the start of the dashboard: notes whether it belongs to the Notifications screen.
     *
     * @param composer The current GapComposer.
     */
    public static void dashboardStart(Object composer) {
        boolean only = false;
        try {
            if (consume == null) {
                Class<?> providable = Class.forName("androidx.compose.runtime.ProvidableCompositionLocal");
                consume = composer.getClass().getMethod("consume", providable);
                localNavigator = Class.forName(CAR + "CarNavigatorKt").getField("LocalCarNavigator").get(null);
                notificationsScreenClass = Class.forName(CAR + "CarScreen$Notifications");
            }
            Object navigator = consume.invoke(composer, localNavigator);
            if (navigator != null) {
                Object current = navigator.getClass().getMethod("getCurrent").invoke(navigator);
                only = notificationsScreenClass.isInstance(current);
            }
        } catch (Throwable ignored) {
        }
        notificationsOnly = only;
    }

    /** @return Whether the dashboard shows its weather and agenda cards. */
    /**
     * The clock chip's selected state: Gearslip lights it on the dashboard and on the
     * Notifications screen. The Notifications screen now has the bell, so the clock stays dark there.
     */
    public static boolean clockSelected(boolean selected, Object navigator) {
        try {
            Class<?> screen = notificationsScreenClass;
            if (screen == null) {
                screen = Class.forName(CAR + "CarScreen$Notifications");
                notificationsScreenClass = screen;
            }
            Object current = navigator.getClass().getMethod("getCurrent").invoke(navigator);
            if (screen.isInstance(current)) return false;
        } catch (Throwable ignored) {
        }
        return selected;
    }

    public static boolean showDashboardCards() {
        return !notificationsOnly;
    }

    /**
     * @return No label above the notification list on the Notifications screen (the screen's own
     * title already says "Notifications"), else {@code title}.
     */
    public static String sectionTitle(String title) {
        return notificationsOnly ? "" : title;
    }

    /** @return The dashboard's title: "Notifications" on the Notifications screen, else {@code res}. */
    public static int dashboardTitle(int res) {
        if (!notificationsOnly) return res;
        int title = titleRes();
        return title != 0 ? title : res;
    }
}
