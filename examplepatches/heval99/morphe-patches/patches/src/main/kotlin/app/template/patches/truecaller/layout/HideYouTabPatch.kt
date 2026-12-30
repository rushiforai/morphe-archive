package app.template.patches.truecaller.layout

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FEATURE = "truecaller.hide_you_tab"

// A Heval Controls feature. The You tab (BottomBarButtonType.USERS_HOME, 26.48.7) is the profile
// and settings screen moved into the bottom bar. Only removing it from the bar would strand the
// settings: with the tab enabled, the search bar drops its avatar and UsersHomeActivity forwards to
// the tab and closes. So the switch that turns the tab on is answered false instead, and Truecaller
// falls back to its own layout without the tab: profile avatar in the search bar, UsersHomeActivity
// as a normal screen. The bottom bar is built at launch, hence the restart.
@Suppress("unused")
val hideYouTabPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = FEATURE,
        name = "Hide You tab",
        description = "Hides the You tab and puts the profile button back in the search bar.",
        checklist = "Hide bottom bar tabs",
        label = "You, moves the profile button to the search bar",
        icon = "app:ic_tcx_person_24dp",
        category = TruecallerControlsCategory.TABS,
        restartRequired = true,
        default = false,
    ),
    default = true,
) {
    // The tab assembler is the class of the tab list call in the bottom bar builder
    // ((Z, Family$MemberRole, I, I, I, Z) -> List). Its You tab switch is the one no-argument
    // boolean that reads a Lazy flag and then asks an injected check (an interface ()Z); the
    // class's other boolean only reads a Lazy flag.
    val builder = BottomBarTabsFingerprint.method
    val listCall = builder.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter {
            it.returnType == "Ljava/util/List;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", FAMILY_MEMBER_ROLE, "I", "I", "I", "Z")
        }
        .distinctBy { "${it.definingClass}->${it.name}" }
        .singleOrNull() ?: throw PatchException("${builder.name}: no single tab list call")
    val assembler = mutableClassDefBy(listCall.definingClass)
    val switch = assembler.methods.filter { method ->
        val calls = method.implementation?.instructions
            ?.filter { it.opcode == Opcode.INVOKE_INTERFACE }
            ?.mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
            .orEmpty()
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" && method.parameterTypes.isEmpty() &&
            calls.any { it.definingClass == "Lkotlin/Lazy;" && it.name == "getValue" } &&
            calls.any { it.definingClass != "Lkotlin/Lazy;" && it.returnType == "Z" && it.parameterTypes.isEmpty() }
    }.singleOrNull() ?: throw PatchException("${assembler.type}: no single You tab switch")
    switch.hevalReturnEarly(FEATURE, false)
}
