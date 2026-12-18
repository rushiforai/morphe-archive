package app.morphe.patches.happymod

import org.w3c.dom.Document
import org.w3c.dom.Element

// Helpers de DOM puros (sem dependência do patcher) para o AndroidManifest.xml e para o
// res/xml/network_security_config.xml. Todos devolvem contagens/booleanos; quem decide
// falhar com PatchException é o patch que chama.

internal fun Document.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

/** Remove <uses-permission> pelo nome. Devolve quantas foram removidas. */
internal fun Document.removeUsesPermissions(names: Set<String>): Int {
    var removed = 0
    for (el in elements("uses-permission")) {
        if (el.getAttribute("android:name") in names) {
            el.parentNode?.removeChild(el)
            removed++
        }
    }
    return removed
}

/** Cria ou atualiza um <meta-data> filho direto de <application>. */
internal fun Document.setApplicationMetaData(name: String, value: String): Boolean {
    val application = elements("application").firstOrNull() ?: return false
    val existing = elements("meta-data").firstOrNull {
        it.parentNode == application && it.getAttribute("android:name") == name
    }
    val target = existing ?: createElement("meta-data").also {
        it.setAttribute("android:name", name)
        application.appendChild(it)
    }
    target.setAttribute("android:value", value)
    return true
}

/** Muda um atributo de um componente (activity/service/receiver/provider) pelo nome da classe. */
internal fun Document.setComponentAttribute(
    tag: String,
    className: String,
    attribute: String,
    value: String,
): Boolean {
    val component = elements(tag).firstOrNull { it.getAttribute("android:name") == className }
        ?: return false
    component.setAttribute(attribute, value)
    return true
}

internal fun Document.setApplicationAttribute(attribute: String, value: String): Boolean {
    val application = elements("application").firstOrNull() ?: return false
    application.setAttribute(attribute, value)
    return true
}

/**
 * Acrescenta ao network_security_config um <domain-config> que impede qualquer conexão com
 * os domínios dados: cleartext proibido e <trust-anchors> vazio, então nenhum certificado
 * HTTPS é aceito para eles e o handshake falha. Funciona na pilha Java do app e no WebView.
 * Domínios que já aparecem no arquivo (de outro bloco) são ignorados. Devolve quantos entraram.
 */
internal fun Document.blockDomainsInNetworkConfig(domains: List<String>): Int {
    val already = elements("domain").map { it.textContent.trim().lowercase() }.toSet()
    val fresh = domains.map { it.trim().lowercase() }.distinct().filter { it !in already }
    if (fresh.isEmpty()) return 0

    val block = createElement("domain-config")
    block.setAttribute("cleartextTrafficPermitted", "false")
    for (host in fresh) {
        val domain = createElement("domain")
        domain.setAttribute("includeSubdomains", "true")
        domain.textContent = host
        block.appendChild(domain)
    }
    block.appendChild(createElement("trust-anchors"))
    documentElement.appendChild(block)
    return fresh.size
}
