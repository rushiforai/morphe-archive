/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-11-14, 2026-11-24, 2026-12-08, 2026-12-10.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.utils.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.getResourceId
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.isRegisterWritten
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.lang.ref.WeakReference

private const val BROWSE_BACKGROUND_BEHAVIOR_CLASS =
    "Lcom/google/android/apps/youtube/app/common/ui/navigation/BrowseBackgroundBehavior;"

/** The method of the browse fragment that takes the endpoint of the page it shows. */
private lateinit var endpointSetterRef: WeakReference<MutableMethod>

/** Added helper that reads the browse id of that endpoint, which the hooks of the id are added to. */
private lateinit var browseIdMethodRef: WeakReference<MutableMethod>
private lateinit var browseEndpointField: FieldReference
private lateinit var browseIdExtractor: MethodReference

private lateinit var browseClassRef: WeakReference<MutableClass>
private lateinit var browseCreateViewMethodRef: WeakReference<MutableMethod>

private lateinit var searchResultsMethodRef: WeakReference<MutableMethod>

/**
 * Calls the extension method with the browse id of every browse page that is shown, including
 * a page that is returned to and served from cache. Channel pages use the channel id as browse id.
 *
 * @param descriptor Static extension method with a single String parameter, which can be null.
 */
fun addBrowseIdHook(descriptor: String) {
    browseIdMethodRef.get()!!.addBrowseIdCallback(descriptor)
}

/** Helper that takes the endpoint of a page and reads its browse id into v0. */
internal fun browseIdHelperSmali(extractor: String) = """
    invoke-static { p0 }, $extractor
    move-result-object v0
    return-void
"""

/** Adds a callback after the id is read by [browseIdHelperSmali], ahead of the callbacks added before. */
internal fun MutableMethod.addBrowseIdCallback(descriptor: String) {
    addInstruction(2, "invoke-static { v0 }, $descriptor")
}

/**
 * Calls the extension method with the rail of the parent pane and the browse id of the page that owns it. This
 * happens right after the browse fragment creates the rail and right before each call that binds the rail, so
 * the rail has the page of its fragment before it is bound and sized, even when the fragment keeps the rail
 * and shows another page with it. The rail is passed as it is, so every rail has its own page.
 *
 * @param railType Type of the rail class, which is created and bound by the browse fragment in a single method.
 * @param descriptor Static extension method `(Ljava/lang/Object;Ljava/lang/String;)V`. The id can be null.
 * @return false if the rail cannot be hooked in exactly one method of the browse fragment, which is not changed.
 */
fun addBrowseRailOwnerHook(railType: String, descriptor: String): Boolean {
    val browseClass = browseClassRef.get()!!
    val createRail = browseClass.methods.singleOrNull { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == railType
                } == true
    } ?: return false
    val instructions = createRail.implementation!!.instructions

    val constructorIndex = instructions.withIndex().singleOrNull { (_, instruction) ->
        instruction.getReference<MethodReference>()?.let {
            it.definingClass == railType && it.name == "<init>"
        } == true
    }?.index ?: return false
    val bindIndices = instructions.withIndex().filter { (_, instruction) ->
        (instruction.opcode == Opcode.INVOKE_VIRTUAL || instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                instruction.getReference<MethodReference>()?.definingClass == railType
    }.map { it.index }

    // A bind reads its registers, but the constructor only leaves the rail in the register of the receiver.
    val calledRegisters = bindIndices.map { instructions[it].calledRegisters() } +
            listOf(instructions[constructorIndex].calledRegisters()?.take(1))
    val insertIndices = bindIndices + (constructorIndex + 1)
    val thisRegister = createRail.implementation!!.registerCount - createRail.parameterRegisterCount() - 1

    // The fragment is copied from its parameter register, so that must not be overwritten before the last hook,
    // and a jump to the instruction after the constructor would skip the constructor.
    if (createRail.isRegisterWritten(thisRegister, 0, instructions.size) ||
        instructions[constructorIndex + 1].location.labels.isNotEmpty()
    ) {
        return false
    }

    val sites = insertIndices.mapIndexed { index, insertIndex ->
        val railRegister = calledRegisters[index]?.firstOrNull() ?: return false
        val fragmentRegister = runCatching {
            createRail.findFreeRegister(insertIndex, *calledRegisters[index]!!.toIntArray())
        }.getOrNull()

        if (railRegister > 15 || fragmentRegister == null || fragmentRegister > 15) return false
        RailOwnerSite(insertIndex, railRegister, fragmentRegister)
    }

    val assignOwner = browseClass.addPaneCallback(
        "patch_assignRailOwner",
        listOf(browseClass.type, railType),
        "V",
        3,
        """
            iget-object v0, p0, $browseEndpointField
            invoke-static { v0 }, $browseIdExtractor
            move-result-object v0
            invoke-static { p1, v0 }, $descriptor
            return-void
        """,
    )
    sites.sortedByDescending { it.insertIndex }.forEach {
        createRail.addInstructions(
            it.insertIndex,
            """
                move-object/from16 v${it.fragmentRegister}, p0
                invoke-static { v${it.fragmentRegister}, v${it.railRegister} }, $assignOwner
            """
        )
    }

    return true
}

private class RailOwnerSite(val insertIndex: Int, val railRegister: Int, val fragmentRegister: Int)

/**
 * The read of the stock rail width where the browse fragment takes the rail off the width of its container to size
 * its feed, which is found by [planBrowseRailSeedHook].
 */
class BrowseRailSeedPlan internal constructor(
    internal val method: MutableMethod,
    internal val insertIndex: Int,
    internal val widthRegister: Int,
    internal val fragmentRegister: Int,
)

/**
 * Finds the read of the dimen in the browse fragment, which is the only one in the class: the resources read the
 * dimen, and the result is taken off the width of the container. Nothing is changed.
 *
 * The method that gives the rail its width reads the same dimen, but in the rail class. This read is the one that
 * sizes the feed of the fragment before the feed has a width of its own, so it needs the width of the rail too.
 *
 * @param dimenName Name of the dimen of the stock rail width.
 * @return null if the read is not found in exactly the shape above, or the hook cannot keep the registers it needs.
 */
fun planBrowseRailSeedHook(dimenName: String): BrowseRailSeedPlan? {
    val dimenId = getResourceId(ResourceType.DIMEN, dimenName).toInt()
    if (dimenId < 0) return null

    val method = browseClassRef.get()!!.methods.singleOrNull { candidate ->
        !AccessFlags.STATIC.isSet(candidate.accessFlags) &&
                candidate.implementation?.instructions?.any { it.isDimenLiteral(dimenId) } == true
    } ?: return null
    val instructions = method.implementation!!.instructions
    val dimenIndex = instructions.indices.singleOrNull { instructions[it].isDimenLiteral(dimenId) } ?: return null

    // The dimen is read as pixels from the resources, and the result is taken off the container width.
    val dimenRegister = (instructions[dimenIndex] as OneRegisterInstruction).registerA
    val read = instructions.getOrNull(dimenIndex + 1) as? FiveRegisterInstruction ?: return null
    val readMethod = read.getReference<MethodReference>()
    if (read.opcode != Opcode.INVOKE_VIRTUAL || readMethod == null ||
        readMethod.definingClass != "Landroid/content/res/Resources;" ||
        readMethod.name != "getDimensionPixelSize" || read.registerCount != 2 || read.registerD != dimenRegister
    ) {
        return null
    }

    val move = instructions.getOrNull(dimenIndex + 2) ?: return null
    val subtract = instructions.getOrNull(dimenIndex + 3) ?: return null
    if (move.opcode != Opcode.MOVE_RESULT || move !is OneRegisterInstruction ||
        subtract.opcode != Opcode.SUB_INT_2ADDR || subtract !is TwoRegisterInstruction
    ) {
        return null
    }

    // A jump to the subtraction would skip the hook, and the fragment is copied from its parameter register.
    val widthRegister = move.registerA
    val thisRegister = method.implementation!!.registerCount - method.parameterRegisterCount() - 1
    if (subtract.registerB != widthRegister || subtract.location.labels.isNotEmpty() ||
        method.isRegisterWritten(thisRegister, 0, instructions.size)
    ) {
        return null
    }

    val fragmentRegister = runCatching { method.findFreeRegister(dimenIndex + 3, widthRegister) }.getOrNull()
    if (widthRegister > 15 || fragmentRegister == null || fragmentRegister > 15) return null

    return BrowseRailSeedPlan(method, dimenIndex + 3, widthRegister, fragmentRegister)
}

/**
 * Gives the stock rail width that the browse fragment takes off its container width to the extension method,
 * with the browse id of the fragment, and takes the width that the method returns instead.
 *
 * @param plan The read found by [planBrowseRailSeedHook].
 * @param descriptor Static extension method `(ILjava/lang/String;)I`. The id can be null.
 */
fun addBrowseRailSeedHook(plan: BrowseRailSeedPlan, descriptor: String) {
    val browseClass = browseClassRef.get()!!
    val seedWidth = browseClass.addPaneCallback(
        "patch_seedRailWidth",
        listOf("I", browseClass.type),
        "I",
        3,
        """
            iget-object v0, p1, $browseEndpointField
            invoke-static { v0 }, $browseIdExtractor
            move-result-object v0
            invoke-static { p0, v0 }, $descriptor
            move-result v0
            return v0
        """,
    )

    plan.method.addInstructions(
        plan.insertIndex,
        """
            move-object/from16 v${plan.fragmentRegister}, p0
            invoke-static { v${plan.widthRegister}, v${plan.fragmentRegister} }, $seedWidth
            move-result v${plan.widthRegister}
        """
    )
}

private fun Instruction.isDimenLiteral(dimenId: Int) =
    opcode == Opcode.CONST && (this as NarrowLiteralInstruction).narrowLiteral == dimenId

/** The registers that a call reads, which start with the receiver, or null if the instruction is not a call. */
private fun Instruction.calledRegisters(): List<Int>? = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> null
}

private fun MutableMethod.parameterRegisterCount() = parameterTypes.fold(0) { count, type ->
    count + if (type.toString() == "J" || type.toString() == "D") 2 else 1
}

/**
 * Calls the extension method with the browse fragment and its browse id, every time the fragment is handed the
 * endpoint of the page it shows, including a page that is returned to and served from cache.
 *
 * @param descriptor Static extension method `(Ljava/lang/Object;Ljava/lang/String;)V`. The id can be null.
 */
fun addBrowsePageHook(descriptor: String) {
    val browseClass = browseClassRef.get()!!
    val publishPage = browseClass.addPaneCallback(
        "patch_publishBrowsePage",
        listOf(browseClass.type),
        "V",
        3,
        """
            iget-object v0, p0, $browseEndpointField
            invoke-static { v0 }, $browseIdExtractor
            move-result-object v0
            invoke-static { p0, v0 }, $descriptor
            return-void
        """,
    )

    endpointSetterRef.get()!!.apply {
        // Inserted right after the write, so the page is published before the hooks of its id run.
        val endpointWrite = indexOfFirstInstructionOrThrow {
            opcode == Opcode.IPUT_OBJECT && getReference<FieldReference>() == browseEndpointField
        }
        addInstruction(endpointWrite + 1, "invoke-static/range { p0 .. p0 }, $publishPage")
    }
}

/**
 * Lets the extension method leave out the page background that the browse fragment draws from the response of
 * its page. The method is asked with the browse id of the fragment that draws, so a page that draws again while
 * another page is shown is still told apart. Backgrounds inside the content of a page are not changed.
 *
 * @param descriptor Static extension method `(Ljava/lang/String;)Z`, true to leave the background out.
 *                   The id can be null.
 * @return false if the browse fragment draws no page background, which is not changed.
 */
context(context: BytecodePatchContext)
fun addBrowsePageBackgroundHook(descriptor: String): Boolean {
    val browseClass = browseClassRef.get()!!
    val drawBackground = Fingerprint(
        definingClass = browseClass.type,
        returnType = "V",
        parameters = listOf("L"),
        filters = listOf(newInstance(BROWSE_BACKGROUND_BEHAVIOR_CLASS)),
    ).matchAllOrNull()?.singleOrNull()?.method ?: return false

    val isPlainPage = browseClass.addPaneCallback(
        "patch_isPlainPageBackground",
        listOf(browseClass.type),
        "Z",
        2,
        """
            iget-object v0, p0, $browseEndpointField
            invoke-static { v0 }, $browseIdExtractor
            move-result-object v0
            invoke-static { v0 }, $descriptor
            move-result v0
            return v0
        """,
    )
    drawBackground.withholdResponseIf(isPlainPage.toString())

    return true
}

/**
 * Passes null as the response to the method that draws the page background, if the fragment says so.
 * The method takes that as a page without a background, and removes the one it drew before.
 *
 * @param isPlainPage Static method that takes the fragment and returns a boolean.
 */
internal fun MutableMethod.withholdResponseIf(isPlainPage: String) {
    addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p0 }, $isPlainPage
            move-result v0
            if-eqz v0, :keep_response
            const/16 p1, 0x0
        """,
        ExternalLabel("keep_response", getInstruction(0)),
    )
}

/**
 * Calls the extension methods with the browse fragment when it starts to create its view, and with the view it
 * returns. The fragment is passed first because the register of the receiver can be reused before the return.
 *
 * @param creatingDescriptor Static extension method `(Ljava/lang/Object;)V`.
 * @param createdDescriptor Static extension method `(Landroid/view/View;)V`. The view can be null.
 */
fun addBrowseViewHook(creatingDescriptor: String, createdDescriptor: String) {
    browseCreateViewMethodRef.get()!!.apply {
        findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            addInstructionsAtControlFlowLabel(
                index,
                "invoke-static/range { v$register .. v$register }, $createdDescriptor"
            )
        }

        addInstruction(0, "invoke-static/range { p0 .. p0 }, $creatingDescriptor")
    }
}

/**
 * Calls the extension method when the search feed is shown. It is not a browse page,
 * so returning to it from a browse page does not call the hooks of [addBrowseIdHook].
 *
 * @param descriptor Static extension method with no parameters.
 */
fun addSearchResultsHook(descriptor: String) {
    searchResultsMethodRef.get()!!.addInstruction(
        0,
        "invoke-static { }, $descriptor"
    )
}

/**
 * Publishes the main pane before its view can parse cards, and follows updates only on that fragment.
 * An endpoint write alone is not navigation: a fragment can write it while stopping.
 */
context(context: BytecodePatchContext)
internal fun addBrowsePaneHooks(activePaneCallback: String, endpointCallback: String): Boolean {
    val replace = PaneFragmentReplaceFingerprint.matchAllOrNull()?.singleOrNull()?.method ?: return false
    val fragmentType = replace.parameterTypes[1].toString()
    val createView = FragmentPerformCreateViewFingerprint.matchAllOrNull()
        ?.singleOrNull { it.originalMethod.definingClass == fragmentType }?.method ?: return false
    val containerId = getResourceId(ResourceType.ID, "pane_fragment_container")
    if (containerId < 0L || replace.implementation!!.registerCount > 16 ||
        createView.implementation!!.registerCount > 16
    ) {
        return false
    }

    val arguments = Fingerprint(
        definingClass = fragmentType,
        returnType = "V",
        parameters = listOf("Landroid/os/Bundle;"),
        filters = listOf(
            string("Fragment already added and state has been saved"),
            fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = "this", type = "Landroid/os/Bundle;"),
        ),
    ).matchAllOrNull()?.singleOrNull()?.let { match ->
        match.method.getInstruction<ReferenceInstruction>(match.instructionMatches.last().index)
            .getReference<FieldReference>()
    } ?: return false

    val readLaunchEndpoint = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
        returnType = browseEndpointField.type,
        parameters = listOf("Landroid/os/Bundle;"),
        filters = listOf(string("navigation_endpoint")),
    ).matchAllOrNull()?.singleOrNull()?.originalMethod ?: return false

    val browseClass = BrowseFragmentOnCreateViewFingerprint.classDef
    val browseType = browseClass.type
    val readId = browseClass.addPaneCallback(
        "patch_readChannelNamesBrowseId",
        listOf(browseType),
        "Ljava/lang/String;",
        3,
        """
            iget-object v0, p0, $browseEndpointField
            invoke-static { v0 }, $browseIdExtractor
            move-result-object v0
            if-eqz v0, :read_launch
            invoke-virtual { v0 }, Ljava/lang/String;->isEmpty()Z
            move-result v1
            if-eqz v1, :return_id
            :read_launch
            iget-object v0, p0, $arguments
            if-eqz v0, :no_id
            invoke-static { v0 }, $readLaunchEndpoint
            move-result-object v0
            invoke-static { v0 }, $browseIdExtractor
            move-result-object v0
            :return_id
            return-object v0
            :no_id
            const/4 v0, 0x0
            return-object v0
        """,
    )
    val activate = browseClass.addPaneCallback(
        "patch_activateChannelNamesPane",
        listOf("I", fragmentType, "Z"),
        "V",
        4,
        """
            const v0, $containerId
            if-ne p0, v0, :return
            instance-of v0, p1, $browseType
            if-eqz v0, :not_browse
            check-cast p1, $browseType
            invoke-static { p1 }, $readId
            move-result-object v0
            invoke-static { p1, v0, p2 }, $activePaneCallback
            return-void
            :not_browse
            const/4 p1, 0x0
            const/4 v0, 0x0
            invoke-static { p1, v0, p2 }, $activePaneCallback
            :return
            return-void
        """,
    )
    val update = browseClass.addPaneCallback(
        "patch_updateChannelNamesPane",
        listOf(browseType),
        "V",
        2,
        """
            invoke-static { p0 }, $readId
            move-result-object v0
            invoke-static { p0, v0 }, $endpointCallback
            return-void
        """,
    )
    replace.addInstructions(
        0,
        """
            const/4 v0, 0x0
            invoke-static { p1, p2, v0 }, $activate
        """,
    )
    createView.addInstructionsWithLabels(
        0,
        """
            if-eqz p2, :native_create_view
            invoke-virtual { p2 }, Landroid/view/View;->getId()I
            move-result v0
            const/4 v1, 0x1
            invoke-static { v0, p0, v1 }, $activate
        """,
        ExternalLabel("native_create_view", createView.getInstruction(0)),
    )
    endpointSetterRef.get()!!.apply {
        // Inserted right after the write, so the pane is updated before the hooks of its id run.
        val endpointWrite = indexOfFirstInstructionOrThrow {
            opcode == Opcode.IPUT_OBJECT && getReference<FieldReference>() == browseEndpointField
        }
        addInstruction(endpointWrite + 1, "invoke-static/range { p0 .. p0 }, $update")
    }
    return true
}

/**
 * Passes the endpoint of every page to the helper, right after the fragment writes it. This needs no register
 * of its own: other hooks that read the receiver or the endpoint there can leave the method without a free one.
 *
 * @param publish Static method that takes the endpoint.
 */
internal fun MutableMethod.publishEndpointAfterWrite(endpointField: FieldReference, publish: String) {
    val endpointWrite = indexOfFirstInstructionOrThrow {
        opcode == Opcode.IPUT_OBJECT && getReference<FieldReference>() == endpointField
    }
    addInstruction(endpointWrite + 1, "invoke-static/range { p1 .. p1 }, $publish")
}

private fun MutableClass.addPaneCallback(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    instructions: String,
): MutableMethod =
    ImmutableMethod(
        type,
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable().also {
        it.addInstructions(0, instructions)
        methods.add(it)
    }

internal val browseIdHookPatch = bytecodePatch(description = "Hooks the browse id of the page that is shown.") {
    dependsOn(sharedExtensionPatch)

    execute {
        BrowseFragmentOnCreateViewFingerprint.let {
            browseClassRef = WeakReference(it.classDef)
            browseCreateViewMethodRef = WeakReference(it.method)

            it.method.apply {
                // The endpoint of the page is read just before it is checked for browse data.
                val endpointIndex = it.instructionMatches[1].index
                val endpointField = getInstruction<ReferenceInstruction>(endpointIndex)
                    .getReference<FieldReference>()!!
                browseEndpointField = endpointField

                // Browse data is an extension of the endpoint, and reading it starts with that field.
                val browseDataExtensionIndex = indexOfFirstInstructionOrThrow(
                    endpointIndex, Opcode.SGET_OBJECT
                )
                val browseDataExtensionField = getInstruction<ReferenceInstruction>(browseDataExtensionIndex)
                    .getReference<FieldReference>()!!

                // Browse id is returned unchanged, or null when the endpoint has no browse data.
                // Other string extractors use the same extension, but normalize empty strings to null.
                val browseIdMethod = Fingerprint(
                    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
                    returnType = "Ljava/lang/String;",
                    parameters = listOf(endpointField.type),
                    filters = listOf(
                        fieldAccess(opcode = Opcode.SGET_OBJECT, reference = browseDataExtensionField),
                        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;"),
                        literal(0L, location = MatchAfterWithin(2)),
                        opcode(Opcode.RETURN_OBJECT, location = MatchAfterImmediately())
                    )
                ).matchAll(1..2).first().method
                browseIdExtractor = browseIdMethod

                // The fragment is handed the endpoint of every page it shows, including a page that
                // is returned to and served from cache, which makes no browse request to read.
                val setEndpoint = Fingerprint(
                    definingClass = definingClass,
                    returnType = "V",
                    parameters = listOf(endpointField.type),
                    filters = listOf(
                        fieldAccess(opcode = Opcode.IPUT_OBJECT, reference = endpointField)
                    )
                ).method
                val publishBrowseId = it.classDef.addPaneCallback(
                    "patch_publishBrowseId",
                    listOf(endpointField.type),
                    "V",
                    2,
                    browseIdHelperSmali(browseIdMethod.toString()),
                )
                setEndpoint.publishEndpointAfterWrite(endpointField, publishBrowseId.toString())

                endpointSetterRef = WeakReference(setEndpoint)
                browseIdMethodRef = WeakReference(publishBrowseId)
            }
        }

        searchResultsMethodRef = WeakReference(SearchResultsFragmentOnCreateViewFingerprint.method)
    }
}

