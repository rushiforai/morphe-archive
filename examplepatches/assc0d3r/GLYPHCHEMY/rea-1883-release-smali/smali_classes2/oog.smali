.class public final synthetic Loog;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field public final synthetic a:Look;

.field public final synthetic b:F

.field public final synthetic c:F


# direct methods
.method public synthetic constructor <init>(Look;FF)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loog;->a:Look;

    .line 5
    .line 6
    iput p2, p0, Loog;->b:F

    .line 7
    .line 8
    iput p3, p0, Loog;->c:F

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .locals 4

    .line 1
    const-string v0, "animator"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const-string v0, "null cannot be cast to non-null type kotlin.Float"

    .line 11
    .line 12
    invoke-static {p1, v0}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    check-cast p1, Ljava/lang/Float;

    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    iget v0, p0, Loog;->b:F

    .line 22
    .line 23
    const/high16 v1, 0x3f800000    # 1.0f

    .line 24
    .line 25
    sub-float v2, v1, v0

    .line 26
    .line 27
    mul-float/2addr v2, p1

    .line 28
    iget-object v3, p0, Loog;->a:Look;

    .line 29
    .line 30
    iget-object v3, v3, Look;->k:Loqm;

    .line 31
    .line 32
    add-float/2addr v0, v2

    .line 33
    invoke-virtual {v3, v0}, Loqm;->a(F)V

    .line 34
    .line 35
    .line 36
    iget p0, p0, Loog;->c:F

    .line 37
    .line 38
    sub-float/2addr v1, p0

    .line 39
    mul-float/2addr v1, p1

    .line 40
    add-float/2addr p0, v1

    .line 41
    invoke-virtual {v3, p0}, Loqm;->setAlpha(F)V

    .line 42
    .line 43
    .line 44
    return-void
.end method
