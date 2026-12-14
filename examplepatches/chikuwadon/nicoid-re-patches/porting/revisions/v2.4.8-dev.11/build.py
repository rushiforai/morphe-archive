"""Build only the v2.4.8-dev.11 verification candidate from reviewed overlays."""
from argparse import ArgumentParser
from hashlib import sha1, sha256
from pathlib import Path
from zipfile import ZipFile
from tempfile import TemporaryDirectory
from subprocess import run
from shutil import copyfile
from struct import unpack_from
from zlib import adler32
import sys, os, re, json, io, copy

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[2]
SCRIPTS = REPO / '.github/scripts'
MANIFEST = 'META-INF/MANIFEST.MF'
JVM = 'app/nicoid/patches/LegacyOkHttpPrune262.class'
ROOT = 'classes.dex'
H = 'nicoid/helpers.mpe'
D = 'nicoid/method-delta.dex'
AUDIT = JVM.removesuffix('.class') + '.smali'
VID = 'Le/e/a/VideoTabInlineController248;'
PINS = {
    'baseline': '96f89107d39b5e6079e0d9f2770ce312acfb8499a1e4c076f96a0fe229a2360f',
    'stock': '0424f25b75e2857b7db7318aa268da57c85454a42ecbe67f113743d117af6cff',
    'desktop': '21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628',
    'audit': '262e5e0f1f3427e7db3ccee3dfd1d9ebe0efa412190396281a1a929544c9ea10',
}
JARS = {'ecj.jar': '01f5a92ac19bb2b3bf85e295a68f2c73c264369109158b566ce9b490af982948', 'r8.jar': 'f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3', 'antlr.jar': '5ac36c2acfb0a0f3d37dafe20b5b570f2643e2d000c648d44503c2738be643df', 'antlr-runtime.jar': 'ce3fc8ecb10f39e9a3cddcbb2ce350d272d9cd3d0b1e18e6fe73c3b9389c8734', 'baksmali.jar': '1ed236266d7dc4907aade0b19a34f77efac25342b63c8ace52e579039941b389', 'dexlib2.jar': '5a5c8982d8bd7d6e3bb1a0713049e3c78b719ec32b20f6b619885cec30a0dd61', 'guava.jar': '686404f2d1d4d221911f96bd627ff60dac2226a5dfa6fb8ba517073eb97ec0ef', 'jcommander.jar': '156be736199c990321d9ff77090b199629cfc9865e2d6c13f7cd291bb1641817', 'smali.jar': '136c5c4653d6531bd7b6f10f35f8691cb96432e727d30b4d5579826ee01e9419', 'stringtemplate.jar': 'f66ce72e965e5301cb0f020e54d2ba6ad76feb91b3cbfc30dbbf00c06a6df6d7', 'util.jar': '4f580a9cff3ebb83cb3fd20bec88e37e4f183796ca652732992611620282daea'}
VM = ['java', '-XX:-UsePerfData', '-Xmx1250m']
EXPECTED_BASE = 'cf64dc9dd7c8905151b5848afa06b1310c3d3096ae4ea4170974a07b63b72928'
# Independent reviewed sets: joint-assembly-v2 23 helpers, integrated_hooks stock-only delta 5 classes.
CORE = 'e246bd7393b70da01b2131bbb4b4e1a9d9407c8621f5c3657a9636a4bd23331d'
ADDITIONAL_DELTA = '424d752e29a0302fd68244f409434bd7639d332bb076edfb67ad957e2927b690'


def check(ok, msg):
    if not ok:
        raise ValueError(msg)


def digest(data):
    return sha256(data).hexdigest()


def nameshash(names):
    return digest(('\n'.join(sorted(names)) + '\n').encode('ascii'))


def dex(data):
    from verify_runtime_inventory import dex_inventory
    check(data[:8] in (b'dex\n035\0', b'dex\n037\0', b'dex\n038\0', b'dex\n039\0'), 'Unexpected DEX format')
    check(unpack_from('<I', data, 8)[0] == adler32(data[12:]), 'DEX checksum')
    # Exact, read-only stock DEX has stale SHA-1 in its header. Never allow
    # this exception on any other input or any MPP payload.
    if digest(data)==PINS['stock']:
        check(data[12:32].hex()=='b7a7061ee5f53ad8e0e5891c13ecb4f9bbe1462d','Wrong 6.49 header')
    else:
        check(data[12:32] == sha1(data[32:]).digest(), 'DEX signature')
    count, signature = dex_inventory(data, forbid_test_classes=True)
    ns, so, nt, to = unpack_from('<4I',data,56)
    defs = unpack_from('<I',data,100)[0]
    for off in (64,72,80,88):
        check(unpack_from('<I',data,off)[0] < 65536, 'DEX table capacity')
    def name(i):
        idx = unpack_from('<I',data,defs+i*32)[0]
        sid = unpack_from('<I',data,to+4*idx)[0]
        p = unpack_from('<I',data,so+4*sid)[0]
        while data[p] & 128: p+=1
        p+=1
        return data[p:data.index(0,p)].decode('ascii')
    result = {name(i) for i in range(count)}
    check(nameshash(result) == signature, 'DEX inventory audit mismatch')
    return result


def decode(data, work, name, only=None):
    value = work/(name+'.dex')
    value.write_bytes(data)
    target = work/(name+'-src')
    cmd = VM+['-cp',CP,'org.jf.baksmali.Main','d','-a','28','-j','3','-o',target]
    if only:
        cmd += ['--classes',','.join(sorted(only))]
    run(cmd+[value], check=True)
    check(any(target.rglob('*.smali')), 'No baksmali output: '+name)
    return target


def assemble(source, path):
    run(VM+['-cp',CP,'org.jf.smali.Main','a','-a','28','-j','1','-o',path,source], check=True)
    return path.read_bytes()


def same_tree(a, b):
    files = {p.relative_to(a) for p in a.rglob('*.smali')}
    check(files == {p.relative_to(b) for p in b.rglob('*.smali')}, 'Roundtrip class mismatch')
    drift=[]
    for p in files:
        x, y = (a/p).read_bytes(), (b/p).read_bytes()
        if x!=y:
            drift.append(str(p))
    check(not drift, 'Roundtrip smali not exact: '+str(drift[:8]))


def versioned(data, work, version):
    a = 'e/e/a/PatchVersion237.smali'
    b = 'e/e/a/ModernShorts.smali'
    new = version.encode()
    if data.count(new) == 2 and b'2.4.7' not in data:
        raw = decode(data,work,'version-confirm',{'Le/e/a/PatchVersion237;','Le/e/a/ModernShorts;'})
        changed=False
    else:
        check(data.count(b'2.4.7')==2 and new not in data, 'Unknown input version')
        raw=decode(data,work,'helpers')
        changed=True
    for owner,n,locations in (
        (a,1,('    const-string v0, "{}"',)),
        (b,2,('.field private static final PATCH_VERSION:Ljava/lang/String; = "v{} @chikuwadon"',
              '    const-string v1, "v{} @chikuwadon"'))):
        p = raw/owner
        txt = p.read_text()
        current = '2.4.7' if changed else version
        check(txt.count(current)==n and all(txt.count(t.format(current))==1 for t in locations),owner+' version anchors')
        if changed:
            p.write_text(txt.replace(current,version))
    if not changed:
        return data
    stamped = assemble(raw,work/'stamped.dex')
    same_tree(raw,decode(stamped,work,'check-stamp'))
    check(b'2.4.7' not in stamped and stamped.count(new)==2, 'Stale version display')
    return stamped


def verify_set(stock, helpers, new, source):
    def names(marker):
        return set(re.findall(r'"(L[^"]+;)"',source.split(marker+'=')[1].split(');')[0]))
    added=names('ADDED221')
    retired=names('RETIRED223')
    optional=names('SETTINGS246')
    check((len(added),len(retired),len(optional))==(30,19,9+len(new)), 'Audit size mismatch')
    check(not stock & helpers and new<=helpers and new<=optional, 'Stock collision or missing overlay')
    joined = stock|helpers
    check(added<=joined and optional<=joined and not retired & joined, 'Missing/retired class')
    normalized = (joined - added - optional) | retired
    check(len(normalized)==16914 and nameshash(normalized)==EXPECTED_BASE,'Invalid merged Cast inventory')



VIEW = 'a(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;'
PLAYER = 'Lcom/sauzask/nicoid/NicoidVideoFragment;'
PREV_FIELD = PLAYER+'->A1:Lcom/sauzask/nicoid/NicoidVideoActivity;'
CURRENT_FIELD = PLAYER+'->A1:Landroidx/appcompat/app/AppCompatActivity;'


def pin_view_body(smali):
    # Exactly 21 updated activity accesses, plus one load in the null-ActionBar fallback.
    match = re.findall(r'(?ms)^\.method [^\n]*? '+re.escape(VIEW)+r'\n.*?^\.end method',smali)
    check(len(match)==1,'Unknown player view method')
    body=match[0]
    check(digest(body.encode())=='1a01eb00398be904b2bc485a7266a49f3972b9fe6e2fcd1bdbc3e376a982f2c3',
          'Unreviewed AppCompat video view')
    check(body.count(CURRENT_FIELD)==22 and PREV_FIELD not in body, 'Mixed owner descriptors')
    guard="""    if-nez v6, :cond_421

    iget-object v6, v0, Lcom/sauzask/nicoid/NicoidVideoFragment;->A1:Landroidx/appcompat/app/AppCompatActivity;

    invoke-static {v6}, Le/e/a/PlaybackSession;->dialogContext(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v6

    goto :goto_425

    :cond_421
"""
    join='    :goto_425\n'
    check(body.count(guard)==body.count(join)==1,'Missing null ActionBar guard')
    body=body.replace(guard,'').replace(join,'')
    refs=[s for s in body.splitlines() if CURRENT_FIELD in s]
    check(len(refs)==21 and all(s.lstrip().startswith('iget-object ') for s in refs),'A1 accesses')
    body=body.replace(CURRENT_FIELD,PREV_FIELD)
    labels=re.findall(r'^ +(:[a-z_]+_[0-9a-f]+)$',body,re.M)
    ids={label:':'+str(i) for i,label in enumerate(labels)}
    body=re.sub(r'(?<!\S):[a-z_]+_[0-9a-f]+\b|(?<=\{):[a-z_]+_[0-9a-f]+\b',lambda m:ids[m.group()],body)
    check(digest(body.encode())=='41a5374a23be8b7635129328d74b6e89154f0ac8b81e7ae804d571da93026b17',
          'Unreviewed video view beyond the exact guard and 21 ownership updates')


def pin_view_audit(source):
    # Exact 2.4.8-dev.3 Patcher method fingerprint measured by BodyAudit.
    # Pin this version's exact executable, not a widened legacy allowlist.
    target='"'+PLAYER+'->'+VIEW+'\\t'
    old = ('2d38109d28fb9642ffb84bbece6ac8d32a6154d0a9e34c8c1bf45738b4ac3629 '
           '378aee149550ce63928d1d228e096de27b64c7a7e23a59577bb154a229951409')
    new='7dae0a82f618d79610c0af6f46c13ebec31534e07bf6637d0743cda898731453'
    check(source.count(target+old+'"')==1,'Unrecognized player audit pin')
    return source.replace(target+old+'"',target+new+'"')


def audit_jvm_dex(work, bundle, stock, helpers, new, java, desktop, tools):
    anchor='  "Le/e/a/SettingsValueStyle246;",'
    previous=java.read_text()
    check(previous.count(anchor)==1,'Unexpected audit source')
    source=previous.replace(anchor,''.join(f'  "{x}",\n' for x in sorted(new))+anchor)
    if VID in new:
        source=pin_view_audit(source)
    verify_set(stock, helpers, new, source)
    raw=work/java.name
    raw.write_text(source)
    compiled=work/'compiled'
    run(VM+['-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-cp',desktop,'-d',compiled,raw],check=True)
    files=sorted(compiled.rglob('*.class'))
    check(files==[compiled/JVM], 'Unexpected JVM inventory')
    jvm=files[0].read_bytes()
    check(all(jvm.count(n.encode())==1 for n in new), 'JVM audit references')
    d=work/'d8'
    d.mkdir()
    run(VM+['-cp',tools/'r8.jar','com.android.tools.r8.D8','--min-api','26','--classpath',desktop,
            '--output',d,*files],check=True)
    replacement = decode((d/'classes.dex').read_bytes(),work,'audit')
    check(list(replacement.rglob('*.smali'))==[replacement/AUDIT],'Extra audit DEX classes')
    src=decode(bundle.read(ROOT),work,'root')
    change=(replacement/AUDIT).read_text()
    check(all(change.count('"'+n+'"')==1 for n in new), 'Android audit references')
    (src/AUDIT).write_text(change)
    dexdata=assemble(src,work/'result.dex')
    check(dex(dexdata)==dex(bundle.read(ROOT)), 'Root class drift')
    same_tree(src,decode(dexdata,work,'root-checked'))
    if not new:
        check(jvm==bundle.read(JVM),'2.4.7 JVM reproduction mismatch')
        check(change==(decode(bundle.read(ROOT),work,'check-base')/AUDIT).read_text(),'2.4.7 audit reproduction mismatch')
    # Execute actual Java checks against the complete merged stock+helper inventory.
    inventory=work/'classes.txt'
    inventory.write_text('\n'.join(sorted(stock|helpers))+'\n')
    probe=work/'Probe.java'
    probe.write_text(PROBE)
    run(VM+['-cp',os.pathsep.join(map(str,(compiled,desktop))),probe,inventory,*sorted(new)],check=True)
    return {JVM:jvm, ROOT:dexdata}


PROBE = r"""
import java.nio.file.*;
import java.util.*;
import java.lang.reflect.*;
class Probe {
    public static void main(String[] args) throws Exception {
        Class<?> c=Class.forName("app.nicoid.patches.LegacyOkHttpPrune262");
        Method count=c.getDeclaredMethod("baseCount",Collection.class), hash=c.getDeclaredMethod("baseHash",Collection.class);
        count.setAccessible(true); hash.setAccessible(true);
        Set<String> names=new HashSet<>(Files.readAllLines(Path.of(args[0])));
        if (!Integer.valueOf(16914).equals(count.invoke(null,names))
            || !"cf64dc9dd7c8905151b5848afa06b1310c3d3096ae4ea4170974a07b63b72928".equals(hash.invoke(null,names)))
            throw new AssertionError("Incorrect normalized count or hash");
        for(int i=1;i<args.length;i++){
            if(!names.remove(args[i])) throw new AssertionError("Unknown helper");
            try {count.invoke(null,names);throw new AssertionError("Missing class was not rejected");}
            catch(InvocationTargetException e){if(!(e.getCause() instanceof IllegalStateException))throw e;}
            names.add(args[i]);
        }
        System.out.println("JVM: 16914 normalized stock/helper classes, SHA-256 verified; missing-class rejection cases="+(args.length-1));
    }
}
"""

def verify_wiring(helpers, delta, work):
    host = 'Le/e/a/MultiTabs227$Host;'
    player = 'Lcom/sauzask/nicoid/NicoidVideoFragment;'
    act = 'Landroidx/appcompat/app/AppCompatActivity;'
    import verify_settings as settings
    hi = decode(helpers, work, 'host-check', {host, VID, 'Le/e/a/SettingsCategories241;', 'Le/e/a/VideoTabLinkSettings248;', 'Le/e/a/VideoTabLinkSettings248$1;'})
    group=hi/settings.PACKAGE
    settings.verify_files(group)
    engine = (hi/(VID[1:-1]+'.smali')).read_text()
    outer = (hi/(host[1:-1]+'.smali')).read_text()
    for name in ('legacyStart','legacyFinish','intent','select','back','beforeClose','beforeSave','resume','destroy','capture','startFromContext','startFromList'):
        check(re.search(r'(?m)^\.method .*? '+name+r'\(',engine), 'Controller missing '+name)
    for name in ('select', 'capture','resume','beforeClose'):
        check(VID+'->'+name+'(' in outer, 'Missing host hook: '+name)
    listener = 'Lcom/sauzask/nicoid/NicoidVideoListFragment$e;'
    listing = 'Lcom/sauzask/nicoid/NicoidVideoListActivity;'
    di = decode(delta,work,'delta-check',{player,listener,listing,'Le/e/a/k3;'})
    code = lambda cls: (di/(cls[1:-1]+'.smali')).read_text()
    pin_view_body(code(player))
    ctor = code('Le/e/a/k3;')
    check(ctor.count(VID+'->inlinePagerFragment(')==1 and ctor.count('Fragment;->x()Ld/k/a/h;')==1
          and ctor.count('FragmentActivity;->i()Ld/k/a/h;')==1, 'Wrong pager manager selection')
    check('.field public A1:'+act in code(player),'Player ownership descriptor')
    check(code(listener).count(VID+'->intent(')==2, 'List entry hooks')
    check(VID+'->back(' in code(listing), 'Back hook')


def package(args, hp, dp, java):
    check(re.fullmatch(r'2\.4\.8-dev\.[1-9][0-9]{0,4}',args.version),'Only unique numeric 2.4.8-dev.N accepted')
    check(args.version=='2.4.8-dev.11','Dev.11 inputs only')
    check(args.wired==bool(args.out), 'Packaging requires both --wired and --out')
    if args.out:
        check(args.out.name=='nicoid-re-v'+args.version+'.mpp', 'Expected nicoid-re-vVERSION.mpp')
        check(not args.out.exists() and not args.out.is_symlink(), 'Never replace a previous verification bundle')
    sys.path.insert(0,str(SCRIPTS))
    from verify_android_mpp import validate_mpp
    stock=dex(args.stock.read_bytes())
    with ZipFile(args.baseline) as bundle, TemporaryDirectory() as tmp:
        work=Path(tmp)
        old=dex(bundle.read(H))
        olddelta=dex(bundle.read(D))
        helpers=dex(hp)
        delta=dex(dp)
        check(len(stock)==8016 and len(old)==8918 and old<helpers, '2.4.7 helper classes removed')
        check(olddelta<=delta and delta<=stock and not delta & helpers,'Unrecognized delta class')
        additions=helpers-old
        controllers={n for n in additions if re.fullmatch(r'Le/e/a/VideoTabInlineController248(?:\$[a-zA-Z_0-9$]+)?;',n)}
        check(nameshash(additions-controllers)==CORE, 'Unreviewed helpers: '+str(sorted(additions)))
        pager = 'Le/e/a/k3;'
        check(pager in delta-olddelta, 'Missing player pager constructor delta')
        check(nameshash(delta-olddelta-{pager})==ADDITIONAL_DELTA, 'Unexpected delta changes '+str(sorted(delta-olddelta)))
        if args.wired or controllers:
            check(VID in additions,'Not wired: no controller')
            verify_wiring(hp,dp,work)
        check(hp[:8]==bundle.read(H)[:8] and dp[:8]==bundle.read(D)[:8],'Wrong payload DEX format')
        print('Validated',len(additions),'added helpers,',len(delta-olddelta),'additional stock delta classes',flush=True)
        updates=audit_jvm_dex(work,bundle,stock,helpers,additions,java,args.desktop,args.tools)
        updates[H]=versioned(hp,work,args.version)
        check(dex(updates[H])==helpers,'Version stamp changed inventory')
        updates[D]=dp
        oldversion=b'\r\nVersion: 2.4.7\r\n'
        original=bundle.read(MANIFEST)
        check(original.count(oldversion)==1 and original.endswith(b'\r\n\r\n'),'Unrecognized manifest')
        updates[MANIFEST]=original.replace(oldversion,b'\r\nVersion: '+args.version.encode('ascii')+b'\r\n')
        check(set(updates)=={MANIFEST,H,D,JVM,ROOT},'Unexpected overlay')
        print('Changed members:',json.dumps({k:digest(v) for k,v in sorted(updates.items())},sort_keys=True),flush=True)
        if not args.out:
            print('Checks only. No MPP produced.',flush=True)
            return
        # Stage in private storage, verify every extracted byte and validate nested DEX
        # before creating the one explicit destination. Nothing goes to a network.
        path=work/'verification.mpp'
        with ZipFile(path,'x',compresslevel=9) as provisional:
            for item in bundle.infolist():
                n=item.filename
                provisional.writestr(copy.copy(item),updates[n] if n in updates else bundle.read(item),compresslevel=9)
        with ZipFile(path) as out:
            check(out.namelist()==bundle.namelist() and len(set(out.namelist()))==87 and out.testzip() is None, 'Unexpected bundle contents')
            changed=set()
            for name in out.namelist():
                data=out.read(name)
                if data!=bundle.read(name):
                    check(name in updates and data==updates[name], 'Unexpected mutation: '+name)
                    changed.add(name)
            check(changed==updates.keys(), 'Missing change')
        print('Manager structural verification:',validate_mpp(path,args.version),flush=True)
        with args.out.open('xb') as target:
            target.write(path.read_bytes())
        check(digest(args.out.read_bytes())==digest(path.read_bytes()),'Bundle copy mismatch')
        print(args.out.name,args.out.stat().st_size,digest(args.out.read_bytes()),flush=True)


def apply_patch(base, patch):
    run(['patch', '-d', base, '-p1', '--batch', '--forward', '--fuzz=0',
         '--no-backup-if-mismatch', '-i', patch], check=True)


def build(args):
    global CP
    for name in ('baseline', 'stock', 'desktop'):
        check(digest(getattr(args,name).read_bytes())==PINS[name], 'Pinned input mismatch: '+name)
    for name, expected in JARS.items():
        check(digest((args.tools/name).read_bytes())==expected, 'Pinned tool mismatch: '+name)
    CP=os.pathsep.join(str(args.tools/n) for n in JARS if n not in
                       ('ecj.jar','r8.jar'))
    with ZipFile(args.baseline) as mpp, TemporaryDirectory() as temp:
        work=Path(temp)
        stock_paths={}
        archive=HERE/'overlays.zip'
        check(digest(archive.read_bytes())=='951f2680249399046a5d2ddd29a9a743ae9ec56a1cfa22075aa940188c66f742', 'Overlay archive changed')
        with ZipFile(archive) as z:
            layout=json.loads(z.read('overlays.json'))
            members=['overlays.json']+[(Path('overlays')/k/rel).with_suffix('.patch').as_posix()
                                       for k in ('helpers','delta') for rel in layout[k]]
            check(z.namelist()==members and z.testzip() is None, 'Overlay archive layout')
            check(all(not Path(m).is_absolute() and '..' not in Path(m).parts for m in members),
                  'Invalid overlay path')
            z.extractall(work, members)
        for rel, entry in layout['delta'].items():
            if entry['stock']:
                stock_paths['L'+rel.removesuffix('.smali')+';']=rel
        stock=decode(args.stock.read_bytes(),work,'stock',set(stock_paths))
        result=[]
        for kind, member in (('helpers',H),('delta',D)):
            tree=decode(mpp.read(member),work,kind)
            for rel, entry in layout[kind].items():
                target=tree/rel
                if entry['stock']:
                    check(not target.exists(), 'Unexpected existing stock class: '+rel)
                    target.parent.mkdir(parents=True,exist_ok=True)
                    copyfile(stock/rel,target)
                before=target.read_bytes() if target.exists() else b''
                check(digest(before)==entry['before'], 'Overlay input changed: '+rel)
                apply_patch(tree,(work/'overlays'/kind/rel).with_suffix('.patch'))
                check(digest(target.read_bytes())==entry['after'], 'Overlay output changed: '+rel)
            payload=assemble(tree,work/(kind+'-assembled.dex'))
            same_tree(tree,decode(payload,work,kind+'-verified'))
            result.append(payload)
        audit=work/'LegacyOkHttpPrune262.java'
        copyfile(REPO/'patches/src/main/java/app/nicoid/patches'/audit.name, audit)
        apply_patch(work,HERE/'audit.patch')
        check(digest(audit.read_bytes())==PINS['audit'],'Audit source changed')
        package(args,*result,audit)


if __name__=='__main__':
    parser=ArgumentParser(description=__doc__)
    for option in ('baseline','stock','desktop','tools','out'):
        parser.add_argument('--'+option,type=lambda value: Path(value).resolve(),required=True)
    parser.set_defaults(version='2.4.8-dev.11',wired=True)
    build(parser.parse_args())
