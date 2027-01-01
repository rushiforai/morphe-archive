from pathlib import Path
import os,sys,shutil
from reproduce import HERE,PREV,KEYS,run,need,prior,abi_roots,apply_feedback,reviewed
def main(work,android,previous,cache,javac):
    work.mkdir(parents=True,exist_ok=False);history=work/'accepted'
    run(sys.executable,'-B',PREV/'trace_current.py',history,android,previous,cache,javac)
    # Retain all earlier traced sources, reuse disassembled public inputs and
    # cumulative method declarations; no intermediate MPP build or extraction.
    base=history/'accepted'/'accepted'/'shorts';accepted=history/'revised'
    older=history/'accepted'/'accepted'/'accepted'/'current'
    area=work/'feedback';area.mkdir();roots={k:(base/('before-'+k),base/(k+'.dex')) for k in KEYS}
    trees={k:area/('donor-'+k) for k in KEYS}
    for k,dst in trees.items():shutil.copytree(accepted/('donor-'+k),dst)
    cp=prior.ensure(cache,full=False);apply_feedback(roots,trees,area,cp)
    abi=prior.make_abi(abi_roots(roots,trees,area),area);reviewed()
    out=area/'compiled';out.mkdir();files=sorted((HERE/'java').rglob('*.java'))
    deps=[accepted/'compiled',history/'accepted'/'motion',base/'compiled',older/'compiled',abi,cache/'deps/api28.jar']
    need(all(x.exists() for x in deps),'missing reused trace classpath')
    if files:run(javac,'-source','8','-target','8','-g:none','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,deps)),'-d',out,*files)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
