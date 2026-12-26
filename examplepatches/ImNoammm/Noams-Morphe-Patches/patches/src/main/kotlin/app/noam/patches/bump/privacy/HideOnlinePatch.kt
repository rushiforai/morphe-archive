package app.noam.patches.bump.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.callsCore
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.coreCaller
import app.noam.patches.bump.shared.skipCoreCallWhen
import app.noam.patches.bump.shared.fieldReference
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.key
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.methodsWithString
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.stringReference
import app.noam.patches.bump.shared.literal
import app.noam.patches.bump.shared.typeReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val BELL_ITEM = "GalaxyGateAccessPointContribution"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val RECT = "Landroid/graphics/Rect;"
private const val OBJECT = "Ljava/lang/Object;"

private fun MethodReference.parameters() = parameterTypes.map { it.toString() }

/** Every register an instruction names. */
private fun Instruction.registers(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

@Suppress("unused")
val hideOnlinePatch = bytecodePatch(
    name = "Ghost mode",
    description = "Adds a Ghost mode button on the map, under the notifications bell. When it's on, Bump doesn't send " +
        "that you have the app open, that you're in a chat, or what you're doing there, typing included. " +
        "Location sharing keeps working.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        // The core hears that the app was opened, and from then on uploads it for friends by itself. It has to hear
        // it: without that it never starts, and Bump stays on a white screen (tried on 2.139.2). So right before,
        // the extension turns off that upload inside the core.
        val opened = coreCaller("base", "BaseInternal_on_foreground")
        mutable(opened).apply {
            addInstructions(
                code().indexOfFirst { it.callsCore("base", "BaseInternal_on_foreground") },
                "invoke-static {}, ${Constants.GHOST}->opening()V",
            )
        }

        // "The app is in use", when Bump's screen is resumed.
        val active = coreCaller("base", "BaseInternal_on_foreground_active")
        mutable(active).apply {
            skipCoreCallWhen(code().indexOfFirst { it.callsCore("base", "BaseInternal_on_foreground_active") }, "${Constants.GHOST}->skipActive()Z")
        }

        // "This chat is on screen", which puts you in the chat for the others, typing included.
        val visible = coreCaller("mobile_api_chat", "SpaceProxy_set_visible")
        mutable(visible).apply {
            val code = code()
            val call = code.indexOfFirst { it.callsCore("mobile_api_chat", "SpaceProxy_set_visible") }
            // set_visible(proxy handle J, visible Z, callback): the flag is the fourth register named.
            val flag = (code[call] as FiveRegisterInstruction).registerF
            if (code[call].methodReference!!.parameterTypes.map { it.toString() }.getOrNull(1) != "Z" || flag > 15) {
                throw PatchException("Unexpected chat visibility call in $definingClass->$name")
            }
            addInstructions(
                call,
                """
                    invoke-static { v$flag }, ${Constants.GHOST}->chatVisible(Z)Z
                    move-result v$flag
                """,
            )
        }

        // What you're doing in a chat (typing with the text, recording, picking media) goes out as a "set my
        // activity" command for the chat's "linear:" view, through the one static that sends chat commands.
        // Bump sends its own "no activity" singleton through the same static when you stop.
        class ChatSender(val sender: MethodReference, val activity: String, val none: FieldReference)
        val senders = findMethods { _, _, code -> code.any { it.stringReference == "linear:" } }.mapNotNull { found ->
            val code = classDefBy(found.type).methods.single { it.key() == found.key }.code()
            code.mapNotNull { it.methodReference?.takeIf { ref -> it.opcode == Opcode.INVOKE_STATIC && ref.parameterTypes.size == 3 } }
                .distinct().firstNotNullOfOrNull { sender ->
                    val command = sender.parameterTypes[1].toString()
                    // A chat command implements the command type.
                    fun isCommand(type: String) = classDefByOrNull(type)?.let { command in it.interfaces } == true
                    val activity = code.mapNotNull { if (it.opcode == Opcode.NEW_INSTANCE) it.typeReference else null }
                        .distinct().singleOrNull(::isCommand) ?: return@firstNotNullOfOrNull null
                    val none = code.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                        .distinct().singleOrNull { it.type == it.definingClass && isCommand(it.type) } ?: return@firstNotNullOfOrNull null
                    ChatSender(sender, activity, none)
                }
        }.distinctBy { it.sender.toString() }
        val chat = senders.singleOrNull() ?: throw PatchException("Found ${senders.size} chat activity senders")
        mutableClassDefBy(chat.sender.definingClass).methods.single {
            it.name == chat.sender.name && it.parameterTypes.map { type -> type.toString() } == chat.sender.parameterTypes.map { type -> type.toString() }
        }.apply {
            val command = chat.sender.parameterTypes[1].toString()
            // The sender has no spare register, so the extension looks up "no activity" itself.
            addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, ${Constants.GHOST}->chatCommand(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, $command
                """,
            )
        }
        fun javaName(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')
        mutableClassDefBy(Constants.GHOST).methods.single { it.name == "activityCommand" }
            .replaceInstruction(0, "const-string v0, \"${javaName(chat.activity)}\"")
        mutableClassDefBy(Constants.GHOST).methods.single { it.name == "noActivityField" }
            .replaceInstruction(0, "const-string v0, \"${javaName(chat.none.definingClass)} ${chat.none.name}\"")

        // The button. The map's top-right column (profile picture, notifications bell) is a list of items sharing
        // one interface, item(modifier, composer, changed); the bell is the notification inbox's item.
        val bellItem = findMethods { _, _, code -> code.any { it.stringReference?.endsWith(BELL_ITEM) == true } }
            .singleOrNull() ?: throw PatchException("No notifications bell item found")
        val bellItemClass = classDefBy(bellItem.type)
        val itemInterface = bellItemClass.interfaces.singleOrNull() ?: throw PatchException("The bell item has no single interface")
        val itemMethod = classDefBy(itemInterface).methods.singleOrNull()
            ?.takeIf { it.returnType == "V" && it.parameterTypes.size == 3 && it.parameterTypes[2] == "I" }
            ?: throw PatchException("Unexpected map item interface $itemInterface")
        val bellItemCode = bellItemClass.methods.single { it.key() == bellItem.key }.code()

        // The bell item draws Bump's bell button through a chooser(lit, ..., onClick, modifier, content, color,
        // composer, changed), which picks the plain bell(changed, color, composer, modifier, onClick, lit).
        val chooser = bellItemCode.mapNotNull { it.methodReference }.firstOrNull {
            val types = it.parameters()
            types.size == 9 && types[0] == "Z" && types[3] == FUNCTION0 && types[6] == "J" && types[8] == "I"
        } ?: throw PatchException("No bell button chooser in the bell item")
        val composer = chooser.parameters()[7]
        val buttons = classDefBy(chooser.definingClass)
        val bell = buttons.methods.singleOrNull {
            val types = it.parameterTypes.map { type -> type.toString() }
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && types.size == 6 && types[0] == "I" &&
                types[1] == "J" && types[2] == composer && types[4] == FUNCTION0 && types[5] == "Z"
        } ?: throw PatchException("No plain bell button in ${chooser.definingClass}")
        val chooserCode = buttons.methods.single { it.name == chooser.name && it.parameterTypes.map { t -> t.toString() } == chooser.parameters() }.code()
        // The color the chooser gives the bell when it's handed none: Bump's content color(composer).
        val contentColor = chooserCode.mapNotNull { it.methodReference }
            .firstOrNull { it.returnType == "J" && it.parameters() == listOf(composer) }
            ?: throw PatchException("No content color in the bell button chooser")
        // Bump's mutableStateOf(value), which the bell item uses for its own state.
        val stateOf = bellItemCode.mapNotNull { if (it.opcode == Opcode.INVOKE_STATIC) it.methodReference else null }.firstOrNull { ref ->
            ref.parameters() == listOf(OBJECT) &&
                classDefByOrNull(ref.returnType)?.methods?.let { methods -> methods.any { it.name == "setValue" } && methods.any { it.name == "getValue" } } == true
        } ?: throw PatchException("No mutableStateOf in the bell item")

        // The bell's red badge: AnimatedVisibility(visible = lit, ...) in the bell button. Never on ours.
        mutableClassDefBy(buttons.type).methods.single { it.key() == bell.key() }.apply {
            val code = code()
            val badge = code.indexOfFirst {
                it.opcode == Opcode.INVOKE_STATIC_RANGE && it.methodReference?.parameters()?.let { types ->
                    types.size == 9 && types[0] == "Z" && types[4] == "Ljava/lang/String;" && types[6] == composer
                } == true
            }.takeIf { it >= 0 } ?: throw PatchException("No red badge in the bell button")
            val visible = (code[badge] as RegisterRangeInstruction).startRegister
            addInstructionsWithLabels(
                badge,
                """
                    if-eqz v$visible, :noam_badge
                    invoke-static/range { p1 .. p2 }, ${Constants.GHOST_BUTTON}->mine(J)Z
                    move-result v$visible
                    xor-int/lit8 v$visible, v$visible, 0x1
                """,
                ExternalLabel("noam_badge", getInstruction(badge)),
            )
        }

        // The bell button's icon lambda(lit, color, tint): the bell drawable, tinted.
        val iconLambda = bell.code().mapNotNull { if (it.opcode == Opcode.NEW_INSTANCE) it.typeReference else null }.distinct().singleOrNull { type ->
            classDefByOrNull(type)?.methods?.any { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() }.let { p -> p.size == 3 && p[0] == "Z" && p[2] == "J" } } == true
        } ?: throw PatchException("No icon lambda in the bell button")
        mutableClassDefBy(iconLambda).methods.single { it.name == "invoke" && it.parameterTypes.size == 3 }.apply {
            val code = code()
            fun ownField(instruction: Instruction, opcode: Opcode) = instruction.opcode == opcode &&
                ((instruction as ReferenceInstruction).reference as FieldReference).definingClass == iconLambda
            val drawable = code.indices.firstOrNull { i ->
                val next = code.getOrNull(i + 1)
                code[i].literal != null && code[i].opcode in listOf(Opcode.CONST, Opcode.CONST_HIGH16) &&
                    next?.opcode == Opcode.INVOKE_STATIC && next.methodReference?.parameters()?.let { it.size == 3 && it[0] == "I" && it[1] == "I" && it[2] == composer } == true &&
                    (next as FiveRegisterInstruction).registerC == (code[i] as OneRegisterInstruction).registerA
            } ?: throw PatchException("No bell drawable in $iconLambda")
            val tintRead = (drawable + 1 until code.size).firstOrNull { ownField(code[it], Opcode.IGET_WIDE) }
                ?: throw PatchException("No tint read after the bell drawable in $iconLambda")
            // The tint read names the lambda's own register; nothing in between may write it.
            val self = (code[tintRead] as TwoRegisterInstruction).registerB
            if ((drawable until tintRead).any { (code[it] as? OneRegisterInstruction)?.registerA == self && code[it].opcode.setsRegister() }) {
                throw PatchException("The icon lambda's register changes before the tint")
            }
            val drawableRegister = (code[drawable] as OneRegisterInstruction).registerA
            if (self > 15 || drawableRegister > 15) throw PatchException("High registers in $iconLambda")
            addInstructions(
                drawable + 1,
                """
                    invoke-static { v$self, v$drawableRegister }, ${Constants.GHOST_BUTTON}->icon(${OBJECT}I)I
                    move-result v$drawableRegister
                """,
            )
        }

        // What our button gets on top: a text for TalkBack, its own touches, and the gold as a Compose "draw with
        // content" step. All go right after the button's own shadow, which is the last thing the bell button puts on
        // its modifier before it makes the icon lambda.
        val drawElement = methodsWithString("drawWithContent").map { it.type }.distinct().singleOrNull()
            ?: throw PatchException("No drawWithContent element")
        val drawWithContent = findMethods { _, method, code ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 2 &&
                method.parameterTypes[1].toString() == FUNCTION1 && method.parameterTypes[0].toString() == method.returnType &&
                code.any { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == drawElement }
        }.singleOrNull() ?: throw PatchException("No drawWithContent modifier")
        val modifierType = drawWithContent.key.substringAfterLast(')')
        mutableClassDefBy(buttons.type).methods.single { it.key() == bell.key() }.apply {
            val code = code()
            val lambda = code.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == iconLambda }
            val shadowed = code[lambda - 1]
            if (shadowed.opcode != Opcode.MOVE_RESULT_OBJECT || code[lambda - 2].methodReference?.returnType != modifierType) {
                throw PatchException("The bell button makes its icon lambda elsewhere")
            }
            val modifier = (shadowed as OneRegisterInstruction).registerA
            // The lambda's register is about to be written, so it's free until then.
            val free = (code[lambda] as OneRegisterInstruction).registerA
            if (modifier > 15 || free > 15) throw PatchException("High registers in the bell button")
            addInstructionsWithLabels(
                lambda,
                """
                    invoke-static/range { p1 .. p2 }, ${Constants.GHOST_BUTTON}->mine(J)Z
                    move-result v$free
                    if-eqz v$free, :noam_gold
                    invoke-static { v$modifier }, ${Constants.GHOST_BUTTON}->dress($OBJECT)$OBJECT
                    move-result-object v$modifier
                    check-cast v$modifier, $modifierType
                """,
                ExternalLabel("noam_gold", getInstruction(lambda)),
            )
        }

        // Compose's pointer interop step, which hands touches to a function as MotionEvents: a function, a flag and a
        // helper that's made for it.
        val touchSteps = mutableListOf<ClassDef>()
        classDefForEach { type ->
            val fields = type.instanceFields.map { it.type }
            if (fields.size == 4 && FUNCTION1 in fields && "Z" in fields && type.methods.any { it.key() == "<init>()V" } &&
                fields.any { classDefByOrNull(it)?.methods?.any { method -> method.key() == "<init>(${type.type})V" } == true }) touchSteps += type
        }
        val touchStep = touchSteps.singleOrNull() ?: throw PatchException("Found ${touchSteps.size} touch steps")
        // Modifier.then(modifier).
        val then = classDefBy(modifierType).methods.singleOrNull { it.returnType == modifierType && it.parameterTypes.map { type -> type.toString() } == listOf(modifierType) }
            ?: throw PatchException("No then in $modifierType")
        // Modifier.semantics(function), whose receiver takes (key, value).
        val semanticsElement = methodsWithString("mergeDescendants").map { it.type }.distinct().singleOrNull()
            ?: throw PatchException("No semantics element")
        val semantics = findMethods { _, method, code ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == modifierType &&
                method.parameterTypes.map { it.toString() } == listOf(modifierType, FUNCTION1) &&
                code.any { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == semanticsElement }
        }.singleOrNull() ?: throw PatchException("No semantics modifier")
        val keys = methodsWithString("ContentDescription").singleOrNull { found -> found.key == "<clinit>()V" }
            ?: throw PatchException("No semantics keys")
        val description = classDefBy(keys.type).methods.single { it.key() == keys.key }.code().let { code ->
            code.drop(code.indexOfFirst { it.stringReference == "ContentDescription" }).first { it.opcode == Opcode.SPUT_OBJECT }.fieldReference!!
        }
        val receivers = mutableListOf<ClassDef>()
        classDefForEach { type ->
            if (AccessFlags.INTERFACE.isSet(type.accessFlags) && type.methods.singleOrNull()?.let { method ->
                    method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf(description.type, OBJECT)
                } == true) receivers += type
        }
        val receiver = receivers.singleOrNull() ?: throw PatchException("Found ${receivers.size} semantics receivers")
        mutableClassDefBy(Constants.GHOST_BUTTON).methods.apply {
            single { it.name == "dress" && it.parameterTypes.size == 4 }.addInstructions(
                0,
                """
                    check-cast p0, $modifierType
                    check-cast p1, $FUNCTION1
                    invoke-static { p0, p1 }, ${semantics.type}->${semantics.key}
                    move-result-object p0
                    check-cast p2, $modifierType
                    invoke-interface { p0, p2 }, $modifierType->${then.key()}
                    move-result-object p0
                    check-cast p3, $FUNCTION1
                    invoke-static { p0, p3 }, ${drawWithContent.type}->${drawWithContent.key}
                    move-result-object p0
                    return-object p0
                """,
            )
            single { it.name == "describe" }.addInstructions(
                0,
                """
                    check-cast p0, ${receiver.type}
                    sget-object p1, ${description.definingClass}->${description.name}:${description.type}
                    invoke-interface { p0, p1, p2 }, ${receiver.type}->${receiver.methods.single().key()}
                """,
            )
        }

        // What that step draws with: its scope draws the content, and has a context with the size and the canvas.
        val drawNode = classDefBy(drawElement).methods.flatMap { it.code() }
            .firstNotNullOfOrNull { if (it.opcode == Opcode.NEW_INSTANCE) it.typeReference else null }
            ?: throw PatchException("No drawWithContent node")
        val scope = classDefBy(drawNode).methods.singleOrNull { it.returnType == "V" && it.parameterTypes.size == 1 && it.code().any { i -> i.methodReference?.definingClass == FUNCTION1 } }
            ?.parameterTypes?.first()?.toString() ?: throw PatchException("No draw scope")
        val content = classDefBy(scope).methods.singleOrNull { it.name != "<init>" && it.returnType == "V" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("No drawContent in $scope")
        // Compose's canvas over Android's, which also keeps two rectangles.
        val canvases = mutableListOf<ClassDef>()
        classDefForEach { type ->
            if (type.interfaces.size == 1 && type.instanceFields.map { it.type }.sorted() == listOf(CANVAS, RECT, RECT)) canvases += type
        }
        val canvas = canvases.singleOrNull() ?: throw PatchException("Found ${canvases.size} Compose canvases")
        fun ClassDef.getter(type: String) = methods.singleOrNull { it.returnType == type && it.parameterTypes.isEmpty() }
        val context = classDefBy(scope).methods.singleOrNull {
            it.parameterTypes.isEmpty() && classDefByOrNull(it.returnType)?.getter(canvas.interfaces.single()) != null
        } ?: throw PatchException("No draw context in $scope")
        val contextClass = classDefBy(context.returnType)
        val canvasGetter = contextClass.getter(canvas.interfaces.single())!!
        val sizeGetter = contextClass.getter("J") ?: throw PatchException("No size in ${context.returnType}")
        mutableClassDefBy(Constants.GHOST_BUTTON).methods.apply {
            single { it.name == "canvas" }.addInstructions(
                0,
                """
                    check-cast p0, $scope
                    invoke-virtual { p0 }, $scope->${context.key()}
                    move-result-object p0
                    invoke-virtual { p0 }, ${contextClass.type}->${canvasGetter.key()}
                    move-result-object p0
                    check-cast p0, ${canvas.type}
                    iget-object p0, p0, ${canvas.type}->${canvas.instanceFields.single { it.type == CANVAS }.name}:$CANVAS
                    return-object p0
                """,
            )
            single { it.name == "size" }.addInstructions(
                0,
                """
                    check-cast p0, $scope
                    invoke-virtual { p0 }, $scope->${context.key()}
                    move-result-object p0
                    invoke-virtual { p0 }, ${contextClass.type}->${sizeGetter.key()}
                    move-result-wide v0
                    return-wide v0
                """,
            )
            single { it.name == "drawContent" }.addInstructions(
                0,
                """
                    check-cast p0, $scope
                    invoke-virtual { p0 }, $scope->${content.key()}
                """,
            )
        }

        // The ghost button becomes a map item: the item interface, with its method handing over to draw().
        mutableClassDefBy(Constants.GHOST_BUTTON).apply {
            interfaces.add(itemInterface)
            methods.add(
                ImmutableMethod(
                    type, itemMethod.name,
                    itemMethod.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) },
                    "V", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(4),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            invoke-virtual { p0, p1, p2, p3 }, ${Constants.GHOST_BUTTON}->draw(${OBJECT}${OBJECT}I)V
                            return-void
                        """,
                    )
                },
            )
            val targets = listOf(
                javaName(bell.definingClass), bell.name,
                javaName(contentColor.definingClass), contentColor.name,
                javaName(stateOf.definingClass), stateOf.name,
                javaName(touchStep.type),
            ).joinToString(" ")
            methods.single { it.name == "targets" }.replaceInstruction(0, "const-string v0, \"$targets\"")
        }

        // The column's list: [profile picture, bell, a slot that's empty in this build]. The button takes the slot.
        val columns = findMethods { _, _, code ->
            code.any { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == bellItem.type } &&
                code.any { it.opcode == Opcode.NEW_ARRAY && it.typeReference == "[$itemInterface" }
        }
        val column = columns.singleOrNull() ?: throw PatchException("Found ${columns.size} map item lists")
        mutable(column).apply {
            val code = code()
            fun lastWrite(register: Int, before: Int) = (before - 1 downTo 0).firstOrNull {
                code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == register
            }
            val slot = code.indices.firstOrNull { i ->
                code[i].opcode == Opcode.APUT_OBJECT && lastWrite((code[i] as ThreeRegisterInstruction).registerA, i)
                    ?.let { code[it].opcode in listOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) && code[it].literal == 0 } == true
            } ?: throw PatchException("No empty slot in the map item list")
            val value = (code[slot] as ThreeRegisterInstruction).registerA
            // The empty slot's register must not be read again.
            val nextUse = (slot + 1 until code.size).firstOrNull { value in code[it].registers() }
            if (nextUse != null && !(code[nextUse].opcode.setsRegister() && (code[nextUse] as OneRegisterInstruction).registerA == value &&
                    code[nextUse].registers().count { it == value } == 1)) {
                throw PatchException("The map item list reads its empty slot's register again")
            }
            if (value > 15) throw PatchException("High register in the map item list")
            addInstructions(
                slot,
                """
                    new-instance v$value, ${Constants.GHOST_BUTTON}
                    invoke-direct { v$value }, ${Constants.GHOST_BUTTON}-><init>()V
                """,
            )
        }
    }
}
