package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val meteoFranceCompatibility = Compatibility(
    name = "Météo-France",
    packageName = "fr.meteo",
    targets = listOf(AppTarget(version = "8.8.0")),
)

// Match each read by owner and field. Unrelated SDKs share the same holder classes.
internal fun restoreStartupString(owner: String, field: String, value: String) {
    val fingerprint = Fingerprint(
        definingClass = owner,
        filters = listOf(fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = field.substringBefore("->"),
            name = field.substringAfter("->"),
            type = "Ljava/lang/String;",
        )),
    )
    restoreStringReads(fingerprint, value)
}

internal fun restoreStringReads(fingerprint: Fingerprint, value: String, expectedReads: Int = 1) {
    val match = fingerprint.match()
    val reads = match.instructionMatches
    check(reads.size == expectedReads) {
        "Expected $expectedReads string reads in ${match.method.definingClass}->${match.method.name}, found ${reads.size}"
    }
    for (read in reads.asReversed()) {
        val register = read.getInstruction<OneRegisterInstruction>().registerA
        match.method.replaceInstruction(read.index, "const-string v$register, \"$value\"")
    }
}

// Accept the 8.8.0 reflective wrappers and the earlier superclass-only patches.
// Refuse to overwrite any lifecycle body that already performs other work.
internal fun MutableMethod.checkLifecycleStub() {
    val body = requireNotNull(implementation).instructions
    val calls = body.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
    val call = calls.singleOrNull() ?: error("Unexpected call count in $definingClass->$name")
    val reflective = call.definingClass == "Ljava/lang/reflect/Method;" && call.name == "invoke" &&
        body.all { it.opcode in setOf(Opcode.CONST, Opcode.CONST_4, Opcode.NEW_ARRAY,
            Opcode.APUT_OBJECT, Opcode.SGET_OBJECT, Opcode.INVOKE_VIRTUAL,
            Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_VOID) }
    val bridge = body.size == 2 && body.last().opcode == Opcode.RETURN_VOID && (
        (call.definingClass == "Landroid/app/Application;" && call.name == "onCreate") ||
            (call.definingClass == definingClass && call.name.startsWith(name + "\$"))
    )
    check(reflective || bridge) { "Unexpected lifecycle body in $definingClass->$name" }
}


private fun restoreLaunchResources() {
    restoreStartupString(
        "Lbl;",
        "Lkotlinx/coroutines/sync/JGVy/YpcMFOuem;->VmAuiBfHMDeFd",
        " ",
    )
    restoreStartupString(
        "Lu64;",
        "Lcom/google/android/gms/location/XwD/ENamhfpMhb;->MoCVRZZizc",
        "minutesOfHour",
    )
    restoreStartupString(
        "Lbz0;",
        "Lfr/meteo/usecase/tide/ggzR/AAHQXFK;->LftWQm",
        "dayOfYear",
    )
    restoreStartupString(
        "Lu1;",
        "Lfr/meteo/usecase/ephemeris/Tn/HRNWygdQnKqj;->hrLnUeoiFbbCzAi",
        "listeners",
    )
    restoreStartupString(
        "Lcom/google/android/play/core/install/InstallException;",
        "Lokhttp3/internal/publicsuffix/kSi/jMKAgnriLQ;->DoVXelQQFE",
        "Install error (%d): %s",
    )
    restoreStartupString(
        "Lokhttp3/internal/connection/RealCall\$AsyncCall;",
        "Lcom/google/android/gms/common/moduleinstall/JW/UMfURWfgCtfuIR;->GZkoHDUD",
        "OkHttp ",
    )
    restoreStartupString(
        "Lfr/meteo/usecase/notifications/models/NotificationPreferencesItem\$\$serializer;",
        "Landroidx/work/impl/foreground/AT/DraO;->wAvB",
        "locationBasedItem",
    )
    restoreStartupString(
        "Lfr/meteo/usecase/crowdsourcing/models/CrowdsourcingPreferencesItem\$\$serializer;",
        "Lio/didomi/iabtcf/encoder/exceptions/efTY/StrEcdknMHLY;->cyzTDDQMe",
        "id",
    )
    restoreStartupString(
        "Lfr/meteo/usecase/warning/models/RedWarningPreferencesItem\$\$serializer;",
        "Lcom/google/android/material/resources/qP/Pmwhel;->QhFOcHbDnFW",
        "fr.meteo.usecase.warning.models.RedWarningPreferencesItem",
    )
    restoreStartupString(
        "Lfr/meteo/business/appConfig/UpdateDto\$\$serializer;",
        "Lcom/google/android/material/switchmaterial/UjjF/xeQnQsEkScsp;->sgXEh",
        "ios",
    )
    restoreStartupString(
        "Lfr/meteo/business/appConfig/RainColorsDto\$\$serializer;",
        "Lfr/meteo/screens/crowdsourcing/pictureDetail/QxI/kKlL;->kcESokDdyVcM",
        "none",
    )
    restoreStartupString(
        "Lfr/meteo/usecase/onboarding/OnboardingPreferences;",
        "Lkotlin/reflect/rj/CnJznMwlWScsH;->GZCkwADAk",
        // Inferred from the other *_MF_KEY preference names.
        "ONBOARDING_MF_KEY",
    )
    restoreStartupString(
        "Lfr/meteo/settings/config/Config;",
        "Lcom/google/android/material/resources/qP/Pmwhel;->dplTPOMyIfbfAc",
        "config.json",
    )
    restoreStartupString(
        "Ltg0;",
        "Lfr/meteo/api/common/repositories/marine/ZN/ZGlAA;->BHxwhLc",
        "Adobe RGB (1998)",
    )
    restoreStartupString(
        "Ltg0;",
        "Lfr/meteo/widget/core/models/MZhv/FQWXEzosN;->WJzAEphBSGLjp",
        "None",
    )
}

internal fun restoreAppStrings() {
    restoreNavigationStrings()
    restoreWeatherStrings()
    restoreLibraryStrings()
    restoreConsentAndOnboardingStrings()
    restoreLaunchResources()
}

private fun restoreNavigationStrings() {
    // Firefox rejects a null header key when Custom Tabs passes the locale.
    restoreStartupString(
        "Lww0;",
        "Lfr/meteo/features/launchCityConfig/components/qRw/AFxyWT;->xfM",
        "Accept-Language",
    )
    restoreStartupString(
        "Lz10;",
        "Lorg/koin/core/module/oXoW/oZaYgIOpj;->RED",
        "true",
    )
    restoreStartupString(
        "Lfr/meteo/screens/notification/NotificationRoutes\$Vigilance;",
        "Lcom/google/android/gms/common/moduleinstall/JW/UMfURWfgCtfuIR;->jCs",
        "fr.meteo.screens.notification.NotificationRoutes.Vigilance",
    )
    restoreStartupString(
        "Lfr/meteo/screens/home/HomeUiState;",
        "Lkotlin/reflect/rj/CnJznMwlWScsH;->tAvFRBBFGa",
        "",
    )
    restoreStartupString(
        "Lfr/meteo/screens/home/navigation/HomeRoutes\$Search;",
        "Lkotlinx/coroutines/sync/JGVy/YpcMFOuem;->CSJUFe",
        "fr.meteo.screens.home.navigation.HomeRoutes.Search",
    )
    restoreStartupString(
        "Lfr/meteo/screens/CoreRoutes\$PdfViewer\$\$serializer;",
        "Lokhttp3/internal/publicsuffix/kSi/jMKAgnriLQ;->GjsYMpeakMo",
        "fr.meteo.screens.CoreRoutes.PdfViewer",
    )
    restoreStartupString(
        "Lfr/meteo/screens/crowdsourcing/CrowdsourcingTabRoutes\$Map\$\$serializer;",
        "Lcom/google/android/gms/common/util/concurrent/uLA/tyZdN;->XChQO",
        "fr.meteo.screens.crowdsourcing.CrowdsourcingTabRoutes.Map",
    )
    restoreStartupString(
        "Lfr/meteo/screens/home/menu/DrawerRoute\$Screen\$\$serializer;",
        "Lcom/google/maps/android/compose/streetview/ejTn/tRUYvanEDLs;->zIsCxqQQjuSAcC",
        "route",
    )
    restoreStartupString(
        "Lfr/meteo/screens/mountain/MountainRoutes\$MountainSubLevel\$\$serializer;",
        "Lio/didomi/sdk/exceptions/DVP/plEY;->sKRQVrtJMHBTi",
        "title",
    )
    restoreStartupString(
        "Lwx3;",
        "Lfr/meteo/usecase/vigieau/models/RxG/XwiNHTnACViu;->veaRswlXt",
        "([?]|#|\$)",
    )
    restoreStartupString(
        "Lwx3;",
        "Lio/didomi/sdk/exceptions/DVP/plEY;->IDLoyTPcv",
        "^[^?#]+[?]([^#]*).*",
    )
}

private fun restoreWeatherStrings() {
    restoreStartupString(
        "Lfr/meteo/endpoints/observation/ObservationEndpoint;",
        "Lkotlin/internal/jdk8/JY/obZwfMtpKboB;->mRUmjm",
        "lon",
    )
    restoreStartupString(
        "Lfr/meteo/features/rain/components/RainCardKt;",
        "Lfr/meteo/features/video/components/Nhk/tGODBjan;->DEezx",
        " ",
    )
    // DiskCache uses the default empty prefix and suffix when formatting cache filenames.
    restoreStartupString(
        "Lkotlin/collections/ArraysKt___ArraysKt;",
        "Landroidx/work/impl/foreground/AT/DraO;->rCzeiVLNOT",
        "",
    )
    restoreStartupString(
        "Lfr/meteo/settings/city/FrenchIsoCountryCodes;",
        "Lio/didomi/sdk/exceptions/DVP/plEY;->NqafbiDOfK",
        "GF",
    )
    restoreStartupString(
        "Lfr/meteo/api/common/models/Day\$\$serializer;",
        "Lfr/meteo/screens/crowdsourcing/pictureDetail/QxI/kKlL;->msAtQnrGFiwoOVs",
        "timezone",
    )
    restoreStartupString(
        "Lfr/meteo/api/common/models/Day\$Weather\$\$serializer;",
        "Lfr/meteo/api/crowdsourcing/models/GYv/kHvDYPk;->LVpkvt",
        "fr.meteo.api.common.models.Day.Weather",
    )
    restoreStartupString(
        "Lfr/meteo/business/metadata/MetadataDto\$Properties\$\$serializer;",
        "Lfr/meteo/widget/core/models/MZhv/FQWXEzosN;->GSWuWzCXZDOcHt",
        "related_port",
    )
    restoreStartupString(
        "Lfr/meteo/business/place/PlaceDto\$\$serializer;",
        "Lcom/google/android/material/resources/qP/Pmwhel;->JkEkcZgbQcsCd",
        "admin2",
    )
    restoreStartupString(
        "Lfr/meteo/usecase/common/models/Day\$\$serializer;",
        "Lio/didomi/iabtcf/encoder/exceptions/efTY/StrEcdknMHLY;->xoh",
        "weather",
    )
    restoreStartupString(
        "Lfr/meteo/usecase/common/models/Day\$Moment\$Weather\$\$serializer;",
        "Lfr/meteo/usecase/tide/ggzR/AAHQXFK;->RggusecFBg",
        "descr",
    )
    restoreStartupString(
        "Lfr/meteo/features/forecast/components/header/ForecastHeaderKt;",
        "Lcom/google/maps/android/compose/streetview/ejTn/tRUYvanEDLs;->qCuu",
        "3845 m",
    )
    restoreStartupString(
        "Lfr/meteo/usecase/launchCity/LaunchCityUseCase;",
        "Lcom/google/android/gms/common/moduleinstall/JW/UMfURWfgCtfuIR;->USxXakYEn",
        ")",
    )
    restoreStartupString(
        "Lfr/meteo/features/forecast/components/info/ForecastInfoStackKt;",
        "Lfr/meteo/features/video/components/Nhk/tGODBjan;->hzNszLG",
        "Wind rotation",
    )
}

private fun restoreLibraryStrings() {
    restoreStartupString(
        "Lrz;",
        "Lio/didomi/iabtcf/encoder/exceptions/efTY/StrEcdknMHLY;->RSsnIvEeTEa",
        "Starting work for ",
    )
    restoreStartupString(
        "Lio/jsonwebtoken/impl/security/DefaultKeyOperation;",
        "Lfr/meteo/screens/crowdsourcing/pictureDetail/QxI/kKlL;->DAIHU",
        "verify",
    )
    restoreStartupString(
        "Lio/jsonwebtoken/security/Jwks\$OP;",
        "Lokhttp3/internal/publicsuffix/kSi/jMKAgnriLQ;->ACHEeawx",
        "io.jsonwebtoken.impl.security.DefaultKeyOperationPolicyBuilder\$Supplier",
    )
    restoreStartupString(
        "Lio/jsonwebtoken/impl/security/EcSignatureAlgorithm;",
        "Lcom/google/maps/android/compose/streetview/ejTn/tRUYvanEDLs;->xsjecGqurrKj",
        "SHA",
    )
    restoreStartupString(
        "Lio/jsonwebtoken/impl/security/RsaSignatureAlgorithm;",
        "Lfr/meteo/features/video/components/Nhk/tGODBjan;->ZPDqe",
        "PS",
    )
    restoreStartupString(
        "Lio/jsonwebtoken/impl/DefaultHeader;",
        "Lfr/meteo/api/crowdsourcing/models/GYv/kHvDYPk;->iXbygip",
        "cty",
    )
    restoreStartupString(
        "Lui3;",
        "Lio/didomi/iabtcf/decoder/utils/function/zY/JkuauYVHNt;->oNdxuTOGBDln",
        "lottie-pool-",
    )
    restoreStartupString(
        "Lt15;",
        "Lcom/google/maps/android/compose/streetview/ejTn/tRUYvanEDLs;->ErNCQhsVdCx",
        "getName",
    )
}

private fun restoreConsentAndOnboardingStrings() {
    restoreStartupString(
        "Lio/didomi/sdk/z9;",
        "Landroidx/work/impl/foreground/AT/DraO;->ciKOQAdDPGOY",
        "native",
    )
    restoreStartupString(
        "Lio/didomi/sdk/m7;",
        "Lcom/google/android/material/switchmaterial/UjjF/xeQnQsEkScsp;->QknV",
        "notice_banner_message",
    )
    restoreStartupString(
        "Lio/didomi/sdk/c9;",
        "Lcom/google/android/gms/location/XwD/ENamhfpMhb;->RBi",
        "preferences.content.save",
    )
    restoreStartupString(
        "Lio/didomi/sdk/c9;",
        "Lfr/meteo/api/crowdsourcing/models/GYv/kHvDYPk;->twKpflWSP",
        "preferences.content.text",
    )
    restoreStartupString(
        "Lio/didomi/sdk/c9;",
        "Lcom/google/android/gms/common/logging/xyZ/dbKgcs;->myAC",
        "notice.content.learnMore",
    )
    restoreStartupString(
        "Lio/didomi/sdk/ee;",
        "Lfr/meteo/usecase/tide/ggzR/AAHQXFK;->PrbvVke",
        "",
    )
    restoreStartupString(
        "Lio/didomi/sdk/ee\$c;",
        "Lcom/google/android/material/resources/qP/Pmwhel;->jVnb",
        "1",
    )
    restoreStartupString(
        "Lio/didomi/sdk/Regulation;",
        "Lcom/google/android/gms/common/moduleinstall/JW/UMfURWfgCtfuIR;->wIOBYKdkHaCsb",
        "CPA",
    )
    restoreStartupString(
        "Lio/didomi/sdk/Regulation;",
        "Lfr/meteo/api/mountain/models/QRcF/iJOyfmMTJRpA;->elE",
        "ocpa",
    )
    restoreStartupString(
        "Lio/didomi/sdk/Regulation;",
        "Lcom/google/android/gms/common/util/concurrent/uLA/tyZdN;->WVzDxyYCtu",
        "ridtppa",
    )
    restoreStartupString(
        "Lio/didomi/sdk/apiEvents/ApiEventType;",
        "Lcom/google/android/gms/common/moduleinstall/JW/UMfURWfgCtfuIR;->jVCfgQgsDSvM",
        "PAGE_VIEW",
    )
    restoreStartupString(
        "Lio/didomi/sdk/a2;",
        "Lcom/google/maps/android/compose/streetview/ejTn/tRUYvanEDLs;->CMpIMggBDfuC",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
    )
    restoreStartupString(
        "Lio/didomi/sdk/ee;",
        "Lfr/meteo/features/launchCityConfig/components/qRw/AFxyWT;->BymsbNGT",
        "IABTCF_PurposeOneTreatment",
    )
    restoreStartupString(
        "Lfr/meteo/settings/consent/TcfConsentReader;",
        "Lkotlin/reflect/rj/CnJznMwlWScsH;->VQvid",
        "IABTCF_SpecialFeaturesOptIns",
    )
    restoreStartupString(
        "Lio/didomi/sdk/m1;",
        "Lfr/meteo/api/common/repositories/marine/ZN/ZGlAA;->UAaGAGC",
        "2.51.1",
    )
    restoreStartupString(
        "Lfr/meteo/usecase/onboarding/OnboardingPage;",
        "Lokhttp3/internal/publicsuffix/kSi/jMKAgnriLQ;->qjbRdzP",
        "onboarding_description_news",
    )
}
