/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08.
 */
package app.morphe.extension.youtube.patches.general.offline;

import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.all;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.confirmButton;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.findText;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.layout;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.rectIn;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.scroll;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.scrollToEnd;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Rect;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ScrollView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class OfflineChecklistSheetTest {
    private static final String TITLE = "Subtitle languages";

    private final List<String> toggles = new ArrayList<>();
    private Activity activity;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        activity = Robolectric.buildActivity(Activity.class).create().get();
    }

    @Test
    public void lastLanguageScrollsFullyIntoViewAboveTheFixedOk() {
        assertLastRowReachable(24, 520);
    }

    @Test
    public void lastLanguageIsReachableInLandscapeHeight() {
        assertLastRowReachable(24, 260);
    }

    @Test
    public void lastLanguageIsReachableWithLargeFont() {
        RuntimeEnvironment.setFontScale(2f);
        activity = Robolectric.buildActivity(Activity.class).create().get();

        assertLastRowReachable(24, 600);
    }

    @Test
    public void rowsStartAsGivenAndEveryTapReportsItsRowAndState() {
        boolean[] checked = new boolean[6];
        checked[1] = true;
        checked[4] = true;
        OfflineChecklistSheet sheet = open(6, checked, true);
        List<CheckBox> boxes = all(layout(sheet.dialog(), 520), CheckBox.class);

        assertEquals(List.of(false, true, false, false, true, false), states(boxes));
        boxes.get(2).performClick();
        boxes.get(1).performClick();

        assertEquals(List.of("2:true", "1:false"), toggles);
        assertEquals(List.of(false, false, true, false, true, false), states(boxes));
    }

    @Test
    public void refusedTapGoesBackToThePreviousState() {
        boolean[] checked = new boolean[3];
        checked[2] = true;
        OfflineChecklistSheet sheet = open(3, checked, false);
        List<CheckBox> boxes = all(layout(sheet.dialog(), 520), CheckBox.class);

        boxes.get(0).performClick();
        boxes.get(2).performClick();

        assertEquals(List.of(false, false, true), states(boxes));
        assertEquals(List.of("0:true", "2:false"), toggles);
    }

    @Test
    public void backAndOkKeepWhatWasTappedWithoutAnotherReport() {
        OfflineChecklistSheet sheet = open(4, new boolean[4], true);
        View decor = layout(sheet.dialog(), 520);
        List<CheckBox> boxes = all(decor, CheckBox.class);

        boxes.get(1).performClick();
        sheet.dialog().cancel();
        confirmButton(decor).performClick();

        assertEquals(List.of("1:true"), toggles);
        assertEquals(List.of(false, true, false, false), states(boxes));
    }

    private void assertLastRowReachable(int count, int availableHeight) {
        OfflineChecklistSheet sheet = open(count, new boolean[count], true);
        View decor = layout(sheet.dialog(), availableHeight);

        ScrollView scroll = scroll(decor);
        Rect viewport = rectIn(decor, scroll);
        Button button = confirmButton(decor);
        Rect confirm = rectIn(decor, button);
        Rect title = rectIn(decor, findText(decor, TITLE));
        assertTrue("Title and rows overlap", title.bottom <= viewport.top);
        assertTrue("The fixed button is covered by the rows", viewport.bottom <= confirm.top);
        assertTrue("The button is below the window", confirm.bottom <= availableHeight);
        assertTrue("The button is squeezed", confirm.height() >= button.getMinimumHeight());
        assertTrue("The rows have no height", viewport.height() > 0);
        assertTrue("The rows do not need to scroll", scroll.getChildAt(0).getHeight() > viewport.height());

        scrollToEnd(decor);
        assertTrue("The rows did not scroll", scroll.getScrollY() > 0);
        List<CheckBox> boxes = all(decor, CheckBox.class);
        Rect last = rectIn(decor, boxes.get(count - 1));
        assertTrue("The last row is cut off at the top", last.top >= viewport.top);
        assertTrue("The last row is cut off at the bottom", last.bottom <= viewport.bottom);
    }

    private OfflineChecklistSheet open(int count, boolean[] checked, boolean accept) {
        String[] labels = new String[count];
        for (int index = 0; index < count; index++) labels[index] = "Language " + index;

        return OfflineChecklistSheet.show(activity, TITLE, "Choose up to 5 subtitle tracks", labels, checked,
                0xFFFFFFFF, (index, isChecked) -> {
                    toggles.add(index + ":" + isChecked);
                    return accept;
                });
    }

    private static List<Boolean> states(List<CheckBox> boxes) {
        List<Boolean> states = new ArrayList<>();
        for (CheckBox box : boxes) states.add(box.isChecked());
        return states;
    }
}
