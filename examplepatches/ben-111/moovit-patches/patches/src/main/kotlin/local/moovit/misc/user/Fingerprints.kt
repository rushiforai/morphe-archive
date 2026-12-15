package local.moovit.misc.user

import app.morphe.patcher.Fingerprint

internal object CreateUserRemoteMethod : Fingerprint(
    definingClass = "Lcom/moovit/data/user/remote/a;",
    name = "a",
    parameters = listOf(
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/moovit/core/model/geo/LatLonE6;",
        "Ljava/lang/String;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
    ),
    returnType = "Ljava/lang/Object;",
)
