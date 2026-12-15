package app.ayufa.patches.twitch.settings

import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_EXTENSION
import app.ayufa.patches.twitch.shared.TWITCH_I18N
import app.ayufa.patches.twitch.shared.TWITCH_SETTINGS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val STRING = "Ljava/lang/String;"

internal object TwitchApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/app/consumer/TwitchApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

internal object SettingsAboutSectionFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "system"),
        resourceLiteral(ResourceType.STRING, "community_guidelines"),
        resourceLiteral(ResourceType.STRING, "help"),
        resourceLiteral(ResourceType.STRING, "terms_of_service"),
        resourceLiteral(ResourceType.STRING, "privacy_notice"),
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

@Suppress("unused")
val twitchSettingsPatch = bytecodePatch(
    name = "Ayufa Twitch settings",
    description = "Adds a custom-designed Ayufa Settings screen to Twitch Settings with automatic multi-language support (10 languages), live Turbo playlist proxy health checks, server URL configuration, and runtime toggles for all Twitch features.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    extendWith(TWITCH_EXTENSION)

    execute {
        // Initialize Ayufa Twitch settings & activity lifecycle tracker on app startup.
        TwitchApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $TWITCH_SETTINGS->init(Landroid/content/Context;)V
            """,
        )

        // Inject the localized "Ayufa Settings" row into Twitch's Compose Settings screen (MainSettingsFragmentV2).
        val match = SettingsAboutSectionFingerprint
        val section = match.method
        val instructions = section.implementation!!.instructions.toList()
        fun rowCall(index: Int) = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference

        val privacyIndex = match.instructionMatches.last().index
        val rowIndex = (privacyIndex + 1 until instructions.size).firstOrNull { index ->
            instructions[index].opcode == Opcode.INVOKE_STATIC_RANGE && rowCall(index).let { call ->
                call != null && call.returnType == "V" && call.parameterTypes.map { it.toString() }.let {
                    it.size == 8 && it[0] == STRING && it[1] == STRING && it[3] == "I" && it[6] == "I" && it[7] == "I"
                }
            }
        } ?: throw PatchException("Twitch: could not locate Privacy Notice row in Settings screen")

        val row = rowCall(rowIndex)!!
        val function0 = row.parameterTypes[2].toString()
        val composer = row.parameterTypes[5].toString()

        val helperName = "ayufaTwitchSettingsRow"
        match.classDef.methods.add(
            ImmutableMethod(
                section.definingClass,
                helperName,
                listOf(ImmutableMethodParameter(composer, null, null)),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(9),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-static {}, $TWITCH_I18N->menuTitle()Ljava/lang/String;
                        move-result-object v0
                        const/4 v1, 0x0
                        const-class v2, $function0
                        invoke-static { v2 }, $TWITCH_SETTINGS->openAction(Ljava/lang/Class;)Ljava/lang/Object;
                        move-result-object v2
                        check-cast v2, $function0
                        const v3, ${resourceId(ResourceType.DRAWABLE, "ghost")}
                        const/4 v4, 0x0
                        move-object v5, p0
                        const/4 v6, 0x0
                        const/16 v7, 0x12
                        invoke-static/range { v0 .. v7 }, $row
                        return-void
                    """,
                )
            },
        )

        val composerRegister = (instructions[rowIndex] as RegisterRangeInstruction).startRegister + 5
        section.addInstruction(
            rowIndex + 1,
            "invoke-static/range { v$composerRegister .. v$composerRegister }, " +
                "${section.definingClass}->$helperName($composer)V",
        )
    }
}
