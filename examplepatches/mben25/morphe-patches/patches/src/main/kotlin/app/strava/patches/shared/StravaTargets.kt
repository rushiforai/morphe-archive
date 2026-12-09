package app.strava.patches.shared

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * R8-renamed targets in Strava 491.10. Re-derive on every version bump: names change, anchors
 * don't. Grep the decompiled smali for the anchor in each comment.
 */
internal object StravaTargets {
    /** Settings list `add(item)`; anchor: only `(Lcom/strava/settings/view/settings/b;)V` in `q`. */
    const val SETTINGS_ADD_CLASS = "Lcom/strava/settings/view/settings/q;"
    const val SETTINGS_ADD_METHOD = "w"

    /** Settings "Your Strava Subscription" row composable; anchor: called on the `b$h` branch of the settings list lambda. */
    const val SUBSCRIPTION_ROW_CLASS = "Lm46;"

    /** Maps "Explore anywhere with confidence" card; anchor: `const v2, <maps_data_peek_title>` in a `d(I,Modifier,Composer,Function0,Z)V`. */
    const val MAPS_DATA_PEEK_CLASS = "Lhf80;"
    const val MAPS_DATA_PEEK_METHOD = "d"
}

private const val MODULE = "Lcom/strava/modularframework/data/Module;"

/** Server-driven module dispatcher (`r7u.a` in 491.10). The only `a(GenericLayoutModule)Module`. */
internal object ModuleDispatcherFingerprint : Fingerprint(
    name = "a",
    returnType = MODULE,
    parameters = listOf("Lcom/strava/modularframework/data/GenericLayoutModule;"),
)

/** Shows every subscription bottom-sheet upsell (`p95.a` in 491.10). */
internal object UpsellSheetFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroidx/fragment/app/FragmentManager;",
        "Lcom/strava/subscriptions/data/models/SubscriptionsUpsellLocation;",
    ),
    strings = listOf("upsell_bottom_sheet"),
)

/** "Performance Predictions" home card composable (`x980.c` in 491.10). */
internal object PredictionsCardFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    strings = listOf("Performance Predictions"),
)

/** Modular ViewHolder bind that runs the reflective module-data dump (`o6u.bindView` in 491.10). */
internal object ModularBindViewFingerprint : Fingerprint(
    name = "bindView",
    returnType = "V",
    parameters = listOf(MODULE, "L"),
)

/** kotlin.coroutines.intrinsics.CoroutineSingletons (`d5c` in 491.10). */
internal object CoroutineSingletonsFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("COROUTINE_SUSPENDED", "UNDECIDED", "RESUMED"),
)

/** Snowplow emitter event intake (`ijf.a(Lz4v;)V` in 491.10). */
internal object SnowplowEmitterAddFingerprint : Fingerprint(
    name = "a",
    returnType = "V",
    strings = listOf("Emitter paused."),
)

/** Strava's first-party `Analytics.track(id, event)` implementation (`xx50.a` in 491.10). */
internal object FirstPartyAnalyticsFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("iglu:com.strava/activity/jsonschema/1-0-0"),
)

/** Braze bootstrap that builds BrazeConfig (`vq5.initialize` in 491.10). */
internal object BrazeInitFingerprint : Fingerprint(
    name = "initialize",
    returnType = "V",
    strings = listOf("sdk.iad-07.braze.com"),
)
