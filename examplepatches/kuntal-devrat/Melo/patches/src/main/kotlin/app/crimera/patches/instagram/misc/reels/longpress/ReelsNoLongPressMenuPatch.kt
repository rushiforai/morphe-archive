/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo (#187). See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.reels.longpress

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.bytecode.classesCalling
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.classesTouching
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.localRegisterCount
import app.crimera.patches.instagram.utils.bytecode.readOnly
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val PATCH = "No menu on a long press"
private const val EXT = "$PATCHES_DESCRIPTOR/reels/ReelsNoLongPressMenu;"
private const val SHOULD_SUPPRESS = "$EXT->shouldSuppressMenu(Ljava/lang/Object;)Z"
private const val ON_REEL_TOUCH = "$EXT->onReelTouch(Landroid/view/MotionEvent;)V"
private const val ON_LONG_PRESS_HOOK = "$EXT->onLongPress(Ljava/lang/Object;Landroid/view/MotionEvent;)V"

private const val LONG_PRESS_REDESIGN = "clips_long_press_redesign"
private const val REEL_TOUCH_STRING = "end_scene_dismissal"
private const val SIMPLE_GESTURE_LISTENER = "Landroid/view/GestureDetector\$SimpleOnGestureListener;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"
private const val VIEW_TYPE = "Landroid/view/View;"
private const val ANY = "Ljava/lang/Object;"
private const val LIST = "Ljava/util/List;"
private const val LONG_BOX = "Ljava/lang/Long;"

private class MenuSite(
    val presenter: Method,
    val presenterType: String,
    val configType: String,
    val configField: FieldReference,
    val closeField: FieldReference,
    val closing: Method,
    val closed: Method,
)

private fun refuse(why: String): Nothing = throw PatchException("$PATCH: $why")

@Suppress("unused")
val reelsNoLongPressMenuPatch =
    bytecodePatch(
        name = PATCH,
        description = "Prevents holding a reel from opening Instagram's long-press menu while keeping 2x edge hold and the three-dot menu working.",
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(settingsPatch)

        execute {
            val menu = findMenuSite()
            val (touch, presses) = findReelLongPresses()

            applyMenuHook(menu)
            applyGestureHooks(touch, presses)
            enableSettings("reelNoLongPressMenu")
        }
    }

private fun BytecodePatchContext.findMenuSite(): MenuSite {
    val builders = classesLoadingString(LONG_PRESS_REDESIGN).flatMap { holder ->
        holder.methods.filter { method ->
            method.returnType.startsWith("L") && method.implementation != null &&
                method.readOnly().implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        (it as? ReferenceInstruction)?.reference?.toString() == method.returnType
                } == true &&
                loadsString(method, LONG_PRESS_REDESIGN)
        }
    }
    val builder = builders.singleOrNull()
        ?: refuse("expected one builder loading \"$LONG_PRESS_REDESIGN\", found ${builders.size}")
    val configType = builder.returnType
    val configDef = requirePublicClass(configType)

    val lists = configDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == LIST }
    if (lists.isEmpty()) refuse("$configType has no row/stamp lists")

    val closes = configDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.mapNotNull { field ->
        val iface = classDefByOrNull(field.type)?.takeIf { AccessFlags.INTERFACE.isSet(it.accessFlags) }
            ?: return@mapNotNull null
        val closing = iface.methods.filter {
            AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        val closed = iface.methods.filter {
            val params = it.parameterTypes.map(Any::toString)
            AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "V" &&
                params.size == 2 && params[0].startsWith("L") && params[1] == LONG_BOX
        }
        if (closing.size == 1 && closed.size == 1) Triple(field, closing.single(), closed.single()) else null
    }
    val (closeField, closing, closed) = closes.singleOrNull()
        ?: refuse("expected one close-listener interface field on $configType, found ${closes.size}")
    requirePublicClass(closeField.type)
    requirePublicField(closeField)

    val presenters = lists.flatMap { classesTouching(configType, it.name) }
        .distinctBy { it.type }
        .filter { candidate ->
            candidate.type != configType && candidate.methods.any {
                it.name == "<init>" && it.parameterTypes.map(Any::toString) == listOf(configType)
            }
        }
    val presenterDef = presenters.singleOrNull()
        ?: refuse("expected one presenter built from $configType, found ${presenters.size}")
    requirePublicClass(presenterDef.type)

    val shows = presenterDef.methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
            it.parameterTypes.map(Any::toString) == listOf(CONTEXT_TYPE) && it.implementation != null
    }
    val show = shows.singleOrNull()
        ?: refuse("expected one show(Context)V on ${presenterDef.type}, found ${shows.size}")
    if (show.localRegisterCount() < 1) refuse("${presenterDef.type}->${show.name} has no free local")
    if (0 in show.jumpTargets()) refuse("${presenterDef.type}->${show.name} branches to entry")
    if (show.readOnly().implementation?.instructions?.any {
            it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH
        } == true
    ) {
        refuse("${presenterDef.type}->${show.name} looks Redex-merged (contains switch)")
    }

    val configField = presenterDef.fields.singleOrNull {
        it.type == configType && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: refuse("expected one $configType field on ${presenterDef.type}")
    requirePublicField(configField)

    return MenuSite(show, presenterDef.type, configType, configField, closeField, closing, closed)
}

private fun BytecodePatchContext.findReelLongPresses(): Pair<Method, List<Method>> {
    val touches = classesLoadingString(REEL_TOUCH_STRING).sortedBy { it.type }.flatMap { it.methods }.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
            method.parameterTypes.map(Any::toString) == listOf(VIEW_TYPE, MOTION_EVENT) &&
            loadsString(method, REEL_TOUCH_STRING)
    }
    val touch = touches.singleOrNull()
        ?: refuse("expected one reel touch method loading \"$REEL_TOUCH_STRING\", found ${touches.size}")
    if (0 in touch.jumpTargets()) refuse("${touch.definingClass}->${touch.name} branches to entry")

    val listener = classDefByOrNull(touch.definingClass) ?: refuse("missing ${touch.definingClass}")
    if (listener.superclass != SIMPLE_GESTURE_LISTENER) {
        refuse("${listener.type} extends ${listener.superclass}, expected SimpleOnGestureListener")
    }
    val own = listener.ownLongPress() ?: refuse("${listener.type} has no onLongPress(MotionEvent)")
    if (0 in own.jumpTargets()) refuse("${listener.type}->onLongPress branches to entry")

    val presses = mutableListOf(own)
    val seen = mutableSetOf(listener.type)
    val queue = ArrayDeque(listOf(listener.type))
    while (queue.isNotEmpty()) {
        val parent = queue.removeFirst()
        val children = classesCalling(parent, "<init>")
            .filter { it.superclass == parent && seen.add(it.type) }
            .sortedBy { it.type }
        for (child in children) {
            queue.addLast(child.type)
            val press = child.ownLongPress() ?: continue
            val insns = press.readOnly().implementation?.instructions?.toList().orEmpty()
            if (insns.all { it.opcode == Opcode.RETURN_VOID } || 0 in press.jumpTargets()) continue
            presses += press
        }
    }
    return touch to presses
}

private fun ClassDef.ownLongPress(): Method? = methods.singleOrNull {
    it.name == "onLongPress" && it.returnType == "V" &&
        it.parameterTypes.map(Any::toString) == listOf(MOTION_EVENT) &&
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
}

private fun BytecodePatchContext.requirePublicClass(type: String): ClassDef {
    val cls = classDefByOrNull(type) ?: refuse("missing $type")
    if (!AccessFlags.PUBLIC.isSet(cls.accessFlags)) refuse("$type is not public")
    return cls
}

private fun BytecodePatchContext.requirePublicField(field: FieldReference): FieldReference {
    val owner = requirePublicClass(field.definingClass)
    val decl = owner.fields.singleOrNull { it.name == field.name && it.type == field.type }
        ?: refuse("${field.definingClass} lacks ${field.name}")
    if (!AccessFlags.PUBLIC.isSet(decl.accessFlags)) refuse("${field.definingClass}->${field.name} is not public")
    return field
}

private fun BytecodePatchContext.replaceBridge(
    name: String,
    signature: String,
    locals: Int,
    smali: String,
) {
    val bridges = mutableClassDefBy(EXT)
    val stub = bridges.methods.singleOrNull {
        it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.joinToString("", "(", ")") + it.returnType == signature
    } ?: refuse("missing extension stub $EXT->$name$signature")
    val paramCount = stub.parameters.sumOf { if (it.type == "J" || it.type == "D") 2 else 1 }
    val replacement = MutableMethod(
        ImmutableMethod(
            stub.definingClass,
            stub.name,
            stub.parameters,
            stub.returnType,
            stub.accessFlags,
            stub.annotations,
            stub.hiddenApiRestrictions,
            ImmutableMethodImplementation(locals + paramCount, emptyList(), emptyList(), emptyList()),
        ),
    ).apply { addInstructions(0, smali) }
    bridges.methods.remove(stub)
    bridges.methods.add(replacement)
}

private fun BytecodePatchContext.applyMenuHook(site: MenuSite) {
    val presenterMutable = mutableClassDefBy(site.presenterType).methods.single {
        it.name == site.presenter.name && it.returnType == site.presenter.returnType &&
            it.parameterTypes.map(Any::toString) == site.presenter.parameterTypes.map(Any::toString) &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    presenterMutable.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p0 }, $SHOULD_SUPPRESS
            move-result v0
            if-eqz v0, :allow_sheet
            return-void
        """,
        ExternalLabel("allow_sheet", presenterMutable.getInstruction(0)),
    )

    replaceBridge(
        "sheetConfig",
        "($ANY)$ANY",
        0,
        """
            check-cast p0, ${site.presenterType}
            iget-object p0, p0, ${site.configField}
            return-object p0
        """,
    )
    replaceBridge(
        "sheetClosing",
        "($ANY)V",
        0,
        """
            check-cast p0, ${site.configType}
            iget-object p0, p0, ${site.closeField}
            if-eqz p0, :done
            invoke-interface { p0 }, ${site.closing}
            :done
            return-void
        """,
    )
    replaceBridge(
        "sheetClosed",
        "($ANY$LONG_BOX)V",
        1,
        """
            check-cast p0, ${site.configType}
            iget-object p0, p0, ${site.closeField}
            if-eqz p0, :done
            check-cast p1, $LONG_BOX
            const/4 v0, 0x0
            invoke-interface { p0, v0, p1 }, ${site.closed}
            :done
            return-void
        """,
    )
}

private fun BytecodePatchContext.applyGestureHooks(touch: Method, presses: List<Method>) {
    val touchMutable = mutableClassDefBy(touch.definingClass).methods.single {
        it.name == touch.name && it.returnType == touch.returnType &&
            it.parameterTypes.map(Any::toString) == touch.parameterTypes.map(Any::toString) &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    touchMutable.addInstructions(0, "invoke-static/range { p2 .. p2 }, $ON_REEL_TOUCH")

    for (press in presses) {
        val pressMutable = mutableClassDefBy(press.definingClass).methods.single {
            it.name == "onLongPress" && it.returnType == "V" &&
                it.parameterTypes.map(Any::toString) == listOf(MOTION_EVENT) &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        pressMutable.addInstructions(0, "invoke-static/range { p0 .. p1 }, $ON_LONG_PRESS_HOOK")
    }
}
