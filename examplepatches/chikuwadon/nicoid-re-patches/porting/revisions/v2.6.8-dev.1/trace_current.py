"""Extract actual reviewed Java, keeping the established previous source trace."""
from pathlib import Path
import sys
from zipfile import ZipFile
from reproduce import REV,ROOT,ensure,inputs,compile_sources,run,need,BASE,BYTES,prior,BAK,sha

def media3_abi(parent,area,cp):
    # javac resolves the enclosing interface of Media3VideoPlayer's actual
    # Player.Listener superinterface. The public parent stores it in a separate
    # DEX. Project the real common ABI; never ship these compiler-only classes.
    with ZipFile(parent) as z:
        data=z.read('nicoid/helpers-media3.mpe')
    dex=area/'media3-trace.dex';dex.write_bytes(data)
    need(sha(dex)=='4b4076188aaef2576e20f0a8b69e455656e660e85ea870db6669f204d3d6d1da','public Media3 trace input')
    types={t for t in prior.class_types(data) if t.startswith('Landroidx/media3/common/')}
    need({'Landroidx/media3/common/Player;','Landroidx/media3/common/Player$Listener;'}<=types,'Media3 listener ABI missing')
    tree=area/'media3-trace';out=area/'media3-compiler-only.jar'
    run('java','-Xmx320m','-cp',cp,BAK,'d','-a','28','-j','2','--classes',','.join(sorted(types)),dex,'-o',tree)
    run(sys.executable,'-B',REV/'v2.6.5-dev.12/compile_abi.py',ROOT/'porting/tools/helper_compile_stubs.py',tree,out)
    return out

def main(work,android,previous,cache,javac):
    work.mkdir(parents=True,exist_ok=False)
    run(sys.executable,'-B',REV/'v2.6.7-dev.4/trace_current.py',work/'accepted',android,previous,cache,javac)
    sys.path.insert(0,str(ROOT/'porting/patcher-compat/ci'))
    import current_build
    parent=current_build.fetch(cache,{'version':'2.6.7','bytes':BYTES,'sha256':BASE})
    cp=ensure(cache,full=False);area=work/'current-abi';area.mkdir()
    roots=inputs(parent,area,cp)
    compile_sources(roots,area,cache,javac=javac,trace_abi=(media3_abi(parent,area,cp),))
    print('PASS v2.6.8 production Java compilation trace from verified public ABI',flush=True)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
