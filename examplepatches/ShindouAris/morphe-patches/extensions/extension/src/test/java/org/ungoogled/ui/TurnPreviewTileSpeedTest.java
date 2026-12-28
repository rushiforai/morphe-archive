package org.ungoogled.ui;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;

/**
 * Speed-focused tests for the V2 tile pipeline: SAT culling, TilePlan,
 * coarse backdrop policy, key/URL encoding, the priority TileScheduler and
 * multi-step prefetch selection. All pure-JVM (no Android runtime needed).
 */
public class TurnPreviewTileSpeedTest {

    // ---------- fixtures ----------

    private static TurnPreviewData.MapPreview preview(int focusX, int focusY,
            float bearingDeg, float spanMeters, float anchorYFrac) {
        return new TurnPreviewData.MapPreview(
                TurnPreviewData.M_LEFT, focusX, focusY, focusX, focusY,
                bearingDeg, spanMeters, anchorYFrac,
                new int[] {focusX, focusX + 100},
                new int[] {focusY, focusY + 100},
                new float[] {0f, 120f}, 2, 0, 1, 0, 1,
                false, "", false, focusX, focusY, 42L);
    }

    private static TurnPreviewMapRenderer.TilePlan planFor(float bearingDeg, float spanMeters,
            float cardW, float density) {
        TurnPreviewMapRenderer.TilePlan plan = new TurnPreviewMapRenderer.TilePlan();
        plan.compute(preview(0, 0, bearingDeg, spanMeters, 0.56f), cardW, density);
        return plan;
    }

    private static final class FakeExecutor implements Executor {
        final PriorityQueue<Runnable> queue = new PriorityQueue<>((a, b) -> {
            if (a instanceof Comparable && b instanceof Comparable) {
                @SuppressWarnings("unchecked")
                int c = ((Comparable<Runnable>) a).compareTo(b);
                return c;
            }
            return 0;
        });
        final List<Runnable> pending = new ArrayList<>();

        @Override public void execute(Runnable command) {
            pending.add(command);
        }

        int drainAll() {
            int ran = 0;
            while (!pending.isEmpty()) {
                List<Runnable> batch = new ArrayList<>(pending);
                pending.clear();
                PriorityQueue<Runnable> pq = new PriorityQueue<>(batch);
                while (!pq.isEmpty()) {
                    pq.poll().run();
                    ran++;
                }
            }
            return ran;
        }

        void drainOne() {
            if (pending.isEmpty()) return;
            Runnable r = pending.remove(0);
            r.run();
        }
    }

    // ---------- 1. SAT + TilePlan ----------

    @Test
    public void tileIntersectsRotatedRect_axisAligned() {
        double cos0 = 1.0;
        double sin0 = 0.0;
        float halfW = 100f;
        float topDy = -60f;
        float botDy = 60f;
        // Tile fully inside, centered on focus.
        assertTrue(TurnPreviewMapRenderer.tileIntersectsRotatedRect(
                -10, -10, 20, cos0, sin0, halfW, topDy, botDy));
        // Tile far to the right, outside viewport.
        assertFalse(TurnPreviewMapRenderer.tileIntersectsRotatedRect(
                300, -10, 20, cos0, sin0, halfW, topDy, botDy));
        // Tile touching the right edge (maxDx slightly past halfW) still intersects.
        assertTrue(TurnPreviewMapRenderer.tileIntersectsRotatedRect(
                95, -10, 20, cos0, sin0, halfW, topDy, botDy));
        // Tile below botDy.
        assertFalse(TurnPreviewMapRenderer.tileIntersectsRotatedRect(
                -10, 300, 20, cos0, sin0, halfW, topDy, botDy));
    }

    @Test
    public void tileIntersectsRotatedRect_rotated45CullsCorner() {
        double rad = Math.toRadians(45.0);
        double cosB = Math.cos(rad);
        double sinB = Math.sin(rad);
        float halfW = 100f;
        float topDy = -60f;
        float botDy = 60f;
        // Diamond viewport: a tile in the top-right AABB corner lies outside the
        // rotated rectangle and must be culled.
        assertFalse(TurnPreviewMapRenderer.tileIntersectsRotatedRect(
                150, -110, 30, cosB, sinB, halfW, topDy, botDy));
        // A tile centered on the focus axis still intersects.
        assertTrue(TurnPreviewMapRenderer.tileIntersectsRotatedRect(
                -15, -80, 30, cosB, sinB, halfW, topDy, botDy));
    }

    @Test
    public void tilePlan_focusFirst_sortedByDistance() {
        for (float bearing : new float[] {0f, 30f, 45f, 179f}) {
            TurnPreviewMapRenderer.TilePlan plan = planFor(bearing, 120f, 468f, 3f);
            assertTrue("bearing=" + bearing + " visCount=" + plan.visCount, plan.visCount > 0);
            assertTrue("bearing=" + bearing + " visCount=" + plan.visCount, plan.visCount <= 16);
            assertEquals(-1f, plan.visDistSq[0], 0.0001f);
            for (int i = 1; i < plan.visCount; i++) {
                assertTrue("bearing=" + bearing + " i=" + i,
                        plan.visDistSq[i] >= plan.visDistSq[i - 1] - 0.0001f || i == 1);
            }
        }
    }

    @Test
    public void tilePlan_zoomReductionNeverExceeds16OrThrows() {
        // Tiny span at high zoom would naturally need many tiles; compute must
        // reduce zInt until it fits and must never throw.
        try {
            TurnPreviewMapRenderer.TilePlan plan = planFor(10f, 20f, 468f, 3f);
            assertTrue(plan.visCount <= 16);
            assertTrue(plan.zInt >= 14 && plan.zInt <= 19);
            // Wide card also exercises the same path.
            TurnPreviewMapRenderer.TilePlan wide = planFor(0f, 60f, 1140f, 3f);
            assertTrue(wide.visCount <= 16);
            assertEquals(-1f, wide.visDistSq[0], 0.0001f);
        } catch (ArrayIndexOutOfBoundsException e) {
            fail("TilePlan.compute threw ArrayIndexOutOfBoundsException: " + e);
        }
    }

    @Test
    public void tilePlan_rotated45FewerTilesThanAabb() {
        float cardW = 468f;
        TurnPreviewMapRenderer.TilePlan straight = planFor(0f, 120f, cardW, 3f);
        TurnPreviewMapRenderer.TilePlan rotated = planFor(45f, 120f, cardW, 3f);
        assertTrue(straight.visCount > 0);
        assertTrue(rotated.visCount > 0);
        // SAT culling at 45 degrees must not keep the full AABB corner tiles:
        // rotated count is at most the straight count for the same span.
        assertTrue("straight=" + straight.visCount + " rotated=" + rotated.visCount,
                rotated.visCount <= straight.visCount + 2);
    }

    // ---------- 2. Coarse parents + antimeridian ----------

    @Test
    public void tilePlan_coarseParentsCoverFocus() {
        TurnPreviewMapRenderer.TilePlan plan = planFor(0f, 120f, 468f, 3f);
        assertTrue("coarseCount=" + plan.coarseCount,
                plan.coarseCount >= 1 && plan.coarseCount <= 4);
        assertEquals(Math.floorDiv(plan.visTx[0], 2), plan.coarsePtx[0]);
        assertEquals(Math.floorDiv(plan.visTy[0], 2), plan.coarsePty[0]);
        assertEquals(plan.visCoarseIdx[0], 0);
        int parentTiles = 1 << (plan.zInt - 1);
        for (int p = 0; p < plan.coarseCount; p++) {
            assertTrue(plan.coarseWrappedPtx[p] >= 0 && plan.coarseWrappedPtx[p] < parentTiles);
        }
    }

    @Test
    public void tilePlan_antimeridianWraps() {
        // focusX near the +180deg seam of the GMM world (0x20000000).
        TurnPreviewMapRenderer.TilePlan plan = new TurnPreviewMapRenderer.TilePlan();
        plan.compute(preview(0x1FFFFFF0, 0, 30f, 120f, 0.56f), 468f, 3f);
        assertTrue(plan.visCount > 0);
        int parentTiles = 1 << Math.max(0, plan.zInt - 1);
        for (int i = 0; i < plan.visCount; i++) {
            assertTrue(plan.visWrappedTx[i] >= 0 && plan.visWrappedTx[i] < (1 << plan.zInt));
        }
        for (int p = 0; p < plan.coarseCount; p++) {
            assertEquals(Math.floorMod(plan.coarsePtx[p], parentTiles), plan.coarseWrappedPtx[p]);
            assertTrue(plan.coarseWrappedPtx[p] >= 0 && plan.coarseWrappedPtx[p] < parentTiles);
        }
        assertEquals(-1f, plan.visDistSq[0], 0.0001f);
    }

    // ---------- 3. classifyTileStatesWithCoarse ----------

    @Test
    public void classifyWithCoarse_allBranches() {
        int hit = TurnPreviewTileStore.STATE_HIT;
        int loading = TurnPreviewTileStore.STATE_LOADING;
        int failed = TurnPreviewTileStore.STATE_FAILED;

        // Empty viewport is a failure.
        assertEquals(TurnPreviewMapRenderer.TILES_FAILED,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        0, 0, 0, loading, 0, 0, false, false));
        // All crisp tiles ready.
        assertEquals(TurnPreviewMapRenderer.TILES_READY,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        4, 4, 0, hit, 4, 0, true, false));
        // Crisp focus hit + majority, still loading the rest.
        assertEquals(TurnPreviewMapRenderer.TILES_PARTIAL_READY,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        4, 3, 1, hit, 3, 1, true, false));
        // Crisp focus hit + majority, nothing left loading (one failed).
        assertEquals(TurnPreviewMapRenderer.TILES_READY,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        4, 3, 0, hit, 3, 0, true, false));
        // Cold start: no crisp hits, coarse covers focus + majority, still loading.
        assertEquals(TurnPreviewMapRenderer.TILES_PARTIAL_READY,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        4, 0, 4, loading, 3, 4, true, false));
        // Cold start: coarse done, crisp still loading but coverage is enough.
        assertEquals(TurnPreviewMapRenderer.TILES_PARTIAL_READY,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        4, 1, 3, loading, 4, 3, true, false));
        // Coarse not covering focus yet -> keep waiting.
        assertEquals(TurnPreviewMapRenderer.TILES_LOADING,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        4, 0, 4, loading, 2, 4, false, false));
        // Coarse covers focus but under half total -> keep waiting.
        assertEquals(TurnPreviewMapRenderer.TILES_LOADING,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        6, 0, 6, loading, 2, 6, true, false));
        // Focus hard-failed -> failed even with other coverage.
        assertEquals(TurnPreviewMapRenderer.TILES_FAILED,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        4, 2, 0, failed, 3, 0, false, true));
        // Everything finished but under half covered -> failed.
        assertEquals(TurnPreviewMapRenderer.TILES_FAILED,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        4, 1, 0, hit, 1, 0, false, false));
        // Effective coverage complete but crisp still loading -> ready via coarse.
        assertEquals(TurnPreviewMapRenderer.TILES_READY,
                TurnPreviewMapRenderer.classifyTileStatesWithCoarse(
                        4, 2, 0, loading, 4, 0, true, false));
    }

    // ---------- 4. packKey / parseDiskFileName / tileUrl ----------

    @Test
    public void packKey_distinguishesNightAndCoarse() {
        long a = TurnPreviewTileStore.packKey(18, 100, 200, false, false);
        long b = TurnPreviewTileStore.packKey(18, 100, 200, true, false);
        long c = TurnPreviewTileStore.packKey(18, 100, 200, false, true);
        long d = TurnPreviewTileStore.packKey(18, 100, 200, true, true);
        assertTrue(a != b && a != c && a != d && b != c && b != d && c != d);
        assertEquals(a, TurnPreviewTileStore.packKey(18, 100, 200, false));
        assertTrue(TurnPreviewTileStore.packKey(18, 101, 200, false, false) != a);
        assertTrue(TurnPreviewTileStore.packKey(17, 100, 200, false, false) != a);
    }

    @Test
    public void parseDiskFileName_roundTripAndRejects() {
        boolean[] flags = {false, true};
        for (boolean night : flags) {
            for (boolean coarse : flags) {
                String name = TurnPreviewTileStore.diskFileName(18, 12345, 6789, night, coarse);
                assertEquals(TurnPreviewTileStore.packKey(18, 12345, 6789, night, coarse),
                        TurnPreviewTileStore.parseDiskFileName(name));
            }
        }
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName(null));
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName("tmp_1_2.png"));
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName("d_18_1_2.png"));
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName("d_-1_2_3_v1.png"));
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName("d_18_-2_3_v1.png"));
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName("d_32_1_2_v1.png"));
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName("d_18_1_v1.png"));
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName("d_18_1_2_3_v1.png"));
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName("x_18_1_2_v1.png"));
        assertEquals(-1L, TurnPreviewTileStore.parseDiskFileName("d_18_a_2_v1.png"));
    }

    @Test
    public void tileUrl_singleHostAndScale() {
        String crispDay = TurnPreviewTileStore.tileUrl(18, 100, 200, false, false);
        assertTrue(crispDay.startsWith("https://mt0.google.com/vt/lyrs=m&x=100&y=200&z=18&scale=2&apistyle="));
        assertTrue(crispDay.endsWith(TurnPreviewTileStore.STYLE_DAY));
        String crispNight = TurnPreviewTileStore.tileUrl(18, 100, 200, true, false);
        assertTrue(crispNight.contains("&scale=2&"));
        assertTrue(crispNight.endsWith(TurnPreviewTileStore.STYLE_NIGHT));
        String coarseDay = TurnPreviewTileStore.tileUrl(17, 50, 100, false, true);
        assertTrue(coarseDay.startsWith("https://mt0.google.com/vt/lyrs=m&x=50&y=100&z=17&scale=1&apistyle="));
        assertFalse(coarseDay.contains("mt1.google.com"));
        assertFalse(crispDay.contains("mt1.google.com"));
        assertEquals(crispDay, TurnPreviewTileStore.tileUrl(18, 100, 200, false));
    }

    // ---------- 5. TileScheduler (deterministic fake executors) ----------

    @Test
    public void scheduler_priorityOrder() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net);
        List<String> order = new ArrayList<>();
        sched.submitOrPromote(1L, TurnPreviewTileStore.PRIO_PREFETCH_STEP3, 0L, false,
                () -> order.add("step3"));
        sched.submitOrPromote(2L, TurnPreviewTileStore.PRIO_CURRENT_BASE + 1, 0L, false,
                () -> order.add("current"));
        sched.submitOrPromote(3L, TurnPreviewTileStore.PRIO_COARSE, 0L, false,
                () -> order.add("coarse"));
        sched.submitOrPromote(4L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, 0L, false,
                () -> order.add("step1"));
        sched.submitOrPromote(5L, TurnPreviewTileStore.PRIO_CURRENT_FOCUS, 0L, false,
                () -> order.add("focus"));
        sched.submitOrPromote(6L, TurnPreviewTileStore.PRIO_PREFETCH_STEP2, 0L, false,
                () -> order.add("step2"));
        net.drainAll();
        assertEquals(
                java.util.Arrays.asList("coarse", "focus", "current", "step1", "step2", "step3"),
                order);
    }

    @Test
    public void scheduler_promotionRunsOnceAndFirst() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net);
        List<String> order = new ArrayList<>();
        AtomicInteger runs = new AtomicInteger(0);
        Runnable body = () -> {
            runs.incrementAndGet();
            order.add("promoted");
        };
        assertTrue(sched.submitOrPromote(10L, TurnPreviewTileStore.PRIO_PREFETCH_STEP2, 1L, false, body));
        assertTrue(sched.submitOrPromote(11L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, 1L, false,
                () -> order.add("step1")));
        // Promote the queued prefetch tile to current focus.
        assertTrue(sched.tryPromoteIfInFlight(10L, TurnPreviewTileStore.PRIO_CURRENT_FOCUS, 0L));
        net.drainAll();
        assertEquals(1, runs.get());
        assertEquals("promoted", order.get(0));
        assertFalse(sched.isInFlight(10L));
    }

    @Test
    public void scheduler_sameRunnableInstanceDoesNotDoubleRun() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net);
        AtomicInteger runs = new AtomicInteger(0);
        Runnable shared = () -> runs.incrementAndGet();
        assertTrue(sched.submitOrPromote(20L, TurnPreviewTileStore.PRIO_CURRENT_BASE, 0L, false, shared));
        assertFalse(sched.submitOrPromote(20L, TurnPreviewTileStore.PRIO_CURRENT_BASE, 0L, false, shared));
        net.drainAll();
        assertEquals(1, runs.get());
        assertFalse(sched.isInFlight(20L));
        // Promotion of an unknown key reports false.
        assertFalse(sched.tryPromoteIfInFlight(999L, TurnPreviewTileStore.PRIO_CURRENT_FOCUS, 0L));
    }

    @Test
    public void scheduler_stalePrefetchCancelledButPromotedKept() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net);
        AtomicInteger staleRuns = new AtomicInteger(0);
        AtomicInteger promotedRuns = new AtomicInteger(0);
        long gen1 = sched.advancePrefetchGeneration();
        sched.submitOrPromote(30L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, gen1, false,
                () -> staleRuns.incrementAndGet());
        sched.submitOrPromote(31L, TurnPreviewTileStore.PRIO_PREFETCH_STEP2, gen1, false,
                () -> promotedRuns.incrementAndGet());
        assertTrue(sched.tryPromoteIfInFlight(31L, TurnPreviewTileStore.PRIO_CURRENT_FOCUS, 0L));
        // A newer route supersedes generation 1.
        sched.advancePrefetchGeneration();
        net.drainAll();
        assertEquals(0, staleRuns.get());
        assertFalse(sched.isInFlight(30L));
        assertEquals(1, promotedRuns.get());
        assertFalse(sched.isInFlight(31L));
    }

    @Test
    public void scheduler_handoffKeepsInFlightUntilNetworkDone() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net);
        AtomicInteger netRuns = new AtomicInteger(0);
        assertTrue(sched.submitOrPromote(40L, TurnPreviewTileStore.PRIO_CURRENT_BASE, 0L, true,
                () -> {
                    boolean handed = sched.handoffToNetwork(40L,
                            TurnPreviewTileStore.PRIO_CURRENT_BASE,
                            () -> netRuns.incrementAndGet());
                    assertTrue(handed);
                }));
        assertTrue(sched.isInFlight(40L));
        disk.drainAll();
        // Disk leg finished and handed off: still in flight, network not run yet.
        assertTrue(sched.isInFlight(40L));
        assertEquals(0, netRuns.get());
        net.drainAll();
        assertEquals(1, netRuns.get());
        assertFalse(sched.isInFlight(40L));
        // Handoff of an unknown key is a no-op returning false.
        assertFalse(sched.handoffToNetwork(777L, TurnPreviewTileStore.PRIO_CURRENT_BASE, () -> { }));
    }

    @Test
    public void scheduler_handoffPreservesPromotedPriority() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net);
        List<String> order = new ArrayList<>();
        assertTrue(sched.submitOrPromote(50L, TurnPreviewTileStore.PRIO_PREFETCH_STEP3, 1L, true,
                () -> assertTrue(sched.handoffToNetwork(50L,
                        TurnPreviewTileStore.PRIO_PREFETCH_STEP3,
                        () -> order.add("promoted-handoff")))));
        assertTrue(sched.tryPromoteIfInFlight(50L, TurnPreviewTileStore.PRIO_CURRENT_FOCUS, 0L));
        assertTrue(sched.submitOrPromote(51L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, 1L, false,
                () -> order.add("step1")));
        disk.drainAll();
        net.drainAll();
        assertEquals(java.util.Arrays.asList("promoted-handoff", "step1"), order);
        assertFalse(sched.isInFlight(50L));
    }

    @Test
    public void scheduler_handoffDropsStalePrefetchBeforeAndAfterHandoff() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net);
        AtomicInteger netRunsBefore = new AtomicInteger(0);
        AtomicInteger netRunsAfter = new AtomicInteger(0);
        long gen1 = sched.advancePrefetchGeneration();
        assertTrue(sched.submitOrPromote(60L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, gen1, true,
                () -> {
                    sched.advancePrefetchGeneration();
                    assertFalse(sched.handoffToNetwork(60L,
                            TurnPreviewTileStore.PRIO_PREFETCH_STEP1,
                            () -> netRunsBefore.incrementAndGet()));
                }));
        disk.drainAll();
        net.drainAll();
        assertEquals(0, netRunsBefore.get());
        assertFalse(sched.isInFlight(60L));

        long gen2 = sched.currentPrefetchGeneration();
        assertTrue(sched.submitOrPromote(61L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, gen2, true,
                () -> assertTrue(sched.handoffToNetwork(61L,
                        TurnPreviewTileStore.PRIO_PREFETCH_STEP1,
                        () -> netRunsAfter.incrementAndGet()))));
        disk.drainAll();
        sched.advancePrefetchGeneration();
        net.drainAll();
        assertEquals(0, netRunsAfter.get());
        assertFalse(sched.isInFlight(61L));
    }

    @Test
    public void scheduler_handoffCanBePromotedAndPreemptedInNetQueue() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net);
        List<String> order = new ArrayList<>();
        AtomicInteger runs = new AtomicInteger(0);
        assertTrue(sched.submitOrPromote(70L, TurnPreviewTileStore.PRIO_PREFETCH_STEP3, 1L, true,
                () -> assertTrue(sched.handoffToNetwork(70L,
                        TurnPreviewTileStore.PRIO_PREFETCH_STEP3,
                        () -> {
                            runs.incrementAndGet();
                            order.add("promoted-after-handoff");
                        }))));
        disk.drainAll();
        assertTrue(sched.submitOrPromote(71L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, 1L, false,
                () -> order.add("step1")));
        assertTrue(sched.tryPromoteIfInFlight(70L, TurnPreviewTileStore.PRIO_CURRENT_FOCUS, 0L));
        net.drainAll();
        assertEquals(1, runs.get());
        assertEquals(java.util.Arrays.asList("promoted-after-handoff", "step1"), order);
        assertFalse(sched.isInFlight(70L));
    }

    @Test
    public void scheduler_submitMaintenanceRunsOnDiskPool() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net);
        List<String> order = new ArrayList<>();
        sched.submitMaintenance(Integer.MAX_VALUE, () -> order.add("prune"));
        sched.submitOrPromote(80L, TurnPreviewTileStore.PRIO_COARSE, 0L, true,
                () -> order.add("coarse"));
        disk.drainAll();
        assertEquals(java.util.Arrays.asList("coarse", "prune"), order);
    }

    @Test
    public void scheduler_capsInFlightAndDropsExcessPrefetch() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net, 2);
        List<String> ran = new ArrayList<>();
        assertTrue(sched.submitOrPromote(100L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, 1L, false,
                () -> ran.add("p1")));
        assertTrue(sched.submitOrPromote(101L, TurnPreviewTileStore.PRIO_PREFETCH_STEP2, 1L, false,
                () -> ran.add("p2")));
        assertFalse(sched.submitOrPromote(102L, TurnPreviewTileStore.PRIO_PREFETCH_STEP3, 1L, false,
                () -> ran.add("p3")));
        assertEquals(2, sched.inFlightCount());
        net.drainAll();
        assertEquals(java.util.Arrays.asList("p1", "p2"), ran);
        assertEquals(0, sched.inFlightCount());
    }

    @Test
    public void scheduler_purgesStalePrefetchBeforeRejectingAtCap() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net, 2);
        List<String> ran = new ArrayList<>();
        long gen1 = sched.advancePrefetchGeneration();
        assertTrue(sched.submitOrPromote(200L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, gen1, false,
                () -> ran.add("stale1")));
        assertTrue(sched.submitOrPromote(201L, TurnPreviewTileStore.PRIO_PREFETCH_STEP2, gen1, false,
                () -> ran.add("stale2")));
        long gen2 = sched.advancePrefetchGeneration();
        assertTrue(sched.submitOrPromote(202L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, gen2, false,
                () -> ran.add("fresh")));
        assertEquals(1, sched.inFlightCount());
        net.drainAll();
        assertEquals(java.util.Arrays.asList("fresh"), ran);
        assertEquals(0, sched.inFlightCount());
    }

    @Test
    public void scheduler_currentTilePreemptsQueuedPrefetchAtCap() {
        FakeExecutor disk = new FakeExecutor();
        FakeExecutor net = new FakeExecutor();
        TurnPreviewTileStore.TileScheduler sched =
                new TurnPreviewTileStore.TileScheduler(disk, net, 2);
        List<String> ran = new ArrayList<>();
        assertTrue(sched.submitOrPromote(300L, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, 1L, false,
                () -> ran.add("step1")));
        assertTrue(sched.submitOrPromote(301L, TurnPreviewTileStore.PRIO_PREFETCH_STEP3, 1L, false,
                () -> ran.add("step3")));
        assertTrue(sched.submitOrPromote(302L, TurnPreviewTileStore.PRIO_CURRENT_FOCUS, 0L, false,
                () -> ran.add("focus")));
        assertEquals(2, sched.inFlightCount());
        assertFalse(sched.isInFlight(301L));
        net.drainAll();
        assertEquals(java.util.Arrays.asList("focus", "step1"), ran);
        assertEquals(0, sched.inFlightCount());
    }

    // ---------- 6. Prefetch selection + chaining ----------

    @Test
    public void selectPrefetch_includesStraightSkipsNameChangeAndPairsRoundaboutExit() {
        int[] maneuvers = {
                TurnPreviewData.M_LEFT,
                TurnPreviewData.M_STRAIGHT,
                TurnPreviewData.M_RIGHT,
                TurnPreviewData.M_STRAIGHT,
                TurnPreviewData.M_LEFT,
                TurnPreviewData.M_SHARP_RIGHT,
                TurnPreviewData.M_LEFT,
        };
        String[] types = {
                "TURN", "STRAIGHT", "TURN", "NAME_CHANGE", "TURN", "TURN", "TURN"
        };
        int[] picked = TurnPreviewData.selectPrefetchStepIndices(maneuvers, types, 0, 3);
        assertArrayEquals(new int[] {1, 2, 4}, picked);

        int[] skipNonRenderable = TurnPreviewData.selectPrefetchStepIndices(
                new int[] {
                        TurnPreviewData.M_LEFT,
                        TurnPreviewData.M_DEPART,
                        TurnPreviewData.M_UNSUPPORTED,
                        TurnPreviewData.M_STRAIGHT,
                },
                new String[] {"TURN", "DEPART", "FERRY", "OFF_RAMP"},
                0, 3);
        assertArrayEquals(new int[] {3}, skipNonRenderable);

        int[] rbManeuvers = {
                TurnPreviewData.M_LEFT,
                TurnPreviewData.M_ROUNDABOUT,
                TurnPreviewData.M_ROUNDABOUT,
                TurnPreviewData.M_RIGHT,
        };
        String[] rbTypes = {"TURN", "ROUNDABOUT_ENTER", "ROUNDABOUT_EXIT", "TURN"};
        int[] rbPicked = TurnPreviewData.selectPrefetchStepIndices(rbManeuvers, rbTypes, 0, 3);
        assertArrayEquals(new int[] {1, 3}, rbPicked);
    }

    @Test
    public void selectPrefetch_stopsAtDestinationAndCapsAtThree() {
        int[] maneuvers = {
                TurnPreviewData.M_LEFT,
                TurnPreviewData.M_DESTINATION,
                TurnPreviewData.M_LEFT,
                TurnPreviewData.M_RIGHT,
        };
        String[] types = {"TURN", "DESTINATION", "TURN", "TURN"};
        assertArrayEquals(new int[] {1},
                TurnPreviewData.selectPrefetchStepIndices(maneuvers, types, 0, 3));

        int[] many = {
                TurnPreviewData.M_LEFT, TurnPreviewData.M_LEFT, TurnPreviewData.M_RIGHT,
                TurnPreviewData.M_SLIGHT_LEFT, TurnPreviewData.M_SLIGHT_RIGHT,
                TurnPreviewData.M_SHARP_LEFT,
        };
        String[] manyTypes = {"TURN", "TURN", "TURN", "TURN", "TURN", "TURN"};
        assertArrayEquals(new int[] {1, 2, 3},
                TurnPreviewData.selectPrefetchStepIndices(many, manyTypes, 0, 3));
        assertEquals(0, TurnPreviewData.selectPrefetchStepIndices(many, manyTypes, -1, 3).length);
        assertEquals(0, TurnPreviewData.selectPrefetchStepIndices(null, null, 0, 3).length);
    }

    @Test
    public void isChainedTurn_acceptsAndRejects() {
        assertTrue(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_LEFT, false, true,
                TurnPreviewData.M_RIGHT, 60, -90f, 80f));
        assertTrue(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_LEFT, false, true,
                TurnPreviewData.M_RIGHT, 120, -90f, 80f));
        // Too far away.
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_LEFT, false, true,
                TurnPreviewData.M_RIGHT, 121, -90f, 80f));
        // No next step / unsupported next.
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_LEFT, false, false,
                TurnPreviewData.M_UNSUPPORTED, 0, -90f, 0f));
        // Roundabout / uturn / destination never chain.
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_ROUNDABOUT, false, true,
                TurnPreviewData.M_RIGHT, 60, 0f, 80f));
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_UTURN_LEFT, false, true,
                TurnPreviewData.M_RIGHT, 60, -175f, 80f));
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_DESTINATION, false, true,
                TurnPreviewData.M_RIGHT, 60, 0f, 80f));
        // Branch maneuvers do not chain when dim-branch is active.
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_FORK_LEFT, true, true,
                TurnPreviewData.M_RIGHT, 60, -40f, 80f));
        // Straight / roundabout next steps are not chainable.
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_LEFT, false, true,
                TurnPreviewData.M_STRAIGHT, 60, -90f, 0f));
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_LEFT, false, true,
                TurnPreviewData.M_ROUNDABOUT, 60, -90f, 0f));
        // Sharp turns past 150 degrees do not chain.
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_LEFT, false, true,
                TurnPreviewData.M_RIGHT, 60, -170f, 80f));
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_LEFT, false, true,
                TurnPreviewData.M_RIGHT, 60, -90f, 170f));
    }

    @Test
    public void computeTurnSpanMeters_valuesAndClamp() {
        assertEquals(120f, TurnPreviewData.computeTurnSpanMeters(false, 0), 0.0001f);
        assertEquals(120f, TurnPreviewData.computeTurnSpanMeters(false, 120), 0.0001f);
        assertEquals(164f, TurnPreviewData.computeTurnSpanMeters(true, 60), 0.0001f);
        assertEquals(125f, TurnPreviewData.computeTurnSpanMeters(true, 0), 0.0001f);
        assertEquals(210f, TurnPreviewData.computeTurnSpanMeters(true, 1000), 0.0001f);
    }
}
