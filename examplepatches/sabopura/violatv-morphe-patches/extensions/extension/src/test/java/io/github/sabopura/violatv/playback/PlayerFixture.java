package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.Fields;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Switches;

/**
 * The player's features in JVM tests: every player feature in (as the ledger would say) and on, the shared
 * hooks' bridges stubbed through [events], a main thread that runs nothing until a test runs [posted], view ids
 * by name, and notes caught in [notes].
 */
final class PlayerFixture implements AutoCloseable {
    static final int CONTAINER = 10;
    static final int ANCHOR = 20;
    static final int ANCHOR_TEXT = 21;
    static final int OUTSIDE = 22;
    static final int MUTE = 23;
    static final int STATS = 30;

    final MockedStatic<PlayerEvents> events = mockStatic(PlayerEvents.class, CALLS_REAL_METHODS);
    /** Reload's read of the presenter's kind, which tells a live presenter from a video's. */
    final MockedStatic<Reload> reloads = mockStatic(Reload.class, CALLS_REAL_METHODS);
    final MockedStatic<Toast> toasts = mockStatic(Toast.class);
    final List<Runnable> posted = new ArrayList<>();
    final List<String> notes = new ArrayList<>();
    final Handler main = mock(Handler.class);
    final Context context = mock(Context.class);
    private final Locale locale = Locale.getDefault();

    PlayerFixture() {
        Locale.setDefault(Locale.ENGLISH);
        Switches.reset();
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Features.KEYS[feature].startsWith("playback.") || Features.KEYS[feature].startsWith("core.")) Switches.set(feature, true);
        }
        appliedWithout();
        ((Map<?, ?>) read(Ids.class, "KNOWN")).clear();
        Resources resources = mock(Resources.class);
        when(context.getResources()).thenReturn(resources);
        when(context.getApplicationContext()).thenReturn(context);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(resources.getIdentifier(anyString(), eq("id"), anyString())).thenAnswer(call -> {
            switch ((String) call.getArgument(0)) {
                case "video_presenter_container":
                    return CONTAINER;
                case "background_audio_wrapper":
                    return ANCHOR;
                case "background_audio_text":
                    return ANCHOR_TEXT;
                case "touch_outside":
                    return OUTSIDE;
                case "mute_button":
                    return MUTE;
                case "stream_stats_text":
                    return STATS;
                default:
                    return 0;
            }
        });
        when(main.postDelayed(any(Runnable.class), anyLong())).thenAnswer(call -> posted.add(call.getArgument(0)));
        write(OnScreen.class, "main", main);
        Fields.noPlayer();
        Fill.left();
        Fill.sdk = android.os.Build.VERSION.SDK_INT;
        Reload.reset();
        write(Landscape.class, "turned", new java.lang.ref.WeakReference<>(null));
        write(Speed.class, "sped", new java.lang.ref.WeakReference<>(null));
        Fields.keepLatencyIdle();
        write(Sleep.class, "deadline", 0L);
        Sleep.clock = System::currentTimeMillis; // the tests' times are the wall clock's
        write(Sleep.class, "video", new java.lang.ref.WeakReference<>(null));
        write(Sleep.class, "videoMedia", new java.lang.ref.WeakReference<>(null));
        write(Sleep.class, "faded", new java.lang.ref.WeakReference<>(null));
        write(Sleep.class, "yielded", new java.lang.ref.WeakReference<>(null));
        write(TouchLock.class, "layer", new java.lang.ref.WeakReference<>(null));
        write(PlayerMenu.class, "list", new java.lang.ref.WeakReference<>(null));
        toasts.when(() -> Toast.makeText(any(Context.class), any(CharSequence.class), any(Integer.class))).thenAnswer(call -> {
            notes.add(String.valueOf((Object) call.getArgument(1)));
            return mock(Toast.class);
        });
    }

    /** A view in this app's context that runs what it posts at once and is in the window. */
    View view() {
        View view = mock(View.class);
        when(view.getContext()).thenReturn(context);
        when(view.isAttachedToWindow()).thenReturn(true);
        when(view.post(any(Runnable.class))).thenAnswer(call -> {
            ((Runnable) call.getArgument(0)).run();
            return true;
        });
        return view;
    }

    /** A player view inside the stream screen's video container. */
    View theatreView() {
        View view = view();
        FrameLayout container = mock(FrameLayout.class);
        when(container.getId()).thenReturn(CONTAINER);
        when(view.getParent()).thenReturn(container);
        return view;
    }

    /** [player] is on screen in [view], with [media] as its IVS player and [length] as the media's length. */
    Object onScreen(Object player, View view, Object media, long length) {
        Fields.playerOnScreen(player, view);
        Object wrapper = new Object();
        events.when(() -> PlayerEvents.wrapperOf(player)).thenReturn(wrapper);
        events.when(() -> PlayerEvents.mediaOf(wrapper)).thenReturn(media);
        events.when(() -> PlayerEvents.durationOf(media)).thenReturn(length);
        kind(player, length <= 0 || length >= OnScreen.LIVE_LENGTH);
        return wrapper;
    }

    /** [player] as Twitch's live presenter or as a video's (Reload.live; its own reading is tested in PlayerHooksTest). */
    void kind(Object player, boolean live) {
        reloads.when(() -> Reload.live(player)).thenReturn(live);
    }

    /** The app as patched with every feature but [left] out. */
    void appliedWithout(String... left) {
        java.util.Set<String> out = new java.util.HashSet<>(java.util.Arrays.asList(left));
        StringBuilder applied = new StringBuilder();
        for (String key : Features.KEYS) {
            if (!out.contains(key)) applied.append(applied.length() == 0 ? "" : ",").append('"').append(key).append("\":[]");
        }
        write(PlayerEvents.class, "patched", Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{" + applied + "},\"skipped\":{}}"));
    }

    /** Runs what was posted to the main thread so far (once each). */
    void runPosted() {
        List<Runnable> now = new ArrayList<>(posted);
        posted.clear();
        for (Runnable runnable : now) runnable.run();
    }

    static Object read(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(null);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    static void write(Class<?> owner, String name, Object value) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, value);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    @Override
    public void close() {
        if (!events.isClosed()) events.close();
        if (!reloads.isClosed()) reloads.close();
        toasts.close();
        Locale.setDefault(locale);
        write(PlayerEvents.class, "patched", null);
        write(OnScreen.class, "main", null);
        Fields.noPlayer();
        Fill.left();
        Fill.sdk = android.os.Build.VERSION.SDK_INT;
        Switches.reset();
        Sleep.clock = android.os.SystemClock::elapsedRealtime;
        ((Map<?, ?>) read(Ids.class, "KNOWN")).clear();
    }
}
