.class final Le/e/a/RefreshMotion264;
.super Ld/u/a/d;
.source "RefreshMotion264.java"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field private dragging:Z

.field private final ink:Landroid/graphics/Paint;

.field private loading:Z

.field private motion:Landroid/animation/ValueAnimator;

.field private final owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

.field private phase:F

.field private pull:F

.field private signalled:Z

.field private tried:Z


# direct methods
.method private constructor <init>(Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;)V
    .registers 4

    .line 29
    invoke-virtual {p1}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-direct {p0, v0}, Ld/u/a/d;-><init>(Landroid/content/Context;)V

    .line 24
    new-instance v0, Landroid/graphics/Paint;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    .line 30
    iput-object p1, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    .line 31
    iget-object p1, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    sget-object v0, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    invoke-virtual {p1, v0}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 32
    iget-object p1, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    sget-object v0, Landroid/graphics/Paint$Join;->ROUND:Landroid/graphics/Paint$Join;

    invoke-virtual {p1, v0}, Landroid/graphics/Paint;->setStrokeJoin(Landroid/graphics/Paint$Join;)V

    .line 33
    invoke-virtual {p0, v1}, Le/e/a/RefreshMotion264;->a(I)V

    .line 34
    return-void
.end method

.method static afterTouch(Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;)V
    .registers 2

    .line 56
    invoke-virtual {p0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->isRefreshing()Z

    move-result v0

    if-nez v0, :cond_21

    .line 57
    iget-object v0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->C:Ld/u/a/d;

    instance-of v0, v0, Le/e/a/RefreshMotion264;

    if-nez v0, :cond_d

    goto :goto_21

    .line 58
    :cond_d
    iget-object v0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->C:Ld/u/a/d;

    check-cast v0, Le/e/a/RefreshMotion264;

    .line 59
    iget-boolean v0, v0, Le/e/a/RefreshMotion264;->dragging:Z

    if-nez v0, :cond_16

    return-void

    .line 60
    :cond_16
    const/4 v0, 0x0

    iput-boolean v0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->q:Z

    .line 61
    const/4 v0, -0x1

    iput v0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->r:I

    .line 62
    const/4 v0, 0x0

    invoke-virtual {p0, v0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->a(F)V

    .line 63
    return-void

    .line 57
    :cond_21
    :goto_21
    return-void
.end method

.method static beforeTouch(Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;)V
    .registers 2

    .line 50
    invoke-virtual {p0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->isRefreshing()Z

    move-result v0

    if-nez v0, :cond_19

    .line 51
    iget-object v0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->C:Ld/u/a/d;

    instance-of v0, v0, Le/e/a/RefreshMotion264;

    if-nez v0, :cond_d

    goto :goto_19

    .line 52
    :cond_d
    iget-object v0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->C:Ld/u/a/d;

    check-cast v0, Le/e/a/RefreshMotion264;

    .line 53
    iget-boolean v0, v0, Le/e/a/RefreshMotion264;->dragging:Z

    if-eqz v0, :cond_18

    invoke-virtual {p0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->c()V

    .line 54
    :cond_18
    return-void

    .line 51
    :cond_19
    :goto_19
    return-void
.end method

.method private beginMotion()V
    .registers 4

    .line 142
    iget-boolean v0, p0, Le/e/a/RefreshMotion264;->tried:Z

    if-nez v0, :cond_5a

    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    invoke-virtual {v0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->isRefreshing()Z

    move-result v0

    if-eqz v0, :cond_5a

    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    iget-object v0, v0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->v:Ld/u/a/a;

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->visible(Landroid/view/View;)Z

    move-result v0

    if-eqz v0, :cond_5a

    .line 143
    const/4 v0, 0x1

    iput-boolean v0, p0, Le/e/a/RefreshMotion264;->tried:Z

    .line 144
    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    iget-object v0, v0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->v:Ld/u/a/a;

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z

    move-result v0

    if-nez v0, :cond_24

    return-void

    .line 145
    :cond_24
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    if-nez v0, :cond_54

    .line 147
    iget-object v0, p0, Le/e/a/RefreshMotion264;->d:Landroid/animation/Animator;

    check-cast v0, Landroid/animation/ValueAnimator;

    iput-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    .line 148
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->removeAllUpdateListeners()V

    .line 149
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->removeAllListeners()V

    .line 150
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    const-wide/16 v1, 0x578

    invoke-virtual {v0, v1, v2}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 151
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    const/4 v1, -0x1

    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setRepeatCount(I)V

    .line 152
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    new-instance v1, Landroid/view/animation/LinearInterpolator;

    invoke-direct {v1}, Landroid/view/animation/LinearInterpolator;-><init>()V

    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 153
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0, p0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 155
    :cond_54
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    .line 156
    return-void

    .line 142
    :cond_5a
    return-void
.end method

.method static corner(FF)F
    .registers 3

    .line 76
    const v0, 0x3f2e147b    # 0.68f

    invoke-static {p1}, Le/e/a/RefreshMotion264;->unit(F)F

    move-result p1

    mul-float p1, p1, v0

    const/high16 v0, 0x3f800000    # 1.0f

    sub-float/2addr v0, p1

    mul-float p0, p0, v0

    return p0
.end method

.method static install(Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;)V
    .registers 3

    .line 39
    iget-object v0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->C:Ld/u/a/d;

    instance-of v0, v0, Le/e/a/RefreshMotion264;

    if-nez v0, :cond_22

    iget-object v0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->v:Ld/u/a/a;

    invoke-virtual {v0}, Ld/u/a/a;->getDrawable()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    iget-object v1, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->C:Ld/u/a/d;

    if-ne v0, v1, :cond_22

    .line 40
    new-instance v0, Le/e/a/RefreshMotion264;

    invoke-direct {v0, p0}, Le/e/a/RefreshMotion264;-><init>(Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;)V

    .line 41
    iget-object v1, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->C:Ld/u/a/d;

    invoke-virtual {v1}, Ld/u/a/d;->stop()V

    .line 42
    iput-object v0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->C:Ld/u/a/d;

    .line 43
    iget-object p0, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->v:Ld/u/a/a;

    invoke-virtual {p0, v0}, Ld/u/a/a;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 44
    return-void

    .line 39
    :cond_22
    return-void
.end method

.method static statusVisibility(Landroid/view/View;Le/e/a/FeedRefresh209;I)V
    .registers 4

    .line 68
    if-nez p2, :cond_1e

    if-eqz p1, :cond_1e

    iget-object v0, p1, Le/e/a/FeedRefresh209;->swipe:Landroid/view/ViewGroup;

    instance-of v0, v0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    if-eqz v0, :cond_1e

    .line 69
    iget-object p1, p1, Le/e/a/FeedRefresh209;->swipe:Landroid/view/ViewGroup;

    check-cast p1, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    .line 70
    invoke-virtual {p1}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->isRefreshing()Z

    move-result v0

    if-eqz v0, :cond_1e

    iget-object p1, p1, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->v:Ld/u/a/a;

    invoke-virtual {p1}, Ld/u/a/a;->getVisibility()I

    move-result p1

    if-nez p1, :cond_1e

    const/16 p2, 0x8

    .line 72
    :cond_1e
    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    move-result p1

    if-eq p1, p2, :cond_27

    invoke-virtual {p0, p2}, Landroid/view/View;->setVisibility(I)V

    .line 73
    :cond_27
    return-void
.end method

.method private stopMotion()V
    .registers 2

    .line 139
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    if-eqz v0, :cond_11

    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->isStarted()Z

    move-result v0

    if-eqz v0, :cond_11

    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 140
    :cond_11
    return-void
.end method

.method static unit(F)F
    .registers 3

    .line 74
    const/4 v0, 0x0

    cmpl-float v1, p0, v0

    if-lez v1, :cond_b

    const/high16 v0, 0x3f800000    # 1.0f

    invoke-static {v0, p0}, Ljava/lang/Math;->min(FF)F

    move-result v0

    :cond_b
    return v0
.end method


# virtual methods
.method public draw(Landroid/graphics/Canvas;)V
    .registers 14

    .line 169
    invoke-virtual {p0}, Le/e/a/RefreshMotion264;->getBounds()Landroid/graphics/Rect;

    move-result-object v1

    .line 170
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    move-result v2

    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    move-result v3

    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    move-result v2

    int-to-float v8, v2

    .line 171
    const/4 v2, 0x0

    cmpl-float v2, v8, v2

    if-gtz v2, :cond_17

    return-void

    .line 172
    :cond_17
    iget-boolean v2, p0, Le/e/a/RefreshMotion264;->loading:Z

    if-eqz v2, :cond_2a

    invoke-virtual {p0}, Le/e/a/RefreshMotion264;->isVisible()Z

    move-result v2

    if-eqz v2, :cond_2a

    invoke-virtual {p0}, Le/e/a/RefreshMotion264;->isRunning()Z

    move-result v2

    if-nez v2, :cond_2a

    invoke-direct {p0}, Le/e/a/RefreshMotion264;->beginMotion()V

    .line 174
    :cond_2a
    iget-object v2, p0, Le/e/a/RefreshMotion264;->a:Ld/u/a/d$a;

    iget v2, v2, Ld/u/a/d$a;->u:I

    .line 175
    iget-object v3, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    invoke-virtual {v3, v2}, Landroid/graphics/Paint;->setColor(I)V

    .line 176
    iget-object v3, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    invoke-static {v2}, Landroid/graphics/Color;->alpha(I)I

    move-result v2

    invoke-virtual {p0}, Le/e/a/RefreshMotion264;->getAlpha()I

    move-result v4

    mul-int v2, v2, v4

    add-int/lit8 v2, v2, 0x7f

    div-int/lit16 v2, v2, 0xff

    invoke-virtual {v3, v2}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 177
    iget-object v2, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    sget-object v3, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 178
    invoke-virtual {v1}, Landroid/graphics/Rect;->exactCenterX()F

    move-result v9

    invoke-virtual {v1}, Landroid/graphics/Rect;->exactCenterY()F

    move-result v10

    .line 179
    const v1, 0x3e8a3d71    # 0.27f

    mul-float v1, v1, v8

    .line 180
    iget-object v2, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    const v3, 0x3d71a9fc    # 0.059f

    mul-float v3, v3, v8

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 181
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    move-result v11

    .line 182
    iget-boolean v2, p0, Le/e/a/RefreshMotion264;->loading:Z

    if-eqz v2, :cond_c6

    .line 185
    const/high16 v2, 0x40000000    # 2.0f

    iget v3, p0, Le/e/a/RefreshMotion264;->phase:F

    mul-float v3, v3, v2

    const/high16 v2, 0x3f800000    # 1.0f

    sub-float/2addr v3, v2

    invoke-static {v3}, Ljava/lang/Math;->abs(F)F

    move-result v3

    sub-float/2addr v2, v3

    .line 186
    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastEffects()Landroid/view/animation/Interpolator;

    move-result-object v3

    invoke-interface {v3, v2}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    move-result v2

    .line 187
    const v3, 0x3e2e147b    # 0.17f

    mul-float v3, v3, v2

    const v4, 0x3f547ae1    # 0.83f

    add-float/2addr v3, v4

    mul-float v1, v1, v3

    .line 188
    const/high16 v3, 0x42b40000    # 90.0f

    iget v4, p0, Le/e/a/RefreshMotion264;->phase:F

    mul-float v4, v4, v3

    invoke-virtual {p1, v4, v9, v10}, Landroid/graphics/Canvas;->rotate(FFF)V

    .line 189
    const v3, 0x3ee66666    # 0.45f

    mul-float v2, v2, v3

    const v3, 0x3f0ccccd    # 0.55f

    add-float/2addr v2, v3

    invoke-static {v1, v2}, Le/e/a/RefreshMotion264;->corner(FF)F

    move-result v5

    .line 190
    move v2, v1

    sub-float v1, v9, v2

    move v3, v2

    sub-float v2, v10, v3

    move v4, v3

    add-float v3, v9, v4

    add-float/2addr v4, v10

    iget-object v7, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    move v6, v5

    move-object v0, p1

    invoke-virtual/range {v0 .. v7}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 191
    iget-object v1, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    sget-object v2, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 192
    const v1, 0x3d343958    # 0.044f

    mul-float v8, v8, v1

    iget-object v1, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    invoke-virtual {p1, v9, v10, v8, v1}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 193
    goto :goto_110

    .line 194
    :cond_c6
    const v2, 0x3ea3d70a    # 0.32f

    iget v3, p0, Le/e/a/RefreshMotion264;->pull:F

    mul-float v3, v3, v2

    const v2, 0x3f2e147b    # 0.68f

    add-float/2addr v3, v2

    mul-float v8, v1, v3

    iget v1, p0, Le/e/a/RefreshMotion264;->pull:F

    invoke-static {v8, v1}, Le/e/a/RefreshMotion264;->corner(FF)F

    move-result v5

    .line 195
    sub-float v1, v9, v8

    sub-float v2, v10, v8

    add-float v3, v9, v8

    add-float v4, v10, v8

    iget-object v7, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    move v6, v5

    move-object v0, p1

    invoke-virtual/range {v0 .. v7}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 196
    const v0, 0x3eeb851f    # 0.46f

    mul-float v8, v8, v0

    const v0, 0x3f23d70a    # 0.64f

    mul-float v6, v8, v0

    add-float v2, v10, v6

    .line 197
    sub-float v0, v10, v8

    iget-object v5, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    move v3, v9

    move v4, v2

    move v1, v9

    move v2, v0

    move-object v0, p1

    invoke-virtual/range {v0 .. v5}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 198
    move v2, v4

    sub-float v3, v1, v6

    iget-object v5, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    move v4, v10

    invoke-virtual/range {v0 .. v5}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 199
    add-float v3, v1, v6

    iget-object v5, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    invoke-virtual/range {v0 .. v5}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 201
    :goto_110
    invoke-virtual {p1, v11}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 202
    return-void
.end method

.method public isRunning()Z
    .registers 2

    .line 137
    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    if-eqz v0, :cond_e

    iget-object v0, p0, Le/e/a/RefreshMotion264;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->isRunning()Z

    move-result v0

    if-eqz v0, :cond_e

    const/4 v0, 0x1

    return v0

    :cond_e
    const/4 v0, 0x0

    return v0
.end method

.method public onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .registers 3

    .line 158
    iget-boolean v0, p0, Le/e/a/RefreshMotion264;->loading:Z

    if-eqz v0, :cond_2b

    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    invoke-virtual {v0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->isRefreshing()Z

    move-result v0

    if-eqz v0, :cond_2b

    invoke-virtual {p0}, Le/e/a/RefreshMotion264;->isVisible()Z

    move-result v0

    if-eqz v0, :cond_2b

    .line 159
    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    iget-object v0, v0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->v:Ld/u/a/a;

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->enabled(Landroid/view/View;)Z

    move-result v0

    if-nez v0, :cond_1d

    goto :goto_2b

    .line 165
    :cond_1d
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    move-result p1

    invoke-static {p1}, Le/e/a/RefreshMotion264;->unit(F)F

    move-result p1

    iput p1, p0, Le/e/a/RefreshMotion264;->phase:F

    .line 166
    invoke-virtual {p0}, Le/e/a/RefreshMotion264;->invalidateSelf()V

    .line 167
    return-void

    .line 161
    :cond_2b
    :goto_2b
    iget-object p1, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    iget-object p1, p1, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->v:Ld/u/a/a;

    invoke-static {p1}, Le/e/a/ExpressiveMotion264;->visible(Landroid/view/View;)Z

    move-result p1

    if-nez p1, :cond_38

    const/4 p1, 0x0

    iput-boolean p1, p0, Le/e/a/RefreshMotion264;->tried:Z

    .line 162
    :cond_38
    const/4 p1, 0x0

    iput p1, p0, Le/e/a/RefreshMotion264;->phase:F

    invoke-direct {p0}, Le/e/a/RefreshMotion264;->stopMotion()V

    invoke-virtual {p0}, Le/e/a/RefreshMotion264;->invalidateSelf()V

    .line 163
    return-void
.end method

.method public setArrowEnabled(Z)V
    .registers 6

    .line 79
    iget-boolean v0, p0, Le/e/a/RefreshMotion264;->dragging:Z

    .line 80
    iput-boolean p1, p0, Le/e/a/RefreshMotion264;->dragging:Z

    .line 81
    if-nez p1, :cond_33

    .line 82
    const/4 v1, 0x0

    iput-boolean v1, p0, Le/e/a/RefreshMotion264;->signalled:Z

    .line 85
    iget-object v1, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    iget-object v1, v1, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->N:Landroid/view/animation/Animation;

    .line 86
    if-eqz v0, :cond_33

    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    invoke-virtual {v0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->isRefreshing()Z

    move-result v0

    if-nez v0, :cond_33

    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    iget-object v0, v0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->v:Ld/u/a/a;

    invoke-virtual {v0}, Ld/u/a/a;->getAnimation()Landroid/view/animation/Animation;

    move-result-object v0

    if-ne v0, v1, :cond_33

    .line 87
    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastSpatial()Landroid/view/animation/Interpolator;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/view/animation/Animation;->setInterpolator(Landroid/view/animation/Interpolator;)V

    .line 88
    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    const-wide/16 v2, 0xb4

    invoke-static {v0, v2, v3}, Le/e/a/ExpressiveMotion264;->duration(Landroid/view/View;J)J

    move-result-wide v2

    invoke-virtual {v1, v2, v3}, Landroid/view/animation/Animation;->setDuration(J)V

    .line 91
    :cond_33
    invoke-super {p0, p1}, Ld/u/a/d;->setArrowEnabled(Z)V

    .line 92
    return-void
.end method

.method public setArrowScale(F)V
    .registers 4

    .line 96
    invoke-static {p1}, Le/e/a/RefreshMotion264;->unit(F)F

    move-result v0

    iput v0, p0, Le/e/a/RefreshMotion264;->pull:F

    .line 97
    iget-boolean v0, p0, Le/e/a/RefreshMotion264;->dragging:Z

    if-eqz v0, :cond_46

    iget-boolean v0, p0, Le/e/a/RefreshMotion264;->signalled:Z

    if-nez v0, :cond_46

    iget v0, p0, Le/e/a/RefreshMotion264;->pull:F

    const/high16 v1, 0x3f800000    # 1.0f

    cmpl-float v0, v0, v1

    if-ltz v0, :cond_46

    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    invoke-virtual {v0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->isRefreshing()Z

    move-result v0

    if-nez v0, :cond_46

    .line 98
    const/4 v0, 0x1

    iput-boolean v0, p0, Le/e/a/RefreshMotion264;->signalled:Z

    .line 99
    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->visible(Landroid/view/View;)Z

    move-result v0

    if-eqz v0, :cond_46

    .line 100
    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    invoke-virtual {v0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->getContext()Landroid/content/Context;

    move-result-object v0

    const-string v1, "accessibility"

    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/view/accessibility/AccessibilityManager;

    .line 101
    if-eqz v0, :cond_40

    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityManager;->isTouchExplorationEnabled()Z

    move-result v0

    if-eqz v0, :cond_40

    goto :goto_46

    .line 102
    :cond_40
    iget-object v0, p0, Le/e/a/RefreshMotion264;->owner:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    const/4 v1, 0x4

    invoke-virtual {v0, v1}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->performHapticFeedback(I)Z

    .line 105
    :cond_46
    :goto_46
    invoke-super {p0, p1}, Ld/u/a/d;->setArrowScale(F)V

    .line 106
    return-void
.end method

.method public setColorFilter(Landroid/graphics/ColorFilter;)V
    .registers 3

    .line 108
    invoke-super {p0, p1}, Ld/u/a/d;->setColorFilter(Landroid/graphics/ColorFilter;)V

    .line 109
    iget-object v0, p0, Le/e/a/RefreshMotion264;->ink:Landroid/graphics/Paint;

    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 110
    return-void
.end method

.method public setVisible(ZZ)Z
    .registers 5

    .line 112
    invoke-super {p0, p1, p2}, Ld/u/a/d;->setVisible(ZZ)Z

    move-result v0

    .line 113
    const/4 v1, 0x0

    if-nez p1, :cond_d

    .line 114
    invoke-direct {p0}, Le/e/a/RefreshMotion264;->stopMotion()V

    .line 115
    iput-boolean v1, p0, Le/e/a/RefreshMotion264;->tried:Z

    .line 116
    :cond_c
    goto :goto_16

    :cond_d
    if-nez v0, :cond_11

    if-eqz p2, :cond_c

    .line 117
    :cond_11
    iput-boolean v1, p0, Le/e/a/RefreshMotion264;->tried:Z

    .line 118
    invoke-virtual {p0}, Le/e/a/RefreshMotion264;->invalidateSelf()V

    .line 120
    :goto_16
    return v0
.end method

.method public start()V
    .registers 2

    .line 124
    iget-boolean v0, p0, Le/e/a/RefreshMotion264;->loading:Z

    if-eqz v0, :cond_5

    return-void

    .line 125
    :cond_5
    const/4 v0, 0x1

    iput-boolean v0, p0, Le/e/a/RefreshMotion264;->loading:Z

    .line 126
    const/4 v0, 0x0

    iput-boolean v0, p0, Le/e/a/RefreshMotion264;->dragging:Z

    .line 127
    iput-boolean v0, p0, Le/e/a/RefreshMotion264;->tried:Z

    .line 128
    const/4 v0, 0x0

    iput v0, p0, Le/e/a/RefreshMotion264;->phase:F

    .line 129
    invoke-virtual {p0}, Le/e/a/RefreshMotion264;->invalidateSelf()V

    .line 130
    return-void
.end method

.method public stop()V
    .registers 2

    .line 132
    const/4 v0, 0x0

    iput-boolean v0, p0, Le/e/a/RefreshMotion264;->tried:Z

    iput-boolean v0, p0, Le/e/a/RefreshMotion264;->signalled:Z

    iput-boolean v0, p0, Le/e/a/RefreshMotion264;->dragging:Z

    iput-boolean v0, p0, Le/e/a/RefreshMotion264;->loading:Z

    .line 133
    const/4 v0, 0x0

    iput v0, p0, Le/e/a/RefreshMotion264;->phase:F

    iput v0, p0, Le/e/a/RefreshMotion264;->pull:F

    .line 134
    invoke-direct {p0}, Le/e/a/RefreshMotion264;->stopMotion()V

    .line 135
    invoke-super {p0}, Ld/u/a/d;->stop()V

    .line 136
    return-void
.end method
