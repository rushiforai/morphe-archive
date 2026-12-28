package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Looper;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** Quick actions moves to the visible toolbar once, and never touches a toolbar the user arranged. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RamblerToolbarPlacementTest {
    private static final String QUICK = RamblerToolbarAccessPoint.QUICK_ACTIONS_TOKEN;
    private static final int VISIBLE = 3;

    private static List<String> defaults;
    private final Map<Field, Object> savedNames = new HashMap<Field, Object>();
    private Context context;

    /** Stands in for Gboard's toolbar, with the behaviour read from Gboard 18.8.3. */
    public static final class FakeSet extends LinkedHashSet<String> {
        public static FakeSet copy(Collection<?> values) {
            FakeSet set = new FakeSet();
            for (Object value : values) {
                set.add((String) value);
            }
            return set;
        }
    }

    public static final class FakeOrder {
        final List<String> tokens;
        final boolean customized;

        FakeOrder(List<String> tokens, boolean customized) {
            this.tokens = tokens;
            this.customized = customized;
        }

        boolean customized() {
            return customized;
        }
    }

    public static final class FakeOrderHelper {
        FakeSet catalog = FakeSet.copy(defaults);
        List<String> saved;
        FakeOrder order;
        int storedCount = VISIBLE;

        void storeCount(int count) {
            storedCount = count;
        }

        void reload() {
            List<String> tokens = new ArrayList<String>(
                    saved != null ? saved : defaults);
            tokens.retainAll(catalog);
            order = new FakeOrder(tokens, saved != null);
        }

        void save(List<String> tokens) {
            saved = tokens;
            order = new FakeOrder(tokens, true);
        }
    }

    public static final class FakeDescriptor {
        String token;

        public static FakeBuilder builder() {
            return new FakeBuilder();
        }
    }

    public static final class FakeBuilder {
        Icon icon;
        String label;
        private final FakeDescriptor built = new FakeDescriptor();

        void token(String token) {
            built.token = token;
        }

        void action(Runnable action) {
        }

        FakeDescriptor build() {
            return built;
        }
    }

    public static final class FakeController {
        final FakeOrderHelper helper = new FakeOrderHelper();
        final Map<String, FakeDescriptor> registered = new LinkedHashMap<String, FakeDescriptor>();
        boolean keyboardOpen = true;

        FakeController(List<String> saved) {
            helper.saved = saved;
            helper.reload();
            for (String token : helper.catalog) {
                FakeDescriptor descriptor = new FakeDescriptor();
                descriptor.token = token;
                registered.put(token, descriptor);
            }
        }

        void register(FakeDescriptor descriptor, boolean ignored) {
            registered.put(descriptor.token, descriptor);
            if (!helper.order.tokens.contains(descriptor.token)) {
                helper.order.tokens.add(descriptor.token);
            }
            refresh();
        }

        void remove(String token) {
            registered.remove(token);
        }

        void place(String token, int position, boolean inMenu) {
            assertFalse(inMenu);
            List<String> tokens = new ArrayList<String>(helper.order.tokens);
            tokens.remove(token);
            tokens.add(position, token);
            helper.save(tokens);
        }

        List<FakeDescriptor> buttons() {
            List<FakeDescriptor> result = new ArrayList<FakeDescriptor>();
            for (String token : helper.order.tokens) {
                if (registered.containsKey(token)) {
                    result.add(registered.get(token));
                }
            }
            return result;
        }

        void refresh() {
            if (keyboardOpen) {
                RamblerToolbarAccessPoint.onToolbarShown(this, count());
            }
        }

        int count() {
            return Math.min(helper.storedCount, VISIBLE);
        }

        List<String> visible() {
            List<String> result = new ArrayList<String>();
            for (FakeDescriptor descriptor : buttons().subList(0, count())) {
                result.add(descriptor.token);
            }
            return result;
        }
    }

    @Before
    public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        defaults = Arrays.asList("clipboard", "translate", "theme", "share");
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        for (Field field : RamblerDynamicConfig.class.getDeclaredFields()) {
            if (field.getName().startsWith("AP_")) {
                savedNames.put(field, field.get(null));
            }
        }
        RamblerDynamicConfig.AP_CONTROLLER_CLASS = FakeController.class.getName();
        RamblerDynamicConfig.AP_CONTROLLER_ORDER_HELPER_FIELD = "helper";
        RamblerDynamicConfig.AP_CONTROLLER_REGISTER_METHOD = "register";
        RamblerDynamicConfig.AP_ORDER_HELPER_CLASS = FakeOrderHelper.class.getName();
        RamblerDynamicConfig.AP_ORDER_HELPER_CATALOG_FIELD = "catalog";
        RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS = FakeSet.class.getName();
        RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD = "copy";
        RamblerDynamicConfig.AP_DESCRIPTOR_CLASS = FakeDescriptor.class.getName();
        RamblerDynamicConfig.AP_DESCRIPTOR_BUILDER_FACTORY_METHOD = "builder";
        RamblerDynamicConfig.AP_BUILDER_BASE_CLASS = FakeBuilder.class.getName();
        RamblerDynamicConfig.AP_BUILDER_CONCRETE_CLASS = FakeBuilder.class.getName();
        RamblerDynamicConfig.AP_BUILDER_TOKEN_METHOD = "token";
        RamblerDynamicConfig.AP_BUILDER_RUNNABLE_METHOD = "action";
        RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD = "build";
        RamblerDynamicConfig.AP_BUILDER_ICON_FIELD = "icon";
        RamblerDynamicConfig.AP_BUILDER_LABEL_FIELD = "label";
        RamblerDynamicConfig.AP_CONTROLLER_PLACE_METHOD = "place";
        RamblerDynamicConfig.AP_CONTROLLER_REFRESH_METHOD = "refresh";
        RamblerDynamicConfig.AP_CONTROLLER_BUTTONS_METHOD = "buttons";
        RamblerDynamicConfig.AP_CONTROLLER_REMOVE_METHOD = "remove";
        RamblerDynamicConfig.AP_ORDER_CLASS = FakeOrder.class.getName();
        RamblerDynamicConfig.AP_ORDER_HELPER_ORDER_FIELD = "order";
        RamblerDynamicConfig.AP_ORDER_CUSTOMIZED_METHOD = "customized";
        RamblerDynamicConfig.AP_ORDER_HELPER_RELOAD_METHOD = "reload";
        RamblerDynamicConfig.AP_ORDER_HELPER_STORE_COUNT_METHOD = "storeCount";
        RamblerToolbarAccessPoint.clearCacheForTesting();
        RamblerEnhancementsTest.setAllFeatureFlagsForUiTest(true);
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
    }

    @After
    public void tearDown() throws Exception {
        for (Map.Entry<Field, Object> entry : savedNames.entrySet()) {
            entry.getKey().set(null, entry.getValue());
        }
        RamblerToolbarAccessPoint.clearCacheForTesting();
        RamblerEnhancementsTest.setAllFeatureFlagsForUiTest(false);
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = false;
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    private FakeController openKeyboard(List<String> saved) {
        FakeController controller = new FakeController(saved);
        RamblerToolbarAccessPoint.afterControllerCreated(controller, context);
        controller.refresh();
        idle();
        return controller;
    }

    private void turnQuickActions(boolean on) {
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, on);
        RamblerToolbarAccessPoint.refreshRegisteredControllers(context);
        idle();
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private RamblerToolbarAccessPoint.QuickActionsSpot spot() {
        return RamblerToolbarAccessPoint.readQuickActionsSpot(context);
    }

    @Test
    public void untouchedToolbarGetsTheButtonInTheLastVisibleSpotOnce() {
        FakeController keyboard = openKeyboard(null);
        assertEquals(Arrays.asList("clipboard", "translate", "theme"), keyboard.visible());

        turnQuickActions(true);
        assertEquals(Arrays.asList("clipboard", "translate", QUICK), keyboard.visible());
        assertEquals(RamblerToolbarAccessPoint.QuickActionsSpot.ON_TOOLBAR, spot());

        // Dragged into the menu: it stays there, also after a restart and after off and on.
        keyboard.helper.save(new ArrayList<String>(
                Arrays.asList("clipboard", "translate", "theme", "share", QUICK)));
        keyboard.refresh();
        idle();
        assertFalse(keyboard.visible().contains(QUICK));
        assertEquals(RamblerToolbarAccessPoint.QuickActionsSpot.IN_MENU, spot());
        turnQuickActions(false);
        turnQuickActions(true);
        assertFalse(keyboard.visible().contains(QUICK));
        assertFalse(openKeyboard(keyboard.helper.saved).visible().contains(QUICK));
    }

    @Test
    public void restoringDefaultsTakesTheButtonOffTheOpenToolbar() {
        FakeController keyboard = openKeyboard(null);
        turnQuickActions(true);
        assertTrue(keyboard.visible().contains(QUICK));

        RamblerDefaultSettings.restore(context);
        idle();
        assertFalse(keyboard.visible().contains(QUICK));
    }

    @Test
    public void gifMakesRoomSoTheClipboardStays() {
        defaults = Arrays.asList("sticker", "gif_search", "clipboard", "settings");
        FakeController keyboard = openKeyboard(null);
        turnQuickActions(true);
        assertEquals(Arrays.asList("sticker", "clipboard", QUICK), keyboard.visible());
        assertEquals("gif_search", keyboard.helper.order.tokens.get(VISIBLE));
    }

    @Test
    public void stickersMakeRoomWhenThereIsNoGifButton() {
        defaults = Arrays.asList("sticker", "translate", "clipboard", "gif_search");
        FakeController keyboard = openKeyboard(null);
        turnQuickActions(true);
        assertEquals(Arrays.asList("translate", "clipboard", QUICK), keyboard.visible());
    }

    @Test
    public void addingItToAnUntouchedToolbarAlsoKeepsTheClipboard() {
        defaults = Arrays.asList("sticker", "gif_search", "clipboard", "settings");
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().putBoolean(
                RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_ENABLED, true).commit();
        FakeController keyboard = openKeyboard(null);
        assertEquals(Arrays.asList("sticker", "gif_search", "clipboard"), keyboard.visible());
        assertTrue(RamblerToolbarAccessPoint.addQuickActionsToToolbar(context));
        assertEquals(Arrays.asList("sticker", "clipboard", QUICK), keyboard.visible());
    }

    @Test
    public void keyboardOpenedLaterStillGetsTheButton() {
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        FakeController keyboard = openKeyboard(null);
        assertEquals(Arrays.asList("clipboard", "translate", QUICK), keyboard.visible());
    }

    @Test
    public void arrangedToolbarOnlyChangesWhenAsked() {
        FakeController keyboard = openKeyboard(Arrays.asList("share", "theme", "translate", "clipboard"));
        turnQuickActions(true);
        assertEquals(Arrays.asList("share", "theme", "translate"), keyboard.visible());
        assertEquals(RamblerToolbarAccessPoint.QuickActionsSpot.IN_MENU, spot());

        assertTrue(RamblerToolbarAccessPoint.addQuickActionsToToolbar(context));
        assertEquals(Arrays.asList("share", "theme", QUICK), keyboard.visible());
        assertEquals(RamblerToolbarAccessPoint.QuickActionsSpot.ON_TOOLBAR, spot());
    }

    @Test
    public void addingItUsesFreeSpaceBeforeMovingAnotherButtonAway() {
        FakeController keyboard = openKeyboard(Arrays.asList("share", "theme", "translate", "clipboard"));
        turnQuickActions(true);
        keyboard.helper.storedCount = 2;
        keyboard.refresh();
        assertTrue(RamblerToolbarAccessPoint.addQuickActionsToToolbar(context));
        assertEquals(Arrays.asList("share", QUICK, "theme"), keyboard.visible());
    }

    @Test
    public void addingItWorksOnAnEmptyToolbar() {
        FakeController keyboard = openKeyboard(Arrays.asList("share", "theme", "translate", "clipboard"));
        turnQuickActions(true);
        keyboard.helper.storedCount = 0;
        keyboard.refresh();
        assertEquals(RamblerToolbarAccessPoint.QuickActionsSpot.IN_MENU, spot());
        assertTrue(RamblerToolbarAccessPoint.addQuickActionsToToolbar(context));
        assertEquals(Arrays.asList(QUICK), keyboard.visible());
    }

    @Test
    public void turningItOffFreesTheSpotAndTurningItOnBringsItBack() {
        FakeController keyboard = openKeyboard(null);
        turnQuickActions(true);
        keyboard.keyboardOpen = false;

        turnQuickActions(false);
        assertEquals(Arrays.asList("clipboard", "translate", "theme"), keyboard.visible());
        turnQuickActions(true);
        assertEquals(Arrays.asList("clipboard", "translate", QUICK), keyboard.visible());
        assertEquals(RamblerToolbarAccessPoint.QuickActionsSpot.ON_TOOLBAR, spot());
    }

    @Test
    public void peopleWhoAlreadyUseQuickActionsKeepTheirToolbar() {
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().putBoolean(
                RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_ENABLED, true).commit();
        FakeController keyboard = openKeyboard(null);
        assertFalse(keyboard.visible().contains(QUICK));
        assertEquals(RamblerToolbarAccessPoint.QuickActionsSpot.IN_MENU, spot());
    }

    @Test
    public void unfamiliarToolbarKeepsTheButtonInTheMenu() {
        RamblerDynamicConfig.AP_CONTROLLER_PLACE_METHOD = "";
        FakeController keyboard = openKeyboard(null);
        turnQuickActions(true);
        assertTrue(keyboard.registered.containsKey(QUICK));
        assertFalse(keyboard.visible().contains(QUICK));
        assertFalse(RamblerToolbarAccessPoint.addQuickActionsToToolbar(context));
        assertEquals(RamblerToolbarAccessPoint.QuickActionsSpot.UNKNOWN, spot());
    }

    private AlertDialog saveFirstKey() {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class).putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_WRITING_TOOLS);
        RamblerEnhancementsActivity page = Robolectric.buildActivity(
                RamblerEnhancementsActivity.class, intent).setup().get();
        page.findRegisteredRowForTesting("writing_tools_byok_config").performClick();
        AlertDialog window = ShadowAlertDialog.getLatestAlertDialog();
        idle();
        ((TextView) Shadows.shadowOf(window).getView().findViewWithTag("byok_api_key")).setText("key");
        window.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        idle();
        return ShadowAlertDialog.getLatestAlertDialog();
    }

    @Test
    public void readyWindowShowsWhatTheButtonLooksLike() {
        FakeController keyboard = openKeyboard(null);
        AlertDialog ready = saveFirstKey();

        assertTrue(keyboard.visible().contains(QUICK));
        CharSequence message = Shadows.shadowOf(ready).getMessage();
        assertTrue(message.toString(), message.toString().contains("now on your toolbar"));
        assertEquals(1, ((Spanned) message).getSpans(0, message.length(), ImageSpan.class).length);
        assertNull(Shadows.shadowOf(ready).getView().findViewWithTag("ai_ready_add_toolbar"));
    }

    @Test
    public void readyWindowOffersTheButtonForAnArrangedToolbar() {
        FakeController keyboard = openKeyboard(Arrays.asList("share", "theme", "translate", "clipboard"));
        AlertDialog ready = saveFirstKey();

        assertFalse(keyboard.visible().contains(QUICK));
        View add = Shadows.shadowOf(ready).getView().findViewWithTag("ai_ready_add_toolbar");
        assertNotNull(add);
        add.performClick();
        assertTrue(keyboard.visible().contains(QUICK));
        assertEquals(View.GONE, add.getVisibility());
    }
}
