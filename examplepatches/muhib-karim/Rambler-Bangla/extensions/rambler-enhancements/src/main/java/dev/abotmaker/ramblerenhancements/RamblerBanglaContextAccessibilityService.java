/*
 * Opt-in read-only RAM-only AccessibilityService for visible chat context (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.view.accessibility.*;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

/** Reads non-editable, non-password visible text snippets strictly into RAM when explicitly opted in. */
public final class RamblerBanglaContextAccessibilityService extends AccessibilityService {
    static final int MAX_PACKAGES = 8, MAX_SNIPPETS = 4, MAX_DEPTH = 12, MAX_VISITED_NODES = 120;
    static final long TTL_MS = 5L * 60_000L;
    private static final long MAX_FUTURE_SKEW_MS = 60_000L;
    private static final String SECURE_ENABLED_A11Y = "enabled_accessibility_services";
    private static final String[] INCOGNITO_INDICATORS = {
            "you've gone incognito", "private browsing", "secret mode", "inprivate", "incognito"
    };
    private static final Pattern TIMESTAMP_PATTERN = Pattern.compile(
            "^[0-9\\u09E6-\\u09EF]{1,2}[:.][0-9\\u09E6-\\u09EF]{2}(?:[:.][0-9\\u09E6-\\u09EF]{2})?(?:\\s*(?:am|pm|a\\.m\\.|p\\.m\\.))?$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern DIGIT_OR_PUNCT_ONLY_PATTERN = Pattern.compile(
            "^[0-9\\u09E6-\\u09EF\\p{P}\\p{S}\\s]+$");
    private static final Set<String> UI_CHROME_STRINGS = Set.of(
            "online", "typing", "typing...", "typing\u2026", "active now", "delivered", "seen", "sent",
            "today", "yesterday", "message", "type a message", "search", "back", "call",
            "video call", "voice message"
    );

    private static final class CachedScreenContext {
        final List<String> snippets;
        final long timestampMs;
        CachedScreenContext(List<String> snippets, long timestampMs) {
            this.snippets = snippets;
            this.timestampMs = timestampMs;
        }
    }

    private static final Object CACHE_LOCK = new Object();
    private static final LinkedHashMap<String, CachedScreenContext> CACHE = new LinkedHashMap<>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, CachedScreenContext> eldest) {
            return size() > MAX_PACKAGES;
        }
    };

    private BroadcastReceiver screenOffReceiver;

    @Override public void onCreate() {
        super.onCreate();
        registerScreenOffReceiver();
    }

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        registerScreenOffReceiver();
        if (!RamblerBanglaAiSettings.readScreenContextEnabled(this)) clearAll();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        if (RamblerTextPipeline.isActiveEditorSensitiveOrIncognito() || !RamblerBanglaAiSettings.readScreenContextEnabled(this)) {
            clearAll();
            return;
        }
        int type = event.getEventType();
        if (type != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence eventPkgCs = event.getPackageName();
        String eventPkg = eventPkgCs == null ? "" : eventPkgCs.toString();
        String normPkg = RamblerBanglaNotificationListenerService.normalizePackage(eventPkg);
        if (normPkg.isEmpty() || RamblerBanglaNotificationListenerService.isOwnPackage(this, normPkg)
                || RamblerBanglaNotificationListenerService.isSensitivePackage(normPkg)) return;
        AccessibilityNodeInfo root = null;
        try {
            root = getRootInActiveWindow();
            if (root == null) return;
            CharSequence rootPkgCs = root.getPackageName();
            String rootPkg = rootPkgCs == null ? normPkg : RamblerBanglaNotificationListenerService.normalizePackage(rootPkgCs.toString());
            if (rootPkg.isEmpty() || RamblerBanglaNotificationListenerService.isOwnPackage(this, rootPkg)
                    || RamblerBanglaNotificationListenerService.isSensitivePackage(rootPkg)) return;
            ArrayList<String> collected = new ArrayList<>();
            int[] visited = {0};
            boolean[] incognitoFound = {false};
            collectVisibleTexts(root, 0, visited, collected, incognitoFound);
            if (incognitoFound[0]) {
                clearAll();
                return;
            }
            if (!collected.isEmpty()) recordVisibleSnippets(this, rootPkg, collected, System.currentTimeMillis());
        } catch (Throwable ignored) {
        } finally {
            recycleQuietly(root);
        }
    }

    @Override public void onInterrupt() {
        clearAll();
    }

    @Override public boolean onUnbind(Intent intent) {
        clearAll();
        return super.onUnbind(intent);
    }

    @Override public void onDestroy() {
        unregisterScreenOffReceiver();
        clearAll();
        super.onDestroy();
    }

    /** Returns up to {@value #MAX_SNIPPETS} recent safe visible snippets for {@code targetPkg}, or {@code ""}. */
    public static String getVisibleAppContext(Context ctx, String targetPkg) {
        return getVisibleAppContext(ctx, targetPkg, System.currentTimeMillis());
    }

    static String getVisibleAppContext(Context ctx, String targetPkg, long nowMs) {
        if (ctx == null || RamblerTextPipeline.isActiveEditorSensitiveOrIncognito()) return "";
        if (!RamblerBanglaAiSettings.readScreenContextEnabled(ctx)) {
            clearAll();
            return "";
        }
        String normPkg = RamblerBanglaNotificationListenerService.normalizePackage(targetPkg);
        if (normPkg.isEmpty() || RamblerBanglaNotificationListenerService.isOwnPackage(ctx, normPkg)
                || RamblerBanglaNotificationListenerService.isSensitivePackage(normPkg)) return "";
        List<String> snippets;
        synchronized (CACHE_LOCK) {
            CachedScreenContext entry = CACHE.get(normPkg);
            if (entry == null) return "";
            long age = nowMs - entry.timestampMs;
            if (age > TTL_MS || age < -MAX_FUTURE_SKEW_MS) {
                CACHE.remove(normPkg);
                return "";
            }
            snippets = entry.snippets;
        }
        return joinBoundedRecent(snippets, RamblerBanglaSmartReplyEngine.MAX_CLIPBOARD_CHARS);
    }

    /** Checks whether Android's Accessibility permission is enabled for this service. */
    public static boolean isSystemPermissionGranted(Context ctx) {
        if (ctx == null) return false;
        try {
            ContentResolver cr = ctx.getContentResolver();
            if (cr == null) return false;
            String flat = Settings.Secure.getString(cr, SECURE_ENABLED_A11Y);
            return RamblerBanglaNotificationListenerService.isComponentListed(
                    flat, ctx.getPackageName(), RamblerBanglaContextAccessibilityService.class.getName());
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Clears all cached visible screen context from RAM immediately. */
    public static void clearAll() {
        synchronized (CACHE_LOCK) { CACHE.clear(); }
    }

    /** Shared filter & RAM-cache update entrypoint used by {@link #onAccessibilityEvent} and unit tests. */
    static boolean recordVisibleSnippets(Context ctx, String pkg, List<String> rawSnippets, long nowMs) {
        if (ctx == null || rawSnippets == null || rawSnippets.isEmpty() || RamblerTextPipeline.isActiveEditorSensitiveOrIncognito()) return false;
        if (!RamblerBanglaAiSettings.readScreenContextEnabled(ctx)) {
            clearAll();
            return false;
        }
        String normPkg = RamblerBanglaNotificationListenerService.normalizePackage(pkg);
        if (normPkg.isEmpty() || RamblerBanglaNotificationListenerService.isOwnPackage(ctx, normPkg)
                || RamblerBanglaNotificationListenerService.isSensitivePackage(normPkg)) return false;
        LinkedHashSet<String> dedup = new LinkedHashSet<>();
        for (String raw : rawSnippets) {
            if (raw == null) continue;
            if (isIncognitoIndicator(raw)) {
                clearAll();
                return false;
            }
            String clean = Normalizer.normalize(raw.trim(), Normalizer.Form.NFC);
            if (clean.isEmpty() || isNoisyUiChrome(clean) || !RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate(clean)) continue;
            dedup.remove(clean);
            dedup.add(clean);
        }
        if (dedup.isEmpty()) return false;
        ArrayList<String> list = new ArrayList<>(dedup);
        int from = Math.max(0, list.size() - MAX_SNIPPETS);
        List<String> capped = Collections.unmodifiableList(new ArrayList<>(list.subList(from, list.size())));
        synchronized (CACHE_LOCK) {
            CACHE.put(normPkg, new CachedScreenContext(capped, nowMs));
            while (CACHE.size() > MAX_PACKAGES) {
                Iterator<String> it = CACHE.keySet().iterator();
                if (!it.hasNext()) break;
                it.next();
                it.remove();
            }
        }
        return true;
    }

    /** Returns {@code true} if {@code text} contains a browser incognito / private-browsing indicator. */
    static boolean isIncognitoIndicator(CharSequence text) {
        if (text == null || text.length() == 0) return false;
        String low = text.toString().toLowerCase(Locale.ROOT).replace('\u2019', '\'');
        for (String ind : INCOGNITO_INDICATORS) if (low.contains(ind)) return true;
        return false;
    }

    /** Returns {@code true} for timestamps, chat status chrome, single-char, digit-only, or punctuation-only text. */
    static boolean isNoisyUiChrome(String text) {
        if (text == null) return true;
        String trimmed = text.trim();
        if (trimmed.isEmpty() || trimmed.codePointCount(0, trimmed.length()) <= 1) return true;
        if (TIMESTAMP_PATTERN.matcher(trimmed).matches() || DIGIT_OR_PUNCT_ONLY_PATTERN.matcher(trimmed).matches()) return true;
        String low = trimmed.toLowerCase(Locale.ROOT);
        return UI_CHROME_STRINGS.contains(low) || low.startsWith("last seen");
    }

    private static boolean isNonContentWidget(CharSequence className) {
        if (className == null || className.length() == 0) return false;
        String cls = className.toString();
        int dot = cls.lastIndexOf('.');
        String simple = dot >= 0 ? cls.substring(dot + 1) : cls;
        return simple.equals("Button") || simple.equals("ImageButton") || simple.equals("Switch")
                || simple.equals("CheckBox") || simple.equals("Tab") || simple.equals("TabView")
                || simple.equals("TabWidget") || simple.endsWith("Button") || simple.endsWith("Switch")
                || simple.endsWith("CheckBox");
    }

    private static void collectVisibleTexts(AccessibilityNodeInfo node, int depth, int[] visited, List<String> out, boolean[] incognitoFound) {
        if (node == null || incognitoFound[0] || depth > MAX_DEPTH || visited[0] >= MAX_VISITED_NODES) return;
        visited[0]++;
        if (!node.isVisibleToUser() || node.isPassword()) return;
        CharSequence text = node.getText();
        CharSequence desc = node.getContentDescription();
        if (isIncognitoIndicator(text) || isIncognitoIndicator(desc)) {
            incognitoFound[0] = true;
            return;
        }
        if (node.isEditable() || isNonContentWidget(node.getClassName())) return;
        if (text != null) {
            String trimmed = text.toString().trim();
            if (!trimmed.isEmpty() && !isNoisyUiChrome(trimmed)) out.add(trimmed);
        }
        int childCount = node.getChildCount();
        for (int i = 0; i < childCount && visited[0] < MAX_VISITED_NODES && !incognitoFound[0]; i++) {
            AccessibilityNodeInfo child = null;
            try {
                child = node.getChild(i);
                if (child != null) collectVisibleTexts(child, depth + 1, visited, out, incognitoFound);
            } finally {
                recycleQuietly(child);
            }
        }
    }

    private static String joinBoundedRecent(List<String> snippets, int maxChars) {
        if (snippets == null || snippets.isEmpty() || maxChars <= 0) return "";
        ArrayDeque<String> chosen = new ArrayDeque<>();
        int totalLen = 0;
        for (int i = snippets.size() - 1; i >= 0; i--) {
            String s = snippets.get(i);
            if (s == null || s.isEmpty()) continue;
            int needed = chosen.isEmpty() ? s.length() : (s.length() + 1);
            if (totalLen + needed > maxChars) break;
            chosen.addFirst(s);
            totalLen += needed;
        }
        if (chosen.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(totalLen);
        for (String s : chosen) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(s);
        }
        return sb.toString();
    }

    @SuppressWarnings("deprecation")
    private static void recycleQuietly(AccessibilityNodeInfo node) {
        if (node != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try { node.recycle(); } catch (Throwable ignored) {}
        }
    }

    private void registerScreenOffReceiver() {
        if (screenOffReceiver != null) return;
        BroadcastReceiver r = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (intent != null && Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) clearAll();
            }
        };
        try {
            IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) registerReceiver(r, f, Context.RECEIVER_NOT_EXPORTED);
            else registerReceiver(r, f);
            screenOffReceiver = r;
        } catch (Throwable ignored) {}
    }

    private void unregisterScreenOffReceiver() {
        BroadcastReceiver r = screenOffReceiver;
        screenOffReceiver = null;
        if (r != null) try { unregisterReceiver(r); } catch (Throwable ignored) {}
    }
}
