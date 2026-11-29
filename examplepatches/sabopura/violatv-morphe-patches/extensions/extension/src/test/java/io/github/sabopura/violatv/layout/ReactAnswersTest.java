package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import io.github.sabopura.violatv.core.Applied;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** React Native's shared hooks: an answer goes through each feature the patch put in, and only those. */
public class ReactAnswersTest {
    /** Following's sections with Continue Watching in them, and Turbo's button with an offer open to you. */
    private static final String BOTH = "[{\"data\":{\"user\":{\"followedLiveUsers\":{\"edges\":[]},"
            + "\"viewedVideos\":{\"edges\":[{\"node\":{\"id\":\"v\"}}]}}}},"
            + "{\"data\":{\"subscriptionProduct\":{\"offers\":[{\"eligibility\":{\"isEligible\":true}}]}},"
            + "\"extensions\":{\"operationName\":\"TurboUpsellButton\"}}]";
    private MockedStatic<Applied> ledger;

    @Before
    public void setUp() throws ReflectiveOperationException {
        reset();
        ledger = mockStatic(Applied.class);
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        ledger.close();
        reset();
    }

    private static void reset() throws ReflectiveOperationException {
        Switches.reset();
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        // The ledger is read once per process; each test reads its own.
        Field patched = HomeTabs.class.getDeclaredField("patched");
        patched.setAccessible(true);
        patched.set(null, null);
    }

    private void patchedWith(String... features) {
        StringBuilder applied = new StringBuilder();
        for (String feature : features) applied.append(applied.length() == 0 ? "" : ",").append('"').append(feature).append("\":[]");
        ledger.when(Applied::json).thenReturn("{\"twitch\":\"32.2.0\",\"applied\":{" + applied + "},\"skipped\":{}}");
    }

    private static byte[] body() {
        return BOTH.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    public void anAnswerGoesThroughEachFeatureThatIsIn() {
        patchedWith("core.rn_answers", "interface.hide_home_sections", "interface.upsells");
        Switches.set(Features.INTERFACE_HIDE_HOME_SECTIONS, true);
        Switches.set(Features.INTERFACE_UPSELLS, true);
        String changed = new String(ReactAnswers.response(body()), StandardCharsets.UTF_8);
        assertTrue(changed.contains("\"viewedVideos\":{\"edges\":[]}"));
        assertTrue(changed.contains("\"isEligible\":false"));
    }

    @Test
    public void featuresThePatchLeftOutChangeNothing() {
        patchedWith("core.rn_answers");
        Switches.set(Features.INTERFACE_HIDE_HOME_SECTIONS, true);
        Switches.set(Features.INTERFACE_UPSELLS, true);
        byte[] body = body();
        assertSame(body, ReactAnswers.response(body));
    }

    @Test
    public void aFailureHereLeavesTheAnswerAsItCame() {
        try (MockedStatic<HomeTabs> tabs = mockStatic(HomeTabs.class, CALLS_REAL_METHODS)) {
            tabs.when(() -> HomeTabs.applied(anyInt())).thenThrow(new IllegalStateException("no ledger"));
            byte[] body = body();
            assertSame(body, ReactAnswers.response(body));
        }
        assertTrue(Guard.failed(Features.CORE_RN_ANSWERS));
        assertFalse(Guard.failed(Features.INTERFACE_UPSELLS));
    }
}
