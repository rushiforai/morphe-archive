/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.sound;

import android.app.Activity;
import android.app.Fragment;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.ContentProviderClient;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.os.RemoteException;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

public final class CustomSounds extends Fragment {
    private static final String KIND = "sound_kind";
    public static final String NOTIFICATION = "custom_notification_sound";
    public static final String RINGTONE = "custom_ringtone";
    private static final int PICK_SOUND = 1043;
    private Runnable onChanged;

    private static boolean validKind(String kind) {
        return NOTIFICATION.equals(kind) || RINGTONE.equals(kind);
    }

    private static File selectedFile(Context context, String kind) {
        if (context == null || !validKind(kind)) return null;
        String name = ZaxorPrefs.of(context).getString(kind, null);
        if (name == null || !name.startsWith("zaxor-sound-") || name.contains("/")) return null;
        File file = new File(context.getFilesDir(), name);
        return file.isFile() && file.length() > 0 ? file : null;
    }

    public static boolean isSelected(Context context, String kind) {
        return selectedFile(context, kind) != null;
    }

    public static Notification.Builder notificationBuilder(Context context, String channelId) {
        try {
            return new Notification.Builder(context, customChannel(context, channelId));
        } finally {
            PerContactSounds.popCompatBuilder();
        }
    }

    static String customChannel(Context context, String channelId) {
        String activeCid = PerContactSounds.activeConvId();
        boolean lockedRedact = activeCid != null
            && app.zaxor.extension.zalo.passcode.BiometricLock.shouldRedactNotificationForChat(context, activeCid);
        File contactFile = lockedRedact ? null : PerContactSounds.resolveActiveContactFile(context);
        String contactLabel = contactFile != null ? PerContactSounds.resolveActiveContactLabel(context) : null;
        File file = contactFile != null ? contactFile : selectedFile(context, NOTIFICATION);
        if (file == null || channelId == null) return channelId;
        String lowerChannel = channelId.toLowerCase(java.util.Locale.ROOT);
        // Never hijack VoIP / outgoing / ongoing call notification channels (prevents outgoing calls
        // from triggering custom notification ringtones, vibration & incoming-call flash — Issue #151).
        if (lowerChannel.contains("call") || lowerChannel.contains("voip")) return channelId;
        String channelPrefix = contactFile != null ? "zaxor_csound_" : "zaxor_sound_";
        try {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            NotificationChannel original = manager.getNotificationChannel(channelId);
            if (original == null || (contactFile == null && original.getSound() == null)
                    || original.getImportance() < NotificationManager.IMPORTANCE_DEFAULT) return channelId;
            AudioAttributes attributes = original.getAudioAttributes();
            int usage = attributes == null ? AudioAttributes.USAGE_NOTIFICATION : attributes.getUsage();
            // Exclude USAGE_NOTIFICATION_RINGTONE (6) and USAGE_NOTIFICATION_COMMUNICATION_REQUEST (7 = call notifications).
            if (usage != AudioAttributes.USAGE_NOTIFICATION && (usage < 8 || usage > 10)) return channelId;
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                .digest(channelId.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            String key = android.util.Base64.encodeToString(digest,
                android.util.Base64.NO_WRAP | android.util.Base64.URL_SAFE);
            String customId = channelPrefix + key + "_" + file.getName();
            Uri sound = new Uri.Builder().scheme("content")
                .authority(context.getPackageName() + ".zaxor.sounds")
                .appendPath(file.getName()).build();
            NotificationChannel existing = manager.getNotificationChannel(customId);
            // Channel settings survive reboot, but temporary URI grants can be lost.
            // Renew access only if the channel is still using this app-provided sound.
            if (existing == null || sound.equals(existing.getSound())) {
                grantChannelSoundAccess(context, sound);
            }
            if (existing == null) {
                CharSequence channelName = (contactLabel != null && !contactLabel.isEmpty())
                    ? (original.getName() + " · " + contactLabel)
                    : original.getName();
                NotificationChannel channel = new NotificationChannel(customId,
                    channelName, original.getImportance());
                channel.setDescription(original.getDescription());
                channel.setGroup(original.getGroup());
                channel.setShowBadge(original.canShowBadge());
                channel.enableLights(original.shouldShowLights());
                channel.setLightColor(original.getLightColor());
                channel.setVibrationPattern(original.getVibrationPattern());
                channel.enableVibration(original.shouldVibrate());
                channel.setLockscreenVisibility(original.getLockscreenVisibility());
                channel.setBypassDnd(original.canBypassDnd());
                if (Build.VERSION.SDK_INT >= 29) channel.setAllowBubbles(original.canBubble());
                if (Build.VERSION.SDK_INT >= 30 && original.getConversationId() != null) {
                    channel.setConversationId(original.getParentChannelId(), original.getConversationId());
                }
                channel.setSound(sound, attributes);
                manager.createNotificationChannel(channel);
            }
            return customId;
        } catch (Exception failure) {
            ZaxorLog.w(Patch.CUSTOM_SOUNDS, "CustomSounds", "Custom notification channel unavailable; using original");
            return channelId;
        }
    }

    private static void grantChannelSoundAccess(Context context, Uri sound) {
        try {
            context.grantUriPermission("android", sound, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException failure) {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_SOUNDS, "CustomSounds", "could not grant the sound to android", failure);
        }
        try {
            context.grantUriPermission("com.android.systemui", sound, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException failure) {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_SOUNDS, "CustomSounds", "could not grant the sound to systemui", failure);
        }
    }

    public static void reset(Context context, String kind) {
        File previous = selectedFile(context, kind);
        if (ZaxorPrefs.of(context).edit().remove(kind).commit()
                && previous != null) previous.delete();
    }

    public static void setRingtoneDataSource(MediaPlayer player, Context context, Uri original)
            throws IOException {
        setDataSource(player, context, original, RINGTONE);
    }

    public static void setNotificationDataSource(MediaPlayer player, Context context, Uri original)
            throws IOException {
        setDataSource(player, context, original, NOTIFICATION);
    }

    private static void setDataSource(MediaPlayer player, Context context, Uri original, String kind)
            throws IOException {
        File file = selectedFile(context, kind);
        if (file != null) {
            try {
                player.setDataSource(file.getAbsolutePath());
                return;
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.w(Patch.CUSTOM_SOUNDS, "CustomSounds", "Custom sound unavailable; using original");
            }
        }
        player.setDataSource(context, original);
    }

    public static boolean pick(Context context, String kind, Runnable onChanged) {
        if (!validKind(kind)) return false;
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) return false;
            context = base;
        }
        if (!(context instanceof Activity)) return false;
        Activity activity = (Activity) context;
        if (activity.isFinishing() || (Build.VERSION.SDK_INT >= 26
            && activity.getFragmentManager().isStateSaved())) return false;
        CustomSounds fragment = new CustomSounds();
        Bundle arguments = new Bundle();
        arguments.putString(KIND, kind);
        fragment.setArguments(arguments);
        fragment.onChanged = onChanged;
        activity.getFragmentManager().beginTransaction().add(fragment, "zaxor-sound-picker").commit();
        return true;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) return;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        try {
            startActivityForResult(intent, PICK_SOUND);
        } catch (ActivityNotFoundException failure) {
            ZaxorLog.w(Patch.CUSTOM_SOUNDS, "CustomSounds", "no document picker for audio", failure);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.CUSTOM_SOUNDS, getActivity());
            Toast.makeText(getActivity(), vietnamese ? "Không thể mở trình chọn âm thanh" : "Cannot open audio picker",
                Toast.LENGTH_SHORT).show();
            getFragmentManager().beginTransaction().remove(this).commit();
        }
    }

    @Override public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_SOUND) return;
        if (resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.CUSTOM_SOUNDS, getActivity());
            try {
                save(getActivity(), getArguments().getString(KIND), data.getData());
                if (onChanged != null) onChanged.run();
                Toast.makeText(getActivity(), vietnamese ? "Đã lưu âm thanh" : "Sound saved", Toast.LENGTH_SHORT).show();
            } catch (Exception failure) {
                ZaxorLog.e(Patch.CUSTOM_SOUNDS, "CustomSounds", "picked audio file could not be saved", failure);
                Toast.makeText(getActivity(), vietnamese ? "Không thể tải tệp âm thanh này" : "Could not load this audio file",
                    Toast.LENGTH_SHORT).show();
            }
        }
        getFragmentManager().beginTransaction().remove(this).commit();
    }

    private static void save(Context context, String kind, Uri uri) throws IOException {
        if (!validKind(kind)) throw new IllegalArgumentException("Unknown sound type");
        if (!app.zaxor.aurora.ExternalDocument.accepts(context, uri) || !hasExplicitReadGrant(context, uri)) {
            throw new IllegalArgumentException("No read grant for an external document");
        }
        File file = File.createTempFile("zaxor-sound-", ".audio", context.getFilesDir());
        boolean saved = false;
        try {
            // Pin the client to the authority that passed the external-provider check. Do not
            // let the incoming intent select a different resolver or use this app's permissions.
            try (ContentProviderClient provider = context.getContentResolver()
                    .acquireUnstableContentProviderClient(uri.getAuthority())) {
                if (provider == null) throw new IOException("Audio document provider unavailable");
                copyDocument(provider, uri, file);
            } catch (RemoteException failure) {
                throw new IOException("Audio document provider unavailable", failure);
            }
            MediaPlayer probe = new MediaPlayer();
            try (java.io.FileInputStream input = new java.io.FileInputStream(file)) {
                probe.setDataSource(input.getFD());
                probe.prepare();
                if (probe.getDuration() <= 0) throw new IOException("Invalid audio duration");
            } finally {
                probe.release();
            }
            SharedPreferences prefs = ZaxorPrefs.of(context);
            File previous = selectedFile(context, kind);
            if (!prefs.edit().putString(kind, file.getName()).commit()) throw new IOException("Sound not saved");
            saved = true;
            if (previous != null) previous.delete();
        } finally {
            if (!saved) file.delete();
        }
    }

    static boolean hasExplicitReadGrant(Context context, Uri uri) {
        return context != null && uri != null && "content".equals(uri.getScheme())
            && context.checkUriPermission(uri, Process.myPid(), Process.myUid(),
                Intent.FLAG_GRANT_READ_URI_PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    private static void copyDocument(ContentProviderClient provider, Uri uri, File file)
            throws IOException, RemoteException {
        try (AssetFileDescriptor asset = provider.openTypedAssetFileDescriptor(uri, "*/*", null)) {
            if (asset == null) throw new IOException("Missing audio document");
            try (InputStream input = asset.createInputStream();
                 FileOutputStream output = new FileOutputStream(file)) {
                byte[] buffer = new byte[8192];
                long size = 0;
                int count;
                while ((count = input.read(buffer)) != -1) {
                    size += count;
                    if (size > 20L * 1024 * 1024) throw new IOException("Audio exceeds 20 MiB");
                    output.write(buffer, 0, count);
                }
                if (size == 0) throw new IOException("Empty audio document");
            }
        }
    }
}
