package app.morphe.extension.tiktok.navigation;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.morphe.extension.shared.Utils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {30, 35, 37}, manifest = Config.NONE)
public class NativeTabIdentityTest {
    private Activity activity;
    @Before public void setup() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        activity = Robolectric.buildActivity(Activity.class).setup().get();
    }
    public static final class NativeData {
        public static final String DEFAULT_TAB = "HOME";
        public final String tag = "friends_tab";
    }
    public static final class NativeIcon extends FrameLayout {
        public NativeIcon(android.content.Context context) { super(context); }
        public NativeData getIconData() { return new NativeData(); }
    }
    @Test public void visualIdentityWorksWithoutOptionalLabelsConstructorHook() {
        assertEquals(BottomNavigationTabOptions.FRIENDS,
                BottomTabLabels.keyFor(new NativeIcon(activity)));
    }

    @Test public void visualIdentityUsesNativeTagThroughWrappersAndRenamedLabels() {
        FrameLayout wrapper = new FrameLayout(activity);
        FrameLayout icon = new FrameLayout(activity);
        wrapper.addView(icon);
        BottomTabLabels.tabCreated(icon, "notification");
        TextView name = new TextView(activity);
        name.setText("Tên tùy chỉnh");
        icon.addView(name);
        assertEquals(BottomNavigationTabOptions.INBOX, BottomTabLabels.keyFor(wrapper));
        assertNull(BottomTabLabels.keyFor(new View(activity)));
    }

}
