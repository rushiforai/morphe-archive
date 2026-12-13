/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/test/kotlin/app/zaxor/patches/photos/PhotosLockedFolderFixTest.kt
// Kotlin / kotlin.test + JUnit 5 / Unit tests for structural Locked Folder (Mars) instant eligibility fix

package app.zaxor.patches.photos

import app.zaxor.patches.photos.system.PhotosLockedFolderFix
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PhotosLockedFolderFixTest {

    @Test
    fun `evaluator string matcher requires all 3 Mars eligibility anchors`() {
        assertTrue(
            PhotosLockedFolderFix.isMarsEligibilityEvaluatorStrings(
                setOf(
                    "com.google.android.apps.photos.mars.flags.eligibility",
                    "key_fully_managed",
                    "key_work_profile",
                ),
            ),
        )
        assertFalse(
            PhotosLockedFolderFix.isMarsEligibilityEvaluatorStrings(
                setOf("com.google.android.apps.photos.mars.flags.eligibility", "key_fully_managed"),
            ),
        )
    }

    @Test
    fun `unlock smali guards signed-out accounts and forces ready plus ELIGIBLE`() {
        val smali = PhotosLockedFolderFix.buildUnlockInstructions(
            acctReg = 14,
            readyReg = 7,
            statusReg = 9,
            statusEnumType = "Laoos;",
            eligibleFieldName = "e",
        )
        assertNotNull(smali)
        assertTrue(smali.contains("if-ltz v14, :kazexor_mars_skip_unlock"))
        assertTrue(smali.contains("const/4 v7, 0x1"))
        assertTrue(smali.contains("sget-object v9, Laoos;->e:Laoos;"))
        assertNull(
            PhotosLockedFolderFix.buildUnlockInstructions(
                acctReg = 16,
                readyReg = 7,
                statusReg = 9,
                statusEnumType = "Laoos;",
                eligibleFieldName = "e",
            ),
        )
    }
}
