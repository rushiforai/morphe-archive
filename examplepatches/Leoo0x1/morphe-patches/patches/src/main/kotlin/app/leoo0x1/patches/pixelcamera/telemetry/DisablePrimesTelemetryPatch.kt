package app.leoo0x1.patches.pixelcamera.telemetry

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.leoo0x1.patches.pixelcamera.shared.mutableMethod
import app.leoo0x1.patches.pixelcamera.shared.stubVoid
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * Google Primes is initialised in-process by `Lwtl`, which walks every `Lwwy` collector
 * extension (crash, native crash, app-exit, jank, network events, battery, storage stats
 * and more) and starts them. Events are sent through `Lxcy` and
 * `ClearcutMetricSnapshotTransmitter`, including the `:primes_lifeboat` crash snapshot
 * handoff.
 *
 * The constructor returns before the collector loop and the public API methods become
 * no-ops, so the uninitialised fields are never dereferenced. Both outbound snapshot
 * transmitters return an already-resolved future. The lifeboat receiver and both native
 * crash handler entry points are neutralised as well, so no crash capture thread starts
 * and `libnative_crash_handler_jni` is never loaded.
 */
@Suppress("unused")
val disablePrimesTelemetryPatch = patch(
    name = "Disable Google Primes telemetry",
    description = "Stops Pixel Camera's Google Primes stack from initialising its metric " +
        "collectors, logging network and app events, transmitting Clearcut metric " +
        "snapshots (including lifeboat crash uploads) and capturing native crashes. The " +
        "camera still captures and processes photos normally."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        // Lwtl.<init>: keep the super call, then return before assigning fields or
        // iterating the Lwwy collectors. The original body stays unreachable and valid.
        val primes = mutableMethod(
            "Lwtl;",
            "<init>",
            "Lwtu;",
            "Ladsx;",
            "Ladsx;",
            "Ladsx;",
            "Ladsx;",
            "Lymt;",
            "Lwdk;"
        )
        primes.addInstructions(1, "return-void")

        // Primes public API: startup hook, event logging and the two lifecycle hooks.
        mutableMethod("Lwtl;", "a").stubVoid()
        mutableMethod("Lwtl;", "b", "Lxae;").stubVoid()
        mutableMethod("Lwtl;", "c").stubVoid()
        mutableMethod("Lwtl;", "d").stubVoid()

        // Primes/Clearcut metric snapshot transmitters: return a resolved future
        // (Lzvl.a) instead of scheduling a Clearcut write.
        val returnResolvedFuture =
            "sget-object v0, Lzvl;->a:Lzvp;\nreturn-object v0"

        mutableMethod("Lxcy;", "b", "Laeqd;")
            .addInstructions(0, returnResolvedFuture)

        mutableMethod(
            "Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;",
            "a",
            "Landroid/content/Context;",
            "Lxcm;"
        ).addInstructions(0, returnResolvedFuture)

        // LifeboatReceiver.onReceive: ignore MetricSnapshot handoff broadcasts.
        mutableMethod(
            "Lcom/google/android/libraries/performance/primes/transmitter/LifeboatReceiver;",
            "onReceive",
            "Landroid/content/Context;",
            "Landroid/content/Intent;"
        ).stubVoid()

        // Wxb.a(): skip the foreground/background extension re-initialisation path.
        mutableMethod("Lwxb;", "a").stubVoid()

        // NativeCrashHandlerImpl: do not start the sidecar thread and do not load
        // libnative_crash_handler_jni / install signal handlers.
        val nativeCrashHandler =
            "Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;"
        mutableMethod(nativeCrashHandler, "a", "Lwxv;").stubVoid()
        mutableMethod(nativeCrashHandler, "b", "Lwxv;").stubVoid()
    }
}
