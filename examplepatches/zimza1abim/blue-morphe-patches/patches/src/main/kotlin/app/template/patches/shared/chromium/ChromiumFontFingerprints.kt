package app.template.patches.shared.chromium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Receives Chromium's child argument object before the child-main thread wakes. */
internal object ChildArgumentsFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/content/app/ContentChildProcessServiceDelegate;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lorg/chromium/base/process_launcher/IChildProcessArgs;",
        "Ljava/util/List;",
    ),
)

/** ChildProcessMain immediately after Java descriptors move into native ownership. */
internal object ChildDescriptorRegistrationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("Android.ChildProcess.JavalessStarted")),
)

/**
 * The renderer always passes through this method after its command line and
 * inherited file descriptors are installed.  Sandboxed renderers may inherit
 * libchrome from the app zygote and therefore never call System.loadLibrary.
 */
internal object ChildNativeStartupFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/content/app/ContentChildProcessServiceDelegate;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object ChildProcessLaunchFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/content/browser/ChildProcessLauncherHelperImpl;",
    name = "createAndStart",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lorg/chromium/content/browser/ChildProcessLauncherHelperImpl;",
    parameters = listOf(
        "J",
        "[Ljava/lang/String;",
        "[Lorg/chromium/base/process_launcher/IFileDescriptorInfo;",
        "Z",
        "Z",
        "Z",
    ),
)

internal fun isChromiumLibraryLoader(method: Method): Boolean {
    val parameters = method.parameterTypes.map(CharSequence::toString)
    val applicationInfo = "Landroid/content/pm/ApplicationInfo;"
    // Chromium 159 adds a trailing boolean. p1 is still ApplicationInfo.
    val accepted = parameters == listOf(applicationInfo) ||
        parameters == listOf(applicationInfo, "Z")
    if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V" ||
        !accepted) return false
    val references = method.implementation?.instructions?.mapNotNull {
        (it as? ReferenceInstruction)?.reference
    } ?: return false
    return references.any {
        it is FieldReference && it.definingClass == "Landroid/content/pm/ApplicationInfo;" &&
            it.name == "packageName"
    } && references.any {
        it is MethodReference && it.definingClass == "Lorg/chromium/base/library_loader/ProcessInitException;" &&
            it.name == "<init>"
    } && references.any {
        it is MethodReference && it.definingClass == "Ljava/lang/System;" &&
            it.name == "loadLibrary" && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
    }
}

internal object LibraryLoaderFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Ljava/lang/System;",
            name = "loadLibrary",
        ),
    ),
    // Chromium 153 renamed its tracing label from loadMainDexAlreadyLocked
    // to loadAlreadyLocked. Match the loader's behavior, not diagnostic text.
    custom = { method, _ -> isChromiumLibraryLoader(method) },
)

internal const val NATIVE_RENDERER_SERVICE = "org.chromium.content.app.NativeOnlySandboxedProcessService"
internal const val JAVA_RENDERER_SERVICE = "org.chromium.content.app.SandboxedProcessService"

internal fun rendererStrings(method: Method): List<String> =
    method.implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    } ?: emptyList()

internal object RendererServiceFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/content/browser/ChildProcessLauncherHelperImpl;",
    custom = { method, _ ->
        val strings = rendererStrings(method)
        NATIVE_RENDERER_SERVICE in strings && JAVA_RENDERER_SERVICE in strings &&
            "javaless-renderers" in strings
    },
)

internal fun isRendererServiceSelector(method: Method): Boolean {
    val strings = rendererStrings(method)
    return method.definingClass == "Lorg/chromium/content/browser/ChildProcessLauncherHelperImpl;" &&
        NATIVE_RENDERER_SERVICE in strings && JAVA_RENDERER_SERVICE in strings &&
        "javaless-renderers" in strings
}

/**
 * Chromium's Linker.takeSharedRelrosFromAidl (inlined into LibraryLoader by R8).
 * It remaps libchrome's RELRO onto a read-only shared memfd that the hook can
 * no longer make writable (mprotect -> EACCES). Chromium 155 fixed the RELRO
 * fd marshalling bug that previously kept children on private RELRO pages.
 */
internal object SharedRelroConsumerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lorg/chromium/base/library_loader/IRelroLibInfo;"),
    filters = listOf(string("Failed to create LibInfo from aidl.")),
)

/**
 * Chromium's Linker.loadLibraryImplLocked. Its PRODUCE branch calls
 * LinkerJni.nativeLoadLibrary(path, info, spawnRelroRegion = true), which
 * moves the producer's own RELRO onto read-only shared ashmem. Chromium's App
 * Zygote is the producer, so every renderer forked from it inherits that
 * read-only mapping and the native hook cannot patch libchrome imports.
 */
internal object SharedRelroProducerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("Unable to load with Linker, using the system linker instead")),
)

internal const val LINKER_JNI_CLASS = "Lorg/chromium/base/library_loader/LinkerJni;"
