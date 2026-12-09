/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Looper;
import android.preference.Preference;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowToast;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.EnumSet;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.telegram.misc.ClearUrls;

/** The ClearURLs rules file rows on the Links page (#142): pick a file, see what it holds, go back. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class ClearUrlsFileRowTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private Context context;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.STRIP_LINK_TRACKING);
        ClearUrls.useBuiltIn(context);
        ShadowToast.reset();
    }

    @After public void tearDown() {
        PatchFamily.inBuildForTests = null;
        ClearUrls.useBuiltIn(context);
        ShadowToast.reset();
    }

    private static HushTelegramPreferenceFragment pageOf(ActivityController<Activity> controller) {
        HushTelegramPreferenceFragment fragment = new HushTelegramPreferenceFragment();
        controller.get().getFragmentManager().beginTransaction()
                .add(android.R.id.content, fragment)
                .commitNow();
        return fragment;
    }

    private static void settle() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        shadowOf(Looper.getMainLooper()).idle();
    }

    private Uri file(String name, String text) {
        Uri uri = Uri.parse("content://rules.test/document/" + name);
        shadowOf(context.getContentResolver()).registerInputStream(uri, new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
        return uri;
    }

    @Test public void aPickedFileIsUsedUntilTheBuiltInListIsChosenAgain() throws Exception {
        Uri notes = file("notes.txt", "shopping: milk");
        Uri rules = file("data.min.json", "{\"providers\":{\"example\":{\"urlPattern\":\"^https?:\\\\/\\\\/example\\\\.com\","
                + "\"rules\":[\"utm_[a-z]+\",\"(a+)+\"]}}}");
        String builtIn = "Using the built-in list. Tap to pick a ClearURLs rules file, like data.min.json, from this phone.";
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference row = page.findPreference(HushTelegramPreferenceFragment.CLEARURLS_FILE_ROW);
            Preference back = page.findPreference(HushTelegramPreferenceFragment.CLEARURLS_BUILT_IN_ROW);
            assertEquals("ClearURLs rules file", String.valueOf(row.getTitle()));
            assertEquals(builtIn, String.valueOf(row.getSummary()));
            assertFalse("it stores nothing itself", row.isPersistent());
            assertFalse("nothing to go back from", back.isEnabled());

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowActivity.IntentForResult picker = shadowOf(controller.get()).getNextStartedActivityForResult();
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, picker.intent.getAction());
            assertTrue(picker.intent.hasCategory(Intent.CATEGORY_OPENABLE));
            assertArrayEquals(new String[]{"application/json", "text/plain", "application/octet-stream"},
                    picker.intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES));
            assertEquals(HushTelegramPreferenceFragment.CLEARURLS_FILE_REQUEST, picker.requestCode);

            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_OK, new Intent().setData(notes));
            settle();
            settle();
            assertEquals("That file isn't a ClearURLs rules list.", ShadowToast.getTextOfLatestToast());
            assertEquals(builtIn, String.valueOf(row.getSummary()));

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            picker = shadowOf(controller.get()).getNextStartedActivityForResult();
            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_OK, new Intent().setData(rules));
            settle();
            settle();
            assertEquals("Rules file loaded. Sites: 1, patterns skipped: 1", ShadowToast.getTextOfLatestToast());
            assertEquals("Using your file. Sites: 1, patterns skipped: 1. Tap to pick another.", String.valueOf(row.getSummary()));
            assertTrue(back.isEnabled());

            assertTrue(back.getOnPreferenceClickListener().onPreferenceClick(back));
            assertEquals("Back to the built-in list.", ShadowToast.getTextOfLatestToast());
            assertEquals(builtIn, String.valueOf(row.getSummary()));
            assertFalse(back.isEnabled());
        }
    }

    @Test public void theSummaryCountsSitesAndSkippedPatterns() {
        assertEquals("Using the built-in list. Tap to pick a ClearURLs rules file, like data.min.json, from this phone.",
                HushTelegramPreferenceFragment.clearUrlsFileSummary(context));
        ClearUrls.pick(context, file("one.json", "{\"providers\":{\"a\":{\"urlPattern\":\"a\\\\.com\"},\"b\":{\"urlPattern\":\"b\\\\.com\"}}}"));
        assertEquals("Using your file. Sites: 2. Tap to pick another.", HushTelegramPreferenceFragment.clearUrlsFileSummary(context));
    }
}
