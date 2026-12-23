package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/**
 * Full Harpy tab customization page (vol 02 section 4.2):
 * Reset to default, per-tab icon picker, editable name (empty allowed for icon-only),
 * up/down reordering, hide toggle for default tabs, delete for list tabs, and
 * "add list" card supporting up to 10 custom Twitter List tabs.
 */
final class TabCustomizationPage implements HarpyPage {

    interface Host {
        void onTabsChanged(List<TabSpec> updated);

        void onTabsReset();

        void onTabCustomizationClose();
    }

    private static final String ICON_PICKER_TAG = "f4t_tab_icon_picker";
    private static final String ADD_LIST_TAG = "f4t_tab_add_list";

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private final List<TabSpec> specs = new ArrayList<>();
    private HarpyTheme theme;

    private ScrollView rootView;
    private LinearLayout content;

    TabCustomizationPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                         List<TabSpec> initialSpecs) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        if (initialSpecs != null && !initialSpecs.isEmpty()) {
            for (TabSpec s : initialSpecs) specs.add(s.copy());
        } else {
            specs.addAll(TabSpec.defaults());
        }
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ScrollView scroll = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        rootView = scroll;
        buildContent();
        return rootView;
    }

    private void buildContent() {
        content.removeAllViews();
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        content.addView(buildHeader(), topMarginParams(16));
        content.addView(buildResetCard(), topMarginParams(16));

        for (int i = 0; i < specs.size(); i++) {
            content.addView(buildTabCard(i, specs.get(i)), topMarginParams(8));
        }

        content.addView(buildAddListCard(), topMarginParams(8));
    }

    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);

        ImageView back = HarpyIcons.create(
                activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onTabCustomizationClose();
            }
        });
        header.addView(back, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.START));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("tabs.customize_title", "customize tabs"));
        title.setTextSize(20 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        header.addView(title, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        return header;
    }

    private View buildResetCard() {
        LinearLayout row = outlinedCard();
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                specs.clear();
                specs.addAll(TabSpec.defaults());
                host.onTabsReset();
                buildContent();
            }
        });

        ImageView clear = HarpyIcons.create(
                activity, HarpyIcons.Icon.CLOSE, dp(20), theme.text);
        clear.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
        row.addView(clear);

        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("tabs.reset_default", "reset to default"));
        label.setTextSize(16 + theme.fontDelta);
        label.setTypeface(Fonts.comfortaaLight(activity));
        label.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(12);
        row.addView(label, lp);
        return row;
    }

    private View buildAddListCard() {
        int listCount = TabSpec.countListTabs(specs);
        boolean canAdd = listCount < TabSpec.MAX_LIST_TABS;
        LinearLayout row = outlinedCard();
        row.setAlpha(canAdd ? 1f : 0.45f);
        row.setEnabled(canAdd);
        if (canAdd) {
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showAddListOverlay();
                }
            });
        }

        ImageView plus = HarpyIcons.create(
                activity, HarpyIcons.Icon.PLUS, dp(20), theme.text);
        plus.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
        row.addView(plus);

        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("tabs.add_list", "add list"));
        label.setTextSize(16 + theme.fontDelta);
        label.setTypeface(Fonts.comfortaaLight(activity));
        label.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(12);
        row.addView(label, lp);
        return row;
    }

    private LinearLayout outlinedCard() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.TRANSPARENT);
        bg.setStroke(dp(1), theme.divider);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);
        return row;
    }

    private LinearLayout buildTabCard(final int position, final TabSpec spec) {
        final LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        card.setAlpha(spec.hidden ? 0.6f : 1f);

        // Icon picker button
        FrameLayout iconSlot = new FrameLayout(activity);
        iconSlot.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        HarpyIcons.Icon resolved = TabSpec.resolveIcon(spec.iconKey);
        if (resolved != null) {
            ImageView icon = HarpyIcons.create(activity, resolved, dp(20), theme.accent);
            FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(20), dp(20));
            ip.gravity = Gravity.CENTER;
            iconSlot.addView(icon, ip);
        } else {
            TextView glyph = new TextView(activity);
            glyph.setText(TabSpec.resolveGlyph(spec));
            glyph.setTextSize(18);
            glyph.setTypeface(Fonts.comfortaa(activity, false));
            glyph.setTextColor(theme.accent);
            glyph.setGravity(Gravity.CENTER);
            iconSlot.addView(glyph, new FrameLayout.LayoutParams(-1, -1));
        }
        iconSlot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showIconPicker(position);
            }
        });
        card.addView(iconSlot);

        // Editable name field (empty allowed -> icon-only capsule)
        LinearLayout nameWrap = new LinearLayout(activity);
        nameWrap.setOrientation(LinearLayout.VERTICAL);
        EditText nameField = new EditText(activity);
        nameField.setBackground(null);
        nameField.setText(spec.displayName());
        nameField.setHint(HarpyI18n.t("tabs.icon_only", "icon only"));
        nameField.setHintTextColor(HarpyTheme.withAlpha(theme.subtext, 0x88));
        nameField.setTextSize(15);
        nameField.setTypeface(Fonts.comfortaa(activity, false));
        nameField.setTextColor(theme.text);
        nameField.setSingleLine(true);
        nameField.setInputType(InputType.TYPE_CLASS_TEXT);
        nameField.setPadding(dp(4), dp(4), dp(4), dp(4));
        nameField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                spec.setNameForCurrentLang(s != null ? s.toString() : "");
                notifyChanged();
            }
        });
        nameWrap.addView(nameField, new LinearLayout.LayoutParams(-1, -2));
        View underline = new View(activity);
        underline.setBackgroundColor(theme.divider);
        nameWrap.addView(underline, new LinearLayout.LayoutParams(-1, Math.max(1, dp(1))));
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, -2, 1f);
        nameParams.leftMargin = dp(8);
        nameParams.rightMargin = dp(8);
        card.addView(nameWrap, nameParams);

        // Reorder up/down buttons
        TextView upBtn = reorderButton("\u2191", position > 0, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                swapTabs(position, position - 1);
            }
        });
        card.addView(upBtn);

        TextView downBtn = reorderButton("\u2193", position < specs.size() - 1,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        swapTabs(position, position + 1);
                    }
                });
        card.addView(downBtn);

        // Hide switch for default tabs, delete X for list tabs
        if (spec.isList()) {
            ImageView deleteBtn = HarpyIcons.create(
                    activity, HarpyIcons.Icon.CLOSE, dp(18), theme.primary);
            deleteBtn.setPadding(dp(9), dp(9), dp(9), dp(9));
            deleteBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
            deleteBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    specs.remove(position);
                    notifyChanged();
                    buildContent();
                }
            });
            card.addView(deleteBtn);
        } else {
            final ImageView eye = HarpyIcons.create(activity,
                    spec.hidden ? HarpyIcons.Icon.EYE_SLASH : HarpyIcons.Icon.EYE,
                    dp(20), theme.primary);
            eye.setPadding(dp(6), dp(6), dp(6), dp(6));
            eye.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
            eye.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!spec.hidden && countVisibleTabs() <= 1) {
                        return;
                    }
                    spec.hidden = !spec.hidden;
                    HarpyIcons.setIcon(eye,
                            spec.hidden ? HarpyIcons.Icon.EYE_SLASH
                                    : HarpyIcons.Icon.EYE,
                            dp(20), theme.primary);
                    card.animate().alpha(spec.hidden ? 0.6f : 1f)
                            .setDuration(250).start();
                    notifyChanged();
                }
            });
            card.addView(eye);
        }
        return card;
    }

    private TextView reorderButton(String glyph, boolean enabled, View.OnClickListener onClick) {
        TextView btn = new TextView(activity);
        btn.setText(glyph);
        btn.setTextSize(16);
        btn.setTextColor(theme.subtext);
        btn.setGravity(Gravity.CENTER);
        btn.setAlpha(enabled ? 1f : 0.25f);
        btn.setEnabled(enabled);
        btn.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(36)));
        if (enabled) btn.setOnClickListener(onClick);
        return btn;
    }

    private void swapTabs(int from, int to) {
        if (from < 0 || to < 0 || from >= specs.size() || to >= specs.size()) return;
        TabSpec moving = specs.remove(from);
        specs.add(to, moving);
        notifyChanged();
        buildContent();
    }

    private void showIconPicker(final int position) {
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(ICON_PICKER_TAG) != null) return;

        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(ICON_PICKER_TAG);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeOverlay(overlay);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(24));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        float r = dp(12);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        TextView title = new TextView(activity);
        String tabName = position >= 0 && position < specs.size()
                ? specs.get(position).displayName() : "";
        String pickerTitle = HarpyI18n.t("tabs.customize_title", "customize tabs");
        if (tabName != null && !tabName.trim().isEmpty()) {
            pickerTitle = tabName.trim();
        }
        title.setText(pickerTitle);
        title.setTextSize(16 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.primary);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(12));
        panel.addView(title);

        java.util.List<String> pickerKeys = new ArrayList<>();
        for (String k : TabSpec.PICKER_ICON_KEYS) {
            pickerKeys.add(k);
        }
        String[] extraTabIcons = {
                "PIN", "CALENDAR", "MAP_PIN", "TRANSLATE", "PALETTE",
                "LINK", "PLAY_CIRCLE", "INFO", "SUN", "MOON",
                "LOCK", "FILTER", "SHIELD", "SLIDERS", "FOLDER"
        };
        for (String extra : extraTabIcons) {
            if (!pickerKeys.contains(extra)) pickerKeys.add(extra);
        }

        ScrollView gridScroll = new ScrollView(activity);
        LinearLayout gridCol = new LinearLayout(activity);
        gridCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = null;
        for (int i = 0; i < pickerKeys.size(); i++) {
            if (i % 5 == 0) {
                row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
                if (i > 0) rp.topMargin = dp(8);
                gridCol.addView(row, rp);
            }
            final String key = pickerKeys.get(i);
            FrameLayout cell = new FrameLayout(activity);
            GradientDrawable cellBg = new GradientDrawable();
            cellBg.setColor(theme.card);
            cellBg.setCornerRadius(dp(10));
            cell.setBackground(cellBg);
            HarpyIcons.Icon ic = TabSpec.resolveIcon(key);
            if (ic != null) {
                ImageView iv = HarpyIcons.create(activity, ic, dp(20), theme.accent);
                FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(20), dp(20));
                ip.gravity = Gravity.CENTER;
                cell.addView(iv, ip);
            } else {
                TextView tv = new TextView(activity);
                tv.setText("AT".equals(key) ? "@" : "A");
                tv.setTextSize(18);
                tv.setTypeface(Fonts.comfortaaLight(activity));
                tv.setTextColor(theme.accent);
                tv.setGravity(Gravity.CENTER);
                cell.addView(tv, new FrameLayout.LayoutParams(-1, -1));
            }
            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    specs.get(position).iconKey = key;
                    removeOverlay(overlay);
                    notifyChanged();
                    buildContent();
                }
            });
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(48), dp(48));
            cp.leftMargin = dp(4);
            cp.rightMargin = dp(4);
            row.addView(cell, cp);
        }
        gridScroll.addView(gridCol, new ScrollView.LayoutParams(-1, -2));
        int maxH = activity.getResources().getDisplayMetrics().heightPixels * 3 / 5;
        panel.addView(gridScroll, new LinearLayout.LayoutParams(-1,
                pickerKeys.size() > 20 ? maxH : -2));

        overlay.addView(panel, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        decor.addView(overlay);
    }

    private void showAddListOverlay() {
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(ADD_LIST_TAG) != null) return;

        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(ADD_LIST_TAG);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeOverlay(overlay);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(24));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        float r = dp(12);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("tabs.add_list_title", "add list tab"));
        title.setTextSize(16 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.primary);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(12));
        panel.addView(title);

        ScrollView listScroll = new ScrollView(activity);
        final LinearLayout listHolder = new LinearLayout(activity);
        listHolder.setOrientation(LinearLayout.VERTICAL);
        listScroll.addView(listHolder, new ScrollView.LayoutParams(-1, -2));
        int listMaxH = activity.getResources().getDisplayMetrics().heightPixels / 2;
        panel.addView(listScroll, new LinearLayout.LayoutParams(-1, -2));
        listScroll.getLayoutParams().height = listMaxH;

        if (HarpyBackend.isReady()) {
            showAddListLoading(listHolder);
            loadListsViaGraphql(listHolder, overlay);
        } else {
            showAddListEmpty(listHolder, overlay);
        }

        overlay.addView(panel, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        decor.addView(overlay);
    }

    private void showAddListLoading(LinearLayout holder) {
        holder.removeAllViews();
        TextView loading = new TextView(activity);
        loading.setText(HarpyI18n.t("tabs.loading_lists", "loading lists..."));
        loading.setTextSize(14);
        loading.setTypeface(Fonts.openSans(activity, false));
        loading.setTextColor(theme.subtext);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(dp(8), dp(20), dp(8), dp(20));
        holder.addView(loading, new LinearLayout.LayoutParams(-1, -2));
    }

    private void showAddListEmpty(LinearLayout holder, final FrameLayout overlay) {
        holder.removeAllViews();
        TextView empty = new TextView(activity);
        empty.setText(HarpyI18n.t("tabs.no_lists_captured",
                "no lists captured yet\nopen Lists in X, then try again"));
        empty.setTextSize(14);
        empty.setTypeface(Fonts.openSans(activity, false));
        empty.setTextColor(theme.subtext);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(8), dp(16), dp(8), dp(8));
        holder.addView(empty, new LinearLayout.LayoutParams(-1, -2));

        TextView openBtn = new TextView(activity);
        openBtn.setText(HarpyI18n.t("common.open_in_x", "open in X"));
        openBtn.setTextSize(15);
        openBtn.setTypeface(Fonts.comfortaa(activity, false));
        openBtn.setTextColor(theme.onPrimary);
        openBtn.setGravity(Gravity.CENTER);
        openBtn.setPadding(dp(24), dp(10), dp(24), dp(10));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(theme.accent);
        btnBg.setCornerRadius(dp(24));
        openBtn.setBackground(btnBg);
        openBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeOverlay(overlay);
                NavIntents.openUrl(activity, "https://x.com/lists");
            }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
        bp.gravity = Gravity.CENTER_HORIZONTAL;
        bp.topMargin = dp(12);
        holder.addView(openBtn, bp);
    }

    private void populateAddListRows(LinearLayout holder, final FrameLayout overlay,
                                     List<ListModel> items) {
        holder.removeAllViews();
        for (final ListModel item : items) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(10), dp(14), dp(10));
            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setColor(theme.card);
            rowBg.setCornerRadius(dp(10));
            row.setBackground(rowBg);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    addListTab(item.id, item.name);
                    removeOverlay(overlay);
                }
            });

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout titleRow = new LinearLayout(activity);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView name = new TextView(activity);
            name.setText(item.name);
            name.setTextSize(16 + theme.fontDelta);
            name.setTypeface(Fonts.comfortaaLight(activity));
            name.setTextColor(theme.text);
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            titleRow.addView(name, new LinearLayout.LayoutParams(-2, -2));
            if (item.isPrivate) {
                ImageView lockIcon = HarpyIcons.create(
                        activity, HarpyIcons.Icon.LOCK, dp(15), theme.subtext);
                LinearLayout.LayoutParams lockLp = new LinearLayout.LayoutParams(dp(15), dp(15));
                lockLp.leftMargin = dp(6);
                titleRow.addView(lockIcon, lockLp);
            }
            texts.addView(titleRow);
            String sub = !item.ownerHandle.isEmpty()
                    ? "@" + item.ownerHandle
                    : item.description;
            if (sub != null && !sub.isEmpty()) {
                TextView subView = new TextView(activity);
                subView.setText(sub);
                subView.setTextSize(13);
                subView.setTypeface(Fonts.openSans(activity, false));
                subView.setTextColor(theme.subtext);
                subView.setSingleLine(true);
                subView.setEllipsize(android.text.TextUtils.TruncateAt.END);
                texts.addView(subView, topMarginParams(2));
            }
            row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
            holder.addView(row, topMarginParams(8));
        }
    }

    private void loadListsViaGraphql(final LinearLayout holder, final FrameLayout overlay) {
        UserModel me = HarpyAccount.getCurrentUser();
        String userId = me != null && me.id != null ? me.id : "";
        String handle = me != null && me.screenName != null ? me.screenName : "";
        if (!userId.isEmpty()) {
            fetchSubscribedForOverlay(userId, holder, overlay);
            return;
        }
        if (handle.isEmpty()) {
            showAddListEmpty(holder, overlay);
            return;
        }
        HarpyBackend.get().users().fetchByScreenName(handle, new BackendTypes.Callback<UserModel>() {
                    @Override
                    public void onSuccess(UserModel user) {
                if (overlay.getParent() == null) return;
                if (user != null && user.id != null && !user.id.isEmpty()) {
                    HarpyAccount.cacheProfile(user);
                    fetchSubscribedForOverlay(user.id, holder, overlay);
                } else {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (overlay.getParent() != null) showAddListEmpty(holder, overlay);
                        }
                    });
                }
            
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final UserModel user = null;

                if (overlay.getParent() == null) return;
                if (user != null && user.id != null && !user.id.isEmpty()) {
                    HarpyAccount.cacheProfile(user);
                    fetchSubscribedForOverlay(user.id, holder, overlay);
                } else {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (overlay.getParent() != null) showAddListEmpty(holder, overlay);
                        }
                    });
                }
            
                    }
                });
    }

    private void fetchSubscribedForOverlay(String userId, final LinearLayout holder,
                                           final FrameLayout overlay) {
        HarpyBackend.get().lists().fetchSubscribedLists(null, new BackendTypes.Callback<BackendTypes.PageResult<ListModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<ListModel> result) {
                        final java.util.List<ListModel> lists = result.items;

                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (overlay.getParent() == null) return;
                        if (lists != null && !lists.isEmpty()) {
                            populateAddListRows(holder, overlay, lists);
                        } else {
                            showAddListEmpty(holder, overlay);
                        }
                    }
                });
            
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final java.util.List<ListModel> lists = java.util.Collections.<ListModel>emptyList();

                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (overlay.getParent() == null) return;
                        if (lists != null && !lists.isEmpty()) {
                            populateAddListRows(holder, overlay, lists);
                        } else {
                            showAddListEmpty(holder, overlay);
                        }
                    }
                });
            
                    }
                });
    }

    private EditText styledInput(String hint) {
        EditText field = new EditText(activity);
        field.setHint(hint);
        field.setHintTextColor(theme.subtext);
        field.setTextColor(theme.text);
        field.setTextSize(15);
        field.setTypeface(Fonts.openSans(activity, false));
        field.setSingleLine(true);
        field.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(10));
        bg.setStroke(Math.max(1, dp(1)), theme.divider);
        field.setBackground(bg);
        return field;
    }

    private void addListTab(String listId, String listName) {
        if (listId == null || listId.isEmpty()) return;
        if (TabSpec.countListTabs(specs) >= TabSpec.MAX_LIST_TABS) return;
        for (TabSpec existing : specs) {
            if (existing.isList() && listId.equals(existing.listId)) {
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("tabs.list_already_added", "list already added"),
                        false);
                return;
            }
        }
        specs.add(new TabSpec("list:" + listId, TabSpec.TYPE_LIST, -1,
                listId, listName, "LETTER", false));
        notifyChanged();
        buildContent();
    }

    private int countVisibleTabs() {
        int visible = 0;
        for (TabSpec s : specs) {
            if (!s.hidden) visible++;
        }
        return visible;
    }

    private void removeOverlay(View overlay) {
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private void notifyChanged() {
        List<TabSpec> snapshot = new ArrayList<>();
        for (TabSpec s : specs) snapshot.add(s.copy());
        host.onTabsChanged(snapshot);
    }

    @Override
    public boolean onBackPressed() {
        if (activity.getWindow() != null
                && activity.getWindow().getDecorView() instanceof ViewGroup) {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            View picker = decor.findViewWithTag(ICON_PICKER_TAG);
            if (picker != null) {
                removeOverlay(picker);
                return true;
            }
            View addList = decor.findViewWithTag(ADD_LIST_TAG);
            if (addList != null) {
                removeOverlay(addList);
                return true;
            }
        }
        host.onTabCustomizationClose();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (content == null) return;
        buildContent();
    }

    private View spacer(int dpValue) {
        View view = new View(activity);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(dpValue)));
        return view;
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
