package e.e.a;

import android.content.Intent;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Applies transient choices only to a destination accepted by the existing transfer. */
public final class PlaybackHandoffOptions {
    private static final String TAG = "nicoid-handoff";
    private static final String PARAMETERS = "androidx.media3.common.TrackSelectionParameters";
    private static final String CAST_SENDER = "com.sauzask.nicoid.NicoidChormecastSenderService";
    private static final String CAST_QUALITY = "nicoid.cast.session_quality";
    private static final String CAST_COMMENTS = "nicoid.cast.session_comments";

    private PlaybackHandoffOptions() {}

    static void apply(Object source, Object target, boolean toPopup) {
        if (source == null || target == null || source == target) return;
        try {
            Object from = controller(source, !toPopup);
            Object to = controller(target, toPopup);
            if (from != null && to != null && from != to) {
                setCommentsVisible(to, commentsVisible(from));
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Could not carry comment visibility", error);
        }
        try {
            copyQuality(source, target, toPopup);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Could not carry video quality", error);
        }
    }

    private static Object controller(Object owner, boolean popup) throws ReflectiveOperationException {
        Object model = read(owner, popup ? "k0" : "g1");
        return read(model, "a");
    }

    private static boolean commentsVisible(Object view) throws ReflectiveOperationException {
        return Boolean.TRUE.equals(view.getClass().getMethod("b", boolean.class).invoke(view, true));
    }

    private static void setCommentsVisible(Object view, boolean visible) throws ReflectiveOperationException {
        if (visible != commentsVisible(view)) {
            view.getClass().getMethod("b", boolean.class).invoke(view, false);
        }
    }

    public static void writeCastOptions(Object fragment, Intent intent) {
        try {
            Object model = read(fragment, "h1");
            Object video = read(fragment, "a0");
            if (model != null && video != null
                    && ((Number) video.getClass().getMethod("getDuration").invoke(video)).longValue() > 0) {
                int quality = field(model.getClass(), "e").getInt(model);
                if (validQuality(quality)) intent.putExtra(CAST_QUALITY, quality);
            }
            Object comments = controller(fragment, false);
            if (comments != null) intent.putExtra(CAST_COMMENTS, commentsVisible(comments) ? 1 : 0);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Could not read local choices for Cast", error);
        }
    }

    public static void readCastOptions(Object sender, Intent intent) {
        try {
            Class<?> type = sender.getClass();
            Field id = field(type, "castTransferId");
            id.set(sender, null);
            field(type, "castTransferQuality").setInt(sender, intent.getIntExtra(CAST_QUALITY, -1));
            field(type, "castTransferComments").setInt(sender, intent.getIntExtra(CAST_COMMENTS, -1));
            id.set(sender, read(sender, "t"));
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Could not record choices for Cast", error);
        }
    }

    public static int castQuality(Object sender, int defaultMode) {
        int choice = castOption(sender, "castTransferQuality");
        return validQuality(choice) ? choice : defaultMode;
    }

    public static boolean castCommentsHidden(Object sender, boolean defaultHidden) {
        int choice = castOption(sender, "castTransferComments");
        return choice == 0 || (choice != 1 && defaultHidden);
    }

    private static int castOption(Object sender, String name) {
        if (sender == null || !CAST_SENDER.equals(sender.getClass().getName())) return -1;
        try {
            Object id = read(sender, "castTransferId");
            if (id != null && id.equals(read(sender, "t"))) {
                return field(sender.getClass(), name).getInt(sender);
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Could not recover choices for Cast", error);
        }
        return -1;
    }

    static boolean validQuality(int quality) {
        return quality >= 0 && quality <= 6;
    }

    private static void copyQuality(Object source, Object target, boolean toPopup)
            throws ReflectiveOperationException {
        Object from = read(source, toPopup ? "h1" : "z");
        Object to = read(target, toPopup ? "z" : "h1");
        if (from == null || to == null || from == to) return;
        Field fromMode = field(from.getClass(), "e");
        int mode = fromMode.getInt(from);
        if (!validQuality(mode)) return;

        Object sourcePlayer = player(read(source, toPopup ? "a0" : "e"));
        Object targetPlayer = player(read(target, toPopup ? "e" : "a0"));
        if (sourcePlayer == null || targetPlayer == null) return;
        if (sourcePlayer != targetPlayer) copyVideoConstraints(sourcePlayer, targetPlayer);
        field(to.getClass(), "e").setInt(to, mode);
    }

    private static void copyVideoConstraints(Object source, Object target) throws ReflectiveOperationException {
        Class<?> contract = Class.forName("androidx.media3.common.Player");
        Class<?> parameters = Class.forName(PARAMETERS);
        Method get = contract.getMethod("getTrackSelectionParameters");
        Object old = get.invoke(source);
        Object current = get.invoke(target);
        Object builder = parameters.getMethod("buildUpon").invoke(current);
        Class<?> builderType = Class.forName(PARAMETERS + "$Builder");
        builderType.getMethod("setMaxVideoSize", int.class, int.class).invoke(builder,
                parameters.getField("maxVideoWidth").getInt(old),
                parameters.getField("maxVideoHeight").getInt(old));
        builderType.getMethod("setForceHighestSupportedBitrate", boolean.class).invoke(builder,
                parameters.getField("forceHighestSupportedBitrate").getBoolean(old));
        Object selection = builderType.getMethod("build").invoke(builder);
        if (!selection.equals(current)) {
            contract.getMethod("setTrackSelectionParameters", parameters).invoke(target, selection);
        }
    }

    private static Object player(Object view) throws ReflectiveOperationException {
        Object implementation = read(view, "videoViewImpl");
        Object delegate = read(implementation, "delegate");
        Object wrapper = read(delegate, "media3Player");
        return read(wrapper, "player");
    }

    private static Object read(Object owner, String name) throws ReflectiveOperationException {
        return owner == null ? null : field(owner.getClass(), name).get(owner);
    }

    private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
        for (Class<?> type = owner; type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Runtime view and delegate types can be subclasses.
            }
        }
        throw new NoSuchFieldException(owner.getName() + "." + name);
    }
}
