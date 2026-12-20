package app.bin0culars.patches.reddit.layout.quickbuttons

import app.bin0culars.patches.reddit.misc.downloadall.LaunchDownloadActionFingerprint
import app.bin0culars.patches.reddit.misc.downloadall.ShareSheetLoadLinkFingerprint
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.POSTS_BUTTONS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.POSTS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val DOWNLOAD_MEDIA_CLASS =
    "Lcom/reddit/sharing/actions/handler/ActionsScreenShareActionHandler\$downloadMedia\$1;"
private const val ACTIONS_VIEW_MODEL_CLASS = "Lcom/reddit/sharing/actions/ActionsViewModel;"
private const val ACTIONS_STATE_CLASS = "Lcom/reddit/sharing/actions/d;"
private const val ICON_ENUM_TYPE = "Lcom/reddit/ui/compose/icons/IconEnum;"

internal fun paramWidth(type: String): Int = when (type) {
    "J", "D" -> 2
    else -> 1
}

private fun findSlotField(buttonTag: String): FieldReference {
    val clinit = ActionBarSlotsFingerprint.method
    val instrs = clinit.instructions
    val stringIndex = instrs.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == buttonTag
    }
    if (stringIndex < 0) {
        throw PatchException("Could not find $buttonTag in ${clinit.definingClass}")
    }
    for (i in stringIndex + 1 until instrs.size) {
        val inst = instrs[i]
        if (inst.opcode == Opcode.SPUT_OBJECT) {
            val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference
            if (ref != null) {
                return ref
            }
        }
    }
    throw PatchException("Could not find SPUT_OBJECT after $buttonTag in ${clinit.definingClass}")
}

private fun findRepostParamIndex(paramTypes: List<String>, actionType: String): Int? {
    var runLength = 0
    for (i in paramTypes.indices) {
        if (paramTypes[i] == actionType) {
            runLength++
        } else {
            if (runLength >= 3) {
                return i - 3
            }
            runLength = 0
        }
    }
    return if (runLength >= 3) paramTypes.size - 3 else null
}

private fun patchActionParams(slotsClass: MutableClass, actionType: String) {
    var matchedCount = 0
    for (method in slotsClass.methods) {
        val paramTypes = method.parameterTypes.map { it.toString() }
        val repostIndex = findRepostParamIndex(paramTypes, actionType) ?: continue
        val impl = method.implementation
            ?: throw PatchException("Matched action-row method ${method.name} has no implementation")
        val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
        val totalParamRegs = (if (isStatic) 0 else 1) + paramTypes.sumOf(::paramWidth)
        val firstParamReg = impl.registerCount - totalParamRegs + (if (isStatic) 0 else 1)
        val r = firstParamReg + paramTypes.take(repostIndex).sumOf(::paramWidth)
        // Second slot runs first so it sees the original repost action before slot 1 overwrites v$r.
        method.addInstructions(
            0,
            """
                invoke-static/range { v$r .. v${r + 1} }, $EXTENSION_CLASS->secondSlot(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v${r + 1}
                check-cast v${r + 1}, $actionType
                invoke-static/range { v$r .. v${r + 1} }, $EXTENSION_CLASS->firstSlot(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$r
                check-cast v$r, $actionType
            """.trimIndent(),
        )
        matchedCount++
    }
    if (matchedCount == 0) {
        throw PatchException("No action-row methods matched in ${slotsClass.type}")
    }
}

private fun hookShareSheetViewModel() {
    val vmClass = mutableClassDefBy(ACTIONS_VIEW_MODEL_CLASS)
    val ctor = vmClass.methods.firstOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.any { it.toString() == ACTIONS_STATE_CLASS }
    } ?: vmClass.methods.firstOrNull { it.name == "<init>" }
        ?: throw PatchException("Could not find <init> in $ACTIONS_VIEW_MODEL_CLASS")
    val lastReturnIndex = ctor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (lastReturnIndex < 0) {
        throw PatchException("Could not find return-void in $ACTIONS_VIEW_MODEL_CLASS-><init>")
    }
    val callSmali = if (ctor.p0Register > 15) {
        "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onShareSheetViewModel(Ljava/lang/Object;)V"
    } else {
        "invoke-static { p0 }, $EXTENSION_CLASS->onShareSheetViewModel(Ljava/lang/Object;)V"
    }
    ctor.addInstructions(lastReturnIndex, callSmali)
}

internal fun fillBridge(
    name: String,
    locals: Int,
    smali: String,
    extensionClass: String = EXTENSION_CLASS,
) {
    val extClass = mutableClassDefBy(extensionClass)
    val stub = extClass.methods.firstOrNull { it.name == name }
        ?: throw PatchException("Could not find bridge stub $name in $extensionClass")
    val paramRegisters = stub.parameterTypes.sumOf { paramWidth(it.toString()) }
    val params = stub.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) }
    val replacement = ImmutableMethod(
        stub.definingClass,
        stub.name,
        params,
        stub.returnType,
        stub.accessFlags,
        null,
        null,
        MutableMethodImplementation(paramRegisters + locals),
    ).toMutable().apply {
        addInstructionsWithLabels(0, smali.trimIndent())
    }
    extClass.methods.remove(stub)
    extClass.methods.add(replacement)
}

private fun isObjectHashCode(inst: Instruction): Boolean {
    val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
    return inst.opcode == Opcode.INVOKE_VIRTUAL &&
        ref?.let {
            it.definingClass == "Ljava/lang/Object;" &&
                it.name == "hashCode" &&
                it.parameterTypes.isEmpty()
        } == true
}

private fun sheetItemId(method: Method, resName: String): FieldReference {
    val resId = resourceId(ResourceType.STRING, resName).toInt()
    val instrs = method.instructions.toList()
    val constIndex = instrs.indexOfFirst {
        it is NarrowLiteralInstruction && it.narrowLiteral == resId
    }
    val found = if (constIndex >= 0) {
        val endIndex = minOf(constIndex + 15, instrs.size - 2)
        (constIndex + 1..endIndex).firstNotNullOfOrNull { i ->
            val inst = instrs[i]
            val fieldRef = (inst as? ReferenceInstruction)?.reference as? FieldReference
            fieldRef?.takeIf {
                inst.opcode == Opcode.SGET_OBJECT &&
                    it.type != ICON_ENUM_TYPE &&
                    isObjectHashCode(instrs[i + 1])
            }
        }
    } else {
        null
    }
    return found ?: throw PatchException("Could not find sheet item ID for $resName in ${method.definingClass}->${method.name}")
}

private fun fillSheetIdBridge(
    bridgeName: String,
    method: Method,
    resName: String,
) {
    val field = sheetItemId(method, resName)
    fillBridge(
        bridgeName,
        locals = 1,
        """
            sget-object v0, ${field.definingClass}->${field.name}:${field.type}
            invoke-virtual { v0 }, Ljava/lang/Object;->hashCode()I
            move-result v0
            return v0
        """,
    )
}

@Suppress("unused")
val quickButtonsPatch =
    patch(
        name = "Post quick buttons",
        description = "Adds options to choose the two buttons on the right of the bar under posts (Repost, Share, Download, Copy link, Copy text, Award, Save, Follow post, Hide) or hide them. Set them in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.POSTS)
        dependsOn(binocularsModsSettingsPatch, feedMenuActionPatch)
        extendWith("extensions/extension.mpe")

        execute {
            val choices = listOf(
                BinocularsModsChoice("none", "None (hide)"),
                BinocularsModsChoice("repost", "Repost"),
                BinocularsModsChoice("share", "Share"),
                BinocularsModsChoice("download", "Download"),
                BinocularsModsChoice("copy_link", "Copy link"),
                BinocularsModsChoice("copy_text", "Copy text"),
                BinocularsModsChoice("award", "Award"),
                BinocularsModsChoice("save", "Save"),
                BinocularsModsChoice("follow", "Follow post"),
                BinocularsModsChoice("hide", "Hide"),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "quick_button_1",
                    section = POSTS,
                    title = "First quick button",
                    summary = "The button left of Share in the bar under posts. None hides it. Other actions run the matching Share or ⋮ menu action.",
                    aiHint = "Replace or hide the left shortcut slot under every post, such as Repost",
                    choices = choices,
                    defaultChoice = "repost",
                    group = POSTS_BUTTONS,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "quick_button_2",
                    section = POSTS,
                    title = "Second quick button",
                    summary = "The right-most button in the bar under posts. None hides it.",
                    aiHint = "Replace or hide the far-right shortcut slot under every post, such as Share",
                    choices = choices,
                    defaultChoice = "share",
                    group = POSTS_BUTTONS,
                ),
            )

            val actionType = ActionBarActionToStringFingerprint.classDef.type
            val slotsClass = mutableClassDefBy(ActionBarSlotsFingerprint.classDef)
            val repostSlotField = findSlotField("actionBar_repost_button")
            val shareSlotField = findSlotField("actionBar_share_button")

            patchActionParams(slotsClass, actionType)
            patchQuickButtonIcons(slotsClass, repostSlotField, shareSlotField)
            hookShareSheetViewModel()

            val clickEventType = ActionItemClickedToStringFingerprint.classDef.type
            fillBridge(
                "clickEvent",
                locals = 1,
                """
                    new-instance v0, $clickEventType
                    check-cast p0, Lcom/reddit/sharing/actions/ActionItem;
                    invoke-direct { v0, p0 }, $clickEventType-><init>(Lcom/reddit/sharing/actions/ActionItem;)V
                    return-object v0
                """,
            )

            val continuationClass = ShareSheetLoadLinkFingerprint.classDef
            val this0Field = continuationClass.fields.firstOrNull { it.name == "this\$0" }
                ?: throw PatchException("Could not find this\$0 field in ${continuationClass.type}")
            val eventHandlerType = this0Field.type

            val launchMethod = LaunchDownloadActionFingerprint.method
            val shareActionHandlerType = launchMethod.definingClass
            val shareActionHandlerField = classDefBy(eventHandlerType).fields.firstOrNull {
                it.type == shareActionHandlerType
            } ?: throw PatchException("Could not find $shareActionHandlerType field in $eventHandlerType")

            val downloadMediaClass = mutableClassDefBy(DOWNLOAD_MEDIA_CLASS)
            downloadMediaClass.accessFlags = downloadMediaClass.accessFlags or AccessFlags.PUBLIC.value
            val downloadMediaCtor = downloadMediaClass.methods.firstOrNull { method ->
                method.name == "<init>" &&
                    method.parameterTypes.size in 2..3 &&
                    method.parameterTypes[0].toString() == shareActionHandlerType
            } ?: throw PatchException("Could not find <init> in $DOWNLOAD_MEDIA_CLASS")
            val ctorParams = downloadMediaCtor.parameterTypes.joinToString("") { it.toString() }
            val ctorArgs = (listOf("v0", "p0") + List(downloadMediaCtor.parameterTypes.size - 1) { "v1" })
                .joinToString(", ")

            fillBridge(
                "launchDownload",
                locals = 2,
                """
                    if-eqz p0, :done
                    check-cast p0, $eventHandlerType
                    iget-object p0, p0, $eventHandlerType->${shareActionHandlerField.name}:$shareActionHandlerType
                    if-eqz p0, :done
                    new-instance v0, $DOWNLOAD_MEDIA_CLASS
                    const/4 v1, 0x0
                    invoke-direct { $ctorArgs }, $DOWNLOAD_MEDIA_CLASS-><init>($ctorParams)V
                    invoke-virtual { p0, v0 }, $shareActionHandlerType->${launchMethod.name}(Lkotlin/jvm/functions/Function1;)V
                    :done
                    return-void
                """,
            )

            val loadLinkMethod = ShareSheetLoadLinkFingerprint.method
            val copyLinkMethod = CopyLinkSheetItemFingerprint.method
            fillSheetIdBridge("copyLinkId", copyLinkMethod, "label_copy_link_v2")
            fillSheetIdBridge("copyTextId", loadLinkMethod, "label_copy_text")
            fillSheetIdBridge("awardId", loadLinkMethod, "label_overflow_award_post")
            fillSheetIdBridge("downloadId", loadLinkMethod, "label_download_media")

            val (unitSgetIndex, unitField) = findUnitReturn(loadLinkMethod)
            loadLinkMethod.addInstructions(
                unitSgetIndex + 1,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onShareSheetLinkLoaded(Ljava/lang/Object;)V",
            )

            patchOverflowQuickButtons(unitField)
        }
    }
