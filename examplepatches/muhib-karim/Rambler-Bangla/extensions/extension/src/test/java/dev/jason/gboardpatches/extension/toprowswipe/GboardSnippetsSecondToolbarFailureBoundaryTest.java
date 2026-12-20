package dev.jason.gboardpatches.extension.toprowswipe;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageManager;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import dev.jason.gboardpatches.extension.accesspoint.GboardAccessPointContributionsRuntime;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarLifecycleRuntime;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarSettings;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarToggleAccessPointContribution;
import static org.junit.Assert.*;
/**
 * Every host-to-extension entry added for Snippets &amp; Scripts and Second Toolbar Row must keep
 * stock behaviour when its dependencies fail, without letting the failure reach Gboard.
 */
@RunWith(RobolectricTestRunner.class) public final class GboardSnippetsSecondToolbarFailureBoundaryTest {
    private final Context broken = new ContextWrapper(RuntimeEnvironment.getApplication()) {
        @Override public Context getApplicationContext() { throw new IllegalStateException("application context"); }
        @Override public PackageManager getPackageManager() { throw new IllegalStateException("package manager"); }
        @Override public ClassLoader getClassLoader() { throw new IllegalStateException("class loader"); }
    };
    @Test public void lifecycleEntriesSwallowBadReceivers() {
        GboardTopRowPanelRuntime.start(new Object()); GboardTopRowPanelRuntime.start(null); GboardTopRowPanelRuntime.end();
        GboardSecondToolbarLifecycleRuntime.start(new Object()); GboardSecondToolbarLifecycleRuntime.start(null);
        GboardSecondToolbarLifecycleRuntime.end();
    }
    @Test public void enabledChecksFallBackToStockWhenContextFails() {
        assertFalse(GboardTopRowPanelRuntime.isToolbarPanelEnabled(broken)); assertFalse(GboardTopRowPanelRuntime.isToolbarPanelEnabled(null));
        assertFalse(GboardSecondToolbarLifecycleRuntime.isToolbarToggleEnabled(broken));
        assertFalse(GboardSecondToolbarLifecycleRuntime.isToolbarToggleEnabled(null));
    }
    @Test public void accessPointContributionsKeepStockCatalog() {
        Set<String> stock = Set.of("stock_a", "stock_b");
        assertSame(stock, GboardTopRowPanelAccessPointContribution.INSTANCE.extendOrderCatalog(broken, stock));
        assertSame(stock, GboardSecondToolbarToggleAccessPointContribution.INSTANCE.extendOrderCatalog(broken, stock));
        assertSame(stock, GboardAccessPointContributionsRuntime.includeOrderCatalog(broken, stock)); Object notACollection = List.of("x").iterator();
        assertSame(notACollection, GboardTopRowPanelAccessPointContribution.INSTANCE.extendOrderCatalog(broken, notACollection));
    }
    @Test public void controllerCreationSurvivesForeignControllerAndBrokenContext() {
        GboardAccessPointContributionsRuntime.afterControllerCreated(new Object(), broken);
        GboardAccessPointContributionsRuntime.afterControllerCreated(null, null);
    }
    @Test public void visibleCountWriteFailsClosedWhenContextIsBroken() {
        assertFalse(GboardSecondToolbarSettings.writeVisibleCount(broken, 7)); assertFalse(GboardSecondToolbarSettings.writeVisibleCount(null, 0));
    }
}
