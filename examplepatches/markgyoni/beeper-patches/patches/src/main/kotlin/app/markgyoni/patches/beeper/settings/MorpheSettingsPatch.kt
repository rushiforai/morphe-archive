package app.markgyoni.patches.beeper.settings

import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.fillPlaceholder
import app.markgyoni.patches.shared.toSmali
import app.markgyoni.patches.shared.toSmaliInt
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PACKAGE = "Lapp/markgyoni/extension/beeper/settings"
private const val PAGE_CLASS = "$PACKAGE/SettingsPage;"

private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"

/** Matches any object type in [Method.calls]. */
private const val ANY = "L"

@Suppress("unused")
val morpheSettingsPatch = bytecodePatch(
    name = "Morphe settings",
    description = "Add a Morphe page to the Beeper settings to control the patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        // region Find the composables of the app. All names are obfuscated, so find them by their parameters.

        val settingsList = SettingsListFingerprint.method
        val helpRow = SettingsListFingerprint.instructionMatches.last()
        val helpRowMethod = helpRow.getInstruction<ReferenceInstruction>().reference as MethodReference
        val rowTypes = helpRowMethod.parameterTypes.map { it.toString() }
        if (rowTypes.size != 12 || rowTypes[3] != STRING || rowTypes[6] != "Z" || rowTypes[7] != "Z") {
            throw PatchException("Unexpected settings row method: ${helpRowMethod.toSmali()}")
        }
        val composer = rowTypes[9]
        val function0 = rowTypes[8]
        val function3 = rowTypes[5]

        // The same row, but its icon is a Painter, so that it can show a drawable of the app.
        val rowMethod = classDefBy(helpRowMethod.definingClass).methods.singleOrNull { method ->
            val types = method.parameterTypes.map { it.toString() }
            types.size == 13 && types.filterIndexed { index, _ -> index != 2 && index != 12 } ==
                rowTypes.filterIndexed { index, _ -> index != 2 } && types[12] == "I" && types[2] != rowTypes[2] &&
                types[3] == STRING
        } ?: throw PatchException("Could not find the settings row with a painter")
        val painter = rowMethod.parameterTypes[2].toString()
        val painterResource = settingsList.calls("I", composer, "I", returnType = painter).first()

        val labsPage = LabsPageContentFingerprint.method
        val card = labsPage.calls("I", composer, ANY, STRING, STRING).first()
        val header = labsPage.calls(STRING, "Z", "Z", ANY, "J", ANY, ANY, composer, "I", "I").first()

        // Preference(preference, ...) calls BooleanPreference(preference, ...), which calls the switch row:
        // SwitchRow(modifier, color, shape, title, summary, icon, enabled, flag, checked, onChange, composer, ...)
        val booleanPreference = resolve(
            PreferenceFingerprint.method.calls(ANY, ANY, ANY, composer, "I", "I").first(),
        )
        val switchRow = booleanPreference
            .calls(ANY, "J", ANY, ANY, ANY, ANY, "Z", "Z", "Z", ANY, composer, "I", "I").first()
        val function1 = switchRow.parameterTypes[9].toString()
        val function2 = switchRow.parameterTypes[3].toString()

        // rememberComposableLambda(key, function, composer) returns the ComposableLambda class.
        val rememberLambda = booleanPreference.calls("I", ANY, composer, returnType = ANY).first()
        val function = rememberLambda.parameterTypes[1].toString()
        val composableLambda = rememberLambda.returnType

        // The summary of a preference is a lambda class that only draws a text: Text(text, kind).
        val textLambdaIndex = booleanPreference.instructions.indexOfFirst {
            val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" &&
                reference.parameterTypes.map { type -> type.toString() } == listOf(STRING, "I")
        }
        if (textLambdaIndex < 1) throw PatchException("Could not find the text lambda of a preference")
        val textLambda = booleanPreference.getInstruction<ReferenceInstruction>(textLambdaIndex)
            .reference as MethodReference
        val textKind = (booleanPreference.getInstruction(textLambdaIndex - 1) as? NarrowLiteralInstruction)
            ?.narrowLiteral ?: throw PatchException("Could not find the kind of the text lambda")

        val debugPage = DebugPageFingerprint.method
        if (debugPage.parameterTypes.map { it.toString() } != listOf(function0, composer, "I")) {
            throw PatchException("Unexpected debug page method: ${debugPage.toSmali()}")
        }
        // SettingsPage(title, navigateBack, scrollState, actions, color, color, content, composer, changed, defaults)
        val scaffold = debugPage
            .calls(STRING, function0, ANY, ANY, "J", "J", composableLambda, composer, "I", "I").first()
        val mutableStateOf = debugPage.calls(OBJECT, returnType = ANY).first { method ->
            classDefBy(method.returnType).methods.map { it.name }.containsAll(listOf("getValue", "setValue"))
        }
        val state = mutableStateOf.returnType

        val destination = DebugPageDestinationFingerprint.match().originalClassDef
        if (destination.fields.none { it.name == "INSTANCE" && it.type == destination.type }) {
            throw PatchException("${destination.type} is not a Kotlin object")
        }

        // The settings list opens a page with navigate(destination).
        val navigator = SettingsListFingerprint.classDef.fields.singleOrNull { it.type == function1 }
            ?: throw PatchException("The settings list has no single $function1 field")

        // endregion

        // region Fill the placeholders of the extension.

        mutableClassDefBy(PAGE_CLASS).apply {
            fillPlaceholder(
                "getNavigator", 1,
                """
                    move-object/from16 v0, p0
                    check-cast v0, ${navigator.definingClass}
                    iget-object v0, v0, ${navigator.toSmali()}
                    return-object v0
                """,
            )
            fillPlaceholder(
                "navigate", 2,
                """
                    move-object/from16 v0, p0
                    check-cast v0, $function1
                    sget-object v1, ${destination.type}->INSTANCE:${destination.type}
                    invoke-interface { v0, v1 }, $function1->invoke($OBJECT)$OBJECT
                    move-result-object v0
                    return-object v0
                """,
            )
            fillPlaceholder(
                "createContent", 4,
                """
                    new-instance v0, $composableLambda
                    const v1, 0x6d6f7270
                    const/4 v2, 0x0
                    move-object/from16 v3, p0
                    check-cast v3, $function
                    invoke-direct { v0, v1, v2, v3 }, $composableLambda-><init>(IZ$function)V
                    return-object v0
                """,
            )
            fillPlaceholder(
                "createText", 4,
                """
                    new-instance v3, ${textLambda.definingClass}
                    const/16 v1, $textKind
                    invoke-direct { v3, p0, v1 }, ${textLambda.toSmali()}
                    new-instance v0, $composableLambda
                    const v1, 0x6d6f7271
                    const/4 v2, 0x0
                    invoke-direct { v0, v1, v2, v3 }, $composableLambda-><init>(IZ$function)V
                    return-object v0
                """,
            )
            fillPlaceholder(
                "createState", 1,
                """
                    invoke-static { p0 }, ${mutableStateOf.toSmali()}
                    move-result-object v0
                    return-object v0
                """,
            )
            fillPlaceholder(
                "readState", 1,
                """
                    check-cast p0, $state
                    invoke-virtual { p0 }, $state->getValue()$OBJECT
                    move-result-object v0
                    return-object v0
                """,
            )
            fillPlaceholder(
                "writeState", 1,
                """
                    check-cast p0, $state
                    invoke-virtual { p0, p1 }, $state->setValue($OBJECT)V
                    return-void
                """,
            )
            listOf("settingsIcon" to "ic_magic_wand", "linkIcon" to "settings_24px").forEach { (name, icon) ->
                fillPlaceholder(
                    name, 1,
                    """
                        const v0, ${resourceId(ResourceType.DRAWABLE, icon).toSmaliInt()}
                        return v0
                    """,
                )
            }
            // Parameters: icon, title, summary, first, last, onClick, composer.
            // changed 0x200: the painter is not a stable type.
            // defaults 0x263: all except the icon, title, subtitle, first, last and onClick. The app removed
            // two unused parameters, but their bits are still there.
            fillPlaceholder(
                "drawRow", 13,
                """
                    move/from16 v2, p0
                    move-object/from16 v9, p6
                    check-cast v9, $composer
                    const/4 v0, 0x0
                    invoke-static { v2, v9, v0 }, ${painterResource.toSmali()}
                    move-result-object v2
                    const/4 v0, 0x0
                    const/4 v1, 0x0
                    move-object/from16 v3, p1
                    move-object/from16 v4, p2
                    const/4 v5, 0x0
                    move/from16 v6, p3
                    move/from16 v7, p4
                    move-object/from16 v8, p5
                    check-cast v8, $function0
                    const/16 v10, 0x200
                    const/4 v11, 0x0
                    const/16 v12, 0x263
                    invoke-static/range { v0 .. v12 }, ${rowMethod.toSmali()}
                    return-void
                """,
            )
            // Parameters: navigateBack, content, composer.
            // changed and defaults are those of the other pages: only title, navigateBack and content are set.
            fillPlaceholder(
                "drawScaffold", 12,
                """
                    const-string v0, "Morphe"
                    move-object/from16 v1, p0
                    check-cast v1, $function0
                    const/4 v2, 0x0
                    const/4 v3, 0x0
                    const-wide/16 v4, 0x0
                    const-wide/16 v6, 0x0
                    move-object/from16 v8, p1
                    check-cast v8, $composableLambda
                    move-object/from16 v9, p2
                    check-cast v9, $composer
                    const/high16 v10, 0x180000
                    const/16 v11, 0x3c
                    invoke-static/range { v0 .. v11 }, ${scaffold.toSmali()}
                    return-void
                """,
            )
            // Parameters: title, text, composer.
            fillPlaceholder(
                "drawCard", 5,
                """
                    const/4 v0, 0x0
                    move-object/from16 v1, p2
                    check-cast v1, $composer
                    const/4 v2, 0x0
                    move-object/from16 v3, p0
                    move-object/from16 v4, p1
                    invoke-static/range { v0 .. v4 }, ${card.toSmali()}
                    return-void
                """,
            )
            // Parameters: title, composer. defaults 0x7e: all except the title.
            fillPlaceholder(
                "drawHeader", 11,
                """
                    move-object/from16 v0, p0
                    const/4 v1, 0x0
                    const/4 v2, 0x0
                    const/4 v3, 0x0
                    const-wide/16 v4, 0x0
                    const/4 v6, 0x0
                    const/4 v7, 0x0
                    move-object/from16 v8, p1
                    check-cast v8, $composer
                    const/4 v9, 0x0
                    const/16 v10, 0x7e
                    invoke-static/range { v0 .. v10 }, ${header.toSmali()}
                    return-void
                """,
            )
            // Parameters: title, summary, checked, onChange, composer.
            // changed 0x6c00: the title and summary never change. defaults 0xa7: as in the app's own call.
            fillPlaceholder(
                "drawSwitch", 14,
                """
                    const/4 v0, 0x0
                    const-wide/16 v1, 0x0
                    const/4 v3, 0x0
                    move-object/from16 v4, p0
                    check-cast v4, $function2
                    move-object/from16 v5, p1
                    check-cast v5, $function2
                    const/4 v6, 0x0
                    const/4 v7, 0x1
                    const/4 v8, 0x0
                    move/from16 v9, p2
                    move-object/from16 v10, p3
                    check-cast v10, $function1
                    move-object/from16 v11, p4
                    check-cast v11, $composer
                    const/16 v12, 0x6c00
                    const/16 v13, 0xa7
                    invoke-static/range { v0 .. v13 }, ${switchRow.toSmali()}
                    return-void
                """,
            )
        }

        mutableClassDefBy("$PACKAGE/OpenSettingsPage;").interfaces.add(function0)
        mutableClassDefBy("$PACKAGE/SettingsLink;").interfaces.add(function0)
        mutableClassDefBy("$PACKAGE/SettingChangeListener;").interfaces.add(function1)
        mutableClassDefBy("$PACKAGE/SettingsPageContent;").interfaces.add(function3)

        // endregion

        // region Add the "Morphe" row after the "Help" row.

        val rowCall = helpRow.getInstruction<RegisterRangeInstruction>()
        if (rowCall.registerCount != 12) {
            throw PatchException("Unexpected register count of the settings row call: ${rowCall.registerCount}")
        }
        settingsList.addInstructions(
            helpRow.index + 1,
            "invoke-static/range { v${rowCall.startRegister + 9} .. v${rowCall.startRegister + 9} }, " +
                "$PAGE_CLASS->drawSettingsRow($OBJECT)V",
        )

        // "Help" is not the last row any more, so its bottom corners must not be round.
        val lastRegister = rowCall.startRegister + 7
        val lastIndex = settingsList.instructions.take(helpRow.index).indexOfLast {
            it is OneRegisterInstruction && it is NarrowLiteralInstruction && it.registerA == lastRegister
        }
        val lastFlag = settingsList.instructions.elementAtOrNull(lastIndex) as? NarrowLiteralInstruction
        if (lastFlag?.narrowLiteral != 1) throw PatchException("\"Help\" is not the last settings row")
        settingsList.replaceInstruction(lastIndex, "const/16 v$lastRegister, 0x0")

        settingsList.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $PAGE_CLASS->setSettingsScreen($OBJECT)V",
        )

        // endregion

        // Draw the Morphe page instead of the debug page.
        debugPage.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $PAGE_CLASS->drawPage($OBJECT$OBJECT)V
                return-void
            """,
        )
    }
}

/** All static methods with these parameters that this method calls, in order. [ANY] is any object type. */
private fun Method.calls(vararg parameters: String, returnType: String = "V"): List<MethodReference> {
    fun matches(expected: String, type: String) =
        if (expected == ANY) type.startsWith("L") else type == expected

    return implementation!!.instructions.mapNotNull {
        if (it.opcode != Opcode.INVOKE_STATIC && it.opcode != Opcode.INVOKE_STATIC_RANGE) return@mapNotNull null
        ((it as ReferenceInstruction).reference as MethodReference).takeIf { reference ->
            reference.parameterTypes.size == parameters.size && matches(returnType, reference.returnType) &&
                reference.parameterTypes.withIndex().all { (index, type) -> matches(parameters[index], type.toString()) }
        }
    }.ifEmpty {
        throw PatchException("${toSmali()} calls no method (${parameters.joinToString()}) -> $returnType")
    }
}

private fun BytecodePatchContext.resolve(reference: MethodReference): Method =
    classDefBy(reference.definingClass).methods.first {
        it.name == reference.name && it.returnType == reference.returnType &&
            it.parameterTypes.map(CharSequence::toString) == reference.parameterTypes.map(CharSequence::toString)
    }
