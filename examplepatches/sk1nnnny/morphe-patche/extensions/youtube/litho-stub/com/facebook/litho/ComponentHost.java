package com.facebook.litho;

import android.content.Context;
import android.view.ViewGroup;

public class ComponentHost extends ViewGroup {
    public ComponentHost(Context context) {
        super(context);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
    }

    public TextContent getTextContent() {
        return null;
    }
}
