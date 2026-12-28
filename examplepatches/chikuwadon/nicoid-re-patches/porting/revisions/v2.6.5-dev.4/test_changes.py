"""Narrow emitted-DEX branch tests; no claim of Android rendering/timing."""
import re
from pathlib import Path

def body(text, signature):
    m=re.search(r'(?ms)^\.method [^\n]*'+re.escape(signature)+r'\n(.*?)^\.end method$',text)
    if not m: raise AssertionError(signature)
    return m.group(1)

def execute(b, state, *, post_ok=True, valid=True):
    ops=[s.strip() for s in b.splitlines() if s.strip() and not s.strip().startswith(('.','#'))]
    labels={op:i for i,op in enumerate(ops) if op.startswith(':')}
    r={'p0':'listener','p1':'preferences','p2':'key'}; i=0; result=None
    for _ in range(100):
        op=ops[i];i+=1
        if op.startswith(':'):continue
        parts=op.replace(',','').split(); ins=parts[0]
        if ins=='iget-boolean': r[parts[1]]=state.get(parts[3].split('->')[1].split(':')[0],False)
        elif ins=='iput-boolean':state[parts[3].split('->')[1].split(':')[0]]=bool(r[parts[1]])
        elif ins=='iget-object':r[parts[1]]='activity-reference'
        elif ins=='const/4':r[parts[1]]=int(parts[2],0)
        elif ins in ('if-eqz','if-nez'):
            if bool(r[parts[1]])==(ins=='if-nez'):i=labels[parts[2]]
        elif ins.startswith('invoke-'):
            name=re.search(r'->([^ (]+)\(',op).group(1)
            if name=='post':
                if post_ok:state['queue']+=1
                result=post_ok
            elif name=='access$000':result=valid
            elif name=='access$100':state['refresh']+=1
            elif name=='close':state.update(closed=True,refreshPending=False)
            elif name=='access$200':result='handler'
            elif name=='get':result='activity'
            else:result=None
        elif ins.startswith('move-result'):r[parts[1]]=result
        elif ins=='new-instance':r[parts[1]]='runnable'
        elif ins=='check-cast':pass
        elif ins=='goto':i=labels[parts[1]]
        elif ins=='return-void':return
        else:raise AssertionError(op)
    raise AssertionError('branch did not terminate')

def verify(root):
    listener=(root/'SettingsDisplay216$Listener.smali').read_text()
    notify=body(listener,'onSharedPreferenceChanged(Landroid/content/SharedPreferences;Ljava/lang/String;)V')
    run=body(listener,'lambda$onSharedPreferenceChanged$0$e-e-a-SettingsDisplay216$Listener(Landroid/content/SharedPreferences;)V')
    close=body(listener,'close(Landroid/content/SharedPreferences;)V')
    s=dict(queue=0,refresh=0)
    for _ in range(100):execute(notify,s)
    assert s['queue']==1 and s['refreshPending']
    execute(run,s);assert s['refresh']==1 and not s['refreshPending']
    execute(notify,s);assert s['queue']==2
    assert close.index('->closed:Z')<close.index('unregisterOnSharedPreferenceChangeListener')
    # Close writes both flags before unregistering; any old queued callback is inert.
    s.update(closed=True,refreshPending=False)
    execute(run,s);execute(notify,s)
    assert s['refresh']==1 and s['queue']==2
    s=dict(queue=0,refresh=0)
    execute(notify,s,post_ok=False);assert not s['refreshPending'] and s['queue']==0
    execute(notify,s);execute(run,s,valid=False);assert s['closed'] and not s['refresh']
    glass=(root/'PageGlass257.smali').read_text()
    allowed=body(glass,'allowed(Landroid/view/View;)Z')
    assert allowed.index('isShown()Z')<allowed.index('isHardwareAccelerated()Z')
    frame=body(glass,'frame(Landroid/view/View;Landroid/view/View;JZ)Le/e/a/PageGlass257$Frame;')
    assert frame.count('getRootView()')==2 and frame.index('getRootView()')<frame.index('getTag(I)')
    band=body(glass,'band(Landroid/view/View;Landroid/graphics/Canvas;Landroid/graphics/RectF;FI)V')
    assert band.count('getRootView()')>=3 and 'releaseBand()V' in band
    ui=(root/'InfoSplitGlass265.smali').read_text()
    reveal=body(ui,'revealRows(Landroid/view/View;)V')
    assert reveal.index('startEnabled')<reveal.index('setAlpha')<reveal.index('fastEffects')<reveal.index('->start()V')
    assert '->revealRows(' in body(ui,'choose(Landroid/view/View;[Ljava/lang/CharSequence;[Landroid/graphics/drawable/Drawable;Le/e/a/InfoSplitGlass265$Choice;)V')
    print('Settings burst, stale listener, rejected post, invalid Activity; Glass root/visibility and common motion contracts passed')

if __name__=='__main__':
    import sys
    verify(Path(sys.argv[1]))
