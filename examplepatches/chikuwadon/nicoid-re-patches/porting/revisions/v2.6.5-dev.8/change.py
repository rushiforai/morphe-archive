"""Native focus ring in the existing split segment ripple, no new widget or API gate."""
OWNED={'InfoSplitGlass265','InfoActions262','PatchVersion237'}

def once(s,a,b):
    if s.count(a)!=1:raise ValueError('anchor mismatch: '+a)
    return s.replace(a,b,1)

def change(root):
    def edit(n,fn):
        p=root/(n+'.smali');p.write_text(fn(p.read_text()))
    def action(s):
        old='.method static ripple(Le/e/a/InfoSplitGlass265$State;Landroid/view/View;ZZ)Landroid/graphics/drawable/RippleDrawable;\n    .registers 4'
        new=old.replace('.registers 4','.registers 6')
        s=once(s,old,new)
        return once(s,'    invoke-static {p1, p2, p3}, Le/e/a/InfoSplitGlass265;->segmentRipple(Landroid/view/View;ZZ)Landroid/graphics/drawable/RippleDrawable;', '''    iget-object v0, p0, Le/e/a/InfoSplitGlass265$State;->left:Landroid/widget/Button;

    invoke-virtual {v0}, Landroid/widget/Button;->getTextColors()Landroid/content/res/ColorStateList;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    move-result v0

    invoke-static {p1, p2, p3, v0}, Le/e/a/InfoSplitGlass265;->segmentRipple(Landroid/view/View;ZZI)Landroid/graphics/drawable/RippleDrawable;''')
    def surface(s):
        old='.method static segmentRipple(Landroid/view/View;ZZ)Landroid/graphics/drawable/RippleDrawable;\n    .registers 9'
        new=old.replace('View;ZZ)','View;ZZI)').replace('.registers 9','.registers 12')
        s=once(s,old,new)
        start=s.index(new);end=s.index('.end method',start)
        b=s[start:end]
        b=once(b,'    .line 57\n    new-instance v0, Landroid/graphics/drawable/GradientDrawable;', '''    # Stroke width is calculated once per drawable, not in draw().
    const/high16 v6, 0x40000000    # 2.0f

    invoke-static {p0, v6}, Le/e/a/InfoSplitGlass265;->dp(Landroid/view/View;F)I

    move-result v6

    const/4 v7, 0x1

    invoke-static {v6, v7}, Ljava/lang/Math;->max(II)I

    move-result v6

    .line 57
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;''')
        b=once(b,'    .line 61\n    new-instance p0, Landroid/graphics/drawable/RippleDrawable;', '''    # Content is transparent except for an enabled, focused segment.
    # Share the same physical (RTL-aware) radii values as the existing mask.
    new-instance v7, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v7}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    const/4 v1, 0x0

    invoke-virtual {v7, v1}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    invoke-virtual {v7, p2}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadii([F)V

    const/4 v2, 0x2

    new-array v2, v2, [[I

    const v3, 0x101009e

    const v4, 0x101009c

    filled-new-array {v3, v4}, [I

    move-result-object v3

    aput-object v3, v2, v1

    new-array v3, v1, [I

    const/4 v4, 0x1

    aput-object v3, v2, v4

    filled-new-array {p3, v1}, [I

    move-result-object v3

    new-instance v4, Landroid/content/res/ColorStateList;

    invoke-direct {v4, v2, v3}, Landroid/content/res/ColorStateList;-><init>([[I[I)V

    invoke-virtual {v7, v6, v4}, Landroid/graphics/drawable/GradientDrawable;->setStroke(ILandroid/content/res/ColorStateList;)V

    .line 61
    new-instance p0, Landroid/graphics/drawable/RippleDrawable;''')
        b=once(b,'    const/4 p2, 0x0\n\n    invoke-direct {p0, p1, p2, v0}, Landroid/graphics/drawable/RippleDrawable;', '    invoke-direct {p0, p1, v7, v0}, Landroid/graphics/drawable/RippleDrawable;')
        return s[:start]+b+s[end:]
    edit('InfoActions262',action)
    edit('InfoSplitGlass265',surface)
    edit('PatchVersion237',lambda s:once(s,'"2.6.5-dev.7"','"2.6.5-dev.8"'))
