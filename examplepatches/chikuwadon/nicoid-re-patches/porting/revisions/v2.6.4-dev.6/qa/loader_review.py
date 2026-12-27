"""Independent reverse-delta audit of the two strict Material payload loaders."""
from pathlib import Path
import zipfile,hashlib,struct,tempfile,subprocess,os,json
R='classes.dex'; M='nicoid/material-slider.mpe'; C='app/nicoid/patches/MaterialPilotExtension.class'; O='app/nicoid/patches/MaterialPilotExtension'
def require(x,m):
    if not x:raise ValueError(m)
def verify_loader(a,b,cache,here):
    with zipfile.ZipFile(a) as z0,zipfile.ZipFile(b) as z1:
        old,new=[z.read(M) for z in (z0,z1)]
        oldsha,newsha=[hashlib.sha256(v).hexdigest() for v in (old,new)]
        oldcap,newcap=len(old)+1,len(new)+1
        source,target=z0.read(C),z1.read(C)
        # Reverse exactly the two length/hash constants; no executable/JVM byte allowed to differ.
        for s,t in ((oldsha.encode(),newsha.encode()),(struct.pack('>i',oldcap),struct.pack('>i',newcap))):
            require(source.count(s)==target.count(t)==1,'desktop loader constant count')
            target=target.replace(t,s)
        require(source==target,'desktop loader changed outside digest and cap')
        print('PASS: exact JVM Material loader bytes except two pinned values')
        pins=json.loads((here.parents[1]/'v2.6.3-dev.4/inputs.json').read_text())
        files=sorted(k for k in pins if k.startswith('new/'))
        for k in files:require(hashlib.sha256((cache/k).read_bytes()).hexdigest()==pins[k]['sha256'],'unpinned tool')
        cp=os.pathsep.join(str(cache/k) for k in files)
        with tempfile.TemporaryDirectory() as t:
            t=Path(t)
            for tag,z in [('a',z0),('b',z1)]:
                p=t/(tag+'.dex');p.write_bytes(z.read(R))
                subprocess.run(['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx300m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','26','-j','1','--classes','L'+O+';',str(p),'-o',str(t/tag)],check=True)
            source=(t/'a'/(O+'.smali')).read_text();target=(t/'b'/(O+'.smali')).read_text()
            for s,u in ((f'const-string v0, "{oldsha}"',f'const-string v0, "{newsha}"'),('const v8, '+hex(oldcap),'const v8, '+hex(newcap))):
                require(source.count(s)==target.count(u)==1,'manager loader constant count')
                target=target.replace(u,s)
            require(source==target,'manager loader changed outside digest & cap')
            print('PASS: Android Manager exact smali except two pinned values')
