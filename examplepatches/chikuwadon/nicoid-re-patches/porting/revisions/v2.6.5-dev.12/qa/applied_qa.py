"""Independent read-only checks for a complete unsigned APK; no Patcher or network execution.
Usage: python3 applied_qa.py REPO CACHE PRIVATE_WORK APPLIED_APK INPUTS_JSON
Use the exact previous/new MPP and the *same* host and Android stock for the comparisons.
This is static/host evidence, not a substitute for ART/device/TalkBack or Cast reception.
"""
from pathlib import Path
import hashlib,json,os,re,subprocess,sys,tempfile,zipfile
repo,cache,work,apk,contract=map(lambda x:Path(x).resolve(),sys.argv[1:]);r=repo/'porting/revisions/v2.6.5-dev.12';q=r/'qa'
work.mkdir(exist_ok=True,parents=True)
cfg=json.loads(contract.read_text());expected=sorted(set(cfg['helper'])|set(cfg['native'])|set(cfg['added']));natives=cfg['helper']+cfg['native']
pat=lambda xs:'^(?:'+'|'.join(re.escape(x) for x in xs)+')$'
cp=os.pathsep.join(map(str,sorted((cache/'new').glob('*.jar'))));dep=cache/'deps';vm=['java','-XX:+UseSerialGC','-XX:-UsePerfData','-XX:ActiveProcessorCount=2','-Xmx512m']
jars=[dep/'api28.jar',dep/'ecj.jar'];assert all(p.is_file() for p in jars)
cl=work/'classes';cl.mkdir(exist_ok=True);p=os.pathsep.join([str(cl),cp,str(jars[0])])
files=[q/x for x in ('DexAudit265.java','DexEdges265.java','CheckBridgeTypes265.java','CastFlow265.java','IndependentSession265.java')]+[r/'java/e/e/a/SessionOrder265.java',repo/'porting/tests/VerifyInvocationContracts.java',repo/'porting/revisions/v2.6.5-dev.11/VerifyMenuCalls.java']
# Cross-matrix jobs may yield byte-identical outputs. Reuse only a local private
# success for exactly the same APK, Java/Python sources, tool JARs, contract and Java VM.
import fcntl
guard=(work/'lock').open('a+');fcntl.flock(guard,fcntl.LOCK_EX)
digest=hashlib.sha256()
for src in [apk,contract,Path(__file__),*files,*jars,*sorted((cache/'new').glob('*.jar'))]:
 digest.update(hashlib.sha256(src.read_bytes()).digest())
digest.update(subprocess.check_output(['java','-version'],stderr=subprocess.STDOUT))
receipt=work/('verified-'+digest.hexdigest()+'.txt')
if receipt.is_file():
 print('REUSED exact private APK/tools/source SHA receipt',receipt.read_text().strip(),flush=True);sys.exit(0)
subprocess.run([*vm,'-jar',str(jars[1]),'-17','-proc:none','-nowarn','-cp',cp,'-d',str(cl),*map(str,files)],check=True)
evidence=[]
def run(*a,**kw):
 if kw:return subprocess.run(vm+['-cp',p,*map(str,a)],check=True,**kw)
 result=subprocess.run(vm+['-cp',p,*map(str,a)],check=True,capture_output=True,text=True)
 evidence.append(result.stdout.strip());print(result.stdout,end='',flush=True)
 return result
run('e.e.a.IndependentSession265');run('VerifyMenuCalls',apk);run('CastFlow265',apk)
run('DexAudit265',apk,pat(expected));run('CheckBridgeTypes265',apk,'^Le/e/a/(QueueSession265|QueueDialog265|Registration265|CastQueue265|PlayingRows265);$',pat(natives))
targets=r'Le/e/a/(?:ManualQueue119;->(?:add|show)\(|QueueUi120;->show\(|QueueSession265;->add\(|QueueDialog265;->show\(|PlayingRows265;->(?:bind|nativeRow|update)\(|CastQueue265;->|Registration265;->fetch(?:Single|Bulk)\()'
edges=run('DexEdges265',apk,'.',targets,capture_output=True,text=True);(work/'effective-edges.tsv').write_text(edges.stdout)
def must(caller,target):
 if not any(caller in l.split('\t')[1] and target in l.split('\t')[-1] for l in edges.stdout.splitlines() if l.count('\t')>=4):raise ValueError('missing retained menu or bridge call: '+caller+' / '+target)
for cls in ('DownloadActions116','MenuOptions119'):
 must('Le/e/a/'+cls+';', 'Le/e/a/ManualQueue119;->add(')
must('Le/e/a/MenuOptions119;', 'Le/e/a/ManualQueue119;->show(')
must('Le/e/a/QueueUi120;->show(', 'Le/e/a/QueueDialog265;->show(')
must('Le/e/a/ManualQueue119;->add(', 'Le/e/a/QueueSession265;->add(')
for cls in ('VideoMarks119','VideoDetails','FollowFeed$Rows','ShortsBrowser$Card'):
 must('Le/e/a/'+cls+';', 'Le/e/a/PlayingRows265;')
must('NicoidChormecastSenderService;->a(Z)', 'Le/e/a/CastQueue265;->prepareMove(')
must('NicoidChormecastSenderService;->e()', 'Le/e/a/CastQueue265;->loading(')
must('NicoidChormecastSenderService;->onDestroy()', 'Le/e/a/CastQueue265;->stopped(')
must('NicoidChormecastSenderService$a;->onReceiverMessage(', 'Le/e/a/CastQueue265;->ended(')

must('NicoidChormecastSenderService$a;','Le/e/a/CastQueue265;->status(')
must('NicoidChormecastSenderService$a;','Le/e/a/CastQueue265;->described(')
for cls,fn in [('AccountLists','fetchSingle'),('BulkVideoActions215','fetchBulk')]:
 must('Le/e/a/'+cls+';','Le/e/a/Registration265;->'+fn+'(')
print('PASS effective APK menu/list/registration/receiver entry points (static call reachability, not live actions)',flush=True)
with tempfile.TemporaryDirectory(dir=work) as t,zipfile.ZipFile(apk) as z:
    dexs=[n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
    for n in dexs: z.extract(n,t)
    run('VerifyInvocationContracts',*[Path(t)/n for n in dexs])
print('APK SHA-256',hashlib.sha256(apk.read_bytes()).hexdigest(),flush=True)

receipt.write_text(hashlib.sha256(apk.read_bytes()).hexdigest()+'\n'+'\n'.join(evidence)+'\n')
