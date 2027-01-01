"""Run before/after effective playback glass resolver DEX against Android tree doubles.
Public baseline MPP, candidate MPP, existing pinned enjarify tree, ECJ JAR, optional --bench.
Also accepts helpers' already extracted raw material DEX. No Android GPU/latency inference."""
from pathlib import Path
import os,subprocess,tempfile,sys,zipfile
files={
'android/graphics/Rect.java':'''package android.graphics;
public final class Rect { public int l,t,r,b; public Rect(){} public Rect(int x,int y,int z,int w){set(x,y,z,w);} public void set(int x,int y,int z,int w){l=x;t=y;r=z;b=w;} public int width(){return r-l;} public int height(){return b-t;}
 public boolean intersect(Rect v){if(l<v.r&&v.l<r&&t<v.b&&v.t<b){l=Math.max(l,v.l);r=Math.min(r,v.r);t=Math.max(t,v.t);b=Math.min(b,v.b);return true;}return false;}
 public boolean equals(Object a){if(!(a instanceof Rect))return false;Rect v=(Rect)a;return l==v.l&&t==v.t&&r==v.r&&b==v.b;}}''',
'android/view/ViewParent.java':'''package android.view; public interface ViewParent {}''',
'android/view/View.java':'''package android.view; import android.graphics.Rect;
 public class View implements ViewParent { public static long shown,rects,children; public int id; public boolean on=true,shownFlag=true; public ViewParent parent;public Rect bounds=new Rect(0,0,1080,600);
 public int getId(){return id;} public ViewParent getParent(){return parent;} public View findViewById(int id){return this.id==id?this:null;} public boolean isShown(){shown++;return shownFlag;}public boolean isAttachedToWindow(){return on;}
 public boolean getGlobalVisibleRect(Rect r){rects++;r.set(bounds.l,bounds.t,bounds.r,bounds.b);return r.width()>0&&r.height()>0;} }''',
'android/view/ViewGroup.java':'''package android.view; import java.util.ArrayList;
 public class ViewGroup extends View { public final ArrayList<View> a=new ArrayList<>();public int getChildCount(){return a.size();}public View getChildAt(int i){children++;return a.get(i);}public void add(View v){v.parent=this;a.add(v);}public View findViewById(int id){if(this.id==id)return this;for(View v:a){View w=v.findViewById(id);if(w!=null)return w;}return null;}}''',
'android/widget/ListView.java':'package android.widget; public class ListView extends android.view.ViewGroup {}',
'android/widget/ScrollView.java':'package android.widget; public class ScrollView extends android.view.ViewGroup {}',
'Probe.java':'''import java.lang.invoke.*;import java.net.*;import java.io.*;import java.util.*;import android.graphics.Rect;import android.view.*;import android.widget.*;
public class Probe {
 static MethodHandle[] calls=new MethodHandle[2];static volatile Object sink;static int checks;
 static ViewGroup root(){ViewGroup v=new ViewGroup();v.id=0x7f080155;return v;}
 static ViewGroup go(int which,View root)throws Throwable{return (ViewGroup)calls[which].invokeExact(root);}
 static ViewGroup check(View v)throws Throwable{ViewGroup a=go(0,v),b=go(1,v);if(a!=b)throw new AssertionError("candidate mismatch");checks++;return a;}
 static void expect(View v,View e)throws Throwable{if(check(v)!=e)throw new AssertionError("oracle mismatch");}
 static ViewGroup tree(Random r,int level){ViewGroup v=new ViewGroup();for(int i=0,n=r.nextInt(7)+1;i<n;i++){int k=r.nextInt(6);View c=(k==0&&level<4)?tree(r,level+1):k<=2?new ScrollView():k==3?new ListView():new View();c.on=r.nextInt(8)!=0;c.shownFlag=r.nextInt(8)!=0;if(r.nextBoolean()) c.bounds=new Rect(r.nextInt(100)-50,r.nextInt(200)-100,700+r.nextInt(500),100+r.nextInt(700));v.add(c);} return v;}
 static ViewGroup workload(int full){ViewGroup v=root();for(int i=0;i<8;i++){ViewGroup g=new ViewGroup();v.add(g);for(int j=0;j<24;j++){View x;
 if(j==2 || j==12){x=new ListView();x.bounds=new Rect(0,0,1080,100+i*25+j);}else x=new View();
 if(i==full&&j==2){x=new ScrollView();x.bounds=new Rect(-10,-20,1100,700);}g.add(x);}}return v;}
 static void bench(String label,View v)throws Throwable{int trials=41,reps=800; long[][] ns=new long[2][trials];long[][] ops=new long[2][3];
 for(int i=0;i<2000;i++)sink=go(i&1,v);for(int i=0;i<trials;i++)for(int k=0;k<2;k++){int side=k^(i&1);View.shown=View.rects=View.children=0;long t=System.nanoTime(); for(int j=0;j<reps;j++)sink=go(side,v);ns[side][i]=(System.nanoTime()-t)/reps; ops[side][0]=View.shown/reps;ops[side][1]=View.rects/reps;ops[side][2]=View.children/reps;}
 for(int i=0;i<2;i++){Arrays.sort(ns[i]);System.out.printf("%s %s median=%dns p95=%dns shown/rect/child=%s%n",label,i==0?"before":"after",ns[i][trials/2],ns[i][38],Arrays.toString(ops[i]));}}
 public static void main(String[] args)throws Throwable{for(int i=0;i<2;i++){URLClassLoader l=new URLClassLoader(new URL[]{new File(args[i]).toURI().toURL()},Probe.class.getClassLoader());Class<?> c=l.loadClass("e.e.a.PlaybackTabGlass316");calls[i]=MethodHandles.publicLookup().findStatic(c,"visible",MethodType.methodType(ViewGroup.class,View.class));}
 ViewGroup r=root();expect(null,null);expect(new View(),null);expect(r,null);ListView x=new ListView(); ScrollView y=new ScrollView();r.add(x);r.add(y);expect(r,x);x.bounds=new Rect(0,0,1079,600);expect(r,y);x.bounds=new Rect(-1,-1,1081,601);expect(r,x);x.on=false;expect(r,y);x.shownFlag=false;expect(r,y);y.bounds=new Rect(0,0,809,600);expect(r,null);y.bounds=new Rect(0,0,810,100);expect(r,y);r.on=false;expect(r,null);
 ViewGroup clipped=root();for(int i=0;i<255;i++)clipped.add(new View());clipped.add(new ListView());expect(clipped,null);
 Random rng=new Random(319);for(int i=0;i<2048;i++){ViewGroup z=tree(rng,0);z.id=r.id;check(z);}System.out.println("identical winner/absence "+checks+" cases");
 for(int full:new int[]{0,3,-1}){View t=workload(full);long[] n=new long[2];for(int k=0;k<2;k++){View.children=0;go(k,t);n[k]=View.children;}if(full<0?n[0]!=n[1]:n[1]>=n[0])throw new AssertionError("full coverage early exit "+full+Arrays.toString(n));}
 if(args.length<3)return;bench("full-first",workload(0));bench("full-middle",workload(3));bench("partial-only",workload(-1));}
}'''}

def run_glass(before,after,enjarify,ecj,bench=False):
    sys.path.insert(0,str(Path(enjarify).resolve()))
    from enjarify.parsedex import DexFile
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    with tempfile.TemporaryDirectory() as tmp:
        d=Path(tmp);outputs=[]
        for i,f in enumerate([before,after]):
            if zipfile.is_zipfile(f):
                with zipfile.ZipFile(f) as z: data=z.read("nicoid/material-slider.mpe")
            else: data=Path(f).read_bytes()
            out=d/str(i);outputs.append(out);needed={"e/e/a/PlaybackTabGlass316","e/e/a/PlaybackTabGlass316$Search"}
            for c in DexFile(data).classes:
                name=c.name.decode("ascii","replace")
                if name in needed:
                    p=out/(name+".class");p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(c,options.NONE));needed.remove(name)
                    if not needed:break
            if needed:raise RuntimeError("missing glass resolver types: "+str(needed))
        paths=[]
        for fn,content in files.items():
            p=d/"src"/fn;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(content);paths.append(p)
        cls=d/"classes";cls.mkdir();j=["java","-XX:ActiveProcessorCount=1","-Xmx192m","-XX:-UsePerfData"]
        subprocess.run(j+["-jar",str(ecj),"-17","-nowarn","-proc:none","-d",str(cls),*map(str,paths)],check=True)
        subprocess.run(j+["-Xverify:all","-cp",str(cls),"Probe",*map(str,outputs)]+(["--bench"] if bench else []),check=True)
if __name__=="__main__":run_glass(*sys.argv[1:5],bench="--bench" in sys.argv[5:])
