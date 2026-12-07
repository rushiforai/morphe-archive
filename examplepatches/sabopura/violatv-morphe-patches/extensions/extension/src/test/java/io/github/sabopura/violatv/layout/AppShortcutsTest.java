package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Resources;
import android.util.DisplayMetrics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

public class AppShortcutsTest {
    private Application app;
    private ShortcutManager shortcuts;
    private PackageManager packages;
    private final List<ShortcutInfo> dynamic = new ArrayList<>();
    private final List<ShortcutInfo> pinned = new ArrayList<>();

    @Before
    public void phone() {
        Switches.reset();
        AppShortcuts.worker = Runnable::run;
        app = mock(Application.class);
        when(app.getApplicationContext()).thenReturn(app);
        when(app.getPackageName()).thenReturn("tv.twitch.android.app.violatv");
        shortcuts = mock(ShortcutManager.class);
        when(app.getSystemService(ShortcutManager.class)).thenReturn(shortcuts);
        when(shortcuts.getDynamicShortcuts()).thenReturn(dynamic);
        when(shortcuts.getPinnedShortcuts()).thenReturn(pinned);
        when(shortcuts.getMaxShortcutCountPerActivity()).thenReturn(5);
        packages = mock(PackageManager.class);
        when(app.getPackageManager()).thenReturn(packages);
        ResolveInfo landing = new ResolveInfo();
        landing.activityInfo = new ActivityInfo();
        landing.activityInfo.packageName = "tv.twitch.android.app.violatv";
        landing.activityInfo.name = "tv.twitch.android.app.core.LandingActivity";
        when(packages.resolveActivity(any(Intent.class), anyInt())).thenReturn(landing);
        Resources resources = mock(Resources.class);
        when(resources.getDisplayMetrics()).thenReturn(new DisplayMetrics());
        when(app.getResources()).thenReturn(resources);
    }

    @After
    public void reset() {
        Switches.reset();
    }

    private static ShortcutInfo published(String id, String label, int rank, boolean enabled) {
        ShortcutInfo shortcut = mock(ShortcutInfo.class);
        when(shortcut.getId()).thenReturn(id);
        when(shortcut.getShortLabel()).thenReturn(label);
        when(shortcut.getRank()).thenReturn(rank);
        when(shortcut.isEnabled()).thenReturn(enabled);
        return shortcut;
    }

    private static Map<String, String> names(String... pairs) {
        Map<String, String> names = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) names.put(pairs[i], pairs[i + 1]);
        return names;
    }

    @SuppressWarnings("unchecked")
    private List<ShortcutInfo> added() {
        ArgumentCaptor<List<ShortcutInfo>> made = ArgumentCaptor.forClass(List.class);
        verify(shortcuts).addDynamicShortcuts(made.capture());
        return made.getValue();
    }

    @Test
    public void userNamesBecomeChannelsUpToFourAndOtherWordsAreSkipped() {
        Map<String, String> names = AppShortcuts.names(new String[] {"@Night_Owl42", "夜ふかし", "twitch.tv/x", "night_owl42", "a", "b", "c", "d"});
        assertEquals(Arrays.asList("night_owl42", "a", "b", "c"), new ArrayList<>(names.keySet()));
        assertEquals("Night_Owl42", names.get("night_owl42"));
        assertTrue(AppShortcuts.names(new String[] {"a_name_longer_than_25_letters"}).isEmpty());
    }

    /** A name typed in full-width letters, as a Japanese keyboard may, is the same channel (QA 1.1.0, R1a-4). */
    @Test
    public void aFullWidthNameIsTheSameChannel() {
        assertEquals("Night_Owl42", AppShortcuts.names(new String[] {"＠Ｎｉｇｈｔ＿Ｏｗｌ４２"}).get("night_owl42"));
    }

    @Test
    public void theListIsPublishedInItsOrderAndOpensEachChannelInThisApp() {
        AppShortcuts.publish(app, names("a", "A", "b", "b"), false);
        assertEquals(2, added().size());
        verify(shortcuts, never()).removeDynamicShortcuts(anyList());
        verify(shortcuts, never()).disableShortcuts(anyList(), anyString());
        verify(shortcuts, never()).enableShortcuts(anyList());
        assertTrue(AppShortcuts.opener(app) != null);
    }

    @Test
    public void whatIsAlreadyPublishedAsListedIsNotAskedAgain() {
        dynamic.add(published(AppShortcuts.PREFIX + "b", "b", 3, true));
        dynamic.add(published(AppShortcuts.PREFIX + "a", "A", 2, true));
        dynamic.add(published("conversation", "Whisper", 0, true));
        AppShortcuts.publish(app, names("a", "A", "b", "b"), false);
        verify(shortcuts, never()).addDynamicShortcuts(anyList());
    }

    @Test
    public void aChangedLabelOrderOrNameIsPublishedAgain() {
        dynamic.add(published(AppShortcuts.PREFIX + "a", "A", 0, true));
        dynamic.add(published(AppShortcuts.PREFIX + "b", "b", 1, true));
        assertFalse(AppShortcuts.published(new ArrayList<>(dynamic), names("a", "a", "b", "b")));
        assertFalse(AppShortcuts.published(new ArrayList<>(dynamic), names("b", "b", "a", "A")));
        assertFalse(AppShortcuts.published(new ArrayList<>(dynamic), names("a", "A")));
        assertTrue(AppShortcuts.published(new ArrayList<>(dynamic), names("a", "A", "b", "b")));
        AppShortcuts.publish(app, names("a", "a", "b", "b"), false);
        assertEquals(2, added().size());
    }

    @Test
    public void aChannelTakenOffTheListGoesAndOnTheHomeScreenGreysOut() {
        dynamic.add(published(AppShortcuts.PREFIX + "gone", "gone", 0, true));
        dynamic.add(published("conversation", "Whisper", 1, true));
        pinned.add(published(AppShortcuts.PREFIX + "gone", "gone", 0, true));
        pinned.add(published(AppShortcuts.PREFIX + "greyed", "greyed", 0, false));
        pinned.add(published(AppShortcuts.PREFIX + "kept", "kept", 0, false));
        pinned.add(published("conversation", "Whisper", 0, true));
        AppShortcuts.publish(app, names("kept", "kept"), true);
        verify(shortcuts).removeDynamicShortcuts(Collections.singletonList(AppShortcuts.PREFIX + "gone"));
        verify(shortcuts).disableShortcuts(Collections.singletonList(AppShortcuts.PREFIX + "gone"), "ViolaTV の設定で外しました");
        verify(shortcuts).enableShortcuts(Collections.singletonList(AppShortcuts.PREFIX + "kept"));
        assertEquals(1, added().size());
        // Off, or with an empty list, ViolaTV's go and nothing is published.
        dynamic.clear();
        pinned.clear();
        pinned.add(published(AppShortcuts.PREFIX + "kept", "kept", 0, true));
        AppShortcuts.publish(app, new LinkedHashMap<>(), false);
        verify(shortcuts).disableShortcuts(Collections.singletonList(AppShortcuts.PREFIX + "kept"), "Taken off in ViolaTV's settings");
    }

    @Test
    public void twitchsOwnShortcutsKeepTheirRoom() {
        for (int i = 0; i < 4; i++) dynamic.add(published("conversation" + i, "Whisper", i, true));
        AppShortcuts.publish(app, names("a", "a", "b", "b", "c", "c"), false);
        assertEquals(1, added().size());
    }

    @Test
    public void aReorderedListThatDoesNotFitDropsTheOnesOutOfRoomBeforeAdding() {
        // Two of Twitch's own and a limit of five: three of ViolaTV's fit, and "c" already in the menu falls out of room.
        dynamic.add(published("conversation0", "Whisper", 0, true));
        dynamic.add(published("conversation1", "Whisper", 1, true));
        dynamic.add(published(AppShortcuts.PREFIX + "a", "a", 2, true));
        dynamic.add(published(AppShortcuts.PREFIX + "b", "b", 3, true));
        dynamic.add(published(AppShortcuts.PREFIX + "c", "c", 4, true));
        AppShortcuts.publish(app, names("d", "d", "a", "a", "b", "b", "c", "c"), false);
        verify(shortcuts).removeDynamicShortcuts(Collections.singletonList(AppShortcuts.PREFIX + "c"));
        assertEquals(3, added().size());
    }

    @Test
    public void aListedChannelOnTheHomeScreenStaysUsableAndIsNotEnabledAgain() {
        // Twitch's own fill the menu but one: "a" fits, "b" doesn't. Both are on the home screen, usable.
        for (int i = 0; i < 4; i++) dynamic.add(published("conversation" + i, "Whisper", i, true));
        pinned.add(published(AppShortcuts.PREFIX + "a", "a", 0, true));
        pinned.add(published(AppShortcuts.PREFIX + "b", "b", 0, true));
        AppShortcuts.publish(app, names("a", "a", "b", "b"), false);
        assertEquals(1, added().size());
        verify(shortcuts, never()).disableShortcuts(anyList(), anyString());
        verify(shortcuts, never()).enableShortcuts(anyList());
    }

    @Test
    public void twoRunsAtOnceGoOneAfterTheOther() throws InterruptedException {
        // Leaving the settings twice quickly: the second run waits until the first has read and added.
        Switches.list(AppShortcuts.LIST, "a");
        java.util.concurrent.CountDownLatch inside = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.atomic.AtomicInteger reading = new java.util.concurrent.atomic.AtomicInteger();
        java.util.concurrent.atomic.AtomicInteger most = new java.util.concurrent.atomic.AtomicInteger();
        when(shortcuts.getDynamicShortcuts()).thenAnswer(call -> {
            most.accumulateAndGet(reading.incrementAndGet(), Math::max);
            inside.countDown();
            release.await(2, java.util.concurrent.TimeUnit.SECONDS);
            reading.decrementAndGet();
            return dynamic;
        });
        Thread first = new Thread(() -> AppShortcuts.publish(app));
        first.start();
        assertTrue(inside.await(2, java.util.concurrent.TimeUnit.SECONDS));
        Thread second = new Thread(() -> AppShortcuts.publish(app));
        second.start();
        second.join(300);
        release.countDown();
        first.join(2000);
        second.join(2000);
        assertEquals("one run reads the shortcuts at a time", 1, most.get());
        assertFalse(Guard.failed(Features.INTERFACE_APP_SHORTCUTS));
    }

    @Test
    public void withNoRoomOrNoScreenForLinksNothingIsPublished() {
        for (int i = 0; i < 5; i++) dynamic.add(published("conversation" + i, "Whisper", i, true));
        AppShortcuts.publish(app, names("a", "a"), false);
        verify(shortcuts, never()).addDynamicShortcuts(anyList());
        dynamic.clear();
        when(packages.resolveActivity(any(Intent.class), anyInt())).thenReturn(null);
        AppShortcuts.publish(app, names("a", "a"), false);
        verify(shortcuts, never()).addDynamicShortcuts(anyList());
        when(packages.resolveActivity(any(Intent.class), anyInt())).thenReturn(new ResolveInfo());
        assertNull(AppShortcuts.opener(app));
    }

    @Test
    public void theAppsStartAndTheSettingsPublishWhatTheSwitchAndListSay() {
        Switches.list(AppShortcuts.LIST, "a");
        AppShortcuts.start(app);
        assertEquals(1, added().size());
        Switches.set(AppShortcuts.FEATURE, false);
        dynamic.add(published(AppShortcuts.PREFIX + "a", "a", 0, true));
        AppShortcuts.refresh(app);
        verify(shortcuts).removeDynamicShortcuts(Collections.singletonList(AppShortcuts.PREFIX + "a"));
    }

    @Test
    public void aFailureStopsTheFeatureAndAStoppedOneTouchesNothing() {
        Switches.list(AppShortcuts.LIST, "a");
        when(app.getSystemService(ShortcutManager.class)).thenThrow(new IllegalStateException("no shortcuts"));
        AppShortcuts.refresh(app);
        assertTrue(Guard.failed(Features.INTERFACE_APP_SHORTCUTS));
        AppShortcuts.refresh(app);
        verify(app, org.mockito.Mockito.times(1)).getSystemService(eq(ShortcutManager.class));
    }

    @Test
    public void aFailureBeforeTheWorkerStopsTheFeatureToo() {
        Context broken = mock(Context.class);
        when(broken.getApplicationContext()).thenThrow(new IllegalStateException("gone"));
        AppShortcuts.refresh(broken);
        assertTrue(Guard.failed(Features.INTERFACE_APP_SHORTCUTS));
    }
}
