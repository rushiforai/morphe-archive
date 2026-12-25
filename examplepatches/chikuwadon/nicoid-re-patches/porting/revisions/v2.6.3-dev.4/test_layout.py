"""Run the production selection geometry against small JVM view doubles."""
from pathlib import Path
import subprocess, tempfile, sys
files={
'android/graphics/Canvas':'public class Canvas {}',
'android/graphics/RectF':'public class RectF { public void set(Object b){} }',
'android/graphics/drawable/Drawable':'public class Drawable {}',
'android/graphics/drawable/InsetDrawable':'''public class InsetDrawable extends Drawable {
public InsetDrawable(Drawable d,int inset){} public int getAlpha(){return 255;}
public Object getBounds(){return null;} public void draw(android.graphics.Canvas c){} }''',
'android/os/Build':'public class Build { public static class VERSION {public static int SDK_INT=37;} }',
'android/view/View':'''public class View {
private final java.util.Map<Integer,Object> tags=new java.util.HashMap<>();
public View parent;
public Object params;
public android.graphics.drawable.Drawable bg;
public int h, requests;
public float z;
public boolean visible=true;
public Object getTag(){return "selection-header";}
public Object getTag(int i){return tags.get(i);}
public void setTag(int i,Object o){tags.put(i,o);}
public View findViewById(int i){return this;}
public Object getParent(){return parent;}
public Object getLayoutParams(){return params;}
public void setLayoutParams(Object p){params=p;requests++;}
public int getHeight(){return h;}
public boolean isShown(){return visible;}
public android.graphics.drawable.Drawable getBackground(){return bg;}
public float getTranslationZ(){return z;}
public void setTranslationZ(float x){z=x;}
}''',
'android/widget/LinearLayout':'''public class LinearLayout extends android.view.View {
public static class LayoutParams {public int topMargin,bottomMargin;} }''',
'e/e/a/LayoutTest':'''import android.view.View;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
class PageGlass257 { static void band(View v,android.graphics.Canvas c,android.graphics.RectF r,float f,int i){} }
class SelectionFooter288 extends LinearLayout {}
public class LayoutTest {
 public static void main(String[] args) {
  View list=new View(), head=new View(), foot=new SelectionFooter288(), host=new LinearLayout();
  list.parent=head.parent=host.parent=new LinearLayout();
  foot.parent=host;
  head.bg=SelectionSurface263.wrap(head,null);
  foot.bg=SelectionSurface263.wrap(foot,null);
  LayoutParams a=new LayoutParams(), b=new LayoutParams();
  a.bottomMargin=2; b.topMargin=4; head.z=3;
  head.params=a; host.params=b; head.h=140; host.h=180; list.h=1600;
  assert SelectionSurface263.reserve(list,false)==0;
  for(int pass=0;pass<10;pass++) {
   SelectionSurface263.bind(list,head,foot);
   int count=head.requests;
   for(int i=0;i<100;i++) {
    assert SelectionSurface263.reserve(list,false)==140;
    assert SelectionSurface263.reserve(list,true)==180;
    assert a.bottomMargin==-138 && b.topMargin==-176;
   }
   assert head.requests==count+1;
   head.h=161;
   assert SelectionSurface263.reserve(list,false)==161 && a.bottomMargin==-159;
   head.h=140;
   SelectionSurface263.clear(head);
   assert a.bottomMargin==2 && b.topMargin==4 && head.z==3;
   assert SelectionSurface263.reserve(list,true)==0;
  }
  System.out.println("PASS 10 selection cycles, 1000 layouts, resize, margins and Z restored");
 }
}'''
}
with tempfile.TemporaryDirectory() as tmp:
    t=Path(tmp)
    for name,src in files.items():
        f=t/(name+'.java')
        f.parent.mkdir(parents=True,exist_ok=True)
        f.write_text('package '+name.rsplit('/',1)[0].replace('/','.')+';\n'+src)
    subprocess.run(['java','-jar',sys.argv[1],'-17','-proc:none','-d',t,*t.rglob('*.java'),Path(__file__).with_name('SelectionSurface263.java')],check=True)
    subprocess.run(['java','-ea','-cp',t,'e.e.a.LayoutTest'],check=True)
