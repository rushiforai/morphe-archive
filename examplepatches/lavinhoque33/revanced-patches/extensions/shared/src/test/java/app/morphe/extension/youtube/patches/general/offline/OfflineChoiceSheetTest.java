/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-08.
 * Written by lavinhoque33, 2026-12-05.
 */
package app.morphe.extension.youtube.patches.general.offline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.WIDTH;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.all;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.confirmButton;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.findText;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.rectIn;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.scroll;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.scrollToEnd;

import android.app.Activity;
import android.graphics.Rect;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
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

import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class OfflineChoiceSheetTest {
    private final List<Integer> chosen = new ArrayList<>();
    private Activity activity;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        activity = Robolectric.buildActivity(Activity.class).create().get();
    }

    @Test
    public void lastLanguageScrollsFullyIntoViewAboveTheFixedButton() {
        assertLastRowReachable(languages(24), 520);
    }

    @Test
    public void lastLanguageIsReachableInLandscapeHeight() {
        assertLastRowReachable(languages(24), 260);
    }

    @Test
    public void lastLanguageIsReachableWithLargeFont() {
        RuntimeEnvironment.setFontScale(2f);
        activity = Robolectric.buildActivity(Activity.class).create().get();

        assertLastRowReachable(languages(24), 600);
    }

    @Test
    public void confirmIsATextActionAtTheEndInTheSheetForeground() {
        for (int foreground : new int[]{0xFFFFFFFF, 0xFF1B1B1B}) { // AMOLED and stock light.
            OfflineChoiceSheet sheet = open(languages(24), 3, true, foreground);
            View decor = layout(sheet, 520);

            Button button = confirmButton(decor);
            Rect confirm = rectIn(decor, button);
            assertEquals(foreground, button.getCurrentTextColor());
            assertTrue("The OK spans the sheet like a pill", confirm.width() < WIDTH / 2);
            assertTrue("The OK is not at the end of the footer", confirm.left > WIDTH / 2);
            assertTrue("The OK is smaller than the touch target",
                    confirm.height() >= Dim.dp48 && confirm.width() >= Dim.dp48);
        }
    }

    @Test
    public void lastLanguageCanBeSelectedAndConfirmed() {
        OfflineChoiceSheet sheet = open(languages(24), 3, true);
        View decor = layout(sheet, 520);

        scrollToEnd(decor);
        rows(decor).get(23).performClick();
        confirmButton(decor).performClick();

        assertEquals(List.of(23), chosen);
    }

    @Test
    public void checkingAnotherLanguageWithoutConfirmingChoosesNothing() {
        OfflineChoiceSheet sheet = open(languages(6), 1, true);
        View decor = layout(sheet, 520);

        rows(decor).get(4).performClick();
        sheet.dialog().cancel();

        assertTrue(chosen.isEmpty());
        assertEquals(1, checkedRows(decor).size());
        assertEquals(4, rows(decor).indexOf(checkedRows(decor).get(0)));
    }

    @Test
    public void confirmingReportsTheCheckedRowOfEqualLabels() {
        String[] labels = {"English", "English", "German", "English"};
        OfflineChoiceSheet sheet = open(labels, 0, true);
        View decor = layout(sheet, 520);

        rows(decor).get(3).performClick();
        rows(decor).get(1).performClick();
        confirmButton(decor).performClick();
        confirmButton(decor).performClick(); // A second tap while the sheet slides away.

        assertEquals(List.of(1), chosen);
    }

    @Test
    public void tappingAFormatChoosesItAtOnceWithoutAConfirmButton() {
        OfflineChoiceSheet sheet = open(new String[]{"SRT", "VTT"}, 0, false);
        View decor = layout(sheet, 520);

        assertNull(confirmButton(decor));
        rows(decor).get(1).performClick();
        rows(decor).get(0).performClick();

        assertEquals(List.of(1), chosen);
    }

    @Test
    public void shortListKeepsItsOwnHeight() {
        OfflineChoiceSheet sheet = open(new String[]{"SRT", "VTT"}, 0, false);
        View decor = layout(sheet, 2000);

        ScrollView scroll = scroll(decor);
        assertEquals(2 * rows(decor).get(0).getHeight(), scroll.getHeight());
        assertTrue(decor.getHeight() < 2000);
    }

    private void assertLastRowReachable(String[] labels, int availableHeight) {
        OfflineChoiceSheet sheet = open(labels, 0, true);
        View decor = layout(sheet, availableHeight);

        ScrollView scroll = scroll(decor);
        Rect viewport = rectIn(decor, scroll);
        Button button = confirmButton(decor);
        Rect confirm = rectIn(decor, button);
        Rect title = rectIn(decor, findText(decor, "Audio language"));
        assertTrue("Title and rows overlap", title.bottom <= viewport.top);
        assertTrue("The fixed button is covered by the rows", viewport.bottom <= confirm.top);
        assertTrue("The button is below the window", confirm.bottom <= availableHeight);
        assertTrue("The button is squeezed", confirm.height() >= button.getMinimumHeight());
        assertTrue("The rows have no height", viewport.height() > 0);
        assertTrue("The rows do not need to scroll", scroll.getChildAt(0).getHeight() > viewport.height());

        scrollToEnd(decor);
        assertTrue("The rows did not scroll", scroll.getScrollY() > 0);
        Rect last = rectIn(decor, rows(decor).get(labels.length - 1));
        assertTrue("The last row is cut off at the top", last.top >= viewport.top);
        assertTrue("The last row is cut off at the bottom", last.bottom <= viewport.bottom);
    }

    private OfflineChoiceSheet open(String[] labels, int selected, boolean confirm) {
        return open(labels, selected, confirm, 0xFFFFFFFF);
    }

    private OfflineChoiceSheet open(String[] labels, int selected, boolean confirm, int foreground) {
        return OfflineChoiceSheet.show(activity, "Audio language", "Choose one audio track", labels, selected,
                foreground, confirm, chosen::add);
    }

    private static String[] languages(int count) {
        String[] labels = new String[count];
        for (int index = 0; index < count; index++) labels[index] = "Language " + index;
        return labels;
    }

    private static View layout(OfflineChoiceSheet sheet, int availableHeight) {
        return OfflineSheetViews.layout(sheet.dialog(), availableHeight);
    }

    private static List<RadioButton> rows(View decor) {
        return all(decor, RadioButton.class);
    }

    private static List<RadioButton> checkedRows(View decor) {
        List<RadioButton> checked = new ArrayList<>();
        for (RadioButton row : rows(decor)) if (row.isChecked()) checked.add(row);
        return checked;
    }
}
