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

import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.settings.NezumiPrefs;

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
    private final int[] location = new int[2];
    private final Method currentPage;
    private final Method messagesPage;
    private final Object tabModel;
    private final Field account;
    private final Field accountName;
    private final Field accountAvatar;
    private final Method bindAvatar;
    private final int buttonIndex;
    private final boolean searchClickable;
    private boolean compact;
    private boolean solidHeaderVisible;
    private boolean solidBlueHeader;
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
        searchButton = button;
        row = (LinearLayout) search.getParent();
        buttonIndex = row.indexOfChild(button);
        searchClickable = search.isClickable();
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
        avatarSlot = new HeaderAvatarGif.AvatarSlot(avatar, avatarSize);
        avatarSlot.setContentDescription("Mở trang cá nhân. Nhấn giữ để đổi avatar GIF");
        avatarSlot.setOnLongClickListener(view -> {
            if (!NezumiPrefs.bool(view.getContext(), NezumiPrefs.MESSAGES_AVATAR_GIF, true)) return false;
            HeaderAvatarGif.showOptions(view, avatarSlot::refresh);
            return true;
        });
        avatarSlot.setOnClickListener(view -> openAccountPage(mainTab, loader, false));
        name.setOnClickListener(view -> openAccountPage(mainTab, loader, true));
        name.setTextSize(22);
        name.setTypeface(android.os.Build.VERSION.SDK_INT >= 28
            ? Typeface.create(Typeface.DEFAULT, 850, false) : Typeface.DEFAULT_BOLD);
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
            app.template.extension.zalo.buglog.NezumiLog.swallowedOnce(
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
            boolean messages = NezumiPrefs.customAvatar(search.getContext(), NezumiPrefs.MESSAGES_AVATAR)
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
            if (messages) {
                boolean dark = ZaloUi.isDarkMode(search.getContext());
                boolean solidHeader = solidBlueHeader;
                int color = dark || solidHeader ? 0xFFFFFFFF : Color.BLACK;
                if (name.getCurrentTextColor() != color) name.setTextColor(color);
            }
            setCompact(messages);
            if (compact) {
                alignAvatar();
                alignSearchButton();
            }
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            setCompact(false);
        }
        updateHeaderBackground(solidBlueHeader && compact && NezumiPrefs.softBlur(search.getContext())
            && !ZaloUi.isDarkMode(search.getContext()));
        return compact;
    }

    void useSolidBlueHeader() {
        solidBlueHeader = true;
    }

    private void updateHeaderBackground(boolean enabled) {
        if (solidHeaderVisible == enabled) return;
        solidHeaderVisible = enabled;
        if (enabled) {
            originalHeaderBackground = actionBar.getBackground();
            actionBar.setBackgroundColor(0xFF008FF3);
        } else {
            actionBar.setBackground(originalHeaderBackground);
            originalHeaderBackground = null;
        }
    }

    private void setCompact(boolean enabled) {
        if (compact == enabled) return;
        compact = enabled;
        if (!enabled) searchButton.setTranslationX(0f);
        ViewGroup.LayoutParams placement = searchButton.getLayoutParams();
        row.removeView(searchButton);
        row.addView(searchButton, enabled ? row.indexOfChild(search) + 1 : buttonIndex, placement);
        prompts.setVisibility(enabled ? View.INVISIBLE : View.VISIBLE);
        search.setClickable(!enabled && searchClickable);
        identity.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private void alignAvatar() {
        boolean rtl = actionBar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        actionBar.getLocationInWindow(location);
        int headerStart = location[0] + (rtl ? actionBar.getWidth() : 0);
        identity.getLocationInWindow(location);
        int identityStart = location[0] + (rtl ? identity.getWidth() : 0);
        // Align to the rendered conversation-avatar column, including the list inset.
        int start = Math.max(0, size(AVATAR_START_DP) + (rtl ? identityStart - headerStart : headerStart - identityStart));
        if (identity.getPaddingStart() != start) identity.setPaddingRelative(start, 0, size(4), 0);
    }

    private void alignSearchButton() {
        View qr = actionBar.findViewById(qrId);
        View add = actionBar.findViewById(addId);
        if (qr == null || add == null || !qr.isShown() || !add.isShown()
                || qr.getWidth() == 0 || add.getWidth() == 0 || searchButton.getWidth() == 0) return;
        float target = 2 * centerX(qr) - centerX(add);
        float offset = target - centerX(searchButton) + searchButton.getTranslationX();
        if (Math.abs(searchButton.getTranslationX() - offset) >= 1f) searchButton.setTranslationX(offset);
    }

    private float centerX(View view) {
        view.getLocationInWindow(location);
        return location[0] + view.getWidth() / 2f;
    }

    private int size(float dp) {
        return Math.round(dp * search.getResources().getDisplayMetrics().density);
    }
}
