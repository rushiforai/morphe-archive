/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from MorpheApp/morphe-patches (GPL-3.0), by way of
 * icysymmetra/tiktok-patches-for-morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Imported carrying no notice of its own. Morphe hard forked ReVanced, so parts of
 * this file may originate there.
 */
package app.hushtumblr.extension.shared;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;

import androidx.annotation.Nullable;

import java.io.InputStream;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

import app.hushtumblr.extension.shared.settings.Setting;

@SuppressWarnings({"unused", "deprecation", "DiscouragedApi"})
public class ResourceUtils {

    private ResourceUtils() {
    } // utility class

    private static Context getActivityOrContext() {
        Activity mActivity = Utils.getActivity();
        return mActivity != null
                ? mActivity
                : Utils.getContext();
    }

    /**
     * @param type Resource type, or <code>null</code> to search all types for the first declaration.
     * @return zero, if the resource is not found.
     */
    public static int getIdentifier(@Nullable ResourceType type, String name) {
        Context mContext = getActivityOrContext();
        if (mContext == null) {
            handleException(type, name);
            return 0;
        }
        // Resources.getIdentifier() searches by name each time, and the same few names are asked
        // for every time a row or a view is drawn. An id doesn't change while the process lives,
        // so each one found is kept. The cache belongs to the application it was filled from:
        // Robolectric hands every test a new one, and a new one starts it over.
        Object owner = mContext.getApplicationContext();
        if (owner != identifiersOwner) {
            IDENTIFIERS.clear();
            identifiersOwner = owner;
        }
        String key = (type == null ? "" : type.type) + '/' + name;
        Integer cached = IDENTIFIERS.get(key);
        if (cached != null) return cached;
        int identifier = getIdentifier(mContext, type, name);
        // A miss isn't kept, so a name the host adds later in the process is still found.
        if (identifier != 0) IDENTIFIERS.put(key, identifier);
        return identifier;
    }

    private static final ConcurrentHashMap<String, Integer> IDENTIFIERS = new ConcurrentHashMap<>();
    @Nullable private static volatile Object identifiersOwner;

    /**
     * @return the resource identifier, or throws an exception if not found.
     * @param type Resource type, or <code>null</code> to search all types for the first declaration.
     * @see #getIdentifier(ResourceType, String)
     */
    public static int getIdentifierOrThrow(@Nullable ResourceType type, String name) {
        return getIdentifierOrThrow(getActivityOrContext(), type, name);
    }

    /**
     * @return zero if the resource is not found.
     * @param type Resource type, or <code>null</code> to search all types for the first declaration.
     */
    public static int getIdentifier(Context context, @Nullable ResourceType type, String name) {
        try {
            return context.getResources().getIdentifier(name,
                    type == null ? null : type.type,
                    context.getPackageName());
        } catch (Exception ex) {
            handleException(type, name);
        }
        return 0;
    }

    public static int getIdentifierOrThrow(Context context, @Nullable ResourceType type, String name) {
        final int resourceId = getIdentifier(context, type, name);
        if (resourceId == 0) {
            throw new Resources.NotFoundException("No resource id exists with name: " + name
                    + " type: " + type);
        }
        return resourceId;
    }

    public static int getArrayIdentifier(String name) {
        return getIdentifier(ResourceType.ARRAY, name);
    }

    public static int getColorIdentifier(String name) {
        return getIdentifier(ResourceType.COLOR, name);
    }

    public static int getColor(String name) throws Resources.NotFoundException {
        if (name.startsWith("#")) {
            return Color.parseColor(name);
        }
        final int identifier = getColorIdentifier(name);
        if (identifier == 0) {
            handleException(ResourceType.COLOR, name);
            return 0;
        }
        return Utils.getResources().getColor(identifier);
    }

    public static int getDrawableIdentifier(String name) {
        return getIdentifier(ResourceType.DRAWABLE, name);
    }

    public static int getIntegerIdentifier(String name) {
        return getIdentifier(ResourceType.INTEGER, name);
    }

    public static int getRawIdentifier(String name) {
        return getIdentifier(ResourceType.RAW, name);
    }

    public static int getStringIdentifier(String name) {
        return getIdentifier(ResourceType.STRING, name);
    }

    public static float getDimension(String name) throws Resources.NotFoundException {
        return getActivityOrContext().getResources().getDimension(getIdentifierOrThrow(ResourceType.DIMEN, name));
    }

    public static int getDimensionPixelSize(String name) throws Resources.NotFoundException {
        return getActivityOrContext().getResources().getDimensionPixelSize(getIdentifierOrThrow(ResourceType.DIMEN, name));
    }

    @Nullable
    public static Drawable getDrawable(String name) {
        final int identifier = getDrawableIdentifier(name);
        if (identifier == 0) {
            handleException(ResourceType.DRAWABLE, name);
            return null;
        }
        return getActivityOrContext().getDrawable(identifier);
    }

    @Nullable
    public static String getString(String name) {
        final int identifier = getStringIdentifier(name);
        if (identifier == 0) {
            handleException(ResourceType.STRING, name);
            return name;
        }
        return getActivityOrContext().getString(identifier);
    }

    public static String[] getStringArray(String name) {
        final int identifier = getArrayIdentifier(name);
        if (identifier == 0) {
            handleException(ResourceType.ARRAY, name);
            return new String[0];
        }
        return Utils.getResources().getStringArray(identifier);
    }

    public static String[] getStringArray(Setting<?> setting, String suffix) {
        return getStringArray(setting.key + suffix);
    }

    /**
     * @return zero if the resource is not found.
     */
    public static int getInteger(String name) {
        final int identifier = getIntegerIdentifier(name);
        if (identifier == 0) {
            handleException(ResourceType.INTEGER, name);
            return 0;
        }
        return Utils.getResources().getInteger(identifier);
    }

    @Nullable
    public static String getRawResource(String name) {
        final int identifier = getRawIdentifier(name);
        if (identifier == 0) {
            handleException(ResourceType.RAW, name);
            return null;
        }
        try (InputStream is = Utils.getResources().openRawResource(identifier)) {
            //noinspection CharsetObjectCanBeUsed
            return new Scanner(is, "UTF-8").useDelimiter("\\A").next();
        } catch (Exception ex) {
            Logger.printException(() -> "getRawResource failed", ex);
            return null;
        }
    }

    private static void handleException(@Nullable ResourceType type, String name) {
        // A null type searches every type, and its miss used to lose the name: the message threw
        // on type.type and the log said only that it couldn't be built.
        String kind = type == null ? "(any type)" : type.type;
        Logger.printException(() -> "R." + kind + "." + name + " is null");
    }

}
