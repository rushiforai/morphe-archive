package dev.jason.gboardpatches.extension.manualincognito;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.UserManager;
import android.view.inputmethod.EditorInfo;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowUserManager;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public final class GboardManualIncognitoDirectBootTest {
    private Context application;
    private ShadowUserManager shadowUserManager;

    @Before
    public void setUp() {
        application = RuntimeEnvironment.getApplication();
        UserManager userManager = (UserManager) application.getSystemService(Context.USER_SERVICE);
        shadowUserManager = Shadow.extract(userManager);
        shadowUserManager.setUserUnlocked(true);
        GboardManualIncognitoRuntime.setSessionForTests(null);
    }

    @After
    public void tearDown() {
        shadowUserManager.setUserUnlocked(true);
        GboardManualIncognitoRuntime.setSessionForTests(null);
    }

    @Test
    public void directBootLockedUserReturnsDefaultsAndStillLatchesStockIncognito() {
        shadowUserManager.setUserUnlocked(false);
        Context sealed = new SealedStorageContext(application);

        GboardManualIncognitoSettings.RequestedPolicy policy =
                GboardManualIncognitoSettings.read(sealed);
        Assert.assertFalse(policy.featureEnabled);
        Assert.assertFalse(policy.manualRequested);
        Assert.assertFalse(policy.allowClipboardRequested);
        Assert.assertFalse(policy.allowVoiceRequested);
        Assert.assertFalse(GboardManualIncognitoSettings.ensureDefaults(sealed));
        Assert.assertFalse(GboardManualIncognitoSettings.writeFeatureEnabled(sealed, true));
        Assert.assertFalse(GboardManualIncognitoSettings.toggleManualRequested(sealed).success);

        InputMethodService sealedIme = new InputMethodService() {
            {
                attachBaseContext(sealed);
            }

            @Override
            public Context getApplicationContext() {
                return sealed;
            }
        };

        EditorInfo incognitoEditor = new EditorInfo();
        incognitoEditor.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        GboardManualIncognitoRuntime.onInputStarting(sealedIme, incognitoEditor);

        GboardManualIncognitoSessionPolicy latched = GboardManualIncognitoRuntime.sessionForTests();
        Assert.assertTrue("stockRequestedAtStart must latch under Direct Boot",
                latched.stockRequestedAtStart);
        Assert.assertFalse(latched.manualApplied);

        EditorInfo normalEditor = new EditorInfo();
        GboardManualIncognitoRuntime.onInputStarting(sealedIme, normalEditor);
        Assert.assertFalse(GboardManualIncognitoRuntime.sessionForTests().stockRequestedAtStart);
    }

    private static final class SealedStorageContext extends ContextWrapper {
        SealedStorageContext(Context base) {
            super(base);
        }

        @Override
        public Context getApplicationContext() {
            return this;
        }

        @Override
        public SharedPreferences getSharedPreferences(String name, int mode) {
            throw new IllegalStateException(
                    "SharedPreferences in credential encrypted storage are not available "
                            + "until after user (id 0) is unlocked");
        }
    }
}
