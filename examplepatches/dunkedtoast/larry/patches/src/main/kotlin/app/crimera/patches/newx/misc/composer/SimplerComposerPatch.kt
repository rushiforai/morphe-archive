package app.crimera.patches.newx.misc.composer

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val EXTENSION = "$EXTENSION_PACKAGE/misc/ComposerButtons;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"

@Suppress("unused")
val simplerComposerPatch =
    patch(
        name = "NewX: Simpler composer",
        description = "Removes the Grok and Live buttons from the toolbar where you write a post.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXToggle(
            id = "newx.post_actions_media.hide_composer_grok",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_hide_composer_grok_title", summary = "piko_newx_hide_composer_grok_summary"),
            order = 210,
            defaultValue = true,
        )
        newXToggle(
            id = "newx.post_actions_media.hide_composer_live",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_hide_composer_live_title", summary = "piko_newx_hide_composer_live_summary"),
            order = 220,
            defaultValue = true,
        )

        execute {
            val grokLabel = resourceId(ResourceType.STRING, "composer_grok_enhance_post").toInt()
            val liveLabel = resourceId(ResourceType.STRING, "composer_live_menu_button").toInt()

            val live = findButton("Live") { it.shows(liveLabel) }
            // The label of the Grok button is drawn by a class that draws many others too, told apart by a number.
            val labels = mutableListOf<Pair<String, Int>>()
            classDefForEach { classDef ->
                if (classDef.type.startsWith("Lcom/x/compose/")) {
                    classDef.methods.filter { it.name == "invoke" && it.shows(grokLabel) }
                        .forEach { labels += classDef.type to it.caseOf(grokLabel) }
                }
            }
            val (labelType, labelCase) = requireExactlyOne("NewX composer Grok label", labels)
            val grok = findButton("Grok") { it.creates(labelType, labelCase) }

            val toolbars = mutableListOf<Method>()
            classDefForEach { classDef ->
                if (classDef.type.startsWith("Lcom/x/composer/")) {
                    classDef.methods.filterTo(toolbars) { it.callsTo(live).isNotEmpty() && it.callsTo(grok).isNotEmpty() }
                }
            }
            val original = requireExactlyOne("NewX composer toolbar", toolbars)
            val toolbar = mutableClassDefBy(original.definingClass).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
            val body = toolbar.instructions.toList()
            val grokCall = requireExactlyOne("NewX composer Grok button call", toolbar.callsTo(grok))
            val liveCondition = body.conditionOf(requireExactlyOne("NewX composer Live button call", toolbar.callsTo(live)))

            val hideGrok = {
                toolbar.insertHook(index = grokCall, relocateBranchTargets = true) {
                    val show = scratchRegister(RegisterLimit.BYTE)
                    invokeStatic(methodReference("$EXTENSION->showGrok()Z"))
                    moveResult(show, "Z")
                    ifEqz(show, Target.AfterOriginal(1))
                }
            }
            val hideLive = {
                val shown = (body[liveCondition] as OneRegisterInstruction).registerA
                toolbar.insertHook(index = liveCondition, relocateBranchTargets = true) {
                    invokeStatic(methodReference("$EXTENSION->showLive(Z)Z"), shown)
                    moveResult(shown, "Z")
                }
            }
            // From the end of the method, so that the first change does not move the second.
            if (grokCall > liveCondition) { hideGrok(); hideLive() } else { hideLive(); hideGrok() }
        }
    }

private fun findButton(label: String, accept: (Method) -> Boolean): Method {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lcom/x/composer/")) {
            classDef.methods.filterTo(found) {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                    COMPOSER in it.parameterTypes.map(CharSequence::toString) && accept(it) && it.callsTo(it).isEmpty()
            }
        }
    }
    // The toolbar itself may match too. The button is the one that the others call.
    val called = found.filter { button -> found.none { button.callsTo(it).isNotEmpty() } }
    return requireExactlyOne("NewX composer $label button", called)
}

private fun Method.callsTo(target: Method): List<Int> =
    implementation?.instructions?.withIndex()?.filter { (_, instruction) ->
        instruction.getReference<MethodReference>()?.let {
            it.definingClass == target.definingClass && it.name == target.name &&
                it.parameterTypes.map(CharSequence::toString) == target.parameterTypes.map(CharSequence::toString)
        } == true
    }?.map { it.index }.orEmpty()

/** Which case of the first switch reaches the instruction that loads this label. */
private fun Method.caseOf(label: Int): Int {
    val body = implementation!!.instructions.toList()
    val address = body.runningFold(0) { position, instruction -> position + instruction.codeUnits }
    val switch = body.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
    val at = body.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == label }
    val payload = body.getOrNull(address.indexOf(address[maxOf(switch, 0)] + ((body.getOrNull(switch) as? OffsetInstruction)?.codeOffset ?: 0))) as? SwitchPayload
        ?: throw PatchException("NewX composer Grok label no longer has cases")
    return payload.switchElements.map { it.key to address[switch] + it.offset }.filter { it.second <= address[at] }.maxByOrNull { it.second }?.first
        ?: throw PatchException("NewX composer Grok label is in no case")
}

/** Whether the method creates this class with this number, the last argument of its constructor. */
private fun Method.creates(type: String, case: Int): Boolean {
    val body = implementation?.instructions?.toList() ?: return false
    return body.withIndex().any { (index, instruction) ->
        val constructor = instruction.getReference<MethodReference>()
        constructor?.definingClass == type && constructor.name == "<init>" && instruction.registersUsed.last().let { register ->
            (body.take(index).lastOrNull { it is NarrowLiteralInstruction && (it as? OneRegisterInstruction)?.registerA == register } as? NarrowLiteralInstruction)
                ?.narrowLiteral == case
        }
    }
}

private fun Method.shows(label: Int) =
    implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == label } == true

/** An optional button sits in its own group: a check, the key of the group, and the call that starts it. */
private fun List<Instruction>.conditionOf(button: Int): Int =
    (button - 1 downTo maxOf(0, button - 40)).firstOrNull { index ->
        this[index].opcode == Opcode.IF_EQZ && this[index + 1] is NarrowLiteralInstruction &&
            this[index + 2].getReference<MethodReference>()?.let {
                it.definingClass.startsWith("Landroidx/compose/runtime/") && it.returnType == "V" && it.parameterTypes.joinToString("") == "I"
            } == true
    } ?: throw PatchException("NewX composer button is no longer optional")
