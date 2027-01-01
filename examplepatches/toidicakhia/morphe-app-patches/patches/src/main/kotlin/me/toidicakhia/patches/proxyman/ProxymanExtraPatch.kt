package me.toidicakhia.patches.proxyman

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val EXTRA_ACTIVITY_CLASS = "me.toidicakhia.extension.proxyman.ProxymanExtraActivity"

private fun addExtraActivity(document: Document) {
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: return
    for (index in 0 until application.childNodes.length) {
        val child = application.childNodes.item(index) as? Element ?: continue
        if (child.tagName == "activity" &&
            (child.getAttribute("android:name") == EXTRA_ACTIVITY_CLASS ||
                child.getAttributeNS(ANDROID_NS, "name") == EXTRA_ACTIVITY_CLASS)) {
            return
        }
    }
    val activity = document.createElement("activity").apply {
        setAttributeNS(ANDROID_NS, "android:name", EXTRA_ACTIVITY_CLASS)
        setAttributeNS(ANDROID_NS, "android:exported", "false")
        setAttributeNS(ANDROID_NS, "android:theme", "@android:style/Theme.Material.Light.NoActionBar")
    }
    application.appendChild(activity)
}

@Suppress("unused")
val proxymanExtraPatch = patch(
    name = "Proxyman Extra",
    description = "Adds a Proxyman Extra entry to the More tab that opens an App Settings-style screen with the app's bottom navigation bar and runtime switches for telemetry, onboarding, Pro upsell, billing dialogs, auto paywall and rating prompt.",
    default = true,
) {
    compatibleWith(PROXYMAN_COMPATIBILITY)
    dependsOn(proxymanBypassPairIpPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Register the full-screen Extra settings activity (App Settings styling).
        document(ANDROID_MANIFEST).use(::addExtraActivity)

        // Register the current Activity and initialize the Extra preferences.
        val onCreate = MainActivityOnCreateFingerprint.match().method
        onCreate.addInstructions(
            0,
            "invoke-static {p0}, $PROXYMAN_RUNTIME->install(Landroid/app/Activity;)V",
        )

        // Expose the app's NavHostController so the Extra screen's bottom
        // navigation bar can switch tabs before closing itself.
        val rootComposable = ProxymanRootComposableFingerprint.match().method
        val navHostIndex = rootComposable.requireMethodCall("La/a;", "g0")
        val navMoveResultIndex = rootComposable.requireMoveResultAfter(navHostIndex)
        val navRegister = rootComposable.getInstruction<OneRegisterInstruction>(navMoveResultIndex).registerA
        rootComposable.addInstructions(
            navMoveResultIndex + 1,
            "invoke-static {v$navRegister}, $PROXYMAN_RUNTIME->registerNavController(Ljava/lang/Object;)V",
        )

        // Capture the selected bottom-tab index state (rememberSaveable IntState)
        // so the Extra screen's bottom bar keeps the app's own tab state in sync.
        val rootInstructions = rootComposable.instructionList()
        var tabStateCastIndex = -1
        for (index in rootInstructions.indices) {
            val cast = rootInstructions[index] as? Instruction21c ?: continue
            if (cast.opcode != Opcode.CHECK_CAST) continue
            val type = cast.reference as? TypeReference ?: continue
            if (type.toString() != "Le1/f1;") continue
            var matched = false
            for (offset in index - 1 downTo maxOf(0, index - 3)) {
                val reference = (rootInstructions[offset] as? ReferenceInstruction)?.reference as? MethodReference
                if (reference != null && reference.definingClass == "Lp1/k;" && reference.name == "c") {
                    matched = true
                    break
                }
            }
            if (matched) {
                tabStateCastIndex = index
                break
            }
        }
        if (tabStateCastIndex < 0) {
            throw PatchException("${rootComposable.definingClass}->${rootComposable.name}: selected tab state not found")
        }
        val tabStateRegister = (rootInstructions[tabStateCastIndex] as Instruction21c).registerA
        rootComposable.addInstructions(
            tabStateCastIndex + 1,
            "invoke-static {v$tabStateRegister}, $PROXYMAN_RUNTIME->registerTabIndexState(Ljava/lang/Object;)V",
        )

        // Append the Proxyman Extra row to the More tab main list.
        val moreRows = ProxymanMoreRowsFingerprint.match().method
        val listBuilderIndex = moreRows.requireMethodCall("Lgd/a;", "z")
        val moveResultIndex = moreRows.requireMoveResultAfter(listBuilderIndex)
        moreRows.addInstructions(
            moveResultIndex + 1,
            """
                invoke-static {v14}, $PROXYMAN_RUNTIME->appendExtraRow(Ljava/util/List;)Ljava/util/List;
                move-result-object v14
            """.trimIndent(),
        )

        // Intercept the row click before the action switch opens another route.
        val rowClick = ProxymanMoreRowClickFingerprint.match().method
        rowClick.addInstructions(
            0,
            """
                invoke-static {p0}, $PROXYMAN_RUNTIME->maybeOpenExtra(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :proxyman_continue_row_click
                sget-object v0, Lqc/y;->a:Lqc/y;
                return-object v0
                :proxyman_continue_row_click
            """.trimIndent(),
        )
    }
}
