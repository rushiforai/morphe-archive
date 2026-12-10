package app.template.extension.zalo.settings;

import app.template.extension.zalo.navigation.MessageProfileHeader;
import android.app.Activity;

import android.app.Dialog;
import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import app.template.extension.zalo.ui.ChatAvatarComet;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Map;

import app.template.extension.zalo.appearance.CustomFont;
import app.template.extension.zalo.buglog.BugLogExport;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.OnlineStatus;
import app.template.extension.zalo.messages.MessagesTab;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.navigation.DiscoveryTab;
import app.template.extension.zalo.navigation.DialogDock;
import app.template.extension.zalo.navigation.ConversationFolders;
import app.template.extension.zalo.messages.FoldMessages;
import app.template.extension.zalo.messages.ThanosEffect;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.sound.CustomSounds;
import app.template.extension.zalo.ui.ZaloUi;

/** The Zen's Settings entry row and the full-screen settings page it opens. */
public final class ZenSettingsPage {
    private ZenSettingsPage() { }

    static final int FEATURE_REACTION = 1;

    static final int FEATURE_TYPING = 1 << 1;

    static final int FEATURE_READ_RECEIPTS = 1 << 2;

    static final int FEATURE_DELIVERY_RECEIPTS = 1 << 3;

    static final int FEATURE_MEDIA_BOX = 1 << 4;

    static final int FEATURE_BUSINESS_BOX = 1 << 10;

    static final int FEATURE_OA_MESSAGES = 1 << 12;

    static final int FEATURE_MESSAGE_ADS = 1 << 13;

    static final int FEATURE_FEED_ADS = 1 << 11;

    static final int FEATURE_RECALLED_MESSAGES = 1 << 8;

    static final int FEATURE_ONLINE_STATUS = 1 << 5;

    static final int FEATURE_CUSTOM_FONT = 1 << 6;

    static final int FEATURE_DISCOVERY = 1 << 7;

    static final int FEATURE_CUSTOM_SOUNDS = 1 << 9;

    static final int FEATURE_CALL_RECORDING = 1 << 14;

    static final int FEATURE_CONVERSATION_PROTECTION = 1 << 15;

    static final int FEATURE_BUG_LOG = 1 << 16;

    static final int FEATURE_CALL_BACKGROUND = 1 << 17;

    static final int FEATURE_ZELDRIS = 1 << 18;
    static final int FEATURE_AVATAR_COMET = 1 << 19;
    static final int FEATURE_RICH_TEXT = 1 << 20;
    static final int FEATURE_APP_ICON = 1 << 21;
    static final int FEATURE_NAVIGATION_BAR = 1 << 22;
    static final long FEATURE_CONVERSATION_FOLDERS = 1L << 23;
    static final long FEATURE_NOTIFICATION_COOLDOWN = 1L << 24;
    static final long FEATURE_QUICK_RENAME = 1L << 25;
    static final long FEATURE_GROUP_NICKNAMES = 1L << 26;
    static final long FEATURE_HIGH_QUALITY_VOICE = 1L << 27;
    static final long FEATURE_EXPAND_MULTI_SELECT = 1L << 28;
    static final long FEATURE_CLEAN_CLUTTER = 1L << 30;
    static final long FEATURE_BLOCK_TRACKERS = 1L << 31;
    static final long FEATURE_BLOCK_TRACKING_ENDPOINTS = 1L << 32;
    static final long FEATURE_LIQUID_GLASS_NAV = 1L << 33;

    static void attach(View root, View anchor, long feature) {
        registeredFeatures |= feature;
    }

    private static long registeredFeatures;

    private static final int PERSONAL_GEAR_TAG = 0x7e0f0338;
    private static final String ZALO_SETTINGS_ROW = "zen_personal_zalo_settings";
    private static final String ZEN_SETTINGS_ROW = "zen_personal_zen_settings";

    public static void attachPersonal(View root) {
        if (!(root instanceof LinearLayout) || Boolean.TRUE.equals(root.getTag(PERSONAL_GEAR_TAG))) return;
        root.setTag(PERSONAL_GEAR_TAG, true);
        Context context = root.getContext();
        app.template.extension.zalo.call.RecordingRetention.check(ZaloEnv.activityOf(context));
        View gearAction = new View(context);
        gearAction.setOnClickListener(view -> showPersonalZenSettings(context, root));
        attachPersonalGear(root, gearAction);
    }

    public static void insertPersonalSettingsRows(java.util.ArrayList<Object> rows, Object owner) {
        try {
            Context context = (Context) owner.getClass().getMethod("getContext").invoke(owner);
            if (context == null) return;
            ClassLoader loader = owner.getClass().getClassLoader();
            Class<?> rowType = Class.forName("qvn", false, loader);
            Class<?> itemType = Class.forName("xc9", false, loader);
            java.lang.reflect.Field marker = rowType.getField("p");
            int index = 0;
            for (; index < rows.size(); index++) {
                Object row = rows.get(index);
                if (rowType.isInstance(row) && "tab_me_saved_message".equals(marker.get(row))) break;
            }
            int gear = context.getResources().getIdentifier(
                "zds_ic_setting_line_24", "drawable", context.getPackageName());
            int zenGear = context.getResources().getConfiguration().screenWidthDp >= 450 ? gear
                : context.getResources().getIdentifier("zen_settings_gear", "drawable", context.getPackageName());
            java.lang.reflect.Constructor<?> constructor = rowType.getConstructor(
                itemType, int.class, String.class, int.class, int.class);
            Object zalo = constructor.newInstance(itemType.getField("PROMOTE_BA").get(null),
                gear, "Cài đặt", 2, 0);
            Object zen = constructor.newInstance(itemType.getField("UNKNOWN").get(null),
                zenGear == 0 ? gear : zenGear, "Cài đặt Zen", 2, 0);
            marker.set(zalo, ZALO_SETTINGS_ROW);
            marker.set(zen, ZEN_SETTINGS_ROW);
            if (!ZenPrefs.bool(context, ZenPrefs.FOLD_MESSAGES, false)) index = 0;
            rows.add(index, zalo);
            rows.add(index + 1, zen);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("ZenSettingsPage", "Could not insert Personal settings rows", failure);
        }
    }

    public static boolean handlePersonalSettingsRow(Object listener, Object row) {
        try {
            Object marker = row.getClass().getField("p").get(row);
            if (!ZALO_SETTINGS_ROW.equals(marker) && !ZEN_SETTINGS_ROW.equals(marker)) return false;
            java.lang.reflect.Field source = listener.getClass().getDeclaredField("b");
            source.setAccessible(true);
            Object personal = source.get(listener);
            Context context = (Context) personal.getClass().getMethod("getContext").invoke(personal);
            if (context == null) return true;
            context = pageContext(context);
            if (ZEN_SETTINGS_ROW.equals(marker)) {
                showPersonalZenSettings(context, null);
            } else if (!FoldMessages.openSettingsInList(null, null)) {
                openNativeZaloSettings(personal.getClass().getClassLoader());
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("ZenSettingsPage", "Could not open the Personal settings row", failure);
            return false;
        }
    }

    private static void showPersonalZenSettings(Context context, View source) {
        showPersonalZenSettings(context, source, () -> {});
    }

    public static void openZaloSettings(Context context) {
        if (context == null) return;
        Context page = pageContext(context);
        try {
            // The Fold column route only shows something when the split with that column is really
            // on screen; otherwise the native navigation succeeds silently and nothing appears.
            if (FoldMessages.hasVisibleSplitPane()
                    && FoldMessages.openSettingsInList(null, snapshot -> showPersonalZenSettings(page, null))) {
                return;
            }
            if (openNativeZaloSettings(page.getClassLoader())) return;
            toast(page, ZaloEnv.isVietnamese(Patch.CORE, page)
                ? "Không mở được Cài đặt Zalo" : "Cannot open Zalo Settings");
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("ZenSettingsPage", "Could not open Zalo settings", failure);
            toast(page, ZaloEnv.isVietnamese(Patch.CORE, page)
                ? "Không mở được Cài đặt Zalo" : "Cannot open Zalo Settings");
        }
    }

    /**
     * Dialogs must be created with the Activity. A view nested in the Fold frame can hand back a
     * themed {@link android.content.ContextWrapper}, which makes {@code Dialog.show()} throw
     * {@code BadTokenException} — the button then looks completely dead.
     */
    private static Context pageContext(Context context) {
        android.app.Activity host = ZaloEnv.activityOf(context);
        return host != null ? host : context;
    }

    private static void toast(Context context, String message) {
        try {
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show();
        } catch (RuntimeException ignored) { }
    }

    public static void showFromDock(View source, Runnable onDismiss) {
        if (source == null) return;
        animateSettingsGear(source);
        showPersonalZenSettings(pageContext(source.getContext()), source, onDismiss);
    }

    private static void animateSettingsGear(View target) {
        if (target == null) return;
        try {
            target.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
            View icon = target.findViewWithTag("zen_rotating_gear");
            View animated = icon != null ? icon : target;
            animated.animate().cancel();
            animated.setRotation(0f);
            animated.setScaleX(0.86f);
            animated.setScaleY(0.86f);
            android.view.ViewPropertyAnimator pulse = animated.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(180L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator());
            if (icon != null) {
                // Absolute rotation that comes back home. rotationBy() accumulated, so every tap left
                // the floating wheel tilted by another 60 degrees in Liquid Glass mode.
                pulse.rotation(60f).withEndAction(
                    () -> animated.animate().rotation(0f).setDuration(160L).start());
            }
            pulse.start();
        } catch (RuntimeException ignored) { }
    }

    private static void showPersonalZenSettings(Context context, View source, Runnable onDismiss) {
        android.graphics.Bitmap thanosSnapshot =
            app.template.extension.zalo.messages.FoldMessages.captureRightPaneSnapshotForSettings(context);
        show(context, ZaloUi.isDarkMode(context, source),
            new EntryState(FEATURE_ZELDRIS | FEATURE_TYPING | FEATURE_READ_RECEIPTS |
                FEATURE_DELIVERY_RECEIPTS | FEATURE_RECALLED_MESSAGES | FEATURE_DISCOVERY |
                FEATURE_ONLINE_STATUS | FEATURE_CUSTOM_FONT | FEATURE_CUSTOM_SOUNDS |
                FEATURE_CALL_RECORDING | FEATURE_CALL_BACKGROUND | FEATURE_AVATAR_COMET | FEATURE_BUG_LOG |
                FEATURE_NOTIFICATION_COOLDOWN | FEATURE_QUICK_RENAME | FEATURE_GROUP_NICKNAMES |
                FEATURE_HIGH_QUALITY_VOICE | FEATURE_EXPAND_MULTI_SELECT |
                FEATURE_CLEAN_CLUTTER | FEATURE_BLOCK_TRACKERS | FEATURE_BLOCK_TRACKING_ENDPOINTS |
                registeredFeatures), onDismiss, thanosSnapshot);
    }

    private static void attachPersonalGear(View personal, View fallback) {
        Context context = personal.getContext();
        int settingsId = context.getResources().getIdentifier("action_bar_setting_btn", "id", context.getPackageName());
        if (settingsId == 0) return;
        float density = context.getResources().getDisplayMetrics().density;
        GearStars stars = new GearStars(context, density);
        android.view.ViewTreeObserver.OnPreDrawListener sync = () -> {
            View root = personal.getRootView();
            View nativeGear = root.findViewById(settingsId);
            if (nativeGear == null || !(nativeGear.getParent() instanceof LinearLayout)) {
                stars.detach();
                fallback.setVisibility(View.VISIBLE);
                return true;
            }
            LinearLayout menu = (LinearLayout) nativeGear.getParent();
            View existing = menu.findViewWithTag("zen_pro_gear");
            if (existing == null && personal.isShown() && nativeGear.isShown()) {
                android.widget.FrameLayout target = new android.widget.FrameLayout(context);
                target.setTag("zen_pro_gear");
                target.setContentDescription("Cài đặt Zen");
                target.setFocusable(true);
                target.setOnClickListener(view -> {
                    animateSettingsGear(view);
                    fallback.performClick();
                });
                int gearId = context.getResources().getIdentifier(
                    "zds_ic_setting_line_24", "drawable", context.getPackageName());
                android.graphics.drawable.Drawable gear = gearId == 0
                    ? ZaloUi.gearIcon(context) : context.getDrawable(gearId).mutate();
                android.widget.ImageView icon = new android.widget.ImageView(context);
                icon.setTag("zen_rotating_gear");
                gear.setTint(0xFF0068FF);
                icon.setImageDrawable(gear);
                icon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                int iconSize = Math.round(24 * density);
                target.addView(icon, new android.widget.FrameLayout.LayoutParams(
                    iconSize, iconSize, android.view.Gravity.CENTER));
                android.graphics.drawable.GradientDrawable ring = new android.graphics.drawable.GradientDrawable();
                ring.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                ring.setColor(android.graphics.Color.TRANSPARENT);
                ring.setStroke(Math.max(1, Math.round(density)),
                    ZaloUi.isDarkMode(context) ? 0x88FFFFFF : 0x66354C66);
                android.graphics.drawable.GradientDrawable mask = new android.graphics.drawable.GradientDrawable();
                mask.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                mask.setColor(android.graphics.Color.WHITE);
                android.graphics.drawable.RippleDrawable ripple = new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(0x300068FF), ring, mask);
                View circle = new View(context);
                circle.setBackground(ripple);
                circle.setDuplicateParentStateEnabled(true);
                int diameter = Math.round(36 * density);
                target.addView(circle, 0, new android.widget.FrameLayout.LayoutParams(
                    diameter, diameter, android.view.Gravity.CENTER));
                menu.addView(target, menu.indexOfChild(nativeGear),
                    new LinearLayout.LayoutParams(Math.round(44 * density), ViewGroup.LayoutParams.MATCH_PARENT));
                existing = target;
            }
            if (existing != null) {
                int visibility = personal.isShown() && nativeGear.isShown() ? View.VISIBLE : View.GONE;
                if (existing.getVisibility() != visibility) existing.setVisibility(visibility);
                int rowVisibility = app.template.extension.zalo.messages.FoldMessages.isFoldList(personal)
                    ? View.VISIBLE : View.GONE;
                if (fallback.getVisibility() != rowVisibility) fallback.setVisibility(rowVisibility);
            }
            if (existing != null && existing.isShown() && existing.getWidth() > 0 && root instanceof ViewGroup) {
                stars.anchor((ViewGroup) root, existing);
                View icon = existing.findViewWithTag("zen_rotating_gear");
                if (icon != null && icon.getWindowVisibility() == View.VISIBLE
                        && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                    long phase = android.os.SystemClock.uptimeMillis() % 12000L;
                    icon.setRotation(phase * 360f / 12000f);
                    icon.postInvalidateDelayed(32L);
                }
            } else {
                stars.detach();
            }
            return true;
        };
        personal.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(sync);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                view.getViewTreeObserver().removeOnPreDrawListener(sync);
                stars.detach();
                View existing = view.getRootView().findViewWithTag("zen_pro_gear");
                if (existing != null && existing.getParent() instanceof ViewGroup) {
                    ((ViewGroup) existing.getParent()).removeView(existing);
                }
            }
        });
        if (personal.isAttachedToWindow()) personal.getViewTreeObserver().addOnPreDrawListener(sync);
    }

    public static final class GearStars extends View {
        private static final float[] OFFSET = {-8f, 0f, 8f};
        private static final float[] HANG = {8f, 13f, 10f};
        private static final float[] SIZE = {4f, 5f, 3.8f};
        private final float density;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();
        private final int[] hostPosition = new int[2];
        private final int[] targetPosition = new int[2];
        private ViewGroup host;

        public GearStars(Context context, float density) {
            super(context);
            this.density = density;
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void anchor(ViewGroup root, View target) {
            anchor(root, target, 15f - target.getHeight() / (2f * density));
        }

        public void anchor(ViewGroup root, View target, float bottomOffsetDp) {
            if (host != root) {
                detach();
                root.getOverlay().add(this);
                host = root;
            }
            root.getLocationInWindow(hostPosition);
            target.getLocationInWindow(targetPosition);
            int width = Math.round(36 * density);
            int height = Math.round(28 * density);
            int left = targetPosition[0] - hostPosition[0] + target.getWidth() / 2 - Math.round(18 * density);
            int top = targetPosition[1] - hostPosition[1] + target.getHeight() + Math.round(bottomOffsetDp * density);
            if (getLeft() != left || getTop() != top || getWidth() != width || getHeight() != height) {
                measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
                layout(left, top, left + width, top + height);
            }
        }

        public void detach() {
            if (host == null) return;
            host.getOverlay().remove(this);
            host = null;
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            boolean animate = android.animation.ValueAnimator.areAnimatorsEnabled();
            float phase = (android.os.SystemClock.uptimeMillis() % 2100L) / 2100f * 2f * (float) Math.PI;
            canvas.save();
            canvas.scale(density, density);
            for (int index = 0; index < OFFSET.length; index++) {
                canvas.save();
                canvas.translate(18f + OFFSET[index], index == 1 ? 3f : 1f);
                if (animate) canvas.rotate(15f * (float) Math.sin(phase + (1 - index) * .55f));
                paint.setColor(0xFFE6BC6B);
                paint.setStrokeWidth(.8f);
                canvas.drawLine(0f, 0f, 0f, HANG[index], paint);
                canvas.translate(0f, HANG[index] + SIZE[index] * .9f);
                path.reset();
                for (int point = 0; point < 10; point++) {
                    double angle = point * Math.PI / 5d - Math.PI / 2d;
                    float radius = SIZE[index] * (point % 2 == 0 ? 1f : .46f);
                    float x = (float) Math.cos(angle) * radius;
                    float y = (float) Math.sin(angle) * radius;
                    if (point == 0) path.moveTo(x, y);
                    else path.lineTo(x, y);
                }
                path.close();
                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(0xFFFFD468);
                canvas.drawPath(path, paint);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setColor(0xFFC3892E);
                canvas.drawPath(path, paint);
                paint.setStyle(android.graphics.Paint.Style.FILL);
                canvas.restore();
            }
            canvas.restore();
            if (animate && host != null) postInvalidateDelayed(32);
        }
    }

    private static final class EntryState {
        private long features;

        private EntryState(long features) {
            this.features = features;
        }
    }

    private static void show(Context context, boolean darkMode, EntryState state) {
        show(context, darkMode, state, () -> {}, null);
    }

    private static void show(Context context, boolean darkMode, EntryState state, Runnable onDismiss) {
        show(context, darkMode, state, onDismiss, null);
    }

    private static void show(Context context, boolean darkMode, EntryState state, Runnable onDismiss,
            android.graphics.Bitmap initialThanosSnapshot) {
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        long features = state.features;
        boolean hasQuickRename = (features & FEATURE_QUICK_RENAME) != 0 || ZenLog.hasApplied(Patch.QUICK_RENAME_IN_CHAT_HEADER);
        boolean hasGroupNicknames = (features & FEATURE_GROUP_NICKNAMES) != 0 || ZenLog.hasApplied(Patch.ENABLE_GROUP_NICKNAMES);
        boolean hasHighQualityVoice = (features & FEATURE_HIGH_QUALITY_VOICE) != 0 || ZenLog.hasApplied(Patch.HIGH_QUALITY_VOICE_MESSAGES);
        boolean hasExpandMultiSelect = (features & FEATURE_EXPAND_MULTI_SELECT) != 0 || ZenLog.hasApplied(Patch.EXPAND_MULTI_SELECT_LIMIT);
        boolean hasCleanClutter = (features & FEATURE_CLEAN_CLUTTER) != 0 || ZenLog.hasApplied(Patch.CLEAN_ZALO_CLUTTER);
        boolean hasBlockTrackers = (features & FEATURE_BLOCK_TRACKERS) != 0 || ZenLog.hasApplied(Patch.BLOCK_BACKGROUND_TRACKERS);
        boolean hasBlockTrackingEndpoints = (features & FEATURE_BLOCK_TRACKING_ENDPOINTS) != 0 || ZenLog.hasApplied(Patch.BLOCK_ZALO_TRACKING_ENDPOINTS);
        boolean hasNotificationCooldown = (features & FEATURE_NOTIFICATION_COOLDOWN) != 0 || ZenLog.hasApplied(Patch.NOTIFICATION_COOLDOWN);
        boolean hasChatFeatures = (features & (FEATURE_ONLINE_STATUS | FEATURE_REACTION |
            FEATURE_TYPING | FEATURE_READ_RECEIPTS | FEATURE_DELIVERY_RECEIPTS |
            FEATURE_RECALLED_MESSAGES | FEATURE_CONVERSATION_PROTECTION)) != 0
            || hasQuickRename || hasGroupNicknames || hasHighQualityVoice || hasExpandMultiSelect;
        String typingLabel = vietnamese ? "Ẩn trạng thái đang nhập" : "Hide typing status";
        String readLabel = vietnamese ? "Ẩn trạng thái đã xem" : "Hide read receipts";
        String markAsReadLabel = vietnamese ? "Hiện nút Đánh dấu đã xem" : "Show Mark as read button";
        String deliveryLabel = vietnamese ? "Ẩn trạng thái đã nhận" : "Hide delivery receipts";
        String recalledMessagesLabel = vietnamese ? "Giữ tin nhắn đã thu hồi" :
            "Keep recalled messages";
        String onlineLabel = vietnamese ? "Ẩn trạng thái hoạt động" : "Hide activity status";
        String discoveryLabel = vietnamese ? "Ẩn tab Khám phá" : "Hide Discovery tab";
        SharedPreferences prefs = ZenPrefs.of(context);
        if ((features & FEATURE_CUSTOM_FONT) != 0) CustomFont.trackForRestart(context);
        RestartPrompt.track(ZenPrefs.LIQUID_GLASS_NAV, prefs.getBoolean(ZenPrefs.LIQUID_GLASS_NAV, false));
        RestartPrompt.track(ZenPrefs.LIQUID_GLASS_DOCK, prefs.getBoolean(ZenPrefs.LIQUID_GLASS_DOCK, true));
        RestartPrompt.track(ZenPrefs.LIQUID_GLASS_MESSAGES, prefs.getBoolean(ZenPrefs.LIQUID_GLASS_MESSAGES, true));
        RestartPrompt.track(ZenPrefs.LIQUID_GLASS_CHAT, prefs.getBoolean(ZenPrefs.LIQUID_GLASS_CHAT, true));
        Map<String, Object> restartSnapshot = RestartPrompt.snapshot();
        Dialog page = ZaloUi.page(context, "Cài đặt Zen", darkMode);
        boolean[] appearanceChanged = { false };
        boolean[] discoveryChanged = { false };
        android.graphics.Bitmap[] pendingThanosSnapshot = { initialThanosSnapshot };
        java.util.function.Consumer<android.graphics.Bitmap> reopenFromZaloSettings =
            snap -> show(context, darkMode, state, onDismiss, snap);
        prefs.edit().remove(ZenPrefs.FOLD_COLUMN_SHADOW).apply();
        page.setOnDismissListener(dialog -> {
            if (pendingThanosSnapshot[0] != null) {
                if (!pendingThanosSnapshot[0].isRecycled()) pendingThanosSnapshot[0].recycle();
                pendingThanosSnapshot[0] = null;
            }
            onDismiss.run();
            Runnable rebuildTabs = () -> {
                if (discoveryChanged[0]) DiscoveryTab.recreateAfterChange(context);
                else if (appearanceChanged[0]) app.template.extension.zalo.navigation.ZenNavigationBar.recreateAfterChange(context);
            };
            if (RestartPrompt.changedSince(restartSnapshot)) RestartPrompt.ask(context, darkMode, rebuildTabs);
            else rebuildTabs.run();
        });
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zen-list");
        View support = ZenSupport.addRow(list, context, darkMode);
        app.template.extension.zalo.shared.ResourceMetrics.observeHeaderRow(support);
        boolean hasAppIcon = ZenLog.hasApplied(Patch.CUSTOM_APP_ICON);
        boolean hasMentionAll = "installed".equals(app.template.extension.zalo.chat.MuteMentionAll.installedMarker());
        boolean hasThanos = "installed".equals(FoldMessages.installedMarker());
        boolean hasLiquidGlass = (features & FEATURE_LIQUID_GLASS_NAV) != 0
            || ZenLog.hasApplied(Patch.LIQUID_GLASS_NAVIGATION_BAR);

        // 1. Giao diện Kính lỏng (Beta - màu đỏ)
        if (hasLiquidGlass) {
            ZaloUi.addGroup(list, context, vietnamese ? "Giao diện Kính lỏng" : "Liquid Glass", darkMode);
            LinearLayout glassGroup = ZaloUi.linkedRows(list, context, darkMode);
            LinearLayout glassSub = new LinearLayout(context);
            glassSub.setOrientation(LinearLayout.VERTICAL);
            boolean glassOn = prefs.getBoolean(ZenPrefs.LIQUID_GLASS_NAV, false);
            boolean[] ignoreGlassToggle = { false };
            ZaloUi.toggleRow(glassGroup, context,
                vietnamese ? "Bật Giao diện Kính lỏng" : "Enable Liquid Glass", "magic_stick",
                glassOn, darkMode, (button, checked) -> {
                    if (ignoreGlassToggle[0]) return;
                    if (checked) {
                        new android.app.AlertDialog.Builder(context)
                            .setTitle(vietnamese ? "Cảnh báo tính năng Beta" : "Beta feature warning")
                            .setMessage(vietnamese
                                ? "Đây là tính năng thử nghiệm (Beta), có thể phát sinh lỗi trong lúc vận hành. Bạn xác nhận bật chứ?"
                                : "This is a Beta feature and may have issues during operation. Confirm enabling?")
                            .setCancelable(false)
                            .setNegativeButton(vietnamese ? "Hủy" : "Cancel", (d, w) -> {
                                ignoreGlassToggle[0] = true;
                                button.setChecked(false);
                                ignoreGlassToggle[0] = false;
                            })
                            .setPositiveButton(vietnamese ? "Xác nhận" : "Confirm", (d, w) -> {
                                prefs.edit().putBoolean(ZenPrefs.LIQUID_GLASS_NAV, true).apply();
                                RestartPrompt.changed(ZenPrefs.LIQUID_GLASS_NAV, true);
                                glassSub.setVisibility(View.VISIBLE);
                            })
                            .show();
                    } else {
                        prefs.edit().putBoolean(ZenPrefs.LIQUID_GLASS_NAV, false).apply();
                        RestartPrompt.changed(ZenPrefs.LIQUID_GLASS_NAV, false);
                        glassSub.setVisibility(View.GONE);
                    }
                });
            // 1.1 Điều khiển độ trong & hiệu ứng kính
            View customRow = ZaloUi.row(context,
                vietnamese ? "Điều khiển độ trong của kính" : "Glass transparency & look",
                ZaloUi.zdsIcon(context, "tune", darkMode), true, darkMode, null);
            TextView customLabel = ZaloUi.rowTitle(customRow);
            Runnable updateGlassNote = () -> {
                try {
                    addRowNote(customLabel,
                        vietnamese ? "Điều khiển độ trong của kính" : "Glass transparency & look",
                        app.template.extension.zalo.navigation.LiquidGlassDialog.styleName(
                            app.template.extension.zalo.navigation.LiquidGlassNav.GlassConfig.fromPrefs(context), vietnamese),
                        ZaloUi.secondaryText(darkMode));
                } catch (RuntimeException | LinkageError failure) {
                    ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, "ZenSettingsPage", "style note failed", failure);
                }
            };
            updateGlassNote.run();
            customRow.setOnClickListener(view ->
                app.template.extension.zalo.navigation.LiquidGlassDialog.show(context, darkMode, vietnamese, updateGlassNote));
            glassSub.addView(customRow);

            // 1.2 Thanh Dock glass
            ZaloUi.toggleRow(glassSub, context,
                vietnamese ? "Thanh Dock kính lỏng" : "Liquid Glass dock", "grid_view",
                prefs.getBoolean(ZenPrefs.LIQUID_GLASS_DOCK, true), darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.LIQUID_GLASS_DOCK, checked).apply();
                    RestartPrompt.changed(ZenPrefs.LIQUID_GLASS_DOCK, checked);
                });

            // 1.3 Màn hình tin nhắn & thanh tab glass
            String msgGlassLabel = vietnamese ? "Màn hình tin nhắn & thanh tab kính lỏng" : "Messages screen & tab bar glass";
            View msgGlassRow = ZaloUi.toggleRow(glassSub, context, msgGlassLabel, "chat",
                prefs.getBoolean(ZenPrefs.LIQUID_GLASS_MESSAGES, true), darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.LIQUID_GLASS_MESSAGES, checked).apply();
                    RestartPrompt.changed(ZenPrefs.LIQUID_GLASS_MESSAGES, checked);
                });
            addRowNote(ZaloUi.rowTitle(msgGlassRow), msgGlassLabel, vietnamese
                ? "Bao gồm thanh tiêu đề và thanh tab phân loại hội thoại."
                : "Includes header bar and conversation folder tab strip.");

            // 1.4 Khung chat & tin nhắn glass
            String chatGlassLabel = vietnamese ? "Tin nhắn & khung chat kính lỏng" : "Chat screen & bubbles glass";
            View chatGlassRow = ZaloUi.toggleRow(glassSub, context, chatGlassLabel, "wallpaper",
                prefs.getBoolean(ZenPrefs.LIQUID_GLASS_CHAT, true), darkMode, (button, checked) -> {
                    prefs.edit()
                        .putBoolean(ZenPrefs.LIQUID_GLASS_CHAT, checked)
                        .putBoolean(ZenPrefs.LIQUID_GLASS_CHAT_BUBBLES, checked)
                        .apply();
                    RestartPrompt.changed(ZenPrefs.LIQUID_GLASS_CHAT, checked);
                });
            addRowNote(ZaloUi.rowTitle(chatGlassRow), chatGlassLabel, vietnamese
                ? "Bao gồm bong bóng tin nhắn, ô soạn thảo, trích dẫn và các thành phần kính trong phòng chat."
                : "Includes chat bubbles, composer, quote bar, and glass components inside chats.");

            glassSub.setVisibility(glassOn ? View.VISIBLE : View.GONE);
            glassGroup.addView(glassSub);
        }

        // 2. Chế độ cho Fold (Beta - màu xanh)
        if (hasThanos) {
            ZaloUi.addGroup(list, context, vietnamese ? "Chế độ cho Fold" : "Fold mode", darkMode);
            String foldMasterLabel = vietnamese ? "Bật chế độ Fold" : "Enable Fold mode";
            View foldMasterRow = ZaloUi.toggleRow(list, context, foldMasterLabel, "grid_view",
                prefs.getBoolean(ZenPrefs.FOLD_MESSAGES, true), darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.FOLD_MESSAGES, checked).apply();
                    FoldMessages.syncPhoneLandscapeOrientation(context);
                    appearanceChanged[0] = true;
                });
            addRowNote(ZaloUi.rowTitle(foldMasterRow), foldMasterLabel, vietnamese
                ? "Công tắc tổng của chế độ 2 cột. Tắt để quay lại giao diện 1 cột như Zalo gốc; áp dụng khi đóng Cài đặt Zen."
                : "Master switch for the two-column layout. Turn it off to return to the original single-column Zalo; applies when Zen Settings closes.");
            String phoneFoldLabel = vietnamese ? "Bật chế độ Fold cho điện thoại thanh" : "Enable Fold mode for slab phones";
            View phoneFoldRow = ZaloUi.toggleRow(list, context, phoneFoldLabel, "grid_view",
                prefs.getBoolean(ZenPrefs.FOLD_LANDSCAPE_PHONE, false), darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.FOLD_LANDSCAPE_PHONE, checked).apply();
                    FoldMessages.syncPhoneLandscapeOrientation(context);
                    appearanceChanged[0] = true;
                });
            addRowNote(ZaloUi.rowTitle(phoneFoldRow), phoneFoldLabel, vietnamese
                ? "Khi bật, xoay ngang điện thoại sẽ cho phép Zalo xoay ngang và chuyển sang giao diện 2 cột kiểu máy gập. Dùng được cùng với Giao diện Kính lỏng."
                : "Allows Zalo to rotate to landscape and switch to two-column Fold layout. Compatible with Liquid Glass.");
        }

        // 3. Tin nhắn & Quyền riêng tư
        ZaloUi.addGroup(list, context, vietnamese ? "Tin nhắn & Quyền riêng tư" : "Messages & Privacy", darkMode);
        if ((features & FEATURE_ONLINE_STATUS) != 0) {
            LinearLayout onlineGroup = ZaloUi.linkedRows(list, context, darkMode);
            LinearLayout onlineModes = new LinearLayout(context);
            onlineModes.setOrientation(LinearLayout.VERTICAL);
            boolean onlineHidden = prefs.getBoolean(ZenPrefs.HIDE_ONLINE_STATUS, false);
            int currentMode = prefs.getInt(ZenPrefs.ONLINE_STATUS_MODE, 1);

            ZaloUi.toggleRow(onlineGroup, context, onlineLabel, "user_status",
                onlineHidden, darkMode, (button, checked) -> {
                if (prefs.getBoolean(ZenPrefs.HIDE_ONLINE_STATUS, false) == checked) return;
                boolean originalSharing = OnlineStatus.originalOnlineSharing();
                boolean hasSavedSharing = prefs.contains(ZenPrefs.SAVED_ONLINE_SHARING);
                boolean savedSharing = hasSavedSharing ? prefs.getBoolean(ZenPrefs.SAVED_ONLINE_SHARING, true) : originalSharing;
                prefs.edit().putBoolean(ZenPrefs.HIDE_ONLINE_STATUS, checked).apply();
                try {
                    if (checked) {
                        if (!hasSavedSharing) {
                            prefs.edit().putBoolean(ZenPrefs.SAVED_ONLINE_SHARING, originalSharing).apply();
                        }
                        OnlineStatus.applyOriginalOnlineSharing(false);
                    } else {
                        OnlineStatus.applyOriginalOnlineSharing(savedSharing);
                        prefs.edit().remove(ZenPrefs.SAVED_ONLINE_SHARING).apply();
                    }
                    OnlineStatus.publishOnlineState(103);
                    onlineModes.setVisibility(checked ? View.VISIBLE : View.GONE);
                } catch (LinkageError | RuntimeException failure) {
                    ZenLog.e(Patch.VIEW_ONLINE_STATUS_PRIVATELY, "ZenSettingsPage", "online status toggle failed, reverted", failure);
                    OnlineStatus.applyOriginalOnlineSharing(originalSharing);
                    prefs.edit().putBoolean(ZenPrefs.HIDE_ONLINE_STATUS, !checked).apply();
                    button.setChecked(!checked);
                    Toast.makeText(context, vietnamese ? "Không thể cập nhật trạng thái kết nối" :
                        "Unable to update connection status", Toast.LENGTH_SHORT).show();
                }
            });

            android.widget.CompoundButton[] mode1Sw = { null };
            android.widget.CompoundButton[] mode2Sw = { null };
            boolean[] syncingOnline = { false };
            String mode1Title = vietnamese ? "Lựa chọn 1 · Ẩn sâu (103 → 102)" : "Option 1 · Deep hide (103 → 102)";
            View mode1Row = ZaloUi.toggleRow(onlineModes, context, mode1Title, "hide",
                currentMode == 1, darkMode, (button, checked) -> {
                    if (syncingOnline[0]) return;
                    syncingOnline[0] = true;
                    prefs.edit().putInt(ZenPrefs.ONLINE_STATUS_MODE, checked ? 1 : 2).apply();
                    if (mode2Sw[0] != null) mode2Sw[0].setChecked(!checked);
                    try { OnlineStatus.publishOnlineState(103); } catch (LinkageError | RuntimeException ignored) {}
                    syncingOnline[0] = false;
                });
            mode1Sw[0] = findCompoundButton(mode1Row);
            addRowNote(ZaloUi.rowTitle(mode1Row), mode1Title, vietnamese
                ? "Ẩn kỹ tín hiệu trực tuyến gửi lên máy chủ (kiểu 2.0.47.2); trạng thái online của người khác có thể cập nhật chậm hơn nhẹ."
                : "Strongly masks outgoing online signal; peer online status may refresh slightly slower.");

            String mode2Title = vietnamese ? "Lựa chọn 2 · Ẩn tiêu chuẩn (Ổn định)" : "Option 2 · Standard hide (Stable)";
            View mode2Row = ZaloUi.toggleRow(onlineModes, context, mode2Title, "user_status",
                currentMode != 1, darkMode, (button, checked) -> {
                    if (syncingOnline[0]) return;
                    syncingOnline[0] = true;
                    prefs.edit().putInt(ZenPrefs.ONLINE_STATUS_MODE, checked ? 2 : 1).apply();
                    if (mode1Sw[0] != null) mode1Sw[0].setChecked(!checked);
                    try { OnlineStatus.publishOnlineState(103); } catch (LinkageError | RuntimeException ignored) {}
                    syncingOnline[0] = false;
                });
            mode2Sw[0] = findCompoundButton(mode2Row);
            addRowNote(ZaloUi.rowTitle(mode2Row), mode2Title, vietnamese
                ? "Tắt chia sẻ trạng thái hoạt động gốc nhưng giữ kết nối socket chuẩn để xem người khác online nhanh và ổn định."
                : "Turns off native online sharing while keeping standard socket sync for fast peer presence.");

            onlineModes.setVisibility(onlineHidden ? View.VISIBLE : View.GONE);
            onlineGroup.addView(onlineModes);
            onlineGroup.setVisibility(OnlineStatus.isOnlinePatchAvailable() ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_READ_RECEIPTS) != 0) {
            ZaloUi.toggleRow(list, context, readLabel, "read_message",
                prefs.getBoolean(ZenPrefs.HIDE_READ_RECEIPTS, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZenPrefs.HIDE_READ_RECEIPTS, checked).apply());
        }
        if ((features & FEATURE_DELIVERY_RECEIPTS) != 0) {
            ZaloUi.toggleRow(list, context, deliveryLabel, "check_circle",
                prefs.getBoolean(ZenPrefs.HIDE_DELIVERY_RECEIPTS, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZenPrefs.HIDE_DELIVERY_RECEIPTS, checked).apply());
        }
        if ((features & FEATURE_RECALLED_MESSAGES) != 0) {
            ZaloUi.toggleRow(list, context, recalledMessagesLabel, "recall",
                prefs.getBoolean(ZenPrefs.KEEP_RECALLED_MESSAGES, true), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.KEEP_RECALLED_MESSAGES, checked).apply();
                    ZenLog.i(Patch.KEEP_RECALLED_MESSAGES, "ZenSettingsPage", "setting keep_recalled_messages=" + checked);
                });
        }
        if ((features & FEATURE_TYPING) != 0) {
            ZaloUi.toggleRow(list, context, typingLabel, "more_horizontal",
                prefs.getBoolean(ZenPrefs.HIDE_TYPING, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZenPrefs.HIDE_TYPING, checked).apply());
        }
        if (hasMentionAll) {
            ZaloUi.toggleRow(list, context,
                vietnamese ? "Chặn @All trong nhóm đã tắt thông báo" : "Block @All in muted chats",
                "mentioned_message", app.template.extension.zalo.chat.MuteMentionAll.isEnabledGlobally(context),
                darkMode, (button, checked) -> app.template.extension.zalo.chat.MuteMentionAll.setEnabledGlobally(context, checked));
        }
        // Gói tiện ích mở rộng (1 công tắc tổng — chỉ hiện danh sách được hỗ trợ, không có công tắc lẻ)
        {
            LinearLayout extrasGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean extrasOn = prefs.getBoolean(ZenPrefs.EXTRA_UTILITIES_PACK, false);
            TextView extrasInfo = new TextView(context);
            extrasInfo.setText(vietnamese
                ? "Bao gồm các tiện ích được hỗ trợ:\n• Nút Đánh dấu đã xem nhanh\n• Đổi tên gợi nhớ nhanh ở tiêu đề chat\n• Bật biệt danh trong nhóm\n• Chống dội thông báo nhóm\n• Font chữ tùy chọn"
                : "Includes supported utilities:\n• Quick Mark as read button\n• Quick rename in chat header\n• Group nicknames\n• Notification cooldown\n• Custom font support");
            extrasInfo.setTextSize(13);
            extrasInfo.setTextColor(ZaloUi.secondaryText(darkMode));
            int pad = ZaloUi.px(context, 16);
            extrasInfo.setPaddingRelative(pad, ZaloUi.px(context, 8), pad, ZaloUi.px(context, 12));
            extrasInfo.setVisibility(extrasOn ? View.VISIBLE : View.GONE);

            ZaloUi.toggleRow(extrasGroup, context,
                vietnamese ? "Tiện ích mở rộng" : "Extra utilities pack", "star",
                extrasOn, darkMode, (button, checked) -> {
                    prefs.edit()
                        .putBoolean(ZenPrefs.EXTRA_UTILITIES_PACK, checked)
                        .putInt(ZenPrefs.NOTIFICATION_COOLDOWN_SEC, checked ? 10 : 0)
                        .apply();
                    extrasInfo.setVisibility(checked ? View.VISIBLE : View.GONE);
                });
            extrasGroup.addView(extrasInfo);
        }

        // 4. Giao diện
        ZaloUi.addGroup(list, context, vietnamese ? "Giao diện" : "Appearance", darkMode);
        if (hasThanos) {
            app.template.extension.zalo.messages.ChatWallpaper.addInlineOptions(list, context, darkMode, vietnamese);
        }
        if (hasAppIcon) {
            LinearLayout iconGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean iconOn = prefs.getBoolean(ZenPrefs.APP_ICON_ENABLED, false);
            View iconPickerRow = app.template.extension.zalo.appearance.AppIconPage.settingsRow(context, darkMode, vietnamese);
            iconPickerRow.setVisibility(iconOn ? View.VISIBLE : View.GONE);
            ZaloUi.toggleRow(iconGroup, context,
                vietnamese ? "Đổi biểu tượng ứng dụng" : "Change app icon", "star",
                iconOn, darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.APP_ICON_ENABLED, checked).apply();
                    iconPickerRow.setVisibility(checked ? View.VISIBLE : View.GONE);
                });
            iconGroup.addView(iconPickerRow);
        }
        // 4.3 Ẩn các thành phần của thanh Dock
        if ((features & FEATURE_ZELDRIS) != 0 || (features & FEATURE_DISCOVERY) != 0) {
            LinearLayout dockHideGroup = ZaloUi.linkedRows(list, context, darkMode);
            LinearLayout dockHideSub = new LinearLayout(context);
            dockHideSub.setOrientation(LinearLayout.VERTICAL);
            boolean zeldris = (features & FEATURE_ZELDRIS) != 0;
            boolean discoveryHidden = prefs.getBoolean(ZenPrefs.HIDE_DISCOVERY, false)
                || (zeldris && app.zeldrisho.zalo.extension.ZeldrisSettings.isDiscoveryHidden(context));
            boolean hideMaster = prefs.getBoolean(ZenPrefs.HIDE_DOCK_TABS_MASTER, discoveryHidden);

            ZaloUi.toggleRow(dockHideGroup, context,
                vietnamese ? "Ẩn thành phần thanh Dock" : "Hide Dock tabs", "grid_view",
                hideMaster, darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.HIDE_DOCK_TABS_MASTER, checked).apply();
                    dockHideSub.setVisibility(checked ? View.VISIBLE : View.GONE);
                    if (!checked) {
                        prefs.edit().putBoolean(ZenPrefs.HIDE_DISCOVERY, false).apply();
                        if (zeldris) {
                            app.zeldrisho.zalo.extension.ZeldrisSettings.setDiscoveryHidden(context, false);
                            context.getSharedPreferences("zeldris_patch_settings", Context.MODE_PRIVATE).edit()
                                .putBoolean("hide_timeline", false).putBoolean("hide_contacts", false).apply();
                        }
                        discoveryChanged[0] = true;
                    }
                });
            if ((features & FEATURE_DISCOVERY) != 0) {
                ZaloUi.toggleRow(dockHideSub, context, discoveryLabel, "grid_view", discoveryHidden, darkMode,
                    (button, checked) -> {
                        prefs.edit().putBoolean(ZenPrefs.HIDE_DISCOVERY, checked).apply();
                        if (zeldris) app.zeldrisho.zalo.extension.ZeldrisSettings.setDiscoveryHidden(context, checked);
                        discoveryChanged[0] = true;
                    });
            }
            if (zeldris) {
                app.zeldrisho.zalo.extension.ZeldrisSettingsContent.build(dockHideSub,
                    (features & FEATURE_DISCOVERY) != 0, true);
            }
            dockHideSub.setVisibility(hideMaster ? View.VISIBLE : View.GONE);
            dockHideGroup.addView(dockHideSub);
        }
        if (RestartPrompt.anyPending()) {
            list.addView(ZaloUi.banner(context,
                vietnamese ? "Một số thay đổi cần khởi động lại Zalo để áp dụng." : "Some changes need a Zalo restart to apply.",
                vietnamese ? "Khởi động lại" : "Restart", darkMode, () -> RestartPrompt.restart(context)));
        }

        // 5. Cuộc gọi
        if ((features & FEATURE_CALL_RECORDING) != 0 || (features & FEATURE_CALL_BACKGROUND) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Cuộc gọi" : "Calls", darkMode);
            if ((features & FEATURE_CALL_RECORDING) != 0) {
                LinearLayout recMasterGroup = ZaloUi.linkedRows(list, context, darkMode);
                boolean recOn = prefs.getBoolean(ZenPrefs.CALL_RECORDING, true);
                View recordings = ZaloUi.row(context, vietnamese ? "Bản ghi cuộc gọi" : "Call recordings",
                    ZaloUi.zdsIcon(context, "call", darkMode), true, darkMode, null);
                recordings.setOnClickListener(view -> showRecordingSettings(context, darkMode, vietnamese));
                LinearLayout recordingGroup = new LinearLayout(context);
                recordingGroup.setOrientation(LinearLayout.VERTICAL);
                recordingGroup.addView(recordings);
                LinearLayout inlineRecordings = new LinearLayout(context);
                inlineRecordings.setOrientation(LinearLayout.VERTICAL);
                inlineRecordings.setVisibility(View.GONE);
                addRecordingSettings(page, inlineRecordings, context, darkMode, vietnamese);
                recordingGroup.addView(inlineRecordings);
                recordingGroup.setTag("zen-call-settings");
                recordingGroup.setVisibility(recOn ? View.VISIBLE : View.GONE);

                ZaloUi.toggleRow(recMasterGroup, context,
                    vietnamese ? "Ghi âm cuộc gọi" : "Call recording", "call",
                    recOn, darkMode, (button, checked) -> {
                        prefs.edit().putBoolean(ZenPrefs.CALL_RECORDING, checked).apply();
                        recordingGroup.setVisibility(checked ? View.VISIBLE : View.GONE);
                    });
                recMasterGroup.addView(recordingGroup);

                String bubblePlayLabel = vietnamese ? "Nút phát nhanh trên bong bóng cuộc gọi" : "Quick play button on call bubbles";
                View bubblePlayRow = ZaloUi.toggleRow(list, context, bubblePlayLabel, "speaker",
                    prefs.getBoolean(ZenPrefs.CALL_BUBBLE_PLAY_BUTTON, true), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(ZenPrefs.CALL_BUBBLE_PLAY_BUTTON, checked).apply());
                addRowNote(ZaloUi.rowTitle(bubblePlayRow), bubblePlayLabel, vietnamese
                    ? "Hiện nút ▶ nghe lại bản ghi âm ngay trên bong bóng cuộc gọi trong khung chat."
                    : "Show inline ▶ playback button on call bubbles inside chats.");
            }
            if ((features & FEATURE_CALL_BACKGROUND) != 0) {
                String callBackgroundLabel = vietnamese ? "Nền đen tuyền cho màn hình cuộc gọi" : "True-black call screen";
                View callBackground = ZaloUi.toggleRow(list, context, callBackgroundLabel, "call",
                    prefs.getBoolean(ZenPrefs.TRUE_BLACK_CALL_SCREEN, false), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(ZenPrefs.TRUE_BLACK_CALL_SCREEN, checked).apply());
                addRowNote(ZaloUi.rowTitle(callBackground), callBackgroundLabel, vietnamese
                    ? "Chỉ áp dụng khi dùng giao diện tối (AMOLED)." : "Dark theme only.");
            }
        }

        // 6. Âm thanh (Thay nhạc chuông tin nhắn, cuộc gọi)
        if ((features & FEATURE_CUSTOM_SOUNDS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Âm thanh" : "Sounds", darkMode);
            LinearLayout soundGroup = ZaloUi.linkedRows(list, context, darkMode);
            LinearLayout soundSub = new LinearLayout(context);
            soundSub.setOrientation(LinearLayout.VERTICAL);
            boolean hasAnySound = CustomSounds.isSelected(context, CustomSounds.NOTIFICATION)
                || CustomSounds.isSelected(context, CustomSounds.RINGTONE);
            boolean soundsOn = prefs.getBoolean(ZenPrefs.CUSTOM_SOUNDS_ENABLED, hasAnySound);
            ZaloUi.toggleRow(soundGroup, context,
                vietnamese ? "Thay nhạc chuông tin nhắn & cuộc gọi" : "Custom message & call sounds", "speaker",
                soundsOn, darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.CUSTOM_SOUNDS_ENABLED, checked).apply();
                    soundSub.setVisibility(checked ? View.VISIBLE : View.GONE);
                });
            addSoundRows(soundSub, context, CustomSounds.NOTIFICATION, "notif",
                vietnamese ? "Âm báo tin nhắn" : "Notification sound", darkMode, vietnamese);
            addSoundRows(soundSub, context, CustomSounds.RINGTONE, "call",
                vietnamese ? "Nhạc chuông cuộc gọi" : "Incoming-call ringtone", darkMode, vietnamese);
            soundSub.setVisibility(soundsOn ? View.VISIBLE : View.GONE);
            soundGroup.addView(soundSub);
        }

        // 7. Cập nhật & Gỡ lỗi (lấy của bản nội bộ)
        ZaloUi.addGroup(list, context, vietnamese ? "Cập nhật & Gỡ lỗi" : "Updates & Debugging", darkMode);
        app.template.extension.zalo.update.ZenUpdatePanel.addTo(list, context, darkMode, vietnamese);
        if ((features & FEATURE_BUG_LOG) != 0 && ZenLog.isAvailable()) {
            addBugLogRows(list, context, darkMode, vietnamese);
        }
        ZaloUi.trimGroupDividers(list);

        addSettingsHeaderAvatar(list, context);
        ViewGroup settingsScreen = (ViewGroup) ((ViewGroup) list.getParent()).getParent();
        app.template.extension.zalo.update.ZenUpdateNotice.attachBell(
            (LinearLayout) settingsScreen.getChildAt(0), context, darkMode, vietnamese);
        applyMessagesTypeface(settingsScreen);
        configureSettingsLayout(page, list, context, darkMode, vietnamese, support,
            pendingThanosSnapshot, reopenFromZaloSettings);
        android.view.Window window = page.getWindow();
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(android.graphics.Color.TRANSPARENT);
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        if (android.os.Build.VERSION.SDK_INT >= 29) window.setStatusBarContrastEnforced(false);
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.getDecorView().setSystemUiVisibility(window.getDecorView().getSystemUiVisibility()
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        window.setWindowAnimations(0);
        page.show();
    }

    private static void addAvatarSettings(LinearLayout list, Context context, boolean dark, boolean vietnamese,
            SharedPreferences prefs, boolean[] changed) {
        LinearLayout locations = new LinearLayout(context);
        locations.setOrientation(LinearLayout.VERTICAL);
        LinearLayout sources = new LinearLayout(context);
        sources.setOrientation(LinearLayout.VERTICAL);
        ZaloUi.toggleRow(list, context, vietnamese ? "Avatar tùy chỉnh" : "Custom avatar", "user_status",
            prefs.getBoolean(ZenPrefs.CUSTOM_AVATAR, true), dark, (button, enabled) -> {
                prefs.edit().putBoolean(ZenPrefs.CUSTOM_AVATAR, enabled).apply();
                locations.setVisibility(enabled ? View.VISIBLE : View.GONE);
                changed[0] = true;
            });
        list.addView(locations);
        locations.setVisibility(prefs.getBoolean(ZenPrefs.CUSTOM_AVATAR, true) ? View.VISIBLE : View.GONE);
        ZaloUi.toggleRow(locations, context, vietnamese ? "Avatar trên thanh tiêu đề" : "Conversation header avatar",
            "chat", prefs.getBoolean(ZenPrefs.CHAT_HEADER_AVATAR, true), dark, (button, enabled) -> {
                prefs.edit().putBoolean(ZenPrefs.CHAT_HEADER_AVATAR, enabled).apply();
                changed[0] = true;
            });
        ZaloUi.toggleRow(locations, context, vietnamese ? "Avatar ngoài màn hình chat" : "Messages tab avatar",
            "user_status", prefs.getBoolean(ZenPrefs.MESSAGES_AVATAR, true), dark, (button, enabled) -> {
                prefs.edit().putBoolean(ZenPrefs.MESSAGES_AVATAR, enabled).apply();
                sources.setVisibility(enabled ? View.VISIBLE : View.GONE);
                changed[0] = true;
            });
        locations.addView(sources);
        sources.setVisibility(prefs.getBoolean(ZenPrefs.MESSAGES_AVATAR, true) ? View.VISIBLE : View.GONE);
        sources.setBackgroundColor(ZaloUi.surface(context, dark));
        android.widget.RadioGroup source = new android.widget.RadioGroup(context);
        float density = context.getResources().getDisplayMetrics().density;

        android.widget.RadioButton original = new android.widget.RadioButton(context);
        original.setId(View.generateViewId());
        original.setText(vietnamese ? "Dùng avatar gốc" : "Use original avatar");
        android.widget.RadioButton gif = new android.widget.RadioButton(context);
        gif.setId(View.generateViewId());
        gif.setText(vietnamese ? "Dùng ảnh GIF" : "Use GIF");
        for (android.widget.RadioButton option : new android.widget.RadioButton[]{original, gif}) {
            option.setTextColor(dark ? 0xFFF1F4FA : 0xFF192532);
            android.graphics.drawable.Drawable indicator = option.getButtonDrawable();
            option.setButtonDrawable((android.graphics.drawable.Drawable) null);
            if (indicator != null) {
                indicator = indicator.mutate();
                indicator.setTintList(new android.content.res.ColorStateList(
                    new int[][] { { android.R.attr.state_checked }, {} },
                    new int[] { ZaloUi.accentColor(dark), ZaloUi.secondaryText(dark) }));
            }
            option.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, indicator, null);
            option.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            option.setPaddingRelative(Math.round(58 * density), 0, Math.round(16 * density), 0);
            source.addView(option, new android.widget.RadioGroup.LayoutParams(-1, -2));
        }
        sources.addView(source);
        View picker = ZaloUi.row(context, vietnamese ? "Chọn ảnh GIF" : "Choose GIF",
            ZaloUi.zdsIcon(context, "user_status", dark), true, dark, null);
        sources.addView(picker);
        picker.setOnClickListener(view -> app.template.extension.zalo.navigation.HeaderAvatarGif.showOptions(view, () -> {}));
        boolean useGif = prefs.getBoolean(ZenPrefs.MESSAGES_AVATAR_GIF, true);
        picker.setVisibility(useGif ? View.VISIBLE : View.GONE);
        source.check(useGif ? gif.getId() : original.getId());
        source.setOnCheckedChangeListener((group, selected) -> {
            boolean animated = selected == gif.getId();
            prefs.edit().putBoolean(ZenPrefs.MESSAGES_AVATAR_GIF, animated).apply();
            picker.setVisibility(animated ? View.VISIBLE : View.GONE);
        });
    }

    private static void addSettingsHeaderAvatar(LinearLayout list, Context context) {
        ViewGroup scroll = (ViewGroup) list.getParent();
        LinearLayout screen = (LinearLayout) scroll.getParent();
        LinearLayout bar = (LinearLayout) screen.getChildAt(0);
        View title = bar.getChildAt(1);
        float density = context.getResources().getDisplayMetrics().density;
        int edge = Math.round(MessageProfileHeader.AVATAR_SIZE_DP * density);
        View avatar = app.template.extension.zalo.navigation.HeaderAvatarGif.createSettingsAvatar(context, edge);
        if (title instanceof TextView heading) {
            heading.setTextSize(MessageProfileHeader.TITLE_SIZE_SP);
            heading.setTypeface(MessageProfileHeader.titleTypeface(context));
            heading.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            heading.setIncludeFontPadding(false);
        }
        TextView versionLabel = new TextView(context);
        versionLabel.setText("Zen " + ZenLog.bundleVersion());
        versionLabel.setTextColor(0x99FFFFFF);
        versionLabel.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 11.5f);
        versionLabel.setGravity(android.view.Gravity.START);
        versionLabel.setSingleLine(true);
        versionLabel.setEllipsize(android.text.TextUtils.TruncateAt.END);
        versionLabel.setIncludeFontPadding(false);
        LinearLayout titleStack = new LinearLayout(context);
        titleStack.setOrientation(LinearLayout.VERTICAL);
        titleStack.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
        ViewGroup.LayoutParams original = title.getLayoutParams();
        bar.removeViewAt(1);
        titleStack.addView(title, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(-1, -2);
        vLp.topMargin = Math.round(1 * density);
        titleStack.addView(versionLabel, vLp);
        if (avatar == null) {
            bar.addView(titleStack, 1, original);
            return;
        }
        app.template.extension.zalo.navigation.HeaderAvatarGif.enableSettingsAvatarPicker(avatar);
        LinearLayout identity = new LinearLayout(context);
        identity.setGravity(android.view.Gravity.CENTER_VERTICAL);
        identity.setPaddingRelative(Math.round(MessageProfileHeader.AVATAR_START_DP * density), 0, 0, 0);
        identity.addView(avatar, new LinearLayout.LayoutParams(edge, edge));
        LinearLayout.LayoutParams label = new LinearLayout.LayoutParams(0, -1, 1);
        label.setMarginStart(Math.round(MessageProfileHeader.TITLE_GAP_DP * density));
        identity.addView(titleStack, label);
        bar.addView(identity, 1, original);
        var host = ZaloEnv.activityOf(context);
        if (host == null) return;
        int[] expected = new int[2];
        int[] actual = new int[2];
        // [Antigravity 2026-12-06] Cache reference view & detach avatar alignment PreDrawListener on window detach
        java.lang.ref.WeakReference<View>[] cachedRef = new java.lang.ref.WeakReference[]{new java.lang.ref.WeakReference<>(null)};
        android.view.ViewTreeObserver.OnPreDrawListener alignAvatar = () -> {
            View reference = cachedRef[0].get();
            if (reference == null || !reference.isAttachedToWindow()) {
                reference = host.getWindow().getDecorView().findViewWithTag("zen_message_header_avatar");
                cachedRef[0] = new java.lang.ref.WeakReference<>(reference);
            }
            if (reference == null || !reference.isShown() || reference.getWidth() == 0 || avatar.getWidth() == 0) {
                return true;
            }
            reference.getLocationOnScreen(expected);
            avatar.getLocationOnScreen(actual);
            float dx = expected[0] + reference.getWidth() / 2f - actual[0] - avatar.getWidth() / 2f;
            float dy = expected[1] + reference.getHeight() / 2f - actual[1] - avatar.getHeight() / 2f;
            if (Math.abs(dx) >= 1f) identity.setTranslationX(identity.getTranslationX() + dx);
            if (Math.abs(dy) >= 1f) identity.setTranslationY(identity.getTranslationY() + dy);
            return true;
        };
        avatar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(alignAvatar);
            }
            @Override public void onViewDetachedFromWindow(View view) {
                android.view.ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(alignAvatar);
            }
        });
        if (avatar.isAttachedToWindow()) avatar.getViewTreeObserver().addOnPreDrawListener(alignAvatar);
    }

    private static android.widget.CompoundButton findSettingsSwitch(View row) {
        ViewGroup content = (ViewGroup) ((ViewGroup) row).getChildAt(0);
        return (android.widget.CompoundButton) content.getChildAt(content.getChildCount() - 1);
    }

    private static void applyMessagesTypeface(View view) {
        if (view instanceof TextView) {
            TextView label = (TextView) view;
            android.graphics.Typeface before = label.getTypeface();
            android.graphics.Typeface after = CustomFont.forMessageModule(view.getContext(), before);
            if (after != before) label.setTypeface(after);
        } else if (view instanceof ViewGroup) {
            ViewGroup children = (ViewGroup) view;
            for (int i = 0; i < children.getChildCount(); i++) applyMessagesTypeface(children.getChildAt(i));
        }
    }

    private static void configureSettingsLayout(Dialog page, LinearLayout list, Context context, boolean dark,
            boolean vietnamese, View support, android.graphics.Bitmap[] pendingThanosSnapshot,
            java.util.function.Consumer<android.graphics.Bitmap> reopenFromZaloSettings) {
        android.widget.ScrollView scroll = (android.widget.ScrollView) list.getParent();
        LinearLayout screen = (LinearLayout) scroll.getParent();
        LinearLayout bar = (LinearLayout) screen.getChildAt(0);
        View back = bar.getChildAt(0);
        View title = bar.getChildAt(1);
        float density = context.getResources().getDisplayMetrics().density;
        int inset = Math.round(16 * density);
        int headerHeight = FoldMessages.settingsHeaderHeight(context);
        int menuRowHeight = Math.round(56 * density);
        int initialBarColor = app.template.extension.zalo.navigation.ZenLiquidGlass.isActive(context)
            ? ZaloUi.surface(context, dark)
            : ZaloUi.foldHeaderColor(context, dark);
        FoldMessages.Pane body = new FoldMessages.Pane(context);
        body.setDrawsOwnColumnShadow(false);
        var columnShadow = FoldMessages.createColumnShadow();
        screen.getOverlay().add(columnShadow);
        View headerSpacer = new View(context);
        headerSpacer.setBackgroundColor(initialBarColor);
        headerSpacer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (app.template.extension.zalo.navigation.ZenLiquidGlass.isActive(context)) {
            screen.setBackgroundColor(ZaloUi.surface(context, dark));
            app.template.extension.zalo.navigation.ZenLiquidGlass.applyTopGradientBackground(headerSpacer, dark);
            app.template.extension.zalo.navigation.ZenLiquidGlass.styleGlassHeaderBar(bar, dark);
        }
        int headerSpacerHeight = 0;
        screen.removeView(scroll);
        screen.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout sidebar = new LinearLayout(context);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setBackgroundColor(ZaloUi.surface(context, dark));
        DialogDock[] swipeDock = new DialogDock[1];
        var menuStack = new android.widget.FrameLayout(context);
        var movingMenu = new LinearLayout(context);
        movingMenu.setOrientation(LinearLayout.VERTICAL);
        int menuColor = ZaloUi.surface(context, dark);
        movingMenu.setBackgroundColor(menuColor);
        var preview = new android.widget.ImageView(context);
        preview.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
        preview.setBackgroundColor(menuColor);
        preview.setVisibility(View.INVISIBLE);
        menuStack.addView(preview, new android.widget.FrameLayout.LayoutParams(-1, -1));
        var reveal = new app.template.extension.zalo.messages.FoldReveal(preview);
        android.widget.ScrollView menu = new android.widget.ScrollView(context) {
            private final int slop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
            private float downX;
            private float downY;
            private boolean candidate;
            private boolean dragging;
            private boolean settling;

            @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
                if (settling) return true;
                int action = event.getActionMasked();
                float distance = downX - event.getRawX();
                if (action == android.view.MotionEvent.ACTION_DOWN) {
                    downX = event.getRawX();
                    downY = event.getRawY();
                    candidate = swipeDock[0] != null && getWidth() > 0;
                } else if (action == android.view.MotionEvent.ACTION_MOVE && candidate) {
                    float vertical = Math.abs(event.getRawY() - downY);
                    if (!dragging && distance > slop && distance > vertical * 1.35f) {
                        var cancel = android.view.MotionEvent.obtain(event);
                        cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(cancel);
                        cancel.recycle();
                        View underlying = swipeDock[0].messagesUnderlay();
                        if (underlying != null && underlying.getWidth() > 0 && underlying.getHeight() > 0
                                && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                            int width = menuStack.getWidth();
                            int height = menuStack.getHeight();
                            float scale = Math.min(1f, 720f / Math.max(width, height));
                            var bitmap = android.graphics.Bitmap.createBitmap(
                                Math.max(1, Math.round(width * scale)),
                                Math.max(1, Math.round(height * scale)),
                                android.graphics.Bitmap.Config.ARGB_8888);
                            var canvas = new android.graphics.Canvas(bitmap);
                            canvas.drawColor(menuColor);
                            float cover = Math.max(width / (float) underlying.getWidth(),
                                height / (float) underlying.getHeight());
                            canvas.scale(scale * cover, scale * cover);
                            try {
                                underlying.draw(canvas);
                                preview.setImageBitmap(bitmap);
                            } catch (RuntimeException unsupportedDrawing) {
                                bitmap.recycle();
                            }
                        }
                        preview.setVisibility(View.VISIBLE);
                        dragging = true;
                    } else if (!dragging && (vertical > slop || distance < -slop)) {
                        candidate = false;
                    }
                    if (dragging) {
                        move(distance);
                        return true;
                    }
                } else if (action == android.view.MotionEvent.ACTION_UP
                        || action == android.view.MotionEvent.ACTION_CANCEL
                        || action == android.view.MotionEvent.ACTION_POINTER_DOWN) {
                    candidate = false;
                    if (dragging) {
                        boolean commit = action == android.view.MotionEvent.ACTION_UP
                            && distance >= Math.max(4 * slop, getWidth() * .20f);
                        finish(commit);
                        return true;
                    }
                }
                return super.dispatchTouchEvent(event);
            }

            private void move(float distance) {
                float offset = Math.max(0f, Math.min(getWidth(), distance));
                movingMenu.setTranslationX(-offset);
                reveal.update(offset / Math.max(1, getWidth()));
            }

            private void finish(boolean commit) {
                dragging = false;
                settling = true;
                var settle = android.animation.ValueAnimator.ofFloat(-movingMenu.getTranslationX(),
                    commit ? getWidth() : 0f);
                settle.setDuration(commit ? 160 : 150);
                settle.setInterpolator(new android.view.animation.DecelerateInterpolator());
                settle.addUpdateListener(frame -> move((Float) frame.getAnimatedValue()));
                settle.addListener(new android.animation.AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(android.animation.Animator animation) {
                        if (commit && isAttachedToWindow()) swipeDock[0].swipeToMessages(true);
                        movingMenu.setTranslationX(0f);
                        reveal.clear();
                        preview.setImageDrawable(null);
                        preview.setVisibility(View.INVISIBLE);
                        settling = false;
                    }
                });
                settle.start();
            }
        };
        LinearLayout categories = new LinearLayout(context);
        categories.setOrientation(LinearLayout.VERTICAL);
        menu.setBackgroundColor(menuColor);
        menu.addView(categories);
        movingMenu.addView(menu, new LinearLayout.LayoutParams(-1, 0, 1));
        menuStack.addView(movingMenu, new android.widget.FrameLayout.LayoutParams(-1, -1));
        sidebar.addView(menuStack, new LinearLayout.LayoutParams(-1, 0, 1));
        View zaloSettings = ZaloUi.row(context, vietnamese ? "Cài đặt Zalo" : "Zalo Settings",
            ZaloUi.gearIcon(context), true, dark, null);
        categories.addView(zaloSettings);
        ZaloUi.setRowDividerStart(zaloSettings, -1);
        zaloSettings.setClickable(true);
        zaloSettings.setFocusable(true);
        zaloSettings.setOnClickListener(view -> {
            if (FoldMessages.openSettingsInList(page::dismiss, reopenFromZaloSettings)) return;
            try {
                Activity host = ZaloEnv.activityOf(context);
                ClassLoader loader = host != null ? host.getClassLoader() : context.getClassLoader();
                if (openNativeZaloSettings(loader)) {
                    page.dismiss();
                    return;
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                android.util.Log.w("ZenSettingsPage", "Could not open Zalo settings", failure);
            }
            page.dismiss();
        });
        addWideZaloDock(page, sidebar, context);
        View settingsDock = sidebar.getChildAt(sidebar.getChildCount() - 1);
        if (settingsDock instanceof DialogDock dock) swipeDock[0] = dock;
        body.addView(sidebar, new LinearLayout.LayoutParams(0, -1));
        View divider = new View(context);
        divider.setBackgroundColor(ZaloUi.divider(context, dark));
        body.addView(divider, new LinearLayout.LayoutParams(1, -1));
        LinearLayout detail = new LinearLayout(context);
        detail.setOrientation(LinearLayout.VERTICAL);
        detail.setBackgroundColor(initialBarColor);
        scroll.setBackgroundColor(ZaloUi.surface(context, dark));
        android.widget.ImageView detailBack = new android.widget.ImageView(context);
        int detailBackIcon = context.getResources().getIdentifier(
            "zds_ic_arrow_left_line_24", "drawable", context.getPackageName());
        if (detailBackIcon != 0) detailBack.setImageResource(detailBackIcon);
        detailBack.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
        detailBack.setScaleType(android.widget.ImageView.ScaleType.CENTER);
        detailBack.setPadding(inset, 0, inset, 0);
        detailBack.setContentDescription("Back");
        detailBack.setVisibility(View.GONE);
        TextView detailTitle = new TextView(context);
        detailTitle.setTextColor(0xFFFFFFFF);
        detailTitle.setTextSize(16);
        detailTitle.setTypeface(MessageProfileHeader.titleTypeface(context));
        detailTitle.setGravity(android.view.Gravity.CENTER_VERTICAL);
        detailTitle.setPaddingRelative(inset, 0, inset, 0);
        detailTitle.setBackgroundColor(initialBarColor);
        detailTitle.setVisibility(View.GONE);
        LinearLayout detailHeader = new LinearLayout(context);
        detailHeader.setGravity(android.view.Gravity.CENTER_VERTICAL);
        detailHeader.setBackgroundColor(initialBarColor);
        detailHeader.addView(detailBack, new LinearLayout.LayoutParams(Math.round(56 * density), -1));
        detailHeader.addView(detailTitle, new LinearLayout.LayoutParams(0, -1, 1));
        View thanosControls = list.findViewWithTag("zen-thanos-controls");
        detailHeader.setVisibility(View.GONE);
        detail.addView(detailHeader, new LinearLayout.LayoutParams(-1, headerHeight));
        View detailHeaderSpacer = new View(context);
        detailHeaderSpacer.setBackgroundColor(initialBarColor);
        detailHeaderSpacer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        detailHeaderSpacer.setVisibility(View.GONE);
        detail.addView(detailHeaderSpacer, new LinearLayout.LayoutParams(-1, headerSpacerHeight));
        detail.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        android.widget.FrameLayout emptyDetail = new android.widget.FrameLayout(context);
        emptyDetail.setBackgroundColor(ZaloUi.surface(context, dark));
        boolean[] wide = {false};
        int[] currentGroup = {-1};
        Runnable[] clearSelection = new Runnable[1];
        Runnable[] syncBack = {() -> {}};
        var rightColumn = app.template.extension.zalo.messages.FoldReturnSwipe.detail(detail, emptyDetail,
            () -> wide[0] && currentGroup[0] >= 0, () -> clearSelection[0].run());
        body.addView(rightColumn, new LinearLayout.LayoutParams(0, -1, 1));

        java.util.List<View> rows = new java.util.ArrayList<>();
        java.util.List<Integer> groups = new java.util.ArrayList<>();
        java.util.List<Integer> visibility = new java.util.ArrayList<>();
        java.util.List<android.widget.Button> buttons = new java.util.ArrayList<>();
        java.util.function.IntConsumer select = group -> {
            int previousGroup = currentGroup[0];
            for (int i = 0; i < rows.size(); i++) {
                rows.get(i).setVisibility(groups.get(i) == group ? visibility.get(i) : View.GONE);
            }
            for (int i = 0; i < buttons.size(); i++) {
                buttons.get(i).setSelected(i == group);
                android.widget.Button button = buttons.get(i);
                button.setTypeface(CustomFont.forMessageModule(context, android.graphics.Typeface.create(
                    android.graphics.Typeface.SANS_SERIF, i == group
                        ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL)));
                button.setBackgroundColor(i == group ? (dark ? 0x14FFFFFF : 0x0D0068FF) : android.graphics.Color.TRANSPARENT);
            }
            if (support != null) {
                boolean supportSelected = group >= 0 && group == buttons.size() - 1
                    && "Mời Zen một ly cà phê".contentEquals(buttons.get(group).getText());
                support.setSelected(supportSelected);
                support.setBackgroundColor(supportSelected
                    ? (dark ? 0x14FFFFFF : 0x0D0068FF) : ZaloUi.surface(context, dark));
            }
            boolean hasSelection = group >= 0;
            sidebar.setVisibility(wide[0] || !hasSelection ? View.VISIBLE : View.GONE);
            rightColumn.setVisibility(wide[0] || hasSelection ? View.VISIBLE : View.GONE);
            detailBack.setVisibility(!wide[0] && hasSelection ? View.VISIBLE : View.GONE);
            detailTitle.setPaddingRelative(!wide[0] && hasSelection ? 0 : inset, 0, inset, 0);
            detailTitle.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
            detailHeader.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
            detailHeaderSpacer.setVisibility(hasSelection && wide[0] ? View.VISIBLE : View.GONE);
            if (thanosControls != null) {
                int effectIndex = rows.indexOf(thanosControls);
                boolean selectedEffect = hasSelection && effectIndex >= 0 && groups.get(effectIndex) == group;
                if (selectedEffect) thanosControls.setVisibility(View.VISIBLE);
            }
            scroll.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
            if (hasSelection) detailTitle.setText(buttons.get(group).getText());
            rightColumn.setDetailVisible(hasSelection);
            if (hasSelection && previousGroup != group) {
                app.template.extension.zalo.messages.FoldReturnSwipe.slideIn(detail);
            } else if (!wide[0] && !hasSelection && previousGroup >= 0) {
                app.template.extension.zalo.messages.FoldReturnSwipe.slideInFromLeft(sidebar);
            }
            currentGroup[0] = group;
            scroll.scrollTo(0, 0);
            syncBack[0].run();
        };
        clearSelection[0] = () -> {
            int leaving = currentGroup[0];
            select.accept(-1);
            if (leaving >= 0 && leaving < buttons.size()) {
                CharSequence label = buttons.get(leaving).getText();
                boolean wasGlass = label != null
                    && (label.toString().startsWith("Giao diện Kính lỏng") || label.toString().startsWith("Liquid Glass"));
                if (wasGlass && (RestartPrompt.isPending(ZenPrefs.LIQUID_GLASS_NAV)
                        || RestartPrompt.isPending(ZenPrefs.LIQUID_GLASS_DOCK)
                        || RestartPrompt.isPending(ZenPrefs.LIQUID_GLASS_MESSAGES)
                        || RestartPrompt.isPending(ZenPrefs.LIQUID_GLASS_CHAT))) {
                    RestartPrompt.ask(context, dark, () -> {});
                }
            }
        };
        if (settingsDock instanceof DialogDock dock) {
            Activity host = ZaloEnv.activityOf(context);
            dock.setBeforeNativeTab(navigate -> {
                if (!wide[0] || currentGroup[0] < 0 || host == null
                        || !(host.getWindow().getDecorView() instanceof ViewGroup overlayHost)) return false;
                detail.clearAnimation();
                if (true) return false;
                if (!ThanosEffect.animateSurfaceOn(detail, overlayHost, 1f, () -> {})) return false;
                navigate.run();
                return true;
            });
        }
        int group = -1;
        for (int i = 0; i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            boolean heading = "zen-section-title".equals(row.getTag());
            if (heading) {
                group++;
                int index = group;
                android.widget.Button button = new android.widget.Button(context, null, android.R.attr.borderlessButtonStyle);
                button.setAllCaps(false);
                button.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                button.setTextColor(ZaloUi.primaryText(context, dark));
                TextView sectionTitle = (TextView) row;
                button.setTextSize(16);
                button.setTypeface(CustomFont.forMessageModule(context, android.graphics.Typeface.SANS_SERIF));
                button.setPaddingRelative(inset, 0, inset, 0);
                button.setSingleLine(true);
                button.setEllipsize(android.text.TextUtils.TruncateAt.END);
                String section = sectionTitle.getText().toString();
                if ("Giao diện Kính lỏng".equals(section) || "Liquid Glass".equals(section)) {
                    android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(section);
                    sb.append("  Beta");
                    int start = section.length() + 2;
                    sb.setSpan(new android.text.style.ForegroundColorSpan(0xFFE53935), start, sb.length(), 0);
                    sb.setSpan(new android.text.style.RelativeSizeSpan(0.78f), start, sb.length(), 0);
                    sb.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), start, sb.length(), 0);
                    button.setText(sb);
                } else if ("Chế độ cho Fold".equals(section) || "Fold mode".equals(section)) {
                    android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(section);
                    sb.append("  Beta");
                    int start = section.length() + 2;
                    sb.setSpan(new android.text.style.ForegroundColorSpan(0xFF0068FF), start, sb.length(), 0);
                    sb.setSpan(new android.text.style.RelativeSizeSpan(0.78f), start, sb.length(), 0);
                    sb.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), start, sb.length(), 0);
                    button.setText(sb);
                } else {
                    button.setText(section);
                }
                android.graphics.drawable.Drawable icon = ZaloUi.zdsIcon(context, sidebarIcon(section), dark);
                if (icon != null) {
                    int iconSize = Math.round(24 * density);
                    icon.setBounds(0, 0, iconSize, iconSize);
                    button.setCompoundDrawablesRelative(icon, null, null, null);
                    button.setCompoundDrawablePadding(Math.round(12 * density));
                }
                button.setOnClickListener(view -> select.accept(index));
                buttons.add(button);
                categories.addView(button, new LinearLayout.LayoutParams(-1, menuRowHeight));
            }
            rows.add(row);
            groups.add("zen-section-divider".equals(row.getTag()) ? group + 1 : group);
            visibility.add(row.getVisibility());
        }
        if (support != null) {
            View supportDetails = ZenSupport.buildContent(context, dark, page::dismiss);
            if (supportDetails != null) {
                int supportGroup = buttons.size();
                android.widget.Button label = new android.widget.Button(context);
                label.setText("Mời Zen một ly cà phê");
                buttons.add(label);
                supportDetails.setTag("zen-support-details");
                rows.add(supportDetails);
                groups.add(supportGroup);
                visibility.add(View.VISIBLE);
                supportDetails.setVisibility(View.GONE);
                list.addView(supportDetails);
                support.setOnClickListener(view -> {
                    select.accept(supportGroup);

                });
            }
        }
        java.util.Map<String, String> notes = vietnamese
            ? java.util.Map.of(

                "Chặn @All trong nhóm đã tắt thông báo", "Ẩn thông báo @All từ các nhóm đã tắt thông báo.",
                "Thanh tab tùy chỉnh", "Bật tab phân loại, màu nhãn và cử chỉ chuyển tab của Zen.",
                "Viền avatar", "Tùy chỉnh vị trí và màu viền sao băng.")
            : java.util.Map.of(

                "Block @All in muted chats", "Hide @All alerts from muted chats.",
                "Custom tab bar", "Enable Zen categories, label colors, and tab gestures.",
                "Avatar borders", "Choose where avatar borders appear and change their color.");
        notes = new java.util.HashMap<>(notes);
        if (vietnamese) {
            notes.put("Xem tất cả bản ghi", "Mở thư viện để nghe, tìm, lọc hoặc chia sẻ bản ghi.");
            notes.put("Gọi thoại", "Áp dụng cho cuộc gọi thoại.");
            notes.put("Gọi video", "Áp dụng cho cuộc gọi video.");
            notes.put("Ghi âm cuộc gọi", "Bật để chọn cách ghi cho từng loại cuộc gọi.");
            notes.put("Ẩn trạng thái hoạt động", "Ẩn trạng thái trực tuyến của tài khoản.");
            notes.put("Ẩn trạng thái đang nhập", "Ẩn chỉ báo đang nhập trong hội thoại.");
            notes.put("Ẩn trạng thái đã xem", "Ẩn xác nhận đã đọc tin nhắn.");
            notes.put("Ẩn trạng thái đã nhận", "Ẩn xác nhận đã nhận tin nhắn.");
            notes.put("Hiện nút Đánh dấu đã xem", "Cho phép đánh dấu đã xem từ thông báo.");
            notes.put("Giữ tin nhắn đã thu hồi", "Giữ nội dung nhận được sau khi bật.");
            notes.put("Âm báo tin nhắn", "Chọn âm thanh cho tin nhắn đến.");
            notes.put("Nhạc chuông cuộc gọi", "Chọn nhạc chuông cho cuộc gọi đến.");
        } else {
            notes.put("View all recordings", "Open the library to play, search, filter, or share recordings.");
            notes.put("Call recording", "Choose how recording works for each call type.");
            notes.put("Notification sound", "Choose the sound for incoming messages.");
            notes.put("Incoming-call ringtone", "Choose the ringtone for incoming calls.");
        }
        java.util.Map<String, String> descriptions = notes;
        java.util.Map<TextView, CharSequence> originalLabels = new java.util.LinkedHashMap<>();
        for (View row : rows) {
            collectWideNotes(row, notes, originalLabels);
        }
        ViewGroup.LayoutParams originalBarParams = bar.getLayoutParams();
        android.graphics.drawable.Drawable originalBarBackground = bar.getBackground();
        android.graphics.drawable.Drawable originalScreenBackground = screen.getBackground();

        boolean[] initialized = {false};
        java.util.function.Consumer<Boolean> layout = expanded -> {
            if (initialized[0] && wide[0] == expanded) return;
            initialized[0] = true;
            divider.setVisibility(expanded ? View.VISIBLE : View.GONE);
            back.setVisibility(View.GONE);
            if (settingsDock instanceof DialogDock && settingsDock.getParent() != sidebar) {
                ((ViewGroup) settingsDock.getParent()).removeView(settingsDock);
                sidebar.addView(settingsDock, new LinearLayout.LayoutParams(-1, settingsDock.getMinimumHeight()));
            }
            wide[0] = expanded;
            screen.requestApplyInsets();
            bar.setBackgroundColor(initialBarColor);
            screen.setBackgroundColor(expanded ? android.graphics.Color.TRANSPARENT : initialBarColor);
            sidebar.setBackgroundColor(initialBarColor);
            if (title instanceof TextView heading) {
                heading.setTextColor(0xFFFFFFFF);
                heading.setTextSize(MessageProfileHeader.TITLE_SIZE_SP);
                heading.setTypeface(MessageProfileHeader.titleTypeface(context));
            }
            sidebar.removeView(headerSpacer);
            if (bar.getParent() != sidebar) {
                if (bar.getParent() instanceof ViewGroup oldParent) oldParent.removeView(bar);
                sidebar.addView(bar, 0, new LinearLayout.LayoutParams(-1, headerHeight));
            } else {
                bar.getLayoutParams().height = headerHeight;
            }
            detailHeader.getLayoutParams().height = headerHeight;
            if (support != null) {
                ((ViewGroup) support.getParent()).removeView(support);
                LinearLayout destination = categories;
                int position = categories.getChildCount();
                LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-1, -2);

                destination.addView(support, position, placement);
                ZaloUi.setRowDividerStart(support, 0);
            }
            originalLabels.forEach((label, original) -> {
                String key = wideNoteKey(original.toString());
                android.text.SpannableStringBuilder copy = new android.text.SpannableStringBuilder(original).append("\n");
                int start = copy.length();
                copy.append(descriptions.get(key));
                copy.setSpan(new android.text.style.RelativeSizeSpan(.8f), start, copy.length(), 0);
                copy.setSpan(new android.text.style.ForegroundColorSpan(dark ? 0xFFA3A9B1 : 0xFF526782),
                    start, copy.length(), 0);
                label.setSingleLine(false);
                label.setMaxLines(3);
                label.setText(copy);
            });
            if (expanded && emptyDetail.getChildCount() == 0) {
                FoldMessages.EmptyArtwork artwork = FoldMessages.createEmptyArtwork(sidebar);
                if (artwork != null) emptyDetail.addView(artwork, new android.widget.FrameLayout.LayoutParams(-1, -1));
            }
            select.accept(currentGroup[0] >= 0 ? currentGroup[0] : -1);
            for (View item : rows) {
                View callView = "zen-call-settings".equals(item.getTag()) ? item : item.findViewWithTag("zen-call-settings");
                if (!(callView instanceof LinearLayout call)) continue;
                call.getChildAt(0).setVisibility(View.GONE);
                call.getChildAt(1).setVisibility(View.VISIBLE);
            }
            wide[0] = expanded;
            screen.requestApplyInsets();
        };
        ViewGroup hostRoot = screen.getParent() instanceof ViewGroup ? (ViewGroup) screen.getParent() : null;
        View slideScrim = new View(context);
        slideScrim.setBackgroundColor(dark ? 0x66000000 : 0x48000000);
        slideScrim.setAlpha(0f);
        slideScrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (hostRoot != null) {
            int idx = hostRoot.indexOfChild(screen);
            hostRoot.addView(slideScrim, Math.max(0, idx), new ViewGroup.LayoutParams(-1, -1));
        }
        boolean[] entranceStarted = { false };
        boolean[] dismissingSlide = { false };
        android.animation.ValueAnimator[] slideAnimator = new android.animation.ValueAnimator[1];
        if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
            screen.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                @Override public boolean onPreDraw() {
                    if (entranceStarted[0]) {
                        screen.getViewTreeObserver().removeOnPreDrawListener(this);
                        return true;
                    }
                    int width = screen.getWidth();
                    if (width <= 0) return true;
                    if (wide[0] && sidebar.getWidth() <= 0) return true;
                    entranceStarted[0] = true;
                    screen.getViewTreeObserver().removeOnPreDrawListener(this);
                    app.template.extension.zalo.ui.ZenMotion.cancel(slideAnimator[0]);
                    if (wide[0]) {
                        int sidebarWidth = sidebar.getWidth();
                        slideScrim.setAlpha(0f);
                        divider.setTranslationX(-sidebarWidth);
                        divider.animate().translationX(0f)
                            .setDuration(app.template.extension.zalo.ui.ZenMotion.ENTER_MS)
                            .setInterpolator(app.template.extension.zalo.ui.ZenMotion.slideEnter()).start();
                        slideAnimator[0] = app.template.extension.zalo.ui.ZenMotion.slideHorizontalFade(
                            sidebar, -sidebarWidth, 0f, 0.94f, 1f,
                            null, 0f, 0f,
                            app.template.extension.zalo.ui.ZenMotion.ENTER_MS,
                            app.template.extension.zalo.ui.ZenMotion.slideEnter(),
                            () -> {
                                divider.setTranslationX(0f);
                                slideAnimator[0] = null;
                            });
                        if (pendingThanosSnapshot != null && pendingThanosSnapshot[0] != null) {
                            android.graphics.Bitmap snap = pendingThanosSnapshot[0];
                            pendingThanosSnapshot[0] = null;
                            app.template.extension.zalo.messages.ThanosEffect.playSnapshotDissolve(emptyDetail, snap);
                        }
                    } else {
                        if (pendingThanosSnapshot != null && pendingThanosSnapshot[0] != null) {
                            if (!pendingThanosSnapshot[0].isRecycled()) pendingThanosSnapshot[0].recycle();
                            pendingThanosSnapshot[0] = null;
                        }
                        slideAnimator[0] = app.template.extension.zalo.ui.ZenMotion.slideHorizontalFade(
                            screen, -width, 0f, 0.96f, 1f,
                            slideScrim, 0f, 1f,
                            app.template.extension.zalo.ui.ZenMotion.ENTER_MS,
                            app.template.extension.zalo.ui.ZenMotion.slideEnter(),
                            () -> slideAnimator[0] = null);
                    }
                    return false;
                }
            });
        } else {
            if (pendingThanosSnapshot != null && pendingThanosSnapshot[0] != null) {
                if (!pendingThanosSnapshot[0].isRecycled()) pendingThanosSnapshot[0].recycle();
                pendingThanosSnapshot[0] = null;
            }
            slideScrim.setAlpha(wide[0] ? 0f : 1f);
        }
        Runnable dismissWithSlide = () -> {
            if (dismissingSlide[0]) return;
            int width = screen.getWidth();
            if (!app.template.extension.zalo.ui.ZenMotion.enabled() || width <= 0 || !screen.isAttachedToWindow()) {
                page.dismiss();
                return;
            }
            dismissingSlide[0] = true;
            app.template.extension.zalo.ui.ZenMotion.cancel(slideAnimator[0]);
            if (wide[0] && sidebar.getWidth() > 0) {
                int sidebarWidth = sidebar.getWidth();
                divider.animate().translationX(-sidebarWidth)
                    .setDuration(app.template.extension.zalo.ui.ZenMotion.EXIT_MS)
                    .setInterpolator(app.template.extension.zalo.ui.ZenMotion.slideExit()).start();
                rightColumn.animate().alpha(0f)
                    .setDuration(app.template.extension.zalo.ui.ZenMotion.EXIT_MS)
                    .setInterpolator(app.template.extension.zalo.ui.ZenMotion.slideExit()).start();
                slideAnimator[0] = app.template.extension.zalo.ui.ZenMotion.slideHorizontalFade(
                    sidebar, sidebar.getTranslationX(), -sidebarWidth, sidebar.getAlpha(), 0.94f,
                    null, 0f, 0f,
                    app.template.extension.zalo.ui.ZenMotion.EXIT_MS,
                    app.template.extension.zalo.ui.ZenMotion.slideExit(),
                    () -> {
                        slideAnimator[0] = null;
                        if (page.isShowing()) page.dismiss();
                    });
            } else {
                slideAnimator[0] = app.template.extension.zalo.ui.ZenMotion.slideHorizontalFade(
                    screen, screen.getTranslationX(), -width, screen.getAlpha(), 0.94f,
                    slideScrim, slideScrim.getAlpha(), 0f,
                    app.template.extension.zalo.ui.ZenMotion.EXIT_MS,
                    app.template.extension.zalo.ui.ZenMotion.slideExit(),
                    () -> {
                        slideAnimator[0] = null;
                        if (page.isShowing()) page.dismiss();
                    });
            }
        };

        back.setOnClickListener(v -> {
            if (currentGroup[0] >= 0) select.accept(-1);
            else dismissWithSlide.run();
        });
        screen.setOnApplyWindowInsetsListener((view, insets) -> {
            int top = insets.getStableInsetTop();
            sidebar.setPadding(0, top, 0, 0);
            screen.setPadding(0, 0, 0, 0);
            detail.setPadding(0, top, 0, 0);
            sidebar.setBackgroundColor(initialBarColor);
            return insets.replaceSystemWindowInsets(insets.getSystemWindowInsetLeft(), 0,
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        });
        layout.accept(ZenPrefs.bool(context, ZenPrefs.FOLD_MESSAGES, false)
            && context.getResources().getConfiguration().screenWidthDp >= 600);
        screen.getViewTreeObserver().addOnPreDrawListener(() -> {
            int width = screen.getWidth();
            if (width <= 0) return true;
            boolean expanded = ZenPrefs.bool(context, ZenPrefs.FOLD_MESSAGES, false)
                && width >= Math.round(600 * screen.getResources().getDisplayMetrics().density);
            if (wide[0] != expanded) {
                layout.accept(expanded);
                screen.requestLayout();
                return false;
            }
            // [Antigravity 2026-12-06] Column blur/gradient shadow removed per user request
            columnShadow.setBounds(0, 0, 0, 0);
            return true;
        });
        // [Antigravity 2026-12-06] Handle Back on API 33+ predictive back & pre-33 key listener with Thanos & slide-out
        Runnable handleDetailBack = () -> {
            detail.clearAnimation();
            if (!wide[0]) {
                clearSelection[0].run();
            } else if (app.template.extension.zalo.messages.ThanosEffect.isEnabled(context)) {
                app.template.extension.zalo.messages.ThanosEffect.animateBackSurface(detail);
                clearSelection[0].run();
            } else {
                rightColumn.closeDetail();
            }
        };
        detailBack.setOnClickListener(v -> handleDetailBack.run());
        if (android.os.Build.VERSION.SDK_INT >= 33 && page.getWindow() != null) {
            final android.window.OnBackInvokedDispatcher dispatcher = page.getOnBackInvokedDispatcher();
            final android.window.OnBackInvokedCallback backCallback = () -> {
                if (currentGroup[0] >= 0) handleDetailBack.run();
                else dismissWithSlide.run();
            };
            dispatcher.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, backCallback);
            screen.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) { }
                @Override public void onViewDetachedFromWindow(View v) {
                    dispatcher.unregisterOnBackInvokedCallback(backCallback);
                }
            });
        }
        page.setOnKeyListener((dialog, keyCode, event) -> {
            if (keyCode != android.view.KeyEvent.KEYCODE_BACK) return false;
            if (event.getAction() == android.view.KeyEvent.ACTION_UP && !event.isCanceled()) {
                if (currentGroup[0] >= 0) handleDetailBack.run();
                else dismissWithSlide.run();
            }
            return true;
        });
    }

    private static void addWideZaloDock(Dialog page, LinearLayout sidebar, Context context) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null) return;
        DialogDock dock = DialogDock.create(activity, page::dismiss);
        if (dock != null) sidebar.addView(dock, new LinearLayout.LayoutParams(-1, dock.getMinimumHeight()));
    }

    private static boolean openNativeZaloSettings(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> main = Class.forName("com.zing.zalo.ui.maintab.MainTabView", false, loader);
        Object host;
        try {
            host = main.getMethod("A6").invoke(null);
        } catch (NoSuchMethodException fallback) {
            host = main.getMethod("z6").invoke(null);
        }
        if (host == null) return false;
        try {
            main.getMethod("x5", int.class).invoke(host, 5);
        } catch (NoSuchMethodException fallback) {
            main.getMethod("w5", int.class).invoke(host, 5);
        }
        return true;
    }

    private static String sidebarIcon(String section) {
        switch (section) {
            case "Giao diện Kính lỏng": case "Liquid Glass": return "magic_stick";
            case "Chế độ cho Fold": case "Fold mode": return "grid_view";
            case "Tin nhắn & Quyền riêng tư": case "Messages & Privacy": return "chat";
            case "Ghi âm cuộc gọi": case "Call recording": case "Cuộc gọi": case "Calls": return "call";
            case "Hiệu ứng tan biến": case "Disintegration effect": return "magic_stick";
            case "Cuộc gọi và tin nhắn": case "Calls and messages": return "chat";
            case "Giao diện": case "Appearance": return "device_unknown";
            case "Thanh điều hướng": case "Navigation": case "Thanh Dock": case "Dock": return "grid_view";
            case "Trò chuyện": case "Chat": return "chat";
            case "Âm thanh": case "Sounds": return "speaker";
            case "Cập nhật & Gỡ lỗi": case "Updates & Debugging": case "Gỡ lỗi": case "Debugging": return "info_circle";
            case "Beta": return "star";
            default: return "setting";
        }
    }

    // [Antigravity 2026-12-06] Match "Liquid Glass · Beta" as well as "Liquid Glass  ..."
    private static String wideNoteKey(String label) {
        if (label.startsWith("Liquid Glass")) return "Liquid Glass";
        if (label.startsWith("Tự xóa bản ghi ·")) return "Tự xóa bản ghi";
        return label;
    }

    private static void collectWideNotes(View view, java.util.Map<String, String> notes,
            java.util.Map<TextView, CharSequence> labels) {
        if (view instanceof TextView) {
            TextView label = (TextView) view;
            String value = label.getText().toString();
            if (notes.containsKey(wideNoteKey(value)) && !value.contains("\n")) labels.put(label, label.getText());
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectWideNotes(group.getChildAt(i), notes, labels);
        }
    }

    private static void showRecordingSettings(Context context, boolean darkMode, boolean vietnamese) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Bản ghi cuộc gọi" : "Call recordings", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zen-list");
        addRecordingSettings(page, list, context, darkMode, vietnamese);
        ZenSupport.addRow(list, context, darkMode);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static void addRecordingSettings(Dialog page, LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        SharedPreferences prefs = ZenPrefs.of(context);
        View library = ZaloUi.row(context, vietnamese ? "Xem tất cả bản ghi" : "View all recordings",
            ZaloUi.zdsIcon(context, "grid_view", darkMode), true, darkMode, null);
        library.setOnClickListener(view -> {
            android.app.Activity activity = ZaloEnv.activityOf(context);
            if (activity != null) app.template.extension.zalo.call.RecordingLibrary.openAll(activity, page::dismiss);
        });
        list.addView(library);
        String retentionTitle = vietnamese ? "Tự xóa bản ghi" : "Delete old recordings";
        View retention = ZaloUi.row(context, retentionTitle + " · " +
            app.template.extension.zalo.call.RecordingRetention.label(context),
            ZaloUi.zdsIcon(context, "call", darkMode), true, darkMode, null);
        retention.setOnClickListener(view ->
            app.template.extension.zalo.call.RecordingRetention.choose(view, () ->
                ZaloUi.rowTitle(retention).setText(retentionTitle + " · " +
                    app.template.extension.zalo.call.RecordingRetention.label(context))));
        list.addView(retention);
        LinearLayout modes = new LinearLayout(context);
        modes.setOrientation(LinearLayout.VERTICAL);
        ZaloUi.toggleRow(list, context, vietnamese ? "Ghi âm cuộc gọi" : "Call recording", "call",
            prefs.getBoolean(ZenPrefs.CALL_RECORDING, true), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZenPrefs.CALL_RECORDING, checked).apply();
                setOptionsActive(modes, checked);
            });
        ZaloUi.addGroup(modes, context, vietnamese ? "Tự động ghi âm" : "Automatic recording", darkMode);
        LinearLayout automatic = new LinearLayout(context);
        automatic.setOrientation(LinearLayout.VERTICAL);
        modes.addView(automatic);

        ZaloUi.addGroup(modes, context, vietnamese ? "Ghi âm thủ công" : "Manual recording", darkMode);
        TextView note = new TextView(context);
        note.setText(vietnamese
            ? "Chạm chữ Zalo trên màn hình gọi để bắt đầu. Chữ Zalo nhấp nháy đỏ khi đang ghi. Chạm lại để dừng."
            : "Tap the Zalo wordmark to start recording. It flashes red while recording. Tap again to stop.");
        note.setTextColor(darkMode ? 0xFFA3A9B1 : 0xFF526782);
        note.setTextSize(13);
        int inset = Math.round(16 * context.getResources().getDisplayMetrics().density);
        note.setPaddingRelative(inset, inset / 2, inset, inset / 2);
        modes.addView(note);
        addRecordingModeToggles(automatic, modes, context, prefs, false, darkMode,
            vietnamese ? "Gọi thoại" : "Voice calls");
        // [Antigravity 2026-12-06] Group calls are merged into Video calls mode
        addRecordingModeToggles(automatic, modes, context, prefs, true, darkMode,
            vietnamese ? "Gọi video & gọi nhóm" : "Video & group calls");
        setOptionsActive(modes, prefs.getBoolean(ZenPrefs.CALL_RECORDING, true));
        list.addView(modes);
    }

    private static void setOptionsActive(View view, boolean enabled) {
        view.setAlpha(enabled ? 1f : .45f);
        enableChildren(view, enabled);
    }

    private static void enableChildren(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) enableChildren(group.getChildAt(i), enabled);
        }
    }

    private static void addRecordingModeToggles(LinearLayout automatic, LinearLayout manual,
            Context context, SharedPreferences prefs, boolean video, boolean darkMode, String label) {
        ZenPrefs.RecordingMode mode = ZenPrefs.recordingMode(prefs, video);
        android.widget.CompoundButton autoToggle = appearanceToggle(automatic, context, label, "call",
            mode == ZenPrefs.RecordingMode.AUTO, darkMode, null);
        android.widget.CompoundButton manualToggle = appearanceToggle(manual, context, label, "call",
            mode == ZenPrefs.RecordingMode.MANUAL, darkMode, null);
        autoToggle.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                ZenPrefs.setRecordingMode(prefs, video, ZenPrefs.RecordingMode.AUTO);
                manualToggle.setChecked(false);
            } else if (ZenPrefs.recordingMode(prefs, video) == ZenPrefs.RecordingMode.AUTO) {
                ZenPrefs.setRecordingMode(prefs, video, ZenPrefs.RecordingMode.OFF);
            }
        });
        manualToggle.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                ZenPrefs.setRecordingMode(prefs, video, ZenPrefs.RecordingMode.MANUAL);
                autoToggle.setChecked(false);
            } else if (ZenPrefs.recordingMode(prefs, video) == ZenPrefs.RecordingMode.MANUAL) {
                ZenPrefs.setRecordingMode(prefs, video, ZenPrefs.RecordingMode.OFF);
            }
        });
    }

    private static void addBugLogRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        String detailedLabel = vietnamese ? "Ghi log chi tiết" : "Detailed logging";
        String detailedNote = vietnamese ? "Lỗi và sự cố luôn được ghi lại" : "Errors and crashes are always recorded";
        View detailed = ZaloUi.toggleRow(list, context, detailedLabel, "warning",
            ZenLog.isDetailed(), darkMode, (button, checked) -> {
                if (ZenLog.isDetailed() == checked) return;
                ZenLog.setDetailed(context, checked);
            });
        addRowNote(ZaloUi.rowTitle(detailed), detailedLabel, detailedNote);
        String offLabel = vietnamese ? "Tắt hoàn toàn log lỗi" : "Turn off bug log completely";
        String offNote = vietnamese ? "Không ghi lại gì, kể cả sự cố" : "Nothing is recorded, not even crashes";
        View off = ZaloUi.toggleRow(list, context, offLabel, "hide",
            ZenLog.isOff(), darkMode, (button, checked) -> {
                if (ZenLog.isOff() == checked) return;
                ZenLog.setOff(context, checked);
            });
        addRowNote(ZaloUi.rowTitle(off), offLabel, offNote);
        String exportTitle = vietnamese ? "Xuất log Zen" : "Export Zen log";
        View export = ZaloUi.row(context, exportTitle, ZaloUi.zdsIcon(context, "download", darkMode), true, darkMode, null);
        TextView exportLabel = ZaloUi.rowTitle(export);
        Runnable updateSize = () -> exportLabel.setText(exportTitle + " (" + formatSize(BugLogExport.totalBytes(context)) + ")");
        updateSize.run();
        export.setOnClickListener(view -> {
            export.setEnabled(false);
            BugLogExport.export(context, path -> {
                export.setEnabled(true);
                String message = path != null
                    ? (vietnamese ? "Đã lưu log tại: " : "Log saved to: ") + path
                    : (vietnamese ? "Không thể xuất log" : "Unable to export log");
                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
            });
        });
        list.addView(export);
        View clear = ZaloUi.row(context, vietnamese ? "Xóa log" : "Clear log",
            ZaloUi.zdsIcon(context, "delete", darkMode), false, darkMode, null);
        clear.setOnClickListener(view -> {
            BugLogExport.clear(context);
            updateSize.run();
            Toast.makeText(context, vietnamese ? "Đã xóa log" : "Log cleared", Toast.LENGTH_SHORT).show();
        });
        list.addView(clear);
    }

    /** Shows {@code note} as a smaller second line under a row title. */
    private static void addRowNote(TextView title, String label, String note) {
        addRowNote(title, label, note, 0);
    }

    /** As above, with the note drawn in {@code noteColor} (0 keeps the title colour). */
    private static void addRowNote(TextView title, String label, String note, int noteColor) {
        SpannableString text = new SpannableString(label + "\n" + note);
        text.setSpan(new RelativeSizeSpan(0.8f), label.length() + 1, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (noteColor != 0) {
            text.setSpan(new ForegroundColorSpan(noteColor), label.length() + 1, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        title.setSingleLine(false);
        title.setMaxLines(2);
        title.setText(text);
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        return String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static void addSoundRows(LinearLayout list, Context context, String kind, String icon, String title,
            boolean darkMode, boolean vietnamese) {
        View item = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, icon, darkMode), true, darkMode, null);
        TextView text = ZaloUi.rowTitle(item);
        String note = CustomSounds.NOTIFICATION.equals(kind)
            ? (vietnamese ? "Chọn âm thanh cho tin nhắn đến." : "Choose the sound for incoming messages.")
            : (vietnamese ? "Chọn nhạc chuông cho cuộc gọi đến." : "Choose the ringtone for incoming calls.");
        Runnable update = () -> addRowNote(text, title + (CustomSounds.isSelected(context, kind)
            ? (vietnamese ? " (đã chọn)" : " (selected)") : ""), note);
        update.run();
        item.setOnClickListener(view -> {
            if (!CustomSounds.pick(context, kind, update)) {
                Toast.makeText(context, vietnamese ? "Không thể mở trình chọn âm thanh"
                    : "Cannot open audio picker", Toast.LENGTH_SHORT).show();
            }
        });
        addRowWithReset(list, item, darkMode, (vietnamese ? "Khôi phục: " : "Restore: ") + title, () -> {
            CustomSounds.reset(context, kind);
            update.run();
        });
    }

    private static void addRowWithReset(LinearLayout list, View item, boolean darkMode,
                                        String resetDescription, Runnable onReset) {
        Context context = list.getContext();
        LinearLayout row = new LinearLayout(context);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setBackgroundColor(ZaloUi.surface(context, darkMode));
        row.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
        android.widget.ImageButton reset = new android.widget.ImageButton(
            context, null, android.R.attr.borderlessButtonStyle);
        reset.setImageDrawable(ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode));
        reset.setContentDescription(resetDescription);
        reset.setOnClickListener(view -> onReset.run());
        int hitSize = Math.round(48 * context.getResources().getDisplayMetrics().density);
        row.addView(reset, new LinearLayout.LayoutParams(hitSize, hitSize));
        list.addView(row);
    }

    private static void addNotificationCooldownOptions(LinearLayout list, Context context,
            SharedPreferences prefs, boolean darkMode, boolean vietnamese) {
        int[] values = {0, 5, 15, 30, 60, 120};
        String[] labels = vietnamese
            ? new String[] {"Tắt (0 giây)", "5 giây", "15 giây (Mặc định)", "30 giây", "60 giây", "120 giây"}
            : new String[] {"Off (0s)", "5 seconds", "15 seconds (Default)", "30 seconds", "60 seconds", "120 seconds"};
        String title = vietnamese ? "Chống dội thông báo (Cooldown)" : "Notification burst cooldown";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "notif", darkMode), true, darkMode, null);
        TextView rowLabel = ZaloUi.rowTitle(row);
        Runnable refreshNote = () -> {
            int cur = app.template.extension.zalo.messages.NotificationCooldown.cooldownSeconds(context);
            String note = cur <= 0
                ? (vietnamese ? "Đang tắt" : "Disabled")
                : (vietnamese ? "Tắt chuông/rung lặp lại trong " + cur + " giây (trừ cuộc gọi)"
                    : "Silence repeated alerts for " + cur + "s (calls excluded)");
            addRowNote(rowLabel, title, note);
        };
        refreshNote.run();
        row.setOnClickListener(v -> {
            int cur = app.template.extension.zalo.messages.NotificationCooldown.cooldownSeconds(context);
            int checkedIndex = 2;
            for (int i = 0; i < values.length; i++) {
                if (values[i] == cur) {
                    checkedIndex = i;
                    break;
                }
            }
            new android.app.AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
                    prefs.edit().putInt(ZenPrefs.NOTIFICATION_COOLDOWN_SEC, values[which]).apply();
                    app.template.extension.zalo.messages.NotificationCooldown.reset();
                    refreshNote.run();
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        });
        list.addView(row);

        String groupOnlyLabel = vietnamese ? "Chỉ chống dội cho nhóm" : "Group chats only";
        View groupOnlyRow = ZaloUi.toggleRow(list, context, groupOnlyLabel, "group",
            prefs.getBoolean(ZenPrefs.NOTIFICATION_COOLDOWN_GROUP_ONLY, false), darkMode,
            (btn, checked) -> {
                prefs.edit().putBoolean(ZenPrefs.NOTIFICATION_COOLDOWN_GROUP_ONLY, checked).apply();
                app.template.extension.zalo.messages.NotificationCooldown.reset();
            });
        addRowNote(ZaloUi.rowTitle(groupOnlyRow), groupOnlyLabel,
            vietnamese ? "Bật: chỉ áp dụng cho nhóm dội tin; Tắt: áp dụng cho mọi hội thoại."
                : "On: only cool down group chats; Off: apply to all chats.");

        String forceGroupsLabel = vietnamese ? "Gom nhóm dội tin theo tên nhóm" : "Aggregate group spam by group name";
        View forceGroupsRow = ZaloUi.toggleRow(list, context, forceGroupsLabel, "group",
            prefs.getBoolean(ZenPrefs.NOTIFICATION_COOLDOWN_FORCE_GROUPS, true), darkMode,
            (btn, checked) -> {
                prefs.edit().putBoolean(ZenPrefs.NOTIFICATION_COOLDOWN_FORCE_GROUPS, checked).apply();
                app.template.extension.zalo.messages.NotificationCooldown.reset();
            });
        addRowNote(ZaloUi.rowTitle(forceGroupsRow), forceGroupsLabel,
            vietnamese ? "Nhóm nào dội tin liên tục từ nhiều người hoặc đổi ID vẫn bị cooldown."
                : "Ensures rapid spam from different members or IDs in the same group still cools down.");
    }

    private static android.widget.CompoundButton appearanceToggle(LinearLayout list, Context context,
            String label, String icon, boolean checked, boolean darkMode,
            android.widget.CompoundButton.OnCheckedChangeListener listener) {
        ViewGroup wrapper = (ViewGroup) ZaloUi.toggleRow(list, context, label, icon, checked, darkMode, listener);
        ViewGroup row = (ViewGroup) wrapper.getChildAt(0);
        return (android.widget.CompoundButton) row.getChildAt(row.getChildCount() - 1);
    }

    private static android.widget.CompoundButton findCompoundButton(View view) {
        if (view instanceof android.widget.CompoundButton cb) return cb;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                android.widget.CompoundButton found = findCompoundButton(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

}
