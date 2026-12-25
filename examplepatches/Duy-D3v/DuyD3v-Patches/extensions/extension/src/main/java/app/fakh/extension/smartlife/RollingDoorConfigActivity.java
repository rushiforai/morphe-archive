/*
 * Copyright 2026 Duy-D3v
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.smartlife;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * Configuration activity for the Rolling Door widget (opened either when placing/reconfiguring the
 * widget or from Settings -> Fakh Patches -> Rolling Door Widget).
 */
@SuppressWarnings("unused")
public final class RollingDoorConfigActivity extends Activity {
    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private EditText titleInput;
    private LinearLayout slotsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeId = id("Default_Public_Theme", "style");
        if (themeId != 0) setTheme(themeId);
        super.onCreate(savedInstanceState);

        Intent launch = getIntent();
        if (launch != null) {
            appWidgetId = launch.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
            );
        }
        // Return OK by default when configuring a widget so backing out still keeps it usable.
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            Intent result = new Intent();
            result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
            setResult(RESULT_OK, result);
        }

        Resources res = getResources();
        float d = res.getDisplayMetrics().density;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(color("thing_theme_color_b1", 0xFF121316));
        page.setFitsSystemWindows(true);

        View toolbar = buildToolbar(page, d);
        if (toolbar != null) page.addView(toolbar);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * d);
        body.setPadding(pad, pad / 2, pad, pad * 2);

        // Guide note
        TextView guide = new TextView(this);
        guide.setText("Bấm \"Ghi lệnh\" cho từng nút, sau đó mở thiết bị Cửa cuốn trong Smart Life và bấm nút tương ứng 1 lần. Từ đó về sau bấm trên Widget sẽ chạy ngầm không cần mở app.");
        guide.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        guide.setTextColor(color("thing_theme_color_b6_n3", 0xFF9CA3AF));
        guide.setPadding(0, 0, 0, Math.round(12 * d));
        body.addView(guide);

        // Title card
        LinearLayout titleCard = card(d);
        titleCard.setPadding(pad, Math.round(12 * d), pad, Math.round(12 * d));
        TextView titleLbl = new TextView(this);
        titleLbl.setText("Tên hiển thị trên Widget");
        titleLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        titleLbl.setTextColor(color("thing_theme_color_b6_n3", 0xFF9CA3AF));
        titleCard.addView(titleLbl);

        titleInput = new EditText(this);
        titleInput.setText(RollingDoorStore.getTitle(this));
        titleInput.setSingleLine(true);
        titleInput.setTextColor(color("thing_theme_color_b6_n1", 0xFFF3F4F6));
        titleInput.setHint("Cửa Trước");
        titleCard.addView(titleInput);
        body.addView(titleCard);

        // Slots container (Close / Pause / Open)
        slotsContainer = new LinearLayout(this);
        slotsContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.topMargin = Math.round(14 * d);
        body.addView(slotsContainer, sp);

        // Save button
        Button saveBtn = styledButton("Lưu & cập nhật Widget", 0xFF10B981, 0xFFFFFFFF, d);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.round(48 * d));
        saveLp.topMargin = Math.round(18 * d);
        saveBtn.setOnClickListener(v -> {
            RollingDoorStore.setTitle(this, titleInput.getText().toString());
            RollingDoorWidgetProvider.refreshAll(this);
            Toast.makeText(this, "Đã cập nhật Widget cửa cuốn", Toast.LENGTH_SHORT).show();
            finish();
        });
        body.addView(saveBtn, saveLp);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(body);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(page);
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderSlots();
    }

    private void renderSlots() {
        if (slotsContainer == null) return;
        slotsContainer.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        slotsContainer.addView(slotCard(RollingDoorStore.SLOT_CLOSE, "Đóng (close)", d));
        slotsContainer.addView(slotCard(RollingDoorStore.SLOT_PAUSE, "Dừng (pause)", d));
        slotsContainer.addView(slotCard(RollingDoorStore.SLOT_OPEN, "Mở (open)", d));
    }

    private View slotCard(String slot, String heading, float d) {
        LinearLayout box = card(d);
        int pad = Math.round(14 * d);
        box.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Math.round(10 * d);
        box.setLayoutParams(lp);

        TextView head = new TextView(this);
        head.setText(heading);
        head.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        head.setTextColor(color("thing_theme_color_b6_n1", 0xFFF3F4F6));
        box.addView(head);

        RollingDoorStore.CommandSpec spec = RollingDoorStore.getCommand(this, slot);
        TextView info = new TextView(this);
        info.setText(spec == null ? "Chưa ghi lệnh" : spec.summary());
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        info.setTextColor(spec == null ? 0xFFF59E0B : 0xFF34D399);
        info.setPadding(0, Math.round(4 * d), 0, Math.round(10 * d));
        box.addView(info);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        Button recordBtn = styledButton("Ghi lệnh", 0xFF4F46E5, 0xFFFFFFFF, d);
        recordBtn.setOnClickListener(v -> {
            RollingDoorStore.setTitle(this, titleInput.getText().toString());
            RollingDoorRecorder.arm(this, slot);
            // Bring user straight back to Smart Life so they can tap Close/Pause/Open on the door.
            Intent home = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (home != null) {
                home.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(home);
            }
            finish();
        });
        actions.addView(recordBtn, buttonWeight(d, 6));

        Button testBtn = styledButton("Thử", 0xFF374151, 0xFFFFFFFF, d);
        testBtn.setEnabled(spec != null);
        testBtn.setAlpha(spec != null ? 1f : 0.45f);
        testBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Đang gửi thử " + RollingDoorStore.slotLabelVi(slot) + "…", Toast.LENGTH_SHORT).show();
            RollingDoorExecutor.executeAsync(this, slot, (ok, msg) -> runOnUiThread(() ->
                    Toast.makeText(this, ok ? "Gửi thành công!" : ("Lỗi: " + msg), Toast.LENGTH_SHORT).show()));
        });
        actions.addView(testBtn, buttonWeight(d, 6));

        Button moreBtn = styledButton("Log / Tay", 0xFF1F2937, 0xFFD1D5DB, d);
        moreBtn.setOnClickListener(v -> showAdvancedDialog(slot));
        actions.addView(moreBtn, buttonWeight(d, 0));

        box.addView(actions);
        return box;
    }

    private void showAdvancedDialog(String slot) {
        List<RollingDoorStore.CommandSpec> recent = RollingDoorRecorder.recentCaptures();
        String[] options = new String[recent.size() + 2];
        for (int i = 0; i < recent.size(); i++) {
            options[i] = "Chọn gần đây: " + recent.get(i).summary();
        }
        options[recent.size()] = "Nhập thủ công (devId + DPS JSON)";
        options[recent.size() + 1] = "Xoá lệnh nút này";

        new AlertDialog.Builder(this)
                .setTitle("Tuỳ chọn nút " + RollingDoorStore.slotLabelVi(slot))
                .setItems(options, (dialog, which) -> {
                    if (which < recent.size()) {
                        RollingDoorStore.saveCommand(this, slot, recent.get(which));
                        RollingDoorWidgetProvider.refreshAll(this);
                        renderSlots();
                    } else if (which == recent.size()) {
                        showManualDpsDialog(slot);
                    } else {
                        RollingDoorStore.saveCommand(this, slot, null);
                        RollingDoorWidgetProvider.refreshAll(this);
                        renderSlots();
                    }
                })
                .show();
    }

    private void showManualDpsDialog(String slot) {
        float d = getResources().getDisplayMetrics().density;
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int p = Math.round(16 * d);
        form.setPadding(p, p, p, p);

        RollingDoorStore.CommandSpec existing = RollingDoorStore.getCommand(this, slot);
        EditText devIdEdit = new EditText(this);
        devIdEdit.setHint("Device ID (vd: bf1234567890abcd)");
        devIdEdit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        if (existing != null && !existing.devId.isEmpty()) devIdEdit.setText(existing.devId);
        form.addView(devIdEdit);

        EditText dpsEdit = new EditText(this);
        dpsEdit.setHint("DPS JSON (vd: {\"1\":\"" + slot + "\"})");
        dpsEdit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        if (existing != null && !existing.dpsJson.isEmpty()) {
            dpsEdit.setText(existing.dpsJson);
        } else {
            dpsEdit.setText("{\"1\":\"" + (RollingDoorStore.SLOT_PAUSE.equals(slot) ? "stop" : slot) + "\"}");
        }
        form.addView(dpsEdit);

        new AlertDialog.Builder(this)
                .setTitle("Nhập DPS cho " + RollingDoorStore.slotLabelVi(slot))
                .setView(form)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String devId = devIdEdit.getText().toString().trim();
                    String dps = dpsEdit.getText().toString().trim();
                    RollingDoorStore.CommandSpec spec = RollingDoorStore.CommandSpec.dps(devId, dps, "");
                    if (!spec.isValid()) {
                        Toast.makeText(this, "devId và DPS JSON không được để trống", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    RollingDoorStore.saveCommand(this, slot, spec);
                    RollingDoorWidgetProvider.refreshAll(this);
                    renderSlots();
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private View buildToolbar(ViewGroup parent, float d) {
        int layoutId = id("uispecs_toolbar_top_view", "layout");
        if (layoutId != 0) {
            View toolbar = LayoutInflater.from(this).inflate(layoutId, parent, false);
            TextView title = toolbar.findViewById(id("toolbar_title", "id"));
            if (title == null) title = toolbar.findViewById(id("toolbar_left_title", "id"));
            if (title != null) {
                title.setText("Widget Cửa Cuốn");
                title.setVisibility(View.VISIBLE);
            }
            int bg = color("thing_theme_color_b1", 0xFF121316);
            toolbar.setBackgroundColor(bg);
            View bar = toolbar.findViewById(id("toolbar_top_view", "id"));
            if (bar != null) bar.setBackgroundColor(bg);
            View back = toolbar.findViewById(id("iv_menu_left_1", "id"));
            if (back != null) {
                back.setVisibility(View.VISIBLE);
                back.setOnClickListener(v -> finish());
                if (back instanceof ImageView && title != null) {
                    ((ImageView) back).setImageTintList(ColorStateList.valueOf(title.getCurrentTextColor()));
                }
            }
            return toolbar;
        }
        TextView fallback = new TextView(this);
        fallback.setText("Widget Cửa Cuốn");
        fallback.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        fallback.setTextColor(0xFFF3F4F6);
        int p = Math.round(16 * d);
        fallback.setPadding(p, p, p, p);
        return fallback;
    }

    private LinearLayout card(float d) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color("thing_theme_color_b6", 0xFF1E2024));
        bg.setCornerRadius(16 * d);
        c.setBackground(bg);
        c.setClipToOutline(true);
        return c;
    }

    private Button styledButton(String text, int bgColor, int textColor, float d) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(textColor);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(12 * d);
        b.setBackground(bg);
        b.setMinimumHeight(Math.round(44 * d));
        return b;
    }

    private LinearLayout.LayoutParams buttonWeight(float d, int endMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Math.round(44 * d), 1f);
        lp.setMarginEnd(Math.round(endMarginDp * d));
        return lp;
    }

    private int id(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }

    private int color(String name, int fallback) {
        int resId = id(name, "color");
        return resId == 0 ? fallback : getColor(resId);
    }
}
