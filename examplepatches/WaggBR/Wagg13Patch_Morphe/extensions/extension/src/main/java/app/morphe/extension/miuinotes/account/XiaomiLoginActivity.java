package app.morphe.extension.miuinotes.account;

import android.accounts.Account;
import android.accounts.AccountAuthenticatorActivity;
import android.accounts.AccountManager;
import android.os.Bundle;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Xiaomi account web login. The page handles password, captcha and 2-step verification itself; we
 * only watch for the session cookies it sets, then create the account and hand control back to
 * AccountManager.
 */
@SuppressWarnings("deprecation")
public final class XiaomiLoginActivity extends AccountAuthenticatorActivity {
    private static final String ACCOUNT_URL = "https://account.xiaomi.com";
    private static final String LOGIN_URL = ACCOUNT_URL + "/pass/serviceLogin?sid=passport";

    private WebView webView;
    private boolean finishing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                checkSession();
            }
        });

        // Start from a clean session so an old cookie cannot be mistaken for the new login.
        // Side effect: web cookies held by the app's other WebViews are cleared too.
        CookieManager.getInstance().removeAllCookies(new ValueCallback<Boolean>() {
            @Override
            public void onReceiveValue(Boolean ignored) {
                webView.loadUrl(LOGIN_URL);
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (webView != null) webView.destroy();
        super.onDestroy();
    }

    private void checkSession() {
        if (finishing) return;
        Map<String, String> cookies = parseCookies(CookieManager.getInstance().getCookie(ACCOUNT_URL));
        String userId = cookies.get("userId");
        String passToken = cookies.get("passToken");
        if (isEmpty(userId) || isEmpty(passToken)) return;

        finishing = true;
        String deviceId = cookies.get("deviceId");
        new Thread(() -> createAccount(userId, passToken, deviceId), "MiuiNotesLogin").start();
    }

    private void createAccount(String userId, String passToken, String deviceId) {
        String cUserId = "";
        try {
            // Proves the passToken works and returns cUserId, which the app reads as encrypted_user_id.
            XiaomiPassportClient.Token token =
                    XiaomiPassportClient.fetchToken(userId, passToken, deviceId, XiaomiAccounts.PRIME_SID);
            cUserId = token.cUserId;
        } catch (XiaomiPassportClient.NeedLoginException e) {
            runOnUiThread(() -> {
                Toast.makeText(this, "Xiaomi login incomplete, please continue", Toast.LENGTH_LONG).show();
                finishing = false;
            });
            return;
        } catch (IOException e) {
            // Network hiccup: the account is still valid, getAuthToken will retry and fill cUserId later.
            Log.w(XiaomiAccounts.TAG, "could not prime account: " + e.getMessage());
        }

        AccountManager manager = AccountManager.get(this);
        Account account = new Account(userId, XiaomiAccounts.TYPE);
        Bundle userData = new Bundle();
        if (!isEmpty(deviceId)) userData.putString(XiaomiAccounts.KEY_DEVICE_ID, deviceId);
        if (!isEmpty(cUserId)) userData.putString(XiaomiAccounts.KEY_ENCRYPTED_USER_ID, cUserId);

        if (!manager.addAccountExplicitly(account, passToken, userData)) {
            // Already exists (re-login): refresh credentials instead.
            manager.setPassword(account, passToken);
            for (String key : userData.keySet()) manager.setUserData(account, key, userData.getString(key));
        }

        Bundle result = new Bundle();
        result.putString(AccountManager.KEY_ACCOUNT_NAME, account.name);
        result.putString(AccountManager.KEY_ACCOUNT_TYPE, account.type);
        runOnUiThread(() -> {
            setAccountAuthenticatorResult(result);
            setResult(RESULT_OK);
            finish();
        });
    }

    private static Map<String, String> parseCookies(String header) {
        Map<String, String> cookies = new HashMap<>();
        if (header == null) return cookies;
        for (String pair : header.split(";")) {
            int eq = pair.indexOf('=');
            if (eq > 0) cookies.put(pair.substring(0, eq).trim(), pair.substring(eq + 1).trim());
        }
        return cookies;
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }
}
