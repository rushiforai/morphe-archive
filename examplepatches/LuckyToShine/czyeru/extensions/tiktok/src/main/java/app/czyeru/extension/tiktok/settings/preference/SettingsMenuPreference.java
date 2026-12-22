/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.czyeru.extension.tiktok.settings.preference;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.preference.Preference;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

@SuppressWarnings("deprecation")
public final class SettingsMenuPreference extends Preference {
    /** Glyphs after the Material Symbols of the same name, drawn as outlines. */
    public enum Icon {
        FEED, // dynamic_feed
        ARTICLE,
        IOS_SHARE,
        PALETTE,
        SHIELD,
        TUNE,
        FILTER, // filter_alt
        TABS, // tab
        PLAY, // play_circle
        SWIPE,
        COMMENTS, // chat_bubble
        TRANSLATE,
        BOOKMARKS,
        SEARCH,
        DOWNLOADS, // download
        SHARE,
        CONTRAST,
        WEB_ASSET_OFF,
        NOTIFICATIONS,
        REGION, // public
        LAB, // science
        BUG // bug_report
    }

    private static final int ACCESSORY_TAG = 0x4D4D454E;
    private final int activeCount;

    public SettingsMenuPreference(
            Context context,
            String title,
            String summary,
            Icon icon,
            int activeCount,
            OnPreferenceClickListener listener
    ) {
        super(context);
        this.activeCount = activeCount;
        setTitle(title);
        setSummary(summary);
        if (icon != null) setIcon(new MenuIconDrawable(icon));
        setOnPreferenceClickListener(listener);
    }

    @Override
    // The view is built in code; super would inflate the stock layout only to discard it.
    @SuppressLint("MissingSuperCall")
    protected View onCreateView(ViewGroup parent) {
        Context context = getContext();
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        // TikTok's TuxTextCell: 16dp inset, 16dp above and below the text, 20dp leading icon.
        row.setMinimumHeight(SettingsUi.dp(context, 56));
        row.setPadding(
                SettingsUi.dp(context, 16),
                SettingsUi.dp(context, 16),
                SettingsUi.dp(context, 16),
                SettingsUi.dp(context, 16)
        );

        FrameLayout iconFrame = new FrameLayout(context);
        iconFrame.setId(android.R.id.icon_frame);
        ImageView icon = new ImageView(context);
        icon.setId(android.R.id.icon);
        iconFrame.addView(icon, new FrameLayout.LayoutParams(
                SettingsUi.dp(context, 20),
                SettingsUi.dp(context, 20),
                Gravity.CENTER
        ));
        row.addView(iconFrame, new LinearLayout.LayoutParams(
                SettingsUi.dp(context, 20),
                SettingsUi.dp(context, 20)
        ));

        LinearLayout labels = new LinearLayout(context);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        labels.setOrientation(LinearLayout.VERTICAL);

        TextView title = SettingsUi.text(context, "", 16, SettingsUi.textPrimary(), 1);
        title.setId(android.R.id.title);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView summary = SettingsUi.text(context, "", 13, SettingsUi.textSecondary(), 0);
        summary.setId(android.R.id.summary);
        summary.setSingleLine(true);
        summary.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(-1, -2);
        summaryParams.topMargin = SettingsUi.dp(context, 6);
        labels.addView(summary, summaryParams);

        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1);
        labelParams.leftMargin = SettingsUi.dp(context, 8);
        labelParams.rightMargin = SettingsUi.dp(context, 10);
        row.addView(labels, labelParams);

        LinearLayout widget = new LinearLayout(context);
        widget.setId(android.R.id.widget_frame);
        widget.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        row.addView(widget, new LinearLayout.LayoutParams(-2, -1));
        return row;
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        SettingsUi.styleTitleAndSummary(view);
        view.setMinimumHeight(SettingsUi.dp(getContext(), 56));
        styleText(view);
        styleIcon(view);
        addAccessory(view);
    }

    private void styleText(View view) {
        TextView title = view.findViewById(android.R.id.title);
        if (title != null) {
            title.setTextSize(16);
            title.setTypeface(SettingsUi.hostFont(getContext(), "Medium"));
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
        }

        TextView summary = view.findViewById(android.R.id.summary);
        if (summary != null) {
            summary.setTextSize(13);
            summary.setSingleLine(true);
            summary.setEllipsize(TextUtils.TruncateAt.END);
        }
    }

    private void styleIcon(View view) {
        ImageView icon = view.findViewById(android.R.id.icon);
        if (icon == null) {
            return;
        }
        int size = SettingsUi.dp(getContext(), 20);
        ViewGroup.LayoutParams params = icon.getLayoutParams();
        params.width = size;
        params.height = size;
        if (params instanceof FrameLayout.LayoutParams) {
            ((FrameLayout.LayoutParams) params).gravity = Gravity.CENTER;
        }
        icon.setLayoutParams(params);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
    }

    private void addAccessory(View view) {
        View widget = view.findViewById(android.R.id.widget_frame);
        if (!(widget instanceof ViewGroup)) {
            return;
        }

        ViewGroup frame = (ViewGroup) widget;
        frame.setVisibility(View.VISIBLE);
        View previous = frame.findViewWithTag(ACCESSORY_TAG);
        if (previous != null) {
            frame.removeView(previous);
        }

        LinearLayout accessory = new LinearLayout(getContext());
        accessory.setTag(ACCESSORY_TAG);
        accessory.setGravity(Gravity.CENTER_VERTICAL);
        accessory.setOrientation(LinearLayout.HORIZONTAL);

        if (activeCount > 0) {
            TextView badge = SettingsUi.text(
                    getContext(),
                    activeCount + " on",
                    11.5f,
                    SettingsUi.accent(),
                    1
            );
            badge.setGravity(Gravity.CENTER);
            badge.setPadding(
                    SettingsUi.dp(getContext(), 9),
                    SettingsUi.dp(getContext(), 3),
                    SettingsUi.dp(getContext(), 9),
                    SettingsUi.dp(getContext(), 3)
            );
            badge.setBackground(new BadgeDrawable());
            accessory.addView(badge);
        }

        ImageView chevron = new ImageView(getContext());
        chevron.setImageDrawable(new ChevronDrawable());
        LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(
                SettingsUi.dp(getContext(), 18),
                SettingsUi.dp(getContext(), 18)
        );
        chevronParams.leftMargin = SettingsUi.dp(getContext(), activeCount > 0 ? 9 : 0);
        accessory.addView(chevron, chevronParams);
        frame.addView(accessory);
    }

    private static final class BadgeDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        BadgeDrawable() {
            paint.setColor((SettingsUi.ACCENT & 0x00FFFFFF) | ((SettingsUi.isDarkMode() ? 38 : 24) << 24));
        }

        @Override
        public void draw(Canvas canvas) {
            RectF bounds = new RectF(getBounds());
            canvas.drawRoundRect(bounds, bounds.height() / 2f, bounds.height() / 2f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static final class ChevronDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        ChevronDrawable() {
            // TikTok tints its disclosure chevron with the secondary text colour.
            paint.setColor(SettingsUi.textSecondary());
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            float centerX = getBounds().exactCenterX();
            float centerY = getBounds().exactCenterY();
            float offset = Math.min(getBounds().width(), getBounds().height()) * 0.22f;
            paint.setStrokeWidth(Math.min(getBounds().width(), getBounds().height()) / 12f);
            canvas.drawLine(centerX - offset, centerY - offset, centerX + offset, centerY, paint);
            canvas.drawLine(centerX + offset, centerY, centerX - offset, centerY + offset, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * The menu glyphs in the way TikTok draws its own settings icons: an outline on a 24 unit grid
     * with a 2 unit stroke, round caps and joins, in the primary text colour, with no tile behind.
     */
    private static final class MenuIconDrawable extends Drawable {
        private final Icon icon;
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final Path solid = new Path();
        private final RectF oval = new RectF();

        MenuIconDrawable(Icon icon) {
            this.icon = icon;
            fill.setColor(SettingsUi.textPrimary());
            fill.setStyle(Paint.Style.FILL);
            line.setColor(SettingsUi.textPrimary());
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeWidth(2f);
            line.setStrokeCap(Paint.Cap.ROUND);
            line.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            RectF bounds = new RectF(getBounds());
            float scale = Math.min(bounds.width(), bounds.height()) / 24f;
            int save = canvas.save();
            canvas.translate(bounds.centerX() - 12f * scale, bounds.centerY() - 12f * scale);
            canvas.scale(scale, scale);
            path.reset();
            solid.reset();

            switch (icon) {
                case FEED:
                    path.addRoundRect(new RectF(9f, 9f, 21f, 21f), 2f, 2f, Path.Direction.CW);
                    path.moveTo(6f, 18f);
                    path.lineTo(6f, 6f);
                    path.lineTo(18f, 6f);
                    path.moveTo(3f, 15f);
                    path.lineTo(3f, 3f);
                    path.lineTo(15f, 3f);
                    break;
                case ARTICLE:
                    path.addRoundRect(new RectF(4f, 4f, 20f, 20f), 2.5f, 2.5f, Path.Direction.CW);
                    path.moveTo(8f, 9f);
                    path.lineTo(16f, 9f);
                    path.moveTo(8f, 12.5f);
                    path.lineTo(16f, 12.5f);
                    path.moveTo(8f, 16f);
                    path.lineTo(13f, 16f);
                    break;
                case IOS_SHARE:
                    path.moveTo(9f, 9f);
                    path.lineTo(7f, 9f);
                    path.quadTo(5f, 9f, 5f, 11f);
                    path.lineTo(5f, 19f);
                    path.quadTo(5f, 21f, 7f, 21f);
                    path.lineTo(17f, 21f);
                    path.quadTo(19f, 21f, 19f, 19f);
                    path.lineTo(19f, 11f);
                    path.quadTo(19f, 9f, 17f, 9f);
                    path.lineTo(15f, 9f);
                    path.moveTo(12f, 3f);
                    path.lineTo(12f, 14f);
                    path.moveTo(8.5f, 6.5f);
                    path.lineTo(12f, 3f);
                    path.lineTo(15.5f, 6.5f);
                    break;
                case PALETTE:
                    path.moveTo(12f, 3f);
                    path.quadTo(3f, 3f, 3f, 12f);
                    path.quadTo(3f, 21f, 12f, 21f);
                    path.quadTo(14f, 21f, 14f, 19f);
                    path.quadTo(14f, 16f, 17f, 16f);
                    path.lineTo(18f, 16f);
                    path.quadTo(21f, 16f, 21f, 12f);
                    path.quadTo(21f, 3f, 12f, 3f);
                    path.close();
                    solid.addCircle(7.5f, 11.5f, 1.4f, Path.Direction.CW);
                    solid.addCircle(10f, 7.5f, 1.4f, Path.Direction.CW);
                    solid.addCircle(14.5f, 7.5f, 1.4f, Path.Direction.CW);
                    solid.addCircle(17f, 11.5f, 1.4f, Path.Direction.CW);
                    break;
                case SHIELD:
                    path.moveTo(12f, 3f);
                    path.lineTo(19f, 6f);
                    path.lineTo(19f, 11f);
                    path.quadTo(19f, 17.5f, 12f, 21f);
                    path.quadTo(5f, 17.5f, 5f, 11f);
                    path.lineTo(5f, 6f);
                    path.close();
                    break;
                case TUNE:
                    tuneRow(6f, 15f);
                    tuneRow(12f, 9f);
                    tuneRow(18f, 13f);
                    break;
                case PLAY:
                    path.addCircle(12f, 12f, 9f, Path.Direction.CW);
                    path.moveTo(10f, 8.5f);
                    path.lineTo(15.5f, 12f);
                    path.lineTo(10f, 15.5f);
                    path.close();
                    break;
                case SWIPE:
                    path.moveTo(4f, 5f);
                    path.lineTo(20f, 5f);
                    path.moveTo(7f, 2.5f);
                    path.lineTo(4f, 5f);
                    path.lineTo(7f, 7.5f);
                    path.moveTo(17f, 2.5f);
                    path.lineTo(20f, 5f);
                    path.lineTo(17f, 7.5f);
                    path.moveTo(9f, 21f);
                    path.lineTo(9f, 12f);
                    path.quadTo(9f, 10.5f, 10.5f, 10.5f);
                    path.quadTo(12f, 10.5f, 12f, 12f);
                    path.lineTo(12f, 15.5f);
                    path.lineTo(16f, 16.2f);
                    path.quadTo(18f, 16.6f, 17.7f, 18.5f);
                    path.lineTo(17.3f, 21f);
                    break;
                case TRANSLATE:
                    path.moveTo(3f, 6f);
                    path.lineTo(13f, 6f);
                    path.moveTo(8f, 3.5f);
                    path.lineTo(8f, 6f);
                    path.moveTo(11f, 6f);
                    path.quadTo(9.5f, 12f, 4f, 15f);
                    path.moveTo(6.5f, 9f);
                    path.quadTo(8.5f, 12.5f, 12f, 14f);
                    path.moveTo(12.5f, 21f);
                    path.lineTo(16.5f, 11f);
                    path.lineTo(20.5f, 21f);
                    path.moveTo(14f, 17.5f);
                    path.lineTo(19f, 17.5f);
                    break;
                case BOOKMARKS:
                    path.moveTo(5f, 8f);
                    path.lineTo(5f, 21f);
                    path.lineTo(10.5f, 17.5f);
                    path.lineTo(16f, 21f);
                    path.lineTo(16f, 8f);
                    path.quadTo(16f, 6f, 14f, 6f);
                    path.lineTo(7f, 6f);
                    path.quadTo(5f, 6f, 5f, 8f);
                    path.close();
                    path.moveTo(9f, 3f);
                    path.lineTo(17f, 3f);
                    path.quadTo(19f, 3f, 19f, 5f);
                    path.lineTo(19f, 17f);
                    break;
                case SEARCH:
                    path.addCircle(10.5f, 10.5f, 6.5f, Path.Direction.CW);
                    path.moveTo(15.2f, 15.2f);
                    path.lineTo(20.5f, 20.5f);
                    break;
                case CONTRAST:
                    path.addCircle(12f, 12f, 9f, Path.Direction.CW);
                    oval.set(3f, 3f, 21f, 21f);
                    solid.arcTo(oval, -90f, 180f);
                    solid.close();
                    break;
                case WEB_ASSET_OFF:
                    path.addRoundRect(new RectF(3f, 5f, 21f, 19f), 2.5f, 2.5f, Path.Direction.CW);
                    path.moveTo(3f, 9f);
                    path.lineTo(21f, 9f);
                    path.moveTo(3f, 3f);
                    path.lineTo(21f, 21f);
                    break;
                case NOTIFICATIONS:
                    path.moveTo(6f, 17f);
                    path.lineTo(6f, 11f);
                    path.quadTo(6f, 5f, 12f, 5f);
                    path.quadTo(18f, 5f, 18f, 11f);
                    path.lineTo(18f, 17f);
                    path.moveTo(4f, 17f);
                    path.lineTo(20f, 17f);
                    path.moveTo(10f, 20.5f);
                    path.lineTo(14f, 20.5f);
                    path.moveTo(12f, 3f);
                    path.lineTo(12f, 5f);
                    break;
                case BUG:
                    oval.set(8f, 8f, 16f, 20f);
                    path.addOval(oval, Path.Direction.CW);
                    path.moveTo(9.5f, 8.5f);
                    path.quadTo(12f, 4.5f, 14.5f, 8.5f);
                    path.moveTo(12f, 11f);
                    path.lineTo(12f, 19f);
                    path.moveTo(8f, 13f);
                    path.lineTo(4f, 13f);
                    path.moveTo(16f, 13f);
                    path.lineTo(20f, 13f);
                    path.moveTo(8.4f, 17f);
                    path.lineTo(4.5f, 19f);
                    path.moveTo(15.6f, 17f);
                    path.lineTo(19.5f, 19f);
                    path.moveTo(8.7f, 9.8f);
                    path.lineTo(5f, 7.5f);
                    path.moveTo(15.3f, 9.8f);
                    path.lineTo(19f, 7.5f);
                    break;
                case FILTER:
                    path.moveTo(4f, 5f);
                    path.lineTo(20f, 5f);
                    path.lineTo(14f, 12.5f);
                    path.lineTo(14f, 18f);
                    path.lineTo(10f, 20f);
                    path.lineTo(10f, 12.5f);
                    path.close();
                    break;
                case TABS:
                    path.addRoundRect(new RectF(3f, 5f, 21f, 19f), 2.5f, 2.5f, Path.Direction.CW);
                    path.moveTo(3f, 9.5f);
                    path.lineTo(21f, 9.5f);
                    path.moveTo(10f, 5f);
                    path.lineTo(10f, 9.5f);
                    break;
                case COMMENTS:
                    path.moveTo(7.5f, 17f);
                    path.lineTo(6f, 17f);
                    path.quadTo(3f, 17f, 3f, 14f);
                    path.lineTo(3f, 7f);
                    path.quadTo(3f, 4f, 6f, 4f);
                    path.lineTo(18f, 4f);
                    path.quadTo(21f, 4f, 21f, 7f);
                    path.lineTo(21f, 14f);
                    path.quadTo(21f, 17f, 18f, 17f);
                    path.lineTo(12.5f, 17f);
                    path.lineTo(7.5f, 20.5f);
                    path.close();
                    break;
                case DOWNLOADS:
                    path.moveTo(12f, 4f);
                    path.lineTo(12f, 15f);
                    path.moveTo(7f, 10f);
                    path.lineTo(12f, 15f);
                    path.lineTo(17f, 10f);
                    path.moveTo(5f, 20f);
                    path.lineTo(19f, 20f);
                    break;
                case REGION:
                    path.addCircle(12f, 12f, 9f, Path.Direction.CW);
                    path.moveTo(3f, 12f);
                    path.lineTo(21f, 12f);
                    oval.set(8f, 3f, 16f, 21f);
                    path.addOval(oval, Path.Direction.CW);
                    break;
                case LAB:
                    path.moveTo(8.5f, 3f);
                    path.lineTo(15.5f, 3f);
                    path.moveTo(10f, 3f);
                    path.lineTo(10f, 9.5f);
                    path.lineTo(4.8f, 18.2f);
                    path.quadTo(3.9f, 20.5f, 6.5f, 20.5f);
                    path.lineTo(17.5f, 20.5f);
                    path.quadTo(20.1f, 20.5f, 19.2f, 18.2f);
                    path.lineTo(14f, 9.5f);
                    path.lineTo(14f, 3f);
                    path.moveTo(7f, 15f);
                    path.lineTo(17f, 15f);
                    break;
                case SHARE:
                    path.addCircle(6f, 12f, 2.5f, Path.Direction.CW);
                    path.addCircle(18f, 5.5f, 2.5f, Path.Direction.CW);
                    path.addCircle(18f, 18.5f, 2.5f, Path.Direction.CW);
                    path.moveTo(8.2f, 10.8f);
                    path.lineTo(15.8f, 6.7f);
                    path.moveTo(8.2f, 13.2f);
                    path.lineTo(15.8f, 17.3f);
                    break;
            }
            canvas.drawPath(path, line);
            canvas.drawPath(solid, fill);
            canvas.restoreToCount(save);
        }

        private void tuneRow(float y, float tickX) {
            path.moveTo(3f, y);
            path.lineTo(21f, y);
            path.moveTo(tickX, y - 2.5f);
            path.lineTo(tickX, y + 2.5f);
        }

        @Override
        public void setAlpha(int alpha) {
            line.setAlpha(alpha);
            fill.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            line.setColorFilter(colorFilter);
            fill.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public int getIntrinsicWidth() {
            return 24;
        }

        @Override
        public int getIntrinsicHeight() {
            return 24;
        }
    }
}
