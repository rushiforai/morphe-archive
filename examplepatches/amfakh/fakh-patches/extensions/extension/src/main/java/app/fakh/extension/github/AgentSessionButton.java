/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;

import app.fakh.extension.shared.Features;

/**
 * Holds the Create new agent session button floating over Home, and takes no room with the switch on. The patch wraps
 * the button's ComposeView in it, since a ComposeView cannot be subclassed.
 */
@SuppressWarnings("unused")
public final class AgentSessionButton extends FrameLayout {
    /** Called by the layout inflater. */
    public AgentSessionButton(Context context, AttributeSet attributes) {
        super(context, attributes);
    }

    @Override
    protected void onMeasure(int width, int height) {
        if (Features.on("fakh_hide_agent_session_button")) setMeasuredDimension(0, 0);
        else super.onMeasure(width, height);
    }
}
