package io.github.sabopura.violatv.rewards;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import tv.twitch.android.models.communitypoints.CommunityPointsModel;

/** Points updates: each bonus on offer claimed once while on, through the lambda's provider. */
public class ChannelPointsTest {
    private static final Object LAMBDA = new Object();
    private static final Object PROVIDER = new Object();
    private final List<String> claimed = new ArrayList<>();
    private static final long[] now = {1_000};

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
        io.github.sabopura.violatv.core.RetryTest.forget(ChannelPoints.CLAIMED);
        io.github.sabopura.violatv.core.Retry.clock = () -> now[0];
        claimed.clear();
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** Runs each update through the hook; the claims it makes land in [claimed]. */
    private void updates(boolean claimFails, Object... values) {
        try (MockedStatic<ChannelPoints> points = mockStatic(ChannelPoints.class, CALLS_REAL_METHODS)) {
            points.when(() -> ChannelPoints.provider(LAMBDA)).thenReturn(PROVIDER);
            points.when(() -> ChannelPoints.offer(any())).thenAnswer(call -> ((CommunityPointsModel) call.getArgument(0)).offer);
            points.when(() -> ChannelPoints.offerId(any())).thenAnswer(call -> call.getArgument(0));
            points.when(() -> ChannelPoints.claim(any(), anyString(), any())).thenAnswer(call -> {
                if (claimFails) throw new IllegalStateException("no channel");
                assertEquals(PROVIDER, call.getArgument(0));
                assertEquals(null, call.getArgument(2));
                return claimed.add(call.getArgument(1));
            });
            for (Object value : values) assertFalse(ChannelPoints.update(LAMBDA, value));
        }
    }

    @Test
    public void onEachBonusIsClaimedOnce() {
        updates(false, new CommunityPointsModel("a"), new CommunityPointsModel("a"), new CommunityPointsModel(null),
                new CommunityPointsModel(""), new CommunityPointsModel("b"));
        assertEquals(Arrays.asList("a", "b"), claimed);
    }

    @Test
    public void aBonusStillOfferedAfterAWaitIsClaimedAgain() {
        updates(false, new CommunityPointsModel("a"));
        // The claim was lost on a weak network: the chest stays, and Twitch repeats its offer.
        now[0] += io.github.sabopura.violatv.core.Retry.FIRST_MILLIS - 1;
        updates(false, new CommunityPointsModel("a"));
        assertEquals(Arrays.asList("a"), claimed);
        now[0] += 1;
        updates(false, new CommunityPointsModel("a"));
        assertEquals(Arrays.asList("a", "a"), claimed);
    }

    @Test
    public void otherUpdatesAreLeftAlone() {
        updates(false, null, "channel", new Object());
        assertTrue(claimed.isEmpty());
    }

    @Test
    public void offNothingIsClaimed() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.REWARDS_CHANNEL_POINTS] = false;
        switches(values);
        updates(false, new CommunityPointsModel("a"));
        assertTrue(claimed.isEmpty());
    }

    @Test
    public void aFailedClaimStopsTheFeature() {
        updates(true, new CommunityPointsModel("a"));
        assertTrue(Guard.failed(Features.REWARDS_CHANNEL_POINTS));
        updates(false, new CommunityPointsModel("b"));
        assertTrue(claimed.isEmpty());
    }
}
