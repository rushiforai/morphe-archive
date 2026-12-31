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
package me.toidicakhia.extension.locket.history;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LocketHistoryScrapbookTest {
    @Test
    void groupsByDeviceMonthAcrossYearBoundaryAndSortsEachMonth() {
        LocketHistoryMoment december = moment("1", "2026-01-01T07:59:59Z");
        LocketHistoryMoment january = moment("2", "2026-01-01T08:00:00Z");
        LocketHistoryMoment januaryLater = moment("3", "2026-01-02T08:00:00Z");
        LocketHistoryMoment undated = moment("4", "1970-01-01T00:00:00Z");
        Map<YearMonth, List<LocketHistoryMoment>> months = LocketHistoryScrapbook.groupByMonth(
                List.of(januaryLater, december, january, january, undated), ZoneId.of("America/Los_Angeles"));

        YearMonth jan = YearMonth.of(2026, 1);
        YearMonth dec = YearMonth.of(2025, 12);
        assertEquals(List.of(jan, dec), new ArrayList<>(months.keySet()));
        assertEquals(List.of(january, januaryLater), months.get(jan));
        assertEquals(List.of(december), months.get(dec));
    }

    @Test
    void htmlKeepsCaptionsAndUnavailableMomentsInASelfContainedDocument() throws IOException {
        Instant date = Instant.parse("2026-01-15T00:00:00Z");
        LocketHistoryMoment video = new LocketHistoryMoment("1", "", "", "", "",
                "<img src=\"https://example.org\">&' Việt", "Overlay", date.getEpochSecond(), true, true);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LocketScrapbookDocument.writeHtml(output, "January 2026", List.of(video),
                DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneId.of("UTC")), Locale.ENGLISH, Map.of(), null);

        String document = output.toString(StandardCharsets.UTF_8);
        assertTrue(document.startsWith("<!doctype html>"));
        assertTrue(document.contains("default-src 'none'; img-src data:; media-src data:"));
        assertTrue(document.contains("&lt;img src=&quot;https://example.org&quot;&gt;&amp;&#39; Việt"));
        assertTrue(document.contains("<p dir=\"auto\">Overlay</p>"));
        assertTrue(document.contains("Media unavailable"));
        assertTrue(document.contains("Video unavailable offline"));
        assertFalse(document.contains("<img src=\"https://example.org\">"));
        assertTrue(document.endsWith("</main></body></html>\n"));
    }

    private static LocketHistoryMoment moment(String uid, String timestamp) {
        return new LocketHistoryMoment(uid, "", "", "", "", "", "",
                Instant.parse(timestamp).getEpochSecond(), false, false);
    }
}
