package app.bin0culars.patches.reddit.layout.suspensionbanner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.instanceOf

object ShouldShowSuspendedBannerFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    filters = listOf(
        instanceOf("Lcom/reddit/safety/appeals/usersuspended/UserSuspendedBannerUtilImpl\$shouldShowSuspendedBanner\$1;"),
    ),
)
