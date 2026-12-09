package app.morphe.patches.youtube.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.util.keepViewHiddenIf
import com.android.tools.smali.dexlib2.AccessFlags

private const val CLING_TUTORIAL_VIEW_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/common/tutorial/ClingTutorialView;"
private const val CLING_VIEW_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/common/tutorial/ClingView;"

internal object MealbarCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/bottomui/Mealbar;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object ClingTutorialViewCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/tutorial/ClingTutorialView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

internal object ClingViewCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/tutorial/ClingView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

internal object HatsSurveyCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/bottomui/HatsSurvey;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object HatsContainerCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/bottomui/HatsContainer;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object HatsHorizontalSurveyCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/bottomui/HatsHorizontalSurvey;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object CinematicImageViewCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/cinematics/CinematicImageView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val hidePromosAndPopupsPatch = patch(
    name = "Hide promos and popups",
    description = "Hides bottom promo banners (`Mealbar`), first-run tutorial coach marks " +
        "(`ClingTutorialView`, `ClingView`), and HATS survey prompts.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        MealbarCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        // ClingTutorialView and ClingView were removed in YouTube 21.49+; hook only when present (21.46.x).
        if (classDefByOrNull(CLING_TUTORIAL_VIEW_DESCRIPTOR) != null) {
            ClingTutorialViewCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        }
        if (classDefByOrNull(CLING_VIEW_DESCRIPTOR) != null) {
            ClingViewCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        }
        HatsSurveyCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        HatsContainerCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        HatsHorizontalSurveyCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
    }
}

@Suppress("unused")
val hideCinematicBackdropPatch = patch(
    name = "Hide cinematic ambient backdrop",
    description = "Hides the blurred `CinematicImageView` backdrop behind watch pages to reduce GPU/battery usage.",
    default = false,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        CinematicImageViewCtorFingerprint.classDef.keepViewHiddenIf("isHideCinematic", "visHideCinematic")
    }
}
