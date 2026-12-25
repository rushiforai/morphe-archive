"""Verify both the private bundle and the actual Morphe output. No stock APK is distributed."""
import hashlib, json, pathlib, re, struct, subprocess, sys, tempfile, zipfile, zlib
P=pathlib.Path
here=P(__file__).resolve().parent
sys.path.insert(0,str(here.parents[2]/'.github/scripts'))
from verify_android_mpp import validate_mpp
bundle, apk, tools=map(P,sys.argv[1:])
version='2.6.3-dev.4'
validate_mpp(bundle,version)
jars=json.loads((here/'inputs.json').read_text())
cp=':'.join(str(tools/n) for n in jars if n.startswith('new/'))
def bak(*args):
    return subprocess.check_output(['java','-cp',cp,'com.android.tools.smali.baksmali.Main',*map(str,args)],text=True)
with tempfile.TemporaryDirectory() as temp,zipfile.ZipFile(bundle) as z,zipfile.ZipFile(apk) as a:
    t=P(temp)
    assert a.testzip() is None
    with zipfile.ZipFile(t/'negative.mpp','w') as bad:
        for n in z.namelist():
            b=z.read(n)
            if n=='classes.dex': b=b'dex\n039\0'+b[8:]
            bad.writestr(n,b)
    try: validate_mpp(t/'negative.mpp',version)
    except ValueError as e: assert 'Android 8 requires root DEX 038' in str(e)
    else: raise AssertionError('039 accepted')
    assert b'Okio JVM 3.19.0' in z.read('nicoid/licenses/network238/NOTICE.txt')
    classes=set()
    checks={'UiDialogs':['->tabAtBottom(I)Z','SelectionSurface263;->reserve','SelectionSurface263;->wrap'],
            'SelectionSurface263':['PageGlass257;->band','->setTranslationZ','->bottomMargin:I'],
            'BulkSelection':['SelectionSurface263;->bind','SelectionSurface263;->clear'],
            'BulkVideoActions215':['->length263:', '->activeList263('],
            'PlaylistDates262':['->length263:', '"length"', '"postedAt"'],
            'PatchVersion237':['"'+version+'"'],'PlaylistQueueD6':['->playlistInfo263('],'TabRoutes228':[' playlistInfo263(', '->deliver263(']}
    wanted=['Le/e/a/'+x+';' for x in checks]
    for n in a.namelist():
        if not re.fullmatch('classes[0-9]*[.]dex',n):continue
        b=a.read(n)
        assert hashlib.sha1(b[32:]).digest()==b[12:32] and zlib.adler32(b[12:])==int.from_bytes(b[8:12],'little')
        d=t/n
        d.write_bytes(b)
        subset=set(bak('list','classes',d).splitlines())
        assert not classes.intersection(subset)
        classes.update(subset)
        print(n,len(subset),'classes',struct.unpack_from('<I',b,88)[0],'method refs')
        bak('d','-a','28',d,'--classes',','.join(wanted),'-o',t/'apk')
    for name,tokens in checks.items():
        text=(t/'apk/e/e/a'/(name+'.smali')).read_text()
        for token in tokens:assert token in text,(name,token)
    assert 'Lnicoid/network238/okio/Throttler$1;' in classes
    assert len([c for c in classes if c.startswith('Lnicoid/network238/okio/')])==129
    assert len(classes)==19084
    print('PASS 038, 039 rejection, applied UI hooks, duration, Okio and class inventory')
