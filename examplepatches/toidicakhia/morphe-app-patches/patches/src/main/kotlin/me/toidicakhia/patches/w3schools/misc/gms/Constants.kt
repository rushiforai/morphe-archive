// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/gms/Constants.kt
package me.toidicakhia.patches.w3schools.misc.gms

import me.toidicakhia.patches.w3schools.shared.Constants.W3S_PACKAGE_NAME
import me.toidicakhia.patches.w3schools.shared.Constants.W3S_SIGNATURE_SHA1
import org.w3c.dom.Document

// The GMS constants and MicroG helpers moved to shared/gms so other apps can
// reuse them. These aliases keep the existing W3Schools imports working.
internal typealias GmsConstants = me.toidicakhia.patches.shared.gms.GmsConstants

internal typealias MicroGREResourceSession = me.toidicakhia.patches.shared.gms.MicroGResourceSession

internal fun applyMicroGManifestEdits(
    doc: Document,
    vendorGroupId: String,
    permissionReplacements: Map<String, String>,
) {
    me.toidicakhia.patches.shared.gms.applyMicroGManifestEdits(
        doc,
        vendorGroupId,
        permissionReplacements,
        W3S_PACKAGE_NAME,
        W3S_SIGNATURE_SHA1,
    )
}

internal fun rewriteGmsString(
    value: String,
    exactReplacements: Map<String, String>,
    authorityReplacements: Map<String, String>,
): String? = me.toidicakhia.patches.shared.gms.rewriteGmsString(
    value,
    exactReplacements,
    authorityReplacements,
)
