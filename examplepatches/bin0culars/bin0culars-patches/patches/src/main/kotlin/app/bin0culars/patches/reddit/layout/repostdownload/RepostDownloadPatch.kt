package app.bin0culars.patches.reddit.layout.repostdownload

import app.bin0culars.patches.reddit.misc.downloadall.LaunchDownloadActionFingerprint
import app.bin0culars.patches.reddit.misc.downloadall.ShareSheetLoadLinkFingerprint
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.POSTS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val DOWNLOAD_MEDIA_CLASS =
    "Lcom/reddit/sharing/actions/handler/ActionsScreenShareActionHandler\$downloadMedia\$1;"

private fun paramWidth(type: String): Int = when (type) {
    "J", "D" -> 2
    else -> 1
}

private fun findRepostSlotField(): FieldReference {
    val clinit = ActionBarSlotsFingerprint.method
    val matchIndex = ActionBarSlotsFingerprint.instructionMatches.first().index
    val instrs = clinit.instructions
    for (i in matchIndex + 1 until instrs.size) {
        val inst = instrs[i]
        if (inst.opcode == Opcode.SPUT_OBJECT) {
            val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference
            if (ref != null) {
                return ref
            }
        }
    }
    throw PatchException("Could not find SPUT_OBJECT after actionBar_repost_button in ${clinit.definingClass}")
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
        method.addInstructions(
            0,
            """
                invoke-static/range { v$r .. v${r + 1} }, $EXTENSION_CLASS->downloadAction(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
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

private fun fillBridge(name: String, locals: Int, smali: String) {
    val extClass = mutableClassDefBy(EXTENSION_CLASS)
    val stub = extClass.methods.firstOrNull { it.name == name }
        ?: throw PatchException("Could not find bridge stub $name in $EXTENSION_CLASS")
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

@Suppress("unused")
val repostDownloadPatch =
    patch(
        name = "Repost button downloads",
        description = "Adds an option to turn the Repost button under posts into a one-tap Download button. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "repost_button_download",
                    section = POSTS,
                    title = "Turn Repost button into Download",
                    summary = "The Repost button under posts downloads the post's image, video or gallery in one tap. Repost is still in the Share menu.",
                    default = false,
                ),
            )

            val actionType = ActionBarActionToStringFingerprint.classDef.type
            val slotsClass = mutableClassDefBy(ActionBarSlotsFingerprint.classDef)
            val repostSlotField = findRepostSlotField()
            val iconField = DownloadIconFingerprint.instructionMatches.first().fieldReference
            val iconType = iconField.type

            patchActionParams(slotsClass, actionType)
            patchRepostIcons(slotsClass, repostSlotField, iconType)

            fillBridge(
                "downloadIcon",
                locals = 1,
                """
                    sget-object v0, ${iconField.definingClass}->${iconField.name}:${iconField.type}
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
            val loadLinkInstrs = loadLinkMethod.instructions
            val unitReturnIndex = (loadLinkInstrs.size - 2 downTo 0).firstOrNull { i ->
                val sget = loadLinkInstrs[i]
                val ret = loadLinkInstrs[i + 1]
                sget.opcode == Opcode.SGET_OBJECT &&
                    ret.opcode == Opcode.RETURN_OBJECT &&
                    ((sget as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == "Lkotlin/Unit;" &&
                    (sget as OneRegisterInstruction).registerA == (ret as OneRegisterInstruction).registerA
            }?.plus(1) ?: throw PatchException(
                "Could not find Unit return in ${loadLinkMethod.definingClass}->${loadLinkMethod.name}",
            )
            loadLinkMethod.addInstructions(
                unitReturnIndex,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onShareSheetLinkLoaded(Ljava/lang/Object;)V",
            )
        }
    }
