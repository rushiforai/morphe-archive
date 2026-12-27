.class final Le/e/a/RowShift264;
.super Landroid/view/animation/TranslateAnimation;
.source "RowShift264.java"


# instance fields
.field private final delta:F

.field private final from:F

.field private final horizontal:Z

.field private shown:F


# direct methods
.method private constructor <init>(FFZI)V
    .registers 9

    .line 13
    const/4 v0, 0x0

    if-eqz p3, :cond_5

    move v1, p1

    goto :goto_6

    :cond_5
    const/4 v1, 0x0

    :goto_6
    if-eqz p3, :cond_a

    move v2, p2

    goto :goto_b

    :cond_a
    const/4 v2, 0x0

    :goto_b
    if-eqz p3, :cond_f

    const/4 v3, 0x0

    goto :goto_10

    :cond_f
    move v3, p1

    :goto_10
    if-nez p3, :cond_13

    move v0, p2

    :cond_13
    invoke-direct {p0, v1, v2, v3, v0}, Landroid/view/animation/TranslateAnimation;-><init>(FFFF)V

    .line 14
    iput p1, p0, Le/e/a/RowShift264;->shown:F

    iput p1, p0, Le/e/a/RowShift264;->from:F

    sub-float/2addr p2, p1

    iput p2, p0, Le/e/a/RowShift264;->delta:F

    iput-boolean p3, p0, Le/e/a/RowShift264;->horizontal:Z

    .line 15
    int-to-long p1, p4

    invoke-virtual {p0, p1, p2}, Le/e/a/RowShift264;->setDuration(J)V

    .line 16
    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastSpatial()Landroid/view/animation/Interpolator;

    move-result-object p1

    invoke-virtual {p0, p1}, Le/e/a/RowShift264;->setInterpolator(Landroid/view/animation/Interpolator;)V

    .line 17
    const/4 p1, 0x1

    invoke-virtual {p0, p1}, Le/e/a/RowShift264;->setFillAfter(Z)V

    .line 18
    return-void
.end method

.method static shift(Landroid/view/View;FFZI)V
    .registers 7

    .line 24
    invoke-virtual {p0}, Landroid/view/View;->getAnimation()Landroid/view/animation/Animation;

    move-result-object v0

    .line 25
    instance-of v1, v0, Le/e/a/RowShift264;

    if-eqz v1, :cond_10

    .line 26
    check-cast v0, Le/e/a/RowShift264;

    .line 27
    iget-boolean v1, v0, Le/e/a/RowShift264;->horizontal:Z

    if-ne v1, p3, :cond_10

    iget p1, v0, Le/e/a/RowShift264;->shown:F

    .line 29
    :cond_10
    invoke-virtual {p0}, Landroid/view/View;->clearAnimation()V

    .line 31
    new-instance v0, Le/e/a/RowShift264;

    if-nez p4, :cond_18

    move p1, p2

    :cond_18
    invoke-direct {v0, p1, p2, p3, p4}, Le/e/a/RowShift264;-><init>(FFZI)V

    invoke-virtual {p0, v0}, Landroid/view/View;->startAnimation(Landroid/view/animation/Animation;)V

    .line 32
    return-void
.end method


# virtual methods
.method protected applyTransformation(FLandroid/view/animation/Transformation;)V
    .registers 4

    .line 20
    invoke-super {p0, p1, p2}, Landroid/view/animation/TranslateAnimation;->applyTransformation(FLandroid/view/animation/Transformation;)V

    .line 21
    iget p2, p0, Le/e/a/RowShift264;->from:F

    iget v0, p0, Le/e/a/RowShift264;->delta:F

    mul-float v0, v0, p1

    add-float/2addr p2, v0

    iput p2, p0, Le/e/a/RowShift264;->shown:F

    .line 22
    return-void
.end method
