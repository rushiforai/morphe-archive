package app.template.patches.truecaller.controls

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

// The main Settings screen: CategoriesFragment keeps its name (it is the start destination of the
// settings nav graph). onViewCreated binds the inflated fragment_categories rows (item_premium,
// item_watch, ..., item_about, item_help, a TextView each in one vertical LinearLayout, with a
// layout_divider View before each) through the ViewBinding's inlined "Missing required view" check.
internal object CategoriesFragmentViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/truecaller/settings/impl/ui/categories/CategoriesFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    filters = listOf(string("Missing required view with ID: ")),
)

// The search bar on the main screen (a custom view inflated from XML by its kept class name). Its
// onAttachedToWindow (framework override) calls super first, then binds the profile picture
// ("loadAvatarImage") and the badge to the profile view model. The avatar is shown when the You tab
// is off (Hide You tab or a stock build without the tab).
internal object SearchBarViewAttachedFingerprint : Fingerprint(
    definingClass = "Lcom/truecaller/ui/view/SearchBarView;",
    name = "onAttachedToWindow",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_SUPER, name = "onAttachedToWindow"),
        string("loadAvatarImage"),
    ),
)
