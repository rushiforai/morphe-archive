package me.toidicakhia.patches.gnav.integrity

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.gnav.*
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME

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
            "Unexpected signature on Huawei Wear Engine fingerprint helper ${method.definingClass}->${method.name}(${method.parameterTypes.joinToString(
                "",
            )})${method.returnType}",
        )
    }

    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (impl.registerCount < 4) {
        throw PatchException(
            "Expected at least 4 registers (2 params + 2 locals) in ${method.definingClass}->${method.name}, found ${impl.registerCount}",
        )
    }

    method.addInstructions(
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

/**
 * Recognizes the GT and FIT watch series of the same HarmonyOS generations as the numeric
 * `HUAWEI WATCH 5/6/7` models (`pn3.b` / `gf3.b` already accept those). Device names such as
 * `HUAWEI WATCH GT 6-8A4` or `HUAWEI WATCH FIT 5` put the series token before the generation, so
 * the classifier's `HUAWEI WATCH <digit>` check misses them and G Navigation never tries the
 * HarmonyOS Next watch-app package (`com.gnavi.next`) fallback. Matching is case-insensitive and
 * accepts the raw device name with or without spacing between the series and generation.
 */
internal const val HUAWEI_WATCH_NEXT_MODEL_REGEX =
    "(?i)(?:.* )?HUAWEI WATCH (?:GT|FIT) ?[567](?![0-9A-Za-z])(?:[^0-9A-Za-z].*)?"

/**
 * Extends Huawei Wear Engine's watch-model compatibility gate
 * (`pn3->b(Ljava/lang/String;)Z` in 3.1, `gf3->b(Ljava/lang/String;)Z` in 3.0) so GT/FIT series
 * watches carrying a HarmonyOS Next generation (`[HUAWEI_WATCH_NEXT_MODEL_REGEX]`) are treated like
 * `HUAWEI WATCH 5/6/7`: they qualify for the `com.gnavi.next` peer-package fallback during the
 * Wear Engine connect handshake. Devices that do not match the regex keep the original result.
 */
internal fun patchHuaweiWearGenerationFallback(method: MutableMethod): Boolean {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) ||
        method.returnType != "Z" ||
        method.parameterTypes.size != 1 ||
        method.parameterTypes[0].toString() != "Ljava/lang/String;"
    ) {
        throw PatchException(
            "Unexpected signature on Huawei watch model classifier ${method.definingClass}->${method.name}(${method.parameterTypes.joinToString(
                "",
            )})${method.returnType}",
        )
    }

    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (impl.registerCount < 3) {
        throw PatchException(
            "Expected at least 3 registers (1 param + 2 locals) in ${method.definingClass}->${method.name}, found ${impl.registerCount}",
        )
    }

    method.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            const-string v1, "${HUAWEI_WATCH_NEXT_MODEL_REGEX}"
            invoke-virtual {v0, v1}, Ljava/lang/String;->matches(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :original_huawei_watch_model
            const/4 v0, 0x1
            return v0
            :original_huawei_watch_model
            nop
        """.trimIndent(),
    )
    return true
}
