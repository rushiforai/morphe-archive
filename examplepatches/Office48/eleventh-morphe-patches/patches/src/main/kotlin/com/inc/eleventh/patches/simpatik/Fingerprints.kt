package com.inc.eleventh.patches.simpatik

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.inc.eleventh.patches.shared.Constants

/**
 * Fingerprint ke method publik di LocationHelper extension.
 * Dipakai hanya untuk memastikan class/method tidak dihapus R8.
 */
internal object LocationHelperGetLatFingerprint : Fingerprint(
    definingClass = Constants.EXTENSION_CLASS_DESCRIPTOR,
    name = "getLat",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "D",
    parameters = listOf("Landroid/location/Location;"),
)

internal object LocationHelperGetLonFingerprint : Fingerprint(
    definingClass = Constants.EXTENSION_CLASS_DESCRIPTOR,
    name = "getLon",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "D",
    parameters = listOf("Landroid/location/Location;"),
)

internal object LocationHelperGetAccuracyFingerprint : Fingerprint(
    definingClass = Constants.EXTENSION_CLASS_DESCRIPTOR,
    name = "getAccuracy",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "F",
    parameters = listOf(),
)

internal object LocationHelperSetBaseLatFingerprint : Fingerprint(
    definingClass = Constants.EXTENSION_CLASS_DESCRIPTOR,
    name = "setBaseLat",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("D"),
)

internal object LocationHelperSetBaseLonFingerprint : Fingerprint(
    definingClass = Constants.EXTENSION_CLASS_DESCRIPTOR,
    name = "setBaseLon",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("D"),
)