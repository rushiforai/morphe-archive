"""Execute the emitted narrow Smali branches with deterministic collaborators.
Not an Android rendering or ART test.
"""
from pathlib import Path
import re

def body(s,name):
    m=re.search(r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\n(.*?)^\.end method$',s)
    assert m,name
    return m.group(1)

def run(b, params, globals_):
    ops=[x.strip().split('    #')[0] for x in b.splitlines() if x.strip() and not x.strip().startswith(('.','#'))]
    labels={op:i for i,op in enumerate(ops) if op.startswith(':')}
    r={f'p{i}':v for i,v in enumerate(params)}; result=None; i=0
    for _ in range(300):
        op=ops[i];i+=1
        if op.startswith(':'): continue
        t=op.replace(',','').split(); ins=t[0]
        if ins.startswith('const'):r[t[1]]=int(t[2],0)
        elif ins=='sget-object':r[t[1]]=globals_[t[2]]
        elif ins.startswith('iget'):r[t[1]]=r[t[2]][t[3].split('->')[1].split(':')[0]]
        elif ins.startswith('iput'):r[t[2]][t[3].split('->')[1].split(':')[0]]=r[t[1]]
        elif ins=='check-cast':pass
        elif ins=='instance-of':r[t[1]]=isinstance(r[t[2]],dict) and r[t[2]].get('type')==t[3]
        elif ins=='new-array':r[t[1]]=[0]*r[t[2]]
        elif ins=='array-length':r[t[1]]=len(r[t[2]])
        elif ins=='aget-object':r[t[1]]=r[t[2]][r[t[3]]]
        elif ins=='filled-new-array':result=[r[x] for x in re.search(r'\{(.*?)\}',op).group(1).replace(',','').split()]
        elif ins.startswith('move-result'):r[t[1]]=result
        elif ins=='cmpl-float':r[t[1]]=(r[t[2]]>r[t[3]])-(r[t[2]]<r[t[3]])
        elif ins in ('if-eqz','if-nez'):
            if (r[t[1]] is not None and r[t[1]] != 0)==(ins=='if-nez'):i=labels[t[2]]
        elif ins in ('if-ne','if-eq','if-lt','if-gt'):
            a,c=r[t[1]],r[t[2]]
            eq=a is c if isinstance(a,(dict,list)) or isinstance(c,(dict,list)) else a==c
            if {'if-ne':lambda:not eq,'if-eq':lambda:eq,'if-lt':lambda:a<c,'if-gt':lambda:a>c}[ins]():i=labels[t[3]]
        elif ins.startswith('invoke-'):
            args=[r[x] for x in re.search(r'\{(.*?)\}',op).group(1).replace(',','').split()]
            name=re.search(r'->([^ (]+)\(',op).group(1)
            if name=='get':result=args[0].get('value')
            elif name=='set':
                if len(args)==2:
                    if 'ThreadLocal;' in op:args[0]['value']=args[1]
                    else:args[0].update({k:args[1][k] for k in ('left','top','right','bottom')})
                else:args[0].update(dict(zip(('left','top','right','bottom'),args[1:])))
            elif name=='equals':result=all(args[0][k]==args[1][k] for k in ('left','top','right','bottom'))
            elif name in ('getRootView','getDrawable','getResources','getDisplayMetrics','getLeft','getRight','getCallback','getBackground','getTag'):
                result=args[0].get(name)
            elif name=='progress':result=args[0]['progress']
            elif name=='invalidateSelf':args[0]['invalidations']+=1
            else:raise AssertionError(op)
        elif ins.startswith('return'):return None if ins=='return-void' else r[t[1]]
        else:raise AssertionError(op)
    raise AssertionError('did not terminate')

def verify(root):
    F='Le/e/a/PageGlass257$Frame;'
    C='Le/e/a/InfoSplitLayout265$Chevron;'
    S='Le/e/a/InfoSplitGlass265$State;'
    frame=(root/'PageGlass257$Frame.smali').read_text()
    buffers=body(frame,'buffers(I)[[I')
    storage={}; g={F+'->scratch:Ljava/lang/ThreadLocal;':storage}
    a=run(buffers,[7000],g)
    assert len(a)==2 and a[0] is not a[1] and len(a[0])==len(a[1])==7000
    assert run(buffers,[4000],g) is a
    z=run(buffers,[12544],g);assert z is not a and run(buffers,[12544],g) is z
    q=run(buffers,[12545],g);assert q is not z and storage['value'] is z
    assert run(buffers,[4000],g) is z
    independent=run(buffers,[4000],{F+'->scratch:Ljava/lang/ThreadLocal;':{}})
    assert independent is not z
    matches=body(frame,'matchesRoot(Landroid/view/View;)Z')
    r1,r2={},{}; f={'root':{'value':r1}}
    assert run(matches,[f,{'getRootView':r1}],{})==1
    assert run(matches,[f,{'getRootView':r2}],{})==0
    assert run(matches,[f,None],{})==0
    assert run(matches,[{'root':{'value':None}},{'getRootView':r1}],{})==0
    assert run(matches,[{'root':None},{'getRootView':r1}],{})==0
    glass=(root/'PageGlass257.smali').read_text()
    assert '->matchesRoot(' in body(glass,'frame(Landroid/view/View;Landroid/view/View;JZ)Le/e/a/PageGlass257$Frame;')
    assert '->root:Ljava/lang/ref/WeakReference;' in glass
    assert '->matchesRoot(' in body(glass,'band(Landroid/view/View;Landroid/graphics/Canvas;Landroid/graphics/RectF;FI)V')
    assert '->matchesRoot(' in body(glass,'staticTree(Landroid/view/View;Landroid/graphics/Canvas;I[I)V')
    assert '->matchesRoot(' in body(frame,'onPixelCopyFinished(I)V')
    assert '->matchesRoot(' in body(frame,'signal()V') and 'isShown()Z' in body(frame,'signal()V')
    b=body(frame,'blurred(I)Landroid/graphics/Bitmap;')
    assert b.index('->buffers(')<b.index('->getPixels(')<b.index('->blur(')<b.index('->createBitmap(')
    # Real shape cache keys: bounds, both controls' horizontal geometry,
    # display density and animated progress; no shape rebuild on unchanged draw.
    ribbon=(root/'InfoSplitGlass265$Ribbon.smali').read_text()
    dirty=body(ribbon,'shapeDirty(Landroid/graphics/Rect;)Z')
    rect=lambda l=0,t=0,r=0,b=0:dict(left=l,top=t,right=r,bottom=b)
    dr={'type':C,'progress':0.0}
    den={'density':2.0}
    view={'type':'Landroid/widget/ImageButton;','getDrawable':dr,'getLeft':90,'getRight':120}
    state={'l':{'getLeft':0,'getRight':90},'r':view,
           'box':{'getResources':{'getDisplayMetrics':den}},'shapeBounds':rect(),
           'shapeEdges':rect(),'shapeDensity':0.0,'shapeProgress':0.0}
    bounds=rect(0,0,120,40)
    assert run(dirty,[state,bounds],{})==1
    assert run(dirty,[state,bounds],{})==0
    for progress in (0.25,1.0,0.4,0.0):
        dr['progress']=progress
        assert run(dirty,[state,bounds],{})==1 and state['shapeProgress']==progress
        assert run(dirty,[state,bounds],{})==0
    den['density']=3.0;assert run(dirty,[state,bounds],{})==1
    state['l']['getLeft']=30;assert run(dirty,[state,bounds],{})==1
    view['getRight']=95;assert run(dirty,[state,bounds],{})==1
    bounds['bottom']=60;assert run(dirty,[state,bounds],{})==1
    view['getDrawable']={'type':'other'};assert state['shapeProgress']==0
    assert run(dirty,[state,bounds],{})==0
    draw=body(ribbon,'draw(Landroid/graphics/Canvas;)V')
    assert draw.index('->shapeDirty(')<draw.index('->reset()V')<draw.index('->isEmpty()Z',draw.index('->reset()V'))
    part=body(ribbon,'part(FFZFF)V')
    assert '->shapeProgress:F' in part and '5.0f' in part and '->min(FF)F' in part
    chevron=(root/'InfoSplitLayout265$Chevron.smali').read_text()
    for sig in ('move(FZ)V','jumpToCurrentState()V','onAnimationUpdate(Landroid/animation/ValueAnimator;)V'):
        assert '->invalidateRibbon()V' in body(chevron,sig)
    invalidate=body(chevron,'invalidateRibbon()V')
    face={'invalidations':0};box={'getBackground':face}
    right={'type':'Landroid/view/View;'}
    right['getTag']={'type':S,'right':right,'box':box,'face':face}
    own={'getCallback':right}
    run(invalidate,[own],{});assert face['invalidations']==1
    box['getBackground']={};run(invalidate,[own],{});assert face['invalidations']==1
    right['getTag']['right']={};box['getBackground']=face
    run(invalidate,[own],{});assert face['invalidations']==1
    print('PASS: bounded scratch reuse, capture-root identity, shape cache keys/reversal, and owned-ribbon invalidation')
if __name__=='__main__':
    import sys
    verify(Path(sys.argv[1]))
