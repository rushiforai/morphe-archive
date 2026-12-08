package app.fdroidbackends.extension;

import android.os.Handler;
import android.os.Looper;
import app.fdroidbackends.extension.installer.DetectedInstallerApp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class JavaUtil {
    public static final ExecutorService IO_EXECUTOR = Executors.newCachedThreadPool();
    public static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private JavaUtil() {}

    public static String lower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isAllDigits(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) return false;
        }
        return true;
    }

    public static boolean equalsIgnoreCase(String a, String b) {
        return a == null ? b == null : a.equalsIgnoreCase(b);
    }

    public static boolean contains(String haystack, String needle) {
        return haystack != null && needle != null && haystack.contains(needle);
    }

    public static boolean containsIgnoreCase(String haystack, String needle) {
        if (haystack == null || needle == null) return false;
        return haystack.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
    }

    public static String replace(String s, String target, String replacement) {
        return s == null ? "" : s.replace(target, replacement);
    }

    public static String substringAfterLast(String s, char delimiter) {
        if (s == null) return "";
        int idx = s.lastIndexOf(delimiter);
        return idx < 0 ? s : s.substring(idx + 1);
    }

    public static String stripPrefix(String s, String prefix) {
        if (s == null) return "";
        if (prefix != null && s.startsWith(prefix)) {
            return s.substring(prefix.length());
        }
        return s;
    }

    public static String normalizeUrlLower(String s) {
        if (s == null) return "";
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '/') {
            end--;
        }
        return s.substring(0, end).toLowerCase(Locale.ROOT);
    }

    public static List<DetectedInstallerApp> sortInstallerApps(List<DetectedInstallerApp> input) {
        List<DetectedInstallerApp> copy = new ArrayList<>(input);
        Collections.sort(copy, new Comparator<DetectedInstallerApp>() {
            @Override
            public int compare(DetectedInstallerApp a, DetectedInstallerApp b) {
                if (a.isSystemApp() != b.isSystemApp()) {
                    return a.isSystemApp() ? -1 : 1;
                }
                return lower(a.getLabel()).compareTo(lower(b.getLabel()));
            }
        });
        return copy;
    }

    public static Object getCoroutineSuspended() {
        return kotlin.coroutines.intrinsics.CoroutineSingletons.COROUTINE_SUSPENDED;
    }
}
