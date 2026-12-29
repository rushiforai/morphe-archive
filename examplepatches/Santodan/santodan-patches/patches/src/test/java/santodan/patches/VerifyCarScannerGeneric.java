package santodan.patches;

import java.util.Arrays;
import java.util.zip.ZipFile;

/**
 * Proves the experimental structural fallback reproduces the reviewed exact
 * 2.2.52 and 2.2.64 transforms byte-for-byte, and that it fails safe on
 * malformed input. The locator works by structure and must agree with the
 * exact transforms for both builds.
 */
public final class VerifyCarScannerGeneric {
    public static void main(String[] args) throws Exception {
        for (String apkPath : args) verify(apkPath);
    }

    private static void verify(String apkPath) throws Exception {
        byte[] store, aot, guard, decoder;
        try (ZipFile apk = new ZipFile(apkPath)) {
            store = apk.getInputStream(apk.getEntry(CarScannerGeneric.ENTRY)).readAllBytes();
            aot = apk.getInputStream(apk.getEntry(CarScannerGeneric.AOT_ENTRY)).readAllBytes();
            guard = apk.getInputStream(apk.getEntry(CarScannerGeneric.GUARD_ENTRY)).readAllBytes();
            decoder = apk.getInputStream(apk.getEntry(CarScannerGeneric.DECODER_ENTRY)).readAllBytes();
        }

        boolean exact252 = CarScanner252.matchesStore(store);
        boolean exact264 = CarScanner264.matchesStore(store);
        if (exact252 == exact264)
            throw new AssertionError("Unexpected Car Scanner build: " + apkPath);
        String version = exact252 ? "2.2.52" : "2.2.64";

        var generic = CarScannerGeneric.patch(store, aot, guard);
        byte[] genericDecoder = CarScannerGeneric.patchDecoder(decoder);

        if (exact252) {
            var exact = CarScanner252.patch(store, aot, guard);
            byte[] exactDecoder = CarScanner252.patchDecoder(decoder);
            compare(generic.store(), generic.aot(), generic.guard(), genericDecoder,
                exact.store(), exact.aot(), exact.guard(), exactDecoder, version);
            VerifyCarScanner252.verify(store, generic.store());
            VerifyCarScanner252.verifyNative(aot, generic.aot(), guard, generic.guard());
            VerifyCarScanner252.verifyDecoder(decoder, genericDecoder);
        } else {
            var exact = CarScanner264.patch(store, aot, guard);
            byte[] exactDecoder = CarScanner264.patchDecoder(decoder);
            compare(generic.store(), generic.aot(), generic.guard(), genericDecoder,
                exact.store(), exact.aot(), exact.guard(), exactDecoder, version);
            VerifyCarScanner264.verify(store, generic.store());
            VerifyCarScanner264.verifyNative(aot, generic.aot(), guard, generic.guard());
            VerifyCarScanner264.verifyDecoder(decoder, genericDecoder);
        }

        // Rejection: a truncated or non-XABA store must fail safe, never write.
        reject(new byte[32], aot, guard);
        byte[] noXaba = store.clone(); noXaba[16384] ^= 0xff;
        reject(noXaba, aot, guard);

        // Input is never mutated by a successful run.
        byte[][] fresh;
        try (ZipFile apk = new ZipFile(apkPath)) {
            fresh = new byte[][] {
                apk.getInputStream(apk.getEntry(CarScannerGeneric.ENTRY)).readAllBytes(),
                apk.getInputStream(apk.getEntry(CarScannerGeneric.AOT_ENTRY)).readAllBytes(),
                apk.getInputStream(apk.getEntry(CarScannerGeneric.GUARD_ENTRY)).readAllBytes(),
            };
        }
        if (!Arrays.equals(store, fresh[0]) || !Arrays.equals(aot, fresh[1]) || !Arrays.equals(guard, fresh[2]))
            throw new AssertionError("Input mutated");

        System.out.println("PASS: experimental generic fallback reproduces the exact " + version
            + " store/AOT/guard/decoder (structural metadata + method-address-table lookup), "
            + "passes all exact structural checks, and fails safe on malformed input");
    }

    private static void compare(byte[] genericStore, byte[] genericAot, byte[] genericGuard, byte[] genericDecoder,
                                byte[] exactStore, byte[] exactAot, byte[] exactGuard, byte[] exactDecoder, String version) {
        if (!Arrays.equals(genericStore, exactStore))
            throw new AssertionError("Generic store differs from exact " + version + " store");
        if (!Arrays.equals(genericAot, exactAot))
            throw new AssertionError("Generic AOT differs from exact " + version + " AOT");
        if (!Arrays.equals(genericGuard, exactGuard))
            throw new AssertionError("Generic guard differs from exact " + version + " guard");
        if (!Arrays.equals(genericDecoder, exactDecoder))
            throw new AssertionError("Generic decoder differs from exact " + version + " decoder");
    }

    private static void reject(byte[] store, byte[] aot, byte[] guard) {
        try { CarScannerGeneric.patch(store, aot, guard); }
        catch (RuntimeException expected) { return; }
        throw new AssertionError("Malformed store accepted by generic fallback");
    }
}
