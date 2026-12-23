/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 539b646 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Modified for HushGram (Instagram), 2026.
 */
package app.morphe.extension.hushthreads.download;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Looper;
import android.text.StaticLayout;
import android.text.TextPaint;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowToast;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.L10n;
import app.morphe.extension.shared.L10nTablesForTests;
import app.morphe.extension.shared.SettingsContextRule;

/**
 * What a save says, drawn under en-XA: every word the catalog draws is bracketed there, so plain
 * English in a toast or the notification is text that never went through it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "en-rXA")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SaveTextL10nTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void clear() {
        notifications().cancelAll();
    }

    @Test
    public void everyResultAndTheProgressLineComeFromTheCatalog() {
        List<String> said = new ArrayList<>();
        for (Downloader.Status status : Downloader.Status.values()) {
            for (boolean lower : new boolean[] { false, true }) {
                said.add(MediaSave.message(context, status, null, lower));
                said.add(MediaSave.message(context, status, "Movies/Threads", lower));
            }
        }
        said.add(SaveControl.progressText(5_000_000, 50_000_000));
        said.add(SaveControl.progressText(5_000_000, -1));
        for (String text : said) {
            assertTrue("not from the catalog: " + text, text.startsWith("[") && text.endsWith("]"));
        }
        // The folder is a value, and a value is never drawn accented.
        assertTrue(MediaSave.message(context, Downloader.Status.OK, "Movies/Threads", false).contains("Movies/Threads"));
        assertTrue(MediaSave.message(context, Downloader.Status.OK, "Movies/Threads", true).contains("Movies/Threads"));
    }

    @Test
    public void theNotificationAndItsChannelComeFromTheCatalog() {
        SaveControl.Save save = SaveControl.begin(context, true);
        try {
            Notification shown = null;
            for (Notification notification : Shadows.shadowOf(notifications()).getAllNotifications()) {
                if (SaveControl.CHANNEL.equals(notification.getChannelId())) shown = notification;
            }
            assertNotNull("no save notification", shown);
            String title = String.valueOf(shown.extras.getCharSequence(Notification.EXTRA_TITLE));
            assertTrue(title, title.startsWith("[") && title.endsWith("]"));
            // Cancel comes from the catalog too, so it's in the title's language.
            String cancel = String.valueOf(shown.actions[0].title);
            assertTrue(cancel, cancel.startsWith("[") && cancel.endsWith("]"));

            NotificationChannel channel = notifications().getNotificationChannel(SaveControl.CHANNEL);
            assertTrue(String.valueOf(channel.getName()), String.valueOf(channel.getName()).startsWith("["));
            assertTrue(channel.getDescription(), channel.getDescription().startsWith("["));
        } finally {
            save.end();
        }
    }

    /** The numbers are written the phone's way, in whatever language the sentence comes out in. */
    @Test
    @Config(qualifiers = "de")
    public void progressNumbersAreWrittenThePhonesWay() {
        long mib = 1024L * 1024L;
        String german = L10nTablesForTests.of("de").get("%1$s of %2$s");
        assertEquals(String.format(german, "4,2 MB", "100 MB"), SaveControl.progressText((long) (4.2 * mib), 100 * mib));
    }

    /** A Polish phone has no Polish table: an English sentence, Polish numbers. */
    @Test
    @Config(qualifiers = "pl-rPL")
    public void aPhoneWithNoTableReadsEnglishWithItsOwnNumbers() {
        long mib = 1024L * 1024L;
        assertEquals("4,2 MB of 100 MB", SaveControl.progressText((long) (4.2 * mib), 100 * mib));
        assertEquals("12 MB so far", SaveControl.progressText(12 * mib, -1));
    }

    /** A save's result reaches a Spanish phone in Spanish, with Threads named in it. */
    @Test
    @Config(qualifiers = "es")
    public void aResultIsSaidInThePhonesLanguage() {
        String lower = L10nTablesForTests.of("es").get("Saved to %1$s in lower quality than on Threads");
        assertNotNull(lower);
        assertTrue(lower, lower.contains("Threads"));
        // The folder goes in isolated, so a right-to-left sentence can't reorder it.
        assertEquals(String.format(lower, L10n.isolate("Movies/Threads")),
                MediaSave.message(context, Downloader.Status.OK, "Movies/Threads", true));
        assertEquals(L10nTablesForTests.of("es").get("Saved to the gallery"),
                MediaSave.message(context, Downloader.Status.OK, null, false));
    }

    /** English and every language the catalog carries, as the phone names them. */
    private static final String[] LANGUAGES = { "en", "ar", "de", "es", "fr", "in", "it", "ja", "ko", "pt-rBR", "ru",
            "tr", "vi", "zh-rCN", "zh-rTW" };

    /**
     * Android 12 and later cut a text toast after two lines, so each toast a save shows there fits
     * two lines of a narrow phone in every language the catalog carries. The Storage permission
     * message is left out: it only shows on Android 9, which draws the whole toast.
     */
    @Test
    public void everyToastFitsTwoLinesInEveryLanguage() {
        List<String> tooLong = new ArrayList<>();
        for (String language : LANGUAGES) {
            RuntimeEnvironment.setQualifiers(language);
            List<String> toasts = new ArrayList<>();
            for (Downloader.Status status : Downloader.Status.values()) {
                if (status == Downloader.Status.NO_PERMISSION) continue;
                for (boolean lower : new boolean[] { false, true }) {
                    toasts.add(MediaSave.message(context, status, null, lower));
                    toasts.add(MediaSave.message(context, status, "Pictures/Threads", lower));
                }
            }
            toasts.add(new MediaSave.BatchResult(31, 1, 0, 0, false).message(context));
            toasts.add(new MediaSave.BatchResult(1, 0, 31, 0, true).message(context));
            // Two digits in every count, the widest a 32 page carousel can give.
            toasts.add(new MediaSave.BatchResult(10, 10, 12, 0, false).message(context));
            toasts.add(new MediaSave.BatchResult(10, 10, 12, 0, true).message(context));
            toasts.add(new MediaSave.BatchResult(30, 1, 1, 30, false).message(context));
            toasts.add(new MediaSave.BatchResult(1, 1, 30, 0, false, false, true).message(context));
            toasts.add(L10n.t(context, "Saving... You can cancel in HushThreads settings."));
            toasts.add(L10n.f(context, "Not saved: a carousel can have at most %1$d pages", 32));
            toasts.add(L10n.quantity(context, 1, "A save stopped. Reopen the post and save again.",
                    "%1$d saves stopped. Reopen the post and save again."));
            toasts.add(L10n.quantity(context, 12, "A save stopped. Reopen the post and save again.",
                    "%1$d saves stopped. Reopen the post and save again."));
            for (String text : toasts) {
                // Feedback shows each line of a message as its own toast.
                for (String toast : text.split("\n")) {
                    if (toastLines(toast) > 2) tooLong.add(language + ": " + toast);
                }
            }
        }
        assertTrue("past two lines: " + tooLong, tooLong.isEmpty());
    }

    /** With four toasts still up, the counts of a carousel's result were replaced by the line under them. */
    @Test
    @Config(sdk = 34)
    public void aResultOfTwoLinesShowsBothAfterQuickSaves() {
        Context context = RuntimeEnvironment.getApplication();
        ShadowToast.reset();
        for (int i = 0; i < 4; i++) Feedback.show(context, "Saved", false);
        Feedback.show(context, "Saved 7. Failed 0. Skipped 3.\n2 saved in lower quality than on Threads.", true);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMinutes(10));
        assertEquals(6, ShadowToast.shownToastCount());
        assertTrue(ShadowToast.showedToast("Saved 7. Failed 0. Skipped 3."));
        assertEquals("2 saved in lower quality than on Threads.", ShadowToast.getTextOfLatestToast());
    }

    /** Removing a kept font file says so in a toast that fits the same two lines, in every language. */
    @Test
    public void everyFontRemovalToastFitsTwoLinesInEveryLanguage() {
        List<String> tooLong = new ArrayList<>();
        for (String language : LANGUAGES) {
            RuntimeEnvironment.setQualifiers(language);
            for (String toast : new String[] {
                    L10n.t(context, "Font file removed. Restart Threads to see the change."),
                    L10n.t(context, "Font file removed."),
                    L10n.t(context, "Couldn't remove the font file. Try again.") }) {
                if (toastLines(toast) > 2) tooLong.add(language + ": " + toast);
            }
        }
        assertTrue("past two lines: " + tooLong, tooLong.isEmpty());
    }

    /** Copying a username or bio from a full size profile picture fits the same two lines, in every language. */
    @Test
    public void everyProfileCopyToastFitsTwoLinesInEveryLanguage() {
        List<String> tooLong = new ArrayList<>();
        for (String language : LANGUAGES) {
            RuntimeEnvironment.setQualifiers(language);
            for (String toast : new String[] { L10n.t(context, "Username copied"), L10n.t(context, "Bio copied") }) {
                if (toastLines(toast) > 2) tooLong.add(language + ": " + toast);
            }
        }
        assertTrue("past two lines: " + tooLong, tooLong.isEmpty());
    }

    /**
     * The lines a toast takes on an S22 (384 dp wide, font scale 1), which cut both
     * "This network's proxy asks for a p" and "Downloads in HushThreads setti" there: 34 letters
     * and 31 with the ellipsis, and each 15.1 text sizes wide.
     */
    private static int toastLines(String toast) {
        TextPaint paint = new TextPaint();
        paint.setTextSize(200);
        return StaticLayout.Builder.obtain(toast, 0, toast.length(), paint, Math.round(200 * 15.1f)).build()
                .getLineCount();
    }

    /** A channel named in one language is renamed in the next, keeping what the person set. */
    @Test
    @Config(qualifiers = "de")
    public void aChannelNamedInAnotherLanguageIsRenamed() {
        NotificationChannel old = new NotificationChannel(SaveControl.CHANNEL, "HushThreads saves",
                NotificationManager.IMPORTANCE_LOW);
        notifications().createNotificationChannel(old);

        SaveControl.begin(context, false).end();
        NotificationChannel renamed = notifications().getNotificationChannel(SaveControl.CHANNEL);
        assertEquals(L10nTablesForTests.of("de").get("HushThreads saves"), String.valueOf(renamed.getName()));
        assertEquals(NotificationManager.IMPORTANCE_LOW, renamed.getImportance());
    }

    private NotificationManager notifications() {
        return context.getSystemService(NotificationManager.class);
    }
}
