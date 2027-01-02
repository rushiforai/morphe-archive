package app.noam.patches.bump.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.noam.patches.bump.misc.extension.extensionHookPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.caseOf
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.deadFrom
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.key
import app.noam.patches.bump.shared.literal
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.typeReference
import app.noam.patches.bump.shared.usedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val ANCHOR_ROW = "settings_items_powerSettings"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val OBJECT = "Ljava/lang/Object;"

/** The id of the "Personalization" title, read from the app's own resource table. */
private var anchorRowTitleId = 0

internal val settingsResourcePatch = resourcePatch(
    description = "Adds the Noam's Patches screen to the app.",
) {
    execute {
        document("res/values/public.xml").use { document ->
            val entries = document.getElementsByTagName("public")
            for (i in 0 until entries.length) {
                val entry = entries.item(i) as Element
                if (entry.getAttribute("type") == "string" && entry.getAttribute("name") == ANCHOR_ROW) {
                    anchorRowTitleId = Integer.decode(entry.getAttribute("id"))
                }
            }
        }
        if (anchorRowTitleId == 0) throw PatchException("The app has no $ANCHOR_ROW string")

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("The manifest has no application element")
            application.appendChild(
                document.createElement("activity").apply {
                    setAttributeNS(ANDROID_NAMESPACE, "android:name", Constants.SETTINGS_ACTIVITY)
                    setAttributeNS(ANDROID_NAMESPACE, "android:exported", "false")
                    setAttributeNS(ANDROID_NAMESPACE, "android:theme", "@android:style/Theme.DeviceDefault.DayNight")
                },
            )
        }
    }
}

/** A settings row: row(onClick, title, icon, subtitle, style, composer, changed, defaults). */
private fun Instruction.isSettingsRow(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val reference = methodReference ?: return false
    val parameters = reference.parameterTypes.map { it.toString() }
    return reference.returnType == "V" && parameters.size == 8 &&
        parameters[0] == "Lkotlin/jvm/functions/Function0;" && parameters[1] == "Ljava/lang/String;" &&
        parameters[3] == "Ljava/lang/String;" && parameters[6] == "I" && parameters[7] == "I"
}

/** The register [index] last wrote before it, or -1. */
private fun List<Instruction>.lastWriteOf(register: Int, index: Int) =
    (index - 1 downTo 0).firstOrNull { (this[it] as? OneRegisterInstruction)?.registerA == register && this[it].opcode != Opcode.INVOKE_STATIC } ?: -1

/** The case the [lambda] made at [made] is for: the last argument of its constructor. */
private fun List<Instruction>.madeCase(made: Int, lambda: String): Int? {
    val init = initOf(made, lambda) ?: return null
    val call = this[init] as FiveRegisterInstruction
    val register = listOf(call.registerC, call.registerD, call.registerE, call.registerF).getOrNull(call.registerCount - 1) ?: return null
    return getOrNull(lastWriteOf(register, init))?.literal
}

private fun List<Instruction>.initOf(made: Int, type: String) = (made + 1 until minOf(size, made + 4)).firstOrNull {
    this[it].opcode == Opcode.INVOKE_DIRECT && this[it].methodReference?.definingClass == type
}

/**
 * Adds our row to a list, before the item whose lambda is made at [made]. Returns the interface the list calls its
 * rows' lambdas through (three arguments, renamed by Bump), or null when what's made there isn't a list's item.
 */
private fun BytecodePatchContext.addRowBefore(method: MutableMethod, made: Int): String? {
    val code = method.code()
    val lambdaRegister = (code[made] as OneRegisterInstruction).registerA
    val init = code.initOf(made, code[made].typeReference!!)!!
    val wrap = (init + 1 until minOf(code.size, init + 6)).firstOrNull {
        code[it].opcode == Opcode.INVOKE_DIRECT && code[it].methodReference?.let { ref ->
            ref.name == "<init>" && ref.parameterTypes.map { p -> p.toString() } == listOf("I", OBJECT, "Z")
        } == true && (code[it] as FiveRegisterInstruction).registerE == lambdaRegister
    } ?: return null
    val wrapper = code[wrap].methodReference!!.definingClass
    val trackedRegister = (code[wrap] as FiveRegisterInstruction).registerF
    val item = (wrap + 1 until minOf(code.size, wrap + 4)).firstOrNull {
        code[it].opcode == Opcode.INVOKE_STATIC && code[it].methodReference?.parameterTypes?.size == 4
    } ?: return null
    val itemReference = code[item].methodReference!!
    val previous = (made - 1 downTo maxOf(0, made - 12)).firstOrNull {
        code[it].opcode == Opcode.INVOKE_STATIC && code[it].methodReference == itemReference
    } ?: throw PatchException("No list item before Personalization in ${method.definingClass}")
    val previousCall = code[previous] as FiveRegisterInstruction
    val scope = previousCall.registerC
    val key = previousCall.registerD
    val flags = previousCall.registerF
    if ((previous + 1 until made).any { trackedRegister in code[it].usedRegisters() }) throw PatchException("Unexpected list item setup")
    // Ours needs two registers of its own: one holds our lambda while the other becomes its wrapper. The wrapper's
    // key only has to be a number, so the flags do for that.
    val taken = listOf(scope, key, flags, trackedRegister)
    val free = (0..minOf(15, method.implementation!!.registerCount - 1)).filter { it !in taken && code.deadFrom(it, previous + 1) }
    if (free.size < 2) throw PatchException("No two free registers before Personalization's item")
    val (content, ours) = free
    if (taken.toSet().size != 4 || taken.any { it > 15 }) throw PatchException("Unexpected registers in the settings list")
    method.addInstructions(
        previous + 1,
        """
            new-instance v$ours, ${Constants.SETTINGS_ITEM}
            invoke-direct { v$ours }, ${Constants.SETTINGS_ITEM}-><init>()V
            new-instance v$content, $wrapper
            invoke-direct { v$content, v$flags, v$ours, v$trackedRegister }, $wrapper-><init>(I${OBJECT}Z)V
            invoke-static { v$scope, v$key, v$content, v$flags }, $itemReference
        """,
    )
    return classDefBy(wrapper).interfaces.firstOrNull { name ->
        classDefByOrNull(name)?.methods?.any { it.name == "invoke" && it.parameterTypes.size == 3 } == true
    } ?: throw PatchException("No three-argument function interface on $wrapper")
}

internal val settingsPatch = bytecodePatch(
    description = "Adds a Noam's Patches item above Personalization in Bump's settings list.",
) {
    dependsOn(extensionHookPatch, settingsResourcePatch)

    execute {
        // The settings screen is a lazy list: every row is its own item(content = lambda), and
        // Personalization's lambda is one case of a merged lambda class that draws it alone. Find those classes
        // and cases from the rows whose title is Personalization's string.
        val personalization = mutableSetOf<Pair<String, Int>>()
        findMethods { _, _, code -> code.any { it.literal == anchorRowTitleId } }.forEach { found ->
            val code = classDefBy(found.type).methods.single { it.key() == found.key }.code()
            code.withIndex().filter { it.value.isSettingsRow() }.forEach { (index, instruction) ->
                val title = (instruction as RegisterRangeInstruction).startRegister + 1
                val moveResult = code.lastWriteOf(title, index).takeIf { it > 0 } ?: return@forEach
                val call = code[moveResult - 1] as? FiveRegisterInstruction ?: return@forEach
                if (call.registerCount != 2) return@forEach
                val idWrite = code.lastWriteOf(call.registerD, moveResult - 1).takeIf { it >= 0 } ?: return@forEach
                if (code[idWrite].literal != anchorRowTitleId) return@forEach
                val case = caseOf(code, idWrite) ?: return@forEach
                personalization += found.type to case
            }
        }
        if (personalization.isEmpty()) throw PatchException("No Personalization row found")

        // Bump's AndroidView(factory, modifier, update, composer, changed, defaults).
        val androidViews = findMethods { _, method, _ ->
            val types = method.parameterTypes.map { it.toString() }
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && types.size == 6 &&
                types[0] == FUNCTION1 && types[2] == FUNCTION1 && types[4] == "I" && types[5] == "I" &&
                types[1].startsWith("L") && types[3].startsWith("L") && types[1] != FUNCTION1 && types[3] != FUNCTION1
        }
        val androidView = androidViews.singleOrNull() ?: throw PatchException("Found ${androidViews.size} AndroidView candidates")

        // Where a list adds Personalization: new lambda(click, subtitle, case), wrapped as a composable lambda
        // (key, lambda, tracked), then item(scope, key, content, flags). Ours goes in right after the item before it.
        // Bump has two such lists, an older and a newer settings screen, and its server picks one for each account.
        var lambdaInterface: String? = null
        personalization.forEach { (lambda, case) ->
            var added = 0
            findMethods { _, _, code -> code.any { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == lambda } }.forEach { found ->
                val original = classDefBy(found.type).methods.single { it.key() == found.key }.code()
                // The same class also draws other rows, so every place that makes one is looked at.
                val made = original.indices.filter { original[it].opcode == Opcode.NEW_INSTANCE && original[it].typeReference == lambda }
                    .filter { original.madeCase(it, lambda) == case }
                if (made.isEmpty()) return@forEach
                val method = mutable(found)
                made.sortedDescending().forEach { index ->
                    lambdaInterface = addRowBefore(method, index) ?: return@forEach
                    added++
                }
            }
            if (added != 1) throw PatchException("Found $added settings lists with the Personalization row of $lambda")
        }

        mutableClassDefBy(Constants.SETTINGS_ITEM).apply {
            interfaces.add(lambdaInterface!!)
            methods.single { it.name == "androidViewClass" }.replaceInstruction(0, "const-string v0, \"${androidView.type.removePrefix("L").removeSuffix(";").replace('/', '.')}\"")
            methods.single { it.name == "androidViewMethod" }.replaceInstruction(0, "const-string v0, \"${androidView.key.substringBefore('(')}\"")
        }
    }
}
