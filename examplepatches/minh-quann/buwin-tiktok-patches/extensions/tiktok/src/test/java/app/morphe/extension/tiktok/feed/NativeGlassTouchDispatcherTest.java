package app.morphe.extension.tiktok.feed;

import android.app.Activity;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.Window;
import app.morphe.extension.shared.Utils;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {30, 35, 37}, manifest = Config.NONE)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class NativeGlassTouchDispatcherTest {
    private ActivityController<Activity> controller;
    private Window window;
    private int nativeEvents;
    @Before public void setup() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        controller = Robolectric.buildActivity(Activity.class).setup();
        window = controller.get().getWindow();
        window.setCallback((Window.Callback) Proxy.newProxyInstance(Window.Callback.class.getClassLoader(),
                new Class<?>[]{Window.Callback.class}, (proxy, method, args) -> {
                    if (method.getName().equals("dispatchTouchEvent")) nativeEvents++;
                    return method.getReturnType() == boolean.class ? true : null;
                }));
    }
    @After public void close() { controller.close(); }
    private void send(int action, float x) {
        long now = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(now, now, action, x, 20, 0);
        try { assertTrue(window.getCallback().dispatchTouchEvent(event)); }
        finally { event.recycle(); }
    }
    static final class Target implements NativeGlassTouchDispatcher.Receiver {
        final ArrayList<Integer> events = new ArrayList<>();
        boolean shown = true;
        @Override public boolean dispatch(MotionEvent event) {
            if (!shown) return false;
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN && event.getX() > 100) return false;
            events.add(event.getActionMasked());
            return true;
        }
    }
    @Test public void holdsWholeDragBeforeNativePagerIncludingMovesOutsidePill() {
        Target target = new Target();
        NativeGlassTouchDispatcher.attach(window, target);
        send(MotionEvent.ACTION_DOWN, 20);
        send(MotionEvent.ACTION_MOVE, 300);
        send(MotionEvent.ACTION_MOVE, 10);
        send(MotionEvent.ACTION_UP, 10);
        assertEquals(java.util.List.of(0, 2, 2, 1), target.events);
        assertEquals(0, nativeEvents);
    }
    @Test public void gesturesStartingOutsidePillRemainNative() {
        Target target = new Target();
        NativeGlassTouchDispatcher.attach(window, target);
        send(MotionEvent.ACTION_DOWN, 300);
        send(MotionEvent.ACTION_MOVE, 20);
        send(MotionEvent.ACTION_UP, 20);
        assertEquals(3, nativeEvents);
        assertTrue(target.events.isEmpty());
    }
    @Test public void lateHostRebindCannotStealHeldGesture() {
        Target original = new Target(), replacement = new Target();
        NativeGlassTouchDispatcher.attach(window, original);
        send(MotionEvent.ACTION_DOWN, 20);
        NativeGlassTouchDispatcher.attach(window, replacement);
        send(MotionEvent.ACTION_MOVE, 70);
        send(MotionEvent.ACTION_UP, 70);
        assertEquals(java.util.List.of(0, 2, 1), original.events);
        assertTrue(replacement.events.isEmpty());
        send(MotionEvent.ACTION_DOWN, 20);
        send(MotionEvent.ACTION_UP, 20);
        assertEquals(java.util.List.of(0, 1), replacement.events);
        assertEquals(0, nativeEvents);
    }
    @Test public void hiddenHostFinishesStreamWithoutLeakingOrBlockingNextGesture() {
        Target target = new Target();
        NativeGlassTouchDispatcher.attach(window, target);
        send(MotionEvent.ACTION_DOWN, 20);
        target.shown = false;
        send(MotionEvent.ACTION_MOVE, 30);
        send(MotionEvent.ACTION_CANCEL, 30);
        assertEquals(0, nativeEvents);
        send(MotionEvent.ACTION_DOWN, 30);
        send(MotionEvent.ACTION_UP, 30);
        assertEquals(2, nativeEvents);
    }
    @Test public void duplicateAttachDoesNotWrapWindowAgain() {
        Target target = new Target();
        NativeGlassTouchDispatcher.attach(window, target);
        Window.Callback once = window.getCallback();
        NativeGlassTouchDispatcher.attach(window, target);
        assertSame(once, window.getCallback());
        send(MotionEvent.ACTION_DOWN, 20);
        send(MotionEvent.ACTION_UP, 20);
        assertEquals(2, target.events.size());
    }
}
