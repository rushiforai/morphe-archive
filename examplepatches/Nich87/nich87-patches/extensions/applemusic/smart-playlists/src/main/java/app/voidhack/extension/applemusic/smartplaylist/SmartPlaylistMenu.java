package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.LibraryStrings;

import android.app.Activity;
import android.app.Dialog;
import android.os.Build;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.function.Consumer;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylist.DisplaySort;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylist.SortField;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistSheet.Action;

/** Use Apple Music's action sheet without sending local IDs to its library commands. */
final class SmartPlaylistMenu {
    private static final String LEGACY = "com.apple.android.music.common.actionsheet.v";
    private final Activity activity;
    private final Dialog dialog;
    private final LinearLayout items;

    static void show(Activity activity, SmartPlaylist rule, Consumer<Boolean> play,
                     Runnable edit, Runnable refresh, Runnable deleted) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Runnable changed = () -> {
            SmartPlaylistStore.artworkChanged();
            refresh.run();
        };
        ArrayList<Action> options = new ArrayList<>();
        options.add(new Action(Symbol.SHUFFLE, "smart_shuffle", () -> play.accept(true)));
        DisplaySort sort = currentSort(rule);
        String field = LibraryStrings.text(activity, sortKey(sort.field));
        String summary = sort.isDefault() ? field
                : LibraryStrings.text(activity, "smart_sort_current", field, direction(activity, sort));
        options.add(new Action(Symbol.SORT, "smart_sort_title", summary, false,
                () -> showSort(activity, rule, updated -> refresh.run())));
        options.add(new Action(rule.pinned ? Symbol.UNPIN : Symbol.PIN, rule.pinned ? "smart_unpin" : "smart_pin",
                () -> SmartPlaylistPins.togglePin(activity, rule, refresh)));
        options.add(new Action(Symbol.EDIT, "smart_edit", edit));
        options.add(new Action(Symbol.PHOTO, "smart_artwork", () -> SmartPlaylistCoverPicker.show(activity, rule, changed)));
        if (rule.cover != null || SmartPlaylistArtwork.file(activity, rule.id) != null) {
            options.add(new Action(Symbol.GEAR, "smart_artwork_reset", () -> {
                SmartPlaylistArtwork.remove(activity, rule.id);
                if (SmartPlaylistStore.updateById(activity, rule.id, r -> r.withCover(null)) != null) refresh.run();
            }));
        }
        options.add(new Action(Symbol.HELP, "smart_help_title", () -> new SmartPlaylistHelp(activity)));
        options.add(new Action(Symbol.DELETE, "smart_delete", () -> SmartPlaylistList.confirmDelete(activity, rule, deleted)));
        Action[] actions = options.toArray(new Action[0]);
        try {
            new SmartPlaylistMenu(activity, rule, () -> play.accept(false), null, actions);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            PatchLog.w("SmartPlaylists", "Apple Music action sheet unavailable", failure);
            Action[] fallback = new Action[actions.length + 1];
            fallback[0] = new Action(Symbol.PLAY, "playback_play", () -> play.accept(false));
            System.arraycopy(actions, 0, fallback, 1, actions.length);
            SmartPlaylistSheet.showActions(activity, rule, fallback);
        }
    }

    private static DisplaySort currentSort(SmartPlaylist rule) {
        return rule.sort == null ? new DisplaySort(SortField.ORDER, true) : rule.sort;
    }

    private static String sortKey(SortField field) {
        return switch (field) {
            case ORDER -> "smart_sort_order";
            case TITLE -> "smart_sort_title_field";
            case ARTIST -> "smart_sort_artist";
            case ALBUM -> "smart_sort_album";
            case RELEASE_DATE -> "smart_sort_release_date";
            case DATE_ADDED -> "smart_sort_date_added";
            case PLAY_COUNT -> "smart_sort_play_count";
        };
    }

    private static String direction(Activity activity, DisplaySort sort) {
        return LibraryStrings.text(activity, sort.ascending ? "smart_sort_asc" : "smart_sort_desc");
    }

    static void showSort(Activity activity, SmartPlaylist rule, Consumer<SmartPlaylist> onSorted) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        DisplaySort sort = currentSort(rule);
        Action[] actions = new Action[SortField.values().length];
        for (SortField field : SortField.values()) {
            boolean selected = sort.field == field;
            actions[field.ordinal()] = new Action(Symbol.SORT, sortKey(field),
                    selected ? direction(activity, sort) : null, selected, () -> {
                SmartPlaylist updated = SmartPlaylistStore.updateById(activity, rule.id,
                        current -> current.withSort(currentSort(current).toggle(field)));
                if (updated != null) onSorted.accept(updated);
            });
        }
        showOptions(activity, LibraryStrings.text(activity, "smart_sort_title"), actions);
    }

    static void showOptions(Activity activity, String title, Action[] actions) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            new SmartPlaylistMenu(activity, null, null, title, actions);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            PatchLog.w("SmartPlaylists", "Apple Music options sheet unavailable", failure);
            if (title == null) SmartPlaylistSheet.showActions(activity, null, actions);
            else SmartPlaylistSheet.showSort(activity, actions);
        }
    }

    private SmartPlaylistMenu(Activity activity, SmartPlaylist rule, Runnable play, String heading, Action[] actions)
            throws ReflectiveOperationException {
        this.activity = activity;
        dialog = (Dialog) MusicReflection.create(MusicReflection.binding(LEGACY, LEGACY, "lh", "ih"),
                activity, resource("style", "BottomSheetDialogTheme"));
        LayoutInflater inflater = activity.getLayoutInflater();
        ViewGroup root = (ViewGroup) inflater.inflate(resource("layout", "action_sheet"), null);
        root.removeView(child(root, "action_sheet_bottom"));
        // Keep the app's CoordinatorLayout, sheet behavior and outside-tap target.
        // Its recycler adapter only knows Apple Music commands, so bind our rows directly.
        View list = child(root, "action_sheet_list");
        root.removeView(list);
        ScrollView scroll = new ScrollView(activity);
        scroll.setId(list.getId());
        scroll.setBackground(list.getBackground());
        scroll.setNestedScrollingEnabled(true);
        // The sheet extends behind the system bars. Keep the background there,
        // but reserve the navigation area outside the scrollable rows.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                var bars = insets.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.displayCutout());
                scroll.setPadding(bars.left, 0, bars.right, bars.bottom);
            } else {
                scroll.setPadding(insets.getSystemWindowInsetLeft(), 0,
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        root.addView(scroll, list.getLayoutParams());
        items = new LinearLayout(activity);
        items.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(items);
        if (rule != null) {
            bindHeader(inflater, rule, play);
        } else if (heading != null) {
            SmartPlaylistStyle ui = new SmartPlaylistStyle(activity);
            TextView title = ui.label(heading, 17, ui.primary, true);
            title.setPadding(ui.dp(20), ui.dp(18), ui.dp(20), ui.dp(14));
            items.addView(title);
        }
        if (items.getChildCount() != 0) {
            View divider = new View(activity);
            divider.setBackgroundResource(resource("color", "translucent_separator_color"));
            items.addView(divider, new LinearLayout.LayoutParams(-1, 1));
        }
        for (Action action : actions) bindRow(inflater, action);
        dialog.setContentView(root);
        dialog.getWindow().setNavigationBarColor(activity.getColor(resource("color", "background_color_layer1")));
        if (Build.VERSION.SDK_INT >= 29) dialog.getWindow().setNavigationBarContrastEnforced(false);
        if (Build.VERSION.SDK_INT >= 30) dialog.getWindow().setDecorFitsSystemWindows(false);
        new SmartPlaylistDialog(activity, dialog, null, null);
        dialog.show();
    }

    private void bindHeader(LayoutInflater inflater, SmartPlaylist rule, Runnable play) {
        View header = inflater.inflate(resource("layout", "action_sheet_header"), items, false);
        ViewGroup art = (ViewGroup) child(header, "artwork_area");
        ImageView image = (ImageView) art.getChildAt(0);
        var file = SmartPlaylistArtwork.file(activity, rule.id);
        if (file != null) image.setImageURI(android.net.Uri.fromFile(file));
        if (image.getDrawable() == null) image.setImageResource(resource("drawable", "placeholder_emptyplaylist"));
        art.getChildAt(1).setVisibility(View.GONE);
        child(header, "chevron").setVisibility(View.GONE);
        ViewGroup labels = (ViewGroup) child(header, "text_area");
        TextView title = (TextView) labels.getChildAt(0);
        title.setText(rule.name);
        title.setEllipsize(TextUtils.TruncateAt.END);
        labels.getChildAt(1).setVisibility(View.GONE);
        TextView subtitle = (TextView) labels.getChildAt(2);
        subtitle.setText(rule.ruleDetails((key, args) -> LibraryStrings.text(activity, "smart_" + key, args)));
        subtitle.setEllipsize(TextUtils.TruncateAt.END);
        activate(art, play);
        items.addView(header);
    }

    private void bindRow(LayoutInflater inflater, Action action) {
        String layout = MusicReflection.binding("small_list_h_item", "ep_small_list_h_item");
        View row = inflater.inflate(resource("layout", layout), items, false);
        String icon = switch (action.icon) {
            case ADD -> "navbar_add";
            case SHUFFLE -> "actionsheet_shuffle";
            case PHOTO -> "actionsheet_photo";
            case GEAR -> "actionsheet_remove_playlist";
            case EDIT -> "material_ic_edit_black_24dp";
            case HELP -> "actionsheet_info";
            case DELETE -> "ic_swipe_delete";
            case SORT -> "ic_actionsheet_sort";
            case PIN -> "actionsheet_pin";
            case UNPIN -> "actionsheet_pinslash";
            default -> null;
        };
        ImageView image = (ImageView) child(row, "list_left_icon");
        int drawable = icon == null ? 0 : activity.getResources().getIdentifier(icon, "drawable", activity.getPackageName());
        int color = activity.getColor(resource("color", "label_color"));
        if (drawable != 0) {
            image.setImageResource(drawable);
        } else {
            int size = Math.round(24 * activity.getResources().getDisplayMetrics().density);
            image.setMinimumWidth(size);
            image.setMinimumHeight(size);
            image.setImageDrawable(new SmartPlaylistIcon(action.icon, color, size));
        }
        image.setColorFilter(color);
        TextView title = (TextView) child(row, "list_title");
        title.setText(LibraryStrings.text(activity, action.key) + (action.icon == Symbol.DELETE ? "…" : ""));
        // The native footnote is stacked under the title. list_subtitle is the trailing sort value.
        TextView hint = (TextView) child(row, "list_unique_submenu_item_title");
        String description = action.hint(activity);
        hint.setText(description);
        hint.setVisibility(description == null ? View.GONE : View.VISIBLE);
        for (String id : new String[]{"list_arrow_forward", "list_chevron_icon"}) {
            child(row, id).setVisibility(View.GONE);
        }
        TextView subtitle = (TextView) child(row, "list_subtitle");
        subtitle.setMaxWidth(activity.getResources().getDisplayMetrics().widthPixels / 2);
        subtitle.setEllipsize(TextUtils.TruncateAt.END);
        subtitle.setMaxLines(2);
        subtitle.setText(action.subtitle);
        subtitle.setVisibility(action.subtitle == null ? View.GONE : View.VISIBLE);
        child(row, "list_checkmark").setVisibility(action.checked ? View.VISIBLE : View.GONE);
        row.setSelected(action.checked);
        activate(row, action.run);
        items.addView(row);
    }

    private void activate(View view, Runnable action) {
        view.setFocusable(true);
        view.setOnClickListener(v -> {
            if (!dialog.isShowing()) return;
            dialog.dismiss();
            if (!activity.isDestroyed() && !activity.isFinishing()) action.run();
        });
    }

    private int resource(String type, String name) {
        int id = activity.getResources().getIdentifier(name, type, activity.getPackageName());
        if (id == 0) throw new IllegalStateException(name);
        return id;
    }

    private View child(View parent, String name) {
        return parent.findViewById(resource("id", name));
    }
}
