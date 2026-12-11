/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 */

package app.morphe.extension.youtube.patches.overlaybutton;

import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.ALWAYS_REPEAT;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.COPY_VIDEO_URL;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.GHOST_PLAY;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.LOOP_SEGMENT;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.MUTE_VOLUME;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.SPEED_DIALOG;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class OverlayButtonOrderTest {
    private static final List<OverlayButton> BUILD = List.of(SPEED_DIALOG, COPY_VIDEO_URL, LOOP_SEGMENT,
            MUTE_VOLUME, ALWAYS_REPEAT);

    private static List<OverlayButton> merge(String saved) {
        return OverlayButtonOrder.merge(OverlayButtonOrder.parse(saved), BUILD);
    }

    @Test
    public void emptyOrderIsTheDefaultOrder() {
        assertEquals(BUILD, merge(""));
        assertEquals(BUILD, merge("  "));
        assertEquals(BUILD, merge(",,"));
        assertEquals(BUILD, OverlayButtonOrder.merge(OverlayButtonOrder.parse(null), BUILD));
    }

    @Test
    public void savedOrderComesFirstAndMissingButtonsFollowInDefaultOrder() {
        assertEquals(List.of(MUTE_VOLUME, SPEED_DIALOG, COPY_VIDEO_URL, LOOP_SEGMENT, ALWAYS_REPEAT),
                merge("mute_volume,speed_dialog"));
        assertEquals(List.of(ALWAYS_REPEAT, SPEED_DIALOG, COPY_VIDEO_URL, LOOP_SEGMENT, MUTE_VOLUME),
                merge("always_repeat"));
    }

    @Test
    public void unknownAndAbsentKeysAreDropped() {
        // ghost_play is a real button, but this build does not have it.
        assertEquals(List.of(COPY_VIDEO_URL, SPEED_DIALOG, LOOP_SEGMENT, MUTE_VOLUME, ALWAYS_REPEAT),
                merge("future_button,ghost_play,copy_video_url,speed_dialog"));
        assertEquals(BUILD, merge("future_button,ghost_play"));
    }

    @Test
    public void duplicatesCaseAndWhitespaceAreTolerated() {
        assertEquals(List.of(LOOP_SEGMENT, SPEED_DIALOG, COPY_VIDEO_URL, MUTE_VOLUME, ALWAYS_REPEAT),
                merge(" Loop_Segment , SPEED_DIALOG,loop_segment,, speed_dialog "));
        assertEquals(List.of("loop_segment", "speed_dialog"),
                OverlayButtonOrder.parse(" Loop_Segment , SPEED_DIALOG,loop_segment,, speed_dialog "));
    }

    @Test
    public void mergedOrderHasEveryButtonOfTheBuildOnce() {
        for (String saved : List.of("", "mute_volume", "x,mute_volume,x,mute_volume", "ghost_play,always_repeat",
                "always_repeat,mute_volume,loop_segment,copy_video_url,speed_dialog")) {
            List<OverlayButton> merged = merge(saved);
            assertEquals(saved, BUILD.size(), merged.size());
            assertEquals(saved, new HashSet<>(BUILD), new HashSet<>(merged));
        }
    }

    @Test
    public void defaultOrderIsStoredAsNothingAndOtherOrdersRoundTrip() {
        assertEquals("", OverlayButtonOrder.serialize(BUILD, BUILD));

        List<OverlayButton> moved = new ArrayList<>(BUILD);
        moved.remove(SPEED_DIALOG);
        moved.add(SPEED_DIALOG);
        String serialized = OverlayButtonOrder.serialize(moved, BUILD);
        assertEquals("copy_video_url,loop_segment,mute_volume,always_repeat,speed_dialog", serialized);
        assertEquals(moved, merge(serialized));
    }

    @Test
    public void everyButtonHasAUniqueKeyAndViewAndALabel() {
        Set<String> keys = new HashSet<>();
        Set<String> viewIds = new HashSet<>();
        for (OverlayButton button : OverlayButton.values()) {
            assertTrue(button.getKey(), keys.add(button.getKey()));
            assertTrue(button.getViewIdName(), viewIds.add(button.getViewIdName()));
            assertEquals(button, OverlayButton.fromKey(button.getKey()));
            assertEquals(button, OverlayButton.fromViewIdName(button.getViewIdName()));
            assertTrue(button.getLabelKey().startsWith("revanced_overlay_buttons_order_item_"));
        }
        assertNull(OverlayButton.fromViewIdName(GHOST_PLAY.getPlaceholderIdName()));
        assertNull(OverlayButton.fromViewIdName("fullscreen_button"));
    }

    // region the row of the bottom controls

    private static final String SPEED = "revanced_playback_speed_dialog_button";
    private static final String SPEED_PLACEHOLDER = SPEED + "_placeholder";
    private static final String COPY = "revanced_copy_video_url_button";
    private static final String COPY_PLACEHOLDER = COPY + "_placeholder";
    private static final String MUTE = "revanced_mute_volume_button";
    private static final String MUTE_PLACEHOLDER = MUTE + "_placeholder";

    private final Context context = RuntimeEnvironment.getApplication();
    private final Map<View, String> idNames = new HashMap<>();

    private View view(String idName) {
        View view = new View(context);
        idNames.put(view, idName);
        return view;
    }

    private LinearLayout row(String... idNames) {
        LinearLayout row = new LinearLayout(context);
        for (String idName : idNames) {
            row.addView(view(idName));
        }
        return row;
    }

    private List<String> idNamesOf(LinearLayout row) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < row.getChildCount(); i++) {
            names.add(idNames.get(row.getChildAt(i)));
        }
        return names;
    }

    private boolean arrange(LinearLayout row, String saved) {
        return OverlayButtonsLayout.arrangeButtons(row, idNames::get, saved);
    }

    @Test
    public void rowKeepsItsOrderWithoutASavedOrder() {
        LinearLayout row = row(SPEED, SPEED_PLACEHOLDER, MUTE, MUTE_PLACEHOLDER);
        List<String> before = idNamesOf(row);

        assertEquals(false, arrange(row, ""));
        assertEquals(before, idNamesOf(row));
    }

    @Test
    public void buttonsMoveWithTheirPlaceholders() {
        LinearLayout row = row(SPEED, SPEED_PLACEHOLDER, COPY, COPY_PLACEHOLDER, MUTE, MUTE_PLACEHOLDER);

        assertTrue(arrange(row, "mute_volume,speed_dialog"));
        assertEquals(List.of(MUTE, MUTE_PLACEHOLDER, SPEED, SPEED_PLACEHOLDER, COPY, COPY_PLACEHOLDER),
                idNamesOf(row));
    }

    @Test
    public void viewsThatAreNotButtonsKeepTheirSlotAndStateIsKept() {
        LinearLayout row = row(SPEED, "other_view", SPEED_PLACEHOLDER, MUTE);
        View mute = row.getChildAt(3);
        mute.setVisibility(View.GONE);

        assertTrue(arrange(row, "mute_volume,speed_dialog"));

        // The placeholder is not next to its button here, so it is a view of its own and stays in its slot.
        assertEquals(List.of(MUTE, "other_view", SPEED_PLACEHOLDER, SPEED), idNamesOf(row));
        assertEquals(View.GONE, mute.getVisibility());
    }

    @Test
    public void arrangingTwiceAndResettingRestoreTheDefaultOrder() {
        LinearLayout row = row("revanced_playback_speed_dialog_button", "revanced_copy_video_url_button",
                "revanced_loop_segment_button", "revanced_always_repeat_button");
        List<String> original = idNamesOf(row);

        assertTrue(arrange(row, "always_repeat,loop_segment"));
        List<String> arranged = idNamesOf(row);
        assertEquals(false, arrange(row, "always_repeat,loop_segment"));
        assertEquals(arranged, idNamesOf(row));

        assertTrue(arrange(row, ""));
        assertEquals(original, idNamesOf(row));
    }

    @Test
    public void buttonsTheBuildLacksAreIgnored() {
        LinearLayout row = row(COPY, MUTE);

        assertTrue(arrange(row, "morphe_ghost_play_button,ghost_play,mute_volume,copy_video_url"));
        assertEquals(List.of(MUTE, COPY), idNamesOf(row));
    }

    // endregion
}
