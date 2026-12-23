/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.telegram.misc.ScreenshotPeople.Edit;
import app.hushtelegram.extension.telegram.misc.ScreenshotPeople.Person;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Who gets which number in a picture with the names hidden, and where a line names them (#130). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ScreenshotPeopleTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final long SELF = 100;
    private static final String DOTS = String.valueOf((char) 0x2026);
    private static final String FILLER = String.valueOf((char) 0xFEFF);
    private static final Collection<Person> NOBODY = Collections.emptyList();

    private final ScreenshotPeople people = new ScreenshotPeople(SELF);

    /** [text] with each named place as its label, the way a row's copy reads. */
    private static String after(String text, List<Edit> edits) {
        StringBuilder out = new StringBuilder(text);
        for (int i = edits.size() - 1; i >= 0; i--) out.replace(edits.get(i).start, edits.get(i).end, edits.get(i).person.label());
        return out.toString();
    }

    private String named(String text, Person... here) {
        return after(text, people.edits(text, Arrays.asList(here), null));
    }

    @Test public void numbersGoInTheOrderPeopleTurnUpAndStick() {
        Person ann = people.person(1, "Ann Lee", false);
        Person bob = people.person(2, "Bob", false);
        assertEquals("Person 1", ann.label());
        assertEquals("Person 2", bob.label());
        assertSame(ann, people.person(1, "Ann Lee", false));
        assertSame("a new name on the same account", ann, people.person(1, "Annie", false));
        assertEquals("Person 3", people.person(3, "Cy", false).label());
    }

    @Test public void theAccountIsMeByIdOrByItsOwnMessage() {
        assertEquals("Me", people.person(SELF, "Matt P", false).label());
        assertEquals("Me", people.person(7, "Other name", true).label());
        assertEquals("the first other person is still Person 1", "Person 1", people.person(1, "Ann", false).label());
    }

    @Test public void aForwardFromSomeoneWhoHidesTheirAccountIsThePersonOfThatName() {
        Person hidden = people.person(0, "Ann Lee", false);
        assertSame("the same name with an ID later on", hidden, people.person(1, "Ann Lee", false));
        assertSame(hidden, people.person(1, null, false));
        assertNotSame("two accounts can share a name", hidden, people.person(2, "Ann Lee", false));
        assertNull(people.person(0, null, false));
        assertNull(people.person(0, "  ", false));
    }

    @Test public void aNameByItselfAWholeLineLongBecomesTheLabel() {
        Person ann = people.person(1, "Ann Lee", false);
        assertEquals("Person 1", named("Ann Lee", ann));
        assertEquals("Person 1", named("Ann Lee"));
        assertEquals("nobody's name", "Annex", named("Annex", ann));
        assertEquals("", named("", ann));
    }

    @Test public void aNameCutShortCountsHoweverLittleIsLeftForTheRowsOwnPeople() {
        Person ann = people.person(1, "Ann Lee", false);
        assertEquals("Person 1", named("A" + DOTS, ann));
        assertEquals("Person 1", named("Ann L" + DOTS + FILLER + FILLER, ann));
        // For anyone else two letters are too few to go by.
        assertEquals("An" + DOTS, named("An" + DOTS));
        assertEquals("Person 1", named("Ann" + DOTS));
    }

    @Test public void aNameInsideALineIsSwappedInPlace() {
        Person ann = people.person(1, "Ann", false);
        Person bob = people.person(2, "Bob Ray", false);
        assertEquals("Forwarded from Person 1", named("Forwarded from Ann", ann));
        assertEquals("Person 1, 10:30 PM", named("Ann, 10:30 PM", ann));
        assertEquals("Person 1" + ", 10:30 PM", named("An" + DOTS + ", 10:30 PM", ann));
        assertEquals("Person 1 and Person 2", named("Ann and Bob Ray", ann, bob));
        assertEquals("not inside another word", "Annual", named("Annual", ann));
        // One word is too common to swap when the row isn't about them, a full name isn't.
        assertEquals("Forwarded from Ann", named("Forwarded from Ann", bob));
        assertEquals("From Person 2", named("From Bob Ray", ann));
    }

    @Test public void aLongerNameWinsOverAShorterOneInsideIt() {
        Person ann = people.person(1, "Ann", false);
        Person annLee = people.person(2, "Ann Lee", false);
        assertEquals("From Person 2", named("From Ann Lee", ann, annLee));
    }

    @Test public void directionMarksAndLineBreaksDontHideAName() {
        char mark = 0x200E;
        Person ann = people.person(1, "Ann\nLee", false);
        assertEquals("Person 1", named(mark + "Ann Lee" + mark, ann));
    }

    @Test public void theStartOfTheQuotedTextIsLeftToTheCanvas() {
        Person ann = people.person(1, "Ann", false);
        String quoted = "Ann is late again, isn't she";
        assertTrue(people.edits("Ann is late" + DOTS, Collections.singletonList(ann), quoted).isEmpty());
        assertEquals("the title over it isn't the quote", 1, people.edits("Ann", Collections.singletonList(ann), quoted).size());
        assertEquals("another text", 1, people.edits("Reply to Ann", Collections.singletonList(ann), quoted).size());
    }

    @Test public void aMessagesOwnTextMentionsSomeoneByFullNameOnly() {
        people.person(1, "Ann Lee", false);
        people.person(2, "Will", false);
        String text = "I think Ann Lee will come, and Will too";
        List<int[]> mentions = people.mentions(text);
        assertEquals(1, mentions.size());
        assertEquals("Ann Lee", text.substring(mentions.get(0)[0], mentions.get(0)[1]));
        assertEquals("a text that is a name", 1, people.mentions("Will").size());
    }

    @Test public void someoneNothingExplainsStillGetsANumber() {
        Person ann = people.person(1, "Ann Lee", false);
        assertSame(ann, people.stranger("Ann Lee"));
        assertEquals("Person 2", people.stranger("Someone").label());
        assertSame(people.stranger("Someone"), people.person(9, "Someone", false));
        assertNull(people.stranger("  "));
        assertTrue(people.edits(null, NOBODY, null).isEmpty());
    }
}
