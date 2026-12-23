/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.os.SystemClock;
import android.preference.Preference;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

import app.morphe.extension.hushthreads.download.SaveSettings;
import app.morphe.extension.hushthreads.download.SavedVideos;
import app.morphe.extension.hushthreads.download.SavedVideosTest;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.settings.PauseForTests;

/** The list Saved posts opens, over videos and text files saved the way Android 9 saves them. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "en-w390dp-h844dp-xhdpi")
@SuppressWarnings("deprecation")
public class SavedPostsGalleryTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private ActivityController<Activity> controller;

    @Before public void setUp() {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PauseForTests.resume();
        SaveSettings.FILENAME_TEMPLATE.save("{video_id}");
    }

    @After public void tearDown() {
        if (controller != null) controller.close();
        PatchFamily.inBuildForTests = null;
        SaveSettings.FILENAME_TEMPLATE.resetToDefault();
        PauseForTests.resume();
    }

    /** Every row said only TH_VID and a date, so finding a post meant opening them one by one. */
    @Test public void aRowSaysWhoPostedAndHowThePostStarts() throws Exception {
        save("1", "Author\n@someone\n\nPost\nA day at\nthe  beach\n\nReplies\n- @other: nice\n");
        save("2", "Author\n@someone\n");
        save("3", "Post\nNo author was kept\n");
        save("4", "Replies\n- @other: nice\n");
        save("5", null);
        save("6", "Saved likes\nPost: 7\n\nPost\n| Replies\nquoted\n");

        Map<String, List<String>> rows = rows(6);
        assertEquals(Arrays.asList("@someone", "A day at the beach"), rows.get("1.mp4"));
        assertEquals(Arrays.asList("@someone", "2.mp4"), rows.get("2.mp4"));
        assertEquals(Arrays.asList("No author was kept", "3.mp4"), rows.get("3.mp4"));
        assertEquals(Collections.singletonList("4.mp4"), rows.get("4.mp4"));
        assertEquals(Collections.singletonList("5.mp4"), rows.get("5.mp4"));
        assertEquals(Arrays.asList("Replies quoted", "6.mp4"), rows.get("6.mp4"));
    }

    /** A text file can be edited into anything. A row takes the start of it and never cuts a character in half. */
    @Test public void aHugeCaptionIsCutBetweenCharacters() throws Exception {
        String smile = new String(Character.toChars(0x1F600));
        StringBuilder caption = new StringBuilder("x");
        for (int i = 0; i < 5000; i++) caption.append(smile);
        save("1", "Author\n@someone\n\nPost\n" + caption + "\n");

        String words = rows(1).get("1.mp4").get(1);
        assertTrue("kept " + words.length(), words.length() <= 300 && words.length() > 100);
        assertTrue("cut inside a character", caption.toString().startsWith(words)
                && Character.isLowSurrogate(words.charAt(words.length() - 1)));
    }

    private static void save(String id, String words) throws Exception {
        SavedVideosTest.saveForTests(RuntimeEnvironment.getApplication(), id, words);
    }

    /** What each row reads once its text is in, by its file's name. */
    private Map<String, List<String>> rows(int count) throws Exception {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        HushThreadsPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
        Preference open = page.findPreference("hushthreads_saved_posts");
        assertTrue(open.getOnPreferenceClickListener().onPreferenceClick(open));
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        ListView list = list(dialog.getWindow().getDecorView());
        settle(() -> list.getAdapter().getCount() == count);

        List<View> views = new ArrayList<>();
        for (int i = 0; i < count; i++) views.add(list.getAdapter().getView(i, null, list));
        // A row with nothing to add looks the same before and after its text is read, so wait for the reader.
        ThreadPoolExecutor worker = ReflectionHelpers.getField(list.getAdapter(), "worker");
        settle(() -> worker.getCompletedTaskCount() == worker.getTaskCount());

        Map<String, List<String>> rows = new HashMap<>();
        for (int i = 0; i < count; i++) {
            rows.put(((SavedVideos.Entry) list.getAdapter().getItem(i)).name,
                    shown(views.get(i), new ArrayList<>()));
        }
        return rows;
    }

    private interface Check { boolean done(); }

    private static void settle(Check check) throws InterruptedException {
        long deadline = System.nanoTime() + 20_000_000_000L;
        while (true) {
            ShadowLooper.idleMainLooper();
            if (check.done()) break;
            assertTrue("the list never settled", System.nanoTime() < deadline);
            Thread.sleep(10);
        }
        ShadowLooper.idleMainLooper();
    }

    private static ListView list(View view) {
        if (view instanceof ListView && ((ListView) view).getAdapter() instanceof SavedPostsGallery) return (ListView) view;
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                ListView found = list(((ViewGroup) view).getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static List<String> shown(View view, List<String> words) {
        if (view.getVisibility() != View.VISIBLE) return words;
        if (view instanceof TextView) words.add(((TextView) view).getText().toString());
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) shown(((ViewGroup) view).getChildAt(i), words);
        }
        return words;
    }
}
