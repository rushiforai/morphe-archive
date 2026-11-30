package app.zeldrisho.patches.zalo.ads

import app.morphe.patcher.patch.resourcePatch
import app.zeldrisho.patches.shared.resources.stripAdIdPermissions
import app.zeldrisho.patches.shared.Constants.COMPATIBILITY_ZALO

/**
 * Strips Zalo's advertising-id manifest entries so the Play advertising ID
 * cannot be read.
 *
 * Every in-app reader fails closed — `ra0/a` falls back to
 * `"unknown"`, `u52/g` and `com/adtima/d` catch the lookup failure, and the
 * companion "Disable Zalo ads" patch reports limit-ad-tracking opted-out
 * without calling the Play API at all. GMS-internal callers are SDK
 * plumbing, not app surfaces. See batch2-evidence.md §2.
 */
@Suppress("unused")
val removeZaloAdIdPatch = resourcePatch(
    name = "Bỏ quyền mã quảng cáo",
    description = "Xóa quyền truy cập mã quảng cáo Android.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    execute {
        document("AndroidManifest.xml").use { document ->
            stripAdIdPermissions(document)
        }
    }
}
