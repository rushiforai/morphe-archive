package widgetify.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.AtomicFile;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RemoteViews;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.WeakHashMap;

/** Optional appearance, keyed by actual AppWidget ID, not by Data Source. */
public final class WidgetAppearance {
    private static final String TAG="WidgetifyAppearance";
    private static final WeakHashMap<Activity,Integer> slots=new WeakHashMap<>();
    private WidgetAppearance(){}
    private static int dp(Context c,int n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
    private static void event(String stage,int id){
        try{Class.forName("widgetify.extension.Diagnostics").getMethod("appearanceEvent",String.class,int.class).invoke(null,stage,id);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    private static AtomicFile file(Context c,int id){return new AtomicFile(new File(c.getFilesDir(),"widgetify-appearance-"+id+".bin"));}
    private static AppearanceOptions load(Context c,int id){
        try(DataInputStream in=new DataInputStream(file(c,id).openRead())){return AppearanceOptions.read(in);}
        catch(java.io.FileNotFoundException e){return AppearanceOptions.defaults();}
        catch(IOException|RuntimeException e){event("read_error",id);return AppearanceOptions.defaults();}
    }
    private static boolean store(Context c,int id,AppearanceOptions o){
        AtomicFile a=file(c,id);FileOutputStream out=null;
        try{out=a.startWrite();o.write(new DataOutputStream(out));a.finishWrite(out);return true;}
        catch(IOException|RuntimeException e){if(out!=null)try{a.failWrite(out);}catch(RuntimeException ignored){}return false;}
    }
    public static void remove(Context c,int[] ids){
        if(c==null||ids==null)return;
        for(int id:ids)if(id>0)try{file(c,id).delete();}catch(RuntimeException ignored){}
    }
    public static void recordSlot(Activity a,Intent intent){
        if(a==null)return;
        try{slots.put(a,intent==null?0:intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,0));}
        catch(RuntimeException ex){slots.remove(a);}
    }
    private static int slot(Activity a){Integer id=slots.get(a);return id==null?0:id;}
    private static boolean valid(Activity a,int id){
        if(id<=0||a==null||a.isFinishing()||a.isDestroyed()||slot(a)!=id)return false;
        try{android.appwidget.AppWidgetProviderInfo info=AppWidgetManager.getInstance(a).getAppWidgetInfo(id);
            return info!=null&&info.provider!=null&&a.getPackageName().equals(info.provider.getPackageName())&&a.getClass().getMethod("b").invoke(a)!=null;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){return false;}
    }
    private static Activity activity(Context c){
        for(int i=0;i<12&&c!=null;i++){
            if(c instanceof Activity)return (Activity)c;
            if(!(c instanceof ContextWrapper))break;
            Context next=((ContextWrapper)c).getBaseContext();if(next==c)break;c=next;
        }return null;
    }
    public static void addMenu(View root){
        if(Build.VERSION.SDK_INT<31||!(root instanceof ScrollView))return;
        try{
            ScrollView scroll=(ScrollView)root;Activity a=activity(root.getContext());
            if(a==null||slot(a)<=0||scroll.getChildCount()!=1||!(scroll.getChildAt(0) instanceof LinearLayout))return;
            LinearLayout rows=(LinearLayout)scroll.getChildAt(0);if(rows.findViewWithTag("widgetify-appearance-entry")!=null)return;
            View configure=rows.findViewById(0x7f0a022b),settings=rows.findViewById(0x7f0a022e);
            if(!(configure instanceof RelativeLayout)||configure.getParent()!=rows||settings==null||settings.getParent()!=rows||rows.indexOfChild(settings)!=rows.indexOfChild(configure)+1)return;
            // Inflate a fresh native Configure row, not a copy of its live listener or state.
            // Exact stock popup layout ID, checked by the patch and inventory test.
            View template=LayoutInflater.from(rows.getContext()).inflate(0x7f0d00a7,null,false);
            View clone=template.findViewById(0x7f0a022b);
            if(!(clone instanceof RelativeLayout)||!(clone.getParent() instanceof LinearLayout))return;
            RelativeLayout row=(RelativeLayout)clone;
            View i=row.findViewById(0x7f0a018e),t=row.findViewById(0x7f0a02d1),s=row.findViewById(0x7f0a02d2);
            if(row.getChildCount()!=3||!(i instanceof ImageView)||!(t instanceof TextView)||!(s instanceof TextView)||
                !(t.getLayoutParams() instanceof RelativeLayout.LayoutParams)||!(s.getLayoutParams() instanceof RelativeLayout.LayoutParams))return;
            ImageView icon=(ImageView)i;TextView title=(TextView)t,subtitle=(TextView)s;
            ((LinearLayout)row.getParent()).removeView(row);
            row.setId(View.generateViewId());icon.setId(View.generateViewId());title.setId(View.generateViewId());subtitle.setId(View.generateViewId());
            RelativeLayout.LayoutParams tl=(RelativeLayout.LayoutParams)title.getLayoutParams(),sl=(RelativeLayout.LayoutParams)subtitle.getLayoutParams();
            tl.addRule(RelativeLayout.END_OF,icon.getId());sl.addRule(RelativeLayout.END_OF,icon.getId());sl.addRule(RelativeLayout.BELOW,title.getId());title.setLayoutParams(tl);subtitle.setLayoutParams(sl);
            row.setTag("widgetify-appearance-entry");title.setText("Widget Appearance");subtitle.setText("Customize widget style");
            icon.setImageTintList(null);icon.clearColorFilter();icon.setImageDrawable(new AppearanceMenuIcon(title.getCurrentTextColor()));
            row.setOnClickListener(x->{int id=slot(a);if(!valid(a,id)){toast(a,"Widget not ready. Reopen its menu.");return;}show(a,id);});
            rows.addView(row,rows.indexOfChild(settings));
            try{Class.forName("widgetify.extension.ModernUi").getMethod("decorateAppearanceRow",RelativeLayout.class,ImageView.class,TextView.class).invoke(null,row,icon,title);}
            catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}

        }catch(RuntimeException|LinkageError e){Log.w(TAG,"Appearance menu skipped: "+e.getClass().getSimpleName());}
    }
    private static void toast(Context c,String t){Toast.makeText(c,t,Toast.LENGTH_SHORT).show();}
    private static Spinner spinner(Activity a,LinearLayout content,String label,String[] choices,int index){
        TextView title=new TextView(a);title.setText(label);title.setTextSize(13);title.setPadding(0,dp(a,10),0,0);content.addView(title);
        Spinner s=new Spinner(a);ArrayAdapter<String> adapter=new ArrayAdapter<>(a,android.R.layout.simple_spinner_item,choices);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(adapter);s.setSelection(index);content.addView(s,new LinearLayout.LayoutParams(-1,-2));return s;
    }
    private static AppearanceOptions selection(CheckBox enable,Spinner mode,Spinner alignment,Spinner bg,Spinner size,Spinner radius,CheckBox border){
        int radiusIndex=Math.max(0,radius.getSelectedItemPosition());
        return new AppearanceOptions(enable.isChecked(),Math.max(0,mode.getSelectedItemPosition()),Math.max(0,alignment.getSelectedItemPosition()),Math.max(0,bg.getSelectedItemPosition()),8+Math.max(0,size.getSelectedItemPosition()),radiusIndex==0?-1:(radiusIndex-1)*4,border.isChecked());
    }
    private static void decorate(AlertDialog d){
        try{Class.forName("widgetify.extension.ModernUi").getMethod("decorateNativeDialog",android.app.Dialog.class).invoke(null,d);}catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    private static void copyCode(Activity a,String code){
        try{android.content.ClipboardManager clipboard=(android.content.ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE);if(clipboard==null)throw new IllegalStateException();clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Widgetify appearance",code));toast(a,"Appearance copied.");}
        catch(RuntimeException e){toast(a,"Unable to copy appearance.");}
    }
    private static View codeView(Activity a,String code){
        TextView text=new TextView(a);text.setText(code);text.setTextIsSelectable(true);text.setPadding(dp(a,20),dp(a,12),dp(a,20),dp(a,12));
        ScrollView scroll=new ScrollView(a);scroll.addView(text);return scroll;
    }
    private static void exportPreset(Activity a,AppearanceOptions options){
        String code=options.portable();
        AlertDialog d=new AlertDialog.Builder(a).setTitle("Export appearance preset").setMessage("Copy the current preview, or export all saved appearances as a collection.").setView(codeView(a,code))
            .setNegativeButton("Close",null).setNeutralButton("All saved",(dialog,which)->exportAll(a)).setPositiveButton("Copy",(dialog,which)->copyCode(a,code)).create();d.show();decorate(d);
    }
    private static void exportAll(Activity a){
        try{
            String code=exportCollection(a);
            if(code==null){toast(a,"No saved widget appearances.");return;}
            AlertDialog d=new AlertDialog.Builder(a).setTitle("Export saved appearances").setMessage((code.split("\n").length-1)+" saved presets. Slot numbers are labels only. No sources or page data are included.").setView(codeView(a,code)).setNegativeButton("Close",null).setPositiveButton("Copy",(dialog,which)->copyCode(a,code)).create();d.show();decorate(d);event("backup_exported",0);
        }catch(IOException|RuntimeException|LinkageError e){toast(a,"Unable to export saved appearances. No settings changed.");event("backup_export_error",0);}
    }
    /** Read-only bridge for the optional collection exporter. */
    public static String exportCollection(Activity a)throws IOException {
            // Only existing, owned widget IDs with an actual saved appearance record.
            // Read strictly: a corrupt record aborts export instead of becoming defaults.
            String[] names=a.getFilesDir().list();if(names==null)throw new IOException("list");
            java.util.SortedSet<Integer> ids=new java.util.TreeSet<>();
            java.util.regex.Pattern pattern=java.util.regex.Pattern.compile("widgetify-appearance-([1-9][0-9]{0,9})\\.bin(?:\\.bak)?");
            AppWidgetManager manager=AppWidgetManager.getInstance(a);
            for(String name:names){java.util.regex.Matcher match=pattern.matcher(name);if(!match.matches())continue;
                int id;try{id=Integer.parseInt(match.group(1));}catch(NumberFormatException ignored){continue;}
                android.appwidget.AppWidgetProviderInfo info=manager.getAppWidgetInfo(id);
                if(info!=null&&info.provider!=null&&a.getPackageName().equals(info.provider.getPackageName()))ids.add(id);
                if(ids.size()>AppearanceBackup.MAX_RECORDS)throw new IllegalArgumentException("record count");
            }
            if(ids.isEmpty())return null;
            java.util.SortedMap<Integer,AppearanceOptions> records=new java.util.TreeMap<>();
            for(int id:ids)try(DataInputStream in=new DataInputStream(file(a,id).openRead())){records.put(id,AppearanceOptions.read(in));}
            return AppearanceBackup.encode(records);
    }
    private static void selectPreset(Activity a,java.util.SortedMap<Integer,AppearanceOptions> records,java.util.function.Consumer<AppearanceOptions> accept){
        java.util.List<AppearanceOptions> choices=new java.util.ArrayList<>(records.values());
        String[] labels=new String[choices.size()];int i=0;
        for(java.util.Map.Entry<Integer,AppearanceOptions> entry:records.entrySet()){
            AppearanceOptions o=entry.getValue();labels[i++]="Saved slot "+entry.getKey()+" · "+(o.enabled?"Custom, "+o.size+" sp":"Native appearance");
        }
        AlertDialog d=new AlertDialog.Builder(a).setTitle("Choose appearance to preview").setItems(labels,(dialog,which)->{accept.accept(choices.get(which));event("backup_preview",0);}).setNegativeButton("Cancel",null).create();d.show();decorate(d);
    }
    private static void importPreset(Activity a,java.util.function.Consumer<AppearanceOptions> accept){
        android.widget.EditText input=new android.widget.EditText(a);input.setSingleLine(false);input.setMinLines(2);input.setMaxLines(5);input.setHint("WAP1:… or WAB1 collection");input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(AppearanceBackup.MAX_LENGTH+1)});
        LinearLayout panel=new LinearLayout(a);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(a,20),dp(a,8),dp(a,20),dp(a,8));panel.addView(input,new LinearLayout.LayoutParams(-1,-2));
        AlertDialog d=new AlertDialog.Builder(a).setTitle("Import appearance preset").setMessage("Paste a preset or a collection. Choose a preview, then Apply in the appearance editor to save only this widget.").setView(panel).setNegativeButton("Cancel",null).setPositiveButton("Load preview",null).create();d.show();decorate(d);
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            try{String text=input.getText().toString();if(text.trim().startsWith(AppearanceBackup.HEADER)){
                    java.util.SortedMap<Integer,AppearanceOptions> records=AppearanceBackup.decode(text);selectPreset(a,records,accept);d.dismiss();
                }else{AppearanceOptions o=AppearanceOptions.fromPortable(text);accept.accept(o);d.dismiss();}}
            catch(IllegalArgumentException e){input.setError("Invalid or unsupported appearance backup");event("backup_import_error",0);}
            catch(RuntimeException|LinkageError e){input.setError("Unable to open appearance backup");event("backup_import_error",0);}
        });
    }
    private static android.widget.Button presetButton(Activity a,LinearLayout row,String label,boolean first){
        android.widget.Button b=new android.widget.Button(a);b.setText(label);b.setAllCaps(false);
        try{Class.forName("widgetify.extension.ModernUi").getMethod("decorateSelectorButton",android.widget.Button.class).invoke(null,b);}catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        // Compact utility pair: one row, 48dp minimum touch height, less visible padding.
        b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP,13);b.setMinHeight(dp(a,48));b.setMinimumHeight(dp(a,48));b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(a,6),dp(a,2),dp(a,6),dp(a,2));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1f);lp.setMarginEnd(first?dp(a,6):0);row.addView(b,lp);return b;
    }
    private static void show(Activity a,int id){
        try{
            AppearanceOptions old=load(a,id);LinearLayout content=new LinearLayout(a);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(a,20),dp(a,8),dp(a,20),dp(a,8));
            CheckBox enable=new CheckBox(a);enable.setText("Enable custom appearance for this widget");enable.setChecked(old.enabled);content.addView(enable);
            LinearLayout preview=new LinearLayout(a);preview.setOrientation(LinearLayout.VERTICAL);preview.setPadding(dp(a,8),dp(a,8),dp(a,8),dp(a,6));
            TextView sample=new TextView(a);sample.setText("Widget preview");sample.setTextColor(0xffe7d9ef);sample.setGravity(Gravity.CENTER);sample.setMinHeight(dp(a,48));preview.addView(sample,new LinearLayout.LayoutParams(-1,-2));
            TextView status=new TextView(a);status.setTextColor(0xffffffff);status.setPadding(dp(a,3),0,dp(a,3),0);preview.addView(status,new LinearLayout.LayoutParams(-1,-2));content.addView(preview,new LinearLayout.LayoutParams(-1,-2));
            Spinner mode=spinner(a,content,"Subtitle content",new String[]{"Native (keep existing format)","Short time","Last update label + time","Hidden"},old.mode);
            Spinner alignment=spinner(a,content,"Subtitle alignment",new String[]{"Left","Center","Right"},old.alignment);
            Spinner bg=spinner(a,content,"Subtitle background",new String[]{"Solid","Glass (translucent)","None"},old.background);
            String[] sizes=new String[11];for(int i=0;i<sizes.length;i++)sizes[i]=(8+i)+" sp";
            Spinner size=spinner(a,content,"Subtitle size",sizes,old.size-8);
            Spinner radius=spinner(a,content,"Additional corner clipping",new String[]{"Native","0 dp","4 dp","8 dp","12 dp","16 dp","20 dp","24 dp","28 dp"},old.radius<0?0:old.radius/4+1);
            CheckBox border=new CheckBox(a);border.setText("Show accent border");border.setChecked(old.border);content.addView(border);
            TextView note=new TextView(a);note.setText("Applies on the next widget update. Existing title, skin and launcher clipping remain in control. Native status messages are preserved unless Hidden is selected.");note.setTextSize(12);content.addView(note);
            Runnable update=()->{AppearanceOptions o=selection(enable,mode,alignment,bg,size,radius,border);GradientDrawable fill=new GradientDrawable();fill.setColor(0xff35263f);fill.setCornerRadius(dp(a,o.enabled&&o.radius>=0?o.radius:12));if(o.enabled&&o.border)fill.setStroke(dp(a,1),0xffc65aff);preview.setBackground(fill);String text=o.enabled?o.subtitle("07:02"):"07:02";status.setVisibility(text==null?View.GONE:View.VISIBLE);status.setText(text);status.setTextSize(o.enabled?o.size:11);status.setGravity(AppearanceRenderer.gravity(o.enabled?o.alignment:AppearanceOptions.RIGHT));status.setBackgroundColor(o.enabled?o.backgroundColor():0x80000000);};
            AdapterView.OnItemSelectedListener listener=new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int position,long itemId){update.run();}public void onNothingSelected(AdapterView<?> p){}};
            for(Spinner sp:new Spinner[]{mode,alignment,bg,size,radius})sp.setOnItemSelectedListener(listener);
            enable.setOnCheckedChangeListener((b,checked)->update.run());border.setOnCheckedChangeListener((b,checked)->update.run());update.run();
            LinearLayout presetActions=new LinearLayout(a);presetActions.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams actionsLp=new LinearLayout.LayoutParams(-1,-2);actionsLp.topMargin=dp(a,6);content.addView(presetActions,actionsLp);
            android.widget.Button export=presetButton(a,presetActions,"Export preset",true),restore=presetButton(a,presetActions,"Import preset",false);
            export.setOnClickListener(v->exportPreset(a,selection(enable,mode,alignment,bg,size,radius,border)));
            restore.setOnClickListener(v->importPreset(a,o->{
                enable.setChecked(o.enabled);mode.setSelection(o.mode);alignment.setSelection(o.alignment);bg.setSelection(o.background);size.setSelection(o.size-8);radius.setSelection(o.radius<0?0:o.radius/4+1);border.setChecked(o.border);update.run();
            }));
            ScrollView sc=new ScrollView(a);sc.addView(content);AlertDialog d=new AlertDialog.Builder(a).setTitle("Widget appearance").setView(sc).setNegativeButton("Cancel",null).setNeutralButton("Reset",null).setPositiveButton("Apply",null).create();d.show();
            try{Class.forName("widgetify.extension.ModernUi").getMethod("decorateNativeDialog",android.app.Dialog.class).invoke(null,d);}catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->save(a,id,selection(enable,mode,alignment,bg,size,radius,border),d));
            d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->save(a,id,AppearanceOptions.defaults(),d));
        }catch(RuntimeException|LinkageError e){toast(a,"Unable to open widget appearance.");event("editor_error",id);}
    }
    private static void save(Activity a,int id,AppearanceOptions options,AlertDialog d){
        if(!valid(a,id)||!store(a,id,options)){toast(a,"Appearance not saved.");event("save_error",id);return;}
        event(options.enabled?"saved":"reset",id);d.dismiss();toast(a,"Appearance saved. Use Update Now to apply.");
    }
    private static int drawable(Context c,int radius){
        String name="widgetify_appearance_border_"+radius;int id=c.getResources().getIdentifier(name,"drawable",c.getPackageName());
        if(id==0)id=c.getResources().getIdentifier(name,"drawable","com.binarysmith.webclipwidget.ad");return id;
    }
    /** Native full RemoteViews only: no new publisher, scheduling, bitmap or capture mutation. */
    public static void apply(Context c,int id,RemoteViews rv,String nativeText){
        if(Build.VERSION.SDK_INT<31||c==null||rv==null||id<=0)return;
        try{
            AppearanceOptions o=load(c,id);
            int border=o.enabled&&o.border?drawable(c,o.borderRadius()):0;
            AppearanceRenderer.apply(rv,o,nativeText,border);
            if(o.enabled){if(o.border&&border==0)event("border_resource_missing",id);event("applied",id);}
        }catch(RuntimeException|LinkageError|OutOfMemoryError e){Log.w(TAG,"Appearance skipped: "+e.getClass().getSimpleName());event("apply_error",id);}
    }
}
