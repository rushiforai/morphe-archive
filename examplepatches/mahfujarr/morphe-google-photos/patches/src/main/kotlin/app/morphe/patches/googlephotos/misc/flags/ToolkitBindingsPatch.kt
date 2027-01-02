package app.morphe.patches.googlephotos.misc.flags

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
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

private fun Method.fieldRefs(): Sequence<FieldReference> =
    implementation?.instructions?.asSequence()
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?: emptySequence()

/**
 * Finds the features request Photos' own move-to-trash provider loads its media with, as
 * (class, static field). The provider throws on media loaded without those features.
 */
internal fun resolveTrashFeaturesField(provider: ClassDef?, featuresRequest: String): Pair<String, String>? {
    if (provider == null || featuresRequest.isEmpty()) return null
    return provider.staticFields
        .firstOrNull { Modifier.isPublic(it.accessFlags) && it.type == featuresRequest }
        ?.let { provider.type to it.name }
}

/** Photos 8.4.0 also has a CachedDedupKeyFeature, which its loaders do not fill in. */
internal fun isDedupKeyFeatureLabel(label: String) = label.startsWith("DedupKeyFeature")

/**
 * Dynamically resolves obfuscated Google Photos internal symbols at patch time
 * against the exact APK being patched and binds them into [ToolkitBindings].
 */
@Suppress("unused")
val toolkitBindingsPatch = bytecodePatch(
    name = "Google Photos toolkit",
    description = "Enables the Native Media Toolkit, Safe Offload, Storage Cleaner, and resumable Batch Export Queue " +
        "inside Morphe Settings.",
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
                ?: throw PatchException("ToolkitBindings missing getter: $methodName")
            getter.returnEarly(value)
        }

        // Build fast lookup tables excluding Morphe extension classes.
        val allClasses = mutableMapOf<String, ClassDef>()
        classDefForEach { cd ->
            if (!cd.type.startsWith("Lapp/morphe/")) {
                allClasses[cd.type] = cd
            }
        }

        fun getAllInterfaces(rootIface: String): Set<String> {
            val visited = LinkedHashSet<String>()
            val queue = ArrayDeque<String>()
            queue.add(rootIface)
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                if (visited.add(curr)) {
                    allClasses[curr]?.interfaces?.forEach { queue.add(it) }
                }
            }
            return visited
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
        var taskRunnerMethod = ""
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
                        taskRunnerMethod = m.name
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
                        taskRunnerMethod = trRef.name
                        break
                    }
                }
            }
        }
        bind("getTaskRunnerClass", taskRunnerClass)
        bind("getTaskRunnerSyncMethod", taskRunnerMethod)

        // 4. ActionQueue Flusher (short class with <init>(int, long) and a(Context) -> boolean)
        for (cd in allClasses.values) {
            if (cd.type.length > 10) continue
            val hasCtor = cd.methods.any {
                it.name == "<init>" && it.parameters.size == 2 &&
                    it.parameters[0].type == "I" && it.parameters[1].type == "J"
            }
            val hasFlush = cd.methods.any {
                it.name == "a" && it.parameters.size == 1 &&
                    it.parameters[0].type == "Landroid/content/Context;"
            }
            if (hasCtor && hasFlush) {
                bind("getActionFlusherClass", descriptorToClassName(cd.type))
                break
            }
        }

        // 5. ImmutableList (obfuscated Guava copyOf)
        for (cd in allClasses.values) {
            if (!cd.interfaces.contains("Ljava/util/List;") || !cd.interfaces.contains("Ljava/util/RandomAccess;")) {
                continue
            }
            val hasSerializedForm = cd.methods.any { m ->
                m.name == "readObject" && m.stringConstants().any { it == "Use SerializedForm" }
            }
            if (hasSerializedForm) {
                val copyMethod = cd.methods.firstOrNull { m ->
                    Modifier.isStatic(m.accessFlags) &&
                        m.parameters.size == 1 &&
                        m.parameters[0].type == "Ljava/util/Collection;" &&
                        m.returnType == cd.type
                }
                if (copyMethod != null) {
                    bind("getImmutableListClass", descriptorToClassName(cd.type))
                    bind("getImmutableListCopyMethod", copyMethod.name)
                    break
                }
            }
        }

        // 6. MediaCollection interface, Feature interface, TrashCollection, MarsCollection
        var mediaCollIface = ""
        var trashCollectionDesc = ""
        var marsCollectionDesc = ""
        for (cd in allClasses.values) {
            val eMethod = cd.methods.firstOrNull {
                it.name == "e" && it.parameters.isEmpty() && it.returnType == "Ljava/lang/String;"
            } ?: continue
            for (str in eMethod.stringConstants()) {
                when (str) {
                    "com.google.android.apps.photos.trash.data.TrashCore" -> {
                        if (mediaCollIface.isEmpty()) {
                            mediaCollIface = cd.interfaces.firstOrNull { !it.startsWith("Landroid/") }.orEmpty()
                        }
                        if (cd.methods.any { it.name == "<init>" && it.parameters.size == 1 && it.parameters[0].type == "I" }) {
                            trashCollectionDesc = cd.type
                        }
                    }
                    "com.google.android.apps.photos.mars.data.core" -> {
                        if (cd.methods.any { it.name == "<init>" && it.parameters.size == 1 && it.parameters[0].type == "I" }) {
                            marsCollectionDesc = cd.type
                        }
                    }
                }
            }
        }
        bind("getTrashCollectionClass", descriptorToClassName(trashCollectionDesc))
        bind("getMarsCollectionClass", descriptorToClassName(marsCollectionDesc))

        if (trashCollectionDesc.isNotEmpty()) {
            outerTrash@ for (cd in allClasses.values) {
                if (cd.type.length > 10) continue
                for (m in cd.methods) {
                    if (Modifier.isStatic(m.accessFlags) &&
                        m.parameters.size == 1 &&
                        m.parameters[0].type == "I" &&
                        m.methodRefs().any { it.name == "<init>" && it.definingClass == trashCollectionDesc }
                    ) {
                        bind("getTrashFactoryClass", descriptorToClassName(cd.type))
                        bind("getTrashFactoryMethod", m.name)
                        break@outerTrash
                    }
                }
            }
        }

        var featureIface = ""
        if (mediaCollIface.isNotEmpty()) {
            for (ifc in getAllInterfaces(mediaCollIface)) {
                val bMethod = allClasses[ifc]?.methods?.firstOrNull {
                    it.name == "b" && it.parameters.size == 1 && it.parameters[0].type == "Ljava/lang/Class;"
                }
                if (bMethod != null) {
                    featureIface = bMethod.returnType
                    break
                }
            }
        }

        // 7. KeysMediaCollection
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

        // 8. CoreMediaLoader & FeaturesRequest (anchored via MoveToTrashActionWrapper / RestoreActionTask -> zgu.f)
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
                            bind("getCoreMediaLoaderMethod", m.name)
                            bind("getFeaturesRequestClass", descriptorToClassName(featReqDesc))
                            for (bCand in allClasses.values) {
                                if (bCand.type.length > 10) continue
                                val hasBoolCtor = bCand.methods.any {
                                    it.name == "<init>" && it.parameters.size == 1 && it.parameters[0].type == "Z"
                                }
                                val returnsFeatReq = bCand.methods.any {
                                    it.name == "a" && it.parameters.isEmpty() && it.returnType == featReqDesc
                                }
                                if (hasBoolCtor && returnsFeatReq) {
                                    bind("getFeaturesRequestBuilderClass", descriptorToClassName(bCand.type))
                                    break
                                }
                            }
                            break
                        }
                    }
                }
            }
        }

        // 9. DedupKeyFeature & RemoteMediaKeyFeature
        if (featureIface.isNotEmpty()) {
            var foundDedup = false
            var foundRemoteKey = false
            for (cd in allClasses.values) {
                if (!cd.interfaces.contains(featureIface)) continue
                val toStr = cd.methods.firstOrNull { it.name == "toString" } ?: continue
                for (s in toStr.stringConstants()) {
                    if (!foundDedup && isDedupKeyFeatureLabel(s)) {
                        bind("getDedupKeyFeatureClass", descriptorToClassName(cd.type))
                        foundDedup = true
                    } else if (!foundRemoteKey && s.contains("CloudKeyFeature")) {
                        bind("getRemoteMediaKeyFeatureClass", descriptorToClassName(cd.type))
                        foundRemoteKey = true
                    }
                }
                if (foundDedup && foundRemoteKey) break
            }
        }

        // 10. LocalId (from DeleteSharedCollectionTask)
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

        // 11. Trash Source Helper, MoveToTrashAction (bmpy.r), & Restore Service
        var sourceTypeDesc = ""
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
                val trashFeatures = resolveTrashFeaturesField(svcImpl, featuresRequestDesc)
                bind("getTrashFeaturesClass", descriptorToClassName(trashFeatures?.first))
                bind("getTrashFeaturesField", trashFeatures?.second)
                val implMethod = svcImpl?.methods?.firstOrNull { it.name == svcRef.name }
                val trashActionRef = implMethod?.methodRefs()?.firstOrNull { ref ->
                    ref.parameterTypes.size == 6 &&
                        ref.parameterTypes[0].toString() == "I" &&
                        ref.parameterTypes[1].toString() == "Ljava/util/Collection;" &&
                        (sourceTypeDesc.isEmpty() || ref.parameterTypes[5].toString() == sourceTypeDesc)
                }
                if (trashActionRef != null) {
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
            val restoreRef = mA?.methodRefs()?.firstOrNull { ref ->
                ref.parameterTypes.size == 4 &&
                    ref.parameterTypes[0].toString() == "I" &&
                    ref.parameterTypes[1].toString() == "Ljava/util/Collection;" &&
                    ref.parameterTypes[2].toString() == "Z"
            }
            if (restoreRef != null) {
                val restoreIfaceDesc = restoreRef.definingClass
                bind("getRestoreServiceClass", descriptorToClassName(restoreIfaceDesc))
                val restoreImpl = allClasses.values.firstOrNull {
                    it.interfaces.contains(restoreIfaceDesc) &&
                        it.methods.any { cm ->
                            cm.name == "<init>" && cm.parameters.size == 1 &&
                                cm.parameters[0].type == "Landroid/content/Context;"
                        }
                }
                if (restoreImpl != null) {
                    bind("getRestoreImplClass", descriptorToClassName(restoreImpl.type))
                }
            }
        }

        // 12. Archive Service (from ArchiveTask.a), Undo Action (shn), & Optimistic Action (shh/shi)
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

        if (actionInterfaceDesc.isNotEmpty()) {
            for (cd in allClasses.values) {
                if (!cd.interfaces.contains(actionInterfaceDesc)) continue
                val mI = cd.methods.firstOrNull { it.name == "i" && it.parameters.isEmpty() } ?: continue
                if (mI.stringConstants().any { it == "com.google.android.apps.photos.archive.actions.archive-state-action" }) {
                    bind("getArchiveActionClass", descriptorToClassName(cd.type))
                    val ctor = cd.methods.firstOrNull { it.name == "<init>" && it.parameters.size == 1 }
                    if (ctor != null) {
                        bind("getArchiveBuilderClass", descriptorToClassName(ctor.parameters[0].type))
                    }
                    break
                }
            }
        }

        // 13. Album builders & Private Album Remove
        allClasses["Lcom/google/android/apps/photos/album/tasks/AddMediaToAlbumTask;"]
            ?.methods?.firstOrNull { it.name == "<init>" && it.parameters.size == 1 }
            ?.let { bind("getAddMediaToAlbumBuilderClass", descriptorToClassName(it.parameters[0].type)) }

        (allClasses["Lcom/google/android/apps/photos/envelope/addmedia/AddMediaToEnvelopeTask;"]
            ?: allClasses["Lcom/google/android/apps/photos/envelope/tasks/AddMediaToEnvelopeTask;"]
            ?: allClasses.values.firstOrNull { it.type.endsWith("/AddMediaToEnvelopeTask;") })
            ?.methods?.firstOrNull { it.name == "<init>" && it.parameters.size == 1 }
            ?.let { bind("getAddMediaToEnvelopeBuilderClass", descriptorToClassName(it.parameters[0].type)) }

        outerAlbumRemove@ for (cd in allClasses.values) {
            for (m in cd.methods) {
                if (m.parameters.size == 3 &&
                    m.parameters[0].type == "I" &&
                    (m.parameters[2].type == "Ljava/util/List;" || m.parameters[2].type == "Ljava/util/Collection;") &&
                    m.stringConstants().any { it == "RemoveMediaFromPrivateAlbumTask" }
                ) {
                    bind("getPrivateAlbumRemoveClass", descriptorToClassName(cd.type))
                    bind("getPrivateAlbumRemoveMethod", m.name)
                    break@outerAlbumRemove
                }
            }
        }

        // 14. Mars Remove Task Config ("mars_remove_result")
        outerMars@ for (cd in allClasses.values) {
            for (m in cd.methods) {
                if (!m.stringConstants().any { it == "mars_remove_result" }) continue
                var argClass = ""
                var enumClass = ""
                var enumField = ""
                var builderClass = ""
                var builderMethod = ""
                for (ref in m.methodRefs()) {
                    if (ref.name == "<init>" &&
                        ref.parameterTypes.size == 3 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                        ref.parameterTypes[1].toString() == "I" &&
                        ref.parameterTypes[2].toString() == "I"
                    ) {
                        argClass = descriptorToClassName(ref.definingClass)
                    } else if (ref.parameterTypes.size == 4 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                        ref.parameterTypes[2].toString() == "Ljava/lang/String;"
                    ) {
                        builderClass = descriptorToClassName(ref.definingClass)
                        builderMethod = ref.name
                    }
                }
                for (fRef in m.fieldRefs()) {
                    if (fRef.type.startsWith("L") && fRef.type == fRef.definingClass) {
                        enumClass = descriptorToClassName(fRef.definingClass)
                        enumField = fRef.name
                    }
                }
                if (argClass.isNotEmpty() && enumClass.isNotEmpty() && builderClass.isNotEmpty()) {
                    bind(
                        "getMarsRemoveConfig",
                        "$argClass,$enumClass,$enumField,$builderClass,$builderMethod",
                    )
                    break@outerMars
                }
            }
        }

        // 15. RemoteMediaModel & GlideSingleton
        outerRemoteModel@ for (cd in allClasses.values) {
            val toStr = cd.methods.firstOrNull { it.name == "toString" } ?: continue
            if (!toStr.stringConstants().any { it.contains("RemoteMediaModel") }) continue
            val ctor = cd.methods.firstOrNull {
                it.name == "<init>" && it.parameters.size == 3 &&
                    it.parameters[0].type == "Ljava/lang/String;" &&
                    it.parameters[1].type == "I" &&
                    it.parameters[2].type.startsWith("L")
            }
            if (ctor != null) {
                bind("getRemoteMediaModelClass", descriptorToClassName(cd.type))
                bind("getRemoteMediaOptionsClass", descriptorToClassName(ctor.parameters[2].type))
                break@outerRemoteModel
            }
        }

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

        // 16. Manual Backup Upload Scheduler & DedupKey (StartBackgroundUpload / CancelBackgroundUpload)
        val uploadAttrDesc = allClasses.values.firstOrNull { cd ->
            cd.methods.any { m ->
                m.name == "<clinit>" &&
                    m.stringConstants().contains("MANUAL_BACKUP") &&
                    m.stringConstants().contains("UNIDENTIFIED_PRIORITY_UPLOAD")
            }
        }?.type
        if (!uploadAttrDesc.isNullOrEmpty()) {
            bind("getUploadAttributionClass", descriptorToClassName(uploadAttrDesc))
            val uploadOptionsDesc = allClasses.values.firstOrNull { cd ->
                cd.methods.any { m -> m.name == "toString" && m.stringConstants().any { it.contains("UploadRequestOptions(uploadAttribution=") } } &&
                    cd.methods.any { m ->
                        m.name == "<init>" && m.parameters.size == 7 &&
                            m.parameters[0].type == uploadAttrDesc &&
                            m.parameters[1].type == "Z" &&
                            m.parameters[2].type == "Z" &&
                            m.parameters[3].type == "I" &&
                            m.parameters[4].type == "Z" &&
                            m.parameters[5].type == "Z" &&
                            m.parameters[6].type == "I"
                    }
            }?.type
            if (!uploadOptionsDesc.isNullOrEmpty()) {
                bind("getUploadOptionsClass", descriptorToClassName(uploadOptionsDesc))
                outerSched@ for (cd in allClasses.values) {
                    val schedMethod = cd.methods.firstOrNull { m ->
                        m.parameters.size == 3 &&
                            m.parameters[0].type == "I" &&
                            m.parameters[1].type == "Ljava/util/Collection;" &&
                            m.parameters[2].type == uploadOptionsDesc &&
                            m.returnType == "J"
                    } ?: continue
                    val cancelMethod = cd.methods.firstOrNull { m ->
                        m.parameters.size == 4 &&
                            m.parameters[0].type == "I" &&
                            m.parameters[1].type == "Ljava/util/Collection;" &&
                            m.parameters[2].type == "Z" &&
                            m.parameters[3].type.startsWith("L") &&
                            m.returnType == "V" &&
                            (allClasses[m.parameters[3].type]?.methods?.any { cm ->
                                cm.name == "<clinit>" && cm.stringConstants().contains("CANCELLED_BY_USER")
                            } == true)
                    } ?: continue
                    bind("getUploadSchedulerClass", descriptorToClassName(cd.type))
                    bind("getUploadScheduleMethod", schedMethod.name)
                    bind("getUploadCancelMethod", cancelMethod.name)
                    bind("getUploadCancellationClass", descriptorToClassName(cancelMethod.parameters[3].type))
                    break@outerSched
                }
            }
        }
        outerDedup@ for (cd in allClasses.values) {
            val hasNullMsg = cd.methods.any { m ->
                m.name == "<init>" && m.parameters.size == 1 && m.parameters[0].type == "Ljava/lang/String;" &&
                    m.stringConstants().contains("Null dedupKeyString")
            }
            if (!hasNullMsg) continue
            val factoryMethod = cd.methods.firstOrNull { m ->
                Modifier.isStatic(m.accessFlags) &&
                    m.parameters.size == 1 &&
                    m.parameters[0].type == "Ljava/lang/String;" &&
                    m.returnType == cd.type
            }
            if (factoryMethod != null) {
                bind("getDedupKeyClass", descriptorToClassName(cd.type))
                bind("getDedupKeyFactoryMethod", factoryMethod.name)
                break@outerDedup
            }
        }

        logger.info("Bound Toolkit symbols dynamically for target APK (serviceLocator=$serviceLocatorClass#$serviceLocatorMethod)")
        setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/toolkit/ToolkitBindings;")
    }
}
