from pathlib import Path
import hashlib,os,tempfile,urllib.request,zipfile

V='9.10.1'
PINS={
 'asm':(126151,'ed825d10ab1399c8c0cb669e688cf0c8c82629b4c8399b58352b68e92ca10fcb','org/objectweb/asm/ClassReader.class'),
 'asm-tree':(51958,'3dfb0d5b6a106cd40b5b250e39935fbf2f927f4477546a5369a3ac609cf0506b','org/objectweb/asm/tree/ClassNode.class')}
SRC={'RegistryEditor.java':'516fa3555d96f9005f3983484eea6cce69e35b64fdf1bc910aadd627be6aa1b1','JvmRegistryAudit.java':'99a2d577d3962c92dfb29a654d96ce7bb8f77ed54dee646a76b4e9d5816f3107'}
def require(cond,why):
 if not cond: raise ValueError(why)
def valid(p,n):
 size,want,member=PINS[n]
 if not p.is_file() or p.stat().st_size!=size or hashlib.sha256(p.read_bytes()).hexdigest()!=want:return False
 with zipfile.ZipFile(p) as z:return member in z.namelist() and z.testzip() is None
def jar(cache,n):
 size,*_=PINS[n];fn=n+'-'+V+'.jar';p=cache/'registry-asm'/fn
 g=Path(os.environ.get('GRADLE_USER_HOME',str(Path.home()/'.gradle')))/'wrapper'/'dists'
 dirs=sorted(g.glob('gradle-9.9.4-*/*/gradle-9.9.4/lib'))
 for candidate in [p,*[d/fn for d in dirs]]:
  if valid(candidate,n):return candidate
 p.parent.mkdir(parents=True,exist_ok=True);tail=f'org/ow2/asm/{n}/{V}/{fn}'
 for host in ['repo.maven.apache.org/maven2','maven-central.storage-download.googleapis.com/maven2']:
  try:
   with urllib.request.urlopen('https://'+host+'/'+tail,timeout=35) as r:data=r.read(size+1)
   with tempfile.NamedTemporaryFile(dir=p.parent,delete=False) as f:
    tmp=Path(f.name);f.write(data)
   try:
    if valid(tmp,n):os.replace(tmp,p);return p
   finally:tmp.unlink(missing_ok=True)
  except OSError:continue
 raise RuntimeError('verified Gradle ASM input unavailable: '+n)
def compile_tool(source,cache,out,run):
 # Use the frozen original generator/reverse verifier, only changing its import namespace.
 data=source.read_bytes();require(hashlib.sha256(data).hexdigest()==SRC[source.name], 'unexpected registry source')
 text=data.decode();require(text.count('jdk.internal.org.objectweb.asm.')==2,'unexpected import count')
 dst=out/source.name;dst.write_text(text.replace('jdk.internal.org.objectweb.asm.','org.objectweb.asm.'))
 cp=os.pathsep.join(str(jar(cache,n)) for n in PINS);run('-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',out,dst)
 return str(out)+os.pathsep+cp
