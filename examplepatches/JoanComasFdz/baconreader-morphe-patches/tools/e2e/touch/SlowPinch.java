// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

import android.os.SystemClock;
import android.view.InputDevice;
import android.view.InputEvent;
import android.view.MotionEvent;
import java.lang.reflect.Method;

/**
 * A pinch whose first finger rests before the second lands, which Appium can't play: UiAutomator2 gives the second
 * finger's down its own time as the gesture's down time, and Android drops the rest of the gesture ("Down time went
 * backwards"), then every injected touch after it ("pointers already down"). This injects the gesture as Android's
 * input command does, from adb's shell: built into build/e2e/touch.jar by tools/e2e/touch/build.sh, then
 * {@code CLASSPATH=<jar> app_process /system/bin SlowPinch <x> <y> <rest ms> <start> <end>}: the first finger lands
 * <start> pixels left of (x, y) and rests, then the second lands <start> pixels right of it, and the two move apart to
 * <end> pixels each side, and lift.
 */
public final class SlowPinch {
    public static void main(String[] args) throws Exception {
        int x = Integer.parseInt(args[0]), y = Integer.parseInt(args[1]);
        long rest = Long.parseLong(args[2]);
        int start = Integer.parseInt(args[3]), end = Integer.parseInt(args[4]);
        Object manager; Method inject;
        try {
            Class<?> global = Class.forName("android.hardware.input.InputManagerGlobal");
            manager = global.getMethod("getInstance").invoke(null);
            inject = global.getMethod("injectInputEvent", InputEvent.class, int.class);
        } catch (ClassNotFoundException e) {
            Class<?> im = Class.forName("android.hardware.input.InputManager");
            manager = im.getMethod("getInstance").invoke(null);
            inject = im.getMethod("injectInputEvent", InputEvent.class, int.class);
        }
        long down = SystemClock.uptimeMillis();
        send(inject, manager, down, MotionEvent.ACTION_DOWN, new float[] {x - start}, y);
        Thread.sleep(rest);
        int steps = 10;
        send(inject, manager, down, MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT), new float[] {x - start, x + start}, y);
        for (int i = 1; i <= steps; i++) {
            float d = start + (end - start) * i / (float) steps;
            Thread.sleep(30);
            send(inject, manager, down, MotionEvent.ACTION_MOVE, new float[] {x - d, x + d}, y);
        }
        send(inject, manager, down, MotionEvent.ACTION_POINTER_UP | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT), new float[] {x - end, x + end}, y);
        send(inject, manager, down, MotionEvent.ACTION_UP, new float[] {x - end}, y);
    }

    private static void send(Method inject, Object manager, long down, int action, float[] xs, float y) throws Exception {
        int count = xs.length;
        MotionEvent.PointerProperties[] properties = new MotionEvent.PointerProperties[count];
        MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[count];
        for (int i = 0; i < count; i++) {
            properties[i] = new MotionEvent.PointerProperties();
            properties[i].id = i;
            properties[i].toolType = MotionEvent.TOOL_TYPE_FINGER;
            coords[i] = new MotionEvent.PointerCoords();
            coords[i].x = xs[i];
            coords[i].y = y;
            coords[i].pressure = 1f;
            coords[i].size = 1f;
        }
        MotionEvent event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, count, properties, coords,
                0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0);
        // 2: wait until the app has handled it.
        if (!(Boolean) inject.invoke(manager, event, 2)) throw new IllegalStateException("Android refused " + event);
        event.recycle();
    }
}
