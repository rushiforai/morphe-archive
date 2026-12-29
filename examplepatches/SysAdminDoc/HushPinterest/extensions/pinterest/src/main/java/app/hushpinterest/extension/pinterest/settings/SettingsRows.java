/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.preference.TwoStatePreference;
import android.text.TextUtils;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Set;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.preference.ClearLogBufferPreference;
import app.hushpinterest.extension.shared.settings.preference.ExportDiagnosticReportPreference;
import app.hushpinterest.extension.shared.settings.preference.ImmediateAction;

/**
 * The rows and headings the settings pages are built from, and how a screen reader hears them.
 * Every row carries an icon, so all pages share one text edge. A switch that stops something
 * Pinterest does takes the stop sign.
 */
@SuppressWarnings("deprecation")
final class SettingsRows {
    private SettingsRows() {}

    static PreferenceCategory category(PreferenceScreen screen, String title) {
        PreferenceCategory category = new Heading(screen.getContext());
        category.setTitle(title);
        screen.addPreference(category);
        return category;
    }

    static void patchToggle(PreferenceCategory category, Context context, Set<PatchFamily> build,
                            PatchFamily family, BooleanSetting setting, String title, String summary, String icon) {
        if (build.contains(family)) {
            category.addPreference(mark(toggle(context, setting, title, family.coverageSummary(summary)), icon));
        }
    }

    static SwitchPreference toggle(Context context, BooleanSetting setting, String title, String summary) {
        SwitchPreference preference = new Toggle(context);
        preference.setKey(setting.key);
        preference.setTitle(title);
        preference.setSummary(summary);
        return preference;
    }

    static Preference mark(Preference row, String icon) {
        row.setIcon(SettingsIcons.icon(row.getContext(), icon, ScreenColors.DEFAULT.heading));
        return row;
    }

    static Preference info(Context context, String title, String summary) {
        Preference preference = new Row(context);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setSelectable(false);
        preference.setPersistent(false);
        return preference;
    }

    /**
     * Lets a row's title and summary wrap to as many lines as they need. Android draws a row's
     * title on one line and cuts its summary at ten, and at 200% text size the paused card, the
     * Pause row and the list of what Pause can't reach ran past ten lines and lost their ends.
     */
    static void showAllText(View row) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) {
            title.setSingleLine(false);
            title.setMaxLines(Integer.MAX_VALUE);
        }
        TextView summary = row.findViewById(android.R.id.summary);
        if (summary != null) summary.setMaxLines(Integer.MAX_VALUE);
    }

    /** A section title, which a screen reader announces as a heading so a reader can jump between sections. */
    static final class Heading extends PreferenceCategory {
        Heading(Context context) {
            super(context);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            view.setAccessibilityHeading(true);
            showAllText(view);
            ScreenColors.heading(view);
        }
    }

    /** A row of text, which a screen reader calls a button when a tap does something. */
    static final class Row extends Preference implements ImmediateAction {
        /** Set on a row whose tap does what it says at once, which then goes without a chevron. */
        boolean actsAtOnce;
        /** Set on a row that opens in place under itself, whose chevron points down, or up while it's {@link #unfolded}. */
        boolean unfolds;
        boolean unfolded;
        /**
         * What the row does, kept behind its "?" while it's the whole line, so the row reads as its
         * name alone (the main page's bottom rows, 2026-12-28). A different line put there later,
         * like a result, shows under the name as usual.
         */
        @Nullable CharSequence explained;

        Row(Context context) {
            super(context);
        }

        @Override
        public boolean actsOnTap() {
            return actsAtOnce;
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            boolean behind = explained != null && TextUtils.equals(explained, getSummary());
            if (behind) DescriptionInfo.bindExplained(view, this, ScreenColors.DEFAULT);
            else DescriptionInfo.clear(view);
            view.setAccessibilityDelegate(!isSelectable() ? null
                    : behind ? new DescribedSemantics(this, Button.class) : new RowSemantics(this, Button.class));
        }
    }

    /** A switch row, which a screen reader calls a switch and reads as on or off. */
    static final class Toggle extends SwitchPreference {
        Toggle(Context context) {
            super(context);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            // The row says it's a switch and whether it's on. Read as well, the drawn one said both again.
            View drawn = view.findViewById(android.R.id.switch_widget);
            if (drawn != null) drawn.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            boolean behind = DescriptionInfo.behindInfo(this);
            if (behind) DescriptionInfo.bind(view, this, ScreenColors.DEFAULT);
            else DescriptionInfo.clear(view);
            // A switch that changes what the app tells Pinterest ends in a red line led by a red !.
            // With the description behind the ?, it keeps only that line in sight.
            PinterestSees.paint(view, this, ScreenColors.DEFAULT, behind && isEnabled()
                    && !DescriptionInfo.descriptionsShown(view.getContext()));
            view.setAccessibilityDelegate(behind ? new DescribedSemantics(this) : new RowSemantics(this, Switch.class));
        }
    }

    /**
     * A choice row: a ? at the end of its title when it has a picture, which a screen reader opens
     * with Show description, and a button to a screen reader either way.
     */
    static void bindChoice(View view, Preference row) {
        boolean pictured = DescriptionInfo.behindInfo(row);
        if (pictured) DescriptionInfo.bind(view, row, ScreenColors.DEFAULT);
        else DescriptionInfo.clear(view);
        view.setAccessibilityDelegate(pictured ? new DescribedSemantics(row, Button.class)
                : new RowSemantics(row, Button.class));
    }

    /** A switch row's semantics with Show description, which opens the sheet the ? opens. */
    static final class DescribedSemantics extends RowSemantics {
        private final Preference row;

        DescribedSemantics(Preference row) {
            this(row, Switch.class);
        }

        DescribedSemantics(Preference row, Class<? extends View> role) {
            super(row, role);
            this.row = row;
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            info.addAction(new AccessibilityNodeInfo.AccessibilityAction(DescriptionInfo.SHOW_ACTION,
                    DescriptionInfo.actionLabel()));
        }

        @Override
        public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
            if (action == DescriptionInfo.SHOW_ACTION) {
                DescriptionInfo.open(host.getContext(), row);
                return true;
            }
            return super.performAccessibilityAction(host, action, arguments);
        }
    }

    static final class ExportRow extends ExportDiagnosticReportPreference {
        ExportRow(Context context) {
            super(context);
        }

        /** The two choices as cards, each saying what it does under its name. */
        @Override
        protected ListAdapter choices(Context dialogContext) {
            ScreenColors colors = ScreenColors.DEFAULT;
            // Copy acts at once; only Save opens the file picker, so only it carries the chevron.
            return new ChoiceCards(colors,
                    new CharSequence[]{L10n.t(getContext(), "Copy quick report"),
                            L10n.t(getContext(), "Save full report")},
                    new CharSequence[]{L10n.t(getContext(), "Copy a short report to the clipboard."),
                            fullReportSummary()},
                    new boolean[]{false, true});
        }

        /**
         * The screen's colours, before the dialog is shown so its first layout measures them. The
         * cards bring their own spacing and press ripple, so the list draws no divider and no
         * highlight of its own over them.
         */
        @Override
        protected void onDialogCreated(AlertDialog dialog) {
            ListView list = dialog.getListView();
            if (list != null) {
                list.setDivider(null);
                list.setSelector(new ColorDrawable(Color.TRANSPARENT));
            }
            ScreenColors.dialog(dialog);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
        }
    }

    static final class ClearRow extends ClearLogBufferPreference {
        ClearRow(Context context) {
            super(context);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
        }
    }

    /** Export settings or Import settings. */
    static final class BackupRow extends SettingsBackupPreference {
        BackupRow(HushPinterestPreferenceFragment page, Context context, int action, String title, String summary) {
            super(page, context, action, title, summary);
        }

        /**
         * What Export or Import does goes behind the row's "?" while it's the whole line, so the
         * main page's bottom rows are their names alone (the 2026-12-28 review). A run's result put
         * there shows the line again.
         */
        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            boolean behind = isEnabled() && TextUtils.equals(restingSummary(), getSummary());
            if (behind) DescriptionInfo.bindExplained(view, this, ScreenColors.DEFAULT);
            else DescriptionInfo.clear(view);
            view.setAccessibilityDelegate(behind ? new DescribedSemantics(this, Button.class)
                    : new RowSemantics(this, Button.class));
        }
    }

    /**
     * What a screen reader hears about a row a tap acts on. The list itself gives such a row its
     * place and a click action and no role, and the switch drawn in a switch row can't take
     * focus, so on its own a switch row said neither that it was a switch nor whether it was on.
     * A double tap goes through the list, the way a tap does, so the preference's own click runs.
     */
    static class RowSemantics extends View.AccessibilityDelegate {
        private final Preference preference;
        private final Class<? extends View> role;

        RowSemantics(Preference preference, Class<? extends View> role) {
            this.preference = preference;
            this.role = role;
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            AbsListView list = listOf(host);
            int position = list == null ? AdapterView.INVALID_POSITION : list.getPositionForView(host);
            if (position != AdapterView.INVALID_POSITION) {
                list.onInitializeAccessibilityNodeInfoForItem(host, position, info);
            }
            // With a keyboard the list selects whichever row the reader is on.
            info.setSelected(false);
            info.setClassName(role.getName());
            if (preference instanceof TwoStatePreference) {
                info.setCheckable(true);
                info.setChecked(((TwoStatePreference) preference).isChecked());
            }
            if (preference.isEnabled() && !info.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)) {
                info.setClickable(true);
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);
            }
        }

        @Override
        public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
            super.onInitializeAccessibilityEvent(host, event);
            // The click event is what a screen reader answers a double tap with, so it carries the
            // state the tap left.
            event.setClassName(role.getName());
            if (preference instanceof TwoStatePreference) {
                event.setChecked(((TwoStatePreference) preference).isChecked());
            }
        }

        @Override
        public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
            AbsListView list = listOf(host);
            if (action == AccessibilityNodeInfo.ACTION_CLICK && list != null && preference.isEnabled()) {
                int position = list.getPositionForView(host);
                if (position != AdapterView.INVALID_POSITION) {
                    return list.performItemClick(host, position, list.getItemIdAtPosition(position));
                }
            }
            return super.performAccessibilityAction(host, action, arguments);
        }

        @Nullable
        static AbsListView listOf(View row) {
            return row.getParent() instanceof AbsListView ? (AbsListView) row.getParent() : null;
        }
    }
}
