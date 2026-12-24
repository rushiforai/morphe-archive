package xyz.urro.transit;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.StatusBarNotification;
import android.text.SpannableString;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;

/** Refresh only tracked GO text views and an already-existing GO notification. */
public final class LiveReminders {
 private static final ArrayList<Entry> views=new ArrayList<>();
 private static volatile WeakReference<Object> service=new WeakReference<>(null),model=new WeakReference<>(null);
 private static final Handler main=new Handler(Looper.getMainLooper());
 private static final class Entry {
  final WeakReference<TextView> view;final Object smart;final SpannableString original;String rendered;
  Entry(TextView view,Object smart,SpannableString original,String rendered){this.view=new WeakReference<>(view);this.smart=smart;this.original=original;this.rendered=rendered;}
 }
 static synchronized void track(TextView view,Object smart,SpannableString original,String rendered,boolean eligible){
  if(view==null)return;
  for(Iterator<Entry> i=views.iterator();i.hasNext();){Entry e=i.next();if(e.view.get()==null||e.view.get()==view)i.remove();}
  if(eligible){if(views.size()>=128)views.remove(0);views.add(new Entry(view,smart,original,rendered));}
 }
 /** GoService.a(GOLiveActivityPlatformData) entry: runs for every GO live update. */
 public static void notification(Object owner,Object data){
  try{
   service=new WeakReference<>(owner);model=new WeakReference<>(data);
   GoActivityTransmitter.onLive(TransitHooks.appContext(),data);
  }catch(RuntimeException|LinkageError e){Failures.report("GO live update",e);}
 }
 /** GO ended: keep nothing from its service, model or screens. */
 static synchronized void release(){service.clear();model.clear();views.clear();}
 static void refresh(Context context){main.post(()->{
  try{refreshNow(context);}catch(RuntimeException|LinkageError e){Failures.report("GO reminder refresh",e);}
 });}
 private static synchronized void refreshNow(Context context){
  GoComposeReminders.refresh();
  for(Iterator<Entry> i=views.iterator();i.hasNext();){
   Entry e=i.next();TextView v=e.view.get();if(v==null){i.remove();continue;}
   // Don't overwrite a recycled or otherwise edited view.
   if(!v.getText().toString().equals(e.rendered)){i.remove();continue;}
   String rendered=TransitHooks.text(e.smart,e.original.toString());
   v.setText(rendered.equals(e.original.toString())?e.original:new SpannableString(rendered));e.rendered=rendered;
  }
  Object owner=service.get(),data=model.get();if(owner==null||data==null)return;
  try{
   NotificationManager manager=context.getSystemService(NotificationManager.class);
   StatusBarNotification target=null;
   for(StatusBarNotification n:manager.getActiveNotifications())if("go_mode".equals(n.getNotification().getChannelId())){
    if(target!=null)return;target=n;
   }
   if(target==null)return; // Never recreate a canceled GO notification.
   Notification updated=(Notification)owner.getClass().getMethod("a",data.getClass()).invoke(owner,data);
   updated.flags|=Notification.FLAG_ONLY_ALERT_ONCE;
   manager.notify(target.getTag(),target.getId(),updated);
  }catch(ReflectiveOperationException e){Failures.report("GO notification refresh",e);}
 }
}
