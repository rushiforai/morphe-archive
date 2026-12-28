"""Run the actual compiled MenuOrigin, MenuOutcome, and IconMotion together."""
from pathlib import Path
import sys,runpy,tempfile,subprocess
T=dict(runpy.run_path(str(Path(__file__).with_name('motion_menu.py')))['T'])
T['android.view.View']=T['android.view.View'].replace(
    'public interface OnAttachStateChangeListener',
    'public interface OnClickListener{void onClick(View v);}\n public OnClickListener click; public void setOnClickListener(OnClickListener l){click=l;} public void performClick(){if(click!=null)click.onClick(this);}\n public interface OnAttachStateChangeListener')
T['e.e.a.OriginSpec']=r'''
import android.view.*;import android.app.*;import com.sauzask.nicoid.NicoidVideoFragment;
public final class OriginSpec {
 static int checks,clicks;
 static void ck(boolean x){if(!x)throw new AssertionError("origin check "+checks);checks++;}
 public static void main(String[] args){
   Activity host=new Activity();NicoidVideoFragment frag=new NicoidVideoFragment();
   for(int role:new int[]{1,5,6,7,9,11}){
      ViewGroup root=new ViewGroup(host);View v=new View(host);root.add(v);
      IconMotion265.wrap(v,new PlayerPanel310.Glyph(role),role);MenuOutcome265.bind(root,frag);
      int before=clicks;
      MenuOrigin265.install(v,source->{clicks++;ck(source==v);ck(MenuOutcome265.capture(host,role,"sm1")!=null);ck(MenuOutcome265.capture(host,role,"sm1")==null);});
      v.performClick();ck(clicks==before+1);ck(MenuOutcome265.capture(host,role,"sm1")==null);
      MenuOrigin265.install(v,source->{clicks++;ck(MenuOutcome265.capture(host,role,"sm2")==null);});
      v.performClick();ck(clicks==before+2);ck(MenuOutcome265.capture(host,role,"sm1")==null);
      MenuOrigin265.install(v,source->{clicks++;throw new IllegalStateException("original");});
      try{v.performClick();throw new AssertionError("swallowed native error");}catch(IllegalStateException e){ck(e.getMessage().equals("original"));}
      ck(clicks==before+3);ck(MenuOutcome265.capture(host,role,"sm1")==null);
      MenuOrigin265.install(v,source->{clicks++;ck(MenuOutcome265.capture(host,role,"sm1")==null);});
      v.enabled=false;v.performClick();ck(clicks==before+4);v.enabled=true;
      MenuOrigin265.install(v,null);v.performClick();ck(clicks==before+4);
   }
   View v=new View(host);IconMotion265.wrap(v,new PlayerPanel310.Glyph(8),8);
   int before=clicks;MenuOrigin265.install(v,source->{clicks++;ck(MenuOutcome265.capture(host,8,"sm1")==null);});
   v.performClick();ck(clicks==before+1);
   System.out.println("PASS real MenuOrigin dispatch + exact MenuOutcome scope "+checks+" host assertions");
 }
}'''
compiled,ecj=map(lambda x:Path(x).resolve(),sys.argv[1:3])
with tempfile.TemporaryDirectory() as tmp:
 base=Path(tmp);out=base/'classes';out.mkdir();paths=[]
 for n,s in T.items():
  p=base/'src'/(n.replace('.','/')+'.java');p.parent.mkdir(parents=True,exist_ok=True)
  p.write_text('package '+n.rsplit('.',1)[0]+';\n'+s);paths.append(p)
 subprocess.run(['java','-jar',str(ecj),'-8','-nowarn','-proc:none','-cp',str(compiled),'-d',str(out),*map(str,paths)],check=True)
 subprocess.run(['java','-Xverify:all','-cp',str(out)+':'+str(compiled),'e.e.a.OriginSpec'],check=True)
