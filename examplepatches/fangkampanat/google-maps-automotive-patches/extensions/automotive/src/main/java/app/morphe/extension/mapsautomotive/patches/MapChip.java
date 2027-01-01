package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;

/**
 * The car's speed and battery on the map (patch "Battery icon"; a switch in its Settings dialog, on by default).
 * <p>
 * One small pill at a corner away from Maps' cards, the bottom one by default (bottom left on a right-hand-drive car),
 * just above Maps' logo and speed limit sign, or the top one (the dialog's choice): the display speed in
 * km/h as the dashboard shows it (BYD SDK, twice a second; none in P) and the battery as the dashboard shows it (BYD
 * battery's reading, every 10 s), drawn as the horizontal battery with the number inside, colored by level; on a hybrid
 * also the fuel level behind a pump ({@link BydHybrid}). Only on
 * MapsActivity on the car's main display, full screen or a split-screen pane at least 35% of the display wide (Quick
 * Controls' smaller pane has 40%), or in a launcher's frame ({@link MapLayer#inFrame}) that is not too small. Maps' cards and buttons take about 620 px of a pane, so below 45% the turn card covers
 * the top corner and the pill is at the bottom one whatever the choice, above the trip card where that leaves no room
 * beside it. BYD keeps both panes resumed, so the pill follows Maps' resume and pause there too. Not in
 * picture-in-picture, not in the floating window (LimitedMapsActivity, on its own
 * display) or another small window. Hidden while BYD battery has no fresh reading. A tap opens BYD battery's dialog.
 * The view is added on top of Maps' content and only draws; Maps' screens are not changed.
 * <p>
 * Nothing runs while the switch is off or BYD battery is not running in this process (not a BYD, BYD battery off, or
 * DiLink 5 by default): BYD battery starts with Maps or not at all, so the pill could never show. While it is on and
 * Maps is in front, a main-thread tick every 0.5 s does the
 * cheap checks and asks a background thread for the speed and gear; a few failed reads in a row keep the last values,
 * so one SDK miss does not make the pill jump.
 */
final class MapChip {
    private static final String TAG = "MorpheBatteryIcon";
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    private static final long TICK_MS = 500, HUNG_MS = 2000;
    /** Failed reads in a row that keep the last speed, and the last gear (as the floating window). */
    private static final int SPEED_MISSES = 3, GEAR_MISSES = 5;
    /** The smallest share of the display's width and height Maps' content may have for the pill (split-screen panes). */
    private static final float MIN_WIDTH = .35f, MIN_HEIGHT = .5f;
    /** Below this share of the display's width there is no room for the pill beside Maps' turn card. */
    private static final float TOP_WIDTH = .45f;
    /**
     * The same for a launcher's frame, whose display is no larger than itself, in dp: the width of 35% and 45% of the
     * Dolphin's display, the least height, and the least height below that 45%, where the pill goes between Maps' cards.
     */
    private static final int FRAME_WIDTH_DP = 530, FRAME_TOP_WIDTH_DP = 690, FRAME_HEIGHT_DP = 300, FRAME_NARROW_HEIGHT_DP = 400;
    /** Maps' boxes at the bottom corner on the map's side (300005.E): its speed limit sign and, under it, its logo. */
    private static final MapsBox[] MAPS_BOXES = {new MapsBox("speed_limit_view"), new MapsBox("watermark_view")};
    /** Maps' trip card during guidance, at the bottom beside the button column (300005.E). */
    private static final MapsBox TRIP_CARD = new MapsBox("status_card_view");
    /** The pill's bottom margin when Maps has no such ids: clears Maps' logo (80 px at 1.5 to 1.69 px per dp). */
    private static final int FIXED_BOTTOM_DP = 56;
    /** boxTop's answers: no box shown at the pill's corner, or no such id in this Maps. */
    private static final int NOT_THERE = -1, NO_ID = -2;
    private static final Runnable TICK = MapChip::tick;

    // Main thread.
    private static boolean installed, ticking, reading, hungLogged;
    private static long readingSince;
    /** The display's size, read when Maps' content had the size beside it; 0 before a resume's first check. */
    private static int screenWidth, screenHeight, contentWidth, contentHeight;
    /** Maps is in a launcher's frame, as {@link #hideReason} last saw it. */
    private static boolean framed;
    private static Application application;
    private static Handler main, reads;
    private static WeakReference<Activity> front = new WeakReference<>(null);
    private static WeakReference<Chip> chip = new WeakReference<>(null);
    /** Where the pill went last: "below_cards" (under Maps' cards) or "on_top"; null before it was placed. */
    private static volatile String layer;
    /** Why attach() gave no pill: "no content view", or "no map layer" while Maps builds its views. */
    private static String notAttached = "no content view";
    /**
     * Where the pill went last: "top", "above_trip_card" (no room beside it), "above_maps_box" (just above Maps' logo
     * and speed limit sign), "bottom" (none of them at that corner) or "bottom_fixed" (no such ids for the logo and the
     * sign: a fixed margin); null before it was placed.
     */
    private static volatile String position;
    // The reading thread.
    private static BydGear gear;
    private static boolean gearTried;
    private static int lastGear = BydGear.UNKNOWN, gearMisses, speedMisses;
    private static double lastReadSpeed = Double.NaN;
    // For the report.
    private static volatile String gearStatus = "not read", hidden = "not started";
    private static volatile boolean shown;
    private static volatile int shows, hung, lastSpeed = -1, lastPercent = -1, lastFuel = -1, maxSpeed = -1;

    private MapChip() {
    }

    /** From BatteryIcon's injection point at the start of MapsActivity's onCreate: follows Maps' screens from then on. */
    static void install(Activity activity) {
        try {
            if (installed || !SafeMode.on(activity, SafeMode.BATTERY_ICON)) return;
            installed = true;
            application = activity.getApplication();
            main = new Handler(Looper.getMainLooper());
            application.registerActivityLifecycleCallbacks(new Lifecycle());
            ReportLog.i(TAG, "speed and battery on the map " + (BatteryIcon.mapOn(activity) ? "on" : "off in Settings"));
        } catch (Throwable error) {
            ReportLog.w(TAG, "speed and battery on the map not installed", error);
        }
    }

    /** Whether the pill can show in this process (installed: Battery icon's switch was on when Maps started). */
    static boolean installed() {
        return installed;
    }

    /** From the dialog's switch, main thread: starts or stops at once. */
    static void switched(boolean on) {
        if (!installed) return;
        if (on) {
            if (front.get() != null) start();
        } else {
            stop();
            hide("switched off");
        }
    }

    private static boolean isMaps(Activity activity) {
        return MAPS_ACTIVITY.equals(activity.getClass().getName());
    }

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            if (!isMaps(activity)) return;
            try {
                front = new WeakReference<>(activity);
                screenWidth = 0;
                if (BatteryIcon.mapOn(activity)) start();
            } catch (Throwable error) {
                ReportLog.w(TAG, "speed and battery on the map not started", error);
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (front.get() != activity) return;
            front = new WeakReference<>(null);
            stop();
            hide("Maps paused");
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            Chip view = chip.get();
            if (view != null && view.getContext() == activity) chip = new WeakReference<>(null);
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
    }

    private static void start() {
        if (ticking) return;
        if (!BydBatteryPatch.reads()) {
            hide("BYD battery off");
            return;
        }
        ticking = true;
        main.post(TICK);
    }

    private static void stop() {
        ticking = false;
        main.removeCallbacks(TICK);
    }

    // Main thread, every TICK_MS while the switch is on and MapsActivity is resumed: the cheap checks here, the BYD
    // reads on their own thread.
    private static void tick() {
        if (!ticking) return;
        Activity activity = front.get();
        if (activity == null || activity.isFinishing()) {
            ticking = false;
            return;
        }
        main.postDelayed(TICK, TICK_MS);
        try {
            String reason = hideReason(activity);
            if (reason != null) {
                hide(reason);
                return;
            }
            if (reading) {
                // A BYD call that does not come back: the battery alone, so no old speed stays on screen.
                if (SystemClock.elapsedRealtime() - readingSince > HUNG_MS) {
                    if (!hungLogged) {
                        hungLogged = true;
                        hung++;
                        ReportLog.w(TAG, "speed read did not come back within " + HUNG_MS + " ms, battery only");
                    }
                    show(Double.NaN, BydGear.UNKNOWN, BydBatteryPatch.shownPercent(), BydBatteryPatch.shownFuel());
                }
                return;
            }
            reading = true;
            readingSince = SystemClock.elapsedRealtime();
            reads().post(() -> {
                double speed = readSpeed();
                int gearRead = readGear();
                int percent = BydBatteryPatch.shownPercent(), fuel = BydBatteryPatch.shownFuel();
                main.post(() -> {
                    reading = false;
                    hungLogged = false;
                    show(speed, gearRead, percent, fuel);
                });
            });
        } catch (Throwable error) {
            hide("failed");
            ReportLog.w(TAG, "speed and battery on the map failed", error);
        }
    }

    private static Handler reads() {
        if (reads == null) {
            HandlerThread thread = new HandlerThread("MorpheMapSpeed", Process.THREAD_PRIORITY_BACKGROUND);
            thread.start();
            reads = new Handler(thread.getLooper());
        }
        return reads;
    }

    /** Why the pill is hidden now, or null to show it. Main thread; a binder call only when the content's size changed. */
    private static String hideReason(Activity activity) {
        if (!BatteryIcon.mapOn(activity)) return "switched off";
        if (!SafeMode.on(activity, SafeMode.BATTERY_ICON)) return "safe mode";
        if (BydBatteryPatch.shownPercent() < 0 && BydBatteryPatch.shownFuel() < 0) return "no battery reading";
        Display display = activity.getWindowManager().getDefaultDisplay();
        if (display == null) return "no display";
        framed = MapLayer.elsewhere(display);
        if (framed && !MapLayer.inFrame(activity, display)) return "other display";
        if (activity.isInPictureInPictureMode()) return "picture in picture";
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout) || content.getWidth() == 0) return "no content view";
        if (framed) {
            int least = content.getWidth() < M3.px(activity, FRAME_TOP_WIDTH_DP) ? FRAME_NARROW_HEIGHT_DP : FRAME_HEIGHT_DP;
            return content.getWidth() < M3.px(activity, FRAME_WIDTH_DP) || content.getHeight() < M3.px(activity, least) ? "small frame" : null;
        }
        // Again when the content has another size: BYD's screen turns without a new activity or a new resume.
        if (screenWidth == 0 || content.getWidth() != contentWidth || content.getHeight() != contentHeight) {
            DisplayMetrics real = new DisplayMetrics();
            display.getRealMetrics(real);
            screenWidth = real.widthPixels;
            screenHeight = real.heightPixels;
            contentWidth = content.getWidth();
            contentHeight = content.getHeight();
        }
        // Full screen, a split-screen pane of at least 35% of the width (split panes have the full height), or a launcher's window.
        if (content.getWidth() < screenWidth * MIN_WIDTH || content.getHeight() < screenHeight * MIN_HEIGHT) return "narrow window";
        return null;
    }

    // The reading thread: the last speed for a few failed reads in a row.
    private static double readSpeed() {
        double speed;
        try {
            speed = BydBatteryPatch.speedKmh();
        } catch (Throwable error) {
            speed = Double.NaN;
        }
        if (!Double.isNaN(speed)) {
            speedMisses = 0;
            lastReadSpeed = speed;
            return speed;
        }
        return ++speedMisses < SPEED_MISSES ? lastReadSpeed : Double.NaN;
    }

    // The reading thread: the last gear for a few failed reads in a row, as the floating window does.
    private static int readGear() {
        if (!gearTried) {
            gearTried = true;
            if (BydBatteryPatch.isByd()) {
                BydGear reader = new BydGear();
                gearStatus = reader.init(application);
                if (reader.ready()) gear = reader;
            } else {
                gearStatus = "not BYD";
            }
            ReportLog.i(TAG, "gear for the speed on the map: " + gearStatus);
        }
        BydGear reader = gear;
        int read = reader != null ? reader.read() : BydGear.UNKNOWN;
        gearMisses = read == BydGear.UNKNOWN ? gearMisses + 1 : 0;
        lastGear = read != BydGear.UNKNOWN ? read : gearMisses < GEAR_MISSES ? lastGear : BydGear.UNKNOWN;
        return lastGear;
    }

    // Main thread.
    private static void show(double speed, int gearRead, int percent, int fuel) {
        Activity activity = front.get();
        if (!ticking || activity == null) return;
        try {
            if (percent < 0 && fuel < 0) {
                hide("no battery reading");
                return;
            }
            String reason = hideReason(activity);
            if (reason != null) {
                hide(reason);
                return;
            }
            Chip view = attach(activity);
            if (view == null) {
                hide(notAttached);
                return;
            }
            int kmh = Double.isNaN(speed) || gearRead == BydGear.PARK ? -1 : (int) Math.round(speed);
            boolean miles = MapsUnits.miles();
            view.set(kmh >= 0 && miles ? (int) Math.round(speed / MapsUnits.KM_PER_MILE) : kmh, percent, fuel, night(activity),
                    MapsUnits.shown(UiDensityPatch.language(activity)));
            place(activity, view);
            if (view.getVisibility() != View.VISIBLE) {
                view.setVisibility(View.VISIBLE);
                view.post(MusicCard::pillMoved);
            }
            lastSpeed = kmh;
            lastPercent = percent;
            lastFuel = fuel;
            if (kmh > maxSpeed) maxSpeed = kmh;
            if (!shown) {
                shown = true;
                shows++;
                hidden = null;
                ReportLog.i(TAG, "speed and battery on the map shown");
                ReportBuilder.saveSnapshot(application, false);
            }
        } catch (Throwable error) {
            hide("failed");
            ReportLog.w(TAG, "speed and battery on the map not shown", error);
        }
    }

    private static void hide(String reason) {
        Chip view = chip.get();
        if (view != null && view.getVisibility() != View.GONE) {
            view.setVisibility(View.GONE);
            view.post(MusicCard::pillMoved);
        }
        if (shown || !reason.equals(hidden)) {
            boolean was = shown;
            shown = false;
            hidden = reason;
            if (was) {
                ReportLog.i(TAG, "speed and battery on the map hidden: " + reason);
                // At most once a minute: the report then carries the speeds shown up to here.
                if (application != null) ReportBuilder.saveSnapshot(application, false);
            }
        }
    }

    /** Whether Maps shows its night colors now. */
    static boolean night(Context context) {
        Boolean given = ColorScheme.givenNight();
        return given != null ? given : ColorScheme.nightColors(context);
    }

    // The pill under Maps' cards (MapLayer), so the search page and the cards cover it; on top of Maps' content when
    // Maps has no such layer. The one already there, else a new one (again when Maps replaced its views).
    private static Chip attach(Activity activity) {
        View content = activity.findViewById(android.R.id.content);
        notAttached = "no content view";
        if (!(content instanceof FrameLayout)) return null;
        Chip view = chip.get();
        if (view == null || view.getContext() != activity) {
            view = new Chip(activity);
            chip = new WeakReference<>(view);
        }
        String now = MapLayer.place(activity, view, (FrameLayout) content,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), view.dp(3));
        if (now == null) {
            notAttached = "no map layer";
            return null;
        }
        if (!now.equals(layer)) {
            layer = now;
            ReportLog.i(TAG, "pill " + (now.equals("below_cards") ? "under Maps' cards" : "on top of Maps' content"));
        }
        return view;
    }

    /**
     * The pill's top and bottom edge in window coordinates while it shows in the same window as [other], else null (the
     * trip bar keeps clear of it: below a pill at the top, above one at the bottom). Main thread.
     */
    static int[] inWindow(View other) {
        return inWindow(chip.get(), other);
    }

    /** The same for another view of ours, the music card. */
    static int[] inWindow(View view, View other) {
        if (view == null || view.getParent() == null || view.getVisibility() != View.VISIBLE || view.getHeight() == 0) return null;
        if (view.getRootView() != other.getRootView()) return null;
        int[] at = new int[2];
        view.getLocationInWindow(at);
        return new int[]{at[1], at[1] + view.getHeight()};
    }

    /** The pill while it shows as a child of [parent], else null. */
    static View shownIn(ViewGroup parent) {
        Chip view = chip.get();
        return view != null && view.getParent() == parent && view.getVisibility() == View.VISIBLE ? view : null;
    }

    /** Whether the pill goes top right: Maps' cards on the left, which is also Maps' layout before it read the seat. */
    static boolean onRight() {
        return !DriverSide.RIGHT.equals(DriverSide.cardsSide());
    }

    /** A corner's name in our Settings dialogs: the pill's and the music card's. */
    static String cornerLabel(boolean top, boolean right, AppLanguage.Language language) {
        if (language.isThai()) return (right ? "มุมขวา" : "มุมซ้าย") + (top ? "บน" : "ล่าง");
        if (language.isSpanish()) return (top ? "Arriba a la " : "Abajo a la ") + (right ? "derecha" : "izquierda");
        return (top ? "Top " : "Bottom ") + (right ? "right" : "left");
    }

    // A corner away from Maps' cards, 16 dp in. At the top: below a status bar only when the pill's parent lies under
    // it. At the bottom: above a bar under the parent the same way, and just above Maps' logo and speed limit sign
    // when they show at this corner (again each tick: the sign comes and goes).
    private static void place(Activity activity, Chip view) {
        boolean right = onRight();
        View parent = (View) view.getParent();
        // The whole pane's width: the pill's parent leaves out the strip of Maps' buttons.
        boolean top = BatteryIcon.mapAtTop(activity) && activity.findViewById(android.R.id.content).getWidth()
                >= (framed ? M3.px(activity, FRAME_TOP_WIDTH_DP) : screenWidth * TOP_WIDTH);
        int margin = view.dp(16);
        int edge = margin;
        String now = top ? "top" : "bottom";
        if (parent != null) {
            int[] where = new int[2];
            parent.getLocationInWindow(where);
            WindowInsets insets = view.getRootWindowInsets();
            if (top) {
                if (insets != null) edge += Math.max(0, insets.getSystemWindowInsetTop() - where[1]);
            } else {
                Corner corner = corner(activity, view, right, view.widest());
                edge = corner.edge;
                now = corner.rule;
            }
        }
        if (!now.equals(position)) {
            position = now;
            ReportLog.i(TAG, "pill at the " + (right ? "right " : "left ") + now.replace('_', ' '));
        }
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
        int gravity = (top ? Gravity.TOP : Gravity.BOTTOM) | (right ? Gravity.RIGHT : Gravity.LEFT);
        int topMargin = top ? edge : margin, bottomMargin = top ? margin : edge;
        if (params.gravity == gravity && params.topMargin == topMargin && params.bottomMargin == bottomMargin
                && params.leftMargin == margin && params.rightMargin == margin) return;
        params.gravity = gravity;
        params.setMargins(margin, topMargin, margin, bottomMargin);
        view.setLayoutParams(params);
        // The music card and the trip bar keep clear of the pill: placed and drawn again after this layout.
        view.post(MusicCard::pillMoved);
        view.post(TripProgressBar::pillMoved);
    }

    /** A place at the bottom corner: the margin from the parent's bottom, and the rule behind it (the report's position). */
    static final class Corner {
        final int edge;
        final String rule;

        Corner(int edge, String rule) {
            this.edge = edge;
            this.rule = rule;
        }
    }

    /**
     * Where [view], [width] px wide, goes at the bottom corner on [right]'s side of its parent, 16 dp in: above a bar
     * under the parent, just above Maps' logo and speed limit sign when they show there, and above the trip card where
     * that leaves no room beside it.
     */
    static Corner corner(Activity activity, View view, boolean right, int width) {
        View parent = (View) view.getParent();
        int[] where = new int[2];
        parent.getLocationInWindow(where);
        int margin = M3.px(activity, 16), clear = M3.px(activity, 8), edge = margin;
        String rule = "bottom";
        WindowInsets insets = view.getRootWindowInsets();
        int under = view.getRootView().getHeight() - where[1] - parent.getHeight();
        if (insets != null) edge += Math.max(0, insets.getSystemWindowInsetBottom() - under);
        int boxTop = boxTop(activity, parent, where, right);
        if (boxTop == NO_ID) {
            edge += M3.px(activity, FIXED_BOTTOM_DP) - margin;
            rule = "bottom_fixed";
        } else if (boxTop != NOT_THERE) {
            // 4 dp clear of Maps' sign, or of its logo without a sign.
            edge = Math.max(edge, parent.getHeight() - boxTop + M3.px(activity, 4));
            rule = "above_maps_box";
        }
        int cardTop = tripCardTop(activity, parent, where, right, margin + width + clear);
        if (cardTop != NOT_THERE && parent.getHeight() - cardTop + clear > edge) {
            edge = parent.getHeight() - cardTop + clear;
            rule = "above_trip_card";
        }
        return new Corner(edge, rule);
    }

    /** One of Maps' views at the bottom, found by its id. */
    private static final class MapsBox {
        final String name;
        /** -1 before the lookup, 0 when Maps has no such id. */
        int id = -1;
        /** Kept while shown. */
        WeakReference<View> view = new WeakReference<>(null);

        MapsBox(String name) {
            this.name = name;
        }
    }

    /**
     * The top of the higher of Maps' boxes that show at the pill's corner, in [parent]'s coordinates ([where]: the
     * parent in the window); NOT_THERE when neither does, NO_ID when this Maps has neither id.
     */
    private static int boxTop(Activity activity, View parent, int[] where, boolean right) {
        int highest = NO_ID;
        for (MapsBox box : MAPS_BOXES) {
            int top = boxTop(box, activity, parent, where, right);
            if (top == NO_ID || top == NOT_THERE && highest != NO_ID) continue;
            if (highest < 0 || top < highest) highest = top;
        }
        return highest;
    }

    private static int boxTop(MapsBox box, Activity activity, View parent, int[] where, boolean right) {
        View found = find(box, activity, parent);
        if (found == null) return box.id == 0 ? NO_ID : NOT_THERE;
        int[] at = new int[2];
        found.getLocationInWindow(at);
        // Only at the pill's corner: its middle on the pill's half of the parent.
        int middle = at[0] + found.getWidth() / 2 - where[0];
        if (right != (middle > parent.getWidth() / 2)) return NOT_THERE;
        return at[1] - where[1];
    }

    /**
     * The top of Maps' trip card in [parent]'s coordinates when it reaches into the [room] the pill needs from its side,
     * else NOT_THERE. The place on the screen: {@link TripCardEdge} moves the card after its layout.
     */
    private static int tripCardTop(Activity activity, View parent, int[] where, boolean right, int room) {
        View card = find(TRIP_CARD, activity, parent);
        if (card == null || card.getWidth() == 0) return NOT_THERE;
        int[] at = new int[2];
        card.getLocationInWindow(at);
        int left = at[0] - where[0];
        boolean clear = right ? left + card.getWidth() <= parent.getWidth() - room : left >= room;
        return clear ? NOT_THERE : at[1] - where[1];
    }

    /** Maps' view for [box] while it is shown and has a height, else null. */
    private static View find(MapsBox box, Activity activity, View parent) {
        if (box.id < 0) {
            try {
                box.id = MapLayer.id(activity, box.name);
            } catch (Throwable error) {
                box.id = 0;
            }
            if (box.id == 0) ReportLog.w(TAG, "Maps' " + box.name + " not found: the pill does not keep clear of it");
        }
        if (box.id == 0) return null;
        View found = box.view.get();
        if (found == null || !found.isShown() || found.getRootView() != parent.getRootView()) {
            found = shown(parent.getRootView(), box.id);
            box.view = new WeakReference<>(found);
        }
        // Empty without a sign, a logo or a trip. Not a box taller than half the map (another layout reusing the id): the
        // pill would leave its corner.
        return found == null || found.getHeight() == 0 || found.getHeight() > parent.getHeight() / 2 ? null : found;
    }

    // The first shown view with [id] under [view], parents before their children.
    private static View shown(View view, int id) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view.getId() == id) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = shown(group.getChildAt(i), id);
            if (found != null) return found;
        }
        return null;
    }

    private static void openBattery(Activity activity) {
        try {
            if (activity.isFinishing() || !SafeMode.on(activity, SafeMode.BYD_BATTERY)) return;
            BydBatteryPatch.getSettingsAction(activity, null).run();
        } catch (Throwable error) {
            ReportLog.w(TAG, "BYD battery dialog not opened from the map", error);
        }
    }

    /** For the problem report (main process). */
    static JSONObject report(Context context) throws JSONException {
        String reason = hidden;
        int speed = lastSpeed, percent = lastPercent, fuel = lastFuel, max = maxSpeed;
        return new JSONObject()
                .put("on", BatteryIcon.mapOn(context))
                .put("installed", installed)
                .put("shown", shown)
                .put("hidden", reason != null ? reason : JSONObject.NULL)
                .put("shows", shows)
                .put("hung_reads", hung)
                .put("speed_kmh", speed >= 0 ? speed : JSONObject.NULL)
                .put("max_speed_kmh", max >= 0 ? max : JSONObject.NULL)
                .put("percent", percent >= 0 ? percent : JSONObject.NULL)
                .put("fuel_percent", fuel >= 0 ? fuel : JSONObject.NULL)
                .put("gear", gearStatus)
                .put("layer", layer != null ? layer : JSONObject.NULL)
                .put("place", BatteryIcon.mapAtTop(context) ? "top" : "bottom")
                .put("position", position != null ? position : JSONObject.NULL);
    }

    /**
     * The pill: the speed (bold) and "km/h" (or "mph", as Maps), a divider, then the battery with the number inside; only the battery while
     * the speed is unknown or in P. On a hybrid a pump and the fuel level follow. Maps' card colors, night or day, with a
     * 1 dp edge; 44 dp high, with a soft shadow only on top of Maps' content.
     */
    static final class Chip extends View {
        static final int NIGHT_FILL = 0xF2131314, NIGHT_TEXT = 0xFFE3E3E3, NIGHT_UNIT = 0xFF9AA0A6, NIGHT_LINE = 0xFF444746;
        static final int DAY_FILL = 0xFFFFFFFF, DAY_TEXT = 0xFF1F1F1F, DAY_UNIT = 0xFF5F6368, DAY_LINE = 0xFFDADCE0;
        private String unit = "km/h";
        /** The pump is drawn in this square, scaled to {@link #pumpSize}. */
        private static final float PUMP_BOX = 24;
        private final Paint speedPaint = new Paint(Paint.ANTI_ALIAS_FLAG), unitPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
                numberPaint = new Paint(Paint.ANTI_ALIAS_FLAG), linePaint = new Paint(Paint.ANTI_ALIAS_FLAG),
                fuelPaint = new Paint(Paint.ANTI_ALIAS_FLAG), pumpPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path pump = pump();
        private final GradientDrawable pill = new GradientDrawable();
        private final float height, pad, gap, lineMargin, lineWidth, lineHeight, pumpSize;
        private int speed = Integer.MIN_VALUE, percent = -1, fuel = -1;
        private Boolean night;
        private String speedText = "", batteryText = "", fuelText = "";
        private BatteryIcon.Battery battery;

        Chip(Activity activity) {
            super(activity);
            height = dp(44);
            pad = dp(14);
            gap = dp(4);
            lineMargin = dp(11);
            lineWidth = Math.max(1, dp(1.5f));
            lineHeight = dp(22);
            speedPaint.setTypeface(Typeface.DEFAULT_BOLD);
            speedPaint.setTextSize(sp(26));
            unitPaint.setTextSize(sp(14));
            numberPaint.setTextSize(sp(21));
            fuelPaint.setTypeface(Typeface.DEFAULT_BOLD);
            fuelPaint.setTextSize(sp(17));
            pumpSize = dp(21);
            pumpPaint.setStyle(Paint.Style.STROKE);
            pumpPaint.setStrokeCap(Paint.Cap.ROUND);
            pumpPaint.setStrokeJoin(Paint.Join.ROUND);
            pumpPaint.setStrokeWidth(2);
            pill.setCornerRadius(height / 2f);
            setBackground(pill);
            setElevation(dp(3));
            setVisibility(View.GONE);
            setOnClickListener(view -> openBattery(activity));
        }

        int dp(float value) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
        }

        private float sp(float value) {
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, getResources().getDisplayMetrics());
        }

        /**
         * [now] the speed in [units], [level] the battery and [tank] the fuel in percent, -1 for none. Redraws on a change;
         * measures again only when the speed appears or goes, or a level changes.
         */
        void set(int now, int level, int tank, boolean isNight, MapsUnits.Shown units) {
            boolean colors = night == null || night != isNight;
            boolean newUnit = !unit.equals(units.miles ? "mph" : "km/h");
            if (now == speed && level == percent && tank == fuel && !colors && !newUnit) return;
            // The width changes only when the speed appears or goes (P, or no reading); digits and levels keep it.
            boolean resize = (now < 0) != (speed < 0) || speed == Integer.MIN_VALUE || level != percent || tank != fuel || newUnit;
            if (newUnit) unit = units.miles ? "mph" : "km/h";
            if (level != percent) {
                battery = level >= 0 ? new BatteryIcon.Battery(level) : null;
                batteryText = level >= 0 ? level + "%" : "";
                percent = level;
            }
            fuel = tank;
            fuelText = tank >= 0 ? tank + "%" : "";
            speed = now;
            speedText = now >= 0 ? Integer.toString(now) : "";
            if (colors) {
                night = isNight;
                pill.setColor(isNight ? NIGHT_FILL : DAY_FILL);
                // A thin edge in Maps' line color: under Maps' cards the pill has no shadow to set it off a light map.
                pill.setStroke(Math.max(1, dp(1)), isNight ? NIGHT_LINE : DAY_LINE);
                speedPaint.setColor(isNight ? NIGHT_TEXT : DAY_TEXT);
                numberPaint.setColor(isNight ? NIGHT_TEXT : DAY_TEXT);
                fuelPaint.setColor(isNight ? NIGHT_TEXT : DAY_TEXT);
                unitPaint.setColor(isNight ? NIGHT_UNIT : DAY_UNIT);
                pumpPaint.setColor(isNight ? NIGHT_UNIT : DAY_UNIT);
                linePaint.setColor(isNight ? NIGHT_LINE : DAY_LINE);
            }
            setContentDescription(description(now, level, tank, units));
            if (resize) requestLayout();
            invalidate();
        }

        // "Speed 62 km/h, battery 78%", then ", fuel 45%" on a hybrid; without a speed from "Battery" on.
        private static String description(int speed, int battery, int fuel, MapsUnits.Shown units) {
            AppLanguage.Language language = units.language;
            String text = speed >= 0 ? language.choose("Speed ", "ความเร็ว ", "Velocidad ") + speed + " " + units.speed : "";
            if (battery >= 0) text += (text.isEmpty()
                    ? language.choose("Battery ", "แบต ", "Batería ")
                    : language.choose(", battery ", " แบต ", ", batería ")) + battery + "%";
            if (fuel >= 0) text += (text.isEmpty()
                    ? language.choose("Fuel ", "น้ำมัน ", "Combustible ")
                    : language.choose(", fuel ", " น้ำมัน ", ", combustible ")) + fuel + "%";
            return text;
        }

        // A pump from the side: its case with the display, the foot, and the hose with the nozzle.
        private static Path pump() {
            Path path = new Path();
            path.moveTo(4, 21);
            path.lineTo(4, 5);
            path.quadTo(4, 3, 6, 3);
            path.lineTo(11, 3);
            path.quadTo(13, 3, 13, 5);
            path.lineTo(13, 21);
            path.moveTo(2, 21);
            path.lineTo(15, 21);
            path.moveTo(4, 10);
            path.lineTo(13, 10);
            path.moveTo(13, 13);
            path.lineTo(14.5f, 13);
            path.quadTo(16.5f, 13, 16.5f, 15);
            path.lineTo(16.5f, 16.5f);
            path.cubicTo(16.5f, 19.5f, 21, 19.5f, 21, 16.5f);
            path.lineTo(21, 9);
            path.lineTo(17.5f, 5.5f);
            return path;
        }

        // The speed's room: three digits (the SDK's speed stops at 282), the number right-aligned in it, so the pill keeps
        // one width while driving (9 to 10, 99 to 100 and back) and its unit never moves.
        private float speedWidth() {
            return Math.max(speedPaint.measureText(speedText), speedPaint.measureText("000"));
        }

        private float batteryWidth() {
            return battery != null ? battery.getSize(numberPaint, batteryText, 0, batteryText.length(), null) : 0;
        }

        // 0 without a fuel level; two digits' room at least, so 9% and 10% keep one width.
        private float fuelWidth() {
            if (fuel < 0) return 0;
            return (battery != null ? lineMargin : 0) + pumpSize + gap
                    + Math.max(fuelPaint.measureText(fuelText), fuelPaint.measureText("00%"));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(width(speed >= 0), (int) Math.ceil(height));
        }

        private int width(boolean withSpeed) {
            float width = pad + batteryWidth() + fuelWidth() + pad;
            if (withSpeed) width += speedWidth() + gap + unitPaint.measureText(unit) + 2 * lineMargin + lineWidth;
            return (int) Math.ceil(width);
        }

        /** The width with a speed, also in P: the pill does not change its place when the car drives off. */
        int widest() {
            return width(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float x = pad;
            if (speed >= 0) {
                float baseline = height / 2f - (speedPaint.ascent() + speedPaint.descent()) / 2f;
                float room = speedWidth();
                canvas.drawText(speedText, x + room - speedPaint.measureText(speedText), baseline, speedPaint);
                x += room + gap;
                canvas.drawText(unit, x, baseline, unitPaint);
                x += unitPaint.measureText(unit) + lineMargin;
                canvas.drawRect(x, (height - lineHeight) / 2f, x + lineWidth, (height + lineHeight) / 2f, linePaint);
                x += lineWidth + lineMargin;
            }
            if (battery != null) {
                float y = height / 2f - (numberPaint.ascent() + numberPaint.descent()) / 2f;
                battery.draw(canvas, batteryText, 0, batteryText.length(), x, 0, Math.round(y), (int) height, numberPaint);
                x += batteryWidth() + lineMargin;
            }
            if (fuel >= 0) {
                canvas.save();
                canvas.translate(x, (height - pumpSize) / 2f);
                canvas.scale(pumpSize / PUMP_BOX, pumpSize / PUMP_BOX);
                canvas.drawPath(pump, pumpPaint);
                canvas.restore();
                canvas.drawText(fuelText, x + pumpSize + gap, height / 2f - (fuelPaint.ascent() + fuelPaint.descent()) / 2f, fuelPaint);
            }
        }
    }
}
