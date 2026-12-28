"""Evaluate the narrow cached-swipe owner branch with deterministic views."""
import re

def verify(root):
    s=(root/'SelectionSurface263.smali').read_text()
    method=re.search(r'(?ms)^\.method private source\(\)Landroid/view/View;\n(.*?)^\.end method$',s).group(1)
    fallthrough=re.search(r'if-eqz v0, (:[a-z0-9_]+)',method).group(1)
    prefix=method[:method.index('    '+fallthrough+'\n')]
    ops=[l.strip() for l in prefix.splitlines() if l.strip() and not l.strip().startswith(('.','#'))]
    labels={x:i for i,x in enumerate(ops) if x.startswith(':')}
    def run(src,row):
        self={'swipeSource':src,'row':row};regs={'p0':self};result=None;i=0
        for _ in range(70):
            op=ops[i];i+=1
            if op.startswith(':'):continue
            t=op.replace(',','').split()
            if t[0]=='iget-object':regs[t[1]]=regs[t[2]][t[3].split('->')[1].split(':')[0]]
            elif t[0]=='iput-object':regs[t[2]][t[3].split('->')[1].split(':')[0]]=regs[t[1]]
            elif t[0]=='const/4':regs[t[1]]=None if t[2]=='0x0' else int(t[2],0)
            elif t[0]=='if-eqz':
                if not regs[t[1]]:
                    if t[2]==fallthrough:return None,self
                    i=labels[t[2]]
            elif t[0]=='if-ne':
                if regs[t[1]] is not regs[t[2]]:i=labels[t[3]]
            elif t[0]=='invoke-virtual':
                obj=regs[re.search(r'\{(.*?)\}',op).group(1)]
                result=obj[re.search(r'->([^ (]+)\(',op).group(1)]
            elif t[0].startswith('move-result'):regs[t[1]]=result
            elif t[0]=='return-object':return regs[t[1]],self
            else:raise AssertionError(op)
            if i==len(ops):return None,self
        raise AssertionError('unterminated')
    root1,root2=object(),object()
    row={'getRootView':root1}
    src={'getRootView':root1,'isAttachedToWindow':True,'isShown':True}
    assert run(src,row)[0] is src
    for x in (dict(src,getRootView=root2),dict(src,isShown=False),dict(src,isAttachedToWindow=False)):
        value,state=run(x,row);assert value is None and state['swipeSource'] is None
    assert run(None,row)[0] is None
    print('PASS: same-root cached swipe accepted; detached, hidden and cross-root source cleared before ordinary resolution')

if __name__=='__main__':
    import sys
    from pathlib import Path
    verify(Path(sys.argv[1]))
