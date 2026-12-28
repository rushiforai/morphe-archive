"""Verify emitted instructions and unchanged non-target methods."""
import re
from change import method, OWNED

def methods(s):
    return {m.splitlines()[0]:m for m in re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method\n',s)}

def verify(root,old):
    changes={
        'FollowFeed':{'appendSearch259','openSearch259','searchPageD11'},
        'LocalPlaylists':{'options'},
        'MenuOptions119':{'menu','queueTitleD11','playlistQueueD11'},
        'QueueUi120':{'show'},
    }
    for n in OWNED:
        a=methods((old/(n+'.smali')).read_text())
        b=methods((root/(n+'.smali')).read_text())
        # Whole-dex reassembly may change encoding and branch label offsets.
        # Verify unchanged methods through normalized labels and string opcode.
        def norm(s):
            labels={}
            def label(m):
                key=m.group()
                if key not in labels:labels[key]=f':L{len(labels)}'
                return labels[key]
            s=re.sub(r':(?:cond|goto|try_start|try_end|catch|catchall|array|pswitch|sswitch)_[0-9a-f]+',label,s)
            return s.replace('const-string/jumbo','const-string')
        def name(k):return k.split('(')[0].split()[-1]
        assert set(a)<=set(b),(n,'removed method')
        assert {name(k) for k in set(a)|set(b) if k not in a or norm(a[k])!=norm(b[k])}==changes[n],n
    def m(n,k):return method((root/(n+'.smali')).read_text(),k)
    a=m('FollowFeed','appendSearch259')
    assert a.index('->searchPageD11')<a.index('->removeItem')<a.index('->add(')
    assert '->findItem' in a and '0x5f52' in a
    assert '->searchPageD11' in m('FollowFeed','openSearch259')
    a=m('FollowFeed','searchPageD11')
    for k in ('nicoid_followed_channels','nicoid_creator_followers','nicoid_creator_series','nicorepo','TabRoutes228;->screen'):
        assert k in a,k
    p=m('LocalPlaylists','options')
    assert p.index('->reordering:Z')<p.index('->selecting:Z')<p.index('->playlistQueueD11')<p.index('"Create playlist"')
    q=m('MenuOptions119','playlistQueueD11')
    assert q.index('->removeItem')<q.index('->add(')<q.index('->setOnMenuItemClickListener')<q.index('->setShowAsAction')
    assert '0x46de' in q and 'MenuOptions119$$ExternalSyntheticLambda19;-><init>' in q
    assert 'ManualQueue119;->show' in m('MenuOptions119','lambda$3')
    assert '->isActivePlaylist' in m('MenuOptions119','menu')
    assert '->queueTitleD11' in q and '->queueTitleD11' in m('MenuOptions119','menu') and '->queueTitleD11' in m('QueueUi120','show')
    print('PASS: shared page predicate, existing listener, first-order queue item and shared dialog title; unaffected methods retained')
