/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.SHOW_FOLLOWS_YOU
import app.fakh.patches.github.shared.Constants.LINKIFY_LOCATION
import app.fakh.patches.github.shared.Constants.ACCENT_CONTRIBUTIONS
import app.fakh.patches.github.shared.Constants.SHOW_CONTRIBUTIONS
import app.fakh.patches.github.shared.Constants.HIDE_ZERO_COUNTS
import app.fakh.patches.github.shared.Constants.SHOW_FORK_COUNT
import app.fakh.patches.github.shared.Constants.SHOW_JOIN_DATE
import app.fakh.patches.shared.methodsWith
import app.fakh.patches.shared.printingStart
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PROFILE_EXTRAS = "Lapp/fakh/extension/github/ProfileExtras;"

private const val LOCATION_CLICK = "Lapp/fakh/extension/github/FakhLocationClick;"

private const val CONTRIBUTIONS_FACTORY = "Lapp/fakh/extension/github/FakhContributionsFactory;"
private const val CONTRIBUTIONS_CARD_FACTORY = "Lapp/fakh/extension/github/FakhContributionsCardFactory;"

private const val FORKS_FACTORY = "Lapp/fakh/extension/github/FakhForksFactory;"
private const val FORK_COUNT = "Lapp/fakh/extension/github/ForkCount;"

private const val STRING = "Ljava/lang/String;"

private const val OBJECT = "Ljava/lang/Object;"

private const val FOLLOWS_FIELD = "fakhFollowsYou"

/** Finds the profile header composable (`bzo.j`) and its icon+text row helper (`bzo.i`). */
private fun findProfileComposables(headerItem: String): Pair<Method, Method> {
    var header: Method? = null
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val types = method.types
            if (AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                types.size == 15 && types[0] == headerItem && types[13] == "I" && types[14] == "I"
            ) {
                header = method
            }
        }
    }
    val headerMethod = header ?: throw PatchException("Profile header composable not found")
    val composer = headerMethod.types[12]
    val rowMethod = classDefByOrNull(headerMethod.definingClass)?.methods?.singleOrNull { method ->
        val types = method.types
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && types.size == 8 &&
            types[1] == "I" && types[2] == STRING && types[3] == STRING &&
            types[5] == composer && types[6] == "I" && types[7] == "I"
    } ?: throw PatchException("Profile icon row composable not found")
    return headerMethod to rowMethod
}

/** Extracts a boolean field read right after [label] in [cls]'s `toString` method. */
private fun booleanFieldAfter(cls: ClassDef, label: String): FieldReference {
    val toString = cls.methods.single { it.name == "toString" }.instructions
    val at = toString.indexOfFirst { it.string == label }
    if (at < 0) throw PatchException("Field label $label not found in ${cls.type}")
    return toString.drop(at).firstNotNullOfOrNull {
        it.field?.takeIf { f -> it.opcode == Opcode.IGET_BOOLEAN && f.definingClass == cls.type }
    } ?: throw PatchException("Boolean field after $label not found in ${cls.type}")
}

@Suppress("unused")
val showFollowsYouPatch = patch(
    name = "Show if a profile follows you",
    description = "Shows on user profiles when that user follows you.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Profiles")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(SHOW_FOLLOWS_YOU)

        var userClass: ClassDef? = null
        var headerClass: ClassDef? = null
        classDefForEach { classDef ->
            classDef.methods.filter { it.name == "toString" }.forEach { method ->
                val read = method.instructions.mapNotNull { it.string }
                if ("UserOrOrganization(id=" in read) userClass = classDef
                if ("ProfileHeaderItem(avatar=" in read) headerClass = classDef
            }
        }
        val user = userClass ?: throw PatchException("UserOrOrganization model not found")
        val headerItem = headerClass ?: throw PatchException("ProfileHeaderItem model not found")

        // Add `fakhFollowsYou` field and single-arg helpers to avoid register-number limits in `hw`.
        val mutableHeader = mutableClassDefBy(headerItem.type)
        mutableHeader.instanceFields.add(
            ImmutableField(headerItem.type, FOLLOWS_FIELD, "Z", AccessFlags.PUBLIC.value, null, null, null).toMutable(),
        )
        val mutableUser = mutableClassDefBy(user.type)
        mutableUser.staticFields.add(
            ImmutableField(user.type, "fakhLastFollows", "Z", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        mutableUser.methods.add(
            ImmutableMethod(
                user.type,
                "fakhCapture",
                listOf(ImmutableMethodParameter(user.type, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-static { p0 }, $PROFILE_EXTRAS->isFollowingViewer($OBJECT)Z
                        move-result v0
                        sput-boolean v0, ${user.type}->fakhLastFollows:Z
                        return-void
                    """,
                )
            },
        )
        mutableHeader.methods.add(
            ImmutableMethod(
                headerItem.type,
                "fakhApplyFollows",
                listOf(ImmutableMethodParameter(headerItem.type, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        sget-boolean v0, ${user.type}->fakhLastFollows:Z
                        iput-boolean v0, p0, ${headerItem.type}->$FOLLOWS_FIELD:Z
                        return-void
                    """,
                )
            },
        )

        // Hook every ProfileHeaderItem constructor call in methods that read UserOrOrganization.
        val builders = mutableListOf<Pair<String, String>>()
        methodsWith(methodCall(definingClass = headerItem.type, name = "<init>")) { method, _ ->
            method.instructions.any { it.field?.definingClass == user.type }
        }.forEach { (classDef, method) ->
            builders += classDef.type to method.name + method.parameterTypes.joinToString("")
        }
        if (builders.isEmpty()) throw PatchException("ProfileHeaderItem builder not found")
        var hookedBuilders = 0
        builders.forEach { (type, sig) ->
            val method = mutableClassDefBy(type).methods.first { it.name + it.parameterTypes.joinToString("") == sig }
            val body = method.instructions
            val inits = body.indices.filter {
                body[it].method?.let { m -> m.definingClass == headerItem.type && m.name == "<init>" } == true
            }
            inits.asReversed().forEach { initAt ->
                val userReadAt = (0 until initAt).lastOrNull { i ->
                    val ins = body[i]
                    (ins.opcode == Opcode.IGET_OBJECT || ins.opcode == Opcode.IGET_BOOLEAN || ins.opcode == Opcode.IGET) &&
                        ins.field?.definingClass == user.type
                } ?: return@forEach
                val userReg = (body[userReadAt] as TwoRegisterInstruction).registerB
                val builtReg = when (val instr = body[initAt]) {
                    is RegisterRangeInstruction -> instr.startRegister
                    is FiveRegisterInstruction -> instr.registerC
                    else -> return@forEach
                }
                method.addInstructions(
                    initAt + 1,
                    "invoke-static/range { v$builtReg .. v$builtReg }, ${headerItem.type}->fakhApplyFollows(${headerItem.type})V",
                )
                method.addInstructions(
                    userReadAt,
                    "invoke-static/range { v$userReg .. v$userReg }, ${user.type}->fakhCapture(${user.type})V",
                )
                hookedBuilders++
            }
        }
        if (hookedBuilders == 0) throw PatchException("No ProfileHeaderItem constructions hooked")

        val (headerRef, rowRef) = findProfileComposables(headerItem.type)
        val composer = headerRef.types[12]
        val owner = mutableClassDefBy(headerRef.definingClass)
        val headerMethod = owner.methods.first {
            it.name == headerRef.name && it.parameterTypes == headerRef.parameterTypes
        }
        val body = headerMethod.instructions
        val startGroup = body.mapNotNull { it.method }.firstOrNull {
            it.definingClass == composer && it.types == listOf("I") && it.returnType == "V"
        } ?: throw PatchException("Profile header: startGroup not found")
        val endGroup = body.mapNotNull { it.method }.firstOrNull {
            it.definingClass == composer && it.types == listOf("Z") && it.returnType == "V"
        } ?: throw PatchException("Profile header: endGroup not found")

        // Find the followers/following count row call: static void in bzo taking (gpl, m9i, m9i, composer, int).
        val followersAt = body.indices.firstOrNull { i ->
            val m = body[i].method ?: return@firstOrNull false
            m.definingClass == headerRef.definingClass && m.returnType == "V" &&
                m.types.size == 5 && m.types[0] == headerItem.type && m.types[3] == composer && m.types[4] == "I"
        } ?: throw PatchException("Profile followers row call not found")

        owner.methods.add(
            ImmutableMethod(
                owner.type,
                "fakhFollowsYou",
                listOf(
                    ImmutableMethodParameter(headerItem.type, null, null),
                    ImmutableMethodParameter(composer, null, null),
                ),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(10),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        const v0, 0x66616b66
                        invoke-virtual { p1, v0 }, ${startGroup.smali}
                        iget-boolean v0, p0, ${headerItem.type}->$FOLLOWS_FIELD:Z
                        if-eqz v0, :end
                        invoke-static {}, $PROFILE_EXTRAS->followsYouEnabled()Z
                        move-result v0
                        if-eqz v0, :end

                        const/4 v0, 0x0
                        invoke-static {}, $PROFILE_EXTRAS->followsYouIcon()I
                        move-result v1
                        invoke-static {}, $PROFILE_EXTRAS->followsYouText()$STRING
                        move-result-object v2
                        const/4 v3, 0x0
                        const/4 v4, 0x0
                        move-object/from16 v5, p1
                        const/4 v6, 0x0
                        const/16 v7, 0x19
                        invoke-static/range { v0 .. v7 }, ${rowRef.smali}

                        :end
                        const/4 v0, 0x0
                        invoke-virtual { p1, v0 }, ${endGroup.smali}
                        return-void
                    """,
                )
            },
        )

        val followersInstr = body[followersAt]
        val (itemReg, composerReg) = when (followersInstr) {
            is FiveRegisterInstruction -> followersInstr.registerC to followersInstr.registerF
            is RegisterRangeInstruction -> followersInstr.startRegister to (followersInstr.startRegister + 3)
            else -> throw PatchException("Unexpected followers row call format")
        }
        // A plain invoke takes registers up to 15 only.
        if (itemReg > 15 || composerReg > 15) {
            throw PatchException("Followers row registers out of range: $itemReg, $composerReg")
        }
        headerMethod.addInstructions(
            followersAt + 1,
            "invoke-static { v$itemReg, v$composerReg }, ${owner.type}->fakhFollowsYou(${headerItem.type}$composer)V",
        )
    }
}

/**
 * What the profile header lends to a row that can be tapped: the app's own clickable, text style and colors, found in
 * the composable of the header itself.
 */
private class RowParts(
    val rowRef: Method,
    val textStyle: String,
    val composer: String,
    val clickable: MethodReference,
    val function0: String,
    val invoke: Method,
    val styleCopy: MethodReference,
    val consume: MethodReference,
    val colorField: FieldReference,
    val colorLocal: FieldReference,
    val typoField: FieldReference,
    val typoLocal: FieldReference,
    val companion: FieldReference,
)

private fun findRowParts(headerItem: String): RowParts {
    val (headerRef, rowRef) = findProfileComposables(headerItem)
    val modifier = rowRef.types[0]
    val textStyle = rowRef.types[4]
    val composer = rowRef.types[5]

    // Borrow clickable, Modifier.Companion, TextStyle.copy, typography, colors, and Function0 from the header.
    val headerBody = headerRef.instructions
    val clickable = headerBody.mapNotNull { it.method }.firstOrNull {
        it.returnType == modifier && it.types.size == 6 &&
            it.types[0] == modifier && it.types[1] == "Z" && it.types[2] == STRING && it.types[5] == "I"
    } ?: throw PatchException("Compose clickable helper not found in profile header")
    val function0 = clickable.types[4]
    val invoke = classDefByOrNull(function0)?.methods?.singleOrNull {
        it.types.isEmpty() && it.returnType == OBJECT
    } ?: throw PatchException("Function0 invoke method not found in $function0")

    // Grab the X/Twitter link's TextStyle.copy call (right after clickable) to get typography and primary text color.
    val clickAt = headerBody.indexOfFirst { it.method == clickable }
    val afterClick = headerBody.drop(clickAt)
    val copyAt = afterClick.indexOfFirst {
        val m = it.method ?: return@indexOfFirst false
        m.definingClass == textStyle && m.returnType == textStyle && m.types.size >= 12 && m.types[1] == "J"
    }
    if (copyAt < 0) throw PatchException("Link TextStyle.copy not found in profile header")
    val styleCopy = afterClick[copyAt].method!!
    val beforeCopy = afterClick.take(copyAt)
    val consume = beforeCopy.last { it.method?.definingClass == composer && it.method?.types?.size == 1 }.method!!
    val colorField = beforeCopy.last { it.opcode == Opcode.IGET_WIDE && it.field?.type == "J" }.field!!
    val colorLocal = beforeCopy.take(beforeCopy.indexOfLast { it.field == colorField })
        .last { it.opcode == Opcode.SGET_OBJECT }.field!!
    val typoField = beforeCopy.last { it.opcode == Opcode.IGET_OBJECT && it.field?.type == textStyle }.field!!
    val typoLocal = beforeCopy.take(beforeCopy.indexOfLast { it.field == typoField })
        .last { it.opcode == Opcode.SGET_OBJECT }.field!!
    val companion = headerBody.first {
        it.opcode == Opcode.SGET_OBJECT && it.field?.let { f ->
            f.type == f.definingClass && classDefByOrNull(f.type)?.interfaces?.contains(modifier) == true
        } == true
    }.field!!
    return RowParts(
        rowRef, textStyle, composer, clickable, function0, invoke, styleCopy, consume, colorField, colorLocal,
        typoField, typoLocal, companion,
    )
}

/** Makes [type] the click callback of a row: the app's Function0 with [body] as what it does. */
private fun RowParts.makeClick(type: String, body: String) {
    mutableClassDefBy(type).apply {
        interfaces.add(function0)
        methods.add(
            ImmutableMethod(
                type,
                invoke.name,
                emptyList(),
                OBJECT,
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable().apply { addInstructions(0, body) },
        )
    }
}

/**
 * A static method of the icon, the text, its description, the text style (left empty, it only keeps the arguments in
 * one range) and the composer, which draws a profile row. The row opens [click] when [enabled], a call that answers a
 * boolean, says so, and is plain text otherwise.
 */
private fun RowParts.rowMethod(ownerType: String, name: String, click: String, enabled: String) = ImmutableMethod(
    ownerType,
    name,
    listOf(
        ImmutableMethodParameter("I", null, null),
        ImmutableMethodParameter(STRING, null, null),
        ImmutableMethodParameter(STRING, null, null),
        ImmutableMethodParameter(textStyle, null, null),
        ImmutableMethodParameter(composer, null, null),
    ),
    "V",
    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    null,
    null,
    MutableMethodImplementation(24),
).toMutable().apply {
    // p0 = iconId, p1 = text, p2 = contentDesc, p4 = composer
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $enabled
            move-result v0
            if-eqz v0, :plain

            new-instance v4, $click
            move-object/from16 v5, p1
            invoke-direct { v4, v5 }, $click-><init>($STRING)V
            sget-object v0, ${companion.smali}
            const/4 v1, 0x0
            const/4 v2, 0x0
            const/4 v3, 0x0
            const/16 v5, 0xf
            invoke-static/range { v0 .. v5 }, ${clickable.smali}
            move-result-object v17

            sget-object v0, ${typoLocal.smali}
            move-object/from16 v2, p4
            invoke-virtual { v2, v0 }, ${consume.smali}
            move-result-object v0
            check-cast v0, ${typoField.definingClass}
            iget-object v0, v0, ${typoField.smali}

            sget-object v1, ${colorLocal.smali}
            invoke-virtual { v2, v1 }, ${consume.smali}
            move-result-object v1
            check-cast v1, ${colorField.definingClass}
            iget-wide v1, v1, ${colorField.smali}

            const-wide/16 v3, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            const-wide/16 v8, 0x0
            const/4 v10, 0x0
            const-wide/16 v11, 0x0
            const/4 v13, 0x0
            const/4 v14, 0x0
            const v15, 0xfffffe
            invoke-static/range { v0 .. v15 }, ${styleCopy.smali}
            move-result-object v4

            move-object/from16 v0, v17
            move/from16 v1, p0
            move-object/from16 v2, p1
            move-object/from16 v3, p2
            move-object/from16 v5, p4
            const/4 v6, 0x0
            const/4 v7, 0x0
            invoke-static/range { v0 .. v7 }, ${rowRef.smali}
            return-void

            :plain
            const/4 v0, 0x0
            move/from16 v1, p0
            move-object/from16 v2, p1
            move-object/from16 v3, p2
            const/4 v4, 0x0
            move-object/from16 v5, p4
            const/4 v6, 0x0
            const/16 v7, 0x11
            invoke-static/range { v0 .. v7 }, ${rowRef.smali}
            return-void
        """,
    )
}

/** The model of the profile header, found by what it prints. */
private fun findHeaderItem(): String {
    var type: String? = null
    classDefForEach { classDef ->
        if (classDef.methods.any { m -> m.name == "toString" && m.instructions.any { it.string == "ProfileHeaderItem(avatar=" } }) {
            type = classDef.type
        }
    }
    return type ?: throw PatchException("ProfileHeaderItem not found")
}

@Suppress("unused")
val linkifyLocationPatch = patch(
    name = "Linkify user location",
    description = "Makes the location on a user profile open in Maps when tapped.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Profiles")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(LINKIFY_LOCATION)

        val headerItem = findHeaderItem()
        val parts = findRowParts(headerItem)
        parts.makeClick(
            LOCATION_CLICK,
            """
                iget-object v0, p0, $LOCATION_CLICK->location:$STRING
                invoke-static { v0 }, $PROFILE_EXTRAS->openLocation($STRING)V
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // Find the single call to the row helper outside its class that uses default mask 17 (the location row).
        var locationTarget: Triple<String, String, Int>? = null
        val rowCalls = methodsWith(methodCall(parts.rowRef)) { _, classDef -> classDef.type != parts.rowRef.definingClass }
        rowCalls.forEach { (classDef, method) ->
            val body = method.instructions
            body.indices.forEach { i ->
                if (body[i].method != parts.rowRef) return@forEach
                val maskLoaded = body.subList(maxOf(0, i - 6), i).any {
                    (it as? NarrowLiteralInstruction)?.narrowLiteral == 17
                }
                if (maskLoaded) {
                    if (locationTarget != null) throw PatchException("More than one profile location row found")
                    locationTarget = Triple(classDef.type, method.name + method.parameterTypes.joinToString(""), i)
                }
            }
        }
        val (ownerType, sig, callAt) = locationTarget ?: throw PatchException("Profile location row not found")
        val owner = mutableClassDefBy(ownerType)
        val method = owner.methods.first { it.name + it.parameterTypes.joinToString("") == sig }

        owner.methods.add(
            parts.rowMethod(ownerType, "fakhLocation", LOCATION_CLICK, "$PROFILE_EXTRAS->linkifyLocationEnabled()Z"),
        )

        // The range holds the modifier, icon, location, description, text style and composer; the helper takes all but
        // the first, so no register changes.
        val base = (method.instructions[callAt] as RegisterRangeInstruction).startRegister
        method.replaceInstruction(
            callAt,
            "invoke-static/range { v${base + 1} .. v${base + 5} }, " +
                "$ownerType->fakhLocation(I$STRING$STRING${parts.textStyle}${parts.composer})V",
        )
    }
}

// The hooks of the join date and the contribution graph in the profile header, which the two patches share.
internal val profileExtrasHookPatch = patch {
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val headerItem = findHeaderItem()
        val parts = findRowParts(headerItem)
        val (headerRef, rowRef) = findProfileComposables(headerItem)
        val modifier = rowRef.types[0]
        val composer = parts.composer

        // The app's AndroidView, which draws a View in a composable: the factory, the modifier, three more callbacks of
        // the same type as the factory, the composer and the two masks. Only its signature tells it apart.
        var androidView: Method? = null
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val types = method.types
                if (AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && types.size == 8 &&
                    types[1] == modifier && types[5] == composer && types[6] == "I" && types[7] == "I" &&
                    types[0] == types[2] && types[0] == types[3] && types[0] == types[4] && types[0].startsWith("L")
                ) {
                    if (androidView != null) throw PatchException("More than one AndroidView found")
                    androidView = method
                }
            }
        }
        val view = androidView ?: throw PatchException("AndroidView not found")
        val function1 = view.types[0]
        val function1Invoke = classDefByOrNull(function1)?.methods?.singleOrNull {
            it.types == listOf(OBJECT) && it.returnType == OBJECT
        } ?: throw PatchException("Function1 invoke method not found in $function1")
        // One factory per view: the join date under the followers and the graph card at the end of the header.
        listOf(CONTRIBUTIONS_FACTORY to "contributionsView", CONTRIBUTIONS_CARD_FACTORY to "contributionsCardView")
            .forEach { (type, hook) ->
                mutableClassDefBy(type).apply {
                    interfaces.add(function1)
                    methods.add(
                        ImmutableMethod(
                            type,
                            function1Invoke.name,
                            listOf(ImmutableMethodParameter(OBJECT, null, null)),
                            OBJECT,
                            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                            null,
                            null,
                            MutableMethodImplementation(3),
                        ).toMutable().apply {
                            addInstructions(
                                0,
                                """
                                    invoke-static { p1 }, $PROFILE_EXTRAS->$hook($OBJECT)$OBJECT
                                    move-result-object v0
                                    return-object v0
                                """,
                            )
                        },
                    )
                }
            }
        // The fork chip of a pinned repository knows its repository, so its factory keeps the id.
        mutableClassDefBy(FORKS_FACTORY).apply {
            interfaces.add(function1)
            methods.add(
                ImmutableMethod(
                    FORKS_FACTORY,
                    function1Invoke.name,
                    listOf(ImmutableMethodParameter(OBJECT, null, null)),
                    OBJECT,
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    null,
                    null,
                    MutableMethodImplementation(4),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            iget-object v0, p0, $FORKS_FACTORY->id:$STRING
                            invoke-static { p1, v0 }, $FORK_COUNT->view($OBJECT$STRING)$OBJECT
                            move-result-object v0
                            return-object v0
                        """,
                    )
                },
            )
        }

        val composerType = composer
        val owner = mutableClassDefBy(headerRef.definingClass)
        val headerMethod = owner.methods.first {
            it.name == headerRef.name && it.parameterTypes == headerRef.parameterTypes
        }
        val body = headerMethod.instructions
        val startGroup = body.mapNotNull { it.method }.firstOrNull {
            it.definingClass == composerType && it.types == listOf("I") && it.returnType == "V"
        } ?: throw PatchException("Profile header: startGroup not found")
        val endGroup = body.mapNotNull { it.method }.firstOrNull {
            it.definingClass == composerType && it.types == listOf("Z") && it.returnType == "V"
        } ?: throw PatchException("Profile header: endGroup not found")

        // The graph goes under the followers row, as the follows-you row does.
        val followersAt = body.indices.firstOrNull { i ->
            val m = body[i].method ?: return@firstOrNull false
            m.definingClass == headerRef.definingClass && m.returnType == "V" &&
                m.types.size == 5 && m.types[0] == headerItem && m.types[3] == composerType && m.types[4] == "I"
        } ?: throw PatchException("Profile followers row call not found")
        val (itemReg, composerReg) = when (val call = body[followersAt]) {
            is FiveRegisterInstruction -> call.registerC to call.registerF
            is RegisterRangeInstruction -> call.startRegister to (call.startRegister + 3)
            else -> throw PatchException("Unexpected followers row call format")
        }
        // A plain invoke takes registers up to 15 only.
        if (itemReg > 15 || composerReg > 15) {
            throw PatchException("Followers row registers out of range: $itemReg, $composerReg")
        }

        owner.methods.add(
            ImmutableMethod(
                owner.type,
                "fakhContributions",
                listOf(ImmutableMethodParameter(headerItem, null, null), ImmutableMethodParameter(composerType, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(10),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        const v0, 0x66616b67
                        invoke-virtual { p1, v0 }, ${startGroup.smali}
                        move-object/from16 v0, p0
                        invoke-static { v0 }, $PROFILE_EXTRAS->contributionsFor($OBJECT)Z
                        move-result v0
                        if-eqz v0, :end

                        new-instance v0, $CONTRIBUTIONS_FACTORY
                        invoke-direct { v0 }, $CONTRIBUTIONS_FACTORY-><init>()V
                        sget-object v1, ${parts.companion.smali}
                        const/4 v2, 0x0
                        move-object v3, v0
                        move-object v4, v0
                        move-object/from16 v5, p1
                        const/4 v6, 0x0
                        const/4 v7, 0x0
                        invoke-static/range { v0 .. v7 }, ${view.smali}

                        :end
                        const/4 v0, 0x0
                        invoke-virtual { p1, v0 }, ${endGroup.smali}
                        return-void
                    """,
                )
            },
        )
        owner.methods.add(
            ImmutableMethod(
                owner.type,
                "fakhContributionsCard",
                listOf(ImmutableMethodParameter(composerType, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(9),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        const v0, 0x66616b68
                        invoke-virtual { p0, v0 }, ${startGroup.smali}
                        invoke-static { }, $PROFILE_EXTRAS->contributionsActive()Z
                        move-result v0
                        if-eqz v0, :end

                        new-instance v0, $CONTRIBUTIONS_CARD_FACTORY
                        invoke-direct { v0 }, $CONTRIBUTIONS_CARD_FACTORY-><init>()V
                        sget-object v1, ${parts.companion.smali}
                        const/4 v2, 0x0
                        move-object v3, v0
                        move-object v4, v0
                        move-object/from16 v5, p0
                        const/4 v6, 0x0
                        const/4 v7, 0x0
                        invoke-static/range { v0 .. v7 }, ${view.smali}

                        :end
                        const/4 v0, 0x0
                        invoke-virtual { p0, v0 }, ${endGroup.smali}
                        return-void
                    """,
                )
            },
        )

        // The list draws the header inside a Surface: its item composable builds a lambda that calls the header
        // composable and hands it to the Surface. The card is drawn right after that Surface, which makes it an item of
        // the list of its own, between the header and Pinned.
        // The header's own restart lambda is built inside the header class, so only the content lambda is left.
        val built = methodsWith(methodCall(headerRef)) { _, _ -> true }.map { it.first.type }.distinct()
            .associateWith { methodsWith(newInstance(it)) }
        val lambdaTypes = built.filterValues { sites -> sites.none { it.first.type == headerRef.definingClass } }.keys
        val sites = lambdaTypes.flatMap { built.getValue(it) }
        val (siteClass, siteMethod) = sites.singleOrNull()
            ?: throw PatchException("Profile list item composable not found: ${sites.size} candidates")
        val site = mutableClassDefBy(siteClass.type).methods.first {
            it.name == siteMethod.name && it.parameterTypes == siteMethod.parameterTypes
        }
        val siteBody = site.instructions
        val newAt = siteBody.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            instruction.opcode == Opcode.NEW_INSTANCE && reference is TypeReference && reference.type in lambdaTypes
        }
        if (newAt < 0) throw PatchException("Profile header lambda is not built in the list item composable")
        val surfaceAt = (newAt + 1 until siteBody.size).firstOrNull { i ->
            val opcode = siteBody[i].opcode
            val m = siteBody[i].method
            (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) && m != null &&
                m.returnType == "V" && m.types.contains(composerType)
        } ?: throw PatchException("Profile header Surface call not found")
        val surface = siteBody[surfaceAt]
        val surfaceMethod = surface.method!!
        val composerAt = surfaceMethod.types.indexOf(composerType)
        val composerWord = surfaceMethod.types.take(composerAt).sumOf { if (it == "J" || it == "D") 2 else 1 as Int }
        val cardComposerReg = when (surface) {
            is RegisterRangeInstruction -> surface.startRegister + composerWord
            is FiveRegisterInstruction ->
                listOf(surface.registerC, surface.registerD, surface.registerE, surface.registerF, surface.registerG)[composerWord]
            else -> throw PatchException("Unexpected Surface call format")
        }
        if (cardComposerReg > 15) throw PatchException("Surface composer register out of range: $cardComposerReg")
        site.addInstructions(
            surfaceAt + 1,
            "invoke-static { v$cardComposerReg }, ${owner.type}->fakhContributionsCard($composerType)V",
        )

        headerMethod.addInstructions(
            followersAt + 1,
            "invoke-static { v$itemReg, v$composerReg }, ${owner.type}->fakhContributions($headerItem$composerType)V",
        )

        // The card of a pinned repository: the fork chip goes right after the chip of the stars.
        owner.methods.add(
            ImmutableMethod(
                owner.type,
                "fakhForks",
                listOf(ImmutableMethodParameter(composerType, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(9),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        const v0, 0x66616b69
                        invoke-virtual { p0, v0 }, ${startGroup.smali}
                        invoke-static { }, $FORK_COUNT->take()$STRING
                        move-result-object v1
                        if-eqz v1, :end

                        new-instance v0, $FORKS_FACTORY
                        invoke-direct { v0, v1 }, $FORKS_FACTORY-><init>($STRING)V
                        sget-object v1, ${parts.companion.smali}
                        const/4 v2, 0x0
                        move-object v3, v0
                        move-object v4, v0
                        move-object/from16 v5, p0
                        const/4 v6, 0x0
                        const/4 v7, 0x0
                        invoke-static/range { v0 .. v7 }, ${view.smali}

                        :end
                        const/4 v0, 0x0
                        invoke-virtual { p0, v0 }, ${endGroup.smali}
                        return-void
                    """,
                )
            },
        )
        val pinnedModel = printingStart("PinnedRepository(id=").singleOrNull()
            ?: throw PatchException("Pinned repository model not found")
        val pinnedItem = printingStart("RepositoryItem(repository=").singleOrNull { type ->
            classDefByOrNull(type)?.fields?.any { it.type == pinnedModel } == true
        } ?: throw PatchException("Pinned repository item not found")
        val cards = methodsWith(fieldAccess(definingClass = pinnedItem, type = pinnedModel)) { method, _ ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.types.size == 6 && method.types[1] == pinnedItem && method.types[4] == composerType
        }
        val (cardClass, cardMethod) = cards.singleOrNull()
            ?: throw PatchException("Pinned repository card not found: ${cards.size}")
        val card = mutableClassDefBy(cardClass.type).methods.first {
            it.name == cardMethod.name && it.parameterTypes == cardMethod.parameterTypes
        }
        val cardBody = card.instructions
        val repositoryReg = cardBody.firstNotNullOfOrNull { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            if (instruction.opcode == Opcode.IGET_OBJECT && reference?.definingClass == pinnedItem && reference.type == pinnedModel) {
                (instruction as TwoRegisterInstruction).registerA
            } else {
                null
            }
        } ?: throw PatchException("Pinned repository is not read in its card")
        // The chip of the stars: the first call that draws something after the plural of the star label is read.
        val labelAt = cardBody.indexOfFirst { instruction ->
            val m = instruction.method
            instruction.opcode == Opcode.INVOKE_STATIC && m != null && m.returnType == STRING &&
                m.types == listOf("I", "I", "[Ljava/lang/Object;", composerType)
        }
        if (labelAt < 0) throw PatchException("Pinned repository star label not found")
        val chipAt = (labelAt + 1 until cardBody.size).firstOrNull { i ->
            val m = cardBody[i].method
            (cardBody[i].opcode == Opcode.INVOKE_STATIC || cardBody[i].opcode == Opcode.INVOKE_STATIC_RANGE) &&
                m != null && m.returnType == "V" && m.types.contains(composerType)
        } ?: throw PatchException("Pinned repository star chip not found")
        val chip = cardBody[chipAt]
        val chipMethod = chip.method!!
        val chipComposerWord = chipMethod.types.take(chipMethod.types.indexOf(composerType))
            .sumOf { if (it == "J" || it == "D") 2 else 1 as Int }
        val chipComposerReg = when (chip) {
            is RegisterRangeInstruction -> chip.startRegister + chipComposerWord
            is FiveRegisterInstruction ->
                listOf(chip.registerC, chip.registerD, chip.registerE, chip.registerF, chip.registerG)[chipComposerWord]
            else -> throw PatchException("Unexpected star chip call format")
        }
        card.addInstructions(
            chipAt + 1,
            """
                invoke-static/range { v${repositoryReg} .. v${repositoryReg} }, $FORK_COUNT->pending($OBJECT)V
                invoke-static/range { v${chipComposerReg} .. v${chipComposerReg} }, ${owner.type}->fakhForks($composerType)V
            """,
        )

        // A call of the card is left out through a method of its own with the signature of the call: the chip of the stars
        // when the count is 0, and the space before the language when no chip is left before it.
        fun skippable(at: Int, shift: Int, name: String, key: Int, text: Boolean, test: String) {
            val call = cardBody[at]
            val callMethod = call.method!!
            val types = callMethod.parameterTypes.map { it.toString() }
            fun words(count: Int) = types.take(count).sumOf { if (it == "J" || it == "D") 2 else 1 as Int }
            val total = words(types.size)
            val composerAt = words(types.indexOf(composerType))
            val textAt = if (text) words(types.indexOfFirst { it == STRING }) else 0
            owner.methods.add(
                ImmutableMethod(
                    owner.type,
                    name,
                    types.map { ImmutableMethodParameter(it, null, null) },
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(total + 1),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            const v0, 0x${key.toString(16)}
                            invoke-virtual { p${composerAt}, v0 }, ${startGroup.smali}
                            ${test.replace("TEXT", "p$textAt")}
                            move-result v0
                            if-nez v0, :end
                            invoke-static/range { p0 .. p${total - 1} }, ${callMethod.smali}

                            :end
                            const/4 v0, 0x0
                            invoke-virtual { p${composerAt}, v0 }, ${endGroup.smali}
                            return-void
                        """,
                    )
                },
            )
            val registers = when (call) {
                is RegisterRangeInstruction -> (0 until call.registerCount).map { call.startRegister + it }
                is FiveRegisterInstruction ->
                    listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG).take(call.registerCount)
                else -> throw PatchException("Unexpected card call format")
            }
            // A range call keeps its registers in a row; the other form lists them, and they need not be in a row.
            val invoke = if (call is RegisterRangeInstruction) {
                "invoke-static/range { v${registers.first()} .. v${registers.last()} }"
            } else {
                "invoke-static { ${registers.joinToString { "v$it" }} }"
            }
            card.replaceInstruction(at + shift, "${invoke}, ${owner.type}->${name}(${types.joinToString("")})V")
        }
        // The space before the language is the first call after the chips that takes only the composer and a modifier.
        // The list of instructions is the one from before the two calls were added after the chip.
        val spacerAt = (chipAt + 1 until cardBody.size).firstOrNull { i ->
            val m = cardBody[i].method
            (cardBody[i].opcode == Opcode.INVOKE_STATIC || cardBody[i].opcode == Opcode.INVOKE_STATIC_RANGE) &&
                m != null && m.returnType == "V" && m.types.size == 2 && m.types.toSet() == setOf(composerType, modifier)
        } ?: throw PatchException("Pinned repository space before the language not found")
        skippable(chipAt, 0, "fakhStarChip", 0x66616b6a, true, "invoke-static { TEXT }, $FORK_COUNT->hideStars($STRING)Z")
        skippable(spacerAt, 2, "fakhSpace", 0x66616b6b, false, "invoke-static { }, $FORK_COUNT->skipSpace()Z")
    }
}

@Suppress("unused")
val showJoinDatePatch = patch(
    name = "Show join date",
    description = "Shows the date a user joined GitHub under their followers on the profile.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Profiles")
    dependsOn(profileExtrasHookPatch)

    execute {
        register(SHOW_JOIN_DATE)
    }
}

@Suppress("unused")
val showContributionsPatch = patch(
    name = "Show contribution graph",
    description = "Shows the contribution graph of a user on the profile, as the website does.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Profiles")
    dependsOn(profileExtrasHookPatch)

    execute {
        register(SHOW_CONTRIBUTIONS)
    }
}

@Suppress("unused")
val accentContributionsPatch = patch(
    name = "Graph accent color",
    description = "Draws the contribution graph in the accent color of the app instead of green.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Profiles")
    dependsOn(showContributionsPatch)

    execute {
        register(ACCENT_CONTRIBUTIONS)
    }
}

@Suppress("unused")
val showForkCountPatch = patch(
    name = "Show fork count",
    description = "Shows the number of forks next to the stars on the pinned repositories of a profile.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Profiles")
    dependsOn(profileExtrasHookPatch)

    execute {
        register(SHOW_FORK_COUNT)
    }
}

@Suppress("unused")
val hideZeroCountsPatch = patch(
    name = "Hide zero stars and forks",
    description = "Hides the star count and the fork count of a pinned repository when it is 0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Profiles")
    dependsOn(profileExtrasHookPatch)

    execute {
        register(HIDE_ZERO_COUNTS)
    }
}
