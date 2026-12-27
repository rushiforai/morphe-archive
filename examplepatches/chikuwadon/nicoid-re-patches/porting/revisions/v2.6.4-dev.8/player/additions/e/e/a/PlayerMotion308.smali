.class final Le/e/a/PlayerMotion308;
.super Landroid/animation/ValueAnimator;
.source "PlayerMotion308.java"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field private from:F

.field private goal:F

.field private path:Landroid/graphics/Path;

.field private target:Landroid/graphics/drawable/Drawable;

.field value:F


# direct methods
.method constructor <init>(Landroid/graphics/drawable/Drawable;F)V
    .registers 3

    .line 16
    invoke-direct {p0}, Landroid/animation/ValueAnimator;-><init>()V

    .line 17
    iput-object p1, p0, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;

    iput p2, p0, Le/e/a/PlayerMotion308;->value:F

    iput p2, p0, Le/e/a/PlayerMotion308;->goal:F

    iput p2, p0, Le/e/a/PlayerMotion308;->from:F

    .line 18
    const/4 p1, 0x2

    new-array p1, p1, [F

    fill-array-data p1, :array_24

    invoke-virtual {p0, p1}, Le/e/a/PlayerMotion308;->setFloatValues([F)V

    .line 19
    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastEffects()Landroid/view/animation/Interpolator;

    move-result-object p1

    invoke-virtual {p0, p1}, Le/e/a/PlayerMotion308;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 20
    const-wide/16 p1, 0xb9

    invoke-virtual {p0, p1, p2}, Le/e/a/PlayerMotion308;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 21
    invoke-virtual {p0, p0}, Le/e/a/PlayerMotion308;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 22
    return-void

    :array_24
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method static bind(Landroid/view/View;Landroid/graphics/drawable/Drawable;Le/e/a/PlayerIcons$Icon;)V
    .registers 8

    .line 49
    iget-object v0, p2, Le/e/a/PlayerIcons$Icon;->name:Ljava/lang/String;

    invoke-static {v0}, Le/e/a/PlayerMotion308;->glyph(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_9

    return-void

    .line 50
    :cond_9
    instance-of v0, p1, Landroid/graphics/drawable/LayerDrawable;

    const/4 v1, 0x0

    if-eqz v0, :cond_1d

    .line 51
    check-cast p1, Landroid/graphics/drawable/LayerDrawable;

    .line 52
    invoke-virtual {p1}, Landroid/graphics/drawable/LayerDrawable;->getNumberOfLayers()I

    move-result v0

    if-nez v0, :cond_18

    move-object p1, v1

    goto :goto_1d

    :cond_18
    const/4 v0, 0x0

    invoke-virtual {p1, v0}, Landroid/graphics/drawable/LayerDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    move-result-object p1

    .line 54
    :cond_1d
    :goto_1d
    instance-of v0, p1, Le/e/a/PlayerIcons$Icon;

    if-nez v0, :cond_22

    return-void

    .line 55
    :cond_22
    check-cast p1, Le/e/a/PlayerIcons$Icon;

    .line 56
    iget-object v0, p1, Le/e/a/PlayerIcons$Icon;->name:Ljava/lang/String;

    invoke-static {v0}, Le/e/a/PlayerMotion308;->glyph(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_2d

    return-void

    .line 57
    :cond_2d
    iget-object v0, p1, Le/e/a/PlayerIcons$Icon;->name:Ljava/lang/String;

    const-string v2, "pause"

    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    int-to-float v0, v0

    iget-object v3, p2, Le/e/a/PlayerIcons$Icon;->name:Ljava/lang/String;

    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    int-to-float v2, v2

    .line 58
    iget-object v3, p1, Le/e/a/PlayerIcons$Icon;->motion308:Le/e/a/PlayerMotion308;

    .line 59
    if-nez v3, :cond_46

    cmpl-float v4, v0, v2

    if-nez v4, :cond_46

    return-void

    .line 60
    :cond_46
    if-eqz v3, :cond_4e

    iput-object v1, p1, Le/e/a/PlayerIcons$Icon;->motion308:Le/e/a/PlayerMotion308;

    iput-object p2, v3, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;

    iput-object v3, p2, Le/e/a/PlayerIcons$Icon;->motion308:Le/e/a/PlayerMotion308;

    .line 61
    :cond_4e
    invoke-static {p0}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z

    move-result p0

    if-nez p0, :cond_5a

    .line 62
    if-eqz v3, :cond_59

    invoke-virtual {v3, v2}, Le/e/a/PlayerMotion308;->settle(F)V

    .line 63
    :cond_59
    return-void

    .line 65
    :cond_5a
    if-nez v3, :cond_63

    new-instance v3, Le/e/a/PlayerMotion308;

    invoke-direct {v3, p2, v0}, Le/e/a/PlayerMotion308;-><init>(Landroid/graphics/drawable/Drawable;F)V

    iput-object v3, p2, Le/e/a/PlayerIcons$Icon;->motion308:Le/e/a/PlayerMotion308;

    .line 66
    :cond_63
    const/4 p0, 0x1

    invoke-virtual {v3, v2, p0}, Le/e/a/PlayerMotion308;->to(FZ)V

    .line 67
    return-void
.end method

.method static glyph(Ljava/lang/String;)Z
    .registers 2

    .line 46
    const-string v0, "play"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_12

    const-string v0, "pause"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-nez p0, :cond_12

    const/4 p0, 0x0

    return p0

    :cond_12
    const/4 p0, 0x1

    return p0
.end method

.method static mix(FFF)F
    .registers 3

    .line 23
    sub-float/2addr p1, p0

    mul-float p1, p1, p2

    add-float/2addr p0, p1

    return p0
.end method


# virtual methods
.method glyphFrame(Landroid/graphics/Canvas;Landroid/graphics/Paint;II)Z
    .registers 21

    .line 70
    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move/from16 v3, p4

    iget v4, v0, Le/e/a/PlayerMotion308;->value:F

    .line 71
    iget v5, v0, Le/e/a/PlayerMotion308;->goal:F

    cmpl-float v5, v4, v5

    if-nez v5, :cond_12

    const/4 v1, 0x0

    return v1

    .line 72
    :cond_12
    iget-object v5, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    if-nez v5, :cond_1d

    new-instance v5, Landroid/graphics/Path;

    invoke-direct {v5}, Landroid/graphics/Path;-><init>()V

    iput-object v5, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    .line 73
    :cond_1d
    iget-object v5, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v5}, Landroid/graphics/Path;->rewind()V

    .line 74
    const/high16 v5, 0x40400000    # 3.0f

    mul-float v6, v4, v5

    const/high16 v7, 0x41500000    # 13.0f

    sub-float v6, v7, v6

    const/high16 v8, 0x40900000    # 4.5f

    mul-float v8, v8, v4

    const/high16 v9, 0x40f00000    # 7.5f

    sub-float/2addr v9, v8

    .line 75
    iget-object v8, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    const/high16 v10, 0x40c00000    # 6.0f

    invoke-virtual {v8, v10, v5}, Landroid/graphics/Path;->moveTo(FF)V

    iget-object v8, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v8, v6, v9}, Landroid/graphics/Path;->lineTo(FF)V

    iget-object v8, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    const/high16 v11, 0x41c00000    # 24.0f

    sub-float/2addr v11, v9

    invoke-virtual {v8, v6, v11}, Landroid/graphics/Path;->lineTo(FF)V

    iget-object v6, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    const/high16 v8, 0x41a80000    # 21.0f

    invoke-virtual {v6, v10, v8}, Landroid/graphics/Path;->lineTo(FF)V

    iget-object v6, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v6}, Landroid/graphics/Path;->close()V

    .line 76
    add-float/2addr v7, v4

    .line 77
    iget-object v6, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v6, v7, v9}, Landroid/graphics/Path;->moveTo(FF)V

    iget-object v6, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    const/high16 v9, 0x40000000    # 2.0f

    mul-float v9, v9, v4

    const/high16 v12, 0x41a00000    # 20.0f

    sub-float v9, v12, v9

    const/high16 v13, 0x41100000    # 9.0f

    mul-float v13, v13, v4

    const/high16 v14, 0x41400000    # 12.0f

    sub-float v15, v14, v13

    invoke-virtual {v6, v9, v15}, Landroid/graphics/Path;->lineTo(FF)V

    iget-object v6, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    add-float/2addr v13, v14

    invoke-virtual {v6, v9, v13}, Landroid/graphics/Path;->lineTo(FF)V

    .line 78
    iget-object v6, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v6, v7, v11}, Landroid/graphics/Path;->lineTo(FF)V

    iget-object v6, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v6}, Landroid/graphics/Path;->close()V

    .line 79
    const/4 v6, 0x0

    cmpl-float v4, v4, v6

    if-nez v4, :cond_9a

    iget-object v4, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v4}, Landroid/graphics/Path;->rewind()V

    iget-object v4, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v4, v10, v5}, Landroid/graphics/Path;->moveTo(FF)V

    iget-object v4, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v4, v12, v14}, Landroid/graphics/Path;->lineTo(FF)V

    iget-object v4, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v4, v10, v8}, Landroid/graphics/Path;->lineTo(FF)V

    iget-object v4, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v4}, Landroid/graphics/Path;->close()V

    .line 80
    :cond_9a
    sget-object v4, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    invoke-virtual {v2, v4}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    const v4, 0x3ed70a3d    # 0.42f

    invoke-virtual {v2, v4}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    const/high16 v4, -0x56000000

    invoke-virtual {v2, v4}, Landroid/graphics/Paint;->setColor(I)V

    .line 81
    mul-int/lit16 v4, v3, 0xaa

    add-int/lit8 v4, v4, 0x7f

    div-int/lit16 v4, v4, 0xff

    invoke-virtual {v2, v4}, Landroid/graphics/Paint;->setAlpha(I)V

    iget-object v4, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v1, v4, v2}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 82
    invoke-virtual/range {p2 .. p3}, Landroid/graphics/Paint;->setColor(I)V

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setAlpha(I)V

    sget-object v3, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    iget-object v3, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    invoke-virtual {v1, v3, v2}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 83
    const/4 v1, 0x1

    return v1
.end method

.method public onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .registers 4

    .line 37
    iget-object v0, p0, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;

    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getCallback()Landroid/graphics/drawable/Drawable$Callback;

    move-result-object v0

    .line 39
    instance-of v1, v0, Landroid/graphics/drawable/Drawable;

    if-eqz v1, :cond_10

    check-cast v0, Landroid/graphics/drawable/Drawable;

    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getCallback()Landroid/graphics/drawable/Drawable$Callback;

    move-result-object v0

    .line 40
    :cond_10
    instance-of v1, v0, Landroid/view/View;

    if-eqz v1, :cond_38

    iget-object v1, p0, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;

    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable;->isVisible()Z

    move-result v1

    if-eqz v1, :cond_38

    check-cast v0, Landroid/view/View;

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->enabled(Landroid/view/View;)Z

    move-result v0

    if-eqz v0, :cond_38

    .line 43
    iget v0, p0, Le/e/a/PlayerMotion308;->from:F

    iget v1, p0, Le/e/a/PlayerMotion308;->goal:F

    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    move-result p1

    invoke-static {v0, v1, p1}, Le/e/a/PlayerMotion308;->mix(FFF)F

    move-result p1

    iput p1, p0, Le/e/a/PlayerMotion308;->value:F

    .line 44
    iget-object p1, p0, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;

    invoke-virtual {p1}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V

    .line 45
    return-void

    .line 41
    :cond_38
    iget p1, p0, Le/e/a/PlayerMotion308;->goal:F

    invoke-virtual {p0, p1}, Le/e/a/PlayerMotion308;->settle(F)V

    return-void
.end method

.method settle(F)V
    .registers 3

    .line 25
    invoke-virtual {p0}, Le/e/a/PlayerMotion308;->isStarted()Z

    move-result v0

    if-eqz v0, :cond_9

    invoke-virtual {p0}, Le/e/a/PlayerMotion308;->cancel()V

    .line 26
    :cond_9
    iput p1, p0, Le/e/a/PlayerMotion308;->value:F

    iput p1, p0, Le/e/a/PlayerMotion308;->goal:F

    iput p1, p0, Le/e/a/PlayerMotion308;->from:F

    .line 27
    iget-object p1, p0, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;

    invoke-virtual {p1}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V

    .line 28
    return-void
.end method

.method to(FZ)V
    .registers 3

    .line 30
    if-nez p2, :cond_6

    invoke-virtual {p0, p1}, Le/e/a/PlayerMotion308;->settle(F)V

    return-void

    .line 31
    :cond_6
    iget p2, p0, Le/e/a/PlayerMotion308;->goal:F

    cmpl-float p2, p1, p2

    if-nez p2, :cond_d

    return-void

    .line 32
    :cond_d
    invoke-virtual {p0}, Le/e/a/PlayerMotion308;->isStarted()Z

    move-result p2

    if-eqz p2, :cond_16

    invoke-virtual {p0}, Le/e/a/PlayerMotion308;->cancel()V

    .line 33
    :cond_16
    iget p2, p0, Le/e/a/PlayerMotion308;->value:F

    iput p2, p0, Le/e/a/PlayerMotion308;->from:F

    iput p1, p0, Le/e/a/PlayerMotion308;->goal:F

    .line 34
    iget p1, p0, Le/e/a/PlayerMotion308;->from:F

    iget p2, p0, Le/e/a/PlayerMotion308;->goal:F

    cmpl-float p1, p1, p2

    if-eqz p1, :cond_27

    invoke-virtual {p0}, Le/e/a/PlayerMotion308;->start()V

    .line 35
    :cond_27
    return-void
.end method
