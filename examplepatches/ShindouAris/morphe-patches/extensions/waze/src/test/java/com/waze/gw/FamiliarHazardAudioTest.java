package com.waze.gw;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Standalone unit test for FamiliarHazardAudio filtering and activation tracking. */
public final class FamiliarHazardAudioTest {
    public static void main(String[] args) {
        testShouldUnsilence();
        testCanonicalKey();
        testTrackerLifecycle();
        testTrackerPruningAndClear();
        testTrackerBoundedEviction();
        testMethodCacheMatchesInheritedMethods();
        System.out.println("FamiliarHazardAudioTest OK");
    }

    private static void testShouldUnsilence() {
        check(FamiliarHazardAudio.shouldUnsilence(21, true, 1), "permanent hazard + familiar should unsilence");
        check(!FamiliarHazardAudio.shouldUnsilence(21, false, 1), "absent silent flag must not unsilence");
        check(!FamiliarHazardAudio.shouldUnsilence(21, true, 0), "experiment silent flag must not unsilence");
        check(!FamiliarHazardAudio.shouldUnsilence(21, true, 2), "grouped silent flag must not unsilence");
        check(!FamiliarHazardAudio.shouldUnsilence(5, true, 1), "non-permanent hazard type must not unsilence");
        check(!FamiliarHazardAudio.shouldUnsilence(0, true, 1), "unknown type must not unsilence");
    }

    private static void testCanonicalKey() {
        String key = FamiliarHazardAudio.canonicalKey("InsightsInfra", "NarrowBridge:515440042:2984962");
        check(key != null && key.equals(FamiliarHazardAudio.canonicalKey(" InsightsInfra ", " NarrowBridge:515440042:2984962 ")),
                "canonicalKey should trim and be deterministic");
        check(!key.equals(FamiliarHazardAudio.canonicalKey("Other", "NarrowBridge:515440042:2984962")),
                "canonicalKey should distinguish providers");
        check(FamiliarHazardAudio.canonicalKey(null, null) == null, "null provider and id should return null");
        check(FamiliarHazardAudio.canonicalKey("  ", "") == null, "blank provider and id should return null");
    }

    private static void testTrackerLifecycle() {
        FamiliarHazardAudio.Tracker tracker = new FamiliarHazardAudio.Tracker(128);
        String bridge = FamiliarHazardAudio.canonicalKey("InsightsInfra", "NarrowBridge:515440042:2984962");
        String other = FamiliarHazardAudio.canonicalKey("InsightsInfra", "SpeedBump:1:2");

        check(!tracker.consumePlayOnStart(bridge), "untracked alert must not play on start");
        check(!tracker.shouldSuppressDuplicatePlaySound(bridge), "unplayed alert must not suppress playSound");

        Set<String> present = setOf(bridge, other);
        Set<String> unsilenced = setOf(bridge);
        tracker.syncSnapshot(present, unsilenced);

        check(tracker.consumePlayOnStart(bridge), "first start for unsilenced familiar hazard should play");
        check(!tracker.consumePlayOnStart(bridge), "duplicate start while active must not play twice");
        check(tracker.shouldSuppressDuplicatePlaySound(bridge), "zone alert follow-up playSound should be suppressed");
        check(!tracker.shouldSuppressDuplicatePlaySound(other), "non-played alert must not be suppressed");

        tracker.onAlertEnded(bridge);
        check(!tracker.shouldSuppressDuplicatePlaySound(bridge), "ended alert should clear duplicate guard");
        check(tracker.consumePlayOnStart(bridge), "re-started familiar hazard in same session should play again");
    }

    private static void testTrackerPruningAndClear() {
        FamiliarHazardAudio.Tracker tracker = new FamiliarHazardAudio.Tracker(128);
        String bridge = FamiliarHazardAudio.canonicalKey("InsightsInfra", "NarrowBridge:515440042:2984962");

        tracker.syncSnapshot(setOf(bridge), setOf(bridge));
        check(tracker.consumePlayOnStart(bridge), "should play once present");
        check(tracker.unsilencedCount() == 1 && tracker.playedCount() == 1, "counts should be 1");

        tracker.syncSnapshot(Collections.<String>emptySet(), Collections.<String>emptySet());
        check(tracker.unsilencedCount() == 0 && tracker.playedCount() == 0, "disappeared alert should be pruned");

        tracker.syncSnapshot(setOf(bridge), setOf(bridge));
        check(tracker.consumePlayOnStart(bridge), "re-entering pruned alert should play again");

        tracker.clear();
        check(tracker.unsilencedCount() == 0 && tracker.playedCount() == 0, "clear should empty tracker");
        check(!tracker.consumePlayOnStart(bridge), "cleared tracker must not play on start");
    }

    private static void testTrackerBoundedEviction() {
        FamiliarHazardAudio.Tracker tracker = new FamiliarHazardAudio.Tracker(4);
        Set<String> present = new LinkedHashSet<String>();
        Set<String> unsilenced = new LinkedHashSet<String>();
        for (int i = 0; i < 10; i++) {
            String key = FamiliarHazardAudio.canonicalKey("InsightsInfra", "Hazard:" + i);
            present.add(key);
            unsilenced.add(key);
        }
        tracker.syncSnapshot(present, unsilenced);
        check(tracker.unsilencedCount() == 4, "tracker unsilenced count must be bounded to maxSize");

        for (int i = 6; i < 10; i++) {
            String key = FamiliarHazardAudio.canonicalKey("InsightsInfra", "Hazard:" + i);
            check(tracker.consumePlayOnStart(key), "newest entry should remain tracked: " + key);
        }
        check(tracker.playedCount() == 4, "tracker played count must be bounded to maxSize");
        check(!tracker.consumePlayOnStart(FamiliarHazardAudio.canonicalKey("InsightsInfra", "Hazard:0")),
                "oldest evicted entry must not be tracked");
    }

    private static class BaseBuilder {
        @SuppressWarnings("unused")
        public Object build() { return null; }
    }

    private static final class SubBuilder extends BaseBuilder { }

    private static void testMethodCacheMatchesInheritedMethods() {
        try {
            java.lang.reflect.Method inherited = BaseBuilder.class.getMethod("build");
            check(FamiliarHazardAudio.isMethodCachedFor(inherited, SubBuilder.class),
                    "cached superclass build() method must match subclass builder");
            check(!FamiliarHazardAudio.isMethodCachedFor(inherited, Object.class),
                    "cached method must not match unrelated class");
            check(!FamiliarHazardAudio.isMethodCachedFor(null, SubBuilder.class),
                    "null method must not match cache");
        } catch (NoSuchMethodException e) {
            throw new AssertionError(e);
        }
    }

    private static Set<String> setOf(String... keys) {
        Set<String> set = new LinkedHashSet<String>();
        Collections.addAll(set, keys);
        return set;
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
