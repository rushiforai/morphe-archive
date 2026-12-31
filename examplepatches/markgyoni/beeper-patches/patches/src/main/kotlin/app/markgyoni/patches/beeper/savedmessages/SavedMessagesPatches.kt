package app.markgyoni.patches.beeper.savedmessages

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerClearSavedMessages
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.fillPlaceholder
import app.markgyoni.patches.shared.toSmali
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/markgyoni/extension/beeper/SavedMessages;"
private const val LABEL_CLICK_CLASS = "Lapp/markgyoni/extension/beeper/EditedLabelClick;"

private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"

// These must be the same as in SavedMessages.java.
private const val KEEP_DELETED_KEY = "keep_deleted_messages"
private const val KEEP_DISAPPEARING_KEY = "keep_disappearing_messages"
private const val EDIT_HISTORY_KEY = "edit_history"

private object MessageFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("MessageEntity(id=")),
)

private object MessageTextFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("TextMessageContentEntity{content: ")),
)

private object MessageExpiryFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("MessageExpiryEntity{type: ")),
)

/** Handles message events. It calls applyEdit(message, newContent, order) for an edit. */
private object MessageEventFingerprint : Fingerprint(
    returnType = OBJECT,
    filters = listOf(string(", but don't have to corresponding event, setting up hidden event")),
)

/** Chooses the label of a deleted message: label(message, removedFromBeeper) returns a string resource id. */
private object DeletedLabelFingerprint : Fingerprint(
    isStatic = true,
    returnType = "I",
    filters = listOf(resourceLiteral(ResourceType.STRING, "cv_message_deleted")),
)

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Method.parameters() = parameterTypes.map { it.toString() }

/** The first field of type [type] that toString() reads after it loads [label]. */
private fun ClassDef.fieldAfterLabel(label: String, type: String): FieldReference {
    val toString = methods.single { it.name == "toString" && it.parameterTypes.isEmpty() }
    val instructions = toString.implementation!!.instructions.toList()
    val labelIndex = instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == label
    }
    if (labelIndex < 0) throw PatchException("${this.type}.toString() has no \"$label\"")
    // Another field can come first, because the compiler loads some labels early.
    return instructions.drop(labelIndex).mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { field -> field.definingClass == this.type }
    }.take(2).firstOrNull { it.type == type }
        ?: throw PatchException("Unexpected fields after \"$label\" in ${this.type}.toString()")
}

/** Gives the extension access to the fields of a message. Both patches need it. */
private val messageAccessPatch = bytecodePatch {
    dependsOn(settingsRegistryPatch)

    execute {
        val message = MessageFingerprint.match().originalClassDef
        val text = MessageTextFingerprint.match().originalClassDef
        val expiry = MessageExpiryFingerprint.match().originalClassDef

        // toString() reads the first 4 fields before it adds the labels: id, roomId, originalId and timelineId.
        val firstFields = MessageFingerprint.method.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { field ->
                field.definingClass == message.type
            }
        }.take(4)
        if (firstFields.map { it.type } != listOf("J", STRING, STRING, STRING)) {
            throw PatchException("Unexpected ids of ${message.type}: ${firstFields.map { it.type }}")
        }
        val originalId = firstFields[2]
        val sentByMe = message.fieldAfterLabel(", isSentByMe=", "Z")
        val textField = message.fields.single { it.type == text.type }
        val expiryField = message.fields.single { it.type == expiry.type }
        // The text class has 3 strings: content, formattedContent and format. toString() reads content first.
        val content = MessageTextFingerprint.method.instructions.firstNotNullOf {
            (it as? ReferenceInstruction)?.reference as? FieldReference
        }
        if (content.type != STRING) throw PatchException("Unexpected text field: ${content.toSmali()}")
        val isExpired = expiry.methods.singleOrNull { it.parameters() == listOf("J") && it.returnType == "Z" }
            ?: throw PatchException("${expiry.type} has no isExpired method")

        mutableClassDefBy(EXTENSION_CLASS).apply {
            fillPlaceholder(
                "getId", 1,
                """
                    check-cast p0, ${message.type}
                    iget-object v0, p0, ${originalId.toSmali()}
                    return-object v0
                """,
            )
            fillPlaceholder(
                "getText", 1,
                """
                    check-cast p0, ${message.type}
                    iget-object v0, p0, ${textField.toSmali()}
                    if-eqz v0, :none
                    iget-object v0, v0, ${content.toSmali()}
                    return-object v0
                    :none
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
            fillPlaceholder(
                "isSentByMe", 1,
                """
                    check-cast p0, ${message.type}
                    iget-boolean v0, p0, ${sentByMe.toSmali()}
                    return v0
                """,
            )
            fillPlaceholder(
                "hasExpiry", 1,
                """
                    check-cast p0, ${message.type}
                    iget-object v0, p0, ${expiryField.toSmali()}
                    if-eqz v0, :none
                    const/4 v0, 0x1
                    return v0
                    :none
                    const/4 v0, 0x0
                    return v0
                """,
            )
            fillPlaceholder(
                "isExpired", 1,
                """
                    check-cast p0, ${message.type}
                    iget-object v0, p0, ${expiryField.toSmali()}
                    invoke-virtual { v0, p1, p2 }, ${isExpired.toSmali()}
                    move-result v0
                    return v0
                """,
            )
        }

        registerClearSavedMessages(
            section = SettingsSection.SAVED_MESSAGES,
            title = "Clear saved messages",
            summary = "Saved texts are only on this phone, and are deleted after 90 days",
        )
    }
}

@Suppress("unused")
val keepDeletedMessagesPatch = bytecodePatch(
    name = "Keep deleted messages",
    description = "Keep the text of deleted and disappearing messages. Off by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(messageAccessPatch)

    execute {
        registerSwitch(
            section = SettingsSection.SAVED_MESSAGES,
            key = KEEP_DELETED_KEY,
            title = "Keep deleted messages",
            summary = "Still show the text when someone else deletes a message",
            default = false,
        )
        registerSwitch(
            section = SettingsSection.SAVED_MESSAGES,
            key = KEEP_DISAPPEARING_KEY,
            title = "Keep disappearing messages",
            summary = "Still show the text after a disappearing message expires",
            default = false,
        )

        // clear(redactionId, viewLimited, hidePlaceholder) returns a copy of the message without its content.
        val message = MessageFingerprint.classDef
        val clear = message.methods.singleOrNull {
            it.parameters() == listOf(STRING, "Z", "Z") && it.returnType == message.type &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException("Could not find the method that clears a message")
        clear.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onMessageCleared($OBJECT$STRING)V",
        )

        // Show the saved text below the label of a deleted message.
        val label = DeletedLabelFingerprint.method
        if (label.parameters() != listOf(message.type, "Z")) {
            throw PatchException("Unexpected label method of deleted messages: ${label.toSmali()}")
        }
        var count = 0
        callersOf(label).forEach { caller ->
            caller.instructions.withIndex().filter { (_, it) -> it.methodReference()?.toSmali() == label.toSmali() }
                .map { it.index }.asReversed().forEach { index ->
                    // The next calls are stringResource(composer, id) and its move-result-object.
                    val stringIndex = (index + 1..index + 4).firstOrNull {
                        caller.instructions.elementAtOrNull(it)?.methodReference()?.returnType == STRING
                    } ?: throw PatchException("${caller.toSmali()} does not read the label of a deleted message")
                    val result = caller.getInstruction<OneRegisterInstruction>(stringIndex + 1)
                    caller.addInstructions(
                        stringIndex + 2,
                        """
                            invoke-static/range { v${result.registerA} .. v${result.registerA} }, $EXTENSION_CLASS->getDeletedText($STRING)$STRING
                            move-result-object v${result.registerA}
                        """,
                    )
                    count++
                }
        }
        if (count == 0) throw PatchException("The label of deleted messages is not used")
        label.addInstructions(0, "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->setDeletedMessage($OBJECT)V")
    }
}

@Suppress("unused")
val editHistoryPatch = bytecodePatch(
    name = "Edit history",
    description = "Save the old text of edited messages. Off by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(messageAccessPatch)

    execute {
        registerSwitch(
            section = SettingsSection.SAVED_MESSAGES,
            key = EDIT_HISTORY_KEY,
            title = "Edit history",
            summary = "Save the old text when a message is edited. Tap \"Edited\" next to a message to see it.",
            default = false,
        )

        val message = MessageFingerprint.classDef.type

        // The first such call after the text of the fingerprint is applyEdit(message, newContent, order).
        // A later call with the same parameters changes the timer of a disappearing message.
        val applyEdit = MessageEventFingerprint.method.instructions
            .drop(MessageEventFingerprint.instructionMatches.last().index)
            .mapNotNull { it.methodReference() }
            .firstOrNull {
                val types = it.parameterTypes.map { type -> type.toString() }
                it.returnType == message && types.size == 3 && types[0] == message &&
                    types[1].startsWith("L") && types[1] != STRING && types[2] == "J"
            }
            ?: throw PatchException("Could not find the method that applies an edit")
        mutableClassDefBy(applyEdit.definingClass).methods.single { it.toSmali() == applyEdit.toSmali() }
            .addInstructions(0, "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onMessageEdited($OBJECT)V")

        // Two lambdas draw the "Edited" label: one below a text and one on top of an image.
        val labels = Fingerprint(
            name = "invoke",
            filters = listOf(resourceLiteral(ResourceType.STRING, "mss_edited")),
        ).matchAll()
        if (labels.size != 2) throw PatchException("Expected 2 \"Edited\" labels, found ${labels.size}")

        var modifier = ""
        val messageFields = labels.map { label ->
            val method = label.method
            // The next call that makes a modifier from a modifier is the size of the label.
            val index = (label.instructionMatches.last().index..method.instructions.lastIndex).first {
                val reference = method.instructions[it].methodReference()
                reference != null && reference.parameterTypes.size == 1 &&
                    reference.returnType == reference.parameterTypes.single().toString() &&
                    reference.definingClass.startsWith("Landroidx/compose/foundation/layout/")
            }
            modifier = method.instructions[index].methodReference()!!.returnType
            val register = method.getInstruction<OneRegisterInstruction>(index + 1).registerA
            method.addInstructions(
                index + 2,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->getEditedModifier($OBJECT)$OBJECT
                    move-result-object v$register
                    check-cast v$register, $modifier
                """,
            )
            method.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->setEditedLabel($OBJECT)V",
            )
            label.classDef.fields.single { it.type == message }
        }

        // Modifier.clickable(modifier, enabled, label, role, onClick, defaults)
        val clickables = mutableListOf<Method>()
        classDefForEach { classDef ->
            clickables += classDef.methods.filter {
                val types = it.parameters()
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == modifier && types.size == 6 &&
                    types[0] == modifier && types[1] == "Z" && types[2] == STRING && types[3].startsWith("L") &&
                    types[4].startsWith("L") && types[5] == "I"
            }
        }
        val clickable = clickables.singleOrNull()
            ?: throw PatchException("Expected one clickable method, found ${clickables.map { it.toSmali() }}")
        val function0 = clickable.parameters()[4]

        mutableClassDefBy(EXTENSION_CLASS).apply {
            fillPlaceholder(
                "getLabelMessage", 1,
                messageFields.withIndex().joinToString("\n") { (index, field) ->
                    """
                        instance-of v0, p0, ${field.definingClass}
                        if-eqz v0, :next_$index
                        check-cast p0, ${field.definingClass}
                        iget-object v0, p0, ${field.toSmali()}
                        return-object v0
                        :next_$index
                    """
                } + "\nconst/4 v0, 0x0\nreturn-object v0",
            )
            // defaults 0x6: no label and no role.
            fillPlaceholder(
                "addClick", 6,
                """
                    move-object v0, p0
                    check-cast v0, $modifier
                    const/4 v1, 0x1
                    const/4 v2, 0x0
                    const/4 v3, 0x0
                    move-object v4, p1
                    check-cast v4, $function0
                    const/4 v5, 0x6
                    invoke-static/range { v0 .. v5 }, ${clickable.toSmali()}
                    move-result-object v0
                    return-object v0
                """,
            )
        }
        mutableClassDefBy(LABEL_CLICK_CLASS).interfaces.add(function0)
    }
}

/** All methods that call [target]. */
private fun BytecodePatchContext.callersOf(target: Method): List<MutableMethod> {
    val callers = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val calls = method.implementation?.instructions?.any {
                it.opcode == Opcode.INVOKE_STATIC && it.methodReference()?.toSmali() == target.toSmali()
            }
            if (calls == true) callers += classDef.type to method.toSmali()
        }
    }
    return callers.map { (type, method) -> mutableClassDefBy(type).methods.single { it.toSmali() == method } }
}
