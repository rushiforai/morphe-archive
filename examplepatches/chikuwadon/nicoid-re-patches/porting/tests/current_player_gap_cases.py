"""Run historical gesture and comment-regression assertions against current DEX.

Only Android, the native comment row owner and UI dispatch boundaries are
doubled. The gesture execution, batching, queue tickets, hydration and
metadata conversion bodies are the actual candidate's implementations.
"""
import os
from pathlib import Path
import re
import shutil
import subprocess

OWNERS = {'Dev118','Dev121','CommentBatchPolicy121','CommentRow267'}
EXACT = {'e/e/a/CommentListExtras$Meta'}
METHODS = {'Dev118': {'<clinit>', '<init>', 'action','execute','reflect'},
           'CommentRow267': {'context','put'}}
WIRE = {'e/e/a/'+name for name in (
    'Dev118$State','Dev113','Dev114','Dev112','CommentHistory$Job','CommentUi',
    'CommentContinuity118','CastControls218$1','PlayerGestures')}
WIRE.add('com/sauzask/nicoid/NicoidVideoFragment')


def select_methods(owner,c):
    if owner not in METHODS:
        return
    c.parseData()
    required=METHODS[owner]
    c.data.methods=[m for m in c.data.methods if m.id.name.decode() in required]
    if {m.id.name.decode() for m in c.data.methods}!=required:
        raise ValueError('current player policy method missing: '+owner)


def run_cases(rev, tmp, projected_cp, ecj):
    shared=Path(__file__).resolve().parent
    folder=tmp/'current-player-fixtures'
    fixtures=folder/'src'
    classes=folder/'classes'
    shutil.copytree(shared/'comment-batch141',fixtures)
    classes.mkdir()

    def put(name,text):
        f=fixtures/name; f.parent.mkdir(parents=True,exist_ok=True); f.write_text(text,encoding='utf8')

    def extend(name, anchor, change):
        dest=fixtures/name;original=dest.read_text(encoding='utf8')
        if original.count(anchor)!=1:
            raise ValueError('historical boundary changed: '+name)
        put(name,original.replace(anchor,change))

    # Only the newer SDK contracts/host service and native-row boundaries
    # are supplied; never compile a replacement Dev118/Dev121/CommentRow267.
    put('android/content/Context.java','package android.content; public class Context {}')
    put('android/app/Activity.java','package android.app; public class Activity extends android.content.Context {}')
    put('android/view/View.java','package android.view; public class View {public static final int FOCUS_DOWN=130;}')
    put('android/graphics/Path.java','package android.graphics; public class Path {}')
    put('android/widget/ScrollView.java',
        'package android.widget; public class ScrollView extends android.view.View {'
        'public int y=40;public boolean attached=true;public int getScrollY(){return y;}'
        'public boolean isAttachedToWindow(){return attached;}public void scrollTo(int x,int next){y=next;}'
        'public void smoothScrollTo(int x,int next){y=next;}public boolean fullScroll(int direction){y=999;return true;}}')
    put('android/util/Log.java','package android.util; public class Log {public static int w(String a,String b,Throwable t){throw new AssertionError(t);}}')
    put('e/e/a/GestureControls110.java',
        'package e.e.a; public class GestureControls110 {public static String mapped;public static int actions;'
        'public static String action(android.content.Context c,String g){return mapped;}'
        'public static void perform(android.app.Activity a,String g){actions++;}}')
    put('e/e/a/d0.java','package e.e.a; public class d0 {public String d;public org.json.JSONObject modernWatch;}')
    extend('e/e/a/CommentListExtras.java','public static int captures;',
        'public static final java.util.Map<Object,Object> meta=new java.util.WeakHashMap<>(); public static int captures;')
    extend('org/json/JSONObject.java','public JSONArray optJSONArray',
        'public JSONObject optJSONObject(String k){return (JSONObject)data.get(k);}\n public JSONArray optJSONArray')
    put('e/e/a/CurrentGesture136.java', '''package e.e.a;
import android.app.Activity;
import android.widget.ScrollView;
import java.lang.reflect.*;
public class CurrentGesture136 {
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 public static void main(String[] args)throws Exception{
   ScrollView v=new ScrollView();Activity a=new Activity();
   Constructor<?> ctor=Class.forName("e.e.a.Dev118$State").getDeclaredConstructor(ScrollView.class);ctor.setAccessible(true);
   Object state=ctor.newInstance(v);
   Method e=Dev118.class.getDeclaredMethod("execute",Activity.class,state.getClass(),String.class);e.setAccessible(true);
   v.y=180; GestureControls110.mapped="";e.invoke(null,a,state,"UD");check(v.y==180&&GestureControls110.actions==0,"unmapped");
   GestureControls110.mapped="top";e.invoke(null,a,state,"UD");check(v.y==0,"top");
   GestureControls110.mapped="bottom";e.invoke(null,a,state,"UD");check(v.y==999,"bottom");
   GestureControls110.mapped="next";e.invoke(null,a,state,"UD");check(v.y==40&&GestureControls110.actions==1,"restore before next");
   v.attached=false;v.y=90;e.invoke(null,a,state,"UD");check(v.y==90&&GestureControls110.actions==1,"detached");
   System.out.println("PASS actual gesture execute, five independent paths");
 }
}
''')
    sources=sorted(fixtures.rglob('*.java'))
    sources.append(rev/'v1.10.4/CommentBatchPolicy121Test.java')
    subprocess.run(['java','-XX:-UsePerfData','-jar',str(ecj),'-8','-nowarn','-proc:none',
                    '-cp',projected_cp,'-d',str(classes),*map(str,sources)],check=True)
    cp=str(classes)+os.pathsep+projected_cp
    for name in ('e.e.a.CurrentGesture136','e.e.a.Behavior141','CommentBatchPolicy121Test'):
        subprocess.run(['java','-XX:-UsePerfData','-Xverify:all','-cp',cp,name],check=True)


def verify_wiring(folder):
    def source(owner):
        name=owner if '/' in owner else 'e/e/a/'+owner
        return (folder/(name+'.smali')).read_text(encoding='utf8')

    def method(owner,name):
        matches=re.findall(r'^\.method (?:[^\n]* )?'+re.escape(name)+r'\([^\n]*\n([\s\S]*?)^\.end method',source(owner),re.M)
        if len(matches)!=1:raise ValueError('ambiguous current method: '+owner+'.'+name)
        return matches[0]

    def ordered(body,*terms):
        offset=0
        for term in terms:
            p=body.find(term,offset)
            if p<0:raise ValueError('missing or out-of-order current hook: '+term)
            offset=p+len(term)

    state=source('Dev118$State')
    for field in ('scroll','trace'):
        if not re.search(r'^\.field .*\b'+field+r':Ljava/lang/ref/WeakReference;$',state,re.M):
            raise ValueError('strong owner retained by gesture: '+field)
    for owner in ('Dev113','Dev114'):
        text=source(owner)
        ordered(text,'Dev112;->builder(','Dev112;->show(')
        if re.search(r'new-instance [^\n]* Landroid/app/AlertDialog\$Builder;',text):
            raise ValueError('bypassed common dialog factory: '+owner)

    job=method('CommentHistory$Job','run')
    callbacks=re.findall(r'invoke-static/range \{v(\d+) \.\. v(\d+)\}, Le/e/a/Dev121;->progress\(',job)
    if len(callbacks)!=1 or int(callbacks[0][1])-int(callbacks[0][0])!=2:
        raise ValueError('progress hook range')
    done='Le/e/a/Dev121;->done('
    if job.count(done)!=3 or len(re.findall(r'invoke-static/range \{p0 \.\. p0\}, '+re.escape(done),job))!=3:
        raise ValueError('normal/error job cleanup route changed')
    labels={m[1]:m.start() for m in re.finditer(r'^    (:\w+)\s*$',job,re.M)}
    ranges=[(labels[a],labels[b],labels[h]) for a,b,h in re.findall(r'\.catchall \{(:\w+) \.\. (:\w+)\} (:\w+)',job)]
    progress=job.index('Dev121;->progress(')
    if not any(a<progress<b and done in job[h:h+300] for a,b,h in ranges):
        raise ValueError('job progress lacks exceptional cleanup')
    if any(h!=g and max(a,c)<min(b,d) for a,b,h in ranges for c,d,g in ranges):
        raise ValueError('conflicting catch-all regions')
    for m in re.finditer(r'(?m)^    return-void$',job[progress:]):
        if done not in job[progress+max(0,m.start()-230):progress+m.start()]:
            raise ValueError('job exit after progress bypasses cleanup')

    apply=method('CommentUi','apply')
    ordered(apply,'Dev121;->ticket(','Dev121;->valid(','CommentContinuity118;->merge(','CommentUi;->publish(')
    publish=method('CommentUi','publish')
    ordered(publish,'Dev121;->valid(','CastControls218;->publish','CastComments213;->publish',
            'CommentGraph215;->publish','Dev121;->update(','CommentUi;->MAIN','Handler;->post(')
    merge=method('CommentContinuity118','merge')
    allocated=set(re.findall(r'new-instance (v\d+), Ljava/util/ArrayList;',merge))
    returned=set(re.findall(r'return-object (v\d+)',merge))
    if not allocated.intersection(returned) or any('return-object '+p in merge for p in ('p0','p1')):
        raise ValueError('merge no longer snapshots the producer list')
    ordered(source('CastControls218$1'),'Dev121;->ticket(','Dev121;->valid(','CastControls218;->access$2(')
    if ('invoke-static/range {p0 .. p1}, Le/e/a/Dev121;->controls(Ljava/lang/Object;Landroid/view/MotionEvent;)V'
        not in source('PlayerGestures')):
        raise ValueError('touch control callback disconnected')
    if source('com/sauzask/nicoid/NicoidVideoFragment').count('Dev121;->controls(Ljava/lang/Object;)V')!=3:
        raise ValueError('native playback controls lifecycle callbacks disconnected')
    print('PASS actual gesture ownership, dialog factory, comment cleanup / snapshot / fanout, native controls')
