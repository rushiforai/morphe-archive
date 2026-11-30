/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-29.
 */

package app.morphe.extension.youtube.patches.general;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.app.Application;
import android.content.pm.PackageInfo;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ToolbarButtonOrderPatchTest {
    private Application application;
    private LinearLayout menu;

    @Before
    public void setUp() throws Exception {
        application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, application);

        Settings.TOOLBAR_BUTTON_ORDER.save("");
        menu = new LinearLayout(application);
    }

    /** A toolbar child like YouTube's: a wrapper with the registered button view somewhere inside it. */
    private View wrappedButton(ToolbarButton button) {
        FrameLayout wrapper = new FrameLayout(application);
        FrameLayout inner = new FrameLayout(application);
        wrapper.addView(inner);
        ToolbarButtonOrderPatch.register(inner, button);
        menu.addView(wrapper);
        return wrapper;
    }

    /** A toolbar child that is the registered view itself, like the Ghost mode group. */
    private View directButton(ToolbarButton button) {
        View view = new LinearLayout(application);
        ToolbarButtonOrderPatch.register(view, button);
        menu.addView(view);
        return view;
    }

    private View unmanagedChild() {
        View view = new View(application);
        menu.addView(view);
        return view;
    }

    private List<View> children() {
        List<View> children = new ArrayList<>();
        for (int i = 0; i < menu.getChildCount(); i++) {
            children.add(menu.getChildAt(i));
        }
        return children;
    }

    private void order() {
        ToolbarButtonOrderPatch.orderToolbarButtons(menu);
    }

    @Test
    public void emptySettingLeavesTheChildrenAsTheyAre() {
        View cast = wrappedButton(ToolbarButton.CAST);
        View ghost = directButton(ToolbarButton.GHOST);
        View search = wrappedButton(ToolbarButton.SEARCH);

        order();

        assertEquals(List.of(cast, ghost, search), children());
    }

    @Test
    public void movesGhostFirstAndSearchLastAcrossWrapperAndDirectChildren() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View notifications = wrappedButton(ToolbarButton.NOTIFICATIONS);
        View ghost = directButton(ToolbarButton.GHOST);
        View search = wrappedButton(ToolbarButton.SEARCH);
        View settings = wrappedButton(ToolbarButton.SETTINGS);
        Settings.TOOLBAR_BUTTON_ORDER.save("ghost,create,notifications,settings,search");

        order();

        assertEquals(List.of(ghost, create, notifications, settings, search), children());
    }

    @Test
    public void childrenThatAreNotButtonsKeepTheirSlot() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View companion = unmanagedChild();
        View search = wrappedButton(ToolbarButton.SEARCH);
        View overflow = unmanagedChild();
        Settings.TOOLBAR_BUTTON_ORDER.save("search,create");

        order();

        assertEquals(List.of(search, companion, create, overflow), children());
    }

    @Test
    public void hiddenButtonsStayHiddenAndKeepTheirOwnState() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View search = wrappedButton(ToolbarButton.SEARCH);
        search.setVisibility(View.GONE);
        Settings.TOOLBAR_BUTTON_ORDER.save("search,create");

        order();

        assertEquals(List.of(search, create), children());
        assertEquals(View.GONE, search.getVisibility());
        assertEquals(View.VISIBLE, create.getVisibility());
    }

    @Test
    public void orderingAgainChangesNothing() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View ghost = directButton(ToolbarButton.GHOST);
        View search = wrappedButton(ToolbarButton.SEARCH);
        Settings.TOOLBAR_BUTTON_ORDER.save("search,ghost,create");

        order();
        List<View> once = children();
        order();

        assertEquals(List.of(search, ghost, create), once);
        assertEquals(once, children());
    }

    @Test
    public void putsTheOrderBackAfterTheMenuRebuildsInItsOwnOrder() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View search = wrappedButton(ToolbarButton.SEARCH);
        Settings.TOOLBAR_BUTTON_ORDER.save("search,create");
        order();
        assertEquals(List.of(search, create), children());

        // ActionMenuPresenter.updateMenuView sorts the children into menu order again.
        menu.removeAllViews();
        menu.addView(create);
        menu.addView(search);
        order();

        assertEquals(List.of(search, create), children());
    }

    @Test
    public void aChangedOrderStartsFromTheOrderTheMenuBuilt() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View notifications = wrappedButton(ToolbarButton.NOTIFICATIONS);
        View search = wrappedButton(ToolbarButton.SEARCH);

        Settings.TOOLBAR_BUTTON_ORDER.save("search,create");
        order();
        assertEquals(List.of(search, notifications, create), children());

        // Create is no longer in the order, so it goes back to where the menu had it.
        Settings.TOOLBAR_BUTTON_ORDER.save("search,notifications");
        order();
        assertEquals(List.of(create, search, notifications), children());
    }

    @Test
    public void resetPutsBackTheOrderTheMenuBuilt() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View ghost = directButton(ToolbarButton.GHOST);
        View search = wrappedButton(ToolbarButton.SEARCH);

        Settings.TOOLBAR_BUTTON_ORDER.save("search,ghost,create");
        order();
        assertEquals(List.of(search, ghost, create), children());

        Settings.TOOLBAR_BUTTON_ORDER.save("");
        order();
        assertEquals(List.of(create, ghost, search), children());

        // Nothing is remembered any more, and the default order does not touch the toolbar.
        menu.removeAllViews();
        menu.addView(search);
        menu.addView(create);
        menu.addView(ghost);
        order();
        assertEquals(List.of(search, create, ghost), children());
    }

    @Test
    public void resetAfterTheMenuRebuiltKeepsTheRebuiltOrder() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View notifications = wrappedButton(ToolbarButton.NOTIFICATIONS);
        View search = wrappedButton(ToolbarButton.SEARCH);
        Settings.TOOLBAR_BUTTON_ORDER.save("search,create");
        order();
        assertEquals(List.of(search, notifications, create), children());

        // The menu rebuilds in its own order, which is another order than the one the pass left.
        menu.removeAllViews();
        menu.addView(notifications);
        menu.addView(create);
        menu.addView(search);
        Settings.TOOLBAR_BUTTON_ORDER.save("");
        order();

        assertEquals(List.of(notifications, create, search), children());
    }

    @Test
    public void anOrderThatMatchesTheMenuMovesNothingAndRemembersNothing() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View search = wrappedButton(ToolbarButton.SEARCH);

        Settings.TOOLBAR_BUTTON_ORDER.save("create,search");
        order();
        assertEquals(List.of(create, search), children());

        // The menu rebuilds in another order, and Reset has nothing of the old order to put back.
        menu.removeAllViews();
        menu.addView(search);
        menu.addView(create);
        Settings.TOOLBAR_BUTTON_ORDER.save("");
        order();
        assertEquals(List.of(search, create), children());
    }

    @Test
    public void buttonsThatAreNotOnThisToolbarAreIgnored() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View search = wrappedButton(ToolbarButton.SEARCH);
        // A button of another toolbar, and a button that is no longer in a toolbar.
        LinearLayout otherMenu = new LinearLayout(application);
        FrameLayout otherButton = new FrameLayout(application);
        otherMenu.addView(otherButton);
        ToolbarButtonOrderPatch.register(otherButton, ToolbarButton.GHOST);
        ToolbarButtonOrderPatch.register(new View(application), ToolbarButton.CAST);
        Settings.TOOLBAR_BUTTON_ORDER.save("ghost,cast,search,create");

        order();

        assertEquals(List.of(search, create), children());
        assertSame(otherMenu, otherButton.getParent());
    }

    @Test
    public void malformedSettingDoesNothing() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View search = wrappedButton(ToolbarButton.SEARCH);

        for (String malformed : List.of(",", " , , ", "§§§", "search;create", ",,,unknown,,")) {
            Settings.TOOLBAR_BUTTON_ORDER.save(malformed);
            order();
            assertEquals(malformed, List.of(create, search), children());
        }
    }

    @Test
    public void aViewThatBecomesAnotherButtonIsRegisteredAsTheLastOne() {
        View create = wrappedButton(ToolbarButton.CREATE);
        View second = wrappedButton(ToolbarButton.SEARCH);
        ViewGroup wrapper = (ViewGroup) second;
        View inner = wrapper.getChildAt(0);
        ToolbarButtonOrderPatch.register(inner, ToolbarButton.NOTIFICATIONS);
        Settings.TOOLBAR_BUTTON_ORDER.save("notifications,create");

        order();

        assertEquals(List.of(second, create), children());
    }

    @Test
    public void onToolbarButtonRegistersByIconName() {
        View create = wrappedButton(ToolbarButton.CREATE);
        FrameLayout searchWrapper = new FrameLayout(application);
        FrameLayout searchInner = new FrameLayout(application);
        searchWrapper.addView(searchInner);
        menu.addView(searchWrapper);
        ToolbarButtonOrderPatch.onToolbarButton("SEARCH_CAIRO", searchInner);
        Settings.TOOLBAR_BUTTON_ORDER.save("search,create");

        order();

        assertEquals(List.of(searchWrapper, create), children());
    }

    @Test
    public void onToolbarButtonForgetsAViewThatIsDrawnWithAnIconThatIsNotManaged() {
        View create = wrappedButton(ToolbarButton.CREATE);
        FrameLayout otherWrapper = new FrameLayout(application);
        FrameLayout otherInner = new FrameLayout(application);
        otherWrapper.addView(otherInner);
        menu.addView(otherWrapper);
        ToolbarButtonOrderPatch.onToolbarButton("SEARCH_CAIRO", otherInner);
        ToolbarButtonOrderPatch.onToolbarButton("YOUTUBE_LOGO", otherInner);
        Settings.TOOLBAR_BUTTON_ORDER.save("search,create");

        order();

        assertEquals(List.of(create, otherWrapper), children());
    }
}
