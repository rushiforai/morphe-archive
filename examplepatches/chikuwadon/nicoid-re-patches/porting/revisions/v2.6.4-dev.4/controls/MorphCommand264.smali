.class final Le/e/a/MorphCommand264;
.super Landroid/graphics/drawable/Drawable;
.source "MorphCommand264.java"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field private final accent:I

.field private alpha:I

.field private animation:Landroid/animation/ValueAnimator;

.field private final base:I

.field private focus:Z

.field private goalLayer:F

.field private goalRadius:F

.field private final ink:I

.field private layer:F

.field private final paint:Landroid/graphics/Paint;

.field private final pressed:F

.field private radius:F

.field private final rest:F

.field private startLayer:F

.field private startRadius:F

.field private final stroke:F

.field private tone:I


# direct methods
.method constructor <init>(Landroid/content/Context;II)V
    .registers 6

    .line 21
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable;-><init>()V

    .line 14
    new-instance v0, Landroid/graphics/Paint;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    .line 17
    const/16 v0, 0xff

    iput v0, p0, Le/e/a/MorphCommand264;->alpha:I

    .line 22
    iput p2, p0, Le/e/a/MorphCommand264;->base:I

    .line 23
    iget p2, p0, Le/e/a/MorphCommand264;->base:I

    if-nez p2, :cond_1a

    invoke-static {p1}, Le/e/a/PlaylistVisualD2;->surface(Landroid/content/Context;)I

    move-result p2

    goto :goto_1c

    :cond_1a
    iget p2, p0, Le/e/a/MorphCommand264;->base:I

    .line 24
    :goto_1c
    invoke-static {p2}, Le/e/a/PlaylistVisualD2;->ink(I)I

    move-result v0

    iput v0, p0, Le/e/a/MorphCommand264;->ink:I

    invoke-static {p1, p2}, Le/e/a/PlaylistVisualD2;->accent(Landroid/content/Context;I)I

    move-result p2

    iput p2, p0, Le/e/a/MorphCommand264;->accent:I

    iget p2, p0, Le/e/a/MorphCommand264;->ink:I

    iput p2, p0, Le/e/a/MorphCommand264;->tone:I

    .line 25
    invoke-static {p1, p3}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p2

    int-to-float p2, p2

    iput p2, p0, Le/e/a/MorphCommand264;->rest:F

    const/16 p2, 0x8

    invoke-static {p2, p3}, Ljava/lang/Math;->min(II)I

    move-result p2

    invoke-static {p1, p2}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p2

    int-to-float p2, p2

    iput p2, p0, Le/e/a/MorphCommand264;->pressed:F

    .line 26
    const/4 p2, 0x2

    invoke-static {p1, p2}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p1

    invoke-static {v1, p1}, Ljava/lang/Math;->max(II)I

    move-result p1

    int-to-float p1, p1

    iput p1, p0, Le/e/a/MorphCommand264;->stroke:F

    iget p1, p0, Le/e/a/MorphCommand264;->rest:F

    iput p1, p0, Le/e/a/MorphCommand264;->goalRadius:F

    iput p1, p0, Le/e/a/MorphCommand264;->radius:F

    .line 27
    return-void
.end method

.method private owner()Landroid/view/View;
    .registers 4

    .line 29
    invoke-virtual {p0}, Le/e/a/MorphCommand264;->getCallback()Landroid/graphics/drawable/Drawable$Callback;

    move-result-object v0

    .line 30
    const/4 v1, 0x0

    :goto_5
    const/16 v2, 0x8

    if-ge v1, v2, :cond_16

    instance-of v2, v0, Landroid/graphics/drawable/Drawable;

    if-eqz v2, :cond_16

    check-cast v0, Landroid/graphics/drawable/Drawable;

    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getCallback()Landroid/graphics/drawable/Drawable$Callback;

    move-result-object v0

    add-int/lit8 v1, v1, 0x1

    goto :goto_5

    .line 31
    :cond_16
    instance-of v1, v0, Landroid/view/View;

    if-eqz v1, :cond_1d

    check-cast v0, Landroid/view/View;

    goto :goto_1e

    :cond_1d
    const/4 v0, 0x0

    :goto_1e
    return-object v0
.end method

.method private snap()V
    .registers 2

    .line 69
    iget-object v0, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    if-eqz v0, :cond_11

    iget-object v0, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->isStarted()Z

    move-result v0

    if-eqz v0, :cond_11

    iget-object v0, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 70
    :cond_11
    iget v0, p0, Le/e/a/MorphCommand264;->goalRadius:F

    iput v0, p0, Le/e/a/MorphCommand264;->radius:F

    iget v0, p0, Le/e/a/MorphCommand264;->goalLayer:F

    iput v0, p0, Le/e/a/MorphCommand264;->layer:F

    invoke-virtual {p0}, Le/e/a/MorphCommand264;->invalidateSelf()V

    .line 71
    return-void
.end method


# virtual methods
.method public draw(Landroid/graphics/Canvas;)V
    .registers 23

    .line 89
    move-object/from16 v0, p0

    invoke-virtual {v0}, Le/e/a/MorphCommand264;->getBounds()Landroid/graphics/Rect;

    move-result-object v1

    .line 90
    iget v2, v0, Le/e/a/MorphCommand264;->alpha:I

    if-eqz v2, :cond_e8

    invoke-virtual {v1}, Landroid/graphics/Rect;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_e8

    .line 91
    iget v2, v0, Le/e/a/MorphCommand264;->radius:F

    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    move-result v3

    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    move-result v4

    invoke-static {v3, v4}, Ljava/lang/Math;->min(II)I

    move-result v3

    int-to-float v3, v3

    const/high16 v4, 0x3f000000    # 0.5f

    mul-float v3, v3, v4

    invoke-static {v2, v3}, Ljava/lang/Math;->min(FF)F

    move-result v10

    .line 92
    iget-object v2, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    sget-object v3, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 93
    iget v2, v0, Le/e/a/MorphCommand264;->base:I

    ushr-int/lit8 v2, v2, 0x18

    if-eqz v2, :cond_5e

    iget-object v2, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    iget v3, v0, Le/e/a/MorphCommand264;->base:I

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v2, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    iget v3, v0, Le/e/a/MorphCommand264;->base:I

    ushr-int/lit8 v3, v3, 0x18

    iget v5, v0, Le/e/a/MorphCommand264;->alpha:I

    mul-int v3, v3, v5

    div-int/lit16 v3, v3, 0xff

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setAlpha(I)V

    iget v2, v1, Landroid/graphics/Rect;->left:I

    int-to-float v6, v2

    iget v2, v1, Landroid/graphics/Rect;->top:I

    int-to-float v7, v2

    iget v2, v1, Landroid/graphics/Rect;->right:I

    int-to-float v8, v2

    iget v2, v1, Landroid/graphics/Rect;->bottom:I

    int-to-float v9, v2

    iget-object v12, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    move v11, v10

    move-object/from16 v5, p1

    invoke-virtual/range {v5 .. v12}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 94
    :cond_5e
    iget v2, v0, Le/e/a/MorphCommand264;->layer:F

    const/4 v3, 0x0

    cmpl-float v2, v2, v3

    if-lez v2, :cond_90

    iget-object v2, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    iget v5, v0, Le/e/a/MorphCommand264;->tone:I

    invoke-virtual {v2, v5}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v2, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    iget v5, v0, Le/e/a/MorphCommand264;->alpha:I

    int-to-float v5, v5

    iget v6, v0, Le/e/a/MorphCommand264;->layer:F

    mul-float v5, v5, v6

    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    move-result v5

    invoke-virtual {v2, v5}, Landroid/graphics/Paint;->setAlpha(I)V

    iget v2, v1, Landroid/graphics/Rect;->left:I

    int-to-float v6, v2

    iget v2, v1, Landroid/graphics/Rect;->top:I

    int-to-float v7, v2

    iget v2, v1, Landroid/graphics/Rect;->right:I

    int-to-float v8, v2

    iget v2, v1, Landroid/graphics/Rect;->bottom:I

    int-to-float v9, v2

    iget-object v12, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    move v11, v10

    move-object/from16 v5, p1

    invoke-virtual/range {v5 .. v12}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 95
    :cond_90
    iget-boolean v2, v0, Le/e/a/MorphCommand264;->focus:Z

    if-eqz v2, :cond_e7

    .line 96
    iget v2, v0, Le/e/a/MorphCommand264;->stroke:F

    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    move-result v5

    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    move-result v6

    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I

    move-result v5

    int-to-float v5, v5

    invoke-static {v2, v5}, Ljava/lang/Math;->min(FF)F

    move-result v2

    mul-float v4, v4, v2

    sub-float/2addr v10, v4

    invoke-static {v3, v10}, Ljava/lang/Math;->max(FF)F

    move-result v18

    .line 97
    iget-object v3, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    sget-object v5, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    iget-object v3, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    invoke-virtual {v3, v2}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    iget-object v2, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    iget v3, v0, Le/e/a/MorphCommand264;->ink:I

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v2, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    iget v3, v0, Le/e/a/MorphCommand264;->alpha:I

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 98
    iget v2, v1, Landroid/graphics/Rect;->left:I

    int-to-float v2, v2

    add-float v14, v2, v4

    iget v2, v1, Landroid/graphics/Rect;->top:I

    int-to-float v2, v2

    add-float v15, v2, v4

    iget v2, v1, Landroid/graphics/Rect;->right:I

    int-to-float v2, v2

    sub-float v16, v2, v4

    iget v1, v1, Landroid/graphics/Rect;->bottom:I

    int-to-float v1, v1

    sub-float v17, v1, v4

    iget-object v1, v0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    move/from16 v19, v18

    move-object/from16 v13, p1

    move-object/from16 v20, v1

    invoke-virtual/range {v13 .. v20}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 100
    :cond_e7
    return-void

    .line 90
    :cond_e8
    return-void
.end method

.method public getAlpha()I
    .registers 2

    .line 102
    iget v0, p0, Le/e/a/MorphCommand264;->alpha:I

    return v0
.end method

.method public getOpacity()I
    .registers 2

    .line 104
    const/4 v0, -0x3

    return v0
.end method

.method public isStateful()Z
    .registers 2

    .line 33
    const/4 v0, 0x1

    return v0
.end method

.method public jumpToCurrentState()V
    .registers 1

    .line 72
    invoke-direct {p0}, Le/e/a/MorphCommand264;->snap()V

    return-void
.end method

.method public onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .registers 6

    .line 77
    invoke-virtual {p0}, Le/e/a/MorphCommand264;->isVisible()Z

    move-result v0

    if-eqz v0, :cond_57

    invoke-direct {p0}, Le/e/a/MorphCommand264;->owner()Landroid/view/View;

    move-result-object v0

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->enabled(Landroid/view/View;)Z

    move-result v0

    if-eqz v0, :cond_57

    .line 80
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    move-result p1

    .line 81
    invoke-static {}, Le/e/a/ExpressiveMotion264;->spatial()Landroid/view/animation/Interpolator;

    move-result-object v0

    invoke-interface {v0, p1}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    move-result v0

    .line 82
    invoke-static {}, Le/e/a/ExpressiveMotion264;->effects()Landroid/view/animation/Interpolator;

    move-result-object v1

    invoke-interface {v1, p1}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    move-result p1

    .line 84
    iget v1, p0, Le/e/a/MorphCommand264;->startRadius:F

    iget v2, p0, Le/e/a/MorphCommand264;->goalRadius:F

    iget v3, p0, Le/e/a/MorphCommand264;->startRadius:F

    sub-float/2addr v2, v3

    mul-float v2, v2, v0

    add-float/2addr v1, v2

    const/4 v0, 0x0

    invoke-static {v0, v1}, Ljava/lang/Math;->max(FF)F

    move-result v1

    iput v1, p0, Le/e/a/MorphCommand264;->radius:F

    .line 85
    iget v1, p0, Le/e/a/MorphCommand264;->startLayer:F

    iget v2, p0, Le/e/a/MorphCommand264;->goalLayer:F

    iget v3, p0, Le/e/a/MorphCommand264;->startLayer:F

    sub-float/2addr v2, v3

    invoke-static {v0, p1}, Ljava/lang/Math;->max(FF)F

    move-result p1

    const/high16 v3, 0x3f800000    # 1.0f

    invoke-static {v3, p1}, Ljava/lang/Math;->min(FF)F

    move-result p1

    mul-float v2, v2, p1

    add-float/2addr v1, v2

    invoke-static {v3, v1}, Ljava/lang/Math;->min(FF)F

    move-result p1

    invoke-static {v0, p1}, Ljava/lang/Math;->max(FF)F

    move-result p1

    iput p1, p0, Le/e/a/MorphCommand264;->layer:F

    .line 86
    invoke-virtual {p0}, Le/e/a/MorphCommand264;->invalidateSelf()V

    .line 87
    return-void

    .line 78
    :cond_57
    invoke-direct {p0}, Le/e/a/MorphCommand264;->snap()V

    return-void
.end method

.method protected onStateChange([I)Z
    .registers 13

    .line 35
    nop

    .line 36
    array-length v0, p1

    const/4 v1, 0x0

    const/4 v2, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    :goto_9
    const/4 v8, 0x1

    if-lt v2, v0, :cond_d2

    .line 43
    if-eqz v3, :cond_12

    if-eqz v4, :cond_12

    const/4 p1, 0x1

    goto :goto_13

    :cond_12
    const/4 p1, 0x0

    .line 44
    :goto_13
    if-eqz v3, :cond_20

    if-eqz v5, :cond_20

    if-nez v6, :cond_20

    if-nez p1, :cond_20

    if-nez v7, :cond_20

    iget v0, p0, Le/e/a/MorphCommand264;->accent:I

    goto :goto_22

    :cond_20
    iget v0, p0, Le/e/a/MorphCommand264;->ink:I

    .line 45
    :goto_22
    if-eqz v3, :cond_2b

    if-nez v6, :cond_28

    if-eqz v5, :cond_2b

    :cond_28
    iget v2, p0, Le/e/a/MorphCommand264;->pressed:F

    goto :goto_2d

    :cond_2b
    iget v2, p0, Le/e/a/MorphCommand264;->rest:F

    .line 46
    :goto_2d
    const/4 v4, 0x0

    if-eqz v3, :cond_40

    if-nez v6, :cond_42

    if-nez p1, :cond_42

    if-eqz v7, :cond_3a

    const v5, 0x3da3d70a    # 0.08f

    goto :goto_45

    :cond_3a
    if-eqz v5, :cond_40

    const v5, 0x3e0f5c29    # 0.14f

    goto :goto_45

    :cond_40
    const/4 v5, 0x0

    goto :goto_45

    :cond_42
    const v5, 0x3df5c28f    # 0.12f

    .line 47
    :goto_45
    iget-boolean v6, p0, Le/e/a/MorphCommand264;->focus:Z

    if-ne p1, v6, :cond_5e

    cmpl-float v6, v5, v4

    if-eqz v6, :cond_51

    iget v6, p0, Le/e/a/MorphCommand264;->tone:I

    if-ne v6, v0, :cond_5e

    :cond_51
    iget v6, p0, Le/e/a/MorphCommand264;->goalRadius:F

    cmpl-float v6, v2, v6

    if-nez v6, :cond_5e

    iget v6, p0, Le/e/a/MorphCommand264;->goalLayer:F

    cmpl-float v6, v5, v6

    if-nez v6, :cond_5e

    return v1

    .line 49
    :cond_5e
    iput-boolean p1, p0, Le/e/a/MorphCommand264;->focus:Z

    .line 50
    cmpl-float p1, v5, v4

    if-lez p1, :cond_66

    iput v0, p0, Le/e/a/MorphCommand264;->tone:I

    .line 51
    :cond_66
    iget-object p1, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    if-eqz p1, :cond_77

    iget-object p1, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->isStarted()Z

    move-result p1

    if-eqz p1, :cond_77

    iget-object p1, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->cancel()V

    .line 52
    :cond_77
    iget p1, p0, Le/e/a/MorphCommand264;->radius:F

    iput p1, p0, Le/e/a/MorphCommand264;->startRadius:F

    iget p1, p0, Le/e/a/MorphCommand264;->layer:F

    iput p1, p0, Le/e/a/MorphCommand264;->startLayer:F

    iput v2, p0, Le/e/a/MorphCommand264;->goalRadius:F

    iput v5, p0, Le/e/a/MorphCommand264;->goalLayer:F

    .line 53
    if-eqz v3, :cond_cd

    invoke-virtual {p0}, Le/e/a/MorphCommand264;->isVisible()Z

    move-result p1

    if-eqz p1, :cond_cd

    invoke-direct {p0}, Le/e/a/MorphCommand264;->owner()Landroid/view/View;

    move-result-object p1

    invoke-static {p1}, Le/e/a/ExpressiveMotion264;->enabled(Landroid/view/View;)Z

    move-result p1

    if-eqz p1, :cond_cd

    .line 54
    iget p1, p0, Le/e/a/MorphCommand264;->startRadius:F

    cmpl-float p1, p1, v2

    if-nez p1, :cond_a2

    iget p1, p0, Le/e/a/MorphCommand264;->startLayer:F

    cmpl-float p1, p1, v5

    if-nez p1, :cond_a2

    goto :goto_cd

    .line 57
    :cond_a2
    iget-object p1, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    if-nez p1, :cond_c4

    .line 58
    const/4 p1, 0x2

    new-array p1, p1, [F

    fill-array-data p1, :array_fa

    invoke-static {p1}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    move-result-object p1

    iput-object p1, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    .line 59
    iget-object p1, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    const/4 v0, 0x0

    invoke-virtual {p1, v0}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 60
    iget-object p1, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    const-wide/16 v0, 0x1a4

    invoke-virtual {p1, v0, v1}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 61
    iget-object p1, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    invoke-virtual {p1, p0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 63
    :cond_c4
    iget-object p1, p0, Le/e/a/MorphCommand264;->animation:Landroid/animation/ValueAnimator;

    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->start()V

    .line 64
    invoke-virtual {p0}, Le/e/a/MorphCommand264;->invalidateSelf()V

    goto :goto_d1

    .line 55
    :cond_cd
    :goto_cd
    invoke-direct {p0}, Le/e/a/MorphCommand264;->snap()V

    .line 56
    nop

    .line 66
    :goto_d1
    return v8

    .line 36
    :cond_d2
    aget v9, p1, v2

    .line 37
    const v10, 0x101009e

    if-ne v9, v10, :cond_db

    const/4 v3, 0x1

    goto :goto_f6

    .line 38
    :cond_db
    const v10, 0x10100a7

    if-ne v9, v10, :cond_e2

    const/4 v6, 0x1

    goto :goto_f6

    .line 39
    :cond_e2
    const v10, 0x101009c

    if-ne v9, v10, :cond_e9

    const/4 v4, 0x1

    goto :goto_f6

    .line 40
    :cond_e9
    const v10, 0x1010367

    if-ne v9, v10, :cond_f0

    const/4 v7, 0x1

    goto :goto_f6

    .line 41
    :cond_f0
    const v10, 0x10100a1

    if-ne v9, v10, :cond_f6

    const/4 v5, 0x1

    .line 36
    :cond_f6
    :goto_f6
    add-int/lit8 v2, v2, 0x1

    goto/16 :goto_9

    :array_fa
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method public setAlpha(I)V
    .registers 3

    .line 101
    const/4 v0, 0x0

    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    move-result p1

    const/16 v0, 0xff

    invoke-static {v0, p1}, Ljava/lang/Math;->min(II)I

    move-result p1

    iput p1, p0, Le/e/a/MorphCommand264;->alpha:I

    invoke-virtual {p0}, Le/e/a/MorphCommand264;->invalidateSelf()V

    return-void
.end method

.method public setColorFilter(Landroid/graphics/ColorFilter;)V
    .registers 3

    .line 103
    iget-object v0, p0, Le/e/a/MorphCommand264;->paint:Landroid/graphics/Paint;

    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    invoke-virtual {p0}, Le/e/a/MorphCommand264;->invalidateSelf()V

    return-void
.end method

.method public setVisible(ZZ)Z
    .registers 3

    .line 74
    invoke-super {p0, p1, p2}, Landroid/graphics/drawable/Drawable;->setVisible(ZZ)Z

    move-result p2

    if-nez p1, :cond_9

    invoke-direct {p0}, Le/e/a/MorphCommand264;->snap()V

    :cond_9
    return p2
.end method
