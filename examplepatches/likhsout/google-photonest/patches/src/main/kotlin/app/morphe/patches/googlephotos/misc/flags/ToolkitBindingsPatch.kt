package app.morphe.patches.googlephotos.misc.flags

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.*
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.lang.reflect.Modifier
import java.util.logging.Logger

private const val TOOLKIT_BINDINGS_CLASS = "Lapp/morphe/extension/shared/patches/toolkit/ToolkitBindings;"
private const val ALBUM_SHORTCUT_CLASS = "Lapp/morphe/extension/shared/patches/toolkit/AlbumToolkitShortcut;"

/** Dynamically resolves obfuscated Google Photos internal symbols at patch time into [ToolkitBindings]. */
@Suppress("unused")
val toolkitBindingsPatch = bytecodePatch(
    name = "Google Photos toolkit",
    description = "Enables the Native Media Toolkit, Safe Offload, Storage Cleaner, and resumable Batch Export Queue inside Morphe Settings.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(settingsPatch)

    execute {
        val logger = Logger.getLogger("ToolkitBindingsPatch")
        val bindingsClass = mutableClassDefBy(TOOLKIT_BINDINGS_CLASS)
        fun bind(vararg pairs: Pair<String, String?>) =
            bindingsClass.bindGetters(*pairs, strictMissingGetter = true, logger = logger, warnUnresolved = true)

        val allClasses = LinkedHashMap<String, ClassDef>(32768)
        classDefForEach { cd -> if (!cd.type.startsWith("Lapp/morphe/")) allClasses[cd.type] = cd }

        fun getAllInterfaces(rootIface: String): Set<String> {
            val visited = LinkedHashSet<String>()
            val queue = ArrayDeque<String>().apply { add(rootIface) }
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                if (visited.add(curr)) allClasses[curr]?.interfaces?.forEach(queue::add)
            }
            return visited
        }

        // 1. Service Locator (ArchiveTask.a / RestoreActionTask.a: (Context, Class) -> Object)
        val archiveTask = allClasses["Lcom/google/android/apps/photos/archive/ArchiveTask;"]
        val restoreTask = allClasses["Lcom/google/android/apps/photos/trash/restore/RestoreActionTask;"]
        var slRef = listOfNotNull(archiveTask, restoreTask).firstNotNullOfOrNull { cd ->
            cd.methods.firstOrNull { it.name == "a" && it.parameters.size == 1 }?.methodRefs()?.firstOrNull {
                it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    it.parameterTypes[1].toString() == "Ljava/lang/Class;" && it.returnType == "Ljava/lang/Object;"
            }
        }
        var serviceLocatorClass = slRef?.let { descriptorToClassName(it.definingClass) }.orEmpty()
        var serviceLocatorMethod = slRef?.name.orEmpty()
        if (serviceLocatorClass.isEmpty()) {
            allClasses.values.firstNotNullOfOrNull { cd ->
                cd.methods.firstOrNull {
                    Modifier.isStatic(it.accessFlags) && it.name == "e" && it.parameters.size == 2 &&
                        it.parameters[0].type == "Landroid/content/Context;" && it.parameters[1].type == "Ljava/lang/Class;" && it.returnType == "Ljava/lang/Object;"
                }?.let { cd to it }
            }?.let { (cd, m) ->
                serviceLocatorClass = descriptorToClassName(cd.type)
                serviceLocatorMethod = m.name
            }
        }
        bind("getServiceLocatorClass" to serviceLocatorClass, "getServiceLocatorMethod" to serviceLocatorMethod)

        // 2. ActionWrapper & ActionInterface
        val actionWrapper = allClasses["Lcom/google/android/apps/photos/actionqueue/ActionWrapper;"]
        val actionInterfaceDesc = actionWrapper?.methods?.firstOrNull {
            it.name == "<init>" && it.parameters.size == 2 && it.parameters[0].type == "I"
        }?.parameters?.get(1)?.type.orEmpty()
        if (actionInterfaceDesc.isNotEmpty()) bind("getActionInterfaceClass" to descriptorToClassName(actionInterfaceDesc))

        // 3. TaskRunner
        val taskBaseDesc = actionWrapper?.superclass.orEmpty()
        val taskResultDesc = actionWrapper?.methods?.firstOrNull {
            it.name == "a" && it.parameters.size == 1 && it.parameters[0].type == "Landroid/content/Context;"
        }?.returnType.orEmpty()
        val taskRunnerPair = if (taskBaseDesc.isNotEmpty() && taskResultDesc.isNotEmpty()) {
            allClasses.values.firstNotNullOfOrNull { cd ->
                cd.methods.firstOrNull {
                    Modifier.isStatic(it.accessFlags) && it.parameters.size == 2 &&
                        it.parameters[0].type == "Landroid/content/Context;" && it.parameters[1].type == taskBaseDesc && it.returnType == taskResultDesc
                }?.let { descriptorToClassName(cd.type) to it.name }
            }
        } else null
        val resolvedTaskRunner = taskRunnerPair ?: allClasses["Lcom/google/android/apps/photos/folderstatus/mixin/UpdateFolderStatusTask;"]
            ?.methods?.firstNotNullOfOrNull { m ->
                m.methodRefs().firstOrNull {
                    it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                        (taskBaseDesc.isEmpty() || it.parameterTypes[1].toString() == taskBaseDesc)
                }?.let { descriptorToClassName(it.definingClass) to it.name }
            }
        bind("getTaskRunnerClass" to resolvedTaskRunner?.first.orEmpty(), "getTaskRunnerSyncMethod" to resolvedTaskRunner?.second.orEmpty())

        // 4. ActionQueue Flusher (<init>(int, long) and a(Context))
        allClasses.values.firstOrNull { cd ->
            cd.type.length <= 10 &&
                cd.methods.any { it.name == "<init>" && it.parameters.size == 2 && it.parameters[0].type == "I" && it.parameters[1].type == "J" } &&
                cd.methods.any { it.name == "a" && it.parameters.size == 1 && it.parameters[0].type == "Landroid/content/Context;" }
        }?.let { bind("getActionFlusherClass" to descriptorToClassName(it.type)) }

        // 5. ImmutableList
        allClasses.values.firstNotNullOfOrNull { cd ->
            if (!cd.interfaces.containsAll(listOf("Ljava/util/List;", "Ljava/util/RandomAccess;"))) return@firstNotNullOfOrNull null
            if (cd.methods.none { it.name == "readObject" && it.referencesString("Use SerializedForm") }) return@firstNotNullOfOrNull null
            cd.methods.firstOrNull {
                Modifier.isStatic(it.accessFlags) && it.parameters.size == 1 && it.parameters[0].type == "Ljava/util/Collection;" && it.returnType == cd.type
            }?.let { cd to it }
        }?.let { (cd, copyM) -> bind("getImmutableListClass" to descriptorToClassName(cd.type), "getImmutableListCopyMethod" to copyM.name) }

        // 6. MediaCollection, Feature, TrashCollection, MarsCollection
        var mediaCollIface = ""
        var trashCollectionDesc = ""
        var marsCollectionDesc = ""
        for (cd in allClasses.values) {
            val eMethod = cd.methods.firstOrNull { it.name == "e" && it.parameters.isEmpty() && it.returnType == "Ljava/lang/String;" } ?: continue
            val hasIfaceCtor = { cd.methods.any { it.name == "<init>" && it.parameters.size == 1 && it.parameters[0].type == "I" } }
            for (str in eMethod.stringConstants()) {
                when (str) {
                    "com.google.android.apps.photos.trash.data.TrashCore" -> {
                        if (mediaCollIface.isEmpty()) mediaCollIface = cd.interfaces.firstOrNull { !it.startsWith("Landroid/") }.orEmpty()
                        if (hasIfaceCtor()) trashCollectionDesc = cd.type
                    }
                    "com.google.android.apps.photos.mars.data.core" -> if (hasIfaceCtor()) marsCollectionDesc = cd.type
                }
            }
        }
        bind("getTrashCollectionClass" to descriptorToClassName(trashCollectionDesc), "getMarsCollectionClass" to descriptorToClassName(marsCollectionDesc))

        if (trashCollectionDesc.isNotEmpty()) {
            allClasses.values.firstNotNullOfOrNull { cd ->
                if (cd.type.length > 10) return@firstNotNullOfOrNull null
                cd.methods.firstOrNull { m ->
                    Modifier.isStatic(m.accessFlags) && m.parameters.size == 1 && m.parameters[0].type == "I" &&
                        m.methodRefs().any { it.name == "<init>" && it.definingClass == trashCollectionDesc }
                }?.let { descriptorToClassName(cd.type) to it.name }
            }?.let { (c, m) -> bind("getTrashFactoryClass" to c, "getTrashFactoryMethod" to m) }
        }

        val featureIface = if (mediaCollIface.isNotEmpty()) {
            getAllInterfaces(mediaCollIface).firstNotNullOfOrNull { ifc ->
                allClasses[ifc]?.methods?.firstOrNull { it.name == "b" && it.parameters.size == 1 && it.parameters[0].type == "Ljava/lang/Class;" }?.returnType
            }.orEmpty()
        } else ""

        // 7. KeysMediaCollection
        if (mediaCollIface.isNotEmpty()) {
            allClasses.values.firstNotNullOfOrNull { cd ->
                if (mediaCollIface !in cd.interfaces) return@firstNotNullOfOrNull null
                cd.methods.firstOrNull {
                    Modifier.isStatic(it.accessFlags) && it.returnType == mediaCollIface && it.parameters.size == 2 &&
                        it.parameters[0].type == "I" && (it.parameters[1].type == "Ljava/util/List;" || it.parameters[1].type == "Ljava/util/Collection;")
                }?.let { cd to it }
            }?.let { (cd, m) ->
                val ctor = cd.methods.firstOrNull { it.name == "<init>" && it.parameters.size == 1 && it.parameters[0].type != "Landroid/os/Parcel;" }
                bind(
                    "getKeysCollectionClass" to descriptorToClassName(cd.type),
                    "getKeysCollectionMethod" to m.name,
                    "getKeysCollectionBuilder" to ctor?.let { descriptorToClassName(it.parameters[0].type) },
                )
            }
        }

        // 8. CoreMediaLoader & FeaturesRequest
        val moveToTrashWrapper = allClasses["Lcom/google/android/apps/photos/trash/MoveToTrashActionWrapper;"]
        val coreMediaLoaderDesc = listOfNotNull(moveToTrashWrapper, restoreTask).firstNotNullOfOrNull { cd ->
            cd.methods.firstOrNull { it.name == "a" && it.parameters.size == 1 }?.methodRefs()?.firstOrNull {
                it.parameterTypes.size == 3 && it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    it.parameterTypes[1].toString() == "Ljava/lang/Class;" && it.parameterTypes[2].toString() == "Ljava/util/Collection;"
            }?.definingClass
        }.orEmpty()
        if (coreMediaLoaderDesc.isNotEmpty()) {
            allClasses[coreMediaLoaderDesc]?.let { loaderCd ->
                bind("getCoreMediaLoaderClass" to descriptorToClassName(coreMediaLoaderDesc))
                loaderCd.methods.firstNotNullOfOrNull { m ->
                    if (!Modifier.isStatic(m.accessFlags) || m.returnType != "Ljava/util/List;" || m.parameters.size != 3 ||
                        m.parameters[0].type != "Landroid/content/Context;" ||
                        (mediaCollIface.isNotEmpty() && m.parameters[1].type != mediaCollIface) ||
                        m.parameters[2].type.startsWith("Ljava/")
                    ) return@firstNotNullOfOrNull null
                    val featReqDesc = m.parameters[2].type
                    val featReqCd = allClasses[featReqDesc]?.takeIf { "Landroid/os/Parcelable;" in it.interfaces } ?: return@firstNotNullOfOrNull null
                    val builderCand = allClasses.values.firstOrNull { bCand ->
                        bCand.type.length <= 10 &&
                            bCand.methods.any { it.name == "<init>" && it.parameters.size == 1 && it.parameters[0].type == "Z" } &&
                            bCand.methods.any { it.name == "a" && it.parameters.isEmpty() && it.returnType == featReqDesc }
                    }
                    Triple(m.name, featReqCd.type, builderCand?.type)
                }?.let { (mName, featDesc, bDesc) ->
                    bind(
                        "getCoreMediaLoaderMethod" to mName,
                        "getFeaturesRequestClass" to descriptorToClassName(featDesc),
                        "getFeaturesRequestBuilderClass" to descriptorToClassName(bDesc),
                    )
                }
            }
        }

        // 9. DedupKeyFeature & RemoteMediaKeyFeature
        if (featureIface.isNotEmpty()) {
            var dedupCls: String? = null
            var remoteKeyCls: String? = null
            for (cd in allClasses.values) {
                if (featureIface !in cd.interfaces) continue
                val toStr = cd.methods.firstOrNull { it.name == "toString" } ?: continue
                for (s in toStr.stringConstants()) {
                    if (dedupCls == null && "DedupKeyFeature" in s) dedupCls = descriptorToClassName(cd.type)
                    else if (remoteKeyCls == null && "CloudKeyFeature" in s) remoteKeyCls = descriptorToClassName(cd.type)
                }
                if (dedupCls != null && remoteKeyCls != null) break
            }
            bind("getDedupKeyFeatureClass" to dedupCls, "getRemoteMediaKeyFeatureClass" to remoteKeyCls)
        }

        // 10. LocalId
        allClasses["Lcom/google/android/apps/photos/album/removealbum/DeleteSharedCollectionTask;"]
            ?.methods?.firstOrNull { it.name == "<init>" && it.parameters.size >= 2 && it.parameters[0].type == "I" }
            ?.let { bind("getLocalIdClass" to descriptorToClassName(it.parameters[1].type)) }

        // 11. Trash Source Helper, MoveToTrashAction, & Restore Service
        val sourceTypeDesc = moveToTrashWrapper?.methods?.firstOrNull {
            it.name == "<init>" && it.parameters.size >= 4 && it.parameters[0].type == "I"
        }?.parameters?.get(3)?.type.orEmpty()
        moveToTrashWrapper?.methods?.firstOrNull { it.name == "a" && it.parameters.size == 1 }?.methodRefs()?.firstOrNull {
            it.parameterTypes.size == 5 && it.parameterTypes[0].toString() == "I" && it.parameterTypes[1].toString() == "Ljava/util/Collection;"
        }?.let { svcRef ->
            val svcImpl = allClasses.values.firstOrNull { svcRef.definingClass in it.interfaces }
            svcImpl?.methods?.firstOrNull { it.name == svcRef.name }?.methodRefs()?.firstOrNull {
                it.parameterTypes.size == 6 && it.parameterTypes[0].toString() == "I" &&
                    it.parameterTypes[1].toString() == "Ljava/util/Collection;" &&
                    (sourceTypeDesc.isEmpty() || it.parameterTypes[5].toString() == sourceTypeDesc)
            }?.let { bind("getMoveToTrashActionClass" to descriptorToClassName(it.definingClass), "getMoveToTrashActionMethod" to it.name) }
        }
        restoreTask?.methods?.firstOrNull { it.name == "a" && it.parameters.size == 1 }?.let { mA ->
            mA.methodRefs().firstOrNull {
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    (sourceTypeDesc.isEmpty() || it.returnType == sourceTypeDesc) && !it.returnType.startsWith("Ljava/") && it.returnType != "V"
            }?.let { bind("getMoveToTrashSourceHelperClass" to descriptorToClassName(it.definingClass), "getMoveToTrashSourceHelperMethod" to it.name) }

            mA.methodRefs().firstOrNull {
                it.parameterTypes.size == 4 && it.parameterTypes[0].toString() == "I" &&
                    it.parameterTypes[1].toString() == "Ljava/util/Collection;" && it.parameterTypes[2].toString() == "Z"
            }?.let { ref ->
                val restoreImpl = allClasses.values.firstOrNull {
                    ref.definingClass in it.interfaces &&
                        it.methods.any { cm -> cm.name == "<init>" && cm.parameters.size == 1 && cm.parameters[0].type == "Landroid/content/Context;" }
                }
                bind("getRestoreServiceClass" to descriptorToClassName(ref.definingClass), "getRestoreImplClass" to descriptorToClassName(restoreImpl?.type))
            }
        }

        // 12. Archive Service, Undo Action, & Optimistic Action
        val archRef = archiveTask?.methods?.firstOrNull { it.name == "a" && it.parameters.size == 1 }?.methodRefs()?.firstOrNull {
            it.parameterTypes.size == 4 && it.parameterTypes[0].toString() == "I" &&
                it.parameterTypes[1].toString() == "Ljava/util/List;" && it.parameterTypes[2].toString() == "Z" && it.parameterTypes[3].toString() == "I"
        }
        val archiveServiceDesc = archRef?.definingClass.orEmpty()
        if (archRef != null) bind("getArchiveServiceClass" to descriptorToClassName(archiveServiceDesc), "getArchiveServiceMethod" to archRef.name)

        val undoActionIface = allClasses["Lcom/google/android/apps/photos/undoaction/MediaUndoActionTask;"]?.methods?.firstOrNull {
            it.name == "<init>" && it.parameters.size == 4
        }?.parameters?.get(1)?.type.orEmpty()
        var archiveUndoCls = allClasses.values.firstNotNullOfOrNull { cd ->
            if (cd.methods.none { m -> m.stringConstants().any { "UndoableSetArchiveStateAction" in it } }) return@firstNotNullOfOrNull null
            cd.methods.firstNotNullOfOrNull { m ->
                m.methodRefs().firstOrNull { ref ->
                    ref.name == "<init>" && ref.parameterTypes.size == 5 &&
                        ref.parameterTypes[0].toString() == "I" && ref.parameterTypes[1].toString() == "Z" &&
                        ref.parameterTypes[2].toString() == "I" && ref.parameterTypes[4].toString() == "Ljava/lang/String;" &&
                        (undoActionIface.isEmpty() || allClasses[ref.definingClass]?.interfaces?.contains(undoActionIface) == true)
                }?.definingClass
            }
        }?.let(::descriptorToClassName).orEmpty()
        if (archiveUndoCls.isEmpty() && undoActionIface.isNotEmpty() && archiveServiceDesc.isNotEmpty()) {
            archiveUndoCls = allClasses.values.firstOrNull { cd ->
                undoActionIface in cd.interfaces && cd.methods.any { m -> m.methodRefs().any { it.definingClass == archiveServiceDesc } }
            }?.let { descriptorToClassName(it.type) }.orEmpty()
        }
        bind("getArchiveUndoActionClass" to archiveUndoCls)

        if (actionInterfaceDesc.isNotEmpty()) {
            allClasses.values.firstOrNull { cd ->
                actionInterfaceDesc in cd.interfaces && cd.methods.any {
                    it.name == "i" && it.parameters.isEmpty() && it.referencesString("com.google.android.apps.photos.archive.actions.archive-state-action")
                }
            }?.let { cd ->
                val ctor = cd.methods.firstOrNull { it.name == "<init>" && it.parameters.size == 1 }
                bind("getArchiveActionClass" to descriptorToClassName(cd.type), "getArchiveBuilderClass" to descriptorToClassName(ctor?.parameters?.get(0)?.type))
            }
        }

        // 13. Album builders & Private Album Remove
        allClasses["Lcom/google/android/apps/photos/album/tasks/AddMediaToAlbumTask;"]?.methods?.firstOrNull {
            it.name == "<init>" && it.parameters.size == 1
        }?.let { bind("getAddMediaToAlbumBuilderClass" to descriptorToClassName(it.parameters[0].type)) }

        (allClasses["Lcom/google/android/apps/photos/envelope/addmedia/AddMediaToEnvelopeTask;"]
            ?: allClasses["Lcom/google/android/apps/photos/envelope/tasks/AddMediaToEnvelopeTask;"]
            ?: allClasses.values.firstOrNull { it.type.endsWith("/AddMediaToEnvelopeTask;") })
            ?.methods?.firstOrNull { it.name == "<init>" && it.parameters.size == 1 }
            ?.let { bind("getAddMediaToEnvelopeBuilderClass" to descriptorToClassName(it.parameters[0].type)) }

        allClasses.values.firstNotNullOfOrNull { cd ->
            cd.methods.firstOrNull { m ->
                m.parameters.size == 3 && m.parameters[0].type == "I" &&
                    (m.parameters[2].type == "Ljava/util/List;" || m.parameters[2].type == "Ljava/util/Collection;") &&
                    m.referencesString("RemoveMediaFromPrivateAlbumTask")
            }?.let { descriptorToClassName(cd.type) to it.name }
        }?.let { (c, m) -> bind("getPrivateAlbumRemoveClass" to c, "getPrivateAlbumRemoveMethod" to m) }

        // 14. Mars Remove Config
        allClasses.values.firstNotNullOfOrNull { cd ->
            cd.methods.firstNotNullOfOrNull { m ->
                if (!m.referencesString("mars_remove_result")) return@firstNotNullOfOrNull null
                val argRef = m.methodRefs().firstOrNull {
                    it.name == "<init>" && it.parameterTypes.size == 3 &&
                        it.parameterTypes[0].toString() == "Ljava/lang/Object;" && it.parameterTypes[1].toString() == "I" && it.parameterTypes[2].toString() == "I"
                } ?: return@firstNotNullOfOrNull null
                val bRef = m.methodRefs().firstOrNull {
                    it.parameterTypes.size == 4 && it.parameterTypes[0].toString() == "Ljava/lang/String;" && it.parameterTypes[2].toString() == "Ljava/lang/String;"
                } ?: return@firstNotNullOfOrNull null
                val eRef = m.fieldRefs().lastOrNull { it.type.startsWith("L") && it.type == it.definingClass } ?: return@firstNotNullOfOrNull null
                "${descriptorToClassName(argRef.definingClass)},${descriptorToClassName(eRef.definingClass)},${eRef.name},${descriptorToClassName(bRef.definingClass)},${bRef.name}"
            }
        }?.let { bind("getMarsRemoveConfig" to it) }

        // 15. RemoteMediaModel & GlideSingleton
        allClasses.values.firstNotNullOfOrNull { cd ->
            val toStr = cd.methods.firstOrNull { it.name == "toString" } ?: return@firstNotNullOfOrNull null
            if (toStr.stringConstants().none { "RemoteMediaModel" in it }) return@firstNotNullOfOrNull null
            cd.methods.firstOrNull {
                it.name == "<init>" && it.parameters.size == 3 && it.parameters[0].type == "Ljava/lang/String;" &&
                    it.parameters[1].type == "I" && it.parameters[2].type.startsWith("L")
            }?.let { cd.type to it.parameters[2].type }
        }?.let { (m, opts) -> bind("getRemoteMediaModelClass" to descriptorToClassName(m), "getRemoteMediaOptionsClass" to descriptorToClassName(opts)) }

        allClasses.values.firstNotNullOfOrNull { cd ->
            cd.methods.firstOrNull { it.referencesString("You cannot start a load on a null Context") }?.let { Triple(cd.type, it.name, it.returnType) }
        }?.let { (retCls, retM, reqMgrType) ->
            allClasses.values.firstOrNull { cd ->
                cd.type != retCls && cd.methods.any { m ->
                    Modifier.isStatic(m.accessFlags) && m.parameters.size == 1 && m.parameters[0].type == "Landroid/content/Context;" &&
                        m.returnType == reqMgrType && m.methodRefs().any { it.definingClass == retCls && it.name == retM }
                }
            }?.let { bind("getGlideSingletonClass" to descriptorToClassName(it.type)) }
        }

        // 16. Manual Backup Upload Scheduler & DedupKey
        // Several enums carry MANUAL_BACKUP (8.3.0 has a second, logging-side one), so the attribution
        // enum is taken from the options constructor instead of from the first enum that matches.
        fun isManualBackupEnum(desc: String) = allClasses[desc]?.methods?.any {
            it.name == "<clinit>" && it.referencesString("MANUAL_BACKUP")
        } == true
        val uploadOptionsCtor = allClasses.values.firstNotNullOfOrNull { cd ->
            if (cd.methods.none { m -> m.name == "toString" && m.stringConstants().any { "UploadRequestOptions(uploadAttribution=" in it } }) {
                return@firstNotNullOfOrNull null
            }
            cd.methods.firstOrNull { m ->
                m.name == "<init>" && m.parameters.size == 7 && isManualBackupEnum(m.parameters[0].type) &&
                    m.parameters[1].type == "Z" && m.parameters[2].type == "Z" && m.parameters[3].type == "I" &&
                    m.parameters[4].type == "Z" && m.parameters[5].type == "Z" && m.parameters[6].type == "I"
            }?.let { cd.type to it.parameters[0].type }
        }
        val uploadAttrDesc = uploadOptionsCtor?.second
        if (!uploadAttrDesc.isNullOrEmpty()) {
            bind("getUploadAttributionClass" to descriptorToClassName(uploadAttrDesc))
            val uploadOptionsDesc = uploadOptionsCtor.first
            if (!uploadOptionsDesc.isNullOrEmpty()) {
                bind("getUploadOptionsClass" to descriptorToClassName(uploadOptionsDesc))
                allClasses.values.firstNotNullOfOrNull { cd ->
                    val schedM = cd.methods.firstOrNull {
                        it.parameters.size == 3 && it.parameters[0].type == "I" && it.parameters[1].type == "Ljava/util/Collection;" &&
                            it.parameters[2].type == uploadOptionsDesc && it.returnType == "J"
                    } ?: return@firstNotNullOfOrNull null
                    val cancelM = cd.methods.firstOrNull {
                        it.parameters.size == 4 && it.parameters[0].type == "I" && it.parameters[1].type == "Ljava/util/Collection;" &&
                            it.parameters[2].type == "Z" && it.parameters[3].type.startsWith("L") && it.returnType == "V" &&
                            allClasses[it.parameters[3].type]?.methods?.any { cm -> cm.name == "<clinit>" && cm.referencesString("CANCELLED_BY_USER") } == true
                    } ?: return@firstNotNullOfOrNull null
                    Triple(cd.type, schedM.name, cancelM)
                }?.let { (schedCls, schedM, cancelM) ->
                    bind(
                        "getUploadSchedulerClass" to descriptorToClassName(schedCls),
                        "getUploadScheduleMethod" to schedM,
                        "getUploadCancelMethod" to cancelM.name,
                        "getUploadCancellationClass" to descriptorToClassName(cancelM.parameters[3].type),
                    )
                }
            }
        }
        allClasses.values.firstNotNullOfOrNull { cd ->
            if (cd.methods.none { it.name == "<init>" && it.parameters.size == 1 && it.parameters[0].type == "Ljava/lang/String;" && it.referencesString("Null dedupKeyString") }) {
                return@firstNotNullOfOrNull null
            }
            cd.methods.firstOrNull {
                Modifier.isStatic(it.accessFlags) && it.parameters.size == 1 && it.parameters[0].type == "Ljava/lang/String;" && it.returnType == cd.type
            }?.let { descriptorToClassName(cd.type) to it.name }
        }?.let { (cls, m) -> bind("getDedupKeyClass" to cls, "getDedupKeyFactoryMethod" to m) }

        // Optional album-screen shortcut (OFF by default at runtime). A build whose album screen
        // does not match keeps the Toolkit and only loses the shortcut.
        AlbumActivityOnCreateFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static { p0 }, $ALBUM_SHORTCUT_CLASS->onAlbumCreate(Landroid/app/Activity;)V",
        ) ?: logger.warning("Album screen not found; the Toolkit button in albums is unavailable on this build")

        logger.info("Bound Toolkit symbols dynamically for target APK (serviceLocator=$serviceLocatorClass#$serviceLocatorMethod)")
        setExtensionIsPatchIncluded(TOOLKIT_BINDINGS_CLASS)
    }
}
