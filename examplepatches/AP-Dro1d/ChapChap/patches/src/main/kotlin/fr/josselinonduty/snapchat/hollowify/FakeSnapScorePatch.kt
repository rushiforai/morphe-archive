package fr.josselinonduty.snapchat.hollowify

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import fr.josselinonduty.snapchat.META_PREFIX
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.addManifestMeta
import fr.josselinonduty.snapchat.snapTweaksCorePatch

private const val HOOKS = "Lfr/josselinonduty/snapchat/Hooks;"

// hollowify port - Fake SnapScore. 14.33.1.0 applies Valdi text attributes through
// g721.A(Object) (jadx prints the default-package class as defpackage.g721; the dex descriptor is
// Lg721;). The helper wraps the backing TextView in field 'a' and later calls textView.setText.
// Hooked at entry to swap the value for the configured fake score only when the TextView lives
// under MyProfile3RootComponent (own profile) or the MySnapScore pill dialog.
object ValdiTextSetValueFingerprint : Fingerprint(
    name = "A",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    // 14.33.1.0: Lg721; 14.37.0.56: Ls441; — same TextView attribute wrapper (field a = TextView).
    custom = { _, classDef ->
        (classDef.type == "Lg721;" || classDef.type == "Ls441;") &&
            classDef.fields.any { it.name == "a" && it.type == "Landroid/widget/TextView;" }
    },
)

// Secondary path: ValdiTextView.setText(CharSequence) when text is set directly on the view.
object ValdiTextViewSetTextFingerprint : Fingerprint(
    name = "setText",
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;"),
    custom = { _, classDef -> classDef.type == "Lcom/snap/valdi/views/ValdiTextView;" },
)

// StackDrawLayout text layer (defpackage.j321, field F0 = q221 text params with h = text size).
// Chat list rows / status lines are StackDrawLayout text drawables, not TextViews; hooking a0 lets
// EmojiImages insert ImageSpans there too.
// 14.33.1.0: Lj321;->a0(CharSequence)V; 14.37.0.56: Lt041;->a0(CharSequence, h9)V.
// Both are StackDraw text layers with fields F0 (text attrs) and G0 (current CharSequence);
// hooking the first CharSequence arg (p1) covers both arities.
object StackTextSetFingerprint : Fingerprint(
    name = "a0",
    returnType = "V",
    custom = { method, classDef ->
        method.parameterTypes.isNotEmpty() &&
            method.parameterTypes[0] == "Ljava/lang/CharSequence;" &&
            classDef.fields.any { it.name == "F0" } &&
            classDef.fields.any { it.name == "G0" }
    },
)

private fun hookCtorEnd(classDescriptor: String, invokeInstruction: String) {
    val classDef = mutableClassDefBy(classDescriptor)
    classDef.methods
        .filter { it.name == "<init>" && it.implementation != null }
        .forEach { ctor ->
            val last = ctor.implementation!!.instructions.count() - 1
            ctor.addInstructions(last, invokeInstruction)
        }
}

val fakeSnapScorePatch = patch(
    name = "Fake Snapscore hooks",
    description = "Client-only: hollowify port: visually replaces the Snapscore number shown on your own profile and " +
        "in the 'Your Snapscore' pill dialog with a custom value (Tools → Snapscore → Fake Snapscore). " +
        "Display-only and local to this device: your real Snapscore is stored server-side and is not " +
        "changed, other people still see your real score. Runtime switch: Fake Snapscore.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)

    execute {
        ValdiTextSetValueFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $HOOKS->filterValdiText(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
            """,
        )
        ValdiTextViewSetTextFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $HOOKS->filterValdiTextForView(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/CharSequence;
                move-result-object p1
            """,
        )
        StackTextSetFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $HOOKS->filterStackText(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/CharSequence;
                move-result-object p1
            """,
        )

        // Valdi-layer hooks: own-profile pills and score dialog consume Valdi models, not the
        // plain TextView setter path. Replace numbers at model construction so Snapchat's own
        // Valdi component renders the fake score/streak with its native layout and colours.
        // Each candidate descriptor is gated by its defining field(s) so recycled class names on
        // another Snapchat build are never hooked by accident.
        fun tryHookCtorEnd(classDescriptor: String, requiredFields: List<String>, invokeInstruction: String) {
            val classDef = try {
                mutableClassDefBy(classDescriptor)
            } catch (t: Throwable) {
                return
            }
            if (!requiredFields.all { field -> classDef.fields.any { it.name == field } }) return
            classDef.methods
                .filter { it.name == "<init>" && it.implementation != null }
                .forEach { ctor ->
                    val last = ctor.implementation!!.instructions.count() - 1
                    ctor.addInstructions(last, invokeInstruction)
                }
        }
        val pillsHook = "invoke-static {p0}, $HOOKS->onValdiOwnProfilePillsBuilt(Ljava/lang/Object;)V"
        val snapshotHook = "invoke-static {p0}, $HOOKS->onValdiProfileSnapshotBuilt(Ljava/lang/Object;)V"
        val dialogHook = "invoke-static {p0}, $HOOKS->onValdiSnapScoreDialogModelBuilt(Ljava/lang/Object;)V"
        for (descriptor in listOf("Luwd0;", "Lhoe0;")) {
            tryHookCtorEnd(descriptor, listOf("b"), pillsHook)
        }
        for (descriptor in listOf("Lvwd0;", "Ljoe0;")) {
            tryHookCtorEnd(descriptor, listOf("_snapScorePillViewContext"), pillsHook)
        }
        for (descriptor in listOf("Lwwd0;", "Lkoe0;")) {
            tryHookCtorEnd(descriptor, listOf("_snapScore"), snapshotHook)
        }
        for (descriptor in listOf("Lsxk0;", "Lh4m0;")) {
            tryHookCtorEnd(descriptor, listOf("_snapScore", "_snapSent"), dialogHook)
        }
        tryHookCtorEnd(
            "Lcom/snap/modules/private_profile/ProfileStreakData;",
            listOf("_count"),
            "invoke-static {p0}, $HOOKS->onValdiProfileStreakDataBuilt(Ljava/lang/Object;)V",
        )
        addManifestMeta(META_PREFIX + "fake_score")
    }
}
