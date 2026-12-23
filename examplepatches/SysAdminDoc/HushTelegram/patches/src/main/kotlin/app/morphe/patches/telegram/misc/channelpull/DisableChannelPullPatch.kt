/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.channelpull

import app.morphe.util.names.origString
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.one
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origRef
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origInterfaces
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy

private const val PATCH = "Disable pull to next channel"
internal const val CHANNEL_PULL = "$EXTENSION_PACKAGE/misc/ChannelPull;"
internal const val FORUM_TOPIC_PULL = "$EXTENSION_PACKAGE/misc/ForumTopicPull;"
private const val CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val CHAT_OBJECT = "Lorg/telegram/messenger/ChatObject;"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val VIEW = "Landroid/view/View;"
// Float constants as their bit patterns: nothing here converts a float while patching, since Morphe
// Manager's 32-bit ARM JVM gets floating-point intrinsics wrong (PatchTimeFloatCallsTest).
private const val PULL_DISTANCE_DP = 0x42dc0000 // 110f
private const val ONE = 0x3f800000 // 1f

@Suppress("unused")
val disableChannelPullPatch = bytecodePatch(
    name = PATCH,
    description = "Stops pulling up at the bottom of a channel from jumping to the next channel. A second switch does " +
        "the same for forum topics, and a third lets Back return to where you were after a tap on the pinned message. " +
        "The channel switch starts on and the others start off. Find them in HushTelegram settings > Conversations.",
    default = true,
) {
    category("Conversations")
    dependsOn(settingsPatch, telegramExtensionPatch)
    compatibleWith(*AppCompatibilities.telegram())
    execute {
        requireStatusMethod("disableChannelPull")
        val sites = resolveChannelPullSites()
        // Verify both insertions on copies before either host or the build fact changes.
        sites.insert(MutableMethod(ImmutableMethod.of(sites.scroll)), MutableMethod(ImmutableMethod.of(sites.touch)))
        sites.insert(sites.scroll, sites.touch)
        enableStatus("disableChannelPull")
        // A switch of its own that a build may not fit, which leaves the pulls alone.
        if (applyPinnedReturn(sites.chat.definingClass, sites.chat)) enableCapability("pinnedReturn")
    }
}

/** Renamed state is bound across the layout manager, drawing, touch release and next-chat opener. */
internal class ChannelPullSites(
    val scroll: MutableMethod,
    val scrollGate: Int,
    val channelCall: Int,
    val topicEntry: Int,
    val commonEntry: Int,
    val scrollExit: Int,
    val offsetWrite: Int,
    val scrollActivity: Int,
    val touch: MutableMethod,
    val releaseGate: Int,
    val retract: Int,
    val transitionCall: Int,
    val activity: Int,
    val topic: FieldReference,
    val offset: FieldReference,
    val drawable: FieldReference,
    val list: FieldReference,
    val transition: MethodReference,
    /** The open chat's group or channel, on the chat screen. */
    val chat: FieldReference,
) {
    fun insert(scrollMethod: MutableMethod, touchMethod: MutableMethod) {
        guard(scrollMethod, scrollGate, scrollExit, scrollActivity, "stopBottomPull", "stopTopicPull")
        guard(touchMethod, releaseGate, retract, activity, "keepChannelStill", "keepTopicStill")
    }

    /** Telegram's own topic flag picks the switch: a topic pull asks the topic switch, any other pull the channel one. */
    private fun guard(method: MutableMethod, at: Int, exit: Int, holder: Int, channelHook: String, topicHook: String) {
        val answer = method.freeLocalsAt(PATCH, at, 1, targets = listOf(exit), highest = 15).single()
        method.addInstructionsAtControlFlowLabel(at, """
            iget-boolean v$answer, v$holder, $topic
            if-nez v$answer, :hush_topic
            invoke-static {}, $CHANNEL_PULL->$channelHook()Z
            move-result v$answer
            if-nez v$answer, :hush_retract
            goto :hush_stock
            :hush_topic
            invoke-static {}, $FORUM_TOPIC_PULL->$topicHook()Z
            move-result v$answer
            if-nez v$answer, :hush_retract
            :hush_stock
            nop
        """.trimIndent(), ExternalLabel("hush_retract", method.getInstruction(exit)))
    }
}

internal fun Method.isChannelPullScroll(): Boolean = returnType == "I" && parameterTypes.size == 3 &&
    parameterTypes[0].toString() == "I" && instructions().any { it.isChannelCall() } &&
    instructions().any { it.isBotForumCall() } && instructions().count { it.opcode == Opcode.INVOKE_SUPER } == 2

internal fun BytecodePatchContext.resolveChannelPullSites(): ChannelPullSites {
    requireRuntimeHooks()
    val candidates = mutableListOf<Method>()
    val calls = Mention.reference("$CHAT_OBJECT->isChannel($CHAT)Z") and Mention.reference("Lorg/telegram/messenger/UserObject;->isBotForum($USER)Z")
    forEachClassMentioning(calls) { owner ->
        if (!owner.origType.startsWith("Lapp/hushtelegram/extension/")) owner.methods.filterTo(candidates) { it.isChannelPullScroll() }
    }
    val found = candidates.one("bottom-pull layout manager", ::refuse)
    val layout = tgMutableClassDefBy(found.definingClass)
    val scroll = layout.methods.single { it.origName == found.origName && it.origParameterTypes == found.origParameterTypes && it.origReturnType == found.origReturnType }
    shape(!AccessFlags.STATIC.isSet(scroll.accessFlags), "scroll callback became static")
    val body = scroll.instructions()
    val flow = ControlFlow.of(scroll)
    val channelCall = body.indices.filter { body[it].isChannelCall() }.one("channel predicate", ::refuse)
    shape(channelCall >= 3 && channelCall + 12 < body.size, "channel predicate moved outside the pull branch")
    val currentChat = body[channelCall - 1].field()
    shape(body[channelCall - 1].opcode == Opcode.IGET_OBJECT && currentChat?.origType == CHAT &&
        body[channelCall].namedRegisters() == listOf(body[channelCall - 1].namedRegisters()[0]), "channel predicate lost its current chat")
    val owner = tgMutableClassDefBy(currentChat!!.definingClass)
    val holder = body[channelCall - 1].namedRegisters()[1]
    val value = body[channelCall - 1].namedRegisters()[0]
    shape(body[channelCall + 1].opcode == Opcode.MOVE_RESULT && body[channelCall + 1].namedRegisters() == listOf(value) &&
        body[channelCall + 2].opcode == Opcode.IF_EQZ && body[channelCall + 2].namedRegisters() == listOf(value) &&
        body[channelCall + 3].opcode == Opcode.IGET_OBJECT && body[channelCall + 3].field() == currentChat &&
        body[channelCall + 3].namedRegisters() == listOf(value, holder) &&
        body[channelCall + 4].opcode == Opcode.IGET_BOOLEAN && body[channelCall + 4].field()?.toString() == "$CHAT->megagroup:Z" &&
        body[channelCall + 4].namedRegisters() == listOf(value, value), "channel and megagroup tests no longer share the current chat")
    val groupBranch = channelCall + 5
    shape(body[groupBranch].opcode == Opcode.IF_EQZ && body[groupBranch].namedRegisters() == listOf(value), "megagroup result no longer selects topic fallback")
    val topicEntry = branch(flow, channelCall + 2)
    val commonEntry = branch(flow, groupBranch)
    shape(topicEntry == groupBranch + 1 && commonEntry == topicEntry + 6, "channel and topic branches no longer join in one place")
    val topic = body[topicEntry].field()
    shape(body[topicEntry].opcode == Opcode.IGET_BOOLEAN && topic?.origDefiningClass == owner.origType && topic.origType == "Z" &&
        body[topicEntry].namedRegisters() == listOf(value, holder) &&
        body[topicEntry + 1].opcode == Opcode.IF_EQZ && body[topicEntry + 1].namedRegisters() == listOf(value) &&
        body[topicEntry + 2].opcode == Opcode.IGET_OBJECT && body[topicEntry + 2].field()?.let { it.origDefiningClass == owner.origType && it.origType == USER } == true &&
        body[topicEntry + 2].namedRegisters() == listOf(value, holder) && body[topicEntry + 3].isBotForumCall() &&
        body[topicEntry + 3].namedRegisters() == listOf(value) && body[topicEntry + 4].opcode == Opcode.MOVE_RESULT &&
        body[topicEntry + 4].namedRegisters() == listOf(value) && body[topicEntry + 5].opcode == Opcode.IF_NEZ &&
        body[topicEntry + 5].namedRegisters() == listOf(value), "topic fallback no longer preserves the non-bot topic check")
    val scrollExit = branch(flow, topicEntry + 1)
    shape(branch(flow, topicEntry + 5) == scrollExit && body[scrollExit].opcode == Opcode.IGET && body[scrollExit].field()?.origType == "F",
        "topic refusal no longer goes to overscroll cleanup")
    val offset = body[scrollExit].field()!!
    instanceField(owner, topic!!, public = true)
    instanceField(owner, currentChat)
    instanceField(owner, offset)

    // Both ordinary scrolling calls precede the positive-dy, zero-scrolled pull test.
    val ordinary = body.indices.filter { body[it].opcode == Opcode.INVOKE_SUPER }
    val superOwner = ordinary.mapNotNull { body[it].call()?.definingClass }.distinct().one("ordinary scroll implementation", ::refuse)
    val ancestors = mutableSetOf<String>()
    var ancestor = layout.superclass
    while (ancestor != null && ancestor != "Ljava/lang/Object;" && ancestor !in ancestors) {
        ancestors += ancestor
        if (ancestor == superOwner) break
        ancestor = tgClassDefByOrNull(ancestor)?.superclass ?: refuse("missing layout manager ancestor $ancestor")
    }
    shape(superOwner in ancestors && tgClassDefByOrNull(superOwner)?.methods?.any { it.origName == scroll.origName &&
        it.origParameterTypes == scroll.origParameterTypes && it.origReturnType == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) &&
        it.implementation != null } == true, "ordinary scroll isn't a concrete inherited implementation")
    for (at in ordinary) {
        val call = body[at].call() ?: refuse("ordinary scroll lost its target")
        shape(at < channelCall - 3, "bottom pull no longer follows ordinary scrolling")
        shape(call.origName == scroll.origName && call.origReturnType == "I" &&
            call.origParameterTypes == scroll.origParameterTypes &&
            call.origDefiningClass == superOwner, "ordinary scroll target changed from the inherited callback")
        shape(body[at + 1].opcode == Opcode.MOVE_RESULT, "ordinary scroll result is no longer retained")
    }
    val scrolled = body[ordinary.last() + 1].namedRegisters().single()
    shape(body[ordinary.first() + 1].namedRegisters() == listOf(scrolled) && body.last().opcode == Opcode.RETURN &&
        body.last().namedRegisters() == listOf(scrolled) && body[channelCall - 3].opcode == Opcode.IF_LEZ &&
        branch(flow, channelCall - 3) == scrollExit && body[channelCall - 2].opcode == Opcode.IF_NEZ &&
        body[channelCall - 2].namedRegisters() == listOf(scrolled) && branch(flow, channelCall - 2) == scrollExit,
        "pull no longer requires positive drag after a zero stock scroll")

    val offsetWrite = (commonEntry until scrollExit).filter { body[it].opcode == Opcode.IPUT && body[it].field() == offset }.one("bottom offset accumulation", ::refuse)
    // Plus Messenger reads the offset a few lines up, before it scales the drag.
    val stored = body[offsetWrite].namedRegisters()[0]
    val added = body[offsetWrite - 1]
    val offsetRead = (offsetWrite - 5 until offsetWrite - 1).lastOrNull { it >= 0 && body[it].opcode == Opcode.IGET && body[it].field() == offset }
    shape(added.opcode == Opcode.ADD_FLOAT_2ADDR && added.namedRegisters()[0] == stored && offsetRead != null &&
        body[offsetRead].namedRegisters() == listOf(body[offsetRead].namedRegisters()[0], holder) &&
        body[offsetRead].namedRegisters()[0] in added.namedRegisters() &&
        (offsetRead + 1 until offsetWrite - 1).none { body[it].opcode.setsRegister() && body[it].namedRegisters().firstOrNull() == body[offsetRead].namedRegisters()[0] } &&
        body[offsetWrite].namedRegisters()[1] == holder,
        "bottom pull no longer accumulates its offset")
    shape(commonEntry !in reachable(flow, 0, channelCall) && offsetWrite !in reachable(flow, 0, commonEntry),
        "bottom pull can bypass the eligibility checks")
    val scrollGate = (commonEntry until offsetWrite).firstOrNull { body[it].opcode == Opcode.IGET && body[it].field() == offset }
        ?: refuse("bottom pull lost its initial offset read")
    shape(holder <= 15 && body[scrollGate].namedRegisters()[1] == holder && offsetWrite !in reachable(flow, 0, scrollGate),
        "bottom pull can accumulate around its initial offset read")
    // This whole region changes pull state. Its only entry is after every stock eligibility check.
    for (from in body.indices) for (to in flow.normal[from] + flow.exceptional[from]) {
        shape(to !in scrollGate until scrollExit || from in scrollGate until scrollExit || from == scrollGate - 1 && to == scrollGate,
            "bottom pull state can be entered around its eligibility checks")
    }
    val list = body.mapNotNull { it.field() }.filter { it.origDefiningClass == owner.origType &&
        tgClassDefByOrNull(it.type)?.methods?.any { method -> method.origName == "onTouchEvent" && method.origParameterTypes == listOf(MOTION_EVENT) } == true }
        .distinct().one("channel list field", ::refuse)
    instanceField(owner, list)
    val listOwner = tgMutableClassDefBy(list.type)
    val draw = listOwner.methods.filter { it.origName == "onDraw" && it.origParameterTypes == listOf(CANVAS) && it.origReturnType == "V" }.one("channel list drawing", ::refuse)
    val drawBody = draw.instructions()
    val drawable = body.mapNotNull { it.field() }.filter { field -> field.origDefiningClass == owner.origType && field.origType != list.origType &&
        drawBody.any { it.opcode == Opcode.IPUT_OBJECT && it.field() == field } &&
        tgClassDefByOrNull(field.type)?.methods?.any { method -> method.origName == "<init>" && method.origParameterTypes.let { params ->
            params.size == 7 && params.take(6) == listOf("I", VIEW, "J", "I", "I", "J") && params[6].startsWith("L") } } == true }
        .distinct().one("pull drawable field", ::refuse)
    // The constructor has seven declared parameters, with wide dialog/topic identifiers.
    val drawableOwner = tgMutableClassDefBy(drawable.type)
    shape(drawableOwner.origInterfaces.contains("Lorg/telegram/messenger/NotificationCenter\$NotificationCenterDelegate;") &&
        drawBody.any { it.field() == offset } && drawBody.any { it.call()?.let { call -> call.origDefiningClass == drawable.origType &&
            call.origParameterTypes == listOf(CANVAS, list.origType, "F", "F") && call.origReturnType == "V" } == true },
        "the accumulated offset isn't the drawn channel pull")
    instanceField(owner, drawable)
    val touch = listOwner.methods.filter { it.origName == "onTouchEvent" && it.origParameterTypes == listOf(MOTION_EVENT) && it.origReturnType == "Z" }.one("channel list touch", ::refuse)
    val touchBody = touch.instructions()
    val touchFlow = ControlFlow.of(touch)
    val progress = touchBody.indices.filter { touchBody[it].call()?.toString() == "Ljava/lang/Math;->min(FF)F" }.one("release progress", ::refuse)
    shape(progress >= 7 && progress + 12 < touchBody.size &&
        touchBody[progress - 7].opcode == Opcode.IGET && touchBody[progress - 7].field() == offset &&
        touchBody[progress - 6].let { it is NarrowLiteralInstruction && it.narrowLiteral == PULL_DISTANCE_DP } &&
        touchBody[progress - 5].call()?.origString() == "Lorg/telegram/messenger/AndroidUtilities;->dp(F)I" &&
        touchBody[progress - 2].opcode == Opcode.DIV_FLOAT_2ADDR &&
        touchBody[progress - 1].let { it is NarrowLiteralInstruction && it.narrowLiteral == ONE } &&
        touchBody[progress + 1].opcode == Opcode.MOVE_RESULT && touchBody[progress + 2].call()?.toString() == "$MOTION_EVENT->getAction()I" &&
        touchBody[progress + 3].opcode == Opcode.MOVE_RESULT && touchBody[progress + 5].opcode == Opcode.IF_NE,
        "release progress no longer checks ACTION_UP")
    val actionBranch = progress + 5
    val progressCheck = progress + 6
    val releaseGate = progress + 12
    val retract = branch(touchFlow, actionBranch)
    val action = touchBody[progress + 3].namedRegisters().single()
    val one = touchBody[actionBranch].namedRegisters().single { it != action }
    shape(touchBody.take(progress).lastOrNull { it.opcode.setsRegister() && it.namedRegisters().firstOrNull() == one }
        ?.let { it is NarrowLiteralInstruction && it.narrowLiteral == 1 } == true &&
        touchBody[progressCheck].opcode == Opcode.CMPL_FLOAT &&
        touchBody[progressCheck + 1].opcode == Opcode.IF_NEZ && branch(touchFlow, progressCheck + 1) == retract &&
        touchBody[progressCheck + 2].opcode == Opcode.IGET_OBJECT && touchBody[progressCheck + 2].field() == drawable &&
        touchBody[progressCheck + 3].opcode == Opcode.IF_EQZ && branch(touchFlow, progressCheck + 3) == retract &&
        touchBody[progressCheck + 4].opcode == Opcode.IGET_BOOLEAN &&
        touchBody[progressCheck + 4].field()?.let { it.origDefiningClass == drawable.origType && it.origType == "Z" } == true &&
        touchBody[progressCheck + 5].opcode == Opcode.IF_NEZ && branch(touchFlow, progressCheck + 5) == retract &&
        touchBody[retract].opcode == Opcode.IGET_OBJECT && touchBody[retract].field() == drawable,
        "release no longer shares Telegram's retraction branch")
    val activity = touchBody[progressCheck + 2].namedRegisters()[1]
    shape(activity <= 15 && touchBody.take(progress).any { it.opcode == Opcode.IGET && it.field() == offset && it.namedRegisters()[1] == activity } &&
        touchBody.drop(retract).any { it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE },
        "release lost its activity offset or ordinary touch handler")
    for (from in touchBody.indices) for (to in touchFlow.normal[from] + touchFlow.exceptional[from]) {
        shape(to !in releaseGate until retract || from in releaseGate until retract || from == releaseGate - 1 && to == releaseGate,
            "channel release can be entered around its eligibility checks")
    }
    // Since Telegram 13.4 the opener is the activity's own method, no longer a static accessor handed it.
    val transitionCall = (releaseGate until retract).filter { touchBody[it].call()?.let { call ->
        call.origDefiningClass == owner.origType && call.origParameterTypes.isEmpty() && call.origReturnType == "V" } == true }.one("next-chat release", ::refuse)
    val transition = touchBody[transitionCall].call()!!
    shape(touchBody[transitionCall].opcode == Opcode.INVOKE_VIRTUAL && touchBody[transitionCall].namedRegisters() == listOf(activity),
        "release no longer opens through its own activity")
    val opener = owner.methods.filter { it.origName == transition.origName && it.origParameterTypes == transition.origParameterTypes && it.origReturnType == transition.origReturnType }
        .one("next-chat opener", ::refuse).instructions()
    shape(opener.any { it.field() == topic } && opener.any { it.field() == drawable } && opener.any { it.reference() == "pulled" } &&
        opener.any { it.reference() == "chat_id" } && opener.any { it.call()?.origName == "presentFragment" },
        "release opener no longer binds this drawable and topic state")
    return ChannelPullSites(scroll, scrollGate, channelCall, topicEntry, commonEntry, scrollExit, offsetWrite, holder,
        touch, releaseGate, retract, transitionCall, activity, topic, offset, drawable, list, transition, currentChat)
}

private fun BytecodePatchContext.requireRuntimeHooks() {
    requireRuntimeHooks(CHANNEL_PULL, "channel", listOf("stopBottomPull", "keepChannelStill"))
    requireRuntimeHooks(FORUM_TOPIC_PULL, "topic", listOf("stopTopicPull", "keepTopicStill"))
}

private fun BytecodePatchContext.requireRuntimeHooks(type: String, kind: String, names: List<String>) {
    val owner = tgClassDefByOrNull(type)
    shape(owner != null && AccessFlags.PUBLIC.isSet(owner.accessFlags), "no public $kind pull runtime")
    for (name in names) {
        val params = emptyList<String>()
        shape(owner!!.methods.count { it.origName == name && it.origParameterTypes == params && it.origReturnType == "Z" &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) &&
            !AccessFlags.NATIVE.isSet(it.accessFlags) && !AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
            (it.implementation?.registerCount ?: -1) >= maxOf(1, params.size) &&
            it.instructions().any { instruction -> !instruction.opcode.format.isPayloadFormat } } == 1,
            "no callable public static runtime $name")
    }
}

private fun instanceField(owner: ClassDef, reference: FieldReference, public: Boolean = false) {
    val field = owner.fields.filter { it.origName == reference.origName && it.origType == reference.origType }.one("bound ${reference.name} field", ::refuse)
    shape(!AccessFlags.STATIC.isSet(field.accessFlags) && (!public || AccessFlags.PUBLIC.isSet(field.accessFlags)),
        "bound ${reference.name} field is not an accessible instance field")
}
private fun branch(flow: ControlFlow, at: Int): Int = flow.normal[at].filter { it != at + 1 }.one("branch at $at", ::refuse)
private fun reachable(flow: ControlFlow, from: Int, blocked: Int): Set<Int> {
    val reached = mutableSetOf<Int>()
    val pending = ArrayDeque(listOf(from))
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        if (at != blocked && reached.add(at)) pending.addAll(flow.normal[at] + flow.exceptional[at])
    }
    return reached
}
private fun refuse(reason: String): Nothing = throw PatchException("$PATCH: $reason; refuses changed channel pull geometry before editing")
private fun shape(valid: Boolean, reason: String) { if (!valid) refuse(reason) }
private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
private fun Instruction.reference() = origRef()
private fun Instruction.field(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.isChannelCall() = call()?.origString() == "$CHAT_OBJECT->isChannel($CHAT)Z"
private fun Instruction.isBotForumCall() = call()?.origString() == "Lorg/telegram/messenger/UserObject;->isBotForum($USER)Z"
