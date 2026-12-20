package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.graphics.*;
import android.graphics.drawable.*;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerLegacyWaveformRuntimeTest {
    @SuppressWarnings("unused") private static class FakeAbstractController { protected View e, l; }
    private static final class FakeController extends FakeAbstractController {}
    private FrameLayout host;

    @Before
    public void setUp() {
        RamblerDynamicConfig.LEGACY_CONTROLLER_VIEW_FIELD = "e";
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snapshot(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE));
        host = new FrameLayout(RuntimeEnvironment.getApplication()); host.layout(0, 0, 600, 120);
    }

    @After
    public void tearDown() { RamblerLegacyWaveformRuntime.clearForTesting(); RamblerWaveformRuntime.clearForTesting(); }

    private static RamblerWaveformSettings.SettingsSnapshot snapshot(String listening) {
        return new RamblerWaveformSettings.SettingsSnapshot(listening, RamblerWaveformSettings.PROCESSING_SWEEP, "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 3.0f, 1.4f, 1.2f);
    }
    private static Canvas canvas() { return new Canvas(Bitmap.createBitmap(600, 120, Bitmap.Config.ARGB_8888)); }

    @Test
    public void android13AndAboveIsUntouched() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(33);
        RamblerLegacyWaveformRuntime.onSessionStart(); RamblerLegacyWaveformRuntime.onListeningLevel(host, 60); RamblerLegacyWaveformRuntime.onProcessing(host);
        assertNull(host.getBackground()); assertNull(RamblerLegacyWaveformRuntime.installedDrawableForTesting(host));
    }

    @Test
    public void android12HostsTheBarAndPaintsIt() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snapshot(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE));
        RamblerLegacyWaveformRuntime.onSessionStart(); RamblerLegacyWaveformRuntime.onListeningLevel(host, 80);
        Drawable bg = host.getBackground(); assertTrue(bg instanceof RamblerLegacyWaveformDrawable);
        bg.setBounds(0, 0, 600, 120); Canvas c = canvas(); boolean painted = false;
        for (int i = 0; i < 30; i++) { RamblerLegacyWaveformRuntime.onListeningLevel(host, 80); painted |= RamblerWaveformRuntime.maybeDraw(bg, c); }
        assertTrue(painted);
        RamblerLegacyWaveformRuntime.onProcessing(host); assertTrue(((RamblerLegacyWaveformDrawable) bg).isProcessing());
        RamblerLegacyWaveformRuntime.onStop(host); assertNull(host.getBackground()); assertFalse(((RamblerLegacyWaveformDrawable) bg).isActive());
    }

    @Test
    public void existingBackgroundIsKeptUnderneathAndRestored() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(30);
        ColorDrawable orig = new ColorDrawable(Color.DKGRAY); host.setBackground(orig);
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 40);
        Drawable bg = host.getBackground(); assertTrue(bg instanceof LayerDrawable);
        assertSame(orig, ((LayerDrawable) bg).getDrawable(0));
        assertTrue(((LayerDrawable) bg).getDrawable(1) instanceof RamblerLegacyWaveformDrawable);
        RamblerLegacyWaveformRuntime.onStop(host); assertSame(orig, host.getBackground());
    }

    @Test
    public void gboardDefaultDrawsAStockStyleBarOnLegacyDevices() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snapshot(RamblerWaveformSettings.LISTENING_STOCK));
        RamblerLegacyWaveformRuntime.onSessionStart(); RamblerLegacyWaveformRuntime.onListeningLevel(host, 80);
        Drawable bg = host.getBackground(); assertTrue(bg instanceof RamblerLegacyWaveformDrawable);
        bg.setBounds(0, 0, 600, 120);
        assertTrue(RamblerWaveformRuntime.maybeDraw(bg, canvas()));
        RamblerLegacyWaveformRuntime.onStop(host); assertNull(host.getBackground());
    }

    @Test
    public void gboardDefaultLeavesAndroid13Alone() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(33);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snapshot(RamblerWaveformSettings.LISTENING_STOCK));
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 80);
        assertNull(host.getBackground());
        assertFalse(RamblerWaveformRuntime.maybeDraw(new RamblerLegacyWaveformDrawable(), canvas()));
    }

    @Test
    public void levelsAfterStopAreIgnoredUntilNextSession() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 50); RamblerLegacyWaveformRuntime.onStop(host);
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 50); assertNull(host.getBackground());
        RamblerLegacyWaveformRuntime.onSessionStart(); RamblerLegacyWaveformRuntime.onListeningLevel(host, 50);
        assertTrue(host.getBackground() instanceof RamblerLegacyWaveformDrawable);
    }

    @Test
    public void patchEntryPointsReadTheControllerHostViewField() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        FakeController ctrl = new FakeController(); ctrl.e = host; ctrl.l = new View(RuntimeEnvironment.getApplication());
        assertSame(host, RamblerLegacyWaveformRuntime.hostView(ctrl));
        RamblerLegacyWaveformRuntime.onSessionStart(); RamblerLegacyWaveformRuntime.onListeningLevel((Object) ctrl, 70);
        assertTrue(host.getBackground() instanceof RamblerLegacyWaveformDrawable); assertNull(ctrl.l.getBackground());
        RamblerLegacyWaveformRuntime.onStop((Object) ctrl); assertNull(host.getBackground());
        ctrl.e = null; RamblerLegacyWaveformRuntime.onListeningLevel((Object) ctrl, 70);
        RamblerLegacyWaveformRuntime.onProcessing((Object) ctrl); RamblerLegacyWaveformRuntime.onStop((Object) ctrl);
    }

    @Test
    public void gboardDefaultGradientDrawsOnLegacyDevices() {
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snapshot(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT));
        RamblerLegacyWaveformRuntime.onSessionStart(); RamblerLegacyWaveformRuntime.onListeningLevel(host, 70);
        Drawable bg = host.getBackground(); assertTrue(bg instanceof RamblerLegacyWaveformDrawable);
        bg.setBounds(0, 0, 600, 120); assertTrue(RamblerWaveformRuntime.maybeDraw(bg, canvas()));
        RamblerLegacyWaveformRuntime.onStop(host);
    }

    @Test
    public void gradientStyleIsAcceptedAndDistinctFromStock() {
        assertEquals(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT, RamblerWaveformSettings.normalizeListeningStyle(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT));
        RamblerWaveformSettings.SettingsSnapshot g = snapshot(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT);
        assertFalse(g.isStock()); assertTrue(g.isStockGradient() && g.isGboardDefault());
    }
}
