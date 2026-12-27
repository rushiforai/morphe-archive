"""Update one reviewed reflection fingerprint in both patcher runtimes.
No guard, registered descriptor, method deletion or Material payload changes."""
from pathlib import Path
import hashlib, os, importlib.util
HERE=Path(__file__).resolve().parent
OWNER='app/nicoid/patches/LegacyOkHttpPrune262'
OLD='127edf767e42e88457b25c557255b762edf6658b5ab12c20f3ab7daeda993496'
NEW='4bca18365bf44058949bc51df02505f26da56c521074a3bc49f3501da47c6bd2'
BASE_ROOT='68baf253e6703ee8b0757b064147f2286f25169f8d0ff1341c378ddeae649a79'
BASE_HOST='32cf3af5584fd02be0d72099489e55db9f2489e3248a92fc5d90e429da4e07c8'
def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(x):return hashlib.sha256(x).hexdigest()
def build_registry(src,material,additions,cache,tmp,cp,classes,java):
    need(not additions and material==src.read('nicoid/material-slider.mpe'),'unexpected registry/material change')
    root=src.read('classes.dex');host=src.read(OWNER+'.class')
    need((sha(root),sha(host))==(BASE_ROOT,BASE_HOST),'registry inputs')
    spec=importlib.util.spec_from_file_location('registry314',HERE.parent/'v2.6.4-dev.14/registry314.py')
    prior=importlib.util.module_from_spec(spec);spec.loader.exec_module(prior)
    prior.FP={OLD:NEW};newhost=prior.fingerprints_desktop(host)
    need(newhost.replace(NEW.encode(),OLD.encode())==host,'unreviewed JVM registry bytes')
    original=tmp/'root-before.dex';original.write_bytes(root);tree=tmp/'root-tree';typ='L'+OWNER+';'
    java(240,'-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','26','-j','1','--classes',typ,original,'-o',tree)
    f=tree/(OWNER+'.smali');s=f.read_text();need(s.count('"'+OLD+'"')==1 and NEW not in s,'registry fingerprint scope')
    f.write_text(s.replace('"'+OLD+'"','"'+NEW+'"'))
    donor=tmp/'root-donor.dex';out=tmp/'root-after.dex';plan=tmp/'root-plan.tsv';plan.write_text(typ+'\treplace\n')
    java(240,'-cp',cp,'com.android.tools.smali.smali.Main','a','-a','26','-j','1',tree,'-o',donor)
    java(320,'-cp',str(classes)+os.pathsep+cp,'OverlayDex9','26',original,donor,plan,out)
    data=out.read_bytes();need(data[:8]==b'dex\n038\0' and int.from_bytes(data[96:100],'little')==31,'root format/inventory')
    return {'classes.dex':data,OWNER+'.class':newhost}
