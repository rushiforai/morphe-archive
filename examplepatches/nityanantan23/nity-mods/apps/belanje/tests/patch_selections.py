import subprocess,json,zipfile,argparse,tempfile
from contextlib import ExitStack
from pathlib import Path
parser=argparse.ArgumentParser(description='Verify individual Morphe patch selections using an original APK.')
parser.add_argument('--java',default='java');parser.add_argument('--desktop-jar',required=True);parser.add_argument('--patches',required=True);parser.add_argument('--apk',required=True)
args=parser.parse_args()
root=Path(__file__).resolve().parents[1];scratch=root/'.local';scratch.mkdir(exist_ok=True)
stack=ExitStack();directory=Path(stack.enter_context(tempfile.TemporaryDirectory(prefix='selection-',dir=scratch)))
base=[args.java,'-Xmx3g','-jar',args.desktop_jar,'patch','--patches',args.patches,'--unsigned']
cases=[('menu',['Nity Mods menu'],set()),('storage',['DuitNow QR storage'],{'qrStorage'}),('reminder',['Payment reminder QR'],{'qrStorage','reminder'}),('bill',['Bill split QR controls'],{'qrStorage','bill'}),('personal',['Personal premium flags'],{'personal'}),('business',['Business premium flags'],{'business'}),('limits',['Remove local plan limits'],{'limits'}),('both',['Personal premium flags','Business premium flags'],{'personal','business'}),('all',None,{'qrStorage','reminder','bill','personal','business','limits'})]
for key,names,expected in cases:
 out=str(directory/f'{key}.apk');report=str(directory/f'{key}.json');cmd=base.copy()
 if names:
  cmd+=['--exclusive']
  for name in names:cmd+=['--enable',name]
 cmd+=['--out',out,'--result-file',report,args.apk]
 with open(directory/f'{key}.log','w') as log:subprocess.run(cmd,stdout=log,stderr=subprocess.STDOUT,check=True)
 assert json.loads(Path(report).read_text())['success']
 with zipfile.ZipFile(out) as z:
  values=z.read('assets/nity-mods.properties').decode();selected={line.split('=',1)[0] for line in values.splitlines() if line.endswith('=true')}
  assert selected==expected,(key,values)
 print('PASS',key,','.join(sorted(selected)) or '(no optional features)',flush=True)

stack.close()
