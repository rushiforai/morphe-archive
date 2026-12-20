package dev.jason.gboardpatches.extension.manualincognito;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.UserManager;
import android.view.inputmethod.EditorInfo;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowUserManager;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk = 33) public final class GboardManualIncognitoDirectBootTest {
    private Context application;
    private ShadowUserManager shadowUserManager;
    @Before public void setUp() {
        application = RuntimeEnvironment.getApplication(); UserManager userManager = (UserManager) application.getSystemService(Context.USER_SERVICE);
        shadowUserManager = Shadow.extract(userManager); shadowUserManager.setUserUnlocked(true); GboardManualIncognitoRuntime.setSessionForTests(null);
    }
    @After public void tearDown() { shadowUserManager.setUserUnlocked(true); GboardManualIncognitoRuntime.setSessionForTests(null); }
    @Test public void directBootLockedUserReturnsDefaultsAndStillLatchesStockIncognito() {
        shadowUserManager.setUserUnlocked(false); Context sealed = new SealedStorageContext(application);
        GboardManualIncognitoSettings.RequestedPolicy policy = GboardManualIncognitoSettings.read(sealed); assertFalse(policy.featureEnabled);
        assertFalse(policy.manualRequested); assertFalse(policy.allowClipboardRequested); assertFalse(policy.allowVoiceRequested);
        assertFalse(GboardManualIncognitoSettings.ensureDefaults(sealed)); assertFalse(GboardManualIncognitoSettings.writeFeatureEnabled(sealed, true));
        assertFalse(GboardManualIncognitoSettings.toggleManualRequested(sealed).success);
        InputMethodService sealedIme = new InputMethodService() {
            { attachBaseContext(sealed); }
            @Override public Context getApplicationContext() { return sealed; }
        };
        EditorInfo incognitoEditor = new EditorInfo(); incognitoEditor.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        GboardManualIncognitoRuntime.onInputStarting(sealedIme, incognitoEditor);
        GboardManualIncognitoSessionPolicy latched = GboardManualIncognitoRuntime.sessionForTests();
        assertTrue("stockRequestedAtStart must latch under Direct Boot", latched.stockRequestedAtStart); assertFalse(latched.manualApplied);
        EditorInfo normalEditor = new EditorInfo(); GboardManualIncognitoRuntime.onInputStarting(sealedIme, normalEditor);
        assertFalse(GboardManualIncognitoRuntime.sessionForTests().stockRequestedAtStart);
    }
    private static final class SealedStorageContext extends ContextWrapper {
        SealedStorageContext(Context base) { super(base); }
        @Override public Context getApplicationContext() { return this; }
        @Override public SharedPreferences getSharedPreferences(String name, int mode) {
            throw new IllegalStateException("SharedPreferences in credential encrypted storage are not available " + "until after user (id 0) is unlocked");
        }
    }
}
