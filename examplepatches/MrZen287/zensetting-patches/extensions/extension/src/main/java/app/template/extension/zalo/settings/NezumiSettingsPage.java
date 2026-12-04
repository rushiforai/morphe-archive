package app.template.extension.zalo.settings;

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
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.OnlineStatus;
import app.template.extension.zalo.messages.MessagesTab;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.navigation.DiscoveryTab;
import app.template.extension.zalo.navigation.ConversationFolders;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.sound.CustomSounds;
import app.template.extension.zalo.ui.ZaloUi;

/** The Nezumi's Settings entry row and the full-screen settings page it opens. */
public final class NezumiSettingsPage {
    private NezumiSettingsPage() { }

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

    public static final String PERSONAL_SHORTCUTS_TAG = "zen_personal_shortcuts";

    public static void attachPersonal(View root) {
        if (!(root instanceof LinearLayout)) return;
        LinearLayout list = (LinearLayout) root;
        if (list.getOrientation() != LinearLayout.VERTICAL ||
                list.findViewWithTag(PERSONAL_SHORTCUTS_TAG) != null) return;
        Context context = list.getContext();
        app.template.extension.zalo.call.RecordingRetention.check(ZaloEnv.activityOf(context));
        View row = ZaloUi.row(context, "Zen Setting", ZaloUi.gearIcon(context), true,
            ZaloUi.isDarkMode(context, list), null, 49);
        row.setTag("zen_pro_personal");
        row.setOnClickListener(view -> show(context, ZaloUi.isDarkMode(context, row),
            new EntryState(FEATURE_ZELDRIS | FEATURE_TYPING | FEATURE_READ_RECEIPTS |
                FEATURE_DELIVERY_RECEIPTS | FEATURE_RECALLED_MESSAGES | FEATURE_DISCOVERY |
                FEATURE_ONLINE_STATUS | FEATURE_CUSTOM_FONT | FEATURE_CUSTOM_SOUNDS |
                FEATURE_CALL_RECORDING | FEATURE_CALL_BACKGROUND | FEATURE_AVATAR_COMET | FEATURE_BUG_LOG | registeredFeatures)));
        int recyclerId = context.getResources().getIdentifier("recyclerView", "id", context.getPackageName());
        View recycler = recyclerId == 0 ? null : list.findViewById(recyclerId);
        View menu = recycler;
        if (recycler != null && recycler.getVisibility() == View.GONE) {
            for (int index = 0; index < list.getChildCount(); index++) {
                View child = list.getChildAt(index);
                if ("com.zing.zalo.ui.maintab.me.TabMeZinstantView".equals(child.getClass().getName())) {
                    menu = child;
                    break;
                }
            }
        }
        if (menu == null || menu.getParent() != list ||
                !(menu.getLayoutParams() instanceof LinearLayout.LayoutParams)) return;
        LinearLayout.LayoutParams menuParams = (LinearLayout.LayoutParams) menu.getLayoutParams();
        menuParams.height = 0;
        menuParams.weight = 1;
        menu.setLayoutParams(menuParams);
        LinearLayout shortcuts = new LinearLayout(context);
        shortcuts.setOrientation(LinearLayout.VERTICAL);
        shortcuts.setTag(PERSONAL_SHORTCUTS_TAG);
        shortcuts.addView(row, new LinearLayout.LayoutParams(-1, -2));
        list.addView(shortcuts, list.indexOfChild(menu) + 1, new LinearLayout.LayoutParams(-1, -2));
        attachPersonalGear(list, row);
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
                target.setContentDescription("Zen Setting");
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
                if (fallback.getVisibility() != View.GONE) fallback.setVisibility(View.GONE);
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
        SharedPreferences prefs = NezumiPrefs.of(context);
        if ((features & FEATURE_CUSTOM_FONT) != 0) CustomFont.trackForRestart(context);
        Map<String, Object> restartSnapshot = RestartPrompt.snapshot();
        Dialog page = ZaloUi.page(context, "Zen Setting", darkMode);
        boolean[] liquidGlassChanged = { false };
        boolean[] discoveryChanged = { false };
        boolean originalStockAppearance = NezumiPrefs.stockAppearance(context);
        page.setOnDismissListener(dialog -> {
            if (originalStockAppearance != NezumiPrefs.stockAppearance(context)) {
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
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        ZenSupport.addRow(list, context, darkMode);
        addPatchInfo(list, context, darkMode, vietnamese);
        app.template.extension.zalo.update.ZenUpdateNotice.attach(list, context, darkMode, vietnamese);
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
            addRecordingSettings(inlineRecordings, context, darkMode, vietnamese);
            recordingGroup.addView(inlineRecordings);
            recordingGroup.setTag("zen-call-settings");
            list.addView(recordingGroup);
        }

        boolean hasGlassSettings = NezumiLog.hasApplied(Patch.LIQUID_GLASS_NAVIGATION_BAR);
        boolean hasAppIcon = NezumiLog.hasApplied(Patch.CUSTOM_APP_ICON);
        boolean hasMentionAll = "installed".equals(app.template.extension.zalo.chat.MuteMentionAll.installedMarker());
        if (hasGlassSettings || hasAppIcon || hasMentionAll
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
                        NezumiPrefs.enableStockAppearance(context);
                        page.dismiss();
                        return;
                    }
                    prefs.edit().putBoolean(NezumiPrefs.STOCK_APPEARANCE, false).apply();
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
            boolean blur = prefs.getBoolean(NezumiPrefs.SOFT_BLUR, true);
            boolean glass = prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_ENABLED, false) && !blur;
            android.widget.CompoundButton[] modes = new android.widget.CompoundButton[2];
            LinearLayout options = new LinearLayout(context);
            options.setOrientation(LinearLayout.VERTICAL);
            String[] keys = {NezumiPrefs.LIQUID_GLASS_NAV, NezumiPrefs.LIQUID_GLASS_CHAT,
                NezumiPrefs.LIQUID_GLASS_TABS, NezumiPrefs.LIQUID_GLASS_MESSAGES};
            android.widget.CompoundButton[] toggles = new android.widget.CompoundButton[keys.length];
            boolean[] syncingModes = {false};
            modes[1] = appearanceToggle(effects, context, "Zen mập mờ", "magic_stick", blur, darkMode,
                (button, checked) -> {
                    if (syncingModes[0]) return;
                    SharedPreferences.Editor edit = prefs.edit().putBoolean(NezumiPrefs.SOFT_BLUR, checked);
                    if (checked) edit.putBoolean(NezumiPrefs.LIQUID_GLASS_ENABLED, false);
                    edit.apply();
                    syncingModes[0] = true;
                    if (checked) modes[0].setChecked(false);
                    setAppearanceOptions(options, modes[0].isChecked(), prefs, keys, toggles);
                    syncingModes[0] = false;
                    liquidGlassChanged[0] = true;
                });
            modes[0] = appearanceToggle(effects, context, "Liquid Glass", "magic_stick", glass, darkMode,
                (button, checked) -> {
                    if (syncingModes[0]) return;
                    SharedPreferences.Editor edit = prefs.edit().putBoolean(NezumiPrefs.LIQUID_GLASS_ENABLED, checked);
                    if (checked) edit.putBoolean(NezumiPrefs.SOFT_BLUR, false);
                    edit.apply();
                    syncingModes[0] = true;
                    if (checked) modes[1].setChecked(false);
                    setAppearanceOptions(options, checked, prefs, keys, toggles);
                    syncingModes[0] = false;
                    liquidGlassChanged[0] = true;
                });
            android.widget.TextView glassTitle = ZaloUi.rowTitle((View) modes[0].getParent().getParent());
            if (glassTitle != null) {
                String suffix = vietnamese ? "Thử nghiệm" : "Experimental";
                android.text.SpannableString title = new android.text.SpannableString("Liquid Glass  " + suffix);
                title.setSpan(new android.text.style.ForegroundColorSpan(darkMode ? 0xFFFF6969 : 0xFFD12532),
                    title.length() - suffix.length(), title.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                glassTitle.setText(title);
            }
            String[] labels = vietnamese ? new String[]{"Dock", "Chat", "Thanh tab", "Tin nhắn"}
                : new String[]{"Dock", "Chat", "Tab bar", "Messages"};
            String[] icons = {"magic_stick", "chat", "grid_view", "chat"};
            for (int index = 0; index < keys.length; index++) {
                String key = keys[index];
                toggles[index] = appearanceToggle(options, context, labels[index], icons[index], glass && prefs.getBoolean(key, true), darkMode,
                    (button, checked) -> {
                        if (syncingModes[0]) return;
                        prefs.edit().putBoolean(key, checked).apply();
                        liquidGlassChanged[0] = true;
                    });
            }
            View customize = ZaloUi.row(context, vietnamese ? "Tùy chỉnh kính lỏng" : "Customize Liquid Glass",
                ZaloUi.gearIcon(context), true, darkMode, null);
            customize.setOnClickListener(view ->
                app.template.extension.zalo.navigation.LiquidGlassDialog.show(context, darkMode, vietnamese, () -> {}));
            options.addView(customize);
            effects.addView(options);
            setAppearanceOptions(options, glass, prefs, keys, toggles);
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
                prefs.getBoolean(NezumiPrefs.TRUE_BLACK_CALL_SCREEN, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.TRUE_BLACK_CALL_SCREEN, checked).apply());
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
            boolean hidden = prefs.getBoolean(NezumiPrefs.HIDE_DISCOVERY, true)
                || (zeldris && app.zeldrisho.zalo.extension.ZeldrisSettings.isDiscoveryHidden(context));
            ZaloUi.toggleRow(list, context, discoveryLabel, "grid_view", hidden, darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(NezumiPrefs.HIDE_DISCOVERY, checked).apply();
                    if (zeldris) app.zeldrisho.zalo.extension.ZeldrisSettings.setDiscoveryHidden(context, checked);
                    discoveryChanged[0] = true;
                });
        }
        if (hasChatFeatures) ZaloUi.addGroup(list, context, vietnamese ? "Trò chuyện" : "Chat", darkMode);
        if ((features & FEATURE_ONLINE_STATUS) != 0) {
            View onlineItem = ZaloUi.toggleRow(list, context, onlineLabel, "user_status",
                prefs.getBoolean(NezumiPrefs.HIDE_ONLINE_STATUS, false), darkMode, (button, checked) -> {
                if (prefs.getBoolean(NezumiPrefs.HIDE_ONLINE_STATUS, false) == checked) return;
                boolean originalSharing = OnlineStatus.originalOnlineSharing();
                boolean hasSavedSharing = prefs.contains(NezumiPrefs.SAVED_ONLINE_SHARING);
                boolean savedSharing = hasSavedSharing ? prefs.getBoolean(NezumiPrefs.SAVED_ONLINE_SHARING, true) : originalSharing;
                prefs.edit().putBoolean(NezumiPrefs.HIDE_ONLINE_STATUS, checked).apply();
                try {
                    if (checked) {
                        if (!hasSavedSharing) {
                            prefs.edit().putBoolean(NezumiPrefs.SAVED_ONLINE_SHARING, originalSharing).apply();
                        }
                        OnlineStatus.applyOriginalOnlineSharing(false);
                    } else {
                        OnlineStatus.applyOriginalOnlineSharing(savedSharing);
                        prefs.edit().remove(NezumiPrefs.SAVED_ONLINE_SHARING).apply();
                    }
                    OnlineStatus.publishOnlineState(103);
                } catch (LinkageError | RuntimeException failure) {
                    NezumiLog.e(Patch.VIEW_ONLINE_STATUS_PRIVATELY, "NezumiSettingsPage", "online status toggle failed, reverted", failure);
                    OnlineStatus.applyOriginalOnlineSharing(originalSharing);
                    prefs.edit().putBoolean(NezumiPrefs.HIDE_ONLINE_STATUS, !checked).apply();
                    button.setChecked(!checked);
                    Toast.makeText(context, vietnamese ? "Không thể cập nhật trạng thái kết nối" :
                        "Unable to update connection status", Toast.LENGTH_SHORT).show();
                }
            });
            onlineItem.setVisibility(OnlineStatus.isOnlinePatchAvailable() ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_TYPING) != 0) {
            ZaloUi.toggleRow(list, context, typingLabel, "more_horizontal", prefs.getBoolean(NezumiPrefs.HIDE_TYPING, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_TYPING, checked).apply());
        }
        if ((features & FEATURE_READ_RECEIPTS) != 0) {
            LinearLayout readGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] markAsReadItem = { null };
            ZaloUi.toggleRow(readGroup, context, readLabel, "read_message", prefs.getBoolean(NezumiPrefs.HIDE_READ_RECEIPTS, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_READ_RECEIPTS, checked).apply();
                if (markAsReadItem[0] != null) ZaloUi.setChildRowVisible(list, markAsReadItem[0], checked, true);
            });
            markAsReadItem[0] = ZaloUi.toggleRow(readGroup, context, markAsReadLabel, "bubble_multiselect",
                prefs.getBoolean(NezumiPrefs.SHOW_MARK_AS_READ_BUTTON, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.SHOW_MARK_AS_READ_BUTTON, checked).apply());
            markAsReadItem[0].setVisibility(prefs.getBoolean(NezumiPrefs.HIDE_READ_RECEIPTS, false) ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_DELIVERY_RECEIPTS) != 0) {
            ZaloUi.toggleRow(list, context, deliveryLabel, "check_circle", prefs.getBoolean(NezumiPrefs.HIDE_DELIVERY_RECEIPTS, false),
                darkMode, (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_DELIVERY_RECEIPTS, checked).apply());
        }
        if ((features & FEATURE_RECALLED_MESSAGES) != 0) {
            ZaloUi.toggleRow(list, context, recalledMessagesLabel, "recall",
                prefs.getBoolean(NezumiPrefs.KEEP_RECALLED_MESSAGES, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.KEEP_RECALLED_MESSAGES, checked).apply();
                NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "NezumiSettingsPage", "setting keep_recalled_messages=" + checked);
            });
        }
        if ((features & FEATURE_CUSTOM_SOUNDS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Âm thanh" : "Sounds", darkMode);
            addSoundRows(list, context, CustomSounds.NOTIFICATION, "notif",
                vietnamese ? "Âm báo tin nhắn" : "Notification sound", darkMode, vietnamese);
            addSoundRows(list, context, CustomSounds.RINGTONE, "call",
                vietnamese ? "Nhạc chuông cuộc gọi" : "Incoming-call ringtone", darkMode, vietnamese);
        }
        if ((features & FEATURE_BUG_LOG) != 0 && NezumiLog.isAvailable()) {
            addBugLogRows(list, context, darkMode, vietnamese);
        }
        ZaloUi.trimGroupDividers(list);

        configureWideSettings(list, context, darkMode, vietnamese);
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static void addAvatarSettings(LinearLayout list, Context context, boolean dark, boolean vietnamese,
            SharedPreferences prefs, boolean[] changed) {
        LinearLayout locations = new LinearLayout(context);
        locations.setOrientation(LinearLayout.VERTICAL);
        LinearLayout sources = new LinearLayout(context);
        sources.setOrientation(LinearLayout.VERTICAL);
        ZaloUi.toggleRow(list, context, vietnamese ? "Avatar tùy chỉnh" : "Custom avatar", "user_status",
            prefs.getBoolean(NezumiPrefs.CUSTOM_AVATAR, true), dark, (button, enabled) -> {
                prefs.edit().putBoolean(NezumiPrefs.CUSTOM_AVATAR, enabled).apply();
                locations.setVisibility(enabled ? View.VISIBLE : View.GONE);
                changed[0] = true;
            });
        list.addView(locations);
        locations.setVisibility(prefs.getBoolean(NezumiPrefs.CUSTOM_AVATAR, true) ? View.VISIBLE : View.GONE);
        ZaloUi.toggleRow(locations, context, vietnamese ? "Avatar trên thanh tiêu đề" : "Conversation header avatar",
            "chat", prefs.getBoolean(NezumiPrefs.CHAT_HEADER_AVATAR, true), dark, (button, enabled) -> {
                prefs.edit().putBoolean(NezumiPrefs.CHAT_HEADER_AVATAR, enabled).apply();
                changed[0] = true;
            });
        ZaloUi.toggleRow(locations, context, vietnamese ? "Avatar ngoài màn hình chat" : "Messages tab avatar",
            "user_status", prefs.getBoolean(NezumiPrefs.MESSAGES_AVATAR, true), dark, (button, enabled) -> {
                prefs.edit().putBoolean(NezumiPrefs.MESSAGES_AVATAR, enabled).apply();
                sources.setVisibility(enabled ? View.VISIBLE : View.GONE);
                changed[0] = true;
            });
        locations.addView(sources);
        sources.setVisibility(prefs.getBoolean(NezumiPrefs.MESSAGES_AVATAR, true) ? View.VISIBLE : View.GONE);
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
            option.setPaddingRelative(Math.max(0, Math.round(58 * density) - option.getCompoundPaddingStart()),
                0, Math.round(16 * density), 0);
            source.addView(option, new android.widget.RadioGroup.LayoutParams(-1, -2));
        }
        sources.addView(source);
        View picker = ZaloUi.row(context, vietnamese ? "Chọn ảnh GIF" : "Choose GIF",
            ZaloUi.zdsIcon(context, "user_status", dark), true, dark, null);
        sources.addView(picker);
        picker.setOnClickListener(view -> app.template.extension.zalo.navigation.HeaderAvatarGif.showOptions(view, () -> {}));
        boolean useGif = prefs.getBoolean(NezumiPrefs.MESSAGES_AVATAR_GIF, true);
        picker.setVisibility(useGif ? View.VISIBLE : View.GONE);
        source.check(useGif ? gif.getId() : original.getId());
        source.setOnCheckedChangeListener((group, selected) -> {
            boolean animated = selected == gif.getId();
            prefs.edit().putBoolean(NezumiPrefs.MESSAGES_AVATAR_GIF, animated).apply();
            picker.setVisibility(animated ? View.VISIBLE : View.GONE);
        });
    }

    private static void configureWideSettings(LinearLayout list, Context context, boolean dark, boolean vietnamese) {
        android.widget.ScrollView scroll = (android.widget.ScrollView) list.getParent();
        LinearLayout screen = (LinearLayout) scroll.getParent();
        LinearLayout bar = (LinearLayout) screen.getChildAt(0);
        View back = bar.getChildAt(0);
        View title = bar.getChildAt(1);
        int inset = Math.round(16 * context.getResources().getDisplayMetrics().density);
        int width = Math.round(230 * context.getResources().getDisplayMetrics().density);
        LinearLayout body = new LinearLayout(context);
        screen.removeView(scroll);
        screen.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout sidebar = new LinearLayout(context);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setBackgroundColor(ZaloUi.dialogColor(context, dark));
        android.widget.ScrollView menu = new android.widget.ScrollView(context);
        LinearLayout categories = new LinearLayout(context);
        categories.setOrientation(LinearLayout.VERTICAL);
        menu.addView(categories);
        sidebar.addView(menu, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView version = new TextView(context);
        version.setText("Zen " + NezumiLog.bundleVersion());
        version.setTextColor(dark ? 0xFFA3A9B1 : 0xFF526782);
        version.setPadding(inset, inset, inset, inset);
        sidebar.addView(version);
        body.addView(sidebar, new LinearLayout.LayoutParams(width, -1));
        View divider = new View(context);
        divider.setBackgroundColor(dark ? 0xFF384658 : 0xFFDFE6EF);
        body.addView(divider, new LinearLayout.LayoutParams(1, -1));
        body.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1));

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
                buttons.get(i).setTypeface(null, i == group ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
                buttons.get(i).setBackgroundColor(i == group ? (dark ? 0xFF243B56 : 0xFFEDF5FF) : 0x00000000);
            }
            scroll.scrollTo(0, 0);
        };
        int group = -1;
        for (int i = 0; i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            boolean heading = "zen-section-title".equals(row.getTag());
            if (heading || group == -1) {
                group++;
                int index = group;
                android.widget.Button button = new android.widget.Button(context, null, android.R.attr.borderlessButtonStyle);
                button.setAllCaps(false);
                button.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                button.setTextColor(dark ? 0xFFE8EFFA : 0xFF152131);
                button.setText(heading ? ((TextView) row).getText() : vietnamese ? "Tổng quan" : "Overview");
                button.setOnClickListener(view -> select.accept(index));
                categories.addView(button, new LinearLayout.LayoutParams(-1, -2));
                buttons.add(button);
            }
            rows.add(row);
            groups.add(group);
            visibility.add(row.getVisibility());
        }
        if (!buttons.isEmpty()) {
            View overview = buttons.get(0);
            categories.removeView(overview);
            categories.addView(overview);
        }
        java.util.Map<String, String> notes = vietnamese
            ? java.util.Map.of(
                "Zen mập mờ", "Làm mờ nhẹ nền thanh tab và thanh điều hướng.",
                "Liquid Glass", "Bật hiệu ứng kính lỏng và các tùy chọn đi kèm.",
                "Chặn @All trong nhóm đã tắt thông báo", "Ẩn thông báo @All từ các nhóm đã tắt thông báo.",
                "Thanh tab tùy chỉnh", "Bật tab phân loại, màu nhãn và cử chỉ chuyển tab của Zen.",
                "Viền avatar", "Tùy chỉnh vị trí và màu viền sao băng.")
            : java.util.Map.of(
                "Zen mập mờ", "Apply a light blur to the tab bar and dock.",
                "Liquid Glass", "Enable Liquid Glass and its options.",
                "Block @All in muted chats", "Hide @All alerts from muted chats.",
                "Custom tab bar", "Enable Zen categories, label colors, and tab gestures.",
                "Avatar borders", "Choose where avatar borders appear and change their color.");
        notes = new java.util.HashMap<>(notes);
        if (vietnamese) {
            notes.put("Xem tất cả bản ghi", "Mở thư viện để nghe, tìm, lọc hoặc chia sẻ bản ghi.");
            notes.put("Tự xóa bản ghi", "Chọn thời gian lưu trước khi tự xóa.");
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
        boolean[] wide = {false};
        int originalPadding = title.getPaddingStart();
        java.util.function.Consumer<Boolean> layout = expanded -> {
            sidebar.setVisibility(expanded ? View.VISIBLE : View.GONE);
            divider.setVisibility(expanded ? View.VISIBLE : View.GONE);
            back.setVisibility(expanded ? View.GONE : View.VISIBLE);
            title.setPaddingRelative(expanded ? inset : originalPadding, title.getPaddingTop(),
                title.getPaddingEnd(), title.getPaddingBottom());
            if (wide[0] == expanded) return;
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
                for (int i = 0; i < rows.size(); i++) visibility.set(i, rows.get(i).getVisibility());
                select.accept(buttons.size() > 1 ? 1 : 0);
            } else {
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
        layout.accept(context.getResources().getConfiguration().screenWidthDp >= 600);
        screen.addOnLayoutChangeListener((view, l, t, r, b, ol, ot, or, ob) ->
            layout.accept(r - l >= Math.round(600 * context.getResources().getDisplayMetrics().density)));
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

    private static void addPatchInfo(LinearLayout list, Context context, boolean dark, boolean vietnamese) {
        float density = context.getResources().getDisplayMetrics().density;
        int inset = Math.round(14 * density);
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(inset, inset, inset, inset);
        android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(Math.round(13 * density));
        background.setStroke(Math.max(1, Math.round(density)), dark ? 0xFF354252 : 0xFFE2E8F0);
        card.setBackground(background);

        String version = NezumiLog.bundleVersion();
        String title = vietnamese ? "Thông tin bản vá" : "Patch information";
        android.widget.TextView heading = new android.widget.TextView(context);
        heading.setTextSize(15);
        heading.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        heading.setTextColor(dark ? 0xFFEFF5FF : 0xFF152131);
        if (!android.text.TextUtils.isEmpty(version) && !"unknown".equals(version)) {
            String full = title + "  ·  Zen " + version;
            android.text.SpannableString styled = new android.text.SpannableString(full);
            styled.setSpan(new android.text.style.ForegroundColorSpan(ZaloUi.accentColor(dark)),
                title.length() + 5, full.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            heading.setText(styled);
        } else {
            heading.setText(title);
        }
        card.addView(heading);

        String appVersion = null;
        try {
            appVersion = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {}
        String abi = android.os.Build.SUPPORTED_ABIS.length == 0 ? "" : android.os.Build.SUPPORTED_ABIS[0];
        if ("arm64-v8a".equals(abi)) abi = "ARM64";
        android.widget.TextView detail = new android.widget.TextView(context);
        detail.setTextSize(13);
        detail.setTextColor(dark ? 0xFFB6C3D3 : 0xFF58697D);
        detail.setPadding(0, Math.round(5 * density), 0, 0);
        detail.setText("Zalo" + (appVersion == null ? "" : " " + appVersion)
            + (abi.isEmpty() ? "" : " · Android " + abi));
        card.addView(detail);

        LinearLayout.LayoutParams position = new LinearLayout.LayoutParams(-1, -2);
        position.setMargins(inset, Math.round(10 * density), inset, inset);
        list.addView(card, position);
    }

    private static void showRecordingSettings(Context context, boolean darkMode, boolean vietnamese) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Bản ghi cuộc gọi" : "Call recordings", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        addRecordingSettings(list, context, darkMode, vietnamese);
        ZenSupport.addRow(list, context, darkMode);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static void addRecordingSettings(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        SharedPreferences prefs = NezumiPrefs.of(context);
        View library = ZaloUi.row(context, vietnamese ? "Xem tất cả bản ghi" : "View all recordings",
            ZaloUi.zdsIcon(context, "grid_view", darkMode), true, darkMode, null);
        library.setOnClickListener(view -> {
            android.app.Activity activity = ZaloEnv.activityOf(context);
            if (activity != null) app.template.extension.zalo.call.RecordingLibrary.openAll(activity);
        });
        list.addView(library);
        View retention = ZaloUi.row(context,
            "Tự xóa bản ghi · " + app.template.extension.zalo.call.RecordingRetention.label(context),
            ZaloUi.zdsIcon(context, "call", darkMode), true, darkMode, null);
        retention.setOnClickListener(view -> {
            android.app.Activity activity = ZaloEnv.activityOf(context);
            if (activity != null) app.template.extension.zalo.call.RecordingRetention.choose(activity);
        });
        list.addView(retention);
        LinearLayout modes = new LinearLayout(context);
        modes.setOrientation(LinearLayout.VERTICAL);
        ZaloUi.toggleRow(list, context, vietnamese ? "Ghi âm cuộc gọi" : "Call recording", "call",
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING, true), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING, checked).apply();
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
        modes.setVisibility(prefs.getBoolean(NezumiPrefs.CALL_RECORDING, true) ? View.VISIBLE : View.GONE);
        list.addView(modes);
    }

    private static void addRecordingModeToggles(LinearLayout automatic, LinearLayout manual,
            Context context, SharedPreferences prefs, boolean video, boolean darkMode, String label) {
        NezumiPrefs.RecordingMode mode = NezumiPrefs.recordingMode(prefs, video);
        android.widget.CompoundButton autoToggle = appearanceToggle(automatic, context, label, "call",
            mode == NezumiPrefs.RecordingMode.AUTO, darkMode, null);
        android.widget.CompoundButton manualToggle = appearanceToggle(manual, context, label, "call",
            mode == NezumiPrefs.RecordingMode.MANUAL, darkMode, null);
        autoToggle.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                NezumiPrefs.setRecordingMode(prefs, video, NezumiPrefs.RecordingMode.AUTO);
                manualToggle.setChecked(false);
            } else if (NezumiPrefs.recordingMode(prefs, video) == NezumiPrefs.RecordingMode.AUTO) {
                NezumiPrefs.setRecordingMode(prefs, video, NezumiPrefs.RecordingMode.OFF);
            }
        });
        manualToggle.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                NezumiPrefs.setRecordingMode(prefs, video, NezumiPrefs.RecordingMode.MANUAL);
                autoToggle.setChecked(false);
            } else if (NezumiPrefs.recordingMode(prefs, video) == NezumiPrefs.RecordingMode.MANUAL) {
                NezumiPrefs.setRecordingMode(prefs, video, NezumiPrefs.RecordingMode.OFF);
            }
        });
    }

    private static void addBugLogRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        ZaloUi.addGroup(list, context, vietnamese ? "Gỡ lỗi" : "Debugging", darkMode);
        String detailedLabel = vietnamese ? "Ghi log chi tiết" : "Detailed logging";
        String detailedNote = vietnamese ? "Lỗi và sự cố luôn được ghi lại" : "Errors and crashes are always recorded";
        View detailed = ZaloUi.toggleRow(list, context, detailedLabel, "warning",
            NezumiLog.isDetailed(), darkMode, (button, checked) -> {
                if (NezumiLog.isDetailed() == checked) return;
                NezumiLog.setDetailed(context, checked);
            });
        addRowNote(ZaloUi.rowTitle(detailed), detailedLabel, detailedNote);
        String offLabel = vietnamese ? "Tắt hoàn toàn log lỗi" : "Turn off bug log completely";
        String offNote = vietnamese ? "Không ghi lại gì, kể cả sự cố" : "Nothing is recorded, not even crashes";
        View off = ZaloUi.toggleRow(list, context, offLabel, "hide",
            NezumiLog.isOff(), darkMode, (button, checked) -> {
                if (NezumiLog.isOff() == checked) return;
                NezumiLog.setOff(context, checked);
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

    private static void setAppearanceOptions(LinearLayout options, boolean enabled,
            SharedPreferences prefs, String[] keys, android.widget.CompoundButton[] toggles) {
        for (int index = 0; index < toggles.length; index++) {
            toggles[index].setChecked(enabled && prefs.getBoolean(keys[index], true));
        }
        options.setVisibility(enabled ? View.VISIBLE : View.GONE);
        setAppearanceEnabled(options, enabled);
    }

    private static void setAppearanceEnabled(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                setAppearanceEnabled(group.getChildAt(index), enabled);
            }
        }
    }
}
