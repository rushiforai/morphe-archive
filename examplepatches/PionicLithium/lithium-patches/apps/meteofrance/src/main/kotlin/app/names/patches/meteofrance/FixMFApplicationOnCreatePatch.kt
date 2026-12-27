package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private object MFApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lfr/meteo/app/MFApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

private val androidModules = listOf(
    "core/permission/PermissionModuleKt;->getPermissionModule",
    "core/utils/review/ReviewModuleKt;->getReviewModule",
    "di/GeolocationModuleKt;->getGeolocationModule",
    "di/AdsPrivacyModuleKt;->getAdsPrivacyModule",
    "di/ConsentModuleKt;->getConsentModule",
    "di/NoOpAdsModuleKt;->getNoOpAdsModule",
    "screens/ScreensModuleKt;->getScreensModule",
)

@Suppress("unused")
val fixMeteoFranceApplicationOnCreatePatch = patch(
    name = "Fix Météo-France application startup",
    description = "Starts Koin with Android services, screens and the built-in no-op ad module (8.8.0).",
    default = true,
) {
    compatibleWith(meteoFranceCompatibility)

    execute {
        // A missing analytics SDK must not prevent opening a weather screen.
        // Leave event delivery untouched when Piano has been initialized.
        val analytics = Fingerprint(
            definingClass = "Lfr/meteo/core/utils/analytics/PianoAnalyticsService;",
            name = "sendEvent",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
        ).match().method
        analytics.addInstructions(0, """
            sget-object v0, Lu51;->t:Lu51;
            if-nez v0, :initialized
            return-void
            :initialized
            nop
        """.trimIndent())

        // Play Core uses the SHA-256 digest of the Play Store signing certificate.
        restoreStartupString(
            "Lcom/google/android/play/core/appupdate/internal/zzaa;",
            "Lfr/meteo/api/crowdsourcing/models/GYv/kHvDYPk;->akfmXpmvR",
            "SHA-256",
        )
        val match = MFApplicationOnCreateFingerprint.match()
        val method = match.method
        method.checkLifecycleStub()
        val instructionCount = method.implementation?.instructions?.size
            ?: error("MFApplication.onCreate() has no implementation")

        // A separate instance method supplies eight consecutive arguments to initKoin.
        val helper = MutableMethod(ImmutableMethod(
            method.definingClass, "startMeteoKoin", emptyList(), "V",
            AccessFlags.PRIVATE.value, emptySet(), emptySet(), MutableMethodImplementation(10),
        ))
        val modules = androidModules.joinToString("\n") { getter ->
            """
                invoke-static {}, Lfr/meteo/$getter()Lorg/koin/core/module/Module;
                move-result-object v8
                invoke-virtual {v7, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            """.trimIndent()
        }
        // t93 case 2 invokes MFApplication.a, which registers the Android context.
        helper.addInstructions(0, """
            new-instance v0, Lt93;
            const/4 v8, 0x2
            invoke-direct {v0, v8, p0}, Lt93;-><init>(BLjava/lang/Object;)V
            new-instance v1, Lfr/meteo/core/utils/jwt/JWT;
            invoke-direct {v1}, Lfr/meteo/core/utils/jwt/JWT;-><init>()V
            new-instance v2, Lfr/meteo/core/utils/notification/NotificationSubscriber;
            invoke-direct {v2, p0}, Lfr/meteo/core/utils/notification/NotificationSubscriber;-><init>(Landroid/content/Context;)V
            new-instance v3, Lfr/meteo/core/utils/parse/ParseService;
            invoke-direct {v3}, Lfr/meteo/core/utils/parse/ParseService;-><init>()V
            new-instance v4, Lfr/meteo/core/utils/analytics/PianoAnalyticsService;
            invoke-direct {v4}, Lfr/meteo/core/utils/analytics/PianoAnalyticsService;-><init>()V
            invoke-static {p0}, Lcom/google/android/play/core/appupdate/AppUpdateManagerFactory;->create(Landroid/content/Context;)Lcom/google/android/play/core/appupdate/AppUpdateManager;
            move-result-object v8
            new-instance v5, Lfr/meteo/core/utils/appUpdate/AppUpdateService;
            invoke-direct {v5, v8}, Lfr/meteo/core/utils/appUpdate/AppUpdateService;-><init>(Lcom/google/android/play/core/appupdate/AppUpdateManager;)V
            sget-object v6, Lfr/meteo/usecase/ads/models/DeviceType;->MOBILE:Lfr/meteo/usecase/ads/models/DeviceType;
            new-instance v7, Ljava/util/ArrayList;
            invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V
            $modules
            invoke-static/range {v0 .. v7}, Lfr/meteo/di/DIStarterKt;->initKoin(Lkotlin/jvm/functions/Function1;Lfr/meteo/settings/token/IJwt;Lfr/meteo/settings/notifications/INotifications;Lfr/meteo/settings/parse/IParse;Lfr/meteo/settings/analytics/IAnalytics;Lfr/meteo/settings/appUpdate/IAppUpdate;Lfr/meteo/usecase/ads/models/DeviceType;Ljava/util/List;)V
            sget-object v0, Lorg/koin/core/context/GlobalContext;->INSTANCE:Lorg/koin/core/context/GlobalContext;
            invoke-virtual {v0}, Lorg/koin/core/context/GlobalContext;->get()Lorg/koin/core/Koin;
            move-result-object v0
            const-class v1, Lfr/meteo/IConsentService;
            invoke-static {v1}, Lkotlin/jvm/internal/Reflection;->getOrCreateKotlinClass(Ljava/lang/Class;)Lkotlin/reflect/KClass;
            move-result-object v1
            const/4 v2, 0x0
            invoke-virtual {v0, v1, v2, v2}, Lorg/koin/core/Koin;->get(Lkotlin/reflect/KClass;Lorg/koin/core/qualifier/Qualifier;Lkotlin/jvm/functions/Function0;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Lfr/meteo/IConsentService;
            invoke-interface {v0}, Lfr/meteo/IConsentService;->initialize()V
            return-void
        """.trimIndent())
        check(match.classDef.methods.add(helper))
        method.removeInstructions(0, instructionCount)
        method.addInstructions(
            0,
            """
                invoke-super {p0}, Landroid/app/Application;->onCreate()V
                invoke-direct {p0}, Lfr/meteo/app/MFApplication;->startMeteoKoin()V
                return-void
            """.trimIndent(),
        )
    }
}
