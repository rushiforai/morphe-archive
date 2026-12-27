package io.github.wunderwungiel.patches.batteryguru

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** The billing class, found by the list of subscriptions that it builds. R8 loads the weekly one last. */
internal object BillingConstructorFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("one_month_subscription"),
        string("one_year_subscription"),
        string("one_week_subscription"),
    ),
)

/** Publishes whether the user has Premium, through a subscription or a rewarded pass. */
internal object PublishPremiumFingerprint : Fingerprint(
    classFingerprint = BillingConstructorFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
)
