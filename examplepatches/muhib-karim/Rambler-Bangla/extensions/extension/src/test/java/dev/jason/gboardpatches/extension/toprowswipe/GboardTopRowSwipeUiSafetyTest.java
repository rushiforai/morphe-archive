package dev.jason.gboardpatches.extension.toprowswipe;
import android.view.View;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import java.util.concurrent.atomic.AtomicInteger;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarUiSafety;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) public final class GboardTopRowSwipeUiSafetyTest {
    @Test public void failingCallbacksDoNotReachTheHost() {
        View view = new View(RuntimeEnvironment.getApplication()); AtomicInteger calls = new AtomicInteger();
        GboardTopRowSwipeUiSafety.click("click", ignored -> {
            calls.incrementAndGet(); throw new IllegalStateException("click");
        }).onClick(view);
        GboardTopRowSwipeUiSafety.dialogClick("dialog", (dialog, which) -> {
            calls.incrementAndGet(); throw new IllegalStateException("dialog");
        }).onClick(null, 0);
        GboardTopRowSwipeUiSafety.show("show", dialog -> {
            calls.incrementAndGet(); throw new IllegalStateException("show");
        }).onShow(null);
        GboardTopRowSwipeUiSafety.dismiss("dismiss", dialog -> {
            calls.incrementAndGet(); throw new IllegalStateException("dismiss");
        }).onDismiss(null);
        GboardTopRowSwipeUiSafety.runnable("runnable", () -> {
            calls.incrementAndGet(); throw new IllegalStateException("runnable");
        }).run();
        assertEquals(5, calls.get());
    }
    @Test public void failingGestureCallbacksReportUnhandled() {
        View view = new View(RuntimeEnvironment.getApplication());
        assertFalse(GboardTopRowSwipeUiSafety.longClick("long", ignored -> {
            throw new IllegalStateException("long");
        }).onLongClick(view));
        assertFalse(GboardTopRowSwipeUiSafety.touch("touch", (ignored, event) -> {
            throw new IllegalStateException("touch");
        }).onTouch(view, null));
        assertTrue(GboardTopRowSwipeUiSafety.longClick("long", ignored -> true).onLongClick(view));
    }
    @Test public void nullListenersStayNull() {
        assertNull(GboardTopRowSwipeUiSafety.click("click", null)); assertNull(GboardTopRowSwipeUiSafety.dialogClick("dialog", null));
        assertNull(GboardTopRowSwipeUiSafety.runnable("runnable", null));
    }
    @Test public void secondToolbarBoundarySwallowsFailures() {
        View view = new View(RuntimeEnvironment.getApplication()); AtomicInteger calls = new AtomicInteger();
        GboardSecondToolbarUiSafety.click("click", ignored -> {
            calls.incrementAndGet(); throw new IllegalStateException("click");
        }).onClick(view);
        assertEquals(1, calls.get());
    }
}
