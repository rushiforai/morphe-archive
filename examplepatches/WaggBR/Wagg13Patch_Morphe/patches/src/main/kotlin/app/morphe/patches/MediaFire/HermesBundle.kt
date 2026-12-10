package app.morphe.patches.mediafire

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

// O MediaFire é um app React Native: a lógica (premium, anúncios, tema) está em
// assets/index.android.bundle, compilado para bytecode Hermes (versão 96), e não no dex.
//
// Este utilitário faz só o necessário para editar o bytecode "no lugar", sem mudar nenhum
// tamanho nem deslocar nenhum offset:
//  - localiza uma função pelo índice na tabela de funções;
//  - confere nome, tamanho e SHA-256 do corpo (se a versão do app for outra, falha em vez
//    de gravar bytes em lugar errado);
//  - deixa o chamador trocar bytes dentro do corpo;
//  - recalcula o SHA-1 do rodapé do arquivo.
internal class HermesBundle private constructor(private val file: File) {

    private val data: ByteArray = file.readBytes()
    private val buf: ByteBuffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)

    private val functionCount: Int
    private val stringCount: Int
    private val functionHeaders = HEADER_SIZE
    private val smallStringTable: Int
    private val overflowStringTable: Int
    private val stringStorage: Int

    init {
        check(data.size > HEADER_SIZE + FOOTER_SIZE) { "Bundle Hermes pequeno demais" }
        check(buf.getLong(0) == HERMES_MAGIC) { "index.android.bundle não é bytecode Hermes" }
        val version = buf.getInt(8)
        check(version == SUPPORTED_VERSION) {
            "Versão de bytecode Hermes $version não suportada (esperado $SUPPORTED_VERSION)"
        }
        check(sha1(0, data.size - FOOTER_SIZE).contentEquals(data.copyOfRange(data.size - FOOTER_SIZE, data.size))) {
            "Rodapé SHA-1 do bundle não confere (arquivo alterado ou versão diferente)"
        }

        functionCount = buf.getInt(40)
        val stringKindCount = buf.getInt(44)
        val identifierCount = buf.getInt(48)
        stringCount = buf.getInt(52)
        val overflowStringCount = buf.getInt(56)

        var off = functionHeaders + functionCount * 16
        off = align4(off)
        off += stringKindCount * 4
        off = align4(off)
        off += identifierCount * 4
        off = align4(off)
        smallStringTable = off
        off += stringCount * 4
        off = align4(off)
        overflowStringTable = off
        off += overflowStringCount * 8
        stringStorage = align4(off)
    }

    /** Corpo de uma função, com acesso de escrita limitado ao próprio corpo. */
    inner class Body internal constructor(val start: Int, val size: Int) {
        fun u8(rel: Int): Int = data[checked(rel, 1)].toInt() and 0xFF

        fun u16(rel: Int): Int = buf.getShort(checked(rel, 2)).toInt() and 0xFFFF

        fun putU8(rel: Int, value: Int) {
            require(value in 0..0xFF)
            data[checked(rel, 1)] = value.toByte()
        }

        fun putU16(rel: Int, value: Int) {
            require(value in 0..0xFFFF)
            buf.putShort(checked(rel, 2), value.toShort())
        }

        /** Sobrescreve o início do corpo e zera o resto (opcode 0 = Unreachable, nunca executado). */
        fun overwrite(bytes: ByteArray) {
            check(bytes.size <= size) { "Corpo da função é menor que o código novo" }
            bytes.copyInto(data, start)
            data.fill(0, start + bytes.size, start + size)
        }

        private fun checked(rel: Int, len: Int): Int {
            check(rel >= 0 && rel + len <= size) { "Acesso fora do corpo da função (rel=$rel)" }
            return start + rel
        }
    }

    /**
     * Edita a função [index]. Só mexe nela se o nome, o tamanho e o SHA-256 do corpo forem
     * exatamente os da versão suportada.
     */
    fun editFunction(index: Int, name: String, size: Int, sha256: String, edit: Body.() -> Unit) {
        check(index in 0 until functionCount) { "Índice de função inválido: $index" }
        val h = functionHeaders + index * 16
        val w0 = buf.getInt(h)
        val w1 = buf.getInt(h + 4)
        val flags = (buf.getInt(h + 12) ushr 24) and 0xFF
        check(flags and FLAG_OVERFLOWED == 0) { "Função #$index usa cabeçalho grande (não suportado)" }

        val start = w0 and 0x1FFFFFF
        val bodySize = w1 and 0x7FFF
        val nameId = w1 ushr 15

        val actualName = stringAt(nameId)
        check(actualName == name) { "Função #$index se chama '$actualName', esperado '$name'" }
        check(bodySize == size) { "Função #$index ($name) tem $bodySize bytes, esperado $size" }
        val actualHash = sha256Hex(start, bodySize)
        check(actualHash == sha256) { "Função #$index ($name) tem corpo diferente do esperado (versão do app diferente?)" }

        Body(start, bodySize).edit()
    }

    /** Garante que a string [id] da tabela do bundle é [expected] (ids mudam entre versões). */
    fun requireString(id: Int, expected: String) {
        val actual = stringAt(id)
        check(actual == expected) { "String #$id é '$actual', esperado '$expected'" }
    }

    /** Recalcula o SHA-1 do rodapé e grava o arquivo. */
    fun save() {
        val footer = sha1(0, data.size - FOOTER_SIZE)
        footer.copyInto(data, data.size - FOOTER_SIZE)
        file.writeBytes(data)
    }

    private fun stringAt(id: Int): String {
        check(id in 0 until stringCount) { "String inválida: $id" }
        val w = buf.getInt(smallStringTable + id * 4)
        return decode(w, (w and 1) != 0)
    }

    private fun decode(w: Int, isUtf16: Boolean): String {
        var offset = (w ushr 1) and 0x7FFFFF
        var length = w ushr 24
        if (length == 0xFF) {
            val entry = overflowStringTable + offset * 8
            offset = buf.getInt(entry)
            length = buf.getInt(entry + 4)
        }
        val from = stringStorage + offset
        return if (isUtf16) {
            String(data, from, length * 2, Charsets.UTF_16LE)
        } else {
            String(data, from, length, Charsets.ISO_8859_1)
        }
    }

    private fun sha1(from: Int, to: Int): ByteArray =
        MessageDigest.getInstance("SHA-1").apply { update(data, from, to - from) }.digest()

    private fun sha256Hex(from: Int, len: Int): String =
        MessageDigest.getInstance("SHA-256").apply { update(data, from, len) }.digest()
            .joinToString("") { "%02x".format(it) }

    private fun align4(x: Int): Int = (x + 3) and 3.inv()

    companion object {
        private const val HERMES_MAGIC = 0x1F1903C103BC1FC6L
        private const val SUPPORTED_VERSION = 96
        private const val HEADER_SIZE = 128
        private const val FOOTER_SIZE = 20
        private const val FLAG_OVERFLOWED = 0x20

        // LoadConstTrue r0 ; Ret r0   /   LoadConstFalse r0 ; Ret r0
        val RETURN_TRUE = byteArrayOf(120, 0, 92, 0)
        val RETURN_FALSE = byteArrayOf(121, 0, 92, 0)

        /** Abre o bundle, aplica [block] e grava o arquivo só se nada falhou. */
        fun edit(file: File, block: HermesBundle.() -> Unit) {
            require(file.isFile) { "Bundle não encontrado: ${file.path}" }
            val bundle = HermesBundle(file)
            bundle.block()
            bundle.save()
        }
    }
}
