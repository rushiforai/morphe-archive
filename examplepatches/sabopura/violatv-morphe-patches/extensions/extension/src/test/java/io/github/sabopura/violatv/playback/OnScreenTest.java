package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.MockedStatic;

import java.io.File;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;

/**
 * Verifies OnScreen keeps ticking while attached in background audio (so EvenSound stays alive) while
 * LiveCaptions pauses when the window becomes hidden and cleans up on detach.
 */
public class OnScreenTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private PlayerFixture fixture;
    private Consumer<Runnable> savedMain;
    private Predicate<Context> savedInteractive;
    private ToIntFunction<Context> savedThermal;
    private final Object player = new Object();
    private final Object media = new Object();

    @Before
    public void setUp() {
        fixture = new PlayerFixture();
        LiveCaptions.shutdown();
        savedMain = LiveCaptions.main;
        savedInteractive = LiveCaptions.screenInteractive;
        savedThermal = LiveCaptions.thermalStatus;
        LiveCaptions.main = Runnable::run;
        LiveCaptions.screenInteractive = ctx -> true;
        LiveCaptions.thermalStatus = ctx -> 0;
    }

    @After
    public void tearDown() {
        LiveCaptions.shutdown();
        LiveCaptions.main = savedMain;
        LiveCaptions.screenInteractive = savedInteractive;
        LiveCaptions.thermalStatus = savedThermal;
        fixture.close();
    }

    @Test
    public void ticksContinueWhileAttachedInBackgroundWhileLiveCaptionsPausesAndResumes() throws Exception {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        File model = temp.newFile("q4.gguf");
        AsrClient mockClient = mock(AsrClient.class);
        when(mockClient.isConnected()).thenReturn(true);
        when(mockClient.isSessionOpen()).thenReturn(false, true, false);
        when(mockClient.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenReturn(true);
        LiveCaptions.client = mockClient;

        View view = fixture.theatreView();
        when(view.isShown()).thenReturn(true);
        when(view.getWindowVisibility()).thenReturn(View.VISIBLE);
        fixture.onScreen(player, view, media, 0);

        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class)) {
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(model);

            OnScreen.attached(player, view);
            assertSame(player, OnScreen.presenter());
            assertTrue(LiveCaptions.active);
            assertEquals(1, fixture.posted.size());

            // Window hidden (app moved to background with Background Audio on): OnScreen keeps ticking, LiveCaptions pauses!
            when(view.getWindowVisibility()).thenReturn(View.INVISIBLE);
            when(view.isShown()).thenReturn(false);
            fixture.runPosted();
            assertEquals("OnScreen tick must stay scheduled for background audio features", 1, fixture.posted.size());
            assertFalse("LiveCaptions must pause immediately when window is hidden", LiveCaptions.active);
            verify(mockClient).stopSession();

            // Window visible again: LiveCaptions resumes automatically on next tick
            when(view.getWindowVisibility()).thenReturn(View.VISIBLE);
            when(view.isShown()).thenReturn(true);
            fixture.runPosted();
            assertTrue(LiveCaptions.active);

            // Detaching stops ticking, restores any per-channel Danmaku override via ChannelMemory.left, and calls LiveCaptions.left()
            Object prefsBefore = PlayerFixture.read(io.github.sabopura.violatv.core.Settings.class, "preferences");
            PlayerFixture.write(io.github.sabopura.violatv.core.Settings.class, "preferences",
                    new io.github.sabopura.violatv.core.MemoryPreferences());
            try {
                ChannelMemoryTest.Store chStore = new ChannelMemoryTest.Store();
                when(fixture.context.getSharedPreferences(ChannelMemory.FILE, Context.MODE_PRIVATE)).thenReturn(chStore);
                io.github.sabopura.violatv.core.Settings.set(fixture.context, Features.DANMAKU_CHAT, false);
                chStore.values.put(ChannelMemory.META_GLOBAL_DANMAKU, "1");
                when(view.isAttachedToWindow()).thenReturn(false);
                fixture.runPosted();
                assertTrue(fixture.posted.isEmpty());
                assertFalse(LiveCaptions.active);
                assertTrue("leaving stream screen restores global Danmaku ON",
                        io.github.sabopura.violatv.core.Settings.switched(Features.DANMAKU_CHAT));
                // Also cover OnScreen.tick() when view reference itself is null
                io.github.sabopura.violatv.Fields.noPlayer();
                OnScreen.tick();
            } finally {
                PlayerFixture.write(io.github.sabopura.violatv.core.Settings.class, "preferences", prefsBefore);
            }
        }
    }
}
