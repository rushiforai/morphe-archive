package app.morphe.extension.swiftkey.mods;

import android.content.Context;
import android.widget.ImageView;
import app.morphe.extension.swiftkey.mods.toolbar.ToolbarIcons;
import app.morphe.extension.swiftkey.mods.toolbar.ToolbarItems;
import app.morphe.extension.swiftkey.mods.typing.CapitalIPatch;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 35)
public class ModsToolbarTest {
    public static final class Prediction {
        private final String input;
        Prediction(String input) { this.input = input; }
        public String getInput() { return input; }
    }

    @Test public void specialIconsRenderInTheCustomEditor() {
        Context context = RuntimeEnvironment.getApplication();
        for (int id : new int[]{ToolbarIcons.CAPITAL_I_ON, ToolbarIcons.CAPITAL_I_OFF,
                ToolbarIcons.TWO_THUMB_ON, ToolbarIcons.TWO_THUMB_OFF}) {
            ImageView image = new ImageView(context);
            ToolbarIcons.setImageResource(image, id);
            assertNotNull(image.getDrawable());
            assertTrue(image.getDrawable().getIntrinsicWidth() > 0);
        }
    }

    @Test public void stockIconStillUsesAndroidResources() {
        ImageView image = new ImageView(RuntimeEnvironment.getApplication());
        ToolbarIcons.setImageResource(image, android.R.drawable.ic_menu_edit);
        assertNotNull(image.getDrawable());
    }

    @Test public void newButtonPreservesStockOrderAndIsNotDuplicated() {
        List<Integer> stock = Arrays.asList(2, 25, 0);
        List<Integer> once = ToolbarItems.addCapitalI(stock);
        assertEquals(Arrays.asList(2, 25, 0, 90), once);
        assertEquals(once, ToolbarItems.addCapitalI(once));
        assertEquals(Arrays.asList(2, 25, 0), stock);
    }

    @Test public void editingShortcutsPreserveExistingOrderAndAreRegisteredOnce() {
        List<Integer> stock = Arrays.asList(2, 25, 0);
        List<Integer> registered = ToolbarItems.addTextActions(stock);
        assertEquals(Arrays.asList(2, 25, 0, 36, 92, 93, 94), registered);
        assertEquals(registered, ToolbarItems.addTextActions(registered));
        assertEquals(Arrays.asList(2, 36, 25, 92, 93, 94),
                ToolbarItems.addTextActions(Arrays.asList(2, 36, 25)));
        assertEquals(Arrays.asList(2, 25, 0), stock);
    }

    @Test public void disablingCapitalILeavesExplicitUppercaseAndOtherWordsAlone() {
        Context context = RuntimeEnvironment.getApplication();
        context.createDeviceProtectedStorageContext().getSharedPreferences("revanced_swiftkey", 0)
            .edit().putBoolean("revanced_capitalize_i", false).commit();
        CapitalIPatch.init(context);
        assertEquals("i'm", CapitalIPatch.fixPrediction(new Prediction("i'm"), "I'm"));
        assertEquals("I", CapitalIPatch.fixPrediction(new Prediction("I"), "I"));
        assertEquals("Italy", CapitalIPatch.fixPrediction(new Prediction("italy"), "Italy"));
        assertEquals("привет", CapitalIPatch.fixPrediction(new Prediction("привет"), "привет"));
    }
}
