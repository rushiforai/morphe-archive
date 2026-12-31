/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.view.MotionEvent;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class LocketHoldShutterTest {
    private final List<Boolean> cancellations = new ArrayList<>();
    private final LocketHoldShutter.PrimaryTouch touch = new LocketHoldShutter.PrimaryTouch(cancellations::add);

    @Test
    void secondaryDownRejectsNewHoldsEvenAfterTheSecondaryFingerLifts() {
        touch.onAction(MotionEvent.ACTION_DOWN, 7);
        assertTrue(touch.canWatch());

        touch.onAction(MotionEvent.ACTION_POINTER_DOWN, 2);
        assertFalse(touch.canWatch());
        touch.onAction(MotionEvent.ACTION_POINTER_UP, 2);
        assertFalse(touch.canWatch());
        assertTrue(cancellations.isEmpty());
        touch.onAction(MotionEvent.ACTION_UP, 7);

        touch.onAction(MotionEvent.ACTION_DOWN, 2);
        assertTrue(touch.canWatch());
    }

    @Test
    void primaryReleaseIsRecognizedWhileAnotherFingerRemains() {
        touch.onAction(MotionEvent.ACTION_DOWN, 7);
        assertTrue(touch.canWatch());

        touch.onAction(MotionEvent.ACTION_POINTER_DOWN, 2);
        assertTrue(touch.isHeld());
        touch.onAction(MotionEvent.ACTION_POINTER_UP, 7);
        assertFalse(touch.isHeld());
        assertFalse(touch.canWatch());
        assertEquals(List.of(false), cancellations);
        touch.onAction(MotionEvent.ACTION_UP, 2);
        assertEquals(List.of(false), cancellations);
    }

    @Test
    void singleFingerReleaseAndCancellationRemainDistinct() {
        touch.onAction(MotionEvent.ACTION_DOWN, 7);
        touch.onAction(MotionEvent.ACTION_MOVE, -1);
        assertTrue(touch.canWatch());
        touch.onAction(MotionEvent.ACTION_UP, 7);
        assertFalse(touch.isHeld());

        touch.onAction(MotionEvent.ACTION_DOWN, 7);
        touch.onAction(MotionEvent.ACTION_CANCEL, -1);
        assertFalse(touch.isHeld());

        touch.onAction(MotionEvent.ACTION_DOWN, 7);
        touch.end(true);
        assertFalse(touch.isHeld());
        touch.onAction(MotionEvent.ACTION_UP, 7);
        assertEquals(List.of(false, true, true), cancellations);
    }
}
