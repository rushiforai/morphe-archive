/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.backup;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * OpenStreetMap picker for the share-location screen. Needs no Google Maps key. It copies a link
 * and never sends anything; only map tile requests leave the device.
 */
public final class OsmLocationPicker {
    private static final String TAG = "zaxor_osm_button";

    private OsmLocationPicker() {}

    public static void attach(ViewGroup map) {
        if (map.findViewWithTag(TAG) != null || !(map instanceof FrameLayout)) return;
        Context context = map.getContext();
        boolean vi = ZaloEnv.isVietnamese(Patch.GOOGLE_MAPS_VIA_MICROG, context);
        float density = context.getResources().getDisplayMetrics().density;
        TextView button = new TextView(context);
        button.setTag(TAG);
        button.setText(vi ? "Bản đồ OSM" : "OSM map");
        button.setTextSize(13);
        button.setTextColor(0xFF0F172A);
        button.setGravity(Gravity.CENTER);
        button.setPadding((int) (14 * density), 0, (int) (14 * density), 0);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xF2FFFFFF);
        background.setCornerRadius(20 * density);
        button.setBackground(background);
        button.setElevation(6 * density);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, (int) (40 * density), Gravity.TOP | Gravity.START);
        params.setMargins((int) (12 * density), (int) (12 * density), 0, 0);
        button.setOnClickListener(v -> show(v.getContext(), vi));
        map.addView(button, params);
    }

    /** Parses "lat, lng"; null when it is not a real coordinate. */
    static double[] parse(String text) {
        if (text == null) return null;
        String[] parts = text.trim().split("\\s*[,;]\\s*|\\s+");
        if (parts.length != 2) return null;
        try {
            double lat = Double.parseDouble(parts[0]);
            double lng = Double.parseDouble(parts[1]);
            return Math.abs(lat) <= 85 && Math.abs(lng) <= 180 ? new double[] { lat, lng } : null;
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    static String link(double[] point) {
        return String.format(Locale.US, "https://www.google.com/maps?q=%.6f,%.6f", point[0], point[1]);
    }

    private static double[] start(Context context) {
        try {
            LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            for (String provider : new String[] { LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER }) {
                Location last = manager == null ? null : manager.getLastKnownLocation(provider);
                if (last != null) return new double[] { last.getLatitude(), last.getLongitude() };
            }
        } catch (SecurityException | IllegalArgumentException ignored) {
            // No permission or provider: start at Hanoi.
        }
        return new double[] { 21.028511, 105.804817 };
    }

    private static void show(Context context, boolean vi) {
        try {
            Dialog dialog = new Dialog(context, android.R.style.Theme_DeviceDefault_Light_NoActionBar);
            LinearLayout root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(0xFFFFFFFF);
            root.setFitsSystemWindows(true);
            EditText input = new EditText(context);
            input.setSingleLine(true);
            input.setHint(vi ? "Nhập toạ độ: 21.028, 105.804" : "Coordinates: 21.028, 105.804");
            root.addView(input);
            WebView web = new WebView(context);
            web.getSettings().setJavaScriptEnabled(true);
            web.getSettings().setAllowFileAccess(false);
            web.getSettings().setAllowContentAccess(false);
            web.getSettings().setUserAgentString("AndroidMapViewer/1.0");
            double[] center = start(context);
            web.loadDataWithBaseURL("https://app.local/", page(center), "text/html", "utf-8", null);
            root.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            LinearLayout actions = new LinearLayout(context);
            Button go = action(context, actions, vi ? "Tới toạ độ" : "Go");
            Button copy = action(context, actions, vi ? "Chép link" : "Copy link");
            Button close = action(context, actions, vi ? "Đóng" : "Close");
            root.addView(actions);
            go.setOnClickListener(v -> {
                double[] point = parse(input.getText().toString());
                if (point == null) {
                    Toast.makeText(context, vi ? "Toạ độ không hợp lệ" : "Invalid coordinates", Toast.LENGTH_SHORT).show();
                } else {
                    web.evaluateJavascript(String.format(Locale.US, "go(%f,%f)", point[0], point[1]), null);
                }
            });
            copy.setOnClickListener(v -> web.evaluateJavascript("at()", value -> {
                double[] point = parse(value == null ? null : value.replace("\"", ""));
                ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (point == null || clipboard == null) return;
                clipboard.setPrimaryClip(ClipData.newPlainText("location", link(point)));
                Toast.makeText(context, vi ? "Đã chép link. Dán vào khung chat để gửi" : "Link copied. Paste it into a chat",
                    Toast.LENGTH_LONG).show();
                dialog.dismiss();
            }));
            close.setOnClickListener(v -> dialog.dismiss());
            dialog.setContentView(root);
            dialog.setOnDismissListener(d -> web.destroy());
            dialog.show();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.GOOGLE_MAPS_VIA_MICROG, "OsmPicker", "picker unavailable", failure);
        }
    }

    private static Button action(Context context, LinearLayout row, String label) {
        Button button = new Button(context);
        button.setText(label);
        button.setAllCaps(false);
        row.addView(button, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return button;
    }

    /** A minimal slippy map: drag to move, centre pin marks the choice. No third-party script. */
    private static String page(double[] c) {
        return "<meta name=viewport content='width=device-width,initial-scale=1,user-scalable=no'>"
            + "<style>body{margin:0;overflow:hidden;height:100vh;touch-action:none}img{position:absolute;width:256px;height:256px}"
            + "b{position:fixed;left:50%;top:50%;transform:translate(-50%,-100%);font-size:32px;z-index:2}"
            + "div{position:fixed;right:8px;z-index:2}button{font-size:22px;width:44px;height:44px}"
            + "small{position:fixed;left:4px;bottom:2px;z-index:2;background:#fffc}</style>"
            + "<b>\uD83D\uDCCD</b><div style=top:8px><button onclick=zoom(1)>+</button><br><button onclick=zoom(-1)>-</button></div>"
            + "<small>\u00a9 OpenStreetMap contributors</small><main></main><script>"
            + String.format(Locale.US, "var la=%f,lo=%f,z=15,px,py;", c[0], c[1])
            + "function X(l){return (l+180)/360*256*Math.pow(2,z)}"
            + "function Y(a){var r=a*Math.PI/180;return (1-Math.log(Math.tan(r)+1/Math.cos(r))/Math.PI)/2*256*Math.pow(2,z)}"
            + "function draw(){var m=document.querySelector('main'),w=innerWidth,h=innerHeight,x=X(lo)-w/2,y=Y(la)-h/2,n=Math.pow(2,z),s='';"
            + "for(var i=Math.floor(x/256);i*256<x+w;i++)for(var j=Math.floor(y/256);j*256<y+h;j++)if(j>=0&&j<n)"
            + "s+=\"<img style='left:\"+(i*256-x)+\"px;top:\"+(j*256-y)+\"px' src='https://tile.openstreetmap.org/\"+z+'/'+((i%n+n)%n)+'/'+j+\".png'>\";m.innerHTML=s}"
            + "function move(dx,dy){var n=256*Math.pow(2,z),x=X(lo)-dx,y=Math.min(n,Math.max(0,Y(la)-dy));"
            + "lo=((x/n*360)%360+360)%360-180;la=Math.atan(Math.sinh(Math.PI*(1-2*y/n)))*180/Math.PI;draw()}"
            + "function zoom(d){z=Math.min(19,Math.max(3,z+d));draw()}"
            + "function go(a,o){la=a;lo=o;draw()}function at(){return la.toFixed(6)+','+lo.toFixed(6)}"
            + "addEventListener('touchstart',e=>{px=e.touches[0].clientX;py=e.touches[0].clientY});"
            + "addEventListener('touchmove',e=>{var t=e.touches[0];move(t.clientX-px,t.clientY-py);px=t.clientX;py=t.clientY});"
            + "draw()</script>";
    }
}
