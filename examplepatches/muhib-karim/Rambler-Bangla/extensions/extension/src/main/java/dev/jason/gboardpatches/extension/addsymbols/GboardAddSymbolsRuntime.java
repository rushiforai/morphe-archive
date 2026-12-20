package dev.jason.gboardpatches.extension.addsymbols;

import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.os.SystemClock;
import android.util.*;
import android.view.*;
import android.widget.TextView;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.*;
import java.util.regex.Pattern;

@SuppressWarnings({"unused", "unchecked"})
public final class GboardAddSymbolsRuntime {
    private static final String TAG = "GboardAddSymbols", CUSTOM_CATEGORY_RECENTS = "RECENTS",
            STOCK_RICH_SYMBOL_KEYBOARD_DATA = "rich_symbol", STOCK_EMOTICON_KEYBOARD_DATA = "emoticon",
            JASONDEV_SYMBOL_KEYBOARD_DATA = "jasondev_symbol", CUSTOM_SYMBOL_RECENTS_PREF = "gboardpatches_gboard_symbol_recents",
            CUSTOM_SYMBOL_RECENTS_KEY = "jasondev_symbol_recents", CUSTOM_SYMBOL_LAST_CATEGORY_KEY = "jasondev_symbol_last_category",
            CUSTOM_SYMBOL_RECENTS_DELIMITER = "\u0001",
            EMOTICON_EXTENSION_INTERFACE_CLASS = "com.google.android.apps.inputmethod.libs.expression.extension.IEmoticonExtension";
    private static final String[] CUSTOM_EMOTICON_CATEGORY_KEYS = buildCustomCategoryKeys(),
            CUSTOM_EMOTICON_CATEGORY_LABELS_ZH = {"最近", "熱門", "常用", "排版", "人物", "動物", "星號", "箭頭", "圖形", "數學", "語言", "貨幣"},
            CUSTOM_EMOTICON_CATEGORY_LABELS_EN = {"Recents", "Popular", "Common", "Typography", "People", "Animals",
                    "Stars", "Arrows", "Shapes", "Mathematics", "Language", "Currency"};
    private static final int SWITCH_KEYBOARD_KEYCODE = -0x2714, CUSTOM_EMOTICON_RECENTS_HEADER_ICON_RES_ID = 0x7f0804c6,
            CUSTOM_EMOTICON_RECENTS_HEADER_CONTENT_DESCRIPTION_RES_ID = 0x7f140508, CUSTOM_SYMBOL_RECENTS_LIMIT = 48,
            CUSTOM_EMOTICON_SPAN_COUNT = 8, CUSTOM_EMOTICON_ITEM_VIEW_TYPE = 0x4843, STOCK_EMOTICON_ITEM_LAYOUT_RES_ID = 0x7f0e00e6,
            STOCK_EMOTICON_ITEM_TEXT_COLOR_ATTR_RES_ID = 0x7f0404bd, CUSTOM_EMOTICON_FALLBACK_TEXT_MIN_SIZE_DP = 30,
            CUSTOM_EMOTICON_HEADER_START_EDGE_VIEW_ID = 0x7f0b05e2;
    private static final long PENDING_FLOW_WINDOW_MS = 5_000L, PENDING_STOCK_EMOTICON_TAB_SWITCH_WINDOW_MS = 2_500L;
    private static final Map<ClassLoader, Handles> REFLECTION_BY_LOADER = weakMap();
    private static final Map<Object, Boolean> ACTIVE_CUSTOM_EMOTICON_KEYBOARDS = weakMap(),
            CURRENT_CUSTOM_EMOTICON_RENDER_MODE = weakMap(), CUSTOM_EMOTICON_RECYCLER_ADAPTERS = weakMap(),
            CUSTOM_EMOTICON_CONFIGURED_ITEM_VIEWS = weakMap();
    private static final Map<Object, String> CURRENT_CUSTOM_EMOTICON_CATEGORY_BY_KEYBOARD = weakMap();
    private static final Map<Object, ColorStateList> STOCK_EMOTICON_TEXT_COLORS_BY_THEME = weakMap();
    private static final AtomicBoolean ACTIVE_CUSTOM_EMOTICON_SESSION = new AtomicBoolean(false),
            PENDING_STOCK_EMOTICON_TAB_SWITCH_ACTIVE_SESSION = new AtomicBoolean(false);
    private static final AtomicReference<Object> CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD = new AtomicReference<>(),
            PENDING_STOCK_EMOTICON_TAB_SWITCH_KEYBOARD = new AtomicReference<>();
    private static final AtomicReference<Boolean> PENDING_STOCK_EMOTICON_TAB_SWITCH_RENDER_MODE = new AtomicReference<>();
    private static final AtomicReference<String> LAST_NON_RECENTS_CUSTOM_EMOTICON_CATEGORY =
            new AtomicReference<>(GboardAddSymbolsDataset.defaultCategoryKey());
    private static final Map<String, AtomicInteger> WARNING_LOG_COUNTS = new ConcurrentHashMap<>();
    private static long pendingCustomFlowUntilUptimeMs, pendingStockEmoticonTabSwitchUntilUptimeMs;

    private GboardAddSymbolsRuntime() {}
    private static <K, V> Map<K, V> weakMap() { return Collections.synchronizedMap(new WeakHashMap<>()); }

    public static Object appendCustomCorpusItem(Object corpusList) {
        if (corpusList == null) return null;
        try {
            Handles h = handlesOf(corpusList); if (h == null) return corpusList;
            Object customType = h.kt(JASONDEV_SYMBOL_KEYBOARD_DATA);
            boolean hasCustom = containsCorpusType(h, corpusList, customType);
            Object normalized = removeCorpusType(h, corpusList, STOCK_RICH_SYMBOL_KEYBOARD_DATA);
            if (hasCustom && normalized == corpusList) {
                logInfo("appendCustomCorpusItem: custom corpus already present, list=" + describeCorpusList(h, corpusList));
                return corpusList;
            }
            Object appended = hasCustom ? normalized : appendImmutableList(h, normalized, buildCustomCorpusItem(h, customType));
            logInfo("appendCustomCorpusItem: hasCustom=" + hasCustom + ", before=" + describeCorpusList(h, corpusList) + ", after=" + describeCorpusList(h, appended));
            return appended;
        } catch (Throwable throwable) { logWarn("appendCustomCorpusItem failed", throwable); return corpusList; }
    }

    public static void ensureExtensionProviderMapping(Object extensionManager, Object requestedType) {
        if (extensionManager == null || requestedType == null) return;
        try {
            Handles h = handlesOf(extensionManager); if (h == null) return;
            String name = ktName(h, requestedType); if (!JASONDEV_SYMBOL_KEYBOARD_DATA.equals(name)) return;
            Object mapped = lookupProviderClass(h, extensionManager, requestedType);
            if (mapped != null) { logInfo("ensureExtensionProviderMapping: existing mapping for " + name + " -> " + mapped); return; }
            Class<?> provider = Class.forName(EMOTICON_EXTENSION_INTERFACE_CLASS, false, h.cl);
            injectProviderMapping(h, extensionManager, requestedType, provider);
            logInfo("ensureExtensionProviderMapping: injected mapping for " + name + " -> " + provider.getName());
        } catch (Throwable throwable) { logWarn("ensureExtensionProviderMapping failed", throwable); }
    }

    public static Object rewriteProviderRequestType(Object requestedType) {
        if (requestedType == null) return null;
        try {
            Handles h = handlesOf(requestedType); if (h == null) return requestedType;
            String name = ktName(h, requestedType);
            if (!JASONDEV_SYMBOL_KEYBOARD_DATA.equals(name)) {
                if (!isBlank(name)) { CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD.set(null); ACTIVE_CUSTOM_EMOTICON_SESSION.set(false); pendingCustomFlowUntilUptimeMs = 0L; }
                return requestedType;
            }
            clearPendingStockEmoticonTabSwitch(); pendingCustomFlowUntilUptimeMs = SystemClock.uptimeMillis() + PENDING_FLOW_WINDOW_MS;
            logInfo("rewriteProviderRequestType: " + name + " -> " + STOCK_EMOTICON_KEYBOARD_DATA);
            return h.kt(STOCK_EMOTICON_KEYBOARD_DATA);
        } catch (Throwable throwable) { logWarn("rewriteProviderRequestType failed", throwable); return requestedType; }
    }

    public static Object bridgeProviderReceiver(Object providerImpl, Object originalKeyboardType, Object receiver) {
        if (providerImpl == null || originalKeyboardType == null || receiver == null) return receiver;
        try {
            Handles h = handlesOf(providerImpl); if (h == null) return receiver;
            String origName = ktName(h, originalKeyboardType);
            if (!JASONDEV_SYMBOL_KEYBOARD_DATA.equals(origName) || !h.provRecvIfc.isInstance(receiver)) return receiver;
            Object rewritten = h.kt(STOCK_EMOTICON_KEYBOARD_DATA);
            logInfo("bridgeProviderReceiver: original=" + origName + ", rewritten=" + ktName(h, rewritten) + ", receiver=" + receiver.getClass().getName());
            return Proxy.newProxyInstance(h.provRecvIfc.getClassLoader(), new Class<?>[] {h.provRecvIfc},
                    new KeyboardProviderReceiverBridge(h, originalKeyboardType, rewritten, receiver));
        } catch (Throwable throwable) { logWarn("bridgeProviderReceiver failed", throwable); return receiver; }
    }

    public static Object rewriteProviderWrapperKeyboardType(Object kt) { return rewriteKeyboardTypeIfNeeded(kt, true, false); }
    public static Object rewriteMetricsKeyboardType(Object kt) { return rewriteKeyboardTypeIfNeeded(kt, false, true); }

    public static Object rewriteNavigationKeyboardType(Object keyboardType) {
        if (keyboardType == null) return null;
        try {
            Handles h = handlesOf(keyboardType); if (h == null) return keyboardType;
            String name = ktName(h, keyboardType);
            if (JASONDEV_SYMBOL_KEYBOARD_DATA.equals(name)) {
                Object r = h.kt(JASONDEV_SYMBOL_KEYBOARD_DATA);
                logInfo("rewriteNavigationKeyboardType: custom->canonical, from=" + name + ", to=" + ktName(h, r));
                return r;
            }
            if (!STOCK_EMOTICON_KEYBOARD_DATA.equals(name)) return keyboardType;
            boolean alias = !hasPendingStockEmoticonTabSwitch() && (hasPendingCustomFlow() || ACTIVE_CUSTOM_EMOTICON_SESSION.get());
            Object r = h.kt(alias ? JASONDEV_SYMBOL_KEYBOARD_DATA : STOCK_EMOTICON_KEYBOARD_DATA);
            logInfo("rewriteNavigationKeyboardType: stock->" + (alias ? "custom" : "stock") + ", from=" + name
                    + ", to=" + ktName(h, r) + ", pendingCustomFlow=" + hasPendingCustomFlow()
                    + ", pendingStockEmoticonTabSwitch=" + hasPendingStockEmoticonTabSwitch() + ", activeCustomSession=" + ACTIVE_CUSTOM_EMOTICON_SESSION.get());
            return r;
        } catch (Throwable throwable) { logWarn("rewriteNavigationKeyboardType failed", throwable); return keyboardType; }
    }

    public static void onExpressionCorpusFooterTabClick(Object consumer, Object corpusItem) {
        if (consumer == null || corpusItem == null) return;
        try {
            restorePendingTabSwitchIfExpired();
            Handles h = handlesOf(consumer); if (h == null || !h.corpusItem.isInstance(corpusItem)) return;
            String name = ktName(h, h.corpusKt.get(corpusItem));
            if (!STOCK_EMOTICON_KEYBOARD_DATA.equals(name) || !ACTIVE_CUSTOM_EMOTICON_SESSION.get()) return;
            markPendingStockEmoticonTabSwitch();
            logInfo("onExpressionCorpusFooterTabClick: selectedType=" + name + ", pendingCustomFlow=" + hasPendingCustomFlow()
                    + ", activeCustomSession=" + ACTIVE_CUSTOM_EMOTICON_SESSION.get()
                    + ", pendingSourceKeyboard=" + (PENDING_STOCK_EMOTICON_TAB_SWITCH_KEYBOARD.get() != null));
        } catch (Throwable throwable) { logWarn("onExpressionCorpusFooterTabClick failed", throwable); }
    }

    public static void onKeyboardReady(Object wrapper, Object keyboard, Object viewDef, Object keyboardType) {
        if (keyboard == null || keyboardType == null) return;
        try {
            Handles h = handlesOf(keyboard); if (h == null) return;
            String name = ktName(h, keyboardType);
            boolean active = JASONDEV_SYMBOL_KEYBOARD_DATA.equals(name) && ACTIVE_CUSTOM_EMOTICON_KEYBOARDS.containsKey(keyboard);
            boolean pendingSwitch = hasPendingStockEmoticonTabSwitch();
            ACTIVE_CUSTOM_EMOTICON_SESSION.set(active);
            if (h.emoKb.isInstance(keyboard)) CURRENT_CUSTOM_EMOTICON_RENDER_MODE.put(keyboard, JASONDEV_SYMBOL_KEYBOARD_DATA.equals(name));
            logInfo("onKeyboardReady: type=" + name + ", activeCustomSession=" + active + ", keyboard=" + keyboard.getClass().getName());
            if (active) {
                CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD.set(keyboard); clearPendingStockEmoticonTabSwitch(); pendingCustomFlowUntilUptimeMs = 0L; return;
            }
            if (pendingSwitch && STOCK_EMOTICON_KEYBOARD_DATA.equals(name)) clearPendingStockEmoticonTabSwitch();
            CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD.set(null); ACTIVE_CUSTOM_EMOTICON_SESSION.set(false);
            if (h.emoKb.isInstance(keyboard)) restoreStockLayout(h, keyboard);
        } catch (Throwable throwable) { logWarn("onKeyboardReady failed", throwable); }
    }

    public static void onEmoticonKeyboardConstructed(Object keyboard) {
        if (keyboard == null || !hasPendingCustomFlow()) return;
        ACTIVE_CUSTOM_EMOTICON_KEYBOARDS.put(keyboard, Boolean.TRUE);
        CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD.set(keyboard);
    }

    public static void onEmoticonBodyReady(Object keyboard) {
        if (keyboard == null) return;
        try {
            Handles h = handlesOf(keyboard); if (h == null || !h.emoKb.isInstance(keyboard)) return;
            if (isCustomRenderMode(keyboard)) maybeInitBody(h, keyboard); else restoreStockLayout(h, keyboard);
        } catch (Throwable throwable) { logWarn("onEmoticonBodyReady failed", throwable); }
    }

    public static int resolveSelectedCategoryIndex(Object keyboard, Object categoryList) {
        if (!isActiveCustomKeyboard(keyboard)) return -1;
        try { Handles h = handlesOf(keyboard); return h == null ? -1 : clampCatIdx(catIdx(initialCategory(h, keyboard))); }
        catch (Throwable throwable) { logWarn("resolveSelectedCategoryIndex failed", throwable); return -1; }
    }

    public static String overrideCategoryNameFromIndex(Object keyboard, int categoryIndex) {
        return isActiveCustomKeyboard(keyboard) ? CUSTOM_EMOTICON_CATEGORY_KEYS[Math.max(0, Math.min(categoryIndex, CUSTOM_EMOTICON_CATEGORY_KEYS.length - 1))] : null;
    }

    public static boolean handleCategoryChange(Object keyboard, int categoryIndex, int reason) {
        if (!isActiveCustomKeyboard(keyboard)) return false;
        try {
            Handles h = handlesOf(keyboard); if (h == null) return false;
            CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD.set(keyboard);
            rememberCategory(h, keyboard, CUSTOM_EMOTICON_CATEGORY_KEYS[clampCatIdx(categoryIndex)]);
            return true;
        } catch (Throwable throwable) { logWarn("handleCategoryChange failed", throwable); return false; }
    }

    public static boolean handleCategoryBind(Object keyboard, Object recyclerView, String categoryName) {
        if (keyboard == null || recyclerView == null || categoryName == null || !isActiveCustomKeyboard(keyboard)) return false;
        try {
            Handles h = handlesOf(keyboard); if (h == null || !h.emoRv.isInstance(recyclerView)) return false;
            List<String> symbols = categorySymbols(h, keyboard, categoryName); if (symbols == null) return false;
            CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD.set(keyboard);
            rememberCategory(h, keyboard, CUSTOM_EMOTICON_CATEGORY_KEYS[clampCatIdx(catIdx(categoryName))]);
            ensureAdapterAttached(h, keyboard, recyclerView); h.rvSetItems.invoke(recyclerView, symbols);
            configureRvLayout(h, recyclerView, CUSTOM_EMOTICON_SPAN_COUNT, true);
            Object empty = h.emoEmpty.get(keyboard); boolean has = !symbols.isEmpty();
            if (recyclerView instanceof View rv) rv.setVisibility(has ? View.VISIBLE : View.GONE);
            if (empty instanceof View ev) ev.setVisibility(has ? View.GONE : View.VISIBLE);
            return true;
        } catch (Throwable throwable) { logWarn("handleCategoryBind failed", throwable); return false; }
    }

    public static boolean bindCustomViewHolder(Object adapter, Object viewHolder, int position) {
        if (adapter == null || viewHolder == null || !CUSTOM_EMOTICON_RECYCLER_ADAPTERS.containsKey(adapter)) return false;
        try {
            Handles h = handlesOf(adapter); if (h == null || !(h.vhItemView.get(viewHolder) instanceof View view)) return false;
            List<?> items = (List<?>) h.adItems.get(adapter);
            if (items == null || position < 0 || position >= items.size() || !(items.get(position) instanceof String symbol) || isBlank(symbol)) return false;
            if (view instanceof CustomEmoticonGlyphView gv) gv.bindSymbol(symbol);
            else if (view instanceof TextView tv) {
                tv.setContentDescription(symbol); tv.setIncludeFontPadding(false); tv.setTypeface(Typeface.DEFAULT);
                tv.setAllCaps(false); tv.setGravity(Gravity.CENTER); tv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                tv.setSingleLine(true); tv.setMinLines(1); tv.setMaxLines(1); tv.setLineSpacing(0f, 1f);
                tv.setTextColor(resolveCustomTextColors(tv.getContext())); tv.setTextScaleX(1f);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, resolveCustomTextSizePx(tv)); tv.setText(symbol);
            } else view.setContentDescription(symbol);
            Object clickConsumer = h.adClick.get(adapter);
            view.setOnClickListener(v -> invokeConsumer(h, clickConsumer, symbol));
            tightenCustomItemView(h, viewHolder); return true;
        } catch (Throwable throwable) { logWarn("bindCustomViewHolder failed", throwable); return false; }
    }

    public static int resolveCustomViewType(Object adapter, int position) {
        return adapter != null && CUSTOM_EMOTICON_RECYCLER_ADAPTERS.containsKey(adapter) ? CUSTOM_EMOTICON_ITEM_VIEW_TYPE : -1;
    }

    public static Object createCustomViewHolder(Object adapter, Object parentObject, int requestedViewType) {
        if (adapter == null || !(parentObject instanceof ViewGroup parent) || !CUSTOM_EMOTICON_RECYCLER_ADAPTERS.containsKey(adapter)) return null;
        try {
            Handles h = handlesOf(adapter); if (h == null) return null;
            CustomEmoticonGlyphView itemView = new CustomEmoticonGlyphView(parent.getContext());
            int heightPx = h.adHeight.getInt(adapter);
            ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, heightPx > 0 ? heightPx : ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 0); itemView.setLayoutParams(lp);
            itemView.setFocusable(true); itemView.setClickable(true);
            itemView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            Object vh = h.vhCtor == null ? null : h.vhCtor.newInstance(itemView);
            if (vh != null) tightenCustomItemView(h, vh);
            return vh;
        } catch (Throwable throwable) { logWarn("createCustomViewHolder failed", throwable); return null; }
    }

    private static void maybeInitBody(Handles h, Object kb) throws Throwable {
        Object rv = h.emoRvField.get(kb); if (rv == null || !h.emoRv.isInstance(rv)) return;
        applyCategoryIdentity(h, kb); configureRvLayout(h, rv, CUSTOM_EMOTICON_SPAN_COUNT, true);
        ensureAdapterAttached(h, kb, rv);
        String initial = initialCategory(h, kb); h.setEmoticons.invoke(kb, rv, initial);
        rememberCategory(h, kb, CUSTOM_EMOTICON_CATEGORY_KEYS[clampCatIdx(catIdx(initial))]);
    }

    private static void ensureAdapterAttached(Handles h, Object kb, Object rv) throws Throwable {
        if (h == null || kb == null || rv == null || !h.emoRv.isInstance(rv)) return;
        Object adapter = h.rvAdapter.get(rv);
        if (adapter == null || !CUSTOM_EMOTICON_RECYCLER_ADAPTERS.containsKey(adapter)) {
            h.rvAttach.invoke(rv, h.emoDesc.get(kb), h.clickCtor.newInstance(kb, 7));
        }
        markRecyclerAdapter(h, rv, true);
    }

    private static void restoreStockLayout(Handles h, Object kb) throws Throwable {
        Object rv = h == null || kb == null ? null : h.emoRvField.get(kb);
        if (rv != null && h.emoRv.isInstance(rv)) configureRvLayout(h, rv, h.rvSpan.getInt(rv), false);
    }

    private static void configureRvLayout(Handles h, Object rv, int span, boolean custom) throws Throwable {
        if (h == null || rv == null || !h.supRv.isInstance(rv)) return;
        Object lm = h.rvLm.get(rv); if (lm == null || !h.glm.isInstance(lm)) return;
        h.glmSpan.invoke(lm, span);
        if (custom && rv instanceof View v) {
            if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams lp && (lp.leftMargin != 0 || lp.rightMargin != 0)) {
                lp.leftMargin = 0; lp.rightMargin = 0; v.setLayoutParams(lp);
            }
            if (v.getPaddingLeft() != 0 || v.getPaddingRight() != 0) {
                v.setPadding(0, v.getPaddingTop(), 0, v.getPaddingBottom());
                v.setPaddingRelative(0, v.getPaddingTop(), 0, v.getPaddingBottom());
            }
            restoreAncestorClipping(v);
        }
        if (rv instanceof View v) { v.requestLayout(); v.invalidate(); }
        markRecyclerAdapter(h, rv, custom);
    }

    private static void markRecyclerAdapter(Handles h, Object rv, boolean custom) throws Throwable {
        if (h == null || rv == null || !h.supRv.isInstance(rv)) return;
        Object adapter = h.rvAdapter.get(rv); if (adapter == null) return;
        if (custom) {
            CUSTOM_EMOTICON_RECYCLER_ADAPTERS.put(adapter, Boolean.TRUE);
            if (rv instanceof View && h.emoAd.isInstance(adapter)) h.adSpace.setInt(adapter, 0);
        } else CUSTOM_EMOTICON_RECYCLER_ADAPTERS.remove(adapter);
    }

    private static void tightenCustomItemView(Handles h, Object vh) throws Throwable {
        if (h == null || vh == null || !h.vh.isInstance(vh) || !(h.vhItemView.get(vh) instanceof View view)) return;
        if (Boolean.TRUE.equals(CUSTOM_EMOTICON_CONFIGURED_ITEM_VIEWS.get(view))) return;
        view.setClipToOutline(false); view.setScaleX(1f); view.setScaleY(1f);
        view.setPadding(0, 0, 0, 0); view.setPaddingRelative(0, 0, 0, 0);
        view.setMinimumWidth(0); view.setMinimumHeight(0); view.setBackgroundColor(Color.TRANSPARENT);
        if (view instanceof TextView tv) {
            tv.setMinWidth(0); tv.setMinHeight(0); tv.setMinimumWidth(0); tv.setMinimumHeight(0);
            tv.setIncludeFontPadding(true); tv.setGravity(Gravity.CENTER); tv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tv.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE); tv.setText(""); tv.setTextScaleX(1f);
        }
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams lp
                && (lp.leftMargin != 0 || lp.topMargin != 0 || lp.rightMargin != 0 || lp.bottomMargin != 0)) {
            lp.setMargins(0, 0, 0, 0); view.setLayoutParams(lp);
        }
        CUSTOM_EMOTICON_CONFIGURED_ITEM_VIEWS.put(view, Boolean.TRUE); view.requestLayout(); view.invalidate();
    }

    private static ColorStateList resolveCustomTextColors(Context ctx) {
        if (ctx == null) return ColorStateList.valueOf(Color.WHITE);
        Object key = ctx.getTheme(); ColorStateList cached = key != null ? STOCK_EMOTICON_TEXT_COLORS_BY_THEME.get(key) : null;
        if (cached != null) return cached;
        ColorStateList c = null;
        try { if (LayoutInflater.from(ctx).inflate(STOCK_EMOTICON_ITEM_LAYOUT_RES_ID, null, false) instanceof TextView tv) c = tv.getTextColors(); } catch (Throwable ignored) {}
        if (c == null) c = themeColor(ctx, STOCK_EMOTICON_ITEM_TEXT_COLOR_ATTR_RES_ID);
        if (c == null) c = themeColor(ctx, android.R.attr.textColorPrimary);
        if (c == null) c = ColorStateList.valueOf(Color.WHITE);
        if (key != null) STOCK_EMOTICON_TEXT_COLORS_BY_THEME.put(key, c);
        return c;
    }

    private static ColorStateList themeColor(Context ctx, int attr) {
        TypedArray ta = ctx.obtainStyledAttributes(new int[] {attr});
        try { ColorStateList c = ta.getColorStateList(0); return c != null ? c : (ta.hasValue(0) ? ColorStateList.valueOf(ta.getColor(0, Color.WHITE)) : null); }
        finally { ta.recycle(); }
    }

    private static float resolveCustomTextSizePx(TextView tv) {
        if (tv == null) return 0f;
        ViewGroup.LayoutParams lp = tv.getLayoutParams();
        int h = lp != null && lp.height > 0 ? lp.height : (tv.getMeasuredHeight() > 0 ? tv.getMeasuredHeight() : tv.getHeight());
        int w = lp != null && lp.width > 0 ? lp.width : (tv.getMeasuredWidth() > 0 ? tv.getMeasuredWidth() : tv.getWidth());
        float fallback = tv.getContext() == null ? CUSTOM_EMOTICON_FALLBACK_TEXT_MIN_SIZE_DP
                : Math.round(CUSTOM_EMOTICON_FALLBACK_TEXT_MIN_SIZE_DP * tv.getContext().getResources().getDisplayMetrics().density);
        if (h <= 0 && w <= 0) return fallback;
        if (h <= 0) h = w; if (w <= 0) w = h;
        return Math.max(fallback, Math.max(1f, Math.min(w, h) * 0.92f) * 0.94f);
    }

    private static void restoreAncestorClipping(View view) {
        if (view == null) return; View cur = view;
        if (cur instanceof ViewGroup vg) { vg.setClipChildren(true); vg.setClipToPadding(true); }
        for (int i = 0; i < 8 && cur.getParent() instanceof ViewGroup p; i++) { p.setClipChildren(true); p.setClipToPadding(true); cur = p; }
    }

    private static void invokeConsumer(Handles h, Object c, Object v) {
        if (h == null || c == null || !h.consumer.isInstance(c)) return;
        try { h.accept.invoke(c, v); } catch (Throwable throwable) { logWarn("invokeConsumerAccept failed", throwable); }
    }

    public static void onHeaderCallbackAfter(Object receiver) {
        if (receiver == null) return;
        try {
            Handles h = handlesOf(receiver); if (h == null || !isActiveCustomKeyboard(receiver)) return;
            CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD.set(receiver); applyCategoryIdentity(h, receiver);
            Object rv = h.emoRvField.get(receiver);
            if (rv != null && h.emoRv.isInstance(rv)) configureRvLayout(h, rv, CUSTOM_EMOTICON_SPAN_COUNT, true);
            applyCustomHeader(h, receiver);
        } catch (Throwable throwable) { logWarn("onHeaderCallbackAfter failed", throwable); }
    }

    public static boolean shouldSkipHeaderStartEdgeUpdate(Object headerView) {
        return hasTrackedSessionKeyboard() && headerView instanceof View v && v.findViewById(CUSTOM_EMOTICON_HEADER_START_EDGE_VIEW_ID) == null;
    }

    public static boolean shouldSkipDetachedViewTransform(Object matrixObj, Object fromObj, Object toObj) {
        if (!hasTrackedSessionKeyboard() || !(matrixObj instanceof Matrix matrix)
                || !(fromObj instanceof View from) || !(toObj instanceof View to)
                || (from.isAttachedToWindow() && to.isAttachedToWindow())) return false;
        matrix.reset(); return true;
    }

    public static void onEmoticonRecyclerAdapterConstructed(Object adapter, Object clickConsumer) {
        if (adapter == null || clickConsumer == null) return;
        try {
            Handles h = handlesOf(clickConsumer);
            if (h != null && h.clickConsumer.isInstance(clickConsumer)
                    && isCustomEmoticonHistoryConsumerCase(h.clickCase.get(clickConsumer))
                    && isCustomRenderMode(h.clickRecv.get(clickConsumer))) {
                CUSTOM_EMOTICON_RECYCLER_ADAPTERS.put(adapter, Boolean.TRUE);
            }
        } catch (Throwable throwable) { logWarn("onEmoticonRecyclerAdapterConstructed failed", throwable); }
    }

    public static boolean interceptHistoryWrite(Object consumer, Object historyManager, String symbol) {
        if (consumer == null || historyManager == null || isBlank(symbol)) return false;
        try {
            Handles h = handlesOf(consumer);
            return h != null && interceptHistoryWriteForConsumer(consumer, historyManager, symbol,
                    h.clickConsumer, h.clickCase, h.clickRecv, h.emoCtx, h.emoHist);
        } catch (Throwable throwable) { logWarn("interceptHistoryWrite failed", throwable); return false; }
    }

    static boolean interceptHistoryWriteForConsumer(Object consumer, Object historyManager, String symbol,
            Class<?> consumerType, Field callbackCaseField, Field receiverField, Field contextField, Field sinkField)
            throws IllegalAccessException {
        if (consumer == null || !consumerType.isInstance(consumer) || historyManager == null || isBlank(symbol)) return false;
        Object cbCase = callbackCaseField.get(consumer); if (!isCustomEmoticonHistoryConsumerCase(cbCase)) return false;
        Object kb = receiverField.get(consumer); if (!isCustomRenderMode(kb)) return false;
        Object expectedSink = sinkField.get(kb);
        if (!(contextField.get(kb) instanceof Context ctx)) return false;
        return GboardCustomSymbolHistoryRedirect.write(cbCase, true, expectedSink, historyManager, () -> {
            try { storeCustomRecentSymbol(ctx, symbol); } catch (Throwable failure) { logWarn("custom history persistence failed", failure); }
        });
    }

    private static Object rewriteKeyboardTypeIfNeeded(Object kt, boolean toCustomWhenPending, boolean toStockWhenCustom) {
        if (kt == null) return null;
        try {
            Handles h = handlesOf(kt); if (h == null) return kt;
            String name = ktName(h, kt);
            if (JASONDEV_SYMBOL_KEYBOARD_DATA.equals(name)) {
                if (toStockWhenCustom) return buildAndLogRewrite(h, "custom->stock", name, STOCK_EMOTICON_KEYBOARD_DATA);
                if (toCustomWhenPending) return buildAndLogRewrite(h, "custom->canonical", name, JASONDEV_SYMBOL_KEYBOARD_DATA);
                return kt;
            }
            if (toCustomWhenPending && STOCK_EMOTICON_KEYBOARD_DATA.equals(name)) {
                return buildAndLogRewrite(h, hasPendingCustomFlow() ? "stock->custom" : "stock->canonical stock",
                        name, hasPendingCustomFlow() ? JASONDEV_SYMBOL_KEYBOARD_DATA : STOCK_EMOTICON_KEYBOARD_DATA);
            }
            return kt;
        } catch (Throwable throwable) { logWarn("rewriteKeyboardTypeIfNeeded failed", throwable); return kt; }
    }

    private static Object buildAndLogRewrite(Handles h, String tag, String from, String target) throws Throwable {
        Object r = h.kt(target); logInfo("rewriteKeyboardTypeIfNeeded: " + tag + ", from=" + from + ", to=" + ktName(h, r)); return r;
    }

    private static void applyCategoryIdentity(Handles h, Object receiver) throws Throwable {
        if (h == null || receiver == null) return;
        Object[] entries = new Object[CUSTOM_EMOTICON_CATEGORY_KEYS.length * 2];
        for (int i = 0; i < CUSTOM_EMOTICON_CATEGORY_KEYS.length; i++) { entries[i * 2] = i; entries[i * 2 + 1] = CUSTOM_EMOTICON_CATEGORY_KEYS[i]; }
        h.emoMap.set(receiver, h.intStrMapCtor.newInstance(entries, CUSTOM_EMOTICON_CATEGORY_KEYS.length));
    }

    private static void applyCustomHeader(Handles h, Object receiver) throws Throwable {
        Object ctrl = h.emoHdrCtrl.get(receiver); if (ctrl == null) return;
        int idx = clampCatIdx(catIdx(initialCategory(h, receiver))); Object mb = h.hdrMdlNew.invoke(null);
        h.hdrMdlStart.set(mb, buildHeaderItem(h, receiver, idx));
        for (int i = 0; i < CUSTOM_EMOTICON_CATEGORY_KEYS.length; i++) h.hdrMdlAdd.invoke(mb, buildHeaderItem(h, receiver, i));
        h.hdrMdlSel.set(mb, h.hdrSelCtor.newInstance(h.selMid, idx));
        h.hdrSetModel.invoke(ctrl, h.hdrMdlBuild.invoke(mb));
        Object sc = h.emoHdrScroll.get(receiver), beh = sc == null ? null : h.scrollBeh.get(sc);
        if (beh != null) h.scrollIdx.set(beh, idx);
        logInfo("applyCustomEmoticonHeader: selectedIndex=" + idx + ", selectedKey=" + CUSTOM_EMOTICON_CATEGORY_KEYS[idx]);
    }

    private static Object buildHeaderItem(Handles h, Object receiver, int idx) throws Throwable {
        Object ib = h.hdrItemNew.invoke(null); String key = CUSTOM_EMOTICON_CATEGORY_KEYS[idx];
        if (idx == 0) {
            Object img = h.hdrImgNew.invoke(null);
            h.hdrImgIcon.invoke(img, CUSTOM_EMOTICON_RECENTS_HEADER_ICON_RES_ID);
            h.hdrImgDesc.invoke(img, CUSTOM_EMOTICON_RECENTS_HEADER_CONTENT_DESCRIPTION_RES_ID);
            h.hdrImgSize.set(img, h.szSmall); h.hdrItemImg.set(ib, h.hdrImgBuild.invoke(img)); h.hdrItemType.set(ib, h.ctImg);
        } else {
            Object tb = h.hdrTxtNew.invoke(null); String label;
            try { label = resolveCustomEmoticonCategoryLabel(key, resolveLocale(h, receiver)); }
            catch (Throwable ignored) { label = categoryLabel(key, CUSTOM_EMOTICON_CATEGORY_LABELS_EN); }
            h.hdrTxtSet.invoke(tb, label); h.hdrTxtDesc.invoke(tb, label);
            h.hdrItemTxt.set(ib, h.hdrTxtBuild.invoke(tb)); h.hdrItemType.set(ib, h.ctText);
        }
        h.hdrItemCb.set(ib, h.hdrCbCtor.newInstance(SWITCH_KEYBOARD_KEYCODE, key));
        return h.hdrItemBuild.invoke(ib);
    }

    private static String initialCategory(Handles h, Object receiver) throws Throwable {
        String cur = CURRENT_CUSTOM_EMOTICON_CATEGORY_BY_KEYBOARD.get(receiver); Context ctx = extractContext(h, receiver);
        if (isValidCategoryKey(cur) && (!CUSTOM_CATEGORY_RECENTS.equals(cur) || !loadRecents(recentsPrefs(ctx)).isEmpty())) return cur;
        SharedPreferences prefs = recentsPrefs(ctx);
        if (prefs != null) {
            String stored = prefs.getString(CUSTOM_SYMBOL_LAST_CATEGORY_KEY, "");
            if (isValidCategoryKey(stored) && !CUSTOM_CATEGORY_RECENTS.equals(stored)) return stored;
        }
        String rem = LAST_NON_RECENTS_CUSTOM_EMOTICON_CATEGORY.get();
        if (!isBlank(rem) && !CUSTOM_CATEGORY_RECENTS.equals(rem)) return rem;
        return ctx != null && !loadRecents(recentsPrefs(ctx)).isEmpty() ? CUSTOM_CATEGORY_RECENTS : GboardAddSymbolsDataset.defaultCategoryKey();
    }

    private static void rememberCategory(Handles h, Object receiver, String key) throws Throwable {
        if (isBlank(key)) return;
        CURRENT_CUSTOM_EMOTICON_CATEGORY_BY_KEYBOARD.put(receiver, key);
        if (CUSTOM_CATEGORY_RECENTS.equals(key)) return;
        LAST_NON_RECENTS_CUSTOM_EMOTICON_CATEGORY.set(key);
        SharedPreferences prefs = recentsPrefs(extractContext(h, receiver));
        if (prefs != null) prefs.edit().putString(CUSTOM_SYMBOL_LAST_CATEGORY_KEY, key).apply();
    }

    private static boolean isValidCategoryKey(String k) { return CUSTOM_CATEGORY_RECENTS.equals(k) || GboardAddSymbolsDataset.isKnownCategoryKey(k); }
    private static int clampCatIdx(int i) { return i < 0 || i >= CUSTOM_EMOTICON_CATEGORY_KEYS.length ? 1 : i; }
    private static int catIdx(String n) {
        if (isBlank(n)) return 1; if (CUSTOM_CATEGORY_RECENTS.equals(n)) return 0;
        int idx = GboardAddSymbolsDataset.indexOf(n); return idx >= 0 ? idx + 1 : 1;
    }

    private static List<String> categorySymbols(Handles h, Object r, String name) throws Throwable {
        if (isBlank(name)) return null;
        if (catIdx(name) == 0) { Context ctx = extractContext(h, r); return ctx != null ? loadRecents(recentsPrefs(ctx)) : Collections.emptyList(); }
        List<String> syms = GboardAddSymbolsDataset.symbolsFor(name);
        return syms.isEmpty() ? GboardAddSymbolsDataset.symbolsFor(GboardAddSymbolsDataset.defaultCategoryKey()) : syms;
    }

    private static Context extractContext(Handles h, Object r) throws Throwable { return h != null && r != null && h.emoCtx.get(r) instanceof Context c ? c : null; }

    private static Locale resolveLocale(Handles h, Object r) {
        try {
            Context ctx = extractContext(h, r);
            Configuration cfg = ctx == null || ctx.getResources() == null ? null : ctx.getResources().getConfiguration();
            if (cfg == null) return Locale.ENGLISH;
            if (!cfg.getLocales().isEmpty() && cfg.getLocales().get(0) != null) return cfg.getLocales().get(0);
            return cfg.locale != null ? cfg.locale : Locale.ENGLISH;
        } catch (Throwable ignored) { return Locale.ENGLISH; }
    }

    private static String resolveCustomEmoticonCategoryLabel(String key, Locale locale) {
        try {
            boolean zh = false;
            if (locale != null) {
                String tag = isBlank(locale.toLanguageTag()) ? locale.getLanguage() : locale.toLanguageTag();
                if (!isBlank(tag)) { String n = tag.replace('_', '-').trim().toLowerCase(Locale.ROOT); zh = n.startsWith("zh") || n.startsWith("cmn"); }
            }
            return categoryLabel(key, zh ? CUSTOM_EMOTICON_CATEGORY_LABELS_ZH : CUSTOM_EMOTICON_CATEGORY_LABELS_EN);
        } catch (Throwable ignored) { return categoryLabel(key, CUSTOM_EMOTICON_CATEGORY_LABELS_EN); }
    }

    private static String categoryLabel(String key, String[] labels) {
        if (CUSTOM_CATEGORY_RECENTS.equals(key)) return labels[0];
        int idx = GboardAddSymbolsDataset.indexOf(key); return idx < 0 ? (key != null ? key : "") : labels[idx + 1];
    }

    private static SharedPreferences recentsPrefs(Context ctx) { return GboardPatchesSettings.credentialOnlyPreferencesOrNull(ctx, CUSTOM_SYMBOL_RECENTS_PREF); }

    private static void storeCustomRecentSymbol(Context ctx, String symbol) {
        SharedPreferences prefs = ctx == null || isBlank(symbol) ? null : recentsPrefs(ctx); if (prefs == null) return;
        List<String> recents = loadRecents(prefs); recents.remove(symbol); recents.add(0, symbol);
        while (recents.size() > CUSTOM_SYMBOL_RECENTS_LIMIT) recents.remove(recents.size() - 1);
        prefs.edit().putString(CUSTOM_SYMBOL_RECENTS_KEY, String.join(CUSTOM_SYMBOL_RECENTS_DELIMITER, recents)).apply();
    }

    private static List<String> loadRecents(SharedPreferences prefs) {
        List<String> res = new ArrayList<>(); String stored = prefs == null ? "" : prefs.getString(CUSTOM_SYMBOL_RECENTS_KEY, "");
        if (isBlank(stored)) return res;
        for (String item : stored.split(Pattern.quote(CUSTOM_SYMBOL_RECENTS_DELIMITER))) if (!isBlank(item) && !res.contains(item)) res.add(item);
        return res;
    }

    static boolean isCustomEmoticonHistoryConsumerCase(Object cbCase) { return cbCase instanceof Integer i && i == 7; }

    private static boolean containsCorpusType(Handles h, Object list, Object expectedKt) throws Throwable {
        if (!(list instanceof Iterable<?> it)) return false;
        for (Object item : it) {
            if (item == null || !h.corpusItem.isInstance(item)) continue;
            Object kt = h.corpusKt.get(item);
            if (JASONDEV_SYMBOL_KEYBOARD_DATA.equals(ktName(h, kt)) || Objects.equals(expectedKt, kt)) return true;
        }
        return false;
    }

    private static Object removeCorpusType(Handles h, Object list, String target) throws Throwable {
        if (!(list instanceof Iterable<?> it)) return list;
        ArrayList<Object> updated = new ArrayList<>(); boolean removed = false;
        for (Object item : it) {
            if (item != null && h.corpusItem.isInstance(item) && target.equals(ktName(h, h.corpusKt.get(item)))) { removed = true; continue; }
            updated.add(item);
        }
        return removed ? h.immListCopy.invoke(null, updated) : list;
    }

    private static Object buildCustomCorpusItem(Handles h, Object customKt) throws Throwable {
        Class<?> ext = Class.forName(EMOTICON_EXTENSION_INTERFACE_CLASS, false, h.cl);
        Object template = h.richItem.get(null);
        if (template == null || !h.corpusItem.isInstance(template)) throw new IllegalStateException("Missing target rich-symbol corpus template");
        Object b = h.corpusCopy.newInstance(template); h.corpusDefKt.invoke(b, customKt);
        h.corpusElig.set(b, h.immListCopy.invoke(null, Collections.singletonList(customKt)));
        h.corpusExt.set(b, ext); return h.corpusBuild.invoke(b);
    }

    private static Object appendImmutableList(Handles h, Object source, Object appended) throws Throwable {
        ArrayList<Object> updated = new ArrayList<>();
        if (source instanceof Iterable<?> it) for (Object item : it) updated.add(item);
        updated.add(appended); return h.immListCopy.invoke(null, updated);
    }

    private static Object lookupProviderClass(Handles h, Object r, Object reqType) throws Throwable {
        Object map = h.extProvMap.get(r);
        if (map instanceof Map<?, ?> m) return m.get(reqType);
        return map != null ? map.getClass().getMethod("get", Object.class).invoke(map, reqType) : null;
    }

    private static void injectProviderMapping(Handles h, Object r, Object reqType, Class<?> cls) throws Throwable {
        Object src = h.extProvMap.get(r); Map<Object, Object> copy = new HashMap<>();
        if (src instanceof Map<?, ?> m) for (Map.Entry<?, ?> e : m.entrySet()) copy.put(e.getKey(), e.getValue());
        else if (src != null && src.getClass().getMethod("entrySet").invoke(src) instanceof Iterable<?> it) {
            for (Object o : it) if (o instanceof Map.Entry<?, ?> e) copy.put(e.getKey(), e.getValue());
        }
        if (copy.containsKey(reqType)) return;
        copy.put(reqType, cls);
        Object b = h.mapBldCtor.newInstance(copy.size()); h.mapBldPut.invoke(b, copy); h.extProvMap.set(r, h.mapBldBuild.invoke(b));
    }

    private static Handles handlesOf(Object target) throws Throwable {
        ClassLoader cl = target == null ? null : target.getClass().getClassLoader(); if (cl == null) return null;
        synchronized (REFLECTION_BY_LOADER) { Handles h = REFLECTION_BY_LOADER.get(cl); if (h == null) REFLECTION_BY_LOADER.put(cl, h = new Handles(cl)); return h; }
    }

    private static boolean hasPendingCustomFlow() {
        if (SystemClock.uptimeMillis() > pendingCustomFlowUntilUptimeMs) { pendingCustomFlowUntilUptimeMs = 0L; return false; }
        return pendingCustomFlowUntilUptimeMs != 0L;
    }
    private static boolean hasTrackedSessionKeyboard() {
        restorePendingTabSwitchIfExpired(); Object kb = CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD.get();
        return kb != null && ACTIVE_CUSTOM_EMOTICON_KEYBOARDS.containsKey(kb) && isCustomRenderMode(kb);
    }

    private static void markPendingStockEmoticonTabSwitch() {
        Object kb = CURRENT_CUSTOM_EMOTICON_SESSION_KEYBOARD.get();
        PENDING_STOCK_EMOTICON_TAB_SWITCH_KEYBOARD.set(kb);
        PENDING_STOCK_EMOTICON_TAB_SWITCH_ACTIVE_SESSION.set(ACTIVE_CUSTOM_EMOTICON_SESSION.get());
        if (kb != null) {
            Boolean prev = CURRENT_CUSTOM_EMOTICON_RENDER_MODE.get(kb);
            PENDING_STOCK_EMOTICON_TAB_SWITCH_RENDER_MODE.set(prev != null ? prev : ACTIVE_CUSTOM_EMOTICON_KEYBOARDS.containsKey(kb));
            CURRENT_CUSTOM_EMOTICON_RENDER_MODE.put(kb, Boolean.FALSE);
        } else PENDING_STOCK_EMOTICON_TAB_SWITCH_RENDER_MODE.set(null);
        ACTIVE_CUSTOM_EMOTICON_SESSION.set(false);
        pendingStockEmoticonTabSwitchUntilUptimeMs = SystemClock.uptimeMillis() + PENDING_STOCK_EMOTICON_TAB_SWITCH_WINDOW_MS;
    }

    private static boolean hasPendingStockEmoticonTabSwitch() { restorePendingTabSwitchIfExpired(); return pendingStockEmoticonTabSwitchUntilUptimeMs != 0L; }

    private static void clearPendingStockEmoticonTabSwitch() {
        pendingStockEmoticonTabSwitchUntilUptimeMs = 0L;
        PENDING_STOCK_EMOTICON_TAB_SWITCH_KEYBOARD.set(null); PENDING_STOCK_EMOTICON_TAB_SWITCH_RENDER_MODE.set(null);
        PENDING_STOCK_EMOTICON_TAB_SWITCH_ACTIVE_SESSION.set(false);
    }

    private static void restorePendingTabSwitchIfExpired() {
        long until = pendingStockEmoticonTabSwitchUntilUptimeMs; if (until == 0L || until >= SystemClock.uptimeMillis()) return;
        pendingStockEmoticonTabSwitchUntilUptimeMs = 0L;
        Object kb = PENDING_STOCK_EMOTICON_TAB_SWITCH_KEYBOARD.getAndSet(null);
        Boolean rm = PENDING_STOCK_EMOTICON_TAB_SWITCH_RENDER_MODE.getAndSet(null);
        boolean active = PENDING_STOCK_EMOTICON_TAB_SWITCH_ACTIVE_SESSION.getAndSet(false);
        if (kb != null) { if (rm != null) CURRENT_CUSTOM_EMOTICON_RENDER_MODE.put(kb, rm); else CURRENT_CUSTOM_EMOTICON_RENDER_MODE.remove(kb); }
        ACTIVE_CUSTOM_EMOTICON_SESSION.set(active);
    }

    private static boolean isCustomRenderMode(Object kb) {
        if (kb == null) return false; restorePendingTabSwitchIfExpired();
        Boolean ex = CURRENT_CUSTOM_EMOTICON_RENDER_MODE.get(kb); return ex != null ? ex : ACTIVE_CUSTOM_EMOTICON_KEYBOARDS.containsKey(kb);
    }
    private static boolean isActiveCustomKeyboard(Object kb) { return kb != null && ACTIVE_CUSTOM_EMOTICON_KEYBOARDS.containsKey(kb) && isCustomRenderMode(kb); }

    private static String ktName(Handles h, Object kt) {
        if (kt == null || h == null) return null;
        try { return h.keyboardTypeNameField.get(kt) instanceof String s ? s : null; }
        catch (Throwable throwable) { logWarn("extractKeyboardTypeName failed", throwable); return null; }
    }
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private static String[] buildCustomCategoryKeys() {
        String[] keys = new String[GboardAddSymbolsDataset.CATEGORY_KEYS.length + 1]; keys[0] = CUSTOM_CATEGORY_RECENTS;
        System.arraycopy(GboardAddSymbolsDataset.CATEGORY_KEYS, 0, keys, 1, GboardAddSymbolsDataset.CATEGORY_KEYS.length); return keys;
    }

    private static String describeCorpusList(Handles h, Object list) {
        if (!(list instanceof Iterable<?> it)) return "<non-iterable>";
        List<String> values = new ArrayList<>();
        try { for (Object item : it) { values.add(item == null || !h.corpusItem.isInstance(item) ? String.valueOf(item) : ktName(h, h.corpusKt.get(item))); if (values.size() >= 12) break; } }
        catch (Throwable throwable) { return "<error:" + throwable.getClass().getSimpleName() + ">"; }
        return values.toString();
    }

    private static final class CustomEmoticonGlyphView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final Rect bounds = new Rect(); private final RectF glyphBounds = new RectF();
        private final ColorStateList textColors; private String symbol; private boolean dirty = true;
        private float dx, dy, px; private int lw = -1, lh = -1;

        CustomEmoticonGlyphView(Context ctx) {
            super(ctx); paint.setTypeface(Typeface.DEFAULT); paint.setTextAlign(Paint.Align.LEFT); paint.setTextScaleX(1f);
            textColors = resolveCustomTextColors(ctx); applyColor();
        }
        void bindSymbol(String v) { if (!Objects.equals(symbol, v)) { symbol = v; dirty = true; } applyColor(); setContentDescription(v); invalidate(); }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas); if (isBlank(symbol)) return; applyColor();
            int w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return;
            if (dirty || lw != w || lh != h) {
                float side = Math.max(1f, Math.min(w, h) * 0.92f), l = (w - side) / 2f, t = (h - side) / 2f;
                glyphBounds.set(l, t, l + side, t + side); float aw = glyphBounds.width(), ah = glyphBounds.height();
                paint.setTextSize(Math.max(1f, ah)); paint.getTextBounds(symbol, 0, symbol.length(), bounds);
                Paint.FontMetrics fm = paint.getFontMetrics();
                float tw = Math.max(1f, Math.max(bounds.width(), paint.measureText(symbol))), th = Math.max(1f, Math.max(bounds.height(), fm.descent - fm.ascent));
                px = Math.max(1f, paint.getTextSize() * Math.min(Math.min(aw / tw, ah / th), 1f));
                paint.setTextSize(px); paint.getTextBounds(symbol, 0, symbol.length(), bounds);
                dx = glyphBounds.centerX() - (bounds.width() / 2f) - bounds.left;
                dy = glyphBounds.centerY() - (bounds.height() / 2f) - bounds.top;
                lw = w; lh = h; dirty = false;
            }
            paint.setTextSize(px); canvas.drawText(symbol, dx, dy, paint);
        }
        private void applyColor() { paint.setColor(textColors == null ? Color.WHITE : textColors.getColorForState(getDrawableState(), textColors.getDefaultColor())); }
        @Override protected void drawableStateChanged() { super.drawableStateChanged(); applyColor(); }
        @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); restoreAncestorClipping(this); }
        @Override protected void onSizeChanged(int w, int h, int ow, int oh) { super.onSizeChanged(w, h, ow, oh); if (w != ow || h != oh) dirty = true; }
    }

    private static void logInfo(String msg) { Log.i(TAG, msg); }
    private static void logWarn(String msg, Throwable throwable) {
        if (WARNING_LOG_COUNTS.computeIfAbsent(msg, k -> new AtomicInteger(0)).getAndIncrement() < 3) Log.w(TAG, msg, throwable);
    }

    private static final class Handles {
        final ClassLoader cl;
        final Class<?> provRecvIfc, emoKb, emoRv, emoAd, supRv, vh, glm, corpusItem, consumer, clickConsumer;
        final Constructor<?> mapBldCtor, corpusCopy, intStrMapCtor, clickCtor, vhCtor, hdrCbCtor, hdrSelCtor;
        final Method mapBldPut, mapBldBuild, ktFromStr, corpusDefKt, corpusBuild, immListCopy, accept, rvAttach, rvSetItems,
                setEmoticons, hdrSetModel, hdrMdlNew, hdrMdlAdd, hdrMdlBuild, hdrItemNew, hdrItemBuild, hdrImgNew, hdrImgIcon,
                hdrImgDesc, hdrImgBuild, hdrTxtNew, hdrTxtSet, hdrTxtDesc, hdrTxtBuild, glmSpan;
        final Field keyboardTypeNameField, extProvMap, richItem, corpusKt, corpusElig, corpusExt, emoDesc, emoRvField,
                emoEmpty, emoCtx, emoHist, clickRecv, clickCase, adHeight, adSpace, adClick, adItems, rvAdapter, rvSpan,
                rvLm, vhItemView, emoMap, emoHdrCtrl, emoHdrScroll, hdrMdlSel, hdrMdlStart, hdrItemType, hdrItemImg,
                hdrItemTxt, hdrItemCb, hdrImgSize, scrollBeh, scrollIdx;
        final Object selMid, ctText, ctImg, szSmall;

        Handles(ClassLoader classLoader) throws Throwable {
            this.cl = classLoader;
            Class<?> keyboardTypeClass = Class.forName("qch", false, classLoader);
            provRecvIfc = Class.forName("pla", false, classLoader);
            supRv = Class.forName("android.support.v7.widget.RecyclerView", false, classLoader);
            vh = Class.forName("kr", false, classLoader);
            glm = Class.forName("android.support.v7.widget.GridLayoutManager", false, classLoader);
            Class<?> immutableMapBuilderClass = Class.forName("wnv", false, classLoader);
            Class<?> immList = Class.forName("wns", false, classLoader), intStrMap = Class.forName("wsw", false, classLoader);
            emoKb = Class.forName("com.google.android.apps.inputmethod.libs.search.emoticon.EmoticonKeyboardM2", false, classLoader);
            Class<?> emoticonRecyclerViewClass = Class.forName("com.google.android.apps.inputmethod.libs.search.emoticon.EmoticonRecyclerView", false, classLoader);
            emoRv = emoticonRecyclerViewClass; emoAd = Class.forName("jiu", false, classLoader);
            Class<?> descProv = Class.forName("jjn", false, classLoader);
            clickConsumer = Class.forName("jhc", false, classLoader);
            consumer = Class.forName("java.util.function.Consumer", false, classLoader);
            Class<?> hdrCtrl = Class.forName("gpk", false, classLoader), hdrScrollCtrl = Class.forName("gpz", false, classLoader),
                    hdrMdl = Class.forName("gpm", false, classLoader), hdrMdlBld = Class.forName("gpl", false, classLoader),
                    hdrItem = Class.forName("gph", false, classLoader), hdrItemBld = Class.forName("aaaa", false, classLoader),
                    hdrTxt = Class.forName("gpf", false, classLoader), hdrTxtBld = Class.forName("zmt", false, classLoader),
                    hdrImg = Class.forName("gpd", false, classLoader), hdrImgBld = Class.forName("ntv", false, classLoader),
                    hdrSel = Class.forName("gpo", false, classLoader), hdrSelType = Class.forName("gpn", false, classLoader),
                    hdrCt = Class.forName("gpb", false, classLoader), hdrCb = Class.forName("gpa", false, classLoader),
                    hdrSz = Class.forName("gpe", false, classLoader),
                    scrollBehavior = Class.forName("com.google.android.apps.inputmethod.libs.expression.header.StartElementScrollBehavior", false, classLoader),
                    extMgr = Class.forName("ohx", false, classLoader);
            corpusItem = Class.forName("ohn", false, classLoader);
            Class<?> corpusBld = Class.forName("ohl", false, classLoader), richProv = Class.forName("jpv", false, classLoader);

            mapBldCtor = ctor(immutableMapBuilderClass, int.class);
            mapBldPut = immutableMapBuilderClass.getDeclaredMethod("l", Map.class); mapBldPut.setAccessible(true);
            mapBldBuild = immutableMapBuilderClass.getDeclaredMethod("m"); mapBldBuild.setAccessible(true);
            ktFromStr = Class.forName("qaz", false, classLoader).getDeclaredMethod("ag", Object.class); ktFromStr.setAccessible(true);
            keyboardTypeNameField = keyboardTypeClass.getDeclaredField("m"); keyboardTypeNameField.setAccessible(true);

            extProvMap = f(extMgr, "c"); corpusKt = f(corpusItem, "c"); richItem = f(richProv, "a");
            corpusCopy = ctor(corpusBld, corpusItem); corpusDefKt = m(corpusBld, "b", keyboardTypeClass);
            corpusBuild = m(corpusBld, "a"); corpusElig = f(corpusBld, "a"); corpusExt = f(corpusBld, "c");
            immListCopy = m(immList, "o", Collection.class); intStrMapCtor = ctor(intStrMap, Object[].class, int.class);
            emoDesc = f(emoKb, "c"); emoRvField = f(emoKb, "e"); emoEmpty = f(emoKb, "q"); emoCtx = f(emoKb, "z");
            emoHist = f(emoKb, "b"); emoMap = f(emoKb, "m"); emoHdrCtrl = f(emoKb, "f"); emoHdrScroll = f(emoKb, "g");
            accept = m(consumer, "accept", Object.class); rvAttach = m(emoticonRecyclerViewClass, "aL", descProv, consumer);
            rvSetItems = m(emoticonRecyclerViewClass, "a", List.class); setEmoticons = m(emoKb, "D", emoticonRecyclerViewClass, String.class);
            clickCtor = ctor(clickConsumer, Object.class, int.class); clickRecv = f(clickConsumer, "a"); clickCase = f(clickConsumer, "$cid");
            adHeight = f(emoAd, "f"); adSpace = f(emoAd, "i"); adClick = f(emoAd, "e"); adItems = f(emoAd, "d");
            rvAdapter = f(supRv, "k"); vhCtor = ctor(vh, View.class); rvSpan = f(emoticonRecyclerViewClass, "ac");
            rvLm = f(supRv, "l"); vhItemView = f(vh, "a");
            hdrSetModel = m(hdrCtrl, "j", hdrMdl); hdrMdlNew = m(hdrMdl, "a"); hdrMdlAdd = m(hdrMdlBld, "b", hdrItem);
            hdrMdlBuild = m(hdrMdlBld, "a"); hdrMdlSel = f(hdrMdlBld, "b"); hdrMdlStart = f(hdrMdlBld, "a");
            hdrItemNew = m(hdrItem, "a"); hdrItemType = f(hdrItemBld, "a"); hdrItemBuild = m(hdrItemBld, "o");
            hdrItemImg = f(hdrItemBld, "b"); hdrItemTxt = f(hdrItemBld, "d"); hdrItemCb = f(hdrItemBld, "c");
            hdrImgNew = m(hdrImg, "a"); hdrImgIcon = m(hdrImgBld, "o", int.class); hdrImgDesc = m(hdrImgBld, "n", int.class);
            hdrImgSize = f(hdrImgBld, "b"); hdrImgBuild = m(hdrImgBld, "l"); hdrTxtNew = m(hdrTxt, "a");
            hdrTxtSet = m(hdrTxtBld, "i", String.class); hdrTxtDesc = m(hdrTxtBld, "f", String.class); hdrTxtBuild = m(hdrTxtBld, "e");
            hdrCbCtor = ctor(hdrCb, int.class, String.class); hdrSelCtor = ctor(hdrSel, hdrSelType, int.class);
            selMid = enumVal(hdrSelType, "MIDDLE"); ctText = enumVal(hdrCt, "TEXT");
            ctImg = enumVal(hdrCt, "IMAGE_RESOURCE"); szSmall = enumVal(hdrSz, "SMALL");
            scrollBeh = f(hdrScrollCtrl, "b"); scrollIdx = f(scrollBehavior, "h"); glmSpan = m(glm, "z", int.class);
        }

        Object kt(String name) throws Throwable { return ktFromStr.invoke(null, name); }
        private static Field f(Class<?> c, String n) throws NoSuchFieldException { Field r = GboardReflect.findField(c, n); if (r == null) throw new NoSuchFieldException(c.getName() + "#" + n); return r; }
        private static Method m(Class<?> c, String n, Class<?>... p) throws NoSuchMethodException { Method r = GboardReflect.findMethod(c, n, p); if (r == null) throw new NoSuchMethodException(c.getName() + "#" + n); return r; }
        private static Constructor<?> ctor(Class<?> c, Class<?>... p) throws NoSuchMethodException { Constructor<?> r = c.getDeclaredConstructor(p); r.setAccessible(true); return r; }
        @SuppressWarnings("rawtypes")
        private static Object enumVal(Class<?> cls, String name) { return Enum.valueOf((Class<? extends Enum>) cls.asSubclass(Enum.class), name); }
    }

    private static final class KeyboardProviderReceiverBridge implements InvocationHandler {
        private final Handles handles; private final Object originalKeyboardType, rewrittenKeyboardType, delegate;
        KeyboardProviderReceiverBridge(Handles h, Object origType, Object rewrittenType, Object delegate) {
            this.handles = h; this.originalKeyboardType = origType; this.rewrittenKeyboardType = rewrittenType; this.delegate = delegate;
        }
        @Override public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                String n = method.getName();
                if ("toString".equals(n)) return "KeyboardProviderReceiverBridge(" + delegate + ")";
                if ("hashCode".equals(n)) return System.identityHashCode(proxy);
                return "equals".equals(n) && proxy == (args != null && args.length > 0 ? args[0] : null);
            }
            Object[] bridged = args;
            if (args != null && args.length > 0 && args[0] != null && Objects.equals(ktName(handles, rewrittenKeyboardType), ktName(handles, args[0]))) {
                bridged = args.clone(); bridged[0] = originalKeyboardType;
            }
            try { return method.invoke(delegate, bridged); } catch (InvocationTargetException e) { throw e.getCause(); }
        }
    }
}
