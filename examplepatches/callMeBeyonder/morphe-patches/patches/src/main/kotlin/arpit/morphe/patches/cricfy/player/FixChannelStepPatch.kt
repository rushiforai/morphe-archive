package arpit.morphe.patches.cricfy.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import arpit.morphe.patches.cricfy.shared.Constants.COMPATIBILITY_CRICFY_TV
import arpit.morphe.patches.cricfy.shared.antiTamperPatch
import arpit.morphe.patches.cricfy.shared.repairInvalidArrayPayloads
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11n
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Fixes the player's next/previous channel buttons.
 *
 * In 7.3-7.5 the player state stores the neighbour *indexes* of the channel list
 * (`ev.e`/`ev.f`), but the click handler treats them as channel **ids** and looks them up in
 * a list that is never populated (`ev.h`), then calls
 * `PlayerRepository.i(0, "<index>", "")`. That changes the channel id to a number while
 * keeping the previous stream URL, so the channel does not change; when the number happens
 * to match a real channel id it looks like a random few channels.
 *
 * On top of that, the list handed to the player is built as
 * `[clicked] + shuffled(others).take(16)`, so even a working next button could only cycle a
 * shuffled subset of channels.
 *
 * This patch:
 * 1. rewrites the playlist builder to rotate the **full** channel list so it starts at the
 *    clicked channel and keeps the surrounding order (all channels, cyclic),
 * 2. rewrites the click handler to use the precomputed neighbour index literally, read that
 *    channel from the playlist and open it through `PlayerRepository.c(channel, list)` - the
 *    same path a tap on a related channel takes.
 *
 * The player's `dispatchKeyEvent` is extended so the remote's channel up/down keys
 * (`KEYCODE_CHANNEL_UP`/`CHANNEL_DOWN`) and media next/previous keys call the same handler as
 * the on-screen buttons. Media keys that are routed to the app's media session by the system
 * still never reach the view.
 *
 * Both methods are located structurally (a class extending `PlayerView` with a `(String)V`
 * method comparing `"next"`/`"previous"`; a static `(channel, List)` method returning `PP`
 * that shuffles and takes 16), so R8 renames do not matter.
 */
@Suppress("unused")
val fixChannelStepPatch = bytecodePatch(
    name = "Fix next/previous channel buttons",
    description = "Makes the player's on-screen next/previous buttons and the TV remote's " +
        "channel up/down keys switch through every channel of the list in order, instead of " +
        "cycling a shuffled subset or not switching at all.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRICFY_TV)

    // Re-signing trips the native tamper check, which keeps the app from starting at all.
    dependsOn(antiTamperPatch)

    execute {
        val targets = findChannelStepTargets()

        // Replace the click handler body; the rest of the original method stays as dead code.
        val viewClass = mutableClassDefBy(targets.viewType)
        val stepMethod = viewClass.methods.single { method ->
            method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf(STRING)
        }
        checkRegisterHeadroom(stepMethod, "channel step method")
        stepMethod.addInstructions(0, targets.stepImplementation())

        // Route the remote's channel up/down keys to the same handler. The original method only
        // reacts to the media keys, so channel keys fell through to the superclass and did
        // nothing.
        val keyMethod = viewClass.methods.singleOrNull { method ->
            method.name == "dispatchKeyEvent" &&
                method.returnType == "Z" &&
                method.parameterTypes.map(CharSequence::toString) ==
                listOf(KEY_EVENT)
        } ?: error("No dispatchKeyEvent(KeyEvent)Z in ${targets.viewType}.")
        keyMethod.addInstructions(0, targets.keyHandlerImplementation())

        // Replace the playlist builder body with a rotation of the full list.
        repairInvalidArrayPayloads(targets.builderType)
        val builderClass = mutableClassDefBy(targets.builderType)
        val builderMethod = builderClass.methods.single { method ->
            method.name == targets.builderName &&
                method.returnType == targets.playlistType &&
                method.parameterTypes.map(CharSequence::toString) ==
                listOf(targets.channelType, "Ljava/util/List;")
        }
        checkRegisterHeadroom(builderMethod, "playlist builder")
        builderMethod.addInstructions(0, targets.rotationImplementation(builderMethod))
    }
}

/** Both patched methods keep `p0`/`p1` and 4 scratch registers. */
private fun checkRegisterHeadroom(method: MutableMethod, name: String) {
    val registers = method.implementation?.registerCount ?: error("The $name has no implementation.")
    check(registers >= 6) { "The $name declares $registers registers, fewer than the 6 the fix needs." }
}

private class ChannelStepTargets(
    val viewType: String,
    val stepMethodName: String,
    val repositoryField: FieldReference,
    val stateField: FieldReference,
    val getValueMethod: MethodReference,
    val stateType: String,
    val eventType: String,
    val eventField: FieldReference,
    val nextField: FieldReference,
    val previousField: FieldReference,
    val contextField: FieldReference,
    val playlistField: FieldReference,
    val itemsMethod: MethodReference,
    val switchMethod: MethodReference,
    val channelType: String,
    val playlistType: String,
    val builderType: String,
    val builderName: String,
) {
    /**
     * Code prepended to the click handler. The handler declares 8 registers, so `v0`-`v3`
     * do not overlap `p0`/`p1`.
     */
    fun stepImplementation(): String = """
        iget-object v0, p0, $viewType->${repositoryField.name}:${repositoryField.type}
        if-eqz v0, :morphe_step_done

        iget-object v1, v0, ${repositoryField.type}->${stateField.name}:${stateField.type}
        invoke-virtual {v1}, ${stateField.type}->${getValueMethod.name}()${getValueMethod.returnType}
        move-result-object v1

        instance-of v2, v1, $stateType
        if-eqz v2, :morphe_step_done

        check-cast v1, $stateType
        iget-object v1, v1, $stateType->${eventField.name}:${eventField.type}
        if-eqz v1, :morphe_step_done
        check-cast v1, $eventType

        const-string v2, "next"
        invoke-virtual {v2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v2
        if-eqz v2, :morphe_step_previous
        iget-object v2, v1, $eventType->${nextField.name}:${nextField.type}
        goto :morphe_step_index
        :morphe_step_previous
        iget-object v2, v1, $eventType->${previousField.name}:${previousField.type}
        :morphe_step_index
        if-eqz v2, :morphe_step_done

        invoke-static {v2}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I
        move-result v2

        iget-object v1, v0, ${repositoryField.type}->${contextField.name}:${contextField.type}
        if-eqz v1, :morphe_step_done
        iget-object v1, v1, ${contextField.type}->${playlistField.name}:${playlistField.type}
        if-eqz v1, :morphe_step_done
        invoke-virtual {v1}, ${playlistField.type}->${itemsMethod.name}()${itemsMethod.returnType}
        move-result-object v1
        if-eqz v1, :morphe_step_done
        invoke-interface {v1}, Ljava/util/List;->isEmpty()Z
        move-result v3
        if-nez v3, :morphe_step_done

        if-gez v2, :morphe_step_clamped_low
        const/4 v2, 0x0
        :morphe_step_clamped_low
        invoke-interface {v1}, Ljava/util/List;->size()I
        move-result v3
        if-lt v2, v3, :morphe_step_clamped_high
        add-int/lit8 v2, v3, -0x1
        :morphe_step_clamped_high
        invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
        move-result-object v3
        check-cast v3, $channelType
        invoke-virtual {v0, v3, v1}, ${switchMethod.definingClass}->${switchMethod.name}(${switchMethod.parameterTypes.joinToString("")})${switchMethod.returnType}

        :morphe_step_done
        return-void
    """
    /**
     * Code prepended to `dispatchKeyEvent`: maps the remote's channel up/down keys (and the
     * media next/previous keys) to the same handler as the on-screen buttons.
     */
    fun keyHandlerImplementation(): String = """
        invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I
        move-result v0
        if-nez v0, :morphe_key_super

        invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I
        move-result v0
        const/16 v1, 0xa6
        if-ne v0, v1, :morphe_key_next
        const/16 v1, 0xa7
        if-ne v0, v1, :morphe_key_previous
        const/16 v1, 0x57
        if-ne v0, v1, :morphe_key_next
        const/16 v1, 0x58
        if-ne v0, v1, :morphe_key_previous
        goto :morphe_key_super

        :morphe_key_next
        const-string v0, "next"
        goto :morphe_key_call

        :morphe_key_previous
        const-string v0, "previous"

        :morphe_key_call
        invoke-virtual {p0, v0}, $viewType->$stepMethodName(Ljava/lang/String;)V
        const/4 v0, 0x1
        return v0

        :morphe_key_super
    """

    /**
     * Code prepended to the playlist builder: copy the full channel list and rotate it so the
     * clicked channel comes first while the surrounding order is preserved (the player's
     * initial source is the first item, and the stored neighbour indexes are positions in
     * this rotated list).
     */
    fun rotationImplementation(builder: MutableMethod): String {
        val instructions = builder.instructions.toList()
        val constructorCallIndex = instructions.indexOfFirst { instruction ->
            val method = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            method != null && method.name == "<init>" && method.definingClass == playlistType
        }
        check(constructorCallIndex >= 0) {
            "The playlist builder no longer constructs $playlistType."
        }
        val constructor = (instructions[constructorCallIndex] as ReferenceInstruction)
            .reference as MethodReference
        val constructorReference = buildString {
            append(constructor.definingClass)
            append("->")
            append(constructor.name)
            append("(")
            constructor.parameterTypes.forEach { append(it) }
            append(")")
            append(constructor.returnType)
        }
        val parameters = constructor.parameterTypes.map(CharSequence::toString)

        val construction = when {
            // `PP(items)`: 7.3.
            parameters == listOf(LIST) ->
                "invoke-direct {v3, v2}, $constructorReference"

            // `PP(items, channels = emptyList())`: 7.4/7.5 Kotlin default-mask constructor.
            parameters.size == 4 && parameters[0] == LIST && parameters[1] == LIST -> {
                val invoke = instructions[constructorCallIndex] as? Instruction35c
                    ?: error("Unexpected constructor call format in the playlist builder.")
                val arguments = listOf(
                    invoke.registerC,
                    invoke.registerD,
                    invoke.registerE,
                    invoke.registerF,
                    invoke.registerG,
                ).take(invoke.registerCount)
                // invoke-direct {instance, items, channels, mask, marker}
                val maskRegister = arguments[3]
                val mask = instructions.take(constructorCallIndex).lastOrNull { instruction ->
                    instruction is Instruction11n && instruction.registerA == maskRegister
                }?.let { (it as Instruction11n).narrowLiteral } ?: 2
                """
                    const/4 v0, 0x${Integer.toHexString(mask)}
                    const/4 v1, 0x0
                    invoke-direct {v3, v2, v1, v0, v1}, $constructorReference
                """.trimIndent()
            }

            else -> error(
                "Unsupported $playlistType constructor ${parameters.joinToString("")} in the " +
                    "playlist builder.",
            )
        }

        return """
            new-instance v2, Ljava/util/ArrayList;
            invoke-direct {v2, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
            invoke-virtual {v2, p0}, Ljava/util/ArrayList;->indexOf(Ljava/lang/Object;)I
            move-result v1
            neg-int v1, v1
            invoke-static {v2, v1}, Ljava/util/Collections;->rotate(Ljava/util/List;I)V

            new-instance v3, $playlistType
            $construction
            return-object v3
        """
    }
}

private const val KEY_EVENT = "Landroid/view/KeyEvent;"
private const val PLAYER_VIEW = "Landroidx/media3/ui/PlayerView;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"

private fun BytecodePatchContext.findChannelStepTargets(): ChannelStepTargets {
    val viewTypes = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.superclass == PLAYER_VIEW) viewTypes += classDef.type
    }
    check(viewTypes.size == 1) {
        "Expected exactly one class extending $PLAYER_VIEW, found ${viewTypes.size}: $viewTypes."
    }
    val viewType = viewTypes.single()

    val stepSignatures = classDefBy(viewType).methods.filter { method ->
        method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(STRING)
    }
    check(stepSignatures.size == 1) {
        "Expected exactly one (String)V method in $viewType, found ${stepSignatures.size}."
    }

    // The view class carries the invalid array-data payloads; repair it before reading the
    // method implementation.
    repairInvalidArrayPayloads(viewType)

    val viewClass = mutableClassDefBy(viewType)
    val stepMethod = viewClass.methods.single { method ->
        method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(STRING)
    }
    val instructions = stepMethod.instructions.toList()

    val fieldReads = instructions.mapIndexedNotNull { index, instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@mapIndexedNotNull null
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@mapIndexedNotNull null
        index to field
    }
    val methodReferences = instructions.mapNotNull { instruction ->
        (instruction as? ReferenceInstruction)?.reference as? MethodReference
    }

    // `this.playerRepository` - the only field of the view class read by the handler.
    val repositoryField = fieldReads.firstOrNull { (_, field) ->
        field.definingClass == viewType
    }?.second ?: error("No repository field read in the channel step method.")

    // The repository fields read next: the state flow and then the playlist context.
    val repositoryFields = fieldReads
        .filter { (_, field) -> field.definingClass == repositoryField.type }
        .distinctBy { (_, field) -> field.name to field.type }
    val stateField = repositoryFields.getOrNull(0)?.second
        ?: error("No state flow field read from ${repositoryField.type}.")
    val contextField = repositoryFields.getOrNull(1)?.second
        ?: error("No playlist context field read from ${repositoryField.type}.")

    val getValueMethod = methodReferences.firstOrNull { method ->
        method.definingClass == stateField.type && method.name == "getValue" &&
            method.parameterTypes.isEmpty()
    } ?: error("No getValue() call on ${stateField.type}.")

    val stateType = instructions.firstNotNullOfOrNull { instruction ->
        if (instruction.opcode == Opcode.INSTANCE_OF) {
            (instruction as? ReferenceInstruction)?.reference?.toString()
        } else {
            null
        }
    } ?: error("No state type check in the channel step method.")

    val eventRead = fieldReads.firstOrNull { (_, field) -> field.definingClass == stateType }
        ?: error("No field of $stateType read in the channel step method.")
    val eventType = instructions.drop(eventRead.first + 1).firstNotNullOfOrNull { instruction ->
        if (instruction.opcode == Opcode.CHECK_CAST) {
            (instruction as? ReferenceInstruction)?.reference?.toString()
        } else {
            null
        }
    } ?: error("No cast of the state payload in the channel step method.")

    val nextStringIndex = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.CONST_STRING &&
            (instruction as? ReferenceInstruction)?.reference?.toString() == "next"
    }
    check(nextStringIndex >= 0) { "The channel step method no longer compares \"next\"." }

    val neighbourFields = fieldReads
        .filter { (index, field) ->
            index > nextStringIndex && field.definingClass == eventType && field.type == STRING
        }
        .map { it.second }
    check(neighbourFields.size >= 2) {
        "Expected next and previous fields on $eventType, found ${neighbourFields.size}."
    }
    val nextField = neighbourFields[0]
    val previousField = neighbourFields[1]

    val playlistField = fieldReads.firstOrNull { (_, field) ->
        field.definingClass == contextField.type
    }?.second ?: error("No playlist field read from ${contextField.type}.")

    val itemsMethod = methodReferences.firstOrNull { method ->
        method.definingClass == playlistField.type && method.name == "getItems" &&
            method.parameterTypes.isEmpty()
    } ?: error("No getItems() call on ${playlistField.type}.")

    // The channel switch call in the fallback path: `repository.<name>(channel, list)`. Its
    // name is R8-renamed per build (7.3 `b`, 7.4/7.5 `c`), so it is matched by shape only.
    val switchMethod = methodReferences.firstOrNull { method ->
        method.definingClass == repositoryField.type && method.returnType == "V" &&
            method.parameterTypes.map(CharSequence::toString).let { parameters ->
                parameters.size == 2 && parameters[0] != LIST && parameters[1] == LIST
            }
    } ?: error("No channel switch method on ${repositoryField.type}.")

    val channelType = switchMethod.parameterTypes[0].toString()

    val builders = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.accessFlags and AccessFlags.STATIC.value != 0 &&
                method.returnType == playlistField.type &&
                method.parameterTypes.map(CharSequence::toString) == listOf(channelType, LIST)
            ) {
                builders += classDef.type to method.name
            }
        }
    }
    check(builders.size == 1) {
        "Expected exactly one static ($channelType, List)${playlistField.type} playlist builder, " +
            "found ${builders.size}: $builders."
    }
    val (builderType, builderName) = builders.single()

    return ChannelStepTargets(
        viewType = viewType,
        stepMethodName = stepMethod.name,
        repositoryField = repositoryField,
        stateField = stateField,
        getValueMethod = getValueMethod,
        stateType = stateType,
        eventType = eventType,
        eventField = eventRead.second,
        nextField = nextField,
        previousField = previousField,
        contextField = contextField,
        playlistField = playlistField,
        itemsMethod = itemsMethod,
        switchMethod = switchMethod,
        channelType = channelType,
        playlistType = playlistField.type,
        builderType = builderType,
        builderName = builderName,
    )
}
