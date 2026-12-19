package app.nexyr.patches.gboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

internal const val FREE_CURSOR_KEYBOARD = "Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;"
internal const val FREE_CURSOR_HANDLER =
    "Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;"
internal const val TRIGGER_HANDLER =
    "Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;"
internal const val SOFT_KEYBOARD_VIEW = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
internal const val TUNING = "Lapp/nexyr/extension/gboard/TrackpadTuning;"
private const val HOLD_TRACKPAD = "Lapp/nexyr/extension/gboard/HoldTrackpad;"
private const val POINT_F = "Landroid/graphics/PointF;"
private const val SETTINGS_ACTIVITY = "app.nexyr.extension.gboard.SettingsActivity"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** The error of Gboard's flag default setter, which refuses a second, different default. */
private const val DEFAULT_REFUSED = "Resetting default value is disallowed ["

internal fun Method.literals() = implementation?.instructions
    ?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }.orEmpty()

internal fun Method.strings() = implementation?.instructions
    ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()

internal fun <T> List<T>.only(what: String): T =
    singleOrNull() ?: throw PatchException("$what: found $size matches instead of 1")

/** Replaces a no-argument int method of the extension with a constant. */
internal fun BytecodePatchContext.setConstant(type: String, method: String, value: Int) {
    mutableClassDefBy(type).methods.single { it.name == method }.addInstructions(0, "const/16 v0, $value\nreturn v0")
}

/** Adds the extension classes once, for every patch here that needs them. */
internal val gboardExtensionPatch = bytecodePatch {
    extendWith("extensions/gboard.mpe")
}

/** The patches' page, opened from an entry in Gboard's settings, after those of other patches. */
internal val settingsPatch = resourcePatch {
    dependsOn(gboardExtensionPatch)

    finalize {
        val pkg = document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            val activities = doc.getElementsByTagName("activity")
            val declared = (0 until activities.length).any {
                (activities.item(it) as Element).let { a ->
                    a.getAttributeNS(ANDROID_NS, "name").ifEmpty { a.getAttribute("android:name") } == SETTINGS_ACTIVITY
                }
            }
            if (!declared) {
                val activity = doc.createElement("activity")
                activity.setAttributeNS(ANDROID_NS, "android:name", SETTINGS_ACTIVITY)
                activity.setAttributeNS(ANDROID_NS, "android:exported", "false")
                activity.setAttributeNS(ANDROID_NS, "android:label", "nexyr patches")
                activity.setAttributeNS(ANDROID_NS, "android:theme", "@android:style/Theme.DeviceDefault.DayNight")
                activity.setAttributeNS(ANDROID_NS, "android:configChanges", "orientation|screenSize|uiMode")
                app.appendChild(activity)
            }
            doc.documentElement.getAttribute("package")
        }

        var added = 0
        for (path in listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")) {
            // Opening it decodes it when resources are decoded on request.
            val opened = try { document(path) } catch (e: Exception) { null } ?: continue
            opened.use { doc ->
                val root = doc.documentElement
                val children = (0 until root.childNodes.length).map { root.childNodes.item(it) }.filterIsInstance<Element>()
                fun Element.key() = getAttributeNS(ANDROID_NS, "key").ifEmpty { getAttribute("android:key") }
                if (children.any { it.key() == "nexyr_settings" }) return@use
                val header = "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
                val pref = doc.createElement(header)
                pref.setAttributeNS(ANDROID_NS, "android:key", "nexyr_settings")
                pref.setAttributeNS(ANDROID_NS, "android:title", "nexyr patches")
                pref.setAttributeNS(ANDROID_NS, "android:summary", "Trackpad, Shift selection & Shift + delete")
                pref.setAttributeNS(ANDROID_NS, "android:persistent", "false")
                // The icon of an existing entry, so it matches the list.
                val headers = root.getElementsByTagName(header)
                for (i in 0 until headers.length) {
                    val icon = (headers.item(i) as Element).let {
                        it.getAttributeNS(ANDROID_NS, "icon").ifEmpty { it.getAttribute("android:icon") }
                    }
                    if (icon.isNotEmpty()) {
                        pref.setAttributeNS(ANDROID_NS, "android:icon", icon)
                        break
                    }
                }
                val intent = doc.createElement("intent")
                intent.setAttributeNS(ANDROID_NS, "android:action", "android.intent.action.MAIN")
                intent.setAttributeNS(ANDROID_NS, "android:targetPackage", pkg)
                intent.setAttributeNS(ANDROID_NS, "android:targetClass", SETTINGS_ACTIVITY)
                pref.appendChild(intent)
                // At the top, after the entries other patches put there (Noam's put theirs first too).
                val next = children.firstOrNull { !it.key().startsWith("nogoogle_") }
                if (next != null) root.insertBefore(pref, next) else root.appendChild(pref)
                added++
            }
        }
        if (added == 0) println("nexyr patches: Gboard's settings list not found, no settings entry")
    }
}

/**
 * The trackpad, without other patches: turns it on (and its lock mode), tunes its flags, opens it
 * from a swipe by distance, keeps the movement left over between cursor steps, holds ?123 as a
 * trackpad key, and keeps the cursor on the first and last lines.
 */
internal val trackpadCorePatch = bytecodePatch {
    dependsOn(gboardExtensionPatch, settingsPatch)

    execute {
        // Turns the trackpad on and tunes it. A flag can be defined at several places (from code, from
        // a resource), and Gboard refuses different defaults: every definition sets its default through
        // the flag's own setter (the one that refuses), which gets the new defaults.
        val flagClass = classDefBy { cd ->
            cd.methods.any { m -> m.strings().any { it.contains(DEFAULT_REFUSED) } }
        }
        val flag = mutableClassDefBy(flagClass)
        val setDefault = flag.methods.filter {
            it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "Z") &&
                it.strings().any { str -> str.contains(DEFAULT_REFUSED) }
        }.only("Gboard flags: default setter")
        val nameField = setDefault.implementation!!.instructions.firstNotNullOfOrNull {
            if (it.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            ((it as ReferenceInstruction).reference as FieldReference).takeIf { f ->
                f.definingClass == flag.type && f.type == "Ljava/lang/String;"
            }
        } ?: throw PatchException("Gboard flags: flag name not found")
        setDefault.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${flag.type}->${nameField.name}:Ljava/lang/String;
                move-object/from16 v1, p1
                invoke-static {v0, v1}, $TUNING->flagDefault(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v1
                move-object/from16 p1, v1
            """,
        )

        keepLeftoverMovement()

        // The trackpad opening and closing.
        val keyboard = mutableClassDefBy(FREE_CURSOR_KEYBOARD)
        keyboard.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/view/inputmethod/EditorInfo;", "Ljava/lang/Object;")
        }.only("FreeCursorKeyboard activation").addInstructions(0, "invoke-static {}, $TUNING->onTrackpadOpened()V")
        keyboard.methods.filter { it.parameterTypes.isEmpty() && it.returnType == "V" && "FREE_CURSOR_SWIPE_DEL" in it.strings() }
            .only("FreeCursorKeyboard deactivation").addInstructions(0, "invoke-static {}, $TUNING->onTrackpadClosed()V")

        // ?123 held as a trackpad key.
        mutableClassDefBy(SOFT_KEYBOARD_VIEW).methods.filter {
            it.name == "dispatchTouchEvent" && it.implementation != null &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
        }.only("SoftKeyboardView touch dispatch").apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. p1}, $HOLD_TRACKPAD->onKeyboardTouch(Landroid/view/View;Landroid/view/MotionEvent;)Landroid/view/MotionEvent;
                    move-result-object p1
                    if-nez p1, :dispatch
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("dispatch", getInstruction(0)),
            )
        }

        // Cursor steps: up on the first line and down on the last are held back.
        mutableClassDefBy(FREE_CURSOR_HANDLER).methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("I", "Ljava/lang/Long;", "I", "Ljava/lang/Double;")
        }.only("Trackpad cursor steps").apply {
            addInstructionsWithLabels(
                0,
                """
                    move/from16 v0, p1
                    move/from16 v1, p3
                    invoke-static {v0, v1}, $TUNING->cursorSteps(II)I
                    move-result v1
                    move/from16 p3, v1
                    if-nez v1, :steps
                    return-void
                """,
                ExternalLabel("steps", getInstruction(0)),
            )
        }

        hookSwipeTrigger()
    }
}

/**
 * The trackpad's move state: after moving the cursor by steps along an axis, Gboard starts the
 * next move from 0, dropping the finger's movement left over: the leftover is kept instead.
 */
private fun BytecodePatchContext.keepLeftoverMovement() {
    try {
        val moveState = classDefBy { cd ->
            cd.methods.any { m ->
                m.name == "<init>" && m.parameterTypes.map(CharSequence::toString) == listOf(
                    FREE_CURSOR_HANDLER, "Landroid/view/MotionEvent;", "F", "F", "Z", "Z", "Z", "Z",
                )
            }
        }
        val move = mutableClassDefBy(moveState).methods.single {
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;") &&
                it.returnType.startsWith("L") && it.implementation != null
        }
        val moveInstructions = move.implementation!!.instructions.toList()
        fun Instruction.isMove() = opcode == Opcode.MOVE || opcode == Opcode.MOVE_FROM16 || opcode == Opcode.MOVE_16
        // if-eqz stepsX; move cumX, zero; if-eqz stepsY; move cumY', zero; goto; move cumY', cumY
        val at = moveInstructions.indices.firstOrNull { i ->
            i + 5 < moveInstructions.size &&
                moveInstructions[i].opcode == Opcode.IF_EQZ && moveInstructions[i + 1].isMove() &&
                moveInstructions[i + 2].opcode == Opcode.IF_EQZ && moveInstructions[i + 3].isMove() &&
                moveInstructions[i + 4].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) &&
                moveInstructions[i + 5].isMove() &&
                (moveInstructions[i + 1] as TwoRegisterInstruction).registerB ==
                (moveInstructions[i + 3] as TwoRegisterInstruction).registerB &&
                (moveInstructions[i + 3] as TwoRegisterInstruction).registerA ==
                (moveInstructions[i + 5] as TwoRegisterInstruction).registerA
        } ?: return println("nexyr patches: trackpad leftover movement not found, not kept")
        val stepsX = (moveInstructions[at] as OneRegisterInstruction).registerA
        val cumX = (moveInstructions[at + 1] as TwoRegisterInstruction).registerA
        val stepsY = (moveInstructions[at + 2] as OneRegisterInstruction).registerA
        val nextY = (moveInstructions[at + 3] as TwoRegisterInstruction).registerA
        val cumY = (moveInstructions[at + 5] as TwoRegisterInstruction).registerB
        // Two scratch registers, written again before Gboard reads them.
        val (a, b) = listOf(7, 8)
        if (nextY != a || setOf(stepsX, cumX, stepsY, cumY).any { it == a || it == b }) {
            return println("nexyr patches: trackpad leftover registers $stepsX $cumX $stepsY $nextY $cumY, not kept")
        }
        move.removeInstruction(at + 3)
        move.addInstructions(
            at + 3,
            """
                move/from16 v$a, v$cumY
                move/from16 v$b, v$stepsY
                invoke-static {v$a, v$b}, $TUNING->leftoverY(FI)F
                move-result v$a
            """,
        )
        move.removeInstruction(at + 1)
        move.addInstructions(
            at + 1,
            """
                move/from16 v$a, v$cumX
                move/from16 v$b, v$stepsX
                invoke-static {v$a, v$b}, $TUNING->leftoverX(FI)F
                move-result v$a
                move/from16 v$cumX, v$a
            """,
        )
    } catch (e: Exception) {
        println("nexyr patches: trackpad leftover movement not kept: $e")
    }
}

/**
 * The swipe trigger (opens the trackpad from a swipe on the space bar, delete or arrows) has two
 * states: idle until a finger goes down on one of those keys, then armed for that finger.
 */
private fun BytecodePatchContext.hookSwipeTrigger() {
    fun touchHandler(type: String): MutableMethod = mutableClassDefBy(type).methods.filter {
        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;") &&
            it.returnType.startsWith("L") && it.implementation != null
    }.only("Swipe trigger $type touch handler")

    val armed = classDefBy { cd ->
        cd.methods.any { m ->
            m.name == "<init>" && m.parameterTypes.map(CharSequence::toString).let {
                it.firstOrNull() == TRIGGER_HANDLER && POINT_F in it
            }
        }
    }
    val idle = classDefBy { cd ->
        cd.methods.any { m ->
            m.name == "<init>" && m.parameterTypes.map(CharSequence::toString) == listOf(TRIGGER_HANDLER)
        } && cd.methods.any { m ->
            m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;") &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        ((it as ReferenceInstruction).reference as TypeReference).type == armed.type
                } == true
        }
    }

    val idleHandler = touchHandler(idle.type)
    // Idle: the keys a swipe may start on are Gboard's set of key codes (space, arrows), or more.
    val idleInstructions = idleHandler.implementation!!.instructions.toList()
    val keyView = idleInstructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL && ((it as ReferenceInstruction).reference as MethodReference).let { m ->
            m.definingClass == SOFT_KEYBOARD_VIEW && m.returnType == "Landroid/view/View;" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;", "I")
        }
    }
    val keySet = idleInstructions.indexOfFirst {
        it.opcode == Opcode.SGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { f ->
            f.definingClass == TRIGGER_HANDLER && f.type == "Ljava/util/Set;"
        }
    }
    if (keyView < 0 || keySet < keyView ||
        idleInstructions[keyView + 1].opcode != Opcode.MOVE_RESULT_OBJECT ||
        idleInstructions[keySet + 1].opcode != Opcode.INVOKE_STATIC ||
        idleInstructions[keySet + 2].opcode != Opcode.MOVE_RESULT
    ) throw PatchException("Swipe trigger: start keys not found")
    val viewRegister = (idleInstructions[keyView + 1] as OneRegisterInstruction).registerA
    val allowedRegister = (idleInstructions[keySet + 2] as OneRegisterInstruction).registerA
    idleHandler.addInstructions(
        keySet + 3,
        """
            invoke-static {v$allowedRegister, v$viewRegister}, $TUNING->startKey(ZLandroid/view/View;)Z
            move-result v$allowedRegister
        """,
    )

    // Idle: a finger landing on a key while another one holds Shift arms it too.
    idleHandler.addInstructions(
        0,
        """
            move-object/from16 v0, p1
            invoke-static {v0}, $TUNING->triggerDownEvent(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;
            move-result-object v0
            move-object/from16 p1, v0
        """,
    )

    // Armed: follows its finger alone, and opens the trackpad once that finger went the distance.
    val startField = armed.fields.singleOrNull { it.type == POINT_F }
        ?: throw PatchException("Swipe trigger: start point not found")
    val armedHandler = touchHandler(armed.type)
    val armedInstructions = armedHandler.implementation!!.instructions.toList()
    val getPointerId = armedInstructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            ((it as ReferenceInstruction).reference as MethodReference).name == "getPointerId"
    }
    val pointerField = armedInstructions.drop(getPointerId + 1).firstOrNull { it.opcode == Opcode.IGET }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?.takeIf { getPointerId >= 0 && it.type == "I" && it.definingClass == armed.type }
        ?: throw PatchException("Swipe trigger: pointer id not found")
    armedHandler.addInstructions(
        0,
        """
            move-object/from16 v1, p0
            iget v2, v1, ${armed.type}->${pointerField.name}:I
            move-object/from16 v0, p1
            invoke-static {v0, v2}, $TUNING->triggerEvent(Landroid/view/MotionEvent;I)Landroid/view/MotionEvent;
            move-result-object v0
            move-object/from16 p1, v0
            iget-object v2, v1, ${armed.type}->${startField.name}:$POINT_F
            invoke-static {v2, v0}, $TUNING->swipeTooShort(${POINT_F}Landroid/view/MotionEvent;)Z
            move-result v2
            if-eqz v2, :far_enough
            return-object p0
            :far_enough
            nop
        """,
    )
}
