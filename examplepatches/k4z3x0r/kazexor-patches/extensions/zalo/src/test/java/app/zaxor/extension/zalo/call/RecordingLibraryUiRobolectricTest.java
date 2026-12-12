/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.os.Environment;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;

/**
 * End-to-end Robolectric verification for per-contact Call Recording History:
 * ledger persistence, legacy disk merging, strict contact isolation, and live UI filtering
 * across Incoming / Outgoing directions and Time-of-Day slots.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class RecordingLibraryUiRobolectricTest {

    private ActivityController<Activity> controller;
    private Activity activity;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    private File writeDummyRecording(String name) throws Exception {
        File dir = new File(activity.getExternalFilesDir(Environment.DIRECTORY_MUSIC), RecordingSaver.FOLDER);
        if (!dir.isDirectory()) {
            assertTrue(dir.mkdirs());
        }
        File file = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(new byte[64]);
        }
        return file;
    }

    @Test
    public void indexLedgerAndEnrichedScanIsolatePerContactRecordingsAndSupportLegacyFiles() throws Exception {
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.DECEMBER, 11, 9, 15, 0);
        long morningTs = cal.getTimeInMillis();
        cal.set(2026, Calendar.DECEMBER, 11, 22, 25, 0);
        long nightTs = cal.getTimeInMillis();

        File fIn = writeDummyRecording("Lan_Anh_in_20261211_091500.m4a");
        File fOut = writeDummyRecording("Lan_Anh_out_20261211_222500.m4a");
        // Legacy pre-index file on disk for same contact (not recorded in CallRecordingIndex)
        File fLegacy = writeDummyRecording("Lan_Anh_in_20261210_151000.m4a");
        // Recording belonging to a different contact must NEVER bleed into Lan Anh
        File fOther = writeDummyRecording("Minh_Tuan_out_20261211_140000.m4a");

        CallRecordingIndex.recordSaved(activity, "888001", "Lan Anh", fIn.getName(), null, fIn,
            false, false, false, morningTs, 65_000L, 64L);
        CallRecordingIndex.recordSaved(activity, "888001", "Lan Anh", fOut.getName(), null, fOut,
            true, false, false, nightTs, 120_000L, 64L);
        CallRecordingIndex.recordSaved(activity, "999002", "Minh Tuấn", fOther.getName(), null, fOther,
            true, false, false, morningTs, 45_000L, 64L);

        assertEquals(2, CallRecordingIndex.countForConversationCached(activity, "888001", "Lan Anh"));
        assertEquals(1, CallRecordingIndex.countForConversationCached(activity, "999002", "Minh Tuấn"));

        List<RecordingLibrary.Item> forLanAnh =
            RecordingLibrary.scanEnrichedRecordings(activity, "888001", "Lan Anh");
        assertEquals("Should merge 2 indexed + 1 legacy disk file for Lan Anh", 3, forLanAnh.size());
        for (RecordingLibrary.Item it : forLanAnh) {
            assertFalse("Other contact recording must not leak", it.displayName.contains("Minh_Tuan"));
        }

        // Removing an entry updates cached count immediately
        CallRecordingIndex.removeMatching(activity, null, fOut, fOut.getName());
        assertEquals(1, CallRecordingIndex.countForConversationCached(activity, "888001", "Lan Anh"));
    }

    @Test
    public void perContactDialogRendersDirectionAndTimeSlotChipsAndFiltersLive() throws Exception {
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.DECEMBER, 11, 8, 20, 0);
        long morningTs = cal.getTimeInMillis();
        cal.set(2026, Calendar.DECEMBER, 11, 22, 40, 0);
        long nightTs = cal.getTimeInMillis();

        File fMorningIn = writeDummyRecording("Thu_Ha_in_20261211_082000.m4a");
        File fNightOut = writeDummyRecording("Thu_Ha_out_20261211_224000.m4a");
        CallRecordingIndex.recordSaved(activity, "555001", "Thu Hà", fMorningIn.getName(), null, fMorningIn,
            false, false, false, morningTs, 80_000L, 64L);
        CallRecordingIndex.recordSaved(activity, "555001", "Thu Hà", fNightOut.getName(), null, fNightOut,
            true, false, false, nightTs, 95_000L, 64L);

        RecordingLibrary.showForConversation(activity, "555001", "Thu Hà");
        // Wait briefly for IO executor scan then drain main looper
        Thread.sleep(250);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull("Per-contact Call Recordings dialog should be shown", dialog);
        assertTrue(dialog.isShowing());

        View root = dialog.findViewById(android.R.id.content);
        List<TextView> allTextViews = new ArrayList<>();
        collectTextViews(root, allTextViews);

        boolean foundTitle = false;
        TextView incomingChip = null;
        TextView nightChip = null;
        for (TextView tv : allTextViews) {
            String s = tv.getText() == null ? "" : tv.getText().toString();
            if (s.contains("Thu Hà")) foundTitle = true;
            if (s.contains("↙") && s.contains("(1)")) incomingChip = tv;
            if (s.contains("22–05")) nightChip = tv;
        }
        assertTrue("Dialog header should show contact display name", foundTitle);
        assertNotNull("Incoming direction chip with count (1) must be present", incomingChip);
        assertNotNull("Night time-slot chip (22–05) must be present", nightChip);

        // Tap Incoming filter -> should keep morning incoming and exclude night outgoing
        incomingChip.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertTrue("Morning incoming recording must stay visible under Incoming filter",
            containsText(root, fMorningIn.getName()));
        assertFalse("Night outgoing recording must be hidden under Incoming filter",
            containsText(root, fNightOut.getName()));

        // Also tap Night time-slot while Incoming is selected -> 0 matches cleanly rendered
        nightChip.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertFalse(containsText(root, fMorningIn.getName()));

        dialog.dismiss();
    }

    @Test
    public void recordingNotesAndTagsPersistAndFilterLiveInUi() throws Exception {
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.DECEMBER, 11, 10, 30, 0);
        long ts = cal.getTimeInMillis();

        File fTagged = writeDummyRecording("Khach_VIP_in_20261211_103000.m4a");
        File fPlain = writeDummyRecording("Khach_VIP_out_20261211_110000.m4a");
        CallRecordingIndex.recordSaved(activity, "666001", "Khách VIP", fTagged.getName(), null, fTagged,
            false, false, false, ts, 90_000L, 64L);
        CallRecordingIndex.recordSaved(activity, "666001", "Khách VIP", fPlain.getName(), null, fPlain,
            true, false, false, ts + 1800_000L, 60_000L, 64L);

        CallRecordingIndex.updateMetadata(activity, null, fTagged, fTagged.getName(), "666001", "Khách VIP",
            false, false, false, ts, 90_000L, 64L,
            CallRecordingIndex.TAG_IMPORTANT, "Báo giá gói Enterprise 2027");
        Thread.sleep(200);
        CallRecordingIndex.invalidateCache();

        List<RecordingLibrary.Item> items = RecordingLibrary.scanEnrichedRecordings(activity, "666001", "Khách VIP");
        assertEquals(2, items.size());
        boolean foundMemo = false;
        for (RecordingLibrary.Item it : items) {
            if (it.displayName.equals(fTagged.getName())) {
                assertEquals(CallRecordingIndex.TAG_IMPORTANT, it.tag);
                assertEquals("Báo giá gói Enterprise 2027", it.note);
                foundMemo = true;
            }
        }
        assertTrue("Updated note & tag must survive cache invalidation and reload from disk", foundMemo);

        RecordingLibrary.showForConversation(activity, "666001", "Khách VIP");
        Thread.sleep(250);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull(dialog);
        View root = dialog.findViewById(android.R.id.content);
        assertTrue("Card should render persisted memo note", containsText(root, "Báo giá gói Enterprise 2027"));

        // Tap '★ Important' / '★ Quan trọng' tag filter chip -> hides untagged recording
        List<TextView> allTvs = new ArrayList<>();
        collectTextViews(root, allTvs);
        TextView importantChip = null;
        for (TextView tv : allTvs) {
            String s = tv.getText() == null ? "" : tv.getText().toString();
            if (s.startsWith("★")) {
                importantChip = tv;
                break;
            }
        }
        assertNotNull("Important tag filter chip must exist", importantChip);
        importantChip.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertTrue(containsText(root, fTagged.getName()));
        assertFalse("Untagged call must be hidden when Important tag chip is active",
            containsText(root, fPlain.getName()));

        dialog.dismiss();
    }

    @Test
    public void chatTimelineRendersMockupBubblesChronologicallyWithWaveformViewAndShare() throws Exception {
        Calendar now = Calendar.getInstance();
        now.set(Calendar.HOUR_OF_DAY, 13);
        now.set(Calendar.MINUTE, 18);
        now.set(Calendar.SECOND, 0);
        long earlierTodayTs = now.getTimeInMillis();
        long laterTodayTs = earlierTodayTs + 600_000L; // 13:28

        File fIn = writeDummyRecording("Bui_Mai_in_20261212_131800.m4a");
        File fOut = writeDummyRecording("Bui_Mai_out_20261212_132800.m4a");
        CallRecordingIndex.recordSaved(activity, "777888", "Bùi Mai", fIn.getName(), null, fIn,
            false, false, false, earlierTodayTs, 8_000L, 64L);
        CallRecordingIndex.recordSaved(activity, "777888", "Bùi Mai", fOut.getName(), null, fOut,
            true, false, false, laterTodayTs, 75_000L, 64L);

        RecordingLibrary.showForConversation(activity, "777888", "Bùi Mai");
        Thread.sleep(250);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull("Floating per-contact chat timeline dialog must be shown", dialog);
        assertTrue(dialog.isShowing());

        View root = dialog.findViewById(android.R.id.content);

        // Filter panel starts collapsed for uncluttered mockup presentation and toggles cleanly
        View filterPanel = root.findViewWithTag("zaxor-rec-filter-panel");
        View filterToggle = root.findViewWithTag("zaxor-rec-filter-toggle");
        assertNotNull(filterPanel);
        assertNotNull(filterToggle);
        assertEquals("Filter drawer must start collapsed so chat canvas stays clean",
            View.GONE, filterPanel.getVisibility());
        filterToggle.performClick();
        assertEquals("Tapping Filter toggle must expand drawer", View.VISIBLE, filterPanel.getVisibility());
        filterToggle.performClick();
        assertEquals("Tapping Filter toggle again must collapse drawer", View.GONE, filterPanel.getVisibility());

        // Verify centered Today date pill + chronological oldest-to-newest bubble ordering + subtle hint
        View itemsView = root.findViewWithTag("zaxor-rec-items");
        assertTrue(itemsView instanceof LinearLayout);
        LinearLayout itemsBox = (LinearLayout) itemsView;
        assertEquals("Expect 1 Today date pill + 2 chronological bubbles + 1 hint line", 4, itemsBox.getChildCount());

        View datePill = itemsBox.getChildAt(0).findViewWithTag("zaxor-rec-date-pill");
        assertTrue(datePill instanceof TextView);
        String pillText = ((TextView) datePill).getText().toString();
        assertTrue("Date pill should show Today/Hôm nay, got: " + pillText,
            "Hôm nay".equals(pillText) || "Today".equals(pillText));

        // First bubble (older, 13:18) = Incoming with avatar + natural duration + waveform + Play + side Share orb
        View firstRow = itemsBox.getChildAt(1);
        assertEquals("zaxor-rec-bubble-in", firstRow.getTag());
        assertNotNull("Incoming bubble must display contact silhouette avatar",
            firstRow.findViewWithTag("zaxor-rec-avatar"));
        View firstSub = firstRow.findViewWithTag("zaxor-rec-subtitle");
        assertTrue(firstSub instanceof TextView);
        String firstSubText = ((TextView) firstSub).getText().toString();
        assertTrue("Subtitle must render natural duration + clock, got: " + firstSubText,
            (firstSubText.contains("0 phút 08 giây") || firstSubText.contains("0m 08s"))
                && firstSubText.contains("13:18"));
        View firstWave = firstRow.findViewWithTag("zaxor-rec-waveform");
        assertTrue(firstWave instanceof CallWaveformView);
        assertEquals(CallWaveformView.DEFAULT_BAR_COUNT, ((CallWaveformView) firstWave).getBarCount());
        assertNotNull(firstRow.findViewWithTag("zaxor-rec-play"));
        View firstShare = firstRow.findViewWithTag("zaxor-rec-share");
        assertNotNull(firstShare);
        assertEquals("Floating Share orb must stay immediately visible beside bubble",
            View.VISIBLE, firstShare.getVisibility());

        // Contextual action tray stays hidden at rest for pure mockup aesthetics, expands cleanly on bubble tap
        View firstTray = firstRow.findViewWithTag("zaxor-rec-tray");
        View firstCard = firstRow.findViewWithTag("zaxor-rec-bubble-card");
        assertNotNull(firstTray);
        assertNotNull(firstCard);
        assertEquals("Contextual tray must be hidden at rest", View.GONE, firstTray.getVisibility());
        assertNotNull(firstTray.findViewWithTag("zaxor-rec-view"));
        firstCard.performClick();
        assertEquals("Tapping bubble must reveal contextual tray", View.VISIBLE, firstTray.getVisibility());

        // Second bubble (newer, 13:28) = Outgoing right-aligned without left avatar; tapping switches active tray
        View secondRow = itemsBox.getChildAt(2);
        assertEquals("zaxor-rec-bubble-out", secondRow.getTag());
        assertEquals(null, secondRow.findViewWithTag("zaxor-rec-avatar"));
        View secondTray = secondRow.findViewWithTag("zaxor-rec-tray");
        View secondCard = secondRow.findViewWithTag("zaxor-rec-bubble-card");
        assertNotNull(secondTray);
        assertNotNull(secondCard);
        assertEquals(View.GONE, secondTray.getVisibility());
        secondCard.performClick();
        assertEquals("Tapping second bubble opens its tray", View.VISIBLE, secondTray.getVisibility());
        assertEquals("Tapping second bubble collapses first bubble's tray", View.GONE, firstTray.getVisibility());

        // Interactive waveform touch scrub updates progress cleanly in [0, 1]
        CallWaveformView wf = (CallWaveformView) firstWave;
        wf.layout(0, 0, 200, 40);
        final float[] lastScrub = { -1f };
        wf.setOnScrubListener(new CallWaveformView.OnScrubListener() {
            @Override public void onScrubChanged(float progress, boolean fromUser) { lastScrub[0] = progress; }
            @Override public void onScrubFinished(float progress) { lastScrub[0] = progress; }
        });
        MotionEvent down = MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 100f, 20f, 0);
        MotionEvent up = MotionEvent.obtain(0, 10, MotionEvent.ACTION_UP, 150f, 20f, 0);
        assertTrue(wf.onTouchEvent(down));
        assertTrue(wf.onTouchEvent(up));
        down.recycle();
        up.recycle();
        assertTrue("Scrubbing right of center should advance progress > 0.5", lastScrub[0] > 0.5f && lastScrub[0] <= 1.0f);

        dialog.dismiss();
    }

    @Test
    public void conversationMenuRegistryExtractsDirectTitleCleanly() {
        Object row = new Object() {
            @SuppressWarnings("unused")
            final String displayName = "Hải Yến";
        };
        assertEquals("Hải Yến", ConversationMenuRegistry.extractConversationTitle(row, "12345"));
    }

    private static void collectTextViews(View v, List<TextView> out) {
        if (v == null) return;
        if (v instanceof TextView) out.add((TextView) v);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTextViews(vg.getChildAt(i), out);
            }
        }
    }

    private static boolean containsText(View root, String needle) {
        List<TextView> tvs = new ArrayList<>();
        collectTextViews(root, tvs);
        for (TextView tv : tvs) {
            if (tv.getText() != null && tv.getText().toString().contains(needle)) return true;
        }
        return false;
    }
}
