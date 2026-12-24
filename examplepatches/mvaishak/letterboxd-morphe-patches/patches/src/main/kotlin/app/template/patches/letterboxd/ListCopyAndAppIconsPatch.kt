package app.template.patches.letterboxd

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val LIST_EDITOR = "Lcom/letterboxd/letterboxd/ui/activities/list/EditListViewModel;"
private const val LIST_HOST = "Lcom/letterboxd/letterboxd/ui/fragments/list/ListFragmentHost;"
private const val MAIN_ACTIVITY = "Lcom/letterboxd/letterboxd/MainActivity;"
private const val ACTIVITY_RESULT = "Landroidx/activity/result/ActivityResult;"
private const val CALLBACK = "Lkotlin/jvm/functions/Function1;"
private const val ACCOUNT = "Lcom/letterboxd/api/model/MemberAccount;"
private const val CLONE_CAPABILITY = "${ACCOUNT}->getCanCloneLists()Ljava/lang/Boolean;"

private val customizationCompatibility = Compatibility(
    name = "Letterboxd",
    packageName = "com.letterboxd.letterboxd",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF8000,
    targets = listOf(AppTarget(version = "3.6.7"), AppTarget(version = "3.6.9"), AppTarget(version = "3.6.14"), AppTarget(version = "3.6.15")),
)

private val listActions = Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/lists/ListActionsFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private val saveList = Fingerprint(
    definingClass = LIST_EDITOR,
    name = "save",
    returnType = "V",
    custom = { method, _ ->
        val parameters = method.parameterTypes
        // 3.6.14 replaced the Runnable callback with a Kotlin function.
        parameters.size == 2 && parameters[1].toString() == CALLBACK &&
            parameters[0].toString() in listOf("Ljava/lang/Runnable;", CALLBACK)
    },
)

private val listEditorResult = Fingerprint(
    definingClass = LIST_HOST,
    name = "editList\$lambda\$0",
    returnType = "V",
    parameters = listOf(LIST_HOST, ACTIVITY_RESULT),
)

private val appIconCapability = Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/user/SettingsAppIconFragment;",
    name = "canChangeAppIcon_delegate\$lambda\$0",
    returnType = "Z",
    parameters = emptyList(),
)

private fun MutableMethod.referenceIndex(opcode: Opcode, reference: String): Int {
    val matches = implementation!!.instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == opcode && (instruction as? ReferenceInstruction)?.reference.toString() == reference
    }
    return matches.singleOrNull()?.index
        ?: throw PatchException("Expected one reference to $reference in $definingClass->$name.")
}

@Suppress("unused")
internal val copyListsPatch = bytecodePatch {
    compatibleWith(customizationCompatibility)

    execute {
        val actions = listActions.method
        val resultIndex = actions.referenceIndex(Opcode.INVOKE_VIRTUAL, CLONE_CAPABILITY) + 1
        val result = actions.implementation!!.instructions.elementAt(resultIndex)
        if (result.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Expected a Boolean result from the list clone capability check.")
        }
        actions.addInstruction(
            resultIndex + 1,
            "sget-object v${(result as OneRegisterInstruction).registerA}, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
        )

        // The editor already downloads every entry and serializes the edited order for creation.
        // Omitting clonedFrom makes this a regular list creation using those explicit entries.
        val save = saveList.method
        val sourceIdIndex = save.referenceIndex(Opcode.IGET_OBJECT, "${LIST_EDITOR}->listId:Ljava/lang/String;")
        val sourceId = save.implementation!!.instructions.elementAt(sourceIdIndex) as OneRegisterInstruction
        save.replaceInstruction(sourceIdIndex, "const/4 v${sourceId.registerA}, 0x0")

        // Older editors don't return a created list ID. On 3.6.14, use the ID the
        // editor already sends on successful creation. Edits still refresh the source.
        if (save.parameterTypes.first().toString() == CALLBACK) {
            val resultHandler = listEditorResult.method
            val instructions = resultHandler.implementation!!.instructions
            val refresh = instructions.firstOrNull { instruction ->
                instruction.opcode == Opcode.INVOKE_DIRECT &&
                    (instruction as? ReferenceInstruction)?.reference.toString() ==
                    "${LIST_HOST}->getViewModel()Lcom/letterboxd/letterboxd/ui/activities/list/ListViewModel;"
            } ?: throw PatchException("Could not find the list refresh after editing.")

            resultHandler.addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { p1 }, ${ACTIVITY_RESULT}->getResultCode()I
                    move-result v0
                    # Activity.RESULT_OK is -1.
                    add-int/lit8 v0, v0, 0x1
                    if-nez v0, :stock

                    invoke-virtual { p1 }, ${ACTIVITY_RESULT}->getData()Landroid/content/Intent;
                    move-result-object p1
                    if-eqz p1, :refresh
                    const-string v0, "createdListId"
                    invoke-virtual { p1, v0 }, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                    if-eqz p1, :refresh

                    invoke-virtual { p0 }, ${LIST_HOST}->getActivity()Landroidx/fragment/app/FragmentActivity;
                    move-result-object v0
                    instance-of v0, v0, $MAIN_ACTIVITY
                    if-eqz v0, :refresh
                    invoke-virtual { p0 }, ${LIST_HOST}->getActivity()Landroidx/fragment/app/FragmentActivity;
                    move-result-object v0
                    check-cast v0, $MAIN_ACTIVITY
                    invoke-virtual { v0, p1 }, ${MAIN_ACTIVITY}->listSelected(Ljava/lang/String;)V
                    return-void
                """,
                ExternalLabel("stock", instructions.first()),
                ExternalLabel("refresh", refresh),
            )
        }
    }
}

@Suppress("unused")
internal val changeAppIconPatch = bytecodePatch {
    compatibleWith(customizationCompatibility)

    execute {
        appIconCapability.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
