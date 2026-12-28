"""Bounded changes to the actual dev.4 helper definitions."""
from pathlib import Path
import re

OWNED = {'PageGlass257','PageGlass257$Frame','InfoSplitLayout265$Chevron','InfoSplitGlass265$Ribbon','PatchVersion237'}

def once(s,a,b):
    if s.count(a)!=1: raise ValueError('anchor mismatch: '+a)
    return s.replace(a,b,1)

def method(s,name,fn):
    m=re.search(r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\n.*?^\.end method$',s)
    if not m: raise ValueError('method anchor '+name)
    return s[:m.start()]+fn(m.group())+s[m.end():]

F='Le/e/a/PageGlass257$Frame;'
C='Le/e/a/InfoSplitLayout265$Chevron;'
R='Le/e/a/InfoSplitGlass265$Ribbon;'
S='Le/e/a/InfoSplitGlass265$State;'

def change(root):
    p=root/'PageGlass257$Frame.smali';s=p.read_text()
    s=once(s,'.field at:J','.field private static final scratch:Ljava/lang/ThreadLocal;\n\n.field root:Ljava/lang/ref/WeakReference;\n\n.field at:J')
    s=method(s,'blurred(I)Landroid/graphics/Bitmap;',lambda b:once(b,
        '    new-array v2, v0, [I\n\n    new-array v0, v0, [I',
        f'''    invoke-static {{v0}}, {F}->buffers(I)[[I
    move-result-object v0
    const/4 v1, 0x0
    aget-object v2, v0, v1
    const/4 v1, 0x1
    aget-object v0, v0, v1'''))
    s=method(s,'onPixelCopyFinished(I)V',lambda b:once(b,'    if-nez p1, :cond_2b',
        f'''    if-nez p1, :cond_2b
    invoke-virtual {{p0, v0}}, {F}->matchesRoot(Landroid/view/View;)Z
    move-result p1
    if-eqz p1, :cond_2b'''))
    s=method(s,'signal()V',lambda b:once(b,'    invoke-virtual {v1}, Landroid/view/View;->invalidate()V',
        f'''    invoke-virtual {{v1}}, Landroid/view/View;->isShown()Z
    move-result v2
    if-eqz v2, :cond_6
    invoke-virtual {{p0, v1}}, {F}->matchesRoot(Landroid/view/View;)Z
    move-result v2
    if-eqz v2, :cond_6
    invoke-virtual {{v1}}, Landroid/view/View;->invalidate()V'''))
    s+=f'''
.method static constructor <clinit>()V
    .registers 1
    new-instance v0, Ljava/lang/ThreadLocal;
    invoke-direct {{v0}}, Ljava/lang/ThreadLocal;-><init>()V
    sput-object v0, {F}->scratch:Ljava/lang/ThreadLocal;
    return-void
.end method

.method private static buffers(I)[[I
    .registers 5
    sget-object v0, {F}->scratch:Ljava/lang/ThreadLocal;
    invoke-virtual {{v0}}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, [[I
    if-eqz v1, :allocate
    const/4 v2, 0x0
    aget-object v2, v1, v2
    array-length v2, v2
    if-lt v2, p0, :allocate
    return-object v1
    :allocate
    new-array v1, p0, [I
    new-array v2, p0, [I
    filled-new-array {{v1, v2}}, [[I
    move-result-object v1
    const/16 v3, 0x3100
    if-gt p0, v3, :done
    invoke-virtual {{v0, v1}}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V
    :done
    return-object v1
.end method

.method matchesRoot(Landroid/view/View;)Z
    .registers 4
    if-eqz p1, :no
    iget-object v0, p0, {F}->root:Ljava/lang/ref/WeakReference;
    if-eqz v0, :no
    invoke-virtual {{v0}}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    if-eqz v0, :no
    invoke-virtual {{p1}}, Landroid/view/View;->getRootView()Landroid/view/View;
    move-result-object v1
    if-ne v0, v1, :no
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
.end method
'''
    p.write_text(s)

    p=root/'PageGlass257.smali';s=p.read_text()
    def frame(b):
        b=once(b,'    if-eqz v2, :cond_4f',
            f'''    if-eqz v2, :cond_4f
    invoke-virtual {{v2, p0}}, {F}->matchesRoot(Landroid/view/View;)Z
    move-result v3
    if-eqz v3, :cond_4f''')
        return once(b,f'    iput-object v4, v3, {F}->source:Ljava/lang/ref/WeakReference;',
            f'''    iput-object v4, v3, {F}->source:Ljava/lang/ref/WeakReference;
    invoke-virtual {{p0}}, Landroid/view/View;->getRootView()Landroid/view/View;
    move-result-object v4
    new-instance v5, Ljava/lang/ref/WeakReference;
    invoke-direct {{v5, v4}}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
    iput-object v5, v3, {F}->root:Ljava/lang/ref/WeakReference;''')
    s=method(s,'frame(Landroid/view/View;Landroid/view/View;JZ)Le/e/a/PageGlass257$Frame;',frame)
    s=method(s,'band(Landroid/view/View;Landroid/graphics/Canvas;Landroid/graphics/RectF;FI)V',lambda b:once(b,
        '    invoke-static {v0}, Le/e/a/PageGlass257;->allowed(Landroid/view/View;)Z',
        f'''    invoke-virtual {{v7, v0}}, {F}->matchesRoot(Landroid/view/View;)Z
    move-result v8
    if-nez v8, :captured_root_ok
    invoke-virtual {{v5}}, Le/e/a/PageGlass257$Band;->releaseBand()V
    const-wide/16 v9, 0x0
    iput-wide v9, v5, Le/e/a/PageGlass257$Band;->lastDraw:J
    return-void
    :captured_root_ok
    invoke-static {{v0}}, Le/e/a/PageGlass257;->allowed(Landroid/view/View;)Z'''))
    s=method(s,'staticTree(Landroid/view/View;Landroid/graphics/Canvas;I[I)V',lambda b:once(b,
        '    invoke-static {v3}, Le/e/a/PageGlass257;->allowed(Landroid/view/View;)Z',
        f'''    invoke-virtual {{v5, v3}}, {F}->matchesRoot(Landroid/view/View;)Z
    move-result v6
    if-eqz v6, :cond_e5
    invoke-static {{v3}}, Le/e/a/PageGlass257;->allowed(Landroid/view/View;)Z'''))
    p.write_text(s)

    p=root/'InfoSplitLayout265$Chevron.smali';s=p.read_text()
    # All existing invalidation paths (including immediate/reduced-motion and
    # cancellation) also invalidate the *owned* ribbon, without starting another animator.
    count=s.count(f'    invoke-virtual {{p0}}, {C}->invalidateSelf()V')
    if count!=5: raise ValueError(f'chevron invalidate anchor count {count}')
    # Restrict to movement, not unrelated alpha/color operations.
    for sig in ('move(FZ)V','jumpToCurrentState()V','onAnimationUpdate(Landroid/animation/ValueAnimator;)V'):
        s=method(s,sig,lambda b:once(b,f'    invoke-virtual {{p0}}, {C}->invalidateSelf()V',
             f'    invoke-virtual {{p0}}, {C}->invalidateSelf()V\n    invoke-direct {{p0}}, {C}->invalidateRibbon()V'))
    s+=f'''
.method progress()F
    .registers 3
    iget v0, p0, {C}->open:F
    const/4 v1, 0x0
    invoke-static {{v0, v1}}, Ljava/lang/Math;->max(FF)F
    move-result v0
    const/high16 v1, 0x3f800000
    invoke-static {{v0, v1}}, Ljava/lang/Math;->min(FF)F
    move-result v0
    return v0
.end method

.method private invalidateRibbon()V
    .registers 4
    invoke-virtual {{p0}}, {C}->getCallback()Landroid/graphics/drawable/Drawable$Callback;
    move-result-object v0
    instance-of v1, v0, Landroid/view/View;
    if-eqz v1, :done
    check-cast v0, Landroid/view/View;
    const v1, 0x7e025793
    invoke-virtual {{v0, v1}}, Landroid/view/View;->getTag(I)Ljava/lang/Object;
    move-result-object v1
    instance-of v2, v1, {S}
    if-eqz v2, :done
    check-cast v1, {S}
    iget-object v2, v1, {S}->right:Landroid/view/View;
    if-ne v0, v2, :done
    iget-object v0, v1, {S}->box:Landroid/view/ViewGroup;
    iget-object v1, v1, {S}->face:{R}
    invoke-virtual {{v0}}, Landroid/view/ViewGroup;->getBackground()Landroid/graphics/drawable/Drawable;
    move-result-object v2
    if-ne v1, v2, :done
    invoke-virtual {{v1}}, {R}->invalidateSelf()V
    :done
    return-void
.end method
'''
    p.write_text(s)
    p=root/'InfoSplitGlass265$Ribbon.smali';s=p.read_text()
    s=once(s,'.field edge:I','.field edge:I\n\n.field private final shapeBounds:Landroid/graphics/Rect;\n\n.field private final shapeEdges:Landroid/graphics/Rect;\n\n.field private shapeDensity:F\n\n.field private shapeProgress:F')
    s=method(s,'<init>(Landroid/view/ViewGroup;Landroid/view/View;Landroid/view/View;)V',lambda b:once(b,'    return-void',
        f'''    new-instance v0, Landroid/graphics/Rect;
    invoke-direct {{v0}}, Landroid/graphics/Rect;-><init>()V
    iput-object v0, p0, {R}->shapeBounds:Landroid/graphics/Rect;
    new-instance v0, Landroid/graphics/Rect;
    invoke-direct {{v0}}, Landroid/graphics/Rect;-><init>()V
    iput-object v0, p0, {R}->shapeEdges:Landroid/graphics/Rect;
    return-void'''))
    def draw(b):
        b=once(b,'    :cond_f\n    iget-object v2, v1, '+R+'->shape:Landroid/graphics/Path;',
               f'''    :cond_f
    const/4 v8, 0x1
    invoke-direct {{v1, v0}}, {R}->shapeDirty(Landroid/graphics/Rect;)Z
    move-result v2
    if-eqz v2, :shape_ready
    iget-object v2, v1, {R}->shape:Landroid/graphics/Path;''')
        return once(b,'    iget-object v2, v1, '+R+'->shape:Landroid/graphics/Path;\n\n    invoke-virtual {v2}, Landroid/graphics/Path;->isEmpty()Z',
            '    :shape_ready\n    iget-object v2, v1, '+R+'->shape:Landroid/graphics/Path;\n\n    invoke-virtual {v2}, Landroid/graphics/Path;->isEmpty()Z')
    s=method(s,'draw(Landroid/graphics/Canvas;)V',draw)
    # Both join corners change 5dp -> 10dp, clamped by half-height, using
    # the same progress as the disclosure glyph. No animation or layout of its own.
    s=method(s,'part(FFZFF)V',lambda b:once(b,'    const/high16 p4, 0x40a00000    # 5.0f',
        f'''    const/high16 p4, 0x40a00000    # 5.0f
    iget v0, p0, {R}->shapeProgress:F
    mul-float v0, v0, p4
    add-float/2addr p4, v0'''))
    s+=f'''
.method private shapeDirty(Landroid/graphics/Rect;)Z
    .registers 12
    iget-object v0, p0, {R}->r:Landroid/view/View;
    const/4 v1, 0x0
    instance-of v2, v0, Landroid/widget/ImageButton;
    if-eqz v2, :progress_done
    check-cast v0, Landroid/widget/ImageButton;
    invoke-virtual {{v0}}, Landroid/widget/ImageButton;->getDrawable()Landroid/graphics/drawable/Drawable;
    move-result-object v0
    instance-of v2, v0, {C}
    if-eqz v2, :progress_done
    check-cast v0, {C}
    invoke-virtual {{v0}}, {C}->progress()F
    move-result v1
    :progress_done
    iget-object v0, p0, {R}->box:Landroid/view/ViewGroup;
    invoke-virtual {{v0}}, Landroid/view/ViewGroup;->getResources()Landroid/content/res/Resources;
    move-result-object v0
    invoke-virtual {{v0}}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
    move-result-object v0
    iget v2, v0, Landroid/util/DisplayMetrics;->density:F
    iget-object v0, p0, {R}->l:Landroid/view/View;
    invoke-virtual {{v0}}, Landroid/view/View;->getLeft()I
    move-result v3
    invoke-virtual {{v0}}, Landroid/view/View;->getRight()I
    move-result v4
    iget-object v0, p0, {R}->r:Landroid/view/View;
    invoke-virtual {{v0}}, Landroid/view/View;->getLeft()I
    move-result v5
    invoke-virtual {{v0}}, Landroid/view/View;->getRight()I
    move-result v6
    iget-object v7, p0, {R}->shapeBounds:Landroid/graphics/Rect;
    iget-object v8, p0, {R}->shapeEdges:Landroid/graphics/Rect;
    invoke-virtual {{v7, p1}}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :changed
    iget v0, v8, Landroid/graphics/Rect;->left:I
    if-ne v0, v3, :changed
    iget v0, v8, Landroid/graphics/Rect;->top:I
    if-ne v0, v4, :changed
    iget v0, v8, Landroid/graphics/Rect;->right:I
    if-ne v0, v5, :changed
    iget v0, v8, Landroid/graphics/Rect;->bottom:I
    if-ne v0, v6, :changed
    iget v0, p0, {R}->shapeDensity:F
    cmpl-float v0, v0, v2
    if-nez v0, :changed
    iget v0, p0, {R}->shapeProgress:F
    cmpl-float v0, v0, v1
    if-nez v0, :changed
    const/4 v0, 0x0
    return v0
    :changed
    invoke-virtual {{v7, p1}}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V
    invoke-virtual {{v8, v3, v4, v5, v6}}, Landroid/graphics/Rect;->set(IIII)V
    iput v2, p0, {R}->shapeDensity:F
    iput v1, p0, {R}->shapeProgress:F
    const/4 v0, 0x1
    return v0
.end method
'''
    p.write_text(s)
    p=root/'PatchVersion237.smali';p.write_text(once(p.read_text(),'const-string v0, "2.6.5-dev.4"','const-string v0, "2.6.5-dev.5"'))
