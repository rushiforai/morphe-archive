package app.markgyoni.patches.beeper.inboxorder

import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_CLASS = "Lapp/markgyoni/extension/beeper/InboxOrderPatch;"
private const val MENU_ITEM_CLASS = "Lapp/markgyoni/extension/beeper/InboxOrderMenuItem;"

private const val BOOLEAN_TYPE = "Ljava/lang/Boolean;"

/** toString() of the main Inbox space. Must be the same as MAIN_INBOX_SPACE in InboxOrderPatch.java. */
private const val MAIN_INBOX_SPACE = "Inbox"

/** Index of the low priority filter, the first filter that the extension needs, in the first page query. */
private const val FIRST_FILTER_PARAMETER = 8

/** Name of the helper method that the patch adds to each inbox query lambda. */
private const val QUERY_HELPER_NAME = "morphe_isMainInboxQuery"

@Suppress("unused")
val inboxOrderOptionPatch = bytecodePatch(
    name = "Inbox order option",
    description = "Adds an \"Oldest first\" item to the menu of the inbox title. " +
            "When it is on, the main inbox shows the oldest chats first. " +
            "Pinned chats and the other spaces keep their order.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    extendWith("extensions/extension.mpe")

    execute {
        // region Give the extension a Context.

        BooperApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->setContext(Landroid/content/Context;)V",
        )

        // endregion

        // region Let the extension choose the ORDER BY clause of the first page.

        InboxQueryFingerprint.method.apply {
            // The parameters of the DAO method are not named, so check that the ones used here did not move.
            val filterTypes = parameterTypes.map { it.toString() }.drop(FIRST_FILTER_PARAMETER).take(8)
            if (filterTypes != listOf(BOOLEAN_TYPE, BOOLEAN_TYPE, "Z", BOOLEAN_TYPE, "Z", "Z", "Z", BOOLEAN_TYPE)) {
                throw PatchException("Unexpected parameters of the inbox query: $parameterTypes")
            }

            // Patch the end of the method first, so that the index stays correct.
            replaceOrderBy(InboxQueryFingerprint.instructionMatches.first().index) { register ->
                """
                    invoke-static { }, $EXTENSION_CLASS->isFirstPageOfMainInbox()Z
                    move-result v$register
                """
            }

            // The method reuses its parameter registers before it builds the ORDER BY clause,
            // so give the filters to the extension at the start. All 8 are one register wide.
            val last = FIRST_FILTER_PARAMETER + 7
            addInstructions(
                0,
                "invoke-static/range { p$FIRST_FILTER_PARAMETER .. p$last }, $EXTENSION_CLASS->" +
                    "setFirstPageFilters(${filterTypes.joinToString("")})V",
            )
        }

        // endregion

        // region Let the extension choose the ORDER BY clause of the next pages.

        run {
            val lambdaClass = InboxPagingQueryFingerprint.classDef
            val lambdaType = lambdaClass.type

            // The names of the lambda fields are obfuscated. The query is found by its type.
            // The pinned filter is the first nullable Boolean of the constructor.
            val queryClass = InboxSpaceQueryFingerprint.match().originalClassDef
            val queryField = lambdaClass.fields.singleOrNull { it.type == queryClass.type }
                ?: throw PatchException("$lambdaType has no single ${queryClass.type} field")
            val pinnedField = lambdaClass.fieldFromConstructor(BOOLEAN_TYPE)

            // The field names of Inbox4SpaceQuery are obfuscated, so read them from its toString().
            val forMainInboxField = queryClass.fieldFromToString("Inbox4SpaceQuery(filterForMainInbox=", "Z")
            val archivedField = queryClass.fieldFromToString(", filterArchived=", BOOLEAN_TYPE)
            val lowPriorityField = queryClass.fieldFromToString(", filterLowPriority=", BOOLEAN_TYPE)
            val requestsField = queryClass.fieldFromToString(", filterMessageRequests=", BOOLEAN_TYPE)

            // A helper in the lambda class has its own registers.
            // Registers: v0 to v4, and p0 (the lambda) is v5.
            val helperMethod = ImmutableMethod(
                lambdaType,
                QUERY_HELPER_NAME,
                listOf(ImmutableMethodParameter(lambdaType, null, null)),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(6, emptyList(), null, null),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        iget-object v0, p0, ${queryField.toSmali()}
                        if-eqz v0, :morphe_not_main_inbox
                        iget-boolean v1, v0, ${forMainInboxField.toSmali()}
                        iget-object v2, v0, ${archivedField.toSmali()}
                        iget-object v3, v0, ${lowPriorityField.toSmali()}
                        iget-object v4, v0, ${requestsField.toSmali()}
                        iget-object v0, p0, ${pinnedField.toSmali()}
                        invoke-static { v1, v0, v2, v3, v4 }, $EXTENSION_CLASS->isMainInboxQuery(Z$BOOLEAN_TYPE$BOOLEAN_TYPE$BOOLEAN_TYPE$BOOLEAN_TYPE)Z
                        move-result v0
                        return v0
                        :morphe_not_main_inbox
                        const/4 v0, 0x0
                        return v0
                    """,
                )
            }
            lambdaClass.methods.add(helperMethod)

            // p0 is the query lambda. It is never written in this method.
            InboxPagingQueryFingerprint.method.replaceOrderBy(
                InboxPagingQueryFingerprint.instructionMatches.first().index,
            ) { register ->
                """
                    move-object/from16 v$register, p0
                    invoke-static/range { v$register .. v$register }, $lambdaType->$QUERY_HELPER_NAME($lambdaType)Z
                    move-result v$register
                """
            }
        }

        // endregion

        // region Keep the inbox paging sources, so that the extension can load the list again.

        val pagingSourceSuperclass = InboxPagingSourceConstructorFingerprint.classDef.superclass
            ?: throw PatchException("The inbox paging source has no superclass")

        InboxPagingSourceConstructorFingerprint.method.apply {
            // This constructor writes p0 later, so register "this" right after the superclass constructor.
            val superConstructorIndex = instructions.indexOfFirst { instruction ->
                if (instruction.opcode != Opcode.INVOKE_DIRECT) return@indexOfFirst false
                val reference = (instruction as ReferenceInstruction).reference as MethodReference
                reference.name == "<init>" && reference.definingClass == pagingSourceSuperclass
            }
            if (superConstructorIndex < 0) {
                throw PatchException("Could not find the superclass constructor call of the inbox paging source")
            }

            addInstructions(
                superConstructorIndex + 1,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->registerPagingSource(Ljava/lang/Object;)V",
            )
        }

        val invalidateMethod = InboxPagingInvalidationFingerprint.instructionMatches.last()
            .getInstruction<ReferenceInstruction>().reference as MethodReference
        if (invalidateMethod.definingClass != pagingSourceSuperclass) {
            throw PatchException("Unexpected PagingSource.invalidate() method: ${invalidateMethod.toSmali()}")
        }

        // endregion

        // region Read the types and methods of the inbox title menu.

        val menuFooterMethod = InboxMenuFooterFingerprint.method
        val painterResourceMethod = InboxMenuFooterFingerprint.instructionMatches[2]
            .getInstruction<ReferenceInstruction>().reference as MethodReference
        val menuRowCall = InboxMenuFooterFingerprint.instructionMatches.last()
        val menuRowMethod = menuRowCall.getInstruction<ReferenceInstruction>().reference as MethodReference
        val menuRowParameters = menuRowMethod.parameterTypes.map { it.toString() }

        // MenuRow(label, icon, color, modifier, subtitle, trailingIcon, flag, onClick, composer, changed, defaults)
        if (menuRowParameters.size != 11 ||
            menuRowParameters[0] != "Ljava/lang/String;" ||
            menuRowParameters[2] != "J" ||
            menuRowParameters[4] != "Ljava/lang/String;" ||
            menuRowParameters[1] != menuRowParameters[5] ||
            menuRowParameters[6] != "Z" ||
            menuRowParameters[9] != "I" ||
            menuRowParameters[10] != "I"
        ) {
            throw PatchException("Unexpected menu row method: ${menuRowMethod.toSmali()}")
        }
        val painterType = menuRowParameters[1]
        val function0Type = menuRowParameters[7]
        val composerType = menuRowParameters[8]

        // The footer is footer(columnScope, space, dismissMenu: Function0, composer, changed).
        val footerParameters = menuFooterMethod.parameterTypes.map { it.toString() }
        if (footerParameters.getOrNull(2) != function0Type || footerParameters.getOrNull(3) != composerType) {
            throw PatchException("Unexpected menu footer method: ${menuFooterMethod.toSmali()}")
        }

        val function0Class = classDefBy(function0Type)
        if (function0Class.methods.none { it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;" }) {
            throw PatchException("$function0Type has no invoke() method")
        }

        // endregion

        // region Fill the placeholders of the extension.

        mutableClassDefBy(EXTENSION_CLASS).methods.apply {
            first { it.name == "invalidatePagingSource" }.replaceBody(
                """
                    check-cast p0, $pagingSourceSuperclass
                    invoke-virtual { p0 }, ${invalidateMethod.toSmali()}
                    return-void
                """,
            )
            first { it.name == "invokeFunction0" }.replaceBody(
                """
                    check-cast p0, $function0Type
                    invoke-interface { p0 }, $function0Type->invoke()Ljava/lang/Object;
                    move-result-object p0
                    return-object p0
                """,
            )
        }

        // The menu item is the onClick action of the new row.
        mutableClassDefBy(MENU_ITEM_CLASS).interfaces.add(function0Type)

        // endregion

        // region Check that the extension can recognize the main inbox.

        // The extension compares the space with the toString() of the main Inbox space.
        val inboxSpaceClass = InboxSpaceFingerprint.match().originalClassDef
        val inboxSpaceToString = inboxSpaceClass.methods.firstOrNull {
            it.name == "toString" && it.parameterTypes.isEmpty()
        }?.instructionsOrNull?.any {
            it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as StringReference).string == MAIN_INBOX_SPACE
        } ?: false
        if (!inboxSpaceToString) {
            throw PatchException("${inboxSpaceClass.type}.toString() does not return \"$MAIN_INBOX_SPACE\"")
        }
        if (footerParameters[1] !in supertypesOf(inboxSpaceClass.type)) {
            throw PatchException("The menu footer does not get the inbox space: ${menuFooterMethod.toSmali()}")
        }

        // endregion

        // region Add the "Oldest first" row after the "Settings" row.

        val rowCall = menuRowCall.getInstruction<RegisterRangeInstruction>()
        // label, icon, color (2 registers), modifier, subtitle, trailingIcon, flag, onClick, composer, changed, defaults
        if (rowCall.registerCount != 12) {
            throw PatchException("Unexpected register count of the menu row call: ${rowCall.registerCount}")
        }
        // After the "Settings" row, the row registers are free. The composer register is kept.
        val r = rowCall.startRegister
        val composerRegister = r + 9
        if (composerRegister > 15) {
            throw PatchException("The composer register of the menu row call is too high: $composerRegister")
        }
        val insertIndex = menuRowCall.index + 1
        val orderIcon = resourceId(ResourceType.DRAWABLE, "arrow_down_24px")
        val checkIcon = resourceId(ResourceType.DRAWABLE, "done_24px")

        // defaults 0x5c: the app sets color, modifier, subtitle and flag.
        menuFooterMethod.addInstructionsWithLabels(
            insertIndex,
            """
                move-object/from16 v$r, p1
                invoke-static { v$r }, $EXTENSION_CLASS->shouldShowMenuItem(Ljava/lang/Object;)Z
                move-result v$r
                if-eqz v$r, :morphe_skip_inbox_order
                invoke-static { }, $EXTENSION_CLASS->getMenuLabel()Ljava/lang/String;
                move-result-object v$r
                const/16 v${r + 2}, 0x0
                const v${r + 1}, ${orderIcon.toSmaliInt()}
                invoke-static { v${r + 1}, v$composerRegister, v${r + 2} }, ${painterResourceMethod.toSmali()}
                move-result-object v${r + 1}
                const v${r + 6}, ${checkIcon.toSmaliInt()}
                invoke-static { v${r + 6}, v$composerRegister, v${r + 2} }, ${painterResourceMethod.toSmali()}
                move-result-object v${r + 6}
                invoke-static { v${r + 6} }, $EXTENSION_CLASS->getMenuTrailingIcon(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v${r + 6}
                check-cast v${r + 6}, $painterType
                move-object/from16 v${r + 4}, p2
                new-instance v${r + 8}, $MENU_ITEM_CLASS
                invoke-direct { v${r + 8}, v${r + 4} }, $MENU_ITEM_CLASS-><init>(Ljava/lang/Object;)V
                const-wide/16 v${r + 2}, 0x0
                const/16 v${r + 4}, 0x0
                const/16 v${r + 5}, 0x0
                const/16 v${r + 7}, 0x0
                const/16 v${r + 10}, 0x0
                const/16 v${r + 11}, 0x5c
                invoke-static/range { v$r .. v${r + 11} }, ${menuRowMethod.toSmali()}
            """,
            ExternalLabel("morphe_skip_inbox_order", menuFooterMethod.getInstruction(insertIndex)),
        )

        // endregion
    }
}

private fun MethodReference.toSmali() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun FieldReference.toSmali() = "$definingClass->$name:$type"

/**
 * Replaces the ORDER BY constant at [index] with a call to the extension.
 * [isMainInbox] returns the smali that puts a boolean in the given register, and may use only that register.
 */
private fun MutableMethod.replaceOrderBy(index: Int, isMainInbox: (register: Int) -> String) {
    val constant = getInstruction(index)
    val register = (constant as OneRegisterInstruction).registerA
    val originalOrderBy = ((constant as ReferenceInstruction).reference as StringReference).string

    addInstructionsWithLabels(
        index,
        """
            ${isMainInbox(register).trim()}
            invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->orderBy(Z)Ljava/lang/String;
            move-result-object v$register
            if-nez v$register, :morphe_custom_order
            const-string v$register, "${originalOrderBy.toSmaliString()}"
        """,
        ExternalLabel("morphe_custom_order", getInstruction(index + 1)),
    )
    // The added code ends with a copy of the constant, so remove the original one.
    val originalIndex = instructions.indexOfFirst { it === constant }
    removeInstructions(originalIndex, 1)
}

/** Finds the field that the constructor fills with its first parameter of type [parameterType]. */
private fun ClassDef.fieldFromConstructor(parameterType: String): FieldReference {
    val constructor = methods.singleOrNull { it.name == "<init>" }
        ?: throw PatchException("$type does not have one constructor")
    val parameters = constructor.parameterTypes.map { it.toString() }
    val parameterIndex = parameters.indexOf(parameterType)
    if (parameterIndex < 0) throw PatchException("The constructor of $type has no $parameterType")
    val register = constructor.p0Register + 1 +
        parameters.take(parameterIndex).sumOf { (if (it == "J" || it == "D") 2 else 1).toInt() }

    val field = constructor.instructionsOrNull?.firstOrNull {
        it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == register
    }?.let { (it as ReferenceInstruction).reference as FieldReference }
    if (field == null || field.definingClass != type || field.type != parameterType) {
        throw PatchException("Could not find the $parameterType field of $type")
    }
    return field
}

private val INSTANCE_GET_OPCODES = setOf(
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
    Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
)

/**
 * Finds a field from the generated toString() of a data class:
 * `"Name(field1=" + this.a + ", field2=" + this.b + ...`.
 * The field is the only field read between [label] and the next string constant.
 */
private fun ClassDef.fieldFromToString(label: String, expectedType: String): FieldReference {
    val toStringMethod = methods.firstOrNull {
        it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("$type has no toString()")
    val instructions = toStringMethod.instructionsOrNull?.toList()
        ?: throw PatchException("$type.toString() has no code")

    fun Instruction.isString() = opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO

    val labelIndex = instructions.indexOfFirst {
        it.isString() && ((it as ReferenceInstruction).reference as StringReference).string == label
    }
    if (labelIndex < 0) throw PatchException("$type.toString() has no \"$label\"")

    val fieldReads = instructions.drop(labelIndex + 1)
        .takeWhile { !it.isString() }
        .filter { it.opcode in INSTANCE_GET_OPCODES }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .filter { it.definingClass == type }
    val field = fieldReads.singleOrNull()
        ?: throw PatchException("Expected one field after \"$label\" in $type.toString(), found ${fieldReads.size}")
    if (field.type != expectedType) {
        throw PatchException("Unexpected type of the field after \"$label\": ${field.type}")
    }
    return field
}

private fun String.toSmaliString() = buildString {
    for (char in this@toSmaliString) {
        when (char) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            else -> append(char)
        }
    }
}

private fun Long.toSmaliInt(): String {
    if (this !in 0..Int.MAX_VALUE) throw PatchException("Unexpected resource id: $this")
    return "0x" + toString(16)
}

/** The type, its superclasses and all its interfaces, as far as the app contains them. */
private fun BytecodePatchContext.supertypesOf(type: String): Set<String> {
    val result = mutableSetOf<String>()
    val pending = ArrayDeque(listOf(type))
    while (pending.isNotEmpty()) {
        val current = pending.removeFirst()
        if (!result.add(current)) continue
        val classDef = classDefByOrNull(current) ?: continue
        classDef.superclass?.let { pending.add(it) }
        pending.addAll(classDef.interfaces)
    }
    return result
}

private fun MutableMethod.replaceBody(smali: String) {
    removeInstructions(0, instructions.size)
    addInstructions(0, smali)
}
