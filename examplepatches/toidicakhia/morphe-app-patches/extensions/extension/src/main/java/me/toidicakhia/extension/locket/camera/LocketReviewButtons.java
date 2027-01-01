/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketIcons;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** The Edit button beside Save on the review screen, and the menu of photo tools it opens. */
final class LocketReviewButtons {

    static final int POSITION_CROP = 0;
    static final int POSITION_STICKER = 1;

    private static final String TAG = "LocketReviewButtons";
    private static final String BUTTON_TAG = "locket_review_edit_button";
    /** Same grey as Locket's Save icon. */
    private static final int ICON_COLOR = 0xFFB8B8B8;
    /** Leaves Locket's Save button its own 48dp at the end of the header. */
    private static final int MARGIN_END_DP = 63;

    private LocketReviewButtons() {}

    /** Shows or hides one tool. Main thread only. */
    static void sync(Activity activity, int position, boolean enabled, String labelId, Runnable onTap) {
        try {
            if (!LocketUiKit.isActivityAlive(activity)) {
                return;
            }
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) {
                return;
            }
            EditButton button = content.findViewWithTag(BUTTON_TAG);
            boolean show = enabled && LocketCaptureBridge.currentPhoto() != null;
            if (show == (button != null && button.tools[position] != null)) {
                return;
            }
            if (button == null) {
                button = new EditButton(activity);
                content.addView(button);
            }
            button.closeMenu();
            button.tools[position] = show ? new Tool(labelId, onTap) : null;
            if (button.tools[POSITION_CROP] == null && button.tools[POSITION_STICKER] == null) {
                content.removeView(button);
            }
        } catch (RuntimeException error) {
            LocketLogger.w(TAG, "Could not update " + labelId, error);
        }
    }

    /**
     * Distance from the top of the photo up to the middle of Locket's header. On short screens Locket
     * shrinks the photo and moves the header closer to it.
     */
    static int headerAbovePhotoDp(int photoWidth, int screenWidth) {
        return photoWidth < screenWidth ? 32 : 56;
    }

    static int headerBelowStatusBarDp(int width, int height) {
        return height < 1.8f * width ? 23 : 36;
    }

    private static final class Tool {
        final String labelId;
        final Runnable onTap;

        Tool(String labelId, Runnable onTap) {
            this.labelId = labelId;
            this.onTap = onTap;
        }
    }

    private static final class EditButton extends ImageView {
        final Tool[] tools = new Tool[2];
        private final ViewTreeObserver.OnGlobalLayoutListener follow = this::placeInHeader;
        private PopupWindow menu;

        EditButton(Activity activity) {
            super(activity);
            setTag(BUTTON_TAG);
            setVisibility(INVISIBLE);
            setScaleType(ScaleType.FIT_CENTER);
            setImageDrawable(LocketIcons.create("ic_edit", getResources().getDisplayMetrics().density, ICON_COLOR));
            setContentDescription(LocketStrings.t("locket.edit"));
            LocketUiKit.setButtonRole(this);
            int size = LocketUiKit.dp(activity, LocketUiKit.TOUCH_TARGET_DP);
            int pad = LocketUiKit.dp(activity, 10);
            setPadding(pad, pad, pad, pad);
            setBackground(LocketUiKit.createInsetTouchTarget(null, size, size));
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.END);
            params.setMarginEnd(LocketUiKit.dp(activity, MARGIN_END_DP));
            setLayoutParams(params);
            setOnClickListener(view -> onTap());
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnGlobalLayoutListener(follow);
        }

        @Override
        protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnGlobalLayoutListener(follow);
            closeMenu();
            super.onDetachedFromWindow();
        }

        void closeMenu() {
            if (menu != null) {
                menu.dismiss();
                menu = null;
            }
        }

        private void onTap() {
            Tool crop = tools[POSITION_CROP];
            Tool sticker = tools[POSITION_STICKER];
            if (crop != null && sticker != null) {
                openMenu();
            } else if (crop != null) {
                crop.onTap.run();
            } else if (sticker != null) {
                sticker.onTap.run();
            }
        }

        private void openMenu() {
            closeMenu();
            LinearLayout list = new LinearLayout(getContext());
            list.setOrientation(LinearLayout.VERTICAL);
            int pad = LocketUiKit.dp(getContext(), 8);
            list.setPadding(0, pad, 0, pad);
            list.setBackground(LocketUiKit.roundedRect(LocketUiKit.COLOR_SURFACE, LocketUiKit.dp(getContext(), 16),
                    LocketUiKit.dp(getContext(), 1), LocketUiKit.COLOR_STROKE));
            for (Tool tool : tools) {
                list.addView(createRow(tool));
            }
            // PopupWindow can only line up its end edge with the button when it knows its width.
            list.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED);
            menu = new PopupWindow(list, list.getMeasuredWidth(), ViewGroup.LayoutParams.WRAP_CONTENT, true);
            menu.setOutsideTouchable(true);
            menu.showAsDropDown(this, 0, 0, Gravity.END);
        }

        private TextView createRow(Tool tool) {
            TextView row = new TextView(getContext());
            row.setText(LocketStrings.t(tool.labelId));
            row.setTextSize(15f);
            row.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
            row.setTypeface(LocketFonts.brandBold(getContext()));
            row.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            row.setSingleLine(true);
            row.setMinimumHeight(LocketUiKit.dp(getContext(), LocketUiKit.TOUCH_TARGET_DP));
            row.setMinimumWidth(LocketUiKit.dp(getContext(), 160));
            int side = LocketUiKit.dp(getContext(), 20);
            row.setPadding(side, 0, side, 0);
            row.setBackground(LocketUiKit.rippleBackground(null, 0, LocketUiKit.COLOR_RIPPLE));
            LocketUiKit.setButtonRole(row);
            row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setOnClickListener(view -> {
                closeMenu();
                tool.onTap.run();
            });
            return row;
        }

        /** The camera preview stays laid out right behind the photo, so its bounds are the photo's. */
        private void placeInHeader() {
            if (!(getParent() instanceof View)) {
                return;
            }
            View content = (View) getParent();
            Rect photo = LocketCameraControls.findNamedPreviewRect(content, this);
            Rect bounds = new Rect();
            if (!content.getGlobalVisibleRect(bounds)) {
                return;
            }
            int center;
            if (photo != null) {
                center = photo.top - LocketUiKit.dp(getContext(), headerAbovePhotoDp(photo.width(), bounds.width()));
            } else {
                // A restored review can render its draft before the live camera preview is mounted.
                Activity activity = (Activity) getContext();
                View window = content.getRootView();
                center = LocketPhotoEditor.topInset(activity) + LocketUiKit.dp(activity,
                        headerBelowStatusBarDp(window.getWidth(), window.getHeight()));
            }
            setTranslationY(center - bounds.top - getHeight() / 2f);
            setVisibility(VISIBLE);
        }
    }
}
