package app.bin0culars.extension.reddit;

import android.util.Log;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import kotlin.jvm.functions.Function0;

@SuppressWarnings("unused")
public final class NavigationProfileButtonPatch {

    public interface AvatarIconFactory {
        Object bin0_createAvatarIcon(Object composer);
    }

    private static final String TAG = "bin0culars";

    // Weak because the factory holds a Context.
    private static WeakReference<Object> avatarIconFactoryRef = new WeakReference<>(null);
    private static Object brandStyle;
    private static boolean brandStyleLookedUp;

    // Read once so the Compose slot table shape stays fixed until restart.
    private static final boolean ENABLED =
            isPatchIncluded() && NavigationBarEditorPatch.isTabRemoved("Profile");

    // Must use anonymous declaration so Compose invokes Function0 cleanly.
    @SuppressWarnings("Convert2Lambda")
    private static final Function0<Object> OPEN_PROFILE_CLICK = new Function0<Object>() {
        @Override
        public Object invoke() {
            try {
                NavigationBarEditorPatch.openProfileScreen();
            } catch (Exception ex) {
                Log.e(TAG, "Profile button click failure", ex);
            }
            return null;
        }
    };

    private NavigationProfileButtonPatch() {}

    @SuppressWarnings("SameReturnValue")
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    public static boolean isEnabled() {
        return ENABLED
                && (avatarIconFactoryRef.get() != null || NavigationBarEditorPatch.getProfileIcon() != null)
                && NavigationBarEditorPatch.canOpenProfileTab();
    }

    public static void setAvatarIconFactory(Object factory) {
        avatarIconFactoryRef = new WeakReference<>(factory);
    }

    public static Object getIcon(Object composer) {
        Object factory = avatarIconFactoryRef.get();
        if (factory != null) {
            try {
                Object avatarIcon = ((AvatarIconFactory) factory).bin0_createAvatarIcon(composer);
                if (avatarIcon != null) {
                    return avatarIcon;
                }
            } catch (Exception ex) {
                Log.e(TAG, "getIcon failure", ex);
            }
        }
        return NavigationBarEditorPatch.getProfileIcon();
    }

    public static Object getBrandStyle(Object plainStyle) {
        if (!brandStyleLookedUp) {
            brandStyleLookedUp = true;
            try {
                for (Field field : plainStyle.getClass().getDeclaredFields()) {
                    if (!Modifier.isStatic(field.getModifiers())) {
                        continue;
                    }
                    field.setAccessible(true);
                    Object value = field.get(null);
                    if (value != null && "Brand".equals(value.toString())) {
                        brandStyle = value;
                        break;
                    }
                }
                if (brandStyle == null) {
                    Log.e(TAG, "Brand button style not found");
                }
            } catch (Exception ex) {
                Log.e(TAG, "getBrandStyle failure", ex);
            }
        }
        return brandStyle != null ? brandStyle : plainStyle;
    }

    public static Function0<Object> getClick() {
        return OPEN_PROFILE_CLICK;
    }
}
