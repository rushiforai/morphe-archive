package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// Read-only chats (issue 130).

private const val INPUT_BAR = "Lcom/zing/zalo/ui/chat/widget/inputbar/ChatInputBar;"

@Suppress("unused")
val readOnlyChatsPatch = patch(
    name = "Read-only chats",
    description = "Adds a switch to a chat's options that replaces its message box with a read-only line and an " +
        "unlock button.",
    default = true,
) {
    category("Chat")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.READ_ONLY_CHATS)

        val bar = mutableClassDefBy(INPUT_BAR)
        check(bar.superclass == "Landroid/widget/FrameLayout;") { "ChatInputBar extends ${bar.superclass}" }
        check(bar.methods.none { it.name == "onMeasure" }) { "ChatInputBar already has onMeasure" }

        // The conversation id is the constructor's String parameter, kept in the bar's only final String field.
        val chatId = bar.fields.single {
            it.type == "Ljava/lang/String;" && AccessFlags.FINAL.isSet(it.accessFlags) &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        // Obfuscated name pinned to 26.12.01: 0 message box, 1 photo row, 2 cannot chat, 3 blocked.
        check(bar.fields.any { it.name == "P" && it.type == "I" }) { "ChatInputBar.P not found" }

        val onMeasure = ImmutableMethod(
            INPUT_BAR, "onMeasure",
            listOf("I", "I").map { ImmutableMethodParameter(it, null, null) },
            "V", AccessFlags.PROTECTED.value, null, null, MutableMethodImplementation(5),
        ).toMutable()
        onMeasure.addInstructions(0, """
            iget v0, p0, $INPUT_BAR->P:I
            iget-object v1, p0, $INPUT_BAR->${chatId.name}:Ljava/lang/String;
            invoke-static {p0, v0, v1}, $READ_ONLY_CHAT->beforeMeasure(Landroid/widget/FrameLayout;ILjava/lang/String;)V
            invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onMeasure(II)V
            return-void
        """.trimIndent())
        bar.methods.add(onMeasure)

        registerHooks(PatchId.READ_ONLY_CHATS, onMeasure)
        registerChatInfoRowFeature(PatchId.READ_ONLY_CHATS, READ_ONLY_CHAT)
    }
}
