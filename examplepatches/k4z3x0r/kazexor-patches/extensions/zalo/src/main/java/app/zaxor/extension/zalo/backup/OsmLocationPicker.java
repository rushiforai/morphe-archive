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
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * OpenStreetMap picker for the share-location screen. Needs no Google Maps key. The chosen point is
 * sent only when the user taps Send, through Zalo's own picker, or copied as a link. Map tiles and,
 * on a name search, the typed text go to OpenStreetMap.
 */
public final class OsmLocationPicker {
    private static final String TAG = "zaxor_osm_button";

    private static volatile WeakReference<Object> zaloPicker = new WeakReference<>(null);

    private OsmLocationPicker() {}

    /** Patch hook: Zalo's {@code LocationPickerView} was just constructed. */
    public static void onPickerCreated(Object picker) {
        zaloPicker = new WeakReference<>(picker);
    }

    /**
     * Sends {@code point} the way tapping a nearby place does: the picker's {@code (place)V} method,
     * which hands it to the chat. Null when this screen has no chat listening or Zalo changed shape.
     */
    static Runnable sender(Object picker, double[] point, String name) {
        if (picker == null) return null;
        try {
            for (Method method : picker.getClass().getDeclaredMethods()) {
                if (method.getReturnType() != void.class || method.getParameterTypes().length != 1) continue;
                Class<?> place = method.getParameterTypes()[0];
                Constructor<?> create;
                try {
                    // longitude, latitude, id, name, address, place id
                    create = place.getDeclaredConstructor(double.class, double.class,
                        String.class, String.class, String.class, String.class);
                } catch (NoSuchMethodException other) {
                    continue;
                }
                if (!hasListener(picker, place)) return null;
                create.setAccessible(true);
                method.setAccessible(true);
                // Zalo's own id for "my current location".
                Object chosen = create.newInstance(point[1], point[0], "vitrihientai", name,
                    String.format(Locale.US, "%.6f, %.6f", point[0], point[1]), "");
                return () -> {
                    try {
                        method.invoke(picker, chosen);
                    } catch (ReflectiveOperationException | RuntimeException failure) {
                        ZaxorLog.swallowedOnce(Patch.GOOGLE_MAPS_VIA_MICROG, "OsmPicker", "send failed", failure);
                    }
                };
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.GOOGLE_MAPS_VIA_MICROG, "OsmPicker", "send unavailable", failure);
        }
        return null;
    }

    private static boolean hasListener(Object picker, Class<?> place) throws IllegalAccessException {
        for (Field field : picker.getClass().getDeclaredFields()) {
            if (!field.getType().isInterface()) continue;
            for (Method method : field.getType().getMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (parameters.length == 5 && parameters[0] == place) {
                    field.setAccessible(true);
                    return field.get(picker) != null;
                }
            }
        }
        return false;
    }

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
            input.setHint(vi ? "Tên địa điểm hoặc toạ độ" : "Place name or coordinates");
            input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
            LinearLayout search = new LinearLayout(context);
            search.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Button go = new Button(context);
            go.setText(vi ? "Tìm" : "Search");
            go.setAllCaps(false);
            search.addView(go);
            root.addView(search);
            WebView web = new WebView(context);
            web.getSettings().setJavaScriptEnabled(true);
            web.getSettings().setAllowFileAccess(false);
            web.getSettings().setAllowContentAccess(false);
            web.getSettings().setUserAgentString("AndroidMapViewer/1.0");
            double[] center = start(context);
            web.loadDataWithBaseURL("https://app.local/", page(center), "text/html", "utf-8", null);
            root.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            LinearLayout actions = new LinearLayout(context);
            Button here = action(context, actions, vi ? "Vị trí của tôi" : "My location");
            Button send = action(context, actions, vi ? "Gửi" : "Send");
            String placeName = vi ? "Vị trí đã chọn" : "Chosen location";
            Object picker = zaloPicker.get();
            if (sender(picker, center, placeName) == null) send.setVisibility(View.GONE);
            Button copy = action(context, actions, vi ? "Chép link" : "Copy link");
            Button close = action(context, actions, vi ? "Đóng" : "Close");
            root.addView(actions);
            go.setOnClickListener(v -> {
                String typed = input.getText().toString().trim();
                if (typed.isEmpty()) return;
                double[] point = parse(typed);
                web.evaluateJavascript(point != null ? String.format(Locale.US, "go(%f,%f)", point[0], point[1])
                    : "find(" + JSONObject.quote(typed) + "," + JSONObject.quote(vi ? "Không tìm thấy" : "Nothing found") + ")", null);
                InputMethodManager keyboard = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (keyboard != null) keyboard.hideSoftInputFromWindow(input.getWindowToken(), 0);
            });
            input.setOnEditorActionListener((v, action, event) -> go.performClick());
            here.setOnClickListener(v -> {
                double[] point = start(context);
                web.evaluateJavascript(String.format(Locale.US, "go(%f,%f)", point[0], point[1]), null);
            });
            send.setOnClickListener(v -> web.evaluateJavascript("at()", value -> {
                double[] point = parse(value == null ? null : value.replace("\"", ""));
                Runnable deliver = point == null ? null : sender(picker, point, placeName);
                if (deliver == null) {
                    Toast.makeText(context, vi ? "Không gửi được. Hãy chép link" : "Could not send. Copy the link instead",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                dialog.dismiss();
                deliver.run();
            }));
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

    /**
     * A minimal slippy map: drag or tap to move the centre pin, pinch or double tap to zoom, and a
     * name search through OpenStreetMap's Nominatim, one request per tap. No third-party script.
     */
    static String page(double[] c) {
        return "<!doctype html><meta charset=utf-8><meta name=viewport content='width=device-width,initial-scale=1,user-scalable=no'>"
            + "<style>body{margin:0;overflow:hidden;height:100vh;touch-action:none;background:#e5e7eb;font:14px sans-serif}"
            + "img{position:absolute;width:256px;height:256px;user-select:none;-webkit-user-drag:none}"
            + "b{position:fixed;left:50%;top:50%;transform:translate(-50%,-100%);font-size:40px;z-index:2;pointer-events:none}"
            + "div{position:fixed;right:8px;top:8px;z-index:2}div button{display:block;font-size:22px;width:44px;height:44px;margin-bottom:6px}"
            + "ul{position:fixed;left:8px;right:60px;top:8px;z-index:3;margin:0;padding:0;list-style:none;background:#fff;color:#111;"
            + "border-radius:8px;max-height:60vh;overflow:auto;touch-action:pan-y}li{padding:12px;border-bottom:1px solid #e5e7eb}"
            + "small{position:fixed;left:4px;bottom:2px;z-index:2;background:#fffc;color:#111}</style>"
            + "<main></main><b>\uD83D\uDCCD</b><div><button onclick=zoom(1)>+</button><button onclick=zoom(-1)>-</button></div>"
            + "<ul></ul><small>\u00a9 OpenStreetMap contributors</small><script>"
            + String.format(Locale.US, "var la=%f,lo=%f,z=16,", c[0], c[1])
            + "tiles={},P={},moved=0,tap=0,m=document.querySelector('main'),list=document.querySelector('ul');"
            + "function X(l){return (l+180)/360*256*Math.pow(2,z)}"
            + "function Y(a){var r=a*Math.PI/180;return (1-Math.log(Math.tan(r)+1/Math.cos(r))/Math.PI)/2*256*Math.pow(2,z)}"
            // Tiles are reused between frames, so dragging does not reload or flicker.
            + "function draw(){var w=innerWidth,h=innerHeight,x=X(lo)-w/2,y=Y(la)-h/2,n=Math.pow(2,z),keep={};"
            + "for(var i=Math.floor(x/256);i*256<x+w;i++)for(var j=Math.floor(y/256);j*256<y+h;j++){if(j<0||j>=n)continue;"
            + "var k=z+'/'+i+'/'+j,t=tiles[k];if(!t){t=tiles[k]=new Image();"
            + "t.src='https://tile.openstreetmap.org/'+z+'/'+((i%n+n)%n)+'/'+j+'.png';m.appendChild(t)}"
            + "t.style.left=(i*256-x)+'px';t.style.top=(j*256-y)+'px';keep[k]=1}"
            + "for(var o in tiles)if(!keep[o]){tiles[o].remove();delete tiles[o]}}"
            + "function move(dx,dy){var n=256*Math.pow(2,z),x=X(lo)-dx,y=Math.min(n,Math.max(0,Y(la)-dy));"
            + "lo=((x/n*360)%360+360)%360-180;la=Math.atan(Math.sinh(Math.PI*(1-2*y/n)))*180/Math.PI;draw()}"
            + "function zoom(d){z=Math.min(19,Math.max(3,z+d));draw()}"
            + "function go(a,o){la=a;lo=o;z=Math.max(z,16);list.innerHTML='';draw()}"
            + "function at(){return la.toFixed(6)+','+lo.toFixed(6)}"
            + "function row(text,pick){var li=document.createElement('li');li.textContent=text;li.onclick=pick;list.appendChild(li)}"
            + "function find(q,none){list.innerHTML='';row('\u2026');"
            + "fetch('https://nominatim.openstreetmap.org/search?format=json&limit=6&q='+encodeURIComponent(q))"
            + ".then(r=>r.json()).then(found=>{list.innerHTML='';if(!found.length)row(none,()=>list.innerHTML='');"
            + "found.forEach(f=>row(f.display_name,()=>go(+f.lat,+f.lon)))})"
            + ".catch(()=>{list.innerHTML='';row(none,()=>list.innerHTML='')})}"
            + "function gap(){var v=Object.values(P);return Math.hypot(v[0].x-v[1].x,v[0].y-v[1].y)}"
            + "var span=0;"
            + "m.parentNode.addEventListener('pointerdown',e=>{if(e.target.closest('ul,div'))return;e.preventDefault();"
            + "P[e.pointerId]={x:e.clientX,y:e.clientY};moved=0;list.innerHTML='';if(Object.keys(P).length==2)span=gap()});"
            + "addEventListener('pointermove',e=>{var p=P[e.pointerId];if(!p)return;var dx=e.clientX-p.x,dy=e.clientY-p.y,n=Object.keys(P).length;"
            + "moved+=Math.abs(dx)+Math.abs(dy);p.x=e.clientX;p.y=e.clientY;if(n==1)move(dx,dy);"
            + "else if(n==2){var g=gap();if(g>span*1.35){zoom(1);span=g}else if(g<span/1.35){zoom(-1);span=g}moved=99}});"
            + "function up(e){var p=P[e.pointerId];if(!p)return;delete P[e.pointerId];"
            + "if(moved<8&&!Object.keys(P).length){var now=Date.now();"
            // Second tap zooms; the first already centred that spot.
            + "if(now-tap<300){zoom(1);tap=0}else{tap=now;move(innerWidth/2-p.x,innerHeight/2-p.y)}}}"
            + "addEventListener('pointerup',up);addEventListener('pointercancel',e=>delete P[e.pointerId]);"
            + "addEventListener('resize',draw);draw()</script>";
    }
}
