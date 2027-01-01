package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.shared.MusicLibrary;
import app.voidhack.extension.applemusic.shared.LibraryFailure;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Function;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistDraft.Row;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Field;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Kind;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Op;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Order;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Unit;

final class SmartPlaylistEditor extends SmartPlaylistPage {
    private static SmartPlaylistDraft rotated;
    private static final List<String> PERIODS = Arrays.asList("DAYS", "WEEKS", "MONTHS", "YEARS");
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private final SmartPlaylistDraft draft;
    private final String originalName;
    private final Consumer<SmartPlaylist> save;
    private final LinearLayout form = ui.group(true);
    private final TextView status = text("", 13, false, ui.secondary);
    private final TextView preview = text(label("preview"), 15, true, ui.link);
    private final TextView submit;
    private final long seed = System.nanoTime();
    private Map<Long, String> sources = Collections.emptyMap();
    private boolean loading, saved;
    private AtomicBoolean evaluation;
    private Dialog child;
    private PopupMenu popup;

    SmartPlaylistEditor(Activity activity, SmartPlaylist rule, Consumer<SmartPlaylist> save) {
        this(activity, rule, save, null);
    }

    SmartPlaylistEditor(Activity activity, SmartPlaylist rule, Consumer<SmartPlaylist> save, Runnable onAbandon) {
        super(activity, rule == null ? "create" : "edit");
        this.save = save;
        originalName = rule == null ? null : rule.name;
        draft = rotated != null && (rule == null ? rotated.creating : rotated.id.equals(rule.id))
                ? rotated : new SmartPlaylistDraft(rule);
        rotated = null;
        new SmartPlaylistDialog(activity, dialog, () -> rotated = draft, () -> {
            cancelled.set(true);
            if (evaluation != null) evaluation.set(true);
            worker.shutdownNow();
            if (child != null) child.dismiss();
            if (popup != null) popup.dismiss();
            if (!saved && onAbandon != null && !activity.isDestroyed() && !activity.isFinishing()
                    && !activity.isChangingConfigurations()) onAbandon.run();
        });
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        headerButton(Symbol.HELP, label("help_title"), () -> child = new SmartPlaylistHelp(activity).dialog);
        LinearLayout body = createScrollBody();
        body.setPadding(dp(16), dp(6), dp(16), dp(16));
        EditText name = input("name", draft.name, false, value -> draft.name = value);
        name.setTextSize(17);
        name.setMinimumHeight(dp(52));
        name.setBackground(ui.shape(ui.card, 14, ui.rim));
        name.setPadding(dp(16), 0, dp(16), 0);
        body.addView(name);
        body.addView(form);
        status.setPadding(dp(6), dp(10), dp(6), dp(8));
        body.addView(status);
        ui.divide(root, 0);
        LinearLayout actions = ui.group(false);
        actions.setPadding(dp(16), dp(12), dp(16), dp(12));
        root.addView(actions);
        submit = text(label(rule == null ? "create_action" : "save"), 16, true,
                Color.luminance(accent) > .179 ? Color.BLACK : Color.WHITE);
        preview.setBackground(ui.button(ui.card, 24, ui.rim));
        submit.setBackground(ui.button(accent, 24, 0));
        for (TextView button : new TextView[]{preview, submit}) {
            button.setGravity(Gravity.CENTER);
            button.setMinimumHeight(dp(48));
            button.setFocusable(true);
            button.setOnClickListener(v -> evaluate(v == submit));
            LinearLayout.LayoutParams p = weight();
            if (button == submit) p.setMarginStart(dp(10));
            actions.addView(button, p);
        }
        load();
        render();
    }

    private static LinearLayout.LayoutParams weight() { return new LinearLayout.LayoutParams(0, -2, 1); }

    private void post(Runnable action) {
        activity.runOnUiThread(() -> {
            if (!cancelled.get() && dialog.isShowing() && !activity.isDestroyed() && !activity.isFinishing()) {
                action.run();
            }
        });
    }

    private void load() {
        if (loading) return;
        loading = true;
        status.setVisibility(View.VISIBLE);
        status.setText(label("loading"));
        status.setOnClickListener(null);
        worker.execute(() -> {
            try {
                Map<Long, String> names = SmartPlaylistLibrary.sources(new MusicLibrary(cancelled));
                post(() -> {
                    loading = false;
                    sources = names;
                    status.setVisibility(View.GONE);
                    if (draft.enabled && draft.root.hasPlaylist()) render();
                });
            } catch (IOException | ReflectiveOperationException | RuntimeException failure) {
                post(() -> {
                    loading = false;
                    status.setText(label(failure instanceof LibraryFailure ? "sync_required" : "load_failed"));
                    status.setOnClickListener(v -> load());
                    if (draft.enabled && draft.root.hasPlaylist()) render();
                });
            }
        });
    }

    private void render() {
        form.removeAllViews();
        LinearLayout rules = block();
        toggle(rules, "rules", null, draft.enabled, on -> draft.enabled = on);
        if (draft.enabled) {
            LinearLayout modes = segments(rules, false);
            modes.setBackground(ui.shape(ui.dark ? ui.recessed : ui.canvas, 12, 0));
            select(segment(modes, "any_rules", null, () -> match(false)), !draft.root.all, true);
            select(segment(modes, "all_rules", null, () -> match(true)), draft.root.all, true);
            group(rules, draft.root, 0);
        } else {
            hint(rules, "match_hint");
        }
        LinearLayout selection = block();
        toggle(selection, "limit", null, draft.limited, on -> draft.limited = on);
        if (draft.limited) {
            LinearLayout amount = ui.group(false);
            amount.addView(input("limit_value", draft.amount, true, value -> draft.amount = value), weight());
            amount.addView(choice(key("unit", draft.unit), Arrays.asList(Unit.values()), u -> key("unit", u),
                    unit -> draft.unit = unit), weight());
            selection.addView(amount);
            LinearLayout order = ui.group(false);
            order.addView(text(label("select_by"), 14, false, ui.secondary));
            TextView sort = choice(key("order", draft.order), Arrays.asList(Order.values()), o -> key("order", o),
                    value -> draft.order = value);
            sort.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            order.addView(sort, weight());
            selection.addView(order);
            if (draft.unit != Unit.ITEMS) hint(selection,
                    draft.unit == Unit.MB || draft.unit == Unit.GB ? "size_hint" : "time_hint");
        }
        ui.divide(selection, 0);
        toggle(selection, "live", draft.live ? "live_on" : "live_off", draft.live, on -> draft.live = on);
        changed();
    }

    private void match(boolean all) {
        draft.root.all = all;
        render();
    }

    private LinearLayout block() {
        LinearLayout block = ui.group(true);
        block.setBackground(ui.shape(ui.card, 16, ui.rim));
        block.setPadding(dp(14), dp(3), dp(14), dp(4));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(14);
        form.addView(block, p);
        return block;
    }

    private void hint(LinearLayout parent, String key) {
        TextView hint = text(label(key), 12, false, ui.secondary);
        hint.setPadding(0, 0, 0, dp(10));
        parent.addView(hint);
    }

    private void toggle(LinearLayout parent, String title, String hint, boolean checked, Consumer<Boolean> change) {
        View row = (View) addSwitchRow(parent, label(title), hint == null ? null : label(hint), checked, on -> {
            change.accept(on);
            render();
        }).getParent();
        row.setMinimumHeight(dp(52));
        row.setPadding(0, dp(8), 0, dp(8));
    }

    private void group(LinearLayout parent, Row group, int depth) {
        String summary = group.playlistHint();
        if (summary != null) {
            TextView hint = text(label(summary), 12, false, ui.secondary);
            hint.setPaddingRelative(dp(3), dp(7), dp(3), dp(8));
            parent.addView(hint);
        }
        for (Row row : group.children) {
            if (parent.getChildCount() > 2 || depth > 0) ui.divide(parent, 0);
            if (row.field == null) {
                LinearLayout nested = ui.group(true);
                nested.setBackground(ui.shape(depth % 2 == 0 ? ui.recessed : ui.card, 12, ui.rim));
                int pad = dp(depth < 2 ? 10 : 3);
                nested.setPaddingRelative(pad, 0, pad, 0);
                parent.addView(nested, cardParams());
                LinearLayout heading = ui.group(false);
                heading.addView(choice(row.all ? "group_all" : "group_any", Arrays.asList(false, true),
                        all -> all ? "group_all" : "group_any", all -> row.all = all), weight());
                heading.addView(remove(group, row));
                nested.addView(heading);
                group(nested, row, depth + 1);
            } else {
                condition(parent, group, row);
            }
        }
        if (group.children.isEmpty()) {
            TextView pick = action("pick_playlist", () -> pick(group, null));
            pick.setGravity(Gravity.CENTER);
            pick.setCompoundDrawablesRelative(new SmartPlaylistIcon(Symbol.LIST, ui.link, dp(19)), null, null, null);
            pick.setCompoundDrawablePadding(dp(10));
            pick.setPaddingRelative(dp(6), 0, dp(24), 0);
            pick.setMinimumHeight(dp(56));
            parent.addView(pick);
        }
        ui.divide(parent, 0);
        LinearLayout add = ui.group(false);
        TextView plus = action("add_rule", null);
        plus.setOnClickListener(v -> options(v, Arrays.asList(Field.values()), f -> key("field", f), field -> {
            if (field == Field.PLAYLIST) pick(group, null);
            else {
                group.children.add(new Row(field));
                render();
            }
        }));
        add.addView(plus, weight());
        if (depth < 4) {
            TextView sub = action("add_group", () -> {
                group.children.add(new Row(!group.all));
                render();
            });
            sub.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
            add.addView(sub, weight());
        }
        parent.addView(add);
    }

    private TextView action(String key, Runnable run) {
        TextView view = text((key.startsWith("add_") ? "＋ " : "") + label(key), 14, false, ui.link);
        view.setMinimumHeight(dp(48));
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setBackground(ui.button(Color.TRANSPARENT, 10, 0));
        view.setFocusable(true);
        if (run != null) view.setOnClickListener(v -> run.run());
        return view;
    }

    private ImageView remove(Row group, Row row) {
        ImageView button = ui.icon(Symbol.MINUS, ui.roseText, 19, 42);
        button.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        button.setContentDescription(label(row.field == null ? "remove_group" : "remove_rule"));
        button.setFocusable(true);
        button.setBackground(ui.button(Color.TRANSPARENT, 22, 0));
        button.setOnClickListener(v -> {
            group.children.remove(row);
            render();
        });
        return button;
    }

    private void condition(LinearLayout parent, Row group, Row row) {
        LinearLayout selectors = ui.group(false);
        TextView field = choice(key("field", row.field), Arrays.asList(Field.values()),
                f -> key("field", f), row::setField);
        field.setTextColor(ui.primary);
        selectors.addView(field, weight());
        selectors.addView(choice(operator(row, row.op), SmartRules.operators(row.field),
                op -> operator(row, op), row::setOp), weight());
        parent.addView(selectors);
        ImageView remove = remove(group, row);
        selectors.addView(remove);
        if (!row.needsValue()) return;
        LinearLayout values = ui.group(false);
        var config = activity.getResources().getConfiguration();
        if (config.screenWidthDp >= 600 && config.fontScale <= 1.3f) {
            // Keep field, comparison and value on one line when the window has room.
            values.setPadding(dp(6), dp(5), dp(6), dp(5));
            selectors.addView(values, 2, new LinearLayout.LayoutParams(0, -2, 1.65f));
        } else {
            values.setPadding(0, 0, 0, dp(9));
            parent.addView(values);
        }
        if (row.field == Field.PLAYLIST) {
            String name = row.value.isEmpty() ? null : sources.get(Long.parseLong(row.value));
            TextView playlist = action("placeholder", () -> pick(group, row));
            if (name != null) playlist.setText(name);
            else if (!row.value.isEmpty()) {
                playlist.setText(label(loading ? "loading" : "deleted_source"));
                playlist.setTextColor(loading ? ui.secondary : ui.roseText);
            }
            playlist.setMaxLines(2);
            playlist.setEllipsize(TextUtils.TruncateAt.END);
            playlist.setCompoundDrawablesRelative(new SmartPlaylistIcon(Symbol.LIST, ui.secondary, dp(17)),
                    null, null, null);
            playlist.setCompoundDrawablePadding(dp(9));
            playlist.setMinimumHeight(dp(42));
            playlist.setPaddingRelative(dp(12), dp(5), dp(12), dp(5));
            playlist.setBackground(ui.button(ui.dark ? 0xFF303033 : ui.canvas, 10, 0));
            values.addView(playlist, weight());
            return;
        }
        values.addView(value(row, false), weight());
        if (row.op == Op.BETWEEN) {
            values.addView(text("  –  ", 14, false, ui.secondary));
            values.addView(value(row, true), weight());
        } else if (row.relative()) {
            values.addView(choice("period_" + lower(row.upper), PERIODS, unit -> "period_" + lower(unit),
                    unit -> row.upper = unit), weight());
        }
    }

    private View value(Row row, boolean upper) {
        String current = upper ? row.upper : row.value;
        Consumer<String> setter = value -> {
            if (upper) row.upper = value;
            else row.value = value;
        };
        if (row.field.kind == Kind.DATE && !row.relative()) {
            TextView date = action("input", () -> {
                LocalDate day = LocalDate.parse(current);
                DatePickerDialog picker = new DatePickerDialog(activity, (view, y, m, d) -> {
                    setter.accept(LocalDate.of(y, m + 1, d).toString());
                    render();
                }, day.getYear(), day.getMonthValue() - 1, day.getDayOfMonth());
                child = picker;
                picker.show();
            });
            date.setText(current);
            date.setGravity(Gravity.CENTER);
            date.setBackground(ui.button(ui.recessed, 10, 0));
            return date;
        }
        return input(row.op == Op.BETWEEN ? upper ? "maximum" : "minimum" : "input",
                current, row.field.kind != Kind.TEXT, setter);
    }

    private EditText input(String hint, String initial, boolean numeric, Consumer<String> change) {
        EditText field = new EditText(activity);
        field.setHint(label(hint));
        field.setTextColor(ui.primary);
        field.setHintTextColor(ui.secondary);
        field.setTextSize(15);
        field.setSingleLine();
        if (numeric) field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        field.setMinimumHeight(dp(44));
        field.setPadding(dp(12), dp(5), dp(12), dp(5));
        field.setBackground(ui.shape(ui.dark ? 0xFF303033 : ui.canvas, 10, 0));
        field.setText(initial);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                change.accept(s.toString());
                changed();
            }
        });
        return field;
    }

    private String operator(Row row, Op op) {
        if (row.field == Field.PLAYLIST) return op == Op.IS ? "in_playlist" : "not_in_playlist";
        if (row.field.kind == Kind.FLAG) return op == Op.IS ? "flag_yes" : "flag_no";
        if (row.field == Field.PLAYED && op == Op.EMPTY) return "never_played";
        if (row.field == Field.PLAYED && op == Op.NOT_EMPTY) return "has_played";
        return key("op", op);
    }

    private static String lower(String name) { return name.toLowerCase(Locale.ROOT); }
    private static String key(String category, Enum<?> value) { return category + "_" + lower(value.name()); }

    private <T> TextView choice(String current, List<T> options, Function<T, String> title, Consumer<T> changed) {
        TextView view = text(label(current) + "  ▾", 14, false, ui.link);
        view.setMinimumHeight(dp(44));
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setPaddingRelative(dp(4), dp(4), dp(3), dp(4));
        view.setBackground(ui.button(Color.TRANSPARENT, 9, 0));
        view.setFocusable(true);
        view.setOnClickListener(anchor -> options(anchor, options, title, value -> {
            changed.accept(value);
            render();
        }));
        return view;
    }

    private <T> void options(View anchor, List<T> values, Function<T, String> title, Consumer<T> select) {
        popup = new PopupMenu(activity, anchor);
        for (int i = 0; i < values.size(); i++) popup.getMenu().add(0, i, i, label(title.apply(values.get(i))));
        popup.setOnMenuItemClickListener(item -> {
            select.accept(values.get(item.getItemId()));
            return true;
        });
        popup.show();
    }

    private void pick(Row group, Row existing) {
        if (loading || sources.isEmpty()) {
            Toast.makeText(activity, label(loading ? "loading" : "no_sources"), Toast.LENGTH_SHORT).show();
            if (!loading) load();
            return;
        }
        Long single = existing == null || existing.value.isEmpty() ? null : Long.valueOf(existing.value);
        child = new SmartPlaylistPicker(activity, sources, single, ids -> {
            int position = existing == null ? group.children.size() : group.children.indexOf(existing);
            if (existing != null) group.children.remove(position);
            for (long id : ids) {
                group.children.add(position++, new Row(SmartPlaylist.playlist(id, existing != null && existing.op == Op.IS_NOT)));
            }
            render();
        }).dialog;
    }

    private void changed() {
        // A long library read must never commit or preview an earlier version of the form.
        if (evaluation != null) evaluation.set(true);
        evaluation = null;
        boolean canSave = !draft.name.trim().isEmpty();
        submit.setEnabled(canSave);
        submit.setAlpha(canSave ? 1f : .42f);
        submit.setText(label(draft.creating ? "create_action" : "save"));
        preview.setEnabled(true);
        preview.setText(label("preview"));
    }

    private void evaluate(boolean writing) {
        if (evaluation != null) return;
        if (loading && draft.enabled && draft.root.hasPlaylist()) {
            notifyUser("loading");
            return;
        }
        if (draft.enabled && draft.root.children.isEmpty()) {
            notifyUser("no_rules");
            return;
        }
        if (draft.limited) {
            try {
                if (Integer.parseInt(draft.amount) <= 0) throw new NumberFormatException();
            } catch (NumberFormatException error) {
                notifyUser("invalid_limit");
                return;
            }
        }
        SmartPlaylist rule;
        try {
            rule = draft.build(sources.keySet());
        } catch (IllegalArgumentException failure) {
            notifyUser("missing".equals(failure.getMessage()) ? "missing" : "invalid");
            return;
        }
        if (writing && draft.live) {
            finish(rule);
            return;
        }
        AtomicBoolean stop = new AtomicBoolean();
        evaluation = stop;
        submit.setEnabled(false);
        preview.setEnabled(false);
        if (writing) submit.setText(label("saving"));
        else preview.setText(label("preview_busy"));
        worker.execute(() -> {
            try {
                List<SmartPlaylistLibrary.Track> tracks = writing ? SmartPlaylistLibrary.readUnsorted(rule, stop, seed) : SmartPlaylistLibrary.read(rule, stop, seed);
                if (stop.get()) return;
                if (writing) {
                    List<String> ids = new ArrayList<>(tracks.size());
                    for (SmartPlaylistLibrary.Track track : tracks) ids.add(track.key);
                    SmartPlaylist frozen = rule.withSnapshot(ids);
                    post(() -> {
                        if (!stop.get()) finish(frozen);
                    });
                } else {
                    post(() -> {
                        if (stop.get()) return;
                        changed();
                        child = new SmartPlaylistPreview(activity, tracks).dialog;
                    });
                }
            } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError failure) {
                post(() -> {
                    if (stop.get()) return;
                    changed();
                    notifyUser(failure instanceof LibraryFailure ? ((LibraryFailure) failure).resource : "failed");
                });
            }
        });
    }

    private void notifyUser(String key) {
        Toast.makeText(activity, label(key), Toast.LENGTH_LONG).show();
    }

    private void finish(SmartPlaylist rule) {
        if (originalName != null && !originalName.equals(rule.name) && rule.cover != null) {
            submit.setEnabled(false);
            submit.setText(label("saving"));
            SmartPlaylistCoverPicker.rerenderBeforeSave(activity.getApplicationContext(), rule,
                    () -> finishSaved(rule), () -> {
                        if (!cancelled.get()) {
                            changed();
                            notifyUser("failed");
                        }
                    });
            return;
        }
        finishSaved(rule);
    }

    private void finishSaved(SmartPlaylist rule) {
        if (cancelled.get()) return;
        saved = true;
        dialog.dismiss();
        save.accept(rule);
    }
}
