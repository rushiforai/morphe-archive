package app.mrcool.patches.smartlauncher.autolock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.mrcool.patches.smartlauncher.shared.addBridge
import app.mrcool.patches.smartlauncher.shared.references
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SETTINGS_ROW = "Lapp/mrcool/extension/smartlauncher/HomeScreenAutoLock\$SettingsRow;"
private const val SETTINGS_ACTION = "Lapp/mrcool/extension/smartlauncher/HomeScreenAutoLock\$SettingsAction;"
private const val LIST = "Ljava/util/List;"
private const val OBJECT = "Ljava/lang/Object;"
private const val ADD_SETTINGS_ROW = "$AUTO_LOCK_EXTENSION->addSettingsRow($LIST)$LIST"

private class HomeScreenSettingsFingerprint(settingsClass: String) : Fingerprint(
    definingClass = settingsClass,
    name = "invoke",
    parameters = emptyList(),
    returnType = OBJECT,
    strings = listOf("advanced1")
)

private data class SettingsSymbols(
    val provider: String,
    val listFactory: String,
    val row: String,
    val contentLambda: String,
    val rowFunction: String,
    val clickFunction: String,
    val composer: String,
    val contextLocal: String,
    val rowRenderer: String,
    val lockIcon: String,
    val unit: String
)

private val settings = SettingsSymbols(
    provider = "Lbqa;",
    listFactory = "Lmi0;->G0([Ljava/lang/Object;)Ljava/util/List;",
    row = "Lf52;",
    contentLambda = "Lj52;",
    rowFunction = "Lb25;",
    clickFunction = "Lj15;",
    composer = "Lr82;",
    contextLocal = "Lnw;->b:Lwcb;",
    rowRenderer = "Lus1;->b(Lwi7;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Lfx1;ZZLj15;Lr82;II)V",
    lockIcon = "0x7f080258",
    unit = "Lq7c;"
)

internal fun BytecodePatchContext.addAutoLockSettingsRow() {
    val symbols = settings
    HomeScreenSettingsFingerprint(symbols.provider).apply {
        val advancedIndex = stringMatches.single().index
        val instructions = method.instructions
        val returnIndex = (advancedIndex + 1..instructions.lastIndex).firstOrNull {
            instructions[it].opcode == Opcode.RETURN_OBJECT
        } ?: throw PatchException("Home screen settings list not found")
        val listCall = instructions.getOrNull(returnIndex - 2)
        if (instructions[returnIndex - 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected Home screen settings list")
        }
        if (listCall?.references(ADD_SETTINGS_ROW) == true) return
        if (listCall?.references(symbols.listFactory) != true) {
            throw PatchException("Unexpected Home screen settings list")
        }
        val listRegister = (instructions[returnIndex] as OneRegisterInstruction).registerA
        method.addInstructions(
            returnIndex,
            """
                invoke-static/range {v$listRegister .. v$listRegister}, $ADD_SETTINGS_ROW
                move-result-object v$listRegister
            """.trimIndent()
        )
    }

    // Wrap the custom row in the launcher's own settings model and Compose lambda.
    mutableClassDefBy(AUTO_LOCK_EXTENSION).addBridge(
        "addSettingsRow", listOf(LIST), LIST, 5,
        """
            new-instance v0, $SETTINGS_ROW
            invoke-direct {v0}, $SETTINGS_ROW-><init>()V
            new-instance v1, ${symbols.contentLambda}
            const/4 v2, 0x0
            const v3, 0x7023d108
            invoke-direct {v1, v0, v2, v3}, ${symbols.contentLambda}-><init>(Ljava/lang/Object;ZI)V
            new-instance v0, ${symbols.row}
            const-string v2, "mrcool_auto_lock"
            invoke-direct {v0, v2, v1}, ${symbols.row}-><init>(Ljava/lang/String;${symbols.contentLambda})V
            invoke-static {p0, v0}, $AUTO_LOCK_EXTENSION->insertSettingsRow($LIST$OBJECT)$LIST
            move-result-object v0
            return-object v0
        """.trimIndent(), isStatic = true
    )

    val row = mutableClassDefBy(SETTINGS_ROW)
    row.interfaces.add(symbols.rowFunction)
    row.addBridge(
        "invoke", listOf(OBJECT, OBJECT, OBJECT), OBJECT, 15,
        """
            move-object v8, p2
            check-cast v8, ${symbols.composer}
            sget-object v0, ${symbols.contextLocal}
            invoke-virtual {v8, v0}, ${symbols.composer}->j(Landroidx/compose/runtime/f;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Landroid/content/Context;
            new-instance v7, $SETTINGS_ACTION
            invoke-direct {v7, v0}, $SETTINGS_ACTION-><init>(Landroid/content/Context;)V

            const/4 v0, 0x0
            const-string v1, "Auto-lock home screen editing"
            const/4 v2, 0x0
            const v3, ${symbols.lockIcon}
            invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v3
            const/4 v4, 0x0
            const/4 v5, 0x1
            const/4 v6, 0x1
            const/16 v9, 0x0
            const/16 v10, 0x11
            invoke-static/range {v0 .. v10}, ${symbols.rowRenderer}
            sget-object v0, ${symbols.unit}->a:${symbols.unit}
            return-object v0
        """.trimIndent()
    )

    val action = mutableClassDefBy(SETTINGS_ACTION)
    action.interfaces.add(symbols.clickFunction)
    action.addBridge(
        "invoke", emptyList(), OBJECT, 2,
        """
            invoke-virtual {p0}, $SETTINGS_ACTION->open()V
            sget-object v0, ${symbols.unit}->a:${symbols.unit}
            return-object v0
        """.trimIndent()
    )
}
