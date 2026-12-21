package com.hamondev.shevery.api;

/**
 * Constants for the native Shevery Privilege API.
 */
public final class SheveryApiConstants {

    private SheveryApiConstants() {
    }

    public static final int SERVER_VERSION = 14;
    public static final int SERVER_PATCH_VERSION = 6;

    // Binder interface & transaction codes (AIDL offsets applied for raw transact)
    public static final String BINDER_DESCRIPTOR = "moe.shizuku.server.IShizukuService";
    public static final String APPLICATION_DESCRIPTOR = "moe.shizuku.server.IShizukuApplication";
    public static final String REMOTE_PROCESS_DESCRIPTOR = "moe.shizuku.server.IRemoteProcess";

    public static final int TRANSACTION_NEW_PROCESS = 8; // FIRST_CALL_TRANSACTION + 7
    public static final int TRANSACTION_REQUEST_PERMISSION = 15; // FIRST_CALL_TRANSACTION + 14
    public static final int TRANSACTION_CHECK_SELF_PERMISSION = 16; // FIRST_CALL_TRANSACTION + 15
    public static final int TRANSACTION_ATTACH_APPLICATION_V13 = 18; // FIRST_CALL_TRANSACTION + 17
    public static final int TRANSACTION_GET_VERSION = 3; // FIRST_CALL_TRANSACTION + 2
    public static final int TRANSACTION_GET_UID = 4; // FIRST_CALL_TRANSACTION + 3
    public static final int BINDER_TRANSACTION_EXEC_FAST = 20001;

    // IRemoteProcess raw transaction codes (FIRST_CALL_TRANSACTION + 0..7)
    public static final int PROCESS_TX_GET_OUTPUT_STREAM = 1;
    public static final int PROCESS_TX_GET_INPUT_STREAM = 2;
    public static final int PROCESS_TX_GET_ERROR_STREAM = 3;
    public static final int PROCESS_TX_WAIT_FOR = 4;
    public static final int PROCESS_TX_EXIT_VALUE = 5;
    public static final int PROCESS_TX_DESTROY = 6;

    // IShizukuApplication raw transaction codes (AIDL = 1 -> FIRST_CALL_TRANSACTION + 1 = 2, = 2 -> 3)
    public static final int APP_TX_BIND_APPLICATION = 2;
    public static final int APP_TX_DISPATCH_PERMISSION_RESULT = 3;

    // Bounds for fast one-shot command execution
    public static final int EXEC_FAST_MAX_OUTPUT_BYTES = 256 * 1024;
    public static final long EXEC_FAST_DEFAULT_TIMEOUT_MS = 30_000L;

    // Capability bitmasks
    public static final int CAP_SHELL_EXEC = 1 << 8;
    public static final int CAP_BINDER_PROXY = 1 << 9;
    public static final int CAP_USER_SERVICE = 1 << 10;
    public static final int CAP_SYSTEM_PROPS = 1 << 11;
    public static final int DEFAULT_CAPABILITIES =
            CAP_SHELL_EXEC | CAP_BINDER_PROXY | CAP_USER_SERVICE | CAP_SYSTEM_PROPS;

    // Package identifiers
    public static final String MANAGER_APPLICATION_ID = "com.hamondev.shevery";

    // Native Shevery permission
    public static final String PERMISSION_PRIVILEGED_API = "com.hamondev.shevery.permission.PRIVILEGED_API";

    // Client metadata marker
    public static final String META_DATA_CLIENT_SUPPORT = "com.hamondev.shevery.client.PRIVILEGED_API_SUPPORT";

    // ContentProvider authorities & methods
    public static final String PROVIDER_SUFFIX = ".shevery";
    public static final String LEGACY_PROVIDER_SUFFIX = ".shizuku";
    public static final String MANAGER_PROVIDER_AUTHORITY = MANAGER_APPLICATION_ID + PROVIDER_SUFFIX;
    public static final String MANAGER_LEGACY_PROVIDER_AUTHORITY = MANAGER_APPLICATION_ID + LEGACY_PROVIDER_SUFFIX;

    public static final String METHOD_SEND_BINDER = "sendBinder";
    public static final String METHOD_GET_BINDER = "getBinder";
    public static final String METHOD_REQUEST_BINDER = "requestBinder";
    public static final String METHOD_SEND_USER_SERVICE = "sendUserService";

    // Extras & actions
    public static final String EXTRA_BINDER = "com.hamondev.shevery.intent.extra.BINDER";
    public static final String LEGACY_EXTRA_BINDER = "moe.shizuku.privileged.api.intent.extra.BINDER";
    public static final String EXTRA_REQUESTED_PERMISSION = "com.hamondev.shevery.intent.extra.REQUESTED_PERMISSION";
    public static final String ACTION_BINDER_RECEIVED = "com.hamondev.shevery.api.action.BINDER_RECEIVED";

    // Attach application & reply keys
    public static final String ATTACH_APPLICATION_PACKAGE_NAME = "shizuku:attach-package-name";
    public static final String ATTACH_APPLICATION_API_VERSION = "shizuku:attach-api-version";
    public static final String ATTACH_APPLICATION_CLIENT_CHANNEL = "shevery:attach-client-channel";
    public static final String CHANNEL_SHEVERY_NATIVE = "shevery_native";

    public static final String BIND_APPLICATION_SERVER_VERSION = "shizuku:attach-reply-version";
    public static final String BIND_APPLICATION_SERVER_PATCH_VERSION = "shizuku:attach-reply-patch-version";
    public static final String BIND_APPLICATION_SERVER_UID = "shizuku:attach-reply-uid";
    public static final String BIND_APPLICATION_PERMISSION_GRANTED = "shizuku:attach-reply-permission-granted";
    public static final String BIND_APPLICATION_CAPABILITIES = "shevery:attach-reply-capabilities";

    public static final String REQUEST_PERMISSION_REPLY_ALLOWED = "shizuku:request-permission-reply-allowed";
    public static final String REQUEST_PERMISSION_REPLY_CAPABILITIES = "shevery:request-permission-reply-capabilities";

    public static final String USER_SERVICE_ARG_TOKEN = "shizuku:user-service-arg-token";
}
