/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * The View JSON dialog (#144): a very long object is drawn cut at a line's end, and Copy and Share still get all of it.
 * Hidden key fields show only once the box is ticked.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class JsonViewerTest {
    private static String lines(int count) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < count; i++) text.append(i == 0 ? "" : "\n").append("  \"line\": ").append(i).append(',');
        return text.toString();
    }

    @Test public void aShortTextIsDrawnWhole() {
        String json = lines(3);
        assertSame(json, JsonViewer.shown(json));
    }

    @Test public void aLongTextIsCutAtALinesEnd() {
        String json = lines(30_000);
        assertTrue(json.length() > JsonViewer.MAX_SHOWN);
        String shown = JsonViewer.shown(json);
        assertTrue(shown.endsWith(",\n..."));
        assertTrue(shown.length() <= JsonViewer.MAX_SHOWN + 4);
        assertTrue("whole lines only", json.startsWith(shown.substring(0, shown.length() - 4) + "\n"));
    }

    @Test public void theDialogDrawsTheCutAndHandsCopyTheWhole() {
        String json = lines(30_000);
        List<String> copied = new ArrayList<>();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog dialog = JsonViewer.show(controller.get(), "View JSON", json, null,
                    (whole, query) -> query.isEmpty() ? whole : "  \"line\": 7,", copied::add, shared -> { });
            assertNull("nothing hidden, no box", dialog.findViewById(android.R.id.checkbox));
            TextView text = dialog.findViewById(android.R.id.text1);
            assertEquals(JsonViewer.shown(json), text.getText().toString());
            ((EditText) dialog.findViewById(android.R.id.edit)).setText("7");
            assertEquals("  \"line\": 7,", text.getText().toString());
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            assertEquals(1, copied.size());
            assertSame("the whole text, not the cut", json, copied.get(0));
            assertTrue(dialog.isShowing());
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            // A dialog button's own click runs through the main thread's queue.
            ShadowLooper.idleMainLooper();
            assertFalse("Close closes it", dialog.isShowing());
        }
    }

    /** Turning the phone with the text open leaves it most of the new height, not of the old one. */
    @Test @Config(qualifiers = "w411dp-h891dp-mdpi") public void theTextFollowsTheScreensHeight() {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog dialog = JsonViewer.show(controller.get(), "View JSON", lines(3_000), null,
                    (whole, query) -> whole, copied -> { }, shared -> { });
            View text = dialog.findViewById(android.R.id.list);
            assertEquals((int) (891 * 0.6f), measured(text));
            text.getResources().getDisplayMetrics().heightPixels = 411;
            text.requestLayout();
            assertEquals((int) (411 * 0.6f), measured(text));
            dialog.dismiss();
        }
    }

    /** The height [view] gets when the column it sits in is laid out. */
    private static int measured(View view) {
        ((View) view.getParent()).measure(View.MeasureSpec.makeMeasureSpec(360, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        return view.getMeasuredHeight();
    }

    @Test public void theBoxShowsTheHiddenKeysForCopyShareAndSearch() {
        String hidden = "{\n  \"id\": 42,\n  \"access_hash\": \"<hidden>\"\n}";
        String keys = "{\n  \"id\": 42,\n  \"access_hash\": -99\n}";
        List<String> copied = new ArrayList<>();
        List<String> shared = new ArrayList<>();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog dialog = JsonViewer.show(controller.get(), "View JSON", hidden, keys,
                    JsonViewerTest::keep, copied::add, shared::add);
            TextView text = dialog.findViewById(android.R.id.text1);
            CheckBox box = dialog.findViewById(android.R.id.checkbox);
            assertNotNull(box);
            assertEquals("Show access hashes and file references", box.getText().toString());
            assertFalse("hidden until asked", box.isChecked());
            assertEquals(hidden, text.getText().toString());
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            assertEquals(Collections.singletonList(hidden), copied);

            EditText search = dialog.findViewById(android.R.id.edit);
            search.setText("access");
            assertEquals("  \"access_hash\": \"<hidden>\"", text.getText().toString());
            box.performClick();
            assertEquals("the search runs over the shown keys", "  \"access_hash\": -99", text.getText().toString());
            search.setText("");
            assertEquals(keys, text.getText().toString());
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            assertEquals(keys, copied.get(1));
            box.performClick();
            assertEquals(hidden, text.getText().toString());
            box.performClick();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals(Collections.singletonList(keys), shared);
        }
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog same = JsonViewer.show(controller.get(), "View JSON", keys, keys, JsonViewerTest::keep, copied::add, shared::add);
            assertNull("no box when nothing was hidden", same.findViewById(android.R.id.checkbox));
        }
    }

    private static String keep(String whole, String query) {
        if (query.isEmpty()) return whole;
        StringBuilder kept = new StringBuilder();
        for (String line : whole.split("\n")) if (line.contains(query)) kept.append(kept.length() == 0 ? "" : "\n").append(line);
        return kept.toString();
    }
}
