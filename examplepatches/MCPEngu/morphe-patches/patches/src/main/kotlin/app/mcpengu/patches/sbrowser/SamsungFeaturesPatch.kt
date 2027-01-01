package app.mcpengu.patches.sbrowser

import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element

private const val ORIGINAL_PACKAGE = "com.sec.android.app.sbrowser"
private const val LEGACY_INTERNAL_ACCOUNT_TYPE = "com.internet.app.signin"
private const val UNCLONED_INTERNAL_ACCOUNT_TYPE = "$ORIGINAL_PACKAGE.signin.ss"
private const val LEGACY_BROWSER_PERMISSION_PREFIX = "com.sec.android.app.browser.permission."
private const val LEGACY_SYNC_AUTHORITY_1 = "com.scloud.sync.SyncClientAuthority"
private const val LEGACY_SYNC_AUTHORITY_2 = "com.scloud.sync.SyncClientAuthority2"
private const val AUTHENTICATION_SERVICE =
    "com.sec.android.app.sbrowser.scloud.account.AuthenticationService"

private const val SAMSUNG_ACCOUNT_BRIDGE =
    "Lapp/mcpengu/extension/sbraccount/SamsungAccountBridge;"
private const val SAMSUNG_ACCOUNT_PROFILE_BRIDGE =
    "Lapp/mcpengu/extension/sbraccount/SamsungAccountProfileBridge;"
private const val SAMSUNG_CLOUD_RPC_BRIDGE =
    "Lapp/mcpengu/extension/sbraccount/SamsungCloudRpcBridge;"
private const val SAMSUNG_PASS_BRIDGE =
    "Lapp/mcpengu/extension/sbraccount/SamsungPassBridge;"
private const val PASSKEY_AUTHENTICATOR =
    "Lapp/mcpengu/extension/sbrpasskey/PasskeyAuthenticator;"
private const val PASSKEYS_PREF_ROW =
    "Lapp/mcpengu/extension/sbrpasskey/PasskeysPreferenceRow;"

private val manifestPermissionAttributes = listOf(
    "android:permission",
    "android:readPermission",
    "android:writePermission",
)

private val permissionTagNames = setOf(
    "permission",
    "permission-group",
    "permission-tree",
    "uses-permission",
    "uses-permission-sdk-23",
)

/**
 * Fixes manifest conflicts that cause "App not installed" when patching Samsung Internet without
 * the Clone patch (`-d "Clone Samsung Browser"`), and enables SBrowser's built-in
 * `com.internet.app.signin` account authenticator service in `AndroidManifest.xml`:
 *
 * 1. Scopes the 3 legacy un-namespaced permissions (`com.sec.android.app.browser.permission.HOMEPAGE`,
 *    `BROWSER_HEADERS`, `IMPORT_BOOKMARK`) to `com.sec.android.app.sbrowser.browser.permission.*`
 *    so they never collide with Samsung Internet Beta (`com.sec.android.app.sbrowser.beta`) or
 *    other Samsung browser packages (`INSTALL_FAILED_DUPLICATE_PERMISSION`).
 * 2. Scopes the 2 un-namespaced dummy scloud OEM provider authorities
 *    (`com.scloud.sync.SyncClientAuthority` and `com.scloud.sync.SyncClientAuthority2`) to
 *    `com.sec.android.app.sbrowser.com.scloud.sync.SyncClientAuthority*` so they never collide
 *    with other installed apps bundling `scloud-oem-lib` (`INSTALL_FAILED_CONFLICTING_PROVIDER`).
 * 3. Sets `android:enabled="true"` on `com.sec.android.app.sbrowser.scloud.account.AuthenticationService`
 *    so Android's `AccountManager` immediately recognizes the `com.internet.app.signin` authenticator.
 */
@Suppress("unused")
internal val fixSamsungManifestAndAccountServicePatch = resourcePatch(
    description =
        "Scopes un-namespaced manifest permissions and provider authorities for non-cloned installs " +
            "and enables the internal Samsung Account authenticator service.",
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        document("AndroidManifest.xml").use { document ->
            val allElements = document.getElementsByTagName("*")
            for (index in 0 until allElements.length) {
                val element = allElements.item(index) as Element
                manifestPermissionAttributes.forEach { attr ->
                    if (element.hasAttribute(attr)) {
                        val value = element.getAttribute(attr)
                        if (value.startsWith(LEGACY_BROWSER_PERMISSION_PREFIX)) {
                            element.setAttribute(
                                attr,
                                "$ORIGINAL_PACKAGE.browser.permission." +
                                    value.removePrefix(LEGACY_BROWSER_PERMISSION_PREFIX),
                            )
                        }
                    }
                }

                if (element.tagName in permissionTagNames && element.hasAttribute("android:name")) {
                    val value = element.getAttribute("android:name")
                    if (value.startsWith(LEGACY_BROWSER_PERMISSION_PREFIX)) {
                        element.setAttribute(
                            "android:name",
                            "$ORIGINAL_PACKAGE.browser.permission." +
                                value.removePrefix(LEGACY_BROWSER_PERMISSION_PREFIX),
                        )
                    }
                }

                if (element.hasAttribute("android:authorities")) {
                    val rewritten = element.getAttribute("android:authorities")
                        .split(';')
                        .map { authority ->
                            when (val trimmed = authority.trim()) {
                                LEGACY_SYNC_AUTHORITY_1, LEGACY_SYNC_AUTHORITY_2 ->
                                    "$ORIGINAL_PACKAGE.$trimmed"
                                else -> trimmed
                            }
                        }
                    element.setAttribute("android:authorities", rewritten.joinToString(";"))
                }

                if (element.tagName == "service" &&
                    element.getAttribute("android:name") == AUTHENTICATION_SERVICE
                ) {
                    element.setAttribute("android:enabled", "true")
                }
            }
        }

        // Scope the internal AccountAuthenticator & SyncAdapter accountType so it never collides
        // with stock Samsung Internet or Samsung Internet Beta ("com.internet.app.signin").
        // Leave res/n3l.xml (xml/sbrowsersyncadapter) untouched since it uses "com.osp.app.signin".
        listOf(
            "res/ZJY.xml",
            "res/xml/internet_authenticator.xml",
            "res/tIO.xml",
            "res/xml/sbrowsersyncadapterged.xml",
        ).forEach { path ->
            runCatching {
                document(path).use { document ->
                    val allElements = document.getElementsByTagName("*")
                    for (index in 0 until allElements.length) {
                        val element = allElements.item(index) as Element
                        if (element.getAttribute("android:accountType") == LEGACY_INTERNAL_ACCOUNT_TYPE) {
                            element.setAttribute("android:accountType", UNCLONED_INTERNAL_ACCOUNT_TYPE)
                        }
                    }
                }
            }
        }
    }
}

// --- DEX Fingerprints ---

private val isInternetAccountEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;",
    name = "isInternetAccountEnabled",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused", "UnusedProperty")
private val isSyncInternalizationEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;",
    name = "isSyncInternalizationEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private val isHideCutoutCameraTurnedOnFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;",
    name = "isHideCutoutCameraTurnedOn",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private val accountDataHelperInsertFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/scloud/account/AccountDataHelper;",
    name = "insertInternetAccount",
    returnType = "Z",
    parameters = listOf("Lcom/sec/android/app/sbrowser/scloud/account/InternetAccount;"),
)

private val accountDataHelperDeleteFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/scloud/account/AccountDataHelper;",
    name = "deleteInternetAccount",
    returnType = "V",
    parameters = listOf(),
)

private val isStandAloneSaAppInstalledFingerprint = Fingerprint(
    definingClass = "Lcom/osp/app/signin/sasdk/common/Util;",
    name = "isStandAloneSaAppInstalled",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private val canUseIotSaAppFingerprint = Fingerprint(
    definingClass = "Lcom/osp/app/signin/sasdk/common/Util;",
    name = "canUseIotSaApp",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private val isSamsungInternetPackageFingerprint = Fingerprint(
    definingClass = "Lcom/osp/app/signin/sasdk/browser/BrowserUtil;",
    name = "isSamsungInternetPackage",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private val urlManagerGetUrlForCommonServiceTypeFingerprint = Fingerprint(
    definingClass = "Lcom/osp/app/signin/sasdk/server/UrlManager\$OspVer20\$ChromeUrl;",
    name = "getUrlForCommonServiceType",
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/os/Bundle;",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

private val externalNavShouldOverrideInternalFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/externalnav/external_intents/ExternalNavigationHandler;",
    name = "shouldOverrideUrlLoadingInternal",
)

private val hasAccountFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountUtil;",
    name = "hasAccount",
    returnType = "Z",
    parameters = listOf(),
)

private val getSamsungAccountIdUtilFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountUtil;",
    name = "getSamsungAccountId",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

private val getSamsungAccountIdUtilsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/scloud/account/SamsungAccountUtils;",
    name = "getSamsungAccountId",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

private val getSamsungAccountProfileImageUrlFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountUtil;",
    name = "getSamsungAccountProfileImageUrl",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

private val getSamsungAccountProfileGivenNameFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountUtil;",
    name = "getSamsungAccountProfileGivenName",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

private val getSamsungAccountProfileFamilyNameFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountUtil;",
    name = "getSamsungAccountProfileFamilyName",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

private val profileButtonShouldShowFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/quickaccess/ui/page/SamsungAccountProfileButtonHelper;",
    name = "shouldShowAccountButton",
    returnType = "Z",
    parameters = listOf(),
)

private val profileButtonUpdateUrlFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/quickaccess/ui/page/SamsungAccountProfileButtonHelper;",
    name = "updateSAProfileImageUrl",
    returnType = "V",
    parameters = listOf(),
)

private val sidePanelUpdateAccountProfileImageFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/main_view/side_panel/mobileweb/quick_access/SidePanelDeviceHeaderViewHolder;",
    name = "updateAccountProfileImage",
    returnType = "V",
    parameters = listOf(),
)

private val shouldVerifyEmailFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/scloud/account/SamsungAccountUtils;",
    name = "shouldVerifyEmail",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private val getAccessTokenFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountService;",
    name = "getAccessToken",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountService\$SAAccessTokenCallback;",
        "Z",
        "Ljava/lang/String;",
    ),
)

private val quickAccessOnClickAccountProfileFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/quickaccess/ui/viewmodel/QuickAccessPageViewModelImpl;",
    name = "onClickAccountProfile",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val quickAccessSecretOnClickAccountProfileFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/quickaccess/ui/viewmodel/QuickAccessPageSecretViewModelImpl;",
    name = "onClickAccountProfile",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val startAddSamsungAccountActivityFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/utils/WebAssistUtil;",
    name = "startAddSamsungAccountActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

private val startConfirmPasswordSamsungAccountActivityFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/utils/WebAssistUtil;",
    name = "startConfirmPasswordSamsungAccountActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

private val samsungAccountChangedOnReceiveFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/sync/SamsungAccountChangedReceiver;",
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
)

private val internetAccountStatusOnReceiveFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/scloud/account/InternetAccountStatusReceiver;",
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
)

// --- Samsung Cloud RPC & Record Sync Fingerprints ---

private val isRPCSettingNewApiSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SamsungCloudCapabilities;",
    name = "isRPCSettingNewApiSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val isRequestLocalSyncApiSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SamsungCloudCapabilities;",
    name = "isRequestLocalSyncApiSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val syncSettingGetContentSyncFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncSettingUIUtil;",
    name = "getContentSync",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

private val syncSettingShowSettingFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncSettingUIUtil;",
    name = "showSetting",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

private val syncSettingSwitchOnOffFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncSettingUIUtil;",
    name = "switchOnOff",
    returnType = "Z",
    parameters = listOf("Z"),
)

private val syncSettingRequestLocalSyncSingleFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncSettingUIUtil;",
    name = "requestLocalSync",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

private val syncSettingRequestLocalSyncListFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncSettingUIUtil;",
    name = "requestLocalSync",
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
)

private val syncSettingRequestLocalSyncUriListFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncSettingUIUtil;",
    name = "requestLocalSync",
    returnType = "V",
    parameters = listOf("Landroid/net/Uri;", "Ljava/util/ArrayList;"),
)

private val syncSettingRequestSyncFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncSettingUIUtil;",
    name = "requestSync",
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
)

private val sBrowserSyncAdapterProxyOnPerformSyncFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/scloud/sync/adapters/SBrowserSyncAdapterProxy;",
    name = "onPerformSync",
    returnType = "V",
    parameters = listOf(
        "Landroid/accounts/Account;",
        "Landroid/os/Bundle;",
        "Ljava/lang/String;",
        "Landroid/content/ContentProviderClient;",
        "Landroid/content/SyncResult;",
    ),
)

private val cloudSyncCreateSwitchesFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "createSyncItemSwitches",
    returnType = "V",
    parameters = listOf(),
)

private val cloudSyncSetEnableSwitchesFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "setEnableSyncItemSwitches",
    returnType = "V",
    parameters = listOf("Z"),
)

private val cloudSyncSetCheckedSwitchesFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "setCheckedSyncItemSwitches",
    returnType = "V",
    parameters = listOf("Z"),
)

private val cloudSyncRemoveSwitchesFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "removeSyncItemSwitches",
    returnType = "V",
    parameters = listOf(),
)

private val cloudSyncIsAllOffFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "isAllSyncSettingsOff",
    returnType = "Z",
    parameters = listOf(),
)

private val cloudSyncOnPreferenceChangeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "onPreferenceChange",
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;", "Ljava/lang/Object;"),
)

private val cloudSyncOnSyncNowClickFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "lambda\$onCreate\$1",
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;"),
)

private val cloudSyncSetSyncNowSummaryFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "setSyncNowSummary",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
)

private val cloudSyncOnSyncStatusChangedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "onSyncStatusChanged",
    returnType = "V",
    parameters = listOf("I"),
)

private val cloudSyncOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

private val cloudSyncSetLastSyncTimeSummaryFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/sync/ui/CloudSyncPreferenceFragment;",
    name = "setLastSyncTimeSyncNowSummary",
    returnType = "V",
    parameters = listOf("J"),
)

private val syncUtilGetSyncSuccessTimeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncUtil;",
    name = "getSyncSuccessTime",
    returnType = "J",
    parameters = listOf(),
)

private val samsungAccountServerApiSetAccountInfoFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/scloud/account/SamsungAccountServerAPI;",
    name = "setAccountInfo",
    returnType = "V",
    parameters = listOf(),
)

private val syncAccountUtilGetInternetAccountFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncAccountUtil;",
    name = "getInternetAccount",
    returnType = "Landroid/accounts/Account;",
    parameters = listOf(),
)

private val syncAccountUtilIsSignedInInternetAccountFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/SyncAccountUtil;",
    name = "isSignedInInternetAccount",
    returnType = "Z",
    parameters = listOf(),
)

private val internetAccountManagerGetSamsungAccountFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/account/InternetAccountManager;",
    name = "getSamsungAccount",
    returnType = "Landroid/accounts/Account;",
    parameters = listOf(),
)

private val internetAccountManagerGetSamsungAccountNameFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/account/InternetAccountManager;",
    name = "getSamsungAccountName",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

private val cloudSyncControllerIsSyncAutomaticallyEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/CloudSyncController;",
    name = "isSyncAutomaticallyEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private val cloudSyncControllerIsSyncableFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/CloudSyncController;",
    name = "isSyncable",
    returnType = "Z",
    parameters = listOf(),
)

private val cloudSyncControllerRequestSyncWithTriggerFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/CloudSyncController;",
    name = "requestSyncWithTrigger",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

private val noneRpcSettingUiManagerSwitchOnOffFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/sync/NoneRPCSettingUIManager;",
    name = "switchOnOff",
    returnType = "Z",
    parameters = listOf("Z"),
)

private val quickAccessSyncUtilsShouldShowSyncFromOtherDevicesFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/quickaccess/db/QuickAccessSyncUtils;",
    name = "shouldShowSyncFromOtherDevices",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;"),
)

private val samsungCloudDeviceGetDvcIdForInternalFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scloud/decorator/device/SamsungCloudDevice;",
    name = "getDvcIdForInternal",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;", "Z"),
)

private val tabSyncPhoneViewManualRefreshFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/tab_sync/TabSyncPhoneView;",
    name = "manualRefresh",
    returnType = "V",
    parameters = listOf(),
)

private val tabSyncPhoneViewInitializeUiFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/tab_sync/TabSyncPhoneView;",
    name = "initializeUI",
    returnType = "V",
)

private val quickAccessSyncFragmentOnViewCreatedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/quickaccess/ui/page/QuickAccessSyncFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

// --- Samsung Pass Native Autofill & Guard Fingerprints ---

private val checkAutofillServiceIsSPassFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/autofill/AutofillManagerWrapper;",
    name = "checkAutofillServiceIsSPass",
    returnType = "Z",
    parameters = listOf(),
)

private val terraceSetImportantForAutofillFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/Terrace;",
    name = "setImportantForAutofillForVirtualView",
    returnType = "V",
    parameters = listOf("Z"),
)

private val tinOnProvideAutofillVirtualStructureFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/content/browser/TinContentViewWithAutofill;",
    name = "onProvideAutofillVirtualStructure",
    returnType = "V",
    parameters = listOf("Landroid/view/ViewStructure;", "I"),
)

private val tinAutofillFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/content/browser/TinContentViewWithAutofill;",
    name = "autofill",
    returnType = "V",
    parameters = listOf("Landroid/util/SparseArray;"),
)

private val spassStoreFillMatchingLoginsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/password/SamsungPassPasswordStore;",
    name = "fillMatchingLogins",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/sec/terrace/services/autofill/password/mojom/TerraceFormDigest;",
        "Lcom/sec/terrace/services/autofill/password/mojom/TerracePasswordStore\$FillMatchingLogins_Response;",
    ),
)

private val spassStoreAddLoginFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/password/SamsungPassPasswordStore;",
    name = "addLogin",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/services/autofill/password/mojom/TerracePasswordForm;",
        "Lcom/sec/terrace/services/autofill/password/mojom/TerracePasswordStore\$AddLogin_Response;",
    ),
)

private val spassStoreUpdateLoginFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/password/SamsungPassPasswordStore;",
    name = "updateLogin",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/services/autofill/password/mojom/TerracePasswordForm;",
        "Lcom/sec/terrace/services/autofill/password/mojom/TerracePasswordStore\$UpdateLogin_Response;",
    ),
)

private val spassStoreHasLoginFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/password/SamsungPassPasswordStore;",
    name = "hasLogin",
    returnType = "Z",
    parameters = listOf(),
)

private val spassWebDataGetProfilesFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/personal_data/SamsungPassWebData;",
    name = "getAutofillProfiles",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/services/autofill/mojom/TerraceAutofillProfileBackend\$GetAutofillProfiles_Response;",
    ),
)

private val spassWebDataGetCardsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/personal_data/SamsungPassWebData;",
    name = "getCreditCards",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/services/autofill/mojom/TerraceCreditCardBackend\$GetCreditCards_Response;",
    ),
)

private val spassWebDataAddProfileFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/personal_data/SamsungPassWebData;",
    name = "addAutofillProfile",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/services/autofill/mojom/TerraceAutofillProfile;",
        "Lcom/sec/terrace/services/autofill/mojom/TerraceAutofillProfileBackend\$AddAutofillProfile_Response;",
    ),
)

private val spassWebDataAddCardFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/personal_data/SamsungPassWebData;",
    name = "addCreditCard",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/services/autofill/mojom/TerraceCreditCard;",
    ),
)

private val spassWebDataMigrateFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/personal_data/SamsungPassWebData;",
    name = "addPersonalDataWithOneTransaction",
    returnType = "V",
    parameters = listOf(
        "[Lcom/sec/terrace/services/autofill/mojom/TerraceAutofillProfile;",
        "[Lcom/sec/terrace/services/autofill/mojom/TerraceCreditCard;",
    ),
)

private val autofillStorageTurnOnSPassFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/autofill/AutofillFormsStorageFragment;",
    name = "lambda\$makeTurnOnSamsungPassSyncDialog\$1",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/android/app/sbrowser/autofill/personal_data/DataMigrationService;",
        "Lcom/sec/android/app/sbrowser/autofill/password/NameAndPasswordMigration;",
        "Landroid/content/DialogInterface;",
        "I",
    ),
)

private val launchSamsungPassFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/samsungpass/SamsungPass;",
    name = "launchSamsungPass",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/sec/android/app/sbrowser/samsungpass/SamsungPass\$LaunchMode;",
    ),
)

private val samsungPassIsPersonalDataSyncAvailableFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/samsungpass/SamsungPass;",
    name = "isPersonalDataSyncAvailable",
    returnType = "Z",
    parameters = listOf(),
)

private val samsungPassOnNativeInitSuccessFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/samsungpass/SamsungPass;",
    name = "onNativeInitializationSuccess",
    returnType = "V",
    parameters = listOf(),
)

private val samsungPassSdkOnResumeCheckFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/samsungpass/SamsungPassSdkAdapter;",
    name = "lambda\$onResume\$4",
    returnType = "V",
    parameters = listOf(),
)

private val samsungPassServiceIsActivatedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/samsungpass/SamsungPassService;",
    name = "isActivated",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/services/samsungpass/mojom/TerraceSamsungPassService\$IsActivated_Response;",
    ),
)

private val samsungPassServiceResetSyncFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/samsungpass/SamsungPassService;",
    name = "resetPersonalDataSyncSet",
    returnType = "V",
    parameters = listOf(),
)

private val passwordDiffIsDeviceVirtualViewSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/password/PasswordDifferenceCheckerImpl;",
    name = "isDeviceVirtualViewSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val autofillProviderCheckSPassFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/autofill/AutofillProvider;",
    name = "checkAutofillServiceIsSPass",
    returnType = "Z",
    parameters = listOf(),
)

private val autofillProviderOnFormSubmittedFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/autofill/AutofillProvider;",
    name = "onFormSubmitted",
    returnType = "V",
    parameters = listOf("I"),
)

private val autofillPrefTurnOnSPassFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/autofill/AutofillFormsPreferenceFragment;",
    name = "lambda\$makeTurnOnSamsungPassSyncDialog\$8",
    returnType = "V",
    parameters = listOf("Landroid/content/DialogInterface;", "I"),
)

private val autofillStorageResetSyncFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/autofill/AutofillFormsStorageFragment;",
    name = "lambda\$resetPersonalDataSync\$2",
    returnType = "V",
    parameters = listOf("Landroid/content/DialogInterface;", "I"),
)

private val spassStoreIsPasswordDifferentFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/password/SamsungPassPasswordStore;",
    name = "isPasswordDifferent",
    returnType = "Z",
    parameters = listOf("Lcom/sec/terrace/services/autofill/password/mojom/TerracePasswordForm;"),
)

private val spassWebDataGetEncryptedCardFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/personal_data/SamsungPassWebData;",
    name = "getEncryptedCardNumber",
    returnType = "[B",
    parameters = listOf("Ljava/lang/String;"),
)

private val spassWebDataUpdateProfileFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/personal_data/SamsungPassWebData;",
    name = "updateAutofillProfile",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/services/autofill/mojom/TerraceAutofillProfile;",
        "Lcom/sec/terrace/services/autofill/mojom/TerraceAutofillProfileBackend\$UpdateAutofillProfile_Response;",
    ),
)

private val spassWebDataUpdateCardFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/personal_data/SamsungPassWebData;",
    name = "updateCreditCard",
    returnType = "V",
    parameters = listOf("Lcom/sec/terrace/services/autofill/mojom/TerraceCreditCard;"),
)

private val spassOtpFillMatchingLoginsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/otp/SamsungPassOtpStore;",
    name = "fillOtpMatchingLogins",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/services/autofill/otp/mojom/TerraceOtpFormDigest;",
        "Lcom/sec/terrace/services/autofill/otp/mojom/TerraceOtpStore\$FillOtpMatchingLogins_Response;",
    ),
)

private val spassOtpGetForUserFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/otp/SamsungPassOtpStore;",
    name = "getOtpForUser",
    returnType = "Ljava/lang/String;",
    parameters = listOf("I"),
)

private val spassDataSyncerStartFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/autofill/personal_data/SamsungPassDataSyncer;",
    name = "start",
    returnType = "V",
    parameters = listOf(),
)

private val gmsCoreIsWebAuthnSupportedFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/GmsCoreUtils;",
    name = "isWebauthnSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val credManGetSupportFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/cred_man/CredManSupportProvider;",
    name = "getCredManSupport",
    returnType = "I",
    parameters = listOf(),
)

private val fido2ArePlayServicesAvailableFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/Fido2ApiCallHelper;",
    name = "arePlayServicesAvailable",
    returnType = "Z",
    parameters = listOf(),
)

private val fido2HandleMakeCredentialFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/Fido2CredentialRequest;",
    name = "handleMakeCredentialRequest",
    returnType = "V",
    parameters = listOf(
        "Lorg/chromium/blink/mojom/PublicKeyCredentialCreationOptions;",
        "Landroid/os/Bundle;",
        "Lorg/chromium/url/Origin;",
        "Lorg/chromium/url/Origin;",
        "Lorg/chromium/blink/mojom/PaymentOptions;",
    ),
)

private val credManStartMakeRequestFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/cred_man/CredManHelper;",
    name = "startMakeRequest",
    returnType = "I",
    parameters = listOf(
        "Lorg/chromium/blink/mojom/PublicKeyCredentialCreationOptions;",
        "Ljava/lang/String;",
        "[B",
        "[B",
    ),
)

private val credManStartGetRequestFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/cred_man/CredManHelper;",
    name = "startGetRequest",
    returnType = "I",
    parameters = listOf(
        "Lorg/chromium/blink/mojom/GetCredentialOptions;",
        "Ljava/lang/String;",
        "[B",
        "[B",
        "Z",
    ),
)

private val credManStartPrefetchRequestFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/cred_man/CredManHelper;",
    name = "startPrefetchRequest",
    returnType = "V",
    parameters = listOf(
        "Lorg/chromium/blink/mojom/GetCredentialOptions;",
        "Ljava/lang/String;",
        "[B",
        "[B",
        "Lorg/chromium/components/webauthn/Barrier;",
        "Ljava/lang/Runnable;",
        "Z",
    ),
)

private val credManMakeErrorFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/cred_man/CredManHelper\$1;",
    name = "onError",
    returnType = "V",
    parameters = listOf("Landroid/credentials/CreateCredentialException;"),
)

private val credManGetErrorFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/cred_man/CredManHelper\$3;",
    name = "onError",
    returnType = "V",
    parameters = listOf("Landroid/credentials/GetCredentialException;"),
)

private val credManPrefetchErrorFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/cred_man/CredManHelper\$2;",
    name = "onError",
    returnType = "V",
    parameters = listOf("Landroid/credentials/GetCredentialException;"),
)

private val credManPrefetchResultFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/cred_man/CredManHelper\$2;",
    name = "onResult",
    returnType = "V",
    parameters = listOf("Landroid/credentials/PrepareGetCredentialResponse;"),
)

private val identityCredHandleConditionalCreateFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/components/webauthn/IdentityCredentialsHelper;",
    name = "handleConditionalCreateRequest",
    returnType = "V",
    parameters = listOf(
        "Lorg/chromium/blink/mojom/PublicKeyCredentialCreationOptions;",
        "Ljava/lang/String;",
        "[B",
        "[B",
    ),
)

private val terraceIsWebAuthnPasskeyEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/prefs/TerracePrefServiceBridge;",
    name = "isWebAuthnPasskeyEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private val terraceIsCredManPasskeyEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/prefs/TerracePrefServiceBridge;",
    name = "isCredManPasskeyEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private val tinFido2GetBarrierModeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/webauth/TinFido2CredentialRequestWrapper;",
    name = "getBarrierMode",
    returnType = "I",
    parameters = listOf(),
)

private val personalDataOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/PersonalDataPreferenceFragment;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/sec/android/app/sbrowser/settings/FragmentCommonHelper;",
            name = "scrollToIfNeeded",
        ),
    ),
)

private val personalDataOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/PersonalDataPreferenceFragment;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

private val personalDataOnPreferenceClickFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/PersonalDataPreferenceFragment;",
    name = "onPreferenceClick",
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;"),
)

private val settingsIsBlockedFragmentFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/utils/SettingsUtils;",
    name = "isBlockedFragment",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

@Suppress("unused")
val samsungAccountSyncPatch = bytecodePatch(
    name = "Fix Samsung Account and Cloud Sync",
    description =
        "Fixes non-cloned APK installation conflicts and bridges Samsung Account (auto-detecting " +
            "system account access or routing via built-in OAuth2 PKCE), full Samsung Cloud RPC & " +
            "HTTPS sync (Open Tabs, Bookmarks, Saved Pages, Quick Access, History), and Samsung Pass " +
            "(native Android Autofill Framework & Credential Manager).",
    default = true,
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(fixSamsungManifestAndAccountServicePatch, sharedExtensionPatch)

    execute {
        // 1. Enable SBrowser's built-in InternetAccount (com.internet.app.signin) and
        //    internalized CloudSyncPreferenceFragment UI when system Samsung Account is not accessible.
        isInternetAccountEnabledFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                return v0
            """.trimIndent(),
        )

        // NOT internal-account-gated on purpose: isSyncInternalizationEnabled()=true makes
        // SBrowserProvider.onCreate call ProviderUtil.disableSyncClientProvider(), which
        // DISABLES the scloud OEM providers (SyncClientProivder + ClientProvider) and kills the
        // system Samsung Cloud app's ability to drive the clone's sync clients (History, Saved
        // pages, Quick access...). Keep the stock value so the legacy "like normal browser"
        // SCloud-driven path stays alive even in internal-account mode.
        // isSyncInternalizationEnabledFingerprint stays matched but intentionally unhooked.

        shouldVerifyEmailFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // 3. Force SaSDKManager into web OAuth2 PKCE (CommonAPIThread + CustomTabBrowser)
        //    when internal account is used, always treat the current package as Samsung Internet
        //    for CustomTab hosting, normalize cloned package names for Samsung's signInGate, and
        //    scope sasdk:// OAuth2 callback intents to this package.
        isStandAloneSaAppInstalledFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        canUseIotSaAppFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        isSamsungInternetPackageFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        urlManagerGetUrlForCommonServiceTypeFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p3 .. p3}, $SAMSUNG_ACCOUNT_BRIDGE->normalizeBrowserPackageForAuth(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p3
            """.trimIndent(),
        )

        externalNavShouldOverrideInternalFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p2 .. p2}, $SAMSUNG_ACCOUNT_BRIDGE->scopeSaSdkCallbackIntent(Landroid/content/Intent;)V
            """.trimIndent(),
        )

        // 4. Bridge SamsungAccountUtil & SamsungAccountUtils account state and ID lookups
        //    to SBrowser's internal InternetAccount store.
        hasAccountFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->hasAccount()Z
                move-result v0
                return v0
            """.trimIndent(),
        )

        getSamsungAccountIdUtilFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->getSamsungAccountId()Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        getSamsungAccountIdUtilsFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->getSamsungAccountIdOrEmpty()Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        getSamsungAccountProfileImageUrlFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_ACCOUNT_PROFILE_BRIDGE->getProfileImageUrl()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        getSamsungAccountProfileGivenNameFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_ACCOUNT_PROFILE_BRIDGE->getProfileGivenName()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        getSamsungAccountProfileFamilyNameFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_ACCOUNT_PROFILE_BRIDGE->getProfileFamilyName()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        profileButtonShouldShowFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_ACCOUNT_PROFILE_BRIDGE->shouldShowAccountButton(Ljava/lang/Object;)Z
                move-result v0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        profileButtonUpdateUrlFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_ACCOUNT_PROFILE_BRIDGE->registerProfileButtonHelper(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        sidePanelUpdateAccountProfileImageFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_ACCOUNT_PROFILE_BRIDGE->registerSidePanelProfileHolder(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        isHideCutoutCameraTurnedOnFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $SAMSUNG_ACCOUNT_BRIDGE->canQueryCutoutPolicy(Landroid/content/Context;)Z
                move-result v0
                if-nez v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        listOf(
            accountDataHelperInsertFingerprint,
            accountDataHelperDeleteFingerprint,
        ).forEach { fp ->
            val method = fp.match().method
            val returnIndices = method.implementation!!.instructions
                .mapIndexedNotNull { index, insn ->
                    if (insn.opcode == Opcode.RETURN || insn.opcode == Opcode.RETURN_VOID) index else null
                }
                .asReversed()
            returnIndices.forEach { idx ->
                method.addInstructions(
                    idx,
                    """
                        invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->invalidateAccountCache()V
                    """.trimIndent(),
                )
            }
        }

        // 5. Bridge SamsungAccountService.getAccessToken(SAAccessTokenCallback, boolean, String)
        //    to AccountDataHelper.getInternetAccount() + AccountRequestHelper.updateSamsungToken.
        getAccessTokenFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p2}, $SAMSUNG_ACCOUNT_BRIDGE->getAccessToken(Ljava/lang/Object;ZLjava/lang/String;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        // 6. Route Quick Access profile icon and Browsing Assist / Galaxy AI sign-in & consent
        //    prompts through SamsungAccountSDKActivity / SyncSettingUIUtil.
        quickAccessOnClickAccountProfileFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p1 .. p1}, $SAMSUNG_ACCOUNT_BRIDGE->onClickAccountProfile(Landroid/content/Context;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        quickAccessSecretOnClickAccountProfileFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p1 .. p1}, $SAMSUNG_ACCOUNT_BRIDGE->onClickAccountProfile(Landroid/content/Context;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        startAddSamsungAccountActivityFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_ACCOUNT_BRIDGE->signInSamsungAccount(Landroid/content/Context;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        startConfirmPasswordSamsungAccountActivityFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_ACCOUNT_BRIDGE->signInSamsungAccount(Landroid/content/Context;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        // 7. Keep SamsungAccountDataStore sign-in state synchronized with InternetAccount broadcasts.
        samsungAccountChangedOnReceiveFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p2}, $SAMSUNG_ACCOUNT_BRIDGE->onAccountBroadcast(Landroid/content/Context;Landroid/content/Intent;)V
            """.trimIndent(),
        )

        internetAccountStatusOnReceiveFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p2}, $SAMSUNG_ACCOUNT_BRIDGE->onAccountBroadcast(Landroid/content/Context;Landroid/content/Intent;)V
            """.trimIndent(),
        )

        // 8. Full Samsung Cloud RPC Bridge + HTTPS Record Sync Engine (Saved pages, Quick access, History).
        isRPCSettingNewApiSupportedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        isRequestLocalSyncApiSupportedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )
        // isSyncInternalizationEnabled now returns FALSE (unhooked above), so guard the
        // scloud capability gates with hasSystemAccountAccess-aware check via
        // SamsungCloudCapabilities.stock gates: they read !isSyncInternalizationEnabled() &&
        // scloud version — with internal account the scloud version check still applies and the
        // RPC bridge handles the requests, so no additional hook is needed here.

        syncSettingGetContentSyncFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->getContentSync(Ljava/lang/String;)Z
                move-result v0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        // Route the avatar / "Sync with Samsung Cloud" tap to the browser's own sync settings
        // fragment. Delegating to the system Samsung Cloud app crashes it: its AuthorityUtil
        // map is hardcoded to the stock package authority and NPEs for the clone's authority.
        syncSettingShowSettingFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->showSetting(Landroid/app/Activity;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        // Master "Samsung account" switch in the sync screen must drive our bridge state even
        // when RPCSettingUIManagerV2 (not NoneRPC) is the active manager.
        syncSettingSwitchOnOffFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->switchOnOff(Z)Z
                move-result v0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        syncSettingRequestLocalSyncSingleFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->requestLocalSync(Ljava/lang/String;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        syncSettingRequestLocalSyncListFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->requestLocalSync(Ljava/util/ArrayList;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        syncSettingRequestLocalSyncUriListFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p1}, $SAMSUNG_CLOUD_RPC_BRIDGE->requestLocalSync(Landroid/net/Uri;Ljava/util/ArrayList;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        syncSettingRequestSyncFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->requestSync(Ljava/util/ArrayList;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        sBrowserSyncAdapterProxyOnPerformSyncFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p2}, $SAMSUNG_CLOUD_RPC_BRIDGE->onPerformSyncFromProxy(Ljava/lang/Object;Ljava/lang/Object;Landroid/os/Bundle;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        cloudSyncOnSyncStatusChangedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p1}, $SAMSUNG_CLOUD_RPC_BRIDGE->shouldIgnoreSyncManagerStatusChange(I)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        listOf(
            cloudSyncSetSyncNowSummaryFingerprint,
            syncUtilGetSyncSuccessTimeFingerprint,
        ).forEach { fp ->
            val method = fp.match().method
            val insns = method.implementation!!.instructions
            val isInGroupIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                        it.definingClass == "Lcom/sec/sbrowser/spl/util/PlatformInfo;" &&
                            it.name == "isInGroup" &&
                            it.parameterTypes == listOf("I") &&
                            it.returnType == "Z"
                    } == true
            }
            check(isInGroupIdx >= 0 && isInGroupIdx + 1 < insns.size) {
                "PlatformInfo.isInGroup(I)Z not found in ${method.definingClass}->${method.name}"
            }
            val moveResult = insns[isInGroupIdx + 1]
            check(moveResult.opcode == Opcode.MOVE_RESULT) {
                "Expected MOVE_RESULT after PlatformInfo.isInGroup in ${method.definingClass}->${method.name}, found ${moveResult.opcode}"
            }
            val reg = (moveResult as OneRegisterInstruction).registerA
            method.addInstructions(
                isInGroupIdx + 2,
                """
                    invoke-static/range {v$reg .. v$reg}, $SAMSUNG_CLOUD_RPC_BRIDGE->shouldUseSepSyncStatus(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
            if (fp == cloudSyncSetSyncNowSummaryFingerprint) {
                method.addInstructions(
                    0,
                    """
                        invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->onBeforeSetSyncNowSummary(Ljava/lang/Object;)V
                    """.trimIndent(),
                )
                // The stock body does `if (!DeviceSettings.isSyncInternalizationEnabled()) {
                // setDefaultSyncNowSummary(); return; }` and that flag is deliberately left
                // stock (false) so SBrowserProvider keeps the scloud OEM providers alive.
                // Route just this guard to the internal-account predicate so the stock logic
                // below runs and renders AccountPreferences "sync_success_time" as
                // "Last synced: <date>, <time>" once a sync succeeds.
                val guardIdx = method.implementation!!.instructions.indexOfFirst { insn ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                            it.definingClass == "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;" &&
                                it.name == "isSyncInternalizationEnabled" &&
                                it.parameterTypes.isEmpty() &&
                                it.returnType == "Z"
                        } == true
                }
                check(guardIdx >= 0) {
                    "DeviceSettings.isSyncInternalizationEnabled not found in CloudSyncPreferenceFragment.setSyncNowSummary"
                }
                method.replaceInstruction(
                    guardIdx,
                    "invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z",
                )
            }
        }

        cloudSyncOnResumeFingerprint.match().method.let { method ->
            val insns = method.implementation!!.instructions.toList()
            val superOnResumeIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_SUPER &&
                    ((insn as ReferenceInstruction).reference as? MethodReference)?.name == "onResume"
            }
            check(superOnResumeIdx >= 0) {
                "CloudSyncPreferenceFragment super.onResume call not found"
            }
            method.addInstructions(
                superOnResumeIdx + 1,
                """
                    invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->onCloudSyncFragmentResume(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        cloudSyncSetLastSyncTimeSummaryFingerprint.match().method.let { method ->
            val insns = method.implementation!!.instructions.toList()
            val sepIdx = insns.indexOfFirst { insn ->
                (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((insn as ReferenceInstruction).reference as? StringReference)?.string == " \u200e "
            }
            check(sepIdx >= 0) {
                "Last synced separator string not found in CloudSyncPreferenceFragment.setLastSyncTimeSyncNowSummary"
            }
            val reg = (insns[sepIdx] as OneRegisterInstruction).registerA
            method.replaceInstruction(
                sepIdx,
                if (insns[sepIdx].opcode == Opcode.CONST_STRING_JUMBO) {
                    "const-string/jumbo v$reg, \", \""
                } else {
                    "const-string v$reg, \", \""
                },
            )
        }

        cloudSyncCreateSwitchesFingerprint.match().method.let { method ->
            val lastIdx = method.instructions.lastIndex
            method.addInstructions(
                lastIdx,
                """
                    invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->onCreateSyncItemSwitches(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        cloudSyncSetEnableSwitchesFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_CLOUD_RPC_BRIDGE->onSetEnableSyncItemSwitches(Ljava/lang/Object;Z)V
            """.trimIndent(),
        )

        cloudSyncSetCheckedSwitchesFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_CLOUD_RPC_BRIDGE->onSetCheckedSyncItemSwitches(Ljava/lang/Object;Z)V
            """.trimIndent(),
        )

        cloudSyncRemoveSwitchesFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->onRemoveSyncItemSwitches(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        cloudSyncIsAllOffFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->isAllSyncSettingsOff(Ljava/lang/Object;)Z
                move-result v0
                return v0
            """.trimIndent(),
        )

        cloudSyncOnPreferenceChangeFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p2}, $SAMSUNG_CLOUD_RPC_BRIDGE->onPreferenceChange(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        cloudSyncOnSyncNowClickFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->onSyncNowClicked(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        samsungAccountServerApiSetAccountInfoFingerprint.match().method.let { method ->
            val returnIndices = method.implementation!!.instructions
                .mapIndexedNotNull { index, insn ->
                    if (insn.opcode == Opcode.RETURN_VOID) index else null
                }
                .asReversed()
            returnIndices.forEach { idx ->
                method.addInstructions(
                    idx,
                    """
                        invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->onSetAccountInfoCompleted()V
                    """.trimIndent(),
                )
            }
        }

        syncAccountUtilGetInternetAccountFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->getInternetAccountOrFallback()Landroid/accounts/Account;
                move-result-object v0
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        syncAccountUtilIsSignedInInternetAccountFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->isSignedInInternetAccountOrFallback()Z
                move-result v0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        internetAccountManagerGetSamsungAccountFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->getInternetAccountOrFallback()Landroid/accounts/Account;
                move-result-object v0
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        internetAccountManagerGetSamsungAccountNameFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->getSamsungAccountId()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        cloudSyncControllerIsSyncAutomaticallyEnabledFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_CLOUD_RPC_BRIDGE->isSyncAutomaticallyEnabled()Z
                move-result v0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        cloudSyncControllerIsSyncableFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_CLOUD_RPC_BRIDGE->isSyncable()Z
                move-result v0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        cloudSyncControllerRequestSyncWithTriggerFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->requestSyncWithTrigger(Ljava/lang/String;)V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        noneRpcSettingUiManagerSwitchOnOffFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static/range {p1 .. p1}, $SAMSUNG_CLOUD_RPC_BRIDGE->switchOnOff(Z)Z
                move-result v0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        quickAccessSyncUtilsShouldShowSyncFromOtherDevicesFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_CLOUD_RPC_BRIDGE->shouldShowSyncFromOtherDevices(Landroid/app/Activity;)Z
                move-result v0
                return v0
            """.trimIndent(),
        )

        samsungCloudDeviceGetDvcIdForInternalFingerprint.match().method.addInstructions(
            0,
            """
                const/16 p1, 0x1
            """.trimIndent(),
        )

        tabSyncPhoneViewManualRefreshFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_ACCOUNT_BRIDGE->shouldUseInternalAccount()Z
                move-result v0
                if-eqz v0, :original
                invoke-static {}, $SAMSUNG_CLOUD_RPC_BRIDGE->onTabSyncManualRefresh()V
                return-void
                :original
                nop
            """.trimIndent(),
        )

        tabSyncPhoneViewInitializeUiFingerprint.match().method.let { method ->
            val lastIdx = method.instructions.lastIndex
            method.addInstructions(
                lastIdx,
                """
                    invoke-static {}, $SAMSUNG_CLOUD_RPC_BRIDGE->onTabSyncViewInitialized()V
                """.trimIndent(),
            )
        }

        quickAccessSyncFragmentOnViewCreatedFingerprint.match().method.let { method ->
            val lastIdx = method.instructions.lastIndex
            method.addInstructions(
                lastIdx,
                """
                    invoke-static {}, $SAMSUNG_CLOUD_RPC_BRIDGE->onQuickAccessSyncViewCreated()V
                """.trimIndent(),
            )
        }

        // 11. Samsung Pass Native Autofill Framework & SecurityException Guard Hooks.
        checkAutofillServiceIsSPassFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_PASS_BRIDGE->isFrameworkAutofillOverride(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        terraceSetImportantForAutofillFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_PASS_BRIDGE->resolveImportantForAutofill(Ljava/lang/Object;Z)Z
                move-result p1
            """.trimIndent(),
        )

        tinOnProvideAutofillVirtualStructureFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p2}, $SAMSUNG_PASS_BRIDGE->handleOnProvideAutofillVirtualStructure(Ljava/lang/Object;Landroid/view/ViewStructure;I)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        tinAutofillFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_PASS_BRIDGE->handleAutofill(Ljava/lang/Object;Landroid/util/SparseArray;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        spassStoreFillMatchingLoginsFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p3 .. p3}, $SAMSUNG_PASS_BRIDGE->handleSkipFillMatchingLogins(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        spassStoreAddLoginFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p2}, $SAMSUNG_PASS_BRIDGE->handleAddOrUpdateLogin(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )

        spassStoreUpdateLoginFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p2}, $SAMSUNG_PASS_BRIDGE->handleAddOrUpdateLogin(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )

        spassStoreHasLoginFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        spassWebDataGetProfilesFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p1}, $SAMSUNG_PASS_BRIDGE->handleSkipGetProfiles(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        spassWebDataGetCardsFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p1}, $SAMSUNG_PASS_BRIDGE->handleSkipGetCreditCards(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        spassWebDataAddProfileFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p2 .. p2}, $SAMSUNG_PASS_BRIDGE->handleSkipBooleanMojoCallback(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        spassWebDataAddCardFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        spassWebDataMigrateFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        autofillStorageTurnOnSPassFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p2}, $SAMSUNG_PASS_BRIDGE->handleTurnOnSamsungPassFull(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )

        launchSamsungPassFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p2}, $SAMSUNG_PASS_BRIDGE->handleLaunchSamsungPass(Landroid/app/Activity;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        samsungPassIsPersonalDataSyncAvailableFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->isPersonalDataSyncAvailableOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        samsungPassOnNativeInitSuccessFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->onNativeInitSuccess()V
            """.trimIndent(),
        )

        samsungPassSdkOnResumeCheckFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        samsungPassServiceIsActivatedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p1}, $SAMSUNG_PASS_BRIDGE->handleSamsungPassServiceIsActivated(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        samsungPassServiceResetSyncFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        passwordDiffIsDeviceVirtualViewSupportedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->isDeviceVirtualViewSupportedOverride()I
                move-result v0
                if-ltz v0, :original
                return v0
                :original
                nop
            """.trimIndent(),
        )

        autofillProviderCheckSPassFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_PASS_BRIDGE->isFrameworkAutofillOverride(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        autofillProviderOnFormSubmittedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_PASS_BRIDGE->handleOnFormSubmitted(Ljava/lang/Object;I)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        autofillPrefTurnOnSPassFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_PASS_BRIDGE->handleTurnOnSamsungPassFromPrefFragment(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        autofillStorageResetSyncFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->onUserChoseLocalStorage()V
            """.trimIndent(),
        )

        spassStoreIsPasswordDifferentFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        spassWebDataGetEncryptedCardFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        spassWebDataUpdateProfileFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p2 .. p2}, $SAMSUNG_PASS_BRIDGE->handleSkipBooleanMojoCallback(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        spassWebDataUpdateCardFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        spassOtpFillMatchingLoginsFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p2 .. p2}, $SAMSUNG_PASS_BRIDGE->handleSkipFillOtpMatchingLogins(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        spassOtpGetForUserFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                const-string v0, ""
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        spassDataSyncerStartFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        // 12. WebAuthn / Passkeys (CredMan & FIDO2) Non-Root Handling.
        gmsCoreIsWebAuthnSupportedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->isWebAuthnSupportedOverride()I
                move-result v0
                if-ltz v0, :original
                return v0
                :original
                nop
            """.trimIndent(),
        )

        credManGetSupportFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->getCredManSupportOverride()I
                move-result v0
                if-eqz v0, :original
                return v0
                :original
                nop
            """.trimIndent(),
        )

        fido2ArePlayServicesAvailableFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->shouldSkipPrivatePassStore()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        fido2HandleMakeCredentialFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $SAMSUNG_PASS_BRIDGE->normalizeMakeCredentialOptions(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        credManStartMakeRequestFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p4}, $PASSKEY_AUTHENTICATOR->handleCredManStartMakeRequest(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;[B[B)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        credManStartGetRequestFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p5}, $PASSKEY_AUTHENTICATOR->handleCredManStartGetRequest(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;[B[BZ)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        credManStartPrefetchRequestFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p7}, $PASSKEY_AUTHENTICATOR->handleCredManStartPrefetchRequest(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;[B[BLjava/lang/Object;Ljava/lang/Runnable;Z)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        credManMakeErrorFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $PASSKEY_AUTHENTICATOR->handleCredManMakeErrorFromReceiver(Ljava/lang/Object;Ljava/lang/Throwable;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        credManGetErrorFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $PASSKEY_AUTHENTICATOR->handleCredManGetErrorFromReceiver(Ljava/lang/Object;Ljava/lang/Throwable;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        credManPrefetchErrorFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $PASSKEY_AUTHENTICATOR->handleCredManPrefetchErrorFromReceiver(Ljava/lang/Object;Ljava/lang/Throwable;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        credManPrefetchResultFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $PASSKEY_AUTHENTICATOR->handleCredManPrefetchResultFromReceiver(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        identityCredHandleConditionalCreateFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p4}, $PASSKEY_AUTHENTICATOR->handleConditionalCreateRequest(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;[B[B)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        terraceIsWebAuthnPasskeyEnabledFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->isWebAuthnPasskeyEnabledOverride()I
                move-result v0
                if-ltz v0, :original
                return v0
                :original
                nop
            """.trimIndent(),
        )

        terraceIsCredManPasskeyEnabledFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->isWebAuthnPasskeyEnabledOverride()I
                move-result v0
                if-ltz v0, :original
                return v0
                :original
                nop
            """.trimIndent(),
        )

        tinFido2GetBarrierModeFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_PASS_BRIDGE->getBarrierModeOverride()I
                move-result v0
                if-ltz v0, :original
                return v0
                :original
                nop
            """.trimIndent(),
        )

        val pdOnCreateMethod = personalDataOnCreateFingerprint.match().method
        val pdScrollIdx = pdOnCreateMethod.implementation!!.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == "Lcom/sec/android/app/sbrowser/settings/FragmentCommonHelper;" &&
                        it.name == "scrollToIfNeeded"
                } == true
        }
        check(pdScrollIdx >= 0) { "PersonalDataPreferenceFragment scrollToIfNeeded call not found" }
        pdOnCreateMethod.addInstructions(
            pdScrollIdx,
            """
                invoke-static/range {p0 .. p0}, $PASSKEYS_PREF_ROW->onPersonalDataCreated(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        val pdOnResumeMethod = personalDataOnResumeFingerprint.match().method
        val pdSuperResumeIdx = pdOnResumeMethod.implementation!!.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_SUPER &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.name == "onResume"
        }
        check(pdSuperResumeIdx >= 0) { "PersonalDataPreferenceFragment super.onResume call not found" }
        pdOnResumeMethod.addInstructions(
            pdSuperResumeIdx + 1,
            """
                invoke-static/range {p0 .. p0}, $PASSKEYS_PREF_ROW->onPersonalDataResume(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        personalDataOnPreferenceClickFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $PASSKEYS_PREF_ROW->onPersonalDataPreferenceClick(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        settingsIsBlockedFragmentFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $PASSKEYS_PREF_ROW->isAllowedExtensionFragment(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        var rewrittenAccountTypeStrings = 0
        for (classDef in getAllClassesWithString(LEGACY_INTERNAL_ACCOUNT_TYPE)) {
            if (!classDef.type.startsWith("Lcom/sec/android/app/sbrowser/")) continue
            var hasMatch = false
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                if (impl.instructions.any { insn ->
                        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                            ((insn as ReferenceInstruction).reference as? StringReference)?.string ==
                            LEGACY_INTERNAL_ACCOUNT_TYPE
                    }
                ) {
                    hasMatch = true
                    break
                }
            }
            if (!hasMatch) continue

            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val implementation = method.implementation ?: continue
                var index = 0
                for (instruction in implementation.instructions.toList()) {
                    if (instruction.opcode == Opcode.CONST_STRING ||
                        instruction.opcode == Opcode.CONST_STRING_JUMBO
                    ) {
                        val reference =
                            (instruction as ReferenceInstruction).reference as? StringReference
                        if (reference != null && reference.string == LEGACY_INTERNAL_ACCOUNT_TYPE) {
                            val register = (instruction as OneRegisterInstruction).registerA
                            val replacement = if (instruction.opcode == Opcode.CONST_STRING_JUMBO) {
                                BuilderInstruction31c(
                                    Opcode.CONST_STRING_JUMBO,
                                    register,
                                    ImmutableStringReference(UNCLONED_INTERNAL_ACCOUNT_TYPE),
                                )
                            } else {
                                BuilderInstruction21c(
                                    Opcode.CONST_STRING,
                                    register,
                                    ImmutableStringReference(UNCLONED_INTERNAL_ACCOUNT_TYPE),
                                )
                            }
                            method.replaceInstruction(index, replacement)
                            rewrittenAccountTypeStrings++
                        }
                    }
                    index++
                }
            }
        }
        println("Fix Samsung Account: rewrote $rewrittenAccountTypeStrings internal accountType DEX string constants")
    }
}
