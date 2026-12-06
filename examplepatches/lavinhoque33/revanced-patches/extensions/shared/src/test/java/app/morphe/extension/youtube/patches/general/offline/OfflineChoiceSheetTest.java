/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */
package app.morphe.extension.youtube.patches.general.offline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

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
public class OfflineChoiceSheetTest {
    private static final int WIDTH = 720;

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
        return OfflineChoiceSheet.show(activity, "Audio language", "Choose one audio track", labels, selected,
                0xFFFFFFFF, confirm, chosen::add);
    }

    private static String[] languages(int count) {
        String[] labels = new String[count];
        for (int index = 0; index < count; index++) labels[index] = "Language " + index;
        return labels;
    }

    /** Lays the window out like the window manager does for a window that wraps its content. */
    private static View layout(OfflineChoiceSheet sheet, int availableHeight) {
        View decor = sheet.dialog().getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(availableHeight, View.MeasureSpec.AT_MOST));
        decor.layout(0, 0, decor.getMeasuredWidth(), decor.getMeasuredHeight());
        assertTrue(decor.getMeasuredHeight() <= availableHeight);
        return decor;
    }

    private static void scrollToEnd(View decor) {
        ScrollView scroll = scroll(decor);
        scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
    }

    private static Rect rectIn(View ancestor, View view) {
        Rect rect = new Rect(0, 0, view.getWidth(), view.getHeight());
        ((ViewGroup) ancestor).offsetDescendantRectToMyCoords(view, rect);
        return rect;
    }

    private static List<RadioButton> rows(View decor) {
        List<RadioButton> rows = new ArrayList<>();
        collect(decor, RadioButton.class, rows);
        return rows;
    }

    private static List<RadioButton> checkedRows(View decor) {
        List<RadioButton> checked = new ArrayList<>();
        for (RadioButton row : rows(decor)) if (row.isChecked()) checked.add(row);
        return checked;
    }

    private static TextView findText(View decor, String text) {
        List<TextView> texts = new ArrayList<>();
        collect(decor, TextView.class, texts);
        for (TextView view : texts) if (text.contentEquals(view.getText())) return view;
        throw new AssertionError("No text " + text);
    }

    private static ScrollView scroll(View decor) {
        List<ScrollView> scrolls = new ArrayList<>();
        collect(decor, ScrollView.class, scrolls);
        assertEquals(1, scrolls.size());
        return scrolls.get(0);
    }

    /** The OK button, or null. A radio button is a Button too, so it is the one that is exactly a Button. */
    private static Button confirmButton(View decor) {
        List<Button> buttons = new ArrayList<>();
        collect(decor, Button.class, buttons);
        for (Button button : buttons) if (button.getClass() == Button.class) return button;
        return null;
    }

    private static <T extends View> void collect(View view, Class<T> type, List<T> found) {
        if (type.isInstance(view)) found.add(type.cast(view));
        if (!(view instanceof ViewGroup group)) return;

        for (int index = 0; index < group.getChildCount(); index++) collect(group.getChildAt(index), type, found);
    }
}
