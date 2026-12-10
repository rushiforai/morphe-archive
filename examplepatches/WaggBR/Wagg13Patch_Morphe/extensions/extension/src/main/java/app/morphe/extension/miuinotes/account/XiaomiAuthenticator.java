package app.morphe.extension.miuinotes.account;

import android.accounts.AbstractAccountAuthenticator;
import android.accounts.Account;
import android.accounts.AccountAuthenticatorResponse;
import android.accounts.AccountManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import java.io.IOException;

/**
 * Account authenticator for type "com.xiaomi". On MIUI the system Xiaomi Account app wins this
 * registration, so this only ever serves devices that have no Xiaomi account provider.
 */
final class XiaomiAuthenticator extends AbstractAccountAuthenticator {
    private static final String WEBLOGIN_PREFIX = "weblogin:";

    private final Context context;

    XiaomiAuthenticator(Context context) {
        super(context);
        this.context = context;
    }

    @Override
    public Bundle addAccount(AccountAuthenticatorResponse response, String accountType, String authTokenType,
                             String[] requiredFeatures, Bundle options) {
        return loginIntent(response, null);
    }

    @Override
    public Bundle updateCredentials(AccountAuthenticatorResponse response, Account account, String authTokenType,
                                    Bundle options) {
        return loginIntent(response, account.name);
    }

    @Override
    public Bundle getAuthToken(AccountAuthenticatorResponse response, Account account, String authTokenType,
                               Bundle options) {
        // The sid is the auth token type ("micloud", "osbotapi", ...). weblogin:<url> asks for an SSO URL.
        if (authTokenType == null || authTokenType.startsWith(WEBLOGIN_PREFIX)) {
            return error(AccountManager.ERROR_CODE_UNSUPPORTED_OPERATION, "unsupported token type");
        }

        AccountManager manager = AccountManager.get(context);
        String passToken = manager.getPassword(account);
        if (passToken == null || passToken.isEmpty()) {
            return loginIntent(response, account.name);
        }

        try {
            XiaomiPassportClient.Token token = XiaomiPassportClient.fetchToken(
                    account.name, passToken, manager.getUserData(account, XiaomiAccounts.KEY_DEVICE_ID), authTokenType);

            if (!token.cUserId.isEmpty()) {
                manager.setUserData(account, XiaomiAccounts.KEY_ENCRYPTED_USER_ID, token.cUserId);
            }
            if (!token.passToken.isEmpty() && !token.passToken.equals(passToken)) {
                manager.setPassword(account, token.passToken);
            }

            Bundle result = new Bundle();
            result.putString(AccountManager.KEY_ACCOUNT_NAME, account.name);
            result.putString(AccountManager.KEY_ACCOUNT_TYPE, account.type);
            result.putString(AccountManager.KEY_AUTHTOKEN, token.toAuthToken());
            return result;
        } catch (XiaomiPassportClient.NeedLoginException e) {
            manager.clearPassword(account);
            return loginIntent(response, account.name);
        } catch (IOException e) {
            Log.w(XiaomiAccounts.TAG, "token request failed: " + e.getMessage());
            return error(AccountManager.ERROR_CODE_NETWORK_ERROR, String.valueOf(e.getMessage()));
        }
    }

    @Override
    public Bundle confirmCredentials(AccountAuthenticatorResponse response, Account account, Bundle options) {
        Bundle result = new Bundle();
        result.putBoolean(AccountManager.KEY_BOOLEAN_RESULT, false);
        return result;
    }

    @Override
    public Bundle hasFeatures(AccountAuthenticatorResponse response, Account account, String[] features) {
        Bundle result = new Bundle();
        result.putBoolean(AccountManager.KEY_BOOLEAN_RESULT, false);
        return result;
    }

    @Override
    public Bundle editProperties(AccountAuthenticatorResponse response, String accountType) {
        return error(AccountManager.ERROR_CODE_UNSUPPORTED_OPERATION, "editProperties unsupported");
    }

    @Override
    public String getAuthTokenLabel(String authTokenType) {
        return authTokenType;
    }

    private Bundle loginIntent(AccountAuthenticatorResponse response, String accountName) {
        Intent intent = new Intent(context, XiaomiLoginActivity.class);
        intent.putExtra(AccountManager.KEY_ACCOUNT_AUTHENTICATOR_RESPONSE, response);
        if (accountName != null) intent.putExtra(AccountManager.KEY_ACCOUNT_NAME, accountName);
        Bundle result = new Bundle();
        result.putParcelable(AccountManager.KEY_INTENT, intent);
        return result;
    }

    private static Bundle error(int code, String message) {
        Bundle result = new Bundle();
        result.putInt(AccountManager.KEY_ERROR_CODE, code);
        result.putString(AccountManager.KEY_ERROR_MESSAGE, message);
        return result;
    }
}
