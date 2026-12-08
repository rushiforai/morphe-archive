package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.Arrays;
import java.util.List;

/**
 * Focused Robolectric tests for {@link RamblerVoiceOrbRuntime} (active {@link InputMethodService}
 * capture and Classic 4-Dots panel compaction) and the v40.1.0 single {@code "Voice Toolbar"}
 * access point gating in {@link RamblerToolbarAccessPoint}.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerVoiceOrbTest {

    @Before
    public void setUp() {
        RamblerVoiceOrbRuntime.resetForTesting();
    }

    @After
    public void tearDown() {
        RamblerVoiceOrbRuntime.resetForTesting();
    }

    @Test
    public void onInputViewStartedCapturesAndResetsActiveInputMethodService() {
        assertNull(RamblerVoiceOrbRuntime.getActiveInputMethodService());
        InputMethodService service = Robolectric.buildService(InputMethodService.class).create().get();
        RamblerVoiceOrbRuntime.onInputViewStarted(service, new EditorInfo());
        assertSame(service, RamblerVoiceOrbRuntime.getActiveInputMethodService());

        RamblerVoiceOrbRuntime.resetForTesting();
        assertNull(RamblerVoiceOrbRuntime.getActiveInputMethodService());
    }

    @Test
    public void compactLegacyAccessPointsPanelHidesCustomizeBannerAndCompactsGridIdempotently() {
        Application app = RuntimeEnvironment.getApplication();
        float density = app.getResources().getDisplayMetrics().density;
        int dp4 = Math.round(4f * density);
        int dp12 = Math.round(12f * density);

        LinearLayout root = new LinearLayout(app);
        root.setOrientation(LinearLayout.VERTICAL);

        TextView banner = new TextView(app);
        banner.setId(RamblerVoiceOrbRuntime.LEGACY_CUSTOMIZE_BANNER_ID);
        banner.setText("Hold and drag to customize");
        root.addView(banner);

        ScrollView scroll = new ScrollView(app);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = Math.round(24f * density);
        scroll.setLayoutParams(scrollLp);
        scroll.setPadding(0, Math.round(16f * density), 0, 0);
        root.addView(scroll);

        LinearLayout panel = new LinearLayout(app);
        panel.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < 12; i++) {
            View tile = new View(app);
            tile.setPadding(8, Math.round(16f * density), 8, Math.round(16f * density));
            panel.addView(tile);
        }
        scroll.addView(panel);

        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(panel);

        assertEquals(View.GONE, banner.getVisibility());
        assertEquals(0, ((ViewGroup.MarginLayoutParams) scroll.getLayoutParams()).topMargin);
        assertTrue(scroll.getPaddingTop() <= dp4);
        for (int i = 0; i < panel.getChildCount(); i++) {
            View tile = panel.getChildAt(i);
            assertTrue(tile.getPaddingTop() + tile.getPaddingBottom() <= dp12);
        }

        // Idempotency + null/detached view safety
        int savedPadTop = scroll.getPaddingTop();
        int savedTilePad = panel.getChildAt(0).getPaddingTop();
        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(panel);
        assertEquals(View.GONE, banner.getVisibility());
        assertEquals(savedPadTop, scroll.getPaddingTop());
        assertEquals(savedTilePad, panel.getChildAt(0).getPaddingTop());

        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(null);
        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(new FrameLayout(app));
    }

    @Test
    public void toolbarCatalogGatesSingleVoiceToolbarAccessPointByFeatureAndSetting() {
        Application app = RuntimeEnvironment.getApplication();
        boolean prevFeature = RamblerDynamicConfig.FEATURE_VOICE_ORB;
        try {
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();

            // Enabled when FEATURE_VOICE_ORB and Floating Voice Toolbar toggle are ON
            RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
            assertTrue(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
            List<String> enabled = RamblerToolbarAccessPoint.updateCatalogTokens(
                    Arrays.asList("clipboard", "settings"),
                    true,
                    RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app),
                    true);
            assertTrue(enabled.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN));
            assertTrue(enabled.contains(RamblerToolbarAccessPoint.TOKEN));

            // Disabling the Floating Voice Toolbar setting prunes VOICE_ORB_TOKEN cleanly
            RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, false);
            assertFalse(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
            List<String> pruned = RamblerToolbarAccessPoint.updateCatalogTokens(
                    enabled,
                    true,
                    RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app),
                    true);
            assertFalse(pruned.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN));
            assertTrue(pruned.contains(RamblerToolbarAccessPoint.TOKEN));

            // Patch feature flag OFF also excludes VOICE_ORB_TOKEN
            RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, true);
            RamblerDynamicConfig.FEATURE_VOICE_ORB = false;
            assertFalse(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
        } finally {
            RamblerDynamicConfig.FEATURE_VOICE_ORB = prevFeature;
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
        }
    }
}
