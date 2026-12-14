// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.embedcommentimages;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * The text of an image, GIF or video post, under its media in the media viewer and in the Slide Show View. The media
 * takes the height the text leaves it, so a text with images would push it off the screen. The text and its images go
 * in a scroll that takes at most a part of the height, and the media keeps the rest.
 */
final class PostMediaText {
    private static final String ID = "baconreader_patches_post_media_text";

    /** The share of the media's column the text and its images take at most. */
    private static final int MAX_SHARE = 3;

    private PostMediaText() {
    }

    /**
     * Puts the text in a capped scroll, in a vertical column where its images go. "Fix slide show" already puts the
     * Slide Show View's text in a scroll: that one is capped.
     */
    static void makeScrollable(TextView text) {
        if (!(text.getParent() instanceof ViewGroup)) return;
        ViewGroup current = (ViewGroup) text.getParent();
        if (current.getParent() instanceof CappedFrame) return;
        ScrollView scroll = current.getParent() instanceof ScrollView && current instanceof LinearLayout
                ? (ScrollView) current.getParent()
                : wrapInScroll(text);
        if (scroll == null || !(scroll.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) scroll.getParent();
        int index = parent.indexOfChild(scroll);
        ViewGroup.LayoutParams params = scroll.getLayoutParams();
        parent.removeViewAt(index);

        CappedFrame frame = new CappedFrame(text.getContext());
        frame.setId(EmbedCommentImagesPatch.resourceId(ID));
        frame.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(frame, index, params);
    }

    /** Wraps the text in a column in a scroll, at its place, and returns the scroll. */
    private static ScrollView wrapInScroll(TextView text) {
        ViewParent textParent = text.getParent();
        if (!(textParent instanceof ViewGroup)) return null;
        ViewGroup parent = (ViewGroup) textParent;
        int index = parent.indexOfChild(text);
        ViewGroup.LayoutParams params = text.getLayoutParams();
        parent.removeViewAt(index);

        Context context = text.getContext();
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            textParams.setMargins(margins.leftMargin, margins.topMargin, margins.rightMargin, margins.bottomMargin);
        }
        column.addView(text, textParams);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(column, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ViewGroup.LayoutParams scrollParams;
        if (params instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams linear = new LinearLayout.LayoutParams(
                    params.width, ViewGroup.LayoutParams.WRAP_CONTENT);
            linear.weight = ((LinearLayout.LayoutParams) params).weight;
            scrollParams = linear;
        } else {
            scrollParams = new ViewGroup.LayoutParams(params.width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        parent.addView(scroll, index, scrollParams);
        return scroll;
    }

    /** At most {@link #MAX_SHARE} of the height its parent offers it. */
    private static final class CappedFrame extends FrameLayout {
        CappedFrame(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int mode = View.MeasureSpec.getMode(heightMeasureSpec);
            int size = View.MeasureSpec.getSize(heightMeasureSpec);
            int capped = mode == View.MeasureSpec.UNSPECIFIED || size <= 0
                    ? heightMeasureSpec
                    : View.MeasureSpec.makeMeasureSpec(size / MAX_SHARE, View.MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, capped);
        }
    }
}
