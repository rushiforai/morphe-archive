/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.featureflags

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.models.replaceBridge
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val GLASS_SWITCH = "android_x_lite_glass_bottom_nav_enabled"

private const val GLASS_SCOPE = "Lcom/x/ui/common/glass/"
private const val GLASS_EXTENSION = "$EXTENSION_PACKAGE/misc/GlassNavigationBar;"
private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val OBJECT = "Ljava/lang/Object;"
private const val SCALE = 0.85f

/** Width in dp given up by the bar so that it ends just before the post button. */
private const val BUTTON_ROOM = 14f

/** The effect kind that X uses for reply boxes. */
private const val REPLY_BOX = 1

/** Width in dp left uncovered at the end of the row for the post button. */
private const val SHIELD_GAP = 80f

private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val GLASS_BUTTON_GONE = "Lapp/morphe/extension/newx/misc/GlassBarButtonGone;"

private object GlassBottomBarFingerprint : Fingerprint(
    definingClass = GLASS_SCOPE,
    filters = listOf(string("GlassBottomBarPress")),
)

private object TapShieldFingerprint : Fingerprint(
    definingClass = GLASS_SCOPE,
    name = "toString",
    filters = listOf(string("GlassBottomBarTapShieldElement")),
)

private object GlassBottomNavFeatureSwitchFingerprint : Fingerprint(
    definingClass = "Lcom/x/",
    filters = listOf(string(GLASS_SWITCH)),
)

/** Turns on the liquid-glass bottom bar that X ships behind a feature switch. */
@Suppress("unused")
val newXGlassNavigationBarPatch =
    patch(
        name = "NewX: Glass navigation bar",
        description = "Adds an option to use X's liquid-glass bottom navigation bar.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXToggle(
            id = "newx.navigation.glass_navigation_bar",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_glass_navigation_bar_title", summary = "piko_newx_glass_navigation_bar_summary"),
            order = 120,
            defaultValue = true,
            rebootApp = true,
        )

        newXToggle(
            id = "newx.navigation.glass_navigation_bar_keep_expanded",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_glass_navigation_bar_keep_expanded_title", summary = "piko_newx_glass_navigation_bar_keep_expanded_summary"),
            order = 130,
            defaultValue = true,
        )

        newXToggle(
            id = "newx.appearance.glass_sheets",
            category = Categories.APPEARANCE,
            strings = settingStrings("piko_newx_glass_sheets_title", summary = "piko_newx_glass_sheets_summary"),
            order = 60,
            defaultValue = true,
            rebootApp = true,
        )

        execute {
            val method =
                requireExactlyOne(
                    "NewX glass bottom navigation switch",
                    GlassBottomNavFeatureSwitchFingerprint.scopedMatchAll(),
                ).method
            val body = method.instructions
            val key = body.indexOfFirst { it.getReference<StringReference>()?.string == GLASS_SWITCH }
            val read =
                (key + 1 until body.size).firstOrNull { body[it].getReference<MethodReference>()?.returnType == "Z" }
                    ?: throw PatchException("NewX glass bottom navigation switch is not read in $method")
            val result = body[read + 1]
            if (result.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("NewX glass bottom navigation switch value is unused in $method")
            }
            val register = (result as OneRegisterInstruction).registerA
            method.insertHook(index = read + 2, relocateBranchTargets = false) {
                invokeStatic(methodReference("$GLASS_EXTENSION->isEnabled(Z)Z"), register)
                moveResult(register, "Z")
            }

            scaleBar()
            scalePostButton()
            keepBarExpanded()
            dockPostButton()
            uncoverPostButton()
            scaleChatButton()
            val effectResult = hideBarBehindReplyBox()
            followButtons(effectResult)
            patchGlassSheets(effectResult)
        }
    }

/** Scales the whole pill about its centre, so its icons, highlight and touch targets stay aligned. */
private fun scaleBar() {
    val scale =
        requireExactlyOne(
            "Compose scale modifier",
            buildList {
                classDefForEach { classDef ->
                    if (classDef.type.startsWith("Landroidx/compose/ui/draw/")) {
                        addAll(
                            classDef.methods.filter {
                                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == MODIFIER &&
                                    it.parameterTypes.map(CharSequence::toString) == listOf(MODIFIER, "F", "F")
                            },
                        )
                    }
                }
            },
        )
    mutableClassDefBy(GLASS_EXTENSION).replaceBridge("scale", OBJECT, OBJECT, additionalRegisters = 2) { bridge ->
        checkCast(bridge.p0Register, MODIFIER)
        constInt(0, SCALE.toRawBits())
        constInt(1, SCALE.toRawBits())
        invokeStatic(methodReference("${scale.definingClass}->${scale.name}(${MODIFIER}FF)$MODIFIER"), bridge.p0Register, 0, 1)
        moveResult(bridge.p0Register, MODIFIER)
        returnObject(bridge.p0Register)
    }

    // Scaling around the left edge leaves room for the post button on the right, and moving that point
    // to the right moves the bar to the middle.
    val layer = composeModifier("Landroidx/compose/ui/graphics/", "FFFFFFJLandroidx/compose/ui/graphics/g1;ZII")
    mutableClassDefBy(GLASS_EXTENSION).replaceBridge("scaleAround", "${OBJECT}J", OBJECT, additionalRegisters = 24) { bridge ->
        // Laid out in argument order, so the call needs no register shuffling around the long.
        move(0, bridge.p0Register, OBJECT)
        checkCast(0, MODIFIER)
        constInt(1, SCALE.toRawBits())
        constInt(2, SCALE.toRawBits())
        (3..6).forEach { constInt(it, 0) }
        // Transform origin: x in the high word, y in the low word.
        move(7, bridge.p0Register + 1, "J")
        constInt(9, 0)
        constInt(10, 0)
        constInt(11, 0)
        // Defaults for everything except the scale and the transform origin.
        constInt(12, 0xFFFFC and 0x400.inv())
        invokeStatic(layer, *IntArray(13) { it })
        moveResult(0, MODIFIER)
        returnObject(0)
    }
    val padding = composeModifier("Landroidx/compose/foundation/layout/", "FFFFI") { method ->
        // The size modifier shares the signature, but its unset dimensions default to NaN instead of 0.
        method.implementation!!.instructions.none {
            (it as? NarrowLiteralInstruction)?.narrowLiteral == Float.NaN.toRawBits()
        } &&
            method.implementation!!.instructions.any {
                it.getReference<MethodReference>()?.parameterTypes?.map(CharSequence::toString) ==
                    listOf("F", "F", "F", "F", MODIFIER)
            }
    }
    mapOf("padEnd" to BUTTON_ROOM, "padShield" to SHIELD_GAP).forEach { (name, end) ->
        mutableClassDefBy(GLASS_EXTENSION).replaceBridge(name, OBJECT, OBJECT, additionalRegisters = 16) { bridge ->
            checkCast(bridge.p0Register, MODIFIER)
            constInt(0, end.toRawBits())
            constInt(1, 0)
            constInt(2, 1 or 2 or 8)
            invokeStatic(padding, bridge.p0Register, 1, 1, 0, 1, 2)
            moveResult(bridge.p0Register, MODIFIER)
            returnObject(bridge.p0Register)
        }
    }

    val bar = requireExactlyOne("NewX glass bottom bar", GlassBottomBarFingerprint.scopedMatchAll()).method
    val body = bar.instructions
    // The pill's modifier starts with its minimum height, read from the glass package.
    val height =
        requireExactlyOne(
            "NewX glass bottom bar height",
            body.indices.filter { index ->
                body[index].opcode == Opcode.SGET &&
                    body[index].getReference<FieldReference>()?.definingClass?.startsWith(GLASS_SCOPE) == true
            },
        )
    val sized =
        (height + 1..height + 8).firstOrNull { body[it].getReference<MethodReference>()?.returnType == MODIFIER }
            ?: throw PatchException("NewX glass bottom bar height is not applied to a modifier")
    val register = (body[sized + 1] as OneRegisterInstruction).registerA
    bar.insertHook(index = sized + 2, relocateBranchTargets = false) {
        invokeStatic(methodReference("$GLASS_EXTENSION->layoutBar($OBJECT)$OBJECT"), register)
        moveResult(register, OBJECT)
        checkCast(register, MODIFIER)
    }
}

/** The static Compose function `Modifier.(parameters) -> Modifier` in a package. */
private fun composeModifier(scope: String, parameters: String, accept: (Method) -> Boolean = { true }): MethodReference {
    val matches = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(scope)) {
            classDef.methods.filterTo(matches) {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == MODIFIER && it.implementation != null &&
                    it.parameterTypes.joinToString("") == MODIFIER + parameters && accept(it)
            }
        }
    }
    val match = requireExactlyOne("Compose modifier in $scope taking $parameters", matches)
    return methodReference("${match.definingClass}->${match.name}($MODIFIER$parameters)$MODIFIER")
}

/**
 * X puts the post button in the bar's row once the bar has collapsed. Only the button's own offset gets
 * to see a collapsed bar: the reply box and list padding read the same fraction and have to stay clear
 * of the expanded one.
 */
private fun dockPostButton() {
    val offsets = mutableListOf<Triple<String, String, Int>>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(GLASS_SCOPE) || classDef.interfaces.none { it.startsWith("Lcom/x/ui/common/") }) {
            return@classDefForEach
        }
        classDef.methods.filter { it.returnType == "Ljava/lang/Integer;" && it.parameterTypes.isEmpty() }.forEach { method ->
            method.implementation?.instructions?.forEachIndexed { index, instruction ->
                val call = instruction.getReference<MethodReference>()
                if (call?.definingClass == classDef.type && call.returnType == "F" && call.parameterTypes.isEmpty()) {
                    offsets += Triple(classDef.type, method.name, index)
                }
            }
        }
    }
    val (type, name, call) = requireExactlyOne("NewX post button offset", offsets)
    val barClass = mutableClassDefBy(type)
    val barState = barClass.interfaces.single { it.startsWith("Lcom/x/ui/common/") }
    barClass.methods.single { it.name == name && it.parameterTypes.isEmpty() }.reportCollapsed(call)

    // The button's slot reads the bar state again when it is placed. The one other reader of both
    // values takes the state itself as its parameter.
    fun Instruction.reads(result: String) =
        getReference<MethodReference>()?.let {
            it.definingClass == barState && it.returnType == result && it.parameterTypes.isEmpty()
        } == true

    val placements = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.filter { method ->
            val body = method.implementation?.instructions
            body != null && method.parameterTypes.none { it.toString() == barState } &&
                body.any { it.reads("F") } && body.any { it.reads("Ljava/lang/Integer;") }
        }.forEach { placements += classDef.type to it }
    }
    val (owner, original) = requireExactlyOne("NewX post button placement", placements)
    val placement = mutableClassDefBy(owner).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
    placement.instructions.indices.filter { placement.instructions[it].reads("F") }.reversed()
        .forEach { placement.reportCollapsed(it) }
}

/** Passes the collapsed fraction returned by the call at [index] through the extension. */
private fun MutableMethod.reportCollapsed(index: Int) {
    val register = (instructions[index + 1] as OneRegisterInstruction).registerA
    insertHook(index = index + 2, relocateBranchTargets = false) {
        invokeStatic(methodReference("$GLASS_EXTENSION->collapsedFraction(F)F"), register)
        moveResult(register, "F")
    }
}

/**
 * A reply box registers with the bar while it is on screen, and X counts those registrations. The bar
 * is hidden for as long as there is one. Returns the type that Compose expects back from an effect.
 */
private fun hideBarBehindReplyBox(): String {
    val glass = mutableListOf<ClassDef>()
    classDefForEach { if (it.type.startsWith(GLASS_SCOPE)) glass += it }

    val visibility =
        requireExactlyOne(
            "NewX glass bottom bar state",
            glass.filter { classDef -> classDef.methods.any { it.name == "setVisible" && it.parameterTypes.joinToString("") == "Z" } },
        )
    // The slot offered to a reply box is only there while the count is positive.
    fun Method.countReads() =
        implementation?.instructions?.toList().orEmpty().let { body ->
            body.indices.filter { index ->
                val field = body[index].getReference<FieldReference>()
                body[index].opcode == Opcode.IGET_OBJECT && field?.definingClass?.startsWith(GLASS_SCOPE) == true &&
                    body.getOrNull(index + 1)?.getReference<MethodReference>()?.let {
                        it.definingClass == field.type && it.returnType == "I"
                    } == true
            }.map { it to body[it].getReference<FieldReference>().toString() }
        }
    val state = glass.single { classDef -> classDef.interfaces.any { it.startsWith("Lcom/x/ui/common/") } && classDef.type != visibility.type &&
        classDef.methods.any { it.returnType == "Lkotlin/jvm/functions/Function2;" && it.parameterTypes.isEmpty() && it.countReads().isNotEmpty() } }
    val count = requireExactlyOne(
        "NewX reply box count",
        state.methods.filter { it.returnType == "Lkotlin/jvm/functions/Function2;" }.flatMap { it.countReads() }.map { it.second }.distinct(),
    )
    val register =
        requireExactlyOne(
            "NewX reply box registration",
            state.methods.filter { method -> method.returnType != "Lkotlin/jvm/functions/Function2;" && method.countReads().any { it.second == count } },
        )
    val barState = state.interfaces.single { it.startsWith("Lcom/x/ui/common/") }

    // The reply box registers from an effect. That effect also runs without a bar to register with,
    // which is the case while the bar is hidden, so follow the effect and not the registration.
    fun Instruction.registers() =
        getReference<MethodReference>()?.let { it.definingClass == barState && it.name == register.name && it.parameterTypes.isEmpty() } == true

    val effects = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lcom/x/ui/common/") || barState in classDef.interfaces) return@classDefForEach
        classDef.methods.filter { method -> method.implementation?.instructions?.any { it.registers() } == true }
            .forEach { effects += classDef.type to it }
    }
    val (effectType, effectMethod) = requireExactlyOne("NewX reply box effect", effects)
    val effect = mutableClassDefBy(effectType).methods.single { MethodUtil.methodSignaturesMatch(it, effectMethod) }
    val effectBody = effect.instructions.toList()
    val created = (effectBody.indexOfFirst { it.registers() } until effectBody.size).first { effectBody[it].opcode == Opcode.NEW_INSTANCE }
    val disposer = effectBody[created].getReference<TypeReference>()!!.type
    val kind = (created until created + 3).firstNotNullOf { (effectBody[it] as? NarrowLiteralInstruction)?.narrowLiteral }
    if (kind != REPLY_BOX) throw PatchException("NewX reply box effect changed its kind to $kind")
    effect.insertHook(index = created, relocateBranchTargets = true) {
        invokeStatic(methodReference("$GLASS_EXTENSION->onReplyBoxShown()V"))
    }
    val disposerClass = mutableClassDefBy(disposer)
    val kindField = requireExactlyOne("NewX reply box disposer kind", disposerClass.fields.filter { it.type == "B" })
    disposerClass.methods.single { it.name == "dispose" }.apply {
        insertHook(index = 0, relocateBranchTargets = false) {
            val work = scratchRegister(RegisterLimit.FOUR_BIT)
            iget(work, p0Register, kindField)
            invokeStatic(methodReference("$GLASS_EXTENSION->onDisposed(I)V"), work)
        }
    }

    // Compose state of our own, so that the bar is composed again when a reply box comes or goes.
    fun stateCall(method: String, name: String) =
        visibility.methods.single { it.name == method }.implementation!!.instructions
            .firstNotNullOf { instruction -> instruction.getReference<MethodReference>()?.takeIf { it.name == name } }
    val getValue = stateCall("isVisible", "getValue")
    val setValue = stateCall("setVisible", "setValue")
    val extension = mutableClassDefBy(GLASS_EXTENSION)
    extension.replaceBridge("readState", OBJECT, OBJECT) { bridge ->
        checkCast(bridge.p0Register, getValue.definingClass)
        invokeInterface(getValue, bridge.p0Register)
        moveResult(bridge.p0Register, OBJECT)
        returnObject(bridge.p0Register)
    }
    extension.replaceBridge("writeState", "$OBJECT$OBJECT", "V") { bridge ->
        checkCast(bridge.p0Register, setValue.definingClass)
        invokeInterface(setValue, bridge.p0Register, bridge.p0Register + 1)
        returnVoid()
    }

    // The composable that owns the bar takes a "hidden" flag, which also gives up the bar's space.
    val (ownerType, owner) =
        requireExactlyOne(
            "NewX glass bottom bar owner",
            glass.flatMap { classDef ->
                classDef.methods.filter { method ->
                    method.implementation?.instructions?.any {
                        it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == visibility.type
                    } == true
                }.map { classDef.type to it }
            },
        )
    val method = mutableClassDefBy(ownerType).methods.single { MethodUtil.methodSignaturesMatch(it, owner) }
    val body = method.instructions.toList()

    val newState =
        requireExactlyOne(
            "Compose state factory",
            body.mapNotNull { instruction ->
                instruction.getReference<MethodReference>()?.takeIf {
                    instruction.opcode == Opcode.INVOKE_STATIC && it.definingClass.startsWith("Landroidx/compose/runtime/") &&
                        it.parameterTypes.joinToString("") == OBJECT && it.returnType.startsWith("Landroidx/compose/runtime/")
                }
            }.distinctBy { it.toString() },
        )
    extension.replaceBridge("newState", OBJECT, OBJECT) { bridge ->
        invokeStatic(newState, bridge.p0Register)
        moveResult(bridge.p0Register, newState.returnType)
        returnObject(bridge.p0Register)
    }

    val hidden = requireExactlyOne(
        "NewX glass bottom bar hidden flag",
        body.indices.filter { index ->
            val register = body[index].takeIf {
                it.getReference<MethodReference>()?.toString() == "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;"
            }?.registersUsed?.single() ?: return@filter false
            register >= method.p0Register &&
                body.drop(index).count { it.opcode == Opcode.IF_NEZ && it.registersUsed == listOf(register) } >= 2
        },
    )
    val flag = body[hidden].registersUsed.single()
    // Compose keeps the parameters for the next recomposition, so the flag must leave as it came in.
    val scopeUpdate =
        body.indices.last { index ->
            body[index].opcode == Opcode.IPUT_OBJECT &&
                body[index].getReference<FieldReference>()?.let {
                    it.definingClass.startsWith("Landroidx/compose/runtime/") && it.type == "Lkotlin/jvm/functions/Function2;"
                } == true
        }
    val scopeType = body[scopeUpdate].getReference<FieldReference>()!!.definingClass
    val end = (0 until scopeUpdate).last { body[it].getReference<MethodReference>()?.returnType == scopeType }
    if (end <= hidden) throw PatchException("NewX glass bottom bar ends its composition before using its hidden flag")
    method.insertHook(index = end, relocateBranchTargets = true) {
        invokeStatic(methodReference("$GLASS_EXTENSION->stockHidden()Z"))
        moveResult(flag, "Z")
    }
    method.insertHook(index = hidden, relocateBranchTargets = true) {
        invokeStatic(methodReference("$GLASS_EXTENSION->isHidden(Z)Z"), flag)
        moveResult(flag, "Z")
    }
    method.insertHook(index = 0, relocateBranchTargets = false) {
        invokeStatic(methodReference("$GLASS_EXTENSION->rememberHidden(Z)V"), flag)
    }
    return requireExactlyOne("Compose effect result", disposerClass.interfaces.toList())
}

/** An expanded bar absorbs taps across the whole row, which would include the docked post button. */
private fun uncoverPostButton() {
    val shield = requireExactlyOne("NewX glass bar tap shield", TapShieldFingerprint.scopedMatchAll()).originalClassDef.type
    fun Method.shieldIndex() =
        implementation?.instructions?.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>()?.type == shield
        } ?: -1

    val users = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(GLASS_SCOPE) && classDef.type != shield) {
            classDef.methods.filter { it.shieldIndex() > 0 }.forEach { users += classDef.type to it }
        }
    }
    val (type, original) = requireExactlyOne("NewX glass bar tap shield layout", users)
    val method = mutableClassDefBy(type).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
    val index = method.shieldIndex()
    val previous = method.instructions[index - 1]
    if (previous.opcode != Opcode.MOVE_RESULT_OBJECT ||
        method.instructions[index - 2].getReference<MethodReference>()?.returnType != MODIFIER
    ) throw PatchException("NewX glass bar tap shield is no longer aligned before it is added")
    val register = (previous as OneRegisterInstruction).registerA
    method.insertHook(index = index, relocateBranchTargets = false) {
        invokeStatic(methodReference("$GLASS_EXTENSION->layoutShield($OBJECT)$OBJECT"), register)
        moveResult(register, OBJECT)
        checkCast(register, MODIFIER)
    }
}

/**
 * Tells the extension when a button comes and goes, so the bar can use the free space. A Compose effect
 * runs when the button is first shown and is disposed of with it.
 */
private fun followButtons(effectResult: String) {
    val effects = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Landroidx/compose/runtime/")) {
            classDef.methods.filterTo(effects) {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                    it.parameterTypes.joinToString("") == "$OBJECT$FUNCTION1$COMPOSER"
            }
        }
    }
    val effect = requireExactlyOne("Compose disposable effect", effects)
    mutableClassDefBy(GLASS_EXTENSION).replaceBridge("runEffect", "$OBJECT$OBJECT$OBJECT", "V") { bridge ->
        val key = bridge.p0Register
        checkCast(key + 1, FUNCTION1)
        checkCast(key + 2, COMPOSER)
        invokeStatic(methodReference("${effect.definingClass}->${effect.name}($OBJECT$FUNCTION1$COMPOSER)V"), key, key + 1, key + 2)
        returnVoid()
    }
    // What an effect returns has to be of Compose's own type, which has a new name in every release.
    mutableClassDefBy(GLASS_BUTTON_GONE).interfaces.add(effectResult)

    listOf(postButton(), chatButton()).forEach { button ->
        val body = button.instructions.toList()
        val check = body.indexOfFirst { instruction ->
            instruction.getReference<MethodReference>()?.let {
                it.definingClass.startsWith("Landroidx/compose/runtime/") && it.returnType == "Z" && it.parameterTypes.joinToString("") == "IZ"
            } == true
        }
        if (check < 0 || body.getOrNull(check + 2)?.opcode != Opcode.IF_EQZ) {
            throw PatchException("NewX button $button no longer checks whether to compose")
        }
        val composer = body[check].registersUsed.first()
        button.insertHook(index = check + 3, relocateBranchTargets = false) {
            invokeStatic(methodReference("$GLASS_EXTENSION->followButton($OBJECT)V"), composer)
        }
    }
}

/** Chat uses a plain floating button with the same 56dp size as the post button. */
private fun chatButton(): MutableMethod {
    val size = 56f.toRawBits()
    fun Method.sizeIndex() =
        implementation?.instructions?.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == size } ?: -1

    val buttons = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lcom/x/ui/common/")) return@classDefForEach
        classDef.methods.filter { method ->
            val parameters = method.parameterTypes.map(CharSequence::toString)
            MODIFIER in parameters && parameters.any { it.startsWith("Lcom/x/icons/") } &&
                parameters.last() == "Lkotlin/jvm/functions/Function0;" && method.sizeIndex() >= 0 &&
                method.implementation!!.instructions.any {
                    it.getReference<MethodReference>()?.returnType?.startsWith("Landroidx/compose/material3/") == true
                }
        }.forEach { buttons += classDef.type to it }
    }
    val (type, original) = requireExactlyOne("NewX floating button", buttons)
    return mutableClassDefBy(type).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
}

private fun scaleChatButton() {
    val method = chatButton()
    val literal = method.instructions.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == 56f.toRawBits() }
    val sized = literal + 1
    if (method.instructions[sized].getReference<MethodReference>()?.returnType != MODIFIER) {
        throw PatchException("NewX floating button size is not applied to a modifier")
    }
    val register = (method.instructions[sized + 1] as OneRegisterInstruction).registerA
    method.insertHook(index = sized + 2, relocateBranchTargets = false) {
        invokeStatic(methodReference("$GLASS_EXTENSION->scalePostButton($OBJECT)$OBJECT"), register)
        moveResult(register, OBJECT)
        checkCast(register, MODIFIER)
    }
}

private fun Instruction.isLayerModifier() =
    getReference<MethodReference>()?.let {
        it.definingClass.startsWith("Landroidx/compose/ui/graphics/") && it.returnType == MODIFIER &&
            it.parameterTypes.map(CharSequence::toString) == listOf(MODIFIER, FUNCTION1)
    } == true

private fun postButton(): MutableMethod {
    // R8 merges the composable into an unrelated class, but its zoom parameter keeps its package.
    val owners = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.filterTo(mutableListOf()) { method ->
            method.parameterTypes.any { it.startsWith("Lcom/x/composer/fab/zoom/") } &&
                method.parameterTypes.any { it.toString() == MODIFIER } &&
                method.implementation?.instructions?.count { it.isLayerModifier() } == 1 &&
                method.implementation!!.instructions.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        it.getReference<TypeReference>()?.type?.startsWith("Lcom/x/composer/fab/ui/") == true
                }
        }.forEach { owners += classDef.type to it }
    }
    val (type, original) = requireExactlyOne("NewX post button", owners)
    return mutableClassDefBy(type).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
}

/** Keeps the post button the size of the collapsed bar beside it; both are 56dp before scaling. */
private fun scalePostButton() {
    val button = postButton()
    val layer = button.instructions.indexOfFirst { it.isLayerModifier() }
    val register = (button.instructions[layer + 1] as OneRegisterInstruction).registerA
    button.insertHook(index = layer + 2, relocateBranchTargets = false) {
        invokeStatic(methodReference("$GLASS_EXTENSION->scalePostButton($OBJECT)$OBJECT"), register)
        moveResult(register, OBJECT)
        checkCast(register, MODIFIER)
    }
}

/** The scroll state has an expanded getter and a method that reads it and then expands the bar. */
private fun keepBarExpanded() {
    val getters = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(GLASS_SCOPE)) return@classDefForEach
        val booleans = classDef.methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() }
        booleans.forEach { caller ->
            val references = caller.implementation?.instructions?.mapNotNull { it.getReference<Reference>()?.toString() }.orEmpty()
            if ("Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;" !in references) return@forEach
            booleans.filter { it != caller && "${classDef.type}->${it.name}()Z" in references }
                .forEach { getters += classDef.type to it.name }
        }
    }
    val (type, name) = requireExactlyOne("NewX glass bottom bar expanded state", getters)
    val getter = mutableClassDefBy(type).methods.single { it.name == name && it.parameterTypes.isEmpty() }
    getter.insertHook(index = 0, relocateBranchTargets = false) {
        val keep = scratchRegister(RegisterLimit.BYTE)
        invokeStatic(methodReference("$GLASS_EXTENSION->keepExpanded()Z"))
        moveResult(keep, "Z")
        ifEqz(keep, Target.Original)
        returnValue(keep)
    }
}
