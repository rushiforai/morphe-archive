/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.inbox

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.CHAT_MODULE_LIBRARY
import app.morphe.patches.pinedrama.shared.MODULE_ABIS
import app.morphe.patches.pinedrama.shared.ModuleDex
import app.morphe.patches.pinedrama.shared.ModuleMethod
import app.morphe.patches.pinedrama.shared.buildName
import app.morphe.patches.pinedrama.shared.callThroughLocals
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.patches.pinedrama.shared.objectIn
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.patches.pinedrama.shared.valueIn
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.getReference
import app.morphe.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val KEEP_UNSENT = "Lapp/morphe/extension/pinedrama/inbox/KeepUnsent;"
private const val KEEP_UNSENT_PATCH = "Keep unsent messages"
private const val MESSAGE_BODY = "Lcom/bytedance/im/core/proto/MessageBody;"

/**
 * The method on PineDrama's recall updater that turns a message into an unsent one. Both ways a
 * recall reaches the chat, the message's own extension map and a status message, end here with
 * the id of the message to recall, the id of whoever recalled it, the message body and its
 * type. The class and method names are obfuscated, so the method is found by its parameters
 * and the three log lines only this method writes.
 *
 * It and the four below are in the chat module Google Play delivers after PineDrama's first
 * launch (see [ModuleDex]). Up to 48.0.4 they were in the base APK.
 */
internal val recallApply = ModuleMethod(
    what = "applying an unsend",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", MESSAGE_BODY, "I"),
    strings = listOf("RecallMessageUpdater", "No server message id is found.", "msg to recalled is not found: "),
)

/**
 * The method on PineDrama's ext updater that gives a stored message the server's newer extensions,
 * reached from an UpdateMessageExt status message or an ext update message. A message reads as
 * unsent from its extensions alone, and after the phone has been offline an unsend can arrive
 * this way and never reach the recall updater (Hushfeed #568). Found by its parameters, the two unsent
 * keys it reads and its log line.
 */
internal val messageExtUpdate = ModuleMethod(
    what = "updating a message's extensions",
    parameters = listOf("Ljava/util/Map;", "L", "J", MESSAGE_BODY),
    strings = listOf("s:is_recalled", "s:recalled", "handle update"),
)

/**
 * The callback a refresh command saves through once the server has sent the message again: the
 * server's copy goes over the stored one, which after an unsend is the unsent copy (Hushfeed #568). The
 * callback holds the stored message. Found by its name and the log lines only it writes.
 */
internal val refreshedMessageSave = ModuleMethod(
    what = "saving a refreshed message",
    name = "onSuccess",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("Msg successfully refreshed", "RefreshMessageUpdaterhandleMsgRefresh"),
)

/**
 * The converter that builds PineDrama's message from the server's copy, or writes that copy over the
 * stored message when there is one, before it is saved. Every message the server sends comes
 * through it, so one that was sent and unsent while PineDrama wasn't syncing does too: it reaches the
 * phone already unsent and never passes the recall, ext or refresh steps (Hushfeed #568). It is static and
 * hands back the stored message's type, and only it reads the sender's basic ext info.
 */
internal val serverMessageConvert = ModuleMethod(
    what = "building a message from the server's copy",
    parameters = listOf("L", "Ljava/lang/String;", "L", MESSAGE_BODY, "I", "I"),
    strings = listOf("s:message_index_is_local", "s:basic_ext_info"),
    matches = { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == method.parameterTypes[2].toString()
    },
)

/**
 * The getter the chat reads a message's content from, a JSON string that holds the text of a
 * text message. The IM SDK's message class keeps the names of its public methods, though not
 * its own name, so the class is told apart by the getters it has next to this one. Unlike the
 * code above it is in the base APK.
 */
internal object MessageContentFingerprint : Fingerprint(
    name = "getContent",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    custom = { _, classDef ->
        classDef.methods.any { it.name == "getContentPB" } &&
            classDef.methods.any { it.name == "getLocalExtValue" } &&
            classDef.methods.any { it.name == "getMsgId" && it.returnType == "J" }
    },
)

/**
 * The result type the method hands back when it has applied a recall. The method builds two
 * result objects from a null Integer: the one for a recall with no server message id, which
 * comes first, and the one for a recall it applied, which comes last, just before the method
 * returns. The names are obfuscated, so the type is read out of the method.
 */
internal fun appliedResultTypeIn(method: Method): String {
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("$KEEP_UNSENT_PATCH: the recall method has no body")
    val built = instructions.withIndex().mapNotNull { (index, instruction) ->
        if (instruction.opcode != Opcode.NEW_INSTANCE) return@mapNotNull null
        val type = instruction.getReference<TypeReference>()?.type ?: return@mapNotNull null
        val constructedFromNull = instructions.drop(index + 1).take(4).any { next ->
            next.opcode == Opcode.INVOKE_DIRECT && next.getReference<MethodReference>()?.let {
                it.name == "<init>" && it.definingClass == type &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Integer;")
            } == true
        }
        type.takeIf { constructedFromNull }
    }.toList()
    if (built.size != 2 || built[0] == built[1]) {
        throw PatchException(
            "$KEEP_UNSENT_PATCH: expected two result types built from a null Integer, found " +
                "${built.size} (${built.joinToString()}).",
        )
    }
    return built.last()
}

/**
 * The registers the ext update holds its new extensions, its stored message and its MessageBody
 * in, as `pN` names. They come from the method's own parameters: the long between the message
 * and the body takes two registers, so the body sits one further up than its place in the list
 * says. Naming the long's upper half instead made ART reject the updater's whole
 * class (Hushfeed 0.86.0's release walk).
 */
internal fun extUpdateArguments(method: Method): Triple<String, String, String> {
    val types = method.parameterTypes.map { it.toString() }
    val body = types.indexOf(MESSAGE_BODY)
    if (types.size < 2 || types[0] != "Ljava/util/Map;" || body < 2) {
        throw PatchException("$KEEP_UNSENT_PATCH: the ext update no longer takes (Map, message, ..., MessageBody): $types")
    }
    val receiver = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    fun register(index: Int) = "p" + (receiver + types.take(index).sumOf { if (it == "J" || it == "D") 2 else 1 })
    return Triple(register(0), register(1), register(body))
}

/** The one constructor of [owner], refused unless it begins with its super call. */
private fun onlyConstructorOf(owner: MutableClass): MutableMethod {
    val constructors = owner.methods.filter { it.name == "<init>" && it.implementation != null }
    if (constructors.size != 1) {
        throw PatchException("$KEEP_UNSENT_PATCH: expected one constructor on ${owner.type}, found ${constructors.size}.")
    }
    return constructors.single().also { constructor ->
        val first = constructor.implementation!!.instructions.first()
        if (first.opcode != Opcode.INVOKE_DIRECT || first.getReference<MethodReference>()?.name != "<init>") {
            throw PatchException("$KEEP_UNSENT_PATCH: the constructor of ${owner.type} no longer starts with its super call.")
        }
    }
}

/** The single `return-object` of [method] as its index and register, for a hook on the way out. */
private fun onlyReturnOf(method: MutableMethod, what: String): Pair<Int, Int> {
    val returns = method.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.toList()
    if (returns.size != 1) throw PatchException("$KEEP_UNSENT_PATCH: $what has ${returns.size} returns, expected one.")
    val (index, returned) = returns.single()
    val register = (returned as OneRegisterInstruction).registerA
    if (register > 15) {
        throw PatchException("$KEEP_UNSENT_PATCH: $what returns from v$register, out of reach of a plain call.")
    }
    return index to register
}

/** Puts every hook that belongs in the chat module into [module]. */
internal fun keepUnsentIn(module: ModuleDex) {
    // 1. The recall itself: ask before it is applied, and leave as if it had been.
    val recall = module.edit(KEEP_UNSENT_PATCH, recallApply)
    recall.apply {
        // The question writes v0 for its answer, and bringing p3 and p4 within reach takes two more locals.
        requireLocals(KEEP_UNSENT_PATCH, 2)
        val applied = appliedResultTypeIn(this)
        guardAtEntry(
            KEEP_UNSENT_PATCH,
            callThroughLocals(
                KEEP_UNSENT_PATCH,
                "invoke-static",
                "$KEEP_UNSENT->shouldKeep(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;I)Z",
                objectIn("p0"),
                objectIn("p1"),
                objectIn("p2"),
                objectIn("p3"),
                valueIn("p4"),
            ),
            """
                new-instance v0, $applied
                const/4 v1, 0x0
                invoke-direct {v0, v1}, $applied-><init>(Ljava/lang/Integer;)V
                return-object v0
            """,
        )
    }

    // 2. The updater itself, so a clear later has one to hand the recalls back to.
    val updater = onlyConstructorOf(module.edit(KEEP_UNSENT_PATCH, recall.definingClass))
    updater.addInstruction(1, "invoke-static/range {p0 .. p0}, $KEEP_UNSENT->updaterCreated(Ljava/lang/Object;)V")

    // 2b. The IM SDK's core object the updater works through, so a clear can make an updater
    // after PineDrama has restarted, when none has been made yet. Its type is the updater's
    // fourth constructor parameter.
    val coreType = updater.parameterTypes.getOrNull(3)?.toString()
        ?: throw PatchException("$KEEP_UNSENT_PATCH: the constructor of ${updater.definingClass} has no fourth parameter.")
    onlyConstructorOf(module.edit(KEEP_UNSENT_PATCH, coreType))
        .addInstruction(1, "invoke-static/range {p0 .. p0}, $KEEP_UNSENT->imCreated(Ljava/lang/Object;)V")

    // 2c. An unsend that comes as the message's newer extensions: the updater gets them
    // without the unsent keys when the message is kept. Its own first read of the map is
    // the one replaced, so nothing it does afterwards sees the old one.
    module.edit(KEEP_UNSENT_PATCH, messageExtUpdate).apply {
        requireLocals(KEEP_UNSENT_PATCH, 3)
        val (ext, message, body) = extUpdateArguments(this)
        addInstructions(
            0,
            callThroughLocals(
                KEEP_UNSENT_PATCH,
                "invoke-static",
                "$KEEP_UNSENT->keepExtUpdate(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;",
                objectIn(ext),
                objectIn(message),
                objectIn(body),
            ) + "\nmove-result-object $ext",
        )
    }

    // 2d. An unsend that comes as a refresh: the save step gets the stored message back in
    // place of the server's unsent copy when the message is kept.
    module.edit(KEEP_UNSENT_PATCH, refreshedMessageSave).apply {
        requireLocals(KEEP_UNSENT_PATCH, 2)
        addInstructions(
            0,
            callThroughLocals(
                KEEP_UNSENT_PATCH,
                "invoke-static",
                "$KEEP_UNSENT->keepRefreshed(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                objectIn("p0"),
                objectIn("p1"),
            ) + "\nmove-result-object p1",
        )
    }

    // 2e. A message that reaches the phone already unsent: the converter is told at its start
    // what the stored copy was, since it writes the server's copy into that same object, and
    // hands what it built to the keep step just before it returns. The return goes in first,
    // so the index read for it still holds.
    module.edit(KEEP_UNSENT_PATCH, serverMessageConvert).apply {
        val (index, register) = onlyReturnOf(this, "the message converter")
        addInstructionsAtControlFlowLabel(
            index,
            "invoke-static {v$register}, $KEEP_UNSENT->keepArrived(Ljava/lang/Object;)V",
        )
        // The stored message and the server's copy are the third and fourth parameters, next to each other.
        addInstruction(0, "invoke-static/range {p2 .. p3}, $KEEP_UNSENT->arriving(Ljava/lang/Object;Ljava/lang/Object;)V")
    }
}

/**
 * The marker on a kept message, in [method], the content getter. Read at the getter's one return, from
 * the local that holds the content.
 */
internal fun markKeptIn(method: MutableMethod) = method.apply {
    val (index, register) = onlyReturnOf(this, "the content getter")
    val locals = implementation!!.registerCount - numberOfParameterRegisters
    if (register >= locals) {
        throw PatchException("$KEEP_UNSENT_PATCH: the content getter returns from v$register, which is not a local it can rewrite.")
    }
    addInstructions(
        index,
        """
            invoke-static {p0, v$register}, $KEEP_UNSENT->markContent(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$register
        """,
    )
}

@Suppress("unused")
val keepUnsentMessagesPatch = bytecodePatch(
    name = "Keep unsent messages",
    description = "Keeps a message in your chat when the other person unsends it, instead of " +
        "removing it, and can mark it as unsent. A button removes the kept messages. Messages you " +
        "unsend yourself are still removed. It needs a copy of PineDrama saved from Google Play, " +
        "since the APKMirror bundle comes without the chat code it changes. Starts off. Turn it on " +
        "in HushPine settings > Inbox. TikTok can see this, and it might get your PineDrama account banned.",
    default = false,
) {
    category("Inbox")
    dependsOn(settingsPatch, sharedExtensionPatch)

    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // An APK holds one ABI's module when it came from Play, none when it came from APKMirror.
        val modules = MODULE_ABIS.map { resourceFile("lib/$it/$CHAT_MODULE_LIBRARY") }
            .filter { it.isFile }
            .mapNotNull { file -> ModuleDex.read(file)?.let { file to it } }
        if (modules.isEmpty()) {
            println(
                "[$KEEP_UNSENT_PATCH] Left out on ${packageMetadata.buildName}: this APK doesn't carry PineDrama's " +
                    "chat module ($CHAT_MODULE_LIBRARY). Google Play delivers it, APKMirror's bundle doesn't have it.",
            )
            return@execute
        }

        // Every module is edited before any is written, so one that doesn't fit changes nothing.
        modules.map { (file, module) -> file to module.also(::keepUnsentIn).write() }
            .forEach { (file, bytes) -> file.writeBytes(bytes) }

        // 3. The content getter, so a kept message can say it was unsent.
        markKeptIn(MessageContentFingerprint.method)

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, " +
                "Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableKeepUnsent()V",
        )
    }
}
