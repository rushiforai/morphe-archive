/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;
import app.hushpinterest.extension.shared.settings.preference.LogBufferManager;

/**
 * The one list the settings screen and the diagnostic report read to say what Pause turns off
 * and what it can't reach. It has to cover every switch, every patch and every status flag, or
 * one of them goes unmentioned.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PatchFamilyTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After
    public void restore() {
        PatchFamily.inBuildForTests = null;
        PatchFamily.staysWhilePausedForTests = null;
        PatchFamily.capabilitiesForTests = null;
        PauseForTests.resume();
        for (BooleanSetting setting : PausedHooksTest.settingsSwitches()) setting.resetToDefault();
        HookStatus.clear();
    }

    /**
     * A switch is a family's, or the settings entry's own (the release check), and never both: a
     * switch in neither list goes unmentioned by the screen and the tests that hold Pause to it.
     */
    @Test
    public void everySwitchBelongsToExactlyOneFamily() {
        Map<BooleanSetting, String> owners = new HashMap<>();
        for (PatchFamily family : PatchFamily.values()) {
            for (BooleanSetting setting : family.switches) {
                String earlier = owners.put(setting, family.name());
                assertNull(setting.key + " belongs to " + earlier + " and to " + family, earlier);
            }
        }
        for (BooleanSetting setting : PatchFamily.ENTRY_SWITCHES) {
            String earlier = owners.put(setting, "the settings entry");
            assertNull(setting.key + " belongs to " + earlier + " and to the settings entry", earlier);
        }
        assertEquals(new HashSet<>(PausedHooksTest.settingsSwitches()), owners.keySet());
        assertTrue("the release check is the settings entry's own",
                PatchFamily.ENTRY_SWITCHES.contains(Settings.CHECK_FOR_RELEASES));
    }

    @Test
    public void everyStatusFlagBelongsToExactlyOneFamily() {
        Set<String> flags = new TreeSet<>();
        for (Method method : SettingsStatus.class.getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if (Modifier.isPublic(modifiers) && Modifier.isStatic(modifiers)
                    && method.getReturnType() == boolean.class && method.getParameterCount() == 0) {
                flags.add(method.getName());
            }
        }
        Set<String> named = new TreeSet<>();
        for (PatchFamily family : PatchFamily.values()) {
            assertTrue("two families share " + family.statusMethod, named.add(family.statusMethod));
            for (PatchFamily.Capability capability : family.expectedCapabilities()) {
                assertEquals("a target belongs to the wrong family", family, capability.family);
                assertTrue("two targets share " + capability.statusMethod, named.add(capability.statusMethod));
            }
        }
        assertEquals(flags, named);
    }

    @Test
    public void capabilityListsAreImmutableBuildFactsIndependentOfSavedSwitchesAndPause() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.FEED_ADS);
        Set<PatchFamily.Capability> expectedAds = EnumSet.of(PatchFamily.Capability.FEED_ADS,
                PatchFamily.Capability.AD_VIEWS, PatchFamily.Capability.GOOGLE_ADS, PatchFamily.Capability.META_ADS,
                PatchFamily.Capability.INTERSTITIAL_ADS);
        Set<PatchFamily.Capability> installedAds = EnumSet.of(PatchFamily.Capability.FEED_ADS);
        assertEquals(expectedAds, PatchFamily.HIDE_ADS.expectedCapabilities());
        assertEquals(installedAds, PatchFamily.HIDE_ADS.installedCapabilities());
        assertEquals(EnumSet.of(PatchFamily.Capability.FEED_AI_PINS, PatchFamily.Capability.AI_LABEL,
                PatchFamily.Capability.AI_LABEL_FIRST, PatchFamily.Capability.BLUR_AI_PINS),
                PatchFamily.HIDE_AI_PINS.expectedCapabilities());
        assertTrue(PatchFamily.HIDE_AI_PINS.installedCapabilities().isEmpty());
        assertTrue("Filter feed blurs muted and blocked pins on cell hooks of its own",
                PatchFamily.FILTER_FEED.expectedCapabilities().contains(PatchFamily.Capability.BLUR_FILTERED_PINS));
        assertThrows(UnsupportedOperationException.class, () -> PatchFamily.HIDE_ADS.expectedCapabilities().clear());
        assertThrows(UnsupportedOperationException.class, () -> PatchFamily.HIDE_ADS.installedCapabilities().clear());

        Settings.HIDE_ADS.save(false);
        Settings.HIDE_AI_PINS.save(false);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(installedAds, PatchFamily.HIDE_ADS.installedCapabilities());
        assertTrue(PatchFamily.HIDE_AI_PINS.installedCapabilities().isEmpty());
        assertEquals("capabilities must never become saved settings", 0, SettingsStatus.class.getDeclaredFields().length);
    }

    /** The names are Morphe Manager's, so a report and the patch list say the same thing. */
    @Test
    public void everyPatchButTheSettingsEntryIsAFamily() throws Exception {
        JSONArray patches = new JSONObject(new String(Files.readAllBytes(patchesList().toPath()),
                StandardCharsets.UTF_8)).getJSONArray("patches");
        Set<String> listed = new TreeSet<>();
        for (int i = 0; i < patches.length(); i++) listed.add(patches.getJSONObject(i).getString("name"));
        assertTrue("the settings entry left the patch list", listed.remove("HushPinterest settings"));

        Set<String> families = new TreeSet<>();
        for (PatchFamily family : PatchFamily.values()) families.add(family.patchName);
        assertEquals(listed, families);
    }

    @Test
    public void aPatchWithNoSwitchSaysWhatOfItStaysIn() {
        for (PatchFamily family : PatchFamily.values()) {
            if (family.switches.isEmpty()) {
                assertNotNull(family.patchName + " has no switch, so Pause can't reach it", family.staysWhilePaused);
            }
        }
    }

    /** Firebase's manifest flags stay set even when its runtime upload switch answers off. */
    @Test
    public void firebaseManifestDeactivationIsDisclosedWithAnalyticsOnOffAndPaused() {
        Set<PatchFamily> build = EnumSet.of(PatchFamily.DISABLE_ANALYTICS);
        String permanent = "Firebase and Google Analytics collection is turned off";
        String summary = permanent + " (" + L10n.isolate("Disable analytics")
                + "). It was set when you patched, so Pause can't turn it off. To rule it out, patch again "
                + "and leave out that patch.";
        assertEquals(permanent, PatchFamily.DISABLE_ANALYTICS.staysWhilePaused);
        assertTrue(PatchFamily.DISABLE_ANALYTICS.switches.contains(Settings.DISABLE_ANALYTICS));
        assertEquals(summary, PatchFamily.staysWhilePausedSummary(build));
        // Every other family but the four patch-time-only ones, which have edits of their own.
        Set<PatchFamily> everyOther = EnumSet.allOf(PatchFamily.class);
        everyOther.remove(PatchFamily.REMOVE_AD_TRACKING_PERMISSIONS);
        everyOther.remove(PatchFamily.SPOOF_SIGNATURE);
        everyOther.remove(PatchFamily.GMS_CORE_SUPPORT);
        everyOther.remove(PatchFamily.CHANGE_PACKAGE_NAME);
        assertEquals(summary, PatchFamily.staysWhilePausedSummary(everyOther));
        Set<PatchFamily> withoutAnalytics = EnumSet.copyOf(everyOther);
        withoutAnalytics.remove(PatchFamily.DISABLE_ANALYTICS);
        assertNull(PatchFamily.staysWhilePausedSummary(withoutAnalytics));

        Settings.DISABLE_ANALYTICS.save(true);
        assertEquals("Disable analytics: on (hushpinterest_disable_analytics=on); stays in while paused: "
                + permanent, PatchFamily.reportLines(build, false).get(0));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(Settings.DISABLE_ANALYTICS.get());
        assertTrue(Settings.DISABLE_ANALYTICS.savedValue());
        assertEquals("Disable analytics: disabled while paused (saved hushpinterest_disable_analytics=on); "
                + "stays in while paused: " + permanent, PatchFamily.reportLines(build, true).get(0));
        assertEquals(summary, PatchFamily.staysWhilePausedSummary(build));

        PauseForTests.resume();
        Settings.DISABLE_ANALYTICS.save(false);
        assertEquals("Disable analytics: disabled by its switch (hushpinterest_disable_analytics=off); "
                + "stays in while paused: " + permanent, PatchFamily.reportLines(build, false).get(0));
        assertEquals(summary, PatchFamily.staysWhilePausedSummary(build));
    }

    /**
     * The removed ad permissions are a manifest edit with no switch: the stays row and the report
     * name it alone and beside Analytics, whatever Pause and the other switches say.
     */
    @Test
    public void removedAdTrackingPermissionsAreDisclosedWithNoSwitch() {
        PatchFamily family = PatchFamily.REMOVE_AD_TRACKING_PERMISSIONS;
        String permanent = "Pinterest's access to the ad ID and Android's ad services is removed";
        assertEquals("Remove ad tracking permissions", family.patchName);
        assertEquals("removeAdTrackingPermissions", family.statusMethod);
        assertEquals(permanent, family.staysWhilePaused);
        assertTrue("no switch can turn it off", family.switches.isEmpty());
        assertTrue("it has no separately recorded targets", family.expectedCapabilities().isEmpty());
        assertTrue("the Privacy page draws it", PatchFamily.PRIVACY_PAGE.contains(family));

        Set<PatchFamily> build = EnumSet.of(family);
        String alone = permanent + " (" + L10n.isolate("Remove ad tracking permissions")
                + "). It was set when you patched, so Pause can't turn it off. To rule it out, patch again "
                + "and leave out that patch.";
        assertEquals(alone, PatchFamily.staysWhilePausedSummary(build));
        String both = "Firebase and Google Analytics collection is turned off (" + L10n.isolate("Disable analytics")
                + ") and " + permanent + " (" + L10n.isolate("Remove ad tracking permissions")
                + "). They were set when you patched, so Pause can't turn them off. To rule one out, patch "
                + "again and leave out the patch in parentheses after it.";
        assertEquals(both, PatchFamily.staysWhilePausedSummary(EnumSet.of(PatchFamily.DISABLE_ANALYTICS, family)));
        assertEquals(both, PatchFamily.staysWhilePausedSummary(EnumSet.complementOf(
                EnumSet.of(PatchFamily.SPOOF_SIGNATURE, PatchFamily.GMS_CORE_SUPPORT, PatchFamily.CHANGE_PACKAGE_NAME))));

        String line = "Remove ad tracking permissions: no switch, stays in while paused: " + permanent;
        assertEquals(Collections.singletonList(line), PatchFamily.reportLines(build, false).subList(0, 1));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(line, PatchFamily.reportLines(build, true).get(0));
        assertEquals(line, PatchFamily.reportLines(EnumSet.allOf(PatchFamily.class), true).stream()
                .filter(text -> text.startsWith("Remove ad tracking permissions:")).findFirst().orElse(null));
        assertFalse(PatchFamily.reportLines(EnumSet.allOf(PatchFamily.class), true).stream()
                .anyMatch(text -> text.startsWith("Remove ad tracking permissions coverage")));
    }

    /**
     * The signature spoofing metadata is a manifest edit with no switch too: the stays row and the
     * report name it alone and beside the other two, whatever Pause says.
     */
    @Test
    public void spoofedSignatureMetadataIsDisclosedWithNoSwitch() {
        PatchFamily family = PatchFamily.SPOOF_SIGNATURE;
        String permanent = "Pinterest's original signature is added to the app";
        assertEquals("Spoof signature for Google sign-in", family.patchName);
        assertEquals("spoofSignature", family.statusMethod);
        assertEquals(permanent, family.staysWhilePaused);
        assertTrue("no switch can turn it off", family.switches.isEmpty());
        assertTrue("it has no separately recorded targets", family.expectedCapabilities().isEmpty());
        assertTrue("the Privacy page draws it", PatchFamily.PRIVACY_PAGE.contains(family));

        Set<PatchFamily> build = EnumSet.of(family);
        assertEquals(permanent + " (" + L10n.isolate("Spoof signature for Google sign-in")
                + "). It was set when you patched, so Pause can't turn it off. To rule it out, patch again "
                + "and leave out that patch.", PatchFamily.staysWhilePausedSummary(build));
        String all = L10n.join(Arrays.asList(
                "Firebase and Google Analytics collection is turned off (" + L10n.isolate("Disable analytics") + ")",
                "Pinterest's access to the ad ID and Android's ad services is removed ("
                        + L10n.isolate("Remove ad tracking permissions") + ")",
                permanent + " (" + L10n.isolate("Spoof signature for Google sign-in") + ")",
                "Google sign-in and push notifications go through microG-RE (" + L10n.isolate("GmsCore support") + ")",
                "This copy has its own package name, so it installs beside Pinterest (" + L10n.isolate("Change package name") + ")"))
                + ". They were set when you patched, so Pause can't turn them off. To rule one out, patch "
                + "again and leave out the patch in parentheses after it.";
        assertEquals(all, PatchFamily.staysWhilePausedSummary(EnumSet.allOf(PatchFamily.class)));

        String line = "Spoof signature for Google sign-in: no switch, stays in while paused: " + permanent;
        assertEquals(Collections.singletonList(line), PatchFamily.reportLines(build, false).subList(0, 1));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(line, PatchFamily.reportLines(build, true).get(0));
        assertFalse(PatchFamily.reportLines(EnumSet.allOf(PatchFamily.class), true).stream()
                .anyMatch(text -> text.startsWith("Spoof signature for Google sign-in coverage")));
    }

    /** The GmsCore reroute is set when patching too: no switch, named in the stays row and the report. */
    @Test
    public void gmsCoreRerouteIsDisclosedWithNoSwitch() {
        PatchFamily family = PatchFamily.GMS_CORE_SUPPORT;
        String permanent = "Google sign-in and push notifications go through microG-RE";
        assertEquals("GmsCore support", family.patchName);
        assertEquals("gmsCoreSupport", family.statusMethod);
        assertEquals(permanent, family.staysWhilePaused);
        assertTrue("no switch can turn it off", family.switches.isEmpty());
        assertEquals("the failure message is its one recorded target",
                Collections.singleton(PatchFamily.Capability.SIGN_IN_FAILURE), new java.util.HashSet<>(family.expectedCapabilities()));
        assertTrue("the Privacy page draws it", PatchFamily.PRIVACY_PAGE.contains(family));

        Set<PatchFamily> build = EnumSet.of(family);
        assertEquals(permanent + " (" + L10n.isolate("GmsCore support")
                + "). It was set when you patched, so Pause can't turn it off. To rule it out, patch again "
                + "and leave out that patch.", PatchFamily.staysWhilePausedSummary(build));
        String line = "GmsCore support: no switch, stays in while paused: " + permanent;
        assertEquals(Collections.singletonList(line), PatchFamily.reportLines(build, false).subList(0, 1));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(line, PatchFamily.reportLines(build, true).get(0));
    }

    /** Synthetic exceptions keep singular and plural disclosure wording covered. */
    @Test
    public void theStaysRowNamesWhatPauseCantReach() {
        assertNull("ads and AI filtering have no permanent patch-time behavior",
                PatchFamily.staysWhilePausedSummary(EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.HIDE_AI_PINS)));

        // Each item names the patch Morphe Manager lists it under, so the reader knows which one
        // to leave out.
        PatchFamily.staysWhilePausedForTests = Collections.singletonMap(PatchFamily.HIDE_ADS,
                "the sponsored message cache cleared when you patched");
        assertEquals("The sponsored message cache cleared when you patched (" + L10n.isolate("Hide ads")
                        + "). It was set when you patched, so Pause can't turn it off. To rule it out, patch again "
                        + "and leave out that patch.",
                PatchFamily.staysWhilePausedSummary(EnumSet.of(PatchFamily.HIDE_ADS)));

        Map<PatchFamily, String> two = new LinkedHashMap<>();
        two.put(PatchFamily.HIDE_ADS, "the sponsored message cache cleared when you patched");
        two.put(PatchFamily.HIDE_AI_PINS, "the label filter set when you patched");
        PatchFamily.staysWhilePausedForTests = two;
        assertEquals("The sponsored message cache cleared when you patched (" + L10n.isolate("Hide ads")
                        + ") and the label filter set when you patched ("
                        + L10n.isolate("Hide AI-labeled pins")
                        + "). They were set when you patched, so Pause can't turn them off. To rule one out, patch "
                        + "again and leave out the patch in parentheses after it.",
                PatchFamily.staysWhilePausedSummary(EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.HIDE_AI_PINS)));

        String everything = PatchFamily.staysWhilePausedSummary(EnumSet.allOf(PatchFamily.class));
        assertTrue(everything, everything.contains("Firebase and Google Analytics collection is turned off ("
                + L10n.isolate("Disable analytics") + ")"));
        assertTrue(everything, everything.contains("Pinterest's access to the ad ID and Android's ad services is removed ("
                + L10n.isolate("Remove ad tracking permissions") + ")"));
        assertTrue(everything, everything.contains("Pinterest's original signature is added to the app ("
                + L10n.isolate("Spoof signature for Google sign-in") + ")"));
        for (Map.Entry<PatchFamily, String> entry : two.entrySet()) {
            assertTrue(entry.getKey().patchName + " is missing from: " + everything,
                    everything.toLowerCase().contains(entry.getValue().toLowerCase()));
            assertTrue(entry.getKey().patchName + " isn't named in: " + everything,
                    everything.contains("(" + L10n.isolate(entry.getKey().patchName) + ")"));
        }
    }

    @Test
    public void theReportSaysWhatASwitchRunsAndWhatStaysIn() {
        Set<PatchFamily> build = EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.HIDE_AI_PINS);
        PatchFamily.inBuildForTests = build;
        Settings.HIDE_AI_PINS.save(false);

        List<String> running = PatchFamily.reportLines(build, false);
        assertEquals(Arrays.asList(
                "Hide ads: on (hushpinterest_hide_ads=on)",
                "Hide AI-labeled pins: disabled by its switch (hushpinterest_hide_ai_pins=off, "
                        + "hushpinterest_hide_ai_self_described=off, hushpinterest_early_ai_label=off, hushpinterest_blur_ai_pins=off)"),
                running.subList(0, 2));
        assertEquals(Arrays.asList(
                "Hide ads coverage: promoted pins in lists, ad-only views, Google ad SDK start, Meta ad SDK, full-screen ads when opening a pin",
                "Hide AI-labeled pins coverage: AI-labeled pins in lists, AI label, AI label with the pin, blurred AI pins"),
                coverageLines(running));
        assertTrue(PatchFamily.reportLines(EnumSet.of(PatchFamily.HIDE_ADS), false)
                .stream().anyMatch(line -> line.startsWith("not in this build: Hide AI-labeled pins")));

        // A simulated permanent ads change remains disclosed alongside its runtime switch.
        PatchFamily.staysWhilePausedForTests = Collections.singletonMap(PatchFamily.HIDE_ADS,
                "the sponsored panel override set when you patched");
        assertEquals("Hide ads: on (hushpinterest_hide_ads=on); stays in while paused: "
                        + "the sponsored panel override set when you patched",
                PatchFamily.reportLines(build, false).get(0));

        List<String> paused = PatchFamily.reportLines(build, true);
        assertEquals("Hide ads: disabled while paused (saved hushpinterest_hide_ads=on); stays in while paused: "
                + "the sponsored panel override set when you patched", paused.get(0));
        assertEquals("Hide AI-labeled pins: disabled while paused (saved hushpinterest_hide_ai_pins=off, "
                + "hushpinterest_hide_ai_self_described=off, hushpinterest_early_ai_label=off, hushpinterest_blur_ai_pins=off)", paused.get(1));
        assertEquals("Pause must keep patch-time coverage facts", coverageLines(running), coverageLines(paused));
    }

    /** Filter feed is on while its list holds anything, and the report says how many words, never which. */
    @Test
    public void theReportCountsMutedWordsWithoutNamingThem() {
        Set<PatchFamily> build = EnumSet.of(PatchFamily.FILTER_FEED);
        PatchFamily.inBuildForTests = build;
        try {
            assertEquals("Filter feed: disabled by its switch (hushpinterest_hide_video_pins=off, hushpinterest_hide_saved_pins=off, "
                    + "hushpinterest_hide_saved_pins_elsewhere=off, hushpinterest_hide_seen_pins=off, hushpinterest_hide_seen_pins_search=off, "
                    + "hushpinterest_hide_home_suggestions=off, "
                    + "hushpinterest_hide_refine_search=off, hushpinterest_hide_blocked_people=off, hushpinterest_boards_open_on_saves=off, hushpinterest_blur_muted_pins=off, "
                    + "hushpinterest_blur_blocked_pins=off, hushpinterest_muted_words=0)", PatchFamily.reportLines(build, false).get(0));
            Settings.MUTED_WORDS.save("cake\nwedding dress");
            String line = PatchFamily.reportLines(build, false).get(0);
            assertEquals("Filter feed: on (hushpinterest_hide_video_pins=off, hushpinterest_hide_saved_pins=off, "
                    + "hushpinterest_hide_saved_pins_elsewhere=off, hushpinterest_hide_seen_pins=off, hushpinterest_hide_seen_pins_search=off, "
                    + "hushpinterest_hide_home_suggestions=off, "
                    + "hushpinterest_hide_refine_search=off, hushpinterest_hide_blocked_people=off, hushpinterest_boards_open_on_saves=off, hushpinterest_blur_muted_pins=off, "
                    + "hushpinterest_blur_blocked_pins=off, hushpinterest_muted_words=2)", line);
            assertFalse(line, line.contains("cake") || line.contains("wedding"));
            assertEquals("Filter feed: disabled while paused (saved hushpinterest_hide_video_pins=off, hushpinterest_hide_saved_pins=off, "
                    + "hushpinterest_hide_saved_pins_elsewhere=off, hushpinterest_hide_seen_pins=off, hushpinterest_hide_seen_pins_search=off, "
                    + "hushpinterest_hide_home_suggestions=off, "
                    + "hushpinterest_hide_refine_search=off, hushpinterest_hide_blocked_people=off, hushpinterest_boards_open_on_saves=off, hushpinterest_blur_muted_pins=off, "
                    + "hushpinterest_blur_blocked_pins=off, hushpinterest_muted_words=2)", PatchFamily.reportLines(build, true).get(0));
        } finally {
            Settings.MUTED_WORDS.resetToDefault();
        }
    }

    @Test
    public void partialCoverageNamesEveryMissingTargetInTheReportWhileOffAndPaused() {
        Set<PatchFamily> build = EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.HIDE_AI_PINS);
        PatchFamily.inBuildForTests = build;
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.FEED_ADS);
        List<String> running = PatchFamily.reportLines(build, false);
        assertTrue(running.toString(), running.contains("Hide ads coverage: promoted pins in lists; missing: ad-only views, Google ad SDK start, Meta ad SDK, full-screen ads when opening a pin"));
        assertTrue(running.toString(), running.contains("Hide AI-labeled pins coverage: none; missing: AI-labeled pins in lists, AI label, AI label with the pin, blurred AI pins"));
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_AI_PINS.save(false);
        List<String> disabled = PatchFamily.reportLines(build, false);
        assertEquals(coverageLines(running), coverageLines(disabled));
        assertEquals(coverageLines(running), coverageLines(PatchFamily.reportLines(build, true)));

        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        List<String> none = PatchFamily.reportLines(build, false);
        assertTrue(none.toString(), none.contains("Hide ads coverage: none; missing: promoted pins in lists, ad-only views, Google ad SDK start, Meta ad SDK, full-screen ads when opening a pin"));
        assertTrue(none.toString(), none.contains("Hide AI-labeled pins coverage: none; missing: AI-labeled pins in lists, AI label, AI label with the pin, blurred AI pins"));
    }

    /**
     * The copy's own package is set when patching too: no switch, nothing recorded per hook, named in
     * the stays row and the report, and drawn on About rather than a feature page.
     */
    @Test
    public void ownPackageIsDisclosedWithNoSwitch() {
        PatchFamily family = PatchFamily.CHANGE_PACKAGE_NAME;
        String permanent = "This copy has its own package name, so it installs beside Pinterest";
        assertEquals("Change package name", family.patchName);
        assertEquals("changePackageName", family.statusMethod);
        assertEquals(permanent, family.staysWhilePaused);
        assertTrue("no switch can turn it off", family.switches.isEmpty());
        assertTrue("it applies whole or fails the patch", family.expectedCapabilities().isEmpty());
        assertFalse("no feature page draws it", PatchFamily.PRIVACY_PAGE.contains(family) || PatchFamily.FEED_PAGE.contains(family)
                || PatchFamily.ACTIONS_PAGE.contains(family) || PatchFamily.INTERFACE_PAGE.contains(family));

        Set<PatchFamily> build = EnumSet.of(family);
        assertEquals(permanent + " (" + L10n.isolate("Change package name")
                + "). It was set when you patched, so Pause can't turn it off. To rule it out, patch again "
                + "and leave out that patch.", PatchFamily.staysWhilePausedSummary(build));
        String line = "Change package name: no switch, stays in while paused: " + permanent;
        assertEquals(Collections.singletonList(line), PatchFamily.reportLines(build, false).subList(0, 1));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(line, PatchFamily.reportLines(build, true).get(0));
    }

    /**
     * A paused export marks the Hook status lines of the families a switch runs, and only those.
     * registerDiagnostics() exempts a family with no switch, today Remove ad tracking permissions,
     * Spoof signature for Google sign-in, GmsCore support and Change package name: a pause changes nothing for any of
     * them, so their lines stay unmarked.
     */
    @Test
    public void aPausedExportMarksEveryFamilyASwitchRuns() {
        HookStatus.clear();
        PatchFamily.registerDiagnostics();
        for (PatchFamily family : PatchFamily.values()) HookStatus.invoked(family.patchName);

        List<String> lines = HookStatus.report(" (paused)");
        Set<PatchFamily> unswitched = EnumSet.noneOf(PatchFamily.class);
        for (PatchFamily family : PatchFamily.values()) {
            if (family.switches.isEmpty()) unswitched.add(family);
            String mark = family.switches.isEmpty() ? "" : " (paused)";
            assertTrue(String.join("\n", lines),
                    lines.contains(family.patchName + ": invoked 1, 0 found, 0 missing" + mark));
        }
        assertEquals(EnumSet.of(PatchFamily.REMOVE_AD_TRACKING_PERMISSIONS, PatchFamily.SPOOF_SIGNATURE,
                PatchFamily.GMS_CORE_SUPPORT, PatchFamily.CHANGE_PACKAGE_NAME), unswitched);
    }

    /** The section goes through the redactor like every other one, and has to come out whole. */
    @Test
    public void theExportCarriesTheSectionWhole() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        LogBufferManager.registerReportSection(PatchFamily.REPORT);
        // A paused process always makes a report, so nothing else has to go wrong first.
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);

        String report = LogBufferManager.buildExportText();
        assertTrue(report, report.contains("\n[PATCHES]\n"));
        assertTrue(report, report.contains("what was set when patching stays in"));
        for (String line : PatchFamily.reportLines(EnumSet.allOf(PatchFamily.class), true)) {
            assertTrue("the export changed or lost \"" + line + "\":\n" + report, report.contains("\n" + line + "\n"));
        }
    }

    private static List<String> coverageLines(List<String> lines) {
        return lines.stream().filter(line -> line.contains(" coverage: ")).collect(Collectors.toList());
    }

    /** patches-list.json at the repository root, found from wherever Gradle runs the test. */
    private static File patchesList() {
        for (File dir = new File("").getAbsoluteFile(); dir != null; dir = dir.getParentFile()) {
            File candidate = new File(dir, "patches-list.json");
            if (candidate.isFile()) return candidate;
        }
        throw new AssertionError("no patches-list.json above " + new File("").getAbsolutePath());
    }
}
