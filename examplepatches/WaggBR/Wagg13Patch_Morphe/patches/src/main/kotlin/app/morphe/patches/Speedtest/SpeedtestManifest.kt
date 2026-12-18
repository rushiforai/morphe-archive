package app.morphe.patches.speedtest

import org.w3c.dom.Document
import org.w3c.dom.Element

// Remove do AndroidManifest os elementos `<tag>` cujo android:name esteja em `names`.
// Devolve os nomes que não foram achados, para o patch falhar alto (PatchException) se o manifest
// for de outra versão em vez de ficar quieto sem fazer nada.
internal fun Document.removeManifestEntries(tag: String, names: Set<String>): Set<String> {
    val found = mutableSetOf<String>()
    val nodes = getElementsByTagName(tag)
    // A NodeList é viva: percorre de trás para frente para poder remover.
    for (i in nodes.length - 1 downTo 0) {
        val node = nodes.item(i) as? Element ?: continue
        val name = node.getAttribute("android:name")
        if (name in names) {
            node.parentNode.removeChild(node)
            found += name
        }
    }
    return names - found
}

// Garante `<meta-data android:name=... android:value=...>` dentro de <application>
// (atualiza o valor se a chave já existir).
internal fun Document.setApplicationMetaData(name: String, value: String) {
    val application = getElementsByTagName("application").item(0) as Element
    val metas = application.getElementsByTagName("meta-data")
    for (i in 0 until metas.length) {
        val meta = metas.item(i) as Element
        if (meta.getAttribute("android:name") == name) {
            meta.setAttribute("android:value", value)
            return
        }
    }
    application.appendChild(
        createElement("meta-data").apply {
            setAttribute("android:name", name)
            setAttribute("android:value", value)
        },
    )
}
