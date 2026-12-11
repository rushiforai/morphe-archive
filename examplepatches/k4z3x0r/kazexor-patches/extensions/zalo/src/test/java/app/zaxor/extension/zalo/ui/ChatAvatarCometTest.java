/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Canvas;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;

public class ChatAvatarCometTest {

    private static final class RecordingCanvas extends Canvas {
        final AtomicInteger restoreCalls = new AtomicInteger(0);

        @Override
        public void restore() {
            restoreCalls.incrementAndGet();
        }
    }

    private static class BaseBoundsNode {
        @SuppressWarnings("unused")
        int l = 84;
        @SuppressWarnings("unused")
        int m = 84;
    }

    private static final class DerivedAvatarNode extends BaseBoundsNode {
    }

    @Test
    public void clampColorAndNamesStayWithinPalette() {
        assertTrue(ChatAvatarComet.colorCount() >= 5);
        assertEquals(0, ChatAvatarComet.clampColor(-1));
        assertEquals(0, ChatAvatarComet.clampColor(99));
        assertEquals(3, ChatAvatarComet.clampColor(3));
        assertFalse(ChatAvatarComet.colorName(2, true).isEmpty());
        assertFalse(ChatAvatarComet.colorName(2, false).isEmpty());
    }

    @Test
    public void activeRowRestoreAlwaysCallsCanvasRestoreEvenWhenViewAbsent() {
        RecordingCanvas canvas = new RecordingCanvas();
        ChatAvatarComet.beginRowDraw(null);
        ChatAvatarComet.drawActiveRowAvatarAndRestore(canvas);
        assertEquals(1, canvas.restoreCalls.get());

        // Calling again after consumption must still restore cleanly without throwing.
        ChatAvatarComet.drawActiveRowAvatarAndRestore(canvas);
        assertEquals(2, canvas.restoreCalls.get());
    }

    @Test
    public void listAvatarBoundsReflectionFallbackHandlesDerivedNodeWithoutThrowing() {
        RecordingCanvas canvas = new RecordingCanvas();
        DerivedAvatarNode node = new DerivedAvatarNode();
        ChatAvatarComet.beginListAvatarDraw(node, canvas);
        ChatAvatarComet.drawActiveListAvatar();
        // Second call after clear is a safe no-op.
        ChatAvatarComet.drawActiveListAvatar();
        // Direct 2-arg call with null or unmapped avatar is a safe no-op.
        ChatAvatarComet.drawListAvatar(node, canvas);
        ChatAvatarComet.drawListAvatar(null, canvas);
        assertEquals(0, canvas.restoreCalls.get());
    }
}
