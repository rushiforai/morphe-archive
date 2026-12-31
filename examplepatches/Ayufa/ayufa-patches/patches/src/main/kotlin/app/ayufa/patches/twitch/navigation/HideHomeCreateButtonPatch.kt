package app.ayufa.patches.twitch.navigation

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_LANDING_ACTIVITY
import app.ayufa.patches.twitch.shared.TWITCH_STREAM_UI
import app.ayufa.patches.twitch.shared.addCheckedInstructions
import app.ayufa.patches.twitch.shared.registerName
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal object LandingCreateButtonFingerprint : Fingerprint(
    definingClass = TWITCH_LANDING_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "custom_create_bottom_nav_button"),
        resourceLiteral(ResourceType.ID, "following_nav_rail_create_button"),
    ),
)

@Suppress("unused")
val hideHomeCreateButtonPatch = bytecodePatch(
    name = "Hide home create button",
    description = "Hides the center '+' create button in Twitch's bottom navigation bar on the Home screen (and its tablet navigation rail equivalent).",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        val method = LandingCreateButtonFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // Tablet layout: following_nav_rail_create_button stored into ViewerLandingActivity.K1.
        // Insert this hook first (later in the method) so inserting the phone hook below cannot
        // shift the index and place it before the store, where a branch would skip it.
        val railId = resourceId(ResourceType.ID, "following_nav_rail_create_button")
        val railLookup = instructions.indices.singleOrNull {
            (instructions[it] as? WideLiteralInstruction)?.wideLiteral == railId.toLong()
        } ?: throw PatchException("Twitch: navigation rail create button lookup not found")
        val railStore = (railLookup + 1 until instructions.size).firstOrNull { index ->
            val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            instructions[index].opcode == Opcode.IPUT_OBJECT &&
                field?.definingClass == TWITCH_LANDING_ACTIVITY &&
                field.name == "K1"
        } ?: throw PatchException("Twitch: navigation rail create button store not found")
        val railReg = method.registerName((instructions[railStore] as OneRegisterInstruction).registerA)
        method.addCheckedInstructions(
            railStore + 1,
            "invoke-static/range { $railReg .. $railReg }, $TWITCH_STREAM_UI->hideCreateButton(Landroid/view/View;)V",
        )

        // Phone layout: custom_create_bottom_nav_button -> check-cast ImageButton
        val phoneId = resourceId(ResourceType.ID, "custom_create_bottom_nav_button")
        val phoneLookup = instructions.indices.singleOrNull {
            (instructions[it] as? WideLiteralInstruction)?.wideLiteral == phoneId.toLong()
        } ?: throw PatchException("Twitch: home create button lookup not found")
        val phoneCast = (phoneLookup + 1 until instructions.size).firstOrNull { index ->
            instructions[index].opcode == Opcode.CHECK_CAST &&
                ((instructions[index] as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Landroid/widget/ImageButton;"
        } ?: throw PatchException("Twitch: home create button cast not found")
        val phoneReg = method.registerName((instructions[phoneCast] as OneRegisterInstruction).registerA)
        method.addCheckedInstructions(
            phoneCast + 1,
            "invoke-static/range { $phoneReg .. $phoneReg }, $TWITCH_STREAM_UI->hideCreateButton(Landroid/view/View;)V",
        )
    }
}
