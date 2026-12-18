package app.morphe.patches.instaprime.premium

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.DexFile
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import com.android.tools.smali.smali.LexerErrorInterface
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream
import java.util.zip.InflaterInputStream
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.TokenSource
import org.antlr.runtime.tree.CommonTreeNodeStream

/*
 * Cores cifrados do InstaPrime V8.1 (451.0.0.53.80, APK arm64
 * 1226331FC74FFDCCC21A5C62F2E65A16F9B3B14A2C4CAEA514E32FF94AD4D97D):
 * o carregador nativo desloca assets/fonts/roboto_core_N.ttf para code_cache/primemods_dex.
 * O core do proprio APK e lido, passa por um pipeline de substituicao de metodos e
 * voltar a ser gravado como asset cifrado — nenhum dex aberto e embarcado no bundle.
 *
 * Medicao dos 24 cores: LE32(tamanho) || zlib(dex,9), mascarado com
 * M(pos) = ((pos*0x25) ^ scatter(seed) ^ (scatter(seed)>>8) ^ MASK[pos&31]) & 0xFF,
 * seed = (index*0x9e3779b9) ^ pos. A mascara esta medida e escrita aqui mesmo.
 *
 * O pipeline substitui/acrescenta metodos por chave (classe + assinatura) e aceita
 * classes novas. Nada e convertido em no-op silencioso: alvo ausente gera PatchException.
 */

private const val KEY_HEX =
    "5072696d654d6f64735f4b6579323032362133127c486b2951a4e7830d664b1f"

private val MASK: ByteArray = ByteArray(32) { i ->
    KEY_HEX.substring(2 * i, 2 * i + 2).toInt(16).toByte()
}

private fun scatter32(value: Int): Int {
    var r = value
    r = r xor (r ushr 16)
    r *= 0x85ebca6bL.toInt()
    r = r xor (r ushr 13)
    r *= 0xc2b2ae35L.toInt()
    return r xor (r ushr 16)
}

private fun maskAt(index: Int, pos: Int): Int {
    val h = scatter32((index.toLong() * 0x9e3779b9L).toInt() xor pos)
    return ((pos * 0x25) xor h xor (h shr 8) xor MASK[pos and 31].toInt()) and 0xFF
}

private fun applyMask(data: ByteArray, index: Int): ByteArray =
    ByteArray(data.size) { p -> (data[p].toInt() xor maskAt(index, p)).toByte() }

/** Le o asset cifrado [index] e devolve o dex. */
internal fun openCore(asset: ByteArray, index: Int): ByteArray {
    if (asset.size < 4) {
        throw PatchException("InstaPrime core $index truncado: ${asset.size} B")
    }
    val plain = applyMask(asset, index)
    val declared = ByteBuffer.wrap(plain, 0, 4).order(ByteOrder.LITTLE_ENDIAN).int
    if (declared <= 0) {
        throw PatchException("InstaPrime core $index: tamanho invalido ($declared)")
    }
    val dex = ByteArray(declared)
    InflaterInputStream(ByteArrayInputStream(plain, 4, plain.size - 4)).use { input ->
        var filled = 0
        while (filled < declared) {
            val n = input.read(dex, filled, declared - filled)
            if (n < 0) break
            filled += n
        }
        if (filled != declared) {
            throw PatchException("InstaPrime core $index: inflate incompleto ($filled/$declared)")
        }
    }
    if (dex[0] != 0x64.toByte() || dex[1] != 0x65.toByte()) {
        throw PatchException("InstaPrime core $index: magic dex ausente")
    }
    return dex
}

/** Grava o dex no formato de asset esperado pelo carregador nativo. */
internal fun sealCore(dex: ByteArray, index: Int): ByteArray {
    val sink = ByteArrayOutputStream()
    DeflaterOutputStream(sink, Deflater(9)).use { it.write(dex) }
    val sizePrefix = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(dex.size).array()
    return applyMask(sizePrefix + sink.toByteArray(), index)
}

/** Substituicao de um metodo inteiro; a assinatura sai do corpo smali compilado. */
internal data class MethodSwap(val type: String, val smaliBody: String)

/** Metodo novo em classe existente; ignorado quando a assinatura ja existe. */
internal data class MethodAdd(val type: String, val smaliBody: String)

private data class Key(val type: String, val id: String)

private fun keyOf(method: Method): String =
    "${method.name}(${method.parameters.joinToString("") { it.type }})${method.returnType}"

private fun readSmaliClass(source: String, opcodes: Opcodes, factory: DexBuilder): ClassDef {
    val reader = InputStreamReader(source.trimIndent().trim().byteInputStream(), Charsets.UTF_8)
    val scanner: LexerErrorInterface = smaliFlexLexer(reader, opcodes.api)
    val tokens = CommonTokenStream(scanner as TokenSource)
    val grammar = smaliParser(tokens)
    val parsed = grammar.smali_file()
    if (grammar.numberOfSyntaxErrors != 0 || scanner.numberOfSyntaxErrors != 0) {
        throw PatchException(
            "InstaPrime: falha ao montar smali (${grammar.numberOfSyntaxErrors}/" +
                "${scanner.numberOfSyntaxErrors} erros)",
        )
    }
    val nodes = CommonTreeNodeStream(parsed.tree).apply { tokenStream = tokens }
    val walker = smaliTreeWalker(nodes)
    walker.setDexBuilder(factory)
    return walker.smali_file()
}

private fun methodFromBody(type: String, body: String, opcodes: Opcodes): Method =
    readSmaliClass(
        ".class public $type\n.super Ljava/lang/Object;\n${body.trim()}\n",
        opcodes,
        DexBuilder(opcodes),
    ).methods.single()

private fun frozenMethod(m: Method): ImmutableMethod = ImmutableMethod(
    m.definingClass, m.name, m.parameters, m.returnType,
    m.accessFlags, m.annotations, m.hiddenApiRestrictions, m.implementation,
)

private fun frozenField(f: Field): ImmutableField = ImmutableField(
    f.definingClass, f.name, f.type, f.accessFlags,
    f.initialValue, f.annotations, f.hiddenApiRestrictions,
)

/** Monta um dex novo a partir das trocas, adicoes e classes acrescentadas. */
internal fun assembleDex(
    dexBytes: ByteArray,
    swaps: List<MethodSwap>,
    additions: List<MethodAdd>,
    extraClasses: List<String>,
): ByteArray {
    val incoming = DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(dexBytes))
    val opcodes = incoming.opcodes
    val existingTypes = incoming.classes.map { it.type }.toSet()

    val patched = LinkedHashMap<Key, Method>()
    swaps.forEach { item ->
        val built = methodFromBody(item.type, item.smaliBody, opcodes)
        patched[Key(item.type, keyOf(built))] = built
    }
    val appended = LinkedHashMap<String, List<Method>>()
    additions.groupBy { it.type }.forEach { (type, group) ->
        appended[type] = group.map { methodFromBody(type, it.smaliBody, opcodes) }
    }

    val absent = mutableListOf<String>()
    patched.keys.forEach { (type, id) ->
        val cls = incoming.classes.firstOrNull { it.type == type }
        if (cls == null || cls.methods.none { keyOf(it) == id }) absent += "$type->$id"
    }
    appended.keys.forEach { type -> if (type !in existingTypes) absent += "(classe) $type" }
    if (absent.isNotEmpty()) {
        throw PatchException("InstaPrime: alvos ausentes no core: ${absent.joinToString(", ")}")
    }

    val assembled = LinkedHashSet<ClassDef>()
    incoming.classes.forEach { original ->
        val type = original.type
        val methods = ArrayList<Method>()
        val ids = HashSet<String>()
        original.methods.forEach { method ->
            val id = keyOf(method)
            val replacement = patched[Key(type, id)]
            val settled = if (replacement == null) method else ImmutableMethod(
                type, replacement.name, replacement.parameters, replacement.returnType,
                replacement.accessFlags, method.annotations, method.hiddenApiRestrictions,
                replacement.implementation,
            )
            methods += frozenMethod(settled)
            ids += id
        }
        appended[type].orEmpty().forEach { extra ->
            if (keyOf(extra) !in ids) methods += frozenMethod(extra)
        }
        assembled += ImmutableClassDef(
            type, original.accessFlags, original.superclass, original.interfaces,
            original.sourceFile, original.annotations,
            original.fields.map { frozenField(it) }, methods,
        )
    }

    extraClasses.forEach { source ->
        val cls = readSmaliClass(source, opcodes, DexBuilder(opcodes))
        if (cls.type in existingTypes) return@forEach
        assembled += ImmutableClassDef(
            cls.type, cls.accessFlags, cls.superclass, cls.interfaces,
            cls.sourceFile, cls.annotations,
            cls.fields.map { frozenField(it) }, cls.methods.map { frozenMethod(it) },
        )
    }

    val merged = object : DexFile {
        override fun getClasses(): Set<ClassDef> = assembled
        override fun getOpcodes(): Opcodes = opcodes
    }
    val out = MemoryDataStore()
    DexPool.writeTo(out, merged)
    return out.data
}

/** Le, transforma e regrava um asset de core. */
internal fun rewriteCoreAsset(
    assetFile: File,
    index: Int,
    swaps: List<MethodSwap>,
    additions: List<MethodAdd> = emptyList(),
    extraClasses: List<String> = emptyList(),
) {
    if (!assetFile.isFile) {
        throw PatchException("InstaPrime: asset ${assetFile.name} ausente; use o APK arm64 V8.1")
    }
    assetFile.writeBytes(sealCore(assembleDex(openCore(assetFile.readBytes(), index), swaps, additions, extraClasses), index))
}
