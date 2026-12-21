package app.southstar21.extension.instagram.mascot;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.instagram.settings.StringSetting;
import app.southstar21.extension.instagram.Health;

/**
 * Mascot patch: a small drawn character that lives on the tab bar (or in a bubble, or along
 * the edges), watches your finger, naps when you stop and reacts to likes and long Reels runs.
 * It's a view on top of the main activity a little bigger than itself; touches round its body
 * go through to Instagram. Awake it draws while it moves and breathes, asleep it draws nothing.
 * <p>
 * Started from {@link InstagramHooks#onMainActivityWindowFocusChanged}; off until the user
 * turns it on.
 */
public final class MascotPatch {
    /** Where the mascot records that it stopped working. */
    static final Health.Feature FEATURE = Health.feature("Mascot", "Mascot");

    static final String TAG = "southstar21/Mascot";

    private MascotPatch() {
    }

    // region Settings

    private static String[] characterNames() {
        Mascot.Character[] all = Mascot.Character.values();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) names[i] = all[i].title;
        return names;
    }

    private static String[] wearNames() {
        Mascot.Wear[] all = Mascot.Wear.values();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) names[i] = all[i].title;
        return names;
    }

    private static String[] homeNames() {
        Mascot.Home[] all = Mascot.Home.values();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) names[i] = all[i].title;
        return names;
    }

    // Look
    public static final ChoiceSetting CHARACTER = new ChoiceSetting("mascot_character", "Character",
            "Who keeps you company.", false, characterNames(), null, 0)
            .help("Who keeps you company. Each character looks and moves its own way: Mochi squishes like a "
                    + "soft blob, Bitsy steps like a pocket game pet.");
    public static final ChoiceSetting HUE = new ChoiceSetting("mascot_hue", "Color",
            "Its own colors, or a new shade.", false, Mascot.HUES, null, 0)
            .help("Its own colors, or one of six new shades of them.");
    public static final ChoiceSetting WEAR = new ChoiceSetting("mascot_wear", "Wearing",
            "A little something on its head.", false, wearNames(), null, 0)
            .help("A little something on its head, like a crown, a beanie, headphones or a bow.");
    public static final IntSetting SIZE = new IntSetting("mascot_size", "Size",
            "How big it is on screen.", false, 24, 52, "dp", () -> 36)
            .help("How big it is on screen, from a small sidekick to a big one. On Reels it's a little smaller.");
    public static final StringSetting NAME = new StringSetting("mascot_name", "Its name",
            "What it's called. Empty for the character's name.", "The character's name", 16)
            .help("What it's called when it says hi and in its menu. Leave it empty for the character's own "
                    + "name.");

    // Home
    // Short: its row on the page shares the line with the chosen home's name, and stays one line high.
    public static final ChoiceSetting HOME = new ChoiceSetting("mascot_home", "Where it lives",
            "Its spot on screen.", false, homeNames(), null, 0)
            .help("Where it lives: standing on the bar over your tab, in a floating bubble you can park "
                    + "anywhere, or walking along the edges of the screen.");
    public static final BooleanSetting IN_REELS = new BooleanSetting("mascot_in_reels", "Comes along to Reels",
            "Smaller and dimmer there, never over captions or buttons.", false, true)
            .help("It comes along to Reels, smaller and dimmer, and keeps clear of captions and buttons. Off, "
                    + "it waits outside Reels.")
            .places("Reels");

    // Moves
    public static final IntSetting BOUNCE = new IntSetting("mascot_bounce", "Bounce",
            "How springy its hops and squishes are.", false, 0, 100, "%", () -> 50)
            .help("How springy it is when it hops, lands and squishes: calm and soft at 0, bouncy at 100.");
    public static final IntSetting FOLLOW_RANGE = new IntSetting("mascot_follow_range", "Follow range",
            "How far it goes to look at what you tap.", false, 0, 100, "%", () -> 70)
            .help("How far it wanders over to look at what you tap. At 0 it stays where it is and only looks.");
    public static final IntSetting CHATTINESS = new IntSetting("mascot_chattiness", "Chattiness",
            "How often it glances around and fidgets on its own.", false, 0, 100, "%", () -> 30)
            .help("How often it looks around, blinks and fidgets on its own while you're not touching anything.");
    public static final BooleanSetting FOLLOWS_FINGER = new BooleanSetting("mascot_follows_finger",
            "Follows your finger", "Its eyes follow your touch, and it drifts over to what you tap.", false, true)
            .help("Its eyes follow your finger as you touch the screen, and it drifts over to what you tap.");
    public static final BooleanSetting RUNS_WHILE_SCROLLING = new BooleanSetting("mascot_runs",
            "Runs while you scroll", "Jogs in place, faster as you scroll faster.", false, true)
            .help("It jogs in place while you scroll, faster as you scroll faster, and stops when you do.");

    // Quiet
    public static final IntSetting NAP_AFTER = new IntSetting("mascot_nap_after", "Naps after",
            "Falls asleep when nothing is touched for this long. Asleep, it draws nothing.", false,
            5, 120, "s", () -> 20)
            .help("After this long without a touch it curls up and naps. Asleep it draws nothing, so it costs "
                    + "nothing.");
    public static final BooleanSetting REACTS_TO_LIKES = new BooleanSetting("mascot_likes", "Reacts to likes",
            "Catches a little heart when you double-tap a post.", false, true)
            .help("Double-tap a post to like it and the mascot catches a little heart.");
    public static final BooleanSetting REELS_YAWN = new BooleanSetting("mascot_reels_yawn",
            "Yawns after long Reels runs",
            "One yawn and one gentle line, once per run, when it comes along to Reels.", false, true)
            .help("After a long run of Reels it yawns once and says one gentle line, once per run.")
            .places("Reels");
    public static final IntSetting REELS_MINUTES = new IntSetting("mascot_reels_minutes", "Long run",
            "How long a Reels run is before it yawns.", false, 10, 90, "min", () -> 40)
            .shownWhen(REELS_YAWN)
            .help("How long a run of Reels lasts before it yawns.");

    public static final PatchSettings SETTINGS = new PatchSettings("mascot",
            "Mascot",
            "A little friend on your tab bar. It follows your finger, naps when you stop and catches your likes.",
            MascotPatch::isIncluded,
            // Off until the user turns it on: it adds something to every screen.
            false,
            // No section header: the row says "Where it lives" itself.
            new SettingsGroup((String) null, HOME),
            new SettingsGroup("What it does", FOLLOWS_FINGER, REACTS_TO_LIKES))
            // It comes and goes right away, no restart.
            .switchesLive()
            .beta()
            .header(MascotSheets::pageCard)
            .studio("Mascot studio", MascotStudio::open,
                    new SettingsGroup("Look", CHARACTER, HUE, WEAR, SIZE, NAME),
                    new SettingsGroup("Home", HOME, IN_REELS),
                    new SettingsGroup("Moves", BOUNCE, FOLLOW_RANGE, CHATTINESS, FOLLOWS_FINGER,
                            RUNS_WHILE_SCROLLING, REACTS_TO_LIKES),
                    new SettingsGroup("Quiet", NAP_AFTER, REELS_YAWN, REELS_MINUTES))
            .demos(MascotDemo::create)
            .heroes(MascotHero::create, "A little friend on your tab bar")
            .icon(Icons.Glyph.MASCOT, 0xFFFF8FB1)
            .about("Adds a small drawn character to Instagram. It sits on the tab bar (or floats in a bubble you "
                            + "park anywhere, or walks along the edges), its eyes follow your finger, it runs while you "
                            + "scroll, hops to the tab you switch to and naps when you stop. Double-tap a post and it "
                            + "catches a little heart; after a long Reels run it yawns once. Tap it to pet it, drag and "
                            + "throw it, hold it for its menu, or push it off the end of the bar to tuck it away.",
                    "It's for fun. It never posts or sends anything, takes no touches meant for Instagram, and "
                            + "draws nothing while it sleeps.");

    /** The patch makes this return true, so the menu only shows patches that were applied. */
    @SuppressWarnings("unused")
    public static boolean isIncluded() {
        return false;
    }

    // endregion

    // region Look from the settings

    public static Mascot.Character character() {
        return Mascot.Character.of(CHARACTER.get());
    }

    public static Mascot.Wear wear() {
        return Mascot.Wear.of(WEAR.get());
    }

    public static Mascot.Home home() {
        return Mascot.Home.of(HOME.get());
    }

    /** Its name: the one given in the studio, or the character's. */
    public static String name() {
        String name = NAME.get();
        return name == null || name.trim().isEmpty() ? character().title : name.trim();
    }

    // endregion

    // region State that isn't a setting (resetting the settings leaves it alone)

    private static final String HIDDEN_UNTIL = "mascot_state_hidden_until";
    private static final String TUCKED = "mascot_state_tucked";
    private static final String SECRET_DAY = "mascot_state_secret_day";
    private static final String BUBBLE_SIDE = "mascot_state_bubble_side";
    private static final String BUBBLE_Y = "mascot_state_bubble_y";
    private static final String HELLO_SHOWN = "mascot_state_hello_shown";
    private static final String LIKES_DAY = "mascot_state_likes_day";
    private static final String LIKES = "mascot_state_likes";

    private static SharedPreferences prefs() {
        return Settings.stateOrNull();
    }

    /** Hidden by "Hide for an hour" until this time (System.currentTimeMillis()), 0 when not. */
    public static long hiddenUntil() {
        SharedPreferences p = prefs();
        return p == null ? 0 : p.getLong(HIDDEN_UNTIL, 0);
    }

    public static void setHiddenUntil(long time) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putLong(HIDDEN_UNTIL, time).apply();
    }

    /** Tucked into a side: -1 left, 1 right, 0 out. */
    public static int tucked() {
        SharedPreferences p = prefs();
        return p == null ? 0 : p.getInt(TUCKED, 0);
    }

    public static void setTucked(int side) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putInt(TUCKED, side).apply();
    }

    private static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    /** Whether the secret form was unlocked today. */
    public static boolean secretToday() {
        SharedPreferences p = prefs();
        return p != null && today().equals(p.getString(SECRET_DAY, null));
    }

    public static void unlockSecretToday() {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putString(SECRET_DAY, today()).apply();
    }

    /** The bubble's spot: side -1 left or 1 right, and y as a fraction 0..1 of the window height. */
    public static int bubbleSide() {
        SharedPreferences p = prefs();
        return p == null ? 1 : p.getInt(BUBBLE_SIDE, 1);
    }

    public static float bubbleY() {
        SharedPreferences p = prefs();
        return p == null ? 0.72f : p.getFloat(BUBBLE_Y, 0.72f);
    }

    public static void setBubble(int side, float y) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putInt(BUBBLE_SIDE, side).putFloat(BUBBLE_Y, y).apply();
    }

    public static boolean helloShown() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(HELLO_SHOWN, false);
    }

    public static void setHelloShown() {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putBoolean(HELLO_SHOWN, true).apply();
    }

    /** Likes caught today, for its menu ("Caught 6 likes today"). */
    public static int likesToday() {
        SharedPreferences p = prefs();
        if (p == null || !today().equals(p.getString(LIKES_DAY, null))) return 0;
        return p.getInt(LIKES, 0);
    }

    public static void countLike() {
        SharedPreferences p = prefs();
        if (p == null) return;
        int count = likesToday() + 1;
        p.edit().putString(LIKES_DAY, today()).putInt(LIKES, count).apply();
    }

    // endregion

    // region Lifecycle

    private static WeakReference<Activity> lastActivity = new WeakReference<>(null);
    // Kept here: the preferences hold their listeners weakly.
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;

    /**
     * Called by {@link InstagramHooks} whenever the main activity's window gains or loses focus,
     * while the patch is included, also while it's switched off (it only listens then).
     */
    public static void onMainActivityFocusChanged(Activity activity) {
        try {
            lastActivity = new WeakReference<>(activity);
            // Listens even while it's off, so switching it on shows it right away.
            listenForChanges();
            if (!SETTINGS.isActive()) return;
            MascotOverlay.attach(activity);
            long now = SystemClock.uptimeMillis();
            lastFocusChangeAt = now;
            if (firstFocusAt == 0) firstFocusAt = now;
            // Never from here: the first focus of a cold start comes as the first frame is drawn,
            // with the feed still loading and What's new, Instagram's own prompts or a restart
            // screen about to show. It waits until the app has settled (see helloCheck).
            if (!helloShown()) postHelloCheck(HELLO_SETTLE_MS);
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Mascot failed to start", t);
            Health.report(FEATURE, t);
        }
    }

    // The hello ("Meet your mascot"): once per arming (the first time, and each time the patch
    // is switched on again), only once Instagram has settled, never two at a time.

    /** The first look after a launch waits this long: What's new shows at 1.2 s (welcome) or 1.4 s (banner). */
    private static final long HELLO_FIRST_WAIT_MS = 2600;
    /** The main window has had focus this long without a change (nothing came up or went). */
    private static final long HELLO_SETTLE_MS = 1200;
    private static final long HELLO_RETRY_MS = 1000;
    /** How long it waits for a banner of ours to go, or for a bar it can't find, before showing anyway. */
    private static final long HELLO_PATIENCE_MS = 20_000;
    /** Something of ours floating over the app (What's new's banner at 14 dp, the restart screen). */
    private static final float OVER_APP_ELEVATION_DP = 12;

    private static final Handler handler = new Handler(Looper.getMainLooper());
    /** Uptime of the main window's first focus this run, and of its last focus change; 0 for none. */
    private static long firstFocusAt, lastFocusChangeAt;
    /** Since when only a soft reason (a banner, no bar found) keeps the hello waiting; 0 for none. */
    private static long helloWaitingSince;

    private static final Runnable helloCheck = MascotPatch::helloCheck;

    private static void postHelloCheck(long delayMs) {
        handler.removeCallbacks(helloCheck);
        handler.postDelayed(helloCheck, Math.max(0, delayMs));
    }

    /**
     * Shows the hello if it's armed and Instagram is settled: the main window has had focus for a
     * while (no dialog, sheet, menu, permission prompt or other activity over it), it's laid out
     * with the tab bar on screen, the keyboard is down and nothing of ours floats over it. Waits
     * and looks again otherwise; when the window loses focus it stops, and focus coming back
     * starts it again (the activity may also be a new one by then).
     */
    private static void helloCheck() {
        try {
            if (helloShown() || !SETTINGS.isActive() || MascotSheets.helloShowing()) return;
            Activity activity = lastActivity.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            if (!activity.hasWindowFocus()) return;
            long now = SystemClock.uptimeMillis();
            long wait = Math.max(lastFocusChangeAt + HELLO_SETTLE_MS, firstFocusAt + HELLO_FIRST_WAIT_MS) - now;
            if (wait > 0) {
                postHelloCheck(wait);
                return;
            }
            View decor = activity.getWindow().getDecorView();
            if (!decor.isAttachedToWindow() || !decor.isLaidOut() || decor.getWidth() == 0 || keyboardUp(decor)) {
                postHelloCheck(HELLO_RETRY_MS);
                return;
            }
            int bar = tabBar(activity);
            // On a page without the bar (stories, a chat, the camera): later, back on the bar.
            if (bar == BAR_HIDDEN) {
                helloWaitingSince = 0;
                postHelloCheck(HELLO_RETRY_MS);
                return;
            }
            if (bar == BAR_UNKNOWN || somethingOverApp(decor)) {
                if (helloWaitingSince == 0) helloWaitingSince = now;
                if (now - helloWaitingSince < HELLO_PATIENCE_MS) {
                    postHelloCheck(HELLO_RETRY_MS);
                    return;
                }
            }
            helloWaitingSince = 0;
            // Stored before it shows: once per arming, even if Instagram goes away while it's up.
            setHelloShown();
            MascotSheets.showHello(activity);
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Mascot hello failed", t);
        }
    }

    private static final int BAR_SHOWN = 0, BAR_HIDDEN = 1, BAR_UNKNOWN = 2;
    private static int tabBarId;

    /** Instagram's tab bar: on screen, there but not shown, or not found at all. */
    private static int tabBar(Activity activity) {
        if (tabBarId == 0) {
            android.content.res.Resources res = activity.getResources();
            tabBarId = res.getIdentifier("tab_bar", "id", "com.instagram.android");
            if (tabBarId == 0) tabBarId = res.getIdentifier("tab_bar", "id", activity.getPackageName());
            if (tabBarId == 0) return BAR_UNKNOWN;
        }
        View bar = activity.findViewById(tabBarId);
        if (bar == null) return BAR_UNKNOWN;
        if (!bar.isShown() || bar.getWidth() == 0 || bar.getHeight() == 0 || bar.getAlpha() <= 0.05f) return BAR_HIDDEN;
        // Mostly inside the window, as the mascot's own watcher has it: not slid off to the camera.
        View decor = activity.getWindow().getDecorView();
        int[] at = new int[2];
        bar.getLocationInWindow(at);
        int w = Math.min(at[0] + bar.getWidth(), decor.getWidth()) - Math.max(at[0], 0);
        int h = Math.min(at[1] + bar.getHeight(), decor.getHeight()) - Math.max(at[1], 0);
        boolean inside = w > 0 && h > 0 && (long) w * h * 2 >= (long) bar.getWidth() * bar.getHeight();
        return inside ? BAR_SHOWN : BAR_HIDDEN;
    }

    private static boolean keyboardUp(View decor) {
        if (Build.VERSION.SDK_INT < 30) return false;
        WindowInsets insets = decor.getRootWindowInsets();
        return insets != null && insets.isVisible(WindowInsets.Type.ime());
    }

    /** A view of ours with a real elevation over the app: What's new's banner, the restart screen. */
    private static boolean somethingOverApp(View decor) {
        if (!(decor instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) decor;
        float min = OVER_APP_ELEVATION_DP * decor.getResources().getDisplayMetrics().density;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE && child.getAlpha() > 0.01f && child.getZ() >= min) return true;
        }
        return false;
    }

    /** Follows the switch and the settings while the app runs: no restart needed for anything. */
    private static void listenForChanges() {
        if (listener != null) return;
        listener = (preferences, key) -> {
            if (key == null || !key.startsWith("mascot_") || key.startsWith("mascot_state_")) return;
            try {
                if (!SETTINGS.isActive()) {
                    MascotOverlay.detach();
                    return;
                }
                // Switching it back on is asking to see it: whatever hid it is forgotten.
                if (key.equals(SETTINGS.enabled.key)) {
                    setHiddenUntil(0);
                    setTucked(0);
                    // And it says hello again once Instagram is back in front and settled
                    // (focus coming back to it, when this menu closes, looks for that).
                    SharedPreferences p = prefs();
                    if (p != null) p.edit().putBoolean(HELLO_SHOWN, false).apply();
                    helloWaitingSince = 0;
                    postHelloCheck(HELLO_SETTLE_MS);
                }
                MascotOverlay overlay = MascotOverlay.current();
                if (overlay != null) {
                    overlay.refresh();
                } else {
                    Activity activity = lastActivity.get();
                    if (activity != null && !activity.isFinishing()) MascotOverlay.attach(activity);
                }
            } catch (Throwable t) {
                Log.e(InstagramHooks.TAG, "Mascot failed to update", t);
            }
        };
        if (!Settings.addChangeListener(listener)) listener = null;
    }

    // endregion
}
