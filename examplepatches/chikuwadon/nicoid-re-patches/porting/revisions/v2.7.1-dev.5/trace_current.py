from pathlib import Path
import os,sys
from reproduce import HERE,PREV,run,need,motion_plan
def main(work,android,previous,cache,javac):
    work.mkdir(parents=True,exist_ok=False);history=work/'accepted'
    run(sys.executable,'-B',PREV/'trace_current.py',history,android,previous,cache,javac)
    # All prior CodeQL-traced sources remain covered. Reuse the existing
    # compile-only ABI and classes rather than disassemble and emit stubs again.
    current=history/'shorts'
    older=history/'accepted'/'current'
    cp=[current/'compiled',older/'compiled',current/'compiler-only.jar',cache/'deps/api28.jar']
    need(all(x.exists() for x in cp),'missing already traced classpath')
    motion_plan();out=work/'motion';out.mkdir()
    files=sorted((HERE/'java/e/e/a').glob('*.java'))
    run(javac,'-source','8','-target','8','-g:none','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,cp)),'-d',out,*files)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
