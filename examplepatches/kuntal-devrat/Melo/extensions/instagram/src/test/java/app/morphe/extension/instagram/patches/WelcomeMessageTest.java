/*
 * Copyright (C) 2026 Meloneko contributors
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.util.ReflectionHelpers;

import java.util.Calendar;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class WelcomeMessageTest {
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        Utils.setContext(context);
        ShadowAlertDialog.reset();
        prefs().edit().clear().apply();
        Pref.setFirstTimePiko(false);
    }

    @After
    public void tearDown() {
        ShadowAlertDialog.reset();
        ReflectionHelpers.setField(ReflectionHelpers.getStaticField(SharedPref.class, "INSTANCE"), "sp", null);
    }

    private SharedPreferences prefs() {
        return context.getSharedPreferences(Constants.SHARED_PREF_NAME, Context.MODE_PRIVATE);
    }

    private static Calendar date(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month);
        cal.set(Calendar.DAY_OF_MONTH, day);
        return cal;
    }

    @Test
    public void matchesOnlyJanuaryFirst2027() {
        assertFalse(WelcomeMessage.isNewYear2027(2026, Calendar.DECEMBER, 31));
        assertTrue(WelcomeMessage.isNewYear2027(2027, Calendar.JANUARY, 1));
        assertFalse(WelcomeMessage.isNewYear2027(2027, Calendar.JANUARY, 2));
        assertFalse(WelcomeMessage.isNewYear2027(2028, Calendar.JANUARY, 1));
    }

    @Test
    public void skipsWhenFirstTimeOrAlreadyShown() {
        Calendar jan1 = date(2027, Calendar.JANUARY, 1);

        Pref.setFirstTimePiko(true);
        assertFalse(WelcomeMessage.shouldShowNewYear2027(context, jan1));

        Pref.setFirstTimePiko(false);
        assertTrue(WelcomeMessage.shouldShowNewYear2027(context, jan1));

        prefs().edit().putBoolean(WelcomeMessage.NEW_YEAR_2027_PREF_KEY, true).apply();
        assertFalse(WelcomeMessage.shouldShowNewYear2027(context, jan1));
    }

    @Test
    public void skipsOutsideJan1AndShowsOnceOnJan1() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        WelcomeMessage.openWelcomeMessage(activity, date(2026, Calendar.DECEMBER, 31));
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        assertFalse(prefs().getBoolean(WelcomeMessage.NEW_YEAR_2027_PREF_KEY, false));

        WelcomeMessage.openWelcomeMessage(activity, date(2027, Calendar.JANUARY, 2));
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        assertFalse(prefs().getBoolean(WelcomeMessage.NEW_YEAR_2027_PREF_KEY, false));

        WelcomeMessage.openWelcomeMessage(activity, date(2027, Calendar.JANUARY, 1));
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull(dialog);
        assertTrue(dialog.isShowing());
        assertTrue(prefs().getBoolean(WelcomeMessage.NEW_YEAR_2027_PREF_KEY, false));

        dialog.dismiss();
        ShadowAlertDialog.reset();

        WelcomeMessage.openWelcomeMessage(activity, date(2027, Calendar.JANUARY, 1));
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
    }

    @Test
    public void ignoresNullOrNonActivityContext() {
        Calendar jan1 = date(2027, Calendar.JANUARY, 1);
        WelcomeMessage.openWelcomeMessage(null, jan1);
        assertNull(ShadowAlertDialog.getLatestAlertDialog());

        WelcomeMessage.openWelcomeMessage(context, jan1);
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        assertFalse(prefs().getBoolean(WelcomeMessage.NEW_YEAR_2027_PREF_KEY, false));
    }
}
