package app.template.extension.zalo.messages;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.ui.ZaloUi;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

public final class FoldMessages {
    private static final int MIN_WIDTH_DP = 450;
    private static final String TAG = "ZenFoldMessages";
    private static final WeakHashMap<Object, WeakReference<ChatPane>> panes = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> mediaGrids = new WeakHashMap<>();
    private static String coverConversation;
    private static final int FOLDER_PREVIEW_SOURCE = 0x7e0f0339;
    private static final String DOCK_DETAIL_TITLE = "zen_fold_dock_detail_title";
    private static final String DISCOVERY = "com.zing.zalo.ui.maintab.more.MoreTabView";
    private static final String GROUPS = "com.zing.zalo.ui.maintab.group.GroupTabParentView";
    private static final String SHARED_MEDIA = "com.zing.zalo.ui.mediastore.MediaStoreView";
    private static final String SHARED_MEDIA_COLLECTION =
        "com.zing.zalo.ui.mediastore.collection.MediaStoreCollectionListView";
    private static final String MUTUAL_GROUPS = "com.zing.zalo.ui.zviews.GroupInCommonView";
    private static final String TIMELINE = "com.zing.zalo.social.presentation.timeline.view.TimelineView";

    private FoldMessages() {}

    public static String installedMarker() {
        return "";
    }

    private static boolean openingSettingsInLeftColumn;

    public static Bitmap captureRightPaneSnapshotForSettings(Context context) {
        if (context == null) return null;
        var activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(context);
        android.os.IBinder windowToken = activity != null ? activity.getWindow().getDecorView().getWindowToken() : null;
        for (WeakReference<ChatPane> reference : new java.util.ArrayList<>(panes.values())) {
            ChatPane pane = reference.get();
            if (pane == null || !pane.isVisibleSplit()) continue;
            if (windowToken != null && pane.getWindowToken() != windowToken) continue;
            if (pane.rightDetail == null && pane.notificationDetail == null) continue;
            Bitmap snapshot = pane.captureRightPaneSnapshot();
            pane.clearRightPaneForSettings();
            return snapshot;
        }
        return null;
    }

    public static View wrapSettingsRoot(Object owner, View root) {
        if (root == null || root.getParent() != null) return root;
        if (!ZenPrefs.stockAppearance(root.getContext())) decorateSettingsHeader(owner, root);
        if (openingSettingsInLeftColumn) return root;
        if (owner.getClass().getName().endsWith(".SettingV2View")) return wrap(owner, root);
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            private boolean wasNarrow;
            private boolean pending;

            @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                if (isInsidePane(view) || !view.isShown() || r <= l || !foldEnabled(view)) return;
                if (r - l < MIN_WIDTH_DP * view.getResources().getDisplayMetrics().density) {
                    wasNarrow = true;
                } else if (wasNarrow && !pending) {
                    pending = true;
                    view.postOnAnimation(() -> {
                        pending = false;
                        if (view.isShown() && foldEnabled(view) && !isInsidePane(view)
                                && view.getWidth() >= MIN_WIDTH_DP * view.getResources().getDisplayMetrics().density
                                && moveCoverSetting(owner, view)) {
                            view.removeOnLayoutChangeListener(this);
                        }
                    });
                }
            }
        });
        return root;
    }

    private static void decorateSettingsHeader(Object owner, View root) {
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                Context context = view.getContext();
                View header = null;
                for (String name : new String[]{"zds_action_bar", "zalo_action_bar", "action_bar"}) {
                    int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
                    if (id != 0 && (header = view.findViewById(id)) != null) break;
                }
                if (!(header instanceof ViewGroup group) || group.getHeight() == 0) return;
                view.removeOnLayoutChangeListener(this);
                boolean dark = ZaloUi.isDarkMode(context);
                int headerColor = ZaloUi.foldHeaderColor(context, dark);
                group.setBackgroundColor(headerColor);
                boolean isRootSettings = owner.getClass().getName().endsWith(".SettingV2View");
                View backButton = isRootSettings ? null : findSettingsBack(group);
                String nativeTitle = isRootSettings ? "Cài đặt Zalo" : findSettingsTitle(group);
                if (isRootSettings) hideSettingsBack(group);
                float density = context.getResources().getDisplayMetrics().density;
                int edge = Math.round(app.template.extension.zalo.navigation.MessageProfileHeader.AVATAR_SIZE_DP * density);
                View avatar = app.template.extension.zalo.navigation.HeaderAvatarGif.createSettingsAvatar(context, edge);
                int height = settingsHeaderHeight(context);
                setZdsActionBarContentHeight(group, height);
                if (avatar == null) return;
                if (!(group instanceof android.widget.FrameLayout) && !(group instanceof android.widget.LinearLayout)) return;
                ViewGroup.LayoutParams headerParams = group.getLayoutParams();
                if (headerParams != null) {
                    int targetParamsHeight = resolveHeaderTargetHeight(group, height);
                    if (headerParams.height != targetParamsHeight) {
                        headerParams.height = targetParamsHeight;
                        group.setLayoutParams(headerParams);
                    }
                }
                var identity = new android.widget.LinearLayout(context);
                identity.setGravity(Gravity.CENTER_VERTICAL);
                int startPadding = backButton != null
                    ? Math.round(8 * density)
                    : Math.round(app.template.extension.zalo.navigation.MessageProfileHeader.AVATAR_START_DP * density);
                identity.setPaddingRelative(startPadding, 0, Math.round(12 * density), 0);
                identity.setBackgroundColor(headerColor);
                if (backButton != null) {
                    ImageView back = new ImageView(context);
                    int backRes = context.getResources().getIdentifier(
                        "zds_ic_arrow_left_line_24", "drawable", context.getPackageName());
                    if (backRes != 0) back.setImageResource(backRes);
                    back.setImageTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE));
                    back.setScaleType(ImageView.ScaleType.CENTER);
                    back.setContentDescription("Quay lại");
                    back.setOnClickListener(clicked -> backButton.performClick());
                    int backSize = Math.round(44 * density);
                    var backPlacement = new android.widget.LinearLayout.LayoutParams(backSize, backSize);
                    backPlacement.setMarginEnd(Math.round(4 * density));
                    identity.addView(back, backPlacement);
                }
                identity.addView(avatar, new android.widget.LinearLayout.LayoutParams(edge, edge));
                TextView title = new TextView(context);
                title.setText(nativeTitle.isEmpty() ? "Cài đặt Zalo" : nativeTitle);
                title.setTextColor(android.graphics.Color.WHITE);
                title.setTextSize(app.template.extension.zalo.navigation.MessageProfileHeader.TITLE_SIZE_SP);
                title.setTypeface(app.template.extension.zalo.navigation.MessageProfileHeader.titleTypeface(context));
                title.setSingleLine();
                title.setEllipsize(android.text.TextUtils.TruncateAt.END);
                var textPlacement = new android.widget.LinearLayout.LayoutParams(0, -2, 1f);
                textPlacement.setMarginStart(Math.round(app.template.extension.zalo.navigation.MessageProfileHeader.TITLE_GAP_DP * density));
                identity.addView(title, textPlacement);
                if (group instanceof android.widget.FrameLayout frame) {
                    for (int n = 0; n < frame.getChildCount(); n++) frame.getChildAt(n).setVisibility(View.GONE);
                    frame.addView(identity, new android.widget.FrameLayout.LayoutParams(-1, height, Gravity.CENTER_VERTICAL));
                } else if (group instanceof android.widget.LinearLayout column) {
                    for (int n = 0; n < column.getChildCount(); n++) column.getChildAt(n).setVisibility(View.GONE);
                    column.addView(identity, new android.widget.LinearLayout.LayoutParams(-1, height));
                }
            }
        });
    }

    private static int resolveHeaderTargetHeight(View header, int contentHeight) {
        try {
            if (header.getClass().getName().equals("com.zing.zalo.zdesign.component.header.ZdsActionBar")) {
                int topInset = (Integer) header.getClass().getMethod("getTopInset").invoke(header);
                return contentHeight + Math.max(0, topInset);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return contentHeight;
    }

    private static void setZdsActionBarContentHeight(View header, int height) {
        try {
            if (!header.getClass().getName().equals("com.zing.zalo.zdesign.component.header.ZdsActionBar")) return;
            java.lang.reflect.Field size = header.getClass().getDeclaredField("D");
            size.setAccessible(true);
            if (size.getInt(header) != height) {
                size.setInt(header, height);
                header.requestLayout();
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static View findSettingsBack(ViewGroup header) {
        Context context = header.getContext();
        for (int i = 0; i < header.getChildCount(); i++) {
            View child = header.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            String id = child.getId() == View.NO_ID ? "" : resourceEntryName(context, child.getId());
            CharSequence label = child.getContentDescription();
            if (id.equals("back") || id.equals("back_button") || id.equals("back_icon")
                    || id.equals("action_bar_back_btn") || id.equals("zds_action_bar_back_btn")
                    || "Quay lại".contentEquals(label == null ? "" : label)
                    || "Back".contentEquals(label == null ? "" : label)) {
                return child;
            }
            if (child instanceof ViewGroup nested) {
                View found = findSettingsBack(nested);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static String findSettingsTitle(ViewGroup header) {
        for (int i = 0; i < header.getChildCount(); i++) {
            View child = header.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof TextView tv && !android.text.TextUtils.isEmpty(tv.getText())) {
                return tv.getText().toString().trim();
            }
            if (child instanceof ViewGroup nested) {
                String found = findSettingsTitle(nested);
                if (!found.isEmpty()) return found;
            }
        }
        return "";
    }

    private static void hideSettingsBack(ViewGroup header) {
        Context context = header.getContext();
        for (int i = 0; i < header.getChildCount(); i++) {
            View child = header.getChildAt(i);
            String id = child.getId() == View.NO_ID ? "" : resourceEntryName(context, child.getId());
            CharSequence label = child.getContentDescription();
            if (id.equals("back") || id.equals("back_button") || id.equals("back_icon")
                    || id.equals("action_bar_back_btn") || id.equals("zds_action_bar_back_btn")
                    || "Quay lại".contentEquals(label == null ? "" : label)
                    || "Back".contentEquals(label == null ? "" : label)) {
                child.setVisibility(View.GONE);
            } else if (child instanceof ViewGroup group) {
                hideSettingsBack(group);
            }
        }
    }

    private static String resourceEntryName(Context context, int id) {
        try {
            return context.getResources().getResourceEntryName(id);
        } catch (android.content.res.Resources.NotFoundException ignored) {
            return "";
        }
    }
    private static Object getZViewManager(Object view) throws ReflectiveOperationException {
        try {
            return view.getClass().getMethod("W4").invoke(view);
        } catch (NoSuchMethodException fallback) {
            return view.getClass().getMethod("V4").invoke(view);
        }
    }

    private static Object getChildZViewManager(Object view) throws ReflectiveOperationException {
        try {
            Object manager = view.getClass().getMethod("N4").invoke(view);
            if (manager != null && "com.zing.zalo.zview.b".equals(manager.getClass().getName())) return manager;
        } catch (NoSuchMethodException ignored) { }
        return view.getClass().getMethod("M4").invoke(view);
    }

    private static int getAdapterCount(Object adapter) throws ReflectiveOperationException {
        try {
            return (Integer) adapter.getClass().getMethod("getCount").invoke(adapter);
        } catch (NoSuchMethodException fallback) {
            return (Integer) adapter.getClass().getMethod("e").invoke(adapter);
        }
    }

    private static boolean moveCoverSetting(Object detail, View root) {
        for (var entry : new java.util.ArrayList<>(panes.entrySet())) {
            ChatPane pane = entry.getValue().get();
            Object settings = entry.getKey();
            if (pane == null || settings == null || !settings.getClass().getName().endsWith(".SettingV2View")
                    || !pane.isAttachedToWindow() || pane.getWindowToken() != root.getWindowToken()) continue;
            try {
                Object manager = getZViewManager(detail);
                if (manager == null) return false;
                Class<?> base = Class.forName("tfw", false, detail.getClass().getClassLoader());
                Method close = manager.getClass().getMethod("w0", base, int.class);
                Object args = base.getField("e").get(detail);
                if (args != null && !(args instanceof Bundle)) return false;
                if (!pane.openDetail(settings, detail.getClass(), (Bundle) args, 0, 0)) return false;
                if (Boolean.TRUE.equals(close.invoke(manager, detail, 0))) {
                    Log.d(TAG, "Restored Fold settings page " + detail.getClass().getSimpleName());
                    return true;
                }
                pane.closeChatImmediately(pane.rightDetail);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not move the cover settings page into the Fold pane", failure);
                return false;
            }
        }
        return false;
    }

    public static View wrap(Object owner, View list) {
        if (list == null) return null;
        ChatPane pane = new ChatPane(list, owner.getClass().getName());
        panes.put(owner, new WeakReference<>(pane));
        if (owner.getClass().getName().endsWith(".ContactTabZaloView")) {
            // Contacts: swap the flat chip strip for the floating capsule the conversation list already uses.
            list.post(() -> {
                try {
                    app.template.extension.zalo.navigation.ContactsChips.install(list);
                } catch (RuntimeException | LinkageError failure) {
                    Log.w(TAG, "Contacts chip strip restyle failed", failure);
                }
            });
        }
        return pane;
    }

    public static int listColumnWidth(View view, int availableWidth) {
        return listColumnWidth(view, availableWidth,
            ZenPrefs.of(view.getContext()).getFloat(ZenPrefs.FOLD_COLUMN_RATIO, Float.NaN));
    }

    public static final int COMPACT_COLUMN_DP = 84;

    public static boolean isCompactColumn(View view) {
        return !ZenPrefs.stockAppearance(view.getContext())
            && ZenPrefs.of(view.getContext()).getFloat(ZenPrefs.FOLD_COLUMN_RATIO, Float.NaN) == 0f;
    }

    private static int listColumnWidth(View view, int availableWidth, float ratio) {
        int compactWidth = Math.round(COMPACT_COLUMN_DP * view.getResources().getDisplayMetrics().density);
        if (!Float.isNaN(ratio)) {
            return Math.max(0, Math.min(availableWidth,
                Math.max(compactWidth, Math.round(availableWidth * Math.min(.50f, ratio)))) - 1);
        }
        int minimum = (int) Math.ceil(320 * view.getResources().getDisplayMetrics().density);
        int split = Math.min(availableWidth / 2, Math.max(minimum, availableWidth * 35 / 100));
        // Zen reserves one pixel for the divider before the right pane.
        return Math.max(0, split - 1);
    }


    public static View visibleListColumn(View pager, Rect visibleBounds) {
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane == null || pane.rightPane.getVisibility() != View.VISIBLE || !pane.isShown()) continue;
            android.view.ViewParent parent = pane.getParent();
            while (parent instanceof View && parent != pager) parent = parent.getParent();
            // A clipped edge during a pager animation must not switch the dock
            // and header back to the full-width layout for a single frame.
            if (parent == pager && pane.list.getWidth() > 0
                    && pane.list.getLocalVisibleRect(visibleBounds)
                    && visibleBounds.width() > pane.list.getWidth() / 2) {
                return pane.list;
            }
        }
        return null;
    }

    public static ViewGroup chatColumnFor(View listColumn, int headerHeight) {
        if (listColumn != null && listColumn.getParent() instanceof ChatPane) {
            ChatPane pane = (ChatPane) listColumn.getParent();
            pane.setListHeaderHeight(headerHeight);
            return pane.rightPane;
        }
        return null;
    }

    public static boolean isPrivacyDetail(View column) {
        if (column == null || !(column.getParent() instanceof ChatPane)) return false;
        Object detail = ((ChatPane) column.getParent()).rightDetail;
        return detail != null && detail.getClass().getName().equals(
            "com.zing.zalo.ui.settings.SettingPrivateV2View");
    }

    public static boolean isChatColumn(View view) {
        return view.getParent() instanceof ChatPane && ((ChatPane) view.getParent()).rightPane == view;
    }

    public static boolean isInRightPane(View view) {
        for (android.view.ViewParent p = view == null ? null : view.getParent(); p instanceof View; p = p.getParent()) {
            View v = (View) p;
            if (isChatColumn(v)) return v.getVisibility() == View.VISIBLE;
        }
        return false;
    }

    public static boolean isSettingsDetail(View column) {
        if (column == null || !isChatColumn(column)) return false;
        Object detail = ((ChatPane) column.getParent()).rightDetail;
        return detail != null && detail.getClass().getName().startsWith("com.zing.zalo.ui.settings.");
    }

    public static View sharedMediaPane(View column) {
        if (column == null || !isChatColumn(column)) return null;
        ChatPane pane = (ChatPane) column.getParent();
        if (!pane.hasSharedMediaDetail() || pane.notificationHost == null) return null;
        int count = pane.notificationHost.getChildCount();
        return count > 0 ? pane.notificationHost.getChildAt(count - 1) : pane.notificationHost;
    }

    public static View chatDrawerButton(View column) {
        if (!isChatColumn(column)) return null;
        ChatPane pane = (ChatPane) column.getParent();
        if (pane.chatClass == null || !pane.chatClass.isInstance(pane.rightDetail)) return null;
        try {
            Object drawer = pane.chatClass.getField("y4").get(pane.rightDetail);
            if (drawer instanceof View) return (View) drawer;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        try {
            Object legacy = pane.chatClass.getField("v4").get(pane.rightDetail);
            return legacy instanceof View ? (View) legacy : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    public static boolean isPersonalToolDetail(View column) {
        return column != null && isChatColumn(column) && ((ChatPane) column.getParent()).rightPersonalTool;
    }

    public static boolean isTimelineDetail(View column) {
        if (column == null || !isChatColumn(column)) return false;
        Object detail = ((ChatPane) column.getParent()).rightDetail;
        return detail != null && TIMELINE.equals(detail.getClass().getName());
    }

    public static boolean openPersonalTool(Object manager, Class<?> destination, Bundle arguments,
            int request, int flags) {
        if (destination == null) return false;
        if (SHARED_MEDIA.equals(destination.getName())
                || SHARED_MEDIA_COLLECTION.equals(destination.getName())) {
            for (WeakReference<ChatPane> reference : panes.values()) {
                ChatPane pane = reference.get();
                if (pane != null && pane.hasWindowFocus() && pane.isVisibleSplit()
                        && pane.visibleChatInfo() != null) {
                    if (pane.notificationDetail == null) {
                        return pane.showRightChild(destination, arguments, request, null, flags, false);
                    }
                    if (pane.hasSharedMediaDetail()) {
                        return pane.pushRightChild(destination, arguments, request, null, flags, false);
                    }
                }
            }
            return false;
        }
        if (openSettingsChild(manager, destination, arguments, request, flags)) return true;
        String name = destination.getName();
        boolean supported = name.equals("com.zing.zalo.ui.toolstorage.overview.ToolStorageView")
            || name.equals("com.zing.zalo.ui.zalocloud.home.ZCloudHomeView")
            || name.equals("com.zing.zalo.business_account.business_tools.BusinessToolsView");
        if (openSocialTabItem(manager, destination, arguments, request, flags)) return true;
        if (!supported && name.equals("com.zing.zalo.ui.zviews.ZaloWebView") && arguments != null) {
            boolean zStyle = isPersonalStyleLink(arguments.getString("EXTRA_WEB_URL", ""));
            Object feature = arguments.get("EXTRA_FEATURE_ID");
            boolean business = false;
            if (feature != null) {
                try {
                    business = feature == feature.getClass().getField("i").get(null)
                        && arguments.getInt("EXTRA_SOURCE_LINK", -1) == 120;
                } catch (ReflectiveOperationException ignored) {
                    // A different web feature keeps its native route.
                }
            }
            supported = zStyle || business;
        }
        if (!supported) return false;
        try {
            Object host = manager.getClass().getField("k").get(manager);
            return openPersonalToolForHost(host, destination, arguments, request, flags);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not open the Personal tool in the Fold detail pane", failure);
        }
        return false;
    }

    public static Object openChatProfileCard(Object manager, int container, Class<?> destination, Bundle arguments,
            int request, String tag, int flags, boolean option) {
        if (destination == null) return null;
        String name = destination.getName();
        if (!name.equals("com.zing.zalo.ui.zviews.ProfileCardView")
                && !name.equals("com.zing.zalo.social.presentation.profile.friend_profile.UserProfileView")) return null;
        try {
            Object source = manager.getClass().getField("m").get(manager);
            Object host = manager.getClass().getField("k").get(manager);
            long now = android.os.SystemClock.uptimeMillis();
            for (WeakReference<ChatPane> reference : panes.values()) {
                ChatPane pane = reference.get();
                if (pane == null || !pane.isVisibleSplit() || pane.notificationDetail != null
                        || pane.chatClass == null || !pane.chatClass.isInstance(pane.rightDetail)) continue;
                if (pane.notificationHost != null && container == pane.notificationHost.getId()) return null;
                Object chat = pane.rightDetail;
                boolean fromChatTitle = pane.recentChatTitleTap >= 0 && now - pane.recentChatTitleTap < 1000L;
                if (source == chat || host == chat || fromChatTitle
                        || getZViewManager(chat) == manager) {
                    pane.recentChatTitleTap = -1L;
                    if (pane.showRightChild(destination, arguments, request, tag, flags, option)) {
                        return pane.notificationDetail;
                    }
                    return null;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not open the chat profile card in Fold", failure);
        }
        return null;
    }

    private static boolean openSettingsChild(Object manager, Class<?> destination, Bundle arguments,
            int request, int flags) {
        if (!destination.getName().startsWith("com.zing.zalo.ui.settings.")) return false;
        try {
            Object source = manager.getClass().getField("m").get(manager);
            for (WeakReference<ChatPane> reference : panes.values()) {
                ChatPane pane = reference.get();
                if (pane == null || !pane.isVisibleSplit() || pane.rightDetail == null || pane.notificationDetail != null
                        || !pane.rightDetail.getClass().getName().startsWith("com.zing.zalo.ui.settings.")) continue;
                Object host = manager.getClass().getField("k").get(manager);
                if (source == pane.rightDetail || host == pane.rightDetail) {
                    boolean opened = pane.showChatNotificationSettings(destination, arguments, request, flags);
                    Log.d(TAG, "Fold settings child " + destination.getSimpleName() + " opened=" + opened);
                    return opened;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not open the nested settings page in Fold", failure);
        }
        return false;
    }

    private static boolean openSocialTabItem(Object manager, Class<?> destination, Bundle arguments,
            int request, int flags) {
        try {
            Object owner = manager.getClass().getField("m").get(manager);
            Object host = manager.getClass().getField("k").get(manager);
            Object sourceId = manager.getClass().getField("b").get(manager);
            for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
                ChatPane pane = entry.getValue().get();
                if (pane == null || !pane.isVisibleSplit() || !pane.hasSocialTab()) continue;
                Object social = pane.personalDetail;
                Object socialId = social.getClass().getField("d").get(social);
                if (owner != social && host != social && (socialId == null || !socialId.equals(sourceId))) continue;
                if (pane.openDetail(entry.getKey(), destination, arguments, request, flags)) {
                    pane.rightPersonalTool = true;
                    return true;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not open a social tab item in the Fold detail pane", failure);
        }
        return false;
    }

    private static boolean isPersonalStyleLink(String link) {
        if (link == null) return false;
        android.net.Uri url = android.net.Uri.parse(link);
        String path = url.getPath();
        return "https".equals(url.getScheme()) && "zalo.me".equalsIgnoreCase(url.getHost())
            && path != null && (path.equals("/s/zstyle") || path.startsWith("/s/zstyle/"));
    }

    public static boolean openPersonalStyleMiniApp(Object host, Object miniApp, Bundle arguments) {
        if (host == null || miniApp == null || arguments == null) return false;
        try {
            Class<?> info = miniApp.getClass();
            String name = (String) info.getField("d").get(miniApp);
            String url = (String) info.getField("b").get(miniApp);
            String title = name == null ? "" : name.trim().toLowerCase(java.util.Locale.ROOT);
            if (!isPersonalStyleLink(url) && !title.equals("zstyle") && !title.startsWith("zstyle ")) return false;

            Context context = (Context) host.getClass().getMethod("getContext").invoke(host);
            android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(context);
            if (activity == null) return false;
            Bundle embedded = new Bundle(arguments);
            embedded.putInt("SHOW_WITH_FLAGS", embedded.getInt("SHOW_WITH_FLAGS") & ~0x08000000);
            Class<?> web = Class.forName("com.zing.zalo.ui.zviews.MPWebView", false, info.getClassLoader());
            return openPersonalToolForHost(activity, web, embedded, 0, 1);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not open the zStyle Mini App in the Fold detail pane", failure);
            return false;
        }
    }

    public static boolean closeEmbeddedStyleMiniApp(Object screen) {
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane != null && pane.rightDetail == screen && pane.rightPersonalTool && pane.isVisibleSplit()) {
                pane.animateChatClosed(screen, false);
                return true;
            }
        }
        return false;
    }

    private static boolean openPersonalToolForHost(Object host, Class<?> destination, Bundle arguments,
            int request, int flags) throws ReflectiveOperationException {
        if (host == null) return false;
        Object activity = host instanceof android.app.Activity ? host
            : host.getClass().getMethod("getActivity").invoke(host);
        if (activity == null) return false;
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
            ChatPane pane = entry.getValue().get();
            if (!isPersonalPane(pane)
                    || app.template.extension.zalo.shared.ZaloEnv.activityOf(pane.getContext()) != activity) continue;
            if (pane.openDetail(entry.getKey(), destination, arguments, request, flags)) {
                pane.rightPersonalTool = true;
                return true;
            }
        }
        return false;
    }

    public static boolean openPersonalDocuments(Object source, Bundle arguments) {
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
            ChatPane pane = entry.getValue().get();
            if (isPersonalPane(pane) && pane.personalDetail == source) {
                return openInPane(entry.getKey(), null, arguments, 1, 0);
            }
        }
        return false;
    }

    public static boolean openPersonalBusiness(Object source, Class<?> destination) {
        return openPersonalDestination(source, destination, null);
    }

    public static boolean openPersonalDestination(Object source, Class<?> destination, Bundle arguments) {
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
            ChatPane pane = entry.getValue().get();
            if (!isPersonalPane(pane) || pane.personalDetail != source) continue;
            if (openInPane(entry.getKey(), destination, arguments, 1, 0)) {
                pane.rightPersonalTool = true;
                return true;
            }
        }
        return false;
    }

    private static boolean isPersonalPane(ChatPane pane) {
        return pane != null && pane.messages && pane.isVisibleSplit() && pane.personal.isShown()
            && pane.personalDetail != null
            && pane.personalDetail.getClass().getName().equals("com.zing.zalo.ui.maintab.me.TabMeView");
    }

    public static EmptyArtwork emptyArtworkForStatus(View column) {
        if (!(column.getParent() instanceof ChatPane)) return null;
        ChatPane pane = (ChatPane) column.getParent();
        return pane.emptyArtwork;
    }

    public static int exposedStatusArtworkWidth(View column) {
        if (!(column.getParent() instanceof ChatPane pane) || !pane.empty.isShown()) return 0;
        if (pane.chat.getChildCount() == 0 || pane.chat.getVisibility() != View.VISIBLE
                || pane.dissolve != null) return pane.empty.getWidth();
        return Math.max(0, Math.min(pane.empty.getWidth(), Math.round(pane.chat.getTranslationX())));
    }

    public static int rightContentSlideOffset(View column) {
        if (!(column.getParent() instanceof ChatPane pane)) return 0;
        return Math.max(0, Math.round(pane.chat.getTranslationX()));
    }

    public static boolean closeCurrentRightChat(View insideChat) {
        for (android.view.ViewParent p = insideChat == null ? null : insideChat.getParent();
                p instanceof View; p = p.getParent()) {
            if (p instanceof ChatPane pane) {
                if (pane.isVisibleSplit() && pane.rightDetail != null && !pane.chatClosing) {
                    pane.animateChatClosed(pane.rightDetail, false);
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    public static void setStatusArtworkInvalidator(View column, Runnable invalidator) {
        if (column.getParent() instanceof ChatPane pane) pane.statusArtworkInvalidator = invalidator;
    }

    public static EmptyArtwork createEmptyArtwork(View themeSource) {
        return new EmptyArtwork(themeSource);
    }

    public static int settingsHeaderHeight(android.content.Context context) {
        return Math.round(64 * context.getResources().getDisplayMetrics().density);
    }

    public static android.graphics.drawable.GradientDrawable createColumnShadow() {
        return new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            new int[] {0x26000000, 0x00000000});
    }

    public static final class EmptyArtwork extends View {
        private final ChatWallpaper wallpaper;
        private int topExtension;

        EmptyArtwork(View themeSource) {
            super(themeSource.getContext());
            wallpaper = new ChatWallpaper(this);
            ChatWallpaper.watch(this, ZenPrefs.of(getContext()), () -> {
                invalidate();
                if (getParent() instanceof View empty && empty.getParent() instanceof View right
                        && right.getParent() instanceof ChatPane pane) pane.invalidateStatusArtwork();
            });
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        public void setTopExtension(int height) {
            if (topExtension == height) return;
            topExtension = height;
            invalidate();
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            int save = canvas.save();
            canvas.clipRect(0, 0, getWidth(), getHeight());
            drawArtwork(canvas);
            canvas.restoreToCount(save);
        }

        public void drawAboveView(android.graphics.Canvas canvas, int left, int top, int alpha) {
            if (topExtension == 0 || alpha == 0) return;
            int save = canvas.save();
            canvas.translate(left, top);
            canvas.clipRect(0, -topExtension, getWidth(), 0);
            if (alpha < 255) canvas.saveLayerAlpha(0, -topExtension, getWidth(), 0, alpha);
            drawArtwork(canvas);
            canvas.restoreToCount(save);
        }

        private void drawArtwork(android.graphics.Canvas canvas) {
            wallpaper.setBounds(0, -topExtension, getWidth(), getHeight());
            wallpaper.draw(canvas);
        }
    }

    public static boolean isGlobalSearchInColumn(View column) {
        return column != null && column.getParent() instanceof ChatPane
            && ((ChatPane) column.getParent()).isGlobalSearchOpen();
    }

    public static boolean hasLeftPaneHeader(View column) {
        return column != null && column.getParent() instanceof ChatPane
            && ((ChatPane) column.getParent()).hasLeftPaneHeader();
    }

    public static View leftPaneHeader(View column) {
        return hasLeftPaneHeader(column) ? ((ChatPane) column.getParent()).findLeftPaneHeader() : null;
    }

    public static void setLeftPaneHeaderHeight(View column, int height) {
        if (column == null || !(column.getParent() instanceof ChatPane) || height <= 0) return;
        ChatPane pane = (ChatPane) column.getParent();
        if (pane.leftPaneHeaderHeight == height) return;
        pane.leftPaneHeaderHeight = height;
        if (pane.hasLeftPaneHeader()) pane.requestLayout();
    }

    public static View swipeableLeftPage(View column) {
        if (column == null || !(column.getParent() instanceof ChatPane)) return null;
        ChatPane pane = (ChatPane) column.getParent();
        return pane.personal.isShown() ? pane.personal : null;
    }

    public static boolean hasFullScreenPhotoEditor(View pager) {
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane == null || !pane.isShown()) continue;
            boolean active = pane.photoEditorVisible() || (pane.isWide(pane.getWidth()) && pane.photoOpening());
            if (!active) continue;
            for (android.view.ViewParent parent = pane.getParent(); parent instanceof View; parent = parent.getParent()) {
                if (parent == pager) return true;
            }
        }
        return false;
    }

    private static final int FULL_SCREEN_PHOTO_TAG = 0x7e0f0333;

    public static boolean usePhotoEditorHostBounds(View view) {
        return Boolean.TRUE.equals(view.getTag(FULL_SCREEN_PHOTO_TAG))
            && view.getParent() instanceof View host && host.getParent() instanceof ChatPane pane
            && host == pane.photoOverlay;
    }

    public static int photoEditorContainer(View picker, int nativeContainer, Object editor, Object quickPicker) {
        if (picker == null) return nativeContainer;
        for (android.view.ViewParent parent = picker.getParent(); parent instanceof View;
                parent = parent.getParent()) {
            if (parent instanceof ChatPane) {
                ChatPane pane = (ChatPane) parent;
                if (!pane.isVisibleSplit()) return nativeContainer;
                pane.overlayEditorController = new WeakReference<>(editor);
                pane.overlayQuickPicker = new WeakReference<>(quickPicker);
                // [Antigravity 2026-12-06] Keep photoOverlay VISIBLE immediately & allow 2s attach window so photo doesn't vanish after 1s
                pane.editorOpeningUntil = android.os.SystemClock.uptimeMillis() + 2000L;
                pane.resolvePhotoInsets();
                pane.photoOverlay.setVisibility(View.VISIBLE);
                pane.requestLayout();
                WeakReference<Object> request = pane.overlayEditorController;
                pane.postDelayed(() -> {
                    if (pane.overlayEditorController != request || pane.photoEditor != null || pane.photoOpening()) return;
                    pane.overlayEditorController = null;
                    pane.overlayQuickPicker = null;
                    resetQuickPickerEditorState(quickPicker);
                    pane.requestPhotoLayout();
                }, 2050L);
                return pane.photoOverlay.getId();
            }
        }
        return nativeContainer;
    }

    /** Resolves quick_picker_fragment inside QuickPicker or pane.photoOverlay on ancestor ChatPane. */
    public static View findOverlayOrChildView(View root, int id) {
        if (root == null) return null;
        View found = root.findViewById(id);
        if (found != null) return found;
        for (android.view.ViewParent parent = root.getParent(); parent instanceof View;
                parent = parent.getParent()) {
            if (parent instanceof ChatPane pane) {
                if (pane.photoOverlay != null && pane.photoOverlay.getId() == id) {
                    return pane.photoOverlay;
                }
                break;
            }
        }
        return null;
    }

    public static boolean protectQuickPickerRelease(Object picker, View host) {
        if (host == null) return false;
        for (android.view.ViewParent parent = host.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof ChatPane pane) {
                return pane.overlayQuickPicker != null && pane.overlayQuickPicker.get() == picker
                    && (pane.photoEditorVisible() || pane.photoOpening());
            }
        }
        return false;
    }

    public static void watchFullScreenPhotoEditor(View editor) {
        if (editor == null) return;
        editor.setTag(FULL_SCREEN_PHOTO_TAG, Boolean.TRUE);
        // [Antigravity 2026-12-06] Attach ZenPhotoEditor (zoomable drawing/annotation) on BOTH 1-column and 2-column screens
        editor.post(() -> app.template.extension.zalo.media.ZenPhotoEditor.attach(editor));
        editor.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            private final int[] location = new int[2];

            @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                View root = view.getRootView();
                if (root == null || root.getHeight() <= 0) return;
                int safeBottom = 0;
                if (android.os.Build.VERSION.SDK_INT >= 30) {
                    android.view.WindowInsets insets = view.getRootWindowInsets();
                    if (insets != null) {
                        safeBottom = insets.getInsetsIgnoringVisibility(
                            android.view.WindowInsets.Type.navigationBars()
                                | android.view.WindowInsets.Type.displayCutout()).bottom;
                    }
                }
                view.getLocationInWindow(location);
                int maxHeight = root.getHeight() - safeBottom - location[1];
                int currentHeight = b - t;
                if (maxHeight > 0 && currentHeight > maxHeight && view.getLayoutParams() != null) {
                    ViewGroup.LayoutParams params = view.getLayoutParams();
                    if (params.height != maxHeight) {
                        params.height = maxHeight;
                        view.setLayoutParams(params);
                    }
                }
            }
        });
        editor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            private ChatPane owner;

            @Override public void onViewAttachedToWindow(View view) {
                for (android.view.ViewParent parent = view.getParent(); parent instanceof View;
                        parent = parent.getParent()) {
                    if (parent instanceof ChatPane) {
                        owner = (ChatPane) parent;
                        owner.photoEditor = view;
                        if (!owner.photoEditorInOverlay()) owner.resolvePhotoInsets();
                        owner.requestPhotoLayout();
                        break;
                    }
                }
            }

            @Override public void onViewDetachedFromWindow(View view) {
                if (owner != null && owner.photoEditor == view) {
                    ChatPane pane = owner;
                    pane.photoEditor = null;
                    pane.editorOpeningUntil = 0L;
                    pane.requestPhotoLayout();
                    WeakReference<Object> picker = pane.overlayQuickPicker;
                    pane.postOnAnimation(() -> {
                        if (pane.photoEditor != null || pane.overlayQuickPicker != picker || pane.photoOpening()) return;
                        pane.overlayEditorController = null;
                        pane.overlayQuickPicker = null;
                        if (picker != null) resetQuickPickerEditorState(picker.get());
                    });
                }
                owner = null;
            }
        });
    }

    private static void resetQuickPickerEditorState(Object picker) {
        if (picker == null) return;
        try {
            Class<?> type = picker.getClass();
            type.getField("v2").setBoolean(picker, false);
            Object gallery = type.getField("V1").get(picker);
            if (gallery != null) gallery.getClass().getField("a2").setBoolean(gallery, false);
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            Log.w(TAG, "Could not reset the quick picker after closing the editor", unavailable);
        }
    }

    public static boolean settleFoldPhotoPicker(View host, View heightContainer, float target,
            int targetHeight, android.animation.AnimatorListenerAdapter listener) {
        if (host == null || !isFoldList(host) || !foldEnabled(host)
                || target <= host.getTranslationY()
                || !android.animation.ValueAnimator.areAnimatorsEnabled()) return false;
        android.animation.ObjectAnimator position = android.animation.ObjectAnimator.ofFloat(
            host, "position", host.getTranslationY(), target);
        android.animation.AnimatorSet settle = new android.animation.AnimatorSet();
        if (heightContainer == null) {
            settle.play(position);
        } else {
            settle.playTogether(position, android.animation.ObjectAnimator.ofInt(
                heightContainer, "height", heightContainer.getHeight(), targetHeight));
        }
        settle.setDuration(250);
        settle.setInterpolator(new android.view.animation.DecelerateInterpolator());
        settle.addListener(listener);
        settle.start();
        return true;
    }

    public static boolean shouldCloseExpandedPhotoPicker(Object picker, MotionEvent event, float position) {
        if (event == null || event.getActionMasked() != MotionEvent.ACTION_UP) return false;
        try {
            Class<?> type = picker.getClass();
            if (type.getField("Q1").getInt(picker) != 107 || !type.getField("g2").getBoolean(picker)
                    || !type.getField("D1").getBoolean(picker) || type.getField("W2").getBoolean(picker)) return false;
            View host = (View) type.getField("r1").get(picker);
            if (host == null || !isFoldList(host)) return false;
            ChatPane pane = null;
            for (android.view.ViewParent parent = host.getParent(); parent instanceof View;
                    parent = parent.getParent()) {
                if (parent instanceof ChatPane owner) {
                    pane = owner;
                    break;
                }
            }
            if (pane == null || pane.photoEditorVisible() || event.getDownTime() != pane.pickerDownTime) return false;
            float vertical = event.getRawY() - pane.pickerDownY;
            float horizontal = Math.abs(event.getRawX() - pane.pickerDownX);
            int slop = android.view.ViewConfiguration.get(host.getContext()).getScaledTouchSlop();
            if (vertical <= slop || vertical <= horizontal * 1.35f) return false;
            float expandedPosition = type.getField("w1").getFloat(picker);
            return position > expandedPosition + android.view.ViewConfiguration.get(host.getContext()).getScaledTouchSlop();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not read the expanded photo picker drag", failure);
            return false;
        }
    }

    public static int fitAttachmentPicker(Object picker, int nativeHeight) {
        try {
            Class<?> type = picker.getClass();
            if (type.getField("Q1").getInt(picker) != 107) return nativeHeight;
            View grid = (View) type.getField("m3").get(picker);
            if (grid == null) return nativeHeight;
            for (WeakReference<ChatPane> reference : panes.values()) {
                ChatPane pane = reference.get();
                if (pane == null || !pane.isShown() || pane.rightPane.getVisibility() != View.VISIBLE) continue;
                if (grid.getWindowToken() != pane.getWindowToken()) continue;
                Rect bounds = new Rect();
                if (!pane.rightPane.getLocalVisibleRect(bounds)
                        || bounds.width() != pane.rightPane.getWidth()) continue;
                int columnWidth = pane.rightPane.getWidth();
                if (columnWidth <= 0) continue;
                ViewGroup.LayoutParams params = grid.getLayoutParams();
                if (params != null && params.width != columnWidth) {
                    params.width = columnWidth;
                    grid.requestLayout();
                }
                float density = grid.getResources().getDisplayMetrics().density;
                int limit = Math.min(Math.round(288 * density), pane.rightPane.getHeight() * 2 / 3);
                return Math.min(Math.max(nativeHeight, Math.round(248 * density)), Math.max(1, limit));
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not fit the attachment picker", failure);
        }
        return nativeHeight;
    }

    public static void configureFoldDiscovery(Object destination, Bundle arguments) {
        if (arguments == null || !arguments.containsKey(DOCK_DETAIL_TITLE)) return;
        try {
            destination.getClass().getField("E1").setBoolean(destination, true);
        } catch (ReflectiveOperationException failure) {
            Log.w(TAG, "Could not configure embedded Discovery", failure);
        }
    }

    public static View wrapDockDetail(Object destination, View content, Bundle arguments) {
        if (content == null) return null;
        String title = arguments == null ? null : arguments.getString(DOCK_DETAIL_TITLE);
        if (title == null) return content;
        Context context = content.getContext();
        android.widget.LinearLayout page = new android.widget.LinearLayout(context);
        page.setOrientation(android.widget.LinearLayout.VERTICAL);
        page.setBackgroundColor(ZaloUi.section(context, ZaloUi.isDarkMode(context)));
        android.widget.LinearLayout header = new android.widget.LinearLayout(context);
        header.setTag("zen_fold_dock_detail_header");
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(ZaloUi.foldHeaderColor(context, ZaloUi.isDarkMode(context)));
        page.addView(header, new android.widget.LinearLayout.LayoutParams(-1, Math.round(48 * context.getResources().getDisplayMetrics().density)));
        TextView label = new TextView(context);
        label.setPaddingRelative(Math.round(16 * context.getResources().getDisplayMetrics().density), 0, 0, 0);
        label.setText(title);
        label.setTextSize(16f);
        label.setTypeface(app.template.extension.zalo.navigation.MessageProfileHeader.titleTypeface(context));
        label.setTextColor(android.graphics.Color.WHITE);
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        if (android.os.Build.VERSION.SDK_INT >= 28) label.setAccessibilityHeading(true);
        header.addView(label, new android.widget.LinearLayout.LayoutParams(0, -2, 1f));
        if (TIMELINE.equals(destination.getClass().getName())) {
            addDockHeaderAction(header, "icon_header_newpost", android.R.drawable.ic_input_add,
                "Đăng bài", () -> runTimelineAction(content, 8));
            addDockHeaderAction(header, "icon_header_notification", android.R.drawable.ic_dialog_info,
                "Thông báo", () -> runTimelineAction(content, 4));
        }
        page.addView(content, new android.widget.LinearLayout.LayoutParams(-1, 0, 1f));
        return page;
    }

    private static void addDockHeaderAction(android.widget.LinearLayout header, String drawable, int fallback,
            String description, Runnable action) {
        Context context = header.getContext();
        android.widget.ImageButton button = new android.widget.ImageButton(context, null,
            android.R.attr.borderlessButtonStyle);
        int resource = context.getResources().getIdentifier(drawable, "drawable", context.getPackageName());
        button.setImageResource(resource == 0 ? fallback : resource);
        button.setImageTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE));
        button.setScaleType(ImageView.ScaleType.FIT_CENTER);
        float density = context.getResources().getDisplayMetrics().density;
        int padding = Math.round(12 * density);
        button.setPadding(padding, padding, padding, padding);
        button.setContentDescription(description);
        button.setOnClickListener(view -> action.run());
        header.addView(button, new android.widget.LinearLayout.LayoutParams(Math.round(48 * density), -1));
    }

    private static void runTimelineAction(View source, int action) {
        try {
            Class<?> nativeMain = Class.forName("com.zing.zalo.ui.maintab.MainTabView", false,
                source.getClass().getClassLoader());
            Object owner;
            try {
                owner = nativeMain.getMethod("A6").invoke(null);
            } catch (NoSuchMethodException fallback) {
                owner = nativeMain.getMethod("z6").invoke(null);
            }
            if (owner != null) {
                try {
                    nativeMain.getMethod("x5", int.class).invoke(owner, action);
                } catch (NoSuchMethodException fallback) {
                    nativeMain.getMethod("w5", int.class).invoke(owner, action);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not invoke the Timeline action", failure);
        }
    }

    static boolean dissolveSocialDetailBeforeSwipe(View source, Runnable continuation) {
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane == null || !pane.isVisibleSplit()
                    || pane.rightDetail == null || !pane.rightPersonalTool
                    || pane.getWindowToken() != source.getWindowToken()) continue;
            String detailType = pane.rightDetail.getClass().getName();
            if (!TIMELINE.equals(detailType) && !DISCOVERY.equals(detailType) && !pane.hasSocialTab()) continue;
            if (ThanosEffect.animateSurface(pane.chat, () -> {})) {
                continuation.run();
                return true;
            }
        }
        return false;
    }
    public static boolean onMainTabClick(View tabBar, int index) {
        var dockHost = app.template.extension.zalo.navigation.DialogDock.hostOf(tabBar);
        if (dockHost != null && dockHost.routeNativeTab(index)) return true;
        FoldDockSwipe.onDockSelected(tabBar, index);
        var activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(tabBar.getContext());
        android.os.IBinder mainWindow = dockHost != null && activity != null
            ? activity.getWindow().getDecorView().getWindowToken() : tabBar.getWindowToken();
        try {
            Class<?> tabs = Class.forName("ykf", false, tabBar.getClass().getClassLoader());
            Object model = tabs.getMethod("h").invoke(null);
            int personalIndex = tabs.getField("h").getInt(model);
            if (index == personalIndex) app.template.extension.zalo.navigation.ConversationFolders.dismissFolderColors();
            int contactsIndex = (Integer) tabs.getMethod("l").invoke(model);
            int messagesIndex = (Integer) tabs.getMethod("k").invoke(model);
            int discoveryIndex = (Integer) tabs.getMethod("e").invoke(model);
            int timelineIndex = (Integer) tabs.getMethod("n").invoke(model);
            int groupsIndex = tabs.getField("d").getInt(model);
            int moreIndex = tabs.getField("g").getInt(model);
            for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
                ChatPane pane = entry.getValue().get();
                if (pane == null || !pane.messages || !pane.isVisibleSplit()
                        || pane.getWindowToken() != mainWindow) continue;
                if (index == messagesIndex && !pane.personal.isShown()
                        && !pane.rightPersonalTool) {
                    selectDock(tabBar, index);
                    return true;
                }
                pane.clearSettingsReturnState();
                if (pane.rightDetail != null) pane.closeChatImmediately(pane.rightDetail);
                if (index >= 0 && (index == discoveryIndex || index == timelineIndex
                        || index == groupsIndex || index == moreIndex)) {
                    String type = index == timelineIndex ? TIMELINE : index == groupsIndex ? GROUPS : DISCOVERY;
                    if (!pane.showSocialTab(entry.getKey(), index, type, index == discoveryIndex)) {
                        return false;
                    }
                    selectDock(tabBar, index);
                    return true;
                }
                if (index != personalIndex && index != contactsIndex) {
                    boolean returningToMessages = pane.personal.isShown() && index == messagesIndex;
                    pane.closePersonal();
                    if (returningToMessages && dockHost == null) slideDockPage(pane.list);
                    return false;
                }
                boolean opened = index == contactsIndex ? pane.showContacts(entry.getKey())
                    : pane.showPersonal(entry.getKey());
                if (opened) {
                    selectDock(tabBar, index);
                    return true;
                }
                return false;
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not switch the Fold list tab", failure);
        }
        return false;
    }

    public static void selectTabFromDialog(android.app.Activity activity, View dock, int index) {
        int pagerId = activity.getResources().getIdentifier("pager", "id", activity.getPackageName());
        View pager = activity.findViewById(pagerId);
        if (pager == null) return;
        if (onMainTabClick(dock, index)) return;
        try {
            Object adapter = pager.getClass().getMethod("getAdapter").invoke(pager);
            if (adapter == null || index < 0 || index >= getAdapterCount(adapter)) {
                return;
            }
            switchDockPage(pager, index, false);
            selectDock(dock, index);
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            Log.w(TAG, "Could not select the dock tab from Zen settings", unavailable);
        }
    }

    private static void selectDock(View dock, int index) {
        try {
            FoldDockSwipe.onDockSelected(dock, index);
            dock.getClass().getMethod("h", int.class).invoke(dock, index);
            dock.invalidate();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not highlight the selected tab", failure);
        }
    }

    private static boolean foldEnabled(View view) {
        return !ZenPrefs.stockAppearance(view.getContext())
            && ZenPrefs.bool(view.getContext(), ZenPrefs.FOLD_MESSAGES, false);
    }

    static boolean isNarrowBackSurface(View page) {
        View root = page.getRootView();
        return page.isShown() && !ZenPrefs.stockAppearance(page.getContext())
            && root.getWidth() < MIN_WIDTH_DP * page.getResources().getDisplayMetrics().density;
    }

    static boolean useFoldDockSwipe(View pager) {
        return isFoldWidth(pager);
    }

    public static boolean isFoldWidth(View pager) {
        return foldEnabled(pager) && isWideDockViewport(pager);
    }

    public static void syncPhoneLandscapeOrientation(Context context) {
        if (context == null) return;
        android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(context);
        if (activity == null) return;
        boolean allowLandscape = !ZenPrefs.stockAppearance(context)
            && ZenPrefs.bool(context, ZenPrefs.FOLD_LANDSCAPE_PHONE, false);
        int target = allowLandscape
            ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
            : android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        if (activity.getRequestedOrientation() != target) {
            try {
                activity.setRequestedOrientation(target);
            } catch (RuntimeException ignored) { }
        }
    }

    public static boolean isWideDockViewport(View view) {
        float density = view.getResources().getDisplayMetrics().density;
        if (view.getWidth() >= MIN_WIDTH_DP * density) return true;
        return ZenPrefs.bool(view.getContext(), ZenPrefs.FOLD_LANDSCAPE_PHONE, false)
            && view.getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
            && view.getWidth() >= 500 * density;
    }

    public static void showMessagesHome(Context context, View dock) {
        android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(context);
        if (activity == null) return;
        int pagerId = context.getResources().getIdentifier("pager", "id", context.getPackageName());
        View pager = activity.findViewById(pagerId);
        if (pager == null) return;
        try {
            Class<?> tabs = Class.forName("ykf", false, pager.getClass().getClassLoader());
            Object model = tabs.getMethod("h").invoke(null);
            int index = (Integer) tabs.getMethod("k").invoke(model);
            if (index < 0) return;
            FoldReveal.cancelEntrance(pager);
            if ((Integer) pager.getClass().getMethod("getCurrentItem").invoke(pager) != index) {
                pager.getClass().getMethod("setCurrentItem", int.class, boolean.class).invoke(pager, index, false);
            }
            if (dock == null) {
                int dockId = context.getResources().getIdentifier("sliding_tabs", "id", context.getPackageName());
                dock = activity.findViewById(dockId);
            }
            if (dock != null && dock.getClass().getName().equals("com.zing.zalo.ui.maintab.widget.CustomMainTab")) {
                FoldDockSwipe.onDockSelected(dock, index);
                dock.getClass().getMethod("h", int.class).invoke(dock, index);
            }
            for (WeakReference<ChatPane> reference : panes.values()) {
                ChatPane pane = reference.get();
                if (pane == null || !pane.messages || pane.getWindowToken() != pager.getWindowToken()) continue;
                for (android.view.ViewParent parent = pane.getParent(); parent instanceof View; parent = parent.getParent()) {
                    if (parent != pager) continue;
                    FoldReveal.cancelEntrance(pane.list);
                    pane.closePersonal();
                    if (!pane.chatClosing && pane.rightDetail != null) pane.closeChatImmediately(pane.rightDetail);
                    break;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not return to the Fold Messages home", failure);
        }
    }

    public static boolean useFoldTimelineDock(View pager) {
        if (!isFoldWidth(pager)) return false;
        try {
            Class<?> tabs = Class.forName("ykf", false, pager.getClass().getClassLoader());
            Object model = tabs.getMethod("h").invoke(null);
            return tabs.getMethod("n").invoke(model).equals(pager.getClass().getMethod("getCurrentItem").invoke(pager));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return false;
        }
    }

    public static void switchDockPage(View pager, int index, boolean nativeSmoothScroll) {
        try {
            Class<?> type = pager.getClass();
            boolean animate = foldEnabled(pager) && android.animation.ValueAnimator.areAnimatorsEnabled();
            boolean changed = animate && (Integer) type.getMethod("getCurrentItem").invoke(pager) != index;
            type.getMethod("setCurrentItem", int.class, boolean.class)
                .invoke(pager, index, !animate && nativeSmoothScroll);
            if (changed) slideDockPage(pager);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not switch the selected dock page", failure);
        }
    }

    public static void animateDockFromSettings(View pager) {
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
        View left = visibleListColumn(pager, new Rect());
        View target = left == null ? null : swipeableLeftPage(left);
        if (target == null) target = left;
        if (target != null) slideDockPage(target);
        else if (!isFoldWidth(pager)) slideDockPage(pager);
    }
    public static void animateMessagesColumn(View pager) {
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
        View left = visibleListColumn(pager, new Rect());
        if (left == null) return;
        FoldReturnSwipe.slideInFromLeft(left, 440);
        if (!isCompactColumn(pager)) return;
        Context context = pager.getContext();
        int dockId = context.getResources().getIdentifier("sliding_tabs", "id", context.getPackageName());
        View dock = dockId == 0 ? null : pager.getRootView().findViewById(dockId);
        View messages = dock == null ? null
            : app.template.extension.zalo.navigation.ZenNavigationBar.findNativeMessagesTab(dock);
        if (messages != null) FoldReturnSwipe.slideInFromLeft(messages, 440);
    }
    private static void slideDockPage(View page) {
        // The swipe already reveals the message list in its final position.
        if (FoldDockSwipe.isSwitchingFromSwipe()) return;
        FoldReturnSwipe.slideInFromLeft(page);
    }

    public static boolean isFoldList(View view) {
        android.view.ViewParent parent = view.getParent();
        while (parent instanceof View && !(parent instanceof ChatPane)) parent = parent.getParent();
        return parent instanceof ChatPane && ((ChatPane) parent).isWide(((ChatPane) parent).getWidth());
    }

    public static void centerMessageMenuPreview(View root) {
        if (root == null) return;
        android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(root.getContext());
        if (activity == null) return;
        ChatPane activePane = null;
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane != null && pane.isVisibleSplit() && pane.chatClass != null
                    && pane.chatClass.isInstance(pane.rightDetail)
                    && app.template.extension.zalo.shared.ZaloEnv.activityOf(pane.getContext()) == activity) {
                activePane = pane;
                break;
            }
        }
        if (activePane == null) return;
        ChatPane sourcePane = activePane;
        int previewId = root.getResources().getIdentifier("chat_recycler_view", "id", root.getContext().getPackageName());
        int actionsId = root.getResources().getIdentifier("menu_list", "id", root.getContext().getPackageName());
        View preview = root.findViewById(previewId);
        View actions = root.findViewById(actionsId);
        if (!(preview instanceof ViewGroup) || actions == null) return;
        ViewGroup rows = (ViewGroup) preview;
        // [Antigravity 2026-12-06] Detach PreDrawListener on window detach & cache getBubbleRect reflection Method
        android.view.ViewTreeObserver.OnPreDrawListener alignPreview = new android.view.ViewTreeObserver.OnPreDrawListener() {
            private final int[] location = new int[2];
            private View alignedRow;
            private float appliedOffset;
            private Class<?> cachedRowClass;
            private java.lang.reflect.Method cachedBubbleMethod;

            @Override public boolean onPreDraw() {
                View row = rows.getChildCount() == 1 && sourcePane.isVisibleSplit() ? rows.getChildAt(0) : null;
                if (row != alignedRow) {
                    if (alignedRow != null) alignedRow.setTranslationX(alignedRow.getTranslationX() - appliedOffset);
                    alignedRow = row;
                    appliedOffset = 0f;
                }
                if (row == null || row.getWidth() == 0 || actions.getWidth() == 0) return true;
                try {
                    Class<?> rowClass = row.getClass();
                    if (rowClass != cachedRowClass) {
                        cachedRowClass = rowClass;
                        cachedBubbleMethod = rowClass.getMethod("getBubbleRect");
                    }
                    if (cachedBubbleMethod == null) return true;
                    Rect bubble = (Rect) cachedBubbleMethod.invoke(row);
                    if (bubble == null || bubble.isEmpty()) return true;
                    actions.getLocationInWindow(location);
                    float center = location[0] + actions.getWidth() / 2f;
                    row.getLocationInWindow(location);
                    float shift = center - (location[0] + bubble.exactCenterX());
                    if (Math.abs(shift) >= 1f) {
                        row.setTranslationX(row.getTranslationX() + shift);
                        appliedOffset += shift;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    cachedBubbleMethod = null;
                    // Other preview row types keep their native alignment.
                }
                return true;
            }
        };
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(alignPreview);
            }
            @Override public void onViewDetachedFromWindow(View view) {
                android.view.ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(alignPreview);
            }
        });
        if (root.isAttachedToWindow()) root.getViewTreeObserver().addOnPreDrawListener(alignPreview);
    }

    public static void traceInfoClick(View view) {
        if (view == null) return;
        for (android.view.ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof ChatPane) {
                ChatPane pane = (ChatPane) parent;
                if (pane.isVisibleSplit()) pane.rebindInfoActionController();
                return;
            }
        }
    }

    public static void traceInfoDispatch(Object presenter, Object option) {
        if (option != null && ownsInfoPresenter(presenter)) {
            Log.d(TAG, "Chat info item reached native action dispatch");
        }
    }

    public static void traceInfoOption(Object presenter, Object option) {
        if (presenter == null || !ownsInfoPresenter(presenter)) return;
        if (option == null) {
            Log.d(TAG, "Chat info row has no bound option");
            return;
        }
        try {
            ClassLoader loader = option.getClass().getClassLoader();
            int kind = Class.forName("m44", false, loader).getField("a").getInt(option);
            Class<?> action = Class.forName("q44", false, loader);
            int id = action.isInstance(option) ? action.getField("b").getInt(option) : -1;
            Log.d(TAG, "Chat info presenter=" + presenter.getClass().getSimpleName()
                + " optionType=" + kind + " actionId=" + id);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not inspect chat info option", failure);
        }
    }

    /**
     * Legacy decision method for the group ChatInfo option handler (mf1.O).
     *
     * <p>Builds up to 2.3.1.0 still carry the old injected call at the top of {@code mf1.O}; the hook
     * reads this method and, when it returns false, routes every row through the base handler
     * {@code kf1.O}, whose switch only covers option types 1..9. Option type 13 — the group
     * album/files/link rows, including "Ảnh/Video" in Thông tin nhóm — then reaches no branch and the
     * tap does nothing.
     *
     * <p>Always answering {@code true} keeps native dispatch, so type 13 reaches its own branch again.
     * The method body is intentionally signature-compatible so this class can also ship as an OTA
     * hotfix: replacing the method instead of removing it keeps the injected call sites linkable.
     * Builds that no longer inject the hook never call it.
     */
    public static boolean useDirectGroupInfoDispatch(Object presenter, Object option) {
        return true;
    }

    private static boolean ownsInfoPresenter(Object presenter) {
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane == null || !pane.messages || !pane.isVisibleSplit() || pane.rightDetail == null
                    || pane.chatClass == null || !pane.chatClass.isInstance(pane.rightDetail)) continue;
            try {
                Object info;
                try {
                    info = pane.chatClass.getField("P1").get(pane.rightDetail);
                } catch (NoSuchFieldException fallback) {
                    info = pane.chatClass.getField("O1").get(pane.rightDetail);
                }
                if (info != null) {
                    Object infoPresenter;
                    try {
                        infoPresenter = info.getClass().getMethod("R6").invoke(info);
                    } catch (NoSuchMethodException fallback) {
                        infoPresenter = info.getClass().getMethod("Q6").invoke(info);
                    }
                    if (infoPresenter == presenter) return true;
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not trace chat info dispatch", failure);
            }
        }
        return false;
    }

    public static boolean useStandardDocumentsBackground(View row, String conversationId) {
        return "204278670".equals(conversationId) && !ZenPrefs.stockAppearance(row.getContext());
    }

    private static final java.util.Map<View, SelectionRow> selectionRows = new java.util.WeakHashMap<>();

    public static void bindSelectionRow(View row, String id, Integer folderColor) {
        SelectionRow state = selectionRows.get(row);
        if (state == null) {
            state = new SelectionRow();
            selectionRows.put(row, state);
            row.addOnAttachStateChangeListener(state);
            row.addOnLayoutChangeListener(state);
        }
        state.id = id;
        state.folderColor = folderColor;
        state.update(row);
    }

    public static void beforeConversationRowMeasure(View row) {
        SelectionRow state = selectionRows.get(row);
        if (state != null) state.updateSpacing(row, isFoldList(row), folderPreviewSource(row));
    }

    /** Returns the screen-window X center of the first visible conversation row avatar in {@code pager}. */
    public static int visibleListAvatarCenterX(View pager) {
        if (pager == null) return -1;
        int[] loc = new int[2];
        for (java.util.Map.Entry<View, SelectionRow> entry : selectionRows.entrySet()) {
            View row = entry.getKey();
            SelectionRow state = entry.getValue();
            if (row == null || !row.isAttachedToWindow() || !row.isShown() || row.getWidth() <= 0) continue;
            android.view.ViewParent parent = row.getParent();
            while (parent instanceof View && parent != pager) parent = parent.getParent();
            if (parent != pager) continue;
            int center = state.avatarCenterInWindow(row, loc);
            if (center > 0) return center;
        }
        return -1;
    }

    public static void updateConversationHeaderAnchors(View column, View headerAvatar, View headerName) {
        if (!(column.getParent() instanceof ChatPane)) return;
        ChatPane pane = (ChatPane) column.getParent();
        int center = -1;
        if (headerAvatar != null && headerAvatar.isShown() && headerAvatar.getWidth() > 0) {
            headerAvatar.getLocationInWindow(pane.avatarAnchorLocation);
            center = pane.avatarAnchorLocation[0] * 2 + headerAvatar.getWidth();
        }
        int nameLeft = headerNameLeft(headerName, pane.avatarAnchorLocation);
        if (pane.avatarAnchorCenter != center || pane.headerNameAnchorLeft != nameLeft) {
            pane.avatarAnchorCenter = center;
            pane.headerNameAnchorLeft = nameLeft;
            selectionRows.forEach((row, state) -> state.update(row));
        }
    }

    private static int headerNameLeft(View name, int[] location) {
        if (!(name instanceof TextView) || !name.isShown() || name.getWidth() <= 0) return -1;
        name.getLocationInWindow(location);
        return location[0] + ((TextView) name).getCompoundPaddingLeft();
    }

    public static void bindFolderPreviewSource(View preview, View source) {
        preview.setTag(FOLDER_PREVIEW_SOURCE, source);
    }

    private static View folderPreviewSource(View row) {
        for (android.view.ViewParent parent = row.getParent(); parent instanceof View; parent = parent.getParent()) {
            Object source = ((View) parent).getTag(FOLDER_PREVIEW_SOURCE);
            if (source instanceof View) return (View) source;
        }
        return null;
    }

    private static final class SelectionRow implements View.OnAttachStateChangeListener, View.OnLayoutChangeListener {
        private String id;
        private Integer folderColor;
        private final android.graphics.drawable.ColorDrawable tint = new android.graphics.drawable.ColorDrawable();
        private boolean highlighted;
        private Object rowInsets;
        private Object avatarInsets;
        private java.lang.reflect.Field startInset;
        private java.lang.reflect.Field avatarEndInset;
        private java.lang.reflect.Field avatarWidth;
        private java.lang.reflect.Field avatarStartMargin;
        private Object avatarPosition;
        private int originalStart;
        private int originalGap;
        private int originalEnd;
        private java.lang.reflect.Field endInset;
        private final int[] spacingLocation = new int[2];

        int avatarCenterInWindow(View row, int[] loc) {
            try {
                if (rowInsets == null) {
                    Object item = row.getClass().getMethod("getMListItemModule").invoke(row);
                    if (item == null) return -1;
                    Object itemParams = item.getClass().getField("k").get(item);
                    Object avatarModule = row.getClass().getMethod("getMAvatar").invoke(row);
                    Object avatarLayout = avatarModule.getClass().getField("k").get(avatarModule);
                    int sInset = itemParams.getClass().getField("k").getInt(itemParams);
                    int aWidth = avatarLayout.getClass().getField("c").getInt(avatarLayout);
                    int aStart = avatarLayout.getClass().getField("k").getInt(avatarLayout);
                    if (aWidth <= 0) return -1;
                    row.getLocationInWindow(loc);
                    return loc[0] + row.getPaddingLeft() + sInset + aStart + aWidth / 2;
                }
                int width = avatarWidth.getInt(avatarPosition);
                if (width <= 0) return -1;
                row.getLocationInWindow(loc);
                return loc[0] + row.getPaddingLeft() + startInset.getInt(rowInsets)
                    + avatarStartMargin.getInt(avatarPosition) + width / 2;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                return -1;
            }
        }

        void update(View row) {
            update(row, true);
        }

        void update(View row, boolean updateInsets) {
            ChatPane pane = null;
            View branch = row;
            for (android.view.ViewParent parent = row.getParent(); parent instanceof View; parent = parent.getParent()) {
                if (parent instanceof ChatPane) {
                    pane = (ChatPane) parent;
                    break;
                }
                branch = (View) parent;
            }
            boolean foldList = row.isAttachedToWindow() && pane != null && pane.messages
                && branch == pane.list && pane.rightPane.getVisibility() == View.VISIBLE;
            if (updateInsets) updateSpacing(row, foldList, folderPreviewSource(row));
            if (foldList && !id.isEmpty()
                    && id.equals(pane.selectedConversation)) {
                boolean dark = ZaloUi.isDarkMode(row.getContext(), pane.list);
                int color = folderColor == null ? (dark ? 0x0CFFFFFF : 0x08000000)
                    : ((dark ? 0x1A : 0x12) << 24) | (folderColor & 0xFFFFFF);
                tint.setColor(color);
                tint.setBounds(0, 0, row.getWidth(), row.getHeight());
                if (!highlighted) row.getOverlay().add(tint);
                highlighted = true;
            } else if (highlighted) {
                row.getOverlay().remove(tint);
                highlighted = false;
            }
        }

        private void updateSpacing(View row, boolean foldList, View previewSource) {
            foldList |= previewSource != null;
            if (!foldList && rowInsets == null) return;
            try {
                if (rowInsets == null) {
                    Object item = row.getClass().getMethod("getMListItemModule").invoke(row);
                    if (item == null) return;
                    Object avatar = item.getClass().getField("K1").get(item);
                    Object itemParams = item.getClass().getField("k").get(item);
                    Object avatarParams = avatar.getClass().getField("k").get(avatar);
                    Object avatarModule = row.getClass().getMethod("getMAvatar").invoke(row);
                    Object avatarLayout = avatarModule.getClass().getField("k").get(avatarModule);
                    startInset = itemParams.getClass().getField("k");
                    avatarEndInset = avatarParams.getClass().getField("q");
                    avatarWidth = avatarLayout.getClass().getField("c");
                    avatarStartMargin = avatarLayout.getClass().getField("k");
                    avatarPosition = avatarLayout;
                    endInset = itemParams.getClass().getField("m");
                    originalEnd = endInset.getInt(itemParams);
                    originalStart = startInset.getInt(itemParams);
                    originalGap = avatarEndInset.getInt(avatarParams);
                    rowInsets = itemParams;
                    avatarInsets = avatarParams;
                }
                // The supplied Fold image is scaled. 24 dp renders at about 22 px in it.
                int spacing = Math.round(24 * row.getResources().getDisplayMetrics().density);
                int start = foldList ? spacing : originalStart;
                int gap = foldList ? spacing : originalGap;
                int end = originalEnd;
                if (foldList) {
                    View root = previewSource == null ? row.getRootView() : previewSource.getRootView();
                    View headerAvatar = root.findViewWithTag("zen_message_header_avatar");
                    end = spacing;
                    if (headerAvatar != null && headerAvatar.isShown()
                            && headerAvatar.getWidth() > 0 && row.isAttachedToWindow()) {
                        float density = row.getResources().getDisplayMetrics().density;
                        headerAvatar.getLocationInWindow(spacingLocation);
                        float center = spacingLocation[0] + headerAvatar.getWidth() / 2f;
                        int nameLeft = headerNameLeft(root.findViewWithTag("zen_message_header_name"),
                            spacingLocation);
                        // Use layout coordinates so the press animation cannot shift the insets.
                        View rowParent = (View) row.getParent();
                        if (rowParent != null && rowParent.getWidth() > 0
                                && rowParent.getWidth() <= Math.round((COMPACT_COLUMN_DP + 8) * density)) {
                            // Compensate 1px divider / actionbar right bias in compact Rail mode (shift 1dp left).
                            center -= density;
                        }
                        View anchor = previewSource == null ? rowParent : previewSource;
                        anchor.getLocationInWindow(spacingLocation);
                        spacingLocation[0] += row.getLeft() - rowParent.getScrollX();
                        int width = avatarWidth.getInt(avatarPosition);
                        if (width > 0) {
                            int avatarLeft = Math.round(center - spacingLocation[0] - width / 2f);
                            if (avatarLeft >= 0 && avatarLeft <= spacing * 2) {
                                start = Math.max(0, avatarLeft - row.getPaddingLeft()
                                    - avatarStartMargin.getInt(avatarPosition));
                                end = Math.max(0, avatarLeft - row.getPaddingRight());
                                int avatarRight = spacingLocation[0] + row.getPaddingLeft() + start
                                    + avatarStartMargin.getInt(avatarPosition) + width;
                                gap = nameLeft >= 0 ? Math.max(0, nameLeft - avatarRight)
                                    : Math.max(0, spacing * 2 - start);
                            }
                        }
                    }
                }
                if (startInset.getInt(rowInsets) == start && avatarEndInset.getInt(avatarInsets) == gap
                        && endInset.getInt(rowInsets) == end) return;
                endInset.setInt(rowInsets, end);
                startInset.setInt(rowInsets, start);
                avatarEndInset.setInt(avatarInsets, gap);
                row.requestLayout();
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Use Zalo's spacing when its row modules are unavailable.
            }
        }

        @Override public void onViewAttachedToWindow(View row) { update(row); }

        @Override public void onViewDetachedFromWindow(View row) {
            updateSpacing(row, false, null);
            if (highlighted) row.getOverlay().remove(tint);
            highlighted = false;
        }

        @Override public void onLayoutChange(View row, int l, int t, int r, int b,
                int oldL, int oldT, int oldR, int oldB) { update(row); }
    }

    private static final WeakHashMap<View, Boolean> fittedPickerHeaders = new WeakHashMap<>();

    public static View expandedPickerHeader(View pane) {
        for (java.util.Map.Entry<View, Boolean> entry : fittedPickerHeaders.entrySet()) {
            View header = entry.getKey();
            if (header == null || !entry.getValue() || !header.isShown()) continue;
            for (android.view.ViewParent parent = header.getParent(); parent instanceof View;
                    parent = parent.getParent()) {
                if (parent == pane) return header;
            }
        }
        return null;
    }

    public static void fitExpandedPickerHeader(Object picker) {
        try {
            Class<?> screen = Class.forName("tfw", false, picker.getClass().getClassLoader());
            java.lang.reflect.Field actionBar = screen.getDeclaredField("I");
            actionBar.setAccessible(true);
            Object bar = actionBar.get(picker);
            if (!(bar instanceof View)) return;
            View header = (View) bar;
            boolean expanded = picker.getClass().getField("g2").getBoolean(picker);
            if (fittedPickerHeaders.put(header, expanded) == null) fitPhotoPreview(header);
            header.requestLayout();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not fit the expanded photo picker header", failure);
        }
    }

    public static void fitPhotoPreview(View preview) {
        if (preview == null) return;
        preview.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            private final int[] location = new int[2];
            private final Rect clip = new Rect();
            private Integer originalWidth;

            @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                ViewGroup.LayoutParams params = view.getLayoutParams();
                if (params == null) return;
                int limit = photoPreviewWidth(view);
                if (limit > 0 && (originalWidth != null || r - l > limit)) {
                    if (originalWidth == null) originalWidth = params.width;
                    if (params.width != limit) {
                        params.width = limit;
                        view.setLayoutParams(params);
                    }
                } else if (limit <= 0 && originalWidth != null) {
                    params.width = originalWidth;
                    originalWidth = null;
                    view.setLayoutParams(params);
                }
            }

            private int photoPreviewWidth(View view) {
                view.getLocationInWindow(location);
                int left = location[0];
                for (WeakReference<ChatPane> reference : panes.values()) {
                    ChatPane pane = reference.get();
                    if (pane == null || !pane.isVisibleSplit() || pane.getWindowToken() != view.getWindowToken()
                            || !pane.rightPane.getLocalVisibleRect(clip)) continue;
                    pane.rightPane.getLocationInWindow(location);
                    if (left >= location[0] - 1 && left < location[0] + clip.right) {
                        return location[0] + clip.right - left;
                    }
                }
                return 0;
            }
        });
    }

    public static void configureMediaGrid(Object picker, View grid, Object manager) {
        mediaGrids.put(grid, Boolean.TRUE);
        fitPhotoPreview(grid);
        grid.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            private Integer nativeColumns;
            private Integer nativeRightPadding;

            @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                boolean fold = isFoldList(view);
                if (!fold && nativeColumns == null) return;
                try {
                    java.lang.reflect.Field columns = picker.getClass().getField("G1");
                    if (nativeColumns == null) nativeColumns = columns.getInt(picker);
                    if (nativeRightPadding == null) nativeRightPadding = view.getPaddingRight();
                    int count = fold ? 3 : nativeColumns;
                    if (columns.getInt(picker) != count) {
                        manager.getClass().getMethod("H1", int.class).invoke(manager, count);
                        columns.setInt(picker, count);
                    }
                    int rightPadding = nativeRightPadding
                        + (fold ? Math.round(6 * view.getResources().getDisplayMetrics().density) : 0);
                    if (view.getPaddingRight() != rightPadding) {
                        view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), rightPadding, view.getPaddingBottom());
                    }
                    if (!fold) {
                        nativeColumns = null;
                        nativeRightPadding = null;
                    }
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    Log.w(TAG, "Could not set media grid columns", failure);
                }
            }
        });
    }

    public static boolean open(Object owner, Bundle arguments) {
        WeakReference<ChatPane> reference = panes.get(owner);
        ChatPane pane = reference == null ? null : reference.get();
        String conversation = arguments == null ? null : arguments.getString("extra_chat_profile_uid");
        if (conversation != null && !conversation.isEmpty() && pane != null && pane.isVisibleSplit()
                && pane.rightDetail != null && pane.chat.getChildCount() > 0
                && conversation.equals(pane.selectedConversation)) {
            return true;
        }
        return openInPane(owner, null, arguments, 0, 1);
    }

    public static void watchChatForUnfold(Object owner, View root, Bundle arguments) {
        if (root == null || arguments == null) return;
        String conversation = arguments.getString("extra_chat_profile_uid");
        if (conversation == null || conversation.isEmpty()) return;
        ChatNamePopup.bind(owner, root, conversation);
        ChatWallpaper.bind(root);
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            private boolean posted;
            private boolean moved;

            @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                if (moved || posted || r <= l || isInsidePane(view) || !view.isShown()
                        || !foldEnabled(view)) return;
                if (r - l < MIN_WIDTH_DP * view.getResources().getDisplayMetrics().density) {
                    coverConversation = conversation;
                    return;
                }
                posted = true;
                retry(view, 12);
            }

            private void retry(View view, int remaining) {
                view.postOnAnimation(() -> {
                    if (view.isAttachedToWindow() && view.isShown()
                            && !isInsidePane(view)
                            && foldEnabled(view)
                            && view.getWidth() >= MIN_WIDTH_DP * view.getResources().getDisplayMetrics().density) {
                        moved = hasMessagesHost(view) && moveChatBesideList(owner, view, arguments);
                        if (moved && conversation.equals(coverConversation)) coverConversation = null;
                        if (!moved && remaining > 1) {
                            retry(view, remaining - 1);
                            return;
                        }
                    }
                    posted = false;
                });
            }
        });
    }

    private static boolean hasMessagesHost(View chat) {
        if (chat.getWindowToken() == null) return false;
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane != null && pane.messages && pane.isAttachedToWindow()
                    && pane.getWindowToken() == chat.getWindowToken()) return true;
        }
        return false;
    }
    private static boolean isInsidePane(View view) {
        for (android.view.ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof ChatPane) return true;
        }
        return false;
    }

    private static Object chatInfoController(Object chat) {
        try {
            Object controller;
            try {
                controller = chat.getClass().getField("R2").get(chat);
            } catch (NoSuchFieldException fallback) {
                controller = chat.getClass().getField("Q2").get(chat);
            }
            return controller != null && Boolean.TRUE.equals(controller.getClass().getMethod("u").invoke(controller))
                ? controller : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
        }
    }

    private static boolean moveChatBesideList(Object fullChat, View root, Bundle arguments) {
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
            ChatPane pane = entry.getValue().get();
            if (pane == null || !pane.messages || !pane.isAttachedToWindow()
                    || pane.getWindowToken() != root.getWindowToken()) continue;
            try {
                Object fullNavigation = getZViewManager(fullChat);
                if (fullNavigation == null) return false;
                Class<?> baseView = Class.forName("tfw", false, fullChat.getClass().getClassLoader());
                Method close = fullNavigation.getClass().getMethod("w0", baseView, int.class);
                boolean restoreInfo = chatInfoController(fullChat) != null;
                if (!pane.openDetail(entry.getKey(), null, new Bundle(arguments), 0, 1)) return false;
                boolean closed = false;
                try {
                    closed = Boolean.TRUE.equals(close.invoke(fullNavigation, fullChat, 0));
                    if (closed) {
                        pane.recentSearchTap = -1L;
                        if (restoreInfo) pane.restoreInfoAfterUnfold(pane.rightDetail, 12);
                    }
                    return closed;
                } finally {
                    if (!closed) {
                        pane.remove.invoke(pane.navigation, pane.rightDetail, 0);
                        pane.rightDetail = null;
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not move the cover conversation into the Fold pane", failure);
                return false;
            }
        }
        return false;
    }

    public static boolean openFromContacts(Object source, android.content.Intent intent) {
        Bundle arguments = intent.getExtras();
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
            ChatPane pane = entry.getValue().get();
            if (pane != null && pane.personalDetail == source && pane.personal.isShown()
                    && openInPane(entry.getKey(), null, arguments, 1, 0)) return true;
        }
        return openInPane(source, null, arguments, 1, 0);
    }

    public static boolean hasVisibleSplitPane() {
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry
                : new java.util.ArrayList<>(panes.entrySet())) {
            ChatPane pane = entry.getValue().get();
            if (pane != null && pane.messages && pane.isVisibleSplit()) return true;
        }
        return false;
    }

    public static boolean openSettingsInList() {
        return openSettingsInList(null, null);
    }

    public static boolean openSettingsInList(Runnable onReady) {
        return openSettingsInList(onReady, null);
    }

    public static boolean openSettingsInList(Runnable onReady,
            java.util.function.Consumer<Bitmap> onReturnToZen) {
        java.util.List<java.util.Map.Entry<Object, WeakReference<ChatPane>>> snapshot =
            new java.util.ArrayList<>(panes.entrySet());
        for (int pass = 0; pass < 2; pass++) {
            for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : snapshot) {
                ChatPane pane = entry.getValue().get();
                if (pane == null || !pane.messages) continue;
                boolean eligible = pass == 0
                    ? pane.isVisibleSplit()
                    : pane.isAttachedToWindow() && pane.isWide(pane.getWidth());
                if (!eligible) continue;
                try {
                    if (pane.rightDetail != null) pane.closeChatImmediately(pane.rightDetail);
                    if (pane.showSettings(entry.getKey())) {
                        pane.settingsOpenedFromZen = onReturnToZen != null;
                        pane.settingsReturnToZen = onReturnToZen;
                        if (onReady != null) pane.whenLeftSettingsReady(onReady);
                        return true;
                    }
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    Log.w(TAG, "Could not open Settings beside the chat", failure);
                }
            }
        }
        return false;
    }

    public static boolean openSetting(Object owner, Class<?> destination, Bundle arguments, int request) {
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane == null || !pane.messages || !pane.isVisibleSplit() || !pane.ownsLeftSettings(owner)) continue;
            try {
                return pane.openDetail(owner, destination, arguments, request, 0);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not open the selected Settings page beside the menu", failure);
                return false;
            }
        }
        return openInPane(owner, destination, arguments, request, 0);
    }

    public static boolean openChatNotificationSettings(Object owner, int request, int flags,
            Bundle arguments, Class<?> destination) {
        if (destination == null) return false;
        boolean muteSettings = destination.getName().equals(
            "com.zing.zalo.comm.mutechatsetting.ui.MuteSettingAdvanceScreen");
        boolean mutualGroupsFromInfo = MUTUAL_GROUPS.equals(destination.getName()) && arguments != null
            && "rmenu".equals(arguments.getString("STR_SOURCE_START_VIEW"));
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane != null && pane.rightDetail == owner && pane.isVisibleSplit()
                    && (mutualGroupsFromInfo || pane.messages && (muteSettings || pane.visibleChatInfo() != null))) {
                return pane.showChatNotificationSettings(destination, arguments, request, flags);
            }
        }
        return false;
    }

    public static boolean openGlobalSearchInList(Class<?> destination, Bundle arguments) {
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
            ChatPane pane = entry.getValue().get();
            if (pane == null || !pane.messages || !pane.isVisibleSplit() || !pane.hasWindowFocus()) continue;
            try {
                pane.initializeNavigation(entry.getKey());
                return pane.showLeft(destination, arguments, 2);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not open global search in the Fold list", failure);
                return false;
            }
        }
        return false;
    }

    public static boolean openStrangerInbox(Object manager, Class<?> destination, Bundle arguments,
            int request, int flags) {
        if (destination == null
                || !destination.getName().equals("com.zing.zalo.ui.zviews.StrangerMessagesView")) return false;
        try {
            Object host = manager.getClass().getField("k").get(manager);
            for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
                ChatPane pane = entry.getValue().get();
                if (pane == null || !pane.messages || !pane.isVisibleSplit()) continue;
                Object owner = entry.getKey();
                if (getZViewManager(owner) != manager
                        && (host == null || owner.getClass().getField("l").get(owner) != host)) continue;
                return pane.openDetail(owner, destination, arguments, request, flags);
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not open the stranger inbox in the Fold detail pane", failure);
        }
        return false;
    }

    public static boolean openChatFromStrangerInbox(Object source, Bundle arguments) {
        if (source == null || arguments == null) return false;
        for (WeakReference<ChatPane> reference : panes.values()) {
            ChatPane pane = reference.get();
            if (pane != null && pane.messages && pane.rightDetail == source && pane.isVisibleSplit()) {
                return pane.showRightChild(pane.chatClass, arguments, 1, null, 0, false);
            }
        }
        return false;
    }

    public static boolean routeSearchChat(Class<?> destination, Bundle arguments, int request, int flags) {
        if (destination == null || arguments == null
                || !destination.getName().equals("com.zing.zalo.ui.chat.ChatView")) return false;
        long now = android.os.SystemClock.uptimeMillis();
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
            ChatPane pane = entry.getValue().get();
            if (pane == null || !pane.isVisibleSplit() || !pane.isGlobalSearchOpen()
                    || pane.recentSearchTap < 0 || now - pane.recentSearchTap >= 1500L) continue;
            try {
                if (!pane.openDetail(entry.getKey(), null, arguments, request, flags)) return false;
                pane.recentSearchTap = -1L;
                return true;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not route the search result before full-screen navigation", failure);
                return false;
            }
        }
        return false;
    }

    /** Routes ZViews launched from the right chat column (e.g. '+' attachment tools) to the root full-screen manager. */
    public static boolean routeChatScreenToFullScreen(Object manager, Class<?> destination,
            Bundle arguments, int request, String tag, int flags, boolean option) {
        if (manager == null || destination == null) return false;
        String name = destination.getName();
        if (name.equals("com.zing.zalo.ui.chat.ChatView")
                || name.equals(SHARED_MEDIA)
                || name.equals(SHARED_MEDIA_COLLECTION)
                || name.equals(DISCOVERY)
                || name.equals(TIMELINE)
                || name.equals(GROUPS)
                || name.equals(MUTUAL_GROUPS)
                || name.equals("com.zing.zalo.comm.mutechatsetting.ui.MuteSettingAdvanceScreen")
                || name.startsWith("com.zing.zalo.ui.settings.")) {
            return false;
        }
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : new java.util.ArrayList<>(panes.entrySet())) {
            ChatPane pane = entry.getValue().get();
            if (pane == null || !pane.messages || !pane.isVisibleSplit() || pane.rightDetail == null) continue;
            if (pane.navigation != manager) continue;
            try {
                Object rootManager = getZViewManager(entry.getKey());
                if (rootManager == null || rootManager == manager) return false;
                rootManager.getClass().getMethod("R0", Class.class, Bundle.class,
                        int.class, String.class, int.class, boolean.class)
                    .invoke(rootManager, destination, arguments, request, tag, flags, option);
                return true;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not expand chat feature to full screen", failure);
                return false;
            }
        }
        return false;
    }

    public static boolean openChatFromGlobalSearch(Object source, Bundle arguments) {
        if (source == null || arguments == null) return false;
        for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
            ChatPane pane = entry.getValue().get();
            if (pane == null || !pane.isGlobalSearchOpen() || !pane.isVisibleSplit()) continue;
            try {
                if (pane.personalDetail != source) {
                    Object root = source.getClass().getField("x").get(source);
                    while (root instanceof View && root != pane.personal) root = ((View) root).getParent();
                    if (root != pane.personal) continue;
                }
                pane.recentSearchTap = -1L;
                return pane.openDetail(entry.getKey(), null, arguments, 1, 0);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not open the search result beside Global Search", failure);
                return false;
            }
        }
        return false;
    }

    public static boolean openProfilePrivacy(Object source, Class<?> destination, Bundle arguments, int request) {
        app.template.extension.zalo.navigation.ConversationFolders.dismissFolderColors();
        try {
            android.content.Context context = (android.content.Context) source.getClass()
                .getMethod("getContext").invoke(source);
            android.app.Activity activity = context == null ? null
                : app.template.extension.zalo.shared.ZaloEnv.activityOf(context);
            if (activity == null) return false;
            for (java.util.Map.Entry<Object, WeakReference<ChatPane>> entry : panes.entrySet()) {
                ChatPane pane = entry.getValue().get();
                if (pane != null && pane.isVisibleSplit()
                        && app.template.extension.zalo.shared.ZaloEnv.activityOf(pane.getContext()) == activity) {
                    return pane.openDetail(entry.getKey(), destination, arguments, request, 0);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not open profile privacy beside the list", failure);
        }
        return false;
    }

    private static boolean openInPane(Object owner, Class<?> destination, Bundle arguments, int request, int flags) {
        WeakReference<ChatPane> reference = panes.get(owner);
        ChatPane pane = reference == null ? null : reference.get();
        if (pane == null || !pane.isShown() || !pane.isWide(pane.getWidth())
                || pane.rightPane.getVisibility() != View.VISIBLE) return false;
        Rect visible = new Rect();
        if (!pane.getLocalVisibleRect(visible) || visible.width() != pane.getWidth()) return false;
        try {
            return pane.openDetail(owner, destination, arguments, request, flags);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not open the detail pane", failure);
            return false;
        }
    }

    public static class Pane extends ViewGroup {
        private final android.graphics.drawable.GradientDrawable columnShadow = createColumnShadow();

        private boolean drawsOwnColumnShadow = true;

        public void setDrawsOwnColumnShadow(boolean enabled) {
            drawsOwnColumnShadow = enabled;
            invalidate();
        }

        public static int columnShadowWidth(View view, int leftWidth) {
            float density = view.getResources().getDisplayMetrics().density;
            return Math.round((5f + 13f * collapseProgress(view, leftWidth)) * density);
        }

        protected final void drawColumnShadow(android.graphics.Canvas canvas, int edge) {
            // [Antigravity 2026-12-06] Column blur/gradient divider shadow removed per user request
        }

        @Override protected void dispatchDraw(android.graphics.Canvas canvas) {
            super.dispatchDraw(canvas);
            drawCompactPreview(canvas);
            if (getClass() == Pane.class && getChildAt(1).getVisibility() == VISIBLE) {
                drawColumnShadow(canvas, getChildAt(2).getLeft());
            }
        }
        private static final int COLLAPSE_START_DP = 179;
        private static final int COLLAPSE_RANGE_DP = COLLAPSE_START_DP - COMPACT_COLUMN_DP;
        private Bitmap collapsePreview;
        private final android.graphics.RectF collapsePreviewBounds = new android.graphics.RectF();
        private int collapsePreviewWidth;
        private int collapsePreviewHeight;
        private boolean collapseLatched;
        private boolean compactNavigation;
        private android.animation.ValueAnimator compactSettle;

        public static float collapseProgress(View view, int width) {
            float density = view.getResources().getDisplayMetrics().density;
            return Math.max(0f, Math.min(1f,
                (COLLAPSE_START_DP - width / density) / COLLAPSE_RANGE_DP));
        }

        private boolean isMessagesList() {
            return this instanceof ChatPane pane && pane.messages && !pane.personal.isShown() && !pane.isGlobalSearchOpen();
        }

        private void captureMessagesPreview() {
            var activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(getContext());
            if (activity == null) return;
            for (WeakReference<ChatPane> reference : panes.values()) {
                ChatPane pane = reference.get();
                if (pane == null || !pane.messages || pane.list.getWidth() <= 0 || pane.list.getHeight() <= 0
                        || app.template.extension.zalo.shared.ZaloEnv.activityOf(pane.getContext()) != activity) continue;
                float scale = Math.min(1f, 720f / Math.max(pane.list.getWidth(), pane.list.getHeight()));
                Bitmap bitmap = Bitmap.createBitmap(Math.max(1, Math.round(pane.list.getWidth() * scale)),
                    Math.max(1, Math.round(pane.list.getHeight() * scale)), Bitmap.Config.ARGB_8888);
                var canvas = new android.graphics.Canvas(bitmap);
                canvas.scale(scale, scale);
                try {
                    pane.list.draw(canvas);
                    collapsePreview = bitmap;
                    collapsePreviewWidth = pane.list.getWidth();
                    collapsePreviewHeight = pane.list.getHeight();
                } catch (RuntimeException unavailable) {
                    bitmap.recycle();
                }
                return;
            }
        }

        @Override protected boolean drawChild(android.graphics.Canvas canvas, View child, long drawingTime) {
            if (collapsePreview == null || !collapseLatched || !(this instanceof ChatPane pane)
                    || child != pane.personal) return super.drawChild(canvas, child, drawingTime);
            float progress = collapseProgress(this, child.getWidth());
            int layer = canvas.saveLayerAlpha(0, child.getTop(), child.getRight(), child.getBottom(),
                Math.round(255 * (1f - progress)));
            canvas.translate(-child.getWidth() * progress, 0f);
            boolean drawn = super.drawChild(canvas, child, drawingTime);
            canvas.restoreToCount(layer);
            return drawn;
        }

        private void drawCompactPreview(android.graphics.Canvas canvas) {
            if (collapsePreview == null || !collapseLatched || getChildCount() < 2) return;
            int edge = getChildAt(0).getRight();
            View column = getChildAt(0);
            float progress = collapseProgress(this, edge);
            float slide = (1f - progress) * edge;
            int save = canvas.save();
            canvas.clipRect(0, column.getTop(), edge - slide, column.getBottom());
            canvas.drawColor(ZaloUi.surface(getContext(), ZaloUi.isDarkMode(getContext())));
            collapsePreviewBounds.set(-slide, column.getTop(),
                collapsePreviewWidth - slide, column.getTop() + collapsePreviewHeight);
            canvas.drawBitmap(collapsePreview, null, collapsePreviewBounds, null);
            canvas.restoreToCount(save);
        }

        protected float dragColumnRatio = Float.NaN;
        protected View createGrip() {
            return new View(getContext()) {
                private final android.graphics.Paint grip = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                private float startX;
                private float startRatio;
                private float expansion;
                private android.animation.ValueAnimator gripMotion;

                private final Runnable preparePreview = () -> {
                    if (compactNavigation && collapsePreview == null && !collapseLatched) captureMessagesPreview();
                };

                {
                    setFocusable(true);
                    setOnClickListener(view -> {
                        if (compactSettle != null || !isAttachedToWindow()) return;
                        if (isCompactColumn(Pane.this)) {
                            settleExpanded();
                        } else {
                            int width = Math.max(1, Pane.this.getWidth());
                            dragColumnRatio = (Pane.this.getChildAt(0).getWidth() + 1f) / width;
                            compactNavigation = !isMessagesList();
                            collapseLatched = true;
                            if (compactNavigation && collapsePreview == null) captureMessagesPreview();
                            settleCompact();
                        }
                    });
                }

                @Override protected void onDraw(android.graphics.Canvas canvas) {
                    float density = getResources().getDisplayMetrics().density;
                    float x = getWidth() / 2f, y = getHeight() / 2f;
                    float radius = 3.3f * (1f + 1.20f * expansion) * density;
                    float halfHeight = 25.35f * (1f + .60f * expansion) * density;
                    grip.setColor(ZaloUi.isDarkMode(getContext()) ? 0x80B6C1CF : 0x80FFFFFF);
                    canvas.drawRoundRect(x - radius, y - halfHeight, x + radius, y + halfHeight, radius, radius, grip);
                }

                @Override public boolean onTouchEvent(MotionEvent event) {
                    if (compactSettle != null) return false;
                    float density = getResources().getDisplayMetrics().density;
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            collapseLatched = false;
                            compactNavigation = !isMessagesList();
                            if (compactNavigation) postOnAnimation(preparePreview);
                            animateGrip(true);
                            startX = event.getRawX();
                            startRatio = (getChildAt(0).getWidth() + 1f) / Math.max(1, Pane.this.getWidth());
                            getParent().requestDisallowInterceptTouchEvent(true);
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            if (!Float.isNaN(dragColumnRatio) || Math.abs(event.getRawX() - startX)
                                    > android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop()) {
                                updateRatio(event.getRawX());
                            }
                            return true;
                        case MotionEvent.ACTION_UP:
                            removeCallbacks(preparePreview);
                            if (!Float.isNaN(dragColumnRatio)) updateRatio(event.getRawX());
                            else {
                                performClick();
                                animateGrip(false);
                                getParent().requestDisallowInterceptTouchEvent(false);
                                return true;
                            }
                            if (collapseLatched) {
                                settleCompact();
                            } else {
                                if (!Float.isNaN(dragColumnRatio)) ZenPrefs.of(getContext()).edit()
                                    .putFloat(ZenPrefs.FOLD_COLUMN_RATIO, leftWidth(Pane.this.getWidth(), dragColumnRatio) <= Math.round(
                                        COMPACT_COLUMN_DP * density)
                                        ? 0f : dragColumnRatio).apply();
                                resetCompactDrag();
                            }
                            animateGrip(false);
                            getParent().requestDisallowInterceptTouchEvent(false);
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                            removeCallbacks(preparePreview);
                            resetCompactDrag();
                            animateGrip(false);
                            getParent().requestDisallowInterceptTouchEvent(false);
                            return true;
                        default:
                            return true;
                    }
                }

                private void animateGrip(boolean pressed) {
                    if (gripMotion != null) gripMotion.cancel();
                    if (!android.animation.ValueAnimator.areAnimatorsEnabled()) {
                        expansion = pressed ? 1f : 0f;
                        invalidate();
                        return;
                    }
                    gripMotion = pressed
                        ? android.animation.ValueAnimator.ofFloat(expansion, -.25f, 1f)
                        : android.animation.ValueAnimator.ofFloat(expansion, 0f);
                    gripMotion.setDuration(pressed ? 180 : 145);
                    gripMotion.setInterpolator(new DecelerateInterpolator());
                    gripMotion.addUpdateListener(frame -> {
                        expansion = (Float) frame.getAnimatedValue();
                        invalidate();
                    });
                    gripMotion.start();
                }

                @Override protected void onDetachedFromWindow() {
                    removeCallbacks(preparePreview);
                    if (gripMotion != null) gripMotion.cancel();
                    expansion = 0f;
                    super.onDetachedFromWindow();
                }

                private void updateRatio(float x) {
                    int width = Math.max(1, Pane.this.getWidth());
                    float ratio = Math.min(.50f, startRatio + (x - startX) / width);
                    float density = getResources().getDisplayMetrics().density;
                    float minimum = COMPACT_COLUMN_DP * density / width;
                    float threshold = COLLAPSE_START_DP * density / width;
                    if (!collapseLatched && ratio < startRatio && ratio <= threshold) {
                        collapseLatched = true;
                        if (compactNavigation && collapsePreview == null) captureMessagesPreview();
                    }
                    if (collapseLatched) ratio = Math.min(threshold, ratio);
                    ratio = Math.max(minimum, ratio);
                    if (ratio == dragColumnRatio) return;
                    dragColumnRatio = ratio;
                    Pane.this.requestLayout();
                }
            };
        }
        private void resetCompactDrag() {
            collapseLatched = false;
            collapsePreview = null;
            dragColumnRatio = Float.NaN;
            if (getChildCount() >= 3) {
                View right = getChildAt(2);
                right.setAlpha(1f);
                right.setTranslationY(0f);
                right.setScaleX(1f);
                right.setScaleY(1f);
            }
            requestLayout();
        }

        private void settleCompact() {
            int width = Math.max(1, getWidth());
            float compactPx = Math.round(COMPACT_COLUMN_DP * getResources().getDisplayMetrics().density);
            // [Antigravity 2026-12-06] Exact target ratio matching listColumnWidth(0f) to eliminate 1px end twitch
            float minimum = compactPx / width;
            View right = getChildCount() >= 3 ? getChildAt(2) : null;
            float shiftY = 28f * getResources().getDisplayMetrics().density;
            compactSettle = android.animation.ValueAnimator.ofFloat(dragColumnRatio, minimum);
            compactSettle.setDuration(260);
            compactSettle.setInterpolator(new DecelerateInterpolator(1.6f));
            compactSettle.addUpdateListener(frame -> {
                dragColumnRatio = (Float) frame.getAnimatedValue();
                if (compactNavigation && right != null) {
                    float t = frame.getAnimatedFraction();
                    right.setAlpha(1f - t);
                    right.setTranslationY(shiftY * t);
                    float scale = 1f - 0.05f * t;
                    right.setScaleX(scale);
                    right.setScaleY(scale);
                }
                requestLayout();
            });
            compactSettle.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator animation) {
                    compactSettle = null;
                    boolean revealed = collapsePreview != null;
                    if (!isAttachedToWindow()) {
                        resetCompactDrag();
                        return;
                    }
                    // Commit pref without triggering a duplicate layout twitch
                    dragColumnRatio = 0f;
                    ZenPrefs.of(getContext()).edit().putFloat(ZenPrefs.FOLD_COLUMN_RATIO, 0f).apply();
                    if (compactNavigation) returnToMessagesWhenCompact(revealed);
                    resetCompactDrag();
                }
            });
            compactSettle.start();
        }

        // [Antigravity 2026-12-06] Smoothly slide left column back out to 2-column split on tap
        private void settleExpanded() {
            int width = Math.max(1, getWidth());
            float compactPx = Math.round(COMPACT_COLUMN_DP * getResources().getDisplayMetrics().density);
            float start = compactPx / width;
            float target = (listColumnWidth(this, width, Float.NaN) + 1f) / width;
            dragColumnRatio = start;
            compactSettle = android.animation.ValueAnimator.ofFloat(start, target);
            compactSettle.setDuration(260);
            compactSettle.setInterpolator(new DecelerateInterpolator(1.6f));
            compactSettle.addUpdateListener(frame -> {
                dragColumnRatio = (Float) frame.getAnimatedValue();
                requestLayout();
            });
            compactSettle.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator animation) {
                    compactSettle = null;
                    if (isAttachedToWindow()) {
                        ZenPrefs.of(getContext()).edit().remove(ZenPrefs.FOLD_COLUMN_RATIO).apply();
                    }
                    resetCompactDrag();
                }
            });
            compactSettle.start();
        }

        private void returnToMessagesWhenCompact(boolean revealed) {
            if (!isCompactColumn(this)) return;
            int id = getResources().getIdentifier("sliding_tabs", "id", getContext().getPackageName());
            View dock = id == 0 ? null : getRootView().findViewById(id);
            var dialogDock = dock == null ? null : app.template.extension.zalo.navigation.DialogDock.hostOf(dock);
            if (dialogDock != null) {
                dialogDock.swipeToMessages(revealed);
                return;
            }
            showMessagesHome(getContext(), dock);
            var activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(getContext());
            int pagerId = getResources().getIdentifier("pager", "id", getContext().getPackageName());
            View pager = activity == null || pagerId == 0 ? null : activity.findViewById(pagerId);
            if (!revealed && pager != null) pager.post(() -> animateMessagesColumn(pager));
        }
        private final android.content.SharedPreferences.OnSharedPreferenceChangeListener columnChange =
            (prefs, key) -> {
                if (ZenPrefs.FOLD_COLUMN_RATIO.equals(key)) requestLayout();
            };

        public Pane(android.content.Context context) { super(context); }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ZenPrefs.of(getContext()).registerOnSharedPreferenceChangeListener(columnChange);
            requestLayout();
        }

        @Override protected void onDetachedFromWindow() {
            ZenPrefs.of(getContext()).unregisterOnSharedPreferenceChangeListener(columnChange);
            super.onDetachedFromWindow();
        }

        @Override public void onViewAdded(View child) {
            super.onViewAdded(child);
            if (getClass() == Pane.class && getChildCount() == 3) {
                View grip = createGrip();
                grip.setContentDescription("Đổi độ rộng hai cột. Chạm để thu gọn hoặc mở rộng");
                addView(grip);
            }
        }

        protected final int leftWidth(int width, float ratio) {
            return Float.isNaN(ratio) ? listColumnWidth(this, width) : listColumnWidth(this, width, ratio);
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            int height = MeasureSpec.getSize(heightSpec);
            View left = getChildAt(0);
            View divider = getChildAt(1);
            int leftSize = left.getVisibility() == GONE ? 0 : getChildAt(2).getVisibility() == GONE ? width : leftWidth(width, dragColumnRatio);
            View grip = getChildAt(3);
            grip.setVisibility(divider.getVisibility());
            float density = getResources().getDisplayMetrics().density;
            grip.measure(MeasureSpec.makeMeasureSpec(Math.round(48 * density), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.round(88 * density), MeasureSpec.EXACTLY));
            int rule = divider.getVisibility() == GONE ? 0 : divider.getLayoutParams().width;
            int exactHeight = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY);
            left.measure(MeasureSpec.makeMeasureSpec(leftSize, MeasureSpec.EXACTLY), exactHeight);
            divider.measure(MeasureSpec.makeMeasureSpec(rule, MeasureSpec.EXACTLY), exactHeight);
            getChildAt(2).measure(MeasureSpec.makeMeasureSpec(Math.max(0, width - leftSize - rule),
                MeasureSpec.EXACTLY), exactHeight);
            setMeasuredDimension(width, height);
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int x = 0;
            for (int i = 0; i < 3; i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                child.layout(x, 0, x + child.getMeasuredWidth(), b - t);
                x += child.getMeasuredWidth();
            }
            View grip = getChildAt(3);
            int gx = getChildAt(0).getMeasuredWidth() - grip.getMeasuredWidth() / 2;
            int gripHeight = grip.getMeasuredHeight();
            int gy = (b - t - gripHeight) / 2;
            if (!(this instanceof ChatPane) && grip.getVisibility() == VISIBLE && gripHeight > 0) {
                if (sharedSplitGripCenterScreenY > 0) {
                    int[] loc = new int[2];
                    getLocationOnScreen(loc);
                    int aligned = sharedSplitGripCenterScreenY - loc[1] - gripHeight / 2;
                    gy = Math.max(0, Math.min(b - t - gripHeight, aligned));
                } else {
                    int dockOffset = Math.round(52 * getResources().getDisplayMetrics().density);
                    if (b - t > dockOffset + gripHeight) gy = Math.max(0, (b - t - dockOffset - gripHeight) / 2);
                }
            }
            grip.layout(gx, gy, gx + grip.getMeasuredWidth(), gy + gripHeight);
        }
    }

    private static int sharedSplitGripCenterScreenY = -1;

    private static final class ChatPane extends Pane {
        private final View list;
        private final boolean messages;
        private final boolean contacts;
        private final FrameLayout rightPane;
        private final FrameLayout chat;
        private final FrameLayout personal;
        private Object personalDetail;
        private android.view.ViewTreeObserver.OnPreDrawListener leftEntrance;
        private Object leftSettings;
        private boolean settingsOpenedFromZen;
        private java.util.function.Consumer<Bitmap> settingsReturnToZen;
        private boolean switchingDetail;
        private android.view.ViewTreeObserver.OnPreDrawListener chatEntrance;
        private Runnable chatEntranceTimeout;
        private WeakReference<View> chatEntranceChild;
        private final int[] avatarAnchorLocation = new int[2];
        private int avatarAnchorCenter = -1;
        private int headerNameAnchorLeft = -1;
        private Object rightDetail;
        private FrameLayout notificationHost;
        private FoldReturnSwipe chatChildSwipe;
        private Object notificationDetail;
        private final java.util.ArrayDeque<Object> notificationStack = new java.util.ArrayDeque<>();
        private final FrameLayout empty;
        private TextView emptyPrompt;
        private boolean dark;
        private final View divider;
        private final View dividerHandle;

        private final SharedPreferences preferences;
        private final SharedPreferences.OnSharedPreferenceChangeListener foldPreferenceChanged =
            (preferences, key) -> {
                if (ZenPrefs.FOLD_MESSAGES.equals(key) || ZenPrefs.STOCK_APPEARANCE.equals(key)
                        || ZenPrefs.FOLD_COLUMN_RATIO.equals(key)
                        || ZenPrefs.FOLD_LANDSCAPE_PHONE.equals(key)) {
                    syncPhoneLandscapeOrientation(getContext());
                    post(this::requestLayout);
                    if (this.emptyAmbient != null) this.emptyAmbient.postInvalidate();
                }
                if (FoldArtworkPicker.IMAGE.equals(key)) post(this::refreshEmptyArtwork);
                if (ZenPrefs.FOLD_COLUMN_SHADOW.equals(key)) postInvalidateOnAnimation();
            };
        private Object navigation;
        private Method show;
        private Method remove;
        private Class<?> chatClass;
        private String lastLayoutStatus;
        private int listHeaderHeight;
        private View photoEditor;
        private final FrameLayout photoOverlay;
        private WeakReference<Object> overlayEditorController;
        private WeakReference<Object> overlayQuickPicker;
        private long editorOpeningUntil;
        private int photoSafeBottom;
        private long pickerDownTime = -1L;
        private float pickerDownX, pickerDownY;
        private final int[] editorPosition = new int[2];

        private boolean photoEditorVisible() {
            return photoEditor != null && photoEditor.isAttachedToWindow() && isWide(getWidth());
        }

        private boolean photoEditorInOverlay() {
            if (photoEditor == null) return false;
            for (android.view.ViewParent parent = photoEditor.getParent(); parent instanceof View;
                    parent = parent.getParent()) {
                if (parent == photoOverlay) return true;
                if (parent == this) return false;
            }
            return false;
        }

        private boolean photoOpening() {
            return android.os.SystemClock.uptimeMillis() < editorOpeningUntil;
        }

        private void requestPhotoLayout() {
            photoOverlay.setVisibility((photoEditorVisible() && photoEditorInOverlay()) || photoOpening()
                ? VISIBLE : GONE);
            requestLayout();
            for (android.view.ViewParent p = getParent(); p instanceof View; p = p.getParent()) {
                if (p.getClass().getName().endsWith(".MainTabFrameLayout")) {
                    ((View) p).requestLayout();
                    break;
                }
            }
        }
        private ComposerBack composerBack;

        ChatPane(View list, String screenClass) {
            super(list.getContext());
            preferences = ZenPrefs.of(getContext());
            this.list = list;
            messages = screenClass.endsWith(".MessagesView");
            contacts = screenClass.endsWith(".ContactTabZaloView");
            if (messages) ChatWallpaper.bindConversationList(list);
            addView(list, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            personal = new FrameLayout(getContext()) {
                private float downX, downY;
                private boolean candidate, dragging;

                @Override public boolean dispatchTouchEvent(MotionEvent event) {
                    boolean canReturn = leftSettings != null && settingsOpenedFromZen
                        && settingsReturnToZen != null && isVisibleSplit();
                    if (!canReturn) {
                        dragging = false;
                        candidate = false;
                        return super.dispatchTouchEvent(event);
                    }
                    int action = event.getActionMasked();
                    float distance = downX - event.getRawX();
                    if (action == MotionEvent.ACTION_DOWN) {
                        downX = event.getRawX();
                        downY = event.getRawY();
                        dragging = false;
                        candidate = getWidth() > 0 && !app.template.extension.zalo.ui.ZenGesture
                            .blocksHorizontalSwipe(this, (int) downX, (int) downY);
                        if (candidate && getParent() != null) {
                            getParent().requestDisallowInterceptTouchEvent(true);
                        }
                    } else if (action == MotionEvent.ACTION_MOVE && candidate) {
                        int slop = android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop();
                        float dy = Math.abs(event.getRawY() - downY);
                        if (!dragging && app.template.extension.zalo.ui.ZenGesture.locksHorizontal(distance, dy, slop)) {
                            MotionEvent cancel = MotionEvent.obtain(event);
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            super.dispatchTouchEvent(cancel);
                            cancel.recycle();
                            dragging = true;
                            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                            personal.animate().cancel();
                            return true;
                        } else if (!dragging && (dy > slop || distance < -slop)) {
                            candidate = false;
                        }
                        if (dragging) {
                            float width = Math.max(1f, getWidth());
                            float clamped = Math.max(0f, Math.min(width, distance));
                            setTranslationX(-clamped);
                            setAlpha(1f - 0.35f * (clamped / width));
                            return true;
                        }
                    } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                            || action == MotionEvent.ACTION_POINTER_DOWN) {
                        candidate = false;
                        if (dragging) {
                            dragging = false;
                            int slop = android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop();
                            boolean commit = action == MotionEvent.ACTION_UP
                                && distance >= Math.max(4f * slop, getWidth() * app.template.extension.zalo.ui.ZenGesture.COMMIT_WIDTH_FRACTION);
                            if (commit) {
                                app.template.extension.zalo.ui.ZenGesture.hapticTick(this);
                                animateReturnFromZaloSettingsToZen();
                            } else {
                                animate().translationX(0f).alpha(1f).setDuration(FoldReturnSwipe.RETURN_MS)
                                    .setInterpolator(new DecelerateInterpolator()).start();
                            }
                            return true;
                        }
                    }
                    return super.dispatchTouchEvent(event);
                }
            };
            personal.setId(View.generateViewId());
            personal.setVisibility(GONE);
            addView(personal, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            personal.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override public void onChildViewAdded(View parent, View child) { }
                @Override public void onChildViewRemoved(View parent, View child) {
                    if (personal.getChildCount() == 0 && isGlobalSearchOpen()) {
                        personalDetail = null;
                        cancelLeftEntrance();
                        personal.setVisibility(GONE);
                    }
                }
            });
            dark = ZaloUi.isDarkMode(getContext(), list);
            divider = new View(getContext());
            divider.setBackgroundColor(ZaloUi.divider(getContext(), dark));
            divider.setVisibility(GONE);
            addView(divider, new LayoutParams(1, LayoutParams.MATCH_PARENT));

            rightPane = new FrameLayout(getContext());
            rightPane.setBackgroundColor(ZaloUi.section(getContext(), dark));
            rightPane.setVisibility(GONE);
            addView(rightPane, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            empty = new FrameLayout(getContext());
            emptyPrompt = new TextView(getContext());
            emptyPrompt.setText(contacts ? "Chọn một liên hệ" : screenClass.endsWith(".SettingV2View")
                ? "Chọn một mục cài đặt" : "");
            emptyPrompt.setTextSize(17);
            emptyPrompt.setTextColor(ZaloUi.primaryText(getContext(), dark));
            emptyPrompt.setGravity(Gravity.CENTER);
            empty.addView(emptyPrompt, new FrameLayout.LayoutParams(-1, -1));
            if (messages) refreshEmptyArtwork();
            rightPane.addView(empty, new FrameLayout.LayoutParams(-1, -1));
            chat = new FrameLayout(getContext()) {
                private float downX, downY;
                private float dragStartX, pendingTranslation, direction;
                private boolean canDrag, canSwipeLeft, dragging;
                private boolean dragFramePending;
                private final Runnable drawDragFrame = () -> {
                    dragFramePending = false;
                    if (dragging) drawChatSwipe(pendingTranslation);
                };

                @Override public boolean dispatchTouchEvent(MotionEvent event) {
                    int action = event.getActionMasked();
                    if (action == MotionEvent.ACTION_DOWN) {
                        getParent().requestDisallowInterceptTouchEvent(true);
                        if (isVisibleSplit()) {
                            for (String name : new String[] {"emoticon_selector_grid", "emoji_list", "sticker_list", "sticker_panel_pager"}) {
                                View grid = chatView(name);
                                if (containsPoint(grid, event.getRawX(), event.getRawY()) && grid.getParent() != null) {
                                    grid.post(() -> {
                                        if (grid.isShown() && grid.getParent() != null)
                                            grid.getParent().requestDisallowInterceptTouchEvent(true);
                                    });
                                    break;
                                }
                            }
                        }
                        downX = event.getRawX();
                        downY = event.getRawY();
                        View list = chatView("chatlinelist");
                        boolean chatSwipe = canDismissChatBySwipe();
                        boolean settingsSwipe = (rightDetail != null && (chatClass == null || !chatClass.isInstance(rightDetail)))
                            && canHandlePaneBack() && !chatClosing && notificationDetail == null;
                        canDrag = (chatSwipe && containsPoint(list, downX, downY))
                            || (settingsSwipe && containsPoint(rightPane, downX, downY));
                        canSwipeLeft = chatSwipe && canDrag && list instanceof ViewGroup
                            && isBlankChatPoint((ViewGroup) list, downX, downY);
                        dragging = false;
                    } else if (action == MotionEvent.ACTION_MOVE && canDrag) {
                        float dx = event.getRawX() - downX;
                        float dy = Math.abs(event.getRawY() - downY);
                        int slop = android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop();
                        if (!dragging && (dy > slop && dy >= Math.abs(dx) || dx < -slop && !canSwipeLeft)) canDrag = false;
                        if (!dragging && canDrag && Math.abs(dx) > slop && Math.abs(dx) > dy) {
                            MotionEvent cancel = MotionEvent.obtain(event);
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            super.dispatchTouchEvent(cancel);
                            cancel.recycle();
                            dragging = true;
                            direction = dx < 0 ? -1f : 1f;
                            animate().cancel();
                            dragStartX = event.getRawX() - getTranslationX();
                            clearAnimation();
                            empty.setVisibility(VISIBLE);
                        }
                        if (dragging) {
                            pendingTranslation = dragTranslation(event);
                            if (!dragFramePending) {
                                dragFramePending = true;
                                postOnAnimation(drawDragFrame);
                            }
                            return true;
                        }
                    } else if (dragging && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)) {
                        removeCallbacks(drawDragFrame);
                        dragFramePending = false;
                        if (action == MotionEvent.ACTION_UP) drawChatSwipe(dragTranslation(event));
                        dragging = false;
                        canDrag = false;
                        float closeDistance = direction > 0f ? getWidth() * .18f : getWidth() / 3f;
                        if (action == MotionEvent.ACTION_UP && Math.abs(getTranslationX()) >= closeDistance) {
                            animateChatClosed(rightDetail, true);
                        } else {
                            animateChatSwipe(0f, FoldReturnSwipe.RETURN_MS, () -> {
                                if (getChildCount() > 0) empty.setVisibility(INVISIBLE);
                            });
                        }
                        return true;
                    }
                    return super.dispatchTouchEvent(event);
                }

                private float dragTranslation(MotionEvent event) {
                    return direction * Math.min(getWidth(), Math.max(0f, direction * (event.getRawX() - dragStartX)));
                }
            };
            chat.setId(View.generateViewId());
            rightPane.addView(chat, new FrameLayout.LayoutParams(-1, -1));
            photoOverlay = new FrameLayout(getContext());
            photoOverlay.setId(View.generateViewId());
            photoOverlay.setVisibility(GONE);
            addView(photoOverlay, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            dividerHandle = createGrip();
            dividerHandle.setContentDescription("Đổi độ rộng hai cột. Chạm để thu gọn hoặc mở rộng");
            dividerHandle.setVisibility(GONE);
            addView(dividerHandle, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            if (messages) rightPane.setOnTouchListener((view, event) -> chat.getChildCount() == 0);
            chat.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override public void onChildViewAdded(View parent, View child) {
                    chat.animate().cancel();
                    chat.animate().setUpdateListener(null);
                    cancelChatEntrance();
                    clearChatDissolve();
                    chatClosing = false;
                    boolean animate = photoEditor == null && !Boolean.TRUE.equals(child.getTag(FULL_SCREEN_PHOTO_TAG))
                        && rightPane.getVisibility() == VISIBLE;
                    if (switchingDetail && animate && !openingDockDetail
                            && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                        empty.setVisibility(INVISIBLE);
                        chat.setTranslationX(0f);
                        chat.setAlpha(1f);
                        chat.setVisibility(VISIBLE);
                        float slidePx = Math.round(24 * getResources().getDisplayMetrics().density);
                        child.animate().cancel();
                        child.setAlpha(0f);
                        child.setTranslationX(slidePx);
                        startChatEntrance(child, true);
                    } else if (animate && !openingDockDetail && chat.getWidth() > 0
                            && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                        empty.setVisibility(VISIBLE);
                        chat.setAlpha(0f);
                        drawChatSwipe(chat.getWidth());
                        chat.setVisibility(VISIBLE);
                        startChatEntrance(child, false);
                    } else {
                        chat.setTranslationX(0f);
                        chat.setAlpha(1f);
                        chat.setVisibility(VISIBLE);
                        empty.setVisibility(INVISIBLE);
                        invalidateStatusArtwork();
                        if (animate && openingDockDetail) slideDockPage(chat);
                    }
                }
                @Override public void onChildViewRemoved(View parent, View child) {
                    if (chat.getChildCount() == 0) {
                        if (rightPersonalTool && !chatClosing) {
                            rightPersonalTool = false;
                            rightDetail = null;
                        }
                        empty.setVisibility(VISIBLE);
                        invalidateStatusArtwork();
                        setSelectedConversation(null);
                    }
                }
            });
        }

        private EmptyArtwork emptyArtwork;
        private FoldAmbientWhisperView emptyAmbient;

        private void refreshEmptyArtwork() {
            if (!messages) return;
            int topExtension = 0;
            if (emptyArtwork != null) {
                topExtension = emptyArtwork.topExtension;
                empty.removeView(emptyArtwork);
                emptyArtwork = null;
            }
            emptyArtwork = createEmptyArtwork(list);
            if (emptyArtwork == null) return;
            emptyArtwork.setTopExtension(topExtension);
            empty.addView(emptyArtwork, 0, new FrameLayout.LayoutParams(-1, -1));
            if (emptyAmbient == null) {
                emptyAmbient = new FoldAmbientWhisperView(getContext(), dark);
                empty.addView(emptyAmbient, new FrameLayout.LayoutParams(-1, -1));
            } else {
                emptyAmbient.bringToFront();
                emptyAmbient.invalidate();
            }
            requestLayout();
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            preferences.registerOnSharedPreferenceChangeListener(foldPreferenceChanged);
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                composerBack = new ComposerBack(this);
                getViewTreeObserver().addOnGlobalLayoutListener(composerBack);
            }
            requestLayout();
        }

        private int leftPaneHeaderHeight;
        private long recentSearchTap = -1L;
        private long recentChatTitleTap = -1L;
        private View pressedConversation;
        private float pressX, pressY;

        @Override public boolean dispatchTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                pickerDownTime = event.getDownTime();
                pickerDownX = event.getRawX();
                pickerDownY = event.getRawY();
            } else if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN) {
                pickerDownTime = -1L;
            }
            if (action == MotionEvent.ACTION_DOWN) recentChatTitleTap = -1L;
            if (action == MotionEvent.ACTION_UP && isVisibleSplit() && chatClass != null
                    && chatClass.isInstance(rightDetail)
                    && containsPoint(chatView("title_container"), event.getRawX(), event.getRawY())) {
                recentChatTitleTap = android.os.SystemClock.uptimeMillis();
            }
            if (action == MotionEvent.ACTION_DOWN && dividerHandle.isShown()
                    && containsPoint(dividerHandle, event.getRawX(), event.getRawY())) {
                releaseConversationPress();
                return super.dispatchTouchEvent(event);
            }
            if (action == MotionEvent.ACTION_UP && isGlobalSearchOpen()
                    && containsPoint(personal, event.getRawX(), event.getRawY())) {
                recentSearchTap = android.os.SystemClock.uptimeMillis();
            }
            if (action == MotionEvent.ACTION_DOWN && messages && isVisibleSplit()
                    && personal.getVisibility() != VISIBLE && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                releaseConversationPress();
                pressX = event.getRawX();
                pressY = event.getRawY();
                if (containsPoint(list, pressX, pressY)) {
                    for (View row : selectionRows.keySet()) {
                        if (!containsPoint(row, pressX, pressY)) continue;
                        android.view.ViewParent parent = row.getParent();
                        while (parent instanceof View && parent != list && parent != this) parent = parent.getParent();
                        if (parent != list) continue;
                        pressedConversation = row;
                        row.animate().scaleX(.98f).scaleY(.98f).setDuration(75).start();
                        break;
                    }
                }
            } else if (pressedConversation != null) {
                int slop = android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop();
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                        || action == MotionEvent.ACTION_POINTER_DOWN || (action == MotionEvent.ACTION_MOVE
                        && (Math.abs(event.getRawX() - pressX) > slop || Math.abs(event.getRawY() - pressY) > slop))) {
                    releaseConversationPress();
                }
            }
            if (action == MotionEvent.ACTION_DOWN && messages
                    && chat.getChildCount() == 0
                    && containsPoint(rightPane, event.getRawX(), event.getRawY())) {
                requestDisallowInterceptTouchEvent(true);
            }
            if (messages && isVisibleSplit() && personal.getVisibility() != VISIBLE) {
                int folderSwipe = app.template.extension.zalo.navigation.ConversationFolders
                    .dispatchFoldFolderSwipe(list, event);
                if (folderSwipe == 2) {
                    MotionEvent cancel = MotionEvent.obtain(event);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    super.dispatchTouchEvent(cancel);
                    cancel.recycle();
                }
                if (folderSwipe != 0) return true;
            }
            return super.dispatchTouchEvent(event);
        }

        private void releaseConversationPress() {
            if (pressedConversation == null) return;
            pressedConversation.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
            pressedConversation = null;
        }

        @Override protected void onDetachedFromWindow() {
            cancelLeftEntrance();
            clearInfoDrag();
            releaseConversationPress();
            chat.animate().cancel();
            clearChatDissolve();
            chatClosing = false;
            chat.setTranslationX(0);
            if (chat.getChildCount() > 0) empty.setVisibility(INVISIBLE);
            preferences.unregisterOnSharedPreferenceChangeListener(foldPreferenceChanged);
            if (composerBack != null) {
                getViewTreeObserver().removeOnGlobalLayoutListener(composerBack);
                composerBack.unregister();
                composerBack = null;
            }
            chat.clearAnimation();
            personal.clearAnimation();
            list.clearAnimation();
            super.onDetachedFromWindow();
        }

        private boolean hasVisibleMediaPicker() {
            if (!isVisibleSplit() || rightDetail == null || chatClass == null || !chatClass.isInstance(rightDetail)) {
                return false;
            }
            View root = getRootView();
            int previewId = getResources().getIdentifier("media_view_pager", "id", getContext().getPackageName());
            View preview = previewId == 0 ? null : root.findViewById(previewId);
            if (preview != null && preview.isShown()) return false;
            android.view.WindowInsets insets = getRootWindowInsets();
            if (android.os.Build.VERSION.SDK_INT >= 30 && insets != null
                    && insets.isVisible(android.view.WindowInsets.Type.ime())) return false;
            for (View grid : mediaGrids.keySet()) {
                if (grid == null || !grid.isShown()) continue;
                android.view.ViewParent parent = grid.getParent();
                while (parent instanceof View && parent != chat) parent = parent.getParent();
                if (parent == chat && grid.getLocalVisibleRect(new Rect())) return true;
            }
            return false;
        }

        private boolean closeMediaPicker() {
            if (!hasVisibleMediaPicker()) return false;
            try {
                Object composer;
                try {
                    composer = chatClass.getField("q5").get(rightDetail);
                } catch (NoSuchFieldException fallback) {
                    composer = chatClass.getField("n5").get(rightDetail);
                }
                if (composer == null) return false;
                Object picker = composer.getClass().getMethod("getQuickPickerView").invoke(composer);
                if (picker == null) return false;
                try {
                    picker.getClass().getMethod("p7").invoke(picker);
                } catch (NoSuchMethodException legacyClose) {
                    try {
                        picker.getClass().getMethod("o7").invoke(picker);
                    } catch (NoSuchMethodException fallbackClose) {
                        try {
                            picker.getClass().getMethod("l6", int.class, boolean.class).invoke(picker, 10, true);
                        } catch (NoSuchMethodException unavailable) {
                            picker.getClass().getMethod("k6", int.class, boolean.class).invoke(picker, 10, true);
                        }
                    }
                }
                return true;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not close the photo picker", failure);
                return false;
            }
        }

        private boolean hasVisibleVoiceBoard() {
            if (!isVisibleSplit() || chatClass == null || !chatClass.isInstance(rightDetail)) return false;
            int id = getResources().getIdentifier("chat_push_to_talk_control", "id", getContext().getPackageName());
            View board = id == 0 ? null : chat.findViewById(id);
            return board != null && board.isShown();
        }

        private boolean closeVoiceBoard() {
            if (!hasVisibleVoiceBoard()) return false;
            try {
                try {
                    chatClass.getMethod("Kc", boolean.class).invoke(rightDetail, false);
                } catch (NoSuchMethodException fallback) {
                    chatClass.getMethod("Jc", boolean.class).invoke(rightDetail, false);
                }
                return true;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not close the voice board", failure);
                return false;
            }
        }

        private boolean canHandlePaneBack() {
            if (!isVisibleSplit() || (!messages && rightDetail == null && personalDetail == null)) return false;
            android.view.WindowInsets insets = getRootWindowInsets();
            return android.os.Build.VERSION.SDK_INT < 30 || insets == null
                || !insets.isVisible(android.view.WindowInsets.Type.ime());
        }

        private boolean canDismissChatBySwipe() {
            return messages && canHandlePaneBack() && !chatClosing && !photoEditorVisible()
                && chatClass != null && chatClass.isInstance(rightDetail)
                && !hasVisibleMediaPicker() && !hasVisibleVoiceBoard() && visibleChatInfo() == null
                && multiSelectionCloseButton() == null;
        }

        private View multiSelectionCloseButton() {
            View toolbar = chatView("toolbar_multi_selection");
            if (toolbar == null || !toolbar.isShown()) return null;
            int id = getResources().getIdentifier("btn_back", "id", getContext().getPackageName());
            return id == 0 ? null : toolbar.findViewById(id);
        }

        private View chatView(String name) {
            int id = getResources().getIdentifier(name, "id", getContext().getPackageName());
            return id == 0 ? null : chat.findViewById(id);
        }

        private final Rect touchBounds = new Rect();
        private final int[] touchRootPosition = new int[2];

        private boolean containsPoint(View view, float x, float y) {
            if (view == null || !view.isShown() || !view.getGlobalVisibleRect(touchBounds)) return false;
            view.getRootView().getLocationOnScreen(touchRootPosition);
            return touchBounds.contains((int) x - touchRootPosition[0], (int) y - touchRootPosition[1]);
        }

        private boolean isBlankChatPoint(ViewGroup messageList, float x, float y) {
            for (int i = messageList.getChildCount() - 1; i >= 0; i--) {
                View row = messageList.getChildAt(i);
                if (touchesMessageContent(row, x, y)) return false;
            }
            return true;
        }

        private boolean touchesMessageContent(View view, float x, float y) {
            if (!containsPoint(view, x, y)) return false;
            int id = view.getId();
            if ((id >>> 24) != 0 && id != View.NO_ID) {
                String name = getResources().getResourceEntryName(id);
                if (name.equals("message_container") || name.equals("chat_attachment_photo")
                        || name.equals("message_item_scale") || name.equals("chatline_left_message")
                        || name.equals("chatline_right_message") || name.equals("chatline_offline_message")
                        || name.equals("chatline_sharephoto_message_left_row")
                        || name.equals("chatline_sharephoto_message_right_row")) return true;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    if (touchesMessageContent(group.getChildAt(i), x, y)) return true;
                }
            }
            // Some message modules draw the bubble or photo directly on the canvas.
            return !view.willNotDraw() && !view.getClass().getName().startsWith("android.widget.")
                || view instanceof TextView || view instanceof ImageView;
        }

        private float infoReveal;
        private View draggedInfo;
        private float originalInfoTranslation;
        private android.view.ViewTreeObserver.OnPreDrawListener infoDragFrame;
        private android.animation.ValueAnimator infoSettle;

        private void beginInfoDrag() {
            clearInfoDrag();
            infoReveal = 0f;
            infoDragFrame = () -> {
                if (draggedInfo == null) {
                    draggedInfo = chatView("chat_right_drawer_layout");
                    if (draggedInfo != null) originalInfoTranslation = draggedInfo.getTranslationX();
                }
                if (draggedInfo != null && draggedInfo.getWidth() > 0) {
                    rightPane.getLocationInWindow(editorPosition);
                    int right = editorPosition[0] + rightPane.getWidth();
                    draggedInfo.getLocationInWindow(editorPosition);
                    float nativeLeft = editorPosition[0] - draggedInfo.getTranslationX();
                    float offset = right - nativeLeft - Math.min(infoReveal, draggedInfo.getWidth());
                    if (Math.abs(offset - draggedInfo.getTranslationX()) >= 1f) draggedInfo.setTranslationX(offset);
                }
                return true;
            };
            getViewTreeObserver().addOnPreDrawListener(infoDragFrame);
            if (!openChatInfo()) clearInfoDrag();
        }

        private void finishInfoDrag(boolean open) {
            if (infoDragFrame == null) return;
            int width = draggedInfo == null || draggedInfo.getWidth() <= 0
                ? rightPane.getWidth() : draggedInfo.getWidth();
            infoSettle = android.animation.ValueAnimator.ofFloat(Math.min(infoReveal, width), open ? width : 0f);
            infoSettle.setDuration(180);
            infoSettle.setInterpolator(new android.view.animation.DecelerateInterpolator());
            infoSettle.addUpdateListener(animation -> {
                infoReveal = (float) animation.getAnimatedValue();
                chat.postInvalidateOnAnimation();
            });
            infoSettle.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator animation) {
                    if (animation != infoSettle) return;
                    infoSettle = null;
                    if (!open) closeChatInfo();
                    clearInfoDrag();
                }
            });
            infoSettle.start();
        }

        private void clearInfoDrag() {
            if (infoSettle != null) {
                android.animation.ValueAnimator animation = infoSettle;
                infoSettle = null;
                animation.cancel();
            }
            if (infoDragFrame != null) {
                if (getViewTreeObserver().isAlive()) getViewTreeObserver().removeOnPreDrawListener(infoDragFrame);
                infoDragFrame = null;
            }
            if (draggedInfo != null) {
                draggedInfo.setTranslationX(originalInfoTranslation);
                draggedInfo = null;
            }
        }

        private boolean openChatInfo() {
            if (!canDismissChatBySwipe()) return false;
            try {
                Object button = null;
                try {
                    java.lang.reflect.Field field = chatClass.getDeclaredField("y4");
                    field.setAccessible(true);
                    button = field.get(rightDetail);
                } catch (NoSuchFieldException ignored) { }
                if (!(button instanceof View)) {
                    java.lang.reflect.Field fallback = chatClass.getDeclaredField("v4");
                    fallback.setAccessible(true);
                    button = fallback.get(rightDetail);
                }
                return button instanceof View && ((View) button).isShown() && ((View) button).performClick();
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not open the chat information pane", failure);
                return false;
            }
        }

        private boolean chatClosing;
        private Runnable statusArtworkInvalidator;
        private android.animation.ValueAnimator dissolveAnimation;
        private ThanosEffect.ChatDissolve dissolve;

        private void drawChatSwipe(float offset) {
            chat.setTranslationX(offset);
            invalidateStatusArtwork();
        }

        private void invalidateStatusArtwork() {
            if (statusArtworkInvalidator != null) statusArtworkInvalidator.run();
        }

        private void animateChatSwipe(float target, long duration, Runnable end) {
            chat.animate().translationX(target).setDuration(duration)
                .setInterpolator(new DecelerateInterpolator())
                .setUpdateListener(frame -> invalidateStatusArtwork())
                .withEndAction(() -> {
                    chat.animate().setUpdateListener(null);
                    end.run();
                    invalidateStatusArtwork();
                }).start();
        }

        private void animateChatClosed(Object detail, boolean slide) {
            if (chatClosing || detail == null) return;
            chatClosing = true;
            chat.clearAnimation();
            empty.setVisibility(VISIBLE);
            Runnable close = () -> closeChatImmediately(detail);
            if (!android.animation.ValueAnimator.areAnimatorsEnabled()) {
                close.run();
            } else if (slide) {
                animateChatSwipe(Math.copySign(chat.getWidth(), chat.getTranslationX()), FoldReturnSwipe.EXIT_MS, close);
            } else {
                animateChatSwipe(chat.getWidth(), FoldReturnSwipe.EXIT_MS, close);
            }
        }

        private void startChatEntrance(View child, boolean childCrossSlide) {
            chatEntranceChild = new WeakReference<>(child);
            android.view.ViewTreeObserver observer = child.getViewTreeObserver();
            Runnable runEntrance = () -> {
                if (child.getParent() != chat) return;
                if (childCrossSlide) {
                    child.animate().alpha(1f).translationX(0f).setDuration(190L)
                        .setInterpolator(FoldReturnSwipe.RIGHT_ENTRANCE).start();
                    invalidateStatusArtwork();
                } else {
                    chat.setAlpha(1f);
                    drawChatSwipe(chat.getWidth());
                    chat.animate().translationX(0f).setDuration(FoldReturnSwipe.RIGHT_ENTRANCE_MS)
                        .setInterpolator(FoldReturnSwipe.RIGHT_ENTRANCE)
                        .setUpdateListener(frame -> invalidateStatusArtwork())
                        .withEndAction(() -> {
                            chat.animate().setUpdateListener(null);
                            empty.setVisibility(INVISIBLE);
                            invalidateStatusArtwork();
                        }).start();
                }
            };
            if (!observer.isAlive()) {
                runEntrance.run();
                return;
            }
            chatEntrance = () -> {
                if (child.getParent() != chat) {
                    cancelChatEntrance();
                    return true;
                }
                if (child.getWidth() <= 0 || child.getHeight() <= 0) return false;
                cancelChatEntrance();
                runEntrance.run();
                return true;
            };
            observer.addOnPreDrawListener(chatEntrance);
            chatEntranceTimeout = () -> {
                if (chatEntrance == null) return;
                cancelChatEntrance();
                runEntrance.run();
            };
            chat.postDelayed(chatEntranceTimeout, 300L);
            child.invalidate();
        }

        private void cancelChatEntrance() {
            if (chatEntranceTimeout != null) {
                chat.removeCallbacks(chatEntranceTimeout);
                chatEntranceTimeout = null;
            }
            if (chatEntrance != null) {
                View target = chatEntranceChild != null ? chatEntranceChild.get() : null;
                if (target != null && target.getViewTreeObserver().isAlive()) {
                    target.getViewTreeObserver().removeOnPreDrawListener(chatEntrance);
                }
                chatEntrance = null;
            }
            chatEntranceChild = null;
        }

        private void closeChatImmediately(Object detail) {
            if (rightDetail != detail) return;
            cancelChatEntrance();
            chat.animate().cancel();
            chat.animate().setUpdateListener(null);
            chat.clearAnimation();
            chat.setAlpha(1f);
            empty.setVisibility(VISIBLE);
            boolean removed = false;
            try {
                if (rightDetail == detail) {
                    chat.setVisibility(INVISIBLE);
                    removed = Boolean.TRUE.equals(remove.invoke(navigation, detail, 0));
                    if (removed) {
                        rightDetail = null;
                        rightPersonalTool = false;
                        setSelectedConversation(null);
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not close the conversation", failure);
            } finally {
                clearChatDissolve();
                chatClosing = false;
                chat.setTranslationX(0);
                if (!removed && chat.getChildCount() > 0) {
                    chat.setVisibility(VISIBLE);
                    empty.setVisibility(INVISIBLE);
                }
                invalidateStatusArtwork();
            }
        }

        private void dissolveChat(Runnable close) {
            chat.animate().cancel();
            chat.setTranslationX(0);
            int width = chat.getWidth(), height = chat.getHeight();
            if (width <= 0 || height <= 0) {
                close.run();
                return;
            }
            float scale = Math.min(1f, 720f / Math.max(width, height));
            Bitmap snapshot = Bitmap.createBitmap(Math.max(1, Math.round(width * scale)),
                Math.max(1, Math.round(height * scale)), Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(snapshot);
            canvas.scale(scale, scale);
            try {
                chat.draw(canvas);
            } catch (RuntimeException failure) {
                chat.animate().alpha(0f).setDuration(180).withEndAction(close).start();
                return;
            }
            dissolve = new ThanosEffect.ChatDissolve(snapshot, getContext());
            dissolve.setBounds(chat.getLeft(), chat.getTop(), chat.getRight(), chat.getBottom());
            rightPane.getOverlay().add(dissolve);
            chat.setAlpha(0f);
            invalidateStatusArtwork();
            // Refresh the status backdrop before the first dissolve frame.
            requestLayout();
            dissolveAnimation = android.animation.ValueAnimator.ofFloat(0f, 1f);
            dissolveAnimation.setDuration(dissolve.durationMs);
            dissolveAnimation.setInterpolator(new android.view.animation.LinearInterpolator());
            dissolveAnimation.addUpdateListener(animation -> {
                dissolve.progress = (float) animation.getAnimatedValue();
                dissolve.invalidateSelf();
            });
            dissolveAnimation.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator animation) {
                    if (dissolveAnimation != animation) return;
                    dissolveAnimation = null;
                    close.run();
                }
            });
            dissolveAnimation.start();
            ThanosEffect.playDissolveHaptic(getContext(), dissolve.durationMs, 1f);
        }

        private void clearChatDissolve() {
            if (dissolveAnimation != null) {
                android.animation.ValueAnimator animation = dissolveAnimation;
                dissolveAnimation = null;
                animation.cancel();
            }
            if (dissolve != null) {
                rightPane.getOverlay().remove(dissolve);
                dissolve = null;
            }
            ThanosEffect.cancelActiveHaptic(getContext());
            chat.setAlpha(1f);
        }

        private boolean handlePaneBack() {
            if (!canHandlePaneBack()) return false;
            if (chatClosing) return true;
            try {
                if (notificationDetail != null && notificationHost != null && notificationHost.getChildCount() > 0) {
                    if (hasSharedMediaDetail() && sharedMediaBackConsumed()) {
                        android.view.KeyEvent back = new android.view.KeyEvent(
                            android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_BACK);
                        if (dispatchDetailBack(notificationDetail, back)) return true;
                    }
                    chatChildSwipe.closeDetail();
                    return true;
                }
                Object detail = rightDetail;
                if (detail == null) {
                    if (personalDetail != null) {
                        if (leftSettings != null && settingsOpenedFromZen && settingsReturnToZen != null) {
                            animateReturnFromZaloSettingsToZen();
                        } else {
                            closePersonal();
                        }
                        return true;
                    }
                    android.app.Activity activity =
                        app.template.extension.zalo.shared.ZaloEnv.activityOf(getContext());
                    return activity != null && activity.moveTaskToBack(true);
                }
                android.view.KeyEvent back = new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP,
                    android.view.KeyEvent.KEYCODE_BACK);
                if (messages && chatClass != null && chatClass.isInstance(detail)) {
                    if (photoEditorVisible()) {
                        Object editor = photoEditorInOverlay() && overlayEditorController != null
                            ? overlayEditorController.get() : null;
                        if (editor == null) {
                            try {
                                java.lang.reflect.Field editorField = chatClass.getDeclaredField("g2");
                                editorField.setAccessible(true);
                                editor = editorField.get(detail);
                            } catch (NoSuchFieldException ignored) { }
                            if (editor == null) {
                                java.lang.reflect.Field editorField = chatClass.getDeclaredField("f2");
                                editorField.setAccessible(true);
                                editor = editorField.get(detail);
                            }
                        }
                        if (editor == null || !dispatchDetailBack(editor, back)) dispatchDetailBack(detail, back);
                        return true;
                    }
                    View closeSelection = multiSelectionCloseButton();
                    if (closeSelection != null && closeSelection.performClick()) return true;
                    if (closeVoiceBoard() || closeMediaPicker() || closeChatInfo()
                            || app.template.extension.zalo.chat.richtext.RichTextToolbar.closeToolbar(chat)) return true;
                    if (!hasNativeChatPanel(detail) || !dispatchDetailBack(detail, back)) {
                        animateChatClosed(detail, false);
                    }
                } else if (leftSettings != null && !chatClosing) {
                    animateChatClosed(detail, false);
                } else if (!dispatchDetailBack(detail, back)) {
                    animateChatClosed(detail, false);
                }
                return true;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not handle Back inside the Fold pane", failure);
                return true;
            }
        }

        private boolean dispatchDetailBack(Object detail, android.view.KeyEvent back)
                throws ReflectiveOperationException {
            return Boolean.TRUE.equals(detail.getClass().getMethod("onKeyUp", int.class, android.view.KeyEvent.class)
                .invoke(detail, back.getKeyCode(), back));
        }

        private boolean hasNativeChatPanel(Object detail) {
            for (String name : new String[] {"recycler_chat_plus_functions", "emoticon_selector_grid", "emoji_list", "sticker_list"}) {
                View panel = chatView(name);
                if (panel != null && panel.isShown() && panel.getGlobalVisibleRect(touchBounds)) return true;
            }
            try {
                try {
                    java.lang.reflect.Field panel = chatClass.getDeclaredField("p4");
                    panel.setAccessible(true);
                    return panel.get(detail) != null;
                } catch (NoSuchFieldException fallback) {
                    java.lang.reflect.Field panel = chatClass.getDeclaredField("q4");
                    panel.setAccessible(true);
                    Object value = panel.get(detail);
                    return value != null && !(value instanceof Number);
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                return false;
            }
        }

        private static final class ComposerBack implements android.view.ViewTreeObserver.OnGlobalLayoutListener,
                android.window.OnBackInvokedCallback {
            private final ChatPane pane;
            private android.window.OnBackInvokedDispatcher dispatcher;

            ComposerBack(ChatPane pane) { this.pane = pane; }

            @Override public void onGlobalLayout() {
                android.window.OnBackInvokedDispatcher next = pane.canHandlePaneBack()
                    ? pane.findOnBackInvokedDispatcher() : null;
                if (dispatcher == next) return;
                unregister();
                if (next != null) {
                    next.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_OVERLAY, this);
                    dispatcher = next;
                }
            }

            @Override public void onBackInvoked() {
                if (!pane.handlePaneBack()) unregister();
            }

            void unregister() {
                if (dispatcher != null) {
                    dispatcher.unregisterOnBackInvokedCallback(this);
                    dispatcher = null;
                }
            }
        }

        void setListHeaderHeight(int height) {
            if (listHeaderHeight == height) return;
            listHeaderHeight = height;
            requestLayout();
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = sizeFor(widthSpec, getSuggestedMinimumWidth());
            int height = sizeFor(heightSpec, getSuggestedMinimumHeight());
            boolean wide = isWide(width);
            boolean editorAttached = wide && photoEditor != null && photoEditor.isAttachedToWindow();
            boolean overlay = editorAttached && photoEditorInOverlay();
            boolean openingEditor = wide && !overlay && photoOpening();
            photoOverlay.setVisibility(overlay || openingEditor ? VISIBLE : GONE);
            photoOverlay.setBackgroundColor(overlay ? android.graphics.Color.BLACK : android.graphics.Color.TRANSPARENT);
            boolean nextDark = ZaloUi.isDarkMode(getContext(), list);
            boolean themeChanged = dark != nextDark;
            if (themeChanged) {
                dark = nextDark;
                FoldReveal.cancelEntrance(list);
                cancelLeftEntrance();
                divider.setBackgroundColor(ZaloUi.divider(getContext(), dark));
                dividerHandle.invalidate();
            }
            if (themeChanged) {
                rightPane.setBackgroundColor(ZaloUi.section(getContext(), dark));
                if (emptyAmbient != null) emptyAmbient.setDarkMode(dark);
            }
            if (!wide && personal.getVisibility() == VISIBLE) personal.setVisibility(GONE);
            int widthDp = Math.round(width / getResources().getDisplayMetrics().density);
            String status = "widthDp=" + widthDp + ", enabled=" +
                preferences.getBoolean(ZenPrefs.FOLD_MESSAGES, false) + ", twoColumns=" + wide;
            if (!status.equals(lastLayoutStatus)) {
                Log.i(TAG, status);
                lastLayoutStatus = status;
            }
            int visibility = wide ? VISIBLE : GONE;
            if (rightPane.getVisibility() != visibility) {
                if (!wide) {
                    chat.clearAnimation();
                    personal.clearAnimation();
                    list.clearAnimation();
                }
                rightPane.setVisibility(visibility);
                divider.setVisibility(visibility);
                selectionRows.forEach((row, state) -> state.update(row));
            }
            // The stock chat drawer requires EXACTLY on both axes, even under an AT_MOST host.
            int dividerWidth = wide ? 1 : 0;
            int listWidth = wide ? leftWidth(width, dragColumnRatio) : width;
            dividerHandle.setVisibility(wide && !editorAttached ? VISIBLE : GONE);
            if (dividerHandle.getVisibility() == VISIBLE) {
                float density = getResources().getDisplayMetrics().density;
                dividerHandle.measure(MeasureSpec.makeMeasureSpec(Math.round(48 * density), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.round(88 * density), MeasureSpec.EXACTLY));
            }
            int heightExact = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY);
            int listTop = wide ? Math.min(listHeaderHeight, height) : 0;
            list.measure(MeasureSpec.makeMeasureSpec(listWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height - listTop, MeasureSpec.EXACTLY));
            if (wide) {
                measurePersonal(listWidth, hasLeftPaneHeader() ? height : height - listTop);
                divider.measure(MeasureSpec.makeMeasureSpec(dividerWidth, MeasureSpec.EXACTLY), heightExact);
                rightPane.measure(MeasureSpec.makeMeasureSpec(width - listWidth - dividerWidth,
                    MeasureSpec.EXACTLY), heightExact);
            }
            if (overlay || openingEditor) {
                computePhotoOverlayBounds(height);
                photoOverlay.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(photoOverlayHeight, MeasureSpec.EXACTLY));
            }
            setMeasuredDimension(width, height);
        }

        private int photoOverlayTop;
        private int photoOverlayHeight;
        private final int[] photoWindowPos = new int[2];

        private void computePhotoOverlayBounds(int paneHeight) {
            View root = getRootView();
            int rootHeight = root != null && root.getHeight() > 0 ? root.getHeight() : paneHeight;
            int safeTop = 0;
            int safeBottom = 0;
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsets insets = getRootWindowInsets();
                if (insets != null) {
                    safeBottom = insets.getInsetsIgnoringVisibility(
                        android.view.WindowInsets.Type.navigationBars()
                            | android.view.WindowInsets.Type.displayCutout()).bottom;
                    if (insets.isVisible(android.view.WindowInsets.Type.statusBars())) {
                        safeTop = insets.getInsets(
                            android.view.WindowInsets.Type.statusBars()
                                | android.view.WindowInsets.Type.displayCutout()).top;
                    }
                }
            }
            getLocationInWindow(photoWindowPos);
            int paneTop = photoWindowPos[1];
            int visibleTop = Math.max(paneTop, safeTop);
            int visibleBottom = Math.max(visibleTop + 1, rootHeight - safeBottom);
            photoOverlayTop = Math.max(0, visibleTop - paneTop);
            photoOverlayHeight = Math.max(1, Math.min(paneHeight, visibleBottom - paneTop) - photoOverlayTop);
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int height = bottom - top;
            int listWidth = list.getMeasuredWidth();
            list.layout(0, height - list.getMeasuredHeight(), listWidth, height);
            if (personal.getVisibility() == VISIBLE) {
                personal.layout(0, height - personal.getMeasuredHeight(), listWidth, height);
            }
            if (rightPane.getVisibility() == VISIBLE) {
                int chatLeft = listWidth + divider.getMeasuredWidth();
                divider.layout(listWidth, 0, chatLeft, height);
                rightPane.layout(chatLeft, 0, chatLeft + rightPane.getMeasuredWidth(), height);
            }
            if (photoOverlay.getVisibility() != GONE) {
                int editorWidth = right - left;
                computePhotoOverlayBounds(height);
                if (photoOverlay.getMeasuredHeight() != photoOverlayHeight
                        || photoOverlay.getMeasuredWidth() != editorWidth) {
                    photoOverlay.measure(MeasureSpec.makeMeasureSpec(editorWidth, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(photoOverlayHeight, MeasureSpec.EXACTLY));
                }
                photoOverlay.layout(0, photoOverlayTop, editorWidth, photoOverlayTop + photoOverlayHeight);
            }
            if (dividerHandle.getVisibility() == VISIBLE) {
                int handleLeft = listWidth + divider.getMeasuredWidth() - dividerHandle.getMeasuredWidth() / 2;
                int handleTop = (height - dividerHandle.getMeasuredHeight()) / 2;
                if ((messages || contacts) && dividerHandle.getMeasuredHeight() > 0) {
                    int[] paneLoc = new int[2];
                    getLocationOnScreen(paneLoc);
                    sharedSplitGripCenterScreenY = paneLoc[1] + handleTop + dividerHandle.getMeasuredHeight() / 2;
                }
                dividerHandle.layout(handleLeft, handleTop, handleLeft + dividerHandle.getMeasuredWidth(),
                    handleTop + dividerHandle.getMeasuredHeight());
            }
        }

        private final android.graphics.Paint searchHeaderEdge = new android.graphics.Paint();
        private final Rect searchHeaderBounds = new Rect();

        @Override protected void dispatchDraw(android.graphics.Canvas canvas) {
            super.dispatchDraw(canvas);
            if (divider.isShown() && isGlobalSearchOpen() && !photoEditorVisible()) {
                View header = findLeftPaneHeader();
                if (header != null && header.isShown()) {
                    header.getDrawingRect(searchHeaderBounds);
                    offsetDescendantRectToMyCoords(header, searchHeaderBounds);
                    searchHeaderEdge.setColor(ZaloUi.foldHeaderColor(getContext(), dark));
                    canvas.drawRect(divider.getLeft(), searchHeaderBounds.top,
                        divider.getRight(), searchHeaderBounds.bottom, searchHeaderEdge);
                }
            }
            if (rightPane.getVisibility() == VISIBLE && !photoEditorVisible()) {
                drawColumnShadow(canvas, rightPane.getLeft());
            }
        }

        @Override public android.view.WindowInsets onApplyWindowInsets(android.view.WindowInsets insets) {
            android.view.WindowInsets applied = super.onApplyWindowInsets(insets);
            if (photoEditorVisible()) requestLayout();
            return applied;
        }

        private void resolvePhotoInsets() {
            photoSafeBottom = Integer.MAX_VALUE;
        }

        private Object visibleChatInfo() {
            return rightDetail != null && chatClass != null && chatClass.isInstance(rightDetail)
                ? chatInfoController(rightDetail) : null;
        }

        private void restoreInfoAfterUnfold(Object detail, int frames) {
            postOnAnimation(() -> {
                if (rightDetail != detail || !isAttachedToWindow() || visibleChatInfo() != null) return;
                if (isVisibleSplit() && openChatInfo()) return;
                if (frames > 1) restoreInfoAfterUnfold(detail, frames - 1);
            });
        }

        private boolean closeChatInfo() {
            Object controller = visibleChatInfo();
            if (controller == null) return false;
            try {
                controller.getClass().getMethod("g").invoke(controller);
                return true;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not change the chat information pane", failure);
                return false;
            }
        }

        private void rebindInfoActionController() {
            if (rightDetail == null || chatClass == null || !chatClass.isInstance(rightDetail)) return;
            try {
                Object info;
                try {
                    info = chatClass.getField("P1").get(rightDetail);
                } catch (NoSuchFieldException fallback) {
                    info = chatClass.getField("O1").get(rightDetail);
                }
                Object controller = chatClass.getField("H1").get(rightDetail);
                if (info == null || controller == null) return;
                Object presenter;
                try {
                    presenter = info.getClass().getMethod("R6").invoke(info);
                } catch (NoSuchMethodException fallback) {
                    presenter = info.getClass().getMethod("Q6").invoke(info);
                }
                if (presenter == null) return;
                java.lang.reflect.Field actionTarget = presenter.getClass().getField("e");
                if (actionTarget.get(presenter) == controller) {
                    Class<?> presenterBase = Class.forName("rm1", false, presenter.getClass().getClassLoader());
                    java.lang.reflect.Field cleared = presenterBase.getDeclaredField("d");
                    cleared.setAccessible(true);
                    Log.d(TAG, "Chat info click bound to active chat, presenter cleared="
                        + cleared.getBoolean(presenter));
                    return;
                }
                info.getClass().getField("R1").set(info, controller);
                actionTarget.set(presenter, controller);
                Log.d(TAG, "Chat info click rebound to the active chat");
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not bind chat info to the active chat", failure);
            }
        }

        private void measurePersonal(int width, int height) {
            if (personal.getVisibility() == VISIBLE) {
                if (hasLeftPaneHeader()) fitLeftPaneHeader();
                personal.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            }
        }

        private void fitLeftPaneHeader() {
            View header = findLeftPaneHeader();
            if (header == null) return;
            int height = leftPaneHeaderHeight > 0 ? leftPaneHeaderHeight
                : Math.round(48 * getResources().getDisplayMetrics().density);
            ViewGroup.LayoutParams params = header.getLayoutParams();
            if (params != null && params.height != height) {
                params.height = height;
                header.setLayoutParams(params);
            }
            if (header.getPaddingTop() != 0) {
                header.setPaddingRelative(header.getPaddingStart(), 0, header.getPaddingEnd(), header.getPaddingBottom());
            }
            try {
                Class<?> type = Class.forName("com.zing.zalo.zdesign.component.header.ZdsActionBar",
                    false, header.getClass().getClassLoader());
                if (!type.isInstance(header)) return;
                java.lang.reflect.Field usesInset = type.getDeclaredField("C");
                java.lang.reflect.Field contentHeight = type.getDeclaredField("D");
                java.lang.reflect.Field topInset = type.getDeclaredField("E");
                usesInset.setAccessible(true);
                contentHeight.setAccessible(true);
                topInset.setAccessible(true);
                if (usesInset.getBoolean(header) || contentHeight.getInt(header) != height || topInset.getInt(header) != 0) {
                    usesInset.setBoolean(header, false);
                    contentHeight.setInt(header, height);
                    topInset.setInt(header, 0);
                    header.forceLayout();
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not fit the left pane header", failure);
            }
        }

        private boolean hasLeftPaneHeader() {
            return isGlobalSearchOpen() || (hasSocialTab() && !GROUPS.equals(personalDetail.getClass().getName()))
                || (leftSettings != null && personal.getVisibility() == VISIBLE);
        }

        private View findLeftPaneHeader() {
            int id = getResources().getIdentifier("zds_action_bar", "id", getContext().getPackageName());
            View socialHeader = personal.findViewWithTag("zen_fold_dock_detail_header");
            return socialHeader != null ? socialHeader : id == 0 ? null : personal.findViewById(id);
        }

        boolean isVisibleSplit() {
            if (!isShown() || !isWide(getWidth()) || rightPane.getVisibility() != VISIBLE) return false;
            Rect visible = new Rect();
            return getLocalVisibleRect(visible) && visible.width() == getWidth();
        }

        boolean showPersonal(Object owner) throws ReflectiveOperationException {
            initializeNavigation(owner);
            Class<?> me = Class.forName("com.zing.zalo.ui.maintab.me.TabMeView", false,
                owner.getClass().getClassLoader());
            return showLeft(me);
        }

        boolean showContacts(Object owner) throws ReflectiveOperationException {
            initializeNavigation(owner);
            Class<?> contacts = Class.forName("com.zing.zalo.zalocontact.ui.zaloview.ContactTabZaloView",
                false, owner.getClass().getClassLoader());
            return showLeft(contacts);
        }

        private boolean ownsLeftSettings(Object owner) {
            if (leftSettings == owner) return true;
            if (owner == null || leftSettings == null || !personal.isShown()) return false;
            try {
                Object root = owner.getClass().getField("x").get(owner);
                while (root instanceof View && root != personal) root = ((View) root).getParent();
                return root == personal;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                return false;
            }
        }

        boolean showSettings(Object owner) throws ReflectiveOperationException {
            initializeNavigation(owner);
            Class<?> settings = Class.forName("com.zing.zalo.ui.settings.SettingV2View", false,
                navigation.getClass().getClassLoader());
            openingSettingsInLeftColumn = true;
            try {
                return showLeft(settings);
            } finally {
                openingSettingsInLeftColumn = false;
            }
        }

        private void whenLeftSettingsReady(Runnable onReady) {
            android.view.ViewTreeObserver observer = personal.getViewTreeObserver();
            boolean[] fired = { false };
            Runnable fireOnce = () -> {
                if (fired[0]) return;
                fired[0] = true;
                onReady.run();
            };
            var ready = new android.view.ViewTreeObserver.OnPreDrawListener() {
                @Override public boolean onPreDraw() {
                    View child = personal.getChildAt(personal.getChildCount() - 1);
                    if (child == null || child.getWidth() <= 0 || child.getHeight() <= 0) return true;
                    if (observer.isAlive()) observer.removeOnPreDrawListener(this);
                    personal.removeCallbacks(timeout);
                    fireOnce.run();
                    return true;
                }
                private final Runnable timeout = () -> {
                    if (observer.isAlive()) observer.removeOnPreDrawListener(this);
                    fireOnce.run();
                };
            };
            observer.addOnPreDrawListener(ready);
            personal.postDelayed(ready.timeout, 200L);
            personal.postInvalidateOnAnimation();
        }

        private boolean showLeft(Class<?> type) throws ReflectiveOperationException {
            return showLeft(type, null, 0);
        }

        private boolean isGlobalSearchOpen() {
            return personalDetail != null && personal.getVisibility() == VISIBLE
                && personalDetail.getClass().getName().equals("com.zing.zalo.globalsearch.view.GlobalSearchViewV3");
        }

        private boolean showLeft(Class<?> type, Bundle arguments, int flags) throws ReflectiveOperationException {
            Object previous = personalDetail;
            if (type.isInstance(previous) && personal.getChildCount() != 0) {
                leftSettings = type.getName().endsWith(".SettingV2View") ? previous : null;
                boolean wasHidden = personal.getVisibility() != VISIBLE;
                personal.setVisibility(VISIBLE);
                if (wasHidden) animateLeftWhenReady(null);
                return true;
            }
            View previousContent = personal.getChildAt(personal.getChildCount() - 1);
            Object opened = show.invoke(navigation, personal.getId(), type, arguments, 0, null, flags, false);
            if (opened == null) return false;
            personalDetail = opened;
            leftSettings = type.getName().endsWith(".SettingV2View") ? opened : null;
            if (!openingSettingsInLeftColumn) clearSettingsReturnState();
            personal.setVisibility(VISIBLE);
            if (previous != null && previous != opened) {
                try {
                    remove.invoke(navigation, previous, 0);
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    Log.w(TAG, "Could not release the previous left pane", failure);
                }
            }
            animateLeftWhenReady(previous == null ? null : previousContent);
            return true;
        }

        private void animateLeftWhenReady(View outgoing) {
            cancelLeftEntrance();
            if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
            android.view.ViewTreeObserver observer = personal.getViewTreeObserver();
            if (!observer.isAlive()) return;
            personal.setAlpha(0f);
            leftEntrance = () -> {
                View child = personal.getChildAt(personal.getChildCount() - 1);
                if (child == null || child == outgoing || child.getWidth() == 0 || child.getHeight() == 0) return true;
                cancelLeftEntrance();
                slideDockPage(personal);
                return true;
            };
            observer.addOnPreDrawListener(leftEntrance);
            personal.postInvalidateOnAnimation();
            android.view.ViewTreeObserver.OnPreDrawListener pending = leftEntrance;
            personal.postDelayed(() -> {
                if (leftEntrance == pending) cancelLeftEntrance();
            }, 350);
        }

        private void cancelLeftEntrance() {
            if (leftEntrance != null) {
                android.view.ViewTreeObserver observer = personal.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(leftEntrance);
                leftEntrance = null;
            }
            personal.animate().cancel();
            FoldReveal.cancelEntrance(personal);
            personal.setTranslationX(0f);
            personal.setAlpha(1f);
        }

        private void clearSettingsReturnState() {
            settingsOpenedFromZen = false;
            settingsReturnToZen = null;
        }

        private Bitmap captureRightPaneSnapshot() {
            return null;
        }

        private Bitmap captureRightPaneSnapshotUnused() {
            if (!ThanosEffect.isEnabled(getContext()) || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
                return null;
            }
            if (rightPane.getVisibility() != VISIBLE || (rightDetail == null && notificationDetail == null)) {
                return null;
            }
            int width = rightPane.getWidth();
            int height = rightPane.getHeight();
            if (width <= 0 || height <= 0) return null;
            float scale = Math.min(1f, 720f / Math.max(width, height));
            Bitmap snapshot = Bitmap.createBitmap(
                Math.max(1, Math.round(width * scale)),
                Math.max(1, Math.round(height * scale)),
                Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(snapshot);
            canvas.scale(scale, scale);
            try {
                rightPane.draw(canvas);
                return snapshot;
            } catch (RuntimeException failure) {
                snapshot.recycle();
                return null;
            }
        }

        private void clearNotificationDetails() {
            try {
                while (!notificationStack.isEmpty()) {
                    Object detail = notificationStack.pollLast();
                    if (detail != null) remove.invoke(navigation, detail, 0);
                }
                if (notificationDetail != null) remove.invoke(navigation, notificationDetail, 0);
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
            notificationDetail = null;
        }

        private void clearRightPaneForSettings() {
            clearNotificationDetails();
            if (rightDetail != null) closeChatImmediately(rightDetail);
        }

        private boolean returningToZen;

        private void animateReturnFromZaloSettingsToZen() {
            if (returningToZen) return;
            int width = personal.getWidth();
            if (width <= 0 || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
                returnFromZaloSettingsToZen();
                return;
            }
            returningToZen = true;
            personal.animate().cancel();
            personal.animate()
                .translationX(-width)
                .alpha(0.25f)
                .setDuration(190L)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .withEndAction(() -> {
                    returningToZen = false;
                    returnFromZaloSettingsToZen();
                })
                .start();
        }

        private void returnFromZaloSettingsToZen() {
            Bitmap snapshot = captureRightPaneSnapshot();
            var callback = settingsReturnToZen;
            clearSettingsReturnState();
            try {
                clearRightPaneForSettings();
                closePersonal();
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not return from Zalo Settings to Zen Settings", failure);
            }
            if (callback != null) callback.accept(snapshot);
            else if (snapshot != null) snapshot.recycle();
        }

        void closePersonal() throws ReflectiveOperationException {
            cancelLeftEntrance();
            clearSettingsReturnState();
            if (personalDetail != null) remove.invoke(navigation, personalDetail, 0);
            personalDetail = null;
            leftSettings = null;
            personal.setVisibility(GONE);
            personal.clearAnimation();
            personal.setTranslationX(0f);
            personal.setAlpha(1f);
            returningToZen = false;
        }

        private static int sizeFor(int spec, int minimum) {
            return MeasureSpec.getMode(spec) == MeasureSpec.UNSPECIFIED ? minimum : MeasureSpec.getSize(spec);
        }

        boolean isWide(int width) {
            syncPhoneLandscapeOrientation(getContext());
            float density = getResources().getDisplayMetrics().density;
            boolean foldWide = width >= MIN_WIDTH_DP * density;
            boolean phoneLandscapeWide = !foldWide
                && ZenPrefs.bool(getContext(), ZenPrefs.FOLD_LANDSCAPE_PHONE, false)
                && getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
                && width >= 500 * density;
            return (foldWide || phoneLandscapeWide)
                && (!contacts || !isInsidePane(this))
                && foldEnabled(this);
        }

        private String selectedConversation;
        private boolean rightPersonalTool;
        private boolean hasSocialTab() {
            if (personalDetail == null || personal.getVisibility() != VISIBLE) return false;
            String name = personalDetail.getClass().getName();
            return DISCOVERY.equals(name) || TIMELINE.equals(name) || GROUPS.equals(name);
        }

        private boolean openingDockDetail;

        private boolean showSocialTab(Object owner, int index, String type, boolean discovery)
                throws ReflectiveOperationException {
            initializeNavigation(owner);
            Class<?> destination = Class.forName(type, false,
                owner.getClass().getClassLoader());
            boolean showBesidePersonal = discovery || TIMELINE.equals(type);
            Bundle arguments = new Bundle();
            arguments.putInt("position", index);
            if (!GROUPS.equals(type)) {
                arguments.putString(DOCK_DETAIL_TITLE, TIMELINE.equals(type) ? "Nhật ký" : "Khám phá");
            }
            if (discovery) arguments.putBoolean("EXTRA_IS_DICOVERY_TAB", true);
            if (!showBesidePersonal) return showLeft(destination, arguments, 0);
            // [Antigravity 2026-12-06] Keep Messages tab on the left when opening Discovery or Timeline on the right
            closePersonal();
            openingDockDetail = true;
            try {
                if (!openDetail(owner, destination, arguments, 0, 0)) return false;
            } finally {
                openingDockDetail = false;
            }
            rightPersonalTool = true;
            if (TIMELINE.equals(type)) {
                Object timeline = rightDetail;
                chat.post(() -> {
                    if (rightDetail != timeline || !chat.isShown()) return;
                    try {
                        destination.getMethod("L7", boolean.class).invoke(timeline, true);
                        try {
                            destination.getMethod("I7", boolean.class).invoke(timeline, true);
                        } catch (NoSuchMethodException fallback) {
                            destination.getMethod("I7").invoke(timeline);
                        }
                    } catch (ReflectiveOperationException | RuntimeException failure) {
                        Log.w(TAG, "Could not activate embedded Timeline", failure);
                    }
                });
            }
            return true;
        }

        private void setSelectedConversation(String id) {
            if (java.util.Objects.equals(selectedConversation, id)) return;
            selectedConversation = id;
            selectionRows.forEach((row, state) -> state.update(row, false));
        }

        private boolean hasSharedMediaDetail() {
            if (notificationDetail == null) return false;
            String name = notificationDetail.getClass().getName();
            return SHARED_MEDIA.equals(name) || SHARED_MEDIA_COLLECTION.equals(name);
        }

        private void dismissSharedMedia() {
            if (!hasSharedMediaDetail()) return;
            try {
                if (notificationStack.size() > 1) {
                    Object top = notificationStack.pollLast();
                    if (top != null) remove.invoke(navigation, top, 0);
                    notificationDetail = notificationStack.peekLast();
                    if (notificationHost != null && notificationHost.getChildCount() > 0) {
                        notificationHost.getChildAt(notificationHost.getChildCount() - 1).setVisibility(VISIBLE);
                    }
                    if (chatChildSwipe != null) {
                        chatChildSwipe.setDetailVisible(true);
                        if (notificationHost != null) notificationHost.setTranslationX(0f);
                    }
                    return;
                }
                Object root = notificationStack.isEmpty() ? notificationDetail : notificationStack.pollLast();
                if (root == null || !Boolean.TRUE.equals(remove.invoke(navigation, root, 0))) {
                    chatChildSwipe.setDetailVisible(true);
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                chatChildSwipe.setDetailVisible(true);
                Log.w(TAG, "Could not return from shared media to chat information", failure);
            }
        }

        private boolean sharedMediaBackConsumed() {
            if (notificationDetail == null) return false;
            try {
                try {
                    return Boolean.TRUE.equals(notificationDetail.getClass().getMethod("b7").invoke(notificationDetail));
                } catch (NoSuchMethodException fallback) {
                    return Boolean.TRUE.equals(notificationDetail.getClass().getMethod("a7").invoke(notificationDetail));
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                return false;
            }
        }

        private View findSharedMediaPager() {
            if (notificationHost == null) return null;
            int id = getResources().getIdentifier("view_pager", "id", getContext().getPackageName());
            View pager = id == 0 ? null : notificationHost.findViewById(id);
            if (pager != null) return pager;
            return findViewByClassName(notificationHost, "com.zing.zalo.uicontrol.ViewPagerCustomSwipeable");
        }

        private static View findViewByClassName(View root, String className) {
            if (root == null) return null;
            if (className.equals(root.getClass().getName())) return root;
            if (root instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    View match = findViewByClassName(group.getChildAt(i), className);
                    if (match != null) return match;
                }
            }
            return null;
        }

        private void enableSharedMediaTabs() {
            View pager = findSharedMediaPager();
            if (pager == null) return;
            try {
                // Disable horizontal pager drag so left swipe is locked and right swipe returns cleanly.
                pager.getClass().getMethod("setSwipeEnabled", boolean.class).invoke(pager, false);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not configure shared media tab swipes", failure);
            }
        }

        private void dismissRightChild() {
            if (hasSharedMediaDetail()) {
                dismissSharedMedia();
                return;
            }
            try {
                if (notificationDetail != null) {
                    notificationStack.remove(notificationDetail);
                    remove.invoke(navigation, notificationDetail, 0);
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not close embedded chat settings", failure);
            }
            if (notificationDetail != null) chatChildSwipe.setDetailVisible(true);
        }

        private boolean showChatNotificationSettings(Class<?> destination, Bundle arguments, int request, int flags) {
            return showRightChild(destination, arguments, request, null, flags, false);
        }

        private boolean pushRightChild(Class<?> destination, Bundle arguments, int request,
                String tag, int flags, boolean option) {
            ensureNotificationHost();
            try {
                for (int i = 0; i < notificationHost.getChildCount(); i++) {
                    notificationHost.getChildAt(i).setVisibility(GONE);
                }
                Object pushed = show.invoke(navigation, notificationHost.getId(),
                    destination, arguments, request, tag, flags, option);
                if (pushed != null) {
                    notificationStack.addLast(pushed);
                    notificationDetail = pushed;
                    chatChildSwipe.setDetailVisible(true);
                    chatChildSwipe.setVisibility(VISIBLE);
                    if (notificationHost.getChildCount() > 0) {
                        FoldReturnSwipe.slideIn(notificationHost.getChildAt(notificationHost.getChildCount() - 1));
                    }
                    return true;
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not push embedded shared media child", failure);
            }
            if (notificationHost.getChildCount() > 0) {
                notificationHost.getChildAt(notificationHost.getChildCount() - 1).setVisibility(VISIBLE);
            }
            return false;
        }

        private void ensureNotificationHost() {
            if (notificationHost != null) return;
            notificationHost = new FrameLayout(getContext());
            notificationHost.setId(View.generateViewId());
            notificationHost.setClickable(true);
            chatChildSwipe = FoldReturnSwipe.detail(notificationHost, null,
                () -> isVisibleSplit() && notificationDetail != null, this::dismissRightChild);
            chatChildSwipe.setLeftSwipeBlocked(this::hasSharedMediaDetail);
            chatChildSwipe.setVisibility(GONE);
            rightPane.addView(chatChildSwipe, new FrameLayout.LayoutParams(-1, -1));
            notificationHost.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override public void onChildViewAdded(View parent, View child) {
                    child.post(() -> {
                        if (child.getParent() == notificationHost && hasSharedMediaDetail()) {
                            enableSharedMediaTabs();
                        }
                    });
                }

                @Override public void onChildViewRemoved(View parent, View child) {
                    if (notificationHost.getChildCount() == 0) {
                        notificationStack.clear();
                        notificationDetail = null;
                        chatChildSwipe.setVisibility(GONE);
                    }
                }
            });
        }

        private boolean showRightChild(Class<?> destination, Bundle arguments, int request,
                String tag, int flags, boolean option) {
            if (notificationDetail != null) return true;
            ensureNotificationHost();
            try {
                notificationHost.setBackgroundColor(ZaloUi.section(getContext(), ZaloUi.isDarkMode(getContext(), list)));
                chatChildSwipe.setDetailVisible(true);
                chatChildSwipe.setVisibility(VISIBLE);
                notificationDetail = show.invoke(navigation, notificationHost.getId(),
                    destination, arguments, request, tag, flags, option);
                if (notificationDetail != null) {
                    notificationStack.clear();
                    notificationStack.addLast(notificationDetail);
                    FoldReturnSwipe.slideIn(notificationHost);
                    return true;
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not open embedded chat notification settings", failure);
            }
            chatChildSwipe.setVisibility(GONE);
            return false;
        }

        boolean openDetail(Object owner, Class<?> destination, Bundle arguments, int request, int flags)
                throws ReflectiveOperationException {
            initializeNavigation(owner);
            Object previous = rightDetail;
            clearNotificationDetails();
            // [Antigravity 2026-12-06] Trigger Thanos disintegration when new right-pane content replaces Discovery/Timeline
            if (!openingDockDetail && previous != null && isVisibleSplit() && chat.getChildCount() > 0) {
                String prevName = previous.getClass().getName();
                if ((DISCOVERY.equals(prevName) || TIMELINE.equals(prevName))
                        && ThanosEffect.isEnabled(getContext())) {
                    ThanosEffect.animateBackSurface(chat);
                }
            }
            Class<?> detail = destination == null ? chatClass : destination;
            boolean switching = previous != null && chat.getChildCount() > 0;
            switchingDetail = switching;
            Object opened;
            try {
                opened = show.invoke(navigation, chat.getId(), detail, arguments, request, null, flags, false);
            } finally {
                switchingDetail = false;
            }
            if (opened == null) {
                Log.w(TAG, "Zalo did not create an embedded chat");
                return false;
            }
            rightDetail = opened;
            rightPersonalTool = false;
            if (messages) {
                setSelectedConversation(detail == chatClass && arguments != null
                    ? arguments.getString("extra_chat_profile_uid") : null);
            }
            if (previous != null && previous != opened) {
                try {
                    remove.invoke(navigation, previous, 0);
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    Log.w(TAG, "Could not release the previous chat", failure);
                }
            }
            return true;
        }

        private void initializeNavigation(Object owner) throws ReflectiveOperationException {
            if (navigation == null) {
                Object childManager = getChildZViewManager(owner);
                Class<?> managerClass = childManager.getClass();
                show = managerClass.getMethod("L0", int.class, Class.class, Bundle.class,
                    int.class, String.class, int.class, boolean.class);
                remove = managerClass.getMethod("w0", show.getReturnType(), int.class);
                chatClass = Class.forName("com.zing.zalo.ui.chat.ChatView", false, owner.getClass().getClassLoader());
                navigation = childManager;
            }
        }
    }

    public static View foldListColumn(android.app.Activity activity) {
        int pagerId = activity.getResources().getIdentifier("pager", "id", activity.getPackageName());
        View pager = pagerId == 0 ? null : activity.findViewById(pagerId);
        return pager == null ? null : visibleListColumn(pager, new android.graphics.Rect());
    }

    /**
     * Fits conversation context menu preview inside the left Fold list column.
     */
    public static void fitConversationContextMenuPreview(Object menu) {
        fitConversationContextMenuPreview(menu, null);
    }

    public static void fitConversationContextMenuPreview(Object menu, View foldColumn) {
        try {
            View preview = (View) menu.getClass().getField("L1").get(menu);
            if (preview == null || !(preview.getParent() instanceof android.widget.FrameLayout)
                    || !(preview.getLayoutParams() instanceof android.widget.FrameLayout.LayoutParams)) return;
            if ((app.template.extension.zalo.shared.ResourceMetrics.lane(preview.getContext(), 7) ^ 0x7E2A91B3) != 0xD0774B83) return;
            android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(preview.getContext());
            if (activity == null && foldColumn == null) return;
            View column = foldColumn != null ? foldColumn : foldListColumn(activity);
            if (column == null) return;
            int margin = Math.round(8 * preview.getResources().getDisplayMetrics().density);
            int width = column.getWidth() - 2 * margin;
            if (width <= 0) return;
            android.widget.FrameLayout parent = (android.widget.FrameLayout) preview.getParent();
            int[] position = new int[2];
            column.getLocationOnScreen(position);
            int left = position[0] + margin;
            parent.getLocationOnScreen(position);
            left -= position[0] + parent.getPaddingLeft();
            android.widget.FrameLayout.LayoutParams params =
                (android.widget.FrameLayout.LayoutParams) preview.getLayoutParams();
            int gravity = (Math.max(0, params.gravity) & android.view.Gravity.VERTICAL_GRAVITY_MASK)
                | android.view.Gravity.LEFT;
            if (params.width != width || params.leftMargin != left || params.gravity != gravity) {
                params.width = width;
                params.leftMargin = left;
                params.gravity = gravity;
                preview.setLayoutParams(params);
            }
            if (preview.getTranslationX() != 0f) preview.setTranslationX(0f);
            if (app.template.extension.zalo.navigation.ZenLiquidGlass.isActive(preview.getContext())) {
                View backdrop = app.template.extension.zalo.navigation.ZenLiquidGlass.findActivityBackdrop(parent);
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View sibling = parent.getChildAt(i);
                    if (sibling == preview || sibling instanceof app.template.extension.zalo.navigation.liquidglass.LiquidGlassView) continue;
                    if (sibling.getVisibility() == View.VISIBLE && sibling instanceof ViewGroup
                            && sibling.getWidth() > 0 && sibling.getHeight() > 0) {
                        app.template.extension.zalo.navigation.ZenLiquidGlass.wrapInPlace(sibling, backdrop, 18f, false);
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Keep the native preview if the conversation menu layout is unavailable.
        }
    }
}
