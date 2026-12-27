"""Execute the emitted app-owned smali with a deterministic Cast manager/callback fixture.
No Android services, credentials, real receivers, or network. Input: baksmali output file.
"""
from pathlib import Path
from itertools import product
import re,sys
def verify(path):
    raw=Path(path).read_text()
    bodies={}
    for decl,body in re.findall(r'(?ms)^\.method ([^\n]+)\n(.*?)^\.end method',raw):
        name=decl.split('(')[0].split()[-1]
        if ' bridge ' in decl or name not in ('attach','detach','disconnect','close','onSessionStarting','onSessionResuming','onSessionStarted','onSessionResumed','onSessionEnded','onSessionSuspended','start'):continue
        code=[];labels={}
        for ln in body.splitlines():
            ln=ln.strip()
            if not ln or ln.startswith(('.','#')):continue
            if ln.startswith(':'):labels[ln]=len(code)
            else:code.append(ln)
        bodies[name]=code,labels
    def run(st,m,args):
        code,labels=bodies[m]
        reg={f'p{i}':v for i,v in enumerate(['self']+list(args))}
        pc=0;last=None
        for _ in range(130):
            ln=code[pc];pc+=1;parts=ln.split(' ',1);op=parts[0];a=parts[1].split(', ') if len(parts)>1 else []
            if op=='return-void':return
            if op.startswith('iget-'):reg[a[0]]=st[a[2].split('->')[1].split(':')[0]]
            elif op.startswith('iput-'):
                st[a[2].split('->')[1].split(':')[0]]=None if op=='iput-object' and reg[a[0]]==0 else reg[a[0]]
            elif op in ('if-eqz','if-nez'):
                if bool(reg[a[0]])==(op=='if-nez'):pc=labels[a[1]]
            elif op in ('if-eq','if-ne'):
                if (reg[a[0]]==reg[a[1]])==(op=='if-eq'):pc=labels[a[2]]
            elif op.startswith('goto'):pc=labels[a[0]]
            elif op=='const/4':reg[a[0]]=int(a[1],0)
            elif op in ('const-string','const-class','new-instance'):reg[a[0]]=a[1]
            elif op.startswith('move-result'):reg[a[0]]=last
            elif op.startswith('invoke-'):
                rs,target=parts[1].split('}, ');rs=[reg[r] for r in rs.lstrip('{').split(', ') if r]
                target=target.split('->')[1].split('(')[0];obj=rs[0] if rs else None
                if target=='requireMainThread' or target=='<init>':pass
                elif target in bodies:run(st,target,rs[1:])
                elif target=='getCurrentCastSession':last=st['current']
                elif target=='isConnected':last=st['connected']
                elif target=='getSessionId':last=obj
                elif target=='endCurrentSession':st['end'].append(st['current'])
                elif target in ('removeMessageReceivedCallbacks','setMessageReceivedCallbacks'):st['calls'].append((target,obj))
                elif target in ('onReady','onEnded','onSuspended'):st['calls'].append((target,rs[1]))
                elif target in ('addSessionManagerListener','removeSessionManagerListener'):st['calls'].append((target,obj))
                else:raise AssertionError(target)
            else:raise AssertionError(ln)
        raise AssertionError('nontermination')
    def fixture(started,obs,att,current,conn=True):
        return dict(started=started,observed=obs,attached=att,current=current,connected=conn,listener='listener',manager='manager',calls=[],end=[])
    failures=[];counts=0
    def check(name,got,want):
        nonlocal counts
        counts+=1
        if got!=want:failures.append((name,got,want))
    dom=(None,'A','B')
    for started,obs,att,current in product((False,True),dom,dom,dom):
        st=fixture(started,obs,att,current)
        run(st,'disconnect',[])
        owner=att or obs
        check('disconnect',st['end'],[owner] if started and owner and current==owner else [])
        for incoming,conn in product(('A','B'),(False,True)):
            for cb in ('onSessionStarted','onSessionResumed'):
                st=fixture(started,obs,att,current,conn)
                run(st,cb,[incoming,'id' if cb.endswith('Started') else False])
                wanted=started and conn and att!=incoming and (current==incoming or (not current and obs==incoming and att in (None,incoming)))
                check(cb,[(e,s) for e,s in st['calls'] if e=='onReady'],[('onReady',incoming)] if wanted else [])
                check(cb+' owner',st['attached'],incoming if wanted else att)
    for pre in ('onSessionStarting','onSessionResuming'):
        st=fixture(True,'B','B','B')
        run(st,pre,['A']+(['id'] if pre.endswith('Resuming') else []))
        check('stale pre while B attached',(st['attached'],st['observed'],st['calls']),('B','B',[]))
        run(st,'onSessionStarted',['A','id'])
        check('stale ready while B active',st['attached'],'B')
        st['current']='A'
        run(st,'onSessionStarted',['A','id'])
        check('new owner after missing or early pre',(st['attached'],st['observed']),('A','A'))
        st['calls']=[]
        run(st,'onSessionStarted',['A','id'])
        check('duplicate ready',st['calls'],[])
        run(st,'onSessionEnded',['B',0])
        check('late ended old',st['attached'],'A')
        run(st,'close',[]);log=st['calls'][:]
        run(st,'close',[]);run(st,'disconnect',[])
        check('repeated cleanup',st['calls'],log)
        check('stale disconnect after close',st['end'],[])
        st=fixture(True,None,None,None);run(st,pre,['B']+(['id'] if pre.endswith('Resuming') else []))
        check('provisional preserved',st['observed'],'B')
        run(st,'disconnect',[]);check('close before framework selects',st['end'],[])
        st['current']='B';run(st,'disconnect',[]);check('explicit stop during owned connection',st['end'],['B'])
    print(f'{counts-len(failures)}/{counts} emitted ownership assertions (failed {len(failures)})')
    if failures:print('First failing case:',failures[0]);return False
    return True
if __name__=='__main__':
    if not verify(sys.argv[1]):raise SystemExit(1)
