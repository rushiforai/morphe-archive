package app.hushmessenger.extension;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** #194: the floating tab bar's pill keeps part of its alpha, by the level picked under See-through tab bar. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class SeeThroughTabBarTest {
    /** 588's dark pill fill, its hairline and its shadow. */
    private static final int FILL = 0xFF242526, EDGE = 0x1FFFFFFF, SHADOW = 0x33000000;
    /** The pill's size and the solid color the chats' page sits on. */
    private static final int PILL_WIDTH = 200, PILL_HEIGHT = 60, PAGE = 0xFF0A0B0C;
    private static final BooleanSupplier STOCK = SeeThroughTabBar.blurs;

    private ActivityController<Activity> screen;
    private FrameLayout chats;
    private View backdrop;
    private FrameLayout pill;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.hookErrors.clear();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
        SeeThroughTabBar.blurs = () -> true;
    }

    @After public void close() {
        SeeThroughTabBar.blurs = STOCK;
        if (screen != null) screen.pause().stop().destroy();
    }

    /**
     * A tab screen like 588's: the chats' page with its rows, a bare view also under the pill, then the floating pill on
     * top, a view group whose fill a child draws, with a rounded outline and no background.
     */
    private void openTabs() {
        screen = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = screen.get();
        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(PAGE);
        chats = new FrameLayout(activity);
        chats.addView(new View(activity), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 120));
        root.addView(chats, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop = new View(activity);
        root.addView(backdrop, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pill = new FrameLayout(activity);
        pill.addView(new View(activity), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pill.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), view.getHeight() / 2f);
            }
        });
        root.addView(pill, new FrameLayout.LayoutParams(PILL_WIDTH, PILL_HEIGHT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        activity.setContentView(root);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1));
    }

    private void pick(boolean on, String level) {
        Settings.preferences.edit().putBoolean(SeeThroughTabBar.KEY, on).putString(SeeThroughTabBar.LEVEL, level).commit();
    }

    @Test public void offThePillKeepsMessengersColors() {
        for (int color : new int[] {FILL, EDGE, SHADOW}) assertEquals(color, SeeThroughTabBar.color(color));
    }

    @Test public void onEachColorKeepsTheLevelsShareOfItsOwnAlpha() {
        Settings.preferences.edit().putBoolean(SeeThroughTabBar.KEY, true).commit();
        // Nothing picked is Standard, 70%: 255 to 179, 0x1F to 22 and 0x33 to 36, the color itself untouched.
        assertEquals(0xB3242526, SeeThroughTabBar.color(FILL));
        assertEquals(0x16FFFFFF, SeeThroughTabBar.color(EDGE));
        assertEquals(0x24000000, SeeThroughTabBar.color(SHADOW));
        // Frosted keeps 75% over its blur (255 to 191), the rest 70, 50 and 30.
        int[] fills = {0xBF242526, 0xB3242526, 0x80242526, 0x4D242526};
        for (int i = 0; i < SeeThroughTabBar.LEVELS.length; i++) {
            Settings.preferences.edit().putString(SeeThroughTabBar.LEVEL, SeeThroughTabBar.LEVELS[i]).commit();
            assertEquals(SeeThroughTabBar.LEVELS[i], fills[i], SeeThroughTabBar.color(FILL));
        }
        // A phone that can't blur keeps Frosted the most solid, 85%: 255 to 217.
        SeeThroughTabBar.blurs = () -> false;
        Settings.preferences.edit().putString(SeeThroughTabBar.LEVEL, "frosted").commit();
        assertEquals(0xD9242526, SeeThroughTabBar.color(FILL));
        // A level this build doesn't know reads as Standard.
        Settings.preferences.edit().putString(SeeThroughTabBar.LEVEL, "glass").commit();
        assertEquals(0xB3242526, SeeThroughTabBar.color(FILL));
        assertEquals("a clear color stays clear", 0x00FFFFFF, SeeThroughTabBar.color(0x00FFFFFF));
    }

    @Test public void pausedOrInSafeModeThePillIsMessengers() {
        Settings.preferences.edit().putBoolean(SeeThroughTabBar.KEY, true).putBoolean("paused", true).commit();
        assertEquals(FILL, SeeThroughTabBar.color(FILL));
    }

    @Test public void theLevelsSitUnderTheSwitchAndATapSavesOne() {
        String[] spec = null;
        for (String[] control : SettingsActivity.CONTROLS) if (SeeThroughTabBar.KEY.equals(control[0])) spec = control;
        assertNotNull(spec);
        assertEquals("tab_bar", spec[3]);
        assertTrue(spec[2].contains("Restart Messenger to see the change."));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            RadioGroup group = root.findViewWithTag("see_through_tab_bar_choices");
            assertNotNull(group);
            View row = root.findViewWithTag(SeeThroughTabBar.KEY);
            assertSame("inside the switch's block", ((View) row.getParent()).getParent(), group.getParent());
            assertEquals(SeeThroughTabBar.LEVELS.length, group.getChildCount());
            RadioButton standard = root.findViewWithTag(SeeThroughTabBar.LEVEL + "_standard");
            assertTrue("Standard shows until one is picked", standard.isChecked());
            RadioButton clear = root.findViewWithTag(SeeThroughTabBar.LEVEL + "_clear");
            assertEquals("Most see-through", clear.getText().toString());
            clear.performClick();
            assertEquals("clear", Settings.preferences.getString(SeeThroughTabBar.LEVEL, null));
            assertTrue(clear.isChecked());
            assertFalse(standard.isChecked());
            assertEquals("Most see-through shows once Messenger restarts", ShadowToast.getTextOfLatestToast());
        }
    }

    /** #277: Frosted puts the chats' page, blurred, behind the pill, cut to its rounded outline. */
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test public void frostedBlursTheChatsBehindThePillInsideItsOutline() {
        pick(true, "frosted");
        openTabs();
        SeeThroughTabBar.pill(pill);
        Drawable frost = pill.getBackground();
        assertTrue(frost instanceof SeeThroughTabBar.Frost);
        assertSame("the page with the chats on it, over the bare view nearer the pill", chats, ((SeeThroughTabBar.Frost) frost).behind());
        assertFalse(Settings.hookErrors.containsKey(SeeThroughTabBar.KEY));

        SeeThroughTabBar.pill(pill);
        assertSame("the next paint keeps the blur it has", frost, pill.getBackground());

        Bitmap drawn = Bitmap.createBitmap(PILL_WIDTH, PILL_HEIGHT, Bitmap.Config.ARGB_8888);
        frost.setBounds(0, 0, PILL_WIDTH, PILL_HEIGHT);
        frost.draw(new Canvas(drawn));
        assertEquals("the blur sits on the page's own color", PAGE, drawn.getPixel(PILL_WIDTH / 2, PILL_HEIGHT / 2));
        assertEquals("the rounded corners stay clear", 0, drawn.getPixel(0, 0));
        assertEquals(0, drawn.getPixel(PILL_WIDTH - 1, PILL_HEIGHT - 1));
    }

    @Test public void anotherLevelOrTheSwitchOffTakesTheBlurBackOut() {
        pick(true, "frosted");
        openTabs();
        SeeThroughTabBar.pill(pill);
        assertTrue(pill.getBackground() instanceof SeeThroughTabBar.Frost);
        pick(true, "light");
        SeeThroughTabBar.pill(pill);
        assertNull(pill.getBackground());

        pick(true, "frosted");
        SeeThroughTabBar.pill(pill);
        assertTrue(pill.getBackground() instanceof SeeThroughTabBar.Frost);
        pick(false, "frosted");
        SeeThroughTabBar.pill(pill);
        assertNull(pill.getBackground());

        pick(true, "frosted");
        Settings.preferences.edit().putBoolean("paused", true).commit();
        SeeThroughTabBar.pill(pill);
        assertNull("Pause leaves the pill as Messenger draws it", pill.getBackground());
    }

    @Test public void aPhoneThatCantBlurGetsNoBlur() {
        SeeThroughTabBar.blurs = () -> false;
        pick(true, "frosted");
        openTabs();
        SeeThroughTabBar.pill(pill);
        assertNull(pill.getBackground());
        assertFalse(Settings.hookErrors.containsKey(SeeThroughTabBar.KEY));
    }

    /** A pill that paints a background of its own on some build is left with it, and the failure is recorded. */
    @Test public void aPillWithABackgroundOfItsOwnIsLeftAlone() {
        pick(true, "frosted");
        openTabs();
        ColorDrawable own = new ColorDrawable(FILL);
        pill.setBackground(own);
        SeeThroughTabBar.pill(pill);
        assertSame(own, pill.getBackground());
        assertTrue(Settings.hookErrors.containsKey(SeeThroughTabBar.KEY));
    }

    /** #296: 591 sits the pill alone in the bar's own holder, with a bare view behind the bar there and the chats further out. */
    @Test public void theChatsFurtherOutWinOverABareViewInTheBarsOwnHolder() {
        pick(true, "frosted");
        screen = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = screen.get();
        FrameLayout root = new FrameLayout(activity);
        chats = new FrameLayout(activity);
        chats.addView(new View(activity), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 120));
        root.addView(chats, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        FrameLayout bar = new FrameLayout(activity);
        backdrop = new View(activity);
        bar.addView(backdrop, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        FrameLayout holder = new FrameLayout(activity);
        pill = new FrameLayout(activity);
        pill.addView(new View(activity), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        holder.addView(pill, new FrameLayout.LayoutParams(PILL_WIDTH, PILL_HEIGHT, Gravity.CENTER));
        bar.addView(holder, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 160, Gravity.BOTTOM));
        activity.setContentView(root);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1));

        SeeThroughTabBar.pill(pill);
        assertSame(chats, ((SeeThroughTabBar.Frost) pill.getBackground()).behind());
        chats.setVisibility(View.GONE);
        assertSame("the bare view only once the chats are gone", backdrop, SeeThroughTabBar.behindOf(pill));
    }

    @Test public void withNothingUnderThePillYetTheBlurWaitsForIt() {
        pick(true, "frosted");
        openTabs();
        chats.setVisibility(View.GONE);
        backdrop.setVisibility(View.GONE);
        SeeThroughTabBar.pill(pill);
        SeeThroughTabBar.Frost frost = (SeeThroughTabBar.Frost) pill.getBackground();
        assertNull(frost.behind());
        backdrop.setVisibility(View.VISIBLE);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1));
        assertSame("a bare view is used when it's all there is", backdrop, frost.behind());
    }

    @Test public void aBackupCarriesTheLevelOnlyWithTheSwitch() {
        Settings.preferences.edit().putBoolean(SeeThroughTabBar.KEY, true).putString(SeeThroughTabBar.LEVEL, "frosted").commit();
        String backup = ChoiceCodec.encode(Settings.preferences, Set.of(SeeThroughTabBar.KEY));
        assertEquals(Map.of("paused", false, SeeThroughTabBar.KEY, true, SeeThroughTabBar.LEVEL, "frosted"), ChoiceCodec.parse(backup));
        assertFalse(ChoiceCodec.encode(Settings.preferences, Set.of("stories")).contains(SeeThroughTabBar.LEVEL));
    }
}
