package app.template.patches.waze

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The versions of Waze that all patches were checked with. The patches find Waze's classes by what
 * does not change with each version, so others can work too, but need to be checked first.
 */
internal val COMPATIBILITY_WAZE = Compatibility(
    name = "Waze",
    packageName = "com.waze",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x34CCFF,
    targets = listOf(
        AppTarget(version = "5.30.5.0", description = "Beta version of Waze"),
        AppTarget(version = "5.30.0.0", isExperimental = true),
        AppTarget(version = "5.29.5.0"),
    )
)

/** The method as it is written in smali. */
internal val MethodReference.smali
    get() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
