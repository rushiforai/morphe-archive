"""Actual before/after methods: only two background construction scopes change."""
import re,sys
from pathlib import Path
old,new=map(Path,sys.argv[1:]);
def parts(p):return {m[1].split()[-1]:m[0] for m in re.finditer(r'^\.method ([^\n]+)\n[\s\S]*?^\.end method$',p.read_text(),re.M)}
for name,sig in [('VideoTags224','chip(Landroid/widget/Button;)V'),('PlayerTheme','tagItem(Landroid/view/View;Z)V')]:
 a,b=(parts(p/(name+'.smali')) for p in (old,new));assert a.keys()==b.keys()
 assert {k for k in a if a[k]!=b[k]}=={sig},name
 t=b[sig];assert t.count('TagPress265;->create(Landroid/view/View;II)Landroid/graphics/drawable/Drawable;')==1
 assert '->setOnClickListener' not in t and '->setOnTouchListener' not in t
 inv=lambda s:[l.strip() for l in s.splitlines() if 'invoke-' in l and any(x in l for x in ('->setPadding','->setMinimum','->setMinWidth','->setMinHeight','->setTextSize','->setTextColor','->setGravity','->tagGap','->tagDepth','->remember','->replaceBackground'))]
 assert inv(a[sig])==inv(b[sig]),name
 assert 'const/16 v2, 0x64' in t if name=='VideoTags224' else 'const/4 v5, 0x0' in t
 print('PASS exact tag styling route',name)
