package app.mrcool.patches.smartlauncher.autolock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val SETTINGS_ROW = "Lapp/mrcool/extension/smartlauncher/HomeScreenAutoLock\$SettingsRow;"
private const val SETTINGS_ACTION = "Lapp/mrcool/extension/smartlauncher/HomeScreenAutoLock\$SettingsAction;"
private const val LIST = "Ljava/util/List;"
private const val OBJECT = "Ljava/lang/Object;"

private object HomeScreenSettingsFingerprint : Fingerprint(
    definingClass = "Lgl9;",
    name = "invoke",
    parameters = emptyList(),
    returnType = OBJECT,
    strings = listOf("advanced1")
)

internal fun BytecodePatchContext.addAutoLockSettingsRow() {
    HomeScreenSettingsFingerprint.apply {
        val advancedIndex = stringMatches.single().index
        val instructions = method.instructions
        val returnIndex = (advancedIndex + 1..instructions.lastIndex).firstOrNull {
            instructions[it].opcode == Opcode.RETURN_OBJECT
        } ?: throw PatchException("Home screen settings list not found")
        val listFactory = instructions.getOrNull(returnIndex - 2) as? ReferenceInstruction
        if (listFactory?.reference.toString() != "Lmh0;->f0([Ljava/lang/Object;)Ljava/util/List;" ||
            instructions[returnIndex - 1].opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected Home screen settings list")
        }
        val listRegister = (instructions[returnIndex] as OneRegisterInstruction).registerA
        method.addInstructions(
            returnIndex,
            """
                invoke-static/range {v$listRegister .. v$listRegister}, $AUTO_LOCK_EXTENSION->addSettingsRow($LIST)$LIST
                move-result-object v$listRegister
            """.trimIndent()
        )
    }

    // o22 lets a custom item use the launcher's own settings row composable.
    mutableClassDefBy(AUTO_LOCK_EXTENSION).addBridge(
        "addSettingsRow", listOf(LIST), LIST, 5,
        """
            new-instance v0, $SETTINGS_ROW
            invoke-direct {v0}, $SETTINGS_ROW-><init>()V
            new-instance v1, Lt22;
            const/4 v2, 0x0
            const v3, 0x7023d108
            invoke-direct {v1, v0, v2, v3}, Lt22;-><init>(Ljava/lang/Object;ZI)V
            new-instance v0, Lo22;
            const-string v2, "mrcool_auto_lock"
            invoke-direct {v0, v2, v1}, Lo22;-><init>(Ljava/lang/String;Lt22;)V
            invoke-static {p0, v0}, $AUTO_LOCK_EXTENSION->insertSettingsRow($LIST$OBJECT)$LIST
            move-result-object v0
            return-object v0
        """.trimIndent(), isStatic = true
    )

    val row = mutableClassDefBy(SETTINGS_ROW)
    row.interfaces.add("Lav4;")
    row.addBridge(
        "invoke", listOf(OBJECT, OBJECT, OBJECT), OBJECT, 15,
        """
            move-object v8, p2
            check-cast v8, La62;
            sget-object v0, Lwv;->b:Lk1b;
            invoke-virtual {v8, v0}, La62;->j(Landroidx/compose/runtime/f;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Landroid/content/Context;
            new-instance v7, $SETTINGS_ACTION
            invoke-direct {v7, v0}, $SETTINGS_ACTION-><init>(Landroid/content/Context;)V

            const/4 v0, 0x0
            const-string v1, "Auto-lock home screen editing"
            const/4 v2, 0x0
            const v3, 0x7f080255
            invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v3
            const/4 v4, 0x0
            const/4 v5, 0x1
            const/4 v6, 0x1
            const/16 v9, 0x0
            const/16 v10, 0x11
            invoke-static/range {v0 .. v10}, Lww0;->p(Lac7;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Lpw1;ZZLiu4;La62;II)V
            sget-object v0, Lfvb;->a:Lfvb;
            return-object v0
        """.trimIndent()
    )

    val action = mutableClassDefBy(SETTINGS_ACTION)
    action.interfaces.add("Liu4;")
    action.addBridge(
        "invoke", emptyList(), OBJECT, 2,
        """
            invoke-virtual {p0}, $SETTINGS_ACTION->open()V
            sget-object v0, Lfvb;->a:Lfvb;
            return-object v0
        """.trimIndent()
    )
}

private fun MutableClass.addBridge(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    instructions: String,
    isStatic: Boolean = false,
) {
    val flags = AccessFlags.PUBLIC.value or if (isStatic) AccessFlags.STATIC.value else 0
    val bridge = MutableMethod(ImmutableMethod(
        type, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) }, returnType,
        flags, emptySet(), emptySet(),
        ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
    ))
    bridge.addInstructions(0, instructions)
    methods.add(bridge)
}
