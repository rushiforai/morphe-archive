package app.variablenine.archive.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AuthenticatorDescription;
import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAccountManager;

/** Reading the signed-in accounts from a simulated Android, the way the Reddit app keeps them. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class OnAndroidOwnTest {

    private Context context;
    private ShadowAccountManager android;

    @Before
    public void setUp() {
        Own.reset();
        context = RuntimeEnvironment.getApplication();
        android = shadowOf(AccountManager.get(context));
        Own.attach(context);
    }

    @After
    public void tearDown() {
        Own.reset();
    }

    private void theAppKeepsItsAccountsAs(String kind) {
        android.addAuthenticator(new AuthenticatorDescription(kind, context.getPackageName(), 0, 0, 0, 0));
    }

    @Test
    public void theAccountsOfTheAppAreThePersonsOwn() {
        android.addAuthenticator(new AuthenticatorDescription("com.example.mail", "com.example.mail", 0, 0, 0, 0));
        theAppKeepsItsAccountsAs("the.apps.own.kind");
        // The app keeps two entries that are no accounts, for nobody and for looking around unseen.
        android.addAccount(new Account("Reddit for Android", "the.apps.own.kind"));
        android.addAccount(new Account("Reddit Incognito", "the.apps.own.kind"));
        android.addAccount(new Account("Some_One", "the.apps.own.kind"));
        android.addAccount(new Account("Second_Account", "the.apps.own.kind"));
        android.addAccount(new Account("Mail_Name", "com.example.mail"));

        assertTrue(Own.is("Some_One"));
        assertTrue(Own.is("some_one"));
        assertTrue(Own.is("SECOND_ACCOUNT"));
        // Another app's account under the same name as a Reddit user is nothing to go by.
        assertFalse(Own.is("Mail_Name"));
        assertFalse(Own.is("Somebody_Else"));
    }

    @Test
    public void anAccountThatSignsInLaterIsSeenAtOnce() {
        theAppKeepsItsAccountsAs("the.apps.own.kind");
        assertFalse(Own.is("Some_One"));
        android.addAccount(new Account("Some_One", "the.apps.own.kind"));
        assertTrue(Own.is("Some_One"));
    }

    @Test
    public void whatTheAppSaidAboutAProfileCounts() {
        theAppKeepsItsAccountsAs("the.apps.own.kind");
        assertFalse(Own.is("Some_One"));
        Own.said("Some_One", true);
        assertTrue(Own.is("some_one"));
        // One request that says otherwise does not undo that.
        Own.said("SOME_ONE", false);
        assertTrue(Own.is("Some_One"));
    }

    @Test
    public void whereNothingTellsAProfileCountsAsThePersonsOwn() {
        // The app keeps no accounts with Android that could be found.
        assertTrue(Own.is("Somebody_Else"));
        // Unless the app itself said whose the profile is.
        Own.said("Somebody_Else", false);
        assertFalse(Own.is("somebody_else"));
        assertTrue(Own.is("A_Third_One"));
        assertTrue(Own.is(null));
    }
}
