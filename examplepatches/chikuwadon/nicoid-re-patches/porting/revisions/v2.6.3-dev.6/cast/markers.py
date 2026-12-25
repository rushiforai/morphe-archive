"""Delete obsolete upstream version markers, only if official old bytes match and new actual runtime artifacts omit them."""
import hashlib,io,json,pathlib as P,sys,zipfile as Z
from build_overlay import artifact,zwrite,must,sha
mpp=P.Path(sys.argv[1]);lock=P.Path(sys.argv[2]);out=P.Path(sys.argv[3]);cache=list(map(P.Path,sys.argv[4:]));rows=json.loads(lock.read_bytes());removed=set();idx='META-INF/nicoid-cast/'
with Z.ZipFile(mpp) as m,Z.ZipFile(io.BytesIO(m.read('nicoid/resources.zip'))) as res:
 ledger=m.read(idx+'pom-licenses.tsv').decode();notice=m.read(idx+'NOTICE.txt').decode()
 for r in rows:
  n=r['marker_file'];must(n==r['a']+'.properties' and n in res.namelist(),'marker baseline '+n);oz,oj=artifact(r['embedded_baseline'],cache);nz,nj=artifact(r['candidate'],cache);old=oj.read(n);must(sha(old)==r['old_marker_sha256']==sha(res.read(n)),'old marker mismatch '+n);must(n not in nz.namelist() and n not in nj.namelist(),'new official artifact includes marker '+n);coord=f"{r['g']}:{r['a']}:{r['latest']}\t";must(coord in ledger and coord in notice,'updated coordinate missing '+coord);removed.add(n)
 must(len(removed)==6,'unexpected marker set');b=zwrite(res,{},removed,{});out.write_bytes(zwrite(m,{'nicoid/resources.zip':b},set(),{}));print('Removed six obsolete official-library markers:',','.join(sorted(removed)));print('resources.zip SHA-256',sha(b));print('MPP SHA-256',sha(out.read_bytes()))
