/*
 * Google Flow (com.google.android.apps.labs.whisk) - disable Primes/Clearcut performance telemetry.
 *
 * The app ships Google's Primes performance-monitoring library, which collects network
 * timing, memory usage, CPU/battery stats, jank frames, and crash traces, then uploads
 * them as Clearcut snapshots (log source LABS_WHISK_ANDROID_PRIMES) via GMS.
 *
 * The single upload entry point is:
 *
 *   ClearcutMetricSnapshotTransmitter.a(Context, Llsg;) -> Lpdt;
 *
 * This class is NOT obfuscated — it ships under its real package path
 * com.google.android.libraries.performance.primes.transmitter.clearcut — so it can be
 * addressed directly. The method takes a Context and a Llsg; (snapshot config) and
 * returns a Lpdt; (a GoogleDataTransport Task). Stubbing it to return null means no
 * snapshot is ever uploaded.
 *
 * The Primes init registry (p000.lyl, R8 name) enumerates PRIMES as ordinal 2 and
 * WhiskApplication.onCreate iterates it. But the transmitter is the cleanest kill:
 * even if the init runs, the upload path is dead. No init code is touched, so the
 * app's startup sequence is undisturbed.
 *
 * What this kills:
 *   - PRIMES_STATS, NETWORK_USAGE, TIMER, MEMORY_USAGE, BATTERY_USAGE, CRASH,
 *     JANK, PACKAGE, TRACE, CUI metric snapshots
 *   - All uploads to GMS Clearcut under log source LABS_WHISK_ANDROID_PRIMES
 *
 * The LifeboatReceiver (process ':primes_lifeboat') is inert after this patch:
 * it still receives crash events, but the transmitter it would hand them to returns
 * null immediately.
 */
package app.morphe.patches.whisk

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val COMPATIBLE_PACKAGE = "com.google.android.apps.labs.whisk"

/**
 * The Clearcut metric snapshot transmitter — not obfuscated.
 * com.google.android.libraries.performance.primes.transmitter.clearcut.ClearcutMetricSnapshotTransmitter
 */
private const val CLEARCUT_TRANSMITTER =
    "Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;"

/**
 * The transmitter's upload method: a(Context, Llsg;) -> Lpdt;.
 * R8 may rename the method itself, but the class is stable, and this is the only
 * public method on that class returning a Lpdt; (a Task type).
 */
private const val TASK_RETURN = "Lpdt;"

/** Stubs this method to return null immediately. */
private fun MutableMethod.stubReturnNull() {
    val total = instructions.size
    removeInstructions(0, total)
    clearTryBlocks()
    addInstruction(0, "const/4 v0, 0x0")
    addInstruction(1, "return-object v0")
}

/**
 * Locates the Clearcut transmitter's upload method by shape:
 * the only method on the transmitter class that returns a Task type (Lpdt;).
 */
private fun BytecodePatchContext.clearcutTransmitterMethod(): MutableMethod {
    val cls = mutableClassDefByOrNull(CLEARCUT_TRANSMITTER)
        ?: error("ClearcutMetricSnapshotTransmitter not found in this build")

    // The upload method is the one that returns Lpdt; (a Task).
    // There should be exactly one such method.
    val candidates = cls.methods.filter { it.returnType == TASK_RETURN }
    check(candidates.size == 1) {
        "expected exactly one method returning $TASK_RETURN on $CLEARCUT_TRANSMITTER, " +
            "found ${candidates.size} — unsupported build"
    }
    return candidates.first()
}


private fun MutableMethod.clearTryBlocks() {
    val impl = this.implementation ?: return
    try {
        var cls: Class<*>? = impl::class.java
        while (cls != null) {
            try {
                val f = cls.getDeclaredField("tryBlocks")
                f.isAccessible = true
                (f.get(impl) as? MutableList<*>)?.clear()
                return
            } catch (nsf: NoSuchFieldException) {
                cls = cls.superclass
            }
        }
    } catch (e: Exception) {
        // best effort
    }
}

@Suppress("unused")
val disablePrimesTelemetry: Patch = bytecodePatch(
    name = "Disable Primes telemetry",
    description = "Stops Google Primes/Clearcut performance telemetry uploads, including network " +
        "timing, memory usage, battery stats, jank frames, and crash traces sent to GMS Clearcut " +
        "under log source LABS_WHISK_ANDROID_PRIMES. The LifeboatReceiver remains registered but " +
        "its upload path is dead.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        clearcutTransmitterMethod().stubReturnNull()
    }
}
