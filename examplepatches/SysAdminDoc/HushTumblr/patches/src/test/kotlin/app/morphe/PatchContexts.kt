/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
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
package app.morphe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.PatcherProgress
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.util.MethodUtil
import java.io.File
import java.lang.ref.WeakReference

/**
 * A patcher context over a handful of classes and no APK, so a test can run a patch's execute block
 * as the patcher does and read what it left in each class.
 *
 * The patcher fills its class pool from an APK's dex files, and what takes a pool directly is
 * internal to it: the context's constructor, the pool's class and its setter. They are reached by
 * their JVM names, pinned to morphe-patcher 2.5.0. A bump that renames one fails here, naming it,
 * rather than leaving a test that never ran the patch. Nothing is written to disk: the context only
 * names its work folders until something compiles the dex, which no test here asks for.
 */
internal object PatchContexts {
    fun of(classes: Collection<ClassDef>): BytecodePatchContext {
        // Production starts each APK with fresh matches. Synthetic contexts must do the same:
        // a fingerprint otherwise retains a method belonging to the previous fixture.
        // The pinned patcher's bulk reset also empties its registry, which would miss reused
        // singleton fingerprints on a third context. Clear matches without removing entries.
        val fingerprints = Fingerprint::class.java.getDeclaredField("fingerprintList").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (fingerprints.get(null) as List<WeakReference<Fingerprint>>).forEach { it.get()?.clearMatch() }
        val work = File(System.getProperty("java.io.tmpdir"), "hushtumblr-patch-context")
        val config = PatcherConfig(apkFile = File(work, "none.apk"), temporaryFilesPath = work)
        val metadataType = Class.forName("app.morphe.patcher.PackageMetadata")
        val metadata = metadataType.getConstructor(
            String::class.java, String::class.java, String::class.java,
            // Patcher 2.4.0 takes the bundle's OBB files after the signature block, and 2.7.0 whether
            // the app uses embedded dex and its minSdk after those; no APK, no OBBs, nothing read.
            Class.forName("com.reandroid.archive.block.ApkSignatureBlock"), Map::class.java,
            Boolean::class.javaPrimitiveType, Integer::class.java,
        ).newInstance("com.tumblr", "0", "0", null, emptyMap<String, File>(), false, null)
        val context = BytecodePatchContext::class.java.getConstructor(PatcherConfig::class.java, metadataType)
            .newInstance(config, metadata)
        val poolType = Class.forName("app.morphe.patcher.util.PatchClasses")
        // Patcher 2.3.0 hands PatchClasses a PatcherProgress beside the classes; tests report none.
        val pool = poolType.getConstructor(Set::class.java, PatcherProgress::class.java).newInstance(classes.toSet(), null)
        BytecodePatchContext::class.java.getMethod("setPatchClasses\$morphe_patcher", poolType).invoke(context, pool)
        BytecodePatchContext::class.java.getMethod("setOpcodes\$morphe_patcher", Opcodes::class.java)
            .invoke(context, Opcodes.getDefault())
        return context
    }

    /**
     * [classes] with [method] given [extra] more locals and its code left as it was, so its
     * parameters, `this` included, sit [extra] registers higher. Its code no longer reads them there,
     * which a register check catches first; a check of opcodes and references alone still passes it.
     */
    fun withMoreLocals(classes: Collection<ClassDef>, method: MethodReference, extra: Int = 16): List<ClassDef> {
        var found = 0
        val moved = classes.map { owner ->
            if (owner.type != method.definingClass) return@map owner
            ImmutableClassDef(
                owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
                owner.fields,
                owner.methods.map { candidate ->
                    if (!MethodUtil.methodSignaturesMatch(candidate, method)) return@map candidate
                    found++
                    val body = candidate.implementation!!
                    ImmutableMethod(
                        candidate.definingClass, candidate.name, candidate.parameters, candidate.returnType,
                        candidate.accessFlags, candidate.annotations, candidate.hiddenApiRestrictions,
                        ImmutableMethodImplementation(body.registerCount + extra, body.instructions, body.tryBlocks, body.debugItems),
                    )
                },
            )
        }
        check(found == 1) { "$method matched $found methods" }
        return moved
    }
}
