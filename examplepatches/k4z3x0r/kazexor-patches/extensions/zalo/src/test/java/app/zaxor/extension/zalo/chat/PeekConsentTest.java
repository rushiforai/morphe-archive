/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Looper;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class PeekConsentTest {
    @Test public void accountMustRemainKnownAndUnchanged() {
        assertFalse(ChatPeekPreview.sameAccount(null, null));
        assertFalse(ChatPeekPreview.sameAccount("0", "0"));
        assertFalse(ChatPeekPreview.sameAccount(" ", " "));
        assertFalse(ChatPeekPreview.sameAccount("a", "b"));
        assertTrue(ChatPeekPreview.sameAccount("a", "a"));
    }
    @Test public void onlyFreshPositiveChoiceCanRequestOneReceipt() {
        var controller = Robolectric.buildActivity(Activity.class).setup();
        Activity a = controller.get();
        AtomicBoolean current = new AtomicBoolean(true);
        AtomicInteger calls = new AtomicInteger();
        for (int attempt = 0; attempt < 4; attempt++) {
            current.set(true);
            ChatPeekPreview.confirmReceipt(a, false, current::get, calls::incrementAndGet);
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            assertTrue(dialog.isShowing());
            assertEquals(0, calls.get());
            if (attempt == 0) dialog.cancel();
            else if (attempt == 1) dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            else {
                current.set(attempt == 3);
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            }
            shadowOf(Looper.getMainLooper()).idle();
            assertEquals(attempt == 3 ? 1 : 0, calls.get());
        }
        controller.pause().stop().destroy();
    }
}
