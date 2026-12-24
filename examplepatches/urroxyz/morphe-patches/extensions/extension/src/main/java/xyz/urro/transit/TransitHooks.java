package xyz.urro.transit;

import android.app.Activity;
import android.app.Application;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.Editable;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;

/** Exact-version adapter; reflection is limited to public, inspected Transit model APIs. */
public final class TransitHooks {
 private static Application app;
 // SharedPreferences only holds listeners weakly, so this field keeps it alive for the process.
 private static final SharedPreferences.OnSharedPreferenceChangeListener PREF_LISTENER=(p,k)->{
  if("activity_spoof".equals(k))GoActivityTransmitter.preferenceChanged();else LiveReminders.refresh(app);
 };
 private static WeakReference<Activity> activity=new WeakReference<>(null);
 private static final ArrayList<WeakReference<Object>> marked=new ArrayList<>();
 private static volatile boolean bikeFeature,activityFeature;
 /** Injected by the Bike mode patch. */
 public static void enableBike(){bikeFeature=true;}
 /** Injected by the Physical Activity spoof [TRANSMITTER] patch. */
 public static void enableActivity(){activityFeature=true;}
 static boolean activityFeature(){return activityFeature;}
 public static void init(Application a){
  if(app!=null)return;app=a;
  try{
   GoActivityTransmitter.init(a);
   prefs().registerOnSharedPreferenceChangeListener(PREF_LISTENER);
   a.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){
    public void onActivityResumed(Activity a){activity=new WeakReference<>(a);}
    public void onActivityPaused(Activity a){if(activity.get()==a)activity.clear();}
    public void onActivityCreated(Activity a,Bundle b){} public void onActivityStarted(Activity a){}
    public void onActivityStopped(Activity a){} public void onActivitySaveInstanceState(Activity a,Bundle b){}
    public void onActivityDestroyed(Activity a){}
   });
  }catch(RuntimeException|LinkageError e){Failures.report("Startup",e);}
 }
 static android.content.Context appContext(){return app;}
 static SharedPreferences prefs(){return app.getSharedPreferences("xyz.urro.transit.go.v1",0);}
 public static synchronized void mark(Object smart){
  if(smart==null)return;
  for(Iterator<WeakReference<Object>> i=marked.iterator();i.hasNext();){Object o=i.next().get();if(o==null)i.remove();else if(o==smart)return;}
  // Bound cache even if the host retains many models. Identity, never value equality.
  if(marked.size()>=512)marked.remove(0);marked.add(new WeakReference<>(smart));
 }
 private static synchronized boolean marked(Object smart){for(WeakReference<Object> r:marked)if(r.get()==smart)return true;return false;}
 /** The reminder to show for a marked GO instruction, or the original text. */
 public static String text(Object smart,String original){
  if(app==null||original==null||!bikeFeature)return original;
  try{
   SharedPreferences p=prefs();if(!p.getBoolean("bike",false)||!marked(smart))return original;
   GoInstruction.Result r=GoInstruction.classify(original);
   ReminderFormatter.Event event;
   if(r.kind==GoInstruction.Kind.STOPS)event=ReminderFormatter.Event.STOPS;
   else if(r.kind==GoInstruction.Kind.NEXT)event=ReminderFormatter.Event.NEXT;
   else if(r.kind==GoInstruction.Kind.CURRENT)event=ReminderFormatter.Event.CURRENT;
   else return original;
   return ReminderFormatter.render(true,event,r.stops,p.getString(event.name(),null),original);
  }catch(RuntimeException|LinkageError e){Failures.report("GO reminder",e);return original;}
 }
 public static SpannableString styled(Object smart,SpannableString original,TextView view){
  if(original==null)return null;
  try{
   String plain=original.toString(),replacement=text(smart,plain);
   LiveReminders.track(view,smart,original,replacement,marked(smart));
   return replacement.equals(plain)?original:new SpannableString(replacement);
  }catch(RuntimeException|LinkageError e){Failures.report("Styled GO reminder",e);return original;}
 }
 static Object get(Object o,String name)throws ReflectiveOperationException{return o.getClass().getMethod(name).invoke(o);}
 static Object[] parts(Object o,int n)throws ReflectiveOperationException{Object[] p=new Object[n];for(int i=0;i<n;i++)p[i]=get(o,"component"+(i+1));return p;}
 static Object copy(Object o,Object[] args)throws ReflectiveOperationException{
  for(Method m:o.getClass().getMethods())if(m.getName().equals("copy")&&m.getParameterTypes().length==args.length)return m.invoke(o,args);
  throw new NoSuchMethodException("copy");
 }
 static Object label(Object old,String title)throws ReflectiveOperationException{Object[] p=parts(old,4);p[3]=title;return copy(old,p);}
 static Object subtitleLabel(Object oldLabel,String text)throws ReflectiveOperationException{
  ClassLoader c=oldLabel.getClass().getClassLoader();
  Object color=Class.forName("com.thetransitapp.droid.shared.model.cpp.Colors",false,c).getField("Q").get(null);
  Object style=Enum.valueOf((Class<Enum>)Class.forName("djinni.java.src.TransitTextStyle",false,c),"Style_14_18_Regular");
  Object lcase=Enum.valueOf((Class<Enum>)Class.forName("djinni.java.src.LetterCase",false,c),"Default");
  return oldLabel.getClass().getConstructor(color.getClass(),style.getClass(),lcase.getClass(),String.class).newInstance(color,style,lcase,text);
 }
 static Object action(ClassLoader c,String key)throws ReflectiveOperationException{
  return Class.forName("com.thetransitapp.droid.shared.model.cpp.UserAction",false,c).getConstructor(String.class,String.class).newInstance("xyz.urro.transit."+key,"");
 }
 static Object rowButton(Object oldToggle,String key,String title,String subtitle)throws ReflectiveOperationException{
  Object[] p=parts(oldToggle,17);ClassLoader c=oldToggle.getClass().getClassLoader();
  Class<?> cType=Class.forName("djinni.java.src.ComponentType",false,c),cWidth=Class.forName("djinni.java.src.ComponentRelativeWidth",false,c),
   cAccess=Class.forName("djinni.java.src.Accessibility",false,c),cLabel=Class.forName("djinni.java.src.Label",false,c),
   cAction=Class.forName("com.thetransitapp.droid.shared.model.cpp.UserAction",false,c),cButton=Class.forName("djinni.java.src.Button",false,c),
   cMenu=Class.forName("djinni.java.src.ContextMenu",false,c),cSmartLabel=Class.forName("djinni.java.src.SmartLabel",false,c);
  Object type=Enum.valueOf((Class<Enum>)cType,"RowButton");
  Object act=action(c,key);
  return Class.forName("djinni.java.src.RowButtonComponent",false,c)
   .getConstructor(String.class,cType,cWidth,Integer.class,boolean.class,boolean.class,int.class,cAccess,cLabel,cAction,cAction,cLabel,cButton,cMenu,Integer.class,cSmartLabel,int.class,int.class,int.class)
   .newInstance("xyz.urro.transit."+key,type,p[2],p[3],false,true,0,null,label(p[8],title),act,null,subtitle==null?null:subtitleLabel(p[8],subtitle),null,null,null,null,0,4,12);
 }
 static Object toggle(Object old,String key,String title,String description,boolean checked)throws ReflectiveOperationException{
  Object[] p=parts(old,17);p[0]="xyz.urro.transit."+key;p[8]=label(p[8],title);
  String rawDesc=p[10]==null?"":String.valueOf(get(p[10],"component1"));
  int endTag=rawDesc.indexOf('>');
  String prefix=(rawDesc.startsWith("<color|")&&endTag>0)?rawDesc.substring(0,endTag+1):"<color|5e7a82/c6c6ca>";
  p[10]=Class.forName("com.thetransitapp.droid.shared.model.cpp.SmartString",false,old.getClass().getClassLoader()).getConstructor(String.class).newInstance(prefix+description);
  p[7]=null;p[13]=checked;p[14]=action(old.getClass().getClassLoader(),key);p[15]=p[14];p[16]=null;
  return copy(old,p);
 }
 /** Patched ProfileBottomSheet.getComponents(): reads the unpatched list, then decorates a copy. */
 public static ArrayList decorate(Object model){
  return decorate(model,components(model));
 }
 private static ArrayList components(Object model){
  try{return (ArrayList)get(model,"component3");}
  catch(ReflectiveOperationException|LinkageError|RuntimeException e){Failures.report("Settings list",e);return new ArrayList();}
 }
 /** Return a copy, never mutate an existing immutable model list. Fail closed on unknown layout. */
 static ArrayList decorate(Object model,ArrayList original){
  if(app==null||original==null)return original;
  try{
   Object header=get(model,"getHeader");String title=(String)get(get(header,"getTitle"),"getText");
   String subtitle="";try{Object s=get(header,"getSubtitle");if(s!=null)subtitle=(String)get(s,"getText");}catch(ReflectiveOperationException ignored){}
   boolean go=title.equalsIgnoreCase("GO Settings")&&subtitle.toLowerCase(Locale.ROOT).contains("transit");
   boolean settings=title.equalsIgnoreCase("Settings and accessibility");
   if(!go&&!settings)return original;
   Object template=null, heading=null;int at=-1;boolean reminder=false,rate=false;
   for(int i=0;i<original.size();i++){
    Object o=original.get(i);
    if(o.getClass().getSimpleName().equals("LabelComponent")){
     String text=(String)get(get(o,"getLabel"),"getText");
     if(text.equalsIgnoreCase("ACCESSIBILITY")||text.equalsIgnoreCase("PREFERENCES"))heading=o;
    }
    if(o.getClass().getSimpleName().equals("ToggleComponent")){
     template=o;String text=(String)get(get(o,"getTitle"),"getText");
     if(text.equalsIgnoreCase("Send reminder"))reminder=true;
     if(text.toLowerCase(Locale.ROOT).contains("rate")&&text.toLowerCase(Locale.ROOT).contains("ride")){rate=true;at=i+1;}
    }
    if(String.valueOf(get(o,"getUid")).startsWith("xyz.urro.transit."))return original;
   }
   if(template==null)return original;
   ArrayList out=new ArrayList(original);
   if(go&&reminder&&rate&&bikeFeature){out.add(at,toggle(template,"bike","Bike mode","Specific wording to remind you about your bicycle when traveling.",prefs().getBoolean("bike",false)));}
   else if(settings){
    if(heading==null)return original;
    Object[] h=parts(heading,10);h[0]="xyz.urro.transit.heading";h[7]=null;h[8]=label(h[8],"MORPHE");out.add(copy(heading,h));
    // Also here, because GO Settings only gets the switch when all its rows are recognized.
    if(bikeFeature)out.add(toggle(template,"bike","Bike mode","Bicycle wording for GO reminders",prefs().getBoolean("bike",false)));
    if(bikeFeature)out.add(rowButton(template,"editor","Bike mode settings","Customize reminders; previews and reset to defaults"));
    if(activityFeature)out.add(toggle(template,"activity_spoof","Spoof Physical Activity","Tells patched receiver apps IN_VEHICLE while GO confirms you are aboard",prefs().getBoolean("activity_spoof",false)));
   }
   return out;
  }catch(ReflectiveOperationException|LinkageError|RuntimeException e){Failures.report("Settings entries",e);return original;}
 }
 public static boolean action(Object action){
  if(app==null||action==null)return false;
  try{
   String id=(String)action.getClass().getField("a").get(action);
   if(!id.startsWith("xyz.urro.transit."))return false;
   if(id.equals("xyz.urro.transit.bike"))prefs().edit().putBoolean("bike",!prefs().getBoolean("bike",false)).apply();
   else if(id.equals("xyz.urro.transit.activity_spoof"))prefs().edit().putBoolean("activity_spoof",!prefs().getBoolean("activity_spoof",false)).apply();
   else if(id.equals("xyz.urro.transit.editor")){Activity a=activity.get();if(a!=null)a.runOnUiThread(()->editor(a));}
   return true;
  }catch(ReflectiveOperationException|LinkageError|RuntimeException e){Failures.report("Settings action",e);return false;}
 }
 private static void editor(Activity a){
  if(a.isFinishing()||a.isDestroyed())return;
  try{showEditor(a);}catch(RuntimeException e){Failures.report("Bike reminder editor",e);}
 }
 private static void showEditor(Activity a){
  LinearLayout root=new LinearLayout(a);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(32,16,32,16);
  EditText[] fields=new EditText[3];String[] keys={"STOPS","NEXT","CURRENT"};
  TextView preview=new TextView(a);
  Runnable update=()->preview.setText("N = 1: "+ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,1,fields[0].getText().toString(),"")+"\nN = 2: "+ReminderFormatter.render(true,ReminderFormatter.Event.STOPS,2,fields[0].getText().toString(),""));
  for(int i=0;i<3;i++){fields[i]=new EditText(a);fields[i].setHint(new String[]{"Stops remaining","Next stop","Current stop"}[i]);fields[i].setFilters(new InputFilter[]{new InputFilter.LengthFilter(500)});fields[i].setText(ReminderFormatter.template(ReminderFormatter.Event.valueOf(keys[i]),prefs().getString(keys[i],null)));root.addView(fields[i]);}
  fields[0].addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int f){}public void onTextChanged(CharSequence s,int st,int b,int c){update.run();}public void afterTextChanged(Editable e){}});
  root.addView(preview);update.run();
  new AlertDialog.Builder(a).setTitle("Bike reminder templates").setView(root).setPositiveButton("Save",(d,w)->{SharedPreferences.Editor e=prefs().edit();for(int i=0;i<3;i++)e.putString(keys[i],fields[i].getText().toString());e.apply();})
   .setNeutralButton("Reset to defaults",(d,w)->{SharedPreferences.Editor e=prefs().edit();for(String k:keys)e.remove(k);e.apply();}) .setNegativeButton("Cancel",null).show();
 }
}
