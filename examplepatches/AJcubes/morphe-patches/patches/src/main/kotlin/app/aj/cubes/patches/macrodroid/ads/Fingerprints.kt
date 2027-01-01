package app.aj.cubes.patches.macrodroid.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object AdvertGateFingerprint : Fingerprint(
    definingClass = "Lcom/arlosoft/macrodroid/advert/AdvertActivity;",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("canShowAdverts"),
)

object AdvertFallbackLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/arlosoft/macrodroid/advert/AdvertActivity;",
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("has_replaced_real_advert"),
)

object AdvertCompanionEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf("canShowAdverts"),
)
