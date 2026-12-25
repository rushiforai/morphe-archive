package app.morphe.patches.claude

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

// ============================================================================
// Suporte a GmsCore/microG (contas Google).
//
// O Claude foi reassinado e continua chamando "com.google.android.gms" e as ações
// "com.google.android.gms.*"/"com.google.android.c2dm.*". O GmsCore instalado se declara como
// "app.revanced.android.gms" e registra essas mesmas ações já com o prefixo "app.revanced".
// O patch faz duas coisas que precisam andar juntas:
//
// 1. Manifest: permite a assinatura falsa (FAKE_PACKAGE_SIGNATURE), declara o pacote do GmsCore em
//    <queries> (visibilidade de pacotes no Android 11+), informa ao GmsCore qual é o pacote e a
//    assinatura originais (SPOOFED_PACKAGE_NAME/SPOOFED_PACKAGE_SIGNATURE, SHA-1 do certificado
//    da Play Store) e reescreve as permissões/ações c2dm no próprio manifest.
// 2. DEX: reescreve as const-string que apontam para o GmsCore (pacote, ações e autoridades) e
//    força a checagem de disponibilidade a retornar SUCCESS, que senão compara a assinatura do
//    GmsCore com a da Play Store e falha.
//
// A assinatura falsa usa SHA-1 (PackageUtils.firstSignatureDigest no GmsCore), não SHA-256:
// 305a1e8a... é o SHA-256 do certificado; a2fc9db5... é o SHA-1 que o GmsCore espera.
// ============================================================================

private const val GMS_CORE_PACKAGE = "app.revanced.android.gms"
private const val GMS_CORE_VENDOR_GROUP = "app.revanced"
private const val CLAUDE_STOCK_CERT_SHA1 = "a2fc9db5a6a9fe2e3694a33cf32aaa9941fd5a1d"

// usadas por esta versão do Claude: identitycredentials (Credential Manager) e SmsRetrieverApiService.
private val GMS_PERMISSIONS = setOf(
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.phone.permission.SEND",
    "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION",
    "com.google.android.gms.permission.CAR_FUEL",
    "com.google.android.gms.permission.CAR_INFORMATION",
    "com.google.android.gms.permission.CAR_MILEAGE",
    "com.google.android.gms.permission.CAR_SPEED",
    "com.google.android.gms.permission.CAR_VENDOR_EXTENSION",
    "com.google.android.googleapps.permission.GOOGLE_AUTH",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
    "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
    "com.google.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
    "com.google.android.gtalkservice.permission.GTALK_SERVICE",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
)

private val GMS_ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.c2dm.intent.UNREGISTER",
    "com.google.android.contextmanager.service.ContextManagerService.START",
    "com.google.android.gcm.intent.SEND",
    "com.google.android.gms.accounts.ACCOUNT_SERVICE",
    "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS",
    "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS",
    "com.google.android.gms.accountsettings.action.VIEW_SETTINGS",
    "com.google.android.gms.accountsettings.MY_ACCOUNT",
    "com.google.android.gms.accountsettings.PRIVACY_SETTINGS",
    "com.google.android.gms.accountsettings.SECURITY_SETTINGS",
    "com.google.android.gms.ads.identifier.service.EVENT_ATTESTATION",
    "com.google.android.gms.analytics.service.START",
    "com.google.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.account.authenticator.auto.service.START",
    "com.google.android.gms.auth.account.authenticator.tv.service.START",
    "com.google.android.gms.auth.account.data.service.START",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.phone.service.InternalService.START",
    "com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.be.appcert.AppCertService",
    "com.google.android.gms.auth.blockstore.service.START",
    "com.google.android.gms.auth.config.service.START",
    "com.google.android.gms.auth.cryptauth.cryptauthservice.START",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.login.LOGIN",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.checkin.BIND_TO_SERVICE",
    "com.google.android.gms.clearcut.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.download.START",
    "com.google.android.gms.common.service.START",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.config.START",
    "com.google.android.gms.drive.ApiService.START",
    "com.google.android.gms.droidguard.service.START",
    "com.google.android.gms.fido.fido2.privileged.START",
    "com.google.android.gms.fido.fido2.regular.START",
    "com.google.android.gms.fonts.service.START",
    "com.google.android.gms.games.service.START",
    "com.google.android.gms.gass.START",
    "com.google.android.gms.googlehelp.HELP",
    "com.google.android.gms.googlehelp.service.GoogleHelpService.START",
    "com.google.android.gms.identity.service.BIND",
    "com.google.android.gms.identitycredentials.service.START",
    "com.google.android.gms.instantapps.START",
    "com.google.android.gms.location.reporting.service.START",
    "com.google.android.gms.locationsharing.api.START",
    "com.google.android.gms.measurement.START",
    "com.google.android.gms.nearby.connection.service.START",
    "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START",
    "com.google.android.gms.notifications.service.START",
    "com.google.android.gms.people.service.START",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.safetynet.service.START",
    "com.google.android.gms.signin.service.START",
    "com.google.android.gms.tapandpay.service.BIND",
    "com.google.android.gms.update.START_API_SERVICE",
    "com.google.android.gms.update.START_SERVICE",
    "com.google.android.gms.wallet.service.BIND",
    "com.google.android.gms.wearable.BIND",
    "com.google.android.gms.wearable.DATA_CHANGED",
    "com.google.android.gsf.action.GET_GLS",
    "com.google.firebase.auth.api.gms.service.START",
    "com.google.firebase.dynamiclinks.service.START",
    "com.google.iid.TOKEN_REQUEST",
)

private val GMS_AUTHORITIES = setOf(
    "com.google.android.gms.fileprovider",
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.settings",
)

private const val C2DM_PREFIX = "com.google.android.c2dm"
private const val C2DM_PREFIX_RENAMED = "$GMS_CORE_VENDOR_GROUP.android.c2dm"

private val claudeGmsCoreManifestPatch = resourcePatch(
    description = "Adds the MicroG signature-spoofing metadata and GmsCore package visibility.",
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.getElementsByTagName("manifest").item(0) as Element
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element")

            // Permite que o GmsCore aceite a assinatura declarada no meta-data abaixo.
            val spoofPermission = "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE"
            val usesPermissions = doc.getElementsByTagName("uses-permission")
            val hasSpoofPermission = (0 until usesPermissions.length).any { index ->
                (usesPermissions.item(index) as? Element)?.getAttribute("android:name") == spoofPermission
            }
            if (!hasSpoofPermission) {
                val permission = doc.createElement("uses-permission") as Element
                permission.setAttribute("android:name", spoofPermission)
                manifest.appendChild(permission)
            }

            // Visibilidade do pacote do GmsCore (Android 11+).
            val queries = doc.getElementsByTagName("queries").item(0) as? Element
                ?: (doc.createElement("queries") as Element).also {
                    manifest.insertBefore(it, application)
                }
            val hasGmsCorePackage = (0 until queries.childNodes.length).any { index ->
                val node = queries.childNodes.item(index)
                node is Element && node.tagName == "package" &&
                    node.getAttribute("android:name") == GMS_CORE_PACKAGE
            }
            if (!hasGmsCorePackage) {
                val packageElement = doc.createElement("package") as Element
                packageElement.setAttribute("android:name", GMS_CORE_PACKAGE)
                queries.appendChild(packageElement)
            }

            fun Element.upsertMetaData(name: String, value: String) {
                for (index in 0 until childNodes.length) {
                    val node = childNodes.item(index)
                    if (node is Element && node.tagName == "meta-data" &&
                        node.getAttribute("android:name") == name
                    ) {
                        node.setAttribute("android:value", value)
                        return
                    }
                }
                val metaData = doc.createElement("meta-data") as Element
                metaData.setAttribute("android:name", name)
                metaData.setAttribute("android:value", value)
                appendChild(metaData)
            }

            val originalPackageName = manifest.getAttribute("package")
            application.upsertMetaData(
                "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME",
                originalPackageName,
            )
            application.upsertMetaData(
                "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE",
                CLAUDE_STOCK_CERT_SHA1,
            )
            application.upsertMetaData(
                "$GMS_CORE_PACKAGE.MICROG_PACKAGE_NAME",
                GMS_CORE_PACKAGE,
            )

            // O GmsCore se declara com as ações/permissões c2dm já renomeadas; o manifest do app
            // precisa casar para o push/FCM e as permissões continuarem resolvendo.
            val elements = doc.getElementsByTagName("*")
            for (index in 0 until elements.length) {
                val element = elements.item(index) as? Element ?: continue
                for (attribute in listOf("android:name", "android:permission")) {
                    if (!element.hasAttribute(attribute)) continue
                    val value = element.getAttribute(attribute)
                    if (value.startsWith(C2DM_PREFIX)) {
                        element.setAttribute(attribute, value.replaceFirst(C2DM_PREFIX, C2DM_PREFIX_RENAMED))
                    }
                }
            }

            // Permissões do GMS pedidas pelo app também precisam existir no vendor instalado
            // (ex.: com.google.android.gms.permission.AD_ID → <vendor>.android.gms.permission.AD_ID).
            (0 until doc.getElementsByTagName("uses-permission").length)
                .mapNotNull { doc.getElementsByTagName("uses-permission").item(it) as? Element }
                .forEach { element ->
                    val name = element.getAttribute("android:name")
                    if (name in GMS_PERMISSIONS) {
                        element.setAttribute("android:name", name.replace("com.google", GMS_CORE_VENDOR_GROUP))
                    }
                }
        }
    }
}

// isGooglePlayServicesAvailable(Context, int): até 1.261120.19 lia o metadata do manifest
// ("com.google.android.gms.version", "com.google.app.id") no próprio método.
private object GooglePlayServicesAvailabilityFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf("com.google.android.gms.version", "com.google.app.id"),
)

// 1.261209.19: a leitura do metadata foi para outra classe (leitor de metadata do GMS), então o
// método não tem mais essas duas strings. Ancora nos logs da própria checagem, que não mudam.
private object GooglePlayServicesAvailabilityModernFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(
        "GooglePlayServicesUtil",
        " requires Google Play services, but they are missing.",
    ),
)

private const val GMS_NOT_AVAILABLE_NOTICE = "Google Play Services not available"
private const val SERVICE_CHECK_CONTEXT = "Landroid/content/Context;"

// Log emitido pelo provedor de Play Integrity do Claude quando o mint falha. Reproduzido no
// Moto G6 Play (1.261211.19): tocar em "Continuar com o Google" dispara requestIntegrityToken,
// o PlayCore ligado à Play Store real rejeita o app reassinado (IntegrityServiceException) e o
// fluxo de login aborta em silêncio, antes do Credential Manager. O stub devolve sucesso com
// token dummy no início do método, sem depender de nomes ofuscados (ver execute abaixo).
private const val PLAY_INTEGRITY_FAIL_LOG = "Play Integrity request failed: "

@Suppress("unused")
val claudeGmsCoreSupportPatch = bytecodePatch(
    name = "GmsCore support (microG)",
    description = "Routes Google Play Services calls to GmsCore/microG so Google account sign-in works " +
        "after the app is re-signed. Requires GmsCore (app.revanced.android.gms) installed.",
    default = false,
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    dependsOn(claudeGmsCoreManifestPatch)

    execute {
        val renames = buildMap {
            put("com.google", GMS_CORE_VENDOR_GROUP)
            put("com.google.android.gms", GMS_CORE_PACKAGE)
            // Tipo do Credential Manager (Google ID token): no GmsCore o TYPE_* é namespaced
            // pelo vendor ("app.revanced.android.libraries.identity.googleid.…") e a rota do
            // chooser só aceita esse valor — com "com.google.…" ela responde
            // TYPE_NO_CREDENTIAL "Unsupported type" (reproduzido no Moto G6 Play via Frida).
            // As chaves BUNDLE_KEY_* continuam "com.google.…" dos dois lados: não renomear.
            put(
                "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
                "$GMS_CORE_VENDOR_GROUP.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
            )
            // O provider subscribedfeeds do GmsCore vive em <vendor>.android.gsf.subscribedfeeds.
            put("subscribedfeeds", "$GMS_CORE_VENDOR_GROUP.android.gsf.subscribedfeeds")
            (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES).forEach { name ->
                put(name, name.replace("com.google", GMS_CORE_VENDOR_GROUP))
            }
        }

        val replaced = mutableSetOf<String>()

        getAllClassesWithStrings().forEach { classDef ->
            val mutableClass by lazy { mutableClassDefBy(classDef) }

            classDef.methods.forEach { method ->
                val mutableMethod by lazy { mutableClass.findMutableMethodOf(method) }

                method.implementation?.instructions?.forEachIndexed { index, instruction ->
                    val value = instruction.getReference<StringReference>()?.string ?: return@forEachIndexed
                    val renamed = renames[value] ?: return@forEachIndexed

                    val register = (instruction as OneRegisterInstruction).registerA
                    mutableMethod.replaceInstruction(index, "const-string v$register, \"$renamed\"")
                    replaced += value
                }
            }
        }

        for (required in listOf("com.google", "com.google.android.gms")) {
            if (required !in replaced) {
                println("GmsCore support: string \"$required\" not found — continuing.")
            }
        }
        if (replaced.isEmpty()) {
            throw PatchException(
                "Nenhuma string do GMS foi encontrada (versão do app diferente de 1.261119.19/1.261120.19/1.261209.19/1.261211.19?)",
            )
        }

        // Lançador "Google Play Services not available": vira no-op para não derrubar o app
        // quando algum caminho não consulta a checagem de disponibilidade abaixo.
        // Varredura direta por assinatura + literal, em vez de Fingerprint, para sobreviver a
        // mudanças de nome de classe/método entre versões.
        var serviceCheckPatched = false
        getAllClassesWithStrings().forEach { classDef ->
            val mutableClass by lazy { mutableClassDefBy(classDef) }
            classDef.methods.forEach methodLoop@{ method ->
                if (method.returnType != "V") return@methodLoop
                // (Context)V até 1.261120.19; (Context, int)V em 1.261209.19.
                val parameters = method.parameterTypes.map { it.toString() }
                if (parameters.isEmpty() || parameters.size > 2 || parameters[0] != SERVICE_CHECK_CONTEXT) {
                    return@methodLoop
                }
                if (parameters.size == 2 && parameters[1] != "I") return@methodLoop
                val hasNotice = method.implementation?.instructions?.any { instruction ->
                    instruction.getReference<StringReference>()?.string == GMS_NOT_AVAILABLE_NOTICE
                } ?: false
                if (!hasNotice) return@methodLoop

                mutableClass.findMutableMethodOf(method).addInstruction(0, "return-void")
                serviceCheckPatched = true
            }
        }
        if (!serviceCheckPatched) {
            println("GmsCore support: service check not found — throw path left untouched.")
        }

        val availabilityMethod = GooglePlayServicesAvailabilityFingerprint.methodOrNull
            ?: GooglePlayServicesAvailabilityModernFingerprint.methodOrNull
        if (availabilityMethod != null) {
            availabilityMethod.returnEarly(0)
        } else {
            println(
                "GmsCore support: availability check not found — signature bypass skipped " +
                    "(renamed package strings may be enough).",
            )
        }

        // Gate de Play Integrity: sem ele o login com Google nunca chega ao Credential Manager
        // (ver PLAY_INTEGRITY_FAIL_LOG acima). O método é localizado pelo log de falha e o tipo
        // de resultado de sucesso é descoberto pelo único new-instance com construtor (String)
        // seguido de invoke-direct no <init> logo adiante — nenhum nome ofuscado é fixado.
        var integrityStubbed = false
        getAllClassesWithStrings().forEach { classDef ->
            val mutableClass by lazy { mutableClassDefBy(classDef) }
            classDef.methods.forEach methodLoop@{ method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@methodLoop
                val hasFailLog = instructions.any { instruction ->
                    instruction.getReference<StringReference>()?.string == PLAY_INTEGRITY_FAIL_LOG
                }
                if (!hasFailLog) return@methodLoop

                val successType = instructions.withIndex().firstNotNullOfOrNull { (index, instruction) ->
                    if (instruction.opcode != Opcode.NEW_INSTANCE) return@firstNotNullOfOrNull null
                    val type = ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type
                        ?: return@firstNotNullOfOrNull null
                    val register = (instruction as? OneRegisterInstruction)?.registerA
                        ?: return@firstNotNullOfOrNull null
                    val ctor = instructions.getOrNull(index + 1) as? FiveRegisterInstruction
                        ?: return@firstNotNullOfOrNull null
                    if (ctor.opcode != Opcode.INVOKE_DIRECT || ctor.registerC != register) {
                        return@firstNotNullOfOrNull null
                    }
                    val ref = (ctor as ReferenceInstruction).reference as? MethodReference
                        ?: return@firstNotNullOfOrNull null
                    if (ref.name != "<init>" || ref.definingClass != type ||
                        ref.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;")
                    ) {
                        return@firstNotNullOfOrNull null
                    }
                    type
                } ?: return@methodLoop

                mutableClass.findMutableMethodOf(method).addInstructions(
                    0,
                    """
                        const-string v0, "morphe"
                        new-instance v1, $successType
                        invoke-direct {v1, v0}, $successType-><init>(Ljava/lang/String;)V
                        return-object v1
                    """,
                )
                integrityStubbed = true
            }
        }
        if (!integrityStubbed) {
            println("GmsCore support: Play Integrity gate not found — Google sign-in may still abort on re-signed builds.")
        }

        // Android 14+: o AndroidX Credentials escolhe o provider do framework
        // (android.credentials.CredentialManager) antes do PlayServices, e o provider framework
        // do GmsCore só trata passkeys/senhas — o Google ID token volta como
        // NoCredentialException ("No credentials available on this device", reproduzido no
        // Poco Android 16). Forçar isAvailableOnDevice() do provider framework para false faz
        // a factory cair para o CredentialProviderPlayServicesImpl, que usa o binder
        // identitycredentials do GmsCore (o caminho que funciona no Android 13).
        // Âncora estrutural: classe com campo Landroid/credentials/CredentialManager; cujo
        // construtor lê getSystemService("credential").
        var frameworkProviderDisabled = false
        classDefForEach { classDef ->
            if (classDef.fields.none { it.type.toString() == SERVICE_CHECK_CONTEXT_CREDENTIAL_MANAGER }) {
                return@classDefForEach
            }
            val ctorReadsCredentialService = classDef.methods.any { method ->
                method.name == "<init>" && method.implementation?.instructions?.any { instruction ->
                    instruction.getReference<StringReference>()?.string == "credential"
                } == true
            }
            if (!ctorReadsCredentialService) return@classDefForEach

            classDef.methods.forEach { method ->
                if (method.name == "isAvailableOnDevice" && method.returnType == "Z" &&
                    method.parameterTypes.isEmpty()
                ) {
                    mutableClassDefBy(classDef).findMutableMethodOf(method).returnEarly(false)
                    frameworkProviderDisabled = true
                }
            }
        }
        if (!frameworkProviderDisabled) {
            println("GmsCore support: framework credential provider not found — Android 14+ Google sign-in may use the framework path.")
        }

        // Android 14+: mesmo caindo para o provider PlayServices, o controller novo
        // (identityauth) parseia a resposta esperando um GetCredentialResponse parcelable do
        // framework. O chooser do GmsCore devolve Bundle no mesmo extra (formato antigo,
        // aceito no Android 13) — o cast falha e o login vira "No provider data returned"
        // (reproduzido no Poco Android 16). Fallback no parser: se o extra for Bundle, montar
        // o mesmo wrapper a partir de EXTRA_CREDENTIAL_TYPE/DATA, igual ao branch antigo.
        // Refs (factory (String,Bundle) e construtor do wrapper) são descobertas no método.
        var credentialResponseFallback = false
        classDefForEach { classDef ->
            classDef.methods.forEach methodLoop@{ method ->
                if (method.parameterTypes.map { it.toString() } != listOf("Landroid/content/Intent;")) {
                    return@methodLoop
                }
                val implementation = method.implementation ?: return@methodLoop
                if (implementation.registerCount < 4) return@methodLoop
                val instructions = implementation.instructions.toList()
                val hasResponseKey = instructions.any { instruction ->
                    instruction.getReference<StringReference>()?.string == GET_CREDENTIAL_RESPONSE_KEY
                }
                if (!hasResponseKey) return@methodLoop

                val factory = instructions.firstNotNullOfOrNull { instruction ->
                    if (instruction.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOfOrNull null
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@firstNotNullOfOrNull null
                    if (ref.parameterTypes.map { it.toString() } !=
                        listOf("Ljava/lang/String;", "Landroid/os/Bundle;") ||
                        ref.returnType == "V" || ref.returnType == method.returnType
                    ) {
                        return@firstNotNullOfOrNull null
                    }
                    ref
                } ?: return@methodLoop

                val hasWrapperNewInstance = instructions.any { instruction ->
                    instruction.opcode == Opcode.NEW_INSTANCE &&
                        ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                        method.returnType
                }
                val hasWrapperCtor = instructions.any { instruction ->
                    if (instruction.opcode != Opcode.INVOKE_DIRECT) return@any false
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@any false
                    ref.name == "<init>" && ref.definingClass == method.returnType &&
                        ref.parameterTypes.map { it.toString() } == listOf(factory.returnType.toString())
                }
                if (!hasWrapperNewInstance || !hasWrapperCtor) return@methodLoop

                mutableClassDefBy(classDef).findMutableMethodOf(method).addInstructions(
                    0,
                    """
                        const-string v0, "$GET_CREDENTIAL_RESPONSE_KEY"
                        invoke-virtual {p0, v0}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;
                        move-result-object v0
                        if-eqz v0, :orig
                        const-string v1, "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_TYPE"
                        invoke-virtual {v0, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v1
                        if-eqz v1, :orig
                        const-string v2, "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_DATA"
                        invoke-virtual {v0, v2}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;
                        move-result-object v2
                        if-eqz v2, :orig
                        invoke-static {v1, v2}, ${factory.definingClass}->${factory.name}(Ljava/lang/String;Landroid/os/Bundle;)${factory.returnType}
                        move-result-object v1
                        new-instance v2, ${method.returnType}
                        invoke-direct {v2, v1}, ${method.returnType}-><init>(${factory.returnType})V
                        return-object v2
                        :orig
                    """,
                )
                credentialResponseFallback = true
            }
        }
        if (!credentialResponseFallback) {
            println("GmsCore support: credential response parser not found — Android 14+ Google sign-in may fail after account choice.")
        }
    }
}

private const val GET_CREDENTIAL_RESPONSE_KEY = "android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"

private const val SERVICE_CHECK_CONTEXT_CREDENTIAL_MANAGER = "Landroid/credentials/CredentialManager;"
