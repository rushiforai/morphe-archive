package app.morphe.patches.googlephotos.misc.flags

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.lang.reflect.Modifier
import java.util.logging.Logger

private const val TOOLKIT_BINDINGS_CLASS =
    "Lapp/morphe/extension/shared/patches/toolkit/ToolkitBindings;"

private fun descriptorToClassName(descriptor: String?): String {
    if (descriptor == null) return ""
    return if (descriptor.startsWith("L") && descriptor.endsWith(";")) {
        descriptor.substring(1, descriptor.length - 1).replace('/', '.')
    } else {
        descriptor
    }
}

private fun Method.stringConstants(): Sequence<String> =
    implementation?.instructions?.asSequence()
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? StringReference }
        ?.map { it.string }
        ?: emptySequence()

private fun Method.methodRefs(): Sequence<MethodReference> =
    implementation?.instructions?.asSequence()
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        ?: emptySequence()

/**
 * Dynamically resolves obfuscated Google Photos internal symbols at patch time
 * against the exact APK being patched and binds them into [ToolkitBindings].
 */
@Suppress("unused")
val toolkitBindingsPatch = bytecodePatch(
    name = "Storage toolkit",
    description = "Adds Free up Google storage (Safe Offload), Find duplicates, and the resumable export queue to Morphe settings.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(settingsPatch)

    execute {
        val logger = Logger.getLogger("ToolkitBindingsPatch")
        val bindingsClass = mutableClassDefBy(TOOLKIT_BINDINGS_CLASS)

        fun bind(methodName: String, value: String?) {
            if (value.isNullOrEmpty()) {
                logger.warning("ToolkitBindingsPatch: unresolved binding for $methodName")
                return
            }
            val getter = bindingsClass.methods.firstOrNull { it.name == methodName }
                ?: throw PatchException("ToolkitBindings has no $methodName")
            getter.returnEarly(value)
        }

        // Build fast lookup tables excluding Morphe extension classes.
        val allClasses = mutableMapOf<String, ClassDef>()
        classDefForEach { cd ->
            if (!cd.type.startsWith("Lapp/morphe/")) {
                allClasses[cd.type] = cd
            }
        }

        // 1. Service Locator (from ArchiveTask.a or RestoreActionTask.a: (Context, Class) -> Object)
        var serviceLocatorClass = ""
        var serviceLocatorMethod = ""
        val archiveTask = allClasses["Lcom/google/android/apps/photos/archive/ArchiveTask;"]
        val restoreTask = allClasses["Lcom/google/android/apps/photos/trash/restore/RestoreActionTask;"]
        for (taskCd in listOfNotNull(archiveTask, restoreTask)) {
            val mA = taskCd.methods.firstOrNull { it.name == "a" && it.parameters.size == 1 }
            val slRef = mA?.methodRefs()?.firstOrNull { ref ->
                ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    ref.parameterTypes[1].toString() == "Ljava/lang/Class;" &&
                    ref.returnType == "Ljava/lang/Object;"
            }
            if (slRef != null) {
                serviceLocatorClass = descriptorToClassName(slRef.definingClass)
                serviceLocatorMethod = slRef.name
                break
            }
        }
        if (serviceLocatorClass.isEmpty()) {
            outer@ for (cd in allClasses.values) {
                for (m in cd.methods) {
                    if (Modifier.isStatic(m.accessFlags) &&
                        m.name == "e" &&
                        m.parameters.size == 2 &&
                        m.parameters[0].type == "Landroid/content/Context;" &&
                        m.parameters[1].type == "Ljava/lang/Class;" &&
                        m.returnType == "Ljava/lang/Object;"
                    ) {
                        serviceLocatorClass = descriptorToClassName(cd.type)
                        serviceLocatorMethod = m.name
                        break@outer
                    }
                }
            }
        }
        bind("getServiceLocatorClass", serviceLocatorClass)
        bind("getServiceLocatorMethod", serviceLocatorMethod)

        // 2. ActionWrapper & ActionInterface
        val actionWrapper = allClasses["Lcom/google/android/apps/photos/actionqueue/ActionWrapper;"]
        var actionInterfaceDesc = ""
        if (actionWrapper != null) {
            val initMethod = actionWrapper.methods.firstOrNull {
                it.name == "<init>" && it.parameters.size == 2 && it.parameters[0].type == "I"
            }
            if (initMethod != null) {
                actionInterfaceDesc = initMethod.parameters[1].type
                bind("getActionInterfaceClass", descriptorToClassName(actionInterfaceDesc))
            }
        }

        // 3. TaskRunner: static (Context, TaskBase) -> TaskResult where TaskBase = ActionWrapper.superclass
        val taskBaseDesc = actionWrapper?.superclass.orEmpty()
        val taskResultDesc = actionWrapper?.methods
            ?.firstOrNull { it.name == "a" && it.parameters.size == 1 && it.parameters[0].type == "Landroid/content/Context;" }
            ?.returnType.orEmpty()
        var taskRunnerClass = ""
        if (taskBaseDesc.isNotEmpty() && taskResultDesc.isNotEmpty()) {
            outerTr@ for (cd in allClasses.values) {
                for (m in cd.methods) {
                    if (Modifier.isStatic(m.accessFlags) &&
                        m.parameters.size == 2 &&
                        m.parameters[0].type == "Landroid/content/Context;" &&
                        m.parameters[1].type == taskBaseDesc &&
                        m.returnType == taskResultDesc
                    ) {
                        taskRunnerClass = descriptorToClassName(cd.type)
                        break@outerTr
                    }
                }
            }
        }
        if (taskRunnerClass.isEmpty()) {
            val updateFolderStatus =
                allClasses["Lcom/google/android/apps/photos/folderstatus/mixin/UpdateFolderStatusTask;"]
            if (updateFolderStatus != null) {
                for (m in updateFolderStatus.methods) {
                    val trRef = m.methodRefs().firstOrNull { ref ->
                        ref.parameterTypes.size == 2 &&
                            ref.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                            (taskBaseDesc.isEmpty() || ref.parameterTypes[1].toString() == taskBaseDesc)
                    }
                    if (trRef != null) {
                        taskRunnerClass = descriptorToClassName(trRef.definingClass)
                        break
                    }
                }
            }
        }
        bind("getTaskRunnerClass", taskRunnerClass)

        // 4. MediaCollection interface, from the TrashCore collection's interfaces
        var mediaCollIface = ""
        for (cd in allClasses.values) {
            val eMethod = cd.methods.firstOrNull {
                it.name == "e" && it.parameters.isEmpty() && it.returnType == "Ljava/lang/String;"
            } ?: continue
            if (eMethod.stringConstants().any { it == "com.google.android.apps.photos.trash.data.TrashCore" }) {
                mediaCollIface = cd.interfaces.firstOrNull { !it.startsWith("Landroid/") }.orEmpty()
                if (mediaCollIface.isNotEmpty()) break
            }
        }

        // 5. KeysMediaCollection
        if (mediaCollIface.isNotEmpty()) {
            outerKeys@ for (cd in allClasses.values) {
                if (!cd.interfaces.contains(mediaCollIface)) continue
                for (m in cd.methods) {
                    if (Modifier.isStatic(m.accessFlags) &&
                        m.returnType == mediaCollIface &&
                        m.parameters.size == 2 &&
                        m.parameters[0].type == "I" &&
                        (m.parameters[1].type == "Ljava/util/List;" || m.parameters[1].type == "Ljava/util/Collection;")
                    ) {
                        bind("getKeysCollectionClass", descriptorToClassName(cd.type))
                        bind("getKeysCollectionMethod", m.name)
                        val ctor = cd.methods.firstOrNull {
                            it.name == "<init>" && it.parameters.size == 1 && it.parameters[0].type != "Landroid/os/Parcel;"
                        }
                        if (ctor != null) {
                            bind("getKeysCollectionBuilder", descriptorToClassName(ctor.parameters[0].type))
                        }
                        break@outerKeys
                    }
                }
            }
        }

        // 6. CoreMediaLoader & FeaturesRequest (anchored via MoveToTrashActionWrapper / RestoreActionTask -> zgu.f)
        var coreMediaLoaderDesc = ""
        var featuresRequestDesc = ""
        val moveToTrashWrapper = allClasses["Lcom/google/android/apps/photos/trash/MoveToTrashActionWrapper;"]
        for (taskCd in listOfNotNull(moveToTrashWrapper, restoreTask)) {
            val mA = taskCd.methods.firstOrNull { it.name == "a" && it.parameters.size == 1 }
            val loaderRef = mA?.methodRefs()?.firstOrNull { ref ->
                ref.parameterTypes.size == 3 &&
                    ref.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    ref.parameterTypes[1].toString() == "Ljava/lang/Class;" &&
                    ref.parameterTypes[2].toString() == "Ljava/util/Collection;"
            }
            if (loaderRef != null) {
                coreMediaLoaderDesc = loaderRef.definingClass
                break
            }
        }
        if (coreMediaLoaderDesc.isNotEmpty()) {
            val loaderCd = allClasses[coreMediaLoaderDesc]
            if (loaderCd != null) {
                bind("getCoreMediaLoaderClass", descriptorToClassName(coreMediaLoaderDesc))
                for (m in loaderCd.methods) {
                    if (Modifier.isStatic(m.accessFlags) &&
                        m.returnType == "Ljava/util/List;" &&
                        m.parameters.size == 3 &&
                        m.parameters[0].type == "Landroid/content/Context;" &&
                        (mediaCollIface.isEmpty() || m.parameters[1].type == mediaCollIface) &&
                        !m.parameters[2].type.startsWith("Ljava/")
                    ) {
                        val featReqDesc = m.parameters[2].type
                        val featReqCd = allClasses[featReqDesc]
                        if (featReqCd != null && featReqCd.interfaces.contains("Landroid/os/Parcelable;")) {
                            featuresRequestDesc = featReqDesc
                            bind("getFeaturesRequestClass", descriptorToClassName(featReqDesc))
                            break
                        }
                    }
                }
            }
        }

        // 7. LocalId (from DeleteSharedCollectionTask)
        val deleteSharedColl =
            allClasses["Lcom/google/android/apps/photos/album/removealbum/DeleteSharedCollectionTask;"]
        if (deleteSharedColl != null) {
            val ctor = deleteSharedColl.methods.firstOrNull {
                it.name == "<init>" && it.parameters.size >= 2 && it.parameters[0].type == "I"
            }
            if (ctor != null) {
                bind("getLocalIdClass", descriptorToClassName(ctor.parameters[1].type))
            }
        }

        // 8. Trash Source Helper & MoveToTrashAction (bmpy.r)
        var sourceTypeDesc = ""
        // Classes of the trash path, scanned in step 8b for the trash features request.
        val trashScan = LinkedHashMap<String, ClassDef>()
        fun scanLater(cd: ClassDef?) {
            if (cd != null) trashScan.putIfAbsent(cd.type, cd)
        }
        scanLater(moveToTrashWrapper)
        if (moveToTrashWrapper != null) {
            val wInit = moveToTrashWrapper.methods.firstOrNull {
                it.name == "<init>" && it.parameters.size >= 4 && it.parameters[0].type == "I"
            }
            if (wInit != null) {
                sourceTypeDesc = wInit.parameters[3].type
            }
            val mA = moveToTrashWrapper.methods.firstOrNull { it.name == "a" && it.parameters.size == 1 }
            val svcRef = mA?.methodRefs()?.firstOrNull { ref ->
                ref.parameterTypes.size == 5 &&
                    ref.parameterTypes[0].toString() == "I" &&
                    ref.parameterTypes[1].toString() == "Ljava/util/Collection;"
            }
            if (svcRef != null) {
                val svcIfaceDesc = svcRef.definingClass
                val svcImpl = allClasses.values.firstOrNull { it.interfaces.contains(svcIfaceDesc) }
                scanLater(svcImpl)
                val implMethod = svcImpl?.methods?.firstOrNull { it.name == svcRef.name }
                val trashActionRef = implMethod?.methodRefs()?.firstOrNull { ref ->
                    ref.parameterTypes.size == 6 &&
                        ref.parameterTypes[0].toString() == "I" &&
                        ref.parameterTypes[1].toString() == "Ljava/util/Collection;" &&
                        (sourceTypeDesc.isEmpty() || ref.parameterTypes[5].toString() == sourceTypeDesc)
                }
                if (trashActionRef != null) {
                    scanLater(allClasses[trashActionRef.definingClass])
                    bind("getMoveToTrashActionClass", descriptorToClassName(trashActionRef.definingClass))
                    bind("getMoveToTrashActionMethod", trashActionRef.name)
                }
            }
        }
        if (restoreTask != null) {
            val mA = restoreTask.methods.firstOrNull { it.name == "a" && it.parameters.size == 1 }
            val srcRef = mA?.methodRefs()?.firstOrNull { ref ->
                ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    (sourceTypeDesc.isEmpty() || ref.returnType == sourceTypeDesc) &&
                    !ref.returnType.startsWith("Ljava/") &&
                    ref.returnType != "V"
            }
            if (srcRef != null) {
                bind("getMoveToTrashSourceHelperClass", descriptorToClassName(srcRef.definingClass))
                bind("getMoveToTrashSourceHelperMethod", srcRef.name)
            }
        }

        scanLater(restoreTask)

        // 8b. The trash features request: the static field of a Photos class (`AllMoveToTrash`) that
        // the trash path reads, typed as the loader's features request. Its class name changes with
        // every Photos build, so a fixed name goes stale; the runtime tries these in order.
        if (featuresRequestDesc.isNotEmpty()) {
            val providers = LinkedHashSet<String>()
            fun scan(cd: ClassDef) {
                for (m in cd.methods) {
                    val instructions = m.implementation?.instructions ?: continue
                    for (insn in instructions) {
                        if (insn.opcode != Opcode.SGET_OBJECT) continue
                        val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
                            ?: continue
                        if (field.type == featuresRequestDesc &&
                            field.definingClass != featuresRequestDesc
                        ) {
                            providers.add("${descriptorToClassName(field.definingClass)}:${field.name}")
                        }
                    }
                }
            }
            trashScan.values.toList().forEach(::scan)
            // Anything else in Photos' trash package comes after the classes on the trash path.
            allClasses.values
                .filter {
                    it.type.startsWith("Lcom/google/android/apps/photos/trash/") &&
                        it.type !in trashScan
                }
                .forEach(::scan)
            logger.info("ToolkitBindingsPatch: trash features providers: $providers")
            bind("getTrashFeaturesProviders", providers.joinToString(","))
        }

        // 9. Archive service (from ArchiveTask.a) and undo action, to archive an offloaded copy
        var archiveServiceDesc = ""
        if (archiveTask != null) {
            val mA = archiveTask.methods.firstOrNull { it.name == "a" && it.parameters.size == 1 }
            val archRef = mA?.methodRefs()?.firstOrNull { ref ->
                ref.parameterTypes.size == 4 &&
                    ref.parameterTypes[0].toString() == "I" &&
                    ref.parameterTypes[1].toString() == "Ljava/util/List;" &&
                    ref.parameterTypes[2].toString() == "Z" &&
                    ref.parameterTypes[3].toString() == "I"
            }
            if (archRef != null) {
                archiveServiceDesc = archRef.definingClass
                bind("getArchiveServiceClass", descriptorToClassName(archiveServiceDesc))
                bind("getArchiveServiceMethod", archRef.name)
            }
        }

        val mediaUndoTask = allClasses["Lcom/google/android/apps/photos/undoaction/MediaUndoActionTask;"]
        val undoActionIface = mediaUndoTask?.methods?.firstOrNull {
            it.name == "<init>" && it.parameters.size == 4
        }?.parameters?.get(1)?.type.orEmpty()

        var archiveUndoActionClass = ""
        for (cd in allClasses.values) {
            val mixinMatch = cd.methods.any { m ->
                m.stringConstants().any { it.contains("UndoableSetArchiveStateAction") }
            }
            if (mixinMatch) {
                for (m in cd.methods) {
                    val shnRef = m.methodRefs().firstOrNull { ref ->
                        ref.name == "<init>" &&
                            ref.parameterTypes.size == 5 &&
                            ref.parameterTypes[0].toString() == "I" &&
                            ref.parameterTypes[1].toString() == "Z" &&
                            ref.parameterTypes[2].toString() == "I" &&
                            ref.parameterTypes[4].toString() == "Ljava/lang/String;" &&
                            (undoActionIface.isEmpty() ||
                                allClasses[ref.definingClass]?.interfaces?.contains(undoActionIface) == true)
                    }
                    if (shnRef != null) {
                        archiveUndoActionClass = descriptorToClassName(shnRef.definingClass)
                        break
                    }
                }
                if (archiveUndoActionClass.isNotEmpty()) break
            }
        }
        if (archiveUndoActionClass.isEmpty() && undoActionIface.isNotEmpty() && archiveServiceDesc.isNotEmpty()) {
            for (cd in allClasses.values) {
                if (!cd.interfaces.contains(undoActionIface)) continue
                val callsArchiveSvc = cd.methods.any { m ->
                    m.methodRefs().any { it.definingClass == archiveServiceDesc }
                }
                if (callsArchiveSvc) {
                    archiveUndoActionClass = descriptorToClassName(cd.type)
                    break
                }
            }
        }
        bind("getArchiveUndoActionClass", archiveUndoActionClass)

        // 10. The album builder, to add an offloaded copy to its original's albums
        allClasses["Lcom/google/android/apps/photos/album/tasks/AddMediaToAlbumTask;"]
            ?.methods?.firstOrNull { it.name == "<init>" && it.parameters.size == 1 }
            ?.let { bind("getAddMediaToAlbumBuilderClass", descriptorToClassName(it.parameters[0].type)) }

        // 11. GlideSingleton
        var retrieverClass = ""
        var retrieverMethod = ""
        var requestManagerType = ""
        outerGlide@ for (cd in allClasses.values) {
            for (m in cd.methods) {
                if (m.stringConstants().any { it == "You cannot start a load on a null Context" }) {
                    retrieverClass = cd.type
                    retrieverMethod = m.name
                    requestManagerType = m.returnType
                    break@outerGlide
                }
            }
        }
        if (retrieverClass.isNotEmpty()) {
            outerGlide2@ for (cd in allClasses.values) {
                if (cd.type == retrieverClass) continue
                for (m in cd.methods) {
                    if (Modifier.isStatic(m.accessFlags) &&
                        m.parameters.size == 1 &&
                        m.parameters[0].type == "Landroid/content/Context;" &&
                        m.returnType == requestManagerType &&
                        m.methodRefs().any { it.definingClass == retrieverClass && it.name == retrieverMethod }
                    ) {
                        bind("getGlideSingletonClass", descriptorToClassName(cd.type))
                        break@outerGlide2
                    }
                }
            }
        }

        // 12. Manual backup scheduler (Safe Offload re-upload & cancel)
        val manualBackupEnums = allClasses.values.filter { cd ->
            cd.superclass == "Ljava/lang/Enum;" &&
                cd.methods.any { m -> m.name == "<clinit>" && m.stringConstants().any { it == "MANUAL_BACKUP" } }
        }.map { it.type }.toSet()
        val cancelEnums = allClasses.values.filter { cd ->
            cd.superclass == "Ljava/lang/Enum;" &&
                cd.methods.any { m -> m.name == "<clinit>" && m.stringConstants().any { it == "CANCELLED_BY_USER" } }
        }.map { it.type }.toSet()

        var priorityDesc = ""
        var optionsDesc = ""
        for (cd in allClasses.values) {
            val ctor = cd.methods.firstOrNull { m ->
                m.name == "<init>" &&
                    m.parameterTypes.size == 7 &&
                    m.parameterTypes[0].toString() in manualBackupEnums &&
                    m.parameterTypes.drop(1).map { it.toString() } == listOf("Z", "Z", "I", "Z", "Z", "I")
            } ?: continue
            priorityDesc = ctor.parameterTypes[0].toString()
            optionsDesc = cd.type
            break
        }

        var cancellationDesc = ""
        var schedulerDesc = ""
        var startMethod = ""
        var cancelMethod = ""
        if (optionsDesc.isNotEmpty() && cancelEnums.isNotEmpty()) {
            for (cd in allClasses.values) {
                val start = cd.methods.firstOrNull { m ->
                    m.parameterTypes.map { it.toString() } ==
                        listOf("I", "Ljava/util/Collection;", optionsDesc)
                } ?: continue
                val cancel = cd.methods.firstOrNull { m ->
                    m.parameterTypes.size == 4 &&
                        m.parameterTypes[0].toString() == "I" &&
                        m.parameterTypes[1].toString() == "Ljava/util/Collection;" &&
                        m.parameterTypes[2].toString() == "Z" &&
                        m.parameterTypes[3].toString() in cancelEnums
                } ?: continue
                schedulerDesc = cd.type
                startMethod = start.name
                cancelMethod = cancel.name
                cancellationDesc = cancel.parameterTypes[3].toString()
                break
            }
        }

        var dedupKeyDesc = ""
        var dedupKeyFactory = ""
        if (schedulerDesc.isNotEmpty() && startMethod.isNotEmpty()) {
            // Find the element type passed to scheduler.startMethod(I, Collection, options):
            // 1) Any caller of scheduler.startMethod that invokes a static (String) -> T factory, or
            // 2) Any implementation of scheduler.startMethod that casts elements to T where T has a
            //    static (String) -> T factory.
            fun findStringFactory(typeDesc: String): String? {
                val cand = allClasses[typeDesc] ?: return null
                return cand.methods.firstOrNull { m ->
                    Modifier.isStatic(m.accessFlags) &&
                        m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                        m.returnType == cand.type
                }?.name
            }

            outerDedup@ for (cd in allClasses.values) {
                for (m in cd.methods) {
                    val refs = m.methodRefs()
                    val callsStart = refs.any {
                        it.definingClass == schedulerDesc && it.name == startMethod
                    }
                    if (!callsStart) continue
                    for (ref in refs) {
                        if (ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                            ref.returnType == ref.definingClass &&
                            !ref.definingClass.startsWith("Ljava/") &&
                            !ref.definingClass.startsWith("Landroid/") &&
                            findStringFactory(ref.definingClass) == ref.name
                        ) {
                            dedupKeyDesc = ref.definingClass
                            dedupKeyFactory = ref.name
                            break@outerDedup
                        }
                    }
                }
            }

            if (dedupKeyDesc.isEmpty()) {
                outerImpl@ for (cd in allClasses.values) {
                    if (cd.type != schedulerDesc && !cd.interfaces.contains(schedulerDesc)) continue
                    for (m in cd.methods) {
                        val impl = m.implementation ?: continue
                        for (inst in impl.instructions) {
                            val ref = (inst as? ReferenceInstruction)?.reference
                            val typeDesc = (ref as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type
                                ?: continue
                            if (typeDesc.startsWith("Ljava/") || typeDesc.startsWith("Landroid/")) continue
                            val factory = findStringFactory(typeDesc) ?: continue
                            dedupKeyDesc = typeDesc
                            dedupKeyFactory = factory
                            break@outerImpl
                        }
                    }
                }
            }
        }
        bind("getManualBackupSchedulerClass", descriptorToClassName(schedulerDesc))
        bind("getManualBackupStartMethod", startMethod)
        bind("getManualBackupCancelMethod", cancelMethod)
        bind("getManualBackupOptionsClass", descriptorToClassName(optionsDesc))
        bind("getManualBackupPriorityClass", descriptorToClassName(priorityDesc))
        bind("getManualBackupCancellationClass", descriptorToClassName(cancellationDesc))
        bind("getDedupKeyClass", descriptorToClassName(dedupKeyDesc))
        bind("getDedupKeyFactoryMethod", dedupKeyFactory)

        logger.info("Bound Toolkit symbols dynamically for target APK (serviceLocator=$serviceLocatorClass#$serviceLocatorMethod)")
        setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/toolkit/ToolkitBindings;")
    }
}
