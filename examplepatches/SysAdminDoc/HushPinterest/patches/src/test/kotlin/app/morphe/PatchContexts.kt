/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
// The patcher's context classes are deprecated for patches, which reach the APK through its global
// functions instead. A test still has to build a context to patch, and this file is the one place
// that does, so it is the one place that names them.
@file:Suppress("DEPRECATION")

package app.morphe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InternalApi
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.PatcherContext
import app.morphe.patcher.PatcherProgress
import app.morphe.patcher.PatcherResult
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.resource.ResourceMode
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinterest.ui.parameters
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import java.io.Closeable
import java.io.File
import java.lang.ref.WeakReference

/**
 * A patcher context over a handful of classes and no APK, so a test can run a patch's execute block
 * as the patcher does and read what it left in each class.
 *
 * The patcher fills its class pool from an APK's dex files, and what takes a pool directly is
 * internal to it: the context's constructor, the pool's class and its setter. They are reached by
 * their JVM names, pinned to morphe-patcher 2.7.0. A bump that renames one fails here, naming it,
 * rather than leaving a test that never ran the patch. Nothing is written to disk: the context only
 * names its work folders until something compiles the dex, which no test here asks for.
 */
internal object PatchContexts {
    fun of(classes: Collection<ClassDef>): TestPatchContext {
        val work = File(System.getProperty("java.io.tmpdir"), "hushpinterest-patch-context")
        val config = PatcherConfig(apkFile = File(work, "none.apk"), temporaryFilesPath = work)
        val metadataType = Class.forName("app.morphe.patcher.PackageMetadata")
        // Patcher 2.4.0 hands PackageMetadata the bundle's OBB files after the signature block, and
        // 2.7.0 adds whether the app runs its dex from the APK and the manifest's minSdk. A context
        // with no APK has no OBB files, keeps the dex out of the APK and declares no minSdk.
        val metadata = metadataType.getConstructor(
            String::class.java, String::class.java, String::class.java,
            Class.forName("com.reandroid.archive.block.ApkSignatureBlock"), Map::class.java,
            Boolean::class.javaPrimitiveType, Int::class.javaObjectType,
        ).newInstance("com.pinterest", "0", "0", null, emptyMap<String, File>(), false, null)
        val context = BytecodePatchContext::class.java.getConstructor(PatcherConfig::class.java, metadataType)
            .newInstance(config, metadata)
        val poolType = Class.forName("app.morphe.patcher.util.PatchClasses")
        // Patcher 2.3.0 hands PatchClasses a PatcherProgress beside the classes; tests report none.
        val pool = poolType.getConstructor(Set::class.java, PatcherProgress::class.java).newInstance(classes.toSet(), null)
        BytecodePatchContext::class.java.getMethod("setPatchClasses\$morphe_patcher", poolType).invoke(context, pool)
        BytecodePatchContext::class.java.getMethod("setOpcodes\$morphe_patcher", Opcodes::class.java)
            .invoke(context, Opcodes.getDefault())
        return TestPatchContext(context, patcher(bytecode = context, resources = null, metadata = metadata)).also { makeCurrent(it.patcher) }
    }

    /**
     * A resource context over the APK [config] names, every resource decoded up front when [decode]
     * is set, the way a patch that reads the resource table finds them. Close it when done, as the
     * patcher does.
     */
    fun resources(config: PatcherConfig, decode: Boolean = false): TestResourceContext {
        val context = ResourcePatchContext::class.java.getConstructor(PatcherConfig::class.java).newInstance(config)
        if (decode) {
            ResourcePatchContext::class.java.getMethod("decodeResources\$morphe_patcher", ResourceMode::class.java)
                .invoke(context, ResourceMode.FULL)
        }
        return TestResourceContext(context, patcher(bytecode = null, resources = context, metadata = null)).also { makeCurrent(it.patcher) }
    }

    /**
     * The patcher's global lookups (classDefBy, document and the rest) read the patcher's current
     * context, which only its own run sets. A context built here becomes current the same way,
     * through an instance that skips the constructor's APK reading and holds just the contexts and
     * package metadata a test gives it.
     */
    private fun patcher(bytecode: BytecodePatchContext?, resources: ResourcePatchContext?, metadata: Any?): PatcherContext {
        val unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe").apply { isAccessible = true }
        val unsafe = unsafeField.get(null)
        val patcher = unsafe.javaClass.getMethod("allocateInstance", Class::class.java)
            .invoke(unsafe, PatcherContext::class.java) as PatcherContext
        if (bytecode != null) PatcherContext::class.java.getDeclaredField("bytecodeContext").apply { isAccessible = true }.set(patcher, bytecode)
        if (resources != null) PatcherContext::class.java.getDeclaredField("resourceContext").apply { isAccessible = true }.set(patcher, resources)
        if (metadata != null) PatcherContext::class.java.getDeclaredField("packageMetadata").apply { isAccessible = true }.set(patcher, metadata)
        return patcher
    }

    private val current = PatcherContext::class.java.getDeclaredField("current").apply { isAccessible = true }

    /**
     * Makes [patcher] the one the global lookups read. A context that becomes current starts with
     * fresh matches, as production starts each APK: a fingerprint would otherwise keep a method of
     * the context it last matched in. The pinned patcher's bulk reset also empties its registry,
     * which would miss reused singleton fingerprints on a third context, so the matches are cleared
     * without removing entries.
     */
    internal fun makeCurrent(patcher: PatcherContext) {
        if (current.get(null) === patcher) return
        val fingerprints = Fingerprint::class.java.getDeclaredField("fingerprintList").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (fingerprints.get(null) as List<WeakReference<Fingerprint>>).forEach { it.get()?.clearMatch() }
        current.set(null, patcher)
    }
}

/**
 * The classes a test patches, made by [PatchContexts.of]. The newest one built is current, as in the
 * patcher, and running a patch or a helper through it makes it current first, so a test that builds
 * several patches each one where it means to. Its lookups read its own classes, current or not.
 */
internal class TestPatchContext(private val bytecode: BytecodePatchContext, internal val patcher: PatcherContext) {
    fun classDefBy(type: String): ClassDef = bytecode.classDefBy(type)
    fun classDefByOrNull(type: String): ClassDef? = bytecode.classDefByOrNull(type)
    fun mutableClassDefBy(type: String): MutableClass = bytecode.mutableClassDefBy(type)
    fun mutableClassDefByOrNull(type: String): MutableClass? = bytecode.mutableClassDefByOrNull(type)

    /** [method] as a patch edits it in these classes, found the way the patches' mutable() finds it. */
    fun mutable(method: Method): MutableMethod = mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType && it.parameters() == method.parameters()
    }

    /** Runs [block] on these classes, the way the patcher runs a patch on the APK it patches. */
    fun <T> asCurrent(block: () -> T): T {
        PatchContexts.makeCurrent(patcher)
        return block()
    }

    internal fun execute(patch: Patch) = asCurrent { patch.execute(bytecode) }
}

/** A resource context made by [PatchContexts.resources]. */
internal class TestResourceContext(private val resources: ResourcePatchContext, internal val patcher: PatcherContext) : Closeable {
    /** The file at [path], as a patch finds it through resourceFile(). */
    operator fun get(path: String, copy: Boolean = true): File = resources.get(path, copy)

    /** What the patcher hands on once every patch has run. */
    @OptIn(InternalApi::class)
    fun patched(): PatcherResult.PatchedResources = resources.get()

    /** Runs [block] on these resources, the way the patcher runs a patch on the APK it patches. */
    fun <T> asCurrent(block: () -> T): T {
        PatchContexts.makeCurrent(patcher)
        return block()
    }

    internal fun execute(patch: Patch) = asCurrent { patch.execute(resources) }

    override fun close() = resources.close()
}

/** Runs this patch's execute block on [context], as the patcher does on the APK it patches. */
internal fun Patch.execute(context: TestPatchContext) = context.execute(this)

/** Runs this patch's execute block on [context], as the patcher does on the APK it patches. */
internal fun Patch.execute(context: TestResourceContext) = context.execute(this)
