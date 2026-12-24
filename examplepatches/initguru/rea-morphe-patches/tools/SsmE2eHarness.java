import app.morphe.patcher.Patcher;
import app.morphe.patcher.PatcherConfig;
import app.morphe.patcher.PackageMetadata;
import app.morphe.patcher.dex.NoOpDexVerifier;
import app.morphe.patcher.patch.AppTarget;
import app.morphe.patcher.patch.Compatibility;
import app.morphe.patcher.patch.Option;
import app.morphe.patcher.patch.Patch;
import app.morphe.patcher.patch.PatchLoader;
import app.morphe.patcher.patch.PatchResult;
import java.io.File;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;

/**
 * Loads a built Morphe .mpp bundle, runs its patches through the real Patcher, and writes an APK.
 *
 * Usage: SsmE2eHarness <input.apk> <patches.mpp> <output.apk> <temporary-directory> [option=value]
 */
public final class SsmE2eHarness {
    public static void main(String[] args) throws Exception {
        if (args.length != 4 && args.length != 5) {
            throw new IllegalArgumentException(
                "Usage: SsmE2eHarness <input.apk> <patches.mpp> <output.apk> "
                    + "<temporary-directory> [option=value]"
            );
        }
        File inputApk = new File(args[0]);
        File patchesFile = new File(args[1]);
        File outputApk = new File(args[2]);
        File temporaryDirectory = new File(args[3]);
        String overrideKey = null;
        String overrideRawValue = null;
        if (args.length == 5) {
            int separator = args[4].indexOf('=');
            if (separator <= 0 || separator == args[4].length() - 1) {
                throw new IllegalArgumentException("Option override must be key=value: " + args[4]);
            }
            overrideKey = args[4].substring(0, separator);
            overrideRawValue = args[4].substring(separator + 1);
        }

        long startedNanos = System.nanoTime();
        Set<Patch> loadedPatches = new PatchLoader.Jar(Collections.singleton(patchesFile));
        System.out.println("Loaded patches: " + loadedPatches.size());

        PatcherConfig config = new PatcherConfig(
            inputApk,
            temporaryDirectory,
            Collections.emptySet(),
            NoOpDexVerifier.INSTANCE,
            null,
            null,
            false,
            null,
            Collections.emptyMap()
        );
        AtomicReference<Throwable> failure = new AtomicReference<>();
        try (Patcher patcher = new Patcher(config)) {
            PackageMetadata metadata = patcher.getContext().getPackageMetadata();
            String inputPackage = metadata.getPackageName();
            String inputVersionName = metadata.getVersionName();
            Long inputVersionCode = parseVersionCode(metadata.getVersionCode());
            System.out.println("Input: package=" + inputPackage
                + " versionName=" + inputVersionName
                + " versionCode=" + metadata.getVersionCode());

            Set<Patch> patches = new LinkedHashSet<>();
            for (Patch patch : loadedPatches) {
                if (isCompatible(patch, inputPackage, inputVersionName, inputVersionCode)) {
                    patches.add(patch);
                } else {
                    System.out.println("Skipping incompatible patch: " + patch.getName());
                }
            }
            if (patches.isEmpty()) {
                throw new IllegalArgumentException(
                    "No loaded patch is compatible with " + inputPackage + " " + inputVersionName
                );
            }

            boolean overrideApplied = false;
            for (Patch patch : patches) {
                System.out.println("Patch: " + patch.getName()
                    + " default=" + patch.getDefault()
                    + " compatibility=" + patch.getCompatibility());
                if (patch.getOptions().containsKey("bumpVersionCode")) {
                    Option<?> bumpVersionCode = patch.getOptions().get("bumpVersionCode");
                    System.out.println("Option bumpVersionCode=" + bumpVersionCode.getValue());
                }
                if (overrideKey != null && patch.getOptions().containsKey(overrideKey)) {
                    Option<?> option = patch.getOptions().get(overrideKey);
                    Object value = convertOptionValue(option, overrideRawValue);
                    patch.getOptions().set(overrideKey, value);
                    overrideApplied = true;
                    System.out.println("Override " + overrideKey + "=" + option.getValue());
                }
            }
            if (overrideKey != null && !overrideApplied) {
                throw new IllegalArgumentException(
                    "No compatible loaded patch has option: " + overrideKey
                );
            }

            patcher.plusAssign(patches);
            Flow<PatchResult> results = patcher.invoke(patch -> Unit.INSTANCE);
            BuildersKt.runBlocking(
                EmptyCoroutineContext.INSTANCE,
                (CoroutineScope scope, Continuation<? super Unit> continuation) ->
                    results.collect(new FlowCollector<PatchResult>() {
                        @Override
                        public Object emit(
                            PatchResult result,
                            Continuation<? super Unit> emitContinuation
                        ) {
                            System.out.println(
                                "Patch result: " + result.getPatch()
                                    + " exception=" + result.getException()
                            );
                            if (result.getException() != null) {
                                failure.compareAndSet(null, result.getException());
                            }
                            return Unit.INSTANCE;
                        }
                    }, continuation)
            );
            if (failure.get() != null) {
                throw new RuntimeException(failure.get());
            }
            patcher.writeApk(outputApk);
        }
        long elapsedMillis = (System.nanoTime() - startedNanos) / 1_000_000L;
        System.out.println("Output: " + outputApk.getAbsolutePath()
            + " bytes=" + outputApk.length()
            + " elapsed_ms=" + elapsedMillis);
    }

    private static boolean isCompatible(
        Patch patch,
        String packageName,
        String versionName,
        Long versionCode
    ) {
        List<Compatibility> compatibilities = patch.getCompatibility();
        if (compatibilities == null || compatibilities.isEmpty()) {
            return true;
        }
        for (Compatibility compatibility : compatibilities) {
            if (!packageName.equals(compatibility.getPackageName())) {
                continue;
            }
            List<AppTarget> targets = compatibility.getTargets();
            if (targets == null || targets.isEmpty() || compatibility.supports(versionName, versionCode)) {
                return true;
            }
        }
        return false;
    }

    private static Long parseVersionCode(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Object convertOptionValue(Option<?> option, String rawValue) {
        Object current = option.getValue();
        if (current instanceof Boolean) {
            if (!"true".equals(rawValue) && !"false".equals(rawValue)) {
                throw new IllegalArgumentException(
                    "Option " + option.getKey() + " expects true or false, got: " + rawValue
                );
            }
            return Boolean.parseBoolean(rawValue);
        }
        if (current instanceof Integer) {
            return Integer.parseInt(rawValue);
        }
        if (current instanceof Long) {
            return Long.parseLong(rawValue);
        }
        if (current instanceof String) {
            return rawValue;
        }
        throw new IllegalArgumentException(
            "Unsupported value type for option " + option.getKey() + ": "
                + (current == null ? "null" : current.getClass().getName())
        );
    }
}
