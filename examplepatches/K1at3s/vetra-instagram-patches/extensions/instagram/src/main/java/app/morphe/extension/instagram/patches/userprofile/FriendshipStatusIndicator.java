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
import android.widget.TextView;
import android.view.View;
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
import android.view.ViewTreeObserver;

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
                content.append(tag+": "+sts.toString().toUpperCase(java.util.Locale.ROOT)+"\n\n");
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

            TextView existingStatus = viewGroup.findViewWithTag(STATUS_TAG);
            if (existingStatus != null) {
                bindStatusTextView(existingStatus, userFriendshipStatus, text,
                        indicatorColorHex, indicatorIconDrawable);
                return;
            }

            TextView friendshipStatusTextView = createStatusTextView(
                    internalBadgeTextView.getContext(), userFriendshipStatus, text,
                    indicatorColorHex, indicatorIconDrawable);
            friendshipStatusTextView.setTag(STATUS_TAG);
            // The profile header is a ConstraintLayout: every child needs an id or binding crashes.
            friendshipStatusTextView.setId(View.generateViewId());

            int targetIndex = viewGroup.indexOfChild(internalBadgeTextView);
            ViewGroup.MarginLayoutParams layoutParams = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            layoutParams.setMargins(0, Dim.dp4, 0, Dim.dp6);
            viewGroup.addView(friendshipStatusTextView, targetIndex + 1, layoutParams);
            keepBelowAnchor(friendshipStatusTextView, internalBadgeTextView);
        }
    }

    /**
     * The header is a ConstraintLayout and this view has no constraints, so it would sit at the top
     * left, over the profile photo. Translation is applied on top of the layout position, so the
     * view is moved under its anchor here and the layout pass does not undo it.
     */
    private static void keepBelowAnchor(View status, View anchor) {
        // Runs before every frame, so the position is applied even when no layout pass reports a change.
        // The window outlives the profile, so the listener goes when the badge leaves the screen: every
        // profile opened would otherwise stay in memory and be laid out again on each frame.
        ViewTreeObserver.OnPreDrawListener place = () -> {
            ViewParent root = status.getParent();
            if (root instanceof View) {
                // The badge is hidden on some profiles, so fall back to the profile photo frame.
                View target = anchor.getVisibility() == View.VISIBLE && anchor.getHeight() > 0
                        ? anchor
                        : findProfilePhoto((View) root);
                if (target != null) {
                    int[] pos = positionInAncestor(target, (View) root);
                    if (pos != null) {
                        int gap = Dim.dp6;
                        // Centered under the photo (story ring included), clear of the ring. One too
                        // wide for that lines up with the bio text instead.
                        int left = pos[0] + (target.getWidth() - status.getWidth()) / 2;
                        left = Math.max(Dim.dp16, left);
                        status.setTranslationX(left - status.getLeft());
                        status.setTranslationY(pos[1] + target.getHeight() + gap - status.getTop());
                        // Push the rows under the photo down so the indicator does not cover the bio.
                        // The buttons and tabs sit outside the header container, so shift from the screen root.
                        View header = findAncestorView((View) root, "coordinator_root_layout");
                        if (header == null) header = findView((View) root, "profile_header_container");
                        if (header == null) header = (View) root;
                        int[] headerPos = positionInAncestor(target, header);
                        if (headerPos != null && header instanceof ViewGroup) {
                            int fromY = headerPos[1] + target.getHeight();
                            int statusBottom = fromY + gap + status.getHeight();
                            int minTop = minTopBelow((ViewGroup) header, status, header, fromY);
                            // Only as far as needed to clear the indicator, so no empty band is left.
                            int dy = minTop == Integer.MAX_VALUE ? 0
                                    : Math.max(0, statusBottom + Dim.dp8 - minTop);
                            // Hidden on this profile: the rows go back to where Instagram put them.
                            if (status.getVisibility() != View.VISIBLE) dy = 0;
                            shiftRowsBelow((ViewGroup) header, status, header, fromY, dy);
                        }
                    }
                }
            }
            return true;
        };
        View.OnAttachStateChangeListener whileAttached = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(place);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                view.getViewTreeObserver().removeOnPreDrawListener(place);
            }
        };
        status.addOnAttachStateChangeListener(whileAttached);
        if (status.isAttachedToWindow()) whileAttached.onViewAttachedToWindow(status);
    }

    /** Moves every view that starts at or below fromY (in the header's space) down by dy. */
    private static void shiftRowsBelow(ViewGroup group, View status, View header, int fromY, int dy) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == status) continue;
            int[] pos = positionInAncestor(child, header);
            if (pos == null) continue;
            // Where the row sits without the shift we gave it, so the choice doesn't feed back on itself.
            int top = pos[1] - Math.round(child.getTranslationY());
            boolean containsStatus = isAncestorOf(child, status);
            if (!containsStatus && top >= fromY) {
                // Moving the whole subtree keeps its internal layout intact.
                child.setTranslationY(dy);
                // Parents would otherwise clip the moved rows at their old bottom edge.
                stopClipping(group, header);
            } else if (child instanceof ViewGroup) {
                shiftRowsBelow((ViewGroup) child, status, header, fromY, dy);
            }
        }
    }

    /** The highest unshifted top among the rows shiftRowsBelow would move, or MAX_VALUE if none. */
    private static int minTopBelow(ViewGroup group, View status, View header, int fromY) {
        int min = Integer.MAX_VALUE;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == status || child.getVisibility() != View.VISIBLE) continue;
            int[] pos = positionInAncestor(child, header);
            if (pos == null) continue;
            int top = pos[1] - Math.round(child.getTranslationY());
            if (!isAncestorOf(child, status) && top >= fromY) {
                if (child.getHeight() > 0) min = Math.min(min, top);
            } else if (child instanceof ViewGroup) {
                min = Math.min(min, minTopBelow((ViewGroup) child, status, header, fromY));
            }
        }
        return min;
    }

    /** Turns off clipping on the group and its ancestors up to the header, so moved rows stay visible. */
    private static void stopClipping(ViewGroup group, View header) {
        View current = group;
        while (current != null) {
            if (current instanceof ViewGroup) {
                ((ViewGroup) current).setClipChildren(false);
                ((ViewGroup) current).setClipToPadding(false);
            }
            if (current == header) break;
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
    }

    private static boolean isAncestorOf(View ancestor, View view) {
        ViewParent parent = view.getParent();
        while (parent != null) {
            if (parent == ancestor) return true;
            parent = parent.getParent();
        }
        return false;
    }

    private static View findView(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    /** Walks up from the view and returns the first ancestor with the given id name, or null. */
    private static View findAncestorView(View view, String name) {
        int id = view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
        if (id == 0) return null;
        ViewParent parent = view.getParent();
        while (parent instanceof View) {
            if (((View) parent).getId() == id) return (View) parent;
            parent = parent.getParent();
        }
        return null;
    }

    /** The photo with its story ring (the ring is wider than the photo frame), else the frame. */
    private static View findProfilePhoto(View root) {
        View container = findView(root, "profile_header_avatar_container_top_left_stub");
        if (container != null && container.getVisibility() == View.VISIBLE && container.getHeight() > 0) {
            return container;
        }
        return findView(root, "row_profile_header_imageview_frame_layout");
    }

    /** Returns {left, top} of the view inside the given ancestor, or null if it is not a descendant. */
    private static int[] positionInAncestor(View view, View ancestor) {
        int x = 0;
        int y = 0;
        View current = view;
        while (current != null && current != ancestor) {
            x += current.getLeft() + Math.round(current.getTranslationX());
            y += current.getTop() + Math.round(current.getTranslationY());
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return current == ancestor ? new int[]{x, y} : null;
    }

    public static void addFriendshipIndicator(Object profileInfoObject, Object badgeObject){
        try {
            Entity entity = new Entity(badgeObject);
            TextView badgeView = (TextView) entity.getMethod("getView");
            if (badgeView == null) return;

            ViewParent parent = badgeView.getParent();
            if (parent instanceof ViewGroup) {
                View existingStatus = ((ViewGroup) parent).findViewWithTag(STATUS_TAG);
                // A reused profile may now be unknown, self, or disabled.
                if (existingStatus != null) existingStatus.setVisibility(View.GONE);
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

