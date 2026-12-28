"""Execute the emitted inlineTouch branch graph with deterministic collaborators.
This tests event ownership, not Android timing, rendering or actual player speed.
"""
import re
from pathlib import Path

def execute(path, action=0, owner=True, fragment=True, flags=(), hold=False):
    text=path.read_text()
    method=re.search(r'(?ms)^\.method public static inlineTouch\(Landroid/app/Activity;Landroid/view/MotionEvent;\)Z\n(.*?)^\.end method$',text).group(1)
    ops=[s.strip() for s in method.splitlines() if s.strip() and not s.strip().startswith(('.','#'))]
    labels={op:i for i,op in enumerate(ops) if op.startswith(':')}
    regs={'p0':'activity','p1':'event' if action is not None else None}
    calls=[]
    state={'armed':False,'active':hold}
    def invoke(name):
        calls.append(name)
        if name=='inlineTouchPlayer': return 'owner' if owner else None
        if name=='getActionMasked': return action
        if name=='touch/HoldSpeed':
            if action==0: state['armed']=True
            if action in (1,3,5): state['active']=False
            return hold
        if name=='stop': state.update(armed=False,active=False);return None
        if name in ('activityInput','activityTouch'):return None
        return name in flags
    i=0; result=None
    for _ in range(200):
        op=ops[i];i+=1
        if op.startswith(':'):continue
        if op.startswith('const/4 '):
            a,b=op.split()[1:];regs[a.rstrip(',')]=int(b,0)
        elif op.startswith('invoke-'):
            cls,name=re.search(r'}, L([^;]+);->([^ (]+)',op).groups()
            if name=='touch':name+='/'+cls.split('/')[-1]
            result=invoke(name)
        elif op.startswith('move-result'):
            regs[op.split()[1]]=result
        elif op.startswith(('if-eqz ','if-nez ')):
            cond,r,label=op.replace(',','').split()
            if bool(regs[r])==(cond=='if-nez'):i=labels[label]
        elif op.startswith('goto '):i=labels[op.split()[1]]
        elif op.startswith('instance-of '):regs[op.split()[1].rstrip(',')]=fragment
        elif op.startswith('check-cast '):pass
        elif op.startswith('iget-object '):regs[op.split()[1].rstrip(',')]='view'
        elif op.startswith('return '):return bool(regs[op.split()[1]]),calls,state
        else:raise AssertionError(op)
    raise AssertionError('route failed to terminate')

def verify(old,new):
    H='touch/HoldSpeed'
    assert H not in execute(old)[1], 'baseline must exhibit missing route'
    false,c,s=execute(new);assert not false and c.count(H)==1 and s['armed'] and 'activityTouch' in c
    for a in (1,2,3,5):
        consumed,c,s=execute(new,action=a,hold=True)
        assert consumed and c.count(H)==1 and 'activityTouch' not in c and 'touch/PlayerGestures219' not in c
        assert s['active']==(a==2)
    for a in (1,2,3,5):
        consumed,c,s=execute(new,action=a)
        assert not consumed and c.count(H)==1 and 'activityTouch' in c
    for flag in ('miniOwnsDown','routeInline253','blockGesture','blocks','retaining','active'):
        consumed,c,s=execute(new,flags=(flag,))
        assert H not in c and 'stop' in c and not s['armed']
        assert consumed==(flag=='routeInline253')
    for flag in ('touch/PlayerGestures219','touch/PlayerGestures'):
        consumed,c,s=execute(new,flags=(flag,))
        assert consumed and c.count(H)==1 and 'stop' in c and not s['armed']
    consumed,c,s=execute(new,action=3,flags=('cancelling',),hold=True)
    assert not consumed and H not in c and 'stop' not in c and 'activityInput' in c and s['active']
    consumed,c,s=execute(new,owner=False,hold=True)
    assert not consumed and H not in c and 'stop' in c and not s['active']
    consumed,c,s=execute(new,action=None)
    assert not consumed and not c
    consumed,c,s=execute(new,fragment=False)
    assert not consumed and H in c and 'routeInline253' not in c
    print('Inline gesture: baseline bypass reproduced; 20+ branch scenarios passed')

if __name__=='__main__':
    import sys
    verify(*map(Path,sys.argv[1:]))
