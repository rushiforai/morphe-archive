.method private static groupPosition([Ljava/lang/CharSequence;I)I
    .registers 6
    const/4 v0, 3
    const/4 v1, 0
    array-length v3, p0
    :loop
    if-ge v1, v3, :end
    aget-object v2, p0, v1
    if-eqz v2, :next
    if-ge v1, p1, :after
    and-int/lit8 v0, v0, 2
    goto :next
    :after
    if-le v1, p1, :next
    and-int/lit8 v0, v0, 1
    :next
    add-int/lit8 v1, v1, 1
    goto :loop
    :end
    return v0
.end method

.method static groupChoice(Landroid/widget/TextView;[Ljava/lang/CharSequence;I)V
    .registers 12
    :try_start
    instance-of v0, p0, Lcom/google/android/material/button/MaterialButton;
    if-eqz v0, :done
    move-object v0, p0
    check-cast v0, Lcom/google/android/material/button/MaterialButton;
    invoke-virtual {v0}, Lcom/google/android/material/button/MaterialButton;->isUsingOriginalBackground()Z
    move-result v1
    if-eqz v1, :done
    invoke-virtual {v0}, Landroid/view/View;->getForeground()Landroid/graphics/drawable/Drawable;
    move-result-object v1
    if-eqz v1, :fg_ok
    instance-of v2, v1, Landroid/graphics/drawable/StateListDrawable;
    if-eqz v2, :done
    :fg_ok
    invoke-static {p1, p2}, Le/e/a/ExpressiveControl264;->groupPosition([Ljava/lang/CharSequence;I)I
    move-result v2
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
    move-result-object v3
    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
    move-result-object v3
    iget v3, v3, Landroid/util/DisplayMetrics;->density:F
    const/high16 v4, 0x41000000
    const/high16 v5, 0x41000000
    and-int/lit8 v6, v2, 1
    if-eqz v6, :top
    const/high16 v4, 0x41a00000
    :top
    and-int/lit8 v6, v2, 2
    if-eqz v6, :bottom
    const/high16 v5, 0x41a00000
    :bottom
    mul-float/2addr v4, v3
    mul-float/2addr v5, v3
    new-instance v6, Lcom/google/android/material/shape/ShapeAppearanceModel$Builder;
    invoke-direct {v6}, Lcom/google/android/material/shape/ShapeAppearanceModel$Builder;-><init>()V
    new-instance v7, Lcom/google/android/material/shape/AbsoluteCornerSize;
    invoke-direct {v7, v4}, Lcom/google/android/material/shape/AbsoluteCornerSize;-><init>(F)V
    iput-object v7, v6, Lcom/google/android/material/shape/ShapeAppearanceModel$Builder;->topLeftCornerSize:Lcom/google/android/material/shape/CornerSize;
    iput-object v7, v6, Lcom/google/android/material/shape/ShapeAppearanceModel$Builder;->topRightCornerSize:Lcom/google/android/material/shape/CornerSize;
    new-instance v8, Lcom/google/android/material/shape/AbsoluteCornerSize;
    invoke-direct {v8, v5}, Lcom/google/android/material/shape/AbsoluteCornerSize;-><init>(F)V
    iput-object v8, v6, Lcom/google/android/material/shape/ShapeAppearanceModel$Builder;->bottomLeftCornerSize:Lcom/google/android/material/shape/CornerSize;
    iput-object v8, v6, Lcom/google/android/material/shape/ShapeAppearanceModel$Builder;->bottomRightCornerSize:Lcom/google/android/material/shape/CornerSize;
    invoke-virtual {v6}, Lcom/google/android/material/shape/ShapeAppearanceModel$Builder;->build()Lcom/google/android/material/shape/ShapeAppearanceModel;
    move-result-object v6
    if-eqz v1, :no_fg
    invoke-static {p0, v4, v5}, Le/e/a/ExpressiveControl264;->groupForeground(Landroid/widget/TextView;FF)Landroid/graphics/drawable/Drawable;
    move-result-object v1
    :no_fg
    invoke-virtual {v0, v6}, Lcom/google/android/material/button/MaterialButton;->setShapeAppearanceModel(Lcom/google/android/material/shape/ShapeAppearanceModel;)V
    if-eqz v1, :done
    invoke-virtual {v0, v1}, Landroid/view/View;->setForeground(Landroid/graphics/drawable/Drawable;)V
    :done
    :try_end
    return-void
    .catch Ljava/lang/LinkageError; {:try_start .. :try_end} :handler
    .catch Ljava/lang/RuntimeException; {:try_start .. :try_end} :handler
    :handler
    move-exception v0
    return-void
.end method

.method private static groupForeground(Landroid/widget/TextView;FF)Landroid/graphics/drawable/Drawable;
    .registers 13
    const/16 v0, 8
    new-array v0, v0, [F
    const/4 v1, 0
    aput p1, v0, v1
    const/4 v1, 1
    aput p1, v0, v1
    const/4 v1, 2
    aput p1, v0, v1
    const/4 v1, 3
    aput p1, v0, v1
    const/4 v1, 4
    aput p2, v0, v1
    const/4 v1, 5
    aput p2, v0, v1
    const/4 v1, 6
    aput p2, v0, v1
    const/4 v1, 7
    aput p2, v0, v1
    new-instance v1, Landroid/graphics/drawable/GradientDrawable;
    invoke-direct {v1}, Landroid/graphics/drawable/GradientDrawable;-><init>()V
    const/4 v2, 0
    invoke-virtual {v1, v2}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V
    invoke-virtual {v1, v0}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadii([F)V
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
    move-result-object v0
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
    move-result-object v0
    iget v0, v0, Landroid/util/DisplayMetrics;->density:F
    const/high16 v3, 0x40000000
    mul-float/2addr v0, v3
    invoke-static {v0}, Ljava/lang/Math;->round(F)I
    move-result v0
    const/4 v3, 1
    invoke-static {v3, v0}, Ljava/lang/Math;->max(II)I
    move-result v0
    invoke-virtual {p0}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;
    move-result-object v3
    invoke-virtual {v3}, Landroid/content/res/ColorStateList;->getDefaultColor()I
    move-result v3
    invoke-virtual {v1, v0, v3}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V
    new-instance v0, Landroid/graphics/drawable/StateListDrawable;
    invoke-direct {v0}, Landroid/graphics/drawable/StateListDrawable;-><init>()V
    const v3, -0x101009e
    filled-new-array {v3}, [I
    move-result-object v3
    new-instance v4, Landroid/graphics/drawable/ColorDrawable;
    invoke-direct {v4, v2}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V
    invoke-virtual {v0, v3, v4}, Landroid/graphics/drawable/StateListDrawable;->addState([ILandroid/graphics/drawable/Drawable;)V
    const v3, 0x101009c
    filled-new-array {v3}, [I
    move-result-object v3
    invoke-virtual {v0, v3, v1}, Landroid/graphics/drawable/StateListDrawable;->addState([ILandroid/graphics/drawable/Drawable;)V
    new-array v3, v2, [I
    new-instance v4, Landroid/graphics/drawable/ColorDrawable;
    invoke-direct {v4, v2}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V
    invoke-virtual {v0, v3, v4}, Landroid/graphics/drawable/StateListDrawable;->addState([ILandroid/graphics/drawable/Drawable;)V
    return-object v0
.end method
