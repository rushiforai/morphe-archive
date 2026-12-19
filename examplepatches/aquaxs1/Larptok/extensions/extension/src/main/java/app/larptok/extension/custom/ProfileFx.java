package app.larptok.extension.custom;

import android.app.Activity;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.larptok.extension.LarptokApp;
import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;

/**
 * Profile animations like Discord Nitro, on your own profile: a decoration around your avatar and
 * an effect over your profile header. TikTok's own-profile avatar (MyProfileAvatarAssem) reports
 * its view; a layer over the window draws around it while it is on screen.
 */
@SuppressWarnings("unused")
public final class ProfileFx {
    public static final String KEY_DECOR = "profile_decor";
    public static final String KEY_EFFECT = "profile_effect";
    public static final String KEY_FILE = "profile_decor_file";

    /** Effects over the profile header, as stored, and how the Hub names them. */
    public static final String[] EFFECTS = {"none", "sparkles", "hearts", "confetti", "snow", "bubbles", "stars"};
    public static final String[] EFFECT_LABELS = {"Aus", "Glitzer", "Herzen", "Konfetti", "Schnee", "Blasen", "Sternschnuppen"};

    private static final Map<Activity, ProfileFxView> VIEWS = new WeakHashMap<Activity, ProfileFxView>();
    private static volatile WeakReference<View> avatarContent = new WeakReference<View>(null);
    private static int avatarId;

    private static Drawable fileDrawable;
    private static String fileFor;

    private ProfileFx() {
    }

    public static String decor() {
        return LarptokSettings.getString(KEY_DECOR, "none");
    }

    public static String effect() {
        return LarptokSettings.getString(KEY_EFFECT, "none");
    }

    public static boolean active() {
        return !"none".equals(decor()) || !"none".equals(effect());
    }

    /** MyProfileAvatarAssem.onViewCreated: the own profile's avatar block. */
    public static void ownAvatar(View content) {
        if (content == null) return;
        avatarContent = new WeakReference<View>(content);
        changed();
    }

    /** The own avatar's round picture while it is laid out, else null. */
    static View target() {
        View content = avatarContent.get();
        if (content == null || !content.isAttachedToWindow()) return null;
        if (avatarId == 0) {
            avatarId = content.getResources().getIdentifier("bnn", "id", content.getContext().getPackageName());
        }
        View avatar = avatarId != 0 ? content.findViewById(avatarId) : null;
        if (avatar == null) return null;
        View picture = largestImage(avatar);
        return picture != null ? picture : avatar;
    }

    private static View largestImage(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof ImageView && view.getWidth() > 0) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        View best = null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = largestImage(group.getChildAt(i));
            if (found != null && (best == null || found.getWidth() * found.getHeight() > best.getWidth() * best.getHeight())) {
                best = found;
            }
        }
        return best;
    }

    /** Called whenever an activity is resumed: a profile animation layer over its window. */
    public static void attach(Activity activity) {
        Window window = activity.getWindow();
        if (window == null || !(window.getDecorView() instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) window.getDecorView();
        ProfileFxView view;
        synchronized (VIEWS) {
            view = VIEWS.get(activity);
        }
        if (view == null || view.getParent() != root) {
            view = new ProfileFxView(activity);
            root.addView(view, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            synchronized (VIEWS) {
                VIEWS.put(activity, view);
            }
        }
        view.reload();
    }

    /** A setting changed: every layer starts over. */
    public static void changed() {
        List<ProfileFxView> views;
        synchronized (VIEWS) {
            views = new ArrayList<ProfileFxView>(VIEWS.values());
        }
        for (ProfileFxView view : views) view.reload();
    }

    /** Where imported decorations live: files/larptok/decor. */
    public static File dir() {
        File dir = new File(LarptokApp.context().getFilesDir(), "larptok/decor");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    /** The imported GIF/WebP decoration, playing, or null. */
    public static Drawable file() {
        String name = LarptokSettings.getString(KEY_FILE, null);
        if (name == null) return null;
        if (name.equals(fileFor)) return fileDrawable;
        fileFor = name;
        fileDrawable = load(new File(dir(), name));
        return fileDrawable;
    }

    public static Drawable load(File file) {
        if (!file.isFile() || Build.VERSION.SDK_INT < 28) return null;
        try {
            Drawable drawable = ImageDecoder.decodeDrawable(ImageDecoder.createSource(file));
            if (drawable instanceof AnimatedImageDrawable) {
                ((AnimatedImageDrawable) drawable).setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
                ((AnimatedImageDrawable) drawable).start();
            }
            return drawable;
        } catch (Throwable t) {
            LarptokLog.e("Could not read the decoration " + file.getName(), t);
            return null;
        }
    }
}
