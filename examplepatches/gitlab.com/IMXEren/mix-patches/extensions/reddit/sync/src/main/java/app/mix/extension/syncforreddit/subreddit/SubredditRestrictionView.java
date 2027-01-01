/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.subreddit;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.android.volley.NetworkResponse;
import com.android.volley.VolleyError;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import app.mix.extension.syncforreddit.SyncTheme;
import app.mix.extension.syncforreddit.restore.DeletedContentInterceptor;
import app.mix.extension.syncforreddit.ui.LoadingSkeleton;
import app.mix.extension.syncforreddit.web.WebPages;

/** Why a banned or restricted subreddit has no posts, shown where they would be. */
@SuppressWarnings("unused")
public final class SubredditRestrictionView {
    private static final String TAG = "mix_subreddit_restriction";
    private static final String IMAGE = "https://www.redditstatic.com/shreddit/assets/gavel.png";
    private static volatile Bitmap image;

    private SubredditRestrictionView() {
    }

    /** @return false when the error carries no reason, so Sync reports it as usual */
    public static boolean show(View posts, VolleyError error) {
        if (posts == null || error == null || error.networkResponse == null || error.networkResponse.data == null
                || !(posts.getParent() instanceof ViewGroup)) return false;
        String title;
        String reason;
        try {
            NetworkResponse response = error.networkResponse;
            JSONObject json = new JSONObject(new String(response.data, StandardCharsets.UTF_8));
            if ("banned".equals(json.optString("reason")) && unrecovered(response)) {
                title = "This community has been banned";
                reason = "Archived posts are unavailable right now";
            } else {
                title = json.getString(SubredditRestrictionInterceptor.TITLE);
                reason = json.optString(SubredditRestrictionInterceptor.REASON);
            }
        } catch (JSONException otherError) {
            return false;
        }
        hide(posts);
        LoadingSkeleton.hide(posts);
        // Sync's list is the refresh gesture's only child, so this sits over both. It takes no touches
        // apart from the button, which keeps pull to refresh working.
        ViewGroup parent = (ViewGroup) posts.getParent();
        View view = build(posts.getContext(), title, reason);
        parent.addView(view, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        view.setVisibility(View.INVISIBLE);
        view.post(() -> centre(view, posts));
        return true;
    }

    private static boolean unrecovered(NetworkResponse response) {
        if (response.headers == null) return false;
        for (String name : response.headers.keySet()) {
            if (DeletedContentInterceptor.UNRECOVERED_HEADER.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    public static void hide(View posts) {
        if (posts == null || !(posts.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) posts.getParent();
        View shown = parent.findViewWithTag(TAG);
        if (shown != null) parent.removeView(shown);
    }

    /** The list area runs past the screen's end while the header is open, so only its visible part counts. */
    private static void centre(View view, View posts) {
        int[] position = new int[2];
        view.getLocationOnScreen(position);
        View list = posts.findViewById(posts.getResources().getIdentifier(
                "recyclerView", "id", posts.getContext().getPackageName()));
        // Sync pads its list by the height of the bottom bar.
        int bar = list == null ? 0 : list.getPaddingBottom();
        int hidden = position[1] + view.getHeight() - (view.getRootView().getHeight() - bar);
        view.setPadding(view.getPaddingLeft(), 0, view.getPaddingRight(), Math.max(0, hidden));
        view.setVisibility(View.VISIBLE);
    }

    private static View build(Context context, String title, String reason) {
        LinearLayout column = new LinearLayout(context);
        column.setTag(TAG);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER);
        column.setPadding(dp(context, 24), 0, dp(context, 24), 0);

        ImageView picture = new ImageView(context);
        loadImage(picture);
        column.addView(picture, new LinearLayout.LayoutParams(dp(context, 200), dp(context, 200)));
        add(column, text(context, title, 20, false), 12);
        if (!reason.isEmpty()) add(column, text(context, reason, 14, true), 8);

        TextView back = text(context, "Go Back", 14, false);
        back.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        back.setTextColor(SyncTheme.background());
        back.setPadding(dp(context, 20), dp(context, 10), dp(context, 20), dp(context, 10));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(SyncTheme.accent());
        pill.setCornerRadius(dp(context, 24));
        back.setBackground(pill);
        back.setOnClickListener(view -> {
            if (context instanceof Activity) ((Activity) context).onBackPressed();
        });
        add(column, back, 24);
        return column;
    }

    private static void loadImage(ImageView picture) {
        if (image != null) {
            picture.setImageBitmap(image);
            return;
        }
        new Thread(() -> {
            try {
                byte[] bytes = WebPages.staticFile(IMAGE);
                Bitmap loaded = bytes == null ? null : BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (loaded == null) return;
                image = loaded;
                picture.post(() -> picture.setImageBitmap(loaded));
            } catch (IOException error) {
                Log.w("MixRestriction", "Image unavailable: " + error.getClass().getSimpleName());
            }
        }, "MixRestrictionImage").start();
    }

    private static TextView text(Context context, String value, float size, boolean secondary) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setGravity(Gravity.CENTER);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(SyncTheme.text(context, secondary));
        if (!secondary) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private static void add(LinearLayout column, View view, int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(view.getContext(), topDp);
        column.addView(view, params);
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }
}
