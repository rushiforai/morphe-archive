package app.ra1nify.f4t.extension.keyboard;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.res.Resources;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.SurfaceControl;
import android.view.SurfaceView;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InlineSuggestion;
import android.view.inputmethod.InlineSuggestionsRequest;
import android.view.inputmethod.InlineSuggestionsResponse;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;

import org.xmlpull.v1.XmlPullParser;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/** Inline autofill strip in the host toolbar container. */
public final class AutofillStrip {

    private static final String TAG = "F4TAutofillStrip";
    private static final String KEY_AUTOFILL_ENABLED = "autofill_enabled";
    private static final String KEY_SYSTEM_INLINE_AUTOFILL = "system_oplus_inline_autofill";
    private static final String BUBBLE_TAG = "f4t_autofill_bubble";
    private static final int MAX_SUGGESTIONS = 5;

    private static final long SECONDARY_PROVIDER_SUPPRESS_MS = 4000L;
    private static final long USER_DISMISS_SUPPRESS_MS = 8000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<View> activeStrip;
    private static WeakReference<View> activeCloseButton;
    private static final java.util.Map<View, Integer> HIDDEN_CHROME =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final List<WeakReference<View>> ACTIVE_INLINE_VIEWS =
            Collections.synchronizedList(new ArrayList<>());
    private static ViewTreeObserver.OnScrollChangedListener scrollClipListener;
    private static WeakReference<View> scrollClipOwner;
    private static volatile boolean surfaceCropFailureLogged;
    private static volatile boolean displayFailed;
    private static volatile long lastShownTimestamp;
    private static volatile long suppressedUntil;
    private static volatile Boolean nativelyDeclaredCache;

    private AutofillStrip() {
    }

    static boolean isEnabled() {
        if (isNativelyDeclared()) return true;
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return false;
        try {
            return prefs.getBoolean(KEY_AUTOFILL_ENABLED, true);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void setEnabled(boolean enabled) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putBoolean(KEY_AUTOFILL_ENABLED, enabled).apply();
    }

    static boolean isSystemInlineEnabled() {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return true;
        try {
            return prefs.getBoolean(KEY_SYSTEM_INLINE_AUTOFILL, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    static void setSystemInlineEnabled(boolean enabled) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putBoolean(KEY_SYSTEM_INLINE_AUTOFILL, enabled).apply();
    }

    /**
     * Whether the IME config XML declares supportsInlineSuggestions (the realOS probe):
     * parses the input-method XML referenced by the IME service meta-data.
     */
    static boolean isNativelyDeclared() {
        Boolean cached = nativelyDeclaredCache;
        if (cached != null) return cached;
        boolean result = computeNativelyDeclared();
        nativelyDeclaredCache = result;
        return result;
    }

    private static boolean computeNativelyDeclared() {
        try {
            Context context = KeyboardEntry.context();
            if (context == null) return false;
            PackageManager pm = context.getPackageManager();
            Intent intent = new Intent(android.view.inputmethod.InputMethod.SERVICE_INTERFACE)
                    .setPackage(context.getPackageName());
            java.util.List<ResolveInfo> services =
                    pm.queryIntentServices(intent, PackageManager.GET_META_DATA);
            ServiceInfo info = null;
            for (ResolveInfo resolveInfo : services) {
                if (resolveInfo.serviceInfo != null && resolveInfo.serviceInfo.metaData != null
                        && resolveInfo.serviceInfo.metaData.containsKey("android.view.im")) {
                    info = resolveInfo.serviceInfo;
                    break;
                }
            }
            if (info == null && !services.isEmpty()) info = services.get(0).serviceInfo;
            if (info == null || info.metaData == null) return false;
            int xmlRes = info.metaData.getInt("android.view.im", 0);
            if (xmlRes == 0) return false;
            Resources resources = context.getResources();
            android.content.res.XmlResourceParser parser = resources.getXml(xmlRes);
            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.START_TAG
                    && eventType != XmlPullParser.END_DOCUMENT) {
                eventType = parser.next();
            }
            if (eventType == XmlPullParser.START_TAG && "input-method".equals(parser.getName())) {
                for (int i = 0; i < parser.getAttributeCount(); i++) {
                    if ("supportsInlineSuggestions".equals(parser.getAttributeName(i))) {
                        return parser.getAttributeBooleanValue(i, false)
                                || "true".equalsIgnoreCase(parser.getAttributeValue(i))
                                || "1".equals(parser.getAttributeValue(i));
                    }
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Called from the added onCreateInlineSuggestionsRequest override. */
    public static InlineSuggestionsRequest createRequest(Object imeObject, android.os.Bundle uiExtras,
                                                           String toolbarClassName) {
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null;
            InputMethodService ime = asIme(imeObject);
            if (ime == null || !isEnabled() || !isSystemInlineEnabled()) return null;
            if (!canDisplayInline(ime, toolbarClassName)) {
                if (displayFailed) Log.i(TAG, "Inline declined after display failure; provider popup will be used");
                return null;
            }
            float density = ime.getResources().getDisplayMetrics().density;
            android.widget.inline.InlinePresentationSpec spec =
                    new android.widget.inline.InlinePresentationSpec.Builder(
                            new android.util.Size(Math.round(80 * density), Math.round(36 * density)),
                            new android.util.Size(Math.round(276 * density), Math.round(40 * density)))
                            .build();
            List<android.widget.inline.InlinePresentationSpec> specs = new ArrayList<>();
            for (int i = 0; i < MAX_SUGGESTIONS; i++) specs.add(spec);
            InlineSuggestionsRequest.Builder builder =
                    new InlineSuggestionsRequest.Builder(specs).setMaxSuggestionCount(MAX_SUGGESTIONS);
            if (uiExtras != null) {
                builder.setExtras(uiExtras);
                try {
                    android.os.IBinder hostToken = uiExtras.getBinder("android:autofill:host_input_token");
                    if (hostToken != null) {
                        builder.getClass().getMethod("setHostInputToken", android.os.IBinder.class)
                                .invoke(builder, hostToken);
                    }
                } catch (Throwable ignored) {
                }
            }
            return builder.build();
        } catch (Throwable t) {
            Log.w(TAG, "Failed to create inline suggestions request", t);
            return null;
        }
    }

    /** Called from the added onInlineSuggestionsResponse override. */
    public static void onResponse(Object imeObject, Object responseObject, String toolbarClassName) {
        InputMethodService ime = asIme(imeObject);
        if (ime == null || !(responseObject instanceof InlineSuggestionsResponse)) return;
        List<InlineSuggestion> suggestions =
                ((InlineSuggestionsResponse) responseObject).getInlineSuggestions();
        if (suggestions == null) suggestions = new ArrayList<>();
        final List<InlineSuggestion> copy = suggestions;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> showSuggestions(ime, copy, toolbarClassName));
        } else {
            showSuggestions(ime, copy, toolbarClassName);
        }
    }

    /** Called at the head of onStartInput / onFinishInputView. */
    public static void onReset(Object imeObject) {
        dismiss();
    }

    /** User explicit show request (toolbar button) clears the close suppression window. */
    public static void onUserRequestedShow() {
        suppressedUntil = 0L;
    }

    private static void dismissByUser() {
        dismiss();
        suppressedUntil = android.os.SystemClock.elapsedRealtime() + USER_DISMISS_SUPPRESS_MS;
    }

    private static void showSuggestions(InputMethodService ime, List<InlineSuggestion> suggestions,
                                          String toolbarClassName) {
        try {
            long now = android.os.SystemClock.elapsedRealtime();
            if (suppressedUntil > 0L) {
                if (now < suppressedUntil) return;
                suppressedUntil = 0L;
            }
            if (suggestions.isEmpty()) {
                // Android 14+ may deliver an empty secondary response right after a show.
                if (lastShownTimestamp > 0L && now - lastShownTimestamp < SECONDARY_PROVIDER_SUPPRESS_MS) {
                    return;
                }
                dismiss();
                return;
            }
            lastShownTimestamp = now;
            ViewGroup decor = decorView(ime);
            if (decor == null) {
                displayFailed = true;
                return;
            }
            View inputView = findInputView(decor);
            ViewGroup toolbar = findToolbar(inputView != null ? inputView : decor, toolbarClassName);
            if (toolbar == null && inputView != null && inputView != decor) {
                toolbar = findToolbar(decor, toolbarClassName);
            }
            ViewGroup container = toolbar == null ? null : findToolbarContainer(toolbar);
            if (container == null) {
                displayFailed = true;
                Log.w(TAG, "No toolbar container found; inline suggestions not displayed");
                return;
            }

            dismiss();
            container.setVisibility(View.VISIBLE);
            Object parent = container.getParent();
            while (parent instanceof View) {
                ((View) parent).setVisibility(View.VISIBLE);
                parent = ((View) parent).getParent();
            }

            float density = ime.getResources().getDisplayMetrics().density;
            int itemWidth = Math.round(168 * density);
            int itemHeight = Math.round(40 * density);
            boolean night = (ime.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            int bubbleColor = night ? 0xFF2C2C2E : 0xFFFFFFFF;
            int strokeColor = night ? Color.argb(50, 255, 255, 255) : Color.argb(22, 0, 0, 0);

            HorizontalScrollView scroll = new HorizontalScrollView(ime);
            scroll.setHorizontalScrollBarEnabled(false);
            LinearLayout row = new LinearLayout(ime);
            row.setOrientation(LinearLayout.HORIZONTAL);
            scroll.addView(row, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, itemHeight));

            List<FrameLayout> slots = new ArrayList<>();
            for (int i = 0; i < suggestions.size(); i++) {
                FrameLayout slot = new FrameLayout(ime);
                slot.setTag(BUBBLE_TAG);
                GradientDrawable background = new GradientDrawable();
                background.setShape(GradientDrawable.RECTANGLE);
                background.setCornerRadius(16 * density);
                background.setColor(bubbleColor);
                background.setStroke(Math.max(1, Math.round(1 * density)), strokeColor);
                slot.setBackground(background);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, itemHeight);
                lp.gravity = Gravity.CENTER_VERTICAL;
                lp.setMarginStart(Math.round(2 * density));
                lp.setMarginEnd(Math.round(2 * density));
                row.addView(slot, lp);
                slots.add(slot);
            }
            container.addView(scroll, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, itemHeight));
            activeStrip = new WeakReference<>(scroll);
            setupSurfaceClipTracking(scroll);
            addCloseButton(ime, container, toolbar, row, density, night, bubbleColor, strokeColor);
            MAIN.postDelayed(AutofillStrip::updateSurfaceClips, 120L);

            android.util.Size size = new android.util.Size(itemWidth, itemHeight);
            for (int i = 0; i < suggestions.size(); i++) {
                final int index = i;
                try {
                    suggestions.get(i).inflate(ime, size, ime.getMainExecutor(), inlineView -> {
                        if (inlineView == null) return;
                        FrameLayout slot = slots.get(index);
                        slot.removeAllViews();
                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                                itemWidth, ViewGroup.LayoutParams.MATCH_PARENT,
                                Gravity.START | Gravity.CENTER_VERTICAL);
                        slot.addView(inlineView, lp);
                        inlineView.setMinimumWidth(itemWidth);
                        inlineView.setMinimumHeight(itemHeight);
                        inlineView.setOutlineProvider(new android.view.ViewOutlineProvider() {
                            @Override
                            public void getOutline(View view, android.graphics.Outline outline) {
                                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                                        16 * density);
                            }
                        });
                        inlineView.setClipToOutline(true);
                        inlineView.setOnClickListener(v -> MAIN.postDelayed(
                                AutofillStrip::dismissByUser, 250L));
                        slot.setOnClickListener(v -> inlineView.performClick());
                        ACTIVE_INLINE_VIEWS.add(new WeakReference<>(inlineView));
                        applySurfaceCornerRadius(inlineView, 16 * density);
                        inlineView.post(AutofillStrip::updateSurfaceClips);
                        slot.requestLayout();
                        row.requestLayout();
                    });
                } catch (Throwable t) {
                    Log.w(TAG, "InlineSuggestion inflate failed at " + i, t);
                }
            }
            displayFailed = false;
            container.requestLayout();
        } catch (Throwable t) {
            displayFailed = true;
            Log.w(TAG, "Failed to show inline suggestions", t);
        }
    }

    private static boolean canDisplayInline(InputMethodService ime, String toolbarClassName) {
        try {
            // The request can arrive before the input view is attached; only the decor view
            // must exist. A missing toolbar is accepted once ("not built yet"); after a
            // concrete display failure the next request declines to the provider popup.
            ViewGroup decor = decorView(ime);
            if (decor == null) return false;
            View inputView = findInputView(decor);
            View root = inputView != null ? inputView : decor;
            ViewGroup toolbar = findToolbar(root, toolbarClassName);
            if (toolbar == null && root != decor) toolbar = findToolbar(decor, toolbarClassName);
            if (toolbar == null) return !displayFailed;
            return findToolbarContainer(toolbar) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---- remote surface clip tracking (provider surfaces scroll under the host viewport) ----

    private static void setupSurfaceClipTracking(View scroll) {
        try {
            if (scrollClipListener != null && scrollClipOwner != null) {
                View previous = scrollClipOwner.get();
                if (previous != null) {
                    previous.getViewTreeObserver().removeOnScrollChangedListener(scrollClipListener);
                }
            }
            ViewTreeObserver.OnScrollChangedListener listener = AutofillStrip::updateSurfaceClips;
            scroll.getViewTreeObserver().addOnScrollChangedListener(listener);
            scrollClipListener = listener;
            scrollClipOwner = new WeakReference<>(scroll);
            scroll.post(AutofillStrip::updateSurfaceClips);
        } catch (Throwable ignored) {
        }
    }

    private static void updateSurfaceClips() {
        try {
            android.graphics.Rect rect = new android.graphics.Rect();
            synchronized (ACTIVE_INLINE_VIEWS) {
                for (WeakReference<View> ref : new ArrayList<>(ACTIVE_INLINE_VIEWS)) {
                    View content = ref.get();
                    if (content == null || !content.isAttachedToWindow()) continue;
                    rect.setEmpty();
                    boolean visible;
                    try {
                        visible = content.getLocalVisibleRect(rect);
                    } catch (Throwable ignored) {
                        visible = false;
                    }
                    android.graphics.Rect clip = visible && rect.width() > 0 && rect.height() > 0
                            ? new android.graphics.Rect(rect) : null;
                    content.setClipBounds(clip != null ? clip : new android.graphics.Rect(0, 0, 0, 0));
                    boolean cropped = cropChildSurface(content, clip);
                    View parent = content.getParent() instanceof View ? (View) content.getParent() : null;
                    if (cropped) {
                        if (parent != null) parent.setVisibility(View.VISIBLE);
                        content.setVisibility(View.VISIBLE);
                    } else {
                        boolean fullyVisible = clip != null
                                && clip.left <= 0 && clip.top <= 0
                                && clip.right >= content.getWidth()
                                && clip.bottom >= content.getHeight();
                        int visibility = fullyVisible ? View.VISIBLE : View.INVISIBLE;
                        if (parent != null) parent.setVisibility(visibility);
                        content.setVisibility(visibility);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean cropChildSurface(View content, android.graphics.Rect clip) {
        SurfaceView surfaceView = null;
        if (content instanceof ViewGroup && ((ViewGroup) content).getChildCount() > 0) {
            View child = ((ViewGroup) content).getChildAt(0);
            if (child instanceof SurfaceView) surfaceView = (SurfaceView) child;
        }
        Object childSurface = null;
        if (surfaceView != null) {
            try {
                Object pkg = surfaceView.getClass().getMethod("getChildSurfacePackage").invoke(surfaceView);
                if (pkg != null) {
                    Object control = pkg.getClass().getMethod("getSurfaceControl").invoke(pkg);
                    if (control instanceof SurfaceControl) childSurface = control;
                }
            } catch (Throwable ignored) {
            }
        }
        Object hostControl = null;
        try {
            Object control = content.getClass().getMethod("getSurfaceControl").invoke(content);
            if (control instanceof SurfaceControl) hostControl = control;
        } catch (Throwable ignored) {
        }
        if (childSurface == null && hostControl == null) return true;

        float radius = 16 * content.getResources().getDisplayMetrics().density;
        boolean applied = false;
        try (SurfaceControl.Transaction transaction = new SurfaceControl.Transaction()) {
            if (clip != null) {
                if (childSurface instanceof SurfaceControl) {
                    transaction.setCrop((SurfaceControl) childSurface, clip);
                    transaction.setVisibility((SurfaceControl) childSurface, true);
                    setSurfaceCornerRadius(transaction, (SurfaceControl) childSurface, radius);
                }
                if (hostControl instanceof SurfaceControl) {
                    setSurfaceCornerRadius(transaction, (SurfaceControl) hostControl, radius);
                }
            } else if (childSurface instanceof SurfaceControl) {
                transaction.setVisibility((SurfaceControl) childSurface, false);
            }
            transaction.apply();
            applied = true;
        } catch (Throwable ignored) {
        }
        if (!applied && !surfaceCropFailureLogged) {
            surfaceCropFailureLogged = true;
            Log.w(TAG, "Child surface crop is unavailable on this build; hiding partial bubbles");
        }
        return applied;
    }

    private static void setSurfaceCornerRadius(SurfaceControl.Transaction transaction,
                                                 SurfaceControl surface, float radius) {
        try {
            transaction.getClass().getMethod("setCornerRadius", SurfaceControl.class, float.class)
                    .invoke(transaction, surface, radius);
        } catch (Throwable ignored) {
        }
    }

    private static void applySurfaceCornerRadius(View content, float radius) {
        try {
            SurfaceView surfaceView = null;
            if (content instanceof ViewGroup && ((ViewGroup) content).getChildCount() > 0) {
                View child = ((ViewGroup) content).getChildAt(0);
                if (child instanceof SurfaceView) surfaceView = (SurfaceView) child;
            }
            if (surfaceView != null) {
                try {
                    surfaceView.getClass().getMethod("setCornerRadius", float.class)
                            .invoke(surfaceView, radius);
                    return;
                } catch (Throwable ignored) {
                }
            }
            Object control = null;
            try {
                control = content.getClass().getMethod("getSurfaceControl").invoke(content);
            } catch (Throwable ignored) {
            }
            if (control instanceof SurfaceControl) {
                try (SurfaceControl.Transaction transaction = new SurfaceControl.Transaction()) {
                    setSurfaceCornerRadius(transaction, (SurfaceControl) control, radius);
                    transaction.apply();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restoreHiddenChrome() {
        try {
            synchronized (HIDDEN_CHROME) {
                for (java.util.Map.Entry<View, Integer> entry : HIDDEN_CHROME.entrySet()) {
                    View view = entry.getKey();
                    if (view != null && entry.getValue() != null) {
                        view.setVisibility(entry.getValue());
                    }
                }
                HIDDEN_CHROME.clear();
            }
        } catch (Throwable ignored) {
        }
    }

    private static int resolveHostId(InputMethodService ime, String name, String type) {
        try {
            return ime.getResources().getIdentifier(name, type, ime.getPackageName());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Hides the stock left/right toolbar buttons and returns their top-bar parent. */
    private static ViewGroup hideToolbarChrome(ViewGroup container) {
        try {
            int leftId = 0;
            int rightId = 0;
            try {
                android.content.res.Resources resources = container.getResources();
                String pkg = container.getContext().getPackageName();
                leftId = resources.getIdentifier("toolbar_iv_box", "id", pkg);
                rightId = resources.getIdentifier("toolbar_iv_close", "id", pkg);
            } catch (Throwable ignored) {
            }
            if (leftId == 0 && rightId == 0) return null;
            ViewGroup topBar = container.getParent() instanceof ViewGroup
                    ? (ViewGroup) container.getParent() : null;
            while (topBar != null) {
                boolean found = (leftId != 0 && topBar.findViewById(leftId) != null)
                        || (rightId != 0 && topBar.findViewById(rightId) != null);
                if (found) break;
                topBar = topBar.getParent() instanceof ViewGroup
                        ? (ViewGroup) topBar.getParent() : null;
            }
            if (topBar == null) return null;
            int[] ids = {leftId, rightId};
            for (int id : ids) {
                if (id == 0) continue;
                View button = topBar.findViewById(id);
                if (button == null) continue;
                synchronized (HIDDEN_CHROME) {
                    if (!HIDDEN_CHROME.containsKey(button)) {
                        HIDDEN_CHROME.put(button, button.getVisibility());
                    }
                }
                button.setVisibility(View.GONE);
            }
            return topBar;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Drawable resolveOfficialClose(InputMethodService ime, boolean night) {
        String[] names = {
                "coui_ic_close", "coui_toolbar_ic_close", "coui_close",
                "ic_close", "coui_btn_close", "coui_navigation_close",
        };
        int tint = night ? Color.argb(200, 255, 255, 255) : Color.argb(180, 0, 0, 0);
        for (String name : names) {
            try {
                int id = resolveHostId(ime, name, "drawable");
                if (id == 0) continue;
                Drawable drawable = ime.getDrawable(id);
                if (drawable != null) {
                    Drawable mutated = drawable.mutate();
                    mutated.setTint(tint);
                    return mutated;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            Drawable system = ime.getDrawable(android.R.drawable.ic_menu_close_clear_cancel);
            if (system != null) {
                Drawable mutated = system.mutate();
                mutated.setTint(tint);
                return mutated;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Drawable resolveStockToolBackground(InputMethodService ime) {
        try {
            int attrId = resolveHostId(ime, "iconHeaderToolItemNormal", "attr");
            if (attrId == 0) return null;
            android.content.res.TypedArray typedArray =
                    ime.getTheme().obtainStyledAttributes(new int[]{attrId});
            try {
                Drawable drawable = typedArray.getDrawable(0);
                return drawable != null ? drawable.mutate() : null;
            } finally {
                typedArray.recycle();
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Adds the fixed close button to the stock top bar, pinned to its end outside the
     * scrolling strip (mirrors the realOS hook). Falls back to an in-row chip when the
     * stock top bar cannot host it.
     */
    private static void addCloseButton(InputMethodService ime, ViewGroup container, ViewGroup toolbar,
                                       LinearLayout row, float density, boolean night,
                                       int bubbleColor, int strokeColor) {
        try {
            ViewGroup topBar = hideToolbarChrome(container);
            if (topBar == null) topBar = toolbar;
            View rightButton = null;
            int rightId = resolveHostId(ime, "toolbar_iv_close", "id");
            if (rightId != 0) rightButton = topBar.findViewById(rightId);

            int slotWidth = Math.round(40 * density);
            int slotHeight = Math.round(40 * density);
            if (rightButton != null && rightButton.getLayoutParams() != null) {
                if (rightButton.getLayoutParams().width > 0) {
                    slotWidth = rightButton.getLayoutParams().width;
                } else if (rightButton.getWidth() > 0) {
                    slotWidth = rightButton.getWidth();
                }
                if (rightButton.getLayoutParams().height > 0) {
                    slotHeight = rightButton.getLayoutParams().height;
                } else if (rightButton.getHeight() > 0) {
                    slotHeight = rightButton.getHeight();
                }
            }

            View closeView;
            Drawable icon = resolveOfficialClose(ime, night);
            if (icon != null) {
                android.widget.ImageView imageView = new android.widget.ImageView(ime);
                imageView.setImageDrawable(icon);
                imageView.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
                closeView = imageView;
            } else {
                android.widget.TextView textView = new android.widget.TextView(ime);
                textView.setText("\u2715");
                textView.setGravity(Gravity.CENTER);
                textView.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14);
                textView.setTextColor(night ? Color.WHITE : Color.argb(222, 0, 0, 0));
                closeView = textView;
            }
            closeView.setTag(BUBBLE_TAG);
            closeView.setContentDescription("Close");
            closeView.setClickable(true);
            closeView.setFocusable(true);

            Drawable background = resolveStockToolBackground(ime);
            if (background == null) {
                GradientDrawable oval = new GradientDrawable();
                oval.setShape(GradientDrawable.OVAL);
                oval.setColor(bubbleColor);
                oval.setStroke(Math.max(1, Math.round(1 * density)), strokeColor);
                background = oval;
            }
            int circleSize = Math.round(32 * density);
            int insetX = Math.max(0, (slotWidth - circleSize) / 2);
            int insetY = Math.max(0, (slotHeight - circleSize) / 2);
            closeView.setBackground(new android.graphics.drawable.InsetDrawable(
                    background, insetX, insetY, insetX, insetY));
            int iconSize = Math.round(24 * density);
            int padX = Math.max(0, (slotWidth - iconSize) / 2);
            int padY = Math.max(0, (slotHeight - iconSize) / 2);
            closeView.setPadding(padX, padY, padX, padY);
            closeView.setOnClickListener(v -> {
                try {
                    v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                } catch (Throwable ignored) {
                }
                dismissByUser();
            });

            boolean added = addFixedCloseButton(topBar, closeView, rightButton, density);
            if (added) {
                activeCloseButton = new WeakReference<>(closeView);
                closeView.bringToFront();
            } else {
                restoreHiddenChrome();
                addRowCloseChip(ime, row, density, night);
            }
        } catch (Throwable ignored) {
            try {
                addRowCloseChip(ime, row, density, night);
            } catch (Throwable ignoredToo) {
            }
        }
    }

    private static boolean addFixedCloseButton(ViewGroup topBar, View close, View rightButton,
                                               float density) {
        try {
            ViewGroup.LayoutParams rightLp = rightButton != null ? rightButton.getLayoutParams() : null;
            int width = Math.round(40 * density);
            int height = Math.round(40 * density);
            if (rightLp != null && rightLp.width > 0) width = rightLp.width;
            else if (rightButton != null && rightButton.getWidth() > 0) width = rightButton.getWidth();
            if (rightLp != null && rightLp.height > 0) height = rightLp.height;
            else if (rightButton != null && rightButton.getHeight() > 0) {
                height = rightButton.getHeight();
            }
            int marginEnd = 0;
            if (rightLp instanceof ViewGroup.MarginLayoutParams) {
                try {
                    marginEnd = ((ViewGroup.MarginLayoutParams) rightLp).getMarginEnd();
                } catch (Throwable ignored) {
                    marginEnd = ((ViewGroup.MarginLayoutParams) rightLp).rightMargin;
                }
            }
            if (rightLp == null) return false;
            Class<?> lpClass = rightLp.getClass();
            java.lang.reflect.Constructor<?> constructor = lpClass.getConstructor(int.class, int.class);
            constructor.setAccessible(true);
            Object lp = constructor.newInstance(width, height);
            if (!(lp instanceof ViewGroup.LayoutParams)) return false;
            ((ViewGroup.LayoutParams) lp).width = width;
            ((ViewGroup.LayoutParams) lp).height = height;
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margin = (ViewGroup.MarginLayoutParams) lp;
                try {
                    margin.setMarginEnd(marginEnd);
                } catch (Throwable ignored) {
                }
                margin.rightMargin = marginEnd;
            }
            boolean pinned = setLayoutField(lpClass, lp, "endToEnd", 0)
                    && setLayoutField(lpClass, lp, "topToTop", 0)
                    && setLayoutField(lpClass, lp, "bottomToBottom", 0);
            setLayoutField(lpClass, lp, "startToStart", -1);
            setLayoutField(lpClass, lp, "startToEnd", -1);
            setLayoutField(lpClass, lp, "endToStart", -1);
            setLayoutField(lpClass, lp, "topToBottom", -1);
            setLayoutField(lpClass, lp, "bottomToTop", -1);
            if (!pinned) return false;
            topBar.addView(close, (ViewGroup.LayoutParams) lp);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean setLayoutField(Class<?> lpClass, Object lp, String name, int value) {
        try {
            java.lang.reflect.Field field = lpClass.getField(name);
            field.setInt(lp, value);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Fallback close chip at the end of the scrolling row when the top bar cannot host it. */
    private static void addRowCloseChip(InputMethodService ime, LinearLayout row, float density,
                                        boolean night) {
        FrameLayout closeSlot = new FrameLayout(ime);
        closeSlot.setTag(BUBBLE_TAG);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
                Math.round(40 * density), Math.round(40 * density));
        closeLp.gravity = Gravity.CENTER_VERTICAL;
        android.widget.TextView closeText = new android.widget.TextView(ime);
        closeText.setText("\u2715");
        closeText.setGravity(Gravity.CENTER);
        closeText.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14);
        closeText.setTextColor(night ? Color.WHITE : Color.argb(222, 0, 0, 0));
        closeSlot.addView(closeText, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        closeSlot.setOnClickListener(v -> {
            try {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            } catch (Throwable ignored) {
            }
            dismissByUser();
        });
        row.addView(closeSlot, closeLp);
    }

    private static void dismiss() {
        try {
            if (scrollClipListener != null && scrollClipOwner != null) {
                View owner = scrollClipOwner.get();
                if (owner != null) {
                    owner.getViewTreeObserver().removeOnScrollChangedListener(scrollClipListener);
                }
                scrollClipListener = null;
                scrollClipOwner = null;
            }
        } catch (Throwable ignored) {
        }
        ACTIVE_INLINE_VIEWS.clear();
        restoreHiddenChrome();
        View close = activeCloseButton != null ? activeCloseButton.get() : null;
        activeCloseButton = null;
        if (close != null) {
            try {
                if (close.getParent() instanceof ViewGroup) {
                    ((ViewGroup) close.getParent()).removeView(close);
                }
            } catch (Throwable ignored) {
            }
        }
        View strip = activeStrip != null ? activeStrip.get() : null;
        activeStrip = null;
        if (strip == null) return;
        try {
            if (strip.getParent() instanceof ViewGroup) {
                ((ViewGroup) strip.getParent()).removeView(strip);
            }
        } catch (Throwable ignored) {
        }
    }

    private static InputMethodService asIme(Object object) {
        return object instanceof InputMethodService ? (InputMethodService) object : null;
    }

    private static ViewGroup decorView(InputMethodService ime) {
        try {
            android.app.Dialog dialog = ime.getWindow();
            if (dialog == null || dialog.getWindow() == null) return null;
            View decor = dialog.getWindow().getDecorView();
            return decor instanceof ViewGroup ? (ViewGroup) decor : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static View findInputView(ViewGroup decor) {
        try {
            int id = decor.getResources().getIdentifier("inputView", "id", "android");
            if (id != 0) {
                View found = decor.findViewById(id);
                if (found != null) return found;
            }
            id = decor.getResources().getIdentifier("input_view", "id", "android");
            if (id != 0) return decor.findViewById(id);
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static ViewGroup findToolbar(View root, String toolbarClassName) {
        if (root == null || toolbarClassName == null) return null;
        Class<?> toolbarClass;
        try {
            toolbarClass = Class.forName(toolbarClassName, false, root.getClass().getClassLoader());
        } catch (Throwable ignored) {
            return null;
        }
        Deque<View> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            View current = queue.poll();
            if (current.getVisibility() == View.VISIBLE
                    && toolbarClass.isInstance(current)
                    && current instanceof ViewGroup) {
                return (ViewGroup) current;
            }
            if (current instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) current;
                for (int i = 0; i < group.getChildCount(); i++) queue.add(group.getChildAt(i));
            }
        }
        return null;
    }

    private static ViewGroup findToolbarContainer(ViewGroup toolbar) {
        try {
            Context context = toolbar.getContext();
            int id = context.getResources().getIdentifier(
                    "container_toolbar", "id", context.getPackageName());
            if (id == 0) return null;
            View found = toolbar.findViewById(id);
            return found instanceof ViewGroup ? (ViewGroup) found : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
