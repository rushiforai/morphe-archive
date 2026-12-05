package app.template.extension.zalo.settings;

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
    static final int FEATURE_LIQUID_GLASS_NAV = 1 << 22;
    static final int FEATURE_CONVERSATION_FOLDERS = 1 << 23;

    static void attach(View root, View anchor, int feature) {
        registeredFeatures |= feature;
    }

    private static int registeredFeatures;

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
            Class<?> rowType = Class.forName("qdn", false, loader);
            Class<?> itemType = Class.forName("k49", false, loader);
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
            if (ZEN_SETTINGS_ROW.equals(marker)) {
                showPersonalZenSettings(context, null);
            } else if (!FoldMessages.openSettingsInList()) {
                Class<?> main = Class.forName("com.zing.zalo.ui.maintab.MainTabView", false,
                    personal.getClass().getClassLoader());
                Object host = main.getMethod("z6").invoke(null);
                if (host != null) main.getMethod("w5", int.class).invoke(host, 5);
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("ZenSettingsPage", "Could not open the Personal settings row", failure);
            return false;
        }
    }

    private static void showPersonalZenSettings(Context context, View source) {
        show(context, ZaloUi.isDarkMode(context, source),
            new EntryState(FEATURE_ZELDRIS | FEATURE_TYPING | FEATURE_READ_RECEIPTS |
                FEATURE_DELIVERY_RECEIPTS | FEATURE_RECALLED_MESSAGES | FEATURE_DISCOVERY |
                FEATURE_ONLINE_STATUS | FEATURE_CUSTOM_FONT | FEATURE_CUSTOM_SOUNDS |
                FEATURE_CALL_RECORDING | FEATURE_CALL_BACKGROUND | FEATURE_AVATAR_COMET | FEATURE_BUG_LOG | registeredFeatures));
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
                target.setOnClickListener(view -> fallback.performClick());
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
        private int features;

        private EntryState(int features) {
            this.features = features;
        }
    }

    private static void show(Context context, boolean darkMode, EntryState state) {
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        int features = state.features;
        boolean hasChatFeatures = (features & (FEATURE_ONLINE_STATUS | FEATURE_REACTION |
            FEATURE_TYPING | FEATURE_READ_RECEIPTS | FEATURE_DELIVERY_RECEIPTS |
            FEATURE_RECALLED_MESSAGES | FEATURE_CONVERSATION_PROTECTION)) != 0;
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
        Map<String, Object> restartSnapshot = RestartPrompt.snapshot();
        Dialog page = ZaloUi.page(context, "Cài đặt Zen", darkMode);
        boolean[] liquidGlassChanged = { false };
        boolean[] discoveryChanged = { false };
        boolean originalStockAppearance = ZenPrefs.stockAppearance(context);
        page.setOnDismissListener(dialog -> {
            if (originalStockAppearance != ZenPrefs.stockAppearance(context)) {
                RestartPrompt.restart(context);
                return;
            }
            Runnable rebuildTabs = () -> {
                if (discoveryChanged[0]) DiscoveryTab.recreateAfterChange(context);
                else if (liquidGlassChanged[0]) app.template.extension.zalo.navigation.LiquidGlassNav.recreateAfterChange(context);
            };
            if (RestartPrompt.changedSince(restartSnapshot)) RestartPrompt.ask(context, darkMode, rebuildTabs);
            else rebuildTabs.run();
        });
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zen-list");
        View support = ZenSupport.addRow(list, context, darkMode);
        ZaloUi.addGroup(list, context, "Beta", darkMode);
        if ("installed".equals(app.template.extension.zalo.messages.FoldMessages.installedMarker())) {
            View fold = ZaloUi.toggleRow(list, context, vietnamese ? "Dùng cho máy gập" : "Use on foldable",
                "grid_view", prefs.getBoolean(ZenPrefs.FOLD_MESSAGES, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.FOLD_MESSAGES, checked).apply();
                    liquidGlassChanged[0] = true;
                });
            TextView foldTitle = ZaloUi.rowTitle(fold);
            if (foldTitle != null) {
                android.text.SpannableStringBuilder title = new android.text.SpannableStringBuilder(foldTitle.getText());
                int betaStart = title.length();
                title.append("  Beta");
                title.setSpan(new android.text.style.ForegroundColorSpan(darkMode ? 0xFFFF7777 : 0xFFB91C1C),
                    betaStart, title.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                foldTitle.setText(title);
            }
            ZaloUi.toggleRow(list, context, vietnamese ? "Bóng đổ cột trái" : "Left column shadow",
                "grid_view", prefs.getBoolean(ZenPrefs.FOLD_COLUMN_SHADOW, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZenPrefs.FOLD_COLUMN_SHADOW, checked).apply());
            ZaloUi.addGroup(list, context, vietnamese ? "Đổi màu nền ô chat" : "Chat background", darkMode);
            app.template.extension.zalo.messages.ChatWallpaper.addOptions(list, context, darkMode, vietnamese);
        } else {
            TextView unavailable = new TextView(context);
            unavailable.setText(vietnamese
                ? "Dùng cho máy gập · Cần bản vá Tin nhắn hai cột"
                : "Use on foldable · Requires the two-column Messages patch");
            unavailable.setTextColor(ZaloUi.secondaryText(darkMode));
            int inset = Math.round(16 * context.getResources().getDisplayMetrics().density);
            unavailable.setPaddingRelative(inset, inset, inset, inset);
            list.addView(unavailable);
        }
        if ((features & FEATURE_CALL_RECORDING) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Cuộc gọi" : "Calls", darkMode);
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
            list.addView(recordingGroup);
        }

        boolean hasGlassSettings = ZenLog.hasApplied(Patch.LIQUID_GLASS_NAVIGATION_BAR);
        boolean hasAppIcon = ZenLog.hasApplied(Patch.CUSTOM_APP_ICON);
        boolean hasMentionAll = "installed".equals(app.template.extension.zalo.chat.MuteMentionAll.installedMarker());
        boolean hasThanos = "installed".equals(FoldMessages.installedMarker());
        if (hasGlassSettings || hasAppIcon || hasMentionAll || hasThanos
                || (features & (FEATURE_CONVERSATION_FOLDERS | FEATURE_CUSTOM_FONT | FEATURE_AVATAR_COMET
                    | FEATURE_CALL_BACKGROUND)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Giao diện" : "Appearance", darkMode);
        }
        if (hasGlassSettings) {
            LinearLayout effects = new LinearLayout(context);
            effects.setOrientation(LinearLayout.VERTICAL);
            View stockRow = ZaloUi.toggleRow(list, context, vietnamese ? "Giao diện Zalo mặc định" : "Default Zalo appearance",
                "grid_view", originalStockAppearance, darkMode, (button, checked) -> {
                    if (checked) {
                        ZenPrefs.enableStockAppearance(context);
                        page.dismiss();
                        return;
                    }
                    prefs.edit().putBoolean(ZenPrefs.STOCK_APPEARANCE, false).apply();
                    effects.setVisibility(checked ? View.GONE : View.VISIBLE);
                });
            TextView stockTitle = ZaloUi.rowTitle(stockRow);
            String stockDescription = vietnamese
                ? "Khôi phục giao diện gốc và tắt các tính năng có công tắc. Các tính năng luôn bật vẫn hoạt động."
                : "Restore Zalo's original appearance and turn off features with switches. Always-on features stay active.";
            android.text.SpannableStringBuilder stockCopy =
                new android.text.SpannableStringBuilder(stockTitle.getText()).append("\n");
            int descriptionStart = stockCopy.length();
            stockCopy.append(stockDescription);
            stockCopy.setSpan(new android.text.style.RelativeSizeSpan(.8f), descriptionStart, stockCopy.length(), 0);
            stockCopy.setSpan(new android.text.style.ForegroundColorSpan(ZaloUi.secondaryText(darkMode)),
                descriptionStart, stockCopy.length(), 0);
            stockTitle.setSingleLine(false);
            stockTitle.setText(stockCopy);
            int verticalPadding = Math.round(10 * context.getResources().getDisplayMetrics().density);
            stockTitle.setPaddingRelative(0, verticalPadding, 0, verticalPadding);
            stockTitle.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            View stockContent = (View) stockTitle.getParent();
            stockContent.setMinimumHeight(stockContent.getLayoutParams().height);
            stockContent.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            list.addView(effects);
            effects.setVisibility(originalStockAppearance ? View.GONE : View.VISIBLE);
            ZaloUi.toggleRow(effects, context, vietnamese ? "Blur nhẹ" : "Light blur",
                "magic_stick", prefs.getBoolean(ZenPrefs.SOFT_BLUR, true), darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.SOFT_BLUR, checked).apply();
                    liquidGlassChanged[0] = true;
                });
            boolean glass = prefs.getBoolean(ZenPrefs.LIQUID_GLASS_ENABLED, true);
            LinearLayout options = new LinearLayout(context);
            options.setOrientation(LinearLayout.VERTICAL);
            ZaloUi.toggleRow(effects, context, vietnamese ? "Kính Lỏng" : "Liquid Glass",
                "magic_stick", glass, darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.LIQUID_GLASS_ENABLED, checked).apply();
                    options.setVisibility(checked ? View.VISIBLE : View.GONE);
                    liquidGlassChanged[0] = true;
                });
            TextView glassNote = new TextView(context);
            glassNote.setText(vietnamese
                ? "Các mục bên dưới có thể dùng Kính Lỏng riêng."
                : "The surfaces below can use Liquid Glass separately.");
            glassNote.setTextSize(13);
            glassNote.setTextColor(ZaloUi.secondaryText(darkMode));
            int noteInset = verticalPadding * 2;
            glassNote.setPaddingRelative(noteInset, verticalPadding, noteInset, verticalPadding);
            effects.addView(glassNote, new LinearLayout.LayoutParams(-1, -2));
            String[] keys = {ZenPrefs.LIQUID_GLASS_NAV, ZenPrefs.LIQUID_GLASS_CHAT,
                ZenPrefs.LIQUID_GLASS_TABS, ZenPrefs.LIQUID_GLASS_MESSAGES};
            String[] labels = vietnamese ? new String[]{"Danh bạ", "Khung chat", "Thanh tab phân loại", "Tin nhắn và tìm kiếm"}
                : new String[]{"Contacts", "Chat screen", "Category tabs", "Messages and search"};
            String[] icons = {"magic_stick", "chat", "grid_view", "chat"};
            for (int index = 0; index < keys.length; index++) {
                String key = keys[index];
                ZaloUi.toggleRow(options, context, labels[index], icons[index], prefs.getBoolean(key, true), darkMode,
                    (button, checked) -> {
                        prefs.edit().putBoolean(key, checked).apply();
                        liquidGlassChanged[0] = true;
                    });
            }
            View customize = ZaloUi.row(context, vietnamese ? "Tùy chỉnh kính lỏng" : "Customize Liquid Glass",
                ZaloUi.gearIcon(context), true, darkMode, null);
            customize.setOnClickListener(view ->
                app.template.extension.zalo.navigation.LiquidGlassDialog.show(context, darkMode, vietnamese, () -> {}));
            effects.addView(options);
            effects.addView(customize);
            options.setVisibility(glass ? View.VISIBLE : View.GONE);

        }

        if (hasThanos) {
            LinearLayout controls = new LinearLayout(context);
            controls.setOrientation(LinearLayout.VERTICAL);
            boolean enabled = ThanosEffect.isEnabled(context);
            ZaloUi.toggleRow(list, context, vietnamese ? "Hiệu ứng Thanos" : "Thanos effect",
                "magic_stick", enabled, darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.THANOS_EFFECT, checked).apply();
                    controls.setVisibility(ThanosEffect.isEnabled(context) ? View.VISIBLE : View.GONE);
                });
            controls.setVisibility(enabled ? View.VISIBLE : View.GONE);
            float density = context.getResources().getDisplayMetrics().density;
            int inset = Math.round(16 * density);
            int gap = Math.round(8 * density);
            int accent = darkMode ? 0xff9bc9ff : 0xff0057c2;
            controls.setPaddingRelative(inset, gap, inset, inset);
            app.template.extension.zalo.messages.ThanosPreview preview =
                new app.template.extension.zalo.messages.ThanosPreview(context, darkMode, vietnamese);
            controls.addView(preview, new LinearLayout.LayoutParams(-1, -2));

            TextView replay = new TextView(context);
            replay.setText(vietnamese ? "Phát lại hiệu ứng" : "Replay effect");
            replay.setTextColor(accent);
            replay.setTextSize(14);
            replay.setGravity(android.view.Gravity.CENTER);
            replay.setMinHeight(Math.round(48 * density));
            replay.setFocusable(true);
            android.util.TypedValue ripple = new android.util.TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
                replay.setBackgroundResource(ripple.resourceId);
            }
            replay.setOnClickListener(view -> preview.restart());
            controls.addView(replay, new LinearLayout.LayoutParams(-1, -2));

            ThanosEffect.Control[][] groups = {
                {ThanosEffect.Control.SIZE, ThanosEffect.Control.DENSITY},
                {ThanosEffect.Control.SPEED, ThanosEffect.Control.LIFT, ThanosEffect.Control.SPREAD},
                {ThanosEffect.Control.FADE, ThanosEffect.Control.SWEEP, ThanosEffect.Control.BREAKUP,
                    ThanosEffect.Control.LIFETIME_VARIATION},
            };
            String[] headings = vietnamese ? new String[] {"Hạt", "Chuyển động", "Thời gian"}
                : new String[] {"Particles", "Motion", "Timing"};
            java.text.NumberFormat format = java.text.NumberFormat.getNumberInstance(
                vietnamese ? java.util.Locale.forLanguageTag("vi") : java.util.Locale.ENGLISH);
            format.setMaximumFractionDigits(3);
            for (int group = 0; group < groups.length; group++) {
                TextView heading = new TextView(context);
                heading.setText(headings[group]);
                heading.setTextColor(accent);
                heading.setTypeface(null, android.graphics.Typeface.BOLD);
                heading.setTextSize(14);
                heading.setAccessibilityHeading(true);
                heading.setPaddingRelative(0, inset, 0, gap);
                controls.addView(heading);

                LinearLayout card = new LinearLayout(context);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPaddingRelative(inset, gap, inset, gap);
                android.graphics.drawable.GradientDrawable surface = new android.graphics.drawable.GradientDrawable();
                surface.setColor(ZaloUi.section(context, darkMode));
                surface.setCornerRadius(inset);
                card.setBackground(surface);
                controls.addView(card, new LinearLayout.LayoutParams(-1, -2));

                for (ThanosEffect.Control control : groups[group]) {
                    LinearLayout caption = new LinearLayout(context);
                    caption.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    TextView label = new TextView(context);
                    String title = vietnamese ? control.vietnamese : control.english;
                    label.setText(title);
                    label.setTextSize(14);
                    label.setTextColor(ZaloUi.primaryText(context, darkMode));
                    caption.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));

                    TextView value = new TextView(context);
                    value.setTextColor(accent);
                    value.setTextSize(13);
                    value.setTypeface(null, android.graphics.Typeface.BOLD);
                    value.setPaddingRelative(gap, 0, 0, 0);
                    caption.addView(value, new LinearLayout.LayoutParams(-2, -2));
                    card.addView(caption);

                    android.widget.SeekBar slider = new android.widget.SeekBar(context);
                    slider.setContentDescription(title);
                    slider.setMinimumHeight(Math.round(48 * density));
                    slider.setMax((control.max - control.min) / control.step);
                    slider.setProgress((control.get(prefs) - control.min) / control.step);
                    java.util.function.IntConsumer showValue = progress -> {
                        String text = format.format((control.min + progress * control.step)
                            / (double) control.divisor) + " " + control.unit;
                        value.setText(text);
                        if (android.os.Build.VERSION.SDK_INT >= 30) slider.setStateDescription(text);
                    };
                    showValue.accept(slider.getProgress());
                    slider.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                        @Override public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                            showValue.accept(progress);
                            if (fromUser) {
                                control.set(prefs, control.min + progress * control.step);
                                preview.restart();
                            }
                        }
                        @Override public void onStartTrackingTouch(android.widget.SeekBar bar) {}
                        @Override public void onStopTrackingTouch(android.widget.SeekBar bar) {}
                    });
                    card.addView(slider, new LinearLayout.LayoutParams(-1, -2));
                }
            }
            list.addView(controls);
        }
        if (hasMentionAll) {
            ZaloUi.toggleRow(list, context, vietnamese ? "Chặn @All trong nhóm đã tắt thông báo" : "Block @All in muted chats",
                "mentioned_message", app.template.extension.zalo.chat.MuteMentionAll.isEnabledGlobally(context),
                darkMode, (button, checked) -> app.template.extension.zalo.chat.MuteMentionAll.setEnabledGlobally(context, checked));
        }
        if (hasGlassSettings) addAvatarSettings(list, context, darkMode, vietnamese, prefs, liquidGlassChanged);
        if (hasAppIcon) {
            list.addView(app.template.extension.zalo.appearance.AppIconPage.settingsRow(context, darkMode, vietnamese));
        }
        if ((features & FEATURE_CONVERSATION_FOLDERS) != 0) {
            boolean foldersEnabled = ConversationFolders.isEnabled(context);
            ZaloUi.toggleRow(list, context,
                vietnamese ? "Thanh tab tùy chỉnh" : "Custom tab bar", "chat",
                foldersEnabled, darkMode, (button, checked) -> {
                    ConversationFolders.setEnabled(context, checked);
                });
        }
        if ((features & FEATURE_CUSTOM_FONT) != 0) {
            String fontTitle = vietnamese ? "Phông chữ tùy chọn" : "Custom font";
            View fontItem = ZaloUi.row(context, fontTitle, ZaloUi.zdsIcon(context, "edit_text", darkMode), true, darkMode, null);
            TextView fontLabel = ZaloUi.rowTitle(fontItem);
            Runnable updateFontLabel = () -> {
                String label = fontTitle + (CustomFont.isSelected(context) ? (vietnamese ? " (đã chọn)" : " (selected)") : "");
                boolean pending = RestartPrompt.isPending(CustomFont.FONT);
                String note = pending ? (vietnamese ? "Đang chờ khởi động lại" : "Waiting for restart")
                    : (vietnamese ? "Cần khởi động lại để áp dụng" : "Restart required to apply");
                addRowNote(fontLabel, label, note, pending ? (darkMode ? 0xFF3D8BFF : 0xFF0068FF)
                    : (darkMode ? 0xFFA3A9B1 : 0xFF6B7280));
            };
            updateFontLabel.run();
            fontItem.setOnClickListener(view -> {
                if (!CustomFont.pick(context, updateFontLabel)) {
                    Toast.makeText(context, vietnamese ? "Không thể mở trình chọn phông chữ" : "Cannot open font picker",
                        Toast.LENGTH_SHORT).show();
                }
            });
            addRowWithReset(list, fontItem, darkMode,
                vietnamese ? "Dùng phông chữ mặc định" : "Restore default font", () -> {
                    CustomFont.reset(context);
                    updateFontLabel.run();
                });
        }

        if ((features & FEATURE_AVATAR_COMET) != 0) {
            LinearLayout borderOptions = new LinearLayout(context);
            borderOptions.setOrientation(LinearLayout.VERTICAL);
            boolean enabled = ChatAvatarComet.isEnabled(prefs);
            borderOptions.setVisibility(enabled ? View.VISIBLE : View.GONE);
            ZaloUi.toggleRow(list, context, vietnamese ? "Viền avatar" : "Avatar borders", "user_status",
                enabled, darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ChatAvatarComet.MASTER_ENABLED, checked).apply();
                    borderOptions.setVisibility(checked ? View.VISIBLE : View.GONE);
                });
            list.addView(borderOptions);
            ZaloUi.toggleRow(borderOptions, context,
                vietnamese ? "Viền sao băng trong cuộc trò chuyện" : "Avatar comet in chats", "chat",
                prefs.getBoolean(ChatAvatarComet.ENABLED, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ChatAvatarComet.ENABLED, checked).apply());
            ZaloUi.toggleRow(borderOptions, context,
                vietnamese ? "Viền sao băng ở danh sách hội thoại" : "Avatar comet in chat list", "chat",
                prefs.getBoolean(ChatAvatarComet.LIST_ENABLED, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ChatAvatarComet.LIST_ENABLED, checked).apply());
            String label = vietnamese ? "Màu viền avatar" : "Avatar border color";
            String[] colors = vietnamese
                ? new String[] {"Bạc ánh xanh", "Xanh lam", "Champagne"}
                : new String[] {"Blue silver", "Blue", "Champagne"};
            View color = ZaloUi.row(context, label, ZaloUi.zdsIcon(context, "edit", darkMode),
                true, darkMode, null);
            color.setOnClickListener(view -> new android.app.AlertDialog.Builder(context)
                .setTitle(label)
                .setSingleChoiceItems(colors, prefs.getInt(ChatAvatarComet.COLOR, 0), (dialog, which) -> {
                    prefs.edit().putInt(ChatAvatarComet.COLOR, which).apply();
                    dialog.dismiss();
                })
                .setNegativeButton(vietnamese ? "Đóng" : "Close", null)
                .show());
            borderOptions.addView(color);
        }
        if ((features & FEATURE_CALL_BACKGROUND) != 0) {
            String callBackgroundLabel = vietnamese ? "Nền đen cho màn hình cuộc gọi" : "True-black call screen";
            String callBackgroundNote = vietnamese ? "Chỉ áp dụng khi dùng giao diện tối" : "Dark theme only";
            View callBackground = ZaloUi.toggleRow(list, context, callBackgroundLabel, "call",
                prefs.getBoolean(ZenPrefs.TRUE_BLACK_CALL_SCREEN, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZenPrefs.TRUE_BLACK_CALL_SCREEN, checked).apply());
            addRowNote(ZaloUi.rowTitle(callBackground), callBackgroundLabel, callBackgroundNote);
        }
        if ((features & FEATURE_ZELDRIS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Thanh điều hướng" : "Navigation", darkMode);
            app.zeldrisho.zalo.extension.ZeldrisSettingsContent.build(list, (features & FEATURE_DISCOVERY) != 0);
        }
        if (RestartPrompt.anyPending()) {
            list.addView(ZaloUi.banner(context,
                vietnamese ? "Một số thay đổi cần khởi động lại Zalo để áp dụng." : "Some changes need a Zalo restart to apply.",
                vietnamese ? "Khởi động lại" : "Restart", darkMode, () -> RestartPrompt.restart(context)));
        }
        if ((features & FEATURE_DISCOVERY) != 0) {
            if ((features & FEATURE_ZELDRIS) == 0) {
                ZaloUi.addGroup(list, context, vietnamese ? "Thanh điều hướng" : "Navigation", darkMode);
            }
            boolean zeldris = (features & FEATURE_ZELDRIS) != 0;
            boolean hidden = prefs.getBoolean(ZenPrefs.HIDE_DISCOVERY, true)
                || (zeldris && app.zeldrisho.zalo.extension.ZeldrisSettings.isDiscoveryHidden(context));
            ZaloUi.toggleRow(list, context, discoveryLabel, "grid_view", hidden, darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZenPrefs.HIDE_DISCOVERY, checked).apply();
                    if (zeldris) app.zeldrisho.zalo.extension.ZeldrisSettings.setDiscoveryHidden(context, checked);
                    discoveryChanged[0] = true;
                });
        }
        if (hasChatFeatures) ZaloUi.addGroup(list, context, vietnamese ? "Trò chuyện" : "Chat", darkMode);
        if ((features & FEATURE_ONLINE_STATUS) != 0) {
            View onlineItem = ZaloUi.toggleRow(list, context, onlineLabel, "user_status",
                prefs.getBoolean(ZenPrefs.HIDE_ONLINE_STATUS, false), darkMode, (button, checked) -> {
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
                } catch (LinkageError | RuntimeException failure) {
                    ZenLog.e(Patch.VIEW_ONLINE_STATUS_PRIVATELY, "ZenSettingsPage", "online status toggle failed, reverted", failure);
                    OnlineStatus.applyOriginalOnlineSharing(originalSharing);
                    prefs.edit().putBoolean(ZenPrefs.HIDE_ONLINE_STATUS, !checked).apply();
                    button.setChecked(!checked);
                    Toast.makeText(context, vietnamese ? "Không thể cập nhật trạng thái kết nối" :
                        "Unable to update connection status", Toast.LENGTH_SHORT).show();
                }
            });
            onlineItem.setVisibility(OnlineStatus.isOnlinePatchAvailable() ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_TYPING) != 0) {
            ZaloUi.toggleRow(list, context, typingLabel, "more_horizontal", prefs.getBoolean(ZenPrefs.HIDE_TYPING, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZenPrefs.HIDE_TYPING, checked).apply());
        }
        if ((features & FEATURE_READ_RECEIPTS) != 0) {
            LinearLayout readGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] markAsReadItem = { null };
            ZaloUi.toggleRow(readGroup, context, readLabel, "read_message", prefs.getBoolean(ZenPrefs.HIDE_READ_RECEIPTS, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(ZenPrefs.HIDE_READ_RECEIPTS, checked).apply();
                if (markAsReadItem[0] != null) ZaloUi.setChildRowVisible(list, markAsReadItem[0], checked, true);
            });
            markAsReadItem[0] = ZaloUi.toggleRow(readGroup, context, markAsReadLabel, "bubble_multiselect",
                prefs.getBoolean(ZenPrefs.SHOW_MARK_AS_READ_BUTTON, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZenPrefs.SHOW_MARK_AS_READ_BUTTON, checked).apply());
            markAsReadItem[0].setVisibility(prefs.getBoolean(ZenPrefs.HIDE_READ_RECEIPTS, false) ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_DELIVERY_RECEIPTS) != 0) {
            ZaloUi.toggleRow(list, context, deliveryLabel, "check_circle", prefs.getBoolean(ZenPrefs.HIDE_DELIVERY_RECEIPTS, false),
                darkMode, (button, checked) -> prefs.edit().putBoolean(ZenPrefs.HIDE_DELIVERY_RECEIPTS, checked).apply());
        }
        if ((features & FEATURE_RECALLED_MESSAGES) != 0) {
            ZaloUi.toggleRow(list, context, recalledMessagesLabel, "recall",
                prefs.getBoolean(ZenPrefs.KEEP_RECALLED_MESSAGES, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(ZenPrefs.KEEP_RECALLED_MESSAGES, checked).apply();
                ZenLog.i(Patch.KEEP_RECALLED_MESSAGES, "ZenSettingsPage", "setting keep_recalled_messages=" + checked);
            });
        }
        if ((features & FEATURE_CUSTOM_SOUNDS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Âm thanh" : "Sounds", darkMode);
            addSoundRows(list, context, CustomSounds.NOTIFICATION, "notif",
                vietnamese ? "Âm báo tin nhắn" : "Notification sound", darkMode, vietnamese);
            addSoundRows(list, context, CustomSounds.RINGTONE, "call",
                vietnamese ? "Nhạc chuông cuộc gọi" : "Incoming-call ringtone", darkMode, vietnamese);
        }
        if ((features & FEATURE_BUG_LOG) != 0 && ZenLog.isAvailable()) {
            addBugLogRows(list, context, darkMode, vietnamese);
        }
        if (hasGlassSettings) {
            ZaloUi.addGroup(list, context, vietnamese ? "Thanh Dock" : "Dock", darkMode);
            android.widget.RadioGroup dockStyles = new android.widget.RadioGroup(context);
            String[] dockLabels = {vietnamese ? "Mặc định" : "Default",
                vietnamese ? "Zen mập mờ" : "Zen blur", "Liquid Glass"};
            ZenPrefs.DockStyle[] styles = ZenPrefs.DockStyle.values();
            float density = context.getResources().getDisplayMetrics().density;
            int optionInset = Math.round(16 * density);
            for (int index = 0; index < styles.length; index++) {
                android.widget.RadioButton option = new android.widget.RadioButton(context);
                option.setId(View.generateViewId());
                option.setTag(styles[index]);
                option.setText(dockLabels[index]);
                option.setTextColor(ZaloUi.primaryText(context, darkMode));
                option.setTextSize(16f);
                option.setMinHeight(Math.round(48 * density));
                option.setPaddingRelative(optionInset, 0, optionInset, 0);
                dockStyles.addView(option, new android.widget.RadioGroup.LayoutParams(-1, -2));
                if (styles[index] == ZenPrefs.dockStyle(context)) dockStyles.check(option.getId());
            }
            dockStyles.setOnCheckedChangeListener((group, checkedId) -> {
                View option = group.findViewById(checkedId);
                if (option == null) return;
                prefs.edit().putString(ZenPrefs.DOCK_STYLE, ((ZenPrefs.DockStyle) option.getTag()).name()).apply();
                liquidGlassChanged[0] = true;
            });
            list.addView(dockStyles);
        }
        ZaloUi.trimGroupDividers(list);

        addSettingsHeaderAvatar(list, context);
        ViewGroup settingsScreen = (ViewGroup) ((ViewGroup) list.getParent()).getParent();
        app.template.extension.zalo.update.ZenUpdateNotice.attachBell(
            (LinearLayout) settingsScreen.getChildAt(0), context, darkMode, vietnamese);
        applyMessagesTypeface(settingsScreen);
        configureWideSettings(page, list, context, darkMode, vietnamese, support);
        android.view.Window window = page.getWindow();
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        if (ZenPrefs.bool(context, ZenPrefs.FOLD_MESSAGES, false)
                && context.getResources().getConfiguration().screenWidthDp >= 600) window.setWindowAnimations(0);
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
        int edge = Math.round(44 * density);
        View avatar = app.template.extension.zalo.navigation.HeaderAvatarGif.createSettingsAvatar(context, edge);
        if (avatar == null) return;
        ViewGroup.LayoutParams original = title.getLayoutParams();
        bar.removeViewAt(1);
        LinearLayout identity = new LinearLayout(context);
        identity.setGravity(android.view.Gravity.CENTER_VERTICAL);
        identity.addView(avatar, new LinearLayout.LayoutParams(edge, edge));
        LinearLayout.LayoutParams label = new LinearLayout.LayoutParams(0, -1, 1);
        label.setMarginStart(Math.round(9 * density));
        identity.addView(title, label);
        bar.addView(identity, 1, original);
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

    private static void configureWideSettings(Dialog page, LinearLayout list, Context context, boolean dark,
            boolean vietnamese, View support) {
        android.widget.ScrollView scroll = (android.widget.ScrollView) list.getParent();
        LinearLayout screen = (LinearLayout) scroll.getParent();
        LinearLayout bar = (LinearLayout) screen.getChildAt(0);
        View back = bar.getChildAt(0);
        View title = bar.getChildAt(1);
        float density = context.getResources().getDisplayMetrics().density;
        int inset = Math.round(16 * density);
        int headerHeight = Math.round(48 * density);
        int menuRowHeight = Math.round(56 * density);
        int initialBarColor = ZaloUi.foldHeaderColor(context, dark);
        LinearLayout body = new LinearLayout(context) {
            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                View left = getChildAt(0);
                if (left != null && left.getVisibility() == View.VISIBLE) {
                    int width = View.MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
                    if (width > 0) left.getLayoutParams().width = FoldMessages.listColumnWidth(this, width);
                }
                super.onMeasure(widthSpec, heightSpec);
            }
        };
        screen.removeView(scroll);
        screen.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout sidebar = new LinearLayout(context);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setBackgroundColor(ZaloUi.surface(context, dark));
        android.widget.ScrollView menu = new android.widget.ScrollView(context);
        LinearLayout categories = new LinearLayout(context);
        categories.setOrientation(LinearLayout.VERTICAL);
        menu.addView(categories);
        sidebar.addView(menu, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView version = new TextView(context);
        version.setText("Zen " + ZenLog.bundleVersion());
        version.setTextColor(ZaloUi.secondaryText(dark));
        version.setTextSize(12);
        version.setPaddingRelative(inset, inset, inset, inset);
        sidebar.addView(version);
        addWideZaloDock(page, sidebar, context);
        body.addView(sidebar, new LinearLayout.LayoutParams(0, -1));
        View divider = new View(context);
        divider.setBackgroundColor(ZaloUi.divider(context, dark));
        body.addView(divider, new LinearLayout.LayoutParams(1, -1));
        LinearLayout detail = new LinearLayout(context);
        detail.setOrientation(LinearLayout.VERTICAL);
        detail.setBackgroundColor(ZaloUi.surface(context, dark));
        TextView detailTitle = new TextView(context);
        detailTitle.setTextColor(0xFFFFFFFF);
        detailTitle.setTextSize(16);
        detailTitle.setTypeface(CustomFont.forMessageModule(context,
            android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)));
        detailTitle.setGravity(android.view.Gravity.CENTER_VERTICAL);
        detailTitle.setPaddingRelative(inset, 0, inset, 0);
        detailTitle.setBackgroundColor(initialBarColor);
        detailTitle.setVisibility(View.GONE);
        detail.addView(detailTitle, new LinearLayout.LayoutParams(-1, headerHeight));
        detail.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        android.widget.FrameLayout emptyDetail = new android.widget.FrameLayout(context);
        emptyDetail.setBackgroundColor(ZaloUi.surface(context, dark));
        boolean[] wide = {false};
        int[] currentGroup = {-1};
        Runnable[] clearSelection = new Runnable[1];
        var rightColumn = app.template.extension.zalo.messages.FoldReturnSwipe.detail(detail, emptyDetail,
            () -> wide[0] && currentGroup[0] >= 0, () -> clearSelection[0].run());
        body.addView(rightColumn, new LinearLayout.LayoutParams(0, -1, 1));

        java.util.List<View> rows = new java.util.ArrayList<>();
        java.util.List<Integer> groups = new java.util.ArrayList<>();
        java.util.List<Integer> visibility = new java.util.ArrayList<>();
        java.util.List<android.widget.Button> buttons = new java.util.ArrayList<>();
        java.util.function.IntConsumer select = group -> {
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
            boolean hasSelection = group >= 0;
            detailTitle.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
            scroll.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
            if (hasSelection) detailTitle.setText(buttons.get(group).getText());
            rightColumn.setDetailVisible(hasSelection);
            if (hasSelection && currentGroup[0] != group) {
                app.template.extension.zalo.messages.FoldReturnSwipe.slideIn(detail);
            }
            currentGroup[0] = group;
            scroll.scrollTo(0, 0);
        };
        clearSelection[0] = () -> select.accept(-1);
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
                button.setText(section);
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
        TextView phoneVersion = new TextView(context);
        phoneVersion.setText(version.getText());
        phoneVersion.setTextColor(ZaloUi.secondaryText(dark));
        phoneVersion.setTextSize(12);
        phoneVersion.setGravity(android.view.Gravity.CENTER);
        phoneVersion.setPaddingRelative(inset, inset, inset, inset);
        list.addView(phoneVersion);
        java.util.Map<String, String> notes = vietnamese
            ? java.util.Map.of(
                "Blur nhẹ", "Làm mờ thanh avatar, thanh tab và dock nổi.",
                "Chặn @All trong nhóm đã tắt thông báo", "Ẩn thông báo @All từ các nhóm đã tắt thông báo.",
                "Thanh tab tùy chỉnh", "Bật tab phân loại, màu nhãn và cử chỉ chuyển tab của Zen.",
                "Viền avatar", "Tùy chỉnh vị trí và màu viền sao băng.")
            : java.util.Map.of(
                "Light blur", "Softens the avatar header, tab bar, and floating dock.",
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
        int originalPadding = title.getPaddingStart();
        java.util.function.Consumer<Boolean> layout = expanded -> {
            sidebar.setVisibility(expanded ? View.VISIBLE : View.GONE);
            phoneVersion.setVisibility(expanded ? View.GONE : View.VISIBLE);
            divider.setVisibility(expanded ? View.VISIBLE : View.GONE);
            back.setVisibility(expanded ? View.GONE : View.VISIBLE);
            title.setPaddingRelative(expanded ? inset : originalPadding, title.getPaddingTop(),
                title.getPaddingEnd(), title.getPaddingBottom());
            if (wide[0] == expanded) return;
            ((ViewGroup) bar.getParent()).removeView(bar);
            if (expanded) {
                bar.setBackgroundColor(initialBarColor);
                screen.setBackgroundColor(initialBarColor);
                if (title instanceof TextView heading) {
                    heading.setTextColor(0xFFFFFFFF);
                    heading.setTextSize(16);
                    heading.setTypeface(CustomFont.forMessageModule(context, android.graphics.Typeface.create(
                        android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)));
                }
                sidebar.addView(bar, 0, new LinearLayout.LayoutParams(-1, headerHeight));
            } else {
                bar.setBackground(originalBarBackground);
                screen.setBackground(originalScreenBackground);
                screen.addView(bar, 0, originalBarParams);
            }
            if (support != null) {
                ((ViewGroup) support.getParent()).removeView(support);
                LinearLayout destination = expanded ? sidebar : screen;
                int position = expanded ? 1 : screen.indexOfChild(body);
                LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-1, -2);
                if (expanded) {
                    placement.setMarginStart(inset);
                    placement.setMarginEnd(inset);
                }
                destination.addView(support, position, placement);
            }
            originalLabels.forEach((label, original) -> {
                if (!expanded) {
                    label.setText(original);
                    label.setMaxLines(1);
                    return;
                }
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
            if (expanded) {
                if (emptyDetail.getChildCount() == 0) {
                    FoldMessages.EmptyArtwork artwork = FoldMessages.createEmptyArtwork(sidebar);
                    if (artwork != null) emptyDetail.addView(artwork, new android.widget.FrameLayout.LayoutParams(-1, -1));
                }
                for (int i = 0; i < rows.size(); i++) visibility.set(i, rows.get(i).getVisibility());
                select.accept(-1);
            } else {
                detailTitle.setVisibility(View.GONE);
                detail.clearAnimation();
                rightColumn.setDetailVisible(true);
                scroll.setVisibility(View.VISIBLE);
                for (int i = 0; i < rows.size(); i++) rows.get(i).setVisibility(visibility.get(i));
            }
            for (View item : rows) {
                if (!"zen-call-settings".equals(item.getTag())) continue;
                LinearLayout call = (LinearLayout) item;
                call.getChildAt(0).setVisibility(expanded ? View.GONE : View.VISIBLE);
                call.getChildAt(1).setVisibility(expanded ? View.VISIBLE : View.GONE);
            }
            wide[0] = expanded;
        };
        layout.accept(ZenPrefs.bool(context, ZenPrefs.FOLD_MESSAGES, false)
            && context.getResources().getConfiguration().screenWidthDp >= 600);
        screen.getViewTreeObserver().addOnPreDrawListener(() -> {
            int width = screen.getWidth();
            if (width <= 0) return true;
            boolean expanded = ZenPrefs.bool(context, ZenPrefs.FOLD_MESSAGES, false)
                && width >= Math.round(600 * screen.getResources().getDisplayMetrics().density);
            if (wide[0] == expanded) return true;
            layout.accept(expanded);
            screen.requestLayout();
            return false;
        });
        page.setOnKeyListener((dialog, keyCode, event) -> {
            if (keyCode != android.view.KeyEvent.KEYCODE_BACK || !wide[0] || currentGroup[0] < 0) return false;
            if (event.getAction() == android.view.KeyEvent.ACTION_UP && !event.isCanceled()) {
                detail.clearAnimation();
                if (app.template.extension.zalo.messages.ThanosEffect.isEnabled(context)) {
                    app.template.extension.zalo.messages.ThanosEffect.animateBackSurface(detail);
                    clearSelection[0].run();
                } else {
                    rightColumn.closeDetail();
                }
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

    private static String sidebarIcon(String section) {
        switch (section) {
            case "Cuộc gọi": case "Calls": return "call";
            case "Giao diện": case "Appearance": return "device_unknown";
            case "Thanh điều hướng": case "Navigation": case "Thanh Dock": case "Dock": return "grid_view";
            case "Trò chuyện": case "Chat": return "chat";
            case "Âm thanh": case "Sounds": return "speaker";
            case "Gỡ lỗi": case "Debugging": return "info_circle";
            case "Beta": return "star";
            default: return "setting";
        }
    }

    private static String wideNoteKey(String label) {
        if (label.startsWith("Liquid Glass  ")) return "Liquid Glass";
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
            app.template.extension.zalo.call.RecordingRetention.choose(view.getContext(), () ->
                ZaloUi.rowTitle(retention).setText(retentionTitle + " · " +
                    app.template.extension.zalo.call.RecordingRetention.label(context))));
        list.addView(retention);
        LinearLayout modes = new LinearLayout(context);
        modes.setOrientation(LinearLayout.VERTICAL);
        ZaloUi.toggleRow(list, context, vietnamese ? "Ghi âm cuộc gọi" : "Call recording", "call",
            prefs.getBoolean(ZenPrefs.CALL_RECORDING, true), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZenPrefs.CALL_RECORDING, checked).apply();
                modes.setVisibility(checked ? View.VISIBLE : View.GONE);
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
        addRecordingModeToggles(automatic, modes, context, prefs, true, darkMode,
            vietnamese ? "Gọi video" : "Video calls");
        modes.setVisibility(prefs.getBoolean(ZenPrefs.CALL_RECORDING, true) ? View.VISIBLE : View.GONE);
        list.addView(modes);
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
        ZaloUi.addGroup(list, context, vietnamese ? "Gỡ lỗi" : "Debugging", darkMode);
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

    private static android.widget.CompoundButton appearanceToggle(LinearLayout list, Context context,
            String label, String icon, boolean checked, boolean darkMode,
            android.widget.CompoundButton.OnCheckedChangeListener listener) {
        ViewGroup wrapper = (ViewGroup) ZaloUi.toggleRow(list, context, label, icon, checked, darkMode, listener);
        ViewGroup row = (ViewGroup) wrapper.getChildAt(0);
        return (android.widget.CompoundButton) row.getChildAt(row.getChildCount() - 1);
    }

}
