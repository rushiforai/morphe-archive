package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerLegacyWaveformRuntimeTest {
    /** Mirrors Gboard's AbstractRamblerUiController: light-bar host View in field "e". */
    @SuppressWarnings("unused")
    private static class FakeAbstractController {
        protected View e;
        protected View l;
    }

    private static final class FakeController extends FakeAbstractController {
    }

    private FrameLayout host;

    @Before
    public void setUp() {
        RamblerDynamicConfig.LEGACY_CONTROLLER_VIEW_FIELD = "e";
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snapshot(
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE));
        host = new FrameLayout(RuntimeEnvironment.getApplication());
        host.layout(0, 0, 600, 120);
    }

    @After
    public void tearDown() {
        RamblerLegacyWaveformRuntime.clearForTesting();
        RamblerWaveformRuntime.clearForTesting();
    }

    private static RamblerWaveformSettings.SettingsSnapshot snapshot(String listening) {
        return new RamblerWaveformSettings.SettingsSnapshot(
                listening,
                RamblerWaveformSettings.PROCESSING_SWEEP,
                "#34D399",
                "#A78BFA",
                RamblerWaveformSettings.GLOW_LOOK_IOS_HALO,
                3.0f,
                1.4f,
                1.2f);
    }

    @Test
    public void android13AndAboveIsUntouched() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(33);
        RamblerLegacyWaveformRuntime.onSessionStart();
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 60);
        RamblerLegacyWaveformRuntime.onProcessing(host);
        assertNull(host.getBackground());
        assertNull(RamblerLegacyWaveformRuntime.installedDrawableForTesting(host));
    }

    @Test
    public void android12HostsTheBarAndPaintsIt() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(
                snapshot(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE));
        RamblerLegacyWaveformRuntime.onSessionStart();
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 80);
        Drawable background = host.getBackground();
        assertTrue(background instanceof RamblerLegacyWaveformDrawable);

        background.setBounds(0, 0, 600, 120);
        Canvas canvas = new Canvas(Bitmap.createBitmap(600, 120, Bitmap.Config.ARGB_8888));
        boolean paintedAny = false;
        for (int i = 0; i < 30; i++) {
            RamblerLegacyWaveformRuntime.onListeningLevel(host, 80);
            paintedAny |= RamblerWaveformRuntime.maybeDraw(background, canvas);
        }
        assertTrue("Hex renderer must paint on the legacy host", paintedAny);

        RamblerLegacyWaveformRuntime.onProcessing(host);
        assertTrue(((RamblerLegacyWaveformDrawable) background).isProcessing());

        RamblerLegacyWaveformRuntime.onStop(host);
        assertNull(host.getBackground());
        assertFalse(((RamblerLegacyWaveformDrawable) background).isActive());
    }

    @Test
    public void existingBackgroundIsKeptUnderneathAndRestored() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(30);
        ColorDrawable original = new ColorDrawable(Color.DKGRAY);
        host.setBackground(original);
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 40);
        Drawable background = host.getBackground();
        assertTrue(background instanceof LayerDrawable);
        assertSame(original, ((LayerDrawable) background).getDrawable(0));
        assertTrue(((LayerDrawable) background).getDrawable(1)
                instanceof RamblerLegacyWaveformDrawable);
        RamblerLegacyWaveformRuntime.onStop(host);
        assertSame(original, host.getBackground());
    }

    @Test
    public void gboardDefaultDrawsAStockStyleBarOnLegacyDevices() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(
                snapshot(RamblerWaveformSettings.LISTENING_STOCK));
        RamblerLegacyWaveformRuntime.onSessionStart();
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 80);
        Drawable background = host.getBackground();
        assertTrue("Gboard Default must host the stand-in bar below API 33",
                background instanceof RamblerLegacyWaveformDrawable);
        background.setBounds(0, 0, 600, 120);
        Canvas canvas = new Canvas(Bitmap.createBitmap(600, 120, Bitmap.Config.ARGB_8888));
        boolean painted = RamblerWaveformRuntime.maybeDraw(background, canvas);
        assertTrue("the stock-style bar must actually paint", painted);
        RamblerLegacyWaveformRuntime.onStop(host);
        assertNull(host.getBackground());
    }

    @Test
    public void gboardDefaultLeavesAndroid13Alone() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(33);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(
                snapshot(RamblerWaveformSettings.LISTENING_STOCK));
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 80);
        assertNull(host.getBackground());
        Canvas canvas = new Canvas(Bitmap.createBitmap(600, 120, Bitmap.Config.ARGB_8888));
        assertFalse("on API 33+ Gboard draws its own bar",
                RamblerWaveformRuntime.maybeDraw(new RamblerLegacyWaveformDrawable(), canvas));
    }

    @Test
    public void levelsAfterStopAreIgnoredUntilNextSession() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 50);
        RamblerLegacyWaveformRuntime.onStop(host);
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 50);
        assertNull(host.getBackground());
        RamblerLegacyWaveformRuntime.onSessionStart();
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 50);
        assertTrue(host.getBackground() instanceof RamblerLegacyWaveformDrawable);
    }

    @Test
    public void patchEntryPointsReadTheControllerHostViewField() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        FakeController controller = new FakeController();
        controller.e = host;
        controller.l = new View(RuntimeEnvironment.getApplication());
        assertSame(host, RamblerLegacyWaveformRuntime.hostView(controller));

        RamblerLegacyWaveformRuntime.onSessionStart();
        RamblerLegacyWaveformRuntime.onListeningLevel((Object) controller, 70);
        assertTrue(host.getBackground() instanceof RamblerLegacyWaveformDrawable);
        assertNull(controller.l.getBackground());
        RamblerLegacyWaveformRuntime.onStop((Object) controller);
        assertNull(host.getBackground());

        // Gboard nulls the host view on close; that must be harmless.
        controller.e = null;
        RamblerLegacyWaveformRuntime.onListeningLevel((Object) controller, 70);
        RamblerLegacyWaveformRuntime.onProcessing((Object) controller);
        RamblerLegacyWaveformRuntime.onStop((Object) controller);
    }

    @Test
    public void gboardDefaultGradientDrawsOnLegacyDevices() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(
                snapshot(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT));
        RamblerLegacyWaveformRuntime.onSessionStart();
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 70);
        Drawable background = host.getBackground();
        assertTrue(background instanceof RamblerLegacyWaveformDrawable);
        background.setBounds(0, 0, 600, 120);
        Canvas canvas = new Canvas(Bitmap.createBitmap(600, 120, Bitmap.Config.ARGB_8888));
        assertTrue(RamblerWaveformRuntime.maybeDraw(background, canvas));
        RamblerLegacyWaveformRuntime.onStop(host);
    }

    @Test
    public void gradientStyleIsAcceptedAndDistinctFromStock() {
        assertEquals(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT,
                RamblerWaveformSettings.normalizeListeningStyle(
                        RamblerWaveformSettings.LISTENING_STOCK_GRADIENT));
        RamblerWaveformSettings.SettingsSnapshot gradient =
                snapshot(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT);
        assertFalse(gradient.isStock());
        assertTrue(gradient.isStockGradient());
        assertTrue(gradient.isGboardDefault());
    }
}
