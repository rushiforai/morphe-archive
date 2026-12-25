/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import app.zaxor.extension.zalo.buglog.Patch;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class SelectionReviewTest {
    @Test public void allRowsAreSearchableWithReviewedOrigins() {
        Set<String> names = new HashSet<>();
        int recommended = 0, original = 0, modified = 0;
        for (SelectionReview row : SelectionCatalog.ALL) {
            assertTrue(names.add(row.name));
            assertTrue(row.components.length > 0);
            assertTrue(row.matches(row.name));
            assertTrue(row.matches(row.components[0].id));
            assertTrue(row.commits.matches("[a-f0-9]{8}(, [a-f0-9]{8})*"));
            assertTrue(row.matches(row.commits.substring(0, 8)));
            if (row.recommended) recommended++;
            if (row.origin == SelectionReview.Origin.ORIGINAL) original++;
            if (row.origin == SelectionReview.Origin.UPSTREAM_SUBSTANTIALLY_MODIFIED) modified++;
        }
        assertEquals(85, names.size());
        assertEquals(72, recommended);
        assertEquals(29, original);
        assertEquals(5, modified);
    }

    @Test public void partialOrPausedRowsCannotBeMarkedAndObservationIsNotAVerdict() {
        SelectionReview row = new SelectionReview("Example", true, "01234567", "", SelectionReview.Origin.ORIGINAL,
            Patch.BUG_LOG, Patch.CALL_RECORDING);
        EnumMap<Patch, PatchDiagnostics.State> states = new EnumMap<>(Patch.class);
        states.put(Patch.BUG_LOG, PatchDiagnostics.State.OBSERVED);
        assertEquals(1, row.coverage(states, false).registered);
        assertEquals(1, row.coverage(states, false).observed);
        assertFalse(row.coverage(states, false).eligible);
        for (PatchDiagnostics.State state : PatchDiagnostics.State.values()) {
            states.put(Patch.CALL_RECORDING, state);
            row.record(SelectionReview.Result.PASSED, states, true);
            if (state != PatchDiagnostics.State.APPLIED && state != PatchDiagnostics.State.OBSERVED)
                row.record(SelectionReview.Result.PASSED, states, false);
            assertEquals(SelectionReview.Result.UNTESTED, row.result());
        }
        states.put(Patch.CALL_RECORDING, PatchDiagnostics.State.OBSERVED);
        for (SelectionReview.Result value : new SelectionReview.Result[]{SelectionReview.Result.FAILED,
                SelectionReview.Result.PASSED, SelectionReview.Result.UNTESTED}) {
            row.record(value, states, false);
            assertEquals(value, row.result());
        }
    }

    private static <T extends View> T find(View v, Class<T> type) {
        if (type.isInstance(v)) return type.cast(v);
        if (v instanceof ViewGroup group) for (int i = 0; i < group.getChildCount(); i++) {
            T item = find(group.getChildAt(i), type);
            if (item != null) return item;
        }
        return null;
    }

    @Test public void searchAndAbsentComponentDetailsAreReadOnly() {
        try (var owner = Robolectric.buildActivity(Activity.class).setup()) {
            PatchDiagnostics.showCatalog(owner.get());
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            View root = dialog.getWindow().getDecorView();
            EditText search = find(root, EditText.class);
            ListView list = find(root, ListView.class);
            assertEquals(SelectionCatalog.ALL.length, list.getCount());
            search.setText(" no such row ");
            assertEquals(0, list.getCount());
            search.setText("  aURora hUB ");
            assertEquals(1, list.getCount());
            assertTrue(list.getItemAtPosition(0).toString().startsWith("Zalo Core & Aurora Hub"));
            list.performItemClick(null, 0, 0);
            AlertDialog detail = ShadowAlertDialog.getLatestAlertDialog();
            assertNotSame(dialog, detail);
            assertEquals(View.GONE, detail.getButton(AlertDialog.BUTTON_POSITIVE).getVisibility());
            detail.dismiss();
            search.setText("");
            assertEquals(SelectionCatalog.ALL.length, list.getCount());
            dialog.dismiss();
        }
    }
}
