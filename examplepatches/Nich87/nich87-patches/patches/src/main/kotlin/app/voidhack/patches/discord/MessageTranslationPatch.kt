package app.voidhack.patches.discord

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val CONTENT_VIEW = "Lcom/discord/chat/presentation/message/view/MessageContentView;"
private const val BODY_HOLDER = "Lwc/r0;"
private const val HOLDER_PARENT = "Lwc/s0;"
private const val SPOILER_SPAN = "Lnk/i;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val VIEW = "Landroid/view/View;"
private const val HOOKS = "Lapp/voidhack/extension/discord/translation/MessageTranslationView;"
private const val SHEET = "Lapp/voidhack/extension/discord/translation/TranslationSheet;"
private const val DISMISS_BRIDGE = "Lapp/voidhack/extension/discord/translation/TranslationSheet\$DismissOnHidden;"
private const val BEHAVIOR = "Lcom/google/android/material/bottomsheet/BottomSheetBehavior;"
private const val BEHAVIOR_CALLBACK = "Lkw/a;"

private object SheetTheme : Fingerprint(
    definingClass = SHEET,
    name = "discordTheme",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
)

private object SheetDismissCallback : Fingerprint(
    definingClass = DISMISS_BRIDGE,
    name = "<init>",
    parameters = listOf("Landroid/app/Dialog;"),
    returnType = "V",
)

private object BodyHolderConstructor : Fingerprint(
    definingClass = BODY_HOLDER,
    name = "<init>",
    parameters = listOf(CONTENT_VIEW),
    returnType = "V",
)

private object RenderMessageContent : Fingerprint(
    definingClass = CONTENT_VIEW,
    name = "d",
    returnType = "V",
    strings = listOf("onTapSpoiler", "onTapSoundmoji"),
)

private object RecycleMessageAccessory : Fingerprint(
    definingClass = "Lcc/u;",
    name = "o",
    parameters = listOf("Lh6/g1;"),
    returnType = "V",
    strings = listOf("holder"),
)

@Suppress("unused")
val messageTranslationPatch = bytecodePatch(
    name = "Message translation",
    description = "Adds a button beside Discord messages to translate text with DeepL, Google Cloud Translation, or LibreTranslate.",
    default = false,
) {
    category("Messages")
    compatibleWith(
        Compatibility(
            name = "Discord",
            packageName = "com.discord",
            apkFileType = ApkFileType.APK,
            appIconColor = 0x5865F2,
            targets = listOf(
                AppTarget(version = "356.11 - Stable", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 356011)),
            ),
        ),
    )
    extendWith("extensions/discord.mpe")

    execute {
        val holder = BodyHolderConstructor.classDef
        val constructor = BodyHolderConstructor.method
        check(holder.superclass == HOLDER_PARENT && checkNotNull(constructor.implementation).registerCount == 2)
        check(constructor.instructions.map { it.opcode } == listOf(Opcode.INVOKE_DIRECT, Opcode.IPUT_OBJECT, Opcode.RETURN_VOID))

        val wrappedConstructor = ImmutableMethod(
            constructor.definingClass,
            constructor.name,
            constructor.parameters,
            constructor.returnType,
            constructor.accessFlags,
            constructor.annotations,
            constructor.hiddenApiRestrictions,
            MutableMethodImplementation(3),
        ).toMutable()
        wrappedConstructor.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $HOOKS->wrap($TEXT_VIEW)$VIEW
                move-result-object v0
                invoke-direct {p0, v0}, $HOLDER_PARENT-><init>($VIEW)V
                iput-object p1, p0, $BODY_HOLDER->u:$CONTENT_VIEW
                return-void
            """,
        )
        check(holder.methods.remove(constructor))
        holder.methods.add(wrappedConstructor)

        val renderer = RenderMessageContent.method
        val renderCall = renderer.instructions.indexOfFirst {
            val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_STATIC_RANGE && reference?.definingClass == "Lx6/a;" &&
                reference.name == "D0" && reference.returnType == "Lrm/c;"
        }
        check(renderCall >= 0) { "Missing Discord message body renderer call" }
        val result = renderer.instructions[renderCall + 1]
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT && (result as OneRegisterInstruction).registerA == 2)
        // The original instructions overwrite both scratch registers before reading them.
        check(renderer.instructions[renderCall + 2].isObjectMove(3, 21))
        check(renderer.instructions[renderCall + 3].isObjectMove(5, 31))
        renderer.addInstructionsWithLabels(
            renderCall + 2,
            """
                move-object/from16 v3, p0
                const-class v5, $SPOILER_SPAN
                invoke-static {v3, v2, v5}, $HOOKS->bind(${TEXT_VIEW}Landroid/text/Spanned;Ljava/lang/Class;)V
            """,
        )

        val recycle = RecycleMessageAccessory.method
        val getContentView = recycle.instructions.indexOfFirst {
            val reference = (it as? ReferenceInstruction)?.reference as? FieldReference
            it.opcode == Opcode.IGET_OBJECT && reference?.definingClass == BODY_HOLDER &&
                reference.name == "u" && reference.type == CONTENT_VIEW
        }
        check(getContentView >= 0) { "Missing Discord message body holder recycling call" }
        val viewRegister = (recycle.instructions[getContentView] as TwoRegisterInstruction).registerA
        recycle.addInstruction(getContentView + 1, "invoke-static {v$viewRegister}, $HOOKS->clear($TEXT_VIEW)V")

        check(SheetDismissCallback.classDef.superclass == "Ljava/lang/Object;")
        // Discord's optimized callbacks invoke Object.<init> directly.
        SheetDismissCallback.classDef.setSuperClass(BEHAVIOR_CALLBACK)
        SheetTheme.classDef.bindDiscordSheet()
    }
}

private fun Instruction.isObjectMove(to: Int, from: Int) =
    opcode == Opcode.MOVE_OBJECT_FROM16 && (this as TwoRegisterInstruction).registerA == to && registerB == from

private fun MutableClass.bindDiscordSheet() {
    val theme = methods.single { it.name == "discordTheme" }
    check(checkNotNull(theme.implementation).registerCount == 1)
    theme.removeInstructions(0, theme.instructions.size)
    theme.addInstructionsWithLabels(
        0,
        """
            sget-object v0, Lxk/m0;->b:Lxk/u;
            if-nez v0, :active
            const-string v0, "DARK"
            return-object v0
            :active
            invoke-virtual {v0}, Ljava/lang/Enum;->name()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """,
    )
    val stub = methods.single { it.name == "configureNativeSheet" && it.parameterTypes == listOf(VIEW, DISMISS_BRIDGE) }
    val setup = ImmutableMethod(
        stub.definingClass,
        stub.name,
        stub.parameters,
        stub.returnType,
        stub.accessFlags,
        stub.annotations,
        stub.hiddenApiRestrictions,
        MutableMethodImplementation(3),
    ).toMutable()
    setup.addInstructionsWithLabels(
        0,
        """
            invoke-static {p0}, $BEHAVIOR->D($VIEW)$BEHAVIOR
            move-result-object v0
            const/4 p0, 0x1
            invoke-virtual {v0, p0}, $BEHAVIOR->N(Z)V
            iput-boolean p0, v0, $BEHAVIOR->J:Z
            invoke-virtual {v0, p1}, $BEHAVIOR->w($BEHAVIOR_CALLBACK)V
            const/4 p0, 0x3
            invoke-virtual {v0, p0}, $BEHAVIOR->P(I)V
            return-void
        """,
    )
    check(methods.remove(stub))
    methods.add(setup)
}
