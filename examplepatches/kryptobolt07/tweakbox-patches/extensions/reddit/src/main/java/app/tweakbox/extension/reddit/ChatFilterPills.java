package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Renders individual Reddit-orange inline filter pills inside the horizontally scrollable search bar.
 * Committed filters appear as solid orange capsules with white Reddit icons and remove controls;
 * an in-progress draft filter appears as a soft-tinted outlined pill right before the text cursor.
 */
final class ChatFilterPills {
    enum Kind { IN_CHAT, FROM, HAS, DATE, KIND }

    interface Callback {
        View avatar(Kind kind, String individual);
        String name(Kind kind, String id, String saved);
        void onRemoveSelection(String id);
        void onEditPill(Kind kind);
        void onRemovePill(Kind kind);
        void onCancelDraft();
    }

    private ChatFilterPills() {}

    /** Populates {@code container} with one pill per active filter plus any draft pill. Returns total pills. */
    static int render(Context ctx, LinearLayout container, ChatQuery.FilterSpec spec,
                      ChatFilters.DraftFilter draft, String dateSummary, Callback callback) {
        container.removeAllViews();
        int count = 0;
        int filters = (spec.inRoomLabel == null ? 0 : 1) + (spec.kinds.ids().isEmpty() ? 0 : 1)
                + (spec.fromLabel == null ? 0 : 1) + (spec.hasType == null ? 0 : 1)
                + (dateSummary == null || dateSummary.isEmpty() ? 0 : 1);
        // One filter may show a long name. Several share the bar, so each stays recognizable.
        int width = dp(ctx, draft == null && filters < 2 ? 136 : 84);

        if (draft != null) {
            Kind kind = draft == ChatFilters.DraftFilter.FROM ? Kind.FROM
                    : draft == ChatFilters.DraftFilter.IN_CHAT ? Kind.IN_CHAT
                    : draft == ChatFilters.DraftFilter.KIND ? Kind.KIND : Kind.HAS;
            ChatSelections selected = kind == Kind.FROM ? spec.senders : kind == Kind.IN_CHAT ? spec.rooms
                    : kind == Kind.KIND ? spec.kinds : spec.types;
            for (String id : selected.ids()) {
                String label = kind == Kind.HAS ? hasLabel(ctx, id)
                        : kind == Kind.KIND ? ChatRoomFilter.label(ctx, id) : callback.name(kind, id, selected.name(id));
                String iconName = kind == Kind.HAS ? hasIcon(id) : draftIcon(draft);
                addCommittedPill(ctx, container, iconName, label, kind, id, callback, width, count++ > 0);
            }
            addDraftPill(ctx, container, draftIcon(draft), draftPrefix(ctx, draft), callback, count++ > 0);
        } else {
            if (spec.inRoomLabel != null) {
                String room = spec.rooms.latest();
                int extra = spec.rooms.ids().size() - 1;
                addCommittedPill(ctx, container, "icon_chat_fill",
                        callback.name(Kind.IN_CHAT, room, spec.rooms.name(room)) + (extra > 0 ? " +" + extra : ""),
                        Kind.IN_CHAT, null, callback, width, count++ > 0);
            }
            if (!spec.kinds.ids().isEmpty()) {
                addCommittedPill(ctx, container, "icon_users", ChatRoomFilter.label(ctx, spec.kinds),
                        Kind.KIND, null, callback, width, count++ > 0);
            }
            if (spec.fromLabel != null) {
                addCommittedPill(ctx, container, "icon_user_fill", spec.fromLabel,
                        Kind.FROM, null, callback, width, count++ > 0);
            }
            if (spec.hasType != null) {
                addCommittedPill(ctx, container, hasIcon(spec.hasType), typeLabel(ctx, spec.types),
                        Kind.HAS, null, callback, width, count++ > 0);
            }
            if (dateSummary != null && !dateSummary.isEmpty()) {
                addCommittedPill(ctx, container, "icon_calendar_fill", dateSummary,
                        Kind.DATE, null, callback, width, count++ > 0);
            }
        }

        container.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        return count;
    }

    private static void addCommittedPill(Context ctx, LinearLayout container, String iconName,
                                         String labelText, Kind kind, String individual, Callback callback,
                                         int maxLabel, boolean addGap) {
        int brand = accent(ctx);
        LinearLayout chip = new LinearLayout(ctx);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(brand);
        bg.setCornerRadius(dp(ctx, 15));
        chip.setBackground(bg);
        View avatar = kind == Kind.FROM || kind == Kind.IN_CHAT ? callback.avatar(kind, individual) : null;
        // Trade 6dp of start padding for the larger avatar, preserving the 30dp pill and label width.
        chip.setPaddingRelative(dp(ctx, avatar == null ? 10 : 4), 0, dp(ctx, 5), 0);
        if (Diagnostics.RECORDING && individual == null) Diagnostics.watch(chip, "filter.group");
        if (individual == null) chip.setOnClickListener(v -> callback.onEditPill(kind));

        View leading = avatar;
        if (leading == null) {
            ImageView iconView = new ImageView(ctx);
            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iconView.setImageResource(icon(ctx, iconName));
            iconView.setImageTintList(ColorStateList.valueOf(Color.WHITE));
            leading = iconView;
        }
        leading.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int side = dp(ctx, avatar == null ? 14 : 20);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(avatar == null ? side : -2, side);
        ip.setMarginEnd(dp(ctx, 5));
        chip.addView(leading, ip);

        TextView label = text(ctx, "Body.Small");
        label.setText(labelText);
        label.setTextColor(Color.WHITE);
        label.setTypeface(label.getTypeface(), Typeface.BOLD);
        label.setSingleLine(true);
        // Several selections end in "+2", which must stay readable. One long name reads best from its start.
        label.setMaxWidth(maxLabel);
        label.setEllipsize(labelText.lastIndexOf(" +") > 0
                ? TextUtils.TruncateAt.MIDDLE : TextUtils.TruncateAt.END);
        chip.addView(label);

        ImageView close = new ImageView(ctx);
        close.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        close.setImageResource(icon(ctx, "icon_close_12"));
        close.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        close.setAlpha(0.9f);
        close.setPadding(dp(ctx, 4), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));
        close.setContentDescription(ctx.getString(string(ctx, "remove")) + " " + labelText);
        if (Diagnostics.RECORDING) Diagnostics.watch(close, "filter.remove");
        close.setOnClickListener(v -> {
            if (individual == null) callback.onRemovePill(kind);
            else callback.onRemoveSelection(individual);
        });
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(ctx, 20), dp(ctx, 20));
        cp.setMarginStart(dp(ctx, 3));
        chip.addView(close, cp);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(ctx, 30));
        if (addGap) lp.setMarginStart(dp(ctx, 6));
        container.addView(chip, lp);
    }

    private static void addDraftPill(Context ctx, LinearLayout container, String iconName,
                                     String prefixText, Callback callback, boolean addGap) {
        int brand = accent(ctx);
        LinearLayout chip = new LinearLayout(ctx);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.argb(0x22, Color.red(brand), Color.green(brand), Color.blue(brand)));
        bg.setStroke(Math.max(1, dp(ctx, 1)), brand);
        bg.setCornerRadius(dp(ctx, 15));
        chip.setBackground(bg);
        chip.setPaddingRelative(dp(ctx, 9), 0, dp(ctx, 5), 0);
        if (Diagnostics.RECORDING) Diagnostics.watch(chip, "filter.draft");
        chip.setOnClickListener(v -> callback.onCancelDraft());

        ImageView leading = new ImageView(ctx);
        leading.setScaleType(ImageView.ScaleType.FIT_CENTER);
        leading.setImageResource(icon(ctx, iconName));
        leading.setImageTintList(ColorStateList.valueOf(brand));
        leading.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(ctx, 13), dp(ctx, 13));
        ip.setMarginEnd(dp(ctx, 4));
        chip.addView(leading, ip);

        TextView label = text(ctx, "Body.Small");
        label.setText(prefixText);
        label.setTextColor(brand);
        label.setTypeface(label.getTypeface(), Typeface.BOLD);
        label.setSingleLine(true);
        chip.addView(label);

        ImageView close = new ImageView(ctx);
        close.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        close.setImageResource(icon(ctx, "icon_close_12"));
        close.setImageTintList(ColorStateList.valueOf(brand));
        close.setPadding(dp(ctx, 4), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));
        close.setContentDescription(ctx.getString(string(ctx, "remove")));
        if (Diagnostics.RECORDING) Diagnostics.watch(close, "filter.cancel");
        close.setOnClickListener(v -> callback.onCancelDraft());
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(ctx, 20), dp(ctx, 20));
        cp.setMarginStart(dp(ctx, 2));
        chip.addView(close, cp);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(ctx, 30));
        if (addGap) lp.setMarginStart(dp(ctx, 6));
        container.addView(chip, lp);
    }

    static String typeLabel(Context ctx, ChatSelections types) {
        int extra = types.ids().size() - 1;
        return hasLabel(ctx, types.latest()) + (extra > 0 ? " +" + extra : "");
    }

    private static String hasIcon(String hasType) {
        if ("thread".equals(hasType)) return "icon_chat_fill";
        if ("gif".equals(hasType)) return "icon_gif";
        if ("sticker".equals(hasType)) return "icon_emoji";
        if ("link".equals(hasType)) return "icon_link";
        return "icon_image";
    }

    private static String hasLabel(Context ctx, String hasType) {
        if ("thread".equals(hasType)) return ctx.getString(string(ctx, "thread"));
        if ("gif".equals(hasType)) return ctx.getString(string(ctx, "pill_gif"));
        if ("sticker".equals(hasType)) return ctx.getString(string(ctx, "pill_sticker"));
        if ("link".equals(hasType)) return ctx.getString(string(ctx, "pill_link"));
        return ctx.getString(string(ctx, "pill_image"));
    }

    private static String draftIcon(ChatFilters.DraftFilter draft) {
        switch (draft) {
            case IN_CHAT: return "icon_chat_fill";
            case FROM: return "icon_user_fill";
            case KIND: return "icon_users";
            case HAS:
            default: return "icon_attach";
        }
    }

    private static String draftPrefix(Context ctx, ChatFilters.DraftFilter draft) {
        switch (draft) {
            case IN_CHAT: return ctx.getString(string(ctx, "prefix_in"));
            case FROM: return ctx.getString(string(ctx, "prefix_from"));
            case KIND: return ctx.getString(string(ctx, "prefix_kind"));
            case HAS:
            default: return ctx.getString(string(ctx, "prefix_has"));
        }
    }
}
