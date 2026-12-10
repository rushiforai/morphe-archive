package com.zing.zalo.ui.chat;

import android.content.Context;
import android.widget.FrameLayout;

/** Stands in for Zalo's chat layout: counts how often it is measured. */
public class ChatFrameLayout extends FrameLayout {
    public int measures;

    public ChatFrameLayout(Context context) {
        super(context);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        measures++;
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }
}
