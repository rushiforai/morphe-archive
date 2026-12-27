package dev.jason.gboardpatches.extension.clipboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowFloatingPanelRuntime;

/**
 * Clipboard history search backed by Gboard's own {@code EditTextOnKeyboard}.
 *
 * <p>Tapping Search in the clipboard header closes the clipboard panel to restore Gboard's full,
 * real keyboard, shows a search bar and scrollable results sheet pinned directly above it, and
 * switches Gboard's active InputConnection provider to the sheet's {@code EditTextOnKeyboard}
 * (the same mechanism Gboard's own {@code EditableKeyboard} / {@code SearchKeyboard} uses).
 * That gives native Bangla phonetic composing, English swipe typing, autocorrect, voice input,
 * cursor editing, paste, key popups, haptics, and hold-backspace without touching the host app's
 * field. Tapping a result restores the host app's InputConnection and commits directly into it.</p>
 */
public final class GboardClipboardInlineSearch {
    public static final String OVERLAY_TAG = "gboard_clipboard_inline_search";
    static final String EDIT_TEXT_ON_KEYBOARD_CLASS =
            "com.google.android.libraries.inputmethod.widgets.EditTextOnKeyboard";
    private static final String LOG_TAG = "GboardClipboardSearch";
    private static final int MAX_ROWS = 80, MAX_LOADED = 300;
    private static final long REATTACH_CHECK_DELAY_MS = 140L;
    private static final String SEARCH_FIELD_NAME = "clipboard_search";

    private static final int[] TMP_OVERLAY_LOC = new int[2], TMP_DECOR_LOC = new int[2];
    private static volatile InlineSearch activeSearch;
    private static volatile InputTargetBridge testBridge;

    private GboardClipboardInlineSearch() { }

    /** Seam for JVM/Robolectric tests without Gboard's obfuscated {@code phr}/{@code pdb} classes. */
    interface InputTargetBridge {
        boolean attach(Object service, Object provider);
        boolean shouldReattach(Object service, Object provider);
        void detachIfOwned(Object service, Object provider);
        InputConnection hostInputConnection(Object service, Object ownedProvider);
        InputConnection providerInputConnection(Object provider);
    }

    static void setBridgeForTesting(InputTargetBridge bridge) { testBridge = bridge; }

    private static InputTargetBridge bridge() {
        InputTargetBridge custom = testBridge;
        return custom != null ? custom : GBOARD_BRIDGE;
    }

    public static boolean show(View anchor, View body, ColorStateList textColors) {
        if (anchor == null) return false;
        try {
            View root = anchor.getRootView();
            if (root == null) return false;
            View hideButton = findHideButton(root, anchor);
            View rawInputArea = root.findViewById(android.R.id.inputArea);
            if (hideButton == null || !(rawInputArea instanceof FrameLayout inputArea)) {
                Log.w(LOG_TAG, "clipboard search host unavailable: hideButton=" + (hideButton != null)
                        + " inputArea=" + (rawInputArea != null ? rawInputArea.getClass().getName() : "null"));
                return false;
            }
            Context context = anchor.getContext();
            View keyboardHolder = findViewByResourceName(root, context, "keyboard_holder");
            InputMethodService service = resolveInputMethodService(context);
            dismiss(null);
            InlineSearch search = new InlineSearch(context, inputArea, keyboardHolder, service, textColors, bridge());
            if (!search.attach()) return false;
            activeSearch = search;
            // Exit clipboard mode so Gboard's normal full-size keyboard is visible beneath the sheet.
            hideButton.post(hideButton::performClick);
            // Switch Gboard's InputConnection target to EditTextOnKeyboard after clipboard closes.
            search.scheduleAttachInputTarget();
            Log.i(LOG_TAG, "clipboard search shown above keyboard");
            return true;
        } catch (Throwable failure) {
            Log.w(LOG_TAG, "clipboard search failed", failure);
            dismiss(null);
            return false;
        }
    }

    public static boolean isShowing(View anchor) {
        InlineSearch search = activeSearch;
        return search != null && search.alive && search.overlay != null && search.overlay.getParent() != null;
    }

    /**
     * Top Y coordinate of the active search sheet relative to {@code decor}, or {@code -1} when
     * no search sheet is visible. Used by {@code onComputeInsets} so touches on the sheet above
     * the keyboard are routed to the IME instead of falling through to the host app.
     */
    public static int getOverlayTopInDecor(View decor) {
        InlineSearch search = activeSearch;
        if (search == null || !search.alive) return -1;
        View ov = search.overlay;
        if (ov == null || ov.getParent() == null || ov.getVisibility() != View.VISIBLE) return -1;
        int h = ov.getHeight() > 0 ? ov.getHeight() : ov.getMeasuredHeight();
        if (h <= 0) return -1;
        ov.getLocationInWindow(TMP_OVERLAY_LOC);
        int decorTop = 0;
        if (decor != null) {
            decor.getLocationInWindow(TMP_DECOR_LOC);
            decorTop = TMP_DECOR_LOC[1];
        }
        return Math.max(0, TMP_OVERLAY_LOC[1] - decorTop);
    }

    public static void dismiss(View anchor) {
        InlineSearch search = activeSearch;
        activeSearch = null;
        if (search != null) search.close();
    }

    /** Dismisses any active search from a lifecycle callback (safe from any thread). */
    public static void dismissActive() {
        InlineSearch search = activeSearch;
        if (search == null) return;
        if (Looper.myLooper() == Looper.getMainLooper()) dismiss(null);
        else new Handler(Looper.getMainLooper()).post(() -> dismiss(null));
    }

    static List<String> filterEntries(List<String> entries, String query, int limit) {
        List<String> matches = new ArrayList<>();
        if (entries == null) return matches;
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        int max = limit <= 0 ? Integer.MAX_VALUE : limit;
        for (String entry : entries) {
            if (entry == null || entry.trim().isEmpty()) continue;
            if (!needle.isEmpty() && !entry.toLowerCase(Locale.ROOT).contains(needle)) continue;
            matches.add(entry);
            if (matches.size() >= max) break;
        }
        return matches;
    }

    private static String preview(String text) {
        String flat = text.replace('\n', ' ').replace('\r', ' ').trim();
        return flat.length() <= 180 ? flat : flat.substring(0, 180) + "\u2026";
    }

    /** Instantiates Gboard's EditTextOnKeyboard when available, falling back to plain EditText in tests. */
    static EditText createSearchInput(Context context) {
        try {
            ClassLoader loader = context.getClassLoader();
            if (loader != null) {
                Class<?> cls = Class.forName(EDIT_TEXT_ON_KEYBOARD_CLASS, false, loader);
                if (EditText.class.isAssignableFrom(cls)) {
                    Object instance;
                    try {
                        Constructor<?> ctor = cls.getConstructor(Context.class);
                        instance = ctor.newInstance(context);
                    } catch (NoSuchMethodException ignored) {
                        Constructor<?> ctor = cls.getConstructor(Context.class, AttributeSet.class);
                        instance = ctor.newInstance(context, null);
                    }
                    EditText edit = (EditText) instance;
                    configureEditTextOnKeyboard(edit);
                    return edit;
                }
            }
        } catch (Throwable failure) {
            Log.w(LOG_TAG, "EditTextOnKeyboard unavailable; using plain EditText fallback", failure);
        }
        return new EditText(context);
    }

    private static void configureEditTextOnKeyboard(EditText edit) {
        try {
            Method disallow = GboardReflect.findMethod(edit.getClass(), "i", String[].class);
            if (disallow != null) disallow.invoke(edit, (Object) new String[]{"disallowEmojiSwitchKey"});
        } catch (Throwable ignored) { }
        try {
            Method getInfo = GboardReflect.findMethod(edit.getClass(), "getCurrentInputEditorInfo");
            Object info = getInfo != null ? getInfo.invoke(edit) : null;
            if (info instanceof EditorInfo editorInfo) editorInfo.fieldName = SEARCH_FIELD_NAME;
        } catch (Throwable ignored) { }
    }

    static boolean isGboardInputTarget(Object candidate) {
        if (candidate == null) return false;
        try {
            Class<?> cls = candidate.getClass();
            Method method = GboardReflect.findMethod(cls, "ab", pdbClass(cls.getClassLoader()), boolean.class);
            return method != null;
        } catch (Throwable ignored) { return false; }
    }

    private static Class<?> pdbClass(ClassLoader loader) throws ClassNotFoundException {
        return Class.forName("pdb", false, loader);
    }

    /** Commits {@code text} into the host field, copying to clipboard with a toast only as fallback. */
    static boolean commitToHost(Context context, InputMethodService service, Object ownedProvider,
                                InputTargetBridge inputBridge, String text) {
        InputConnection hostIc = null;
        InputConnection ownIc = null;
        try { ownIc = inputBridge.providerInputConnection(ownedProvider); } catch (Throwable ignored) { }
        try { hostIc = inputBridge.hostInputConnection(service, ownedProvider); } catch (Throwable ignored) { }
        try { inputBridge.detachIfOwned(service, ownedProvider); } catch (Throwable ignored) { }
        if (hostIc == null && service != null) {
            try {
                InputConnection current = service.getCurrentInputConnection();
                if (current != null && current != ownIc) hostIc = current;
            } catch (Throwable ignored) { }
        }
        if (hostIc != null && hostIc != ownIc) {
            try {
                hostIc.finishComposingText();
                if (hostIc.commitText(text, 1)) return true;
            } catch (Throwable failure) {
                Log.w(LOG_TAG, "direct paste into host InputConnection failed", failure);
            }
        }
        try {
            ClipboardManager manager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            String label = GboardSettingsText.get(context, R.string.gboard_clipboard_search_title);
            if (manager != null) manager.setPrimaryClip(ClipData.newPlainText(label, text));
            Toast.makeText(context, GboardSettingsText.get(context, R.string.gboard_clipboard_search_copied),
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) { }
        return false;
    }

    /**
     * Bridges to Gboard 18.5.4's InputConnection-provider switcher on {@code Lphr;} (superclass of
     * {@code GoogleInputMethodService}):
     * <ul>
     *   <li>{@code phr.ab(pdb, boolean reset)} switches active input wrapper to {@code phr.s} (internal)
     *       or back to {@code phr.q} (host app) when passed {@code null}.</li>
     *   <li>{@code phr.s.i} holds the currently attached internal {@code pdb} provider so we never
     *       clobber Gboard's own Emoji/Sticker/Translate search session.</li>
     *   <li>{@code phr.q.d()} always returns the real host app's {@code InputConnection}.</li>
     * </ul>
     */
    private static final InputTargetBridge GBOARD_BRIDGE = new InputTargetBridge() {
        private volatile Class<?> cachedServiceClass;
        private volatile Method cachedUpdateMethod;
        private volatile Field cachedHostWrapperField, cachedSecondaryWrapperField, cachedActiveWrapperField;
        private volatile Field cachedProviderField;
        private volatile Method cachedWrapperIcMethod;

        private boolean ensureResolved(Object service) {
            if (service == null) return false;
            Class<?> cls = service.getClass();
            if (cachedServiceClass == cls && cachedUpdateMethod != null) return true;
            try {
                ClassLoader loader = cls.getClassLoader();
                Class<?> pdb = pdbClass(loader);
                Method update = GboardReflect.findMethod(cls, "ab", pdb, boolean.class);
                Field host = GboardReflect.findField(cls, "q");
                Field secondary = GboardReflect.findField(cls, "s");
                Field active = GboardReflect.findField(cls, "u");
                if (update == null || host == null || secondary == null || active == null) {
                    Log.w(LOG_TAG, "Gboard phr InputConnection switcher not found on " + cls.getName());
                    return false;
                }
                Field provider = GboardReflect.findField(secondary.getType(), "i");
                Method wrapperIc = GboardReflect.findMethod(host.getType(), "d");
                update.setAccessible(true);
                host.setAccessible(true);
                secondary.setAccessible(true);
                active.setAccessible(true);
                if (provider != null) provider.setAccessible(true);
                if (wrapperIc != null) wrapperIc.setAccessible(true);
                cachedUpdateMethod = update;
                cachedHostWrapperField = host;
                cachedSecondaryWrapperField = secondary;
                cachedActiveWrapperField = active;
                cachedProviderField = provider;
                cachedWrapperIcMethod = wrapperIc;
                cachedServiceClass = cls;
                return true;
            } catch (Throwable failure) {
                Log.w(LOG_TAG, "Failed to resolve Gboard phr InputConnection switcher", failure);
                return false;
            }
        }

        private Object secondaryProvider(Object service) {
            try {
                Object secondary = cachedSecondaryWrapperField.get(service);
                return (secondary != null && cachedProviderField != null)
                        ? cachedProviderField.get(secondary) : null;
            } catch (Throwable ignored) { return null; }
        }

        @Override public boolean attach(Object service, Object provider) {
            if (service == null || provider == null || !ensureResolved(service)) return false;
            try {
                Class<?> pdb = pdbClass(service.getClass().getClassLoader());
                if (!pdb.isInstance(provider)) return false;
                cachedUpdateMethod.invoke(service, provider, Boolean.FALSE);
                Log.i(LOG_TAG, "attached EditTextOnKeyboard as active InputConnection provider");
                return true;
            } catch (Throwable failure) {
                Log.w(LOG_TAG, "failed to attach EditTextOnKeyboard provider", failure);
                return false;
            }
        }

        @Override public boolean shouldReattach(Object service, Object provider) {
            if (service == null || provider == null || !ensureResolved(service)) return false;
            try {
                Object currentProvider = secondaryProvider(service);
                if (currentProvider == provider) {
                    Object active = cachedActiveWrapperField.get(service);
                    Object secondary = cachedSecondaryWrapperField.get(service);
                    return active != secondary;
                }
                // Only reattach if clipboard dismissal cleared the slot back to the host wrapper;
                // never steal focus from another Gboard editable keyboard (e.g. Emoji Search).
                if (currentProvider != null) return false;
                Object active = cachedActiveWrapperField.get(service);
                Object host = cachedHostWrapperField.get(service);
                return active == host;
            } catch (Throwable ignored) { return false; }
        }

        @Override public void detachIfOwned(Object service, Object provider) {
            if (service == null || provider == null || !ensureResolved(service)) return;
            try {
                Object currentProvider = secondaryProvider(service);
                if (currentProvider != null && currentProvider != provider) return;
                Object active = cachedActiveWrapperField.get(service);
                Object secondary = cachedSecondaryWrapperField.get(service);
                if (currentProvider == provider || active == secondary) {
                    cachedUpdateMethod.invoke(service, null, Boolean.FALSE);
                    Log.i(LOG_TAG, "restored host InputConnection provider");
                }
            } catch (Throwable failure) {
                Log.w(LOG_TAG, "failed to restore host InputConnection provider", failure);
            }
        }

        @Override public InputConnection hostInputConnection(Object service, Object ownedProvider) {
            if (service == null || !ensureResolved(service)) return null;
            try {
                Object hostWrapper = cachedHostWrapperField.get(service);
                if (hostWrapper != null && cachedWrapperIcMethod != null) {
                    Object ic = cachedWrapperIcMethod.invoke(hostWrapper);
                    if (ic instanceof InputConnection conn) return conn;
                }
            } catch (Throwable ignored) { }
            return null;
        }

        @Override public InputConnection providerInputConnection(Object provider) {
            if (provider == null) return null;
            try {
                Method m = GboardReflect.findMethod(provider.getClass(), "getCurrentInputConnection");
                Object ic = m != null ? m.invoke(provider) : null;
                return ic instanceof InputConnection conn ? conn : null;
            } catch (Throwable ignored) { return null; }
        }
    };

    static View findHideButton(View root, View anchor) {
        Context context = anchor.getContext();
        View byId = findViewByResourceName(root, context, "key_pos_clipboard_back_to_prime");
        if (byId != null) return byId;
        if (anchor instanceof ViewGroup header) {
            for (int i = 0; i < header.getChildCount(); i++) {
                View child = header.getChildAt(i);
                if (child.isClickable()) return child;
            }
            View found = firstClickable(header);
            if (found != null) return found;
        }
        return null;
    }

    private static View firstClickable(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.isClickable()) return child;
            if (child instanceof ViewGroup nested) {
                View found = firstClickable(nested);
                if (found != null) return found;
            }
        }
        return null;
    }

    static View findViewByResourceName(View root, Context context, String name) {
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static InputMethodService resolveInputMethodService(Context context) {
        Context current = context;
        for (int depth = 0; depth < 16 && current != null; depth++) {
            if (current instanceof InputMethodService service) return service;
            if (!(current instanceof ContextWrapper wrapper)) break;
            Context base = wrapper.getBaseContext();
            if (base == current) break;
            current = base;
        }
        try { return GboardTopRowFloatingPanelRuntime.activeInputMethodService(); }
        catch (Throwable ignored) { return null; }
    }

    /** Kept for the header tests: the panel shared by the header row and the clip list. */
    static ViewGroup findPanelContainer(View anchor, View body) {
        if (anchor == null || body == null) return anchor instanceof ViewGroup g ? g : null;
        Set<View> headerAncestors = Collections.newSetFromMap(new IdentityHashMap<>());
        for (View current = anchor; current != null; current = current.getParent() instanceof View parent ? parent : null) {
            headerAncestors.add(current);
        }
        for (View current = body; current != null; current = current.getParent() instanceof View parent ? parent : null) {
            if (!headerAncestors.contains(current)) continue;
            if (current instanceof ViewGroup group) return group;
            return current.getParent() instanceof ViewGroup parentGroup ? parentGroup : null;
        }
        return anchor instanceof ViewGroup g ? g : null;
    }

    private static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static int luminance(int color) {
        return (int) (0.299f * Color.red(color) + 0.587f * Color.green(color) + 0.114f * Color.blue(color));
    }

    private static final class InlineSearch {
        private final Context context;
        private final ViewGroup host;
        private final View keyboardHolder;
        private final InputMethodService service;
        private final ColorStateList textColors;
        private final InputTargetBridge bridge;
        private final List<String> all = new ArrayList<>();
        private final Handler main = new Handler(Looper.getMainLooper());
        private FrameLayout overlay;
        private EditText searchInput;
        private TextView clearButton, emptyView;
        private MaxHeightScrollView resultsScroll;
        private LinearLayout resultsView;
        private boolean loaded, alive = true, providerAttached;
        private int foreground = Color.WHITE;
        private int dividerColor = 0x22FFFFFF;
        private String hintText = "";

        private final View.OnLayoutChangeListener layoutListener =
                (v, l, t, r, b, ol, ot, or, ob) -> updateBottomMargin();

        private final TextWatcher queryWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (!alive) return;
                String text = s == null ? "" : s.toString();
                if (clearButton != null) clearButton.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
                if (searchInput != null) {
                    searchInput.setContentDescription(text.isEmpty() ? hintText : text);
                }
                render(text);
            }
        };

        private final Runnable attachRunnable = this::runAttach;
        private final Runnable reattachCheckRunnable = this::runReattachCheck;

        private void runAttach() {
            if (!alive || searchInput == null) return;
            updateBottomMargin();
            try {
                searchInput.setActivated(true);
                searchInput.requestFocus();
            } catch (Throwable ignored) { }
            if (service != null) {
                providerAttached = bridge.attach(service, searchInput) || providerAttached;
            }
        }

        private void runReattachCheck() {
            if (!alive || searchInput == null || service == null) return;
            updateBottomMargin();
            if (bridge.shouldReattach(service, searchInput)) {
                providerAttached = bridge.attach(service, searchInput) || providerAttached;
            }
        }

        InlineSearch(Context context, ViewGroup host, View keyboardHolder, InputMethodService service,
                     ColorStateList textColors, InputTargetBridge bridge) {
            this.context = context;
            this.host = host;
            this.keyboardHolder = keyboardHolder;
            this.service = service;
            this.textColors = textColors;
            this.bridge = bridge;
        }

        boolean attach() {
            foreground = textColors != null ? textColors.getDefaultColor() : 0xFFFFFFFF;
            boolean dark = luminance(foreground) > 150;
            int background = dark ? 0xFF1F2125 : 0xFFF5F6F8;
            int pillBg = dark ? 0xFF2D3036 : 0xFFFFFFFF;
            int border = dark ? 0x33FFFFFF : 0x1F000000;
            dividerColor = dark ? 0x1AFFFFFF : 0x14000000;
            int hintColor = dark ? 0x99FFFFFF : 0x8A000000;
            hintText = GboardSettingsText.get(context, R.string.gboard_clipboard_search_hint);

            int pad = dp(context, 10), gap = dp(context, 8);
            overlay = new FrameLayout(context);
            overlay.setTag(OVERLAY_TAG);
            GradientDrawable sheetBg = new GradientDrawable();
            sheetBg.setColor(background);
            sheetBg.setStroke(Math.max(1, dp(context, 0.75f)), border);
            float corner = dp(context, 16);
            sheetBg.setCornerRadii(new float[]{corner, corner, corner, corner, 0f, 0f, 0f, 0f});
            overlay.setBackground(sheetBg);
            overlay.setElevation(dp(context, 12));
            overlay.setClickable(true);
            overlay.setContentDescription(GboardSettingsText.get(context, R.string.gboard_clipboard_search_title));

            LinearLayout panel = new LinearLayout(context);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setPadding(pad, pad, pad, dp(context, 6));
            overlay.addView(panel, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout searchRow = new LinearLayout(context);
            searchRow.setOrientation(LinearLayout.HORIZONTAL);
            searchRow.setGravity(Gravity.CENTER_VERTICAL);
            panel.addView(searchRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout queryBox = new LinearLayout(context);
            queryBox.setOrientation(LinearLayout.HORIZONTAL);
            queryBox.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable fieldBackground = new GradientDrawable();
            fieldBackground.setCornerRadius(dp(context, 22));
            fieldBackground.setColor(pillBg);
            fieldBackground.setStroke(Math.max(1, dp(context, 0.75f)), border);
            queryBox.setBackground(fieldBackground);
            queryBox.setMinimumHeight(dp(context, 44));
            queryBox.setPadding(dp(context, 14), 0, dp(context, 6), 0);
            searchRow.addView(queryBox, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            searchInput = createSearchInput(context);
            searchInput.setSingleLine(true);
            searchInput.setBackground(null);
            searchInput.setInputType(InputType.TYPE_CLASS_TEXT);
            searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH
                    | EditorInfo.IME_FLAG_NO_EXTRACT_UI
                    | EditorInfo.IME_FLAG_NO_FULLSCREEN);
            searchInput.setHint(hintText);
            searchInput.setContentDescription(hintText);
            searchInput.setTextSize(16f);
            searchInput.setTextColor(foreground);
            searchInput.setHintTextColor(hintColor);
            searchInput.setCursorVisible(true);
            searchInput.setFocusable(true);
            searchInput.setFocusableInTouchMode(true);
            searchInput.setPadding(0, dp(context, 8), dp(context, 4), dp(context, 8));
            searchInput.setGravity(Gravity.CENTER_VERTICAL);
            searchInput.addTextChangedListener(queryWatcher);
            searchInput.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    submitFirst();
                    return true;
                }
                return false;
            });
            searchInput.setOnClickListener(v -> {
                if (alive && service != null && bridge.shouldReattach(service, searchInput)) {
                    providerAttached = bridge.attach(service, searchInput) || providerAttached;
                }
            });
            queryBox.addView(searchInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            clearButton = searchAction("\u232b", "Clear search", foreground);
            clearButton.setTextSize(16f);
            clearButton.setVisibility(View.GONE);
            clearButton.setOnClickListener(v -> {
                if (searchInput != null) searchInput.setText("");
            });
            queryBox.addView(clearButton, new LinearLayout.LayoutParams(dp(context, 36), dp(context, 36)));

            TextView close = searchAction("\u2715", "Close search", foreground);
            close.setOnClickListener(v -> close());
            LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(dp(context, 44), dp(context, 44));
            closeParams.setMarginStart(gap / 2);
            searchRow.addView(close, closeParams);

            emptyView = new TextView(context);
            emptyView.setText(GboardSettingsText.get(context, R.string.gboard_clipboard_search_empty));
            emptyView.setTextSize(14f);
            emptyView.setTextColor(hintColor);
            emptyView.setPadding(dp(context, 12), gap, dp(context, 12), gap);
            emptyView.setVisibility(View.GONE);
            panel.addView(emptyView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            resultsScroll = new MaxHeightScrollView(context, listHeight());
            resultsScroll.setFillViewport(false);
            resultsView = new LinearLayout(context);
            resultsView.setOrientation(LinearLayout.VERTICAL);
            resultsScroll.addView(resultsView, new ScrollView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            panel.addView(resultsScroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout.LayoutParams overlayParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            overlayParams.gravity = Gravity.BOTTOM;
            overlayParams.bottomMargin = computeBottomMargin();
            host.addView(overlay, overlayParams);
            host.requestLayout();
            if (keyboardHolder != null) keyboardHolder.addOnLayoutChangeListener(layoutListener);
            host.addOnLayoutChangeListener(layoutListener);

            loadEntries();
            return overlay.getParent() != null;
        }

        void scheduleAttachInputTarget() {
            if (!alive || overlay == null) return;
            overlay.post(attachRunnable);
            overlay.postDelayed(reattachCheckRunnable, REATTACH_CHECK_DELAY_MS);
        }

        private int listHeight() {
            int available = host.getHeight() > 0 ? host.getHeight() - computeBottomMargin() : dp(context, 320);
            return Math.max(dp(context, 140), Math.min(dp(context, 260), available - dp(context, 72)));
        }

        private TextView searchAction(String label, String description, int fg) {
            TextView button = new TextView(context);
            button.setText(label);
            button.setTextSize(18f);
            button.setTextColor(fg);
            button.setGravity(Gravity.CENTER);
            button.setContentDescription(description);
            TypedArray attrs = context.obtainStyledAttributes(new int[]{android.R.attr.selectableItemBackgroundBorderless});
            try {
                Drawable bg = attrs.getDrawable(0);
                if (bg != null) button.setBackground(bg);
            } finally { attrs.recycle(); }
            return button;
        }

        private int computeBottomMargin() {
            if (keyboardHolder == null || keyboardHolder.getHeight() <= 0 || host.getHeight() <= 0) return 0;
            int[] hostLoc = new int[2], kbLoc = new int[2];
            host.getLocationInWindow(hostLoc);
            keyboardHolder.getLocationInWindow(kbLoc);
            int margin = (hostLoc[1] + host.getHeight()) - kbLoc[1];
            return Math.max(0, Math.min(host.getHeight(), margin));
        }

        private void updateBottomMargin() {
            if (!alive || overlay == null) return;
            ViewGroup.LayoutParams params = overlay.getLayoutParams();
            if (!(params instanceof FrameLayout.LayoutParams lp)) return;
            int margin = computeBottomMargin();
            int nextHeight = listHeight();
            boolean changed = lp.bottomMargin != margin;
            if (changed) {
                lp.bottomMargin = margin;
                overlay.setLayoutParams(lp);
                host.requestLayout();
            }
            if (resultsScroll != null && resultsScroll.maxHeight != nextHeight) {
                resultsScroll.maxHeight = nextHeight;
                resultsScroll.requestLayout();
                host.requestLayout();
            }
        }

        private String currentQuery() {
            Editable text = searchInput != null ? searchInput.getText() : null;
            return text == null ? "" : text.toString();
        }

        private void submitFirst() {
            if (!alive) return;
            List<String> matches = filterEntries(all, currentQuery(), 1);
            if (!matches.isEmpty()) select(matches.get(0));
        }

        private void loadEntries() {
            Context app = context.getApplicationContext();
            ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
                Thread thread = new Thread(r, "GboardClipboardSearch");
                thread.setDaemon(true);
                return thread;
            });
            executor.execute(() -> {
                List<String> entries = GboardClipboardRuntime.searchClipboardEntries(
                        app != null ? app : context, "", MAX_LOADED);
                main.post(() -> {
                    if (!alive) return;
                    all.clear();
                    all.addAll(entries);
                    loaded = true;
                    render(currentQuery());
                });
            });
            executor.shutdown();
        }

        private void render(String query) {
            if (!alive || resultsView == null) return;
            List<String> matches = filterEntries(all, query, MAX_ROWS);
            resultsView.removeAllViews();
            for (int i = 0; i < matches.size(); i++) {
                if (i > 0) {
                    View divider = new View(context);
                    divider.setBackgroundColor(dividerColor);
                    resultsView.addView(divider, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 0.5f))));
                }
                resultsView.addView(buildRow(matches.get(i)));
            }
            if (emptyView != null) {
                emptyView.setVisibility(loaded && matches.isEmpty() ? View.VISIBLE : View.GONE);
            }
            if (resultsScroll != null) resultsScroll.scrollTo(0, 0);
            if (overlay != null) overlay.requestLayout();
            host.requestLayout();
        }

        private View buildRow(String text) {
            int padH = dp(context, 12), padV = dp(context, 10);
            TextView row = new TextView(context);
            String label = preview(text);
            row.setText(label);
            row.setTextSize(15f);
            row.setMaxLines(2);
            row.setEllipsize(TextUtils.TruncateAt.END);
            row.setPadding(padH, padV, padH, padV);
            row.setMinHeight(dp(context, 46));
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setContentDescription(label);
            row.setTextColor(foreground);
            TypedArray attrs = context.obtainStyledAttributes(new int[]{android.R.attr.selectableItemBackground});
            Drawable background = null;
            try { background = attrs.getDrawable(0); } finally { attrs.recycle(); }
            if (background != null) row.setBackground(background);
            row.setOnClickListener(v -> select(text));
            return row;
        }

        private void select(String text) {
            Object provider = searchInput;
            InputMethodService ims = service;
            InputTargetBridge activeBridge = bridge;
            boolean shouldDetach = providerAttached;
            providerAttached = false;
            InputConnection hostIc = null;
            InputConnection ownIc = null;
            try { ownIc = activeBridge.providerInputConnection(provider); } catch (Throwable ignored) { }
            try { hostIc = activeBridge.hostInputConnection(ims, provider); } catch (Throwable ignored) { }
            // Detach EditTextOnKeyboard before clearing its text so Gboard never receives a spurious selection event.
            if (shouldDetach && ims != null && provider != null) {
                activeBridge.detachIfOwned(ims, provider);
            }
            detachUiAndClearInput();
            if (hostIc == null && ims != null) {
                try {
                    InputConnection current = ims.getCurrentInputConnection();
                    if (current != null && current != ownIc) hostIc = current;
                } catch (Throwable ignored) { }
            }
            if (hostIc != null && hostIc != ownIc) {
                try {
                    hostIc.finishComposingText();
                    if (hostIc.commitText(text, 1)) return;
                } catch (Throwable failure) {
                    Log.w(LOG_TAG, "direct paste into host InputConnection failed", failure);
                }
            }
            try {
                ClipboardManager manager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                String label = GboardSettingsText.get(context, R.string.gboard_clipboard_search_title);
                if (manager != null) manager.setPrimaryClip(ClipData.newPlainText(label, text));
                Toast.makeText(context, GboardSettingsText.get(context, R.string.gboard_clipboard_search_copied),
                        Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) { }
        }

        private void close() {
            if (!alive && overlay == null) return;
            Object provider = searchInput;
            InputMethodService ims = service;
            InputTargetBridge activeBridge = bridge;
            boolean shouldDetach = providerAttached;
            providerAttached = false;
            if (shouldDetach && ims != null && provider != null) {
                activeBridge.detachIfOwned(ims, provider);
            }
            detachUiAndClearInput();
        }

        private void detachUiAndClearInput() {
            alive = false;
            if (overlay != null) {
                overlay.removeCallbacks(attachRunnable);
                overlay.removeCallbacks(reattachCheckRunnable);
            }
            if (keyboardHolder != null) keyboardHolder.removeOnLayoutChangeListener(layoutListener);
            host.removeOnLayoutChangeListener(layoutListener);
            if (searchInput != null) {
                try { searchInput.removeTextChangedListener(queryWatcher); } catch (Throwable ignored) { }
                try { searchInput.setActivated(false); } catch (Throwable ignored) { }
                try { searchInput.setText(""); } catch (Throwable ignored) { }
                try { searchInput.clearFocus(); } catch (Throwable ignored) { }
            }
            if (overlay != null && overlay.getParent() instanceof ViewGroup parent) parent.removeView(overlay);
            host.requestLayout();
            overlay = null;
            searchInput = null;
            clearButton = null;
            emptyView = null;
            resultsScroll = null;
            resultsView = null;
            if (activeSearch == this) activeSearch = null;
        }
    }

    /** ScrollView that shrinks to content height (e.g. 1 filtered row) while capping scroll area. */
    private static final class MaxHeightScrollView extends ScrollView {
        int maxHeight;
        MaxHeightScrollView(Context context, int maxHeight) { super(context); this.maxHeight = maxHeight; }
        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int capped = maxHeight > 0
                    ? MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST)
                    : heightMeasureSpec;
            super.onMeasure(widthMeasureSpec, capped);
        }
    }
}
