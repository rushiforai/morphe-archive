"""Exercise the actual production remote-save controller with deterministic fake posts only.
Returns configured mock results, never uses the network or real account credentials.
Usage mirrors reg_epoch.py.
"""
from reg_style import types
from reg_epoch import run
types.update({
'android.text.Editable':'public interface Editable {}',
'android.view.ViewGroup':'public class ViewGroup extends View {public ViewGroup(android.content.Context c){super(c);}}',
'android.widget.Adapter':'public interface Adapter {}',
'android.widget.ListAdapter':'public interface ListAdapter extends Adapter {}',
'android.widget.BaseAdapter':'public abstract class BaseAdapter implements ListAdapter {public int changes; public void notifyDataSetChanged(){changes++;}}',
'android.widget.Button':'public class Button extends TextView{public Button(){super(null);}}',
'android.widget.ProgressBar':'public class ProgressBar extends android.view.View {public ProgressBar(){super(null);}}',
'android.app.Dialog':'public class Dialog {}',
'android.app.AlertDialog':'public class AlertDialog extends Dialog {public boolean showing=true,cancelable=true;public android.widget.Button add=new android.widget.Button(),cancel=new android.widget.Button();public void setCancelable(boolean b){cancelable=b;}public android.widget.Button getButton(int n){return n==-1?add:cancel;}public boolean isShowing(){return showing;}public void dismiss(){showing=false;}}',
'android.widget.EditText':'public class EditText extends TextView{ public String text="";public int inputType;public EditText(android.content.Context c){super(c);} public void setInputType(int n){inputType=n;}public void setSelectAllOnFocus(boolean b){}public android.text.Editable getText(){return new android.text.Editable(){public String toString(){return text;}};}}',
'android.view.View':'public class View{public Object tag;public boolean enabled=true;public int visibility;public android.graphics.drawable.Drawable background;public View(android.content.Context c){} public void setTag(Object o){tag=o;} public void setMinimumHeight(int h){} public void setPaddingRelative(int l,int t,int r,int b){} public void setBackgroundTintList(android.content.res.ColorStateList c){} public void setBackground(android.graphics.drawable.Drawable d){background=d;} public void setTextDirection(int d){} public void setEnabled(boolean b){enabled=b;}public void setVisibility(int v){visibility=v;}}',
'e.e.a.FeedbackHud219':'class FeedbackHud219{static String message;static android.app.Activity activity(android.content.Context c){return (android.app.Activity)c;}public static android.widget.Toast makeText(android.content.Context c,CharSequence m,int n){message=m.toString();return new android.widget.Toast();}}',
'e.e.a.AccountLists':'''class AccountLists{
static Runnable queued;static final java.util.ArrayList<String> writes=new java.util.ArrayList<>();static final java.util.ArrayList<String> memos=new java.util.ArrayList<>();
static java.util.ArrayDeque<Boolean> outcomes=new java.util.ArrayDeque<>();static boolean switchAfterPost;
interface Created{void done(String id,String name);}
static void runOnWorker265(Runnable r){if(queued!=null)throw new AssertionError("duplicate enqueue");queued=r;}
static void drain(){Runnable r=queued;queued=null;r.run();}
static boolean post265(String id,String v,String memo){writes.add(id+"/"+v);memos.add(memo);if(switchAfterPost)SessionCookies194.epoch++;return outcomes.remove();}
}''',
'e.e.a.RegEpochTest':'''import java.util.*;import android.app.Activity;import android.app.AlertDialog;import android.os.Handler;import android.widget.*;
public class RegEpochTest{
 static int n;static void ck(boolean b){if(!b)throw new AssertionError("check "+(n+1));n++;}
 static Registration265 controller(){Registration265 p=new Registration265(new Activity(),true);
 p.dialog=new AlertDialog();p.search=new EditText(p.c);p.note=new EditText(p.c);p.note.text="line 1\\nline 2";
 p.list=new ListView(p.c);p.progress=new ProgressBar();p.add=new Button();p.pending.addAll(Arrays.asList("sm1","sm2"));p.chosen="42";
 p.index.list("42",null,"one",1);p.index.list("43",null,"two",2);p.visible=p.index.visible(null,"",null);p.adapter=p.new Adapter();return p;}
 public static void main(String[] args){
  Registration265 p=controller();AccountLists.outcomes.addAll(Arrays.asList(true,false,true));
  p.remoteSave();p.remoteSave();ck(p.busy&&!p.dialog.cancelable&&!p.note.enabled);ck(AccountLists.writes.isEmpty());
  AccountLists.drain();Handler.drain();ck(!p.busy&&p.dialog.showing&&p.note.enabled);ck(p.pending.equals(Arrays.asList("sm2")));
  ck("42".equals(p.chosen)&&"42".equals(p.lockedDestination));ck(p.adapter.isEnabled(0)&&!p.adapter.isEnabled(1));ck(!p.add.enabled);ck("line 1\\nline 2".equals(p.note.text));ck(p.adapter.changes==1);
  p.remoteSave();AccountLists.drain();Handler.drain();ck(!p.dialog.showing&&p.pending.isEmpty());
  ck(AccountLists.writes.equals(Arrays.asList("42/sm1","42/sm2","42/sm2")));for(String memo:AccountLists.memos)ck(memo.equals("line 1\\nline 2"));
  Registration265 f=controller();AccountLists.outcomes.addAll(Arrays.asList(false,false));f.remoteSave();AccountLists.drain();Handler.drain();
  ck(f.dialog.showing&&f.pending.size()==2&&f.lockedDestination==null&&f.add.enabled);ck("42".equals(f.chosen)&&!f.note.text.isEmpty());
  Registration265 stale=controller();AccountLists.outcomes.add(true);AccountLists.switchAfterPost=true;int before=AccountLists.writes.size();stale.remoteSave();AccountLists.drain();Handler.drain();
  ck(AccountLists.writes.size()==before+1);ck(!stale.dialog.showing);ck(FeedbackHud219.message.contains("Account changed"));
  System.out.println("Registration265 actual partial retry/memo/duplicate/epoch: "+n+" checks passed");
 }
}'''
})
if __name__=='__main__':
 import sys
 from pathlib import Path
 run(*(Path(s).resolve() for s in sys.argv[1:]))
