import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.util.SizeF;
import android.view.View;
import app.mrcool.extension.smartlauncher.BudsStackSizing;
import app.mrcool.extension.smartlauncher.WidgetSizing;
import ginlemon.flower.widgets.stack.StackWidget;

import java.util.List;

final class WidgetSizingStackJvmTest {
    private static final int ID = 77;
    private static final String BUDS = "com.samsung.accessory.paranmgr";

    static void run() {
        StackWidget stack = new StackWidget();
        stack.getResources().getDisplayMetrics().density = 3f;
        stack.width = 186;
        stack.height = 192;
        AppWidgetManager manager = AppWidgetManager.getInstance(stack.getContext());
        manager.info = new AppWidgetProviderInfo();
        manager.info.provider = new ComponentName(BUDS, "BudsProvider");
        manager.options.clear();
        manager.optionUpdates = 0;

        check(BudsStackSizing.updateBudsStackSize(stack, ID), "Buds stack handled");
        stack.width = 954;
        stack.runPosted();
        checkSize(manager, 316, 62, "late callback reads live 4x1 stack");

        View pager = new View();
        pager.parent = stack;
        AppWidgetHostView host = new AppWidgetHostView();
        host.id = ID;
        host.info = manager.info;
        host.parent = pager;
        host.width = 186;
        host.height = 192;
        check(BudsStackSizing.updateBudsHostSize(host), "compact pager child intercepted");
        stack.runPosted();
        check(manager.optionUpdates == 1, "repeated child refresh avoids a provider update loop");

        WidgetSizing.updateBudsSize(manager, ID, 60, 62);
        BudsStackSizing.updateBudsHostSize(host);
        stack.runPosted();
        checkSize(manager, 316, 62, "page refresh repairs stale compact options");

        stack.width = 186;
        BudsStackSizing.updateBudsStackSize(stack, ID);
        stack.runPosted();
        checkSize(manager, 60, 62, "an intentional stack resize still works");

        stack.width = 954;
        BudsStackSizing.updateBudsStackSize(stack, ID);
        stack.attached = false;
        stack.runPosted();
        checkSize(manager, 60, 62, "detached stack cannot overwrite options");
        host.attached = false;
        host.parent = null;
        check(BudsStackSizing.updateBudsHostSize(host), "detached child measurement suppressed");
        host.attached = true;
        check(!BudsStackSizing.updateBudsHostSize(host), "standalone Buds keeps normal measurement");

        stack.attached = true;
        host.parent = pager;
        BudsStackSizing.updateBudsStackSize(stack, ID);
        manager.info.provider = new ComponentName("other.package", "Provider");
        stack.runPosted();
        checkSize(manager, 60, 62, "provider is rechecked before publishing");
        check(!BudsStackSizing.updateBudsStackSize(stack, ID), "other stack members keep stock sizing");
        check(!BudsStackSizing.updateBudsHostSize(host), "other hosts keep stock sizing");
        System.out.println("PASS stacked Buds sizing and refresh scenarios");
    }

    private static void checkSize(AppWidgetManager manager, int width, int height, String message) {
        check(manager.options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES)
                .equals(List.of(new SizeF(width, height)))
                && manager.options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) == width
                && manager.options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH) == width
                && manager.options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) == height
                && manager.options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT) == height, message);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
