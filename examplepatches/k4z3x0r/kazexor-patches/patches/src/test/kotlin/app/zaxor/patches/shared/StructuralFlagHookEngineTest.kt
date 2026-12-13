/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.shared

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StructuralFlagHookEngineTest {

    @Test
    fun `framework and extension classes are strictly excluded`() {
        assertTrue(StructuralFlagHookEngine.isFrameworkOrExtensionClass("Lapp/zaxor/extension/instagram/InstagramMobileConfigLab;"))
        assertTrue(StructuralFlagHookEngine.isFrameworkOrExtensionClass("Landroid/content/SharedPreferences;"))
        assertTrue(StructuralFlagHookEngine.isFrameworkOrExtensionClass("Ljava/lang/Object;"))
        assertTrue(StructuralFlagHookEngine.isFrameworkOrExtensionClass("Lkotlin/Unit;"))

        assertFalse(StructuralFlagHookEngine.isFrameworkOrExtensionClass("Lcom/facebook/mobileconfig/MobileConfigUnsafeContext;"))
        assertFalse(StructuralFlagHookEngine.isFrameworkOrExtensionClass("Lcom/google/android/gms/phenotype/PhenotypeFlag;"))
        assertFalse(StructuralFlagHookEngine.isFrameworkOrExtensionClass("Lcom/spotify/remoteconfig/RemoteConfiguration;"))
    }

    @Test
    fun `Netflix DRM and Widevine classes are strictly denylisted`() {
        assertTrue(StructuralFlagHookEngine.isNetflixDrmSensitiveClass("Lcom/netflix/mediaclient/service/configuration/persistent/fastproperty/Config_FastProperty_Widevine;"))
        assertTrue(StructuralFlagHookEngine.isNetflixDrmSensitiveClass("Lcom/netflix/mediaclient/drm/NetflixMediaDrm;"))
        assertTrue(StructuralFlagHookEngine.isNetflixDrmSensitiveClass("Lcom/netflix/msl/crypto/MslCipher;"))
        assertTrue(StructuralFlagHookEngine.isNetflixDrmSensitiveClass("Lcom/netflix/mediaclient/service/esn/EsnProvider;"))

        assertFalse(StructuralFlagHookEngine.isNetflixDrmSensitiveClass("Lcom/netflix/mediaclient/service/configuration/persistent/fastproperty/Config_FastProperty_PlayerUi;"))
        assertFalse(StructuralFlagHookEngine.isNetflixDrmSensitiveClass("Lcom/netflix/mediaclient/service/configuration/persistent/ab/Config_Ab_Moments;"))
    }
}
