package io.github.relationblip.patches.yandexweather

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

object AdvertConfigParseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "L",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(
        string("seralizer")
    )
)

object AdExperimentHelperConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("L", "L", "L", "L"),
    filters = listOf(
        string("log"),
        string("adSlot"),
        string("featureConfigManagers")
    )
)

object PassportSignatureCheckFingerprint : Fingerprint(
    name = "invokeSuspend",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("Internal error, application signature mismatch")
    )
)

object NowcastAppendAdsParamsFingerprint : Fingerprint(
    name = "invokeSuspend",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { _, classDef ->
        classDef.annotations.any { ann ->
            ann.elements.any { el ->
                (el.value as? StringEncodedValue)?.value ==
                    "ru.yandex.weatherplugin.newui.nowcast.api.NowcastManager\$appendAdsParams\$2"
            }
        }
    }
)

object MainScreenContentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("onAboutMeteumClicked"),
        string("onBottomAdsTopYChanged")
    )
)