"""Isolated Robolectric app-local NG interactions. Production files are copied unchanged."""
import shutil,sys
from pathlib import Path
here=Path(__file__).resolve().parent;out=Path(sys.argv[1]);pkg=out/'e/e/a';pkg.mkdir(parents=True,exist_ok=True)
for name in ('LocalNgUi268','LocalNgRules268','LocalNgStore268','CommentSearch268','NgWidgets269','FilterUi269','FilterEditor269','CommentSearchUi268','ControlChrome270'):
    shutil.copy(here.parent/'java/e/e/a'/(name+'.java'),pkg)
for n in ('NgInteractionTest','NgHost'):
    shutil.copyfile(here/(n+'.java.in'),pkg/(n+'.java'))
native=out/'com/sauzask/nicoid';native.mkdir(parents=True,exist_ok=True)
for n,body in {
 'NicoidVideoFragment':'public String b0;',
 'NicoidNGListFragment':'public android.app.Activity a0;public android.view.View Z;',
 'NicoidCommentListFragment':'public android.app.Activity a0;public Object b0;public android.view.View Y;public android.widget.ListView f0;public java.util.ArrayList e0;public e.e.a.r g0;public void bNative(java.util.ArrayList l){e0=l;e.e.a.CommentSearchUi268.apply(this);g0.b=e0;g0.notifyDataSetChanged();}',
}.items():(native/(n+'.java')).write_text('package com.sauzask.nicoid;public class '+n+'{'+body+'}')
(pkg/'r.java').write_text('package e.e.a;public class r extends android.widget.BaseAdapter{public java.util.ArrayList b=new java.util.ArrayList();public int getCount(){return b.size();} public Object getItem(int i){return Integer.valueOf(i);} public long getItemId(int i){return i;} public android.view.View getView(int i,android.view.View v,android.view.ViewGroup p){return new android.widget.TextView(p.getContext());}}')

# Geometry oracle is the production owner retained in the cumulative MPP, not duplicated mode math.
shutil.copy(here.parent.parent/"v2.0.2-dev.4/java/e/e/a/AppBarLayoutMath202.java",pkg)

# Use the production motion owner, with only the unrelated command hook stubbed.
shutil.copy(here.parent.parent/'v2.6.5-dev.17/java/e/e/a/IconMotion265.java',pkg)
shutil.copy(here.parent.parent/'v2.6.4-dev.8/shared/ExpressiveMotion264.java',pkg)
(pkg/'MenuOutcome265.java').write_text('package e.e.a; class MenuOutcome265 {static void commandReattach(android.view.View v){}}')
f=pkg/'NgHost.java';f.write_text('\n'.join(l for l in f.read_text().splitlines() if not l.startswith('class ExpressiveMotion264{')).replace('static int accent(Context c)', 'static int actionTextAccent(Context c){return accent(c);}static int accent(Context c)'))

(pkg/'MenuGlyphSegments265.java').write_text('package e.e.a; class MenuGlyphSegments265 {static boolean draw(android.graphics.Canvas c,android.graphics.drawable.Drawable d,int r,float f,int direction,int event,float... values){return false;}}')
