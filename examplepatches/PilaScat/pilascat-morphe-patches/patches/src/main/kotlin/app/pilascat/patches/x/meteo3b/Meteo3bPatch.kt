package app.pilascat.patches.x.meteo3b

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import app.pilascat.patches.shared.Constants.COMPATIBILITY_METEO3B

internal object UserIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/Meteosolutions/Meteo3b/data/models/User;",
    name = "isPremium",
    returnType = "Z",
    parameters = listOf()
)

// Server-driven promo slot: never load the promo view.
internal object ViewBannerAddAutopromoFingerprint : Fingerprint(
    definingClass = "Lcom/Meteosolutions/Meteo3b/manager/adv/ViewBanner;",
    name = "addAutopromoView",
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

// iubenda CMP (IubendaCMP class obfuscated as com.iubenda.iab.f): the single
// choke point that starts the consent popup activity.
internal object IubendaLaunchConsentFingerprint : Fingerprint(
    definingClass = "Lcom/iubenda/iab/f;",
    name = "i",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z")
)

// iubenda SDK setup: d(Context, IubendaCMPConfig) loads the remote config,
// e/f are the fetch/refresh entry points.
internal object IubendaSetupFingerprint : Fingerprint(
    definingClass = "Lcom/iubenda/iab/f;",
    name = "d",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lcom/iubenda/iab/IubendaCMPConfig;")
)

internal object IubendaFetchFingerprint : Fingerprint(
    definingClass = "Lcom/iubenda/iab/f;",
    name = "e",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object IubendaRefreshFingerprint : Fingerprint(
    definingClass = "Lcom/iubenda/iab/f;",
    name = "f",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

// Persists TCF2 consent flags to SharedPreferences. Inside the ALL_PURPOSES
// loop it calls f.c() (the iubenda SDK holder) and ym.a.e(I) on it — null
// when SDK setup (f.d) is disabled, which crashes the app right after
// onboarding.
internal object IubendaWriteLocalStorageFingerprint : Fingerprint(
    definingClass = "Lcom/Meteosolutions/Meteo3b/manager/IubendaManager;",
    name = "writeLocalStorage",
    returnType = "V",
    parameters = emptyList()
)

// Sentry crash/telemetry auto-init provider.
internal object SentryInitProviderFingerprint : Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList()
)

internal object MobileAdsInitProviderFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList()
)

@Suppress("unused")
val meteo3bUnlockPatch = patch(
    name = "Unlock premium",
    description = "Reports the user as premium so premium maps, radar and features are enabled.",
    default = true
) {
    compatibleWith(COMPATIBILITY_METEO3B)

    execute {
        UserIsPremiumFingerprint.method.replaceInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}

@Suppress("unused")
val meteo3bRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Stops the in-app banner/promo slot from loading or adding any ad view.",
    default = true
) {
    compatibleWith(COMPATIBILITY_METEO3B)

    execute {
        // Never attach the server-driven promo/autopromo view.
        ViewBannerAddAutopromoFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )

        // Kill the ad SDK auto-init so no ad ID / config fetch happens either.
        MobileAdsInitProviderFingerprint.method.replaceInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}

@Suppress("unused")
val meteo3bConsentPatch = patch(
    name = "Bypass consent manager",
    description = "Never launches the iubenda consent notice/popup activity.",
    default = true
) {
    compatibleWith(COMPATIBILITY_METEO3B)

    execute {
        IubendaLaunchConsentFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )

        // Also kill SDK setup/refresh so no consent config is downloaded or
        // stored — the popup removal alone would still allow collection.
        // NOTE: IubendaFetchFingerprint (f->e) must NOT be killed here: it
        // lazily creates the SDK instance and the app NPEs without it.
        for (fingerprint in listOf(
            IubendaSetupFingerprint,
            IubendaRefreshFingerprint
        )) {
            fingerprint.method.addInstructions(0, "return-void")
        }

        // writeLocalStorage() dereferences the SDK holder from f.c() inside
        // the ALL_PURPOSES loop; with f.d no-op'd the holder is null and the
        // app crashes with NPE when onboarding finishes. Instruction layout
        // inside the loop:
        //   29: invoke-static {}, Lcom/iubenda/iab/f;->c()Lym/a;
        //   30: move-result-object v5
        //   31: invoke-virtual {v5, v4}, Lym/a;->e(I)Z
        //   32: move-result v5
        // Replace the SDK lookup with a hard-coded "consent accepted" and
        // neutralize the three dependent instructions with nops.
        IubendaWriteLocalStorageFingerprint.method.let { m ->
            m.replaceInstruction(29, "const/4 v5, 0x1")
            m.replaceInstruction(30, "nop")
            m.replaceInstruction(31, "nop")
            m.replaceInstruction(32, "nop")
        }
    }
}

@Suppress("unused")
val meteo3bBlockTrackingPatch = patch(
    name = "Block data collection",
    description = "Disables Sentry crash/telemetry upload so no diagnostic data leaves the device.",
    default = true
) {
    compatibleWith(COMPATIBILITY_METEO3B)

    execute {
        SentryInitProviderFingerprint.method.replaceInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
        // NOTE: FirebaseInitProvider.onCreate must NOT be no-op'd here.
        // Skipping the early provider init makes the app initialize Firebase
        // lazily inside App.onCreate while a background HTTP response is
        // already in flight; Firebase Perf then deadlocks (main thread holds
        // the FirebaseApp lock waiting for SessionManager.<clinit> while the
        // network thread waits for the same lock inside <clinit>), and the
        // app ANRs at startup. The app re-initializes Firebase on its own
        // right after "Device unlocked" anyway, so the provider no-op added
        // no real collection-blocking value.
    }
}