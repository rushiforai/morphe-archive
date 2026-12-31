/* Copyright 2026 Vetra contributors */
package app.hushgram.extension.instagram.direct;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import app.hushgram.extension.instagram.download.FeedDownloadButton;
import app.morphe.extension.instagram.patches.navigation.liquidglass.GlassButtonDrawable;

/** Hosts the history button beside the back action in Instagram's floating Compose chat header. */
final class FloatingChatHistoryButton {
    private FloatingChatHistoryButton() {
    }

    static ImageView place(View root, String tag, String[] icons, String description,
                           View.OnClickListener tap, View.OnAttachStateChangeListener keep) {
        View header = ChatPager.nearest(root, "direct_thread_header");
        int avatarId = MessagesLock.id(root.getContext(), "floating_header_avatar");
        View host = header == null || avatarId == 0 ? null : header.findViewById(avatarId);
        while (host != null && host.getParent() != header) {
            host = host.getParent() instanceof View ? (View) host.getParent() : null;
        }
        if (!(host instanceof FrameLayout frame)) return null;

        View existing = frame.findViewWithTag(tag);
        if (existing instanceof ImageView) return (ImageView) existing;

        Context context = frame.getContext();
        Drawable glyph = ChatPager.icon(context, icons);
        if (glyph == null) return null;

        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.round(44 * density);
        int padding = Math.round(10 * density);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.START);
        params.setMarginStart(Math.round(70 * density));
        params.topMargin = Math.round(8 * density);

        ImageView button = new ImageView(context);
        button.setImageDrawable(glyph);
        button.setImageTintList(ColorStateList.valueOf(FeedDownloadButton.iconColor(context)));
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        button.setBackground(GlassButtonDrawable.createStandalone(context, 44f));
        TypedValue ripple = new TypedValue();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)
                && ripple.resourceId != 0) {
            button.setForeground(context.getDrawable(ripple.resourceId));
        }
        button.setPadding(padding, padding, padding, padding);
        button.setContentDescription(description);
        button.setTag(tag);
        button.setOnClickListener(tap);
        button.addOnAttachStateChangeListener(keep);
        frame.addView(button, params);
        return button;
    }
}
