package dev.electroundead.gboardvoice.tts;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;

import dev.electroundead.gboardvoice.VoiceSettings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Optional on-demand AccessibilityService that allows Gboard ASR to expand a short text
 * selection (e.g. just the first two words of a line on a website or in Telegram) to the end
 * of the line/paragraph or visible screen when the user taps "Озвучить (Gboard)".
 *
 * <p>Privacy &amp; battery guarantees:
 * <ul>
 *   <li>{@link #onAccessibilityEvent} is a strict no-op — nothing is monitored or logged in the
 *       background.</li>
 *   <li>Screen text is inspected strictly on demand when the user triggers TTS.</li>
 *   <li>Password fields ({@link AccessibilityNodeInfo#isPassword()}) are always skipped.</li>
 * </ul>
 */
public final class TtsScreenReaderService extends AccessibilityService {
    private static final String TAG = "GboardScreenTts";
    static final int MAX_NODES = 8000;
    static final int MAX_DEPTH = 64;
    private static final int MIN_ANCHOR_CHARS = 2;

    private static volatile WeakReference<TtsScreenReaderService> activeRef = new WeakReference<>(null);

    static final class TextSegment {
        final String text;
        final int left;
        final int top;
        final int right;
        final int bottom;
        final boolean editable;
        final boolean heading;
        final int blockGroupId;
        final boolean onScreen;

        TextSegment(String text, int left, int top, int right, int bottom, boolean editable, boolean heading) {
            this(text, left, top, right, bottom, editable, heading, 0, right > left && bottom > top);
        }

        TextSegment(String text, int left, int top, int right, int bottom,
                boolean editable, boolean heading, int blockGroupId, boolean onScreen) {
            this.text = text;
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
            this.editable = editable;
            this.heading = heading;
            this.blockGroupId = blockGroupId;
            this.onScreen = onScreen;
        }
    }

    static final class ScreenBlock {
        final String text;
        final boolean editable;
        final boolean heading;
        final int top;
        final int bottom;
        final boolean onScreen;

        ScreenBlock(String text, boolean editable, boolean heading, int top, int bottom) {
            this(text, editable, heading, top, bottom, bottom > top);
        }

        ScreenBlock(String text, boolean editable, boolean heading, int top, int bottom, boolean onScreen) {
            this.text = text;
            this.editable = editable;
            this.heading = heading;
            this.top = top;
            this.bottom = bottom;
            this.onScreen = onScreen;
        }
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        activeRef = new WeakReference<>(this);
    }

    @Override
    public boolean onUnbind(Intent intent) {
        if (activeRef.get() == this) {
            activeRef = new WeakReference<>(null);
        }
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        if (activeRef.get() == this) {
            activeRef = new WeakReference<>(null);
        }
        super.onDestroy();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Intentionally no-op: screen content is read strictly on demand when the user triggers TTS.
    }

    @Override
    public void onInterrupt() {
        TtsBridge.stop();
    }

    /** True when the optional Screen Reader service is actively bound by Android. */
    public static boolean isConnected() {
        return activeRef.get() != null;
    }

    /** True when connected or listed in Android's enabled Accessibility services. */
    public static boolean isEnabled(Context context) {
        if (isConnected()) return true;
        if (context == null) return false;
        try {
            String enabled = Settings.Secure.getString(
                    context.getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (enabled == null || enabled.isEmpty()) return false;
            ComponentName cn = new ComponentName(context, TtsScreenReaderService.class);
            String full = cn.flattenToString();
            String shortName = cn.flattenToShortString();
            for (String part : enabled.split(":")) {
                if (full.equalsIgnoreCase(part) || shortName.equalsIgnoreCase(part)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Opens Android Accessibility Settings with deep-link highlight extras pointing directly
     * at our {@link TtsScreenReaderService} entry (supported on AOSP/Pixel/Samsung/Vivo/MIUI;
     * falls back gracefully to the Accessibility menu on OEMs that ignore the extras).
     */
    public static void openAccessibilitySettings(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            String componentKey = new ComponentName(context, TtsScreenReaderService.class).flattenToString();
            Bundle args = new Bundle();
            args.putString(":settings:fragment_args_key", componentKey);
            intent.putExtra(":settings:fragment_args_key", componentKey);
            intent.putExtra(":settings:show_fragment_args", args);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable ignored) {
            try {
                Intent fallback = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(fallback);
            } catch (Throwable ignored2) {
            }
        }
    }

    /** Opens App Info so Android 13+ users can tap ⋮ -> Allow restricted settings in 2 taps. */
    public static void openAppDetailsSettings(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.fromParts("package", context.getPackageName(), null));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Attempts to locate {@code selected} in the underlying application window and expand it
     * according to {@code expandMode} ({@link VoiceSettings#TTS_EXPAND_PARAGRAPH} or
     * {@link VoiceSettings#TTS_EXPAND_SCREEN}). Returns {@code null} if unavailable or unmatched,
     * so callers fall back seamlessly to reading the exact selected text.
     */
    public static String expandSelectionOnScreen(
            Context context, String selected, String expandMode, boolean preferReadOnly) {
        if (selected == null || selected.trim().isEmpty()) return null;
        if (VoiceSettings.TTS_EXPAND_EXACT.equals(expandMode)) return null;
        TtsScreenReaderService svc = activeRef.get();
        if (svc == null) return null;

        float density = context != null && context.getResources() != null
                ? context.getResources().getDisplayMetrics().density : 2.75f;
        List<List<ScreenBlock>> windowBlockLists = svc.captureAllUnderlyingWindows(density);
        if (windowBlockLists.isEmpty()) {
            Log.i(TAG, "expandSelectionOnScreen: 0 windows/blocks captured");
            return null;
        }
        String expanded = expandSelectionAcrossWindows(windowBlockLists, selected, expandMode, preferReadOnly);
        Log.i(TAG, "expandSelectionOnScreen: mode=" + expandMode
                + " windows=" + windowBlockLists.size()
                + " inChars=" + selected.length()
                + " outChars=" + (expanded != null ? expanded.length() : 0));
        return expanded;
    }

    /**
     * Searches all captured non-ignored application windows for {@code selected} and returns
     * the richest expansion. Checking every window prevents floating text-selection popup
     * toolbars (which sit above the browser at higher Z-order while {@code ACTION_PROCESS_TEXT}
     * is firing) from shadowing the actual webpage/article window underneath.
     */
    static String expandSelectionAcrossWindows(
            List<List<ScreenBlock>> windowBlockLists,
            String selected,
            String expandMode,
            boolean preferReadOnly) {
        if (windowBlockLists == null || windowBlockLists.isEmpty()) return null;
        String best = null;
        for (List<ScreenBlock> blocks : windowBlockLists) {
            String candidate = expandSelectionFromBlocks(blocks, selected, expandMode, preferReadOnly);
            if (candidate != null && !candidate.isEmpty()) {
                if (best == null || candidate.length() > best.length()) {
                    best = candidate;
                }
            }
        }
        return best;
    }

    /**
     * Captures readable non-editable blocks from the richest underlying app window (used by
     * {@link TtsQuickTileService} in «Озвучить экран» mode or as a clipboard fallback).
     */
    public static String readVisibleScreen(Context context) {
        TtsScreenReaderService svc = activeRef.get();
        if (svc == null) return null;
        float density = context != null && context.getResources() != null
                ? context.getResources().getDisplayMetrics().density : 2.75f;
        int screenHeight = context != null && context.getResources() != null
                ? context.getResources().getDisplayMetrics().heightPixels : 2200;
        List<List<ScreenBlock>> windowBlockLists = svc.captureAllUnderlyingWindows(density);
        if (windowBlockLists.isEmpty()) return null;

        List<ScreenBlock> richest = pickRichestWindowBlocks(windowBlockLists);
        return extractReadableScreenText(richest, screenHeight);
    }

    static List<ScreenBlock> pickRichestWindowBlocks(List<List<ScreenBlock>> windowBlockLists) {
        List<ScreenBlock> best = Collections.emptyList();
        int bestChars = -1;
        for (List<ScreenBlock> blocks : windowBlockLists) {
            if (blocks == null || blocks.isEmpty()) continue;
            int chars = 0;
            for (ScreenBlock b : blocks) {
                if (b == null || b.editable || b.text == null) continue;
                int len = b.text.trim().length();
                if (len >= 4) chars += len;
            }
            if (chars > bestChars) {
                bestChars = chars;
                best = blocks;
            }
        }
        return best;
    }

    static String extractReadableScreenText(List<ScreenBlock> blocks, int screenHeight) {
        if (blocks == null || blocks.isEmpty()) return null;
        int midY = Math.max(200, screenHeight / 2);
        boolean seenOnScreen = false;
        for (ScreenBlock b : blocks) {
            if (b != null && !b.editable && b.onScreen) {
                seenOnScreen = true;
                break;
            }
        }
        StringBuilder sb = new StringBuilder();
        for (ScreenBlock b : blocks) {
            if (b == null || b.editable) continue;
            // Skip Chromium off-screen nodes that were scrolled above the current viewport
            if (seenOnScreen && !b.onScreen && b.top < midY) continue;
            String t = b.text != null ? b.text.trim() : "";
            if (t.length() < 4) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(t);
            if (sb.length() >= TtsBridge.MAX_TOTAL_CHARS) break;
        }
        String res = TtsBridge.sanitizeText(sb.toString());
        return res.isEmpty() ? null : res;
    }

    private List<List<ScreenBlock>> captureAllUnderlyingWindows(float density) {
        String selfPkg = getPackageName();
        int minBlockWidthPx = Math.round(180f * Math.max(0.5f, density));
        List<AccessibilityWindowInfo> candidates = new ArrayList<>();
        try {
            List<AccessibilityWindowInfo> windows = getWindows();
            if (windows != null) {
                for (AccessibilityWindowInfo w : windows) {
                    if (w == null) continue;
                    if (w.getType() != AccessibilityWindowInfo.TYPE_APPLICATION) continue;
                    candidates.add(w);
                }
            }
        } catch (Throwable ignored) {
        }

        // Highest Z-order application windows first.
        Collections.sort(candidates, new Comparator<AccessibilityWindowInfo>() {
            @Override
            public int compare(AccessibilityWindowInfo a, AccessibilityWindowInfo b) {
                return Integer.compare(b.getLayer(), a.getLayer());
            }
        });

        List<List<ScreenBlock>> results = new ArrayList<>();
        for (AccessibilityWindowInfo w : candidates) {
            AccessibilityNodeInfo root = null;
            try {
                root = w.getRoot();
                if (root == null) continue;
                CharSequence pkg = root.getPackageName();
                if (isIgnoredOverlayPackage(pkg, selfPkg)) {
                    continue;
                }
                List<TextSegment> visibleSegs = new ArrayList<>();
                List<TextSegment> allSegs = new ArrayList<>();
                int[] counter = {0};
                int[] nextGroup = {0};
                collectSegments(root, 0, counter, 0, nextGroup, minBlockWidthPx, false, visibleSegs, allSegs);
                List<TextSegment> picked = !visibleSegs.isEmpty() ? visibleSegs : allSegs;
                if (!picked.isEmpty()) {
                    List<ScreenBlock> blocks = groupSegmentsIntoBlocks(picked, density);
                    if (!blocks.isEmpty()) {
                        results.add(blocks);
                        Log.i(TAG, "captureWindow: pkg=" + pkg
                                + " segments=" + picked.size()
                                + " blocks=" + blocks.size());
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                safeRecycle(root);
            }
        }
        if (!results.isEmpty()) {
            return results;
        }

        // Fallback to active window if getWindows() returned nothing useful
        AccessibilityNodeInfo active = null;
        try {
            active = getRootInActiveWindow();
            if (active != null) {
                CharSequence pkg = active.getPackageName();
                if (!isIgnoredOverlayPackage(pkg, selfPkg)) {
                    List<TextSegment> visibleSegs = new ArrayList<>();
                    List<TextSegment> allSegs = new ArrayList<>();
                    int[] counter = {0};
                    int[] nextGroup = {0};
                    collectSegments(active, 0, counter, 0, nextGroup, minBlockWidthPx, false, visibleSegs, allSegs);
                    List<TextSegment> picked = !visibleSegs.isEmpty() ? visibleSegs : allSegs;
                    if (!picked.isEmpty()) {
                        List<ScreenBlock> blocks = groupSegmentsIntoBlocks(picked, density);
                        if (!blocks.isEmpty()) {
                            results.add(blocks);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        } finally {
            safeRecycle(active);
        }
        return results;
    }

    private static boolean isIgnoredOverlayPackage(CharSequence pkgCs, String selfPkg) {
        if (pkgCs == null) return false;
        String pkg = pkgCs.toString();
        if (selfPkg != null && selfPkg.equals(pkg)) return true;
        return "com.android.systemui".equals(pkg)
                || "com.vivo.upslide".equals(pkg)
                || "com.miui.systemui".equals(pkg)
                || "com.oplus.systemui".equals(pkg)
                || "com.samsung.android.systemui".equals(pkg);
    }

    private static void collectSegments(
            AccessibilityNodeInfo node,
            int depth,
            int[] counter,
            int blockGroupId,
            int[] nextBlockGroupId,
            int minBlockWidthPx,
            boolean insideWebView,
            List<TextSegment> visibleOut,
            List<TextSegment> allOut) {
        if (node == null || depth > MAX_DEPTH || counter[0] >= MAX_NODES) return;
        counter[0]++;
        if (node.isPassword()) return;

        boolean nowInWebView = insideWebView || isWebViewNode(node);

        Rect r = new Rect();
        node.getBoundsInScreen(r);

        // Assign a distinct blockGroupId to wide empty container Views (such as Chromium <p>/<div>
        // paragraph wrappers) so off-screen below-the-fold paragraphs clamped to viewport bottom
        // (height == 0) still keep clean paragraph boundaries instead of merging together.
        int childGroupId = blockGroupId;
        int childCount = node.getChildCount();
        String ownText = cleanNodeText(node.getText());
        String ownDesc = cleanNodeText(node.getContentDescription());
        if (childCount > 0 && ownText.isEmpty() && ownDesc.isEmpty() && r.width() >= minBlockWidthPx) {
            childGroupId = ++nextBlockGroupId[0];
        }

        // IMPORTANT: Do NOT prune recursion on !node.isVisibleToUser().
        // In Chromium/Brave WebView (and whenever our translucent TtsProcessTextActivity sits
        // on top), intermediate DOM wrapper containers frequently report visibleToUser=false
        // even though their child article text nodes have valid bounds.
        int beforeChildren = allOut.size();
        for (int i = 0; i < childCount && counter[0] < MAX_NODES; i++) {
            AccessibilityNodeInfo child = null;
            try {
                child = node.getChild(i);
                if (child != null) {
                    collectSegments(child, depth + 1, counter, childGroupId, nextBlockGroupId,
                            minBlockWidthPx, nowInWebView, visibleOut, allOut);
                }
            } catch (Throwable ignored) {
            } finally {
                safeRecycle(child);
            }
        }

        String text = ownText;
        boolean fromDesc = false;
        if (text.isEmpty() && allOut.size() == beforeChildren) {
            int minDescLen = nowInWebView ? 1 : 4;
            if (ownDesc.length() >= minDescLen && !isUiChromeWidget(node) && containsLetterOrDigit(ownDesc)) {
                text = ownDesc;
                fromDesc = true;
            }
        }
        if (text.isEmpty()) return;

        // Avoid duplicating container text when child leaf nodes already emitted the same text
        if (allOut.size() > beforeChildren) {
            StringBuilder childJoined = new StringBuilder();
            for (int i = beforeChildren; i < allOut.size(); i++) {
                if (childJoined.length() > 0) childJoined.append(' ');
                childJoined.append(allOut.get(i).text);
            }
            if (normalizeForMatch(childJoined.toString()).contains(normalizeForMatch(text))) {
                return;
            }
        }

        // Skip tiny clickable chrome buttons outside WebView, but NEVER drop clickable inline
        // link words inside a WebView article (e.g. <a>Украинскими</a>, <a>США</a>, <a>Telegram</a>).
        if (fromDesc && node.isClickable() && !nowInWebView && text.length() < 12) return;

        boolean heading = Build.VERSION.SDK_INT >= 28 && node.isHeading();
        boolean onScreen = r.width() > 0 && r.height() > 0;
        TextSegment seg = new TextSegment(
                text, r.left, r.top, r.right, r.bottom, node.isEditable(), heading, blockGroupId, onScreen);
        allOut.add(seg);
        // Keep on-screen text AND Chromium below-the-fold article text (width > 0, clamped to
        // viewport edge with height == 0, top > 0), while dropping collapsed [0,0][0,0] nav drawers.
        if (r.width() > 0 && (r.height() > 0 || r.top > 0)) {
            visibleOut.add(seg);
        }
    }

    private static boolean isWebViewNode(AccessibilityNodeInfo node) {
        CharSequence cls = node.getClassName();
        if (cls == null) return false;
        String name = cls.toString();
        return name.endsWith("WebView");
    }

    private static boolean containsLetterOrDigit(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isLetterOrDigit(s.charAt(i))) return true;
        }
        return false;
    }

    private static boolean isUiChromeWidget(AccessibilityNodeInfo node) {
        CharSequence cls = node.getClassName();
        if (cls == null) return false;
        String name = cls.toString();
        return name.endsWith("ImageView")
                || name.endsWith("ImageButton")
                || name.endsWith(".Image")
                || "Image".equals(name)
                || name.endsWith("Button")
                || name.endsWith("CheckBox")
                || name.endsWith("Switch")
                || name.endsWith("SeekBar")
                || name.endsWith("ProgressBar");
    }

    private static String cleanNodeText(CharSequence cs) {
        if (cs == null) return "";
        String s = cs.toString()
                .replace('\u00A0', ' ')
                .replace("\u00AD", "")
                .replace("\u2060", "")
                .replace("\u200B", "")
                .replace("\r\n", "\n")
                .replace('\r', '\n');
        return s.trim();
    }

    private static void safeRecycle(AccessibilityNodeInfo node) {
        if (node == null || Build.VERSION.SDK_INT >= 34) return;
        try {
            node.recycle();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Groups visually adjacent / inline {@link TextSegment}s (such as Chromium WebView
     * {@code <span>}, {@code <b>}, and {@code <a>} runs inside the same paragraph) into coherent
     * {@link ScreenBlock}s while preserving paragraph gaps, headings, and editable-field boundaries.
     */
    static List<ScreenBlock> groupSegmentsIntoBlocks(List<TextSegment> segments, float density) {
        List<ScreenBlock> blocks = new ArrayList<>();
        if (segments == null || segments.isEmpty()) return blocks;
        float d = Math.max(0.5f, density);

        StringBuilder curBuf = new StringBuilder();
        boolean curEditable = false;
        boolean curHeading = false;
        boolean curOnScreen = false;
        int curTop = 0;
        int curBottom = 0;
        int prevSegTop = 0;
        int prevSegBottom = 0;
        int prevBlockGroupId = 0;
        boolean hasCur = false;

        for (TextSegment seg : segments) {
            if (seg == null || seg.text == null || seg.text.trim().isEmpty()) continue;
            if (!hasCur) {
                curBuf.append(seg.text);
                curEditable = seg.editable;
                curHeading = seg.heading;
                curOnScreen = seg.onScreen;
                curTop = seg.top;
                curBottom = seg.bottom;
                prevSegTop = seg.top;
                prevSegBottom = seg.bottom;
                prevBlockGroupId = seg.blockGroupId;
                hasCur = true;
                continue;
            }

            boolean startNew = false;
            if (curEditable != seg.editable || curHeading || seg.heading) {
                startNew = true;
            } else if (curBuf.length() > 0 && curBuf.charAt(curBuf.length() - 1) == '\n') {
                startNew = true;
            } else if ((prevSegTop == prevSegBottom || seg.top == seg.bottom)
                    && seg.blockGroupId != prevBlockGroupId) {
                // Separate clamped off-screen DOM paragraphs (<p> wrappers at viewport bottom/top)
                startNew = true;
            } else {
                int prevH = Math.max(1, prevSegBottom - prevSegTop);
                int curH = Math.max(1, seg.bottom - seg.top);
                float gapThreshold = Math.max(10f * d, Math.min(28f * d, Math.min(prevH, curH) * 0.42f));
                boolean jumpedUp = seg.bottom < prevSegTop - Math.round(4f * d);
                boolean largeVerticalGap = seg.top > prevSegBottom + gapThreshold;
                if (jumpedUp || largeVerticalGap) {
                    startNew = true;
                }
            }

            if (startNew) {
                String built = curBuf.toString().trim();
                if (!built.isEmpty()) {
                    blocks.add(new ScreenBlock(built, curEditable, curHeading, curTop, curBottom, curOnScreen));
                }
                curBuf.setLength(0);
                curBuf.append(seg.text);
                curEditable = seg.editable;
                curHeading = seg.heading;
                curOnScreen = seg.onScreen;
                curTop = seg.top;
                curBottom = seg.bottom;
            } else {
                appendInlineText(curBuf, seg.text);
                curOnScreen = curOnScreen || seg.onScreen;
                curTop = Math.min(curTop, seg.top);
                curBottom = Math.max(curBottom, seg.bottom);
            }
            prevSegTop = seg.top;
            prevSegBottom = seg.bottom;
            prevBlockGroupId = seg.blockGroupId;
        }

        if (hasCur) {
            String built = curBuf.toString().trim();
            if (!built.isEmpty()) {
                blocks.add(new ScreenBlock(built, curEditable, curHeading, curTop, curBottom, curOnScreen));
            }
        }
        return blocks;
    }

    private static void appendInlineText(StringBuilder buf, String next) {
        if (buf.length() == 0) {
            buf.append(next);
            return;
        }
        char last = buf.charAt(buf.length() - 1);
        char first = next.charAt(0);
        boolean needSpace = !Character.isWhitespace(last)
                && !Character.isWhitespace(first)
                && ".,!?;:»)]}…".indexOf(first) < 0
                && "«([{".indexOf(last) < 0;
        if (needSpace) buf.append(' ');
        buf.append(next);
    }

    /**
     * Locates {@code selected} inside {@code blocks} and expands it to the end of the line/paragraph
     * ({@link VoiceSettings#TTS_EXPAND_PARAGRAPH}) or end of the visible screen
     * ({@link VoiceSettings#TTS_EXPAND_SCREEN}). Returns {@code null} if {@code selected} is too short,
     * expansion mode is {@code exact}, or no match exists.
     */
    static String expandSelectionFromBlocks(
            List<ScreenBlock> blocks, String selected, String expandMode, boolean preferReadOnly) {
        if (blocks == null || blocks.isEmpty() || selected == null) return null;
        if (VoiceSettings.TTS_EXPAND_EXACT.equals(expandMode)) return null;

        String normNeedle = normalizeForMatch(selected);
        if (normNeedle.length() < MIN_ANCHOR_CHARS) return null;
        String normNeedleLower = normNeedle.toLowerCase(Locale.ROOT);

        MatchResult match = findBestMatch(blocks, normNeedle, normNeedleLower, preferReadOnly);
        if (match == null) return null;

        ScreenBlock startBlock = blocks.get(match.blockIndex);
        String tail = startBlock.text.substring(match.origStart);

        if (VoiceSettings.TTS_EXPAND_SCREEN.equals(expandMode)) {
            StringBuilder sb = new StringBuilder(tail.trim());
            for (int i = match.blockIndex + 1; i < blocks.size(); i++) {
                ScreenBlock b = blocks.get(i);
                // Don't bleed from article body into an editable search/prompt input at the bottom
                if (b.editable != startBlock.editable) continue;
                String t = b.text != null ? b.text.trim() : "";
                if (t.length() < 3) continue;
                if (sb.length() > 0) sb.append('\n');
                sb.append(t);
                if (sb.length() >= TtsBridge.MAX_TOTAL_CHARS) break;
            }
            String out = TtsBridge.sanitizeText(sb.toString());
            return out.isEmpty() ? null : out;
        }

        // Default: TTS_EXPAND_PARAGRAPH — read from the selected start to the end of that line/paragraph
        int minSearchFrom = Math.min(tail.length(), Math.max(0, match.origEnd - match.origStart));
        int nlIdx = tail.indexOf('\n', minSearchFrom);
        String paragraph = nlIdx >= 0 ? tail.substring(0, nlIdx) : tail;
        String out = TtsBridge.sanitizeText(paragraph);
        return out.isEmpty() ? null : out;
    }

    private static final class MatchResult {
        final int blockIndex;
        final int origStart;
        final int origEnd;

        MatchResult(int blockIndex, int origStart, int origEnd) {
            this.blockIndex = blockIndex;
            this.origStart = origStart;
            this.origEnd = origEnd;
        }
    }

    private static MatchResult findBestMatch(
            List<ScreenBlock> blocks, String needle, String needleLower, boolean preferReadOnly) {
        // Prefer physically visible on-screen blocks first (user selected text currently on screen),
        // falling back to clamped off-screen blocks only if no on-screen match exists.
        MatchResult onScreenMatch = findBestMatchInScope(blocks, needle, needleLower, preferReadOnly, true);
        if (onScreenMatch != null) return onScreenMatch;
        return findBestMatchInScope(blocks, needle, needleLower, preferReadOnly, false);
    }

    private static MatchResult findBestMatchInScope(
            List<ScreenBlock> blocks,
            String needle,
            String needleLower,
            boolean preferReadOnly,
            boolean requireOnScreen) {
        // 4-pass priority:
        // 1) Matching editable flag + case-sensitive + word-start boundary
        // 2) Matching editable flag + case-sensitive anywhere
        // 3) Matching editable flag + case-insensitive
        // 4) Any block + case-insensitive
        for (int pass = 0; pass < 4; pass++) {
            boolean filterEditable = pass < 3;
            boolean caseSensitive = pass < 2;
            boolean requireBoundary = pass == 0;
            String n = caseSensitive ? needle : needleLower;
            MatchResult best = null;
            int bestBlockLen = -1;

            for (int i = 0; i < blocks.size(); i++) {
                ScreenBlock b = blocks.get(i);
                if (b == null || b.text == null || b.text.isEmpty()) continue;
                if (requireOnScreen && !b.onScreen) continue;
                if (filterEditable && preferReadOnly && b.editable) continue;

                NormalizedText nt = normalizeWithMap(b.text);
                String hay = caseSensitive ? nt.norm : nt.norm.toLowerCase(Locale.ROOT);
                int idx = findIndex(hay, n, requireBoundary);
                if (idx < 0) continue;

                int endNorm = Math.min(nt.norm.length(), idx + n.length());
                int origStart = nt.toOrigIndex(idx);
                int origEnd = nt.toOrigEndIndex(endNorm);
                // Prefer a richer content block (longer than just the selected snippet) over tiny chrome tabs
                int len = b.text.length();
                if (best == null || (bestBlockLen <= needle.length() + 2 && len > bestBlockLen)) {
                    best = new MatchResult(i, origStart, origEnd);
                    bestBlockLen = len;
                    if (len > needle.length() + 4) {
                        return best;
                    }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    private static int findIndex(String hay, String needle, boolean requireStartBoundary) {
        int pos = 0;
        while (pos <= hay.length() - needle.length()) {
            int found = hay.indexOf(needle, pos);
            if (found < 0) return -1;
            if (!requireStartBoundary || found == 0 || !Character.isLetterOrDigit(hay.charAt(found - 1))) {
                return found;
            }
            pos = found + 1;
        }
        return -1;
    }

    private static String normalizeForMatch(String s) {
        if (s == null) return "";
        return normalizeWithMap(s).norm;
    }

    private static final class NormalizedText {
        final String norm;
        final int[] origIndices;
        final int origLength;

        NormalizedText(String norm, int[] origIndices, int origLength) {
            this.norm = norm;
            this.origIndices = origIndices;
            this.origLength = origLength;
        }

        int toOrigIndex(int normIdx) {
            if (origIndices.length == 0) return 0;
            int clamped = Math.max(0, Math.min(normIdx, origIndices.length - 1));
            return origIndices[clamped];
        }

        int toOrigEndIndex(int normEndExclusive) {
            if (origIndices.length == 0 || normEndExclusive <= 0) return 0;
            if (normEndExclusive >= origIndices.length) return origLength;
            return origIndices[normEndExclusive];
        }
    }

    private static NormalizedText normalizeWithMap(String raw) {
        int n = raw.length();
        StringBuilder sb = new StringBuilder(n);
        int[] map = new int[n];
        int outLen = 0;
        boolean prevSpace = true;

        for (int i = 0; i < n; i++) {
            char c = raw.charAt(i);
            if (c == '\u00AD' || c == '\u2060' || c == '\u200B') continue; // soft hyphen / word joiner / ZWSP
            boolean isWs = Character.isWhitespace(c) || c == '\u00A0';
            if (isWs) {
                if (!prevSpace) {
                    sb.append(' ');
                    map[outLen++] = i;
                    prevSpace = true;
                }
            } else {
                sb.append(c);
                map[outLen++] = i;
                prevSpace = false;
            }
        }
        if (outLen > 0 && sb.charAt(outLen - 1) == ' ') {
            outLen--;
            sb.setLength(outLen);
        }
        int[] trimmedMap = new int[outLen];
        System.arraycopy(map, 0, trimmedMap, 0, outLen);
        return new NormalizedText(sb.toString(), trimmedMap, n);
    }
}
