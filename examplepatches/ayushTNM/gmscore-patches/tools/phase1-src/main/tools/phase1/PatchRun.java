package tools.phase1;

import app.morphe.patcher.Patcher;
import app.morphe.patcher.PatcherConfig;
import app.morphe.patcher.dex.DexVerifier;
import app.morphe.patcher.patch.Patch;
import app.morphe.patcher.patch.PatchResult;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowKt;

/**
 * Runs the selected roots of a loaded bundle with the public patcher API, as Morphe hosts do: validation
 * on, no ABI stripping, no OBB, the phase1 DEX verifier. Only a complete success may be written.
 */
final class PatchRun {
    private PatchRun() {}

    /**
     * Runs the patch and, if every patch succeeded once, after its dependencies, writes the unsigned APK to
     * {@code output}. Never writes after a failure.
     *
     * @param output Where to write the APK, or null to only run the patches.
     * @return The patches in the order they started executing.
     * @throws Mg1 The MG1 line of the failed selected patch.
     */
    static List<Patch> run(Bundle.Selection selection, Path input, Path work, DexVerifier verifier, Path output) throws Mg1 {
        PatcherConfig config = new PatcherConfig(
                input.toFile(), work.toFile(), Set.of(), verifier, null, Pins.PATCHER_VERSION, true, null, Map.of());
        try (Patcher patcher = new Patcher(config)) {
            patcher.plusAssign(new LinkedHashSet<>(selection.roots()));

            List<Patch> executed = Collections.synchronizedList(new ArrayList<>());
            List<PatchResult> results = new ArrayList<>();
            Flow<PatchResult> flow = patcher.invoke(patch -> {
                executed.add(patch);
                return Unit.INSTANCE;
            });
            try {
                BuildersKt.runBlocking(
                        EmptyCoroutineContext.INSTANCE, (scope, continuation) -> FlowKt.toList(flow, results, continuation));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while patching", e);
            }

            if (!sameOnce(results.stream().map(PatchResult::getPatch).toList(), selection.roots())) {
                throw new IllegalStateException("Expected exactly one result per selected root");
            }
            for (PatchResult result : results) {
                if (result.getException() == null) continue;
                String line = Mg1.fromCauseChain(result.getException())
                        .orElseThrow(() -> new IllegalStateException("Unclassified patch failure", result.getException()));
                // Patcher wraps the exception of a failed dependency in one naming it, with the original as cause.
                throw Mg1.parse(line).inDependency(!line.equals(result.getException().getMessage()));
            }

            List<Patch> expected = new ArrayList<>(selection.dependencies());
            expected.addAll(selection.roots());
            // The patcher reports a patch again when it runs its finalize block.
            selection.roots().stream().filter(root -> root.getFinalizeBlock$morphe_patcher() != null).forEach(expected::add);
            if (!sameOnce(executed, expected)) throw new IllegalStateException("Expected every patch to execute once");
            for (Patch patch : executed) {
                List<Patch> earlier = executed.subList(0, executed.indexOf(patch));
                if (!earlier.containsAll(patch.getDependencies())) throw new IllegalStateException("A patch executed before its dependency");
            }

            if (output != null) patcher.writeApk(output.toFile());
            return List.copyOf(executed);
        }
    }

    private static Map<Patch, Long> counts(List<Patch> patches) {
        return patches.stream().collect(Collectors.groupingBy(patch -> patch, Collectors.counting()));
    }

    /** The patcher orders independent patches itself. */
    private static boolean sameOnce(List<Patch> actual, List<Patch> expected) {
        return actual.size() == expected.size() && counts(actual).equals(counts(expected));
    }
}
