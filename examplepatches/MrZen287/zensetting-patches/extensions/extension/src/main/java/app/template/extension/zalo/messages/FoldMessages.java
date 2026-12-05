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
    private static final WeakHashMap<Object, WeakReference<Pane>> panes = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> mediaGrids = new WeakHashMap<>();
    private static String coverConversation;
    private static final int FOLDER_PREVIEW_SOURCE = 0x7e0f0339;
    private static final String DOCK_DETAIL_TITLE = "zen_fold_dock_detail_title";
    private static final String DISCOVERY = "com.zing.zalo.ui.maintab.more.MoreTabView";
    private static final String GROUPS = "com.zing.zalo.ui.maintab.group.GroupTabParentView";
    private static final String SHARED_MEDIA = "com.zing.zalo.ui.mediastore.MediaStoreView";
    private static final String TIMELINE = "com.zing.zalo.social.presentation.timeline.view.TimelineView";

    private FoldMessages() {}

    public static String installedMarker() {
        return "";
    }

    private static boolean openingSettingsInLeftColumn;

    public static View wrapSettingsRoot(Object owner, View root) {
        if (openingSettingsInLeftColumn || root == null || root.getParent() != null) return root;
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

    private static boolean moveCoverSetting(Object detail, View root) {
        for (var entry : new java.util.ArrayList<>(panes.entrySet())) {
            Pane pane = entry.getValue().get();
            Object settings = entry.getKey();
            if (pane == null || settings == null || !settings.getClass().getName().endsWith(".SettingV2View")
                    || !pane.isAttachedToWindow() || pane.getWindowToken() != root.getWindowToken()) continue;
            try {
                Object manager = detail.getClass().getMethod("V4").invoke(detail);
                if (manager == null) return false;
                Class<?> base = Class.forName("vrv", false, detail.getClass().getClassLoader());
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
        Pane pane = new Pane(list, owner.getClass().getName());
        panes.put(owner, new WeakReference<>(pane));
        return pane;
    }

    public static int listColumnWidth(View view, int availableWidth) {
        return listColumnWidth(view, availableWidth,
            ZenPrefs.of(view.getContext()).getFloat(ZenPrefs.FOLD_COLUMN_RATIO, Float.NaN));
    }

    private static int listColumnWidth(View view, int availableWidth, float ratio) {
        int minimum = (int) Math.ceil(320 * view.getResources().getDisplayMetrics().density);
        int split = Float.isNaN(ratio)
            ? Math.min(availableWidth / 2, Math.max(minimum, availableWidth * 35 / 100))
            : Math.round(availableWidth * clampColumnRatio(ratio));
        // Zen reserves one pixel for the divider before the right pane.
        return Math.max(0, split - 1);
    }

    private static float clampColumnRatio(float ratio) {
        return Math.max(.30f, Math.min(.50f, ratio));
    }

    public static View visibleListColumn(View pager, Rect visibleBounds) {
        for (WeakReference<Pane> reference : panes.values()) {
            Pane pane = reference.get();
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
        if (listColumn != null && listColumn.getParent() instanceof Pane) {
            Pane pane = (Pane) listColumn.getParent();
            pane.setListHeaderHeight(headerHeight);
            return pane.rightPane;
        }
        return null;
    }

    public static boolean isPrivacyDetail(View column) {
        if (column == null || !(column.getParent() instanceof Pane)) return false;
        Object detail = ((Pane) column.getParent()).rightDetail;
        return detail != null && detail.getClass().getName().equals(
            "com.zing.zalo.ui.settings.SettingPrivateV2View");
    }

    public static boolean isChatColumn(View view) {
        return view.getParent() instanceof Pane && ((Pane) view.getParent()).rightPane == view;
    }

    public static boolean isSettingsDetail(View column) {
        if (column == null || !isChatColumn(column)) return false;
        Object detail = ((Pane) column.getParent()).rightDetail;
        return detail != null && detail.getClass().getName().startsWith("com.zing.zalo.ui.settings.");
    }

    public static View sharedMediaPane(View column) {
        if (column == null || !isChatColumn(column)) return null;
        Pane pane = (Pane) column.getParent();
        return pane.hasSharedMediaDetail() ? pane.notificationHost : null;
    }

    public static View chatDrawerButton(View column) {
        if (!isChatColumn(column)) return null;
        Pane pane = (Pane) column.getParent();
        if (pane.chatClass == null || !pane.chatClass.isInstance(pane.rightDetail)) return null;
        try {
            return (View) pane.chatClass.getField("v4").get(pane.rightDetail);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    public static boolean isPersonalToolDetail(View column) {
        return column != null && isChatColumn(column) && ((Pane) column.getParent()).rightPersonalTool;
    }

    public static boolean openPersonalTool(Object manager, Class<?> destination, Bundle arguments,
            int request, int flags) {
        if (destination == null) return false;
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
            for (WeakReference<Pane> reference : panes.values()) {
                Pane pane = reference.get();
                if (pane == null || !pane.isVisibleSplit() || pane.notificationDetail != null
                        || pane.chatClass == null || !pane.chatClass.isInstance(pane.rightDetail)) continue;
                if (pane.notificationHost != null && container == pane.notificationHost.getId()) return null;
                Object chat = pane.rightDetail;
                boolean fromChatTitle = pane.recentChatTitleTap >= 0 && now - pane.recentChatTitleTap < 1000L;
                if (source == chat || host == chat || fromChatTitle
                        || chat.getClass().getMethod("V4").invoke(chat) == manager) {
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
            for (WeakReference<Pane> reference : panes.values()) {
                Pane pane = reference.get();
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
            for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
                Pane pane = entry.getValue().get();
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
        for (WeakReference<Pane> reference : panes.values()) {
            Pane pane = reference.get();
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
        for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
            Pane pane = entry.getValue().get();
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
        for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
            Pane pane = entry.getValue().get();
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
        for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
            Pane pane = entry.getValue().get();
            if (!isPersonalPane(pane) || pane.personalDetail != source) continue;
            if (openInPane(entry.getKey(), destination, arguments, 1, 0)) {
                pane.rightPersonalTool = true;
                return true;
            }
        }
        return false;
    }

    private static boolean isPersonalPane(Pane pane) {
        return pane != null && pane.messages && pane.isVisibleSplit() && pane.personal.isShown()
            && pane.personalDetail != null
            && pane.personalDetail.getClass().getName().equals("com.zing.zalo.ui.maintab.me.TabMeView");
    }

    public static EmptyArtwork emptyArtworkForStatus(View column) {
        if (!(column.getParent() instanceof Pane)) return null;
        Pane pane = (Pane) column.getParent();
        return pane.emptyArtwork;
    }

    public static int exposedStatusArtworkWidth(View column) {
        if (!(column.getParent() instanceof Pane pane) || !pane.empty.isShown()) return 0;
        if (pane.chat.getChildCount() == 0 || pane.chat.getVisibility() != View.VISIBLE
                || pane.dissolve != null) return pane.empty.getWidth();
        return Math.max(0, Math.min(pane.empty.getWidth(), Math.round(pane.chat.getTranslationX())));
    }

    public static int rightContentSlideOffset(View column) {
        if (!(column.getParent() instanceof Pane pane)) return 0;
        return Math.max(0, Math.round(pane.chat.getTranslationX()));
    }

    public static void setStatusArtworkInvalidator(View column, Runnable invalidator) {
        if (column.getParent() instanceof Pane pane) pane.statusArtworkInvalidator = invalidator;
    }

    public static EmptyArtwork createEmptyArtwork(View themeSource) {
        return new EmptyArtwork(themeSource);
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
            wallpaper = new ChatWallpaper(themeSource);
            ChatWallpaper.watch(this, ZenPrefs.of(getContext()), () -> {
                invalidate();
                if (getParent() instanceof View empty && empty.getParent() instanceof View right
                        && right.getParent() instanceof Pane pane) pane.invalidateStatusArtwork();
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
        return column != null && column.getParent() instanceof Pane
            && ((Pane) column.getParent()).isGlobalSearchOpen();
    }

    public static boolean hasLeftPaneHeader(View column) {
        return column != null && column.getParent() instanceof Pane
            && ((Pane) column.getParent()).hasLeftPaneHeader();
    }

    public static View leftPaneHeader(View column) {
        return hasLeftPaneHeader(column) ? ((Pane) column.getParent()).findLeftPaneHeader() : null;
    }

    public static void setLeftPaneHeaderHeight(View column, int height) {
        if (column == null || !(column.getParent() instanceof Pane) || height <= 0) return;
        Pane pane = (Pane) column.getParent();
        if (pane.leftPaneHeaderHeight == height) return;
        pane.leftPaneHeaderHeight = height;
        if (pane.hasLeftPaneHeader()) pane.requestLayout();
    }

    public static View swipeableLeftPage(View column) {
        if (column == null || !(column.getParent() instanceof Pane)) return null;
        Pane pane = (Pane) column.getParent();
        return pane.personal.isShown() ? pane.personal : null;
    }

    public static boolean hasFullScreenPhotoEditor(View pager) {
        for (WeakReference<Pane> reference : panes.values()) {
            Pane pane = reference.get();
            if (pane == null || !pane.isShown() || !pane.photoEditorVisible()) continue;
            for (android.view.ViewParent parent = pane.getParent(); parent instanceof View; parent = parent.getParent()) {
                if (parent == pager) return true;
            }
        }
        return false;
    }

    private static final int FULL_SCREEN_PHOTO_TAG = 0x7e0f0333;

    public static int photoEditorContainer(View picker, int nativeContainer, Object editor) {
        if (picker == null) return nativeContainer;
        for (android.view.ViewParent parent = picker.getParent(); parent instanceof View;
                parent = parent.getParent()) {
            if (parent instanceof Pane) {
                Pane pane = (Pane) parent;
                if (!pane.isVisibleSplit()) return nativeContainer;
                pane.overlayEditorController = new WeakReference<>(editor);
                return pane.photoOverlay.getId();
            }
        }
        return nativeContainer;
    }

    public static void watchFullScreenPhotoEditor(View editor) {
        if (editor == null) return;
        editor.setTag(FULL_SCREEN_PHOTO_TAG, Boolean.TRUE);
        editor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            private Pane owner;

            @Override public void onViewAttachedToWindow(View view) {
                for (android.view.ViewParent parent = view.getParent(); parent instanceof View;
                        parent = parent.getParent()) {
                    if (parent instanceof Pane) {
                        owner = (Pane) parent;
                        owner.photoEditor = view;
                        owner.requestPhotoLayout();
                        break;
                    }
                }
            }

            @Override public void onViewDetachedFromWindow(View view) {
                if (owner != null && owner.photoEditor == view) {
                    owner.photoEditor = null;
                    owner.overlayEditorController = null;
                    owner.requestPhotoLayout();
                }
                owner = null;
            }
        });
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
            for (WeakReference<Pane> reference : panes.values()) {
                Pane pane = reference.get();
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
        addDockHeaderAction(header, "zds_ic_arrow_left_line_24", android.R.drawable.ic_media_previous,
            "Quay lại", () -> {
                for (android.view.ViewParent parent = page.getParent(); parent instanceof View;
                        parent = parent.getParent()) {
                    if (parent instanceof Pane) {
                        Pane pane = (Pane) parent;
                        if (pane.rightDetail == destination) pane.animateChatClosed(destination, false);
                        else if (pane.personalDetail == destination) showMessagesHome(context, null);
                        return;
                    }
                }
            });
        TextView label = new TextView(context);
        label.setText(title);
        label.setTextSize(16f);
        label.setTypeface(app.template.extension.zalo.appearance.CustomFont.forMessageModule(
            context, android.graphics.Typeface.DEFAULT_BOLD));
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
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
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
            Object owner = nativeMain.getMethod("z6").invoke(null);
            if (owner != null) nativeMain.getMethod("w5", int.class).invoke(owner, action);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not invoke the Timeline action", failure);
        }
    }

    public static boolean onMainTabClick(View tabBar, int index) {
        FoldDockSwipe.onDockSelected(tabBar, index);
        try {
            Class<?> tabs = Class.forName("y5f", false, tabBar.getClass().getClassLoader());
            Object model = tabs.getMethod("h").invoke(null);
            int personalIndex = tabs.getField("h").getInt(model);
            if (index == personalIndex) app.template.extension.zalo.navigation.ConversationFolders.dismissFolderColors();
            int contactsIndex = (Integer) tabs.getMethod("l").invoke(model);
            int messagesIndex = (Integer) tabs.getMethod("k").invoke(model);
            int discoveryIndex = (Integer) tabs.getMethod("e").invoke(model);
            int timelineIndex = (Integer) tabs.getMethod("n").invoke(model);
            int groupsIndex = tabs.getField("d").getInt(model);
            int moreIndex = tabs.getField("g").getInt(model);
            for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
                Pane pane = entry.getValue().get();
                if (pane == null || !pane.messages || !pane.isVisibleSplit()
                        || pane.getWindowToken() != tabBar.getWindowToken()) continue;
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
                    if (returningToMessages) slideDockPage(pane.list);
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
        return foldEnabled(pager) && pager.getWidth() >= MIN_WIDTH_DP * pager.getResources().getDisplayMetrics().density;
    }

    public static void showMessagesHome(Context context, View dock) {
        android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(context);
        if (activity == null) return;
        int pagerId = context.getResources().getIdentifier("pager", "id", context.getPackageName());
        View pager = activity.findViewById(pagerId);
        if (pager == null) return;
        try {
            Class<?> tabs = Class.forName("y5f", false, pager.getClass().getClassLoader());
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
            for (WeakReference<Pane> reference : panes.values()) {
                Pane pane = reference.get();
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
            Class<?> tabs = Class.forName("y5f", false, pager.getClass().getClassLoader());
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

    private static void slideDockPage(View page) {
        // The swipe already reveals the message list in its final position.
        if (FoldDockSwipe.isSwitchingFromSwipe()) return;
        FoldReturnSwipe.slideInFromLeft(page);
    }

    public static boolean isFoldList(View view) {
        android.view.ViewParent parent = view.getParent();
        while (parent instanceof View && !(parent instanceof Pane)) parent = parent.getParent();
        return parent instanceof Pane && ((Pane) parent).isWide(((Pane) parent).getWidth());
    }

    public static void centerMessageMenuPreview(View root) {
        if (root == null) return;
        android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(root.getContext());
        if (activity == null) return;
        Pane activePane = null;
        for (WeakReference<Pane> reference : panes.values()) {
            Pane pane = reference.get();
            if (pane != null && pane.isVisibleSplit() && pane.chatClass != null
                    && pane.chatClass.isInstance(pane.rightDetail)
                    && app.template.extension.zalo.shared.ZaloEnv.activityOf(pane.getContext()) == activity) {
                activePane = pane;
                break;
            }
        }
        if (activePane == null) return;
        Pane sourcePane = activePane;
        int previewId = root.getResources().getIdentifier("chat_recycler_view", "id", root.getContext().getPackageName());
        int actionsId = root.getResources().getIdentifier("menu_list", "id", root.getContext().getPackageName());
        View preview = root.findViewById(previewId);
        View actions = root.findViewById(actionsId);
        if (!(preview instanceof ViewGroup) || actions == null) return;
        ViewGroup rows = (ViewGroup) preview;
        root.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            private final int[] location = new int[2];
            private View alignedRow;
            private float appliedOffset;

            @Override public boolean onPreDraw() {
                View row = rows.getChildCount() == 1 && sourcePane.isVisibleSplit() ? rows.getChildAt(0) : null;
                if (row != alignedRow) {
                    if (alignedRow != null) alignedRow.setTranslationX(alignedRow.getTranslationX() - appliedOffset);
                    alignedRow = row;
                    appliedOffset = 0f;
                }
                if (row == null || row.getWidth() == 0 || actions.getWidth() == 0) return true;
                try {
                    Rect bubble = (Rect) row.getClass().getMethod("getBubbleRect").invoke(row);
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
                    // Other preview row types keep their native alignment.
                }
                return true;
            }
        });
    }

    public static void traceInfoClick(View view) {
        if (view == null) return;
        for (android.view.ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof Pane) {
                Pane pane = (Pane) parent;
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
            int kind = Class.forName("a04", false, loader).getField("a").getInt(option);
            Class<?> action = Class.forName("e04", false, loader);
            int id = action.isInstance(option) ? action.getField("b").getInt(option) : -1;
            Log.d(TAG, "Chat info presenter=" + presenter.getClass().getSimpleName()
                + " optionType=" + kind + " actionId=" + id);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not inspect chat info option", failure);
        }
    }

    public static boolean useDirectGroupInfoDispatch(Object presenter, Object option) {
        if (option == null || !ownsInfoPresenter(presenter)) return false;
        try {
            Class<?> base = Class.forName("a04", false, option.getClass().getClassLoader());
            int type = base.getField("a").getInt(option);
            // These two types have dedicated branches in Zalo's group coroutine.
            return type != 11 && type != 13;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not identify group info action", failure);
            return false;
        }
    }

    private static boolean ownsInfoPresenter(Object presenter) {
        for (WeakReference<Pane> reference : panes.values()) {
            Pane pane = reference.get();
            if (pane == null || !pane.messages || !pane.isVisibleSplit() || pane.rightDetail == null
                    || pane.chatClass == null || !pane.chatClass.isInstance(pane.rightDetail)) continue;
            try {
                Object info = pane.chatClass.getField("O1").get(pane.rightDetail);
                if (info != null && info.getClass().getMethod("Q6").invoke(info) == presenter) return true;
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

    public static void updateConversationHeaderAnchors(View column, View headerAvatar, View headerName) {
        if (!(column.getParent() instanceof Pane)) return;
        Pane pane = (Pane) column.getParent();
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

        void update(View row) {
            update(row, true);
        }

        void update(View row, boolean updateInsets) {
            Pane pane = null;
            View branch = row;
            for (android.view.ViewParent parent = row.getParent(); parent instanceof View; parent = parent.getParent()) {
                if (parent instanceof Pane) {
                    pane = (Pane) parent;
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
                    if (headerAvatar != null && headerAvatar.isShown() && headerAvatar.getWidth() > 0
                            && row.isAttachedToWindow()) {
                        headerAvatar.getLocationInWindow(spacingLocation);
                        float center = spacingLocation[0] + headerAvatar.getWidth() / 2f;
                        int nameLeft = headerNameLeft(root.findViewWithTag("zen_message_header_name"),
                            spacingLocation);
                        // Use layout coordinates so the press animation cannot shift the insets.
                        View rowParent = (View) row.getParent();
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
            Class<?> screen = Class.forName("vrv", false, picker.getClass().getClassLoader());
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
                for (WeakReference<Pane> reference : panes.values()) {
                    Pane pane = reference.get();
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
        WeakReference<Pane> reference = panes.get(owner);
        Pane pane = reference == null ? null : reference.get();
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
                if (!conversation.equals(coverConversation) && !hasEmbeddedSearchOrigin(view, arguments)) return;
                posted = true;
                retry(view, 12);
            }

            private void retry(View view, int remaining) {
                view.postOnAnimation(() -> {
                    if (view.isAttachedToWindow() && view.isShown()
                            && (conversation.equals(coverConversation) || hasEmbeddedSearchOrigin(view, arguments))
                            && foldEnabled(view)
                            && view.getWidth() >= MIN_WIDTH_DP * view.getResources().getDisplayMetrics().density) {
                        moved = moveChatBesideList(owner, view, arguments);
                        if (moved && conversation.equals(coverConversation)) coverConversation = null;
                        else if (remaining > 1) {
                            retry(view, remaining - 1);
                            return;
                        }
                    }
                    posted = false;
                });
            }
        });
    }

    private static boolean isInsidePane(View view) {
        for (android.view.ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof Pane) return true;
        }
        return false;
    }

    private static Object chatInfoController(Object chat) {
        try {
            Object controller = chat.getClass().getField("Q2").get(chat);
            return controller != null && Boolean.TRUE.equals(controller.getClass().getMethod("u").invoke(controller))
                ? controller : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
        }
    }

    private static boolean hasEmbeddedSearchOrigin(View chat, Bundle arguments) {
        long now = android.os.SystemClock.uptimeMillis();
        for (WeakReference<Pane> reference : panes.values()) {
            Pane pane = reference.get();
            if (pane == null || chat.getWindowToken() == null || pane.getWindowToken() != chat.getWindowToken()
                    || !pane.isGlobalSearchOpen()) continue;
            if (arguments.getBoolean("extra_open_from_search")
                    || (pane.recentSearchTap >= 0L && now - pane.recentSearchTap < 1500L)) return true;
        }
        return false;
    }

    private static boolean moveChatBesideList(Object fullChat, View root, Bundle arguments) {
        for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
            Pane pane = entry.getValue().get();
            if (pane == null || !pane.messages || !pane.isAttachedToWindow()
                    || pane.getWindowToken() != root.getWindowToken()) continue;
            try {
                Object fullNavigation = fullChat.getClass().getMethod("V4").invoke(fullChat);
                if (fullNavigation == null) return false;
                Class<?> baseView = Class.forName("vrv", false, fullChat.getClass().getClassLoader());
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
        for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
            Pane pane = entry.getValue().get();
            if (pane != null && pane.personalDetail == source && pane.personal.isShown()
                    && openInPane(entry.getKey(), null, arguments, 1, 0)) return true;
        }
        return openInPane(source, null, arguments, 1, 0);
    }

    public static boolean openSettingsInList() {
        for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : new java.util.ArrayList<>(panes.entrySet())) {
            Pane pane = entry.getValue().get();
            if (pane == null || !pane.messages || !pane.isVisibleSplit()) continue;
            try {
                if (pane.showSettings(entry.getKey())) return true;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not open Settings beside the chat", failure);
            }
        }
        return false;
    }

    public static boolean openSetting(Object owner, Class<?> destination, Bundle arguments, int request) {
        for (WeakReference<Pane> reference : panes.values()) {
            Pane pane = reference.get();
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
        for (WeakReference<Pane> reference : panes.values()) {
            Pane pane = reference.get();
            if (pane != null && pane.messages && pane.rightDetail == owner && pane.isVisibleSplit()
                    && (muteSettings || pane.visibleChatInfo() != null)) {
                return pane.showChatNotificationSettings(destination, arguments, request, flags);
            }
        }
        return false;
    }

    public static boolean openGlobalSearchInList(Class<?> destination, Bundle arguments) {
        for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
            Pane pane = entry.getValue().get();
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

    public static boolean routeSearchChat(Class<?> destination, Bundle arguments, int request, int flags) {
        if (destination == null || arguments == null
                || !destination.getName().equals("com.zing.zalo.ui.chat.ChatView")) return false;
        long now = android.os.SystemClock.uptimeMillis();
        for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
            Pane pane = entry.getValue().get();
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

    public static boolean openChatFromGlobalSearch(Object source, Bundle arguments) {
        if (source == null || arguments == null) return false;
        for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
            Pane pane = entry.getValue().get();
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
            for (java.util.Map.Entry<Object, WeakReference<Pane>> entry : panes.entrySet()) {
                Pane pane = entry.getValue().get();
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
        WeakReference<Pane> reference = panes.get(owner);
        Pane pane = reference == null ? null : reference.get();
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

    private static final class Pane extends ViewGroup {
        private final View list;
        private final boolean messages;
        private final boolean contacts;
        private final FrameLayout rightPane;
        private final FrameLayout chat;
        private final FrameLayout personal;
        private Object personalDetail;
        private android.view.ViewTreeObserver.OnPreDrawListener leftEntrance;
        private Object leftSettings;
        private final int[] avatarAnchorLocation = new int[2];
        private int avatarAnchorCenter = -1;
        private int headerNameAnchorLeft = -1;
        private Object rightDetail;
        private FrameLayout notificationHost;
        private FoldReturnSwipe chatChildSwipe;
        private Object notificationDetail;
        private final FrameLayout empty;
        private TextView emptyPrompt;
        private boolean dark;
        private final View divider;
        private final View dividerHandle;
        private float dragColumnRatio = Float.NaN;
        private final android.graphics.drawable.GradientDrawable dividerShadow = createColumnShadow();
        private final SharedPreferences preferences;
        private final SharedPreferences.OnSharedPreferenceChangeListener foldPreferenceChanged =
            (preferences, key) -> {
                if (ZenPrefs.FOLD_MESSAGES.equals(key) || ZenPrefs.STOCK_APPEARANCE.equals(key)
                        || ZenPrefs.FOLD_COLUMN_RATIO.equals(key))
                    post(this::requestLayout);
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
        private boolean measuredForPhotoEditor;
        private int splitContentHeight;
        private android.view.ViewTreeObserver.OnPreDrawListener photoLayoutGuard;
        private final int[] editorPosition = new int[2];
        private final Rect editorVisibleBounds = new Rect();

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

        private void requestPhotoLayout() {
            requestLayout();
            if (!isAttachedToWindow() || photoLayoutGuard != null) return;
            photoLayoutGuard = () -> {
                boolean visible = photoEditorVisible();
                boolean overlay = visible && photoEditorInOverlay();
                if (measuredForPhotoEditor != (visible && !overlay)
                        || (photoOverlay.getVisibility() == VISIBLE) != overlay) {
                    requestLayout();
                    return false;
                }
                clearPhotoLayoutGuard();
                return true;
            };
            getViewTreeObserver().addOnPreDrawListener(photoLayoutGuard);
        }

        private void clearPhotoLayoutGuard() {
            if (photoLayoutGuard == null) return;
            android.view.ViewTreeObserver observer = getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(photoLayoutGuard);
            photoLayoutGuard = null;
        }
        private ComposerBack composerBack;

        Pane(View list, String screenClass) {
            super(list.getContext());
            preferences = ZenPrefs.of(getContext());
            this.list = list;
            messages = screenClass.endsWith(".MessagesView");
            contacts = screenClass.endsWith(".ContactTabZaloView");
            addView(list, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            personal = new FrameLayout(getContext());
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
                private View fullScreenPhotoChild() {
                    for (View view = photoEditor; view != null && view != this;) {
                        android.view.ViewParent parent = view.getParent();
                        if (parent == this) return view;
                        view = parent instanceof View ? (View) parent : null;
                    }
                    return null;
                }

                @Override protected void onMeasure(int widthSpec, int heightSpec) {
                    super.onMeasure(widthSpec, heightSpec);
                    if (!measuredForPhotoEditor) return;
                    View editorChild = fullScreenPhotoChild();
                    if (editorChild == null) return;
                    editorChild.measure(MeasureSpec.makeMeasureSpec(getMeasuredWidth(), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(getMeasuredHeight(), MeasureSpec.EXACTLY));
                    int width = Math.max(0, getMeasuredWidth() - list.getMeasuredWidth() - divider.getMeasuredWidth());
                    int contentWidth = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY);
                    for (int i = 0; i < getChildCount(); i++) {
                        View child = getChildAt(i);
                        if (child != editorChild && child.getVisibility() != GONE) {
                            child.measure(contentWidth, MeasureSpec.makeMeasureSpec(splitContentHeight, MeasureSpec.EXACTLY));
                        }
                    }
                }

                @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                    super.onLayout(changed, left, top, right, bottom);
                    if (!measuredForPhotoEditor) return;
                    View editorChild = fullScreenPhotoChild();
                    if (editorChild == null) return;
                    editorChild.layout(0, 0, getWidth(), getHeight());
                    int edge = list.getMeasuredWidth() + divider.getMeasuredWidth();
                    for (int i = 0; i < getChildCount(); i++) {
                        View child = getChildAt(i);
                        if (child != editorChild && child.getVisibility() != GONE) {
                            child.layout(edge, child.getTop(), edge + child.getMeasuredWidth(), child.getTop() + child.getMeasuredHeight());
                        }
                    }
                }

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
            dividerHandle = new View(getContext()) {
                private final android.graphics.Paint grip = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                private final android.graphics.RectF gripBounds = new android.graphics.RectF();
                private final android.graphics.Path shadowClip = new android.graphics.Path();
                private final android.graphics.drawable.GradientDrawable gripShadow = createColumnShadow();
                private float startX;
                private float startRatio;
                private float expansion;
                private android.animation.ValueAnimator gripMotion;

                @Override protected void onDraw(android.graphics.Canvas canvas) {
                    float density = getResources().getDisplayMetrics().density;
                    float x = getWidth() / 2f, y = getHeight() / 2f;
                    float radius = 3.3f * (1f + 1.20f * expansion) * density;
                    float halfHeight = 25.35f * (1f + .60f * expansion) * density;
                    gripBounds.set(x - radius, y - halfHeight, x + radius, y + halfHeight);
                    shadowClip.rewind();
                    shadowClip.addRoundRect(x, gripBounds.top, x + radius + 4f * density,
                        gripBounds.bottom, radius, radius, android.graphics.Path.Direction.CW);
                    int shadow = canvas.save();
                    canvas.clipPath(shadowClip);
                    gripShadow.setBounds(Math.round(x), Math.round(gripBounds.top),
                        Math.round(x + radius + 4f * density), Math.round(gripBounds.bottom));
                    gripShadow.draw(canvas);
                    canvas.restoreToCount(shadow);

                    grip.setColor(dark ? 0x80B6C1CF : 0x80FFFFFF);
                    canvas.drawRoundRect(gripBounds, radius, radius, grip);
                }

                @Override public boolean onTouchEvent(MotionEvent event) {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            animateGrip(true);
                            startX = event.getRawX();
                            startRatio = (list.getWidth() + 1f) / Math.max(1, Pane.this.getWidth());
                            getParent().requestDisallowInterceptTouchEvent(true);
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            updateRatio(event.getRawX());
                            return true;
                        case MotionEvent.ACTION_UP:
                            if (!Float.isNaN(dragColumnRatio)) {
                                updateRatio(event.getRawX());
                                preferences.edit().putFloat(ZenPrefs.FOLD_COLUMN_RATIO, dragColumnRatio).apply();
                            } else {
                                performClick();
                            }
                            // Fall through to release the touch and return to the stored ratio.
                        case MotionEvent.ACTION_CANCEL:
                            animateGrip(false);
                            dragColumnRatio = Float.NaN;
                            Pane.this.requestLayout();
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
                    if (gripMotion != null) gripMotion.cancel();
                    expansion = 0f;
                    super.onDetachedFromWindow();
                }

                private void updateRatio(float x) {
                    float ratio = clampColumnRatio(startRatio + (x - startX) / Math.max(1, Pane.this.getWidth()));
                    if (ratio == dragColumnRatio) return;
                    dragColumnRatio = ratio;
                    Pane.this.requestLayout();
                }
            };
            dividerHandle.setContentDescription("Kéo để đổi độ rộng hai cột");
            dividerHandle.setVisibility(GONE);
            addView(dividerHandle, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            if (messages) rightPane.setOnTouchListener((view, event) -> chat.getChildCount() == 0);
            chat.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override public void onChildViewAdded(View parent, View child) {
                    chat.animate().cancel();
                    chat.animate().setUpdateListener(null);
                    clearChatDissolve();
                    chatClosing = false;
                    chat.setTranslationX(0);
                    chat.setVisibility(VISIBLE);
                    boolean animate = photoEditor == null && !Boolean.TRUE.equals(child.getTag(FULL_SCREEN_PHOTO_TAG))
                        && rightPane.getVisibility() == VISIBLE;
                    if (animate && !openingDockDetail && chat.getWidth() > 0
                            && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                        empty.setVisibility(VISIBLE);
                        drawChatSwipe(chat.getWidth());
                        chat.animate().translationX(0f).setDuration(FoldReturnSwipe.RIGHT_ENTRANCE_MS)
                            .setInterpolator(FoldReturnSwipe.RIGHT_ENTRANCE)
                            .setUpdateListener(frame -> invalidateStatusArtwork())
                            .withEndAction(() -> {
                                chat.animate().setUpdateListener(null);
                                empty.setVisibility(INVISIBLE);
                                invalidateStatusArtwork();
                            }).start();
                    } else {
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
            return super.dispatchTouchEvent(event);
        }

        private void releaseConversationPress() {
            if (pressedConversation == null) return;
            pressedConversation.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
            pressedConversation = null;
        }

        @Override protected void onDetachedFromWindow() {
            clearPhotoLayoutGuard();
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
                Object composer = chatClass.getField("n5").get(rightDetail);
                if (composer == null) return false;
                Object picker = composer.getClass().getMethod("getQuickPickerView").invoke(composer);
                if (picker == null) return false;
                picker.getClass().getMethod("k6", int.class, boolean.class).invoke(picker, 10, true);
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
                chatClass.getMethod("Jc", boolean.class).invoke(rightDetail, false);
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
                java.lang.reflect.Field field = chatClass.getDeclaredField("v4");
                field.setAccessible(true);
                Object button = field.get(rightDetail);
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
            } else if (!ThanosEffect.isEnabled(getContext())) {
                animateChatSwipe(chat.getWidth(), FoldReturnSwipe.EXIT_MS, close);
            } else {
                dissolveChat(close);
            }
        }

        private void closeChatImmediately(Object detail) {
            if (rightDetail != detail) return;
            chat.animate().cancel();
            chat.animate().setUpdateListener(null);
            chat.clearAnimation();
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
            chat.setAlpha(1f);
        }

        private boolean handlePaneBack() {
            if (!canHandlePaneBack()) return false;
            if (chatClosing) return true;
            try {
                if (notificationDetail != null && notificationHost != null && notificationHost.getChildCount() > 0) {
                    if (hasSharedMediaDetail() && Boolean.TRUE.equals(
                            notificationDetail.getClass().getMethod("a7").invoke(notificationDetail))) {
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
                        closePersonal();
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
                            java.lang.reflect.Field editorField = chatClass.getDeclaredField("f2");
                            editorField.setAccessible(true);
                            editor = editorField.get(detail);
                        }
                        dispatchDetailBack(editor != null ? editor : detail, back);
                        return true;
                    }
                    View closeSelection = multiSelectionCloseButton();
                    if (closeSelection != null && closeSelection.performClick()) return true;
                    if (closeVoiceBoard() || closeMediaPicker() || closeChatInfo()
                            || app.template.extension.zalo.chat.richtext.RichTextToolbar.closeToolbar(chat)) return true;
                    if (!hasNativeChatPanel(detail) || !dispatchDetailBack(detail, back)) {
                        animateChatClosed(detail, false);
                    }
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
                java.lang.reflect.Field panel = chatClass.getDeclaredField("q4");
                panel.setAccessible(true);
                return panel.get(detail) != null;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                return false;
            }
        }

        private static final class ComposerBack implements android.view.ViewTreeObserver.OnGlobalLayoutListener,
                android.window.OnBackInvokedCallback {
            private final Pane pane;
            private android.window.OnBackInvokedDispatcher dispatcher;

            ComposerBack(Pane pane) { this.pane = pane; }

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
            boolean fullPhoto = editorAttached && !overlay;
            photoOverlay.setVisibility(overlay ? VISIBLE : GONE);
            boolean nextDark = ZaloUi.isDarkMode(getContext(), list);
            boolean themeChanged = dark != nextDark;
            if (themeChanged) {
                dark = nextDark;
                FoldReveal.cancelEntrance(list);
                cancelLeftEntrance();
                divider.setBackgroundColor(ZaloUi.divider(getContext(), dark));
                dividerHandle.invalidate();
            }
            if (measuredForPhotoEditor != fullPhoto || themeChanged) {
                // A full-width background would cover Tab 1 as the photo slides away.
                rightPane.setBackgroundColor(fullPhoto ? android.graphics.Color.TRANSPARENT
                    : ZaloUi.section(getContext(), dark));
            }
            measuredForPhotoEditor = fullPhoto;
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
            int listWidth = wide ? (Float.isNaN(dragColumnRatio) ? listColumnWidth(this, width)
                : listColumnWidth(this, width, dragColumnRatio)) : width;
            dividerHandle.setVisibility(wide && !editorAttached ? VISIBLE : GONE);
            if (dividerHandle.getVisibility() == VISIBLE) {
                float density = getResources().getDisplayMetrics().density;
                dividerHandle.measure(MeasureSpec.makeMeasureSpec(Math.round(32 * density), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.round(88 * density), MeasureSpec.EXACTLY));
            }
            splitContentHeight = height;
            int heightExact = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY);
            int listTop = wide ? Math.min(listHeaderHeight, height) : 0;
            list.measure(MeasureSpec.makeMeasureSpec(listWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height - listTop, MeasureSpec.EXACTLY));
            if (wide) {
                measurePersonal(listWidth, hasLeftPaneHeader() ? height : height - listTop);
                divider.measure(MeasureSpec.makeMeasureSpec(dividerWidth, MeasureSpec.EXACTLY), heightExact);
                rightPane.measure(MeasureSpec.makeMeasureSpec(fullPhoto ? width : width - listWidth - dividerWidth,
                    MeasureSpec.EXACTLY), fullPhoto
                        ? MeasureSpec.makeMeasureSpec(photoEditorHeight(height), MeasureSpec.EXACTLY)
                        : heightExact);
            }
            if (overlay) {
                photoOverlay.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(photoEditorHeight(height), MeasureSpec.EXACTLY));
            }
            setMeasuredDimension(width, height);
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int height = bottom - top;
            int listWidth = list.getMeasuredWidth();
            list.layout(0, height - list.getMeasuredHeight(), listWidth, height);
            if (personal.getVisibility() == VISIBLE) {
                personal.layout(0, height - personal.getMeasuredHeight(), listWidth, height);
            }
            if (rightPane.getVisibility() == VISIBLE) {
                boolean fullPhoto = measuredForPhotoEditor;
                int chatLeft = fullPhoto ? 0 : listWidth + divider.getMeasuredWidth();
                divider.layout(listWidth, 0, listWidth + divider.getMeasuredWidth(), height);
                rightPane.layout(chatLeft, 0, chatLeft + rightPane.getMeasuredWidth(), rightPane.getMeasuredHeight());
                if (fullPhoto && rightPane.getMeasuredHeight() != photoEditorHeight(height)) {
                    post(this::requestLayout);
                }
            }
            if (photoOverlay.getVisibility() == VISIBLE) {
                photoOverlay.layout(0, 0, photoOverlay.getMeasuredWidth(), photoOverlay.getMeasuredHeight());
                if (photoOverlay.getMeasuredHeight() != photoEditorHeight(height)) post(this::requestLayout);
            }
            if (dividerHandle.getVisibility() == VISIBLE) {
                int handleLeft = listWidth + divider.getMeasuredWidth() - dividerHandle.getMeasuredWidth() / 2;
                int handleTop = (height - dividerHandle.getMeasuredHeight()) / 2;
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
            if (rightPane.getVisibility() != VISIBLE || photoEditorVisible()
                    || !preferences.getBoolean(ZenPrefs.FOLD_COLUMN_SHADOW, true)) return;
            int edge = rightPane.getLeft();
            int width = Math.round(5 * getResources().getDisplayMetrics().density);
            dividerShadow.setBounds(edge, list.getTop(), Math.min(edge + width, getWidth()), getHeight());
            dividerShadow.draw(canvas);
        }

        private int photoEditorHeight(int available) {
            int visibleHeight = getLocalVisibleRect(editorVisibleBounds)
                ? Math.min(available, editorVisibleBounds.bottom) : available;
            android.view.WindowInsets insets = getRootWindowInsets();
            View root = getRootView();
            if (insets == null || root.getHeight() <= 0) return visibleHeight;
            int bottomInset = android.os.Build.VERSION.SDK_INT >= 30
                ? Math.max(insets.getInsetsIgnoringVisibility(android.view.WindowInsets.Type.navigationBars()
                    | android.view.WindowInsets.Type.displayCutout()).bottom,
                    insets.getInsets(android.view.WindowInsets.Type.ime()).bottom)
                : Math.max(insets.getStableInsetBottom(), insets.getSystemWindowInsetBottom());
            root.getLocationInWindow(editorPosition);
            int safeBottom = editorPosition[1] + root.getHeight() - bottomInset;
            getLocationInWindow(editorPosition);
            return Math.max(0, Math.min(visibleHeight, safeBottom - editorPosition[1]));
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
                Object info = chatClass.getField("O1").get(rightDetail);
                Object controller = chatClass.getField("H1").get(rightDetail);
                if (info == null || controller == null) return;
                Object presenter = info.getClass().getMethod("Q6").invoke(info);
                if (presenter == null) return;
                java.lang.reflect.Field actionTarget = presenter.getClass().getField("e");
                if (actionTarget.get(presenter) == controller) {
                    Class<?> presenterBase = Class.forName("jj1", false, presenter.getClass().getClassLoader());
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

        void closePersonal() throws ReflectiveOperationException {
            cancelLeftEntrance();
            if (personalDetail != null) remove.invoke(navigation, personalDetail, 0);
            personalDetail = null;
            leftSettings = null;
            personal.setVisibility(GONE);
            personal.clearAnimation();
        }

        private static int sizeFor(int spec, int minimum) {
            return MeasureSpec.getMode(spec) == MeasureSpec.UNSPECIFIED ? minimum : MeasureSpec.getSize(spec);
        }

        boolean isWide(int width) {
            return width >= MIN_WIDTH_DP * getResources().getDisplayMetrics().density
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
            if (!showPersonal(owner)) return false;
            cancelLeftEntrance();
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
                        destination.getMethod("I7").invoke(timeline);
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
            return notificationDetail != null && SHARED_MEDIA.equals(notificationDetail.getClass().getName());
        }

        private void dismissSharedMedia() {
            if (!hasSharedMediaDetail()) return;
            try {
                if (!Boolean.TRUE.equals(remove.invoke(navigation, notificationDetail, 0))) {
                    chatChildSwipe.setDetailVisible(true);
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                chatChildSwipe.setDetailVisible(true);
                Log.w(TAG, "Could not return from shared media to chat information", failure);
            }
        }

        private void enableSharedMediaTabs() {
            int id = getResources().getIdentifier("view_pager", "id", getContext().getPackageName());
            View pager = id == 0 ? null : notificationHost.findViewById(id);
            if (pager == null) return;
            try {
                pager.getClass().getMethod("setSwipeEnabled", boolean.class).invoke(pager, true);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not enable shared media tab swipes", failure);
            }
        }

        private void dismissRightChild() {
            if (hasSharedMediaDetail()) {
                dismissSharedMedia();
                return;
            }
            try {
                if (notificationDetail != null) remove.invoke(navigation, notificationDetail, 0);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Could not close embedded chat settings", failure);
            }
            if (notificationDetail != null) chatChildSwipe.setDetailVisible(true);
        }

        private boolean showChatNotificationSettings(Class<?> destination, Bundle arguments, int request, int flags) {
            return showRightChild(destination, arguments, request, null, flags, false);
        }

        private boolean showRightChild(Class<?> destination, Bundle arguments, int request,
                String tag, int flags, boolean option) {
            if (notificationDetail != null) return true;
            if (notificationHost == null) {
                notificationHost = new FrameLayout(getContext());
                notificationHost.setId(View.generateViewId());
                notificationHost.setClickable(true);
                chatChildSwipe = FoldReturnSwipe.detail(notificationHost, null,
                    () -> isVisibleSplit() && notificationDetail != null, this::dismissRightChild);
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
                            notificationDetail = null;
                            chatChildSwipe.setVisibility(GONE);
                        }
                    }
                });
            }
            try {
                notificationHost.setBackgroundColor(ZaloUi.section(getContext(), ZaloUi.isDarkMode(getContext(), list)));
                chatChildSwipe.setDetailVisible(true);
                chatChildSwipe.setVisibility(VISIBLE);
                notificationDetail = show.invoke(navigation, notificationHost.getId(),
                    destination, arguments, request, tag, flags, option);
                if (notificationDetail != null) {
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
            if (notificationDetail != null) remove.invoke(navigation, notificationDetail, 0);
            Class<?> detail = destination == null ? chatClass : destination;
            Object opened = show.invoke(navigation, chat.getId(), detail, arguments, request, null, flags, false);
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
                Object childManager = owner.getClass().getMethod("M4").invoke(owner);
                Class<?> managerClass = childManager.getClass();
                show = managerClass.getMethod("L0", int.class, Class.class, Bundle.class,
                    int.class, String.class, int.class, boolean.class);
                remove = managerClass.getMethod("w0", show.getReturnType(), int.class);
                chatClass = Class.forName("com.zing.zalo.ui.chat.ChatView", false, owner.getClass().getClassLoader());
                navigation = childManager;
            }
        }
    }
}
