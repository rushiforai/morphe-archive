package app.template.patches.flashscore.misc.notifications

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.template.patches.flashscore.competitions.fieldAfter
import app.template.patches.flashscore.competitions.requireEnumIds
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.flashscore.spoiler.CONFIG_TO_STRING
import app.template.patches.flashscore.spoiler.PUSH_HANDLERS
import app.template.patches.flashscore.spoiler.classByToString
import app.template.patches.flashscore.spoiler.rewriteStub
import app.template.patches.flashscore.spoiler.stub
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val ALERT_CHANNELS = "Lapp/template/extension/flashscore/AlertChannels;"
private const val APP_CLASS = "Leu/livesport/LiveSport_cz/App;"
private const val STRING = "Ljava/lang/String;"

/** NotificationConfig.toString()'s label of the alert type. */
internal const val CONFIG_ALERT_TYPE = ", settingTypeId="

/** The app's names of the alert types AlertChannels.groupOf sorts, with their ids. */
internal val ALERT_TYPES = mapOf(
    "LINEUPS" to 10, "START_TIME" to 20, "CURRENT_SCORE" to 30, "CURRENT_SCORE_INCIDENT" to 31, "RED_CARDS" to 32,
    "EVENT_STAGE_END" to 50, "EVENT_STAGE_START" to 51, "FINISHED" to 60,
    "PLAYER_LINEUP" to 200, "PLAYER_GOAL" to 201, "PLAYER_RED_CARD" to 205,
)

internal val SEPARATE_ALERT_TYPES = HevalFeature(
    id = "flashscore.alert_channels",
    name = "Separate alert types",
    description = "Gives goals, red cards, starts, ends and line-ups their own sound in Android's notification settings.",
    category = FlashscoreControlsCategory.NOTIFICATIONS,
    default = false,
    restartRequired = true,
    icon = "bell",
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Method.params() = parameterTypes.map(CharSequence::toString)
private fun Method.calls(ref: Method) = implementation?.instructions?.any { insn ->
    insn.methodRef()?.let { it.definingClass == ref.definingClass && it.name == ref.name && it.parameterTypes.map(CharSequence::toString) == ref.params() } == true
} == true

/** The builder of the match alerts and the index of its one alert-data constructor call. */
internal fun alertBuilders(classes: Iterable<ClassDef>, config: String, data: String): List<Pair<Method, Int>> = classes.flatMap { classDef ->
    classDef.methods.mapNotNull { method ->
        val params = method.params()
        if (AccessFlags.STATIC.isSet(method.accessFlags) || params.size != 3 || params[0] != "Landroid/content/Context;" || params[1] != config) return@mapNotNull null
        val insns = method.implementation?.instructions?.toList() ?: return@mapNotNull null
        val calls = insns.indices.filter { i -> insns[i].methodRef()?.let { it.definingClass == data && it.name == "<init>" } == true }
        calls.singleOrNull()?.let { method to it }
    }
}

// Separate alert types (2026-12-24, owner request: a sound per kind of alert). Android ties the sound to the notification
// channel, and the app has one for every match alert. The three match push handlers get their alert from one builder
// (26.12.2: hf4.a(Context, NotificationConfig, image)), which holds the push's type (settingTypeId) and creates the alert
// data once, with the channel id as first argument.
// 1. The builder starts with AlertChannels.begin(config), which notes the type (AlertChannels.alertType reads the field).
// 2. Right before the alert data is created its channel id goes through AlertChannels.channel(id): with the switch on, the
//    app's match channel becomes the type's own one, a copy of it. The voice channel and any other id stay.
// 3. Application.onCreate ends with AlertChannels.prepare(), which creates the channels early (or removes them again).
// Only types of the app's own list are sorted (checked against its enum names and ids); others keep the app's channel.
@Suppress("unused")
val separateAlertTypesPatch = flashscoreControls.featurePatch(
    SEPARATE_ALERT_TYPES,
    description = "Lets you set a sound for each kind of match alert.",
    default = true,
) {
    classDefBy(ALERT_CHANNELS)

    // Find every site before the first edit.
    val config = classByToString(CONFIG_TO_STRING)
    val data = classByToString(ALERT_DATA_TO_STRING)
    val typeField = config.methods.single { it.name == "toString" && it.parameterTypes.isEmpty() }.fieldAfter(CONFIG_ALERT_TYPE, config.type, Opcode.IGET)

    val classes = mutableListOf<ClassDef>()
    classDefForEach { classes += it }
    val builders = alertBuilders(classes, config.type, data.type)
    val (found, createAt) = builders.singleOrNull() ?: throw PatchException("${builders.size} match alert builders, expected one: ${builders.map { it.first.definingClass }}")
    // Every match push handler must use it, and it must read the type itself.
    PUSH_HANDLERS.forEach { handler ->
        if (classDefBy(handler).methods.none { it.name == "process" && it.calls(found) }) throw PatchException("$handler.process does not call ${found.definingClass}->${found.name}")
    }
    if (found.implementation!!.instructions.none { insn -> ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let { it.definingClass == config.type && it.name == typeField.name } == true }) {
        throw PatchException("${found.definingClass}->${found.name} does not read the alert type ${typeField.name}")
    }
    val builder = mutableClassDefBy(found.definingClass).methods.single { it.name == found.name && it.params() == found.params() && it.returnType == found.returnType }
    val create = builder.instructions.toList()[createAt]
    val createRef = create.methodRef()!!
    if (create !is RegisterRangeInstruction || createRef.parameterTypes.first().toString() != STRING) {
        throw PatchException("${data.type}.<init> is not a range call with the channel id first")
    }
    // The object, then the channel id. NotificationDataCustom.toString names its first field channelId.
    val channel = create.startRegister + 1
    builder.requireNoBranchTargetAt(0, "Alert type hook")

    val enums = classes.filter { it.superclass == "Ljava/lang/Enum;" }.filter { classDef ->
        val names = classDef.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions
            ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }?.toSet().orEmpty()
        names.containsAll(ALERT_TYPES.keys)
    }
    requireEnumIds(enums.singleOrNull() ?: throw PatchException("${enums.size} enums name the alert types, expected one"), ALERT_TYPES)

    val app = mutableClassDefBy(APP_CLASS)
    val onCreate = app.methods.single { it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty() }
    val returns = onCreate.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    if (returns.isEmpty()) throw PatchException("$APP_CLASS.onCreate()V has no return-void")
    val typeStub = mutableClassDefBy(ALERT_CHANNELS).methods.stub(ALERT_CHANNELS, "alertType")

    // Edits, later index first.
    typeStub.rewriteStub(
        """
            check-cast p0, ${config.type}
            iget p0, p0, ${config.type}->${typeField.name}:I
            return p0
        """,
    )
    builder.addInstructionsAtControlFlowLabelChecked(
        createAt,
        """
            invoke-static/range { v$channel .. v$channel }, $ALERT_CHANNELS->channel($STRING)$STRING
            move-result-object v$channel
        """.trimIndent(),
    )
    builder.addInstructionsChecked(0, "invoke-static/range { p2 .. p2 }, $ALERT_CHANNELS->begin(Ljava/lang/Object;)V")
    returns.sortedDescending().forEach { onCreate.addInstructionsAtControlFlowLabelChecked(it, "invoke-static {}, $ALERT_CHANNELS->prepare()V") }
}
