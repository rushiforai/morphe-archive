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

final class MessageProfileHeader {
    static final float AVATAR_START_DP = 23.5f;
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
    private boolean compact;
    private boolean mergedActions;
    private FoldChrome.HeaderBackdrop avatarBackdrop;
    private android.graphics.drawable.Drawable originalHeaderBackground;
    private long nextRefresh;
    private String avatarUrl;

    static MessageProfileHeader create(View search, View button, View pager, ViewGroup actionBar, int qrId, int addId, Object mainTab) {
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
        row = (LinearLayout) search.getParent();
        buttonIndex = row.indexOfChild(button);
        searchClickable = search.isClickable();
        originalSearchDescription = button.getContentDescription();
        prompts = search.getChildAt(0);
        Context context = search.getContext();
        ClassLoader loader = search.getClass().getClassLoader();
        Class<?> tabs = Class.forName("y5f", false, loader);
        tabModel = tabs.getMethod("h").invoke(null);
        messagesPage = tabs.getMethod("k");
        currentPage = pager.getClass().getMethod("getCurrentItem");
        account = Class.forName("wib", false, loader).getField("M");
        accountName = account.getType().getField("d");
        accountAvatar = account.getType().getField("c");
        Class<?> avatarClass = Class.forName("com.zing.zalo.zdesign.component.Avatar", false, loader);
        bindAvatar = avatarClass.getMethod("g", List.class);
        avatar = (View) avatarClass.getConstructor(Context.class).newInstance(context);
        int avatarSize = size(44);
        avatarClass.getMethod("setSizeAvatar", int.class).invoke(avatar, avatarSize);
        name = new TextView(context);
        name.setTag("zen_message_header_name");
        avatarSlot = new HeaderAvatarGif.AvatarSlot(avatar, avatarSize);
        avatarSlot.setTag("zen_message_header_avatar");
        avatarSlot.setContentDescription("Mở trang cá nhân. Nhấn giữ để đổi avatar GIF");
        avatarSlot.setOnLongClickListener(view -> {
            if (!ZenPrefs.bool(view.getContext(), ZenPrefs.MESSAGES_AVATAR_GIF, true)) return false;
            HeaderAvatarGif.showOptions(view, avatarSlot::refresh);
            return true;
        });
        avatarSlot.setOnClickListener(view -> openAccountPage(mainTab, loader, false));
        name.setOnClickListener(view -> openAccountPage(mainTab, loader, true));
        name.setTextSize(22);
        Typeface titleTypeface = android.os.Build.VERSION.SDK_INT >= 28
            ? Typeface.create(Typeface.DEFAULT, 850, false) : Typeface.DEFAULT_BOLD;
        name.setTypeface(CustomFont.forMessageModule(context, titleTypeface));
        name.setSingleLine();
        name.setEllipsize(TextUtils.TruncateAt.END);
        identity = new LinearLayout(context);
        identity.setGravity(Gravity.CENTER_VERTICAL);
        identity.setPadding(size(AVATAR_START_DP), 0, size(4), 0);
        identity.addView(avatarSlot, new LinearLayout.LayoutParams(avatarSize, avatarSize));
        LinearLayout.LayoutParams namePlacement = new LinearLayout.LayoutParams(0, -2, 1);
        namePlacement.setMarginStart(size(9));
        identity.addView(name, namePlacement);
        identity.setVisibility(View.GONE);
        search.addView(identity, new FrameLayout.LayoutParams(-1, -1));
    }

    private static void openAccountPage(Object mainTab, ClassLoader loader, boolean card) {
        try {
            if (mainTab == null) throw new IllegalStateException("MainTabView was not bound");
            Field navigator = Class.forName("vrv", false, loader).getDeclaredField("l");
            navigator.setAccessible(true);
            Object host = navigator.get(mainTab);
            if (host == null) throw new IllegalStateException("Main tab navigation is unavailable");
            if (card) {
                if (openScannerQrCard(mainTab, host, navigator, loader)) return;
                // Open on the activity stack, as Zalo does for QR entry points outside the profile.
                Object navigation = navigator.getType().getMethod("g").invoke(host);
                if (navigation == null) throw new IllegalStateException("Root navigation is unavailable");
                Class<?> qrMode = Class.forName("z8k", false, loader);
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
                app.template.extension.zalo.buglog.Patch.LIQUID_GLASS_NAVIGATION_BAR, "MessageProfileHeader",
                card ? "Could not open own QR card" : "Could not open own profile", failure);
        }
    }

    private static boolean openScannerQrCard(Object mainTab, Object host, Field navigator, ClassLoader loader)
            throws ReflectiveOperationException, org.json.JSONException {
        Class<?> hostType = navigator.getType();
        Method config = Class.forName("p9l", false, loader).getMethod("k", String.class, String.class);
        String action = (String) config.invoke(null, "qr_scan_camera@my_qr@action", "");
        if (!TextUtils.isEmpty(action)) {
            String data = (String) config.invoke(null, "qr_scan_camera@my_qr@action_data", "");
            Class.forName("ih", false, loader).getMethod("r0", String.class, int.class, hostType,
                navigator.getDeclaringClass(), String.class, Class.forName("re", false, loader))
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

    boolean update() {
        try {
            boolean messages = ZenPrefs.customAvatar(search.getContext(), ZenPrefs.MESSAGES_AVATAR)
                && Objects.equals(currentPage.invoke(pager), messagesPage.invoke(tabModel));
            if (messages && (!compact || SystemClock.uptimeMillis() >= nextRefresh)) {
                nextRefresh = SystemClock.uptimeMillis() + 1000;
                Object profile = account.get(null);
                String title = profile == null ? null : (String) accountName.get(profile);
                String url = profile == null ? null : (String) accountAvatar.get(profile);
                messages = !TextUtils.isEmpty(title);
                if (messages) {
                    avatarSlot.refresh();
                    if (!TextUtils.equals(name.getText(), title)) name.setText(title);
                    if (!Objects.equals(avatarUrl, url)) {
                        bindAvatar.invoke(avatar, TextUtils.isEmpty(url) ? Collections.emptyList() : Collections.singletonList(url));
                        avatarUrl = url;
                    }
                }
            }
            if (messages && name.getCurrentTextColor() != Color.WHITE) name.setTextColor(Color.WHITE);
            setCompact(messages);
            setMergedActions(compact && FoldMessages.isFoldWidth(pager));
            if (compact) alignAvatar();
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            setCompact(false);
            setMergedActions(false);
        }
        updateHeaderBackground(compact);
        return compact;
    }

    private void updateHeaderBackground(boolean enabled) {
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

    private void setCompact(boolean enabled) {
        if (compact == enabled) return;
        compact = enabled;
        ViewGroup.LayoutParams placement = searchButton.getLayoutParams();
        row.removeView(searchButton);
        row.addView(searchButton, enabled ? row.indexOfChild(search) + 1 : buttonIndex, placement);
        prompts.setVisibility(enabled ? View.INVISIBLE : View.VISIBLE);
        search.setClickable(!enabled && searchClickable);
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

    private void alignAvatar() {
        boolean rtl = actionBar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        identityBounds.set(0, 0, identity.getWidth(), identity.getHeight());
        actionBar.offsetDescendantRectToMyCoords(identity, identityBounds);
        int edge = rtl ? actionBar.getWidth() - identityBounds.right : identityBounds.left;
        int start = Math.max(0, size(AVATAR_START_DP) - edge);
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
