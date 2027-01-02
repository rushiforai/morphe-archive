package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val TINYASR_SO_RESOURCE = "native/arm64-v8a/libtinyasr_jni.so"
private const val TINYASR_SO_APK_PATH = "lib/arm64-v8a/libtinyasr_jni.so"

internal val ramblerLocalTinyAsrResourcePatch = resourcePatch(
    description = "Inject 16 KB aligned arm64-v8a TinyASR JNI library into Gboard.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        RamblerResourceStateStore.markSelected(this, RamblerFeature.LOCAL_TINYASR)
        val stream = RamblerTinyAsrPatchMarker::class.java.classLoader
            ?.getResourceAsStream(TINYASR_SO_RESOURCE)
            ?: throw PatchException("Missing bundled native library resource: $TINYASR_SO_RESOURCE")

        val outFile = get(TINYASR_SO_APK_PATH, copy = false)
        outFile.parentFile?.mkdirs()
        stream.use { input ->
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}

private object RamblerTinyAsrPatchMarker

@Suppress("unused")
val ramblerLocalTinyAsrPatch = bytecodePatch(
    name = "Rambler Offline Dictation",
    description = "Adds dictation that runs on your phone and works without internet, using Telegram's TinyASR.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerLocalTinyAsrResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.LOCAL_TINYASR)
    }
}
