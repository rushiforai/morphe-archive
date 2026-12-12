/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/HiddenCategoriesActivity.java
// Java / Android API 26+ / Clean-room KazeXor curated genre explorer with multi-token search & group tabs

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Clean-room KazeXor Netflix Genre Explorer backed by {@link NetflixGenreCatalog}
 * ({@code assets/kazexor_genre_catalog.json}), providing grouped category tabs,
 * multi-token ranked search, persistent star favorites, and 1-tap Surprise Me launch.
 */
@SuppressWarnings("unused")
public final class HiddenCategoriesActivity extends Activity {

    private static final int SURFACE_BG = 0xFF0E0E12;
    private static final int CARD_BG = 0xFF1A1A22;
    private static final int CHIP_IDLE = 0xFF262632;
    private static final int ACCENT_CRIMSON = 0xFFE50914;
    private static final int STAR_GOLD = 0xFFFFD54F;
    private static final int TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int TEXT_MUTED = 0xFFA5A5B2;

    private final List<NetflixGenreCatalog.GenreEntry> visible = new ArrayList<>();
    private final List<Button> groupChips = new ArrayList<>();
    private final List<String> groupChipValues = new ArrayList<>();
    private NetflixGenreCatalog.CatalogData catalog;
    private Set<String> favorites;
    private String selectedGroup = NetflixGenreCatalog.GROUP_ALL;
    private boolean favoritesOnly;
    private String queryText = "";
    private ArrayAdapter<NetflixGenreCatalog.GenreEntry> listAdapter;
    private TextView headerTitle;
    private Button favoritesChip;

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NetflixSettings.init(this);
        if (!NetflixSettings.isActive(NetflixPatchFeature.HIDDEN_CATEGORIES)) {
            Toast.makeText(this, NetflixI18n.t(
                    "Thể loại ẩn đang tắt hoặc đang tạm dừng.",
                    "Hidden Categories is disabled or paused."), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        favorites = NetflixSettings.getFavoriteGenres();
        catalog = NetflixGenreCatalog.loadFromAssets(this);
        if (catalog.entries.isEmpty()) {
            Toast.makeText(this, NetflixI18n.t(
                    "Không thể tải danh mục thể loại.",
                    "Could not load genre catalog."), Toast.LENGTH_SHORT).show();
        }

        final int unit = dp(14);
        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(SURFACE_BG);
        root.setPadding(unit, unit, unit, unit);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                v.setPadding(
                        unit + insets.getSystemWindowInsetLeft(),
                        unit + insets.getSystemWindowInsetTop(),
                        unit + insets.getSystemWindowInsetRight(),
                        unit + insets.getSystemWindowInsetBottom());
                return insets;
            }
        });

        root.addView(buildHeaderBar(unit));
        root.addView(buildSearchBox(unit));
        root.addView(buildGroupFilterBar(unit));
        root.addView(buildGenreList());

        setContentView(root);
        root.requestApplyInsets();
        refreshVisibleEntries();
    }

    private LinearLayout buildHeaderBar(int unit) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        headerTitle = new TextView(this);
        headerTitle.setTextColor(TEXT_PRIMARY);
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        headerTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(headerTitle);

        Button lookup = new Button(this);
        lookup.setText("IMDb");
        lookup.setAllCaps(false);
        lookup.setTextColor(TEXT_PRIMARY);
        lookup.setBackground(pillDrawable(CHIP_IDLE, unit * 0.55f));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.rightMargin = dp(6);
        lookup.setLayoutParams(llp);
        lookup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NetflixMediaLookup.openLookupDialog(HiddenCategoriesActivity.this, queryText);
            }
        });
        header.addView(lookup);

        Button surprise = new Button(this);
        surprise.setText(NetflixI18n.t("Ngẫu nhiên", "Surprise Me"));
        surprise.setAllCaps(false);
        surprise.setTextColor(TEXT_PRIMARY);
        surprise.setBackground(pillDrawable(ACCENT_CRIMSON, unit * 0.55f));
        surprise.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<NetflixGenreCatalog.GenreEntry> pool = visible.isEmpty() ? catalog.entries : visible;
                NetflixGenreCatalog.GenreEntry picked = NetflixGenreCatalog.pickRandom(pool, new Random());
                if (picked != null) {
                    launchGenre(picked.id);
                }
            }
        });
        header.addView(surprise);
        return header;
    }

    private EditText buildSearchBox(int unit) {
        EditText search = new EditText(this);
        search.setHint(NetflixI18n.t(
                "Tìm nhiều từ khóa hoặc mã thể loại (nhấn giữ ★)...",
                "Search keywords or code (long-press to ★ star)..."));
        search.setHintTextColor(TEXT_MUTED);
        search.setTextColor(TEXT_PRIMARY);
        search.setSingleLine(true);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setBackground(pillDrawable(CARD_BG, unit * 0.65f));
        search.setPadding(unit, unit / 2, unit, unit / 2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = unit / 2;
        lp.bottomMargin = unit / 3;
        search.setLayoutParams(lp);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                queryText = s == null ? "" : s.toString();
                refreshVisibleEntries();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        return search;
    }

    private HorizontalScrollView buildGroupFilterBar(int unit) {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        favoritesChip = createChip(NetflixI18n.t("★ Yêu thích", "★ Favorites"), false);
        favoritesChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                favoritesOnly = !favoritesOnly;
                updateChipHighlights();
                refreshVisibleEntries();
            }
        });
        row.addView(favoritesChip);

        addGroupChip(row, NetflixI18n.t("Tất cả", "All"), NetflixGenreCatalog.GROUP_ALL);
        for (String group : catalog.groups) {
            addGroupChip(row, group, group);
        }

        scroll.addView(row);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = unit / 3;
        scroll.setLayoutParams(lp);
        updateChipHighlights();
        return scroll;
    }

    private void addGroupChip(LinearLayout row, String label, final String groupKey) {
        Button chip = createChip(label, true);
        chip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedGroup = groupKey;
                updateChipHighlights();
                refreshVisibleEntries();
            }
        });
        groupChips.add(chip);
        groupChipValues.add(groupKey);
        row.addView(chip);
    }

    private ListView buildGenreList() {
        ListView list = new ListView(this);
        list.setDividerHeight(dp(6));
        list.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        listAdapter = new ArrayAdapter<NetflixGenreCatalog.GenreEntry>(this, 0, visible) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout card;
                TextView primary;
                TextView secondary;
                if (convertView instanceof LinearLayout && convertView.getTag() instanceof TextView[]) {
                    card = (LinearLayout) convertView;
                    TextView[] refs = (TextView[]) convertView.getTag();
                    primary = refs[0];
                    secondary = refs[1];
                } else {
                    card = new LinearLayout(HiddenCategoriesActivity.this);
                    card.setOrientation(LinearLayout.VERTICAL);
                    int p = dp(11);
                    card.setPadding(p, dp(9), p, dp(9));
                    card.setBackground(pillDrawable(CARD_BG, dp(10)));
                    primary = new TextView(HiddenCategoriesActivity.this);
                    primary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                    primary.setTypeface(Typeface.DEFAULT_BOLD);
                    secondary = new TextView(HiddenCategoriesActivity.this);
                    secondary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    secondary.setTextColor(TEXT_MUTED);
                    card.addView(primary);
                    card.addView(secondary);
                    card.setTag(new TextView[]{primary, secondary});
                }
                NetflixGenreCatalog.GenreEntry entry = visible.get(position);
                boolean starred = favorites != null && favorites.contains(entry.id);
                primary.setText((starred ? "★ " : "") + entry.name);
                primary.setTextColor(starred ? STAR_GOLD : TEXT_PRIMARY);
                secondary.setText(NetflixGenreCatalog.formatRowSubtitle(entry));
                return card;
            }
        };
        list.setAdapter(listAdapter);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < visible.size()) {
                    launchGenre(visible.get(position).id);
                }
            }
        });
        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= visible.size()) return false;
                NetflixGenreCatalog.GenreEntry entry = visible.get(position);
                boolean added = NetflixSettings.toggleFavoriteGenre(entry.id);
                favorites = NetflixSettings.getFavoriteGenres();
                Toast.makeText(HiddenCategoriesActivity.this,
                        added ? NetflixI18n.t("Đã lưu ★ " + entry.name, "Starred ★ " + entry.name)
                                : NetflixI18n.t("Đã bỏ lưu " + entry.name, "Unstarred " + entry.name),
                        Toast.LENGTH_SHORT).show();
                refreshVisibleEntries();
                return true;
            }
        });
        return list;
    }

    private void refreshVisibleEntries() {
        visible.clear();
        visible.addAll(NetflixGenreCatalog.filter(
                catalog.entries, selectedGroup, queryText, favorites, favoritesOnly));
        if (headerTitle != null) {
            headerTitle.setText(NetflixI18n.t(
                    "Thể loại ẩn (" + visible.size() + "/" + catalog.entries.size() + ")",
                    "Genre Explorer (" + visible.size() + "/" + catalog.entries.size() + ")"));
        }
        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    private void updateChipHighlights() {
        float radius = dp(8);
        if (favoritesChip != null) {
            favoritesChip.setBackground(pillDrawable(favoritesOnly ? ACCENT_CRIMSON : CHIP_IDLE, radius));
        }
        for (int i = 0; i < groupChips.size(); i++) {
            boolean active = selectedGroup.equals(groupChipValues.get(i));
            groupChips.get(i).setBackground(pillDrawable(active ? ACCENT_CRIMSON : CHIP_IDLE, radius));
        }
    }

    private Button createChip(String label, boolean addStartMargin) {
        int pad = dp(10);
        Button btn = new Button(this);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setTextColor(TEXT_PRIMARY);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setBackground(pillDrawable(CHIP_IDLE, dp(8)));
        btn.setMinHeight(0);
        btn.setMinimumHeight(0);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);
        btn.setPadding(pad, dp(5), pad, dp(5));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (addStartMargin) {
            lp.leftMargin = dp(6);
        }
        btn.setLayoutParams(lp);
        return btn;
    }

    private static GradientDrawable pillDrawable(int fillColor, float radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(radiusPx);
        return d;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void launchGenre(String genreId) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(NetflixGenreCatalog.buildGenreUrl(genreId)));
        intent.setPackage(getPackageName());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (Throwable t) {
            intent.setPackage("com.netflix.mediaclient");
            startActivity(intent);
        }
    }
}
