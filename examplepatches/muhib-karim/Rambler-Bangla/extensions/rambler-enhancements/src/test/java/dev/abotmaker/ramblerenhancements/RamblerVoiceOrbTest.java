package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.util.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerVoiceOrbTest {
    @Before public void setUp() { RamblerVoiceOrbRuntime.resetForTesting(); }
    @After public void tearDown() { RamblerVoiceOrbRuntime.resetForTesting(); }

    @Test
    public void onInputViewStartedCapturesAndResetsActiveInputMethodService() {
        assertNull(RamblerVoiceOrbRuntime.getActiveInputMethodService());
        InputMethodService svc = Robolectric.buildService(InputMethodService.class).create().get();
        RamblerVoiceOrbRuntime.onInputViewStarted(svc, new EditorInfo());
        assertSame(svc, RamblerVoiceOrbRuntime.getActiveInputMethodService());
        RamblerVoiceOrbRuntime.resetForTesting(); assertNull(RamblerVoiceOrbRuntime.getActiveInputMethodService());
    }

    @Test
    public void compactLegacyAccessPointsPanelHidesCustomizeBannerAndCompactsGridIdempotently() {
        Application app = RuntimeEnvironment.getApplication();
        float d = app.getResources().getDisplayMetrics().density;
        int dp4 = Math.round(4f * d), dp12 = Math.round(12f * d);

        LinearLayout root = new LinearLayout(app); root.setOrientation(LinearLayout.VERTICAL);
        TextView banner = new TextView(app); banner.setId(RamblerVoiceOrbRuntime.LEGACY_CUSTOMIZE_BANNER_ID);
        banner.setText("Hold and drag to customize"); root.addView(banner);

        ScrollView scroll = new ScrollView(app);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Math.round(24f * d); scroll.setLayoutParams(lp);
        scroll.setPadding(0, Math.round(16f * d), 0, 0); root.addView(scroll);

        LinearLayout panel = new LinearLayout(app); panel.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < 12; i++) { View t = new View(app); t.setPadding(8, Math.round(16f * d), 8, Math.round(16f * d)); panel.addView(t); }
        scroll.addView(panel);

        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(panel);
        assertEquals(View.GONE, banner.getVisibility());
        assertEquals(0, ((ViewGroup.MarginLayoutParams) scroll.getLayoutParams()).topMargin);
        assertTrue(scroll.getPaddingTop() <= dp4);
        for (int i = 0; i < panel.getChildCount(); i++) assertTrue(panel.getChildAt(i).getPaddingTop() + panel.getChildAt(i).getPaddingBottom() <= dp12);

        int pt = scroll.getPaddingTop(), tp = panel.getChildAt(0).getPaddingTop();
        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(panel);
        assertEquals(View.GONE, banner.getVisibility()); assertEquals(pt, scroll.getPaddingTop()); assertEquals(tp, panel.getChildAt(0).getPaddingTop());
        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(null);
        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(new FrameLayout(app));
    }

    @Test
    public void toolbarCatalogGatesSingleVoiceToolbarAccessPointByFeatureAndSetting() {
        Application app = RuntimeEnvironment.getApplication();
        boolean prev = RamblerDynamicConfig.FEATURE_VOICE_ORB;
        try {
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
            RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
            assertTrue(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
            List<String> en = RamblerToolbarAccessPoint.updateCatalogTokens(Arrays.asList("clipboard", "settings"), true, RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app), true);
            assertTrue(en.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN) && en.contains(RamblerToolbarAccessPoint.TOKEN));

            RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, false);
            assertFalse(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
            List<String> pr = RamblerToolbarAccessPoint.updateCatalogTokens(en, true, RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app), true);
            assertFalse(pr.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN)); assertTrue(pr.contains(RamblerToolbarAccessPoint.TOKEN));

            RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, true);
            RamblerDynamicConfig.FEATURE_VOICE_ORB = false;
            assertFalse(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
        } finally { RamblerDynamicConfig.FEATURE_VOICE_ORB = prev; RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit(); }
    }
}
