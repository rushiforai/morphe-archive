package dev.jason.gboardpatches.extension.autofill;

import android.content.Context;
import android.view.inputmethod.InputConnection;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public class GboardAutofillRuntimeTest {

    @Before
    public void setUp() {
        GboardAutofillRuntime.resetForTest();
    }

    @Test
    public void triggersNativeAutofillContextMenuAction() {
        List<Integer> actions = new ArrayList<>();
        InputConnection ic = proxyConnection(actions, true);

        assertTrue(GboardAutofillRuntime.triggerNativeAutofill(ic));
        assertEquals(1, actions.size());
        assertEquals(Integer.valueOf(android.R.id.autofill), actions.get(0));
    }

    @Test
    public void returnsFalseWhenEditorRejectsAutofillOrConnectionNull() {
        List<Integer> actions = new ArrayList<>();
        InputConnection ic = proxyConnection(actions, false);

        assertFalse(GboardAutofillRuntime.triggerNativeAutofill(ic));
        assertFalse(GboardAutofillRuntime.triggerNativeAutofill(null));
    }

    @Test
    public void parsesAutofillServicePackageNamesForBitwardenGoogleAndSamsungPass() {
        assertEquals("com.x8bit.bitwarden",
                GboardAutofillRuntime.parsePackageFromServiceString(
                        "com.x8bit.bitwarden/com.x8bit.bitwarden.Autofill.AutofillService"));
        assertEquals("com.google.android.gms",
                GboardAutofillRuntime.parsePackageFromServiceString(
                        "com.google.android.gms/.autofill.service.AutofillService"));
        assertEquals("com.samsung.android.samsungpassautofill",
                GboardAutofillRuntime.parsePackageFromServiceString(
                        "com.samsung.android.samsungpassautofill/.AutofillServiceMain"));
        assertNull(GboardAutofillRuntime.parsePackageFromServiceString(null));
        assertNull(GboardAutofillRuntime.parsePackageFromServiceString("   "));
    }

    @Test
    public void settingsDefaultToDisabledAndPersistChanges() {
        Context context = RuntimeEnvironment.getApplication();
        assertFalse(GboardAutofillSettings.isEnabled(context));
        assertTrue(GboardAutofillSettings.isOpenProviderFallbackEnabled(context));

        GboardAutofillSettings.setEnabled(context, true);
        GboardAutofillSettings.setOpenProviderFallbackEnabled(context, false);

        assertTrue(GboardAutofillSettings.isEnabled(context));
        assertFalse(GboardAutofillSettings.isOpenProviderFallbackEnabled(context));
    }

    private static InputConnection proxyConnection(List<Integer> recordedActions, boolean result) {
        return (InputConnection) Proxy.newProxyInstance(
                GboardAutofillRuntimeTest.class.getClassLoader(),
                new Class<?>[] {InputConnection.class},
                (proxy, method, args) -> {
                    if ("performContextMenuAction".equals(method.getName())) {
                        recordedActions.add((Integer) args[0]);
                        return result;
                    }
                    return null;
                });
    }
}
