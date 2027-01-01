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
package me.toidicakhia.extension.locket.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LocketWidgetActionsTest {
    private final Object unchanged = new Object();
    private final InMemorySharedPreferences prefs = new InMemorySharedPreferences();

    public static class View {
        public String a = "moment1";
    }

    public static class Presentation {
        public View a = new View();
        public String g;
    }

    @BeforeEach
    public void setUp() throws Exception {
        bind(prefs);
        LocketSettings.markWidgetFriendsPatchApplied();
        LocketSettings.WIDGET_FRIENDS.set(prefs, true);
        LocketSettings.WIDGET_FRIEND_IDS.set(prefs, "ann,bob");
        LocketSettings.WIDGET_FRIENDS_CHANGED.set(prefs, false);
    }

    @AfterEach
    public void tearDown() throws Exception {
        bind(null);
        LocketSettings.unmarkApplied("widgetFriends");
    }

    private static void bind(InMemorySharedPreferences value) throws Exception {
        for (String name : new String[] {"appContext", "cachedPreferences"}) {
            ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
            field.set(null, "cachedPreferences".equals(name) ? value : null);
        }
    }

    private static HashMap<Object, Object> widgetPayload() {
        HashMap<Object, Object> data = new HashMap<>();
        data.put("should_count_missed_moments", true);
        data.put("sync_token", "old");
        return data;
    }

    @Test
    public void asksForChosenFriendsAndDropsTheTokenOnlyAfterAChange() {
        LinkedHashSet<String> friends = new LinkedHashSet<>(Arrays.asList("ann", "bob"));
        Map<Object, Object> same = LocketWidgetFriends.narrow(widgetPayload(), friends, false);
        assertEquals(Arrays.asList("ann", "bob"), same.get("users"));
        assertEquals("old", same.get("sync_token"));
        assertFalse(LocketWidgetFriends.narrow(widgetPayload(), friends, true).containsKey("sync_token"));
    }

    @Test
    public void keepsThePhotoWhenSomeoneElsePosts() {
        Object request = new Object();
        Object changed = new Object();
        LocketWidgetFriends.request(widgetPayload(), request);
        assertSame(changed, LocketWidgetFriends.result(changed, "ann", request, unchanged));
        assertSame(unchanged, LocketWidgetFriends.result(changed, "carl", request, unchanged));
        assertSame(unchanged, LocketWidgetFriends.result(changed, null, request, unchanged));
    }

    @Test
    public void streakRequestsAndAnEmptySelectionStayStock() {
        Object request = new Object();
        Object changed = new Object();
        HashMap<Object, Object> streak = new HashMap<>();
        streak.put("fetch_streak", true);
        assertSame(streak, LocketWidgetFriends.request(streak, request));
        assertSame(changed, LocketWidgetFriends.result(changed, "carl", request, unchanged));

        LocketSettings.WIDGET_FRIEND_IDS.set(prefs, "");
        HashMap<Object, Object> data = widgetPayload();
        assertSame(data, LocketWidgetFriends.request(data, request));
        assertSame(changed, LocketWidgetFriends.result(changed, "carl", request, unchanged));
    }

    @Test
    public void turningTheFilterOffAsksAgainOnce() {
        LocketSettings.WIDGET_FRIEND_IDS.set(prefs, "");
        LocketSettings.WIDGET_FRIENDS_CHANGED.set(prefs, true);
        Object request = new Object();
        Object changed = new Object();
        Map<?, ?> sent = (Map<?, ?>) LocketWidgetFriends.request(widgetPayload(), request);
        assertFalse(sent.containsKey("sync_token"));
        assertFalse(sent.containsKey("users"));
        assertSame(changed, LocketWidgetFriends.result(changed, "carl", request, unchanged));
        assertFalse(LocketSettings.WIDGET_FRIENDS_CHANGED.get());
    }

    @Test
    public void heartTargetsTheShownLocketOnly() throws Exception {
        Presentation shown = new Presentation();
        assertEquals("moment1", LocketWidgetTap.momentOf(shown));
        shown.g = "December Rewind";
        assertNull(LocketWidgetTap.momentOf(shown));
        Presentation empty = new Presentation();
        empty.a = null;
        assertNull(LocketWidgetTap.momentOf(empty));

        JSONObject data = new JSONObject(LocketWidgetTap.heartBody("moment1", false)).getJSONObject("data");
        assertFalse(data.has("from_memory"));
        assertTrue(new JSONObject(LocketWidgetTap.heartBody("moment1", true)).getJSONObject("data")
                .getBoolean("from_memory"));
        assertEquals("moment1", data.getString("moment_uid"));
        assertEquals("\uD83D\uDC9B", data.getString("reaction"));
    }

    @Test
    public void heartIsReportedSentOnlyWhenAccepted() throws Exception {
        assertTrue(LocketWidgetTap.accepted(new JSONObject("{\"result\":{\"status\":200}}")));
        assertFalse(LocketWidgetTap.accepted(new JSONObject("{\"result\":{\"status\":403}}")));
        assertFalse(LocketWidgetTap.accepted(new JSONObject("{\"error\":{\"status\":\"UNAUTHENTICATED\"}}")));
        assertFalse(LocketWidgetTap.accepted(null));
    }
}
