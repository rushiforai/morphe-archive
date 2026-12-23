package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.view.ViewGroup;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Rows on the main screen are told apart by their icon, so no two may share one. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RamblerHubIconsTest {
    private final Map<Field, Boolean> savedFeatures = new LinkedHashMap<Field, Boolean>();

    @Before
    public void setUp() throws Exception {
        for (Field field : RamblerDynamicConfig.class.getFields()) {
            if (field.getName().startsWith("FEATURE_") && field.getType() == boolean.class) {
                savedFeatures.put(field, field.getBoolean(null));
                field.setBoolean(null, true);
            }
        }
    }

    @After
    public void tearDown() throws Exception {
        for (Map.Entry<Field, Boolean> entry : savedFeatures.entrySet()) {
            entry.getKey().setBoolean(null, entry.getValue());
        }
    }

    private static void collectIcons(View view, List<RamblerUiKit.IconType> out) {
        if ("hub_stats_card".equals(view.getTag())) {
            return; // Its history shortcut belongs to "Stats & history".
        }
        if (view instanceof RamblerUiKit.VectorIconView) {
            RamblerUiKit.IconType type = ((RamblerUiKit.VectorIconView) view).getIconType();
            if (type != RamblerUiKit.IconType.CHEVRON) {
                out.add(type);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectIcons(group.getChildAt(i), out);
            }
        }
    }

    @Test
    public void everyMainScreenRowHasItsOwnIcon() {
        RamblerEnhancementsActivity activity =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup().get();
        List<RamblerUiKit.IconType> icons = new ArrayList<RamblerUiKit.IconType>();
        collectIcons(activity.getContentContainerForTesting(), icons);

        assertTrue(icons.toString(), icons.contains(RamblerUiKit.IconType.AI_ACTIONS));
        assertTrue(icons.toString(), icons.contains(RamblerUiKit.IconType.HELP));
        assertEquals(icons.toString(), new HashSet<RamblerUiKit.IconType>(icons).size(), icons.size());
    }

    @Test
    public void searchResultsUseTheIconOfThePageTheyOpen() {
        for (RamblerSettingsCatalog.SettingSearchItem item
                : RamblerSettingsCatalog.allSearchableSettings(RuntimeEnvironment.getApplication())) {
            if (RamblerEnhancementsActivity.SECTION_POST_AI.equals(item.section)) {
                assertEquals(item.key, RamblerUiKit.IconType.AI_ACTIONS, item.iconType);
            }
        }
    }
}
