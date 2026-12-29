"""Run the *production* VideoLinks267 on a plain JVM with isolated Android/stock doubles.
Optional parent smali inputs: --helper/--native (verify real patched entry points)."""
import argparse
from pathlib import Path
from tempfile import TemporaryDirectory
import os, shutil, subprocess, sys, zipfile
sys.dont_write_bytecode=True
from change import apply
HERE=Path(__file__).resolve().parent
# Compact boundary doubles: no networking, real clipboard or account changes.
SOURCES={
'android/content/Context':'public class Context {}',
'android/os/Parcelable':'public interface Parcelable {}',
'android/app/Activity':'public class Activity extends android.content.Context {public boolean dead; public boolean isDestroyed(){return dead;} public boolean isFinishing(){return false;} public android.content.Intent source=new android.content.Intent("entry"), sent; public int sends; public boolean fail; public android.content.Intent getIntent(){return source;} public String getPackageName(){return "self";} public android.content.pm.PackageManager getPackageManager(){return new android.content.pm.PackageManager();} public void startActivity(android.content.Intent i){if(fail)throw new android.content.ActivityNotFoundException();sent=i;sends++;}}',
'android/content/ActivityNotFoundException':'public class ActivityNotFoundException extends RuntimeException {}',
'android/net/Uri':'public class Uri {public final String v; private Uri(String s){v=s;} public static Uri parse(String s){return new Uri(s);} }',
'android/content/ComponentName':'public class ComponentName implements android.os.Parcelable {public final String pkg,name; public ComponentName(String p,String n){pkg=p;name=n;}}',
'android/content/Intent':'''public class Intent {public static final String ACTION_SEND="android.intent.action.SEND",ACTION_VIEW="android.intent.action.VIEW",EXTRA_TEXT="android.intent.extra.TEXT",EXTRA_EXCLUDE_COMPONENTS="android.intent.extra.EXCLUDE_COMPONENTS";
public String act,pkg,type;public android.net.Uri data; public Intent target; public java.util.Map<String,Object> extras=new java.util.HashMap<String,Object>();
public Intent(String a){act=a;}public Intent(String a,android.net.Uri u){act=a;data=u;}public Intent(Intent i){act=i.act;type=i.type;data=i.data;}public Intent setType(String t){type=t;return this;} public Intent setPackage(String p){pkg=p;return this;}
public String getStringExtra(String k){return (String)extras.get(k);}public Intent putExtra(String k,String v){extras.put(k,v);return this;}public Intent putExtra(String k,android.os.Parcelable[] vs){extras.put(k,vs);return this;} public static Intent createChooser(Intent t,CharSequence ignore){Intent i=new Intent("chooser");i.target=t;return i;}}''',
'android/content/pm/ActivityInfo':'public class ActivityInfo {public String packageName,name;}',
'android/content/pm/ResolveInfo':'public class ResolveInfo {public ActivityInfo activityInfo=new ActivityInfo(); public ResolveInfo(String p,String n){activityInfo.packageName=p;activityInfo.name=n;}}',
'android/content/pm/PackageManager':'public class PackageManager {public java.util.List<ResolveInfo> queryIntentActivities(android.content.Intent i,int flags){if(!"self".equals(i.pkg))throw new AssertionError("global package query");return java.util.Arrays.asList(new ResolveInfo("self","one"),new ResolveInfo("self","two"),new ResolveInfo("external","other"));}}',
'android/view/View':'public class View {public boolean shown=true,attached=true;public interface OnClickListener{void onClick(View v);}public OnClickListener click;public void setOnClickListener(OnClickListener l){click=l;}public boolean isShown(){return shown;}public boolean isAttachedToWindow(){return attached;}}',
'android/view/Menu':'public interface Menu {MenuItem findItem(int i); void removeItem(int i); MenuItem add(int g,int id,int order,CharSequence label);}',
'android/view/MenuItem':'public interface MenuItem {int SHOW_AS_ACTION_NEVER=0;interface OnMenuItemClickListener{boolean onMenuItemClick(MenuItem i);}int getItemId();boolean isVisible();MenuItem setVisible(boolean v);void setShowAsAction(int k);MenuItem setOnMenuItemClickListener(OnMenuItemClickListener l);}',
'e/e/a/Rows':'''import android.view.*;
class Rows implements Menu {java.util.Map<Integer,Row> rows=new java.util.LinkedHashMap<>();public Row findItem(int i){return rows.get(i);}public void removeItem(int i){rows.remove(i);}public Row add(int g,int id,int order,CharSequence label){if(rows.containsKey(id))throw new AssertionError("duplicate");Row item=new Row(id,label);rows.put(id,item);return item;}}
class Row implements MenuItem {public MenuItem.OnMenuItemClickListener click;final int id;final CharSequence text;boolean visible=true; Row(int i,CharSequence l){id=i;text=l;}public int getItemId(){return id;}public boolean isVisible(){return visible;}public MenuItem setVisible(boolean v){visible=v;return this;}public void setShowAsAction(int k){if(k!=0)throw new AssertionError();}public MenuItem setOnMenuItemClickListener(MenuItem.OnMenuItemClickListener l){click=l;return this;}boolean press(){return click.onMenuItemClick(this);}}''',
'android/widget/Toast':'public class Toast {public static final int LENGTH_SHORT=0;public static int count;public static Toast makeText(android.content.Context c,CharSequence s,int n){return new Toast();}public void show(){count++;}}',
'com/sauzask/nicoid/NicoidVideoInfoActivity':'public class NicoidVideoInfoActivity extends android.app.Activity {public String E,F;}',
'com/sauzask/nicoid/NicoidVideoActivity':'public class NicoidVideoActivity extends android.app.Activity {public String u;public NicoidVideoFragment v;}',
'com/sauzask/nicoid/NicoidVideoFragment':'public class NicoidVideoFragment implements e.e.a.l3.g {public String b0,c0;}',
'com/sauzask/nicoid/NicoidVideoPlayerMenuFragment':'public class NicoidVideoPlayerMenuFragment {public android.app.Activity Z;public e.e.a.l3.g a0;}',
'e/e/a/l3/g':'public interface g {}',
'e/e/a/Fixtures':'''class PanelUi{static String tr(android.content.Context c,String a,String b,String d){return b;}}class v0{static String clip;static void a(String s,android.content.Context c){clip=s;}}
class VideoTabInlineController248{static boolean inline;static Object fragment;public static boolean videoChromeActive(android.app.Activity a){return inline;}public static Object switchPlayer248(android.app.Activity a){return fragment;}}
class MultiTabs227{static class Host{String currentId;int generation;}static final java.util.Map<android.app.Activity,Host> HOSTS=new java.util.HashMap<>();static SavedTabs227 value=new SavedTabs227();static SavedTabs227 data(){return value;}}
class SavedTabs227{static class Tab{VideoTabHistory248 videoHistory248=new VideoTabHistory248();}java.util.Map<String,Tab> rows=new java.util.HashMap<>();Tab find(String id){return rows.get(id);}}
class VideoTabHistory248{static class Entry{String videoId,title;int page;Entry(String i,int p){videoId=i;title="video";page=p;}}Entry e; Entry current(){return e;}static boolean isVideoId(String id){return id!=null && id.length()<=32 && id.matches("(?:(?:sm|ss|so|nm))?[0-9]+");}}''',
'e/e/a/Run':'''import android.app.*;import android.content.*;import android.view.*;import com.sauzask.nicoid.*;
public class Run {
static int n;static final int COPY=0x67d1,OPEN=COPY+1,SHARE=COPY+2;
static void ok(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
static void payload(Activity a,boolean share,String expected){Intent c=a.sent;ok("chooser".equals(c.act));ok(c.target.pkg==null);ok(c.target.act.equals(share?Intent.ACTION_SEND:Intent.ACTION_VIEW));ok(share?expected.equals(c.target.getStringExtra(Intent.EXTRA_TEXT)):expected.equals(c.target.data.v));ok(share?"text/plain".equals(c.target.type):c.target.extras.isEmpty());ComponentName[] ex=(ComponentName[])c.extras.get(Intent.EXTRA_EXCLUDE_COMPONENTS);ok(ex.length==2);for(ComponentName e:ex)ok(e.pkg.equals("self"));}
public static void main(String[] z){NicoidVideoInfoActivity info=new NicoidVideoInfoActivity();info.E="sm47230968";info.F="Series";info.source.putExtra("secret","TOKEN");Rows m=new Rows();VideoLinks267.prepare(info,m);ok(m.rows.size()==3);VideoLinks267.prepare(info,m);ok(m.rows.size()==3);m.findItem(COPY).press();ok("https://nico.ms/sm47230968".equals(v0.clip));m.findItem(OPEN).press();payload(info,false,v0.clip);m.findItem(SHARE).press();payload(info,true,"Series "+v0.clip+" #nicoid #sm47230968");ok(info.sends==2);
for(String bad:new String[]{"",null,"sm12?access_key=TOKEN","https://example/sm99","sm😀","sm-4","sm12%2Fsecret"}){Row old=m.findItem(OPEN);info.E=bad;if(old!=null)old.press();VideoLinks267.prepare(info,m);ok(m.rows.isEmpty());ok(info.sends==2);}
info.E="nm3";info.fail=true;VideoLinks267.prepare(info,m);m.findItem(OPEN).press();ok(android.widget.Toast.count==1);info.fail=false;info.dead=true;VideoLinks267.prepare(info,m);ok(m.rows.isEmpty());info.dead=false;
m.add(0,0x7f0f00cf,0,"old open");m.add(0,0x7f0f00d2,0,"old share");m.add(0,99,0,"Settings");VideoLinks267.prepare(info,m);ok(m.rows.size()==4);m.findItem(0x7f0f00cf).press();payload(info,false,"https://nico.ms/nm3");m.findItem(0x7f0f00d2).press();payload(info,true,"Series https://nico.ms/nm3 #nicoid #nm3");
Row stockOpen=m.findItem(0x7f0f00cf),stockShare=m.findItem(0x7f0f00d2);MenuItem.OnMenuItemClickListener staleNative=stockOpen.click;int nativeSends=info.sends;
info.E=null;VideoLinks267.prepare(info,m);ok(!stockOpen.isVisible()&&!stockShare.isVisible());ok(m.findItem(COPY)==null);staleNative.onMenuItemClick(stockOpen);stockOpen.press();stockShare.press();ok(info.sends==nativeSends);
info.E="sm123";VideoLinks267.prepare(info,m);ok(stockOpen.isVisible()&&stockShare.isVisible());ok(m.rows.size()==4);stockOpen.press();payload(info,false,"https://nico.ms/sm123");
Rows hidden=new Rows();Row prehidden=hidden.add(0,0x7f0f00cf,0,"already hidden");prehidden.visible=false;info.E=null;VideoLinks267.prepare(info,hidden);info.E="sm124";VideoLinks267.prepare(info,hidden);ok(!prehidden.isVisible() && hidden.findItem(OPEN)!=null);

Activity list=new Activity();Rows lm=new Rows();lm.add(0,99,0,"Settings");VideoLinks267.prepare(list,lm);ok(lm.rows.size()==1);
Rows other=new Rows();Row unrelated=other.add(0,0x7f0f00cf,0,"Unrelated");MenuItem.OnMenuItemClickListener otherClick=(item)->false;unrelated.setOnMenuItemClickListener(otherClick);VideoLinks267.prepare(list,other);ok(unrelated.click==otherClick&&unrelated.visible);

MultiTabs227.Host host=new MultiTabs227.Host();MultiTabs227.HOSTS.put(list,host);host.currentId="a";SavedTabs227.Tab tab=new SavedTabs227.Tab();tab.videoHistory248.e=new VideoTabHistory248.Entry("sm1",1);MultiTabs227.data().rows.put("a",tab);VideoTabInlineController248.inline=true;VideoLinks267.prepare(list,lm);ok(lm.rows.size()==4);Row old=lm.findItem(SHARE);host.generation++;old.press();ok(list.sends==0);VideoLinks267.prepare(list,lm);lm.findItem(OPEN).press();payload(list,false,"https://nico.ms/sm1");
old=lm.findItem(SHARE);tab.videoHistory248.e=new VideoTabHistory248.Entry("sm2",0);old.press();ok(list.sends==1);VideoLinks267.prepare(list,lm);lm.findItem(COPY).press();ok("https://nico.ms/sm2".equals(v0.clip));NicoidVideoFragment player=new NicoidVideoFragment();player.b0="sm3";player.c0="Now";VideoTabInlineController248.fragment=player;VideoLinks267.prepare(list,lm);lm.findItem(OPEN).press();payload(list,false,"https://nico.ms/sm3");
NicoidVideoPlayerMenuFragment panel=new NicoidVideoPlayerMenuFragment();panel.Z=list;panel.a0=player;View v=new View();VideoLinks267.shareButton(v,panel,null);v.click.onClick(v);payload(list,true,"Now https://nico.ms/sm3 #nicoid #sm3");int sends=list.sends;VideoTabInlineController248.fragment=new Object();v.click.onClick(v);ok(sends==list.sends);VideoTabInlineController248.fragment=player;v.attached=false;v.click.onClick(v);ok(sends==list.sends);v.attached=true;VideoLinks267.openButton(v,panel,null);v.click.onClick(v);payload(list,false,"https://nico.ms/sm3");VideoTabInlineController248.inline=false;int beforeExit=list.sends;v.click.onClick(v);ok(list.sends==beforeExit);VideoLinks267.prepare(list,lm);ok(lm.rows.size()==1 && lm.findItem(99)!=null);
VideoTabInlineController248.inline=true;tab.videoHistory248.e=new VideoTabHistory248.Entry("sm4",1);v.click.onClick(v);ok(list.sends==beforeExit);VideoTabInlineController248.inline=false;

NicoidVideoActivity standalone=new NicoidVideoActivity();standalone.u="so99";Rows sm=new Rows();VideoLinks267.prepare(standalone,sm);sm.findItem(COPY).press();ok(v0.clip.endsWith("so99"));standalone.v=player;VideoLinks267.prepare(standalone,sm);sm.findItem(COPY).press();ok(v0.clip.endsWith("sm3"));
panel.Z=standalone;VideoLinks267.shareButton(v,panel,null);v.click.onClick(v);payload(standalone,true,"Now https://nico.ms/sm3 #nicoid #sm3");int standSends=standalone.sends;
standalone.v=null;v.click.onClick(v);ok(standalone.sends==standSends);standalone.v=new NicoidVideoFragment();v.click.onClick(v);ok(standalone.sends==standSends);
standalone.v=player;MultiTabs227.Host nativeHost=new MultiTabs227.Host();nativeHost.currentId="other";MultiTabs227.HOSTS.put(standalone,nativeHost);standalone.source.putExtra("nicoid_saved_tab_id","a");v.click.onClick(v);ok(standalone.sends==standSends);nativeHost.currentId="a";v.click.onClick(v);ok(standalone.sends==standSends+1);
System.out.println("PASS "+n+" video-link behavioral assertions");}
}'''
}
def main():
    ap=argparse.ArgumentParser(); ap.add_argument('--ecj',type=Path); ap.add_argument('--helper',type=Path);ap.add_argument('--native',type=Path)
    ap.add_argument('--candidate-helper',type=Path);ap.add_argument('--candidate-native',type=Path)
    ap.add_argument('--tool-cache',type=Path);ap.add_argument('--stock-smali',type=Path)
    ap.add_argument('--enjarify',type=Path,help='pinned Enjarify checkout, with --tool-cache and --candidate-helper/native to rerun the same assertions on actual code')
    args=ap.parse_args()
    with TemporaryDirectory() as tmp:
        w=Path(tmp); src=w/'src'; out=w/'classes';out.mkdir()
        for name,body in SOURCES.items():
            p=src/(name+'.java');p.parent.mkdir(parents=True,exist_ok=True)
            p.write_text('package '+name.rsplit('/',1)[0].replace('/','.')+';\n'+body+'\n')
        sources=[str(p) for p in sorted(src.rglob('*.java'))]+[str(HERE/'java/e/e/a/VideoLinks267.java')]
        compiler=['java','-jar',str(args.ecj),'-8','-nowarn'] if args.ecj else ['javac','-source','8','-target','8']
        subprocess.run(compiler+['-encoding','UTF-8','-proc:none','-d',str(out)]+sources,check=True)
        subprocess.run(['java','-cp',str(out),'e.e.a.Run'],check=True)
        if args.stock_smali:
            native=(args.stock_smali/'com/sauzask/nicoid')
            clip=(args.stock_smali/'e/e/a/v0.smali').read_text().split('.method public static a(Ljava/lang/String;Landroid/content/Context;)V',1)[1].split('.end method',1)[0]
            assert 'ClipboardManager;->setPrimaryClip' in clip and 'v0;->a(Ljava/lang/String;ILandroid/content/Context;)V' in clip
            p=(native/'NicoidVideoFragment.smali').read_text()
            assert all('.implements Le/e/a/l3/'+i+';' in p for i in ['f','c','m','j','l','g'])
            assert '.super Landroidx/fragment/app/Fragment;' in p
            assert '.super Landroidx/appcompat/app/AppCompatActivity;' in (native/'NicoidActivity.smali').read_text()
            assert all('VideoPlayerMenuFragment;' + '->a0:Le/e/a/l3/g;' in (native/('NicoidVideoPlayerMenuFragment$'+i+'.smali')).read_text() for i in ['b','c','k'])
            info=(native/'NicoidVideoInfoActivity.smali').read_text()
            create=info.split('.method public onCreateOptionsMenu(',1)[1].split('.end method',1)[0]
            selected=info.split('.method public onOptionsItemSelected(',1)[1].split('.end method',1)[0]
            for key in ('0x7f0f00cf','0x7f0f00d2'):
                assert key in create and key in selected
            assert 'setOnMenuItemClickListener' not in create
            # These resource IDs are created only by stock info Activity; the player's
            # native panel uses them as labels, not MenuItems. No foreign menu alters them.
            for path in args.stock_smali.rglob('*.smali'):
                body=path.read_text()
                if '0x7f0f00cf' in body or '0x7f0f00d2' in body:
                    assert path.name in ('NicoidVideoInfoActivity.smali','NicoidVideoPlayerMenuFragment.smali'), path
            print('PASS stock nicoid 6.49 ABI, legacy copy dialog, clipboard notification and native menu ownership')
        if args.native or args.helper:
            import json
            ownership=json.loads((HERE/'ownership.json').read_text()); roots={}
            for bucket,original in [('native',args.native),('helper',args.helper)]:
                roots[bucket]=w/bucket
                for desc in ownership[bucket]['replace']:
                    path=desc[1:-1]+'.smali';dest=roots[bucket]/path;dest.parent.mkdir(parents=True,exist_ok=True)
                    shutil.copyfile(original/path,dest)
            apply(roots)
            base=(roots['native']/'com/sauzask/nicoid/NicoidActivity.smali').read_text()
            assert 'VideoLinks267;->prepare' in base and 'Dev113;->prepareRelatedMenu279' in base and 'UiDialogs;->glassOverflow24' in base
            info=(args.native/'com/sauzask/nicoid/NicoidVideoInfoActivity.smali').read_text()
            assert 'NicoidActivity;->onMenuOpened' in info and 'Dev113;->infoMenu' in info
            assert 'NicoidActivity;->onPrepareOptionsMenu' in info and info.count('Dev113;->infoMenu')==2
            assert (roots['helper']/'e/e/a/Dev113.smali').read_text().count('VideoLinks267;->prepare')==2
            panel=(roots['native']/'com/sauzask/nicoid/NicoidVideoPlayerMenuFragment.smali').read_text()
            for meth in ['openButton','shareButton']: assert panel.count('VideoLinks267;->'+meth)==1
            assert 'MenuOrigin265;->install' in panel and 'PlayerPanel310;->role' in panel
            print('PASS real parent/native info/overflow/in-player action entry points, owned mutation preconditions')
        if args.candidate_helper or args.candidate_native:
            h=args.candidate_helper/'e/e/a'; n=args.candidate_native/'com/sauzask/nicoid'
            def method(path,sig):
                body=path.read_text()
                assert body.count(sig)==1, sig
                return body.split(sig,1)[1].split('.end method',1)[0]
            owner=h/'Dev113.smali'; new=h/'VideoLinks267.smali'; base=n/'NicoidActivity.smali'
            assert 'VideoLinks267;->prepare(' in method(owner,'.method public static prepareRelatedMenu279(')
            assert 'VideoLinks267;->prepare(' in method(owner,'.method public static infoMenu(')
            nativeInfo=n/'NicoidVideoInfoActivity.smali'
            assert all('Dev113;->infoMenu(' in method(nativeInfo,'.method public '+name+'(') for name in ('onMenuOpened','onPrepareOptionsMenu'))
            assert 'VideoLinks267;->prepare(' in method(base,'.method public onCreateOptionsMenu(')
            oc=method(base,'.method public onMenuOpened(');assert all(x in oc for x in ['VideoLinks267;->prepare(','Dev113;->prepareRelatedMenu279(','UiDialogs;->glassOverflow24('])
            inner=method(n/'NicoidVideoPlayerMenuFragment.smali','.method public a(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;')
            assert all(inner.count('VideoLinks267;->'+x+'(')==1 for x in ['openButton','shareButton'])
            code=new.read_text();assert all(x in code for x in ['Landroid/content/Intent;->createChooser(','Le/e/a/v0;->a(Ljava/lang/String;Landroid/content/Context;)V','Le/e/a/VideoTabInlineController248;->switchPlayer248(','Landroid/content/ComponentName;','https://nico.ms/'])
            print('PASS actual integrated helper, native menu delegates, platform chooser and stock clipboard references')
            if args.tool_cache or args.enjarify:
                assert args.tool_cache and args.enjarify
                section=w/'candidate/e/e/a';section.mkdir(parents=True);shutil.copyfile(new,section/new.name)
                cp=os.pathsep.join(str(j.resolve()) for j in sorted((args.tool_cache/'new').glob('*.jar')))
                subprocess.run(['java','-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','1',str(w/'candidate'),'-o',str(w/'slice.dex')],check=True)
                env={**os.environ,'PYTHONPATH':str(args.enjarify.resolve()),'PYTHONDONTWRITEBYTECODE':'1'}
                subprocess.run([sys.executable,'-B','-m','enjarify.main',str(w/'slice.dex'),'-o',str(w/'slice.jar')],check=True,env=env)
                with zipfile.ZipFile(w/'slice.jar') as z: assert set(z.namelist())=={'e/e/a/VideoLinks267.class'}
                # No source-compiled implementation can satisfy the second run.
                (out/'e/e/a/VideoLinks267.class').unlink()
                subprocess.run(['java','-cp',os.pathsep.join([str(w/'slice.jar'),str(out)]),'e.e.a.Run'],check=True)
                print('PASS integrated DEX behavioral replay')
if __name__=='__main__':main()
