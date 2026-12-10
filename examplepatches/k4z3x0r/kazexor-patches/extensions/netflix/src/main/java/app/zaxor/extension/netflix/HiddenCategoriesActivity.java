/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/HiddenCategoriesActivity.java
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

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Searchable Netflix hidden genre browser reading {@code assets/netflix_hidden_genres.tsv},
 * with persistent Favorites (long-press to star/unstar), Popular Genre Quick Chips, and Android 15+ WindowInsets.
 * Ported & upgraded from semicoloncolonel/mobile-morphe-patches (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class HiddenCategoriesActivity extends Activity {

    private static final String ASSET = "netflix_hidden_genres.tsv";
    private static final String GENRE_URL = "https://www.netflix.com/browse/genre/";
    private static final int BG_DARK = 0xFF141414;
    private static final int BG_CARD = 0xFF1E1E1E;
    private static final int BG_CHIP = 0xFF2B2B2B;
    private static final int ACCENT_RED = 0xFFE50914;

    private static final class Category {
        final String id;
        final String name;
        final String folded;

        Category(String id, String name) {
            this.id = id;
            this.name = name;
            this.folded = NetflixI18n.fold(name + " " + id);
        }
    }

    private final List<Category> all = new ArrayList<>();
    private final List<Category> shown = new ArrayList<>();
    private Set<String> favorites;
    private boolean favoritesOnly;
    private String currentQuery = "";
    private ArrayAdapter<Category> adapter;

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
        loadGenres();

        final int pad = Math.round(14 * getResources().getDisplayMetrics().density);
        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG_DARK);
        root.setPadding(pad, pad, pad, pad);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                v.setPadding(
                        pad + insets.getSystemWindowInsetLeft(),
                        pad + insets.getSystemWindowInsetTop(),
                        pad + insets.getSystemWindowInsetRight(),
                        pad + insets.getSystemWindowInsetBottom());
                return insets;
            }
        });

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText(NetflixI18n.t("Thể loại ẩn (" + all.size() + ")", "Hidden Categories (" + all.size() + ")"));
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        Button surpriseBtn = new Button(this);
        surpriseBtn.setText(NetflixI18n.t("Ngẫu nhiên", "Surprise Me"));
        surpriseBtn.setAllCaps(false);
        surpriseBtn.setTextColor(0xFFFFFFFF);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ACCENT_RED);
        bg.setCornerRadius(pad * 0.5f);
        surpriseBtn.setBackground(bg);
        surpriseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!all.isEmpty()) {
                    openGenre(all.get(new Random().nextInt(all.size())).id);
                }
            }
        });
        header.addView(surpriseBtn);
        root.addView(header);

        final EditText search = new EditText(this);
        search.setHint(NetflixI18n.t("Tìm trong " + all.size() + " thể loại (nhấn giữ để lưu ★)...",
                "Search " + all.size() + " categories (long-press to ★ star)..."));
        search.setHintTextColor(0xFFB3B3B3);
        search.setTextColor(0xFFFFFFFF);
        search.setSingleLine(true);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(BG_CARD);
        sbg.setCornerRadius(pad * 0.6f);
        search.setBackground(sbg);
        search.setPadding(pad, pad / 2, pad, pad / 2);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = pad / 2;
        slp.bottomMargin = pad / 3;
        search.setLayoutParams(slp);
        root.addView(search);

        // Quick Filter & Popular Genre Chips (Favorites + Anime / Korean / Sci-Fi / Horror / Action / Comedy)
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(this);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        final Button favChip = makeChip(NetflixI18n.t("★ Yêu thích", "★ Favorites"), false);
        favChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                favoritesOnly = !favoritesOnly;
                GradientDrawable d = new GradientDrawable();
                d.setColor(favoritesOnly ? ACCENT_RED : BG_CHIP);
                d.setCornerRadius(pad * 0.6f);
                favChip.setBackground(d);
                applyFilter();
            }
        });
        chipRow.addView(favChip);
        String[][] quickGenres = {
                {"Anime", "Anime"},
                {"K-Drama", "Korean"},
                {"Sci-Fi", "Sci-Fi"},
                {"Horror", "Horror"},
                {"Action", "Action"},
                {"Comedy", "Comedy"},
        };
        for (final String[] qg : quickGenres) {
            Button b = makeChip(qg[0], true);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    favoritesOnly = false;
                    search.setText(qg[1]);
                    search.setSelection(qg[1].length());
                }
            });
            chipRow.addView(b);
        }
        hsv.addView(chipRow);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = pad / 3;
        hsv.setLayoutParams(hlp);
        root.addView(hsv);

        ListView list = new ListView(this);
        list.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        adapter = new ArrayAdapter<Category>(this, android.R.layout.simple_list_item_1, shown) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                Category c = shown.get(position);
                boolean starred = favorites != null && favorites.contains(c.id);
                tv.setText((starred ? "★ " : "") + c.name + "  [" + c.id + "]");
                tv.setTextColor(starred ? 0xFFFFD54F : 0xFFFFFFFF);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                return tv;
            }
        };
        list.setAdapter(adapter);
        root.addView(list);
        setContentView(root);
        root.requestApplyInsets();

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString();
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                openGenre(shown.get(position).id);
            }
        });
        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                Category c = shown.get(position);
                boolean added = NetflixSettings.toggleFavoriteGenre(c.id);
                favorites = NetflixSettings.getFavoriteGenres();
                Toast.makeText(HiddenCategoriesActivity.this,
                        added ? NetflixI18n.t("Đã lưu ★ " + c.name, "Starred ★ " + c.name)
                                : NetflixI18n.t("Đã bỏ lưu " + c.name, "Unstarred " + c.name),
                        Toast.LENGTH_SHORT).show();
                applyFilter();
                return true;
            }
        });
    }

    private Button makeChip(String label, boolean marginLeft) {
        int pad = Math.round(10 * getResources().getDisplayMetrics().density);
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        GradientDrawable d = new GradientDrawable();
        d.setColor(BG_CHIP);
        d.setCornerRadius(pad * 0.8f);
        b.setBackground(d);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(pad, pad / 2, pad, pad / 2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (marginLeft) {
            lp.leftMargin = Math.round(6 * getResources().getDisplayMetrics().density);
        }
        b.setLayoutParams(lp);
        return b;
    }

    private void loadGenres() {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getAssets().open(ASSET), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int tab = line.indexOf('\t');
                if (tab > 0 && tab < line.length() - 1) {
                    all.add(new Category(line.substring(0, tab), line.substring(tab + 1)));
                }
            }
            applyFilter();
        } catch (Throwable t) {
            NetflixLogger.error("Could not load hidden genres asset", t);
            Toast.makeText(this, NetflixI18n.t("Không thể tải danh sách thể loại ẩn.", "Could not load hidden genres."), Toast.LENGTH_SHORT).show();
        }
    }

    private void applyFilter() {
        String q = NetflixI18n.fold(currentQuery.trim());
        shown.clear();
        for (Category c : all) {
            if (favoritesOnly && (favorites == null || !favorites.contains(c.id))) {
                continue;
            }
            if (!q.isEmpty() && !c.folded.contains(q)) {
                continue;
            }
            shown.add(c);
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void openGenre(String genreId) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(GENRE_URL + genreId));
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
