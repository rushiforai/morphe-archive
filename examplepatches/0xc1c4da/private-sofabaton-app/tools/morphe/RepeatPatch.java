import app.morphe.patcher.Patcher;
import app.morphe.patcher.PatcherConfig;
import app.morphe.patcher.dex.NoOpDexVerifier;
import app.morphe.patcher.patch.Patch;
import app.morphe.patcher.patch.PatchResult;
import java.io.File;
import java.util.*;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.flow.FlowKt;
import sofabaton.FeaturesKt;

/** Reuse the same patch objects, as a long-lived client can do. */
class RepeatPatch {
    public static void main(String[] args) throws Exception {
        var input = new File(args[0]);
        var work = new File(args[1]);
        var updates = FeaturesKt.getManualUpdatesPatch();
        var full = new LinkedHashSet<>(List.of(FeaturesKt.getBackupPatch(), updates,
                FeaturesKt.getLightingPatch(), FeaturesKt.getCataloguesPatch(),
                FeaturesKt.getAccountFreePatch()));
        apply(input, work, "full", full);
        apply(input, work, "reduced", Set.of(updates));
    }

    static void apply(File input, File work, String name, Set<Patch> selected) throws Exception {
        var config = new PatcherConfig(input, new File(work, name), Set.of(),
                NoOpDexVerifier.INSTANCE, null, "2.9.0", true, null, Map.of());
        try (var patcher = new Patcher(config)) {
            patcher.plusAssign(selected);
            var results = new ArrayList<PatchResult>();
            BuildersKt.<List<? extends PatchResult>>runBlocking(EmptyCoroutineContext.INSTANCE,
                    (scope, done) -> FlowKt.toList(patcher.invoke(p -> Unit.INSTANCE), results, done));
            if (results.isEmpty()) throw new IllegalStateException("No patches executed");
            for (var result : results) if (result.getException() != null) throw result.getException();
            var output = new File(work, name + ".apk");
            patcher.writeApk(output);
            if (name.equals("full")) rejectMissingBinding(input, output);
        }
    }

    // Drop the host field from the verifier's in-memory index, never the file.
    static void rejectMissingBinding(File input, File output) throws Exception {
        var check = new VerifyDex(input.getPath(), output.getPath(), VerifyDex.GROUPS);
        var identity = check.code(VerifyDex.EXT + "StockHub", "identity");
        check.links(identity, Set.of());
        String field = "Ld5;->OooO00o:Ls10;";
        if (check.symbols.get("Ld5;").remove(field) == null) throw new AssertionError(field);
        try {
            check.links(identity, Set.of());
            throw new AssertionError("Broken hub binding was accepted");
        } catch (IllegalStateException expected) {
            if (!expected.getMessage().contains("unresolved descriptor " + field)) throw expected;
        }
    }
}
