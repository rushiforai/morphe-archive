package app.morphe.patches.igamesps2

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element

// Versão exigida pelos patches. Aparece para o usuário no Morphe, evitando
// que ele aplique em outra versão e ocorram erros de incompatibilidade.
private val IGAMES_PS2_COMPATIBILITY = Compatibility(
    name = "IGAMES+PS2",
    packageName = "app.igames.ps2",
    apkFileType = ApkFileType.XAPK,
    targets = listOf(AppTarget(version = "2.2.0")),
)

// ============================================================================
// PATCH 1: Change games folder
// ============================================================================

// O IGAMES+PS2 guarda os jogos em `getFilesDir().getAbsolutePath() + AppSettings.GAMES_DIR`.
// GAMES_DIR é um `const val` do Kotlin, então o compilador copia o valor para dentro de
// cada uso: download, instalação, execução, exclusão e varredura carregam o texto "/games/"
// em vez de ler o campo (13 pontos de uso na 2.2.0). Alterar o campo na inicialização da
// classe não mudaria nada, por isso o próprio texto é reescrito. Os cinco ".." sobem de
// /data/user/0/app.igames.ps2/files até "/", levando os downloads para
// /storage/emulated/0/Download/IGAMESPS2/ISO/.
private const val ORIGINAL_GAMES_DIR = "/games/"
private const val NEW_GAMES_DIR = "/../../../../../storage/emulated/0/Download/IGAMESPS2/ISO/"

// A nova pasta fica fora da área protegida do app, e o app usa Android 16 (SDK 36),
// onde só a permissão "Acesso a todos os arquivos" permite gravar em
// /storage/emulated/0/Download. Dependência oculta: é aplicada junto com o patch abaixo.
internal val externalStorageAccessPatch = resourcePatch(
    description = "Allows the app to write to the Download folder.",
) {
    compatibleWith(IGAMES_PS2_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val permission = "android.permission.MANAGE_EXTERNAL_STORAGE"
            val permissions = doc.getElementsByTagName("uses-permission")
            for (i in 0 until permissions.length) {
                val element = permissions.item(i) as? Element ?: continue
                if (element.getAttribute("android:name") == permission) return@use
            }

            val manifest = doc.getElementsByTagName("manifest").item(0) as Element
            val element = doc.createElement("uses-permission")
            element.setAttribute("android:name", permission)
            manifest.insertBefore(element, doc.getElementsByTagName("application").item(0))
        }
    }
}

@Suppress("unused")
val igamesPs2ChangeIsoFolderPatch = bytecodePatch(
    name = "Change games folder",
    description = "Saves downloaded games to Download/IGAMESPS2/ISO so the ISO files can be copied out and played in an emulator or with Open PS2 Loader (OPL) on a real PS2. It also keeps a finished install from going back to \"Waiting\".",
    default = true,
) {
    compatibleWith(IGAMES_PS2_COMPATIBILITY)
    // Sem dependsOn: patches independentes, aplicados separadamente pelo usuário.

    execute {
        // 0) PairIP license check → no-op para não fechar o app após re-sign.
        val licenseClient = mutableClassDefBy(classDefBy(LICENSE_CLIENT_CLASS))
        val checkLicenseMethod = licenseClient.methods.firstOrNull {
            it.name == CHECK_LICENSE_METHOD && it.returnType == "V" && it.parameters.size == 1
        } ?: throw IllegalStateException(
            "Method $CHECK_LICENSE_METHOD(Landroid/content/Context;)V not found in LicenseClient (different app version?)"
        )
        checkLicenseMethod.addInstructions(
            0,
            """
                return-void
            """,
        )
        val licenseActivity = mutableClassDefBy(classDefBy(LICENSE_ACTIVITY_CLASS))
        licenseActivity.methods.firstOrNull {
            it.name == EXIT_APP_METHOD && it.returnType == "V" && it.parameters.isEmpty()
        }?.addInstructions(
            0,
            """
                return-void
            """,
        )

        var replaced = 0

        classDefByStrings(ORIGINAL_GAMES_DIR, StringComparisonType.EQUALS).forEach { classDef ->
            val mutableClass by lazy { mutableClassDefBy(classDef) }

            classDef.methods.forEach { method ->
                val mutableMethod by lazy { mutableClass.findMutableMethodOf(method) }

                method.implementation?.instructions?.forEachIndexed { index, instruction ->
                    val value = instruction.getReference<StringReference>()?.string ?: return@forEachIndexed
                    if (value != ORIGINAL_GAMES_DIR) return@forEachIndexed

                    mutableMethod.replaceInstruction(
                        index,
                        BuilderInstruction21c(
                            instruction.opcode,
                            (instruction as OneRegisterInstruction).registerA,
                            ImmutableStringReference(NEW_GAMES_DIR),
                        ),
                    )
                    replaced++
                }
            }
        }

        check(replaced > 0) { "No \"$ORIGINAL_GAMES_DIR\" path found (different app version?)" }
    }
}

// ============================================================================
// PATCH 2: Unlock Premium
// ============================================================================

// Na 2.2.0 o PremiumManager usa um MutableStateFlow (_isPremium) e o método
// isPremiumNow() devolve _isPremium.getValue(). O AppSecurityManager.quickSignatureCheck()
// compara o SHA-256 do APK com a assinatura original do Play Store; no APK modificado
// a verificação falha, forçando premium=false e ads=true (logs: "Security check failed").
// O patch faz nove coisas:
// 1. isPremiumNow() → retorna true direto (ignora o StateFlow).
// 2. AppSecurityManager.quickSignatureCheck() → retorna true direto (ignora verificação de assinatura).
// 3. PremiumManager.setPremium(Context, boolean) → força premium=true. É esse método que
//    atualiza o StateFlow `isPremium` (usado pela coroa/ícone Premium na toolbar), a flag
//    CAN_SHOW_ADS (que libera/remove os anúncios) e o cache local.
// 4. User.getPremium() → true, para os pontos que leem a flag do modelo (CheckAdsRemoveV2 etc.).
// 5. User.isPremiumActive() → true. Esse método é premium && planId == "sub_premium"; com o
//    campo premium=false e planId vazio ele retorna false, e é ele que
//    NewDownloadSystem.canDownloadGameNow() usa para decidir o cooldown de download
//    (1 jogo por X minutos). Sem isso o app abre o diálogo "watch a awarded ad to save now"
//    a partir do segundo download.
// 6. NewDownloadSystem.canDownloadGameNow() → Pair(true, 0L), o mesmo resultado do ramo
//    premium, fechando o cooldown de download em qualquer estado de usuário/config.
// 7. ToolbarPremiumButtonKt: a coroa do cabeçalho abre a loja de assinatura
//    (SubscriptionActivity) em qualquer estado. Com premium ativo o clique passa a mostrar
//    um aviso curto, em vez de pedir para comprar de novo.
// 8. SubscriptionViewModel.getPurchased() → true. É esse flag que decide a tela de
//    assinatura: false mostra a lista de planos + "SUBSCRIBE"; true mostra o estado de
//    assinatura ativa.
// 9. SubscriptionViewModel.getCurrentPurchase() → quando não existe compra real (Play
//    Billing vazio), devolve uma compra local fictícia do plano "sub_premium". A tela usa
//    esse objeto só para exibir o plano ativo ("SUBSCRIPTION ACTIVATED", benefícios do
//    PREMIUM e a lista de troca de plano); nada é enviado a servidor nem ao Play.
private const val PREMIUM_MANAGER_CLASS = "Lapp/igames/ps2/igames/PremiumManager;"
private const val IS_PREMIUM_METHOD = "isPremiumNow"
private const val SET_PREMIUM_METHOD = "setPremium"
private const val SECURITY_MANAGER_CLASS = "Lapp/igames/ps2/security/AppSecurityManager;"
private const val QUICK_SIG_CHECK_METHOD = "quickSignatureCheck"
private const val USER_CLASS = "Lapp/igames/ps2/igames/models/User;"
private const val USER_GET_PREMIUM_METHOD = "getPremium"
private const val USER_IS_PREMIUM_ACTIVE_METHOD = "isPremiumActive"
private const val DOWNLOAD_SYSTEM_COMPANION_CLASS = "Lapp/igames/ps2/igames/NewDownloadSystem\$Companion;"
private const val CAN_DOWNLOAD_METHOD = "canDownloadGameNow"
private const val TOOLBAR_PREMIUM_KT_CLASS = "Lapp/igames/ps2/igames/views/ToolbarPremiumButtonKt;"
private const val TOOLBAR_PREMIUM_CLICK_METHOD = "ToolbarPremiumButton\$lambda\$5\$lambda\$4"
private const val SUBSCRIPTION_VIEW_MODEL_CLASS = "Lapp/igames/ps2/igames/removeAdsV2/SubscriptionViewModel;"
private const val PURCHASED_GETTER = "getPurchased"
private const val CURRENT_PURCHASE_GETTER = "getCurrentPurchase"
private const val CURRENT_PURCHASE_FIELD = "currentPurchase\$delegate"
private const val LOCAL_PURCHASE_METHOD = "localPremiumPurchase"

@Suppress("unused")
val igamesPs2UnlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Enables Premium, removes ads and shows the subscription screen as purchased.",
    default = true,
) {
    compatibleWith(IGAMES_PS2_COMPATIBILITY)
    // Sem dependsOn: patches independentes, aplicados separadamente pelo usuário.

    execute {
        // 0) PairIP license check → no-op para não fechar o app após re-sign.
        val licenseClient = mutableClassDefBy(classDefBy(LICENSE_CLIENT_CLASS))
        val checkLicenseMethod = licenseClient.methods.firstOrNull {
            it.name == CHECK_LICENSE_METHOD && it.returnType == "V" && it.parameters.size == 1
        } ?: throw IllegalStateException(
            "Method $CHECK_LICENSE_METHOD(Landroid/content/Context;)V not found in LicenseClient (different app version?)"
        )
        checkLicenseMethod.addInstructions(
            0,
            """
                return-void
            """,
        )
        val licenseActivity = mutableClassDefBy(classDefBy(LICENSE_ACTIVITY_CLASS))
        licenseActivity.methods.firstOrNull {
            it.name == EXIT_APP_METHOD && it.returnType == "V" && it.parameters.isEmpty()
        }?.addInstructions(
            0,
            """
                return-void
            """,
        )

        // 1) PremiumManager.isPremiumNow() → true
        val premiumManager = mutableClassDefBy(classDefBy(PREMIUM_MANAGER_CLASS))
        val isPremiumMethod = premiumManager.methods.firstOrNull {
            it.name == IS_PREMIUM_METHOD && it.returnType == "Z" && it.parameters.isEmpty()
        } ?: throw IllegalStateException(
            "Method $IS_PREMIUM_METHOD()Z not found in PremiumManager (different app version?)"
        )
        isPremiumMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // 2) AppSecurityManager.quickSignatureCheck(Context) → true
        val securityManager = mutableClassDefBy(classDefBy(SECURITY_MANAGER_CLASS))
        val sigCheckMethod = securityManager.methods.firstOrNull {
            it.name == QUICK_SIG_CHECK_METHOD && it.returnType == "Z" && it.parameters.size == 1
        } ?: throw IllegalStateException(
            "Method $QUICK_SIG_CHECK_METHOD(Landroid/content/Context;)Z not found in AppSecurityManager (different app version?)"
        )
        sigCheckMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // 3) PremiumManager.setPremium(Context, boolean) → trata sempre como premium=true.
        //    p0 = this, p1 = Context, p2 = premium.
        val setPremiumMethod = premiumManager.methods.firstOrNull {
            it.name == SET_PREMIUM_METHOD && it.returnType == "V" && it.parameters.size == 2
        } ?: throw IllegalStateException(
            "Method $SET_PREMIUM_METHOD(Landroid/content/Context;Z)V not found in PremiumManager (different app version?)"
        )
        setPremiumMethod.addInstructions(
            0,
            """
                const/4 p2, 0x1
            """,
        )

        // 4) User.getPremium() → true.
        val userClass = mutableClassDefBy(classDefBy(USER_CLASS))
        val userGetPremiumMethod = userClass.methods.firstOrNull {
            it.name == USER_GET_PREMIUM_METHOD && it.returnType == "Z" && it.parameters.isEmpty()
        } ?: throw IllegalStateException(
            "Method $USER_GET_PREMIUM_METHOD()Z not found in User (different app version?)"
        )
        userGetPremiumMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // 5) User.isPremiumActive() → true (premium && planId == "sub_premium").
        val userIsPremiumActiveMethod = userClass.methods.firstOrNull {
            it.name == USER_IS_PREMIUM_ACTIVE_METHOD && it.returnType == "Z" && it.parameters.isEmpty()
        } ?: throw IllegalStateException(
            "Method $USER_IS_PREMIUM_ACTIVE_METHOD()Z not found in User (different app version?)"
        )
        userIsPremiumActiveMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // 6) NewDownloadSystem.canDownloadGameNow(Context) → Pair(true, 0L).
        //    É o gate que o GameActivity usa antes de baixar; devolver o mesmo resultado do
        //    ramo premium elimina o cooldown de download (1 jogo a cada X minutos).
        val downloadSystem = mutableClassDefBy(classDefBy(DOWNLOAD_SYSTEM_COMPANION_CLASS))
        val canDownloadMethod = downloadSystem.methods.firstOrNull {
            it.name == CAN_DOWNLOAD_METHOD && it.returnType == "Lkotlin/Pair;" && it.parameters.size == 1
        } ?: throw IllegalStateException(
            "Method $CAN_DOWNLOAD_METHOD(Landroid/content/Context;)Lkotlin/Pair; not found in NewDownloadSystem (different app version?)"
        )
        canDownloadMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                const-wide/16 v1, 0x0
                invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v1
                new-instance v2, Lkotlin/Pair;
                invoke-direct {v2, v0, v1}, Lkotlin/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
                return-object v2
            """,
        )

        // 7) Coroa do cabeçalho: com premium ativo, o clique avisa em vez de abrir a loja.
        //    O método original só faz startActivity(SubscriptionActivity).
        val toolbarPremiumKt = mutableClassDefBy(classDefBy(TOOLBAR_PREMIUM_KT_CLASS))
        val crownClickMethod = toolbarPremiumKt.methods.firstOrNull {
            it.name == TOOLBAR_PREMIUM_CLICK_METHOD && it.returnType == "Lkotlin/Unit;" && it.parameters.size == 1
        } ?: throw IllegalStateException(
            "Method $TOOLBAR_PREMIUM_CLICK_METHOD(Landroid/content/Context;)Lkotlin/Unit; not found in ToolbarPremiumButtonKt (different app version?)"
        )
        crownClickMethod.addInstructionsWithLabels(
            0,
            """
                sget-object v0, $PREMIUM_MANAGER_CLASS->INSTANCE:$PREMIUM_MANAGER_CLASS
                invoke-virtual {v0}, $PREMIUM_MANAGER_CLASS->isPremiumNow()Z
                move-result v0
                if-eqz v0, :igamesps2_crown_store
                const-string v0, "You are Premium"
                const/4 v1, 0x0
                invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
                move-result-object v0
                invoke-virtual {v0}, Landroid/widget/Toast;->show()V
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
                :igamesps2_crown_store
                nop
            """,
        )

        // 8) Tela de assinatura: abre no estado "já assinante".
        val subscriptionViewModel = mutableClassDefBy(classDefBy(SUBSCRIPTION_VIEW_MODEL_CLASS))
        val purchasedGetter = subscriptionViewModel.methods.firstOrNull {
            it.name == PURCHASED_GETTER && it.returnType == "Z" && it.parameters.isEmpty()
        } ?: throw IllegalStateException(
            "Method $PURCHASED_GETTER()Z not found in SubscriptionViewModel (different app version?)"
        )
        purchasedGetter.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // 9a) Compra fictícia local do plano PREMIUM (usada só pela UI da tela de assinatura).
        val localPurchaseMethod = MutableMethod(
            ImmutableMethod(
                SUBSCRIPTION_VIEW_MODEL_CLASS,
                LOCAL_PURCHASE_METHOD,
                emptyList(),
                "Lcom/android/billingclient/api/Purchase;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ),
        ).apply {
            addInstructions(
                0,
                """
                    new-instance v0, Lcom/android/billingclient/api/Purchase;
                    const-string v1, "{\"productId\":\"sub_premium\",\"purchaseToken\":\"local-premium\",\"purchaseState\":0,\"acknowledged\":true}"
                    const-string v2, "local"
                    invoke-direct {v0, v1, v2}, Lcom/android/billingclient/api/Purchase;-><init>(Ljava/lang/String;Ljava/lang/String;)V
                    return-object v0
                """,
            )
        }
        subscriptionViewModel.methods.add(localPurchaseMethod)

        // 9b) getCurrentPurchase(): sem compra real, devolve a compra local.
        val currentPurchaseGetter = subscriptionViewModel.methods.firstOrNull {
            it.name == CURRENT_PURCHASE_GETTER && it.returnType == "Lcom/android/billingclient/api/Purchase;" && it.parameters.isEmpty()
        } ?: throw IllegalStateException(
            "Method $CURRENT_PURCHASE_GETTER()Lcom/android/billingclient/api/Purchase; not found in SubscriptionViewModel (different app version?)"
        )
        currentPurchaseGetter.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, $SUBSCRIPTION_VIEW_MODEL_CLASS->$CURRENT_PURCHASE_FIELD:Landroidx/compose/runtime/MutableState;
                invoke-interface {v0}, Landroidx/compose/runtime/MutableState;->getValue()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Lcom/android/billingclient/api/Purchase;
                if-eqz v0, :igamesps2_purchase_local
                return-object v0
                :igamesps2_purchase_local
                invoke-static {}, $SUBSCRIPTION_VIEW_MODEL_CLASS->$LOCAL_PURCHASE_METHOD()Lcom/android/billingclient/api/Purchase;
                move-result-object v0
                return-object v0
            """,
        )
    }
}

// ============================================================================
// PATCH 3: Disable PairIP license check
// ============================================================================
//
// O PairIP (proteção do Google Play) injeta `com.pairip.application.Application`,
// que chama LicenseClient.checkLicense() no attachBaseContext, e o
// `LicenseContentProvider.onCreate()` chama o mesmo método. Como o APK foi
// reassinado, a verificação falha, abre LicenseActivity e o app é encerrado com
// System.exit(0).
//
// Padrão usado no repositório de referência Doom-morphe-patches (shared/PairIp.kt):
// neutralizar o ponto de entrada (checkLicense) em vez de remendar o efeito.
// Fazemos checkLicense() virar no-op e, como rede de segurança, exitApp() também,
// caso a LicenseActivity seja aberta por outro caminho.
private const val LICENSE_CLIENT_CLASS = "Lcom/pairip/licensecheck/LicenseClient;"
private const val CHECK_LICENSE_METHOD = "checkLicense"
private const val LICENSE_ACTIVITY_CLASS = "Lcom/pairip/licensecheck/LicenseActivity;"
private const val EXIT_APP_METHOD = "exitApp"

@Suppress("unused")
val igamesPs2DisablePairipExitPatch = bytecodePatch(
    description = "Stops the Play Store license check from closing the app after re-signing.",
    default = true,
) {
    compatibleWith(IGAMES_PS2_COMPATIBILITY)

    execute {
        // 1) LicenseClient.checkLicense(Context) → não faz nada.
        val licenseClient = mutableClassDefBy(classDefBy(LICENSE_CLIENT_CLASS))
        val checkLicenseMethod = licenseClient.methods.firstOrNull {
            it.name == CHECK_LICENSE_METHOD && it.returnType == "V" && it.parameters.size == 1
        } ?: throw IllegalStateException(
            "Method $CHECK_LICENSE_METHOD(Landroid/content/Context;)V not found in LicenseClient (different app version?)"
        )
        checkLicenseMethod.addInstructions(
            0,
            """
                return-void
            """,
        )

        // 2) LicenseActivity.exitApp() → não mata o processo (rede de segurança).
        val licenseActivity = mutableClassDefBy(classDefBy(LICENSE_ACTIVITY_CLASS))
        licenseActivity.methods.firstOrNull {
            it.name == EXIT_APP_METHOD && it.returnType == "V" && it.parameters.isEmpty()
        }?.addInstructions(
            0,
            """
                return-void
            """,
        )
    }
}

// ============================================================================
// PATCH 4: Fix install stuck on "Waiting"
// ============================================================================
//
// Causa raiz (confirmada no Poco X6, Android 16, com a pasta redirecionada para
// /storage/emulated/0): a extração termina, o callback de sucesso
// (prepareExtract$lambda$5) renomeia o arquivo extraído para
// "<id>_<lang>.<ext>", grava status 2 (INSTALLED) e APAGA o .rar dentro do
// callback; só então o Unzip2 fecha o RandomAccessFile desse .rar. Em
// armazenamento compartilhado (FUSE) fechar um arquivo já apagado devolve
// "close failed: EIO (I/O error)", que o Unzip2 converte em
// ExtractionException("Error closing archive file") e entrega ao onError.
// prepareExtract$lambda$6 então grava status 8 (FILE_CORRUPTED) por cima do
// status 2, e o card fica em "Waiting" mesmo com o ISO completo na pasta.
// Na pasta privada do app (ext4) o close não falha, por isso o app funciona
// sem o patch que muda a pasta.
//
// Duas correções pontuais:
// 1. prepareExtract(): instalação já concluída (status 2 e arquivo final
//    existente) não é reiniciada — evita que um segundo GameInstallerV5
//    rebaixe o status para 6 e nunca extraia (o .rar já foi apagado).
// 2. prepareExtract$lambda$6(): se o jogo já está com status 2, o erro de
//    close é ignorado (a instalação já terminou com sucesso).
private const val GAME_INSTALLER_CLASS = "Lapp/igames/ps2/igames/GameInstallerV5;"
private const val GAME_MANAGER_CLASS = "Lapp/igames/ps2/igames/models/GameManager;"
private const val GAME_INSTALL_MANAGER_COMPANION_CLASS = "Lapp/igames/ps2/igames/GameInstallManager\$Companion;"
private const val PREPARE_EXTRACT_METHOD = "prepareExtract"
private const val PREPARE_EXTRACT_ERROR_METHOD = "prepareExtract\$lambda\$6"

@Suppress("unused")
val igamesPs2FixStuckInstallPatch = bytecodePatch(
    description = "Keeps a finished install from going back to \"Waiting\".",
    default = true,
) {
    compatibleWith(IGAMES_PS2_COMPATIBILITY)

    execute {
        val installer = mutableClassDefBy(classDefBy(GAME_INSTALLER_CLASS))

        // 1) prepareExtract(): instalação já concluída não é reiniciada.
        val prepareExtractMethod = installer.methods.firstOrNull {
            it.name == PREPARE_EXTRACT_METHOD && it.returnType == "V" && it.parameters.isEmpty()
        } ?: throw IllegalStateException(
            "Method $PREPARE_EXTRACT_METHOD()V not found in GameInstallerV5 (different app version?)"
        )
        // A inserção acontece depois de "move-object/from16 v0, p0", para usar v0 em vez de
        // p0 (p0 é um registrador alto nesta versão e não cabe em todas as instruções).
        prepareExtractMethod.addInstructionsWithLabels(
            1,
            """
                sget-object v1, Lapp/igames/ps2/igames/GameInstallManager;->Companion:$GAME_INSTALL_MANAGER_COMPANION_CLASS
                iget-object v2, v0, $GAME_INSTALLER_CLASS->game:$GAME_MANAGER_CLASS
                invoke-virtual {v2}, $GAME_MANAGER_CLASS->getId()I
                move-result v2
                invoke-virtual {v1, v2}, $GAME_INSTALL_MANAGER_COMPANION_CLASS->getGameById(I)$GAME_MANAGER_CLASS
                move-result-object v1
                if-eqz v1, :igamesps2_inst_run
                invoke-virtual {v1}, $GAME_MANAGER_CLASS->getStatus()I
                move-result v2
                const/4 v3, 0x2
                if-ne v2, v3, :igamesps2_inst_run
                invoke-virtual {v1}, $GAME_MANAGER_CLASS->getGameFileName()Ljava/lang/String;
                move-result-object v3
                if-eqz v3, :igamesps2_inst_run
                invoke-virtual {v3}, Ljava/lang/String;->length()I
                move-result v4
                if-eqz v4, :igamesps2_inst_run
                iget-object v4, v0, $GAME_INSTALLER_CLASS->location:Ljava/lang/String;
                invoke-virtual {v4, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v4
                new-instance v5, Ljava/io/File;
                invoke-direct {v5, v4}, Ljava/io/File;-><init>(Ljava/lang/String;)V
                invoke-virtual {v5}, Ljava/io/File;->exists()Z
                move-result v5
                if-eqz v5, :igamesps2_inst_run
                return-void
                :igamesps2_inst_run
                nop
            """,
        )

        // 2) prepareExtract$lambda$6(): erro de close depois de instalação concluída é ignorado.
        val errorMethod = installer.methods.firstOrNull {
            it.name == PREPARE_EXTRACT_ERROR_METHOD && it.returnType == "Lkotlin/Unit;" && it.parameters.size == 3
        } ?: throw IllegalStateException(
            "Method $PREPARE_EXTRACT_ERROR_METHOD(...)Lkotlin/Unit; not found in GameInstallerV5 (different app version?)"
        )
        errorMethod.addInstructionsWithLabels(
            4,
            """
                invoke-virtual {p1}, $GAME_MANAGER_CLASS->getStatus()I
                move-result v0
                const/4 v1, 0x2
                if-ne v0, v1, :igamesps2_err_continue
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
                :igamesps2_err_continue
                nop
            """,
        )
    }
}