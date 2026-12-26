/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.sound;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Process;
import android.provider.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 32)
public class CustomSoundsChannelRobolectricTest {
    private final List<String> recipients = new ArrayList<>();
    private Context context;
    private NotificationManager manager;
    private File soundFile;

    @Before public void setUp() throws Exception {
        context = new ContextWrapper(RuntimeEnvironment.getApplication()) {
            @Override public void grantUriPermission(String target, Uri uri, int flags) {
                assertEquals("content", uri.getScheme());
                assertEquals(getPackageName() + ".zaxor.sounds", uri.getAuthority());
                assertEquals(soundFile.getName(), uri.getLastPathSegment());
                assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, flags);
                recipients.add(target);
            }
        };
        manager = context.getSystemService(NotificationManager.class);
        soundFile = new File(context.getFilesDir(), "zaxor-sound-test.audio");
        try (FileOutputStream output = new FileOutputStream(soundFile)) {
            output.write(1);
        }
        ZaxorPrefs.of(context).edit().putString(CustomSounds.NOTIFICATION, soundFile.getName()).commit();
    }

    @After public void tearDown() {
        CustomSounds.reset(context, CustomSounds.NOTIFICATION);
    }

    @Test public void existingChannelRenewsAccessWithoutCreatingAnotherChannel() {
        NotificationChannel original = new NotificationChannel("messages", "Messages",
            NotificationManager.IMPORTANCE_DEFAULT);
        original.setSound(Settings.System.DEFAULT_NOTIFICATION_URI, null);
        manager.createNotificationChannel(original);

        String customId = CustomSounds.customChannel(context, "messages");
        assertNotEquals("messages", customId);
        assertEquals(Arrays.asList("android", "com.android.systemui"), recipients);
        Uri selectedSound = manager.getNotificationChannel(customId).getSound();
        int channelCount = manager.getNotificationChannels().size();
        recipients.clear();

        assertEquals(customId, CustomSounds.customChannel(context, "messages"));
        assertEquals(Arrays.asList("android", "com.android.systemui"), recipients);
        assertEquals(selectedSound, manager.getNotificationChannel(customId).getSound());
        assertEquals(channelCount, manager.getNotificationChannels().size());
    }

    @Test public void callsAndQuietChannelsDoNotGrantSoundAccess() {
        manager.createNotificationChannel(new NotificationChannel("voip_calls", "Calls",
            NotificationManager.IMPORTANCE_HIGH));
        manager.createNotificationChannel(new NotificationChannel("quiet_messages", "Quiet messages",
            NotificationManager.IMPORTANCE_LOW));

        assertEquals("voip_calls", CustomSounds.customChannel(context, "voip_calls"));
        assertEquals("quiet_messages", CustomSounds.customChannel(context, "quiet_messages"));
        assertTrue(recipients.isEmpty());
    }

    @Test public void perContactToneDoesNotUnmuteAnExplicitlySilentChannel() throws Exception {
        NotificationChannel original = new NotificationChannel("muted_contact", "Muted contact",
            NotificationManager.IMPORTANCE_DEFAULT);
        original.setSound(null, null);
        manager.createNotificationChannel(original);
        String cid = "fixture_contact";
        ZaxorPrefs.of(context).edit()
            .putString(ZaxorPrefs.PER_CONTACT_SOUND_PREFIX + cid, soundFile.getName()).commit();
        java.lang.reflect.Field field = PerContactSounds.class.getDeclaredField("ACTIVE_CONV_ID");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<String> active = (ThreadLocal<String>) field.get(null);
        active.set(cid);
        try {
            assertEquals(soundFile, PerContactSounds.resolveActiveContactFile(context));
            assertNull(manager.getNotificationChannel("muted_contact").getSound());
            assertEquals("muted_contact", CustomSounds.customChannel(context, "muted_contact"));
            assertTrue(recipients.isEmpty());
        } finally {
            PerContactSounds.popCompatBuilder();
            ZaxorPrefs.of(context).edit().remove(ZaxorPrefs.PER_CONTACT_SOUND_PREFIX + cid).commit();
        }
    }

    @Test public void contactMatchingIsRestrictedToDirectAndGroupMessages() {
        assertTrue(PerContactSounds.isContactNotificationType("chat_1_1"));
        assertTrue(PerContactSounds.isContactNotificationType("chat_group"));
        assertFalse(PerContactSounds.isContactNotificationType("hidden"));
        assertFalse(PerContactSounds.isContactNotificationType("call"));
        assertFalse(PerContactSounds.isContactNotificationType(null));
    }

    @Test public void importingSoundRequiresAnExplicitGrantForThatContentUri() {
        Uri chosen = Uri.parse("content://test.documents/document/chosen");
        Context grants = new ContextWrapper(context) {
            @Override public int checkUriPermission(Uri uri, int pid, int uid, int flags) {
                assertEquals(Process.myPid(), pid);
                assertEquals(Process.myUid(), uid);
                assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, flags);
                return chosen.equals(uri) ? PackageManager.PERMISSION_GRANTED : PackageManager.PERMISSION_DENIED;
            }
        };
        assertTrue(CustomSounds.hasExplicitReadGrant(grants, chosen));
        assertFalse(CustomSounds.hasExplicitReadGrant(grants, Uri.parse("content://test.documents/document/other")));
        assertFalse(CustomSounds.hasExplicitReadGrant(grants, Uri.parse("file:///cached-sound")));
        assertFalse(CustomSounds.hasExplicitReadGrant(grants, null));
    }

    @Test public void contactSettingsRequireOneChannelForTheSelectedFile() {
        String suffix = "_" + soundFile.getName();
        manager.createNotificationChannel(new NotificationChannel("zaxor_sound_global" + suffix, "Global",
            NotificationManager.IMPORTANCE_DEFAULT));
        manager.createNotificationChannel(new NotificationChannel("zaxor_csound_other_zaxor-sound-other.audio",
            "Another conversation", NotificationManager.IMPORTANCE_DEFAULT));
        assertNull(PerContactSounds.findUniqueSoundChannel(context, soundFile));

        String target = "zaxor_csound_first" + suffix;
        manager.createNotificationChannel(new NotificationChannel(target, "Messages",
            NotificationManager.IMPORTANCE_DEFAULT));
        assertEquals(target, PerContactSounds.findUniqueSoundChannel(context, soundFile));

        manager.createNotificationChannel(new NotificationChannel("zaxor_csound_second" + suffix, "Another route",
            NotificationManager.IMPORTANCE_DEFAULT));
        assertNull(PerContactSounds.findUniqueSoundChannel(context, soundFile));
    }
}
