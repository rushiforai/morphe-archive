/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.format.Formatter;
import app.zaxor.extension.zalo.media.ZaloMediaAutoPurge;
import app.zaxor.extension.zalo.media.ZaloMediaAutoPurge.Preview;
import app.zaxor.extension.zalo.media.ZaloMediaAutoPurge.PurgeReport;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;
import static app.zaxor.extension.zalo.settings.Wave901.*;

final class CacheReview {
    static String appliedBinding() { return ""; }
    static boolean isApplied() { return "ready".equals(appliedBinding()); }

    private static boolean ready(Activity a) {
        return !a.isFinishing() && !a.isDestroyed() && a == ZaloEnv.resumedActivity(a)
            && isApplied() && ZaloMediaAutoPurge.isEnabled(a);
    }

    static boolean sameOwner(String expected, String current) {
        return ConversationTools.valid(expected) && !"default".equals(expected) && expected.equals(current);
    }

    static void open(Activity a) {
        if (a == null) return;
        if (!ready(a)) {
            note(a, label(a, "Enable cache cleanup first", "Bật dọn bộ nhớ đệm trước"));
            return;
        }
        String owner = account();
        if (!sameOwner(owner, owner)) return;
        int days = ZaloMediaAutoPurge.getRetentionDays(a);
        note(a, label(a, "Checking cache…", "Đang kiểm tra bộ nhớ đệm…"));
        io.execute(() -> {
            Preview plan = ZaloMediaAutoPurge.preview(a.getCacheDir(), days, System.currentTimeMillis());
            main.post(() -> {
                if (!ready(a) || !sameOwner(owner, account()) || days != ZaloMediaAutoPurge.getRetentionDays(a)) return;
                PurgeReport report = plan.report();
                app.zaxor.extension.zalo.buglog.Hits.mediaAutoPurge();
                String text = report.filesMatched + label(a, " files · ", " tệp · ") + Formatter.formatFileSize(a, report.bytesReclaimed);
                AlertDialog.Builder dialog = new AlertDialog.Builder(a).setTitle(text)
                    .setMessage(label(a, "Internal cache older than ", "Bộ nhớ đệm nội bộ cũ hơn ") + days + label(a, " days", " ngày"))
                    .setNegativeButton(android.R.string.cancel, null);
                if (report.filesMatched > 0) dialog.setPositiveButton(label(a, "Delete reviewed files", "Xóa các tệp đã kiểm tra"), (d, i) -> {
                    if (!ready(a) || !sameOwner(owner, account())) return;
                    io.execute(() -> {
                        if (!sameOwner(owner, account()) || !ZaloMediaAutoPurge.isEnabled(a)
                                || days != ZaloMediaAutoPurge.getRetentionDays(a)) return;
                        PurgeReport result = plan.deleteApproved();
                        main.post(() -> {
                            if (ready(a) && sameOwner(owner, account())) note(a, result.filesDeleted + label(a, " deleted · ", " tệp đã xóa · ") + Formatter.formatFileSize(a, result.bytesReclaimed));
                        });
                    });
                });
                dialog.show();
            });
        });
    }
}
