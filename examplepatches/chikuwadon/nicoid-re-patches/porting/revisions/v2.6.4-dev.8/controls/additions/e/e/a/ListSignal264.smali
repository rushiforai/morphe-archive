.class final Le/e/a/ListSignal264;
.super Landroid/view/animation/AlphaAnimation;
.source "ListSignal264.java"


# direct methods
.method private constructor <init>(FJ)V
    .registers 5

    .line 11
    const/high16 v0, 0x3f800000    # 1.0f

    invoke-direct {p0, p1, v0}, Landroid/view/animation/AlphaAnimation;-><init>(FF)V

    .line 12
    invoke-virtual {p0, p2, p3}, Le/e/a/ListSignal264;->setDuration(J)V

    .line 13
    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastEffects()Landroid/view/animation/Interpolator;

    move-result-object p1

    invoke-virtual {p0, p1}, Le/e/a/ListSignal264;->setInterpolator(Landroid/view/animation/Interpolator;)V

    .line 14
    return-void
.end method

.method static changed(Landroid/widget/TextView;Ljava/lang/CharSequence;)V
    .registers 4

    .line 16
    invoke-virtual {p0}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    move-result-object v0

    .line 17
    invoke-static {v0, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_b

    return-void

    .line 18
    :cond_b
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v0

    .line 19
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 20
    if-nez v0, :cond_1a

    const p1, 0x3f59999a    # 0.85f

    invoke-static {p0, p1}, Le/e/a/ListSignal264;->reveal(Landroid/view/View;F)V

    .line 21
    :cond_1a
    return-void
.end method

.method static reveal(Landroid/view/View;F)V
    .registers 8

    .line 23
    invoke-virtual {p0}, Landroid/view/View;->getAnimation()Landroid/view/animation/Animation;

    move-result-object v0

    .line 24
    const-wide/16 v1, 0x73

    invoke-static {p0, v1, v2}, Le/e/a/ExpressiveMotion264;->duration(Landroid/view/View;J)J

    move-result-wide v1

    .line 25
    const-wide/16 v3, 0x0

    cmp-long v5, v1, v3

    if-nez v5, :cond_18

    .line 26
    instance-of p1, v0, Le/e/a/ListSignal264;

    if-eqz p1, :cond_17

    invoke-virtual {p0}, Landroid/view/View;->clearAnimation()V

    .line 27
    :cond_17
    return-void

    .line 30
    :cond_18
    if-eqz v0, :cond_25

    instance-of v3, v0, Le/e/a/ListSignal264;

    if-eqz v3, :cond_24

    invoke-virtual {v0}, Landroid/view/animation/Animation;->hasEnded()Z

    move-result v0

    if-nez v0, :cond_25

    :cond_24
    return-void

    .line 31
    :cond_25
    new-instance v0, Le/e/a/ListSignal264;

    invoke-direct {v0, p1, v1, v2}, Le/e/a/ListSignal264;-><init>(FJ)V

    invoke-virtual {p0, v0}, Landroid/view/View;->startAnimation(Landroid/view/animation/Animation;)V

    .line 32
    return-void
.end method
