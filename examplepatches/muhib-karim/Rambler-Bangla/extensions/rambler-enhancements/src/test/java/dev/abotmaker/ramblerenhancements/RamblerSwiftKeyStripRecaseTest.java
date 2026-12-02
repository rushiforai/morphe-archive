package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Covers the Gboard-shaped part of SwiftKey strip re-casing: finding the controller's live candidate
 * list, re-casing every candidate in it and restoring the originals on the third Shift step.
 *
 * <p>Gboard's own obfuscated classes cannot be instantiated off-device, so these tests use small
 * fakes with the same shape (a controller holding a {@code List} of candidates, each candidate
 * holding a display text plus an opaque payload).</p>
 */
public final class RamblerSwiftKeyStripRecaseTest {
    /** Stand-in for Gboard's {@code Candidate}: display text plus an opaque payload field. */
    static final class FakeCandidate {
        CharSequence text;
        Object payload;

        FakeCandidate(String text, Object payload) {
            this.text = text;
            this.payload = payload;
        }
    }

    /** Stand-in for Gboard's candidate controller: the strip list plus a decoy list. */
    static final class FakeController {
        String label = "controller";
        final List<Object> candidates = new ArrayList<Object>();
        final List<Object> decoy = new ArrayList<Object>(Arrays.asList("not a candidate"));
    }

    /** Some builds keep the strip list in a helper object rather than on the controller. */
    static final class FakeHelper {
        final List<Object> shown = new ArrayList<Object>();
    }

    static final class NestedController {
        final FakeHelper helper = new FakeHelper();
        int counter;
    }

    static final class NoListHelper {
        String name = "helper";
    }

    static final class NoListController {
        String label = "x";
        int count = 1;
        final NoListHelper helper = new NoListHelper();
    }

    private static Field textField;
    private static Field payloadField;

    @Before
    public void setUp() throws Exception {
        textField = FakeCandidate.class.getDeclaredField("text");
        textField.setAccessible(true);
        payloadField = FakeCandidate.class.getDeclaredField("payload");
        payloadField.setAccessible(true);
        RamblerSwiftKeyStripRecase.resetForTesting();
    }

    @After
    public void tearDown() {
        RamblerSwiftKeyStripRecase.resetForTesting();
        RamblerSwiftKeyStripCase.resetForTesting();
    }

    @Test
    public void findsTheStripCandidateListAndIgnoresUnrelatedLists() {
        FakeCandidate hello = new FakeCandidate("hello", null);
        FakeController controller = new FakeController();
        controller.candidates.add(hello);
        controller.candidates.add(new FakeCandidate("help", null));

        List<Object> found = RamblerSwiftKeyStripRecase.findCandidateList(
                controller, FakeCandidate.class);

        assertNotNull(found);
        assertEquals(2, found.size());
        assertSame(hello, found.get(0));

        // A controller with no candidate list at all must fail closed.
        assertNull(RamblerSwiftKeyStripRecase.findCandidateList(
                new NestedController(), FakeCandidate.class));
        // A list that holds no candidate is never treated as the strip list.
        assertNull(RamblerSwiftKeyStripRecase.findCandidateList(
                new FakeController(), Integer.class));
    }

    @Test
    public void findsTheCandidateListOneHopAwayOnAHelperObject() {
        FakeCandidate hello = new FakeCandidate("hello", null);
        NestedController controller = new NestedController();
        controller.helper.shown.add(hello);

        List<Object> found = RamblerSwiftKeyStripRecase.findCandidateList(
                controller, FakeCandidate.class);

        assertNotNull(found);
        assertEquals(1, found.size());
        assertSame(hello, found.get(0));
    }

    @Test
    public void titleModeRecasesEveryCandidateAndTagsTheTapPayload() {
        FakeCandidate hello = new FakeCandidate("hello", null);
        FakeCandidate help = new FakeCandidate("help", null);
        FakeCandidate bangla = new FakeCandidate("বাংলা", null);
        FakeCandidate mention = new FakeCandidate("@username", null);
        List<Object> candidates = new ArrayList<Object>(
                Arrays.asList(hello, help, bangla, mention));

        int recased = RamblerSwiftKeyStripRecase.recaseInPlace(
                candidates, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_TITLE, 5, 0);

        assertEquals("both predictions must be re-cased, not just one", 2, recased);
        assertEquals("Hello", hello.text.toString());
        assertEquals("Help", help.text.toString());
        // Non-casable suggestions (Bangla script, @mentions) stay exactly as Gboard produced them.
        assertEquals("বাংলা", bangla.text.toString());
        assertNull(bangla.payload);
        assertEquals("@username", mention.text.toString());
        assertNull(mention.payload);

        RamblerAtMentionStripRuntime.NativeMentionTag tag =
                (RamblerAtMentionStripRuntime.NativeMentionTag) hello.payload;
        assertNotNull(tag);
        assertTrue(tag.stripCase);
        assertEquals("Hello", tag.token);
        assertEquals(5, tag.stripCaseLeftLen);
        assertEquals(0, tag.stripCaseRightLen);
    }

    @Test
    public void upperStepRecasesFromGboardsOriginalWordNotFromTheTitleText() {
        FakeCandidate hello = new FakeCandidate("hello", null);
        List<Object> candidates = new ArrayList<Object>(Arrays.asList(hello));

        RamblerSwiftKeyStripRecase.recaseInPlace(
                candidates, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_TITLE, 5, 0);
        assertEquals("Hello", hello.text.toString());

        // Second Shift tap: UPPER must come from "hello", never from the already re-cased text.
        RamblerSwiftKeyStripRecase.recaseInPlace(
                candidates, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_UPPER, 5, 0);
        assertEquals("HELLO", hello.text.toString());
        assertEquals("HELLO", ((RamblerAtMentionStripRuntime.NativeMentionTag) hello.payload).token);

        // Cycling back to Title must not accumulate transformations either.
        RamblerSwiftKeyStripRecase.recaseInPlace(
                candidates, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_TITLE, 5, 0);
        assertEquals("Hello", hello.text.toString());
    }

    @Test
    public void thirdStepRestoresGboardsOwnTextAndPayload() {
        Object gboardsOwnPayload = new Object();
        FakeCandidate hello = new FakeCandidate("hello", gboardsOwnPayload);
        List<Object> candidates = new ArrayList<Object>(Arrays.asList(hello));

        RamblerSwiftKeyStripRecase.recaseInPlace(
                candidates, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_UPPER, 5, 0);
        assertEquals("HELLO", hello.text.toString());
        assertTrue(RamblerSwiftKeyStripRecase.hasMutations());

        assertEquals(1, RamblerSwiftKeyStripRecase.restoreAll(textField, payloadField));
        assertEquals("hello", hello.text.toString());
        assertSame("Gboard's own payload must be restored, not left as our tag",
                gboardsOwnPayload, hello.payload);
        assertFalse(RamblerSwiftKeyStripRecase.hasMutations());
        assertEquals("restoring twice must be a no-op", 0,
                RamblerSwiftKeyStripRecase.restoreAll(textField, payloadField));
    }

    @Test
    public void findsCandidateTextFieldByProbeSentinel() {
        String sentinel = "ramblerProbe42";
        FakeCandidate probe = new FakeCandidate(sentinel, null);

        Field found = RamblerSwiftKeyStripRecase.findTextField(
                FakeCandidate.class, probe, sentinel);
        assertNotNull(found);
        assertEquals(textField.getDeclaringClass(), found.getDeclaringClass());
        assertEquals(textField.getName(), found.getName());
        assertNull("a probe text that is not stored on the candidate finds nothing",
                RamblerSwiftKeyStripRecase.findTextField(
                        FakeCandidate.class, probe, "different"));
        assertNull(RamblerSwiftKeyStripRecase.findTextField(
                FakeHelper.class, new FakeHelper(), sentinel));
    }

    @Test
    public void controllersWithNoListFieldsShortCircuitAfterFirstInspection() {
        NoListController noList = new NoListController();
        assertNull(RamblerSwiftKeyStripRecase.findCandidateList(noList, FakeCandidate.class));
        assertTrue(RamblerSwiftKeyStripRecase.isKnownNoListControllerForTesting(NoListController.class));
        assertNull(RamblerSwiftKeyStripRecase.findCandidateList(noList, FakeCandidate.class));

        NestedController nested = new NestedController();
        assertNull(RamblerSwiftKeyStripRecase.findCandidateList(nested, FakeCandidate.class));
        assertFalse(RamblerSwiftKeyStripRecase.isKnownNoListControllerForTesting(NestedController.class));
    }
}
