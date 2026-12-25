/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.util.EnumMap;
import java.util.Map;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import java.util.ArrayList;
import java.util.List;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Reads component IDs and in-process breadcrumbs only. Never displays build option values. */
final class PatchDiagnostics {
    enum State { ABSENT, UNAVAILABLE, DISABLED, OBSERVED, APPLIED }

    static State state(boolean applied, boolean connected, boolean disabled, boolean observed) {
        if (!applied) return State.ABSENT;
        if (!connected) return State.UNAVAILABLE;
        if (disabled) return State.DISABLED;
        return observed ? State.OBSERVED : State.APPLIED;
    }

    private static String caption(Activity a, State status) {
        return switch (status) {
            case ABSENT -> label(a, "Not registered", "Chưa đăng ký");
            case UNAVAILABLE -> label(a, "Runtime path unavailable", "Chưa nối chức năng");
            case DISABLED -> label(a, "Disabled", "Đã tắt");
            case OBSERVED -> label(a, "Hook observed, outcome unverified", "Đã chạy mã, chưa xác minh kết quả");
            case APPLIED -> label(a, "Applied, untested", "Đã vá, chưa thử");
        };
    }

    private static Map<Patch, State> snapshot(Activity a) {
        Map<Patch, State> states = new EnumMap<>(Patch.class);
        for (Patch patch : Patch.values()) {
            if (patch == Patch.CORE) continue;
            boolean connected = (patch != Patch.VOICE_NOTE_DSP || app.zaxor.extension.zalo.chat.MessageMenuRegistry.isVoiceNotePatchApplied())
                && (patch != Patch.HIDDEN_CHAT_SHIELD || Wave901.installed("message-bookmarks"));
            boolean disabled = switch (patch) {
                case VOICE_NOTE_DSP -> !app.zaxor.extension.zalo.voice.ZaloVoiceDspStudio.isEnabled(a);
                case HIDDEN_CHAT_SHIELD -> !app.zaxor.extension.zalo.passcode.ZaloHiddenChatShield.isEnabled(a);
                case CALL_AUTOMATION -> !app.zaxor.extension.zalo.call.CallMute.configured(a)
                    && (!ZaxorPrefs.bool(a, ZaxorPrefs.CALL_AUTOMATION_ENABLED, false)
                        || !ZaxorPrefs.bool(a, ZaxorPrefs.CALL_RECORDING_AUTO, false));
                case SCHEDULED_MESSAGES -> !app.zaxor.extension.zalo.chat.ZaloScheduledMessages.isEnabled(a);
                case MEDIA_AUTO_PURGE -> !app.zaxor.extension.zalo.media.ZaloMediaAutoPurge.isEnabled(a);
                default -> false;
            };
            State status = state(Wave901.installed(patch.id), connected, disabled, ZaxorLog.observed(patch));
            states.put(patch, status);
        }
        return states;
    }

    private static String verdict(Activity a, SelectionReview.Result result) {
        return switch (result) {
            case UNTESTED -> label(a, "Not tested", "Chưa thử");
            case PASSED -> label(a, "Passed", "Đạt");
            case FAILED -> label(a, "Problem found", "Có lỗi");
        };
    }

    private static void details(Activity a, SelectionReview row, Runnable refresh) {
        Map<Patch, State> states = snapshot(a);
        boolean paused = ZaxorPrefs.isMasterPaused(a);
        String origin = switch (row.origin) {
            case ORIGINAL -> label(a, "Original", "Mã riêng");
            case UPSTREAM_PERMITTED -> label(a, "Reused under license", "Dùng lại theo giấy phép");
            case UPSTREAM_SUBSTANTIALLY_MODIFIED -> label(a, "Substantially modified", "Sửa đổi đáng kể");
        };
        StringBuilder text = new StringBuilder(row.recommended ? label(a, "Recommended", "Đề xuất")
            : label(a, "Optional", "Tùy chọn")).append(" · ").append(origin).append("\n").append(row.commits);
        if (!row.permissions.isEmpty()) text.append("\n\n").append(label(a,
            "Permissions referenced in source files only. Grants and use are unknown.",
            "Quyền được nhắc trong tệp mã. Chưa xác định quyền đã cấp hay đã dùng.")).append("\n").append(row.permissions);
        for (Patch patch : row.components)
            text.append("\n\n").append(patch.id).append("\n").append(caption(a, states.get(patch)));
        AlertDialog.Builder dialog = new AlertDialog.Builder(a).setTitle(row.name)
            .setNegativeButton(android.R.string.ok, null);
        if (row.coverage(states, paused).eligible) {
            dialog.setPositiveButton(label(a, "My test", "Tự đánh giá"), (d, which) -> {
                SelectionReview.Result[] choices = SelectionReview.Result.values();
                String[] labels = new String[choices.length];
                for (int i = 0; i < choices.length; i++) labels[i] = verdict(a, choices[i]);
                new AlertDialog.Builder(a).setTitle(row.name).setItems(labels, (picker, index) -> {
                    row.record(choices[index], snapshot(a), ZaxorPrefs.isMasterPaused(a));
                    refresh.run();
                }).setNegativeButton(android.R.string.cancel, null).show();
            });
        } else text.append("\n\n").append(label(a, "Not ready for testing", "Chưa đủ điều kiện thử"));
        dialog.setMessage(text).show();
    }

    static void show(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || !ZaxorLog.isAvailable()) return;
        showCatalog(a);
    }

    static void showCatalog(Activity a) {
        LinearLayout panel = new LinearLayout(a);
        panel.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * a.getResources().getDisplayMetrics().density);
        panel.setPadding(pad, 0, pad, 0);
        TextView info = new TextView(a);
        panel.addView(info);
        EditText filter = new EditText(a);
        filter.setSingleLine(true);
        filter.setHint(label(a, "Search Morphe or component", "Tìm tên Morphe hoặc thành phần"));
        filter.setSaveEnabled(false);
        panel.addView(filter);
        ListView list = new ListView(a);
        panel.addView(list, new LinearLayout.LayoutParams(-1, a.getResources().getDisplayMetrics().heightPixels / 2, 1f));
        List<SelectionReview> visible = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(a, android.R.layout.simple_list_item_1);
        list.setAdapter(adapter);
        Map<Patch, State> states = snapshot(a);
        boolean paused = ZaxorPrefs.isMasterPaused(a);
        String registered = label(a, " registered · ", " đã đăng ký · ");
        String observed = label(a, " observed", " đã chạy");
        String assessment = label(a, "My test · ", "Tự đánh giá · ");
        String[] results = new String[SelectionReview.Result.values().length];
        for (SelectionReview.Result r : SelectionReview.Result.values()) results[r.ordinal()] = verdict(a, r);
        Runnable refresh = () -> {
            visible.clear();
            List<String> rows = new ArrayList<>();
            String query = filter.getText().toString();
            for (SelectionReview row : SelectionCatalog.ALL) {
                if (!row.matches(query)) continue;
                visible.add(row);
                SelectionReview.Coverage c = row.coverage(states, paused);
                rows.add(row.name + "\n" + c.registered + "/" + row.components.length
                    + registered + c.observed + observed
                    + "\n" + assessment + results[row.result().ordinal()]);
            }
            info.setText(visible.size() + "/" + SelectionCatalog.ALL.length + " · " + label(a,
                "Shared components do not prove selection or success. Tests last for this process only.",
                "Thành phần dùng chung chưa xác nhận mục đã chọn hay hoạt động đúng. Đánh giá chỉ lưu trong phiên.")
                + (paused ? "\n" + label(a, "Master pause enabled", "Đang tạm dừng chung") : ""));
            adapter.setNotifyOnChange(false);
            adapter.clear();
            adapter.addAll(rows);
            adapter.notifyDataSetChanged();
        };
        filter.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) { refresh.run(); }
        });
        list.setOnItemClickListener((parent, view, index, id) -> details(a, visible.get(index), refresh));
        refresh.run();
        new AlertDialog.Builder(a).setTitle("Morphe " + ZaxorBuildInfo.version() + " · API " + Build.VERSION.SDK_INT)
            .setView(panel).setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(label(a, "Components", "Thành phần"), (dialog, which) -> {
                List<String> rows = new ArrayList<>();
                snapshot(a).forEach((patch, status) -> rows.add(patch.id + "\n" + caption(a, status)));
                new AlertDialog.Builder(a).setTitle(label(a, "Components", "Thành phần"))
                    .setItems(rows.toArray(new String[0]), null).show();
            }).show();
    }
}
