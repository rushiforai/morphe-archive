package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.method

private const val DEEPLINK_PROVIDER = "com.vodafone.selfservis.core.common.manager.deeplink.DeeplinkProviderInterface"

/** Opens an app link (vfss://app/...) on top of the screen of the given context. */
internal val openDeeplink =
    method("openDeeplink") {
        params("java.lang.Object", "android.content.Context", "android.os.Bundle")
        calls { returns(DEEPLINK_PROVIDER) }
    }
