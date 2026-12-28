/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.warp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class WarpAboutSettingsTest {

    @Test
    void aboutRowUsesAboutTitleAndVersionSubtitle() {
        assertEquals("About", WarpAboutSettings.ROW_TITLE);
        assertEquals("Morphe App Patches v1.2.3", WarpAboutSettings.formatRowSubtitle("1.2.3"));
        assertEquals("Morphe App Patches vunknown", WarpAboutSettings.formatRowSubtitle(""));
        assertEquals("Morphe App Patches vunknown", WarpAboutSettings.formatRowSubtitle(null));
    }

    @Test
    void spotlightAndCreditMetadataMatchOfficialLinks() {
        assertEquals("toidicakhia", WarpAboutSettings.OWNER_NAME);
        assertEquals("OWNER", WarpAboutSettings.OWNER_ROLE);
        assertEquals("https://github.com/toidicakhia/morphe-app-patches", WarpAboutSettings.OWNER_REPO_URL);
        assertEquals("https://ko-fi.com/toidicakhia", WarpAboutSettings.DONATION_URL);
        assertEquals("morphe-app-patches \u00b7 1.16.3",
                WarpAboutSettings.formatRoleSubtitle("1.16.3"));
        assertEquals("toidicakhia/morphe-app-patches \u00b7 App v6.38.12",
                WarpAboutSettings.formatMetaLine("6.38.12"));

        List<WarpAboutSettings.CreditRow> rows = WarpAboutSettings.getCreditRows();
        assertEquals(2, rows.size());
        assertEquals("dinokhoa", rows.get(0).name);
        assertEquals("Collaborator / Maintainer \u00b7 github.com/n0td1n0kh0a", rows.get(0).subtitle);
        assertEquals("https://github.com/n0td1n0kh0a", rows.get(0).url);
        assertEquals("RyuuseiAkira", rows.get(1).name);
        assertEquals("Contributor \u00b7 audit fixes", rows.get(1).subtitle);
        assertEquals("https://github.com/RyuuseiAkira", rows.get(1).url);
        assertTrue(WarpAboutSettings.DISCLAIMER_TEXT.contains("owner's official repository"));
    }
}
