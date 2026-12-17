package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
import android.content.Context;
import android.content.Intent;
import android.content.LocusId;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;

public final class ChatBubblesPatch {

    private static final String SETTING_KEY = "chat_bubbles";
    private static final String PIN_CLASS =
            "com.reddit.matrix.feature.chats.actions.QuickActionType$Pin";
    private static final String DEEP_LINK_MODULE_CLASS =
            "com.reddit.matrix.deeplink.MatrixDeepLinkModule";
    private static final String BUBBLE_ACTIVITY_CLASS =
            "app.bin0culars.extension.reddit.ChatBubbleActivity";
    private static final String CHANNEL_ID = "bin0culars_chat_bubbles";
    private static final String SHORTCUT_PREFIX = "bin0_chat_bubble_";
    private static final String CONVERSATION_CATEGORY = "android.shortcut.conversation";
    private static final int BUBBLE_DESIRED_HEIGHT_DP = 600;

    private static Object marker;
    private static boolean markerTried;

    private ChatBubblesPatch() {}

    public static boolean isEnabled() {
        return BinocularsMods.isEnabled(SETTING_KEY);
    }

    private static Object getMarker() {
        if (!markerTried) {
            markerTried = true;
            try {
                Constructor<?> ctor = Class.forName(PIN_CLASS).getDeclaredConstructor();
                ctor.setAccessible(true);
                marker = ctor.newInstance();
            } catch (Throwable ignored) {
                marker = null;
            }
        }
        return marker;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static ArrayList addBubbleAction(ArrayList actions) {
        try {
            if (actions == null || !isEnabled()) {
                return actions;
            }
            Object bubbleMarker = getMarker();
            if (bubbleMarker == null) {
                return actions;
            }
            for (Object item : actions) {
                if (item == null) {
                    continue;
                }
                String name = item.getClass().getName();
                if (name.endsWith("$Accept")
                        || name.endsWith("$Ignore")
                        || name.endsWith("$ReportSpam")) {
                    return actions;
                }
            }
            // Return a fresh list so the non-parcelable marker identity is never saved into args.
            ArrayList updated = new ArrayList(actions.size() + 1);
            updated.add(bubbleMarker);
            updated.addAll(actions);
            return updated;
        } catch (Throwable ignored) {
            return actions;
        }
    }

    public static boolean isBubbleAction(Object type) {
        return type != null && type == marker;
    }

    public static String getActionLabel(Object type) {
        try {
            if (!isBubbleAction(type)) {
                return null;
            }
            Context ctx = GlassNavPatch.getApplicationContext();
            if (ctx == null) {
                return null;
            }
            return getStringResource(ctx, "bin0culars_chat_bubble_action");
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean onQuickAction(String chatId, Object type) {
        try {
            if (!isBubbleAction(type)) {
                return false;
            }
            openBubble(chatId);
            return true;
        } catch (Throwable ignored) {
            return isBubbleAction(type);
        }
    }

    public static void onChatScreenClosed(Activity activity) {
        if (activity instanceof ChatBubbleActivity
                && !activity.isFinishing()
                && !activity.isChangingConfigurations()) {
            activity.finish();
        }
    }

    private static void openBubble(String roomId) {
        Context ctx = GlassNavPatch.getApplicationContext();
        if (ctx == null) {
            return;
        }
        if (roomId == null || roomId.isEmpty() || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            showFailedToast(ctx);
            return;
        }

        try {
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm == null) {
                showFailedToast(ctx);
                return;
            }
            if (!nm.areNotificationsEnabled()) {
                showToast(ctx, "bin0culars_chat_bubble_notifications");
                openAppSettings(ctx, Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                return;
            }

            int notificationId = roomId.hashCode();
            String shortcutId = SHORTCUT_PREFIX + Integer.toHexString(notificationId);

            String channelName = getStringResource(ctx, "bin0culars_chat_bubble_channel");
            if (channelName == null) {
                channelName = "";
            }
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, channelName, NotificationManager.IMPORTANCE_HIGH);
            channel.setAllowBubbles(true);
            nm.createNotificationChannel(channel);

            int appIconRes = ctx.getApplicationInfo().icon;
            Icon icon = Icon.createWithResource(ctx, appIconRes);
            String title = getStringResource(ctx, "bin0culars_chat_bubble_title");
            if (title == null) {
                title = "";
            }
            Person person = new Person.Builder()
                    .setName(title)
                    .setIcon(icon)
                    .setImportant(true)
                    .build();

            ShortcutManager shortcutManager = ctx.getSystemService(ShortcutManager.class);
            if (shortcutManager == null) {
                showFailedToast(ctx);
                return;
            }
            String encodedRoomId = Uri.encode(roomId);
            Intent shortcutIntent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://chat.reddit.com/room/" + encodedRoomId))
                    .setPackage(ctx.getPackageName());
            ShortcutInfo shortcut = new ShortcutInfo.Builder(ctx, shortcutId)
                    .setShortLabel(title)
                    .setLongLived(true)
                    .setPerson(person)
                    .setIcon(icon)
                    .setCategories(Collections.singleton(CONVERSATION_CATEGORY))
                    .setIntent(shortcutIntent)
                    .build();
            shortcutManager.pushDynamicShortcut(shortcut);

            if (!canBubble(nm, shortcutId)) {
                showToast(ctx, "bin0culars_chat_bubble_allow");
                openAppSettings(ctx, Settings.ACTION_APP_NOTIFICATION_BUBBLE_SETTINGS);
                return;
            }

            Intent chatIntent = createChatIntent(ctx, encodedRoomId);
            if (chatIntent == null) {
                showFailedToast(ctx);
                return;
            }
            int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE;
            PendingIntent pendingIntent =
                    PendingIntent.getActivity(ctx, notificationId, chatIntent, pendingFlags);

            int smallIcon = ctx.getResources()
                    .getIdentifier("notification_icon", "drawable", ctx.getPackageName());
            if (smallIcon == 0) {
                smallIcon = appIconRes;
            }
            Notification.BubbleMetadata bubbleMetadata =
                    new Notification.BubbleMetadata.Builder(pendingIntent, icon)
                            .setDesiredHeight(BUBBLE_DESIRED_HEIGHT_DP)
                            .setAutoExpandBubble(true)
                            .setSuppressNotification(true)
                            .build();
            Notification notification = new Notification.Builder(ctx, CHANNEL_ID)
                    .setSmallIcon(smallIcon)
                    .setShortcutId(shortcutId)
                    .setLocusId(new LocusId(shortcutId))
                    .setCategory(Notification.CATEGORY_MESSAGE)
                    .setStyle(new Notification.MessagingStyle(person).setConversationTitle(title))
                    .setContentIntent(pendingIntent)
                    .setBubbleMetadata(bubbleMetadata)
                    .build();
            nm.notify(notificationId, notification);
        } catch (Throwable ignored) {
            showFailedToast(ctx);
        }
    }

    private static boolean canBubble(NotificationManager nm, String shortcutId) {
        int pref = nm.getBubblePreference();
        if (pref == NotificationManager.BUBBLE_PREFERENCE_ALL) {
            return true;
        }
        if (pref == NotificationManager.BUBBLE_PREFERENCE_SELECTED) {
            NotificationChannel conv = nm.getNotificationChannel(CHANNEL_ID, shortcutId);
            return conv != null && conv.canBubble();
        }
        return false;
    }

    private static void showFailedToast(Context ctx) {
        showToast(ctx, "bin0culars_chat_bubble_failed");
    }

    private static Intent createChatIntent(Context ctx, String encodedRoomId) throws Exception {
        Bundle bundle = new Bundle();
        bundle.putString("room_id", encodedRoomId);
        Method matrixChat = Class.forName(DEEP_LINK_MODULE_CLASS)
                .getDeclaredMethod("matrixChat", Context.class, Bundle.class);
        matrixChat.setAccessible(true);
        Intent intent = (Intent) matrixChat.invoke(null, ctx, bundle);
        if (intent == null) {
            return null;
        }
        intent.removeFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        intent.setClassName(ctx, BUBBLE_ACTIVITY_CLASS);
        return intent;
    }

    private static void openAppSettings(Context ctx, String action) {
        Intent intent = new Intent(action)
                .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.getPackageName())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }

    private static String getStringResource(Context ctx, String name) {
        int resId = ctx.getResources().getIdentifier(name, "string", ctx.getPackageName());
        return resId != 0 ? ctx.getString(resId) : null;
    }

    private static void showToast(Context ctx, String stringName) {
        String message = getStringResource(ctx, stringName);
        if (message == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show();
        } else {
            new Handler(Looper.getMainLooper())
                    .post(() -> Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show());
        }
    }
}
