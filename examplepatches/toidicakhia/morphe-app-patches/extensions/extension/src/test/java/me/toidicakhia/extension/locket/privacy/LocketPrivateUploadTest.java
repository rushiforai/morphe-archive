package me.toidicakhia.extension.locket.privacy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class LocketPrivateUploadTest {
    public static final class Person {
        public final String a;

        public Person(String id, String first, String last, String photo) {
            a = id;
        }
    }

    private static final List<String> ONLY_ME = Collections.singletonList(LocketPrivateUpload.ONLY_ME);

    @AfterEach
    void reset() {
        LocketSettings.unmarkApplied("privateUpload");
    }

    private static Set<String> set(String... ids) {
        return new LinkedHashSet<>(Arrays.asList(ids));
    }

    @Test
    void onlyMeUploadHasNoRecipientsAndIsSelfOnly() {
        boolean self = LocketPrivateUpload.selfOnly(ONLY_ME, false);
        assertTrue(self);
        assertFalse(LocketPrivateUpload.sentToAll(ONLY_ME, self, true));
        assertTrue(LocketPrivateUpload.recipients(ONLY_ME).isEmpty());
    }

    @Test
    void placeholderNeverLeaksEvenNextToRealPeople() {
        List<String> mixed = Arrays.asList("friend", LocketPrivateUpload.ONLY_ME);
        assertTrue(LocketPrivateUpload.selfOnly(mixed, false));
        assertTrue(LocketPrivateUpload.recipients(mixed).isEmpty());
    }

    @Test
    void ordinaryUploadsAreUntouched() {
        List<String> friends = Arrays.asList("x", "y");
        assertFalse(LocketPrivateUpload.selfOnly(friends, false));
        assertSame(friends, LocketPrivateUpload.recipients(friends));
        assertTrue(LocketPrivateUpload.sentToAll(Collections.emptyList(), false, true));
        assertFalse(LocketPrivateUpload.sentToAll(friends, false, false));
    }

    @Test
    void lastTapWinsBetweenOnlyMeAndPeople() {
        assertEquals(set(LocketPrivateUpload.ONLY_ME),
                LocketPrivateUpload.normalizeSelection(set("x", "y", LocketPrivateUpload.ONLY_ME)));
        assertEquals(set("x"), LocketPrivateUpload.normalizeSelection(set(LocketPrivateUpload.ONLY_ME, "x")));
        Set<String> people = set("x", "y");
        assertSame(people, LocketPrivateUpload.normalizeSelection(people));
    }

    @Test
    void tileIsAddedOnceAndNotCountedAsAFriend() {
        LocketSettings.markApplied("privateUpload");
        List<Object> people = new ArrayList<>();
        for (int i = 0; i < 41; i++) {
            people.add(new Person("p" + i, "", "", null));
        }
        List<?> once = LocketPrivateUpload.addTile(people);
        List<?> twice = LocketPrivateUpload.addTile(once);
        assertEquals(42, once.size());
        assertEquals(42, twice.size());
        assertEquals(LocketPrivateUpload.ONLY_ME, ((Person) twice.get(0)).a);
        assertEquals(41, LocketPrivateUpload.friendCount(42));
        assertEquals(41, LocketPrivateUpload.friendCount(41));
    }

    @Test
    void tileDisappearsWhenThePatchIsOff() {
        List<Object> people = new ArrayList<>();
        people.add(new Person(LocketPrivateUpload.ONLY_ME, "", "", null));
        people.add(new Person("p", "", "", null));
        assertEquals(1, LocketPrivateUpload.addTile(people).size());
    }
}
