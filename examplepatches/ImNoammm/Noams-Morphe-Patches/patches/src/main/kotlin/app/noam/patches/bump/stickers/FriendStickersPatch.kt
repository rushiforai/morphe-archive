package app.noam.patches.bump.stickers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.coreCallWrapper
import app.noam.patches.bump.shared.coreCaller
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.stringReference
import app.noam.patches.bump.shared.suspendCallsPatch
import app.noam.patches.bump.shared.typeReference
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.noam.patches.bump.shared.key
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import app.noam.patches.bump.shared.coroutineContinuation
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val OBJECT = "Ljava/lang/Object;"

@Suppress("unused")
val friendStickersPatch = bytecodePatch(
    name = "Friends' stickers on the side",
    description = "Adds a switch in Noam's Patches. When it's on, stickers friends send show as a small list in " +
        "the top-left corner instead of Bump's full-screen takeover. Tapping a line tells the friend you got it.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, suspendCallsPatch)

    execute {
        markFeature("friendStickers")
        val hook = Constants.FRIEND_STICKERS

        fun typesWithToString(prefix: String) = findMethods { _, method, code ->
            method.name == "toString" && code.any { it.stringReference?.startsWith(prefix) == true }
        }.map { it.type }.distinct()

        // A received sticker: SuperSendEvent(eventId, authorUserUid, superSendId, sentAt, streamSessionId).
        val event = typesWithToString("SuperSendEvent(eventId=").singleOrNull()
            ?: throw PatchException("No received sticker event found")
        // The state that opens the full-screen takeover is Show(event=...) holding just the event; the other
        // Show(event=..., group=...) is for a few special stickers and stays as it is.
        val show = typesWithToString("Show(event=").singleOrNull { type ->
            classDefBy(type).methods.any { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf(event) }
        } ?: throw PatchException("No received sticker state found")

        // Where that state is made, the next emit(state, continuation) hands it to the takeover. The emit becomes
        // the extension's, which calls Bump's own when the switch is off.
        var hooked = 0
        findMethods { _, _, code -> code.any { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == show } }.forEach { found ->
            val method = mutable(found)
            val code = method.code()
            val edits = mutableListOf<Pair<Int, String>>()
            code.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.NEW_INSTANCE || instruction.typeReference != show) return@forEachIndexed
                val state = (instruction as OneRegisterInstruction).registerA
                val at = (index + 1 until minOf(code.size, index + 12)).firstOrNull {
                    val ref = code[it].methodReference
                    code[it].opcode == Opcode.INVOKE_INTERFACE && ref?.name == "emit" && ref.parameterTypes.size == 2 &&
                        (code[it] as FiveRegisterInstruction).registerD == state
                } ?: return@forEachIndexed
                val call = code[at] as FiveRegisterInstruction
                edits += at to "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, " +
                    "$hook->emit($OBJECT$OBJECT$OBJECT)$OBJECT"
            }
            edits.sortedByDescending { it.first }.forEach { (index, smali) ->
                method.replaceInstruction(index, smali)
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("No received sticker hand-off found")

        // Friends' names and picture ids: Bump reads each friend's info into one of these.
        val userInfo = typesWithToString("UserInfo(userUid=").singleOrNull() ?: throw PatchException("No friend info type found")
        onMade(userInfo, "$hook->user")

        bridge(event)
    }
}

/** A method's key as written in a call: name(parameters)return. */
private fun MethodReference.key() = name + parameterTypes.joinToString("", "(", ")") + returnType

/** Adds `invoke-static { p0 }, [target]` at the end of every constructor of [type] that keeps `this` in p0. */
private fun BytecodePatchContext.onMade(type: String, target: String) {
    var hooked = 0
    mutableClassDefBy(type).methods.filter { it.name == "<init>" }.forEach { init ->
        val code = init.code()
        val parameterRegisters = init.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2L else 1L }.toInt()
        val self = init.implementation!!.registerCount - parameterRegisters - 1
        if (code.any { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == self }) return@forEach
        code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }.sortedDescending().forEach { index ->
            init.addInstructions(index, "invoke-static { p0 }, $target($OBJECT)V")
        }
        hooked++
    }
    if (hooked == 0) throw PatchException("No constructor of $type to hook")
}

/**
 * The bridge to Bump's suspend functions: the names it calls by, and the two objects it
 * calls into, kept as Bump makes them. [event] is the received sticker event type.
 */
private fun BytecodePatchContext.bridge(event: String) {
    // Marking friends' stickers as received: the core's mark_as_read, the wrapper class that calls it, and the
    // repository holding that wrapper whose method takes the list of events.
    val markCore = coreCallWrapper("mobile_api_power_action", "CorePowerActionInternal_power_action_mark_as_read")
    val repositories = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
    classDefForEach { classDef ->
        if (classDef.fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == markCore.type } &&
            classDef.methods.any { it.parameterTypes.map { p -> p.toString() }.firstOrNull() == "Ljava/util/List;" && it.parameterTypes.size == 2 && it.returnType == OBJECT }
        ) repositories += classDef
    }
    val repository = repositories.singleOrNull() ?: throw PatchException("Found ${repositories.size} super-send repositories")
    val markAsRead = repository.methods.single { it.parameterTypes.map { p -> p.toString() }.firstOrNull() == "Ljava/util/List;" && it.parameterTypes.size == 2 && it.returnType == OBJECT }
    val continuationImpl = markAsRead.parameterTypes[1].toString()
    onMade(repository.type, "${Constants.BRIDGE}->superSends")

    // Looking a sticker up: the core's get_sticker wrapper takes a content uid; Bump converts a sticker uid (what a
    // friend's StickerSuperSendId carries) to one with a static helper.
    val stickerCore = coreCallWrapper("mobile_api_sticker", "CoreStickerInternal_get_sticker")
    val contentUid = classDefBy(stickerCore.type).methods.single { it.key() == stickerCore.key }.parameterTypes[0].toString()
    val stickerSent = findMethods { _, method, code ->
        method.name == "toString" && code.any { it.stringReference?.startsWith("StickerSuperSendId(stickerUid=") == true }
    }.singleOrNull()?.type ?: throw PatchException("No sticker super-send type")
    val stickerUid = classDefBy(stickerSent).fields.single { !AccessFlags.STATIC.isSet(it.accessFlags) }.type
    val convert = findMethods { _, method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == contentUid &&
            method.parameterTypes.map { it.toString() } == listOf(stickerUid)
    }.firstOrNull() ?: throw PatchException("No sticker uid conversion")
    onMade(stickerCore.type, "${Constants.BRIDGE}->stickers")

    stillPicture(continuationImpl)
    imageLoader()

    fun String.dotted() = removePrefix("L").removeSuffix(";").replace('/', '.')
    mutableClassDefBy(Constants.BRIDGE).methods.forEach { method ->
        val value = when (method.name) {
            "stickerLookup" -> stickerCore.key.substringBefore('(')
            "stickerContentClass" -> convert.type.dotted()
            "stickerContentMethod" -> convert.key.substringBefore('(')
            "markAsRead" -> markAsRead.name
            else -> return@forEach
        }
        method.replaceInstruction(0, "const-string v0, \"$value\"")
    }
}

/**
 * A friend's picture: most are short videos cut out around the person, others are plain images. Bump has one place
 * that turns any of them into a still image, still(friend, kind of picture, continuation), used by its widget and
 * notifications; the kind comes from the core by the picture's id.
 */
private fun BytecodePatchContext.stillPicture(continuationImpl: String) {
    val kinds = coreCaller("mobile_api_cutout", "CoreCutoutInternal_cutout_type")
    val kindOf = classDefBy(kinds.type).methods.single { it.key() == kinds.key }
    val avatar = kindOf.parameterTypes.single().toString()
    val makers = findMethods { _, _, code -> code.any { it.stringReference == "stillCutout" } }.map { it.type }.toSet()
    val maker = makers.singleOrNull()?.let { classDefBy(it) } ?: throw PatchException("Found ${makers.size} picture makers")
    val still = maker.methods.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.size == 3 && it.returnType == OBJECT &&
            it.parameterTypes[1].toString() == kindOf.returnType && it.parameterTypes[2].toString() == continuationImpl
    } ?: throw PatchException("No still picture method")
    val kindField = maker.fields.singleOrNull { it.type == kinds.type } ?: throw PatchException("No picture kinds in the picture maker")
    val friend = still.parameterTypes[0].toString()
    if (classDefBy(friend).methods.none { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf("J", avatar) })
        throw PatchException("A friend's picture is asked for differently")

    onMade(maker.type, "${Constants.BRIDGE}->pictures")
    fillBridge(
        "stillPicture", 3,
        """
            check-cast p0, ${maker.type}
            check-cast p5, $continuationImpl
            new-instance v0, $avatar
            invoke-direct { v0, p3, p4 }, $avatar-><init>(J)V
            iget-object v1, p0, ${maker.type}->${kindField.name}:${kinds.type}
            invoke-virtual { v1, v0 }, ${kinds.type}->${kinds.key}
            move-result-object v1
            if-nez v1, :known
            return-object v1
            :known
            new-instance v2, $friend
            invoke-direct { v2, p1, p2, v0 }, $friend-><init>(J$avatar)V
            invoke-virtual { p0, v2, v1, p5 }, ${maker.type}->${still.key()}
            move-result-object v0
            return-object v0
        """,
    )
}

/** Replaces the body of the bridge's static method [name], with [locals] registers of its own. */
private fun BytecodePatchContext.fillBridge(name: String, locals: Int, smali: String) {
    mutableClassDefBy(Constants.BRIDGE).apply {
        val stub = methods.single { it.name == name }
        val parameters = stub.parameterTypes.sumOf { if (it.toString() == "J") 2L else 1L }.toInt()
        methods.remove(stub)
        methods.add(
            ImmutableMethod(
                type, stub.name, stub.parameters.map { ImmutableMethodParameter(it.type, null, null) }, stub.returnType,
                stub.accessFlags, null, null, MutableMethodImplementation(locals + parameters),
            ).toMutable().apply { addInstructionsWithLabels(0, smali) },
        )
    }
}

/**
 * Bump's image loader (Coil). It knows how to load a sticker by its uid: it asks the core for the sticker's sizes and
 * takes the next one when an address is gone. An animated sticker also has stills, which Bump loads by a type of their
 * own, StickerStill(stills, fallbackSize).
 */
private fun BytecodePatchContext.imageLoader() {
    fun typeWithToString(prefix: String) = findMethods { _, method, code ->
        method.name == "toString" && code.any { it.stringReference?.startsWith(prefix) == true }
    }.map { it.type }.distinct().singleOrNull() ?: throw PatchException("No single $prefix type")
    fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
    /** The field written after [label] in the type's toString. */
    fun fieldAfter(type: String, label: String): FieldReference {
        val code = classDefBy(type).methods.single { it.name == "toString" }.code()
        val at = code.indexOfFirst { it.stringReference == label }.takeIf { it >= 0 } ?: throw PatchException("No $label in $type")
        return code.drop(at).firstNotNullOfOrNull { it.field()?.takeIf { field -> field.definingClass == type } }
            ?: throw PatchException("No field after $label in $type")
    }
    fun parameters(method: Method) = method.parameterTypes.map { it.toString() }

    // ImageRequest and its Builder(context): the builder's copy constructor shows which of its fields is the data.
    val context = "Landroid/content/Context;"
    val request = typeWithToString("ImageRequest(context=")
    val data = fieldAfter(request, ", data=")
    val builders = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        val made = classDef.methods.filter { it.name == "<init>" }.map(::parameters)
        if (listOf(context) in made && listOf(request, context) in made) builders += classDef
    }
    val builder = builders.singleOrNull() ?: throw PatchException("Found ${builders.size} image request builders")
    val copy = builder.methods.single { it.name == "<init>" && parameters(it) == listOf(request, context) }.code()
    val read = copy.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.field() == data }.takeIf { it >= 0 }
        ?: throw PatchException("The image request builder doesn't copy the data")
    val builderData = copy[read + 1].takeIf { it.opcode == Opcode.IPUT_OBJECT }?.field() ?: throw PatchException("No data in the image request builder")
    val build = builder.methods.single { it.returnType == request && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val size = builder.methods.single { it.name != "<init>" && it.returnType == "V" && parameters(it) == listOf("I") }

    // The loader, execute(request, continuation), and the static that gives the app's one loader.
    val continuation = coroutineContinuation()
    val loaders = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        classDef.methods.filter { AccessFlags.PUBLIC.isSet(it.accessFlags) && it.returnType == OBJECT && parameters(it) == listOf(request, continuation) }
            .forEach { loaders += classDef.type to it.name }
    }
    val (loader, execute) = loaders.singleOrNull() ?: throw PatchException("Found ${loaders.size} image loaders")
    val shared = findMethods { _, method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == loader && parameters(method) == listOf(context)
    }.singleOrNull() ?: throw PatchException("No single shared image loader")
    fillBridge(
        "load", 2,
        """
            new-instance v0, ${builder.type}
            invoke-direct { v0, p0 }, ${builder.type}-><init>($context)V
            iput-object p1, v0, ${builder.type}->${builderData.name}:$OBJECT
            invoke-virtual { v0, p2 }, ${builder.type}->${size.name}(I)V
            invoke-virtual { v0 }, ${builder.type}->${build.name}()$request
            move-result-object v0
            invoke-static { p0 }, ${shared.type}->${shared.key}
            move-result-object v1
            check-cast p3, $continuation
            invoke-virtual { v1, v0, p3 }, $loader->$execute($request$continuation)$OBJECT
            move-result-object v0
            return-object v0
        """,
    )

    val success = typeWithToString("SuccessResult(image=")
    val image = fieldAfter(success, "SuccessResult(image=")
    fillBridge(
        "imageOf", 1,
        """
            instance-of v0, p0, $success
            if-nez v0, :good
            const/4 v0, 0x0
            return-object v0
            :good
            check-cast p0, $success
            iget-object v0, p0, $success->${image.name}:${image.type}
            return-object v0
        """,
    )

    // What the core answers for a sticker, turned into Bump's own Image(...) or Animated(..., stills=...).
    val output = typeWithToString("GetStickerOutput(variant=")
    val answer = fieldAfter(output, "GetStickerOutput(variant=")
    // The one for its notifications prints the same way, but without a thumbHash.
    val still = typeWithToString("StickerStill(stills=")
    val list = "Ljava/util/ArrayList;"
    val animated = findMethods { _, method, code ->
        method.name == "toString" && code.any { it.stringReference == "Animated(main=" } && code.any { it.stringReference == ", stills=" } &&
            code.any { it.stringReference == ", thumbHash=" }
    }.singleOrNull()?.type ?: throw PatchException("No single animated sticker type")
    val variant = classDefBy(animated).interfaces.single()
    // R8 left two copies of the same conversion; either will do.
    val convert = findMethods { _, method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == variant && parameters(method) == listOf(answer.type)
    }.firstOrNull() ?: throw PatchException("No sticker variant conversion")
    // An answer that came later is in the bridge's own box.
    val box = typeWithToString("BridgeResult(value=")
    val boxed = fieldAfter(box, "BridgeResult(value=")
    fillBridge(
        "variant", 1,
        """
            instance-of v0, p0, $box
            if-eqz v0, :open
            check-cast p0, $box
            iget-object p0, p0, $box->${boxed.name}:${boxed.type}
            :open
            instance-of v0, p0, $output
            if-nez v0, :good
            const/4 v0, 0x0
            return-object v0
            :good
            check-cast p0, $output
            iget-object v0, p0, $output->${answer.name}:${answer.type}
            invoke-static { v0 }, ${convert.type}->${convert.key}
            move-result-object v0
            return-object v0
        """,
    )
    if (classDefBy(still).methods.none { it.name == "<init>" && parameters(it) == listOf("J", list) }) throw PatchException("A sticker's still is made differently")
    val stills = fieldAfter(animated, ", stills=").takeIf { it.type == list } ?: throw PatchException("Unexpected sticker stills")
    val main = fieldAfter(animated, "Animated(main=")
    val mainSize = classDefBy(main.type).fields.single { it.type == "J" && !AccessFlags.STATIC.isSet(it.accessFlags) }
    fillBridge(
        "still", 4,
        """
            instance-of v0, p0, $animated
            if-eqz v0, :none
            check-cast p0, $animated
            iget-object v0, p0, $animated->${stills.name}:$list
            invoke-virtual { v0 }, $list->isEmpty()Z
            move-result v1
            if-nez v1, :none
            iget-object v1, p0, $animated->${main.name}:${main.type}
            iget-wide v2, v1, ${main.type}->${mainSize.name}:J
            new-instance v1, $still
            invoke-direct { v1, v2, v3, v0 }, $still-><init>(J$list)V
            return-object v1
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
}
