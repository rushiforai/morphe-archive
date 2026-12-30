import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val FIAM_DISPLAY = "Lcom/google/firebase/inappmessaging/FirebaseInAppMessagingDisplay;"
private const val EVENT_LIST_ACTIVITY = "Leu/livesport/LiveSport_cz/EventListActivity;"

internal fun FlashscoreRun.assertRatingPromptsOff() {
    // Disable rating prompts: the settings getBool answers false for the two rating keys.
    val getBool = classes.flatMap { it.methods }.single {
        it.returnType == "Z" && it.params().size == 1 && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.hasStringContaining(" using getBool!")
    }
    // v0 and v1 are scratch locals: they must not alias the parameters (this + the key = 2 ins).
    assertTrue(
        getBool.implementation!!.registerCount - 2 >= 2,
        "${getBool.definingClass}.${getBool.name} has fewer than 2 locals: ${getBool.implementation!!.registerCount} registers\n$diagnostics"
    )
    val getBoolInsns = getBool.instructions()
    val nameCall = (getBoolInsns.firstOrNull() as? ReferenceInstruction)?.reference as? MethodReference
    assertTrue(
        nameCall?.definingClass == "Ljava/lang/Enum;" && nameCall.name == "name",
        "${getBool.definingClass}.${getBool.name} does not read the key's name() first; got $nameCall\n$diagnostics"
    )
    val prologue = getBoolInsns.take(12)
    val prologueStrings = prologue.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
    assertTrue(
        prologueStrings == listOf("CAN_SHOW_RATING_BANNER", "CAN_SHOW_INAPP_RATING"),
        "${getBool.definingClass}.${getBool.name} prologue compares $prologueStrings\n$diagnostics"
    )
    val forcedFalse = prologue.indexOfFirst {
        it is NarrowLiteralInstruction && it.opcode == Opcode.CONST_4 && it.narrowLiteral == 0
    }
    assertTrue(
        forcedFalse > 0 && prologue.getOrNull(forcedFalse + 1)?.opcode == Opcode.RETURN,
        "${getBool.definingClass}.${getBool.name} prologue does not return false\n$diagnostics"
    )
}

/** Returns where EventListActivity.onResume reads the remote dialog's model, for [assertScreenKeptOn]. */
internal fun FlashscoreRun.assertMarketingPopupsBlocked(): Int {
    // Block marketing popups: since 26.11.4 the remote dialog is inlined into
    // EventListActivity.onResume. Found like the patch finds it: the parsed model is stored on
    // the helper (ctor "dialogSupport") after the "btnGoUrl" read, then read back for the null
    // check that guards the dialog; that read is overwritten with null at once.
    val dialogHelper = classes.single { cls ->
        cls.methods.any { it.name == "<init>" && it.hasStringContaining("dialogSupport") }
    }.type
    val onResume = klass(EVENT_LIST_ACTIVITY).method("onResume", emptyList())
    val resumeInsns = onResume.instructions()
    val urlIndex = resumeInsns.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "btnGoUrl"
    }
    assertTrue(urlIndex >= 0, "EventListActivity.onResume no longer reads \"btnGoUrl\"\n$diagnostics")
    val modelStore = (urlIndex + 1 until resumeInsns.size).first {
        resumeInsns[it].opcode == Opcode.IPUT_OBJECT && resumeInsns[it].fieldRef()?.definingClass == dialogHelper
    }
    val model = resumeInsns[modelStore].fieldRef()!!
    val modelRead = (modelStore + 1 until resumeInsns.size).first {
        resumeInsns[it].opcode == Opcode.IGET_OBJECT && resumeInsns[it].fieldRef() == model
    }
    val modelRegister = (resumeInsns[modelRead] as TwoRegisterInstruction).registerA
    val nulled = resumeInsns[modelRead + 1]
    assertTrue(
        (nulled.opcode == Opcode.CONST_4 || nulled.opcode == Opcode.CONST_16) &&
            (nulled as NarrowLiteralInstruction).narrowLiteral == 0 &&
            (nulled as OneRegisterInstruction).registerA == modelRegister,
        "onResume does not null the remote dialog model ($model) after reading it; found ${nulled.opcode}\n$diagnostics"
    )
    assertTrue(
        resumeInsns.subList(modelRead + 2, modelRead + 5).any {
            (it.opcode == Opcode.IF_NEZ || it.opcode == Opcode.IF_EQZ) &&
                (it as OneRegisterInstruction).registerA == modelRegister
        },
        "the nulled remote dialog model is not null-checked right after\n$diagnostics"
    )

    // Every Firebase In-App Messaging display implementation returns at once.
    val fiamDisplays = classes.filter { FIAM_DISPLAY in it.interfaces }
    assertTrue(fiamDisplays.isNotEmpty(), "no FirebaseInAppMessagingDisplay implementation found\n$diagnostics")
    for (display in fiamDisplays) {
        assertReturnsEarlyVoid(
            display.methods.single { it.name == "displayMessage" },
            label = "${display.type}.displayMessage()", diagnostics
        )
    }

    // In-app promo strips parse to an empty list.
    val stripParse = classes.flatMap { it.methods }.single {
        it.returnType == "Ljava/util/List;" && "Failed to parse InAppStrip JSON" in it.strings()
    }
    assertReturnsMethodCall(
        stripParse, "Ljava/util/Collections;", "emptyList",
        label = "InAppStrip parser ${stripParse.definingClass}.${stripParse.name}", diagnostics
    )
    return modelRead
}

internal fun FlashscoreRun.assertUpdatePromptsOff() {
    // Disable update prompts: the Play in-app update manager's getAppUpdateInfo() (the only
    // ()Task method with the "requestUpdateInfo(%s)" log) returns a failed Task at index 0, so the
    // success-only listener never runs; the stock body stays behind it.
    val taskType = "Lcom/google/android/gms/tasks/Task;"
    fun List<ClassDef>.updateInfoMethods() = flatMap { cls ->
        cls.methods.filter {
            it.returnType == taskType && it.parameterTypes.isEmpty() && it.implementation != null &&
                it.hasStringContaining("requestUpdateInfo(%s)")
        }
    }
    val updateInfo = classes.updateInfoMethods().single()
    val updateInsns = updateInfo.instructions()
    val taskLocal = (updateInsns[0] as OneRegisterInstruction).registerA
    assertTrue(
        updateInsns[0].opcode == Opcode.NEW_INSTANCE &&
            ((updateInsns[0] as ReferenceInstruction).reference as TypeReference).type == "Ljava/lang/Exception;" &&
            updateInsns[1].opcode == Opcode.INVOKE_DIRECT && updateInsns[1].methodRef()?.name == "<init>" &&
            updateInsns[1].methodRef()?.definingClass == "Ljava/lang/Exception;" &&
            updateInsns[1].argumentRegisters() == listOf(taskLocal) &&
            updateInsns[2].opcode == Opcode.INVOKE_STATIC && updateInsns[2].methodRef()?.definingClass == "Lcom/google/android/gms/tasks/Tasks;" &&
            updateInsns[2].methodRef()?.name == "forException" && updateInsns[2].argumentRegisters() == listOf(taskLocal) &&
            updateInsns[3].opcode == Opcode.MOVE_RESULT_OBJECT && (updateInsns[3] as OneRegisterInstruction).registerA == taskLocal &&
            updateInsns[4].opcode == Opcode.RETURN_OBJECT && (updateInsns[4] as OneRegisterInstruction).registerA == taskLocal &&
            taskLocal < updateInfo.implementation!!.registerCount - 1,
        "${updateInfo.definingClass}.${updateInfo.name}() does not return Tasks.forException first: ${updateInsns.take(5).map { it.opcode }}\n$diagnostics"
    )
    val updateStock = original.getValue(updateInfo.definingClass).methods.single {
        it.name == updateInfo.name && it.parameterTypes.isEmpty() && it.returnType == taskType
    }.instructions()
    assertEquals(updateStock.map { it.shape() }, updateInsns.drop(5).map { it.shape() }, "getAppUpdateInfo stock body changed")
    assertEquals(1, original.values.toList().updateInfoMethods().size, "the stock APK has more than one getAppUpdateInfo shape match")
}

internal fun FlashscoreRun.assertMarketingNotificationsBlocked() {
    // Block marketing notifications: HandlerInfo.process starts with the Heval gate that
    // returns at once while the switch is on; the stock body stays after the gate's label.
    val handlerInfo = classes.singleOrNull { it.type == "Leu/livesport/notification/handler/HandlerInfo;" }
        ?: error("HandlerInfo not found")
    val process = handlerInfo.methods.single {
        it.name == "process" && it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == "Landroid/content/Context;"
    }
    val processInsns = process.instructions()
    assertTrue(
        processInsns[0].opcode == Opcode.CONST_STRING &&
            ((processInsns[0] as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            "flashscore.block_marketing_notifications",
        "HandlerInfo.process does not start with the marketing gate",
    )
    assertTrue(
        processInsns.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Lapp/template/extension/hevalcontrols/HevalSettings;" && ref.name == "isEnabled"
        },
        "HandlerInfo.process has no HevalSettings.isEnabled call",
    )
    assertTrue(processInsns.any { it.opcode == Opcode.RETURN_VOID }, "HandlerInfo.process lost its stock body")
}
