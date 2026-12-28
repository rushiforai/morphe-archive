"""Run the exact disassembled instructions against a recording Canvas; not a device FPS test."""
import re, sys, struct
from pathlib import Path

def run(s,name,args,fields,screen):
    body=next(z for z in s.split('.end method') if re.search(r'^\.method [^\n]* '+re.escape(name)+r'\(',z,re.M))
    ops=[x.split('    #')[0].strip() for x in body[body.index('    .registers '):].splitlines() if x.strip() and not x.strip().startswith(('.', '#'))]
    r={'p0':fields,**{'p'+str(i+1):v for i,v in enumerate(args)}};last=None;events=[];alloc=[];pc=0
    labels={x:i for i,x in enumerate(ops) if x.startswith(':')}
    while pc<len(ops):
        line=ops[pc];pc+=1
        if line.startswith(':'):continue
        op,_,tail=line.partition(' '); words=tail.replace(',','').split()
        if op=='return-void':break
        if op in ('new-instance',):
            typ=words[1];r[words[0]]={'type':typ,'ops':[]} if 'Path;' in typ else {'type':typ};alloc.append(typ)
        elif op.startswith('const'):
            v=int(words[1],0) if op!='const-string' else ''; r[words[0]]=struct.unpack('<f',struct.pack('<I',v & 0xffffffff))[0] if op=='const/high16' or (op=='const' and isinstance(v,int) and 0x33000000<=abs(v)<=0x44000000) else v
        elif op.startswith('move-result'):r[words[0]]=last
        elif op.startswith('move'):r[words[0]]=r[words[1]]
        elif op.startswith('iput'):r[words[1]][words[2].split('->')[1].split(':')[0]]=r[words[0]]
        elif op.startswith('iget'):r[words[0]]=r[words[1]][words[2].split('->')[1].split(':')[0]]
        elif op.startswith('sget'):r[words[0]]=words[1].split('->')[1].split(':')[0]
        elif op.startswith('if-eqz'):
            if not r[words[0]]:pc=labels[words[1]]
        elif op=='goto':pc=labels[words[0]]
        elif op=='int-to-float':r[words[0]]=float(r[words[1]])
        elif op in ('mul-float','div-float','sub-float'):
            a,b=r[words[1]],r[words[2]];r[words[0]]=a*b if op=='mul-float' else a/b if op=='div-float' else a-b
        elif op in ('div-float/2addr','sub-float/2addr','mul-float/2addr'):
            a,b=r[words[0]],r[words[1]];r[words[0]]=a/b if op[0]=='d' else a-b if op[0]=='s' else a*b
        elif op.startswith('invoke'):
            reg,func=re.fullmatch(r'\{(.*?)\}, (.*)',tail).groups()
            if ' .. ' in reg:
                lo,hi=map(lambda x:int(x[1:]), reg.split(' .. '));regs=['v'+str(i) for i in range(lo,hi+1)]
            else:regs=reg.split(', ') if reg else []
            vs=[r[x] for x in regs]; f=func.split('->')[1].split('(')[0]
            if f=='<init>':continue
            if 'Landroid/graphics/Canvas;' in func:
                xs=[]
                for a in vs[1:]:
                    if isinstance(a,dict):xs.append(dict(a,ops=a['ops'][:]) if 'ops' in a else dict(a))
                    else:xs.append(a)
                events.append([f,*xs])
            elif 'Landroid/graphics/Path;' in func: vs[0]['ops'].append([f,*vs[1:]])
            elif 'Landroid/graphics/Paint;' in func:vs[0][f]=vs[1]
            elif f=='getBounds':last={'left':screen[0],'top':screen[1]}
            elif f in ('getWidth','width'):last=screen[2]
            elif f in ('getHeight','height'):last=screen[3]
            elif f=='getOutlineProvider':last=None
            elif f=='getContext':last='context'
            elif f=='accent':last=screen[4]
            elif f=='min':last=min(vs)
            elif f in ('circle','setText','setPadding','setMinimumWidth','setMinimumHeight','setMinWidth','setMinHeight'):pass
            else:raise ValueError(line)
        else:raise ValueError(line)
    return events,alloc

def audit(base,new):
    n=0
    for name,mode in [('Review181$Heart','draw'),('Nicoad190$AdIcon','onDraw')]:
        old=(base/(name+'.smali')).read_text();changed=(new/(name+'.smali')).read_text()
        for fill in (True,False):
            for color in (0xFFFF00AA,0xFF00FF00):
                for wh in ((0,0,24,24),(2,8,32,40),(3,5,160,120)):
                    screen=[*wh,color];args=[color,fill] if mode=='draw' else ['context']
                    a={};b={};run(old,'<init>',args,a,screen);run(changed,'<init>',args,b,screen)
                    for accent in (color,color^0x0000ffff):
                        screen[-1]=accent
                        left,al=run(old,mode,['canvas'],a,screen);right,bl=run(changed,mode,['canvas'],b,screen)
                        assert left==right,(name,left,right)
                        assert len(al)==2 and bl==[],(al,bl)
                        n+=1
    print(f'{n} emitted draw traces equivalent; each draw: 2 -> 0 allocations; host recording, not GPU timing')
if __name__=='__main__':audit(*map(Path,sys.argv[1:]))
