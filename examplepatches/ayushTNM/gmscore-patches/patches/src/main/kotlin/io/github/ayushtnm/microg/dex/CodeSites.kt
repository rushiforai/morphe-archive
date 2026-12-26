package io.github.ayushtnm.microg.dex

import io.github.ayushtnm.microg.core.PerVersion
import io.github.ayushtnm.microg.core.added19
import io.github.ayushtnm.microg.core.frozenCounts
import io.github.ayushtnm.microg.core.frozenList
import io.github.ayushtnm.microg.core.frozenMap
import io.github.ayushtnm.microg.core.frozenRows
import io.github.ayushtnm.microg.core.frozenSet
import io.github.ayushtnm.microg.core.removed19
import io.github.ayushtnm.microg.core.since19

/**
 * One row of the frozen code ledger: a physical site (`const-string`, `static-value`, `annotation`),
 * a derived `constructed` observation or the single `split` row. [member] is a method name and prototype,
 * a field `name:type` or `<class>`; [locator] and [ordinal] are as in Ledger v1.
 */
internal data class Site(
    val dex: String,
    val type: String,
    val member: String,
    val kind: String,
    val ordinal: Int,
    val locator: String,
    val before: String,
    val after: String,
    val rename: Boolean,
)

/** The key of a logical count: source DEX, kind and value. */
internal fun countKey(
    dex: String,
    kind: String,
    value: String,
): String = "$dex\t$kind\t$value"

/**
 * The immutable expectations of the DEX stage for the verified releases in [io.github.ayushtnm.microg.core.Version]:
 * the frozen code ledger, the count domain and baseline, the logical source
 * DEX of every class that holds a domain value, the route, login-off, W and GCM descriptors, units and full
 * input fingerprints. Fingerprints are SHA-256 of the canonical tokens of [methodTokens], decoded from the
 * verified input. Nothing here is learned from patched output.
 */
internal object CodeSites {
    const val BROKER = "Lorg/microg/gms/AbstractGmsServiceBroker;"
    const val GET_SERVICE = "getService(Lcom/google/android/gms/common/internal/IGmsCallbacks;Lcom/google/android/gms/common/internal/GetServiceRequest;)V"
    const val GET_SERVICE_HASH = "2c8db354210d9c3f48d4b1d8684b80d91f21dfb47ed41a2a948d3e70f3a6c7cb"

    const val ABOUT = "Lorg/microg/tools/ui/AbstractAboutFragment;"
    const val SELF_VERSION = "getSelfVersion(Landroid/content/Context;)Ljava/lang/String;"
    const val SELF_VERSION_HASH = "5461c2b4a672a6f25eda92e5c42101c0612a9e43c49e8a3537a7a1fab3923b5d"

    // Phase 2A: only the discarded-result group write in the typed callback, not the shared API stub.
    const val LOGIN_CALLBACK = "Lorg/microg/gms/auth/login/LoginActivity\$3;"
    const val LOGIN_RESPONSE = "onResponse(Lorg/microg/gms/auth/AuthResponse;)V"
    val LOGIN_RESPONSE_HASH get() = since19("260934b73ded320fbfca4a74f18a012cb8199aa16c077ac4c076ac13edef2475", "c53617a7a09ae4099be6e707d53d4396ceba3956fb42afa8b12d4fbed9c86442")
    const val GROUP_CALL = 28
    val GROUP_UNIT =
        frozenList(
            "const-string v1 \"android:accounts:key_legacy_not_visible\"",
            "const/4 v2 #2",
            "invoke-static {v4,v0,v1,v2} Lorg/chromium/net/ProxyChangeListener\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/accounts/AccountManager;Landroid/accounts/Account;Ljava/lang/String;I)Z",
        )

    // Phase 2A: full input methods, including each VISIBLE producer, ignored result and continuation.
    const val SET_TOKEN = "setAuthToken(Ljava/lang/String;Ljava/lang/String;)V"
    const val SET_PERMITTED = "setPermitted(Z)V"
    const val AUTH_SERVICE = "Lorg/microg/gms/auth/AuthManagerServiceImpl;"
    const val REQUEST_ACCESS = "requestGoogleAccountsAccess(Ljava/lang/String;)Landroid/os/Bundle;"
    const val GET_ACCOUNTS = "getAccounts(Landroid/os/Bundle;)Landroid/os/Bundle;"
    const val REQUEST_AUTH = "requestAuth(Z)Lorg/microg/gms/auth/AuthResponse;"
    const val REQUEST_AUTH_APP = 59

    // Added to AuthManager: the same-key client check, the account switch and its three uses.
    const val TRUSTED_CLIENT = "trustedClient(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;"
    const val ACCOUNT_CLIENT = "accountClient(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;"
    const val CLIENT_REQUEST =
        "clientRequest(Lorg/microg/gms/auth/AuthRequest;Lorg/microg/gms/auth/AuthManager;Ljava/lang/String;Ljava/lang/String;)Lorg/microg/gms/auth/AuthRequest;"
    const val ASSERT_ACCESS = "assertAccountAccess(Landroid/content/Context;Lorg/microg/gms/common/GooglePackagePermission;)V"
    const val ACCESS_RESULT = "accessResult(Landroid/content/Context;)Landroid/os/Bundle;"
    val CLIENT_TRUST: List<String> = frozenList(TRUSTED_CLIENT, ACCOUNT_CLIENT, CLIENT_REQUEST, ASSERT_ACCESS, ACCESS_RESULT)
    const val ACCOUNT_PROVIDER = "Lorg/microg/gms/auth/AccountContentProvider;"
    const val PROVIDER_CALL = "call(Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;"

    // Push: full input methods, by type.
    const val PUSH_REQUEST = "Lorg/microg/gms/gcm/RegisterRequest;"
    const val PUSH_PREPARE = "prepare()V"
    const val PUSH_MANAGER = "Lorg/microg/gms/gcm/PushRegisterManager;"
    const val PUSH_COMPLETE =
        "completeRegisterRequest(Landroid/content/Context;Lorg/microg/gms/gcm/GcmDatabase;Ljava/lang/String;" +
            "Lorg/microg/gms/gcm/RegisterRequest;Lorg/microg/gms/gcm/PushRegisterManager\$BundleCallback;)V"
    const val PUSH_RESPONSE =
        "handleResponse(Lorg/microg/gms/gcm/GcmDatabase;Lorg/microg/gms/gcm/RegisterRequest;Lorg/microg/gms/gcm/RegisterResponse;" +
            "Ljava/lang/Exception;Ljava/lang/String;)Landroid/os/Bundle;"
    const val PUSH_UNREGISTER =
        "unregister(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lorg/microg/gms/gcm/RegisterResponse;"
    const val MCS = "Lorg/microg/gms/gcm/McsService;"
    const val PUSH_DELIVER = "handleAppMessage(Lorg/microg/gms/gcm/mcs/DataMessageStanza;)V"
    const val PUSH_SERVICE = "Lorg/microg/gms/gcm/PushRegisterService;"
    const val PUSH_BIND = "onBind(Landroid/content/Intent;)Landroid/os/IBinder;"
    val PUSH: List<Triple<String, String, String>> by
        PerVersion {
            frozenRows(
                Triple(PUSH_REQUEST, PUSH_PREPARE, "94fafe549082456126a41f7981343d08d1c1821cc0f0f75b9714f87e139009a1"),
                Triple(PUSH_MANAGER, PUSH_COMPLETE, "6d627362627959663f8e002cc51044762e3b70f14c443f31794ee8c0ca6d7629"),
                Triple(PUSH_MANAGER, PUSH_RESPONSE, "f1210fabcb01c8e898aeb8ecb30b84961bf675a5056fb6378cf222c939e56376"),
                Triple(PUSH_MANAGER, PUSH_UNREGISTER, "178b6aced3d3f32cd8ba0aa8a14081a06e660b970c8e88abdeba69513f2ea103"),
                Triple(MCS, PUSH_DELIVER, "0c078553f6be50c706ace98cf135d908f31a702dba68254df3db400e992ece91"),
                Triple(PUSH_SERVICE, PUSH_BIND, since19("4275a739c8273e298d2d5d114ef61aeecacb06f40d83846ca309e09bfccc61a9", "77e6751ee6e8b78bd144886166ba9738cea56a40bb205ff108b725f90f463d6c")),
            )
        }

    // Added for push.
    const val AS_ORIGINAL_APP = "asOriginalApp(Landroid/content/Context;Lorg/microg/gms/gcm/RegisterRequest;)V"
    const val ORIGINAL_APP = "originalApp(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"
    const val INSTALLED_APP = "installedApp(Lorg/microg/gms/gcm/McsService;Ljava/lang/String;)Ljava/lang/String;"
    const val RECEIVE_ACTION = "receiveAction(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;"
    val PUSH_ADDED: List<Pair<String, String>> =
        listOf(PUSH_REQUEST to AS_ORIGINAL_APP, PUSH_REQUEST to ORIGINAL_APP, MCS to INSTALLED_APP, MCS to RECEIVE_ACTION)

    /** The six original DEX files, in order. */
    val DEXES: List<String> = frozenList("classes.dex", "classes2.dex", "classes3.dex", "classes4.dex", "classes5.dex", "classes6.dex")

    /** The physical count kinds the stage counts on its input. `constructed` and `reflection` are derived observations. */
    val PHYSICAL_KINDS: List<String> = frozenList("const-string", "const-string/jumbo", "static-value", "annotation", "call-site")

    // Route records (Decision 16).
    const val HISTORY = "Lcom/google/android/location/settings/LocationHistorySettingsActivity;"
    const val HISTORY_MEMBER = "onCreate(Landroid/os/Bundle;)V"
    const val CLIENT = "Lorg/microg/gms/accountsettings/ui/WebViewHelper\$openWebView\$2;"

    /** How many instructions 0.3.19 added to [CLIENT_MEMBER] before index 166, to keep verification links inside the page. */
    val CLIENT_ADDED get() = since19(0, 10)
    const val CLIENT_MEMBER = "shouldOverrideUrlLoading(Landroid/webkit/WebView;Ljava/lang/String;)Z"
    const val SHARING = "Lorg/microg/gms/ui/LocationSettingsActivity;"
    const val SHARING_MEMBER = "onCreate(Landroid/os/Bundle;)V"

    private const val HELPER = "Lorg/microg/gms/accountsettings/ui/WebViewHelper;"
    private const val MAIN = "Lorg/microg/gms/accountsettings/ui/MainActivity;"
    private const val INTENT = "Landroid/content/Intent;"

    /** History unit, original 26. */
    val HISTORY_UNIT: List<String> = listOf("invoke-virtual {v3,v1} $HISTORY->startActivity($INTENT)V")

    /** The parse that selects the Page region, original 21. */
    const val PAGE_PARSE = "invoke-static {v14,v9} $INTENT->parseUri(Ljava/lang/String;I)$INTENT"

    /** The Page unit window, original 41–44. */
    val PAGE_UNIT: List<String> =
        listOf(
            "iget-object v1,v12 $CLIENT->this\$0:$HELPER",
            "invoke-static {v1} $HELPER->access\$getActivity\$p($HELPER)$MAIN",
            "move-result-object v1",
            "invoke-virtual {v1,v0} $MAIN->startActivity($INTENT)V",
        )

    /** The View unit, original 189–193. */
    val VIEW_UNIT: List<String> =
        listOf(
            "invoke-virtual {v1,v4} $INTENT->setPackage(Ljava/lang/String;)$INTENT",
            "iget-object v0,v12 $CLIENT->this\$0:$HELPER",
            "invoke-static {v0} $HELPER->access\$getActivity\$p($HELPER)$MAIN",
            "move-result-object v0",
            "invoke-virtual {v0,v1} $MAIN->startActivity($INTENT)V",
        )

    /** The Filters unit, original 166–169. */
    val FILTERS_UNIT: List<String> =
        listOf(
            "new-instance v1 $INTENT",
            "invoke-direct {v1,v10,v2} $INTENT-><init>(Ljava/lang/String;Landroid/net/Uri;)V",
            "const-string v0 \"android.intent.category.BROWSABLE\"",
            "invoke-virtual {v1,v0} $INTENT->addCategory(Ljava/lang/String;)$INTENT",
        )

    /** Sharing unit, original 36. */
    val SHARING_UNIT: List<String> = listOf("invoke-virtual {v4,v5} $SHARING->startActivity($INTENT)V")

    // Login-off (Decision 17).
    const val AUTHENTICATOR = "Lorg/microg/gms/auth/loginservice/AccountAuthenticator;"
    const val LOGIN = "Lorg/microg/gms/auth/login/LoginActivity;"
    const val ASSISTANT = "Lorg/microg/gms/auth/login/AssistantActivity;"
    const val P1 = "addAccount(Landroid/accounts/AccountAuthenticatorResponse;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;"
    const val P2 = "createReAuthIntentResult(Landroid/accounts/AccountAuthenticatorResponse;Landroid/accounts/Account;Landroid/os/Bundle;)Landroid/os/Bundle;"
    const val A1 = "<init>()V"
    const val A2 = "onCreate(Landroid/os/Bundle;)V"

    /** The register of the activity itself in [A2]. */
    val LOGIN_SELF get() = since19(5, 2)
    const val A3 = "onActivityResult(IILandroid/content/Intent;)V"
    const val A4 = "onBackButtonClicked()V"
    const val A5 = "onBackPressed()V"
    const val A6 = "onKeyDown(ILandroid/view/KeyEvent;)Z"
    const val A7 = "onNextButtonClicked()V"
    const val A8 = "onNewIntent(Landroid/content/Intent;)V"

    // Added to the login activity.
    const val ADMIT = "admit(Lorg/microg/gms/auth/login/LoginActivity;)Z"
    const val LOGIN_TICKET = "loginTicket(Landroid/content/Context;I)Landroid/app/PendingIntent;"
    const val OFFER_LOGIN =
        "offerLogin(Landroid/content/Context;Landroid/os/Bundle;Landroid/accounts/AccountAuthenticatorResponse;Landroid/accounts/Account;Landroid/os/Bundle;)V"
    val LOGIN_ENTRY: List<String> = frozenList(ADMIT, LOGIN_TICKET, OFFER_LOGIN)

    /** Login-off members and their units, in precedence order: class, member, unit (P units are the original `const-class`). */
    val LOGIN_OFF: List<Triple<String, String, String>> by
        PerVersion {
            frozenRows(
                Triple(AUTHENTICATOR, P1, "const-class v0 $LOGIN"),
                Triple(AUTHENTICATOR, P2, "const-class v3 $LOGIN"),
                Triple(LOGIN, A1, "iput-object v0,v1 $LOGIN->fidoHandler:Lorg/microg/gms/auth/login/FidoHandler;"),
                Triple(LOGIN, A2, since19("iput-object v6,v5", "iput-object v3,v2") + " $LOGIN->accountType:Ljava/lang/String;"),
                Triple(LOGIN, A3, "invoke-virtual {v1} Landroid/webkit/WebView;->reload()V"),
                Triple(LOGIN, A4, "invoke-virtual {v2} $LOGIN->loginCanceled()V"),
                Triple(LOGIN, A5, "invoke-virtual {v0} $LOGIN->loginCanceled()V"),
                Triple(LOGIN, A6, "invoke-virtual {v2} Landroid/webkit/WebView;->goBack()V"),
                Triple(LOGIN, A7, "invoke-direct {v2} $LOGIN->init()V"),
            )
        }

    // Payment W.
    const val PAYMENT = "Lorg/microg/gms/wallet/activity/PaymentContext\$initialize\$3;"
    const val W = "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"
    const val W_UNIT = "invoke-static {v2,v0,v1} Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I"

    // GCM lookup stop.
    const val SERVICE = "Lorg/microg/gms/auth/gcm/GcmReceiverService;"
    const val LOOKUP = "Lorg/microg/gms/auth/gcm/GcmReceiverService\$receiver\$identifierResponse\$1;"
    const val GCM_A =
        "access\$requestNotificationInfo(Lorg/microg/gms/auth/gcm/GcmReceiverService;Landroid/accounts/AccountManager;" +
            "Landroid/accounts/Account;Lorg/microg/gms/gcm/NotificationData;)Lorg/microg/gms/gcm/FetchByIdentifierResponse;"
    const val GCM_R =
        "requestNotificationInfo(Landroid/accounts/AccountManager;Landroid/accounts/Account;Lorg/microg/gms/gcm/NotificationData;)" +
            "Lorg/microg/gms/gcm/FetchByIdentifierResponse;"
    const val GCM_C = "getGunsApiServiceClient(Landroid/accounts/Account;Landroid/accounts/AccountManager;)Lorg/microg/gms/gcm/GunsGmscoreApiServiceClient;"
    const val GCM_K1 = "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"
    const val GCM_S1 = "receiver(Landroid/content/Intent;)V"
    const val GCM_G_NAME = "lookupIdentifierOrStop"
    const val GCM_G =
        "$GCM_G_NAME(Lorg/microg/gms/auth/gcm/GcmReceiverService;Landroid/accounts/AccountManager;Landroid/accounts/Account;" +
            "Lorg/microg/gms/gcm/NotificationData;)Ljava/lang/Object;"

    /** GCM members and their units, in precedence order. */
    val GCM: List<Triple<String, String, String>> =
        frozenRows(
            Triple(SERVICE, GCM_A, "return-object v0"),
            Triple(SERVICE, GCM_R, "const v2 #252432000"),
            Triple(SERVICE, GCM_C, "const/4 v1 #1"),
            Triple(LOOKUP, GCM_K1, "const/4 v4 #3"),
            Triple(SERVICE, GCM_S1, "const/4 v9 #5"),
        )

    // The sole AuthManager tree-base load, checked first within the stage.
    const val AUTH_MANAGER = "Lorg/microg/gms/auth/AuthManager;"
    const val AUTH_MANAGER_MEMBER = "isPermitted()Z"
    const val TREE_BASE = "com.google.android.googleapps.permission.GOOGLE_AUTH."

    val AUTOMATIC_VISIBILITY =
        frozenRows(
            Triple(AUTH_MANAGER, SET_TOKEN, "1e90b72530df2dd6dd0b1ec4604784f4caca8f53818f1d3e1b70f5b095a500c7"),
            Triple(AUTH_MANAGER, SET_PERMITTED, "01868172c646668c1c26e41a257b82ecd6df9d7001684599f8d389774e3afbf5"),
            Triple(AUTH_SERVICE, REQUEST_ACCESS, "67d7149b793631e75debf44f9a373565a9c27809d22b66e7f18e5e9597717c72"),
            Triple(AUTH_SERVICE, GET_ACCOUNTS, "5453bbb766ab8be4289ead50ebb8676064a44bcf0a64baf01cbb7a3af40685c0"),
            Triple(AUTH_MANAGER, REQUEST_AUTH, "bbf4aeb940d6aa78d48daaf87b2800f67c86d304e5534e740abe038ad424d94d"),
            Triple(ACCOUNT_PROVIDER, PROVIDER_CALL, "fb3a139b5b937bfca1af31a72152da8f6ff6c05771a49bf9124a984efd5c3687"),
        )

    const val LOGIN_SUCCESS = "returnSuccessResponse(Landroid/accounts/Account;)V"
    val LOGIN_SUCCESS_HASH get() = since19("1cb95ce2f9066579e97320fb882eaed449b4af58f724d401bc6fe87663c36780", "61f12440f8c3b6867e408a3a2420e35d2e54d989e3511b98710696214cfb68ed")

    const val LOGIN_CLIENT = "Lorg/microg/gms/auth/login/LoginActivity\$1;"
    val LOGIN_CLIENT_HASH get() = since19("cb9b22fa31e2e786673d02b940fde4ba94b10ae5612accec66c31c820ce0c791", "68b6a4442816d0d302b6a76a8be8f395c13e4249a1cb9a0c4ca1963458e894cf")

    /** The notification receiver permission is the only nominal rename without an emitted load. */
    val ERASED_SITES =
        frozenRows(
            Site("classes5.dex", LOGIN, LOGIN_SUCCESS, "const-string", 0, "insn/27", "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE", "app.revanced.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE", true),
        )

    /** The register readers of the split source (routing.md r011): keep consumers before N, rename consumers from N on. */
    val SPLIT_KEEP_READERS: List<Int> = listOf(55)
    val SPLIT_RENAME_READERS: List<Int> = listOf(141, 145)

    /** The sink of every constructed observation: the decoded input instruction at its locator. */
    val SINKS: Map<String, String> =
        frozenMap(
            listOf(
                "Landroidx/core/content/ContextCompat;" to "invoke-virtual {v0} Ljava/lang/StringBuilder;->toString()Ljava/lang/String;",
                "Lorg/microg/gms/nearby/exposurenotification/ExposureDatabase\$Companion;" to
                    "invoke-virtual {v2} Ljava/lang/StringBuilder;->toString()Ljava/lang/String;",
                "Lorg/microg/gms/accountsettings/ui/PicturePickerUtils;" to "invoke-virtual {v2} Ljava/lang/StringBuilder;->toString()Ljava/lang/String;",
                "Lorg/microg/gms/location/network/LocationDatabase;" to "invoke-virtual {v2} Ljava/lang/StringBuilder;->toString()Ljava/lang/String;",
                "Lorg/microg/gms/settings/SettingsContract;" to "invoke-virtual {v0} Ljava/lang/StringBuilder;->toString()Ljava/lang/String;",
                "Lorg/microg/mlkit/vision/documentscanner/DocumentScanningActivity;" to
                    "invoke-virtual {v0} Ljava/lang/StringBuilder;->toString()Ljava/lang/String;",
            ),
        )

    /** Full input fingerprints, in precedence order: routes, login-off (P1, P2, A1–A7), W, GCM (A, R, C, K1, S1). */
    val FINGERPRINTS: List<Triple<String, String, String>> by
        PerVersion {
            frozenRows(
                Triple(HISTORY, HISTORY_MEMBER, "3a9864c4e9098fc83ed1aaad08cffe7be36d667370c58ebacde4dcf55f2467a3"),
                Triple(CLIENT, CLIENT_MEMBER, since19("87f80d2f3d96160a2a6f33099525ce5c63453f9602dc3771b0e41f98d07c6130", "fc2ac176594e49a2d0d8f62370a99520d0955e621d76fbb150d26016cde1840d")),
                Triple(SHARING, SHARING_MEMBER, "0639b6e57f7f214c63177738599e89c2e0975f0d6f358a6bcc1813a787c5a2e0"),
                Triple(AUTHENTICATOR, P1, "30b2a59df66c393d813b88a49f43bd5aeffcb9feef9c9d5245dbe1b71a407986"),
                Triple(AUTHENTICATOR, P2, "885cc0e089907de27c2b9380035d046dffaa73462c84219ad551b69ac402b0a2"),
                Triple(LOGIN, A1, since19("98c8ad1658fc4403c741d79717661c6d41af7e79329d1596a6b3b91040682f54", "4421633321f72b273cb142847cc9426ef6c41c87381dd9e2ca12ee86f86c1ce1")),
                Triple(LOGIN, A2, since19("b1430cd0ea041705b50e95a0dcf52442d7b90286ef50f366ee00184f9dec3ed1", "6a085a9f748046c59b53e8314aeb6f8c2b6e947d62141a863fa8d689187ebb05")),
                Triple(LOGIN, A3, since19("22b867f5e4e0803fe4dbc963e946ef049f7cf1ddd53e26936e871ff0c3a98942", "4d9594b693e7138e9412d8a8eabe7a918d5046de2704cbd00ec087709389cdfb")),
                Triple(LOGIN, A4, since19("83af91046530ef2bbe6c2c8b3ea34067f9b74abac612cfec42bd9e6ec5c49ae4", "d8d6069dd014b9900e98ca7759042ca21159e093b5dcc78a55abcb0b7391caf2")),
                Triple(LOGIN, A5, since19("2432b31ebba706ec5e70cd2f778fd3ce49619654a35d8e01f97772a3c7379e2a", "92a52c36e963bae7f89bbef99b4fa5d8348b924be5e3a3e8f4680caf0771a680")),
                Triple(LOGIN, A6, since19("7f92871e949537e684a3b450a1b0bed5581fb96ee245e6b112b63654910c1716", "649257261e113235ae4492779aa0f7e35587e862ce0d738b89c8f7934c4f9bc9")),
                Triple(LOGIN, A7, since19("3208767448eab4532344801e36a5d57d0164863e2e8520523615df920fc01ab0", "5601165bc846e6187517a15057866e442a1e4bea3c8aeb0f03d0c8a27ba326f6")),
                Triple(PAYMENT, W, "56f5d8e69dfabe511cb85f1ddb35a595e1cc908e4064c14620fc4e8a42693da2"),
                Triple(SERVICE, GCM_A, "439b16d4dfee764d963e1702c88d506934fd8d2025c413247dcd031ac867b0cc"),
                Triple(SERVICE, GCM_R, "252beabd1b000679bfb0fb563d4d81a26202332699869d1403aaa314d983ad50"),
                Triple(SERVICE, GCM_C, "0021fecf3ccb5c1e6e18a08a8716aae77d538afb0a695570e56b8543fb5997df"),
                Triple(LOOKUP, GCM_K1, "c981160f27c76d784e351eb664cff41a2307fdfa6ed218b097dd7bb9820db5a3"),
                Triple(SERVICE, GCM_S1, "94c170fb24a13792a6e33a3bb2a8afc6c4fd085f6453d28d6af0baf5bea28a34"),
            )
        }

    /** The inventory rows (sites.json of the frozen L), in their sorted order: dex, class, member, kind, ordinal, locator, before, after, rename. */
    val SITES: List<Site> by
        PerVersion {
            frozenRows(
                Site("classes.dex", "Landroidx/core/content/ContextCompat;", "DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION_SUFFIX:Ljava/lang/String;", "static-value", 0, "field", ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", false),
                Site("classes.dex", "Landroidx/core/content/ContextCompat;", "obtainAndCheckReceiverPermission(Landroid/content/Context;)Ljava/lang/String;", "const-string", 0, "insn/5", ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", false),
                Site("classes.dex", "Landroidx/core/content/ContextCompat;", "obtainAndCheckReceiverPermission(Landroid/content/Context;)Ljava/lang/String;", "constructed", 0, "insn/7", "com.google.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", "app.revanced.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", true),
                Site("classes.dex", "Lcom/google/android/gms/chimera/DynamiteContextFactory;", "createDynamiteContext(Ljava/lang/String;Landroid/content/Context;)Lcom/google/android/gms/chimera/container/DynamiteContext;", "const-string", 0, "insn/36", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes.dex", "Lcom/google/android/gms/common/GoogleApiAvailability;", "GOOGLE_PLAY_SERVICES_PACKAGE:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes.dex", "Lcom/google/android/gms/common/GooglePlayServicesUtil;", "GOOGLE_PLAY_SERVICES_PACKAGE:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes.dex", "Lcom/google/android/gms/common/GooglePlayServicesUtil;", "getRemoteContext(Landroid/content/Context;)Landroid/content/Context;", "const-string", 0, "insn/0", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes.dex", "Lcom/google/android/gms/common/GooglePlayServicesUtil;", "getRemoteResources(Landroid/content/Context;)Landroid/content/res/Resources;", "const-string", 0, "insn/2", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes.dex", "Lcom/google/android/gms/common/api/GoogleApiClient\$Builder;", "setAccountName(Ljava/lang/String;)Lcom/google/android/gms/common/api/GoogleApiClient\$Builder;", "const-string", 0, "insn/1", "com.google", "app.revanced", true),
                Site("classes.dex", "Lcom/google/android/gms/common/internal/ClientSettings;", "getAccountOrDefault()Landroid/accounts/Account;", "const-string", 0, "insn/4", "com.google", "app.revanced", true),
                Site("classes.dex", "Lcom/google/android/gms/framework/tracing/wrapper/TracingIntentService\$1;", "getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;", "const-string", 0, "insn/2", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes.dex", "Lcom/google/android/gms/location/LocationRequest;", "toString()Ljava/lang/String;", "const-string", 0, "insn/20", "/", "/", false),
                Site("classes.dex", "Lcom/google/android/gms/maps/auth/ApiTokenServiceImpl;", "requestApiToken(Landroid/os/Bundle;)Landroid/os/Bundle;", "const-string", 0, "insn/50", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes.dex", "Lcom/google/android/gms/org/conscrypt/NativeSslSession;", "newInstance(Lcom/google/android/gms/org/conscrypt/AbstractSessionContext;[BLjava/lang/String;I)Lcom/google/android/gms/org/conscrypt/NativeSslSession;", "const-string", 0, "insn/36", "/", "/", false),
                Site("classes.dex", "Lcom/mapbox/mapboxsdk/style/expressions/Expression;", "division(Lcom/mapbox/mapboxsdk/style/expressions/Expression;Lcom/mapbox/mapboxsdk/style/expressions/Expression;)Lcom/mapbox/mapboxsdk/style/expressions/Expression;", "const-string", 0, "insn/7", "/", "/", false),
                Site("classes.dex", "Lkotlin/io/path/PathsKt__PathUtilsKt;", "getInvariantSeparatorsPathString(Ljava/nio/file/Path;)Ljava/lang/String;", "const-string", 1, "insn/15", "/", "/", false),
                Site("classes.dex", "Lkotlin/io/path/PathsKt__PathUtilsKt;", "getInvariantSeparatorsPathString(Ljava/nio/file/Path;)Ljava/lang/String;", "const-string", 0, "insn/6", "/", "/", false),
                Site("classes.dex", "Lokhttp3/Cookie\$Builder;", "<init>()V", "const-string", 0, "insn/3", "/", "/", false),
                Site("classes.dex", "Lokhttp3/Cookie\$Builder;", "path(Ljava/lang/String;)Lokhttp3/Cookie\$Builder;", "const-string", 0, "insn/6", "/", "/", false),
                Site("classes.dex", "Lokhttp3/Cookie\$Companion;", "parse\$okhttp(JLokhttp3/HttpUrl;Ljava/lang/String;)Lokhttp3/Cookie;", "const-string", 0, "insn/173", "/", "/", false),
                Site("classes.dex", "Lokhttp3/Cookie\$Companion;", "pathMatch(Lokhttp3/HttpUrl;Ljava/lang/String;)Z", "const-string", 0, "insn/13", "/", "/", false),
                Site("classes.dex", "Lokhttp3/HttpUrl\$Builder;", "encodedPath(Ljava/lang/String;)Lokhttp3/HttpUrl\$Builder;", "const-string", 0, "insn/6", "/", "/", false),
                Site("classes.dex", "Lokhttp3/internal/http2/Hpack;", "<clinit>()V", "const-string", 0, "insn/25", "/", "/", false),
                Site("classes.dex", "Lokio/internal/ResourceFileSystem;", "<clinit>()V", "const-string", 0, "insn/7", "/", "/", false),
                Site("classes.dex", BROKER, "callGetService(Lorg/microg/gms/common/GmsService;Lcom/google/android/gms/common/internal/IGmsCallbacks;ILjava/lang/String;Landroid/os/Bundle;Ljava/lang/String;[Ljava/lang/String;)V", "const-string", 0, "insn/11", "com.google", "app.revanced", true),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper\$Connection\$1;", "onServiceConnected(Landroid/content/ComponentName;Landroid/os/IBinder;)V", "const-string", 0, "insn/14", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper\$Connection\$1;", "onServiceDisconnected(Landroid/content/ComponentName;)V", "const-string", 0, "insn/14", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper\$Connection;", "bind()V", "const-string", 0, "insn/9", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper\$Connection;", "getIntent()Landroid/content/Intent;", "const-string", 0, "insn/16", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper\$Connection;", "isMicrog(Landroid/content/pm/ResolveInfo;)Z", "const-string", 0, "insn/18", "org.microg.gms.EXTENDED_ACCESS", "org.microg.gms.EXTENDED_ACCESS", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper\$Connection;", "unbind()V", "const-string", 0, "insn/9", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper;", "TAG:Ljava/lang/String;", "static-value", 0, "field", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper;", "bind(Ljava/lang/String;Landroid/content/ServiceConnection;Z)Z", "const-string", 1, "insn/43", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper;", "bind(Ljava/lang/String;Landroid/content/ServiceConnection;Z)Z", "const-string", 0, "insn/7", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper;", "getTargetPackageWithoutPref()Ljava/lang/String;", "const-string", 0, "insn/0", "org.microg.gms", "org.microg.gms", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper;", "getTargetPackageWithoutPref()Ljava/lang/String;", "const-string", 0, "insn/1", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper;", "getTargetPackageWithoutPref()Ljava/lang/String;", "const-string", 0, "insn/2", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper;", "unbind(Ljava/lang/String;Landroid/content/ServiceConnection;)V", "const-string", 0, "insn/3", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/MultiConnectionKeeper;", "unbind(Ljava/lang/String;Landroid/content/ServiceConnection;)V", "const-string", 1, "insn/31", "GmsMultiConKeeper", "GmsMultiConKeeper", false),
                Site("classes.dex", "Lorg/microg/gms/common/PackageUtils;", "callerHasExtendedAccessPermission(Landroid/content/Context;)Z", "const-string", 0, "insn/0", "org.microg.gms.EXTENDED_ACCESS", "app.revanced.gms.EXTENDED_ACCESS", true),
                Site("classes.dex", "Lorg/microg/gms/maps/mapbox/utils/MapContext;", "<init>(Landroid/content/Context;)V", "const-string", 0, "insn/2", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes.dex", "Lorg/microg/gms/maps/mapbox/utils/MapContext;", "getCacheDir()Ljava/io/File;", "const-string", 0, "insn/5", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes.dex", "Lorg/microg/gms/maps/mapbox/utils/MapContext;", "getFilesDir()Ljava/io/File;", "const-string", 0, "insn/5", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes.dex", "Lorg/microg/gms/maps/mapbox/utils/MultiArchLoader;", "load(Ljava/lang/String;)V", "const-string", 0, "insn/94", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes.dex", "Lorg/microg/gms/nearby/exposurenotification/ExposureDatabase\$Companion;", "export(Landroid/content/Context;)V", "const-string", 0, "insn/41", ".microg.exposure.export", ".microg.exposure.export", false),
                Site("classes.dex", "Lorg/microg/gms/nearby/exposurenotification/ExposureDatabase\$Companion;", "export(Landroid/content/Context;)V", "constructed", 0, "insn/43", "com.google.android.gms.microg.exposure.export", "app.revanced.android.gms.microg.exposure.export", true),
                Site("classes2.dex", "Landroidx/appcompat/widget/SearchView;", "createIntentFromSuggestion(Landroid/database/Cursor;ILjava/lang/String;)Landroid/content/Intent;", "const-string", 0, "insn/26", "/", "/", false),
                Site("classes2.dex", "Landroidx/appcompat/widget/SuggestionsAdapter;", "getDrawableFromResourceValue(Ljava/lang/String;)Landroid/graphics/drawable/Drawable;", "const-string", 0, "insn/19", "/", "/", false),
                Site("classes2.dex", "Landroidx/camera/core/impl/utils/ExifData\$Builder;", "guessDataFormat(Ljava/lang/String;)Landroid/util/Pair;", "const-string", 0, "insn/89", "/", "/", false),
                Site("classes2.dex", "Landroidx/camera/core/impl/utils/ExifData\$Builder;", "setAttributeInternal(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V", "const-string", 0, "insn/197", "/", "/", false),
                Site("classes2.dex", "Landroidx/camera/core/impl/utils/LongRational;", "toString()Ljava/lang/String;", "const-string", 0, "insn/4", "/", "/", false),
                Site("classes3.dex", "Landroidx/constraintlayout/motion/widget/MotionScene\$Transition;", "fill(Landroidx/constraintlayout/motion/widget/MotionScene;Landroid/content/Context;Landroid/content/res/TypedArray;)V", "const-string", 0, "insn/75", "/", "/", false),
                Site("classes3.dex", "Landroidx/constraintlayout/motion/widget/MotionScene;", "getId(Landroid/content/Context;Ljava/lang/String;)I", "const-string", 0, "insn/0", "/", "/", false),
                Site("classes3.dex", "Landroidx/constraintlayout/solver/LinearSystem;", "displaySystemInformations()V", "const-string", 0, "insn/52", "/", "/", false),
                Site("classes3.dex", "Landroidx/constraintlayout/solver/widgets/analyzer/DependencyGraph;", "nodeDefinition(Landroidx/constraintlayout/solver/widgets/analyzer/WidgetRun;)Ljava/lang/String;", "const-string", 0, "insn/161", "/", "/", false),
                Site("classes3.dex", "Landroidx/constraintlayout/widget/ConstraintLayout;", "setDesignInformation(ILjava/lang/Object;Ljava/lang/Object;)V", "const-string", 0, "insn/11", "/", "/", false),
                Site("classes3.dex", "Landroidx/constraintlayout/widget/ConstraintLayoutStates;", "parseConstraintSet(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)V", "const-string", 0, "insn/14", "/", "/", false),
                Site("classes3.dex", "Landroidx/core/content/FileProvider\$SimplePathStrategy;", "getUriForFile(Ljava/io/File;)Landroid/net/Uri;", "const-string", 0, "insn/41", "/", "/", false),
                Site("classes3.dex", "Landroidx/core/content/FileProvider;", "<clinit>()V", "const-string", 0, "insn/6", "/", "/", false),
                Site("classes3.dex", "Landroidx/core/content/MimeTypeFilter;", "matches(Ljava/lang/String;Ljava/lang/String;)Z", "const-string", 0, "insn/3", "/", "/", false),
                Site("classes3.dex", "Landroidx/core/content/MimeTypeFilter;", "matches(Ljava/lang/String;[Ljava/lang/String;)Ljava/lang/String;", "const-string", 0, "insn/3", "/", "/", false),
                Site("classes3.dex", "Landroidx/core/content/MimeTypeFilter;", "matches([Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;", "const-string", 0, "insn/3", "/", "/", false),
                Site("classes3.dex", "Landroidx/core/content/MimeTypeFilter;", "matchesMany([Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;", "const-string", 0, "insn/6", "/", "/", false),
                Site("classes3.dex", "Landroidx/core/content/pm/ShortcutInfoCompat\$Builder;", "build()Landroidx/core/content/pm/ShortcutInfoCompat;", "const-string", 0, "insn/94", "/", "/", false),
                Site("classes3.dex", "Landroidx/core/graphics/drawable/IconCompat;", "checkResource(Landroid/content/Context;)V", "const-string", 0, "insn/16", "/", "/", false),
                Site("classes3.dex", "Landroidx/credentials/exceptions/publickeycredential/DomExceptionUtils;", "SEPARATOR:Ljava/lang/String;", "static-value", 0, "field", "/", "/", false),
                Site("classes3.dex", "Landroidx/exifinterface/media/ExifInterface\$Rational;", "toString()Ljava/lang/String;", "const-string", 0, "insn/4", "/", "/", false),
                Site("classes3.dex", "Landroidx/exifinterface/media/ExifInterface;", "convertRationalLatLonToDouble(Ljava/lang/String;Ljava/lang/String;)D", "const-string", 0, "insn/0", "/", "/", false),
                Site("classes3.dex", "Landroidx/exifinterface/media/ExifInterface;", "guessDataFormat(Ljava/lang/String;)Landroid/util/Pair;", "const-string", 0, "insn/89", "/", "/", false),
                Site("classes3.dex", "Landroidx/exifinterface/media/ExifInterface;", "setAttribute(Ljava/lang/String;Ljava/lang/String;)V", "const-string", 0, "insn/250", "/", "/", false),
                Site("classes3.dex", "Landroidx/navigation/NavDeepLink\$MimeType;", "<init>(Ljava/lang/String;)V", "const-string", 0, "insn/5", "/", "/", false),
                Site("classes3.dex", "Landroidx/webkit/WebViewAssetLoader\$PathMatcher;", "<init>(Ljava/lang/String;Ljava/lang/String;ZLandroidx/webkit/WebViewAssetLoader\$PathHandler;)V", "const-string", 0, "insn/9", "/", "/", false),
                Site("classes3.dex", "Landroidx/webkit/internal/AssetHelper;", "getCanonicalDirPath(Ljava/io/File;)Ljava/lang/String;", "const-string", 0, "insn/2", "/", "/", false),
                Site("classes3.dex", "Landroidx/webkit/internal/AssetHelper;", "openResource(Ljava/lang/String;)Ljava/io/InputStream;", "const-string", 0, "insn/2", "/", "/", false),
                Site("classes3.dex", "Lcoil/fetch/AssetUriFetcher;", "fetch(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/9", "/", "/", false),
                Site("classes3.dex", "Lcom/google/android/gms/BuildConfig;", "APPLICATION_ID:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes3.dex", "Lcom/google/android/gms/auth/AccountChangeEventsRequest;", "getAccount()Landroid/accounts/Account;", "const-string", 0, "insn/7", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/auth/api/phone/SmsRetriever;", "SEND_PERMISSION:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gms.auth.api.phone.permission.SEND", "com.google.android.gms.auth.api.phone.permission.SEND", false),
                Site("classes3.dex", "Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;", "createDefault()Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;", "const-string", 0, "insn/2", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;", "getAccount()Landroid/accounts/Account;", "const-string", 0, "insn/6", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/auth/api/signin/GoogleSignInOptions\$Builder;", "setAccountName(Ljava/lang/String;)Lcom/google/android/gms/auth/api/signin/GoogleSignInOptions\$Builder;", "const-string", 0, "insn/1", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/auth/api/signin/GoogleSignInOptions;", "fromJson(Ljava/lang/String;)Lcom/google/android/gms/auth/api/signin/GoogleSignInOptions;", "const-string", 0, "insn/29", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/auth/firstparty/dataservice/AccountRecoveryGuidanceRequest;", "<init>(Ljava/lang/String;)V", "const-string", 0, "insn/5", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/auth/firstparty/dataservice/AccountRemovalRequest;", "<init>(Ljava/lang/String;)V", "const-string", 0, "insn/5", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/cast/CastMediaControlIntent;", "categoryForCast(Ljava/lang/String;Ljava/util/Collection;)Ljava/lang/String;", "const-string", 0, "insn/4", "/", "/", false),
                Site("classes3.dex", "Lcom/google/android/gms/chimera/DynamiteModuleInitializer;", "initializeModuleV1(Landroid/content/Context;)V", "const-string", 0, "insn/0", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes3.dex", "Lcom/google/android/gms/family/v2/manage/FamilyExtensionsKt\$requestOauthToken\$authResponse\$1;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/7", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes3.dex", "Lcom/google/android/gms/family/v2/manage/FamilyExtensionsKt;", "transformToInt(Ljava/lang/String;)I", "const-string", 0, "insn/11", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes3.dex", "Lcom/google/android/gms/family/v2/manage/fragment/FamilyDeleteFragment;", "onCreate(Landroid/os/Bundle;)V", "const-string", 0, "insn/26", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/fitness/data/Application;", "<clinit>()V", "const-string", 0, "insn/1", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes3.dex", "Lcom/google/android/gms/fitness/data/DataSource\$Builder;", "setAppPackageName(Ljava/lang/String;)Lcom/google/android/gms/fitness/data/DataSource\$Builder;", "const-string", 0, "insn/1", "com.google.android.gms", "com.google.android.gms", false),
                *added19(
                    Site("classes3.dex", "Lcom/google/android/gms/fitness/service/FitnessStepRecorderKt;", "LEGACY_ACTIVITY_RECOGNITION_PERMISSION:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gms.permission.ACTIVITY_RECOGNITION", "com.google.android.gms.permission.ACTIVITY_RECOGNITION", false),
                    Site("classes3.dex", "Lcom/google/android/gms/fitness/service/FitnessStepRecorderKt;", "enforceActivityRecognitionPermission(Landroid/content/Context;Ljava/lang/String;)V", "const-string", 0, "insn/9", "com.google.android.gms.permission.ACTIVITY_RECOGNITION", "app.revanced.android.gms.permission.ACTIVITY_RECOGNITION", true),
                    Site("classes3.dex", "Lcom/google/android/gms/fitness/service/FitnessStepRecorderKt;", "stepCounterDataSource(Landroid/content/Context;Landroid/hardware/Sensor;)Lcom/google/android/gms/fitness/data/DataSource;", "const-string", 0, "insn/4", "com.google.android.gms", "com.google.android.gms", false),
                    Site("classes3.dex", "Lcom/google/android/gms/fitness/service/StepCountDeltasKt;", "<clinit>()V", "const-string", 0, "insn/2", "com.google.android.gms", "com.google.android.gms", false),
                    Site("classes3.dex", "Lcom/google/android/gms/fitness/service/history/FitHistoryBrokerImpl;", "aggregateDataSource(Lcom/google/android/gms/fitness/data/DataType;)Lcom/google/android/gms/fitness/data/DataSource;", "const-string", 0, "insn/5", "com.google.android.gms", "com.google.android.gms", false),
                ),
                Site("classes3.dex", "Lcom/google/android/gms/locationsharingreporter/service/LocationSharingReporterExtensionsKt;", "getLocationReportingStatus(Landroid/content/Context;)Lkotlin/Pair;", "const-string", 0, "insn/38", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/locationsharingreporter/service/LocationSharingReporterExtensionsKt;", "refreshAndUploadLocation(Landroid/content/Context;Landroid/accounts/Account;Landroid/location/Location;)V", "const-string", 0, "insn/15", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes3.dex", "Lcom/google/android/gms/locationsharingreporter/service/LocationSharingReporterExtensionsKt;", "validateGoogleAccount(Landroid/accounts/Account;)V", "const-string", 0, "insn/3", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/locationsharingreporter/service/settings/LocationSharingSettingsActivity;", "onCreate(Landroid/os/Bundle;)V", "const-string", 0, "insn/65", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/semanticlocationhistory/ExtensionsKt;", "requestGellerOauthToken(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/40", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/semanticlocationhistory/db/backup/OdlhBackupService;", "performBackupForAllAccounts(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/42", "com.google", "app.revanced", true),
                Site("classes3.dex", "Lcom/google/android/gms/wearable/WearableListenerService\$Listener;", "post(Ljava/lang/Runnable;)Z", "const-string", 0, "insn/12", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes3.dex", "Lcom/google/android/gms/wearable/internal/PutDataRequest;", "create(Ljava/lang/String;)Lcom/google/android/gms/wearable/internal/PutDataRequest;", "const-string", 0, "insn/3", "/", "/", false),
                Site("classes4.dex", "Lcom/google/common/collect/Cut\$AboveValue;", "toString()Ljava/lang/String;", "const-string", 0, "insn/1", "/", "/", false),
                Site("classes4.dex", "Lcom/google/common/collect/Cut\$BelowValue;", "toString()Ljava/lang/String;", "const-string", 0, "insn/5", "/", "/", false),
                Site("classes4.dex", "Lcom/google/common/io/Files;", "simplifyPath(Ljava/lang/String;)Ljava/lang/String;", "const-string", 0, "insn/59", "/", "/", false),
                Site("classes4.dex", "Lcom/google/common/reflect/ClassPath\$LocationInfo;", "scanDirectory(Ljava/io/File;Ljava/lang/String;Ljava/util/Set;Lcom/google/common/collect/ImmutableSet\$Builder;)V", "const-string", 0, "insn/31", "/", "/", false),
                Site("classes4.dex", "Lcom/google/mlkit/vision/documentscanner/internal/GmsDocumentScanningDelegateActivity;", "onCreate(Landroid/os/Bundle;)V", "const-string", 0, "insn/12", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes4.dex", "Lcom/google/zxing/aztec/decoder/Decoder;", "<clinit>()V", "const-string", 0, "insn/127", "/", "/", false),
                Site("classes4.dex", "Lcom/upokecenter/cbor/JSONPointer;", "GetPointersWithKey(Lcom/upokecenter/cbor/CBORObject;Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Z)V", "const-string", 0, "insn/3", "/", "/", false),
                Site("classes5.dex", "Lcom/upokecenter/numbers/ERational;", "toString()Ljava/lang/String;", "const-string", 0, "insn/96", "/", "/", false),
                Site("classes5.dex", "Ljavax/jmdns/impl/DNSRecord;", "toString(Ljava/lang/StringBuilder;)V", "const-string", 0, "insn/9", "/", "/", false),
                Site("classes5.dex", "Ljavax/jmdns/impl/ServiceInfoImpl;", "getURLs(Ljava/lang/String;)[Ljava/lang/String;", "const-string", 0, "insn/35", "/", "/", false),
                Site("classes5.dex", "Lokio/ZipFileSystem;", "<clinit>()V", "const-string", 0, "insn/7", "/", "/", false),
                Site("classes5.dex", "Lokio/internal/-Path;", "<clinit>()V", "const-string", 0, "insn/1", "/", "/", false),
                Site("classes5.dex", "Lokio/internal/-Path;", "toSlash(Ljava/lang/String;)Lokio/ByteString;", "const-string", 0, "insn/0", "/", "/", false),
                Site("classes5.dex", "Lokio/internal/ZipFilesKt;", "buildIndex(Ljava/util/List;)Ljava/util/Map;", "const-string", 0, "insn/2", "/", "/", false),
                Site("classes5.dex", "Lokio/internal/ZipFilesKt;", "readCentralDirectoryZipEntry(Lokio/BufferedSource;)Lokio/internal/ZipEntry;", "const-string", 0, "insn/124", "/", "/", false),
                Site("classes5.dex", "Lorg/chromium/base/BuildInfo;", "<init>()V", "const-string", 0, "insn/55", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/chromium/base/BundleUtils;", "getSplitApkLibraryPath(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;", "const-string", 0, "insn/34", "/", "/", false),
                Site("classes5.dex", "Lorg/chromium/base/PiiElider;", "<clinit>()V", "const-string", 0, "insn/16", "com.google.", "com.google.", false),
                Site("classes5.dex", "Lorg/chromium/base/TraceEvent\$ATrace;", "getCategoryConfigFromATrace()Lorg/chromium/base/TraceEvent\$ATrace\$CategoryConfig;", "const-string", 0, "insn/39", "/", "/", false),
                Site("classes5.dex", "Lorg/chromium/net/MimeTypeFilter;", "<init>(Ljava/util/List;Z)V", "const-string", 0, "insn/52", "/", "/", false),
                Site("classes5.dex", "Lorg/chromium/net/MimeTypeFilter;", "getMimeSupertype(Ljava/lang/String;)Ljava/lang/String;", "const-string", 0, "insn/0", "/", "/", false),
                Site("classes5.dex", "Lorg/chromium/net/impl/CronetEngineBuilderImpl;", "addQuicHint(Ljava/lang/String;II)Lorg/chromium/net/impl/CronetEngineBuilderImpl;", "const-string", 0, "insn/0", "/", "/", false),
                Site("classes5.dex", "Lorg/codehaus/jackson/Base64Variants;", "<clinit>()V", "const-string", 0, "insn/28", "/", "/", false),
                Site("classes5.dex", "Lorg/codehaus/jackson/impl/JsonReadContext;", "toString()Ljava/lang/String;", "const-string", 0, "insn/33", "/", "/", false),
                Site("classes5.dex", "Lorg/codehaus/jackson/impl/JsonWriteContext;", "appendDesc(Ljava/lang/StringBuilder;)V", "const-string", 0, "insn/29", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/address/Formatter;", "findFilesInPath(Ljava/lang/String;Ljava/lang/String;)Ljava/util/List;", "const-string", 0, "insn/35", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/gms/accountaction/ErrorResolverKt;", "isMicrogAppGcmAllowed(Landroid/content/Context;)Z", "const-string", 0, "insn/10", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/accountaction/UserInterventionComponentsKt;", "UserInterventionComponents\$lambda\$2\$0(Landroid/app/Activity;)Lkotlin/Unit;", "const-string", 0, "insn/6", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/LoaderActivity;", "launchMain()V", "const-string", 0, "insn/18", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/MainActivity;", "onCreate(Landroid/os/Bundle;)V", "const-string", 0, "insn/177", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/MainActivity;", "onCreate(Landroid/os/Bundle;)V", "const-string", 0, "insn/192", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/MainActivity;", "updateVerifyNotification(Ljava/lang/String;)V", "const-string", 0, "insn/21", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/PicturePickerUtils;", "createImageUri()Landroid/net/Uri;", "const-string", 0, "insn/26", ".fileprovider", ".fileprovider", false),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/PicturePickerUtils;", "createImageUri()Landroid/net/Uri;", "constructed", 0, "insn/28", "com.google.android.gms.fileprovider", "app.revanced.android.gms.fileprovider", true),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/WebViewHelper\$openWebView\$2;", "shouldOverrideUrlLoading(Landroid/webkit/WebView;Ljava/lang/String;)Z", "const-string", 0, "insn/111", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/WebViewHelper\$openWebView\$2;", "shouldOverrideUrlLoading(Landroid/webkit/WebView;Ljava/lang/String;)Z", "const-string", 0, "insn/18", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/WebViewHelper;", "openWebWithAccount(Ljava/lang/String;Ljava/lang/String;)V", "const-string", 0, "insn/14", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/accountsettings/ui/WebViewHelper;", "prepareWebViewSettings(Landroid/webkit/WebSettings;Ljava/lang/String;)V", "const-string", 0, "insn/29", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/ads/identifier/AdvertisingIdConfiguration;", "getAdvertisingIdForApp(I)Ljava/lang/String;", "const-string", 0, "insn/30", "com.google.android.gms.permission.AD_ID", "app.revanced.android.gms.permission.AD_ID", true),
                Site("classes5.dex", "Lorg/microg/gms/appinivite/utils/DynamicLinkUtils;", "requestLinkResponse(Ljava/lang/String;Lcom/android/volley/RequestQueue;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/57", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/appinivite/utils/ProtobufPostRequest;", "getHeaders()Ljava/util/Map;", "const-string", 0, "insn/20", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/AccountContentProvider;", "call(Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;", "const-string", 0, "insn/0", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/AccountContentProvider;", "call(Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;", "const-string", 0, "insn/74", "com.google.", "app.revanced.", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/AskPermissionActivity;", "getScopeLabel(Ljava/lang/String;)Ljava/lang/String;", "const-string", 0, "insn/7", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthConstants;", "DEFAULT_ACCOUNT_TYPE:Ljava/lang/String;", "static-value", 0, "field", "com.google", "com.google", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthConstants;", "WORK_ACCOUNT_TYPE:Ljava/lang/String;", "static-value", 0, "field", "com.google.work", "com.google.work", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthManager;", "PERMISSION_TREE_BASE:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.googleapps.permission.GOOGLE_AUTH.", "com.google.android.googleapps.permission.GOOGLE_AUTH.", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthManager;", "getAccountType()Ljava/lang/String;", "const-string", 0, "insn/2", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthManager;", "isPermitted()Z", "const-string", 0, "insn/10", "com.google.android.googleapps.permission.GOOGLE_AUTH.", "app.revanced.android.googleapps.permission.GOOGLE_AUTH.", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthManagerServiceImpl;", "clearToken(Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;", "const-string", 0, "insn/30", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthManagerServiceImpl;", "getToken(Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;", "const-string", 0, "insn/1", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthManagerServiceImpl;", "requestGoogleAccountsAccess(Ljava/lang/String;)Landroid/os/Bundle;", "const-string", 0, "insn/9", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthRequest;", "appIsGms()Lorg/microg/gms/auth/AuthRequest;", "const-string", 0, "insn/0", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/AuthRequest;", "callerIsGms()Lorg/microg/gms/auth/AuthRequest;", "const-string", 0, "insn/0", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/appcert/AppCertManager\$fetchDeviceKey\$2\$1;", "getHeaders()Ljava/util/Map;", "const-string", 0, "insn/27", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/appcert/AppCertManager;", "fetchDeviceKey(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/366", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/capabilities/AccountStateClient;", "fetchAccessToken(Landroid/accounts/Account;)Ljava/lang/String;", "const-string", 0, "insn/3", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/capabilities/AccountStateClient;", "sync(Landroid/accounts/Account;)Lorg/microg/gms/auth/capabilities/proto/AccountStateResponse;", "const-string", 1, "insn/21", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/capabilities/AccountStateClient;", "sync(Landroid/accounts/Account;)Lorg/microg/gms/auth/capabilities/proto/AccountStateResponse;", "const-string", 0, "insn/7", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/credentials/identity/AuthorizationServiceImpl\$clearToken\$1;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/26", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/credentials/identity/AuthorizationServiceImpl;", "buildPendingIntentResult(Lcom/google/android/gms/auth/api/identity/AuthorizationRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/92", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/credentials/identity/AuthorizationServiceImpl;", "performAuthorize(Lcom/google/android/gms/auth/api/identity/AuthorizationRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/131", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/credentials/provider/GoogleIdService;", "handleGoogleIdTokenRequest(Landroidx/credentials/provider/BeginGetCredentialOption;Landroidx/credentials/provider/BeginGetCredentialRequest;)Ljava/util/List;", "const-string", 0, "insn/19", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/folsom/ExtensionsKt;", "requestOauthToken(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;", "const-string", 0, "insn/8", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/folsom/ui/FolsomWebViewHelper;", "getAuthenticatedUrl(Ljava/lang/String;)Ljava/lang/String;", "const-string", 0, "insn/18", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/gcm/GcmReceiverService;", "receiver(Landroid/content/Intent;)V", "const-string", 0, "insn/179", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/gcm/GcmReceiverService;", "sendNotification(Landroid/accounts/Account;ILorg/microg/gms/gcm/NotificationData;)V", "const-string", 0, "insn/23", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/gcm/GcmReceiverService;", "sendNotificationReadState(Landroid/accounts/AccountManager;Ljava/lang/String;Lorg/microg/gms/gcm/ReadStateList;)V", "const-string", 0, "insn/0", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/login/LoginActivity\$1;", "shouldOverrideUrlLoading(Landroid/webkit/WebView;Ljava/lang/String;)Z", "const-string", 0, "insn/24", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/login/LoginActivity;", "PERMISSION_UPDATE_ACCOUNT:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE", "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/login/LoginActivity;", "notifyGcmGroupUpdate(Ljava/lang/String;)V", "const-string", 0, "insn/3", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/login/LoginActivity;", "onCreate(Landroid/os/Bundle;)V", "const-string", 0, "insn/1", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/login/LoginActivity;", "retrieveGmsToken(Landroid/accounts/Account;)V", "const-string", 0, "insn/2", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/auth/login/LoginActivity;", "returnSuccessResponse(Landroid/accounts/Account;)V", "const-string", 0, "insn/27", "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE", "app.revanced.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/loginservice/AccountAuthenticator;", "addAccount(Landroid/accounts/AccountAuthenticatorResponse;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;", "const-string", 0, "insn/19", "com.google.work", "app.revanced.work", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/loginservice/AccountAuthenticator;", "addAccount(Landroid/accounts/AccountAuthenticatorResponse;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;", "const-string", 0, "insn/2", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/loginservice/AccountAuthenticator;", "getAccountRemovalAllowed(Landroid/accounts/AccountAuthenticatorResponse;Landroid/accounts/Account;)Landroid/os/Bundle;", "const-string", 0, "insn/1", "com.google.work", "app.revanced.work", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/phone/SmsRetrieverCore;", "sendUserConsentBroadcast(Lorg/microg/gms/auth/phone/SmsRetrieverRequest;Ljava/lang/String;)V", "const-string", 0, "insn/4", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/signin/AssistedSignInActivity;", "prepareSignIn()V", "const-string", 0, "insn/23", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/signin/AssistedSignInFragment;", "initView()V", "const-string", 0, "insn/6", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/signin/AuthSignInActivity;", "initView(Ljava/lang/String;)V", "const-string", 0, "insn/17", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/signin/AuthSignInActivity;", "onActivityResult(IILandroid/content/Intent;)V", "const-string", 0, "insn/12", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/signin/AuthSignInActivity;", "openAccountPicker(Ljava/lang/String;)V", "const-string", 0, "insn/27", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/signin/SignInConfigurationService;", "getDefaultAccount(Ljava/lang/String;)Landroid/accounts/Account;", "const-string", 0, "insn/22", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/auth/workaccount/WorkAccountServiceImpl;", "addAccountInternal(Ljava/lang/String;)Landroid/accounts/Account;", "const-string", 0, "insn/44", "com.google.work", "app.revanced.work", true),
                Site("classes5.dex", "Lorg/microg/gms/checkin/CheckinManager;", "checkin(Landroid/content/Context;Z)Lorg/microg/gms/checkin/LastCheckinInfo;", "const-string", 0, "insn/25", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/checkin/CheckinManager;", "checkin(Landroid/content/Context;Z)Lorg/microg/gms/checkin/LastCheckinInfo;", "const-string", 0, "insn/47", "com.google.android.gsf", "com.google.android.gsf", false),
                Site("classes5.dex", "Lorg/microg/gms/checkin/CheckinService;", "<class>", "annotation", 0, "annotation/class/Lorg~1microg~1gms~1common~1ForegroundServiceInfo;/resPackage", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/checkin/CheckinService;", "onHandleIntent(Landroid/content/Intent;)V", "const-string", 0, "insn/24", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/common/AccountUtils;", "getSelectedAccount(Ljava/lang/String;)Landroid/accounts/Account;", "const-string", 0, "insn/15", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/common/Constants;", "GMS_PACKAGE_NAME:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/common/Constants;", "GSF_PACKAGE_NAME:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gsf", "com.google.android.gsf", false),
                Site("classes5.dex", "Lorg/microg/gms/common/Constants;", "USER_MICROG_PACKAGE_NAME:Ljava/lang/String;", "static-value", 0, "field", "org.microg.gms", "org.microg.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/credential/CredentialManagerServiceImpl\$getCredentialManagerIntent\$1;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/13", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/cryptauth/CryptAuthFlowKt;", "authenticateForCryptAuth(Landroid/content/Context;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/1", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/cryptauth/CryptAuthFlowKt;", "registerForCryptAuth(Landroid/content/Context;Lorg/microg/gms/checkin/LastCheckinInfo;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/14", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/cryptauth/CryptAuthRequestsKt\$cryptAuthQuery\$2;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/22", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/cryptauth/CryptAuthRequestsKt;", "cryptAuthSyncKeys(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 1, "insn/149", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/cryptauth/CryptAuthRequestsKt;", "cryptAuthSyncKeys(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/58", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/deviceinfo/DeviceInfoCollectorKt;", "createDeviceEnvInfo(Landroid/content/Context;JLjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lorg/microg/gms/deviceinfo/DeviceEnvInfo;", "const-string", 0, "insn/123", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/deviceinfo/DeviceInfoCollectorKt;", "createDeviceEnvInfo(Landroid/content/Context;JLjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lorg/microg/gms/deviceinfo/DeviceEnvInfo;", "const-string", 0, "insn/152", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/fido/core/hybrid/ExtensionsKt;", "buildWebSocketConnectUrl(I[B[B)Ljava/lang/String;", "const-string", 0, "insn/15", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/gms/findmydevice/RemotePayloadInterceptor;", "intercept(Lokhttp3/Interceptor\$Chain;)Lokhttp3/Response;", "const-string", 0, "insn/16", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/findmydevice/gcm/GcmReceiverService\$uploadProcessSitrep\$oauthToken\$1;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/11", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/findmydevice/gcm/GcmReceiverService;", "receiver(Landroid/content/Intent;)V", "const-string", 0, "insn/120", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/games/ExtensionsKt\$registerForGames\$2;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/63", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/games/ExtensionsKt;", "fetchAllSelfPlayers(Landroid/content/Context;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/169", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/games/FirstPartyGamesServiceKt;", "<clinit>()V", "const-string", 0, "insn/0", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/games/GamesConfigurationService;", "getDefaultAccount(Ljava/lang/String;)Landroid/accounts/Account;", "const-string", 0, "insn/26", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/games/GamesConfigurationService;", "getGlobalDefaultAccount()Landroid/accounts/Account;", "const-string", 0, "insn/8", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/games/GamesConnectServiceImpl;", "autoSelectLogin(Lcom/google/android/gms/games/internal/connect/GamesSignInRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/224", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/games/GamesService\$handleServiceRequest\$1;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/202", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/games/GamesServiceImpl;", "getGamesIntent(Ljava/lang/String;Lkotlin/jvm/functions/Function1;)Landroid/content/Intent;", "const-string", 0, "insn/2", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/games/GamesStubService;", "handleServiceRequest(Lcom/google/android/gms/common/internal/IGmsCallbacks;Lcom/google/android/gms/common/internal/GetServiceRequest;Lorg/microg/gms/common/GmsService;)V", "const-string", 0, "insn/9", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/games/ui/GamesUiFragment;", "loadLocalLeaderboards\$lambda\$1(Lorg/microg/gms/games/ui/GamesUiFragment;Lorg/microg/gms/games/leaderboards/LeaderboardDefinition;)Lkotlin/Unit;", "const-string", 0, "insn/5", "com.google.android.gms", "app.revanced.android.gms", true),
                *removed19(Site("classes5.dex", "Lorg/microg/gms/games/ui/GamesUiFragment;", "onCreate(Landroid/os/Bundle;)V", "const-string", 0, "insn/47", "com.google", "app.revanced", true)),
                *added19(Site("classes5.dex", "Lorg/microg/gms/games/ui/InGameUiActivity;", "onCreate(Landroid/os/Bundle;)V", "const-string", 0, "insn/37", "com.google", "app.revanced", true)),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmConstants;", "PERMISSION_GTALK:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gtalkservice.permission.GTALK_SERVICE", "com.google.android.gtalkservice.permission.GTALK_SERVICE", false),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmConstants;", "PERMISSION_RECEIVE:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.c2dm.permission.RECEIVE", "com.google.android.c2dm.permission.RECEIVE", false),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmConstants;", "PERMISSION_SEND:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.c2dm.permission.SEND", "com.google.android.c2dm.permission.SEND", false),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmInGmsService\$onStartCommand\$1;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/29", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmInGmsService\$registerGcmInGms\$regId\$1;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/39", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmInGmsService;", "handleIntent(Landroid/content/Intent;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/130", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmInGmsService;", "handleIntent(Landroid/content/Intent;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/173", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmInGmsService;", "registerGcmInGms(Landroid/content/Context;Landroid/content/Intent;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/115", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmInGmsService;", "updateGroupsWithAccount(Landroid/accounts/Account;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/21", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmInGmsService;", "updateGroupsWithAccount(Landroid/accounts/Account;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "split", 0, "insn/141/from/21", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/gcm/GcmInGmsService;", "updateLocalAccountGroups(Landroid/accounts/Account;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/176", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/gcm/McsService;", "<class>", "annotation", 0, "annotation/class/Lorg~1microg~1gms~1common~1ForegroundServiceInfo;/resPackage", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/gcm/McsService;", "notifyGcmConnected()V", "const-string", 0, "insn/3", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/gcm/registeration/ChimeGmsRegistrationHelper;", "buildDeviceContext()Lgoogle/internal/notifications/v1/GmsDeviceContext;", "const-string", 0, "insn/25", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/gcm/registeration/ChimeGmsRegistrationHelper;", "buildRegistrationPayload(Ljava/lang/String;)Lgoogle/internal/notifications/v1/RegistrationPayload;", "const-string", 0, "insn/11", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/gcm/registeration/ChimeGmsRegistrationHelper;", "clearDeletedAccountRegistration()V", "const-string", 0, "insn/3", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/gcm/registeration/ChimeGmsRegistrationHelper;", "handleRegistration(Ljava/lang/String;Lgoogle/internal/notifications/v1/RegistrationReason;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/66", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/gservices/GServices;", "<clinit>()V", "const-string", 0, "insn/0", "content://com.google.android.gsf.gservices", "content://app.revanced.android.gsf.gservices", true),
                Site("classes5.dex", "Lorg/microg/gms/gservices/GServices;", "<clinit>()V", "const-string", 0, "insn/4", "content://com.google.android.gsf.gservices/main", "content://app.revanced.android.gsf.gservices/main", true),
                Site("classes5.dex", "Lorg/microg/gms/gservices/GServices;", "<clinit>()V", "const-string", 0, "insn/8", "content://com.google.android.gsf.gservices/override", "content://app.revanced.android.gsf.gservices/override", true),
                Site("classes5.dex", "Lorg/microg/gms/gservices/GServicesProvider;", "<clinit>()V", "const-string", 0, "insn/0", "content://com.google.android.gsf.gservices/", "content://app.revanced.android.gsf.gservices/", true),
                Site("classes5.dex", "Lorg/microg/gms/gservices/GServicesProvider;", "callerHasReadPermissionRequested()Z", "const-string", 0, "insn/16", "com.google.android.providers.gsf.permission.READ_GSERVICES", "app.revanced.android.providers.gsf.permission.READ_GSERVICES", true),
                Site("classes5.dex", "Lorg/microg/gms/icing/SearchCorporaImpl;", "getCorpusStatus(Lcom/google/android/gms/search/corpora/GetCorpusStatusRequest;Lcom/google/android/gms/search/corpora/internal/ISearchCorporaCallbacks;)V", "const-string", 0, "insn/14", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/gms/icing/SearchCorporaImpl;", "requestIndexing(Lcom/google/android/gms/search/corpora/RequestIndexingRequest;Lcom/google/android/gms/search/corpora/internal/ISearchCorporaCallbacks;)V", "const-string", 0, "insn/13", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/gms/inappreach/InAppReachServiceImplKt;", "buildAccountDataResponse(Landroid/content/Context;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/48", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/inappreach/InAppReachServiceImplKt;", "getStorageQuota(Landroid/content/Context;Ljava/lang/String;Lcom/android/volley/RequestQueue;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/38", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/location/network/LocationDatabase;", "exportLearned(Ljava/lang/String;)Landroid/net/Uri;", "const-string", 0, "insn/199", ".microg.location.export", ".microg.location.export", false),
                Site("classes5.dex", "Lorg/microg/gms/location/network/LocationDatabase;", "exportLearned(Ljava/lang/String;)Landroid/net/Uri;", "constructed", 0, "insn/201", "com.google.android.gms.microg.location.export", "app.revanced.android.gms.microg.location.export", true),
                Site("classes5.dex", "Lorg/microg/gms/location/reporting/ExtensionsKt;", "buildDeviceCapabilities(Landroid/content/Context;Z)Luserlocation/DeviceCapabilities;", "const-string", 0, "insn/36", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/location/reporting/ExtensionsKt;", "getGoogleAccounts(Landroid/content/Context;)[Landroid/accounts/Account;", "const-string", 0, "insn/4", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/location/reporting/ExtensionsKt;", "isGoogleAccountOnDevice(Landroid/content/Context;Landroid/accounts/Account;)Z", "const-string", 0, "insn/6", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/location/reporting/ExtensionsKt;", "notifyReportingSettingsChanged(Landroid/content/Context;Ljava/lang/String;)V", "const-string", 0, "insn/3", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/location/reporting/ExtensionsKt;", "openReportingApiSession(Landroid/content/Context;Landroid/accounts/Account;I)Lorg/microg/gms/location/reporting/ReportingApiSession;", "const-string", 0, "insn/5", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/location/reporting/ReportingApiSettingsKt;", "fetchApiSettings(Landroid/content/Context;Landroid/accounts/Account;)Lorg/microg/gms/location/reporting/FetchApiSettingsResult;", "const-string", 0, "insn/1", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/location/reporting/ReportingApiSettingsKt;", "setAccountLocationSettings(Landroid/content/Context;Landroid/accounts/Account;Ljava/lang/Boolean;Ljava/lang/Boolean;ZLjava/lang/String;Ljava/lang/String;)Z", "const-string", 0, "insn/8", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/location/reporting/ReportingServiceInstance;", "getReportingState(Landroid/accounts/Account;)Lcom/google/android/gms/location/reporting/ReportingState;", "const-string", 0, "insn/50", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/location/reporting/ReportingServiceInstance;", "tryOptIn(Lcom/google/android/gms/location/reporting/OptInRequest;)I", "const-string", 0, "insn/21", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/nearby/exposurenotification/ConstantsKt;", "PERMISSION_EXPOSURE_CALLBACK:Ljava/lang/String;", "static-value", 0, "field", "com.google.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK", "com.google.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK", false),
                Site("classes5.dex", "Lorg/microg/gms/people/PeopleManager;", "getUserInfoAuthKey(Landroid/content/Context;Landroid/accounts/Account;)Ljava/lang/String;", "const-string", 0, "insn/2", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/people/PeopleServiceImpl;", "loadOwners(Lcom/google/android/gms/people/internal/IPeopleCallbacks;ZZLjava/lang/String;Ljava/lang/String;I)V", "const-string", 0, "insn/25", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/profile/ProfileManager;", "getRemoteProfileData(Landroid/content/Context;Ljava/lang/String;)Ljava/util/Map;", "const-string", 0, "insn/9", ".microg.profile", ".microg.profile", false),
                Site("classes5.dex", "Lorg/microg/gms/recaptcha/RecaptchaDeepLinkActivity;", "extractQrToken(Landroid/net/Uri;)Ljava/lang/String;", "const-string", 0, "insn/17", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/gms/recaptcha/modac/DefaultRecaptchaClientWorkflow;", "initialize(Lorg/microg/gms/recaptcha/modac/RecaptchaExecutionRequest;Lorg/microg/gms/recaptcha/modac/VerificationDeadline;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "const-string", 0, "insn/55", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/recaptcha/modac/RecaptchaQrVerifier;", "init\$default(Lorg/microg/gms/recaptcha/modac/RecaptchaQrVerifier;Landroid/content/Context;Lkotlinx/coroutines/CoroutineScope;Ljava/lang/String;Ljava/lang/String;Lorg/microg/gms/recaptcha/modac/signals/SignalCollectionManager;ILjava/lang/Object;)V", "const-string", 0, "insn/6", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/settings/SettingsContract;", "META_DATA_KEY_SOURCE_PACKAGE:Ljava/lang/String;", "static-value", 0, "field", "org.microg.gms.settings:source-package", "org.microg.gms.settings:source-package", false),
                Site("classes5.dex", "Lorg/microg/gms/settings/SettingsContract;", "getAuthority(Landroid/content/Context;)Ljava/lang/String;", "const-string", 0, "insn/29", "org.microg.gms.settings:source-package", "org.microg.gms.settings:source-package", false),
                Site("classes5.dex", "Lorg/microg/gms/settings/SettingsContract;", "getAuthority(Landroid/content/Context;)Ljava/lang/String;", "const-string", 0, "insn/37", ".microg.settings", ".microg.settings", false),
                Site("classes5.dex", "Lorg/microg/gms/settings/SettingsContract;", "getAuthority(Landroid/content/Context;)Ljava/lang/String;", "constructed", 0, "insn/39", "com.google.android.gms.microg.settings", "app.revanced.android.gms.microg.settings", true),
                Site("classes5.dex", "Lorg/microg/gms/settings/SettingsProvider;", "getPartitionDefaultPreferences(Ljava/lang/String;Ljava/lang/String;)Ljava/util/List;", "const-string", 0, "insn/1", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/gms/ui/AccountDetailsFragment;", "onCreatePreferences\$lambda\$3(Lorg/microg/gms/ui/AccountDetailsFragment;Landroidx/preference/Preference;)Z", "const-string", 0, "insn/5", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/ui/AccountDetailsFragment;", "onCreatePreferences(Landroid/os/Bundle;Ljava/lang/String;)V", "const-string", 0, "insn/10", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/ui/AccountDetailsFragment;", "onResume()V", "const-string", 0, "insn/5", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/ui/AccountsFragment;", "registerGcmInGms()V", "const-string", 0, "insn/3", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/ui/AccountsFragment;", "updateSettings()V", "const-string", 0, "insn/6", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/ui/GameProfileFragment\$updateContent\$1;", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", "const-string", 0, "insn/63", "com.google", "app.revanced", true),
                Site("classes5.dex", "Lorg/microg/gms/ui/SelfCheckFragment;", "prepareSelfCheckList(Landroid/content/Context;Ljava/util/List;)V", "const-string", 0, "insn/2", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/wallet/activity/UtilsKt;", "createClientTokenInfo1(Landroid/content/Context;Lorg/microg/gms/deviceinfo/DeviceEnvInfo;Ljava/lang/String;Z)Lorg/microg/vending/billing/proto/ClientToken\$Info1;", "const-string", 0, "insn/132", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/microg/gms/wallet/activity/UtilsKt;", "getBasicSupportedFeatures(Landroid/content/Context;)Ljava/util/List;", "const-string", 0, "insn/10", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/wallet/activity/WidgetResultIntentBuilder;", "buildSuccessIntent(Lorg/microg/vending/billing/proto/FinishActionParams;)Landroid/content/Intent;", "const-string", 0, "insn/29", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/gms/wearable/NodeDatabaseHelper;", "getDataItemsForDataHolderByHostAndPath(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;", "const-string", 0, "insn/11", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/gms/wearable/NodeDatabaseHelper;", "getDataItemsForDataHolderByHostAndPath(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;", "const-string", 1, "insn/30", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/gms/wearable/WearableImpl;", "sendMessageReceived(Ljava/lang/String;Lcom/google/android/gms/wearable/internal/MessageEventParcelable;)V", "const-string", 0, "insn/18", "/", "/", false),
                Site("classes5.dex", "Lorg/microg/mlkit/vision/documentscanner/DocumentScanningActivity;", "buildResult()Landroid/content/Intent;", "const-string", 0, "insn/5", ".fileprovider", ".fileprovider", false),
                Site("classes5.dex", "Lorg/microg/mlkit/vision/documentscanner/DocumentScanningActivity;", "buildResult()Landroid/content/Intent;", "constructed", 0, "insn/7", "com.google.android.gms.fileprovider", "app.revanced.android.gms.fileprovider", true),
                Site("classes5.dex", "Lorg/microg/tools/selfcheck/InstalledPackagesChecks;", "doChecks(Landroid/content/Context;Lorg/microg/tools/selfcheck/SelfCheckGroup\$ResultCollector;)V", "const-string", 0, "insn/22", "com.google.android.gsf", "com.google.android.gsf", false),
                Site("classes5.dex", "Lorg/microg/tools/selfcheck/InstalledPackagesChecks;", "doChecks(Landroid/content/Context;Lorg/microg/tools/selfcheck/SelfCheckGroup\$ResultCollector;)V", "const-string", 0, "insn/3", "com.google.android.gms", "app.revanced.android.gms", true),
                Site("classes5.dex", "Lorg/microg/tools/selfcheck/RomSpoofSignatureChecks;", "addSystemSpoofsSignature(Landroid/content/Context;Lorg/microg/tools/selfcheck/SelfCheckGroup\$ResultCollector;)Z", "const-string", 0, "insn/17", "com.google.android.gms", "com.google.android.gms", false),
                Site("classes5.dex", "Lorg/opencv/android/Utils;", "exportResource(Landroid/content/Context;ILjava/lang/String;)Ljava/lang/String;", "const-string", 0, "insn/4", "/", "/", false),
            )
        }

    /** The count domain: 114 case-sensitive values. */
    val DOMAIN: Set<String> =
        frozenSet(
            ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            ".fileprovider",
            ".microg.exposure.export",
            ".microg.location.export",
            ".microg.profile",
            ".microg.settings",
            "/",
            "/main",
            "/override",
            "/prefix",
            "GmsMultiConKeeper",
            "app.revanced",
            "app.revanced.",
            "app.revanced.android.c2dm.permission.RECEIVE",
            "app.revanced.android.c2dm.permission.SEND",
            "app.revanced.android.gms",
            "app.revanced.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            "app.revanced.android.gms.androidx-startup",
            "app.revanced.android.gms.auth.accounts",
            "app.revanced.android.gms.auth.api.phone.permission.SEND",
            "app.revanced.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
            "app.revanced.android.gms.chimera",
            "app.revanced.android.gms.fileprovider",
            "app.revanced.android.gms.fonts",
            "app.revanced.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
            "app.revanced.android.gms.microg.exposure.export",
            "app.revanced.android.gms.microg.location.export",
            "app.revanced.android.gms.microg.profile",
            "app.revanced.android.gms.microg.settings",
            "app.revanced.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK",
            "app.revanced.android.gms.permission.ACTIVITY_RECOGNITION",
            "app.revanced.android.gms.permission.AD_ID",
            "app.revanced.android.gms.permission.AD_ID_NOTIFICATION",
            "app.revanced.android.gms.permission.CAR_FUEL",
            "app.revanced.android.gms.permission.CAR_INFORMATION",
            "app.revanced.android.gms.permission.CAR_MILEAGE",
            "app.revanced.android.gms.permission.CAR_SPEED",
            "app.revanced.android.gms.permission.CAR_VENDOR_EXTENSION",
            "app.revanced.android.gms.permission.READ_SETTINGS",
            "app.revanced.android.gms.permission.WRITE_SETTINGS",
            "app.revanced.android.gms.phenotype",
            "app.revanced.android.googleapps.permission.GOOGLE_AUTH",
            "app.revanced.android.googleapps.permission.GOOGLE_AUTH.",
            "app.revanced.android.googleapps.permission.GOOGLE_AUTH.cp",
            "app.revanced.android.googleapps.permission.GOOGLE_AUTH.local",
            "app.revanced.android.googleapps.permission.GOOGLE_AUTH.mail",
            "app.revanced.android.googleapps.permission.GOOGLE_AUTH.writely",
            "app.revanced.android.gsf.gservices",
            "app.revanced.android.gsf.subscribedfeeds",
            "app.revanced.android.gtalkservice.permission.GTALK_SERVICE",
            "app.revanced.android.providers.gsf.permission.READ_GSERVICES",
            "app.revanced.gms.EXTENDED_ACCESS",
            "app.revanced.gms.PROVISION",
            "app.revanced.gms.STATUS_BROADCAST",
            "app.revanced.settings",
            "app.revanced.unstable",
            "app.revanced.work",
            "com.google",
            "com.google.",
            "com.google.android.c2dm.permission.RECEIVE",
            "com.google.android.c2dm.permission.SEND",
            "com.google.android.gms",
            "com.google.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            "com.google.android.gms.androidx-startup",
            "com.google.android.gms.auth.accounts",
            "com.google.android.gms.auth.api.phone.permission.SEND",
            "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
            "com.google.android.gms.chimera",
            "com.google.android.gms.fileprovider",
            "com.google.android.gms.fonts",
            "com.google.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
            "com.google.android.gms.microg.exposure.export",
            "com.google.android.gms.microg.location.export",
            "com.google.android.gms.microg.profile",
            "com.google.android.gms.microg.settings",
            "com.google.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK",
            "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
            "com.google.android.gms.permission.AD_ID",
            "com.google.android.gms.permission.AD_ID_NOTIFICATION",
            "com.google.android.gms.permission.CAR_FUEL",
            "com.google.android.gms.permission.CAR_INFORMATION",
            "com.google.android.gms.permission.CAR_MILEAGE",
            "com.google.android.gms.permission.CAR_SPEED",
            "com.google.android.gms.permission.CAR_VENDOR_EXTENSION",
            "com.google.android.gms.permission.READ_SETTINGS",
            "com.google.android.gms.permission.WRITE_SETTINGS",
            "com.google.android.gms.phenotype",
            "com.google.android.gms.unstable",
            "com.google.android.googleapps.permission.GOOGLE_AUTH",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
            "com.google.android.gsf",
            "com.google.android.gsf.gservices",
            "com.google.android.gtalkservice.permission.GTALK_SERVICE",
            "com.google.android.providers.gsf.permission.READ_GSERVICES",
            "com.google.settings",
            "com.google.work",
            "content://app.revanced.android.gsf.gservices",
            "content://app.revanced.android.gsf.gservices/",
            "content://app.revanced.android.gsf.gservices/main",
            "content://app.revanced.android.gsf.gservices/override",
            "content://com.google.android.gsf.gservices",
            "content://com.google.android.gsf.gservices/",
            "content://com.google.android.gsf.gservices/main",
            "content://com.google.android.gsf.gservices/override",
            "org.microg.gms",
            "org.microg.gms.EXTENDED_ACCESS",
            "org.microg.gms.PROVISION",
            "org.microg.gms.STATUS_BROADCAST",
            "org.microg.gms.settings:source-package",
            "subscribedfeeds",
        )

    /** The nonzero physical before counts by logical source DEX, kind and value. Every other physical count is zero. */
    val BEFORE_COUNTS: Map<String, Int> by
        PerVersion {
            frozenCounts(
                countKey("classes.dex", "const-string", ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION") to 1,
                countKey("classes.dex", "const-string", ".microg.exposure.export") to 1,
                countKey("classes.dex", "const-string", "/") to 12,
                countKey("classes.dex", "const-string", "GmsMultiConKeeper") to 10,
                countKey("classes.dex", "const-string", "com.google") to 3,
                countKey("classes.dex", "const-string", "com.google.android.gms") to 10,
                countKey("classes.dex", "const-string", "org.microg.gms") to 1,
                countKey("classes.dex", "const-string", "org.microg.gms.EXTENDED_ACCESS") to 2,
                countKey("classes.dex", "static-value", ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION") to 1,
                countKey("classes.dex", "static-value", "GmsMultiConKeeper") to 1,
                countKey("classes.dex", "static-value", "com.google.android.gms") to 2,
                countKey("classes2.dex", "const-string", "/") to 5,
                countKey("classes3.dex", "const-string", "/") to 25,
                countKey("classes3.dex", "const-string", "com.google") to 13,
                countKey("classes3.dex", "const-string", "com.google.android.gms") to since19(7, 10),
                *added19(
                    countKey("classes3.dex", "const-string", "com.google.android.gms.permission.ACTIVITY_RECOGNITION") to 1,
                    countKey("classes3.dex", "static-value", "com.google.android.gms.permission.ACTIVITY_RECOGNITION") to 1,
                ),
                countKey("classes3.dex", "static-value", "/") to 1,
                countKey("classes3.dex", "static-value", "com.google.android.gms") to 1,
                countKey("classes3.dex", "static-value", "com.google.android.gms.auth.api.phone.permission.SEND") to 1,
                countKey("classes4.dex", "const-string", "/") to 6,
                countKey("classes4.dex", "const-string", "com.google.android.gms") to 1,
                countKey("classes5.dex", "annotation", "com.google.android.gms") to 2,
                countKey("classes5.dex", "const-string", ".fileprovider") to 2,
                countKey("classes5.dex", "const-string", ".microg.location.export") to 1,
                countKey("classes5.dex", "const-string", ".microg.profile") to 1,
                countKey("classes5.dex", "const-string", ".microg.settings") to 1,
                countKey("classes5.dex", "const-string", "/") to 27,
                countKey("classes5.dex", "const-string", "com.google") to 48,
                countKey("classes5.dex", "const-string", "com.google.") to 2,
                countKey("classes5.dex", "const-string", "com.google.android.gms") to 62,
                countKey("classes5.dex", "const-string", "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE") to 1,
                countKey("classes5.dex", "const-string", "com.google.android.gms.permission.AD_ID") to 1,
                countKey("classes5.dex", "const-string", "com.google.android.googleapps.permission.GOOGLE_AUTH.") to 1,
                countKey("classes5.dex", "const-string", "com.google.android.gsf") to 2,
                countKey("classes5.dex", "const-string", "com.google.android.providers.gsf.permission.READ_GSERVICES") to 1,
                countKey("classes5.dex", "const-string", "com.google.work") to 3,
                countKey("classes5.dex", "const-string", "content://com.google.android.gsf.gservices") to 1,
                countKey("classes5.dex", "const-string", "content://com.google.android.gsf.gservices/") to 1,
                countKey("classes5.dex", "const-string", "content://com.google.android.gsf.gservices/main") to 1,
                countKey("classes5.dex", "const-string", "content://com.google.android.gsf.gservices/override") to 1,
                countKey("classes5.dex", "const-string", "org.microg.gms.settings:source-package") to 1,
                countKey("classes5.dex", "static-value", "com.google") to 1,
                countKey("classes5.dex", "static-value", "com.google.android.c2dm.permission.RECEIVE") to 1,
                countKey("classes5.dex", "static-value", "com.google.android.c2dm.permission.SEND") to 1,
                countKey("classes5.dex", "static-value", "com.google.android.gms") to 1,
                countKey("classes5.dex", "static-value", "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE") to 1,
                countKey("classes5.dex", "static-value", "com.google.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK") to 1,
                countKey("classes5.dex", "static-value", "com.google.android.googleapps.permission.GOOGLE_AUTH.") to 1,
                countKey("classes5.dex", "static-value", "com.google.android.gsf") to 1,
                countKey("classes5.dex", "static-value", "com.google.android.gtalkservice.permission.GTALK_SERVICE") to 1,
                countKey("classes5.dex", "static-value", "com.google.work") to 1,
                countKey("classes5.dex", "static-value", "org.microg.gms") to 1,
                countKey("classes5.dex", "static-value", "org.microg.gms.settings:source-package") to 1,
            )
        }

    /** The logical source DEX of every class that holds a domain value on the input (182 classes in 0.3.18, 186 in 0.3.19). */
    val CLASS_DEX: Map<String, String> by
        PerVersion {
            frozenMap(
                listOf(
                    "Landroidx/appcompat/widget/SearchView;" to "classes2.dex",
                    "Landroidx/appcompat/widget/SuggestionsAdapter;" to "classes2.dex",
                    "Landroidx/camera/core/impl/utils/ExifData\$Builder;" to "classes2.dex",
                    "Landroidx/camera/core/impl/utils/LongRational;" to "classes2.dex",
                    "Landroidx/constraintlayout/motion/widget/MotionScene\$Transition;" to "classes3.dex",
                    "Landroidx/constraintlayout/motion/widget/MotionScene;" to "classes3.dex",
                    "Landroidx/constraintlayout/solver/LinearSystem;" to "classes3.dex",
                    "Landroidx/constraintlayout/solver/widgets/analyzer/DependencyGraph;" to "classes3.dex",
                    "Landroidx/constraintlayout/widget/ConstraintLayout;" to "classes3.dex",
                    "Landroidx/constraintlayout/widget/ConstraintLayoutStates;" to "classes3.dex",
                    "Landroidx/core/content/ContextCompat;" to "classes.dex",
                    "Landroidx/core/content/FileProvider\$SimplePathStrategy;" to "classes3.dex",
                    "Landroidx/core/content/FileProvider;" to "classes3.dex",
                    "Landroidx/core/content/MimeTypeFilter;" to "classes3.dex",
                    "Landroidx/core/content/pm/ShortcutInfoCompat\$Builder;" to "classes3.dex",
                    "Landroidx/core/graphics/drawable/IconCompat;" to "classes3.dex",
                    "Landroidx/credentials/exceptions/publickeycredential/DomExceptionUtils;" to "classes3.dex",
                    "Landroidx/exifinterface/media/ExifInterface\$Rational;" to "classes3.dex",
                    "Landroidx/exifinterface/media/ExifInterface;" to "classes3.dex",
                    "Landroidx/navigation/NavDeepLink\$MimeType;" to "classes3.dex",
                    "Landroidx/webkit/WebViewAssetLoader\$PathMatcher;" to "classes3.dex",
                    "Landroidx/webkit/internal/AssetHelper;" to "classes3.dex",
                    "Lcoil/fetch/AssetUriFetcher;" to "classes3.dex",
                    "Lcom/google/android/gms/BuildConfig;" to "classes3.dex",
                    "Lcom/google/android/gms/auth/AccountChangeEventsRequest;" to "classes3.dex",
                    "Lcom/google/android/gms/auth/api/phone/SmsRetriever;" to "classes3.dex",
                    "Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;" to "classes3.dex",
                    "Lcom/google/android/gms/auth/api/signin/GoogleSignInOptions\$Builder;" to "classes3.dex",
                    "Lcom/google/android/gms/auth/api/signin/GoogleSignInOptions;" to "classes3.dex",
                    "Lcom/google/android/gms/auth/firstparty/dataservice/AccountRecoveryGuidanceRequest;" to "classes3.dex",
                    "Lcom/google/android/gms/auth/firstparty/dataservice/AccountRemovalRequest;" to "classes3.dex",
                    "Lcom/google/android/gms/cast/CastMediaControlIntent;" to "classes3.dex",
                    "Lcom/google/android/gms/chimera/DynamiteContextFactory;" to "classes.dex",
                    "Lcom/google/android/gms/chimera/DynamiteModuleInitializer;" to "classes3.dex",
                    "Lcom/google/android/gms/common/GoogleApiAvailability;" to "classes.dex",
                    "Lcom/google/android/gms/common/GooglePlayServicesUtil;" to "classes.dex",
                    "Lcom/google/android/gms/common/api/GoogleApiClient\$Builder;" to "classes.dex",
                    "Lcom/google/android/gms/common/internal/ClientSettings;" to "classes.dex",
                    "Lcom/google/android/gms/family/v2/manage/FamilyExtensionsKt\$requestOauthToken\$authResponse\$1;" to "classes3.dex",
                    "Lcom/google/android/gms/family/v2/manage/FamilyExtensionsKt;" to "classes3.dex",
                    "Lcom/google/android/gms/family/v2/manage/fragment/FamilyDeleteFragment;" to "classes3.dex",
                    "Lcom/google/android/gms/fitness/data/Application;" to "classes3.dex",
                    "Lcom/google/android/gms/fitness/data/DataSource\$Builder;" to "classes3.dex",
                    *added19(
                        "Lcom/google/android/gms/fitness/service/FitnessStepRecorderKt;" to "classes3.dex",
                        "Lcom/google/android/gms/fitness/service/StepCountDeltasKt;" to "classes3.dex",
                        "Lcom/google/android/gms/fitness/service/history/FitHistoryBrokerImpl;" to "classes3.dex",
                    ),
                    "Lcom/google/android/gms/framework/tracing/wrapper/TracingIntentService\$1;" to "classes.dex",
                    "Lcom/google/android/gms/location/LocationRequest;" to "classes.dex",
                    "Lcom/google/android/gms/locationsharingreporter/service/LocationSharingReporterExtensionsKt;" to "classes3.dex",
                    "Lcom/google/android/gms/locationsharingreporter/service/settings/LocationSharingSettingsActivity;" to "classes3.dex",
                    "Lcom/google/android/gms/maps/auth/ApiTokenServiceImpl;" to "classes.dex",
                    "Lcom/google/android/gms/org/conscrypt/NativeSslSession;" to "classes.dex",
                    "Lcom/google/android/gms/semanticlocationhistory/ExtensionsKt;" to "classes3.dex",
                    "Lcom/google/android/gms/semanticlocationhistory/db/backup/OdlhBackupService;" to "classes3.dex",
                    "Lcom/google/android/gms/wearable/WearableListenerService\$Listener;" to "classes3.dex",
                    "Lcom/google/android/gms/wearable/internal/PutDataRequest;" to "classes3.dex",
                    "Lcom/google/common/collect/Cut\$AboveValue;" to "classes4.dex",
                    "Lcom/google/common/collect/Cut\$BelowValue;" to "classes4.dex",
                    "Lcom/google/common/io/Files;" to "classes4.dex",
                    "Lcom/google/common/reflect/ClassPath\$LocationInfo;" to "classes4.dex",
                    "Lcom/google/mlkit/vision/documentscanner/internal/GmsDocumentScanningDelegateActivity;" to "classes4.dex",
                    "Lcom/google/zxing/aztec/decoder/Decoder;" to "classes4.dex",
                    "Lcom/mapbox/mapboxsdk/style/expressions/Expression;" to "classes.dex",
                    "Lcom/upokecenter/cbor/JSONPointer;" to "classes4.dex",
                    "Lcom/upokecenter/numbers/ERational;" to "classes5.dex",
                    "Ljavax/jmdns/impl/DNSRecord;" to "classes5.dex",
                    "Ljavax/jmdns/impl/ServiceInfoImpl;" to "classes5.dex",
                    "Lkotlin/io/path/PathsKt__PathUtilsKt;" to "classes.dex",
                    "Lokhttp3/Cookie\$Builder;" to "classes.dex",
                    "Lokhttp3/Cookie\$Companion;" to "classes.dex",
                    "Lokhttp3/HttpUrl\$Builder;" to "classes.dex",
                    "Lokhttp3/internal/http2/Hpack;" to "classes.dex",
                    "Lokio/ZipFileSystem;" to "classes5.dex",
                    "Lokio/internal/-Path;" to "classes5.dex",
                    "Lokio/internal/ResourceFileSystem;" to "classes.dex",
                    "Lokio/internal/ZipFilesKt;" to "classes5.dex",
                    "Lorg/chromium/base/BuildInfo;" to "classes5.dex",
                    "Lorg/chromium/base/BundleUtils;" to "classes5.dex",
                    "Lorg/chromium/base/PiiElider;" to "classes5.dex",
                    "Lorg/chromium/base/TraceEvent\$ATrace;" to "classes5.dex",
                    "Lorg/chromium/net/MimeTypeFilter;" to "classes5.dex",
                    "Lorg/chromium/net/impl/CronetEngineBuilderImpl;" to "classes5.dex",
                    "Lorg/codehaus/jackson/Base64Variants;" to "classes5.dex",
                    "Lorg/codehaus/jackson/impl/JsonReadContext;" to "classes5.dex",
                    "Lorg/codehaus/jackson/impl/JsonWriteContext;" to "classes5.dex",
                    "Lorg/microg/address/Formatter;" to "classes5.dex",
                    BROKER to "classes.dex",
                    "Lorg/microg/gms/accountaction/ErrorResolverKt;" to "classes5.dex",
                    "Lorg/microg/gms/accountaction/UserInterventionComponentsKt;" to "classes5.dex",
                    "Lorg/microg/gms/accountsettings/ui/LoaderActivity;" to "classes5.dex",
                    "Lorg/microg/gms/accountsettings/ui/MainActivity;" to "classes5.dex",
                    "Lorg/microg/gms/accountsettings/ui/PicturePickerUtils;" to "classes5.dex",
                    "Lorg/microg/gms/accountsettings/ui/WebViewHelper\$openWebView\$2;" to "classes5.dex",
                    "Lorg/microg/gms/accountsettings/ui/WebViewHelper;" to "classes5.dex",
                    "Lorg/microg/gms/ads/identifier/AdvertisingIdConfiguration;" to "classes5.dex",
                    "Lorg/microg/gms/appinivite/utils/DynamicLinkUtils;" to "classes5.dex",
                    "Lorg/microg/gms/appinivite/utils/ProtobufPostRequest;" to "classes5.dex",
                    "Lorg/microg/gms/auth/AccountContentProvider;" to "classes5.dex",
                    "Lorg/microg/gms/auth/AskPermissionActivity;" to "classes5.dex",
                    "Lorg/microg/gms/auth/AuthConstants;" to "classes5.dex",
                    "Lorg/microg/gms/auth/AuthManager;" to "classes5.dex",
                    "Lorg/microg/gms/auth/AuthManagerServiceImpl;" to "classes5.dex",
                    "Lorg/microg/gms/auth/AuthRequest;" to "classes5.dex",
                    "Lorg/microg/gms/auth/appcert/AppCertManager\$fetchDeviceKey\$2\$1;" to "classes5.dex",
                    "Lorg/microg/gms/auth/appcert/AppCertManager;" to "classes5.dex",
                    "Lorg/microg/gms/auth/capabilities/AccountStateClient;" to "classes5.dex",
                    "Lorg/microg/gms/auth/credentials/identity/AuthorizationServiceImpl\$clearToken\$1;" to "classes5.dex",
                    "Lorg/microg/gms/auth/credentials/identity/AuthorizationServiceImpl;" to "classes5.dex",
                    "Lorg/microg/gms/auth/credentials/provider/GoogleIdService;" to "classes5.dex",
                    "Lorg/microg/gms/auth/folsom/ExtensionsKt;" to "classes5.dex",
                    "Lorg/microg/gms/auth/folsom/ui/FolsomWebViewHelper;" to "classes5.dex",
                    "Lorg/microg/gms/auth/gcm/GcmReceiverService;" to "classes5.dex",
                    "Lorg/microg/gms/auth/login/LoginActivity\$1;" to "classes5.dex",
                    "Lorg/microg/gms/auth/login/LoginActivity;" to "classes5.dex",
                    "Lorg/microg/gms/auth/loginservice/AccountAuthenticator;" to "classes5.dex",
                    "Lorg/microg/gms/auth/phone/SmsRetrieverCore;" to "classes5.dex",
                    "Lorg/microg/gms/auth/signin/AssistedSignInActivity;" to "classes5.dex",
                    "Lorg/microg/gms/auth/signin/AssistedSignInFragment;" to "classes5.dex",
                    "Lorg/microg/gms/auth/signin/AuthSignInActivity;" to "classes5.dex",
                    "Lorg/microg/gms/auth/signin/SignInConfigurationService;" to "classes5.dex",
                    "Lorg/microg/gms/auth/workaccount/WorkAccountServiceImpl;" to "classes5.dex",
                    "Lorg/microg/gms/checkin/CheckinManager;" to "classes5.dex",
                    "Lorg/microg/gms/checkin/CheckinService;" to "classes5.dex",
                    "Lorg/microg/gms/common/AccountUtils;" to "classes5.dex",
                    "Lorg/microg/gms/common/Constants;" to "classes5.dex",
                    "Lorg/microg/gms/common/MultiConnectionKeeper\$Connection\$1;" to "classes.dex",
                    "Lorg/microg/gms/common/MultiConnectionKeeper\$Connection;" to "classes.dex",
                    "Lorg/microg/gms/common/MultiConnectionKeeper;" to "classes.dex",
                    "Lorg/microg/gms/common/PackageUtils;" to "classes.dex",
                    "Lorg/microg/gms/credential/CredentialManagerServiceImpl\$getCredentialManagerIntent\$1;" to "classes5.dex",
                    "Lorg/microg/gms/cryptauth/CryptAuthFlowKt;" to "classes5.dex",
                    "Lorg/microg/gms/cryptauth/CryptAuthRequestsKt\$cryptAuthQuery\$2;" to "classes5.dex",
                    "Lorg/microg/gms/cryptauth/CryptAuthRequestsKt;" to "classes5.dex",
                    "Lorg/microg/gms/deviceinfo/DeviceInfoCollectorKt;" to "classes5.dex",
                    "Lorg/microg/gms/fido/core/hybrid/ExtensionsKt;" to "classes5.dex",
                    "Lorg/microg/gms/findmydevice/RemotePayloadInterceptor;" to "classes5.dex",
                    "Lorg/microg/gms/findmydevice/gcm/GcmReceiverService\$uploadProcessSitrep\$oauthToken\$1;" to "classes5.dex",
                    "Lorg/microg/gms/findmydevice/gcm/GcmReceiverService;" to "classes5.dex",
                    "Lorg/microg/gms/games/ExtensionsKt\$registerForGames\$2;" to "classes5.dex",
                    "Lorg/microg/gms/games/ExtensionsKt;" to "classes5.dex",
                    "Lorg/microg/gms/games/FirstPartyGamesServiceKt;" to "classes5.dex",
                    "Lorg/microg/gms/games/GamesConfigurationService;" to "classes5.dex",
                    "Lorg/microg/gms/games/GamesConnectServiceImpl;" to "classes5.dex",
                    "Lorg/microg/gms/games/GamesService\$handleServiceRequest\$1;" to "classes5.dex",
                    "Lorg/microg/gms/games/GamesServiceImpl;" to "classes5.dex",
                    "Lorg/microg/gms/games/GamesStubService;" to "classes5.dex",
                    "Lorg/microg/gms/games/ui/GamesUiFragment;" to "classes5.dex",
                    *added19("Lorg/microg/gms/games/ui/InGameUiActivity;" to "classes5.dex"),
                    "Lorg/microg/gms/gcm/GcmConstants;" to "classes5.dex",
                    "Lorg/microg/gms/gcm/GcmInGmsService\$onStartCommand\$1;" to "classes5.dex",
                    "Lorg/microg/gms/gcm/GcmInGmsService\$registerGcmInGms\$regId\$1;" to "classes5.dex",
                    "Lorg/microg/gms/gcm/GcmInGmsService;" to "classes5.dex",
                    "Lorg/microg/gms/gcm/McsService;" to "classes5.dex",
                    "Lorg/microg/gms/gcm/registeration/ChimeGmsRegistrationHelper;" to "classes5.dex",
                    "Lorg/microg/gms/gservices/GServices;" to "classes5.dex",
                    "Lorg/microg/gms/gservices/GServicesProvider;" to "classes5.dex",
                    "Lorg/microg/gms/icing/SearchCorporaImpl;" to "classes5.dex",
                    "Lorg/microg/gms/inappreach/InAppReachServiceImplKt;" to "classes5.dex",
                    "Lorg/microg/gms/location/network/LocationDatabase;" to "classes5.dex",
                    "Lorg/microg/gms/location/reporting/ExtensionsKt;" to "classes5.dex",
                    "Lorg/microg/gms/location/reporting/ReportingApiSettingsKt;" to "classes5.dex",
                    "Lorg/microg/gms/location/reporting/ReportingServiceInstance;" to "classes5.dex",
                    "Lorg/microg/gms/maps/mapbox/utils/MapContext;" to "classes.dex",
                    "Lorg/microg/gms/maps/mapbox/utils/MultiArchLoader;" to "classes.dex",
                    "Lorg/microg/gms/nearby/exposurenotification/ConstantsKt;" to "classes5.dex",
                    "Lorg/microg/gms/nearby/exposurenotification/ExposureDatabase\$Companion;" to "classes.dex",
                    "Lorg/microg/gms/people/PeopleManager;" to "classes5.dex",
                    "Lorg/microg/gms/people/PeopleServiceImpl;" to "classes5.dex",
                    "Lorg/microg/gms/profile/ProfileManager;" to "classes5.dex",
                    "Lorg/microg/gms/recaptcha/RecaptchaDeepLinkActivity;" to "classes5.dex",
                    "Lorg/microg/gms/recaptcha/modac/DefaultRecaptchaClientWorkflow;" to "classes5.dex",
                    "Lorg/microg/gms/recaptcha/modac/RecaptchaQrVerifier;" to "classes5.dex",
                    "Lorg/microg/gms/settings/SettingsContract;" to "classes5.dex",
                    "Lorg/microg/gms/settings/SettingsProvider;" to "classes5.dex",
                    "Lorg/microg/gms/ui/AccountDetailsFragment;" to "classes5.dex",
                    "Lorg/microg/gms/ui/AccountsFragment;" to "classes5.dex",
                    "Lorg/microg/gms/ui/GameProfileFragment\$updateContent\$1;" to "classes5.dex",
                    "Lorg/microg/gms/ui/SelfCheckFragment;" to "classes5.dex",
                    "Lorg/microg/gms/wallet/activity/UtilsKt;" to "classes5.dex",
                    "Lorg/microg/gms/wallet/activity/WidgetResultIntentBuilder;" to "classes5.dex",
                    "Lorg/microg/gms/wearable/NodeDatabaseHelper;" to "classes5.dex",
                    "Lorg/microg/gms/wearable/WearableImpl;" to "classes5.dex",
                    "Lorg/microg/mlkit/vision/documentscanner/DocumentScanningActivity;" to "classes5.dex",
                    "Lorg/microg/tools/selfcheck/InstalledPackagesChecks;" to "classes5.dex",
                    "Lorg/microg/tools/selfcheck/RomSpoofSignatureChecks;" to "classes5.dex",
                    "Lorg/opencv/android/Utils;" to "classes5.dex",
                ),
            )
        }
}
