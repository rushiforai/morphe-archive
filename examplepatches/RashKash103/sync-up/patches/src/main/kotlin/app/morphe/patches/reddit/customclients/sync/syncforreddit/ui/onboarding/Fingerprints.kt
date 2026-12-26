package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.onboarding

import app.morphe.patcher.Fingerprint

internal const val ONBOARDING_ACTIVITY =
    "Lcom/laurencedawson/reddit_sync/ui/activities/OnboardingActivity;"
internal const val FINALLY_PAGE =
    "Lcom/laurencedawson/reddit_sync/ui/viewholders/onboarding/pages/FinallyViewHolder;"

/** `OnboardingActivity.onCreate`, which fills the list of pages and hands it to the pager. */
internal val onboardingCreateFingerprint = Fingerprint(
    definingClass = ONBOARDING_ACTIVITY,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    name = "onCreate",
)

/** Answered at patch time with whether the floating bar is in the build. */
internal val floatingBarIncludedFingerprint = Fingerprint(
    definingClass = "Lapp/morphe/extension/syncforreddit/ui/onboarding/OnboardingPages;",
    returnType = "Z",
    parameters = listOf(),
    name = "floatingBarIncluded",
)
