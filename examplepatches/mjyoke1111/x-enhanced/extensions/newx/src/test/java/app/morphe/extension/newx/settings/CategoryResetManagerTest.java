package app.morphe.extension.newx.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.crimera.settings.SettingsActionHandler;
import app.morphe.extension.newx.featureswitches.FeatureSwitchStore;
import app.morphe.extension.newx.misc.NavBarConfig;
import app.morphe.extension.newx.misc.ProfileTabsConfig;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.StringSetting;

public final class CategoryResetManagerTest {
    private static final String EMPTY_FEATURE_SWITCH_JSON =
            "{\"version\":1,\"overrides\":[]}";

    @After
    public void tearDown() throws Exception {
        NavBarConfig.shared().reset();
        ProfileTabsConfig.shared().reset();
        FeatureSwitchStore.shared().importOverrides(EMPTY_FEATURE_SWITCH_JSON);
    }

    @Test
    public void resetSettingRestoresBooleanStringAndSetSettingsAndIsIdempotent() {
        BooleanSetting toggle = new BooleanSetting("newx.test.toggle", false, false);
        StringSetting text = new StringSetting("newx.test.text", "default_value");
        SetSetting multi = new SetSetting("newx.test.multi", Collections.emptySet());

        // Already at defaults -> no changes reported.
        assertFalse(CategoryResetManager.resetSetting(toggle));
        assertFalse(CategoryResetManager.resetSetting(text));
        assertFalse(CategoryResetManager.resetSetting(multi));

        toggle.save(true);
        text.save("custom");
        multi.save(new LinkedHashSet<>(Arrays.asList("a", "b")));

        assertTrue(CategoryResetManager.resetSetting(toggle));
        assertTrue(CategoryResetManager.resetSetting(text));
        assertTrue(CategoryResetManager.resetSetting(multi));

        assertEquals(Boolean.FALSE, toggle.get());
        assertEquals("default_value", text.get());
        assertTrue(multi.get().isEmpty());

        // Second reset is a no-op.
        assertFalse(CategoryResetManager.resetSetting(toggle));
        assertFalse(CategoryResetManager.resetSetting(text));
        assertFalse(CategoryResetManager.resetSetting(multi));
    }

    @Test
    public void resetSettingPrefersResetToDefaultMethodWhenAvailable() {
        ResettableStringSetting setting =
                new ResettableStringSetting("newx.test.resettable", "initial");
        setting.save("modified");

        assertTrue(CategoryResetManager.resetSetting(setting));
        assertTrue(
                "Expected CategoryResetManager to invoke Setting.resetToDefault() when present",
                setting.resetToDefaultCalled.get()
        );
        assertEquals("initial", setting.get());
    }

    @Test
    public void resetSettingsDeduplicatesByKeyAndCountsOnlyChangedItems() {
        BooleanSetting changed = new BooleanSetting("newx.test.one", true, false);
        BooleanSetting unchanged = new BooleanSetting("newx.test.two", false, false);
        StringSetting duplicateKey = new StringSetting("newx.test.one", "x");
        changed.save(false);
        duplicateKey.save("y");

        int reset = CategoryResetManager.resetSettings(
                Arrays.asList(null, changed, unchanged, duplicateKey)
        );
        assertEquals(1, reset);
        assertEquals(Boolean.TRUE, changed.get());
        assertEquals(Boolean.FALSE, unchanged.get());
    }

    @Test
    public void navigationCategoryResetClearsNavBarConfigAndRecommendsRestart() {
        NavBarConfig navBar = NavBarConfig.shared();
        navBar.saveOrder(Arrays.asList("EXPLORE", "HOME", "NOTIFICATIONS"));
        navBar.setHidden("GROK", true);
        navBar.setReplacement("COMMUNITIES", "BOOKMARKS");

        CategoryResetManager.ResetOutcome first =
                CategoryResetManager.resetCategoryDetailed(null, CategoryResetManager.CATEGORY_NAVIGATION);
        assertTrue("Expected navigation store reset to report >= 1 change", first.resetCount >= 1);
        assertTrue("NavBar changes should recommend restart", first.restartRecommended);
        assertTrue(navBar.hiddenTabs().isEmpty());
        assertNull(navBar.destinationFor("COMMUNITIES"));
        assertEquals(
                Arrays.asList("HOME", "EXPLORE"),
                navBar.orderedTabs(Arrays.asList("HOME", "EXPLORE"))
        );

        CategoryResetManager.ResetOutcome second =
                CategoryResetManager.resetCategoryDetailed(null, CategoryResetManager.CATEGORY_NAVIGATION);
        assertEquals(0, second.resetCount);
        assertFalse(second.restartRecommended);
    }

    @Test
    public void postActionsMediaCategoryResetClearsProfileTabsConfigAndRecommendsRestart() {
        ProfileTabsConfig tabs = ProfileTabsConfig.shared();
        tabs.saveOrder(Arrays.asList("MEDIA", "POSTS"));
        tabs.setHidden("LIKES", true);

        CategoryResetManager.ResetOutcome first = CategoryResetManager.resetCategoryDetailed(
                null,
                CategoryResetManager.CATEGORY_POST_ACTIONS_MEDIA
        );
        assertTrue(first.resetCount >= 1);
        assertTrue(first.restartRecommended);
        assertTrue(tabs.storedOrder().isEmpty());
        assertTrue(tabs.hiddenTabs().isEmpty());

        CategoryResetManager.ResetOutcome second = CategoryResetManager.resetCategoryDetailed(
                null,
                CategoryResetManager.CATEGORY_POST_ACTIONS_MEDIA
        );
        assertEquals(0, second.resetCount);
        assertFalse(second.restartRecommended);
    }

    @Test
    public void advancedCategoryResetClearsFeatureSwitchUserOverrides() {
        FeatureSwitchStore store = FeatureSwitchStore.shared();
        store.setOverride("test_flag_enabled", FeatureSwitchStore.ValueType.BOOLEAN, true);

        CategoryResetManager.ResetOutcome first =
                CategoryResetManager.resetCategoryDetailed(null, CategoryResetManager.CATEGORY_ADVANCED);
        assertTrue(first.resetCount >= 1);
        assertTrue(first.restartRecommended);
        for (FeatureSwitchStore.Entry entry : store.snapshot("")) {
            assertFalse("Expected user overrides to be cleared", entry.hasUserOverride());
        }

        CategoryResetManager.ResetOutcome second =
                CategoryResetManager.resetCategoryDetailed(null, CategoryResetManager.CATEGORY_ADVANCED);
        assertEquals(0, second.resetCount);
    }

    @Test
    public void resolvesTranslationAliasAndHandlesInvalidIdsSafely() {
        assertEquals(
                CategoryResetManager.GROUP_TRANSLATION,
                CategoryResetManager.resolveTargetGroupId(CategoryResetManager.LEGACY_CATEGORY_TRANSLATION)
        );
        assertEquals(
                CategoryResetManager.CATEGORY_TIMELINE,
                CategoryResetManager.resolveTargetGroupId(" newx.timeline ")
        );
        assertEquals(0, CategoryResetManager.resetCategory(null, null));
        assertEquals(0, CategoryResetManager.resetCategory(null, "   "));
        assertEquals(0, NewXSettingsHost.resetCategory(null, CategoryResetManager.CATEGORY_LINKS));
        assertEquals(0, CategoryResetManager.resetCategory(null, CategoryResetManager.CATEGORY_APPEARANCE));
        assertEquals(0, CategoryResetManager.resetCategory(null, CategoryResetManager.CATEGORY_TIMELINE));
        assertEquals(0, CategoryResetManager.resetCategory(null, CategoryResetManager.CATEGORY_CONTENT));
        assertEquals(0, CategoryResetManager.resetCategory(null, CategoryResetManager.GROUP_TRANSLATION));
    }

    @Test
    public void resetCategoryInternalAggregatesStoreOutcome() {
        CategoryResetManager.ResetOutcome outcome = CategoryResetManager.resetCategoryInternal(
                null,
                CategoryResetManager.CATEGORY_CONTENT,
                null,
                (ctx, id) -> new CategoryResetManager.ResetOutcome(3, true)
        );
        assertEquals(3, outcome.resetCount);
        assertTrue(outcome.restartRecommended);
    }

    @Test
    public void pickerOptionsCoverAllNewXCategoriesAndTranslation() {
        List<CategoryResetManager.PickerOption> options = CategoryResetManager.collectPickerOptions();
        Set<String> ids = new HashSet<>();
        for (CategoryResetManager.PickerOption option : options) {
            assertNotNull(option.id);
            assertNotNull(option.title);
            assertFalse(option.title.isEmpty());
            assertTrue("Duplicate picker option ID: " + option.id, ids.add(option.id));
        }

        assertTrue(ids.contains(CategoryResetManager.CATEGORY_TIMELINE));
        assertTrue(ids.contains(CategoryResetManager.CATEGORY_CONTENT));
        assertTrue(ids.contains(CategoryResetManager.GROUP_TRANSLATION));
        assertTrue(ids.contains(CategoryResetManager.CATEGORY_APPEARANCE));
        assertTrue(ids.contains(CategoryResetManager.CATEGORY_POST_ACTIONS_MEDIA));
        assertTrue(ids.contains(CategoryResetManager.CATEGORY_LINKS));
        assertTrue(ids.contains(CategoryResetManager.CATEGORY_NAVIGATION));
        assertTrue(ids.contains(CategoryResetManager.CATEGORY_ADVANCED));
    }

    @Test
    public void allActionHandlersInstantiateWithNoArgConstructorAndHandleNullActivity()
            throws Exception {
        Class<?>[] handlerClasses = {
                CategoryResetManager.ResetTimelineAction.class,
                CategoryResetManager.ResetContentAction.class,
                CategoryResetManager.ResetAppearanceAction.class,
                CategoryResetManager.ResetPostActionsMediaAction.class,
                CategoryResetManager.ResetLinksAction.class,
                CategoryResetManager.ResetNavigationAction.class,
                CategoryResetManager.ResetTranslationAction.class,
                CategoryResetManager.ResetAdvancedAction.class,
                CategoryResetManager.ResetCategoryPickerAction.class,
        };

        for (Class<?> handlerClass : handlerClasses) {
            assertTrue(
                    handlerClass.getName() + " must implement SettingsActionHandler",
                    SettingsActionHandler.class.isAssignableFrom(handlerClass)
            );
            Constructor<?> ctor = handlerClass.getDeclaredConstructor();
            ctor.setAccessible(true);
            SettingsActionHandler handler = (SettingsActionHandler) ctor.newInstance();
            // Must gracefully no-op when activity is null.
            handler.run(null);
        }
    }

    private static final class SetSetting extends Setting<Set<String>> {
        SetSetting(String key, Set<String> defaultValue) {
            super(key, defaultValue, false);
        }
    }

    private static final class ResettableStringSetting extends Setting<String> {
        final AtomicBoolean resetToDefaultCalled = new AtomicBoolean(false);

        ResettableStringSetting(String key, String defaultValue) {
            super(key, defaultValue, false);
        }

        @SuppressWarnings("unused")
        public String resetToDefault() {
            resetToDefaultCalled.set(true);
            save(defaultValue);
            return defaultValue;
        }
    }
}
