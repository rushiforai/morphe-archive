package app.kidsfilter.patches.allowlist

import app.kidsfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_KIDS
import app.kidsfilter.patches.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val GATE_ACTIVITY = "app.kidsfilter.extension.GateActivity"
private const val BACKUP_ACTIVITY = "app.kidsfilter.extension.BackupActivity"

private const val PREFERENCE_CLASS = "Landroidx/preference/Preference;"
private const val PREFERENCE_SCREEN_CLASS = "Landroidx/preference/PreferenceScreen;"

private fun FieldReference.toSmali() = "$definingClass->$name:$type"

private fun MethodReference.toSmali() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.stringRef() =
    ((this as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Method.firstCheckCastType(): String {
    val type = instructions.firstOrNull { it.opcode == Opcode.CHECK_CAST }
        ?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
        ?: throw PatchException("No check-cast in $definingClass->$name")
    if (type.startsWith("Ljava/") || type.startsWith("Landroid/")) {
        throw PatchException("Unexpected renderer type $type in $definingClass->$name")
    }
    return type
}

/** "Lxhh;" -> "xhh", "La/b/C;" -> "a.b.C" (Class.getName format). */
private fun String.toJavaClassName() = substring(1, length - 1).replace('/', '.')

private fun Instruction.writesRegister(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = when (this) {
        is OneRegisterInstruction -> registerA
        is TwoRegisterInstruction -> registerA
        else -> return false
    }
    return written == register || (opcode.setsWideRegister() && written + 1 == register)
}

/**
 * Declares the transparent proxy activity that runs the app's parental gate and receives its
 * result (see the extension GateActivity), and the one that saves and loads the allow-list
 * (BackupActivity).
 */
internal val gateActivityManifestPatch = patch(
    description = "Declares the parental gate proxy activity used by the channel allow-list.",
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            listOf(GATE_ACTIVITY, BACKUP_ACTIVITY).forEach { name -> application.appendChild("activity") {
                setAttribute("android:name", name)
                setAttribute("android:exported", "false")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                setAttribute(
                    "android:configChanges",
                    "keyboard|keyboardHidden|orientation|screenLayout|screenSize|smallestScreenSize|uiMode",
                )
            } }
        }
    }
}

@Suppress("unused")
val channelAllowListPatch = patch(
    name = "Channel allow-list",
    description = "Only shows and plays videos from channels a parent has allowed. " +
        "Adds an \"Allow this channel\" button and an \"Allowed channels\" settings entry, " +
        "both protected by the app's parental gate.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)

    dependsOn(gateActivityManifestPatch, extensionPatch)

    execute {
        // region Extension init.

        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->init(Landroid/app/Activity;)V",
        )

        // endregion

        // region Tell the extension which proto classes are video / channel tiles.

        val videoTileType = VideoTilePresenterBindFingerprint.originalMethod.firstCheckCastType()
        val channelTileType = ChannelTilePresenterBindFingerprint.originalMethod.firstCheckCastType()
        if (videoTileType == channelTileType) {
            throw PatchException("Video and channel tile renderer types are identical: $videoTileType")
        }

        ExtensionVideoTileClassFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "${videoTileType.toJavaClassName()}"
                return-object v0
            """,
        )
        ExtensionChannelTileClassFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "${channelTileType.toJavaClassName()}"
                return-object v0
            """,
        )

        // endregion

        // region Playback gate: player request builder (p1 = videoId).

        PlayerRequestBuilderFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->onPlayerRequest(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """,
        )

        // endregion

        // region Playback gate: player response, before the player sees it.

        PlayerResponseCallbackFingerprint.method.apply {
            val cast = getInstruction(0) as? ReferenceInstruction
            val playerResponseType = (cast?.reference as? TypeReference)?.type
                ?: throw PatchException("Player response callback does not start with a check-cast")

            // VideoDetails field of the PlayerResponse: the only PlayerResponse object field the
            // watch-screen channel binder reads (it then reads channelId/author from it).
            val videoDetailsField = WatchChannelBindFingerprint.originalMethod.instructions
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .mapNotNull { it.fieldRef() }
                .filter { it.definingClass == playerResponseType }
                .map { it.toSmali() }
                .distinct()
                .singleOrNull()
                ?: throw PatchException("Could not resolve the VideoDetails field of $playerResponseType")

            // The empty response: the player shows its normal error for it.
            val defaultInstance = classDefBy(playerResponseType).staticFields
                .singleOrNull { it.type == playerResponseType }
                ?: throw PatchException("Could not resolve the default instance of $playerResponseType")

            if (implementation!!.registerCount - 2 < 1) {
                throw PatchException("No free register in the player response callback")
            }

            addInstructionsWithLabels(
                1,
                """
                    iget-object v0, p1, $videoDetailsField
                    invoke-static { v0 }, $EXTENSION_CLASS->onPlayerResponse(Ljava/lang/Object;)Z
                    move-result v0
                    if-nez v0, :allowed
                    sget-object p1, $playerResponseType->${defaultInstance.name}:$playerResponseType
                """,
                ExternalLabel("allowed", getInstruction(1)),
            )
        }

        // endregion

        // region Autoplay: the descriptor a player request is built from (rri.b).

        PlayerRequestBuilderFingerprint.originalMethod.let { builder ->
            val fromDescriptor = mutableClassDefBy(builder.definingClass).methods.single { method ->
                method.parameterTypes.size < builder.parameterTypes.size &&
                    method.returnType == builder.returnType &&
                    method.implementation?.instructions?.any { instruction ->
                        instruction.methodRef()?.let {
                            it.definingClass == builder.definingClass && it.name == builder.name &&
                                it.parameterTypes.size == builder.parameterTypes.size
                        } == true
                    } == true &&
                    // The overload that reads its video id out of the first parameter.
                    method.parameterTypes.first().toString() != "Ljava/lang/String;"
            }
            val descriptorType = fromDescriptor.parameterTypes.first().toString()
            val fields = fromDescriptor.instructions
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .mapNotNull { it.fieldRef() }
            val protoField = fields.firstOrNull { it.definingClass == descriptorType }
                ?: throw PatchException("Could not resolve the descriptor proto field")
            val videoIdField = fields.firstOrNull {
                it.definingClass == protoField.type && it.type == "Ljava/lang/String;"
            } ?: throw PatchException("Could not resolve the descriptor video id field")

            fromDescriptor.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onPlaybackStart(Ljava/lang/Object;)V",
            )
            ExtensionDescriptorMembersFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "${protoField.name}|${videoIdField.name}"
                    return-object v0
                """,
            )
        }

        // endregion

        // region Channel feed: capture the browse service that can fetch channel pages.

        BrowseRequestFingerprint.originalMethod.let { logFields ->
            val requestType = logFields.definingClass
            val instructions = logFields.instructions.toList()
            val nameIndex = instructions.indexOfFirst { it.stringRef() == "browseId" }
            val browseIdField = instructions.drop(nameIndex)
                .mapNotNull { it.fieldRef() }
                .firstOrNull { it.definingClass == requestType && it.type == "Ljava/lang/String;" }
                ?: throw PatchException("Could not resolve the browseId field of $requestType")

            // The service: the class with a private (x, identity, String) request factory.
            var serviceType: String? = null
            classDefForEach { classDef ->
                if (classDef.methods.any {
                        it.returnType == requestType && it.parameterTypes.size == 3 &&
                            it.parameterTypes[2].toString() == "Ljava/lang/String;"
                    }
                ) {
                    serviceType = classDef.type
                }
            }
            val service = mutableClassDefBy(
                serviceType ?: throw PatchException("Could not find the browse service"),
            )
            val factory = service.methods.single {
                it.returnType == requestType && it.parameterTypes.size == 3 &&
                    it.parameterTypes[2].toString() == "Ljava/lang/String;"
            }
            val identityType = factory.parameterTypes[1].toString()
            val create = service.methods.single {
                it.returnType == requestType && it.parameterTypes.map(CharSequence::toString) == listOf(identityType)
            }
            // Two senders; the wrapper the app calls is the shorter one.
            val send = service.methods.filter {
                it.parameterTypes.map(CharSequence::toString) == listOf(requestType, "Ljava/util/concurrent/Executor;") &&
                    it.returnType.endsWith("ListenableFuture;")
            }.minByOrNull { it.implementation!!.instructions.count() }
                ?: throw PatchException("Could not find the browse send method")

            if (factory.implementation!!.registerCount > 14) {
                throw PatchException("Browse request factory registers out of range")
            }
            factory.addInstructions(
                0,
                "invoke-static { p0, p2 }, $EXTENSION_CLASS->onBrowseRequest(Ljava/lang/Object;Ljava/lang/Object;)V",
            )

            ExtensionBrowseMembersFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "${create.name}|${send.name}|${browseIdField.name}"
                    return-object v0
                """,
            )
        }

        // endregion

        // region Feed filtering.

        RecyclerTileAdapterIsSupportedItemFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->isTileAllowed(Ljava/lang/Object;)Z
                    move-result v0
                    if-nez v0, :allowed
                    return v0
                """,
                ExternalLabel("allowed", getInstruction(0)),
            )
        }

        SectionControllerAddAllFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_CLASS->filterSectionItems(Ljava/lang/Object;Ljava/util/Collection;)Ljava/util/Collection;
                move-result-object p1
            """,
        )

        // The extension adds the allowed channels' videos through the same bulk insert.
        SectionControllerAddAllFingerprint.method.let { addAll ->
            ExtensionListAddAllFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "${addAll.definingClass.toJavaClassName()}|${addAll.name}"
                    return-object v0
                """,
            )
        }

        // "Up next": add allowed channels' videos to the list the watch screen gives its row.
        RecyclerTileAdapterIsSupportedItemFingerprint.originalMethod.definingClass.let { adapter ->
            var caller: Pair<String, String>? = null
            fun Instruction.callsAdapter(parameters: List<String>) = methodRef()?.let { ref ->
                ref.definingClass == adapter && ref.parameterTypes.map(CharSequence::toString) == parameters
            } == true
            val compare = listOf("Ljava/util/List;")
            val insert = listOf("Ljava/util/List;", "I")
            classDefForEach { classDef ->
                if (classDef.type == adapter) return@classDefForEach
                classDef.methods.forEach { method ->
                    val body = method.implementation?.instructions ?: return@forEach
                    if (body.any { it.callsAdapter(compare) } && body.any { it.callsAdapter(insert) }) {
                        if (caller != null) throw PatchException("Several up next callers")
                        caller = classDef.type to method.name
                    }
                }
            }
            val (type, name) = caller ?: throw PatchException("Could not find the up next caller")
            val method = mutableClassDefBy(type).methods.single {
                it.name == name && it.implementation?.instructions?.any { i -> i.callsAdapter(insert) } == true
            }
            // Last call first, so earlier indexes stay valid.
            method.instructions.withIndex()
                .filter { (_, i) -> i.callsAdapter(compare) || i.callsAdapter(insert) }
                .map { it.index to (it.value as FiveRegisterInstruction).registerD }
                .sortedByDescending { it.first }
                .forEach { (index, register) ->
                    method.addInstructions(
                        index,
                        """
                            invoke-static { v$register }, $EXTENSION_CLASS->extendUpNext(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$register
                        """,
                    )
                }
        }

        // Do not keep requesting pages when filtering leaves nothing to show.
        val continuationMethod = SectionControllerContinuationFingerprint.methodOrNull
            ?: SectionControllerContinuationPutFingerprint.method.also {
                val controllerType = SectionControllerAddAllFingerprint.originalMethod.definingClass
                if (it.definingClass != classDefBy(controllerType).superclass) {
                    throw PatchException("Unexpected continuation request class ${it.definingClass}")
                }
            }
        continuationMethod.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->shouldStopPaging(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :load
                    return-void
                """,
                ExternalLabel("load", getInstruction(0)),
            )
        }

        SectionControllerAddFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->isSectionItemAllowed(Ljava/lang/Object;)Z
                    move-result v0
                    if-nez v0, :allowed
                    return-void
                """,
                ExternalLabel("allowed", getInstruction(0)),
            )
        }

        // endregion

        // region "Allow this channel" button: watch screen.

        WatchCurationBinderCtorFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            // The last store before return saves the channel curation button (found by
            // parent_curation_header_button and check-cast) in an Object field of the merged class.
            val store = getInstruction(returnIndex - 1)
            if (store.opcode != Opcode.IPUT_OBJECT) {
                throw PatchException("Unexpected watch binder constructor layout")
            }
            val buttonRegister = (store as TwoRegisterInstruction).registerA
            val castToButton = instructions.any { instruction ->
                instruction.opcode == Opcode.CHECK_CAST &&
                    (instruction as OneRegisterInstruction).registerA == buttonRegister &&
                    ((instruction as ReferenceInstruction).reference as TypeReference).type ==
                    "Lcom/google/android/apps/youtube/kids/ui/ParentCurationButton;"
            }
            if (!castToButton) {
                throw PatchException("Watch binder button register v$buttonRegister is not a ParentCurationButton")
            }
            addInstruction(
                returnIndex,
                "invoke-static { p7, v$buttonRegister }, $EXTENSION_CLASS->onWatchViewCreated(" +
                    "Landroid/view/View;Landroid/view/View;)V",
            )
        }

        // endregion

        // region "Allow this channel" button: channel page header.

        C4HeaderBindFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val headerType = fingerprint.originalMethod.parameterTypes.first().toString()
            val literalIndex = fingerprint.instructionMatches.first().index

            fun stringFieldOfHeader(instruction: Instruction) = instruction.fieldRef()?.takeIf {
                instruction.opcode == Opcode.IGET_OBJECT &&
                    it.definingClass == headerType && it.type == "Ljava/lang/String;"
            }

            // Channel id: the header String field passed as ButtonInfo.channelId (read right
            // before the button text literal).
            val channelIdField = (literalIndex downTo 0).firstNotNullOfOrNull {
                stringFieldOfHeader(method.getInstruction(it))
            } ?: throw PatchException("Could not resolve the C4 header channel id field")
            // Channel title: first header String field read (set on the title TextView).
            val titleField = method.instructions.firstNotNullOfOrNull { stringFieldOfHeader(it) }
                ?: throw PatchException("Could not resolve the C4 header title field")
            val rowField = fingerprint.originalClassDef.fields
                .singleOrNull { it.type == "Landroid/widget/LinearLayout;" }
                ?: throw PatchException("Could not resolve the C4 header button row field")

            // Locals are free at method entry (the original code writes them before reading).
            method.addInstructions(
                0,
                """
                    move-object/from16 v0, p1
                    iget-object v1, v0, ${channelIdField.toSmali()}
                    iget-object v2, v0, ${titleField.toSmali()}
                    move-object/from16 v3, p0
                    iget-object v3, v3, ${rowField.toSmali()}
                    invoke-static { v3, v1, v2 }, $EXTENSION_CLASS->onChannelHeaderBound(Landroid/view/View;Ljava/lang/String;Ljava/lang/String;)V
                """,
            )
        }

        // endregion

        // region Play services: don't crash when Google Play services rejects the re-signed app.

        // The GMS client service-broker call (BaseGmsClient.getRemoteService, hjz.x) rethrows
        // SecurityException ("PackageVerificationRslt: not allowed") on the client's handler
        // thread, which kills the app. Route it to the existing RemoteException handler, which
        // logs and reports a failed connection (l(8, null, null, id)) to the client instead.
        GmsClientGetServiceFingerprint.method.apply {
            // SecurityException handler: "move-exception vX; throw vX" (the only such pair).
            val throwIndices = instructions.indices.filter { i ->
                i > 0 && instructions[i].opcode == Opcode.THROW &&
                    instructions[i - 1].opcode == Opcode.MOVE_EXCEPTION &&
                    (instructions[i] as OneRegisterInstruction).registerA ==
                    (instructions[i - 1] as OneRegisterInstruction).registerA
            }
            val throwIndex = throwIndices.singleOrNull()
                ?: throw PatchException("Expected one rethrowing catch handler, found ${throwIndices.size}")
            val exceptionRegister = getInstruction<OneRegisterInstruction>(throwIndex).registerA

            // Start of the RemoteException handler path: the "GmsClient" tag load right before
            // the first "IGmsServiceBroker.getService failed" log message.
            val messageIndex = GmsClientGetServiceFingerprint.instructionMatches.last().index
            val tagIndex = messageIndex - 1
            val tag = getInstruction(tagIndex)
            if (tag.opcode != Opcode.CONST_STRING || tagIndex >= throwIndex) {
                throw PatchException("Unexpected GMS client failure handler layout")
            }
            // The handler only writes v2/v3 and reads the exception from the same register.
            val logCall = getInstruction(messageIndex + 1)
            if ((logCall as? FiveRegisterInstruction)?.registerE != exceptionRegister) {
                throw PatchException("GMS failure handler does not log register v$exceptionRegister")
            }

            replaceInstruction(
                throwIndex,
                "invoke-static { v$exceptionRegister }, $EXTENSION_CLASS->onGmsServiceRejected(Ljava/lang/Throwable;)V",
            )
            addInstructionsWithLabels(
                throwIndex + 1,
                "goto/16 :remote_failure",
                ExternalLabel("remote_failure", getInstruction(tagIndex)),
            )
        }

        // endregion

        // region Settings entry click.

        val preferenceKeyField = ParentSettingsClickFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val keyRead = method.getInstruction(0)
            val keyField = keyRead.fieldRef()
            if (keyRead.opcode != Opcode.IGET_OBJECT || keyField == null ||
                keyField.definingClass != PREFERENCE_CLASS || keyField.type != "Ljava/lang/String;"
            ) {
                throw PatchException("Unexpected preference click method start")
            }
            val keyRegister = (keyRead as TwoRegisterInstruction).registerA

            val stringIndex = fingerprint.instructionMatches.first().index
            val scratchRegister = method.getInstruction<OneRegisterInstruction>(stringIndex).registerA
            val activityRegister = (stringIndex downTo 0).firstNotNullOfOrNull { i ->
                val instruction = method.getInstruction(i)
                if (instruction.opcode == Opcode.IGET_OBJECT &&
                    instruction.fieldRef()?.type == "Landroid/app/Activity;"
                ) {
                    (instruction as TwoRegisterInstruction).registerA
                } else {
                    null
                }
            } ?: throw PatchException("Could not resolve the settings activity register")

            method.addInstructionsWithLabels(
                stringIndex,
                """
                    invoke-static { v$activityRegister, v$keyRegister }, $EXTENSION_CLASS->onSettingsPreferenceClick(Landroid/app/Activity;Ljava/lang/String;)Z
                    move-result v$scratchRegister
                    if-eqz v$scratchRegister, :not_handled
                    return v$scratchRegister
                """,
                ExternalLabel("not_handled", method.getInstruction(stringIndex)),
            )

            keyField
        }

        // endregion

        // region Settings entry: add an "Allowed channels" preference to the parent settings.

        val settingsCreateMethod = ParentSettingsCreateFingerprint.methodOrNull
            ?: ParentSettingsCreatePreferencesFingerprint.method
        settingsCreateMethod.apply {
            val screenField = instructions.firstNotNullOfOrNull { instruction ->
                instruction.fieldRef()?.takeIf {
                    instruction.opcode == Opcode.IGET_OBJECT && it.type == PREFERENCE_SCREEN_CLASS
                }
            } ?: throw PatchException("Could not resolve the PreferenceManager screen field")
            val managerField = instructions.firstNotNullOfOrNull { instruction ->
                instruction.fieldRef()?.takeIf {
                    instruction.opcode == Opcode.IGET_OBJECT && it.type == screenField.definingClass
                }
            } ?: throw PatchException("Could not resolve the fragment PreferenceManager field")

            val preferenceClass = classDefBy(PREFERENCE_CLASS)
            val contextField = preferenceClass.fields
                .singleOrNull { it.type == "Landroid/content/Context;" }
                ?: throw PatchException("Could not resolve the Preference context field")
            val titleField = PreferenceToStringFingerprint.originalMethod.instructions
                .firstNotNullOfOrNull { instruction ->
                    instruction.fieldRef()?.takeIf {
                        instruction.opcode == Opcode.IGET_OBJECT &&
                            it.definingClass == PREFERENCE_CLASS && it.type == "Ljava/lang/CharSequence;"
                    }
                } ?: throw PatchException("Could not resolve the Preference title field")
            val addPreference = PreferenceGroupAddFingerprint.originalMethod
            val setSummary = PreferenceSetSummaryFingerprint.originalMethodOrNull

            // Hand the obfuscated member names to the extension, which builds and adds the
            // preference with reflection. Format (see KidsFilter.settingsMembers):
            // managerClass|managerField|screenClass|screenField|contextField|keyField|titleField|
            // summaryMethod|addMethod (class names in Class.getName format).
            fun FieldReference.javaClassName() = definingClass.toJavaClassName()
            if (preferenceKeyField.definingClass != PREFERENCE_CLASS ||
                contextField.definingClass != PREFERENCE_CLASS ||
                addPreference.definingClass != "Landroidx/preference/PreferenceGroup;"
            ) {
                throw PatchException("Unexpected preference member owners")
            }
            val members = listOf(
                managerField.javaClassName(),
                managerField.name,
                screenField.javaClassName(),
                screenField.name,
                contextField.name,
                preferenceKeyField.name,
                titleField.name,
                setSummary?.name ?: "",
                addPreference.name,
            ).joinToString("|")
            ExtensionSettingsMembersFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "$members"
                    return-object v0
                """,
            )

            // The last return-void is the target of a branch (:cond_a5a) and the fall-through
            // end of the method. Replace it in place (dexlib keeps the label on the replaced
            // instruction) with a single branch-free static call, then re-add the return.
            // No local registers are used: p0 (the fragment, never reassigned in this method)
            // is passed with a range invoke because it is above v15.
            // Do not use labels inside the injected smali here: the patcher resolved an inner
            // label to a wrong absolute index in the previous version (VerifyError at 0x1F).
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            // The parameters (at most one Bundle) are in the last registers, after p0.
            val fragmentRegister = implementation!!.registerCount - 1 - parameterTypes.size
            if (instructions.any { it.writesRegister(fragmentRegister) }) {
                throw PatchException("Parent settings create method reassigns p0")
            }
            replaceInstruction(
                returnIndex,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onParentSettingsCreated(Ljava/lang/Object;)V",
            )
            addInstruction(returnIndex + 1, "return-void")
        }

        // endregion
    }
}
