package dev.jason.gboardpatches.extension.japaneseconversion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/** Order and failure isolation of the candidate row steps. */
@RunWith(RobolectricTestRunner.class)
public final class GboardJapaneseCandidatePipelineTest {
    private final List<String> calls = new ArrayList<String>();

    @Test
    public void transformersRunInOrderAndObserversSeeTheFinalList() {
        Recorder observer = new Recorder();
        GboardJapaneseCandidatePipeline pipeline = new GboardJapaneseCandidatePipeline(
                Arrays.<CandidateTransformer>asList(new Append("zenz"), new Append("glide")),
                Collections.<CandidateObserver>singletonList(observer));

        List<Object> result = pipeline.run(null, Arrays.asList("a"), null, false);

        assertEquals(Arrays.<Object>asList("a", "zenz", "glide"), result);
        assertEquals(Arrays.asList("zenz", "glide", "observer"), calls);
        assertSame(result, observer.seen);
    }

    @Test
    public void aFailingStepIsSkippedAndTheRestStillRun() {
        Recorder observer = new Recorder();
        GboardJapaneseCandidatePipeline pipeline = new GboardJapaneseCandidatePipeline(
                Arrays.<CandidateTransformer>asList(new Failing(), new Append("glide")),
                Arrays.<CandidateObserver>asList(new FailingObserver(), observer));

        List<Object> result = pipeline.run(null, Arrays.asList("a"), null, false);

        assertEquals(Arrays.<Object>asList("a", "glide"), result);
        assertEquals(Arrays.asList("failing", "glide", "failing observer", "observer"), calls);
    }

    @Test
    public void aStepReturningNullKeepsTheList() {
        GboardJapaneseCandidatePipeline pipeline = new GboardJapaneseCandidatePipeline(
                Arrays.<CandidateTransformer>asList(new Nothing(), new Append("glide")),
                Collections.<CandidateObserver>emptyList());

        assertEquals(Arrays.<Object>asList("a", "glide"), pipeline.run(null, Arrays.asList("a"), null, false));
    }

    @Test
    public void theOriginalListIsNeverModified() {
        List<String> original = new ArrayList<String>(Arrays.asList("a", "b"));
        GboardJapaneseCandidatePipeline pipeline = new GboardJapaneseCandidatePipeline(
                Collections.<CandidateTransformer>singletonList(new InPlace()),
                Collections.<CandidateObserver>emptyList());

        List<Object> result = pipeline.run(null, original, null, false);

        assertEquals(Arrays.asList("a", "b"), original);
        assertEquals(Arrays.<Object>asList("b"), result);
    }

    @Test
    public void theEntryHookPassesNonListsThrough() {
        Object notAList = new Object();
        assertSame(notAList, GboardJapaneseCandidatePipeline.transform(null, notAList, null, false));
        assertEquals(null, GboardJapaneseCandidatePipeline.transform(null, null, null, false));
    }

    private final class Append implements CandidateTransformer {
        private final String name;

        Append(String name) {
            this.name = name;
        }

        @Override
        public List<Object> transform(CandidateRender render, List<Object> candidates) {
            calls.add(name);
            List<Object> next = new ArrayList<Object>(candidates);
            next.add(name);
            return next;
        }
    }

    private final class Failing implements CandidateTransformer {
        @Override
        public List<Object> transform(CandidateRender render, List<Object> candidates) {
            calls.add("failing");
            throw new IllegalStateException("broken step");
        }
    }

    private static final class Nothing implements CandidateTransformer {
        @Override
        public List<Object> transform(CandidateRender render, List<Object> candidates) {
            return null;
        }
    }

    private static final class InPlace implements CandidateTransformer {
        @Override
        public List<Object> transform(CandidateRender render, List<Object> candidates) {
            candidates.remove(0);
            return candidates;
        }
    }

    private final class FailingObserver implements CandidateObserver {
        @Override
        public void onCandidates(CandidateRender render, List<Object> candidates) {
            calls.add("failing observer");
            throw new IllegalStateException("broken observer");
        }
    }

    private final class Recorder implements CandidateObserver {
        List<Object> seen;

        @Override
        public void onCandidates(CandidateRender render, List<Object> candidates) {
            calls.add("observer");
            seen = candidates;
        }
    }
}
