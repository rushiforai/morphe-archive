package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.ads.StitchedAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** GQL as the player features ask it: one variable, the answer's data, a failure for a dead network, all on the main thread. */
public class GqlTest {
    private static final int FEATURE = Features.PLAYBACK_CLIP_DOWNLOAD;
    private final List<String> got = new ArrayList<>();
    private final Executor io = Gql.io;
    private final Executor main = Gql.main;

    @Before
    public void setUp() {
        Switches.reset();
        Gql.io = Runnable::run;
        Gql.main = Runnable::run;
    }

    @After
    public void tearDown() {
        Gql.io = io;
        Gql.main = main;
        Switches.reset();
    }

    @Test
    public void theQueryGoesWithItsVariableAndTheDataComesBack() throws Exception {
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(eq(StitchedAds.GQL), anyString(), eq(Gql.MOST_BYTES))).thenAnswer(call -> {
                JSONObject body = new JSONObject((String) call.getArgument(1));
                got.add(body.getString("query") + " " + body.getJSONObject("variables").getString("slug"));
                return "{\"data\":{\"clip\":{\"title\":\"Nice shot\"}}}";
            });
            Gql.ask(FEATURE, "query($slug: ID!) { clip(slug: $slug) { title } }", "slug", "Yee",
                    data -> data.getJSONObject("clip").getString("title"), got::add, () -> got.add("failed"));
        }
        assertEquals("query($slug: ID!) { clip(slug: $slug) { title } } Yee", got.get(0));
        assertEquals("Nice shot", got.get(1));
    }

    @Test
    public void aDeadNetworkOrAnAnswerWithoutTheValueFails() {
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), eq(Gql.MOST_BYTES))).thenThrow(new IOException("offline"));
            Gql.ask(FEATURE, "q", "id", "1", data -> "never", got::add, () -> got.add("offline"));
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), eq(Gql.MOST_BYTES))).thenReturn("{\"data\":{}}");
            Gql.<String>ask(FEATURE, "q", "id", "1", data -> null, got::add, () -> got.add("nothing"));
        }
        assertEquals(List.of("offline", "nothing"), got);
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void aThrowOnTheMainThreadTurnsTheFeatureOff() {
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), eq(Gql.MOST_BYTES))).thenReturn("{\"data\":{\"x\":1}}");
            Gql.ask(FEATURE, "q", "id", "1", data -> data.getInt("x"), value -> {
                throw new IllegalStateException("broken");
            }, () -> got.add("failed"));
        }
        assertTrue(got.isEmpty());
        assertTrue(Guard.failed(FEATURE));
    }

    @Test
    public void answersGoToTheMainThreadsHandler() {
        main.execute(() -> got.add("ran here"));
        assertTrue(got.isEmpty());
    }
}
