package me.toidicakhia.extension.locket.friends;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.MonthDay;
import java.util.Arrays;
import java.util.Collections;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketFriendBirthdaysTest {
    private static final String PATCH = "friendBirthdayTracker";
    private static final String CAKE = "\uD83C\uDF82";

    private final Friend alice = new Friend("alice");
    private final Friend otherAlice = new Friend("other-alice");
    private final InMemorySharedPreferences prefs = new InMemorySharedPreferences();
    private ReflectField preferences;
    private Object previousPreferences;
    private ReflectField pauseOverride;
    private Object previousPauseOverride;

    @BeforeEach
    void setUp() throws ReflectiveOperationException {
        preferences = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        previousPreferences = preferences.get(null);
        preferences.set(null, prefs);
        pauseOverride = Reflect.declaredField(LocketSettings.class, "pausedOverrideForTest");
        previousPauseOverride = pauseOverride.get(null);
        pauseOverride.set(null, false);
        LocketSettings.markFriendBirthdayTrackerPatchApplied();
        LocketFriendRows.onFriends(Arrays.asList(alice, otherAlice));
    }

    @AfterEach
    void tearDown() throws ReflectiveOperationException {
        LocketFriendRows.onFriends(Collections.emptyList());
        LocketSettings.unmarkApplied(PATCH);
        LocketSettings.unmarkApplied("friendRowInfo");
        pauseOverride.set(null, previousPauseOverride);
        preferences.set(null, previousPreferences);
    }

    @Test
    void storesMonthAndDayByUidAndRemovesOnlyThatFriendsBirthday() {
        assertTrue(LocketFriendBirthdays.save(null, alice.a, MonthDay.of(2, 29)));
        assertTrue(LocketFriendBirthdays.save(null, otherAlice.a, MonthDay.of(1, 2)));
        assertEquals(MonthDay.of(2, 29), LocketFriendBirthdays.birthday(alice.a));
        assertEquals(MonthDay.of(1, 2), LocketFriendBirthdays.birthday(otherAlice.a));

        assertTrue(LocketFriendBirthdays.save(null, alice.a, MonthDay.of(4, 30)));
        assertEquals(MonthDay.of(4, 30), LocketFriendBirthdays.birthday(alice.a));
        assertTrue(LocketFriendBirthdays.save(null, alice.a, null));
        assertNull(LocketFriendBirthdays.birthday(alice.a));
        assertEquals(MonthDay.of(1, 2), LocketFriendBirthdays.birthday(otherAlice.a));
    }

    @Test
    void matchesCalendarDayExactlyIncludingLeapDay() {
        MonthDay birthday = MonthDay.of(2, 29);
        LocalDate leapDay = LocalDate.of(2028, 2, 29);
        assertEquals(CAKE, LocketFriendBirthdays.badgeOverride(birthday, null, leapDay));
        assertEquals(CAKE + " Joined recently",
                LocketFriendBirthdays.badgeOverride(birthday, "Joined recently", leapDay));
        assertNull(LocketFriendBirthdays.badgeOverride(birthday, null, leapDay.minusDays(1)));
        assertNull(LocketFriendBirthdays.badgeOverride(birthday, null, leapDay.plusDays(1)));
        assertNull(LocketFriendBirthdays.badgeOverride(birthday, null, LocalDate.of(2029, 2, 28)));
        assertNull(LocketFriendBirthdays.badgeOverride(birthday, null, LocalDate.of(2029, 3, 1)));
    }

    @Test
    void sharedRowAddsCakeOnlyForTheBirthdayFriendAndKeepsStockText() {
        LocketFriendBirthdays.save(null, alice.a, MonthDay.now());
        assertEquals(CAKE, LocketFriendRows.subtitle(alice, null));
        String subtitle = LocketFriendRows.subtitle(alice, "Existing subtitle");
        assertEquals(CAKE + " Existing subtitle", subtitle);
        assertEquals(subtitle, LocketFriendRows.subtitle(alice, subtitle));
        assertEquals("Existing subtitle", LocketFriendRows.subtitle(otherAlice, "Existing subtitle"));
        assertEquals(CAKE + " Stock subtitle", LocketFriendRows.subtitle(otherAlice, CAKE + " Stock subtitle"));
    }

    @Test
    void birthdayBadgeKeepsTheFriendInfoSubtitle() {
        LocketSettings.markApplied("friendRowInfo");
        LocketFriendBirthdays.save(null, alice.a, MonthDay.now());
        assertEquals(CAKE + " UID:alice", LocketFriendRows.subtitle(alice, null));
        assertEquals("UID:other-alice", LocketFriendRows.subtitle(otherAlice, null));
    }

    @Test
    void invalidSavedDatesDoNotProduceBadgesAndCanBeReplaced() {
        String key = "locket_extra_friend_birthday." + alice.a;
        prefs.edit().putString(key, "--02-30").apply();
        assertNull(LocketFriendRows.subtitle(alice, null));
        prefs.edit().putInt(key, 229).apply();
        assertNull(LocketFriendRows.subtitle(alice, null));

        assertTrue(LocketFriendBirthdays.save(null, alice.a, MonthDay.now()));
        assertEquals(CAKE, LocketFriendRows.subtitle(alice, null));
        assertTrue(LocketFriendBirthdays.save(null, alice.a, null));
        assertNull(LocketFriendRows.subtitle(alice, null));
    }

    @Test
    void ignoresNonFriendsPauseAndMissingPatch() throws ReflectiveOperationException {
        MonthDay today = MonthDay.now();
        assertFalse(LocketFriendBirthdays.save(null, "unknown", today));
        assertTrue(LocketFriendBirthdays.save(null, alice.a, today));
        LocketFriendRows.onFriends(Collections.singletonList(otherAlice));
        assertNull(LocketFriendRows.subtitle(alice, null));

        LocketFriendRows.onFriends(Collections.singletonList(alice));
        pauseOverride.set(null, true);
        assertNull(LocketFriendRows.subtitle(alice, null));
        assertFalse(LocketFriendBirthdays.save(null, alice.a, null));
        pauseOverride.set(null, false);

        LocketSettings.unmarkApplied(PATCH);
        assertNull(LocketFriendRows.subtitle(alice, null));
        assertEquals(today, LocketFriendBirthdays.birthday(alice.a));
    }

    public static final class Friend {
        public final String a;
        public final String b = "Alice";

        Friend(String uid) {
            a = uid;
        }
    }
}
