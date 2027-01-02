package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.ImageView;

import org.robolectric.Shadows;

import java.io.File;
import java.io.RandomAccessFile;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34, qualifiers = "en-rUS")
public class RamblerMicIconTest {
    private Context context;
    private String savedField;
    private boolean savedLocalFeature;
    private boolean savedMicIconHooked;
    private FrameLayout key;
    private ImageView icon;
    private final Drawable stock = new ColorDrawable(0xFF3366CC);

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        savedField = RamblerDynamicConfig.MIC_KEY_FLAGS_FIELD;
        savedLocalFeature = RamblerDynamicConfig.FEATURE_LOCAL_TINYASR;
        savedMicIconHooked = RamblerDynamicConfig.MIC_ICON_HOOKED;
        RamblerDynamicConfig.MIC_KEY_FLAGS_FIELD = "h";
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = true;
        RamblerDynamicConfig.MIC_ICON_HOOKED = true;
        RamblerMicIcon.resetForTesting();
        key = new FrameLayout(context);
        icon = new ImageView(context);
        icon.setImageDrawable(stock);
        key.addView(icon);
    }

    @After
    public void tearDown() {
        RamblerMicIcon.resetForTesting();
        RamblerDynamicConfig.MIC_KEY_FLAGS_FIELD = savedField;
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = savedLocalFeature;
        RamblerDynamicConfig.MIC_ICON_HOOKED = savedMicIconHooked;
        File[] files = RamblerTinyAsrModels.modelsDir(context).listFiles();
        for (File f : files == null ? new File[0] : files) {
            f.delete();
        }
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    private void choose(String engine) {
        RamblerEnhancementsSettings.writeVoiceEngine(context, engine);
    }

    private String shown() {
        return icon.getDrawable() instanceof RamblerMicIcon.MicDrawable mic ? mic.engine : "stock";
    }

    @Test
    public void eachEngineHasItsOwnIconAndRamblerKeepsGboards() {
        FakeVoiceButton button = new FakeVoiceButton(0x40);
        RamblerMicIcon.onMicShown(key, button);
        assertSame(stock, icon.getDrawable());
        assertNull(key.getStateDescription());

        choose("auto");
        RamblerMicIcon.refresh(context);
        assertEquals("auto", shown());
        assertEquals("Automatic", key.getStateDescription().toString());

        choose("local");
        RamblerMicIcon.refresh(context);
        assertEquals("local", shown());
        assertEquals("On this phone", key.getStateDescription().toString());

        choose("rambler");
        RamblerMicIcon.refresh(context);
        assertSame(stock, icon.getDrawable());
        assertNull(key.getStateDescription());
    }

    @Test
    public void plainVoiceTypingKeepsItsIcon() {
        choose("local");
        for (int flags : new int[] {1, 2, 4, 16, 32}) {
            RamblerMicIcon.onMicShown(key, new FakeVoiceButton(flags));
            assertSame(stock, icon.getDrawable());
        }
    }

    /** Another keyboard language can turn the same button into plain voice typing. */
    @Test
    public void aButtonThatStopsStartingRamblerIsGivenBack() {
        choose("local");
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(0x40));
        assertEquals("local", shown());
        assertEquals("On this phone", String.valueOf(key.getStateDescription()));
        Drawable plain = context.getDrawable(android.R.drawable.ic_menu_search);
        icon.setImageDrawable(plain);
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(2));
        assertSame(plain, icon.getDrawable());
        assertNull(key.getStateDescription());
        choose("auto");
        RamblerMicIcon.refresh(context);
        assertSame(plain, icon.getDrawable());
    }

    @Test
    public void anUnknownGboardChangesNothing() {
        choose("local");
        RamblerDynamicConfig.MIC_KEY_FLAGS_FIELD = "";
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(0x40));
        RamblerDynamicConfig.MIC_KEY_FLAGS_FIELD = "renamed";
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(0x40));
        RamblerMicIcon.onMicShown(null, null);
        assertSame(stock, icon.getDrawable());
    }

    @Test
    public void anIconGboardReplacedIsLeftAlone() {
        choose("auto");
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(0x40));
        Drawable other = context.getDrawable(android.R.drawable.ic_menu_search);
        icon.setImageDrawable(other);
        choose("local");
        RamblerMicIcon.refresh(context);
        assertSame(other, icon.getDrawable());

        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(0x40));
        assertEquals("local", shown());
        choose("rambler");
        RamblerMicIcon.refresh(context);
        assertSame(other, icon.getDrawable());
    }

    /** Switching apps can put Gboard's own icon back without the button being shown again. */
    @Test
    public void gboardPuttingItsIconBackDoesNotHideTheEngine() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        activity.setContentView(key);
        icon.setImageDrawable(RamblerMicIcon.forSettings(context, "rambler", 0xFF3366CC));
        choose("auto");
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(0x40));
        assertEquals("auto", shown());

        Drawable again = RamblerMicIcon.forSettings(context, "rambler", 0xFFEEEEEE);
        icon.setImageDrawable(again);
        assertSame(again, icon.getDrawable());
        key.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("auto", shown());
        assertEquals(0xFFEEEEEE, draw(icon.getDrawable()).getPixel(42, 36));

        // Also after the toolbar was taken off the screen and put back.
        activity.setContentView(new FrameLayout(context));
        icon.setImageDrawable(RamblerMicIcon.forSettings(context, "rambler", 0xFFEEEEEE));
        activity.setContentView(key);
        key.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("auto", shown());

        Drawable plain = context.getDrawable(android.R.drawable.ic_menu_search);
        icon.setImageDrawable(plain);
        key.getViewTreeObserver().dispatchOnPreDraw();
        assertSame(plain, icon.getDrawable());
        assertNull(key.getStateDescription());
    }

    /** In a new app Gboard can draw its Rambler icon while its flag for it is still off. */
    @Test
    public void aFlagThatComesLateDoesNotHideTheEngine() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        activity.setContentView(key);
        choose("auto");
        icon.setImageDrawable(RamblerMicIcon.forSettings(context, "rambler", 0xFF3366CC));
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(0x40));

        icon.setImageDrawable(RamblerMicIcon.forSettings(context, "rambler", 0xFF3366CC));
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(1));
        assertEquals("auto", shown());

        // A password box shows the plain mic, and Rambler's comes back without a word.
        Drawable plain = context.getDrawable(android.R.drawable.ic_menu_search);
        icon.setImageDrawable(plain);
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(8));
        key.getViewTreeObserver().dispatchOnPreDraw();
        assertSame(plain, icon.getDrawable());
        assertNull(key.getStateDescription());
        icon.setImageDrawable(RamblerMicIcon.forSettings(context, "rambler", 0xFF3366CC));
        key.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("auto", shown());
        assertEquals("Automatic", String.valueOf(key.getStateDescription()));
    }

    /** A rebuilt keyboard starts with the flag off, and Gboard's real icon is a pixel aside. */
    @Test
    public void aNewKeyboardKnowsRamblersIconByItsPicture() {
        choose("local");
        icon.setImageDrawable(new InsetDrawable(
                RamblerMicIcon.forSettings(context, "rambler", 0xFF3366CC), 0.02f, 0f, 0f, 0.02f));
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(1));
        assertEquals("local", shown());

        // The same mic with another mark, or without one, is not Rambler's.
        for (String mark : new String[] {"auto", "local"}) {
            Drawable other = new InsetDrawable(
                    RamblerMicIcon.forSettings(context, mark, 0xFF3366CC), 0f);
            icon.setImageDrawable(other);
            RamblerMicIcon.onMicShown(key, new FakeVoiceButton(1));
            assertSame(other, icon.getDrawable());
        }
    }

    @Test
    public void iconsDifferAndTakeGboardsColour() {
        choose("local");
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(0x40));
        assertEquals(0xFF3366CC, draw(icon.getDrawable()).getPixel(42, 36));

        Bitmap cloud = draw(RamblerMicIcon.forSettings(context, "rambler", 0xFFFFFFFF));
        Bitmap auto = draw(RamblerMicIcon.forSettings(context, "auto", 0xFFFFFFFF));
        Bitmap local = draw(RamblerMicIcon.forSettings(context, "local", 0xFFFFFFFF));
        assertFalse(cloud.sameAs(auto));
        assertFalse(cloud.sameAs(local));
        assertFalse(auto.sameAs(local));

        Drawable tinted = RamblerMicIcon.forSettings(context, "auto", 0xFFFFFFFF);
        tinted.setTintList(ColorStateList.valueOf(0xFFFF0000));
        assertEquals(0xFFFF0000, draw(tinted).getPixel(42, 36));
        assertTrue(tinted.getIntrinsicWidth() > 0);
        assertNotSame(stock, tinted);
    }

    @Test
    public void swipeDownAndUpOnMicCyclesCircularlyBothWays() throws Exception {
        installReadyModel("en-es-it-pt");
        TrackingToolbar toolbar = mountMicInToolbar(new FakeVoiceButton(0x40));

        // Start on Google Rambler. Swiping up wraps straight to On this phone.
        assertTrue(swipe(toolbar, 960f, 30f, 960f, -40f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertEquals("local", shown());
        assertTrue(toolbar.actions.isEmpty());

        // Swipe up again -> Automatic.
        assertTrue(swipe(toolbar, 960f, 30f, 960f, -50f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_AUTO,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertEquals("auto", shown());
        assertTrue(toolbar.actions.isEmpty());

        // Swipe up again -> Google Rambler (stock icon restored).
        assertTrue(swipe(toolbar, 960f, 30f, 960f, -50f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertSame(stock, icon.getDrawable());
        assertTrue(toolbar.actions.isEmpty());

        // Now swipe down through the full circular loop: Rambler -> Auto -> Local -> Rambler.
        assertTrue(swipe(toolbar, 960f, 30f, 960f, 110f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_AUTO,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertEquals("auto", shown());

        assertTrue(swipe(toolbar, 960f, 30f, 960f, 110f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertEquals("local", shown());

        assertTrue(swipe(toolbar, 960f, 30f, 960f, 110f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertSame(stock, icon.getDrawable());
        assertTrue(toolbar.actions.isEmpty());
    }

    @Test
    public void normalTapHorizontalDragAndOffTargetTouchReachGboard() throws Exception {
        installReadyModel("en-es-it-pt");
        TrackingToolbar toolbar = mountMicInToolbar(new FakeVoiceButton(0x40));

        // Normal tap with tiny jitter replays DOWN + UP to Gboard and does not switch engine.
        toolbar.actions.clear();
        swipe(toolbar, 960f, 30f, 964f, 35f);
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertEquals(List.of(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP), toolbar.actions);

        // Horizontal drag releases disallow-intercept and hands DOWN + MOVE + UP to Gboard.
        toolbar.actions.clear();
        swipe(toolbar, 960f, 30f, 840f, 35f);
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertFalse(toolbar.parentDisallowIntercept);
        assertEquals(
                List.of(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP),
                toolbar.actions);

        // Vertical swipe elsewhere on the toolbar never blocks parent swipe-to-minimize.
        toolbar.actions.clear();
        toolbar.parentDisallowIntercept = false;
        assertFalse(swipe(toolbar, 120f, 30f, 120f, 120f));
        assertFalse(toolbar.parentDisallowIntercept);
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
    }

    @Test
    public void verticalDragOnMicHoldsTouchFromGboardSoNeitherRecordingNorMinimizeTriggers()
            throws Exception {
        installReadyModel("en-es-it-pt");
        TrackingToolbar toolbar = mountMicInToolbar(new FakeVoiceButton(0x40));
        long t = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 960f, 30f, 0);
        MotionEvent earlyMove = MotionEvent.obtain(t, t + 20, MotionEvent.ACTION_MOVE, 960f, 42f, 0);
        MotionEvent fullMove = MotionEvent.obtain(t, t + 50, MotionEvent.ACTION_MOVE, 960f, 70f, 0);
        MotionEvent up = MotionEvent.obtain(t, t + 80, MotionEvent.ACTION_UP, 960f, 70f, 0);
        try {
            // ACTION_DOWN is buffered and disallows parent interception immediately.
            assertTrue(toolbar.dispatchTouchEvent(down));
            assertTrue(toolbar.parentDisallowIntercept);
            assertTrue(toolbar.actions.isEmpty());

            // At 12px (> 8dp slop on mdpi), gesture locks and applies squash-and-pull without
            // forwarding anything to Gboard.
            assertTrue(toolbar.dispatchTouchEvent(earlyMove));
            assertTrue(toolbar.actions.isEmpty());
            assertTrue(icon.getTranslationY() > 0f);
            assertTrue(icon.getScaleY() < 1f);
            assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                    RamblerEnhancementsSettings.readVoiceEngine(context));

            // Crossing 24dp steps the engine once, and UP does not replay a tap.
            assertTrue(toolbar.dispatchTouchEvent(fullMove));
            assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_AUTO,
                    RamblerEnhancementsSettings.readVoiceEngine(context));
            assertTrue(toolbar.dispatchTouchEvent(up));
            assertTrue(toolbar.actions.isEmpty());
        } finally {
            down.recycle();
            earlyMove.recycle();
            fullMove.recycle();
            up.recycle();
        }
    }

    @Test
    public void holdingMicStillPassesTouchToGboardForHoldToTalk() throws Exception {
        installReadyModel("en-es-it-pt");
        TrackingToolbar toolbar = mountMicInToolbar(new FakeVoiceButton(0x40));
        long t = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 960f, 30f, 0);
        MotionEvent up = MotionEvent.obtain(t, t + 600, MotionEvent.ACTION_UP, 960f, 30f, 0);
        try {
            assertTrue(toolbar.dispatchTouchEvent(down));
            assertTrue(toolbar.actions.isEmpty());

            // Holding still past HOLD_PASSTHROUGH_MS hands ACTION_DOWN to Gboard immediately.
            Shadows.shadowOf(Looper.getMainLooper())
                    .idleFor(Duration.ofMillis(RamblerMicIcon.HOLD_PASSTHROUGH_MS + 10));
            assertEquals(List.of(MotionEvent.ACTION_DOWN), toolbar.actions);
            assertFalse(toolbar.parentDisallowIntercept);

            // Releasing goes straight to Gboard so hold-to-talk stops on release.
            toolbar.dispatchTouchEvent(up);
            assertEquals(List.of(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP), toolbar.actions);
            assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                    RamblerEnhancementsSettings.readVoiceEngine(context));
        } finally {
            down.recycle();
            up.recycle();
        }
    }

    @Test
    public void swipeDownWithoutDownloadedModelKeepsRamblerAndSwipeUpCanStillEscape() {
        TrackingToolbar toolbar = mountMicInToolbar(new FakeVoiceButton(0x40));

        // No model downloaded -> stays on Google Rambler, and stock Gboard sees zero events.
        assertTrue(swipe(toolbar, 960f, 30f, 960f, 110f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertTrue(toolbar.actions.isEmpty());

        // If user was on local and deleted their last pack, swiping up returns to Google Rambler.
        choose(RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL);
        RamblerMicIcon.refresh(context);
        assertEquals("local", shown());
        assertTrue(swipe(toolbar, 960f, 30f, 960f, -50f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertSame(stock, icon.getDrawable());
        assertTrue(toolbar.actions.isEmpty());
    }

    @Test
    public void swipeIsIgnoredWhenDisabledOrPlainVoiceTypingMic() throws Exception {
        installReadyModel("en-es-it-pt");
        TrackingToolbar toolbar = mountMicInToolbar(new FakeVoiceButton(0x40));

        RamblerEnhancementsSettings.writeLocalAsrMicSwipeEnabled(context, false);
        assertFalse(swipe(toolbar, 960f, 30f, 960f, 110f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));

        RamblerEnhancementsSettings.writeLocalAsrMicSwipeEnabled(context, true);
        // Switch key to plain voice typing (non-Rambler flag).
        icon.setImageDrawable(context.getDrawable(android.R.drawable.ic_menu_search));
        RamblerMicIcon.onMicShown(key, new FakeVoiceButton(2));
        assertFalse(swipe(toolbar, 960f, 30f, 960f, 110f));
        assertEquals(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
    }

    private void installReadyModel(String packId) throws Exception {
        RamblerTinyAsrModels.modelsDir(context).mkdirs();
        try (RandomAccessFile f = new RandomAccessFile(RamblerTinyAsrModels.vadFile(context), "rw")) {
            f.setLength(200_000);
        }
        try (RandomAccessFile f = new RandomAccessFile(
                RamblerTinyAsrModels.packFile(context, RamblerTinyAsrModels.findPackById(packId)),
                "rw")) {
            f.setLength(2_000_000);
        }
    }

    private TrackingToolbar mountMicInToolbar(FakeVoiceButton provider) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        TrackingToolbar toolbar = new TrackingToolbar(activity);
        FrameLayout parent = new FrameLayout(activity) {
            @Override
            public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
                toolbar.parentDisallowIntercept = disallowIntercept;
                super.requestDisallowInterceptTouchEvent(disallowIntercept);
            }
        };
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(120, 90);
        lp.leftMargin = 900;
        lp.topMargin = 0;
        toolbar.addView(key, lp);
        parent.addView(toolbar, new FrameLayout.LayoutParams(1080, 120));
        activity.setContentView(parent);
        parent.measure(
                android.view.View.MeasureSpec.makeMeasureSpec(1080, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(120, android.view.View.MeasureSpec.EXACTLY));
        parent.layout(0, 0, 1080, 120);
        toolbar.layout(0, 0, 1080, 120);
        key.layout(900, 0, 1020, 90);
        RamblerMicIcon.onMicShown(key, provider);
        return toolbar;
    }

    /** Sends DOWN -> MOVE -> UP through the toolbar; returns true if stock Gboard saw no events. */
    private static boolean swipe(
            TrackingToolbar toolbar, float x0, float y0, float x1, float y1) {
        long t = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x0, y0, 0);
        MotionEvent move = MotionEvent.obtain(t, t + 40, MotionEvent.ACTION_MOVE, x1, y1, 0);
        MotionEvent up = MotionEvent.obtain(t, t + 80, MotionEvent.ACTION_UP, x1, y1, 0);
        int before = toolbar.actions.size();
        try {
            toolbar.dispatchTouchEvent(down);
            toolbar.dispatchTouchEvent(move);
            toolbar.dispatchTouchEvent(up);
            return toolbar.actions.size() == before;
        } finally {
            down.recycle();
            move.recycle();
            up.recycle();
        }
    }

    private static final class TrackingToolbar extends FrameLayout {
        final List<Integer> actions = new ArrayList<Integer>();
        boolean parentDisallowIntercept;

        TrackingToolbar(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (RamblerSpacebarTrigger.onKeyboardTouchEvent(this, ev)) {
                return true;
            }
            actions.add(ev.getActionMasked());
            return super.dispatchTouchEvent(ev);
        }
    }

    /** At 96 px the middle of the mic is at (44, 36). */
    private static Bitmap draw(Drawable drawable) {
        Bitmap bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
        drawable.setBounds(0, 0, 96, 96);
        drawable.draw(new Canvas(bitmap));
        return bitmap;
    }

    private static final class FakeVoiceButton {
        @SuppressWarnings("unused")
        private final int h;

        FakeVoiceButton(int flags) {
            h = flags;
        }
    }
}
