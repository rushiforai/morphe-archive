package io.github.liongalahad.nuviotv.patches.playback.localmedia

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.liongalahad.nuviotv.patches.settings.hub.settingsUiPatch
import io.github.liongalahad.nuviotv.patches.shared.Constants.NUVIO_COMPATIBILITY
import io.github.liongalahad.nuviotv.patches.shared.updates.patchedAppUpdatesPatch
import io.github.liongalahad.nuviotv.patches.shared.playback.uriDataSourcePatch
import io.github.liongalahad.nuviotv.patches.shared.playback.localSidecarSelectionPatch
import io.github.liongalahad.nuviotv.patches.shared.registerSegmentedMediaProvider
import io.github.liongalahad.nuviotv.patches.shared.registerSharedStorageSettings
import org.w3c.dom.Element

private const val RUNTIME =
    "Lio/github/liongalahad/nuviotv/extension/playback/localmedia/LocalMediaRuntime;"
private const val LIBRARY_UI =
    "Lio/github/liongalahad/nuviotv/extension/playback/localmedia/LocalMediaLibraryUi;"
private const val PICKER_ACTIVITY =
    "io.github.liongalahad.nuviotv.extension.playback.localmedia.LocalMediaFolderPickerActivity"
private const val DEFAULT_FOLDER_ACCESS_ACTIVITY =
    "io.github.liongalahad.nuviotv.extension.playback.localmedia.LocalMediaDefaultFolderAccessActivity"
private const val INTERNAL_FOLDER_PICKER_ACTIVITY =
    "io.github.liongalahad.nuviotv.extension.playback.localmedia.LocalMediaInternalFolderPickerActivity"
private const val DELETE_ACTIVITY =
    "io.github.liongalahad.nuviotv.extension.playback.localmedia.LocalMediaDeleteActivity"
private const val ACTION_ACTIVITY =
    "io.github.liongalahad.nuviotv.extension.playback.localmedia.LocalMediaActionActivity"
private const val PLAYBACK_DIAGNOSTIC_ACTIVITY =
    "io.github.liongalahad.nuviotv.extension.playback.localmedia.LocalMediaPlaybackDiagnosticActivity"
private const val SETTINGS_METADATA =
    "io.github.liongalahad.nuviotv.settings.provider.local_media"
private const val SETTINGS_CATEGORY =
    "io.github.liongalahad.nuviotv.extension.playback.localmedia.LocalMediaSettingsCategory"

private val localMediaResources = resourcePatch {
    compatibleWith(NUVIO_COMPATIBILITY)
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            registerSharedStorageSettings(document, application)
            registerSegmentedMediaProvider(document, application)
            val manifest = document.documentElement

            listOf(
                "android.permission.MANAGE_EXTERNAL_STORAGE" to null,
                "android.permission.READ_EXTERNAL_STORAGE" to "32",
                "android.permission.WRITE_EXTERNAL_STORAGE" to "28"
            ).forEach { (permissionName, maxSdkVersion) ->
                if ((0 until document.getElementsByTagName("uses-permission").length).none { index ->
                        (document.getElementsByTagName("uses-permission").item(index) as Element)
                            .getAttribute("android:name") == permissionName
                    }
                ) {
                    manifest.insertBefore(document.createElement("uses-permission").apply {
                        setAttribute("android:name", permissionName)
                        maxSdkVersion?.let { setAttribute("android:maxSdkVersion", it) }
                    }, application)
                }
            }

            val queries = (0 until document.getElementsByTagName("queries").length)
                .map { document.getElementsByTagName("queries").item(it) as Element }
                .firstOrNull()
                ?: document.createElement("queries").also {
                    manifest.insertBefore(it, application)
                }
            val hasTreePickerQuery = (0 until queries.getElementsByTagName("action").length)
                .map { queries.getElementsByTagName("action").item(it) as Element }
                .any { it.getAttribute("android:name") == "android.intent.action.OPEN_DOCUMENT_TREE" }
            if (!hasTreePickerQuery) {
                queries.appendChild(document.createElement("intent").apply {
                    appendChild(document.createElement("action").apply {
                        setAttribute("android:name", "android.intent.action.OPEN_DOCUMENT_TREE")
                    })
                })
            }

            listOf(
                PICKER_ACTIVITY,
                DEFAULT_FOLDER_ACCESS_ACTIVITY,
                DELETE_ACTIVITY,
                ACTION_ACTIVITY
            ).forEach { activityName ->
                application.appendChild(document.createElement("activity").apply {
                    setAttribute("android:name", activityName)
                    setAttribute("android:exported", "false")
                    setAttribute("android:excludeFromRecents", "true")
                    setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                })
            }
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", PLAYBACK_DIAGNOSTIC_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            })
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", INTERNAL_FOLDER_PICKER_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
            })
            application.appendChild(document.createElement("meta-data").apply {
                setAttribute("android:name", SETTINGS_METADATA)
                setAttribute("android:value", SETTINGS_CATEGORY)
            })
        }
    }
}

@Suppress("unused")
val localmediaPatch = bytecodePatch(
    name = "Local Media",
    description = "Adds Library > Storage playback, folder selection, and automatic discovery of subtitle files alongside local videos.",
    default = false
) {
    compatibleWith(NUVIO_COMPATIBILITY)
    dependsOn(patchedAppUpdatesPatch, settingsUiPatch, localMediaResources,
        uriDataSourcePatch, localSidecarSelectionPatch)
    extendWith("extensions/nuviotv.mpe")

    execute {
        LibraryScreenStorageModesFingerprint.matchAll(1..1)
        val screenMethod = LibraryScreenStorageModesFingerprint.method
        val enumEntriesAccessor = screenMethod.implementation!!.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.single { it.parameterTypes.isEmpty() && it.returnType == "Lkotlin/enums/EnumEntries;" }
        val enumType = enumEntriesAccessor.definingClass
        libraryModeEnumType = enumType

        LibraryViewModeRowFingerprint.matchAll(1..1)
        listOf(
            NuvioNavHostFingerprint,
            PlayerMediaSourceFactoryFingerprint,
            FullscreenPlaybackStateListenerFingerprint,
            MainActivityKeyEventFingerprint,
            ComposeDialogTouchEventFingerprint,
            CloudStorageCardFingerprint
        ).forEach { it.matchAll(1..1) }

        val nativeCardCall = CloudStorageCardFingerprint.method.implementation!!.instructions
            .withIndex().single { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.isNativeStorageTvCardReference() == true
            }
        nativeStorageCardReference = (nativeCardCall.value as ReferenceInstruction).reference as MethodReference
        nativeCloudItemType = CloudStorageCardFingerprint.method.parameterTypes[0].toString()
        CloudStorageFileRowsFingerprint.matchAll(1..1)
        NativeStorageTvCardFingerprint.matchAll(1..1)

        CloudStorageCardFingerprint.method.apply {
            addInstructions(
                nativeCardCall.index,
                "invoke-static/range { p0 .. p0 }, $LIBRARY_UI->prepareStorageKeyTarget(Ljava/lang/Object;)V"
            )
        }

        CloudStorageFileRowsFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val listGetIndex = instructions.indexOfFirst { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Ljava/util/ArrayList;" &&
                    reference.name == "get" && reference.returnType == "Ljava/lang/Object;"
            }
            check(listGetIndex >= 0) { "Native Storage file-list lookup was not found" }
            val fileCastIndex = instructions.withIndex().drop(listGetIndex + 1).firstOrNull {
                it.value.opcode == Opcode.CHECK_CAST &&
                    (it.value as? ReferenceInstruction)?.reference is TypeReference
            }?.index ?: -1
            check(fileCastIndex >= 0) { "Native Storage file model cast was not found" }
            val fileRegister = (instructions[fileCastIndex] as? OneRegisterInstruction)?.registerA
                ?: error("Native Storage file model cast has no register")
            check(instructions.withIndex().drop(fileCastIndex + 1).any {
                val reference = (it.value as? ReferenceInstruction)?.reference as? MethodReference
                reference == nativeStorageCardReference
            }) { "Native Storage file-row Card call was not found" }
            // Capture the file model before Compose reuses its register for the content key.
            addInstructions(
                fileCastIndex + 1,
                "invoke-static/range { v$fileRegister .. v$fileRegister }, $LIBRARY_UI->prepareStorageKeyTarget(Ljava/lang/Object;)V"
            )
        }

        NativeStorageTvCardFingerprint.method.apply {
            val modifierType = parameterTypes[1].toString()
            addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $LIBRARY_UI->attachPreparedStorageKeyHandler(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, $modifierType
                """
            )
        }

        val rowMethod = LibraryViewModeRowFingerprint.method
        val libraryModeButtonOwner = rowMethod.implementation!!.instructions
            .mapNotNull { instruction ->
                (instruction as? ReferenceInstruction)?.reference as? MethodReference
            }.filter { reference ->
                reference.returnType == "V" &&
                    reference.parameterTypes.map(CharSequence::toString).let { parameters ->
                        parameters.size == 13 && parameters[0] == "Lkotlin/jvm/functions/Function0;" &&
                            parameters[8] == "Lkotlin/jvm/functions/Function3;" &&
                            parameters.takeLast(3) == listOf("I", "I", "I")
                    }
            }.map { it.definingClass }.distinct().single()
            .removePrefix("L").removeSuffix(";").replace('/', '.')
        val enumClass = mutableClassDefBy(enumType)
        val enumEntriesField = enumClass.staticFields.single { it.type == "Lkotlin/enums/EnumEntries;" }
        LibraryViewModeLabelFingerprint.matchAll(1..1)
        val libraryModeTextOwner = LibraryViewModeLabelFingerprint.method.implementation!!
            .instructions.mapNotNull { instruction ->
                (instruction as? ReferenceInstruction)?.reference as? MethodReference
            }.filter { reference ->
                reference.returnType == "V" &&
                    reference.parameterTypes.map(CharSequence::toString).let { parameters ->
                        parameters.size == 19 &&
                            parameters.firstOrNull() == "Ljava/lang/String;" &&
                            parameters.takeLast(3) == listOf("I", "I", "I")
                    }
            }.map(MethodReference::getDefiningClass).distinct().single()
            .removePrefix("L").removeSuffix(";").replace('/', '.')
        LibraryGridContentFingerprint.matchAll(1..1)
        LibrarySourceLabelFingerprint.matchAll(1..1)
        CloudSearchLabelFingerprint.matchAll(1..1)
        NativeLibraryEmptyStateFingerprint.matchAll(1..1)
        NativeLibraryEmptyContentFingerprint.matchAll(1..1)
        val cloudCardOwner = CloudStorageCardFingerprint.classDef.type
        val cloudCardMethodName = CloudStorageCardFingerprint.method.name
        val cloudItemType = CloudStorageCardFingerprint.method.parameterTypes[0].toString()
        val cloudFileRowsInstructions = CloudStorageFileRowsFingerprint.method.implementation!!.instructions
        val cloudFileListGetIndex = cloudFileRowsInstructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Ljava/util/ArrayList;" &&
                reference.name == "get" && reference.returnType == "Ljava/lang/Object;"
        }
        check(cloudFileListGetIndex >= 0) { "Native Cloud file-list lookup was not found" }
        val cloudFileType = cloudFileRowsInstructions.withIndex().drop(cloudFileListGetIndex + 1)
            .firstOrNull { it.value.opcode == Opcode.CHECK_CAST }
            ?.let { (it.value as? ReferenceInstruction)?.reference as? TypeReference }
            ?.type ?: error("Native Cloud file model cast was not found")
        val cloudSearchReference = mutableClassDefBy(cloudCardOwner).methods.filter { method ->
            method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString).let { parameters ->
                    parameters.size == 4 && parameters[0] == "Ljava/lang/String;" &&
                        parameters[1] == "Lkotlin/jvm/functions/Function1;" &&
                        parameters[2].startsWith("L") && parameters[3] == "I"
                }
        }.single()
        val cloudDialogReference = mutableClassDefBy(cloudCardOwner).methods.filter { method ->
            method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString).let { parameters ->
                    parameters.size == 6 && parameters[0] == cloudItemType &&
                        parameters[1] == "Ljava/lang/String;" &&
                        parameters[2] == "Lkotlin/jvm/functions/Function1;" &&
                        parameters[3] == "Lkotlin/jvm/functions/Function0;" &&
                        parameters[4].startsWith("L") && parameters[5] == "I"
                }
        }.single()
        fun javaOwner(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')
        val cloudSearchOwnerName = javaOwner(cloudSearchReference.definingClass)
        val cloudCardOwnerName = javaOwner(cloudCardOwner)
        val cloudDialogOwnerName = javaOwner(cloudDialogReference.definingClass)
        val emptyStateOwnerName = javaOwner(NativeLibraryEmptyStateFingerprint.classDef.type)
        val emptyStateMethodName = NativeLibraryEmptyStateFingerprint.method.name
        val emptyContentInstructions =
            NativeLibraryEmptyContentFingerprint.method.implementation!!.instructions
        val emptyStateIconReference = emptyContentInstructions.withIndex()
            .mapNotNull { (index, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                if (reference?.definingClass != NativeLibraryEmptyStateFingerprint.classDef.type ||
                    reference.name != emptyStateMethodName
                ) return@mapNotNull null
                emptyContentInstructions.subList(maxOf(0, index - 24), index).asReversed()
                    .firstNotNullOfOrNull { preceding ->
                        ((preceding as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                            it.returnType ==
                                NativeLibraryEmptyStateFingerprint.method.parameterTypes[2].toString() &&
                                it.parameterTypes.isEmpty()
                        }
                    }
            }.distinctBy { "${it.definingClass}->${it.name}" }.single()
        val emptyStateIconOwnerName = javaOwner(emptyStateIconReference.definingClass)
        val cloudItemOwnerName = javaOwner(cloudItemType)
        val cloudFileOwnerName = javaOwner(cloudFileType)
        val storageFieldName = "MORPHE_STORAGE"
        check(enumClass.staticFields.none { it.name == storageFieldName }) {
            "Local Media enum field already exists"
        }
        enumClass.staticFields.add(
            MutableField(
                ImmutableField(
                    enumType,
                    storageFieldName,
                    enumType,
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or
                        AccessFlags.FINAL.value or AccessFlags.ENUM.value,
                    null,
                    emptySet(),
                    emptySet()
                )
            )
        )

        val enumValuesField = enumClass.staticFields.single {
            it.type == "[$enumType" && AccessFlags.SYNTHETIC.isSet(it.accessFlags)
        }
        val enumClinit = enumClass.directMethods.single { it.name == "<clinit>" }
        check(enumClinit.implementation!!.registerCount >= 3) {
            "Library view-mode initializer has fewer than three scratch registers"
        }
        val enumInstructions = enumClinit.implementation!!.instructions
        val nativeValues = enumInstructions.mapNotNull { instruction ->
            if (instruction.opcode != Opcode.SPUT_OBJECT) return@mapNotNull null
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
                ?.takeIf { it.definingClass == enumType && it.type == enumType }
        }
        check(nativeValues.size == 3) { "Expected Saved, Cloud, and Servers in the native Library enum" }
        val nativeConstructor = enumInstructions.mapNotNull { instruction ->
            if (instruction.opcode != Opcode.INVOKE_DIRECT) return@mapNotNull null
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Ljava/lang/String;", "I") }
        }.distinct().single()
        val clinitReturn = enumInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(clinitReturn >= 0) { "Library view-mode initializer return was not found" }
        enumClinit.addInstructions(
            clinitReturn,
            """
                new-instance v0, $enumType
                const-string v1, "Storage"
                const/4 v2, 0x3
                invoke-direct { v0, v1, v2 }, $nativeConstructor
                sput-object v0, $enumType->$storageFieldName:$enumType

                const/4 v0, 0x4
                new-array v0, v0, [$enumType
                sget-object v1, ${nativeValues[0]}
                const/4 v2, 0x0
                aput-object v1, v0, v2
                sget-object v1, ${nativeValues[1]}
                const/4 v2, 0x1
                aput-object v1, v0, v2
                sget-object v1, ${nativeValues[2]}
                const/4 v2, 0x2
                aput-object v1, v0, v2
                sget-object v1, $enumType->$storageFieldName:$enumType
                const/4 v2, 0x3
                aput-object v1, v0, v2
                sput-object v0, $enumType->${enumValuesField.name}:[$enumType
                invoke-static { v0 }, Lkotlin/enums/EnumEntriesKt;->enumEntries([Ljava/lang/Enum;)Lkotlin/enums/EnumEntries;
                move-result-object v0
                sput-object v0, $enumType->${enumEntriesField.name}:Lkotlin/enums/EnumEntries;
            """
        )

        // Filter Storage before the native screen validates its saved selection. Nuvio's own
        // filtered list still controls whether Servers is present.
        val screenInstructions = screenMethod.implementation!!.instructions
        val filteredModesCheck = screenInstructions.withIndex().single { (index, instruction) ->
            val methodRef = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            val previousType = (screenInstructions.getOrNull(index - 1) as? ReferenceInstruction)
                ?.reference as? TypeReference
            methodRef?.definingClass == "Ljava/util/ArrayList;" && methodRef.name == "contains" &&
                previousType?.type == enumType
        }
        val filteredModesRegister = when (val call = filteredModesCheck.value) {
            is FiveRegisterInstruction -> call.registerC
            is RegisterRangeInstruction -> call.startRegister
            else -> error("Library mode selection check has no list register")
        }
        screenMethod.addInstructions(
            filteredModesCheck.index,
            "invoke-static/range { v$filteredModesRegister .. v$filteredModesRegister }, " +
                "$RUNTIME->filterVisibleLibraryModes(Ljava/util/ArrayList;)V"
        )

        rowMethod.addInstructions(
            0,
            """
                const-string v2, "$libraryModeButtonOwner"
                const-string v3, "$libraryModeTextOwner"
                const-string v4, "$cloudSearchOwnerName"
                const-string v5, "${cloudSearchReference.name}"
                const-string v6, "$cloudCardOwnerName"
                const-string v7, "$cloudCardMethodName"
                const-string v8, "$cloudDialogOwnerName"
                const-string v9, "${cloudDialogReference.name}"
                const-string v10, "$emptyStateOwnerName"
                const-string v11, "$emptyStateMethodName"
                const-string v12, "$emptyStateIconOwnerName"
                const-string v13, "${emptyStateIconReference.name}"
                const-string v14, "$cloudItemOwnerName"
                const-string v15, "$cloudFileOwnerName"
                invoke-static/range { v2 .. v15 }, $LIBRARY_UI->configureNativeUi(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                move-object/from16 v0, p1
                move-object/from16 v1, p4
                invoke-static { v0, v1 }, $LIBRARY_UI->storageRefreshContent(Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)Lkotlin/jvm/functions/Function2;
                move-result-object p4
                move-object/from16 v1, p3
                invoke-static { v0, v1 }, $RUNTIME->observeLibraryModeSelection(Ljava/lang/Object;Lkotlin/jvm/functions/Function1;)V
            """
        )

        LibraryViewModeLabelFingerprint.method.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p2
                move-object/from16 v2, p3
                const-string v3, "$libraryModeTextOwner"
                invoke-static { v0, v1, v2, v3 }, $RUNTIME->renderStorageModeLabel(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :morphe_local_media_label_continue
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
                :morphe_local_media_label_continue
                nop
            """
        )

        LibrarySourceLabelFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val nuvioLabelIndex = instructions.indexOfFirst { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                    "NUVIO"
            }
            check(nuvioLabelIndex >= 0) { "Library NUVIO source label was not found" }
            // 0.9.0 adds a resource-backed LOCAL branch for guest profiles.
            // Rewrite the common Text argument after all source branches merge,
            // so guest and authenticated profiles both receive the Storage badge.
            val textCallIndex = instructions.indices.drop(nuvioLabelIndex + 1).firstOrNull { index ->
                val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                reference?.returnType == "V" && reference.parameterTypes.size == 19 &&
                    reference.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;"
            } ?: error("Library source badge Text call was not found")
            val labelRegister = when (val instruction = instructions[textCallIndex]) {
                is RegisterRangeInstruction -> instruction.startRegister
                is FiveRegisterInstruction -> instruction.registerC
                else -> error("Library source badge Text call has no argument registers")
            }
            addInstructions(
                textCallIndex,
                """
                    move-object/from16 v0, p0
                    invoke-static { v0, v$labelRegister }, $LIBRARY_UI->storageSourceLabel(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$labelRegister
                """
            )
        }

        val gridMethod = LibraryGridContentFingerprint.method
        val gridInstructions = gridMethod.implementation!!.instructions
        val headerItemCalls = gridInstructions.mapIndexedNotNull { index, instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@mapIndexedNotNull null
            index.takeIf { reference.isLibraryGridItemReference() }
        }
        check(headerItemCalls.size >= 2) { "Library grid shared header calls were not found" }
        // Reuse the native shared item's full-width span callback and keep its expired
        // content lambda register as scratch. The grid's live receiver remains untouched.
        val secondHeaderCall = gridInstructions[headerItemCalls[1]]
        val gridScopeRegister: Int
        val spanRegister: Int
        val scratchRegister: Int
        when (secondHeaderCall) {
            is FiveRegisterInstruction -> {
                gridScopeRegister = secondHeaderCall.registerC
                spanRegister = secondHeaderCall.registerE
                scratchRegister = secondHeaderCall.registerF
            }
            is RegisterRangeInstruction -> {
                gridScopeRegister = secondHeaderCall.startRegister
                spanRegister = secondHeaderCall.startRegister + 2
                scratchRegister = secondHeaderCall.startRegister + 3
            }
            else -> error("Unsupported Library grid header invocation format")
        }
        check(listOf(gridScopeRegister, spanRegister, scratchRegister).distinct().size == 3 &&
            listOf(gridScopeRegister, spanRegister, scratchRegister).all { it < 16 }) {
            "Library grid receiver and header temporaries are unavailable for the Storage hook"
        }
        gridMethod.addInstructionsWithLabels(
            headerItemCalls[1] + 1,
            """
                move-object/from16 v$scratchRegister, p0
                invoke-static { v$scratchRegister, v$gridScopeRegister, v$spanRegister }, $LIBRARY_UI->populateStorageGridIfActive(Ljava/lang/Object;Ljava/lang/Object;Lkotlin/jvm/functions/Function1;)Z
                move-result v$scratchRegister
                if-eqz v$scratchRegister, :morphe_local_media_grid_continue
                sget-object v$scratchRegister, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v$scratchRegister
                :morphe_local_media_grid_continue
                nop
            """
        )

        CloudSearchLabelFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val labelResourceIndex = instructions.indexOfFirst { instruction ->
                (instruction as? WideLiteralInstruction)?.wideLiteral == CLOUD_SEARCH_LABEL_RESOURCE
            }
            check(labelResourceIndex >= 0) { "Cloud search label resource load was not found" }
            val labelStringCallIndex = instructions.withIndex()
                .drop(labelResourceIndex + 1)
                .firstOrNull { (_, instruction) ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@firstOrNull false
                    reference.returnType == "Ljava/lang/String;" &&
                        reference.parameterTypes.any {
                            it.toString() == cloudSearchReference.parameterTypes[2].toString()
                        }
                }?.index ?: error("Cloud search label string lookup was not found")
            val labelResult = instructions.getOrNull(labelStringCallIndex + 1)
                as? OneRegisterInstruction
                ?: error("Cloud search label lookup no longer has an object result")
            check(labelResult.opcode == Opcode.MOVE_RESULT_OBJECT) {
                "Cloud search label lookup no longer returns an object"
            }
            val labelRegister = labelResult.registerA
            addInstructions(
                labelStringCallIndex + 2,
                """
                    invoke-static/range { v$labelRegister .. v$labelRegister }, $LIBRARY_UI->storageSearchLabel(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$labelRegister
                """
            )
        }

        NuvioNavHostFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $RUNTIME->observeNavController(Ljava/lang/Object;)V"
        )

        PlayerMediaSourceFactoryFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p1
                move-object/from16 v1, p2
                move-object/from16 v2, p4
                invoke-static { v0, v1, v2 }, $RUNTIME->attachSidecarSubtitles(Landroid/content/Context;Ljava/lang/String;Ljava/util/List;)Ljava/util/List;
                move-result-object p4
            """
        )

        FullscreenPlaybackStateListenerFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $RUNTIME->onPlaybackStateChanged(Ljava/lang/Object;I)V"
        )

        MainActivityKeyEventFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $RUNTIME->observeKeyEvent(Ljava/lang/Object;Landroid/view/KeyEvent;)V"
        )

        val composeDialogClass = mutableClassDefBy(ComposeDialogTouchEventFingerprint.classDef)
        check(composeDialogClass.methods.none {
            it.name == "dispatchKeyEvent" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/KeyEvent;")
        }) { "Compose dialog already overrides dispatchKeyEvent" }
        val dialogDispatchOwner = ComposeDialogTouchEventFingerprint.method.implementation!!
            .instructions.mapNotNull { instruction ->
                if (instruction.opcode != Opcode.INVOKE_SUPER) return@mapNotNull null
                (instruction as? ReferenceInstruction)?.reference as? MethodReference
            }.single { reference -> reference.name == "onTouchEvent" }
            .definingClass
        check(dialogDispatchOwner == "Landroid/app/Dialog;") {
            "Compose dialog touch events do not dispatch through Android Dialog: $dialogDispatchOwner"
        }
        val dialogKeyMethod = ImmutableMethod(
            composeDialogClass.type,
            "dispatchKeyEvent",
            listOf(ImmutableMethodParameter("Landroid/view/KeyEvent;", null, "event")),
            "Z",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(3)
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $RUNTIME->observeKeyEvent(Ljava/lang/Object;Landroid/view/KeyEvent;)V
                    invoke-super { p0, p1 }, $dialogDispatchOwner->dispatchKeyEvent(Landroid/view/KeyEvent;)Z
                    move-result v0
                    return v0
                """
            )
        }
        composeDialogClass.virtualMethods.add(dialogKeyMethod)
        composeDialogClass.methods.add(dialogKeyMethod)
    }
}
