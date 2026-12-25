/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.ui;

import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class FoldableRestoreTest {
    private final FrameLayout host = new FrameLayout(RuntimeEnvironment.getApplication());
    private final View inbox = new View(host.getContext()), chat = new View(host.getContext());
    private final FrameLayout.LayoutParams nativeInbox = new FrameLayout.LayoutParams(271, 510, Gravity.BOTTOM | Gravity.END);
    private final FrameLayout.LayoutParams nativeChat = new FrameLayout.LayoutParams(391, 505, Gravity.CENTER);

    private void setup() {
        host.layout(0, 0, 900, 600);
        host.setPadding(10, 0, 10, 0);
        nativeInbox.setMargins(17, 4, 12, 6);
        nativeChat.setMarginStart(25);
        inbox.setVisibility(View.GONE);
        host.addView(inbox, nativeInbox);
        host.addView(chat, nativeChat);
    }
    private void update(boolean enabled) {
        DualPaneFoldableLayout.layout(host, host, inbox, chat, 1f, false, enabled);
    }
    private void restored() {
        assertSame(nativeInbox, inbox.getLayoutParams());
        assertSame(nativeChat, chat.getLayoutParams());
        assertEquals(17, nativeInbox.leftMargin);
        assertEquals(25, nativeChat.getMarginStart());
        assertEquals(Gravity.BOTTOM | Gravity.END, nativeInbox.gravity);
        assertEquals(View.GONE, inbox.getVisibility());
        assertEquals(2, host.getChildCount());
    }
    @Test public void disabledIsNoOpAndRepeatedSplitIsStable() {
        setup(); update(false); restored(); update(true);
        assertEquals(880, inbox.getLayoutParams().width + chat.getLayoutParams().width);
        assertEquals(View.VISIBLE, inbox.getVisibility());
        assertEquals(3, host.getChildCount());
        Object first = inbox.getLayoutParams();
        update(true);
        assertSame(first, inbox.getLayoutParams());
        assertEquals(3, host.getChildCount());
        update(false); restored();
    }
    @Test public void foldingAndMissingPaneRestoreOriginalValues() {
        setup(); update(true); host.layout(0, 0, 659, 600); update(true); restored();
        host.layout(0, 0, 660, 600); update(true); assertEquals(3, host.getChildCount());
        DualPaneFoldableLayout.layout(host, host, inbox, null, 1f, false, true); restored();
    }
    @Test public void hostReplacementWinsOverOldSnapshot() {
        setup(); update(true);
        FrameLayout.LayoutParams replacement = new FrameLayout.LayoutParams(100, 300);
        chat.setLayoutParams(replacement); update(false);
        assertSame(replacement, chat.getLayoutParams());
        assertSame(nativeInbox, inbox.getLayoutParams());
        assertEquals(2, host.getChildCount());
    }
}
