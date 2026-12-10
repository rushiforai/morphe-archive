package app.template.extension.zalo.navigation;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import app.template.extension.zalo.appearance.CustomFont;
import app.template.extension.zalo.messages.FoldMessages;
import app.template.extension.zalo.settings.ZenPrefs;

public final class MessageProfileHeader {
    public static final float AVATAR_START_DP = 10f;
    public static final int AVATAR_SIZE_DP = 44;
    public static final int TITLE_SIZE_SP = 20;
    public static final int TITLE_GAP_DP = 14;

    public static Typeface titleTypeface(Context context) {
        Typeface face = android.os.Build.VERSION.SDK_INT >= 28
            ? Typeface.create(Typeface.DEFAULT, 750, false) : Typeface.DEFAULT_BOLD;
        return CustomFont.forMessageModule(context, face);
    }
    final View searchButton;
    private final FrameLayout search;
    private final LinearLayout row;
    private final View prompts;
    private final LinearLayout identity;
    private final View avatar;
    private final HeaderAvatarGif.AvatarSlot avatarSlot;
    private final TextView name;
    private final View pager;
    private final ViewGroup actionBar;
    private final int qrId;
    private final int addId;
    private final android.graphics.Rect identityBounds = new android.graphics.Rect();
    private final Method currentPage;
    private final Method messagesPage;
    private final Object tabModel;
    private final Field account;
    private final Field accountName;
    private final Field accountAvatar;
    private final Method bindAvatar;
    private final int buttonIndex;
    private final boolean searchClickable;
    private final CharSequence originalSearchDescription;
    private final Method openQrScanner;
    private final Object mainTab;
    private final java.util.Map<View, Integer> hiddenActionWidths = new java.util.IdentityHashMap<>();
    private final Method contactsPage;
    private final Method discoveryPage;
    private final Method timelinePage;
    private final Field personalPage;
    private Integer compactSearchWidth;
    private boolean compact;
    private boolean avatarOnlyMode;
    private boolean mergedActions;
    private FoldChrome.HeaderBackdrop avatarBackdrop;
    private android.graphics.drawable.Drawable originalHeaderBackground;
    private app.template.extension.zalo.navigation.liquidglass.LiquidGlassView headerGlass;
    private app.template.extension.zalo.navigation.liquidglass.LiquidGlassView searchGlass;
    private android.widget.ImageView searchGlyphView;
    private app.template.extension.zalo.navigation.liquidglass.LiquidGlassView qrGlass;
    private app.template.extension.zalo.navigation.liquidglass.LiquidGlassView addGlass;
    private View topGradient;
    private android.widget.ImageView moreMenuButton;
    private boolean hiddenQrByCompact;
    private boolean hiddenAddByCompact;
    private Boolean lastHeaderGlassDark;
    private long lastHeaderTintMs;
    private int targetHeaderGlassW = -1;
    private int currentHeaderGlassW = -1;
    private android.animation.ValueAnimator headerGlassMorphAnim;
    private app.template.extension.zalo.navigation.liquidglass.LiquidGlassView[] trailingGlassPills;
    private final int[] tmpParentLoc = new int[2];
    private final int[] tmpViewLoc = new int[2];
    private final int[] tmpSortLocA = new int[2];
    private final int[] tmpSortLocB = new int[2];
    private final java.util.ArrayList<View> tmpTrailing = new java.util.ArrayList<>(4);
    private final java.util.ArrayDeque<View> tmpQueue = new java.util.ArrayDeque<>(16);
    private long nextRefresh;
    private String avatarUrl;
    private String originalName;

    View avatarSlotView() { return avatarSlot; }
    View nameView() { return name; }
    boolean isAvatarOnly() { return avatarOnlyMode; }

    /** Widens the glass so it reaches past QR and the "+" button, making the header one bar. */
    private static void stretchBeyondField(View frame, View glass) {
        View actionBar = frame;
        for (int i = 0; i < 5 && actionBar.getParent() instanceof View; i++) {
            actionBar = (View) actionBar.getParent();
            if (actionBar.getClass().getName().endsWith("ActionBar")) break;
        }
        if (!(actionBar.getClass().getName().endsWith("ActionBar"))) return;
        android.content.res.Resources res = frame.getResources();
        String pkg = frame.getContext().getPackageName();
        View plus = actionBar.findViewById(res.getIdentifier("action_bar_plus_btn", "id", pkg));
        if (plus == null) return;
        Runnable stretch = () -> {
            int[] plusLoc = new int[2];
            int[] frameLoc = new int[2];
            plus.getLocationInWindow(plusLoc);
            frame.getLocationInWindow(frameLoc);
            // The capsule has to end where the last header button ends, plus a small breathing gap.
            int right = plusLoc[0] + plus.getWidth()
                + Math.round(6 * frame.getResources().getDisplayMetrics().density);
            int width = right - frameLoc[0];
            if (width <= frame.getWidth()) return;
            if (!(glass.getLayoutParams() instanceof FrameLayout.LayoutParams params)) return;
            if (params.width == width) return;
            params.width = width;
            glass.setLayoutParams(params);
        };
        glass.post(stretch);
        glass.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> stretch.run());
        frame.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> stretch.run());
    }

    /**
     * Layer 3: draws the signed-in identity over the bar - a round initial badge plus the account name. Everything
     * here is non-clickable, so a tap still lands on Zalo's own search bar and opens its default search.
     */
    private static void addIdentityOverlay(FrameLayout frame, Context context, boolean dark) {
        String name = selfName(context);
        if (TextUtils.isEmpty(name)) return;
        float density = context.getResources().getDisplayMetrics().density;

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(false);
        row.setFocusable(false);
        // Start after Zalo's magnifier so the badge never sits on top of it.
        row.setPadding(Math.round(48 * density), 0, Math.round(8 * density), 0);
        hideSearchHint(frame);

        TextView badge = new TextView(context);
        int badgeSize = Math.round(34 * density);
        android.graphics.drawable.GradientDrawable disk = new android.graphics.drawable.GradientDrawable();
        disk.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        disk.setColor(dark ? 0xFF2E4C77 : 0xFF2869A6);
        badge.setBackground(disk);
        badge.setGravity(Gravity.CENTER);
        badge.setTextSize(15);
        badge.setTextColor(0xFFFFFFFF);
        badge.setText(String.valueOf(name.trim().charAt(name.trim().lastIndexOf(' ') + 1)));
        badge.setClickable(false);
        badge.setFocusable(false);
        row.addView(badge, new LinearLayout.LayoutParams(badgeSize, badgeSize));

        TextView label = new TextView(context);
        label.setText(name);
        label.setTextSize(19);
        label.setTypeface(titleTypeface(context), Typeface.BOLD);
        label.setTextColor(dark ? 0xFFF3F6FC : 0xFF101B2C);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setClickable(false);
        label.setFocusable(false);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.leftMargin = Math.round(12 * density);
        row.addView(label, labelParams);

        frame.addView(row, 1, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /** The placeholder is replaced by the identity, so hide the "Tìm kiếm" hint while it is up. */
    private static void hideSearchHint(View view) {
        if (view instanceof android.widget.TextSwitcher switcher) {
            switcher.setVisibility(View.INVISIBLE);
            return;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                hideSearchHint(group.getChildAt(i));
            }
        }
    }

    /** Signed-in account name, read from the same model the stock header uses. */
    private static String selfName(Context context) {
        try {
            ClassLoader loader = context.getClassLoader();
            Object profile = Class.forName("nsb", false, loader).getField("M").get(null);
            if (profile == null) return null;
            Object name = profile.getClass().getField("d").get(profile);
            return name instanceof String text ? text : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
        }
    }

    /** One-shot dump of the stock header so layer 3 can reuse whatever identity views Zalo already has. */
    private static boolean headerDumped;

    private static void dumpHeaderIdentity(View search) {
        if (headerDumped) return;
        headerDumped = true;
        StringBuilder out = new StringBuilder();
        View actionBar = search;
        for (int i = 0; i < 4 && actionBar.getParent() instanceof View; i++) actionBar = (View) actionBar.getParent();
        collectIdentity(actionBar, out, 0);
        app.template.extension.zalo.buglog.ZenLog.i(app.template.extension.zalo.buglog.Patch.ZEN_NAVIGATION_BAR,
            "ZenHeaderIds", out.toString());
    }

    private static void collectIdentity(View view, StringBuilder out, int depth) {
        if (view == null || depth > 6) return;
        String name = "?";
        try {
            name = view.getResources().getResourceEntryName(view.getId());
        } catch (RuntimeException ignored) { }
        out.append(depth).append(':').append(view.getClass().getSimpleName()).append('#').append(name);
        if (view instanceof android.widget.TextView tv && tv.getText() != null) {
            out.append("=\"").append(tv.getText()).append('"');
        }
        out.append(" w=").append(view.getWidth()).append(' ');
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                collectIdentity(group.getChildAt(i), out, depth + 1);
            }
        }
    }

    /**
     * Layer 1: draws a glass surface <em>behind</em> Zalo's own search bar and nothing else. No view is moved, no
     * listener or clickable flag is touched, so the stock search tap keeps working while the look comes back.
     */
    static void decorateSearchBar(View search) {
        if (search == null) return;
        Context context = search.getContext();
        if (!ZenLiquidGlass.isActive(context)) return;
        // Zalo's search entry is a FrameLayout, so the glass can live inside it: no sibling is added, nothing in
        // the header is re-measured and no layout params of another container are touched.
        if (!(search instanceof FrameLayout frame)) return;
        if (DECORATED.containsKey(search)) return;
        DECORATED.put(search, Boolean.TRUE);

        View backdrop = ZenScrolls.findScrollable(search.getRootView());
        app.template.extension.zalo.navigation.liquidglass.LiquidGlassView glass;
        try {
            glass = ZenLiquidGlass.createSurface(context, backdrop != null ? backdrop : frame,
                ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
        } catch (RuntimeException | LinkageError failure) {
            return;
        }
        if (glass == null) return;
        glass.setClickable(false);
        glass.setFocusable(false);
        glass.setSoundEffectsEnabled(false);
        glass.setElevation(0f);
        // Layer 2: give the surface the same treatment as the other Zen glass, so it reads as a capsule instead of
        // a faint wash. Tint/stroke only - no layout, no interaction.
        boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(context);
        try {
            ZenLiquidGlass.applyLook(glass, context);
            glass.setCornerRadius(ZenLiquidGlass.dpf(context, ZenLiquidGlass.CAPSULE_RADIUS_DP));
            glass.setTints(dark ? 0x8C16223A : 0xB8FFFFFF,
                dark ? 0xD91C2433 : 0xE8FFFFFF,
                dark ? 0x73FFFFFF : 0x33000000);
            // Zalo paints the "Tìm kiếm" hint on the bar's background, which sits under this surface, so the
            // glass has to stay translucent enough for the hint to read through it.
            glass.setAlpha(0.58f);
        } catch (RuntimeException | LinkageError failure) {
            app.template.extension.zalo.buglog.ZenLog.swallowedOnce(
                app.template.extension.zalo.buglog.Patch.ZEN_NAVIGATION_BAR, "MessageProfileHeader",
                "search bar glass look failed", failure);
        }
        frame.addView(glass, 0, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // Layer 4: let the surface run past the search field so one capsule covers the magnifier, the field, QR and
        // "+". Drawing is allowed outside the field's bounds, and QR/+ are drawn after it, so they stay on top and
        // keep their own taps.
        frame.setClipChildren(false);
        if (frame.getParent() instanceof ViewGroup row) {
            row.setClipChildren(false);
            if (row.getParent() instanceof ViewGroup bar) bar.setClipChildren(false);
        }
        stretchBeyondField(frame, glass);
        addIdentityOverlay(frame, context, dark);
        dumpHeaderIdentity(frame);
    }

    private static final java.util.WeakHashMap<View, Boolean> DECORATED = new java.util.WeakHashMap<>();

    /**
     * Temporary switch: hand the messages header back to Zalo untouched so its search entry behaves stock.
     * The glass pill is decoration only from here; layers get added back one at a time once this is verified.
     */
    static final boolean STOCK_HEADER = false;

    static MessageProfileHeader create(View search, View button, View pager, ViewGroup actionBar, int qrId, int addId, Object mainTab) {
        if (STOCK_HEADER) return null;
        if (!(search instanceof FrameLayout) || !(search.getParent() instanceof LinearLayout)
                || button == null || button.getParent() != search.getParent() || pager == null) return null;
        try {
            return new MessageProfileHeader((FrameLayout) search, button, pager, actionBar, qrId, addId, mainTab);
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return null;
        }
    }

    private MessageProfileHeader(FrameLayout search, View button, View pager, ViewGroup actionBar, int qrId, int addId, Object mainTab) throws ReflectiveOperationException {
        this.search = search;
        this.pager = pager;
        this.actionBar = actionBar;
        this.qrId = qrId;
        this.addId = addId;
        this.mainTab = mainTab;
        openQrScanner = mainTab == null ? null : mainTab.getClass().getMethod("s6");
        searchButton = button;
        // Restored to Zalo's default: no listener override on the entry and the search container keeps its own
        // clickable flag, so the magnifier behaves exactly like in stock Zalo. The glass is decoration only.
        row = (LinearLayout) search.getParent();
        buttonIndex = row.indexOfChild(button);
        searchClickable = search.isClickable();
        originalSearchDescription = button.getContentDescription();
        prompts = search.getChildAt(0);
        Context context = search.getContext();
        ClassLoader loader = search.getClass().getClassLoader();
        Class<?> tabs = Class.forName("ykf", false, loader);
        tabModel = tabs.getMethod("h").invoke(null);
        messagesPage = tabs.getMethod("k");
        contactsPage = resolveOptionalMethod(tabs, "l");
        discoveryPage = resolveOptionalMethod(tabs, "e");
        timelinePage = resolveOptionalMethod(tabs, "n");
        personalPage = resolveOptionalField(tabs, "h");
        currentPage = pager.getClass().getMethod("getCurrentItem");
        account = Class.forName("nsb", false, loader).getField("M");
        accountName = account.getType().getField("d");
        accountAvatar = account.getType().getField("c");
        Class<?> avatarClass = Class.forName("com.zing.zalo.zdesign.component.Avatar", false, loader);
        bindAvatar = avatarClass.getMethod("g", List.class);
        avatar = (View) avatarClass.getConstructor(Context.class).newInstance(context);
        int avatarSize = size(AVATAR_SIZE_DP);
        avatarClass.getMethod("setSizeAvatar", int.class).invoke(avatar, avatarSize);
        name = new TextView(context);
        name.setTag("zen_message_header_name");
        avatarSlot = new HeaderAvatarGif.AvatarSlot(avatar, avatarSize);
        avatarSlot.setTag("zen_message_header_avatar");
        avatarSlot.setTranslationZ(size(2));
        avatarSlot.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) { }
        });
        avatarSlot.setContentDescription("Chạm để đổi avatar GIF");
        avatarSlot.setOnLongClickListener(null);
        avatarSlot.setLongClickable(false);
        avatarSlot.setOnClickListener(view -> {
            if (ZenPrefs.bool(view.getContext(), ZenPrefs.MESSAGES_AVATAR_GIF, true)) {
                HeaderAvatarGif.showOptions(view, avatarSlot::refresh);
            } else {
                openAccountPage(mainTab, loader, false);
            }
        });
        name.setOnClickListener(view -> openAccountPage(mainTab, loader, true));
        name.setOnLongClickListener(view ->
            app.template.extension.zalo.messages.ChatNamePopup.renameHeader(name, originalName));
        name.setTextSize(TITLE_SIZE_SP);
        name.setTypeface(titleTypeface(context));
        name.setSingleLine();
        name.setEllipsize(TextUtils.TruncateAt.END);
        identity = new LinearLayout(context);
        identity.setGravity(Gravity.CENTER_VERTICAL);
        identity.setPadding(size(AVATAR_START_DP), 0, size(4), 0);
        identity.addView(avatarSlot, new LinearLayout.LayoutParams(avatarSize, avatarSize));
        LinearLayout.LayoutParams namePlacement = new LinearLayout.LayoutParams(0, -2, 1);
        namePlacement.setMarginStart(size(TITLE_GAP_DP));
        identity.addView(name, namePlacement);
        identity.setVisibility(View.GONE);
        search.addView(identity, new FrameLayout.LayoutParams(-1, -1));
    }

    private static Method resolveOptionalMethod(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static Field resolveOptionalField(Class<?> type, String name) {
        try {
            return type.getField(name);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private String tabLabelForPage(Object page) {
        try {
            if (Objects.equals(page, messagesPage.invoke(tabModel))) return null;
            if (contactsPage != null && Objects.equals(page, contactsPage.invoke(tabModel))) return "Danh bạ";
            if (discoveryPage != null && Objects.equals(page, discoveryPage.invoke(tabModel))) return "Khám phá";
            if (timelinePage != null && Objects.equals(page, timelinePage.invoke(tabModel))) return "Nhật ký";
            if (personalPage != null && Objects.equals(page, personalPage.get(tabModel))) return "Cá nhân";
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return null;
    }

    private static void openAccountPage(Object mainTab, ClassLoader loader, boolean card) {
        try {
            if (mainTab == null) throw new IllegalStateException("MainTabView was not bound");
            Field navigator = Class.forName("tfw", false, loader).getDeclaredField("l");
            navigator.setAccessible(true);
            Object host = navigator.get(mainTab);
            if (host == null) throw new IllegalStateException("Main tab navigation is unavailable");
            if (card) {
                if (openScannerQrCard(mainTab, host, navigator, loader)) return;
                // Open on the activity stack, as Zalo does for QR entry points outside the profile.
                Object navigation = navigator.getType().getMethod("g").invoke(host);
                if (navigation == null) throw new IllegalStateException("Root navigation is unavailable");
                Class<?> qrMode = Class.forName("rok", false, loader);
                android.os.Bundle args = new android.os.Bundle();
                args.putSerializable("qrcode_type_view",
                    (java.io.Serializable) qrMode.getField("MY_QRCODE").get(null));
                Class<?> page = Class.forName("com.zing.zalo.ui.zviews.QRCodeViewerView", false, loader);
                navigation.getClass().getMethod("S0", Class.class, android.os.Bundle.class, int.class, boolean.class)
                    .invoke(navigation, page, args, 0, false);
            } else {
                String uid = (String) Class.forName("com.zing.zalocore.CoreUtility", false, loader)
                    .getField("i").get(null);
                if (TextUtils.isEmpty(uid)) return;
                Class.forName("cx10", false, loader).getMethod("l", navigator.getType(), String.class)
                    .invoke(null, host, uid);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError | org.json.JSONException failure) {
            app.template.extension.zalo.buglog.ZenLog.swallowedOnce(
                app.template.extension.zalo.buglog.Patch.ZEN_NAVIGATION_BAR, "MessageProfileHeader",
                card ? "Could not open own QR card" : "Could not open own profile", failure);
        }
    }

    private static boolean openScannerQrCard(Object mainTab, Object host, Field navigator, ClassLoader loader)
            throws ReflectiveOperationException, org.json.JSONException {
        Class<?> hostType = navigator.getType();
        Method config = Class.forName("vpl", false, loader).getMethod("k", String.class, String.class);
        String action = (String) config.invoke(null, "qr_scan_camera@my_qr@action", "");
        if (!TextUtils.isEmpty(action)) {
            String data = (String) config.invoke(null, "qr_scan_camera@my_qr@action_data", "");
            Class.forName("jh", false, loader).getMethod("r0", String.class, int.class, hostType,
                navigator.getDeclaringClass(), String.class, Class.forName("te", false, loader))
                .invoke(null, action, 4, host, mainTab, data, null);
            return true;
        }
        String url = (String) config.invoke(null, "qr_scan_camera@qr_wallet_url_my_qr",
            "https://h5.zdn.vn/zapps/2646373759294038927/view-qrcard/zprofile/");
        Object wallet = Class.forName("vsm", false, loader).getMethod("k").invoke(null);
        if (wallet == null || TextUtils.isEmpty(url)) return false;
        Field walletData = wallet.getClass().getDeclaredField("h");
        walletData.setAccessible(true);
        org.json.JSONObject defaults = (org.json.JSONObject) walletData.get(wallet);
        if (defaults == null) return false;
        org.json.JSONObject args = new org.json.JSONObject(defaults.toString());
        args.put("mpUrl", url);
        Class<?> miniApp = Class.forName("com.zing.zalo.libwebview.model.h5.MiniAppInfo", false, loader);
        Class<?> webView = Class.forName("com.zing.zalo.ui.zviews.WebBaseView", false, loader);
        Field companion = webView.getField("Companion");
        Class<?> entry = Class.forName("h7o", false, loader);
        companion.getType().getMethod("b", companion.getType(), hostType, miniApp, android.os.Bundle.class,
            entry, int.class).invoke(null, companion.get(null), host,
                miniApp.getConstructor(org.json.JSONObject.class).newInstance(args), null,
                entry.getField("T").get(null), 16);
        return true;
    }

    private int originalActionBarHeight = -1;
    private java.lang.reflect.Field actionBarHeightField;
    private java.lang.reflect.Method setActionBarHeightMethod;

    boolean update() {
        syncUnifiedHeaderHeight();
        Context context = search.getContext();
        try {
            Object activePage = currentPage.invoke(pager);
            boolean onMessagesPage = Objects.equals(activePage, messagesPage.invoke(tabModel));
            boolean showProfileHeader = ZenPrefs.customAvatar(context, ZenPrefs.MESSAGES_AVATAR) && onMessagesPage;
            if (showProfileHeader && (!compact || SystemClock.uptimeMillis() >= nextRefresh)) {
                nextRefresh = SystemClock.uptimeMillis() + 1000;
                Object profile = account.get(null);
                String title = profile == null ? null : (String) accountName.get(profile);
                String url = profile == null ? null : (String) accountAvatar.get(profile);
                if (!TextUtils.isEmpty(title)) {
                    avatarSlot.refresh();
                    originalName = title;
                    CharSequence displayName = app.template.extension.zalo.messages.ChatNamePopup.headerName(name.getContext(), title);
                    if (!TextUtils.equals(name.getText(), displayName)) name.setText(displayName);
                    if (!Objects.equals(avatarUrl, url)) {
                        bindAvatar.invoke(avatar, TextUtils.isEmpty(url) ? Collections.emptyList() : Collections.singletonList(url));
                        avatarUrl = url;
                    }
                    showProfileHeader = true;
                } else {
                    showProfileHeader = false;
                }
            }
            boolean glassActive = ZenLiquidGlass.isMessagesGlassActive(context);
            int targetNameColor = glassActive
                ? app.template.extension.zalo.ui.ZaloUi.primaryText(context,
                    app.template.extension.zalo.ui.ZaloUi.isDarkMode(context))
                : Color.WHITE;
            if (showProfileHeader && name.getCurrentTextColor() != targetNameColor) name.setTextColor(targetNameColor);
            setCompact(showProfileHeader);
            setMergedActions(compact && FoldMessages.isFoldWidth(pager));
            boolean avatarOnly = compact && FoldMessages.isFoldWidth(pager)
                && FoldMessages.isCompactColumn(pager)
                && actionBar.getWidth() <= size(FoldMessages.COMPACT_COLUMN_DP + 8);
            avatarOnlyMode = avatarOnly;
            updateCompactAvatar(avatarOnly);
            float collapse = compact && FoldMessages.isFoldWidth(pager)
                ? FoldMessages.Pane.collapseProgress(actionBar, actionBar.getWidth()) : 0f;
            float direction = actionBar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? 1f : -1f;
            name.setTranslationX(direction * avatarSlot.getWidth() * collapse);
            name.setAlpha(1f - collapse);
            if (compact && !avatarOnly) alignAvatar();
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            setCompact(false);
            setMergedActions(false);
            avatarOnlyMode = false;
        }
        updateHeaderBackground(compact);
        return compact;
    }

    private void syncUnifiedHeaderHeight() {
        if (actionBar == null || !isClassicActionBar(actionBar)) return;
        try {
            if (setActionBarHeightMethod == null || actionBarHeightField == null) {
                Class<?> barClass = Class.forName("com.zing.zalo.zview.actionbar.ActionBar", false,
                    actionBar.getClass().getClassLoader());
                actionBarHeightField = barClass.getDeclaredField("k");
                actionBarHeightField.setAccessible(true);
                setActionBarHeightMethod = barClass.getMethod("setActionBarHeight", int.class);
                originalActionBarHeight = actionBarHeightField.getInt(actionBar);
            }
            int target = ZenPrefs.stockAppearance(search.getContext())
                ? originalActionBarHeight
                : FoldMessages.settingsHeaderHeight(search.getContext());
            if (target > 0 && actionBarHeightField.getInt(actionBar) != target) {
                setActionBarHeightMethod.invoke(actionBar, target);
                actionBar.requestLayout();
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static boolean isClassicActionBar(View view) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if ("com.zing.zalo.zview.actionbar.ActionBar".equals(type.getName())) return true;
        }
        return false;
    }

    private void updateHeaderBackground(boolean enabled) {
        Context context = actionBar.getContext();
        if (ZenLiquidGlass.isMessagesGlassActive(context)) {
            android.graphics.drawable.Drawable currentBg = actionBar.getBackground();
            if (currentBg != null && !(currentBg instanceof android.graphics.drawable.ColorDrawable cd && cd.getColor() == Color.TRANSPARENT)) {
                FoldChrome.setHeaderBackground(actionBar, new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            }
            ZenLiquidGlass.clearOpaqueBackground(row);
            ZenLiquidGlass.clearOpaqueBackground(search);
            if (headerGlass == null && actionBar.getParent() instanceof ViewGroup parent) {
                int idx = Math.max(0, parent.indexOfChild(actionBar));
                topGradient = ZenLiquidGlass.createTopBlueGradient(context);
                if (parent instanceof FrameLayout) {
                    parent.addView(topGradient, idx, new FrameLayout.LayoutParams(0, 0));
                } else {
                    parent.addView(topGradient, idx, new ViewGroup.LayoutParams(0, 0));
                }
                int pillIdx = idx + 1;
                headerGlass = createHeaderPill(context, parent, pillIdx);
                searchGlass = createHeaderPill(context, parent, pillIdx);
                qrGlass = createHeaderPill(context, parent, pillIdx);
                addGlass = createHeaderPill(context, parent, pillIdx);
                trailingGlassPills = new app.template.extension.zalo.navigation.liquidglass.LiquidGlassView[] {
                    addGlass, qrGlass, searchGlass
                };
                lastHeaderGlassDark = null;
                lastHeaderTintMs = 0L;
            }
            if (headerGlass != null) {
                syncHeaderGlassBounds();
                float minZ = headerGlass.getElevation() + ZenLiquidGlass.dpf(context, 2f);
                if (actionBar.getElevation() < minZ) actionBar.setElevation(minZ);
                if (avatarSlot != null) {
                    float avZ = ZenLiquidGlass.dpf(context, 4f);
                    if (avatarSlot.getElevation() < avZ) avatarSlot.setElevation(avZ);
                }
            }
            boolean isDark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(context);
            long now = SystemClock.uptimeMillis();
            boolean darkChanged = lastHeaderGlassDark == null || lastHeaderGlassDark != isDark;
            if (darkChanged) {
                lastHeaderGlassDark = isDark;
                if (topGradient != null) ZenLiquidGlass.updateTopBlueGradient(topGradient, isDark);
            }
            if (darkChanged || (now - lastHeaderTintMs) >= 250L) {
                lastHeaderTintMs = now;
                int fgColor = app.template.extension.zalo.ui.ZaloUi.primaryText(context, isDark);
                int hintColor = app.template.extension.zalo.ui.ZaloUi.secondaryText(isDark);
                tintHeaderReadability(actionBar, fgColor, hintColor);
                clearHeaderTintTags(searchButton);
                tintHeaderReadability(searchButton, fgColor, hintColor);
                ensureSearchGlyph(fgColor);
            }
            return;
        }
        android.graphics.drawable.Drawable current = actionBar.getBackground();
        if (enabled) {
            if (FoldChrome.hasFoldHeaderBackground(actionBar)) return;
            originalHeaderBackground = current;
            avatarBackdrop = new FoldChrome.HeaderBackdrop(pager);
            FoldChrome.setHeaderBackground(actionBar, avatarBackdrop);
        } else if (avatarBackdrop != null && current == avatarBackdrop) {
            FoldChrome.setHeaderBackground(actionBar, originalHeaderBackground);
            avatarBackdrop = null;
            originalHeaderBackground = null;
        }
    }

    private app.template.extension.zalo.navigation.liquidglass.LiquidGlassView createHeaderPill(
            Context context, ViewGroup parent, int index) {
        // Use sibling pager as backdrop so invalidating the glass never loops on an ancestor.
        app.template.extension.zalo.navigation.liquidglass.LiquidGlassView pill =
            ZenLiquidGlass.createSurface(context, pager, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
        pill.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        // The glass must never take the tap: the native buttons underneath have to receive it.
        pill.setClickable(false);
        pill.setFocusable(false);
        pill.setSoundEffectsEnabled(false);
        if (parent instanceof FrameLayout) {
            parent.addView(pill, index, new FrameLayout.LayoutParams(0, 0));
        } else {
            parent.addView(pill, index, new ViewGroup.LayoutParams(0, 0));
        }
        return pill;
    }

    private void syncHeaderGlassBounds() {
        if (headerGlass == null || actionBar == null || !(headerGlass.getParent() instanceof ViewGroup parent)) return;
        if (actionBar.getVisibility() != View.VISIBLE || actionBar.getWidth() <= 0 || actionBar.getHeight() <= 0) {
            hideGlass(topGradient);
            hideGlass(headerGlass);
            hideGlass(searchGlass);
            hideGlass(qrGlass);
            hideGlass(addGlass);
            return;
        }
        int[] parentLoc = tmpParentLoc;
        int[] viewLoc = tmpViewLoc;
        parent.getLocationInWindow(parentLoc);
        int pillH = size(AVATAR_SIZE_DP);
        int circleSize = size(40);
        int circleGap = size(6);
        int sideMargin = size(8);

        int centerY;
        int avatarLeft = sideMargin;
        if (compact && avatarSlot != null && avatarSlot.isShown() && avatarSlot.getHeight() > 0) {
            avatarSlot.getLocationInWindow(viewLoc);
            centerY = (viewLoc[1] - parentLoc[1]) + avatarSlot.getHeight() / 2;
            avatarLeft = Math.max(0, viewLoc[0] - parentLoc[0]);
        } else {
            search.getLocationInWindow(viewLoc);
            centerY = (viewLoc[1] - parentLoc[1]) + search.getHeight() / 2;
            avatarLeft = sideMargin;
        }

        View qrView = qrId != 0 ? actionBar.findViewById(qrId) : null;
        View addView = addId != 0 ? actionBar.findViewById(addId) : null;
        boolean onContactsTab = !compact && isContactsTabActive();

        if (compact) {
            boolean isFold = FoldMessages.isFoldWidth(pager);
            // Messages tab:
            // - Rightmost circular glass button holds a vertical 3-dot (⋮) menu opening QR & (+).
            // - On Cover (!isFold): Search button sits as its own separate circular glass button to the left of (⋮).
            // - On Fold (isFold): Search icon stays inside the right end of LH-01 pill.
            hideGlass(qrGlass);
            if (qrView != null && qrView.getVisibility() == View.VISIBLE) {
                qrView.setVisibility(View.INVISIBLE);
                hiddenQrByCompact = true;
            }
            if (addView != null && addView.getVisibility() == View.VISIBLE) {
                addView.setVisibility(View.INVISIBLE);
                hiddenAddByCompact = true;
            }

            int menuX = actionBar.getWidth() - sideMargin - circleSize;
            int menuY = centerY - circleSize / 2;
            placePill(addGlass, menuX, menuY, circleSize, circleSize);
            ensureMoreMenuButton(parent, menuX, menuY, circleSize, qrView, addView);

            int pillRight = menuX - circleGap;
            if (!isFold && searchButton != null) {
                int searchX = menuX - circleGap - circleSize;
                // One glass surface only: the pill runs to the menu button and the magnifier sits inside its
                // right end, so the search no longer has a circle of its own.
                hideGlass(searchGlass);
                if (searchButton.getVisibility() != View.VISIBLE) searchButton.setVisibility(View.VISIBLE);
                if (searchButton.getBackground() != null) searchButton.setBackground(null);
                centerAnchor(searchButton, parentLoc, searchX + circleSize / 2f, centerY);
                placeSearchGlyph(searchX, menuY, circleSize);
                pillRight = menuX - circleGap;
            } else {
                hideGlass(searchGlass);
                if (searchGlyphView != null) searchGlyphView.setVisibility(View.GONE);
            }

            int targetW = (avatarOnlyMode || name.getVisibility() != View.VISIBLE)
                ? pillH : Math.max(pillH, pillRight - avatarLeft);
            if (isFold && searchButton != null) {
                // Fold keeps the magnifier inside the pill: widen the bar so it wraps the icon and drop Zalo's
                // own circular ripple, which was the only thing showing as a ring around it.
                targetW += size(12);
                if (searchButton.getBackground() != null) searchButton.setBackground(null);
            }
            app.template.extension.zalo.buglog.ZenLog.i(app.template.extension.zalo.buglog.Patch.ZEN_NAVIGATION_BAR, "ZenHeader", "compact=" + compact + " isFold=" + isFold + " searchBtn=" + (searchButton == null ? "null" : searchButton.getClass().getSimpleName() + "#" + searchButton.getId()) + " barW=" + actionBar.getWidth() + " avatarLeft=" + avatarLeft + " pillRight=" + pillRight + " targetW=" + targetW + " searchGlassVis=" + (searchGlass == null ? "null" : String.valueOf(searchGlass.getVisibility())));
            int pillTop = centerY - pillH / 2;
            applyHeaderPillMorph(avatarLeft, pillTop, targetW, pillH);

            if (isFold && searchButton != null) {
                if (searchButton.getVisibility() != View.VISIBLE) searchButton.setVisibility(View.VISIBLE);
                searchButton.getLocationInWindow(viewLoc);
                float baseCx = (viewLoc[0] - parentLoc[0]) - searchButton.getTranslationX() + searchButton.getWidth() / 2f;
                float baseCy = (viewLoc[1] - parentLoc[1]) - searchButton.getTranslationY() + searchButton.getHeight() / 2f;
                float targetCx = (avatarLeft + targetW) - size(20);
                float sx = targetCx - baseCx;
                float sy = centerY - baseCy;
                if (Math.abs(searchButton.getTranslationX() - sx) > 0.5f) searchButton.setTranslationX(sx);
                if (Math.abs(searchButton.getTranslationY() - sy) > 0.5f) searchButton.setTranslationY(sy);
            }
        } else if (onContactsTab) {
            restoreCompactHiddenButtons(qrView, addView);
            // Contacts tab: Search circle on far left + Title/Search pill in center + Friend Requests circle on far right.
            hideGlass(moreMenuButton);
            hideGlass(qrGlass);
            int leftCircleX = sideMargin;
            int rightCircleX = actionBar.getWidth() - sideMargin - circleSize;
            int circleY = centerY - circleSize / 2;

            placePill(searchGlass, leftCircleX, circleY, circleSize, circleSize);
            if (searchButton != null && searchButton.isShown() && searchButton.getWidth() > 0) {
                centerAnchor(searchButton, parentLoc, leftCircleX + circleSize / 2f, centerY);
            }

            java.util.ArrayList<View> trailing = collectTrailingButtons(parentLoc[0], leftCircleX + circleSize);
            View friendReqBtn = trailing.isEmpty() ? null : trailing.get(0);
            if (friendReqBtn != null && friendReqBtn.isShown()) {
                placePill(addGlass, rightCircleX, circleY, circleSize, circleSize);
                centerAnchor(friendReqBtn, parentLoc, rightCircleX + circleSize / 2f, centerY);
            } else {
                hideGlass(addGlass);
            }

            int pillLeft = leftCircleX + circleSize + circleGap;
            int pillRight = (friendReqBtn != null && friendReqBtn.isShown())
                ? (rightCircleX - circleGap) : (actionBar.getWidth() - sideMargin);
            applyHeaderPillMorph(pillLeft, centerY - pillH / 2, Math.max(pillH, pillRight - pillLeft), pillH);
        } else {
            restoreCompactHiddenButtons(qrView, addView);
            // Other tabs (Discovery / Timeline / Personal / Universal Search):
            hideGlass(moreMenuButton);
            if (searchButton != null && (searchButton.getTranslationX() != 0f || searchButton.getTranslationY() != 0f)) {
                searchButton.setTranslationX(0f);
                searchButton.setTranslationY(0f);
            }
            java.util.ArrayList<View> anchors = collectTrailingButtons(parentLoc[0], avatarLeft + pillH);
            app.template.extension.zalo.navigation.liquidglass.LiquidGlassView[] pills = trailingGlassPills;
            int cursorRight = actionBar.getWidth() - sideMargin;
            if (pills != null) {
                for (int i = 0; i < pills.length; i++) {
                    app.template.extension.zalo.navigation.liquidglass.LiquidGlassView pill = pills[i];
                    View anchor = i < anchors.size() ? anchors.get(i) : null;
                    if (anchor == null || !anchor.isShown() || anchor.getWidth() <= 0 || anchor.getHeight() <= 0) {
                        hideGlass(pill);
                        continue;
                    }
                    int x = cursorRight - circleSize;
                    int y = centerY - circleSize / 2;
                    placePill(pill, x, y, circleSize, circleSize);
                    centerAnchor(anchor, parentLoc, x + circleSize / 2f, centerY);
                    cursorRight = x - circleGap;
                }
            }
            applyHeaderPillMorph(avatarLeft, centerY - pillH / 2, Math.max(pillH, cursorRight - avatarLeft), pillH);
        }

        if (topGradient != null) {
            int gradBottom = centerY + pillH / 2;
            int gradWidth = FoldMessages.isFoldWidth(pager) && parent.getWidth() > 0
                ? parent.getWidth() : actionBar.getWidth();
            placePill(topGradient, 0, 0, gradWidth, gradBottom);
        }
    }

    private void restoreCompactHiddenButtons(View qrView, View addView) {
        if (hiddenQrByCompact) {
            hiddenQrByCompact = false;
            if (qrView != null && qrView.getVisibility() == View.INVISIBLE) qrView.setVisibility(View.VISIBLE);
        }
        if (hiddenAddByCompact) {
            hiddenAddByCompact = false;
            if (addView != null && addView.getVisibility() == View.INVISIBLE) addView.setVisibility(View.VISIBLE);
        }
    }

    private void centerAnchor(View anchor, int[] parentLoc, float targetCx, float targetCy) {
        anchor.getLocationInWindow(tmpViewLoc);
        float baseCx = (tmpViewLoc[0] - parentLoc[0]) - anchor.getTranslationX() + anchor.getWidth() / 2f;
        float baseCy = (tmpViewLoc[1] - parentLoc[1]) - anchor.getTranslationY() + anchor.getHeight() / 2f;
        float sx = targetCx - baseCx;
        float sy = targetCy - baseCy;
        if (Math.abs(anchor.getTranslationX() - sx) > 0.5f) anchor.setTranslationX(sx);
        if (Math.abs(anchor.getTranslationY() - sy) > 0.5f) anchor.setTranslationY(sy);
    }

    /** Makes a decorative layer invisible to input so the native view underneath receives the tap. */
    private static void passThrough(View view) {
        if (view == null) return;
        if (view.isClickable()) view.setClickable(false);
        if (view.isFocusable()) view.setFocusable(false);
        view.setOnClickListener(null);
        view.setOnTouchListener(null);
    }

    private void applyHeaderPillMorph(int left, int top, int targetW, int pillH) {
        // Decoration only: every Zen glass shape and glyph must let the touch fall through to Zalo's own views, so
        // the stock search field keeps handling the tap.
        passThrough(headerGlass);
        passThrough(searchGlass);
        passThrough(qrGlass);
        passThrough(addGlass);
        passThrough(searchGlyphView);
        if (targetHeaderGlassW < 0 || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
            targetHeaderGlassW = targetW;
            currentHeaderGlassW = targetW;
        } else if (Math.abs(targetHeaderGlassW - targetW) > 4) {
            int startW = currentHeaderGlassW > 0 ? currentHeaderGlassW : targetW;
            targetHeaderGlassW = targetW;
            if (headerGlassMorphAnim != null) headerGlassMorphAnim.cancel();
            final int animLeft = left;
            final int animTop = top;
            final int animH = pillH;
            headerGlassMorphAnim = android.animation.ValueAnimator.ofInt(startW, targetW);
            headerGlassMorphAnim.setDuration(210L);
            headerGlassMorphAnim.setInterpolator(new android.view.animation.DecelerateInterpolator(2.2f));
            headerGlassMorphAnim.addUpdateListener(va -> {
                currentHeaderGlassW = (int) va.getAnimatedValue();
                placePill(headerGlass, animLeft, animTop, currentHeaderGlassW, animH);
            });
            headerGlassMorphAnim.start();
        }
        int drawW = (headerGlassMorphAnim != null && headerGlassMorphAnim.isRunning() && currentHeaderGlassW > 0)
            ? currentHeaderGlassW : targetW;
        placePill(headerGlass, left, top, drawW, pillH);
    }

    private boolean isContactsTabActive() {
        try {
            if (contactsPage != null && mainTab != null) {
                Object page = contactsPage.invoke(mainTab);
                if (page instanceof View v && v.isShown()) return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    private void ensureMoreMenuButton(ViewGroup parent, int x, int y, int circleSize, View qrView, View addView) {
        Context ctx = actionBar.getContext();
        boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(ctx);
        int dotColor = app.template.extension.zalo.ui.ZaloUi.primaryText(ctx, dark);
        if (moreMenuButton == null) {
            moreMenuButton = new android.widget.ImageView(ctx);
            moreMenuButton.setScaleType(android.widget.ImageView.ScaleType.CENTER);
            moreMenuButton.setContentDescription("Thêm tuỳ chọn");
            moreMenuButton.setElevation(ZenLiquidGlass.dpf(ctx, 10f));
            moreMenuButton.setImageDrawable(createVerticalDotsDrawable(ctx, dotColor));
            moreMenuButton.setTag(HEADER_TINT_TAG, dotColor);
            if (parent instanceof FrameLayout) {
                parent.addView(moreMenuButton, new FrameLayout.LayoutParams(circleSize, circleSize));
            } else {
                parent.addView(moreMenuButton, new ViewGroup.LayoutParams(circleSize, circleSize));
            }
        } else if (!Integer.valueOf(dotColor).equals(moreMenuButton.getTag(HEADER_TINT_TAG))) {
            moreMenuButton.setTag(HEADER_TINT_TAG, dotColor);
            moreMenuButton.setImageDrawable(createVerticalDotsDrawable(ctx, dotColor));
        }
        moreMenuButton.setOnClickListener(v -> showHeaderMorePopup(v, qrView, addView));
        placePill(moreMenuButton, x, y, circleSize, circleSize);
    }

    private static android.graphics.drawable.Drawable createVerticalDotsDrawable(Context ctx, int color) {
        int sz = ZenLiquidGlass.dp(ctx, 20);
        return new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            { p.setColor(color); p.setStyle(android.graphics.Paint.Style.FILL); }
            @Override public int getIntrinsicWidth() { return sz; }
            @Override public int getIntrinsicHeight() { return sz; }
            @Override public void draw(android.graphics.Canvas c) {
                android.graphics.Rect b = getBounds();
                float cx = b.exactCenterX();
                float cy = b.exactCenterY();
                float r = sz * 0.105f;
                float gap = sz * 0.28f;
                c.drawCircle(cx, cy - gap, r, p);
                c.drawCircle(cx, cy, r, p);
                c.drawCircle(cx, cy + gap, r, p);
            }
            @Override public void setAlpha(int a) { p.setAlpha(a); }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private void showHeaderMorePopup(View anchor, View qrView, View addView) {
        Context ctx = anchor.getContext();
        boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(ctx);
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(dark ? 0xEA1C2433 : 0xF2FFFFFF);
        bg.setCornerRadius(ZenLiquidGlass.dpf(ctx, 18f));
        bg.setStroke(Math.max(1, size(1)), dark ? 0x44FFFFFF : 0x26000000);
        card.setBackground(bg);
        int pad = size(6);
        card.setPadding(pad, pad, pad, pad);

        android.widget.PopupWindow popup = new android.widget.PopupWindow(
            card, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setElevation(ZenLiquidGlass.dpf(ctx, 12f));
        popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);

        if (qrView != null) {
            card.addView(buildPopupRow(ctx, "Quét mã QR", dark, () -> {
                popup.dismiss();
                if (!triggerHiddenAction(qrView)) openQr();
            }));
        }
        if (addView != null) {
            card.addView(buildPopupRow(ctx, "Thêm bạn / Tạo nhóm (+)", dark, () -> {
                popup.dismiss();
                triggerHiddenAction(addView);
            }));
        }
        if (card.getChildCount() > 0) {
            popup.showAsDropDown(anchor, -size(120), size(6));
        }
    }

    private boolean triggerHiddenAction(View target) {
        if (target == null) return false;
        int prevVis = target.getVisibility();
        float prevAlpha = target.getAlpha();
        Integer restoredW = hiddenActionWidths.remove(target);
        if (restoredW != null) setActionWidth(target, restoredW);
        if (prevVis != View.VISIBLE) {
            target.setAlpha(0f);
            target.setVisibility(View.VISIBLE);
        }
        boolean handled = false;
        try {
            if (target.hasOnClickListeners() && target.performClick()) {
                handled = true;
            } else if (target instanceof ViewGroup vg) {
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View ch = vg.getChildAt(i);
                    if (ch.isClickable() && ch.performClick()) {
                        handled = true;
                        break;
                    }
                }
            }
            if (!handled) handled = target.callOnClick();
        } finally {
            if (prevVis != View.VISIBLE) {
                target.setVisibility(prevVis);
                target.setAlpha(prevAlpha);
            }
            if (restoredW != null) hideAction(target);
        }
        return handled;
    }

    private TextView buildPopupRow(Context ctx, String label, boolean dark, Runnable action) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(app.template.extension.zalo.ui.ZaloUi.primaryText(ctx, dark));
        tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14f);
        tv.setPadding(size(14), size(10), size(14), size(10));
        tv.setOnClickListener(v -> action.run());
        return tv;
    }

    private static void placePill(View pill, int x, int y, int w, int h) {
        if (pill == null) return;
        if (w <= 0 || h <= 0) {
            hideGlass(pill);
            return;
        }
        if (pill.getVisibility() != View.VISIBLE) {
            pill.setVisibility(View.VISIBLE);
            if (pill instanceof app.template.extension.zalo.navigation.liquidglass.LiquidGlassView
                    && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                pill.animate().cancel();
                pill.setAlpha(0f);
                pill.setScaleX(0.86f);
                pill.setScaleY(0.86f);
                pill.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(170L)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(2.0f))
                    .start();
            }
        }
        ViewGroup.LayoutParams lp = pill.getLayoutParams();
        if (lp.width != w || lp.height != h) {
            lp.width = w;
            lp.height = h;
            pill.setLayoutParams(lp);
        }
        if (pill.getX() != x) pill.setX(x);
        if (pill.getY() != y) pill.setY(y);
        // Zalo's own header buttons live inside the action bar, which is a sibling added before these pills, so
        // the pill painted over the search icon and left a blank circle. Push the glass behind it.
        if (pill.getTranslationZ() != -1f) pill.setTranslationZ(-1f);
        // Zalo's own header buttons live inside the action bar, which is a sibling added before these pills, so
        // the pill painted over the search icon and left a blank white circle. Push the glass behind it.
        if (pill.getTranslationZ() != -1f) pill.setTranslationZ(-1f);
    }

    private static void hideGlass(View pill) {
        if (pill != null && pill.getVisibility() != View.GONE) pill.setVisibility(View.GONE);
    }

    private java.util.ArrayList<View> collectTrailingButtons(int parentWinX, int minXInParent) {
        tmpTrailing.clear();
        tmpQueue.clear();
        int maxBtnW = size(56);
        tmpQueue.add(actionBar);
        while (!tmpQueue.isEmpty()) {
            View v = tmpQueue.poll();
            if (v == null || !v.isShown() || v == avatarSlot || v == name) continue;
            if ("zen_message_header_avatar".equals(v.getTag())) continue;
            boolean isBtn = (v instanceof android.widget.ImageView || v.isClickable())
                && v != search && v != row && v != actionBar
                && v.getWidth() > 0 && v.getWidth() <= maxBtnW
                && v.getHeight() > 0 && v.getHeight() <= maxBtnW;
            if (isBtn) {
                v.getLocationInWindow(tmpViewLoc);
                int baseX = (tmpViewLoc[0] - parentWinX) - Math.round(v.getTranslationX());
                if (baseX >= minXInParent) {
                    tmpTrailing.add(v);
                    continue;
                }
            }
            if (v instanceof ViewGroup vg && v != search) {
                for (int i = 0; i < vg.getChildCount(); i++) {
                    tmpQueue.add(vg.getChildAt(i));
                }
            }
        }
        // Sort right-to-left by untranslated X coordinate so cursorRight packs them cleanly from the right edge.
        if (tmpTrailing.size() > 1) {
            tmpTrailing.sort((a, b) -> {
                a.getLocationInWindow(tmpSortLocA);
                b.getLocationInWindow(tmpSortLocB);
                int xa = tmpSortLocA[0] - Math.round(a.getTranslationX());
                int xb = tmpSortLocB[0] - Math.round(b.getTranslationX());
                return Integer.compare(xb, xa);
            });
        }
        return tmpTrailing;
    }

    private static final int HEADER_TINT_TAG = 0x7e0f0561;

    /** Drops the "already tinted" marks so a subtree is re-tinted with the current theme colour. */
    private static void clearHeaderTintTags(View view) {
        if (view == null) return;
        if (view.getTag(HEADER_TINT_TAG) != null) view.setTag(HEADER_TINT_TAG, null);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) clearHeaderTintTags(group.getChildAt(i));
        }
    }

    /**
     * Zalo's search entry has no icon of its own ({@code RedDotImageButton} with an empty drawable), so the glass
     * circle rendered blank. Draw the magnifier inside the pill Zen owns and catch the tap there, because the
     * native button sits behind it.
     */
    private void ensureSearchGlyph(int color) {
        if (searchGlass == null) return;
        if (searchGlyphView == null) {
            // The glyph lives directly on the header layer, not inside a circle of its own, so the name pill can
            // be the only glass shape behind it.
            if (!(searchGlass.getParent() instanceof ViewGroup host)) return;
            android.widget.ImageView glyph = new android.widget.ImageView(host.getContext());
            glyph.setScaleType(android.widget.ImageView.ScaleType.CENTER);
            glyph.setClickable(false);
            glyph.setElevation(size(8));
            glyph.setTranslationZ(size(8));
            host.addView(glyph, new FrameLayout.LayoutParams(size(24), size(24)));
            searchGlyphView = glyph;
        }
        searchGlyphView.setImageDrawable(new MagnifierDrawable(color, 18 * search.getResources().getDisplayMetrics().density));
    }

    /** Puts the magnifier glyph over the right end of the header bar. */
    private void placeSearchGlyph(int left, int top, int glyphSize) {
        if (searchGlyphView == null) return;
        if (!(searchGlyphView.getLayoutParams() instanceof FrameLayout.LayoutParams params)) return;
        params.width = glyphSize;
        params.height = glyphSize;
        params.leftMargin = left;
        params.topMargin = top;
        searchGlyphView.setLayoutParams(params);
        searchGlyphView.setVisibility(View.VISIBLE);
    }

    private void runSearch() {
        // Zalo opens its search from the container's own touch handling, so a synthetic DOWN/UP on it is the most
        // faithful way to reproduce a real tap (performClick alone did nothing).
        if (tapSearchContainer()) return;
        // Fall back to the tab screen, which routes its header buttons in MainTabView.onClick(View).
        Object handler = mainTab;
        if (!(handler instanceof android.view.View.OnClickListener)) handler = mainTabSingleton();
        if (handler instanceof android.view.View.OnClickListener listener) {
            try {
                listener.onClick(searchButton);
                return;
            } catch (RuntimeException ignored) { }
        }
        try {
            if (search.performClick()) return;
        } catch (RuntimeException ignored) { }
        try {
            search.setClickable(true);
            search.performClick();
        } catch (RuntimeException ignored) { }
    }

    /** Sends a real DOWN/UP pair into Zalo's search container and reports whether it was consumed. */
    private boolean tapSearchContainer() {
        if (search == null || !search.isShown() || search.getWidth() <= 0) return false;
        long now = android.os.SystemClock.uptimeMillis();
        float x = search.getWidth() / 2f;
        float y = search.getHeight() / 2f;
        android.view.MotionEvent down = android.view.MotionEvent.obtain(now, now,
            android.view.MotionEvent.ACTION_DOWN, x, y, 0);
        android.view.MotionEvent up = android.view.MotionEvent.obtain(now, now + 40,
            android.view.MotionEvent.ACTION_UP, x, y, 0);
        try {
            boolean handled = search.dispatchTouchEvent(down);
            handled |= search.dispatchTouchEvent(up);
            return handled;
        } catch (RuntimeException failure) {
            return false;
        } finally {
            down.recycle();
            up.recycle();
        }
    }

    /** {@code MainTabView.A6()} is the static singleton accessor; used when the header was built without it. */
    private Object mainTabSingleton() {
        try {
            Class<?> type = Class.forName("com.zing.zalo.ui.maintab.MainTabView", false,
                search.getClass().getClassLoader());
            return type.getMethod("A6").invoke(null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            return null;
        }
    }

    private static final class MagnifierDrawable extends android.graphics.drawable.Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final float size;
        private final int color;

        MagnifierDrawable(int color, float size) {
            this.color = color;
            this.size = size;
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float radius = size * 0.26f;
            float lensX = cx - radius * 0.35f;
            float lensY = cy - radius * 0.35f;
            paint.setColor(color);
            paint.setStrokeWidth(Math.max(2f, radius * 0.32f));
            canvas.drawCircle(lensX, lensY, radius, paint);
            float startX = lensX + radius * 0.72f;
            float startY = lensY + radius * 0.72f;
            canvas.drawLine(startX, startY, startX + radius * 0.85f, startY + radius * 0.85f, paint);
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static void tintHeaderReadability(View view, int fgColor, int hintColor) {
        if (view == null) return;
        if ("zen_message_header_avatar".equals(view.getTag())) return;
        String cls = view.getClass().getSimpleName();
        if (cls.contains("Avatar")) return;
        if (view instanceof android.widget.TextView tv) {
            if (tv.getCurrentTextColor() != fgColor) tv.setTextColor(fgColor);
            if (tv.getCurrentHintTextColor() != hintColor) tv.setHintTextColor(hintColor);
        } else if (view instanceof android.widget.ImageView iv) {
            if (!Integer.valueOf(fgColor).equals(iv.getTag(HEADER_TINT_TAG))) {
                iv.setTag(HEADER_TINT_TAG, fgColor);
                iv.setImageTintList(android.content.res.ColorStateList.valueOf(fgColor));
                iv.setColorFilter(fgColor, android.graphics.PorterDuff.Mode.SRC_IN);
                android.graphics.drawable.Drawable d = iv.getDrawable();
                if (d != null) {
                    d.mutate();
                    d.setTint(fgColor);
                    d.setColorFilter(fgColor, android.graphics.PorterDuff.Mode.SRC_IN);
                }
            }
        } else if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                tintHeaderReadability(group.getChildAt(i), fgColor, hintColor);
            }
        }
    }

    private void setCompact(boolean enabled) {
        if (compact == enabled) return;
        compact = enabled;
        ViewGroup.LayoutParams placement = searchButton.getLayoutParams();
        row.removeView(searchButton);
        row.addView(searchButton, enabled ? row.indexOfChild(search) + 1 : buttonIndex, placement);
        search.setTranslationZ(enabled ? size(4) : 0f);
        search.setClipChildren(!enabled);
        search.setClipToPadding(!enabled);
        identity.setClipChildren(!enabled);
        identity.setClipToPadding(!enabled);
        prompts.setVisibility(enabled ? View.INVISIBLE : View.VISIBLE);
        search.setClickable(searchClickable);
        identity.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private void setMergedActions(boolean enabled) {
        if (openQrScanner == null) return;
        if (mergedActions != enabled) {
            mergedActions = enabled;
            searchButton.setOnLongClickListener(enabled ? view -> openQr() : null);
            searchButton.setLongClickable(enabled);
            searchButton.setContentDescription(enabled ? "Tìm kiếm. Nhấn giữ để quét QR" : originalSearchDescription);
            if (!enabled) {
                for (java.util.Map.Entry<View, Integer> entry : hiddenActionWidths.entrySet()) {
                    setActionWidth(entry.getKey(), entry.getValue());
                }
                hiddenActionWidths.clear();
            }
        }
        if (enabled) {
            hideAction(actionBar.findViewById(qrId));
            hideAction(actionBar.findViewById(addId));
        }
    }

    private void updateCompactAvatar(boolean enabled) {
        if (enabled) {
            if (compactSearchWidth == null) compactSearchWidth = searchButton.getLayoutParams().width;
            setActionWidth(searchButton, 0);
            if (name.getVisibility() != View.GONE) name.setVisibility(View.GONE);
            if (identity.getGravity() != Gravity.CENTER) identity.setGravity(Gravity.CENTER);
            if (identity.getPaddingStart() != 0 || identity.getPaddingEnd() != 0)
                identity.setPaddingRelative(0, 0, 0, 0);
        } else if (compactSearchWidth != null) {
            setActionWidth(searchButton, compactSearchWidth);
            compactSearchWidth = null;
            name.setVisibility(View.VISIBLE);
            identity.setGravity(Gravity.CENTER_VERTICAL);
        }
    }
    private void alignAvatar() {
        boolean rtl = actionBar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        identityBounds.set(0, 0, identity.getWidth(), identity.getHeight());
        actionBar.offsetDescendantRectToMyCoords(identity, identityBounds);
        int edge = rtl ? actionBar.getWidth() - identityBounds.right : identityBounds.left;
        if (identity.getTranslationX() != 0f) identity.setTranslationX(0f);
        int start = Math.max(0, size(AVATAR_START_DP) - edge);
        // On outer cover/single-pane screen, align header avatar center (CV-AV) directly with list row avatar center (CV-LIST).
        if (!rtl && !FoldMessages.isFoldWidth(pager) && avatarSlot.getWidth() > 0) {
            int listCenterX = FoldMessages.visibleListAvatarCenterX(pager);
            if (listCenterX > 0) {
                actionBar.getLocationInWindow(tmpViewLoc);
                int identityBaseLeft = tmpViewLoc[0] + edge;
                int desiredAvatarLeft = listCenterX - avatarSlot.getWidth() / 2;
                start = Math.max(0, desiredAvatarLeft - identityBaseLeft);
            } else {
                start = Math.max(0, size(16f) - edge);
            }
        }
        if (identity.getPaddingStart() != start) identity.setPaddingRelative(start, 0, size(4), 0);
    }

    private boolean openQr() {
        try {
            openQrScanner.invoke(mainTab);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("MessageProfileHeader", "Could not open the QR scanner", failure);
            return false;
        }
    }

    private void hideAction(View view) {
        if (view == null || view.getLayoutParams() == null || view.getLayoutParams().width == 0) return;
        hiddenActionWidths.putIfAbsent(view, view.getLayoutParams().width);
        setActionWidth(view, 0);
    }

    private static void setActionWidth(View view, int width) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params != null && params.width != width) {
            params.width = width;
            view.setLayoutParams(params);
        }
    }

    private int size(float dp) {
        return Math.round(dp * search.getResources().getDisplayMetrics().density);
    }
}