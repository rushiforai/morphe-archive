package com.waze.gw;

import android.app.Activity;
import android.app.Dialog;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.io.InputStream;
import static android.view.ViewGroup.LayoutParams.*;

final class SatelliteSettings {
    private static String label(String key) { return I18n.tr("settings.satellite_"+key); }

    static void addAuto(Activity a,LinearLayout parent,SettingsRows rows) {
        addToggle(a,parent,rows,true,()->{});
    }

    private static Switch addToggle(Activity a,LinearLayout parent,SettingsRows rows,
                                    boolean inCar,Runnable update) {
        SharedPreferences prefs=a.getSharedPreferences(ModSettingsActivity.PREFS,0);
        LinearLayout row=rows.row(parent,label(inCar?"auto":"show"));
        Switch control=rows.toggle();
        row.addView(control,new LinearLayout.LayoutParams(rows.theme.dp(52),rows.theme.dp(48)));
        rows.bindSwitch(row,control);
        control.setChecked(SatelliteSwitches.enabled(prefs,inCar) && SatelliteProvider.selected(prefs).saved(a)!=null);
        control.setOnCheckedChangeListener((button,on)->{
            SatelliteProvider selected=SatelliteProvider.selected(prefs);
            if (on && selected.saved(a)==null) {
                control.setChecked(false);
                edit(a,rows,selected,()->control.setChecked(true),()->{});
                return;
            }
            SatelliteSwitches.setEnabled(prefs,inCar,on);
            update.run();
            SatelliteMap.refreshDisplay(a,inCar);
        });
        return control;
    }

    static void add(Activity a,LinearLayout parent,SettingsRows rows) {
        SharedPreferences prefs=a.getSharedPreferences(ModSettingsActivity.PREFS,0);
        rows.section(parent,I18n.tr("settings.satellite"));
        SatelliteProvider initial=SatelliteProvider.selected(prefs);
        View[] keyRows=new View[SatelliteProvider.values().length];
        Runnable update=()->{
            SatelliteProvider selected=SatelliteProvider.selected(prefs);
            boolean active=SatelliteSwitches.enabled(prefs,false) || SatelliteSwitches.enabled(prefs,true);
            for (SatelliteProvider p:SatelliteProvider.values())
                keyRows[p.ordinal()].setVisibility(active && p==selected && p.saved(a)!=null?View.VISIBLE:View.GONE);
            rows.group(parent);
        };
        Switch control=addToggle(a,parent,rows,false,update);
        Runnable remove=()->{
            SatelliteSwitches.disableBoth(prefs);
            control.setChecked(false);
            update.run();
            SatelliteMap.refresh(a);
        };
        TextView name=rows.choice(parent,label("source"),value->{
            SatelliteProvider selected=SatelliteProvider.selected(prefs);
            new SettingsDialog(a,rows.theme).setTitle(label("source"))
                    .setSingleChoiceItems(new String[]{SatelliteProvider.MAPBOX.title,SatelliteProvider.GOOGLE.title},
                            selected.ordinal(),(dialog,i)->{
                        SatelliteProvider next=SatelliteProvider.values()[i];
                        if (next==selected) return;
                        boolean phone=SatelliteSwitches.enabled(prefs,false), car=SatelliteSwitches.enabled(prefs,true);
                        next.select(prefs);
                        value.setText(next.title);
                        if ((phone || car) && next.saved(a)==null) {
                            remove.run();
                            edit(a,rows,next,()->{
                                SatelliteSwitches.setEnabled(prefs,true,car);
                                control.setChecked(phone);
                                update.run();
                                if (car) SatelliteMap.refreshDisplay(a,true);
                            },remove);
                        } else {
                            update.run();
                            if (phone || car) SatelliteMap.refresh(a);
                        }
                    }).setNegativeButton(I18n.tr("report.close"),null).show();
        });
        name.setText(initial.title);
        for (SatelliteProvider p:SatelliteProvider.values()) {
            rows.choice(parent,providerLabel(p,"token"),v->edit(a,rows,p,()->SatelliteMap.refresh(a),remove)).setText(label("saved"));
            keyRows[p.ordinal()]=parent.getChildAt(parent.getChildCount()-1);
        }
        update.run();
    }

    private static String providerLabel(SatelliteProvider provider,String key) {
        return label((provider==SatelliteProvider.GOOGLE?"google_":"")+key);
    }

    private static TextView button(SettingsRows rows,String name) {
        TextView v=rows.label(name,15,rows.theme.primary,true);
        v.setMinHeight(rows.theme.dp(48));
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setFocusable(true);
        v.setClickable(true);
        rows.ripple(v,0,12,12);
        return v;
    }

    private static void edit(Activity a,SettingsRows rows,SatelliteProvider provider,Runnable saved,Runnable removed) {
        LinearLayout body=rows.layout(false);
        SettingsTheme theme=rows.theme;
        String old=provider.saved(a);
        EditText input=new EditText(a);
        input.setSaveEnabled(false);
        input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        // setSingleLine installs its own transformation, so apply the password type last.
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD|
                InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING |
                android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        input.setTextColor(theme.text);
        input.setHintTextColor(theme.secondary);
        input.setHint(providerLabel(provider,"hint"));
        input.setContentDescription(providerLabel(provider,"token"));
        LinearLayout entry=rows.layout(true);
        input.setMinHeight(theme.dp(48));
        entry.addView(input,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        TextView paste=button(rows,a.getString(android.R.string.paste));
        paste.setMinWidth(theme.dp(64));
        paste.setGravity(Gravity.CENTER);
        paste.setOnClickListener(v->{
            input.requestFocus();
            input.selectAll();
            input.onTextContextMenuItem(android.R.id.pasteAsPlainText);
            input.setSelection(input.length());
        });
        entry.addView(paste,WRAP_CONTENT,WRAP_CONTENT);
        body.addView(entry,MATCH_PARENT,WRAP_CONTENT);
        TextView feedback=rows.label("",14,theme.secondary,false);
        feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        feedback.setVisibility(View.GONE);
        body.addView(feedback);
        TextView test=button(rows,label("check"));
        body.addView(test);
        TextView link=button(rows,providerLabel(provider,"get"));
        link.setOnClickListener(v->browse(a,provider.console));
        body.addView(link);
        TextView forget=button(rows,providerLabel(provider,"forget"));
        forget.setTextColor(theme.error);
        if (old!=null) body.addView(forget);
        TextView save=button(rows,I18n.tr("settings.save"));
        save.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
        body.addView(save,MATCH_PARENT,WRAP_CONTENT);
        Dialog d=new SettingsDialog(a,theme).setTitle(providerLabel(provider,"token"))
                .setMessage(providerLabel(provider,"notice")).setView(body)
                .setNegativeButton(I18n.tr("report.close"),null).show();
        // Keep the dialog visible on mirrored displays. Only the password field masks input.
        input.requestFocus();
        test.setOnClickListener(v->{
            String typed=input.getText().toString().trim();
            String value=typed.isEmpty()?old:typed;
            if (!provider.valid(value)) { input.setError(providerLabel(provider,"invalid")); return; }
            test.setEnabled(false);
            feedback.setVisibility(View.VISIBLE);
            feedback.setText(label("checking"));
            new Thread(()->{
                String result;
                try {
                    Bitmap bitmap=provider.create(a,value).load(new ViewportTiles.Tile(0,0,0),SatelliteGrid.STANDARD);
                    bitmap.recycle();
                    result="ok";
                } catch (SatelliteSource.Rejected e) { result=e.limited?"limit":"denied"; }
                catch (Exception ignored) { result="error"; }
                String key=result;
                a.runOnUiThread(()->{
                    if (!d.isShowing() || a.isDestroyed()) return;
                    test.setEnabled(true);
                    if (!typed.equals(input.getText().toString().trim())) feedback.setVisibility(View.GONE);
                    else feedback.setText("error".equals(key)?label(key):providerLabel(provider,key));
                });
            },"SatelliteCheck").start();
        });
        save.setOnClickListener(v->{
            String token=input.getText().toString().trim();
            if (!provider.valid(token)) { input.setError(providerLabel(provider,"invalid")); return; }
            if (!provider.save(a,token)) { input.setError(label("storage")); return; }
            d.dismiss();
            saved.run();
        });
        forget.setOnClickListener(v->{
            if (!provider.save(a,null)) { input.setError(label("storage")); return; }
            removed.run();
            d.dismiss();
        });
    }

    private static void browse(Activity a,String url) {
        try { a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url))); }
        catch (ActivityNotFoundException ignored) { }
    }

    static View badge(Activity a,boolean google,Runnable show) {
        SettingsTheme theme=new SettingsTheme(a);
        LinearLayout badge=new LinearLayout(a);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable bg=new GradientDrawable();
        bg.setCornerRadius(theme.dp(12));
        bg.setColor(0xda16202c);
        badge.setBackground(bg);
        badge.setPadding(theme.dp(6),theme.dp(3),theme.dp(5),theme.dp(3));
        if (google) {
            TextView name=new TextView(a);
            name.setText("Google Maps · "+label("credits"));
            name.setTextSize(13);
            name.setTextColor(Color.WHITE);
            badge.addView(name);
        } else {
            ImageView logo=new ImageView(a);
            try(InputStream stream=a.getAssets().open("settings_ui/mapbox_logo.png")) {
                logo.setImageBitmap(BitmapFactory.decodeStream(stream));
            } catch(java.io.IOException ignored) { }
            badge.addView(logo,theme.dp(85),theme.dp(21));
        }
        TextView info=new TextView(a);
        info.setText(" ⓘ");
        info.setTextSize(16);
        info.setTextColor(Color.WHITE);
        badge.addView(info);
        badge.setContentDescription((google?"Google Maps":"Mapbox")+" · "+label("credits"));
        badge.setOnClickListener(v->show.run());
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(WRAP_CONTENT,WRAP_CONTENT,
                Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        int inset=0;
        WindowInsets insets=a.getWindow().getDecorView().getRootWindowInsets();
        if (insets!=null) inset=insets.getSystemWindowInsetTop();
        lp.topMargin=inset+theme.dp(9);
        // Place the attribution with the map so Compose menus and navigation controls stay above it.
        int mapId = a.getResources().getIdentifier("wazeMapAndroidView", "id", "com.waze");
        View map = mapId == 0 ? null : a.findViewById(mapId);
        ViewParent parent=map==null?null:map.getParent();
        while (parent!=null && !(parent instanceof FrameLayout)) parent=parent.getParent();
        if (parent instanceof FrameLayout) ((FrameLayout)parent).addView(badge,lp);
        else a.addContentView(badge,lp);
        return badge;
    }

    static void credits(Activity a,SatelliteGrid grid) {
        String where=grid==null?"":grid.longitude+"/"+grid.latitude+"/"+grid.zoom;
        String[] links={"https://www.mapbox.com/","https://www.maxar.com/",
                "https://www.openstreetmap.org/copyright","https://apps.mapbox.com/feedback/#/"+where};
        new SettingsDialog(a).setTitle(label("credits")).setItems(
                new String[]{"© Mapbox","© Maxar","© OpenStreetMap","Improve this map"},
                (d,i)->browse(a,links[i])).setNegativeButton(I18n.tr("report.close"),null).show();
    }
}
