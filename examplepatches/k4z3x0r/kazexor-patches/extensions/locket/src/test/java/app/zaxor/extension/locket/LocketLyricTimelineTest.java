/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.net.Uri;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.SeekBar;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowMediaPlayer;
import org.robolectric.shadows.util.DataSource;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35})
public class LocketLyricTimelineTest {
    @Test public void sortsTimesAndUsesTheMostRecentLine() {
        LocketLyricTimeline timeline = LocketLyricTimeline.parse(
                "[00:03.5]Third\r\n[00:02:25][00:04.250]Second\r\n[00:01]First\r\n[00:05.000]\r\n[00:60]Invalid");
        assertEquals("", timeline.at(999));
        assertEquals("First", timeline.at(1000));
        assertEquals("First", timeline.at(2249));
        assertEquals("Second", timeline.at(2250));
        assertEquals("Third", timeline.at(3500));
        assertEquals("Second", timeline.at(4250));
        assertEquals("", timeline.at(5000));
    }

    @Test public void duplicateTimesUseLastLineAndOversizedInputIsRejected() {
        LocketLyricTimeline timeline = LocketLyricTimeline.parse("[ar:Artist]\n[00:01]First\n[00:01]Bình yên · مساء الخير");
        assertEquals("Bình yên · مساء الخير", timeline.at(1000));
        assertThrows(IllegalArgumentException.class, () -> LocketLyricTimeline.parse(new String(new char[8193])));
    }

    @Test public void playbackUpdatesLineAndDismissalReleasesPlayer() {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            LocketSettings.init(activity);
            LocketSettings.resetAllForTests();
            LocketSettings.markApplied(LocketPatchFeature.GALLERY_IMPORT.id);
            LocketSettings.setEnabled(LocketPatchFeature.GALLERY_IMPORT, true);
            Uri audio = Uri.parse("content://test.audio/one");
            ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource(activity, audio), new ShadowMediaPlayer.MediaInfo(10_000, 0));
            AtomicReference<ShadowMediaPlayer> track = new AtomicReference<>();
            AtomicReference<LocketStudioEffects.Caption> card = new AtomicReference<>();
            ShadowMediaPlayer.setCreateListener((player, shadow) -> track.set(shadow));
            try {
                AlertDialog dialog = LocketLyricCardDialog.show(activity, audio, null, card::set);
                Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500));
                View decor = dialog.getWindow().getDecorView();
                find(decor, EditText.class).setText("[00:01]Làn gió\n[00:04]Ngày mới");
                SeekBar seek = find(decor, SeekBar.class);
                assertTrue(seek.isEnabled());
                track.get().setCurrentPosition(1500);
                Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(400));
                assertEquals(1500, seek.getProgress());
                assertTrue(hasText(decor, "Làn gió"));
                track.get().setCurrentPosition(4200);
                Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(400));
                assertEquals(4200, seek.getProgress());
                assertTrue(hasText(decor, "Ngày mới"));
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                assertNotNull(card.get());
                assertEquals(ShadowMediaPlayer.State.END, track.get().getState());
                assertFalse(dialog.isShowing());
            } finally {
                ShadowMediaPlayer.setCreateListener(null);
                LocketSettings.resetAllForTests();
            }
        }
    }

    private static boolean hasText(View view, String expected) {
        if (view instanceof android.widget.TextView && expected.contentEquals(((android.widget.TextView) view).getText())) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) if (hasText(group.getChildAt(i), expected)) return true;
        }
        return false;
    }

    private static <T extends View> T find(View root, Class<T> type) {
        if (type.isInstance(root)) return type.cast(root);
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                T found = find(group.getChildAt(i), type);
                if (found != null) return found;
            }
        }
        return null;
    }
}
