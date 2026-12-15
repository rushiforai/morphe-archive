.class public final synthetic Lhqu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbax;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhqu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhqu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(F)F
    .locals 3

    .line 1
    iget v0, p0, Lhqu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object p0, p0, Lhqu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-eq v0, v2, :cond_0

    .line 10
    .line 11
    const v0, -0x41d55555

    .line 12
    .line 13
    .line 14
    add-float/2addr p1, v0

    .line 15
    const v0, 0x3f555555

    .line 16
    .line 17
    .line 18
    div-float/2addr p1, v0

    .line 19
    const/high16 v0, 0x3f800000    # 1.0f

    .line 20
    .line 21
    invoke-static {p1, v1, v0}, Lacyo;->q(FFF)F

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    invoke-interface {p0, p1}, Lbax;->a(F)F

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    check-cast p0, Lhqv;

    .line 31
    .line 32
    iget-object p0, p0, Lhqv;->a:Landroid/animation/TimeInterpolator;

    .line 33
    .line 34
    invoke-interface {p0, p1}, Landroid/animation/TimeInterpolator;->getInterpolation(F)F

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    const v0, 0x44bb8000    # 1500.0f

    .line 40
    .line 41
    .line 42
    mul-float/2addr p1, v0

    .line 43
    const/high16 v0, 0x43040000    # 132.0f

    .line 44
    .line 45
    cmpg-float v0, p1, v0

    .line 46
    .line 47
    if-ltz v0, :cond_2

    .line 48
    .line 49
    iget-object p0, p0, Lhqu;->a:Ljava/lang/Object;

    .line 50
    .line 51
    const/high16 v0, -0x3cfc0000    # -132.0f

    .line 52
    .line 53
    add-float/2addr p1, v0

    .line 54
    check-cast p0, Lhqv;

    .line 55
    .line 56
    iget-object p0, p0, Lhqv;->a:Landroid/animation/TimeInterpolator;

    .line 57
    .line 58
    const/high16 v0, 0x44ab0000    # 1368.0f

    .line 59
    .line 60
    div-float/2addr p1, v0

    .line 61
    invoke-interface {p0, p1}, Landroid/animation/TimeInterpolator;->getInterpolation(F)F

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    :cond_2
    :goto_0
    return v1
.end method
