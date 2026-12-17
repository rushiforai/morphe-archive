package dev.betteronenote.extension;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
public final class BetterPageBridge {
    private static final String TAG = "BetterOneNote";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // ONMTextFormatProperties formatFlags constants
    public static final int FMT_BOLD = 1;
    public static final int FMT_ITALIC = 2;
    public static final int FMT_UNDERLINE = 4;
    public static final int FMT_STRIKETHROUGH = 8;
    public static final int FMT_LEFT = 32;
    public static final int FMT_CENTER = 64;
    public static final int FMT_RIGHT = 128;
    public static final int FMT_SUBSCRIPT = 256;
    public static final int FMT_SUPERSCRIPT = 512;
    public static final int FMT_BULLET_LIST = 1024;
    public static final int FMT_NUMBER_LIST = 2048;

    // Live sync state
    public static final int SYNC_OK = 0;
    public static final int SYNC_ACTIVE = 1;
    public static final int SYNC_ERROR = 2;
    public static final int SYNC_PENDING = 3;
    public static final int SYNC_OFFLINE = 4;
    public static final int SYNC_LOCAL = 5;
    public static final int SYNC_READ_ONLY = 6;
    public static final int SYNC_CONFLICT = 7;

    public static final class SyncSnapshot {
        public final int state;
        public final String headline;
        public final String detail;
        public final String pillText;
        public final String location;
        public final String lastSynced;
        public final String notebookObjectId;
        public final boolean canSyncNow;
        public final boolean hasNativeErrors;

        SyncSnapshot(
            int state,
            String headline,
            String detail,
            String pillText,
            String location,
            String lastSynced,
            String notebookObjectId,
            boolean canSyncNow,
            boolean hasNativeErrors
        ) {
            this.state = state;
            this.headline = headline;
            this.detail = detail;
            this.pillText = pillText;
            this.location = location;
            this.lastSynced = lastSynced;
            this.notebookObjectId = notebookObjectId;
            this.canSyncNow = canSyncNow;
            this.hasNativeErrors = hasNativeErrors;
        }
    }

    private static final class NativeSyncInfo {
        Object editRoot;
        Object notebook;
        Object section;
        Object page;
        String notebookName;
        String sectionName;
        String notebookObjectId;
        String secState;
        String nbState;
        boolean hasUnsyncChanges;
        boolean showSyncError;
        boolean showSyncing;
        long lastSyncErrorCode;
        long lastSuccessTimeMs;
        boolean isLocal;
        boolean isReadOnly;
        boolean isLocked;
        boolean hasMergeConflict;
    }

    // OneNote native "no shading" color (inverted alpha 0xFF = transparent)
    public static final int NATIVE_NO_COLOR = 0xFF000000;

    public interface FormatListener {
        void onFormatStateChanged(boolean inTable, boolean tableBordersVisible, int tableCellArgb, int textFormatFlags);
    }

    public interface SyncListener {
        void onSyncStateChanged(int syncState);
    }

    public interface FontListListener {
        void onFontListUpdated();
    }

    private static volatile WeakReference<Object> activePageViewModel = new WeakReference<>(null);
    private static volatile WeakReference<InputConnection> activeInputConnection = new WeakReference<>(null);

    private static volatile boolean inTable = false;
    private static volatile boolean tableBordersVisible = true;
    private static volatile int tableCellArgb = 0; // 0 = no fill
    private static volatile int textFormatFlags = 0;
    private static volatile int fontColorArgb = 0; // 0 = automatic
    private static volatile int highlightColorArgb = 0; // 0 = none
    private static volatile String fontName = null;
    private static volatile String fontSize = null;
    private static volatile int paraStyle = 0; // ONMPageViewModel.ParagraphStyle ordinal
    private static volatile List<String> cachedNativeFonts = Collections.emptyList();
    private static volatile int syncState = SYNC_OK;
    private static volatile boolean hasUnsyncedEdits = false;
    private static volatile boolean dirtyDuringSync = false;
    private static volatile boolean manualSyncInFlight = false;
    private static volatile boolean nativeSyncStartedSeen = false;
    private static volatile boolean justSyncedBanner = false;
    private static volatile long ignoreUndoDirtyUntilMs = 0L;
    private static volatile long lastLocalEditWallMs = 0L;
    private static volatile long lastSuccessBeforeManualMs = 0L;
    private static volatile String lastSyncOutcomeMessage = null;
    private static volatile String nativeLastSyncTimeText = null;
    private static volatile String lastErrorNotebookId = null;
    private static volatile List<String> nativeSyncErrorLines = Collections.emptyList();
    private static volatile Method cachedEditRootMethod = null;

    private static final CopyOnWriteArrayList<FormatListener> listeners = new CopyOnWriteArrayList<>();
    private static final CopyOnWriteArrayList<SyncListener> syncListeners = new CopyOnWriteArrayList<>();
    private static final CopyOnWriteArrayList<FontListListener> fontListListeners = new CopyOnWriteArrayList<>();

    private static final Runnable SYNC_EARLY_CHECK = BetterPageBridge::checkManualSyncEarly;
    private static final Runnable SYNC_WATCHDOG = BetterPageBridge::finishManualSyncTimeout;
    private static final Runnable SYNC_POST_COMPLETE_VERIFY = BetterPageBridge::verifyAfterSyncCompleted;
    private static final Runnable SYNC_PAGE_REFRESH = () -> refreshNativeSyncState(null);

    private BetterPageBridge() {}

    public static void addListener(FormatListener listener) {
        if (listener != null) listeners.addIfAbsent(listener);
    }

    public static void removeListener(FormatListener listener) {
        listeners.remove(listener);
    }

    public static void addSyncListener(SyncListener listener) {
        if (listener != null) syncListeners.addIfAbsent(listener);
    }

    public static void removeSyncListener(SyncListener listener) {
        syncListeners.remove(listener);
    }

    public static void addFontListListener(FontListListener listener) {
        if (listener != null) fontListListeners.addIfAbsent(listener);
    }

    public static void removeFontListListener(FontListListener listener) {
        fontListListeners.remove(listener);
    }

    public static boolean isInTable() { return inTable; }
    public static boolean isTableBordersVisible() { return tableBordersVisible; }
    public static int getTableCellArgb() { return tableCellArgb; }
    public static int getTextFormatFlags() { return textFormatFlags; }
    public static int getFontColorArgb() { return fontColorArgb; }
    public static int getHighlightColorArgb() { return highlightColorArgb; }
    public static String getFontName() { return fontName; }
    public static String getFontSize() { return fontSize; }
    public static int getParaStyle() { return paraStyle; }
    public static int getSyncState() { return syncState; }

    public static boolean hasPageViewModel() {
        return activePageViewModel.get() != null;
    }

    // Hooked from ONMPageViewModel.setAppModel(long, long)
    public static void onPageViewModelReady(Object pageViewModel) {
        if (pageViewModel != null) {
            activePageViewModel = new WeakReference<>(pageViewModel);
            MAIN.removeCallbacks(SYNC_PAGE_REFRESH);
            MAIN.postDelayed(SYNC_PAGE_REFRESH, 350L);
        }
    }

    // Hooked from ONMUIAppModelHost.onNotebookSyncStarted / onNotebookSyncCompleted / onSyncErrorDataAvailable / onDirtySave
    public static void onSyncStarted() {
        MAIN.removeCallbacks(SYNC_EARLY_CHECK);
        MAIN.removeCallbacks(SYNC_POST_COMPLETE_VERIFY);
        nativeSyncStartedSeen = true;
        dirtyDuringSync = false;
        justSyncedBanner = false;
        lastSyncOutcomeMessage = null;
        if (manualSyncInFlight) {
            MAIN.removeCallbacks(SYNC_WATCHDOG);
            MAIN.postDelayed(SYNC_WATCHDOG, 12000L);
        }
        setSyncState(SYNC_ACTIVE, true);
    }

    public static void onSyncCompleted() {
        MAIN.removeCallbacks(SYNC_EARLY_CHECK);
        MAIN.removeCallbacks(SYNC_WATCHDOG);
        MAIN.removeCallbacks(SYNC_POST_COMPLETE_VERIFY);
        // Allow native C++ proxy fields (getSyncState / hasUnsyncChanges / getLastSuccessSyncTime)
        // a brief beat to settle right after the JNI callback.
        MAIN.postDelayed(SYNC_POST_COMPLETE_VERIFY, 300L);
    }

    // Legacy 0-arg entry point retained for safety; primary hook uses onSyncErrorDataAvailable(Object[], String).
    public static void onSyncError() {
        onSyncErrorDataAvailable(null, null);
    }

    public static void onSyncErrorDataAvailable(Object[] errors, String lastSyncTime) {
        if (lastSyncTime != null && !lastSyncTime.trim().isEmpty()) {
            nativeLastSyncTimeText = lastSyncTime.trim();
        }
        List<String> parsed = new ArrayList<>();
        if (errors != null) {
            for (Object err : errors) {
                if (err == null) continue;
                String title = invokeString(err, "getTitle");
                String msg = invokeString(err, "getMessage");
                String line = formatErrorEntry(title, msg);
                if (line != null) parsed.add(line);
            }
        }
        nativeSyncErrorLines = parsed.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(parsed);
        if (!parsed.isEmpty()) {
            NativeSyncInfo cur = queryNativeSyncInfo();
            lastErrorNotebookId = cur.notebookObjectId;
            MAIN.removeCallbacks(SYNC_EARLY_CHECK);
            MAIN.removeCallbacks(SYNC_WATCHDOG);
            MAIN.removeCallbacks(SYNC_POST_COMPLETE_VERIFY);
            manualSyncInFlight = false;
            justSyncedBanner = false;
            lastSyncOutcomeMessage = parsed.get(0);
            setSyncState(SYNC_ERROR, true);
        } else {
            lastErrorNotebookId = null;
            // Empty error array from refreshSyncErrors() confirms no active notebook sync errors;
            // notify open popup so updated lastSyncTime / cleared errors render immediately.
            notifySyncListeners(syncState);
        }
    }

    public static void onDirtySave() {
        onLocalEdit();
    }

    public static void onLocalEdit() {
        if (syncState == SYNC_LOCAL || syncState == SYNC_READ_ONLY) return;
        hasUnsyncedEdits = true;
        lastLocalEditWallMs = System.currentTimeMillis();
        justSyncedBanner = false;
        lastSyncOutcomeMessage = null;
        if (!isNetworkConnected(null)) {
            setSyncState(SYNC_OFFLINE, false);
        } else if (syncState == SYNC_ACTIVE) {
            dirtyDuringSync = true;
        } else if (syncState != SYNC_ERROR && syncState != SYNC_CONFLICT) {
            setSyncState(SYNC_PENDING, false);
        }
    }

    public static void onKeyEdit(KeyEvent event) {
        if (event == null || event.getAction() != KeyEvent.ACTION_DOWN) return;
        if (event.isAltPressed() || event.isMetaPressed()) return;
        int code = event.getKeyCode();
        if (KeyEvent.isModifierKey(code)) return;

        if (event.isCtrlPressed()) {
            // Only mutating Ctrl shortcuts count as edits (ignore Ctrl+C/A/F/P/Tab, etc.).
            if (code == KeyEvent.KEYCODE_V || code == KeyEvent.KEYCODE_X
                || code == KeyEvent.KEYCODE_Z || code == KeyEvent.KEYCODE_Y) {
                onLocalEdit();
            }
            return;
        }

        if (code == KeyEvent.KEYCODE_DEL
            || code == KeyEvent.KEYCODE_FORWARD_DEL
            || code == KeyEvent.KEYCODE_ENTER
            || code == KeyEvent.KEYCODE_NUMPAD_ENTER
            || code == KeyEvent.KEYCODE_TAB
            || code == KeyEvent.KEYCODE_SPACE
            || event.getUnicodeChar() != 0) {
            onLocalEdit();
        }
    }

    // Hooked from ONMPageViewCallbacks.onBeforePageChange / onAfterPageChange
    public static void onPageTransition() {
        ignoreUndoDirtyUntilMs = SystemClock.uptimeMillis() + 600L;
        lastSyncOutcomeMessage = null;
        justSyncedBanner = false;
        MAIN.removeCallbacks(SYNC_PAGE_REFRESH);
        MAIN.postDelayed(SYNC_PAGE_REFRESH, 350L);
    }

    // Hooked from ONMPageViewCallbacks.onUndoRedoActionAvailabilityChanged(boolean canUndo, boolean canRedo)
    public static void onUndoRedoChanged(boolean canUndo, boolean canRedo) {
        if (!canUndo) return;
        if (SystemClock.uptimeMillis() < ignoreUndoDirtyUntilMs) return;
        onDirtySave();
    }

    private static void setSyncState(int next) {
        setSyncState(next, false);
    }

    private static void setSyncState(int next, boolean forceNotify) {
        boolean changed = (syncState != next);
        syncState = next;
        if (changed || forceNotify) {
            notifySyncListeners(next);
        }
    }

    private static void notifySyncListeners(int state) {
        MAIN.post(() -> {
            for (SyncListener l : syncListeners) {
                try {
                    l.onSyncStateChanged(state);
                } catch (Throwable ignored) {}
            }
        });
    }

    // Hooked at start of ONMAirspacePageHostWindow's pre-IME shortcut handler (r(KeyEvent))
    public static boolean handleKeyboardShortcut(KeyEvent event) {
        if (event == null) return false;
        // Hardware keyboard typing bypasses OMInputConnection; detect real editing keys here.
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            onKeyEdit(event);
        }
        if (!event.isCtrlPressed() || event.isAltPressed()) return false;
        int code = event.getKeyCode();
        boolean shift = event.isShiftPressed();
        int action = event.getAction();
        boolean fire = (action == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0);
        boolean consume = (action == KeyEvent.ACTION_DOWN || action == KeyEvent.ACTION_UP);
        if (!consume) return false;

        if (!shift) {
            switch (code) {
                case KeyEvent.KEYCODE_B:
                    if (fire) toggleBold();
                    return true;
                case KeyEvent.KEYCODE_I:
                    if (fire) toggleItalic();
                    return true;
                case KeyEvent.KEYCODE_U:
                    if (fire) toggleUnderline();
                    return true;
                case KeyEvent.KEYCODE_PERIOD:
                    if (fire) toggleBulletedList();
                    return true;
                case KeyEvent.KEYCODE_SLASH:
                    if (fire) toggleNumberedList();
                    return true;
                case KeyEvent.KEYCODE_1:
                    if (fire) toggleTodoList();
                    return true;
                case KeyEvent.KEYCODE_L:
                    if (fire) alignLeft();
                    return true;
                case KeyEvent.KEYCODE_E:
                    if (fire) alignCenter();
                    return true;
                case KeyEvent.KEYCODE_R:
                    if (fire) alignRight();
                    return true;
                case KeyEvent.KEYCODE_EQUALS:
                    if (fire) toggleSubscript();
                    return true;
                default:
                    return false;
            }
        } else {
            switch (code) {
                case KeyEvent.KEYCODE_X:
                    if (fire) toggleStrikethrough();
                    return true;
                case KeyEvent.KEYCODE_N:
                    if (fire) clearFormatting();
                    return true;
                case KeyEvent.KEYCODE_EQUALS:
                case KeyEvent.KEYCODE_PLUS:
                    if (fire) toggleSuperscript();
                    return true;
                default:
                    return false;
            }
        }
    }

    // Official OneNote stroke widths from ONMInkToolbarModern (c0, e0, f0)
    private static final float[] PEN_WIDTHS = {0.70866144f, 1.4173229f, 2.8346457f, 5.6692915f, 9.92126f};
    private static final float[] HL_WIDTHS = {5.6692915f, 11.338583f, 14.173228f, 19.84252f, 28.346457f};
    private static final float[] HL_HEIGHTS = {1.1055118f, 1.984252f, 2.777953f, 3.8834646f, 5.555906f};

    private static final String HOST_CLASS = "com.microsoft.office.onenote.ui.canvas.views.ONMAirspacePageHostWindow";
    private static final String TOOL_ENUM_CLASS = "com.microsoft.office.onenote.ui.canvas.widgets.IONMInkToolbarHandler$InputToolType";

    private static Object attachedCanvasHost(ClassLoader cl) throws ReflectiveOperationException {
        Object host = Class.forName(HOST_CLASS, false, cl).getMethod("getActiveCanvasView").invoke(null);
        if (host instanceof View && !((View) host).isAttachedToWindow()) return null;
        return host;
    }

    private static ClassLoader appClassLoader(Object vm) {
        return vm != null ? vm.getClass().getClassLoader() : BetterPageBridge.class.getClassLoader();
    }

    /**
     * Single source of truth for the active ink tool ("stylus", "eraser", "lasso").
     * Drives the page view model and canvas host directly, the same way OneNote's own
     * toolbar connector does, so it never depends on the native toolbar's remembered selection
     * (which ignores taps on the tool it believes is already selected).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean selectInputTool(String toolName) {
        Object vm = activePageViewModel.get();
        if (vm == null) return false;
        try {
            ClassLoader cl = appClassLoader(vm);
            Object host = attachedCanvasHost(cl);
            if (host == null) return false;
            Class<?> toolEnum = Class.forName(TOOL_ENUM_CLASS, false, cl);
            Object tool = Enum.valueOf((Class<Enum>) toolEnum, toolName);
            vm.getClass().getMethod("enterInkMode").invoke(vm);
            vm.getClass().getMethod("setInputToolType", toolEnum).invoke(vm, tool);
            host.getClass().getMethod("setUIInkInputToolType", toolEnum).invoke(host, tool);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "selectInputTool(" + toolName + ") failed", t);
            return false;
        }
    }

    public static boolean applyCustomPenStyle(boolean isHighlighter, int argbColor, int sizeIdx) {
        int idx = Math.max(0, Math.min(4, sizeIdx));
        try {
            ClassLoader cl = appClassLoader(activePageViewModel.get());
            Class<?> hostCls = Class.forName(HOST_CLASS, false, cl);
            Object host = attachedCanvasHost(cl);
            if (host == null) return false;
            selectInputTool("stylus");

            Method getHandle = hostCls.getMethod("getCanvasObjectHandle");
            Object handleObj = getHandle.invoke(host);
            long handle = handleObj instanceof Long ? (Long) handleObj : 0L;
            if (handle == 0L) return false;

            int nativeColor = androidArgbToNative(argbColor);
            if (isHighlighter) {
                nativeColor = (nativeColor & 0x00FFFFFF) | 0x80000000;
            }
            float w = isHighlighter ? HL_WIDTHS[idx] : PEN_WIDTHS[idx];
            float h = isHighlighter ? HL_HEIGHTS[idx] : PEN_WIDTHS[idx];

            Method nativeSet = hostCls.getDeclaredMethod("setPenStyle", long.class, int.class, float.class, float.class);
            nativeSet.setAccessible(true);
            nativeSet.invoke(host, handle, nativeColor, w, h);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "applyCustomPenStyle failed", t);
            return false;
        }
    }

    // Hooked from OMInputConnection.sendKeyEvent(...)
    public static void onInputConnectionActive(InputConnection ic) {
        if (ic != null) {
            activeInputConnection = new WeakReference<>(ic);
        }
    }

    // Hooked from ONMPageViewCallbacks.onFormattingChanged(ONMFormatProperties)
    public static void onFormattingChanged(Object formatProperties) {
        if (formatProperties == null) return;
        try {
            int flags = invokeInt(formatProperties, "getFormatTypeFlags", 0);
            Object textProps = invokeObj(formatProperties, "getTextFormatProperties");
            Object tableProps = invokeObj(formatProperties, "getTableFormatProperties");

            int tFlags = textProps != null ? invokeInt(textProps, "getFormatFlags", 0) : 0;
            if (textProps != null) {
                fontColorArgb = nativeToAndroidArgb(invokeInt(textProps, "getFontColor", NATIVE_NO_COLOR));
                highlightColorArgb = nativeToAndroidArgb(invokeInt(textProps, "getHighlightColor", NATIVE_NO_COLOR));
                String fn = invokeString(textProps, "getFontName");
                if (fn != null && !fn.isEmpty()) fontName = fn;
                String fs = invokeString(textProps, "getFontSize");
                if (fs != null && !fs.isEmpty()) fontSize = fs;
                paraStyle = invokeInt(textProps, "getParaStyle", paraStyle);
            }
            // Native JNI may pass a non-null default ONMTableFormatProperties even outside tables;
            // OneNote's own presenter strictly checks the FORMATTYPE_TABLE (0x1) bit.
            boolean tableActive = (flags & 1) != 0;
            boolean borders = true;
            int cellArgb = 0;
            if (tableActive && tableProps != null) {
                borders = invokeBool(tableProps, "getTableBorderVisibility", true);
                int nativeColor = invokeInt(tableProps, "getTableCellColor", NATIVE_NO_COLOR);
                cellArgb = nativeToAndroidArgb(nativeColor);
            }

            inTable = tableActive;
            tableBordersVisible = borders;
            tableCellArgb = cellArgb;
            textFormatFlags = tFlags;
            notifyListeners();
        } catch (Throwable t) {
            Log.w(TAG, "onFormattingChanged failed", t);
        }
    }

    // Hooked from ONMPageViewCallbacks.onTextFormattingChanged(String, String, int, int, int, int)
    public static void onTextFormattingFlags(String name, String size, int flags, int nativeFontColor, int nativeHighlightColor, int style) {
        if (name != null && !name.isEmpty()) fontName = name;
        if (size != null && !size.isEmpty()) fontSize = size;
        textFormatFlags = flags;
        fontColorArgb = nativeToAndroidArgb(nativeFontColor);
        highlightColorArgb = nativeToAndroidArgb(nativeHighlightColor);
        paraStyle = style;
        notifyListeners();
    }

    // Hooked from ONMCanvasFragment text formatting fallback (ONMTextFormatProperties)
    public static void onTextFormattingChanged(Object textProps) {
        if (textProps == null) return;
        try {
            textFormatFlags = invokeInt(textProps, "getFormatFlags", 0);
            fontColorArgb = nativeToAndroidArgb(invokeInt(textProps, "getFontColor", NATIVE_NO_COLOR));
            highlightColorArgb = nativeToAndroidArgb(invokeInt(textProps, "getHighlightColor", NATIVE_NO_COLOR));
            String fn = invokeString(textProps, "getFontName");
            if (fn != null && !fn.isEmpty()) fontName = fn;
            String fs = invokeString(textProps, "getFontSize");
            if (fs != null && !fs.isEmpty()) fontSize = fs;
            paraStyle = invokeInt(textProps, "getParaStyle", paraStyle);
            notifyListeners();
        } catch (Throwable ignored) {}
    }

    // Hooked from ONMUIAppModelHost.refreshFontsListUI(List<ONMSupportedFont>)
    public static void onFontsListRefreshed(List<?> fonts) {
        if (fonts == null || fonts.isEmpty()) return;
        LinkedHashSet<String> names = new LinkedHashSet<>();
        for (Object item : fonts) {
            if (item == null) continue;
            String n = invokeString(item, "getFontName");
            if (n != null && !n.trim().isEmpty()) {
                names.add(n.trim());
            }
        }
        if (names.isEmpty()) return;
        List<String> list = new ArrayList<>(names);
        cachedNativeFonts = list;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(list.get(i));
        }
        BetterSettings.setCachedFontsRaw(sb.toString());
        MAIN.post(() -> {
            for (FontListListener l : fontListListeners) {
                try {
                    l.onFontListUpdated();
                } catch (Throwable ignored) {}
            }
        });
    }

    private static final String[] OFFLINE_DEFAULT_FONTS = {
        "Calibri", "Calibri Light", "Arial", "Arial Black", "Arial Narrow",
        "Times New Roman", "Georgia", "Verdana", "Tahoma", "Trebuchet MS",
        "Segoe UI", "Cambria", "Consolas", "Courier New", "Comic Sans MS",
        "Garamond", "Impact", "Palatino Linotype", "Book Antiqua",
        "Century Gothic", "Franklin Gothic Medium", "Lucida Console",
        "Lucida Sans Unicode", "Roboto", "Sans-serif", "Serif", "Monospace"
    };

    public static List<String> getAvailableFonts() {
        LinkedHashSet<String> merged = new LinkedHashSet<>();
        if (fontName != null && !fontName.trim().isEmpty()) {
            merged.add(fontName.trim());
        }
        List<String> live = cachedNativeFonts;
        if (!live.isEmpty()) {
            merged.addAll(live);
        } else {
            String raw = BetterSettings.cachedFontsRaw();
            if (raw != null && !raw.isEmpty()) {
                for (String line : raw.split("\n")) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty()) merged.add(trimmed);
                }
            }
        }
        for (String f : OFFLINE_DEFAULT_FONTS) {
            merged.add(f);
        }
        return new ArrayList<>(merged);
    }

    public static void requestFontsListUI() {
        callVoid("requestFontsListUI");
    }

    public static void setFont(String name) {
        Object vm = activePageViewModel.get();
        if (vm == null || name == null || name.isEmpty()) return;
        try {
            vm.getClass().getMethod("setFont", String.class).invoke(vm, name);
            fontName = name;
            onLocalEdit();
            notifyListeners();
        } catch (Throwable t) {
            Log.w(TAG, "setFont failed", t);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void applyParagraphStyle(int ordinal) {
        Object vm = activePageViewModel.get();
        if (vm == null) return;
        try {
            ClassLoader cl = appClassLoader(vm);
            Class<?> enumCls = Class.forName("com.microsoft.office.onenote.ui.canvas.views.ONMPageViewModel$ParagraphStyle", false, cl);
            Object[] constants = enumCls.getEnumConstants();
            if (constants == null || ordinal < 0 || ordinal >= constants.length) return;
            vm.getClass().getMethod("applyParagraphStyle", enumCls).invoke(vm, constants[ordinal]);
            paraStyle = ordinal;
            onLocalEdit();
            notifyListeners();
        } catch (Throwable t) {
            Log.w(TAG, "applyParagraphStyle(" + ordinal + ") failed", t);
        }
    }

    private static void notifyListeners() {
        final boolean t = inTable;
        final boolean b = tableBordersVisible;
        final int c = tableCellArgb;
        final int f = textFormatFlags;
        MAIN.post(() -> {
            for (FormatListener l : listeners) {
                try {
                    l.onFormatStateChanged(t, b, c, f);
                } catch (Throwable ignored) {}
            }
        });
    }

    // --- Color conversion matching com.microsoft.office.onenote.ui.utils.r ---
    // OneNote native COLORREF uses inverted alpha (0x00 = opaque, 0xFF = transparent) and BGR order.
    public static int androidArgbToNative(int argb) {
        if (argb == 0) return NATIVE_NO_COLOR;
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        int invA = 255 - a;
        return (invA << 24) | (b << 16) | (g << 8) | r;
    }

    public static int nativeToAndroidArgb(int nativeColor) {
        if (nativeColor == NATIVE_NO_COLOR) return 0;
        int invA = (nativeColor >>> 24) & 0xFF;
        int a = 255 - invA;
        if (a <= 0) return 0;
        int b = (nativeColor >>> 16) & 0xFF;
        int g = (nativeColor >>> 8) & 0xFF;
        int r = nativeColor & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    // --- Table Operations ---
    public static boolean insertTable(int rows, int cols, boolean hasHeader) {
        Object vm = activePageViewModel.get();
        if (vm == null) return false;
        try {
            Method m = vm.getClass().getMethod("insertTable", int.class, int.class, boolean.class);
            m.invoke(vm, rows, cols, hasHeader);
            inTable = true;
            tableBordersVisible = true;
            onLocalEdit();
            notifyListeners();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "insertTable failed", t);
            return false;
        }
    }

    public static void insertRowAbove() { callEditVoid("insertTableRowAbove"); }
    public static void insertRowBelow() { callEditVoid("insertTableRowBelow"); }
    public static void insertColLeft() { callEditVoid("insertTableColumnLeft"); }
    public static void insertColRight() { callEditVoid("insertTableColumnRight"); }
    public static void deleteRows() { callEditVoid("deleteTableRows"); }
    public static void deleteCols() { callEditVoid("deleteTableColumns"); }

    public static void deleteTable() {
        callEditVoid("deleteTable");
        inTable = false;
        notifyListeners();
    }

    public static void setTableCellShadingArgb(int androidArgb) {
        int nativeColor = androidArgbToNative(androidArgb);
        Object vm = activePageViewModel.get();
        if (vm == null) return;
        try {
            Method m = vm.getClass().getMethod("setTableCellShadingColor", int.class);
            m.invoke(vm, nativeColor);
            tableCellArgb = androidArgb;
            onLocalEdit();
            notifyListeners();
        } catch (Throwable t) {
            Log.w(TAG, "setTableCellShadingColor failed", t);
        }
    }

    public static void toggleTableBorders() {
        callEditVoid("toggleShowHideTableBorders");
        tableBordersVisible = !tableBordersVisible;
        notifyListeners();
    }

    // --- Text & Paragraph Operations ---
    public static void toggleBold() {
        callEditVoid("toggleBold");
        textFormatFlags ^= FMT_BOLD;
        notifyListeners();
    }

    public static void toggleItalic() {
        callEditVoid("toggleItalic");
        textFormatFlags ^= FMT_ITALIC;
        notifyListeners();
    }

    public static void toggleUnderline() {
        callEditVoid("toggleUnderline");
        textFormatFlags ^= FMT_UNDERLINE;
        notifyListeners();
    }

    public static void toggleStrikethrough() {
        callEditVoid("toggleStrikethrough");
        textFormatFlags ^= FMT_STRIKETHROUGH;
        notifyListeners();
    }

    public static void toggleSubscript() {
        callEditVoid("toggleSubscript");
        boolean next = (textFormatFlags & FMT_SUBSCRIPT) == 0;
        textFormatFlags = next
            ? ((textFormatFlags | FMT_SUBSCRIPT) & ~FMT_SUPERSCRIPT)
            : (textFormatFlags & ~FMT_SUBSCRIPT);
        notifyListeners();
    }

    public static void toggleSuperscript() {
        callEditVoid("toggleSuperscript");
        boolean next = (textFormatFlags & FMT_SUPERSCRIPT) == 0;
        textFormatFlags = next
            ? ((textFormatFlags | FMT_SUPERSCRIPT) & ~FMT_SUBSCRIPT)
            : (textFormatFlags & ~FMT_SUPERSCRIPT);
        notifyListeners();
    }

    public static void clearFormatting() {
        int flags = textFormatFlags;
        callEditVoid("clearFormatting");
        // OneNote's native clearFormatting leaves subscript/superscript active; clear them explicitly.
        if ((flags & FMT_SUBSCRIPT) != 0) {
            callVoid("toggleSubscript");
        }
        if ((flags & FMT_SUPERSCRIPT) != 0) {
            callVoid("toggleSuperscript");
        }
        textFormatFlags &= ~(FMT_BOLD | FMT_ITALIC | FMT_UNDERLINE | FMT_STRIKETHROUGH | FMT_SUBSCRIPT | FMT_SUPERSCRIPT);
        notifyListeners();
    }
    public static void alignLeft() { callEditVoid("alignLeft"); }
    public static void alignCenter() { callEditVoid("alignCenter"); }
    public static void alignRight() { callEditVoid("alignRight"); }
    public static void increaseIndent() { callEditVoid("increaseIndent"); }
    public static void decreaseIndent() { callEditVoid("decreaseIndent"); }
    public static void toggleBulletedList() { callEditVoid("toggleBulletedList"); }
    public static void toggleNumberedList() { callEditVoid("toggleNumberedList"); }
    public static void toggleTodoList() { callEditVoid("toggleTodoList"); }

    // --- View & Page Operations ---
    public static void zoomIn() { callVoid("zoomIn"); }
    public static void zoomOut() { callVoid("zoomOut"); }
    public static void zoomToNormal() { callVoid("zoomToNormal"); }
    public static void enterInkMode() { callVoid("enterInkMode"); }
    public static void exitInkMode() { callVoid("exitInkMode"); }
    public static void sharePageAsPlainText() { callVoid("sharePageAsPlainText"); }

    // Points, in the same string form as OneNote's size list (e.g. "10.5").
    public static void setFontSize(String points) {
        Object vm = activePageViewModel.get();
        if (vm == null || points == null) return;
        try {
            vm.getClass().getMethod("setFontSize", String.class).invoke(vm, points);
            fontSize = points;
            onLocalEdit();
            notifyListeners();
        } catch (Throwable t) {
            Log.w(TAG, "setFontSize failed", t);
        }
    }

    public static void newPage() {
        Object vm = activePageViewModel.get();
        if (vm == null) return;
        try {
            Method m = vm.getClass().getMethod("newPage", boolean.class);
            m.invoke(vm, false);
        } catch (Throwable t) {
            Log.w(TAG, "newPage failed", t);
        }
    }

    public static void triggerManualSync() {
        triggerManualSync(null);
    }

    public static void triggerManualSync(Context context) {
        Context ctx = context != null ? context : BetterSettings.appContext();
        NativeSyncInfo info = queryNativeSyncInfo();
        if (!isNetworkConnected(ctx)) {
            manualSyncInFlight = false;
            justSyncedBanner = false;
            lastSyncOutcomeMessage = "No internet connection. Your edits are saved locally and will upload once you're back online.";
            setSyncState(SYNC_OFFLINE, true);
            return;
        }
        if (info.isLocal) {
            manualSyncInFlight = false;
            justSyncedBanner = false;
            lastSyncOutcomeMessage = "This notebook is stored locally on this device and isn't connected to OneDrive.";
            setSyncState(SYNC_LOCAL, true);
            return;
        }
        if (info.isLocked || info.isReadOnly) {
            manualSyncInFlight = false;
            justSyncedBanner = false;
            lastSyncOutcomeMessage = info.isLocked
                ? "This section is password-locked. Unlock it to sync changes."
                : "This section is read-only, so changes can't be synced to OneDrive.";
            setSyncState(SYNC_READ_ONLY, true);
            return;
        }

        manualSyncInFlight = true;
        nativeSyncStartedSeen = false;
        dirtyDuringSync = false;
        justSyncedBanner = false;
        lastSyncOutcomeMessage = null;
        lastSuccessBeforeManualMs = info.lastSuccessTimeMs;
        setSyncState(SYNC_ACTIVE, true);

        MAIN.removeCallbacks(SYNC_EARLY_CHECK);
        MAIN.removeCallbacks(SYNC_WATCHDOG);
        MAIN.removeCallbacks(SYNC_POST_COMPLETE_VERIFY);
        MAIN.postDelayed(SYNC_EARLY_CHECK, 2500L);
        MAIN.postDelayed(SYNC_WATCHDOG, 12000L);

        // Flush buffered canvas edits to the section store before kicking off native sync.
        callVoid("forceSave");
        boolean triggeredNative = false;
        if (info.editRoot != null) {
            triggeredNative |= tryInvokeVoid(info.editRoot, "uploadLocalChanges");
        }
        if (info.page != null) {
            triggeredNative |= tryInvokeVoid(info.page, "sync");
        }
        if (info.section != null) {
            triggeredNative |= tryInvokeVoid(info.section, "sync");
        }
        if (info.notebook != null) {
            triggeredNative |= tryInvokeVoid(info.notebook, "sync");
        }
        if (!triggeredNative) {
            callVoid("triggerManualSync");
        }
    }

    public static SyncSnapshot refreshNativeSyncState(Context context) {
        NativeSyncInfo info = queryNativeSyncInfo();
        boolean online = isNetworkConnected(context);

        if (!manualSyncInFlight && syncState != SYNC_ACTIVE) {
            int derived = deriveStateFromNative(info, online);
            if (derived == SYNC_ERROR && nativeSyncErrorLines.isEmpty()) {
                requestNativeSyncErrors(info);
            }
            setSyncState(derived, false);
        } else if (info.showSyncError && nativeSyncErrorLines.isEmpty()) {
            requestNativeSyncErrors(info);
        }
        return buildSnapshot(info, online);
    }

    public static SyncSnapshot getSyncSnapshot(Context context) {
        NativeSyncInfo info = queryNativeSyncInfo();
        return buildSnapshot(info, isNetworkConnected(context));
    }

    public static boolean openNativeSyncErrors(Context context, String notebookObjectId) {
        if (context == null || notebookObjectId == null || notebookObjectId.isEmpty()) return false;
        try {
            ClassLoader cl = appClassLoader(activePageViewModel.get());
            Class<?> actCls = Class.forName("com.microsoft.office.onenote.ui.ONMSyncErrorActivity", false, cl);
            Intent intent = new Intent(context, actCls);
            intent.putExtra("com.microsoft.office.onenote.object_id", notebookObjectId);
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "openNativeSyncErrors failed", t);
            return false;
        }
    }

    private static void verifyAfterSyncCompleted() {
        NativeSyncInfo info = queryNativeSyncInfo();
        boolean online = isNetworkConnected(null);
        boolean wasManual = manualSyncInFlight;
        manualSyncInFlight = false;

        if (info.showSyncError || info.lastSyncErrorCode != 0 || !nativeSyncErrorLines.isEmpty()) {
            requestNativeSyncErrors(info);
            justSyncedBanner = false;
            lastSyncOutcomeMessage = bestErrorExplanation(info);
            setSyncState(SYNC_ERROR, true);
            return;
        }
        if (!online || "SS_Offline".equals(info.secState) || "SS_Offline".equals(info.nbState)) {
            justSyncedBanner = false;
            lastSyncOutcomeMessage = "Connection lost during sync. Your edits remain saved on this device.";
            setSyncState(SYNC_OFFLINE, true);
            return;
        }
        if (dirtyDuringSync) {
            hasUnsyncedEdits = true;
            justSyncedBanner = false;
            lastSyncOutcomeMessage = "New edits were made while syncing. Tap Sync Now to upload them.";
            setSyncState(SYNC_PENDING, true);
            return;
        }
        if (info.hasUnsyncChanges || "SS_OutOfSync".equals(info.secState) || "SS_WaitingToSync".equals(info.secState)) {
            hasUnsyncedEdits = true;
            justSyncedBanner = false;
            if (wasManual) {
                requestNativeSyncErrors(info);
                lastSyncOutcomeMessage = "OneNote finished syncing, but this section still has pending changes ("
                    + friendlySyncState(info.secState, info.nbState) + "). Try again or open Details.";
                setSyncState(SYNC_ERROR, true);
            } else {
                setSyncState(SYNC_PENDING, true);
            }
            return;
        }

        hasUnsyncedEdits = false;
        nativeSyncErrorLines = Collections.emptyList();
        lastSyncOutcomeMessage = wasManual ? "All changes on this page are saved to OneDrive." : null;
        justSyncedBanner = wasManual;
        setSyncState(SYNC_OK, true);
    }

    private static void checkManualSyncEarly() {
        if (!manualSyncInFlight || nativeSyncStartedSeen) return;
        NativeSyncInfo info = queryNativeSyncInfo();
        boolean online = isNetworkConnected(null);
        if (!online || "SS_Offline".equals(info.secState)) {
            MAIN.removeCallbacks(SYNC_WATCHDOG);
            manualSyncInFlight = false;
            lastSyncOutcomeMessage = "No internet connection. Your edits are saved locally.";
            setSyncState(SYNC_OFFLINE, true);
            return;
        }
        if (info.showSyncError || info.lastSyncErrorCode != 0 || !nativeSyncErrorLines.isEmpty()) {
            MAIN.removeCallbacks(SYNC_WATCHDOG);
            manualSyncInFlight = false;
            requestNativeSyncErrors(info);
            lastSyncOutcomeMessage = bestErrorExplanation(info);
            setSyncState(SYNC_ERROR, true);
            return;
        }
        // If OneNote didn't need to start a network sync because everything was already in sync:
        boolean nativeClean = "SS_InSync".equals(info.secState)
            && !info.hasUnsyncChanges
            && !info.showSyncing
            && !dirtyDuringSync
            && (info.lastSuccessTimeMs > lastSuccessBeforeManualMs || !hasUnsyncedEdits);
        if (nativeClean) {
            MAIN.removeCallbacks(SYNC_WATCHDOG);
            manualSyncInFlight = false;
            hasUnsyncedEdits = false;
            justSyncedBanner = true;
            lastSyncOutcomeMessage = "Everything is up to date with OneDrive.";
            setSyncState(SYNC_OK, true);
        }
    }

    private static void finishManualSyncTimeout() {
        if (!manualSyncInFlight) return;
        NativeSyncInfo info = queryNativeSyncInfo();
        boolean online = isNetworkConnected(null);

        if (!online || "SS_Offline".equals(info.secState) || "SS_Offline".equals(info.nbState)) {
            manualSyncInFlight = false;
            lastSyncOutcomeMessage = "No internet connection. Your edits are saved locally and will upload when you're back online.";
            setSyncState(SYNC_OFFLINE, true);
            return;
        }
        if (info.showSyncError || info.lastSyncErrorCode != 0 || !nativeSyncErrorLines.isEmpty()) {
            manualSyncInFlight = false;
            requestNativeSyncErrors(info);
            lastSyncOutcomeMessage = bestErrorExplanation(info);
            setSyncState(SYNC_ERROR, true);
            return;
        }
        if (info.showSyncing || "SS_Syncing".equals(info.secState) || "SS_Syncing".equals(info.nbState)) {
            manualSyncInFlight = false;
            lastSyncOutcomeMessage = "OneNote is still syncing with OneDrive (large page or slow connection)…";
            setSyncState(SYNC_ACTIVE, true);
            return;
        }
        boolean syncedConfirmed = ("SS_InSync".equals(info.secState) && !info.hasUnsyncChanges && !dirtyDuringSync)
            || (info.lastSuccessTimeMs > lastSuccessBeforeManualMs && !info.hasUnsyncChanges && !dirtyDuringSync);
        manualSyncInFlight = false;
        if (syncedConfirmed) {
            hasUnsyncedEdits = false;
            justSyncedBanner = true;
            lastSyncOutcomeMessage = "All changes on this page are saved to OneDrive.";
            setSyncState(SYNC_OK, true);
            return;
        }

        requestNativeSyncErrors(info);
        lastSyncOutcomeMessage = "Sync didn't confirm completion after 12s ("
            + friendlySyncState(info.secState, info.nbState)
            + "). Check your network or Microsoft account sign-in and retry.";
        setSyncState(SYNC_ERROR, true);
    }

    private static int deriveStateFromNative(NativeSyncInfo info, boolean online) {
        // Clear cached error lines if the user switched to a different notebook.
        if (lastErrorNotebookId != null
            && info.notebookObjectId != null
            && !lastErrorNotebookId.equals(info.notebookObjectId)) {
            nativeSyncErrorLines = Collections.emptyList();
            lastErrorNotebookId = null;
        }
        if (info.isLocal) {
            return SYNC_LOCAL;
        }
        if (info.isLocked || info.isReadOnly) {
            return SYNC_READ_ONLY;
        }
        if (info.hasMergeConflict) {
            return SYNC_CONFLICT;
        }
        if (info.showSyncError || info.lastSyncErrorCode != 0 || !nativeSyncErrorLines.isEmpty()) {
            return SYNC_ERROR;
        }
        if (!online || "SS_Offline".equals(info.secState) || "SS_Offline".equals(info.nbState)) {
            return SYNC_OFFLINE;
        }
        if (info.showSyncing || "SS_Syncing".equals(info.secState) || "SS_Syncing".equals(info.nbState)) {
            return SYNC_ACTIVE;
        }
        boolean nativePending = info.hasUnsyncChanges
            || "SS_OutOfSync".equals(info.secState)
            || "SS_WaitingToSync".equals(info.secState)
            || "SS_NeverSynced".equals(info.secState);
        if (nativePending) {
            hasUnsyncedEdits = true;
            return SYNC_PENDING;
        }
        // If native reports a successful sync newer than our last detected local edit, clear local dirty flag.
        if (info.lastSuccessTimeMs > 0 && lastLocalEditWallMs > 0 && info.lastSuccessTimeMs >= lastLocalEditWallMs) {
            hasUnsyncedEdits = false;
        }
        return hasUnsyncedEdits ? SYNC_PENDING : SYNC_OK;
    }

    private static SyncSnapshot buildSnapshot(NativeSyncInfo info, boolean online) {
        int state = syncState;
        String headline;
        String detail;
        String pillText;
        boolean canSync = !info.isLocal && !info.isReadOnly && !info.isLocked && state != SYNC_ACTIVE;

        if (state == SYNC_ACTIVE) {
            headline = "Syncing…";
            detail = lastSyncOutcomeMessage != null
                ? lastSyncOutcomeMessage
                : "Saving local edits and syncing with OneDrive…";
            pillText = "Syncing…";
        } else if (state == SYNC_LOCAL) {
            headline = "Local notebook";
            detail = "This notebook is stored locally on this device and isn't connected to OneDrive.";
            pillText = "Local notebook";
        } else if (state == SYNC_READ_ONLY) {
            headline = info.isLocked ? "Section locked" : "Read-only";
            detail = info.isLocked
                ? "This section is password-locked. Unlock it to edit or sync changes."
                : "This section is read-only, so changes can't be synced to OneDrive.";
            pillText = headline;
        } else if (state == SYNC_CONFLICT) {
            headline = "Sync conflict";
            detail = "This page has conflicting edits from another device. Open Details or tap Retry Sync to reconcile.";
            pillText = "Sync conflict · Tap for details";
        } else if (state == SYNC_OFFLINE) {
            headline = "Offline";
            detail = lastSyncOutcomeMessage != null
                ? lastSyncOutcomeMessage
                : "No internet connection. Your edits are saved on this device and will upload when you reconnect.";
            pillText = "Offline · Saved locally";
        } else if (state == SYNC_ERROR) {
            headline = "Sync error";
            detail = bestErrorExplanation(info);
            pillText = shortErrorPillText(info);
        } else if (state == SYNC_PENDING) {
            headline = "Uncommitted changes";
            if (lastSyncOutcomeMessage != null) {
                detail = lastSyncOutcomeMessage;
            } else if ("SS_NeverSynced".equals(info.secState)) {
                detail = "This section has never been synced to OneDrive yet. Tap Sync Now to upload.";
            } else {
                detail = "You have uncommitted local edits waiting to upload to OneDrive. Tap Sync Now to sync immediately.";
            }
            pillText = "Uncommitted changes · Sync";
        } else {
            headline = justSyncedBanner ? "Synced just now" : "Synced";
            if (lastSyncOutcomeMessage != null) {
                detail = lastSyncOutcomeMessage;
            } else if (!online) {
                detail = "Up to date before going offline.";
            } else {
                detail = "All changes on this page are saved to OneDrive.";
            }
            pillText = "Synced";
        }

        String location = null;
        if (info.notebookName != null && info.sectionName != null) {
            location = info.notebookName + " · " + info.sectionName;
        } else if (info.notebookName != null) {
            location = info.notebookName;
        } else if (info.sectionName != null) {
            location = info.sectionName;
        }

        String lastSynced = null;
        if (info.lastSuccessTimeMs > 0) {
            lastSynced = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(info.lastSuccessTimeMs));
        } else if (nativeLastSyncTimeText != null && !nativeLastSyncTimeText.isEmpty()) {
            lastSynced = nativeLastSyncTimeText;
        }

        boolean hasNativeErr = info.showSyncError || info.lastSyncErrorCode != 0
            || !nativeSyncErrorLines.isEmpty() || info.hasMergeConflict;
        return new SyncSnapshot(state, headline, detail, pillText, location, lastSynced, info.notebookObjectId, canSync, hasNativeErr);
    }

    private static String shortErrorPillText(NativeSyncInfo info) {
        String raw = null;
        if (!nativeSyncErrorLines.isEmpty()) {
            raw = nativeSyncErrorLines.get(0);
        } else if (lastSyncOutcomeMessage != null && !lastSyncOutcomeMessage.isEmpty()) {
            raw = lastSyncOutcomeMessage;
        }
        if (raw != null) {
            int nl = raw.indexOf('\n');
            if (nl > 0) raw = raw.substring(0, nl);
            raw = raw.trim();
            if (raw.length() > 42) {
                raw = raw.substring(0, 41).trim() + "…";
            }
            if (!raw.isEmpty()) {
                return "Sync error · " + raw;
            }
        }
        if (info.lastSyncErrorCode != 0) {
            return String.format(Locale.US, "Sync error (0x%08X)", info.lastSyncErrorCode & 0xFFFFFFFFL);
        }
        return "Sync error · Tap for details";
    }

    private static String bestErrorExplanation(NativeSyncInfo info) {
        if (!nativeSyncErrorLines.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            int limit = Math.min(2, nativeSyncErrorLines.size());
            for (int i = 0; i < limit; i++) {
                if (i > 0) sb.append("\n\n");
                sb.append(nativeSyncErrorLines.get(i));
            }
            return sb.toString();
        }
        if (lastSyncOutcomeMessage != null && !lastSyncOutcomeMessage.isEmpty()) {
            return lastSyncOutcomeMessage;
        }
        if (info.lastSyncErrorCode != 0) {
            return String.format(Locale.US,
                "OneNote reported sync error 0x%08X (%s). Tap Details for more info or Retry Sync.",
                info.lastSyncErrorCode & 0xFFFFFFFFL,
                friendlySyncState(info.secState, info.nbState));
        }
        return "OneNote reported a sync problem (" + friendlySyncState(info.secState, info.nbState) + "). Tap Details or Retry Sync.";
    }

    private static String formatErrorEntry(String title, String msg) {
        String t = title != null ? title.trim() : "";
        String m = msg != null ? msg.trim() : "";
        if (!t.isEmpty() && !m.isEmpty()) {
            return t.equals(m) ? t : (t + ": " + m);
        }
        if (!m.isEmpty()) return m;
        if (!t.isEmpty()) return t;
        return null;
    }

    private static String friendlySyncState(String secState, String nbState) {
        String s = secState != null ? secState : nbState;
        if (s == null) return "unknown";
        switch (s) {
            case "SS_InSync": return "in sync";
            case "SS_Syncing": return "syncing";
            case "SS_WaitingToSync": return "waiting to sync";
            case "SS_OutOfSync": return "out of sync";
            case "SS_Offline": return "offline";
            case "SS_NeverSynced": return "never synced";
            default: return s;
        }
    }

    private static void requestNativeSyncErrors(NativeSyncInfo info) {
        if (info != null && info.notebook != null) {
            tryInvokeVoid(info.notebook, "refreshSyncErrors");
        }
    }

    private static NativeSyncInfo queryNativeSyncInfo() {
        NativeSyncInfo info = new NativeSyncInfo();
        try {
            ClassLoader cl = appClassLoader(activePageViewModel.get());
            Class<?> hostCls = Class.forName("com.microsoft.office.onenote.ui.ONMUIAppModelHost", false, cl);
            Object host = hostCls.getMethod("getInstance").invoke(null);
            if (host == null) return info;
            Object appModel = invokeObj(host, "getAppModel");
            if (appModel == null) return info;
            Object model = invokeObj(appModel, "getModel");
            if (model == null) return info;

            Object editRoot = getEditRoot(model);
            if (editRoot == null) return info;
            info.editRoot = editRoot;

            String nbId = invokeString(editRoot, "getActiveNotebookGOID");
            if (nbId != null && !nbId.isEmpty()) {
                info.notebook = invokeObjWithString(editRoot, "findNotebookByObjectId", nbId);
            }
            if (info.notebook == null) {
                long idx = invokeLong(editRoot, "getActiveNotebookIndex", -1L);
                if (idx >= 0) {
                    info.notebook = editRoot.getClass().getMethod("getNotebook", long.class).invoke(editRoot, idx);
                }
            }

            String secId = invokeString(editRoot, "getActiveSectionGOID");
            if (secId != null && !secId.isEmpty()) {
                info.section = invokeObjWithString(editRoot, "findSectionByObjectId", secId);
            }
            if (info.section == null && info.notebook != null) {
                info.section = tryInvokeObj(info.notebook, "getActiveSection");
            }

            String pageId = invokeString(editRoot, "getActivePageGOID");
            if (pageId != null && !pageId.isEmpty()) {
                info.page = invokeObjWithString(editRoot, "findPageByObjectId", pageId);
            }

            if (info.notebook == null && info.section != null) {
                info.notebook = tryInvokeObj(info.section, "getParentNotebook");
            }

            if (info.notebook != null) {
                info.notebookName = invokeString(info.notebook, "getDisplayName");
                info.notebookObjectId = invokeString(info.notebook, "getObjectId");
                info.nbState = enumName(tryInvokeObj(info.notebook, "getSyncState"));
                info.hasUnsyncChanges = invokeBool(info.notebook, "hasUnsyncChanges", false);
                info.showSyncError |= invokeBool(info.notebook, "showSyncErrorIcon", false);
                info.showSyncing |= invokeBool(info.notebook, "showSyncingIcon", false);
                info.showSyncing |= invokeBool(info.notebook, "isFullSyncInProgress", false);
                info.lastSyncErrorCode = invokeLong(info.notebook, "getLastSyncError", 0L);
                info.isLocal = invokeBool(info.notebook, "isLocal", false);
                info.isReadOnly |= invokeBool(info.notebook, "isReadOnly", false);
            }

            if (info.section != null) {
                info.sectionName = invokeString(info.section, "getDisplayName");
                info.secState = enumName(tryInvokeObj(info.section, "getSyncState"));
                info.showSyncError |= invokeBool(info.section, "showSyncErrorIcon", false);
                info.showSyncing |= invokeBool(info.section, "showSyncingIcon", false);
                long secErr = invokeLong(info.section, "getLastSyncError", 0L);
                if (secErr != 0L) info.lastSyncErrorCode = secErr;
                info.isReadOnly |= invokeBool(info.section, "isReadOnly", false);
                boolean pwdProtected = invokeBool(info.section, "isPasswordProtected", false);
                if (pwdProtected && !invokeBool(info.section, "isUnlocked", true)) {
                    info.isLocked = true;
                }
                Object cal = tryInvokeObj(info.section, "getLastSuccessSyncTime");
                if (cal instanceof Calendar) {
                    long ms = ((Calendar) cal).getTimeInMillis();
                    // Guard against epoch/uninitialized native calendars (year < 2005).
                    if (ms > 1104537600000L) {
                        info.lastSuccessTimeMs = ms;
                    }
                }
            }

            if (info.page != null) {
                info.hasMergeConflict = invokeBool(info.page, "hasMergeConflict", false);
                info.isReadOnly |= invokeBool(info.page, "isParentReadOnly", false);
            }
        } catch (Throwable t) {
            Log.w(TAG, "queryNativeSyncInfo failed", t);
        }
        return info;
    }

    private static Object getEditRoot(Object model) {
        try {
            Method m = cachedEditRootMethod;
            if (m == null || !m.getDeclaringClass().isInstance(model)) {
                for (Method cand : model.getClass().getMethods()) {
                    if (cand.getParameterCount() != 0) continue;
                    Class<?> ret = cand.getReturnType();
                    if (ret.isPrimitive() || ret == Object.class || ret == String.class) continue;
                    try {
                        ret.getMethod("getActiveNotebookGOID");
                        cachedEditRootMethod = cand;
                        m = cand;
                        break;
                    } catch (NoSuchMethodException ignored) {}
                }
            }
            return m != null ? m.invoke(model) : null;
        } catch (Throwable t) {
            Log.w(TAG, "getEditRoot failed", t);
            return null;
        }
    }

    private static boolean isNetworkConnected(Context context) {
        Context ctx = context != null ? context : BetterSettings.appContext();
        if (ctx == null) return true;
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            Network active = cm.getActiveNetwork();
            if (active == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Throwable t) {
            return true;
        }
    }

    private static String enumName(Object obj) {
        return obj instanceof Enum ? ((Enum<?>) obj).name() : null;
    }

    private static boolean tryInvokeVoid(Object target, String name) {
        try {
            target.getClass().getMethod(name).invoke(target);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static Object tryInvokeObj(Object target, String name) {
        try {
            return target.getClass().getMethod(name).invoke(target);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object invokeObjWithString(Object target, String name, String arg) {
        try {
            return target.getClass().getMethod(name, String.class).invoke(target, arg);
        } catch (Throwable t) {
            return null;
        }
    }

    private static long invokeLong(Object target, String name, long fallback) {
        try {
            Object v = target.getClass().getMethod(name).invoke(target);
            return v instanceof Long ? (Long) v : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    public static boolean insertImage(String filePath) {
        if (filePath == null || filePath.isEmpty()) return false;
        Object vm = activePageViewModel.get();
        if (vm == null) return false;
        try {
            vm.getClass().getMethod("insertImage", String.class).invoke(vm, filePath);
            onLocalEdit();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "insertImage failed", t);
            return false;
        }
    }

    public static boolean insertDateTime() {
        InputConnection ic = activeInputConnection.get();
        if (ic == null) return false;
        try {
            String formatted = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(new Date());
            return ic.commitText(formatted + " ", 1);
        } catch (Throwable t) {
            Log.w(TAG, "insertDateTime failed", t);
            return false;
        }
    }

    private static void callEditVoid(String methodName) {
        onLocalEdit();
        callVoid(methodName);
    }

    private static void callVoid(String methodName) {
        Object vm = activePageViewModel.get();
        if (vm == null) return;
        try {
            Method m = vm.getClass().getMethod(methodName);
            m.invoke(vm);
        } catch (Throwable t) {
            Log.w(TAG, methodName + " failed", t);
        }
    }

    private static Object invokeObj(Object target, String name) throws Exception {
        return target.getClass().getMethod(name).invoke(target);
    }

    private static String invokeString(Object target, String name) {
        try {
            Object v = target.getClass().getMethod(name).invoke(target);
            return v instanceof String ? (String) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static int invokeInt(Object target, String name, int fallback) {
        try {
            Object v = target.getClass().getMethod(name).invoke(target);
            return v instanceof Integer ? (Integer) v : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static boolean invokeBool(Object target, String name, boolean fallback) {
        try {
            Object v = target.getClass().getMethod(name).invoke(target);
            return v instanceof Boolean ? (Boolean) v : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }
}
