package io.github.slyakotdev.patches.cbcgem.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceIds
import app.morphe.patcher.resource.ResourceType
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.EXTENSION
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_TRUE
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.calls
import io.github.slyakotdev.patches.cbcgem.shared.fieldUses
import io.github.slyakotdev.patches.cbcgem.shared.fillStub
import io.github.slyakotdev.patches.cbcgem.shared.indexOf
import io.github.slyakotdev.patches.cbcgem.shared.indexOfCall
import io.github.slyakotdev.patches.cbcgem.shared.instructionList
import io.github.slyakotdev.patches.cbcgem.shared.isFrom
import io.github.slyakotdev.patches.cbcgem.shared.isPrivate
import io.github.slyakotdev.patches.cbcgem.shared.isTvApp
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.methodOf
import io.github.slyakotdev.patches.cbcgem.shared.prepend
import io.github.slyakotdev.patches.cbcgem.shared.registerAt
import io.github.slyakotdev.patches.cbcgem.shared.takes
import io.github.slyakotdev.patches.cbcgem.ui.patchSettingsPatch

private const val SKIP = "${EXTENSION}SkipLength;"

/** The lengths offered in the app (`SkipLength.java` has the same list), besides CBC's own 15. */
private val LENGTHS = listOf(5, 10, 20, 30, 45, 60)

@Suppress("unused")
val skipLengthPatch = patch(
    name = "Custom skip lengths",
    description = "Changes how far CBC Gem's rewind and fast-forward buttons jump, and the number shown " +
        "on them. On Android TV, changes the left and right buttons on the seek bar and the remote's " +
        "rewind and fast-forward buttons. 10 seconds back and 30 seconds ahead until you choose otherwise in the app: My Gem, " +
        "Settings, Patch settings. On Android TV: My Gem (or Sign in), Patch settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(appCodePatch, patchSettingsPatch)

    execute {
        fillStub("PatchSettings", "skipEnabled", RETURN_TRUE)
        if (isTvApp) {
            changeTvSkips()
            return@execute
        }

        for ((source, getter) in mapOf(
            "RewindUseCase.kt" to "rewindSeconds",
            "FastForwardUseCase.kt" to "forwardSeconds",
        )) {
            methodFrom(source, "the 15 second jump") { name == "invokeSuspend" }.apply {
                val index = indexOf("the 15 seconds") { (this as? WideLiteralInstruction)?.wideLiteral == 15L }
                val register = registerAt(index)
                replaceInstruction(index, "invoke-static {}, $SKIP->$getter()I")
                addInstructions(index + 1, "move-result v$register")
            }
        }

        // The buttons are Lottie animations with "15" drawn as outlines. Add one for every length.
        for (name in listOf("rewind", "forward")) {
            val original = resourceFile("res/raw/${name}_15.json").readText()
            for (seconds in LENGTHS) {
                resourceFile("res/raw/slyakot_${name}_$seconds.json").writeText(SkipIcon.withNumber(original, seconds))
            }
        }

        // Each button loads its animation, then its spoken label.
        for (name in listOf("rewind", "forward")) {
            val icon = resourceIds[ResourceType.RAW, "${name}_15"]
            methodFrom("PlaybackControls.kt", "the $name button") { indexOfResource(icon) >= 0 }.apply {
                val load = indexOfResource(icon)
                val label = indexOf("the $name label", load) {
                    ((this as? ReferenceInstruction)?.reference as? MethodReference)
                        ?.returnType == "Ljava/lang/String;"
                } + 1
                for ((index, hook) in listOf(
                    label to "${name}Label(Ljava/lang/String;)Ljava/lang/String;",
                    load to "${name}Icon(I)I",
                )) {
                    val register = registerAt(index)
                    val result = if (index == label) "move-result-object" else "move-result"
                    addInstructions(
                        index + 1,
                        """
                            invoke-static/range {v$register .. v$register}, $SKIP->$hook
                            $result v$register
                        """,
                    )
                }
            }
        }
    }
}

/** The TV player has a seek bar instead of skip buttons. */
private fun changeTvSkips() {
    // Left and right on the seek bar: position + 15 seconds * steps, which is negative for left.
    methodFrom("Timeline.kt", "the seek bar step") {
        isPrivate && args.size == 3 && args.last() == "I" &&
            calls.any { it.returnType == "J" && it.takes("J", "I") }
    }.apply {
        val step = indexOfCall("the 15 second step") {
            returnType == "J" && parameterTypes.isEmpty() && definingClass.isFrom("Timeline.kt")
        } + 1
        val register = registerAt(step)
        addInstructions(
            step + 1,
            """
                invoke-static {p2}, $SKIP->tvStep(I)J
                move-result-wide v$register
            """,
        )
    }

    // The remote's own rewind and fast-forward buttons.
    val steps = "Lcom/radiocanada/fx/player/controller/models/SeekSteps;"
    // toString() names the forward step first.
    val forward = methodOf(steps, "the seek steps") { name == "toString" }.fieldUses.first().name
    for ((getter, isForward) in mapOf("forwardMillis" to true, "rewindMillis" to false)) {
        methodOf(steps, "the $getter step") {
            returnType == "J" && args.isEmpty() && (fieldUses.single().name == forward) == isForward
        }.prepend(
            """
                invoke-static {}, $SKIP->$getter()J
                move-result-wide t0
                return-wide t0
            """,
        )
    }
}

/** Index of the instruction that loads the resource [id], either directly or from an R class. */
private fun Method.indexOfResource(id: Long): Int =
    instructionList.indexOfFirst { it.loads(id) }

private fun Instruction.loads(id: Long): Boolean {
    if ((this as? WideLiteralInstruction)?.wideLiteral == id) return true
    if (opcode != Opcode.SGET) return false
    val field = (this as ReferenceInstruction).reference as FieldReference
    if (field.type != "I" || field.definingClass.startsWith("Landroid")) return false
    val value = classDefBy(field.definingClass).staticFields.single { it.name == field.name }.initialValue
    return (value as? IntEncodedValue)?.value?.toLong() == id
}

/** Redraws the number in the app's skip animations. */
internal object SkipIcon {
    // The "15" fills x 151..349, y 208..356 on the 500 unit layer.
    private const val STROKE = 30
    private const val WIDTH = 62.0
    private const val HEIGHT = 118.0
    private const val TOP = 223.0
    private const val SPACING = 106.0
    private const val CENTRE = 250.0

    /** Pen strokes per digit on a grid 1 wide and 2 high. */
    private val DIGITS = mapOf(
        '0' to listOf(listOf(0.5 to 0.0, 1.0 to 0.35, 1.0 to 1.65, 0.5 to 2.0, 0.0 to 1.65, 0.0 to 0.35, 0.5 to 0.0)),
        '1' to listOf(listOf(0.15 to 0.3, 0.6 to 0.0, 0.6 to 2.0), listOf(0.15 to 2.0, 1.0 to 2.0)),
        '2' to listOf(listOf(0.0 to 0.3, 0.35 to 0.0, 0.75 to 0.0, 1.0 to 0.3, 1.0 to 0.65, 0.0 to 2.0, 1.0 to 2.0)),
        '3' to listOf(
            listOf(0.0 to 0.0, 1.0 to 0.0, 0.45 to 0.8, 0.75 to 0.8, 1.0 to 1.1, 1.0 to 1.65, 0.7 to 2.0, 0.3 to 2.0, 0.0 to 1.7),
        ),
        '4' to listOf(listOf(0.7 to 2.0, 0.7 to 0.0, 0.0 to 1.4, 1.0 to 1.4)),
        '5' to listOf(
            listOf(1.0 to 0.0, 0.1 to 0.0, 0.05 to 0.85, 0.7 to 0.8, 1.0 to 1.1, 1.0 to 1.65, 0.7 to 2.0, 0.3 to 2.0, 0.0 to 1.75),
        ),
        '6' to listOf(
            listOf(0.8 to 0.0, 0.3 to 0.3, 0.0 to 0.9, 0.0 to 1.65, 0.3 to 2.0, 0.7 to 2.0, 1.0 to 1.65, 1.0 to 1.2, 0.7 to 0.9, 0.0 to 0.95),
        ),
    )

    fun withNumber(lottie: String, seconds: Int): String {
        val layer = lottie.indexOf("\"nm\":\"15 Silhouettes\"")
        val key = "\"shapes\":"
        val start = lottie.indexOf(key, layer) + key.length
        check(layer >= 0 && start >= key.length && lottie[start] == '[') { "Could not locate the 15 in the skip icon" }
        var depth = 0
        var end = start
        do {
            when (lottie[end++]) {
                '[' -> depth++
                ']' -> depth--
            }
        } while (depth > 0)

        val digits = seconds.toString()
        val paths = digits.flatMapIndexed { position, digit ->
            val left = CENTRE - WIDTH / 2 + (position - (digits.length - 1) / 2.0) * SPACING
            DIGITS.getValue(digit).map { stroke ->
                stroke.map { (x, y) -> left + x * WIDTH to TOP + y * HEIGHT / 2 }
            }
        }
        return lottie.substring(0, start) + "[" + group(paths) + "]" + lottie.substring(end)
    }

    private fun group(paths: List<List<Pair<Double, Double>>>): String {
        val shapes = paths.mapIndexed { index, path ->
            val flat = path.joinToString(",") { "[0,0]" }
            val points = path.joinToString(",") { (x, y) -> "[$x,$y]" }
            """{"ind":$index,"ty":"sh","ix":${index + 1},"ks":{"a":0,"k":{"i":[$flat],"o":[$flat],"v":[$points],"c":false},"ix":2},"nm":"Path","hd":false}"""
        }
        val stroke = """{"ty":"st","c":{"a":0,"k":[1,1,1,1],"ix":3},"o":{"a":0,"k":100,"ix":4},"w":{"a":0,"k":$STROKE,"ix":5},"lc":2,"lj":2,"bm":0,"nm":"Stroke","hd":false}"""
        val transform = """{"ty":"tr","p":{"a":0,"k":[0,0],"ix":2},"a":{"a":0,"k":[0,0],"ix":1},"s":{"a":0,"k":[100,100],"ix":3},"r":{"a":0,"k":0,"ix":6},"o":{"a":0,"k":100,"ix":7},"sk":{"a":0,"k":0,"ix":4},"sa":{"a":0,"k":0,"ix":5},"nm":"Transform"}"""
        return """{"ty":"gr","it":[${(shapes + stroke + transform).joinToString(",")}],"nm":"Number","np":${shapes.size + 1},"cix":2,"bm":0,"ix":1,"hd":false}"""
    }
}
