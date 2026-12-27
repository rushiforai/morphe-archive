"""Independent read-only Cast ownership test on actual emitted DEX, synthetic manager & sessions."""
from pathlib import Path
import io,re,sys,zipfile,subprocess,tempfile
a,ecj,ej=map(Path,sys.argv[1:4]);sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
stub={
'android/os/Looper':'public class Looper{static final Looper M=new Looper(); public static Looper myLooper(){return M;} public static Looper getMainLooper(){return M;}}',
'com/google/android/gms/cast/Cast':'public class Cast{ public static interface MessageReceivedCallback{void onMessageReceived(CastDevice d,String ns,String m);} }',
'com/google/android/gms/cast/CastDevice':'public class CastDevice{}',
'com/google/android/gms/common/api/PendingResult':'public class PendingResult{public void setResultCallback(ResultCallback r){}}',
'com/google/android/gms/common/api/ResultCallback':'public interface ResultCallback{void onResult(Result result);}',
'com/google/android/gms/common/api/Status':'public class Status implements Result{public boolean isSuccess(){return true;}public int getStatusCode(){return 0;}}',
'com/google/android/gms/common/api/Result':'public interface Result{}',
'com/google/android/gms/cast/framework/Session':'public class Session{}',
'com/google/android/gms/cast/framework/SessionManagerListener':'public interface SessionManagerListener{}',
'com/google/android/gms/cast/framework/CastSession':'''public class CastSession extends Session{public int add,rm,sends,volumes; public String sentNamespace,sentPayload;public double volume; public boolean connected=true;public String name;public com.google.android.gms.cast.Cast.MessageReceivedCallback cb;public String getSessionId(){return name;}public boolean isConnected(){return connected;} public void removeMessageReceivedCallbacks(String s){rm++;cb=null;}public void setMessageReceivedCallbacks(String s,com.google.android.gms.cast.Cast.MessageReceivedCallback c){add++;cb=c;}public com.google.android.gms.common.api.PendingResult sendMessage(String ns,String str){sends++;sentNamespace=ns;sentPayload=str;return new com.google.android.gms.common.api.PendingResult();}public void setVolume(double d){volumes++;volume=d;}}''',
'com/google/android/gms/cast/framework/SessionManager':'''public class SessionManager{public CastSession current;public int disconnect,stop;public CastSession getCurrentCastSession(){return current;} public void endCurrentSession(boolean b){if(!b)throw new AssertionError();disconnect++;} public void addSessionManagerListener(SessionManagerListener s,Class c){} public void removeSessionManagerListener(SessionManagerListener s,Class c){stop++;}}'''}
outer=zipfile.ZipFile(a)
if 'nicoid/cast-sdk.zip' in outer.namelist():
 nest=zipfile.ZipFile(io.BytesIO(outer.read('nicoid/cast-sdk.zip')));blobs=[nest.read(n) for n in nest.namelist() if n.endswith('.dex')]
else:blobs=[outer.read(n) for n in outer.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
with tempfile.TemporaryDirectory() as t:
 p=Path(t);src=p/'src';src.mkdir();out=p/'bin';out.mkdir()
 for k,v in stub.items():
  x=src/(k.rsplit('/',1)[1]+'.java');x.write_text('package '+k.rsplit('/',1)[0].replace('/','.')+';\n'+v)
 names=[]
 for b in blobs:
  for c in DexFile(b).classes:
   if not c.name.startswith(b'app/nicoid/castmigration/NicoidCastSession'):continue
   k=c.name.decode();names.append(k);x=out/(k+'.class');x.parent.mkdir(exist_ok=True,parents=True);x.write_bytes(writeclass.toClassFile(c,options.NONE))
 assert len(names)==4,names
 if len(sys.argv)>5:
  for c in DexFile(Path(sys.argv[5]).read_bytes()).classes:
   if c.name==b'app/nicoid/castmigration/NicoidCastSession':
    x=out/(c.name.decode()+'.class');x.write_bytes(writeclass.toClassFile(c,options.NONE))
 java=['java','-XX:-UsePerfData','-Xmx256m']
 subprocess.run(java+['-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',str(out),'-d',str(out),*map(str,src.glob('*.java')),str(Path(__file__).with_name('OwnerQA.java'))],check=True)
 subprocess.run(java+['-Xverify:all','-cp',str(out),'OwnerQA',sys.argv[4]],check=True)
