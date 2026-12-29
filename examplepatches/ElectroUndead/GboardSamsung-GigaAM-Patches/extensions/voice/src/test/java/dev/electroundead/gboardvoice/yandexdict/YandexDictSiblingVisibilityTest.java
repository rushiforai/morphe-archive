package dev.electroundead.gboardvoice.yandexdict;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import dev.electroundead.gboardvoice.yandexdict.YandexDictSiblingPolicy.Action;
import org.junit.Test;

public class YandexDictSiblingVisibilityTest {

    @Test
    public void neverMutatesManagedFrameLayoutDirectChildVisibility() {
        for (Action action : Action.values()) {
            assertFalse(
                    "Direct sibling visibility must never be mutated (breaks AccessPointsBar suppressedSiblingId): " + action,
                    YandexDictSiblingPolicy.shouldMutateDirectSiblingVisibility(action));
        }
    }

    @Test
    public void stripVisibleDimsAllSiblingsWithoutMutatingVisibility() {
        assertEquals(Action.DIM_NON_CANDIDATE, YandexDictSiblingPolicy.resolve(true, false, false));
        assertEquals(Action.DIM_NON_CANDIDATE, YandexDictSiblingPolicy.resolve(true, true, false));
        assertEquals(Action.DIM_CANDIDATE_ONLY, YandexDictSiblingPolicy.resolve(true, false, true));
    }

    @Test
    public void stripHiddenAlwaysRestoresToolbarEvenWhenKeepStockHiddenIsOn() {
        assertEquals(Action.RESTORE_NON_CANDIDATE, YandexDictSiblingPolicy.resolve(false, false, false));
        assertEquals(Action.RESTORE_NON_CANDIDATE, YandexDictSiblingPolicy.resolve(false, true, false));
    }

    @Test
    public void stripHiddenRespectsKeepStockHiddenForCandidateHoldersOnly() {
        assertEquals(Action.RESTORE_CANDIDATE, YandexDictSiblingPolicy.resolve(false, false, true));
        assertEquals(Action.DIM_CANDIDATE_ONLY, YandexDictSiblingPolicy.resolve(false, true, true));
    }

    @Test
    public void sharedCandidatesAreaAndAccessPointsAreNeverClassifiedAsStockCandidates() {
        assertFalse(YandexDictSiblingPolicy.isStrictStockCandidate(
                "FrameLayout", ".candidates-area", "header_container", false));
        assertFalse(YandexDictSiblingPolicy.isStrictStockCandidate(
                "AccessPointsBar", ".access-point-bar", "access_points_bar", false));
        assertFalse(YandexDictSiblingPolicy.isStrictStockCandidate(
                "CandidatesFrameLayout", ".candidates-area", "softkey_holder_fixed_candidates", true));
        assertTrue(YandexDictSiblingPolicy.isStrictStockCandidate(
                "FixedSizeCandidatesHolderView", null, "softkey_holder_fixed_candidates", false));
        assertTrue(YandexDictSiblingPolicy.isStrictStockCandidate(
                "SoftKeyView", ".for-candidate-key", null, false));
    }

    @Test
    public void cyrillicContextDetectsCyrillicOnlyAndPreservesLatinStockSuggestions() {
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext(null));
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext(""));
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext("   "));
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext("kee"));
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext("T"));
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext("hello "));
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext("12345"));
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext("Привет\n"));
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext("Привет\r\n"));
        assertFalse(YandexDictSiblingPolicy.isCyrillicInputContext("дела?\n"));

        assertTrue(YandexDictSiblingPolicy.isCyrillicInputContext("П"));
        assertTrue(YandexDictSiblingPolicy.isCyrillicInputContext("При"));
        assertTrue(YandexDictSiblingPolicy.isCyrillicInputContext("Приает"));
        assertTrue(YandexDictSiblingPolicy.isCyrillicInputContext("Привет "));
        assertTrue(YandexDictSiblingPolicy.isCyrillicInputContext("\u0451"));
    }

    enum FakeShowPriority {
        DEFAULT,
        PREEMPTIVE,
        PREEMPTIVE_WITH_SUPPRESSION,
        PREEMPTIVE_NON_INTERRUPTIBLE
    }

    static final class FakeAccessPointsManager {
        int calls;
        boolean lastAnimate;
        boolean lastForce;
        FakeShowPriority lastPriority;
        boolean lastBanner;

        @SuppressWarnings("unused")
        void showBar(boolean animate, boolean force, FakeShowPriority priority, boolean banner) {
            calls++;
            lastAnimate = animate;
            lastForce = force;
            lastPriority = priority;
            lastBanner = banner;
        }
    }

    @Test
    public void dismissKeepsStockHiddenAndRevealsToolbarWhenHideStockEnabled() {
        assertTrue(YandexDictSiblingPolicy.shouldKeepStockHiddenOnDismiss(true));
        assertFalse(YandexDictSiblingPolicy.shouldKeepStockHiddenOnDismiss(false));

        assertTrue(YandexDictSiblingPolicy.shouldRevealToolbar(false, true));
        assertFalse(YandexDictSiblingPolicy.shouldRevealToolbar(true, true));
        assertFalse(YandexDictSiblingPolicy.shouldRevealToolbar(false, false));

        FakeAccessPointsManager fake = new FakeAccessPointsManager();
        assertTrue(YandexDictSiblingPolicy.invokeNativeAccessPointsShowBar(fake));
        assertEquals(1, fake.calls);
        assertFalse(fake.lastAnimate);
        assertFalse(fake.lastForce);
        assertEquals(FakeShowPriority.PREEMPTIVE, fake.lastPriority);
        assertFalse(fake.lastBanner);
        assertFalse(YandexDictSiblingPolicy.invokeNativeAccessPointsShowBar(null));
        assertFalse(YandexDictSiblingPolicy.invokeNativeAccessPointsShowBar(new Object()));
    }
}
