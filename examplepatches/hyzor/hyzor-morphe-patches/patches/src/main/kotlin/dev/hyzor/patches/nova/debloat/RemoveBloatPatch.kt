package dev.hyzor.patches.nova.debloat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceIds
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.hyzor.patches.nova.shared.Constants.NOVA_LAUNCHER
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.getReference
import dev.hyzor.patches.util.indexOfFirstInstructionOrThrow
import org.w3c.dom.Element

/**
 * The feature switches to hold off, by the name Nova's server uses for them. They are all on/off switches: the
 * hook answers `"false"`, which a number or text setting would not understand.
 *
 * Only the switches that open a feature are listed. The many `ai_nova_agent_os_*` ones that tune the agent
 * screens don't matter once those screens can't be reached.
 */
private val SWITCHES_TO_TURN_OFF = listOf(
    // Nova AI, Nova Agents and Quick Actions.
    "nova_ai_enabled",
    "nova_ai_bubbles_enabled",
    "nova_ai_home_chip_enabled",
    "nova_ai_leftswipe_card_enabled",
    "nova_ai_search_suggestion_enabled",
    "ai_surface_home_chip_enabled",
    "ai_showcase_enabled",
    "ai_nova_agent_os_control_plane_v1",
    "ai_nova_agent_os_quick_actions_v1",
    "ai_nova_agent_os_settings_promo_v1",
    "ai_nova_agent_os_insights_v1",
    "ai_nova_agent_os_morning_brief_home_v1",
    "ai_nova_agent_os_declutter_offer_v1",
    "ai_nova_agent_os_notification_prompt_v1",
    "ai_nova_agent_os_shake_to_report",
    "ai_nova_agent_os_legacy_proactive_fallback",
    "ai_nova_launcher_tools_v1",
    "ai_nova_launcher_widgets_v1",
    "nova_themes_ai_card",
    "beta_program_enabled",
    // Things that have nothing to do with a launcher: eSIM plans, a card with web games and a coin shop.
    "nova_mobile_enabled",
    "gamesnacks_enabled",
    "nova_rewards_enabled",
    "rewards_onboarding_slide_enabled",
    // Upsells and nagging.
    "plus_plan_enabled",
    "paywall_enabled",
    "nova_themes_home_icon",
    "win_back_notification_enabled",
    "enable_rating_question",
    "review_home_prompt_enabled",
)

/**
 * The entry points other apps, links and the home screen can open. The icon's alias and the service are disabled.
 * The activities are only closed to other apps: Nova's own buttons may still start them, and starting a disabled
 * activity crashes the launcher.
 */
private val COMPONENTS_TO_DISABLE = setOf(
    AGENTS_ICON,
    "com.teslacoilsw.launcher.ai.NovaAgentOsLinkActivity",
    "com.teslacoilsw.launcher.ai.NovaProviderOAuthReturnActivity",
    "com.teslacoilsw.launcher.novamobile.NovaMobileActivity",
    "com.instabridge.mobilesdk.internal.esim.MobileSdkCarrierConfig",
)

/**
 * Nova decides nearly everything it shows beyond the launcher itself with on/off switches that its server can
 * change. Every reader first asks one small method for a local override, a leftover of Nova's own debug screen.
 * This patch answers `"false"` there for the switches above, so the app takes its own "feature is off" path
 * everywhere, and the server can't turn them on again.
 */
@Suppress("unused")
val removeBloatPatch = patch(
    name = "Remove AI and promotions",
    description = "Removes what is not part of a launcher: Nova AI, Nova Agents, Quick Actions, Nova Mobile, " +
        "rewards, the beta program, Nova Plus offers, rating prompts and win-back notifications.",
    default = true,
) {
    compatibleWith(NOVA_LAUNCHER)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val missing = COMPONENTS_TO_DISABLE.toMutableSet()
            for (tag in listOf("activity", "activity-alias", "service")) {
                val elements = document.getElementsByTagName(tag)
                for (index in 0 until elements.length) {
                    val element = elements.item(index) as Element
                    if (missing.remove(element.getAttribute("android:name"))) {
                        element.setAttribute(if (tag == "activity") "android:exported" else "android:enabled", "false")
                    }
                }
            }
            if (missing.isNotEmpty()) {
                throw PatchException(
                    "Nova Launcher: $missing not found in AndroidManifest.xml. Check whether Nova renamed or " +
                        "removed them, and update COMPONENTS_TO_DISABLE.",
                )
            }
        }

        val switchReader = SecondaryProcessSwitchFingerprint.method
        val overrideCall = switchReader.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_STATIC &&
                getReference<MethodReference>()?.let {
                    it.returnType == "Ljava/lang/String;" && it.parameterTypes.singleOrNull() == "Ljava/lang/String;"
                } == true
        }
        val overrideReference = switchReader.getInstruction(overrideCall).getReference<MethodReference>()!!
        val overrideLookup = mutableClassDefBy(overrideReference.definingClass).methods.single {
            it.name == overrideReference.name &&
                it.returnType == overrideReference.returnType &&
                it.parameterTypes == overrideReference.parameterTypes
        }

        // p0 is the switch name. v0 is free: the original code starts by overwriting it.
        val checks = SWITCHES_TO_TURN_OFF.joinToString("\n") { switch ->
            """
                const-string v0, "$switch"
                invoke-virtual { v0, p0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :off
            """
        }
        overrideLookup.addInstructions(
            0,
            """
                $checks
                goto :original
                :off
                const-string v0, "false"
                return-object v0
            """,
            ExternalLabel("original", overrideLookup.getInstruction(0)),
        )

        // Without this, an icon that is already on the home screen stays there, blank. Nova removes it by itself
        // for people who opted out of Nova Agents; the first yes/no call of that task asks exactly that.
        AgentsHomeIconFingerprint.method.apply {
            val taskStart = indexOfFirstInstructionOrThrow { getReference<StringReference>()?.string == AGENTS_ICON }
            val optedOut = indexOfStaticCallAfter(taskStart, "the opted-out check") { it.returnType == "Z" }
            replaceResult(optedOut, 0x1)
        }

        // p1 is true while the user searches the settings, when Nova hides every promo card.
        SettingsPromoCardsFingerprint.method.addInstructions(0, "const/16 p1, 0x1")

        // "Manage Subscription" only leads to the Nova Plus offer.
        SettingsRowsFingerprint.method.removeRow("manage_subscription")

        // p4 is true when the question is about AI widgets.
        BetaFeatureCheckFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    if-eqz p4, :original
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        HomeScreenSettingsFingerprint.method.apply {
            // The call that builds the row takes its title and summary, both as resource IDs.
            val row = indexOfStaticCallAfter(indexOfString("widget_ai_setting"), "the AI widgets row") {
                it.returnType.startsWith("L") && it.parameterTypes.take(2) == listOf("I", "I")
            }
            replaceResult(row, 0x0)
        }
    }
}

/** Index of the instruction that loads the ID of the string resource [name]. */
private fun Method.indexOfString(name: String): Int {
    val id = resourceIds[ResourceType.STRING, name]
    return indexOfFirstInstructionOrThrow { (this as? WideLiteralInstruction)?.wideLiteral == id }
}

/** Index of the first static call after [start] that [matches]. [what] names it in the error message. */
private fun Method.indexOfStaticCallAfter(start: Int, what: String, matches: (MethodReference) -> Boolean): Int = implementation!!.instructions.withIndex().firstOrNull { (index, instruction) ->
    index > start &&
        (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
        instruction.getReference<MethodReference>()?.let(matches) == true
}?.index ?: throw PatchException(
    "Nova Launcher: $what not found in $definingClass->$name. Compare the method with the handbook's hook map.",
)

/** Overwrites the result of the call at [callIndex] with [value], right after the call. */
private fun MutableMethod.replaceResult(callIndex: Int, value: Int) {
    val result = getInstruction(callIndex + 1)
    if (result.opcode != Opcode.MOVE_RESULT && result.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Nova Launcher: the call at $callIndex in $definingClass->$name has no result to replace.")
    }
    addInstructions(callIndex + 2, "const/16 v${(result as OneRegisterInstruction).registerA}, $value")
}

/**
 * Removes the row titled [title] from a settings page. In Compose a row is one static call without a result, which
 * takes the title's resource ID first and the tap action as a function.
 */
private fun MutableMethod.removeRow(title: String) {
    val drawRow = indexOfStaticCallAfter(indexOfString(title), "the row '$title'") {
        it.returnType == "V" &&
            it.parameterTypes.firstOrNull() == "I" &&
            "Lkotlin/jvm/functions/Function0;" in it.parameterTypes
    }
    removeInstruction(drawRow)
}
