package app.keyboardspeed.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;

/**
 * Adds a 'Go to channel' item to the menu of videos in feeds and lists, which opens the channel of the video.
 * <p>
 * The channel of the video is looked up with the channel id request of the Morphe YouTube patches, and opened with
 * a browse command, the same as tapping the channel of a video.
 */
@SuppressWarnings("unused")
public final class GoToChannelMenuItemPatch {
    private static final String TAG = "GoToChannelMenuItem";

    private static final String MORPHE_FLYOUT_UTILS = "app.morphe.extension.youtube.patches.utils.FlyoutUtils";
    private static final String MORPHE_CHANNEL_ID_REQUEST =
            "app.morphe.extension.youtube.patches.utils.requests.ChannelIdRequest";
    private static final String MORPHE_UTILS = "app.morphe.extension.shared.Utils";

    private static final String[] ICON_NAMES = {
            // The themed icons follow the light and dark theme of the app.
            "yt_outline_person_circle_vd_theme_24",
            "yt_outline_experimental_person_circle_vd_theme_24",
            "yt_outline_experimental_person2_vd_theme_24",
    };
    private static final String ITEM_TEXT = "Go to channel";

    /**
     * Field of the browse endpoint in a command, and of the browse id in the endpoint.
     */
    private static final int BROWSE_ENDPOINT_FIELD = 48687626;
    private static final int BROWSE_ENDPOINT_BROWSE_ID_FIELD = 2;

    /**
     * Time for the menu to close, before the channel is opened.
     */
    private static final long OPEN_CHANNEL_DELAY_MS = 150;

    private GoToChannelMenuItemPatch() {
    }

    /**
     * Injection point. Called when the menu of a video in a feed or list opens,
     * before the Morphe items are added.
     *
     * @param menu  The menu, for the flyout menu utilities of Morphe.
     * @param index The index of the next item.
     * @return The index of the next item.
     */
    public static int addMenuItem(Object menu, int index) {
        try {
            Class<?> flyoutUtils = morpheClass(MORPHE_FLYOUT_UTILS);
            String videoId = (String) flyoutUtils.getMethod("getFlyoutVideoId").invoke(null);
            if (videoId == null || videoId.isEmpty()) {
                return index; // Not the menu of a video, such as the menu of a post.
            }

            Activity activity = getActivity();
            if (activity == null) {
                return index;
            }
            // Look up the channel already, so it opens right away when the item is tapped.
            final Object request = fetchChannel(videoId);

            Drawable icon = getIcon(activity);
            View.OnClickListener onClick = view -> {
                dismissMenu();
                openChannel(videoId, request);
            };

            Method addButton = flyoutUtils.getMethod("addFlyoutButton", Object.class, Drawable.class,
                    String.class, View.OnClickListener.class, int.class);
            final int next = (int) addButton.invoke(null, menu, icon, ITEM_TEXT, onClick, index);
            return next < 0 ? index : next;
        } catch (Exception ex) {
            Log.e(TAG, "addMenuItem failure", ex);
            return index;
        }
    }

    /**
     * @return The channel id request of Morphe for the video, or null if not available.
     */
    private static Object fetchChannel(String videoId) {
        try {
            return morpheClass(MORPHE_CHANNEL_ID_REQUEST).getMethod("fetchRequestIfNeeded", String.class)
                    .invoke(null, videoId);
        } catch (Exception ex) {
            Log.e(TAG, "Morphe channel id request not found", ex);
            return null;
        }
    }

    /**
     * Opens the channel of the video. Must be called on the main thread.
     */
    private static void openChannel(String videoId, Object request) {
        if (request == null) {
            showToast("Go to channel is not available");
            return;
        }
        new Thread(() -> {
            String channelId = null;
            try {
                // Waits up to a few seconds for the request.
                Pair<?, ?> channelInfo = (Pair<?, ?>) request.getClass().getMethod("getChannelInfo").invoke(request);
                if (channelInfo != null && channelInfo.second instanceof String id && !id.isEmpty()) {
                    channelId = id;
                }
            } catch (Exception ex) {
                Log.e(TAG, "Channel lookup failed for video: " + videoId, ex);
            }

            final String channelToOpen = channelId;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (channelToOpen == null) {
                    showToast("Could not find the channel of this video");
                    return;
                }
                try {
                    if (!Morphe.executeCommand(browseCommand(channelToOpen))) {
                        showToast("Go to channel is not available");
                    }
                } catch (IOException ex) {
                    Log.e(TAG, "openChannel failure", ex);
                }
            }, OPEN_CHANNEL_DELAY_MS);
        }, "GoToChannel").start();
    }

    /**
     * @return The serialized command { browseEndpoint { browseId: channelId } }.
     */
    private static byte[] browseCommand(String channelId) throws IOException {
        ByteArrayOutputStream endpoint = new ByteArrayOutputStream();
        Proto.writeBytesField(endpoint, BROWSE_ENDPOINT_BROWSE_ID_FIELD, Proto.utf8(channelId));
        ByteArrayOutputStream command = new ByteArrayOutputStream();
        Proto.writeBytesField(command, BROWSE_ENDPOINT_FIELD, endpoint.toByteArray());
        return command.toByteArray();
    }

    private static Drawable getIcon(Context context) {
        for (String name : ICON_NAMES) {
            final int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
            if (id != 0) {
                return context.getDrawable(id);
            }
        }
        return null;
    }

    private static void dismissMenu() {
        try {
            morpheClass(MORPHE_FLYOUT_UTILS).getMethod("dismissFlyout").invoke(null);
        } catch (Exception ex) {
            Log.e(TAG, "dismissMenu failure", ex);
        }
    }

    private static void showToast(String text) {
        Activity activity = getActivity();
        if (activity != null) {
            Toast.makeText(activity, text, Toast.LENGTH_SHORT).show();
        }
    }

    private static Activity getActivity() {
        try {
            return (Activity) morpheClass(MORPHE_UTILS).getMethod("getActivity").invoke(null);
        } catch (Exception ex) {
            Log.e(TAG, "getActivity failure", ex);
            return null;
        }
    }

    private static Class<?> morpheClass(String name) throws ClassNotFoundException {
        return Class.forName(name, true, GoToChannelMenuItemPatch.class.getClassLoader());
    }
}
