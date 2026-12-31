package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val FB_MAIN_ACTIVITY = "Lcom/facebook/katana/activity/FbMainTabActivity;"

private object BottomTabsOverridePrefFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        string("fb4a_bottom_tabs_override_enabled"),
    ),
)

private object BottomTabsGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Lcom/facebook/auth/usersession/FbUserSession;"),
    custom = { method, _ ->
        val insns = method.implementation?.instructions
        if (insns == null) {
            false
        } else {
            var readsTriStatePref = false
            var readsEnumOrdinal = false
            for (insn in insns) {
                val ref = (insn as? ReferenceInstruction)?.reference?.toString() ?: continue
                if (ref.startsWith("Lcom/facebook/prefs/shared/FbSharedPreferences;->")
                    && ref.endsWith("Lcom/facebook/common/util/TriState;")
                ) {
                    readsTriStatePref = true
                }
                if (ref == "Ljava/lang/Enum;->ordinal()I") {
                    readsEnumOrdinal = true
                }
            }
            readsTriStatePref && readsEnumOrdinal
        }
    },
)

/** Walks up the DEX superclass chain to find the class declaring a given method. */
private fun findDeclaringClassInHierarchy(
    startType: String,
    methodName: String,
    paramTypes: List<String>,
): String? {
    var cur: String? = startType
    while (cur != null) {
        val cls = classDefByOrNull(cur) ?: return null
        if (cls.methods.any { it.name == methodName && it.parameterTypes == paramTypes }) {
            return cur
        }
        cur = cls.superclass
    }
    return null
}

@Suppress("unused")
val facebookLiquidGlassNavBarPatch = patch(
    name = "Liquid Glass navigation bar",
    description = "Moves Facebook's navigation tab bar to the bottom as a compact iOS-style floating pill styled in crisp Facebook Light/Dark colors with native scroll-away auto-hide and live Aqua Settings toggles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("liquidGlassNavRegistered")

        // Viewer roots may cover the dock without being clickable. Track real
        // fragment views so preloaded/offscreen tabs don't hide the home dock.
        val viewers = mutableSetOf("Lcom/facebook/video/watch/fragment/WatchFeedOrWarionFragment;")
        for (marker in listOf("WatchTabFragment.onPause", "storyViewerLoadTTRCTracker")) {
            classDefByStrings(marker, StringComparisonType.EQUALS).forEach { viewers.add(it.type) }
        }
        for (viewer in viewers) {
            if (classDefByOrNull(viewer) == null) continue
            val created = mutableClassDefBy(viewer).methods.singleOrNull {
                it.name == "onViewCreated" && it.returnType == "V" && it.implementation != null &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
            } ?: continue
            created.addInstructions(
                0,
                "invoke-static/range {p1 .. p1}, Lapp/aqua/extension/glass/GlassBar;->trackViewer(Landroid/view/View;)V",
            )
        }

        // 1. Hook Facebook's native bottom-tab-bar master switch (LX/01xk;->A05(FbUserSession)Z),
        // verified against the class that declares "fb4a_bottom_tabs_override_enabled".
        val prefClassType = BottomTabsOverridePrefFingerprint.classDef.type
        val bottomGateMatches = BottomTabsGateFingerprint.matchAll().filter { match ->
            match.method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference?.toString() ?: return@any false
                ref.startsWith("$prefClassType->")
            } == true
        }
        check(bottomGateMatches.size == 1) {
            "Expected 1 Facebook bottom-tab-bar gate referencing $prefClassType, found ${bottomGateMatches.size}"
        }
        val bottomGateMethod = mutableClassDefBy(bottomGateMatches.single().classDef.type)
            .methods.single {
                it.name == bottomGateMatches.single().method.name
                    && it.parameterTypes == bottomGateMatches.single().method.parameterTypes
                    && it.returnType == bottomGateMatches.single().method.returnType
            }
        bottomGateMethod.addInstructions(
            0,
            """
                invoke-static {}, $FB_LIQUID_GLASS->isBottomTabBarEnabled()Z
                move-result v0
                return v0
            """.trimIndent(),
        )

        // 2. Hook Facebook's native ScrollAwayNavigationController so the bottom tab bar hides
        // on scroll cleanly, snaps back at top, and skips cold-start composerScrollNudge.
        applyFacebookScrollAwayHooks()

        // 3. Hook FbMainTabActivity.onCreate(Bundle) (resolved via superclass hierarchy)
        // to attach the compact iOS-style floating Liquid Glass bar cleanly on launch.
        val declaringType = findDeclaringClassInHierarchy(
            FB_MAIN_ACTIVITY,
            "onCreate",
            listOf("Landroid/os/Bundle;"),
        )
        check(declaringType != null) {
            "Could not find onCreate(Bundle) in hierarchy of $FB_MAIN_ACTIVITY"
        }
        val onCreateMethod = mutableClassDefBy(declaringType).methods.single {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        }
        val glassCall = "$FB_LIQUID_GLASS->onMainActivityCreate(Landroid/app/Activity;)V"
        if (onCreateMethod.implementation!!.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == glassCall
            }
        ) {
            val retIndices = onCreateMethod.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            retIndices.asReversed().forEach { idx ->
                onCreateMethod.addInstructions(
                    idx,
                    "invoke-static/range { p0 .. p0 }, $glassCall",
                )
            }
        }
    }
}
