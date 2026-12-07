/*
 * Copyright (C) 2026 morphe-instaprime contributors
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * InstaPrime keeps its code in encrypted assets (assets/fonts/roboto_core_N.ttf). The app decrypts
 * them at first launch. These helpers decrypt a core at patch time, edit its smali, and encrypt it
 * again, so the APK the user patches is the only input. No decrypted app code is shipped.
 *
 * Cipher (verified on InstaPrime V8.1 451.0.0.53.80, all 24 cores exact):
 *   asset = XOR( LE32(dex_size) || zlib(dex, 9), KS(index, pos) )
 *   h     = fmix32((index * 0x9e3779b9) ^ pos)
 *   KS    = ((pos * 0x25) ^ h ^ (h >> 8) ^ TABLE[pos & 31]) & 0xFF
 */
package app.morphe.patches.instaprime.core

import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.rewriter.DexRewriter
import com.android.tools.smali.dexlib2.rewriter.Rewriter
import com.android.tools.smali.dexlib2.rewriter.RewriterModule
import com.android.tools.smali.dexlib2.rewriter.Rewriters
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import com.android.tools.smali.smali.LexerErrorInterface
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.TokenSource
import org.antlr.runtime.tree.CommonTreeNodeStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.util.zip.Deflater
import java.util.zip.Inflater

internal const val INSTAPRIME_PACKAGE = "com.instaprime.android"
internal const val INSTAPRIME_CORE_VERSION = "451.0.0.53.80"
private const val INSTAPRIME_VERSION_CODE = 2147483647

internal fun instaPrimeCompatibility(): Compatibility = Compatibility(
    name = "InstaPrime",
    packageName = INSTAPRIME_PACKAGE,
    description = "Requires the arm64-v8a InstaPrime V8.1 Clone APK (SHA-256: 1226331FC74FFDCCC21A5C62F2E65A16F9B3B14A2C4CAEA514E32FF94AD4D97D). Do NOT use the 32-bit armeabi-v7a Uptodown build.",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = "#E1306C",
    targets = listOf(
        AppTarget(
            version = INSTAPRIME_CORE_VERSION,
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to INSTAPRIME_VERSION_CODE),
            description = "arm64-v8a InstaPrime V8.1 Clone only (not 32-bit Uptodown)",
        ),
    ),
)

internal fun arm64Availability(defaultEnabled: Boolean = true): AvailabilityResolver =
    AvailabilityResolver { _, arch ->
        when {
            arch != ApkArchitecture.ARM64_V8A -> PatchAvailability.UNAVAILABLE
            defaultEnabled -> PatchAvailability.ENABLED
            else -> PatchAvailability.DISABLED
        }
    }

private fun loadCipherTable(): ByteArray {
    val text = object {}.javaClass.getResourceAsStream("/cipher-table.txt")
        ?.bufferedReader()?.use { it.readLine() }
        ?: error("cipher-table.txt is missing from the patch resources (see README, build section)")
    require(text.length == 64) { "cipher table must be 32 bytes of hex" }
    return ByteArray(32) { i -> text.substring(2 * i, 2 * i + 2).toInt(16).toByte() }
}

private fun fmix32(input: Int): Int {
    var h = input
    h = h xor (h ushr 16)
    h *= 0x85ebca6bL.toInt()
    h = h xor (h ushr 13)
    h *= 0xc2b2ae35L.toInt()
    h = h xor (h ushr 16)
    return h
}

private fun keyStreamBase(index: Int, pos: Int): Int {
    val h = fmix32((index.toLong() * 0x9e3779b9L).toInt() xor pos)
    return ((pos * 0x25) xor h xor (h shr 8)) and 0xFF
}

private fun xorStream(data: ByteArray, index: Int, table: ByteArray): ByteArray =
    ByteArray(data.size) { p ->
        ((data[p].toInt() and 0xFF) xor ((keyStreamBase(index, p) xor (table[p and 31].toInt() and 0xFF)) and 0xFF)).toByte()
    }

/** Decrypts core [index] (the asset bytes) to the plain dex. */
internal fun decryptCore(asset: ByteArray, index: Int): ByteArray {
    val plain = xorStream(asset, index, loadCipherTable())
    val size = (plain[0].toInt() and 0xFF) or ((plain[1].toInt() and 0xFF) shl 8) or
        ((plain[2].toInt() and 0xFF) shl 16) or ((plain[3].toInt() and 0xFF) shl 24)
    val inflater = Inflater()
    inflater.setInput(plain, 4, plain.size - 4)
    val out = ByteArray(size)
    var n = 0
    while (!inflater.finished() && n < size) {
        val k = inflater.inflate(out, n, size - n)
        if (k == 0 && (inflater.needsInput() || inflater.needsDictionary())) break
        n += k
    }
    inflater.end()
    check(n == size) { "core $index did not inflate to its declared size" }
    return out
}

/** Encrypts a plain dex back to the asset format the app's loader expects. */
internal fun encryptCore(dex: ByteArray, index: Int): ByteArray {
    val deflater = Deflater(9)
    deflater.setInput(dex)
    deflater.finish()
    val zlib = ByteArrayOutputStream()
    val buf = ByteArray(65536)
    while (!deflater.finished()) zlib.write(buf, 0, deflater.deflate(buf))
    deflater.end()
    val z = zlib.toByteArray()
    val plain = ByteArray(4 + z.size)
    plain[0] = dex.size.toByte()
    plain[1] = (dex.size ushr 8).toByte()
    plain[2] = (dex.size ushr 16).toByte()
    plain[3] = (dex.size ushr 24).toByte()
    z.copyInto(plain, 4)
    return xorStream(plain, index, loadCipherTable())
}

/** One smali edit: replace the whole method whose header line starts with [header] by [body]. */
internal class MethodEdit(val classPath: String, val header: String, val body: String)

private data class MethodKey(val definingClass: String, val signature: String)

private fun methodSignature(method: Method): String =
    "${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"

private fun compileSmaliMethod(classDescriptor: String, body: String, opcodes: Opcodes): Method {
    val source = ".class public $classDescriptor\n.super Ljava/lang/Object;\n${body.trimIndent().trim()}\n"
    val reader = InputStreamReader(source.byteInputStream(), Charsets.UTF_8)
    val lexer: LexerErrorInterface = smaliFlexLexer(reader, opcodes.api)
    val tokens = CommonTokenStream(lexer as TokenSource)
    val parser = smaliParser(tokens)
    val result = parser.smali_file()
    check(parser.numberOfSyntaxErrors == 0 && lexer.numberOfSyntaxErrors == 0) {
        "smali assembly failed (${parser.numberOfSyntaxErrors} parser, ${lexer.numberOfSyntaxErrors} lexer errors)"
    }
    val treeStream = CommonTreeNodeStream(result.tree).apply { tokenStream = tokens }
    val dexGen = smaliTreeWalker(treeStream).apply { setDexBuilder(DexBuilder(opcodes)) }
    return dexGen.smali_file().methods.single()
}

/** Compiles [edits] with the host's smali/dexlib2 and rewrites [dex] in memory. */
internal fun editDex(dex: ByteArray, edits: List<MethodEdit>): ByteArray {
    val dexFile = DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(dex))
    val classesByType = dexFile.classes.associateBy { it.type }
    val replacements = LinkedHashMap<MethodKey, Method>(edits.size)

    for (edit in edits) {
        val classDescriptor = "L${edit.classPath.removeSuffix(".smali")};"
        val classDef = classesByType[classDescriptor]
            ?: throw PatchException("class not found in core: ${edit.classPath}")
        val targetSignature = edit.header.trim().substringAfterLast(' ')
        val matched = classDef.methods.any { methodSignature(it) == targetSignature }
        require(matched) { "method not found: ${edit.header}" }

        val compiled = compileSmaliMethod(classDescriptor, edit.body, dexFile.opcodes)
        replacements[MethodKey(classDescriptor, targetSignature)] = compiled
    }

    val rewriter = DexRewriter(object : RewriterModule() {
        override fun getMethodRewriter(rewriters: Rewriters): Rewriter<Method> {
            val defaultRewriter = super.getMethodRewriter(rewriters)
            return Rewriter { method ->
                val replacement = replacements[MethodKey(method.definingClass, methodSignature(method))]
                    ?: return@Rewriter defaultRewriter.rewrite(method)
                ImmutableMethod(
                    method.definingClass,
                    replacement.name,
                    replacement.parameters,
                    replacement.returnType,
                    replacement.accessFlags,
                    method.annotations,
                    method.hiddenApiRestrictions,
                    replacement.implementation,
                )
            }
        }
    })

    val store = MemoryDataStore()
    DexPool.writeTo(store, rewriter.dexFileRewriter.rewrite(dexFile))
    return store.data
}

/** Applies [edits] to core [index] inside the APK's assets: decrypt, edit, re-encrypt, write back. */
internal fun patchCore(assetFile: File, index: Int, edits: List<MethodEdit>) {
    if (!assetFile.isFile) {
        throw PatchException(
            "This APK has no ${assetFile.name}. Use the arm64-v8a InstaPrime $INSTAPRIME_CORE_VERSION build (not the 32-bit armeabi-v7a one).",
        )
    }
    val dex = decryptCore(assetFile.readBytes(), index)
    val newDex = editDex(dex, edits)
    assetFile.writeBytes(encryptCore(newDex, index))
}

// ---------------------------------------------------------------------------------------------
// Smali bodies. These are the same bodies that were verified on the phone for V8.1.
// ---------------------------------------------------------------------------------------------

private const val UNLOCK_EQ = "invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z"

internal fun premiumEdits(): List<MethodEdit> {
    val sub = "com/primemods/module/subscription/SubscriptionManager.smali"
    val sp = "com/primemods/utils/SPUtils.smali"
    val ig = "com/primemods/utils/IGUtils.smali"
    return listOf(
        MethodEdit(sub, ".method public static native A36()Z", """
            .method public static A36()Z
                .registers 1

                const/4 v0, 0x0

                return v0
            .end method
        """),
        MethodEdit(sub, ".method public static native A38(Landroid/content/Context;)Z", """
            .method public static A38(Landroid/content/Context;)Z
                .registers 2

                const/4 v0, 0x1

                return v0
            .end method
        """),
        MethodEdit(sp, ".method public static native getLong(Ljava/lang/String;J)J", """
            .method public static getLong(Ljava/lang/String;J)J
                .registers 5

                const-string v0, "unlock_expiry"

                $UNLOCK_EQ

                move-result v0

                if-eqz v0, :original

                const-wide v0, 4102444800000L

                return-wide v0

                :original
                invoke-static {}, Lcom/primemods/utils/SPUtils;->getPreferences()Landroid/content/SharedPreferences;

                move-result-object v0

                invoke-interface {v0, p0, p1, p2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

                move-result-wide v0

                return-wide v0
            .end method
        """),
        MethodEdit(sp, ".method public static native getLong(Ljava/lang/String;)J", """
            .method public static getLong(Ljava/lang/String;)J
                .registers 4

                const-string v0, "unlock_expiry"

                $UNLOCK_EQ

                move-result v0

                if-eqz v0, :original

                const-wide v0, 4102444800000L

                return-wide v0

                :original
                invoke-static {}, Lcom/primemods/utils/SPUtils;->getPreferences()Landroid/content/SharedPreferences;

                move-result-object v0

                const-wide/16 v1, 0x0

                invoke-interface {v0, p0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

                move-result-wide v0

                return-wide v0
            .end method
        """),
        MethodEdit(ig, ".method public static native getIgObject()Ljava/lang/Object;", """
            .method public static getIgObject()Ljava/lang/Object;
                .registers 1

                const-string v0, "welcometoinstaprime"

                return-object v0
            .end method
        """),
        MethodEdit(ig, ".method private static native isPrivate(Ljava/lang/String;Lcom/primemods/presenter/PrivateCallback;)V", """
            .method private static isPrivate(Ljava/lang/String;Lcom/primemods/presenter/PrivateCallback;)V
                .registers 3

                const/4 v0, 0x0

                invoke-interface {p1, v0}, Lcom/primemods/presenter/PrivateCallback;->onResult(Z)V

                return-void
            .end method
        """),
    )
}

internal fun adsEdits(): List<MethodEdit> = listOf(
    MethodEdit("com/primemods/module/subscription/SubscriptionManager.smali",
        ".method private static native initAds(Landroid/content/Context;Ljava/lang/String;)V", """
            .method private static initAds(Landroid/content/Context;Ljava/lang/String;)V
                .registers 2

                return-void
            .end method
        """),
    MethodEdit("com/primemods/InstaPrime.smali", ".method public static native disableAds()Z", """
            .method public static disableAds()Z
                .registers 1

                const/4 v0, 0x1

                return v0
            .end method
        """),
)

internal fun updateCheckEdits(): List<MethodEdit> = listOf(
    MethodEdit("com/primemods/module/notification/UpdateNotification.smali",
        ".method public native checkUpdate()V", """
            .method public checkUpdate()V
                .registers 1

                return-void
            .end method
        """),
)

internal fun crashReportEdits(): List<MethodEdit> = listOf(
    MethodEdit("com/primemods/module/CrashHandler.smali",
        ".method public static native sendCrashToDeveloper(Ljava/lang/String;)V", """
            .method public static sendCrashToDeveloper(Ljava/lang/String;)V
                .registers 1

                return-void
            .end method
        """),
)

/** Instagram's own analytics upload path. These classes live in cores 0 and 1. */
internal fun analyticsCore0Edits(): List<MethodEdit> = listOf(
    MethodEdit("com/instagram/analytics/analytics2/IGAnalytics2SimpleUploader.smali",
        ".method public final HqE(LX/0oLZ;LX/0T6O;LX/09Oh;)V", """
            .method public final HqE(LX/0oLZ;LX/0T6O;LX/09Oh;)V
                .registers 4

                return-void
            .end method
        """),
    MethodEdit("com/instagram/analytics/analytics2/IgAnalytics2TaskBasedUploader.smali",
        ".method public final HqE(LX/0oLZ;LX/0T6O;LX/09Oh;)V", """
            .method public final HqE(LX/0oLZ;LX/0T6O;LX/09Oh;)V
                .registers 4

                return-void
            .end method
        """),
    MethodEdit("com/instagram/service/tigon/TigonUnexpectedErrorReporter.smali",
        ".method public final report(Ljava/lang/String;Ljava/lang/String;)V", """
            .method public final report(Ljava/lang/String;Ljava/lang/String;)V
                .registers 3

                return-void
            .end method
        """),
)

internal fun analyticsCore1Edits(): List<MethodEdit> = listOf(
    MethodEdit("com/instagram/analytics/uploadscheduler/AnalyticsUploadAlarmReceiver.smali",
        ".method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V", """
            .method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V
                .registers 3

                return-void
            .end method
        """),
)
