import app.morphe.patcher.Patcher;
import app.morphe.patcher.PatcherConfig;
import app.morphe.patcher.apk.ApkUtils;
import app.morphe.patcher.dex.NoOpDexVerifier;
import app.morphe.patcher.patch.Patch;
import app.morphe.patcher.patch.PatchLoader;
import app.morphe.patcher.patch.PatchKt;
import app.morphe.patcher.resource.CpuArchitecture;
import app.morphe.patcher.resource.coder.ArsclibResourceCoder;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;
import java.util.zip.ZipFile;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;

public class CheckDropsManagerRebuild {
    public static void main(String[] arguments) throws Exception {
        var input = new File(arguments[0]);
        var root = new File(arguments[2]);
        var workspace = new File(root, "workspace");
        // Patcher 2.7+ removed BytecodeMode; constructor now ends with progress and OBB map.
        var config = new PatcherConfig(input, new File(root, "temp"), Set.of(CpuArchitecture.ARM64_V8A),
            NoOpDexVerifier.INSTANCE, workspace, null, true, null, java.util.Map.of());
        var patches = new PatchLoader.Jar(Set.of(new File(arguments[1])));
        var patch = (Patch) patches.stream().filter(candidate -> candidate.getName().equals("Drops premium without ads"))
            .findFirst().orElseThrow();
        var clockFixture = PatchKt.rawResourcePatch("Check Drops asset persistence", "", false, builder -> {
            builder.execute(resourceContext -> {
                try {
                    var asset = resourceContext.get("assets/index.android.bundle", false);
                    var coderField = resourceContext.getClass().getDeclaredField("resourceCoder");
                    coderField.setAccessible(true);
                    var coder = (ArsclibResourceCoder) coderField.get(resourceContext);
                    var entry = coder.getFileSnapshotCache$morphe_patcher().entrySet().stream()
                        .filter(candidate -> candidate.getKey().endsWith("assets/index.android.bundle"))
                        .findFirst().orElseThrow(() -> new IllegalStateException("Asset snapshot missing"));
                    Object snapshot = entry.getValue();
                    var modifiedField = snapshot.getClass().getDeclaredField("lastModified");
                    modifiedField.setAccessible(true);
                    long originalTick = Math.max(System.currentTimeMillis(), asset.lastModified()) + 86_400_000;
                    Files.setLastModifiedTime(asset.toPath(), FileTime.fromMillis(originalTick));
                    modifiedField.set(snapshot, FileTime.fromMillis(originalTick));

                    patch.execute(resourceContext);

                    boolean advancedTimestamp = asset.lastModified() == originalTick + 1000;
                    Files.setLastModifiedTime(asset.toPath(), FileTime.fromMillis(originalTick + (advancedTimestamp ? 1000 : 0)));
                    System.out.println("Coarse timestamp simulation: explicitly advanced=" + advancedTimestamp);
                } catch (Exception exception) {
                    throw new IllegalStateException("Coarse timestamp regression setup failed", exception);
                }
                return Unit.INSTANCE;
            });
            return Unit.INSTANCE;
        });
        try (var patcher = new Patcher(config)) {
            patcher.plusAssign(Set.of(clockFixture));
            BuildersKt.runBlocking(EmptyCoroutineContext.INSTANCE, (scope, continuation) ->
                patcher.invoke(p -> Unit.INSTANCE).collect((result, collectorContinuation) -> {
                    if (result.getException() != null) {
                        throw new IllegalStateException("Patch failed", result.getException());
                    }
                    System.out.println("Patch execution succeeded: " + result.getPatch().getName());
                    return Unit.INSTANCE;
                }, continuation));
            var result = patcher.get();
            var resources = result.getResources();
            System.out.println("Resources APK: " + resources.getResourcesApk());
            System.out.println("Other resources: " + resources.getOtherResources());
            var output = resources.getResourcesApk();
            if (output == null) {
                output = new File(root, "result.apk");
                Files.copy(input.toPath(), output.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            ApkUtils.INSTANCE.applyTo(result, output);
            try (var archive = new ZipFile(output)) {
                byte[] bytes = archive.getInputStream(archive.getEntry("assets/index.android.bundle")).readAllBytes();
                String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
                System.out.println("Output Hermes SHA256: " + digest);
                if (!Set.of(
                    "bfec4f514e8847482907465b2a1eb373c68b60cf843758975325fd80f323c943", // 39.18
                    "b5d4f89e5f5d866d1f83e71ddc7e260908973ba0b580d26ad9679fa940834da9", // 39.23
                    "8463c6426dc75a4560dd06a5bdad072c0a81ab4cde806f7c5b758437371e460f" // 41.0
                ).contains(digest)) {
                    throw new IllegalStateException("Manager-style rebuild lost the asset mutation");
                }
            }
        }
    }
}
