package app.template.patches.camscanner.ads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.camscanner.AppInterceptorFingerprint
import app.template.patches.camscanner.ItemHolderInterceptorFingerprint
import app.template.patches.camscanner.PositionInterceptorFingerprint
import app.template.patches.camscanner.SourceInterceptorFingerprint
import app.template.patches.camscanner.misc.signature.resignedBuildPatch
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER

/**
 * CamScanner routes every ad request through four interceptor classes. The Kotlin bridge method
 * (Context, Object, Object) -> boolean is what `ItemRequestHolder` / `AbsPositionAdapter` call
 * before issuing a request; returning true aborts the request for the launch, banner, doc-list,
 * scan-done and rewarded positions without removing any SDK or breaking view inflation.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads.",
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    dependsOn(resignedBuildPatch)

    execute {
        AppInterceptorFingerprint.method.returnEarly(true)
        PositionInterceptorFingerprint.method.returnEarly(true)
        ItemHolderInterceptorFingerprint.method.returnEarly(true)
        SourceInterceptorFingerprint.method.returnEarly(true)
    }
}
