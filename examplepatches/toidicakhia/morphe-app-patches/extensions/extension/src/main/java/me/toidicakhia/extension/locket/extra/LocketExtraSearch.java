/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Java / Android API 27+ / Locket-native bottom-sheet Settings GUI matching old LocketPatchesDialog

package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.OptionGroupViews;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.ToggleMode;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketToggleView;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Search box and category-filter engine for the Locket Extra sheet. */
final class LocketExtraSearch {
    private final LocketExtraDialog self;

    LocketExtraSearch(LocketExtraDialog self) {
        this.self = self;
    }

    // ------------------------------------------------------------------
    // Search & filter engine
    // ------------------------------------------------------------------

    /** Returns the row, or null when the feature's patch is not included. */
    View addFeatureToggle(Activity host, LinearLayout card, FeatureBoolSetting setting, String iconName,
            boolean goldAccent, String title, ToggleMode mode, LocketExtraDialog.FilterCategory category,
            String extraKeywords, LocketExtraDialog.BoolCallback afterChange) {
        if (!setting.isApplied()) {
            return null;
        }
        View row = self.ui.addToggleRow(
                card,
                iconName,
                goldAccent ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_88,
                goldAccent ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_WHITE_08,
                title,
                setting.localizedDescription(),
                mode,
                setting.get(),
                checked -> {
                    setting.set(host, checked);
                    if (afterChange != null) {
                        afterChange.onChanged(checked);
                    }
                },
                mode == ToggleMode.RESTART ? self.subtitles::showRestartBanner : null);
        self.pauseAffectedRows.add(row);
        String description = setting.localizedDescription();
        registerSearchEntry(
                row,
                null,
                category.label + " " + category.localizedLabel() + " " + title + " " + description + " "
                        + setting.description() + " "
                        + (extraKeywords != null ? extraKeywords : ""),
                "",
                category,
                () -> LocketExtraFormat.isBoolModified(setting));
        return row;
    }

    /** Turns the other of two exclusive options off, in the settings and on screen. */
    static void turnOff(Activity host, FeatureBoolSetting setting, View row) {
        if (!setting.get()) {
            return;
        }
        setting.set(host, false);
        View toggle = row instanceof ViewGroup ? ((ViewGroup) row).getChildAt(((ViewGroup) row).getChildCount() - 1) : null;
        if (toggle instanceof LocketToggleView) {
            ((LocketToggleView) toggle).setChecked(false, false);
        }
    }

    void registerSection(LinearLayout parent, String headerTitle, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        TextView header = self.ui.addSection(parent, headerTitle, card);
        LocketUiKit.setHeadingRole(header);
        self.searchSections.add(new LocketExtraDialog.SearchSection(header, card));
    }

    void registerSearchEntry(View rowView, OptionGroupViews optionGroup, String primaryText,
            String subOptionsText, LocketExtraDialog.FilterCategory category, LocketExtraDialog.RowGate modifiedCheck) {
        if (rowView == null) {
            return;
        }
        String renderedText = collectRenderedText(rowView);
        String primaryWithRendered = primaryText + " " + renderedText;
        String subWithRendered = subOptionsText + (renderedText.isEmpty() ? "" : " " + renderedText);
        self.searchEntries.add(new LocketExtraDialog.SearchEntry(rowView, optionGroup, LocketExtraDialog.normalizeForSearch(primaryWithRendered),
                LocketExtraDialog.normalizeForSearch(subWithRendered), category, modifiedCheck));
    }

    private static String collectRenderedText(View root) {
        StringBuilder sb = new StringBuilder();
        int[] budget = {48};
        appendRenderedText(root, sb, budget);
        return sb.toString();
    }

    private static void appendRenderedText(View view, StringBuilder out, int[] budget) {
        if (view == null || budget[0] <= 0) {
            return;
        }
        budget[0]--;
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.length() > 0) {
                if (out.length() > 0) {
                    out.append(' ');
                }
                out.append(text);
            }
            CharSequence desc = view.getContentDescription();
            if (desc != null && desc.length() > 0) {
                out.append(' ').append(desc);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = Math.min(group.getChildCount(), 24);
            for (int i = 0; i < count; i++) {
                appendRenderedText(group.getChildAt(i), out, budget);
            }
        }
    }

    void clearSearch(boolean dismissKeyboard) {
        if (self.searchInput != null) {
            if (self.searchInput.length() == 0) {
                applySearchFilter("", true);
            } else {
                self.searchInput.setText("");
            }
            if (dismissKeyboard) {
                self.searchInput.clearFocus();
                hideSoftKeyboard(self.searchInput);
            }
        }
        if (dismissKeyboard && self.sheetContainer != null) {
            self.sheetContainer.requestFocus();
        }
    }

    void hideSoftKeyboard(View view) {
        Activity host = self.getHostActivity();
        if (host == null || view == null) {
            return;
        }
        try {
            InputMethodManager imm = (InputMethodManager) host.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (RuntimeException ignored) {
        }
    }

    void applySearchFilter(String rawQuery, boolean resetScroll) {
        String trimmed = LocketExtraDialog.normalizeForSearch(rawQuery);
        boolean queryActive = !trimmed.isEmpty();
        boolean categoryActive = self.activeCategory != LocketExtraDialog.FilterCategory.ALL;
        boolean filtering = queryActive || categoryActive;
        if (self.searchClearBtn != null) {
            self.searchClearBtn.setVisibility(queryActive ? View.VISIBLE : View.GONE);
        }

        String[] tokens = LocketExtraDialog.tokenizeQuery(trimmed);
        int visibleCount = 0;

        for (LocketExtraDialog.SearchEntry entry : self.searchEntries) {
            boolean matchesCategory;
            if (!categoryActive) {
                matchesCategory = true;
            } else if (self.activeCategory == LocketExtraDialog.FilterCategory.MODIFIED) {
                matchesCategory = entry.modifiedCheck != null && entry.modifiedCheck.isAllowed();
            } else {
                matchesCategory = entry.category == self.activeCategory;
            }
            if (!matchesCategory) {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
                continue;
            }
            if (!queryActive) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(true);
                }
                visibleCount++;
                continue;
            }
            if (LocketExtraDialog.matchesAllTokens(entry.primaryText, entry.subOptionsText, tokens)) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    boolean expandForSub =
                            !entry.subOptionsText.isEmpty() && LocketExtraDialog.matchesAnyToken(entry.subOptionsText, tokens);
                    entry.optionGroup.setGroupVisible(true);
                    entry.optionGroup.setSearchExpanded(expandForSub);
                }
                visibleCount++;
            } else {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
            }
        }

        for (LocketExtraDialog.SubGroup sg : self.subGroups) {
            boolean anyRowVisible = false;
            for (View row : sg.rows) {
                if (row != null && row.getVisibility() == View.VISIBLE) {
                    anyRowVisible = true;
                    break;
                }
            }
            sg.headerView.setVisibility(anyRowVisible ? View.VISIBLE : View.GONE);
        }

        for (LocketExtraDialog.SearchSection section : self.searchSections) {
            boolean hasVisible = self.ui.syncCardDividers(section.card);
            int vis = hasVisible ? View.VISIBLE : View.GONE;
            section.headerView.setVisibility(vis);
            section.card.setVisibility(vis);
        }

        if (self.searchCountPill != null) {
            if (filtering) {
                self.searchCountPill.setText(visibleCount == 1
                        ? LocketStrings.t("locket.1_match")
                        : LocketStrings.t("locket.d_matches", visibleCount));
                self.searchCountPill.setVisibility(View.VISIBLE);
            } else {
                self.searchCountPill.setVisibility(View.GONE);
            }
        }
        if (self.emptySearchBtn != null) {
            self.emptySearchBtn.setText(categoryActive
                    ? LocketStrings.t("locket.show_all")
                    : LocketStrings.t("locket.clear_search"));
        }
        if (self.emptySearchView != null) {
            self.emptySearchView.setVisibility(filtering && visibleCount == 0 ? View.VISIBLE : View.GONE);
        }
        if (self.legendView != null) {
            self.legendView.setVisibility(filtering ? View.GONE : View.VISIBLE);
        }
        if (resetScroll && self.contentScrollView != null) {
            self.contentScrollView.scrollTo(0, 0);
        }
    }
}
