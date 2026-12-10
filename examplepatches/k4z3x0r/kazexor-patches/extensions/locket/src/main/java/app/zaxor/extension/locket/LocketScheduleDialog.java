/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketScheduleDialog.java
// Java / Android API 26+ / Studio #28: Scheduled Locket Queue Manager (AlarmManager + BigPictureStyle 1-Tap Send)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Interactive Studio #28 for creating and managing Scheduled Lockets ("Hẹn giờ đăng Locket"):
 * pick photo via SAF (copied into private {@code filesDir/zaxor_scheduled/}), write caption & note,
 * choose quick schedule presets ({@code +15m}, {@code +1h}, {@code 23:00}, {@code 00:00}, {@code 07:30}),
 * toggle daily repeat, and manage active reminders.
 */
final class LocketScheduleDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketScheduleUI");
        t.setDaemon(true);
        return t;
    });
    private volatile boolean stopped;

    private String stagedPhotoPath = "";
    private long selectedTriggerMs;
    private boolean repeatDaily;
    private EditText captionInput;
    private EditText noteInput;
    private TextView photoBadge;
    private TextView timeBadge;
    private LinearLayout listContainer;

    LocketScheduleDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedTriggerMs = nextClockMillis(23, 0);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        refreshQueueList();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    @Override
    protected void onStop() {
        stopped = true;
        if (stagedPhotoPath != null && !stagedPhotoPath.isEmpty()) {
            LocketScheduleStore.deletePhotoSafe(hostActivity, stagedPhotoPath);
            stagedPhotoPath = "";
        }
        worker.shutdown();
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void buildUi() {
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(LocketTheme.COLOR_SHEET_BG);
        float r = theme.dp(24);
        sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(sheetBg);
        sheet.setOnClickListener(v -> {});
        backdrop.addView(sheet, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        View handle = new View(hostActivity);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x4DFFFFFF);
        hBg.setCornerRadius(theme.dp(3));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(theme.dp(40), theme.dp(4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = theme.dp(10);
        hlp.bottomMargin = theme.dp(8);
        sheet.addView(handle, hlp);

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("⏰ Lịch Hẹn Đăng Locket", "⏰ Scheduled Locket Queue"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(10), theme.dp(4), theme.dp(6), theme.dp(4));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(hostActivity);
        body.setOrientation(LinearLayout.VERTICAL);
        final int baseBottomPad = theme.dp(34);
        body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad);
        sheet.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.ime()).bottom
                    : insets.getSystemWindowInsetBottom();
            body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad + bottomInset);
            return insets;
        });

        // Composer card
        LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(14));
        GradientDrawable cBg = new GradientDrawable();
        cBg.setColor(0xFF212129);
        cBg.setCornerRadius(theme.dp(16));
        card.setBackground(cBg);

        captionInput = buildInput(LocketI18n.tr("Chú thích gửi kèm (tự copy khi tới giờ)", "Caption (auto-copied when firing)"));
        card.addView(captionInput);

        noteInput = buildInput(LocketI18n.tr("Ghi chú / Người nhận (tùy chọn)", "Note / Recipient hint (optional)"));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = theme.dp(8);
        card.addView(noteInput, nlp);

        // Quick time presets
        LinearLayout presetRow = new LinearLayout(hostActivity);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        addTimePreset(presetRow, "+15p", () -> System.currentTimeMillis() + 15L * 60_000L);
        addTimePreset(presetRow, "+1h", () -> System.currentTimeMillis() + 60L * 60_000L);
        addTimePreset(presetRow, "23:00", () -> nextClockMillis(23, 0));
        addTimePreset(presetRow, "00:00", () -> nextClockMillis(0, 0));
        addTimePreset(presetRow, "07:30", () -> nextClockMillis(7, 30));
        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prlp.topMargin = theme.dp(10);
        card.addView(presetRow, prlp);

        timeBadge = new TextView(hostActivity);
        timeBadge.setTextColor(accent);
        timeBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        timeBadge.setTypeface(Typeface.DEFAULT_BOLD);
        timeBadge.setText(LocketI18n.tr("Thời gian hẹn: ", "Scheduled for: ")
                + LocketScheduleStore.formatTriggerTime(selectedTriggerMs));
        LinearLayout.LayoutParams tblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tblp.topMargin = theme.dp(8);
        card.addView(timeBadge, tblp);

        photoBadge = new TextView(hostActivity);
        photoBadge.setTextColor(LocketTheme.COLOR_WHITE_60);
        photoBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        photoBadge.setText(LocketI18n.tr("Ảnh đính kèm: Chưa chọn (tùy chọn)", "Photo attached: None (optional)"));
        card.addView(photoBadge);

        // Repeat daily toggle
        LinearLayout repRow = new LinearLayout(hostActivity);
        repRow.setOrientation(LinearLayout.HORIZONTAL);
        repRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView repLbl = new TextView(hostActivity);
        repLbl.setText(LocketI18n.tr("Lặp lại hằng ngày (Giữ chuỗi 365 ngày)", "Repeat daily (365-day Streak Guard)"));
        repLbl.setTextColor(Color.WHITE);
        repLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        repRow.addView(repLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LocketToggleView repToggle = new LocketToggleView(hostActivity, false, true);
        repToggle.setOnToggleListener(checked -> repeatDaily = checked);
        repRow.addView(repToggle);
        repRow.setOnClickListener(v -> repToggle.toggle());
        LinearLayout.LayoutParams rrlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rrlp.topMargin = theme.dp(8);
        rrlp.bottomMargin = theme.dp(10);
        card.addView(repRow, rrlp);

        LinearLayout btnRow = new LinearLayout(hostActivity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView pickPhoto = buildBtn(LocketI18n.tr("Chọn Ảnh", "Pick Photo"), 0xFF2D2D38, Color.WHITE);
        pickPhoto.setOnClickListener(v -> pickPhotoForSchedule());
        LinearLayout.LayoutParams pplp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        pplp.rightMargin = theme.dp(8);
        btnRow.addView(pickPhoto, pplp);

        TextView addBtn = buildBtn(LocketI18n.tr("+ Đặt Lịch Hẹn", "+ Add to Queue"), accent, Color.BLACK);
        addBtn.setOnClickListener(v -> addCurrentSchedule());
        btnRow.addView(addBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));
        card.addView(btnRow);

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = theme.dp(14);
        body.addView(card, clp);

        // Queue list header
        TextView qHdr = new TextView(hostActivity);
        qHdr.setText(LocketI18n.tr("HÀNG ĐỢI ĐÃ HẸN GIỜ", "SCHEDULED QUEUE"));
        qHdr.setTextColor(LocketTheme.COLOR_WHITE_60);
        qHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        qHdr.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qlp.bottomMargin = theme.dp(6);
        body.addView(qHdr, qlp);

        listContainer = new LinearLayout(hostActivity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(listContainer);

        scroll.addView(body);
        sheet.addView(scroll);
        setContentView(backdrop);
        LocketPatchesEntry.registerDialog(this);
    }

    private interface LongSupplier {
        long get();
    }

    private void addTimePreset(LinearLayout row, String label, LongSupplier targetMs) {
        TextView tv = new TextView(hostActivity);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(theme.dp(6), theme.dp(7), theme.dp(6), theme.dp(7));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF2D2D38);
        bg.setCornerRadius(theme.dp(10));
        tv.setBackground(bg);
        tv.setOnClickListener(v -> {
            selectedTriggerMs = targetMs.get();
            timeBadge.setText(LocketI18n.tr("Thời gian hẹn: ", "Scheduled for: ")
                    + LocketScheduleStore.formatTriggerTime(selectedTriggerMs));
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = theme.dp(5);
        row.addView(tv, lp);
    }

    private EditText buildInput(String hint) {
        EditText et = new EditText(hostActivity);
        et.setHint(hint);
        et.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        et.setTextColor(Color.WHITE);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        et.setPadding(theme.dp(12), theme.dp(9), theme.dp(12), theme.dp(9));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF2B2B35);
        bg.setCornerRadius(theme.dp(12));
        et.setBackground(bg);
        return et;
    }

    private TextView buildBtn(String text, int bgColor, int txtColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(text);
        btn.setTextColor(txtColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(theme.dp(10), theme.dp(11), theme.dp(10), theme.dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(12));
        btn.setBackground(bg);
        return btn;
    }

    private void pickPhotoForSchedule() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setType("image/*");
        LocketResultActivity.launch(hostActivity, intent, (code, data) -> {
            if (stopped || worker.isShutdown() || code != Activity.RESULT_OK || data == null || data.getData() == null) return;
            // Open SAF InputStream synchronously before LocketResultActivity finishes (Android 15 safe).
            final InputStream openedIn;
            try {
                openedIn = hostActivity.getContentResolver().openInputStream(data.getData());
            } catch (Throwable t) {
                hostActivity.runOnUiThread(() -> {
                    if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                        Toast.makeText(hostActivity,
                                LocketI18n.tr("Lỗi chọn ảnh: " + t.getMessage(), "Photo error: " + t.getMessage()),
                                Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }
            if (openedIn == null) return;
            worker.execute(() -> {
                try (InputStream in = openedIn) {
                    final String copiedPath = LocketScheduleStore.copyPhotoStreamToPrivateStore(hostActivity, in);
                    hostActivity.runOnUiThread(() -> {
                        if (stopped || !isShowing() || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                            LocketScheduleStore.deletePhotoSafe(hostActivity, copiedPath);
                            return;
                        }
                        if (stagedPhotoPath != null && !stagedPhotoPath.isEmpty()) {
                            LocketScheduleStore.deletePhotoSafe(hostActivity, stagedPhotoPath);
                        }
                        stagedPhotoPath = copiedPath;
                        photoBadge.setText(LocketI18n.tr("Ảnh đính kèm: Đã sẵn sàng ✓", "Photo attached: Ready ✓"));
                    });
                } catch (Throwable t) {
                    hostActivity.runOnUiThread(() -> {
                        if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                            Toast.makeText(hostActivity,
                                    LocketI18n.tr("Lỗi chọn ảnh: " + t.getMessage(), "Photo error: " + t.getMessage()),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        });
    }

    private void addCurrentSchedule() {
        String cap = captionInput.getText().toString().trim();
        String note = noteInput.getText().toString().trim();
        if (cap.isEmpty() && stagedPhotoPath.isEmpty()) {
            Toast.makeText(hostActivity,
                    LocketI18n.tr("Nhập chú thích hoặc chọn ít nhất 1 ảnh!", "Enter a caption or attach a photo!"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.SCHEDULED_LOCKET_QUEUE, true);
        LocketScheduleStore.addSchedule(hostActivity, cap, note, stagedPhotoPath, selectedTriggerMs, repeatDaily);
        stagedPhotoPath = "";
        captionInput.setText("");
        noteInput.setText("");
        photoBadge.setText(LocketI18n.tr("Ảnh đính kèm: Chưa chọn (tùy chọn)", "Photo attached: None (optional)"));
        refreshQueueList();
        if (onChanged != null) onChanged.run();
        Toast.makeText(hostActivity,
                LocketI18n.tr("Đã hẹn giờ thành công!", "Scheduled Locket added!"),
                Toast.LENGTH_SHORT).show();
    }

    private void refreshQueueList() {
        listContainer.removeAllViews();
        List<LocketScheduleStore.ScheduledItem> items = LocketScheduleStore.loadAll();
        if (items.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(LocketI18n.tr("Chưa có lịch hẹn nào.", "No scheduled Lockets yet."));
            empty.setTextColor(LocketTheme.COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            empty.setPadding(theme.dp(4), theme.dp(8), theme.dp(4), theme.dp(8));
            listContainer.addView(empty);
            return;
        }
        for (final LocketScheduleStore.ScheduledItem it : items) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
            GradientDrawable rBg = new GradientDrawable();
            rBg.setColor(0xFF212129);
            rBg.setCornerRadius(theme.dp(14));
            row.setBackground(rBg);

            LinearLayout col = new LinearLayout(hostActivity);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView t1 = new TextView(hostActivity);
            String prefix = it.repeatDaily ? "🔁 " : (it.fired ? "✅ " : "⏰ ");
            t1.setText(prefix + LocketScheduleStore.formatTriggerTime(it.triggerAtMs)
                    + (it.photoPath.isEmpty() ? "" : "  🖼️"));
            t1.setTextColor(LocketTheme.COLOR_GOLD);
            t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            t1.setTypeface(Typeface.DEFAULT_BOLD);
            col.addView(t1);

            TextView t2 = new TextView(hostActivity);
            String desc = !it.caption.isEmpty() ? it.caption : (!it.note.isEmpty() ? it.note : "(Ảnh hẹn giờ)");
            t2.setText(desc);
            t2.setTextColor(Color.WHITE);
            t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            t2.setMaxLines(2);
            col.addView(t2);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView del = new TextView(hostActivity);
            del.setText(LocketI18n.tr("Xóa", "Del"));
            del.setTextColor(0xFFFF6B6B);
            del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            del.setTypeface(Typeface.DEFAULT_BOLD);
            del.setPadding(theme.dp(10), theme.dp(6), theme.dp(6), theme.dp(6));
            del.setOnClickListener(v -> {
                LocketScheduleStore.removeSchedule(hostActivity, it.id);
                refreshQueueList();
                if (onChanged != null) onChanged.run();
            });
            row.addView(del);

            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(8);
            listContainer.addView(row, rlp);
        }
    }

    private static long nextClockMillis(int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis() + 30_000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return cal.getTimeInMillis();
    }
}
