// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.settingssearch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class RetiredRowsTest {
    @Test
    public void searchChecksAHiddenOrRetiredRowByAKeyItNeverLists() {
        assertEquals("ultra_paint", RetiredRows.searchKey("ultra_paint", true));
        assertNull(RetiredRows.searchKey(null, true));
        assertEquals(RetiredRows.UNLISTED, RetiredRows.searchKey("ultra_paint", false));
        assertEquals(RetiredRows.UNLISTED, RetiredRows.searchKey("ultra_removed", true));
    }
}
