package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.VibrationEffect;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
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
public final class RamblerLiveThemesTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        RamblerLiveThemesSettings.openPrefs(app).edit().clear().commit();
        RamblerDynamicConfig.FEATURE_LIVE_THEMES = true;
        RamblerLiveThemesRuntime.resetForTesting();
    }

    @After public void tearDown() {
        RamblerLiveThemesRuntime.resetForTesting();
    }

    @Test public void all40PresetsApplyNormalizePersistAndSupportSurpriseAndReset() {
        assertEquals(60, RamblerLiveThemesSettings.PRESETS.size());
        assertEquals(45, RamblerLiveThemesSettings.SCENES.length);
        assertEquals(11, RamblerLiveThemesSettings.SURFACES.length);
        assertEquals(14, RamblerLiveThemesSettings.ACCENTS.length);
        assertEquals(20, RamblerLiveThemesSettings.TAP_EFFECTS.length);
        assertEquals(11, RamblerLiveThemesSettings.BUDDIES.length);
        assertEquals(18, RamblerLiveThemesSettings.SOUND_PACKS.length);
        assertEquals(16, RamblerLiveThemeSoundEngine.SYNTH_PACKS.length);
        assertEquals(7, RamblerLiveThemesSettings.HAPTIC_PROFILES.length);
        assertFalse(RamblerLiveThemesSettings.readConfig(app).enabled);
        assertNull(RamblerLiveThemesSettings.badgeLabel(app));

        for (RamblerLiveThemesSettings.Preset p : RamblerLiveThemesSettings.PRESETS) {
            assertTrue("Preset failed to apply: " + p.id, RamblerLiveThemesSettings.applyPreset(app, p.id, true));
            RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(app);
            assertTrue(cfg.enabled);
            assertEquals(p.id, cfg.presetId);
            assertEquals(p.scene, cfg.scene);
            assertEquals(p.surface, cfg.surface);
            assertEquals(p.keyOpacity, cfg.keyOpacity);
            assertEquals(p.tapEffect, cfg.tapEffect);
            assertEquals(p.swipeTrail, cfg.swipeTrail);
            assertEquals(p.buddy, cfg.buddy);
            assertEquals(p.accent, cfg.accent);
            assertEquals(p.soundPack, cfg.soundPack);
            assertEquals(p.hapticProfile, cfg.hapticProfile);
            assertEquals(p.badge, RamblerLiveThemesSettings.badgeLabel(app));
        }

        for (long seed = 1L; seed <= 60L; seed++) {
            RamblerLiveThemesSettings.Config surprise = RamblerLiveThemesSettings.applySurpriseMe(app, seed);
            assertTrue(surprise.enabled);
            assertEquals("custom", surprise.presetId);
            assertNotEquals("none", surprise.scene);
            assertEquals("Custom", RamblerLiveThemesSettings.badgeLabel(app));
            if ("win98".equals(surprise.scene)) {
                assertEquals("seed=" + seed, "retro_bevel", surprise.surface);
            } else {
                assertEquals("Harmony mismatch for seed=" + seed + " scene=" + surprise.scene + " surface=" + surprise.surface,
                        surprise.isLightSceneOrDeck(), surprise.isLightSurface());
            }
        }

        assertTrue(RamblerLiveThemesSettings.resetDefaults(app));
        RamblerLiveThemesSettings.Config reset = RamblerLiveThemesSettings.readConfig(app);
        assertFalse(reset.enabled);
        assertEquals("koi_glass", reset.presetId);
        assertEquals("koi", reset.scene);
    }

    @Test public void rendererDrawsAllScenesTapEffectsBuddiesAndAdaptiveFrameDelays() {
        Bitmap bmp = Bitmap.createBitmap(480, 260, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        RamblerLiveThemeRenderer renderer = new RamblerLiveThemeRenderer();
        renderer.setDensity(2.5f);
        renderer.setSpacebarRect(new RectF(100f, 200f, 380f, 248f));

        long now = 10_000L;
        renderer.onTap(210f, 120f, 44, now);
        renderer.onTap(260f, 140f, 62, now + 40L);
        renderer.onTap(400f, 220f, 66, now + 80L); // triggers paw reach + Tok hop
        renderer.onTap(420f, 160f, 67, now + 120L); // triggers Tok wince
        renderer.onSwipeMove(120f, 120f, now + 90L);
        renderer.onSwipeMove(220f, 130f, now + 110L);

        for (String scene : RamblerLiveThemesSettings.SCENES) {
            RamblerLiveThemesSettings.Config cfg = new RamblerLiveThemesSettings.Config(
                    true, "custom", scene, "glass_dark", 42, "water_ripple", true, "neko_cat",
                    "auto", "pebble", 65, "plip", 70, "auto_60");
            renderer.drawBackground(canvas, 480, 260, now + 140L, cfg);
            renderer.drawForeground(canvas, 480, 260, now + 140L, cfg);
        }

        for (String tap : RamblerLiveThemesSettings.TAP_EFFECTS) {
            RamblerLiveThemesSettings.Config cfg = new RamblerLiveThemesSettings.Config(
                    true, "custom", "koi", "matte_3d_dark", 90, tap, true, "bengal_cub",
                    "vermilion", "thock", 65, "crisp", 70, "auto_60");
            renderer.drawForeground(canvas, 480, 260, now + 160L, cfg);
        }

        // All corner & spacebar buddies (awake + sleeping)
        for (String buddy : new String[]{"tok_spacebar", "shiba_pup", "android_bot", "neko_cat", "stretch_cat", "bengal_cub", "calico_cat", "bongo_cat", "mochi_bunny", "capybara"}) {
            RamblerLiveThemesSettings.Config buddyCfg = new RamblerLiveThemesSettings.Config(
                    true, "custom", "lofi", "glass_dark", 46, "sound_rings", true, buddy,
                    "cyan", "kalimba", 65, "bouncy", 70, "auto_60");
            renderer.drawForeground(canvas, 480, 260, now + 150L, buddyCfg);
            renderer.drawForeground(canvas, 480, 260, now + 6000L, buddyCfg);
        }

        // Adaptive power: reduced_static stops idle loop when transients end
        RamblerLiveThemesSettings.Config staticCfg = new RamblerLiveThemesSettings.Config(
                true, "koi_glass", "koi", "glass_dark", 40, "none", false, "none",
                "teal", "stock", 50, "stock", 50, "reduced_static");
        renderer.clearTransientEffects();
        assertEquals(-1L, renderer.recommendedFrameDelayMs(now + 10_000L, staticCfg, false, false));

        RamblerLiveThemesSettings.Config koiCfg = new RamblerLiveThemesSettings.Config(
                true, "koi_glass", "koi", "glass_dark", 40, "water_ripple", true, "none",
                "teal", "pebble", 65, "plip", 70, "auto_60");
        assertTrue(renderer.recommendedFrameDelayMs(now + 10_000L, koiCfg, false, true) < 0L);
        assertEquals(50L, renderer.recommendedFrameDelayMs(now + 10_000L, koiCfg, true, false));
        bmp.recycle();
    }

    @Test public void soundEngineSynthesizesValidWavForAllPacksAndAdvancesChords() {
        for (String pack : RamblerLiveThemeSoundEngine.SYNTH_PACKS) {
            for (int v = 0; v < RamblerLiveThemeSoundEngine.VOICES_PER_PACK; v++) {
                byte[] wav = RamblerLiveThemeSoundEngine.synthesizeWavBytes(pack, v);
                assertNotNull(pack + " v" + v, wav);
                assertTrue(pack + " v" + v + " len=" + wav.length, wav.length > 200);
                assertEquals("RIFF", new String(wav, 0, 4, StandardCharsets.US_ASCII));
                assertEquals("WAVE", new String(wav, 8, 4, StandardCharsets.US_ASCII));
                assertEquals("fmt ", new String(wav, 12, 4, StandardCharsets.US_ASCII));
                assertEquals("data", new String(wav, 36, 4, StandardCharsets.US_ASCII));
            }
        }

        List<String> played = new ArrayList<>();
        RamblerLiveThemeSoundEngine.setPlaybackListenerForTesting((pack, voice, gain) -> played.add(pack + ":" + voice));
        RamblerLiveThemeSoundEngine.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_NORMAL);

        RamblerLiveThemesSettings.Config stockCfg = new RamblerLiveThemesSettings.Config(
                true, "custom", "koi", "glass_dark", 42, "water_ripple", true, "none", "teal",
                "stock", 65, "stock", 70, "auto_60");
        assertFalse(RamblerLiveThemeSoundEngine.playKeySound(app, stockCfg, 44));

        RamblerLiveThemesSettings.Config silentCfg = new RamblerLiveThemesSettings.Config(
                true, "custom", "koi", "glass_dark", 42, "water_ripple", true, "none", "teal",
                "silent", 65, "stock", 70, "auto_60");
        assertTrue(RamblerLiveThemeSoundEngine.playKeySound(app, silentCfg, 44));
        assertTrue(played.isEmpty());

        RamblerLiveThemesSettings.Config lofiCfg = new RamblerLiveThemesSettings.Config(
                true, "lofi_room", "lofi", "glass_dark", 48, "sound_rings", true, "none", "amber",
                "lofi_chords", 70, "soft", 60, "auto_60");
        assertEquals(0, RamblerLiveThemeSoundEngine.getChordStepForTesting());
        assertTrue(RamblerLiveThemeSoundEngine.playKeySound(app, lofiCfg, 29));
        assertTrue(RamblerLiveThemeSoundEngine.playKeySound(app, lofiCfg, 62)); // space advances chord
        assertEquals(1, RamblerLiveThemeSoundEngine.getChordStepForTesting());
        assertTrue(RamblerLiveThemeSoundEngine.playKeySound(app, lofiCfg, 66)); // enter advances chord
        assertEquals(2, RamblerLiveThemeSoundEngine.getChordStepForTesting());
        assertEquals(3, played.size());

        // Marimba chord progression also advances on space/enter
        RamblerLiveThemesSettings.Config marimbaCfg = new RamblerLiveThemesSettings.Config(
                true, "solar_dune", "dune", "glass_dark", 48, "ember_sparks", true, "none", "amber",
                "marimba", 70, "soft", 60, "auto_60");
        int beforeMarimba = RamblerLiveThemeSoundEngine.getChordStepForTesting();
        assertTrue(RamblerLiveThemeSoundEngine.playKeySound(app, marimbaCfg, 62));
        assertEquals((beforeMarimba + 1) & 3, RamblerLiveThemeSoundEngine.getChordStepForTesting());

        // Silent ringer suppresses live sound
        played.clear();
        RamblerLiveThemeSoundEngine.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_SILENT);
        assertTrue(RamblerLiveThemeSoundEngine.playKeySound(app, lofiCfg, 29));
        assertTrue(played.isEmpty());
    }

    @Test public void hapticsEngineBuildsEffectsAcrossProfilesAndSdkLevels() {
        int[] sdks = {Build.VERSION_CODES.O, Build.VERSION_CODES.Q, Build.VERSION_CODES.R, Build.VERSION_CODES.S, Build.VERSION_CODES.TIRAMISU};
        int[] keys = {29, 62, 67, 66};
        for (String profile : new String[]{"plip", "thock", "crisp", "bouncy", "soft"}) {
            for (int sdk : sdks) {
                for (int k : keys) {
                    VibrationEffect e = RamblerLiveThemeHapticsEngine.buildEffectForTesting(profile, 75, k, sdk, sdk >= Build.VERSION_CODES.R);
                    assertNotNull(profile + " sdk=" + sdk + " key=" + k, e);
                }
            }
        }
        assertNull(RamblerLiveThemeHapticsEngine.buildEffectForTesting("stock", 75, 29, 33, true));
        assertNull(RamblerLiveThemeHapticsEngine.buildEffectForTesting("off", 75, 29, 33, true));
    }

    @Test public void runtimeAttachesRestylesRestoresAndHaltsOnHide() {
        FrameLayout root = new FrameLayout(app);
        root.setTag(".keyboard-base-area.keyboard-outline");
        ColorDrawable origRootBg = new ColorDrawable(Color.DKGRAY);
        root.setBackground(origRootBg);

        FrameLayout body = new FrameLayout(app);
        body.setTag(".keyboard-body-area");
        body.setBackground(new ColorDrawable(Color.GRAY));
        root.addView(body);

        View key = new View(app);
        key.setTag(".keytop");
        ColorDrawable origKeyBg = new ColorDrawable(Color.LTGRAY);
        key.setBackground(origKeyBg);
        body.addView(key);

        FrameLayout actionKeytop = new FrameLayout(app);
        actionKeytop.setTag(".keytop.for-action-key");
        ImageView action = new ImageView(app);
        action.setTag(".background-icon.for-action-key");
        ColorDrawable origActionBg = new ColorDrawable(Color.BLUE);
        action.setBackground(origActionBg);
        action.setImageAlpha(255);
        actionKeytop.addView(action);
        body.addView(actionKeytop);

        FrameLayout delContainer = new FrameLayout(app);
        delContainer.setContentDescription("Delete");
        View delKeytop = new View(app);
        delKeytop.setTag(".keytop");
        ColorDrawable origDelBg = new ColorDrawable(Color.DKGRAY);
        delKeytop.setBackground(origDelBg);
        delContainer.addView(delKeytop);
        body.addView(delContainer);

        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 640);

        RamblerLiveThemesSettings.applyPreset(app, "neko_tactile", true);
        RamblerLiveThemesSettings.Config neko = RamblerLiveThemesSettings.readConfig(app);
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, neko));
        assertTrue(RamblerLiveThemesRuntime.isAttachedForTesting());
        assertNotSame(origRootBg, root.getBackground());
        assertEquals(0, body.getBackground().getAlpha());
        android.graphics.Rect fgBounds = RamblerLiveThemesRuntime.getForegroundBoundsForTesting();
        assertNotNull(fgBounds);
        assertEquals(1080, fgBounds.width());
        assertEquals(640, fgBounds.height());
        assertTrue(key.getBackground() instanceof RamblerLiveThemesRuntime.Matte3DKeyDrawable);
        assertTrue(actionKeytop.getBackground() instanceof RamblerLiveThemesRuntime.Matte3DKeyDrawable);
        assertEquals(0, action.getImageAlpha());
        assertEquals(0, action.getBackground().getAlpha());
        assertTrue(delKeytop.getBackground() instanceof RamblerLiveThemesRuntime.Matte3DKeyDrawable);

        // Touch & sound hook fire cleanly without throwing
        MotionEvent down = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_DOWN, 200f, 300f, 0);
        RamblerLiveThemesRuntime.onKeyboardTouchEvent(root, down);
        down.recycle();
        RamblerLiveThemeSoundEngine.setPlaybackListenerForTesting((p, v, g) -> {});
        assertTrue(RamblerLiveThemesRuntime.onPressEffectSound(null, key, 44));

        // Hide stops scheduled frame loop
        RamblerLiveThemesRuntime.onInputWindowHidden();
        assertFalse(RamblerLiveThemesRuntime.isFrameLoopScheduledForTesting());

        // Disabling restores original root and key drawables cleanly
        RamblerLiveThemesSettings.resetDefaults(app);
        RamblerLiveThemesRuntime.attachToRootForTesting(root, RamblerLiveThemesSettings.readConfig(app));
        assertFalse(RamblerLiveThemesRuntime.isAttachedForTesting());
        assertSame(origRootBg, root.getBackground());
        assertSame(origKeyBg, key.getBackground());
        assertNull(actionKeytop.getBackground());
        assertSame(origActionBg, action.getBackground());
        assertEquals(255, action.getImageAlpha());
        assertEquals(255, action.getBackground().getAlpha());
        assertSame(origDelBg, delKeytop.getBackground());

        // Glass theme replaces keytop with GlassKeyDrawable, recolors label & icon to white, and restores on disable
        android.widget.TextView keyLabel = new android.widget.TextView(app);
        keyLabel.setTextColor(Color.BLACK);
        android.content.res.ColorStateList origTextColors = keyLabel.getTextColors();
        body.addView(keyLabel);

        ImageView toolbarIcon = new ImageView(app);
        toolbarIcon.setTag(".icon.for-access-point-icon");
        toolbarIcon.setImageTintList(null);
        body.addView(toolbarIcon);

        RamblerLiveThemesSettings.applyPreset(app, "koi_glass", true);
        RamblerLiveThemesSettings.Config koi = RamblerLiveThemesSettings.readConfig(app);
        assertEquals(50, koi.keyOpacity);
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, koi));
        assertTrue(key.getBackground() instanceof RamblerLiveThemesRuntime.GlassKeyDrawable);
        assertTrue(actionKeytop.getBackground() instanceof RamblerLiveThemesRuntime.GlassKeyDrawable);
        assertEquals(0, action.getImageAlpha());
        assertEquals(0, action.getBackground().getAlpha());
        assertEquals(Color.rgb(0xF4, 0xF7, 0xFA), keyLabel.getCurrentTextColor());
        assertNotNull(toolbarIcon.getImageTintList());
        assertEquals(Color.rgb(0xF4, 0xF7, 0xFA), toolbarIcon.getImageTintList().getDefaultColor());
        assertNotNull(toolbarIcon.getColorFilter());

        RamblerLiveThemesSettings.resetDefaults(app);
        RamblerLiveThemesRuntime.attachToRootForTesting(root, RamblerLiveThemesSettings.readConfig(app));
        assertSame(origKeyBg, key.getBackground());
        assertEquals(origTextColors.getDefaultColor(), keyLabel.getCurrentTextColor());
        assertNull(toolbarIcon.getImageTintList());
        assertNull(toolbarIcon.getColorFilter());
    }

    @Test public void contrastNestedKeycapsActionKeysAndRestoreWorkCleanly() {
        FrameLayout root = new FrameLayout(app);
        root.setTag(".keyboard-base-area.keyboard-outline");
        root.setBackground(new ColorDrawable(Color.DKGRAY));

        FrameLayout header = new FrameLayout(app);
        header.setTag(".keyboard-header-area");
        root.addView(header);

        ImageView accessIcon = new ImageView(app);
        accessIcon.setTag(".icon.for-access-point-icon");
        header.addView(accessIcon);

        TextView suggestion = new TextView(app);
        suggestion.setTextColor(Color.BLACK);
        android.content.res.ColorStateList origSuggColors = suggestion.getTextColors();
        header.addView(suggestion);

        ImageView micIcon = new ImageView(app);
        micIcon.setTag(".icon.for-header-icon.for-mic");
        header.addView(micIcon);

        FrameLayout body = new FrameLayout(app);
        body.setTag(".keyboard-body-area");
        root.addView(body);

        // Nested .keytop must only style outer keycap and zero inner background alpha
        FrameLayout outerKey = new FrameLayout(app);
        outerKey.setTag(".keytop");
        ColorDrawable origOuterBg = new ColorDrawable(Color.LTGRAY);
        outerKey.setBackground(origOuterBg);
        View innerKey = new View(app);
        innerKey.setTag(".keytop");
        ColorDrawable origInnerBg = new ColorDrawable(Color.LTGRAY);
        innerKey.setBackground(origInnerBg);
        TextView keyLabel = new TextView(app);
        keyLabel.setTextColor(Color.GRAY);
        outerKey.addView(innerKey);
        outerKey.addView(keyLabel);
        body.addView(outerKey);

        // Stock res/Ytt.xml action key pattern: null outer background + ImageView pill + icon
        FrameLayout actionOuter = new FrameLayout(app);
        actionOuter.setTag(".keytop.for-action-key");
        ImageView actionPill = new ImageView(app);
        actionPill.setTag(".background-icon.for-action-key");
        actionPill.setImageAlpha(255);
        ImageView actionIcon = new ImageView(app);
        actionIcon.setTag(".icon.for-action-key");
        actionOuter.addView(actionPill);
        actionOuter.addView(actionIcon);
        body.addView(actionOuter);

        // Stock res/pSj.xml active Shift/CapsLock pattern
        FrameLayout shiftOuter = new FrameLayout(app);
        shiftOuter.setTag(".keytop.for-capslock-key.for-capslock-active");
        ImageView shiftPill = new ImageView(app);
        shiftPill.setTag(".background-icon.for-capslock-key.for-capslock-active");
        shiftPill.setImageAlpha(255);
        ImageView shiftIcon = new ImageView(app);
        shiftIcon.setTag(".icon.for-capslock-key.for-capslock-active");
        shiftOuter.addView(shiftPill);
        shiftOuter.addView(shiftIcon);
        body.addView(shiftOuter);

        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 640);

        int white = Color.rgb(0xF4, 0xF7, 0xFA);
        int charcoal = Color.rgb(0x1B, 0x1E, 0x24);

        // Dark scene (vector_hud) + light surface (glass_light)
        RamblerLiveThemesSettings.Config mixed = new RamblerLiveThemesSettings.Config(
                true, "custom", "vector_hud", "glass_light", 65, "hud_lock", true, "neko_cat",
                "emerald", "click", 65, "crisp", 70, "auto_60");
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, mixed));
        assertEquals(white, accessIcon.getImageTintList().getDefaultColor());
        assertNotNull(accessIcon.getColorFilter());
        assertEquals(white, suggestion.getCurrentTextColor());
        assertEquals(charcoal, keyLabel.getCurrentTextColor());
        assertEquals(charcoal, micIcon.getImageTintList().getDefaultColor());
        assertTrue(outerKey.getBackground() instanceof RamblerLiveThemesRuntime.LiveKeyDrawable);
        assertFalse(innerKey.getBackground() instanceof RamblerLiveThemesRuntime.LiveKeyDrawable);
        assertEquals(0, innerKey.getBackground().getAlpha());
        assertTrue(actionOuter.getBackground() instanceof RamblerLiveThemesRuntime.LiveKeyDrawable);
        assertTrue(((RamblerLiveThemesRuntime.LiveKeyDrawable) actionOuter.getBackground()).isAccentKey());
        assertEquals(0, actionPill.getImageAlpha());
        assertEquals(Color.WHITE, actionIcon.getImageTintList().getDefaultColor());
        assertNotNull(actionIcon.getColorFilter());
        assertTrue(shiftOuter.getBackground() instanceof RamblerLiveThemesRuntime.LiveKeyDrawable);
        assertTrue(((RamblerLiveThemesRuntime.LiveKeyDrawable) shiftOuter.getBackground()).isAccentKey());
        assertEquals(0, shiftPill.getImageAlpha());
        assertEquals(Color.WHITE, shiftIcon.getImageTintList().getDefaultColor());

        // Light scene (porcelain) + retro_bevel
        RamblerLiveThemesSettings.applyPreset(app, "porcelain_chime", true);
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, RamblerLiveThemesSettings.readConfig(app)));
        assertEquals(charcoal, accessIcon.getImageTintList().getDefaultColor());
        assertEquals(charcoal, suggestion.getCurrentTextColor());
        assertTrue(outerKey.getBackground() instanceof RamblerLiveThemesRuntime.RetroBevelKeyDrawable);

        // Disabling restores drawables, tints, color filters, and pill imageAlpha
        RamblerLiveThemesSettings.resetDefaults(app);
        RamblerLiveThemesRuntime.attachToRootForTesting(root, RamblerLiveThemesSettings.readConfig(app));
        assertSame(origOuterBg, outerKey.getBackground());
        assertSame(origInnerBg, innerKey.getBackground());
        assertNull(actionOuter.getBackground());
        assertNull(shiftOuter.getBackground());
        assertEquals(255, actionPill.getImageAlpha());
        assertEquals(255, shiftPill.getImageAlpha());
        assertNull(accessIcon.getImageTintList());
        assertNull(accessIcon.getColorFilter());
        assertNull(actionIcon.getImageTintList());
        assertNull(actionIcon.getColorFilter());
        assertNull(shiftIcon.getImageTintList());
        assertNull(shiftIcon.getColorFilter());
        assertEquals(origSuggColors.getDefaultColor(), suggestion.getCurrentTextColor());
    }

    @Test public void previewViewMeasuresLayoutsDrawsAndHandlesTouch() {
        RamblerLiveThemesSettings.applyPreset(app, "koi_glass", true);
        RamblerLiveThemePreviewView pv = new RamblerLiveThemePreviewView(app);
        pv.measure(View.MeasureSpec.makeMeasureSpec(900, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.AT_MOST));
        pv.layout(0, 0, pv.getMeasuredWidth(), pv.getMeasuredHeight());
        assertTrue(pv.getMeasuredWidth() == 900 && pv.getMeasuredHeight() > 100);

        Bitmap bmp = Bitmap.createBitmap(pv.getMeasuredWidth(), pv.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        pv.draw(new Canvas(bmp));

        MotionEvent down = MotionEvent.obtain(10L, 10L, MotionEvent.ACTION_DOWN, 400f, 250f, 0);
        MotionEvent move = MotionEvent.obtain(10L, 25L, MotionEvent.ACTION_MOVE, 460f, 260f, 0);
        MotionEvent up = MotionEvent.obtain(10L, 40L, MotionEvent.ACTION_UP, 460f, 260f, 0);
        assertTrue(pv.onTouchEvent(down));
        assertTrue(pv.onTouchEvent(move));
        assertTrue(pv.onTouchEvent(up));
        down.recycle();
        move.recycle();
        up.recycle();

        pv.reloadConfig();
        pv.draw(new Canvas(bmp));
        bmp.recycle();
    }

    @Test public void headerSurfaceClearingAndActionShiftHoldersWorkCleanly() {
        FrameLayout root = new FrameLayout(app);
        root.setTag(".keyboard-base-area.keyboard-outline");
        root.setBackground(new ColorDrawable(Color.DKGRAY));

        FrameLayout header = new FrameLayout(app);
        header.setTag(".keyboard-header-area");
        ColorDrawable origHeaderBg = new ColorDrawable(0xFFEEEDF4);
        header.setBackground(origHeaderBg);
        root.addView(header);

        FrameLayout body = new FrameLayout(app);
        body.setTag(".keyboard-body-area");
        root.addView(body);

        // Gboard 18.5.4 action key holder hierarchy
        FrameLayout actionHolder = new FrameLayout(app);
        actionHolder.setTag(".keytop.for-action-key-holder.pill-shaped");
        ColorDrawable origActionHolderBg = new ColorDrawable(Color.LTGRAY);
        actionHolder.setBackground(origActionHolderBg);
        FrameLayout actionInner = new FrameLayout(app);
        actionInner.setTag(".keytop.for-action-key");
        ImageView actionPill = new ImageView(app);
        actionPill.setTag(".background-icon.for-action-key");
        actionPill.setImageAlpha(255);
        ImageView actionIcon = new ImageView(app);
        actionIcon.setTag(".icon.for-action-key");
        actionInner.addView(actionPill);
        actionInner.addView(actionIcon);
        actionHolder.addView(actionInner);
        body.addView(actionHolder);

        // Gboard 18.5.4 Shift/CapsLock holder hierarchy
        FrameLayout shiftHolder = new FrameLayout(app);
        shiftHolder.setTag(".keytop.for-capslock-key-holder");
        ColorDrawable origShiftHolderBg = new ColorDrawable(Color.LTGRAY);
        shiftHolder.setBackground(origShiftHolderBg);
        FrameLayout shiftInner = new FrameLayout(app);
        shiftInner.setTag(".keytop.for-capslock-key");
        ImageView shiftIcon = new ImageView(app);
        shiftIcon.setTag(".icon.for-function-key.for-capslock-key");
        shiftInner.addView(shiftIcon);
        shiftHolder.addView(shiftInner);
        body.addView(shiftHolder);

        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 640);

        for (String presetId : new String[] {"koi_glass", "neko_tactile", "porcelain_chime"}) {
            RamblerLiveThemesSettings.applyPreset(app, presetId, true);
            RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(app);
            assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, cfg));
            assertTrue(actionHolder.getBackground() instanceof RamblerLiveThemesRuntime.LiveKeyDrawable);
            assertTrue(((RamblerLiveThemesRuntime.LiveKeyDrawable) actionHolder.getBackground()).isAccentKey());
            assertFalse(actionInner.getBackground() instanceof RamblerLiveThemesRuntime.LiveKeyDrawable);
            assertEquals(0, actionPill.getImageAlpha());
            assertNotNull(actionIcon.getImageTintList());
            assertEquals(Color.WHITE, actionIcon.getImageTintList().getDefaultColor());
        }

        // Verify Neko Tactile header replacement, null ConstantState, re-clear on refresh, and deck fill
        RamblerLiveThemesSettings.applyPreset(app, "neko_tactile", true);
        RamblerLiveThemesSettings.Config neko = RamblerLiveThemesSettings.readConfig(app);
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, neko));
        assertTrue(header.getBackground() instanceof RamblerLiveThemesRuntime.TransparentSurfaceDrawable);
        assertEquals(0, header.getBackground().getAlpha());
        assertNull(header.getBackground().getConstantState());

        // Simulate Gboard replacing header background with an opaque drawable
        header.setBackground(new ColorDrawable(0xFFEEEDF4));
        RamblerLiveThemesRuntime.refreshStylesForTesting();
        assertTrue(header.getBackground() instanceof RamblerLiveThemesRuntime.TransparentSurfaceDrawable);

        // Verify renderer fills full deck (header + body) with #141417
        RamblerLiveThemeRenderer renderer = new RamblerLiveThemeRenderer();
        Bitmap deckBmp = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888);
        List<int[]> rects = new ArrayList<>();
        Canvas spyCanvas = new Canvas(deckBmp) {
            @Override public void drawRect(float left, float top, float right, float bottom, android.graphics.Paint paint) {
                rects.add(new int[] {Math.round(left), Math.round(top), Math.round(right), Math.round(bottom), paint.getColor()});
            }
        };
        renderer.drawBackground(spyCanvas, 400, 400, 100L, neko);
        int expectedDeck = Color.rgb(0x14, 0x14, 0x17);
        assertEquals(1, rects.size());
        assertArrayEquals(new int[] {0, 0, 400, 400, expectedDeck}, rects.get(0));
        deckBmp.recycle();

        // Shift/CapsLock holder transitions from regular to accent when child becomes active
        assertTrue(shiftHolder.getBackground() instanceof RamblerLiveThemesRuntime.LiveKeyDrawable);
        assertFalse(((RamblerLiveThemesRuntime.LiveKeyDrawable) shiftHolder.getBackground()).isAccentKey());
        shiftInner.setTag(".keytop.for-capslock-key.for-capslock-active");
        RamblerLiveThemesRuntime.refreshStylesForTesting();
        assertTrue(shiftHolder.getBackground() instanceof RamblerLiveThemesRuntime.LiveKeyDrawable);
        assertTrue(((RamblerLiveThemesRuntime.LiveKeyDrawable) shiftHolder.getBackground()).isAccentKey());
        assertEquals(Color.WHITE, shiftIcon.getImageTintList().getDefaultColor());

        // Disabling restores all original backgrounds, alphas, and tints
        RamblerLiveThemesSettings.resetDefaults(app);
        RamblerLiveThemesRuntime.attachToRootForTesting(root, RamblerLiveThemesSettings.readConfig(app));
        assertSame(origHeaderBg, header.getBackground());
        assertSame(origActionHolderBg, actionHolder.getBackground());
        assertSame(origShiftHolderBg, shiftHolder.getBackground());
        assertNull(actionInner.getBackground());
        assertEquals(255, actionPill.getImageAlpha());
        assertNull(actionIcon.getImageTintList());
        assertNull(shiftIcon.getImageTintList());
    }

    @Test public void stockSurfaceWithSceneClearsKeyboardBackgroundAndRewrapsRootReplacement() {
        FrameLayout root = new FrameLayout(app);
        root.setTag(".keyboard-base-area.keyboard-outline");
        ColorDrawable origRootBg = new ColorDrawable(0xFF1C1D20);
        root.setBackground(origRootBg);

        FrameLayout kbdBg = new FrameLayout(app);
        kbdBg.setTag(".keyboard-background");
        ColorDrawable origKbdBg = new ColorDrawable(0xFF222326);
        kbdBg.setBackground(origKbdBg);
        root.addView(kbdBg);

        ImageView bgImg = new ImageView(app);
        bgImg.setTag(".keyboard-background");
        bgImg.setImageDrawable(new ColorDrawable(0xFF25262A));
        bgImg.setImageAlpha(255);
        kbdBg.addView(bgImg);

        FrameLayout header = new FrameLayout(app);
        header.setTag(".keyboard-header-area");
        ColorDrawable origHeaderBg = new ColorDrawable(0xFF1F2024);
        header.setBackground(origHeaderBg);
        kbdBg.addView(header);

        FrameLayout body = new FrameLayout(app);
        body.setTag(".keyboard-body-area");
        ColorDrawable origBodyBg = new ColorDrawable(0xFF1F2024);
        body.setBackground(origBodyBg);
        kbdBg.addView(body);

        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 640);

        RamblerLiveThemesSettings.Config stockWithKoi = new RamblerLiveThemesSettings.Config(
                true, "custom", "koi", "stock", 50, "hud_lock", true, "none",
                "teal", "pebble", 65, "plip", 70, "auto_60");
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, stockWithKoi));
        assertNotSame(origRootBg, root.getBackground());
        assertTrue(kbdBg.getBackground() instanceof RamblerLiveThemesRuntime.TransparentSurfaceDrawable);
        assertTrue(header.getBackground() instanceof RamblerLiveThemesRuntime.TransparentSurfaceDrawable);
        assertTrue(body.getBackground() instanceof RamblerLiveThemesRuntime.TransparentSurfaceDrawable);
        assertEquals(0, bgImg.getImageAlpha());

        // Simulate Rboard/Gboard overwriting root background and restoring opaque deck surfaces
        ColorDrawable replacedRootBg = new ColorDrawable(0xFF202124);
        root.setBackground(replacedRootBg);
        kbdBg.setBackground(new ColorDrawable(0xFF202124));
        bgImg.setImageAlpha(255);
        RamblerLiveThemesRuntime.refreshStylesForTesting();
        assertNotSame(replacedRootBg, root.getBackground());
        assertTrue(kbdBg.getBackground() instanceof RamblerLiveThemesRuntime.TransparentSurfaceDrawable);
        assertEquals(0, bgImg.getImageAlpha());

        // Disabling restores all original backgrounds and alpha
        RamblerLiveThemesSettings.resetDefaults(app);
        RamblerLiveThemesRuntime.attachToRootForTesting(root, RamblerLiveThemesSettings.readConfig(app));
        assertSame(replacedRootBg, root.getBackground());
        assertSame(origKbdBg, kbdBg.getBackground());
        assertSame(origHeaderBg, header.getBackground());
        assertSame(origBodyBg, body.getBackground());
        assertEquals(255, bgImg.getImageAlpha());
    }

    @Test public void borderlessSurfaceRemovesKeycapBordersKeepsActionAccentAndRestoresCleanly() {
        FrameLayout root = new FrameLayout(app);
        root.setTag(".keyboard-base-area.keyboard-outline");
        root.setBackground(new ColorDrawable(0xFF1A1B1E));

        FrameLayout body = new FrameLayout(app);
        body.setTag(".keyboard-body-area");
        root.addView(body);

        View regKey = new View(app);
        regKey.setTag(".keytop");
        ColorDrawable origRegBg = new ColorDrawable(Color.DKGRAY);
        regKey.setBackground(origRegBg);
        body.addView(regKey);

        View spaceKey = new View(app);
        spaceKey.setTag(".keytop.space_bar");
        ColorDrawable origSpaceBg = new ColorDrawable(Color.GRAY);
        spaceKey.setBackground(origSpaceBg);
        body.addView(spaceKey);

        FrameLayout actionKey = new FrameLayout(app);
        actionKey.setTag(".keytop.for-action-key");
        body.addView(actionKey);

        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 640);

        RamblerLiveThemesSettings.Config cfg = new RamblerLiveThemesSettings.Config(
                true, "custom", "koi", "borderless", 50, "water_ripple", true, "none",
                "teal", "pebble", 65, "plip", 70, "auto_60");
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, cfg));
        assertTrue(regKey.getBackground() instanceof RamblerLiveThemesRuntime.BorderlessKeyDrawable);
        assertTrue(spaceKey.getBackground() instanceof RamblerLiveThemesRuntime.BorderlessKeyDrawable);
        assertTrue(actionKey.getBackground() instanceof RamblerLiveThemesRuntime.BorderlessKeyDrawable);
        assertTrue(((RamblerLiveThemesRuntime.LiveKeyDrawable) actionKey.getBackground()).isAccentKey());
        assertTrue(((RamblerLiveThemesRuntime.LiveKeyDrawable) spaceKey.getBackground()).isSpacebarKey());

        // Verify regular borderless key draws 0 round-rects at rest; spacebar & action draw 1
        Bitmap bmp = Bitmap.createBitmap(200, 100, Bitmap.Config.ARGB_8888);
        int[] drawn = {0};
        Canvas spy = new Canvas(bmp) {
            @Override public void drawRoundRect(float l, float t, float r, float b, float rx, float ry, android.graphics.Paint p) {
                drawn[0]++;
            }
        };
        regKey.getBackground().setBounds(0, 0, 80, 60);
        regKey.getBackground().draw(spy);
        assertEquals(0, drawn[0]);

        spaceKey.getBackground().setBounds(0, 0, 180, 60);
        spaceKey.getBackground().draw(spy);
        assertEquals(1, drawn[0]);

        actionKey.getBackground().setBounds(0, 0, 90, 60);
        actionKey.getBackground().draw(spy);
        assertEquals(2, drawn[0]);
        bmp.recycle();

        RamblerLiveThemesSettings.resetDefaults(app);
        RamblerLiveThemesRuntime.attachToRootForTesting(root, RamblerLiveThemesSettings.readConfig(app));
        assertSame(origRegBg, regKey.getBackground());
        assertSame(origSpaceBg, spaceKey.getBackground());
        assertNull(actionKey.getBackground());
    }

    @Test public void themeAccentMatchesDayPinkAndNightDarkKeyboardThemesDynamically() {
        FrameLayout root = new FrameLayout(app);
        root.setTag(".keyboard-base-area.keyboard-outline");
        root.setBackground(new ColorDrawable(0xFFF7D2DC));

        FrameLayout actionHolder = new FrameLayout(app);
        actionHolder.setTag(".keytop.for-action-key");
        actionHolder.setBackground(new ColorDrawable(0xFFE46B92));
        root.addView(actionHolder);

        TextView label = new TextView(app);
        label.setTextColor(0xFF2B1B20);
        root.addView(label);

        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 640);

        RamblerLiveThemesSettings.Config themeCfg = new RamblerLiveThemesSettings.Config(
                true, "custom", "none", "stock", 50, "hud_lock", false, "none",
                "theme", "stock", 65, "stock", 70, "auto_60");
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, themeCfg));
        int dayAccent = RamblerLiveThemesRuntime.getSampledThemeAccentForTesting();
        assertFalse(RamblerLiveThemesRuntime.isSampledThemeDarkForTesting());
        assertTrue("Expected pink day accent, got #" + Integer.toHexString(dayAccent),
                Color.red(dayAccent) > Color.green(dayAccent) && Color.red(dayAccent) > Color.blue(dayAccent));

        RamblerLiveThemeRenderer renderer = RamblerLiveThemesRuntime.getRendererForTesting();
        long t0 = 50_000L;
        renderer.onTap(200f, 150f, 44, t0);
        Bitmap bmp = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888);
        List<Integer> arcColors = new ArrayList<>();
        Canvas spy = new Canvas(bmp) {
            @Override public void drawArc(RectF oval, float startAngle, float sweepAngle, boolean useCenter, android.graphics.Paint p) {
                arcColors.add(p.getColor() & 0x00FFFFFF);
            }
        };
        renderer.drawForeground(spy, 400, 300, t0 + 80L, themeCfg);
        assertFalse(arcColors.isEmpty());
        assertEquals(dayAccent & 0x00FFFFFF, arcColors.get(0).intValue());

        // Switch to Night monochrome dark theme and verify dynamic re-sampling
        root.setBackground(new ColorDrawable(0xFF1C1D20));
        actionHolder.setBackground(new ColorDrawable(0xFF2D2E33));
        label.setTextColor(0xFFEDEDED);
        RamblerLiveThemesRuntime.refreshStylesForTesting();
        int nightAccent = RamblerLiveThemesRuntime.getSampledThemeAccentForTesting();
        assertTrue(RamblerLiveThemesRuntime.isSampledThemeDarkForTesting());
        assertTrue("Expected neutral night accent, got #" + Integer.toHexString(nightAccent),
                Math.abs(Color.red(nightAccent) - Color.green(nightAccent)) < 20
                        && RamblerKeyboardThemeSampler.relativeLuminance(nightAccent) > 0.7);

        // Verify auto accent with scene=none also follows keyboard theme
        RamblerLiveThemesSettings.Config autoNoScene = new RamblerLiveThemesSettings.Config(
                true, "custom", "none", "stock", 50, "hud_lock", false, "none",
                "auto", "stock", 65, "stock", 70, "auto_60");
        assertTrue(autoNoScene.usesKeyboardThemeColor());
        assertEquals(nightAccent, renderer.resolveEffectiveAccent(autoNoScene));

        // Verify fixed preset keeps its iconic ripple color instead of keyboard theme
        RamblerLiveThemesSettings.Config koi = RamblerLiveThemesSettings.PRESETS.get(0) == null ? null
                : new RamblerLiveThemesSettings.Config(true, "koi_glass", "koi", "glass_dark", 50,
                        "water_ripple", true, "none", "teal", "pebble", 65, "plip", 70, "auto_60");
        assertFalse(koi.usesKeyboardThemeColor());
        assertEquals(RamblerLiveThemesSettings.resolveAccentArgb("teal", "koi"), renderer.resolveEffectiveAccent(koi));
        bmp.recycle();
    }

    @Test public void stretchCatDualArmsDeleteFrenzyComboSweatFallingPawsAndHoldRepeat() {
        assertTrue(RamblerLiveThemesSettings.applyPreset(app, "stretch_cat", true));
        RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(app);
        assertEquals("stretch_cat", cfg.presetId);
        assertEquals("none", cfg.scene);
        assertEquals("matte_3d_light", cfg.surface);
        assertEquals(96, cfg.keyOpacity);
        assertEquals("paw_fall", cfg.tapEffect);
        assertFalse(cfg.swipeTrail);
        assertEquals("stretch_cat", cfg.buddy);
        assertEquals("rose", cfg.accent);
        assertEquals("bubble_pop", cfg.soundPack);
        assertEquals("plip", cfg.hapticProfile);
        assertEquals("Stretch Cat", RamblerLiveThemesSettings.badgeLabel(app));

        int rose = RamblerLiveThemesSettings.resolveAccentArgb("rose", "none");
        assertTrue("Berry Rose accent needs >= 3.5 contrast with white",
                RamblerKeyboardThemeSampler.contrastRatio(Color.WHITE, rose) >= 3.5);

        for (int v = 0; v < RamblerLiveThemeSoundEngine.VOICES_PER_PACK; v++) {
            byte[] wav = RamblerLiveThemeSoundEngine.synthesizeWavBytes("bubble_pop", v);
            assertTrue("bubble_pop v" + v + " too short", wav != null && wav.length > 200);
            assertEquals("RIFF", new String(wav, 0, 4, StandardCharsets.US_ASCII));
            assertEquals("WAVE", new String(wav, 8, 4, StandardCharsets.US_ASCII));
        }

        Bitmap bmp = Bitmap.createBitmap(1080, 640, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        RamblerLiveThemeRenderer renderer = new RamblerLiveThemeRenderer();
        renderer.setDensity(2.75f);
        renderer.drawBackground(canvas, 1080, 640, 10_000L, cfg);

        // Two rapid taps on opposite sides activate BOTH arms simultaneously
        long t = 10_000L;
        renderer.onTap(120f, 360f, 29, t);
        renderer.onTap(920f, 380f, 44, t + 40L);
        assertEquals(2, renderer.getActiveStretchArmCountForTesting(t + 60L));

        // 5 rapid taps trigger blue sweat drops; 10 rapid taps trigger combo badge 10
        for (int i = 0; i < 8; i++) {
            renderer.onTap(200f + i * 60f, 350f, 29 + i, t + 80L + i * 40L);
        }
        long afterTen = t + 80L + 7 * 40L;
        assertTrue(renderer.isSweatActiveForTesting(afterTen + 50L));
        assertEquals(10, renderer.getComboBadgeValueForTesting());
        renderer.drawForeground(canvas, 1080, 640, afterTen + 60L, cfg);

        // Delete frenzy -> angry squint + combo badge 5 on 5th consecutive delete
        long dt = afterTen + 100L;
        for (int i = 0; i < 5; i++) {
            renderer.onTap(980f, 430f, 67, dt + i * 90L);
        }
        long afterDel = dt + 4 * 90L;
        assertTrue(renderer.isStretchCatAngryForTesting(afterDel + 100L));
        assertEquals(5, renderer.getComboBadgeValueForTesting());
        assertTrue(renderer.hasActiveTransientAnimations(afterDel + 100L, cfg));
        renderer.drawForeground(canvas, 1080, 640, afterDel + 100L, cfg);

        // Also renders cleanly on dark deck (koi + stretch_cat)
        RamblerLiveThemesSettings.Config darkCat = new RamblerLiveThemesSettings.Config(
                true, "custom", "koi", "glass_dark", 50, "paw_fall", false, "stretch_cat",
                "rose", "bubble_pop", 65, "plip", 70, "auto_60");
        renderer.drawBackground(canvas, 1080, 640, afterDel + 120L, darkCat);
        renderer.drawForeground(canvas, 1080, 640, afterDel + 120L, darkCat);

        // Runtime keeps Backspace touch coordinates while fingerDown is true and normalizes -10005 / Delete view
        FrameLayout root = new FrameLayout(app);
        root.setTag(".keyboard-base-area.keyboard-outline");
        FrameLayout delContainer = new FrameLayout(app);
        delContainer.setContentDescription("Delete");
        View delKey = new View(app);
        delKey.setTag(".keytop");
        delContainer.addView(delKey);
        root.addView(delContainer);
        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 640);
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, cfg));

        List<String> played = new ArrayList<>();
        RamblerLiveThemeSoundEngine.setPlaybackListenerForTesting((pack, voice, gain) -> played.add(pack + ":" + voice));
        RamblerLiveThemeSoundEngine.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_NORMAL);

        long downAt = android.os.SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(downAt, downAt, MotionEvent.ACTION_DOWN, 975f, 420f, 0);
        RamblerLiveThemesRuntime.onKeyboardTouchEvent(root, down);
        down.recycle();
        assertTrue(RamblerLiveThemesRuntime.onPressEffectSound(null, delKey, -10005));
        assertTrue(played.contains("bubble_pop:5"));
        assertTrue(RamblerLiveThemesRuntime.getRendererForTesting().isStretchCatAngryForTesting(android.os.SystemClock.uptimeMillis() + 10L));

        MotionEvent up = MotionEvent.obtain(downAt, downAt + 300L, MotionEvent.ACTION_UP, 975f, 420f, 0);
        RamblerLiveThemesRuntime.onKeyboardTouchEvent(root, up);
        up.recycle();
        bmp.recycle();
    }

    @Test public void everyTapExtendsCurvedArmsVideoPresetSurfacesAndTouchDedup() {
        for (String id : new String[]{"sage_cat", "blush_cat", "calico_cafe", "bongo_cat_desk", "amoled_chroma", "catppuccin_mocha", "quantum_void"}) {
            assertTrue("Failed preset: " + id, RamblerLiveThemesSettings.applyPreset(app, id, true));
            RamblerLiveThemesSettings.Config c = RamblerLiveThemesSettings.readConfig(app);
            assertTrue(c.drawsCustomDeck());
        }

        for (String acc : new String[]{"sage", "mauve", "crimson", "gold"}) {
            assertTrue("Contrast check failed for " + acc,
                    RamblerKeyboardThemeSampler.contrastRatio(Color.WHITE, RamblerLiveThemesSettings.resolveAccentArgb(acc, "none")) >= 2.5);
        }

        for (String pack : new String[]{"creamy_linear", "bubble_wrap", "ice_clink", "cat_meow"}) {
            for (int v = 0; v < RamblerLiveThemeSoundEngine.VOICES_PER_PACK; v++) {
                byte[] wav = RamblerLiveThemeSoundEngine.synthesizeWavBytes(pack, v);
                assertTrue(pack + " v" + v + " invalid", wav != null && wav.length > 200);
                assertEquals("RIFF", new String(wav, 0, 4, StandardCharsets.US_ASCII));
                assertEquals("WAVE", new String(wav, 8, 4, StandardCharsets.US_ASCII));
            }
        }

        FrameLayout root = new FrameLayout(app);
        root.setTag(".keyboard-base-area.keyboard-outline");
        FrameLayout body = new FrameLayout(app);
        body.setTag(".keyboard-body-area");
        root.addView(body);
        View regKey = new View(app);
        regKey.setTag(".keytop");
        ColorDrawable origRegBg = new ColorDrawable(Color.LTGRAY);
        regKey.setBackground(origRegBg);
        body.addView(regKey);
        FrameLayout delContainer = new FrameLayout(app);
        delContainer.setContentDescription("Delete");
        View delKey = new View(app);
        delKey.setTag(".keytop");
        delContainer.addView(delKey);
        body.addView(delContainer);
        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 640);

        // Soft White Pill surface on Sage Cat attaches, draws, and restores
        assertTrue(RamblerLiveThemesSettings.applyPreset(app, "sage_cat", true));
        RamblerLiveThemesSettings.Config sage = RamblerLiveThemesSettings.readConfig(app);
        assertTrue(sage.isPastelPillSurface());
        assertTrue(sage.isLightSceneOrDeck());
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, sage));
        assertTrue(regKey.getBackground() instanceof RamblerLiveThemesRuntime.PastelPillKeyDrawable);
        Bitmap bmp = Bitmap.createBitmap(1080, 640, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        regKey.getBackground().setBounds(0, 0, 90, 60);
        regKey.getBackground().draw(canvas);
        RamblerLiveThemesRuntime.getRendererForTesting().setSpacebarRect(new RectF(260f, 520f, 820f, 610f));
        RamblerLiveThemesRuntime.getRendererForTesting().drawBackground(canvas, 1080, 640, 20_000L, sage);
        RamblerLiveThemesRuntime.getRendererForTesting().drawForeground(canvas, 1080, 640, 20_000L, sage);

        // Touch-down WITHOUT calling onPressEffectSound immediately extends an arm and increments tap counter by 1
        RamblerLiveThemesRuntime.getRendererForTesting().clearTransientEffects();
        int beforeTaps = RamblerLiveThemesRuntime.getRendererForTesting().getTapCounterForTesting();
        long now = android.os.SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, 960f, 430f, 0);
        RamblerLiveThemesRuntime.onKeyboardTouchEvent(root, down);
        down.recycle();
        assertEquals(beforeTaps + 1, RamblerLiveThemesRuntime.getRendererForTesting().getTapCounterForTesting());
        assertTrue(RamblerLiveThemesRuntime.getRendererForTesting().getActiveStretchArmCountForTesting(now + 10L) >= 1);

        // Subsequent onPressEffectSound upgrades the same tap to Delete without double-counting
        List<String> played = new ArrayList<>();
        RamblerLiveThemeSoundEngine.setPlaybackListenerForTesting((pack, voice, gain) -> played.add(pack + ":" + voice));
        RamblerLiveThemeSoundEngine.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_NORMAL);
        assertTrue(RamblerLiveThemesRuntime.onPressEffectSound(null, delKey, -10005));
        assertEquals(beforeTaps + 1, RamblerLiveThemesRuntime.getRendererForTesting().getTapCounterForTesting());
        assertTrue(played.contains("bubble_pop:5"));
        assertTrue(RamblerLiveThemesRuntime.getRendererForTesting().isStretchCatAngryForTesting(now + 20L));
        MotionEvent up = MotionEvent.obtain(now, now + 120L, MotionEvent.ACTION_UP, 960f, 430f, 0);
        RamblerLiveThemesRuntime.onKeyboardTouchEvent(root, up);
        up.recycle();

        // AMOLED Neon Rim surface on amoled_chroma attaches, draws, and restores
        assertTrue(RamblerLiveThemesSettings.applyPreset(app, "amoled_chroma", true));
        RamblerLiveThemesSettings.Config chroma = RamblerLiveThemesSettings.readConfig(app);
        assertTrue(chroma.isAmoledRimSurface());
        assertTrue(RamblerLiveThemesRuntime.attachToRootForTesting(root, chroma));
        assertTrue(regKey.getBackground() instanceof RamblerLiveThemesRuntime.AmoledRimKeyDrawable);
        regKey.getBackground().setBounds(0, 0, 90, 60);
        regKey.getBackground().draw(canvas);
        RamblerLiveThemesRuntime.getRendererForTesting().drawBackground(canvas, 1080, 640, 20_500L, chroma);

        // Regression: 5 neutral touch-down + Delete upgrade pairs preserve Delete streak and show x5 badge
        RamblerLiveThemeRenderer r = RamblerLiveThemesRuntime.getRendererForTesting();
        r.clearTransientEffects();
        long st = 30_000L;
        for (int i = 0; i < 5; i++) {
            r.onTap(960f, 430f, 0, st + i * 100L);
            r.upgradeRecentTapKeyCode(67, st + i * 100L + 15L);
        }
        assertTrue(r.isStretchCatAngryForTesting(st + 450L));
        assertEquals(5, r.getComboBadgeValueForTesting());

        // Regression: neutral tap + Enter upgrade matches direct Enter spectrum boost
        RamblerLiveThemesSettings.Config specCfg = new RamblerLiveThemesSettings.Config(
                true, "custom", "spectrum", "glass_dark", 50, "water_ripple", false, "none",
                "cyan", "stock", 65, "stock", 70, "auto_60");
        r.clearTransientEffects();
        r.drawBackground(canvas, 1080, 640, st + 1000L, specCfg);
        r.onTap(540f, 520f, 66, st + 1020L);
        float directLevel = r.getMaxSpecLevelForTesting();
        float directPeak = r.getMaxSpecPeakForTesting();

        r.clearTransientEffects();
        r.drawBackground(canvas, 1080, 640, st + 1100L, specCfg);
        r.onTap(540f, 520f, 0, st + 1120L);
        r.upgradeRecentTapKeyCode(66, st + 1135L);
        assertEquals(directLevel, r.getMaxSpecLevelForTesting(), 0.001f);
        assertEquals(directPeak, r.getMaxSpecPeakForTesting(), 0.001f);
        assertEquals(1.0f, r.getMaxSpecLevelForTesting(), 0.001f);

        RamblerLiveThemesSettings.resetDefaults(app);
        RamblerLiveThemesRuntime.attachToRootForTesting(root, RamblerLiveThemesSettings.readConfig(app));
        assertSame(origRegBg, regKey.getBackground());
        bmp.recycle();
    }
}
