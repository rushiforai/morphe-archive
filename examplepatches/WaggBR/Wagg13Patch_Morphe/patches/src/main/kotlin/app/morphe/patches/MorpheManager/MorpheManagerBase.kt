/*
 * Base comum dos patches do Morphe Manager: versões compatíveis, extensão em Java e funções de busca.
 *
 * Os patches NÃO usam os nomes gerados pelo compilador (ex.: `$r8$lambda$abc123`), porque eles mudam
 * a cada versão. Cada método é achado pelo que ele faz (quais funções chama, que campos lê). Onde o
 * patch usa registradores fixos, o tamanho do método é conferido: se o Manager mudar por dentro, o
 * patch para com uma mensagem clara em vez de gerar um app que fecha ao abrir.
 *
 * Para liberar uma versão nova: rode dev-tools/check_manager_apk.py nela e, se der COMPATÍVEL,
 * acrescente a versão na lista `targets` abaixo.
 */

package app.morphe.patches.morphemanager

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Versões do Manager em que os patches foram conferidos. A lista aparece para o usuário no Morphe. */
internal val MORPHE_MANAGER_COMPATIBILITY = Compatibility(
    name = "Morphe Manager",
    packageName = "app.morphe.manager",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x00AEEF,
    targets = listOf(
        AppTarget(version = "2.7.1"),
        AppTarget(version = "2.8.0"),
        AppTarget(version = "2.10.2"),
        AppTarget(version = "2.11.0"),
    ),
)

/** Código em Java compartilhado pelos patches (contador de avisos, leitura da rolagem). */
internal val managerExtensionPatch = bytecodePatch(
    description = "Shared code used by the Morphe Manager patches.",
) {
    extendWith("extensions/extension.mpe")
}

// ---------------------------------------------------------------- buscas para os Fingerprints

/** O método chama alguma função chamada [name]? */
internal fun Method.callsMethod(name: String): Boolean =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == name
    } == true

/** O método lê algum campo chamado [name]? */
internal fun Method.readsField(name: String): Boolean =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == name
    } == true

// ---------------------------------------------------------------- buscas e conferências na edição

/** Índice da primeira chamada ao método [methodName] a partir de [startIndex]. */
internal fun MutableMethod.indexOfCall(methodName: String, startIndex: Int = 0): Int {
    val instructions = implementation!!.instructions.toList()
    for (i in startIndex until instructions.size) {
        val reference = (instructions[i] as? ReferenceInstruction)?.reference
        if (reference is MethodReference && reference.name == methodName) return i
    }
    throw PatchException("Chamada a $methodName não encontrada em $name")
}

/** Índice da primeira leitura do campo [fieldName] a partir de [startIndex]. */
internal fun MutableMethod.indexOfField(fieldName: String, startIndex: Int = 0): Int {
    val instructions = implementation!!.instructions.toList()
    for (i in startIndex until instructions.size) {
        val reference = (instructions[i] as? ReferenceInstruction)?.reference
        if (reference is FieldReference && reference.name == fieldName) return i
    }
    throw PatchException("Campo $fieldName não encontrado em $name")
}

/** A instrução em [index] chama a função [methodName]? */
internal fun MutableMethod.isCallAt(index: Int, methodName: String): Boolean {
    val reference = (implementation!!.instructions.toList().getOrNull(index) as? ReferenceInstruction)?.reference
    return reference is MethodReference && reference.name == methodName
}

/**
 * Os trechos de smali usam registradores fixos (os que estavam livres na versão conferida). Se o
 * tamanho do método mudou, esses registradores podem não servir mais: melhor parar aqui.
 */
internal fun MutableMethod.requireRegisterCount(expected: Int) {
    val actual = implementation!!.registerCount
    if (actual != expected) {
        throw PatchException(
            "$name tem $actual registradores (esperado $expected): esta versão do Manager mudou por dentro. " +
                "Rode dev-tools/check_manager_apk.py e atualize os patches.",
        )
    }
}
