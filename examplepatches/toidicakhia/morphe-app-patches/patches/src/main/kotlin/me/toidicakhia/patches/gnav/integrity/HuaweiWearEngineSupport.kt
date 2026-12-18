package me.toidicakhia.patches.gnav.integrity

import me.toidicakhia.patches.gnav.*
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Spoofs Huawei Wear Engine's `PackageUtil` SHA-256 package fingerprint helper
 * (`Lcom/huawei/wearengine/utils/b;->a(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;`)
 * so queries for `"com.gnavigation.mobile"` return the uppercase 64-character release SHA-256 hex digest
 * matching `HexUtil.encodeHexString(digest, true)`, while leaving lookups for all other packages untouched.
 */
internal fun patchHuaweiWearEngineFingerprint(method: MutableMethod): Boolean {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) ||
        method.returnType != "Ljava/lang/String;" ||
        method.parameterTypes.size != 2 ||
        method.parameterTypes[0].toString() != "Landroid/content/Context;" ||
        method.parameterTypes[1].toString() != "Ljava/lang/String;"
    ) {
        throw PatchException(
            "Unexpected signature on Huawei Wear Engine fingerprint helper ${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}",
        )
    }

    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (impl.registerCount < 4) {
        throw PatchException(
            "Expected at least 4 registers (2 params + 2 locals) in ${method.definingClass}->${method.name}, found ${impl.registerCount}",
        )
    }

    method.addInstructionsWithLabels(
        0,
        """
            const-string v0, "${GNAV_PACKAGE_NAME}"
            move-object/from16 v1, p1
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :original_huawei_fp
            const-string v0, "${GNAV_SIGNATURE_SHA256_UPPER}"
            return-object v0
            :original_huawei_fp
            nop
        """.trimIndent(),
    )
    return true
}
