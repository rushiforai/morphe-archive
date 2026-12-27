"""Prepare only pinned official archives; the actual Java tests run offline. No install/credentials."""
import argparse,hashlib,json,os,pathlib,shutil,subprocess,sys,tempfile,urllib.request
p=pathlib.Path(__file__).resolve().parent
args=argparse.ArgumentParser()
args.add_argument('--cache',required=True,type=pathlib.Path)
args.add_argument('--prepare',action='store_true')
opt=args.parse_args();d=opt.cache.resolve();d.mkdir(parents=True,exist_ok=True)
for name,url,sha in json.loads((p/'artifacts.json').read_text()):
    dst=d/name
    if not dst.exists() and opt.prepare:
        with urllib.request.urlopen(url,timeout=60) as src:
            raw=src.read(8*1024*1024+1)
        if len(raw)>8*1024*1024 or hashlib.sha256(raw).hexdigest()!=sha: raise SystemExit('bad official archive: '+name)
        dst.write_bytes(raw)
    if not dst.is_file() or hashlib.sha256(dst.read_bytes()).hexdigest()!=sha: raise SystemExit('missing or wrong archive: '+name)
if not opt.prepare:
    def cp(ver,out):return os.pathsep.join(str(x) for x in (out,d/('jna-'+ver+'.jar'),d/('jna-platform-'+ver+'.jar'),d/'shared-32.5.3.jar',d/'common-32.5.3.jar',d/'kotlin-stdlib-2.4.21.jar'))
    with tempfile.TemporaryDirectory() as tmp:
        out=pathlib.Path(tmp)
        compiler=[shutil.which('javac')] if shutil.which('javac') else ['java','-m','jdk.compiler/com.sun.tools.javac.Main']
        subprocess.run(compiler+['-encoding','UTF-8','-cp',cp('5.6.0',out),'-d',str(out),str(p/'HostJnaProbe.java')],check=True,timeout=60)
        rows=[]
        for v in ('5.6.0','5.19.1'):
            result=subprocess.run(['java','-Djna.nosys=true','-cp',cp(v,out),'HostJnaProbe',v],text=True,stdout=subprocess.PIPE,check=True,timeout=45)
            lines=[s for s in result.stdout.splitlines() if s.startswith('RESULT ')]
            if len(lines)!=1: raise SystemExit('missing native result')
            print(v,lines[0]);rows+=lines
        # On native Apple Silicon only, the verified legacy Intel-only archive is
        # expected not to load. Candidate must still prove real native+AGP success.
        # Exact protocol keeps unknown native failures and any candidate fallback fatal.
        legacy_prefix='RESULT Darwin legacy Intel-only Mach-O; real AGP fallback=false translated=false key='
        candidate_prefix='RESULT Darwin native/AGP translated=false key='
        if rows[0].startswith(legacy_prefix):
            suffix=rows[0][len(legacy_prefix):]
            if sys.platform!='darwin' or suffix not in ('0','absent') or rows[1]!=candidate_prefix+suffix:
                raise SystemExit('candidate did not restore native Apple Silicon support')
        elif rows[0]!=rows[1]:raise SystemExit('legacy/candidate AGP or native results differ')
