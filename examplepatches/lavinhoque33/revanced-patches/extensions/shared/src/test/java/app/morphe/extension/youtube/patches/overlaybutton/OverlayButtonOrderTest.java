/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04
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
import android.content.pm.PackageInfo;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.util.ReflectionHelpers;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.patches.overlaybutton.OverlayButtonOrderTest")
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
        View view = OverlayButton.fromViewIdName(idName) == null ? new View(context) : new ImageView(context);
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

    private void bindSettings() {
        PackageInfo info = new PackageInfo();
        info.packageName = context.getPackageName();
        info.applicationInfo = context.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(context.getPackageManager()).installPackage(info);
        ReflectionHelpers.setStaticField(Utils.class, "context", context);
    }

    @Test
    public void topButtonsAlreadyResolvedInEitherDirectionStillMoveBelowThePlayer() {
        bindSettings();
        for (int rule : new int[]{RelativeLayout.START_OF, RelativeLayout.LEFT_OF, RelativeLayout.RIGHT_OF}) {
            RelativeLayout parent = new RelativeLayout(context);
            View start = view("music_app_deeplink_button");
            View watch = view(OverlayButton.WATCH_LATER.getViewIdName());
            View reload = view(OverlayButton.RELOAD.getViewIdName());
            View nativeButton = view("settings");
            List<View> chain = List.of(start, watch, reload, nativeButton);
            for (int i = 0; i < chain.size(); i++) {
                View child = chain.get(i);
                child.setId(i + 100);
                var params = new RelativeLayout.LayoutParams(48, 48);
                if (i + 1 < chain.size()) params.addRule(rule, i + 101);
                else params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                parent.addView(child, params);
            }
            View heading = view("player_video_heading");
            var titleParams = new RelativeLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 48);
            titleParams.addRule(RelativeLayout.START_OF, nativeButton.getId());
            parent.addView(heading, titleParams);
            LinearLayout top = OverlayButtonsLayout.groupTopButtons(parent, start, idNames::get);
            LinearLayout bottom = row(MUTE, MUTE_PLACEHOLDER);
            OverlayButtonsLayout.arrangeRows(top, bottom, idNames::get, "mute_volume|watch_later,reload", 0);
            assertNull(bottom.getChildAt(0).getBackground());
            assertEquals(List.of(MUTE, MUTE_PLACEHOLDER), idNamesOf(top));
            assertEquals(watch, bottom.getChildAt(0));
            assertEquals(reload, bottom.getChildAt(1));
            View scroll = (View) top.getParent();
            top.getChildAt(0).setLayoutParams(new LinearLayout.LayoutParams(48, 48));
            top.getChildAt(1).setVisibility(View.GONE);
            parent.measure(View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(64, View.MeasureSpec.EXACTLY));
            parent.layout(0, 0, 640, 64);
            assertEquals(48, scroll.getWidth());
            assertEquals(nativeButton.getLeft(), scroll.getRight());
            assertEquals(scroll.getLeft(), start.getRight());
            assertEquals(parent, nativeButton.getParent());
            assertTrue(heading.getRight() <= start.getLeft());
            parent.measure(View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(64, View.MeasureSpec.EXACTLY));
            parent.layout(0, 0, 640, 64);
            assertTrue(heading.getRight() <= start.getLeft());

            // The native heading can be rebound without any change to the parent's bounds.
            titleParams.addRule(RelativeLayout.START_OF, nativeButton.getId());
            heading.setLayoutParams(titleParams);
            heading.layout(0, 0, nativeButton.getLeft(), 48);
            assertTrue(heading.getRight() <= start.getLeft());
            parent.requestLayout();
            parent.measure(View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(64, View.MeasureSpec.EXACTLY));
            parent.layout(0, 0, 640, 64);
            assertTrue(heading.getMeasuredWidth() <= start.getLeft());
            assertTrue(heading.getRight() <= start.getLeft());

            titleParams.addRule(RelativeLayout.BELOW, nativeButton.getId());
            titleParams.addRule(RelativeLayout.START_OF, nativeButton.getId());
            heading.setLayoutParams(titleParams);
            heading.layout(0, 48, nativeButton.getLeft(), 96);
            assertEquals(nativeButton.getLeft(), heading.getRight());
        }
    }

    @Test
    public void moveBetweenRowsKeepsButtonIdentityAndPlaceholderAndReset() {
        bindSettings();
        String reload = OverlayButton.RELOAD.getViewIdName();
        String later = OverlayButton.WATCH_LATER.getViewIdName();
        LinearLayout top = row(later, reload);
        LinearLayout bottom = row(SPEED, SPEED_PLACEHOLDER, COPY, COPY_PLACEHOLDER);
        View speed = bottom.getChildAt(0);
        speed.setVisibility(View.GONE);
        String order = "speed_dialog|reload,copy_video_url,watch_later";
        int circle = android.R.drawable.btn_default;
        speed.setBackgroundResource(circle);
        OverlayButtonsLayout.arrangeRows(top, bottom, idNames::get, order, circle);
        assertNull(speed.getBackground());
        assertTrue(bottom.getChildAt(0).getBackground() != null);
        assertTrue(bottom.getChildAt(3).getBackground() != null);
        assertEquals(List.of(SPEED, SPEED_PLACEHOLDER), idNamesOf(top));
        assertEquals(List.of(reload, COPY, COPY_PLACEHOLDER, later), idNamesOf(bottom));
        assertEquals(View.GONE, top.getChildAt(0).getVisibility());
        OverlayButtonsLayout.arrangeRows(top, bottom, idNames::get, "", circle);
        assertNull(top.getChildAt(0).getBackground());
        assertTrue(speed.getBackground() != null);
        assertNull(bottom.getChildAt(1).getBackground());
        assertEquals(List.of(later, reload), idNamesOf(top));
        assertEquals(List.of(SPEED, SPEED_PLACEHOLDER, COPY, COPY_PLACEHOLDER), idNamesOf(bottom));
        assertEquals(speed, bottom.getChildAt(0));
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
