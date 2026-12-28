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
package me.toidicakhia.extension.warp;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import me.toidicakhia.extension.BuildConfig;

/**
 * Adds an "About" row to the WARP Advanced settings screen and opens the
 * native WARP About dialog with author, maintainer, contributor and official
 * source details.
 */
public final class WarpAboutSettings {
    private static final String TAG = "WarpAbout";
    private static final String ROW_TAG = "warp_about_row";

    static final String ROW_TITLE = "About";
    static final String OWNER_NAME = "toidicakhia";
    static final String OWNER_ROLE = "OWNER";
    static final String OWNER_REPO_URL = "https://github.com/toidicakhia/morphe-app-patches";
    static final String DONATION_URL = "https://ko-fi.com/toidicakhia";
    static final String MAINTAINER_URL = "https://github.com/n0td1n0kh0a";
    static final String AKIRA_URL = "https://github.com/RyuuseiAkira";
    static final String DISCLAIMER_TITLE = "Official source disclaimer";
    static final String DISCLAIMER_TEXT = "If you paid for this build, or got it from anywhere other than the owner's official repository above, you are using a fake or replica version.";

    static final class CreditRow {
        final String name;
        final String subtitle;
        final String url;
        final String copyLabel;

        CreditRow(String name, String subtitle, String url, String copyLabel) {
            this.name = name;
            this.subtitle = subtitle;
            this.url = url;
            this.copyLabel = copyLabel;
        }
    }

    private static final List<CreditRow> CREDIT_ROWS = Collections.unmodifiableList(Arrays.asList(
            new CreditRow(
                    "dinokhoa",
                    "Collaborator / Maintainer \u00b7 github.com/n0td1n0kh0a",
                    MAINTAINER_URL,
                    "maintainer URL"),
            new CreditRow(
                    "RyuuseiAkira",
                    "Contributor \u00b7 audit fixes",
                    AKIRA_URL,
                    "contributor URL")));

    private WarpAboutSettings() {
    }

    static List<CreditRow> getCreditRows() {
        return CREDIT_ROWS;
    }

    static String formatRowSubtitle(String bundleVersion) {
        return "Morphe App Patches v" + valueOrUnknown(bundleVersion);
    }

    static String formatRoleSubtitle(String bundleVersion) {
        return "morphe-app-patches \u00b7 " + valueOrUnknown(bundleVersion);
    }

    static String formatMetaLine(String appVersion) {
        return "toidicakhia/morphe-app-patches \u00b7 App v" + valueOrUnknown(appVersion);
    }

    private static String valueOrUnknown(String value) {
        return value == null || value.isEmpty() ? "unknown" : value;
    }

    public static void attach(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            attachInternal(activity);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to attach About settings row", t);
        }
    }

    private static int id(Activity activity, String name) {
        Resources res = activity.getResources();
        int id = res.getIdentifier(name, "id", activity.getPackageName());
        if (id != 0) {
            return id;
        }
        return res.getIdentifier(name, "id", "com.cloudflare.onedotonedotonedotone");
    }

    private static void attachInternal(Activity activity) {
        int anchorId = id(activity, "diagnosticsBtn");
        if (anchorId == 0) {
            return;
        }
        View anchor = activity.findViewById(anchorId);
        if (anchor == null || anchor.getParent() == null) {
            return;
        }
        ViewGroup parent = (ViewGroup) anchor.getParent();
        if (parent.findViewWithTag(ROW_TAG) != null) {
            return;
        }
        int layoutId = activity.getResources().getIdentifier(
                "layout_settings_row", "layout", activity.getPackageName());
        if (layoutId == 0) {
            layoutId = activity.getResources().getIdentifier(
                    "layout_settings_row", "layout", "com.cloudflare.onedotonedotonedotone");
        }
        if (layoutId == 0) {
            return;
        }
        View row = LayoutInflater.from(activity).inflate(layoutId, parent, false);
        row.setTag(ROW_TAG);
        TextView title = row.findViewById(id(activity, "rowTitle"));
        TextView value = row.findViewById(id(activity, "rowValueLong"));
        if (title == null || value == null) {
            return;
        }
        View outerDescription = row.findViewById(id(activity, "rowOuterDescription"));
        if (outerDescription != null) {
            outerDescription.setVisibility(View.GONE);
        }
        title.setText(ROW_TITLE);
        value.setVisibility(View.VISIBLE);
        value.setText(formatRowSubtitle(BuildConfig.BUNDLE_VERSION));
        View.OnClickListener clickListener = v -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                WarpAboutDialog.show(activity);
            }
        };
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(clickListener);
        if (value.getParent() instanceof ViewGroup) {
            ViewGroup clickTarget = (ViewGroup) value.getParent();
            clickTarget.setClickable(true);
            clickTarget.setFocusable(true);
            clickTarget.setOnClickListener(clickListener);
        }
        int index = parent.indexOfChild(anchor);
        parent.addView(row, index);
    }

    static String appVersionName(Activity activity) {
        try {
            PackageInfo info = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            if (info.versionName != null && !info.versionName.isEmpty()) {
                return info.versionName;
            }
        } catch (Throwable ignored) {
            // Fall back to the placeholder below.
        }
        return "unknown";
    }

    static void openUrl(Activity activity, String url, String label) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable t) {
            Log.w(TAG, "Unable to open " + label, t);
            Toast.makeText(activity, "No browser available", Toast.LENGTH_SHORT).show();
        }
    }

    static void copyUrl(Activity activity, String url, String label) {
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(label, url));
            Toast.makeText(activity, "Copied " + label, Toast.LENGTH_SHORT).show();
        }
    }
}
