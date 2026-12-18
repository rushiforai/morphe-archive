package app.morphe.patches.happymod

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.inputStreamFromBundledResource
import java.io.ByteArrayInputStream
import java.util.function.Supplier

// Desempacotamento do HappyMod 3.4.5 (parte dex): injeta os dexes reais do app.
//
// O classes.dex visivel do APK e so o loader do SecShell + SDKs de infra
// (Firebase, AndroidX). O codigo com.happymod.apk.* so existe em memoria,
// injetado pelo packer em runtime (4 dexes Anonymous-DexFile). Eles foram
// despejados das regioes [anon:dalvik-DEX data] de um processo original
// rodando (/proc/<pid>/mem com root, processo parado) e escavados pelo magic
// dex\n035; estao em resources/happymod/ como classes.dex..classes4.dex
// (~21 mil classes no total, a principal com as classes com.happymod.apk.*).
//
// O dex visivel fica como classes.dex do APK final (ele e a infra; foi assim
// que o runtime original montou a classpath: visivel + injetados). Como no
// merge do PairIP (shared/misc/pairip), os dumpados entram via extendWithAll.
//
// Sem `name`: essencial (ver happyModUnpackResourcesPatch).
private val DEX_MAGIC = byteArrayOf(0x64, 0x65, 0x78, 0x0A) // dex\n

private fun bundledDex(name: String): ByteArray {
    val bytes = inputStreamFromBundledResource("happymod", name)?.use { it.readBytes() }
        ?: throw PatchException("HappyMod: dex dumpado happymod/$name não encontrado no bundle.")
    if (bytes.size < DEX_MAGIC.size || !DEX_MAGIC.indices.all { bytes[it] == DEX_MAGIC[it] }) {
        throw PatchException("HappyMod: happymod/$name não é um dex válido (magic ausente).")
    }
    return bytes
}

@Suppress("unused")
internal val happyModUnpackDexPatch = bytecodePatch {
    compatibleWith(HAPPYMOD_COMPATIBILITY)

    extendWithAll {
        listOf("classes.dex", "classes2.dex", "classes3.dex", "classes4.dex").map { name ->
            Supplier { ByteArrayInputStream(bundledDex(name)) }
        }
    }
}
