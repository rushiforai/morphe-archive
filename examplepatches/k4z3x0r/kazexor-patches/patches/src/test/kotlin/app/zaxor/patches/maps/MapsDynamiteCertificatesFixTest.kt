/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.maps

import app.zaxor.patches.maps.system.MapsDynamiteCertificatesFix
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MapsDynamiteCertificatesFixTest {

    @Test
    fun matchesGoogleCertificatesEnsureInitializedByModuleAndImplStringsOnly() {
        assertTrue(
            MapsDynamiteCertificatesFix.isGoogleCertificatesEnsureInitStrings(
                setOf(
                    "com.google.android.gms.googlecertificates",
                    "com.google.android.gms.common.GoogleCertificatesImpl",
                    "com.google.android.gms.common.internal.IGoogleCertificatesApi",
                ),
            ),
        )
        assertFalse(
            MapsDynamiteCertificatesFix.isGoogleCertificatesEnsureInitStrings(
                setOf("com.google.android.gms.googlecertificates"),
            ),
        )
        assertFalse(
            MapsDynamiteCertificatesFix.isGoogleCertificatesEnsureInitStrings(
                setOf("com.google.android.gms.common.GoogleCertificatesImpl"),
            ),
        )
    }

    @Test
    fun matchesDynamiteModuleInstantiateSignatureAndRejectsUnrelatedMethods() {
        assertTrue(
            MapsDynamiteCertificatesFix.isDynamiteInstantiateSignature(
                parameterTypes = listOf("Ljava/lang/String;"),
                returnType = "Landroid/os/IBinder;",
                strings = setOf("Failed to instantiate module class: "),
                callsClassNewInstance = true,
            ),
        )
        assertFalse(
            MapsDynamiteCertificatesFix.isDynamiteInstantiateSignature(
                parameterTypes = listOf("Ljava/lang/String;"),
                returnType = "Landroid/os/IBinder;",
                strings = setOf("Failed to instantiate module class: "),
                callsClassNewInstance = false,
            ),
        )
        assertFalse(
            MapsDynamiteCertificatesFix.isDynamiteInstantiateSignature(
                parameterTypes = listOf("Ljava/lang/String;", "I"),
                returnType = "Landroid/os/IBinder;",
                strings = setOf("Failed to instantiate module class: "),
                callsClassNewInstance = true,
            ),
        )
    }

    @Test
    fun addsRuntimeExceptionCatchOnlyWhenClassNotFoundIsPresentAndRuntimeAbsent() {
        assertTrue(
            MapsDynamiteCertificatesFix.shouldAddRuntimeCatch(
                setOf(
                    "Ljava/lang/ClassNotFoundException;",
                    "Ljava/lang/InstantiationException;",
                    "Ljava/lang/IllegalAccessException;",
                ),
            ),
        )
        assertFalse(
            MapsDynamiteCertificatesFix.shouldAddRuntimeCatch(
                setOf(
                    "Ljava/lang/ClassNotFoundException;",
                    "Ljava/lang/RuntimeException;",
                ),
            ),
        )
        assertFalse(
            MapsDynamiteCertificatesFix.shouldAddRuntimeCatch(
                setOf("Ljava/io/IOException;"),
            ),
        )
    }
}
