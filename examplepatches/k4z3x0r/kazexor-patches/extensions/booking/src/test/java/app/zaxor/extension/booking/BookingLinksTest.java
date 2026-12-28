// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.booking;

import app.zaxor.aurora.AuroraI18n;
import org.junit.Test;
import static org.junit.Assert.*;

public class BookingLinksTest {
    @Test public void corruptedSettingsNeverEnableFeaturesOrPreventRecovery() {
        for (Object stored : new Object[]{null, "invalid", -1, 128, 129, 0, 2, 127, 255, 256, 257}) {
            android.content.SharedPreferences prefs = (android.content.SharedPreferences)
                    java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),
                            new Class<?>[]{android.content.SharedPreferences.class}, (proxy, method, args) -> {
                                assertEquals("getInt", method.getName());
                                assertEquals("enabled", args[0]);
                                assertEquals(0, args[1]);
                                return stored == null ? args[1] : (Integer) stored;
                            });
            int expected = stored instanceof Integer && (Integer) stored >= 0 && (Integer) stored <= 255
                    ? (Integer) stored : 0;
            assertEquals(expected, BookingHooks.readEnabled(prefs));
        }
    }

    @Test public void recentLimitRestoresIndependentlyAndNeverExpandsTheHostList() throws Exception {
        java.lang.reflect.Field applied = BookingHooks.class.getDeclaredField("applied");
        java.lang.reflect.Field enabled = BookingHooks.class.getDeclaredField("enabled");
        java.lang.reflect.Field limit = BookingHooks.class.getDeclaredField("cardLimit");
        applied.setAccessible(true);
        enabled.setAccessible(true);
        limit.setAccessible(true);
        int selection = applied.getInt(null), saved = enabled.getInt(null), previous = limit.getInt(null);
        try {
            for (Object stored : new Object[]{null, "9", -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, Integer.MAX_VALUE}) {
                android.content.SharedPreferences prefs = (android.content.SharedPreferences)
                        java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),
                                new Class<?>[]{android.content.SharedPreferences.class}, (proxy, method, args) -> {
                                    assertEquals("getInt", method.getName());
                                    assertEquals("card_limit", args[0]);
                                    assertEquals(3, args[1]);
                                    return stored == null ? args[1] : (Integer) stored;
                                });
                int expected = stored instanceof Integer && (Integer) stored > 0 && (Integer) stored < 10
                        ? (Integer) stored : 3;
                limit.setInt(null, BookingHooks.readLimit(prefs));
                enabled.setInt(null, BookingHooks.CARDS);
                applied.setInt(null, 0);
                assertEquals(10, BookingHooks.cardCount(10));
                applied.setInt(null, BookingHooks.CARDS);
                for (int size = 0; size <= 11; size++) {
                    assertEquals(Math.min(size, expected), BookingHooks.cardCount(size));
                }
                enabled.setInt(null, 0);
                assertEquals(10, BookingHooks.cardCount(10));
                enabled.setInt(null, BookingHooks.CARDS);
                assertEquals(expected, BookingHooks.cardCount(10));
            }
        } finally {
            applied.setInt(null, selection);
            enabled.setInt(null, saved);
            limit.setInt(null, previous);
        }
    }

    private static final String BASE = "https://www.booking.com/app_link/hotel/vn/sample.html";

    @Test public void bothRoutesPreserveUnrelatedFieldsAndFragment() {
        for (String path : new String[]{BASE, BASE.replace("app_link/", "")}) {
            String url = path + "?aid=1&check%69n=x&checkout=y&req_age=4&age=4&age=0&room1=A%2C4&room2=A%2C7&room12=A"
                    + "&app_hotel_id=1&no_rooms=2&req_adults=2&req_children=1&group_children=1&group_adults=2"
                    + "&label=a%26age%3D4+z#map";
            assertSame(url, BookingLinks.property(url, false));
            assertEquals(path + "?aid=1&app_hotel_id=1&label=a%26age%3D4+z#map", BookingLinks.property(url, true));
        }
        assertEquals(BASE + "#reviews", BookingLinks.property(BASE + "?age=5#reviews", true));
    }

    @Test public void emptyQuerySegmentsAndRepeatedOpaqueValuesKeepTheirOrder() {
        String original = BASE + "?&age=1&&label=a%26b&room1=A&label=b+z&#details";
        String expected = BASE + "?&&label=a%26b&label=b+z&#details";
        assertEquals(expected, BookingLinks.property(original, true));
        assertSame(expected, BookingLinks.property(expected, true));
        assertEquals(BASE + "?", BookingLinks.property(BASE + "?age=1&", true));
    }

    @Test public void unrelatedOrInvalidLinksStayUntouched() {
        for (String raw : new String[]{null, "", BASE + "?checkin=%XZ", "https://booking.com/s/abc?age=5",
                "https://booking.com/payment?age=5", "https://user@booking.com/hotel/x?age=3",
                "https://booking.com.fake.org/hotel/x?age=3", "https://notbooking.com/hotel/x?age=3",
                BASE + "?label=x%26age%3D4", BASE + "#?checkin=x"}) assertSame(raw, BookingLinks.property(raw, true));
    }

    @Test public void flightPreservesOpaqueUrlAndFallsBackForUnexpectedText() {
        String link = "https://flights.booking.com/a?x=y%20z&from=x#details";
        assertEquals(link, BookingLinks.flight("Xem chuyến bay " + link, true));
        for (String raw : new String[]{null, "", "hello", "intro http://example.org", "intro https://%ZZ", "intro content://a"}) {
            assertSame(raw, BookingLinks.flight(raw, true));
        }
        assertEquals("Offer " + link, BookingLinks.flight("Offer " + link, false));
    }

    @Test public void attractionScheduleIsScopedToTheSharedProduct() {
        String page = "https://www.booking.com/attractions/vn/sample.html";
        String url = page + "?lang=vi&d%61te=x&date=y&timeslot=42&label=a%26date%3Dx&age=2#info";
        assertSame(url, BookingLinks.attraction(url, false));
        assertSame(url, BookingHooks.attraction(url));
        assertSame(url, BookingLinks.property(url, true));
        assertEquals(page + "?lang=vi&label=a%26date%3Dx&age=2#info", BookingLinks.attraction(url, true));
        assertEquals(page, BookingLinks.attraction(page + "?timeslot=x&date=y", true));
        for (String raw : new String[]{null, BASE + "?date=x", page + "?date=%XZ", page + "?lang=en",
                url.replace("www.booking.com", "www.booking.com.example"), url.replace("https:", "http:"),
                url.replace("vn/sample.html", "reservation/abc")}) assertSame(raw, BookingLinks.attraction(raw, true));
    }

    @Test public void omittedPatchesRemainInactive() {
        assertFalse(BookingHooks.spaceStay());
        assertFalse(BookingHooks.spaceRental());
        assertFalse(BookingHooks.reduceMotion());
        assertEquals(10, BookingHooks.cardCount(10));
        assertEquals("Offer https://flights.booking.com", BookingHooks.flight("Offer https://flights.booking.com"));
    }

    @Test public void searchUsesTranslatedEnglishAndVietnameseText() {
        assertTrue(BookingPatchFeature.ATTRACTION.matches("tham quan", "観光スポット"));
        assertTrue(BookingPatchFeature.ATTRACTION.matches("slot", "観光スポット"));
        assertTrue(BookingPatchFeature.ATTRACTION.matches("観光", "観光スポット"));
        assertFalse(BookingPatchFeature.LINK.matches("tham quan", "フライト"));
    }

    @Test public void everySelectionIntersectsWithSavedSettings() throws Exception {
        java.lang.reflect.Field selected = BookingHooks.class.getDeclaredField("applied");
        java.lang.reflect.Field saved = BookingHooks.class.getDeclaredField("enabled");
        java.lang.reflect.Method active = BookingHooks.class.getDeclaredMethod("active", int.class);
        selected.setAccessible(true);
        saved.setAccessible(true);
        active.setAccessible(true);
        int originalSelection = selected.getInt(null), originalSaved = saved.getInt(null);
        BookingPatchFeature[] features = BookingPatchFeature.values();
        int mask = 0;
        for (BookingPatchFeature feature : features) {
            assertEquals(1, Integer.bitCount(feature.bit));
            assertEquals(0, mask & feature.bit);
            mask |= feature.bit;
        }
        assertEquals(255, mask);
        String flight = "Offer https://flights.booking.com";
        String page = "https://www.booking.com/attractions/vn/a.html";
        String language = AuroraI18n.getActiveLanguageMode();
        try {
            AuroraI18n.syncActiveLanguageMode("vi");
            selected.setInt(null, BookingHooks.LOADING);
            saved.setInt(null, BookingHooks.LOADING);
            assertEquals("Đang tải…", BookingHooks.loading(null));
            assertEquals("Đang tải…", BookingHooks.loading("\u00a0\u2003"));
            CharSequence rich = new StringBuilder("  Đang xử lý  ");
            assertSame(rich, BookingHooks.loading(rich));
            AuroraI18n.syncActiveLanguageMode("en");
            for (int selection = 1; selection <= mask; selection += 2) {
                selected.setInt(null, selection);
                for (int settings = 0; settings <= mask; settings++) {
                    saved.setInt(null, settings);
                    int effective = selection & settings;
                    for (BookingPatchFeature feature : features) {
                        assertEquals((effective & feature.bit) != 0, active.invoke(null, feature.bit));
                    }
                    assertEquals((effective & BookingHooks.CARDS) == 0 ? 10 : 3, BookingHooks.cardCount(10));
                    assertEquals(1, BookingHooks.cardCount(1));
                    assertEquals((effective & BookingHooks.FLIGHT) == 0 ? flight : "https://flights.booking.com",
                            BookingHooks.flight(flight));
                    assertEquals((effective & BookingHooks.ATTRACTION) == 0 ? page + "?date=x" : page,
                            BookingHooks.attraction(page + "?date=x"));
                    assertEquals((effective & BookingHooks.LOADING) == 0 ? " " : "Loading…", BookingHooks.loading(" "));
                    assertEquals("Waiting", BookingHooks.loading("Waiting"));
                }
            }
        } finally {
            AuroraI18n.syncActiveLanguageMode(language);
            selected.setInt(null, originalSelection);
            saved.setInt(null, originalSaved);
        }
    }

    @Test public void unexpectedDomainsAndOversizePayloadsArePreserved() {
        String flight = "https://flights.booking.com/path?q=one%20two#info";
        assertEquals(flight, BookingLinks.flight("Offer\n" + flight, true));
        for (String url : new String[]{"https://evil.example/", "https://booking.com:81/a",
                "https://user@booking.com/a", "https://booking.com.evil.example/a", "https://booking.com:/a"}) {
            String text = "Offer " + url;
            assertSame(text, BookingLinks.flight(text, true));
        }
        assertEquals(BASE, BookingLinks.property(BASE + "?AGE=2&Room2=1&CHECK%49N=x", true));
        String huge = BASE + "?age=1&x=" + new String(new char[33000]).replace('\0', 'x');
        assertSame(huge, BookingLinks.property(huge, true));
        assertFalse(BookingPatchFeature.STAY.matches(huge, null));
        assertTrue(BookingPatchFeature.STAY.matches(null, null));
        assertEquals(0, BookingHooks.readEnabled(null));
        assertEquals(3, BookingHooks.readLimit(null));
    }
}
