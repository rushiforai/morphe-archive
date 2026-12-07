package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Obsidian Aurora Glass Control Hub for Instagram X0R.
 *
 * Hardened guarantees:
 * - Zero idle CPU (no infinite animators), zero WindowLeaked, zero Activity retention leaks.
 * - Full FLAG_SECURE enforcement when App Lock Shield is active.
 * - 100% bilingual Vietnamese / English with live 3-way language switching, diacritic-free search,
 *   category chips, 1-tap presets, collapsible accordions, interactive App Lock & Proxy studio,
 *   async IO_POOL cache cleaner, non-destructive vaults viewer, and GPL-3.0 §0/§5(d) Licenses modal.
 */
public final class InstagramSettingsDialog {
    private static final int BG_VOID_TOP = 0xFF060914;
    private static final int BG_VOID_MID = 0xFF0B1224;
    private static final int BG_VOID_BOT = 0xFF080D1B;
    private static final int BG_CARD = 0xFF121A2E;
    private static final int BG_ELEVATED = 0xFF17223B;
    private static final int BG_CHIP = 0xFF1E2942;
    private static final int BORDER_GLASS = 0x28FFFFFF;
    private static final int TEXT_PRIMARY = 0xFFF8FAFC;
    private static final int TEXT_SECONDARY = 0xFF94A3B8;
    private static final int TEXT_MUTED = 0xFF64748B;

    private static final WeakHashMap<Activity, AlertDialog> ACTIVE_DIALOGS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, AlertDialog> ACTIVE_CHILD_DIALOGS = new WeakHashMap<>();

    private InstagramSettingsDialog() {
    }

    public static void dismissForActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        dismissSafe(ACTIVE_CHILD_DIALOGS.remove(activity));
        dismissSafe(ACTIVE_DIALOGS.remove(activity));
    }

    private static void dismissSafe(AlertDialog dlg) {
        if (dlg != null) {
            try {
                if (dlg.isShowing()) {
                    dlg.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void show(final Activity activity, final Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
            return;
        }
        dismissForActivity(activity);
        InstagramSettings.init(activity);
        InstagramLogger.init(activity);

        final HubState state = new HubState();
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(makeVoidGradient());
        root.setFitsSystemWindows(true);

        final AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar)
                .setView(root)
                .create();

        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                ACTIVE_DIALOGS.remove(activity);
                dismissSafe(ACTIVE_CHILD_DIALOGS.remove(activity));
                if (onDismissCallback != null) {
                    onDismissCallback.run();
                }
            }
        });

        renderHub(activity, root, dialog, state);
        ACTIVE_DIALOGS.put(activity, dialog);
        try {
            dialog.show();
            Window w = dialog.getWindow();
            if (w != null) {
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                w.setBackgroundDrawable(makeVoidGradient());
                InstagramRuntime.applySecureFlagPolicy(w);
            }
        } catch (Throwable t) {
            ACTIVE_DIALOGS.remove(activity);
            InstagramLogger.error("SettingsDialog show failed", t);
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
        }
    }

    private static GradientDrawable makeVoidGradient() {
        return new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{BG_VOID_TOP, BG_VOID_MID, BG_VOID_BOT}
        );
    }

    private static final class HubState {
        String query = "";
        String selectedFilter = "ALL";
        final Set<InstagramPatchFeature.Section> expanded = new HashSet<>();

        HubState() {
            expanded.add(InstagramPatchFeature.Section.PRIVACY);
            expanded.add(InstagramPatchFeature.Section.ADS_AI);
            expanded.add(InstagramPatchFeature.Section.MEDIA);
        }
    }

    private static void renderHub(
            final Activity activity,
            final LinearLayout root,
            final AlertDialog dialog,
            final HubState state
    ) {
        root.removeAllViews();
        final float dp = activity.getResources().getDisplayMetrics().density;
        final int accent = InstagramSettings.getAccentColorInt();

        // 1. Hero Header
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(dp, 16), dp(dp, 16), dp(dp, 16), dp(dp, 10));

        TextView badge = new TextView(activity);
        badge.setText("X0R");
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(dp, 10), dp(dp, 6), dp(dp, 10), dp(dp, 6));
        GradientDrawable badgeBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF833AB4, accent, 0xFFF77737}
        );
        badgeBg.setCornerRadius(dp(dp, 10));
        badge.setBackground(badgeBg);
        header.addView(badge);

        LinearLayout titleBox = new LinearLayout(activity);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = dp(dp, 10);
        titleBox.setLayoutParams(titleLp);

        TextView title = new TextView(activity);
        title.setText("Instagram X0R");
        title.setTextColor(TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titleBox.addView(title);

        final TextView subtitle = new TextView(activity);
        subtitle.setTextColor(TEXT_SECONDARY);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        updateHeaderCounter(subtitle);
        titleBox.addView(subtitle);
        header.addView(titleBox);

        // 3-Way Language Switch (Auto / VI / EN)
        TextView langBtn = makePillButton(activity, dp, langLabel(), BG_CHIP, TEXT_PRIMARY);
        langBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String cur = InstagramSettings.getLanguage();
                String next = "auto".equals(cur) ? "vi" : ("vi".equals(cur) ? "en" : "auto");
                InstagramSettings.setLanguage(next);
                InstagramRuntime.refreshLocalizedUi(true);
                renderHub(activity, root, dialog, state);
            }
        });
        header.addView(langBtn);

        TextView closeBtn = makePillButton(activity, dp, "\u2715", BG_CHIP, TEXT_PRIMARY);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        closeLp.leftMargin = dp(dp, 6);
        closeBtn.setLayoutParams(closeLp);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        header.addView(closeBtn);
        root.addView(header);

        // 2. Search Bar (Diacritic-Free + 1-Tap Clear)
        LinearLayout searchRow = new LinearLayout(activity);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams searchRowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchRowLp.setMargins(dp(dp, 14), dp(dp, 2), dp(dp, 14), dp(dp, 8));
        searchRow.setLayoutParams(searchRowLp);
        searchRow.setBackground(makeGlassCard(dp, BG_CARD, 14));
        searchRow.setPadding(dp(dp, 12), dp(dp, 4), dp(dp, 8), dp(dp, 4));

        final EditText searchInput = new EditText(activity);
        searchInput.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        searchInput.setBackground(null);
        searchInput.setTextColor(TEXT_PRIMARY);
        searchInput.setHintTextColor(TEXT_MUTED);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        searchInput.setSingleLine(true);
        searchInput.setHint(InstagramI18n.t("Tìm tính năng không dấu...", "Search features..."));
        searchInput.setText(state.query);
        searchInput.setSelection(state.query.length());
        searchRow.addView(searchInput);

        final TextView clearSearchBtn = new TextView(activity);
        clearSearchBtn.setText("\u2715");
        clearSearchBtn.setTextColor(TEXT_SECONDARY);
        clearSearchBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        clearSearchBtn.setPadding(dp(dp, 8), dp(dp, 4), dp(dp, 6), dp(dp, 4));
        clearSearchBtn.setVisibility(state.query.isEmpty() ? View.GONE : View.VISIBLE);
        searchRow.addView(clearSearchBtn);
        root.addView(searchRow);

        // 3. Category Filter Chips
        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setPadding(dp(dp, 14), dp(dp, 0), dp(dp, 14), dp(dp, 8));
        chipScroll.addView(chipRow);

        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(dp(dp, 14), dp(dp, 4), dp(dp, 14), dp(dp, 24));

        addFilterChip(activity, dp, chipRow, "ALL", InstagramI18n.t("Tất cả", "All"), accent, state, root, dialog);
        addFilterChip(activity, dp, chipRow, "ENABLED", InstagramI18n.t("Đang bật", "Enabled"), accent, state, root, dialog);
        for (InstagramPatchFeature.Section sec : InstagramPatchFeature.Section.values()) {
            addFilterChip(activity, dp, chipRow, sec.name(), sec.localizedTitle(), sec.accentColor, state, root, dialog);
        }
        root.addView(chipScroll);

        // 4. Scrollable Body
        ScrollView bodyScroll = new ScrollView(activity);
        bodyScroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        bodyScroll.addView(listContainer);
        root.addView(bodyScroll);

        final Runnable rebuildBody = new Runnable() {
            @Override
            public void run() {
                buildBodyContent(activity, dp, accent, listContainer, subtitle, state, root, dialog);
            }
        };
        rebuildBody.run();

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                state.query = s != null ? s.toString() : "";
                clearSearchBtn.setVisibility(state.query.isEmpty() ? View.GONE : View.VISIBLE);
                rebuildBody.run();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        clearSearchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchInput.setText("");
            }
        });
    }

    private static void buildBodyContent(
            final Activity activity,
            final float dp,
            final int accent,
            final LinearLayout container,
            final TextView subtitle,
            final HubState state,
            final LinearLayout root,
            final AlertDialog dialog
    ) {
        container.removeAllViews();

        if (InstagramLogger.isSafeMode()) {
            LinearLayout safeCard = new LinearLayout(activity);
            safeCard.setOrientation(LinearLayout.VERTICAL);
            safeCard.setBackground(makeGlassCard(dp, 0xFF3B1219, 14));
            safeCard.setPadding(dp(dp, 14), dp(dp, 12), dp(dp, 14), dp(dp, 12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(dp, 10);
            safeCard.setLayoutParams(lp);

            TextView warn = new TextView(activity);
            warn.setTextColor(0xFFFCA5A5);
            warn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            warn.setTypeface(Typeface.DEFAULT_BOLD);
            warn.setText(InstagramI18n.t(
                    "Chế độ An toàn đang kích hoạt do phát hiện lỗi khởi động liên tiếp. Mọi bản vá tùy chọn đang tạm nghỉ.",
                    "CrashGuard Safe Mode is active after repeated startup crashes. Optional hooks are paused."
            ));
            safeCard.addView(warn);

            TextView exitSafe = makePillButton(activity, dp,
                    InstagramI18n.t("Thoát chế độ An toàn", "Exit Safe Mode"), 0xFFDC2626, Color.WHITE);
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            btnLp.topMargin = dp(dp, 8);
            exitSafe.setLayoutParams(btnLp);
            exitSafe.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    InstagramLogger.clearSafeMode();
                    InstagramRuntime.refreshLocalizedUi(false);
                    renderHub(activity, root, dialog, state);
                }
            });
            safeCard.addView(exitSafe);
            container.addView(safeCard);
        }

        if (state.query.trim().isEmpty() && "ALL".equals(state.selectedFilter)) {
            LinearLayout topCard = new LinearLayout(activity);
            topCard.setOrientation(LinearLayout.VERTICAL);
            topCard.setBackground(makeGlassCard(dp, BG_CARD, 16));
            topCard.setPadding(dp(dp, 14), dp(dp, 12), dp(dp, 14), dp(dp, 12));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = dp(dp, 12);
            topCard.setLayoutParams(cardLp);

            TextView presetTitle = new TextView(activity);
            presetTitle.setText(InstagramI18n.t("BỘ CẤU HÌNH NHANH 1 CHẠM", "1-TAP QUICK PRESETS"));
            presetTitle.setTextColor(TEXT_SECONDARY);
            presetTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            presetTitle.setTypeface(Typeface.DEFAULT_BOLD);
            topCard.addView(presetTitle);

            LinearLayout presetRow = new LinearLayout(activity);
            presetRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            prLp.topMargin = dp(dp, 8);
            prLp.bottomMargin = dp(dp, 10);
            presetRow.setLayoutParams(prLp);

            addPresetBtn(activity, dp, presetRow, "ghost", InstagramI18n.t("Ẩn danh", "Ghost"), 0xFFF43F5E, root, dialog, state);
            addPresetBtn(activity, dp, presetRow, "clean", InstagramI18n.t("Sạch sẽ", "Clean"), 0xFFFB923C, root, dialog, state);
            addPresetBtn(activity, dp, presetRow, "creator", InstagramI18n.t("Sáng tạo", "Creator"), 0xFF2DD4BF, root, dialog, state);
            addPresetBtn(activity, dp, presetRow, "focus", InstagramI18n.t("Tập trung", "Focus"), 0xFF34D399, root, dialog, state);
            topCard.addView(presetRow);

            addDirectSwitchRow(
                    activity, dp, topCard,
                    InstagramI18n.t("Tạm dừng toàn bộ bản vá", "Master Pause"),
                    InstagramI18n.t("Khôi phục tạm thời hành vi gốc (không bỏ qua Khóa PIN hoặc Khóa tập trung).", "Temporarily restore stock behavior (never bypasses PIN Lock or Focus Lock)."),
                    InstagramSettings.isMasterPausedOnly(),
                    new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton b, boolean checked) {
                            if (!InstagramSettings.setMasterPaused(checked)) {
                                b.setOnCheckedChangeListener(null);
                                b.setChecked(!checked);
                                b.setOnCheckedChangeListener(this);
                                toast(activity, InstagramI18n.t(
                                        "Không thể tạm dừng khi Khóa PIN hoặc Khóa tập trung đang bật.",
                                        "Cannot pause while PIN Lock or Focus Lock is active."
                                ));
                                return;
                            }
                            updateHeaderCounter(subtitle);
                            InstagramRuntime.refreshLocalizedUi(false);
                        }
                    }
            );

            addDirectSwitchRow(
                    activity, dp, topCard,
                    InstagramI18n.t("Hiện nút nổi X0R góc trên", "Show floating X0R quick pill"),
                    InstagramI18n.t("Tắt đi nếu bạn muốn mở cài đặt từ Cài đặt gốc hoặc lối tắt.", "Turn off if you prefer launching via Settings or shortcut."),
                    InstagramSettings.isFloatingPillVisible(),
                    new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton b, boolean checked) {
                            InstagramSettings.setFloatingPillVisible(checked);
                            InstagramRuntime.refreshLocalizedUi(false);
                        }
                    }
            );

            container.addView(topCard);
        }

        // Group matching features by Section
        String foldedQuery = InstagramI18n.fold(state.query.trim());
        Map<InstagramPatchFeature.Section, List<InstagramPatchFeature>> grouped = new EnumMap<>(InstagramPatchFeature.Section.class);
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            if (!"ALL".equals(state.selectedFilter) && !"ENABLED".equals(state.selectedFilter)) {
                if (!f.section.name().equals(state.selectedFilter)) {
                    continue;
                }
            }
            if ("ENABLED".equals(state.selectedFilter) && !InstagramSettings.isActive(f)) {
                continue;
            }
            if (!foldedQuery.isEmpty()) {
                boolean match = InstagramI18n.containsFolded(f.titleVi, foldedQuery)
                        || InstagramI18n.containsFolded(f.titleEn, foldedQuery)
                        || InstagramI18n.containsFolded(f.descVi, foldedQuery)
                        || InstagramI18n.containsFolded(f.descEn, foldedQuery)
                        || InstagramI18n.containsFolded(f.id, foldedQuery);
                if (!match) {
                    continue;
                }
            }
            List<InstagramPatchFeature> list = grouped.get(f.section);
            if (list == null) {
                list = new ArrayList<>();
                grouped.put(f.section, list);
            }
            list.add(f);
        }

        Locale uiLocale = InstagramI18n.isVietnamese() ? new Locale("vi", "VN") : Locale.US;

        if (grouped.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setTextColor(TEXT_SECONDARY);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(dp, 16), dp(dp, 28), dp(dp, 16), dp(dp, 28));
            empty.setText(InstagramI18n.t("Không tìm thấy tính năng phù hợp.", "No matching features found."));
            container.addView(empty);
        } else {
            boolean forceExpand = !foldedQuery.isEmpty() || !"ALL".equals(state.selectedFilter);
            for (final InstagramPatchFeature.Section sec : InstagramPatchFeature.Section.values()) {
                final List<InstagramPatchFeature> items = grouped.get(sec);
                if (items == null || items.isEmpty()) {
                    continue;
                }
                boolean isOpen = forceExpand || state.expanded.contains(sec);

                LinearLayout secCard = new LinearLayout(activity);
                secCard.setOrientation(LinearLayout.VERTICAL);
                secCard.setBackground(makeGlassCard(dp, BG_CARD, 16));
                LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                secLp.bottomMargin = dp(dp, 10);
                secCard.setLayoutParams(secLp);

                LinearLayout secHeader = new LinearLayout(activity);
                secHeader.setOrientation(LinearLayout.HORIZONTAL);
                secHeader.setGravity(Gravity.CENTER_VERTICAL);
                secHeader.setPadding(dp(dp, 14), dp(dp, 12), dp(dp, 14), dp(dp, 12));

                View dot = new View(activity);
                GradientDrawable dotBg = new GradientDrawable();
                dotBg.setShape(GradientDrawable.OVAL);
                dotBg.setColor(sec.accentColor);
                dot.setBackground(dotBg);
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(dp, 8), dp(dp, 8));
                dotLp.rightMargin = dp(dp, 10);
                dot.setLayoutParams(dotLp);
                secHeader.addView(dot);

                TextView secTitle = new TextView(activity);
                secTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                secTitle.setText(sec.localizedTitle().toUpperCase(uiLocale));
                secTitle.setTextColor(TEXT_PRIMARY);
                secTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                secTitle.setTypeface(Typeface.DEFAULT_BOLD);
                secHeader.addView(secTitle);

                final TextView countBadge = new TextView(activity);
                updateSectionCounter(countBadge, items);
                countBadge.setTextColor(TEXT_SECONDARY);
                countBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                countBadge.setPadding(dp(dp, 8), dp(dp, 2), dp(dp, 8), dp(dp, 2));
                countBadge.setBackground(makeGlassCard(dp, BG_CHIP, 10));
                secHeader.addView(countBadge);

                TextView chev = new TextView(activity);
                chev.setText(isOpen ? " \u25BE" : " \u25B8");
                chev.setTextColor(TEXT_SECONDARY);
                chev.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                secHeader.addView(chev);

                secHeader.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (state.expanded.contains(sec)) {
                            state.expanded.remove(sec);
                        } else {
                            state.expanded.add(sec);
                        }
                        buildBodyContent(activity, dp, accent, container, subtitle, state, root, dialog);
                    }
                });
                secCard.addView(secHeader);

                if (isOpen) {
                    for (final InstagramPatchFeature f : items) {
                        addFeatureRow(activity, dp, secCard, f, items, countBadge, subtitle, root, dialog, state);
                    }
                }
                container.addView(secCard);
            }
        }

        // Interactive Power Tools & Legal Section
        if (state.query.trim().isEmpty()) {
            addToolsFooter(activity, dp, container, root, dialog, state);
        }
    }

    private static void updateSectionCounter(TextView badge, List<InstagramPatchFeature> items) {
        int activeInSec = 0;
        for (InstagramPatchFeature f : items) {
            if (InstagramSettings.isActive(f)) {
                activeInSec++;
            }
        }
        badge.setText(activeInSec + "/" + items.size());
    }

    private static void addFeatureRow(
            final Activity activity,
            float dp,
            LinearLayout parent,
            final InstagramPatchFeature feature,
            final List<InstagramPatchFeature> sectionItems,
            final TextView sectionBadge,
            final TextView subtitle,
            final LinearLayout root,
            final AlertDialog dialog,
            final HubState state
    ) {
        View divider = new View(activity);
        divider.setBackgroundColor(0x14FFFFFF);
        parent.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(dp, 14), dp(dp, 10), dp(dp, 14), dp(dp, 10));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String badgeTag = !feature.isToggleable()
                ? InstagramI18n.t(" [Tích hợp sẵn]", " [Build-time]")
                : (feature.restartRequired ? InstagramI18n.t(" [Khởi động lại]", " [Restart]") : "");

        TextView titleTv = new TextView(activity);
        titleTv.setText(feature.localizedTitle() + badgeTag);
        titleTv.setTextColor(TEXT_PRIMARY);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(titleTv);

        TextView descTv = new TextView(activity);
        descTv.setText(feature.localizedDesc());
        descTv.setTextColor(TEXT_SECONDARY);
        descTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        descTv.setPadding(0, dp(dp, 2), dp(dp, 10), 0);
        textCol.addView(descTv);
        row.addView(textCol);

        if (feature.isToggleable()) {
            final Switch sw = new Switch(activity);
            sw.setChecked(InstagramSettings.isFeatureEnabled(feature));
            sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton btn, boolean isChecked) {
                    if (feature == InstagramPatchFeature.APP_BIOMETRIC_LOCK && isChecked && !InstagramSettings.hasPinConfigured()) {
                        btn.setOnCheckedChangeListener(null);
                        btn.setChecked(false);
                        btn.setOnCheckedChangeListener(this);
                        showSecurityAndProxyModal(activity, root, dialog, state);
                        return;
                    }
                    if (feature == InstagramPatchFeature.APP_BIOMETRIC_LOCK && !isChecked && InstagramSettings.hasPinConfigured()) {
                        btn.setOnCheckedChangeListener(null);
                        btn.setChecked(true);
                        btn.setOnCheckedChangeListener(this);
                        final CompoundButton.OnCheckedChangeListener selfListener = this;
                        EditText curPinIn = new EditText(activity);
                        curPinIn.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                        curPinIn.setHint(InstagramI18n.t("Nhập mã PIN hiện tại", "Enter current PIN"));
                        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                                .setTitle(InstagramI18n.t("Xác nhận tắt Khóa PIN", "Confirm Disabling PIN Lock"))
                                .setView(curPinIn)
                                .setPositiveButton(InstagramI18n.t("Xác nhận", "Confirm"), new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface d, int w) {
                                        if (InstagramSettings.verifyPin(curPinIn.getText().toString().trim())) {
                                            InstagramSettings.setFeatureEnabled(feature, false);
                                            btn.setOnCheckedChangeListener(null);
                                            btn.setChecked(false);
                                            btn.setOnCheckedChangeListener(selfListener);
                                            updateHeaderCounter(subtitle);
                                            updateSectionCounter(sectionBadge, sectionItems);
                                            InstagramRuntime.refreshLocalizedUi(false);
                                        } else {
                                            toast(activity, InstagramI18n.t("Mã PIN không đúng.", "Incorrect PIN."));
                                        }
                                    }
                                })
                                .setNegativeButton(InstagramI18n.t("Hủy", "Cancel"), null)
                                .create());
                        return;
                    }
                    boolean ok = InstagramSettings.setFeatureEnabled(feature, isChecked);
                    if (!ok) {
                        btn.setOnCheckedChangeListener(null);
                        btn.setChecked(!isChecked);
                        btn.setOnCheckedChangeListener(this);
                        toast(activity, InstagramI18n.t(
                                "Đang trong thời gian Khóa tập trung 24 giờ, không thể tắt sớm.",
                                "Focus Lock cooldown is active; cannot disable early."
                        ));
                        return;
                    }
                    updateHeaderCounter(subtitle);
                    updateSectionCounter(sectionBadge, sectionItems);
                    if (feature == InstagramPatchFeature.ACCENT_COLOR_STUDIO
                            || feature == InstagramPatchFeature.CLEAR_MEDIA_CACHE_TOOL) {
                        InstagramRuntime.refreshLocalizedUi(false);
                        renderHub(activity, root, dialog, state);
                    } else {
                        InstagramRuntime.refreshLocalizedUi(false);
                        if (dialog.getWindow() != null) {
                            InstagramRuntime.applySecureFlagPolicy(dialog.getWindow());
                        }
                    }
                }
            });
            row.addView(sw);
        } else {
            boolean applied = InstagramSettings.isApplied(feature);
            TextView pill = makePillButton(
                    activity, dp,
                    applied ? InstagramI18n.t("Đã vá", "Applied") : InstagramI18n.t("Chưa vá", "Not patched"),
                    applied ? 0xFF14532D : BG_CHIP,
                    applied ? 0xFF86EFAC : TEXT_MUTED
            );
            row.addView(pill);
        }
        parent.addView(row);
    }

    private static void addToolsFooter(
            final Activity activity,
            float dp,
            LinearLayout container,
            final LinearLayout root,
            final AlertDialog dialog,
            final HubState state
    ) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(makeGlassCard(dp, BG_CARD, 16));
        card.setPadding(dp(dp, 14), dp(dp, 12), dp(dp, 14), dp(dp, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dp, 4);
        card.setLayoutParams(lp);

        TextView heading = new TextView(activity);
        heading.setText(InstagramI18n.t("CÔNG CỤ CHUYÊN SÂU & BẢN QUYỀN", "POWER TOOLS & LEGAL"));
        heading.setTextColor(TEXT_SECONDARY);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(heading);

        addToolAction(activity, dp, card,
                InstagramI18n.t("Khóa PIN, Khiên đa nhiệm & Proxy", "PIN Lock, Recents Shield & Proxy"),
                InstagramI18n.t("Cấu hình mã PIN PBKDF2, cờ chống chụp đa nhiệm và máy chủ HTTP/SOCKS5", "Configure PBKDF2 PIN, recents FLAG_SECURE shield, and HTTP/SOCKS5 proxy"),
                new Runnable() {
                    @Override
                    public void run() {
                        showSecurityAndProxyModal(activity, root, dialog, state);
                    }
                });

        addToolAction(activity, dp, card,
                InstagramI18n.t("Cấu hình Tên miền chia sẻ & Tiêu đề", "Sharing Domain & Home Header"),
                InstagramSettings.getCustomShareDomain() + " • " + InstagramSettings.getCustomHomeHeader(),
                new Runnable() {
                    @Override
                    public void run() {
                        showDomainAndHeaderModal(activity, root, dialog, state);
                    }
                });

        addToolAction(activity, dp, card,
                InstagramI18n.t("Màu nhấn, Giảm sáng & Khóa tập trung", "Accent Color, Night Dimmer & Focus Lock"),
                InstagramSettings.getAccentHex() + " • " + InstagramI18n.t("Hạn mức ", "Limit ") + InstagramSettings.getConsciousLimitMinutes() + "m",
                new Runnable() {
                    @Override
                    public void run() {
                        showDisplayAndFocusModal(activity, root, dialog, state);
                    }
                });

        addToolAction(activity, dp, card,
                InstagramI18n.t("Kho cục bộ & Thống kê ngoại tuyến", "Local Vaults & Offline Insights"),
                InstagramAppearanceAndSystemHelpers.getOfflineUsageSummary(),
                new Runnable() {
                    @Override
                    public void run() {
                        showVaultsModal(activity);
                    }
                });

        addToolAction(activity, dp, card,
                InstagramI18n.t("Ghi đè cờ MobileConfig (JSON)", "MobileConfig Overrides (JSON)"),
                InstagramI18n.t("Chỉnh sửa bảng ghi đè tham số boolean/long/double/string cục bộ", "Edit portable local boolean/long/double/string override table"),
                new Runnable() {
                    @Override
                    public void run() {
                        showMobileConfigModal(activity);
                    }
                });

        if (InstagramSettings.isActive(InstagramPatchFeature.CLEAR_MEDIA_CACHE_TOOL)) {
            addToolAction(activity, dp, card,
                    InstagramI18n.t("Dọn bộ nhớ đệm ảnh và video", "Clear Media & ExoPlayer Cache"),
                    InstagramI18n.t("Chạy trên luồng nền, không mất phiên đăng nhập", "Runs asynchronously without touching login data"),
                    new Runnable() {
                        @Override
                        public void run() {
                            toast(activity, InstagramI18n.t("Đang dọn bộ nhớ đệm...", "Cleaning media caches..."));
                            InstagramMediaAndCreationHelpers.clearMediaCachesAsync(activity, null);
                        }
                    });
        }

        addToolAction(activity, dp, card,
                InstagramI18n.t("Sao lưu / Khôi phục cấu hình (JSON)", "Backup / Restore Settings (JSON)"),
                InstagramI18n.t("Xuất và nhập an toàn theo danh sách trắng, ẩn sạch khóa nhạy cảm", "Allowlisted export/import with strict secret redaction"),
                new Runnable() {
                    @Override
                    public void run() {
                        showBackupRestoreModal(activity, root, dialog, state);
                    }
                });

        addToolAction(activity, dp, card,
                InstagramI18n.t("Chẩn đoán & Nhật ký CrashGuard", "Diagnostics & CrashGuard Log"),
                InstagramI18n.t("Xem trạng thái hoạt động và sao chép nhật ký lỗi", "Inspect runtime status and copy bounded diagnostics"),
                new Runnable() {
                    @Override
                    public void run() {
                        showDiagnosticsModal(activity);
                    }
                });

        addToolAction(activity, dp, card,
                InstagramI18n.t("Giấy phép mã nguồn mở (GPLv3 / MIT / Apache-2.0)", "Open-Source Licenses (GPLv3 / MIT / Apache-2.0)"),
                InstagramI18n.t("Thông báo pháp lý GPL-3.0 §0 & ghi công hệ sinh thái nguồn mở", "GPL-3.0 §0 legal notice & upstream ecosystem attributions"),
                new Runnable() {
                    @Override
                    public void run() {
                        showLicensesModal(activity);
                    }
                });

        addToolAction(activity, dp, card,
                InstagramI18n.t("Khôi phục mặc định toàn bộ", "Reset All to Defaults"),
                InstagramI18n.t("Đưa tất cả công tắc về trạng thái ban đầu (giữ nguyên Khóa PIN)", "Restore default switch values (preserves PIN Lock)"),
                new Runnable() {
                    @Override
                    public void run() {
                        showResetConfirmModal(activity, root, dialog, state);
                    }
                });

        container.addView(card);
    }

    // ── Interactive Modals ─────────────────────────────────────────────────────

    private static void showSecurityAndProxyModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        LinearLayout box = makeModalBody(activity);
        final boolean hasPin = InstagramSettings.hasPinConfigured();
        final EditText curPinIn = hasPin ? addModalField(activity, box,
                InstagramI18n.t("Mã PIN hiện tại (bắt buộc khi đổi PIN / giảm bảo mật)", "Current PIN (required to change PIN / weaken lock)"),
                "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD) : null;
        final EditText pinIn = addModalField(activity, box,
                InstagramI18n.t("Đặt / Đổi mã PIN (4–16 chữ số, để trống nếu giữ nguyên)", "Set / Change PIN (4–16 digits, blank to keep)"),
                "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        final EditText graceIn = addModalField(activity, box,
                InstagramI18n.t("Thời gian miễn hỏi lại PIN (giây)", "Unlock grace window (seconds)"),
                String.valueOf(InstagramSettings.getAppLockGraceSeconds()), InputType.TYPE_CLASS_NUMBER);

        final Switch shieldSw = new Switch(activity);
        shieldSw.setText(InstagramI18n.t("Che màn hình đa nhiệm (FLAG_SECURE)", "Hide Recents preview (FLAG_SECURE)"));
        shieldSw.setChecked(InstagramSettings.isAppLockSecureShieldEnabled());
        box.addView(shieldSw);

        final EditText proxyTypeIn = addModalField(activity, box,
                InstagramI18n.t("Loại Proxy (HTTP hoặc SOCKS5)", "Proxy type (HTTP or SOCKS5)"),
                InstagramSettings.getProxyType(), InputType.TYPE_CLASS_TEXT);
        final EditText proxyHostIn = addModalField(activity, box,
                InstagramI18n.t("Máy chủ Proxy (để trống để tắt)", "Proxy host (blank to disable)"),
                InstagramSettings.getProxyHost(), InputType.TYPE_CLASS_TEXT);
        final EditText proxyPortIn = addModalField(activity, box,
                InstagramI18n.t("Cổng Proxy (1–65535)", "Proxy port (1–65535)"),
                InstagramSettings.getProxyPort() > 0 ? String.valueOf(InstagramSettings.getProxyPort()) : "",
                InputType.TYPE_CLASS_NUMBER);

        AlertDialog.Builder b = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(InstagramI18n.t("Khóa PIN & Proxy riêng", "PIN App Lock & Proxy"))
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Lưu", "Save"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        String newPin = pinIn.getText().toString().trim();
                        int curGrace = InstagramSettings.getAppLockGraceSeconds();
                        int nextGrace = curGrace;
                        try {
                            nextGrace = Integer.parseInt(graceIn.getText().toString().trim());
                        } catch (Throwable ignored) {
                        }
                        boolean needsPinVerify = hasPin && (!newPin.isEmpty()
                                || nextGrace > curGrace
                                || (InstagramSettings.isAppLockSecureShieldEnabled() && !shieldSw.isChecked()));
                        if (needsPinVerify) {
                            String curPin = curPinIn != null ? curPinIn.getText().toString().trim() : "";
                            if (!InstagramSettings.verifyPin(curPin)) {
                                toast(activity, InstagramI18n.t("Cần nhập đúng mã PIN hiện tại để thay đổi bảo mật.", "Current PIN is required to modify lock settings."));
                                return;
                            }
                        }
                        if (!newPin.isEmpty()) {
                            if (!InstagramSettings.setPin(newPin)) {
                                toast(activity, InstagramI18n.t("Mã PIN phải dài 4–16 chữ số.", "PIN must be 4–16 digits."));
                                return;
                            }
                            InstagramSettings.setFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK, true);
                        }
                        InstagramSettings.setAppLockGraceSeconds(nextGrace);
                        InstagramSettings.setAppLockSecureShieldEnabled(shieldSw.isChecked());

                        String host = proxyHostIn.getText().toString().trim();
                        int port = 0;
                        try {
                            String pStr = proxyPortIn.getText().toString().trim();
                            if (!pStr.isEmpty()) {
                                port = Integer.parseInt(pStr);
                            }
                        } catch (Throwable ignored) {
                        }
                        if (!InstagramSettings.setProxyConfig(proxyTypeIn.getText().toString().trim(), host, port)) {
                            toast(activity, InstagramI18n.t("Địa chỉ hoặc cổng Proxy không hợp lệ.", "Invalid proxy host or port."));
                            return;
                        }
                        InstagramRuntime.refreshLocalizedUi(false);
                        if (parentDlg.getWindow() != null) {
                            InstagramRuntime.applySecureFlagPolicy(parentDlg.getWindow());
                        }
                        renderHub(activity, root, parentDlg, state);
                        toast(activity, InstagramI18n.t("Đã lưu bảo mật & Proxy.", "Security & Proxy saved."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Cancel"), null);

        if (InstagramSettings.hasPinConfigured()) {
            b.setNeutralButton(InstagramI18n.t("Xóa PIN", "Clear PIN"), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int w) {
                    EditText curPinIn = new EditText(activity);
                    curPinIn.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                    curPinIn.setHint(InstagramI18n.t("Nhập mã PIN hiện tại để xóa", "Enter current PIN to clear"));
                    showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(InstagramI18n.t("Xác nhận xóa PIN", "Confirm Clear PIN"))
                            .setView(curPinIn)
                            .setPositiveButton(InstagramI18n.t("Xóa PIN", "Clear PIN"), new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface d2, int w2) {
                                    if (InstagramSettings.verifyPin(curPinIn.getText().toString().trim())) {
                                        InstagramSettings.clearPin();
                                        InstagramRuntime.refreshLocalizedUi(false);
                                        renderHub(activity, root, parentDlg, state);
                                        toast(activity, InstagramI18n.t("Đã gỡ mã PIN.", "PIN removed."));
                                    } else {
                                        toast(activity, InstagramI18n.t("Mã PIN không đúng.", "Incorrect PIN."));
                                    }
                                }
                            })
                            .setNegativeButton(InstagramI18n.t("Hủy", "Cancel"), null)
                            .create());
                }
            });
        }
        showChildDialog(activity, b.create());
    }

    private static void showDomainAndHeaderModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        LinearLayout box = makeModalBody(activity);
        final EditText domIn = addModalField(activity, box,
                InstagramI18n.t("Tên miền thay thế khi chia sẻ", "Custom sharing domain"),
                InstagramSettings.getCustomShareDomain(), InputType.TYPE_CLASS_TEXT);
        final EditText hdrIn = addModalField(activity, box,
                InstagramI18n.t("Tiêu đề trang chủ tùy chỉnh", "Custom Home header text"),
                InstagramSettings.getCustomHomeHeader(), InputType.TYPE_CLASS_TEXT);
        final EditText tabsIn = addModalField(activity, box,
                InstagramI18n.t("Ẩn thẻ thanh điều hướng (vd: reels,explore,create)", "Hidden nav tabs CSV (e.g. reels,explore,create)"),
                InstagramSettings.getHiddenTabsCsv(), InputType.TYPE_CLASS_TEXT);
        final EditText defTabIn = addModalField(activity, box,
                InstagramI18n.t("Thẻ mở mặc định (feed, direct, explore, reels, profile)", "Default startup tab (feed, direct, explore, reels, profile)"),
                InstagramSettings.getDefaultTab(), InputType.TYPE_CLASS_TEXT);

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(InstagramI18n.t("Chia sẻ, Tiêu đề & Thanh điều hướng", "Share Domain, Header & Tabs"))
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Lưu", "Save"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (!InstagramSettings.setCustomShareDomain(domIn.getText().toString())) {
                            toast(activity, InstagramI18n.t("Tên miền không hợp lệ.", "Invalid sharing domain."));
                            return;
                        }
                        InstagramSettings.setCustomHomeHeader(hdrIn.getText().toString());
                        InstagramSettings.setHiddenTabsCsv(tabsIn.getText().toString());
                        InstagramSettings.setDefaultTab(defTabIn.getText().toString());
                        InstagramRuntime.refreshLocalizedUi(false);
                        renderHub(activity, root, parentDlg, state);
                        toast(activity, InstagramI18n.t("Đã lưu cấu hình.", "Settings saved."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Cancel"), null)
                .create());
    }

    private static void showDisplayAndFocusModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        LinearLayout box = makeModalBody(activity);
        final EditText accentIn = addModalField(activity, box,
                InstagramI18n.t("Mã màu nhấn (#RRGGBB)", "Accent hex color (#RRGGBB)"),
                InstagramSettings.getAccentHex(), InputType.TYPE_CLASS_TEXT);
        final EditText dimIn = addModalField(activity, box,
                InstagramI18n.t("Độ tối lọc ánh sáng xanh (0–180)", "Night dimmer intensity (0–180)"),
                String.valueOf(InstagramSettings.getNightDimmerAlpha()), InputType.TYPE_CLASS_NUMBER);
        final EditText limIn = addModalField(activity, box,
                InstagramI18n.t("Hạn mức Cổng tỉnh táo (phút/ngày)", "Conscious Gate limit (minutes/day)"),
                String.valueOf(InstagramSettings.getConsciousLimitMinutes()), InputType.TYPE_CLASS_NUMBER);

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(InstagramI18n.t("Hiển thị & Khóa tập trung", "Display & Focus Lock"))
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Lưu", "Save"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (!InstagramSettings.setAccentHex(accentIn.getText().toString())) {
                            toast(activity, InstagramI18n.t("Mã màu phải đúng dạng #RRGGBB.", "Accent must match #RRGGBB."));
                            return;
                        }
                        try {
                            InstagramSettings.setNightDimmerAlpha(Integer.parseInt(dimIn.getText().toString().trim()));
                        } catch (Throwable ignored) {
                        }
                        try {
                            InstagramSettings.setConsciousLimitMinutes(Integer.parseInt(limIn.getText().toString().trim()));
                        } catch (Throwable ignored) {
                        }
                        InstagramRuntime.refreshLocalizedUi(false);
                        renderHub(activity, root, parentDlg, state);
                        toast(activity, InstagramI18n.t("Đã cập nhật hiển thị.", "Display settings updated."));
                    }
                })
                .setNeutralButton(InstagramI18n.t("Bật Khóa tập trung 24h", "Lock Focus 24h"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        InstagramSettings.activateFocusLockHours(24);
                        toast(activity, InstagramI18n.t("Đã kích hoạt Khóa tập trung 24 giờ.", "24-hour Focus Lock enabled."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Cancel"), null)
                .create());
    }

    private static void showVaultsModal(final Activity activity) {
        List<String> instants = InstagramMediaAndCreationHelpers.getInstantsVaultSnapshot();
        List<String> mentions = InstagramMediaAndCreationHelpers.getStoryMentionsSnapshot();

        StringBuilder sb = new StringBuilder();
        sb.append(InstagramAppearanceAndSystemHelpers.getOfflineUsageSummary()).append("\n\n");
        sb.append(InstagramI18n.t("• Kho ảnh nhanh đã lưu: ", "• Instants Vault: ")).append(instants.size()).append('\n');
        for (int i = 0; i < Math.min(8, instants.size()); i++) {
            sb.append("  - ").append(instants.get(i)).append('\n');
        }
        sb.append('\n').append(InstagramI18n.t("• Nhật ký thẻ nhắc Tin: ", "• Story Mentions Log: ")).append(mentions.size()).append('\n');
        for (int i = 0; i < Math.min(8, mentions.size()); i++) {
            sb.append("  - ").append(mentions.get(i)).append('\n');
        }
        sb.append('\n').append(InstagramI18n.t("• Theo dõi người hủy theo dõi:\n  ", "• Passive Follower Tracker:\n  "))
                .append(InstagramMediaAndCreationHelpers.getFollowerStatusSummary());

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(InstagramI18n.t("Kho lưu trữ cục bộ", "Local Vaults & Insights"))
                .setMessage(sb.toString())
                .setNeutralButton(InstagramI18n.t("Lưu mốc & so sánh", "Commit & Compare"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        List<String> diff = InstagramMediaAndCreationHelpers.commitFollowerSnapshotAndDiff();
                        toast(activity, InstagramI18n.t(
                                "Đã cập nhật mốc. Số tài khoản không còn theo dõi: " + diff.size(),
                                "Baseline updated. Unfollowers detected: " + diff.size()
                        ));
                    }
                })
                .setPositiveButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showMobileConfigModal(final Activity activity) {
        LinearLayout box = makeModalBody(activity);
        final EditText jsonIn = addModalField(activity, box,
                InstagramI18n.t("Nhập JSON ghi đè {\"specifier\": value}", "Enter JSON overrides {\"specifier\": value}"),
                InstagramSettings.getMobileConfigOverridesJson(), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        jsonIn.setMinLines(4);

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(InstagramI18n.t("Bộ ghi đè MobileConfig", "MobileConfig Overrides"))
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Áp dụng", "Apply"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (InstagramSettings.setMobileConfigOverridesJson(jsonIn.getText().toString())) {
                            toast(activity, InstagramI18n.t("Đã nạp bảng ghi đè cục bộ.", "Local overrides reloaded."));
                        } else {
                            toast(activity, InstagramI18n.t("JSON ghi đè không hợp lệ.", "Invalid override JSON."));
                        }
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Cancel"), null)
                .create());
    }

    private static void showBackupRestoreModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        LinearLayout box = makeModalBody(activity);
        final EditText payloadIn = addModalField(activity, box,
                InstagramI18n.t("Dán chuỗi JSON sao lưu để khôi phục", "Paste backup JSON payload to restore"),
                "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        payloadIn.setMinLines(5);

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(InstagramI18n.t("Sao lưu & Khôi phục cấu hình", "Backup & Restore Settings"))
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Sao chép bản xuất", "Copy Export JSON"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        copyToClipboard(activity, "Instagram X0R Backup", InstagramSettings.exportJson());
                        toast(activity, InstagramI18n.t("Đã sao chép JSON sao lưu.", "Backup JSON copied to clipboard."));
                    }
                })
                .setNeutralButton(InstagramI18n.t("Nhập JSON", "Import JSON"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        boolean ok = InstagramSettings.importJson(payloadIn.getText().toString());
                        if (ok) {
                            InstagramRuntime.refreshLocalizedUi(true);
                            renderHub(activity, root, parentDlg, state);
                            toast(activity, InstagramI18n.t("Khôi phục cấu hình thành công.", "Settings imported successfully."));
                        } else {
                            toast(activity, InstagramI18n.t("Tệp JSON không hợp lệ hoặc sai định dạng.", "Invalid or malformed JSON payload."));
                        }
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showDiagnosticsModal(final Activity activity) {
        final String dump = InstagramLogger.dumpDiagnostics();
        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(InstagramI18n.t("Chẩn đoán Instagram X0R", "Instagram X0R Diagnostics"))
                .setMessage(dump)
                .setPositiveButton(InstagramI18n.t("Sao chép", "Copy"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        copyToClipboard(activity, "Instagram X0R Diagnostics", dump);
                        toast(activity, InstagramI18n.t("Đã sao chép nhật ký chẩn đoán.", "Diagnostics copied."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showLicensesModal(final Activity activity) {
        String text = InstagramI18n.t(
                "Instagram X0R (KazeXor Patches)\n"
                        + "Bản quyền (C) 2025-2026 KazeXor Contributors.\n"
                        + "Phân phối theo giấy phép GNU GPL v3.0 — KHÔNG CÓ BẢO HÀNH (NO WARRANTY).\n"
                        + "Mã nguồn tương ứng & giấy phép đầy đủ:\n"
                        + "https://github.com/K4Z3X0R/kazexor-patches\n\n"
                        + "Ghi công hệ sinh thái nguồn mở tương thích Morphe (GPL-3.0 §7b/c):\n"
                        + "• Morphe Patcher Framework (GPL-3.0) — morphe.software\n"
                        + "• HushGram / HushGram Patches (GPL-3.0) — nghiên cứu kiến trúc tải & ẩn danh\n"
                        + "• Crimera Piko & Piko-IG-Lite (GPL-3.0) — nghiên cứu bộ lọc mạng & gỡ quảng cáo\n"
                        + "• Oxbow / Feurstagram, Southstar21, Brosssh, Wagg13Patch, Dudek, Kveld9, Warleysr, Zerobun0, Giaaaacomo, Dan1el, AAK1767 SaveInstants (GPL-3.0)\n"
                        + "• Instafel (MIT, mamiiblt) — nghiên cứu tài liệu tham số cấu hình\n\n"
                        + "100% tương thích thiết bị không root, không tích hợp phần mềm mã nguồn đóng.",
                "Instagram X0R (KazeXor Patches)\n"
                        + "Copyright (C) 2025-2026 KazeXor Contributors.\n"
                        + "Licensed under GNU GPL v3.0 — comes with ABSOLUTELY NO WARRANTY.\n"
                        + "Corresponding Source & full license text:\n"
                        + "https://github.com/K4Z3X0R/kazexor-patches\n\n"
                        + "Open-Source Ecosystem & Morphe-Compatible Attributions (GPL-3.0 §7b/c):\n"
                        + "• Morphe Patcher Framework (GPL-3.0) — morphe.software\n"
                        + "• HushGram (GPL-3.0) — structural media download & ghost architecture research\n"
                        + "• Crimera Piko & Piko-IG-Lite (GPL-3.0) — feed & network filter research\n"
                        + "• Oxbow / Feurstagram, Southstar21, Brosssh, Wagg13Patch, Dudek, Kveld9, Warleysr, Zerobun0, Giaaaacomo, Dan1el, AAK1767 SaveInstants (GPL-3.0)\n"
                        + "• Instafel (MIT, mamiiblt) — configuration parameter research\n\n"
                        + "100% non-root compatible with zero closed-source mod code."
        );
        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(InstagramI18n.t("Giấy phép & Ghi công nguồn mở", "Licenses & Open-Source Notices"))
                .setMessage(text)
                .setPositiveButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showResetConfirmModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(InstagramI18n.t("Khôi phục mặc định?", "Reset to defaults?"))
                .setMessage(InstagramI18n.t(
                        "Tất cả các công tắc tùy chọn sẽ trở về mặc định. Mã PIN khóa ứng dụng được giữ nguyên.",
                        "All optional switches will return to defaults. Your App Lock PIN is preserved."
                ))
                .setPositiveButton(InstagramI18n.t("Đặt lại", "Reset"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (InstagramSettings.resetAllToDefaults()) {
                            InstagramRuntime.refreshLocalizedUi(true);
                            renderHub(activity, root, parentDlg, state);
                            toast(activity, InstagramI18n.t("Đã khôi phục mặc định.", "Defaults restored."));
                        } else {
                            toast(activity, InstagramI18n.t("Khóa tập trung đang bật, không thể đặt lại.", "Focus Lock active; reset blocked."));
                        }
                    }
                })
                .setNegativeButton(InstagramI18n.t("Hủy", "Cancel"), null)
                .create());
    }

    private static void showChildDialog(final Activity activity, final AlertDialog dlg) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || dlg == null) {
            return;
        }
        dismissSafe(ACTIVE_CHILD_DIALOGS.remove(activity));
        dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                if (ACTIVE_CHILD_DIALOGS.get(activity) == dlg) {
                    ACTIVE_CHILD_DIALOGS.remove(activity);
                }
            }
        });
        ACTIVE_CHILD_DIALOGS.put(activity, dlg);
        try {
            dlg.show();
            if (dlg.getWindow() != null) {
                InstagramRuntime.applySecureFlagPolicy(dlg.getWindow());
            }
        } catch (Throwable t) {
            ACTIVE_CHILD_DIALOGS.remove(activity);
            InstagramLogger.error("Child dialog show failed", t);
        }
    }

    // ── UI Building Blocks ─────────────────────────────────────────────────────

    private static void addFilterChip(
            final Activity activity,
            float dp,
            LinearLayout parent,
            final String key,
            String label,
            int activeColor,
            final HubState state,
            final LinearLayout root,
            final AlertDialog dialog
    ) {
        boolean selected = key.equals(state.selectedFilter);
        TextView chip = makePillButton(activity, dp, label, selected ? activeColor : BG_CHIP, selected ? Color.WHITE : TEXT_SECONDARY);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(dp, 6);
        chip.setLayoutParams(lp);
        chip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                state.selectedFilter = key;
                renderHub(activity, root, dialog, state);
            }
        });
        parent.addView(chip);
    }

    private static void addPresetBtn(
            final Activity activity,
            float dp,
            LinearLayout parent,
            final String id,
            String label,
            int color,
            final LinearLayout root,
            final AlertDialog dialog,
            final HubState state
    ) {
        TextView btn = makePillButton(activity, dp, label, BG_ELEVATED, TEXT_PRIMARY);
        GradientDrawable bg = makeGlassCard(dp, BG_ELEVATED, 12);
        bg.setStroke(dp(dp, 1), color);
        btn.setBackground(bg);
        btn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = dp(dp, 6);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                InstagramSettings.applyPreset(id);
                InstagramRuntime.refreshLocalizedUi(false);
                renderHub(activity, root, dialog, state);
                toast(activity, InstagramI18n.t("Đã áp dụng bộ cấu hình nhanh.", "Preset applied."));
            }
        });
        parent.addView(btn);
    }

    private static void addDirectSwitchRow(
            Activity activity,
            float dp,
            LinearLayout parent,
            String title,
            String desc,
            boolean checked,
            CompoundButton.OnCheckedChangeListener listener
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(dp, 6), 0, dp(dp, 6));

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView t = new TextView(activity);
        t.setText(title);
        t.setTextColor(TEXT_PRIMARY);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(t);

        TextView d = new TextView(activity);
        d.setText(desc);
        d.setTextColor(TEXT_SECONDARY);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        col.addView(d);
        row.addView(col);

        Switch sw = new Switch(activity);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener(listener);
        row.addView(sw);
        parent.addView(row);
    }

    private static void addToolAction(
            Activity activity,
            float dp,
            LinearLayout parent,
            String title,
            String sub,
            final Runnable onClick
    ) {
        View div = new View(activity);
        div.setBackgroundColor(0x14FFFFFF);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        dlp.topMargin = dp(dp, 8);
        parent.addView(div, dlp);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(dp, 10), 0, dp(dp, 4));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onClick.run();
            }
        });

        TextView t = new TextView(activity);
        t.setText(title);
        t.setTextColor(TEXT_PRIMARY);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(t);

        TextView s = new TextView(activity);
        s.setText(sub);
        s.setTextColor(TEXT_SECONDARY);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        row.addView(s);
        parent.addView(row);
    }

    private static LinearLayout makeModalBody(Activity activity) {
        float dp = activity.getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(dp, 18), dp(dp, 12), dp(dp, 18), dp(dp, 8));
        return box;
    }

    private static EditText addModalField(Activity activity, LinearLayout box, String label, String initial, int inputType) {
        float dp = activity.getResources().getDisplayMetrics().density;
        TextView lbl = new TextView(activity);
        lbl.setText(label);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        lbl.setPadding(0, dp(dp, 6), 0, dp(dp, 2));
        box.addView(lbl);

        EditText et = new EditText(activity);
        et.setInputType(inputType);
        et.setText(initial != null ? initial : "");
        box.addView(et);
        return et;
    }

    private static TextView makePillButton(Activity activity, float dp, String text, int bgColor, int textColor) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(dp, 11), dp(dp, 6), dp(dp, 11), dp(dp, 6));
        tv.setBackground(makeGlassCard(dp, bgColor, 12));
        return tv;
    }

    private static GradientDrawable makeGlassCard(float dp, int fillColor, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(dp(dp, radiusDp));
        gd.setStroke(Math.max(1, (int) dp), BORDER_GLASS);
        return gd;
    }

    private static void updateHeaderCounter(TextView subtitle) {
        int active = InstagramSettings.getActiveCount();
        int total = InstagramPatchFeature.values().length;
        String paused = InstagramSettings.isMasterPaused()
                ? InstagramI18n.t(" • ĐANG TẠM DỪNG", " • PAUSED")
                : "";
        subtitle.setText(InstagramI18n.t(
                active + "/" + total + " tính năng đang bật" + paused,
                active + "/" + total + " features active" + paused
        ));
    }

    private static String langLabel() {
        String l = InstagramSettings.getLanguage();
        if ("vi".equals(l)) {
            return "VI";
        }
        if ("en".equals(l)) {
            return "EN";
        }
        return "AUTO";
    }

    private static void copyToClipboard(Context ctx, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText(label, text);
                if (android.os.Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void toast(Context ctx, String msg) {
        try {
            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }

    private static int dp(float density, int v) {
        return Math.round(v * density);
    }
}
