package patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.InputStream

private const val ROW = "Lorg/ungoogled/waze/VoiceEditorRow;"
private const val PROMPTS = "Lorg/ungoogled/waze/WazeVoicePrompts;"
private const val NATIVE_SETTING = "Lcom/waze/settings/tree/d/i;"
private const val SETTINGS_VIEW = "Lcom/waze/settings/tree/views/WazeSettingsView;"
private const val SETTINGS_PAGE = "Lcom/waze/settings/cy;"
private const val UI_LABEL = "Lcom/waze/ui/aa/n;"
private const val SECTION_CONSTRUCTOR = "Lcom/waze/settings/tree/d/n;-><init>(Ljava/lang/String;" +
    "${UI_LABEL}Ljava/util/List;)V"

private object WazeVoiceSettingsFingerprint : Fingerprint(
    definingClass = "Lcom/waze/settings/ge;",
    name = "c",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    strings = listOf("navigation_guidance"),
)

internal fun BytecodePatchContext.addVoiceSettingsRow() {
    bindVoiceSettingsRow(WazeVoiceSettingsFingerprint.method)
    val bridge = mutableClassDefBy(PROMPTS)
    bridge.bind("usesImperialUnits", 2, """
        invoke-static {}, Lcom/waze/sharedui/utils/f;->c()Lcom/waze/sharedui/utils/e;
        move-result-object v0
        sget-object v1, Lcom/waze/sharedui/utils/e;->b:Lcom/waze/sharedui/utils/e;
        if-ne v0, v1, :metric
        const/4 v0, 0x1
        return v0
        :metric
        const/4 v0, 0x0
        return v0
    """.trimIndent())
    bridge.bind("postToNativeThread", 1, """
        invoke-static {p0}, Lcom/waze/NativeManager;->Post(Ljava/lang/Runnable;)Z
        move-result p0
        return p0
    """.trimIndent())
    bridge.bind("nativePromptPath", 2, """
        invoke-static {}, Lcom/waze/sound/SoundNativeManager;->a()Lcom/waze/sound/SoundNativeManager;
        move-result-object v0
        invoke-virtual {v0, p0}, Lcom/waze/sound/SoundNativeManager;->getPathForPromptNTV(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v0
        return-object v0
    """)
    bridge.bind("nativePlayTts", 2, """
        invoke-static {}, Lcom/waze/sound/SoundNativeManager;->a()Lcom/waze/sound/SoundNativeManager;
        move-result-object v0
        invoke-virtual {v0, p0}, Lcom/waze/sound/SoundNativeManager;->playTtsNTV(Ljava/lang/String;)V
        return-void
    """)
}

internal fun MutableClass.bind(name: String, registers: Int, instructions: String) {
    val stub = methods.single { it.name == name }
    methods.remove(stub)
    methods.add(MutableMethod(ImmutableMethod(
        type, name, stub.parameters, stub.returnType, stub.accessFlags, stub.annotations,
        stub.hiddenApiRestrictions, MutableMethodImplementation(registers),
    )).apply { addInstructions(0, instructions.trimIndent()) })
}

/** Reference Waze's native row type only in the DEX that is added to the supported APK. */
internal fun voiceEditorRowDex(): InputStream {
    val output = MemoryDataStore()
    return try {
        DexPool.writeTo(output, ImmutableDexFile(Opcodes.forApi(26), listOf(voiceEditorRow())))
        output.data.inputStream()
    } finally {
        output.close()
    }
}

/** Append both controls to Navigation guidance, immediately after Waze voice. */
internal fun bindVoiceSettingsRow(method: MutableMethod) {
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("Voice & sound has no settings builder")
    val section = instructions.indices.singleOrNull { index ->
        ((instructions[index] as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            "navigation_guidance"
    } ?: throw PatchException("Voice & sound navigation guidance section was not unique")
    val constructor = instructions.getOrNull(section + 1)
    val call = constructor as? FiveRegisterInstruction
    if (call == null || constructor.opcode != Opcode.INVOKE_DIRECT || call.registerCount != 4 ||
        (constructor as? ReferenceInstruction)?.reference?.toString() != SECTION_CONSTRUCTOR ||
        instructions.getOrNull(section - 1)?.opcode != Opcode.MOVE_RESULT_OBJECT
    ) {
        throw PatchException("Voice & sound navigation guidance section has an unexpected layout")
    }
    val rows = "v${call.registerF}"
    method.addInstructions(section + 1, """
        invoke-static {$rows}, $ROW->appendTo(Ljava/util/List;)Ljava/util/List;
        move-result-object $rows
    """.trimIndent())
}

private fun voiceEditorRow(): ImmutableClassDef {
    val constructor = rowMethod("<init>", listOf("Z"), "V", AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value, 9, """
        move-object v0, p0
        if-eqz p1, :editor
        const-string v1, "waze_system_tts"
        const-string v2, "WAZE_SYSTEM_TTS"
        const-string v3, "System text-to-speech"
        goto :label
        :editor
        const-string v1, "waze_voice_editor"
        const-string v2, "WAZE_VOICE_EDITOR"
        const-string v3, "Voice & Announcements"
        :label
        invoke-static {v3}, Lcom/waze/ui/o/u;->k(Ljava/lang/String;)$UI_LABEL
        move-result-object v3
        const/4 v4, 0x0
        const/4 v5, 0x0
        const/16 v6, 0x30
        invoke-direct/range {v0 .. v6}, $NATIVE_SETTING-><init>(Ljava/lang/String;Ljava/lang/String;${UI_LABEL}${UI_LABEL}Lcom/waze/settings/tree/d;I)V
        iput-boolean p1, p0, $ROW->switchRow:Z
        return-void
    """)
    val view = rowMethod("O", listOf(SETTINGS_PAGE), "Landroid/view/View;", AccessFlags.PROTECTED.value, 4, """
        invoke-super {p0, p1}, $NATIVE_SETTING->O($SETTINGS_PAGE)Landroid/view/View;
        move-result-object v0
        iget-boolean v1, p0, $ROW->switchRow:Z
        if-eqz v1, :editor
        check-cast v0, $SETTINGS_VIEW
        invoke-static {v0}, $PROMPTS->createVoiceSwitch(Landroid/view/View;)Landroid/view/View;
        move-result-object v1
        invoke-virtual {v0, v1}, $SETTINGS_VIEW->x(Landroid/view/View;)V
        return-object v0
        :editor
        invoke-static {v0}, $PROMPTS->bindSettingsRow(Landroid/view/View;)V
        return-object v0
    """)
    val append = rowMethod("appendTo", listOf("Ljava/util/List;"), "Ljava/util/List;",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, 4, """
        new-instance v0, Ljava/util/ArrayList;
        invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
        new-instance v1, $ROW
        const/4 v2, 0x1
        invoke-direct {v1, v2}, $ROW-><init>(Z)V
        invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        new-instance v1, $ROW
        const/4 v2, 0x0
        invoke-direct {v1, v2}, $ROW-><init>(Z)V
        invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        return-object v0
    """)
    return ImmutableClassDef(
        ROW, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, NATIVE_SETTING,
        emptyList(), "VoiceEditorRow", emptySet(),
        listOf(ImmutableField(ROW, "switchRow", "Z", AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            null, emptySet(), emptySet())),
        listOf(constructor, view, append),
    )
}

private fun rowMethod(
    name: String, parameters: List<String>, result: String, flags: Int, registers: Int, instructions: String,
): MutableMethod = MutableMethod(ImmutableMethod(
    ROW, name, parameters.map { ImmutableMethodParameter(it, null, null) }, result, flags,
    null, null, MutableMethodImplementation(registers),
)).apply { addInstructions(0, instructions.trimIndent()) }
