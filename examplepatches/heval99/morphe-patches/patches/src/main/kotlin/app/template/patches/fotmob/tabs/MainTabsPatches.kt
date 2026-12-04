package app.template.patches.fotmob.tabs

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.fotmob.controls.FOTMOB_EXTENSION
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobActivityHooksPatch
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.controls.indexAfterSuperCall
import com.android.tools.smali.dexlib2.AccessFlags

internal const val MAIN_TABS = "Lapp/template/extension/fotmob/MainTabs;"

/** One switch per hideable bottom tab, off by default. Matches and More have none: one tab always stays. */
internal val MAIN_TAB_FEATURES: List<HevalFeature> = listOf(
    Triple("news", "News", "News tab"),
    Triple("leagues", "Leagues", "Leagues tab"),
    Triple("following", "Following", "Following tab"),
).map { (id, title, what) ->
    HevalFeature(
        id = "fotmob.hide_main_tab_$id",
        name = "Hide $title tab",
        description = "Hides the $what from the bottom bar.",
        category = FotMobControlsCategory.TABS,
        default = false,
    )
}

internal val START_ON_FOLLOWING = HevalFeature(
    id = "fotmob.start_on_following",
    name = "Start on Following",
    description = "Opens FotMob on the Following tab.",
    category = FotMobControlsCategory.TABS,
    default = false,
)

/**
 * Two hooks, so a requested hidden tab becomes Matches and a launcher start can go to Following before
 * the stock code reads the "tab_number" extra: MainTabs.prepareOnCreate(activity, savedState) right
 * after super.onCreate, and MainTabs.prepareIntent(activity, intent) first thing in the onNewIntent
 * helper (p0 = activity, p1 = the new intent). Unnamed; the tab patches depend on it.
 */
private val mainTabsHookPatch = bytecodePatch(
    description = "Registers the FotMob main tab hook.",
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch, fotMobActivityHooksPatch)

    extendWith(FOTMOB_EXTENSION)

    execute {
        // Loud failure when extensions/fotmob.mpe lacks the class.
        classDefBy(MAIN_TABS)

        // 1. onNewIntent helper: p0 = activity, p1 = the incoming intent (consecutive, so a range call).
        val newIntent = MainActivityNewIntentFingerprint.method
        if (newIntent.implementation == null || AccessFlags.STATIC.isSet(newIntent.accessFlags)) {
            throw PatchException("${newIntent.definingClass}->${newIntent.name} is not an instance method with code")
        }
        newIntent.requireNoBranchTargetAt(0, "main tab hook (new intent)")
        newIntent.addInstructionsChecked(
            0,
            "invoke-static/range {p0 .. p1}, $MAIN_TABS->prepareIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )

        // 2. onCreate: right after super.onCreate(savedInstanceState) (p0 = activity, p1 = the Bundle).
        val onCreate = MainActivityOnCreateFingerprint.method
        if (onCreate.implementation == null || AccessFlags.STATIC.isSet(onCreate.accessFlags)) {
            throw PatchException("${onCreate.definingClass}->${onCreate.name} is not an instance method with code")
        }
        val afterSuper = onCreate.indexAfterSuperCall("onCreate")
        // The instruction after super.onCreate is a branch target in 243, so the hook takes over its labels.
        onCreate.addInstructionsAtControlFlowLabelChecked(
            afterSuper,
            "invoke-static/range {p0 .. p1}, $MAIN_TABS->prepareOnCreate(Landroid/app/Activity;Landroid/os/Bundle;)V",
        )
    }
}

// Several Patch settings features in one patch: they are registered once the hook is in place. The
// hiding itself is the extension's: ActivityHooks.onActivityResumed -> MainTabs.onResumed sets the
// bottom bar's menu items (navigation_news, navigation_leagues, navigation_favorites, by name) invisible.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = "Hide main tabs",
    description = "Adds switches to hide tabs from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch, mainTabsHookPatch)

    execute {
        MAIN_TAB_FEATURES.forEach { fotMobControls.register(it) }
    }
}

@Suppress("unused")
val startOnFollowingPatch = fotMobControls.featurePatch(
    START_ON_FOLLOWING,
    default = false,
    dependencies = setOf(mainTabsHookPatch),
) {
    // Loud failure when the hook patch did not bring the extension.
    classDefBy(MAIN_TABS)
}
