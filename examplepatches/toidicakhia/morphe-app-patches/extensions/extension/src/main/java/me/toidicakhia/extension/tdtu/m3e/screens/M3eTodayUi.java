package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;

/** Small reusable view builders for the Today screen. */
final class M3eTodayUi {
    private final M3eTodayScreen self;

    M3eTodayUi(M3eTodayScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Small reusable builders
    // -------------------------------------------------------------------------

    View buildTextPill(String text, int fill, int fg, boolean tabular) {
        TextView tv = tabular
                ? M3eTypography.tabularText(self.ctx, text, M3eTypography.Role.LABEL_MEDIUM, fg)
                : M3eTypography.text(self.ctx, text, M3eTypography.Role.LABEL_MEDIUM, fg);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(
                M3eComponents.dp(self.ctx, 9), M3eComponents.dp(self.ctx, 6),
                M3eComponents.dp(self.ctx, 9), M3eComponents.dp(self.ctx, 6)
        );
        tv.setBackground(M3eShapes.pill(fill));
        return tv;
    }

    View buildIconPill(M3eIcons.Icon icon, String text, int fill, int fg, boolean tabular) {
        LinearLayout pill = M3eComponents.hRow(self.ctx);
        pill.setPadding(
                M3eComponents.dp(self.ctx, 8), M3eComponents.dp(self.ctx, 6),
                M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 6)
        );
        pill.setBackground(M3eShapes.pill(fill));
        ImageView iv = new ImageView(self.ctx);
        iv.setImageDrawable(M3eIcons.get(self.ctx, icon, 15f, fg));
        pill.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(self.ctx, 15), M3eComponents.dp(self.ctx, 15), 0, 0, M3eComponents.dp(self.ctx, 5), 0));
        TextView tv = tabular
                ? M3eTypography.tabularText(self.ctx, text, M3eTypography.Role.LABEL_MEDIUM, fg)
                : M3eTypography.text(self.ctx, text, M3eTypography.Role.LABEL_MEDIUM, fg);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        pill.addView(tv);
        return pill;
    }

    boolean isRoomHintsEnabled() {
        try {
            if (self.ctx != null) {
                SharedPreferences prefs = self.ctx.getSharedPreferences(
                        TdtuPreferences.PREFERENCES_NAME, Context.MODE_PRIVATE);
                if (prefs.contains(TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.key())) {
                    return prefs.getBoolean(
                            TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.key(),
                            TdtuRuntimeConfig.m3eScheduleRoomHints
                    );
                }
            }
        } catch (Throwable ignored) {
        }
        return TdtuRuntimeConfig.m3eScheduleRoomHints;
    }

    TextView buildInlinePillButton(String text, int fill, int fg, View.OnClickListener onClick) {
        return M3eScreenKit.createPillButton(self.ctx, text, fill, fg, onClick);
    }

    static String formatTimeRange(TdtuM3eModels.ScheduleClassItem c) {
        if (!c.startTime.isEmpty() && !c.endTime.isEmpty()) {
            return c.startTime + " – " + c.endTime;
        }
        return !c.startTime.isEmpty() ? c.startTime : c.endTime;
    }

    static boolean hasClassEnded(TdtuM3eModels.ScheduleClassItem item, int nowMinutesOfDay) {
        if (item == null) {
            return false;
        }
        int endMin = M3eExamGridRenderer.parseMinutesOfDay(item.endTime);
        return M3eExamGridRenderer.isPastExamEnd(endMin, nowMinutesOfDay);
    }

    static int countNonAbsent(List<TdtuM3eModels.ScheduleClassItem> items) {
        if (items == null) {
            return 0;
        }
        int c = 0;
        for (TdtuM3eModels.ScheduleClassItem item : items) {
            if (item != null && !"absent".equalsIgnoreCase(item.status)) {
                c++;
            }
        }
        return c;
    }
}
