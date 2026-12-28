package com.waze.gw;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Standalone unit test for HeadlessAlertAudio trigger rules and lifecycle tracking. */
public final class HeadlessAlertAudioTest {
    public static void main(String[] args) {
        testShouldTriggerRegular();
        testRegularLifecycle();
        testZoneLifecycle();
        testClearAndBoundedEviction();
        testZoneLeftWithoutPriorEnter();
        testSessionEligibility();
        testMethodCacheMatchesInheritedMethods();
        System.out.println("HeadlessAlertAudioTest OK");
    }

    private static void testShouldTriggerRegular() {
        check(!HeadlessAlertAudio.shouldTriggerRegular(false, false, false, true, 100, 400),
                "invalid alert must not trigger");
        check(!HeadlessAlertAudio.shouldTriggerRegular(true, false, false, true, 950, 400),
                "absent requireDistanceInRange defaults to true so far alert must not trigger");
        check(HeadlessAlertAudio.shouldTriggerRegular(true, false, false, true, 400, 400),
                "alert at exact trigger distance should trigger");
        check(!HeadlessAlertAudio.shouldTriggerRegular(true, false, false, false, 0, 400),
                "missing distance with default requireDistanceInRange must not trigger");
        check(HeadlessAlertAudio.shouldTriggerRegular(true, true, false, false, 0, 400),
                "explicit requireDistanceInRange=false should trigger without distance");
        check(!HeadlessAlertAudio.shouldTriggerRegular(true, true, true, true, 401, 400),
                "alert beyond trigger distance must not trigger");
        check(HeadlessAlertAudio.shouldTriggerRegular(true, true, true, true, 399, 400),
                "alert inside trigger distance should trigger");
    }

    private static void testRegularLifecycle() {
        HeadlessAlertAudio.Tracker tracker = new HeadlessAlertAudio.Tracker(128);
        String key = FamiliarHazardAudio.canonicalKey("InsightsInfra", "NarrowBridge:515440042:2984962");
        Object alertId = new Object();

        check(tracker.markRegularStarted(key, alertId), "first trigger should start alert");
        check(!tracker.markRegularStarted(key, alertId), "repeated updates while active must not re-start");

        check(tracker.collectDisappeared(setOf(key)).isEmpty(), "present alert must not disappear");

        List<Object> ended = tracker.collectDisappeared(Collections.<String>emptySet());
        check(ended.size() == 1 && ended.get(0) == alertId, "disappeared alert must return exact alertId");

        check(tracker.markRegularStarted(key, alertId), "re-entering same alert later should trigger again");
    }

    private static void testZoneLifecycle() {
        HeadlessAlertAudio.Tracker tracker = new HeadlessAlertAudio.Tracker(128);
        String zoneKey = FamiliarHazardAudio.canonicalKey("InsightsInfra", "SchoolZone:1:2");
        Object zoneId = new Object();

        check(tracker.onZoneState(zoneKey, zoneId, HeadlessAlertAudio.ZONE_BEFORE)
                == HeadlessAlertAudio.ZONE_ACTION_NONE, "BeforeZone should do nothing");
        check(tracker.onZoneState(zoneKey, zoneId, HeadlessAlertAudio.ZONE_IN)
                == HeadlessAlertAudio.ZONE_ACTION_ENTER, "transition to InZone should enter");
        check(tracker.onZoneState(zoneKey, zoneId, HeadlessAlertAudio.ZONE_IN)
                == HeadlessAlertAudio.ZONE_ACTION_NONE, "repeated InZone should not re-enter");
        check(tracker.onZoneState(zoneKey, zoneId, HeadlessAlertAudio.ZONE_LEFT)
                == HeadlessAlertAudio.ZONE_ACTION_EXIT, "transition to LeftZone should exit");
        check(tracker.onZoneState(zoneKey, zoneId, HeadlessAlertAudio.ZONE_LEFT)
                == HeadlessAlertAudio.ZONE_ACTION_NONE, "repeated LeftZone should not re-exit");
        check(tracker.collectDisappeared(Collections.<String>emptySet()).isEmpty(),
                "disappearing after LeftZone must not emit duplicate end");

        // Disappearing directly from InZone (no LeftZone update) must still emit end.
        check(tracker.onZoneState(zoneKey, zoneId, HeadlessAlertAudio.ZONE_IN)
                == HeadlessAlertAudio.ZONE_ACTION_ENTER, "re-entering zone should enter");
        List<Object> ended = tracker.collectDisappeared(Collections.<String>emptySet());
        check(ended.size() == 1 && ended.get(0) == zoneId,
                "disappearing directly from InZone must emit end");
    }

    private static void testClearAndBoundedEviction() {
        HeadlessAlertAudio.Tracker tracker = new HeadlessAlertAudio.Tracker(4);
        for (int i = 0; i < 10; i++) {
            String key = FamiliarHazardAudio.canonicalKey("InsightsInfra", "Alert:" + i);
            check(tracker.markRegularStarted(key, Integer.valueOf(i)), "start should succeed for " + i);
            tracker.onZoneState(key, Integer.valueOf(i), HeadlessAlertAudio.ZONE_BEFORE);
        }
        check(tracker.activeCount() == 4, "activeAlerts must be bounded to maxSize");
        check(tracker.zoneCount() == 4, "zoneStates must be bounded to maxSize");

        tracker.clear();
        check(tracker.activeCount() == 0 && tracker.zoneCount() == 0, "clear must empty all maps");
    }

    private static void testZoneLeftWithoutPriorEnter() {
        HeadlessAlertAudio.Tracker tracker = new HeadlessAlertAudio.Tracker(128);
        String firstLeftKey = FamiliarHazardAudio.canonicalKey("InsightsInfra", "SchoolZone:10:1");
        String beforeThenLeftKey = FamiliarHazardAudio.canonicalKey("InsightsInfra", "SchoolZone:10:2");
        Object firstLeftId = new Object();
        Object beforeThenLeftId = new Object();

        check(tracker.onZoneState(firstLeftKey, firstLeftId, HeadlessAlertAudio.ZONE_LEFT)
                == HeadlessAlertAudio.ZONE_ACTION_NONE,
                "first-seen LeftZone without prior InZone must not emit exit");
        check(tracker.onZoneState(beforeThenLeftKey, beforeThenLeftId, HeadlessAlertAudio.ZONE_BEFORE)
                == HeadlessAlertAudio.ZONE_ACTION_NONE,
                "BeforeZone must not emit action");
        check(tracker.onZoneState(beforeThenLeftKey, beforeThenLeftId, HeadlessAlertAudio.ZONE_LEFT)
                == HeadlessAlertAudio.ZONE_ACTION_NONE,
                "BeforeZone -> LeftZone without InZone must not emit exit");

        check(tracker.onZoneState(beforeThenLeftKey, beforeThenLeftId, HeadlessAlertAudio.ZONE_IN)
                == HeadlessAlertAudio.ZONE_ACTION_ENTER,
                "transition to InZone should still enter");
        check(tracker.onZoneState(beforeThenLeftKey, beforeThenLeftId, HeadlessAlertAudio.ZONE_LEFT)
                == HeadlessAlertAudio.ZONE_ACTION_EXIT,
                "InZone -> LeftZone must emit exit");
        check(tracker.onZoneState(beforeThenLeftKey, beforeThenLeftId, HeadlessAlertAudio.ZONE_LEFT)
                == HeadlessAlertAudio.ZONE_ACTION_NONE,
                "repeated LeftZone must not emit duplicate exit");
    }

    private static void testSessionEligibility() {
        check(HeadlessAlertAudio.isSessionEligible(1L, 10_000L, false, false, false),
                "owned, leased, unmuted, non-stopping session with no user must be active");
        check(!HeadlessAlertAudio.isSessionEligible(1L, 0L, true, false, false),
                "session during shutdown after clearLease must not be active");
        check(!HeadlessAlertAudio.isSessionEligible(1L, 0L, false, false, false),
                "session with expired lease must not be active");
        check(!HeadlessAlertAudio.isSessionEligible(1L, 5_000L, true, false, false),
                "stopping session even with remaining lease must not be active");
        check(!HeadlessAlertAudio.isSessionEligible(1L, 10_000L, false, true, false),
                "muted session must not be active");
        check(!HeadlessAlertAudio.isSessionEligible(1L, 10_000L, false, false, true),
                "session with user present must not be active");
        check(!HeadlessAlertAudio.isSessionEligible(0L, 10_000L, false, false, false),
                "non-API-owned session must not be active");
    }

    private static class BaseMgr {
        @SuppressWarnings("unused")
        public void f() { }
    }

    private static final class SubMgr extends BaseMgr { }

    private static void testMethodCacheMatchesInheritedMethods() {
        try {
            java.lang.reflect.Method inherited = BaseMgr.class.getMethod("f");
            check(HeadlessAlertAudio.isMethodCachedFor(inherited, SubMgr.class),
                    "cached superclass method must match subclass receiver");
            check(!HeadlessAlertAudio.isMethodCachedFor(inherited, Object.class),
                    "cached method must not match unrelated receiver class");
            check(!HeadlessAlertAudio.isMethodCachedFor(null, SubMgr.class),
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
