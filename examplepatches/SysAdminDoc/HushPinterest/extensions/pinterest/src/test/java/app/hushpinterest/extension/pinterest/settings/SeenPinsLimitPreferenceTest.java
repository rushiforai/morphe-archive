/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.format.Formatter;
import android.view.WindowManager;
import android.widget.ListAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hushpinterest.extension.pinterest.ads.SeenPins;
import app.hushpinterest.extension.pinterest.ads.SeenPinsForTests;
import app.hushpinterest.extension.shared.SettingsContextRule;

/** #54: how many seen pins are remembered, from a list or a number typed in. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class SeenPinsLimitPreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String PAST = " on the phone. Past that, the oldest you've seen go first.";

    @Before public void installed() {
        SeenPinsForTests.clear();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_SEEN_PINS));
    }

    @After public void reset() {
        SeenPins.KEEP.resetToDefault();
        PatchFamilyForTests.capabilities(null);
        SeenPinsForTests.clear();
        SeenPinsLimitPreference.typing = null;
    }

    private interface Check {
        void run(SeenPinsLimitPreference row, Activity activity) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new SeenPinsLimitPreference(controller.get()), controller.get());
        }
    }

    private static String size(Activity activity, long bytes) {
        return Formatter.formatShortFileSize(activity, bytes);
    }

    @Test public void itStartsAtTheOldFiftyThousand() throws Exception {
        onRow((row, activity) -> {
            assertEquals("Seen pins to remember", row.getTitle());
            assertEquals(50_000, SeenPins.limit());
            assertEquals("Up to 50,000 pins, about " + size(activity, 600_000) + PAST, row.getSummary());
        });
    }

    @Test public void aChoiceIsSavedAndShown() throws Exception {
        onRow((row, activity) -> {
            row.choose("1000000");
            assertEquals(1_000_000, SeenPins.limit());
            assertEquals("Up to 1,000,000 pins, about " + size(activity, 12_000_000) + PAST, row.getSummary());
            row.choose(SeenPins.UNLIMITED);
            assertEquals(Integer.MAX_VALUE, SeenPins.limit());
            assertEquals("No limit, up to about 2 billion pins. Each takes 12 bytes on the phone, so a million take "
                    + "about " + size(activity, 12_000_000) + ".", row.getSummary());
        });
    }

    @Test public void aTapListsEveryLimitWithTheChosenOneChecked() throws Exception {
        onRow((row, activity) -> {
            assertEquals(Arrays.asList("1,000", "10,000", "50,000", "100,000", "1,000,000", "Unlimited", "Type a number"),
                    listed(row));
            assertEquals(2, ShadowAlertDialog.getLatestAlertDialog().getListView().getCheckedItemPosition());
            ShadowAlertDialog.getLatestAlertDialog().dismiss();
            row.choose(SeenPins.UNLIMITED);
            listed(row);
            assertEquals(5, ShadowAlertDialog.getLatestAlertDialog().getListView().getCheckedItemPosition());
            ShadowAlertDialog.getLatestAlertDialog().dismiss();
            row.typed("25,000");
            listed(row);
            assertEquals(6, ShadowAlertDialog.getLatestAlertDialog().getListView().getCheckedItemPosition());
        });
    }

    private static List<String> listed(SeenPinsLimitPreference row) {
        row.getOnPreferenceClickListener().onPreferenceClick(row);
        ShadowLooper.idleMainLooper();
        ListAdapter adapter = ShadowAlertDialog.getLatestAlertDialog().getListView().getAdapter();
        List<String> shown = new ArrayList<>();
        for (int index = 0; index < adapter.getCount(); index++) shown.add(String.valueOf(adapter.getItem(index)));
        return shown;
    }

    /** A number typed in is kept when it's in range; anything else changes nothing and says what fits. */
    @Test public void aTypedNumberIsKeptOnlyInRange() throws Exception {
        onRow((row, activity) -> {
            row.typed(" 25,000 ");
            assertEquals(25_000, SeenPins.limit());
            assertEquals("Up to 25,000 pins, about " + size(activity, 300_000) + PAST, row.getSummary());
            for (String odd : new String[]{"99", "100000001", "", "lots", "-500", "1e6", "99999999999999999999"}) {
                row.typed(odd);
                assertEquals(odd, 25_000, SeenPins.limit());
                assertEquals("Type a number from 100 to 100,000,000.", ShadowToast.getTextOfLatestToast());
            }
            row.typed("100");
            assertEquals(100, SeenPins.limit());
            row.typed("100.000.000");
            assertEquals(100_000_000, SeenPins.limit());
            // An Arabic keyboard types Arabic digits, and groups them with a mark of their own.
            row.typed(new String(new char[]{0x0662, 0x0665, 0x066C, 0x0660, 0x0660, 0x0660}));
            assertEquals(25_000, SeenPins.limit());
        });
    }

    /** The number box keeps itself above the keyboard and starts on the saved number. */
    @Test public void theNumberBoxResizesForTheKeyboard() throws Exception {
        onRow((row, activity) -> {
            row.typed("7500");
            row.type();
            AlertDialog box = SeenPinsLimitPreference.typing;
            assertNotNull(box);
            assertEquals(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE,
                    box.getWindow().getAttributes().softInputMode & WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST);
            android.widget.EditText field = box.findViewById(android.R.id.edit);
            assertEquals("7500", String.valueOf(field.getText()));
            field.setText("12345");
            box.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals(12_345, SeenPins.limit());
        });
    }
}
