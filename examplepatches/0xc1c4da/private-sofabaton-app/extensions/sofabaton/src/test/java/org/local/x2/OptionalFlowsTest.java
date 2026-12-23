package org.local.x2;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import java.io.IOException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import sofabaton.backup.Host.*;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {26, 36}, shadows = FeaturePolicyTest.Selected.class,
        instrumentedPackages = "org.local.x2")
public class OptionalFlowsTest {
    @Before public void setUp() {
        FeaturePolicyTest.Selected.mask = 15;
        FeaturePolicy.init(RuntimeEnvironment.getApplication());
        FeaturePolicy.reset();
    }

    @After public void disconnect() {
        p90.OooO00o = null;
        d5.OooO00o = null;
    }

    @Test public void pendingRequestRetainsOriginAndCannotRestartAfterCancellation() throws Exception {
        var constructor = Catalogue.class.getDeclaredConstructor(Object.class, int.class);
        constructor.setAccessible(true);
        var ir = constructor.newInstance(new Object(), 1);
        var bt = constructor.newInstance(new Object(), 3);
        var unknown = constructor.newInstance(new Object(), 0);
        assertThrows(IOException.class, unknown::checkAttempt);
        ir.checkAttempt();
        FeaturePolicy.set(FeaturePolicy.Feature.IR, false);
        assertThrows(IOException.class, ir::checkAttempt);
        bt.checkAttempt();
        FeaturePolicy.set(FeaturePolicy.Feature.IR, true);
        assertFalse(ir.allowed());
        bt.cancel();
        assertThrows(IOException.class, bt::checkAttempt);
        assertTrue(Catalogue.enabled(1));
        assertTrue(Catalogue.enabled(3));
    }

    @Test public void noResumeAfterProcessDeathOrWhenDisconnected() {
        try (var screen = Robolectric.buildActivity(BackupActivity.class).create()) {
            assertTrue(screen.get().isFinishing());
        }
        connect();
        try (var screen = Robolectric.buildActivity(BackupActivity.class).create(new Bundle())) {
            assertTrue(screen.get().isFinishing());
        }
    }

    @Test public void localPickerCancellationRotationAndInvalidResult() {
        connect();
        try (var screen = Robolectric.buildActivity(BackupActivity.class).setup()) {
            BackupActivity activity = screen.get();
            Button export = button(activity, "x2_backup_export");
            assertTrue(export.performClick());
            var create = shadowOf(activity).getNextStartedActivityForResult();
            assertEquals(Intent.ACTION_CREATE_DOCUMENT, create.intent.getAction());
            assertTrue(create.intent.getBooleanExtra(Intent.EXTRA_LOCAL_ONLY, false));
            assertFalse(export.isEnabled());
            activity.onActivityResult(create.requestCode, Activity.RESULT_CANCELED, null);
            assertTrue(export.isEnabled());

            assertTrue(button(activity, "x2_backup_open").performClick());
            var open = shadowOf(activity).getNextStartedActivityForResult();
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, open.intent.getAction());
            assertTrue(open.intent.getBooleanExtra(Intent.EXTRA_LOCAL_ONLY, false));
            screen.recreate();
            activity = screen.get();
            assertFalse(activity.isFinishing());
            assertFalse(button(activity, "x2_backup_open").isEnabled());
            activity.onActivityResult(open.requestCode, Activity.RESULT_OK,
                    new Intent().setData(Uri.parse("file:///invalid")));
            assertTrue(button(activity, "x2_backup_open").isEnabled());
            assertNull(shadowOf(activity).getNextStartedActivityForResult());
        }
    }

    private static void connect() {
        p90.OooO00o = new q90();
        p90.OooO00o.OooO0Oo = true;
        d5.OooO00o = new s10() {
            @Override public boolean OooOOOO() { return true; }
        };
        var bean = new HubBean();
        bean.hardware_version = 3;
        bean.firmware_version = 16;
        bean.mac = "fixture";
        d5.OooO00o.OooO0OO = bean;
    }

    private static Button button(Activity activity, String key) {
        Button found = find(activity.findViewById(android.R.id.content), FeaturePolicy.text(activity, key));
        assertNotNull(key, found);
        return found;
    }

    private static Button find(View view, String text) {
        if (view instanceof Button button && text.contentEquals(button.getText())) return button;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                Button found = find(group.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
