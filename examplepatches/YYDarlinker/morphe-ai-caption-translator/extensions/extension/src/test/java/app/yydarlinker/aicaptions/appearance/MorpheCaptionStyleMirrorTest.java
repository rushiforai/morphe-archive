package app.yydarlinker.aicaptions.appearance;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class MorpheCaptionStyleMirrorTest {
    private static final String EXPLICIT_BASE = "1,-1,-1,-1,-1,-1,-1,-1,-1,-1";
    private final Context context = RuntimeEnvironment.getApplication();
    private final SharedPreferences preferences = context.getSharedPreferences("morphe_prefs", 0);

    @Before public void clear() { preferences.edit().clear().commit(); }

    @After public void reset() { MorpheCaptionStyleMirror.overrideCapabilityForTests(null); }

    @Test public void inactivePreviewReadsOnDemandWithoutSubscribing() {
        MorpheCaptionStyleMirror.overrideCapabilityForTests(true);
        var mirror = MorpheCaptionStyleMirror.get(context);
        var changes = new ArrayList<ResolvedCaptionAppearance>();
        mirror.observe(changes::add);
        preferences.edit().putString("morphe_caption_scale", "125").apply();
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(changes.isEmpty());
        assertEquals(125, mirror.snapshot().single().scale());
        changes.clear();
        preferences.edit().putString("morphe_caption_scale", "130").apply();
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(changes.isEmpty());
        assertEquals(130, mirror.snapshot().single().scale());
    }

    @Test public void capabilityIsIndependentOfPersistedPreferences() {
        MorpheCaptionStyleMirror.overrideCapabilityForTests(true);
        var snapshot = MorpheCaptionStyleMirror.get(context).snapshot();
        assertEquals(ResolvedCaptionAppearance.Row.BASE, snapshot.single().primary());
        assertEquals(100, snapshot.single().scale());
        assertTrue(snapshot.single().automaticWidth());
        MorpheCaptionStyleMirror.overrideCapabilityForTests(false);
        preferences.edit().putString("morphe_caption_scale", "135").commit();
        assertNull(MorpheCaptionStyleMirror.get(context).snapshot());
    }

    @Test public void editPublishesOneCompleteSnapshotWithStringAndLegacyInt() {
        MorpheCaptionStyleMirror.overrideCapabilityForTests(true);
        var mirror = MorpheCaptionStyleMirror.get(context);
        mirror.setActive(true);
        var changes = new ArrayList<ResolvedCaptionAppearance>();
        mirror.observe(changes::add);
        preferences.edit().putString("morphe_caption_scale", "200")
                .putInt("morphe_caption_position", 88)
                .putString("morphe_caption_width_native_percent", "71").apply();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, changes.size());
        var mode = changes.get(0).single();
        assertEquals(150, mode.scale());
        assertEquals(88, mode.position());
        assertEquals(71, mode.widthPercent());
        assertFalse(mode.automaticWidth());
        assertEquals("200", preferences.getString("morphe_caption_scale", ""));
    }

    @Test public void bilingualEmptySecondaryInheritsAndExplicitDefaultUsesBase() {
        var input = new java.util.HashMap<String, Object>(Map.of(
                "morphe_bilingual_caption_independent", true,
                "morphe_bilingual_caption_style_profile", "1,1024,2,6,4,4,3,3,2,5",
                "morphe_bilingual_caption_scale", "125",
                "morphe_bilingual_secondary_caption_scale", 25,
                "morphe_bilingual_caption_width_mode", "1",
                "morphe_bilingual_caption_width", "80",
                "morphe_bilingual_caption_gap", "40",
                "morphe_bilingual_primary_below", true));
        var snapshot = ResolvedCaptionAppearance.read(input);
        assertTrue(snapshot.primaryBelow());
        assertEquals(snapshot.bilingual().primary(), snapshot.bilingual().secondary());
        assertEquals(1024, snapshot.bilingual().primary().fontId());
        assertEquals(0x99FFFF00, snapshot.bilingual().primary().textColor());
        assertEquals(30f / 125, snapshot.bilingual().secondaryRatio(), .001f);
        assertEquals(64, snapshot.gapPx(2, 40));
        assertTrue(snapshot.bilingual().automaticWidth());
        input.put("morphe_bilingual_secondary_caption_style", EXPLICIT_BASE);
        snapshot = ResolvedCaptionAppearance.read(input);
        var secondary = snapshot.bilingual().secondary();
        assertEquals(0, secondary.fontId());
        assertEquals(0xFFFFFFFF, secondary.textColor());
        assertEquals(snapshot.bilingual().primary().windowColor(), secondary.windowColor());
        input.put("morphe_bilingual_caption_gap", "-1");
        assertEquals(11, ResolvedCaptionAppearance.read(input).gapPx(1, 40));
    }

    @Test public void systemScaleIsReadAndPublishedWithoutMorphePercentages() {
        MorpheCaptionStyleMirror.overrideCapabilityForTests(true);
        var mirror = MorpheCaptionStyleMirror.get(context);
        preferences.edit().putBoolean("morphe_use_android_caption_style", true)
                .putInt("morphe_caption_scale", 145).putInt("morphe_bilingual_caption_scale", 120).commit();
        mirror.setActive(true);
        assertEquals(1f, mirror.snapshot().systemFontScale(), 0f);
        var changes = new ArrayList<ResolvedCaptionAppearance>();
        mirror.observe(changes::add);
        android.provider.Settings.Secure.putFloat(context.getContentResolver(), "accessibility_captioning_font_scale", 1.4f);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, changes.size());
        assertEquals(1.4f, changes.get(0).systemFontScale(), 0f);
        assertEquals(100, changes.get(0).single().scale());
        assertEquals(100, changes.get(0).bilingual().scale());
    }

    @Test public void liveSwitchesOverrideStaleStartupFlags() {
        MorpheCaptionStyleMirror.overrideCapabilityForTests(true);
        var mirror = MorpheCaptionStyleMirror.get(context);
        var active = app.morphe.extension.youtube.patches.captions.CaptionsActive.class;
        try {
            org.robolectric.util.ReflectionHelpers.setStaticField(active, "morphe", false);
            assertFalse(mirror.snapshot().usesSystemStyle());
            preferences.edit().putBoolean("morphe_use_android_caption_style", true).apply();
            assertTrue(mirror.snapshot().usesSystemStyle());
            org.robolectric.util.ReflectionHelpers.setStaticField(active, "enabled", false);
            preferences.edit().remove("morphe_use_android_caption_style").apply();
            assertFalse(mirror.snapshot().usesSystemStyle());
            org.robolectric.util.ReflectionHelpers.setStaticField(active, "enabled", true);
            preferences.edit().putBoolean("morphe_captions_enabled", false).apply();
            assertNull(mirror.snapshot());
        } finally {
            org.robolectric.util.ReflectionHelpers.setStaticField(active, "morphe", true);
            org.robolectric.util.ReflectionHelpers.setStaticField(active, "enabled", true);
        }
    }

    @Test public void secondaryPreferencesPublishWithoutTouchingAppearance() {
        MorpheCaptionStyleMirror.overrideCapabilityForTests(true);
        var mirror = MorpheCaptionStyleMirror.get(context);
        mirror.setActive(true);
        assertEquals(new MorpheCaptionStyleMirror.SecondaryLanguage(true, "off"), mirror.secondaryLanguage());
        var originalAppearance = mirror.snapshot();
        var changes = new ArrayList<MorpheCaptionStyleMirror.SecondaryLanguage>();
        mirror.observeLanguage(() -> changes.add(mirror.secondaryLanguage()));
        for (boolean enabled : new boolean[] {true, false}) {
            for (String code : new String[] {"video", "default", "sr-Latn-RS", "off"}) {
                preferences.edit().putBoolean("morphe_dual_captions_enabled", enabled)
                        .putString("morphe_secondary_caption_language", code).apply();
                shadowOf(Looper.getMainLooper()).idle();
                assertEquals(new MorpheCaptionStyleMirror.SecondaryLanguage(enabled, code),
                        changes.get(changes.size() - 1));
                assertSame(originalAppearance, mirror.snapshot());
            }
        }
        assertEquals(8, changes.size());
    }

    @Test public void invalidProfileAndWidthMigrationAreDeterministic() {
        var base = ResolvedCaptionAppearance.Row.BASE;
        assertEquals(base, ResolvedCaptionAppearance.Row.decode(EXPLICIT_BASE));
        assertEquals(base, ResolvedCaptionAppearance.Row.decode("2,1,2,5,0,10,0,0,3,1"));
        assertEquals(base, ResolvedCaptionAppearance.Row.decode("1,1,2,5,0,10,0,0,3,x"));
        var row = ResolvedCaptionAppearance.Row.decode("1,4,2,6,9,3,3,7,9,6");
        assertEquals(0, row.fontId());
        assertEquals(0x99FFFF00, row.textColor());
        assertEquals(0x4D000000, row.lineColor());
        assertEquals(0xB300FFFF, row.windowColor());
        assertEquals(0xFF0000FF, row.edgeColor());
        assertEquals(68, ResolvedCaptionAppearance.read(Map.of(
                "morphe_caption_width_percent", "80")).single().widthPercent());
        assertEquals(68, ResolvedCaptionAppearance.read(Map.of(
                "morphe_caption_width_percent", "80", "morphe_caption_width", 70)).single().widthPercent());
        assertEquals(70, ResolvedCaptionAppearance.read(Map.of(
                "morphe_caption_width_percent", "55", "morphe_caption_width", 70)).single().widthPercent());
        var explicitDefault = ResolvedCaptionAppearance.read(Map.of(
                "morphe_caption_width_percent", "80", "morphe_caption_width_native_percent", 100)).single();
        assertEquals(100, explicitDefault.widthPercent());
        assertFalse(explicitDefault.automaticWidth());
        assertTrue(ResolvedCaptionAppearance.read(Map.of("morphe_caption_width_mode", "1",
                "morphe_caption_width_native_percent", "80")).single().automaticWidth());
        assertFalse(ResolvedCaptionAppearance.read(Map.of("morphe_caption_width_mode", "0"))
                .single().automaticWidth());
    }

    @Test public void bilingualGeometryAndPrimaryProfileDoNotDependOnIndependentRows() {
        var input = new java.util.HashMap<String, Object>(Map.of(
                "morphe_caption_scale", 90, "morphe_caption_position", 20,
                "morphe_bilingual_caption_scale", 130, "morphe_bilingual_caption_width", 72,
                "morphe_bilingual_caption_width_mode", 0, "morphe_bilingual_caption_position", 85,
                "morphe_bilingual_caption_style_profile", "1,2,2,8,-1,-1,-1,-1,2,0",
                "morphe_bilingual_secondary_caption_scale", 60,
                "morphe_bilingual_primary_below", true, "morphe_bilingual_caption_gap", 12));
        for (boolean independent : new boolean[] {false, true}) {
            input.put("morphe_bilingual_caption_independent", independent);
            var appearance = ResolvedCaptionAppearance.read(input);
            var mode = appearance.bilingual();
            assertEquals(130, mode.scale());
            assertEquals(72, mode.widthPercent());
            assertEquals(85, mode.position());
            assertEquals(2, mode.primary().fontId());
            assertEquals(independent ? 60 : -1, mode.secondaryScale());
            assertFalse(mode.automaticWidth());
            assertEquals(independent, appearance.primaryBelow());
            assertEquals(independent ? 12 : -1, appearance.gapDp());
        }
    }

    @Test public void miniplayerCapabilitiesAndActiveProcessTypeTakePrecedence() {
        var disabledSwitch = Map.of("morphe_captions_in_miniplayer", false);
        assertFalse(MorpheCaptionStyleMirror.permitsMiniplayer(false, Map.of(), ""));
        assertTrue(MorpheCaptionStyleMirror.permitsMiniplayer(true, Map.of(), ""));
        assertFalse(MorpheCaptionStyleMirror.permitsMiniplayer(true, disabledSwitch, "MODERN_1"));
        for (String type : new String[] {"DISABLED", "MINIMAL", "MINIMAL_BAR", "MINIMAL_BAR_2"}) {
            assertFalse(MorpheCaptionStyleMirror.permitsMiniplayer(true, Map.of(), type));
            var disabledType = Map.of("morphe_miniplayer_type", type);
            assertFalse(MorpheCaptionStyleMirror.permitsMiniplayer(true, disabledType, ""));
            assertTrue(MorpheCaptionStyleMirror.permitsMiniplayer(true, disabledType, "MODERN_1"));
        }
    }
}
