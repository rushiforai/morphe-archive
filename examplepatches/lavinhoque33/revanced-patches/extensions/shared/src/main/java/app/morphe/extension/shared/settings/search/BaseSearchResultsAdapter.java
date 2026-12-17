/*
 * Copyright (C) 2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 *
 * This file is the product of multiple backports between ReVanced and RVX.
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-11-30.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.shared.settings.search;

import static app.morphe.extension.shared.utils.ResourceUtils.getIdIdentifier;

import android.app.Dialog;
import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.regex.Pattern;

import app.morphe.extension.shared.settings.preference.ColorPickerPreference;
import app.morphe.extension.shared.settings.preference.NewIndicatorSpan;
import app.morphe.extension.shared.settings.preference.RangeSliderPreference;
import app.morphe.extension.shared.settings.preference.SliderPreference;
import app.morphe.extension.shared.ui.ColorDot;
import app.morphe.extension.shared.utils.BaseThemeUtils;

/**
 * Adapter for displaying search results in the overlay ListView.
 */
@SuppressWarnings("deprecation")
public class BaseSearchResultsAdapter extends ArrayAdapter<BaseSearchResultItem> {
    protected final LayoutInflater inflater;
    protected final BaseSearchViewController.BasePreferenceFragment fragment;
    protected final BaseSearchViewController searchViewController;

    protected static final int ID_PREFERENCE_TITLE = getIdIdentifier(
            "preference_title");
    protected static final int ID_PREFERENCE_SUMMARY = getIdIdentifier(
            "preference_summary");
    protected static final int ID_PREFERENCE_PATH = getIdIdentifier(
            "preference_path");
    protected static final int ID_PREFERENCE_SWITCH = getIdIdentifier(
            "preference_switch");
    protected static final int ID_PREFERENCE_REVEAL = getIdIdentifier(
            "preference_reveal");
    protected static final int ID_PREFERENCE_COLOR_DOT = getIdIdentifier(
            "preference_color_dot");
    protected static final int ID_PREFERENCE_SLIDER = getIdIdentifier(
            "preference_slider");
    protected static final int ID_PREFERENCE_SLIDER_MIN = getIdIdentifier(
            "preference_slider_min");
    protected static final int ID_PREFERENCE_SLIDER_MAX = getIdIdentifier(
            "preference_slider_max");
    protected static final int ID_PREFERENCE_SLIDER_VALUE = getIdIdentifier(
            "preference_slider_value");
    protected static final int ID_PREFERENCE_RANGE_SLIDER = getIdIdentifier(
            "preference_range_slider");

    protected static class RegularViewHolder {
        TextView titleView;
        TextView summaryView;
    }

    protected static class SwitchViewHolder {
        View reveal;
        TextView titleView;
        TextView summaryView;
        Switch switchWidget;
    }

    protected static class SliderViewHolder {
        TextView titleView;
        TextView summaryView;
        TextView minLabel;
        TextView maxLabel;
        TextView valueLabel;
        SeekBar slider;
    }

    protected static class RangeSliderViewHolder {
        TextView titleView;
        TextView summaryView;
        TextView minLabel;
        TextView maxLabel;
        TextView valueLabel;
        RangeSliderPreference.RangeSeekBar slider;
    }

    protected static class ColorViewHolder {
        TextView titleView;
        TextView summaryView;
        View colorDot;
    }

    protected static class GroupHeaderViewHolder {
        TextView pathView;
    }

    protected static class NoResultsViewHolder {
        TextView titleView;
        TextView summaryView;
        ImageView iconView;
    }

    public BaseSearchResultsAdapter(Context context, List<BaseSearchResultItem> items,
                                    BaseSearchViewController.BasePreferenceFragment fragment,
                                    BaseSearchViewController searchViewController) {
        super(context, 0, items);
        this.inflater = LayoutInflater.from(context);
        this.fragment = fragment;
        this.searchViewController = searchViewController;
    }

    @Override
    public int getItemViewType(int position) {
        BaseSearchResultItem item = getItem(position);
        if (item instanceof BaseSearchResultItem.ViewItem) return IGNORE_ITEM_VIEW_TYPE;
        return item == null ? 0 : item.preferenceType.ordinal();
    }

    @Override
    public int getViewTypeCount() {
        return BaseSearchResultItem.ViewType.values().length;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        BaseSearchResultItem item = getItem(position);
        if (item == null) return new View(getContext());
        if (item instanceof BaseSearchResultItem.ViewItem row) return row.view;
        // Use the ViewType enum.
        BaseSearchResultItem.ViewType viewType = item.preferenceType;
        // Create or reuse preference view based on type.
        return createPreferenceView(item, convertView, viewType, parent);
    }

    @Override
    public boolean areAllItemsEnabled() {
        return false;
    }

    @Override
    public boolean isEnabled(int position) {
        BaseSearchResultItem item = getItem(position);
        return item != null && item.preferenceType != BaseSearchResultItem.ViewType.NO_RESULTS
                && !(item instanceof BaseSearchResultItem.ViewItem)
                && (!(item instanceof BaseSearchResultItem.GroupHeaderItem header) || header.navigable);
    }

    /**
     * Creates or reuses a view for the given SearchResultItem.
     * <p>
     * Thanks to {@link #getItemViewType(int)} and {@link #getViewTypeCount()}, ListView knows
     * how many different row types exist and keeps a separate "recycling pool" for each.
     * That means convertView passed here is ALWAYS of the correct type for this position.
     * So only need to check if (view == null), and if so – inflate a new layout and create the proper ViewHolder.
     */
    protected View createPreferenceView(BaseSearchResultItem item, View convertView,
                                        BaseSearchResultItem.ViewType viewType, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflateViewForType(viewType, parent);
            createViewHolderForType(view, viewType);
        }

        // Retrieve the cached ViewHolder.
        Object holder = view.getTag();
        bindDataToViewHolder(item, holder, viewType, view);
        return view;
    }

    protected View inflateViewForType(BaseSearchResultItem.ViewType viewType, ViewGroup parent) {
        return inflater.inflate(viewType.getLayoutResourceId(), parent, false);
    }

    protected void createViewHolderForType(View view, BaseSearchResultItem.ViewType viewType) {
        switch (viewType) {
            case REGULAR, LIST -> {
                RegularViewHolder regularHolder = new RegularViewHolder();
                regularHolder.titleView = view.findViewById(ID_PREFERENCE_TITLE);
                regularHolder.summaryView = view.findViewById(ID_PREFERENCE_SUMMARY);
                view.setTag(regularHolder);
            }
            case SWITCH -> {
                SwitchViewHolder switchHolder = new SwitchViewHolder();
                switchHolder.reveal = view.findViewById(ID_PREFERENCE_REVEAL);
                switchHolder.titleView = view.findViewById(ID_PREFERENCE_TITLE);
                switchHolder.summaryView = view.findViewById(ID_PREFERENCE_SUMMARY);
                switchHolder.switchWidget = view.findViewById(ID_PREFERENCE_SWITCH);
                view.setTag(switchHolder);
            }
            case SLIDER -> {
                SliderViewHolder sliderHolder = new SliderViewHolder();
                sliderHolder.titleView = view.findViewById(ID_PREFERENCE_TITLE);
                sliderHolder.summaryView = view.findViewById(ID_PREFERENCE_SUMMARY);
                sliderHolder.minLabel = view.findViewById(ID_PREFERENCE_SLIDER_MIN);
                sliderHolder.maxLabel = view.findViewById(ID_PREFERENCE_SLIDER_MAX);
                sliderHolder.valueLabel = view.findViewById(ID_PREFERENCE_SLIDER_VALUE);
                sliderHolder.slider = view.findViewById(ID_PREFERENCE_SLIDER);
                view.setTag(sliderHolder);
            }
            case RANGE_SLIDER -> {
                RangeSliderViewHolder sliderHolder = new RangeSliderViewHolder();
                sliderHolder.titleView = view.findViewById(ID_PREFERENCE_TITLE);
                sliderHolder.summaryView = view.findViewById(ID_PREFERENCE_SUMMARY);
                sliderHolder.minLabel = view.findViewById(ID_PREFERENCE_SLIDER_MIN);
                sliderHolder.maxLabel = view.findViewById(ID_PREFERENCE_SLIDER_MAX);
                sliderHolder.valueLabel = view.findViewById(ID_PREFERENCE_SLIDER_VALUE);
                sliderHolder.slider = view.findViewById(ID_PREFERENCE_RANGE_SLIDER);
                view.setTag(sliderHolder);
            }
            case COLOR_PICKER -> {
                ColorViewHolder colorHolder = new ColorViewHolder();
                colorHolder.titleView = view.findViewById(ID_PREFERENCE_TITLE);
                colorHolder.summaryView = view.findViewById(ID_PREFERENCE_SUMMARY);
                colorHolder.colorDot = view.findViewById(ID_PREFERENCE_COLOR_DOT);
                view.setTag(colorHolder);
            }
            case GROUP_HEADER -> {
                GroupHeaderViewHolder groupHolder = new GroupHeaderViewHolder();
                groupHolder.pathView = view.findViewById(ID_PREFERENCE_PATH);
                view.setTag(groupHolder);
            }
            case NO_RESULTS -> {
                NoResultsViewHolder noResultsHolder = new NoResultsViewHolder();
                noResultsHolder.titleView = view.findViewById(ID_PREFERENCE_TITLE);
                noResultsHolder.summaryView = view.findViewById(ID_PREFERENCE_SUMMARY);
                noResultsHolder.iconView = view.findViewById(android.R.id.icon);
                view.setTag(noResultsHolder);
            }
            default -> throw new IllegalStateException("Unknown viewType: " + viewType);
        }
    }

    protected void bindDataToViewHolder(BaseSearchResultItem item, Object holder,
                                        BaseSearchResultItem.ViewType viewType, View view) {
        switch (viewType) {
            case REGULAR, LIST ->
                    bindRegularViewHolder(item, (RegularViewHolder) holder, view);
            case SWITCH -> bindSwitchViewHolder(item, (SwitchViewHolder) holder, view);
            case SLIDER -> bindSliderViewHolder(item, (SliderViewHolder) holder, view);
            case RANGE_SLIDER -> bindRangeSliderViewHolder(item, (RangeSliderViewHolder) holder, view);
            case COLOR_PICKER -> bindColorViewHolder(item, (ColorViewHolder) holder, view);
            case GROUP_HEADER ->
                    bindGroupHeaderViewHolder(item, (GroupHeaderViewHolder) holder, view);
            case NO_RESULTS -> bindNoResultsViewHolder(item, (NoResultsViewHolder) holder);
            default -> throw new IllegalStateException("Unknown viewType: " + viewType);
        }
    }

    protected void bindRegularViewHolder(BaseSearchResultItem item, RegularViewHolder holder, View view) {
        BaseSearchResultItem.PreferenceSearchItem prefItem = (BaseSearchResultItem.PreferenceSearchItem) item;
        prefItem.refreshHighlighting();
        holder.titleView.setText(item.highlightedTitle);
        holder.summaryView.setText(item.highlightedSummary);
        holder.summaryView.setVisibility(TextUtils.isEmpty(item.highlightedSummary) ? View.GONE : View.VISIBLE);
        setupPreferenceView(view, holder.titleView, holder.summaryView, prefItem);
    }

    protected void bindSwitchViewHolder(BaseSearchResultItem item, SwitchViewHolder holder, View view) {
        BaseSearchResultItem.PreferenceSearchItem prefItem = (BaseSearchResultItem.PreferenceSearchItem) item;
        SwitchPreference switchPref = (SwitchPreference) prefItem.preference;
        holder.titleView.setText(item.highlightedTitle);
        Switch widget = holder.switchWidget;
        widget.setOnCheckedChangeListener(null);

        if (widget.isChecked() != switchPref.isChecked()) {
            widget.setChecked(switchPref.isChecked());
            widget.jumpDrawablesToCurrentState();
        }

        prefItem.refreshHighlighting();
        holder.summaryView.setText(prefItem.highlightedSummary);
        holder.summaryView.setVisibility(TextUtils.isEmpty(prefItem.highlightedSummary) ? View.GONE : View.VISIBLE);
        setupPreferenceView(view, holder.titleView, holder.summaryView, prefItem);

        // The text and the toggle are separate focus targets. Tapping the surrounding row still reveals it.
        view.setFocusable(false);
        holder.reveal.setFocusable(true);
        holder.reveal.setOnClickListener(ignored -> view.performClick());
        holder.reveal.setOnLongClickListener(ignored -> view.performLongClick());

        // Only the explicit toggle edits the setting. Use the native click to honor its change listener and veto.
        widget.setContentDescription(NewIndicatorSpan.removeFrom(switchPref.getTitle()));
        widget.setClickable(true);
        widget.setEnabled(switchPref.isEnabled());
        widget.setFocusable(switchPref.isEnabled());
        widget.setOnCheckedChangeListener((button, checked) -> {
            if (checked != switchPref.isChecked()) {
                PreferenceScreen owner = prefItem.containingSubPage();
                if (owner == null) owner = fragment.getPreferenceScreenForSearch();
                if (owner != null) SettingsSearchNavigation.performPreferenceClick(owner, switchPref);
                button.setChecked(switchPref.isChecked());
                notifyDataSetChanged();
            }
        });
    }

    protected void bindSliderViewHolder(BaseSearchResultItem item, SliderViewHolder holder, View view) {
        BaseSearchResultItem.PreferenceSearchItem prefItem = (BaseSearchResultItem.PreferenceSearchItem) item;
        SliderPreference sliderPreference = (SliderPreference) prefItem.preference;
        prefItem.refreshHighlighting();

        holder.titleView.setText(item.highlightedTitle);
        holder.summaryView.setText(item.highlightedSummary);
        holder.summaryView.setVisibility(
                SliderPreference.areSummariesVisible() && !TextUtils.isEmpty(item.highlightedSummary)
                        ? View.VISIBLE : View.GONE
        );
        sliderPreference.bindInlineSlider(
                holder.slider,
                holder.minLabel,
                holder.maxLabel,
                holder.valueLabel
        );
        setupPreferenceView(view, holder.titleView, holder.summaryView, prefItem);
        holder.valueLabel.setOnLongClickListener(ignored -> {
            navigateAndScrollToPreference(item);
            return true;
        });
    }

    protected void bindRangeSliderViewHolder(BaseSearchResultItem item,
                                             RangeSliderViewHolder holder,
                                             View view) {
        BaseSearchResultItem.PreferenceSearchItem prefItem =
                (BaseSearchResultItem.PreferenceSearchItem) item;
        RangeSliderPreference sliderPreference = (RangeSliderPreference) prefItem.preference;
        prefItem.refreshHighlighting();

        holder.titleView.setText(item.highlightedTitle);
        holder.summaryView.setText(item.highlightedSummary);
        holder.summaryView.setVisibility(
                SliderPreference.areSummariesVisible() && !TextUtils.isEmpty(item.highlightedSummary)
                        ? View.VISIBLE : View.GONE
        );
        sliderPreference.bindInlineSlider(
                holder.slider,
                holder.minLabel,
                holder.maxLabel,
                holder.valueLabel
        );
        setupPreferenceView(view, holder.titleView, holder.summaryView, prefItem);
        holder.valueLabel.setOnLongClickListener(ignored -> {
            navigateAndScrollToPreference(item);
            return true;
        });
    }

    protected void bindColorViewHolder(BaseSearchResultItem item, ColorViewHolder holder, View view) {
        BaseSearchResultItem.PreferenceSearchItem prefItem = (BaseSearchResultItem.PreferenceSearchItem) item;
        prefItem.refreshHighlighting();
        holder.titleView.setText(item.highlightedTitle);
        holder.summaryView.setText(item.highlightedSummary);
        holder.summaryView.setVisibility(TextUtils.isEmpty(item.highlightedSummary) ? View.GONE : View.VISIBLE);
        ColorDot.applyColorDot(holder.colorDot, prefItem.getColor(), prefItem.preference.isEnabled());
        setupPreferenceView(view, holder.titleView, holder.summaryView, prefItem);
    }

    protected void bindGroupHeaderViewHolder(BaseSearchResultItem item, GroupHeaderViewHolder holder, View view) {
        holder.pathView.setText(item.highlightedTitle);
        boolean navigable = ((BaseSearchResultItem.GroupHeaderItem) item).navigable;
        view.setOnClickListener(navigable ? ignored -> navigateAndScrollToPreference(item) : null);
        view.setClickable(navigable);
        view.setFocusable(navigable);
    }

    protected void bindNoResultsViewHolder(BaseSearchResultItem item, NoResultsViewHolder holder) {
        holder.titleView.setText(item.highlightedTitle);
        holder.summaryView.setText(item.highlightedSummary);
        holder.summaryView.setVisibility(TextUtils.isEmpty(item.highlightedSummary) ? View.GONE : View.VISIBLE);
        bindStatusIcon(holder.iconView);
    }

    /**
     * Gives the row that shows there are no results the icon of the search, or hides the icon without one.
     */
    private void bindStatusIcon(ImageView iconView) {
        final int icon = searchViewController.getStatusIconIdentifier();
        iconView.setVisibility(icon == 0 ? View.GONE : View.VISIBLE);

        if (icon != 0) {
            iconView.setImageResource(icon);
        }
    }

    private void setupPreferenceView(View view, TextView titleView, TextView summaryView,
                                     BaseSearchResultItem.PreferenceSearchItem item) {
        Preference preference = item.preference;
        boolean enabled = preference.isEnabled();
        titleView.setEnabled(enabled);
        summaryView.setEnabled(enabled);

        // In light mode the disabled text color already supplies the correct alpha.
        if (BaseThemeUtils.isDarkModeEnabled()) {
            titleView.setAlpha(enabled ? 1.0f : ColorPickerPreference.DISABLED_ALPHA);
        }

        view.setFocusable(true);
        view.setOnClickListener(ignored -> navigateAndScrollToPreference(item));
        view.setOnLongClickListener(ignored -> {
            navigateAndScrollToPreference(item);
            return true;
        });
    }

    /**
     * Reveals a result without firing its preference action. A group heading reveals only the page.
     */
    public void navigateAndScrollToPreference(BaseSearchResultItem item) {
        if (item.preferenceType == BaseSearchResultItem.ViewType.NO_RESULTS
                || item instanceof BaseSearchResultItem.ViewItem
                || (item instanceof BaseSearchResultItem.GroupHeaderItem header && !header.navigable)) return;

        BaseSearchResultItem.PreferenceSearchItem result =
                item instanceof BaseSearchResultItem.PreferenceSearchItem preferenceItem ? preferenceItem : null;
        Pattern query = result == null ? null : result.lastQueryPattern;

        searchViewController.closeSearch();
        if (!searchViewController.openSearchResultPage(item.screenPath) || result == null) return;

        ListView list = findPreferenceList(item.containingSubPage());
        if (list != null) SettingsSearchNavigation.revealPreference(list, result.preference, query);
    }

    @Nullable
    private ListView findPreferenceList(@Nullable PreferenceScreen subPage) {
        if (subPage != null) {
            Dialog dialog = subPage.getDialog();
            return dialog == null ? null : dialog.findViewById(android.R.id.list);
        }

        View root = fragment.getView();
        return root == null ? null : root.findViewById(android.R.id.list);
    }
}
