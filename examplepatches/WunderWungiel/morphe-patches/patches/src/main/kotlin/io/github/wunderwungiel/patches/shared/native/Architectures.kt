package io.github.wunderwungiel.patches.shared.native

import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.PatchAvailability

/** For patches selected by default that edit native code: hides them for ABIs they do not cover. */
internal fun enabledOnlyFor(vararg supported: ApkArchitecture) = AvailabilityResolver { _, architecture ->
    // Universal means that the app has no native code or that its ABI is not known yet.
    if (architecture == ApkArchitecture.UNIVERSAL || architecture in supported) PatchAvailability.ENABLED
    else PatchAvailability.UNAVAILABLE
}

internal val arm64Only = enabledOnlyFor(ApkArchitecture.ARM64_V8A)
internal val armOnly = enabledOnlyFor(ApkArchitecture.ARM64_V8A, ApkArchitecture.ARMEABI_V7A)
