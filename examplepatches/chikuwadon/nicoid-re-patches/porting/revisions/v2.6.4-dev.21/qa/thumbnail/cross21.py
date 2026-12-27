"""java host projection with old platform test doubles and actual helper + native completion.
Usage: cross21.py helper.dex native.dex repo"""
import sys,os
from pathlib import Path
here=Path(__file__).resolve().parent
old=Path(sys.argv[3])/'porting/revisions/v2.6.4-dev.20/qa/qa.py'
s=old.read_text();w=(here/'qa21.py').read_text()
exec(w[w.index('def sub('):w.index('exec(compile')],n:={'s':s})
s=n['s']
s=s.replace('public int getId()', 'public int visibility;public void setVisibility(int v){visibility=v;}public int getId()')
s=s.replace("public android.graphics.drawable.Drawable d;public android.graphics.drawable.Drawable getDrawable()", "public android.graphics.drawable.Drawable d;public void setImageBitmap(android.graphics.Bitmap b){d=new android.graphics.drawable.BitmapDrawable(b);}public android.graphics.drawable.Drawable getDrawable()")
sign=" subprocess.run(['java','-jar',ecj"
s=s.replace(sign,''' nd=DexFile(Path(sys.argv[2]).read_bytes())
 group=[c for c in nd.classes if c.name==b'com/sauzask/nicoid/NicoidVideoInfoFragment$k']
 assert len(group)==1
 dest=out/'com/sauzask/nicoid/NicoidVideoInfoFragment$k.class';dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(writeclass.toClassFile(group[0],options.NONE))
'''+sign)
s=s.replace("str(here/'Probe.java')],", "str(here/'Probe.java'),str(here/'CrossReceipt21.java')],").replace("'e.e.a.Probe'],check=True)","'e.e.a.CrossReceipt21'],check=True)")
exec(compile(s,'projection-native-callback-and-helper','exec'),{'__name__':'__main__','__file__':str(here/'qa21.py')})
