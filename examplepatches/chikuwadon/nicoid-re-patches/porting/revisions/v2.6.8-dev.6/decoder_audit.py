"""Execute recorded decoder error control flow from the emitted smali on a deterministic fake backend.
Does not simulate Android MediaCodec or prove recovery of the vendor service on a device.
"""
import re
from pathlib import Path

def body(s,name):
    m=re.search(r'(?m)^\.method (?:[^\n]* )?'+name+r'\([^\n]*\n([\s\S]*?)^\.end method',s)
    if not m:raise AssertionError('Missing actual decoder method '+name)
    return m[1]

def interpret(code,obj,args):
    lines=[s.split(' #')[0].strip() for s in code.splitlines() if s.strip() and not s.strip().startswith(('.','#'))]
    labels={s:i for i,s in enumerate(lines) if s.startswith(':')}
    regs={'p'+str(i):a for i,a in enumerate([obj]+args)}; result=None;i=0
    while i<len(lines):
        s=lines[i];i+=1
        if s.startswith(':'): continue
        k=s.split()[0]; tail=s[len(k):].strip()
        parts=[x.strip() for x in tail.split(',')]
        if k.startswith('const'):
            regs[parts[0]]=int(parts[1],0);continue
        if k=='cmp-long':
            av,bv=regs[parts[1]],regs[parts[2]];regs[parts[0]]=(av>bv)-(av<bv);continue
        if k.startswith('move-result'):regs[tail]=result;continue
        if k.startswith(('iget','iput')):
            r,p,member=parts;name=member.split('->')[1].split(':')[0]
            if k.startswith('iget'):regs[r]=regs[p].get(name,0)
            else:regs[p][name]=regs[r]
            continue
        if k.startswith('if-'):
            a=regs[parts[0]]
            if len(parts)==2:
                yes=bool(a) if k=='if-nez' else a<=0 if k=='if-lez' else not bool(a)
                assert k in ('if-nez','if-eqz','if-lez'),s
            else:
                b=regs[parts[1]]
                if isinstance(a,dict) or isinstance(b,dict):same=a is b
                else:same=a==b
                yes=(not same) if k=='if-ne' else same
                assert k in ('if-ne','if-eq'),s
            if yes:i=labels[parts[-1]]
            continue
        if k=='new-instance':regs[parts[0]]={};continue
        if k.startswith('invoke'):
            raw=s[s.index('{')+1:s.index('}')].strip()
            a=[regs.get(r.strip(),None) for r in raw.split(',')] if raw else []
            n=s.split('->',1)[1].split('(',1)[0]
            if n in ('onError','endScrubbing'):continue
            if n=='getCurrentMediaItem':result=obj['item']
            elif n=='getPlayerError':result=obj['error']
            elif n=='getPlaybackState':result=obj['state']
            elif n=='getCurrentPosition':result=obj['position']
            elif n=='seekTo':obj['position']=a[1]
            elif n=='getPlayWhenReady':result=obj['playing']
            elif n=='equals':result=a[0] is a[1] or a[0]==a[1]
            elif n=='<init>':a[0].update(target=a[1],source=a[2],failure=a[3])
            elif n=='postDelayed':obj['queue'].append(a[1]);result=True
            elif n=='discardDecoderRetry270':obj['pendingDecoder270']=0
            elif n=='reconnectable':return 'normal-error'
            elif n=='prepare':obj['prepared']+=1
            else:raise AssertionError('Unexpected call '+n)
            continue
        if k=='return-void':return 'returned'
        raise AssertionError('Unhandled actual smali: '+s)
    raise AssertionError('no return')

def audit_decoder(root):
    s=(root/'e/e/a/Media3VideoPlayer.smali').read_text()
    # No network trust, renderer, track, volume or user play state is changed here.
    schedule=body(s,'onPlayerError')
    finish=body(s,'retryReclaimed270')
    for key in ('->play()', '->setMediaSource(', '->setVideoSurface(', '->setPlayWhenReady('):
        assert key not in finish
    for name in ('setVideoUri','release','pause','pauseForHandoff','stop','stopForReplacement','seekTo'):
        assert '->discardDecoderRetry270()' in body(s,name),name
    assert '->triedDecoder270:Z' in body(s,'setVideoUri')
    for code,playing,expected in [(4006,True,1),(4006,False,1),(4003,True,0),(2002,True,0),(6002,True,0)]:
        item=object();error={'errorCode':code}
        o={'player':object(),'main':object(),'item':item,'error':error,'state':1,'playing':playing,'prepared':0,'position':1094,'queue':[]}
        interpret(schedule,o,[error]);assert len(o['queue'])==expected
        if not expected:continue
        task=o['queue'][0]
        for diff in ({'released':True},{'item':object()},{'error':object()},{'state':3},{'pendingDecoder270':0},{}):
            copy=dict(o,**diff);interpret(finish,copy,[task,item,error]);assert copy['prepared']==(not diff),diff
        o['position']=0
        interpret(finish,o,[task,item,error]);interpret(finish,o,[task,item,error]);assert o['prepared']==1 and o['position']==1094 and o['playing']==playing
        assert interpret(schedule,o,[error])=='normal-error' and len(o['queue'])==1
    print('PASS emitted 4006 control flow: once/current item+error only; no auto-play; paused/stale/released/manual retry and error fallthrough')
