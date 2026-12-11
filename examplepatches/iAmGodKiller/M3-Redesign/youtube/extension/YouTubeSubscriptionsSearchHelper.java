package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runtime controller for the standalone YouTube "Subscriptions tab search" patch.
 *
 * Follows the exact architecture of official Morphe's Channel Search & Playlist Search patches:
 *  - Hooks YouTube's toolbar button binding to inject a dedicated Subscriptions search icon
 *    (magnifying glass with Subscriptions icon inside) directly beside YouTube's global Search icon.
 *  - Shows the icon strictly when the Subscriptions tab (FEsubscriptions / FEchannels) is active.
 *  - Opens a compact SearchDialog -> slide-up SearchResultsSheet backed by InnerTube browse
 *    pagination (FEsubscriptions videos & FEchannels subscribed channels), supplemented by
 *    a local Litho protobuf fallback index.
 */
@SuppressWarnings("unused")
public final class YouTubeSubscriptionsSearchHelper {

    private static final String SUBS_BUTTON_TAG = "morphe_subscriptions_search_button";
    private static final String SUBS_ICON_DRAWABLE_NAME = "morphe_subscriptions_search_button";
    private static final String PIVOT_SUBSCRIPTIONS_ENUM = "PIVOT_SUBSCRIPTIONS";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final YouTubeSubscriptionsSearchIndex LOCAL_INDEX =
            new YouTubeSubscriptionsSearchIndex();

    private static final ThreadLocal<String> PENDING_TOOLBAR_ICON_ENUM = new ThreadLocal<>();
    private static final ThreadLocal<String> PENDING_NAVIGATION_ENUM = new ThreadLocal<>();

    private static final WeakHashMap<View, String> PIVOT_TAB_ENUM_BY_VIEW = new WeakHashMap<>();

    private static volatile WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static volatile WeakReference<View> searchButtonParentRef = new WeakReference<>(null);
    private static volatile WeakReference<ImageView> searchButtonImageViewRef = new WeakReference<>(null);
    private static volatile WeakReference<FrameLayout> subsSearchButtonRef = new WeakReference<>(null);
    private static volatile WeakReference<ImageView> subsSearchIconViewRef = new WeakReference<>(null);

    private static volatile int cachedToolbarId = View.NO_ID;
    private static volatile int cachedIconDrawableId = -1;

    private static volatile String currentBrowseId = "";
    private static volatile boolean subscriptionsTabActive = false;

    // InnerTube auth headers captured from YouTube's Cronet requests & AccountIdentity.
    private static final Object AUTH_LOCK = new Object();
    @Nullable private static String capturedAuthorization;
    @Nullable private static String capturedVisitorId;
    @Nullable private static String capturedPageId;
    private static volatile boolean isIncognito = false;

    // Active search sheet & remembered result mode (mirrors ChannelSearchPatch.lastResultMode).
    private static final AtomicInteger SEARCH_GENERATION = new AtomicInteger(0);
    private static volatile int lastResultMode = YouTubeSubscriptionsSearchSheet.MODE_VIDEOS;
    private static volatile boolean userPickedMode = false;
    @Nullable private static YouTubeSubscriptionsSearchSheet.ResultsSheet activeSheet;

    private YouTubeSubscriptionsSearchHelper() {
    }

    /**
     * Live-updates Subscriptions tab search button and defaults when changed in Morphe settings.
     */
    public static void refreshFromSettings() {
        userPickedMode = false;
        MAIN_HANDLER.post(() -> {
            if (!YouTubeAddonSettings.SUBS_SEARCH_ENABLED.get() && activeSheet != null) {
                activeSheet.dismiss();
                activeSheet = null;
            }
            updateSubscriptionsSearchButton();
        });
    }

    private static int resolveDefaultResultMode() {
        return "CHANNELS".equals(YouTubeAddonSettings.SUBS_SEARCH_DEFAULT_MODE.get())
                ? YouTubeSubscriptionsSearchSheet.MODE_CHANNELS
                : YouTubeSubscriptionsSearchSheet.MODE_VIDEOS;
    }

    // =========================================================================
    // 1. MainActivity lifecycle hook
    // =========================================================================

    public static void onMainActivityCreated(@Nullable Activity activity) {
        if (activity == null) {
            return;
        }
        activityRef = new WeakReference<>(activity);
        cachedToolbarId = View.NO_ID;
        cachedIconDrawableId = -1;
        LOCAL_INDEX.ensureLoaded(activity);
        MAIN_HANDLER.post(YouTubeSubscriptionsSearchHelper::updateSubscriptionsSearchButton);
        Logger.printDebug(() -> "SubscriptionsSearch initialized enabled="
                + YouTubeAddonSettings.SUBS_SEARCH_ENABLED.get());
    }

    // =========================================================================
    // 2. Toolbar hooks (exact official ToolBarHookPatch + ChannelSearchPatch pattern)
    // =========================================================================

    public static void setToolbarIconEnum(@Nullable Enum<?> iconEnum) {
        try {
            PENDING_TOOLBAR_ICON_ENUM.set(iconEnum != null ? iconEnum.name() : null);
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed capturing toolbar icon enum: " + e.getMessage());
        }
    }

    public static void setToolbarImageView(@Nullable ImageView imageView) {
        String enumName;
        try {
            enumName = PENDING_TOOLBAR_ICON_ENUM.get();
        } finally {
            PENDING_TOOLBAR_ICON_ENUM.remove();
        }

        if (imageView == null || !isGlobalSearchToolbarEnum(enumName)) {
            return;
        }

        try {
            ViewParent parent = imageView.getParent();
            if (!(parent instanceof View)) {
                return;
            }
            View parentView = (View) parent;
            searchButtonParentRef = new WeakReference<>(parentView);
            searchButtonImageViewRef = new WeakReference<>(imageView);

            updateSubscriptionsSearchButton();
            parentView.post(YouTubeSubscriptionsSearchHelper::updateSubscriptionsSearchButton);
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed binding subscriptions toolbar button: " + e.getMessage());
        }
    }

    // =========================================================================
    // 3. BrowseId & Navigation tab hooks (show strictly on Subscriptions tab)
    // =========================================================================

    public static void setBrowseId(@Nullable String browseId) {
        try {
            if (browseId == null || browseId.isEmpty()) {
                return;
            }
            currentBrowseId = browseId;
            boolean nextActive = isSubscriptionsBrowseId(browseId);
            if (subscriptionsTabActive != nextActive) {
                subscriptionsTabActive = nextActive;
            }
            scheduleToolbarButtonUpdate();
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed handling browseId change: " + e.getMessage());
        }
    }

    public static void clearBrowseId() {
        try {
            currentBrowseId = "";
            subscriptionsTabActive = false;
            scheduleToolbarButtonUpdate();
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed clearing browseId: " + e.getMessage());
        }
    }

    public static void onNavigationEnumLoaded(@Nullable Enum<?> ytNavigationEnum) {
        try {
            PENDING_NAVIGATION_ENUM.set(ytNavigationEnum != null ? ytNavigationEnum.name() : null);
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed capturing navigation enum: " + e.getMessage());
        }
    }

    public static void onNavigationTabLoaded(@Nullable View tabView) {
        String enumName;
        try {
            enumName = PENDING_NAVIGATION_ENUM.get();
        } finally {
            PENDING_NAVIGATION_ENUM.remove();
        }
        if (tabView == null || enumName == null || enumName.isEmpty()) {
            return;
        }
        try {
            synchronized (PIVOT_TAB_ENUM_BY_VIEW) {
                PIVOT_TAB_ENUM_BY_VIEW.put(tabView, enumName);
            }
            if (PIVOT_SUBSCRIPTIONS_ENUM.equals(enumName) && tabView.isSelected()) {
                subscriptionsTabActive = true;
                currentBrowseId = "FEsubscriptions";
                scheduleToolbarButtonUpdate();
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed registering navigation tab view: " + e.getMessage());
        }
    }

    public static void onPivotTabSelected(@Nullable View tabView, boolean isSelected) {
        if (tabView == null) {
            return;
        }
        try {
            String enumName;
            synchronized (PIVOT_TAB_ENUM_BY_VIEW) {
                enumName = PIVOT_TAB_ENUM_BY_VIEW.get(tabView);
            }
            if (enumName == null) {
                return;
            }
            if (isSelected) {
                if (PIVOT_SUBSCRIPTIONS_ENUM.equals(enumName)) {
                    subscriptionsTabActive = true;
                    currentBrowseId = "FEsubscriptions";
                } else {
                    subscriptionsTabActive = false;
                    currentBrowseId = "";
                }
                scheduleToolbarButtonUpdate();
            } else if (PIVOT_SUBSCRIPTIONS_ENUM.equals(enumName)) {
                subscriptionsTabActive = false;
                scheduleToolbarButtonUpdate();
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed handling pivot tab selection: " + e.getMessage());
        }
    }

    public static void onBrowseTabSelected(@Nullable String tabIdentifier) {
        if (tabIdentifier == null || tabIdentifier.isEmpty()) {
            return;
        }
        try {
            currentBrowseId = tabIdentifier;
            subscriptionsTabActive = isSubscriptionsBrowseId(tabIdentifier);
            scheduleToolbarButtonUpdate();
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed handling browse top-tab selection: " + e.getMessage());
        }
    }

    // =========================================================================
    // 4. InnerTube request header & account hooks (mirrors official AuthUtils)
    // =========================================================================

    public static void setRequestHeaders(@Nullable String url, @Nullable Map<String, String> requestHeaders) {
        if (url == null || requestHeaders == null || !url.contains("youtubei")) {
            return;
        }
        try {
            String auth = null;
            String visitor = null;
            String pageId = null;
            for (Map.Entry<String, String> entry : requestHeaders.entrySet()) {
                String key = entry.getKey();
                String val = entry.getValue();
                if (key == null || val == null || val.isEmpty()) {
                    continue;
                }
                if ("Authorization".equalsIgnoreCase(key)) {
                    auth = val;
                } else if ("X-Goog-Visitor-Id".equalsIgnoreCase(key)) {
                    visitor = val;
                } else if ("X-Goog-PageId".equalsIgnoreCase(key)) {
                    pageId = val;
                }
            }
            if (auth == null && visitor == null && pageId == null) {
                return;
            }
            boolean accountChanged = false;
            synchronized (AUTH_LOCK) {
                if (auth != null) {
                    capturedAuthorization = auth;
                }
                if (visitor != null) {
                    capturedVisitorId = visitor;
                }
                if (pageId != null && !pageId.equals(capturedPageId)) {
                    if (capturedPageId != null && !capturedPageId.isEmpty()) {
                        accountChanged = true;
                    }
                    capturedPageId = pageId;
                }
            }
            if (accountChanged) {
                YouTubeSubscriptionsSearchRequest.clearSessionCache();
                LOCAL_INDEX.clear();
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed capturing InnerTube auth headers: " + e.getMessage());
        }
    }

    public static void setPageId(@Nullable String pageId) {
        try {
            String normalized = pageId != null ? pageId.trim() : "";
            boolean changed = false;
            synchronized (AUTH_LOCK) {
                if (!Objects.equals(capturedPageId, normalized)) {
                    if (capturedPageId != null && !capturedPageId.isEmpty() && !normalized.isEmpty()) {
                        changed = true;
                    }
                    capturedPageId = normalized;
                }
            }
            if (changed) {
                YouTubeSubscriptionsSearchRequest.clearSessionCache();
                LOCAL_INDEX.clear();
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed capturing account pageId: " + e.getMessage());
        }
    }

    public static void setIncognitoStatus(boolean incognito) {
        if (isIncognito != incognito) {
            isIncognito = incognito;
            YouTubeSubscriptionsSearchRequest.clearSessionCache();
        }
    }

    // =========================================================================
    // 5. Local Litho protobuf fallback indexer
    // =========================================================================

    public static void onElementProtoBytes(@Nullable byte[] bytes) {
        if (!YouTubeAddonSettings.SUBS_SEARCH_ENABLED.get()
                || bytes == null
                || bytes.length < 24
                || !subscriptionsTabActive) {
            return;
        }
        try {
            LOCAL_INDEX.ingestElementProtoBytes(bytes);
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed indexing local subscription protobuf element: " + e.getMessage());
        }
    }

    // =========================================================================
    // Toolbar button management (exact official ChannelSearchPatch.java pattern)
    // =========================================================================

    private static boolean isGlobalSearchToolbarEnum(@Nullable String enumName) {
        return "SEARCH".equals(enumName)
                || "SEARCH_BOLD".equals(enumName)
                || "SEARCH_CAIRO".equals(enumName);
    }

    private static boolean isSubscriptionsBrowseId(@Nullable String browseId) {
        return "FEsubscriptions".equals(browseId) || "FEchannels".equals(browseId);
    }

    private static void scheduleToolbarButtonUpdate() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            updateSubscriptionsSearchButton();
        } else {
            MAIN_HANDLER.post(YouTubeSubscriptionsSearchHelper::updateSubscriptionsSearchButton);
        }
    }

    private static void updateSubscriptionsSearchButton() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN_HANDLER.post(YouTubeSubscriptionsSearchHelper::updateSubscriptionsSearchButton);
            return;
        }
        try {
            boolean shouldShow = subscriptionsTabActive && YouTubeAddonSettings.SUBS_SEARCH_ENABLED.get();
            FrameLayout existingButton = subsSearchButtonRef.get();
            View originalParent = searchButtonParentRef.get();

            if (originalParent == null || !originalParent.isAttachedToWindow()) {
                if (existingButton != null) {
                    existingButton.setVisibility(View.GONE);
                }
                return;
            }

            Context context = originalParent.getContext();
            int toolbarId = resolveToolbarId(context);

            // Walk up from YouTube's global Search ImageView parent to the direct child of toolbar
            // (matches official Morphe ChannelSearchPatch.java).
            View toolbarItem = originalParent;
            while (toolbarItem.getParent() instanceof View) {
                int itemId = toolbarItem.getId();
                if (itemId != View.NO_ID) {
                    try {
                        String entryName = context.getResources().getResourceEntryName(itemId);
                        if (entryName != null && entryName.startsWith("menu_item_")) {
                            break;
                        }
                    } catch (Resources.NotFoundException e) {
                        Logger.printDebug(() -> "Toolbar item id has no resource entry name: " + e.getMessage());
                    }
                }
                View parentView = (View) toolbarItem.getParent();
                if (toolbarId != View.NO_ID && parentView.getId() == toolbarId) {
                    break;
                }
                toolbarItem = parentView;
            }

            if (!(toolbarItem.getParent() instanceof ViewGroup)) {
                return;
            }
            ViewGroup toolbar = (ViewGroup) toolbarItem.getParent();

            FrameLayout button = findTaggedButtonInToolbar(toolbar);
            if (button == null && existingButton != null && existingButton.getContext() == context) {
                button = existingButton;
            }

            if (!shouldShow) {
                if (button != null) {
                    button.setVisibility(View.GONE);
                }
                return;
            }

            if (button == null) {
                button = createToolbarSearchButton(context, toolbarItem);
                subsSearchButtonRef = new WeakReference<>(button);
            }

            // Re-attach right before YouTube's global Search button if needed.
            if (button.getParent() != toolbar) {
                if (button.getParent() instanceof ViewGroup) {
                    ((ViewGroup) button.getParent()).removeView(button);
                }
                int searchIndex = toolbar.indexOfChild(toolbarItem);
                toolbar.addView(button, Math.max(searchIndex, 0));
            }

            applyToolbarIconTint(context, button);
            button.setVisibility(View.VISIBLE);
        } catch (RuntimeException e) {
            Logger.printException(() -> "Failed updating subscriptions toolbar search button", e);
        }
    }

    @Nullable
    private static FrameLayout findTaggedButtonInToolbar(@NonNull ViewGroup toolbar) {
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (SUBS_BUTTON_TAG.equals(child.getTag()) && child instanceof FrameLayout) {
                return (FrameLayout) child;
            }
        }
        return null;
    }

    @NonNull
    private static FrameLayout createToolbarSearchButton(
            @NonNull Context context,
            @NonNull View siblingSearchItem
    ) {
        int buttonWidth = YouTubeSubscriptionsSearchSheet.dp(context, 48);
        int iconSize = YouTubeSubscriptionsSearchSheet.dp(context, 24);

        FrameLayout container = new FrameLayout(context);
        container.setTag(SUBS_BUTTON_TAG);
        container.setClickable(true);
        container.setFocusable(true);
        container.setContentDescription("Search subscriptions");

        // Mirror sibling toolbar item layout params (official ChannelSearchPatch pattern).
        ViewGroup.LayoutParams siblingLp = siblingSearchItem.getLayoutParams();
        if (siblingLp instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((LinearLayout.LayoutParams) siblingLp);
            lp.width = buttonWidth;
            lp.weight = 0f;
            container.setLayoutParams(lp);
        } else if (siblingLp != null) {
            ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(
                    buttonWidth,
                    siblingLp.height > 0 ? siblingLp.height : buttonWidth
            );
            container.setLayoutParams(lp);
        } else {
            container.setLayoutParams(new ViewGroup.LayoutParams(buttonWidth, buttonWidth));
        }

        // Standard Android borderless ripple matching YouTube toolbar items.
        TypedValue outRipple = new TypedValue();
        if (context.getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless, outRipple, true)) {
            container.setBackgroundResource(outRipple.resourceId);
        }

        ImageView iconView = new ImageView(context);
        iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER);
        container.addView(iconView, iconLp);
        subsSearchIconViewRef = new WeakReference<>(iconView);

        applyToolbarIconTint(context, container);
        container.setOnClickListener(v -> openSubscriptionsSearchDialog());
        return container;
    }

    private static void applyToolbarIconTint(@NonNull Context context, @NonNull FrameLayout button) {
        ImageView iconView = subsSearchIconViewRef.get();
        if (iconView == null || iconView.getParent() != button) {
            if (button.getChildCount() > 0 && button.getChildAt(0) instanceof ImageView) {
                iconView = (ImageView) button.getChildAt(0);
                subsSearchIconViewRef = new WeakReference<>(iconView);
            } else {
                return;
            }
        }

        int tintColor = resolveToolbarIconColor(context);
        Drawable drawable = loadInjectedIconDrawable(context);
        if (drawable != null) {
            Drawable mutated = drawable.mutate();
            mutated.setColorFilter(tintColor, PorterDuff.Mode.SRC_IN);
            iconView.setImageDrawable(mutated);
        } else {
            Drawable current = iconView.getDrawable();
            if (current instanceof YouTubeSubscriptionsSearchSheet.SubscriptionsSearchIconDrawable) {
                ((YouTubeSubscriptionsSearchSheet.SubscriptionsSearchIconDrawable) current)
                        .setIconColor(tintColor);
            } else {
                iconView.setImageDrawable(
                        new YouTubeSubscriptionsSearchSheet.SubscriptionsSearchIconDrawable(tintColor));
            }
        }
    }

    @Nullable
    private static Drawable loadInjectedIconDrawable(@NonNull Context context) {
        try {
            if (cachedIconDrawableId == -1) {
                cachedIconDrawableId = context.getResources().getIdentifier(
                        SUBS_ICON_DRAWABLE_NAME,
                        "drawable",
                        context.getPackageName()
                );
            }
            if (cachedIconDrawableId != 0) {
                return context.getDrawable(cachedIconDrawableId);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Fallback to programmatic subscriptions search vector drawable: " + e.getMessage());
        }
        return null;
    }

    private static int resolveToolbarIconColor(@NonNull Context context) {
        ImageView searchImg = searchButtonImageViewRef.get();
        if (searchImg != null) {
            ColorStateList tintList = searchImg.getImageTintList();
            if (tintList != null) {
                return tintList.getDefaultColor();
            }
        }
        int uiMode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES ? 0xFFF1F1F1 : 0xFF0F0F0F;
    }

    private static int resolveToolbarId(@NonNull Context context) {
        if (cachedToolbarId == View.NO_ID) {
            int id = context.getResources().getIdentifier("toolbar", "id", context.getPackageName());
            cachedToolbarId = id != 0 ? id : View.NO_ID;
        }
        return cachedToolbarId;
    }

    // =========================================================================
    // Search flow controller (SearchDialog -> SearchResultsSheet -> InnerTube)
    // =========================================================================

    private static void openSubscriptionsSearchDialog() {
        if (!YouTubeAddonSettings.SUBS_SEARCH_ENABLED.get()) {
            return;
        }
        Activity activity = activityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        YouTubeSubscriptionsSearchSheet.showSearchDialog(
                activity,
                "",
                query -> openResultsSheet(activity, query)
        );
    }

    private static void openResultsSheet(@NonNull Activity activity, @NonNull String initialQuery) {
        if (activeSheet != null) {
            activeSheet.dismiss();
            activeSheet = null;
        }

        final String[] queryHolder = {initialQuery};
        final int initialMode = userPickedMode ? lastResultMode : resolveDefaultResultMode();
        final int[] modeHolder = {initialMode};
        final YouTubeSubscriptionsSearchSheet.ResultsSheet[] sheetRef = new YouTubeSubscriptionsSearchSheet.ResultsSheet[1];

        YouTubeSubscriptionsSearchSheet.ResultsSheet sheet = new YouTubeSubscriptionsSearchSheet.ResultsSheet(
                activity,
                initialQuery,
                modeHolder[0],
                new YouTubeSubscriptionsSearchSheet.SheetActionListener() {
                    @Override
                    public void onModeChanged(int mode) {
                        modeHolder[0] = mode;
                        lastResultMode = mode;
                        userPickedMode = true;
                        YouTubeSubscriptionsSearchSheet.ResultsSheet current = sheetRef[0];
                        if (current != null && !current.isCancelled()) {
                            current.showLoading();
                            runSearch(current, queryHolder[0], mode);
                        }
                    }

                    @Override
                    public void onEditQueryRequested(@NonNull String currentQuery) {
                        YouTubeSubscriptionsSearchSheet.showSearchDialog(
                                activity,
                                currentQuery,
                                newQuery -> {
                                    YouTubeSubscriptionsSearchSheet.ResultsSheet current = sheetRef[0];
                                    if (current != null && !current.isCancelled()) {
                                        queryHolder[0] = newQuery;
                                        current.setQuery(newQuery);
                                        current.showLoading();
                                        runSearch(current, newQuery, modeHolder[0]);
                                    } else {
                                        openResultsSheet(activity, newQuery);
                                    }
                                }
                        );
                    }

                    @Override
                    public void onVideoSelected(@NonNull YouTubeSubscriptionsSearchRequest.VideoResult video) {
                        openVideoInYouTube(activity, video);
                    }

                    @Override
                    public void onChannelSelected(@NonNull YouTubeSubscriptionsSearchRequest.ChannelResult channel) {
                        openChannelInYouTube(activity, channel);
                    }

                    @Override
                    public void onDismissed() {
                        SEARCH_GENERATION.incrementAndGet();
                        if (activeSheet == sheetRef[0]) {
                            activeSheet = null;
                        }
                    }
                }
        );

        sheetRef[0] = sheet;
        activeSheet = sheet;
        sheet.show();
        sheet.showLoading();
        runSearch(sheet, initialQuery, modeHolder[0]);
    }

    private static void runSearch(
            @NonNull YouTubeSubscriptionsSearchSheet.ResultsSheet sheet,
            @NonNull String query,
            int mode
    ) {
        final int generation = SEARCH_GENERATION.incrementAndGet();
        Map<String, String> authHeaders = snapshotAuthHeaders();

        if (mode == YouTubeSubscriptionsSearchSheet.MODE_VIDEOS) {
            YouTubeSubscriptionsSearchRequest.fetchVideos(
                    query,
                    authHeaders,
                    LOCAL_INDEX,
                    () -> sheet.isCancelled() || generation != SEARCH_GENERATION.get(),
                    (matches, isComplete) -> MAIN_HANDLER.post(() -> {
                        if (sheet.isCancelled() || generation != SEARCH_GENERATION.get()) {
                            return;
                        }
                        sheet.showVideos(matches, !isComplete);
                    })
            );
        } else {
            YouTubeSubscriptionsSearchRequest.fetchChannels(
                    query,
                    authHeaders,
                    LOCAL_INDEX,
                    () -> sheet.isCancelled() || generation != SEARCH_GENERATION.get(),
                    (matches, isComplete) -> MAIN_HANDLER.post(() -> {
                        if (sheet.isCancelled() || generation != SEARCH_GENERATION.get()) {
                            return;
                        }
                        sheet.showChannels(matches, !isComplete);
                    })
            );
        }
    }

    @NonNull
    private static Map<String, String> snapshotAuthHeaders() {
        Map<String, String> headers = new HashMap<>(4);
        synchronized (AUTH_LOCK) {
            if (!isIncognito && capturedAuthorization != null && !capturedAuthorization.isEmpty()) {
                headers.put("Authorization", capturedAuthorization);
            }
            if (capturedVisitorId != null && !capturedVisitorId.isEmpty()) {
                headers.put("X-Goog-Visitor-Id", capturedVisitorId);
            }
            if (!isIncognito && capturedPageId != null && !capturedPageId.isEmpty()) {
                headers.put("X-Goog-PageId", capturedPageId);
            }
        }
        return headers;
    }

    private static void openVideoInYouTube(
            @NonNull Activity activity,
            @NonNull YouTubeSubscriptionsSearchRequest.VideoResult video
    ) {
        String url = video.isShorts
                ? "https://www.youtube.com/shorts/" + video.videoId
                : "https://www.youtube.com/watch?v=" + video.videoId;
        openInAppUrl(activity, url);
    }

    private static void openChannelInYouTube(
            @NonNull Activity activity,
            @NonNull YouTubeSubscriptionsSearchRequest.ChannelResult channel
    ) {
        String url = "https://www.youtube.com/channel/" + channel.channelId;
        openInAppUrl(activity, url);
    }

    private static void openInAppUrl(@NonNull Activity activity, @NonNull String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setPackage(activity.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
        } catch (RuntimeException primaryError) {
            Logger.printDebug(() -> "Scoped in-app intent failed, trying generic ACTION_VIEW: " + url);
            try {
                Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                activity.startActivity(fallback);
            } catch (RuntimeException fallbackError) {
                Logger.printException(() -> "Failed opening YouTube URL: " + url, fallbackError);
            }
        }
    }
}
