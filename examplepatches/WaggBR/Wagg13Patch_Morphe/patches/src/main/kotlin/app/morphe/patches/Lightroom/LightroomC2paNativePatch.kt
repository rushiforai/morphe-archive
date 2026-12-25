package app.morphe.patches.lightroom

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import java.util.Base64

// Lightroom 12.0.11 — libadobe_c2pa.so: bypass do "ExecuteProgram" do PairIP.
//
// O PairIP virtualizou as chamadas libc dentro da libadobe_c2pa.so: os sites
// de memcpy/memset/malloc/etc. bl para stubs PLT cujos slots GOT ficam SEM
// relocation e com o valor inicial 0xea38d0 (= PLT0 no endereco link-time).
// No app original o libpairipcore.so preenche esses slots com dispatchers
// da VM em tempo de carga; no app re-assinado ele nao preenche, e o br x17
// do stub salta para o endereco absoluto 0xea38d0 (nao mapeado) -> SIGSEGV,
// exatamente o tombstone do salvar do "Remover" (edicao generativa dispara
// PrepareCAISigning -> adobe_context_create). Presets e mascaras nunca
// entram nessa lib (sem ingrediente CAI), por isso salvam normal.
//
// O mod limpo auditado (ReXdl/rockz5555) devirtualiza a lib inteira
// re-linkando os 73 imports libc; a lib do mod nao pode ser copiada, entao
// aqui o patch e cirurgico no stock:
//   1. cada stub PLT alvo e redirecionado (adrp/add/br) para um thunk nosso
//      na folga executavel do segmento LOAD sem secao (vaddr 0xfe0000,
//      file 0xfcc000; apos o stub de ~80 bytes do loader, o resto da pagina
//      e zero — 0x3f00 bytes a partir de +0x100);
//   2. memcpy/memset/memmove/memcmp sao implementacoes plain nossas;
//      malloc/calloc/free/posix_memalign/clock_gettime sao thunks que
//      resolvem o simbolo
//      real via dlsym(RTLD_DEFAULT) do stub PLT ja importado pela lib
//      (0xea3aa0) a cada chamada. Sem cache em memoria: o slack e RX (nao
//      aceita escrita — SEGV_ACCERR 2026-12-22 04:10) e extender o memsz
//      da .bss e ignorado pelo linker (guarda alem do memsz original —
//      SEGV_ACCERR em 0xfd3fa0, 2026-12-22 04:19). O caminho de sucesso
//      do dlsym do bionic nao aloca, entao nao ha recursao.
//
// NAO usar 0x6f1a98 como destino: e o miolo da funcao real em 0x6f1a70
// (a v1 sobrescreveu ali e o save quebrou com SIGILL no endereco — o loader
// do PairIP reescreve as funcoes virtualizadas conhecidas na carga).
// A v2 (so memcpy no slack) ainda crashava no mesmo fault: o caminho
// PrepareCAISigning chama malloc/calloc (stubs 0xea3a30/0xea3da0) antes do
// memcpy — por isso esta v3 cobre os sete stubs do caminho de alocacao.
//
// Evidencias (arm64-v8a do APKM stock 12.0.11-711201110):
//   - stubs originais unicos no arquivo (16 bytes cada, verificado); o
//     encoding do adrp/add do stub foi conferido contra o stub original
//     (palavra 0xd00005b0) e cada redirect foi desmontado (capstone);
//   - tombstone 2026-12-21 23:47:33: #00 pc 0xea38d0 <unknown>,
//     SEGV_MAPERR fault addr 0x0000000000ea38d0; frames via
//     adobe_context_create -> 0x6f1a70 -> 0x6f22a4 -> 0xb647b8 ->
//     tail-call 0xe60b04/0xe60c20 -> stubs PLT de malloc/calloc;
//   - mod: mesmo bl 0xea39b0 com reloc adicionado GOT 0xf593e8 ->
//     memcpy@LIBC; 3631 sites identicos -> todos os sites sao memcpy.
//
// Limitacoes: apenas arm64-v8a (armeabi-v7a permanece com o crash, offsets
// e encodings diferentes por ABI); as demais funcoes VM-izadas seguem
// quebradas ate patch iterativo guiado por tombstone.

// Blob montado com clang+ld.lld (aarch64), relocations resolvidas e bl para
// o stub do dlsym (0xea3aa0) patcheado; bytes conferidos via capstone nos
// enderecos finais. Layout (relativo a 0xfe0100): memcpy +0x00,
// memset +0x3c, memmove +0x84, thunk_malloc +0xd8, thunk_calloc +0x10c,
// thunk_free +0x140, thunk_posix_memalign +0x170, memcmp +0x1a4,
// thunk_clock_gettime +0x1d0, strings a partir de +0x800.
private val slackBlobBase64 = "6QMAqoIBALRfQADxqwAAVCMQwagDEIGoQkAA8Wr//1SiAAC0IxRAOAMUADhCBADxof//VOADCarAA1/WIgIAtCEcABLjAwCq5AMBqoQgBKqEQASqhIAEql9AAPGrAABUZIQA+GSEAPhCQADxav//VIIAALRhFAA4QgQA8cH//1TAA1/WggIAtB8AAesiAQBU4wMAquQDAariAQC0hRRAOGUUADhCBADxgf//VAoAABQDAAKLJAACi+IAALRjBADRhAQA0YUAQDllAAA5QgQA8UH//1TAA1/W4Ae+qeJ7AangAx+qAQAAkCEAJJEtDvuX6gMAquAHwajie8GoSgAAtEABH9bgAx+qwANf1uAHvqniewGp4AMfqgEAAJAhHCSRIA77l+oDAKrgB8Go4nvBqEoAALRAAR/W4AMfqsADX9bgB76p4nsBqeADH6oBAACQITgkkRMO+5fqAwCq4AfBqOJ7wahKAAC0QAEf1sADX9bgB76p4nsBqeADH6oBAACQIUwkkQcO+5fqAwCq4AfBqOJ7wahKAAC0QAEf1gAAgBLAA1/W4gAAtAUUQDgmFEA4vwAGa6EAAFRCBADxYf//VOADHyrAA1/WoAAGS8ADX9bgB76p4nsBqeADH6oBAACQIYgkke8N+5fqAwCq4AfBqOJ7wahKAAC0QAEf1gAAgBLAA1/WAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAABtYWxsb2MAY2FsbG9jAGZyZWUAcG9zaXhfbWVtYWxpZ24AY2xvY2tfZ2V0dGltZQA="

private data class Stub(val name: String, val fileOffset: Int, val original: ByteArray, val redirect: ByteArray)

private val stubs = listOf(
    Stub("memcpy", 0xE9F9B0, byteArrayOf(0xB0.toByte(), 0x05.toByte(), 0x00.toByte(), 0xD0.toByte(), 0x11.toByte(), 0xF6.toByte(), 0x41.toByte(), 0xF9.toByte(), 0x10.toByte(), 0xA2.toByte(), 0x0F.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte()), byteArrayOf(0xF1.toByte(), 0x09.toByte(), 0x00.toByte(), 0xB0.toByte(), 0x31.toByte(), 0x02.toByte(), 0x04.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte(), 0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())),
    Stub("memmove", 0xE9F9A0, byteArrayOf(0xB0.toByte(), 0x05.toByte(), 0x00.toByte(), 0xD0.toByte(), 0x11.toByte(), 0xF2.toByte(), 0x41.toByte(), 0xF9.toByte(), 0x10.toByte(), 0x82.toByte(), 0x0F.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte()), byteArrayOf(0xF1.toByte(), 0x09.toByte(), 0x00.toByte(), 0xB0.toByte(), 0x31.toByte(), 0x12.toByte(), 0x06.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte(), 0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())),
    Stub("memset", 0xE9F9F0, byteArrayOf(0xB0.toByte(), 0x05.toByte(), 0x00.toByte(), 0xD0.toByte(), 0x11.toByte(), 0x06.toByte(), 0x42.toByte(), 0xF9.toByte(), 0x10.toByte(), 0x22.toByte(), 0x10.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte()), byteArrayOf(0xF1.toByte(), 0x09.toByte(), 0x00.toByte(), 0xB0.toByte(), 0x31.toByte(), 0xF2.toByte(), 0x04.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte(), 0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())),
    Stub("malloc", 0xE9FA30, byteArrayOf(0xB0.toByte(), 0x05.toByte(), 0x00.toByte(), 0xD0.toByte(), 0x11.toByte(), 0x16.toByte(), 0x42.toByte(), 0xF9.toByte(), 0x10.toByte(), 0xA2.toByte(), 0x10.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte()), byteArrayOf(0xF1.toByte(), 0x09.toByte(), 0x00.toByte(), 0xB0.toByte(), 0x31.toByte(), 0x62.toByte(), 0x07.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte(), 0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())),
    Stub("calloc", 0xE9FDA0, byteArrayOf(0xB0.toByte(), 0x05.toByte(), 0x00.toByte(), 0xD0.toByte(), 0x11.toByte(), 0xF2.toByte(), 0x42.toByte(), 0xF9.toByte(), 0x10.toByte(), 0x82.toByte(), 0x17.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte()), byteArrayOf(0xF1.toByte(), 0x09.toByte(), 0x00.toByte(), 0xB0.toByte(), 0x31.toByte(), 0x32.toByte(), 0x08.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte(), 0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())),
    Stub("free", 0xE9FA20, byteArrayOf(0xB0.toByte(), 0x05.toByte(), 0x00.toByte(), 0xD0.toByte(), 0x11.toByte(), 0x12.toByte(), 0x42.toByte(), 0xF9.toByte(), 0x10.toByte(), 0x82.toByte(), 0x10.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte()), byteArrayOf(0xF1.toByte(), 0x09.toByte(), 0x00.toByte(), 0xB0.toByte(), 0x31.toByte(), 0x02.toByte(), 0x09.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte(), 0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())),
    Stub("posix_memalign", 0xE9FA40, byteArrayOf(0xB0.toByte(), 0x05.toByte(), 0x00.toByte(), 0xD0.toByte(), 0x11.toByte(), 0x1A.toByte(), 0x42.toByte(), 0xF9.toByte(), 0x10.toByte(), 0xC2.toByte(), 0x10.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte()), byteArrayOf(0xF1.toByte(), 0x09.toByte(), 0x00.toByte(), 0xB0.toByte(), 0x31.toByte(), 0xC2.toByte(), 0x09.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte(), 0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())),
    Stub("memcmp", 0xE9FA10, byteArrayOf(0xB0.toByte(), 0x05.toByte(), 0x00.toByte(), 0xD0.toByte(), 0x11.toByte(), 0x0E.toByte(), 0x42.toByte(), 0xF9.toByte(), 0x10.toByte(), 0x62.toByte(), 0x10.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte()), byteArrayOf(0xF1.toByte(), 0x09.toByte(), 0x00.toByte(), 0xB0.toByte(), 0x31.toByte(), 0x92.toByte(), 0x0A.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte(), 0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())),
    Stub("clock_gettime", 0xE9FDD0, byteArrayOf(0xB0.toByte(), 0x05.toByte(), 0x00.toByte(), 0xD0.toByte(), 0x11.toByte(), 0xFE.toByte(), 0x42.toByte(), 0xF9.toByte(), 0x10.toByte(), 0xE2.toByte(), 0x17.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte()), byteArrayOf(0xF1.toByte(), 0x09.toByte(), 0x00.toByte(), 0xB0.toByte(), 0x31.toByte(), 0x42.toByte(), 0x0B.toByte(), 0x91.toByte(), 0x20.toByte(), 0x02.toByte(), 0x1F.toByte(), 0xD6.toByte(), 0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())),
)

private const val SLACK_OFFSET = 0xFCC100 // vaddr 0xfe0100 no LOAD RX sem secao

// Sem `name`: dependencia interna de "Unlock premium" (AGENTS.md, "Patch
// selection"). O crash so existe com o premium destravado (sem unlock, o
// Remover nem abre o caminho generativo).
@Suppress("unused")
val lightroomC2paNativePatch = rawResourcePatch {
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_0_11)

    execute {
        val lib = get("lib/arm64-v8a/libadobe_c2pa.so")
            ?: throw PatchException("Lightroom: lib/arm64-v8a/libadobe_c2pa.so not found.")
        val bytes = lib.readBytes()
        val blob = Base64.getDecoder().decode(slackBlobBase64)

        // (1) bounds (patcher-notes.md §17)
        val slackEnd = (SLACK_OFFSET + blob.size).toLong()
        if (slackEnd > bytes.size) {
            throw PatchException("Lightroom: c2pa patch exceeds lib size (${bytes.size} bytes)")
        }
        for (stub in stubs) {
            if ((stub.fileOffset + stub.original.size).toLong() > bytes.size) {
                throw PatchException("Lightroom: c2pa stub ${stub.name} exceeds lib size")
            }
        }

        // (2) bytes esperados (ou ja redirecionado -> idempotente por stub)
        for (stub in stubs) {
            val cur = bytes.sliceArray(stub.fileOffset until stub.fileOffset + stub.original.size)
            if (!cur.contentEquals(stub.original) && !cur.contentEquals(stub.redirect)) {
                throw PatchException(
                    "Lightroom: c2pa PLT stub ${stub.name} mismatch at 0x${stub.fileOffset.toString(16)}",
                )
            }
        }
        val slackCur = bytes.sliceArray(SLACK_OFFSET until SLACK_OFFSET + blob.size)
        val slackIsBlob = slackCur.contentEquals(blob)
        if (!slackIsBlob && slackCur.any { it.toInt() != 0 }) {
            throw PatchException(
                "Lightroom: c2pa slack not zero at 0x${SLACK_OFFSET.toString(16)}",
            )
        }

        // (3) aplica
        if (!slackIsBlob) blob.copyInto(bytes, SLACK_OFFSET)
        for (stub in stubs) {
            val cur = bytes.sliceArray(stub.fileOffset until stub.fileOffset + stub.original.size)
            if (!cur.contentEquals(stub.redirect)) {
                stub.redirect.copyInto(bytes, stub.fileOffset)
            }
        }
        lib.writeBytes(bytes)
    }
}
