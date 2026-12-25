package app.purepatches.pure.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object TrackerListFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        name = "<init>",
        filters = listOf(
            string("device_store"),
            methodCall(definingClass = "Lcom/appsflyer/AppsFlyerLib;", name = "init")
        )
    ),
    returnType = "Ljava/util/List;",
    parameters = listOf()
)

internal object AmplitudeEventFingerprint : Fingerprint(
    definingClass = "Lcom/amplitude/core/",
    returnType = "V",
    filters = listOf(string("Logged event with type: "))
)

internal object EventStoreFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L", "J", "L"),
    filters = listOf(
        instanceOf("Lcom/soulplatform/analytics/internal/data/repository/"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lkotlin/Unit;", type = "Lkotlin/Unit;")
    ),
    custom = { method, _ -> method.parameterTypes.first().toString() != "Ljava/util/List;" }
)

internal object AppsFlyerStartFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(methodCall(smali = "Lcom/appsflyer/AppsFlyerLib;->start()V"))
)

internal object SentryConfigurationFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lio/sentry/", name = "setDsn"),
        string("production"),
        methodCall(definingClass = "Lio/sentry/", name = "setEnvironment")
    )
)
