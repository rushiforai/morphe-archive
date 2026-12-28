package app.morphe.extension.chmate;

import java.math.BigDecimal;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;

/** Saves user edits only; initial selection/layout callbacks never write preferences. */
final class LiveSettings {
    static final class Toggle extends Switch {
        private android.widget.CompoundButton.OnCheckedChangeListener external;
        Runnable changed;
        Runnable readSavedValue;
        private boolean syncing;
        Toggle(Context c) {
            super(c);
            super.setOnCheckedChangeListener((v,on)->{if(syncing)return;if(external!=null)external.onCheckedChanged(v,on);if(changed!=null)changed.run();
                String title=String.valueOf(getText());
                if(isPressed()&&(title.contains("次回起動")||title.contains("再起動が必要"))&&getContext() instanceof android.app.Activity)SettingsRestart.confirm((android.app.Activity)getContext());
            });
        }
        @Override public void setOnCheckedChangeListener(android.widget.CompoundButton.OnCheckedChangeListener l){external=l;}
        void syncSavedValue() {
            if (readSavedValue == null) return;
            syncing = true;
            try { readSavedValue.run(); } finally { syncing = false; }
        }
    }
    static final class Range extends android.widget.SeekBar {
        private OnSeekBarChangeListener listener;
        private boolean userChange, tracking;
        private java.util.function.IntFunction<String> valueLabel = String::valueOf;
        Range(Context context) {
            super(context);
            super.setOnSeekBarChangeListener(new OnSeekBarChangeListener() {
                public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                    if (listener != null) listener.onProgressChanged(bar, progress, fromUser || userChange);
                }
                public void onStartTrackingTouch(android.widget.SeekBar bar) {
                    if (listener != null) listener.onStartTrackingTouch(bar);
                }
                public void onStopTrackingTouch(android.widget.SeekBar bar) {
                    if (listener != null) listener.onStopTrackingTouch(bar);
                }
            });
        }
        @Override public void setOnSeekBarChangeListener(OnSeekBarChangeListener listener) {
            this.listener = listener;
        }
        void setValueLabel(java.util.function.IntFunction<String> valueLabel) { this.valueLabel = valueLabel; }
        String valueText() { return valueLabel.apply(getProgress()); }
        void userProgress(int value) {
            if (!tracking) {
                tracking = true;
                if (listener != null) listener.onStartTrackingTouch(this);
            }
            userChange = true;
            try { setProgress(value); }
            finally { userChange = false; }
        }
        void finishUserChange() {
            if (!tracking) return;
            tracking = false;
            if (listener != null) listener.onStopTrackingTouch(this);
        }
    }

    static final class Choice extends Spinner {
        private AdapterView.OnItemSelectedListener external;
        Runnable changed;
        Choice(Context c) {
            super(c);
            super.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
                public void onItemSelected(AdapterView<?> p,View v,int pos,long id){if(external!=null)external.onItemSelected(p,v,pos,id);if(changed!=null)changed.run();}
                public void onNothingSelected(AdapterView<?> p){if(external!=null)external.onNothingSelected(p);}
            });
        }
        @Override public void setOnItemSelectedListener(AdapterView.OnItemSelectedListener l){external=l;}
    }
    private final SharedPreferences prefs;
    private final Runnable refreshed;
    LiveSettings(SharedPreferences p,Runnable refreshed){this.prefs=p;this.refreshed=refreshed;}
    void toggle(Switch v,String key){toggle(v,key,null);}
    void toggle(Switch v,String key,Runnable effect){
        if(v==null)return;
        v.setTag(SettingLinkEntry.KEY_TAG,key);
        if(prefs==SettingsProfiles.prefs(v.getContext())){SettingsProfiles.booleanKey(key);SettingsProfiles.observedValue(key,v.isChecked());}
        final boolean initial=v.isChecked();
        final String marker=SettingsProfiles.toggleMarker(v,prefs,key,initial);
        if(key.equals(marker))SettingsProfiles.observeRowSetting(key,prefs.getBoolean(key,initial),initial);
        final boolean[] previous={initial};
        Toggle widget=(Toggle)v;
        widget.readSavedValue=()->{
            boolean saved=prefs.getBoolean(key,initial);
            if(saved!=previous[0]){previous[0]=saved;widget.setChecked(saved);}
        };
        widget.changed=()->{boolean value=v.isChecked();if(previous[0]==value)return;previous[0]=value;
            prefs.edit().putBoolean(key,value).apply();SettingsProfiles.observeRowValue(marker,value);if(effect!=null)effect.run();refreshed.run();SettingsEffects.changed(v.getContext(),key,value);};
    }
    void choice(Spinner v,String key){choice(v,key,i->i);}
    interface NumberValue { int value(int position); }
    void choice(Spinner v,String key,NumberValue value){
        if(v!=null)v.setTag(SettingLinkEntry.KEY_TAG,key);
        if(v!=null&&prefs==SettingsProfiles.prefs(v.getContext())){java.util.Set<Integer> allowed=new java.util.HashSet<>();for(int i=0;i<v.getCount();i++)allowed.add(value.value(i));SettingsProfiles.choiceKey(key,allowed);SettingsProfiles.observedValue(key,value.value(v.getSelectedItemPosition()));}
        boolean managed=v!=null&&prefs==SettingsProfiles.prefs(v.getContext());
        if(managed)SettingsProfiles.observeRowSetting(key,prefs.getInt(key,value.value(v.getSelectedItemPosition())),value.value(v.getSelectedItemPosition()));
        else if(v!=null)v.setTag(SettingsProfiles.CHANGE_MARKER_TAG,Boolean.FALSE);
        choice(v,()->{int selected=value.value(v.getSelectedItemPosition());prefs.edit().putInt(key,selected).apply();if(managed)SettingsProfiles.observeRowValue(key,selected);});
    }
    void choice(Spinner v,Runnable save){
        if(v==null)return;
        final int[] previous={v.getSelectedItemPosition()};
        ((Choice)v).changed=()->{int position=v.getSelectedItemPosition();if(position==previous[0])return;previous[0]=position;save.run();refreshed.run();};
    }
    static void watch(EditText v,Runnable save){
        if(v==null)return;
        v.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int count,int after){}
            public void onTextChanged(CharSequence s,int st,int before,int count){save.run();}
            public void afterTextChanged(Editable e){}
        });
    }
    void string(EditText v,String key){
        boolean managed=v!=null&&prefs==SettingsProfiles.prefs(v.getContext())&&!"archiveRouteTemplates".equals(key);
        if(v!=null){v.setTag(SettingLinkEntry.KEY_TAG,key);if(managed){SettingsProfiles.stringKey(key);SettingsProfiles.observeRowSetting(key,prefs.getString(key,v.getText().toString().trim()),v.getText().toString().trim());}
            else v.setTag(SettingsProfiles.CHANGE_MARKER_TAG,Boolean.FALSE);}
        watch(v,()->{String value=v.getText().toString().trim();prefs.edit().putString(key,value).apply();if(managed)SettingsProfiles.observeRowValue(key,value);refreshed.run();});
    }
    void number(EditText v,String key,int min,int max){
        boolean managed=v!=null&&prefs==SettingsProfiles.prefs(v.getContext());
        Object externalDefault=v!=null&&prefs==v.getContext().getSharedPreferences(SiteBoardGateway.PREFS,0)?SettingsProfiles.bakusaiDefaults().get(key):null;
        String marker=managed?key:externalDefault instanceof Integer?"row.bakusai."+key:null;
        if(v!=null){v.setTag(SettingLinkEntry.KEY_TAG,key);if(marker==null)v.setTag(SettingsProfiles.CHANGE_MARKER_TAG,Boolean.FALSE);try{
        int shown=Integer.parseInt(v.getText().toString().trim());
        if(managed&&shown>=min&&shown<=max)SettingsProfiles.observeRowSetting(key,prefs.getInt(key,shown),shown);
        else if(externalDefault instanceof Integer)SettingsProfiles.markExternalSetting(v,marker,shown,externalDefault,externalDefault,externalDefault);
    }catch(NumberFormatException ignored){}}watch(v,()->{
        try{int value=Integer.parseInt(v.getText().toString().trim());if(value<min||value>max)throw new NumberFormatException();
            v.setError(null);prefs.edit().putInt(key,value).apply();SettingsProfiles.observeRowValue(marker,value);refreshed.run();
        }catch(NumberFormatException e){v.setError(min+"〜"+max);}
    });if(v!=null&&prefs==SettingsProfiles.prefs(v.getContext()))SettingsProfiles.numberKey(key,min,max);}
    void decimalSeconds(EditText v, String key, int minMillis, int maxMillis) {
        if (v == null) return;
        v.setTag(SettingLinkEntry.KEY_TAG, key);
        try {
            int shown = secondsToMillis(v.getText().toString());
            if (shown >= minMillis && shown <= maxMillis)
                SettingsProfiles.observeRowSetting(key, prefs.getInt(key, shown), shown);
        } catch (RuntimeException ignored) { }
        watch(v, () -> {
            try {
                int value = secondsToMillis(v.getText().toString());
                if (value < minMillis || value > maxMillis) throw new NumberFormatException();
                v.setError(null);
                prefs.edit().putInt(key, value).apply();
                SettingsProfiles.observeRowValue(key, value);
                refreshed.run();
            } catch (RuntimeException invalid) {
                v.setError("0.1〜10秒（小数点以下3桁まで）");
            }
        });
        if (prefs == SettingsProfiles.prefs(v.getContext()))
            SettingsProfiles.numberKey(key, minMillis, maxMillis);
    }

    private static int secondsToMillis(String text) {
        String normalized = text == null ? "" : text.trim().replace(',', '.');
        return new BigDecimal(normalized).movePointRight(3).intValueExact();
    }
}
