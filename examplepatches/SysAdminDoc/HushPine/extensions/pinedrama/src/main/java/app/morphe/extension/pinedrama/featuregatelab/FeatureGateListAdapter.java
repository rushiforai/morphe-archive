/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.featuregatelab;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.pinedrama.settings.preference.SettingsUi;

/**
 * List adapter rendering Feature Gate Lab catalog entries with stacked/horizontal responsive
 * layout, selection state markers, and full Switch Access / Voice Access row delegates.
 */
final class FeatureGateListAdapter extends BaseAdapter {
    private final Context context;
    private final List<FeatureGateCatalog.Entry> entries;
    private final ListView list;
    private final Map<String, FeatureGateCatalog.Entry> selection;
    private Map<String, FeatureGateLabStore.Rule> rules = Collections.emptyMap();

    /**
     * A delegate of the row's own keeps the list from installing the one that offers its
     * items' click, so the row offers both actions itself and hands each to the list's own
     * listeners. Set on every bind: the list's recycler clears a delegate from each row it
     * scraps, so one set only when the row was built was gone after the first scroll. Before
     * this, Switch Access and Voice Access could not open a gate, and Select did nothing.
     */
    private final View.AccessibilityDelegate rowActions = new View.AccessibilityDelegate() {
        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            // What the list's own delegate would have said: the row's place in the list.
            ListView gates = list;
            int position = gates == null ? AdapterView.INVALID_POSITION : gates.getPositionForView(host);
            if (position != AdapterView.INVALID_POSITION) {
                gates.onInitializeAccessibilityNodeInfoForItem(host, position, info);
            }
            info.setClickable(true);
            info.setLongClickable(true);
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);
            info.addAction(new AccessibilityNodeInfo.AccessibilityAction(
                    AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK.getId(),
                    L10n.t(host.getContext(), "Select")));
        }

        @Override
        public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
            boolean click = action == AccessibilityNodeInfo.ACTION_CLICK;
            boolean hold = action == AccessibilityNodeInfo.ACTION_LONG_CLICK;
            ListView gates = list;
            if ((click || hold) && gates != null) {
                int position = gates.getPositionForView(host);
                if (position != AdapterView.INVALID_POSITION) {
                    long id = gates.getItemIdAtPosition(position);
                    if (click) return gates.performItemClick(host, position, id);
                    AdapterView.OnItemLongClickListener listener = gates.getOnItemLongClickListener();
                    return listener != null && listener.onItemLongClick(gates, host, position, id);
                }
            }
            return super.performAccessibilityAction(host, action, arguments);
        }
    };

    FeatureGateListAdapter(
            Context context,
            List<FeatureGateCatalog.Entry> entries,
            ListView list,
            Map<String, FeatureGateCatalog.Entry> selection
    ) {
        this.context = context;
        this.entries = entries;
        this.list = list;
        this.selection = selection;
    }

    void setRules(Map<String, FeatureGateLabStore.Rule> rules) {
        this.rules = rules;
    }

    static String ruleIdentity(FeatureGateCatalog.Entry entry) {
        return entry.manager + "\n" + entry.key + "\n" + entry.type;
    }

    @Override public int getCount() { return entries.size(); }
    @Override public Object getItem(int position) { return entries.get(position); }
    @Override public long getItemId(int position) { return ruleIdentity(entries.get(position)).hashCode(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        RowHolder holder;
        if (convertView == null) {
            // Two columns work while the text is small enough for both to fit. Past that
            // the state column is squeezing three labels into a width that does not grow
            // with them, so the row stacks and each half gets the whole width.
            boolean stacked = context.getResources().getConfiguration().fontScale > 1.3f;

            LinearLayout row = new LinearLayout(context);
            row.setOrientation(stacked ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            row.setGravity(stacked ? Gravity.START : Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(FeatureGateLabUi.dp(context, 84));
            row.setPadding(
                    FeatureGateLabUi.dp(context, 16),
                    FeatureGateLabUi.dp(context, 16),
                    FeatureGateLabUi.dp(context, 16),
                    FeatureGateLabUi.dp(context, 16)
            );

            // Ahead of the text, and only there while the row is one of the chosen ones. The
            // activated fill behind the row says the same thing in colour; this says it
            // again in a shape, for a reader who cannot tell the two fills apart.
            ImageView chosenMark = new ImageView(context);
            chosenMark.setImageDrawable(SettingsUi.checkMark(context));
            chosenMark.setVisibility(View.GONE);
            chosenMark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(
                    FeatureGateLabUi.dp(context, 24), FeatureGateLabUi.dp(context, 24));
            markParams.setMarginEnd(FeatureGateLabUi.dp(context, 8));
            row.addView(chosenMark, markParams);

            LinearLayout textColumn = new LinearLayout(context);
            textColumn.setOrientation(LinearLayout.VERTICAL);
            TextView title = FeatureGateLabUi.text(context, "", 16, SettingsUi.textPrimary(), Typeface.BOLD);
            title.setMaxLines(2);
            TextView key = FeatureGateLabUi.label(context, "");
            key.setTypeface(Typeface.MONOSPACE);
            key.setPadding(0, FeatureGateLabUi.dp(context, 6), 0, 0);
            key.setSingleLine(!stacked);
            key.setMaxLines(stacked ? 2 : 1);
            key.setEllipsize(stacked ? null : TextUtils.TruncateAt.MIDDLE);
            textColumn.addView(title, FeatureGateLabUi.matchWrap());
            textColumn.addView(key, FeatureGateLabUi.matchWrap());
            row.addView(textColumn, stacked
                    ? new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT)
                    : new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            int sideGravity = stacked ? Gravity.START : Gravity.END;
            LinearLayout stateColumn = new LinearLayout(context);
            stateColumn.setOrientation(LinearLayout.VERTICAL);
            stateColumn.setGravity(sideGravity | Gravity.CENTER_VERTICAL);
            TextView type = FeatureGateLabUi.text(
                    context, "", SettingsUi.TEXT_LABEL, SettingsUi.textSecondary(), Typeface.BOLD);
            type.setGravity(sideGravity);
            TextView state = FeatureGateLabUi.text(
                    context, "", SettingsUi.TEXT_LABEL, SettingsUi.textSecondary(), Typeface.NORMAL);
            state.setGravity(sideGravity);
            TextView value = FeatureGateLabUi.text(
                    context, "", SettingsUi.TEXT_LABEL, SettingsUi.textPrimary(), Typeface.NORMAL);
            value.setGravity(sideGravity);
            // The value is the reason the row is worth reading. Given the width it wraps
            // rather than shortening; only past three lines is there nothing else to do.
            value.setSingleLine(false);
            value.setMaxLines(3);
            value.setEllipsize(TextUtils.TruncateAt.END);
            stateColumn.addView(type, FeatureGateLabUi.matchWrap());
            stateColumn.addView(value, FeatureGateLabUi.matchWrap());
            stateColumn.addView(state, FeatureGateLabUi.matchWrap());
            LinearLayout.LayoutParams stateParams = stacked
                    ? new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT)
                    : new LinearLayout.LayoutParams(
                            FeatureGateLabUi.dp(context, 116),
                            ViewGroup.LayoutParams.WRAP_CONTENT);
            if (stacked) stateParams.setMargins(0, FeatureGateLabUi.dp(context, 8), 0, 0);
            row.addView(stateColumn, stateParams);

            holder = new RowHolder(title, key, type, value, state, chosenMark);
            row.setTag(holder);
            convertView = row;
        } else {
            holder = (RowHolder) convertView.getTag();
        }
        convertView.setAccessibilityDelegate(rowActions);

        FeatureGateCatalog.Entry entry = entries.get(position);
        FeatureGateLabStore.Rule rule = rules.get(ruleIdentity(entry));
        holder.title.setText(entry.title);
        holder.key.setText(entry.key);
        holder.type.setText(L10n.t(holder.type.getContext(), entry.shortSourceName()) + " " + entry.type);
        String shownValue;
        if (rule != null && rule.enabled && FeatureGateLabStore.masterEnabled()) {
            shownValue = L10n.f(context, "Returns %1$s", rule.value);
        } else if (entry.loaded) {
            shownValue = L10n.f(context, "Current %1$s", entry.currentValue);
        } else if (rule != null) {
            shownValue = L10n.f(context, "Saved %1$s", rule.value);
        } else {
            shownValue = L10n.t(context, "No current value");
        }
        holder.value.setText(shownValue);
        holder.value.setVisibility(entry.loaded || rule != null ? View.VISIBLE : View.GONE);
        SettingsUi.applyGroupedRow(convertView, position == 0, position == entries.size() - 1);
        // A chosen row is drawn as chosen, and says so to a screen reader further down: a
        // selection you cannot see is a selection you act on by accident.
        boolean chosen = selection.containsKey(entry.identity());
        convertView.setActivated(chosen);
        holder.chosenMark.setVisibility(chosen ? View.VISIBLE : View.GONE);
        // Every row remains actionable in selection mode. The activated surface and spoken
        // selected state carry the distinction without reducing 12sp labels below contrast.
        convertView.setAlpha(1f);

        String state;
        int stateColor;
        if (rule != null && rule.enabled && FeatureGateLabRuntime.isTriggered(entry.manager, entry.key, entry.type)) {
            state = L10n.t(context, "PineDrama read it");
            stateColor = SettingsUi.accent();
        } else if (rule != null && rule.enabled) {
            state = L10n.t(context, "Override set, not read yet");
            stateColor = FeatureGateLabUi.warningColor(context);
        } else if (rule != null) {
            state = L10n.t(context, "Saved, override off");
            stateColor = SettingsUi.textSecondary();
        } else {
            state = L10n.t(context, entry.loaded ? "Seen this session" : "Not seen yet");
            stateColor = SettingsUi.textSecondary();
        }
        holder.state.setText(state);
        holder.state.setTextColor(stateColor);
        // The row read out as one sentence. The parts are the gate's own words, and
        // only the last piece is ours, so only that one is a key.
        String spoken = L10n.f(context, "%1$s, %2$s, %3$s, %4$s, %5$s",
                entry.title, entry.key, entry.type, shownValue, state);
        convertView.setContentDescription(chosen
                ? L10n.f(context, "%1$s, selected", spoken)
                : spoken);
        return convertView;
    }

    private static final class RowHolder {
        final TextView title;
        final TextView key;
        final TextView type;
        final TextView value;
        final TextView state;
        final ImageView chosenMark;

        RowHolder(TextView title, TextView key, TextView type, TextView value, TextView state,
                ImageView chosenMark) {
            this.title = title;
            this.key = key;
            this.type = type;
            this.value = value;
            this.state = state;
            this.chosenMark = chosenMark;
        }
    }
}
