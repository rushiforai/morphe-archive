"""Compare canonical pre/post Google baksmali helper tree. No APK/account/network needed."""
import re, sys
from pathlib import Path
def methods(tree, c):
    return {m.group(2):m.group(0) for m in re.finditer(
        r"^\.method ([^\n]+ )?([^\s(]+\([^\n]+\n)[\s\S]*?^\.end method$",
        (tree/(c+".smali")).read_text(),re.M)}
def unique(bodies, prefix):
    matches=[v for k,v in bodies.items() if k.startswith(prefix+"(")]
    assert len(matches)==1,prefix
    return matches[0]
def test(before,after):
    n=0
    def require(value):
        nonlocal n
        n+=1
        assert value,n
    declared={
        'AccountLists':({'load','show','create','lambda$5','lambda$7','lambda$8'},
                        {'post265','runOnWorker265'}),
        'LocalPlaylists':({'add','choose'},{'editForRegistration265','readOnWorker265'}),
        'BulkVideoActions215':({'accountChooser','local'},set())}
    for c,(changed,added) in declared.items():
        base,out=methods(before,c),methods(after,c)
        require(set(base)<=set(out))
        require({k.split('(')[0] for k in set(out)-set(base)}==added)
        require({k.split('(')[0] for k in base if base[k]!=out[k]}==changed)
        for k,v in base.items():
            if k.split('(')[0] not in changed:require(v==out[k])
        if c=='AccountLists':
            post=unique(out,'post265')
            old=unique(base,'lambda$5')
            require('->post265(' in unique(out,'lambda$5'))
            # Preserve all original request/catch operations until old success flag join.
            require(old[old.index('    .line 8')+len('    .line 8'):old.index('\n    :goto_5d\n')].rstrip() in post)
            require('->fetchSingle(' in unique(out,'load'))
            require('->initializeCookies(' not in unique(out,'load'))
            require('->account(' in unique(out,'show'))
            require('->bindCreation(' in unique(out,'create'))
            for s in ('lambda$7','lambda$8'): require('->allowCreation(' in unique(out,s))
            require('->request(' not in unique(out,'show'))
        if c=='LocalPlaylists':
            require('->lambda$10(' in unique(out,'editForRegistration265'))
            require('->local(' in [v for k,v in out.items() if k.startswith('add(') and 'Ljava/lang/Object;)V' in k][0])
            require('->choose(' in unique(out,'choose'))
            for marker in ('->add(','->retainMetadata309(','->saveCounts(','->single('):
                require(marker in unique(out,'lambda$10'))
        if c=='BulkVideoActions215':
            require('->begin(' in unique(out,'accountChooser'))
            require('->fetchBulk(' in unique(out,'accountChooser'))
            require('->bulkLocal(' in unique(out,'local'))
    print(f'R04 actual helper owner/mutation routing: {n} structural assertions passed')
def test_merge(before,r04,other,full):
    # 'other' is the isolated, reviewed peer-lane expected tree. Never permit all methods in
    # an edited class or ignore a mismatch just because another lane used that class.
    before,r04,other,full=map(Path,(before,r04,other,full))
    test(before,r04)
    n=0
    for c in ('AccountLists','LocalPlaylists','BulkVideoActions215'):
        base,reg,merged=(methods(p,c) for p in (before,r04,full))
        peer=methods(other,c) if (other/(c+'.smali')).is_file() else base
        reg_keys={k for k in set(base)|set(reg) if base.get(k)!=reg.get(k)}
        peer_keys={k for k in set(base)|set(peer) if base.get(k)!=peer.get(k)}
        if reg_keys & peer_keys:raise AssertionError(('ownership collision',c,sorted(reg_keys&peer_keys)))
        expected={**peer,**{k:reg[k] for k in reg_keys}}
        assert set(expected)==set(merged),('unexpected merged descriptors',c)
        for k in expected:
            assert merged[k]==expected[k],('unreviewed merged content',c,k)
            n+=1
    print(f'R04 merged output: {n} exact method comparisons passed')
if __name__=='__main__':
    args=list(map(Path,sys.argv[1:]))
    (test if len(args)==2 else test_merge)(*args)
