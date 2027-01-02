/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.yahoofinance.shared.Constants.PACKAGE_NAME
import dev.hyzor.patches.yahoofinance.shared.Constants.YAHOO_FINANCE
import dev.hyzor.patches.yahoofinance.shared.forEachMatchingMethod
import dev.hyzor.patches.yahoofinance.shared.yahoofinanceExtensionPatch
import org.w3c.dom.Element

// Sends the app's traffic through a proxy chosen in the patch option, for example Orbot's local
// SOCKS proxy to use Tor, or a SOCKS5 server from a VPN service with its username and password.
// ProxyRouter replaces the default ProxySelector when the app starts, which both OkHttp and
// HttpURLConnection ask. Connections fail if the proxy is down, instead of going out directly.
// WebViews do not use the ProxySelector.

private const val PROXY_ROUTER = "Ldev/hyzor/extension/yahoofinance/ProxyRouter;"
private const val EXTENSION_PACKAGE = "Ldev/hyzor/extension/"

@Suppress("unused")
val routeThroughProxyPatch = patch(
    name = "Route traffic through a proxy",
    description = "Sends the app's network traffic through a proxy you choose, such as Orbot or a VPN " +
        "service's SOCKS5 server.",
    default = false,
) {
    compatibleWith(YAHOO_FINANCE)
    dependsOn(yahoofinanceExtensionPatch, spoofCertificateHeaderPatch)

    val proxy by stringOption(
        key = "proxy",
        default = "socks5://127.0.0.1:9050",
        values = mapOf(
            "Orbot (Tor), SOCKS" to "socks5://127.0.0.1:9050",
            "Orbot (Tor), HTTP" to "http://127.0.0.1:8118",
        ),
        title = "Proxy",
        description = "The proxy address, as socks5://host:port or http://host:port. A SOCKS5 proxy that " +
            "needs a login is written socks5://user:password@host:port; the login is stored in the " +
            "patched app.",
        required = true,
    )

    execute {
        val spec = proxy?.trim().orEmpty()
        val plain = Regex("^(socks5?|https?)://[^\\s:/@]+:\\d{1,5}/?$")
        val withLogin = Regex("^socks5?://[^\\s:/@]+:[^\\s@]*@[^\\s:/@]+:\\d{1,5}/?$")
        if (!plain.matches(spec) && !withLogin.matches(spec)) {
            throw PatchException(
                "Proxy must look like socks5://host:port, socks5://user:password@host:port, or http://host:port",
            )
        }
        val port = Regex(":(\\d{1,5})/?$").find(spec)?.groupValues?.get(1)?.toIntOrNull()
        if (port == null || port !in 1..65535) {
            throw PatchException("Proxy port must be between 1 and 65535")
        }

        // The option value is written into proxySpec(), which the extension reads at install().
        val specEscaped = spec.replace("\\", "\\\\").replace("\"", "\\\"")
        forEachMatchingMethod(
            { it.type == PROXY_ROUTER },
            { it.name == "proxySpec" },
        ) {
            it.addInstructions(0, "const-string v0, \"$specEscaped\"\nreturn-object v0")
        }

        fun allClasses(): List<ClassDef> = mutableListOf<ClassDef>().also { classes ->
            classDefForEach { classes += it }
        }

        // The app's own Application class: the one Android instantiates from the manifest.
        // Fall back to the leaf Application subclass when the manifest does not name one.
        val manifestApplication = document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
            application?.getAttribute("android:name")?.takeIf { it.isNotBlank() }?.let { name ->
                val full = when {
                    name.startsWith(".") -> PACKAGE_NAME + name
                    !name.contains(".") -> "$PACKAGE_NAME.$name"
                    else -> name
                }
                "L${full.replace('.', '/')};"
            }
        }?.takeIf { classDefByOrNull(it) != null }

        val appClasses = if (manifestApplication != null) {
            setOf(manifestApplication)
        } else {
            val classes = allClasses()
            val applicationSubclasses = mutableSetOf("Landroid/app/Application;")
            var changed = true
            while (changed) {
                changed = false
                for (classDef in classes) {
                    if (classDef.type !in applicationSubclasses && classDef.superclass in applicationSubclasses) {
                        applicationSubclasses += classDef.type
                        changed = true
                    }
                }
            }
            applicationSubclasses.remove("Landroid/app/Application;")
            val superclasses = classes.mapNotNull { it.superclass }.toSet()
            applicationSubclasses.filter {
                it !in superclasses && !it.startsWith(EXTENSION_PACKAGE)
            }.toSet()
        }

        // The router starts in the Application constructor, right after its super() call.
        // Android creates content providers before Application.onCreate, and an OkHttp client
        // built there would keep the original ProxySelector. onCreate also starts it, as a
        // fallback. It runs once even when one Application class extends another.
        var insertedInits = 0
        forEachMatchingMethod(
            { it.type in appClasses },
            { it.name == "<init>" && it.implementation != null },
        ) { method ->
            val superCall = method.implementation!!.instructions.indexOfFirst {
                val opcode = it.opcode
                (opcode == Opcode.INVOKE_DIRECT || opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>"
            }
            if (superCall != -1) {
                method.addInstruction(superCall + 1, "invoke-static {}, $PROXY_ROUTER->install()V")
                insertedInits++
            }
        }

        val creates = forEachMatchingMethod(
            { it.type in appClasses },
            { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" },
        ) { it.addInstructions(0, "invoke-static {}, $PROXY_ROUTER->install()V") }
        if (insertedInits != 0 || creates != 0) return@execute

        // Content providers run before the app's own Application code, so the router starts in
        // the first provider's onCreate if there is no Application class.
        val classes = allClasses()
        val providerClasses = mutableSetOf("Landroid/content/ContentProvider;")
        var changed = true
        while (changed) {
            changed = false
            for (classDef in classes) {
                if (classDef.type !in providerClasses && classDef.superclass in providerClasses) {
                    providerClasses += classDef.type
                    changed = true
                }
            }
        }
        providerClasses.remove("Landroid/content/ContentProvider;")
        val providers = forEachMatchingMethod(
            { it.type in providerClasses && !it.type.startsWith(EXTENSION_PACKAGE) },
            {
                it.name == "onCreate" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "Z" &&
                    it.implementation != null
            },
        ) { it.addInstructions(0, "invoke-static {}, $PROXY_ROUTER->install()V") }
        if (providers == 0) {
            throw PatchException("No Application class or content provider found to start the proxy router")
        }
    }
}
