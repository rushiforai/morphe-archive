package app.template.patches.samsungkeyboard.extras

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalValueHelper
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.filterThroughHevalHelper
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

/** Patch settings id. */
internal const val KEYBOARD_LAB = "samsungkeyboard.keyboard_lab"

/*
 * Anchors are names Samsung's own code keeps (the Lab's activities are named in the manifest, the About pages' base
 * fragment and the Lab's preference keys are plain strings), never the R8 names of the build-type flag they read.
 */
private const val LAB_PACKAGE = "Lcom/samsung/android/honeyboard/settings/developeroptions/"
private const val LAB_ACTIVITY = "${LAB_PACKAGE}KeyboardDeveloperOptions;"
private const val ABOUT_BASE = "Lcom/samsung/android/honeyboard/settings/aboutsamsungkeyboard/CommonAboutHoneyBoardFragment;"
private const val CLICK_LISTENER = "Landroid/view/View\$OnClickListener;"
private const val SET_CLICK_LISTENER = "Landroid/view/View;->setOnClickListener(Landroid/view/View\$OnClickListener;)V"
private const val BUNDLE = "Landroid/os/Bundle;"

/** The Lab's switch that points Galaxy Store downloads (stickers, languages) at Samsung's QA server. */
private const val QA_SERVER_KEY = "galaxy_apps_qa_server_mode"

private const val HELPER = "morpheHevalKeyboardLab"
private const val REENTRY_HELPER = "morpheHevalKeyboardLabAgain"

/** Set once the Lab was unlocked; stock then ignores further taps on the app name. */
private const val DEVELOPER_OPTIONS_KEY = "use_developer_options"

private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.register() = (this as OneRegisterInstruction).registerA
private fun FieldReference.key() = "$definingClass->$name:$type"
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.params() = parameterTypes.map(CharSequence::toString)
private fun Method.sig() = "$definingClass->$name"

private fun BytecodePatchContext.mutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType && it.params() == method.params()
    }

/** The indexes of the reads of [flag] in [method] that [accept] (given the code and the index), last first. */
private fun Method.flagReads(flag: String, accept: (List<Instruction>, Int) -> Boolean = { _, _ -> true }): List<Int> {
    val code = code()
    return code.indices.filter { code[it].opcode == Opcode.SGET_BOOLEAN && code[it].field()?.key() == flag && accept(code, it) }.reversed()
}

@Suppress("unused")
val keyboardLabPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = KEYBOARD_LAB,
        name = "Keyboard Lab",
        description = "Unlocks Samsung's hidden Keyboard Lab: tap the app name in About Samsung Keyboard six times.",
        category = SamsungKeyboardControlsCategory.TYPING,
        icon = "sliders",
    ),
    default = false,
) {
    val what = "Keyboard Lab"
    // Validate every site first, then edit.

    // 1. The Lab (Samsung's developer options) closes at once unless the build is an eng/userdebug one: its onCreate
    //    reads the build-type flag and finishes when it is false. That read names the flag for the other sites.
    val lab = classDefBy(LAB_ACTIVITY).methods.singleOrNull { it.name == "onCreate" && it.params() == listOf(BUNDLE) && it.returnType == "V" }
        ?: throw PatchException("$what: $LAB_ACTIVITY has no onCreate(Bundle)")
    val labCode = lab.code()
    val gate = labCode.indices.firstOrNull { i ->
        labCode[i].opcode == Opcode.SGET_BOOLEAN && labCode.getOrNull(i + 1)?.opcode == Opcode.IF_NEZ &&
            labCode.getOrNull(i + 2)?.methodRef()?.let { it.name == "finish" && it.parameterTypes.isEmpty() } == true
    } ?: throw PatchException("$what: ${lab.sig()} does not finish on a build-type flag")
    val flag = labCode[gate].field()!!.key()

    // 2. The Lab's test pages (space cursor speed tuning, key and layout tests, ...) close on the same flag.
    val pages = mutableListOf<Method>()
    classDefForEach { c ->
        if (c.type.startsWith(LAB_PACKAGE) && c.type != LAB_ACTIVITY) {
            c.methods.filterTo(pages) { it.name == "onCreate" && it.params() == listOf(BUNDLE) && it.implementation != null && it.flagReads(flag).isNotEmpty() }
        }
    }
    if (pages.isEmpty()) throw PatchException("$what: no Lab test page reads $flag")

    // 3. About Samsung Keyboard (phone and split-screen pages) only listens for the taps on the app name when the
    //    flag is true: the read right before `if-eqz`, then the base fragment's click listener and setOnClickListener.
    val aboutSites = mutableListOf<Pair<Method, Int>>()
    classDefForEach { c ->
        if (c.superclass != ABOUT_BASE) return@classDefForEach
        for (m in c.methods.filter { it.name == "onCreateView" && it.implementation != null }) {
            m.flagReads(flag) { code, i ->
                code.getOrNull(i + 1)?.opcode == Opcode.IF_EQZ &&
                    (i + 2..minOf(i + 6, code.size - 2)).any { j ->
                        code[j].opcode == Opcode.IGET_OBJECT && code[j].field()?.type == CLICK_LISTENER &&
                            code[j + 1].methodRef()?.let { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" } == SET_CLICK_LISTENER
                    }
            }.forEach { aboutSites += m to it }
        }
    }
    if (aboutSites.isEmpty()) throw PatchException("$what: About Samsung Keyboard does not gate the app name's taps on $flag")

    // 4. One Lab item points Galaxy Store downloads at Samsung's QA server; its builder adds nothing while the Lab is on.
    val qaBuilders = mutableListOf<Method>()
    classDefForEach { c ->
        if (c.type.startsWith(LAB_PACKAGE)) {
            c.methods.filterTo(qaBuilders) { m -> m.returnType == "V" && m.parameterTypes.isEmpty() && m.code().any { it.string() == QA_SERVER_KEY } }
        }
    }
    if (qaBuilders.size != 1) throw PatchException("$what: expected one Lab builder of $QA_SERVER_KEY, found ${qaBuilders.map { it.sig() }}")

    // 5. Once unlocked (use_developer_options=true) the taps do nothing and the main settings row stays hidden on most
    //    builds, so the Lab could not be opened again. The click listener's read of that preference (getBoolean, then
    //    if-eqz past a return-void) answers false while the switch is on: the same taps open the Lab every time.
    val reentrySites = mutableListOf<Pair<Method, Int>>()
    classDefForEach { c ->
        if (!c.type.startsWith(ABOUT_BASE.removeSuffix(";") + "$") || CLICK_LISTENER !in c.interfaces) return@classDefForEach
        c.methods.filter { it.name == "onClick" && it.implementation != null }.forEach { m ->
            val code = m.code()
            code.indices.filter { i ->
                code[i].methodRef()?.let { it.name == "getBoolean" && it.definingClass == "Landroid/content/SharedPreferences;" } == true &&
                    code.subList(maxOf(0, i - 3), i).any { it.string() == DEVELOPER_OPTIONS_KEY } &&
                    code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT && code.getOrNull(i + 2)?.opcode == Opcode.IF_EQZ &&
                    code.getOrNull(i + 3)?.opcode == Opcode.RETURN_VOID
            }.forEach { reentrySites += m to it + 1 }
        }
    }
    if (reentrySites.size != 1) throw PatchException("$what: expected one About click listener read of $DEVELOPER_OPTIONS_KEY, found ${reentrySites.size}")

    // Every read of the flag at those sites goes through a `(Z)Z` helper: true while the switch is on, the build's own
    // value while it is off. Each method's reads come last-first, so earlier indexes stay valid.
    fun filter(method: Method, reads: List<Int>) {
        val mutable = mutable(method)
        val helper = mutableClassDefBy(method.definingClass).addHevalValueHelper(KEYBOARD_LAB, HELPER, "Z") { v -> "const/4 $v, 0x1\nreturn $v" }
        for (read in reads) mutable.filterThroughHevalHelper(read + 1, mutable.code()[read].register(), helper)
    }
    filter(lab, listOf(gate))
    pages.forEach { filter(it, it.flagReads(flag)) }
    aboutSites.groupBy({ it.first }, { it.second }).forEach { (method, reads) -> filter(method, reads.sortedDescending()) }
    mutable(qaBuilders.single()).hevalReturnEarly(KEYBOARD_LAB)
    reentrySites.single().let { (method, moveResult) ->
        val helper = mutableClassDefBy(method.definingClass)
            .addHevalValueHelper(KEYBOARD_LAB, REENTRY_HELPER, "Z") { v -> "const/4 $v, 0x0\nreturn $v" }
        mutable(method).filterThroughHevalHelper(moveResult + 1, method.code()[moveResult].register(), helper)
    }

    log.info("$what: $flag reads true in ${lab.sig()}, ${pages.size} test pages and ${aboutSites.size} About pages; QA server item hidden; taps reopen the Lab")
}
