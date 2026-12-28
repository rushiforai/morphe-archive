#!/usr/bin/env python3
import subprocess,sys
from pathlib import Path
q=Path(__file__).resolve().parent
w=Path(sys.argv[1]).resolve();w.mkdir(exist_ok=True,parents=True)
src=Path(sys.argv[2]).resolve();art=Path(sys.argv[3]).resolve();cache=Path(sys.argv[4]).resolve()
tree=w/'smali';tree.mkdir(exist_ok=True)
def put(n,body='',sup='Ljava/lang/Object;'):
    flags='public abstract ' if '.method public abstract' in body else 'public '
    txt='.class '+flags+'L'+n+';\n'+('.super '+sup+'\n' if sup else '')+body+'\n'
    (tree/(n.replace('/','-')+'.smali')).write_text(txt)
def body(inst):return '.method public static run()V\n.registers 3\n'+inst+'\nreturn-void\n.end method\n'
put('java/lang/Object',sup=None);put('old/Parent','.field public static keep:I\n.field private static hidden:I\n.method public abstract run(I)V\n.end method')
put('old/Replace',sup='Lold/Parent;');put('old/Hidden','.field public static val:I'); (tree/'old-Hidden.smali').write_text((tree/'old-Hidden.smali').read_text().replace('.class public Lold/Hidden;', '.class Lold/Hidden;'));put('legacy/X',sup='Ljava/lang/Throwable;')
put('case/GoodRaw',body('const-string v0, "note: legacy.X has moved"'))
put('case/GoodSibling',body('const-class v0, Llegacy/XY;'))
put('case/GoodField',body('sget v0, Lold/Replace;->keep:I'))
put('case/GoodInherit',body('const/4 v0, 0x0\nconst/4 v1, 0x1\ninvoke-virtual {v0, v1}, Lold/Replace;->run(I)V'))
put('case/BadSuper',sup='Llegacy/X;');put('case/BadArray','.field private x:[[Llegacy/X;')
put('case/BadParam','.method public abstract run(Llegacy/X;)V\n.end method')
put('case/BadReflection',body('const-string v0, "legacy.X"'))
put('case/BadEncoded','.field static final CLASS:Ljava/lang/Class; = Llegacy/X;')
put('case/BadAnn','.annotation runtime Lcase/A;\nvalues = {Llegacy/X;}\n.end annotation')
put('case/BadCatch',body(':start\nconst/4 v0, 0x0\n:end\ngoto :finish\n.catch Llegacy/X; {:start .. :end} :handle\n:handle\nmove-exception v0\n:finish'))
put('case/BadDeclaredRef',body('invoke-static {}, Llegacy/X;->m()V'))
put('case/BadFormerMember',body('const/4 v0, 0x0\ninvoke-virtual {v0}, Lold/Replace;->run()V'))
put('case/BadFormerField',body('sget-object v0, Lold/Replace;->keep:Ljava/lang/String;'))
put('case/BadStatic',body('const/4 v0, 0x1\ninvoke-static {v0}, Lold/Replace;->run(I)V'))
put('case/BadInstanceField',body('iget v0, v1, Lold/Replace;->keep:I'))
put('case/BadPrivate',body('sget v0, Lold/Replace;->hidden:I'))
put('case/BadReceiverKind',body('const/4 v0, 0x0\nconst/4 v1, 0x1\ninvoke-interface {v0,v1}, Lold/Replace;->run(I)V'))
put('case/BadDirect',body('const/4 v0, 0x0\nconst/4 v1, 0x1\ninvoke-direct {v0,v1}, Lold/Replace;->run(I)V'))
put('case/BadTypeAccess',body('sget v0, Lold/Hidden;->val:I'))
put('case/BadHandle',body('const-method-handle v0, invoke-static@Llegacy/X;->m()V'))
put('case/BadPrototype',body('const-method-type v0, (Llegacy/X;)V'))
vm=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx320m','-Djava.io.tmpdir='+str(w)]
cp=':'.join(map(str,sorted((cache/'new').glob('*.jar'))))
def run(a):subprocess.run(vm+a,check=True)
run(['-cp',cp,'com.android.tools.smali.smali.Main','assemble','-a','28','-j','1','-o',str(w/'fixture.dex'),str(tree)])
# src may be final candidate MPP (preferred) or implementation folder while candidate is being prepared.
if src.is_file() and src.suffix=='.mpp':
    mirror=w/'candidate.jar'
    if mirror.is_symlink():mirror.unlink()
    mirror.symlink_to(src)
    src=mirror
args=[str(q/'CastClosureProbe.java')]; target=str(src)+':'+str(art)
if src.is_dir():
    args.extend(str(src/x) for x in ['CastClosure265.java','CastMembers265.java','CastObserver265.java'])
run(['-jar',str(cache/'deps/ecj.jar'),'-17','-nowarn','-proc:none','-cp',target,'-d',str(w),*args])
run(['-cp',str(w)+':'+target,'app.nicoid.patches.CastClosureProbe',str(w/'fixture.dex')])
