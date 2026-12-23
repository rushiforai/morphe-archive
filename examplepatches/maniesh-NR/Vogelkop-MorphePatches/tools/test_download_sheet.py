import re, subprocess as sp, time, sys, pathlib, xml.etree.ElementTree as ET
label,pkg="dm","com.opera.browser"
def adb(*args):
    return sp.check_output(['adb','shell',*map(str,args)],timeout=35,text=True).strip()
def snap(tag):
    time.sleep(2)
    prefix='results/'+label+'-'+str(tag)
    for i in range(2):
        try:
            path='/data/local/tmp/'+label+str(tag)+str(i)+'.xml'
            adb('uiautomator','dump',path)
            raw=adb('cat',path)
            root=ET.fromstring(raw)
            pathlib.Path(prefix+'.xml').write_text(raw)
            break
        except Exception:
            root=ET.Element('empty')
    pathlib.Path(prefix+'.png').write_bytes(sp.check_output(['adb','exec-out','screencap','-p'],timeout=15))
    nodes=list(root.iter('node'))
    print(label,tag,' | '.join(txt(n) for n in nodes if txt(n))[:420],flush=True)
    return nodes
def txt(n):
    return (n.get('text') or n.get('content-desc') or '').strip().replace('\n',' ').lower()
def tap(n):
    a,b,c,d=map(int,re.findall(r'\d+',n.get('bounds')))
    print('select',txt(n),n.get('resource-id'),n.get('bounds'),flush=True)
    adb('input','tap',(a+c)//2,(b+d)//2)
def match(nodes,choices):
    return next((n for word in choices for n in nodes if txt(n)==word and n.get('enabled')=='true' and n.get('bounds')!='[0,0][0,0]'),None)
def words(ns): return ' '.join(txt(n) for n in ns)

# On a clean, isolated emulator only. Stop on unexpected consent screens.
def setup():
    for i in range(14):
        ns=snap(i)
        s=words(ns)
        n=match(ns,['don’t allow',"don't allow",'deny','reject all','decline all','deny all','do not consent','reject','decline','no thanks','no, thanks','not now','skip','skip setup','maybe later','no, thank you','later','not interested','continue without accepting','continue without consent','use without sharing'])
        if n is None and 'by using this application' in s and 'terms of service' in s and not any(k in s for k in ['personaliz','consent','partners','usage statistics']):
            n=match(ns,['next','continue'])
        if 'data collection' in s and match(ns,['deselect all']) is not None:
            n=match(ns,['deselect all'])
        if 'data collection' in s and match(ns,['select all']) is not None and not any(x.get('checked')=='true' for x in ns):
            n=match(ns,['confirm'])
        if n is None and any(k in s for k in ['personaliz','personalise','collect','sharing','consent','your data','usage data','partners','privacy settings','usage statistics']):
            n=match(ns,['go to settings','customize','manage','manage options','manage choices','manage preferences','customize settings','privacy settings'])
            if n is None:
                toggles=[x for x in ns if x.get('checkable')=='true' and x.get('enabled')=='true' and not x.get('class','').endswith('RadioButton')]
                on=[x for x in toggles if x.get('checked')=='true']
                if on: n=on[0]
                elif toggles: n=match(ns,['save choices','save preferences','save settings','save and continue','confirm choices','confirm my choices'])
                else: return
        if n is None: n=match(ns,['start browsing','skip for now'])
        if n is None and 'default browser' in s: n=match(ns,['cancel','skip for now'])
        if n is None: return
        tap(n)

def choose(ns, prefix):
    node=next((n for n in ns if txt(n).startswith(prefix)),None)
    if node is None: raise RuntimeError('Missing '+prefix)
    tap(node)

if __name__ == '__main__':
    if not pathlib.Path("results").is_dir() or not __import__("os").environ.get("GITHUB_ACTIONS"):
        raise SystemExit("Use the disposable Android CI workflow")
    setup()
    failures=[]
    for i in range(4):
        adb('am','start','-W','-a','android.intent.action.VIEW','-d',f'http://files.example.org/probe{i}.zip','-p',pkg)
        time.sleep(5)
        nodes=snap('file'+str(i))
        for step in range(4):
            if 'download with' in words(nodes): break
            n=match(nodes,['don’t allow',"don't allow",'deny','not now','no thanks','skip','continue to site'])
            if n is not None: tap(n)
            nodes=snap('check'+str(i)+'-'+str(step))
        if i == 0:
            choose(nodes, 'download with opera')
            choose(snap('options'), 'adm')
            choose(snap('confirm'), 'remember')
            nodes = snap('saved')
            assert 'download with adm' in words(nodes)
        elif i == 1:
            choose(nodes, 'download with adm')
            choose(snap('options1'), '1dm')
            choose(snap('confirm1'), 'remember')
            nodes = snap('changed')
            assert 'download with 1dm' in words(nodes)
        elif i == 2:
            assert 'download with 1dm' in words(nodes)
        else:
            choose(nodes, 'download with 1dm')
            choose(snap('reset'), 'reset all sites')
            assert 'download with opera' in words(snap('cleared'))
            break
        buttons = [n for n in nodes if txt(n) in ('download', 'save') and
                   'location' not in n.get('resource-id','') and n.get('enabled') == 'true']
        print('actions', [(x.get('resource-id'),x.get('bounds')) for x in buttons], flush=True)
        if len(buttons) != 1:
            raise RuntimeError('Ambiguous transfer action')
        tap(buttons[0])
        time.sleep(6)
        ns = snap('after'+str(i))
        for n in range(4):
            decline = match(ns, ['not now', 'don’t allow', "don't allow", 'deny', 'no thanks', 'skip'])
            if decline is None: break
            tap(decline)
            time.sleep(4)
            ns = snap(f'after{i}-deny{n}')
        if i == 0:
            file_path = '/sdcard/Download/probe0.zip'
            import io, zipfile
            paths = adb('find','/sdcard/Download','-name','probe0*.zip').splitlines()
            print('Fallback paths',paths, flush=True)
            if paths:
                payload = sp.check_output(['adb','exec-out','cat',paths[0]])
                assert zipfile.ZipFile(io.BytesIO(payload)).read('demo.txt') == b'local fixture'
                print('PASS Opera saved local ZIP without ADM',flush=True)
            else:
                failures.append('Missing fallback ZIP')
        else:
            output = sp.check_output(['adb','logcat','-d','-s','VogelkopReceive'],text=True)
            print(output, flush=True)
            if output.count('PASS probe'+str(i)+'.zip') != 1:
                failures.append(f'receiver count for {i}')
            duplicate = adb('find','/sdcard/Download','-name',f'probe{i}*.zip')
            if duplicate: failures.append('duplicate '+duplicate)
    if failures: raise RuntimeError(str(failures))
    print("PASS Opera fallback, receiver, repeat and reset")
