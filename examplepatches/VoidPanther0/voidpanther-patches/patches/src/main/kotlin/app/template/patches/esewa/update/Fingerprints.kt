package app.template.patches.esewa.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance

/*
 * The custom eSewa update check builds a status from the API response. The
 * three response reads plus the ForceUpdate status pin the suspend method.
 */
object CheckEsewaAppUpdateStatusFingerprint : Fingerprint(
    definingClass = "Lcom/f1soft/esewa/mf/update/esewa/domain/usecase/CheckEsewaAppUpdateStatusUseCase;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Z", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/f1soft/esewa/mf/update/esewa/data/model/AppUpdateResponse;",
            name = "getForceUpdate",
        ),
        methodCall(
            definingClass = "Lcom/f1soft/esewa/mf/update/esewa/data/model/AppUpdateResponse;",
            name = "getUpdateAvailable",
        ),
        newInstance(type = "Lcom/f1soft/esewa/mf/update/esewa/domain/usecase/EsewaAppUpdateStatus\$ForceUpdate;"),
    ),
)
