package dev.betteronenote.extension;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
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
    private static volatile long ignoreUndoDirtyUntilMs = 0L;

    private static final CopyOnWriteArrayList<FormatListener> listeners = new CopyOnWriteArrayList<>();
    private static final CopyOnWriteArrayList<SyncListener> syncListeners = new CopyOnWriteArrayList<>();
    private static final CopyOnWriteArrayList<FontListListener> fontListListeners = new CopyOnWriteArrayList<>();

    private static final Runnable SYNC_FALLBACK_SETTLE = () -> {
        if (syncState == SYNC_ACTIVE) {
            setSyncState(hasUnsyncedEdits ? SYNC_PENDING : SYNC_OK);
        }
    };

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
        }
    }

    // Hooked from ONMUIAppModelHost.onNotebookSyncStarted / onNotebookSyncCompleted / onSyncErrorDataAvailable / onDirtySave
    public static void onSyncStarted() {
        MAIN.removeCallbacks(SYNC_FALLBACK_SETTLE);
        dirtyDuringSync = false;
        setSyncState(SYNC_ACTIVE);
    }

    public static void onSyncCompleted() {
        MAIN.removeCallbacks(SYNC_FALLBACK_SETTLE);
        if (dirtyDuringSync) {
            hasUnsyncedEdits = true;
            setSyncState(SYNC_PENDING);
        } else {
            hasUnsyncedEdits = false;
            setSyncState(SYNC_OK);
        }
    }

    public static void onSyncError() {
        MAIN.removeCallbacks(SYNC_FALLBACK_SETTLE);
        setSyncState(SYNC_ERROR);
    }

    public static void onDirtySave() {
        onLocalEdit();
    }

    public static void onLocalEdit() {
        hasUnsyncedEdits = true;
        if (syncState == SYNC_ACTIVE) {
            dirtyDuringSync = true;
        } else if (syncState != SYNC_ERROR) {
            setSyncState(SYNC_PENDING);
        }
    }

    public static void onKeyEdit(KeyEvent event) {
        if (event == null || event.getAction() != KeyEvent.ACTION_DOWN) return;
        int code = event.getKeyCode();
        // Ignore pure navigation / modifier / system keys
        if (KeyEvent.isModifierKey(code)
            || code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN
            || code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT
            || code == KeyEvent.KEYCODE_MOVE_HOME || code == KeyEvent.KEYCODE_MOVE_END
            || code == KeyEvent.KEYCODE_PAGE_UP || code == KeyEvent.KEYCODE_PAGE_DOWN
            || code == KeyEvent.KEYCODE_ESCAPE || code == KeyEvent.KEYCODE_BACK) {
            return;
        }
        onLocalEdit();
    }

    // Hooked from ONMPageViewCallbacks.onBeforePageChange / onAfterPageChange
    public static void onPageTransition() {
        ignoreUndoDirtyUntilMs = android.os.SystemClock.uptimeMillis() + 600L;
    }

    // Hooked from ONMPageViewCallbacks.onUndoRedoActionAvailabilityChanged(boolean canUndo, boolean canRedo)
    public static void onUndoRedoChanged(boolean canUndo, boolean canRedo) {
        if (!canUndo) return;
        if (android.os.SystemClock.uptimeMillis() < ignoreUndoDirtyUntilMs) return;
        onDirtySave();
    }

    private static void setSyncState(int next) {
        if (syncState == next) return;
        syncState = next;
        MAIN.post(() -> {
            for (SyncListener l : syncListeners) {
                try {
                    l.onSyncStateChanged(next);
                } catch (Throwable ignored) {}
            }
        });
    }

    // Hooked at start of ONMAirspacePageHostWindow's pre-IME shortcut handler (r(KeyEvent))
    public static boolean handleKeyboardShortcut(KeyEvent event) {
        if (event == null || !event.isCtrlPressed() || event.isAltPressed()) return false;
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
        setSyncState(SYNC_ACTIVE);
        MAIN.removeCallbacks(SYNC_FALLBACK_SETTLE);
        MAIN.postDelayed(SYNC_FALLBACK_SETTLE, 4000L);
        callVoid("triggerManualSync");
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
