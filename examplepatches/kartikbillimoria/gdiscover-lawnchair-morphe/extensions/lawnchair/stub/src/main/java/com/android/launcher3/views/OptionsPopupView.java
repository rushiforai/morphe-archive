package com.android.launcher3.views;

import android.content.Context;
import android.graphics.RectF;
import android.view.View;
import com.android.launcher3.logging.StatsLogManager;
import java.util.List;

public class OptionsPopupView {
    public static class OptionItem {
        public OptionItem(
                Context context,
                int labelRes,
                int iconRes,
                StatsLogManager.EventEnum eventId,
                View.OnLongClickListener clickListener
        ) {
            throw new UnsupportedOperationException("stub");
        }
    }

    public static OptionsPopupView show(
            ActivityContext launcher,
            RectF targetRect,
            List<OptionItem> items,
            boolean shouldMoveToDefaultScreen
    ) {
        throw new UnsupportedOperationException("stub");
    }
}
