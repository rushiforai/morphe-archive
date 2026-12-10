package app.morphe.patches.miuinotes

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val EXTENSION_PACKAGE = "app.morphe.extension.miuinotes.account"
private const val AUTHENTICATOR_XML = "xiaomi_account_authenticator"
private const val SYNC_SERVICE = "com.miui.notes.cloudservice.NotesSyncService"

internal fun Element.child(tag: String, block: Element.() -> Unit = {}): Element {
    val element = ownerDocument.createElement(tag)
    element.block()
    appendChild(element)
    return element
}

// O app fala com o AccountManager real do Android (addAccount("com.xiaomi", ...), getAuthToken(conta, sid),
// getUserData("encrypted_user_id")), mas só o app "Conta Xiaomi" do firmware atende esse tipo de conta.
// Aqui o próprio app passa a registrar um autenticador para "com.xiaomi" (classes na extensão).
// Na MIUI/HyperOS o autenticador do sistema tem prioridade, então este registro fica sem uso.
private val miuiNotesAccountManifestPatch = resourcePatch(
    description = "Registers an in-app Xiaomi account authenticator and its login screen.",
) {
    compatibleWith(MIUI_NOTES_COMPATIBILITY)

    execute {
        // Sem label/ícone de propósito: os recursos do app têm nomes ofuscados e esses atributos são opcionais.
        val authenticator = get("res/xml/$AUTHENTICATOR_XML.xml")
        authenticator.parentFile?.mkdirs()
        authenticator.writeText(
            """<?xml version="1.0" encoding="utf-8"?>
<account-authenticator xmlns:android="http://schemas.android.com/apk/res/android"
    android:accountType="com.xiaomi" />
""",
        )

        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element")

            // Com uma conta com.xiaomi o Android passaria a acionar o NotesSyncService, que estende
            // classes do firmware (miui.cloud.sync.*) ausentes aqui e derrubaria o processo :sync.
            // Desabilitado, o sistema nem o registra como sync adapter.
            val services = doc.getElementsByTagName("service")
            var syncDisabled = false
            for (i in 0 until services.length) {
                val service = services.item(i) as? Element ?: continue
                if (service.getAttribute("android:name") == SYNC_SERVICE) {
                    service.setAttribute("android:enabled", "false")
                    syncDisabled = true
                }
            }
            if (!syncDisabled) {
                throw PatchException("<service $SYNC_SERVICE> not found (app version other than 3.3.2.3?)")
            }

            application.child("service") {
                setAttribute("android:name", "$EXTENSION_PACKAGE.XiaomiAccountService")
                setAttribute("android:exported", "true")
                child("intent-filter") {
                    child("action") { setAttribute("android:name", "android.accounts.AccountAuthenticator") }
                }
                child("meta-data") {
                    setAttribute("android:name", "android.accounts.AccountAuthenticator")
                    setAttribute("android:resource", "@xml/$AUTHENTICATOR_XML")
                }
            }

            application.child("activity") {
                setAttribute("android:name", "$EXTENSION_PACKAGE.XiaomiLoginActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.Light.NoActionBar")
                setAttribute(
                    "android:configChanges",
                    "orientation|screenSize|keyboardHidden|smallestScreenSize|screenLayout|uiMode",
                )
            }
        }
    }
}

@Suppress("unused")
val miuiNotesXiaomiAccountPatch = bytecodePatch(
    name = "Xiaomi account login",
    description = "Experimental. Adds an in-app Xiaomi account login so the app can sign in to Xiaomi services. Cloud sync is not included.",
    default = false,
) {
    compatibleWith(MIUI_NOTES_COMPATIBILITY)

    dependsOn(miuiNotesNonMiuiSupportPatch, miuiNotesAccountManifestPatch)

    // Sem bytecode a alterar: a conta é lida pelo shim miui.accounts.ExtraAccountManager e pelas chamadas
    // diretas do app ao AccountManager; o resto está na extensão e no manifest acima.
    execute {}
}
