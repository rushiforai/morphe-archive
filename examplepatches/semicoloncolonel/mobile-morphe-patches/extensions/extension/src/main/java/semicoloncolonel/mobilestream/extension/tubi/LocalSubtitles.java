package semicoloncolonel.mobilestream.extension.tubi;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Loads a subtitle file from the phone into Tubi's player.
 *
 * Tubi already loads its own subtitles as separate SRT files: the player
 * builds its media item from VideoApi.getSubtitles(), and the captions menu
 * lists the same entries. This class adds one more entry for a copy of the
 * user's file, so Tubi's own player, captions menu, and subtitle view handle
 * it like any other language. Tubi's player reads only over HTTP (OkHttp), so
 * the copy is served by {@link LocalSubtitleServer} on 127.0.0.1.
 *
 * The file stays attached to its title, across restarts, until another file
 * is loaded.
 *
 * The captions menu gets a "Load subtitle file" row. Choosing it opens the
 * system file picker. The chosen file is converted to SRT when it is WebVTT,
 * bound to the title that is playing, and the player reloads the title at
 * the same position with the new track selected.
 */
@SuppressWarnings("unused")
public final class LocalSubtitles {
    private static final String TAG = "MSP-TUBI-SUBTITLES";
    private static final String SUBTITLE = "com.tubitv.core.api.models.Subtitle";
    static final String LOAD_LABEL = "Load subtitle file…";
    static final String LOCAL_LABEL = "Local file";
    private static final String FILE_NAME = "msp-local-subtitle.srt";

    private static final String PREFS = "msp_local_subtitles";
    private static final String PREF_TITLE = "title";

    private static volatile String boundId;
    private static volatile boolean restored;
    private static Object loadEntry;
    private static Object localEntry;
    private static WeakReference<Object> menuVideo = new WeakReference<>(null);
    private static WeakReference<Object> settings = new WeakReference<>(null);
    private static WeakReference<Object> player = new WeakReference<>(null);

    private LocalSubtitles() {
    }

    private static final ThreadLocal<Object> currentVideo = new ThreadLocal<>();

    /** Start of VideoApi.getSubtitles(), which reuses its own register for the result. */
    public static void enterSubtitles(Object video) {
        currentVideo.set(video);
    }

    /** VideoApi.getSubtitles(): adds the loaded file to the title it was loaded for. */
    public static List<Object> subtitles(List<Object> list) {
        Object video = currentVideo.get();
        currentVideo.remove();
        try {
            restore();
            if (boundId == null || video == null || !id(video).equals(boundId)) return list;
            if (list != null && localEntry != null && list.contains(localEntry)) return list;
            if (calledFromCastOrPrecache()) return list;
            Object entry = localEntry();
            if (entry == null) return list;
            List<Object> copy = list == null ? new ArrayList<>() : new ArrayList<>(list);
            copy.add(entry);
            return copy;
        } catch (Throwable t) {
            Log.w(TAG, "could not add the local subtitle", t);
            return list;
        }
    }

    /** Called with the title whose subtitles the captions menu is about to list. */
    public static void rememberMenuVideo(Object video) {
        if (video != null) menuVideo = new WeakReference<>(video);
    }

    /** The captions menu's list, before it is shown: adds the "Load subtitle file" row. */
    public static void addMenuEntry(ArrayList<Object> list) {
        try {
            if (list == null || menuVideo.get() == null) return;
            if (loadEntry == null) loadEntry = newSubtitle(LOAD_LABEL, "");
            if (!list.contains(loadEntry)) list.add(loadEntry);
        } catch (Throwable t) {
            Log.w(TAG, "could not add the menu row", t);
        }
    }

    /**
     * A captions menu row was chosen. Returns true when it was the
     * "Load subtitle file" row, which opens the file picker instead.
     */
    public static boolean onSelected(Object viewModel, Object subtitle) {
        if (viewModel != null) settings = new WeakReference<>(viewModel);
        if (subtitle == null || subtitle != loadEntry) return false;
        try {
            Context context = appContext();
            Intent intent = new Intent(context, LocalSubtitlePickerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "could not open the file picker", t);
        }
        return true;
    }

    /** Tubi's PlayerView.setPlayer(): remembers the player to reload. */
    public static void onPlayer(Object exoPlayer) {
        if (exoPlayer != null) player = new WeakReference<>(exoPlayer);
    }

    /** Replaced by the patch with a call to Tubi's media item factory. */
    public static Object buildMediaItem(Object video) {
        return null;
    }

    /** The file picker returned a file. */
    static void onPicked(Context activity, Uri uri) {
        Object video = menuVideo.get();
        if (video == null) return;
        Context context = activity.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        // A cloud document provider can take a long time to deliver the file.
        Thread worker = new Thread(() -> {
            try {
                String text = convert(read(context, uri));
                try (FileOutputStream out = new FileOutputStream(file(context))) {
                    out.write(text.getBytes(StandardCharsets.UTF_8));
                }
                String id = id(video);
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString(PREF_TITLE, id).apply();
                main.post(() -> {
                    boundId = id;
                    restored = true;
                    localEntry = null;
                    reload(video);
                });
            } catch (Throwable t) {
                Log.w(TAG, "could not read the subtitle file", t);
                main.post(() -> Toast.makeText(context, "Could not read that subtitle file",
                    Toast.LENGTH_LONG).show());
            }
        }, "msp-subtitle-load");
        worker.start();
    }

    private static void reload(Object video) {
        Object exoPlayer = player.get();
        try {
            Object item = buildMediaItem(video);
            if (exoPlayer == null || item == null) throw new IllegalStateException("no player");
            Class<?> playerClass = Class.forName("androidx.media3.common.Player");
            Class<?> itemClass = Class.forName("androidx.media3.common.MediaItem");
            long position = (Long) playerClass.getMethod("getCurrentPosition").invoke(exoPlayer);
            playerClass.getMethod("setMediaItem", itemClass, long.class).invoke(exoPlayer, item, position);
            playerClass.getMethod("prepare").invoke(exoPlayer);
            new Handler(Looper.getMainLooper()).postDelayed(LocalSubtitles::select, 1500);
        } catch (Throwable t) {
            Log.w(TAG, "could not reload the title", t);
            try {
                Toast.makeText(appContext(), "Subtitle file loaded. Start the title again to use it.",
                    Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
            }
        }
    }

    /** Turns the new track on through the captions menu's own handler. */
    private static void select() {
        Object viewModel = settings.get();
        if (viewModel == null) return;
        try {
            Class<?> subtitleClass = Class.forName(SUBTITLE);
            for (Method method : viewModel.getClass().getDeclaredMethods()) {
                Class<?>[] types = method.getParameterTypes();
                if (method.getReturnType() == void.class && types.length == 1 && types[0] == subtitleClass) {
                    method.setAccessible(true);
                    method.invoke(viewModel, localEntry());
                    return;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not turn the subtitle on", t);
        }
    }

    /** The file attached to a title, as Tubi's player sees it, or null without one. */
    private static Object localEntry() throws Exception {
        String url = LocalSubtitleServer.url(file(appContext()));
        if (url == null) return null;
        if (localEntry == null || !url.equals(urlOf(localEntry))) localEntry = newSubtitle(LOCAL_LABEL, url);
        return localEntry;
    }

    private static String urlOf(Object subtitle) {
        try {
            return String.valueOf(subtitle.getClass().getMethod("getUrl").invoke(subtitle));
        } catch (Throwable t) {
            return "";
        }
    }

    private static File file(Context context) {
        return new File(context.getFilesDir(), FILE_NAME);
    }

    /** Reads which title the saved file belongs to, once per process. */
    private static void restore() {
        if (restored) return;
        restored = true;
        try {
            Context context = appContext();
            if (file(context).isFile()) {
                boundId = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(PREF_TITLE, null);
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not restore the subtitle file", t);
        }
    }

    private static Object newSubtitle(String language, String url) throws Exception {
        return Class.forName(SUBTITLE)
            .getConstructor(String.class, String.class, boolean.class)
            .newInstance(language, url, false);
    }

    private static String id(Object video) {
        try {
            Object value = video.getClass().getMethod("getId").invoke(video);
            return String.valueOf(value);
        } catch (Throwable t) {
            return "";
        }
    }

    private static boolean calledFromCastOrPrecache() {
        for (StackTraceElement frame : new Throwable().getStackTrace()) {
            String name = frame.getClassName();
            if (name.startsWith("com.tubitv.features.cast.") || name.startsWith("com.tubitv.core.precache.")) {
                return true;
            }
        }
        return false;
    }

    private static Context appContext() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
    }

    private static String read(Context context, Uri uri) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IllegalStateException("no stream");
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) {
                bytes.write(buffer, 0, n);
                if (bytes.size() > 8 * 1024 * 1024) throw new IllegalStateException("file too large");
            }
        }
        byte[] data = bytes.toByteArray();
        try {
            return StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(data)).toString();
        } catch (CharacterCodingException e) {
            // Older SRT files are often saved in a Windows code page.
            return new String(data, Charset.forName("windows-1252"));
        }
    }

    private static final Pattern VTT_TIME = Pattern.compile(
        "^\\s*((?:\\d+:)?\\d{1,2}:\\d{2}[.,]\\d{1,3})\\s*-->\\s*((?:\\d+:)?\\d{1,2}:\\d{2}[.,]\\d{1,3}).*$");

    /**
     * Tubi gives every subtitle file the SRT type, so WebVTT is converted:
     * the header and NOTE, STYLE, and REGION blocks go, times become
     * HH:MM:SS,mmm, cue settings go, and the cues are numbered.
     */
    static String convert(String text) {
        if (text.startsWith("﻿")) text = text.substring(1);
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
        if (!normalized.trim().startsWith("WEBVTT")) return normalized;

        StringBuilder out = new StringBuilder();
        int number = 0;
        for (String block : normalized.split("\n\\s*\n")) {
            String[] lines = block.split("\n");
            int timing = -1;
            for (int i = 0; i < lines.length; i++) {
                if (lines[i].contains("-->")) {
                    timing = i;
                    break;
                }
            }
            if (timing < 0) continue;
            Matcher m = VTT_TIME.matcher(lines[timing]);
            if (!m.matches()) continue;
            out.append(++number).append('\n')
                .append(srtTime(m.group(1))).append(" --> ").append(srtTime(m.group(2))).append('\n');
            for (int i = timing + 1; i < lines.length; i++) out.append(lines[i]).append('\n');
            out.append('\n');
        }
        return out.toString();
    }

    private static String srtTime(String vtt) {
        String[] parts = vtt.replace(',', '.').split("[:.]");
        int n = parts.length;
        int hours = n == 4 ? Integer.parseInt(parts[0]) : 0;
        int minutes = Integer.parseInt(parts[n - 3]);
        int seconds = Integer.parseInt(parts[n - 2]);
        String fraction = (parts[n - 1] + "00").substring(0, 3);
        return String.format(java.util.Locale.US, "%02d:%02d:%02d,%s", hours, minutes, seconds, fraction);
    }
}
