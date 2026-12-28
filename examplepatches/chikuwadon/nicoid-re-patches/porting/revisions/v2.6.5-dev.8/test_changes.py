"""Evaluate the emitted ColorStateList, stroke and shape parameters using a narrow
register interpreter. Not Android rendering or ART execution."""
from pathlib import Path
import re,sys

def body(s,name):
    return re.search(r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\n(.*?)^\.end method$',s).group(1)

def run(b,rtl,dark,leading,ink,density):
    ops=[s.strip().split('    #')[0] for s in b.splitlines() if s.strip() and not s.strip().startswith(('.','#'))]
    labels={s:i for i,s in enumerate(ops) if s.startswith(':')}
    r={'p0':{'rtl':rtl},'p1':int(dark),'p2':int(leading),'p3':ink};result=None;i=0
    for _ in range(200):
        op=ops[i];i+=1
        if op.startswith(':'):continue
        t=op.replace(',','').split();ins=t[0]
        if ins.startswith('const'):
            n=int(t[2],0)
            if ins=='const/high16' and n in (0x40000000,):n=2.0
            r[t[1]]=n
        elif ins=='new-instance':r[t[1]]={'type':t[2]}
        elif ins=='new-array':r[t[1]]=[None]*r[t[2]]
        elif ins=='int-to-float':r[t[1]]=float(r[t[2]])
        elif ins=='xor-int/2addr':r[t[1]]^=r[t[2]]
        elif ins=='aput' or ins=='aput-object':r[t[2]][r[t[3]]]=r[t[1]]
        elif ins=='filled-new-array':result=[r[x] for x in re.search(r'\{(.*?)\}',op).group(1).replace(',','').split()]
        elif ins.startswith('move-result'):r[t[1]]=result
        elif ins=='if-ne':
            if r[t[1]]!=r[t[2]]:i=labels[t[3]]
        elif ins=='if-eqz':
            if not r[t[1]]:i=labels[t[2]]
        elif ins.startswith('goto'):i=labels[t[1]]
        elif ins.startswith('invoke'):
            args=[r[x] for x in re.search(r'\{(.*?)\}',op).group(1).replace(',','').split()]
            target=op.split('->')[1].split('(')[0]
            if target=='dp':result=int(args[1]*density+0.5)
            elif target=='max':result=max(args)
            elif target=='getLayoutDirection':result=int(args[0]['rtl'])
            elif target=='valueOf':result=args[0]
            elif target=='<init>':
                if len(args)>1:args[0]['init']=args[1:]
            elif target in ('setColor','setCornerRadii','setStroke'):args[0][target]=args[1:]
            else:raise AssertionError(op)
        elif ins=='return-object':return r[t[1]]
        else:raise AssertionError(op)
    raise AssertionError('loop')

def verify(root):
    s=(root/'InfoSplitGlass265.smali').read_text()
    a=(root/'InfoActions262.smali').read_text()
    b=body(s,'segmentRipple(Landroid/view/View;ZZI)Landroid/graphics/drawable/RippleDrawable;')
    for rtl in (False,True):
      for dark in (False,True):
       for leading in (False,True):
        for density in (0.5,1,2.75,4):
         ink=0xff123456 if dark else 0xffaabbcc
         x=run(b,rtl,dark,leading,ink,density)
         ripple,face,mask=x['init']
         expected=[22,22,5,5,5,5,22,22] if leading^rtl else [5,5,22,22,22,22,5,5]
         assert mask['setCornerRadii'][0]==face['setCornerRadii'][0]==[int(z*density+0.5) for z in expected]
         assert face['setColor']==[0] and mask['setColor']==[-1]
         assert ripple==(0x24ffffff if dark else 0x22000000)
         width,colors=face['setStroke'];assert width==max(1,int(2*density+0.5))
         states,values=colors['init'];assert states==[[0x101009e,0x101009c],[]] and values==[ink,0]
         for enabled in (False,True):
          for focused in (False,True):
           for pressed in (False,True):
            active={key for key,on in [(0x101009e,enabled),(0x101009c,focused),(0x10100a7,pressed)] if on}
            assert next(v for spec,v in zip(states,values) if set(spec)<=active)==(ink if enabled and focused else 0)
    b=body(a,'ripple(Le/e/a/InfoSplitGlass265$State;Landroid/view/View;ZZ)Landroid/graphics/drawable/RippleDrawable;')
    assert 'getTextColors()' in b and 'getDefaultColor()I' in b and 'segmentRipple(Landroid/view/View;ZZI)' in b
    assert 'setColor(Landroid/content/res/ColorStateList;)V' in b # pre-existing video ripple color override
    assert 'segmentRipple(Landroid/view/View;ZZ)' not in a+s
    print('PASS: split focus outline (enabled + focused only), exact original ripple/RTL radii and themed ink: 32 geometries x 8 states')
if __name__=='__main__':verify(Path(sys.argv[1]))
