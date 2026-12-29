package app.crimera.patches.newx.misc.posticons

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
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val EXTENSION = "$EXTENSION_PACKAGE/misc/PostIcons;"
private const val OBJECT = "Ljava/lang/Object;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val LIST = "Ljava/util/List;"
private const val ITERABLE = "Ljava/lang/Iterable;"
private const val GROK_ON_POSTS_SWITCH = "grok_android_analyze_timelines_enabled"

/** Post state flags that each add a Grok icon or button. */
private val GROK_FLAGS =
    listOf(
        "showAskGrokButton",
        "showsAskGrokInActionBar",
        "showDownloadGrokButton",
        "showImagineCtaButton",
        "showEditWithGrokButton",
    )

private object PostStateFingerprint : Fingerprint(
    definingClass = "Lcom/x/urt/items/post/",
    name = "toString",
    filters = listOf(string("AvailablePost(entryId=")),
)

private object ActionBarStateFingerprint : Fingerprint(
    definingClass = "Lcom/x/inlineactionbar/",
    name = "toString",
    filters = listOf(string("InlineActionBarState(entries=")),
)

@Suppress("unused")
val simplifyPostIconsPatch =
    patch(
        name = "NewX: Fewer post icons",
        description = "Removes the Grok icons from posts and shows the download icon only on opened posts.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXToggle(
            id = "newx.post_actions_media.hide_post_grok",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_hide_post_grok_title", summary = "piko_newx_hide_post_grok_summary"),
            order = 110,
            defaultValue = true,
        )
        newXToggle(
            id = "newx.post_actions_media.download_only_opened",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_download_only_opened_title", summary = "piko_newx_download_only_opened_summary"),
            order = 120,
            defaultValue = true,
        )

        execute {
            patchPostState()
            patchGrokSwitch()
            patchTranslationLabel()
        }
    }

private fun patchPostState() {
    val match = requireExactlyOne("NewX post state", PostStateFingerprint.scopedMatchAll())
    val state = match.originalClassDef
    val labels =
        match.originalMethod.implementation!!.instructions
            .mapNotNull { it.getReference<StringReference>()?.string }
            .filter { it.endsWith("=") }
            .map { it.removeSuffix("=").substringAfterLast(' ').substringAfterLast('(') }

    val constructor =
        requireExactlyOne(
            "NewX post state constructor",
            mutableClassDefBy(state.type).methods.filter { it.name == "<init>" && it.parameterTypes.size >= labels.size },
        )
    // A data class stores its properties in the order that toString prints them.
    val stores =
        constructor.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode.name.startsWith("iput") && instruction.getReference<FieldReference>()?.definingClass == state.type
        }.take(labels.size)
    if (stores.size != labels.size) throw PatchException("NewX post state stores ${stores.size} of ${labels.size} properties")
    val properties = labels.zip(stores.map { it.value.getReference<FieldReference>()!! }).toMap()
    fun property(name: String, type: String): FieldReference {
        val field = properties[name] ?: throw PatchException("NewX post state has no $name")
        if (field.type != type) throw PatchException("NewX post state $name is $field")
        return field
    }

    val bar = requireExactlyOne("NewX action bar state", ActionBarStateFingerprint.scopedMatchAll()).originalClassDef
    val actions = property("inlineActionBarState", bar.type)
    val grok = GROK_FLAGS.map { property(it, "Z") }
    patchActionBarBridges(bar.type)

    val last = stores.last()
    val self = (last.value as TwoRegisterInstruction).registerB
    constructor.insertHook(index = last.index + 1, relocateBranchTargets = false) {
        val work = scratchRegister(RegisterLimit.FOUR_BIT)
        grok.forEach { field ->
            iget(work, self, field)
            invokeStatic(methodReference("$EXTENSION->showGrok(Z)Z"), work)
            moveResult(work, "Z")
            iput(work, self, field)
        }
    }
    patchTimelineRow(state.type, actions, grok.first(), bar.type)
}

/**
 * Timeline posts and replies share one composable, and the opened post has its own. Only the shared
 * one offers the Grok button next to the author, which tells them apart.
 */
private fun patchTimelineRow(stateType: String, actions: FieldReference, askGrok: FieldReference, barType: String) {
    fun Method.reads(field: FieldReference) =
        implementation?.instructions?.withIndex()?.filter { (_, instruction) ->
            instruction.opcode.name.startsWith("iget") && instruction.getReference<FieldReference>().toString() == field.toString()
        }?.map { it.index }.orEmpty()

    val rows = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.filter { method ->
            val parameters = method.parameterTypes.map(CharSequence::toString)
            stateType in parameters && "Landroidx/compose/runtime/Composer;" in parameters &&
                method.reads(askGrok).isNotEmpty() && method.reads(actions).isNotEmpty()
        }.forEach { rows += classDef.type to it }
    }
    val (owner, original) = requireExactlyOne("NewX timeline post", rows)
    val method = mutableClassDefBy(owner).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
    // The row of icons is drawn last; earlier reads only set up the like animation.
    val read = method.reads(actions).last()
    val register = (method.instructions[read] as TwoRegisterInstruction).registerA
    method.insertHook(index = read + 1, relocateBranchTargets = false) {
        invokeStatic(methodReference("$EXTENSION->timelineActions($OBJECT)$OBJECT"), register)
        moveResult(register, OBJECT)
        checkCast(register, barType)
    }
}

private fun patchActionBarBridges(barType: String) {
    val bar = classDefBy(barType)
    val constructor = requireExactlyOne("NewX action bar state constructor", bar.methods.filter { it.name == "<init>" })
    val entriesType = constructor.parameterTypes.first().toString()
    val entries = requireExactlyOne("NewX action bar entries", bar.fields.filter { it.type == entriesType })
    val copy =
        requireExactlyOne(
            "NewX action bar state copy",
            bar.methods.filter { method ->
                val parameters = method.parameterTypes.map(CharSequence::toString)
                AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == barType && parameters.size == 4 &&
                    parameters.take(2) == listOf(barType, entriesType) && parameters.last() == "I"
            },
        )
    val toImmutable = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lkotlinx/collections/immutable/")) {
            classDef.methods.filterTo(toImmutable) {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == entriesType &&
                    it.parameterTypes.joinToString("") == ITERABLE
            }
        }
    }
    val converter = requireExactlyOne("immutable list converter", toImmutable)

    val extension = mutableClassDefBy(EXTENSION)
    extension.replaceBridge("entries", OBJECT, LIST) { bridge ->
        checkCast(bridge.p0Register, barType)
        iget(bridge.p0Register, bridge.p0Register, entries)
        returnObject(bridge.p0Register)
    }
    extension.replaceBridge("copy", "$OBJECT$LIST", OBJECT, additionalRegisters = 2) { bridge ->
        val state = bridge.p0Register
        checkCast(state, barType)
        invokeStatic(methodReference("${converter.definingClass}->${converter.name}($ITERABLE)$entriesType"), state + 1)
        moveResult(state + 1, entriesType)
        constInt(0, 0)
        // Keeps the last property, the event sink, from the original.
        constInt(1, 1 shl (constructor.parameterTypes.size - 1))
        invokeStatic(
            methodReference("$barType->${copy.name}(${copy.parameterTypes.joinToString("")})$barType"),
            state, state + 1, 0, 1,
        )
        moveResult(state, barType)
        returnObject(state)
    }
}

/** The "Translated from" label draws the Grok icon and a gap in front of its text. */
private fun patchTranslationLabel() {
    fun Method.iconCalls() = implementation?.instructions?.withIndex()?.filter { (_, instruction) ->
        instruction.getReference<MethodReference>()?.let {
            it.returnType == "V" && it.parameterTypes.firstOrNull()?.startsWith("Lcom/x/icons/") == true && COMPOSER in it.parameterTypes.map(CharSequence::toString)
        } == true
    }?.map { it.index }.orEmpty()

    val labels = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lcom/x/ui/common/translation/")) {
            classDef.methods.filter { it.name == "invoke" && it.iconCalls().isNotEmpty() }.forEach { labels += classDef.type to it }
        }
    }
    val (owner, original) = requireExactlyOne("NewX translation label", labels)
    val method = mutableClassDefBy(owner).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
    val icon = requireExactlyOne("NewX translation label icon", method.iconCalls())
    val gap = method.instructions.withIndex().firstOrNull { (index, instruction) ->
        index > icon && instruction.getReference<MethodReference>()?.let {
            it.returnType == "V" && it.parameterTypes.joinToString("") == "${COMPOSER}I"
        } == true
    }?.index ?: throw PatchException("NewX translation label has no gap after its icon")

    listOf(gap, icon).forEach { index ->
        method.insertHook(index = index, relocateBranchTargets = true) {
            val show = scratchRegister(RegisterLimit.BYTE)
            constInt(show, 1)
            invokeStatic(methodReference("$EXTENSION->showGrok(Z)Z"), show)
            moveResult(show, "Z")
            ifEqz(show, Target.AfterOriginal(1))
        }
    }
}

/** The opened post's top bar asks this switch directly. */
private fun patchGrokSwitch() {
    val readers = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lcom/x/")) return@classDefForEach
        classDef.methods.filter { method ->
            method.implementation?.instructions?.any { it.getReference<StringReference>()?.string == GROK_ON_POSTS_SWITCH } == true
        }.forEach { readers += classDef.type to it }
    }
    if (readers.isEmpty()) throw PatchException("NewX no longer reads $GROK_ON_POSTS_SWITCH")
    readers.forEach { (type, original) ->
        val method = mutableClassDefBy(type).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
        val body = method.instructions.toList()
        body.indices.filter { body[it].getReference<StringReference>()?.string == GROK_ON_POSTS_SWITCH }.reversed().forEach { key ->
            val read = (key + 1..key + 4).firstOrNull { body.getOrNull(it)?.getReference<MethodReference>()?.returnType == "Z" }
                ?: return@forEach
            val result = body[read + 1]
            if (result.opcode != Opcode.MOVE_RESULT) return@forEach
            val register = (result as OneRegisterInstruction).registerA
            method.insertHook(index = read + 2, relocateBranchTargets = false) {
                invokeStatic(methodReference("$EXTENSION->showGrok(Z)Z"), register)
                moveResult(register, "Z")
            }
        }
    }
}
