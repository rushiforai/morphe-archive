/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.preference.Preference;

import androidx.annotation.Nullable;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@SuppressWarnings("deprecation")
public class ReadOnlyPreferenceCopyTest {

    private static final class CopyableRow extends Preference implements CopyablePreference {
        private final String copyText;

        CopyableRow(Context context, @Nullable String copyText) {
            super(context);
            this.copyText = copyText;
        }

        @Nullable
        @Override
        public String getCopyText() {
            return copyText;
        }
    }

    @Test
    public void rowCopiesItsOwnText() {
        CopyableRow row = new CopyableRow(RuntimeEnvironment.getApplication(), "RVX Patches: 1.56.0");

        assertEquals("RVX Patches: 1.56.0", ReadOnlyPreferenceCopy.copyText(row));
    }

    @Test
    public void sectionCopiesTitleAndEveryCopyableRow() {
        Context context = RuntimeEnvironment.getApplication();
        List<Preference> rows = List.of(
                new CopyableRow(context, "RVX Patches: 1.56.0"),
                new CopyableRow(context, null),
                new Preference(context),
                new CopyableRow(context, "YouTube: 21.45.90"));

        assertEquals("App info\nRVX Patches: 1.56.0\nYouTube: 21.45.90",
                ReadOnlyPreferenceCopy.sectionText("App info", rows));
    }

    @Test
    public void sectionWithoutHeadingCopiesOnlyRows() {
        List<Preference> rows = List.of(new CopyableRow(RuntimeEnvironment.getApplication(), "a: b"));

        assertEquals("a: b", ReadOnlyPreferenceCopy.sectionText(null, rows));
        assertEquals("a: b", ReadOnlyPreferenceCopy.sectionText("", rows));
    }

    @Test
    public void sectionWithoutCopyableRowsCopiesNothing() {
        Context context = RuntimeEnvironment.getApplication();
        List<Preference> actions = List.of(new Preference(context), new CopyableRow(context, null));

        assertNull(ReadOnlyPreferenceCopy.sectionText("Actions", actions));
    }

    @Test
    public void otherItemsCopyNothing() {
        assertNull(ReadOnlyPreferenceCopy.copyText(new Preference(RuntimeEnvironment.getApplication())));
        assertNull(ReadOnlyPreferenceCopy.copyText(null));
    }
}
