package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Anchored filter menu (Screenshot 1 pattern adapted to Reddit).
 * Delegates date selection to {@link DateSheet} and inline From/In/Has picking to the main search bar.
 */
final class ChatFilters {
    /** Reddit first tested chat in the summer of 2017. No message can be older. */
    private static final LocalDate CHAT_INTRODUCED = LocalDate.of(2017, 6, 1);

    enum DraftFilter { FROM, IN_CHAT, HAS, KIND }

    interface Listener {
        void onFiltersChanged(ChatQuery.FilterSpec next, boolean messageFilterAdded);
        void onStartInlineFilter(DraftFilter draft);
        void onMenuDismissed();
    }

    private final Context context;
    private final ViewGroup overlayHost;
    private final ChatQuery.ScopeKind scopeKind;
    private final Listener listener;
    private final DateSheet dates;

    private ChatQuery.FilterSpec spec = ChatQuery.FilterSpec.EMPTY;
    private FrameLayout scrim;

    ChatFilters(Context context, ViewGroup overlayHost, ChatQuery.ScopeKind scopeKind, Listener listener) {
        this.context = context;
        this.overlayHost = overlayHost;
        this.scopeKind = scopeKind;
        this.listener = listener;
        this.dates = new DateSheet(context, overlayHost);
    }

    ChatQuery.FilterSpec spec() { return spec; }
    boolean isOpen() { return scrim != null || dates.isOpen(); }

    void restore(ChatQuery.FilterSpec restored) {
        this.spec = restored == null ? ChatQuery.FilterSpec.EMPTY : restored;
    }

    void apply(ChatQuery.FilterSpec next, boolean added) {
        spec = next == null ? ChatQuery.FilterSpec.EMPTY : next;
        listener.onFiltersChanged(spec, added);
    }

    void clearAll() {
        if (spec.isEmpty()) return;
        spec = ChatQuery.FilterSpec.EMPTY;
        listener.onFiltersChanged(spec, false);
    }

    void removeKind(ChatFilterPills.Kind kind) {
        switch (kind) {
            case IN_CHAT:
                if (spec.inRoomId != null) apply(spec.withInRoom(null, null), false);
                break;
            case FROM:
                if (spec.fromSenderId != null) apply(spec.withFrom(null, null), false);
                break;
            case HAS:
                if (spec.hasType != null) apply(spec.withHas(null), false);
                break;
            case DATE:
                if (hasDateFilter()) apply(clearDate(spec), false);
                break;
            case KIND:
                if (!spec.kinds.ids().isEmpty()) apply(spec.withKind(null), false);
                break;
        }
    }

    void removeLastActive() {
        if (hasDateFilter()) apply(clearDate(spec), false);
        else if (spec.hasType != null) apply(spec.withHas(null), false);
        else if (spec.fromSenderId != null) apply(spec.withFrom(null, null), false);
        else if (spec.inRoomId != null) apply(spec.withInRoom(null, null), false);
        else if (!spec.kinds.ids().isEmpty()) apply(spec.withKind(null), false);
    }

    void openDatePicker() {
        dismissAll();
        dates.show(context.getText(string(context, "menu_date")), chosenDates(), CHAT_INTRODUCED, LocalDate.now(),
                new DateSheet.Callback() {
                    @Override public void onDateApplied(DateSheet.Choice choice) {
                        apply(withDates(choice), choice != null);
                        listener.onMenuDismissed();
                    }

                    @Override public void onDateDismissed() { listener.onMenuDismissed(); }
                });
    }

    private DateSheet.Choice chosenDates() {
        if (spec.dateOn != null && spec.dateRangeEnd != null) {
            return DateSheet.Choice.between(spec.dateOn, spec.dateRangeEnd);
        }
        if (spec.dateOn != null) return DateSheet.Choice.on(spec.days);
        if (spec.dateBefore != null && spec.dateAfter != null) {
            return DateSheet.Choice.between(spec.dateAfter.plusDays(1), spec.dateBefore.minusDays(1));
        }
        if (spec.dateBefore != null) return DateSheet.Choice.before(spec.dateBefore);
        return spec.dateAfter == null ? null : DateSheet.Choice.after(spec.dateAfter);
    }

    private ChatQuery.FilterSpec withDates(DateSheet.Choice choice) {
        if (choice == null) return clearDate(spec);
        switch (choice.mode) {
            case BEFORE: return clearDate(spec).withBefore(choice.first());
            case AFTER: return clearDate(spec).withAfter(choice.first());
            case BETWEEN: return spec.withOn(choice.first(), choice.end);
            default: return spec.withDays(choice.days);
        }
    }

    String compactDateLabel() {
        return dateSummary(false);
    }

    private boolean hasDateFilter() {
        return spec.dateOn != null || spec.dateBefore != null || spec.dateAfter != null;
    }

    private static ChatQuery.FilterSpec clearDate(ChatQuery.FilterSpec current) {
        return current.withDays(java.util.Collections.emptySet());
    }

    private String dateSummary(boolean longForm) {
        if (spec.dateOn != null) {
            if (spec.dateRangeEnd != null && !spec.dateRangeEnd.equals(spec.dateOn)) {
                return formatDate(spec.dateOn, longForm) + " – " + formatDate(spec.dateRangeEnd, longForm);
            }
            return context.getString(string(context, "on")) + " " + formatDate(spec.dateOn, longForm)
                    + (spec.days.size() > 1 ? " +" + (spec.days.size() - 1) : "");
        }
        if (spec.dateBefore != null && spec.dateAfter != null) {
            return formatDate(spec.dateAfter, longForm) + " – " + formatDate(spec.dateBefore, longForm);
        }
        if (spec.dateBefore != null) {
            return context.getString(string(context, "before")) + " " + formatDate(spec.dateBefore, longForm);
        }
        if (spec.dateAfter != null) {
            return context.getString(string(context, "after")) + " " + formatDate(spec.dateAfter, longForm);
        }
        return null;
    }

    boolean handleBack() {
        if (dates.handleBack()) {
            listener.onMenuDismissed();
            return true;
        }
        if (scrim != null) {
            dismissMenu();
            return true;
        }
        return false;
    }

    void dismissAll() {
        dates.dismiss();
        if (scrim != null && scrim.getParent() == overlayHost) {
            overlayHost.removeView(scrim);
        }
        scrim = null;
    }

    void showMenu(View anchor) {
        dismissAll();
        int[] hostLoc = new int[2];
        int[] anchorLoc = new int[2];
        overlayHost.getLocationInWindow(hostLoc);
        anchor.getLocationInWindow(anchorLoc);
        int anchorBottom = anchorLoc[1] - hostLoc[1] + anchor.getHeight();
        int anchorEnd = anchorLoc[0] - hostLoc[0] + anchor.getWidth();
        int hostWidth = overlayHost.getWidth();
        int hostHeight = overlayHost.getHeight();
        boolean rtl = overlayHost.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;

        scrim = new FrameLayout(context);
        scrim.setBackgroundColor(Color.argb(0x52, 0, 0, 0));
        scrim.setClickable(true);
        if (Diagnostics.RECORDING) Diagnostics.watch(scrim, "filters.dismiss");
        scrim.setOnClickListener(v -> dismissMenu());

        int cardWidth = Math.min(dp(context, 272), Math.max(dp(context, 232), hostWidth - dp(context, 40)));
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(color(context, "rdt_body_color"));
        cardBg.setCornerRadius(dp(context, 16));
        cardBg.setStroke(Math.max(1, dp(context, 1) / 2), color(context, "rdt_line_color"));
        card.setBackground(cardBg);
        card.setElevation(dp(context, 10));
        card.setClickable(true);

        TextView title = text(context, "Body");
        title.setText(string(context, "filter_title"));
        title.setTypeface(title.getTypeface(), Typeface.BOLD);
        title.setTextColor(color(context, "rdt_body_text_color"));
        title.setPaddingRelative(dp(context, 18), dp(context, 14), dp(context, 18), dp(context, 12));
        card.addView(title);

        ScrollView scroll = new ScrollView(context);
        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(rows);

        rows.addView(divider());
        rows.addView(menuRow(
                context.getString(string(context, "menu_from")),
                spec.fromLabel,
                "icon_user_fill",
                () -> {
                    dismissAll();
                    listener.onStartInlineFilter(DraftFilter.FROM);
                },
                spec.fromSenderId == null ? null : () -> commitAndDismiss(spec.withFrom(null, null), false)));

        rows.addView(divider());
        rows.addView(menuRow(
                context.getString(string(context, "menu_has")),
                spec.hasType == null ? null : ChatFilterPills.typeLabel(context, spec.types),
                "icon_attach",
                () -> {
                    dismissAll();
                    listener.onStartInlineFilter(DraftFilter.HAS);
                },
                spec.hasType == null ? null : () -> commitAndDismiss(spec.withHas(null), false)));

        if (scopeKind == ChatQuery.ScopeKind.GLOBAL) {
            rows.addView(divider());
            rows.addView(menuRow(
                    context.getString(string(context, "menu_in_chat")),
                    spec.inRoomLabel,
                    "icon_chat_fill",
                    () -> {
                        dismissAll();
                        listener.onStartInlineFilter(DraftFilter.IN_CHAT);
                    },
                    spec.inRoomId == null ? null : () -> commitAndDismiss(spec.withInRoom(null, null), false)));
            boolean kinds = !spec.kinds.ids().isEmpty();
            rows.addView(divider());
            rows.addView(menuRow(
                    context.getString(string(context, "menu_kind")),
                    kinds ? ChatRoomFilter.label(context, spec.kinds) : null,
                    "icon_users",
                    () -> {
                        dismissAll();
                        listener.onStartInlineFilter(DraftFilter.KIND);
                    },
                    kinds ? () -> commitAndDismiss(spec.withKind(null), false) : null));
        }

        rows.addView(divider());
        String activeDate = dateSummary(true);
        rows.addView(menuRow(
                context.getString(string(context, "menu_date")),
                activeDate,
                "icon_calendar_fill",
                this::openDatePicker,
                activeDate == null ? null : () -> commitAndDismiss(clearDate(spec), false)));

        if (!spec.isEmpty()) {
            rows.addView(divider());
            TextView clear = text(context, "Body");
            clear.setText(string(context, "clear_filters"));
            clear.setTextColor(accent(context));
            clear.setTypeface(clear.getTypeface(), Typeface.BOLD);
            clear.setGravity(Gravity.CENTER_VERTICAL);
            clear.setMinHeight(dp(context, 48));
            clear.setPaddingRelative(dp(context, 18), dp(context, 10), dp(context, 18), dp(context, 10));
            clear.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackground));
            if (Diagnostics.RECORDING) Diagnostics.watch(clear, "filters.clear");
            clear.setOnClickListener(v -> {
                dismissMenu();
                clearAll();
            });
            rows.addView(clear, new LinearLayout.LayoutParams(-1, -2));
        }

        int maxCardHeight = Math.max(dp(context, 200), hostHeight - anchorBottom - dp(context, 32));
        card.addView(scroll, new LinearLayout.LayoutParams(cardWidth, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (b - t > maxCardHeight) {
                ViewGroup.LayoutParams lp = scroll.getLayoutParams();
                if (lp.height != maxCardHeight) {
                    lp.height = maxCardHeight;
                    scroll.setLayoutParams(lp);
                }
            }
        });

        FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(cardWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.topMargin = Math.max(dp(context, 8), Math.min(anchorBottom + dp(context, 4), hostHeight - dp(context, 220)));
        int margin = dp(context, 14);
        if (rtl) {
            int startEdge = Math.max(margin, anchorLoc[0] - hostLoc[0]);
            cardParams.leftMargin = Math.min(startEdge, hostWidth - cardWidth - margin);
        } else {
            int left = anchorEnd - cardWidth;
            cardParams.leftMargin = Math.max(margin, Math.min(left, hostWidth - cardWidth - margin));
        }
        scrim.addView(card, cardParams);
        overlayHost.addView(scrim, new FrameLayout.LayoutParams(-1, -1));
    }

    private View menuRow(String labelText, String activeValue, String iconName,
                         Runnable onSelect, Runnable onRemove) {
        boolean active = activeValue != null && !activeValue.isEmpty();
        int brand = accent(context);
        int fg = color(context, "rdt_body_text_color");

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 52));

        LinearLayout main = new LinearLayout(context);
        main.setOrientation(LinearLayout.HORIZONTAL);
        main.setGravity(Gravity.CENTER_VERTICAL);
        main.setMinimumHeight(dp(context, 52));
        main.setPaddingRelative(dp(context, 18), dp(context, 10), dp(context, active ? 4 : 16), dp(context, 10));
        main.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackground));
        if (Diagnostics.RECORDING) Diagnostics.watch(main, "filters.option");
        main.setOnClickListener(v -> onSelect.run());

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView label = text(context, "Body");
        label.setText(labelText);
        label.setTextColor(active ? brand : fg);
        if (active) label.setTypeface(label.getTypeface(), Typeface.BOLD);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView(label);

        if (active) {
            TextView value = text(context, "Meta");
            value.setText(activeValue);
            value.setTextColor(brand);
            value.setSingleLine(true);
            value.setEllipsize(TextUtils.TruncateAt.END);
            labels.addView(value);
        }
        main.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));

        if (!active) {
            ImageView trailing = new ImageView(context);
            trailing.setImageResource(icon(context, iconName));
            trailing.setImageTintList(ColorStateList.valueOf(fg));
            trailing.setScaleType(ImageView.ScaleType.FIT_CENTER);
            trailing.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(context, 20), dp(context, 20));
            iconLp.setMarginStart(dp(context, 12));
            main.addView(trailing, iconLp);
        }
        row.addView(main, new LinearLayout.LayoutParams(0, -2, 1));

        if (onRemove != null) {
            ImageButton remove = new ImageButton(context);
            remove.setScaleType(ImageView.ScaleType.CENTER);
            remove.setImageResource(icon(context, "icon_close_24"));
            remove.setImageTintList(ColorStateList.valueOf(color(context, "rdt_meta_text_color")));
            remove.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackgroundBorderless));
            remove.setContentDescription(context.getString(string(context, "remove")));
            if (Diagnostics.RECORDING) Diagnostics.watch(remove, "filters.remove");
            remove.setOnClickListener(v -> onRemove.run());
            row.addView(remove, new LinearLayout.LayoutParams(dp(context, 48), dp(context, 52)));
        }
        return row;
    }

    private View divider() {
        View line = new View(context);
        line.setBackgroundColor(color(context, "rdt_line_color"));
        line.setLayoutParams(new LinearLayout.LayoutParams(-1, Math.max(1, dp(context, 1) / 2)));
        return line;
    }

    private void dismissMenu() {
        dismissAll();
        listener.onMenuDismissed();
    }

    private void commitAndDismiss(ChatQuery.FilterSpec next, boolean added) {
        dismissAll();
        apply(next, added);
        listener.onMenuDismissed();
    }

    private String formatDate(LocalDate date, boolean includeYear) {
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        String pattern = includeYear || date.getYear() != LocalDate.now().getYear() ? "MMM d, yyyy" : "MMM d";
        return date.format(DateTimeFormatter.ofPattern(pattern, locale));
    }
}
