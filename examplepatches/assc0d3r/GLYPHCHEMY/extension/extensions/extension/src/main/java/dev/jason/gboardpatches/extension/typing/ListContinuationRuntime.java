package dev.jason.gboardpatches.extension.typing;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** App-aware Continue Lists after Enter (wmkeyboard 70e94a7d2). */
public final class ListContinuationRuntime {
    public static final String PREF_CONTINUE_LISTS_SKIP_APPS = "pref_continue_lists_skip_apps";
    public static final String DEFAULT_SKIP_APP = "com.google.android.keep";
    private static final Pattern LIST_LINE = Pattern.compile("^([ \\t]*)([-*+\u2022]|(\\d+)[.)])[ \\t]+(.*)$");

    private ListContinuationRuntime() {}

    public static Set<String> defaultSkipApps() {
        Set<String> set = new HashSet<>();
        set.add(DEFAULT_SKIP_APP);
        return set;
    }

    public static Set<String> readSkipApps(Context context) {
        try {
            Set<String> result = GboardPatchesSettings.readRuntimeSetting(context, preferences -> {
                Set<String> stored = preferences.getStringSet(PREF_CONTINUE_LISTS_SKIP_APPS, null);
                return stored == null ? defaultSkipApps() : new HashSet<>(stored);
            }, defaultSkipApps());
            return result == null ? defaultSkipApps() : result;
        } catch (Throwable ignored) {
            return defaultSkipApps();
        }
    }

    /** Returns the text to emit after Enter, or an empty string. */
    public static String insertionAfterEnter(String packageName, Set<String> skipApps,
            String lineBeforeEnter, String newLineBeforeCaret) {
        if (packageName != null && skipApps != null && skipApps.contains(packageName)) {
            return "";
        }
        Marker marker = parseMarker(lineBeforeEnter);
        if (marker == null) {
            return "";
        }
        String current = newLineBeforeCaret == null ? "" : newLineBeforeCaret;
        if (startsWithListMarker(current)) {
            return "";
        }
        if (isPureIndent(current)) {
            return marker.nextMarker + " ";
        }
        if (current.isEmpty()) {
            return marker.indent + marker.nextMarker + " ";
        }
        return "";
    }

    public static String continuationFor(String packageName, String lineBeforeEnter,
            String newLineBeforeCaret) {
        return insertionAfterEnter(packageName, defaultSkipApps(), lineBeforeEnter, newLineBeforeCaret);
    }

    public static String nextMarker(String lineBeforeEnter) {
        Marker marker = parseMarker(lineBeforeEnter);
        return marker == null ? "" : marker.indent + marker.nextMarker + " ";
    }

    public static boolean startsWithListMarker(String line) {
        if (line == null) {
            return false;
        }
        String trimmed = line.replaceFirst("^[ \\t]+", "");
        return LIST_LINE.matcher(trimmed).find();
    }

    public static boolean isPureIndent(String line) {
        if (line == null || line.isEmpty()) {
            return false;
        }
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c != ' ' && c != '\t') {
                return false;
            }
        }
        return true;
    }

    private static Marker parseMarker(String line) {
        if (line == null || line.isEmpty()) {
            return null;
        }
        Matcher matcher = LIST_LINE.matcher(line);
        if (!matcher.matches()) {
            return null;
        }
        String indent = matcher.group(1);
        String bullet = matcher.group(2);
        String number = matcher.group(3);
        String nextMarker;
        if (number != null) {
            String delimiter = bullet.substring(number.length());
            long next = 1L;
            try {
                next = Long.parseLong(number) + 1L;
            } catch (NumberFormatException ignored) {
                next = 1L;
            }
            nextMarker = next + delimiter;
        } else {
            nextMarker = bullet;
        }
        return new Marker(indent, nextMarker);
    }

    public static void scheduleAfterEnter(InputMethodService service, InputConnection connection,
            EditorInfo editorInfo) {
        if (service == null || connection == null || editorInfo == null) {
            return;
        }
        String packageName = editorInfo.packageName;
        Set<String> skipApps = readSkipApps(service);
        if (packageName != null && skipApps.contains(packageName)) {
            return;
        }
        String lineBeforeEnter = currentLine(connection);
        if (parseMarker(lineBeforeEnter) == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                if (service.getCurrentInputConnection() != connection) {
                    return;
                }
                String newLine = currentLine(connection);
                if (newLine.equals(lineBeforeEnter)) {
                    newLine = "";
                }
                String insert = insertionAfterEnter(packageName, skipApps, lineBeforeEnter, newLine);
                if (!insert.isEmpty()) {
                    connection.commitText(insert, 1);
                }
            } catch (Throwable ignored) {
            }
        });
    }

    private static String currentLine(InputConnection connection) {
        try {
            CharSequence before = connection.getTextBeforeCursor(512, 0);
            String text = before == null ? "" : before.toString();
            int newline = Math.max(text.lastIndexOf('\n'), text.lastIndexOf('\r'));
            return newline >= 0 ? text.substring(newline + 1) : text;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static final class Marker {
        final String indent;
        final String nextMarker;

        Marker(String indent, String nextMarker) {
            this.indent = indent;
            this.nextMarker = nextMarker;
        }
    }
}
