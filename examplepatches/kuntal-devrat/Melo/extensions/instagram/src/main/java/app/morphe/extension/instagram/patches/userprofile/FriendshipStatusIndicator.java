/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
*/


package app.morphe.extension.instagram.patches.userprofile;

import static app.morphe.extension.instagram.utils.IgStr.str;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Arrays;
import java.util.WeakHashMap;
import java.lang.reflect.Method;
import android.widget.TextView;
import android.view.View;
import android.view.ViewStub;
import android.content.Context;
import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.instagram.entity.UserFriendshipStatus;
import app.morphe.extension.instagram.entity.UserData;
import app.morphe.extension.instagram.entity.Entity;
import app.morphe.extension.instagram.entity.ProfileInfo;
import app.morphe.extension.instagram.entity.InstagramDialogBox;
import app.morphe.extension.instagram.constants.UI;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.ui.Dim;

import com.instagram.common.session.UserSession;

public class FriendshipStatusIndicator {

    private static final String STATUS_TAG = "piko_friendship_status_textview";
    private static final String BARRIER_TAG = "piko_friendship_status_barrier";
    private static final String CONSTRAINT_LAYOUT_CLASS = "androidx.constraintlayout.widget.ConstraintLayout";
    private static final String BARRIER_CLASS = "androidx.constraintlayout.widget.Barrier";
    private static final int CONSTRAINT_PARENT_ID = 0;
    private static final int CONSTRAINT_TOP = 3;
    private static final int CONSTRAINT_BOTTOM = 4;
    private static final int CONSTRAINT_START = 6;
    private static final int BARRIER_BOTTOM = 3;
    private static final Map<View, Integer> ORIGINAL_PADDING_BOTTOM = new WeakHashMap<>();

    // Patched at build time on IG 459+ where the restrict indicator parent is a ConstraintLayout.
    private static String getConstraintSetClassName() {
        return "className";
    }

    private static String getConstraintSetCloneMethodName() {
        return "methodName";
    }

    private static String getConstraintSetConnectMethodName() {
        return "methodName";
    }

    private static String getConstraintSetApplyMethodName() {
        return "methodName";
    }

    private static boolean isConstraintLayout(View view) {
        for (Class<?> cls = view.getClass(); cls != null; cls = cls.getSuperclass()) {
            if (CONSTRAINT_LAYOUT_CLASS.equals(cls.getName())) return true;
        }
        return false;
    }

    private static boolean isConstraintHelper(View view) {
        for (Class<?> cls = view.getClass(); cls != null; cls = cls.getSuperclass()) {
            try {
                cls.getDeclaredMethod("getReferencedIds");
                return true;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return false;
    }

    private static boolean isVerticalLinearLayout(ViewParent parent) {
        return parent instanceof LinearLayout
                && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL;
    }

    private static void ensureBottomPadding(ViewGroup viewGroup, boolean chipVisible) {
        Integer original = ORIGINAL_PADDING_BOTTOM.get(viewGroup);
        if (chipVisible) {
            if (original == null) {
                original = viewGroup.getPaddingBottom();
                ORIGINAL_PADDING_BOTTOM.put(viewGroup, original);
            }
            int target = original + Dim.dp6;
            if (viewGroup.getPaddingBottom() != target) {
                viewGroup.setPadding(
                        viewGroup.getPaddingLeft(),
                        viewGroup.getPaddingTop(),
                        viewGroup.getPaddingRight(),
                        target
                );
            }
        } else if (original != null) {
            if (viewGroup.getPaddingBottom() != original) {
                viewGroup.setPadding(
                        viewGroup.getPaddingLeft(),
                        viewGroup.getPaddingTop(),
                        viewGroup.getPaddingRight(),
                        original
                );
            }
            ORIGINAL_PADDING_BOTTOM.remove(viewGroup);
        }
    }

    private static int[] collectContentChildIds(ViewGroup viewGroup, View chip, View barrier) {
        int count = viewGroup.getChildCount();
        int[] tmp = new int[count];
        int n = 0;
        for (int i = 0; i < count; i++) {
            View child = viewGroup.getChildAt(i);
            if (child == null || child == chip || child == barrier) continue;
            int id = child.getId();
            if (id == View.NO_ID) continue;
            if (child instanceof ViewStub) continue;
            if (isConstraintHelper(child)) continue;
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            if (lp != null && lp.height == ViewGroup.LayoutParams.MATCH_PARENT) continue;
            tmp[n++] = id;
        }
        return Arrays.copyOf(tmp, n);
    }

    private static void refreshBarrierRefs(ViewGroup viewGroup, View chip, View barrier) {
        try {
            int[] wanted = collectContentChildIds(viewGroup, chip, barrier);
            Method getRefs = barrier.getClass().getMethod("getReferencedIds");
            int[] current = (int[]) getRefs.invoke(barrier);
            if (Arrays.equals(current, wanted)) return;
            Method setRefs = barrier.getClass().getMethod("setReferencedIds", int[].class);
            setRefs.invoke(barrier, (Object) wanted);
        } catch (Exception ex) {
            Logger.printException(() -> "Failed updating friendship indicator barrier refs", ex);
        }
    }

    private static View getOrCreateBottomBarrier(ViewGroup constraintLayout, View chip) throws Exception {
        View barrier = constraintLayout.findViewWithTag(BARRIER_TAG);
        if (barrier != null) {
            if (barrier.getId() == View.NO_ID) barrier.setId(View.generateViewId());
            refreshBarrierRefs(constraintLayout, chip, barrier);
            return barrier;
        }
        Class<?> barrierClass = Class.forName(BARRIER_CLASS);
        barrier = (View) barrierClass.getConstructor(Context.class)
                .newInstance(constraintLayout.getContext());
        barrier.setId(View.generateViewId());
        barrier.setTag(BARRIER_TAG);
        barrierClass.getMethod("setType", int.class).invoke(barrier, BARRIER_BOTTOM);
        barrierClass.getMethod("setAllowsGoneWidget", boolean.class).invoke(barrier, false);
        int[] refs = collectContentChildIds(constraintLayout, chip, barrier);
        barrierClass.getMethod("setReferencedIds", int[].class).invoke(barrier, (Object) refs);
        constraintLayout.addView(barrier, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return barrier;
    }

    private static boolean applyConstraintPlacement(ViewGroup constraintLayout, View chip) {
        String setClassName = getConstraintSetClassName();
        String cloneName = getConstraintSetCloneMethodName();
        String connectName = getConstraintSetConnectMethodName();
        String applyName = getConstraintSetApplyMethodName();
        if ("className".equals(setClassName) || "methodName".equals(cloneName)
                || "methodName".equals(connectName) || "methodName".equals(applyName)) {
            return false;
        }
        try {
            View barrier = getOrCreateBottomBarrier(constraintLayout, chip);
            Class<?> clClass = Class.forName(CONSTRAINT_LAYOUT_CLASS);
            Class<?> setClass = Class.forName(setClassName);
            Object set = setClass.getDeclaredConstructor().newInstance();
            setClass.getMethod(cloneName, clClass).invoke(set, constraintLayout);
            Method connect = setClass.getMethod(
                    connectName, int.class, int.class, int.class, int.class, int.class);
            int startMargin = constraintLayout.getPaddingLeft() == 0 ? Dim.dp16 : 0;
            connect.invoke(set, chip.getId(), CONSTRAINT_START,
                    CONSTRAINT_PARENT_ID, CONSTRAINT_START, startMargin);
            connect.invoke(set, chip.getId(), CONSTRAINT_TOP,
                    barrier.getId(), CONSTRAINT_BOTTOM, Dim.dp4);
            setClass.getMethod(applyName, clClass).invoke(set, constraintLayout);
            ensureBottomPadding(constraintLayout, true);
            // Re-collect after the enclosing profile bind finishes inflating any ViewStubs.
            constraintLayout.post(() -> refreshBarrierRefs(constraintLayout, chip, barrier));
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "Failed constraining friendship status chip", ex);
            return false;
        }
    }

    private static void friendshipStatusDialogBox(Context context, UserFriendshipStatus userFriendshipStatus) {
        InstagramDialogBox dialog = new InstagramDialogBox(context);

        dialog.setPositiveButton(str("piko_ok"), null);
        dialog.setTitle(str("piko_friendship_status"));
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        Map<String, Boolean> friendshipMap = userFriendshipStatus.getMappings();

        StringBuilder content = new StringBuilder();
        content.append("\n\n");
        for (Map.Entry<String, Boolean> entry : friendshipMap.entrySet()) {
            String tag = entry.getKey();
            Object sts = entry.getValue();
            if(sts!=null){
                tag = tag.replace("_"," ");
                content.append(tag+": "+sts.toString().toUpperCase()+"\n\n");
            }

        }
        // Removes last \n
        if(content.length()>2)  content.deleteCharAt(content.length() - 2);
        dialog.setMessage(content.toString());



        Dialog dlg = dialog.getDialog();
        dlg.show();
    }

    public static TextView createStatusTextView(
            Context context,
            UserFriendshipStatus userFriendshipStatus,
            String text,
            String indicatorColorHex,
            String indicatorIconDrawable
    ) {
        TextView friendshipStatusTextView = new TextView(context);
        friendshipStatusTextView.setId(View.generateViewId());
        bindStatusTextView(friendshipStatusTextView, userFriendshipStatus, text,
                indicatorColorHex, indicatorIconDrawable);
        return friendshipStatusTextView;
    }

    private static void bindStatusTextView(
            TextView friendshipStatusTextView,
            UserFriendshipStatus userFriendshipStatus,
            String text,
            String indicatorColorHex,
            String indicatorIconDrawable
    ) {
        Context context = friendshipStatusTextView.getContext();
        friendshipStatusTextView.setText(text);

        float indicatorTextSizeSp = 12;
        int indicatorTextSizePx = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                indicatorTextSizeSp,
                context.getResources().getDisplayMetrics()
        ));
        int primaryTextColor = UI.getThemedColour("igds_color_primary_text");
        friendshipStatusTextView.setTextColor(primaryTextColor);

        int indicatorColor = indicatorColorHex == null
                ? primaryTextColor
                : Color.parseColor(indicatorColorHex);
        Drawable statusIcon = ResourceUtils
                .getDrawable(indicatorIconDrawable)
                .mutate();
        statusIcon.setColorFilter(
                new PorterDuffColorFilter(indicatorColor, PorterDuff.Mode.SRC_ATOP)
        );
        statusIcon.setBounds(0, 0, indicatorTextSizePx, indicatorTextSizePx);

        friendshipStatusTextView.setCompoundDrawablePadding(Dim.dp4);
        friendshipStatusTextView.setCompoundDrawablesRelative(
                statusIcon,
                null,
                null,
                null
        );
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.TRANSPARENT);
        background.setStroke(
                Dim.dp2 / 2,
                Color.argb(
                        26,
                        Color.red(primaryTextColor),
                        Color.green(primaryTextColor),
                        Color.blue(primaryTextColor)
                )
        );
        background.setCornerRadius(Dim.dp20);
        friendshipStatusTextView.setBackground(background);
        friendshipStatusTextView.setGravity(Gravity.CENTER_VERTICAL);
        friendshipStatusTextView.setIncludeFontPadding(false);
        friendshipStatusTextView.setSingleLine(true);
        friendshipStatusTextView.setPadding(Dim.dp8, Dim.dp6, Dim.dp8, Dim.dp6);
        friendshipStatusTextView.setTextSize(
                TypedValue.COMPLEX_UNIT_SP,
                indicatorTextSizeSp
        );
        friendshipStatusTextView.setTypeface(Typeface.create(
                "sans-serif-medium",
                Typeface.NORMAL
        ));

        setStatusClickListener(friendshipStatusTextView, userFriendshipStatus);
        friendshipStatusTextView.setVisibility(View.VISIBLE);
    }

    // Split out so a recycled badge's listener can be refreshed for its new row without
    // rebuilding the whole view.
    public static void setStatusClickListener(View statusView, UserFriendshipStatus userFriendshipStatus) {
        statusView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                friendshipStatusDialogBox(v.getContext(), userFriendshipStatus);
            }
        });
    }

    private static TextView findExistingStatus(ViewGroup viewGroup) {
        TextView existing = viewGroup.findViewWithTag(STATUS_TAG);
        if (existing != null) return existing;
        ViewParent grandParent = viewGroup.getParent();
        if (isConstraintLayout(viewGroup) && isVerticalLinearLayout(grandParent)) {
            return ((ViewGroup) grandParent).findViewWithTag(STATUS_TAG);
        }
        return null;
    }

    private static void addFriendshipTextView(
            View internalBadgeTextView,
            UserFriendshipStatus userFriendshipStatus,
            String text,
            String indicatorColorHex,
            String indicatorIconDrawable
    ) throws Exception {
        if (internalBadgeTextView == null) return;

        ViewParent parent = internalBadgeTextView.getParent();
        if (parent instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) parent;
            boolean constraintParent = isConstraintLayout(viewGroup);

            TextView existingStatus = findExistingStatus(viewGroup);
            if (existingStatus != null) {
                if (existingStatus.getId() == View.NO_ID) {
                    existingStatus.setId(View.generateViewId());
                }
                bindStatusTextView(existingStatus, userFriendshipStatus, text,
                        indicatorColorHex, indicatorIconDrawable);
                if (constraintParent && existingStatus.getParent() == viewGroup) {
                    applyConstraintPlacement(viewGroup, existingStatus);
                }
                return;
            }

            TextView friendshipStatusTextView = createStatusTextView(
                    internalBadgeTextView.getContext(), userFriendshipStatus, text,
                    indicatorColorHex, indicatorIconDrawable);
            friendshipStatusTextView.setTag(STATUS_TAG);

            if (constraintParent) {
                ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                viewGroup.addView(friendshipStatusTextView, lp);
                if (applyConstraintPlacement(viewGroup, friendshipStatusTextView)) {
                    return;
                }
                // Fallback when ConstraintSet isn't available: place below the row if parent stacks vertically.
                viewGroup.removeView(friendshipStatusTextView);
                ViewParent grandParent = viewGroup.getParent();
                if (isVerticalLinearLayout(grandParent)) {
                    ViewGroup container = (ViewGroup) grandParent;
                    int rowIndex = container.indexOfChild(viewGroup);
                    int startMargin = viewGroup.getPaddingLeft() == 0 ? Dim.dp16 : 0;
                    LinearLayout.LayoutParams siblingLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    siblingLp.setMarginStart(startMargin);
                    siblingLp.topMargin = Dim.dp4;
                    siblingLp.bottomMargin = Dim.dp6;
                    container.addView(friendshipStatusTextView, rowIndex + 1, siblingLp);
                    return;
                }
                viewGroup.addView(friendshipStatusTextView, lp);
                return;
            }

            int targetIndex = viewGroup.indexOfChild(internalBadgeTextView);
            ViewGroup.MarginLayoutParams layoutParams = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            layoutParams.setMargins(0, Dim.dp4, 0, Dim.dp6);
            viewGroup.addView(friendshipStatusTextView, targetIndex + 1, layoutParams);
        }
    }

    public static void addFriendshipIndicator(Object profileInfoObject, Object badgeObject){
        try {
            Entity entity = new Entity(badgeObject);
            TextView badgeView = (TextView) entity.getMethod("getView");
            if (badgeView == null) return;

            ViewParent parent = badgeView.getParent();
            if (parent instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) parent;
                View existingStatus = findExistingStatus(viewGroup);
                // A reused profile may now be unknown, self, or disabled.
                if (existingStatus != null) {
                    existingStatus.setVisibility(View.GONE);
                    if (isConstraintLayout(viewGroup) && existingStatus.getParent() == viewGroup) {
                        ensureBottomPadding(viewGroup, false);
                    }
                }
            }

            if(Pref.followBackIndicator() && SettingsStatus.followBackIndicator) {
                ProfileInfo profileInfo = new ProfileInfo(profileInfoObject);
                Boolean isSelfProfile = profileInfo.isSelfProfile();

                // If the logged in profile, then no need to display the badge.
                if (isSelfProfile) return;

                UserData viewingUserData = profileInfo.getUserData();
                UserFriendshipStatus userFriendshipStatus = viewingUserData.getUserFriendshipStatus();
                Map<String, Boolean> friendshipMap = userFriendshipStatus.getMappings();
                Boolean followed_by = friendshipMap.get("followed_by");
                if (followed_by == null) return;
                boolean following = Boolean.TRUE.equals(friendshipMap.get("following"));

                String indicatorText;
                String indicatorIconDrawable;
                String indicatorColorHex;
                boolean useStatusColor = Pref.followBackColorIndicator();
                if (followed_by && following) {
                    indicatorText = str("piko_fbi_following_each_other");
                    indicatorIconDrawable = "instagram_user_following_outline_24";
                    indicatorColorHex = useStatusColor ? "#3389DF" : null;
                } else if (followed_by) {
                    indicatorText = str("piko_fbi_follows_you");
                    indicatorIconDrawable = "instagram_user_follow_outline_24";
                    indicatorColorHex = useStatusColor ? "#3CC176" : null;
                } else {
                    indicatorText = str("piko_fbi_doesnt_follows_you");
                    indicatorIconDrawable = UI.DRAWABLE_USER_UNFOLLOW_ICON;
                    indicatorColorHex = useStatusColor ? "#EB4941" : null;
                }

                addFriendshipTextView(
                        badgeView,
                        userFriendshipStatus,
                        indicatorText,
                        indicatorColorHex,
                        indicatorIconDrawable
                );

            }
        } catch (Exception ex) {
            Logger.printException(() -> "Failed follow back indicator", ex);
        }
    }
}

