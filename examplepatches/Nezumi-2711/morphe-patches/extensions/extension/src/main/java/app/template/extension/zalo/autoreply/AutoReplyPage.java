package app.template.extension.zalo.autoreply;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.ContextThemeWrapper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.NumberPicker;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.template.extension.zalo.autoreply.AutoReplyRules.Template;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.NotificationKeywords;
import app.template.extension.zalo.lock.LockChoiceDialog;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.Avatars;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/** The auto-reply list, one line per template, with the bottom sheet that edits one and the friend picker it opens. */
public final class AutoReplyPage {
    private static final Patch PATCH = Patch.CUSTOM_AUTO_REPLIES;
    private static final String TAG = "AutoReplyPage";
    private static final int MAX_CHARS = 1200;

    /** Start and end, in minutes of the day; equal means all day. */
    private static final int[][] RANGES = { { 0, 0 }, { 12 * 60, 13 * 60 + 30 }, { 18 * 60, 7 * 60 + 30 } };

    private final Context context;
    private final boolean dark;
    private final boolean vi;
    /** Picture URLs by friend id, filled by {@link #friends}. */
    private final Map<String, String> avatars = new HashMap<>();
    private Dialog page;
    private LinearLayout list;
    private int shown;

    private AutoReplyPage(Context context) {
        this.context = context;
        dark = ZaloUi.isDarkMode(context);
        vi = ZaloEnv.isVietnamese(PATCH, context);
    }

    static void open(Context context) {
        try {
            new AutoReplyPage(context).show();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(PATCH, TAG, "auto-reply page did not open", failure);
        }
    }

    // ---- list ----

    private void show() {
        page = ZaloUi.page(context, "", dark, true);
        View content = page.findViewById(android.R.id.content);
        LinearLayout bar = (LinearLayout) content.findViewWithTag(ZaloUi.PAGE_TITLE_TAG).getParent();
        ImageView add = image("plus", ZaloUi.accentColor(dark));
        add.setPadding(dp(16), dp(16), dp(16), dp(16));
        add.setContentDescription(vi ? "Thêm mẫu" : "Add auto reply");
        add.setOnClickListener(view -> edit(null));
        bar.addView(add, new LinearLayout.LayoutParams(dp(56), dp(56)));
        list = content.findViewWithTag("nezumi-list");
        ((ViewGroup) bar.getParent()).addView(footer());
        refresh();
        showPage(page, bar);
        AutoReply.fetchIfNeeded();
        // Zalo loads the list on its own thread, and the first one from the server.
        for (long delay : new long[] { 700, 2500 }) {
            list.postDelayed(() -> {
                if (page.isShowing() && AutoReply.templates().size() != shown) refresh();
            }, delay);
        }
    }

    private void refresh() {
        List<Template> templates = AutoReply.templates();
        shown = templates.size();
        Map<String, String> friends = friends();
        list.removeAllViews();
        TextView title = label(vi ? "Trả lời tự động" : "Auto replies", 26, ZaloUi.primaryText(context, dark));
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        title.setPadding(dp(16), 0, dp(16), 0);
        list.addView(title);
        TextView count = label("", 14, ZaloUi.secondaryText(dark));
        count.setPadding(dp(16), dp(2), dp(16), dp(12));
        list.addView(count);
        int[] enabled = { 0 };
        for (Template template : templates) if (template.enabled) enabled[0]++;
        Runnable updateCount = () -> count.setText(shown == 0
            ? (vi ? "Chưa có mẫu nào. Bấm + để thêm." : "None yet. Tap + to add one.")
            : vi ? enabled[0] + " mẫu đang bật" : enabled[0] + " on");
        updateCount.run();
        for (Template template : templates) {
            list.addView(row(template, friends, on -> {
                enabled[0] += on ? 1 : -1;
                updateCount.run();
            }));
        }
    }

    /** Shows a {@link ZaloUi#page} full screen, header and list on one plain surface. */
    private void showPage(Dialog dialog, View bar) {
        int surface = ZaloUi.surface(context, dark);
        ViewGroup screen = (ViewGroup) bar.getParent();
        screen.setBackgroundColor(surface);
        bar.setBackgroundColor(surface);
        View scroll = screen.getChildAt(1);
        if (scroll instanceof ScrollView) scroll.setBackgroundColor(surface);
        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private interface OnSwitch {
        void switched(boolean on);
    }

    private View row(Template template, Map<String, String> friends, OnSwitch onSwitch) {
        LinearLayout row = horizontal();
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        row.setMinimumHeight(dp(68));
        ripple(row);
        ImageView icon = image(scopeIcon(template.scope), 0);
        icon.setPadding(dp(10), dp(10), dp(10), dp(10));
        row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(14), 0, dp(14), 0);
        TextView content = label(template.content.trim().replace('\n', ' '), 16, 0);
        TextView note = label(receivers(template, friends) + " · " + hours(template), 13, ZaloUi.secondaryText(dark));
        for (TextView text : new TextView[] { content, note }) {
            text.setSingleLine(true);
            text.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(text);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        CompoundButton toggle = ZaloUi.switchButton(context, dark);
        toggle.setChecked(template.enabled);
        toggle.setContentDescription(template.content);
        row.addView(toggle);
        Template[] current = { template };
        Runnable paint = () -> {
            boolean on = current[0].enabled;
            int accent = ZaloUi.accentColor(dark);
            icon.setImageTintList(ColorStateList.valueOf(on ? accent : ZaloUi.secondaryText(dark)));
            icon.setBackground(rounded(on ? tint(accent) : fieldColor(), 21));
            content.setTextColor(on ? ZaloUi.primaryText(context, dark) : ZaloUi.secondaryText(dark));
        };
        paint.run();
        toggle.setOnCheckedChangeListener((button, on) -> {
            if (on == current[0].enabled) return;
            Template changed = current[0].withEnabled(on);
            if (!AutoReply.save(changed)) {
                button.setChecked(!on);
                return;
            }
            current[0] = changed;
            paint.run();
            onSwitch.switched(on);
        });
        row.setOnClickListener(view -> edit(current[0]));
        return row;
    }

    private View footer() {
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(0, 0, 0, insets.getSystemWindowInsetBottom());
            return insets;
        });
        footer.addView(divider());
        TextView value = label("", 16, ZaloUi.accentColor(dark));
        Runnable update = () -> value.setText(AutoReply.intervalLabel(AutoReply.intervalMinutes(context), vi));
        update.run();
        LinearLayout row = horizontal();
        row.setPadding(dp(16), dp(14), dp(16), dp(2));
        ripple(row);
        row.addView(label(intervalTitle(vi), 16, ZaloUi.primaryText(context, dark)),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        value.setPadding(dp(12), 0, 0, 0);
        row.addView(value);
        row.setOnClickListener(view -> chooseInterval(context, dark, vi, update));
        footer.addView(row);
        TextView note = label(vi ? "Chỉ trả lời khi có mạng và Zalo chạy nền"
            : "Replies only while online with Zalo in the background", 13, ZaloUi.secondaryText(dark));
        note.setPadding(dp(16), 0, dp(16), dp(16));
        footer.addView(note);
        return footer;
    }

    private static String intervalTitle(boolean vi) {
        return vi ? "Trả lời lại cùng một người sau" : "Reply to the same person again after";
    }

    /** The choice of how long a person is left alone; also behind the row in Nezumi's settings. */
    public static void chooseInterval(Context context, boolean dark, boolean vi, Runnable onChanged) {
        int[] options = AutoReply.INTERVAL_MINUTES;
        String[] labels = new String[options.length];
        int selected = 0;
        for (int index = 0; index < options.length; index++) {
            labels[index] = AutoReply.intervalLabel(options[index], vi)
                + (options[index] == AutoReply.INTERVAL_DEFAULT ? (vi ? " (mặc định)" : " (default)") : "");
            if (options[index] == AutoReply.intervalMinutes(context)) selected = index;
        }
        LockChoiceDialog.show(context, dark, intervalTitle(vi), vi
            ? "Tính từ tin nhắn gần nhất bạn gửi cho người đó, kể cả tin bạn tự gửi. Chỉ trả lời khi điện thoại có mạng "
                + "và Zalo đang chạy nền. Gửi quá thường xuyên có thể bị Zalo coi là spam."
            : "Counted from your last message to that person, including ones you sent yourself. Replies only while the "
                + "phone is online and Zalo runs in the background. Replying too often may look like spam to Zalo.",
            labels, selected, index -> {
                NezumiPrefs.of(context).edit().putInt(NezumiPrefs.AUTO_REPLY_INTERVAL_MINUTES, options[index]).apply();
                NezumiLog.i(PATCH, TAG, "setting auto_reply_interval_minutes=" + options[index]);
                onChanged.run();
            });
    }

    // ---- editor ----

    private void edit(Template template) {
        new Editor(template).open();
    }

    private final class Editor {
        private final Template original;
        private int scope;
        private final List<Integer> uids;
        private long start;
        private long end;
        private final Map<String, String> friends = friends();
        private final Dialog sheet = new Dialog(context);
        private final TextView receiversValue = value();
        private final TextView hoursValue = value();
        private final TextView error = label("", 14, ZaloForm.ERROR_COLOR);

        Editor(Template template) {
            original = template;
            scope = template == null ? AutoReplyRules.EVERYONE : template.scope;
            uids = new ArrayList<>(template == null ? new ArrayList<>() : template.uids);
            setRange(RANGES[0]);
            if (template != null) {
                start = template.start;
                end = template.end;
            }
        }

        void open() {
            sheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
            LinearLayout root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable background = new GradientDrawable();
            background.setColor(sheetColor());
            float radius = dp(20);
            background.setCornerRadii(new float[] { radius, radius, radius, radius, 0, 0, 0, 0 });
            root.setBackground(background);
            root.setPadding(0, dp(8), 0, dp(16));
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                view.setPadding(0, dp(8), 0, dp(16) + insets.getSystemWindowInsetBottom());
                return insets;
            });

            LinearLayout head = horizontal();
            TextView title = label(original == null ? (vi ? "Mẫu mới" : "New auto reply")
                : vi ? "Sửa mẫu" : "Edit auto reply", 20, ZaloUi.primaryText(context, dark));
            title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
            title.setPadding(dp(20), 0, 0, 0);
            head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            if (original != null) {
                ImageView delete = image("delete", ZaloForm.ERROR_COLOR);
                delete.setPadding(dp(12), dp(12), dp(12), dp(12));
                delete.setContentDescription(vi ? "Xóa mẫu" : "Delete");
                delete.setOnClickListener(view -> confirmDelete());
                head.addView(delete, new LinearLayout.LayoutParams(dp(48), dp(48)));
            }
            TextView close = label(vi ? "Hủy" : "Cancel", 16, ZaloUi.secondaryText(dark));
            close.setGravity(Gravity.CENTER);
            close.setPadding(dp(12), 0, dp(20), 0);
            close.setOnClickListener(view -> sheet.dismiss());
            head.addView(close, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));
            root.addView(head);

            EditText input = input(vi ? "Nội dung trả lời" : "Reply text");
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            input.setGravity(Gravity.TOP);
            input.setMinLines(3);
            input.setMaxLines(6);
            String content = original == null ? "" : original.content;
            input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(Math.max(MAX_CHARS, content.length())) });
            input.setText(content);
            input.setSelection(input.length());
            input.addTextChangedListener(onChange(this::clearError));
            LinearLayout.LayoutParams inputParams = matchWrap();
            inputParams.setMargins(dp(16), dp(6), dp(16), dp(8));
            root.addView(input, inputParams);

            root.addView(choice("user_circle", vi ? "Gửi cho" : "Reply to", receiversValue, this::chooseReceivers));
            root.addView(divider());
            root.addView(choice("clock", vi ? "Khi nào" : "When", hoursValue, this::chooseHours));
            error.setPadding(dp(20), dp(4), dp(20), 0);
            error.setVisibility(View.GONE);
            root.addView(error);

            TextView save = label(original == null ? (vi ? "Lưu và bật" : "Save and turn on") : vi ? "Lưu" : "Save", 16,
                ZaloUi.onAccentColor(dark));
            save.setTypeface(Typeface.create(save.getTypeface(), Typeface.BOLD));
            save.setGravity(Gravity.CENTER);
            save.setBackground(rounded(ZaloUi.accentColor(dark), 24));
            save.setOnClickListener(view -> save(input.getText().toString()));
            LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
            saveParams.setMargins(dp(16), dp(12), dp(16), 0);
            root.addView(save, saveParams);
            update();

            sheet.setContentView(root);
            // A stray tap must not throw away the typed text.
            sheet.setCanceledOnTouchOutside(false);
            Window window = sheet.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setWindowAnimations(android.R.style.Animation_InputMethod);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | (original == null ? WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                    : WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN));
            if (original == null) input.requestFocus();
            sheet.show();
        }

        private TextView value() {
            TextView value = label("", 15, ZaloUi.secondaryText(dark));
            value.setSingleLine(true);
            value.setEllipsize(TextUtils.TruncateAt.END);
            value.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            return value;
        }

        private View choice(String icon, String title, TextView value, Runnable onClick) {
            LinearLayout row = horizontal();
            row.setPadding(dp(20), 0, dp(20), 0);
            ripple(row);
            row.addView(image(icon, ZaloUi.secondaryText(dark)), new LinearLayout.LayoutParams(dp(22), dp(22)));
            TextView name = label(title, 16, ZaloUi.primaryText(context, dark));
            name.setPadding(dp(14), 0, dp(16), 0);
            row.addView(name);
            row.addView(value, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
            row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));
            row.setOnClickListener(view -> onClick.run());
            return row;
        }

        private Template edited(String content) {
            return new Template(original == null ? 0 : original.id, original == null || original.enabled,
                start, end, content, (byte) scope, uids);
        }

        private void update() {
            Template template = edited("");
            receiversValue.setText(receivers(template, friends));
            hoursValue.setText(hours(template));
            clearError();
        }

        private void clearError() {
            error.setVisibility(View.GONE);
        }

        private void fail(String message) {
            error.setText(message);
            error.setVisibility(View.VISIBLE);
        }

        private void chooseReceivers() {
            String[] labels = vi
                ? new String[] { "Mọi người", "Người lạ", "Bạn cụ thể…", "Bạn bè, trừ…" }
                : new String[] { "Everyone", "Strangers", "Specific friends…", "Friends except…" };
            LockChoiceDialog.show(context, dark, vi ? "Gửi cho" : "Reply to", null, labels, scope, index -> {
                if (index == AutoReplyRules.EVERYONE || index == AutoReplyRules.STRANGERS) {
                    scope = index;
                    uids.clear();
                    update();
                    return;
                }
                pickFriends(friends, scope == index ? uids : new ArrayList<>(), picked -> {
                    scope = index;
                    uids.clear();
                    uids.addAll(picked);
                    update();
                });
            });
        }

        private void setRange(int[] range) {
            long[] instants = AutoReplyRules.range(midnight(), range[0], range[1]);
            start = instants[0];
            end = instants[1];
        }

        private void chooseHours() {
            String[] labels = new String[RANGES.length + 1];
            String now = hours(edited(""));
            int selected = RANGES.length;
            for (int index = 0; index < RANGES.length; index++) {
                long[] range = AutoReplyRules.range(midnight(), RANGES[index][0], RANGES[index][1]);
                labels[index] = hours(range[0], range[1]);
                if (labels[index].equals(now)) selected = index;
            }
            labels[RANGES.length] = vi ? "Tự chọn…" : "Custom…";
            int current = selected;
            LockChoiceDialog.show(context, dark, vi ? "Khi nào" : "When", null, labels, selected, index -> {
                if (index < RANGES.length) {
                    setRange(RANGES[index]);
                    update();
                    return;
                }
                // From all day, start on office hours instead of midnight to midnight.
                boolean allDay = current == 0;
                pickHours(allDay ? 9 * 60 : minuteOfDay(start), allDay ? 18 * 60 : minuteOfDay(end), (from, to) -> {
                    setRange(new int[] { from, to });
                    update();
                });
            });
        }

        private void save(String content) {
            if (content.trim().isEmpty()) {
                fail(vi ? "Hãy nhập nội dung trả lời" : "Enter the reply text");
            } else if (scope == AutoReplyRules.SOME_FRIENDS && uids.isEmpty()) {
                fail(vi ? "Hãy chọn ít nhất một người bạn" : "Pick at least one friend");
            } else if (AutoReply.save(edited(content.trim()))) {
                sheet.dismiss();
                refresh();
            } else {
                fail(vi ? "Không lưu được mẫu" : "Could not save");
            }
        }

        private void confirmDelete() {
            ZaloUi.confirm(context, dark, vi ? "Xóa mẫu này?" : "Delete this auto reply?", original.content,
                vi ? "Hủy" : "Cancel", vi ? "Xóa" : "Delete", null, () -> {
                    if (AutoReply.delete(original)) {
                        sheet.dismiss();
                        refresh();
                    } else {
                        fail(vi ? "Không xóa được mẫu" : "Could not delete");
                    }
                });
        }
    }

    // ---- hours picker ----

    private interface OnHours {
        void picked(int fromMinute, int toMinute);
    }

    /** One dialog for both ends of the range: tap From or To, then turn the wheels. */
    private void pickHours(int from, int to, OnHours onHours) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(20), dp(20), dp(16));
        box.setBackground(rounded(sheetColor(), 20));
        TextView title = label(vi ? "Chọn khung giờ" : "Pick hours", 18, ZaloUi.primaryText(context, dark));
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        box.addView(title);

        int[] minutes = { from, to };
        int[] active = { 0 };
        TextView[] ends = new TextView[2];
        LinearLayout tabs = horizontal();
        for (int index = 0; index < 2; index++) {
            ends[index] = label("", 16, 0);
            ends[index].setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(48), 1);
            if (index == 1) params.leftMargin = dp(8);
            tabs.addView(ends[index], params);
        }
        LinearLayout.LayoutParams tabsParams = matchWrap();
        tabsParams.topMargin = dp(16);
        box.addView(tabs, tabsParams);

        NumberPicker hour = wheel(24, vi ? "Giờ" : "Hour");
        NumberPicker minute = wheel(60, vi ? "Phút" : "Minute");
        FrameLayout wheels = new FrameLayout(context);
        View band = new View(context);
        band.setBackground(rounded(fieldColor(), 12));
        wheels.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(46), Gravity.CENTER));
        LinearLayout pair = horizontal();
        pair.setGravity(Gravity.CENTER);
        pair.addView(hour, new LinearLayout.LayoutParams(dp(80), dp(170)));
        pair.addView(label(":", 20, ZaloUi.primaryText(context, dark)));
        pair.addView(minute, new LinearLayout.LayoutParams(dp(80), dp(170)));
        wheels.addView(pair);
        LinearLayout.LayoutParams wheelsParams = matchWrap();
        wheelsParams.topMargin = dp(8);
        box.addView(wheels, wheelsParams);
        TextView note = label("", 13, ZaloUi.secondaryText(dark));
        note.setGravity(Gravity.CENTER);
        box.addView(note, matchWrap());

        Runnable paint = () -> {
            int accent = ZaloUi.accentColor(dark);
            for (int index = 0; index < 2; index++) {
                boolean on = index == active[0];
                String name = index == 0 ? (vi ? "Từ" : "From") : vi ? "Đến" : "To";
                ends[index].setText(String.format(Locale.ROOT, "%s  %02d:%02d", name, minutes[index] / 60, minutes[index] % 60));
                ends[index].setTextColor(on ? accent : ZaloUi.secondaryText(dark));
                ends[index].setBackground(rounded(on ? tint(accent) : fieldColor(), 12));
                ends[index].setSelected(on);
            }
            note.setText(minutes[0] == minutes[1] ? (vi ? "Cả ngày" : "All day")
                : minutes[1] < minutes[0] ? (vi ? "Kết thúc vào hôm sau" : "Ends the next day") : "");
        };
        for (int index = 0; index < 2; index++) {
            int end = index;
            ends[index].setOnClickListener(view -> {
                active[0] = end;
                hour.setValue(minutes[end] / 60);
                minute.setValue(minutes[end] % 60);
                paint.run();
            });
        }
        NumberPicker.OnValueChangeListener turned = (picker, before, now) -> {
            minutes[active[0]] = hour.getValue() * 60 + minute.getValue();
            paint.run();
        };
        hour.setOnValueChangedListener(turned);
        minute.setOnValueChangedListener(turned);
        ends[0].performClick();

        LinearLayout actions = horizontal();
        actions.setGravity(Gravity.END);
        TextView cancel = ZaloUi.button(context, vi ? "Hủy" : "Cancel", false, dark);
        TextView done = ZaloUi.button(context, vi ? "Xong" : "Done", true, dark);
        cancel.setOnClickListener(view -> dialog.dismiss());
        done.setOnClickListener(view -> {
            dialog.dismiss();
            onHours.picked(minutes[0], minutes[1]);
        });
        actions.addView(cancel);
        LinearLayout.LayoutParams doneParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        doneParams.leftMargin = dp(8);
        actions.addView(done, doneParams);
        LinearLayout.LayoutParams actionsParams = matchWrap();
        actionsParams.topMargin = dp(12);
        box.addView(actions, actionsParams);
        ZaloForm.showDialog(dialog, box, context);
    }

    private NumberPicker wheel(int count, String name) {
        NumberPicker wheel = new NumberPicker(new ContextThemeWrapper(context, dark
            ? android.R.style.Theme_DeviceDefault : android.R.style.Theme_DeviceDefault_Light));
        String[] values = new String[count];
        for (int value = 0; value < count; value++) values[value] = String.format(Locale.ROOT, "%02d", value);
        wheel.setMinValue(0);
        wheel.setMaxValue(count - 1);
        wheel.setDisplayedValues(values);
        wheel.setWrapSelectorWheel(true);
        // Wheels only: no keyboard over the dialog.
        wheel.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        wheel.setContentDescription(name);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            wheel.setTextColor(ZaloUi.primaryText(context, dark));
            wheel.setTextSize(dp(20));
            wheel.setSelectionDividerHeight(0);
        }
        return wheel;
    }

    // ---- friend picker ----

    private interface OnFriends {
        void picked(List<Integer> uids);
    }

    private void pickFriends(Map<String, String> friends, List<Integer> selected, OnFriends onFriends) {
        Dialog picker = ZaloUi.page(context, vi ? "Chọn bạn bè" : "Pick friends", dark, true);
        View content = picker.findViewById(android.R.id.content);
        LinearLayout bar = (LinearLayout) content.findViewWithTag(ZaloUi.PAGE_TITLE_TAG).getParent();
        LinearLayout screen = (LinearLayout) bar.getParent();
        screen.removeView((View) content.findViewWithTag("nezumi-list").getParent());

        Set<String> checked = new LinkedHashSet<>();
        for (Integer uid : selected) checked.add(String.valueOf(uid));
        // Selected friends first, then by name.
        List<String> all = new ArrayList<>(friends.keySet());
        Set<String> first = new LinkedHashSet<>(checked);
        Collator collator = Collator.getInstance(new Locale("vi"));
        all.sort((one, two) -> first.contains(one) != first.contains(two) ? (first.contains(one) ? -1 : 1)
            : collator.compare(friends.get(one), friends.get(two)));
        List<String> visible = new ArrayList<>(all);

        TextView done = label("", 16, ZaloUi.accentColor(dark));
        done.setTypeface(Typeface.create(done.getTypeface(), Typeface.BOLD));
        done.setGravity(Gravity.CENTER);
        done.setPadding(dp(16), 0, dp(16), 0);
        Runnable updateDone = () -> done.setText((vi ? "Xong" : "Done") + (checked.isEmpty() ? "" : " (" + checked.size() + ")"));
        updateDone.run();
        bar.addView(done, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(56)));

        EditText search = input(vi ? "Tìm theo tên" : "Search by name");
        search.setSingleLine(true);
        LinearLayout.LayoutParams searchParams = matchWrap();
        searchParams.setMargins(dp(16), 0, dp(16), dp(8));
        screen.addView(search, searchParams);

        ListView names = new ListView(context);
        names.setDivider(null);
        names.setSelector(new ColorDrawable(0));
        BaseAdapter adapter = new BaseAdapter() {
            @Override public int getCount() {
                return visible.size();
            }

            @Override public Object getItem(int position) {
                return visible.get(position);
            }

            @Override public long getItemId(int position) {
                return position;
            }

            @Override public View getView(int position, View recycled, ViewGroup parent) {
                LinearLayout row = (LinearLayout) recycled;
                if (row == null) {
                    row = horizontal();
                    row.setPadding(dp(16), 0, dp(16), 0);
                    row.setMinimumHeight(dp(62));
                    row.addView(avatarView(), new LinearLayout.LayoutParams(dp(42), dp(42)));
                    TextView name = label("", 16, ZaloUi.primaryText(context, dark));
                    name.setSingleLine(true);
                    name.setEllipsize(TextUtils.TruncateAt.END);
                    name.setPadding(dp(14), 0, dp(12), 0);
                    row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                    CheckBox box = new CheckBox(context);
                    box.setButtonTintList(new ColorStateList(new int[][] { { android.R.attr.state_checked }, {} },
                        new int[] { ZaloUi.accentColor(dark), ZaloUi.secondaryText(dark) }));
                    box.setClickable(false);
                    box.setFocusable(false);
                    row.addView(box);
                }
                String uid = visible.get(position);
                bindAvatar((FrameLayout) row.getChildAt(0), uid, friends.get(uid));
                ((TextView) row.getChildAt(1)).setText(friends.get(uid));
                ((CheckBox) row.getChildAt(2)).setChecked(checked.contains(uid));
                return row;
            }
        };
        names.setAdapter(adapter);
        names.setOnItemClickListener((parent, view, position, id) -> {
            String uid = visible.get(position);
            if (!checked.remove(uid)) checked.add(uid);
            adapter.notifyDataSetChanged();
            updateDone.run();
        });
        search.addTextChangedListener(onChange(() -> {
            String query = NotificationKeywords.normalize(search.getText());
            visible.clear();
            for (String uid : all) {
                if (NotificationKeywords.normalize(friends.get(uid)).contains(query)) visible.add(uid);
            }
            adapter.notifyDataSetChanged();
        }));
        screen.addView(names, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        done.setOnClickListener(view -> {
            List<Integer> picked = new ArrayList<>();
            for (String uid : checked) picked.add(Integer.parseInt(uid));
            picker.dismiss();
            onFriends.picked(picked);
        });
        picker.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        showPage(picker, bar);
    }

    /** Initials on a tinted circle, with the picture over them once it is loaded. */
    private FrameLayout avatarView() {
        FrameLayout avatar = new FrameLayout(context);
        TextView letters = label("", 15, ZaloUi.accentColor(dark));
        letters.setGravity(Gravity.CENTER);
        letters.setBackground(rounded(tint(ZaloUi.accentColor(dark)), 21));
        avatar.addView(letters);
        avatar.addView(new ImageView(context));
        return avatar;
    }

    private void bindAvatar(FrameLayout avatar, String uid, String name) {
        if (uid.equals(avatar.getTag())) return;
        avatar.setTag(uid);
        ((TextView) avatar.getChildAt(0)).setText(Avatars.initials(name));
        ImageView photo = (ImageView) avatar.getChildAt(1);
        photo.setImageDrawable(null);
        String url = avatars.get(uid);
        if (url == null) return;
        // The row may show someone else by the time the picture arrives.
        Avatars.load(PATCH, url.trim(), dp(42), () -> uid.equals(avatar.getTag()), bitmap -> {
            if (uid.equals(avatar.getTag())) photo.setImageBitmap(bitmap);
        });
    }

    /** Names of this account's friends by id, without official accounts: they get no reply. */
    private Map<String, String> friends() {
        Map<String, String> names = new LinkedHashMap<>();
        try {
            for (Object contact : AutoReplyBridge.friends()) {
                String uid = AutoReplyBridge.contactId(contact);
                String name = AutoReplyBridge.contactName(contact);
                if (uid == null || !TextUtils.isDigitsOnly(uid) || name == null || name.isEmpty()) continue;
                if (OfficialAccounts.isOfficialAccount(context, uid)) continue;
                names.put(uid, name);
                avatars.put(uid, AutoReplyBridge.contactAvatar(contact));
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "friend list unavailable", failure);
        }
        return names;
    }

    // ---- labels ----

    private String receivers(Template template, Map<String, String> friends) {
        List<String> names = new ArrayList<>();
        for (Integer uid : template.uids) {
            String name = friends.get(String.valueOf(uid));
            if (name != null) names.add(name);
        }
        return AutoReplyRules.receivers(vi, template.scope, names, template.uids.size());
    }

    private String hours(Template template) {
        return hours(template.start, template.end);
    }

    private String hours(long start, long end) {
        return AutoReplyRules.hours(vi, minuteOfDay(start), minuteOfDay(end), end - start);
    }

    private static int minuteOfDay(long instant) {
        Calendar time = Calendar.getInstance();
        time.setTimeInMillis(instant);
        return time.get(Calendar.HOUR_OF_DAY) * 60 + time.get(Calendar.MINUTE);
    }

    private static long midnight() {
        Calendar day = Calendar.getInstance();
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        return day.getTimeInMillis();
    }

    private static String scopeIcon(int scope) {
        switch (scope) {
            case AutoReplyRules.STRANGERS: return "user_status";
            case AutoReplyRules.SOME_FRIENDS: return "user_circle";
            case AutoReplyRules.FRIENDS_EXCEPT: return "contact_list";
            default: return "group";
        }
    }

    // ---- views ----

    private int dp(float value) {
        return ZaloUi.px(context, value);
    }

    private TextView label(String text, int size, int color) {
        TextView label = ZaloUi.text(context, text, dark);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        if (color != 0) label.setTextColor(color);
        return label;
    }

    private LinearLayout horizontal() {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    private void ripple(View view) {
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            view.setBackgroundResource(ripple.resourceId);
        }
    }

    private ImageView image(String icon, int color) {
        ImageView image = new ImageView(context);
        Drawable drawable = ZaloUi.icon(context, icon, dark);
        image.setImageDrawable(drawable);
        image.setImageTintList(ColorStateList.valueOf(color));
        return image;
    }

    private EditText input(String hint) {
        EditText input = new EditText(context);
        input.setTypeface(ZaloUi.text(context, "", dark).getTypeface());
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        input.setTextColor(ZaloUi.primaryText(context, dark));
        input.setHint(hint);
        input.setHintTextColor(ZaloUi.secondaryText(dark));
        input.setBackground(rounded(fieldColor(), 12));
        input.setPadding(dp(14), dp(12), dp(14), dp(12));
        return input;
    }

    private int sheetColor() {
        return dark ? 0xFF222427 : ZaloUi.dialogColor(context, false);
    }

    private static int tint(int color) {
        return color & 0x00FFFFFF | 0x24000000;
    }

    private int fieldColor() {
        return dark ? 0xFF34363A : ZaloUi.section(context, false);
    }

    private GradientDrawable rounded(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private View divider() {
        View line = new View(context);
        line.setBackgroundColor(ZaloUi.divider(context, dark));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.5f)));
        params.setMargins(dp(16), 0, dp(16), 0);
        line.setLayoutParams(params);
        return line;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static TextWatcher onChange(Runnable action) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }

            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }

            @Override public void afterTextChanged(Editable text) {
                action.run();
            }
        };
    }
}
