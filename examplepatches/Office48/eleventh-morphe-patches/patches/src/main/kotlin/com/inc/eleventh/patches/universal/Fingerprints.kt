package com.inc.eleventh.patches.universal

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.inc.eleventh.patches.shared.Constants

/**
 * Fingerprint opsional ke method getter konfigurasi pada LocationHelper.
 * Tidak memakai <clinit> karena compiler/R8 dapat mengoptimalkan atau menghapus
 * static initializer jika field di-inline.
 *
 * Pastikan extensions/proguard-rules.pro menyimpan class & method publik berikut:
 *  - Lcom/inc/eleventh/extension/LocationHelper;->getBaseLat()D
 *  - Lcom/inc/eleventh/extension/LocationHelper;->getBaseLon()D
 *  - Lcom/inc/eleventh/extension/LocationHelper;->getRadius()D
 *  - Lcom/inc/eleventh/extension/LocationHelper;->getLat()D
 *  - Lcom/inc/eleventh/extension/LocationHelper;->getLon()D
 */
internal object LocationHelperGetBaseLatFingerprint : Fingerprint(
    definingClass = Constants.EXTENSION_CLASS_DESCRIPTOR,
    name = "getBaseLat",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "D",
    parameters = listOf(),
)

internal object LocationHelperGetBaseLonFingerprint : Fingerprint(
    definingClass = Constants.EXTENSION_CLASS_DESCRIPTOR,
    name = "getBaseLon",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "D",
    parameters = listOf(),
)

internal object LocationHelperGetRadiusFingerprint : Fingerprint(
    definingClass = Constants.EXTENSION_CLASS_DESCRIPTOR,
    name = "getRadius",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "D",
    parameters = listOf(),
)
