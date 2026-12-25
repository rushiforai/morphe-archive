// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import app.edbfi.behaviour.xml.dom.TestXml;
import org.junit.Test;

public class AdSdksTest {
    private static final String ROW = "<Preference android:key='REVOKE_ADS_GDPR_CONSENT'/>";

    private static TestXml screen(String rows) throws Exception {
        return new TestXml("<PreferenceScreen xmlns:android='a'><Preference android:key='OTHER'/>" + rows + "</PreferenceScreen>");
    }

    @Test
    public void removesOnlyTheConsentRow() throws Exception {
        TestXml screen = screen(ROW);
        AdSdks.removeConsentRow(screen.root());
        assertEquals(screen("").toString(), screen.toString());
    }

    @Test
    public void refusesAnotherScreen() throws Exception {
        for (String rows : new String[] {"", ROW + ROW, ROW.replace("<Preference", "<SwitchPreference")}) {
            TestXml screen = screen(rows);
            assertThrows(rows, IllegalStateException.class, () -> AdSdks.removeConsentRow(screen.root()));
        }
    }
}
